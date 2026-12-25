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
import java.math.BigInteger;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;
import java.util.stream.Stream;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import com.landawn.abacus.util.LongTuple.LongTuple0;
import com.landawn.abacus.util.LongTuple.LongTuple1;
import com.landawn.abacus.util.LongTuple.LongTuple2;
import com.landawn.abacus.util.LongTuple.LongTuple3;
import com.landawn.abacus.util.LongTuple.LongTuple4;
import com.landawn.abacus.util.LongTuple.LongTuple5;
import com.landawn.abacus.util.LongTuple.LongTuple6;
import com.landawn.abacus.util.LongTuple.LongTuple7;
import com.landawn.abacus.util.LongTuple.LongTuple8;
import com.landawn.abacus.util.LongTuple.LongTuple9;
import com.landawn.abacus.util.u.Optional;

class LongTupleTest {

    @Nested
    class OfTests {

        @Test
        void of_noArgs_returnsSharedEmptyTuple() {
            LongTuple0 first = LongTuple.of();
            LongTuple0 second = LongTuple.of();

            assertSame(first, second);
            assertEquals(0, first.arity());
            assertArrayEquals(new long[0], first.toArray());
        }

        @ParameterizedTest(name = "of {0}")
        @MethodSource("factoryInputs")
        void of_allArities_preservesFieldsAndOrder(long[] values) {
            LongTuple<?> tuple = createWithOf(values);

            assertEquals(values.length, tuple.arity());
            assertArrayEquals(values, publicFields(tuple));
            assertArrayEquals(values, tuple.toArray());
        }

        private static Stream<long[]> factoryInputs() {
            return Stream.of(new long[] { 1L }, new long[] { 100L }, new long[] { 1L, 2L }, new long[] { 100L, 200L }, new long[] { 1L, 2L, 3L },
                    new long[] { 100L, 200L, 300L }, new long[] { 1L, 2L, 3L, 4L }, new long[] { 100L, 200L, 300L, 400L }, new long[] { 1L, 2L, 3L, 4L, 5L },
                    new long[] { 100L, 200L, 300L, 400L, 500L }, new long[] { 1L, 2L, 3L, 4L, 5L, 6L }, new long[] { 100L, 200L, 300L, 400L, 500L, 600L },
                    new long[] { 1L, 2L, 3L, 4L, 5L, 6L, 7L }, new long[] { 100L, 200L, 300L, 400L, 500L, 600L, 700L },
                    new long[] { 1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L }, new long[] { 100L, 200L, 300L, 400L, 500L, 600L, 700L, 800L },
                    new long[] { 1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L }, new long[] { 100L, 200L, 300L, 400L, 500L, 600L, 700L, 800L, 900L });
        }
    }

    @Nested
    @SuppressWarnings("deprecation")
    class FromTests {

        @ParameterizedTest(name = "from {0}")
        @NullAndEmptySource
        void from_nullOrEmpty_returnsZeroArityTuple(long[] values) {
            LongTuple0 tuple = assertInstanceOf(LongTuple0.class, LongTuple.from(values));
            assertEquals(0, tuple.arity());
        }

        @ParameterizedTest(name = "from {0}")
        @MethodSource("arrayInputs")
        void from_selectsArityAndPreservesEveryField(long[] values, Class<? extends LongTuple<?>> expectedType) {
            long[] source = values.clone();
            LongTuple<?> tuple = assertInstanceOf(expectedType, LongTuple.from(source));
            source[0] = 999L;

            assertEquals(values.length, tuple.arity());
            assertArrayEquals(values, publicFields(tuple));
        }

        private static Stream<Arguments> arrayInputs() {
            return Stream.of(Arguments.of(new long[] { 42L }, LongTuple1.class), Arguments.of(new long[] { 10L, 20L }, LongTuple2.class),
                    Arguments.of(new long[] { 1L, 2L, 3L }, LongTuple3.class), Arguments.of(new long[] { 1L, 2L, 3L, 4L }, LongTuple4.class),
                    Arguments.of(new long[] { 100L, 200L, 300L, 400L, 500L }, LongTuple5.class),
                    Arguments.of(new long[] { 1L, 2L, 3L, 4L, 5L, 6L }, LongTuple6.class),
                    Arguments.of(new long[] { 1L, 2L, 3L, 4L, 5L, 6L, 7L }, LongTuple7.class),
                    Arguments.of(new long[] { 1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L }, LongTuple8.class),
                    Arguments.of(new long[] { 100L, 200L, 300L, 400L, 500L, 600L, 700L, 800L, 900L }, LongTuple9.class));
        }

        @ParameterizedTest(name = "from {0}")
        @MethodSource("oversizedInputs")
        void from_tenElements_rejectsUnsupportedArity(long[] values) {
            assertThrows(IllegalArgumentException.class, () -> LongTuple.from(values));
        }

        private static Stream<long[]> oversizedInputs() {
            return Stream.of(new long[10], new long[] { 1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L });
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
        void min_returnsSmallestComponent(long[] values, long expected) {
            assertEquals(expected, createWithOf(values).min());
        }

        private static Stream<Arguments> minInputs() {
            return Stream.of(Arguments.of(new long[] { 1L }, 1L), Arguments.of(new long[] { 42L }, 42L), Arguments.of(new long[] { 1L, 2L }, 1L),
                    Arguments.of(new long[] { 3L, 1L }, 1L), Arguments.of(new long[] { Long.MAX_VALUE, Long.MAX_VALUE / 2 }, Long.MAX_VALUE / 2),
                    Arguments.of(new long[] { Long.MAX_VALUE / 2, Long.MAX_VALUE / 2 }, Long.MAX_VALUE / 2),
                    Arguments.of(new long[] { 300L, 100L, 200L }, 100L), Arguments.of(new long[] { -5L, -10L, 0L }, -10L),
                    Arguments.of(new long[] { -100L, 0L, 100L }, -100L), Arguments.of(new long[] { -1L, -2L, -3L }, -3L),
                    Arguments.of(new long[] { 0L, 0L, 0L }, 0L), Arguments.of(new long[] { 10L, 5L, 15L, 20L }, 5L),
                    Arguments.of(new long[] { 5L, 2L, 8L, 1L }, 1L), Arguments.of(new long[] { 1L, 2L, 3L, 4L, 5L }, 1L),
                    Arguments.of(new long[] { 7L, 3L, 5L, 1L, 8L, 4L, 2L, 6L }, 1L), Arguments.of(new long[] { 7L, 3L, 5L, 1L, 8L, 4L, 2L, 6L, 9L }, 1L));
        }

        @ParameterizedTest(name = "arity {0}: min finds MIN_VALUE at every position")
        @ValueSource(ints = { 2, 3, 4, 5, 6, 7, 8, 9 })
        void min_allArities_findsMinValueAtEveryPosition(int arity) {
            for (int pos = 0; pos < arity; pos++) {
                long[] minArr = new long[arity];
                Arrays.fill(minArr, 10L);
                minArr[pos] = Long.MIN_VALUE;
                assertEquals(Long.MIN_VALUE, createWithOf(minArr).min(), "arity=" + arity + " pos=" + pos);

                long[] maxArr = new long[arity];
                Arrays.fill(maxArr, -10L);
                maxArr[pos] = Long.MAX_VALUE;
                assertEquals(-10L, createWithOf(maxArr).min(), "arity=" + arity + " pos=" + pos);
            }
        }

        @Test
        void min_emptyTuple_throwsNoSuchElementException() {
            LongTuple0 concrete = LongTuple.of();
            LongTuple<?> base = concrete;

            assertThrows(NoSuchElementException.class, concrete::min);
            assertThrows(NoSuchElementException.class, base::min);
        }
    }

