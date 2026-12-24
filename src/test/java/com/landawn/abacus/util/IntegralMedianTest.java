package com.landawn.abacus.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class IntegralMedianTest {

    private static final int[] INT_POOL = { Integer.MIN_VALUE, -100, -1, 0, 1, 100, Integer.MAX_VALUE };

    @Test
    void intAndLongTriplesSelectTheMiddleValueIncludingTies() {
        for (final int a : INT_POOL) {
            for (final int b : INT_POOL) {
                for (final int c : INT_POOL) {
                    final int[] sorted = { a, b, c };
                    java.util.Arrays.sort(sorted);
                    assertEquals(sorted[1], IntegralMedian.of(a, b, c));
                    assertEquals(sorted[1], IntegralMedian.of((long) a, b, c));
                }
            }
        }
    }

    @Test
    void largerIntAndLongOverloadsMatchSortedOrderAcrossAritiesFourToNine() {
        final java.util.Random random = new java.util.Random(20261212L);
        final long[] longPool = { Long.MIN_VALUE, Integer.MIN_VALUE - 1L, -10L, -1L, 0L, 1L, 10L, Integer.MAX_VALUE + 1L, Long.MAX_VALUE };
        for (int trial = 0; trial < 2000; trial++) {
            final int[] ints = new int[9];
            final long[] longs = new long[9];
            for (int i = 0; i < 9; i++) {
                ints[i] = INT_POOL[random.nextInt(INT_POOL.length)];
                longs[i] = longPool[random.nextInt(longPool.length)];
            }

            for (int len = 4; len <= 9; len++) {
                final int[] sortedInts = java.util.Arrays.copyOf(ints, len);
                java.util.Arrays.sort(sortedInts);
                final long[] sortedLongs = java.util.Arrays.copyOf(longs, len);
                java.util.Arrays.sort(sortedLongs);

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
}
