package tools.jackson.jr.ob.impl;

import java.util.IdentityHashMap;

import tools.jackson.core.JsonGenerator;
import tools.jackson.core.TreeNode;
import tools.jackson.core.util.JsonGeneratorDelegate;
import tools.jackson.jr.ob.JSON;
import tools.jackson.jr.ob.JSONObjectException;

/**
 * Shares the active path between bean and tree writers without mutable state
 * on the shared codec. Used internally by jackson-jr.
 *
 * @since 3.4
 */
public final class CycleDetector extends JsonGeneratorDelegate
{
    private static final ThreadLocal<CycleDetector> CALLBACK = new ThreadLocal<>();

    private final IdentityHashMap<Object, Boolean> path;

    private CycleDetector(JsonGenerator g, IdentityHashMap<Object, Boolean> path) {
        super(g);
        this.path = path;
    }

    public static JsonGenerator forWrite(JsonGenerator g, int features) {
        if (g instanceof CycleDetector) {
            return g;
        }
        if (JSON.Feature.FAIL_ON_CYCLIC_REFERENCES.isEnabled(features)) {
            return new CycleDetector(g, new IdentityHashMap<>());
        }
        // A generator created by another JSON instance might otherwise enable
        // checking half way through a write that started with it disabled.
        if (g.objectWriteContext() instanceof JSON owner
                && owner.isEnabled(JSON.Feature.FAIL_ON_CYCLIC_REFERENCES)) {
            return new CycleDetector(g, null);
        }
        return g;
    }

    public void enter(Object value) {
        if (path != null && path.put(value, Boolean.TRUE) != null) {
            throw new JSONObjectException("Cycle detected while writing " + value.getClass().getName());
        }
    }

    public void leave(Object value) {
        if (path != null) {
            path.remove(value);
        }
    }

    // A generator can call back into its own JSON instance for an embedded
    // object. Delegate to it as usual so overrides and writer settings apply.
    // Only carry the cycle path across that synchronous callback.
    @Override
    public JsonGenerator writePOJO(Object value) {
        CycleDetector previous = CALLBACK.get();
        CALLBACK.set(this);
        try {
            return super.writePOJO(value);
        } finally {
            restore(previous);
        }
    }

    @Override
    public JsonGenerator writeTree(TreeNode tree) {
        CycleDetector previous = CALLBACK.get();
        CALLBACK.set(this);
        try {
            return super.writeTree(tree);
        } finally {
            restore(previous);
        }
    }

    private static void restore(CycleDetector previous) {
        if (previous == null) {
            CALLBACK.remove();
        } else {
            CALLBACK.set(previous);
        }
    }

    public static JsonGenerator forCallback(JsonGenerator g) {
        CycleDetector current = CALLBACK.get();
        if (current != null) {
            JsonGenerator src = current.delegate();
            if (src == g) {
                return current;
            }
            while (src instanceof JsonGeneratorDelegate wrapper) {
                src = wrapper.delegate();
                if (src == g) {
                    return new CycleDetector(g, current.path);
                }
            }
        }
        return g;
    }
}