    @Nested
    class MaxTests {

        @ParameterizedTest(name = "max {0} = {1}")
        @MethodSource("maxInputs")
        void max_returnsLargestComponent(long[] values, long expected) {
            assertEquals(expected, createWithOf(values).max());
        }

        private static Stream<Arguments> maxInputs() {
            return Stream.of(Arguments.of(new long[] { 1L }, 1L), Arguments.of(new long[] { 42L }, 42L), Arguments.of(new long[] { 1L, 2L }, 2L),
                    Arguments.of(new long[] { 3L, 1L }, 3L), Arguments.of(new long[] { Long.MAX_VALUE, Long.MAX_VALUE / 2 }, Long.MAX_VALUE),
                    Arguments.of(new long[] { Long.MAX_VALUE / 2, Long.MAX_VALUE / 2 }, Long.MAX_VALUE / 2),
                    Arguments.of(new long[] { 300L, 100L, 200L }, 300L), Arguments.of(new long[] { -5L, 0L, 10L }, 10L),
                    Arguments.of(new long[] { -100L, 0L, 100L }, 100L), Arguments.of(new long[] { -1L, -2L, -3L }, -1L),
                    Arguments.of(new long[] { 0L, 0L, 0L }, 0L), Arguments.of(new long[] { 10L, 5L, 15L, 20L }, 20L),
                    Arguments.of(new long[] { 1L, 2L, 3L, 4L, 5L }, 5L), Arguments.of(new long[] { 7L, 3L, 5L, 1L, 8L, 4L, 2L, 6L }, 8L),
                    Arguments.of(new long[] { 7L, 3L, 5L, 1L, 8L, 4L, 2L, 6L, 9L }, 9L));
        }

        @ParameterizedTest(name = "arity {0}: max finds MAX_VALUE at every position")
        @ValueSource(ints = { 2, 3, 4, 5, 6, 7, 8, 9 })
        void max_allArities_findsMaxValueAtEveryPosition(int arity) {
            for (int pos = 0; pos < arity; pos++) {
                long[] maxArr = new long[arity];
                Arrays.fill(maxArr, -10L);
                maxArr[pos] = Long.MAX_VALUE;
                assertEquals(Long.MAX_VALUE, createWithOf(maxArr).max(), "arity=" + arity + " pos=" + pos);

                long[] minArr = new long[arity];
                Arrays.fill(minArr, 10L);
                minArr[pos] = Long.MIN_VALUE;
                assertEquals(10L, createWithOf(minArr).max(), "arity=" + arity + " pos=" + pos);
            }
        }

        @Test
        void max_emptyTuple_throwsNoSuchElementException() {
            LongTuple0 concrete = LongTuple.of();
            LongTuple<?> base = concrete;

            assertThrows(NoSuchElementException.class, concrete::max);
            assertThrows(NoSuchElementException.class, base::max);
        }
    }

    @Nested
    class SumTests {

        @ParameterizedTest(name = "sum {0} = {1}")
        @MethodSource("sumInputs")
        void sum_addsEveryComponent(long[] values, long expected) {
            assertEquals(expected, createWithOf(values).sum());
        }

        private static Stream<Arguments> sumInputs() {
            return Stream.of(Arguments.of(new long[] { 1L }, 1L), Arguments.of(new long[] { 42L }, 42L), Arguments.of(new long[] { 1L, 2L }, 3L),
                    Arguments.of(new long[] { 10L, 20L }, 30L), Arguments.of(new long[] { 100L, 200L, 300L }, 600L),
                    Arguments.of(new long[] { -100L, 0L, 100L }, 0L), Arguments.of(new long[] { -1L, -2L, -3L }, -6L),
                    Arguments.of(new long[] { -5L, -10L, -1L }, -16L), Arguments.of(new long[] { 0L, 0L, 0L }, 0L),
                    Arguments.of(new long[] { 10L, 20L, 30L, 40L, 50L }, 150L), Arguments.of(new long[] { 7L, 3L, 5L, 1L, 8L, 4L, 2L, 6L }, 36L),
                    Arguments.of(new long[] { 7L, 3L, 5L, 1L, 8L, 4L, 2L, 6L, 9L }, 45L));
        }

        @Test
        void sum_emptyTuple_returnsZero() {
            LongTuple0 concrete = LongTuple.of();
            LongTuple<?> base = concrete;

            assertEquals(0L, concrete.sum());
            assertEquals(0L, base.sum());
        }

        @Test
        void sum_overflowWrapsSilently() {
            assertEquals(Long.MIN_VALUE, LongTuple.of(Long.MAX_VALUE, 1L).sum());
            assertEquals(Long.MAX_VALUE, LongTuple.of(Long.MIN_VALUE, -1L).sum());
            assertEquals(-2L, LongTuple.of(Long.MAX_VALUE, Long.MAX_VALUE).sum());
            assertEquals(Long.MAX_VALUE - 1, LongTuple.of(Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE, 1L).sum());
        }

        @ParameterizedTest(name = "arity {0}: modular wrapping sum and exact average across extremes")
        @ValueSource(ints = { 2, 3, 4, 5, 6, 7, 8, 9 })
        void sum_allArities_matchesModularWrappingAndExactAverage(int arity) {
            long[] normal = new long[arity];
            for (int i = 0; i < arity; i++) {
                normal[i] = (i + 1) * 1_000_000_007L;
            }
            assertSumAndAverage(normal);

            long[] allMax = new long[arity];
            Arrays.fill(allMax, Long.MAX_VALUE);
            assertSumAndAverage(allMax);

            long[] allMin = new long[arity];
            Arrays.fill(allMin, Long.MIN_VALUE);
            assertSumAndAverage(allMin);

            // First-time overflow at every position 1..arity-1, with later cancellation when pos < arity - 1.
            for (int pos = 1; pos < arity; pos++) {
                long[] posAtK = new long[arity];
                posAtK[0] = Long.MAX_VALUE;
                posAtK[pos] = 1L;
                assertSumAndAverage(posAtK);

                long[] negAtK = new long[arity];
                negAtK[0] = Long.MIN_VALUE;
                negAtK[pos] = -1L;
                assertSumAndAverage(negAtK);

                if (pos < arity - 1) {
                    long[] cancelAfterPos = new long[arity];
                    cancelAfterPos[0] = Long.MAX_VALUE;
                    cancelAfterPos[pos] = Long.MAX_VALUE;
                    cancelAfterPos[pos + 1] = Long.MIN_VALUE;
                    assertSumAndAverage(cancelAfterPos);

                    long[] negCancelAfterPos = new long[arity];
                    negCancelAfterPos[0] = Long.MIN_VALUE;
                    negCancelAfterPos[pos] = Long.MIN_VALUE;
                    negCancelAfterPos[pos + 1] = Long.MAX_VALUE;
                    assertSumAndAverage(negCancelAfterPos);
                }
            }
        }

