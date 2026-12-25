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
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.stream.Stream;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import com.landawn.abacus.util.IntTuple.IntTuple0;
import com.landawn.abacus.util.IntTuple.IntTuple1;
import com.landawn.abacus.util.IntTuple.IntTuple2;
import com.landawn.abacus.util.IntTuple.IntTuple3;
import com.landawn.abacus.util.IntTuple.IntTuple4;
import com.landawn.abacus.util.IntTuple.IntTuple5;
import com.landawn.abacus.util.IntTuple.IntTuple6;
import com.landawn.abacus.util.IntTuple.IntTuple7;
import com.landawn.abacus.util.IntTuple.IntTuple8;
import com.landawn.abacus.util.IntTuple.IntTuple9;
import com.landawn.abacus.util.u.Optional;

class IntTupleTest {

    @Nested
    class OfTests {

        @Test
        void of_noArgs_returnsSharedEmptyTuple() {
            IntTuple0 first = IntTuple.of();
            IntTuple0 second = IntTuple.of();

            assertSame(first, second);
            assertEquals(0, first.arity());
            assertArrayEquals(new int[0], first.toArray());
        }

        @ParameterizedTest(name = "of {0}")
        @MethodSource("factoryInputs")
        void of_allArities_preservesFieldsAndOrder(int[] values) {
            IntTuple<?> tuple = createWithOf(values);

            assertEquals(values.length, tuple.arity());
            assertArrayEquals(values, publicFields(tuple));
            assertArrayEquals(values, tuple.toArray());
        }

        private static Stream<int[]> factoryInputs() {
            return Stream.of(new int[] { 1 }, new int[] { 42 }, new int[] { 1, 2 }, new int[] { 10, 20 }, new int[] { 1, 2, 3 }, new int[] { 10, 20, 30 },
                    new int[] { 1, 2, 3, 4 }, new int[] { 10, 20, 30, 40 }, new int[] { 1, 2, 3, 4, 5 }, new int[] { 10, 20, 30, 40, 50 },
                    new int[] { 1, 2, 3, 4, 5, 6 }, new int[] { 10, 20, 30, 40, 50, 60 }, new int[] { 1, 2, 3, 4, 5, 6, 7 },
                    new int[] { 10, 20, 30, 40, 50, 60, 70 }, new int[] { 1, 2, 3, 4, 5, 6, 7, 8 }, new int[] { 10, 20, 30, 40, 50, 60, 70, 80 },
                    new int[] { 1, 2, 3, 4, 5, 6, 7, 8, 9 }, new int[] { 10, 20, 30, 40, 50, 60, 70, 80, 90 });
        }
    }

    @Nested
    @SuppressWarnings("deprecation")
    class FromTests {

        @ParameterizedTest(name = "from {0}")
        @NullAndEmptySource
        void from_nullOrEmpty_returnsZeroArityTuple(int[] values) {
            IntTuple0 tuple = assertInstanceOf(IntTuple0.class, IntTuple.from(values));
            assertEquals(0, tuple.arity());
        }

        @ParameterizedTest(name = "from {0}")
        @MethodSource("arrayInputs")
        void from_selectsArityAndPreservesEveryField(int[] values, Class<? extends IntTuple<?>> expectedType) {
            int[] source = values.clone();
            IntTuple<?> tuple = assertInstanceOf(expectedType, IntTuple.from(source));
            source[0] = 999;

            assertEquals(values.length, tuple.arity());
            assertArrayEquals(values, publicFields(tuple));
        }

        private static Stream<Arguments> arrayInputs() {
            return Stream.of(Arguments.of(new int[] { 42 }, IntTuple1.class), Arguments.of(new int[] { 10, 20 }, IntTuple2.class),
                    Arguments.of(new int[] { 1, 2, 3 }, IntTuple3.class), Arguments.of(new int[] { 1, 2, 3, 4 }, IntTuple4.class),
                    Arguments.of(new int[] { 10, 20, 30, 40, 50 }, IntTuple5.class), Arguments.of(new int[] { 1, 2, 3, 4, 5, 6 }, IntTuple6.class),
                    Arguments.of(new int[] { 1, 2, 3, 4, 5, 6, 7 }, IntTuple7.class), Arguments.of(new int[] { 1, 2, 3, 4, 5, 6, 7, 8 }, IntTuple8.class),
                    Arguments.of(new int[] { 10, 20, 30, 40, 50, 60, 70, 80, 90 }, IntTuple9.class));
        }

        @ParameterizedTest(name = "from {0}")
        @MethodSource("oversizedInputs")
        void from_tenElements_rejectsUnsupportedArity(int[] values) {
            assertThrows(IllegalArgumentException.class, () -> IntTuple.from(values));
        }

