package com.fasterxml.jackson.jr.ob.impl;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import java.util.stream.LongStream;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.core.JsonTokenId;
import com.fasterxml.jackson.core.exc.InputCoercionException;
import com.fasterxml.jackson.jr.ob.JSONObjectException;
import com.fasterxml.jackson.jr.ob.api.ValueReader;

import static com.fasterxml.jackson.jr.ob.impl.ValueWriterLocator.*;

/**
 * Default {@link ValueReader} used for simple scalar types and related,
 * not including POJO-, {@link java.util.Map} and {@link java.util.Collection}
 * types.
 */
public class SimpleValueReader extends ValueReader
{
    private final static int[] NO_INTS = new int[0];
    private final static long[] NO_LONGS = new long[0];

    // @since 2.21
    private final static boolean[] NO_BOOLEANS = new boolean[0];
    private final static double[] NO_DOUBLES = new double[0];
    private final static float[] NO_FLOATS = new float[0];
    private final static short[] NO_SHORTS = new short[0];

    protected final int _typeId;

    public SimpleValueReader(Class<?> raw, int typeId) {
        super(raw);
        _typeId = typeId;
    }
    
    @Override
    public Object readNext(JSONReader reader, JsonParser p) throws IOException
    {
        // NOTE: only cases where we can optimize
        switch (_typeId) {
        // Textual types, related:
        case SER_STRING:
        case SER_CHARACTER_SEQUENCE:
            {
                String str = p.nextTextValue();
                if (str != null) {
                    return str;
                }
                return read(reader, p);
            }

        case SER_CHAR_ARRAY:
            {
                String str = p.nextTextValue();
                if (str != null) {
                    return str.toCharArray();
                }
                return read(reader, p);
            }

        // Number types:

        // Let's only optimize common ones, int/Integer, long/Long;
        // and only when `nextXxx()` correctly returns value. In all other
        // cases default to "standard" handling which does range checks etc

        case SER_NUMBER_INTEGER:
        case SER_NUMBER_INTEGER_WRAPPER:
            {
                int i = p.nextIntValue(-2);
                if (i != -2) {
                    return i;
                }
                return read(reader, p);
            }

        case SER_NUMBER_LONG:
        case SER_NUMBER_LONG_WRAPPER:
            {
                long l = p.nextLongValue(-2L);
                if (l != -2L) {
                    return l;
                }
                return read(reader, p);
            }

        // Other scalar types:

        case SER_BOOLEAN:
        case SER_BOOLEAN_WRAPPER:
            {
                Boolean b = p.nextBooleanValue();
                if (b != null) {
                    return b;
                }
                return read(reader, p);
            }
        }

        p.nextToken();
        return read(reader, p);
    }    
    