        private static void assertSumAndAverage(long[] values) {
            LongTuple<?> tuple = createWithOf(values);
            assertEquals(Arrays.stream(values).sum(), tuple.sum());
            assertEquals(exactMean(values), tuple.average().getAsDouble());
        }
    }

    @Nested
    class AverageTests {

        @ParameterizedTest(name = "average {0} = {1}")
        @MethodSource("averageInputs")
        void average_returnsArithmeticMean(long[] values, double expected) {
            assertEquals(expected, createWithOf(values).average().getAsDouble());
        }

        private static Stream<Arguments> averageInputs() {
            return Stream.of(Arguments.of(new long[] { 1L }, 1.0), Arguments.of(new long[] { 5L }, 5.0), Arguments.of(new long[] { 42L }, 42.0),
                    Arguments.of(new long[] { 1L, 2L }, 1.5), Arguments.of(new long[] { 1L, 3L }, 2.0), Arguments.of(new long[] { 10L, 20L }, 15.0),
                    Arguments.of(new long[] { 1L, 2L, 3L }, 2.0), Arguments.of(new long[] { 10L, 20L, 30L }, 20.0),
                    Arguments.of(new long[] { 100L, 200L, 300L }, 200.0), Arguments.of(new long[] { 1L, 2L, 3L, 4L, 5L }, 3.0),
                    Arguments.of(new long[] { 10L, 20L, 30L, 40L, 50L, 60L }, 35.0), Arguments.of(new long[] { 7L, 3L, 5L, 1L, 8L, 4L, 2L, 6L }, 4.5),
                    Arguments.of(new long[] { 7L, 3L, 5L, 1L, 8L, 4L, 2L, 6L, 9L }, 5.0));
        }

        @Test
        void average_emptyTuple_returnsEmptyOptional() {
            LongTuple0 concrete = LongTuple.of();
            LongTuple<?> base = concrete;

            assertTrue(concrete.average().isEmpty());
            assertTrue(base.average().isEmpty());
        }

        @Nested
        class RoundingTests {

            @Test
            void average_roundsOnlyOnceWhenTotalIsNotRepresentable() {
                final long[] values = { 9007199254741009L, 0L, 0L, 0L, 0L };
                assertEquals(1.8014398509482018E15, exactMean(values));
                assertEquals(exactMean(values), createWithOf(values).average().getAsDouble());
            }

            @Test
            void average_isIndependentOfPrefixOverflowAndOrder() {
                for (int arity = 3; arity <= 9; arity++) {
                    for (final int sign : new int[] { -1, 1 }) {
                        // The first two values cancel. In reverse order they force a wider sum.
                        // Pick totals for which converting to double before division loses precision.
                        final long total = sign * ((1L << 53) + (arity == 5 ? 3 : 1));
                        final long[] values = new long[arity];
                        values[0] = -sign * Long.MAX_VALUE;
                        values[1] = sign * Long.MAX_VALUE;
                        values[2] = total;
                        final LongTuple<?> tuple = createWithOf(values);
                        final LongTuple<?> reversed = tuple.reversed();
                        assertFalse(prefixOverflows(values));
                        assertTrue(prefixOverflows(reversed.toArray()));

                        final double expected = exactMean(values);
                        if (arity != 4 && arity != 8) {
                            assertNotEquals(expected, (double) total / arity);
                        }
                        assertEquals(expected, tuple.average().getAsDouble());
                        assertEquals(expected, reversed.average().getAsDouble());
                    }
                }
            }

            @Test
            void average_exactRoundingNearTwoPow53() {
                assertEquals(3002399751580331.0, LongTuple.of(9007199254740991L, 1L, 1L).average().getAsDouble());
                assertEquals(-3002399751580331.0, LongTuple.of(-9007199254740991L, -1L, -1L).average().getAsDouble());
            }

            @Test
            void average_isCorrectlyRoundedWhenTotalFitsIn2Pow53() {
                assertEquals(exactMean(1L, 2L, 3L), LongTuple.of(1L, 2L, 3L).average().getAsDouble());
                assertEquals(exactMean(-3L, -1L), LongTuple.of(-3L, -1L).average().getAsDouble());
                final long big = (1L << 53) / 3;
                assertEquals(exactMean(big, big, big), LongTuple.of(big, big, big).average().getAsDouble());
            }

            @Test
            @SuppressWarnings("deprecation")
            void average_isCorrectlyRoundedForPowerOfTwoAritiesWhenTotalDoesNotOverflow() {
                final long v = Long.MAX_VALUE / 8;
                assertEquals(exactMean(v, v), LongTuple.of(v, v).average().getAsDouble());
                assertEquals(exactMean(v, v, v, v), LongTuple.of(v, v, v, v).average().getAsDouble());
                assertEquals(exactMean(v, v, v, v, v, v, v, v), LongTuple.of(v, v, v, v, v, v, v, v).average().getAsDouble());
            }

            @Test
            void average_powerOfTwoAritiesAreCorrectlyRoundedForTotalsBeyond2Pow53() {
                // Converting the total to double rounds once; dividing by 4 or 8 only adjusts the exponent.
                final Random r = new Random(20261103L);
                int beyond = 0;
                for (int i = 0; i < 20000; i++) {
                    final int n = i % 2 == 0 ? 4 : 8;
                    final long[] v = new long[n];
                    for (int j = 0; j < n; j++) {
                        v[j] = r.nextLong() >> 3;
                    }
                    assertFalse(prefixOverflows(v));
                    final long total = Arrays.stream(v).sum();
                    if (Math.abs(total) > 1L << 53 && (long) (double) total != total) {
                        beyond++;
                    }
                    assertEquals(exactMean(v), createWithOf(v).average().getAsDouble(), () -> Arrays.toString(v));
                }
                assertTrue(beyond > 10000, "the sample must exercise totals that do not fit a double exactly, got " + beyond);
            }

            @Test
            void average_isCorrectlyRoundedOnOverflowBranch() {
                // The unit above the midpoint must survive even when the total overflows long.
                assertTrue(prefixOverflows(Long.MAX_VALUE, 1026L));
                final double got = LongTuple.of(Long.MAX_VALUE, 1026L).average().getAsDouble();
                assertEquals(4.611686018427389E18, exactMean(Long.MAX_VALUE, 1026L));
                assertEquals(exactMean(Long.MAX_VALUE, 1026L), got);
            }

