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

import java.math.BigDecimal;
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

import com.landawn.abacus.util.DoubleTuple.DoubleTuple0;
import com.landawn.abacus.util.DoubleTuple.DoubleTuple1;
import com.landawn.abacus.util.DoubleTuple.DoubleTuple2;
import com.landawn.abacus.util.DoubleTuple.DoubleTuple3;
import com.landawn.abacus.util.DoubleTuple.DoubleTuple4;
import com.landawn.abacus.util.DoubleTuple.DoubleTuple5;
import com.landawn.abacus.util.DoubleTuple.DoubleTuple6;
import com.landawn.abacus.util.DoubleTuple.DoubleTuple7;
import com.landawn.abacus.util.DoubleTuple.DoubleTuple8;
import com.landawn.abacus.util.DoubleTuple.DoubleTuple9;
import com.landawn.abacus.util.u.Optional;

class DoubleTupleTest {

    private static final double DELTA = 0.0001;

    @Nested
    class OfTests {

        @Test
        void of_noArgs_returnsSharedEmptyTuple() {
            DoubleTuple0 first = DoubleTuple.of();
            DoubleTuple0 second = DoubleTuple.of();

            assertSame(first, second);
            assertEquals(0, first.arity());
            assertArrayEquals(new double[0], first.toArray());
        }

        @ParameterizedTest(name = "of {0}")
        @MethodSource("factoryInputs")
        void of_allArities_preservesFieldsAndOrder(double[] values) {
            DoubleTuple<?> tuple = createWithOf(values);

            assertEquals(values.length, tuple.arity());
            assertArrayEquals(values, publicFields(tuple));
            assertArrayEquals(values, tuple.toArray());
        }

        private static Stream<double[]> factoryInputs() {
            return Stream.of(new double[] { 1.0 }, new double[] { 3.14 }, new double[] { 1.0, 2.0 }, new double[] { 1.5, 2.5 }, new double[] { 1.0, 2.0, 3.0 },
                    new double[] { 1.5, 2.5, 3.5 }, new double[] { 1.0, 2.0, 3.0, 4.0 }, new double[] { 1.5, 2.5, 3.5, 4.5 },
                    new double[] { 1.0, 2.0, 3.0, 4.0, 5.0 }, new double[] { 1.5, 2.5, 3.5, 4.5, 5.5 }, new double[] { 1.0, 2.0, 3.0, 4.0, 5.0, 6.0 },
                    new double[] { 1.5, 2.5, 3.5, 4.5, 5.5, 6.5 }, new double[] { 1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0 },
                    new double[] { 1.5, 2.5, 3.5, 4.5, 5.5, 6.5, 7.5 }, new double[] { 1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0 },
                    new double[] { 1.5, 2.5, 3.5, 4.5, 5.5, 6.5, 7.5, 8.5 }, new double[] { 1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0, 9.0 },
                    new double[] { 1.5, 2.5, 3.5, 4.5, 5.5, 6.5, 7.5, 8.5, 9.5 });
        }

        @Test
        void of_preservesNaNComponent() {
            DoubleTuple1 tuple = DoubleTuple.of(Double.NaN);
            assertTrue(Double.isNaN(tuple._1));
        }
    }

    @Nested
    @SuppressWarnings("deprecation")
    class FromTests {

        @ParameterizedTest(name = "from {0}")
        @NullAndEmptySource
        void from_nullOrEmpty_returnsZeroArityTuple(double[] values) {
            DoubleTuple0 tuple = assertInstanceOf(DoubleTuple0.class, DoubleTuple.from(values));
            assertEquals(0, tuple.arity());
        }

        @ParameterizedTest(name = "from {0}")
        @MethodSource("arrayInputs")
        void from_selectsArityAndPreservesEveryField(double[] values, Class<? extends DoubleTuple<?>> expectedType) {
            double[] source = values.clone();
            DoubleTuple<?> tuple = assertInstanceOf(expectedType, DoubleTuple.from(source));
            source[0] = 999.0;

            assertEquals(values.length, tuple.arity());
            assertArrayEquals(values, publicFields(tuple));
        }

        private static Stream<Arguments> arrayInputs() {
            return Stream.of(Arguments.of(new double[] { 5.5 }, DoubleTuple1.class), Arguments.of(new double[] { 1.1, 2.2 }, DoubleTuple2.class),
                    Arguments.of(new double[] { 1.0, 2.0, 3.0 }, DoubleTuple3.class), Arguments.of(new double[] { 1.0, 2.0, 3.0, 4.0 }, DoubleTuple4.class),
                    Arguments.of(new double[] { 1.0, 2.0, 3.0, 4.0, 5.0 }, DoubleTuple5.class),
                    Arguments.of(new double[] { 1.0, 2.0, 3.0, 4.0, 5.0, 6.0 }, DoubleTuple6.class),
                    Arguments.of(new double[] { 1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0 }, DoubleTuple7.class),
                    Arguments.of(new double[] { 1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0 }, DoubleTuple8.class),
                    Arguments.of(new double[] { 1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0, 9.0 }, DoubleTuple9.class));
        }

        @ParameterizedTest(name = "from {0}")
        @MethodSource("oversizedInputs")
        void from_tenElements_rejectsUnsupportedArity(double[] values) {
            assertThrows(IllegalArgumentException.class, () -> DoubleTuple.from(values));
        }

        private static Stream<double[]> oversizedInputs() {
            return Stream.of(new double[10], new double[] { 1, 2, 3, 4, 5, 6, 7, 8, 9, 10 });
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
        void min_returnsSmallestComponent(double[] values, double expected) {
            assertEquals(expected, createWithOf(values).min());
        }

        private static Stream<Arguments> minInputs() {
            return Stream.of(Arguments.of(new double[] { 1.0 }, 1.0), Arguments.of(new double[] { 3.14 }, 3.14), Arguments.of(new double[] { 42.0 }, 42.0),
                    Arguments.of(new double[] { 2.5, 1.5 }, 1.5), Arguments.of(new double[] { Double.MIN_VALUE, Double.MAX_VALUE }, Double.MIN_VALUE),
                    Arguments.of(new double[] { Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY }, Double.NEGATIVE_INFINITY),
                    Arguments.of(new double[] { 1.0000001, 1.0000002 }, 1.0000001), Arguments.of(new double[] { 3.5, 1.5, 2.5 }, 1.5),
                    Arguments.of(new double[] { -5.0, -1.0, -10.0 }, -10.0), Arguments.of(new double[] { -1.0, 0.0, 1.0 }, -1.0),
                    Arguments.of(new double[] { 0.0, 0.0, 0.0 }, 0.0), Arguments.of(new double[] { 4.5, 1.5, 3.5, 2.5 }, 1.5),
                    Arguments.of(new double[] { 10.5, -3.2, 0.0, 7.1, -10.0 }, -10.0), Arguments.of(new double[] { -2.0, 0.0, 5.0, -1.0, 3.0 }, -2.0),
                    Arguments.of(new double[] { 4d, 1d, 3d, 2d, 5d, 6d }, 1d), Arguments.of(new double[] { 4d, 1d, 3d, 2d, 5d, 6d, 7d }, 1d),
                    Arguments.of(new double[] { 4d, 1d, 3d, 2d, 5d, 6d, 7d, 8d }, 1d), Arguments.of(new double[] { 4d, 1d, 3d, 2d, 5d, 6d, 7d, 8d, 9d }, 1d));
        }

        @ParameterizedTest(name = "arity {0}: min propagates NaN and prefers -0.0 at every position")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void min_allArities_propagatesNaNAndPrefersNegativeZeroAtEveryPosition(int arity) {
            for (int pos = 0; pos < arity; pos++) {
                double[] withNaN = new double[arity];
                Arrays.fill(withNaN, 1.0);
                withNaN[pos] = Double.NaN;
                assertTrue(Double.isNaN(createWithOf(withNaN).min()), "min NaN arity=" + arity + " pos=" + pos);

                if (arity >= 2) {
                    double[] oneNegZero = new double[arity];
                    Arrays.fill(oneNegZero, 0.0);
                    oneNegZero[pos] = -0.0;
                    assertEquals(Double.doubleToRawLongBits(-0.0), Double.doubleToRawLongBits(createWithOf(oneNegZero).min()),
                            "min -0.0 arity=" + arity + " pos=" + pos);

                    double[] onePosZero = new double[arity];
                    Arrays.fill(onePosZero, -0.0);
                    onePosZero[pos] = 0.0;
                    assertEquals(Double.doubleToRawLongBits(-0.0), Double.doubleToRawLongBits(createWithOf(onePosZero).min()),
                            "min2 -0.0 arity=" + arity + " pos=" + pos);
                }
            }
        }

        @Test
        void min_emptyTuple_throwsNoSuchElementException() {
            DoubleTuple0 concrete = DoubleTuple.of();
            DoubleTuple<?> base = concrete;

            assertThrows(NoSuchElementException.class, concrete::min);
            assertThrows(NoSuchElementException.class, base::min);
        }
    }

    @Nested
    class MaxTests {

        @ParameterizedTest(name = "max {0} = {1}")
        @MethodSource("maxInputs")
        void max_returnsLargestComponent(double[] values, double expected) {
            assertEquals(expected, createWithOf(values).max());
        }

        private static Stream<Arguments> maxInputs() {
            return Stream.of(Arguments.of(new double[] { 1.0 }, 1.0), Arguments.of(new double[] { 3.14 }, 3.14), Arguments.of(new double[] { 42.0 }, 42.0),
                    Arguments.of(new double[] { 1.5, 2.5 }, 2.5), Arguments.of(new double[] { Double.MIN_VALUE, Double.MAX_VALUE }, Double.MAX_VALUE),
                    Arguments.of(new double[] { Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY }, Double.POSITIVE_INFINITY),
                    Arguments.of(new double[] { 1.0000001, 1.0000002 }, 1.0000002), Arguments.of(new double[] { 3.5, 1.5, 2.5 }, 3.5),
                    Arguments.of(new double[] { -1.0, -2.0, -3.0 }, -1.0), Arguments.of(new double[] { -1.0, 0.0, 1.0 }, 1.0),
                    Arguments.of(new double[] { 0.0, 0.0, 0.0 }, 0.0), Arguments.of(new double[] { 4.5, 1.5, 3.5, 2.5 }, 4.5),
                    Arguments.of(new double[] { 10.5, -3.2, 0.0, 7.1, -10.0 }, 10.5), Arguments.of(new double[] { -2.0, 0.0, 5.0, -1.0, 3.0 }, 5.0),
                    Arguments.of(new double[] { 4d, 1d, 3d, 2d, 5d, 6d }, 6d), Arguments.of(new double[] { 4d, 1d, 3d, 2d, 5d, 6d, 7d }, 7d),
                    Arguments.of(new double[] { 4d, 1d, 3d, 2d, 5d, 6d, 7d, 8d }, 8d), Arguments.of(new double[] { 4d, 1d, 3d, 2d, 5d, 6d, 7d, 8d, 9d }, 9d));
        }

