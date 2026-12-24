package com.landawn.abacus.util;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Checks aggregates and traversal through the sealed tuple APIs. */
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
}