            @Test
            void average_preservesBothSidesOfHalfwayCasesOutsideLongRange() {
                for (int n = 2; n <= 9; n++) {
                    // Choose a power of two whose n-fold sum is at least 2^63.
                    final long base = Long.highestOneBit(Long.MAX_VALUE / n) * 2;
                    final long halfUlp = (long) Math.ulp((double) base) / 2;
                    for (final int sign : new int[] { -1, 1 }) {
                        for (final long midpoint : new long[] { base + halfUlp, base + 3 * halfUlp }) {
                            final long[] values = new long[n];
                            Arrays.fill(values, sign * midpoint);
                            for (int delta = -1; delta <= 1; delta++) {
                                values[0] = sign * (midpoint + delta);
                                final LongTuple<?> tuple = createWithOf(values);
                                assertEquals(exactMean(values), tuple.average().getAsDouble(), () -> Arrays.toString(values));
                                if (n == 2) {
                                    assertEquals(exactMean(values), tuple.median());
                                }
                            }
                        }
                    }
                }
            }

            @Test
            void average_matchesExactMeanAndNAverageForEveryArityWithPrefixOverflow() {
                final Random r = new Random(20261206L);
                for (int n = 2; n <= 9; n++) {
                    int overflowing = 0;
                    for (int i = 0; i < 20000; i++) {
                        final long[] v = new long[n];
                        for (int j = 0; j < n; j++) {
                            v[j] = (i & 1) == 0 ? r.nextLong() : (r.nextBoolean() ? Long.MAX_VALUE - r.nextInt(1 << 20) : Long.MIN_VALUE + r.nextInt(1 << 20));
                        }
                        if (!prefixOverflows(v)) {
                            continue;
                        }
                        overflowing++;
                        final LongTuple<?> t = createWithOf(v);
                        final double got = t.average().getAsDouble();
                        assertEquals(Double.doubleToLongBits(exactMean(v)), Double.doubleToLongBits(got), () -> Arrays.toString(v));
                        assertEquals(Double.doubleToLongBits(N.average(v)), Double.doubleToLongBits(got), () -> Arrays.toString(v));
                    }
                    assertTrue(overflowing > 1000, "arity " + n + " must include enough overflowing prefixes, got " + overflowing);
                }
            }

            @Test
            void average_isCorrectlyRoundedOnNonOverflowBranch() {
                final Random r = new Random(20260916L);
                int checked = 0;
                for (int i = 0; i < 40000; i++) {
                    final int n = 2 + r.nextInt(8);
                    final long[] v = new long[n];
                    for (int j = 0; j < n; j++) {
                        v[j] = r.nextLong();
                    }
                    if (prefixOverflows(v)) {
                        continue;
                    }
                    checked++;
                    final double got = createWithOf(v).average().getAsDouble();
                    final double want = exactMean(v);
                    assertEquals(want, got, () -> Arrays.toString(v));
                }
                assertTrue(checked > 1000, "the sample must actually reach the non-overflow branch, got " + checked);
            }

            @Test
            void average_isExactWhenOverflowingPrefixNearlyCancels() {
                // Near-total cancellation of large elements leaves an exact total of -1, so the mean must be the nearest double to -1/9.
                final long[] v = { 6748534329674943672L, 7183318492732822330L, -6748534329674943653L, -7183318492732822325L, -17L, 18L, -5L, -6L, -15L };
                assertTrue(prefixOverflows(v));
                assertEquals(-1L, Arrays.stream(v).reduce(0L, Long::sum), "the exact total is -1");

                final double got = createWithOf(v).average().getAsDouble();
                assertEquals(-0.1111111111111111, exactMean(v));
                assertEquals(exactMean(v), got);
            }

            @Test
            @SuppressWarnings("deprecation")
            void average_avoidsLongOverflow() {
                assertEquals(Long.MAX_VALUE, LongTuple.of(Long.MAX_VALUE, Long.MAX_VALUE).average().getAsDouble());
                assertEquals(Long.MIN_VALUE, LongTuple.of(Long.MIN_VALUE, Long.MIN_VALUE).average().getAsDouble());
                assertEquals(-0.5d, LongTuple.of(Long.MAX_VALUE, Long.MIN_VALUE).average().getAsDouble());
                assertEquals(Long.MAX_VALUE, LongTuple.of(Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE).average().getAsDouble());
                assertEquals(Long.MIN_VALUE, LongTuple.of(Long.MIN_VALUE, Long.MIN_VALUE, Long.MIN_VALUE).average().getAsDouble());

                LongTuple8 tuple8 = LongTuple.of(Long.MAX_VALUE, Long.MIN_VALUE, 1L, -1L, 5L, -5L, 9L, -9L);
                assertEquals(-0.125d, tuple8.average().getAsDouble());

                LongTuple9 tuple9 = LongTuple.of(Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE,
                        Long.MAX_VALUE, Long.MAX_VALUE);
                assertEquals(Long.MAX_VALUE, tuple9.average().getAsDouble());
            }

            @Test
            void average_singletonNearTwoPow53Boundary() {
                assertEquals(7.0, LongTuple.of(7L).average().getAsDouble());
                // 2^53 is exact in double; 2^53 + 1 rounds once on widening while lowerMedian() retains the exact long.
                long exactBoundary = 1L << 53;
                long unrepresentable = exactBoundary + 1L;
                assertEquals(exactBoundary, LongTuple.of(exactBoundary).average().getAsDouble());
                assertEquals(Double.doubleToRawLongBits(unrepresentable), Double.doubleToRawLongBits(LongTuple.of(unrepresentable).average().getAsDouble()));
                assertEquals(Double.doubleToRawLongBits(unrepresentable), Double.doubleToRawLongBits(LongTuple.of(unrepresentable).median()));
                assertEquals(unrepresentable, LongTuple.of(unrepresentable).lowerMedian());
            }

            /** Detects inputs for which a left-to-right long sum would overflow. */
            private boolean prefixOverflows(final long... xs) {
                long acc = 0;
                for (final long x : xs) {
                    try {
                        acc = Math.addExact(acc, x);
                    } catch (final ArithmeticException e) {
                        return true;
                    }
                }
                return false;
            }
        }
    }

    @Nested
    class MedianTests {

        @Test
        void median_emptyTuple_throwsNoSuchElementException() {
            LongTuple0 concrete = LongTuple.of();
            LongTuple<?> base = concrete;

            assertThrows(NoSuchElementException.class, concrete::median);
            assertThrows(NoSuchElementException.class, base::median);
        }

        @Nested
        class PairRoundingTests {

            @Test
            void pairMedian_isCorrectlyRoundedAbove2Pow53() {
                assertEquals(9.007199254740994E15, LongTuple.of(9007199254740993L, 9007199254740995L).median());
                assertEquals(9.007199254740994E15, LongTuple.of(18014398509481985L, 2L).median());
                assertEquals(9.007199254740994E15, LongTuple.of(18014398509481986L, 1L).median());
            }

