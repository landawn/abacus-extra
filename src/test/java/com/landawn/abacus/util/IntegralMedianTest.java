package com.landawn.abacus.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

@SuppressWarnings("deprecation")
class IntegralMedianTest {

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