    @Override
    public Object read(JSONReader reader, JsonParser p) throws IOException
    {
        switch (_typeId) {

        case SER_INT_ARRAY:
            return _readIntArray(p);
        case SER_LONG_ARRAY:
            return _readLongArray(p);
        case SER_BOOLEAN_ARRAY:
            return _readBooleanArray(p);
        case SER_SHORT_ARRAY:
            return _readShortArray(p);
        case SER_FLOAT_ARRAY:
            return _readFloatArray(p);
        case SER_DOUBLE_ARRAY:
            return _readDoubleArray(p);

        case SER_TREE_NODE:
            return reader.readTree();

        case SER_CHAR_ARRAY:
            return _readCharArray(p);
        case SER_BYTE_ARRAY:
            return _readBinary(p);
        }

        if (_typeId != SER_CALENDAR && _typeId != SER_DATE) {
            JsonToken t = p.currentToken();
            if (t == null || !t.isScalarValue()) {
                throw JSONObjectException.from(p,
                        "Can not create a `"+_valueTypeDesc()+"` instance out of "+_tokenDesc(p, t));
            }
        }

        switch (_typeId) {
        case SER_STRING:
        case SER_CHARACTER_SEQUENCE:
            return p.getValueAsString();

        // Number types:
            
        case SER_NUMBER_FLOAT_WRAPPER:
            if (p.hasToken(JsonToken.VALUE_NULL)) {
                return null;
            }
        case SER_NUMBER_FLOAT:
            return Float.valueOf((float) p.getValueAsDouble());
        case SER_NUMBER_DOUBLE_WRAPPER:
            if (p.hasToken(JsonToken.VALUE_NULL)) {
                return null;
            }
        case SER_NUMBER_DOUBLE:
            return p.getValueAsDouble();

        case SER_NUMBER_BYTE:
            // `Byte` and `Short` share their type id with the primitives, so
            // only the class tells whether `null` is a valid value
            if (p.hasToken(JsonToken.VALUE_NULL) && !_valueType.isPrimitive()) {
                return null;
            }
            return _readByte(p);

        case SER_NUMBER_SHORT:
            if (p.hasToken(JsonToken.VALUE_NULL) && !_valueType.isPrimitive()) {
                return null;
            }
            return _readShort(p);
        case SER_NUMBER_INTEGER_WRAPPER:
            if (p.hasToken(JsonToken.VALUE_NULL)) {
                return null;
            }
        case SER_NUMBER_INTEGER:
            return p.getValueAsInt();
        case SER_NUMBER_LONG_WRAPPER:
            if (p.hasToken(JsonToken.VALUE_NULL)) {
                return null;
            }
        case SER_NUMBER_LONG:
            return p.getValueAsLong();

        case SER_NUMBER_BIG_DECIMAL:
            if (p.hasToken(JsonToken.VALUE_NULL)) {
                return null;
            }
            return p.getDecimalValue();

        case SER_NUMBER_BIG_INTEGER:
            if (p.hasToken(JsonToken.VALUE_NULL)) {
                return null;
            }
            return p.getBigIntegerValue();

        // Other scalar types:

        case SER_BOOLEAN:
        case SER_BOOLEAN_WRAPPER:
            switch (p.currentTokenId()) {
            case JsonTokenId.ID_TRUE:
                return Boolean.TRUE;
            case JsonTokenId.ID_FALSE:
                return Boolean.FALSE;
            case JsonTokenId.ID_NULL:
                if (_typeId == SER_BOOLEAN_WRAPPER) {
                    return null;
                }
                return Boolean.FALSE;

            case JsonTokenId.ID_STRING:
                // 07-Jul-2020, tatu: Allow coercion for backwards compatibility (with 2.11)
                return p.getValueAsBoolean();
            }
            // 07-Jul-2020, tatu: leave out more esoteric coercions with 2.12
            break;

        case SER_CHAR:
            if (p.hasToken(JsonToken.VALUE_NULL) && !_valueType.isPrimitive()) {
                return null;
            }
            {
                String str = p.getValueAsString();
                return (str == null || str.isEmpty()) ? ' ' : str.charAt(0);
            }

        case SER_CALENDAR:
            // [jackson-jr#73]: should allow null
            if (p.hasToken(JsonToken.VALUE_NULL)) {
                return null;
            }
            {
                long l = _fetchLong(p);
                Calendar cal = Calendar.getInstance();
                cal.setTimeInMillis(l);
                return cal;
            }

        case SER_DATE:
            // [jackson-jr#73]: should allow null
            if (p.hasToken(JsonToken.VALUE_NULL)) {
                return null;
            }
            return new Date(_fetchLong(p));

        case SER_CLASS:
        {
            // [jackson-jr#73]: should allow null
            if (p.hasToken(JsonToken.VALUE_NULL)) {
                return null;
            }
            String v = p.getValueAsString();
            try {
                return Class.forName(v);
            } catch (Exception e) {
                throw new JSONObjectException("Failed to bind `java.lang.Class` from value '"+v+"'");
            }
        }
        case SER_FILE:
            // [jackson-jr#73]: should allow null
            if (p.hasToken(JsonToken.VALUE_NULL)) {
                return null;
            }
            return new File(p.getValueAsString());
        case SER_UUID:
            // [jackson-jr#73]: should allow null
            if (p.hasToken(JsonToken.VALUE_NULL)) {
                return null;
            }
            return UUID.fromString(p.getValueAsString());
        case SER_URL:
            // [jackson-jr#73]: should allow null
            if (p.hasToken(JsonToken.VALUE_NULL)) {
                return null;
            }
            return new URL(p.getValueAsString());
        case SER_URI:
            // [jackson-jr#73]: should allow null
            if (p.hasToken(JsonToken.VALUE_NULL)) {
                return null;
            }
            return URI.create(p.getValueAsString());
        case SER_PATH:
            return _readPath(p);

//        case SER_MAP:
//        case SER_LIST:
//        case SER_COLLECTION:
//        case SER_OBJECT_ARRAY:
            // should never get here: we have dedicated readers
        default: // types that shouldn't get here
        //case SER_ENUM:
        }

        throw JSONObjectException.from(p,
                "Can not create a `"+_valueTypeDesc()+"` instance out of "+_tokenDesc(p));
    }    

