package com.landawn.abacus.util;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Checks aggregates, traversal and defensive exports through the sealed tuple APIs. */
class TupleBaseAggregateTest {

    @Nested
    class BooleanForEachTests {

        @Test
        void forEachVisitsElementsInOrderAndSkipsAnEmptyTuple() {
            BooleanTuple<?> values = BooleanTuple.of(true, false, true);
            List<Boolean> seen = new ArrayList<>();

            values.forEach(value -> seen.add(value));

            assertEquals(List.of(true, false, true), seen);

            int[] calls = { 0 };
            BooleanTuple.of().forEach(value -> calls[0]++);
            assertEquals(0, calls[0]);
        }

        @Test
        void forEachRejectsANullActionAndStopsWhenTheActionFails() {
            BooleanTuple<?> values = BooleanTuple.of(true, false);
            List<Boolean> seen = new ArrayList<>();

            assertThrows(IllegalArgumentException.class, () -> values.forEach(null));
            assertThrows(IllegalArgumentException.class, () -> BooleanTuple.of().forEach(null));

            IllegalStateException failure = assertThrows(IllegalStateException.class, () -> values.forEach(value -> {
                seen.add(value);
                if (!value) {
                    throw new IllegalStateException("stop");
                }
            }));

            assertEquals("stop", failure.getMessage());
            assertEquals(List.of(true, false), seen);
        }
    }

    @Nested
    class ByteAggregateTests {

        @Test
        void emptyAggregatesReturnIdentityOrThrow() {
            ByteTuple<?> empty = ByteTuple.of();

            assertThrows(NoSuchElementException.class, empty::min);
            assertThrows(NoSuchElementException.class, empty::max);
            assertThrows(NoSuchElementException.class, empty::median);
            assertThrows(NoSuchElementException.class, empty::lowerMedian);
            assertEquals(0, empty.sum());
            assertTrue(empty.average().isEmpty());
        }

        @Test
        void aggregatesUseSignedOrderAndWidenTheSum() {
            ByteTuple<?> values = ByteTuple.of((byte) 5, (byte) -1, (byte) 2);
            ByteTuple<?> pair = ByteTuple.of((byte) 10, (byte) 30);

            assertEquals((byte) -1, values.min());
            assertEquals((byte) 5, values.max());
            assertEquals(6, values.sum());
            assertEquals(2.0, values.average().getAsDouble());
            assertEquals(2.0, values.median());
            assertEquals((byte) 2, values.lowerMedian());
            assertEquals(20.0, pair.median());
            assertEquals((byte) 10, pair.lowerMedian());
            assertArrayEquals(new byte[] { 5, -1, 2 }, values.toArray());
        }

        @Test
        void forEachVisitsElementsInOrder() {
            ByteTuple<?> values = ByteTuple.of((byte) 3, (byte) 1, (byte) 2);
            List<Byte> seen = new ArrayList<>();

            values.forEach(value -> seen.add(value));
            assertThrows(IllegalArgumentException.class, () -> values.forEach(null));

            assertEquals(List.of((byte) 3, (byte) 1, (byte) 2), seen);
        }
    }

    @Nested
    class CharAggregateTests {

        @Test
        void emptyAggregatesReturnIdentityOrThrow() {
            CharTuple<?> empty = CharTuple.of();

            assertThrows(NoSuchElementException.class, empty::min);
            assertThrows(NoSuchElementException.class, empty::max);
            assertThrows(NoSuchElementException.class, empty::median);
            assertThrows(NoSuchElementException.class, empty::lowerMedian);
            assertEquals(0, empty.sum());
            assertTrue(empty.average().isEmpty());
        }

        @Test
        void aggregatesOrderByUnsignedCodeUnit() {
            CharTuple<?> values = CharTuple.of('b', 'A', 'c');
            CharTuple<?> pair = CharTuple.of('d', 'b');

            assertEquals('A', values.min());
            assertEquals('c', values.max());
            assertEquals('A' + 'b' + 'c', values.sum());
            assertEquals(('A' + 'b' + 'c') / 3d, values.average().getAsDouble());
            assertEquals(98d, values.median());
            assertEquals('b', values.lowerMedian());
            assertEquals(99d, pair.median());
            assertEquals('b', pair.lowerMedian());
            assertEquals(32767.5d, CharTuple.of(Character.MAX_VALUE, Character.MIN_VALUE).median());
            assertArrayEquals(new char[] { 'b', 'A', 'c' }, values.toArray());
        }