        @ParameterizedTest(name = "arity {0}: max propagates NaN and prefers +0.0 at every position")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void max_allArities_propagatesNaNAndPrefersPositiveZeroAtEveryPosition(int arity) {
            for (int pos = 0; pos < arity; pos++) {
                double[] withNaN = new double[arity];
                Arrays.fill(withNaN, 1.0);
                withNaN[pos] = Double.NaN;
                assertTrue(Double.isNaN(createWithOf(withNaN).max()), "max NaN arity=" + arity + " pos=" + pos);

                if (arity >= 2) {
                    double[] oneNegZero = new double[arity];
                    Arrays.fill(oneNegZero, 0.0);
                    oneNegZero[pos] = -0.0;
                    assertEquals(Double.doubleToRawLongBits(0.0), Double.doubleToRawLongBits(createWithOf(oneNegZero).max()),
                            "max +0.0 arity=" + arity + " pos=" + pos);

                    double[] onePosZero = new double[arity];
                    Arrays.fill(onePosZero, -0.0);
                    onePosZero[pos] = 0.0;
                    assertEquals(Double.doubleToRawLongBits(0.0), Double.doubleToRawLongBits(createWithOf(onePosZero).max()),
                            "max2 +0.0 arity=" + arity + " pos=" + pos);
                }
            }
        }

        @Test
        void max_emptyTuple_throwsNoSuchElementException() {
            DoubleTuple0 concrete = DoubleTuple.of();
            DoubleTuple<?> base = concrete;

            assertThrows(NoSuchElementException.class, concrete::max);
            assertThrows(NoSuchElementException.class, base::max);
        }
    }

    @Nested
    class SumTests {

        @ParameterizedTest(name = "sum {0} = {1}")
        @MethodSource("sumInputs")
        void sum_addsEveryComponent(double[] values, double expected) {
            assertEquals(expected, createWithOf(values).sum());
        }

        private static Stream<Arguments> sumInputs() {
            return Stream.of(Arguments.of(new double[] { 1.0 }, 1.0), Arguments.of(new double[] { 3.14 }, 3.14), Arguments.of(new double[] { 42.0 }, 42.0),
                    Arguments.of(new double[] { 1.5, 2.5 }, 4.0), Arguments.of(new double[] { 1.5, 2.5, 3.0 }, 7.0),
                    Arguments.of(new double[] { -1.0, -2.0, -3.0 }, -6.0), Arguments.of(new double[] { -1.0, 0.0, 1.0 }, 0.0),
                    Arguments.of(new double[] { 0.0, 0.0, 0.0 }, 0.0), Arguments.of(new double[] { 1.0, 2.0, 3.0, 4.0 }, 10.0),
                    Arguments.of(new double[] { -2.0, 0.0, 5.0, -1.0, 3.0 }, 5.0), Arguments.of(new double[] { 1.0, 2.0, 3.0, 4.0, 5.0 }, 15.0),
                    Arguments.of(new double[] { 1.0, 2.0, 3.0, 4.0, 5.0, 6.0 }, 21.0),
                    Arguments.of(new double[] { 1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0, 9.0 }, 45.0));
        }

        @Test
        void sum_emptyTuple_returnsZero() {
            DoubleTuple0 concrete = DoubleTuple.of();
            DoubleTuple<?> base = concrete;

            assertEquals(Double.doubleToRawLongBits(0.0), Double.doubleToRawLongBits(concrete.sum()));
            assertEquals(Double.doubleToRawLongBits(0.0), Double.doubleToRawLongBits(base.sum()));
        }

        @ParameterizedTest(name = "exceptional sum and mean at arity {0}")
        @ValueSource(ints = { 3, 4, 5, 6, 7, 8, 9 })
        void sumAndAverage_nonFiniteInputsTakePrecedenceOverOverflowingPrefix(int arity) {
            double[] values = new double[arity];
            Arrays.fill(values, Double.MAX_VALUE);

            values[arity - 1] = Double.NEGATIVE_INFINITY;
            DoubleTuple<?> negative = createWithOf(values);
            assertEquals(Double.NEGATIVE_INFINITY, negative.sum());
            assertEquals(Double.NEGATIVE_INFINITY, negative.average().getAsDouble());

            values[0] = Double.POSITIVE_INFINITY;
            DoubleTuple<?> oppositeSigns = createWithOf(values);
            assertTrue(Double.isNaN(oppositeSigns.sum()));
            assertTrue(Double.isNaN(oppositeSigns.average().getAsDouble()));

            values[arity - 1] = Double.POSITIVE_INFINITY;
            DoubleTuple<?> positive = createWithOf(values);
            assertEquals(Double.POSITIVE_INFINITY, positive.sum());
            assertEquals(Double.POSITIVE_INFINITY, positive.average().getAsDouble());

            values[1] = Double.longBitsToDouble(0x7ff800000000007bL);
            DoubleTuple<?> withNaN = createWithOf(values);
            assertTrue(Double.isNaN(withNaN.sum()));
            assertTrue(Double.isNaN(withNaN.average().getAsDouble()));
        }

        @Test
        void sum_compensationPreservesPrecisionLostByPlainAddition() {
            assertEquals(0.6, DoubleTuple.of(0.1, 0.2, 0.3).sum());
            assertEquals(0.6000000000000001, 0.1 + 0.2 + 0.3, "plain left-to-right addition");
            assertEquals(1.0, DoubleTuple.of(1.0E16, 1.0, -1.0E16).sum());

            final double a = Double.parseDouble("1e16");
            assertEquals(1.0E16 + 2.0, DoubleTuple.of(a, 1.0, 1.0).sum());
            assertEquals(1.0E16, a + 1.0 + 1.0, "plain left-to-right addition loses both units");
        }

        @Test
        @SuppressWarnings("deprecation")
        void sum_hugeElementsAreSummedExactlyAndRoundedOnce() {
            final double max = Double.MAX_VALUE;
            final double p = 0x1p969;

            // The running total overflows and then cancels: only an exact total keeps the 1.
            final DoubleTuple<?> transientOverflow = DoubleTuple.of(max, p, p, 1.0, -max, -p, -p);
            assertEquals(1.0, transientOverflow.sum());
            assertEquals(1.0 / 7, transientOverflow.average().getAsDouble());

            // No overflow before the 3.0, but plain compensation would drop it next to the huge values that cancel later.
            final DoubleTuple<?> smallNextToHuge = DoubleTuple.of(1e-300, max, -3.9e-7, -p, 3.0, 0x1p1023, p, -max, -0x1p1023);
            assertEquals(3.0 - 3.9e-7, smallNextToHuge.sum());
            assertEquals((3.0 - 3.9e-7) / 9, smallNextToHuge.average().getAsDouble());

            assertEquals(0.0, DoubleTuple.of(1.0E308, 1.0E308, -1.0E308, -1.0E308).sum());
            assertEquals(Double.POSITIVE_INFINITY, DoubleTuple.of(max, max).sum());
            assertEquals(max, DoubleTuple.of(max, max).average().getAsDouble());

            // Totals within a few ulps of the overflow threshold round to the correct side of it.
            assertEquals(Double.POSITIVE_INFINITY, DoubleTuple.of(4.704638986609585E21, 1.0E16, 201939.76236321786, -7978.400570849809, max, p, p, -1.0).sum());
            assertEquals(-max, DoubleTuple.of(2957.707988316688, -max, -1.0, -3.0, -p, -p).sum());
        }

        @Test
        void sum_andAverageMatchNBitForBit() {
            // Deterministic sweep across arities 2..9 covering normal, compensated cancellation, MAX_VALUE, -0.0, and NaN at every position.
            for (int arity = 2; arity <= 9; arity++) {
                double[] normal = new double[arity];
                for (int i = 0; i < arity; i++) {
                    normal[i] = (i + 1) * 0.3;
                }
                assertSumAndAverageMatchN(normal);

                if (arity >= 3) {
                    double[] compensated = new double[arity];
                    compensated[0] = 1.0;
                    compensated[1] = 1.0e100;
                    compensated[2] = -1.0e100;
                    for (int i = 3; i < arity; i++) {
                        compensated[i] = i * 0.25;
                    }
                    assertSumAndAverageMatchN(compensated);
                }

                double[] allMax = new double[arity];
                Arrays.fill(allMax, Double.MAX_VALUE);
                assertSumAndAverageMatchN(allMax);

                double[] negZeros = new double[arity];
                Arrays.fill(negZeros, -0.0);
                assertSumAndAverageMatchN(negZeros);

                for (int pos = 0; pos < arity; pos++) {
                    double[] withNaN = new double[arity];
                    Arrays.fill(withNaN, 1.5);
                    withNaN[pos] = Double.NaN;
                    assertSumAndAverageMatchN(withNaN);
                }
            }

            // 0x1p959 and nextDown(0x1p960) lie below the 2^960 threshold individually and reach it only through the running total.
            final Random random = new Random(20261113L);
            final double[] specials = { 0.0, -0.0, 1.0, -1.0, 1.0E16, -1.0E16, 0x1p959, -0x1p959, Math.nextDown(0x1p960), 0x1p969, -0x1p969, 0x1p1023,
                    Double.MAX_VALUE, -Double.MAX_VALUE, Double.MIN_VALUE, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY };

            for (int round = 0; round < 20_000; round++) {
                final double[] values = new double[2 + round % 8];

                for (int i = 0; i < values.length; i++) {
                    values[i] = random.nextInt(3) == 0 ? specials[random.nextInt(specials.length)] : Double.longBitsToDouble(random.nextLong());
                }

                assertSumAndAverageMatchN(values);
            }

            // Two distinct NaN payloads: both results must be NaN, whichever payload survives.
            final double nan1 = Double.longBitsToDouble(0x7ff8000000000001L);
            final double nan2 = Double.longBitsToDouble(0x7ff8000000000002L);
            for (final double[] values : new double[][] { { nan1, nan2 }, { nan1, 1.0, nan2 }, { 1.0, nan2, 2.0, nan1, 3.0, 4.0, 5.0, 6.0, 7.0 } }) {
                assertSumAndAverageMatchN(values);
                final DoubleTuple<?> tuple = createWithOf(values);
                assertTrue(Double.isNaN(tuple.sum()) && Double.isNaN(tuple.average().getAsDouble()), Arrays.toString(values));
            }
        }

