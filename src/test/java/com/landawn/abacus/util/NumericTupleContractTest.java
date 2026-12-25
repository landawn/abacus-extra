package com.landawn.abacus.util;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Random;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class NumericTupleContractTest {

    @Nested
    class AggregateTests {

        @ParameterizedTest(name = "arity {0}")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void intAggregatesPreserveExactTotalsAndOverflowAcrossEveryArity(final int arity) {
            final Random random = new Random(0x1A663E6AL + arity);

            for (int iteration = 0; iteration < 100; iteration++) {
                final int[] values = new int[arity];

                for (int i = 0; i < arity; i++) {
                    values[i] = iteration == 0 ? Integer.MIN_VALUE : iteration == 1 ? Integer.MAX_VALUE : random.nextInt();
                }

                checkIntAggregates(values);
            }
        }

        @Test
        void intAggregatesHandleCancellingOverflow() {
            checkIntAggregates(new int[] { Integer.MAX_VALUE, Integer.MAX_VALUE, -Integer.MAX_VALUE });
            checkIntAggregates(new int[] { Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE });
            checkIntAggregates(new int[] { Integer.MAX_VALUE, 1, -Integer.MAX_VALUE, -1 });
        }

        @ParameterizedTest(name = "arity {0}")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        @SuppressWarnings("deprecation")
        void longAggregatesPreserveExtremaAndModularOverflowAcrossEveryArity(final int arity) {
            final Random random = new Random(0x10A66E6AL + arity);

            for (int iteration = 0; iteration < 100; iteration++) {
                final long[] values = new long[arity];
                BigInteger exact = BigInteger.ZERO;

                for (int i = 0; i < arity; i++) {
                    values[i] = iteration == 0 ? Long.MIN_VALUE : iteration == 1 ? Long.MAX_VALUE : random.nextLong();
                    exact = exact.add(BigInteger.valueOf(values[i]));
                }

                final LongTuple<?> tuple = LongTuple.from(values);
                assertEquals(Arrays.stream(values).min().orElseThrow(), tuple.min());
                assertEquals(Arrays.stream(values).max().orElseThrow(), tuple.max());
                assertEquals(exact.longValue(), tuple.sum());
                assertArrayEquals(values, tuple.toArray());
            }
        }
    }

    @Nested
    class SumTests {

        @ParameterizedTest(name = "arity {0}")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        @SuppressWarnings("deprecation")
        void intWideSumMatchesTheExactArrayTotalForAllArities(final int arity) {
            final int[] values = { Integer.MAX_VALUE, 1, -1, Integer.MIN_VALUE, 13, -7, 1000, 2, Integer.MAX_VALUE };
            final int[] prefix = Arrays.copyOf(values, arity);
            final long total = Arrays.stream(prefix).asLongStream().sum();

            assertEquals(total, IntTuple.from(prefix).sumToLong(), "arity " + arity);
            assertEquals(total, ImmutableIntArray.copyOf(prefix).sumToLong());
        }

        @Test
        void compensatedDoubleSumCanStillDependOnElementOrder() {
            assertEquals(1.0, DoubleTuple.of(1.0E16, 1.0, -1.0E16).sum());
            assertEquals(1.0, DoubleTuple.of(1.0E16, -1.0E16, 1.0).sum());
            // The exact total 1e16 + 1 + 2e-16 rounds to 1e16 + 2; one order loses the tie-breaking 2e-16.
            assertEquals(1.0E16, DoubleTuple.of(1.0, 1.0E16, 1.0E-16, 1.0E-16).sum());
            assertEquals(1.0000000000000002E16, DoubleTuple.of(1.0E-16, 1.0E-16, 1.0E16, 1.0).sum());
        }

        @ParameterizedTest(name = "arity {0}")
        @ValueSource(ints = { 2, 3, 4, 5, 6, 7, 8, 9 })
        void doubleAggregationMatchesCompensationAndExactOverflowRecovery(final int arity) {
            final double[] boundaries = { Double.NEGATIVE_INFINITY, -Double.MAX_VALUE, -3.0E307, -1.0E16, -1d, -Double.MIN_VALUE, -0d, 0d, Double.MIN_VALUE, 1d,
                    1.0E16, 3.0E307, Double.MAX_VALUE, Double.POSITIVE_INFINITY, Double.NaN };
            final Random random = new Random(0xC04E3A5A7EL + arity);

            for (final double boundary : boundaries) {
                for (int position = 0; position < arity; position++) {
                    final double[] values = new double[arity];
                    Arrays.fill(values, -0d);
                    values[position] = boundary;
                    checkDoubleAggregation(values);
                }
            }

            for (int iteration = 0; iteration < 200; iteration++) {
                final double[] values = new double[arity];

                for (int i = 0; i < arity; i++) {
                    values[i] = iteration % 2 == 0 ? boundaries[random.nextInt(boundaries.length)] : Double.longBitsToDouble(random.nextLong());
                }

                checkDoubleAggregation(values);
            }
        }

        @Test
        void doubleAggregationHandlesExplicitCompensationAndOverflowCancellationCases() {
            checkDoubleAggregation(new double[] { Double.MAX_VALUE, 1d, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE });
            checkDoubleAggregation(new double[] { -3.0E307, Double.MAX_VALUE, -Double.MAX_VALUE, 3.0E307 });
            checkDoubleAggregation(new double[] { 1.0E16, 1d, 1d });
            checkDoubleAggregation(new double[] { 1.0E16, 1d, -1.0E16 });
            checkDoubleAggregation(
                    new double[] { Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE, 1d, 0x1.0p-53, Double.MIN_VALUE, 0d });
        }

        @Test
        void doubleOverflowRecoveryReturnsCorrectlyRoundedExactResults() {
            // Expected values are the exact rational sum and mean rounded once to double, computed independently of
            // the production recovery, so a wrong recovery policy fails here instead of only drifting from itself.
            assertDoubleAggregation(1.4976931348623158E308, 7.488465674311579E307, -3.0E307, Double.MAX_VALUE);
            assertDoubleAggregation(1d, 0.2d, Double.MAX_VALUE, 1d, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE);
            assertDoubleAggregation(0d, 0d, -3.0E307, Double.MAX_VALUE, -Double.MAX_VALUE, 3.0E307);
            assertDoubleAggregation(Double.POSITIVE_INFINITY, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE);
            assertDoubleAggregation(Double.POSITIVE_INFINITY, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE);
            assertDoubleAggregation(Double.NEGATIVE_INFINITY, -1.3482698511467367E308, -Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE, 1d);
            // 1 + 2^-53 is a tie that rounds down to 1; the trailing Double.MIN_VALUE breaks it upward only if every term is kept.
            assertDoubleAggregation(1.0000000000000002d, 0.12500000000000003d, Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE, 1d,
                    0x1.0p-53, Double.MIN_VALUE, 0d);
        }

        @ParameterizedTest(name = "arity {0}")
        @ValueSource(ints = { 2, 3, 4, 5, 6, 7, 8, 9 })
        @SuppressWarnings("deprecation")
        void doubleSumNonfiniteInputsAtEveryPosition(final int arity) {
            final double[] special = { Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY };

            for (int position = 0; position < arity; position++) {
                for (final double value : special) {
                    final double[] values = new double[arity];

                    for (int i = 0; i < arity; i++) {
                        values[i] = (i + 1) / 10d;
                    }

                    values[position] = value;
                    // The lone non-finite element decides the total.
                    assertEquals(Double.doubleToLongBits(value), Double.doubleToLongBits(DoubleTuple.from(values).sum()), Arrays.toString(values));
                }
            }

            final double[] oppositeInfinities = new double[arity];
            oppositeInfinities[0] = Double.POSITIVE_INFINITY;
            oppositeInfinities[arity - 1] = Double.NEGATIVE_INFINITY;
            assertTrue(Double.isNaN(DoubleTuple.from(oppositeInfinities).sum()));
        }

        @ParameterizedTest(name = "arity {0}")
        @ValueSource(ints = { 2, 3, 4, 5, 6, 7, 8, 9 })
        @SuppressWarnings("deprecation")
        void floatAndDoubleSumsKeepALoneInfinityAfterAnOpposingFiniteOverflow(final int arity) {
            // Floats cannot overflow FloatTuple's double accumulator; DoubleTuple must give the same answer although its finite elements overflow.
            // Finite elements overflowing toward the opposite sign must not turn an infinity into NaN.
            for (int position = 0; position < arity; position++) {
                for (final boolean positive : new boolean[] { true, false }) {
                    final float[] floats = new float[arity];
                    final double[] doubles = new double[arity];
                    Arrays.fill(floats, positive ? -Float.MAX_VALUE : Float.MAX_VALUE);
                    Arrays.fill(doubles, positive ? -Double.MAX_VALUE : Double.MAX_VALUE);
                    floats[position] = positive ? Float.POSITIVE_INFINITY : Float.NEGATIVE_INFINITY;
                    doubles[position] = positive ? Double.POSITIVE_INFINITY : Double.NEGATIVE_INFINITY;

                    assertEquals(floats[position], FloatTuple.from(floats).sum(), Arrays.toString(floats));
                    assertEquals(Double.doubleToLongBits(doubles[position]), Double.doubleToLongBits(DoubleTuple.from(doubles).sum()),
                            Arrays.toString(doubles));
                }

                // NaN combined with overflowing finites must still produce NaN.
                final double[] nanWithOverflow = new double[arity];
                Arrays.fill(nanWithOverflow, Double.MAX_VALUE);
                nanWithOverflow[position] = Double.NaN;
                assertTrue(Double.isNaN(DoubleTuple.from(nanWithOverflow).sum()), Arrays.toString(nanWithOverflow));
            }
        }

        @ParameterizedTest(name = "arity {0}")
        @ValueSource(ints = { 4, 5, 6, 7, 8, 9 })
        @SuppressWarnings("deprecation")
        void doubleSumRecomputesTheExactTotalWhenOnlyTheCompensationOverflows(final int arity) {
            for (final double sign : new double[] { 1d, -1d }) {
                final double[] values = new double[arity];
                values[0] = -sign * 3.0E307;
                values[1] = sign * Double.MAX_VALUE;
                values[2] = -sign * Double.MAX_VALUE;
                values[3] = sign * 3.0E307;

                assertEquals(0d, DoubleTuple.from(values).sum(), "arity " + arity + ", sign " + sign);
            }
        }

        @Test
        @SuppressWarnings("deprecation")
        void doubleSumRetainsExactFiniteFallbackAndOrdinaryCompensation() {
            final double[][] cases = { { -3.0E307, Double.MAX_VALUE }, { Double.MAX_VALUE, Double.MAX_VALUE }, { -Double.MAX_VALUE, -Double.MAX_VALUE },
                    { Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE }, { Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE },
                    { -Double.MAX_VALUE, -Double.MAX_VALUE, Double.MAX_VALUE } };

            for (final double[] values : cases) {
                BigDecimal exact = BigDecimal.ZERO;

                for (final double value : values) {
                    exact = exact.add(new BigDecimal(value));
                }

                assertEquals(Double.doubleToLongBits(exact.doubleValue()), Double.doubleToLongBits(DoubleTuple.from(values).sum()));
            }

            assertEquals(1.0E16 + 2d, DoubleTuple.of(1.0E16, 1d, 1d).sum());
            assertEquals(Double.doubleToRawLongBits(-0d), Double.doubleToRawLongBits(DoubleTuple.of(-0d).sum()));
            assertEquals(Double.doubleToRawLongBits(0d), Double.doubleToRawLongBits(DoubleTuple.of(-0d, -0d).sum()));
        }

        @ParameterizedTest(name = "arity {0}")
        @ValueSource(ints = { 5, 6, 7, 8, 9 })
        @SuppressWarnings("deprecation")
        void doubleSumRetainsSmallTermsWhenAnOverflowedPrefixLaterCancels(final int arity) {
            for (final double sign : new double[] { 1d, -1d }) {
                final double[] values = new double[arity];
                values[0] = sign * Double.MAX_VALUE;
                values[1] = sign;
                values[2] = sign * Double.MAX_VALUE;
                values[3] = -sign * Double.MAX_VALUE;
                values[4] = -sign * Double.MAX_VALUE;
                final DoubleTuple<?> tuple = DoubleTuple.from(values);

                assertEquals(sign, tuple.sum(), "arity " + arity + ", sign " + sign);
                assertEquals(sign / arity, tuple.average().getAsDouble());
                assertArrayEquals(values, tuple.toArray());
            }

            if (arity == 6) {
                assertEquals(0d, DoubleTuple.of(Double.MAX_VALUE, 1d, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE, -1d).sum());
            }
        }

        @Test
        void floatSumToDoublePreservesEmptyAndSignedZeroSemantics() {
            assertEquals(Double.doubleToRawLongBits(0.0d), Double.doubleToRawLongBits(FloatTuple.of().sumToDouble()));
            assertEquals(Double.doubleToRawLongBits(-0.0d), Double.doubleToRawLongBits(FloatTuple.of(-0.0f).sumToDouble()));
            assertEquals(Double.doubleToRawLongBits(0.0d), Double.doubleToRawLongBits(FloatTuple.of(-0.0f, -0.0f).sumToDouble()));
        }

        @ParameterizedTest(name = "arity {0}")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        @SuppressWarnings("deprecation")
        void floatSumToDoubleMatchesWidenedDoubleSumAcrossAllArities(final int arity) {
            final float[] pool = { Float.MAX_VALUE, -Float.MAX_VALUE, 1.0e20f, 1.0f, -1.0e20f, Float.MIN_VALUE, -0.0f, 0.0f, Float.POSITIVE_INFINITY,
                    Float.NEGATIVE_INFINITY, Float.NaN };
            final Random random = new Random(0xF10A750AL + arity);

            // Float.MAX_VALUE repeated avoids float overflow in sumToDouble().
            final float[] maxed = new float[arity];
            Arrays.fill(maxed, Float.MAX_VALUE);
            assertEquals((double) Float.MAX_VALUE * arity, FloatTuple.from(maxed).sumToDouble(), "arity " + arity);

            for (int trial = 0; trial < 40; trial++) {
                final float[] floats = new float[arity];
                final double[] doubles = new double[arity];
                for (int i = 0; i < arity; i++) {
                    floats[i] = trial % 2 == 0 ? pool[random.nextInt(pool.length)] : (random.nextFloat() - 0.5f) * 1.0e30f;
                    doubles[i] = floats[i];
                }
                final double expected = DoubleTuple.from(doubles).sum();
                final double actual = FloatTuple.from(floats).sumToDouble();
                assertEquals(Double.doubleToLongBits(expected), Double.doubleToLongBits(actual), Arrays.toString(floats));
            }
        }
    }

    @Nested
    class AverageTests {

        @ParameterizedTest(name = "arity {0}")
        @ValueSource(ints = { 2, 3, 4, 5, 6, 7, 8, 9 })
        @SuppressWarnings("deprecation")
        void doubleAveragePreservesFiniteOverflowAndOrdinaryFloatingPointSemantics(final int arity) {
            final double[] values = new double[arity];

            for (final double sign : new double[] { 1d, -1d }) {
                Arrays.fill(values, sign * Double.MAX_VALUE);
                assertEquals(sign * Double.MAX_VALUE, DoubleTuple.from(values).average().getAsDouble());
            }

            Arrays.fill(values, -0d);
            assertEquals(Double.doubleToRawLongBits(0d), Double.doubleToRawLongBits(DoubleTuple.from(values).average().getAsDouble()));

            for (final double special : new double[] { Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY }) {
                Arrays.fill(values, 1d);
                values[arity - 1] = special;
                assertEquals(special, DoubleTuple.from(values).average().getAsDouble());
            }
        }

        @Test
        void doubleAveragePreservesCompensationUnderflowSignedZeroAndOppositeInfinities() {
            assertEquals(1d / 3d, DoubleTuple.of(1.0E16, 1d, -1.0E16).average().getAsDouble());
            assertEquals(1d / 3d, DoubleTuple.of(1.0E16, -1.0E16, 1d).average().getAsDouble());
            assertEquals(Double.doubleToRawLongBits(-0d), Double.doubleToRawLongBits(DoubleTuple.of(-Double.MIN_VALUE, 0d).average().getAsDouble()));
            assertTrue(Double.isNaN(DoubleTuple.of(Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY).average().getAsDouble()));
        }

        @ParameterizedTest(name = "arity {0}")
        @ValueSource(ints = { 3, 4, 5, 6, 7, 8, 9 })
        @SuppressWarnings("deprecation")
        void doubleAverageRecoversCancellationAfterCompensationOverflows(final int arity) {
            for (final double sign : new double[] { 1d, -1d }) {
                final double[] values = new double[arity];
                values[0] = -sign * 3.0E307;
                values[1] = sign * Double.MAX_VALUE;
                values[2] = -sign * Double.MAX_VALUE;

                if (arity >= 4) {
                    values[3] = sign * 3.0E307;
                }

                final DoubleTuple<?> tuple = DoubleTuple.from(values);
                assertEquals(arity == 3 ? -sign * 3.0E307 / arity : 0d, tuple.average().getAsDouble(), "arity " + arity + ", sign " + sign);
                assertArrayEquals(values, tuple.toArray());
            }
        }

        @ParameterizedTest(name = "arity {0}")
        @ValueSource(ints = { 7, 8, 9 })
        @SuppressWarnings("deprecation")
        void doubleAverageRetainsSmallTermsAfterAnOverflowedPrefixCancels(final int arity) {
            for (final double sign : new double[] { 1d, -1d }) {
                final double[] values = Arrays.copyOf(new double[] { sign * Double.MAX_VALUE, sign, -sign * 3.0E307, sign * Double.MAX_VALUE,
                        -sign * Double.MAX_VALUE, -sign * Double.MAX_VALUE, sign * 3.0E307 }, arity);

                assertEquals(sign / arity, DoubleTuple.from(values).average().getAsDouble(), "arity " + arity + ", sign " + sign);
            }
        }

        @Test
        @SuppressWarnings("deprecation")
        void doubleAverageRetainsTheSideOfAMidpointAfterOverflow() {
            for (final double sign : new double[] { 1d, -1d }) {
                final double[] values = { sign * Double.MAX_VALUE, sign * Double.MAX_VALUE, -sign * Double.MAX_VALUE, -sign * Double.MAX_VALUE, sign,
                        sign * 0x1.0p-53, sign * Double.MIN_VALUE, 0d };

                assertEquals(sign * Math.nextUp(0.125d), DoubleTuple.from(values).average().getAsDouble());

                final double underflow = DoubleTuple.of(Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE, sign * Double.MIN_VALUE)
                        .average()
                        .getAsDouble();
                assertEquals(Double.doubleToRawLongBits(sign * 0d), Double.doubleToRawLongBits(underflow));
            }
        }

        @ParameterizedTest(name = "arity {0}")
        @ValueSource(ints = { 3, 4, 5, 6, 7, 8, 9 })
        @SuppressWarnings("deprecation")
        void floatAndDoubleAveragesKeepALoneInfinityAfterAnOpposingFiniteOverflow(final int arity) {
            // average() has its own aggregation path, so it needs the same every-position check as sum().
            for (int position = 0; position < arity; position++) {
                for (final boolean positive : new boolean[] { true, false }) {
                    final float[] floats = new float[arity];
                    final double[] doubles = new double[arity];
                    Arrays.fill(floats, positive ? -Float.MAX_VALUE : Float.MAX_VALUE);
                    Arrays.fill(doubles, positive ? -Double.MAX_VALUE : Double.MAX_VALUE);
                    floats[position] = positive ? Float.POSITIVE_INFINITY : Float.NEGATIVE_INFINITY;
                    doubles[position] = positive ? Double.POSITIVE_INFINITY : Double.NEGATIVE_INFINITY;

                    assertEquals(doubles[position], FloatTuple.from(floats).average().getAsDouble(), Arrays.toString(floats));
                    assertEquals(doubles[position], DoubleTuple.from(doubles).average().getAsDouble(), Arrays.toString(doubles));
                }
            }
        }

        @ParameterizedTest(name = "arity {0}")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        @SuppressWarnings("deprecation")
        void floatAveragePreservesTheBinaryFloatValueWhenWidening(final int arity) {
            final float[] values = new float[arity];
            java.util.Arrays.fill(values, 0.1f);
            final double average = FloatTuple.from(values).average().getAsDouble();

            assertEquals(0.10000000149011612, average, "arity " + arity);
            assertNotEquals(0.1d, average, "arity " + arity);
        }

        @ParameterizedTest(name = "arity {0}")
        @ValueSource(ints = { 2, 3, 4, 5, 6, 7, 8, 9 })
        @SuppressWarnings("deprecation")
        void intAverageSucceedsWhenTheSumDoesNotFitInAnInt(final int arity) {
            for (final int value : new int[] { Integer.MIN_VALUE, Integer.MAX_VALUE }) {
                final int[] values = new int[arity];
                java.util.Arrays.fill(values, value);
                final IntTuple<?> tuple = IntTuple.from(values);

                assertThrows(ArithmeticException.class, tuple::sum);
                assertEquals((long) value * arity, tuple.sumToLong(), "arity " + arity);
                assertEquals(value, tuple.average().getAsDouble(), "arity " + arity);
            }
        }

        @ParameterizedTest(name = "arity {0}")
        @ValueSource(ints = { 3, 4, 5, 6, 7, 8, 9 })
        @SuppressWarnings("deprecation")
        void longTupleAverageRecoversEveryCarryAfterRepeatedWraps(final int count) {
            // Just below 2^63, adjacent doubles are 1024 apart. A one-unit change to
            // the exact total moves the mean to one side of a rounding tie.
            final long midpoint = Long.MAX_VALUE - 4095L + 512L;
            for (final long center : new long[] { midpoint, -midpoint }) {
                for (int carry = 0; carry < count; carry++) {
                    final long[] values = new long[count];
                    // Each decremented value has a remainder of 15 modulo 16.
                    // Compensating in the last element preserves the exact mean.
                    java.util.Arrays.fill(values, center);
                    java.util.Arrays.fill(values, 0, carry, center - 1);
                    for (int delta = -1; delta <= 1; delta++) {
                        values[count - 1] = center + carry + delta;
                        final BigDecimal offset = BigDecimal.valueOf(delta).divide(BigDecimal.valueOf(count), 64, RoundingMode.HALF_EVEN);
                        final BigDecimal mean = BigDecimal.valueOf(center).add(offset);
                        assertEquals(mean.doubleValue(), LongTuple.from(values).average().getAsDouble(), () -> java.util.Arrays.toString(values));
                    }
                }
            }
        }

        @ParameterizedTest(name = "arity {0}")
        @ValueSource(ints = { 2, 3, 4, 5, 6, 7, 8, 9 })
        @SuppressWarnings("deprecation")
        void longAveragesRecoverTheExactTotalAfterPrefixOverflow(final int arity) {
            // Compare against a decimal reference independent of the order of addition.
            final long[][] longCases = { new long[arity], fillLongs(arity, Long.MAX_VALUE), fillLongs(arity, Long.MIN_VALUE), prefixOverflowPositive(arity),
                    prefixOverflowNegative(arity) };
            for (final long[] values : longCases) {
                final LongTuple<?> tuple = LongTuple.from(values);
                assertEquals(Double.doubleToLongBits(exactLongAverage(values)), Double.doubleToLongBits(tuple.average().getAsDouble()),
                        Arrays.toString(values));
            }
        }

        @ParameterizedTest(name = "arity {0}")
        @ValueSource(ints = { 2, 3, 4, 5, 6, 7, 8, 9 })
        @SuppressWarnings("deprecation")
        void longAveragesAndFloatAggregatesMatchReferenceBitsAtEveryNontrivialArity(final int arity) {
            final Random rng = new Random(0x99887766L + arity);
            for (int it = 0; it < 50; it++) {
                final long[] randLongs = new long[arity];
                final float[] randFloats = new float[arity];
                for (int i = 0; i < arity; i++) {
                    randLongs[i] = (it % 2 == 0) ? (rng.nextBoolean() ? Long.MAX_VALUE - rng.nextInt(16) : Long.MIN_VALUE + rng.nextInt(16)) : rng.nextLong();
                    randFloats[i] = (it % 3 == 0) ? (i == 0 ? 1.0f : (i % 2 == 1 ? 1.0e38f : -1.0e38f)) : (rng.nextFloat() - 0.5f) * 1.0e20f;
                }
                final LongTuple<?> lt = LongTuple.from(randLongs);
                assertEquals(Double.doubleToLongBits(exactLongAverage(randLongs)), Double.doubleToLongBits(lt.average().getAsDouble()));

                final FloatTuple<?> ft = FloatTuple.from(randFloats);
                assertEquals(Float.floatToIntBits(N.sum(randFloats)), Float.floatToIntBits(ft.sum()));
                assertEquals(Double.doubleToLongBits(N.average(randFloats)), Double.doubleToLongBits(ft.average().getAsDouble()));
            }
        }

        private static long[] fillLongs(final int arity, final long value) {
            final long[] a = new long[arity];
            Arrays.fill(a, value);
            return a;
        }

        private static double exactLongAverage(final long[] values) {
            BigDecimal sum = BigDecimal.ZERO;
            for (final long value : values) {
                sum = sum.add(BigDecimal.valueOf(value));
            }

            return sum.divide(BigDecimal.valueOf(values.length), java.math.MathContext.DECIMAL128).doubleValue();
        }

        private static long[] prefixOverflowPositive(final int arity) {
            final long[] a = new long[arity];
            a[0] = Long.MAX_VALUE;
            a[1] = Long.MAX_VALUE;
            if (arity > 2) {
                a[2] = Long.MIN_VALUE;
            }
            return a;
        }

        private static long[] prefixOverflowNegative(final int arity) {
            final long[] a = new long[arity];
            a[0] = Long.MIN_VALUE;
            a[1] = Long.MIN_VALUE;
            if (arity > 2) {
                a[2] = Long.MAX_VALUE;
            }
            return a;
        }
    }

    @Nested
    class MedianTests {

        @ParameterizedTest(name = "arity {0}")
        @ValueSource(ints = { 4, 6, 8 })
        @SuppressWarnings("deprecation")
        void evenMediansCountEachOccurrenceOfThePrimitiveLimits(int size) {
            final int[] ints = new int[size];
            final long[] longs = new long[size];

            // Cover every placement, including real minima equal to the extra value used by lower().
            for (int mask = 0; mask < (1 << size); mask++) {
                for (int i = 0; i < size; i++) {
                    final boolean high = (mask & (1 << i)) != 0;
                    ints[i] = high ? Integer.MAX_VALUE : Integer.MIN_VALUE;
                    longs[i] = high ? Long.MAX_VALUE : Long.MIN_VALUE;
                }

                final int highs = Integer.bitCount(mask);
                final int lowerInt = highs > size / 2 ? Integer.MAX_VALUE : Integer.MIN_VALUE;
                final long lowerLong = highs > size / 2 ? Long.MAX_VALUE : Long.MIN_VALUE;
                final IntTuple<?> intTuple = IntTuple.from(ints);
                final LongTuple<?> longTuple = LongTuple.from(longs);
                assertEquals(lowerInt, intTuple.lowerMedian());
                assertEquals(lowerLong, longTuple.lowerMedian());
                assertEquals(highs == size / 2 ? -0.5d : lowerInt, intTuple.median());
                assertEquals(highs == size / 2 ? -0.5d : lowerLong, longTuple.median());
            }
        }

        @Test
        void intMediansPreserveTheMiddlePairAcrossAllGroupings() {
            // Permute distinct values to exercise every possible grouping of minima and maxima.
            checkPairings(new int[] { Integer.MIN_VALUE, -23, 17, Integer.MAX_VALUE }, 0);
            checkPairings(new int[] { Integer.MIN_VALUE, -30, -23, 17, 30, Integer.MAX_VALUE }, 0);
            checkPairings(new int[] { Integer.MIN_VALUE, -40, -30, -23, 17, 30, 40, Integer.MAX_VALUE }, 0);
        }

        @ParameterizedTest(name = "arity {0}")
        @ValueSource(ints = { 4, 6, 8 })
        @SuppressWarnings("deprecation")
        void longMedianCandidatesRemainExactUntilTheFinalMean(int size) {
            // The lower candidate is halfway between adjacent doubles. Rounding it
            // before taking the mean would move the final result down by one ulp.
            final long lo = (1L << 53) + 1;
            final long hi = lo + 1;
            final long[] values = new long[size];
            java.util.Arrays.fill(values, 0, size / 2, Long.MIN_VALUE);
            java.util.Arrays.fill(values, size / 2, size, Long.MAX_VALUE);
            values[0] = hi;
            values[size - 1] = lo;
            final LongTuple<?> tuple = LongTuple.from(values);
            assertEquals(lo, tuple.lowerMedian());
            assertEquals(hi, tuple.median());

            // The midpoint of this pair is just above a tie and its total exceeds Long.MAX_VALUE.
            values[0] = Long.MAX_VALUE;
            values[size - 1] = 1026L;
            assertEquals(0x1.0000000000001p62, LongTuple.from(values).median());

            final long[] odd = java.util.Arrays.copyOf(values, size + 1);
            odd[size] = lo;
            assertEquals(lo, LongTuple.from(odd).lowerMedian());
        }

        @SuppressWarnings("deprecation")
        private static void checkPairings(final int[] values, final int start) {
            if (start == values.length) {
                final IntTuple<?> even = IntTuple.from(values);
                assertEquals(-23, even.lowerMedian());
                assertEquals(-3d, even.median());

                final int[] odd = java.util.Arrays.copyOf(values, values.length + 1);
                for (final int extra : new int[] { Integer.MIN_VALUE, -23, 0, 17, Integer.MAX_VALUE }) {
                    odd[values.length] = extra;
                    final int expected = Math.clamp(extra, -23, 17);
                    final IntTuple<?> tuple = IntTuple.from(odd);
                    assertEquals(expected, tuple.lowerMedian());
                    assertEquals(expected, tuple.median());
                }
                return;
            }

            for (int i = start; i < values.length; i++) {
                final int tmp = values[start];
                values[start] = values[i];
                values[i] = tmp;
                checkPairings(values, start + 1);
                values[i] = values[start];
                values[start] = tmp;
            }
        }

        @Test
        void longPairMedianMatchesExactFullDomainMean() {
            final long[] boundaries = { Long.MIN_VALUE, Long.MIN_VALUE + 1, -(1L << 53) - 1, -(1L << 53), -3, -2, -1, 0, 1, 2, 3, (1L << 53) - 1, 1L << 53,
                    (1L << 53) + 1, Long.MAX_VALUE - 1, Long.MAX_VALUE };

            for (final long first : boundaries) {
                for (final long second : boundaries) {
                    checkLongPairMedian(first, second);
                }
            }

            final Random random = new Random(0x10A6BEEFL);

            for (int i = 0; i < 10_000; i++) {
                checkLongPairMedian(random.nextLong(), random.nextLong());
            }

            assertEquals(-0.5d, LongTuple.of(Long.MIN_VALUE, Long.MAX_VALUE).median());
        }

        @ParameterizedTest(name = "arity {0}")
        @ValueSource(ints = { 2, 3, 4, 5, 6, 7, 8, 9 })
        void mediansPreserveBoundaryMidpointsAndFloatingPointTotalOrder(final int arity) {
            final float[] floatBounds = { Float.NEGATIVE_INFINITY, -Float.MAX_VALUE, -Float.MIN_VALUE, -0f, 0f, Float.MIN_VALUE, Float.MAX_VALUE,
                    Float.POSITIVE_INFINITY, Float.NaN };
            final double[] doubleBounds = { Double.NEGATIVE_INFINITY, -Double.MAX_VALUE, -Double.MIN_VALUE, -0d, 0d, Double.MIN_VALUE, Double.MAX_VALUE,
                    Double.POSITIVE_INFINITY, Double.NaN };
            final long[] longBounds = { Long.MIN_VALUE, Long.MIN_VALUE + 1, -(1L << 53) - 1, -1, 0, 1, (1L << 53) + 1, Long.MAX_VALUE - 1, Long.MAX_VALUE };
            // One index selects the matching boundary of every type, so the three tables must stay the same size.
            assertEquals(doubleBounds.length, floatBounds.length);
            assertEquals(doubleBounds.length, longBounds.length);

            for (int first = 0; first < doubleBounds.length; first++) {
                for (int second = 0; second < doubleBounds.length; second++) {
                    final float[] floats = new float[arity];
                    final double[] doubles = new double[arity];
                    final long[] longs = new long[arity];
                    Arrays.fill(floats, floatBounds[first]);
                    Arrays.fill(doubles, doubleBounds[first]);
                    Arrays.fill(longs, longBounds[first]);
                    floats[arity / 2] = floatBounds[second];
                    doubles[arity / 2] = doubleBounds[second];
                    longs[arity / 2] = longBounds[second];
                    checkMedian(floats);
                    checkMedian(doubles);
                    checkMedian(longs);
                }
            }
        }

        @Test
        void mediansPreserveExactBoundaryMidpointsAndRejectEmptyTuples() {
            assertEquals(-0.5d, LongTuple.of(Long.MIN_VALUE, Long.MIN_VALUE, Long.MAX_VALUE, Long.MAX_VALUE).median());
            assertEquals(Double.MIN_VALUE, DoubleTuple.of(Double.MIN_VALUE, Double.MIN_VALUE, Double.MIN_VALUE, Double.MIN_VALUE).median());
            assertEquals(Double.MAX_VALUE, DoubleTuple.of(Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE).median());
            assertEquals(Double.doubleToRawLongBits(-0d), Double.doubleToRawLongBits(DoubleTuple.of(-0d, -0d, -0d, -0d).median()));
            assertThrows(NoSuchElementException.class, () -> IntTuple.of().median());
            assertThrows(NoSuchElementException.class, () -> LongTuple.of().median());
            assertThrows(NoSuchElementException.class, () -> FloatTuple.of().median());
            assertThrows(NoSuchElementException.class, () -> DoubleTuple.of().median());
        }

        @ParameterizedTest(name = "arity {0}")
        @ValueSource(ints = { 2, 4, 6, 8 })
        void evenMediansRoundTheMiddlePairOnceAtBothEndsOfTheDoubleRange(final int arity) {
            final double[][] pairs = { { Math.nextDown(Double.MAX_VALUE), Double.MAX_VALUE }, { -Double.MAX_VALUE, -Math.nextDown(Double.MAX_VALUE) },
                    { Double.MIN_VALUE, 2 * Double.MIN_VALUE }, { -Double.MIN_VALUE, -0d }, { -Double.MIN_NORMAL, Math.nextDown(Double.MIN_NORMAL) } };

            for (final double[] pair : pairs) {
                final double[] values = new double[arity];
                for (int i = 0; i < arity; i++) {
                    values[i] = pair[i % 2];
                }

                checkMedian(values);
                checkLowerMedian(values);
            }
        }

        @ParameterizedTest(name = "arity {0}")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void mediansPreserveOrderingWithoutRetainingOrMutatingElementArrays(final int arity) {
            final Random random = new Random(0x4D3D1AAL + arity);

            for (int iteration = 0; iteration < 100; iteration++) {
                final int[] ints = new int[arity];
                final long[] longs = new long[arity];
                final float[] floats = new float[arity];
                final double[] doubles = new double[arity];

                for (int i = 0; i < arity; i++) {
                    ints[i] = random.nextInt();
                    longs[i] = random.nextLong();
                    floats[i] = Float.intBitsToFloat(random.nextInt());
                    doubles[i] = Double.longBitsToDouble(random.nextLong());
                }

                checkMedian(ints);
                checkMedian(longs);
                checkMedian(floats);
                checkMedian(doubles);
            }
        }
    }

    @Nested
    class LowerMedianTests {

        /**
         * Exercises every input over small alphabets at arities one through nine. Compare both medians
         * with the corresponding operations in {@code N}. For characters, sort the unsigned code units
         * to compute the midpoint since {@code N} has no general {@code median(char[])} overload.
         * Floating-point comparisons distinguish signed zeros and canonicalize NaNs.
         */
        @ParameterizedTest(name = "arity {0}")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        @SuppressWarnings("deprecation")
        void selectionNetworksMatchNForEveryInputOverSmallAlphabets(final int arity) {
            final int[] ints = { Integer.MIN_VALUE, 0, Integer.MAX_VALUE };
            final long[] longs = { Long.MIN_VALUE, 0L, Long.MAX_VALUE };
            final byte[] bytes = { Byte.MIN_VALUE, 0, Byte.MAX_VALUE };
            final short[] shorts = { Short.MIN_VALUE, 0, Short.MAX_VALUE };
            final float[] floats = { Float.NEGATIVE_INFINITY, -0.0f, 0.0f, Float.NaN };
            final double[] doubles = { Double.NEGATIVE_INFINITY, -0.0, 0.0, Double.NaN };
            final char[] chars = { 0, 0x8000, 0xFFFF };

            // Each iteration overwrites every position. Keep one input array per type and arity.
            final int[] iv = new int[arity];
            final long[] lv = new long[arity];
            final byte[] bv = new byte[arity];
            final short[] sv = new short[arity];
            final char[] cv = new char[arity];

            for (int code = 0, total = (int) Math.pow(3, arity); code < total; code++) {
                for (int i = 0, c = code; i < arity; i++, c /= 3) {
                    final int digit = c % 3;
                    iv[i] = ints[digit];
                    lv[i] = longs[digit];
                    bv[i] = bytes[digit];
                    sv[i] = shorts[digit];
                    cv[i] = chars[digit];
                }

                final String ctx = "arity " + arity + ", code " + code;
                final IntTuple<?> intTuple = IntTuple.from(iv);
                final LongTuple<?> longTuple = LongTuple.from(lv);
                final ByteTuple<?> byteTuple = ByteTuple.from(bv);
                final ShortTuple<?> shortTuple = ShortTuple.from(sv);
                final CharTuple<?> charTuple = CharTuple.from(cv);
                assertEquals(N.median(iv), intTuple.median(), ctx);
                assertEquals(N.lowerMedian(iv), intTuple.lowerMedian(), ctx);
                assertEquals(N.median(lv), longTuple.median(), ctx);
                assertEquals(N.lowerMedian(lv), longTuple.lowerMedian(), ctx);
                assertEquals(N.median(bv), byteTuple.median(), ctx);
                assertEquals(N.lowerMedian(bv), byteTuple.lowerMedian(), ctx);
                assertEquals(N.median(sv), shortTuple.median(), ctx);
                assertEquals(N.lowerMedian(sv), shortTuple.lowerMedian(), ctx);
                assertEquals(N.lowerMedian(cv), charTuple.lowerMedian(), ctx);

                Arrays.sort(cv);
                assertEquals(cv[(arity - 1) / 2], charTuple.lowerMedian(), ctx);
                assertEquals((cv[(arity - 1) / 2] + cv[arity / 2]) / 2d, charTuple.median(), ctx);
            }

            final float[] fv = new float[arity];
            final double[] dv = new double[arity];
            for (int code = 0, total = 1 << (2 * arity); code < total; code++) {
                for (int i = 0; i < arity; i++) {
                    final int digit = (code >>> (2 * i)) & 3;
                    fv[i] = floats[digit];
                    dv[i] = doubles[digit];
                }

                final String ctx = "arity " + arity + ", code " + code;
                final FloatTuple<?> floatTuple = FloatTuple.from(fv);
                final DoubleTuple<?> doubleTuple = DoubleTuple.from(dv);
                assertEquals(N.median(fv), floatTuple.median(), ctx);
                assertEquals(N.lowerMedian(fv), floatTuple.lowerMedian(), ctx);
                assertEquals(N.median(dv), doubleTuple.median(), ctx);
                assertEquals(N.lowerMedian(dv), doubleTuple.lowerMedian(), ctx);
            }
        }

        @ParameterizedTest(name = "arity {0}")
        @ValueSource(ints = { 4, 5, 6, 7, 8, 9 })
        void lowerMedianUsesFloatingPointTotalOrder(final int arity) {
            final float[] floatValues = { Float.NEGATIVE_INFINITY, -Float.MAX_VALUE, -Float.MIN_VALUE, -0f, 0f, Float.MIN_VALUE, Float.MAX_VALUE,
                    Float.POSITIVE_INFINITY, Float.NaN, Float.intBitsToFloat(0x7FC00001) };
            final double[] doubleValues = { Double.NEGATIVE_INFINITY, -Double.MAX_VALUE, -Double.MIN_VALUE, -0d, 0d, Double.MIN_VALUE, Double.MAX_VALUE,
                    Double.POSITIVE_INFINITY, Double.NaN, Double.longBitsToDouble(0x7FF8000000000001L) };

            for (int shift = 0; shift < floatValues.length; shift++) {
                final float[] floats = new float[arity];
                final double[] doubles = new double[arity];

                for (int i = 0; i < arity; i++) {
                    floats[i] = floatValues[(shift + arity - i) % floatValues.length];
                    doubles[i] = doubleValues[(shift + arity - i) % doubleValues.length];
                }

                checkLowerMedian(floats);
                checkLowerMedian(doubles);
                Arrays.fill(floats, Float.NaN);
                Arrays.fill(doubles, Double.NaN);
                checkLowerMedian(floats);
                checkLowerMedian(doubles);
            }
        }

        @Test
        void lowerMedianDistinguishesSignedZeroAndSelectsNaNWhenMajority() {
            assertEquals(Float.floatToRawIntBits(-0f), Float.floatToRawIntBits(FloatTuple.of(0f, -0f, 0f, -0f).lowerMedian()));
            assertEquals(Double.doubleToRawLongBits(-0d), Double.doubleToRawLongBits(DoubleTuple.of(0d, -0d, 0d, -0d).lowerMedian()));
            assertTrue(Float.isNaN(FloatTuple.of(1f, Float.NaN, Float.NaN, Float.NaN).lowerMedian()));
            assertTrue(Double.isNaN(DoubleTuple.of(1d, Double.NaN, Double.NaN, Double.NaN).lowerMedian()));
        }

        @ParameterizedTest(name = "arity {0}")
        @ValueSource(ints = { 4, 5, 6, 7, 8, 9 })
        void lowerMedianMatchesSortedRandomInputs(final int arity) {
            final Random random = new Random(0x5E1EC7L + arity);

            for (int iteration = 0; iteration < 200; iteration++) {
                final int[] ints = new int[arity];
                final long[] longs = new long[arity];
                final float[] floats = new float[arity];
                final double[] doubles = new double[arity];

                for (int i = 0; i < arity; i++) {
                    ints[i] = random.nextInt();
                    longs[i] = random.nextLong();
                    floats[i] = Float.intBitsToFloat(random.nextInt());
                    doubles[i] = Double.longBitsToDouble(random.nextLong());
                }

                checkLowerMedian(ints);
                checkLowerMedian(longs);
                checkLowerMedian(floats);
                checkLowerMedian(doubles);
            }
        }
    }

    @Nested
    class ExportTests {

        @ParameterizedTest(name = "arity {0}")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void exportedArraysAndListsAreIndependent(final int arity) {
            final int[] ints = new int[arity];
            final long[] longs = new long[arity];
            final float[] floats = new float[arity];
            final double[] doubles = new double[arity];

            for (int i = 0; i < arity; i++) {
                ints[i] = i - 5;
                longs[i] = Long.MAX_VALUE - i;
                floats[i] = i - 0.5f;
                doubles[i] = i - 0.5d;
            }

            checkExports(ints);
            checkExports(longs);
            checkExports(floats);
            checkExports(doubles);
        }
    }

    @Nested
    class ForEachTests {

        @Test
        void singletonCallbacksPreserveValuesAndCheckedExceptions() throws IOException {
            final IntTuple.IntTuple1 ints = IntTuple.of(-7);
            final LongTuple.LongTuple1 longs = LongTuple.of(Long.MIN_VALUE);
            final FloatTuple.FloatTuple1 floats = FloatTuple.of(-0f);
            final DoubleTuple.DoubleTuple1 doubles = DoubleTuple.of(-0d);
            final int[] calls = new int[4];

            ints.forEach(value -> {
                assertEquals(-7, value);
                calls[0]++;
            });
            longs.forEach(value -> {
                assertEquals(Long.MIN_VALUE, value);
                calls[1]++;
            });
            floats.forEach(value -> {
                assertEquals(Float.floatToRawIntBits(-0f), Float.floatToRawIntBits(value));
                calls[2]++;
            });
            doubles.forEach(value -> {
                assertEquals(Double.doubleToRawLongBits(-0d), Double.doubleToRawLongBits(value));
                calls[3]++;
            });

            assertArrayEquals(new int[] { 1, 1, 1, 1 }, calls);

            final IOException failure = new IOException("callback");
            assertSame(failure, assertThrows(IOException.class, () -> ints.forEach(value -> {
                throw failure;
            })));
            assertSame(failure, assertThrows(IOException.class, () -> longs.forEach(value -> {
                throw failure;
            })));
            assertSame(failure, assertThrows(IOException.class, () -> floats.forEach(value -> {
                throw failure;
            })));
            assertSame(failure, assertThrows(IOException.class, () -> doubles.forEach(value -> {
                throw failure;
            })));
        }
    }

    @Nested
    class StreamTests {

        @ParameterizedTest(name = "arity {0}")
        @ValueSource(ints = { 2, 3, 4, 5, 6, 7, 8, 9 })
        @SuppressWarnings("deprecation")
        void streamPreservesNumericFieldOrder(int arity) {
            final int[] ints = new int[arity];
            final long[] longs = new long[arity];
            final float[] floats = new float[arity];
            final double[] doubles = new double[arity];
            for (int i = 0; i < arity; i++) {
                ints[i] = i * 7 - 3;
                longs[i] = i * 11L - 5L;
                floats[i] = i * 1.5f;
                doubles[i] = i * 2.25d;
            }
            final IntTuple<?> intTuple = IntTuple.from(ints);
            final LongTuple<?> longTuple = LongTuple.from(longs);
            final FloatTuple<?> floatTuple = FloatTuple.from(floats);
            final DoubleTuple<?> doubleTuple = DoubleTuple.from(doubles);

            assertArrayEquals(ints, intTuple.stream().toArray());
            assertArrayEquals(longs, longTuple.stream().toArray());
            assertArrayEquals(floats, floatTuple.stream().toArray());
            assertArrayEquals(doubles, doubleTuple.stream().toArray());
        }
    }

    @Nested
    class HashCodeTests {

        @Test
        void hashesDistinguishSignsAndAritiesButAllowLongCollisions() {
            // Mixed element hashing distinguishes signed-zero permutations and element-wise sign flips.
            final DoubleTuple.DoubleTuple3 first = DoubleTuple.of(0.0, -0.0, 1.0);
            final DoubleTuple.DoubleTuple3 second = DoubleTuple.of(-0.0, 0.0, 1.0);
            assertNotEquals(first, second);
            assertNotEquals(first.hashCode(), second.hashCode());
            assertNotEquals(DoubleTuple.of(1.0, 2.0).hashCode(), DoubleTuple.of(-1.0, -2.0).hashCode());
            assertNotEquals(DoubleTuple.of(1.0, 2.0, 3.0, 4.0).hashCode(), DoubleTuple.of(-1.0, -2.0, -3.0, -4.0).hashCode());

            // Seed 1 distinguishes leading zeros (and -1L) across different arities.
            assertNotEquals(IntTuple.of(0).hashCode(), IntTuple.of(0, 0).hashCode());
            assertNotEquals(IntTuple.of(5).hashCode(), IntTuple.of(0, 5).hashCode());
            assertNotEquals(LongTuple.of(0L).hashCode(), LongTuple.of(0L, 0L).hashCode());
            assertNotEquals(LongTuple.of(-1L).hashCode(), LongTuple.of(-1L, -1L).hashCode());
            assertNotEquals(FloatTuple.of(0.0f).hashCode(), FloatTuple.of(0.0f, 0.0f).hashCode());
            assertNotEquals(DoubleTuple.of(0.0).hashCode(), DoubleTuple.of(0.0, 0.0).hashCode());

            // Long.hashCode(0L) == Long.hashCode(-1L) == 0, matching java.util.Arrays.hashCode(long[]).
            final LongTuple.LongTuple3 longs = LongTuple.of(0L, -1L, 1L);
            final LongTuple.LongTuple3 permutedLongs = LongTuple.of(-1L, 0L, 1L);
            assertNotEquals(longs, permutedLongs);
            assertEquals(longs.hashCode(), permutedLongs.hashCode());
        }
    }

    @Nested
    class ToStringTests {

        @ParameterizedTest(name = "arity {0}")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        @SuppressWarnings("deprecation")
        void floatingPointTextPreservesPrecisionAndSpecialValues(final int arity) {
            final float[] floats = { -Float.MAX_VALUE, Float.MIN_VALUE, -0f, 0f, 1.2345678f, Float.NaN, Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY, -1f };
            final double[] doubles = { -Double.MAX_VALUE, Double.MIN_VALUE, -0d, 0d, 1.2345678901234567, Double.NaN, Double.NEGATIVE_INFINITY,
                    Double.POSITIVE_INFINITY, -1d };

            final float[] f = Arrays.copyOf(floats, arity);
            final double[] d = Arrays.copyOf(doubles, arity);
            assertEquals(Arrays.toString(f).replace('[', '(').replace(']', ')'), FloatTuple.from(f).toString());
            assertEquals(Arrays.toString(d).replace('[', '(').replace(']', ')'), DoubleTuple.from(d).toString());
        }
    }

    @SuppressWarnings("deprecation")
    private static void checkIntAggregates(final int[] values) {
        final IntTuple<?> tuple = IntTuple.from(values);
        final long total = Arrays.stream(values).asLongStream().sum();

        assertEquals(total, tuple.sumToLong());
        assertEquals(Arrays.stream(values).min().orElseThrow(), tuple.min());
        assertEquals(Arrays.stream(values).max().orElseThrow(), tuple.max());
        assertEquals((double) total / values.length, tuple.average().getAsDouble());

        if (total < Integer.MIN_VALUE || total > Integer.MAX_VALUE) {
            assertThrows(ArithmeticException.class, tuple::sum);
        } else {
            assertEquals((int) total, tuple.sum());
        }

        assertArrayEquals(values, tuple.toArray());
    }

    @SuppressWarnings("deprecation")
    private static void checkMedian(final int[] values) {
        final IntTuple<?> tuple = IntTuple.from(values);
        final int[] sorted = values.clone();
        Arrays.sort(sorted);
        final int middle = sorted.length / 2;
        final double expected = sorted.length % 2 == 0 ? ((long) sorted[middle - 1] + sorted[middle]) / 2d : sorted[middle];
        assertEquals(expected, tuple.median());
        assertArrayEquals(values, tuple.toArray());
        assertArrayEquals(values, tuple.stream().toArray());
    }

    @SuppressWarnings("deprecation")
    private static void checkMedian(final long[] values) {
        final LongTuple<?> tuple = LongTuple.from(values);
        final long[] sorted = values.clone();
        Arrays.sort(sorted);
        final int middle = sorted.length / 2;
        final double expected = sorted.length % 2 == 0 ? BigInteger.valueOf(sorted[middle - 1]).add(BigInteger.valueOf(sorted[middle])).doubleValue() / 2d
                : sorted[middle];
        assertEquals(expected, tuple.median());
        assertArrayEquals(values, tuple.toArray());
        assertArrayEquals(values, tuple.stream().toArray());
    }

    @SuppressWarnings("deprecation")
    private static void checkMedian(final float[] values) {
        final FloatTuple<?> tuple = FloatTuple.from(values);
        final float[] sorted = values.clone();
        Arrays.sort(sorted);
        final int middle = sorted.length / 2;
        final double expected = sorted.length % 2 == 0 ? ((double) sorted[middle - 1] + sorted[middle]) / 2d : sorted[middle];
        assertEquals(expected, tuple.median());
        assertEquals(expected, N.median(values));
        assertArrayEquals(values, tuple.toArray());
        assertArrayEquals(values, tuple.stream().toArray());
    }

    @SuppressWarnings("deprecation")
    private static void checkMedian(final double[] values) {
        final DoubleTuple<?> tuple = DoubleTuple.from(values);
        final double[] sorted = values.clone();
        Arrays.sort(sorted);
        final int middle = sorted.length / 2;
        final double expected = sorted.length % 2 == 0 ? exactMidpoint(sorted[middle - 1], sorted[middle]) : sorted[middle];
        assertEquals(expected, tuple.median());
        assertEquals(expected, N.median(values));
        assertArrayEquals(values, tuple.toArray());
        assertArrayEquals(values, tuple.stream().toArray());
    }

    private static double exactMidpoint(final double low, final double high) {
        // BigDecimal preserves the exact binary inputs but cannot represent signed zero, infinities or NaN.
        if (!Double.isFinite(low) || !Double.isFinite(high) || (low == 0d && high == 0d)) {
            return (low + high) / 2d;
        }

        return new BigDecimal(low).add(new BigDecimal(high)).divide(BigDecimal.valueOf(2)).doubleValue();
    }

    @SuppressWarnings("deprecation")
    private static void assertDoubleAggregation(final double expectedSum, final double expectedAverage, final double... values) {
        final DoubleTuple<?> tuple = DoubleTuple.from(values);
        assertEquals(expectedSum, tuple.sum(), Arrays.toString(values));
        assertEquals(expectedAverage, tuple.average().getAsDouble(), Arrays.toString(values));
    }

    @SuppressWarnings("deprecation")
    private static void checkDoubleAggregation(final double[] values) {
        final DoubleTuple<?> tuple = DoubleTuple.from(values);
        // Check the tuple's fast path and its fallback against an independent streaming implementation
        // of Neumaier compensation with exact accumulation at the 2^960 threshold.
        final KahanSummation summation = KahanSummation.of(values);
        double expectedSum = summation.sum();
        double expectedAverage = summation.average().orElseThrow();

        if (Arrays.stream(values).anyMatch(value -> !Double.isFinite(value))) {
            // Only the non-finite elements decide such a total; an overflowing finite prefix must not turn one infinity into NaN.
            final boolean hasNaN = Arrays.stream(values).anyMatch(Double::isNaN);
            final boolean hasPositiveInfinity = Arrays.stream(values).anyMatch(value -> value == Double.POSITIVE_INFINITY);
            final boolean hasNegativeInfinity = Arrays.stream(values).anyMatch(value -> value == Double.NEGATIVE_INFINITY);
            expectedSum = hasNaN || (hasPositiveInfinity && hasNegativeInfinity) ? Double.NaN
                    : hasPositiveInfinity ? Double.POSITIVE_INFINITY : Double.NEGATIVE_INFINITY;
            expectedAverage = expectedSum / values.length;
        }

        assertEquals(Double.doubleToLongBits(expectedSum), Double.doubleToLongBits(tuple.sum()), Arrays.toString(values));
        assertEquals(Double.doubleToLongBits(expectedAverage), Double.doubleToLongBits(tuple.average().getAsDouble()), Arrays.toString(values));
        assertArrayEquals(values, tuple.toArray());
    }

    @SuppressWarnings("deprecation")
    private static void checkExports(final int[] values) {
        final IntTuple<?> tuple = IntTuple.from(values);
        final int[] exported = tuple.toArray();
        final IntList list = tuple.toList();

        assertArrayEquals(values, exported);
        assertArrayEquals(values, list.toArray());
        assertNotSame(exported, tuple.toArray());
        assertNotSame(list, tuple.toList());
        exported[0] = 42;
        list.set(0, 43);
        assertArrayEquals(values, tuple.toArray());
        assertArrayEquals(values, tuple.toList().toArray());
        assertArrayEquals(values, tuple.stream().toArray());
    }

    @SuppressWarnings("deprecation")
    private static void checkExports(final long[] values) {
        final LongTuple<?> tuple = LongTuple.from(values);
        final long[] exported = tuple.toArray();
        final LongList list = tuple.toList();

        assertArrayEquals(values, exported);
        assertArrayEquals(values, list.toArray());
        assertNotSame(exported, tuple.toArray());
        assertNotSame(list, tuple.toList());
        exported[0] = 42;
        list.set(0, 43);
        assertArrayEquals(values, tuple.toArray());
        assertArrayEquals(values, tuple.toList().toArray());
        assertArrayEquals(values, tuple.stream().toArray());
    }

    @SuppressWarnings("deprecation")
    private static void checkExports(final float[] values) {
        final FloatTuple<?> tuple = FloatTuple.from(values);
        final float[] exported = tuple.toArray();
        final FloatList list = tuple.toList();

        assertArrayEquals(values, exported);
        assertArrayEquals(values, list.toArray());
        assertNotSame(exported, tuple.toArray());
        assertNotSame(list, tuple.toList());
        exported[0] = 42;
        list.set(0, 43);
        assertArrayEquals(values, tuple.toArray());
        assertArrayEquals(values, tuple.toList().toArray());
        assertArrayEquals(values, tuple.stream().toArray());
    }

    @SuppressWarnings("deprecation")
    private static void checkExports(final double[] values) {
        final DoubleTuple<?> tuple = DoubleTuple.from(values);
        final double[] exported = tuple.toArray();
        final DoubleList list = tuple.toList();

        assertArrayEquals(values, exported);
        assertArrayEquals(values, list.toArray());
        assertNotSame(exported, tuple.toArray());
        assertNotSame(list, tuple.toList());
        exported[0] = 42;
        list.set(0, 43);
        assertArrayEquals(values, tuple.toArray());
        assertArrayEquals(values, tuple.toList().toArray());
        assertArrayEquals(values, tuple.stream().toArray());
    }

    @SuppressWarnings("deprecation")
    private static void checkLowerMedian(final int[] values) {
        final IntTuple<?> tuple = IntTuple.from(values);
        final int[] sorted = values.clone();
        Arrays.sort(sorted);
        final int expected = sorted[(sorted.length - 1) / 2];

        assertEquals(expected, tuple.lowerMedian());
        assertEquals(expected, N.lowerMedian(values));
        assertArrayEquals(values, tuple.toArray());
    }

    @SuppressWarnings("deprecation")
    private static void checkLowerMedian(final long[] values) {
        final LongTuple<?> tuple = LongTuple.from(values);
        final long[] sorted = values.clone();
        Arrays.sort(sorted);
        final long expected = sorted[(sorted.length - 1) / 2];

        assertEquals(expected, tuple.lowerMedian());
        assertEquals(expected, N.lowerMedian(values));
        assertArrayEquals(values, tuple.toArray());
    }

    @SuppressWarnings("deprecation")
    private static void checkLowerMedian(final float[] values) {
        final FloatTuple<?> tuple = FloatTuple.from(values);
        final float[] sorted = values.clone();
        Arrays.sort(sorted);
        final float expected = sorted[(sorted.length - 1) / 2];

        assertEquals(expected, tuple.lowerMedian());
        assertEquals(expected, N.lowerMedian(values));
        assertArrayEquals(values, tuple.toArray());
    }

    @SuppressWarnings("deprecation")
    private static void checkLowerMedian(final double[] values) {
        final DoubleTuple<?> tuple = DoubleTuple.from(values);
        final double[] sorted = values.clone();
        Arrays.sort(sorted);
        final double expected = sorted[(sorted.length - 1) / 2];

        assertEquals(expected, tuple.lowerMedian());
        assertEquals(expected, N.lowerMedian(values));
        assertArrayEquals(values, tuple.toArray());
    }

    private static void checkLongPairMedian(final long first, final long second) {
        final double expected = BigInteger.valueOf(first).add(BigInteger.valueOf(second)).doubleValue() / 2d;
        assertEquals(Double.doubleToRawLongBits(expected), Double.doubleToRawLongBits(LongTuple.of(first, second).median()));
    }
}
