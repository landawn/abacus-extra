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
 * Both {@code int} and {@code long} overloads are provided so narrower primitive tuples
 * ({@code byte}, {@code char}, {@code short}, {@code int}) avoid unnecessary widening to {@code long}.
 * Floating-point tuples use {@link FloatingMedian} for {@code NaN} and signed-zero ordering.
 *
 * <p>Each even arity computes the pair minima and maxima in a single pass and reduces them to the
 * two middle candidates without allocating a pair. Inserting one extra element leaves the median
 * between those two candidates, so odd arities take the median of the two candidates and the extra
 * element.</p>
 */
final class IntegralMedian {
    private IntegralMedian() {
    }

    static int of(final int _1, final int _2, final int _3) {
        return Math.max(Math.min(_1, _2), Math.min(Math.max(_1, _2), _3));
    }

    static long of(final long _1, final long _2, final long _3) {
        return Math.max(Math.min(_1, _2), Math.min(Math.max(_1, _2), _3));
    }

    static double of(final int _1, final int _2, final int _3, final int _4) {
        final int lo1 = Math.min(_1, _2);
        final int hi1 = Math.max(_1, _2);
        final int lo2 = Math.min(_3, _4);
        final int hi2 = Math.max(_3, _4);
        // Both candidates are widened ints, so their sum fits in a long without overflow.
        return ((long) Math.max(lo1, lo2) + Math.min(hi1, hi2)) / 2d;
    }

    static double of(final long _1, final long _2, final long _3, final long _4) {
        final long lo1 = Math.min(_1, _2);
        final long hi1 = Math.max(_1, _2);
        final long lo2 = Math.min(_3, _4);
        final long hi2 = Math.max(_3, _4);
        return IntegralMean.ofPair(Math.max(lo1, lo2), Math.min(hi1, hi2));
    }

    static int lower(final int _1, final int _2, final int _3, final int _4) {
        final int lo1 = Math.min(_1, _2);
        final int hi1 = Math.max(_1, _2);
        final int lo2 = Math.min(_3, _4);
        final int hi2 = Math.max(_3, _4);
        return Math.min(Math.max(lo1, lo2), Math.min(hi1, hi2));
    }

    static long lower(final long _1, final long _2, final long _3, final long _4) {
        final long lo1 = Math.min(_1, _2);
        final long hi1 = Math.max(_1, _2);
        final long lo2 = Math.min(_3, _4);
        final long hi2 = Math.max(_3, _4);
        return Math.min(Math.max(lo1, lo2), Math.min(hi1, hi2));
    }

    static int of(final int _1, final int _2, final int _3, final int _4, final int _5) {
        final int lo1 = Math.min(_1, _2);
        final int hi1 = Math.max(_1, _2);
        final int lo2 = Math.min(_3, _4);
        final int hi2 = Math.max(_3, _4);
        return of(Math.max(lo1, lo2), Math.min(hi1, hi2), _5);
    }

    static long of(final long _1, final long _2, final long _3, final long _4, final long _5) {
        final long lo1 = Math.min(_1, _2);
        final long hi1 = Math.max(_1, _2);
        final long lo2 = Math.min(_3, _4);
        final long hi2 = Math.max(_3, _4);
        return of(Math.max(lo1, lo2), Math.min(hi1, hi2), _5);
    }