        @Test
        void sum_compensationOverflowDoesNotCorruptFiniteTotal() {
            // The Kahan compensation term (t - sum) - y overflows here; the result must stay finite in either order.
            final double expected = -3.0E307 + Double.MAX_VALUE;
            assertTrue(Double.isFinite(expected));
            assertEquals(expected, DoubleTuple.of(-3.0E307, Double.MAX_VALUE).sum());
            assertEquals(-expected, DoubleTuple.of(3.0E307, -Double.MAX_VALUE).sum());
            assertEquals(DoubleTuple.of(Double.MAX_VALUE, -3.0E307).sum(), DoubleTuple.of(-3.0E307, Double.MAX_VALUE).sum());
            assertEquals(expected, DoubleTuple.of(-3.0E307, Double.MAX_VALUE, 1.0).sum());

            for (int n = 2; n <= 9; n++) {
                final double[] a = new double[n];
                a[0] = -3.0E307;
                a[1] = Double.MAX_VALUE;
                assertEquals(expected, createWithOf(a).sum(), "arity " + n);
            }
        }

        @Test
        void sum_finiteExactTotalIsNeverReportedAsNonFinite() {
            final Random rnd = new Random(20260922L);

            for (int iter = 0; iter < 20000; iter++) {
                final int n = 2 + rnd.nextInt(8);
                final double[] a = new double[n];
                BigDecimal exact = BigDecimal.ZERO;

                for (int i = 0; i < n; i++) {
                    a[i] = (rnd.nextBoolean() ? 1 : -1) * Double.MAX_VALUE * rnd.nextDouble();
                    exact = exact.add(new BigDecimal(a[i]));
                }

                final double sum = createWithOf(a).sum();

                if (Double.isFinite(exact.doubleValue())) {
                    assertTrue(Double.isFinite(sum), () -> Arrays.toString(a) + " -> " + sum);
                } else {
                    assertEquals(exact.doubleValue(), sum, () -> Arrays.toString(a));
                }
            }
        }

        @Test
        void sum_pairEqualsPlainAdditionInEitherOrder() {
            // Neumaier compensation adds the exact rounding error of _1 + _2 back to the rounded sum, leaving it unchanged.
            assertEquals(45.6, 15.9 + 29.7);
            assertEquals(45.6, DoubleTuple.of(29.7, 15.9).sum());
            assertEquals(45.6, DoubleTuple.of(15.9, 29.7).sum());

            final Random random = new Random(20261102L);

            for (int i = 0; i < 100_000; i++) {
                final double x = random.nextGaussian() * 100;
                final double y = random.nextGaussian() * 100;
                final double larger = Math.abs(x) >= Math.abs(y) ? x : y;
                final double smaller = larger == x ? y : x;

                assertEquals(larger + smaller, DoubleTuple.of(larger, smaller).sum());
                assertEquals(larger + smaller, DoubleTuple.of(smaller, larger).sum());
            }
        }

        @Test
        void sum_pairMatchesUpstreamCompensatedSumBitForBit() {
            final double[] specials = { 0.0, -0.0, 1.0, -1.0, 15.9, 29.7, Double.MIN_VALUE, -Double.MIN_VALUE, Double.MIN_NORMAL, 0x1p960, -0x1p960, 0x1p1023,
                    Double.MAX_VALUE, -Double.MAX_VALUE, Double.NaN, Double.longBitsToDouble(0x7ff0000000000001L), Double.POSITIVE_INFINITY,
                    Double.NEGATIVE_INFINITY };

            for (final double x : specials) {
                for (final double y : specials) {
                    assertEquals(Double.doubleToLongBits(N.sum(x, y)), Double.doubleToLongBits(DoubleTuple.of(x, y).sum()), () -> x + " + " + y);
                }
            }

            final Random random = new Random(20261125L);

            for (int i = 0; i < 200_000; i++) {
                final double x = random.nextInt(4) == 0 ? specials[random.nextInt(specials.length)] : Double.longBitsToDouble(random.nextLong());
                final double y = random.nextInt(4) == 0 ? specials[random.nextInt(specials.length)] : Double.longBitsToDouble(random.nextLong());
                final DoubleTuple2 tuple = DoubleTuple.of(x, y);

                assertEquals(Double.doubleToLongBits(N.sum(x, y)), Double.doubleToLongBits(tuple.sum()), () -> x + " + " + y);
            }
        }

        @Test
        void sum_losesSignOfZeroBeyondArityOne() {
            // Arity 1 returns the field directly and keeps -0.0; arity >= 2 uses an accumulator seeded at +0.0.
            assertEquals(Double.doubleToRawLongBits(-0.0), Double.doubleToRawLongBits(DoubleTuple.of(-0.0).sum()));
            assertEquals(Double.doubleToRawLongBits(0.0), Double.doubleToRawLongBits(DoubleTuple.of(-0.0, -0.0).sum()));
            final double negZero = Double.parseDouble("-0.0");
            assertEquals(Double.doubleToRawLongBits(-0.0), Double.doubleToRawLongBits(negZero + negZero));
        }

        @Test
        void sum_overflowAndNonFiniteElementsAreUnchangedByFallback() {
            assertEquals(Double.POSITIVE_INFINITY, DoubleTuple.of(Double.MAX_VALUE, Double.MAX_VALUE).sum());
            assertEquals(Double.NEGATIVE_INFINITY, DoubleTuple.of(-Double.MAX_VALUE, -Double.MAX_VALUE).sum());
            assertEquals(Double.POSITIVE_INFINITY, DoubleTuple.of(Double.POSITIVE_INFINITY, 1.0).sum());
            assertTrue(Double.isNaN(DoubleTuple.of(Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY).sum()));
            assertTrue(Double.isNaN(DoubleTuple.of(1.0, Double.NaN).sum()));
            assertTrue(Double.isNaN(DoubleTuple.of(1.0, 2.0, Double.NaN).sum()));
            assertTrue(Double.isNaN(DoubleTuple.of(-3.0E307, Double.MAX_VALUE, Double.NaN).sum()));
        }

        @Test
        @SuppressWarnings("deprecation")
        void sum_singleSignedInfinitySurvivesOpposingFiniteOverflow() {
            final double max = Double.MAX_VALUE;
            final double inf = Double.POSITIVE_INFINITY;

            assertEquals(-inf, DoubleTuple.of(max, max, -inf).sum());
            assertEquals(-inf, DoubleTuple.of(-inf, max, max).sum());
            assertEquals(inf, DoubleTuple.of(-max, -max, inf).sum());
            assertEquals(-inf, DoubleTuple.of(max, max, -max, -inf).sum());
            assertEquals(-inf, DoubleTuple.of(max, max, max, max, max, max, max, max, -inf).sum());

            assertTrue(Double.isNaN(DoubleTuple.of(max, inf, -inf).sum()));
            assertTrue(Double.isNaN(DoubleTuple.of(max, max, -inf, Double.NaN).sum()));
        }

        @Test
        void sum_exactSumRoundsOnceAtOverflowBoundary() {
            for (final double sign : new double[] { 1d, -1d }) {
                final double max = sign * Double.MAX_VALUE;
                final double halfStep = sign * Math.ulp(max) / 2;
                final double infinity = sign * Double.POSITIVE_INFINITY;

                // The first two terms alone overflow; the smallest correction toward zero must bring the result back into range.
                assertEquals(max, DoubleTuple.of(max, halfStep, -sign * Double.MIN_VALUE).sum());
                assertEquals(infinity, DoubleTuple.of(max, halfStep).sum());
                assertEquals(infinity, DoubleTuple.of(max, halfStep, sign * Double.MIN_VALUE).sum());
            }
        }

        @Test
        void sum_exactSumAndAverageRetainLastBitAfterCancellation() {
            for (final double sign : new double[] { 1d, -1d }) {
                final double max = sign * Double.MAX_VALUE;

                // Span both sides of the six-bit alignment limit; at the smallest exponents the residual can round to signed zero after division.
                for (final int exponent : new int[] { 1023, 1017, 1016, 0, -1020, -1021, -1022 }) {
                    final double value = Math.scalb(1.5d * sign, exponent);
                    final double adjacent = Math.nextAfter(value, 0d);
                    final double residual = value - adjacent;
                    final DoubleTuple<?> tuple = DoubleTuple.of(max, value, -max, -adjacent, -0d);

                    assertEquals(residual, tuple.sum());
                    assertEquals(residual / 5d, tuple.average().getAsDouble());
                    assertEquals(residual / 5d, tuple.reversed().average().getAsDouble());
                }
            }
        }

        @Test
        void sumAndAverage_keepSmallTermsWhenExtremeTermsCancel() {
            final double max = Double.MAX_VALUE;
            for (final double sign : new double[] { 1d, -1d }) {
                // The first two small terms straddle the six-bit alignment limit.
                for (final int shift : new int[] { 6, 7 }) {
                    final double value = Math.scalb(sign, shift);
                    final DoubleTuple<?> tuple = DoubleTuple.of(max, value, -max, sign, -2d * sign);
                    assertEquals(value - sign, tuple.sum());
                    assertEquals((value - sign) / 5d, tuple.average().getAsDouble());
                }

                final DoubleTuple<?> cancelled = DoubleTuple.of(sign, max, -sign, -max);
                assertEquals(0d, cancelled.sum());
                assertEquals(0d, cancelled.average().getAsDouble());

                final DoubleTuple<?> largeOnly = DoubleTuple.of(sign, max, -sign, max);
                assertEquals(Double.POSITIVE_INFINITY, largeOnly.sum());
                assertEquals(max / 2d, largeOnly.average().getAsDouble());
            }
        }