        @Test
        void forEachVisitsCodeUnitsInOrder() {
            CharTuple<?> values = CharTuple.of('C', 'A', 'B');
            List<Character> seen = new ArrayList<>();

            values.forEach(value -> seen.add(value));
            assertThrows(IllegalArgumentException.class, () -> values.forEach(null));

            assertEquals(List.of('C', 'A', 'B'), seen);
        }
    }

    @Nested
    class ShortAggregateTests {

        @Test
        void emptyAggregatesReturnIdentityOrThrow() {
            ShortTuple<?> empty = ShortTuple.of();

            assertThrows(NoSuchElementException.class, empty::min);
            assertThrows(NoSuchElementException.class, empty::max);
            assertThrows(NoSuchElementException.class, empty::median);
            assertThrows(NoSuchElementException.class, empty::lowerMedian);
            assertEquals(0, empty.sum());
            assertTrue(empty.average().isEmpty());
        }

        @Test
        void aggregatesKeepValuesOutsideTheByteRange() {
            ShortTuple<?> values = ShortTuple.of((short) 30_000, (short) -30_000, (short) 1);
            ShortTuple<?> pair = ShortTuple.of((short) 10, (short) 30);

            assertEquals((short) -30_000, values.min());
            assertEquals((short) 30_000, values.max());
            assertEquals(1, values.sum());
            assertEquals(1.0 / 3.0, values.average().getAsDouble());
            assertEquals(1.0, values.median());
            assertEquals((short) 1, values.lowerMedian());
            assertEquals(20.0, pair.median());
            assertEquals((short) 10, pair.lowerMedian());
            assertArrayEquals(new short[] { 30_000, -30_000, 1 }, values.toArray());
        }

        @Test
        void forEachVisitsElementsInOrder() {
            ShortTuple<?> values = ShortTuple.of((short) 3, (short) 1, (short) 2);
            List<Short> seen = new ArrayList<>();

            values.forEach(value -> seen.add(value));
            assertThrows(IllegalArgumentException.class, () -> values.forEach(null));

            assertEquals(List.of((short) 3, (short) 1, (short) 2), seen);
        }
    }

    @Nested
    class IntAggregateTests {

        @Test
        void emptyAggregatesReturnIdentityOrThrow() {
            IntTuple<?> empty = IntTuple.of();

            assertThrows(NoSuchElementException.class, empty::min);
            assertThrows(NoSuchElementException.class, empty::max);
            assertThrows(NoSuchElementException.class, empty::median);
            assertThrows(NoSuchElementException.class, empty::lowerMedian);
            assertEquals(0, empty.sum());
            assertTrue(empty.average().isEmpty());
        }

        @Test
        void aggregatesSelectBySignedOrderWithoutChangingTheTuple() {
            IntTuple<?> values = IntTuple.of(30, 10, 20);
            IntTuple<?> even = IntTuple.of(8, 2, 6, 4);
            IntTuple<?> pair = IntTuple.of(-5, -1);

            assertEquals(10, values.min());
            assertEquals(30, values.max());
            assertEquals(60, values.sum());
            assertEquals(20.0, values.average().getAsDouble());
            assertEquals(20.0, values.median());
            assertEquals(20, values.lowerMedian());
            assertEquals(5.0, even.median());
            assertEquals(4, even.lowerMedian());
            assertEquals(-3.0, pair.median());
            assertEquals(-5, pair.lowerMedian());
            assertArrayEquals(new int[] { 30, 10, 20 }, values.toArray());
        }

        @Test
        void sumRejectsATotalThatDoesNotFitInAnInt() {
            assertThrows(ArithmeticException.class, () -> IntTuple.of(Integer.MAX_VALUE, 1).sum());
            assertThrows(ArithmeticException.class, () -> IntTuple.of(Integer.MIN_VALUE, -1).sum());
            assertEquals(Integer.MAX_VALUE, IntTuple.of(Integer.MAX_VALUE, Integer.MAX_VALUE).average().getAsDouble());
        }