    // For 6 elements split into 3 sorted pairs (lo_i <= hi_i), discarding the smallest minimum
    // and largest maximum leaves the 2 largest minima and 2 smallest maxima. Computing all pair
    // splits and the 2-of-3 order statistics in one pass avoids repeating pair min/max work.
    static double of(final int _1, final int _2, final int _3, final int _4, final int _5, final int _6) {
        final int lo1 = Math.min(_1, _2);
        final int hi1 = Math.max(_1, _2);
        final int lo2 = Math.min(_3, _4);
        final int hi2 = Math.max(_3, _4);
        final int lo3 = Math.min(_5, _6);
        final int hi3 = Math.max(_5, _6);

        final int lo12Min = Math.min(lo1, lo2);
        final int lo12Max = Math.max(lo1, lo2);
        final int largestLo = Math.max(lo12Max, lo3);
        final int secondLargestLo = Math.max(lo12Min, Math.min(lo12Max, lo3));

        final int hi12Min = Math.min(hi1, hi2);
        final int hi12Max = Math.max(hi1, hi2);
        final int smallestHi = Math.min(hi12Min, hi3);
        final int secondSmallestHi = Math.min(hi12Max, Math.max(hi12Min, hi3));

        // Both candidates are widened ints, so their sum fits in a long without overflow.
        return ((long) Math.max(secondLargestLo, smallestHi) + Math.min(secondSmallestHi, largestLo)) / 2d;
    }

    static double of(final long _1, final long _2, final long _3, final long _4, final long _5, final long _6) {
        final long lo1 = Math.min(_1, _2);
        final long hi1 = Math.max(_1, _2);
        final long lo2 = Math.min(_3, _4);
        final long hi2 = Math.max(_3, _4);
        final long lo3 = Math.min(_5, _6);
        final long hi3 = Math.max(_5, _6);

        final long lo12Min = Math.min(lo1, lo2);
        final long lo12Max = Math.max(lo1, lo2);
        final long largestLo = Math.max(lo12Max, lo3);
        final long secondLargestLo = Math.max(lo12Min, Math.min(lo12Max, lo3));

        final long hi12Min = Math.min(hi1, hi2);
        final long hi12Max = Math.max(hi1, hi2);
        final long smallestHi = Math.min(hi12Min, hi3);
        final long secondSmallestHi = Math.min(hi12Max, Math.max(hi12Min, hi3));

        return IntegralMean.ofPair(Math.max(secondLargestLo, smallestHi), Math.min(secondSmallestHi, largestLo));
    }

    static int lower(final int _1, final int _2, final int _3, final int _4, final int _5, final int _6) {
        return select6(_1, _2, _3, _4, _5, _6, 0, false);
    }

    static long lower(final long _1, final long _2, final long _3, final long _4, final long _5, final long _6) {
        return select6(_1, _2, _3, _4, _5, _6, 0L, false);
    }

    static int of(final int _1, final int _2, final int _3, final int _4, final int _5, final int _6, final int _7) {
        return select6(_1, _2, _3, _4, _5, _6, _7, true);
    }

    static long of(final long _1, final long _2, final long _3, final long _4, final long _5, final long _6, final long _7) {
        return select6(_1, _2, _3, _4, _5, _6, _7, true);
    }

    private static int select6(final int _1, final int _2, final int _3, final int _4, final int _5, final int _6, final int extra, final boolean withExtra) {
        final int lo1 = Math.min(_1, _2);
        final int hi1 = Math.max(_1, _2);
        final int lo2 = Math.min(_3, _4);
        final int hi2 = Math.max(_3, _4);
        final int lo3 = Math.min(_5, _6);
        final int hi3 = Math.max(_5, _6);

        final int lo12Min = Math.min(lo1, lo2);
        final int lo12Max = Math.max(lo1, lo2);
        final int largestLo = Math.max(lo12Max, lo3);
        final int secondLargestLo = Math.max(lo12Min, Math.min(lo12Max, lo3));

        final int hi12Min = Math.min(hi1, hi2);
        final int hi12Max = Math.max(hi1, hi2);
        final int smallestHi = Math.min(hi12Min, hi3);
        final int secondSmallestHi = Math.min(hi12Max, Math.max(hi12Min, hi3));

        final int first = Math.max(secondLargestLo, smallestHi);
        final int second = Math.min(secondSmallestHi, largestLo);
        return withExtra ? of(first, second, extra) : Math.min(first, second);
    }

