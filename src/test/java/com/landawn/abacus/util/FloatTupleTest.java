package com.landawn.abacus.util;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Random;
import java.util.function.Consumer;
import java.util.stream.Stream;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import com.landawn.abacus.util.FloatTuple.FloatTuple0;
import com.landawn.abacus.util.FloatTuple.FloatTuple1;
import com.landawn.abacus.util.FloatTuple.FloatTuple2;
import com.landawn.abacus.util.FloatTuple.FloatTuple3;
import com.landawn.abacus.util.FloatTuple.FloatTuple4;
import com.landawn.abacus.util.FloatTuple.FloatTuple5;
import com.landawn.abacus.util.FloatTuple.FloatTuple6;
import com.landawn.abacus.util.FloatTuple.FloatTuple7;
import com.landawn.abacus.util.FloatTuple.FloatTuple8;
import com.landawn.abacus.util.FloatTuple.FloatTuple9;
import com.landawn.abacus.util.u.Optional;

class FloatTupleTest {

    @Nested
    class OfTests {

        @Test
        void of_noArgs_returnsSharedEmptyTuple() {
            FloatTuple0 first = FloatTuple.of();
            FloatTuple0 second = FloatTuple.of();

            assertSame(first, second);
            assertEquals(0, first.arity());
            assertArrayEquals(new float[0], first.toArray());
        }

        @ParameterizedTest(name = "of {0}")
        @MethodSource("factoryInputs")
        void of_allArities_preservesFieldsAndOrder(float[] values) {
            FloatTuple<?> tuple = createWithOf(values);

            assertEquals(values.length, tuple.arity());
            assertArrayEquals(values, publicFields(tuple));
            assertArrayEquals(values, tuple.toArray());
        }

        private static Stream<float[]> factoryInputs() {
            return Stream.of(new float[] { 1.0f }, new float[] { 3.14f }, new float[] { 1.0f, 2.0f }, new float[] { 1.5f, 2.5f },
                    new float[] { Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY }, new float[] { 1.0f, 2.0f, 3.0f }, new float[] { 1.5f, 2.5f, 3.5f },
                    new float[] { 1.0f, 2.0f, 3.0f, 4.0f }, new float[] { 1.5f, 2.5f, 3.5f, 4.5f }, new float[] { 1.0f, 2.0f, 3.0f, 4.0f, 5.0f },
                    new float[] { 1.5f, 2.5f, 3.5f, 4.5f, 5.5f }, new float[] { 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f },
                    new float[] { 1.5f, 2.5f, 3.5f, 4.5f, 5.5f, 6.5f }, new float[] { 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f },
                    new float[] { 1.5f, 2.5f, 3.5f, 4.5f, 5.5f, 6.5f, 7.5f }, new float[] { 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f },
                    new float[] { 1.5f, 2.5f, 3.5f, 4.5f, 5.5f, 6.5f, 7.5f, 8.5f }, new float[] { 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f },
                    new float[] { 1.5f, 2.5f, 3.5f, 4.5f, 5.5f, 6.5f, 7.5f, 8.5f, 9.5f });
        }

        @Test
        void of_preservesNaNAndFinitePairComponents() {
            FloatTuple2 tuple = FloatTuple.of(Float.NaN, 1.0f);
            assertTrue(Float.isNaN(tuple._1));
            assertEquals(1.0f, tuple._2);
        }
    }

    @Nested
    @SuppressWarnings("deprecation")
    class FromTests {

        @ParameterizedTest(name = "from {0}")
        @NullAndEmptySource
        void from_nullOrEmpty_returnsZeroArityTuple(float[] values) {
            FloatTuple0 tuple = assertInstanceOf(FloatTuple0.class, FloatTuple.from(values));
            assertEquals(0, tuple.arity());
        }

        @ParameterizedTest(name = "from {0}")
        @MethodSource("arrayInputs")
        void from_selectsArityAndPreservesEveryField(float[] values, Class<? extends FloatTuple<?>> expectedType) {
            float[] source = values.clone();
            FloatTuple<?> tuple = assertInstanceOf(expectedType, FloatTuple.from(source));
            source[0] = 999.0f;

            assertEquals(values.length, tuple.arity());
            assertArrayEquals(values, publicFields(tuple));
        }

        private static Stream<Arguments> arrayInputs() {
            return Stream.of(Arguments.of(new float[] { 5.5f }, FloatTuple1.class), Arguments.of(new float[] { 1.1f, 2.2f }, FloatTuple2.class),
                    Arguments.of(new float[] { 1.0f, 2.0f, 3.0f }, FloatTuple3.class), Arguments.of(new float[] { 1.0f, 2.0f, 3.0f, 4.0f }, FloatTuple4.class),
                    Arguments.of(new float[] { 1.5f, 2.5f, 3.5f, 4.5f, 5.5f }, FloatTuple5.class),
                    Arguments.of(new float[] { 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f }, FloatTuple6.class),
                    Arguments.of(new float[] { 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f }, FloatTuple7.class),
                    Arguments.of(new float[] { 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f }, FloatTuple8.class),
                    Arguments.of(new float[] { 1.5f, 2.5f, 3.5f, 4.5f, 5.5f, 6.5f, 7.5f, 8.5f, 9.5f }, FloatTuple9.class));
        }

        @ParameterizedTest(name = "from {0}")
        @MethodSource("oversizedInputs")
        void from_tenElements_rejectsUnsupportedArity(float[] values) {
            assertThrows(IllegalArgumentException.class, () -> FloatTuple.from(values));
        }

        private static Stream<float[]> oversizedInputs() {
            return Stream.of(new float[10], new float[] { 1f, 2f, 3f, 4f, 5f, 6f, 7f, 8f, 9f, 10f });
        }
    }

    @Nested
    class ArityTests {

        @ParameterizedTest(name = "arity {0}")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void arity_allArities_returnsElementCount(int arity) {
            assertEquals(arity, createWithOf(sampleValues(arity)).arity());
        }
    }

    @Nested
    class MinTests {

        @ParameterizedTest(name = "min {0} = {1}")
        @MethodSource("minInputs")
        void min_returnsSmallestComponent(float[] values, float expected) {
            assertEquals(expected, createWithOf(values).min());
        }

        private static Stream<Arguments> minInputs() {
            return Stream.of(Arguments.of(new float[] { 1.0f }, 1.0f), Arguments.of(new float[] { 5.5f }, 5.5f), Arguments.of(new float[] { 42.0f }, 42.0f),
                    Arguments.of(new float[] { 1.0f, 2.0f }, 1.0f), Arguments.of(new float[] { 2.5f, 1.5f }, 1.5f),
                    Arguments.of(new float[] { Float.MAX_VALUE, Float.MAX_VALUE / 2 }, Float.MAX_VALUE / 2),
                    Arguments.of(new float[] { Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY }, Float.NEGATIVE_INFINITY),
                    Arguments.of(new float[] { 3.5f, 1.5f, 2.5f }, 1.5f), Arguments.of(new float[] { -5.0f, -1.0f, -10.0f }, -10.0f),
                    Arguments.of(new float[] { 0.0f, 0.0f, 0.0f }, 0.0f), Arguments.of(new float[] { 4.5f, 1.5f, 3.5f, 2.5f }, 1.5f),
                    Arguments.of(new float[] { 10.5f, -3.2f, 0.0f, 7.1f, -10.0f }, -10.0f), Arguments.of(new float[] { -2.0f, 0.0f, 5.0f, -1.0f, 3.0f }, -2.0f),
                    Arguments.of(new float[] { 4f, 1f, 3f, 2f, 5f, 6f }, 1f), Arguments.of(new float[] { 4f, 1f, 3f, 2f, 5f, 6f, 7f }, 1f),
                    Arguments.of(new float[] { 4f, 1f, 3f, 2f, 5f, 6f, 7f, 8f }, 1f), Arguments.of(new float[] { 4f, 1f, 3f, 2f, 5f, 6f, 7f, 8f, 9f }, 1f));
        }