        @Test
        void forEachVisitsElementsInOrderAndStopsWhenTheActionFails() {
            IntTuple<?> values = IntTuple.of(4, 5, 6);
            List<Integer> seen = new ArrayList<>();

            values.forEach(value -> seen.add(value));
            assertEquals(List.of(4, 5, 6), seen);
            assertThrows(IllegalArgumentException.class, () -> values.forEach(null));
            assertThrows(IllegalArgumentException.class, () -> IntTuple.of().forEach(null));

            seen.clear();
            IllegalStateException failure = assertThrows(IllegalStateException.class, () -> values.forEach(value -> {
                seen.add(value);
                if (value == 5) {
                    throw new IllegalStateException("stop");
                }
            }));

            assertEquals("stop", failure.getMessage());
            assertEquals(List.of(4, 5), seen);
        }
    }

    @Nested
    class LongAggregateTests {

        @Test
        void emptyAggregatesReturnIdentityOrThrow() {
            LongTuple<?> empty = LongTuple.of();

            assertThrows(NoSuchElementException.class, empty::min);
            assertThrows(NoSuchElementException.class, empty::max);
            assertThrows(NoSuchElementException.class, empty::median);
            assertThrows(NoSuchElementException.class, empty::lowerMedian);
            assertEquals(0L, empty.sum());
            assertTrue(empty.average().isEmpty());
        }

        @Test
        void aggregatesSelectBySignedOrderAndWrapTheSum() {
            LongTuple<?> values = LongTuple.of(30L, 10L, 20L);

            assertEquals(10L, values.min());
            assertEquals(30L, values.max());
            assertEquals(60L, values.sum());
            assertEquals(20.0, values.average().getAsDouble());
            assertEquals(20.0, values.median());
            assertEquals(20L, values.lowerMedian());
            assertEquals(25.0, LongTuple.of(10L, 20L, 30L, 40L).median());
            assertEquals(10L, LongTuple.of(10L, 40L).lowerMedian());
            assertEquals(Long.MIN_VALUE, LongTuple.of(Long.MAX_VALUE, 1L).sum());
            assertEquals(Long.MAX_VALUE, LongTuple.of(Long.MIN_VALUE, -1L).sum());
            assertArrayEquals(new long[] { 30L, 10L, 20L }, values.toArray());
        }

        @Test
        void forEachVisitsElementsInOrder() {
            LongTuple<?> values = LongTuple.of(3L, 1L, 2L);
            List<Long> seen = new ArrayList<>();

            values.forEach(value -> seen.add(value));
            assertThrows(IllegalArgumentException.class, () -> values.forEach(null));

            assertEquals(List.of(3L, 1L, 2L), seen);
        }
    }

    @Nested
    class FloatAggregateTests {

        @Test
        void emptyAggregatesReturnIdentityOrThrow() {
            FloatTuple<?> empty = FloatTuple.of();

            assertThrows(NoSuchElementException.class, empty::min);
            assertThrows(NoSuchElementException.class, empty::max);
            assertThrows(NoSuchElementException.class, empty::median);
            assertThrows(NoSuchElementException.class, empty::lowerMedian);
            assertEquals(0, Float.compare(0.0f, empty.sum()));
            assertEquals(0.0, empty.sumToDouble());
            assertTrue(empty.average().isEmpty());
        }

