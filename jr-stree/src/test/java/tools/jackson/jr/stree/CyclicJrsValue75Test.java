package tools.jackson.jr.stree;

import java.io.StringWriter;
import java.util.*;

import org.junit.jupiter.api.Test;

import tools.jackson.core.*;
import tools.jackson.core.exc.StreamConstraintsException;
import tools.jackson.core.json.JsonFactory;
import tools.jackson.core.util.JsonGeneratorDelegate;
import tools.jackson.jr.ob.JSON;
import tools.jackson.jr.ob.JSONObjectException;

import static org.junit.jupiter.api.Assertions.*;
import static tools.jackson.jr.ob.JSON.Feature.FAIL_ON_CYCLIC_REFERENCES;

public class CyclicJrsValue75Test extends JacksonJrTreeTestBase
{
    private final JsonFactory factory = JsonFactory.builder()
            .streamWriteConstraints(StreamWriteConstraints.builder().maxNestingDepth(12).build())
            .build();

    @Test
    public void testCycleChecksFollowTheWriter()
    {
        Map<String, JrsValue> fields = new LinkedHashMap<>();
        JrsObject root = new JrsObject(fields);
        fields.put("self", root);
        JSON off = JSON.builder(factory).register(new JrSimpleTreeExtension()).build();
        JSON on = off.with(FAIL_ON_CYCLIC_REFERENCES);
        assertThrows(StreamConstraintsException.class, () -> off.asString(root));
        assertThrows(JSONObjectException.class, () -> on.asString(root));
        assertThrows(StreamConstraintsException.class,
                () -> on.without(FAIL_ON_CYCLIC_REFERENCES).asString(root));

        fields.put("self", new JrsArray(List.of(root)));
        JSON before = JSON.builder(factory).enable(FAIL_ON_CYCLIC_REFERENCES)
                .register(new JrSimpleTreeExtension()).build();
        JSON after = JSON.builder(factory).register(new JrSimpleTreeExtension())
                .enable(FAIL_ON_CYCLIC_REFERENCES).build();
        for (JSON json : List.of(before, after, on)) {
            verifyException(assertThrows(JSONObjectException.class,
                    () -> json.asString(root)), "cycle detected");
        }
    }

    @Test
    public void testExternalGenerator()
    {
        List<JrsValue> values = new ArrayList<>();
        JrsArray root = new JrsArray(values);
        values.add(root);
        JSON off = JSON.builder(factory).register(new JrSimpleTreeExtension()).build();
        JSON on = off.with(FAIL_ON_CYCLIC_REFERENCES);
        try (JsonGenerator g = off.createGenerator(new StringWriter())) {
            assertThrows(JSONObjectException.class, () -> on.writeTree(g, root));
            assertFalse(g.isClosed());
        }
        try (JsonGenerator g = on.createGenerator(new StringWriter())) {
            assertThrows(StreamConstraintsException.class, () -> off.write(root, g));
        }
    }

    @Test
    public void testSharedChildIsNotACycle()
    {
        JrsArray child = new JrsArray(List.of(new JrsString("ok")));
        JrsArray root = new JrsArray(List.of(child, child));
        assertEquals("[[\"ok\"],[\"ok\"]]",
                jsonWithTreeCodec().with(FAIL_ON_CYCLIC_REFERENCES).asString(root));
    }

    static class Wrapper {
        public JrsValue child;
    }

    @Test
    public void testEmbeddedBeanUsesCurrentWriter()
    {
        Wrapper bean = new Wrapper();
        bean.child = new JrsObject(Map.of("bean", new JrsEmbeddedObject(bean)));
        JSON off = JSON.builder(factory).register(new JrSimpleTreeExtension()).build();
        JSON on = off.with(FAIL_ON_CYCLIC_REFERENCES);
        try (JsonGenerator g = new JsonGeneratorDelegate(off.createGenerator(new StringWriter()))) {
            assertThrows(JSONObjectException.class, () -> on.writeTree(g, bean.child));
        }
        try (JsonGenerator g = on.createGenerator(new StringWriter())) {
            assertThrows(StreamConstraintsException.class, () -> off.writeTree(g, bean.child));
        }
    }

    @Test
    public void testEmbeddedObjectKeepsGeneratorSettings()
    {
        JSON writer = jsonWithTreeCodec().with(FAIL_ON_CYCLIC_REFERENCES);
        JSON owner = jsonWithTreeCodec().with(JSON.Feature.WRITE_NULL_PROPERTIES);
        JrsValue embedded = new JrsEmbeddedObject(new Wrapper());
        StringWriter output = new StringWriter();
        try (JsonGenerator g = owner.createGenerator(output)) {
            writer.writeTree(g, embedded);
        }
        assertEquals(a2q("{'child':null}"), output.toString());

        StringWriter custom = new StringWriter();
        try (JsonGenerator g = new JsonGeneratorDelegate(owner.createGenerator(custom)) {
            @Override
            public JsonGenerator writePOJO(Object value) {
                return writeString("custom");
            }
        }) {
            writer.writeTree(g, embedded);
        }
        assertEquals(q("custom"), custom.toString());
    }

    @Test
    public void testCycleViaGeneratorCallback()
    {
        JrsObject node = new JrsObject() {
            @Override
            protected void write(JsonGenerator g, JacksonJrsTreeCodec codec) {
                g.writeStartObject();
                g.writeName("self");
                g.writeTree(this);
                g.writeEndObject();
            }
        };
        JSON owner = JSON.builder(factory).register(new JrSimpleTreeExtension()).build();
        try (JsonGenerator g = owner.createGenerator(new StringWriter())) {
            JSON writer = owner.with(FAIL_ON_CYCLIC_REFERENCES);
            assertThrows(JSONObjectException.class, () -> writer.writeTree(g, node));
        }
    }

    @Test
    public void testNodeAndCodecOverrides()
    {
        class CountingCodec extends JacksonJrsTreeCodec {
            int visits;

            @Override
            public void writeTree(JsonGenerator g, TreeNode node) {
                ++visits;
                super.writeTree(g, node);
            }
        }
        JrsArray root = new JrsArray(List.of(new JrsObject() {
            @Override
            protected void write(JsonGenerator g, JacksonJrsTreeCodec codec) {
                g.writeString("object");
            }
        }, new JrsArray() {
            @Override
            protected void write(JsonGenerator g, JacksonJrsTreeCodec codec) {
                g.writeString("array");
            }
        }));
        CountingCodec codec = new CountingCodec();
        JSON json = JSON.builder().register(new JrSimpleTreeExtension(codec)).build();
        for (JSON writer : List.of(json, json.with(FAIL_ON_CYCLIC_REFERENCES))) {
            codec.visits = 0;
            assertEquals("[\"object\",\"array\"]", writer.asString(root));
            assertEquals(3, codec.visits);
        }
    }
}