        private static Stream<int[]> oversizedInputs() {
            return Stream.of(new int[10], new int[] { 1, 2, 3, 4, 5, 6, 7, 8, 9, 10 });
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
        void min_returnsSmallestComponent(int[] values, int expected) {
            assertEquals(expected, createWithOf(values).min());
        }

        private static Stream<Arguments> minInputs() {
            return Stream.of(Arguments.of(new int[] { 1 }, 1), Arguments.of(new int[] { 42 }, 42), Arguments.of(new int[] { 1, 2 }, 1),
                    Arguments.of(new int[] { 3, 1 }, 1), Arguments.of(new int[] { Integer.MAX_VALUE, Integer.MAX_VALUE / 2 }, Integer.MAX_VALUE / 2),
                    Arguments.of(new int[] { 3, 1, 2 }, 1), Arguments.of(new int[] { 30, 10, 20 }, 10), Arguments.of(new int[] { 100, 5, 50 }, 5),
                    Arguments.of(new int[] { 5, 5, 5 }, 5), Arguments.of(new int[] { -10, -50, -20 }, -50), Arguments.of(new int[] { -100, 0, 100 }, -100),
                    Arguments.of(new int[] { -1, -2, -3 }, -3), Arguments.of(new int[] { Integer.MAX_VALUE, 0, Integer.MIN_VALUE }, Integer.MIN_VALUE),
                    Arguments.of(new int[] { 0, 0, 0, 0 }, 0), Arguments.of(new int[] { 5, 2, 8, 1 }, 1),
                    Arguments.of(new int[] { -100, -50, 0, 50, 100 }, -100), Arguments.of(new int[] { 100, 500, 300, 200, 400 }, 100));
        }

        @ParameterizedTest(name = "arity {0}: min finds MIN_VALUE at every position")
        @ValueSource(ints = { 2, 3, 4, 5, 6, 7, 8, 9 })
        void min_allArities_findsMinValueAtEveryPosition(int arity) {
            for (int pos = 0; pos < arity; pos++) {
                int[] values = new int[arity];
                Arrays.fill(values, 10);
                values[pos] = Integer.MIN_VALUE;
                assertEquals(Integer.MIN_VALUE, createWithOf(values).min(), "arity=" + arity + " pos=" + pos);

                int[] maxArr = new int[arity];
                Arrays.fill(maxArr, -10);
                maxArr[pos] = Integer.MAX_VALUE;
                assertEquals(-10, createWithOf(maxArr).min(), "arity=" + arity + " pos=" + pos);
            }
        }

        @Test
        void min_emptyTuple_throwsNoSuchElementException() {
            IntTuple0 concrete = IntTuple.of();
            IntTuple<?> base = concrete;

            assertThrows(NoSuchElementException.class, concrete::min);
            assertThrows(NoSuchElementException.class, base::min);
        }
    }

    @Nested
    class MaxTests {

        @ParameterizedTest(name = "max {0} = {1}")
        @MethodSource("maxInputs")
        void max_returnsLargestComponent(int[] values, int expected) {
            assertEquals(expected, createWithOf(values).max());
        }

        private static Stream<Arguments> maxInputs() {
            return Stream.of(Arguments.of(new int[] { 1 }, 1), Arguments.of(new int[] { 42 }, 42), Arguments.of(new int[] { 1, 2 }, 2),
                    Arguments.of(new int[] { 3, 1 }, 3), Arguments.of(new int[] { Integer.MAX_VALUE, Integer.MAX_VALUE / 2 }, Integer.MAX_VALUE),
                    Arguments.of(new int[] { 3, 1, 2 }, 3), Arguments.of(new int[] { 30, 10, 20 }, 30), Arguments.of(new int[] { 100, 5, 50 }, 100),
                    Arguments.of(new int[] { 5, 5, 5 }, 5), Arguments.of(new int[] { -10, -50, -20 }, -10), Arguments.of(new int[] { -100, 0, 100 }, 100),
                    Arguments.of(new int[] { -1, -2, -3 }, -1), Arguments.of(new int[] { Integer.MAX_VALUE, 0, Integer.MIN_VALUE }, Integer.MAX_VALUE),
                    Arguments.of(new int[] { 0, 0, 0, 0 }, 0), Arguments.of(new int[] { 5, 2, 8, 1 }, 8),
                    Arguments.of(new int[] { -100, -50, 0, 50, 100 }, 100), Arguments.of(new int[] { 100, 500, 300, 200, 400 }, 500));
        }

        @ParameterizedTest(name = "arity {0}: max finds MAX_VALUE at every position")
        @ValueSource(ints = { 2, 3, 4, 5, 6, 7, 8, 9 })
        void max_allArities_findsMaxValueAtEveryPosition(int arity) {
            for (int pos = 0; pos < arity; pos++) {
                int[] values = new int[arity];
                Arrays.fill(values, -10);
                values[pos] = Integer.MAX_VALUE;
                assertEquals(Integer.MAX_VALUE, createWithOf(values).max(), "arity=" + arity + " pos=" + pos);

                int[] minArr = new int[arity];
                Arrays.fill(minArr, 10);
                minArr[pos] = Integer.MIN_VALUE;
                assertEquals(10, createWithOf(minArr).max(), "arity=" + arity + " pos=" + pos);
            }
        }

        @Test
        void max_emptyTuple_throwsNoSuchElementException() {
            IntTuple0 concrete = IntTuple.of();
            IntTuple<?> base = concrete;

            assertThrows(NoSuchElementException.class, concrete::max);
            assertThrows(NoSuchElementException.class, base::max);
        }
    }

    @Nested
    class SumTests {

        @ParameterizedTest(name = "sum {0} = {1}")
        @MethodSource("sumInputs")
        void sum_addsEveryComponent(int[] values, int expected) {
            assertEquals(expected, createWithOf(values).sum());
        }