        @ParameterizedTest(name = "arity {0}: min propagates NaN and prefers -0.0f at every position")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void min_allArities_propagatesNaNAndPrefersNegativeZeroAtEveryPosition(int arity) {
            for (int pos = 0; pos < arity; pos++) {
                float[] withNaN = new float[arity];
                Arrays.fill(withNaN, 1.0f);
                withNaN[pos] = Float.NaN;
                assertTrue(Float.isNaN(createWithOf(withNaN).min()), "min NaN arity=" + arity + " pos=" + pos);

                if (arity >= 2) {
                    float[] oneNegZero = new float[arity];
                    Arrays.fill(oneNegZero, 0.0f);
                    oneNegZero[pos] = -0.0f;
                    assertEquals(Float.floatToRawIntBits(-0.0f), Float.floatToRawIntBits(createWithOf(oneNegZero).min()),
                            "min -0.0f arity=" + arity + " pos=" + pos);

                    float[] onePosZero = new float[arity];
                    Arrays.fill(onePosZero, -0.0f);
                    onePosZero[pos] = 0.0f;
                    assertEquals(Float.floatToRawIntBits(-0.0f), Float.floatToRawIntBits(createWithOf(onePosZero).min()),
                            "min2 -0.0f arity=" + arity + " pos=" + pos);
                }
            }
        }

        @Test
        void min_emptyTuple_throwsNoSuchElementException() {
            FloatTuple0 concrete = FloatTuple.of();
            FloatTuple<?> base = concrete;

            assertThrows(NoSuchElementException.class, concrete::min);
            assertThrows(NoSuchElementException.class, base::min);
        }
    }

    @Nested
    class MaxTests {

        @ParameterizedTest(name = "max {0} = {1}")
        @MethodSource("maxInputs")
        void max_returnsLargestComponent(float[] values, float expected) {
            assertEquals(expected, createWithOf(values).max());
        }

        private static Stream<Arguments> maxInputs() {
            return Stream.of(Arguments.of(new float[] { 1.0f }, 1.0f), Arguments.of(new float[] { 5.5f }, 5.5f), Arguments.of(new float[] { 42.0f }, 42.0f),
                    Arguments.of(new float[] { 1.0f, 2.0f }, 2.0f), Arguments.of(new float[] { 3.0f, 1.0f }, 3.0f),
                    Arguments.of(new float[] { Float.MAX_VALUE, Float.MAX_VALUE / 2 }, Float.MAX_VALUE),
                    Arguments.of(new float[] { Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY }, Float.POSITIVE_INFINITY),
                    Arguments.of(new float[] { 3.5f, 1.5f, 2.5f }, 3.5f), Arguments.of(new float[] { -1.0f, -2.0f, -3.0f }, -1.0f),
                    Arguments.of(new float[] { 0.0f, 0.0f, 0.0f }, 0.0f), Arguments.of(new float[] { 4.5f, 1.5f, 3.5f, 2.5f }, 4.5f),
                    Arguments.of(new float[] { 10.5f, -3.2f, 0.0f, 7.1f, -10.0f }, 10.5f), Arguments.of(new float[] { -2.0f, 0.0f, 5.0f, -1.0f, 3.0f }, 5.0f),
                    Arguments.of(new float[] { 4f, 1f, 3f, 2f, 5f, 6f }, 6f), Arguments.of(new float[] { 4f, 1f, 3f, 2f, 5f, 6f, 7f }, 7f),
                    Arguments.of(new float[] { 4f, 1f, 3f, 2f, 5f, 6f, 7f, 8f }, 8f), Arguments.of(new float[] { 4f, 1f, 3f, 2f, 5f, 6f, 7f, 8f, 9f }, 9f));
        }

        @ParameterizedTest(name = "arity {0}: max propagates NaN and prefers +0.0f at every position")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void max_allArities_propagatesNaNAndPrefersPositiveZeroAtEveryPosition(int arity) {
            for (int pos = 0; pos < arity; pos++) {
                float[] withNaN = new float[arity];
                Arrays.fill(withNaN, 1.0f);
                withNaN[pos] = Float.NaN;
                assertTrue(Float.isNaN(createWithOf(withNaN).max()), "max NaN arity=" + arity + " pos=" + pos);

                if (arity >= 2) {
                    float[] oneNegZero = new float[arity];
                    Arrays.fill(oneNegZero, 0.0f);
                    oneNegZero[pos] = -0.0f;
                    assertEquals(Float.floatToRawIntBits(0.0f), Float.floatToRawIntBits(createWithOf(oneNegZero).max()),
                            "max +0.0f arity=" + arity + " pos=" + pos);

                    float[] onePosZero = new float[arity];
                    Arrays.fill(onePosZero, -0.0f);
                    onePosZero[pos] = 0.0f;
                    assertEquals(Float.floatToRawIntBits(0.0f), Float.floatToRawIntBits(createWithOf(onePosZero).max()),
                            "max2 +0.0f arity=" + arity + " pos=" + pos);
                }
            }
        }

        @Test
        void max_emptyTuple_throwsNoSuchElementException() {
            FloatTuple0 concrete = FloatTuple.of();
            FloatTuple<?> base = concrete;

            assertThrows(NoSuchElementException.class, concrete::max);
            assertThrows(NoSuchElementException.class, base::max);
        }
    }

    @Nested
    class SumTests {

        @ParameterizedTest(name = "sum {0} = {1}")
        @MethodSource("sumInputs")
        void sum_addsEveryComponent(float[] values, float expected) {
            assertEquals(expected, createWithOf(values).sum());
        }

        private static Stream<Arguments> sumInputs() {
            return Stream.of(Arguments.of(new float[] { 1.0f }, 1.0f), Arguments.of(new float[] { 3.14f }, 3.14f), Arguments.of(new float[] { 42.0f }, 42.0f),
                    Arguments.of(new float[] { 1.5f, 2.5f }, 4.0f), Arguments.of(new float[] { 1.5f, 2.5f, 3.0f }, 7.0f),
                    Arguments.of(new float[] { -1.0f, -2.0f, -3.0f }, -6.0f), Arguments.of(new float[] { 0.0f, 0.0f, 0.0f }, 0.0f),
                    Arguments.of(new float[] { 1.0f, 2.0f, 3.0f, 4.0f }, 10.0f), Arguments.of(new float[] { -2.0f, 0.0f, 5.0f, -1.0f, 3.0f }, 5.0f),
                    Arguments.of(new float[] { 1.0f, 2.0f, 3.0f, 4.0f, 5.0f }, 15.0f), Arguments.of(new float[] { 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f }, 21.0f),
                    Arguments.of(new float[] { 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f }, 45.0f));
        }

        @Test
        void sum_emptyTuple_returnsZero() {
            FloatTuple0 concrete = FloatTuple.of();
            FloatTuple<?> base = concrete;

            assertEquals(Float.floatToRawIntBits(0.0f), Float.floatToRawIntBits(concrete.sum()));
            assertEquals(Float.floatToRawIntBits(0.0f), Float.floatToRawIntBits(base.sum()));
        }

        @Test
        void sum_nonFiniteInputs_propagateNaNAndHandleInfinities() {
            assertTrue(Float.isNaN(FloatTuple.of(1.0f, Float.NaN).sum()));
            assertTrue(Float.isNaN(FloatTuple.of(1.0f, 2.0f, Float.NaN).sum()));
            assertTrue(Float.isNaN(FloatTuple.of(Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY).sum()));
        }

        @Test
        void sum_pair_roundsBothSidesOfEachPowerOfTwo() {
            // The spacing just below a power of two is half that above it. Start where both
            // midpoints can be represented as float offsets from the power of two.
            for (int exponent = Float.MIN_EXPONENT + 2; exponent <= Float.MAX_EXPONENT; exponent++) {
                final float power = Math.scalb(1f, exponent);
                final float above = Math.ulp(power) / 2;
                final float below = above / 2;

                assertEquals(power, FloatTuple.of(power, above).sum());
                assertEquals(Math.nextUp(power), FloatTuple.of(power, Math.nextUp(above)).sum());
                assertEquals(power, FloatTuple.of(power, -below).sum());
                assertEquals(Math.nextDown(power), FloatTuple.of(power, -Math.nextUp(below)).sum());
            }
        }

        @Test
        void sum_isCompensatedNotLeftToRight() {
            final float big = Float.parseFloat("16777216");
            final float one = 1f;
            assertEquals(1.6777218E7f, FloatTuple.of(big, one, one).sum());
            assertEquals(1.6777216E7f, big + one + one, "plain left-to-right addition loses both units");

            // The double accumulator also avoids intermediate float overflow before cancellation.
            assertEquals(Float.MAX_VALUE, FloatTuple.of(Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE).sum());
            assertEquals(-Float.MAX_VALUE, FloatTuple.of(-Float.MAX_VALUE, -Float.MAX_VALUE, Float.MAX_VALUE).sum());
        }

        @Test
        void sum_narrowingCompensatedTotalRoundsAgain() {
            // The double total drops 2^-60 and lands on the float midpoint 1 + 2^-24, which narrows to even (1.0f).
            assertEquals(1.0f, FloatTuple.of(1.0f, 0x1p-24f, 0x1p-60f).sum());
            assertEquals(Math.nextUp(1.0f), (float) (1.0 + 0x1p-24 + 0x1p-52), "a total just above the midpoint rounds up");
        }

