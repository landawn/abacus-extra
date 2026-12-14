package com.landawn.abacus.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Random;

import org.junit.jupiter.api.Test;

class FloatingMedianTest {

    private static final double[] SPECIAL_VALUES = { Double.NEGATIVE_INFINITY, -Double.MAX_VALUE, -1.0, -Double.MIN_VALUE, -0.0, 0.0, Double.MIN_VALUE, 1.0,
            Double.MAX_VALUE, Double.POSITIVE_INFINITY, Double.NaN };

    @Test
    void of3MatchesSortedDoubleCompareAcrossAllSpecialValueTriples() {
        for (final double a : SPECIAL_VALUES) {
            for (final double b : SPECIAL_VALUES) {
                for (final double c : SPECIAL_VALUES) {
                    final double[] sorted = { a, b, c };
                    java.util.Arrays.sort(sorted);
                    assertExactDouble(sorted[1], FloatingMedian.of(a, b, c));
                }
            }
        }
    }

    @Test
    void rawEncodingsFollowDoubleCompareOrderIncludingNegativeNaNs() {
        final Random random = new Random(170713L);
        final double negativeNaN = Double.longBitsToDouble(0xfff8_0000_0000_0001L);
        final double positiveNaN = Double.longBitsToDouble(0x7fff_ffff_ffff_ffffL);
        checkArray(new double[] { Double.longBitsToDouble(0xfff0_0000_0000_0001L), -1.0, 1.0 });
        checkArray(new double[] { negativeNaN, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY });
        checkArray(new double[] { positiveNaN, Double.NEGATIVE_INFINITY, -0.0, 0.0, negativeNaN });

        for (int size = 3; size <= 9; size++) {
            final double[] values = new double[size];
            for (int trial = 0; trial < 512; trial++) {
                for (int i = 0; i < size; i++) {
                    values[i] = Double.longBitsToDouble(random.nextLong());
                }
                values[trial % size] = (trial & 1) == 0 ? negativeNaN : positiveNaN;
                checkArray(values);
            }
        }
    }

    @Test
    void lowerMedianDistinguishesNegativeInfinityFromTheNextValue() {
        // Negative infinity has the same key as the extra minimum used for even sizes.
        // It must count exactly once per occurrence in the input.
        for (final int size : new int[] { 4, 6, 8 }) {
            final double[] values = new double[size];
            java.util.Arrays.fill(values, -Double.MAX_VALUE);
            java.util.Arrays.fill(values, 0, size / 2 - 1, Double.NEGATIVE_INFINITY);
            checkArray(values);
            values[size - 1] = Double.NEGATIVE_INFINITY;
            checkArray(values);
        }
    }

    @Test
    void selectingANaNRestoresItsOriginalEncoding() {
        // Use quiet NaNs so a floating-point load cannot silence a signaling NaN.
        for (final long bits : new long[] { 0xfff8_0000_0000_0123L, 0x7ff8_0000_0000_0456L }) {
            final double nan = Double.longBitsToDouble(bits);
            assertEquals(bits, Double.doubleToRawLongBits(FloatingMedian.of(nan, Double.POSITIVE_INFINITY, nan)));
            assertEquals(bits, Double.doubleToRawLongBits(FloatingMedian.lower(nan, nan, 0d, nan)));
        }
    }

    @Test
    void lowerAndMedianMatchSortedOrderAcrossAllPermutationsOfArities4To7() {
        checkAllPermutations(new double[] { Double.NEGATIVE_INFINITY, -0.0, 0.0, Double.NaN });
        checkAllPermutations(new double[] { -10.5, -0.0, 0.0, 2.5, Double.POSITIVE_INFINITY });
        checkAllPermutations(new double[] { Double.NEGATIVE_INFINITY, -3.0, -0.0, 0.0, 4.0, Double.NaN });
        checkAllPermutations(new double[] { -Double.MAX_VALUE, -2.0, -0.0, 0.0, 1.5, Double.MAX_VALUE, Double.NaN });
    }

    @Test
    void arities8And9CoverNestedAndDisjointHalves() {
        final Random random = new Random(20261212L);
        final double[] pool = { Double.NEGATIVE_INFINITY, -Double.MAX_VALUE, -100.0, -2.5, -Double.MIN_VALUE, -0.0, 0.0, Double.MIN_VALUE, 2.5, 100.0,
                Double.MAX_VALUE, Double.POSITIVE_INFINITY, Double.NaN, Double.longBitsToDouble(0x7ff8_0000_0000_0001L) };

        // Both middle values belong to one half.
        final double[] secondHalfNested8 = { -10.0, -5.0, 5.0, 10.0, -2.0, -0.0, 0.0, 2.0 };
        final double[] firstHalfNested8 = { -2.0, -0.0, 0.0, 2.0, -10.0, -5.0, 5.0, 10.0 };
        checkArray(secondHalfNested8);
        checkArray(firstHalfNested8);

        // Insert a ninth value below, between, or above the middle values.
        for (final double extra : new double[] { -100.0, -0.0, 0.0, 0.5, 100.0, Double.NaN }) {
            checkArray(new double[] { -10.0, -5.0, 5.0, 10.0, -2.0, -1.0, 1.0, 2.0, extra });
            checkArray(new double[] { -2.0, -1.0, 1.0, 2.0, -10.0, -5.0, 5.0, 10.0, extra });
        }

        // Disjoint halves contribute one middle value each.
        checkArray(new double[] { -4.0, -3.0, -2.0, -0.0, 0.0, 2.0, 3.0, 4.0 });
        checkArray(new double[] { 4.0, 3.0, 2.0, 0.0, -0.0, -2.0, -3.0, -4.0 });
        checkArray(new double[] { -4.0, -3.0, -2.0, -0.0, 0.0, 2.0, 3.0, 4.0, 5.0 });
        checkArray(new double[] { 5.0, 4.0, 3.0, 2.0, 0.0, -0.0, -2.0, -3.0, -4.0 });

        for (int trial = 0; trial < 2000; trial++) {
            final double[] a8 = new double[8];
            for (int i = 0; i < 8; i++) {
                a8[i] = pool[random.nextInt(pool.length)];
            }
            checkArray(a8);

            final double[] a9 = new double[9];
            for (int i = 0; i < 9; i++) {
                a9[i] = pool[random.nextInt(pool.length)];
            }
            checkArray(a9);
        }
    }