        @Test
        void average_roundsSubnormalRemainderOnlyOnceAfterCancellation() {
            // In units of MIN_VALUE the quotient is k + 2/3. Dividing before scaling
            // rounds it to k + 1/2, which would then round down to the even k.
            final long k = 1L << 51;
            for (final double sign : new double[] { 1d, -1d }) {
                final double value = sign * (3 * k + 2) * Double.MIN_VALUE;
                final DoubleTuple<?> tuple = DoubleTuple.of(Double.MAX_VALUE, value, -Double.MAX_VALUE);
                assertEquals(value, tuple.sum());
                assertEquals(sign * (k + 1) * Double.MIN_VALUE, tuple.average().getAsDouble());
            }
        }

        @Test
        void sum_exactTotalsCancelAcrossSixBitAlignmentBoundary() {
            for (final double sign : new double[] { 1d, -1d }) {
                final double large = sign * 0x1p1023;
                final double small = sign * 0x1p1016;
                final double tiny = sign * Double.MIN_VALUE;

                // The 2 * small term shares the long accumulator with large; both copies of -small are one exponent below its range.
                final DoubleTuple<?> tuple = DoubleTuple.of(large, -small, tiny, -large, 2 * small, -small);
                assertEquals(tiny, tuple.sum());
                assertEquals(sign * 0d, tuple.average().getAsDouble());
                assertEquals(tiny, tuple.reversed().sum());
                assertEquals(sign * 0d, tuple.reversed().average().getAsDouble());
            }
        }

        @ParameterizedTest(name = "arity {0}: rescan when only running total reaches exact-sum threshold")
        @ValueSource(ints = { 7, 8, 9 })
        void sumAndAverage_rescanWhenOnlyRunningTotalReachesThreshold(int arity) {
            for (int i = 0; i <= arity - 7; i++) {
                // Each operand lies below 2^960, but the first two additions together cross the exact-summation threshold.
                double[] values = new double[arity];
                double[] terms = { 0x1p959, 0x1p959, 1.0, 0x1p-100, -0x1p959, -0x1p959, -1.0 };
                System.arraycopy(terms, 0, values, i, terms.length);

                DoubleTuple<?> tuple = createWithOf(values);
                assertEquals(0x1p-100, tuple.sum());
                assertEquals(0x1p-100 / arity, tuple.average().getAsDouble());
            }
        }

        private static void assertSumAndAverageMatchN(double[] values) {
            DoubleTuple<?> tuple = createWithOf(values);
            // doubleToLongBits distinguishes -0.0 from 0.0 and checks non-NaN results exactly while canonicalizing NaN payloads.
            assertEquals(Double.doubleToLongBits(N.sum(values)), Double.doubleToLongBits(tuple.sum()), () -> Arrays.toString(values));
            assertEquals(Double.doubleToLongBits(N.average(values)), Double.doubleToLongBits(tuple.average().getAsDouble()), () -> Arrays.toString(values));
        }
    }

    @Nested
    class AverageTests {

        @ParameterizedTest(name = "average {0} = {1}")
        @MethodSource("averageInputs")
        void average_returnsArithmeticMean(double[] values, double expected) {
            assertEquals(expected, createWithOf(values).average().getAsDouble());
        }

        private static Stream<Arguments> averageInputs() {
            return Stream.of(Arguments.of(new double[] { 1.0 }, 1.0), Arguments.of(new double[] { 3.14 }, 3.14), Arguments.of(new double[] { 42.0 }, 42.0),
                    Arguments.of(new double[] { 1.0, 2.0 }, 1.5), Arguments.of(new double[] { 1.5, 2.5 }, 2.0), Arguments.of(new double[] { 10.0, 20.0 }, 15.0),
                    Arguments.of(new double[] { 1.0, 2.0, 3.0 }, 2.0), Arguments.of(new double[] { 0.0, 0.0, 0.0 }, 0.0),
                    Arguments.of(new double[] { 2.0, 4.0, 6.0, 8.0, 10.0 }, 6.0), Arguments.of(new double[] { 1.0, 2.0, 3.0, 4.0, 5.0, 6.0 }, 3.5));
        }

        @Test
        void average_fractionalValues_returnsApproximateMean() {
            assertEquals(0.2, DoubleTuple.of(0.1, 0.2, 0.3).average().getAsDouble(), DELTA);
        }

        @Test
        void average_emptyTuple_returnsEmptyOptional() {
            DoubleTuple0 concrete = DoubleTuple.of();
            DoubleTuple<?> base = concrete;

            assertTrue(concrete.average().isEmpty());
            assertTrue(base.average().isEmpty());
        }

        @Test
        void average_propagatesNaN() {
            assertTrue(Double.isNaN(DoubleTuple.of(1d, 2d, Double.NaN).average().getAsDouble()));
        }

        @Test
        void average_exactMeanRoundsSubnormalTiesAfterHugeCancellation() {
            final double max = Double.MAX_VALUE;
            final double min = Double.MIN_VALUE;

            for (final double sign : new double[] { 1d, -1d }) {
                // Exact means fall halfway between adjacent multiples of MIN_VALUE.
                assertEquals(sign * 0d, DoubleTuple.of(max, -max, sign * 2 * min, 0d).average().getAsDouble());
                assertEquals(sign * 2 * min, DoubleTuple.of(max, -max, sign * 6 * min, 0d).average().getAsDouble());

                final double normal = sign * Double.MIN_NORMAL;
                assertEquals(normal, DoubleTuple.of(max, -max, 4 * normal, -sign * 2 * min).average().getAsDouble());
                assertEquals(normal - sign * 2 * min, DoubleTuple.of(max, -max, 4 * normal, -sign * 6 * min).average().getAsDouble());
            }
        }

        @Test
        void average_exactMeanUsesLastBitToResolveHalfwayCasesForSixValues() {
            final double max = Double.MAX_VALUE;
            final double halfStep = 3 * Math.ulp(1d);

            // Dividing the total by six puts the result halfway between 1 and its successor; even a single subnormal breaks the tie.
            assertEquals(1d, DoubleTuple.of(max, -max, 6d, halfStep, 0d, 0d).average().getAsDouble());
            assertEquals(1d, DoubleTuple.of(max, -max, 6d, halfStep, -Double.MIN_VALUE, 0d).average().getAsDouble());
            assertEquals(Math.nextUp(1d), DoubleTuple.of(max, -max, 6d, halfStep, Double.MIN_VALUE, 0d).average().getAsDouble());
            assertEquals(Math.nextUp(Math.nextUp(1d)), DoubleTuple.of(max, -max, 6d, 3 * halfStep, 0d, 0d).average().getAsDouble());
        }

        @Test
        @SuppressWarnings("deprecation")
        void average_exactMeanDividesBeforeRoundingAlignedTotal() {
            for (final double sign : new double[] { 1d, -1d }) {
                final double max = sign * Double.MAX_VALUE;
                final double part = max / 64d;
                final DoubleTuple<?> tuple = DoubleTuple.of(max, max, max, max, max, max, max, max, part);

                // The total is exactly 513 parts, so the mean is 57 parts; rounding the aligned integer total before division loses one ulp.
                assertEquals(sign * Double.POSITIVE_INFINITY, tuple.sum());
                assertEquals(57d * part, tuple.average().getAsDouble());
            }
        }

        @Test
        void average_distinguishesNegativeZeroInputsFromNegativeUnderflow() {
            for (int len = 2; len <= 9; len++) {
                final double[] negativeZeros = new double[len];
                Arrays.fill(negativeZeros, -0.0d);
                assertEquals(Double.doubleToRawLongBits(0.0d), Double.doubleToRawLongBits(createWithOf(negativeZeros).average().getAsDouble()),
                        "zero inputs for arity " + len);

                final double[] negativeSubnormal = new double[len];
                negativeSubnormal[0] = -Double.MIN_VALUE;
                assertEquals(Double.doubleToRawLongBits(-0.0d), Double.doubleToRawLongBits(createWithOf(negativeSubnormal).average().getAsDouble()),
                        "underflow for arity " + len);
            }
        }

        @Test
        void average_isOverflowSafeUnlikeSum() {
            assertEquals(Double.POSITIVE_INFINITY, DoubleTuple.of(Double.MAX_VALUE, Double.MAX_VALUE).sum());
            assertEquals(Double.MAX_VALUE, DoubleTuple.of(Double.MAX_VALUE, Double.MAX_VALUE).average().getAsDouble());
        }

        @Test
        void average_losesSignOfZeroBeyondArityOne() {
            assertEquals(Double.doubleToRawLongBits(-0.0), Double.doubleToRawLongBits(DoubleTuple.of(-0.0).average().getAsDouble()));
            assertEquals(Double.doubleToRawLongBits(0.0), Double.doubleToRawLongBits(DoubleTuple.of(-0.0, -0.0).average().getAsDouble()));
        }

        @Test
        void average_negativeUnderflowSignFollowsComputedTotal() {
            assertEquals(Double.doubleToRawLongBits(-0.0), Double.doubleToRawLongBits(DoubleTuple.of(-Double.MIN_VALUE, 0.0).average().getAsDouble()));
            assertEquals(Double.doubleToRawLongBits(-0.0), Double.doubleToRawLongBits(DoubleTuple.of(1.0, -1.0, -Double.MIN_VALUE).average().getAsDouble()));
            // Neumaier compensation keeps -Double.MIN_VALUE, so the total is negative and the mean underflows to -0.0.
            assertEquals(-Double.MIN_VALUE, DoubleTuple.of(-1.0, -Double.MIN_VALUE, 1.0).sum());
            assertEquals(Double.doubleToRawLongBits(-0.0), Double.doubleToRawLongBits(DoubleTuple.of(-1.0, -Double.MIN_VALUE, 1.0).average().getAsDouble()));
        }

        @Test
        void average_singleSignedInfinitySurvivesOpposingFiniteOverflow() {
            final double max = Double.MAX_VALUE;
            final double inf = Double.POSITIVE_INFINITY;

            assertEquals(-inf, DoubleTuple.of(max, max, -inf).average().getAsDouble());
            assertEquals(inf, DoubleTuple.of(-max, -max, inf).average().getAsDouble());

            assertTrue(Double.isNaN(DoubleTuple.of(max, Double.NaN, -inf).average().getAsDouble()));
            assertTrue(Double.isNaN(DoubleTuple.of(max, max, inf, -inf).average().getAsDouble()));
        }