        @Test
        void sum_losesSignOfZeroBeyondArityOne() {
            assertEquals(Float.floatToRawIntBits(-0.0f), Float.floatToRawIntBits(FloatTuple.of(-0.0f).sum()));
            assertEquals(Float.floatToRawIntBits(0.0f), Float.floatToRawIntBits(FloatTuple.of(-0.0f, -0.0f).sum()));
            final float negZero = Float.parseFloat("-0.0");
            assertEquals(Float.floatToRawIntBits(-0.0f), Float.floatToRawIntBits(negZero + negZero));
        }

        @Test
        void sum_roundsToInfinityOnlyAtOverflowMidpoint() {
            // The spacing at Float.MAX_VALUE is 2^104. Straddle the half-step with adjacent floats.
            final float belowHalfStep = Math.nextDown(0x1p103f);
            for (final float sign : new float[] { -1f, 1f }) {
                final float largest = sign * Float.MAX_VALUE;
                final FloatTuple<?> below = FloatTuple.of(largest, sign * belowHalfStep);
                final FloatTuple<?> midpoint = FloatTuple.of(largest, sign * 0x1p103f);
                assertEquals((double) largest + sign * belowHalfStep, below.sumToDouble());
                assertEquals(largest, below.sum());
                assertEquals(largest + sign * 0x1p103d, midpoint.sumToDouble());
                assertEquals(sign * Float.POSITIVE_INFINITY, midpoint.sum());
            }
        }

        @Test
        void sum_overflowDependsOnRoundedDoubleTotal() {
            // The exact total is 2^70 below the overflow midpoint, but its nearest double is the midpoint itself.
            final float[] values = { Float.MAX_VALUE, 0x1p103f, -0x1p70f };
            final FloatTuple<?> tuple = FloatTuple.of(values[0], values[1], values[2]);

            assertEquals(Float.MAX_VALUE + 0x1p103d, tuple.sumToDouble());
            assertEquals(Float.POSITIVE_INFINITY, tuple.sum());
            assertEquals(N.sum(values), tuple.sum());
        }

        @Test
        void sumAndAverage_pair_matchNBitForBit() {
            float[][] pairs = { { -0.0f, -0.0f }, { 0.0f, -0.0f }, { -0.0f, 0.0f }, { 0.0f, 0.0f }, { Float.MAX_VALUE, Float.MAX_VALUE },
                    { Float.MAX_VALUE, -Float.MAX_VALUE }, { Float.MAX_VALUE, Float.MIN_VALUE }, { 1.0f, Float.MIN_VALUE }, { 1.0f, 2.5f }, { Float.NaN, 1.0f },
                    { 1.0f, Float.NaN }, { Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY }, { Float.POSITIVE_INFINITY, 1.0f },
                    { Float.NEGATIVE_INFINITY, -1.0f } };

            for (float[] pair : pairs) {
                FloatTuple2 t = FloatTuple.of(pair[0], pair[1]);
                assertEquals(Float.floatToIntBits(N.sum(pair)), Float.floatToIntBits(t.sum()));
                assertEquals(Double.doubleToLongBits(N.average(pair)), Double.doubleToLongBits(t.average().getAsDouble()));
            }
        }

        @ParameterizedTest(name = "arity {0}: non-finite inputs at every position")
        @ValueSource(ints = { 3, 4, 5, 6, 7, 8, 9 })
        void sumAndAverage_nonFiniteInputsAtEveryPosition(int arity) {
            for (int position = 0; position < arity; position++) {
                float[] values = new float[arity];
                Arrays.fill(values, Float.MAX_VALUE);
                values[position] = Float.NEGATIVE_INFINITY;
                FloatTuple<?> tuple = createWithOf(values);
                assertEquals(Float.NEGATIVE_INFINITY, tuple.sum());
                assertEquals(Double.NEGATIVE_INFINITY, tuple.average().getAsDouble());

                values[(position + 1) % arity] = Float.POSITIVE_INFINITY;
                tuple = createWithOf(values);
                assertTrue(Float.isNaN(tuple.sum()));
                assertTrue(Double.isNaN(tuple.average().getAsDouble()));
            }
        }

        @ParameterizedTest(name = "arity {0}: subnormal correction survives cancellation across positions")
        @ValueSource(ints = { 3, 4, 5, 6, 7, 8, 9 })
        void sumAndAverage_keepCorrectionAcrossEachPosition(int arity) {
            for (int i = 0; i + 2 < arity; i++) {
                float[] values = new float[arity];
                values[i] = Float.MAX_VALUE;
                values[i + 1] = Float.MIN_VALUE;
                values[i + 2] = -Float.MAX_VALUE;

                FloatTuple<?> tuple = createWithOf(values);
                assertEquals(Float.MIN_VALUE, tuple.sum());
                assertEquals((double) Float.MIN_VALUE / arity, tuple.average().getAsDouble());
            }
        }

        @ParameterizedTest(name = "arity {0}: deterministic sum, sumToDouble, and average match N bit-for-bit")
        @ValueSource(ints = { 3, 4, 5, 6, 7, 8, 9 })
        void sumAndAverage_arities3To9_matchNBitForBit(int arity) {
            float[] compensated = new float[arity];
            compensated[0] = 1.0f;
            compensated[1] = 1.0e38f;
            compensated[2] = -1.0e38f;
            for (int i = 3; i < arity; i++) {
                compensated[i] = i * 0.25f;
            }
            assertSumAndAverageMatchN(compensated);

            float[] allMax = new float[arity];
            Arrays.fill(allMax, Float.MAX_VALUE);
            assertSumAndAverageMatchN(allMax);

            float[] allMin = new float[arity];
            Arrays.fill(allMin, -Float.MAX_VALUE);
            assertSumAndAverageMatchN(allMin);

            float[] negZeros = new float[arity];
            Arrays.fill(negZeros, -0.0f);
            assertSumAndAverageMatchN(negZeros);

            float nonCanonNaN = Float.intBitsToFloat(0x7fc00001);
            for (int pos = 0; pos < arity; pos++) {
                float[] withNaN = new float[arity];
                Arrays.fill(withNaN, 1.25f);
                withNaN[pos] = Float.NaN;
                assertSumAndAverageMatchN(withNaN);

                float[] withPayloadNaN = new float[arity];
                Arrays.fill(withPayloadNaN, 1.25f);
                withPayloadNaN[pos] = nonCanonNaN;
                assertSumAndAverageMatchN(withPayloadNaN);
            }
        }

        @Test
        void sumAndAverage_matchUpstreamCompensatedSummationBitForBit() {
            // Random bit patterns cover subnormals, infinities, NaN payloads, and wide magnitude ranges.
            final Random random = new Random(20261102L);
            final float[] specials = { 0.0f, -0.0f, 1.0f, -1.0f, 0x1p-24f, 16777216f, Float.MIN_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE, Float.NaN,
                    Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY };

            for (int round = 0; round < 50_000; round++) {
                final float[] values = new float[2 + round % 8];

                for (int i = 0; i < values.length; i++) {
                    values[i] = random.nextInt(4) == 0 ? specials[random.nextInt(specials.length)] : Float.intBitsToFloat(random.nextInt());
                }

                final FloatTuple<?> tuple = createWithOf(values);

                assertEquals(Float.floatToIntBits(N.sum(values)), Float.floatToIntBits(tuple.sum()), () -> Arrays.toString(values));
                assertEquals(Double.doubleToLongBits(N.average(values)), Double.doubleToLongBits(tuple.average().getAsDouble()), () -> Arrays.toString(values));
            }
        }

        private static void assertSumAndAverageMatchN(float[] values) {
            FloatTuple<?> tuple = createWithOf(values);
            assertEquals(Float.floatToIntBits(N.sum(values)), Float.floatToIntBits(tuple.sum()));
            assertEquals(Double.doubleToLongBits(N.sumToDouble(values)), Double.doubleToLongBits(tuple.sumToDouble()));
            assertEquals(Double.doubleToLongBits(N.average(values)), Double.doubleToLongBits(tuple.average().getAsDouble()));
        }
    }

    @Nested
    class SumToDoubleTests {