        private static Stream<Arguments> sumInputs() {
            return Stream.of(Arguments.of(new int[] { 1 }, 1), Arguments.of(new int[] { 42 }, 42), Arguments.of(new int[] { 1, 2 }, 3),
                    Arguments.of(new int[] { 100, 200 }, 300), Arguments.of(new int[] { 1, 2, 3 }, 6), Arguments.of(new int[] { 10, 20, 30 }, 60),
                    Arguments.of(new int[] { 10, -5, 15 }, 20), Arguments.of(new int[] { 5, 5, 5 }, 15), Arguments.of(new int[] { -100, 0, 100 }, 0),
                    Arguments.of(new int[] { -1, -2, -3 }, -6), Arguments.of(new int[] { 1_000_000, 2_000_000, 3_000_000 }, 6_000_000),
                    Arguments.of(new int[] { 0, 0, 0, 0 }, 0), Arguments.of(new int[] { -100, -50, 0, 50, 100 }, 0),
                    Arguments.of(new int[] { 100, 500, 300, 200, 400 }, 1500));
        }

        @Test
        void sum_emptyTuple_returnsZero() {
            IntTuple0 concrete = IntTuple.of();
            IntTuple<?> base = concrete;

            assertEquals(0, concrete.sum());
            assertEquals(0, base.sum());
        }

        @Test
        @SuppressWarnings("deprecation")
        void sum_overflowThrowsArithmeticExceptionAndCancellationSucceeds() {
            assertThrows(ArithmeticException.class, () -> IntTuple.of(Integer.MAX_VALUE, 1).sum());
            assertThrows(ArithmeticException.class, () -> IntTuple.of(Integer.MIN_VALUE, -1).sum());
            assertThrows(ArithmeticException.class, () -> IntTuple.of(Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE).sum());
            assertThrows(ArithmeticException.class, () -> IntTuple.of(Integer.MAX_VALUE, 1, 1, 1, 1, 1, 1, 1, 1).sum());

            // The accumulator is a long, so only the final total must fit in int.
            assertEquals(Integer.MAX_VALUE, IntTuple.of(Integer.MAX_VALUE, 1, -1).sum());
            assertEquals(Integer.MIN_VALUE, IntTuple.of(Integer.MIN_VALUE, -1, 1).sum());
        }

        @ParameterizedTest(name = "arity {0}: overflow and intermediate cancellation at every position")
        @ValueSource(ints = { 2, 3, 4, 5, 6, 7, 8, 9 })
        void sum_allArities_overflowsAtEverySecondPositionAndCancelsOverflowingPrefix(int arity) {
            for (int pos = 1; pos < arity; pos++) {
                int[] posOverflow = new int[arity];
                posOverflow[0] = Integer.MAX_VALUE;
                posOverflow[pos] = 1;
                IntTuple<?> posOverflowTuple = createWithOf(posOverflow);
                assertThrows(ArithmeticException.class, posOverflowTuple::sum, "posOverflow arity=" + arity + " pos=" + pos);

                int[] negOverflow = new int[arity];
                negOverflow[0] = Integer.MIN_VALUE;
                negOverflow[pos] = -1;
                IntTuple<?> negOverflowTuple = createWithOf(negOverflow);
                assertThrows(ArithmeticException.class, negOverflowTuple::sum, "negOverflow arity=" + arity + " pos=" + pos);

                if (pos < arity - 1) {
                    int[] cancelArr = new int[arity];
                    cancelArr[0] = Integer.MAX_VALUE;
                    cancelArr[pos] = Integer.MAX_VALUE;
                    cancelArr[pos + 1] = Integer.MIN_VALUE;
                    assertEquals(Integer.MAX_VALUE - 1, createWithOf(cancelArr).sum(), "cancel arity=" + arity + " pos=" + pos);
                }
            }
        }
    }

    @Nested
    class SumToLongTests {

        @ParameterizedTest(name = "arity {0}: sumToLong returns exact total without int overflow")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void sumToLong_allArities_returnsExactTotalWithoutOverflow(int arity) {
            IntTuple<?> tuple = createWithOf(sampleValues(arity));
            long expectedConsecutive = arity * (arity + 1L) / 2L;
            assertEquals(expectedConsecutive, tuple.sumToLong());

            if (arity == 0) {
                assertTrue(tuple.average().isEmpty());
                return;
            }

            assertEquals((double) expectedConsecutive / arity, tuple.average().getAsDouble());

            int[] allMax = new int[arity];
            Arrays.fill(allMax, Integer.MAX_VALUE);
            IntTuple<?> maxTuple = createWithOf(allMax);
            assertEquals((long) arity * Integer.MAX_VALUE, maxTuple.sumToLong());
            assertEquals((double) maxTuple.sumToLong() / arity, maxTuple.average().getAsDouble());

            int[] allMin = new int[arity];
            Arrays.fill(allMin, Integer.MIN_VALUE);
            IntTuple<?> minTuple = createWithOf(allMin);
            assertEquals((long) arity * Integer.MIN_VALUE, minTuple.sumToLong());
            assertEquals((double) minTuple.sumToLong() / arity, minTuple.average().getAsDouble());
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("sumToLongCases")
        void sumToLong_boundaryAndCancellationCases_returnsExactTotal(String scenario, IntTuple<?> tuple, long expected) {
            assertEquals(expected, tuple.sumToLong(), scenario);
        }

        private static Stream<Arguments> sumToLongCases() {
            return Stream.of(Arguments.of("empty of()", IntTuple.of(), 0L),
                    Arguments.of("MAX_VALUE + 1 overflows int", IntTuple.of(Integer.MAX_VALUE, 1), (long) Integer.MAX_VALUE + 1L),
                    Arguments.of("MIN_VALUE - 1 underflows int", IntTuple.of(Integer.MIN_VALUE, -1), (long) Integer.MIN_VALUE - 1L),
                    Arguments.of("MAX_VALUE + MIN_VALUE", IntTuple.of(Integer.MAX_VALUE, Integer.MIN_VALUE), -1L),
                    Arguments.of("positive overflow cancels back", IntTuple.of(Integer.MAX_VALUE, 1, -1), (long) Integer.MAX_VALUE),
                    Arguments.of("negative overflow cancels back", IntTuple.of(Integer.MIN_VALUE, -1, 1), (long) Integer.MIN_VALUE),
                    Arguments.of("three MAX_VALUE elements", IntTuple.of(Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE), 3L * Integer.MAX_VALUE),
                    Arguments.of("three MIN_VALUE elements", IntTuple.of(Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE), 3L * Integer.MIN_VALUE));
        }

        @Test
        void sumToLong_succeedsWhenSumThrowsArithmeticException() {
            IntTuple2 posOverflow = IntTuple.of(Integer.MAX_VALUE, 1);
            assertThrows(ArithmeticException.class, posOverflow::sum);
            assertEquals(2_147_483_648L, posOverflow.sumToLong());

            IntTuple2 negOverflow = IntTuple.of(Integer.MIN_VALUE, -1);
            assertThrows(ArithmeticException.class, negOverflow::sum);
            assertEquals(-2_147_483_649L, negOverflow.sumToLong());
        }
    }