    /*
    /**********************************************************************
    /* Read methods for scalars
    /**********************************************************************
     */

    // @since 2.24
    protected byte _readByte(JsonParser p) throws IOException {
        int value = p.getValueAsInt();
        // Same range as `JsonParser.getByteValue()`: values up to 255 are
        // accepted too, since they also map to a unique `byte`
        if (value < Byte.MIN_VALUE || value > 255) {
            throw new InputCoercionException(p,
                    String.format("Numeric value (%s) out of range of Java byte", p.getText()),
                    p.currentToken(), Byte.TYPE);
        }
        return (byte) value;
    }

    // @since 2.24
    protected short _readShort(JsonParser p) throws IOException {
        int value = p.getValueAsInt();
        if (value < Short.MIN_VALUE || value > Short.MAX_VALUE) {
            throw new InputCoercionException(p,
                    String.format("Numeric value (%s) out of range of Java short", p.getText()),
                    p.currentToken(), Short.TYPE);
        }
        return (short) value;
    }

    protected byte[] _readBinary(JsonParser p) throws IOException {
        // [jackson-jr#107]: should allow null
        if (p.hasToken(JsonToken.VALUE_NULL)) {
            return null;
        }
        // Expect binary value: base64-encoded text, or native binary
        // (embedded object that is a `byte[]`)
        if (p.hasToken(JsonToken.VALUE_STRING)) {
            // [jackson-jr#107]: should allow base64-encoded binary
            return p.getBinaryValue();
        }
        if (p.hasToken(JsonToken.VALUE_EMBEDDED_OBJECT)) {
            Object ob = p.getEmbeddedObject();
            if (ob instanceof byte[]) {
                return (byte[]) ob;
            }
        }
        throw JSONObjectException.from(p,
                "Can only bind `byte[]` from Binary value (base64-encoded String or native Binary); not from "+
                _tokenDesc(p));
    }

    // @since 2.24
    protected char[] _readCharArray(JsonParser p) throws IOException {
        if (p.hasToken(JsonToken.VALUE_NULL)) {
            return null;
        }
        // Any scalar value (String, Number, Boolean) is accepted as text
        String str = p.getValueAsString();
        if (str == null) {
            throw JSONObjectException.from(p, "Can only bind `char[]` from scalar value"
                    +" (String, Number or Boolean); not from "+_tokenDesc(p));
        }
        return str.toCharArray();
    }

    // @since 2.17
    protected Path _readPath(JsonParser p) throws IOException {
        if (p.hasToken(JsonToken.VALUE_NULL)) {
            return null;
        }
        String v = p.getValueAsString();
        try {
            return Paths.get(v);
        } catch (Exception e) {
            throw new JSONObjectException("Failed to bind `java.nio.file.Path` from value '"+v+"'");
        }
    }

    /**
     * Helper method for primitive array readers: if current token is
     * {@code START_ARRAY}, advances to the first element and returns
     * {@code true}; if it is {@code VALUE_NULL}, returns {@code false}
     * (to indicate {@code null} array); otherwise throws exception.
     *
     * @since 2.24
     */
    protected boolean _startArray(JsonParser p) throws IOException {
        if (p.isExpectedStartArrayToken()) {
            p.nextToken();
            return true;
        }
        if (p.hasToken(JsonToken.VALUE_NULL)) {
            return false;
        }
        throw JSONObjectException.from(p, "Unexpected token %s; should get START_ARRAY", p.currentToken());
    }