        @Test
        void aggregatesPropagateNaNAndOrderSignedZeros() {
            FloatTuple<?> values = FloatTuple.of(3.0f, 1.0f, 2.0f);
            FloatTuple<?> zeros = FloatTuple.of(0.0f, -0.0f);
            FloatTuple<?> nan = FloatTuple.of(1.0f, Float.NaN);

            assertEquals(0, Float.compare(1.0f, values.min()));
            assertEquals(0, Float.compare(3.0f, values.max()));
            assertEquals(0, Float.compare(6.0f, values.sum()));
            assertEquals(6.0, values.sumToDouble());
            assertEquals(2.0, values.average().getAsDouble());
            assertEquals(2.0, values.median());
            assertEquals(0, Float.compare(2.0f, values.lowerMedian()));
            assertEquals(2.5, FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f).median());
            assertEquals(0, Float.compare(1.0f, FloatTuple.of(1.0f, 4.0f).lowerMedian()));
            assertEquals(0, Float.compare(-0.0f, zeros.min()));
            assertEquals(0, Float.compare(0.0f, zeros.max()));
            assertEquals(0, Float.compare(0.0f, FloatTuple.of(-0.0f, -0.0f).sum()));
            assertTrue(Float.isNaN(nan.min()));
            assertTrue(Float.isNaN(nan.max()));
            assertTrue(Float.isNaN(nan.sum()));
            assertTrue(Double.isNaN(nan.sumToDouble()));
            assertTrue(Double.isNaN(FloatTuple.of(Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY).median()));
            assertEquals(0, Float.compare(Float.POSITIVE_INFINITY, FloatTuple.of(1.0f, Float.POSITIVE_INFINITY).sum()));
            assertArrayEquals(new float[] { 3.0f, 1.0f, 2.0f }, values.toArray());
        }

        @Test
        void singleElementMinDoesNotNeedASecondValue() {
            assertEquals(0, Float.compare(-4.5f, FloatTuple.of(-4.5f).min()));
            assertEquals(0, Float.compare(-4.5f, FloatTuple.of(-4.5f).max()));
        }