    @Test
    void midpointAvoidsOverflowAndPreservesSignedZeroAndInfinities() {
        assertExactDouble(Double.MAX_VALUE, FloatingMedian.midpoint(Double.MAX_VALUE, Double.MAX_VALUE));
        assertExactDouble(-Double.MAX_VALUE, FloatingMedian.midpoint(-Double.MAX_VALUE, -Double.MAX_VALUE));
        assertExactDouble(0.0, FloatingMedian.midpoint(-Double.MAX_VALUE, Double.MAX_VALUE));
        assertExactDouble(Double.MIN_VALUE, FloatingMedian.midpoint(Double.MIN_VALUE, Double.MIN_VALUE));
        assertExactDouble(-0.0, FloatingMedian.midpoint(-Double.MIN_VALUE, 0d));
        assertExactDouble(-0.0, FloatingMedian.midpoint(-0.0, -0.0));
        assertExactDouble(0.0, FloatingMedian.midpoint(-0.0, 0.0));
        assertExactDouble(Double.POSITIVE_INFINITY, FloatingMedian.midpoint(-Double.MAX_VALUE, Double.POSITIVE_INFINITY));
        assertExactDouble(Double.NEGATIVE_INFINITY, FloatingMedian.midpoint(Double.NEGATIVE_INFINITY, Double.MAX_VALUE));
        assertExactDouble(Double.POSITIVE_INFINITY, FloatingMedian.midpoint(Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY));
        assertExactDouble(Double.NEGATIVE_INFINITY, FloatingMedian.midpoint(Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY));
        assertExactDouble(Double.NaN, FloatingMedian.midpoint(Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
        assertExactDouble(Double.NaN, FloatingMedian.midpoint(1.0, Double.NaN));
    }

    private static void checkAllPermutations(final double[] values) {
        permute(values, 0);
    }

    private static void permute(final double[] values, final int start) {
        if (start == values.length) {
            checkArray(values);
            return;
        }

        for (int i = start; i < values.length; i++) {
            final double tmp = values[start];
            values[start] = values[i];
            values[i] = tmp;
            permute(values, start + 1);
            values[i] = values[start];
            values[start] = tmp;
        }
    }

    private static void checkArray(final double[] a) {
        final double[] sorted = a.clone();
        java.util.Arrays.sort(sorted);

        switch (a.length) {
            case 3 -> assertExactDouble(sorted[1], FloatingMedian.of(a[0], a[1], a[2]));
            case 4 -> {
                assertExactDouble(sorted[1], FloatingMedian.lower(a[0], a[1], a[2], a[3]));
                assertExactDouble(FloatingMedian.midpoint(sorted[1], sorted[2]), FloatingMedian.of(a[0], a[1], a[2], a[3]));
            }
            case 5 -> assertExactDouble(sorted[2], FloatingMedian.of(a[0], a[1], a[2], a[3], a[4]));
            case 6 -> {
                assertExactDouble(sorted[2], FloatingMedian.lower(a[0], a[1], a[2], a[3], a[4], a[5]));
                assertExactDouble(FloatingMedian.midpoint(sorted[2], sorted[3]), FloatingMedian.of(a[0], a[1], a[2], a[3], a[4], a[5]));
            }
            case 7 -> assertExactDouble(sorted[3], FloatingMedian.of(a[0], a[1], a[2], a[3], a[4], a[5], a[6]));
            case 8 -> {
                assertExactDouble(sorted[3], FloatingMedian.lower(a[0], a[1], a[2], a[3], a[4], a[5], a[6], a[7]));
                assertExactDouble(FloatingMedian.midpoint(sorted[3], sorted[4]), FloatingMedian.of(a[0], a[1], a[2], a[3], a[4], a[5], a[6], a[7]));
            }
            case 9 -> assertExactDouble(sorted[4], FloatingMedian.of(a[0], a[1], a[2], a[3], a[4], a[5], a[6], a[7], a[8]));
            default -> throw new AssertionError("Unexpected length: " + a.length);
        }
    }

    private static void assertExactDouble(final double expected, final double actual) {
        assertEquals(Double.doubleToLongBits(expected), Double.doubleToLongBits(actual));
    }
}