    @Nested
    class AverageTests {

        @ParameterizedTest(name = "average {0} = {1}")
        @MethodSource("averageInputs")
        void average_returnsArithmeticMean(int[] values, double expected) {
            assertEquals(expected, createWithOf(values).average().getAsDouble());
        }

        private static Stream<Arguments> averageInputs() {
            return Stream.of(Arguments.of(new int[] { 1 }, 1.0), Arguments.of(new int[] { 5 }, 5.0), Arguments.of(new int[] { 42 }, 42.0),
                    Arguments.of(new int[] { 1, 2 }, 1.5), Arguments.of(new int[] { 1, 3 }, 2.0), Arguments.of(new int[] { 10, 20 }, 15.0),
                    Arguments.of(new int[] { 1, 2, 3 }, 2.0), Arguments.of(new int[] { 5, 5, 5 }, 5.0), Arguments.of(new int[] { 10, 20, 30 }, 20.0),
                    Arguments.of(new int[] { 1_000_000, 2_000_000, 3_000_000 }, 2_000_000.0), Arguments.of(new int[] { 0, 0, 0, 0 }, 0.0),
                    Arguments.of(new int[] { 1, 2, 3, 4 }, 2.5), Arguments.of(new int[] { -100, -50, 0, 50, 100 }, 0.0),
                    Arguments.of(new int[] { 100, 500, 300, 200, 400 }, 300.0));
        }

        @ParameterizedTest(name = "arity {0}: average avoids int overflow")
        @ValueSource(ints = { 2, 3, 4, 5, 6, 7, 8, 9 })
        void average_allArities_avoidsIntOverflow(int arity) {
            int[] allMax = new int[arity];
            Arrays.fill(allMax, Integer.MAX_VALUE);
            assertEquals(Integer.MAX_VALUE, createWithOf(allMax).average().getAsDouble());

            int[] allMin = new int[arity];
            Arrays.fill(allMin, Integer.MIN_VALUE);
            assertEquals(Integer.MIN_VALUE, createWithOf(allMin).average().getAsDouble());
        }

        @Test
        void average_emptyTuple_returnsEmptyOptional() {
            IntTuple0 concrete = IntTuple.of();
            IntTuple<?> base = concrete;

            assertTrue(concrete.average().isEmpty());
            assertTrue(base.average().isEmpty());
        }
    }

    @Nested
    class MedianTests {

        @Test
        void median_emptyTuple_throwsNoSuchElementException() {
            IntTuple0 concrete = IntTuple.of();
            IntTuple<?> base = concrete;

            assertThrows(NoSuchElementException.class, concrete::median);
            assertThrows(NoSuchElementException.class, base::median);
        }

        @Test
        void median_pairWidensOperandsBeforeAddition() {
            assertEquals(Integer.MAX_VALUE, IntTuple.of(Integer.MAX_VALUE, Integer.MAX_VALUE).median());
            assertEquals(Integer.MIN_VALUE, IntTuple.of(Integer.MIN_VALUE, Integer.MIN_VALUE).median());
            assertEquals(-0.5d, IntTuple.of(Integer.MIN_VALUE, Integer.MAX_VALUE).median());
        }

        @Test
        void median_evenAritiesPreserveBothSignedMiddleValues() {
            for (final int arity : new int[] { 4, 6, 8 }) {
                for (final int lower : new int[] { Integer.MIN_VALUE + 1, -4, -1, Integer.MAX_VALUE - 2 }) {
                    final int[] values = new int[arity];
                    Arrays.fill(values, 0, arity / 2, Integer.MIN_VALUE);
                    Arrays.fill(values, arity / 2, arity, Integer.MAX_VALUE);
                    values[0] = lower;
                    values[arity - 1] = lower + 1;

                    final IntTuple<?> tuple = createWithOf(values);
                    assertEquals(lower, tuple.lowerMedian());
                    assertEquals(lower + 0.5, tuple.median());
                    assertEquals(lower, tuple.reversed().lowerMedian());
                    assertEquals(lower + 0.5, tuple.reversed().median());
                }
            }
        }

