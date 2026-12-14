/*
 * Copyright (C) 2020 HaiYang Li
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except
 * in compliance with the License. You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under the License
 * is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express
 * or implied. See the License for the specific language governing permissions and limitations under
 * the License.
 */

package com.landawn.abacus.util;

/**
 * Selects middle values of small floating-point tuples without sorting a temporary array.
 * Widening a float preserves its order under {@link Double#compare(double, double)}, including
 * signed zeros and the placement of all NaNs after positive infinity.
 */
final class FloatingMedian {
    private static final long NEGATIVE_NAN_COUNT = (1L << (Double.PRECISION - 1)) - 1;

    // Selection compares integral keys. Average the two original values only after selection.
    private static final IntegralMedian.Midpoint KEY_MIDPOINT = (first, second) -> midpoint(value(first), value(second));

    private FloatingMedian() {
    }

    static double midpoint(final double first, final double second) {
        final double sum = first + second;

        // Halve first only for an infinite sum. This recovers finite overflow and
        // leaves actual infinities unchanged. Adding first preserves tiny operands.
        return Double.isInfinite(sum) ? first / 2d + second / 2d : sum / 2d;
    }

    // Reversing the magnitude bits of negatives puts -0 just before +0 in signed long
    // order. Only the 2^52 - 1 negative NaN encodings then precede negative infinity.
    // Subtracting their count wraps them to the end, so NaNs of either sign sort last.
    // The inverse restores the selected encoding without canonicalizing NaN payloads.
    private static long key(final double value) {
        return reverseNegativeMagnitude(Double.doubleToRawLongBits(value)) - NEGATIVE_NAN_COUNT;
    }

    private static double value(final long key) {
        return Double.longBitsToDouble(reverseNegativeMagnitude(key + NEGATIVE_NAN_COUNT));
    }

    private static long reverseNegativeMagnitude(final long bits) {
        return bits ^ ((bits >> 63) & Long.MAX_VALUE);
    }

    static double of(final double _1, final double _2, final double _3) {
        return value(IntegralMedian.of(key(_1), key(_2), key(_3)));
    }

    static double of(final double _1, final double _2, final double _3, final double _4) {
        return IntegralMedian.middle(key(_1), key(_2), key(_3), key(_4), KEY_MIDPOINT);
    }

    static double lower(final double _1, final double _2, final double _3, final double _4) {
        return value(IntegralMedian.lower(key(_1), key(_2), key(_3), key(_4)));
    }

    static double of(final double _1, final double _2, final double _3, final double _4, final double _5) {
        return value(IntegralMedian.of(key(_1), key(_2), key(_3), key(_4), key(_5)));
    }

    static double of(final double _1, final double _2, final double _3, final double _4, final double _5, final double _6) {
        return IntegralMedian.middle(key(_1), key(_2), key(_3), key(_4), key(_5), key(_6), KEY_MIDPOINT);
    }

    static double lower(final double _1, final double _2, final double _3, final double _4, final double _5, final double _6) {
        return value(IntegralMedian.lower(key(_1), key(_2), key(_3), key(_4), key(_5), key(_6)));
    }

    static double of(final double _1, final double _2, final double _3, final double _4, final double _5, final double _6, final double _7) {
        return value(IntegralMedian.of(key(_1), key(_2), key(_3), key(_4), key(_5), key(_6), key(_7)));
    }

    static double of(final double _1, final double _2, final double _3, final double _4, final double _5, final double _6, final double _7, final double _8) {
        return IntegralMedian.middle(key(_1), key(_2), key(_3), key(_4), key(_5), key(_6), key(_7), key(_8), KEY_MIDPOINT);
    }

    static double lower(final double _1, final double _2, final double _3, final double _4, final double _5, final double _6, final double _7,
            final double _8) {
        return value(IntegralMedian.lower(key(_1), key(_2), key(_3), key(_4), key(_5), key(_6), key(_7), key(_8)));
    }

    static double of(final double _1, final double _2, final double _3, final double _4, final double _5, final double _6, final double _7, final double _8,
            final double _9) {
        return value(IntegralMedian.of(key(_1), key(_2), key(_3), key(_4), key(_5), key(_6), key(_7), key(_8), key(_9)));
    }
}