    protected int[] _readIntArray(JsonParser p) throws IOException {
        if (!_startArray(p)) {
            return null;
        }

        final IntStream.Builder builder = IntStream.builder();
        int t = p.currentTokenId();

        // Tiny optimization
        if (t == JsonTokenId.ID_END_ARRAY) {
            return NO_INTS;
        }
        
        main_loop:
        while (true) {
            switch (t) {
            case JsonTokenId.ID_NUMBER_FLOAT:
            case JsonTokenId.ID_NUMBER_INT:
            case JsonTokenId.ID_NULL:
                builder.add(p.getValueAsInt());
                break;
            case JsonTokenId.ID_END_ARRAY:
                break main_loop;
            default:
                throw JSONObjectException.from(p, "Failed to bind `int` element of `int[]` from value: "+
                        _tokenDesc(p));
            }
            p.nextToken();
            t = p.currentTokenId();
        }
        return builder.build().toArray();
    }

    protected long[] _readLongArray(JsonParser p) throws IOException {
        if (!_startArray(p)) {
            return null;
        }

        final LongStream.Builder builder = LongStream.builder();
        int t = p.currentTokenId();

        // Tiny optimization
        if (t == JsonTokenId.ID_END_ARRAY) {
            return NO_LONGS;
        }
        
        main_loop:
        while (true) {
            switch (t) {
            case JsonTokenId.ID_NUMBER_FLOAT:
            case JsonTokenId.ID_NUMBER_INT:
            case JsonTokenId.ID_NULL:
                builder.add(p.getValueAsLong());
                break;
            case JsonTokenId.ID_END_ARRAY:
                break main_loop;
            default:
                throw JSONObjectException.from(p, "Failed to bind `long` element of `long[]` from value: "+
                        _tokenDesc(p));
            }
            p.nextToken();
            t = p.currentTokenId();
        }
        return builder.build().toArray();
    }

    protected long _fetchLong(JsonParser p) throws IOException
    {
        JsonToken t = p.currentToken();
        if (t == JsonToken.VALUE_NUMBER_INT) {
            return p.getLongValue();
        }
        throw JSONObjectException.from(p, "Can not get long numeric value from JSON (to construct "
                +_valueTypeDesc()+") from "+_tokenDesc(p, t));
    }

    protected double[] _readDoubleArray(JsonParser p) throws IOException {
        if (!_startArray(p)) {
            return null;
        }

        final DoubleStream.Builder builder = DoubleStream.builder();
        int t = p.currentTokenId();

        if (t == JsonTokenId.ID_END_ARRAY) {
            return NO_DOUBLES;
        }

        main_loop:
        while (true) {
            switch (t) {
            case JsonTokenId.ID_NUMBER_FLOAT:
            case JsonTokenId.ID_NUMBER_INT:
            case JsonTokenId.ID_NULL:
                builder.add(p.getValueAsDouble());
                break;
            case JsonTokenId.ID_END_ARRAY:
                break main_loop;
            default:
                throw JSONObjectException.from(p, "Failed to bind `double` element of `double[]` from value: "+
                        _tokenDesc(p));
            }
            p.nextToken();
            t = p.currentTokenId();
        }
        return builder.build().toArray();
    }

    // @since 2.21
    protected boolean[] _readBooleanArray(JsonParser p) throws IOException {
        if (!_startArray(p)) {
            return null;
        }

        int t = p.currentTokenId();

        if (t == JsonTokenId.ID_END_ARRAY) {
            return NO_BOOLEANS;
        }

        final BooleanArrayBuilder builder = new BooleanArrayBuilder();

        main_loop:
        while (true) {
            switch (t) {
            case JsonTokenId.ID_TRUE:
            case JsonTokenId.ID_FALSE:
            case JsonTokenId.ID_NULL:
                builder.add(p.getValueAsBoolean());
                break;
            case JsonTokenId.ID_END_ARRAY:
                break main_loop;
            default:
                throw JSONObjectException.from(p, "Failed to bind `boolean` element of `boolean[]` from value: "+
                        _tokenDesc(p));
            }
            p.nextToken();
            t = p.currentTokenId();
        }
        return builder.toArray();
    }