        @Test
        void median_tuple4_all24Permutations() {
            int[][] datasets = { { 1, 2, 3, 4 }, { -5, -5, 10, 10 }, { 7, 7, 7, 7 }, { Integer.MIN_VALUE, -1, 0, Integer.MAX_VALUE },
                    { Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE },
                    { Integer.MAX_VALUE - 1, Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE },
                    { Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE + 1 } };

            for (int[] base : datasets) {
                int[] expected = base.clone();
                Arrays.sort(expected);
                double expectedMedian = ((double) expected[1] + expected[2]) / 2d;
                int expectedLower = expected[1];

                forEachPermutation(base.clone(), 0, perm -> {
                    IntTuple4 tuple = IntTuple.of(perm[0], perm[1], perm[2], perm[3]);
                    assertEquals(Double.doubleToLongBits(expectedMedian), Double.doubleToLongBits(tuple.median()));
                    assertEquals(expectedLower, tuple.lowerMedian());
                });
            }
        }

        @Test
        void median_tuple5_all120Permutations() {
            int[][] datasets = { { 1, 2, 3, 4, 5 }, { -10, -10, 0, 5, 5 }, { 42, 42, 42, 42, 42 }, { Integer.MIN_VALUE, -1, 0, 1, Integer.MAX_VALUE },
                    { Integer.MIN_VALUE, Integer.MIN_VALUE, 0, Integer.MAX_VALUE, Integer.MAX_VALUE } };

            for (int[] base : datasets) {
                int[] expected = base.clone();
                Arrays.sort(expected);
                int expectedLower = expected[2];
                double expectedMedian = expectedLower;

                forEachPermutation(base.clone(), 0, perm -> {
                    IntTuple5 tuple = IntTuple.of(perm[0], perm[1], perm[2], perm[3], perm[4]);
                    assertEquals(expectedLower, tuple.lowerMedian());
                    assertEquals(Double.doubleToLongBits(expectedMedian), Double.doubleToLongBits(tuple.median()));
                });
            }
        }

