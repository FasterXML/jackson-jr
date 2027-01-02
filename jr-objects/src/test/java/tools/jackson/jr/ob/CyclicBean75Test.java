package tools.jackson.jr.ob;

import java.io.StringWriter;
import java.util.List;

import org.junit.jupiter.api.Test;

import tools.jackson.core.JsonGenerator;
import tools.jackson.core.util.JsonGeneratorDelegate;
import tools.jackson.jr.ob.impl.JSONWriter;

import static org.junit.jupiter.api.Assertions.*;

public class CyclicBean75Test extends TestBase
{
    static class Link {
        public Link child;
    }

    private final JSON checked = JSON.std.with(JSON.Feature.FAIL_ON_CYCLIC_REFERENCES);

    @Test
    public void testBeanCycles()
    {
        assertFalse(JSON.std.isEnabled(JSON.Feature.FAIL_ON_CYCLIC_REFERENCES));
        Link a = new Link();
        a.child = a;
        verifyException(assertThrows(JSONObjectException.class,
                () -> checked.asString(a)), "cycle detected");

        Link b = new Link();
        b.child = a;
        a.child = b;
        verifyException(assertThrows(JSONObjectException.class,
                () -> checked.asString(a)), "cycle detected");
    }

    @Test
    public void testSharedBeanIsNotACycle()
    {
        Link child = new Link();
        assertEquals("[{},{}]", checked.asString(List.of(child, child)));
    }

    @Test
    public void testFailedStartDoesNotLeaveBeanOnPath()
    {
        StringWriter output = new StringWriter();
        try (JsonGenerator g = new JsonGeneratorDelegate(checked.createGenerator(output)) {
            private boolean first = true;

            @Override
            public JsonGenerator writeStartObject(Object value) {
                if (first) {
                    first = false;
                    throw new IllegalStateException("Failed before writing any output");
                }
                return super.writeStartObject(value);
            }
        }) {
            JSONWriter writer = checked._writerForOperation(g);
            Link bean = new Link();
            assertThrows(IllegalStateException.class, () -> writer.writeValue(bean));
            writer.writeValue(bean);
        }
        assertEquals("{}", output.toString());
    }
}