            @Test
            void pairMedian_matchesArity4PathOnSameMiddlePair() {
                final long a = 9007199254740993L;
                final long b = 9007199254740995L;
                assertEquals(LongTuple.of(Long.MIN_VALUE, a, b, Long.MAX_VALUE).median(), LongTuple.of(a, b).median());
                assertEquals(LongTuple.of(a, b).average().getAsDouble(), LongTuple.of(a, b).median());
            }

            @Test
            void pairMedian_agreesWithAverageOnOverflowBranch() {
                // Both median() and average() round the exact pair total once, even when _1 + _2 overflows long.
                assertEquals(4.611686018427389E18, LongTuple.of(Long.MAX_VALUE, 1026L).median());
                assertEquals(4.611686018427389E18, LongTuple.of(Long.MAX_VALUE, 1026L).average().getAsDouble());
                assertEquals(LongTuple.of(Long.MIN_VALUE, -1026L).median(), LongTuple.of(Long.MIN_VALUE, -1026L).average().getAsDouble());
            }

            @Test
            void pairMedian_basicExtremesAndNearCancellingPairs() {
                assertEquals(5.0, LongTuple.of(3L, 7L).median());
                assertEquals(15.0, LongTuple.of(10L, 20L).median());
                assertEquals(0.0, LongTuple.of(-5L, 5L).median());
                assertEquals(20.0, LongTuple.of(10L, 30L).median());
                assertEquals(-0.5, LongTuple.of(Long.MIN_VALUE, Long.MAX_VALUE).median());
                assertEquals(Long.MAX_VALUE, LongTuple.of(Long.MAX_VALUE, Long.MAX_VALUE).median());
                assertEquals(Long.MIN_VALUE, LongTuple.of(Long.MIN_VALUE, Long.MIN_VALUE).median());
                assertEquals(0.0, LongTuple.of(0L, 0L).median());
                assertEquals(500.0, LongTuple.of(-5614431094282083852L, 5614431094282084852L).median());
                assertEquals(-3.5, LongTuple.of(-3L, -4L).median());
            }

            @Test
            void pairMedian_matchesExactReferenceOverRandomPairs() {
                final Random r = new Random(20260916L);
                for (int i = 0; i < 50000; i++) {
                    final long a = r.nextLong();
                    final long b = r.nextLong();
                    assertEquals(exactMean(a, b), LongTuple.of(a, b).median(), "median() not correctly rounded for " + a + "," + b);
                }
            }
        }

        @Test
        void median_tuple4_all24Permutations() {
            long[][] datasets = { { 1L, 2L, 3L, 4L }, { -5L, -5L, 10L, 10L }, { 7L, 7L, 7L, 7L }, { Long.MIN_VALUE, -1L, 0L, Long.MAX_VALUE },
                    { Long.MIN_VALUE, Long.MIN_VALUE, Long.MAX_VALUE, Long.MAX_VALUE },
                    { Long.MAX_VALUE - 2L, Long.MAX_VALUE - 1L, Long.MAX_VALUE, Long.MAX_VALUE },
                    { Long.MIN_VALUE, Long.MIN_VALUE, Long.MIN_VALUE + 1L, Long.MIN_VALUE + 2L },
                    { 9007199254740992L, 9007199254740993L, 9007199254740995L, 9007199254740996L } };

            for (long[] base : datasets) {
                long[] expected = base.clone();
                Arrays.sort(expected);
                long expectedLower = expected[1];
                double expectedMedian = LongTuple.of(expected[1], expected[2]).median();

                forEachPermutation(base.clone(), 0, perm -> {
                    LongTuple4 tuple = LongTuple.of(perm[0], perm[1], perm[2], perm[3]);
                    assertEquals(Double.doubleToLongBits(expectedMedian), Double.doubleToLongBits(tuple.median()));
                    assertEquals(expectedLower, tuple.lowerMedian());
                });
            }
        }

        @Test
        void median_tuple5_all120Permutations() {
            long[][] datasets = { { 1L, 2L, 3L, 4L, 5L }, { -10L, -10L, 0L, 5L, 5L }, { 42L, 42L, 42L, 42L, 42L },
                    { Long.MIN_VALUE, -1L, 0L, 1L, Long.MAX_VALUE }, { Long.MIN_VALUE, Long.MIN_VALUE, 0L, Long.MAX_VALUE, Long.MAX_VALUE },
                    { 9007199254740992L, 9007199254740993L, 9007199254740995L, 9007199254740997L, 9007199254740999L } };

            for (long[] base : datasets) {
                long[] expected = base.clone();
                Arrays.sort(expected);
                long expectedLower = expected[2];
                double expectedMedian = expectedLower;

                forEachPermutation(base.clone(), 0, perm -> {
                    LongTuple5 tuple = LongTuple.of(perm[0], perm[1], perm[2], perm[3], perm[4]);
                    assertEquals(expectedLower, tuple.lowerMedian());
                    assertEquals(Double.doubleToLongBits(expectedMedian), Double.doubleToLongBits(tuple.median()));
                });
            }
        }