        @Test
        void forEachVisitsElementsInOrder() {
            FloatTuple<?> values = FloatTuple.of(3.0f, 1.0f, 2.0f);
            List<Float> seen = new ArrayList<>();

            values.forEach(value -> seen.add(value));
            assertThrows(IllegalArgumentException.class, () -> values.forEach(null));

            assertEquals(List.of(3.0f, 1.0f, 2.0f), seen);
        }
    }

    @Nested
    class DoubleAggregateTests {

        @Test
        void emptyAggregatesReturnIdentityOrThrow() {
            DoubleTuple<?> empty = DoubleTuple.of();

            assertThrows(NoSuchElementException.class, empty::min);
            assertThrows(NoSuchElementException.class, empty::max);
            assertThrows(NoSuchElementException.class, empty::median);
            assertThrows(NoSuchElementException.class, empty::lowerMedian);
            assertEquals(0, Double.compare(0.0, empty.sum()));
            assertTrue(empty.average().isEmpty());
        }

        @Test
        void aggregatesPropagateNaNAndKeepASingleSignedInfinity() {
            DoubleTuple<?> values = DoubleTuple.of(3.0, 1.0, 2.0);
            DoubleTuple<?> zeros = DoubleTuple.of(0.0, -0.0);
            DoubleTuple<?> nan = DoubleTuple.of(1.0, Double.NaN);
            DoubleTuple<?> overflow = DoubleTuple.of(Double.MAX_VALUE, Double.MAX_VALUE, Double.NEGATIVE_INFINITY);

            assertEquals(0, Double.compare(1.0, values.min()));
            assertEquals(0, Double.compare(3.0, values.max()));
            assertEquals(0, Double.compare(6.0, values.sum()));
            assertEquals(2.0, values.average().getAsDouble());
            assertEquals(2.0, values.median());
            assertEquals(0, Double.compare(2.0, values.lowerMedian()));
            assertEquals(2.5, DoubleTuple.of(1.0, 2.0, 3.0, 4.0).median());
            assertEquals(0, Double.compare(1.0, DoubleTuple.of(1.0, 4.0).lowerMedian()));
            assertEquals(0, Double.compare(-0.0, zeros.min()));
            assertEquals(0, Double.compare(0.0, zeros.max()));
            assertEquals(0, Double.compare(0.0, DoubleTuple.of(-0.0, -0.0).sum()));
            assertTrue(Double.isNaN(nan.min()));
            assertTrue(Double.isNaN(nan.max()));
            assertTrue(Double.isNaN(nan.sum()));
            assertEquals(0, Double.compare(Double.NEGATIVE_INFINITY, overflow.sum()));
            assertEquals(0, Double.compare(Double.NEGATIVE_INFINITY, overflow.average().getAsDouble()));
            assertEquals(Double.MAX_VALUE, DoubleTuple.of(Double.MAX_VALUE, Double.MAX_VALUE).average().getAsDouble());
            assertTrue(Double.isNaN(DoubleTuple.of(Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY).median()));
            assertArrayEquals(new double[] { 3.0, 1.0, 2.0 }, values.toArray());
        }

        @Test
        void singleElementMinDoesNotNeedASecondValue() {
            assertEquals(0, Double.compare(-4.5, DoubleTuple.of(-4.5).min()));
            assertEquals(0, Double.compare(-4.5, DoubleTuple.of(-4.5).max()));
        }

        @Test
        void forEachVisitsElementsInOrder() {
            DoubleTuple<?> values = DoubleTuple.of(3.0, 1.0, 2.0);
            List<Double> seen = new ArrayList<>();

            values.forEach(value -> seen.add(value));
            assertThrows(IllegalArgumentException.class, () -> values.forEach(null));

            assertEquals(List.of(3.0, 1.0, 2.0), seen);
        }
    }

    @Nested
    class ExportAndEqualityTests {

        @Test
        void booleanExportsAndEquality() {
            BooleanTuple<?> empty = BooleanTuple.of();
            BooleanTuple<?> single = BooleanTuple.of(true);
            BooleanTuple<?> triple = BooleanTuple.of(true, false, true);
            BooleanTuple.BooleanTuple3 tripleCopy = BooleanTuple.of(true, false, true);
            BooleanTuple.BooleanTuple3 tripleDiff = BooleanTuple.of(true, true, true);

            boolean[] exported = triple.toArray();
            assertArrayEquals(new boolean[] { true, false, true }, exported);
            assertNotSame(exported, triple.toArray());
            exported[0] = false;
            assertTrue(triple.toArray()[0]);
            assertArrayEquals(new boolean[0], empty.toArray());

            assertEquals(1, empty.hashCode());
            assertEquals(java.util.Arrays.hashCode(new boolean[] { true }), single.hashCode());
            assertEquals(java.util.Arrays.hashCode(new boolean[] { false }), BooleanTuple.of(false).hashCode());
            assertEquals(tripleCopy.hashCode(), triple.hashCode());

            assertTrue(triple.equals(triple));
            assertTrue(triple.equals(tripleCopy));
            assertFalse(triple.equals(tripleDiff));
            assertFalse(triple.equals(single));
            assertFalse(triple.equals(null));
            assertFalse(triple.equals("not a tuple"));
        }

        @Test
        void byteCharShortIntLongExportsAndEquality() {
            // ByteTuple
            ByteTuple<?> byteEmpty = ByteTuple.of();
            ByteTuple<?> bytePair = ByteTuple.of((byte) 1, (byte) -2);
            byte[] byteArr = bytePair.toArray();
            assertArrayEquals(new byte[] { 1, -2 }, byteArr);
            assertNotSame(byteArr, bytePair.toArray());
            assertArrayEquals(new byte[0], byteEmpty.toArray());
            assertEquals(1, byteEmpty.hashCode());
            assertEquals(java.util.Arrays.hashCode(new byte[] { 1, -2 }), bytePair.hashCode());
            assertTrue(bytePair.equals(bytePair));
            assertTrue(bytePair.equals(ByteTuple.of((byte) 1, (byte) -2)));
            assertFalse(bytePair.equals(ByteTuple.of((byte) 1, (byte) 3)));
            assertFalse(bytePair.equals(ByteTuple.of((byte) 1)));
            assertFalse(bytePair.equals(null));

            // CharTuple
            CharTuple<?> charEmpty = CharTuple.of();
            CharTuple<?> charPair = CharTuple.of('A', 'Z');
            char[] charArr = charPair.toArray();
            assertArrayEquals(new char[] { 'A', 'Z' }, charArr);
            assertNotSame(charArr, charPair.toArray());
            assertArrayEquals(new char[0], charEmpty.toArray());
            assertEquals(1, charEmpty.hashCode());
            assertEquals(java.util.Arrays.hashCode(new char[] { 'A', 'Z' }), charPair.hashCode());
            assertTrue(charPair.equals(charPair));
            assertTrue(charPair.equals(CharTuple.of('A', 'Z')));
            assertFalse(charPair.equals(CharTuple.of('A', 'B')));
            assertFalse(charPair.equals(CharTuple.of('A')));
            assertFalse(charPair.equals(null));

            // ShortTuple
            ShortTuple<?> shortEmpty = ShortTuple.of();
            ShortTuple<?> shortPair = ShortTuple.of((short) -5, (short) 9);
            short[] shortArr = shortPair.toArray();
            assertArrayEquals(new short[] { -5, 9 }, shortArr);
            assertNotSame(shortArr, shortPair.toArray());
            assertArrayEquals(new short[0], shortEmpty.toArray());
            assertEquals(1, shortEmpty.hashCode());
            assertEquals(java.util.Arrays.hashCode(new short[] { -5, 9 }), shortPair.hashCode());
            assertTrue(shortPair.equals(shortPair));
            assertTrue(shortPair.equals(ShortTuple.of((short) -5, (short) 9)));
            assertFalse(shortPair.equals(ShortTuple.of((short) -5, (short) 0)));
            assertFalse(shortPair.equals(ShortTuple.of((short) -5)));
            assertFalse(shortPair.equals(null));

            // IntTuple
            IntTuple<?> intEmpty = IntTuple.of();
            IntTuple<?> intPair = IntTuple.of(10, 20);
            int[] intArr = intPair.toArray();
            assertArrayEquals(new int[] { 10, 20 }, intArr);
            assertNotSame(intArr, intPair.toArray());
            assertArrayEquals(new int[0], intEmpty.toArray());
            assertEquals(1, intEmpty.hashCode());
            assertEquals(java.util.Arrays.hashCode(new int[] { 10, 20 }), intPair.hashCode());
            assertTrue(intPair.equals(intPair));
            assertTrue(intPair.equals(IntTuple.of(10, 20)));
            assertFalse(intPair.equals(IntTuple.of(10, 21)));
            assertFalse(intPair.equals(IntTuple.of(10)));
            assertFalse(intPair.equals(null));

            // LongTuple
            LongTuple<?> longEmpty = LongTuple.of();
            LongTuple<?> longPair = LongTuple.of(Long.MIN_VALUE, Long.MAX_VALUE);
            long[] longArr = longPair.toArray();
            assertArrayEquals(new long[] { Long.MIN_VALUE, Long.MAX_VALUE }, longArr);
            assertNotSame(longArr, longPair.toArray());
            assertArrayEquals(new long[0], longEmpty.toArray());
            assertEquals(1, longEmpty.hashCode());
            assertEquals(java.util.Arrays.hashCode(new long[] { Long.MIN_VALUE, Long.MAX_VALUE }), longPair.hashCode());
            assertTrue(longPair.equals(longPair));
            assertTrue(longPair.equals(LongTuple.of(Long.MIN_VALUE, Long.MAX_VALUE)));
            assertFalse(longPair.equals(LongTuple.of(Long.MIN_VALUE, 0L)));
            assertFalse(longPair.equals(LongTuple.of(Long.MIN_VALUE)));
            assertFalse(longPair.equals(null));
        }

        @Test
        void floatAndDoubleExportsAndEqualityHandleSignedZeroAndNaN() {
            // FloatTuple
            FloatTuple<?> floatEmpty = FloatTuple.of();
            FloatTuple<?> floatNaN = FloatTuple.of(Float.NaN, -0.0f);
            FloatTuple<?> floatPayloadNaN = FloatTuple.of(Float.intBitsToFloat(0x7fc00001), -0.0f);
            float[] floatArr = floatNaN.toArray();
            assertEquals(2, floatArr.length);
            assertNotSame(floatArr, floatNaN.toArray());
            assertArrayEquals(new float[0], floatEmpty.toArray());
            assertEquals(1, floatEmpty.hashCode());
            assertEquals(31 * (31 + mixHash(Float.hashCode(Float.NaN))) + mixHash(Float.hashCode(-0.0f)), floatNaN.hashCode());
            assertEquals(floatNaN.hashCode(), floatPayloadNaN.hashCode());
            assertNotEquals(FloatTuple.of(0.0f).hashCode(), FloatTuple.of(-0.0f).hashCode());
            assertTrue(floatNaN.equals(floatNaN));
            assertTrue(floatNaN.equals(floatPayloadNaN));
            assertFalse(floatNaN.equals(FloatTuple.of(Float.NaN, 0.0f)));
            assertFalse(floatNaN.equals(FloatTuple.of(Float.NaN)));
            assertFalse(floatNaN.equals(null));

            // DoubleTuple
            DoubleTuple<?> doubleEmpty = DoubleTuple.of();
            DoubleTuple<?> doubleNaN = DoubleTuple.of(Double.NaN, -0.0);
            DoubleTuple<?> doublePayloadNaN = DoubleTuple.of(Double.longBitsToDouble(0x7ff8000000000001L), -0.0);
            double[] doubleArr = doubleNaN.toArray();
            assertEquals(2, doubleArr.length);
            assertNotSame(doubleArr, doubleNaN.toArray());
            assertArrayEquals(new double[0], doubleEmpty.toArray());
            assertEquals(1, doubleEmpty.hashCode());
            assertEquals(31 * (31 + mixHash(Double.hashCode(Double.NaN))) + mixHash(Double.hashCode(-0.0)), doubleNaN.hashCode());
            assertEquals(doubleNaN.hashCode(), doublePayloadNaN.hashCode());
            assertNotEquals(DoubleTuple.of(0.0).hashCode(), DoubleTuple.of(-0.0).hashCode());
            assertTrue(doubleNaN.equals(doubleNaN));
            assertTrue(doubleNaN.equals(doublePayloadNaN));
            assertFalse(doubleNaN.equals(DoubleTuple.of(Double.NaN, 0.0)));
            assertFalse(doubleNaN.equals(DoubleTuple.of(Double.NaN)));
            assertFalse(doubleNaN.equals(null));
        }

        private int mixHash(int h) {
            h ^= h >>> 16;
            h *= 0x85ebca6b;
            return h ^ (h >>> 13);
        }

        @Test
        void toStringAndStreamPreserveEncounterOrder() {
            assertEquals("()", BooleanTuple.of().toString());
            assertEquals("(true)", BooleanTuple.of(true).toString());
            assertEquals("(true, false, true)", BooleanTuple.of(true, false, true).toString());

            assertEquals("()", ByteTuple.of().toString());
            assertEquals("(1, -2, 3)", ByteTuple.of((byte) 1, (byte) -2, (byte) 3).toString());

            assertEquals("()", CharTuple.of().toString());
            assertEquals("(A, Z)", CharTuple.of('A', 'Z').toString());

            assertEquals("()", ShortTuple.of().toString());
            assertEquals("(-5, 9)", ShortTuple.of((short) -5, (short) 9).toString());

            assertEquals("()", IntTuple.of().toString());
            assertEquals("(10, 20, 30)", IntTuple.of(10, 20, 30).toString());

            assertEquals("()", LongTuple.of().toString());
            assertEquals("(" + Long.MIN_VALUE + ", " + Long.MAX_VALUE + ")", LongTuple.of(Long.MIN_VALUE, Long.MAX_VALUE).toString());

            assertEquals("()", FloatTuple.of().toString());
            assertEquals("(NaN, -0.0)", FloatTuple.of(Float.NaN, -0.0f).toString());

            assertEquals("()", DoubleTuple.of().toString());
            assertEquals("(NaN, -0.0, Infinity)", DoubleTuple.of(Double.NaN, -0.0, Double.POSITIVE_INFINITY).toString());

            final BooleanTuple<?> booleans = BooleanTuple.of(true, false, true);
            assertEquals(List.of(true, false, true), booleans.stream().toList());

            final IntTuple<?> ints = IntTuple.of(7, 8, 9);
            final int[] streamed = ints.stream().toArray();
            streamed[0] = 0;
            assertArrayEquals(new int[] { 7, 8, 9 }, ints.stream().toArray());
        }
    }
}