    // @since 2.21
    protected short[] _readShortArray(JsonParser p) throws IOException {
        if (!_startArray(p)) {
            return null;
        }

        int t = p.currentTokenId();

        if (t == JsonTokenId.ID_END_ARRAY) {
            return NO_SHORTS;
        }

        final ShortArrayBuilder builder = new ShortArrayBuilder();

        main_loop:
        while (true) {
            switch (t) {
            case JsonTokenId.ID_NUMBER_FLOAT:
            case JsonTokenId.ID_NUMBER_INT:
            case JsonTokenId.ID_NULL:
                builder.add(_readShort(p));
                break;
            case JsonTokenId.ID_END_ARRAY:
                break main_loop;
            default:
                throw JSONObjectException.from(p, "Failed to bind `short` element of `short[]` from value: "+
                        _tokenDesc(p));
            }
            p.nextToken();
            t = p.currentTokenId();
        }
        return builder.toArray();
    }

    // @since 2.21
    protected float[] _readFloatArray(JsonParser p) throws IOException {
        if (!_startArray(p)) {
            return null;
        }

        int t = p.currentTokenId();

        if (t == JsonTokenId.ID_END_ARRAY) {
            return NO_FLOATS;
        }

        final FloatArrayBuilder builder = new FloatArrayBuilder();

        main_loop:
        while (true) {
            switch (t) {
            case JsonTokenId.ID_NUMBER_FLOAT:
            case JsonTokenId.ID_NUMBER_INT:
            case JsonTokenId.ID_NULL:
                builder.add((float) p.getValueAsDouble());
                break;
            case JsonTokenId.ID_END_ARRAY:
                break main_loop;
            default:
                throw JSONObjectException.from(p, "Failed to bind `float` element of `float[]` from value: "+
                        _tokenDesc(p));
            }
            p.nextToken();
            t = p.currentTokenId();
        }
        return builder.toArray();
    }

    /*
    /**********************************************************************
    /* Helper classes for primitive array building
    /**********************************************************************
     */

    /**
     * Simple builder for boolean arrays, similar to IntStream.Builder
     * but optimized for our specific use case.
     *
     * @since 2.21
     */
    private static class BooleanArrayBuilder {
        private boolean[] _buffer;
        private int _size;

        BooleanArrayBuilder() {
            _buffer = new boolean[16];
            _size = 0;
        }

        void add(boolean value) {
            if (_size >= _buffer.length) {
                _buffer = Arrays.copyOf(_buffer, _buffer.length * 2);
            }
            _buffer[_size++] = value;
        }

        boolean[] toArray() {
            if (_size == _buffer.length) {
                return _buffer;
            }
            return Arrays.copyOf(_buffer, _size);
        }
    }

    /**
     * Simple builder for short arrays, similar to IntStream.Builder
     * but optimized for our specific use case.
     *
     * @since 2.21
     */
    private static class ShortArrayBuilder {
        private short[] _buffer;
        private int _size;

        ShortArrayBuilder() {
            _buffer = new short[16];
            _size = 0;
        }

        void add(short value) {
            if (_size >= _buffer.length) {
                _buffer = Arrays.copyOf(_buffer, _buffer.length * 2);
            }
            _buffer[_size++] = value;
        }

        short[] toArray() {
            if (_size == _buffer.length) {
                return _buffer;
            }
            return Arrays.copyOf(_buffer, _size);
        }
    }

    /**
     * Simple builder for float arrays, similar to DoubleStream.Builder
     * but optimized for our specific use case.
     *
     * @since 2.21
     */
    private static class FloatArrayBuilder {
        private float[] _buffer;
        private int _size;

        FloatArrayBuilder() {
            _buffer = new float[16];
            _size = 0;
        }

        void add(float value) {
            if (_size >= _buffer.length) {
                _buffer = Arrays.copyOf(_buffer, _buffer.length * 2);
            }
            _buffer[_size++] = value;
        }

        float[] toArray() {
            if (_size == _buffer.length) {
                return _buffer;
            }
            return Arrays.copyOf(_buffer, _size);
        }
    }
}
