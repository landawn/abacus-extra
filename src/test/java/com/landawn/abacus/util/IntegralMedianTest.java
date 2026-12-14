package com.landawn.abacus.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

@SuppressWarnings("deprecation")
class IntegralMedianTest {

    @Test
    void tiesAtPrimitiveLimitsKeepTheirMultiplicity() {
        for (final int size : new int[] { 4, 6, 8 }) {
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
    }

    @Test
    void middlePairSurvivesEveryGrouping() {
        // Permute distinct values to exercise every possible grouping of minima and maxima.
        checkPairings(new int[] { Integer.MIN_VALUE, -23, 17, Integer.MAX_VALUE }, 0);
        checkPairings(new int[] { Integer.MIN_VALUE, -30, -23, 17, 30, Integer.MAX_VALUE }, 0);
        checkPairings(new int[] { Integer.MIN_VALUE, -40, -30, -23, 17, 30, 40, Integer.MAX_VALUE }, 0);
    }

    @Test
    void longCandidatesRemainExactUntilTheFinalMean() {
        // The lower candidate is halfway between adjacent doubles. Rounding it
        // before taking the mean would move the final result down by one ulp.
        final long lo = (1L << 53) + 1;
        final long hi = lo + 1;
        for (final int size : new int[] { 4, 6, 8 }) {
            final long[] values = new long[size];
            java.util.Arrays.fill(values, 0, size / 2, Long.MIN_VALUE);
            java.util.Arrays.fill(values, size / 2, size, Long.MAX_VALUE);
            values[0] = hi;
            values[size - 1] = lo;
            final LongTuple<?> tuple = LongTuple.from(values);
            assertEquals(lo, tuple.lowerMedian());
            assertEquals((double) hi, tuple.median());

            // The midpoint of this pair is just above a tie and its total exceeds Long.MAX_VALUE.
            values[0] = Long.MAX_VALUE;
            values[size - 1] = 1026L;
            assertEquals(0x1.0000000000001p62, LongTuple.from(values).median());

            final long[] odd = java.util.Arrays.copyOf(values, size + 1);
            odd[size] = lo;
            assertEquals(lo, LongTuple.from(odd).lowerMedian());
        }
    }

    @Test
    void intAndLongOverloadsMatchSortedOrderAcrossArities3To9() {
        // Exhaustive check on arity 3 plus randomized extremes on arities 4..9.
        final int[] intPool = { Integer.MIN_VALUE, -100, -1, 0, 1, 100, Integer.MAX_VALUE };
        for (final int a : intPool) {
            for (final int b : intPool) {
                for (final int c : intPool) {
                    final int[] sorted = { a, b, c };
                    java.util.Arrays.sort(sorted);
                    assertEquals(sorted[1], IntegralMedian.of(a, b, c));
                    assertEquals((long) sorted[1], IntegralMedian.of((long) a, b, c));
                }
            }
        }

        final java.util.Random random = new java.util.Random(20261212L);
        final long[] longPool = { Long.MIN_VALUE, Integer.MIN_VALUE - 1L, -10L, -1L, 0L, 1L, 10L, Integer.MAX_VALUE + 1L, Long.MAX_VALUE };
        for (int trial = 0; trial < 2000; trial++) {
            final int[] ia = new int[9];
            final long[] la = new long[9];
            for (int i = 0; i < 9; i++) {
                ia[i] = intPool[random.nextInt(intPool.length)];
                la[i] = longPool[random.nextInt(longPool.length)];
            }

            for (int len = 4; len <= 9; len++) {
                final int[] is = java.util.Arrays.copyOf(ia, len);
                java.util.Arrays.sort(is);
                final long[] ls = java.util.Arrays.copyOf(la, len);
                java.util.Arrays.sort(ls);

                switch (len) {
                    case 4 -> {
                        assertEquals(is[1], IntegralMedian.lower(ia[0], ia[1], ia[2], ia[3]));
                        assertEquals((is[1] + (long) is[2]) / 2d, IntegralMedian.of(ia[0], ia[1], ia[2], ia[3]));
                        assertEquals(ls[1], IntegralMedian.lower(la[0], la[1], la[2], la[3]));
                        assertEquals(IntegralMean.ofPair(ls[1], ls[2]), IntegralMedian.of(la[0], la[1], la[2], la[3]));
                    }
                    case 5 -> {
                        assertEquals(is[2], IntegralMedian.of(ia[0], ia[1], ia[2], ia[3], ia[4]));
                        assertEquals(ls[2], IntegralMedian.of(la[0], la[1], la[2], la[3], la[4]));
                    }
                    case 6 -> {
                        assertEquals(is[2], IntegralMedian.lower(ia[0], ia[1], ia[2], ia[3], ia[4], ia[5]));
                        assertEquals((is[2] + (long) is[3]) / 2d, IntegralMedian.of(ia[0], ia[1], ia[2], ia[3], ia[4], ia[5]));
                        assertEquals(ls[2], IntegralMedian.lower(la[0], la[1], la[2], la[3], la[4], la[5]));
                        assertEquals(IntegralMean.ofPair(ls[2], ls[3]), IntegralMedian.of(la[0], la[1], la[2], la[3], la[4], la[5]));
                    }
                    case 7 -> {
                        assertEquals(is[3], IntegralMedian.of(ia[0], ia[1], ia[2], ia[3], ia[4], ia[5], ia[6]));
                        assertEquals(ls[3], IntegralMedian.of(la[0], la[1], la[2], la[3], la[4], la[5], la[6]));
                    }
                    case 8 -> {
                        assertEquals(is[3], IntegralMedian.lower(ia[0], ia[1], ia[2], ia[3], ia[4], ia[5], ia[6], ia[7]));
                        assertEquals((is[3] + (long) is[4]) / 2d, IntegralMedian.of(ia[0], ia[1], ia[2], ia[3], ia[4], ia[5], ia[6], ia[7]));
                        assertEquals(ls[3], IntegralMedian.lower(la[0], la[1], la[2], la[3], la[4], la[5], la[6], la[7]));
                        assertEquals(IntegralMean.ofPair(ls[3], ls[4]), IntegralMedian.of(la[0], la[1], la[2], la[3], la[4], la[5], la[6], la[7]));
                    }
                    case 9 -> {
                        assertEquals(is[4], IntegralMedian.of(ia[0], ia[1], ia[2], ia[3], ia[4], ia[5], ia[6], ia[7], ia[8]));
                        assertEquals(ls[4], IntegralMedian.of(la[0], la[1], la[2], la[3], la[4], la[5], la[6], la[7], la[8]));
                    }
                    default -> throw new AssertionError();
                }
            }
        }
    }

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
                assertEquals((double) expected, tuple.median());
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
}
