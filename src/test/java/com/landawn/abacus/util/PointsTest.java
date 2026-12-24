package com.landawn.abacus.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.stream.Stream;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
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
    class D2ByteBytePointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void ofPreservesEveryComponent(byte x, byte y, byte value) {
            D2.ByteBytePoint point = D2.ByteBytePoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> factoryInputs() {
            return Stream.of(Arguments.of((byte) 10, (byte) 20, (byte) 5), Arguments.of((byte) 10, (byte) 20, (byte) 100),
                    Arguments.of(Byte.MIN_VALUE, Byte.MAX_VALUE, (byte) 0), Arguments.of((byte) -10, (byte) -20, (byte) -30),
                    Arguments.of((byte) 0, (byte) 0, (byte) 0), Arguments.of((byte) -10, (byte) -20, (byte) -100),
                    Arguments.of(Byte.MAX_VALUE, Byte.MAX_VALUE, Byte.MAX_VALUE), Arguments.of((byte) 10, (byte) 20, (byte) 30));
        }

        @Test
        void ofPreservesDistinctByteLimits() {
            D2.ByteBytePoint minPoint = D2.ByteBytePoint.of(Byte.MIN_VALUE, Byte.MIN_VALUE, Byte.MIN_VALUE);
            D2.ByteBytePoint maxPoint = D2.ByteBytePoint.of(Byte.MAX_VALUE, Byte.MAX_VALUE, Byte.MAX_VALUE);

            assertEquals(Byte.MIN_VALUE, minPoint.x());
            assertEquals(Byte.MIN_VALUE, minPoint.y());
            assertEquals(Byte.MIN_VALUE, minPoint.value());

            assertEquals(Byte.MAX_VALUE, maxPoint.x());
            assertEquals(Byte.MAX_VALUE, maxPoint.y());
            assertEquals(Byte.MAX_VALUE, maxPoint.value());

            assertFalse(minPoint.equals(maxPoint));
        }

        @ParameterizedTest
        @CsvSource({ "5, 10, 15", "10, 20, 30", "1, 2, 3" })
        void equalPointsHaveEqualHashes(byte x, byte y, byte value) {
            final var first = D2.ByteBytePoint.of(x, y, value);
            final var second = D2.ByteBytePoint.of(x, y, value);

            assertEquals(first.hashCode(), second.hashCode());
        }

        @Test
        void repeatedHashCallsAreConsistent() {
            D2.ByteBytePoint point = D2.ByteBytePoint.of((byte) 5, (byte) 10, (byte) 15);
            int hash1 = point.hashCode();
            int hash2 = point.hashCode();

            assertEquals(hash1, hash2);
        }

        @Test
        void differentPayloadsRemainDistinctKeys() {
            D2.ByteBytePoint p1 = D2.ByteBytePoint.of((byte) 10, (byte) 20, (byte) 30);
            D2.ByteBytePoint p2 = D2.ByteBytePoint.of((byte) 10, (byte) 20, (byte) 31);
            assertDistinctKeys(p1, p2);
        }

        @ParameterizedTest
        @MethodSource("formattedPoints")
        void toStringShowsEveryComponentInOrder(D2.ByteBytePoint point, String expected) {
            assertEquals(expected, point.toString());
        }

        private static Stream<Arguments> formattedPoints() {
            return Stream.of(Arguments.of(D2.ByteBytePoint.of((byte) 10, (byte) 20, (byte) 30), "ByteBytePoint[x=10, y=20, value=30]"),
                    Arguments.of(D2.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 3), "ByteBytePoint[x=1, y=2, value=3]"),
                    Arguments.of(D2.ByteBytePoint.of((byte) -128, (byte) 127, (byte) 0), "ByteBytePoint[x=-128, y=127, value=0]"));
        }

        @Test
        void equalityIsReflexiveAndIncludesThePayload() {
            D2.ByteBytePoint point1 = D2.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 3);
            D2.ByteBytePoint point2 = D2.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 3);
            D2.ByteBytePoint point3 = D2.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 4);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
            assertTrue(point1.equals(point1));
        }

        @Test
        void differentPayloadsCompareUnequal() {
            D2.ByteBytePoint p1 = D2.ByteBytePoint.of((byte) 10, (byte) 20, (byte) 30);
            D2.ByteBytePoint p2 = D2.ByteBytePoint.of((byte) 10, (byte) 20, (byte) 31);
            assertFalse(p1.equals(p2));
        }

        @Test
        void rejectsNonPointObjects() {
            D2.ByteBytePoint p = D2.ByteBytePoint.of((byte) 10, (byte) 20, (byte) 30);
            assertFalse(p.equals("not a point"));
        }

        @Test
        void differentXCoordinatesCompareUnequal() {
            D2.ByteBytePoint point1 = D2.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 3);
            D2.ByteBytePoint point2 = D2.ByteBytePoint.of((byte) 10, (byte) 2, (byte) 3);

            assertFalse(point1.equals(point2));
        }

        @Test
        void differentYCoordinatesCompareUnequal() {
            D2.ByteBytePoint point1 = D2.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 3);
            D2.ByteBytePoint point2 = D2.ByteBytePoint.of((byte) 1, (byte) 20, (byte) 3);

            assertFalse(point1.equals(point2));
        }

        @Test
        void rejectsNull() {
            D2.ByteBytePoint p = D2.ByteBytePoint.of((byte) 10, (byte) 20, (byte) 30);
            assertFalse(p.equals(null));
        }

        @Test
        void separatelyConstructedPointsCompareEqual() {
            D2.ByteBytePoint p1 = D2.ByteBytePoint.of((byte) 10, (byte) 20, (byte) 30);
            D2.ByteBytePoint p2 = D2.ByteBytePoint.of((byte) 10, (byte) 20, (byte) 30);
            assertEquals(p1, p2);
            assertTrue(p1.equals(p2));
        }

        @Test
        void equalsItself() {
            D2.ByteBytePoint p = D2.ByteBytePoint.of((byte) 10, (byte) 20, (byte) 30);
            assertTrue(p.equals(p));
        }

        @Test
        void equalityDistinguishesPayloadNullAndUnrelatedTypes() {
            D2.ByteBytePoint point1 = D2.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 3);
            D2.ByteBytePoint point2 = D2.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 3);
            D2.ByteBytePoint point3 = D2.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 4);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
            assertTrue(point1.equals(point1));
            assertFalse(point1.equals(null));
            assertFalse(point1.equals("string"));
        }

        @Test
        void equalPointsShareAHashAndChangedPayloadsRemainDistinctKeys() {
            D2.ByteBytePoint point1 = D2.ByteBytePoint.of((byte) 5, (byte) 10, (byte) 15);
            D2.ByteBytePoint point2 = D2.ByteBytePoint.of((byte) 5, (byte) 10, (byte) 15);
            D2.ByteBytePoint point3 = D2.ByteBytePoint.of((byte) 5, (byte) 10, (byte) 16);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
            assertFalse(point1.equals(null));
            assertFalse(point1.equals("not a point"));
            assertTrue(point1.equals(point1));

            assertEquals(point1.hashCode(), point2.hashCode());
            assertDistinctKeys(point1, point3);
        }
    }

    @Nested
    class D2ByteIntPointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void ofPreservesEveryComponent(byte x, byte y, int value) {
            D2.ByteIntPoint point = D2.ByteIntPoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> factoryInputs() {
            return Stream.of(Arguments.of((byte) 5, (byte) 10, 100), Arguments.of((byte) 5, (byte) 10, 1000), Arguments.of((byte) 10, (byte) 20, 100),
                    Arguments.of((byte) 10, (byte) 20, Integer.MAX_VALUE), Arguments.of((byte) -10, (byte) -20, Integer.MIN_VALUE),
                    Arguments.of((byte) 10, (byte) 20, 1000), Arguments.of((byte) 10, (byte) 20, 300));
        }

        @ParameterizedTest
        @CsvSource({ "5, 10, 500", "1, 2, 100", "10, 20, 100" })
        void equalPointsHaveEqualHashes(byte x, byte y, int value) {
            final var first = D2.ByteIntPoint.of(x, y, value);
            final var second = D2.ByteIntPoint.of(x, y, value);

            assertEquals(first.hashCode(), second.hashCode());
        }

        @Test
        void differentPayloadsRemainDistinctKeys() {
            D2.ByteIntPoint point1 = D2.ByteIntPoint.of((byte) 1, (byte) 2, 100);
            D2.ByteIntPoint point2 = D2.ByteIntPoint.of((byte) 1, (byte) 2, 200);

            assertDistinctKeys(point1, point2);
        }

        @ParameterizedTest
        @MethodSource("formattedPoints")
        void toStringShowsEveryComponentInOrder(D2.ByteIntPoint point, String expected) {
            assertEquals(expected, point.toString());
        }

        private static Stream<Arguments> formattedPoints() {
            return Stream.of(Arguments.of(D2.ByteIntPoint.of((byte) 10, (byte) 20, 999), "ByteIntPoint[x=10, y=20, value=999]"),
                    Arguments.of(D2.ByteIntPoint.of((byte) 10, (byte) 20, 300), "ByteIntPoint[x=10, y=20, value=300]"),
                    Arguments.of(D2.ByteIntPoint.of((byte) 5, (byte) 10, 50), "ByteIntPoint[x=5, y=10, value=50]"));
        }

        @Test
        void equalityIncludesThePayload() {
            D2.ByteIntPoint point1 = D2.ByteIntPoint.of((byte) 1, (byte) 2, 300);
            D2.ByteIntPoint point2 = D2.ByteIntPoint.of((byte) 1, (byte) 2, 300);
            D2.ByteIntPoint point3 = D2.ByteIntPoint.of((byte) 1, (byte) 2, 400);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void rejectsNull() {
            D2.ByteIntPoint point = D2.ByteIntPoint.of((byte) 1, (byte) 2, 3);

            assertFalse(point.equals(null));
        }

        @Test
        void equalityIsReflexiveAndRejectsNullAndChangedPayloads() {
            D2.ByteIntPoint point1 = D2.ByteIntPoint.of((byte) 1, (byte) 2, 100);
            D2.ByteIntPoint point2 = D2.ByteIntPoint.of((byte) 1, (byte) 2, 100);
            D2.ByteIntPoint point3 = D2.ByteIntPoint.of((byte) 1, (byte) 2, 200);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
            assertTrue(point1.equals(point1));
            assertFalse(point1.equals(null));
        }

        @Test
        void matchingComponentsCompareEqual() {
            D2.ByteIntPoint p1 = D2.ByteIntPoint.of((byte) 10, (byte) 20, 100);
            D2.ByteIntPoint p2 = D2.ByteIntPoint.of((byte) 10, (byte) 20, 100);
            assertEquals(p1, p2);
        }

        @Test
        void equalPointsShareAHashAndChangedPayloadsRemainDistinctKeys() {
            D2.ByteIntPoint point1 = D2.ByteIntPoint.of((byte) 1, (byte) 2, 300);
            D2.ByteIntPoint point2 = D2.ByteIntPoint.of((byte) 1, (byte) 2, 300);
            D2.ByteIntPoint point3 = D2.ByteIntPoint.of((byte) 1, (byte) 2, 301);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
            assertTrue(point1.equals(point1));

            assertEquals(point1.hashCode(), point2.hashCode());
            assertDistinctKeys(point1, point3);
        }
    }

    @Nested
    class D2ByteLongPointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void ofPreservesEveryComponent(byte x, byte y, long value) {
            D2.ByteLongPoint point = D2.ByteLongPoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> factoryInputs() {
            return Stream.of(Arguments.of((byte) 3, (byte) 7, 1000000000L), Arguments.of((byte) 10, (byte) 20, 1000L),
                    Arguments.of((byte) 10, (byte) 20, Long.MAX_VALUE), Arguments.of((byte) -10, (byte) -20, Long.MIN_VALUE),
                    Arguments.of((byte) 5, (byte) 10, 0L), Arguments.of((byte) 10, (byte) 20, 1000000L), Arguments.of((byte) 10, (byte) 20, 3000L));
        }

        @ParameterizedTest
        @CsvSource({ "5, 10, 5000", "1, 2, 1000" })
        void equalPointsHaveEqualHashes(byte x, byte y, long value) {
            final var first = D2.ByteLongPoint.of(x, y, value);
            final var second = D2.ByteLongPoint.of(x, y, value);

            assertEquals(first.hashCode(), second.hashCode());
        }

        @ParameterizedTest
        @MethodSource("formattedPoints")
        void toStringShowsEveryComponentInOrder(D2.ByteLongPoint point, String expected) {
            assertEquals(expected, point.toString());
        }

        private static Stream<Arguments> formattedPoints() {
            return Stream.of(Arguments.of(D2.ByteLongPoint.of((byte) 10, (byte) 20, 99999L), "ByteLongPoint[x=10, y=20, value=99999]"),
                    Arguments.of(D2.ByteLongPoint.of((byte) -1, (byte) -2, -3L), "ByteLongPoint[x=-1, y=-2, value=-3]"),
                    Arguments.of(D2.ByteLongPoint.of((byte) 10, (byte) 20, 3000L), "ByteLongPoint[x=10, y=20, value=3000]"),
                    Arguments.of(D2.ByteLongPoint.of((byte) 5, (byte) 10, 500L), "ByteLongPoint[x=5, y=10, value=500]"));
        }

        @ParameterizedTest
        @CsvSource({ "1, 2, 3000, 4000", "1, 2, 1000, 2000" })
        void equalityIncludesThePayload(byte x, byte y, long value, long otherValue) {
            final var point = D2.ByteLongPoint.of(x, y, value);

            assertTrue(point.equals(D2.ByteLongPoint.of(x, y, value)));
            assertFalse(point.equals(D2.ByteLongPoint.of(x, y, otherValue)));
        }

        @Test
        void matchingComponentsCompareEqual() {
            D2.ByteLongPoint p1 = D2.ByteLongPoint.of((byte) 10, (byte) 20, 1000L);
            D2.ByteLongPoint p2 = D2.ByteLongPoint.of((byte) 10, (byte) 20, 1000L);
            assertEquals(p1, p2);
        }

        @Test
        void componentsDetermineEqualityHashAndText() {
            D2.ByteLongPoint point = D2.ByteLongPoint.of((byte) 10, (byte) 20, 1000L);

            assertEquals(10, point.x());
            assertEquals(20, point.y());
            assertEquals(1000L, point.value());

            D2.ByteLongPoint point2 = D2.ByteLongPoint.of((byte) 10, (byte) 20, 1000L);
            D2.ByteLongPoint point3 = D2.ByteLongPoint.of((byte) 10, (byte) 20, 1001L);

            assertTrue(point.equals(point2));
            assertFalse(point.equals(point3));
            assertEquals(point.hashCode(), point2.hashCode());
            assertDistinctKeys(point, point3);

            assertEquals("ByteLongPoint[x=10, y=20, value=1000]", point.toString());
        }
    }

    @Nested
    class D2ByteDoublePointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void ofPreservesEveryComponent(byte x, byte y, double value) {
            D2.ByteDoublePoint point = D2.ByteDoublePoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> factoryInputs() {
            return Stream.of(Arguments.of((byte) 2, (byte) 4, 3.14159), Arguments.of((byte) 10, (byte) 20, 100.5),
                    Arguments.of((byte) 10, (byte) 20, Double.MAX_VALUE), Arguments.of((byte) 10, (byte) 20, Double.MIN_VALUE),
                    Arguments.of((byte) 1, (byte) 2, Double.POSITIVE_INFINITY), Arguments.of((byte) 1, (byte) 2, Double.NEGATIVE_INFINITY),
                    Arguments.of((byte) 10, (byte) 20, 99.99), Arguments.of((byte) 0, (byte) 0, 0.0), Arguments.of((byte) 10, (byte) 20, -99.99),
                    Arguments.of((byte) 10, (byte) 20, 3.14));
        }

        @ParameterizedTest
        @CsvSource({ "5, 10, 50.5", "1, 2, 3.14" })
        void equalPointsHaveEqualHashes(byte x, byte y, double value) {
            final var first = D2.ByteDoublePoint.of(x, y, value);
            final var second = D2.ByteDoublePoint.of(x, y, value);

            assertEquals(first.hashCode(), second.hashCode());
        }

        @ParameterizedTest
        @MethodSource("formattedPoints")
        void toStringShowsEveryComponentInOrder(D2.ByteDoublePoint point, String expected) {
            assertEquals(expected, point.toString());
        }

        private static Stream<Arguments> formattedPoints() {
            return Stream.of(Arguments.of(D2.ByteDoublePoint.of((byte) 10, (byte) 20, 99.99), "ByteDoublePoint[x=10, y=20, value=99.99]"),
                    Arguments.of(D2.ByteDoublePoint.of((byte) 10, (byte) 20, 3.14), "ByteDoublePoint[x=10, y=20, value=3.14]"),
                    Arguments.of(D2.ByteDoublePoint.of((byte) 5, (byte) 10, 50.5), "ByteDoublePoint[x=5, y=10, value=50.5]"));
        }

        @Test
        void equalityIncludesThePayload() {
            D2.ByteDoublePoint point1 = D2.ByteDoublePoint.of((byte) 1, (byte) 2, 3.14);
            D2.ByteDoublePoint point2 = D2.ByteDoublePoint.of((byte) 1, (byte) 2, 3.14);
            D2.ByteDoublePoint point3 = D2.ByteDoublePoint.of((byte) 1, (byte) 2, 2.71);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void matchingComponentsCompareEqual() {
            D2.ByteDoublePoint p1 = D2.ByteDoublePoint.of((byte) 10, (byte) 20, 99.99);
            D2.ByteDoublePoint p2 = D2.ByteDoublePoint.of((byte) 10, (byte) 20, 99.99);
            assertEquals(p1, p2);
        }

        @Test
        void nanPayloadsCompareEqual() {
            D2.ByteDoublePoint point1 = D2.ByteDoublePoint.of((byte) 1, (byte) 2, Double.NaN);
            D2.ByteDoublePoint point2 = D2.ByteDoublePoint.of((byte) 1, (byte) 2, Double.NaN);

            assertTrue(point1.equals(point2));
        }

        @Test
        void signedZeroPayloadsCompareUnequal() {
            D2.ByteDoublePoint point1 = D2.ByteDoublePoint.of((byte) 1, (byte) 2, 0.0);
            D2.ByteDoublePoint point2 = D2.ByteDoublePoint.of((byte) 1, (byte) 2, -0.0);

            assertFalse(point1.equals(point2));
        }

        @Test
        void componentsDetermineEqualityHashAndText() {
            D2.ByteDoublePoint point = D2.ByteDoublePoint.of((byte) 5, (byte) 10, 15.5);

            assertEquals(5, point.x());
            assertEquals(10, point.y());
            assertEquals(15.5, point.value(), 0.001);

            D2.ByteDoublePoint point2 = D2.ByteDoublePoint.of((byte) 5, (byte) 10, 15.5);
            D2.ByteDoublePoint point3 = D2.ByteDoublePoint.of((byte) 5, (byte) 10, 15.6);

            assertTrue(point.equals(point2));
            assertFalse(point.equals(point3));
            assertEquals(point.hashCode(), point2.hashCode());

            assertEquals("ByteDoublePoint[x=5, y=10, value=15.5]", point.toString());
        }
    }

    @Nested
    class D2ByteObjPointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void ofPreservesEveryComponent(byte x, byte y, Object value) {
            D2.ByteObjPoint<Object> point = D2.ByteObjPoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> factoryInputs() {
            return Stream.of(Arguments.of((byte) 1, (byte) 2, "label"), Arguments.of((byte) 10, (byte) 20, "Test"), Arguments.of((byte) 10, (byte) 20, null),
                    Arguments.of((byte) 5, (byte) 10, "marker"), Arguments.of((byte) 5, (byte) 10, 42), Arguments.of((byte) 5, (byte) 10, null),
                    Arguments.of((byte) 10, (byte) 20, "test"));
        }

        @Test
        void ofPreservesAListOfStrings() {
            java.util.List<String> list = java.util.Arrays.asList("a", "b", "c");
            D2.ByteObjPoint<java.util.List<String>> point = D2.ByteObjPoint.of((byte) 5, (byte) 10, list);

            assertEquals(5, point.x());
            assertEquals(10, point.y());
            assertEquals(list, point.value());
        }

        @ParameterizedTest
        @CsvSource({ "5, 10, Value", "1, 2, test" })
        void equalPointsHaveEqualHashes(byte x, byte y, String value) {
            final var first = D2.ByteObjPoint.of(x, y, value);
            final var second = D2.ByteObjPoint.of(x, y, value);

            assertEquals(first.hashCode(), second.hashCode());
        }

        @Test
        void nullPayloadsHaveMatchingHashes() {
            D2.ByteObjPoint<String> point1 = D2.ByteObjPoint.of((byte) 1, (byte) 2, null);
            D2.ByteObjPoint<String> point2 = D2.ByteObjPoint.of((byte) 1, (byte) 2, null);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @ParameterizedTest
        @MethodSource("formattedPoints")
        void toStringShowsEveryComponentInOrder(D2.ByteObjPoint<?> point, String expected) {
            assertEquals(expected, point.toString());
        }

        private static Stream<Arguments> formattedPoints() {
            return Stream.of(Arguments.of(D2.ByteObjPoint.of((byte) 10, (byte) 20, 999), "ByteObjPoint[x=10, y=20, value=999]"),
                    Arguments.of(D2.ByteObjPoint.of((byte) 10, (byte) 20, "test"), "ByteObjPoint[x=10, y=20, value=test]"),
                    Arguments.of(D2.ByteObjPoint.of((byte) 5, (byte) 10, "test"), "ByteObjPoint[x=5, y=10, value=test]"),
                    Arguments.of(D2.ByteObjPoint.of((byte) 1, (byte) 2, null), "ByteObjPoint[x=1, y=2, value=null]"));
        }

        @ParameterizedTest
        @CsvSource({ "1, 2, ABC, XYZ", "1, 2, test, other" })
        void equalityIncludesThePayload(byte x, byte y, String value, String otherValue) {
            final var point = D2.ByteObjPoint.of(x, y, value);

            assertTrue(point.equals(D2.ByteObjPoint.of(x, y, value)));
            assertFalse(point.equals(D2.ByteObjPoint.of(x, y, otherValue)));
        }

        @Test
        void differentPayloadsCompareUnequal() {
            D2.ByteObjPoint<String> p1 = D2.ByteObjPoint.of((byte) 5, (byte) 10, "test1");
            D2.ByteObjPoint<String> p2 = D2.ByteObjPoint.of((byte) 5, (byte) 10, "test2");
            assertFalse(p1.equals(p2));
        }

        @Test
        void nullAndNonNullPayloadsCompareUnequal() {
            D2.ByteObjPoint<String> point1 = D2.ByteObjPoint.of((byte) 1, (byte) 2, "test");
            D2.ByteObjPoint<String> point2 = D2.ByteObjPoint.of((byte) 1, (byte) 2, null);

            assertFalse(point1.equals(point2));
        }

        @Test
        void matchingComponentsCompareEqual() {
            D2.ByteObjPoint<String> p1 = D2.ByteObjPoint.of((byte) 5, (byte) 10, "test");
            D2.ByteObjPoint<String> p2 = D2.ByteObjPoint.of((byte) 5, (byte) 10, "test");
            assertEquals(p1, p2);
        }

        @Test
        void nullPayloadsCompareEqual() {
            D2.ByteObjPoint<String> point1 = D2.ByteObjPoint.of((byte) 1, (byte) 2, null);
            D2.ByteObjPoint<String> point2 = D2.ByteObjPoint.of((byte) 1, (byte) 2, null);

            assertTrue(point1.equals(point2));
        }

        @Test
        void componentsAndEqualityHandleNullAndNonNullPayloads() {
            String value = "test string";
            D2.ByteObjPoint<String> point = D2.ByteObjPoint.of((byte) 1, (byte) 2, value);

            assertEquals(1, point.x());
            assertEquals(2, point.y());
            assertEquals(value, point.value());

            D2.ByteObjPoint<String> point1 = D2.ByteObjPoint.of((byte) 1, (byte) 2, "hello");
            D2.ByteObjPoint<String> point2 = D2.ByteObjPoint.of((byte) 1, (byte) 2, "hello");
            D2.ByteObjPoint<String> point3 = D2.ByteObjPoint.of((byte) 1, (byte) 2, "world");
            D2.ByteObjPoint<String> point4 = D2.ByteObjPoint.of((byte) 1, (byte) 2, null);
            D2.ByteObjPoint<String> point5 = D2.ByteObjPoint.of((byte) 1, (byte) 2, null);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
            assertFalse(point1.equals(point4));
            assertTrue(point4.equals(point5));

            assertEquals(point1.hashCode(), point2.hashCode());
            assertDistinctKeys(point1, point3);
            assertEquals(point4.hashCode(), point5.hashCode());

            assertEquals("ByteObjPoint[x=1, y=2, value=test string]", point.toString());
        }
    }

    @Nested
    class D2IntBytePointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void ofPreservesEveryComponent(int x, int y, byte value) {
            D2.IntBytePoint point = D2.IntBytePoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> factoryInputs() {
            return Stream.of(Arguments.of(100, 200, (byte) 10), Arguments.of(100, 200, (byte) 50),
                    Arguments.of(Integer.MAX_VALUE, Integer.MIN_VALUE, (byte) 50), Arguments.of(-100, -200, (byte) -30), Arguments.of(0, 0, (byte) 0),
                    Arguments.of(Integer.MAX_VALUE, Integer.MIN_VALUE, (byte) 0), Arguments.of(100, 200, (byte) 30));
        }

        @ParameterizedTest
        @CsvSource({ "10, 20, 30", "10, 20, 3" })
        void equalPointsHaveEqualHashes(int x, int y, byte value) {
            final var first = D2.IntBytePoint.of(x, y, value);
            final var second = D2.IntBytePoint.of(x, y, value);

            assertEquals(first.hashCode(), second.hashCode());
        }

        @ParameterizedTest
        @MethodSource("formattedPoints")
        void toStringShowsEveryComponentInOrder(D2.IntBytePoint point, String expected) {
            assertEquals(expected, point.toString());
        }

        private static Stream<Arguments> formattedPoints() {
            return Stream.of(Arguments.of(D2.IntBytePoint.of(100, 200, (byte) 99), "IntBytePoint[x=100, y=200, value=99]"),
                    Arguments.of(D2.IntBytePoint.of(100, 200, (byte) 30), "IntBytePoint[x=100, y=200, value=30]"),
                    Arguments.of(D2.IntBytePoint.of(100, 200, (byte) 50), "IntBytePoint[x=100, y=200, value=50]"));
        }

        @ParameterizedTest
        @CsvSource({ "1, 2, 3, 4", "10, 20, 3, 4" })
        void equalityIncludesThePayload(int x, int y, byte value, byte otherValue) {
            final var point = D2.IntBytePoint.of(x, y, value);

            assertTrue(point.equals(D2.IntBytePoint.of(x, y, value)));
            assertFalse(point.equals(D2.IntBytePoint.of(x, y, otherValue)));
        }

        @Test
        void equalsItself() {
            D2.IntBytePoint point = D2.IntBytePoint.of(10, 20, (byte) 30);

            assertTrue(point.equals(point));
        }

        @Test
        void matchingComponentsCompareEqual() {
            D2.IntBytePoint p1 = D2.IntBytePoint.of(100, 200, (byte) 50);
            D2.IntBytePoint p2 = D2.IntBytePoint.of(100, 200, (byte) 50);
            assertEquals(p1, p2);
        }

        @Test
        void componentsDetermineEqualityHashAndText() {
            D2.IntBytePoint point = D2.IntBytePoint.of(100, 200, (byte) 50);

            assertEquals(100, point.x());
            assertEquals(200, point.y());
            assertEquals(50, point.value());

            D2.IntBytePoint point2 = D2.IntBytePoint.of(100, 200, (byte) 50);
            D2.IntBytePoint point3 = D2.IntBytePoint.of(100, 200, (byte) 51);

            assertTrue(point.equals(point2));
            assertFalse(point.equals(point3));
            assertEquals(point.hashCode(), point2.hashCode());
            assertDistinctKeys(point, point3);

            assertEquals("IntBytePoint[x=100, y=200, value=50]", point.toString());
        }
    }

    @Nested
    class D2IntIntPointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void ofPreservesEveryComponent(int x, int y, int value) {
            D2.IntIntPoint point = D2.IntIntPoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> factoryInputs() {
            return Stream.of(Arguments.of(10, 20, 30), Arguments.of(10, 20, 100), Arguments.of(-10, -20, -30), Arguments.of(0, 0, 0),
                    Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE),
                    Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE), Arguments.of(-100, 200, 0), Arguments.of(1000000, 2000000, 3000000),
                    Arguments.of(100, 200, 300));
        }

        @Test
        void ofPreservesCoordinatesAndPathCost() {
            // From D2.IntIntPoint.of Javadoc: "Use in pathfinding with cost values"
            D2.IntIntPoint point = D2.IntIntPoint.of(100, 200, 300);
            assertEquals(100, point.x());
            assertEquals(200, point.y());
            assertEquals(300, point.value());

            D2.IntIntPoint pathNode = D2.IntIntPoint.of(5, 8, 15);
            assertEquals(5, pathNode.x());
            assertEquals(8, pathNode.y());
            assertEquals(15, pathNode.value());
        }

        @Test
        void creatingAnEqualPointPreservesTheOriginalComponents() {
            D2.IntIntPoint point1 = D2.IntIntPoint.of(1, 2, 3);
            D2.IntIntPoint point2 = D2.IntIntPoint.of(1, 2, 3);

            assertTrue(point1.equals(point2));
            assertEquals(1, point1.x());
            assertEquals(2, point1.y());
            assertEquals(3, point1.value());
        }

        @Test
        void d2ExposesTheFactoryAndCoordinateAccessor() {
            assertNotNull(D2.class);

            D2.IntIntPoint point = D2.IntIntPoint.of(1, 2, 3);
            assertEquals(1, point.x());
        }

        @Test
        void zeroComponentsArePreservedAndPrinted() {
            D2.IntIntPoint point = D2.IntIntPoint.of(0, 0, 0);

            assertEquals(0, point.x());
            assertEquals(0, point.y());
            assertEquals(0, point.value());
            assertEquals("IntIntPoint[x=0, y=0, value=0]", point.toString());
        }

        @Test
        void ofPreservesDistinctIntegerLimits() {
            D2.IntIntPoint minPoint = D2.IntIntPoint.of(Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE);
            D2.IntIntPoint maxPoint = D2.IntIntPoint.of(Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE);

            assertEquals(Integer.MIN_VALUE, minPoint.x());
            assertEquals(Integer.MIN_VALUE, minPoint.y());
            assertEquals(Integer.MIN_VALUE, minPoint.value());

            assertEquals(Integer.MAX_VALUE, maxPoint.x());
            assertEquals(Integer.MAX_VALUE, maxPoint.y());
            assertEquals(Integer.MAX_VALUE, maxPoint.value());

            assertFalse(minPoint.equals(maxPoint));
        }

        @ParameterizedTest
        @CsvSource({ "5, 10, 15", "10, 20, 30", "100, 200, 300" })
        void equalPointsHaveEqualHashes(int x, int y, int value) {
            final var first = D2.IntIntPoint.of(x, y, value);
            final var second = D2.IntIntPoint.of(x, y, value);

            assertEquals(first.hashCode(), second.hashCode());
        }

        @Test
        void permutingCoordinatesAndValueProducesDistinctKeys() {
            D2.IntIntPoint point1 = D2.IntIntPoint.of(1, 2, 3);
            D2.IntIntPoint point2 = D2.IntIntPoint.of(2, 1, 3);
            D2.IntIntPoint point3 = D2.IntIntPoint.of(3, 2, 1);

            assertDistinctKeys(point1, point2, point3);
        }

        @Test
        void differentPointsRemainDistinctKeys() {
            D2.IntIntPoint point1 = D2.IntIntPoint.of(1, 2, 3);
            D2.IntIntPoint point2 = D2.IntIntPoint.of(4, 5, 6);

            assertDistinctKeys(point1, point2);
        }

        @Test
        void changingAnyComponentProducesADistinctKey() {
            D2.IntIntPoint point1 = D2.IntIntPoint.of(10, 20, 30);
            D2.IntIntPoint point2 = D2.IntIntPoint.of(11, 20, 30);
            D2.IntIntPoint point3 = D2.IntIntPoint.of(10, 21, 30);
            D2.IntIntPoint point4 = D2.IntIntPoint.of(10, 20, 31);

            assertDistinctKeys(point1, point2, point3, point4);
        }

        @ParameterizedTest
        @MethodSource("formattedPoints")
        void toStringShowsEveryComponentInOrder(D2.IntIntPoint point, String expected) {
            assertEquals(expected, point.toString());
        }

        private static Stream<Arguments> formattedPoints() {
            return Stream.of(Arguments.of(D2.IntIntPoint.of(100, 200, 300), "IntIntPoint[x=100, y=200, value=300]"),
                    Arguments.of(D2.IntIntPoint.of(-10, -20, -30), "IntIntPoint[x=-10, y=-20, value=-30]"),
                    Arguments.of(D2.IntIntPoint.of(Integer.MIN_VALUE, Integer.MAX_VALUE, 0), "IntIntPoint[x=-2147483648, y=2147483647, value=0]"));
        }

        @ParameterizedTest
        @CsvSource({ "1, 2, 3, 4", "10, 20, 30, 40" })
        void equalityIncludesThePayload(int x, int y, int value, int otherValue) {
            final var point = D2.IntIntPoint.of(x, y, value);

            assertTrue(point.equals(D2.IntIntPoint.of(x, y, value)));
            assertFalse(point.equals(D2.IntIntPoint.of(x, y, otherValue)));
        }

        @Test
        void rejectsNull() {
            D2.IntIntPoint point = D2.IntIntPoint.of(1, 2, 3);

            assertFalse(point.equals(null));
        }

        @Test
        void equalsItself() {
            D2.IntIntPoint point = D2.IntIntPoint.of(10, 20, 30);

            assertTrue(point.equals(point));
        }

        @Test
        void rejectsNonPointObjects() {
            D2.IntIntPoint point = D2.IntIntPoint.of(1, 2, 3);

            assertFalse(point.equals("not a point"));
        }

        @Test
        void differentPayloadsCompareUnequal() {
            D2.IntIntPoint p1 = D2.IntIntPoint.of(100, 200, 300);
            D2.IntIntPoint p2 = D2.IntIntPoint.of(100, 200, 301);
            assertFalse(p1.equals(p2));
        }

        @Test
        void matchingComponentsCompareEqual() {
            D2.IntIntPoint p1 = D2.IntIntPoint.of(100, 200, 300);
            D2.IntIntPoint p2 = D2.IntIntPoint.of(100, 200, 300);
            assertEquals(p1, p2);
        }

        @Test
        void equalityAndKeyLookupDistinguishChangesToXOrPayload() {
            D2.IntIntPoint point1 = D2.IntIntPoint.of(10, 20, 30);
            D2.IntIntPoint point2 = D2.IntIntPoint.of(10, 20, 30);
            D2.IntIntPoint point3 = D2.IntIntPoint.of(10, 20, 31);
            D2.IntIntPoint point4 = D2.IntIntPoint.of(11, 20, 30);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
            assertFalse(point1.equals(point4));
            assertTrue(point1.equals(point1));

            assertEquals(point1.hashCode(), point2.hashCode());
            assertDistinctKeys(point1, point3, point4);
        }

        @Test
        void matchingComponentsProduceEqualPointsAndHashes() {
            D2.IntIntPoint point1 = D2.IntIntPoint.of(10, 20, 30);
            D2.IntIntPoint point2 = D2.IntIntPoint.of(10, 20, 30);

            assertTrue(point1.equals(point2));
            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void repeatedEqualityComparisonsAreConsistent() {
            D2.IntIntPoint point1 = D2.IntIntPoint.of(10, 20, 30);
            D2.IntIntPoint point2 = D2.IntIntPoint.of(10, 20, 30);

            boolean result1 = point1.equals(point2);
            boolean result2 = point1.equals(point2);

            assertEquals(result1, result2);
        }

        @Test
        void equalityIsSymmetric() {
            D2.IntIntPoint point1 = D2.IntIntPoint.of(10, 20, 30);
            D2.IntIntPoint point2 = D2.IntIntPoint.of(10, 20, 30);

            assertTrue(point1.equals(point2));
            assertTrue(point2.equals(point1));
        }

        @Test
        void equalityIsTransitive() {
            D2.IntIntPoint point1 = D2.IntIntPoint.of(10, 20, 30);
            D2.IntIntPoint point2 = D2.IntIntPoint.of(10, 20, 30);
            D2.IntIntPoint point3 = D2.IntIntPoint.of(10, 20, 30);

            assertTrue(point1.equals(point2));
            assertTrue(point2.equals(point3));
            assertTrue(point1.equals(point3));
        }
    }

    @Nested
    class D2IntLongPointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void ofPreservesEveryComponent(int x, int y, long value) {
            D2.IntLongPoint point = D2.IntLongPoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> factoryInputs() {
            return Stream.of(Arguments.of(50, 75, 10000000000L), Arguments.of(10, 20, 1000L), Arguments.of(100, 200, Long.MAX_VALUE),
                    Arguments.of(-100, -200, Long.MIN_VALUE), Arguments.of(-100, 200, -3000L), Arguments.of(100, 200, 1000000L), Arguments.of(100, 200, 3000L));
        }

        @ParameterizedTest
        @CsvSource({ "5, 10, 5000", "10, 20, 300" })
        void equalPointsHaveEqualHashes(int x, int y, long value) {
            final var first = D2.IntLongPoint.of(x, y, value);
            final var second = D2.IntLongPoint.of(x, y, value);

            assertEquals(first.hashCode(), second.hashCode());
        }

        @ParameterizedTest
        @MethodSource("formattedPoints")
        void toStringShowsEveryComponentInOrder(D2.IntLongPoint point, String expected) {
            assertEquals(expected, point.toString());
        }

        private static Stream<Arguments> formattedPoints() {
            return Stream.of(Arguments.of(D2.IntLongPoint.of(100, 200, 999999L), "IntLongPoint[x=100, y=200, value=999999]"),
                    Arguments.of(D2.IntLongPoint.of(100, 200, 3000L), "IntLongPoint[x=100, y=200, value=3000]"),
                    Arguments.of(D2.IntLongPoint.of(100, 200, 1000000L), "IntLongPoint[x=100, y=200, value=1000000]"));
        }

        @ParameterizedTest
        @CsvSource({ "1, 2, 3000, 4000", "10, 20, 300, 400" })
        void equalityIncludesThePayload(int x, int y, long value, long otherValue) {
            final var point = D2.IntLongPoint.of(x, y, value);

            assertTrue(point.equals(D2.IntLongPoint.of(x, y, value)));
            assertFalse(point.equals(D2.IntLongPoint.of(x, y, otherValue)));
        }

        @Test
        void matchingComponentsCompareEqual() {
            D2.IntLongPoint p1 = D2.IntLongPoint.of(100, 200, 1000000L);
            D2.IntLongPoint p2 = D2.IntLongPoint.of(100, 200, 1000000L);
            assertEquals(p1, p2);
        }

        @Test
        void componentsDetermineEqualityHashAndText() {
            D2.IntLongPoint point = D2.IntLongPoint.of(10, 20, 5000L);

            assertEquals(10, point.x());
            assertEquals(20, point.y());
            assertEquals(5000L, point.value());

            D2.IntLongPoint point2 = D2.IntLongPoint.of(10, 20, 5000L);
            D2.IntLongPoint point3 = D2.IntLongPoint.of(10, 20, 5001L);

            assertTrue(point.equals(point2));
            assertFalse(point.equals(point3));
            assertEquals(point.hashCode(), point2.hashCode());
            assertDistinctKeys(point, point3);

            assertEquals("IntLongPoint[x=10, y=20, value=5000]", point.toString());
        }
    }

    @Nested
    class D2IntDoublePointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void ofPreservesEveryComponent(int x, int y, double value) {
            D2.IntDoublePoint point = D2.IntDoublePoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> factoryInputs() {
            return Stream.of(Arguments.of(10, 20, 3.14159), Arguments.of(10, 20, 100.5), Arguments.of(10, 20, 1.0E-4), Arguments.of(10, 20, 999999.999999),
                    Arguments.of(-10, -20, -3.14159), Arguments.of(1, 2, Double.POSITIVE_INFINITY), Arguments.of(100, 200, 3.14159),
                    Arguments.of(100, 200, 3.14));
        }

        @ParameterizedTest
        @CsvSource({ "5, 10, 50.5", "10, 20, 3.14" })
        void equalPointsHaveEqualHashes(int x, int y, double value) {
            final var first = D2.IntDoublePoint.of(x, y, value);
            final var second = D2.IntDoublePoint.of(x, y, value);

            assertEquals(first.hashCode(), second.hashCode());
        }

        @ParameterizedTest
        @MethodSource("formattedPoints")
        void toStringShowsEveryComponentInOrder(D2.IntDoublePoint point, String expected) {
            assertEquals(expected, point.toString());
        }

        private static Stream<Arguments> formattedPoints() {
            return Stream.of(Arguments.of(D2.IntDoublePoint.of(100, 200, 99.99), "IntDoublePoint[x=100, y=200, value=99.99]"),
                    Arguments.of(D2.IntDoublePoint.of(100, 200, 3.14), "IntDoublePoint[x=100, y=200, value=3.14]"));
        }

        @ParameterizedTest
        @CsvSource({ "1, 2, 3.14, 2.71", "10, 20, 3.14, 2.71" })
        void equalityIncludesThePayload(int x, int y, double value, double otherValue) {
            final var point = D2.IntDoublePoint.of(x, y, value);

            assertTrue(point.equals(D2.IntDoublePoint.of(x, y, value)));
            assertFalse(point.equals(D2.IntDoublePoint.of(x, y, otherValue)));
        }

        @Test
        void matchingComponentsCompareEqual() {
            D2.IntDoublePoint p1 = D2.IntDoublePoint.of(100, 200, 3.14159);
            D2.IntDoublePoint p2 = D2.IntDoublePoint.of(100, 200, 3.14159);
            assertEquals(p1, p2);
        }

        @Test
        void nanPayloadsCompareEqual() {
            D2.IntDoublePoint point1 = D2.IntDoublePoint.of(1, 2, Double.NaN);
            D2.IntDoublePoint point2 = D2.IntDoublePoint.of(1, 2, Double.NaN);

            assertTrue(point1.equals(point2));
        }
    }

    @Nested
    class D2IntObjPointTests {

        @Test
        void ofPreservesAStringPayload() {
            String value = "test value";
            D2.IntObjPoint<String> point = D2.IntObjPoint.of(10, 20, value);

            assertEquals(10, point.x());
            assertEquals(20, point.y());
            assertEquals(value, point.value());
        }

        @Test
        void ofRetainsTheArrayReference() {
            int[] array = { 1, 2, 3 };
            D2.IntObjPoint<int[]> point = D2.IntObjPoint.of(5, 10, array);

            assertEquals(5, point.x());
            assertEquals(10, point.y());
            assertEquals(array, point.value());
        }

        @Test
        void ofPreservesListSize() {
            D2.IntObjPoint<java.util.List<String>> point = D2.IntObjPoint.of(10, 20, java.util.Arrays.asList("a", "b", "c"));
            assertEquals(3, point.value().size());
        }

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void ofPreservesEveryComponent(int x, int y, Object value) {
            D2.IntObjPoint<Object> point = D2.IntObjPoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> factoryInputs() {
            return Stream.of(Arguments.of(10, 20, "label"), Arguments.of(10, 20, "TestValue"), Arguments.of(10, 20, null),
                    Arguments.of(10, 20, Integer.MAX_VALUE), Arguments.of(-100, 200, "Test String"), Arguments.of(0, 0, ""), Arguments.of(10, 20, "marker"),
                    Arguments.of(100, 200, "test"));
        }

        @Test
        void ofPreservesAListOfIntegers() {
            java.util.List<Integer> list = java.util.Arrays.asList(1, 2, 3);
            D2.IntObjPoint<java.util.List<Integer>> point = D2.IntObjPoint.of(10, 20, list);

            assertEquals(10, point.x());
            assertEquals(20, point.y());
            assertEquals(list, point.value());
        }

        @ParameterizedTest
        @CsvSource({ "5, 10, ABC", "10, 20, test" })
        void equalPointsHaveEqualHashes(int x, int y, String value) {
            final var first = D2.IntObjPoint.of(x, y, value);
            final var second = D2.IntObjPoint.of(x, y, value);

            assertEquals(first.hashCode(), second.hashCode());
        }

        @ParameterizedTest
        @MethodSource("formattedPoints")
        void toStringShowsEveryComponentInOrder(D2.IntObjPoint<?> point, String expected) {
            assertEquals(expected, point.toString());
        }

        private static Stream<Arguments> formattedPoints() {
            return Stream.of(Arguments.of(D2.IntObjPoint.of(100, 200, 999), "IntObjPoint[x=100, y=200, value=999]"),
                    Arguments.of(D2.IntObjPoint.of(100, 200, "test"), "IntObjPoint[x=100, y=200, value=test]"),
                    Arguments.of(D2.IntObjPoint.of(10, 20, "test"), "IntObjPoint[x=10, y=20, value=test]"),
                    Arguments.of(D2.IntObjPoint.of(10, 20, null), "IntObjPoint[x=10, y=20, value=null]"));
        }

        @ParameterizedTest
        @CsvSource({ "1, 2, Value, Other", "10, 20, test, other" })
        void equalityIncludesThePayload(int x, int y, String value, String otherValue) {
            final var point = D2.IntObjPoint.of(x, y, value);

            assertTrue(point.equals(D2.IntObjPoint.of(x, y, value)));
            assertFalse(point.equals(D2.IntObjPoint.of(x, y, otherValue)));
        }

        @Test
        void distinctValuesWithEqualHashesRemainIndependentKeys() {
            // These two strings have the same specified String.hashCode().
            assertEquals("Aa".hashCode(), "BB".hashCode());
            final var map = new java.util.HashMap<D2.IntObjPoint<String>, Integer>();
            map.put(D2.IntObjPoint.of(1, 2, "Aa"), 10);
            map.put(D2.IntObjPoint.of(1, 2, "BB"), 20);
            assertEquals(2, map.size());
            assertEquals(10, map.get(D2.IntObjPoint.of(1, 2, "Aa")));
            assertEquals(20, map.get(D2.IntObjPoint.of(1, 2, "BB")));
        }

        @Test
        void matchingComponentsCompareEqual() {
            D2.IntObjPoint<String> p1 = D2.IntObjPoint.of(10, 20, "test");
            D2.IntObjPoint<String> p2 = D2.IntObjPoint.of(10, 20, "test");
            assertEquals(p1, p2);
        }

        @Test
        void equalityAndHashingHandleNullAndDistinctStringPayloads() {
            D2.IntObjPoint<String> point1 = D2.IntObjPoint.of(1, 2, "hello");
            D2.IntObjPoint<String> point2 = D2.IntObjPoint.of(1, 2, "hello");
            D2.IntObjPoint<String> point3 = D2.IntObjPoint.of(1, 2, "world");
            D2.IntObjPoint<String> point4 = D2.IntObjPoint.of(1, 2, null);
            D2.IntObjPoint<String> point5 = D2.IntObjPoint.of(1, 2, null);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
            assertFalse(point1.equals(point4));
            assertTrue(point4.equals(point5));

            assertEquals(point1.hashCode(), point2.hashCode());
            assertDistinctKeys(point1, point3);
            assertEquals(point4.hashCode(), point5.hashCode());
        }

        @Test
        void equalCustomPayloadsYieldEqualPointsAndHashes() {
            class CustomObject {
                int value;

                CustomObject(int value) {
                    this.value = value;
                }

                @Override
                public boolean equals(Object obj) {
                    if (obj instanceof CustomObject) {
                        return this.value == ((CustomObject) obj).value;
                    }
                    return false;
                }

                @Override
                public int hashCode() {
                    return value;
                }
            }

            CustomObject obj1 = new CustomObject(42);
            CustomObject obj2 = new CustomObject(42);

            D2.IntObjPoint<CustomObject> point1 = D2.IntObjPoint.of(10, 20, obj1);
            D2.IntObjPoint<CustomObject> point2 = D2.IntObjPoint.of(10, 20, obj2);

            assertTrue(point1.equals(point2));
            assertEquals(point1.hashCode(), point2.hashCode());
        }
    }

    @Nested
    class D2LongBytePointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void ofPreservesEveryComponent(long x, long y, byte value) {
            D2.LongBytePoint point = D2.LongBytePoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> factoryInputs() {
            return Stream.of(Arguments.of(1000000L, 2000000L, (byte) 5), Arguments.of(1000L, 2000L, (byte) 50),
                    Arguments.of(Long.MAX_VALUE, Long.MIN_VALUE, (byte) 50), Arguments.of(0L, 0L, (byte) 0), Arguments.of(-1000L, -2000L, (byte) -50),
                    Arguments.of(Long.MAX_VALUE, Long.MIN_VALUE, (byte) 0), Arguments.of(1000L, 2000L, (byte) 30));
        }

        @ParameterizedTest
        @CsvSource({ "100, 200, 30", "100, 200, 3" })
        void equalPointsHaveEqualHashes(long x, long y, byte value) {
            final var first = D2.LongBytePoint.of(x, y, value);
            final var second = D2.LongBytePoint.of(x, y, value);

            assertEquals(first.hashCode(), second.hashCode());
        }

        @ParameterizedTest
        @MethodSource("formattedPoints")
        void toStringShowsEveryComponentInOrder(D2.LongBytePoint point, String expected) {
            assertEquals(expected, point.toString());
        }

        private static Stream<Arguments> formattedPoints() {
            return Stream.of(Arguments.of(D2.LongBytePoint.of(1000L, 2000L, (byte) 99), "LongBytePoint[x=1000, y=2000, value=99]"),
                    Arguments.of(D2.LongBytePoint.of(1000L, 2000L, (byte) 30), "LongBytePoint[x=1000, y=2000, value=30]"),
                    Arguments.of(D2.LongBytePoint.of(1000L, 2000L, (byte) 50), "LongBytePoint[x=1000, y=2000, value=50]"));
        }

        @ParameterizedTest
        @CsvSource({ "10, 20, 3, 4", "100, 200, 3, 4" })
        void equalityIncludesThePayload(long x, long y, byte value, byte otherValue) {
            final var point = D2.LongBytePoint.of(x, y, value);

            assertTrue(point.equals(D2.LongBytePoint.of(x, y, value)));
            assertFalse(point.equals(D2.LongBytePoint.of(x, y, otherValue)));
        }

        @Test
        void matchingComponentsCompareEqual() {
            D2.LongBytePoint p1 = D2.LongBytePoint.of(1000L, 2000L, (byte) 50);
            D2.LongBytePoint p2 = D2.LongBytePoint.of(1000L, 2000L, (byte) 50);
            assertEquals(p1, p2);
        }

        @Test
        void componentsDetermineEqualityHashAndText() {
            D2.LongBytePoint point = D2.LongBytePoint.of(1000L, 2000L, (byte) 100);

            assertEquals(1000L, point.x());
            assertEquals(2000L, point.y());
            assertEquals(100, point.value());

            D2.LongBytePoint point2 = D2.LongBytePoint.of(1000L, 2000L, (byte) 100);
            D2.LongBytePoint point3 = D2.LongBytePoint.of(1000L, 2000L, (byte) 101);

            assertTrue(point.equals(point2));
            assertFalse(point.equals(point3));
            assertEquals(point.hashCode(), point2.hashCode());
            assertDistinctKeys(point, point3);

            assertEquals("LongBytePoint[x=1000, y=2000, value=100]", point.toString());
        }
    }

    @Nested
    class D2LongIntPointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void ofPreservesEveryComponent(long x, long y, int value) {
            D2.LongIntPoint point = D2.LongIntPoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> factoryInputs() {
            return Stream.of(Arguments.of(1000000L, 2000000L, 500), Arguments.of(1000L, 2000L, 100),
                    Arguments.of(Long.MAX_VALUE, Long.MIN_VALUE, Integer.MAX_VALUE), Arguments.of(-100000L, 200000L, -300), Arguments.of(0L, 0L, 0),
                    Arguments.of(1000L, 2000L, 500), Arguments.of(1000L, 2000L, 300));
        }

        @ParameterizedTest
        @CsvSource({ "100, 200, 300", "100, 200, 30" })
        void equalPointsHaveEqualHashes(long x, long y, int value) {
            final var first = D2.LongIntPoint.of(x, y, value);
            final var second = D2.LongIntPoint.of(x, y, value);

            assertEquals(first.hashCode(), second.hashCode());
        }

        @ParameterizedTest
        @MethodSource("formattedPoints")
        void toStringShowsEveryComponentInOrder(D2.LongIntPoint point, String expected) {
            assertEquals(expected, point.toString());
        }

        private static Stream<Arguments> formattedPoints() {
            return Stream.of(Arguments.of(D2.LongIntPoint.of(1000L, 2000L, 999), "LongIntPoint[x=1000, y=2000, value=999]"),
                    Arguments.of(D2.LongIntPoint.of(1000L, 2000L, 300), "LongIntPoint[x=1000, y=2000, value=300]"),
                    Arguments.of(D2.LongIntPoint.of(1000L, 2000L, 500), "LongIntPoint[x=1000, y=2000, value=500]"));
        }

        @ParameterizedTest
        @CsvSource({ "10, 20, 30, 40", "100, 200, 30, 40" })
        void equalityIncludesThePayload(long x, long y, int value, int otherValue) {
            final var point = D2.LongIntPoint.of(x, y, value);

            assertTrue(point.equals(D2.LongIntPoint.of(x, y, value)));
            assertFalse(point.equals(D2.LongIntPoint.of(x, y, otherValue)));
        }

        @Test
        void matchingComponentsCompareEqual() {
            D2.LongIntPoint p1 = D2.LongIntPoint.of(1000L, 2000L, 500);
            D2.LongIntPoint p2 = D2.LongIntPoint.of(1000L, 2000L, 500);
            assertEquals(p1, p2);
        }

        @Test
        void componentsDetermineEqualityHashAndText() {
            D2.LongIntPoint point = D2.LongIntPoint.of(500L, 1000L, 250);

            assertEquals(500L, point.x());
            assertEquals(1000L, point.y());
            assertEquals(250, point.value());

            D2.LongIntPoint point2 = D2.LongIntPoint.of(500L, 1000L, 250);
            D2.LongIntPoint point3 = D2.LongIntPoint.of(500L, 1000L, 251);

            assertTrue(point.equals(point2));
            assertFalse(point.equals(point3));
            assertEquals(point.hashCode(), point2.hashCode());
            assertDistinctKeys(point, point3);

            assertEquals("LongIntPoint[x=500, y=1000, value=250]", point.toString());
        }
    }

    @Nested
    class D2LongLongPointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void ofPreservesEveryComponent(long x, long y, long value) {
            D2.LongLongPoint point = D2.LongLongPoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> factoryInputs() {
            return Stream.of(Arguments.of(1000L, 2000L, 3000L), Arguments.of(1000000L, 2000000L, 3000000000L),
                    Arguments.of(Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE), Arguments.of(Long.MIN_VALUE, Long.MIN_VALUE, Long.MIN_VALUE),
                    Arguments.of(9223372036854775806L, -9223372036854775807L, 1000000000000L));
        }

        @Test
        void ofPreservesDistinctLongLimits() {
            D2.LongLongPoint minPoint = D2.LongLongPoint.of(Long.MIN_VALUE, Long.MIN_VALUE, Long.MIN_VALUE);
            D2.LongLongPoint maxPoint = D2.LongLongPoint.of(Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE);

            assertEquals(Long.MIN_VALUE, minPoint.x());
            assertEquals(Long.MIN_VALUE, minPoint.y());
            assertEquals(Long.MIN_VALUE, minPoint.value());

            assertEquals(Long.MAX_VALUE, maxPoint.x());
            assertEquals(Long.MAX_VALUE, maxPoint.y());
            assertEquals(Long.MAX_VALUE, maxPoint.value());

            assertFalse(minPoint.equals(maxPoint));
        }

        @ParameterizedTest
        @CsvSource({ "100, 200, 300", "1000, 2000, 3000" })
        void equalPointsHaveEqualHashes(long x, long y, long value) {
            final var first = D2.LongLongPoint.of(x, y, value);
            final var second = D2.LongLongPoint.of(x, y, value);

            assertEquals(first.hashCode(), second.hashCode());
        }

        @Test
        void repeatedHashCallsAreConsistent() {
            D2.LongLongPoint point = D2.LongLongPoint.of(12345L, 67890L, 11111L);
            int hash1 = point.hashCode();
            int hash2 = point.hashCode();

            assertEquals(hash1, hash2);
        }

        @ParameterizedTest
        @MethodSource("formattedPoints")
        void toStringShowsEveryComponentInOrder(D2.LongLongPoint point, String expected) {
            assertEquals(expected, point.toString());
        }

        private static Stream<Arguments> formattedPoints() {
            return Stream.of(Arguments.of(D2.LongLongPoint.of(1000L, 2000L, 3000L), "LongLongPoint[x=1000, y=2000, value=3000]"), Arguments
                    .of(D2.LongLongPoint.of(Long.MIN_VALUE, Long.MAX_VALUE, 0L), "LongLongPoint[x=-9223372036854775808, y=9223372036854775807, value=0]"));
        }

        @ParameterizedTest
        @CsvSource({ "10, 20, 30, 40", "100, 200, 300, 400" })
        void equalityIncludesThePayload(long x, long y, long value, long otherValue) {
            final var point = D2.LongLongPoint.of(x, y, value);

            assertTrue(point.equals(D2.LongLongPoint.of(x, y, value)));
            assertFalse(point.equals(D2.LongLongPoint.of(x, y, otherValue)));
        }

        @Test
        void changingThePayloadAloneBreaksEquality() {
            D2.LongLongPoint point1 = D2.LongLongPoint.of(100L, 200L, 300L);
            D2.LongLongPoint point2 = D2.LongLongPoint.of(100L, 200L, 999L);

            assertFalse(point1.equals(point2));
        }

        @Test
        void changingXAloneBreaksEquality() {
            D2.LongLongPoint point1 = D2.LongLongPoint.of(100L, 200L, 300L);
            D2.LongLongPoint point2 = D2.LongLongPoint.of(999L, 200L, 300L);

            assertFalse(point1.equals(point2));
        }

        @Test
        void changingYAloneBreaksEquality() {
            D2.LongLongPoint point1 = D2.LongLongPoint.of(100L, 200L, 300L);
            D2.LongLongPoint point2 = D2.LongLongPoint.of(100L, 999L, 300L);

            assertFalse(point1.equals(point2));
        }

        @Test
        void differentPayloadsCompareUnequal() {
            D2.LongLongPoint p1 = D2.LongLongPoint.of(1000L, 2000L, 3000L);
            D2.LongLongPoint p2 = D2.LongLongPoint.of(1000L, 2000L, 3001L);
            assertFalse(p1.equals(p2));
        }

        @Test
        void matchingComponentsCompareEqual() {
            D2.LongLongPoint p1 = D2.LongLongPoint.of(1000L, 2000L, 3000L);
            D2.LongLongPoint p2 = D2.LongLongPoint.of(1000L, 2000L, 3000L);
            assertEquals(p1, p2);
        }

        @Test
        void equalPointsShareAHashAndChangedPayloadsRemainDistinctKeys() {
            D2.LongLongPoint point1 = D2.LongLongPoint.of(100L, 200L, 300L);
            D2.LongLongPoint point2 = D2.LongLongPoint.of(100L, 200L, 300L);
            D2.LongLongPoint point3 = D2.LongLongPoint.of(100L, 200L, 301L);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));

            assertEquals(point1.hashCode(), point2.hashCode());
            assertDistinctKeys(point1, point3);
        }
    }

    @Nested
    class D2LongDoublePointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void ofPreservesEveryComponent(long x, long y, double value) {
            D2.LongDoublePoint point = D2.LongDoublePoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> factoryInputs() {
            return Stream.of(Arguments.of(1000000L, 2000000L, 3.14159), Arguments.of(1000L, 2000L, 100.5),
                    Arguments.of(Long.MAX_VALUE, Long.MIN_VALUE, Double.MAX_VALUE), Arguments.of(100L, 200L, Double.MIN_VALUE),
                    Arguments.of(100L, 200L, Double.NEGATIVE_INFINITY), Arguments.of(1000L, 2000L, 99.99), Arguments.of(1000L, 2000L, 3.14));
        }

        @ParameterizedTest
        @CsvSource({ "100, 200, 50.5", "100, 200, 3.14" })
        void equalPointsHaveEqualHashes(long x, long y, double value) {
            final var first = D2.LongDoublePoint.of(x, y, value);
            final var second = D2.LongDoublePoint.of(x, y, value);

            assertEquals(first.hashCode(), second.hashCode());
        }

        @ParameterizedTest
        @MethodSource("formattedPoints")
        void toStringShowsEveryComponentInOrder(D2.LongDoublePoint point, String expected) {
            assertEquals(expected, point.toString());
        }

        private static Stream<Arguments> formattedPoints() {
            return Stream.of(Arguments.of(D2.LongDoublePoint.of(1000L, 2000L, 99.99), "LongDoublePoint[x=1000, y=2000, value=99.99]"),
                    Arguments.of(D2.LongDoublePoint.of(1000L, 2000L, 3.14), "LongDoublePoint[x=1000, y=2000, value=3.14]"));
        }

        @ParameterizedTest
        @CsvSource({ "10, 20, 3.14, 2.71", "100, 200, 3.14, 2.71" })
        void equalityIncludesThePayload(long x, long y, double value, double otherValue) {
            final var point = D2.LongDoublePoint.of(x, y, value);

            assertTrue(point.equals(D2.LongDoublePoint.of(x, y, value)));
            assertFalse(point.equals(D2.LongDoublePoint.of(x, y, otherValue)));
        }

        @Test
        void matchingComponentsCompareEqual() {
            D2.LongDoublePoint p1 = D2.LongDoublePoint.of(1000L, 2000L, 99.99);
            D2.LongDoublePoint p2 = D2.LongDoublePoint.of(1000L, 2000L, 99.99);
            assertEquals(p1, p2);
        }

        @Test
        void nanPayloadsCompareEqual() {
            D2.LongDoublePoint point1 = D2.LongDoublePoint.of(1L, 2L, Double.NaN);
            D2.LongDoublePoint point2 = D2.LongDoublePoint.of(1L, 2L, Double.NaN);

            assertTrue(point1.equals(point2));
        }

        @Test
        void componentsDetermineEqualityHashAndText() {
            D2.LongDoublePoint point = D2.LongDoublePoint.of(100L, 200L, 300.75);

            assertEquals(100L, point.x());
            assertEquals(200L, point.y());
            assertEquals(300.75, point.value(), 0.001);

            D2.LongDoublePoint point2 = D2.LongDoublePoint.of(100L, 200L, 300.75);
            D2.LongDoublePoint point3 = D2.LongDoublePoint.of(100L, 200L, 300.76);

            assertTrue(point.equals(point2));
            assertFalse(point.equals(point3));
            assertEquals(point.hashCode(), point2.hashCode());

            assertEquals("LongDoublePoint[x=100, y=200, value=300.75]", point.toString());
        }
    }

    @Nested
    class D2LongObjPointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void ofPreservesEveryComponent(long x, long y, Object value) {
            D2.LongObjPoint<Object> point = D2.LongObjPoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> factoryInputs() {
            return Stream.of(Arguments.of(1000000L, 2000000L, "marker"), Arguments.of(1000L, 2000L, "TestValue"), Arguments.of(1000L, 2000L, null),
                    Arguments.of(100L, 200L, Long.MAX_VALUE), Arguments.of(1000L, 2000L, "marker"), Arguments.of(1000L, 2000L, "test"));
        }

        @Test
        void ofPreservesAMapPayload() {
            java.util.Map<String, Integer> map = new java.util.HashMap<>();
            map.put("key", 42);
            D2.LongObjPoint<java.util.Map<String, Integer>> point = D2.LongObjPoint.of(10L, 20L, map);

            assertEquals(10L, point.x());
            assertEquals(20L, point.y());
            assertEquals(map, point.value());
        }

        @ParameterizedTest
        @CsvSource({ "100, 200, ABC", "100, 200, test" })
        void equalPointsHaveEqualHashes(long x, long y, String value) {
            final var first = D2.LongObjPoint.of(x, y, value);
            final var second = D2.LongObjPoint.of(x, y, value);

            assertEquals(first.hashCode(), second.hashCode());
        }

        @ParameterizedTest
        @MethodSource("formattedPoints")
        void toStringShowsEveryComponentInOrder(D2.LongObjPoint<?> point, String expected) {
            assertEquals(expected, point.toString());
        }

        private static Stream<Arguments> formattedPoints() {
            return Stream.of(Arguments.of(D2.LongObjPoint.of(1000L, 2000L, 999), "LongObjPoint[x=1000, y=2000, value=999]"),
                    Arguments.of(D2.LongObjPoint.of(1000L, 2000L, "test"), "LongObjPoint[x=1000, y=2000, value=test]"));
        }

        @ParameterizedTest
        @CsvSource({ "10, 20, Value, Other", "100, 200, test, other" })
        void equalityIncludesThePayload(long x, long y, String value, String otherValue) {
            final var point = D2.LongObjPoint.of(x, y, value);

            assertTrue(point.equals(D2.LongObjPoint.of(x, y, value)));
            assertFalse(point.equals(D2.LongObjPoint.of(x, y, otherValue)));
        }

        @Test
        void nullPayloadsCompareEqual() {
            D2.LongObjPoint<String> point1 = D2.LongObjPoint.of(1L, 2L, null);
            D2.LongObjPoint<String> point2 = D2.LongObjPoint.of(1L, 2L, null);

            assertTrue(point1.equals(point2));
        }

        @Test
        void matchingComponentsCompareEqual() {
            D2.LongObjPoint<String> p1 = D2.LongObjPoint.of(1000L, 2000L, "test");
            D2.LongObjPoint<String> p2 = D2.LongObjPoint.of(1000L, 2000L, "test");
            assertEquals(p1, p2);
        }

        @Test
        void componentsAndEqualityHandleNullAndNonNullPayloads() {
            Integer value = 42;
            D2.LongObjPoint<Integer> point = D2.LongObjPoint.of(10L, 20L, value);

            assertEquals(10L, point.x());
            assertEquals(20L, point.y());
            assertEquals(value, point.value());

            D2.LongObjPoint<Integer> point1 = D2.LongObjPoint.of(1L, 2L, 100);
            D2.LongObjPoint<Integer> point2 = D2.LongObjPoint.of(1L, 2L, 100);
            D2.LongObjPoint<Integer> point3 = D2.LongObjPoint.of(1L, 2L, 101);
            D2.LongObjPoint<Integer> point4 = D2.LongObjPoint.of(1L, 2L, null);
            D2.LongObjPoint<Integer> point5 = D2.LongObjPoint.of(1L, 2L, null);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
            assertFalse(point1.equals(point4));
            assertTrue(point4.equals(point5));

            assertEquals(point1.hashCode(), point2.hashCode());
            assertEquals(point4.hashCode(), point5.hashCode());

            assertEquals("LongObjPoint[x=10, y=20, value=42]", point.toString());
        }
    }

    @Nested
    class D2DoubleBytePointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void ofPreservesEveryComponent(double x, double y, byte value) {
            D2.DoubleBytePoint point = D2.DoubleBytePoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> factoryInputs() {
            return Stream.of(Arguments.of(10.5, 20.7, (byte) 3), Arguments.of(10.5, 20.5, (byte) 50),
                    Arguments.of(Double.MAX_VALUE, Double.MIN_VALUE, (byte) 50), Arguments.of(-10.5, -20.5, (byte) -30), Arguments.of(0.0, 0.0, (byte) 0),
                    Arguments.of(Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, (byte) 0), Arguments.of(10.5, 20.7, (byte) 50),
                    Arguments.of(-10.5, -20.7, (byte) 50), Arguments.of(10.5, 20.5, (byte) 30));
        }

        @ParameterizedTest
        @CsvSource({ "10.5, 20.5, 30", "10.5, 20.5, 3" })
        void equalPointsHaveEqualHashes(double x, double y, byte value) {
            final var first = D2.DoubleBytePoint.of(x, y, value);
            final var second = D2.DoubleBytePoint.of(x, y, value);

            assertEquals(first.hashCode(), second.hashCode());
        }

        @ParameterizedTest
        @MethodSource("formattedPoints")
        void toStringShowsEveryComponentInOrder(D2.DoubleBytePoint point, String expected) {
            assertEquals(expected, point.toString());
        }

        private static Stream<Arguments> formattedPoints() {
            return Stream.of(Arguments.of(D2.DoubleBytePoint.of(10.5, 20.5, (byte) 99), "DoubleBytePoint[x=10.5, y=20.5, value=99]"),
                    Arguments.of(D2.DoubleBytePoint.of(-0.0, Double.NaN, Byte.MIN_VALUE), "DoubleBytePoint[x=-0.0, y=NaN, value=-128]"),
                    Arguments.of(D2.DoubleBytePoint.of(10.5, 20.5, (byte) 30), "DoubleBytePoint[x=10.5, y=20.5, value=30]"),
                    Arguments.of(D2.DoubleBytePoint.of(10.5, 20.7, (byte) 50), "DoubleBytePoint[x=10.5, y=20.7, value=50]"));
        }

        @ParameterizedTest
        @CsvSource({ "1.5, 2.5, 3, 4", "10.5, 20.5, 3, 4" })
        void equalityIncludesThePayload(double x, double y, byte value, byte otherValue) {
            final var point = D2.DoubleBytePoint.of(x, y, value);

            assertTrue(point.equals(D2.DoubleBytePoint.of(x, y, value)));
            assertFalse(point.equals(D2.DoubleBytePoint.of(x, y, otherValue)));
        }

        @Test
        void matchingComponentsCompareEqual() {
            D2.DoubleBytePoint p1 = D2.DoubleBytePoint.of(10.5, 20.7, (byte) 50);
            D2.DoubleBytePoint p2 = D2.DoubleBytePoint.of(10.5, 20.7, (byte) 50);
            assertEquals(p1, p2);
        }

        @Test
        void nanXCoordinatesCompareEqual() {
            D2.DoubleBytePoint point1 = D2.DoubleBytePoint.of(Double.NaN, 2.5, (byte) 3);
            D2.DoubleBytePoint point2 = D2.DoubleBytePoint.of(Double.NaN, 2.5, (byte) 3);

            assertTrue(point1.equals(point2));
        }

        @Test
        void componentsDetermineEqualityHashAndText() {
            D2.DoubleBytePoint point = D2.DoubleBytePoint.of(10.5, 20.7, (byte) 30);

            assertEquals(10.5, point.x(), 0.001);
            assertEquals(20.7, point.y(), 0.001);
            assertEquals(30, point.value());

            D2.DoubleBytePoint point2 = D2.DoubleBytePoint.of(10.5, 20.7, (byte) 30);
            D2.DoubleBytePoint point3 = D2.DoubleBytePoint.of(10.5, 20.7, (byte) 31);

            assertTrue(point.equals(point2));
            assertFalse(point.equals(point3));
            assertEquals(point.hashCode(), point2.hashCode());

            assertTrue(point.toString().contains("10.5"));
            assertTrue(point.toString().contains("20.7"));
            assertTrue(point.toString().contains("30"));
        }
    }

    @Nested
    class D2DoubleIntPointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void ofPreservesEveryComponent(double x, double y, int value) {
            D2.DoubleIntPoint point = D2.DoubleIntPoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> factoryInputs() {
            return Stream.of(Arguments.of(10.5, 20.7, 100), Arguments.of(10.5, 20.5, 100), Arguments.of(1.0E-5, 2.0E-5, 100),
                    Arguments.of(999999.999, 888888.888, 777), Arguments.of(-1.5, 2.5, -300), Arguments.of(10.5, 20.5, 300));
        }

        @ParameterizedTest
        @CsvSource({ "10.5, 20.5, 300", "10.5, 20.5, 30" })
        void equalPointsHaveEqualHashes(double x, double y, int value) {
            final var first = D2.DoubleIntPoint.of(x, y, value);
            final var second = D2.DoubleIntPoint.of(x, y, value);

            assertEquals(first.hashCode(), second.hashCode());
        }

        @ParameterizedTest
        @MethodSource("formattedPoints")
        void toStringShowsEveryComponentInOrder(D2.DoubleIntPoint point, String expected) {
            assertEquals(expected, point.toString());
        }

        private static Stream<Arguments> formattedPoints() {
            return Stream.of(Arguments.of(D2.DoubleIntPoint.of(10.5, 20.5, 999), "DoubleIntPoint[x=10.5, y=20.5, value=999]"),
                    Arguments.of(D2.DoubleIntPoint.of(1.25, -2.5, Integer.MIN_VALUE), "DoubleIntPoint[x=1.25, y=-2.5, value=-2147483648]"),
                    Arguments.of(D2.DoubleIntPoint.of(10.5, 20.5, 300), "DoubleIntPoint[x=10.5, y=20.5, value=300]"),
                    Arguments.of(D2.DoubleIntPoint.of(10.5, 20.7, 100), "DoubleIntPoint[x=10.5, y=20.7, value=100]"));
        }

        @ParameterizedTest
        @CsvSource({ "1.5, 2.5, 30, 40", "10.5, 20.5, 30, 40" })
        void equalityIncludesThePayload(double x, double y, int value, int otherValue) {
            final var point = D2.DoubleIntPoint.of(x, y, value);

            assertTrue(point.equals(D2.DoubleIntPoint.of(x, y, value)));
            assertFalse(point.equals(D2.DoubleIntPoint.of(x, y, otherValue)));
        }

        @Test
        void matchingComponentsCompareEqual() {
            D2.DoubleIntPoint p1 = D2.DoubleIntPoint.of(10.5, 20.7, 100);
            D2.DoubleIntPoint p2 = D2.DoubleIntPoint.of(10.5, 20.7, 100);
            assertEquals(p1, p2);
        }

        @Test
        void nanYCoordinatesCompareEqual() {
            D2.DoubleIntPoint point1 = D2.DoubleIntPoint.of(1.5, Double.NaN, 100);
            D2.DoubleIntPoint point2 = D2.DoubleIntPoint.of(1.5, Double.NaN, 100);

            assertTrue(point1.equals(point2));
        }

        @Test
        void componentsDetermineEqualityHashAndText() {
            D2.DoubleIntPoint point = D2.DoubleIntPoint.of(1.1, 2.2, 300);

            assertEquals(1.1, point.x(), 0.001);
            assertEquals(2.2, point.y(), 0.001);
            assertEquals(300, point.value());

            D2.DoubleIntPoint point2 = D2.DoubleIntPoint.of(1.1, 2.2, 300);
            D2.DoubleIntPoint point3 = D2.DoubleIntPoint.of(1.1, 2.2, 301);

            assertTrue(point.equals(point2));
            assertFalse(point.equals(point3));
            assertEquals(point.hashCode(), point2.hashCode());

            assertTrue(point.toString().contains("1.1"));
            assertTrue(point.toString().contains("2.2"));
            assertTrue(point.toString().contains("300"));
        }
    }

    @Nested
    class D2DoubleLongPointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void ofPreservesEveryComponent(double x, double y, long value) {
            D2.DoubleLongPoint point = D2.DoubleLongPoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> factoryInputs() {
            return Stream.of(Arguments.of(10.5, 20.7, 1000000000L), Arguments.of(10.5, 20.5, 1000L),
                    Arguments.of(Double.MAX_VALUE, Double.MIN_VALUE, Long.MAX_VALUE), Arguments.of(-100.5, -200.5, -3000L), Arguments.of(0.0, 0.0, 0L),
                    Arguments.of(Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, 1000L), Arguments.of(10.5, 20.7, 1000000L),
                    Arguments.of(10.5, 20.5, 3000L));
        }

        @ParameterizedTest
        @CsvSource({ "10.5, 20.5, 3000", "10.5, 20.5, 300" })
        void equalPointsHaveEqualHashes(double x, double y, long value) {
            final var first = D2.DoubleLongPoint.of(x, y, value);
            final var second = D2.DoubleLongPoint.of(x, y, value);

            assertEquals(first.hashCode(), second.hashCode());
        }

        @ParameterizedTest
        @MethodSource("formattedPoints")
        void toStringShowsEveryComponentInOrder(D2.DoubleLongPoint point, String expected) {
            assertEquals(expected, point.toString());
        }

        private static Stream<Arguments> formattedPoints() {
            return Stream.of(Arguments.of(D2.DoubleLongPoint.of(10.5, 20.5, 999999L), "DoubleLongPoint[x=10.5, y=20.5, value=999999]"),
                    Arguments.of(D2.DoubleLongPoint.of(0, 1, Long.MAX_VALUE), "DoubleLongPoint[x=0.0, y=1.0, value=9223372036854775807]"),
                    Arguments.of(D2.DoubleLongPoint.of(10.5, 20.5, 3000L), "DoubleLongPoint[x=10.5, y=20.5, value=3000]"),
                    Arguments.of(D2.DoubleLongPoint.of(10.5, 20.7, 1000000L), "DoubleLongPoint[x=10.5, y=20.7, value=1000000]"));
        }

        @ParameterizedTest
        @CsvSource({ "1.5, 2.5, 300, 400", "10.5, 20.5, 300, 400" })
        void equalityIncludesThePayload(double x, double y, long value, long otherValue) {
            final var point = D2.DoubleLongPoint.of(x, y, value);

            assertTrue(point.equals(D2.DoubleLongPoint.of(x, y, value)));
            assertFalse(point.equals(D2.DoubleLongPoint.of(x, y, otherValue)));
        }

        @Test
        void matchingComponentsCompareEqual() {
            D2.DoubleLongPoint p1 = D2.DoubleLongPoint.of(10.5, 20.7, 1000000L);
            D2.DoubleLongPoint p2 = D2.DoubleLongPoint.of(10.5, 20.7, 1000000L);
            assertEquals(p1, p2);
        }

        @Test
        void componentsDetermineEqualityHashAndText() {
            D2.DoubleLongPoint point = D2.DoubleLongPoint.of(5.5, 10.75, 1000000L);

            assertEquals(5.5, point.x(), 0.001);
            assertEquals(10.75, point.y(), 0.001);
            assertEquals(1000000L, point.value());

            D2.DoubleLongPoint point2 = D2.DoubleLongPoint.of(5.5, 10.75, 1000000L);
            D2.DoubleLongPoint point3 = D2.DoubleLongPoint.of(5.5, 10.75, 1000001L);

            assertTrue(point.equals(point2));
            assertFalse(point.equals(point3));
            assertEquals(point.hashCode(), point2.hashCode());

            assertTrue(point.toString().contains("5.5"));
            assertTrue(point.toString().contains("10.75"));
            assertTrue(point.toString().contains("1000000"));
        }
    }

    @Nested
    class D2DoubleDoublePointTests {

        @Test
        void ofPreservesMixedSpecialValues() {
            D2.DoubleDoublePoint point = D2.DoubleDoublePoint.of(Double.NaN, Double.POSITIVE_INFINITY, -0.0);

            assertTrue(Double.isNaN(point.x()));
            assertEquals(Double.POSITIVE_INFINITY, point.y(), 0.0);
            assertEquals(-0.0, point.value(), 0.0);
        }

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void ofPreservesEveryComponent(double x, double y, double value) {
            D2.DoubleDoublePoint point = D2.DoubleDoublePoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> factoryInputs() {
            return Stream.of(Arguments.of(10.5, 20.7, 30.9), Arguments.of(10.5, 20.7, 3.14159), Arguments.of(10.5, 20.5, 100.5),
                    Arguments.of(Double.MAX_VALUE, Double.MIN_VALUE, 0.0), Arguments.of(Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE),
                    Arguments.of(Double.MIN_VALUE, Double.MIN_VALUE, Double.MIN_VALUE),
                    Arguments.of(Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY), Arguments.of(1.0E-308, 1.0E-307, 1.0E-306),
                    Arguments.of(10.5, 20.7, 99.99), Arguments.of(10.5, 20.5, 30.5));
        }

        @Test
        void ofPreservesNaNsAndInfinitiesAsDistinctComponents() {
            D2.DoubleDoublePoint nanPoint = D2.DoubleDoublePoint.of(Double.NaN, Double.NaN, Double.NaN);
            D2.DoubleDoublePoint infPoint = D2.DoubleDoublePoint.of(Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY);

            assertTrue(Double.isNaN(nanPoint.x()));
            assertTrue(Double.isNaN(nanPoint.y()));
            assertTrue(Double.isNaN(nanPoint.value()));

            assertEquals(Double.POSITIVE_INFINITY, infPoint.x(), 0.0);
            assertEquals(Double.NEGATIVE_INFINITY, infPoint.y(), 0.0);
            assertEquals(Double.POSITIVE_INFINITY, infPoint.value(), 0.0);

            assertFalse(nanPoint.equals(infPoint));
        }

        @Test
        void ofAcceptsFiniteLimitsAndNonFiniteComponents() {
            D2.DoubleDoublePoint point1 = D2.DoubleDoublePoint.of(Double.MAX_VALUE, Double.MIN_VALUE, 0.0);
            D2.DoubleDoublePoint point2 = D2.DoubleDoublePoint.of(Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.NaN);

            assertNotNull(point1);
            assertNotNull(point2);
        }

        @ParameterizedTest
        @CsvSource({ "10.5, 20.5, 50.5", "10.5, 20.5, 30.5", "10.5, 20.7, 99.99" })
        void equalPointsHaveEqualHashes(double x, double y, double value) {
            final var first = D2.DoubleDoublePoint.of(x, y, value);
            final var second = D2.DoubleDoublePoint.of(x, y, value);

            assertEquals(first.hashCode(), second.hashCode());
        }

        @Test
        void nanCoordinatesHaveMatchingHashes() {
            D2.DoubleDoublePoint point1 = D2.DoubleDoublePoint.of(Double.NaN, 2.0, 3.0);
            D2.DoubleDoublePoint point2 = D2.DoubleDoublePoint.of(Double.NaN, 2.0, 3.0);

            // Hash codes should be equal for NaN values
            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void nanKeyIsRecoverable() {
            final java.util.Map<D2.DoubleDoublePoint, String> map = new java.util.HashMap<>();
            map.put(D2.DoubleDoublePoint.of(Double.NaN, Double.NaN, Double.NaN), "nan");

            assertEquals("nan", map.get(D2.DoubleDoublePoint.of(Double.NaN, Double.NaN, Double.NaN)));
        }

        @Test
        void negativeZeroCannotRetrieveAPositiveZeroKey() {
            final java.util.Map<D2.DoubleDoublePoint, String> map = new java.util.HashMap<>();
            map.put(D2.DoubleDoublePoint.of(0.0, 0.0, 1.0), "origin");

            assertNull(map.get(D2.DoubleDoublePoint.of(-0.0, 0.0, 1.0)));
            assertEquals("origin", map.get(D2.DoubleDoublePoint.of(0.0, 0.0, 1.0)));
        }

        @Test
        void signedZeroCoordinatesRemainDistinctKeys() {
            // record equality on double components uses Double.compare, which orders -0.0 below 0.0
            final D2.DoubleDoublePoint p = D2.DoubleDoublePoint.of(0.0, 0.0, 1.0);
            final D2.DoubleDoublePoint q = D2.DoubleDoublePoint.of(-0.0, 0.0, 1.0);

            assertNotEquals(p, q);
            assertDistinctKeys(p, q);
        }

        @ParameterizedTest
        @MethodSource("formattedPoints")
        void toStringShowsEveryComponentInOrder(D2.DoubleDoublePoint point, String expected) {
            assertEquals(expected, point.toString());
        }

        private static Stream<Arguments> formattedPoints() {
            return Stream.of(Arguments.of(D2.DoubleDoublePoint.of(10.5, 20.5, 99.99), "DoubleDoublePoint[x=10.5, y=20.5, value=99.99]"),
                    Arguments.of(D2.DoubleDoublePoint.of(Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY, -0.0),
                            "DoubleDoublePoint[x=-Infinity, y=Infinity, value=-0.0]"),
                    Arguments.of(D2.DoubleDoublePoint.of(10.5, 20.5, 30.5), "DoubleDoublePoint[x=10.5, y=20.5, value=30.5]"),
                    Arguments.of(D2.DoubleDoublePoint.of(10.5, 20.7, 99.99), "DoubleDoublePoint[x=10.5, y=20.7, value=99.99]"),
                    Arguments.of(D2.DoubleDoublePoint.of(1.5, 2.5, 3.5), "DoubleDoublePoint[x=1.5, y=2.5, value=3.5]"));
        }

        @ParameterizedTest
        @CsvSource({ "1.5, 2.5, 3.14, 2.71", "10.5, 20.5, 30.5, 40.5" })
        void equalityIncludesThePayload(double x, double y, double value, double otherValue) {
            final var point = D2.DoubleDoublePoint.of(x, y, value);

            assertTrue(point.equals(D2.DoubleDoublePoint.of(x, y, value)));
            assertFalse(point.equals(D2.DoubleDoublePoint.of(x, y, otherValue)));
        }

        @Test
        void pointsWithNaNInEveryComponentCompareEqual() {
            D2.DoubleDoublePoint point1 = D2.DoubleDoublePoint.of(Double.NaN, Double.NaN, Double.NaN);
            D2.DoubleDoublePoint point2 = D2.DoubleDoublePoint.of(Double.NaN, Double.NaN, Double.NaN);

            assertTrue(point1.equals(point2));
        }

        @Test
        void differentPayloadsCompareUnequal() {
            D2.DoubleDoublePoint p1 = D2.DoubleDoublePoint.of(10.5, 20.7, 99.99);
            D2.DoubleDoublePoint p2 = D2.DoubleDoublePoint.of(10.5, 20.7, 99.98);
            assertFalse(p1.equals(p2));
        }

        @Test
        void matchingComponentsCompareEqual() {
            D2.DoubleDoublePoint p1 = D2.DoubleDoublePoint.of(10.5, 20.7, 99.99);
            D2.DoubleDoublePoint p2 = D2.DoubleDoublePoint.of(10.5, 20.7, 99.99);
            assertEquals(p1, p2);
        }

        @Test
        void equalityDistinguishesSignsOfZero() {
            D2.DoubleDoublePoint point1 = D2.DoubleDoublePoint.of(-0.0, 0.0, -0.0);
            D2.DoubleDoublePoint point2 = D2.DoubleDoublePoint.of(0.0, -0.0, 0.0);

            assertFalse(point1.equals(point2));
        }

        @Test
        void equalPointsShareAHashAndChangedPayloadsRemainDistinctKeys() {
            D2.DoubleDoublePoint point1 = D2.DoubleDoublePoint.of(1.1, 2.2, 3.3);
            D2.DoubleDoublePoint point2 = D2.DoubleDoublePoint.of(1.1, 2.2, 3.3);
            D2.DoubleDoublePoint point3 = D2.DoubleDoublePoint.of(1.1, 2.2, 3.4);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));

            assertEquals(point1.hashCode(), point2.hashCode());
            assertDistinctKeys(point1, point3);
        }

        @Test
        void changingThePayloadAloneBreaksEquality() {
            D2.DoubleDoublePoint point1 = D2.DoubleDoublePoint.of(1.5, 2.5, 3.5);
            D2.DoubleDoublePoint point2 = D2.DoubleDoublePoint.of(1.5, 2.5, 9.9);

            assertFalse(point1.equals(point2));
        }

        @Test
        void changingXAloneBreaksEquality() {
            D2.DoubleDoublePoint point1 = D2.DoubleDoublePoint.of(1.5, 2.5, 3.5);
            D2.DoubleDoublePoint point2 = D2.DoubleDoublePoint.of(9.9, 2.5, 3.5);

            assertFalse(point1.equals(point2));
        }

        @Test
        void changingYAloneBreaksEquality() {
            D2.DoubleDoublePoint point1 = D2.DoubleDoublePoint.of(1.5, 2.5, 3.5);
            D2.DoubleDoublePoint point2 = D2.DoubleDoublePoint.of(1.5, 9.9, 3.5);

            assertFalse(point1.equals(point2));
        }

        @Test
        void infinitiesCompareByValue() {
            assertEquals(D2.DoubleDoublePoint.of(Double.POSITIVE_INFINITY, 0.0, 1.0), D2.DoubleDoublePoint.of(Double.POSITIVE_INFINITY, 0.0, 1.0));
            assertNotEquals(D2.DoubleDoublePoint.of(Double.POSITIVE_INFINITY, 0.0, 1.0), D2.DoubleDoublePoint.of(Double.NEGATIVE_INFINITY, 0.0, 1.0));
        }

        @Test
        void nanCoordinatesCompareEqualAndHashEqually() {
            assertEquals(D2.DoubleDoublePoint.of(Double.NaN, 0.0, 1.0), D2.DoubleDoublePoint.of(Double.NaN, 0.0, 1.0));
            assertEquals(D2.DoubleDoublePoint.of(Double.NaN, 0.0, 1.0).hashCode(), D2.DoubleDoublePoint.of(Double.NaN, 0.0, 1.0).hashCode());
        }

        @Test
        void signedZeroPayloadsCompareUnequal() {
            assertNotEquals(D2.DoubleDoublePoint.of(1.0, 2.0, 0.0), D2.DoubleDoublePoint.of(1.0, 2.0, -0.0));
        }
    }

    @Nested
    class D2DoubleObjPointTests {

        @Test
        void ofPreservesAnIntegerPayload() {
            Integer value = 42;
            D2.DoubleObjPoint<Integer> point = D2.DoubleObjPoint.of(1.5, 2.5, value);

            assertEquals(1.5, point.x(), 0.001);
            assertEquals(2.5, point.y(), 0.001);
            assertEquals(value, point.value());
        }

        @Test
        void ofPreservesNaNCoordinatesAndStringPayload() {
            D2.DoubleObjPoint<String> point = D2.DoubleObjPoint.of(Double.NaN, Double.NaN, "test");

            assertTrue(Double.isNaN(point.x()));
            assertTrue(Double.isNaN(point.y()));
            assertEquals("test", point.value());
        }

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void ofPreservesEveryComponent(double x, double y, Object value) {
            D2.DoubleObjPoint<Object> point = D2.DoubleObjPoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> factoryInputs() {
            return Stream.of(Arguments.of(10.5, 20.7, "location"), Arguments.of(10.5, 20.5, "TestValue"), Arguments.of(10.5, 20.5, null),
                    Arguments.of(1.5, 2.5, Double.MAX_VALUE), Arguments.of(Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, 42),
                    Arguments.of(10.5, 20.7, "marker"), Arguments.of(10.5, 20.7, null), Arguments.of(10.5, 20.5, "test"));
        }

        @Test
        void ofPreservesANestedList() {
            java.util.List<java.util.List<Integer>> nested = new java.util.ArrayList<>();
            nested.add(java.util.Arrays.asList(1, 2, 3));
            nested.add(java.util.Arrays.asList(4, 5, 6));

            D2.DoubleObjPoint<java.util.List<java.util.List<Integer>>> point = D2.DoubleObjPoint.of(1.5, 2.5, nested);

            assertEquals(1.5, point.x(), 0.001);
            assertEquals(2.5, point.y(), 0.001);
            assertEquals(nested, point.value());
        }

        @ParameterizedTest
        @CsvSource({ "10.5, 20.5, ABC", "10.5, 20.5, test" })
        void equalPointsHaveEqualHashes(double x, double y, String value) {
            final var first = D2.DoubleObjPoint.of(x, y, value);
            final var second = D2.DoubleObjPoint.of(x, y, value);

            assertEquals(first.hashCode(), second.hashCode());
        }

        @ParameterizedTest
        @MethodSource("formattedPoints")
        void toStringShowsEveryComponentInOrder(D2.DoubleObjPoint<?> point, String expected) {
            assertEquals(expected, point.toString());
        }

        private static Stream<Arguments> formattedPoints() {
            return Stream.of(Arguments.of(D2.DoubleObjPoint.of(10.5, 20.5, 999), "DoubleObjPoint[x=10.5, y=20.5, value=999]"),
                    Arguments.of(D2.DoubleObjPoint.of(10.5, 20.5, "test"), "DoubleObjPoint[x=10.5, y=20.5, value=test]"),
                    Arguments.of(D2.DoubleObjPoint.of(10.5, 20.7, "test"), "DoubleObjPoint[x=10.5, y=20.7, value=test]"));
        }

        @ParameterizedTest
        @CsvSource({ "1.5, 2.5, Value, Other", "10.5, 20.5, test, other" })
        void equalityIncludesThePayload(double x, double y, String value, String otherValue) {
            final var point = D2.DoubleObjPoint.of(x, y, value);

            assertTrue(point.equals(D2.DoubleObjPoint.of(x, y, value)));
            assertFalse(point.equals(D2.DoubleObjPoint.of(x, y, otherValue)));
        }

        @Test
        void nullAndNonNullPayloadsCompareUnequal() {
            D2.DoubleObjPoint<String> point1 = D2.DoubleObjPoint.of(1.5, 2.5, "test");
            D2.DoubleObjPoint<String> point2 = D2.DoubleObjPoint.of(1.5, 2.5, null);

            assertFalse(point1.equals(point2));
        }

        @Test
        void differentPayloadsCompareUnequal() {
            D2.DoubleObjPoint<String> p1 = D2.DoubleObjPoint.of(10.5, 20.7, "test1");
            D2.DoubleObjPoint<String> p2 = D2.DoubleObjPoint.of(10.5, 20.7, "test2");
            assertFalse(p1.equals(p2));
        }

        @Test
        void matchingComponentsCompareEqual() {
            D2.DoubleObjPoint<String> p1 = D2.DoubleObjPoint.of(10.5, 20.7, "test");
            D2.DoubleObjPoint<String> p2 = D2.DoubleObjPoint.of(10.5, 20.7, "test");
            assertEquals(p1, p2);
        }

        @Test
        void componentsAndEqualityHandleStringAndNullPayloads() {
            String stringValue = "test";
            D2.DoubleObjPoint<String> stringPoint = D2.DoubleObjPoint.of(1.0, 2.0, stringValue);

            assertEquals(1.0, stringPoint.x(), 0.001);
            assertEquals(2.0, stringPoint.y(), 0.001);
            assertEquals(stringValue, stringPoint.value());

            D2.DoubleObjPoint<String> point1 = D2.DoubleObjPoint.of(1.5, 2.5, "hello");
            D2.DoubleObjPoint<String> point2 = D2.DoubleObjPoint.of(1.5, 2.5, "hello");
            D2.DoubleObjPoint<String> point3 = D2.DoubleObjPoint.of(1.5, 2.5, "world");
            D2.DoubleObjPoint<String> point4 = D2.DoubleObjPoint.of(1.5, 2.5, null);
            D2.DoubleObjPoint<String> point5 = D2.DoubleObjPoint.of(1.5, 2.5, null);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
            assertFalse(point1.equals(point4));
            assertTrue(point4.equals(point5));

            assertEquals(point1.hashCode(), point2.hashCode());
            assertEquals(point4.hashCode(), point5.hashCode());

            assertEquals("DoubleObjPoint[x=1.0, y=2.0, value=test]", stringPoint.toString());
        }
    }

    @Nested
    class D3ByteBytePointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void ofPreservesEveryComponent(byte x, byte y, byte z, byte value) {
            D3.ByteBytePoint point = D3.ByteBytePoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> factoryInputs() {
            return Stream.of(Arguments.of((byte) 10, (byte) 20, (byte) 30, (byte) 5), Arguments.of((byte) 1, (byte) 2, (byte) 3, (byte) 4));
        }

        @Test
        void equalPointsHaveEqualHashes() {
            D3.ByteBytePoint point1 = D3.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 3, (byte) 4);
            D3.ByteBytePoint point2 = D3.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 3, (byte) 4);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void toStringShowsEveryComponentInOrder() {
            D3.ByteBytePoint point = D3.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 3, (byte) 4);
            String str = point.toString();

            assertEquals("ByteBytePoint[x=1, y=2, z=3, value=4]", str);
        }

        @Test
        void equalityDistinguishesZAndPayloadAndRejectsNull() {
            D3.ByteBytePoint point1 = D3.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 3, (byte) 4);
            D3.ByteBytePoint point2 = D3.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 3, (byte) 4);
            D3.ByteBytePoint point3 = D3.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 3, (byte) 5);
            D3.ByteBytePoint point4 = D3.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 4, (byte) 4);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
            assertFalse(point1.equals(point4));
            assertFalse(point1.equals(null));
            assertTrue(point1.equals(point1));
        }
    }

    @Nested
    class D3ByteIntPointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void ofPreservesEveryComponent(byte x, byte y, byte z, int value) {
            D3.ByteIntPoint point = D3.ByteIntPoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> factoryInputs() {
            return Stream.of(Arguments.of((byte) 5, (byte) 10, (byte) 15, 1000), Arguments.of((byte) 1, (byte) 2, (byte) 3, 100));
        }

        @Test
        void equalPointsHaveEqualHashes() {
            D3.ByteIntPoint point1 = D3.ByteIntPoint.of((byte) 1, (byte) 2, (byte) 3, 100);
            D3.ByteIntPoint point2 = D3.ByteIntPoint.of((byte) 1, (byte) 2, (byte) 3, 100);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void toStringShowsEveryComponentInOrder() {
            D3.ByteIntPoint point = D3.ByteIntPoint.of((byte) 1, (byte) 2, (byte) 3, 100);
            assertEquals("ByteIntPoint[x=1, y=2, z=3, value=100]", point.toString());
        }

        @Test
        void equalityIncludesThePayload() {
            D3.ByteIntPoint point1 = D3.ByteIntPoint.of((byte) 1, (byte) 2, (byte) 3, 100);
            D3.ByteIntPoint point2 = D3.ByteIntPoint.of((byte) 1, (byte) 2, (byte) 3, 100);
            D3.ByteIntPoint point3 = D3.ByteIntPoint.of((byte) 1, (byte) 2, (byte) 3, 101);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }
    }

    @Nested
    class D3ByteLongPointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void ofPreservesEveryComponent(byte x, byte y, byte z, long value) {
            D3.ByteLongPoint point = D3.ByteLongPoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> factoryInputs() {
            return Stream.of(Arguments.of((byte) 3, (byte) 7, (byte) 11, 1000000000L), Arguments.of((byte) 1, (byte) 2, (byte) 3, 1000L));
        }

        @Test
        void equalPointsHaveEqualHashes() {
            D3.ByteLongPoint point1 = D3.ByteLongPoint.of((byte) 1, (byte) 2, (byte) 3, 1000L);
            D3.ByteLongPoint point2 = D3.ByteLongPoint.of((byte) 1, (byte) 2, (byte) 3, 1000L);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void toStringShowsEveryComponentInOrder() {
            D3.ByteLongPoint point = D3.ByteLongPoint.of((byte) 1, (byte) 2, (byte) 3, 1000L);
            assertEquals("ByteLongPoint[x=1, y=2, z=3, value=1000]", point.toString());
        }

        @Test
        void equalityIncludesThePayload() {
            D3.ByteLongPoint point1 = D3.ByteLongPoint.of((byte) 1, (byte) 2, (byte) 3, 1000L);
            D3.ByteLongPoint point2 = D3.ByteLongPoint.of((byte) 1, (byte) 2, (byte) 3, 1000L);
            D3.ByteLongPoint point3 = D3.ByteLongPoint.of((byte) 1, (byte) 2, (byte) 3, 1001L);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }
    }

    @Nested
    class D3ByteDoublePointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void ofPreservesEveryComponent(byte x, byte y, byte z, double value) {
            D3.ByteDoublePoint point = D3.ByteDoublePoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> factoryInputs() {
            return Stream.of(Arguments.of((byte) 2, (byte) 4, (byte) 6, 3.14159), Arguments.of((byte) 1, (byte) 2, (byte) 3, 10.5));
        }

        @Test
        void equalPointsHaveEqualHashes() {
            D3.ByteDoublePoint point1 = D3.ByteDoublePoint.of((byte) 1, (byte) 2, (byte) 3, 10.5);
            D3.ByteDoublePoint point2 = D3.ByteDoublePoint.of((byte) 1, (byte) 2, (byte) 3, 10.5);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void toStringShowsEveryComponentInOrder() {
            D3.ByteDoublePoint point = D3.ByteDoublePoint.of((byte) 1, (byte) 2, (byte) 3, 10.5);
            assertEquals("ByteDoublePoint[x=1, y=2, z=3, value=10.5]", point.toString());
        }

        @Test
        void equalityIncludesThePayload() {
            D3.ByteDoublePoint point1 = D3.ByteDoublePoint.of((byte) 1, (byte) 2, (byte) 3, 10.5);
            D3.ByteDoublePoint point2 = D3.ByteDoublePoint.of((byte) 1, (byte) 2, (byte) 3, 10.5);
            D3.ByteDoublePoint point3 = D3.ByteDoublePoint.of((byte) 1, (byte) 2, (byte) 3, 10.6);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }
    }

    @Nested
    class D3ByteObjPointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void ofPreservesEveryComponent(byte x, byte y, byte z, Object value) {
            D3.ByteObjPoint<Object> point = D3.ByteObjPoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> factoryInputs() {
            return Stream.of(Arguments.of((byte) 1, (byte) 2, (byte) 3, "voxel"), Arguments.of((byte) 1, (byte) 2, (byte) 3, "test"));
        }

        @Test
        void equalPointsHaveEqualHashes() {
            D3.ByteObjPoint<String> point1 = D3.ByteObjPoint.of((byte) 1, (byte) 2, (byte) 3, "hello");
            D3.ByteObjPoint<String> point2 = D3.ByteObjPoint.of((byte) 1, (byte) 2, (byte) 3, "hello");

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void toStringShowsEveryComponentInOrder() {
            D3.ByteObjPoint<String> point = D3.ByteObjPoint.of((byte) 1, (byte) 2, (byte) 3, "test");
            assertEquals("ByteObjPoint[x=1, y=2, z=3, value=test]", point.toString());
        }

        @Test
        void equalityIncludesNullAndNonNullPayloads() {
            D3.ByteObjPoint<String> point1 = D3.ByteObjPoint.of((byte) 1, (byte) 2, (byte) 3, "hello");
            D3.ByteObjPoint<String> point2 = D3.ByteObjPoint.of((byte) 1, (byte) 2, (byte) 3, "hello");
            D3.ByteObjPoint<String> point3 = D3.ByteObjPoint.of((byte) 1, (byte) 2, (byte) 3, "world");
            D3.ByteObjPoint<String> point4 = D3.ByteObjPoint.of((byte) 1, (byte) 2, (byte) 3, null);
            D3.ByteObjPoint<String> point5 = D3.ByteObjPoint.of((byte) 1, (byte) 2, (byte) 3, null);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
            assertFalse(point1.equals(point4));
            assertTrue(point4.equals(point5));
        }
    }

    @Nested
    class D3IntBytePointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void ofPreservesEveryComponent(int x, int y, int z, byte value) {
            D3.IntBytePoint point = D3.IntBytePoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> factoryInputs() {
            return Stream.of(Arguments.of(100, 200, 300, (byte) 50));
        }

        @Test
        void equalPointsHaveEqualHashes() {
            D3.IntBytePoint point1 = D3.IntBytePoint.of(100, 200, 300, (byte) 50);
            D3.IntBytePoint point2 = D3.IntBytePoint.of(100, 200, 300, (byte) 50);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void toStringShowsEveryComponentInOrder() {
            D3.IntBytePoint point = D3.IntBytePoint.of(100, 200, 300, (byte) 50);
            assertEquals("IntBytePoint[x=100, y=200, z=300, value=50]", point.toString());
        }

        @Test
        void equalityIncludesThePayload() {
            D3.IntBytePoint point1 = D3.IntBytePoint.of(100, 200, 300, (byte) 50);
            D3.IntBytePoint point2 = D3.IntBytePoint.of(100, 200, 300, (byte) 50);
            D3.IntBytePoint point3 = D3.IntBytePoint.of(100, 200, 300, (byte) 51);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }
    }

    @Nested
    class D3IntIntPointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void ofPreservesEveryComponent(int x, int y, int z, int value) {
            D3.IntIntPoint point = D3.IntIntPoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> factoryInputs() {
            return Stream.of(Arguments.of(10, 20, 30, 100), Arguments.of(10, 20, 30, 40));
        }

        @Test
        void d3ExposesTheFactoryAndComponentAccessors() {
            assertNotNull(D3.class);

            D3.IntIntPoint point = D3.IntIntPoint.of(1, 2, 3, 4);
            assertEquals(1, point.x());
            assertEquals(2, point.y());
            assertEquals(3, point.z());
            assertEquals(4, point.value());
        }

        @Test
        void equalPointsHaveEqualHashes() {
            D3.IntIntPoint point1 = D3.IntIntPoint.of(10, 20, 30, 40);
            D3.IntIntPoint point2 = D3.IntIntPoint.of(10, 20, 30, 40);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void toStringShowsEveryComponentInOrder() {
            D3.IntIntPoint point = D3.IntIntPoint.of(10, 20, 30, 40);
            assertEquals("IntIntPoint[x=10, y=20, z=30, value=40]", point.toString());
        }

        @Test
        void equalityDistinguishesChangesToXZAndPayload() {
            D3.IntIntPoint point1 = D3.IntIntPoint.of(10, 20, 30, 40);
            D3.IntIntPoint point2 = D3.IntIntPoint.of(10, 20, 30, 40);
            D3.IntIntPoint point3 = D3.IntIntPoint.of(10, 20, 30, 41);
            D3.IntIntPoint point4 = D3.IntIntPoint.of(10, 20, 31, 40);
            D3.IntIntPoint point5 = D3.IntIntPoint.of(11, 20, 30, 40);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
            assertFalse(point1.equals(point4));
            assertFalse(point1.equals(point5));
        }
    }

    @Nested
    class D3IntLongPointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void ofPreservesEveryComponent(int x, int y, int z, long value) {
            D3.IntLongPoint point = D3.IntLongPoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> factoryInputs() {
            return Stream.of(Arguments.of(10, 20, 30, 5000L));
        }

        @Test
        void equalPointsHaveEqualHashes() {
            D3.IntLongPoint point1 = D3.IntLongPoint.of(10, 20, 30, 5000L);
            D3.IntLongPoint point2 = D3.IntLongPoint.of(10, 20, 30, 5000L);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void toStringShowsEveryComponentInOrder() {
            D3.IntLongPoint point = D3.IntLongPoint.of(10, 20, 30, 5000L);
            assertEquals("IntLongPoint[x=10, y=20, z=30, value=5000]", point.toString());
        }

        @Test
        void equalityIncludesThePayload() {
            D3.IntLongPoint point1 = D3.IntLongPoint.of(10, 20, 30, 5000L);
            D3.IntLongPoint point2 = D3.IntLongPoint.of(10, 20, 30, 5000L);
            D3.IntLongPoint point3 = D3.IntLongPoint.of(10, 20, 30, 5001L);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }
    }

    @Nested
    class D3IntDoublePointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void ofPreservesEveryComponent(int x, int y, int z, double value) {
            D3.IntDoublePoint point = D3.IntDoublePoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> factoryInputs() {
            return Stream.of(Arguments.of(10, 20, 30, 40.5));
        }

        @Test
        void equalPointsHaveEqualHashes() {
            D3.IntDoublePoint point1 = D3.IntDoublePoint.of(10, 20, 30, 40.5);
            D3.IntDoublePoint point2 = D3.IntDoublePoint.of(10, 20, 30, 40.5);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void toStringShowsEveryComponentInOrder() {
            D3.IntDoublePoint point = D3.IntDoublePoint.of(10, 20, 30, 40.5);
            assertEquals("IntDoublePoint[x=10, y=20, z=30, value=40.5]", point.toString());
        }

        @Test
        void equalityIncludesThePayload() {
            D3.IntDoublePoint point1 = D3.IntDoublePoint.of(10, 20, 30, 40.5);
            D3.IntDoublePoint point2 = D3.IntDoublePoint.of(10, 20, 30, 40.5);
            D3.IntDoublePoint point3 = D3.IntDoublePoint.of(10, 20, 30, 40.6);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }
    }

    @Nested
    class D3IntObjPointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void ofPreservesEveryComponent(int x, int y, int z, Object value) {
            D3.IntObjPoint<Object> point = D3.IntObjPoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> factoryInputs() {
            return Stream.of(Arguments.of(10, 20, 30, "test"));
        }

        @Test
        void equalPointsHaveEqualHashes() {
            D3.IntObjPoint<String> point1 = D3.IntObjPoint.of(10, 20, 30, "hello");
            D3.IntObjPoint<String> point2 = D3.IntObjPoint.of(10, 20, 30, "hello");

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void toStringShowsEveryComponentInOrder() {
            D3.IntObjPoint<String> point = D3.IntObjPoint.of(10, 20, 30, "test");
            assertEquals("IntObjPoint[x=10, y=20, z=30, value=test]", point.toString());
        }

        @Test
        void equalityIncludesNullAndNonNullPayloads() {
            D3.IntObjPoint<String> point1 = D3.IntObjPoint.of(10, 20, 30, "hello");
            D3.IntObjPoint<String> point2 = D3.IntObjPoint.of(10, 20, 30, "hello");
            D3.IntObjPoint<String> point3 = D3.IntObjPoint.of(10, 20, 30, "world");
            D3.IntObjPoint<String> point4 = D3.IntObjPoint.of(10, 20, 30, null);
            D3.IntObjPoint<String> point5 = D3.IntObjPoint.of(10, 20, 30, null);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
            assertFalse(point1.equals(point4));
            assertTrue(point4.equals(point5));
        }
    }

    @Nested
    class D3LongBytePointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void ofPreservesEveryComponent(long x, long y, long z, byte value) {
            D3.LongBytePoint point = D3.LongBytePoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> factoryInputs() {
            return Stream.of(Arguments.of(1000L, 2000L, 3000L, (byte) 100));
        }

        @Test
        void equalPointsHaveEqualHashes() {
            D3.LongBytePoint point1 = D3.LongBytePoint.of(1000L, 2000L, 3000L, (byte) 100);
            D3.LongBytePoint point2 = D3.LongBytePoint.of(1000L, 2000L, 3000L, (byte) 100);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void toStringShowsEveryComponentInOrder() {
            D3.LongBytePoint point = D3.LongBytePoint.of(1000L, 2000L, 3000L, (byte) 100);
            assertEquals("LongBytePoint[x=1000, y=2000, z=3000, value=100]", point.toString());
        }

        @Test
        void equalityIncludesThePayload() {
            D3.LongBytePoint point1 = D3.LongBytePoint.of(1000L, 2000L, 3000L, (byte) 100);
            D3.LongBytePoint point2 = D3.LongBytePoint.of(1000L, 2000L, 3000L, (byte) 100);
            D3.LongBytePoint point3 = D3.LongBytePoint.of(1000L, 2000L, 3000L, (byte) 101);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }
    }

    @Nested
    class D3LongIntPointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void ofPreservesEveryComponent(long x, long y, long z, int value) {
            D3.LongIntPoint point = D3.LongIntPoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> factoryInputs() {
            return Stream.of(Arguments.of(500L, 1000L, 1500L, 250));
        }

        @Test
        void equalPointsHaveEqualHashes() {
            D3.LongIntPoint point1 = D3.LongIntPoint.of(500L, 1000L, 1500L, 250);
            D3.LongIntPoint point2 = D3.LongIntPoint.of(500L, 1000L, 1500L, 250);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void toStringShowsEveryComponentInOrder() {
            D3.LongIntPoint point = D3.LongIntPoint.of(500L, 1000L, 1500L, 250);
            assertEquals("LongIntPoint[x=500, y=1000, z=1500, value=250]", point.toString());
        }

        @Test
        void equalityIncludesThePayload() {
            D3.LongIntPoint point1 = D3.LongIntPoint.of(500L, 1000L, 1500L, 250);
            D3.LongIntPoint point2 = D3.LongIntPoint.of(500L, 1000L, 1500L, 250);
            D3.LongIntPoint point3 = D3.LongIntPoint.of(500L, 1000L, 1500L, 251);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }
    }

    @Nested
    class D3LongLongPointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void ofPreservesEveryComponent(long x, long y, long z, long value) {
            D3.LongLongPoint point = D3.LongLongPoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> factoryInputs() {
            return Stream.of(Arguments.of(1000L, 2000L, 3000L, 4000L));
        }

        @Test
        void equalPointsHaveEqualHashes() {
            D3.LongLongPoint point1 = D3.LongLongPoint.of(1000L, 2000L, 3000L, 4000L);
            D3.LongLongPoint point2 = D3.LongLongPoint.of(1000L, 2000L, 3000L, 4000L);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void toStringShowsEveryComponentInOrder() {
            D3.LongLongPoint point = D3.LongLongPoint.of(1000L, 2000L, 3000L, 4000L);
            assertEquals("LongLongPoint[x=1000, y=2000, z=3000, value=4000]", point.toString());
        }

        @Test
        void equalityIncludesThePayload() {
            D3.LongLongPoint point1 = D3.LongLongPoint.of(1000L, 2000L, 3000L, 4000L);
            D3.LongLongPoint point2 = D3.LongLongPoint.of(1000L, 2000L, 3000L, 4000L);
            D3.LongLongPoint point3 = D3.LongLongPoint.of(1000L, 2000L, 3000L, 4001L);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }
    }

    @Nested
    class D3LongDoublePointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void ofPreservesEveryComponent(long x, long y, long z, double value) {
            D3.LongDoublePoint point = D3.LongDoublePoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> factoryInputs() {
            return Stream.of(Arguments.of(100L, 200L, 300L, 400.75));
        }

        @Test
        void equalPointsHaveEqualHashes() {
            D3.LongDoublePoint point1 = D3.LongDoublePoint.of(100L, 200L, 300L, 400.75);
            D3.LongDoublePoint point2 = D3.LongDoublePoint.of(100L, 200L, 300L, 400.75);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void toStringShowsEveryComponentInOrder() {
            D3.LongDoublePoint point = D3.LongDoublePoint.of(100L, 200L, 300L, 400.75);
            assertEquals("LongDoublePoint[x=100, y=200, z=300, value=400.75]", point.toString());
        }

        @Test
        void equalityIncludesThePayload() {
            D3.LongDoublePoint point1 = D3.LongDoublePoint.of(100L, 200L, 300L, 400.75);
            D3.LongDoublePoint point2 = D3.LongDoublePoint.of(100L, 200L, 300L, 400.75);
            D3.LongDoublePoint point3 = D3.LongDoublePoint.of(100L, 200L, 300L, 400.76);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }
    }

    @Nested
    class D3LongObjPointTests {

        @Test
        void ofPreservesAnIntegerPayload() {
            D3.LongObjPoint<Integer> point = D3.LongObjPoint.of(10L, 20L, 30L, 42);

            assertEquals(10L, point.x());
            assertEquals(20L, point.y());
            assertEquals(30L, point.z());
            assertEquals(Integer.valueOf(42), point.value());
        }

        @Test
        void equalPointsHaveEqualHashes() {
            D3.LongObjPoint<Integer> point1 = D3.LongObjPoint.of(10L, 20L, 30L, 100);
            D3.LongObjPoint<Integer> point2 = D3.LongObjPoint.of(10L, 20L, 30L, 100);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void toStringShowsEveryComponentInOrder() {
            D3.LongObjPoint<Integer> point = D3.LongObjPoint.of(10L, 20L, 30L, 42);
            assertEquals("LongObjPoint[x=10, y=20, z=30, value=42]", point.toString());
        }

        @Test
        void equalityIncludesNullAndNonNullPayloads() {
            D3.LongObjPoint<Integer> point1 = D3.LongObjPoint.of(10L, 20L, 30L, 100);
            D3.LongObjPoint<Integer> point2 = D3.LongObjPoint.of(10L, 20L, 30L, 100);
            D3.LongObjPoint<Integer> point3 = D3.LongObjPoint.of(10L, 20L, 30L, 101);
            D3.LongObjPoint<Integer> point4 = D3.LongObjPoint.of(10L, 20L, 30L, null);
            D3.LongObjPoint<Integer> point5 = D3.LongObjPoint.of(10L, 20L, 30L, null);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
            assertFalse(point1.equals(point4));
            assertTrue(point4.equals(point5));
        }
    }

    @Nested
    class D3DoubleBytePointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void ofPreservesEveryComponent(double x, double y, double z, byte value) {
            D3.DoubleBytePoint point = D3.DoubleBytePoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> factoryInputs() {
            return Stream.of(Arguments.of(10.5, 20.7, 30.9, (byte) 40));
        }

        @Test
        void equalPointsHaveEqualHashes() {
            D3.DoubleBytePoint point1 = D3.DoubleBytePoint.of(10.5, 20.7, 30.9, (byte) 40);
            D3.DoubleBytePoint point2 = D3.DoubleBytePoint.of(10.5, 20.7, 30.9, (byte) 40);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void toStringShowsEveryComponentInOrder() {
            D3.DoubleBytePoint point = D3.DoubleBytePoint.of(10.5, 20.7, 30.9, (byte) 40);
            assertEquals("DoubleBytePoint[x=10.5, y=20.7, z=30.9, value=40]", point.toString());
            assertEquals("DoubleBytePoint[x=1.25, y=2.5, z=-3.75, value=127]", D3.DoubleBytePoint.of(1.25, 2.5, -3.75, Byte.MAX_VALUE).toString());
        }

        @Test
        void equalityIncludesThePayload() {
            D3.DoubleBytePoint point1 = D3.DoubleBytePoint.of(10.5, 20.7, 30.9, (byte) 40);
            D3.DoubleBytePoint point2 = D3.DoubleBytePoint.of(10.5, 20.7, 30.9, (byte) 40);
            D3.DoubleBytePoint point3 = D3.DoubleBytePoint.of(10.5, 20.7, 30.9, (byte) 41);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }
    }

    @Nested
    class D3DoubleIntPointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void ofPreservesEveryComponent(double x, double y, double z, int value) {
            D3.DoubleIntPoint point = D3.DoubleIntPoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> factoryInputs() {
            return Stream.of(Arguments.of(1.1, 2.2, 3.3, 400));
        }

        @Test
        void equalPointsHaveEqualHashes() {
            D3.DoubleIntPoint point1 = D3.DoubleIntPoint.of(1.1, 2.2, 3.3, 400);
            D3.DoubleIntPoint point2 = D3.DoubleIntPoint.of(1.1, 2.2, 3.3, 400);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void toStringShowsEveryComponentInOrder() {
            D3.DoubleIntPoint point = D3.DoubleIntPoint.of(1.1, 2.2, 3.3, 400);
            assertEquals("DoubleIntPoint[x=1.1, y=2.2, z=3.3, value=400]", point.toString());
            assertEquals("DoubleIntPoint[x=0.0, y=-0.0, z=NaN, value=2147483647]", D3.DoubleIntPoint.of(0, -0.0, Double.NaN, Integer.MAX_VALUE).toString());
        }

        @Test
        void equalityIncludesThePayload() {
            D3.DoubleIntPoint point1 = D3.DoubleIntPoint.of(1.1, 2.2, 3.3, 400);
            D3.DoubleIntPoint point2 = D3.DoubleIntPoint.of(1.1, 2.2, 3.3, 400);
            D3.DoubleIntPoint point3 = D3.DoubleIntPoint.of(1.1, 2.2, 3.3, 401);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }
    }

    @Nested
    class D3DoubleLongPointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void ofPreservesEveryComponent(double x, double y, double z, long value) {
            D3.DoubleLongPoint point = D3.DoubleLongPoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> factoryInputs() {
            return Stream.of(Arguments.of(5.5, 10.75, 15.25, 1000000L));
        }

        @Test
        void equalPointsHaveEqualHashes() {
            D3.DoubleLongPoint point1 = D3.DoubleLongPoint.of(5.5, 10.75, 15.25, 1000000L);
            D3.DoubleLongPoint point2 = D3.DoubleLongPoint.of(5.5, 10.75, 15.25, 1000000L);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void toStringShowsEveryComponentInOrder() {
            D3.DoubleLongPoint point = D3.DoubleLongPoint.of(5.5, 10.75, 15.25, 1000000L);
            assertEquals("DoubleLongPoint[x=5.5, y=10.75, z=15.25, value=1000000]", point.toString());
            assertEquals("DoubleLongPoint[x=0.0, y=1.0, z=2.0, value=-9223372036854775808]", D3.DoubleLongPoint.of(0, 1, 2, Long.MIN_VALUE).toString());
        }

        @Test
        void equalityIncludesThePayload() {
            D3.DoubleLongPoint point1 = D3.DoubleLongPoint.of(5.5, 10.75, 15.25, 1000000L);
            D3.DoubleLongPoint point2 = D3.DoubleLongPoint.of(5.5, 10.75, 15.25, 1000000L);
            D3.DoubleLongPoint point3 = D3.DoubleLongPoint.of(5.5, 10.75, 15.25, 1000001L);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }
    }

    @Nested
    class D3DoubleDoublePointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void ofPreservesEveryComponent(double x, double y, double z, double value) {
            D3.DoubleDoublePoint point = D3.DoubleDoublePoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> factoryInputs() {
            return Stream.of(Arguments.of(10.5, 20.7, 30.9, 40.1));
        }

        @Test
        void equalPointsHaveEqualHashes() {
            D3.DoubleDoublePoint point1 = D3.DoubleDoublePoint.of(10.5, 20.7, 30.9, 40.1);
            D3.DoubleDoublePoint point2 = D3.DoubleDoublePoint.of(10.5, 20.7, 30.9, 40.1);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void toStringShowsEveryComponentInOrder() {
            D3.DoubleDoublePoint point = D3.DoubleDoublePoint.of(1.1, 2.2, 3.3, 4.4);
            assertEquals("DoubleDoublePoint[x=1.1, y=2.2, z=3.3, value=4.4]", point.toString());
            final double nan = Double.longBitsToDouble(0x7ff8_0000_0000_0001L);
            assertEquals("DoubleDoublePoint[x=" + Double.MAX_VALUE + ", y=" + Double.MIN_VALUE + ", z=" + -Double.MAX_VALUE + ", value=NaN]",
                    D3.DoubleDoublePoint.of(Double.MAX_VALUE, Double.MIN_VALUE, -Double.MAX_VALUE, nan).toString());
        }

        @Test
        void equalityIncludesThePayload() {
            D3.DoubleDoublePoint point1 = D3.DoubleDoublePoint.of(10.5, 20.7, 30.9, 40.1);
            D3.DoubleDoublePoint point2 = D3.DoubleDoublePoint.of(10.5, 20.7, 30.9, 40.1);
            D3.DoubleDoublePoint point3 = D3.DoubleDoublePoint.of(10.5, 20.7, 30.9, 40.2);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void distinctNaNEncodingsCompareEqualWithoutChangingTheStoredComponents() {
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
    }

    @Nested
    class D3DoubleObjPointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void ofPreservesEveryComponent(double x, double y, double z, Object value) {
            D3.DoubleObjPoint<Object> point = D3.DoubleObjPoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        private static Stream<Arguments> factoryInputs() {
            return Stream.of(Arguments.of(1.5, 2.5, 3.5, "test"));
        }

        @Test
        void equalPointsHaveEqualHashes() {
            D3.DoubleObjPoint<String> point1 = D3.DoubleObjPoint.of(1.5, 2.5, 3.5, "hello");
            D3.DoubleObjPoint<String> point2 = D3.DoubleObjPoint.of(1.5, 2.5, 3.5, "hello");

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void toStringShowsEveryComponentInOrder() {
            D3.DoubleObjPoint<String> point = D3.DoubleObjPoint.of(1.5, 2.5, 3.5, "test");
            assertEquals("DoubleObjPoint[x=1.5, y=2.5, z=3.5, value=test]", point.toString());
        }

        @Test
        void equalityIncludesNullAndNonNullPayloads() {
            D3.DoubleObjPoint<String> point1 = D3.DoubleObjPoint.of(1.5, 2.5, 3.5, "hello");
            D3.DoubleObjPoint<String> point2 = D3.DoubleObjPoint.of(1.5, 2.5, 3.5, "hello");
            D3.DoubleObjPoint<String> point3 = D3.DoubleObjPoint.of(1.5, 2.5, 3.5, "world");
            D3.DoubleObjPoint<String> point4 = D3.DoubleObjPoint.of(1.5, 2.5, 3.5, null);
            D3.DoubleObjPoint<String> point5 = D3.DoubleObjPoint.of(1.5, 2.5, 3.5, null);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
            assertFalse(point1.equals(point4));
            assertTrue(point4.equals(point5));
        }
    }
}