        private static void forEachPermutation(int[] arr, int start, Consumer<int[]> action) {
            if (start == arr.length) {
                action.accept(arr);
                return;
            }
            for (int i = start; i < arr.length; i++) {
                int tmp = arr[start];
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
        void lowerMedian_selectsLowerMiddleValue(int[] values, int expected) {
            assertEquals(expected, createWithOf(values).lowerMedian());
        }

        private static Stream<Arguments> lowerMedianInputs() {
            return Stream.of(Arguments.of(new int[] { 1 }, 1), Arguments.of(new int[] { 42 }, 42), Arguments.of(new int[] { 1, 2 }, 1),
                    Arguments.of(new int[] { 5, 2 }, 2), Arguments.of(new int[] { 5, 5, 5 }, 5), Arguments.of(new int[] { 3, 1, 2 }, 2),
                    Arguments.of(new int[] { 30, 10, 20 }, 20), Arguments.of(new int[] { Integer.MAX_VALUE, Integer.MIN_VALUE, 0 }, 0),
                    Arguments.of(new int[] { 1, 2, 3, 4 }, 2), Arguments.of(new int[] { 9, 1, 7, 3 }, 3), Arguments.of(new int[] { 50, 10, 30, 20, 40 }, 30),
                    Arguments.of(new int[] { 9, 1, 7, 3, 5, 11 }, 5), Arguments.of(new int[] { 9, 1, 7, 3, 5, 11, 13, 15 }, 7),
                    Arguments.of(new int[] { 9, 1, 7, 3, 5, 11, 13, 15, 17 }, 9));
        }

        @Test
        void lowerMedian_emptyTuple_throwsNoSuchElementException() {
            IntTuple0 concrete = IntTuple.of();
            IntTuple<?> base = concrete;

            assertThrows(NoSuchElementException.class, concrete::lowerMedian);
            assertThrows(NoSuchElementException.class, base::lowerMedian);
        }
    }

    @Nested
    class ReversedTests {

        @ParameterizedTest(name = "arity {0}: reversed returns same instance")
        @ValueSource(ints = { 0, 1 })
        void reversed_emptyAndSingleton_returnsSameInstance(int arity) {
            int[] values = sampleValues(arity);
            IntTuple<?> tuple = createWithOf(values);
            IntTuple<?> reversed = tuple.reversed();

            assertSame(tuple, reversed);
            assertArrayEquals(values, reversed.toArray());
        }

        @ParameterizedTest(name = "reverse all fields at arity {0}")
        @ValueSource(ints = { 2, 3, 4, 5, 6, 7, 8, 9 })
        void reversed_preservesTypeAndReversesEveryField(int arity) {
            int[] values = sampleValues(arity);
            IntTuple<?> tuple = createWithOf(values);
            IntTuple<?> reversed = tuple.reversed();

            assertInstanceOf(tuple.getClass(), reversed);
            assertNotSame(tuple, reversed);
            assertArrayEquals(values, publicFields(tuple));
            int[] fields = publicFields(reversed);
            for (int i = 0; i < arity; i++) {
                assertEquals(values[arity - 1 - i], fields[i], "field " + (i + 1));
            }
        }

        @ParameterizedTest(name = "reverse {0} to {1}")
        @MethodSource("reversedExamples")
        void reversed_reordersBoundaryValues(int[] values, int[] expected) {
            assertArrayEquals(expected, publicFields(createWithOf(values).reversed()));
        }

        private static Stream<Arguments> reversedExamples() {
            return Stream.of(Arguments.of(new int[] { 100, 200 }, new int[] { 200, 100 }),
                    Arguments.of(new int[] { Integer.MAX_VALUE, 0, -1, Integer.MIN_VALUE }, new int[] { Integer.MIN_VALUE, -1, 0, Integer.MAX_VALUE }));
        }
    }

    @Nested
    class ContainsTests {

        @ParameterizedTest(name = "arity {0}: contains checks every component")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void contains_allArities_checksEveryComponentAndRejectsMissingValue(int arity) {
            int[] values = sampleValues(arity);
            IntTuple<?> tuple = createWithOf(values);

            for (int value : values) {
                assertTrue(tuple.contains(value), "missing component " + value);
            }
            assertFalse(tuple.contains(100));
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("containsCases")
        void contains_boundaryCases_matchExpectedMembership(String scenario, IntTuple<?> tuple, int[] present, int[] absent) {
            for (int value : present) {
                assertTrue(tuple.contains(value), scenario + ": expected to contain " + value);
            }
            for (int value : absent) {
                assertFalse(tuple.contains(value), scenario + ": expected to exclude " + value);
            }
        }

        private static Stream<Arguments> containsCases() {
            return Stream.of(Arguments.of("empty", IntTuple.of(), new int[] {}, new int[] { 0, 1, 42 }),
                    Arguments.of("duplicate components", IntTuple.of(10, 10), new int[] { 10 }, new int[] { 1 }),
                    Arguments.of("negative and zero", IntTuple.of(-10, 0, 10), new int[] { -10, 0, 10 }, new int[] { 5 }), Arguments.of("int bounds",
                            IntTuple.of(Integer.MIN_VALUE, 0, Integer.MAX_VALUE), new int[] { Integer.MIN_VALUE, 0, Integer.MAX_VALUE }, new int[] { 1, -1 }));
        }
    }

    @Nested
    class ToArrayTests {

        @ParameterizedTest(name = "arity {0}: toArray returns independent copy")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void toArray_allArities_returnsIndependentCopyWithElementsInOrder(int arity) {
            int[] values = sampleValues(arity);
            IntTuple<?> tuple = createWithOf(values);

            int[] first = tuple.toArray();
            int[] second = tuple.toArray();

            assertNotNull(first);
            assertNotSame(first, second);
            assertArrayEquals(values, first);
            assertArrayEquals(values, second);

            if (arity > 0) {
                first[0] = 999;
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
            int[] values = sampleValues(arity);
            IntTuple<?> tuple = createWithOf(values);

            IntList first = tuple.toList();
            IntList second = tuple.toList();

            assertNotNull(first);
            assertNotSame(first, second);
            assertEquals(arity, first.size());
            for (int i = 0; i < arity; i++) {
                assertEquals(values[i], first.get(i));
            }

            if (arity > 0) {
                first.set(0, 999);
            }
            first.add(1000);
            assertEquals(arity, second.size());
            assertArrayEquals(values, tuple.toArray());
        }
    }

    @Nested
    class ForEachTests {

        @ParameterizedTest(name = "arity {0}: forEach visits components in order")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void forEach_allArities_visitsEveryComponentInOrder(int arity) {
            int[] values = sampleValues(arity);
            IntTuple<?> tuple = createWithOf(values);
            List<Integer> visited = new ArrayList<>();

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
            int[] values = sampleValues(arity);
            IntTuple<?> tuple = createWithOf(values);
            int expectedSum = arity * (arity + 1) / 2;

            assertArrayEquals(values, tuple.stream().toArray());
            assertEquals(arity, tuple.stream().count());
            assertEquals(expectedSum, tuple.stream().sum());
        }

        @Test
        void stream_filter_countsMatchingElements() {
            IntTuple3 tuple = IntTuple.of(10, 20, 30);
            assertEquals(2L, tuple.stream().filter(i -> i > 15).count());
        }

        @ParameterizedTest(name = "arity {0}: stream exports are independent")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void stream_allArities_exportsAreIndependentFromArrayMutations(int arity) {
            int[] input = new int[arity];
            for (int i = 0; i < arity; i++) {
                input[i] = i * 3 - 5;
            }

            IntTuple<?> tuple = createWithOf(input);
            int[] first = tuple.stream().toArray();
            int[] second = tuple.stream().toArray();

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
            IntTuple3 tuple = IntTuple.of(1, 2, 3);
            List<Integer> captured = new ArrayList<>();

            tuple.accept(t -> {
                captured.add(t._1);
                captured.add(t._2);
                captured.add(t._3);
            });

            assertEquals(List.of(1, 2, 3), captured);
        }

        @Test
        void accept_pairConsumer_passesComponentsInOrderOnce() {
            IntTuple2 tuple = IntTuple.of(3, 4);
            List<Integer> captured = new ArrayList<>();
            AtomicInteger product = new AtomicInteger();

            tuple.accept((a, b) -> {
                captured.add(a);
                captured.add(b);
                product.set(a * b);
            });

            assertEquals(List.of(3, 4), captured);
            assertEquals(12, product.get());
        }

        @Test
        void accept_tripleConsumer_passesComponentsInOrderOnce() {
            IntTuple3 tuple = IntTuple.of(1, 2, 3);
            List<Integer> captured = new ArrayList<>();
            AtomicInteger sum = new AtomicInteger();

            tuple.accept((a, b, c) -> {
                captured.add(a);
                captured.add(b);
                captured.add(c);
                sum.set(a + b + c);
            });

            assertEquals(List.of(1, 2, 3), captured);
            assertEquals(6, sum.get());
        }
    }

    @Nested
    class MapTests {

        @Test
        void map_pair_appliesPrimitiveBiFunction() {
            IntTuple2 tuple = IntTuple.of(3, 4);

            int product = tuple.map((a, b) -> a * b);
            int sum = tuple.map((a, b) -> a + b);
            String formatted = tuple.map((a, b) -> a + "+" + b + "=" + (a + b));

            assertEquals(12, product);
            assertEquals(7, sum);
            assertEquals("3+4=7", formatted);
        }

        @Test
        void map_triple_appliesPrimitiveTriFunction() {
            IntTuple3 tuple = IntTuple.of(1, 2, 3);

            int product = tuple.map((a, b, c) -> a * b * c);
            int sum = tuple.map((a, b, c) -> a + b + c);
            String formatted = tuple.map((a, b, c) -> a + "+" + b + "+" + c + "=" + (a + b + c));

            assertEquals(6, product);
            assertEquals(6, sum);
            assertEquals("1+2+3=6", formatted);
        }
    }

    @Nested
    class FilterTests {

        @Test
        void filter_wholeTuplePredicate_returnsTupleOnlyWhenPredicateMatches() {
            IntTuple3 tuple = IntTuple.of(1, 2, 3);

            Optional<IntTuple3> matched = tuple.filter(t -> t._1 == 1);
            assertTrue(matched.isPresent());
            assertSame(tuple, matched.get());

            assertFalse(tuple.filter(t -> t._1 == 99).isPresent());
        }

        @Test
        void filter_pair_returnsTupleOnlyWhenPredicateMatches() {
            IntTuple2 tuple = IntTuple.of(3, 4);

            Optional<IntTuple2> matched = tuple.filter((a, b) -> a + b > 5);
            assertTrue(matched.isPresent());
            assertSame(tuple, matched.get());

            assertFalse(tuple.filter((a, b) -> a + b > 10).isPresent());
            assertFalse(tuple.filter((a, b) -> a > b).isPresent());
            assertFalse(IntTuple.of(1, 1).filter((a, b) -> a + b > 5).isPresent());
        }

        @Test
        void filter_triple_returnsTupleOnlyWhenPredicateMatches() {
            IntTuple3 tuple = IntTuple.of(1, 2, 3);

            Optional<IntTuple3> matched = tuple.filter((a, b, c) -> a + b + c > 5);
            assertTrue(matched.isPresent());
            assertSame(tuple, matched.get());

            assertFalse(tuple.filter((a, b, c) -> a + b + c > 10).isPresent());
            assertFalse(tuple.filter((a, b, c) -> a > b).isPresent());
            assertFalse(IntTuple.of(1, 1, 1).filter((a, b, c) -> a + b + c > 10).isPresent());
        }
    }

    @Nested
    class ToOptionalTests {

        @ParameterizedTest(name = "arity {0}: toOptional wraps same instance")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void toOptional_allArities_wrapsSameInstance(int arity) {
            IntTuple<?> tuple = createWithOf(sampleValues(arity));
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
            int[] values = { Integer.MIN_VALUE, 7, Integer.MAX_VALUE, -23, 0, 42, 419, -101, 0x76543210 };
            int[] slice = Arrays.copyOf(values, arity);
            IntTuple<?> first = createWithOf(slice);
            IntTuple<?> second = createWithOf(slice);

            assertEquals(Arrays.hashCode(slice), first.hashCode());
            assertEquals(first.hashCode(), first.hashCode());
            assertEquals(first.hashCode(), second.hashCode());
        }

        @Test
        void hashCode_differentValues_distinguishesDistinctTuples() {
            assertNotEquals(IntTuple.of(42).hashCode(), IntTuple.of(100).hashCode());
            assertNotEquals(IntTuple.of(10, 20).hashCode(), IntTuple.of(30, 40).hashCode());
            assertNotEquals(IntTuple.of(10, 20, 30).hashCode(), IntTuple.of(10, 20, 31).hashCode());
        }
    }

    @Nested
    class EqualsTests {

        @ParameterizedTest(name = "arity {0}: equality value contract")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void equals_allArities_obeysValueContract(int arity) {
            int[] values = sampleValues(arity);
            IntTuple<?> tuple = createWithOf(values);
            // A separately constructed empty value verifies equality independently of the factory singleton.
            IntTuple<?> equal = arity == 0 ? new IntTuple0() : createWithOf(values);
            IntTuple<?> third = arity == 0 ? new IntTuple0() : createWithOf(values);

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
                int[] changed = values.clone();
                changed[i] = 100;
                IntTuple<?> different = createWithOf(changed);
                assertFalse(tuple.equals(different), "component " + i);
                assertFalse(different.equals(tuple), "component " + i);
            }

            for (int otherArity = 0; otherArity <= 9; otherArity++) {
                if (otherArity != arity) {
                    IntTuple<?> differentArity = createWithOf(Arrays.copyOf(values, otherArity));
                    assertFalse(tuple.equals(differentArity), "different arity " + otherArity);
                    assertFalse(differentArity.equals(tuple), "reverse comparison with arity " + otherArity);
                }
            }
        }
    }

    @Nested
    class ToStringTests {

        @ParameterizedTest(name = "formats {0} as {1}")
        @MethodSource("formattedValues")
        void toString_allArities_formatsParenthesizedComponents(int[] values, String expected) {
            assertEquals(expected, createWithOf(values).toString());
        }

        private static Stream<Arguments> formattedValues() {
            return Stream.of(Arguments.of(new int[0], "()"), Arguments.of(new int[] { 42 }, "(42)"), Arguments.of(new int[] { 1, 2 }, "(1, 2)"),
                    Arguments.of(new int[] { -10, 0, 10 }, "(-10, 0, 10)"), Arguments.of(new int[] { 1, 2, 3, 4 }, "(1, 2, 3, 4)"),
                    Arguments.of(new int[] { 1, 2, 3, 4, 5 }, "(1, 2, 3, 4, 5)"), Arguments.of(new int[] { 1, 2, 3, 4, 5, 6 }, "(1, 2, 3, 4, 5, 6)"),
                    Arguments.of(new int[] { 1, 2, 3, 4, 5, 6, 7 }, "(1, 2, 3, 4, 5, 6, 7)"),
                    Arguments.of(new int[] { 1, 2, 3, 4, 5, 6, 7, 8 }, "(1, 2, 3, 4, 5, 6, 7, 8)"),
                    Arguments.of(new int[] { 1, 2, 3, 4, 5, 6, 7, 8, 9 }, "(1, 2, 3, 4, 5, 6, 7, 8, 9)"));
        }
    }

    @Nested
    class ContractTests {

        @ParameterizedTest(name = "arity {0}: default exports are detached")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        @SuppressWarnings("deprecation")
        void defaultConstructors_exportDefaultValuesInIndependentArrays(int arity) {
            IntTuple<?> tuple = switch (arity) {
                case 0 -> new IntTuple0();
                case 1 -> new IntTuple1();
                case 2 -> new IntTuple2();
                case 3 -> new IntTuple3();
                case 4 -> new IntTuple4();
                case 5 -> new IntTuple5();
                case 6 -> new IntTuple6();
                case 7 -> new IntTuple7();
                case 8 -> new IntTuple8();
                case 9 -> new IntTuple9();
                default -> throw new IllegalArgumentException("Unsupported tuple arity: " + arity);
            };
            int[] expected = new int[arity];
            int[] first = tuple.toArray();
            int[] second = tuple.toArray();

            assertEquals(arity, tuple.arity());
            assertArrayEquals(expected, first);
            assertArrayEquals(expected, second);
            assertNotSame(first, second);
            if (arity > 0) {
                first[0] = 1;
                assertArrayEquals(expected, second, "each export must have independent storage");
                assertArrayEquals(expected, tuple.toArray(), "mutating an export must not affect the tuple");
            }
        }

        @Test
        void baseType_dispatchesOperationsPolymorphically() {
            final IntTuple<?> tuple = IntTuple.of(4, 1, 3, 2);
            final int[] copy = tuple.toArray();
            copy[0] = 99;

            assertEquals(1, tuple.min());
            assertEquals(4, tuple.max());
            assertEquals(2, tuple.lowerMedian());
            assertEquals(2.5, tuple.median());
            assertEquals(10, tuple.sum());
            assertEquals(10L, tuple.sumToLong());
            assertEquals(2.5, tuple.average().getAsDouble());
            assertTrue(tuple.contains(3));
            assertFalse(tuple.contains(8));
            assertEquals(4, tuple.toArray()[0]);
            assertTrue(tuple.equals(IntTuple.of(4, 1, 3, 2)));
            assertFalse(tuple.equals(IntTuple.of(4, 1, 3, 9)));
            assertFalse(tuple.equals(null));
            assertEquals("(4, 1, 3, 2)", tuple.toString());
        }
    }

    @SuppressWarnings("deprecation")
    private static IntTuple<?> createWithOf(int[] values) {
        return switch (values.length) {
            case 0 -> IntTuple.of();
            case 1 -> IntTuple.of(values[0]);
            case 2 -> IntTuple.of(values[0], values[1]);
            case 3 -> IntTuple.of(values[0], values[1], values[2]);
            case 4 -> IntTuple.of(values[0], values[1], values[2], values[3]);
            case 5 -> IntTuple.of(values[0], values[1], values[2], values[3], values[4]);
            case 6 -> IntTuple.of(values[0], values[1], values[2], values[3], values[4], values[5]);
            case 7 -> IntTuple.of(values[0], values[1], values[2], values[3], values[4], values[5], values[6]);
            case 8 -> IntTuple.of(values[0], values[1], values[2], values[3], values[4], values[5], values[6], values[7]);
            case 9 -> IntTuple.of(values[0], values[1], values[2], values[3], values[4], values[5], values[6], values[7], values[8]);
            default -> throw new IllegalArgumentException("Unsupported tuple arity: " + values.length);
        };
    }

    @SuppressWarnings("deprecation")
    private static int[] publicFields(IntTuple<?> tuple) {
        return switch (tuple) {
            case IntTuple0 t -> new int[0];
            case IntTuple1 t -> new int[] { t._1 };
            case IntTuple2 t -> new int[] { t._1, t._2 };
            case IntTuple3 t -> new int[] { t._1, t._2, t._3 };
            case IntTuple4 t -> new int[] { t._1, t._2, t._3, t._4 };
            case IntTuple5 t -> new int[] { t._1, t._2, t._3, t._4, t._5 };
            case IntTuple6 t -> new int[] { t._1, t._2, t._3, t._4, t._5, t._6 };
            case IntTuple7 t -> new int[] { t._1, t._2, t._3, t._4, t._5, t._6, t._7 };
            case IntTuple8 t -> new int[] { t._1, t._2, t._3, t._4, t._5, t._6, t._7, t._8 };
            case IntTuple9 t -> new int[] { t._1, t._2, t._3, t._4, t._5, t._6, t._7, t._8, t._9 };
        };
    }

    private static int[] sampleValues(int arity) {
        int[] values = { 1, 2, 3, 4, 5, 6, 7, 8, 9 };
        return Arrays.copyOf(values, arity);
    }
}