        @Test
        void average_doesNotOverflowForFiniteValues() {
            for (int len = 2; len <= 9; len++) {
                final double[] positive = new double[len];
                final double[] negative = new double[len];
                Arrays.fill(positive, Double.MAX_VALUE);
                Arrays.fill(negative, -Double.MAX_VALUE);

                assertEquals(Double.MAX_VALUE, createWithOf(positive).average().getAsDouble(), "positive average for arity " + len);
                assertEquals(-Double.MAX_VALUE, createWithOf(negative).average().getAsDouble(), "negative average for arity " + len);
            }

            assertEquals(Double.POSITIVE_INFINITY, DoubleTuple.of(Double.POSITIVE_INFINITY, 1d).average().getAsDouble());
            assertEquals(Double.NEGATIVE_INFINITY, DoubleTuple.of(Double.NEGATIVE_INFINITY, -1d).average().getAsDouble());
            assertTrue(Double.isNaN(DoubleTuple.of(Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY).average().getAsDouble()));

            final double midpoint = DoubleTuple
                    .of(Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE, 2d * Double.MIN_VALUE, Double.MIN_VALUE)
                    .average()
                    .getAsDouble();
            assertEquals(Double.doubleToRawLongBits(0d), Double.doubleToRawLongBits(midpoint));
        }

        @Test
        void average_finiteCancellationIsRecoveredInEitherOrder() {
            assertEquals(0.3333333333333333, DoubleTuple.of(1e16, 1.0, -1e16).average().getAsDouble());
            assertEquals(0.3333333333333333, DoubleTuple.of(1e16, -1e16, 1.0).average().getAsDouble());
        }

        @Test
        void average_pairHalvesPlainSumInEitherOrder() {
            assertEquals(22.8, DoubleTuple.of(15.9, 29.7).average().getAsDouble());
            assertEquals(22.8, DoubleTuple.of(15.9, 29.7).median());
            assertEquals(22.8, DoubleTuple.of(29.7, 15.9).average().getAsDouble());
        }
    }

    @Nested
    class MedianTests {

        @Test
        void median_emptyTuple_throwsNoSuchElementException() {
            DoubleTuple0 concrete = DoubleTuple.of();
            DoubleTuple<?> base = concrete;

            assertThrows(NoSuchElementException.class, concrete::median);
            assertThrows(NoSuchElementException.class, base::median);
        }

        @Test
        void median_keepsSignOfZeroWhereAverageDoesNot() {
            assertEquals(Double.doubleToRawLongBits(-0.0), Double.doubleToRawLongBits(DoubleTuple.of(-0.0, -0.0).median()));
        }

        @Test
        void median_usesMiddlePairWhenInfinitiesArePresent() {
            // Unlike a tuple containing NaN (where min/max also become NaN), min and max remain infinite here while median is NaN.
            final DoubleTuple2 t = DoubleTuple.of(Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY);
            assertEquals(Double.NEGATIVE_INFINITY, t.min());
            assertEquals(Double.POSITIVE_INFINITY, t.max());
            assertTrue(Double.isNaN(t.median()));
            assertEquals(Double.NEGATIVE_INFINITY, t.lowerMedian());

            assertTrue(Double
                    .isNaN(DoubleTuple.of(Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY).median()));

            assertEquals(2.5d, DoubleTuple.of(Double.NEGATIVE_INFINITY, 2d, 3d, Double.POSITIVE_INFINITY).median());
        }

        @Test
        void median_sameSignInfinitiesReturnThatInfinity() {
            assertEquals(Double.POSITIVE_INFINITY, DoubleTuple.of(Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY).median());
            assertEquals(Double.NEGATIVE_INFINITY, DoubleTuple.of(Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY).median());
        }

        @Test
        void median_usesTotalOrderingSoNaNSortsLast() {
            // min()/max() propagate NaN, while median() uses Double.compare ordering where NaN is largest.
            final DoubleTuple3 t = DoubleTuple.of(1.0, Double.NaN, 3.0);
            assertEquals(3.0, t.median());
            assertTrue(Double.isNaN(t.min()));
            assertTrue(Double.isNaN(t.max()));
            assertFalse(t.min() <= t.median());
        }

        @Test
        void median_doesNotOverflowOrUnderflow() {
            assertEquals(Double.MIN_VALUE, N.median(Double.MIN_VALUE, Double.MIN_VALUE));
            assertEquals(Double.MIN_VALUE, DoubleTuple.of(Double.MIN_VALUE, Double.MIN_VALUE).median());
            assertEquals(Double.doubleToRawLongBits(-Double.MIN_VALUE),
                    Double.doubleToRawLongBits(DoubleTuple.of(-Double.MIN_VALUE, -Double.MIN_VALUE).median()));
            assertEquals(Double.MAX_VALUE, DoubleTuple.of(Double.MAX_VALUE, Double.MAX_VALUE).median());
            assertEquals(Double.MAX_VALUE, DoubleTuple.of(0d, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE).median());

            assertEquals(Double.doubleToRawLongBits(0d), Double.doubleToRawLongBits(DoubleTuple.of(Double.MIN_VALUE, 0d).average().getAsDouble()));
            assertEquals(Double.doubleToRawLongBits(-0d), Double.doubleToRawLongBits(DoubleTuple.of(-Double.MIN_VALUE, 0d).average().getAsDouble()));
            assertEquals(Double.doubleToRawLongBits(0d), Double.doubleToRawLongBits(DoubleTuple.of(Double.MIN_VALUE, 0d).median()));
            assertEquals(Double.doubleToRawLongBits(-0d), Double.doubleToRawLongBits(DoubleTuple.of(-Double.MIN_VALUE, 0d).median()));
            assertEquals(Double.doubleToRawLongBits(-0d), Double.doubleToRawLongBits(DoubleTuple.of(-0d, -0d).median()));
            assertEquals(Double.doubleToRawLongBits(0d), Double.doubleToRawLongBits(DoubleTuple.of(-0d, 0d).median()));
        }

        @Test
        void median_doesNotReorderTuple() {
            final DoubleTuple4 tuple = DoubleTuple.of(4d, 1d, 3d, 2d);
            final int hashCode = tuple.hashCode();

            assertEquals(2.5d, tuple.median());
            assertArrayEquals(new double[] { 4d, 1d, 3d, 2d }, tuple.toArray());
            assertEquals(hashCode, tuple.hashCode());
            assertEquals(DoubleTuple.of(4d, 1d, 3d, 2d), tuple);
        }

        @Test
        void median_pairNaNPropagatesUnlikeLowerMedian() {
            assertTrue(Double.isNaN(DoubleTuple.of(3.0, Double.NaN).median()));
            assertEquals(3.0, DoubleTuple.of(3.0, Double.NaN).lowerMedian());
        }

        @Test
        void median_matchesSortedOrderForAllPlacementsOfSpecialValues() {
            double alternateNaN = Double.longBitsToDouble(0xfff8000000001234L);
            double[][] pairs = { { -0.0d, +0.0d }, { Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY }, { Double.POSITIVE_INFINITY, alternateNaN },
                    { Double.MAX_VALUE, Double.NaN }, { -Double.MIN_VALUE, +0.0d } };

            for (int arity = 4; arity <= 9; arity++) {
                double[] values = new double[arity];
                for (double[] pair : pairs) {
                    for (int mask = 0; mask < 1 << arity; mask++) {
                        for (int i = 0; i < arity; i++) {
                            values[i] = pair[(mask >>> i) & 1];
                        }

                        DoubleTuple<?> tuple = createWithOf(values);
                        Arrays.sort(values);
                        double lower = values[(arity - 1) / 2];
                        double upper = values[arity / 2];
                        double expected = Double.compare(lower, upper) == 0 ? lower : (lower + upper) / 2d;
                        assertEquals(lower, tuple.lowerMedian());
                        assertEquals(expected, tuple.median());
                    }
                }
            }
        }

        @Test
        void median_tuple4_all24Permutations() {
            double[][] datasets = { { 1.0, 2.0, 3.0, 4.0 }, { -5.0, -5.0, 10.0, 10.0 }, { 7.5, 7.5, 7.5, 7.5 },
                    { Double.NEGATIVE_INFINITY, -0.0, 0.0, Double.POSITIVE_INFINITY },
                    { Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY }, { -0.0, 0.0, 1.0, Double.NaN },
                    { Double.NEGATIVE_INFINITY, -1.0, Double.POSITIVE_INFINITY, Double.NaN },
                    { Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE },
                    { -Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE }, { -0.0, -0.0, 0.0, 0.0 } };

            for (double[] base : datasets) {
                double[] expected = base.clone();
                Arrays.sort(expected);
                double expectedMedian = N.median(expected[1], expected[2]);
                double expectedLower = expected[1];

                forEachPermutation(base.clone(), 0, perm -> {
                    DoubleTuple4 tuple = DoubleTuple.of(perm[0], perm[1], perm[2], perm[3]);
                    assertEquals(Double.doubleToLongBits(expectedMedian), Double.doubleToLongBits(tuple.median()));
                    assertEquals(Double.doubleToLongBits(expectedLower), Double.doubleToLongBits(tuple.lowerMedian()));
                });
            }

            assertEquals(Double.MAX_VALUE, DoubleTuple.of(Double.MAX_VALUE, 0.0, Double.MAX_VALUE, Double.MAX_VALUE).median());
            assertEquals(Double.MIN_VALUE, DoubleTuple.of(0.0, Double.MIN_VALUE, Double.MIN_VALUE, 1.0).median());
            assertEquals(Double.doubleToRawLongBits(-0.0), Double.doubleToRawLongBits(DoubleTuple.of(-0.0, -0.0, -0.0, -0.0).median()));
            assertTrue(Double
                    .isNaN(DoubleTuple.of(Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY).median()));
        }

