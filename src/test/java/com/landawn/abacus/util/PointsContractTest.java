package com.landawn.abacus.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.BitSet;
import java.util.HashSet;
import java.util.stream.Stream;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import com.landawn.abacus.util.Points.D2;
import com.landawn.abacus.util.Points.D3;

class PointsContractTest {

    private static Stream<Record> samplePoints(String payload) {
        return Stream.of(D2.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 3), D2.ByteIntPoint.of((byte) 1, (byte) 2, 3),
                D2.ByteLongPoint.of((byte) 1, (byte) 2, 3L), D2.ByteDoublePoint.of((byte) 1, (byte) 2, 3.0), D2.ByteObjPoint.of((byte) 1, (byte) 2, payload),
                D2.IntBytePoint.of(1, 2, (byte) 3), D2.IntIntPoint.of(1, 2, 3), D2.IntLongPoint.of(1, 2, 3L), D2.IntDoublePoint.of(1, 2, 3.0),
                D2.IntObjPoint.of(1, 2, payload), D2.LongBytePoint.of(1L, 2L, (byte) 3), D2.LongIntPoint.of(1L, 2L, 3), D2.LongLongPoint.of(1L, 2L, 3L),
                D2.LongDoublePoint.of(1L, 2L, 3.0), D2.LongObjPoint.of(1L, 2L, payload), D2.DoubleBytePoint.of(1.0, 2.0, (byte) 3),
                D2.DoubleIntPoint.of(1.0, 2.0, 3), D2.DoubleLongPoint.of(1.0, 2.0, 3L), D2.DoubleDoublePoint.of(1.0, 2.0, 3.0),
                D2.DoubleObjPoint.of(1.0, 2.0, payload));
    }

    @Nested
    class FactoryTests {

        @ParameterizedTest
        @MethodSource("twoDimensionalPoints")
        void everyTwoDimensionalFactoryReturnsARecord(Record point) {
            assertNotNull(point);
        }

        private static Stream<Record> twoDimensionalPoints() {
            return samplePoints("test");
        }

        @Test
        void twoDimensionalFactoriesPreserveIntegerLimitsInfinitiesAndNaN() {
            D2.ByteBytePoint minBytePoint = D2.ByteBytePoint.of(Byte.MIN_VALUE, Byte.MAX_VALUE, (byte) 0);
            assertEquals(Byte.MIN_VALUE, minBytePoint.x());
            assertEquals(Byte.MAX_VALUE, minBytePoint.y());
            assertEquals(0, minBytePoint.value());

            D2.IntIntPoint maxIntPoint = D2.IntIntPoint.of(Integer.MAX_VALUE, Integer.MIN_VALUE, 0);
            assertEquals(Integer.MAX_VALUE, maxIntPoint.x());
            assertEquals(Integer.MIN_VALUE, maxIntPoint.y());
            assertEquals(0, maxIntPoint.value());

            D2.LongLongPoint maxLongPoint = D2.LongLongPoint.of(Long.MAX_VALUE, Long.MIN_VALUE, 0L);
            assertEquals(Long.MAX_VALUE, maxLongPoint.x());
            assertEquals(Long.MIN_VALUE, maxLongPoint.y());
            assertEquals(0L, maxLongPoint.value());

            D2.DoubleDoublePoint specialDoublePoint = D2.DoubleDoublePoint.of(Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.NaN);
            assertEquals(Double.POSITIVE_INFINITY, specialDoublePoint.x(), 0.0);
            assertEquals(Double.NEGATIVE_INFINITY, specialDoublePoint.y(), 0.0);
            assertTrue(Double.isNaN(specialDoublePoint.value()));
        }

        @Test
        void twoDimensionalFactoriesPreserveMixedCoordinateAndPayloadTypes() {
            D2.ByteLongPoint byteLong = D2.ByteLongPoint.of((byte) 1, (byte) 2, 1000L);
            D2.IntDoublePoint intDouble = D2.IntDoublePoint.of(10, 20, 30.5);
            D2.LongIntPoint longInt = D2.LongIntPoint.of(100L, 200L, 300);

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
        void threeDimensionalFactoriesPreserveIntegerLimitsInfinitiesAndNaN() {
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
        void threeDimensionalFactoriesPreserveMixedCoordinateAndPayloadTypes() {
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
    class RecordEqualityTests {

        @ParameterizedTest
        @MethodSource("twoDimensionalPoints")
        void eachPointEqualsItself(Record point) {
            assertTrue(point.equals(point));
        }

        private static Stream<Record> twoDimensionalPoints() {
            return samplePoints("3");
        }

        @ParameterizedTest
        @MethodSource("threeDimensionalPairs")
        void separateRecordsWithMatchingComponentsCompareEqual(Record first, Record second) {
            assertTrue(first.equals(second));
        }

        private static Stream<Arguments> threeDimensionalPairs() {
            return Stream.of(
                    Arguments.of(D3.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 3, (byte) 4), D3.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 3, (byte) 4)),
                    Arguments.of(D3.ByteIntPoint.of((byte) 1, (byte) 2, (byte) 3, 4), D3.ByteIntPoint.of((byte) 1, (byte) 2, (byte) 3, 4)),
                    Arguments.of(D3.ByteLongPoint.of((byte) 1, (byte) 2, (byte) 3, 4L), D3.ByteLongPoint.of((byte) 1, (byte) 2, (byte) 3, 4L)),
                    Arguments.of(D3.ByteDoublePoint.of((byte) 1, (byte) 2, (byte) 3, 4.0), D3.ByteDoublePoint.of((byte) 1, (byte) 2, (byte) 3, 4.0)),
                    Arguments.of(D3.ByteObjPoint.of((byte) 1, (byte) 2, (byte) 3, "4"), D3.ByteObjPoint.of((byte) 1, (byte) 2, (byte) 3, "4")),
                    Arguments.of(D3.IntBytePoint.of(1, 2, 3, (byte) 4), D3.IntBytePoint.of(1, 2, 3, (byte) 4)),
                    Arguments.of(D3.IntIntPoint.of(1, 2, 3, 4), D3.IntIntPoint.of(1, 2, 3, 4)),
                    Arguments.of(D3.IntLongPoint.of(1, 2, 3, 4L), D3.IntLongPoint.of(1, 2, 3, 4L)),
                    Arguments.of(D3.IntDoublePoint.of(1, 2, 3, 4.0), D3.IntDoublePoint.of(1, 2, 3, 4.0)),
                    Arguments.of(D3.IntObjPoint.of(1, 2, 3, "4"), D3.IntObjPoint.of(1, 2, 3, "4")),
                    Arguments.of(D3.LongBytePoint.of(1L, 2L, 3L, (byte) 4), D3.LongBytePoint.of(1L, 2L, 3L, (byte) 4)),
                    Arguments.of(D3.LongIntPoint.of(1L, 2L, 3L, 4), D3.LongIntPoint.of(1L, 2L, 3L, 4)),
                    Arguments.of(D3.LongLongPoint.of(1L, 2L, 3L, 4L), D3.LongLongPoint.of(1L, 2L, 3L, 4L)),
                    Arguments.of(D3.LongDoublePoint.of(1L, 2L, 3L, 4.0), D3.LongDoublePoint.of(1L, 2L, 3L, 4.0)),
                    Arguments.of(D3.LongObjPoint.of(1L, 2L, 3L, "4"), D3.LongObjPoint.of(1L, 2L, 3L, "4")),
                    Arguments.of(D3.DoubleBytePoint.of(1.0, 2.0, 3.0, (byte) 4), D3.DoubleBytePoint.of(1.0, 2.0, 3.0, (byte) 4)),
                    Arguments.of(D3.DoubleIntPoint.of(1.0, 2.0, 3.0, 4), D3.DoubleIntPoint.of(1.0, 2.0, 3.0, 4)),
                    Arguments.of(D3.DoubleLongPoint.of(1.0, 2.0, 3.0, 4L), D3.DoubleLongPoint.of(1.0, 2.0, 3.0, 4L)),
                    Arguments.of(D3.DoubleDoublePoint.of(1.0, 2.0, 3.0, 4.0), D3.DoubleDoublePoint.of(1.0, 2.0, 3.0, 4.0)),
                    Arguments.of(D3.DoubleObjPoint.of(1.0, 2.0, 3.0, "4"), D3.DoubleObjPoint.of(1.0, 2.0, 3.0, "4")));
        }

        @ParameterizedTest
        @MethodSource("pointsWithPrimitiveAndObjectPayloads")
        void pointsNeverEqualNull(Record point) {
            assertFalse(point.equals(null));
        }

        private static Stream<Record> pointsWithPrimitiveAndObjectPayloads() {
            return Stream.of(D2.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 3), D2.IntIntPoint.of(1, 2, 3), D2.LongLongPoint.of(1L, 2L, 3L),
                    D2.DoubleDoublePoint.of(1.0, 2.0, 3.0), D2.ByteObjPoint.of((byte) 1, (byte) 2, "test"), D2.IntObjPoint.of(1, 2, "test"),
                    D2.LongObjPoint.of(1L, 2L, "test"), D2.DoubleObjPoint.of(1.0, 2.0, "test"), D3.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 3, (byte) 4),
                    D3.IntIntPoint.of(1, 2, 3, 4), D3.LongLongPoint.of(1L, 2L, 3L, 4L), D3.DoubleDoublePoint.of(1.0, 2.0, 3.0, 4.0),
                    D3.ByteObjPoint.of((byte) 1, (byte) 2, (byte) 3, "test"), D3.IntObjPoint.of(1, 2, 3, "test"), D3.LongObjPoint.of(1L, 2L, 3L, "test"),
                    D3.DoubleObjPoint.of(1.0, 2.0, 3.0, "test"));
        }

        @Test
        void byteAndIntPayloadsUseDistinctRecordTypes() {
            D2.ByteIntPoint point = D2.ByteIntPoint.of((byte) 1, (byte) 2, 3);
            D2.ByteBytePoint other = D2.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 3);

            assertFalse(point.equals(other));
        }

        @Test
        void byteAndIntCoordinatesUseDistinctObjectPointTypes() {
            D2.ByteObjPoint<String> bytePoint = D2.ByteObjPoint.of((byte) 10, (byte) 20, "test");
            D2.IntObjPoint<String> intPoint = D2.IntObjPoint.of(10, 20, "test");

            assertFalse(bytePoint.equals(intPoint));
            assertFalse(intPoint.equals(bytePoint));
        }

        @Test
        void intAndByteCoordinatesPreventEqualityInBothDirections() {
            D2.IntIntPoint intPoint = D2.IntIntPoint.of(10, 20, 30);
            D2.ByteBytePoint bytePoint = D2.ByteBytePoint.of((byte) 10, (byte) 20, (byte) 30);

            assertFalse(intPoint.equals(bytePoint));
            assertFalse(bytePoint.equals(intPoint));
        }

        @Test
        void matchingSmallIntegersDoNotEqualLongComponents() {
            D2.IntIntPoint intPoint = D2.IntIntPoint.of(1, 2, 3);
            D2.LongLongPoint longPoint = D2.LongLongPoint.of(1L, 2L, 3L);

            assertFalse(intPoint.equals(longPoint));
            assertFalse(longPoint.equals(intPoint));
        }

        @Test
        void intAndLongCoordinatesPreventEqualityInBothDirections() {
            D2.IntIntPoint intPoint = D2.IntIntPoint.of(10, 20, 30);
            D2.LongLongPoint longPoint = D2.LongLongPoint.of(10L, 20L, 30L);

            assertFalse(intPoint.equals(longPoint));
            assertFalse(longPoint.equals(intPoint));
        }

        @Test
        void intRecordsRejectLongPointsWithMatchingValues() {
            D2.IntIntPoint intPoint = D2.IntIntPoint.of(10, 20, 30);
            D2.LongLongPoint longPoint = D2.LongLongPoint.of(10L, 20L, 30L);

            assertFalse(intPoint.equals(longPoint));
        }

        @Test
        void integerAndDoubleCoordinatesPreventEqualityInBothDirections() {
            D2.DoubleDoublePoint doublePoint = D2.DoubleDoublePoint.of(10.0, 20.0, 30.0);
            D2.IntIntPoint intPoint = D2.IntIntPoint.of(10, 20, 30);

            assertFalse(doublePoint.equals(intPoint));
            assertFalse(intPoint.equals(doublePoint));
        }

        @Test
        void recordTypesWithMatchingCoordinatesAndPayloadsRemainDistinct() {
            D2.IntIntPoint intPoint = D2.IntIntPoint.of(10, 20, 100);
            D2.LongLongPoint longPoint = D2.LongLongPoint.of(10L, 20L, 100L);
            D2.DoubleDoublePoint doublePoint = D2.DoubleDoublePoint.of(10.0, 20.0, 100.0);

            assertFalse(intPoint.equals(longPoint));
            assertFalse(intPoint.equals(doublePoint));
            assertFalse(longPoint.equals(doublePoint));
        }

        @Test
        void matchingIntAndLongPointsCompareUnequalInBothDirections() {
            D3.IntIntPoint intPoint = D3.IntIntPoint.of(1, 2, 3, 4);
            D3.LongLongPoint longPoint = D3.LongLongPoint.of(1L, 2L, 3L, 4L);

            assertFalse(intPoint.equals(longPoint));
            assertFalse(longPoint.equals(intPoint));
        }

        @Test
        void longCoordinatesPreserveAdjacentIdentifiersBeyondDoublePrecision() {
            final long x = 1L << 53;

            assertEquals(D2.DoubleIntPoint.of(x, 0, 7), D2.DoubleIntPoint.of(x + 1, 0, 7));
            assertNotEquals(D2.LongIntPoint.of(x, 0, 7), D2.LongIntPoint.of(x + 1, 0, 7));
            assertEquals(D3.DoubleIntPoint.of(0, 0, -x, 7), D3.DoubleIntPoint.of(0, 0, -x - 1, 7));
            assertNotEquals(D3.LongIntPoint.of(0, 0, -x, 7), D3.LongIntPoint.of(0, 0, -x - 1, 7));
        }
    }

    @Nested
    class ObjectPayloadTests {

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
    }

    @Nested
    class HashDistributionTests {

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
    class RecordFormattingTests {

        @Test
        void recordFormattingIncludesCoordinatesAndPayload() {
            D2.IntIntPoint intPoint = D2.IntIntPoint.of(1, 2, 3);
            D2.DoubleDoublePoint doublePoint = D2.DoubleDoublePoint.of(1.1, 2.2, 3.3);
            D2.IntObjPoint<String> objPoint = D2.IntObjPoint.of(1, 2, "test");

            assertEquals("IntIntPoint[x=1, y=2, value=3]", intPoint.toString());
            assertTrue(doublePoint.toString().contains("1.1"));
            assertTrue(doublePoint.toString().contains("2.2"));
            assertTrue(doublePoint.toString().contains("3.3"));
            assertEquals("IntObjPoint[x=1, y=2, value=test]", objPoint.toString());
        }
    }
}
