package com.fasterxml.jackson.jr.ob;

import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ReadNullPrimitiveArrays226Test extends TestBase {

    static class ListOfIntArrays {
        public List<int[]> items;
    }

    static class ArrayOfIntArrays {
        public int[][] items;
    }

    static class ListOfLongArrays {
        public List<long[]> items;
    }

    static class PrimitiveArrays {
        public int[] ints = { 1 };
        public long[] longs = { 1L };
        public double[] doubles = { 1.0 };
        public float[] floats = { 1.0f };
        public short[] shorts = { 1 };
        public boolean[] booleans = { true };
        public char[] chars = { 'a' };
    }

    // All primitive array types handled by `SimpleValueReader`
    private final static Class<?>[] ARRAY_TYPES = {
            int[].class, long[].class, double[].class, float[].class,
            short[].class, boolean[].class, char[].class
    };

    @Test
    public void testListOfNullIntArray() throws Exception {
        ListOfIntArrays result = JSON.std.beanFrom(ListOfIntArrays.class, a2q("{'items':[null]}"));
        assertEquals(Collections.singletonList((int[]) null), result.items);
    }

    @Test
    public void testListOfNullLongArray() throws Exception {
        ListOfLongArrays result = JSON.std.beanFrom(ListOfLongArrays.class, a2q("{'items':[null]}"));
        assertEquals(Collections.singletonList((long[]) null), result.items);
    }

    @Test
    public void testArrayOfNullIntArray() throws Exception {
        ArrayOfIntArrays result = JSON.std.beanFrom(ArrayOfIntArrays.class, a2q("{'items':[null]}"));
        assertArrayEquals(new int[][]{null}, result.items);
    }

    @Test
    public void testArrayOfArrayOfNumberAndNull() throws  Exception {
        ArrayOfIntArrays result = JSON.std.beanFrom(ArrayOfIntArrays.class, a2q("{'items':[[1], null]}"));
        assertArrayEquals(new int[][]{{1}, null}, result.items);
    }

    @Test
    public void testNumberInsteadOfArrayInsideList() {
        JSONObjectException e = assertThrows(JSONObjectException.class,
                () -> JSON.std.beanFrom(ListOfIntArrays.class, a2q("{'items':[1337]}")));
        verifyException(e, "should get START_ARRAY");
    }

    @Test
    public void testListOfIntArraysOfInt() throws Exception {
        ListOfIntArrays result = JSON.std.beanFrom(ListOfIntArrays.class, a2q("{'items':[[1703, 100500], [42]]}"));
        assertEquals(2, result.items.size());
        assertArrayEquals(new int[]{1703, 100500}, result.items.get(0));
        assertArrayEquals(new int[]{42}, result.items.get(1));
    }

    // Null elements, for every primitive array type
    @Test
    public void testNullElementsForAllArrayTypes() throws Exception {
        for (Class<?> type : ARRAY_TYPES) {
            List<?> list = JSON.std.listOfFrom(type, "[null]");
            assertEquals(Collections.singletonList(null), list, "List of "+type.getSimpleName());
            Object[] array = JSON.std.arrayOfFrom(type, "[null]");
            assertEquals(1, array.length, "Array of "+type.getSimpleName());
            assertNull(array[0], "Array of "+type.getSimpleName());
        }
    }

    // Non-array scalar elements, for every primitive array type except `char[]`
    // (which binds from a String)
    @Test
    public void testScalarElementsForAllArrayTypes() {
        for (Class<?> type : ARRAY_TYPES) {
            if (type == char[].class) {
                continue;
            }
            JSONObjectException e = assertThrows(JSONObjectException.class,
                    () -> JSON.std.listOfFrom(type, "[1337]"),
                    "List of "+type.getSimpleName());
            verifyException(e, "Unexpected token VALUE_NUMBER_INT; should get START_ARRAY");
            e = assertThrows(JSONObjectException.class,
                    () -> JSON.std.arrayOfFrom(type, "[true]"),
                    "Array of "+type.getSimpleName());
            verifyException(e, "Unexpected token VALUE_TRUE; should get START_ARRAY");
        }
    }

    @Test
    public void testNullRootValueForAllArrayTypes() throws Exception {
        for (Class<?> type : ARRAY_TYPES) {
            assertNull(JSON.std.beanFrom(type, "null"), type.getSimpleName());
        }
    }

    @Test
    public void testNullPropertiesForAllArrayTypes() throws Exception {
        PrimitiveArrays result = JSON.std.beanFrom(PrimitiveArrays.class,
                a2q("{'ints':null,'longs':null,'doubles':null,'floats':null,"
                        +"'shorts':null,'booleans':null,'chars':null}"));
        assertNull(result.ints);
        assertNull(result.longs);
        assertNull(result.doubles);
        assertNull(result.floats);
        assertNull(result.shorts);
        assertNull(result.booleans);
        assertNull(result.chars);
    }

    @Test
    public void testCharArrayFromString() throws Exception {
        PrimitiveArrays result = JSON.std.beanFrom(PrimitiveArrays.class, a2q("{'chars':'xyz'}"));
        assertArrayEquals("xyz".toCharArray(), result.chars);
        List<char[]> list = JSON.std.listOfFrom(char[].class, a2q("['ab',null]"));
        assertEquals(2, list.size());
        assertArrayEquals("ab".toCharArray(), list.get(0));
        assertNull(list.get(1));
    }

    // `char[]` binds from any scalar, as text
    @Test
    public void testCharArrayFromNumberAndBoolean() throws Exception {
        List<char[]> list = JSON.std.listOfFrom(char[].class, "[123, true]");
        assertEquals(2, list.size());
        assertArrayEquals("123".toCharArray(), list.get(0));
        assertArrayEquals("true".toCharArray(), list.get(1));
    }

    // `char[]` binds from a scalar, so an Array is an error (used to fail with NPE)
    @Test
    public void testCharArrayFromArray() {
        JSONObjectException e = assertThrows(JSONObjectException.class,
                () -> JSON.std.beanFrom(PrimitiveArrays.class, a2q("{'chars':['a']}")));
        verifyException(e, "Can only bind `char[]` from scalar value");
        verifyException(e, "line: 1, column: 10");
        e = assertThrows(JSONObjectException.class,
                () -> JSON.std.listOfFrom(char[].class, a2q("[['a']]")));
        verifyException(e, "Can only bind `char[]` from scalar value");
    }
}
