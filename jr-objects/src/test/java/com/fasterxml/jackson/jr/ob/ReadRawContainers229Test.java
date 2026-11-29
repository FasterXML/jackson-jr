package com.fasterxml.jackson.jr.ob;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ReadRawContainers229Test extends TestBase {
    @SuppressWarnings("rawtypes")
    static class RawMapHolder {
        public Map data;
    }

    @SuppressWarnings("rawtypes")
    static class ListOfRawMaps {
        public List<Map> items;
    }

    @SuppressWarnings("rawtypes")
    static class MapOfRawMaps {
        public Map<String, Map> byKey;
    }

    @Test
    public void testBeanFromRawMap() throws Exception
    {
        Map<?, ?> result = JSON.std.beanFrom(Map.class, a2q("{'a':1}"));
        assertEquals(Collections.singletonMap("a", 1), result);
    }

    @Test
    public void testRawMapProperty() throws Exception
    {
        RawMapHolder result = JSON.std.beanFrom(RawMapHolder.class, a2q("{'data':{'a':1}}"));
        assertEquals(Collections.singletonMap("a", 1), result.data);
    }

    @Test
    public void testListOfRawMapsProperty() throws Exception
    {
        ListOfRawMaps result = JSON.std.beanFrom(ListOfRawMaps.class, a2q("{'items':[{'a':1}]}"));
        assertEquals(Collections.singletonList(Collections.singletonMap("a", 1)), result.items);
    }

    @Test
    public void testMapOfRawMapsProperty() throws Exception
    {
        MapOfRawMaps result = JSON.std.beanFrom(MapOfRawMaps.class, a2q("{'byKey':{'k':{'a':1}}}"));
        assertEquals(Collections.singletonMap("k", Collections.singletonMap("a", 1)), result.byKey);
    }

    @SuppressWarnings("rawtypes")
    @Test
    public void testListOfRawMaps() throws Exception
    {
        List<Map> result = JSON.std.listOfFrom(Map.class, a2q("[{'a':1}]"));
        assertEquals(Collections.singletonList(Collections.singletonMap("a", 1)), result);
    }

    @SuppressWarnings("rawtypes")
    @Test
    public void testMapOfRawMaps() throws Exception
    {
        Map<String, Map> result = JSON.std.mapOfFrom(Map.class, a2q("{'k':{'a':1}}"));
        assertEquals(Collections.singletonMap("k", Collections.singletonMap("a", 1)), result);
    }

    @SuppressWarnings("rawtypes")
    static class RawCollectionHolder {
        public Collection items;
    }

    @Test
    public void testBeanFromRawCollection() throws Exception
    {
        Collection<?> result = JSON.std.beanFrom(Collection.class, a2q("[1,2]"));
        assertEquals(Arrays.asList(1, 2), result);
    }

    @Test
    public void testRawCollectionProperty() throws Exception
    {
        RawCollectionHolder result = JSON.std.beanFrom(RawCollectionHolder.class, a2q("{'items':[1,2]}"));
        assertEquals(Arrays.asList(1, 2), result.items);
    }

    @SuppressWarnings("rawtypes")
    @Test
    public void testListOfRawCollections() throws Exception
    {
        List<Collection> result = JSON.std.listOfFrom(Collection.class, a2q("[[1]]"));
        assertEquals(Collections.singletonList(Collections.singletonList(1)), result);
    }
}