        @ParameterizedTest(name = "sumToDouble at arity {0}")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void sumToDouble_allArities_retainsUnitsBeyondFloatPrecision(int arity) {
            float[] values = new float[arity];
            if (arity > 0) {
                values[0] = 0x1p24f;
                Arrays.fill(values, 1, arity, 1f);
            }

            FloatTuple<?> tuple = createWithOf(values);
            double expected = arity == 0 ? 0d : 16_777_216d + (arity - 1);

            assertEquals(expected, tuple.sumToDouble());
            assertEquals((float) expected, tuple.sum());
            if (arity == 0) {
                assertTrue(tuple.average().isEmpty());
            } else {
                assertEquals(expected / arity, tuple.average().getAsDouble());
            }
        }

        @Test
        void sumToDouble_widerTotalsCanDifferWhenRoundedSumsAndMeansAreEqual() {
            final FloatTuple<?> first = FloatTuple.of(1.5f, 0x1p-52f, 0f);
            final FloatTuple<?> second = FloatTuple.of(1.5f, 0x1p-52f, 0x1p-52f);
            assertEquals(first.sum(), second.sum());
            assertEquals(first.average(), second.average());
            assertEquals(Math.nextUp(1.5d), first.sumToDouble());
            assertEquals(Math.nextUp(Math.nextUp(1.5d)), second.sumToDouble());
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("doubleTotals")
        void sumToDouble_specialValues_preservesCompensationAndSigns(String scenario, FloatTuple<?> tuple, double expected) {
            assertEquals(expected, tuple.sumToDouble(), scenario);
            assertEquals((float) expected, tuple.sum(), scenario);
            assertEquals(expected / tuple.arity(), tuple.average().getAsDouble(), scenario);
        }

        private static Stream<Arguments> doubleTotals() {
            return Stream.of(Arguments.of("single negative zero", FloatTuple.of(-0f), -0d), Arguments.of("two negative zeros", FloatTuple.of(-0f, -0f), 0d),
                    Arguments.of("positive float overflow", FloatTuple.of(Float.MAX_VALUE, Float.MAX_VALUE), 2d * Float.MAX_VALUE),
                    Arguments.of("negative float overflow", FloatTuple.of(-Float.MAX_VALUE, -Float.MAX_VALUE), -2d * Float.MAX_VALUE),
                    Arguments.of("subnormal survives cancellation", FloatTuple.of(Float.MAX_VALUE, Float.MIN_VALUE, -Float.MAX_VALUE),
                            (double) Float.MIN_VALUE),
                    Arguments.of("float midpoint", FloatTuple.of(1f, 0x1p-24f, 0x1p-60f), 1d + 0x1p-24),
                    Arguments.of("infinity", FloatTuple.of(Float.POSITIVE_INFINITY, 1f, -1f), Double.POSITIVE_INFINITY),
                    Arguments.of("opposite infinities", FloatTuple.of(Float.NEGATIVE_INFINITY, 1f, Float.POSITIVE_INFINITY), Double.NaN),
                    Arguments.of("NaN", FloatTuple.of(1f, Float.NaN, 2f, 3f), Double.NaN));
        }
    }

    @Nested
    class AverageTests {

        @ParameterizedTest(name = "average {0} = {1}")
        @MethodSource("averageInputs")
        void average_returnsArithmeticMean(float[] values, double expected) {
            assertEquals(expected, createWithOf(values).average().getAsDouble());
        }

        private static Stream<Arguments> averageInputs() {
            return Stream.of(Arguments.of(new float[] { 1.0f }, 1.0), Arguments.of(new float[] { 5.0f }, 5.0), Arguments.of(new float[] { 42.0f }, 42.0),
                    Arguments.of(new float[] { 1.0f, 2.0f }, 1.5), Arguments.of(new float[] { 1.0f, 3.0f }, 2.0),
                    Arguments.of(new float[] { 10.0f, 20.0f }, 15.0), Arguments.of(new float[] { 1.0f, 2.0f, 3.0f }, 2.0),
                    Arguments.of(new float[] { 2.0f, 4.0f, 6.0f, 8.0f, 10.0f }, 6.0), Arguments.of(new float[] { 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f }, 3.5));
        }

        @Test
        void average_emptyTuple_returnsEmptyOptional() {
            FloatTuple0 concrete = FloatTuple.of();
            FloatTuple<?> base = concrete;

            assertTrue(concrete.average().isEmpty());
            assertTrue(base.average().isEmpty());
        }

        @Test
        void average_propagatesNaN() {
            assertTrue(Double.isNaN(FloatTuple.of(1f, 2f, Float.NaN).average().getAsDouble()));
        }

        @Test
        void average_isOverflowSafeUnlikeSum() {
            assertEquals(Float.POSITIVE_INFINITY, FloatTuple.of(Float.MAX_VALUE, Float.MAX_VALUE).sum());
            assertEquals(3.4028234663852886E38, FloatTuple.of(Float.MAX_VALUE, Float.MAX_VALUE).average().getAsDouble());

            for (int len = 2; len <= 9; len++) {
                final float[] values = new float[len];
                Arrays.fill(values, Float.MAX_VALUE);
                assertEquals(Float.MAX_VALUE, createWithOf(values).average().getAsDouble(), "average for arity " + len);
            }
        }

        @Test
        void average_losesSignOfZeroBeyondArityOne() {
            assertEquals(Double.doubleToRawLongBits(-0.0), Double.doubleToRawLongBits(FloatTuple.of(-0.0f).average().getAsDouble()));
            assertEquals(Double.doubleToRawLongBits(0.0), Double.doubleToRawLongBits(FloatTuple.of(-0.0f, -0.0f).average().getAsDouble()));
        }

        @Test
        void average_finiteCancellationIsRecoveredInEitherOrder() {
            assertEquals(0.3333333333333333, FloatTuple.of(1.0f, 1.0E38f, -1.0E38f).average().getAsDouble());
            assertEquals(0.3333333333333333, FloatTuple.of(1.0E38f, -1.0E38f, 1.0f).average().getAsDouble());
            assertEquals(1.0f, FloatTuple.of(1.0f, 1.0E38f, -1.0E38f).sum());
            assertEquals(0.0f, 1.0f + 1.0E38f + -1.0E38f, "plain float addition loses the 1.0f");
        }
    }

    @Nested
    class MedianTests {

        @Test
        void median_emptyTuple_throwsNoSuchElementException() {
            FloatTuple0 concrete = FloatTuple.of();
            FloatTuple<?> base = concrete;

            assertThrows(NoSuchElementException.class, concrete::median);
            assertThrows(NoSuchElementException.class, base::median);
        }

        @Test
        void median_preservesFiniteFloatBoundaries() {
            for (int len = 2; len <= 9; len++) {
                final float[] values = new float[len];
                Arrays.fill(values, Float.MAX_VALUE);
                assertEquals(Float.MAX_VALUE, createWithOf(values).median(), "median for arity " + len);
            }

            assertEquals(-(double) Float.MAX_VALUE, FloatTuple.of(-Float.MAX_VALUE, -Float.MAX_VALUE).median());
            assertEquals(Float.MIN_VALUE, FloatTuple.of(Float.MIN_VALUE, Float.MIN_VALUE).median());
            assertEquals(Float.MAX_VALUE, FloatTuple.of(0f, Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE).median());
        }

        @Test
        void median_usesMiddlePairWhenInfinitiesArePresent() {
            final FloatTuple2 t = FloatTuple.of(Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY);
            assertTrue(Double.isNaN(t.median()));
            assertEquals(Float.NEGATIVE_INFINITY, t.lowerMedian());

            assertEquals(2.5d, FloatTuple.of(Float.NEGATIVE_INFINITY, 2f, 3f, Float.POSITIVE_INFINITY).median());
        }

        @ParameterizedTest(name = "arity {0}: odd median widens selected float exactly")
        @ValueSource(ints = { 3, 5, 7, 9 })
        void median_oddArities_widensSelectedFloatExactly(final int arity) {
            final float[] values = new float[arity];
            Arrays.fill(values, 0, arity / 2, Float.NEGATIVE_INFINITY);
            Arrays.fill(values, arity / 2, arity - 1, Float.NaN);

            for (final float middle : new float[] { -Float.MIN_VALUE, -0f, 0f, Float.MIN_VALUE, Float.MAX_VALUE, Float.POSITIVE_INFINITY, Float.NaN }) {
                values[arity - 1] = middle;
                final FloatTuple<?> tuple = createWithOf(values);

                assertEquals(middle, tuple.median());
                assertEquals(middle, tuple.lowerMedian());
            }
        }

        @Test
        void median_usesTotalOrderingSoNaNSortsLast() {
            assertEquals(3.0, FloatTuple.of(1.0f, Float.NaN, 3.0f).median());
        }

