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

/**
 * Selects the middle values of fixed-arity integral tuples without sorting a temporary array.
 * Widening to long preserves the order and value of every integral input. Floating-point
 * tuples use a separate comparison strategy for NaN and signed zero.
 *
 * <p>Each even arity selects two middle values in either order. Separate helpers return
 * the two candidates without allocating a pair or narrowing either long. Inserting one
 * extra element leaves the median between those two values, so for odd arities it suffices
 * to take the median of the two candidates and that extra element.</p>
 */
final class IntegralMedian {
    private IntegralMedian() {
    }

    static long of(final long a, final long b, final long c) {
        return Math.max(Math.min(a, b), Math.min(Math.max(a, b), c));
    }

    static double of(final int _1, final int _2, final int _3, final int _4) {
        // Both candidates are widened ints, so their sum fits in a long.
        return (firstMiddle(_1, _2, _3, _4) + secondMiddle(_1, _2, _3, _4)) / 2d;
    }

    static double of(final long _1, final long _2, final long _3, final long _4) {
        return IntegralMean.ofPair(firstMiddle(_1, _2, _3, _4), secondMiddle(_1, _2, _3, _4));
    }

    static long lower(final long _1, final long _2, final long _3, final long _4) {
        return Math.min(firstMiddle(_1, _2, _3, _4), secondMiddle(_1, _2, _3, _4));
    }

    static long of(final long _1, final long _2, final long _3, final long _4, final long _5) {
        return of(firstMiddle(_1, _2, _3, _4), secondMiddle(_1, _2, _3, _4), _5);
    }

    // Drop the smaller minimum and larger maximum of two pairs.
    private static long firstMiddle(final long _1, final long _2, final long _3, final long _4) {
        return Math.max(Math.min(_1, _2), Math.min(_3, _4));
    }

    private static long secondMiddle(final long _1, final long _2, final long _3, final long _4) {
        return Math.min(Math.max(_1, _2), Math.max(_3, _4));
    }

    static double of(final int _1, final int _2, final int _3, final int _4, final int _5, final int _6) {
        // Both candidates are widened ints, so their sum fits in a long.
        return (firstMiddle(_1, _2, _3, _4, _5, _6) + secondMiddle(_1, _2, _3, _4, _5, _6)) / 2d;
    }

    static double of(final long _1, final long _2, final long _3, final long _4, final long _5, final long _6) {
        return IntegralMean.ofPair(firstMiddle(_1, _2, _3, _4, _5, _6), secondMiddle(_1, _2, _3, _4, _5, _6));
    }

    static long lower(final long _1, final long _2, final long _3, final long _4, final long _5, final long _6) {
        return Math.min(firstMiddle(_1, _2, _3, _4, _5, _6), secondMiddle(_1, _2, _3, _4, _5, _6));
    }

    static long of(final long _1, final long _2, final long _3, final long _4, final long _5, final long _6, final long _7) {
        return of(firstMiddle(_1, _2, _3, _4, _5, _6), secondMiddle(_1, _2, _3, _4, _5, _6), _7);
    }

    // Drop the smallest minimum and largest maximum of three pairs. This leaves
    // the two largest minima and two smallest maxima, each forming a sorted pair.
    // As for four inputs, take the larger low and the smaller high of these pairs.
    private static long firstMiddle(final long _1, final long _2, final long _3, final long _4, final long _5, final long _6) {
        final long lo1 = Math.min(_1, _2);
        final long lo2 = Math.min(_3, _4);
        final long lo3 = Math.min(_5, _6);
        final long secondLargestLo = of(lo1, lo2, lo3);
        final long smallestHi = Math.min(Math.min(Math.max(_1, _2), Math.max(_3, _4)), Math.max(_5, _6));

        return Math.max(secondLargestLo, smallestHi);
    }

    private static long secondMiddle(final long _1, final long _2, final long _3, final long _4, final long _5, final long _6) {
        final long hi1 = Math.max(_1, _2);
        final long hi2 = Math.max(_3, _4);
        final long hi3 = Math.max(_5, _6);
        final long secondSmallestHi = of(hi1, hi2, hi3);
        final long largestLo = Math.max(Math.max(Math.min(_1, _2), Math.min(_3, _4)), Math.min(_5, _6));

        return Math.min(secondSmallestHi, largestLo);
    }

    static double of(final int _1, final int _2, final int _3, final int _4, final int _5, final int _6, final int _7, final int _8) {
        // Both candidates are widened ints, so their sum fits in a long.
        return (firstMiddle(_1, _2, _3, _4, _5, _6, _7, _8) + secondMiddle(_1, _2, _3, _4, _5, _6, _7, _8)) / 2d;
    }

    static double of(final long _1, final long _2, final long _3, final long _4, final long _5, final long _6, final long _7, final long _8) {
        return IntegralMean.ofPair(firstMiddle(_1, _2, _3, _4, _5, _6, _7, _8), secondMiddle(_1, _2, _3, _4, _5, _6, _7, _8));
    }

    static long lower(final long _1, final long _2, final long _3, final long _4, final long _5, final long _6, final long _7, final long _8) {
        return Math.min(firstMiddle(_1, _2, _3, _4, _5, _6, _7, _8), secondMiddle(_1, _2, _3, _4, _5, _6, _7, _8));
    }

    static long of(final long _1, final long _2, final long _3, final long _4, final long _5, final long _6, final long _7, final long _8, final long _9) {
        return of(firstMiddle(_1, _2, _3, _4, _5, _6, _7, _8), secondMiddle(_1, _2, _3, _4, _5, _6, _7, _8), _9);
    }

    // The second-smallest pair minimum has at most two elements strictly below it.
    // Discard the two smallest minima and, symmetrically, the two largest maxima.
    // This leaves the same two sorted pairs as in the six-element case.
    private static long firstMiddle(final long _1, final long _2, final long _3, final long _4, final long _5, final long _6, final long _7, final long _8) {
        final long lo1 = Math.min(_1, _2);
        final long lo2 = Math.min(_3, _4);
        final long lo3 = Math.min(_5, _6);
        final long lo4 = Math.min(_7, _8);
        final long first = Math.max(lo1, lo2);
        final long second = Math.max(lo3, lo4);
        final long secondLargestLo = Math.max(Math.min(first, second), Math.max(Math.min(lo1, lo2), Math.min(lo3, lo4)));
        final long smallestHi = Math.min(Math.min(Math.max(_1, _2), Math.max(_3, _4)), Math.min(Math.max(_5, _6), Math.max(_7, _8)));

        return Math.max(secondLargestLo, smallestHi);
    }

    private static long secondMiddle(final long _1, final long _2, final long _3, final long _4, final long _5, final long _6, final long _7, final long _8) {
        final long hi1 = Math.max(_1, _2);
        final long hi2 = Math.max(_3, _4);
        final long hi3 = Math.max(_5, _6);
        final long hi4 = Math.max(_7, _8);
        final long first = Math.min(hi1, hi2);
        final long second = Math.min(hi3, hi4);
        final long secondSmallestHi = Math.min(Math.max(first, second), Math.min(Math.max(hi1, hi2), Math.max(hi3, hi4)));
        final long largestLo = Math.max(Math.max(Math.min(_1, _2), Math.min(_3, _4)), Math.max(Math.min(_5, _6), Math.min(_7, _8)));

        return Math.min(secondSmallestHi, largestLo);
    }
}