    private static long select6(final long _1, final long _2, final long _3, final long _4, final long _5, final long _6, final long extra,
            final boolean withExtra) {
        final long lo1 = Math.min(_1, _2);
        final long hi1 = Math.max(_1, _2);
        final long lo2 = Math.min(_3, _4);
        final long hi2 = Math.max(_3, _4);
        final long lo3 = Math.min(_5, _6);
        final long hi3 = Math.max(_5, _6);

        final long lo12Min = Math.min(lo1, lo2);
        final long lo12Max = Math.max(lo1, lo2);
        final long largestLo = Math.max(lo12Max, lo3);
        final long secondLargestLo = Math.max(lo12Min, Math.min(lo12Max, lo3));

        final long hi12Min = Math.min(hi1, hi2);
        final long hi12Max = Math.max(hi1, hi2);
        final long smallestHi = Math.min(hi12Min, hi3);
        final long secondSmallestHi = Math.min(hi12Max, Math.max(hi12Min, hi3));

        final long first = Math.max(secondLargestLo, smallestHi);
        final long second = Math.min(secondSmallestHi, largestLo);
        return withExtra ? of(first, second, extra) : Math.min(first, second);
    }

    // For 8 elements split into 4 sorted pairs (lo_i <= hi_i), discarding the 2 smallest minima
    // and 2 largest maxima leaves the 2 largest minima and 2 smallest maxima, computed once via
    // a 4-element tournament on lows and highs.
    static double of(final int _1, final int _2, final int _3, final int _4, final int _5, final int _6, final int _7, final int _8) {
        final int lo1 = Math.min(_1, _2);
        final int hi1 = Math.max(_1, _2);
        final int lo2 = Math.min(_3, _4);
        final int hi2 = Math.max(_3, _4);
        final int lo3 = Math.min(_5, _6);
        final int hi3 = Math.max(_5, _6);
        final int lo4 = Math.min(_7, _8);
        final int hi4 = Math.max(_7, _8);

        final int lo12Max = Math.max(lo1, lo2);
        final int lo34Max = Math.max(lo3, lo4);
        final int largestLo = Math.max(lo12Max, lo34Max);
        final int secondLargestLo = Math.max(Math.min(lo12Max, lo34Max), Math.max(Math.min(lo1, lo2), Math.min(lo3, lo4)));

        final int hi12Min = Math.min(hi1, hi2);
        final int hi34Min = Math.min(hi3, hi4);
        final int smallestHi = Math.min(hi12Min, hi34Min);
        final int secondSmallestHi = Math.min(Math.max(hi12Min, hi34Min), Math.min(Math.max(hi1, hi2), Math.max(hi3, hi4)));

        // Both candidates are widened ints, so their sum fits in a long without overflow.
        return ((long) Math.max(secondLargestLo, smallestHi) + Math.min(secondSmallestHi, largestLo)) / 2d;
    }

    static double of(final long _1, final long _2, final long _3, final long _4, final long _5, final long _6, final long _7, final long _8) {
        final long lo1 = Math.min(_1, _2);
        final long hi1 = Math.max(_1, _2);
        final long lo2 = Math.min(_3, _4);
        final long hi2 = Math.max(_3, _4);
        final long lo3 = Math.min(_5, _6);
        final long hi3 = Math.max(_5, _6);
        final long lo4 = Math.min(_7, _8);
        final long hi4 = Math.max(_7, _8);

        final long lo12Max = Math.max(lo1, lo2);
        final long lo34Max = Math.max(lo3, lo4);
        final long largestLo = Math.max(lo12Max, lo34Max);
        final long secondLargestLo = Math.max(Math.min(lo12Max, lo34Max), Math.max(Math.min(lo1, lo2), Math.min(lo3, lo4)));

        final long hi12Min = Math.min(hi1, hi2);
        final long hi34Min = Math.min(hi3, hi4);
        final long smallestHi = Math.min(hi12Min, hi34Min);
        final long secondSmallestHi = Math.min(Math.max(hi12Min, hi34Min), Math.min(Math.max(hi1, hi2), Math.max(hi3, hi4)));

        return IntegralMean.ofPair(Math.max(secondLargestLo, smallestHi), Math.min(secondSmallestHi, largestLo));
    }

