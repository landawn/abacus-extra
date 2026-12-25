package com.landawn.abacus.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.Random;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class IntegralMedianTest {

    private static final int[] INT_POOL = { Integer.MIN_VALUE, -100, -1, 0, 1, 100, Integer.MAX_VALUE };

    private static final long[] LONG_POOL = { Long.MIN_VALUE, Integer.MIN_VALUE - 1L, -10L, -1L, 0L, 1L, 10L, Integer.MAX_VALUE + 1L, Long.MAX_VALUE };

    @Nested
    class TripleTests {

        @Test
        void intAndLongTriplesSelectTheMiddleValueIncludingTies() {
            for (final int a : INT_POOL) {
                for (final int b : INT_POOL) {
                    for (final int c : INT_POOL) {
                        final int[] sorted = { a, b, c };
                        Arrays.sort(sorted);
                        assertEquals(sorted[1], IntegralMedian.of(a, b, c));
                        assertEquals(sorted[1], IntegralMedian.of((long) a, b, c));
                    }
                }
            }
        }

        @Test
        void longTriplesSelectTheMiddleValueAcrossSignedLongLimits() {
            for (final long a : LONG_POOL) {
                for (final long b : LONG_POOL) {
                    for (final long c : LONG_POOL) {
                        final long[] sorted = { a, b, c };
                        Arrays.sort(sorted);
                        assertEquals(sorted[1], IntegralMedian.of(a, b, c));
                    }
                }
            }
        }
    }

    @Nested
    class EvenMiddleTests {

        @ParameterizedTest(name = "arity {0}")
        @ValueSource(ints = { 4, 6, 8 })
        void intMiddlePassesTheUnorderedMiddlePairForEvenArities(final int size) {
            final Random random = new Random(20261214L + size);
            final int[] values = new int[size];
            for (int trial = 0; trial < 256; trial++) {
                for (int i = 0; i < size; i++) {
                    values[i] = INT_POOL[random.nextInt(INT_POOL.length)];
                }

                final int[] sorted = values.clone();
                Arrays.sort(sorted);
                final int expectedLower = sorted[size / 2 - 1];
                final int expectedUpper = sorted[size / 2];
                final double sentinel = trial + 0.5d;
                final int[] captured = new int[2];
                final IntegralMedian.IntMidpoint recorder = (first, second) -> {
                    captured[0] = first;
                    captured[1] = second;
                    return sentinel;
                };

                final double result = switch (size) {
                    case 4 -> IntegralMedian.middle(values[0], values[1], values[2], values[3], recorder);
                    case 6 -> IntegralMedian.middle(values[0], values[1], values[2], values[3], values[4], values[5], recorder);
                    case 8 -> IntegralMedian.middle(values[0], values[1], values[2], values[3], values[4], values[5], values[6], values[7], recorder);
                    default -> throw new AssertionError("Unexpected arity: " + size);
                };

                assertEquals(sentinel, result);
                assertEquals(expectedLower, Math.min(captured[0], captured[1]));
                assertEquals(expectedUpper, Math.max(captured[0], captured[1]));
            }
        }

        @ParameterizedTest(name = "arity {0}")
        @ValueSource(ints = { 4, 6, 8 })
        void longMiddlePassesTheUnorderedMiddlePairForEvenArities(final int size) {
            final Random random = new Random(20261213L + size);
            final long[] values = new long[size];
            for (int trial = 0; trial < 256; trial++) {
                for (int i = 0; i < size; i++) {
                    values[i] = LONG_POOL[random.nextInt(LONG_POOL.length)];
                }

                final long[] sorted = values.clone();
                Arrays.sort(sorted);
                final long expectedLower = sorted[size / 2 - 1];
                final long expectedUpper = sorted[size / 2];
                final double sentinel = trial + 0.25d;
                final long[] captured = new long[2];
                final IntegralMedian.Midpoint recorder = (first, second) -> {
                    captured[0] = first;
                    captured[1] = second;
                    return sentinel;
                };

                final double result = switch (size) {
                    case 4 -> IntegralMedian.middle(values[0], values[1], values[2], values[3], recorder);
                    case 6 -> IntegralMedian.middle(values[0], values[1], values[2], values[3], values[4], values[5], recorder);
                    case 8 -> IntegralMedian.middle(values[0], values[1], values[2], values[3], values[4], values[5], values[6], values[7], recorder);
                    default -> throw new AssertionError("Unexpected arity: " + size);
                };

                assertEquals(sentinel, result);
                assertEquals(expectedLower, Math.min(captured[0], captured[1]));
                assertEquals(expectedUpper, Math.max(captured[0], captured[1]));
            }
        }
    }

    @Nested
    class EvenLowerTests {

        @ParameterizedTest(name = "arity {0}")
        @ValueSource(ints = { 4, 6, 8 })
        void lowerDistinguishesMinimumSentinelMultiplicityForEvenArities(final int size) {
            final int[] ints = new int[size];
            Arrays.fill(ints, Integer.MIN_VALUE + 1);
            Arrays.fill(ints, 0, size / 2 - 1, Integer.MIN_VALUE);
            assertLowerMatchesSorted(ints);
            ints[size - 1] = Integer.MIN_VALUE;
            assertLowerMatchesSorted(ints);

            final long[] longs = new long[size];
            Arrays.fill(longs, Long.MIN_VALUE + 1L);
            Arrays.fill(longs, 0, size / 2 - 1, Long.MIN_VALUE);
            assertLowerMatchesSorted(longs);
            longs[size - 1] = Long.MIN_VALUE;
            assertLowerMatchesSorted(longs);
        }
    }

    @Nested
    class AritiesFourToNineTests {

        @ParameterizedTest(name = "arity {0}")
        @ValueSource(ints = { 4, 5, 6, 7, 8, 9 })
        void largerIntAndLongOverloadsMatchSortedOrderAcrossAritiesFourToNine(final int len) {
            final Random random = new Random(20261212L);
            for (int trial = 0; trial < 2000; trial++) {
                final int[] ints = new int[9];
                final long[] longs = new long[9];
                for (int i = 0; i < 9; i++) {
                    ints[i] = INT_POOL[random.nextInt(INT_POOL.length)];
                    longs[i] = LONG_POOL[random.nextInt(LONG_POOL.length)];
                }

                final int[] sortedInts = Arrays.copyOf(ints, len);
                Arrays.sort(sortedInts);
                final long[] sortedLongs = Arrays.copyOf(longs, len);
                Arrays.sort(sortedLongs);

                switch (len) {
                    case 4 -> {
                        assertEquals(sortedInts[1], IntegralMedian.lower(ints[0], ints[1], ints[2], ints[3]));
                        assertEquals((sortedInts[1] + (long) sortedInts[2]) / 2d, IntegralMedian.of(ints[0], ints[1], ints[2], ints[3]));
                        assertEquals(sortedLongs[1], IntegralMedian.lower(longs[0], longs[1], longs[2], longs[3]));
                        assertEquals(IntegralMean.ofPair(sortedLongs[1], sortedLongs[2]), IntegralMedian.of(longs[0], longs[1], longs[2], longs[3]));
                    }
                    case 5 -> {
                        assertEquals(sortedInts[2], IntegralMedian.of(ints[0], ints[1], ints[2], ints[3], ints[4]));
                        assertEquals(sortedLongs[2], IntegralMedian.of(longs[0], longs[1], longs[2], longs[3], longs[4]));
                    }
                    case 6 -> {
                        assertEquals(sortedInts[2], IntegralMedian.lower(ints[0], ints[1], ints[2], ints[3], ints[4], ints[5]));
                        assertEquals((sortedInts[2] + (long) sortedInts[3]) / 2d, IntegralMedian.of(ints[0], ints[1], ints[2], ints[3], ints[4], ints[5]));
                        assertEquals(sortedLongs[2], IntegralMedian.lower(longs[0], longs[1], longs[2], longs[3], longs[4], longs[5]));
                        assertEquals(IntegralMean.ofPair(sortedLongs[2], sortedLongs[3]),
                                IntegralMedian.of(longs[0], longs[1], longs[2], longs[3], longs[4], longs[5]));
                    }
                    case 7 -> {
                        assertEquals(sortedInts[3], IntegralMedian.of(ints[0], ints[1], ints[2], ints[3], ints[4], ints[5], ints[6]));
                        assertEquals(sortedLongs[3], IntegralMedian.of(longs[0], longs[1], longs[2], longs[3], longs[4], longs[5], longs[6]));
                    }
                    case 8 -> {
                        assertEquals(sortedInts[3], IntegralMedian.lower(ints[0], ints[1], ints[2], ints[3], ints[4], ints[5], ints[6], ints[7]));
                        assertEquals((sortedInts[3] + (long) sortedInts[4]) / 2d,
                                IntegralMedian.of(ints[0], ints[1], ints[2], ints[3], ints[4], ints[5], ints[6], ints[7]));
                        assertEquals(sortedLongs[3], IntegralMedian.lower(longs[0], longs[1], longs[2], longs[3], longs[4], longs[5], longs[6], longs[7]));
                        assertEquals(IntegralMean.ofPair(sortedLongs[3], sortedLongs[4]),
                                IntegralMedian.of(longs[0], longs[1], longs[2], longs[3], longs[4], longs[5], longs[6], longs[7]));
                    }
                    case 9 -> {
                        assertEquals(sortedInts[4], IntegralMedian.of(ints[0], ints[1], ints[2], ints[3], ints[4], ints[5], ints[6], ints[7], ints[8]));
                        assertEquals(sortedLongs[4],
                                IntegralMedian.of(longs[0], longs[1], longs[2], longs[3], longs[4], longs[5], longs[6], longs[7], longs[8]));
                    }
                    default -> throw new AssertionError();
                }
            }
        }
    }

    private static void assertLowerMatchesSorted(final int[] values) {
        final int[] sorted = values.clone();
        Arrays.sort(sorted);
        final int actual = switch (values.length) {
            case 4 -> IntegralMedian.lower(values[0], values[1], values[2], values[3]);
            case 6 -> IntegralMedian.lower(values[0], values[1], values[2], values[3], values[4], values[5]);
            case 8 -> IntegralMedian.lower(values[0], values[1], values[2], values[3], values[4], values[5], values[6], values[7]);
            default -> throw new AssertionError("Unexpected arity: " + values.length);
        };
        assertEquals(sorted[values.length / 2 - 1], actual);
    }

    private static void assertLowerMatchesSorted(final long[] values) {
        final long[] sorted = values.clone();
        Arrays.sort(sorted);
        final long actual = switch (values.length) {
            case 4 -> IntegralMedian.lower(values[0], values[1], values[2], values[3]);
            case 6 -> IntegralMedian.lower(values[0], values[1], values[2], values[3], values[4], values[5]);
            case 8 -> IntegralMedian.lower(values[0], values[1], values[2], values[3], values[4], values[5], values[6], values[7]);
            default -> throw new AssertionError("Unexpected arity: " + values.length);
        };
        assertEquals(sorted[values.length / 2 - 1], actual);
    }
}