        @Test
        void median_tuple5_all120Permutations() {
            double[][] datasets = { { 1.0, 2.0, 3.0, 4.0, 5.0 }, { -10.0, -10.0, 0.0, 5.0, 5.0 },
                    { Double.NEGATIVE_INFINITY, -0.0, 0.0, Double.POSITIVE_INFINITY, Double.NaN }, { -0.0, -0.0, 0.0, 0.0, Double.NaN },
                    { Double.NaN, Double.NaN, 1.0, -1.0, 0.0 } };

            for (double[] base : datasets) {
                double[] expected = base.clone();
                Arrays.sort(expected);
                double expectedLower = expected[2];

                forEachPermutation(base.clone(), 0, perm -> {
                    DoubleTuple5 tuple = DoubleTuple.of(perm[0], perm[1], perm[2], perm[3], perm[4]);
                    assertEquals(Double.doubleToLongBits(expectedLower), Double.doubleToLongBits(tuple.lowerMedian()));
                    assertEquals(Double.doubleToLongBits(expectedLower), Double.doubleToLongBits(tuple.median()));
                });
            }
        }

        @Test
        void median_arities6To9_matchEveryPermutationOfDistinctRanks() {
            // Distinct ranks exercise every way the two sorted groups can overlap.
            final double[][] sortedInputs = { { Double.NEGATIVE_INFINITY, -1d, -0d, +0d, Double.POSITIVE_INFINITY, Double.NaN },
                    { Double.NEGATIVE_INFINITY, -1d, -Double.MIN_VALUE, -0d, +0d, Double.POSITIVE_INFINITY, Double.NaN },
                    { Double.NEGATIVE_INFINITY, -0d, +0d, 1d, 4d, Double.MAX_VALUE, Double.POSITIVE_INFINITY, Double.NaN },
                    { Double.NEGATIVE_INFINITY, -Double.MAX_VALUE, -1d, -0d, +0d, 1d, Double.MAX_VALUE, Double.POSITIVE_INFINITY, Double.NaN } };

            for (final double[] values : sortedInputs) {
                final double lower = values[(values.length - 1) / 2];
                final double median = (lower + values[values.length / 2]) / 2d;

                forEachPermutation(values, 0, permutation -> {
                    final DoubleTuple<?> tuple = createWithOf(permutation);
                    assertEquals(lower, tuple.lowerMedian());
                    assertEquals(median, tuple.median());
                });
            }
        }

        private static void forEachPermutation(double[] arr, int start, Consumer<double[]> action) {
            if (start == arr.length) {
                action.accept(arr);
                return;
            }
            for (int i = start; i < arr.length; i++) {
                double tmp = arr[start];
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
        void lowerMedian_selectsLowerMiddleValue(double[] values, double expected) {
            assertEquals(expected, createWithOf(values).lowerMedian());
        }

        private static Stream<Arguments> lowerMedianInputs() {
            return Stream.of(Arguments.of(new double[] { 1.0 }, 1.0), Arguments.of(new double[] { 3.14 }, 3.14), Arguments.of(new double[] { 42.0 }, 42.0),
                    Arguments.of(new double[] { 1.5, 2.5 }, 1.5), Arguments.of(new double[] { 1.0, Double.NaN }, 1.0),
                    Arguments.of(new double[] { -1.0, 0.0, 1.0 }, 0.0), Arguments.of(new double[] { 0.0, 0.0, 0.0 }, 0.0),
                    Arguments.of(new double[] { 30.0, 10.0, 20.0 }, 20.0), Arguments.of(new double[] { 1.0, 2.0, 3.0, 4.0 }, 2.0),
                    Arguments.of(new double[] { 9d, 1d, 7d, 3d }, 3d), Arguments.of(new double[] { 5.0, 1.0, 3.0, 2.0, 4.0 }, 3.0),
                    Arguments.of(new double[] { 9d, 1d, 7d, 3d, 5d, 11d }, 5d), Arguments.of(new double[] { 9d, 1d, 7d, 3d, 5d, 11d, 13d, 15d }, 7d),
                    Arguments.of(new double[] { 9d, 1d, 7d, 3d, 5d, 11d, 13d, 15d, 17d }, 9d));
        }

        @Test
        @SuppressWarnings("deprecation")
        void lowerMedian_evenAritiesDifferFromMedian() {
            assertEquals(2.0, DoubleTuple.of(1.0, 2.0, 3.0, 4.0).lowerMedian());
            assertEquals(2.5, DoubleTuple.of(1.0, 2.0, 3.0, 4.0).median());
            assertEquals(3.0, DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0).lowerMedian());
            assertEquals(3.5, DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0).median());
            assertEquals(4.0, DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0).lowerMedian());
            assertEquals(4.5, DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0).median());
        }