        @Test
        void median_matchesSortedOrderForAllPlacementsOfSpecialValues() {
            float alternateNaN = Float.intBitsToFloat(0xffc01234);
            float[][] pairs = { { -0.0f, +0.0f }, { Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY }, { Float.POSITIVE_INFINITY, alternateNaN },
                    { Float.MAX_VALUE, Float.NaN }, { -Float.MIN_VALUE, +0.0f } };

            for (int arity = 4; arity <= 9; arity++) {
                float[] values = new float[arity];
                for (float[] pair : pairs) {
                    for (int mask = 0; mask < 1 << arity; mask++) {
                        for (int i = 0; i < arity; i++) {
                            values[i] = pair[(mask >>> i) & 1];
                        }

                        FloatTuple<?> tuple = createWithOf(values);
                        Arrays.sort(values);
                        float lower = values[(arity - 1) / 2];
                        float upper = values[arity / 2];
                        double expected = Float.compare(lower, upper) == 0 ? lower : ((double) lower + upper) / 2d;
                        assertEquals(lower, tuple.lowerMedian());
                        assertEquals(expected, tuple.median());
                    }
                }
            }
        }

        @Test
        void median_tuple4_all24Permutations() {
            float[][] datasets = { { 1.0f, 2.0f, 3.0f, 4.0f }, { -5.0f, -5.0f, 10.0f, 10.0f }, { 7.5f, 7.5f, 7.5f, 7.5f },
                    { Float.NEGATIVE_INFINITY, -0.0f, 0.0f, Float.POSITIVE_INFINITY },
                    { Float.NEGATIVE_INFINITY, Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY }, { -0.0f, 0.0f, 1.0f, Float.NaN },
                    { Float.NEGATIVE_INFINITY, -1.0f, Float.POSITIVE_INFINITY, Float.NaN },
                    { Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE },
                    { -Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE }, { -0.0f, -0.0f, 0.0f, 0.0f }, { -0.0f, -0.0f, -0.0f, -0.0f } };

            for (float[] base : datasets) {
                float[] expected = base.clone();
                Arrays.sort(expected);
                double expectedMedian = ((double) expected[1] + (double) expected[2]) / 2d;
                float expectedLower = expected[1];

                forEachPermutation(base.clone(), 0, perm -> {
                    FloatTuple4 tuple = FloatTuple.of(perm[0], perm[1], perm[2], perm[3]);
                    assertEquals(Double.doubleToLongBits(expectedMedian), Double.doubleToLongBits(tuple.median()));
                    assertEquals(Float.floatToIntBits(expectedLower), Float.floatToIntBits(tuple.lowerMedian()));
                });
            }
        }

        @Test
        void median_tuple5_all120Permutations() {
            float[][] datasets = { { 1.0f, 2.0f, 3.0f, 4.0f, 5.0f }, { -10.0f, -10.0f, 0.0f, 5.0f, 5.0f },
                    { Float.NEGATIVE_INFINITY, -0.0f, 0.0f, Float.POSITIVE_INFINITY, Float.NaN }, { -0.0f, -0.0f, 0.0f, 0.0f, Float.NaN },
                    { Float.NaN, Float.NaN, 1.0f, -1.0f, 0.0f } };

            for (float[] base : datasets) {
                float[] expected = base.clone();
                Arrays.sort(expected);
                float expectedLower = expected[2];
                double expectedMedian = expectedLower;

                forEachPermutation(base.clone(), 0, perm -> {
                    FloatTuple5 tuple = FloatTuple.of(perm[0], perm[1], perm[2], perm[3], perm[4]);
                    assertEquals(Float.floatToIntBits(expectedLower), Float.floatToIntBits(tuple.lowerMedian()));
                    assertEquals(Double.doubleToLongBits(expectedMedian), Double.doubleToLongBits(tuple.median()));
                });
            }
        }

        private static void forEachPermutation(float[] arr, int start, Consumer<float[]> action) {
            if (start == arr.length) {
                action.accept(arr);
                return;
            }
            for (int i = start; i < arr.length; i++) {
                float tmp = arr[start];
                arr[start] = arr[i];
                arr[i] = tmp;
                forEachPermutation(arr, start + 1, action);
                arr[i] = arr[start];
                arr[start] = tmp;
            }
        }
    }

    @Nested
    class LowerMedianTests {

        @ParameterizedTest(name = "lowerMedian {0} = {1}")
        @MethodSource("lowerMedianInputs")
        void lowerMedian_selectsLowerMiddleValue(float[] values, float expected) {
            assertEquals(expected, createWithOf(values).lowerMedian());
        }

        private static Stream<Arguments> lowerMedianInputs() {
            return Stream.of(Arguments.of(new float[] { 1.0f }, 1.0f), Arguments.of(new float[] { 5.5f }, 5.5f), Arguments.of(new float[] { 42.0f }, 42.0f),
                    Arguments.of(new float[] { 1.0f, 2.0f }, 1.0f), Arguments.of(new float[] { 1.0f, Float.NaN }, 1.0f),
                    Arguments.of(new float[] { Float.NaN, 1.0f }, 1.0f), Arguments.of(new float[] { 3.5f, 1.5f, 2.5f }, 2.5f),
                    Arguments.of(new float[] { 30.0f, 10.0f, 20.0f }, 20.0f), Arguments.of(new float[] { 1.5f, 2.5f, 3.5f, 4.5f }, 2.5f),
                    Arguments.of(new float[] { 9f, 1f, 7f, 3f }, 3f), Arguments.of(new float[] { 5.0f, 1.0f, 3.0f, 2.0f, 4.0f }, 3.0f),
                    Arguments.of(new float[] { 9f, 1f, 7f, 3f, 5f, 11f }, 5f), Arguments.of(new float[] { 9f, 1f, 7f, 3f, 5f, 11f, 13f, 15f }, 7f),
                    Arguments.of(new float[] { 9f, 1f, 7f, 3f, 5f, 11f, 13f, 15f, 17f }, 9f));
        }

