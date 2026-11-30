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
}