        @Test
        void lowerMedian_emptyTuple_throwsNoSuchElementException() {
            DoubleTuple0 concrete = DoubleTuple.of();
            DoubleTuple<?> base = concrete;

            assertThrows(NoSuchElementException.class, concrete::lowerMedian);
            assertThrows(NoSuchElementException.class, base::lowerMedian);
        }
    }

    @Nested
    class ReversedTests {

        @ParameterizedTest(name = "arity {0}: reversed returns same instance")
        @ValueSource(ints = { 0, 1 })
        void reversed_emptyAndSingleton_returnsSameInstance(int arity) {
            double[] values = sampleValues(arity);
            DoubleTuple<?> tuple = createWithOf(values);
            DoubleTuple<?> reversed = tuple.reversed();

            assertSame(tuple, reversed);
            assertArrayEquals(values, reversed.toArray());
        }

        @Test
        void reversed_singletonNegativeZero_preservesSameInstanceAndSign() {
            DoubleTuple1 single = DoubleTuple.of(-0.0);
            DoubleTuple1 reversed = single.reversed();

            assertSame(single, reversed);
            assertEquals(Double.doubleToRawLongBits(-0.0), Double.doubleToRawLongBits(reversed._1));
        }

        @ParameterizedTest(name = "reverse all fields at arity {0}")
        @ValueSource(ints = { 2, 3, 4, 5, 6, 7, 8, 9 })
        void reversed_preservesTypeAndReversesEveryField(int arity) {
            double[] values = sampleValues(arity);
            DoubleTuple<?> tuple = createWithOf(values);
            DoubleTuple<?> reversed = tuple.reversed();

            assertInstanceOf(tuple.getClass(), reversed);
            assertNotSame(tuple, reversed);
            assertArrayEquals(values, publicFields(tuple));
            double[] fields = publicFields(reversed);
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
            double[] values = sampleValues(arity);
            DoubleTuple<?> tuple = createWithOf(values);

            for (double value : values) {
                assertTrue(tuple.contains(value), "missing component " + value);
            }
            assertFalse(tuple.contains(100.0));
        }

        @ParameterizedTest(name = "arity {0}: NaN payloads, infinities, and signed zeros at every position")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void contains_specialValues_matchesNaNPayloadsAndDistinguishesSignedZero(int arity) {
            double nonCanonicalNaN1 = Double.longBitsToDouble(0x7ff8000000000001L);
            double nonCanonicalNaN2 = Double.longBitsToDouble(0x7ff8000000000002L);
            double[] specialValues = { Double.NaN, nonCanonicalNaN1, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, 0.0, -0.0 };

            for (double special : specialValues) {
                for (int pos = 0; pos < arity; pos++) {
                    double[] values = new double[arity];
                    Arrays.fill(values, 42.0);
                    values[pos] = special;
                    DoubleTuple<?> tuple = createWithOf(values);
                    String ctx = "arity=" + arity + " pos=" + pos + " special=" + special;

                    assertTrue(tuple.contains(special), ctx);
                    assertFalse(tuple.contains(2.0), ctx);
                    if (Double.isNaN(special)) {
                        assertTrue(tuple.contains(Double.NaN), ctx + ": canonical NaN");
                        assertTrue(tuple.contains(nonCanonicalNaN1), ctx + ": payload 1 NaN");
                        assertTrue(tuple.contains(nonCanonicalNaN2), ctx + ": payload 2 NaN");
                    } else if (special == 0.0) {
                        assertFalse(tuple.contains(-special), ctx + ": opposite signed zero");
                        assertFalse(tuple.contains(Double.NaN), ctx + ": NaN mismatch");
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
            double[] values = sampleValues(arity);
            DoubleTuple<?> tuple = createWithOf(values);

            double[] first = tuple.toArray();
            double[] second = tuple.toArray();

            assertNotNull(first);
            assertNotSame(first, second);
            assertArrayEquals(values, first);
            assertArrayEquals(values, second);

            if (arity > 0) {
                first[0] = 999.0;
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
            double[] values = sampleValues(arity);
            DoubleTuple<?> tuple = createWithOf(values);

            DoubleList first = tuple.toList();
            DoubleList second = tuple.toList();

            assertNotNull(first);
            assertNotSame(first, second);
            assertEquals(arity, first.size());
            for (int i = 0; i < arity; i++) {
                assertEquals(values[i], first.get(i));
            }

            if (arity > 0) {
                first.set(0, 999.0);
            }
            first.add(1000.0);
            assertEquals(arity, second.size());
            assertArrayEquals(values, tuple.toArray());
        }
    }

    @Nested
    class ForEachTests {

        @ParameterizedTest(name = "arity {0}: forEach visits components in order")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void forEach_allArities_visitsEveryComponentInOrder(int arity) {
            double[] values = sampleValues(arity);
            DoubleTuple<?> tuple = createWithOf(values);
            List<Double> visited = new ArrayList<>();

            tuple.forEach(visited::add);

            assertEquals(arity, visited.size());
            for (int i = 0; i < arity; i++) {
                assertEquals(values[i], visited.get(i));
            }
        }

        @Test
        void forEach_consumerException_propagatesAndStopsIteration() {
            DoubleTuple3 tuple = DoubleTuple.of(1.0, 2.0, 3.0);
            List<Double> visited = new ArrayList<>();

            assertThrows(RuntimeException.class, () -> tuple.forEach(d -> {
                if (d == 2.0) {
                    throw new RuntimeException("test exception");
                }
                visited.add(d);
            }));

            assertEquals(List.of(1.0), visited);
        }
    }

    @Nested
    class StreamTests {

        @ParameterizedTest(name = "arity {0}: stream preserves order, count, and sum")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void stream_allArities_preservesElementsOrderCountAndSum(int arity) {
            double[] values = sampleValues(arity);
            DoubleTuple<?> tuple = createWithOf(values);
            double expectedSum = arity * (arity + 1) / 2.0;

            assertArrayEquals(values, tuple.stream().toArray());
            assertEquals(arity, tuple.stream().count());
            assertEquals(expectedSum, tuple.stream().sum());
        }

        @Test
        void stream_pipelineOperations_filterAndMax() {
            DoubleTuple5 tuple5 = DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0);
            assertEquals(2L, tuple5.stream().filter(d -> d > 3.0).count());
            assertEquals(5.0, tuple5.stream().max().getAsDouble());
        }

        @ParameterizedTest(name = "arity {0}: stream is isolated from toArray mutations")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void stream_allArities_isolatedFromToArrayMutations(int arity) {
            double[] input = new double[arity];
            for (int i = 0; i < arity; i++) {
                input[i] = i * 1.5 - 3.0;
            }

            DoubleTuple<?> tuple = createWithOf(input);
            final var stream = tuple.stream();
            double[] exported = tuple.toArray();
            exported[0] = Double.NaN;

            assertArrayEquals(input, stream.toArray());
            assertArrayEquals(input, tuple.toArray());
        }
    }

    @Nested
    class AcceptTests {

        @Test
        void accept_wholeTupleConsumer_passesTupleOnce() {
            DoubleTuple3 tuple = DoubleTuple.of(1.0, 2.0, 3.0);
            List<DoubleTuple3> captured = new ArrayList<>();

            tuple.accept(captured::add);

            assertEquals(1, captured.size());
            assertSame(tuple, captured.get(0));
        }

        @Test
        void accept_pairConsumer_passesComponentsInOrderOnce() {
            DoubleTuple2 tuple = DoubleTuple.of(1.5, 2.5);
            List<Double> captured = new ArrayList<>();

            tuple.accept((a, b) -> {
                captured.add(a);
                captured.add(b);
            });

            assertEquals(List.of(1.5, 2.5), captured);
        }

        @Test
        void accept_tripleConsumer_passesComponentsInOrderOnce() {
            DoubleTuple3 tuple = DoubleTuple.of(1.0, 2.0, 3.0);
            List<Double> captured = new ArrayList<>();

            tuple.accept((a, b, c) -> {
                captured.add(a);
                captured.add(b);
                captured.add(c);
            });

            assertEquals(List.of(1.0, 2.0, 3.0), captured);
        }
    }

    @Nested
    class MapTests {

        @Test
        void map_wholeTupleFunction_transformsTuple() {
            DoubleTuple3 tuple = DoubleTuple.of(1.0, 2.0, 3.0);
            assertEquals("Sum: 6.0", tuple.map(t -> "Sum: " + (t._1 + t._2 + t._3)));
        }

        @Test
        void map_pair_appliesPrimitiveBiFunction() {
            double product = DoubleTuple.of(3.0, 4.0).map((a, b) -> a * b);
            double distance = DoubleTuple.of(3.0, 4.0).map((x, y) -> Math.sqrt(x * x + y * y));
            double sum = DoubleTuple.of(1.5, 2.5).map((a, b) -> a + b);

            assertEquals(12.0, product);
            assertEquals(5.0, distance);
            assertEquals(4.0, sum);
            assertEquals("test", DoubleTuple.of(1.0, 2.0).map((a, b) -> "test"));
        }

        @Test
        void map_triple_appliesPrimitiveTriFunction() {
            double product = DoubleTuple.of(1.0, 2.0, 3.0).map((a, b, c) -> a * b * c);
            double sum = DoubleTuple.of(1.0, 2.0, 3.0).map((a, b, c) -> a + b + c);
            double distance = DoubleTuple.of(1.0, 2.0, 2.0).map((x, y, z) -> Math.sqrt(x * x + y * y + z * z));

            assertEquals(6.0, product);
            assertEquals(6.0, sum);
            assertEquals(3.0, distance);
            assertEquals("test", DoubleTuple.of(1.0, 2.0, 3.0).map((a, b, c) -> "test"));
        }
    }

    @Nested
    class FilterTests {

        @Test
        void filter_wholeTuplePredicate_returnsTupleOnlyWhenPredicateMatches() {
            DoubleTuple3 tuple = DoubleTuple.of(1.0, 2.0, 3.0);

            Optional<DoubleTuple3> matched = tuple.filter(t -> t._1 == 1.0);
            assertTrue(matched.isPresent());
            assertSame(tuple, matched.get());

            assertFalse(tuple.filter(t -> t._1 == 99.0).isPresent());
        }

        @Test
        void filter_pair_returnsTupleOnlyWhenPredicateMatches() {
            DoubleTuple2 tuple = DoubleTuple.of(3.0, 4.0);

            Optional<DoubleTuple2> matched = tuple.filter((a, b) -> a + b > 5.0);
            assertTrue(matched.isPresent());
            assertSame(tuple, matched.get());

            assertFalse(tuple.filter((a, b) -> a + b > 10.0).isPresent());
            assertFalse(tuple.filter((a, b) -> a > b).isPresent());
            assertFalse(DoubleTuple.of(1.0, 2.0).filter((a, b) -> a + b > 10.0).isPresent());
        }

        @Test
        void filter_triple_returnsTupleOnlyWhenPredicateMatches() {
            DoubleTuple3 tuple = DoubleTuple.of(1.0, 2.0, 3.0);

            Optional<DoubleTuple3> matched = tuple.filter((a, b, c) -> a < b && b < c);
            assertTrue(matched.isPresent());
            assertSame(tuple, matched.get());

            assertFalse(tuple.filter((a, b, c) -> a + b + c > 10.0).isPresent());
            assertFalse(tuple.filter((a, b, c) -> a > c).isPresent());
            assertFalse(DoubleTuple.of(1.0, 1.0, 1.0).filter((a, b, c) -> a + b + c > 10.0).isPresent());
        }
    }

    @Nested
    class ToOptionalTests {

        @ParameterizedTest(name = "arity {0}: toOptional wraps same instance")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void toOptional_allArities_wrapsSameInstance(int arity) {
            DoubleTuple<?> tuple = createWithOf(sampleValues(arity));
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
            double[] values = { -0d, Double.longBitsToDouble(0x7ff8000000000001L), Double.MIN_VALUE, Double.MAX_VALUE, 0d, 7d, -23d, Double.POSITIVE_INFINITY,
                    -1.5d };
            double[] slice = Arrays.copyOf(values, arity);
            int expected = 1;
            for (int i = 0; i < arity; i++) {
                expected = 31 * expected + mixDoubleHash(slice[i]);
            }

            DoubleTuple<?> first = createWithOf(slice);
            DoubleTuple<?> second = createWithOf(slice);

            assertEquals(expected, first.hashCode());
            assertEquals(first.hashCode(), first.hashCode());
            assertEquals(first.hashCode(), second.hashCode());
        }

        @Test
        @SuppressWarnings("deprecation")
        void hashCode_naNAndSignedZero_followValueSemantics() {
            double altNaN = Double.longBitsToDouble(0x7ff8000000000001L);
            assertEquals(DoubleTuple.of(Double.NaN).hashCode(), DoubleTuple.of(altNaN).hashCode());
            assertEquals(DoubleTuple.of(1d, Double.NaN).hashCode(), DoubleTuple.of(1d, altNaN).hashCode());
            assertEquals(DoubleTuple.of(Double.NaN, 2d, 3d, 4d, 5d, 6d, 7d, 8d, 9d).hashCode(),
                    DoubleTuple.of(altNaN, 2d, 3d, 4d, 5d, 6d, 7d, 8d, 9d).hashCode());

            assertNotEquals(DoubleTuple.of(0.0).hashCode(), DoubleTuple.of(-0.0).hashCode());
            assertNotEquals(DoubleTuple.of(1d, 0.0).hashCode(), DoubleTuple.of(1d, -0.0).hashCode());
            assertNotEquals(DoubleTuple.of(0.0, 1d, 2d).hashCode(), DoubleTuple.of(-0.0, 1d, 2d).hashCode());
        }

        @Test
        @SuppressWarnings("deprecation")
        void hashCode_signChangesAvoidSystematicCollisionsForEvenArities() {
            assertNotEquals(DoubleTuple.of(1.0, 2.0).hashCode(), DoubleTuple.of(-1.0, -2.0).hashCode());
            assertNotEquals(DoubleTuple.of(1.0, 2.0, 3.0, 4.0).hashCode(), DoubleTuple.of(-1.0, -2.0, -3.0, -4.0).hashCode());
            assertNotEquals(DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0).hashCode(), DoubleTuple.of(-1.0, -2.0, -3.0, -4.0, -5.0, -6.0).hashCode());
            assertNotEquals(DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0).hashCode(),
                    DoubleTuple.of(-1.0, -2.0, -3.0, -4.0, -5.0, -6.0, -7.0, -8.0).hashCode());
            assertNotEquals(DoubleTuple.of(0.0, 0.0).hashCode(), DoubleTuple.of(-0.0, -0.0).hashCode());
        }

        @Test
        void hashCode_hashMapBucketDistributionAvoidsClusteringOnCoordinateGrids() {
            // Simulates HashMap's (h ^ (h >>> 16)) & (cap - 1) spreading across 2,048 buckets.
            final int capacity = 2048;
            final int[] positiveBuckets = new int[capacity];
            final int[] signedBuckets = new int[capacity];

            for (int x = 0; x < 32; x++) {
                for (int y = 0; y < 32; y++) {
                    final int hPos = DoubleTuple.of(x, y).hashCode();
                    positiveBuckets[(hPos ^ (hPos >>> 16)) & (capacity - 1)]++;

                    final int hSigned = DoubleTuple.of(x - 16, y - 16).hashCode();
                    signedBuckets[(hSigned ^ (hSigned >>> 16)) & (capacity - 1)]++;
                }
            }

            assertGoodBucketDistribution(positiveBuckets, 700, 10);
            assertGoodBucketDistribution(signedBuckets, 700, 10);

            final int[] singleBuckets = new int[capacity];
            for (int x = 0; x < 1024; x++) {
                final int h = DoubleTuple.of(x).hashCode();
                singleBuckets[(h ^ (h >>> 16)) & (capacity - 1)]++;
            }
            assertGoodBucketDistribution(singleBuckets, 700, 10);

            final int[] tripleBuckets = new int[capacity];
            for (int x = 0; x < 10; x++) {
                for (int y = 0; y < 10; y++) {
                    for (int z = 0; z < 10; z++) {
                        final int h = DoubleTuple.of(x, y, z).hashCode();
                        tripleBuckets[(h ^ (h >>> 16)) & (capacity - 1)]++;
                    }
                }
            }
            assertGoodBucketDistribution(tripleBuckets, 700, 10);
        }

        @Test
        void hashCode_differentValues_distinguishesDistinctTuples() {
            assertNotEquals(DoubleTuple.of(1.0, 2.0, 3.0).hashCode(), DoubleTuple.of(1.0, 2.0, 4.0).hashCode());
        }

        private int mixDoubleHash(final double value) {
            int h = Double.hashCode(value);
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
            double[] values = sampleValues(arity);
            DoubleTuple<?> tuple = createWithOf(values);
            // A separately constructed empty value verifies equality independently of the factory singleton.
            DoubleTuple<?> equal = arity == 0 ? new DoubleTuple0() : createWithOf(values);
            DoubleTuple<?> third = arity == 0 ? new DoubleTuple0() : createWithOf(values);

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
                double[] changed = values.clone();
                changed[i] = 100.0;
                DoubleTuple<?> different = createWithOf(changed);
                assertFalse(tuple.equals(different), "component " + i);
                assertFalse(different.equals(tuple), "component " + i);
            }

            for (int otherArity = 0; otherArity <= 9; otherArity++) {
                if (otherArity != arity) {
                    DoubleTuple<?> differentArity = createWithOf(Arrays.copyOf(values, otherArity));
                    assertFalse(tuple.equals(differentArity), "different arity " + otherArity);
                    assertFalse(differentArity.equals(tuple), "reverse comparison with arity " + otherArity);
                }
            }
        }

        @ParameterizedTest(name = "arity {0}: special values at every position")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void equals_specialValues_preservesFloatingPointValueSemantics(int arity) {
            double[] specialValues = { Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, 0.0, -0.0 };
            for (double special : specialValues) {
                for (int position = 0; position < arity; position++) {
                    double[] values = new double[arity];
                    Arrays.fill(values, 42.0);
                    values[position] = special;
                    DoubleTuple<?> tuple = createWithOf(values);
                    String scenario = "component " + position + ": " + special;
                    double[] matchingValues = values.clone();
                    if (Double.isNaN(special)) {
                        matchingValues[position] = Double.longBitsToDouble(0x7ff8000000000001L);
                    }
                    DoubleTuple<?> equal = createWithOf(matchingValues);
                    assertTrue(tuple.equals(equal), scenario);
                    assertTrue(equal.equals(tuple), scenario + ": reverse comparison");
                    assertEquals(tuple.hashCode(), equal.hashCode(), scenario);
                    matchingValues[position] = special == 0.0 ? -special : 0.0;
                    DoubleTuple<?> different = createWithOf(matchingValues);
                    assertFalse(tuple.equals(different), scenario);
                    assertFalse(different.equals(tuple), scenario + ": reverse comparison");
                }
            }
        }

        @Test
        @SuppressWarnings("deprecation")
        void equals_arity9_differsInEachSingleField() {
            double[] base = { 10.0, 20.0, 30.0, 40.0, 50.0, 60.0, 70.0, 80.0, 90.0 };
            DoubleTuple9 tuple = DoubleTuple.of(base[0], base[1], base[2], base[3], base[4], base[5], base[6], base[7], base[8]);
            for (int i = 0; i < 9; i++) {
                double[] diff = base.clone();
                diff[i] = diff[i] + 1.0;
                DoubleTuple9 other = DoubleTuple.of(diff[0], diff[1], diff[2], diff[3], diff[4], diff[5], diff[6], diff[7], diff[8]);
                assertNotEquals(tuple, other, "field _" + (i + 1) + " should affect equals");
                assertNotEquals(tuple.hashCode(), other.hashCode(), "field _" + (i + 1) + " should affect hashCode");
            }
        }
    }

    @Nested
    class ToStringTests {

        @ParameterizedTest(name = "formats {0} as {1}")
        @MethodSource("formattedValues")
        void toString_allArities_formatsParenthesizedComponents(double[] values, String expected) {
            assertEquals(expected, createWithOf(values).toString());
        }

        private static Stream<Arguments> formattedValues() {
            return Stream.of(Arguments.of(new double[0], "()"), Arguments.of(new double[] { 3.14 }, "(3.14)"),
                    Arguments.of(new double[] { 1.5, 2.5 }, "(1.5, 2.5)"), Arguments.of(new double[] { 1.0, 2.0, 3.0 }, "(1.0, 2.0, 3.0)"),
                    Arguments.of(new double[] { 1.0, 2.0, 3.0, 4.0 }, "(1.0, 2.0, 3.0, 4.0)"),
                    Arguments.of(new double[] { 1.0, 2.0, 3.0, 4.0, 5.0 }, "(1.0, 2.0, 3.0, 4.0, 5.0)"),
                    Arguments.of(new double[] { 1.0, 2.0, 3.0, 4.0, 5.0, 6.0 }, "(1.0, 2.0, 3.0, 4.0, 5.0, 6.0)"),
                    Arguments.of(new double[] { 1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0 }, "(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0)"),
                    Arguments.of(new double[] { 1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0 }, "(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0)"),
                    Arguments.of(new double[] { 1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0, 9.0 }, "(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0, 9.0)"));
        }
    }

    @Nested
    class ContractTests {

        @ParameterizedTest(name = "arity {0}: default exports are detached")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        @SuppressWarnings("deprecation")
        void defaultConstructors_exportDefaultValuesInIndependentArrays(int arity) {
            DoubleTuple<?> tuple = switch (arity) {
                case 0 -> new DoubleTuple0();
                case 1 -> new DoubleTuple1();
                case 2 -> new DoubleTuple2();
                case 3 -> new DoubleTuple3();
                case 4 -> new DoubleTuple4();
                case 5 -> new DoubleTuple5();
                case 6 -> new DoubleTuple6();
                case 7 -> new DoubleTuple7();
                case 8 -> new DoubleTuple8();
                case 9 -> new DoubleTuple9();
                default -> throw new IllegalArgumentException("Unsupported tuple arity: " + arity);
            };
            double[] expected = new double[arity];
            double[] first = tuple.toArray();
            double[] second = tuple.toArray();

            assertEquals(arity, tuple.arity());
            assertArrayEquals(expected, first);
            assertArrayEquals(expected, second);
            assertNotSame(first, second);
            if (arity > 0) {
                first[0] = 1.0;
                assertArrayEquals(expected, second, "each export must have independent storage");
                assertArrayEquals(expected, tuple.toArray(), "mutating an export must not affect the tuple");
            }
        }

        @Test
        void baseType_dispatchesOperationsPolymorphically() {
            final DoubleTuple<?> tuple = DoubleTuple.of(4.5, 1.5, 3.5, 2.5);
            final double[] copy = tuple.toArray();
            copy[0] = 99.5;

            assertEquals(1.5, tuple.min());
            assertEquals(4.5, tuple.max());
            assertEquals(2.5, tuple.lowerMedian());
            assertEquals(3.0, tuple.median());
            assertEquals(12.0, tuple.sum());
            assertEquals(3.0, tuple.average().getAsDouble());
            assertTrue(tuple.contains(3.5));
            assertFalse(tuple.contains(8.5));
            assertEquals(4.5, tuple.toArray()[0]);
            assertTrue(tuple.equals(DoubleTuple.of(4.5, 1.5, 3.5, 2.5)));
            assertFalse(tuple.equals(DoubleTuple.of(4.5, 1.5, 3.5, 9.5)));
            assertFalse(tuple.equals(null));
            assertEquals("(4.5, 1.5, 3.5, 2.5)", tuple.toString());
        }
    }

    @SuppressWarnings("deprecation")
    private static DoubleTuple<?> createWithOf(double[] values) {
        return switch (values.length) {
            case 0 -> DoubleTuple.of();
            case 1 -> DoubleTuple.of(values[0]);
            case 2 -> DoubleTuple.of(values[0], values[1]);
            case 3 -> DoubleTuple.of(values[0], values[1], values[2]);
            case 4 -> DoubleTuple.of(values[0], values[1], values[2], values[3]);
            case 5 -> DoubleTuple.of(values[0], values[1], values[2], values[3], values[4]);
            case 6 -> DoubleTuple.of(values[0], values[1], values[2], values[3], values[4], values[5]);
            case 7 -> DoubleTuple.of(values[0], values[1], values[2], values[3], values[4], values[5], values[6]);
            case 8 -> DoubleTuple.of(values[0], values[1], values[2], values[3], values[4], values[5], values[6], values[7]);
            case 9 -> DoubleTuple.of(values[0], values[1], values[2], values[3], values[4], values[5], values[6], values[7], values[8]);
            default -> throw new IllegalArgumentException("Unsupported tuple arity: " + values.length);
        };
    }

    @SuppressWarnings("deprecation")
    private static double[] publicFields(DoubleTuple<?> tuple) {
        return switch (tuple) {
            case DoubleTuple0 t -> new double[0];
            case DoubleTuple1 t -> new double[] { t._1 };
            case DoubleTuple2 t -> new double[] { t._1, t._2 };
            case DoubleTuple3 t -> new double[] { t._1, t._2, t._3 };
            case DoubleTuple4 t -> new double[] { t._1, t._2, t._3, t._4 };
            case DoubleTuple5 t -> new double[] { t._1, t._2, t._3, t._4, t._5 };
            case DoubleTuple6 t -> new double[] { t._1, t._2, t._3, t._4, t._5, t._6 };
            case DoubleTuple7 t -> new double[] { t._1, t._2, t._3, t._4, t._5, t._6, t._7 };
            case DoubleTuple8 t -> new double[] { t._1, t._2, t._3, t._4, t._5, t._6, t._7, t._8 };
            case DoubleTuple9 t -> new double[] { t._1, t._2, t._3, t._4, t._5, t._6, t._7, t._8, t._9 };
        };
    }

    private static double[] sampleValues(int arity) {
        double[] values = { 1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0, 9.0 };
        return Arrays.copyOf(values, arity);
    }
}
