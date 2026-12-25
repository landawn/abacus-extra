/*
 * Copyright (C) 2026 HaiYang Li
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

/** Correctly rounded means for integral arrays and fixed-arity tuples. */
final class IntegralMean {
    private IntegralMean() {
    }

    /**
     * Divides the exact total by a positive count, rounding only the final quotient.
     * Callers handle empty inputs before invoking this method.
     *
     * @param total the exact sum of all input values
     * @param count the positive number of input values
     * @return the nearest {@code double} to {@code total / count}, with ties rounded to even
     */
    static double of(final long total, final int count) {
        // Test the exact-integer range [-2^53, 2^53] first via a single unsigned check, then
        // power-of-two counts (exponent-only scaling) and Long.MIN_VALUE (exact power of two).
        if (Long.compareUnsigned(total + (1L << 53), 1L << 54) <= 0 || (count & (count - 1)) == 0 || total == Long.MIN_VALUE) {
            return (double) total / count;
        }

        return ofLarge(total, count);
    }

    private static double ofLarge(final long total, final int count) {
        // Converting a larger total to double before division can round twice. Keep two bits
        // beyond the significand so the low bit can distinguish a tie from a larger fraction.
        final long magnitude = Math.abs(total);
        final long whole = magnitude / count;
        final long remainder = magnitude % count;
        final int bits = Long.SIZE - Long.numberOfLeadingZeros(whole);
        final int shift = Double.PRECISION + 2 - bits;

        // An integral quotient needs only one conversion. With at least 55 significant bits,
        // even the lowest whole-number bit is below the rounding bit, so no scaling is needed.
        if (remainder == 0 || shift <= 0) {
            final long significand = remainder == 0 ? whole : (whole | 1L);
            return total < 0 ? -significand : significand;
        }

        // The magnitude of the mean exceeds 2^22 because count < 2^31. Thus shift is in [1, 32],
        // even the largest possible remainder (< 2^31) fits in a signed long after scaling, and
        // 2^-shift is an exact normal double with no rounding error.
        final long fraction = remainder << shift;
        long scaled = (whole << shift) + fraction / count;

        if (fraction % count != 0) {
            scaled |= 1L; // Sticky bit for all remaining nonzero fractional digits.
        }

        return (total < 0 ? -scaled : scaled) * Double.longBitsToDouble((1023L - shift) << 52);
    }

    /**
     * Returns the nearest {@code double} to the exact mean, with ties rounded to even.
     * The sum of the high parts fits in a {@code long} for up to nine inputs, even when
     * the sum of the inputs wraps several times.
     *
     * @param wrapped the sum of the inputs using ordinary {@code long} arithmetic
     * @param high the sum of {@code x >> 4} for all inputs
     * @param count the number of inputs, from one through nine
     * @return the correctly rounded mean
     */
    static double ofTuple(final long wrapped, final long high, final int count) {
        // Each x is 16 * (x >> 4) + (x & 15). Adding at most nine low parts carries
        // at most eight into the high part. Each wrap changes the difference below by
        // a multiple of 2^60, leaving the true carry in the low four bits.
        final long carry = (wrapped >> 4) - high;
        if ((carry & ~15L) == 0) {
            return of(wrapped, count);
        }

        return ofTupleOverflow(wrapped, high, carry, count);
    }

    private static double ofTupleOverflow(final long wrapped, final long high, final long carry, final int count) {
        // The exact total is outside the long range, so even after scaling by 1/16
        // the mean has magnitude >= 2^63 / (9 * 16) > 2^55. Bit 0 is below the rounding
        // bit. Fold any fractional part into it so the conversion rounds only once.
        // Floor division keeps the fraction nonnegative for negative totals too.
        final long scaled = high + (carry & 15L);
        final long quotient = Math.floorDiv(scaled, count);
        final long significand = (wrapped & 15L) == 0 && scaled % count == 0 ? quotient : quotient | 1L;
        return significand * 16d;
    }

    /**
     * Averages two longs without losing the low bits of either operand before addition.
     * The result rounds once, including when the sum exceeds the signed long range.
     *
     * @param first the first value
     * @param second the second value
     * @return the nearest {@code double} to the exact midpoint, with ties rounded to even
     */
    static double ofPair(final long first, final long second) {
        final long sum = first + second;

        if (((first ^ sum) & (second ^ sum)) >= 0) {
            return sum * 0.5d;
        }

        // Overflow means both operands have the same sign. Restore it as the 65th bit
        // of the sum while halving. At this magnitude (at least 2^62) the low bit is
        // below the rounding bit, so it can also record a discarded half for ties.
        final long floor = (sum >>> 1) | (first & Long.MIN_VALUE);
        return floor | (sum & 1L);
    }
}