        private static void forEachPermutation(long[] arr, int start, Consumer<long[]> action) {
            if (start == arr.length) {
                action.accept(arr);
                return;
            }
            for (int i = start; i < arr.length; i++) {
                long tmp = arr[start];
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
        void lowerMedian_selectsLowerMiddleValue(long[] values, long expected) {
            assertEquals(expected, createWithOf(values).lowerMedian());
        }

        private static Stream<Arguments> lowerMedianInputs() {
            return Stream.of(Arguments.of(new long[] { 1L }, 1L), Arguments.of(new long[] { 42L }, 42L), Arguments.of(new long[] { 1L, 2L }, 1L),
                    Arguments.of(new long[] { 5L, 2L }, 2L), Arguments.of(new long[] { 3L, 1L, 2L }, 2L), Arguments.of(new long[] { 300L, 100L, 200L }, 200L),
                    Arguments.of(new long[] { 10L, 5L, 15L, 20L }, 10L), Arguments.of(new long[] { 100L, 200L, 300L, 400L }, 200L),
                    Arguments.of(new long[] { 50L, 10L, 30L, 20L, 40L }, 30L), Arguments.of(new long[] { 9L, 1L, 7L, 3L, 5L, 11L }, 5L),
                    Arguments.of(new long[] { 1L, 3L, 5L, 7L, 9L, 11L, 13L }, 7L), Arguments.of(new long[] { 7L, 3L, 5L, 1L, 8L, 4L, 2L, 6L }, 4L),
                    Arguments.of(new long[] { 9L, 1L, 7L, 3L, 5L, 11L, 13L, 15L }, 7L), Arguments.of(new long[] { 7L, 3L, 5L, 1L, 8L, 4L, 2L, 6L, 9L }, 5L),
                    Arguments.of(new long[] { 9L, 1L, 7L, 3L, 5L, 11L, 13L, 15L, 17L }, 9L));
        }

        @Test
        void lowerMedian_emptyTuple_throwsNoSuchElementException() {
            LongTuple0 concrete = LongTuple.of();
            LongTuple<?> base = concrete;

            assertThrows(NoSuchElementException.class, concrete::lowerMedian);
            assertThrows(NoSuchElementException.class, base::lowerMedian);
        }
    }

    @Nested
    class ReversedTests {

        @ParameterizedTest(name = "arity {0}: reversed returns same instance")
        @ValueSource(ints = { 0, 1 })
        void reversed_emptyAndSingleton_returnsSameInstance(int arity) {
            long[] values = sampleValues(arity);
            LongTuple<?> tuple = createWithOf(values);
            LongTuple<?> reversed = tuple.reversed();

            assertSame(tuple, reversed);
            assertArrayEquals(values, reversed.toArray());
        }

        @ParameterizedTest(name = "reverse all fields at arity {0}")
        @ValueSource(ints = { 2, 3, 4, 5, 6, 7, 8, 9 })
        void reversed_preservesTypeAndReversesEveryField(int arity) {
            long[] values = sampleValues(arity);
            LongTuple<?> tuple = createWithOf(values);
            LongTuple<?> reversed = tuple.reversed();

            assertInstanceOf(tuple.getClass(), reversed);
            assertNotSame(tuple, reversed);
            assertArrayEquals(values, publicFields(tuple));
            long[] fields = publicFields(reversed);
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
            long[] values = sampleValues(arity);
            LongTuple<?> tuple = createWithOf(values);

            for (long value : values) {
                assertTrue(tuple.contains(value), "missing component " + value);
            }
            assertFalse(tuple.contains(100L));
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("containsCases")
        void contains_boundaryCases_matchExpectedMembership(String scenario, LongTuple<?> tuple, long[] present, long[] absent) {
            for (long value : present) {
                assertTrue(tuple.contains(value), scenario + ": expected to contain " + value);
            }
            for (long value : absent) {
                assertFalse(tuple.contains(value), scenario + ": expected to exclude " + value);
            }
        }

        private static Stream<Arguments> containsCases() {
            return Stream.of(Arguments.of("empty", LongTuple.of(), new long[] {}, new long[] { 0L, 1L, 100L }), Arguments.of("long bounds",
                    LongTuple.of(Long.MIN_VALUE, 0L, Long.MAX_VALUE), new long[] { Long.MIN_VALUE, 0L, Long.MAX_VALUE }, new long[] { 1L, -1L }));
        }
    }

    @Nested
    class ToArrayTests {

        @ParameterizedTest(name = "arity {0}: toArray returns independent copy")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void toArray_allArities_returnsIndependentCopyWithElementsInOrder(int arity) {
            long[] values = sampleValues(arity);
            LongTuple<?> tuple = createWithOf(values);

            long[] first = tuple.toArray();
            long[] second = tuple.toArray();

            assertNotNull(first);
            assertNotSame(first, second);
            assertArrayEquals(values, first);
            assertArrayEquals(values, second);

            if (arity > 0) {
                first[0] = 999L;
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
            long[] values = sampleValues(arity);
            LongTuple<?> tuple = createWithOf(values);

            LongList first = tuple.toList();
            LongList second = tuple.toList();

            assertNotNull(first);
            assertNotSame(first, second);
            assertEquals(arity, first.size());
            for (int i = 0; i < arity; i++) {
                assertEquals(values[i], first.get(i));
            }

            if (arity > 0) {
                first.set(0, 999L);
            }
            first.add(1000L);
            assertEquals(arity, second.size());
            assertArrayEquals(values, tuple.toArray());
        }
    }

    @Nested
    class ForEachTests {

        @ParameterizedTest(name = "arity {0}: forEach visits components in order")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void forEach_allArities_visitsEveryComponentInOrder(int arity) {
            long[] values = sampleValues(arity);
            LongTuple<?> tuple = createWithOf(values);
            List<Long> visited = new ArrayList<>();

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
            long[] values = sampleValues(arity);
            LongTuple<?> tuple = createWithOf(values);
            long expectedSum = arity * (arity + 1L) / 2L;

            assertArrayEquals(values, tuple.stream().toArray());
            assertEquals(arity, tuple.stream().count());
            assertEquals(expectedSum, tuple.stream().sum());
        }

        @Test
        void stream_filter_countsMatchingElements() {
            LongTuple3 tuple = LongTuple.of(100L, 200L, 300L);
            assertEquals(2L, tuple.stream().filter(l -> l > 150L).count());
        }

        @ParameterizedTest(name = "arity {0}: stream exports are independent")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void stream_allArities_exportsAreIndependentFromArrayMutations(int arity) {
            long[] input = new long[arity];
            for (int i = 0; i < arity; i++) {
                input[i] = i * 7L - 11L;
            }

            LongTuple<?> tuple = createWithOf(input);
            long[] first = tuple.stream().toArray();
            long[] second = tuple.stream().toArray();

            assertNotSame(first, second);
            assertArrayEquals(input, first);
            first[0]++;
            assertArrayEquals(input, second);
            assertArrayEquals(input, tuple.toArray());
        }
    }

    @Nested
    class AcceptTests {

        @Test
        void accept_wholeTupleConsumer_passesTupleOnce() {
            LongTuple3 tuple = LongTuple.of(1L, 2L, 3L);
            List<Long> captured = new ArrayList<>();

            tuple.accept(t -> {
                captured.add(t._1);
                captured.add(t._2);
                captured.add(t._3);
            });

            assertEquals(List.of(1L, 2L, 3L), captured);
        }

        @Test
        void accept_pairConsumer_passesComponentsInOrderOnce() {
            LongTuple2 tuple = LongTuple.of(3L, 4L);
            List<Long> captured = new ArrayList<>();
            AtomicLong sum = new AtomicLong();

            tuple.accept((a, b) -> {
                captured.add(a);
                captured.add(b);
                sum.set(a + b);
            });

            assertEquals(List.of(3L, 4L), captured);
            assertEquals(7L, sum.get());
        }

        @Test
        void accept_tripleConsumer_passesComponentsInOrderOnce() {
            LongTuple3 tuple = LongTuple.of(3L, 4L, 5L);
            List<Long> captured = new ArrayList<>();
            AtomicLong sum = new AtomicLong();

            tuple.accept((a, b, c) -> {
                captured.add(a);
                captured.add(b);
                captured.add(c);
                sum.set(a + b + c);
            });

            assertEquals(List.of(3L, 4L, 5L), captured);
            assertEquals(12L, sum.get());
        }

        @Test
        void accept_pairConsumer_propagatesException() {
            LongTuple2 pair = LongTuple.of(3L, 4L);
            assertThrows(IllegalArgumentException.class, () -> pair.accept((a, b) -> {
                throw new IllegalArgumentException("test");
            }));
        }
    }

    @Nested
    class MapTests {

        @Test
        void map_wholeTupleFunction_transformsTuple() {
            LongTuple3 tuple = LongTuple.of(1L, 2L, 3L);
            long sum = tuple.map(t -> t._1 + t._2 + t._3);
            assertEquals(6L, sum);
        }

        @Test
        void map_pair_appliesPrimitiveBiFunction() {
            long product = LongTuple.of(3L, 4L).map((a, b) -> a * b);
            long remainder = LongTuple.of(10L, 3L).map((a, b) -> a % b);

            assertEquals(12L, product);
            assertEquals(1L, remainder);
            assertEquals("Sum: 30", LongTuple.of(10L, 20L).map((a, b) -> "Sum: " + (a + b)));
            assertEquals("(3, 4)", LongTuple.of(3L, 4L).map((x, y) -> "(" + x + ", " + y + ")"));
        }

        @Test
        void map_triple_appliesPrimitiveTriFunction() {
            long volume = LongTuple.of(2L, 3L, 4L).map((l, w, h) -> l * w * h);
            double avg = LongTuple.of(1L, 2L, 3L).map((a, b, c) -> (a + b + c) / 3.0);

            assertEquals(24L, volume);
            assertEquals("10x20x30", LongTuple.of(10L, 20L, 30L).map((x, y, z) -> x + "x" + y + "x" + z));
            assertEquals(2.0, avg);
            assertEquals("Pythagorean triple!", LongTuple.of(3L, 4L, 5L).map((a, b, c) -> a * a + b * b == c * c ? "Pythagorean triple!" : "no"));
        }

        @Test
        void map_pair_propagatesException() {
            LongTuple2 pair = LongTuple.of(3L, 4L);
            assertThrows(IllegalArgumentException.class, () -> pair.map((a, b) -> {
                throw new IllegalArgumentException("test");
            }));
        }
    }

    @Nested
    class FilterTests {

        @Test
        void filter_wholeTuplePredicate_returnsTupleOnlyWhenPredicateMatches() {
            LongTuple3 tuple = LongTuple.of(1L, 2L, 3L);

            Optional<LongTuple3> matched = tuple.filter(t -> t._1 == 1L);
            assertTrue(matched.isPresent());
            assertSame(tuple, matched.get());

            assertFalse(tuple.filter(t -> t._1 == 99L).isPresent());
        }

        @Test
        void filter_pair_returnsTupleOnlyWhenPredicateMatches() {
            LongTuple2 tuple = LongTuple.of(3L, 4L);

            Optional<LongTuple2> matched = tuple.filter((a, b) -> a + b > 5L);
            assertTrue(matched.isPresent());
            assertSame(tuple, matched.get());

            assertFalse(tuple.filter((a, b) -> a + b > 10L).isPresent());
            assertFalse(tuple.filter((a, b) -> a > b).isPresent());
            assertFalse(LongTuple.of(20L, 10L).filter((a, b) -> a < b).isPresent());
        }

        @Test
        void filter_triple_returnsTupleOnlyWhenPredicateMatches() {
            LongTuple3 tuple = LongTuple.of(1L, 2L, 3L);

            Optional<LongTuple3> matched = tuple.filter((a, b, c) -> a < b && b < c);
            assertTrue(matched.isPresent());
            assertSame(tuple, matched.get());

            assertFalse(tuple.filter((a, b, c) -> a + b + c > 10L).isPresent());
            assertFalse(tuple.filter((a, b, c) -> a > b).isPresent());
            assertFalse(LongTuple.of(3L, 2L, 1L).filter((a, b, c) -> a < b && b < c).isPresent());
        }

        @Test
        void filter_pair_propagatesException() {
            LongTuple2 pair = LongTuple.of(3L, 4L);
            assertThrows(IllegalArgumentException.class, () -> pair.filter((a, b) -> {
                throw new IllegalArgumentException("test");
            }));
        }
    }

    @Nested
    class ToOptionalTests {

        @ParameterizedTest(name = "arity {0}: toOptional wraps same instance")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void toOptional_allArities_wrapsSameInstance(int arity) {
            LongTuple<?> tuple = createWithOf(sampleValues(arity));
            Optional<?> result = tuple.toOptional();

            assertTrue(result.isPresent());
            assertSame(tuple, result.get());
        }
    }

    @Nested
    class HashCodeTests {

        @ParameterizedTest(name = "arity {0}: hashCode matches Arrays.hashCode and is consistent")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void hashCode_allArities_matchesArraysHashCodeAndIsConsistent(int arity) {
            long[] values = { Long.MIN_VALUE, 7L, Long.MAX_VALUE, -23L, 0L, 42L, 419L, -101L, 0x76543210fedcba98L };
            long[] slice = Arrays.copyOf(values, arity);
            LongTuple<?> first = createWithOf(slice);
            LongTuple<?> second = createWithOf(slice);

            assertEquals(Arrays.hashCode(slice), first.hashCode());
            assertEquals(first.hashCode(), first.hashCode());
            assertEquals(first.hashCode(), second.hashCode());
        }

        @Test
        void hashCode_differentValues_distinguishesDistinctTuples() {
            assertNotEquals(LongTuple.of(42L).hashCode(), LongTuple.of(100L).hashCode());
            assertNotEquals(LongTuple.of(100L, 200L).hashCode(), LongTuple.of(100L, 201L).hashCode());
            assertNotEquals(LongTuple.of(100L, 200L, 300L).hashCode(), LongTuple.of(100L, 200L, 301L).hashCode());
        }
    }

    @Nested
    class EqualsTests {

        @ParameterizedTest(name = "arity {0}: equality value contract")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void equals_allArities_obeysValueContract(int arity) {
            long[] values = sampleValues(arity);
            LongTuple<?> tuple = createWithOf(values);
            // A separately constructed empty value verifies equality independently of the factory singleton.
            LongTuple<?> equal = arity == 0 ? new LongTuple0() : createWithOf(values);
            LongTuple<?> third = arity == 0 ? new LongTuple0() : createWithOf(values);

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
                long[] changed = values.clone();
                changed[i] = 100L;
                LongTuple<?> different = createWithOf(changed);
                assertFalse(tuple.equals(different), "component " + i);
                assertFalse(different.equals(tuple), "component " + i);
            }

            for (int otherArity = 0; otherArity <= 9; otherArity++) {
                if (otherArity != arity) {
                    LongTuple<?> differentArity = createWithOf(Arrays.copyOf(values, otherArity));
                    assertFalse(tuple.equals(differentArity), "different arity " + otherArity);
                    assertFalse(differentArity.equals(tuple), "reverse comparison with arity " + otherArity);
                }
            }
        }

        @Test
        @SuppressWarnings("deprecation")
        void equals_arity9_differsInEachSingleField() {
            long[] base = { 10L, 20L, 30L, 40L, 50L, 60L, 70L, 80L, 90L };
            LongTuple9 tuple = LongTuple.of(base[0], base[1], base[2], base[3], base[4], base[5], base[6], base[7], base[8]);
            for (int i = 0; i < 9; i++) {
                long[] diff = base.clone();
                diff[i] = diff[i] + 1L;
                LongTuple9 other = LongTuple.of(diff[0], diff[1], diff[2], diff[3], diff[4], diff[5], diff[6], diff[7], diff[8]);
                assertNotEquals(tuple, other, "field _" + (i + 1) + " should affect equals");
                assertNotEquals(tuple.hashCode(), other.hashCode(), "field _" + (i + 1) + " should affect hashCode");
            }
        }
    }

    @Nested
    class ToStringTests {

        @ParameterizedTest(name = "formats {0} as {1}")
        @MethodSource("formattedValues")
        void toString_allArities_formatsParenthesizedComponents(long[] values, String expected) {
            assertEquals(expected, createWithOf(values).toString());
        }

        private static Stream<Arguments> formattedValues() {
            return Stream.of(Arguments.of(new long[0], "()"), Arguments.of(new long[] { 42L }, "(42)"), Arguments.of(new long[] { 10L, 20L }, "(10, 20)"),
                    Arguments.of(new long[] { -100L, 0L, 100L }, "(-100, 0, 100)"), Arguments.of(new long[] { 1L, 2L, 3L, 4L }, "(1, 2, 3, 4)"),
                    Arguments.of(new long[] { 1L, 2L, 3L, 4L, 5L }, "(1, 2, 3, 4, 5)"),
                    Arguments.of(new long[] { 1L, 2L, 3L, 4L, 5L, 6L }, "(1, 2, 3, 4, 5, 6)"),
                    Arguments.of(new long[] { 1L, 2L, 3L, 4L, 5L, 6L, 7L }, "(1, 2, 3, 4, 5, 6, 7)"),
                    Arguments.of(new long[] { 1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L }, "(1, 2, 3, 4, 5, 6, 7, 8)"),
                    Arguments.of(new long[] { 1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L }, "(1, 2, 3, 4, 5, 6, 7, 8, 9)"));
        }
    }

    @Nested
    class ContractTests {

        @ParameterizedTest(name = "arity {0}: default exports are detached")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        @SuppressWarnings("deprecation")
        void defaultConstructors_exportDefaultValuesInIndependentArrays(int arity) {
            LongTuple<?> tuple = switch (arity) {
                case 0 -> new LongTuple0();
                case 1 -> new LongTuple1();
                case 2 -> new LongTuple2();
                case 3 -> new LongTuple3();
                case 4 -> new LongTuple4();
                case 5 -> new LongTuple5();
                case 6 -> new LongTuple6();
                case 7 -> new LongTuple7();
                case 8 -> new LongTuple8();
                case 9 -> new LongTuple9();
                default -> throw new IllegalArgumentException("Unsupported tuple arity: " + arity);
            };
            long[] expected = new long[arity];
            long[] first = tuple.toArray();
            long[] second = tuple.toArray();

            assertEquals(arity, tuple.arity());
            assertArrayEquals(expected, first);
            assertArrayEquals(expected, second);
            assertNotSame(first, second);
            if (arity > 0) {
                first[0] = 1L;
                assertArrayEquals(expected, second, "each export must have independent storage");
                assertArrayEquals(expected, tuple.toArray(), "mutating an export must not affect the tuple");
            }
        }

        @Test
        void baseType_dispatchesOperationsPolymorphically() {
            final LongTuple<?> tuple = LongTuple.of(4L, 1L, 3L, 2L);
            final long[] copy = tuple.toArray();
            copy[0] = 99L;

            assertEquals(1L, tuple.min());
            assertEquals(4L, tuple.max());
            assertEquals(2L, tuple.lowerMedian());
            assertEquals(2.5, tuple.median());
            assertEquals(10L, tuple.sum());
            assertEquals(2.5, tuple.average().getAsDouble());
            assertTrue(tuple.contains(3L));
            assertFalse(tuple.contains(8L));
            assertEquals(4L, tuple.toArray()[0]);
            assertTrue(tuple.equals(LongTuple.of(4L, 1L, 3L, 2L)));
            assertFalse(tuple.equals(LongTuple.of(4L, 1L, 3L, 9L)));
            assertFalse(tuple.equals(null));
            assertEquals("(4, 1, 3, 2)", tuple.toString());
        }
    }

    /** High-precision reference independent of the order of addition and the production rounding code. */
    private static double exactMean(final long... values) {
        BigInteger sum = BigInteger.ZERO;
        for (final long value : values) {
            sum = sum.add(BigInteger.valueOf(value));
        }

        return new BigDecimal(sum).divide(BigDecimal.valueOf(values.length), MathContext.DECIMAL128).doubleValue();
    }

    @SuppressWarnings("deprecation")
    private static LongTuple<?> createWithOf(long[] values) {
        return switch (values.length) {
            case 0 -> LongTuple.of();
            case 1 -> LongTuple.of(values[0]);
            case 2 -> LongTuple.of(values[0], values[1]);
            case 3 -> LongTuple.of(values[0], values[1], values[2]);
            case 4 -> LongTuple.of(values[0], values[1], values[2], values[3]);
            case 5 -> LongTuple.of(values[0], values[1], values[2], values[3], values[4]);
            case 6 -> LongTuple.of(values[0], values[1], values[2], values[3], values[4], values[5]);
            case 7 -> LongTuple.of(values[0], values[1], values[2], values[3], values[4], values[5], values[6]);
            case 8 -> LongTuple.of(values[0], values[1], values[2], values[3], values[4], values[5], values[6], values[7]);
            case 9 -> LongTuple.of(values[0], values[1], values[2], values[3], values[4], values[5], values[6], values[7], values[8]);
            default -> throw new IllegalArgumentException("Unsupported tuple arity: " + values.length);
        };
    }

    @SuppressWarnings("deprecation")
    private static long[] publicFields(LongTuple<?> tuple) {
        return switch (tuple) {
            case LongTuple0 t -> new long[0];
            case LongTuple1 t -> new long[] { t._1 };
            case LongTuple2 t -> new long[] { t._1, t._2 };
            case LongTuple3 t -> new long[] { t._1, t._2, t._3 };
            case LongTuple4 t -> new long[] { t._1, t._2, t._3, t._4 };
            case LongTuple5 t -> new long[] { t._1, t._2, t._3, t._4, t._5 };
            case LongTuple6 t -> new long[] { t._1, t._2, t._3, t._4, t._5, t._6 };
            case LongTuple7 t -> new long[] { t._1, t._2, t._3, t._4, t._5, t._6, t._7 };
            case LongTuple8 t -> new long[] { t._1, t._2, t._3, t._4, t._5, t._6, t._7, t._8 };
            case LongTuple9 t -> new long[] { t._1, t._2, t._3, t._4, t._5, t._6, t._7, t._8, t._9 };
        };
    }

    private static long[] sampleValues(int arity) {
        long[] values = { 1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L };
        return Arrays.copyOf(values, arity);
    }
}
