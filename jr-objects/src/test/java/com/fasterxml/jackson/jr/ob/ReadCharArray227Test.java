package com.fasterxml.jackson.jr.ob;

import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReadCharArray227Test extends TestBase
{
    static class Bean {
        public List<char[]> values;
    }

    @Test
    void readsNullAndTextElements() throws Exception {
        Bean bean = JSON.std.beanFrom(Bean.class, a2q("{'values':[null,'ab',42]}"));

        assertEquals(3, bean.values.size());
        assertNull(bean.values.get(0));
        assertArrayEquals(new char[] { 'a', 'b' }, bean.values.get(1));
        assertArrayEquals(new char[] { '4', '2' }, bean.values.get(2));
    }

    @Test
    void rejectsArrayElementWithTokenError() {
        JSONObjectException e = assertThrows(JSONObjectException.class,
                () -> JSON.std.beanFrom(Bean.class, a2q("{'values':[[]]}")));
        verifyException(e, "Can only bind `char[]` from scalar value");
        verifyException(e, "JSON Array");
    }
}