    static int lower(final int _1, final int _2, final int _3, final int _4, final int _5, final int _6, final int _7, final int _8) {
        return select8(_1, _2, _3, _4, _5, _6, _7, _8, 0, false);
    }

    static long lower(final long _1, final long _2, final long _3, final long _4, final long _5, final long _6, final long _7, final long _8) {
        return select8(_1, _2, _3, _4, _5, _6, _7, _8, 0L, false);
    }

    static int of(final int _1, final int _2, final int _3, final int _4, final int _5, final int _6, final int _7, final int _8, final int _9) {
        return select8(_1, _2, _3, _4, _5, _6, _7, _8, _9, true);
    }

    static long of(final long _1, final long _2, final long _3, final long _4, final long _5, final long _6, final long _7, final long _8, final long _9) {
        return select8(_1, _2, _3, _4, _5, _6, _7, _8, _9, true);
    }

    private static int select8(final int _1, final int _2, final int _3, final int _4, final int _5, final int _6, final int _7, final int _8, final int extra,
            final boolean withExtra) {
        final int lo1 = Math.min(_1, _2);
        final int hi1 = Math.max(_1, _2);
        final int lo2 = Math.min(_3, _4);
        final int hi2 = Math.max(_3, _4);
        final int lo3 = Math.min(_5, _6);
        final int hi3 = Math.max(_5, _6);
        final int lo4 = Math.min(_7, _8);
        final int hi4 = Math.max(_7, _8);

        final int lo12Max = Math.max(lo1, lo2);
        final int lo34Max = Math.max(lo3, lo4);
        final int largestLo = Math.max(lo12Max, lo34Max);
        final int secondLargestLo = Math.max(Math.min(lo12Max, lo34Max), Math.max(Math.min(lo1, lo2), Math.min(lo3, lo4)));

        final int hi12Min = Math.min(hi1, hi2);
        final int hi34Min = Math.min(hi3, hi4);
        final int smallestHi = Math.min(hi12Min, hi34Min);
        final int secondSmallestHi = Math.min(Math.max(hi12Min, hi34Min), Math.min(Math.max(hi1, hi2), Math.max(hi3, hi4)));

        final int first = Math.max(secondLargestLo, smallestHi);
        final int second = Math.min(secondSmallestHi, largestLo);
        return withExtra ? of(first, second, extra) : Math.min(first, second);
    }

    private static long select8(final long _1, final long _2, final long _3, final long _4, final long _5, final long _6, final long _7, final long _8,
            final long extra, final boolean withExtra) {
        final long lo1 = Math.min(_1, _2);
        final long hi1 = Math.max(_1, _2);
        final long lo2 = Math.min(_3, _4);
        final long hi2 = Math.max(_3, _4);
        final long lo3 = Math.min(_5, _6);
        final long hi3 = Math.max(_5, _6);
        final long lo4 = Math.min(_7, _8);
        final long hi4 = Math.max(_7, _8);

        final long lo12Max = Math.max(lo1, lo2);
        final long lo34Max = Math.max(lo3, lo4);
        final long largestLo = Math.max(lo12Max, lo34Max);
        final long secondLargestLo = Math.max(Math.min(lo12Max, lo34Max), Math.max(Math.min(lo1, lo2), Math.min(lo3, lo4)));

        final long hi12Min = Math.min(hi1, hi2);
        final long hi34Min = Math.min(hi3, hi4);
        final long smallestHi = Math.min(hi12Min, hi34Min);
        final long secondSmallestHi = Math.min(Math.max(hi12Min, hi34Min), Math.min(Math.max(hi1, hi2), Math.max(hi3, hi4)));

        final long first = Math.max(secondLargestLo, smallestHi);
        final long second = Math.min(secondSmallestHi, largestLo);
        return withExtra ? of(first, second, extra) : Math.min(first, second);
    }
}
