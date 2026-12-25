package com.landawn.abacus.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import com.landawn.abacus.util.Points.D2;
import com.landawn.abacus.util.Points.D3;

class PointsTest {

    // Unequal records may share a hash code. A hash-based collection must still distinguish them.
    private static void assertDistinctKeys(final Record... points) {
        final HashSet<Record> keys = new HashSet<>();
        for (final Record point : points) {
            assertTrue(keys.add(point), () -> "Duplicate key " + point);
        }
    }

    @Nested
    class D2BytePointTests {

        @ParameterizedTest
        @MethodSource("byteByteInputs")
        void byteByteOfPreservesEveryComponent(final byte x, final byte y, final byte value) {
            final D2.ByteBytePoint point = D2.ByteBytePoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> byteByteInputs() {
            return Stream.of(Arguments.of((byte) 10, (byte) 20, (byte) 5), Arguments.of((byte) 0, (byte) 0, (byte) 0),
                    Arguments.of((byte) -10, (byte) -20, (byte) -30), Arguments.of(Byte.MIN_VALUE, Byte.MAX_VALUE, (byte) 0),
                    Arguments.of(Byte.MIN_VALUE, Byte.MIN_VALUE, Byte.MIN_VALUE), Arguments.of(Byte.MAX_VALUE, Byte.MAX_VALUE, Byte.MAX_VALUE));
        }

        @Test
        void byteByteLimitsCompareUnequal() {
            final D2.ByteBytePoint minPoint = D2.ByteBytePoint.of(Byte.MIN_VALUE, Byte.MIN_VALUE, Byte.MIN_VALUE);
            final D2.ByteBytePoint maxPoint = D2.ByteBytePoint.of(Byte.MAX_VALUE, Byte.MAX_VALUE, Byte.MAX_VALUE);

            assertNotEquals(minPoint, maxPoint);
        }

        @ParameterizedTest
        @MethodSource("byteIntInputs")
        void byteIntOfPreservesEveryComponent(final byte x, final byte y, final int value) {
            final D2.ByteIntPoint point = D2.ByteIntPoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> byteIntInputs() {
            return Stream.of(Arguments.of((byte) 5, (byte) 10, 1000), Arguments.of((byte) 0, (byte) 0, 0),
                    Arguments.of((byte) -10, (byte) -20, Integer.MIN_VALUE), Arguments.of(Byte.MIN_VALUE, Byte.MAX_VALUE, Integer.MAX_VALUE));
        }

        @ParameterizedTest
        @MethodSource("byteLongInputs")
        void byteLongOfPreservesEveryComponent(final byte x, final byte y, final long value) {
            final D2.ByteLongPoint point = D2.ByteLongPoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> byteLongInputs() {
            return Stream.of(Arguments.of((byte) 1, (byte) 2, 1000L), Arguments.of((byte) 3, (byte) 7, 1_000_000_000L), Arguments.of((byte) 0, (byte) 0, 0L),
                    Arguments.of(Byte.MIN_VALUE, Byte.MIN_VALUE, Long.MIN_VALUE), Arguments.of(Byte.MAX_VALUE, Byte.MAX_VALUE, Long.MAX_VALUE));
        }

        @ParameterizedTest
        @MethodSource("byteDoubleInputs")
        void byteDoubleOfPreservesEveryComponent(final byte x, final byte y, final double value) {
            final D2.ByteDoublePoint point = D2.ByteDoublePoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> byteDoubleInputs() {
            return Stream.of(Arguments.of((byte) 2, (byte) 4, 3.14159), Arguments.of((byte) 0, (byte) 0, 0.0), Arguments.of((byte) -10, (byte) -20, -99.99),
                    Arguments.of((byte) 1, (byte) 2, -0.0), Arguments.of(Byte.MIN_VALUE, Byte.MAX_VALUE, Double.MIN_VALUE),
                    Arguments.of(Byte.MAX_VALUE, Byte.MIN_VALUE, Double.MAX_VALUE), Arguments.of((byte) 1, (byte) 2, Double.POSITIVE_INFINITY),
                    Arguments.of((byte) 1, (byte) 2, Double.NEGATIVE_INFINITY), Arguments.of(Byte.MIN_VALUE, Byte.MAX_VALUE, Double.NaN));
        }

        @ParameterizedTest
        @MethodSource("byteObjInputs")
        void byteObjOfPreservesEveryComponent(final byte x, final byte y, final Object value) {
            final D2.ByteObjPoint<Object> point = D2.ByteObjPoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertSame(value, point.value());
        }

        private static Stream<Arguments> byteObjInputs() {
            return Stream.of(Arguments.of((byte) 1, (byte) 2, "label"), Arguments.of((byte) 0, (byte) 0, ""), Arguments.of((byte) -5, (byte) 10, 42),
                    Arguments.of(Byte.MIN_VALUE, Byte.MAX_VALUE, null), Arguments.of((byte) 5, (byte) 10, List.of("a", "b", "c")));
        }
    }

    @Nested
    class D2IntPointTests {

        @ParameterizedTest
        @MethodSource("intByteInputs")
        void intByteOfPreservesEveryComponent(final int x, final int y, final byte value) {
            final D2.IntBytePoint point = D2.IntBytePoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> intByteInputs() {
            return Stream.of(Arguments.of(100, 200, (byte) 10), Arguments.of(0, 0, (byte) 0), Arguments.of(-100, -200, (byte) -30),
                    Arguments.of(Integer.MIN_VALUE, Integer.MAX_VALUE, Byte.MIN_VALUE), Arguments.of(Integer.MAX_VALUE, Integer.MIN_VALUE, Byte.MAX_VALUE));
        }

        @ParameterizedTest
        @MethodSource("intIntInputs")
        void intIntOfPreservesEveryComponent(final int x, final int y, final int value) {
            final D2.IntIntPoint point = D2.IntIntPoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> intIntInputs() {
            return Stream.of(Arguments.of(100, 200, 300), Arguments.of(0, 0, 0), Arguments.of(-10, -20, -30),
                    Arguments.of(Integer.MAX_VALUE, Integer.MIN_VALUE, 0), Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE),
                    Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE));
        }

        @Test
        void intIntLimitsAndComponentPermutationsRemainDistinct() {
            final D2.IntIntPoint minPoint = D2.IntIntPoint.of(Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE);
            final D2.IntIntPoint maxPoint = D2.IntIntPoint.of(Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE);

            assertNotEquals(minPoint, maxPoint);
            assertDistinctKeys(D2.IntIntPoint.of(1, 2, 3), D2.IntIntPoint.of(2, 1, 3), D2.IntIntPoint.of(3, 2, 1));
        }

        @ParameterizedTest
        @MethodSource("intLongInputs")
        void intLongOfPreservesEveryComponent(final int x, final int y, final long value) {
            final D2.IntLongPoint point = D2.IntLongPoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> intLongInputs() {
            return Stream.of(Arguments.of(50, 75, 10_000_000_000L), Arguments.of(0, 0, 0L), Arguments.of(-100, 200, -3000L),
                    Arguments.of(Integer.MIN_VALUE, Integer.MAX_VALUE, Long.MIN_VALUE), Arguments.of(Integer.MAX_VALUE, Integer.MIN_VALUE, Long.MAX_VALUE));
        }

        @ParameterizedTest
        @MethodSource("intDoubleInputs")
        void intDoubleOfPreservesEveryComponent(final int x, final int y, final double value) {
            final D2.IntDoublePoint point = D2.IntDoublePoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> intDoubleInputs() {
            return Stream.of(Arguments.of(10, 20, 30.5), Arguments.of(0, 0, 0.0), Arguments.of(-10, -20, -3.14159), Arguments.of(10, 20, 1.0E-4),
                    Arguments.of(1, 2, -0.0), Arguments.of(Integer.MIN_VALUE, Integer.MAX_VALUE, Double.NaN),
                    Arguments.of(Integer.MAX_VALUE, Integer.MIN_VALUE, Double.POSITIVE_INFINITY), Arguments.of(-1, -1, Double.NEGATIVE_INFINITY));
        }

        @ParameterizedTest
        @MethodSource("intObjInputs")
        void intObjOfPreservesEveryComponent(final int x, final int y, final Object value) {
            final D2.IntObjPoint<Object> point = D2.IntObjPoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertSame(value, point.value());
        }

        private static Stream<Arguments> intObjInputs() {
            return Stream.of(Arguments.of(10, 20, "label"), Arguments.of(0, 0, ""), Arguments.of(-100, 200, Integer.MAX_VALUE),
                    Arguments.of(Integer.MIN_VALUE, Integer.MAX_VALUE, null), Arguments.of(10, 20, List.of(1, 2, 3)));
        }

        @Test
        void intObjRetainsArrayReference() {
            final int[] payload = { 1, 2, 3 };
            final D2.IntObjPoint<int[]> point = D2.IntObjPoint.of(5, 10, payload);

            assertEquals(5, point.x());
            assertEquals(10, point.y());
            assertSame(payload, point.value());
        }
    }

    @Nested
    class D2LongPointTests {

        @ParameterizedTest
        @MethodSource("longByteInputs")
        void longByteOfPreservesEveryComponent(final long x, final long y, final byte value) {
            final D2.LongBytePoint point = D2.LongBytePoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> longByteInputs() {
            return Stream.of(Arguments.of(1_000_000L, 2_000_000L, (byte) 5), Arguments.of(0L, 0L, (byte) 0), Arguments.of(-1000L, -2000L, (byte) -50),
                    Arguments.of(Long.MIN_VALUE, Long.MAX_VALUE, Byte.MIN_VALUE), Arguments.of(Long.MAX_VALUE, Long.MIN_VALUE, Byte.MAX_VALUE));
        }

        @ParameterizedTest
        @MethodSource("longIntInputs")
        void longIntOfPreservesEveryComponent(final long x, final long y, final int value) {
            final D2.LongIntPoint point = D2.LongIntPoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> longIntInputs() {
            return Stream.of(Arguments.of(100L, 200L, 300), Arguments.of(0L, 0L, 0), Arguments.of(-100_000L, 200_000L, -300),
                    Arguments.of(Long.MIN_VALUE, Long.MAX_VALUE, Integer.MIN_VALUE), Arguments.of(Long.MAX_VALUE, Long.MIN_VALUE, Integer.MAX_VALUE));
        }

        @ParameterizedTest
        @MethodSource("longLongInputs")
        void longLongOfPreservesEveryComponent(final long x, final long y, final long value) {
            final D2.LongLongPoint point = D2.LongLongPoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> longLongInputs() {
            return Stream.of(Arguments.of(1000L, 2000L, 3000L), Arguments.of(0L, 0L, 0L),
                    Arguments.of(9223372036854775806L, -9223372036854775807L, 1_000_000_000_000L), Arguments.of(Long.MAX_VALUE, Long.MIN_VALUE, 0L),
                    Arguments.of(Long.MIN_VALUE, Long.MIN_VALUE, Long.MIN_VALUE), Arguments.of(Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE));
        }

        @Test
        void longLongLimitsCompareUnequal() {
            final D2.LongLongPoint minPoint = D2.LongLongPoint.of(Long.MIN_VALUE, Long.MIN_VALUE, Long.MIN_VALUE);
            final D2.LongLongPoint maxPoint = D2.LongLongPoint.of(Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE);

            assertNotEquals(minPoint, maxPoint);
        }

        @ParameterizedTest
        @MethodSource("longDoubleInputs")
        void longDoubleOfPreservesEveryComponent(final long x, final long y, final double value) {
            final D2.LongDoublePoint point = D2.LongDoublePoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> longDoubleInputs() {
            return Stream.of(Arguments.of(1_000_000L, 2_000_000L, 3.14159), Arguments.of(0L, 0L, 0.0), Arguments.of(-100L, -200L, -0.0),
                    Arguments.of(Long.MAX_VALUE, Long.MIN_VALUE, Double.MAX_VALUE), Arguments.of(Long.MIN_VALUE, Long.MAX_VALUE, Double.MIN_VALUE),
                    Arguments.of(100L, 200L, Double.POSITIVE_INFINITY), Arguments.of(100L, 200L, Double.NEGATIVE_INFINITY), Arguments.of(1L, 2L, Double.NaN));
        }

        @ParameterizedTest
        @MethodSource("longObjInputs")
        void longObjOfPreservesEveryComponent(final long x, final long y, final Object value) {
            final D2.LongObjPoint<Object> point = D2.LongObjPoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertSame(value, point.value());
        }

        private static Stream<Arguments> longObjInputs() {
            final Map<String, Integer> map = new HashMap<>();
            map.put("key", 42);
            return Stream.of(Arguments.of(1_000_000L, 2_000_000L, "marker"), Arguments.of(0L, 0L, Long.MAX_VALUE),
                    Arguments.of(Long.MIN_VALUE, Long.MAX_VALUE, null), Arguments.of(10L, 20L, map));
        }
    }

    @Nested
    class D2DoublePointTests {

        @ParameterizedTest
        @MethodSource("doubleByteInputs")
        void doubleByteOfPreservesEveryComponent(final double x, final double y, final byte value) {
            final D2.DoubleBytePoint point = D2.DoubleBytePoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> doubleByteInputs() {
            return Stream.of(Arguments.of(10.5, 20.7, (byte) 3), Arguments.of(0.0, -0.0, (byte) 0), Arguments.of(-10.5, -20.5, Byte.MIN_VALUE),
                    Arguments.of(Double.MAX_VALUE, Double.MIN_VALUE, Byte.MAX_VALUE),
                    Arguments.of(Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, (byte) 0), Arguments.of(Double.NaN, 2.5, (byte) 3));
        }

        @ParameterizedTest
        @MethodSource("doubleIntInputs")
        void doubleIntOfPreservesEveryComponent(final double x, final double y, final int value) {
            final D2.DoubleIntPoint point = D2.DoubleIntPoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> doubleIntInputs() {
            return Stream.of(Arguments.of(10.5, 20.7, 100), Arguments.of(0.0, -0.0, 0), Arguments.of(-1.5, 2.5, Integer.MIN_VALUE),
                    Arguments.of(1.0E-5, 2.0E-5, Integer.MAX_VALUE), Arguments.of(Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, 777),
                    Arguments.of(1.5, Double.NaN, 100));
        }

        @ParameterizedTest
        @MethodSource("doubleLongInputs")
        void doubleLongOfPreservesEveryComponent(final double x, final double y, final long value) {
            final D2.DoubleLongPoint point = D2.DoubleLongPoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> doubleLongInputs() {
            return Stream.of(Arguments.of(10.5, 20.7, 1_000_000_000L), Arguments.of(0.0, -0.0, 0L), Arguments.of(-100.5, -200.5, Long.MIN_VALUE),
                    Arguments.of(Double.MAX_VALUE, Double.MIN_VALUE, Long.MAX_VALUE), Arguments.of(Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, 1000L),
                    Arguments.of(Double.NaN, Double.NaN, 42L));
        }

        @ParameterizedTest
        @MethodSource("doubleDoubleInputs")
        void doubleDoubleOfPreservesEveryComponent(final double x, final double y, final double value) {
            final D2.DoubleDoublePoint point = D2.DoubleDoublePoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> doubleDoubleInputs() {
            return Stream.of(Arguments.of(10.5, 20.7, 30.9), Arguments.of(0.0, 0.0, 0.0), Arguments.of(-10.5, -20.5, -30.5),
                    Arguments.of(1.0E-308, 1.0E-307, 1.0E-306), Arguments.of(Double.MAX_VALUE, Double.MIN_VALUE, -Double.MAX_VALUE),
                    Arguments.of(Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.NaN), Arguments.of(Double.NaN, Double.POSITIVE_INFINITY, -0.0),
                    Arguments.of(Double.NaN, Double.NaN, Double.NaN));
        }

        @Test
        void doubleDoubleAllNaNAndSignedZeroMapSemantics() {
            final D2.DoubleDoublePoint nanPoint = D2.DoubleDoublePoint.of(Double.NaN, Double.NaN, Double.NaN);
            final D2.DoubleDoublePoint infPoint = D2.DoubleDoublePoint.of(Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY);

            assertNotEquals(nanPoint, infPoint);
            assertNotEquals(D2.DoubleDoublePoint.of(-0.0, 0.0, -0.0), D2.DoubleDoublePoint.of(0.0, -0.0, 0.0));

            final Map<D2.DoubleDoublePoint, String> map = new HashMap<>();
            map.put(nanPoint, "nan");
            map.put(D2.DoubleDoublePoint.of(0.0, 0.0, 1.0), "origin");

            assertEquals("nan", map.get(D2.DoubleDoublePoint.of(Double.NaN, Double.NaN, Double.NaN)));
            assertNull(map.get(D2.DoubleDoublePoint.of(-0.0, 0.0, 1.0)));
            assertEquals("origin", map.get(D2.DoubleDoublePoint.of(0.0, 0.0, 1.0)));
        }

        @ParameterizedTest
        @MethodSource("doubleObjInputs")
        void doubleObjOfPreservesEveryComponent(final double x, final double y, final Object value) {
            final D2.DoubleObjPoint<Object> point = D2.DoubleObjPoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertSame(value, point.value());
        }

        private static Stream<Arguments> doubleObjInputs() {
            final List<List<Integer>> nested = new ArrayList<>();
            nested.add(List.of(1, 2, 3));
            nested.add(List.of(4, 5, 6));

            return Stream.of(Arguments.of(10.5, 20.7, "location"), Arguments.of(0.0, -0.0, 42), Arguments.of(1.5, 2.5, Double.MAX_VALUE),
                    Arguments.of(Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, null), Arguments.of(Double.NaN, Double.NaN, "nan"),
                    Arguments.of(1.5, 2.5, nested));
        }
    }

    @Nested
    class D3BytePointTests {

        @ParameterizedTest
        @MethodSource("byteByteInputs")
        void byteByteOfPreservesEveryComponent(final byte x, final byte y, final byte z, final byte value) {
            final D3.ByteBytePoint point = D3.ByteBytePoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> byteByteInputs() {
            return Stream.of(Arguments.of((byte) 10, (byte) 20, (byte) 30, (byte) 5), Arguments.of((byte) 0, (byte) 0, (byte) 0, (byte) 0),
                    Arguments.of((byte) -10, (byte) -20, (byte) -30, (byte) -40), Arguments.of(Byte.MIN_VALUE, Byte.MAX_VALUE, (byte) 0, (byte) 0),
                    Arguments.of(Byte.MIN_VALUE, Byte.MIN_VALUE, Byte.MIN_VALUE, Byte.MIN_VALUE),
                    Arguments.of(Byte.MAX_VALUE, Byte.MAX_VALUE, Byte.MAX_VALUE, Byte.MAX_VALUE));
        }

        @Test
        void byteByteLimitsCompareUnequal() {
            final D3.ByteBytePoint minPoint = D3.ByteBytePoint.of(Byte.MIN_VALUE, Byte.MIN_VALUE, Byte.MIN_VALUE, Byte.MIN_VALUE);
            final D3.ByteBytePoint maxPoint = D3.ByteBytePoint.of(Byte.MAX_VALUE, Byte.MAX_VALUE, Byte.MAX_VALUE, Byte.MAX_VALUE);

            assertNotEquals(minPoint, maxPoint);
        }

        @ParameterizedTest
        @MethodSource("byteIntInputs")
        void byteIntOfPreservesEveryComponent(final byte x, final byte y, final byte z, final int value) {
            final D3.ByteIntPoint point = D3.ByteIntPoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> byteIntInputs() {
            return Stream.of(Arguments.of((byte) 5, (byte) 10, (byte) 15, 1000), Arguments.of((byte) 0, (byte) 0, (byte) 0, 0),
                    Arguments.of((byte) -1, (byte) -2, (byte) -3, Integer.MIN_VALUE),
                    Arguments.of(Byte.MIN_VALUE, Byte.MAX_VALUE, (byte) 0, Integer.MAX_VALUE));
        }

        @ParameterizedTest
        @MethodSource("byteLongInputs")
        void byteLongOfPreservesEveryComponent(final byte x, final byte y, final byte z, final long value) {
            final D3.ByteLongPoint point = D3.ByteLongPoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> byteLongInputs() {
            return Stream.of(Arguments.of((byte) 1, (byte) 2, (byte) 3, 1000L), Arguments.of((byte) 3, (byte) 7, (byte) 11, 1_000_000_000L),
                    Arguments.of((byte) 0, (byte) 0, (byte) 0, 0L), Arguments.of(Byte.MIN_VALUE, Byte.MIN_VALUE, Byte.MIN_VALUE, Long.MIN_VALUE),
                    Arguments.of(Byte.MAX_VALUE, Byte.MAX_VALUE, Byte.MAX_VALUE, Long.MAX_VALUE));
        }

        @ParameterizedTest
        @MethodSource("byteDoubleInputs")
        void byteDoubleOfPreservesEveryComponent(final byte x, final byte y, final byte z, final double value) {
            final D3.ByteDoublePoint point = D3.ByteDoublePoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> byteDoubleInputs() {
            return Stream.of(Arguments.of((byte) 2, (byte) 4, (byte) 6, 3.14159), Arguments.of((byte) 0, (byte) 0, (byte) 0, 0.0),
                    Arguments.of((byte) -1, (byte) -2, (byte) -3, -0.0), Arguments.of(Byte.MIN_VALUE, Byte.MAX_VALUE, (byte) 0, Double.MAX_VALUE),
                    Arguments.of((byte) 1, (byte) 2, (byte) 3, Double.POSITIVE_INFINITY), Arguments.of((byte) 1, (byte) 2, (byte) 3, Double.NEGATIVE_INFINITY),
                    Arguments.of(Byte.MIN_VALUE, Byte.MAX_VALUE, (byte) 0, Double.NaN));
        }

        @ParameterizedTest
        @MethodSource("byteObjInputs")
        void byteObjOfPreservesEveryComponent(final byte x, final byte y, final byte z, final Object value) {
            final D3.ByteObjPoint<Object> point = D3.ByteObjPoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertSame(value, point.value());
        }

        private static Stream<Arguments> byteObjInputs() {
            return Stream.of(Arguments.of((byte) 1, (byte) 2, (byte) 3, "voxel"), Arguments.of((byte) 0, (byte) 0, (byte) 0, ""),
                    Arguments.of((byte) -1, (byte) -2, (byte) -3, 42), Arguments.of(Byte.MIN_VALUE, Byte.MAX_VALUE, (byte) 0, null),
                    Arguments.of((byte) 1, (byte) 2, (byte) 3, List.of("a", "b", "c")));
        }
    }

    @Nested
    class D3IntPointTests {

        @ParameterizedTest
        @MethodSource("intByteInputs")
        void intByteOfPreservesEveryComponent(final int x, final int y, final int z, final byte value) {
            final D3.IntBytePoint point = D3.IntBytePoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> intByteInputs() {
            return Stream.of(Arguments.of(100, 200, 300, (byte) 50), Arguments.of(0, 0, 0, (byte) 0), Arguments.of(-100, -200, -300, Byte.MIN_VALUE),
                    Arguments.of(Integer.MIN_VALUE, Integer.MAX_VALUE, 0, Byte.MAX_VALUE));
        }

        @ParameterizedTest
        @MethodSource("intIntInputs")
        void intIntOfPreservesEveryComponent(final int x, final int y, final int z, final int value) {
            final D3.IntIntPoint point = D3.IntIntPoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> intIntInputs() {
            return Stream.of(Arguments.of(10, 20, 30, 100), Arguments.of(0, 0, 0, 0), Arguments.of(-10, -20, -30, -40),
                    Arguments.of(Integer.MAX_VALUE, Integer.MIN_VALUE, 0, 0),
                    Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE),
                    Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE));
        }

        @Test
        void intIntLimitsAndComponentPermutationsRemainDistinct() {
            final D3.IntIntPoint minPoint = D3.IntIntPoint.of(Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE);
            final D3.IntIntPoint maxPoint = D3.IntIntPoint.of(Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE);

            assertNotEquals(minPoint, maxPoint);
            assertDistinctKeys(D3.IntIntPoint.of(1, 2, 3, 4), D3.IntIntPoint.of(2, 1, 3, 4), D3.IntIntPoint.of(1, 2, 4, 3), D3.IntIntPoint.of(4, 3, 2, 1));
        }

        @ParameterizedTest
        @MethodSource("intLongInputs")
        void intLongOfPreservesEveryComponent(final int x, final int y, final int z, final long value) {
            final D3.IntLongPoint point = D3.IntLongPoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> intLongInputs() {
            return Stream.of(Arguments.of(10, 20, 30, 5000L), Arguments.of(0, 0, 0, 0L), Arguments.of(-10, -20, -30, Long.MIN_VALUE),
                    Arguments.of(Integer.MIN_VALUE, Integer.MAX_VALUE, 0, Long.MAX_VALUE));
        }

        @ParameterizedTest
        @MethodSource("intDoubleInputs")
        void intDoubleOfPreservesEveryComponent(final int x, final int y, final int z, final double value) {
            final D3.IntDoublePoint point = D3.IntDoublePoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> intDoubleInputs() {
            return Stream.of(Arguments.of(10, 20, 30, 40.5), Arguments.of(0, 0, 0, 0.0), Arguments.of(-10, -20, -30, -0.0),
                    Arguments.of(Integer.MIN_VALUE, Integer.MAX_VALUE, 0, Double.NaN), Arguments.of(1, 2, 3, Double.POSITIVE_INFINITY),
                    Arguments.of(1, 2, 3, Double.NEGATIVE_INFINITY));
        }

        @ParameterizedTest
        @MethodSource("intObjInputs")
        void intObjOfPreservesEveryComponent(final int x, final int y, final int z, final Object value) {
            final D3.IntObjPoint<Object> point = D3.IntObjPoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertSame(value, point.value());
        }

        private static Stream<Arguments> intObjInputs() {
            return Stream.of(Arguments.of(10, 20, 30, "test"), Arguments.of(0, 0, 0, ""), Arguments.of(-10, -20, -30, Integer.MAX_VALUE),
                    Arguments.of(Integer.MIN_VALUE, Integer.MAX_VALUE, 0, null), Arguments.of(1, 2, 3, new int[] { 1, 2, 3 }));
        }
    }

    @Nested
    class D3LongPointTests {

        @ParameterizedTest
        @MethodSource("longByteInputs")
        void longByteOfPreservesEveryComponent(final long x, final long y, final long z, final byte value) {
            final D3.LongBytePoint point = D3.LongBytePoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> longByteInputs() {
            return Stream.of(Arguments.of(1000L, 2000L, 3000L, (byte) 100), Arguments.of(0L, 0L, 0L, (byte) 0),
                    Arguments.of(-1000L, -2000L, -3000L, Byte.MIN_VALUE), Arguments.of(Long.MIN_VALUE, Long.MAX_VALUE, 0L, Byte.MAX_VALUE));
        }

        @ParameterizedTest
        @MethodSource("longIntInputs")
        void longIntOfPreservesEveryComponent(final long x, final long y, final long z, final int value) {
            final D3.LongIntPoint point = D3.LongIntPoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> longIntInputs() {
            return Stream.of(Arguments.of(100L, 200L, 300L, 400), Arguments.of(0L, 0L, 0L, 0), Arguments.of(-500L, -1000L, -1500L, Integer.MIN_VALUE),
                    Arguments.of(Long.MIN_VALUE, Long.MAX_VALUE, 0L, Integer.MAX_VALUE));
        }

        @ParameterizedTest
        @MethodSource("longLongInputs")
        void longLongOfPreservesEveryComponent(final long x, final long y, final long z, final long value) {
            final D3.LongLongPoint point = D3.LongLongPoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> longLongInputs() {
            return Stream.of(Arguments.of(1000L, 2000L, 3000L, 4000L), Arguments.of(0L, 0L, 0L, 0L), Arguments.of(-1000L, -2000L, -3000L, -4000L),
                    Arguments.of(Long.MAX_VALUE, Long.MIN_VALUE, 0L, 0L), Arguments.of(Long.MIN_VALUE, Long.MIN_VALUE, Long.MIN_VALUE, Long.MIN_VALUE),
                    Arguments.of(Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE));
        }

        @Test
        void longLongLimitsCompareUnequal() {
            final D3.LongLongPoint minPoint = D3.LongLongPoint.of(Long.MIN_VALUE, Long.MIN_VALUE, Long.MIN_VALUE, Long.MIN_VALUE);
            final D3.LongLongPoint maxPoint = D3.LongLongPoint.of(Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE);

            assertNotEquals(minPoint, maxPoint);
        }

        @ParameterizedTest
        @MethodSource("longDoubleInputs")
        void longDoubleOfPreservesEveryComponent(final long x, final long y, final long z, final double value) {
            final D3.LongDoublePoint point = D3.LongDoublePoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> longDoubleInputs() {
            return Stream.of(Arguments.of(100L, 200L, 300L, 400.75), Arguments.of(0L, 0L, 0L, 0.0), Arguments.of(-100L, -200L, -300L, -0.0),
                    Arguments.of(Long.MIN_VALUE, Long.MAX_VALUE, 0L, Double.MAX_VALUE), Arguments.of(1L, 2L, 3L, Double.POSITIVE_INFINITY),
                    Arguments.of(1L, 2L, 3L, Double.NEGATIVE_INFINITY), Arguments.of(1L, 2L, 3L, Double.NaN));
        }

        @ParameterizedTest
        @MethodSource("longObjInputs")
        void longObjOfPreservesEveryComponent(final long x, final long y, final long z, final Object value) {
            final D3.LongObjPoint<Object> point = D3.LongObjPoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertSame(value, point.value());
        }

        private static Stream<Arguments> longObjInputs() {
            final Map<String, Integer> map = new HashMap<>();
            map.put("key", 42);
            return Stream.of(Arguments.of(10L, 20L, 30L, 42), Arguments.of(0L, 0L, 0L, "origin"), Arguments.of(Long.MIN_VALUE, Long.MAX_VALUE, 0L, null),
                    Arguments.of(10L, 20L, 30L, map));
        }
    }

    @Nested
    class D3DoublePointTests {

        @ParameterizedTest
        @MethodSource("doubleByteInputs")
        void doubleByteOfPreservesEveryComponent(final double x, final double y, final double z, final byte value) {
            final D3.DoubleBytePoint point = D3.DoubleBytePoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> doubleByteInputs() {
            return Stream.of(Arguments.of(10.5, 20.7, 30.9, (byte) 40), Arguments.of(0.0, -0.0, 0.0, (byte) 0),
                    Arguments.of(-10.5, -20.7, -30.9, Byte.MIN_VALUE), Arguments.of(Double.MAX_VALUE, Double.MIN_VALUE, -Double.MAX_VALUE, Byte.MAX_VALUE),
                    Arguments.of(Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.NaN, (byte) 1));
        }

        @ParameterizedTest
        @MethodSource("doubleIntInputs")
        void doubleIntOfPreservesEveryComponent(final double x, final double y, final double z, final int value) {
            final D3.DoubleIntPoint point = D3.DoubleIntPoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> doubleIntInputs() {
            return Stream.of(Arguments.of(1.1, 2.2, 3.3, 400), Arguments.of(0.0, -0.0, 0.0, 0), Arguments.of(-1.1, -2.2, -3.3, Integer.MIN_VALUE),
                    Arguments.of(Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.NaN, Integer.MAX_VALUE));
        }

        @ParameterizedTest
        @MethodSource("doubleLongInputs")
        void doubleLongOfPreservesEveryComponent(final double x, final double y, final double z, final long value) {
            final D3.DoubleLongPoint point = D3.DoubleLongPoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> doubleLongInputs() {
            return Stream.of(Arguments.of(5.5, 10.75, 15.25, 1_000_000L), Arguments.of(0.0, -0.0, 0.0, 0L), Arguments.of(-5.5, -10.75, -15.25, Long.MIN_VALUE),
                    Arguments.of(Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.NaN, Long.MAX_VALUE));
        }

        @ParameterizedTest
        @MethodSource("doubleDoubleInputs")
        void doubleDoubleOfPreservesEveryComponent(final double x, final double y, final double z, final double value) {
            final D3.DoubleDoublePoint point = D3.DoubleDoublePoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> doubleDoubleInputs() {
            return Stream.of(Arguments.of(10.5, 20.7, 30.9, 40.1), Arguments.of(0.0, 0.0, 0.0, 0.0), Arguments.of(-10.5, -20.7, -30.9, -40.1),
                    Arguments.of(Double.MAX_VALUE, Double.MIN_VALUE, -Double.MAX_VALUE, -0.0),
                    Arguments.of(Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, 0.0, Double.NaN),
                    Arguments.of(Double.NaN, Double.NaN, Double.NaN, Double.NaN));
        }

        @Test
        void doubleDoubleCanonicalConstructorAndFactoryPreserveRawNaNBits() {
            final long bits = 0xfff8_0000_0000_0042L;
            final double nan = Double.longBitsToDouble(bits);
            final D3.DoubleDoublePoint point = D3.DoubleDoublePoint.of(nan, -0.0, Double.POSITIVE_INFINITY, nan);
            final D3.DoubleDoublePoint equivalent = new D3.DoubleDoublePoint(Double.NaN, -0.0, Double.POSITIVE_INFINITY, Double.NaN);

            assertEquals(bits, Double.doubleToRawLongBits(point.x()));
            assertEquals(bits, Double.doubleToRawLongBits(point.value()));
            assertEquals(equivalent, point);
            assertEquals(equivalent.hashCode(), point.hashCode());
            assertNotEquals(D3.DoubleDoublePoint.of(nan, 0.0, Double.POSITIVE_INFINITY, nan), point);
        }

        @Test
        void doubleDoubleToStringFormatsExtremesAndNonCanonicalNaN() {
            final double nan = Double.longBitsToDouble(0x7ff8_0000_0000_0001L);
            assertEquals("DoubleDoublePoint[x=" + Double.MAX_VALUE + ", y=" + Double.MIN_VALUE + ", z=" + -Double.MAX_VALUE + ", value=NaN]",
                    D3.DoubleDoublePoint.of(Double.MAX_VALUE, Double.MIN_VALUE, -Double.MAX_VALUE, nan).toString());
        }

        @ParameterizedTest
        @MethodSource("doubleObjInputs")
        void doubleObjOfPreservesEveryComponent(final double x, final double y, final double z, final Object value) {
            final D3.DoubleObjPoint<Object> point = D3.DoubleObjPoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertSame(value, point.value());
        }

        private static Stream<Arguments> doubleObjInputs() {
            return Stream.of(Arguments.of(1.5, 2.5, 3.5, "test"), Arguments.of(0.0, -0.0, 0.0, 42),
                    Arguments.of(Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.NaN, null),
                    Arguments.of(1.5, 2.5, 3.5, List.of(List.of(1, 2), List.of(3, 4))));
        }
    }
}
