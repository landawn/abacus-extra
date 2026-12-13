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
    private FloatingMedian() {
    }

    static double midpoint(final double first, final double second) {
        final double sum = first + second;

        // Halving first avoids overflow but can lose subnormals. Use it only for an overflowing finite pair.
        return Double.isInfinite(sum) && Double.isFinite(first) && Double.isFinite(second) ? first / 2d + second / 2d : sum / 2d;
    }

    // Even arities use just the two central values. Odd arities insert one more value into the reduced problem.
    private enum Selection {
        MIDPOINT, LOWER, MEDIAN_WITH_EXTRA
    }

    static double of(final double _1, final double _2, final double _3) {
        final double lo;
        final double hi;

        if (Double.compare(_1, _2) <= 0) {
            lo = _1;
            hi = _2;
        } else {
            lo = _2;
            hi = _1;
        }

        return larger(lo, smaller(hi, _3));
    }

    static double of(final double _1, final double _2, final double _3, final double _4) {
        return middle(_1, _2, _3, _4, 0d, Selection.MIDPOINT);
    }

    static double lower(final double _1, final double _2, final double _3, final double _4) {
        return middle(_1, _2, _3, _4, 0d, Selection.LOWER);
    }

    static double of(final double _1, final double _2, final double _3, final double _4, final double _5) {
        return middle(_1, _2, _3, _4, _5, Selection.MEDIAN_WITH_EXTRA);
    }

    private static double middle(double a, double b, double c, double d, final double extra, final Selection selection) {
        // Sort two groups of 2, leaving any extra element aside.
        double t;
        if (Double.compare(a, b) > 0) {
            t = a;
            a = b;
            b = t;
        }
        if (Double.compare(c, d) > 0) {
            t = c;
            c = d;
            d = t;
        }

        return fromSortedPairs(a, b, c, d, extra, selection);
    }

    static double of(final double _1, final double _2, final double _3, final double _4, final double _5, final double _6) {
        return middle(_1, _2, _3, _4, _5, _6, 0d, Selection.MIDPOINT);
    }

    static double lower(final double _1, final double _2, final double _3, final double _4, final double _5, final double _6) {
        return middle(_1, _2, _3, _4, _5, _6, 0d, Selection.LOWER);
    }

    static double of(final double _1, final double _2, final double _3, final double _4, final double _5, final double _6, final double _7) {
        return middle(_1, _2, _3, _4, _5, _6, _7, Selection.MEDIAN_WITH_EXTRA);
    }

    private static double middle(double a, double b, double c, double d, double e, double f, final double extra, final Selection selection) {
        // Sort two groups of 3, leaving any extra element aside.
        double t;
        if (Double.compare(a, b) > 0) {
            t = a;
            a = b;
            b = t;
        }
        if (Double.compare(d, e) > 0) {
            t = d;
            d = e;
            e = t;
        }
        if (Double.compare(b, c) > 0) {
            t = b;
            b = c;
            c = t;
        }
        if (Double.compare(e, f) > 0) {
            t = e;
            e = f;
            f = t;
        }
        if (Double.compare(a, b) > 0) {
            t = a;
            a = b;
            b = t;
        }
        if (Double.compare(d, e) > 0) {
            t = d;
            d = e;
            e = t;
        }

        // If b <= e, four other values are >= a (b, c, e, f) and four are <= f (a, b, d, e).
        // Dropping a and f preserves the center, even with an extra element. Otherwise drop d and c.
        return Double.compare(b, e) <= 0 ? fromSortedPairs(b, c, d, e, extra, selection) : fromSortedPairs(a, b, e, f, extra, selection);
    }

    static double of(final double _1, final double _2, final double _3, final double _4, final double _5, final double _6, final double _7, final double _8) {
        return middle(_1, _2, _3, _4, _5, _6, _7, _8, 0d, Selection.MIDPOINT);
    }

    static double lower(final double _1, final double _2, final double _3, final double _4, final double _5, final double _6, final double _7,
            final double _8) {
        return middle(_1, _2, _3, _4, _5, _6, _7, _8, 0d, Selection.LOWER);
    }

    static double of(final double _1, final double _2, final double _3, final double _4, final double _5, final double _6, final double _7, final double _8,
            final double _9) {
        return middle(_1, _2, _3, _4, _5, _6, _7, _8, _9, Selection.MEDIAN_WITH_EXTRA);
    }

    private static double middle(double a, double b, double c, double d, double e, double f, double g, double h, final double extra,
            final Selection selection) {
        // Sort two groups of 4, leaving any extra element aside.
        double t;
        if (Double.compare(a, b) > 0) {
            t = a;
            a = b;
            b = t;
        }
        if (Double.compare(c, d) > 0) {
            t = c;
            c = d;
            d = t;
        }
        if (Double.compare(e, f) > 0) {
            t = e;
            e = f;
            f = t;
        }
        if (Double.compare(g, h) > 0) {
            t = g;
            g = h;
            h = t;
        }
        if (Double.compare(a, c) > 0) {
            t = a;
            a = c;
            c = t;
        }
        if (Double.compare(b, d) > 0) {
            t = b;
            b = d;
            d = t;
        }
        if (Double.compare(e, g) > 0) {
            t = e;
            e = g;
            g = t;
        }
        if (Double.compare(f, h) > 0) {
            t = f;
            f = h;
            h = t;
        }
        if (Double.compare(b, c) > 0) {
            t = b;
            b = c;
            c = t;
        }
        if (Double.compare(f, g) > 0) {
            t = f;
            f = g;
            g = t;
        }

        // The smaller of b and f has at most two strictly smaller values among the eight.
        // Discard its pair and, symmetrically, the pair with the larger of c and g.
        // Even with a ninth element, each discarded low can be placed below the median and each discarded high above it.
        // When both discarded pairs come from the same half, the surviving 4 values are already totally ordered
        // (e <= f <= g <= h or a <= b <= c <= d), so their two central elements are known without further pair comparisons.
        if (Double.compare(b, f) <= 0) {
            return Double.compare(c, g) >= 0 ? fromOrderedMiddle(f, g, extra, selection) : fromSortedPairs(e, f, c, d, extra, selection);
        }

        return Double.compare(c, g) >= 0 ? fromSortedPairs(a, b, g, h, extra, selection) : fromOrderedMiddle(b, c, extra, selection);
    }

    private static double fromOrderedMiddle(final double mid1, final double mid2, final double extra, final Selection selection) {
        return switch (selection) {
            case LOWER -> mid1;
            case MIDPOINT -> midpoint(mid1, mid2);
            case MEDIAN_WITH_EXTRA -> larger(mid1, smaller(mid2, extra));
        };
    }

    private static double fromSortedPairs(final double lo1, final double hi1, final double lo2, final double hi2, final double extra,
            final Selection selection) {
        if (selection == Selection.MEDIAN_WITH_EXTRA) {
            // Discard the smaller minimum, then select the second-smallest remaining value.
            return Double.compare(lo1, lo2) < 0 ? lowerFromSortedPair(lo2, hi2, hi1, extra) : lowerFromSortedPair(lo1, hi1, hi2, extra);
        }

        if (selection == Selection.LOWER) {
            return lowerOfSortedPairs(lo1, hi1, lo2, hi2);
        }

        // Removing the smaller low and the larger high leaves the two central values in either order.
        return midpoint(larger(lo1, lo2), smaller(hi1, hi2));
    }

    private static double lowerFromSortedPair(final double lo, final double hi, final double x, final double y) {
        return Double.compare(x, y) <= 0 ? lowerOfSortedPairs(lo, hi, x, y) : lowerOfSortedPairs(lo, hi, y, x);
    }

    private static double lowerOfSortedPairs(final double lo1, final double hi1, final double lo2, final double hi2) {
        // The smaller minimum ranks first. Its partner and the other minimum compete for second.
        return Double.compare(lo2, lo1) < 0 ? smaller(lo1, hi2) : smaller(lo2, hi1);
    }

    // Math.min and Math.max propagate NaN, but here all NaNs sort after positive infinity.
    private static double smaller(final double a, final double b) {
        return Double.compare(a, b) <= 0 ? a : b;
    }

    private static double larger(final double a, final double b) {
        return Double.compare(a, b) >= 0 ? a : b;
    }
}
