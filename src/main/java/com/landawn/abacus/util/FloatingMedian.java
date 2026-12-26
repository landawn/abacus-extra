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
 * Selection uses 32-bit keys for {@code float} inputs and 64-bit keys for {@code double}
 * inputs. The order agrees with {@link Float#compare(float, float)} and
 * {@link Double#compare(double, double)} for unequal values, placing negative zero before
 * positive zero and all NaNs after positive infinity. The keys also distinguish NaN
 * encodings so that selecting a quiet NaN can preserve its original payload.
 */
final class FloatingMedian {
    private static final int NEGATIVE_FLOAT_NAN_COUNT = (1 << (Float.PRECISION - 1)) - 1;
    private static final long NEGATIVE_NAN_COUNT = (1L << (Double.PRECISION - 1)) - 1;

    // Selection compares integral keys. Average the two original values only after selection.
    // Two finite floats summed in double can never overflow, and signed zeros / infinities / NaNs
    // follow exact IEEE-754 rules without an overflow check.
    private static final IntegralMedian.IntMidpoint FLOAT_KEY_MIDPOINT = (first, second) -> ((double) floatValue(first) + (double) floatValue(second)) * 0.5d;
    private static final IntegralMedian.Midpoint KEY_MIDPOINT = (first, second) -> midpoint(value(first), value(second));

    private FloatingMedian() {
    }

    /**
     * Averages two finite values without overflowing or prematurely rounding subnormals.
     * Opposite infinities and NaN inputs produce NaN. Otherwise an infinite operand
     * determines the result.
     *
     * @param first the first value
     * @param second the second value
     * @return the arithmetic midpoint, preserving negative zero when both inputs are negative zero
     */
    static double midpoint(final double first, final double second) {
        final double sum = first + second;

        // Halve first only for an infinite sum. This recovers finite overflow and
        // leaves actual infinities unchanged. Adding first preserves tiny operands.
        return Double.isInfinite(sum) ? first * 0.5d + second * 0.5d : sum * 0.5d;
    }

    private static int floatKey(final float value) {
        return reverseNegativeMagnitude(Float.floatToRawIntBits(value)) - NEGATIVE_FLOAT_NAN_COUNT;
    }

    private static float floatValue(final int key) {
        return Float.intBitsToFloat(reverseNegativeMagnitude(key + NEGATIVE_FLOAT_NAN_COUNT));
    }

    private static int reverseNegativeMagnitude(final int bits) {
        return bits ^ ((bits >> 31) >>> 1);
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
        return bits ^ ((bits >> 63) >>> 1);
    }

    // ---- 32-bit float overloads ----

    static float of(final float _1, final float _2, final float _3) {
        return floatValue(IntegralMedian.of(floatKey(_1), floatKey(_2), floatKey(_3)));
    }

    static double of(final float _1, final float _2, final float _3, final float _4) {
        return IntegralMedian.middle(floatKey(_1), floatKey(_2), floatKey(_3), floatKey(_4), FLOAT_KEY_MIDPOINT);
    }

    static float lower(final float _1, final float _2, final float _3, final float _4) {
        return floatValue(IntegralMedian.lower(floatKey(_1), floatKey(_2), floatKey(_3), floatKey(_4)));
    }

    static float of(final float _1, final float _2, final float _3, final float _4, final float _5) {
        return floatValue(IntegralMedian.of(floatKey(_1), floatKey(_2), floatKey(_3), floatKey(_4), floatKey(_5)));
    }

    static double of(final float _1, final float _2, final float _3, final float _4, final float _5, final float _6) {
        return IntegralMedian.middle(floatKey(_1), floatKey(_2), floatKey(_3), floatKey(_4), floatKey(_5), floatKey(_6), FLOAT_KEY_MIDPOINT);
    }

    static float lower(final float _1, final float _2, final float _3, final float _4, final float _5, final float _6) {
        return floatValue(IntegralMedian.lower(floatKey(_1), floatKey(_2), floatKey(_3), floatKey(_4), floatKey(_5), floatKey(_6)));
    }

    static float of(final float _1, final float _2, final float _3, final float _4, final float _5, final float _6, final float _7) {
        return floatValue(IntegralMedian.of(floatKey(_1), floatKey(_2), floatKey(_3), floatKey(_4), floatKey(_5), floatKey(_6), floatKey(_7)));
    }

    static double of(final float _1, final float _2, final float _3, final float _4, final float _5, final float _6, final float _7, final float _8) {
        return IntegralMedian.middle(floatKey(_1), floatKey(_2), floatKey(_3), floatKey(_4), floatKey(_5), floatKey(_6), floatKey(_7), floatKey(_8),
                FLOAT_KEY_MIDPOINT);
    }

    static float lower(final float _1, final float _2, final float _3, final float _4, final float _5, final float _6, final float _7, final float _8) {
        return floatValue(IntegralMedian.lower(floatKey(_1), floatKey(_2), floatKey(_3), floatKey(_4), floatKey(_5), floatKey(_6), floatKey(_7), floatKey(_8)));
    }

    static float of(final float _1, final float _2, final float _3, final float _4, final float _5, final float _6, final float _7, final float _8,
            final float _9) {
        return floatValue(IntegralMedian.of(floatKey(_1), floatKey(_2), floatKey(_3), floatKey(_4), floatKey(_5), floatKey(_6), floatKey(_7), floatKey(_8),
                floatKey(_9)));
    }

    // ---- 64-bit double overloads ----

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
