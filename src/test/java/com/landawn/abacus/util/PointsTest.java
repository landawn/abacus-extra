package com.landawn.abacus.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.BitSet;
import java.util.HashSet;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import com.landawn.abacus.util.Points.D2;
import com.landawn.abacus.util.Points.D2.ByteBytePoint;
import com.landawn.abacus.util.Points.D2.ByteDoublePoint;
import com.landawn.abacus.util.Points.D2.ByteIntPoint;
import com.landawn.abacus.util.Points.D2.ByteLongPoint;
import com.landawn.abacus.util.Points.D2.ByteObjPoint;
import com.landawn.abacus.util.Points.D2.DoubleBytePoint;
import com.landawn.abacus.util.Points.D2.DoubleDoublePoint;
import com.landawn.abacus.util.Points.D2.DoubleIntPoint;
import com.landawn.abacus.util.Points.D2.DoubleLongPoint;
import com.landawn.abacus.util.Points.D2.DoubleObjPoint;
import com.landawn.abacus.util.Points.D2.IntBytePoint;
import com.landawn.abacus.util.Points.D2.IntDoublePoint;
import com.landawn.abacus.util.Points.D2.IntIntPoint;
import com.landawn.abacus.util.Points.D2.IntLongPoint;
import com.landawn.abacus.util.Points.D2.IntObjPoint;
import com.landawn.abacus.util.Points.D2.LongBytePoint;
import com.landawn.abacus.util.Points.D2.LongDoublePoint;
import com.landawn.abacus.util.Points.D2.LongIntPoint;
import com.landawn.abacus.util.Points.D2.LongLongPoint;
import com.landawn.abacus.util.Points.D2.LongObjPoint;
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

        @Test
        void byteBytePoint_equals() {
            D2.ByteBytePoint point1 = D2.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 3);
            D2.ByteBytePoint point2 = D2.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 3);
            D2.ByteBytePoint point3 = D2.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 4);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
            assertTrue(point1.equals(point1));
        }

        @Test
        void byteBytePoint_equals_different() {
            Points.D2.ByteBytePoint p1 = Points.D2.ByteBytePoint.of((byte) 10, (byte) 20, (byte) 30);
            Points.D2.ByteBytePoint p2 = Points.D2.ByteBytePoint.of((byte) 10, (byte) 20, (byte) 31);
            assertFalse(p1.equals(p2));
        }

        @Test
        void byteBytePoint_equals_differentType() {
            Points.D2.ByteBytePoint p = Points.D2.ByteBytePoint.of((byte) 10, (byte) 20, (byte) 30);
            assertFalse(p.equals("not a point"));
        }

        @Test
        void byteBytePoint_equals_differentX() {
            D2.ByteBytePoint point1 = D2.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 3);
            D2.ByteBytePoint point2 = D2.ByteBytePoint.of((byte) 10, (byte) 2, (byte) 3);

            assertFalse(point1.equals(point2));
        }

        @Test
        void byteBytePoint_equals_differentY() {
            D2.ByteBytePoint point1 = D2.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 3);
            D2.ByteBytePoint point2 = D2.ByteBytePoint.of((byte) 1, (byte) 20, (byte) 3);

            assertFalse(point1.equals(point2));
        }

        @Test
        void byteBytePoint_equals_null() {
            Points.D2.ByteBytePoint p = Points.D2.ByteBytePoint.of((byte) 10, (byte) 20, (byte) 30);
            assertFalse(p.equals(null));
        }

        @Test
        void byteBytePoint_equals_same() {
            Points.D2.ByteBytePoint p1 = Points.D2.ByteBytePoint.of((byte) 10, (byte) 20, (byte) 30);
            Points.D2.ByteBytePoint p2 = Points.D2.ByteBytePoint.of((byte) 10, (byte) 20, (byte) 30);
            assertEquals(p1, p2);
            assertTrue(p1.equals(p2));
        }

        @Test
        void byteBytePoint_equals_self() {
            Points.D2.ByteBytePoint p = Points.D2.ByteBytePoint.of((byte) 10, (byte) 20, (byte) 30);
            assertTrue(p.equals(p));
        }

        @Test
        void byteBytePoint_equals_values_ByteBytePoint_of1_2_3() {
            ByteBytePoint point1 = ByteBytePoint.of((byte) 1, (byte) 2, (byte) 3);
            ByteBytePoint point2 = ByteBytePoint.of((byte) 1, (byte) 2, (byte) 3);
            ByteBytePoint point3 = ByteBytePoint.of((byte) 1, (byte) 2, (byte) 4);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
            assertTrue(point1.equals(point1));
            assertFalse(point1.equals(null));
            assertFalse(point1.equals("string"));
        }

        @Test
        void byteBytePoint_hashCode() {
            D2.ByteBytePoint point1 = D2.ByteBytePoint.of((byte) 5, (byte) 10, (byte) 15);
            D2.ByteBytePoint point2 = D2.ByteBytePoint.of((byte) 5, (byte) 10, (byte) 15);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void byteBytePoint_hashCode_consistency() {
            D2.ByteBytePoint point = D2.ByteBytePoint.of((byte) 5, (byte) 10, (byte) 15);
            int hash1 = point.hashCode();
            int hash2 = point.hashCode();

            assertEquals(hash1, hash2);
        }

        @Test
        void byteBytePointDifferentValuesRemainDistinctKeys() {
            Points.D2.ByteBytePoint p1 = Points.D2.ByteBytePoint.of((byte) 10, (byte) 20, (byte) 30);
            Points.D2.ByteBytePoint p2 = Points.D2.ByteBytePoint.of((byte) 10, (byte) 20, (byte) 31);
            assertDistinctKeys(p1, p2);
        }

        @Test
        void byteBytePoint_hashCode_same() {
            Points.D2.ByteBytePoint p1 = Points.D2.ByteBytePoint.of((byte) 10, (byte) 20, (byte) 30);
            Points.D2.ByteBytePoint p2 = Points.D2.ByteBytePoint.of((byte) 10, (byte) 20, (byte) 30);
            assertEquals(p1.hashCode(), p2.hashCode());
        }

        @Test
        void byteBytePoint_hashCode_values_ByteBytePoint_of1_2_3() {
            ByteBytePoint point1 = ByteBytePoint.of((byte) 1, (byte) 2, (byte) 3);
            ByteBytePoint point2 = ByteBytePoint.of((byte) 1, (byte) 2, (byte) 3);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void byteBytePoint_toString() {
            D2.ByteBytePoint point = D2.ByteBytePoint.of((byte) 10, (byte) 20, (byte) 30);
            String result = point.toString();

            assertNotNull(result);
            assertTrue(result.contains("10"));
            assertTrue(result.contains("20"));
            assertTrue(result.contains("30"));
        }

        @Test
        void byteBytePoint_toString_format() {
            D2.ByteBytePoint point = D2.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 3);
            String result = point.toString();

            assertEquals("ByteBytePoint[x=1, y=2, value=3]", result);
        }

        @Test
        void byteBytePoint_toString_values_ByteBytePoint_of10_20_30() {
            ByteBytePoint point = ByteBytePoint.of((byte) 10, (byte) 20, (byte) 30);

            assertEquals("ByteBytePoint[x=10, y=20, value=30]", point.toString());
        }

        @Test
        void byteBytePoint_toString_values_Points_D2_ByteBytePoint_of10_20_30() {
            Points.D2.ByteBytePoint point = Points.D2.ByteBytePoint.of((byte) 10, (byte) 20, (byte) 30);
            String str = point.toString();
            assertNotNull(str);
            assertTrue(str.contains("10"));
            assertTrue(str.contains("20"));
            assertTrue(str.contains("30"));
        }

        @Test
        void byteBytePointEqualsAndHashCode() {
            Points.D2.ByteBytePoint point1 = Points.D2.ByteBytePoint.of((byte) 5, (byte) 10, (byte) 15);
            Points.D2.ByteBytePoint point2 = Points.D2.ByteBytePoint.of((byte) 5, (byte) 10, (byte) 15);
            Points.D2.ByteBytePoint point3 = Points.D2.ByteBytePoint.of((byte) 5, (byte) 10, (byte) 16);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
            assertFalse(point1.equals(null));
            assertFalse(point1.equals("not a point"));
            assertTrue(point1.equals(point1));

            assertEquals(point1.hashCode(), point2.hashCode());
            assertDistinctKeys(point1, point3);
        }

        @Test
        void byteBytePointToString() {
            Points.D2.ByteBytePoint point = Points.D2.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 3);
            String str = point.toString();

            assertTrue(str.contains("1"));
            assertTrue(str.contains("2"));
            assertTrue(str.contains("3"));
            assertEquals("ByteBytePoint[x=1, y=2, value=3]", str);
        }

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void of_coordinatesAndValue_preservesComponents(byte x, byte y, byte value) {
            Points.D2.ByteBytePoint point = Points.D2.ByteBytePoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        @Test
        void toString_byteBytePoint_format() {
            D2.ByteBytePoint point = D2.ByteBytePoint.of((byte) -128, (byte) 127, (byte) 0);
            String result = point.toString();

            assertEquals("ByteBytePoint[x=-128, y=127, value=0]", result);
        }

        private static java.util.stream.Stream<Arguments> factoryInputs() {
            return java.util.stream.Stream.of(Arguments.of((byte) 10, (byte) 20, (byte) 5), Arguments.of((byte) 10, (byte) 20, (byte) 100),
                    Arguments.of(Byte.MIN_VALUE, Byte.MAX_VALUE, (byte) 0), Arguments.of((byte) -10, (byte) -20, (byte) -30),
                    Arguments.of((byte) 0, (byte) 0, (byte) 0), Arguments.of((byte) -10, (byte) -20, (byte) -100),
                    Arguments.of(Byte.MAX_VALUE, Byte.MAX_VALUE, Byte.MAX_VALUE), Arguments.of((byte) 10, (byte) 20, (byte) 30));
        }
    }

    @Nested
    class D2ByteIntPointTests {

        @Test
        void byteIntPoint_equals() {
            D2.ByteIntPoint point1 = D2.ByteIntPoint.of((byte) 1, (byte) 2, 300);
            D2.ByteIntPoint point2 = D2.ByteIntPoint.of((byte) 1, (byte) 2, 300);
            D2.ByteIntPoint point3 = D2.ByteIntPoint.of((byte) 1, (byte) 2, 400);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void byteIntPoint_equals_differentClass() {
            D2.ByteIntPoint point = D2.ByteIntPoint.of((byte) 1, (byte) 2, 3);
            D2.ByteBytePoint other = D2.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 3);

            assertFalse(point.equals(other));
        }

        @Test
        void byteIntPoint_equals_null() {
            D2.ByteIntPoint point = D2.ByteIntPoint.of((byte) 1, (byte) 2, 3);

            assertFalse(point.equals(null));
        }

        @Test
        void byteIntPoint_equals_values_ByteIntPoint_of1_2_100() {
            ByteIntPoint point1 = ByteIntPoint.of((byte) 1, (byte) 2, 100);
            ByteIntPoint point2 = ByteIntPoint.of((byte) 1, (byte) 2, 100);
            ByteIntPoint point3 = ByteIntPoint.of((byte) 1, (byte) 2, 200);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
            assertTrue(point1.equals(point1));
            assertFalse(point1.equals(null));
        }

        @Test
        void byteIntPoint_equals_values_Points_D2_ByteIntPoint_of10_20_100() {
            Points.D2.ByteIntPoint p1 = Points.D2.ByteIntPoint.of((byte) 10, (byte) 20, 100);
            Points.D2.ByteIntPoint p2 = Points.D2.ByteIntPoint.of((byte) 10, (byte) 20, 100);
            assertEquals(p1, p2);
        }

        @Test
        void byteIntPoint_hashCode() {
            D2.ByteIntPoint point1 = D2.ByteIntPoint.of((byte) 5, (byte) 10, 500);
            D2.ByteIntPoint point2 = D2.ByteIntPoint.of((byte) 5, (byte) 10, 500);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void byteIntPointDifferentValuesRemainDistinctKeys() {
            D2.ByteIntPoint point1 = D2.ByteIntPoint.of((byte) 1, (byte) 2, 100);
            D2.ByteIntPoint point2 = D2.ByteIntPoint.of((byte) 1, (byte) 2, 200);

            assertDistinctKeys(point1, point2);
        }

        @Test
        void byteIntPoint_hashCode_values_ByteIntPoint_of1_2_100() {
            ByteIntPoint point1 = ByteIntPoint.of((byte) 1, (byte) 2, 100);
            ByteIntPoint point2 = ByteIntPoint.of((byte) 1, (byte) 2, 100);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void byteIntPoint_hashCode_values_Points_D2_ByteIntPoint_of10_20_100() {
            Points.D2.ByteIntPoint p1 = Points.D2.ByteIntPoint.of((byte) 10, (byte) 20, 100);
            Points.D2.ByteIntPoint p2 = Points.D2.ByteIntPoint.of((byte) 10, (byte) 20, 100);
            assertEquals(p1.hashCode(), p2.hashCode());
        }

        @Test
        void byteIntPoint_toString() {
            D2.ByteIntPoint point = D2.ByteIntPoint.of((byte) 10, (byte) 20, 999);
            String result = point.toString();

            assertNotNull(result);
            assertTrue(result.contains("999"));
        }

        @Test
        void byteIntPoint_toString_values_ByteIntPoint_of10_20_300() {
            ByteIntPoint point = ByteIntPoint.of((byte) 10, (byte) 20, 300);

            assertEquals("ByteIntPoint[x=10, y=20, value=300]", point.toString());
        }

        @Test
        void byteIntPoint_toString_values_Points_D2_ByteIntPoint_of5_10_50() {
            Points.D2.ByteIntPoint point = Points.D2.ByteIntPoint.of((byte) 5, (byte) 10, 50);
            String str = point.toString();
            assertTrue(str.contains("5"));
            assertTrue(str.contains("10"));
            assertTrue(str.contains("50"));
        }

        @Test
        void byteIntPointEqualsAndHashCode() {
            Points.D2.ByteIntPoint point1 = Points.D2.ByteIntPoint.of((byte) 1, (byte) 2, 300);
            Points.D2.ByteIntPoint point2 = Points.D2.ByteIntPoint.of((byte) 1, (byte) 2, 300);
            Points.D2.ByteIntPoint point3 = Points.D2.ByteIntPoint.of((byte) 1, (byte) 2, 301);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
            assertTrue(point1.equals(point1));

            assertEquals(point1.hashCode(), point2.hashCode());
            assertDistinctKeys(point1, point3);
        }

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void of_coordinatesAndValue_preservesComponents(byte x, byte y, int value) {
            Points.D2.ByteIntPoint point = Points.D2.ByteIntPoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static java.util.stream.Stream<Arguments> factoryInputs() {
            return java.util.stream.Stream.of(Arguments.of((byte) 5, (byte) 10, 100), Arguments.of((byte) 5, (byte) 10, 1000),
                    Arguments.of((byte) 10, (byte) 20, 100), Arguments.of((byte) 10, (byte) 20, Integer.MAX_VALUE),
                    Arguments.of((byte) -10, (byte) -20, Integer.MIN_VALUE), Arguments.of((byte) 10, (byte) 20, 1000), Arguments.of((byte) 10, (byte) 20, 300));
        }
    }

    @Nested
    class D2ByteLongPointTests {

        @Test
        void byteLongPoint() {
            Points.D2.ByteLongPoint point = Points.D2.ByteLongPoint.of((byte) 10, (byte) 20, 1000L);

            assertEquals(10, point.x());
            assertEquals(20, point.y());
            assertEquals(1000L, point.value());

            // Test equals and hashCode
            Points.D2.ByteLongPoint point2 = Points.D2.ByteLongPoint.of((byte) 10, (byte) 20, 1000L);
            Points.D2.ByteLongPoint point3 = Points.D2.ByteLongPoint.of((byte) 10, (byte) 20, 1001L);

            assertTrue(point.equals(point2));
            assertFalse(point.equals(point3));
            assertEquals(point.hashCode(), point2.hashCode());
            assertDistinctKeys(point, point3);

            // Test toString
            assertEquals("ByteLongPoint[x=10, y=20, value=1000]", point.toString());
        }

        @Test
        void byteLongPoint_equals() {
            D2.ByteLongPoint point1 = D2.ByteLongPoint.of((byte) 1, (byte) 2, 3000L);
            D2.ByteLongPoint point2 = D2.ByteLongPoint.of((byte) 1, (byte) 2, 3000L);
            D2.ByteLongPoint point3 = D2.ByteLongPoint.of((byte) 1, (byte) 2, 4000L);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void byteLongPoint_equals_values_ByteLongPoint_of1_2_1000L() {
            ByteLongPoint point1 = ByteLongPoint.of((byte) 1, (byte) 2, 1000L);
            ByteLongPoint point2 = ByteLongPoint.of((byte) 1, (byte) 2, 1000L);
            ByteLongPoint point3 = ByteLongPoint.of((byte) 1, (byte) 2, 2000L);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void byteLongPoint_equals_values_Points_D2_ByteLongPoint_of10_20_1000L() {
            Points.D2.ByteLongPoint p1 = Points.D2.ByteLongPoint.of((byte) 10, (byte) 20, 1000L);
            Points.D2.ByteLongPoint p2 = Points.D2.ByteLongPoint.of((byte) 10, (byte) 20, 1000L);
            assertEquals(p1, p2);
        }

        @Test
        void byteLongPoint_hashCode() {
            D2.ByteLongPoint point1 = D2.ByteLongPoint.of((byte) 5, (byte) 10, 5000L);
            D2.ByteLongPoint point2 = D2.ByteLongPoint.of((byte) 5, (byte) 10, 5000L);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void byteLongPoint_hashCode_values_ByteLongPoint_of1_2_1000L() {
            ByteLongPoint point1 = ByteLongPoint.of((byte) 1, (byte) 2, 1000L);
            ByteLongPoint point2 = ByteLongPoint.of((byte) 1, (byte) 2, 1000L);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void byteLongPoint_toString() {
            D2.ByteLongPoint point = D2.ByteLongPoint.of((byte) 10, (byte) 20, 99999L);
            String result = point.toString();

            assertNotNull(result);
            assertTrue(result.contains("99999"));
        }

        @Test
        void byteLongPoint_toString_negativeValues() {
            D2.ByteLongPoint point = D2.ByteLongPoint.of((byte) -1, (byte) -2, -3L);
            String result = point.toString();

            assertTrue(result.contains("-1"));
            assertTrue(result.contains("-2"));
            assertTrue(result.contains("-3"));
        }

        @Test
        void byteLongPoint_toString_values_ByteLongPoint_of10_20_3000L() {
            ByteLongPoint point = ByteLongPoint.of((byte) 10, (byte) 20, 3000L);

            assertEquals("ByteLongPoint[x=10, y=20, value=3000]", point.toString());
        }

        @Test
        void byteLongPoint_toString_values_Points_D2_ByteLongPoint_of5_10_500L() {
            Points.D2.ByteLongPoint point = Points.D2.ByteLongPoint.of((byte) 5, (byte) 10, 500L);
            String str = point.toString();
            assertTrue(str.contains("5"));
            assertTrue(str.contains("10"));
        }

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void of_coordinatesAndValue_preservesComponents(byte x, byte y, long value) {
            Points.D2.ByteLongPoint point = Points.D2.ByteLongPoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static java.util.stream.Stream<Arguments> factoryInputs() {
            return java.util.stream.Stream.of(Arguments.of((byte) 3, (byte) 7, 1000000000L), Arguments.of((byte) 10, (byte) 20, 1000L),
                    Arguments.of((byte) 10, (byte) 20, Long.MAX_VALUE), Arguments.of((byte) -10, (byte) -20, Long.MIN_VALUE),
                    Arguments.of((byte) 5, (byte) 10, 0L), Arguments.of((byte) 10, (byte) 20, 1000000L), Arguments.of((byte) 10, (byte) 20, 3000L));
        }
    }

    @Nested
    class D2ByteDoublePointTests {

        @Test
        void byteDoublePoint() {
            Points.D2.ByteDoublePoint point = Points.D2.ByteDoublePoint.of((byte) 5, (byte) 10, 15.5);

            assertEquals(5, point.x());
            assertEquals(10, point.y());
            assertEquals(15.5, point.value(), 0.001);

            // Test equals and hashCode
            Points.D2.ByteDoublePoint point2 = Points.D2.ByteDoublePoint.of((byte) 5, (byte) 10, 15.5);
            Points.D2.ByteDoublePoint point3 = Points.D2.ByteDoublePoint.of((byte) 5, (byte) 10, 15.6);

            assertTrue(point.equals(point2));
            assertFalse(point.equals(point3));
            assertEquals(point.hashCode(), point2.hashCode());

            // Test toString
            assertTrue(point.toString().contains("15.5"));
        }

        @Test
        void byteDoublePoint_equals() {
            D2.ByteDoublePoint point1 = D2.ByteDoublePoint.of((byte) 1, (byte) 2, 3.14);
            D2.ByteDoublePoint point2 = D2.ByteDoublePoint.of((byte) 1, (byte) 2, 3.14);
            D2.ByteDoublePoint point3 = D2.ByteDoublePoint.of((byte) 1, (byte) 2, 2.71);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void byteDoublePoint_equals_values_ByteDoublePoint_of1_2_3_14() {
            ByteDoublePoint point1 = ByteDoublePoint.of((byte) 1, (byte) 2, 3.14);
            ByteDoublePoint point2 = ByteDoublePoint.of((byte) 1, (byte) 2, 3.14);
            ByteDoublePoint point3 = ByteDoublePoint.of((byte) 1, (byte) 2, 2.71);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void byteDoublePoint_equals_values_Points_D2_ByteDoublePoint_of10_20_99_99() {
            Points.D2.ByteDoublePoint p1 = Points.D2.ByteDoublePoint.of((byte) 10, (byte) 20, 99.99);
            Points.D2.ByteDoublePoint p2 = Points.D2.ByteDoublePoint.of((byte) 10, (byte) 20, 99.99);
            assertEquals(p1, p2);
        }

        @Test
        void byteDoublePoint_hashCode() {
            D2.ByteDoublePoint point1 = D2.ByteDoublePoint.of((byte) 5, (byte) 10, 50.5);
            D2.ByteDoublePoint point2 = D2.ByteDoublePoint.of((byte) 5, (byte) 10, 50.5);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void byteDoublePoint_hashCode_values_ByteDoublePoint_of1_2_3_14() {
            ByteDoublePoint point1 = ByteDoublePoint.of((byte) 1, (byte) 2, 3.14);
            ByteDoublePoint point2 = ByteDoublePoint.of((byte) 1, (byte) 2, 3.14);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void byteDoublePoint_naN() {
            D2.ByteDoublePoint point1 = D2.ByteDoublePoint.of((byte) 1, (byte) 2, Double.NaN);
            D2.ByteDoublePoint point2 = D2.ByteDoublePoint.of((byte) 1, (byte) 2, Double.NaN);

            assertTrue(point1.equals(point2));
        }

        @Test
        void byteDoublePoint_negativeZero() {
            D2.ByteDoublePoint point1 = D2.ByteDoublePoint.of((byte) 1, (byte) 2, 0.0);
            D2.ByteDoublePoint point2 = D2.ByteDoublePoint.of((byte) 1, (byte) 2, -0.0);

            assertFalse(point1.equals(point2));
        }

        @Test
        void byteDoublePoint_toString() {
            D2.ByteDoublePoint point = D2.ByteDoublePoint.of((byte) 10, (byte) 20, 99.99);
            String result = point.toString();

            assertNotNull(result);
        }

        @Test
        void byteDoublePoint_toString_values_ByteDoublePoint_of10_20_3_14() {
            ByteDoublePoint point = ByteDoublePoint.of((byte) 10, (byte) 20, 3.14);

            String str = point.toString();
            assertTrue(str.contains("10"));
            assertTrue(str.contains("20"));
            assertTrue(str.contains("3.14"));
        }

        @Test
        void byteDoublePoint_toString_values_Points_D2_ByteDoublePoint_of5_10_50_5() {
            Points.D2.ByteDoublePoint point = Points.D2.ByteDoublePoint.of((byte) 5, (byte) 10, 50.5);
            String str = point.toString();
            assertTrue(str.contains("5"));
            assertTrue(str.contains("10"));
        }

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void of_coordinatesAndValue_preservesComponents(byte x, byte y, double value) {
            Points.D2.ByteDoublePoint point = Points.D2.ByteDoublePoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static java.util.stream.Stream<Arguments> factoryInputs() {
            return java.util.stream.Stream.of(Arguments.of((byte) 2, (byte) 4, 3.14159), Arguments.of((byte) 10, (byte) 20, 100.5),
                    Arguments.of((byte) 10, (byte) 20, Double.MAX_VALUE), Arguments.of((byte) 10, (byte) 20, Double.MIN_VALUE),
                    Arguments.of((byte) 1, (byte) 2, Double.POSITIVE_INFINITY), Arguments.of((byte) 1, (byte) 2, Double.NEGATIVE_INFINITY),
                    Arguments.of((byte) 10, (byte) 20, 99.99), Arguments.of((byte) 0, (byte) 0, 0.0), Arguments.of((byte) 10, (byte) 20, -99.99),
                    Arguments.of((byte) 10, (byte) 20, 3.14));
        }
    }

    @Nested
    class D2ByteObjPointTests {

        @Test
        void byteObjPoint() {
            String value = "test string";
            Points.D2.ByteObjPoint<String> point = Points.D2.ByteObjPoint.of((byte) 1, (byte) 2, value);

            assertEquals(1, point.x());
            assertEquals(2, point.y());
            assertEquals(value, point.value());

            // Test equals and hashCode with null values
            Points.D2.ByteObjPoint<String> point1 = Points.D2.ByteObjPoint.of((byte) 1, (byte) 2, "hello");
            Points.D2.ByteObjPoint<String> point2 = Points.D2.ByteObjPoint.of((byte) 1, (byte) 2, "hello");
            Points.D2.ByteObjPoint<String> point3 = Points.D2.ByteObjPoint.of((byte) 1, (byte) 2, "world");
            Points.D2.ByteObjPoint<String> point4 = Points.D2.ByteObjPoint.of((byte) 1, (byte) 2, null);
            Points.D2.ByteObjPoint<String> point5 = Points.D2.ByteObjPoint.of((byte) 1, (byte) 2, null);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
            assertFalse(point1.equals(point4));
            assertTrue(point4.equals(point5));

            assertEquals(point1.hashCode(), point2.hashCode());
            assertDistinctKeys(point1, point3);
            assertEquals(point4.hashCode(), point5.hashCode());

            // Test toString
            assertTrue(point.toString().contains("test string"));
        }

        @Test
        void byteObjPoint_equals() {
            D2.ByteObjPoint<String> point1 = D2.ByteObjPoint.of((byte) 1, (byte) 2, "ABC");
            D2.ByteObjPoint<String> point2 = D2.ByteObjPoint.of((byte) 1, (byte) 2, "ABC");
            D2.ByteObjPoint<String> point3 = D2.ByteObjPoint.of((byte) 1, (byte) 2, "XYZ");

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void byteObjPoint_equals_differentValue() {
            Points.D2.ByteObjPoint<String> p1 = Points.D2.ByteObjPoint.of((byte) 5, (byte) 10, "test1");
            Points.D2.ByteObjPoint<String> p2 = Points.D2.ByteObjPoint.of((byte) 5, (byte) 10, "test2");
            assertFalse(p1.equals(p2));
        }

        @Test
        void byteObjPoint_equals_oneNull() {
            D2.ByteObjPoint<String> point1 = D2.ByteObjPoint.of((byte) 1, (byte) 2, "test");
            D2.ByteObjPoint<String> point2 = D2.ByteObjPoint.of((byte) 1, (byte) 2, null);

            assertFalse(point1.equals(point2));
        }

        @Test
        void byteObjPoint_equals_values_ByteObjPoint_of1_2_test() {
            ByteObjPoint<String> point1 = ByteObjPoint.of((byte) 1, (byte) 2, "test");
            ByteObjPoint<String> point2 = ByteObjPoint.of((byte) 1, (byte) 2, "test");
            ByteObjPoint<String> point3 = ByteObjPoint.of((byte) 1, (byte) 2, "other");

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void byteObjPoint_equals_values_Points_D2_ByteObjPoint_of5_10_test() {
            Points.D2.ByteObjPoint<String> p1 = Points.D2.ByteObjPoint.of((byte) 5, (byte) 10, "test");
            Points.D2.ByteObjPoint<String> p2 = Points.D2.ByteObjPoint.of((byte) 5, (byte) 10, "test");
            assertEquals(p1, p2);
        }

        @Test
        void byteObjPoint_equals_withNull() {
            D2.ByteObjPoint<String> point1 = D2.ByteObjPoint.of((byte) 1, (byte) 2, null);
            D2.ByteObjPoint<String> point2 = D2.ByteObjPoint.of((byte) 1, (byte) 2, null);

            assertTrue(point1.equals(point2));
        }

        @Test
        void byteObjPoint_hashCode() {
            D2.ByteObjPoint<String> point1 = D2.ByteObjPoint.of((byte) 5, (byte) 10, "Value");
            D2.ByteObjPoint<String> point2 = D2.ByteObjPoint.of((byte) 5, (byte) 10, "Value");

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void byteObjPoint_hashCode_values_ByteObjPoint_of1_2_test() {
            ByteObjPoint<String> point1 = ByteObjPoint.of((byte) 1, (byte) 2, "test");
            ByteObjPoint<String> point2 = ByteObjPoint.of((byte) 1, (byte) 2, "test");

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void byteObjPoint_hashCode_withNull() {
            D2.ByteObjPoint<String> point1 = D2.ByteObjPoint.of((byte) 1, (byte) 2, null);
            D2.ByteObjPoint<String> point2 = D2.ByteObjPoint.of((byte) 1, (byte) 2, null);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void byteObjPoint_toString() {
            D2.ByteObjPoint<Integer> point = D2.ByteObjPoint.of((byte) 10, (byte) 20, 999);
            String result = point.toString();

            assertNotNull(result);
        }

        @Test
        void byteObjPoint_toString_values_ByteObjPoint_of10_20_test() {
            ByteObjPoint<String> point = ByteObjPoint.of((byte) 10, (byte) 20, "test");

            String str = point.toString();
            assertTrue(str.contains("10"));
            assertTrue(str.contains("20"));
            assertTrue(str.contains("test"));
        }

        @Test
        void byteObjPoint_toString_values_Points_D2_ByteObjPoint_of5_10_test() {
            Points.D2.ByteObjPoint<String> point = Points.D2.ByteObjPoint.of((byte) 5, (byte) 10, "test");
            String str = point.toString();
            assertTrue(str.contains("5"));
            assertTrue(str.contains("10"));
        }

        @Test
        void byteObjPoint_toString_withNull() {
            D2.ByteObjPoint<String> point = D2.ByteObjPoint.of((byte) 1, (byte) 2, null);
            String result = point.toString();

            assertNotNull(result);
            assertTrue(result.contains("null"));
        }

        @Test
        void crossType_byteObjPoint_vs_intObjPoint() {
            D2.ByteObjPoint<String> bytePoint = D2.ByteObjPoint.of((byte) 10, (byte) 20, "test");
            D2.IntObjPoint<String> intPoint = D2.IntObjPoint.of(10, 20, "test");

            assertFalse(bytePoint.equals(intPoint));
            assertFalse(intPoint.equals(bytePoint));
        }

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void of_coordinatesAndValue_preservesComponents(byte x, byte y, Object value) {
            Points.D2.ByteObjPoint<Object> point = Points.D2.ByteObjPoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static java.util.stream.Stream<Arguments> factoryInputs() {
            return java.util.stream.Stream.of(Arguments.of((byte) 1, (byte) 2, "label"), Arguments.of((byte) 10, (byte) 20, "Test"),
                    Arguments.of((byte) 10, (byte) 20, null), Arguments.of((byte) 5, (byte) 10, "marker"), Arguments.of((byte) 5, (byte) 10, 42),
                    Arguments.of((byte) 5, (byte) 10, null), Arguments.of((byte) 10, (byte) 20, "test"));
        }
    }

    @Nested
    class D2IntBytePointTests {

        @Test
        void intBytePoint() {
            Points.D2.IntBytePoint point = Points.D2.IntBytePoint.of(100, 200, (byte) 50);

            assertEquals(100, point.x());
            assertEquals(200, point.y());
            assertEquals(50, point.value());

            // Test equals and hashCode
            Points.D2.IntBytePoint point2 = Points.D2.IntBytePoint.of(100, 200, (byte) 50);
            Points.D2.IntBytePoint point3 = Points.D2.IntBytePoint.of(100, 200, (byte) 51);

            assertTrue(point.equals(point2));
            assertFalse(point.equals(point3));
            assertEquals(point.hashCode(), point2.hashCode());
            assertDistinctKeys(point, point3);

            // Test toString
            assertEquals("IntBytePoint[x=100, y=200, value=50]", point.toString());
        }

        @Test
        void intBytePoint_equals() {
            D2.IntBytePoint point1 = D2.IntBytePoint.of(1, 2, (byte) 3);
            D2.IntBytePoint point2 = D2.IntBytePoint.of(1, 2, (byte) 3);
            D2.IntBytePoint point3 = D2.IntBytePoint.of(1, 2, (byte) 4);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void intBytePoint_equals_sameInstance() {
            D2.IntBytePoint point = D2.IntBytePoint.of(10, 20, (byte) 30);

            assertTrue(point.equals(point));
        }

        @Test
        void intBytePoint_equals_values_IntBytePoint_of3() {
            IntBytePoint point1 = IntBytePoint.of(10, 20, (byte) 3);
            IntBytePoint point2 = IntBytePoint.of(10, 20, (byte) 3);
            IntBytePoint point3 = IntBytePoint.of(10, 20, (byte) 4);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void intBytePoint_equals_values_Points_D2_IntBytePoint_of50() {
            Points.D2.IntBytePoint p1 = Points.D2.IntBytePoint.of(100, 200, (byte) 50);
            Points.D2.IntBytePoint p2 = Points.D2.IntBytePoint.of(100, 200, (byte) 50);
            assertEquals(p1, p2);
        }

        @Test
        void intBytePoint_hashCode() {
            D2.IntBytePoint point1 = D2.IntBytePoint.of(10, 20, (byte) 30);
            D2.IntBytePoint point2 = D2.IntBytePoint.of(10, 20, (byte) 30);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void intBytePoint_hashCode_values_IntBytePoint_of3() {
            IntBytePoint point1 = IntBytePoint.of(10, 20, (byte) 3);
            IntBytePoint point2 = IntBytePoint.of(10, 20, (byte) 3);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void intBytePoint_toString() {
            D2.IntBytePoint point = D2.IntBytePoint.of(100, 200, (byte) 99);
            String result = point.toString();

            assertNotNull(result);
            assertTrue(result.contains("100"));
        }

        @Test
        void intBytePoint_toString_values_IntBytePoint_of30() {
            IntBytePoint point = IntBytePoint.of(100, 200, (byte) 30);

            assertEquals("IntBytePoint[x=100, y=200, value=30]", point.toString());
        }

        @Test
        void intBytePoint_toString_values_Points_D2_IntBytePoint_of50() {
            Points.D2.IntBytePoint point = Points.D2.IntBytePoint.of(100, 200, (byte) 50);
            String str = point.toString();
            assertTrue(str.contains("100"));
            assertTrue(str.contains("200"));
        }

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void of_coordinatesAndValue_preservesComponents(int x, int y, byte value) {
            Points.D2.IntBytePoint point = Points.D2.IntBytePoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static java.util.stream.Stream<Arguments> factoryInputs() {
            return java.util.stream.Stream.of(Arguments.of(100, 200, (byte) 10), Arguments.of(100, 200, (byte) 50),
                    Arguments.of(Integer.MAX_VALUE, Integer.MIN_VALUE, (byte) 50), Arguments.of(-100, -200, (byte) -30), Arguments.of(0, 0, (byte) 0),
                    Arguments.of(Integer.MAX_VALUE, Integer.MIN_VALUE, (byte) 0), Arguments.of(100, 200, (byte) 30));
        }
    }

    @Nested
    class D2IntIntPointTests {

        @Test
        void crossType_intIntPoint_vs_longLongPoint() {
            D2.IntIntPoint intPoint = D2.IntIntPoint.of(10, 20, 30);
            D2.LongLongPoint longPoint = D2.LongLongPoint.of(10L, 20L, 30L);

            assertFalse(intPoint.equals(longPoint));
            assertFalse(longPoint.equals(intPoint));
        }

        @Test
        void equals_intIntPoint_null() {
            D2.IntIntPoint point = D2.IntIntPoint.of(1, 2, 3);

            assertFalse(point.equals(null));
        }

        @Test
        void equals_intIntPoint_sameReference() {
            D2.IntIntPoint point = D2.IntIntPoint.of(10, 20, 30);

            assertTrue(point.equals(point));
        }

        @Test
        void equals_intIntPoint_string() {
            D2.IntIntPoint point = D2.IntIntPoint.of(1, 2, 3);

            assertFalse(point.equals("not a point"));
        }

        @Test
        void permutingCoordinatesAndValueProducesDistinctKeys() {
            D2.IntIntPoint point1 = D2.IntIntPoint.of(1, 2, 3);
            D2.IntIntPoint point2 = D2.IntIntPoint.of(2, 1, 3);
            D2.IntIntPoint point3 = D2.IntIntPoint.of(3, 2, 1);

            assertDistinctKeys(point1, point2, point3);
        }

        @Test
        void intIntPoint_equals() {
            D2.IntIntPoint point1 = D2.IntIntPoint.of(1, 2, 3);
            D2.IntIntPoint point2 = D2.IntIntPoint.of(1, 2, 3);
            D2.IntIntPoint point3 = D2.IntIntPoint.of(1, 2, 4);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void intIntPoint_equals_differentValue() {
            Points.D2.IntIntPoint p1 = Points.D2.IntIntPoint.of(100, 200, 300);
            Points.D2.IntIntPoint p2 = Points.D2.IntIntPoint.of(100, 200, 301);
            assertFalse(p1.equals(p2));
        }

        @Test
        void intIntPoint_equals_values_IntIntPoint_of() {
            IntIntPoint point1 = IntIntPoint.of(10, 20, 30);
            IntIntPoint point2 = IntIntPoint.of(10, 20, 30);
            IntIntPoint point3 = IntIntPoint.of(10, 20, 40);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void intIntPoint_equals_values_Points_D2_IntIntPoint_of() {
            Points.D2.IntIntPoint p1 = Points.D2.IntIntPoint.of(100, 200, 300);
            Points.D2.IntIntPoint p2 = Points.D2.IntIntPoint.of(100, 200, 300);
            assertEquals(p1, p2);
        }

        @Test
        void intIntPoint_hashCode() {
            D2.IntIntPoint point1 = D2.IntIntPoint.of(5, 10, 15);
            D2.IntIntPoint point2 = D2.IntIntPoint.of(5, 10, 15);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void intIntPoint_hashCode_values_IntIntPoint_of() {
            IntIntPoint point1 = IntIntPoint.of(10, 20, 30);
            IntIntPoint point2 = IntIntPoint.of(10, 20, 30);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void intIntPoint_hashCode_values_Points_D2_IntIntPoint_of() {
            Points.D2.IntIntPoint p1 = Points.D2.IntIntPoint.of(100, 200, 300);
            Points.D2.IntIntPoint p2 = Points.D2.IntIntPoint.of(100, 200, 300);
            assertEquals(p1.hashCode(), p2.hashCode());
        }

        @Test
        void intIntPoint_toString() {
            D2.IntIntPoint point = D2.IntIntPoint.of(100, 200, 300);
            String result = point.toString();

            assertNotNull(result);
            assertTrue(result.contains("100"));
            assertTrue(result.contains("200"));
            assertTrue(result.contains("300"));
        }

        @Test
        void intIntPoint_toString_negativeValues() {
            D2.IntIntPoint point = D2.IntIntPoint.of(-10, -20, -30);
            String result = point.toString();

            assertEquals("IntIntPoint[x=-10, y=-20, value=-30]", result);
        }

        @Test
        void intIntPoint_toString_values_IntIntPoint_of() {
            IntIntPoint point = IntIntPoint.of(100, 200, 300);

            assertEquals("IntIntPoint[x=100, y=200, value=300]", point.toString());
        }

        @Test
        void intIntPoint_toString_values_Points_D2_IntIntPoint_of() {
            Points.D2.IntIntPoint point = Points.D2.IntIntPoint.of(100, 200, 300);
            String str = point.toString();
            assertTrue(str.contains("100"));
            assertTrue(str.contains("200"));
            assertTrue(str.contains("300"));
        }

        @Test
        void intIntPointEqualsAndHashCode() {
            Points.D2.IntIntPoint point1 = Points.D2.IntIntPoint.of(10, 20, 30);
            Points.D2.IntIntPoint point2 = Points.D2.IntIntPoint.of(10, 20, 30);
            Points.D2.IntIntPoint point3 = Points.D2.IntIntPoint.of(10, 20, 31);
            Points.D2.IntIntPoint point4 = Points.D2.IntIntPoint.of(11, 20, 30);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
            assertFalse(point1.equals(point4));
            assertTrue(point1.equals(point1));

            assertEquals(point1.hashCode(), point2.hashCode());
            assertDistinctKeys(point1, point3, point4);
        }

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void of_coordinatesAndValue_preservesComponents(int x, int y, int value) {
            Points.D2.IntIntPoint point = Points.D2.IntIntPoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        @Test
        void toString_intIntPoint_format() {
            D2.IntIntPoint point = D2.IntIntPoint.of(Integer.MIN_VALUE, Integer.MAX_VALUE, 0);
            String result = point.toString();

            assertEquals("IntIntPoint[x=" + Integer.MIN_VALUE + ", y=" + Integer.MAX_VALUE + ", value=0]", result);
        }

        @Test
        void xyIntIntPointPathfinding() {
            // From IntIntPoint.of Javadoc: "Use in pathfinding with cost values"
            Points.D2.IntIntPoint point = Points.D2.IntIntPoint.of(100, 200, 300);
            assertEquals(100, point.x());
            assertEquals(200, point.y());
            assertEquals(300, point.value());

            Points.D2.IntIntPoint pathNode = Points.D2.IntIntPoint.of(5, 8, 15);
            assertEquals(5, pathNode.x());
            assertEquals(8, pathNode.y());
            assertEquals(15, pathNode.value());
        }

        private static java.util.stream.Stream<Arguments> factoryInputs() {
            return java.util.stream.Stream.of(Arguments.of(10, 20, 30), Arguments.of(10, 20, 100), Arguments.of(-10, -20, -30), Arguments.of(0, 0, 0),
                    Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE),
                    Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE), Arguments.of(-100, 200, 0), Arguments.of(1000000, 2000000, 3000000),
                    Arguments.of(100, 200, 300));
        }
    }

    @Nested
    class D2IntLongPointTests {

        @Test
        void intLongPoint() {
            Points.D2.IntLongPoint point = Points.D2.IntLongPoint.of(10, 20, 5000L);

            assertEquals(10, point.x());
            assertEquals(20, point.y());
            assertEquals(5000L, point.value());

            // Test equals and hashCode
            Points.D2.IntLongPoint point2 = Points.D2.IntLongPoint.of(10, 20, 5000L);
            Points.D2.IntLongPoint point3 = Points.D2.IntLongPoint.of(10, 20, 5001L);

            assertTrue(point.equals(point2));
            assertFalse(point.equals(point3));
            assertEquals(point.hashCode(), point2.hashCode());
            assertDistinctKeys(point, point3);

            // Test toString
            assertEquals("IntLongPoint[x=10, y=20, value=5000]", point.toString());
        }

        @Test
        void intLongPoint_equals() {
            D2.IntLongPoint point1 = D2.IntLongPoint.of(1, 2, 3000L);
            D2.IntLongPoint point2 = D2.IntLongPoint.of(1, 2, 3000L);
            D2.IntLongPoint point3 = D2.IntLongPoint.of(1, 2, 4000L);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void intLongPoint_equals_values_IntLongPoint_of() {
            IntLongPoint point1 = IntLongPoint.of(10, 20, 300L);
            IntLongPoint point2 = IntLongPoint.of(10, 20, 300L);
            IntLongPoint point3 = IntLongPoint.of(10, 20, 400L);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void intLongPoint_equals_values_Points_D2_IntLongPoint_of() {
            Points.D2.IntLongPoint p1 = Points.D2.IntLongPoint.of(100, 200, 1000000L);
            Points.D2.IntLongPoint p2 = Points.D2.IntLongPoint.of(100, 200, 1000000L);
            assertEquals(p1, p2);
        }

        @Test
        void intLongPoint_hashCode() {
            D2.IntLongPoint point1 = D2.IntLongPoint.of(5, 10, 5000L);
            D2.IntLongPoint point2 = D2.IntLongPoint.of(5, 10, 5000L);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void intLongPoint_hashCode_values_IntLongPoint_of() {
            IntLongPoint point1 = IntLongPoint.of(10, 20, 300L);
            IntLongPoint point2 = IntLongPoint.of(10, 20, 300L);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void intLongPoint_toString() {
            D2.IntLongPoint point = D2.IntLongPoint.of(100, 200, 999999L);
            String result = point.toString();

            assertNotNull(result);
        }

        @Test
        void intLongPoint_toString_values_IntLongPoint_of() {
            IntLongPoint point = IntLongPoint.of(100, 200, 3000L);

            assertEquals("IntLongPoint[x=100, y=200, value=3000]", point.toString());
        }

        @Test
        void intLongPoint_toString_values_Points_D2_IntLongPoint_of() {
            Points.D2.IntLongPoint point = Points.D2.IntLongPoint.of(100, 200, 1000000L);
            String str = point.toString();
            assertTrue(str.contains("100"));
            assertTrue(str.contains("200"));
        }

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void of_coordinatesAndValue_preservesComponents(int x, int y, long value) {
            Points.D2.IntLongPoint point = Points.D2.IntLongPoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static java.util.stream.Stream<Arguments> factoryInputs() {
            return java.util.stream.Stream.of(Arguments.of(50, 75, 10000000000L), Arguments.of(10, 20, 1000L), Arguments.of(100, 200, Long.MAX_VALUE),
                    Arguments.of(-100, -200, Long.MIN_VALUE), Arguments.of(-100, 200, -3000L), Arguments.of(100, 200, 1000000L), Arguments.of(100, 200, 3000L));
        }
    }

    @Nested
    class D2IntDoublePointTests {

        @Test
        void intDoublePoint_equals() {
            D2.IntDoublePoint point1 = D2.IntDoublePoint.of(1, 2, 3.14);
            D2.IntDoublePoint point2 = D2.IntDoublePoint.of(1, 2, 3.14);
            D2.IntDoublePoint point3 = D2.IntDoublePoint.of(1, 2, 2.71);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void intDoublePoint_equals_values_IntDoublePoint_of() {
            IntDoublePoint point1 = IntDoublePoint.of(10, 20, 3.14);
            IntDoublePoint point2 = IntDoublePoint.of(10, 20, 3.14);
            IntDoublePoint point3 = IntDoublePoint.of(10, 20, 2.71);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void intDoublePoint_equals_values_Points_D2_IntDoublePoint_of() {
            Points.D2.IntDoublePoint p1 = Points.D2.IntDoublePoint.of(100, 200, 3.14159);
            Points.D2.IntDoublePoint p2 = Points.D2.IntDoublePoint.of(100, 200, 3.14159);
            assertEquals(p1, p2);
        }

        @Test
        void intDoublePoint_hashCode() {
            D2.IntDoublePoint point1 = D2.IntDoublePoint.of(5, 10, 50.5);
            D2.IntDoublePoint point2 = D2.IntDoublePoint.of(5, 10, 50.5);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void intDoublePoint_hashCode_values_IntDoublePoint_of() {
            IntDoublePoint point1 = IntDoublePoint.of(10, 20, 3.14);
            IntDoublePoint point2 = IntDoublePoint.of(10, 20, 3.14);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void intDoublePoint_naN() {
            D2.IntDoublePoint point1 = D2.IntDoublePoint.of(1, 2, Double.NaN);
            D2.IntDoublePoint point2 = D2.IntDoublePoint.of(1, 2, Double.NaN);

            assertTrue(point1.equals(point2));
        }

        @Test
        void intDoublePoint_toString() {
            D2.IntDoublePoint point = D2.IntDoublePoint.of(100, 200, 99.99);
            String result = point.toString();

            assertNotNull(result);
        }

        @Test
        void intDoublePoint_toString_values_IntDoublePoint_of() {
            IntDoublePoint point = IntDoublePoint.of(100, 200, 3.14);

            String str = point.toString();
            assertTrue(str.contains("100"));
            assertTrue(str.contains("200"));
            assertTrue(str.contains("3.14"));
        }

        @Test
        void intDoublePoint_toString_values_Points_D2_IntDoublePoint_of() {
            Points.D2.IntDoublePoint point = Points.D2.IntDoublePoint.of(100, 200, 3.14);
            String str = point.toString();
            assertTrue(str.contains("100"));
            assertTrue(str.contains("200"));
        }

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void of_coordinatesAndValue_preservesComponents(int x, int y, double value) {
            Points.D2.IntDoublePoint point = Points.D2.IntDoublePoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static java.util.stream.Stream<Arguments> factoryInputs() {
            return java.util.stream.Stream.of(Arguments.of(10, 20, 3.14159), Arguments.of(10, 20, 100.5), Arguments.of(10, 20, 1.0E-4),
                    Arguments.of(10, 20, 999999.999999), Arguments.of(-10, -20, -3.14159), Arguments.of(1, 2, Double.POSITIVE_INFINITY),
                    Arguments.of(100, 200, 3.14159), Arguments.of(100, 200, 3.14));
        }
    }

    @Nested
    class D2IntObjPointTests {

        @Test
        void distinctValuesWithEqualHashesRemainIndependentKeys() {
            // These two strings have the same specified String.hashCode().
            assertEquals("Aa".hashCode(), "BB".hashCode());
            final var map = new java.util.HashMap<IntObjPoint<String>, Integer>();
            map.put(IntObjPoint.of(1, 2, "Aa"), 10);
            map.put(IntObjPoint.of(1, 2, "BB"), 20);
            assertEquals(2, map.size());
            assertEquals(10, map.get(IntObjPoint.of(1, 2, "Aa")));
            assertEquals(20, map.get(IntObjPoint.of(1, 2, "BB")));
        }

        @Test
        void intObjPoint() {
            String value = "test value";
            Points.D2.IntObjPoint<String> point = Points.D2.IntObjPoint.of(10, 20, value);

            assertEquals(10, point.x());
            assertEquals(20, point.y());
            assertEquals(value, point.value());
        }

        @Test
        void intObjPoint_arrayValue() {
            int[] array = { 1, 2, 3 };
            D2.IntObjPoint<int[]> point = D2.IntObjPoint.of(5, 10, array);

            assertEquals(5, point.x());
            assertEquals(10, point.y());
            assertEquals(array, point.value());
        }

        @Test
        void intObjPoint_equals() {
            D2.IntObjPoint<String> point1 = D2.IntObjPoint.of(1, 2, "Value");
            D2.IntObjPoint<String> point2 = D2.IntObjPoint.of(1, 2, "Value");
            D2.IntObjPoint<String> point3 = D2.IntObjPoint.of(1, 2, "Other");

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void intObjPoint_equals_values_IntObjPoint_of() {
            IntObjPoint<String> point1 = IntObjPoint.of(10, 20, "test");
            IntObjPoint<String> point2 = IntObjPoint.of(10, 20, "test");
            IntObjPoint<String> point3 = IntObjPoint.of(10, 20, "other");

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void intObjPoint_equals_values_Points_D2_IntObjPoint_of() {
            Points.D2.IntObjPoint<String> p1 = Points.D2.IntObjPoint.of(10, 20, "test");
            Points.D2.IntObjPoint<String> p2 = Points.D2.IntObjPoint.of(10, 20, "test");
            assertEquals(p1, p2);
        }

        @Test
        void intObjPoint_hashCode() {
            D2.IntObjPoint<String> point1 = D2.IntObjPoint.of(5, 10, "ABC");
            D2.IntObjPoint<String> point2 = D2.IntObjPoint.of(5, 10, "ABC");

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void intObjPoint_hashCode_values_IntObjPoint_of() {
            IntObjPoint<String> point1 = IntObjPoint.of(10, 20, "test");
            IntObjPoint<String> point2 = IntObjPoint.of(10, 20, "test");

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void intObjPoint_of_list() {
            Points.D2.IntObjPoint<java.util.List<String>> point = Points.D2.IntObjPoint.of(10, 20, java.util.Arrays.asList("a", "b", "c"));
            assertEquals(3, point.value().size());
        }

        @Test
        void intObjPoint_toString() {
            D2.IntObjPoint<Integer> point = D2.IntObjPoint.of(100, 200, 999);
            String result = point.toString();

            assertNotNull(result);
        }

        @Test
        void intObjPoint_toString_values_IntObjPoint_of() {
            IntObjPoint<String> point = IntObjPoint.of(100, 200, "test");

            String str = point.toString();
            assertTrue(str.contains("100"));
            assertTrue(str.contains("200"));
            assertTrue(str.contains("test"));
        }

        @Test
        void intObjPoint_toString_values_Points_D2_IntObjPoint_of() {
            Points.D2.IntObjPoint<String> point = Points.D2.IntObjPoint.of(10, 20, "test");
            String str = point.toString();
            assertTrue(str.contains("10"));
            assertTrue(str.contains("20"));
        }

        @Test
        void intObjPointEqualsAndHashCode() {
            Points.D2.IntObjPoint<String> point1 = Points.D2.IntObjPoint.of(1, 2, "hello");
            Points.D2.IntObjPoint<String> point2 = Points.D2.IntObjPoint.of(1, 2, "hello");
            Points.D2.IntObjPoint<String> point3 = Points.D2.IntObjPoint.of(1, 2, "world");
            Points.D2.IntObjPoint<String> point4 = Points.D2.IntObjPoint.of(1, 2, null);
            Points.D2.IntObjPoint<String> point5 = Points.D2.IntObjPoint.of(1, 2, null);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
            assertFalse(point1.equals(point4));
            assertTrue(point4.equals(point5));

            assertEquals(point1.hashCode(), point2.hashCode());
            assertDistinctKeys(point1, point3);
            assertEquals(point4.hashCode(), point5.hashCode());
        }

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void of_coordinatesAndValue_preservesComponents(int x, int y, Object value) {
            Points.D2.IntObjPoint<Object> point = Points.D2.IntObjPoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static java.util.stream.Stream<Arguments> factoryInputs() {
            return java.util.stream.Stream.of(Arguments.of(10, 20, "label"), Arguments.of(10, 20, "TestValue"), Arguments.of(10, 20, null),
                    Arguments.of(10, 20, Integer.MAX_VALUE), Arguments.of(-100, 200, "Test String"), Arguments.of(0, 0, ""), Arguments.of(10, 20, "marker"),
                    Arguments.of(100, 200, "test"));
        }
    }

    @Nested
    class D2LongBytePointTests {

        @Test
        void longBytePoint() {
            Points.D2.LongBytePoint point = Points.D2.LongBytePoint.of(1000L, 2000L, (byte) 100);

            assertEquals(1000L, point.x());
            assertEquals(2000L, point.y());
            assertEquals(100, point.value());

            // Test equals and hashCode
            Points.D2.LongBytePoint point2 = Points.D2.LongBytePoint.of(1000L, 2000L, (byte) 100);
            Points.D2.LongBytePoint point3 = Points.D2.LongBytePoint.of(1000L, 2000L, (byte) 101);

            assertTrue(point.equals(point2));
            assertFalse(point.equals(point3));
            assertEquals(point.hashCode(), point2.hashCode());
            assertDistinctKeys(point, point3);

            // Test toString
            assertEquals("LongBytePoint[x=1000, y=2000, value=100]", point.toString());
        }

        @Test
        void longBytePoint_equals() {
            D2.LongBytePoint point1 = D2.LongBytePoint.of(10L, 20L, (byte) 3);
            D2.LongBytePoint point2 = D2.LongBytePoint.of(10L, 20L, (byte) 3);
            D2.LongBytePoint point3 = D2.LongBytePoint.of(10L, 20L, (byte) 4);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void longBytePoint_equals_values_LongBytePoint_of3() {
            LongBytePoint point1 = LongBytePoint.of(100L, 200L, (byte) 3);
            LongBytePoint point2 = LongBytePoint.of(100L, 200L, (byte) 3);
            LongBytePoint point3 = LongBytePoint.of(100L, 200L, (byte) 4);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void longBytePoint_equals_values_Points_D2_LongBytePoint_of50() {
            Points.D2.LongBytePoint p1 = Points.D2.LongBytePoint.of(1000L, 2000L, (byte) 50);
            Points.D2.LongBytePoint p2 = Points.D2.LongBytePoint.of(1000L, 2000L, (byte) 50);
            assertEquals(p1, p2);
        }

        @Test
        void longBytePoint_hashCode() {
            D2.LongBytePoint point1 = D2.LongBytePoint.of(100L, 200L, (byte) 30);
            D2.LongBytePoint point2 = D2.LongBytePoint.of(100L, 200L, (byte) 30);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void longBytePoint_hashCode_values_LongBytePoint_of3() {
            LongBytePoint point1 = LongBytePoint.of(100L, 200L, (byte) 3);
            LongBytePoint point2 = LongBytePoint.of(100L, 200L, (byte) 3);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void longBytePoint_toString() {
            D2.LongBytePoint point = D2.LongBytePoint.of(1000L, 2000L, (byte) 99);
            String result = point.toString();

            assertNotNull(result);
        }

        @Test
        void longBytePoint_toString_values_LongBytePoint_of30() {
            LongBytePoint point = LongBytePoint.of(1000L, 2000L, (byte) 30);

            assertEquals("LongBytePoint[x=1000, y=2000, value=30]", point.toString());
        }

        @Test
        void longBytePoint_toString_values_Points_D2_LongBytePoint_of50() {
            Points.D2.LongBytePoint point = Points.D2.LongBytePoint.of(1000L, 2000L, (byte) 50);
            String str = point.toString();
            assertTrue(str.contains("1000"));
            assertTrue(str.contains("2000"));
        }

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void of_coordinatesAndValue_preservesComponents(long x, long y, byte value) {
            Points.D2.LongBytePoint point = Points.D2.LongBytePoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static java.util.stream.Stream<Arguments> factoryInputs() {
            return java.util.stream.Stream.of(Arguments.of(1000000L, 2000000L, (byte) 5), Arguments.of(1000L, 2000L, (byte) 50),
                    Arguments.of(Long.MAX_VALUE, Long.MIN_VALUE, (byte) 50), Arguments.of(0L, 0L, (byte) 0), Arguments.of(-1000L, -2000L, (byte) -50),
                    Arguments.of(Long.MAX_VALUE, Long.MIN_VALUE, (byte) 0), Arguments.of(1000L, 2000L, (byte) 30));
        }
    }

    @Nested
    class D2LongIntPointTests {

        @Test
        void longIntPoint() {
            Points.D2.LongIntPoint point = Points.D2.LongIntPoint.of(500L, 1000L, 250);

            assertEquals(500L, point.x());
            assertEquals(1000L, point.y());
            assertEquals(250, point.value());

            // Test equals and hashCode
            Points.D2.LongIntPoint point2 = Points.D2.LongIntPoint.of(500L, 1000L, 250);
            Points.D2.LongIntPoint point3 = Points.D2.LongIntPoint.of(500L, 1000L, 251);

            assertTrue(point.equals(point2));
            assertFalse(point.equals(point3));
            assertEquals(point.hashCode(), point2.hashCode());
            assertDistinctKeys(point, point3);

            // Test toString
            assertEquals("LongIntPoint[x=500, y=1000, value=250]", point.toString());
        }

        @Test
        void longIntPoint_equals() {
            D2.LongIntPoint point1 = D2.LongIntPoint.of(10L, 20L, 30);
            D2.LongIntPoint point2 = D2.LongIntPoint.of(10L, 20L, 30);
            D2.LongIntPoint point3 = D2.LongIntPoint.of(10L, 20L, 40);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void longIntPoint_equals_values_LongIntPoint_of() {
            LongIntPoint point1 = LongIntPoint.of(100L, 200L, 30);
            LongIntPoint point2 = LongIntPoint.of(100L, 200L, 30);
            LongIntPoint point3 = LongIntPoint.of(100L, 200L, 40);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void longIntPoint_equals_values_Points_D2_LongIntPoint_of() {
            Points.D2.LongIntPoint p1 = Points.D2.LongIntPoint.of(1000L, 2000L, 500);
            Points.D2.LongIntPoint p2 = Points.D2.LongIntPoint.of(1000L, 2000L, 500);
            assertEquals(p1, p2);
        }

        @Test
        void longIntPoint_hashCode() {
            D2.LongIntPoint point1 = D2.LongIntPoint.of(100L, 200L, 300);
            D2.LongIntPoint point2 = D2.LongIntPoint.of(100L, 200L, 300);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void longIntPoint_hashCode_values_LongIntPoint_of() {
            LongIntPoint point1 = LongIntPoint.of(100L, 200L, 30);
            LongIntPoint point2 = LongIntPoint.of(100L, 200L, 30);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void longIntPoint_toString() {
            D2.LongIntPoint point = D2.LongIntPoint.of(1000L, 2000L, 999);
            String result = point.toString();

            assertNotNull(result);
        }

        @Test
        void longIntPoint_toString_values_LongIntPoint_of() {
            LongIntPoint point = LongIntPoint.of(1000L, 2000L, 300);

            assertEquals("LongIntPoint[x=1000, y=2000, value=300]", point.toString());
        }

        @Test
        void longIntPoint_toString_values_Points_D2_LongIntPoint_of() {
            Points.D2.LongIntPoint point = Points.D2.LongIntPoint.of(1000L, 2000L, 500);
            String str = point.toString();
            assertTrue(str.contains("1000"));
            assertTrue(str.contains("2000"));
        }

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void of_coordinatesAndValue_preservesComponents(long x, long y, int value) {
            Points.D2.LongIntPoint point = Points.D2.LongIntPoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static java.util.stream.Stream<Arguments> factoryInputs() {
            return java.util.stream.Stream.of(Arguments.of(1000000L, 2000000L, 500), Arguments.of(1000L, 2000L, 100),
                    Arguments.of(Long.MAX_VALUE, Long.MIN_VALUE, Integer.MAX_VALUE), Arguments.of(-100000L, 200000L, -300), Arguments.of(0L, 0L, 0),
                    Arguments.of(1000L, 2000L, 500), Arguments.of(1000L, 2000L, 300));
        }
    }

    @Nested
    class D2LongLongPointTests {

        @Test
        void equals_longLongPoint_differentV() {
            D2.LongLongPoint point1 = D2.LongLongPoint.of(100L, 200L, 300L);
            D2.LongLongPoint point2 = D2.LongLongPoint.of(100L, 200L, 999L);

            assertFalse(point1.equals(point2));
        }

        @Test
        void equals_longLongPoint_differentX() {
            D2.LongLongPoint point1 = D2.LongLongPoint.of(100L, 200L, 300L);
            D2.LongLongPoint point2 = D2.LongLongPoint.of(999L, 200L, 300L);

            assertFalse(point1.equals(point2));
        }

        @Test
        void equals_longLongPoint_differentY() {
            D2.LongLongPoint point1 = D2.LongLongPoint.of(100L, 200L, 300L);
            D2.LongLongPoint point2 = D2.LongLongPoint.of(100L, 999L, 300L);

            assertFalse(point1.equals(point2));
        }

        @Test
        void longLongPoint_equals() {
            D2.LongLongPoint point1 = D2.LongLongPoint.of(10L, 20L, 30L);
            D2.LongLongPoint point2 = D2.LongLongPoint.of(10L, 20L, 30L);
            D2.LongLongPoint point3 = D2.LongLongPoint.of(10L, 20L, 40L);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void longLongPoint_equals_differentValue() {
            Points.D2.LongLongPoint p1 = Points.D2.LongLongPoint.of(1000L, 2000L, 3000L);
            Points.D2.LongLongPoint p2 = Points.D2.LongLongPoint.of(1000L, 2000L, 3001L);
            assertFalse(p1.equals(p2));
        }

        @Test
        void longLongPoint_equals_values_LongLongPoint_of() {
            LongLongPoint point1 = LongLongPoint.of(100L, 200L, 300L);
            LongLongPoint point2 = LongLongPoint.of(100L, 200L, 300L);
            LongLongPoint point3 = LongLongPoint.of(100L, 200L, 400L);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void longLongPoint_equals_values_Points_D2_LongLongPoint_of() {
            Points.D2.LongLongPoint p1 = Points.D2.LongLongPoint.of(1000L, 2000L, 3000L);
            Points.D2.LongLongPoint p2 = Points.D2.LongLongPoint.of(1000L, 2000L, 3000L);
            assertEquals(p1, p2);
        }

        @Test
        void longLongPoint_hashCode() {
            D2.LongLongPoint point1 = D2.LongLongPoint.of(100L, 200L, 300L);
            D2.LongLongPoint point2 = D2.LongLongPoint.of(100L, 200L, 300L);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void longLongPoint_hashCode_consistency() {
            D2.LongLongPoint point = D2.LongLongPoint.of(12345L, 67890L, 11111L);
            int hash1 = point.hashCode();
            int hash2 = point.hashCode();

            assertEquals(hash1, hash2);
        }

        @Test
        void longLongPoint_hashCode_values_LongLongPoint_of() {
            LongLongPoint point1 = LongLongPoint.of(100L, 200L, 300L);
            LongLongPoint point2 = LongLongPoint.of(100L, 200L, 300L);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void longLongPoint_hashCode_values_Points_D2_LongLongPoint_of() {
            Points.D2.LongLongPoint p1 = Points.D2.LongLongPoint.of(1000L, 2000L, 3000L);
            Points.D2.LongLongPoint p2 = Points.D2.LongLongPoint.of(1000L, 2000L, 3000L);
            assertEquals(p1.hashCode(), p2.hashCode());
        }

        @Test
        void longLongPoint_toString() {
            D2.LongLongPoint point = D2.LongLongPoint.of(1000L, 2000L, 3000L);
            String result = point.toString();

            assertNotNull(result);
            assertTrue(result.contains("1000"));
        }

        @Test
        void longLongPoint_toString_values_LongLongPoint_of() {
            LongLongPoint point = LongLongPoint.of(1000L, 2000L, 3000L);

            assertEquals("LongLongPoint[x=1000, y=2000, value=3000]", point.toString());
        }

        @Test
        void longLongPoint_toString_values_Points_D2_LongLongPoint_of() {
            Points.D2.LongLongPoint point = Points.D2.LongLongPoint.of(1000L, 2000L, 3000L);
            String str = point.toString();
            assertTrue(str.contains("1000"));
            assertTrue(str.contains("2000"));
            assertTrue(str.contains("3000"));
        }

        @Test
        void longLongPointEqualsAndHashCode() {
            Points.D2.LongLongPoint point1 = Points.D2.LongLongPoint.of(100L, 200L, 300L);
            Points.D2.LongLongPoint point2 = Points.D2.LongLongPoint.of(100L, 200L, 300L);
            Points.D2.LongLongPoint point3 = Points.D2.LongLongPoint.of(100L, 200L, 301L);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));

            assertEquals(point1.hashCode(), point2.hashCode());
            assertDistinctKeys(point1, point3);
        }

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void of_coordinatesAndValue_preservesComponents(long x, long y, long value) {
            Points.D2.LongLongPoint point = Points.D2.LongLongPoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        @Test
        void toString_longLongPoint_format() {
            D2.LongLongPoint point = D2.LongLongPoint.of(Long.MIN_VALUE, Long.MAX_VALUE, 0L);
            String result = point.toString();

            assertEquals("LongLongPoint[x=" + Long.MIN_VALUE + ", y=" + Long.MAX_VALUE + ", value=0]", result);
        }

        private static java.util.stream.Stream<Arguments> factoryInputs() {
            return java.util.stream.Stream.of(Arguments.of(1000L, 2000L, 3000L), Arguments.of(1000000L, 2000000L, 3000000000L),
                    Arguments.of(Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE), Arguments.of(Long.MIN_VALUE, Long.MIN_VALUE, Long.MIN_VALUE),
                    Arguments.of(9223372036854775806L, -9223372036854775807L, 1000000000000L));
        }
    }

    @Nested
    class D2LongDoublePointTests {

        @Test
        void longDoublePoint() {
            Points.D2.LongDoublePoint point = Points.D2.LongDoublePoint.of(100L, 200L, 300.75);

            assertEquals(100L, point.x());
            assertEquals(200L, point.y());
            assertEquals(300.75, point.value(), 0.001);

            // Test equals and hashCode
            Points.D2.LongDoublePoint point2 = Points.D2.LongDoublePoint.of(100L, 200L, 300.75);
            Points.D2.LongDoublePoint point3 = Points.D2.LongDoublePoint.of(100L, 200L, 300.76);

            assertTrue(point.equals(point2));
            assertFalse(point.equals(point3));
            assertEquals(point.hashCode(), point2.hashCode());

            // Test toString
            assertTrue(point.toString().contains("300.75"));
        }

        @Test
        void longDoublePoint_equals() {
            D2.LongDoublePoint point1 = D2.LongDoublePoint.of(10L, 20L, 3.14);
            D2.LongDoublePoint point2 = D2.LongDoublePoint.of(10L, 20L, 3.14);
            D2.LongDoublePoint point3 = D2.LongDoublePoint.of(10L, 20L, 2.71);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void longDoublePoint_equals_values_LongDoublePoint_of() {
            LongDoublePoint point1 = LongDoublePoint.of(100L, 200L, 3.14);
            LongDoublePoint point2 = LongDoublePoint.of(100L, 200L, 3.14);
            LongDoublePoint point3 = LongDoublePoint.of(100L, 200L, 2.71);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void longDoublePoint_equals_values_Points_D2_LongDoublePoint_of() {
            Points.D2.LongDoublePoint p1 = Points.D2.LongDoublePoint.of(1000L, 2000L, 99.99);
            Points.D2.LongDoublePoint p2 = Points.D2.LongDoublePoint.of(1000L, 2000L, 99.99);
            assertEquals(p1, p2);
        }

        @Test
        void longDoublePoint_hashCode() {
            D2.LongDoublePoint point1 = D2.LongDoublePoint.of(100L, 200L, 50.5);
            D2.LongDoublePoint point2 = D2.LongDoublePoint.of(100L, 200L, 50.5);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void longDoublePoint_hashCode_values_LongDoublePoint_of() {
            LongDoublePoint point1 = LongDoublePoint.of(100L, 200L, 3.14);
            LongDoublePoint point2 = LongDoublePoint.of(100L, 200L, 3.14);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void longDoublePoint_naN() {
            D2.LongDoublePoint point1 = D2.LongDoublePoint.of(1L, 2L, Double.NaN);
            D2.LongDoublePoint point2 = D2.LongDoublePoint.of(1L, 2L, Double.NaN);

            assertTrue(point1.equals(point2));
        }

        @Test
        void longDoublePoint_toString() {
            D2.LongDoublePoint point = D2.LongDoublePoint.of(1000L, 2000L, 99.99);
            String result = point.toString();

            assertNotNull(result);
        }

        @Test
        void longDoublePoint_toString_values_LongDoublePoint_of() {
            LongDoublePoint point = LongDoublePoint.of(1000L, 2000L, 3.14);

            String str = point.toString();
            assertTrue(str.contains("1000"));
            assertTrue(str.contains("2000"));
            assertTrue(str.contains("3.14"));
        }

        @Test
        void longDoublePoint_toString_values_Points_D2_LongDoublePoint_of() {
            Points.D2.LongDoublePoint point = Points.D2.LongDoublePoint.of(1000L, 2000L, 99.99);
            String str = point.toString();
            assertTrue(str.contains("1000"));
            assertTrue(str.contains("2000"));
        }

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void of_coordinatesAndValue_preservesComponents(long x, long y, double value) {
            Points.D2.LongDoublePoint point = Points.D2.LongDoublePoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static java.util.stream.Stream<Arguments> factoryInputs() {
            return java.util.stream.Stream.of(Arguments.of(1000000L, 2000000L, 3.14159), Arguments.of(1000L, 2000L, 100.5),
                    Arguments.of(Long.MAX_VALUE, Long.MIN_VALUE, Double.MAX_VALUE), Arguments.of(100L, 200L, Double.MIN_VALUE),
                    Arguments.of(100L, 200L, Double.NEGATIVE_INFINITY), Arguments.of(1000L, 2000L, 99.99), Arguments.of(1000L, 2000L, 3.14));
        }
    }

    @Nested
    class D2LongObjPointTests {

        @Test
        void longObjPoint() {
            Integer value = 42;
            Points.D2.LongObjPoint<Integer> point = Points.D2.LongObjPoint.of(10L, 20L, value);

            assertEquals(10L, point.x());
            assertEquals(20L, point.y());
            assertEquals(value, point.value());

            // Test equals and hashCode with null values
            Points.D2.LongObjPoint<Integer> point1 = Points.D2.LongObjPoint.of(1L, 2L, 100);
            Points.D2.LongObjPoint<Integer> point2 = Points.D2.LongObjPoint.of(1L, 2L, 100);
            Points.D2.LongObjPoint<Integer> point3 = Points.D2.LongObjPoint.of(1L, 2L, 101);
            Points.D2.LongObjPoint<Integer> point4 = Points.D2.LongObjPoint.of(1L, 2L, null);
            Points.D2.LongObjPoint<Integer> point5 = Points.D2.LongObjPoint.of(1L, 2L, null);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
            assertFalse(point1.equals(point4));
            assertTrue(point4.equals(point5));

            assertEquals(point1.hashCode(), point2.hashCode());
            assertEquals(point4.hashCode(), point5.hashCode());

            // Test toString
            assertTrue(point.toString().contains("42"));
        }

        @Test
        void longObjPoint_equals() {
            D2.LongObjPoint<String> point1 = D2.LongObjPoint.of(10L, 20L, "Value");
            D2.LongObjPoint<String> point2 = D2.LongObjPoint.of(10L, 20L, "Value");
            D2.LongObjPoint<String> point3 = D2.LongObjPoint.of(10L, 20L, "Other");

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void longObjPoint_equals_nullValues() {
            D2.LongObjPoint<String> point1 = D2.LongObjPoint.of(1L, 2L, null);
            D2.LongObjPoint<String> point2 = D2.LongObjPoint.of(1L, 2L, null);

            assertTrue(point1.equals(point2));
        }

        @Test
        void longObjPoint_equals_values_LongObjPoint_of() {
            LongObjPoint<String> point1 = LongObjPoint.of(100L, 200L, "test");
            LongObjPoint<String> point2 = LongObjPoint.of(100L, 200L, "test");
            LongObjPoint<String> point3 = LongObjPoint.of(100L, 200L, "other");

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void longObjPoint_equals_values_Points_D2_LongObjPoint_of() {
            Points.D2.LongObjPoint<String> p1 = Points.D2.LongObjPoint.of(1000L, 2000L, "test");
            Points.D2.LongObjPoint<String> p2 = Points.D2.LongObjPoint.of(1000L, 2000L, "test");
            assertEquals(p1, p2);
        }

        @Test
        void longObjPoint_hashCode() {
            D2.LongObjPoint<String> point1 = D2.LongObjPoint.of(100L, 200L, "ABC");
            D2.LongObjPoint<String> point2 = D2.LongObjPoint.of(100L, 200L, "ABC");

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void longObjPoint_hashCode_values_LongObjPoint_of() {
            LongObjPoint<String> point1 = LongObjPoint.of(100L, 200L, "test");
            LongObjPoint<String> point2 = LongObjPoint.of(100L, 200L, "test");

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void longObjPoint_toString() {
            D2.LongObjPoint<Integer> point = D2.LongObjPoint.of(1000L, 2000L, 999);
            String result = point.toString();

            assertNotNull(result);
        }

        @Test
        void longObjPoint_toString_values_LongObjPoint_of() {
            LongObjPoint<String> point = LongObjPoint.of(1000L, 2000L, "test");

            String str = point.toString();
            assertTrue(str.contains("1000"));
            assertTrue(str.contains("2000"));
            assertTrue(str.contains("test"));
        }

        @Test
        void longObjPoint_toString_values_Points_D2_LongObjPoint_of() {
            Points.D2.LongObjPoint<String> point = Points.D2.LongObjPoint.of(1000L, 2000L, "test");
            String str = point.toString();
            assertTrue(str.contains("1000"));
            assertTrue(str.contains("2000"));
        }

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void of_coordinatesAndValue_preservesComponents(long x, long y, Object value) {
            Points.D2.LongObjPoint<Object> point = Points.D2.LongObjPoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static java.util.stream.Stream<Arguments> factoryInputs() {
            return java.util.stream.Stream.of(Arguments.of(1000000L, 2000000L, "marker"), Arguments.of(1000L, 2000L, "TestValue"),
                    Arguments.of(1000L, 2000L, null), Arguments.of(100L, 200L, Long.MAX_VALUE), Arguments.of(1000L, 2000L, "marker"),
                    Arguments.of(1000L, 2000L, "test"));
        }
    }

    @Nested
    class D2DoubleBytePointTests {

        @Test
        void doubleBytePoint() {
            Points.D2.DoubleBytePoint point = Points.D2.DoubleBytePoint.of(10.5, 20.7, (byte) 30);

            assertEquals(10.5, point.x(), 0.001);
            assertEquals(20.7, point.y(), 0.001);
            assertEquals(30, point.value());

            // Test equals and hashCode
            Points.D2.DoubleBytePoint point2 = Points.D2.DoubleBytePoint.of(10.5, 20.7, (byte) 30);
            Points.D2.DoubleBytePoint point3 = Points.D2.DoubleBytePoint.of(10.5, 20.7, (byte) 31);

            assertTrue(point.equals(point2));
            assertFalse(point.equals(point3));
            assertEquals(point.hashCode(), point2.hashCode());

            // Test toString
            assertTrue(point.toString().contains("10.5"));
            assertTrue(point.toString().contains("20.7"));
            assertTrue(point.toString().contains("30"));
        }

        @Test
        void doubleBytePoint_equals() {
            D2.DoubleBytePoint point1 = D2.DoubleBytePoint.of(1.5, 2.5, (byte) 3);
            D2.DoubleBytePoint point2 = D2.DoubleBytePoint.of(1.5, 2.5, (byte) 3);
            D2.DoubleBytePoint point3 = D2.DoubleBytePoint.of(1.5, 2.5, (byte) 4);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void doubleBytePoint_equals_values_DoubleBytePoint_of3() {
            DoubleBytePoint point1 = DoubleBytePoint.of(10.5, 20.5, (byte) 3);
            DoubleBytePoint point2 = DoubleBytePoint.of(10.5, 20.5, (byte) 3);
            DoubleBytePoint point3 = DoubleBytePoint.of(10.5, 20.5, (byte) 4);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void doubleBytePoint_equals_values_Points_D2_DoubleBytePoint_of50() {
            Points.D2.DoubleBytePoint p1 = Points.D2.DoubleBytePoint.of(10.5, 20.7, (byte) 50);
            Points.D2.DoubleBytePoint p2 = Points.D2.DoubleBytePoint.of(10.5, 20.7, (byte) 50);
            assertEquals(p1, p2);
        }

        @Test
        void doubleBytePoint_hashCode() {
            D2.DoubleBytePoint point1 = D2.DoubleBytePoint.of(10.5, 20.5, (byte) 30);
            D2.DoubleBytePoint point2 = D2.DoubleBytePoint.of(10.5, 20.5, (byte) 30);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void doubleBytePoint_hashCode_values_DoubleBytePoint_of3() {
            DoubleBytePoint point1 = DoubleBytePoint.of(10.5, 20.5, (byte) 3);
            DoubleBytePoint point2 = DoubleBytePoint.of(10.5, 20.5, (byte) 3);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void doubleBytePoint_naNCoordinates() {
            D2.DoubleBytePoint point1 = D2.DoubleBytePoint.of(Double.NaN, 2.5, (byte) 3);
            D2.DoubleBytePoint point2 = D2.DoubleBytePoint.of(Double.NaN, 2.5, (byte) 3);

            assertTrue(point1.equals(point2));
        }

        @Test
        void doubleBytePoint_toString() {
            D2.DoubleBytePoint point = D2.DoubleBytePoint.of(10.5, 20.5, (byte) 99);
            assertEquals("DoubleBytePoint[x=10.5, y=20.5, value=99]", point.toString());
            assertEquals("DoubleBytePoint[x=-0.0, y=NaN, value=-128]", D2.DoubleBytePoint.of(-0.0, Double.NaN, Byte.MIN_VALUE).toString());
        }

        @Test
        void doubleBytePoint_toString_values_DoubleBytePoint_of30() {
            DoubleBytePoint point = DoubleBytePoint.of(10.5, 20.5, (byte) 30);

            String str = point.toString();
            assertTrue(str.contains("10.5"));
            assertTrue(str.contains("20.5"));
            assertTrue(str.contains("30"));
        }

        @Test
        void doubleBytePoint_toString_values_Points_D2_DoubleBytePoint_of50() {
            Points.D2.DoubleBytePoint point = Points.D2.DoubleBytePoint.of(10.5, 20.7, (byte) 50);
            String str = point.toString();
            assertNotNull(str);
        }

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void of_coordinatesAndValue_preservesComponents(double x, double y, byte value) {
            Points.D2.DoubleBytePoint point = Points.D2.DoubleBytePoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static java.util.stream.Stream<Arguments> factoryInputs() {
            return java.util.stream.Stream.of(Arguments.of(10.5, 20.7, (byte) 3), Arguments.of(10.5, 20.5, (byte) 50),
                    Arguments.of(Double.MAX_VALUE, Double.MIN_VALUE, (byte) 50), Arguments.of(-10.5, -20.5, (byte) -30), Arguments.of(0.0, 0.0, (byte) 0),
                    Arguments.of(Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, (byte) 0), Arguments.of(10.5, 20.7, (byte) 50),
                    Arguments.of(-10.5, -20.7, (byte) 50), Arguments.of(10.5, 20.5, (byte) 30));
        }
    }

    @Nested
    class D2DoubleIntPointTests {

        @Test
        void doubleIntPoint() {
            Points.D2.DoubleIntPoint point = Points.D2.DoubleIntPoint.of(1.1, 2.2, 300);

            assertEquals(1.1, point.x(), 0.001);
            assertEquals(2.2, point.y(), 0.001);
            assertEquals(300, point.value());

            // Test equals and hashCode
            Points.D2.DoubleIntPoint point2 = Points.D2.DoubleIntPoint.of(1.1, 2.2, 300);
            Points.D2.DoubleIntPoint point3 = Points.D2.DoubleIntPoint.of(1.1, 2.2, 301);

            assertTrue(point.equals(point2));
            assertFalse(point.equals(point3));
            assertEquals(point.hashCode(), point2.hashCode());

            // Test toString
            assertTrue(point.toString().contains("1.1"));
            assertTrue(point.toString().contains("2.2"));
            assertTrue(point.toString().contains("300"));
        }

        @Test
        void doubleIntPoint_equals() {
            D2.DoubleIntPoint point1 = D2.DoubleIntPoint.of(1.5, 2.5, 30);
            D2.DoubleIntPoint point2 = D2.DoubleIntPoint.of(1.5, 2.5, 30);
            D2.DoubleIntPoint point3 = D2.DoubleIntPoint.of(1.5, 2.5, 40);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void doubleIntPoint_equals_values_DoubleIntPoint_of() {
            DoubleIntPoint point1 = DoubleIntPoint.of(10.5, 20.5, 30);
            DoubleIntPoint point2 = DoubleIntPoint.of(10.5, 20.5, 30);
            DoubleIntPoint point3 = DoubleIntPoint.of(10.5, 20.5, 40);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void doubleIntPoint_equals_values_Points_D2_DoubleIntPoint_of() {
            Points.D2.DoubleIntPoint p1 = Points.D2.DoubleIntPoint.of(10.5, 20.7, 100);
            Points.D2.DoubleIntPoint p2 = Points.D2.DoubleIntPoint.of(10.5, 20.7, 100);
            assertEquals(p1, p2);
        }

        @Test
        void doubleIntPoint_hashCode() {
            D2.DoubleIntPoint point1 = D2.DoubleIntPoint.of(10.5, 20.5, 300);
            D2.DoubleIntPoint point2 = D2.DoubleIntPoint.of(10.5, 20.5, 300);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void doubleIntPoint_hashCode_values_DoubleIntPoint_of() {
            DoubleIntPoint point1 = DoubleIntPoint.of(10.5, 20.5, 30);
            DoubleIntPoint point2 = DoubleIntPoint.of(10.5, 20.5, 30);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void doubleIntPoint_naN() {
            D2.DoubleIntPoint point1 = D2.DoubleIntPoint.of(1.5, Double.NaN, 100);
            D2.DoubleIntPoint point2 = D2.DoubleIntPoint.of(1.5, Double.NaN, 100);

            assertTrue(point1.equals(point2));
        }

        @Test
        void doubleIntPoint_toString() {
            D2.DoubleIntPoint point = D2.DoubleIntPoint.of(10.5, 20.5, 999);
            assertEquals("DoubleIntPoint[x=10.5, y=20.5, value=999]", point.toString());
            assertEquals("DoubleIntPoint[x=1.25, y=-2.5, value=-2147483648]", D2.DoubleIntPoint.of(1.25, -2.5, Integer.MIN_VALUE).toString());
        }

        @Test
        void doubleIntPoint_toString_values_DoubleIntPoint_of() {
            DoubleIntPoint point = DoubleIntPoint.of(10.5, 20.5, 300);

            String str = point.toString();
            assertTrue(str.contains("10.5"));
            assertTrue(str.contains("20.5"));
            assertTrue(str.contains("300"));
        }

        @Test
        void doubleIntPoint_toString_values_Points_D2_DoubleIntPoint_of() {
            Points.D2.DoubleIntPoint point = Points.D2.DoubleIntPoint.of(10.5, 20.7, 100);
            String str = point.toString();
            assertNotNull(str);
        }

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void of_coordinatesAndValue_preservesComponents(double x, double y, int value) {
            Points.D2.DoubleIntPoint point = Points.D2.DoubleIntPoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static java.util.stream.Stream<Arguments> factoryInputs() {
            return java.util.stream.Stream.of(Arguments.of(10.5, 20.7, 100), Arguments.of(10.5, 20.5, 100), Arguments.of(1.0E-5, 2.0E-5, 100),
                    Arguments.of(999999.999, 888888.888, 777), Arguments.of(-1.5, 2.5, -300), Arguments.of(10.5, 20.5, 300));
        }
    }

    @Nested
    class D2DoubleLongPointTests {

        @Test
        void doubleLongPoint() {
            Points.D2.DoubleLongPoint point = Points.D2.DoubleLongPoint.of(5.5, 10.75, 1000000L);

            assertEquals(5.5, point.x(), 0.001);
            assertEquals(10.75, point.y(), 0.001);
            assertEquals(1000000L, point.value());

            // Test equals and hashCode
            Points.D2.DoubleLongPoint point2 = Points.D2.DoubleLongPoint.of(5.5, 10.75, 1000000L);
            Points.D2.DoubleLongPoint point3 = Points.D2.DoubleLongPoint.of(5.5, 10.75, 1000001L);

            assertTrue(point.equals(point2));
            assertFalse(point.equals(point3));
            assertEquals(point.hashCode(), point2.hashCode());

            // Test toString
            assertTrue(point.toString().contains("5.5"));
            assertTrue(point.toString().contains("10.75"));
            assertTrue(point.toString().contains("1000000"));
        }

        @Test
        void doubleLongPoint_equals() {
            D2.DoubleLongPoint point1 = D2.DoubleLongPoint.of(1.5, 2.5, 300L);
            D2.DoubleLongPoint point2 = D2.DoubleLongPoint.of(1.5, 2.5, 300L);
            D2.DoubleLongPoint point3 = D2.DoubleLongPoint.of(1.5, 2.5, 400L);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void doubleLongPoint_equals_values_DoubleLongPoint_of() {
            DoubleLongPoint point1 = DoubleLongPoint.of(10.5, 20.5, 300L);
            DoubleLongPoint point2 = DoubleLongPoint.of(10.5, 20.5, 300L);
            DoubleLongPoint point3 = DoubleLongPoint.of(10.5, 20.5, 400L);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void doubleLongPoint_equals_values_Points_D2_DoubleLongPoint_of() {
            Points.D2.DoubleLongPoint p1 = Points.D2.DoubleLongPoint.of(10.5, 20.7, 1000000L);
            Points.D2.DoubleLongPoint p2 = Points.D2.DoubleLongPoint.of(10.5, 20.7, 1000000L);
            assertEquals(p1, p2);
        }

        @Test
        void doubleLongPoint_hashCode() {
            D2.DoubleLongPoint point1 = D2.DoubleLongPoint.of(10.5, 20.5, 3000L);
            D2.DoubleLongPoint point2 = D2.DoubleLongPoint.of(10.5, 20.5, 3000L);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void doubleLongPoint_hashCode_values_DoubleLongPoint_of() {
            DoubleLongPoint point1 = DoubleLongPoint.of(10.5, 20.5, 300L);
            DoubleLongPoint point2 = DoubleLongPoint.of(10.5, 20.5, 300L);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void doubleLongPoint_toString() {
            D2.DoubleLongPoint point = D2.DoubleLongPoint.of(10.5, 20.5, 999999L);
            assertEquals("DoubleLongPoint[x=10.5, y=20.5, value=999999]", point.toString());
            assertEquals("DoubleLongPoint[x=0.0, y=1.0, value=9223372036854775807]", D2.DoubleLongPoint.of(0, 1, Long.MAX_VALUE).toString());
        }

        @Test
        void doubleLongPoint_toString_values_DoubleLongPoint_of() {
            DoubleLongPoint point = DoubleLongPoint.of(10.5, 20.5, 3000L);

            String str = point.toString();
            assertTrue(str.contains("10.5"));
            assertTrue(str.contains("20.5"));
            assertTrue(str.contains("3000"));
        }

        @Test
        void doubleLongPoint_toString_values_Points_D2_DoubleLongPoint_of() {
            Points.D2.DoubleLongPoint point = Points.D2.DoubleLongPoint.of(10.5, 20.7, 1000000L);
            String str = point.toString();
            assertNotNull(str);
        }

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void of_coordinatesAndValue_preservesComponents(double x, double y, long value) {
            Points.D2.DoubleLongPoint point = Points.D2.DoubleLongPoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static java.util.stream.Stream<Arguments> factoryInputs() {
            return java.util.stream.Stream.of(Arguments.of(10.5, 20.7, 1000000000L), Arguments.of(10.5, 20.5, 1000L),
                    Arguments.of(Double.MAX_VALUE, Double.MIN_VALUE, Long.MAX_VALUE), Arguments.of(-100.5, -200.5, -3000L), Arguments.of(0.0, 0.0, 0L),
                    Arguments.of(Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, 1000L), Arguments.of(10.5, 20.7, 1000000L),
                    Arguments.of(10.5, 20.5, 3000L));
        }
    }

    @Nested
    class D2DoubleDoublePointTests {

        @Test
        void crossType_doubleDoublePoint_vs_intIntPoint() {
            D2.DoubleDoublePoint doublePoint = D2.DoubleDoublePoint.of(10.0, 20.0, 30.0);
            D2.IntIntPoint intPoint = D2.IntIntPoint.of(10, 20, 30);

            assertFalse(doublePoint.equals(intPoint));
            assertFalse(intPoint.equals(doublePoint));
        }

        @Test
        void doubleDoublePoint_allNaN() {
            D2.DoubleDoublePoint point1 = D2.DoubleDoublePoint.of(Double.NaN, Double.NaN, Double.NaN);
            D2.DoubleDoublePoint point2 = D2.DoubleDoublePoint.of(Double.NaN, Double.NaN, Double.NaN);

            assertTrue(point1.equals(point2));
        }

        @Test
        void doubleDoublePoint_equals() {
            D2.DoubleDoublePoint point1 = D2.DoubleDoublePoint.of(1.5, 2.5, 3.14);
            D2.DoubleDoublePoint point2 = D2.DoubleDoublePoint.of(1.5, 2.5, 3.14);
            D2.DoubleDoublePoint point3 = D2.DoubleDoublePoint.of(1.5, 2.5, 2.71);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void doubleDoublePoint_equals_differentValue() {
            Points.D2.DoubleDoublePoint p1 = Points.D2.DoubleDoublePoint.of(10.5, 20.7, 99.99);
            Points.D2.DoubleDoublePoint p2 = Points.D2.DoubleDoublePoint.of(10.5, 20.7, 99.98);
            assertFalse(p1.equals(p2));
        }

        @Test
        void doubleDoublePoint_equals_values_DoubleDoublePoint_of() {
            DoubleDoublePoint point1 = DoubleDoublePoint.of(10.5, 20.5, 30.5);
            DoubleDoublePoint point2 = DoubleDoublePoint.of(10.5, 20.5, 30.5);
            DoubleDoublePoint point3 = DoubleDoublePoint.of(10.5, 20.5, 40.5);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void doubleDoublePoint_equals_values_Points_D2_DoubleDoublePoint_of() {
            Points.D2.DoubleDoublePoint p1 = Points.D2.DoubleDoublePoint.of(10.5, 20.7, 99.99);
            Points.D2.DoubleDoublePoint p2 = Points.D2.DoubleDoublePoint.of(10.5, 20.7, 99.99);
            assertEquals(p1, p2);
        }

        @Test
        void doubleDoublePoint_hashCode() {
            D2.DoubleDoublePoint point1 = D2.DoubleDoublePoint.of(10.5, 20.5, 50.5);
            D2.DoubleDoublePoint point2 = D2.DoubleDoublePoint.of(10.5, 20.5, 50.5);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void doubleDoublePoint_hashCode_values_DoubleDoublePoint_of() {
            DoubleDoublePoint point1 = DoubleDoublePoint.of(10.5, 20.5, 30.5);
            DoubleDoublePoint point2 = DoubleDoublePoint.of(10.5, 20.5, 30.5);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void doubleDoublePoint_hashCode_values_Points_D2_DoubleDoublePoint_of() {
            Points.D2.DoubleDoublePoint p1 = Points.D2.DoubleDoublePoint.of(10.5, 20.7, 99.99);
            Points.D2.DoubleDoublePoint p2 = Points.D2.DoubleDoublePoint.of(10.5, 20.7, 99.99);
            assertEquals(p1.hashCode(), p2.hashCode());
        }

        @Test
        void doubleDoublePoint_mixedSpecialValues() {
            D2.DoubleDoublePoint point = D2.DoubleDoublePoint.of(Double.NaN, Double.POSITIVE_INFINITY, -0.0);

            assertTrue(Double.isNaN(point.x()));
            assertEquals(Double.POSITIVE_INFINITY, point.y(), 0.0);
            assertEquals(-0.0, point.value(), 0.0);
        }

        @Test
        void doubleDoublePoint_negativeZero() {
            D2.DoubleDoublePoint point1 = D2.DoubleDoublePoint.of(-0.0, 0.0, -0.0);
            D2.DoubleDoublePoint point2 = D2.DoubleDoublePoint.of(0.0, -0.0, 0.0);

            assertFalse(point1.equals(point2));
        }

        @Test
        void doubleDoublePoint_toString() {
            D2.DoubleDoublePoint point = D2.DoubleDoublePoint.of(10.5, 20.5, 99.99);
            assertEquals("DoubleDoublePoint[x=10.5, y=20.5, value=99.99]", point.toString());
            assertEquals("DoubleDoublePoint[x=-Infinity, y=Infinity, value=-0.0]",
                    D2.DoubleDoublePoint.of(Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY, -0.0).toString());
        }

        @Test
        void doubleDoublePoint_toString_values_DoubleDoublePoint_of() {
            DoubleDoublePoint point = DoubleDoublePoint.of(10.5, 20.5, 30.5);

            String str = point.toString();
            assertTrue(str.contains("10.5"));
            assertTrue(str.contains("20.5"));
            assertTrue(str.contains("30.5"));
        }

        @Test
        void doubleDoublePoint_toString_values_Points_D2_DoubleDoublePoint_of() {
            Points.D2.DoubleDoublePoint point = Points.D2.DoubleDoublePoint.of(10.5, 20.7, 99.99);
            String str = point.toString();
            assertTrue(str.contains("10.5"));
            assertTrue(str.contains("20.7"));
            assertTrue(str.contains("99.99"));
        }

        @Test
        void doubleDoublePointEqualsAndHashCode() {
            Points.D2.DoubleDoublePoint point1 = Points.D2.DoubleDoublePoint.of(1.1, 2.2, 3.3);
            Points.D2.DoubleDoublePoint point2 = Points.D2.DoubleDoublePoint.of(1.1, 2.2, 3.3);
            Points.D2.DoubleDoublePoint point3 = Points.D2.DoubleDoublePoint.of(1.1, 2.2, 3.4);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));

            assertEquals(point1.hashCode(), point2.hashCode());
            assertDistinctKeys(point1, point3);
        }

        @Test
        void equals_doubleDoublePoint_differentV() {
            D2.DoubleDoublePoint point1 = D2.DoubleDoublePoint.of(1.5, 2.5, 3.5);
            D2.DoubleDoublePoint point2 = D2.DoubleDoublePoint.of(1.5, 2.5, 9.9);

            assertFalse(point1.equals(point2));
        }

        @Test
        void equals_doubleDoublePoint_differentX() {
            D2.DoubleDoublePoint point1 = D2.DoubleDoublePoint.of(1.5, 2.5, 3.5);
            D2.DoubleDoublePoint point2 = D2.DoubleDoublePoint.of(9.9, 2.5, 3.5);

            assertFalse(point1.equals(point2));
        }

        @Test
        void equals_doubleDoublePoint_differentY() {
            D2.DoubleDoublePoint point1 = D2.DoubleDoublePoint.of(1.5, 2.5, 3.5);
            D2.DoubleDoublePoint point2 = D2.DoubleDoublePoint.of(1.5, 9.9, 3.5);

            assertFalse(point1.equals(point2));
        }

        @Test
        void hashCode_doubleDoublePoint_naN() {
            D2.DoubleDoublePoint point1 = D2.DoubleDoublePoint.of(Double.NaN, 2.0, 3.0);
            D2.DoubleDoublePoint point2 = D2.DoubleDoublePoint.of(Double.NaN, 2.0, 3.0);

            // Hash codes should be equal for NaN values
            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void of_coordinatesAndValue_preservesComponents(double x, double y, double value) {
            Points.D2.DoubleDoublePoint point = Points.D2.DoubleDoublePoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        @Test
        void toString_doubleDoublePoint_format() {
            D2.DoubleDoublePoint point = D2.DoubleDoublePoint.of(1.5, 2.5, 3.5);
            String result = point.toString();

            assertTrue(result.contains("1.5"));
            assertTrue(result.contains("2.5"));
            assertTrue(result.contains("3.5"));
        }

        private static java.util.stream.Stream<Arguments> factoryInputs() {
            return java.util.stream.Stream.of(Arguments.of(10.5, 20.7, 30.9), Arguments.of(10.5, 20.7, 3.14159), Arguments.of(10.5, 20.5, 100.5),
                    Arguments.of(Double.MAX_VALUE, Double.MIN_VALUE, 0.0), Arguments.of(Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE),
                    Arguments.of(Double.MIN_VALUE, Double.MIN_VALUE, Double.MIN_VALUE),
                    Arguments.of(Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY), Arguments.of(1.0E-308, 1.0E-307, 1.0E-306),
                    Arguments.of(10.5, 20.7, 99.99), Arguments.of(10.5, 20.5, 30.5));
        }
    }

    @Nested
    class D2DoubleObjPointTests {

        @Test
        void doubleObjPoint() {
            Integer value = 42;
            Points.D2.DoubleObjPoint<Integer> point = Points.D2.DoubleObjPoint.of(1.5, 2.5, value);

            assertEquals(1.5, point.x(), 0.001);
            assertEquals(2.5, point.y(), 0.001);
            assertEquals(value, point.value());
        }

        @Test
        void doubleObjPoint_equals() {
            D2.DoubleObjPoint<String> point1 = D2.DoubleObjPoint.of(1.5, 2.5, "Value");
            D2.DoubleObjPoint<String> point2 = D2.DoubleObjPoint.of(1.5, 2.5, "Value");
            D2.DoubleObjPoint<String> point3 = D2.DoubleObjPoint.of(1.5, 2.5, "Other");

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void doubleObjPoint_equals_differentNullValues() {
            D2.DoubleObjPoint<String> point1 = D2.DoubleObjPoint.of(1.5, 2.5, "test");
            D2.DoubleObjPoint<String> point2 = D2.DoubleObjPoint.of(1.5, 2.5, null);

            assertFalse(point1.equals(point2));
        }

        @Test
        void doubleObjPoint_equals_differentValue() {
            Points.D2.DoubleObjPoint<String> p1 = Points.D2.DoubleObjPoint.of(10.5, 20.7, "test1");
            Points.D2.DoubleObjPoint<String> p2 = Points.D2.DoubleObjPoint.of(10.5, 20.7, "test2");
            assertFalse(p1.equals(p2));
        }

        @Test
        void doubleObjPoint_equals_values_DoubleObjPoint_of() {
            DoubleObjPoint<String> point1 = DoubleObjPoint.of(10.5, 20.5, "test");
            DoubleObjPoint<String> point2 = DoubleObjPoint.of(10.5, 20.5, "test");
            DoubleObjPoint<String> point3 = DoubleObjPoint.of(10.5, 20.5, "other");

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void doubleObjPoint_equals_values_Points_D2_DoubleObjPoint_of() {
            Points.D2.DoubleObjPoint<String> p1 = Points.D2.DoubleObjPoint.of(10.5, 20.7, "test");
            Points.D2.DoubleObjPoint<String> p2 = Points.D2.DoubleObjPoint.of(10.5, 20.7, "test");
            assertEquals(p1, p2);
        }

        @Test
        void doubleObjPoint_hashCode() {
            D2.DoubleObjPoint<String> point1 = D2.DoubleObjPoint.of(10.5, 20.5, "ABC");
            D2.DoubleObjPoint<String> point2 = D2.DoubleObjPoint.of(10.5, 20.5, "ABC");

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void doubleObjPoint_hashCode_values_DoubleObjPoint_of() {
            DoubleObjPoint<String> point1 = DoubleObjPoint.of(10.5, 20.5, "test");
            DoubleObjPoint<String> point2 = DoubleObjPoint.of(10.5, 20.5, "test");

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void doubleObjPoint_naNCoordinates() {
            D2.DoubleObjPoint<String> point = D2.DoubleObjPoint.of(Double.NaN, Double.NaN, "test");

            assertTrue(Double.isNaN(point.x()));
            assertTrue(Double.isNaN(point.y()));
            assertEquals("test", point.value());
        }

        @Test
        void doubleObjPoint_toString() {
            D2.DoubleObjPoint<Integer> point = D2.DoubleObjPoint.of(10.5, 20.5, 999);
            String result = point.toString();

            assertNotNull(result);
        }

        @Test
        void doubleObjPoint_toString_values_DoubleObjPoint_of() {
            DoubleObjPoint<String> point = DoubleObjPoint.of(10.5, 20.5, "test");

            String str = point.toString();
            assertTrue(str.contains("10.5"));
            assertTrue(str.contains("20.5"));
            assertTrue(str.contains("test"));
        }

        @Test
        void doubleObjPoint_toString_values_Points_D2_DoubleObjPoint_of() {
            Points.D2.DoubleObjPoint<String> point = Points.D2.DoubleObjPoint.of(10.5, 20.7, "test");
            String str = point.toString();
            assertTrue(str.contains("10.5"));
            assertTrue(str.contains("20.7"));
            assertTrue(str.contains("test"));
        }

        @Test
        void doubleObjPointComprehensive() {
            // Test with different object types
            String stringValue = "test";
            Points.D2.DoubleObjPoint<String> stringPoint = Points.D2.DoubleObjPoint.of(1.0, 2.0, stringValue);

            assertEquals(1.0, stringPoint.x(), 0.001);
            assertEquals(2.0, stringPoint.y(), 0.001);
            assertEquals(stringValue, stringPoint.value());

            // Test equals and hashCode with null values
            Points.D2.DoubleObjPoint<String> point1 = Points.D2.DoubleObjPoint.of(1.5, 2.5, "hello");
            Points.D2.DoubleObjPoint<String> point2 = Points.D2.DoubleObjPoint.of(1.5, 2.5, "hello");
            Points.D2.DoubleObjPoint<String> point3 = Points.D2.DoubleObjPoint.of(1.5, 2.5, "world");
            Points.D2.DoubleObjPoint<String> point4 = Points.D2.DoubleObjPoint.of(1.5, 2.5, null);
            Points.D2.DoubleObjPoint<String> point5 = Points.D2.DoubleObjPoint.of(1.5, 2.5, null);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
            assertFalse(point1.equals(point4));
            assertTrue(point4.equals(point5));

            assertEquals(point1.hashCode(), point2.hashCode());
            assertEquals(point4.hashCode(), point5.hashCode());

            // Test toString
            assertTrue(stringPoint.toString().contains("test"));
        }

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void of_coordinatesAndValue_preservesComponents(double x, double y, Object value) {
            Points.D2.DoubleObjPoint<Object> point = Points.D2.DoubleObjPoint.of(x, y, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(value, point.value());
        }

        private static java.util.stream.Stream<Arguments> factoryInputs() {
            return java.util.stream.Stream.of(Arguments.of(10.5, 20.7, "location"), Arguments.of(10.5, 20.5, "TestValue"), Arguments.of(10.5, 20.5, null),
                    Arguments.of(1.5, 2.5, Double.MAX_VALUE), Arguments.of(Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, 42),
                    Arguments.of(10.5, 20.7, "marker"), Arguments.of(10.5, 20.7, null), Arguments.of(10.5, 20.5, "test"));
        }
    }

    @Nested
    class D2ContractTests {

        @Test
        void allPointTypes_factoryMethod() {
            // Verify factory methods work for all point types
            assertNotNull(D2.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 3));
            assertNotNull(D2.ByteIntPoint.of((byte) 1, (byte) 2, 3));
            assertNotNull(D2.ByteLongPoint.of((byte) 1, (byte) 2, 3L));
            assertNotNull(D2.ByteDoublePoint.of((byte) 1, (byte) 2, 3.0));
            assertNotNull(D2.ByteObjPoint.of((byte) 1, (byte) 2, "test"));

            assertNotNull(D2.IntBytePoint.of(1, 2, (byte) 3));
            assertNotNull(D2.IntIntPoint.of(1, 2, 3));
            assertNotNull(D2.IntLongPoint.of(1, 2, 3L));
            assertNotNull(D2.IntDoublePoint.of(1, 2, 3.0));
            assertNotNull(D2.IntObjPoint.of(1, 2, "test"));

            assertNotNull(D2.LongBytePoint.of(1L, 2L, (byte) 3));
            assertNotNull(D2.LongIntPoint.of(1L, 2L, 3));
            assertNotNull(D2.LongLongPoint.of(1L, 2L, 3L));
            assertNotNull(D2.LongDoublePoint.of(1L, 2L, 3.0));
            assertNotNull(D2.LongObjPoint.of(1L, 2L, "test"));

            assertNotNull(D2.DoubleBytePoint.of(1.0, 2.0, (byte) 3));
            assertNotNull(D2.DoubleIntPoint.of(1.0, 2.0, 3));
            assertNotNull(D2.DoubleLongPoint.of(1.0, 2.0, 3L));
            assertNotNull(D2.DoubleDoublePoint.of(1.0, 2.0, 3.0));
            assertNotNull(D2.DoubleObjPoint.of(1.0, 2.0, "test"));
        }

        @Test
        void allPointTypes_immutabilityPattern() {
            // Points should be immutable - fields are final
            // This is verified by the compiler, but we can check behavior
            D2.IntIntPoint point1 = D2.IntIntPoint.of(1, 2, 3);
            D2.IntIntPoint point2 = D2.IntIntPoint.of(1, 2, 3);

            // Creating new points doesn't affect existing ones
            assertTrue(point1.equals(point2));
            assertEquals(1, point1.x());
            assertEquals(2, point1.y());
            assertEquals(3, point1.value());
        }

        @Test
        void allPointTypesNotEqualToNull() {
            // Test that no point equals null
            assertFalse(Points.D2.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 3).equals(null));
            assertFalse(Points.D2.IntIntPoint.of(1, 2, 3).equals(null));
            assertFalse(Points.D2.LongLongPoint.of(1L, 2L, 3L).equals(null));
            assertFalse(Points.D2.DoubleDoublePoint.of(1.0, 2.0, 3.0).equals(null));
            assertFalse(Points.D2.ByteObjPoint.of((byte) 1, (byte) 2, "test").equals(null));
            assertFalse(Points.D2.IntObjPoint.of(1, 2, "test").equals(null));
            assertFalse(Points.D2.LongObjPoint.of(1L, 2L, "test").equals(null));
            assertFalse(Points.D2.DoubleObjPoint.of(1.0, 2.0, "test").equals(null));
        }

        @Test
        void allPointTypesWithSelfEquals() {
            // Test that all point types equal themselves
            Points.D2.ByteBytePoint bp1 = Points.D2.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 3);
            Points.D2.ByteIntPoint bp2 = Points.D2.ByteIntPoint.of((byte) 1, (byte) 2, 3);
            Points.D2.ByteLongPoint bp3 = Points.D2.ByteLongPoint.of((byte) 1, (byte) 2, 3L);
            Points.D2.ByteDoublePoint bp4 = Points.D2.ByteDoublePoint.of((byte) 1, (byte) 2, 3.0);
            Points.D2.ByteObjPoint<String> bp5 = Points.D2.ByteObjPoint.of((byte) 1, (byte) 2, "3");

            Points.D2.IntBytePoint ip1 = Points.D2.IntBytePoint.of(1, 2, (byte) 3);
            Points.D2.IntIntPoint ip2 = Points.D2.IntIntPoint.of(1, 2, 3);
            Points.D2.IntLongPoint ip3 = Points.D2.IntLongPoint.of(1, 2, 3L);
            Points.D2.IntDoublePoint ip4 = Points.D2.IntDoublePoint.of(1, 2, 3.0);
            Points.D2.IntObjPoint<String> ip5 = Points.D2.IntObjPoint.of(1, 2, "3");

            Points.D2.LongBytePoint lp1 = Points.D2.LongBytePoint.of(1L, 2L, (byte) 3);
            Points.D2.LongIntPoint lp2 = Points.D2.LongIntPoint.of(1L, 2L, 3);
            Points.D2.LongLongPoint lp3 = Points.D2.LongLongPoint.of(1L, 2L, 3L);
            Points.D2.LongDoublePoint lp4 = Points.D2.LongDoublePoint.of(1L, 2L, 3.0);
            Points.D2.LongObjPoint<String> lp5 = Points.D2.LongObjPoint.of(1L, 2L, "3");

            Points.D2.DoubleBytePoint dp1 = Points.D2.DoubleBytePoint.of(1.0, 2.0, (byte) 3);
            Points.D2.DoubleIntPoint dp2 = Points.D2.DoubleIntPoint.of(1.0, 2.0, 3);
            Points.D2.DoubleLongPoint dp3 = Points.D2.DoubleLongPoint.of(1.0, 2.0, 3L);
            Points.D2.DoubleDoublePoint dp4 = Points.D2.DoubleDoublePoint.of(1.0, 2.0, 3.0);
            Points.D2.DoubleObjPoint<String> dp5 = Points.D2.DoubleObjPoint.of(1.0, 2.0, "3");

            // Test self-equality for all point types
            assertTrue(bp1.equals(bp1));
            assertTrue(bp2.equals(bp2));
            assertTrue(bp3.equals(bp3));
            assertTrue(bp4.equals(bp4));
            assertTrue(bp5.equals(bp5));

            assertTrue(ip1.equals(ip1));
            assertTrue(ip2.equals(ip2));
            assertTrue(ip3.equals(ip3));
            assertTrue(ip4.equals(ip4));
            assertTrue(ip5.equals(ip5));

            assertTrue(lp1.equals(lp1));
            assertTrue(lp2.equals(lp2));
            assertTrue(lp3.equals(lp3));
            assertTrue(lp4.equals(lp4));
            assertTrue(lp5.equals(lp5));

            assertTrue(dp1.equals(dp1));
            assertTrue(dp2.equals(dp2));
            assertTrue(dp3.equals(dp3));
            assertTrue(dp4.equals(dp4));
            assertTrue(dp5.equals(dp5));
        }

        @Test
        void bytePoint_boundaryValues() {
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

        @Test
        void classIsUtility() {
            // Test that Points class is a proper utility class
            // Cannot instantiate Points directly since constructor is private
            // This is verified by the design

            // Test that nested classes exist and are accessible
            assertFalse(Points.D2.class == null);

            // Verify that we can access the point classes through the utility class
            Points.D2.IntIntPoint point = Points.D2.IntIntPoint.of(1, 2, 3);
            assertEquals(1, point.x());
        }

        @Test
        void differentPointTypes_notEqual() {
            Points.D2.IntIntPoint intPoint = Points.D2.IntIntPoint.of(10, 20, 30);
            Points.D2.ByteBytePoint bytePoint = Points.D2.ByteBytePoint.of((byte) 10, (byte) 20, (byte) 30);

            assertFalse(intPoint.equals(bytePoint));
            assertFalse(bytePoint.equals(intPoint));
        }

        @Test
        void differentPointTypesNotEqual() {
            // Test that different point types with same values are not equal
            Points.D2.IntIntPoint intPoint = Points.D2.IntIntPoint.of(1, 2, 3);
            Points.D2.LongLongPoint longPoint = Points.D2.LongLongPoint.of(1L, 2L, 3L);

            assertFalse(intPoint.equals(longPoint));
            assertFalse(longPoint.equals(intPoint));
        }

        @Test
        void doublePoint_specialValues() {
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
        void edgeCase_specialDoubleValues() {
            DoubleDoublePoint point1 = DoubleDoublePoint.of(Double.MAX_VALUE, Double.MIN_VALUE, 0.0);
            DoubleDoublePoint point2 = DoubleDoublePoint.of(Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.NaN);

            assertNotNull(point1);
            assertNotNull(point2);
        }

        @Test
        void edgeCase_zeroValues() {
            IntIntPoint point = IntIntPoint.of(0, 0, 0);

            assertEquals(0, point.x());
            assertEquals(0, point.y());
            assertEquals(0, point.value());
            assertEquals("IntIntPoint[x=0, y=0, value=0]", point.toString());
        }

        @Test
        void edgeCases() {
            // Test with extreme values
            Points.D2.ByteBytePoint minBytePoint = Points.D2.ByteBytePoint.of(Byte.MIN_VALUE, Byte.MAX_VALUE, (byte) 0);
            assertEquals(Byte.MIN_VALUE, minBytePoint.x());
            assertEquals(Byte.MAX_VALUE, minBytePoint.y());
            assertEquals(0, minBytePoint.value());

            Points.D2.IntIntPoint maxIntPoint = Points.D2.IntIntPoint.of(Integer.MAX_VALUE, Integer.MIN_VALUE, 0);
            assertEquals(Integer.MAX_VALUE, maxIntPoint.x());
            assertEquals(Integer.MIN_VALUE, maxIntPoint.y());
            assertEquals(0, maxIntPoint.value());

            Points.D2.LongLongPoint maxLongPoint = Points.D2.LongLongPoint.of(Long.MAX_VALUE, Long.MIN_VALUE, 0L);
            assertEquals(Long.MAX_VALUE, maxLongPoint.x());
            assertEquals(Long.MIN_VALUE, maxLongPoint.y());
            assertEquals(0L, maxLongPoint.value());

            // Test with special double values
            Points.D2.DoubleDoublePoint specialDoublePoint = Points.D2.DoubleDoublePoint.of(Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.NaN);
            assertEquals(Double.POSITIVE_INFINITY, specialDoublePoint.x(), 0.0);
            assertEquals(Double.NEGATIVE_INFINITY, specialDoublePoint.y(), 0.0);
            assertTrue(Double.isNaN(specialDoublePoint.value()));
        }

        @Test
        void equals_differentType() {
            D2.IntIntPoint point = D2.IntIntPoint.of(1, 2, 3);
            String notAPoint = "not a point";

            assertFalse(point.equals(notAPoint));
        }

        @Test
        void factoryMethod_returnsNonNull() {
            assertNotNull(Points.D2.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 3));
            assertNotNull(Points.D2.IntIntPoint.of(1, 2, 3));
            assertNotNull(Points.D2.LongLongPoint.of(1L, 2L, 3L));
            assertNotNull(Points.D2.DoubleDoublePoint.of(1.0, 2.0, 3.0));
        }

        @Test
        void differentPointsRemainDistinctKeys() {
            D2.IntIntPoint point1 = D2.IntIntPoint.of(1, 2, 3);
            D2.IntIntPoint point2 = D2.IntIntPoint.of(4, 5, 6);

            assertDistinctKeys(point1, point2);
        }

        @Test
        void integration_differentTypesNotEqual() {
            IntIntPoint intPoint = IntIntPoint.of(10, 20, 30);
            LongLongPoint longPoint = LongLongPoint.of(10L, 20L, 30L);

            assertFalse(intPoint.equals(longPoint));
        }

        @Test
        void integration_equalsAndHashCodeContract() {
            IntIntPoint point1 = IntIntPoint.of(10, 20, 30);
            IntIntPoint point2 = IntIntPoint.of(10, 20, 30);

            assertTrue(point1.equals(point2));
            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void integration_equalsConsistent() {
            IntIntPoint point1 = IntIntPoint.of(10, 20, 30);
            IntIntPoint point2 = IntIntPoint.of(10, 20, 30);

            boolean result1 = point1.equals(point2);
            boolean result2 = point1.equals(point2);

            assertEquals(result1, result2);
        }

        @Test
        void integration_equalsReflexive() {
            IntIntPoint point = IntIntPoint.of(10, 20, 30);

            assertTrue(point.equals(point));
        }

        @Test
        void integration_equalsSymmetric() {
            IntIntPoint point1 = IntIntPoint.of(10, 20, 30);
            IntIntPoint point2 = IntIntPoint.of(10, 20, 30);

            assertTrue(point1.equals(point2));
            assertTrue(point2.equals(point1));
        }

        @Test
        void integration_equalsTransitive() {
            IntIntPoint point1 = IntIntPoint.of(10, 20, 30);
            IntIntPoint point2 = IntIntPoint.of(10, 20, 30);
            IntIntPoint point3 = IntIntPoint.of(10, 20, 30);

            assertTrue(point1.equals(point2));
            assertTrue(point2.equals(point3));
            assertTrue(point1.equals(point3));
        }

        @Test
        void changingAnyComponentProducesADistinctKey() {
            IntIntPoint point1 = IntIntPoint.of(10, 20, 30);
            IntIntPoint point2 = IntIntPoint.of(11, 20, 30);
            IntIntPoint point3 = IntIntPoint.of(10, 21, 30);
            IntIntPoint point4 = IntIntPoint.of(10, 20, 31);

            assertDistinctKeys(point1, point2, point3, point4);
        }

        @Test
        void intPoint_boundaryValues() {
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

        @Test
        void longPoint_boundaryValues() {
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

        @Test
        void mixedTypePoints() {
            // Test different combinations of coordinate and value types
            Points.D2.ByteLongPoint byteLong = Points.D2.ByteLongPoint.of((byte) 1, (byte) 2, 1000L);
            Points.D2.IntDoublePoint intDouble = Points.D2.IntDoublePoint.of(10, 20, 30.5);
            Points.D2.LongIntPoint longInt = Points.D2.LongIntPoint.of(100L, 200L, 300);

            assertEquals(1, byteLong.x());
            assertEquals(2, byteLong.y());
            assertEquals(1000L, byteLong.value());

            assertEquals(10, intDouble.x());
            assertEquals(20, intDouble.y());
            assertEquals(30.5, intDouble.value(), 0.001);

            assertEquals(100L, longInt.x());
            assertEquals(200L, longInt.y());
            assertEquals(300, longInt.value());
        }

        @Test
        void multiplePointTypes_sameCoordinates() {
            // Create points with same coordinates but different types
            D2.IntIntPoint intPoint = D2.IntIntPoint.of(10, 20, 100);
            D2.LongLongPoint longPoint = D2.LongLongPoint.of(10L, 20L, 100L);
            D2.DoubleDoublePoint doublePoint = D2.DoubleDoublePoint.of(10.0, 20.0, 100.0);

            // Verify they don't equal each other (different types)
            assertFalse(intPoint.equals(longPoint));
            assertFalse(intPoint.equals(doublePoint));
            assertFalse(longPoint.equals(doublePoint));
        }

        @Test
        void pointToStringFormats() {
            Points.D2.IntIntPoint intPoint = Points.D2.IntIntPoint.of(1, 2, 3);
            Points.D2.DoubleDoublePoint doublePoint = Points.D2.DoubleDoublePoint.of(1.1, 2.2, 3.3);
            Points.D2.IntObjPoint<String> objPoint = Points.D2.IntObjPoint.of(1, 2, "test");

            assertEquals("IntIntPoint[x=1, y=2, value=3]", intPoint.toString());
            assertTrue(doublePoint.toString().contains("1.1"));
            assertTrue(doublePoint.toString().contains("2.2"));
            assertTrue(doublePoint.toString().contains("3.3"));
            assertTrue(objPoint.toString().contains("test"));
        }

        @Test
        void toString_objPoint_nullValue() {
            D2.IntObjPoint<String> point = D2.IntObjPoint.of(10, 20, null);
            String result = point.toString();

            assertTrue(result.contains("10"));
            assertTrue(result.contains("20"));
            assertTrue(result.contains("null"));
        }
    }

    @Nested
    class D3ByteBytePointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void of_coordinatesAndValue_preservesComponents(byte x, byte y, byte z, byte value) {
            Points.D3.ByteBytePoint point = Points.D3.ByteBytePoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        @Test
        void xyzByteBytePoint_equals() {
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

        @Test
        void xyzByteBytePoint_hashCode() {
            D3.ByteBytePoint point1 = D3.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 3, (byte) 4);
            D3.ByteBytePoint point2 = D3.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 3, (byte) 4);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void xyzByteBytePoint_toString() {
            D3.ByteBytePoint point = D3.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 3, (byte) 4);
            String str = point.toString();

            assertEquals("ByteBytePoint[x=1, y=2, z=3, value=4]", str);
        }

        private static java.util.stream.Stream<Arguments> factoryInputs() {
            return java.util.stream.Stream.of(Arguments.of((byte) 10, (byte) 20, (byte) 30, (byte) 5), Arguments.of((byte) 1, (byte) 2, (byte) 3, (byte) 4));
        }
    }

    @Nested
    class D3ByteIntPointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void of_coordinatesAndValue_preservesComponents(byte x, byte y, byte z, int value) {
            Points.D3.ByteIntPoint point = Points.D3.ByteIntPoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        @Test
        void xyzByteIntPoint_equals() {
            D3.ByteIntPoint point1 = D3.ByteIntPoint.of((byte) 1, (byte) 2, (byte) 3, 100);
            D3.ByteIntPoint point2 = D3.ByteIntPoint.of((byte) 1, (byte) 2, (byte) 3, 100);
            D3.ByteIntPoint point3 = D3.ByteIntPoint.of((byte) 1, (byte) 2, (byte) 3, 101);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void xyzByteIntPoint_hashCode() {
            D3.ByteIntPoint point1 = D3.ByteIntPoint.of((byte) 1, (byte) 2, (byte) 3, 100);
            D3.ByteIntPoint point2 = D3.ByteIntPoint.of((byte) 1, (byte) 2, (byte) 3, 100);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void xyzByteIntPoint_toString() {
            D3.ByteIntPoint point = D3.ByteIntPoint.of((byte) 1, (byte) 2, (byte) 3, 100);
            assertEquals("ByteIntPoint[x=1, y=2, z=3, value=100]", point.toString());
        }

        private static java.util.stream.Stream<Arguments> factoryInputs() {
            return java.util.stream.Stream.of(Arguments.of((byte) 5, (byte) 10, (byte) 15, 1000), Arguments.of((byte) 1, (byte) 2, (byte) 3, 100));
        }
    }

    @Nested
    class D3ByteLongPointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void of_coordinatesAndValue_preservesComponents(byte x, byte y, byte z, long value) {
            Points.D3.ByteLongPoint point = Points.D3.ByteLongPoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        @Test
        void xyzByteLongPoint_equals() {
            D3.ByteLongPoint point1 = D3.ByteLongPoint.of((byte) 1, (byte) 2, (byte) 3, 1000L);
            D3.ByteLongPoint point2 = D3.ByteLongPoint.of((byte) 1, (byte) 2, (byte) 3, 1000L);
            D3.ByteLongPoint point3 = D3.ByteLongPoint.of((byte) 1, (byte) 2, (byte) 3, 1001L);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void xyzByteLongPoint_hashCode() {
            D3.ByteLongPoint point1 = D3.ByteLongPoint.of((byte) 1, (byte) 2, (byte) 3, 1000L);
            D3.ByteLongPoint point2 = D3.ByteLongPoint.of((byte) 1, (byte) 2, (byte) 3, 1000L);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void xyzByteLongPoint_toString() {
            D3.ByteLongPoint point = D3.ByteLongPoint.of((byte) 1, (byte) 2, (byte) 3, 1000L);
            assertEquals("ByteLongPoint[x=1, y=2, z=3, value=1000]", point.toString());
        }

        private static java.util.stream.Stream<Arguments> factoryInputs() {
            return java.util.stream.Stream.of(Arguments.of((byte) 3, (byte) 7, (byte) 11, 1000000000L), Arguments.of((byte) 1, (byte) 2, (byte) 3, 1000L));
        }
    }

    @Nested
    class D3ByteDoublePointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void of_coordinatesAndValue_preservesComponents(byte x, byte y, byte z, double value) {
            Points.D3.ByteDoublePoint point = Points.D3.ByteDoublePoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        @Test
        void xyzByteDoublePoint_equals() {
            D3.ByteDoublePoint point1 = D3.ByteDoublePoint.of((byte) 1, (byte) 2, (byte) 3, 10.5);
            D3.ByteDoublePoint point2 = D3.ByteDoublePoint.of((byte) 1, (byte) 2, (byte) 3, 10.5);
            D3.ByteDoublePoint point3 = D3.ByteDoublePoint.of((byte) 1, (byte) 2, (byte) 3, 10.6);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void xyzByteDoublePoint_hashCode() {
            D3.ByteDoublePoint point1 = D3.ByteDoublePoint.of((byte) 1, (byte) 2, (byte) 3, 10.5);
            D3.ByteDoublePoint point2 = D3.ByteDoublePoint.of((byte) 1, (byte) 2, (byte) 3, 10.5);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void xyzByteDoublePoint_toString() {
            D3.ByteDoublePoint point = D3.ByteDoublePoint.of((byte) 1, (byte) 2, (byte) 3, 10.5);
            assertTrue(point.toString().contains("10.5"));
        }

        private static java.util.stream.Stream<Arguments> factoryInputs() {
            return java.util.stream.Stream.of(Arguments.of((byte) 2, (byte) 4, (byte) 6, 3.14159), Arguments.of((byte) 1, (byte) 2, (byte) 3, 10.5));
        }
    }

    @Nested
    class D3ByteObjPointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void of_coordinatesAndValue_preservesComponents(byte x, byte y, byte z, Object value) {
            Points.D3.ByteObjPoint<Object> point = Points.D3.ByteObjPoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        @Test
        void xyzByteObjPoint_equals() {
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

        @Test
        void xyzByteObjPoint_hashCode() {
            D3.ByteObjPoint<String> point1 = D3.ByteObjPoint.of((byte) 1, (byte) 2, (byte) 3, "hello");
            D3.ByteObjPoint<String> point2 = D3.ByteObjPoint.of((byte) 1, (byte) 2, (byte) 3, "hello");

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void xyzByteObjPoint_toString() {
            D3.ByteObjPoint<String> point = D3.ByteObjPoint.of((byte) 1, (byte) 2, (byte) 3, "test");
            assertTrue(point.toString().contains("test"));
        }

        private static java.util.stream.Stream<Arguments> factoryInputs() {
            return java.util.stream.Stream.of(Arguments.of((byte) 1, (byte) 2, (byte) 3, "voxel"), Arguments.of((byte) 1, (byte) 2, (byte) 3, "test"));
        }
    }

    @Nested
    class D3IntBytePointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void of_coordinatesAndValue_preservesComponents(int x, int y, int z, byte value) {
            Points.D3.IntBytePoint point = Points.D3.IntBytePoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        @Test
        void xyzIntBytePoint_equals() {
            D3.IntBytePoint point1 = D3.IntBytePoint.of(100, 200, 300, (byte) 50);
            D3.IntBytePoint point2 = D3.IntBytePoint.of(100, 200, 300, (byte) 50);
            D3.IntBytePoint point3 = D3.IntBytePoint.of(100, 200, 300, (byte) 51);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void xyzIntBytePoint_hashCode() {
            D3.IntBytePoint point1 = D3.IntBytePoint.of(100, 200, 300, (byte) 50);
            D3.IntBytePoint point2 = D3.IntBytePoint.of(100, 200, 300, (byte) 50);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void xyzIntBytePoint_toString() {
            D3.IntBytePoint point = D3.IntBytePoint.of(100, 200, 300, (byte) 50);
            assertEquals("IntBytePoint[x=100, y=200, z=300, value=50]", point.toString());
        }

        private static java.util.stream.Stream<Arguments> factoryInputs() {
            return java.util.stream.Stream.of(Arguments.of(100, 200, 300, (byte) 50));
        }
    }

    @Nested
    class D3IntIntPointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void of_coordinatesAndValue_preservesComponents(int x, int y, int z, int value) {
            Points.D3.IntIntPoint point = Points.D3.IntIntPoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        @Test
        void xyzIntIntPoint_equals() {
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

        @Test
        void xyzIntIntPoint_hashCode() {
            D3.IntIntPoint point1 = D3.IntIntPoint.of(10, 20, 30, 40);
            D3.IntIntPoint point2 = D3.IntIntPoint.of(10, 20, 30, 40);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void xyzIntIntPoint_toString() {
            D3.IntIntPoint point = D3.IntIntPoint.of(10, 20, 30, 40);
            assertEquals("IntIntPoint[x=10, y=20, z=30, value=40]", point.toString());
        }

        private static java.util.stream.Stream<Arguments> factoryInputs() {
            return java.util.stream.Stream.of(Arguments.of(10, 20, 30, 100), Arguments.of(10, 20, 30, 40));
        }
    }

    @Nested
    class D3IntLongPointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void of_coordinatesAndValue_preservesComponents(int x, int y, int z, long value) {
            Points.D3.IntLongPoint point = Points.D3.IntLongPoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        @Test
        void xyzIntLongPoint_equals() {
            D3.IntLongPoint point1 = D3.IntLongPoint.of(10, 20, 30, 5000L);
            D3.IntLongPoint point2 = D3.IntLongPoint.of(10, 20, 30, 5000L);
            D3.IntLongPoint point3 = D3.IntLongPoint.of(10, 20, 30, 5001L);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void xyzIntLongPoint_hashCode() {
            D3.IntLongPoint point1 = D3.IntLongPoint.of(10, 20, 30, 5000L);
            D3.IntLongPoint point2 = D3.IntLongPoint.of(10, 20, 30, 5000L);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void xyzIntLongPoint_toString() {
            D3.IntLongPoint point = D3.IntLongPoint.of(10, 20, 30, 5000L);
            assertEquals("IntLongPoint[x=10, y=20, z=30, value=5000]", point.toString());
        }

        private static java.util.stream.Stream<Arguments> factoryInputs() {
            return java.util.stream.Stream.of(Arguments.of(10, 20, 30, 5000L));
        }
    }

    @Nested
    class D3IntDoublePointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void of_coordinatesAndValue_preservesComponents(int x, int y, int z, double value) {
            Points.D3.IntDoublePoint point = Points.D3.IntDoublePoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        @Test
        void xyzIntDoublePoint_equals() {
            D3.IntDoublePoint point1 = D3.IntDoublePoint.of(10, 20, 30, 40.5);
            D3.IntDoublePoint point2 = D3.IntDoublePoint.of(10, 20, 30, 40.5);
            D3.IntDoublePoint point3 = D3.IntDoublePoint.of(10, 20, 30, 40.6);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void xyzIntDoublePoint_hashCode() {
            D3.IntDoublePoint point1 = D3.IntDoublePoint.of(10, 20, 30, 40.5);
            D3.IntDoublePoint point2 = D3.IntDoublePoint.of(10, 20, 30, 40.5);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void xyzIntDoublePoint_toString() {
            D3.IntDoublePoint point = D3.IntDoublePoint.of(10, 20, 30, 40.5);
            assertTrue(point.toString().contains("40.5"));
        }

        private static java.util.stream.Stream<Arguments> factoryInputs() {
            return java.util.stream.Stream.of(Arguments.of(10, 20, 30, 40.5));
        }
    }

    @Nested
    class D3IntObjPointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void of_coordinatesAndValue_preservesComponents(int x, int y, int z, Object value) {
            Points.D3.IntObjPoint<Object> point = Points.D3.IntObjPoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        @Test
        void xyzIntObjPoint_equals() {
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

        @Test
        void xyzIntObjPoint_hashCode() {
            D3.IntObjPoint<String> point1 = D3.IntObjPoint.of(10, 20, 30, "hello");
            D3.IntObjPoint<String> point2 = D3.IntObjPoint.of(10, 20, 30, "hello");

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void xyzIntObjPoint_toString() {
            D3.IntObjPoint<String> point = D3.IntObjPoint.of(10, 20, 30, "test");
            assertTrue(point.toString().contains("test"));
        }

        private static java.util.stream.Stream<Arguments> factoryInputs() {
            return java.util.stream.Stream.of(Arguments.of(10, 20, 30, "test"));
        }
    }

    @Nested
    class D3LongBytePointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void of_coordinatesAndValue_preservesComponents(long x, long y, long z, byte value) {
            Points.D3.LongBytePoint point = Points.D3.LongBytePoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        @Test
        void xyzLongBytePoint_equals() {
            D3.LongBytePoint point1 = D3.LongBytePoint.of(1000L, 2000L, 3000L, (byte) 100);
            D3.LongBytePoint point2 = D3.LongBytePoint.of(1000L, 2000L, 3000L, (byte) 100);
            D3.LongBytePoint point3 = D3.LongBytePoint.of(1000L, 2000L, 3000L, (byte) 101);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void xyzLongBytePoint_hashCode() {
            D3.LongBytePoint point1 = D3.LongBytePoint.of(1000L, 2000L, 3000L, (byte) 100);
            D3.LongBytePoint point2 = D3.LongBytePoint.of(1000L, 2000L, 3000L, (byte) 100);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void xyzLongBytePoint_toString() {
            D3.LongBytePoint point = D3.LongBytePoint.of(1000L, 2000L, 3000L, (byte) 100);
            assertEquals("LongBytePoint[x=1000, y=2000, z=3000, value=100]", point.toString());
        }

        private static java.util.stream.Stream<Arguments> factoryInputs() {
            return java.util.stream.Stream.of(Arguments.of(1000L, 2000L, 3000L, (byte) 100));
        }
    }

    @Nested
    class D3LongIntPointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void of_coordinatesAndValue_preservesComponents(long x, long y, long z, int value) {
            Points.D3.LongIntPoint point = Points.D3.LongIntPoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        @Test
        void xyzLongIntPoint_equals() {
            D3.LongIntPoint point1 = D3.LongIntPoint.of(500L, 1000L, 1500L, 250);
            D3.LongIntPoint point2 = D3.LongIntPoint.of(500L, 1000L, 1500L, 250);
            D3.LongIntPoint point3 = D3.LongIntPoint.of(500L, 1000L, 1500L, 251);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void xyzLongIntPoint_hashCode() {
            D3.LongIntPoint point1 = D3.LongIntPoint.of(500L, 1000L, 1500L, 250);
            D3.LongIntPoint point2 = D3.LongIntPoint.of(500L, 1000L, 1500L, 250);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void xyzLongIntPoint_toString() {
            D3.LongIntPoint point = D3.LongIntPoint.of(500L, 1000L, 1500L, 250);
            assertEquals("LongIntPoint[x=500, y=1000, z=1500, value=250]", point.toString());
        }

        private static java.util.stream.Stream<Arguments> factoryInputs() {
            return java.util.stream.Stream.of(Arguments.of(500L, 1000L, 1500L, 250));
        }
    }

    @Nested
    class D3LongLongPointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void of_coordinatesAndValue_preservesComponents(long x, long y, long z, long value) {
            Points.D3.LongLongPoint point = Points.D3.LongLongPoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        @Test
        void xyzLongLongPoint_equals() {
            D3.LongLongPoint point1 = D3.LongLongPoint.of(1000L, 2000L, 3000L, 4000L);
            D3.LongLongPoint point2 = D3.LongLongPoint.of(1000L, 2000L, 3000L, 4000L);
            D3.LongLongPoint point3 = D3.LongLongPoint.of(1000L, 2000L, 3000L, 4001L);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void xyzLongLongPoint_hashCode() {
            D3.LongLongPoint point1 = D3.LongLongPoint.of(1000L, 2000L, 3000L, 4000L);
            D3.LongLongPoint point2 = D3.LongLongPoint.of(1000L, 2000L, 3000L, 4000L);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void xyzLongLongPoint_toString() {
            D3.LongLongPoint point = D3.LongLongPoint.of(1000L, 2000L, 3000L, 4000L);
            assertEquals("LongLongPoint[x=1000, y=2000, z=3000, value=4000]", point.toString());
        }

        private static java.util.stream.Stream<Arguments> factoryInputs() {
            return java.util.stream.Stream.of(Arguments.of(1000L, 2000L, 3000L, 4000L));
        }
    }

    @Nested
    class D3LongDoublePointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void of_coordinatesAndValue_preservesComponents(long x, long y, long z, double value) {
            Points.D3.LongDoublePoint point = Points.D3.LongDoublePoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        @Test
        void xyzLongDoublePoint_equals() {
            D3.LongDoublePoint point1 = D3.LongDoublePoint.of(100L, 200L, 300L, 400.75);
            D3.LongDoublePoint point2 = D3.LongDoublePoint.of(100L, 200L, 300L, 400.75);
            D3.LongDoublePoint point3 = D3.LongDoublePoint.of(100L, 200L, 300L, 400.76);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void xyzLongDoublePoint_hashCode() {
            D3.LongDoublePoint point1 = D3.LongDoublePoint.of(100L, 200L, 300L, 400.75);
            D3.LongDoublePoint point2 = D3.LongDoublePoint.of(100L, 200L, 300L, 400.75);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void xyzLongDoublePoint_toString() {
            D3.LongDoublePoint point = D3.LongDoublePoint.of(100L, 200L, 300L, 400.75);
            assertTrue(point.toString().contains("400.75"));
        }

        private static java.util.stream.Stream<Arguments> factoryInputs() {
            return java.util.stream.Stream.of(Arguments.of(100L, 200L, 300L, 400.75));
        }
    }

    @Nested
    class D3LongObjPointTests {

        @Test
        void xyzLongObjPoint_equals() {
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

        @Test
        void xyzLongObjPoint_hashCode() {
            D3.LongObjPoint<Integer> point1 = D3.LongObjPoint.of(10L, 20L, 30L, 100);
            D3.LongObjPoint<Integer> point2 = D3.LongObjPoint.of(10L, 20L, 30L, 100);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void xyzLongObjPoint_of() {
            D3.LongObjPoint<Integer> point = D3.LongObjPoint.of(10L, 20L, 30L, 42);

            assertEquals(10L, point.x());
            assertEquals(20L, point.y());
            assertEquals(30L, point.z());
            assertEquals(Integer.valueOf(42), point.value());
        }

        @Test
        void xyzLongObjPoint_toString() {
            D3.LongObjPoint<Integer> point = D3.LongObjPoint.of(10L, 20L, 30L, 42);
            assertTrue(point.toString().contains("42"));
        }
    }

    @Nested
    class D3DoubleBytePointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void of_coordinatesAndValue_preservesComponents(double x, double y, double z, byte value) {
            Points.D3.DoubleBytePoint point = Points.D3.DoubleBytePoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        @Test
        void xyzDoubleBytePoint_equals() {
            D3.DoubleBytePoint point1 = D3.DoubleBytePoint.of(10.5, 20.7, 30.9, (byte) 40);
            D3.DoubleBytePoint point2 = D3.DoubleBytePoint.of(10.5, 20.7, 30.9, (byte) 40);
            D3.DoubleBytePoint point3 = D3.DoubleBytePoint.of(10.5, 20.7, 30.9, (byte) 41);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void xyzDoubleBytePoint_hashCode() {
            D3.DoubleBytePoint point1 = D3.DoubleBytePoint.of(10.5, 20.7, 30.9, (byte) 40);
            D3.DoubleBytePoint point2 = D3.DoubleBytePoint.of(10.5, 20.7, 30.9, (byte) 40);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void xyzDoubleBytePoint_toString() {
            D3.DoubleBytePoint point = D3.DoubleBytePoint.of(10.5, 20.7, 30.9, (byte) 40);
            assertEquals("DoubleBytePoint[x=10.5, y=20.7, z=30.9, value=40]", point.toString());
            assertEquals("DoubleBytePoint[x=1.25, y=2.5, z=-3.75, value=127]", D3.DoubleBytePoint.of(1.25, 2.5, -3.75, Byte.MAX_VALUE).toString());
        }

        private static java.util.stream.Stream<Arguments> factoryInputs() {
            return java.util.stream.Stream.of(Arguments.of(10.5, 20.7, 30.9, (byte) 40));
        }
    }

    @Nested
    class D3DoubleIntPointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void of_coordinatesAndValue_preservesComponents(double x, double y, double z, int value) {
            Points.D3.DoubleIntPoint point = Points.D3.DoubleIntPoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        @Test
        void xyzDoubleIntPoint_equals() {
            D3.DoubleIntPoint point1 = D3.DoubleIntPoint.of(1.1, 2.2, 3.3, 400);
            D3.DoubleIntPoint point2 = D3.DoubleIntPoint.of(1.1, 2.2, 3.3, 400);
            D3.DoubleIntPoint point3 = D3.DoubleIntPoint.of(1.1, 2.2, 3.3, 401);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void xyzDoubleIntPoint_hashCode() {
            D3.DoubleIntPoint point1 = D3.DoubleIntPoint.of(1.1, 2.2, 3.3, 400);
            D3.DoubleIntPoint point2 = D3.DoubleIntPoint.of(1.1, 2.2, 3.3, 400);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void xyzDoubleIntPoint_toString() {
            D3.DoubleIntPoint point = D3.DoubleIntPoint.of(1.1, 2.2, 3.3, 400);
            assertEquals("DoubleIntPoint[x=1.1, y=2.2, z=3.3, value=400]", point.toString());
            assertEquals("DoubleIntPoint[x=0.0, y=-0.0, z=NaN, value=2147483647]", D3.DoubleIntPoint.of(0, -0.0, Double.NaN, Integer.MAX_VALUE).toString());
        }

        private static java.util.stream.Stream<Arguments> factoryInputs() {
            return java.util.stream.Stream.of(Arguments.of(1.1, 2.2, 3.3, 400));
        }
    }

    @Nested
    class D3DoubleLongPointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void of_coordinatesAndValue_preservesComponents(double x, double y, double z, long value) {
            Points.D3.DoubleLongPoint point = Points.D3.DoubleLongPoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        @Test
        void xyzDoubleLongPoint_equals() {
            D3.DoubleLongPoint point1 = D3.DoubleLongPoint.of(5.5, 10.75, 15.25, 1000000L);
            D3.DoubleLongPoint point2 = D3.DoubleLongPoint.of(5.5, 10.75, 15.25, 1000000L);
            D3.DoubleLongPoint point3 = D3.DoubleLongPoint.of(5.5, 10.75, 15.25, 1000001L);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void xyzDoubleLongPoint_hashCode() {
            D3.DoubleLongPoint point1 = D3.DoubleLongPoint.of(5.5, 10.75, 15.25, 1000000L);
            D3.DoubleLongPoint point2 = D3.DoubleLongPoint.of(5.5, 10.75, 15.25, 1000000L);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void xyzDoubleLongPoint_toString() {
            D3.DoubleLongPoint point = D3.DoubleLongPoint.of(5.5, 10.75, 15.25, 1000000L);
            assertEquals("DoubleLongPoint[x=5.5, y=10.75, z=15.25, value=1000000]", point.toString());
            assertEquals("DoubleLongPoint[x=0.0, y=1.0, z=2.0, value=-9223372036854775808]", D3.DoubleLongPoint.of(0, 1, 2, Long.MIN_VALUE).toString());
        }

        private static java.util.stream.Stream<Arguments> factoryInputs() {
            return java.util.stream.Stream.of(Arguments.of(5.5, 10.75, 15.25, 1000000L));
        }
    }

    @Nested
    class D3DoubleDoublePointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void of_coordinatesAndValue_preservesComponents(double x, double y, double z, double value) {
            Points.D3.DoubleDoublePoint point = Points.D3.DoubleDoublePoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        @Test
        void xyzDoubleDoublePoint_equals() {
            D3.DoubleDoublePoint point1 = D3.DoubleDoublePoint.of(10.5, 20.7, 30.9, 40.1);
            D3.DoubleDoublePoint point2 = D3.DoubleDoublePoint.of(10.5, 20.7, 30.9, 40.1);
            D3.DoubleDoublePoint point3 = D3.DoubleDoublePoint.of(10.5, 20.7, 30.9, 40.2);

            assertTrue(point1.equals(point2));
            assertFalse(point1.equals(point3));
        }

        @Test
        void xyzDoubleDoublePoint_hashCode() {
            D3.DoubleDoublePoint point1 = D3.DoubleDoublePoint.of(10.5, 20.7, 30.9, 40.1);
            D3.DoubleDoublePoint point2 = D3.DoubleDoublePoint.of(10.5, 20.7, 30.9, 40.1);

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void xyzDoubleDoublePoint_toString() {
            D3.DoubleDoublePoint point = D3.DoubleDoublePoint.of(1.1, 2.2, 3.3, 4.4);
            assertEquals("DoubleDoublePoint[x=1.1, y=2.2, z=3.3, value=4.4]", point.toString());
            final double nan = Double.longBitsToDouble(0x7ff8_0000_0000_0001L);
            assertEquals("DoubleDoublePoint[x=" + Double.MAX_VALUE + ", y=" + Double.MIN_VALUE + ", z=" + -Double.MAX_VALUE + ", value=NaN]",
                    D3.DoubleDoublePoint.of(Double.MAX_VALUE, Double.MIN_VALUE, -Double.MAX_VALUE, nan).toString());
        }

        private static java.util.stream.Stream<Arguments> factoryInputs() {
            return java.util.stream.Stream.of(Arguments.of(10.5, 20.7, 30.9, 40.1));
        }
    }

    @Nested
    class D3DoubleObjPointTests {

        @ParameterizedTest
        @MethodSource("factoryInputs")
        void of_coordinatesAndValue_preservesComponents(double x, double y, double z, Object value) {
            Points.D3.DoubleObjPoint<Object> point = Points.D3.DoubleObjPoint.of(x, y, z, value);

            assertEquals(x, point.x());
            assertEquals(y, point.y());
            assertEquals(z, point.z());
            assertEquals(value, point.value());
        }

        @Test
        void xyzDoubleObjPoint_equals() {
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

        @Test
        void xyzDoubleObjPoint_hashCode() {
            D3.DoubleObjPoint<String> point1 = D3.DoubleObjPoint.of(1.5, 2.5, 3.5, "hello");
            D3.DoubleObjPoint<String> point2 = D3.DoubleObjPoint.of(1.5, 2.5, 3.5, "hello");

            assertEquals(point1.hashCode(), point2.hashCode());
        }

        @Test
        void xyzDoubleObjPoint_toString() {
            D3.DoubleObjPoint<String> point = D3.DoubleObjPoint.of(1.5, 2.5, 3.5, "test");
            assertTrue(point.toString().contains("test"));
        }

        private static java.util.stream.Stream<Arguments> factoryInputs() {
            return java.util.stream.Stream.of(Arguments.of(1.5, 2.5, 3.5, "test"));
        }
    }

    @Nested
    class D3ContractTests {

        @Test
        void xyz_allPointTypesNotEqualToNull() {
            assertFalse(D3.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 3, (byte) 4).equals(null));
            assertFalse(D3.IntIntPoint.of(1, 2, 3, 4).equals(null));
            assertFalse(D3.LongLongPoint.of(1L, 2L, 3L, 4L).equals(null));
            assertFalse(D3.DoubleDoublePoint.of(1.0, 2.0, 3.0, 4.0).equals(null));
            assertFalse(D3.ByteObjPoint.of((byte) 1, (byte) 2, (byte) 3, "test").equals(null));
            assertFalse(D3.IntObjPoint.of(1, 2, 3, "test").equals(null));
            assertFalse(D3.LongObjPoint.of(1L, 2L, 3L, "test").equals(null));
            assertFalse(D3.DoubleObjPoint.of(1.0, 2.0, 3.0, "test").equals(null));
        }

        @Test
        void xyz_allPointTypesSelfEquals() {
            assertTrue(D3.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 3, (byte) 4).equals(D3.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 3, (byte) 4)));
            assertTrue(D3.ByteIntPoint.of((byte) 1, (byte) 2, (byte) 3, 4).equals(D3.ByteIntPoint.of((byte) 1, (byte) 2, (byte) 3, 4)));
            assertTrue(D3.ByteLongPoint.of((byte) 1, (byte) 2, (byte) 3, 4L).equals(D3.ByteLongPoint.of((byte) 1, (byte) 2, (byte) 3, 4L)));
            assertTrue(D3.ByteDoublePoint.of((byte) 1, (byte) 2, (byte) 3, 4.0).equals(D3.ByteDoublePoint.of((byte) 1, (byte) 2, (byte) 3, 4.0)));
            assertTrue(D3.ByteObjPoint.of((byte) 1, (byte) 2, (byte) 3, "4").equals(D3.ByteObjPoint.of((byte) 1, (byte) 2, (byte) 3, "4")));

            assertTrue(D3.IntBytePoint.of(1, 2, 3, (byte) 4).equals(D3.IntBytePoint.of(1, 2, 3, (byte) 4)));
            assertTrue(D3.IntIntPoint.of(1, 2, 3, 4).equals(D3.IntIntPoint.of(1, 2, 3, 4)));
            assertTrue(D3.IntLongPoint.of(1, 2, 3, 4L).equals(D3.IntLongPoint.of(1, 2, 3, 4L)));
            assertTrue(D3.IntDoublePoint.of(1, 2, 3, 4.0).equals(D3.IntDoublePoint.of(1, 2, 3, 4.0)));
            assertTrue(D3.IntObjPoint.of(1, 2, 3, "4").equals(D3.IntObjPoint.of(1, 2, 3, "4")));

            assertTrue(D3.LongBytePoint.of(1L, 2L, 3L, (byte) 4).equals(D3.LongBytePoint.of(1L, 2L, 3L, (byte) 4)));
            assertTrue(D3.LongIntPoint.of(1L, 2L, 3L, 4).equals(D3.LongIntPoint.of(1L, 2L, 3L, 4)));
            assertTrue(D3.LongLongPoint.of(1L, 2L, 3L, 4L).equals(D3.LongLongPoint.of(1L, 2L, 3L, 4L)));
            assertTrue(D3.LongDoublePoint.of(1L, 2L, 3L, 4.0).equals(D3.LongDoublePoint.of(1L, 2L, 3L, 4.0)));
            assertTrue(D3.LongObjPoint.of(1L, 2L, 3L, "4").equals(D3.LongObjPoint.of(1L, 2L, 3L, "4")));

            assertTrue(D3.DoubleBytePoint.of(1.0, 2.0, 3.0, (byte) 4).equals(D3.DoubleBytePoint.of(1.0, 2.0, 3.0, (byte) 4)));
            assertTrue(D3.DoubleIntPoint.of(1.0, 2.0, 3.0, 4).equals(D3.DoubleIntPoint.of(1.0, 2.0, 3.0, 4)));
            assertTrue(D3.DoubleLongPoint.of(1.0, 2.0, 3.0, 4L).equals(D3.DoubleLongPoint.of(1.0, 2.0, 3.0, 4L)));
            assertTrue(D3.DoubleDoublePoint.of(1.0, 2.0, 3.0, 4.0).equals(D3.DoubleDoublePoint.of(1.0, 2.0, 3.0, 4.0)));
            assertTrue(D3.DoubleObjPoint.of(1.0, 2.0, 3.0, "4").equals(D3.DoubleObjPoint.of(1.0, 2.0, 3.0, "4")));
        }

        @Test
        void xyz_classAccessibility() {
            assertFalse(D3.class == null);

            D3.IntIntPoint point = D3.IntIntPoint.of(1, 2, 3, 4);
            assertEquals(1, point.x());
            assertEquals(2, point.y());
            assertEquals(3, point.z());
            assertEquals(4, point.value());
        }

        @Test
        void xyz_differentPointTypesNotEqual() {
            D3.IntIntPoint intPoint = D3.IntIntPoint.of(1, 2, 3, 4);
            D3.LongLongPoint longPoint = D3.LongLongPoint.of(1L, 2L, 3L, 4L);

            assertFalse(intPoint.equals(longPoint));
            assertFalse(longPoint.equals(intPoint));
        }

        @Test
        void xyz_edgeCases() {
            D3.ByteBytePoint minBytePoint = D3.ByteBytePoint.of(Byte.MIN_VALUE, Byte.MAX_VALUE, (byte) 0, (byte) 0);
            assertEquals(Byte.MIN_VALUE, minBytePoint.x());
            assertEquals(Byte.MAX_VALUE, minBytePoint.y());
            assertEquals(0, minBytePoint.z());
            assertEquals(0, minBytePoint.value());

            D3.IntIntPoint maxIntPoint = D3.IntIntPoint.of(Integer.MAX_VALUE, Integer.MIN_VALUE, 0, 0);
            assertEquals(Integer.MAX_VALUE, maxIntPoint.x());
            assertEquals(Integer.MIN_VALUE, maxIntPoint.y());
            assertEquals(0, maxIntPoint.z());
            assertEquals(0, maxIntPoint.value());

            D3.LongLongPoint maxLongPoint = D3.LongLongPoint.of(Long.MAX_VALUE, Long.MIN_VALUE, 0L, 0L);
            assertEquals(Long.MAX_VALUE, maxLongPoint.x());
            assertEquals(Long.MIN_VALUE, maxLongPoint.y());
            assertEquals(0L, maxLongPoint.z());
            assertEquals(0L, maxLongPoint.value());

            D3.DoubleDoublePoint specialDoublePoint = D3.DoubleDoublePoint.of(Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, 0.0, Double.NaN);
            assertEquals(Double.POSITIVE_INFINITY, specialDoublePoint.x(), 0.0);
            assertEquals(Double.NEGATIVE_INFINITY, specialDoublePoint.y(), 0.0);
            assertEquals(0.0, specialDoublePoint.z(), 0.0);
            assertTrue(Double.isNaN(specialDoublePoint.value()));
        }

        @Test
        void xyz_mixedTypePoints() {
            D3.ByteLongPoint byteLong = D3.ByteLongPoint.of((byte) 1, (byte) 2, (byte) 3, 1000L);
            D3.IntDoublePoint intDouble = D3.IntDoublePoint.of(10, 20, 30, 40.5);
            D3.LongIntPoint longInt = D3.LongIntPoint.of(100L, 200L, 300L, 400);

            assertEquals(1, byteLong.x());
            assertEquals(2, byteLong.y());
            assertEquals(3, byteLong.z());
            assertEquals(1000L, byteLong.value());

            assertEquals(10, intDouble.x());
            assertEquals(20, intDouble.y());
            assertEquals(30, intDouble.z());
            assertEquals(40.5, intDouble.value(), 0.001);

            assertEquals(100L, longInt.x());
            assertEquals(200L, longInt.y());
            assertEquals(300L, longInt.z());
            assertEquals(400, longInt.value());
        }
    }

    @Nested
    class ObjectPayloadTests {

        @Test
        void equalityUsesRecordClassAndPayloadRegardlessOfGenericArgument() {
            final D2.IntObjPoint<Number> number = D2.IntObjPoint.of(3, 4, 7);
            final D2.IntObjPoint<Integer> integer = D2.IntObjPoint.of(3, 4, 7);

            assertEquals(number, integer);
            assertEquals(number.hashCode(), integer.hashCode());
            assertNotEquals(number, D2.IntIntPoint.of(3, 4, 7));
            assertNotEquals(number, D2.IntObjPoint.<Number> of(3, 4, 7L));
        }

        @Test
        void arrayPayloadsUseReferenceEquality() {
            final int[] payload = { 1, 2 };
            final D2.IntObjPoint<int[]> point2d = D2.IntObjPoint.of(3, 4, payload);
            final D3.IntObjPoint<int[]> point3d = D3.IntObjPoint.of(3, 4, 5, payload);

            assertSame(payload, point2d.value());
            assertSame(payload, point3d.value());
            assertEquals(point2d, D2.IntObjPoint.of(3, 4, payload));
            assertEquals(point3d, D3.IntObjPoint.of(3, 4, 5, payload));
            assertNotEquals(point2d, D2.IntObjPoint.of(3, 4, payload.clone()));
            assertNotEquals(point3d, D3.IntObjPoint.of(3, 4, 5, payload.clone()));

            final int hash2d = point2d.hashCode();
            final int hash3d = point3d.hashCode();
            payload[0] = 9;
            assertEquals(9, point2d.value()[0]);
            assertEquals(9, point3d.value()[0]);
            assertEquals(hash2d, point2d.hashCode());
            assertEquals(hash3d, point3d.hashCode());
        }

        @Test
        void byteObjPoint_complexObject() {
            java.util.List<String> list = java.util.Arrays.asList("a", "b", "c");
            D2.ByteObjPoint<java.util.List<String>> point = D2.ByteObjPoint.of((byte) 5, (byte) 10, list);

            assertEquals(5, point.x());
            assertEquals(10, point.y());
            assertEquals(list, point.value());
        }

        @Test
        void longObjPoint_complexGeneric() {
            java.util.Map<String, Integer> map = new java.util.HashMap<>();
            map.put("key", 42);
            D2.LongObjPoint<java.util.Map<String, Integer>> point = D2.LongObjPoint.of(10L, 20L, map);

            assertEquals(10L, point.x());
            assertEquals(20L, point.y());
            assertEquals(map, point.value());
        }

        @Test
        void mutablePayloadContentsAffectEqualityAndHashCode() {
            final java.util.List<Integer> payload = new java.util.ArrayList<>(java.util.List.of(1));
            final D2.IntObjPoint<java.util.List<Integer>> point2d = D2.IntObjPoint.of(3, 4, payload);
            final D3.IntObjPoint<java.util.List<Integer>> point3d = D3.IntObjPoint.of(3, 4, 5, payload);
            final D2.IntObjPoint<java.util.List<Integer>> original2d = D2.IntObjPoint.of(3, 4, java.util.List.of(1));
            final D3.IntObjPoint<java.util.List<Integer>> original3d = D3.IntObjPoint.of(3, 4, 5, java.util.List.of(1));

            assertEquals(original2d, point2d);
            assertEquals(original3d, point3d);
            payload.set(0, 2);

            assertSame(payload, point2d.value());
            assertSame(payload, point3d.value());
            assertNotEquals(original2d, point2d);
            assertNotEquals(original3d, point3d);
            assertEquals(D2.IntObjPoint.of(3, 4, java.util.List.of(2)), point2d);
            assertEquals(D3.IntObjPoint.of(3, 4, 5, java.util.List.of(2)), point3d);
            assertEquals(D2.IntObjPoint.of(3, 4, java.util.List.of(2)).hashCode(), point2d.hashCode());
            assertEquals(D3.IntObjPoint.of(3, 4, 5, java.util.List.of(2)).hashCode(), point3d.hashCode());
        }

        @Test
        void objPoint_complexObject() {
            java.util.List<Integer> list = java.util.Arrays.asList(1, 2, 3);
            D2.IntObjPoint<java.util.List<Integer>> point = D2.IntObjPoint.of(10, 20, list);

            assertEquals(10, point.x());
            assertEquals(20, point.y());
            assertEquals(list, point.value());
        }

        @Test
        void objPoint_withCustomObject() {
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

        @Test
        void objPoint_withNestedCollection() {
            java.util.List<java.util.List<Integer>> nested = new java.util.ArrayList<>();
            nested.add(java.util.Arrays.asList(1, 2, 3));
            nested.add(java.util.Arrays.asList(4, 5, 6));

            D2.DoubleObjPoint<java.util.List<java.util.List<Integer>>> point = D2.DoubleObjPoint.of(1.5, 2.5, nested);

            assertEquals(1.5, point.x(), 0.001);
            assertEquals(2.5, point.y(), 0.001);
            assertEquals(nested, point.value());
        }

        @Test
        void primitivePointRecordsImplementImmutableAndObjectPointAccessorsCarryMayReturnNull() throws NoSuchMethodException {
            int primitiveRecords = 0;
            int objectRecords = 0;

            for (final Class<?> namespace : new Class<?>[] { D2.class, D3.class }) {
                for (final Class<?> nested : namespace.getDeclaredClasses()) {
                    if (!nested.isRecord()) {
                        continue;
                    }

                    if (nested.getSimpleName().endsWith("ObjPoint")) {
                        objectRecords++;
                        assertFalse(Immutable.class.isAssignableFrom(nested), () -> nested.getName() + " should not implement Immutable");
                        assertTrue(nested.getMethod("value").isAnnotationPresent(com.landawn.abacus.annotation.MayReturnNull.class),
                                () -> nested.getName() + ".value() should be annotated with @MayReturnNull");
                    } else {
                        primitiveRecords++;
                        assertTrue(Immutable.class.isAssignableFrom(nested), () -> nested.getName() + " should implement Immutable");
                    }
                }
            }

            assertEquals(32, primitiveRecords);
            assertEquals(8, objectRecords);
        }
    }

    @Nested
    class PointHashTests {

        @Test
        void signedGridsWithConstantPayloadsSpreadAcrossHashes() {
            assertGridDistribution(64, 1, (x, y, z) -> D2.ByteBytePoint.of((byte) x, (byte) y, (byte) 7));
            assertGridDistribution(64, 1, (x, y, z) -> D2.IntIntPoint.of(x, y, 7));
            assertGridDistribution(64, 1, (x, y, z) -> D2.LongLongPoint.of(x, y, 7));
            assertGridDistribution(64, 1, (x, y, z) -> D2.DoubleObjPoint.of(x, y, null));

            assertGridDistribution(40, 40, (x, y, z) -> D3.ByteDoublePoint.of((byte) x, (byte) y, (byte) z, Double.NaN));
            assertGridDistribution(40, 40, (x, y, z) -> D3.IntObjPoint.of(x, y, z, "same"));
            assertGridDistribution(40, 40, (x, y, z) -> D3.LongIntPoint.of(x, y, z, 7));
            assertGridDistribution(40, 40, (x, y, z) -> D3.DoubleDoublePoint.of(x, y, z, -0.0));
        }

        @ParameterizedTest
        @ValueSource(ints = { 16, 17, 23, 24, 26 })
        void highCoordinateBitsDistinguishGridsWithLargePowerOfTwoStrides(final int shift) {
            assertGridDistribution(64, 1, (x, y, z) -> D2.IntIntPoint.of(x << shift, y << shift, 1));
            assertGridDistribution(40, 40, (x, y, z) -> D3.IntIntPoint.of(x << shift, y << shift, z << shift, 1));
        }

        @Test
        void highLongCoordinateBitsSurviveBothMixingSteps() {
            assertGridDistribution(64, 1, (x, y, z) -> D2.LongObjPoint.of((long) x << 48, (long) y << 48, null));
            // The first mixing step cancels the lower copy of each coordinate for this stride.
            // Folding after only that step would leave just 256 distinct hashes.
            final long stride = (1L << 56) + (1L << 23);
            assertGridDistribution(64, 1, (x, y, z) -> D2.LongIntPoint.of((x + 32) * stride, (y + 32) * stride, 1));
        }

        @Test
        void matchingCoordinateHalvesDoNotCancelWhenFolded() {
            // Each coordinate repeats the same 16 bits. Folding them directly leaves
            // only the high byte populated, even after multiplying by the axis primes.
            final int stride = 0x0100_0100;
            assertGridDistribution(64, 1, (x, y, z) -> D2.IntIntPoint.of((x + 32) * stride, (y + 32) * stride, 1));
            assertGridDistribution(40, 40, (x, y, z) -> D3.IntIntPoint.of((x + 20) * stride, (y + 20) * stride, (z + 20) * stride, 1));
        }

        @Test
        void repeatedWordsInLongPayloadsDoNotCancelAtAFixedLocation() {
            // Long.hashCode alone XORs the two copies of each identifier to zero.
            assertGridDistribution(64, 1, (x, y, z) -> {
                final long id = (x + 32) * 64L + y + 32;
                return D2.IntLongPoint.of(0, 0, (id << 32) | id);
            });
        }

        @Test
        void matchingFieldsSpaced33BitsApartSpreadAcrossPayloadBuckets() {
            // After a single mixing step only the top 12 bits vary. At a fixed location
            // these 4096 keys would occupy just 256 of 8192 directly indexed buckets.
            final long stride = (1L << 52) + (1L << 19);
            assertGridDistribution(64, 1, (x, y, z) -> D2.IntLongPoint.of(0, 0, ((x + 32) * 64L + y + 32) * stride));

            // Restrict the exponent field to 0..1023 so all readings are finite.
            assertGridDistribution(32, 1, (x, y, z) -> {
                final long bits = ((x + 16) * 32L + y + 16) * stride;
                return D3.LongDoublePoint.of(0, 0, 0, Double.longBitsToDouble(bits));
            });
        }

        @Test
        void wholeNumberDoubleReadingsAtAFixedLocationSpreadAcrossBuckets() {
            // Integral readings have many trailing zero bits in the significand.
            assertGridDistribution(64, 1, (x, y, z) -> D3.LongDoublePoint.of(0, 0, 0, 64 * x + y));
        }

        @Test
        void equalNaNsAndNullPayloadsProduceEqualKeys() {
            final double nan = Double.longBitsToDouble(0xfff8_0000_0000_0012L);
            final HashSet<Record> keys = new HashSet<>();
            keys.add(D2.DoubleObjPoint.of(nan, nan, null));
            keys.add(D3.DoubleObjPoint.of(0.0, nan, nan, null));

            assertTrue(keys.contains(D2.DoubleObjPoint.of(Double.NaN, Double.NaN, null)));
            assertTrue(keys.contains(D3.DoubleObjPoint.of(0.0, Double.NaN, Double.NaN, null)));
            assertFalse(keys.contains(D3.DoubleObjPoint.of(-0.0, Double.NaN, Double.NaN, null)));
        }

        @FunctionalInterface
        private interface GridPoint {
            Record at(int x, int y, int z);
        }

        private static void assertGridDistribution(final int width, final int depth, final GridPoint factory) {
            final int size = width * width * depth;
            final HashSet<Integer> hashes = HashSet.newHashSet(size);
            // Use a power-of-two table with room for at least twice the grid size.
            final int mask = (Integer.highestOneBit(size - 1) << 2) - 1;
            final BitSet lowBytes = new BitSet(256);
            final BitSet direct = new BitSet();
            final BitSet spread = new BitSet();

            for (int x = 0; x < width; x++) {
                for (int y = 0; y < width; y++) {
                    for (int z = 0; z < depth; z++) {
                        final int hash = factory.at(x - width / 2, y - width / 2, z - depth / 2).hashCode();
                        hashes.add(hash);
                        lowBytes.set(hash & 0xff);
                        direct.set(hash & mask);
                        spread.set((hash ^ (hash >>> 16)) & mask);
                    }
                }
            }

            // Allow ordinary collisions while catching systematic ones along grid diagonals.
            assertTrue(hashes.size() > size * 0.95, () -> factory.at(0, 0, 0).getClass() + " produced only " + hashes.size() + " hashes");
            // Distinct hashes can still share all their low bits. With this table size,
            // uniform hashes would occupy about 79 buckets per 100 keys. Allow some variation.
            assertTrue(lowBytes.cardinality() >= 192, () -> "Only " + lowBytes.cardinality() + " distinct low bytes");
            assertTrue(direct.cardinality() > size * 0.60, () -> "Only " + direct.cardinality() + " buckets with direct indexing");
            assertTrue(spread.cardinality() > size * 0.60, () -> "Only " + spread.cardinality() + " buckets after HashMap spreading");
        }
    }

    @Nested
    class FloatingPointEqualityTests {

        @Test
        void longCoordinatesPreserveAdjacentIdentifiersBeyondDoublePrecision() {
            final long x = 1L << 53;

            assertEquals(D2.DoubleIntPoint.of(x, 0, 7), D2.DoubleIntPoint.of(x + 1, 0, 7));
            assertNotEquals(D2.LongIntPoint.of(x, 0, 7), D2.LongIntPoint.of(x + 1, 0, 7));
            assertEquals(D3.DoubleIntPoint.of(0, 0, -x, 7), D3.DoubleIntPoint.of(0, 0, -x - 1, 7));
            assertNotEquals(D3.LongIntPoint.of(0, 0, -x, 7), D3.LongIntPoint.of(0, 0, -x - 1, 7));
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

        @Test
        void infinitiesCompareByValue() {
            assertEquals(DoubleDoublePoint.of(Double.POSITIVE_INFINITY, 0.0, 1.0), DoubleDoublePoint.of(Double.POSITIVE_INFINITY, 0.0, 1.0));
            assertNotEquals(DoubleDoublePoint.of(Double.POSITIVE_INFINITY, 0.0, 1.0), DoubleDoublePoint.of(Double.NEGATIVE_INFINITY, 0.0, 1.0));
        }

        @Test
        void nanEqualsNaN() {
            // the documented half of the Double.compare rule
            assertEquals(DoubleDoublePoint.of(Double.NaN, 0.0, 1.0), DoubleDoublePoint.of(Double.NaN, 0.0, 1.0));
            assertEquals(DoubleDoublePoint.of(Double.NaN, 0.0, 1.0).hashCode(), DoubleDoublePoint.of(Double.NaN, 0.0, 1.0).hashCode());
        }

        @Test
        void nanKeyIsRecoverable() {
            final java.util.Map<DoubleDoublePoint, String> map = new java.util.HashMap<>();
            map.put(DoubleDoublePoint.of(Double.NaN, Double.NaN, Double.NaN), "nan");

            assertEquals("nan", map.get(DoubleDoublePoint.of(Double.NaN, Double.NaN, Double.NaN)));
        }

        @Test
        void negativeZeroKeyIsNotFoundByPositiveZeroKey() {
            final java.util.Map<DoubleDoublePoint, String> map = new java.util.HashMap<>();
            map.put(DoubleDoublePoint.of(0.0, 0.0, 1.0), "origin");

            assertNull(map.get(DoubleDoublePoint.of(-0.0, 0.0, 1.0)));
            assertEquals("origin", map.get(DoubleDoublePoint.of(0.0, 0.0, 1.0)));
        }

        @Test
        void positiveZeroDoesNotEqualNegativeZero() {
            // record equality on double components uses Double.compare, which orders -0.0 below 0.0
            final DoubleDoublePoint p = DoubleDoublePoint.of(0.0, 0.0, 1.0);
            final DoubleDoublePoint q = DoubleDoublePoint.of(-0.0, 0.0, 1.0);

            assertNotEquals(p, q);
            assertDistinctKeys(p, q);
        }

        @Test
        void signedZeroInValueComponentAlsoSplits() {
            assertNotEquals(DoubleDoublePoint.of(1.0, 2.0, 0.0), DoubleDoublePoint.of(1.0, 2.0, -0.0));
        }
    }
}
