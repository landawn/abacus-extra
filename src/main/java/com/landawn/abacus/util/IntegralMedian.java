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
 * ({@code byte}, {@code char}, {@code short}, {@code int}, and 32-bit {@code float} keys) avoid
 * unnecessary widening to {@code long}. {@link FloatingMedian} reuses both the {@code int} and
 * {@code long} selection networks with order-preserving keys.
 *
 * <p>Each even arity computes the pair minima and maxima in a single pass and reduces them to the
 * two middle candidates without allocating a pair. {@code lower(...)} directly takes the smaller
 * of the two middle candidates, and odd arities take the median of those two candidates and the
 * extra element.</p>
 */
final class IntegralMedian {
    // Pass both middle candidates directly to avoid allocating a pair or boxing the result.
    // Used solely by FloatingMedian so the interface call sites stay monomorphic for CHA.
    @FunctionalInterface
    interface IntMidpoint {
        double of(int first, int second);
    }

    @FunctionalInterface
    interface Midpoint {
        double of(long first, long second);
    }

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
        return ((long) Math.max(lo1, lo2) + Math.min(hi1, hi2)) * 0.5d;
    }

    static double middle(final int _1, final int _2, final int _3, final int _4, final IntMidpoint midpoint) {
        final int lo1 = Math.min(_1, _2);
        final int hi1 = Math.max(_1, _2);
        final int lo2 = Math.min(_3, _4);
        final int hi2 = Math.max(_3, _4);
        return midpoint.of(Math.max(lo1, lo2), Math.min(hi1, hi2));
    }

    static double of(final long _1, final long _2, final long _3, final long _4) {
        final long lo1 = Math.min(_1, _2);
        final long hi1 = Math.max(_1, _2);
        final long lo2 = Math.min(_3, _4);
        final long hi2 = Math.max(_3, _4);
        return IntegralMean.ofPair(Math.max(lo1, lo2), Math.min(hi1, hi2));
    }

    static double middle(final long _1, final long _2, final long _3, final long _4, final Midpoint midpoint) {
        final long lo1 = Math.min(_1, _2);
        final long hi1 = Math.max(_1, _2);
        final long lo2 = Math.min(_3, _4);
        final long hi2 = Math.max(_3, _4);
        return midpoint.of(Math.max(lo1, lo2), Math.min(hi1, hi2));
    }

    // The two middle candidates are {max(lo1, lo2), min(hi1, hi2)}; the lower median is directly their minimum.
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

    // From three pairs discard the smallest minimum and the largest maximum.
    // The larger of the first two minima survives, as does the larger of the
    // remaining minimum and the third. Reverse the comparisons for maxima.
    static double of(final int _1, final int _2, final int _3, final int _4, final int _5, final int _6) {
        final int lo1 = Math.min(_1, _2);
        final int hi1 = Math.max(_1, _2);
        final int lo2 = Math.min(_3, _4);
        final int hi2 = Math.max(_3, _4);
        final int lo3 = Math.min(_5, _6);
        final int hi3 = Math.max(_5, _6);

        return of(Math.max(lo1, lo2), Math.max(Math.min(lo1, lo2), lo3), Math.min(hi1, hi2), Math.min(Math.max(hi1, hi2), hi3));
    }

    static double middle(final int _1, final int _2, final int _3, final int _4, final int _5, final int _6, final IntMidpoint midpoint) {
        final int lo1 = Math.min(_1, _2);
        final int hi1 = Math.max(_1, _2);
        final int lo2 = Math.min(_3, _4);
        final int hi2 = Math.max(_3, _4);
        final int lo3 = Math.min(_5, _6);
        final int hi3 = Math.max(_5, _6);

        return middle(Math.max(lo1, lo2), Math.max(Math.min(lo1, lo2), lo3), Math.min(hi1, hi2), Math.min(Math.max(hi1, hi2), hi3), midpoint);
    }

    static double of(final long _1, final long _2, final long _3, final long _4, final long _5, final long _6) {
        final long lo1 = Math.min(_1, _2);
        final long hi1 = Math.max(_1, _2);
        final long lo2 = Math.min(_3, _4);
        final long hi2 = Math.max(_3, _4);
        final long lo3 = Math.min(_5, _6);
        final long hi3 = Math.max(_5, _6);

        return of(Math.max(lo1, lo2), Math.max(Math.min(lo1, lo2), lo3), Math.min(hi1, hi2), Math.min(Math.max(hi1, hi2), hi3));
    }

    static double middle(final long _1, final long _2, final long _3, final long _4, final long _5, final long _6, final Midpoint midpoint) {
        final long lo1 = Math.min(_1, _2);
        final long hi1 = Math.max(_1, _2);
        final long lo2 = Math.min(_3, _4);
        final long hi2 = Math.max(_3, _4);
        final long lo3 = Math.min(_5, _6);
        final long hi3 = Math.max(_5, _6);

        return middle(Math.max(lo1, lo2), Math.max(Math.min(lo1, lo2), lo3), Math.min(hi1, hi2), Math.min(Math.max(hi1, hi2), hi3), midpoint);
    }

    static int lower(final int _1, final int _2, final int _3, final int _4, final int _5, final int _6) {
        final int lo1 = Math.min(_1, _2);
        final int hi1 = Math.max(_1, _2);
        final int lo2 = Math.min(_3, _4);
        final int hi2 = Math.max(_3, _4);
        final int lo3 = Math.min(_5, _6);
        final int hi3 = Math.max(_5, _6);

        return lower(Math.max(lo1, lo2), Math.max(Math.min(lo1, lo2), lo3), Math.min(hi1, hi2), Math.min(Math.max(hi1, hi2), hi3));
    }

    static long lower(final long _1, final long _2, final long _3, final long _4, final long _5, final long _6) {
        final long lo1 = Math.min(_1, _2);
        final long hi1 = Math.max(_1, _2);
        final long lo2 = Math.min(_3, _4);
        final long hi2 = Math.max(_3, _4);
        final long lo3 = Math.min(_5, _6);
        final long hi3 = Math.max(_5, _6);

        return lower(Math.max(lo1, lo2), Math.max(Math.min(lo1, lo2), lo3), Math.min(hi1, hi2), Math.min(Math.max(hi1, hi2), hi3));
    }

    static int of(final int _1, final int _2, final int _3, final int _4, final int _5, final int _6, final int _7) {
        final int lo1 = Math.min(_1, _2);
        final int hi1 = Math.max(_1, _2);
        final int lo2 = Math.min(_3, _4);
        final int hi2 = Math.max(_3, _4);
        final int lo3 = Math.min(_5, _6);
        final int hi3 = Math.max(_5, _6);

        return of(Math.max(lo1, lo2), Math.max(Math.min(lo1, lo2), lo3), Math.min(hi1, hi2), Math.min(Math.max(hi1, hi2), hi3), _7);
    }

    static long of(final long _1, final long _2, final long _3, final long _4, final long _5, final long _6, final long _7) {
        final long lo1 = Math.min(_1, _2);
        final long hi1 = Math.max(_1, _2);
        final long lo2 = Math.min(_3, _4);
        final long hi2 = Math.max(_3, _4);
        final long lo3 = Math.min(_5, _6);
        final long hi3 = Math.max(_5, _6);

        return of(Math.max(lo1, lo2), Math.max(Math.min(lo1, lo2), lo3), Math.min(hi1, hi2), Math.min(Math.max(hi1, hi2), hi3), _7);
    }

    // From four pairs retain the two largest minima and two smallest maxima.
    // Only the pair with the smallest minimum can contribute values below the
    // second-smallest minimum. Both minima can therefore be placed below the middle.
    // For minima, split into two groups of two. Each group's larger value
    // competes with the other group's smaller value. The two winners are
    // the two largest minima in either order. Reverse the comparisons for maxima.
    static double of(final int _1, final int _2, final int _3, final int _4, final int _5, final int _6, final int _7, final int _8) {
        final int lo1 = Math.min(_1, _2);
        final int hi1 = Math.max(_1, _2);
        final int lo2 = Math.min(_3, _4);
        final int hi2 = Math.max(_3, _4);
        final int lo3 = Math.min(_5, _6);
        final int hi3 = Math.max(_5, _6);
        final int lo4 = Math.min(_7, _8);
        final int hi4 = Math.max(_7, _8);

        final int lowA = Math.max(Math.max(lo1, lo2), Math.min(lo3, lo4));
        final int lowB = Math.max(Math.max(lo3, lo4), Math.min(lo1, lo2));
        final int highA = Math.min(Math.min(hi1, hi2), Math.max(hi3, hi4));
        final int highB = Math.min(Math.min(hi3, hi4), Math.max(hi1, hi2));
        return of(lowA, lowB, highA, highB);
    }

    static double middle(final int _1, final int _2, final int _3, final int _4, final int _5, final int _6, final int _7, final int _8,
            final IntMidpoint midpoint) {
        final int lo1 = Math.min(_1, _2);
        final int hi1 = Math.max(_1, _2);
        final int lo2 = Math.min(_3, _4);
        final int hi2 = Math.max(_3, _4);
        final int lo3 = Math.min(_5, _6);
        final int hi3 = Math.max(_5, _6);
        final int lo4 = Math.min(_7, _8);
        final int hi4 = Math.max(_7, _8);

        final int lowA = Math.max(Math.max(lo1, lo2), Math.min(lo3, lo4));
        final int lowB = Math.max(Math.max(lo3, lo4), Math.min(lo1, lo2));
        final int highA = Math.min(Math.min(hi1, hi2), Math.max(hi3, hi4));
        final int highB = Math.min(Math.min(hi3, hi4), Math.max(hi1, hi2));
        return middle(lowA, lowB, highA, highB, midpoint);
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

        final long lowA = Math.max(Math.max(lo1, lo2), Math.min(lo3, lo4));
        final long lowB = Math.max(Math.max(lo3, lo4), Math.min(lo1, lo2));
        final long highA = Math.min(Math.min(hi1, hi2), Math.max(hi3, hi4));
        final long highB = Math.min(Math.min(hi3, hi4), Math.max(hi1, hi2));
        return of(lowA, lowB, highA, highB);
    }

    static double middle(final long _1, final long _2, final long _3, final long _4, final long _5, final long _6, final long _7, final long _8,
            final Midpoint midpoint) {
        final long lo1 = Math.min(_1, _2);
        final long hi1 = Math.max(_1, _2);
        final long lo2 = Math.min(_3, _4);
        final long hi2 = Math.max(_3, _4);
        final long lo3 = Math.min(_5, _6);
        final long hi3 = Math.max(_5, _6);
        final long lo4 = Math.min(_7, _8);
        final long hi4 = Math.max(_7, _8);

        final long lowA = Math.max(Math.max(lo1, lo2), Math.min(lo3, lo4));
        final long lowB = Math.max(Math.max(lo3, lo4), Math.min(lo1, lo2));
        final long highA = Math.min(Math.min(hi1, hi2), Math.max(hi3, hi4));
        final long highB = Math.min(Math.min(hi3, hi4), Math.max(hi1, hi2));
        return middle(lowA, lowB, highA, highB, midpoint);
    }

    static int lower(final int _1, final int _2, final int _3, final int _4, final int _5, final int _6, final int _7, final int _8) {
        final int lo1 = Math.min(_1, _2);
        final int hi1 = Math.max(_1, _2);
        final int lo2 = Math.min(_3, _4);
        final int hi2 = Math.max(_3, _4);
        final int lo3 = Math.min(_5, _6);
        final int hi3 = Math.max(_5, _6);
        final int lo4 = Math.min(_7, _8);
        final int hi4 = Math.max(_7, _8);

        final int lowA = Math.max(Math.max(lo1, lo2), Math.min(lo3, lo4));
        final int lowB = Math.max(Math.max(lo3, lo4), Math.min(lo1, lo2));
        final int highA = Math.min(Math.min(hi1, hi2), Math.max(hi3, hi4));
        final int highB = Math.min(Math.min(hi3, hi4), Math.max(hi1, hi2));
        return lower(lowA, lowB, highA, highB);
    }

    static long lower(final long _1, final long _2, final long _3, final long _4, final long _5, final long _6, final long _7, final long _8) {
        final long lo1 = Math.min(_1, _2);
        final long hi1 = Math.max(_1, _2);
        final long lo2 = Math.min(_3, _4);
        final long hi2 = Math.max(_3, _4);
        final long lo3 = Math.min(_5, _6);
        final long hi3 = Math.max(_5, _6);
        final long lo4 = Math.min(_7, _8);
        final long hi4 = Math.max(_7, _8);

        final long lowA = Math.max(Math.max(lo1, lo2), Math.min(lo3, lo4));
        final long lowB = Math.max(Math.max(lo3, lo4), Math.min(lo1, lo2));
        final long highA = Math.min(Math.min(hi1, hi2), Math.max(hi3, hi4));
        final long highB = Math.min(Math.min(hi3, hi4), Math.max(hi1, hi2));
        return lower(lowA, lowB, highA, highB);
    }

    static int of(final int _1, final int _2, final int _3, final int _4, final int _5, final int _6, final int _7, final int _8, final int _9) {
        final int lo1 = Math.min(_1, _2);
        final int hi1 = Math.max(_1, _2);
        final int lo2 = Math.min(_3, _4);
        final int hi2 = Math.max(_3, _4);
        final int lo3 = Math.min(_5, _6);
        final int hi3 = Math.max(_5, _6);
        final int lo4 = Math.min(_7, _8);
        final int hi4 = Math.max(_7, _8);

        final int lowA = Math.max(Math.max(lo1, lo2), Math.min(lo3, lo4));
        final int lowB = Math.max(Math.max(lo3, lo4), Math.min(lo1, lo2));
        final int highA = Math.min(Math.min(hi1, hi2), Math.max(hi3, hi4));
        final int highB = Math.min(Math.min(hi3, hi4), Math.max(hi1, hi2));
        return of(lowA, lowB, highA, highB, _9);
    }

    static long of(final long _1, final long _2, final long _3, final long _4, final long _5, final long _6, final long _7, final long _8, final long _9) {
        final long lo1 = Math.min(_1, _2);
        final long hi1 = Math.max(_1, _2);
        final long lo2 = Math.min(_3, _4);
        final long hi2 = Math.max(_3, _4);
        final long lo3 = Math.min(_5, _6);
        final long hi3 = Math.max(_5, _6);
        final long lo4 = Math.min(_7, _8);
        final long hi4 = Math.max(_7, _8);

        final long lowA = Math.max(Math.max(lo1, lo2), Math.min(lo3, lo4));
        final long lowB = Math.max(Math.max(lo3, lo4), Math.min(lo1, lo2));
        final long highA = Math.min(Math.min(hi1, hi2), Math.max(hi3, hi4));
        final long highB = Math.min(Math.min(hi3, hi4), Math.max(hi1, hi2));
        return of(lowA, lowB, highA, highB, _9);
    }
}
