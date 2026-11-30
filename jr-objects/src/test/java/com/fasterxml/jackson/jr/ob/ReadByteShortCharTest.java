package com.fasterxml.jackson.jr.ob;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.core.exc.InputCoercionException;

import static org.junit.jupiter.api.Assertions.*;

// Reading of `byte`/`Byte`, `short`/`Short` and `char`/`Character`:
// wrappers accept `null`, and numbers outside the target range are rejected
public class ReadByteShortCharTest extends TestBase
{
    static class Wrappers {
        public Byte b = Byte.valueOf((byte) 1);
        public Short s = Short.valueOf((short) 1);
        public Character c = Character.valueOf('x');
    }

    static class Primitives {
        public byte b = 1;
        public short s = 1;
    }

    @Test
    public void testNullForWrapperProperties() throws Exception
    {
        Wrappers w = JSON.std.beanFrom(Wrappers.class, a2q("{'b':null,'s':null,'c':null}"));
        assertNull(w.b);
        assertNull(w.s);
        assertNull(w.c);
    }

    @Test
    public void testNullForWrapperRootValues() throws Exception
    {
        assertNull(JSON.std.beanFrom(Byte.class, "null"));
        assertNull(JSON.std.beanFrom(Short.class, "null"));
        assertNull(JSON.std.beanFrom(Character.class, "null"));
    }

    @Test
    public void testNullForWrapperElements() throws Exception
    {
        assertEquals(Arrays.asList((byte) 1, null), JSON.std.listOfFrom(Byte.class, "[1,null]"));
        assertEquals(Arrays.asList((short) 1, null), JSON.std.listOfFrom(Short.class, "[1,null]"));
        List<Character> chars = JSON.std.listOfFrom(Character.class, a2q("['a',null]"));
        assertEquals(Arrays.asList('a', null), chars);
    }

    @Test
    public void testNullForPrimitivesStillZero() throws Exception
    {
        Primitives p = JSON.std.beanFrom(Primitives.class, a2q("{'b':null,'s':null}"));
        assertEquals(0, p.b);
        assertEquals(0, p.s);
    }

    @Test
    public void testValuesInRange() throws Exception
    {
        Primitives p = JSON.std.beanFrom(Primitives.class, a2q("{'b':-128,'s':-32768}"));
        assertEquals(Byte.MIN_VALUE, p.b);
        assertEquals(Short.MIN_VALUE, p.s);

        p = JSON.std.beanFrom(Primitives.class, a2q("{'b':127,'s':32767}"));
        assertEquals(Byte.MAX_VALUE, p.b);
        assertEquals(Short.MAX_VALUE, p.s);

        // same as `JsonParser.getByteValue()`: 128 - 255 map to negative values
        assertEquals(Byte.valueOf((byte) -1), JSON.std.beanFrom(Byte.class, "255"));
    }

    @Test
    public void testByteOutOfRange() throws Exception
    {
        InputCoercionException e = assertThrows(InputCoercionException.class,
                () -> JSON.std.beanFrom(Primitives.class, a2q("{'b':300}")));
        verifyException(e, "Numeric value (300) out of range of Java byte");

        e = assertThrows(InputCoercionException.class,
                () -> JSON.std.beanFrom(Byte.class, "-129"));
        verifyException(e, "Numeric value (-129) out of range of Java byte");

        e = assertThrows(InputCoercionException.class,
                () -> JSON.std.listOfFrom(Byte.class, "[1,256]"));
        verifyException(e, "Numeric value (256) out of range of Java byte");
    }

    @Test
    public void testShortOutOfRange() throws Exception
    {
        InputCoercionException e = assertThrows(InputCoercionException.class,
                () -> JSON.std.beanFrom(Primitives.class, a2q("{'s':70000}")));
        verifyException(e, "Numeric value (70000) out of range of Java short");

        e = assertThrows(InputCoercionException.class,
                () -> JSON.std.beanFrom(Short.class, "-32769"));
        verifyException(e, "Numeric value (-32769) out of range of Java short");

        e = assertThrows(InputCoercionException.class,
                () -> JSON.std.beanFrom(short[].class, "[1,32768]"));
        verifyException(e, "Numeric value (32768) out of range of Java short");
    }
}