        @Test
        @SuppressWarnings("deprecation")
        void lowerMedian_evenAritiesDifferFromMedian() {
            assertEquals(2.0f, FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f).lowerMedian());
            assertEquals(2.5, FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f).median());
            assertEquals(3.0f, FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f).lowerMedian());
            assertEquals(3.5, FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f).median());
            assertEquals(4.0f, FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f).lowerMedian());
            assertEquals(4.5, FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f).median());
        }

        @Test
        void lowerMedian_arity3_ordersSpecialValuesLikeFloatCompare() {
            final float[] values = { Float.NaN, Float.NEGATIVE_INFINITY, -1.0f, -0.0f, 0.0f, 1.0f, Float.POSITIVE_INFINITY };

            for (final float a : values) {
                for (final float b : values) {
                    for (final float c : values) {
                        final float[] sorted = { a, b, c };
                        Arrays.sort(sorted);
                        final float actual = FloatTuple.of(a, b, c).lowerMedian();
                        assertEquals(0, Float.compare(sorted[1], actual), () -> "(" + a + ", " + b + ", " + c + ") -> " + actual);
                    }
                }
            }
        }

        @Test
        void lowerMedian_emptyTuple_throwsNoSuchElementException() {
            FloatTuple0 concrete = FloatTuple.of();
            FloatTuple<?> base = concrete;

            assertThrows(NoSuchElementException.class, concrete::lowerMedian);
            assertThrows(NoSuchElementException.class, base::lowerMedian);
        }
    }

    @Nested
    class ReversedTests {

        @ParameterizedTest(name = "arity {0}: reversed returns same instance")
        @ValueSource(ints = { 0, 1 })
        void reversed_emptyAndSingleton_returnsSameInstance(int arity) {
            float[] values = sampleValues(arity);
            FloatTuple<?> tuple = createWithOf(values);
            FloatTuple<?> reversed = tuple.reversed();

            assertSame(tuple, reversed);
            assertArrayEquals(values, reversed.toArray());
        }

        @ParameterizedTest(name = "reverse all fields at arity {0}")
        @ValueSource(ints = { 2, 3, 4, 5, 6, 7, 8, 9 })
        void reversed_preservesTypeAndReversesEveryField(int arity) {
            float[] values = sampleValues(arity);
            FloatTuple<?> tuple = createWithOf(values);
            FloatTuple<?> reversed = tuple.reversed();

            assertInstanceOf(tuple.getClass(), reversed);
            assertNotSame(tuple, reversed);
            assertArrayEquals(values, publicFields(tuple));
            float[] fields = publicFields(reversed);
            for (int i = 0; i < arity; i++) {
                assertEquals(values[arity - 1 - i], fields[i], "field " + (i + 1));
            }
        }
    }

    @Nested
    class ContainsTests {

        @ParameterizedTest(name = "arity {0}: contains checks every component")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void contains_allArities_checksEveryComponentAndRejectsMissingValue(int arity) {
            float[] values = sampleValues(arity);
            FloatTuple<?> tuple = createWithOf(values);

            for (float value : values) {
                assertTrue(tuple.contains(value), "missing component " + value);
            }
            assertFalse(tuple.contains(100.0f));
        }

        @ParameterizedTest(name = "arity {0}: NaN payloads, infinities, and signed zeros at every position")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void contains_specialValues_matchesNaNPayloadsAndDistinguishesSignedZero(int arity) {
            float nonCanonicalNaN1 = Float.intBitsToFloat(0x7fc00001);
            float nonCanonicalNaN2 = Float.intBitsToFloat(0x7fc00002);
            float[] specialValues = { Float.NaN, nonCanonicalNaN1, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY, 0.0f, -0.0f };

            for (float special : specialValues) {
                for (int pos = 0; pos < arity; pos++) {
                    float[] values = new float[arity];
                    Arrays.fill(values, 42.0f);
                    values[pos] = special;
                    FloatTuple<?> tuple = createWithOf(values);
                    String ctx = "arity=" + arity + " pos=" + pos + " special=" + special;

                    assertTrue(tuple.contains(special), ctx);
                    assertFalse(tuple.contains(2.0f), ctx);
                    if (Float.isNaN(special)) {
                        assertTrue(tuple.contains(Float.NaN), ctx + ": canonical NaN");
                        assertTrue(tuple.contains(nonCanonicalNaN1), ctx + ": payload 1 NaN");
                        assertTrue(tuple.contains(nonCanonicalNaN2), ctx + ": payload 2 NaN");
                    } else if (special == 0.0f) {
                        assertFalse(tuple.contains(-special), ctx + ": opposite signed zero");
                        assertFalse(tuple.contains(Float.NaN), ctx + ": NaN mismatch");
                        assertFalse(tuple.contains(nonCanonicalNaN1), ctx + ": non-canonical NaN mismatch");
                    }
                }
            }
        }
    }

    @Nested
    class ToArrayTests {

        @ParameterizedTest(name = "arity {0}: toArray returns independent copy")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void toArray_allArities_returnsIndependentCopyWithElementsInOrder(int arity) {
            float[] values = sampleValues(arity);
            FloatTuple<?> tuple = createWithOf(values);

            float[] first = tuple.toArray();
            float[] second = tuple.toArray();

            assertNotNull(first);
            assertNotSame(first, second);
            assertArrayEquals(values, first);
            assertArrayEquals(values, second);

            if (arity > 0) {
                first[0] = 999.0f;
                assertArrayEquals(values, second);
                assertArrayEquals(values, tuple.toArray());
                assertArrayEquals(values, publicFields(tuple));
            }
        }
    }

    @Nested
    class ToListTests {

        @ParameterizedTest(name = "arity {0}: toList returns independent list")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void toList_allArities_returnsIndependentListWithElementsInOrder(int arity) {
            float[] values = sampleValues(arity);
            FloatTuple<?> tuple = createWithOf(values);

            FloatList first = tuple.toList();
            FloatList second = tuple.toList();

            assertNotNull(first);
            assertNotSame(first, second);
            assertEquals(arity, first.size());
            for (int i = 0; i < arity; i++) {
                assertEquals(values[i], first.get(i));
            }

            if (arity > 0) {
                first.set(0, 999.0f);
            }
            first.add(1000.0f);
            assertEquals(arity, second.size());
            assertArrayEquals(values, tuple.toArray());
        }
    }

    @Nested
    class ForEachTests {

        @ParameterizedTest(name = "arity {0}: forEach visits components in order")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void forEach_allArities_visitsEveryComponentInOrder(int arity) {
            float[] values = sampleValues(arity);
            FloatTuple<?> tuple = createWithOf(values);
            List<Float> visited = new ArrayList<>();

            tuple.forEach(visited::add);

            assertEquals(arity, visited.size());
            for (int i = 0; i < arity; i++) {
                assertEquals(values[i], visited.get(i));
            }
        }
    }

    @Nested
    class StreamTests {

        @ParameterizedTest(name = "arity {0}: stream preserves order, count, and sum")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void stream_allArities_preservesElementsOrderCountAndSum(int arity) {
            float[] values = sampleValues(arity);
            FloatTuple<?> tuple = createWithOf(values);
            double expectedSum = arity * (arity + 1) / 2.0;

            assertArrayEquals(values, tuple.stream().toArray());
            assertEquals(arity, tuple.stream().count());
            assertEquals(expectedSum, tuple.stream().sum());
        }

        @Test
        void stream_pipelineOperations_filterAndMax() {
            FloatTuple3 triple = FloatTuple.of(1.5f, 2.5f, 3.5f);
            assertEquals(2L, triple.stream().filter(f -> f > 2.0f).count());

            FloatTuple5 tuple5 = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f);
            assertEquals(5.0f, tuple5.stream().max().getAsFloat());
        }

        @ParameterizedTest(name = "arity {0}: stream is isolated from toArray mutations")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void stream_allArities_isolatedFromToArrayMutations(int arity) {
            float[] input = new float[arity];
            for (int i = 0; i < arity; i++) {
                input[i] = i * 1.5f - 3.0f;
            }

            FloatTuple<?> tuple = createWithOf(input);
            final var stream = tuple.stream();
            float[] exported = tuple.toArray();
            exported[0] = Float.NaN;

            assertArrayEquals(input, stream.toArray());
            assertArrayEquals(input, tuple.toArray());
        }
    }

    @Nested
    class AcceptTests {

        @Test
        void accept_wholeTupleConsumer_passesTupleOnce() {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            List<FloatTuple3> captured = new ArrayList<>();

            tuple.accept(captured::add);

            assertEquals(1, captured.size());
            assertSame(tuple, captured.get(0));
        }

        @Test
        void accept_pairConsumer_passesComponentsInOrderOnce() {
            FloatTuple2 tuple = FloatTuple.of(3.0f, 4.0f);
            List<Float> captured = new ArrayList<>();
            float[] sum = { 0.0f };

            tuple.accept((a, b) -> {
                captured.add(a);
                captured.add(b);
                sum[0] = a + b;
            });

            assertEquals(List.of(3.0f, 4.0f), captured);
            assertEquals(7.0f, sum[0]);
        }

        @Test
        void accept_tripleConsumer_passesComponentsInOrderOnce() {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            List<Float> captured = new ArrayList<>();
            float[] sum = { 0.0f };

            tuple.accept((a, b, c) -> {
                captured.add(a);
                captured.add(b);
                captured.add(c);
                sum[0] = a + b + c;
            });

            assertEquals(List.of(1.0f, 2.0f, 3.0f), captured);
            assertEquals(6.0f, sum[0]);
        }
    }

    @Nested
    class MapTests {

        @Test
        void map_wholeTupleFunction_transformsTuple() {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            float sum = tuple.map(t -> t._1 + t._2 + t._3);
            assertEquals("Sum: 6.0", tuple.map(t -> "Sum: " + (t._1 + t._2 + t._3)));
            assertEquals(6.0f, sum);
        }

        @Test
        void map_pair_appliesPrimitiveBiFunction() {
            FloatTuple2 tuple = FloatTuple.of(3.0f, 4.0f);
            float product = tuple.map((a, b) -> a * b);
            assertEquals(12.0f, product);
            assertEquals("test", tuple.map((a, b) -> "test"));
        }

        @Test
        void map_triple_appliesPrimitiveTriFunction() {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            float product = tuple.map((a, b, c) -> a * b * c);
            assertEquals(6.0f, product);
            assertEquals("test", tuple.map((a, b, c) -> "test"));
        }
    }

    @Nested
    class FilterTests {

        @Test
        void filter_wholeTuplePredicate_returnsTupleOnlyWhenPredicateMatches() {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);

            Optional<FloatTuple3> matched = tuple.filter(t -> t._1 == 1.0f);
            assertTrue(matched.isPresent());
            assertSame(tuple, matched.get());

            assertFalse(tuple.filter(t -> t._1 == 99.0f).isPresent());
        }

        @Test
        void filter_pair_returnsTupleOnlyWhenPredicateMatches() {
            FloatTuple2 tuple = FloatTuple.of(3.0f, 4.0f);

            Optional<FloatTuple2> matched = tuple.filter((a, b) -> a + b > 5.0f);
            assertTrue(matched.isPresent());
            assertSame(tuple, matched.get());

            assertFalse(tuple.filter((a, b) -> a + b > 10.0f).isPresent());
            assertFalse(tuple.filter((a, b) -> a > b).isPresent());
            assertFalse(FloatTuple.of(1.0f, 1.0f).filter((a, b) -> a + b > 5.0f).isPresent());
        }

        @Test
        void filter_triple_returnsTupleOnlyWhenPredicateMatches() {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);

            Optional<FloatTuple3> matched = tuple.filter((a, b, c) -> a + b + c > 5.0f);
            assertTrue(matched.isPresent());
            assertSame(tuple, matched.get());

            assertFalse(tuple.filter((a, b, c) -> a + b + c > 10.0f).isPresent());
            assertFalse(tuple.filter((a, b, c) -> a > b).isPresent());
        }
    }

    @Nested
    class ToOptionalTests {

        @ParameterizedTest(name = "arity {0}: toOptional wraps same instance")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void toOptional_allArities_wrapsSameInstance(int arity) {
            FloatTuple<?> tuple = createWithOf(sampleValues(arity));
            Optional<?> result = tuple.toOptional();

            assertTrue(result.isPresent());
            assertSame(tuple, result.get());
        }
    }

    @Nested
    class HashCodeTests {

        @ParameterizedTest(name = "arity {0}: hashCode combines mixed element hashes and is consistent")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void hashCode_allArities_matchesMixedElementHashesAndIsConsistent(int arity) {
            float[] values = { -0f, Float.intBitsToFloat(0x7fc00001), Float.MIN_VALUE, Float.MAX_VALUE, 0f, 7f, -23f, Float.POSITIVE_INFINITY, -1.5f };
            float[] slice = Arrays.copyOf(values, arity);
            int expected = 1;
            for (int i = 0; i < arity; i++) {
                expected = 31 * expected + mixFloatHash(slice[i]);
            }

            FloatTuple<?> first = createWithOf(slice);
            FloatTuple<?> second = createWithOf(slice);

            assertEquals(expected, first.hashCode());
            assertEquals(first.hashCode(), first.hashCode());
            assertEquals(first.hashCode(), second.hashCode());
        }

        @Test
        @SuppressWarnings("deprecation")
        void hashCode_naNAndSignedZero_followValueSemantics() {
            // NaN values compare equal and must produce identical hashes regardless of payload.
            float altNaN = Float.intBitsToFloat(0x7fc00001);
            assertEquals(FloatTuple.of(Float.NaN).hashCode(), FloatTuple.of(altNaN).hashCode());
            assertEquals(FloatTuple.of(1f, Float.NaN).hashCode(), FloatTuple.of(1f, altNaN).hashCode());
            assertEquals(FloatTuple.of(Float.NaN, 2f, 3f, 4f, 5f, 6f, 7f, 8f, 9f).hashCode(), FloatTuple.of(altNaN, 2f, 3f, 4f, 5f, 6f, 7f, 8f, 9f).hashCode());

            // +0.0f and -0.0f are not equal and produce distinct hashes.
            assertNotEquals(FloatTuple.of(0.0f).hashCode(), FloatTuple.of(-0.0f).hashCode());
            assertNotEquals(FloatTuple.of(1f, 0.0f).hashCode(), FloatTuple.of(1f, -0.0f).hashCode());
            assertNotEquals(FloatTuple.of(0.0f, 1f, 2f).hashCode(), FloatTuple.of(-0.0f, 1f, 2f).hashCode());
        }

        @Test
        @SuppressWarnings("deprecation")
        void hashCode_signChangesAvoidSystematicCollisionsForEvenArities() {
            assertNotEquals(FloatTuple.of(1.0f, 2.0f).hashCode(), FloatTuple.of(-1.0f, -2.0f).hashCode());
            assertNotEquals(FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f).hashCode(), FloatTuple.of(-1.0f, -2.0f, -3.0f, -4.0f).hashCode());
            assertNotEquals(FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f).hashCode(), FloatTuple.of(-1.0f, -2.0f, -3.0f, -4.0f, -5.0f, -6.0f).hashCode());
            assertNotEquals(FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f).hashCode(),
                    FloatTuple.of(-1.0f, -2.0f, -3.0f, -4.0f, -5.0f, -6.0f, -7.0f, -8.0f).hashCode());
            assertNotEquals(FloatTuple.of(0.0f, 0.0f).hashCode(), FloatTuple.of(-0.0f, -0.0f).hashCode());
        }

        @Test
        void hashCode_hashMapBucketDistributionAvoidsClusteringOnCoordinateGrids() {
            // Simulates HashMap's (h ^ (h >>> 16)) & (cap - 1) spreading across 2,048 buckets.
            final int capacity = 2048;
            final int[] positiveBuckets = new int[capacity];
            final int[] signedBuckets = new int[capacity];

            for (int x = 0; x < 32; x++) {
                for (int y = 0; y < 32; y++) {
                    final int hPos = FloatTuple.of(x, y).hashCode();
                    positiveBuckets[(hPos ^ (hPos >>> 16)) & (capacity - 1)]++;

                    final int hSigned = FloatTuple.of(x - 16, y - 16).hashCode();
                    signedBuckets[(hSigned ^ (hSigned >>> 16)) & (capacity - 1)]++;
                }
            }

            assertGoodBucketDistribution(positiveBuckets, 700, 10);
            assertGoodBucketDistribution(signedBuckets, 700, 10);

            final int[] singleBuckets = new int[capacity];
            for (int x = 0; x < 1024; x++) {
                final int h = FloatTuple.of(x).hashCode();
                singleBuckets[(h ^ (h >>> 16)) & (capacity - 1)]++;
            }
            assertGoodBucketDistribution(singleBuckets, 700, 10);

            final int[] tripleBuckets = new int[capacity];
            for (int x = 0; x < 10; x++) {
                for (int y = 0; y < 10; y++) {
                    for (int z = 0; z < 10; z++) {
                        final int h = FloatTuple.of(x, y, z).hashCode();
                        tripleBuckets[(h ^ (h >>> 16)) & (capacity - 1)]++;
                    }
                }
            }
            assertGoodBucketDistribution(tripleBuckets, 700, 10);
        }

        @Test
        void hashCode_differentValues_distinguishesDistinctTuples() {
            assertNotEquals(FloatTuple.of(1.0f, 2.0f, 3.0f).hashCode(), FloatTuple.of(1.0f, 2.0f, 4.0f).hashCode());
        }

        private int mixFloatHash(final float value) {
            int h = Float.hashCode(value);
            h ^= h >>> 16;
            h *= 0x85ebca6b;
            return h ^ (h >>> 13);
        }

        private void assertGoodBucketDistribution(final int[] buckets, final int minOccupied, final int maxBucketSize) {
            int occupied = 0;
            int largest = 0;
            for (final int count : buckets) {
                if (count > 0) {
                    occupied++;
                    if (count > largest) {
                        largest = count;
                    }
                }
            }
            final int actualOccupied = occupied;
            final int actualLargest = largest;
            assertTrue(actualOccupied >= minOccupied, () -> "Expected >= " + minOccupied + " occupied buckets, got " + actualOccupied);
            assertTrue(actualLargest <= maxBucketSize, () -> "Expected largest bucket <= " + maxBucketSize + ", got " + actualLargest);
        }
    }

    @Nested
    class EqualsTests {

        @ParameterizedTest(name = "arity {0}: equality value contract")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void equals_allArities_obeysValueContract(int arity) {
            float[] values = sampleValues(arity);
            FloatTuple<?> tuple = createWithOf(values);
            // A separately constructed empty value verifies equality independently of the factory singleton.
            FloatTuple<?> equal = arity == 0 ? new FloatTuple0() : createWithOf(values);
            FloatTuple<?> third = arity == 0 ? new FloatTuple0() : createWithOf(values);

            assertNotSame(tuple, equal);
            assertNotSame(equal, third);
            assertTrue(tuple.equals(tuple));
            assertTrue(tuple.equals(equal));
            assertTrue(equal.equals(tuple));
            assertTrue(equal.equals(third));
            assertTrue(tuple.equals(third), "equality must be transitive");
            assertEquals(tuple.hashCode(), equal.hashCode());
            assertFalse(tuple.equals(null));
            assertFalse(tuple.equals(new Object()));
            assertFalse(tuple.equals("not a tuple"));

            for (int i = 0; i < arity; i++) {
                float[] changed = values.clone();
                changed[i] = 100.0f;
                FloatTuple<?> different = createWithOf(changed);
                assertFalse(tuple.equals(different), "component " + i);
                assertFalse(different.equals(tuple), "component " + i);
            }

            for (int otherArity = 0; otherArity <= 9; otherArity++) {
                if (otherArity != arity) {
                    FloatTuple<?> differentArity = createWithOf(Arrays.copyOf(values, otherArity));
                    assertFalse(tuple.equals(differentArity), "different arity " + otherArity);
                    assertFalse(differentArity.equals(tuple), "reverse comparison with arity " + otherArity);
                }
            }
        }

        @ParameterizedTest(name = "arity {0}: special values at every position")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void equals_specialValues_preservesFloatingPointValueSemantics(int arity) {
            float[] specialValues = { Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY, 0.0f, -0.0f };
            for (float special : specialValues) {
                for (int position = 0; position < arity; position++) {
                    float[] values = new float[arity];
                    Arrays.fill(values, 42.0f);
                    values[position] = special;
                    FloatTuple<?> tuple = createWithOf(values);
                    String scenario = "component " + position + ": " + special;
                    float[] matchingValues = values.clone();
                    if (Float.isNaN(special)) {
                        matchingValues[position] = Float.intBitsToFloat(0x7fc00001);
                    }
                    FloatTuple<?> equal = createWithOf(matchingValues);
                    assertTrue(tuple.equals(equal), scenario);
                    assertTrue(equal.equals(tuple), scenario + ": reverse comparison");
                    assertEquals(tuple.hashCode(), equal.hashCode(), scenario);
                    matchingValues[position] = special == 0.0f ? -special : 0.0f;
                    FloatTuple<?> different = createWithOf(matchingValues);
                    assertFalse(tuple.equals(different), scenario);
                    assertFalse(different.equals(tuple), scenario + ": reverse comparison");
                }
            }
        }

        @Test
        @SuppressWarnings("deprecation")
        void equals_arity9_differsInEachSingleField() {
            float[] base = { 10f, 20f, 30f, 40f, 50f, 60f, 70f, 80f, 90f };
            FloatTuple9 tuple = FloatTuple.of(base[0], base[1], base[2], base[3], base[4], base[5], base[6], base[7], base[8]);
            for (int i = 0; i < 9; i++) {
                float[] diff = base.clone();
                diff[i] = diff[i] + 1.0f;
                FloatTuple9 other = FloatTuple.of(diff[0], diff[1], diff[2], diff[3], diff[4], diff[5], diff[6], diff[7], diff[8]);
                assertNotEquals(tuple, other, "field _" + (i + 1) + " should affect equals");
                assertNotEquals(tuple.hashCode(), other.hashCode(), "field _" + (i + 1) + " should affect hashCode");
            }
        }
    }

    @Nested
    class ToStringTests {

        @ParameterizedTest(name = "formats {0} as {1}")
        @MethodSource("formattedValues")
        void toString_allArities_formatsParenthesizedComponents(float[] values, String expected) {
            assertEquals(expected, createWithOf(values).toString());
        }

        private static Stream<Arguments> formattedValues() {
            return Stream.of(Arguments.of(new float[0], "()"), Arguments.of(new float[] { 5.5f }, "(5.5)"),
                    Arguments.of(new float[] { 1.5f, 2.5f }, "(1.5, 2.5)"), Arguments.of(new float[] { 1.5f, 2.5f, 3.5f }, "(1.5, 2.5, 3.5)"),
                    Arguments.of(new float[] { 1.0f, 2.0f, 3.0f, 4.0f }, "(1.0, 2.0, 3.0, 4.0)"),
                    Arguments.of(new float[] { 1.0f, 2.0f, 3.0f, 4.0f, 5.0f }, "(1.0, 2.0, 3.0, 4.0, 5.0)"),
                    Arguments.of(new float[] { 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f }, "(1.0, 2.0, 3.0, 4.0, 5.0, 6.0)"),
                    Arguments.of(new float[] { 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f }, "(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0)"),
                    Arguments.of(new float[] { 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f }, "(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0)"),
                    Arguments.of(new float[] { 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f }, "(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0, 9.0)"));
        }
    }

    @Nested
    class ContractTests {

        @ParameterizedTest(name = "arity {0}: default exports are detached")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        @SuppressWarnings("deprecation")
        void defaultConstructors_exportDefaultValuesInIndependentArrays(int arity) {
            FloatTuple<?> tuple = switch (arity) {
                case 0 -> new FloatTuple0();
                case 1 -> new FloatTuple1();
                case 2 -> new FloatTuple2();
                case 3 -> new FloatTuple3();
                case 4 -> new FloatTuple4();
                case 5 -> new FloatTuple5();
                case 6 -> new FloatTuple6();
                case 7 -> new FloatTuple7();
                case 8 -> new FloatTuple8();
                case 9 -> new FloatTuple9();
                default -> throw new IllegalArgumentException("Unsupported tuple arity: " + arity);
            };
            float[] expected = new float[arity];
            float[] first = tuple.toArray();
            float[] second = tuple.toArray();

            assertEquals(arity, tuple.arity());
            assertArrayEquals(expected, first);
            assertArrayEquals(expected, second);
            assertNotSame(first, second);
            if (arity > 0) {
                first[0] = 1.0f;
                assertArrayEquals(expected, second, "each export must have independent storage");
                assertArrayEquals(expected, tuple.toArray(), "mutating an export must not affect the tuple");
            }
        }

        @Test
        void baseType_dispatchesOperationsPolymorphically() {
            final FloatTuple<?> tuple = FloatTuple.of(4.5f, 1.5f, 3.5f, 2.5f);
            final float[] copy = tuple.toArray();
            copy[0] = 99.5f;

            assertEquals(1.5f, tuple.min());
            assertEquals(4.5f, tuple.max());
            assertEquals(2.5f, tuple.lowerMedian());
            assertEquals(3.0, tuple.median());
            assertEquals(12.0f, tuple.sum());
            assertEquals(12.0, tuple.sumToDouble());
            assertEquals(3.0, tuple.average().getAsDouble());
            assertTrue(tuple.contains(3.5f));
            assertFalse(tuple.contains(8.5f));
            assertEquals(4.5f, tuple.toArray()[0]);
            assertTrue(tuple.equals(FloatTuple.of(4.5f, 1.5f, 3.5f, 2.5f)));
            assertFalse(tuple.equals(FloatTuple.of(4.5f, 1.5f, 3.5f, 9.5f)));
            assertFalse(tuple.equals(null));
            assertEquals("(4.5, 1.5, 3.5, 2.5)", tuple.toString());
        }
    }

    @SuppressWarnings("deprecation")
    private static FloatTuple<?> createWithOf(float[] values) {
        return switch (values.length) {
            case 0 -> FloatTuple.of();
            case 1 -> FloatTuple.of(values[0]);
            case 2 -> FloatTuple.of(values[0], values[1]);
            case 3 -> FloatTuple.of(values[0], values[1], values[2]);
            case 4 -> FloatTuple.of(values[0], values[1], values[2], values[3]);
            case 5 -> FloatTuple.of(values[0], values[1], values[2], values[3], values[4]);
            case 6 -> FloatTuple.of(values[0], values[1], values[2], values[3], values[4], values[5]);
            case 7 -> FloatTuple.of(values[0], values[1], values[2], values[3], values[4], values[5], values[6]);
            case 8 -> FloatTuple.of(values[0], values[1], values[2], values[3], values[4], values[5], values[6], values[7]);
            case 9 -> FloatTuple.of(values[0], values[1], values[2], values[3], values[4], values[5], values[6], values[7], values[8]);
            default -> throw new IllegalArgumentException("Unsupported tuple arity: " + values.length);
        };
    }

    @SuppressWarnings("deprecation")
    private static float[] publicFields(FloatTuple<?> tuple) {
        return switch (tuple) {
            case FloatTuple0 t -> new float[0];
            case FloatTuple1 t -> new float[] { t._1 };
            case FloatTuple2 t -> new float[] { t._1, t._2 };
            case FloatTuple3 t -> new float[] { t._1, t._2, t._3 };
            case FloatTuple4 t -> new float[] { t._1, t._2, t._3, t._4 };
            case FloatTuple5 t -> new float[] { t._1, t._2, t._3, t._4, t._5 };
            case FloatTuple6 t -> new float[] { t._1, t._2, t._3, t._4, t._5, t._6 };
            case FloatTuple7 t -> new float[] { t._1, t._2, t._3, t._4, t._5, t._6, t._7 };
            case FloatTuple8 t -> new float[] { t._1, t._2, t._3, t._4, t._5, t._6, t._7, t._8 };
            case FloatTuple9 t -> new float[] { t._1, t._2, t._3, t._4, t._5, t._6, t._7, t._8, t._9 };
        };
    }

    private static float[] sampleValues(int arity) {
        float[] values = { 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f };
        return Arrays.copyOf(values, arity);
    }
}
