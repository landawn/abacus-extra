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

import java.util.NoSuchElementException;

import com.landawn.abacus.annotation.MayReturnNull;
import com.landawn.abacus.util.LongTuple.LongTuple0;
import com.landawn.abacus.util.LongTuple.LongTuple1;
import com.landawn.abacus.util.LongTuple.LongTuple2;
import com.landawn.abacus.util.LongTuple.LongTuple3;
import com.landawn.abacus.util.LongTuple.LongTuple4;
import com.landawn.abacus.util.LongTuple.LongTuple5;
import com.landawn.abacus.util.LongTuple.LongTuple6;
import com.landawn.abacus.util.LongTuple.LongTuple7;
import com.landawn.abacus.util.LongTuple.LongTuple8;
import com.landawn.abacus.util.LongTuple.LongTuple9;
import com.landawn.abacus.util.u.Optional;
import com.landawn.abacus.util.u.OptionalDouble;
import com.landawn.abacus.util.stream.LongStream;

/**
 * Base class for immutable tuples of primitive {@code long} values.
 *
 * <p>The nested tuple types model fixed arities from 0 through 9. Prefer the {@code of(...)} factory
 * overloads to create a specific arity; {@link #from(long[])} is deprecated and retained only for
 * compatibility. The base class supplies aggregate, reversal, containment, conversion, streaming, and
 * {@link #forEach(Throwables.LongConsumer) forEach} iteration helpers (with element-unpacking
 * {@code accept}/{@code map}/{@code filter} overloads on {@link LongTuple2} and {@link LongTuple3}),
 * along with inherited whole-tuple helpers
 * {@link #accept(Throwables.Consumer) accept},
 * {@link #map(Throwables.Function) map},
 * {@link #filter(Throwables.Predicate) filter}, and
 * {@link #toOptional() toOptional}.</p>
 *
 * <p>Arity-specific nested types ({@code LongTuple1} through {@code LongTuple9}) expose their components as
 * public final fields {@code _1}, {@code _2}, and so on matching that arity. This sealed hierarchy permits only
 * the built-in nested types; all instances are immutable.</p>
 *
 * <p><b>Numeric semantics:</b> Values are signed {@code long}s (range {@code -9223372036854775808} to
 * {@code 9223372036854775807}). {@link #min()}, {@link #max()}, and {@link #lowerMedian()} return {@code long};
 * {@link #sum()} returns a {@code long} and wraps silently on overflow (two's-complement);
 * {@link #average()} and {@link #median()} use {@code double} precision ({@code average} via {@link OptionalDouble},
 * without intermediate {@code long} overflow). Empty-tuple contracts: {@code sum()} is {@code 0},
 * {@code average()} is empty, and {@code min}/{@code max}/{@code lowerMedian}/{@code median} throw
 * {@link NoSuchElementException}.</p>
 *
 * @param <TP> the concrete {@code LongTuple} subtype that fluent operations such as {@link #reversed()} return
 * @see BooleanTuple
 * @see ByteTuple
 * @see CharTuple
 * @see ShortTuple
 * @see IntTuple
 * @see FloatTuple
 * @see DoubleTuple
 */
@SuppressWarnings({ "java:S116", "java:S2160", "java:S1845" })
@com.landawn.abacus.annotation.Immutable
public abstract sealed class LongTuple<TP extends LongTuple<TP>> extends PrimitiveTuple<TP>
        permits LongTuple0, LongTuple1, LongTuple2, LongTuple3, LongTuple4, LongTuple5, LongTuple6, LongTuple7, LongTuple8, LongTuple9 {

    /** Internal element storage for non-empty tuples; lazily initialized when {@link #elements()} is first called. */
    volatile long[] elements;

    /**
     * Package-private constructor for the nested arity-specific subclasses permitted by this sealed hierarchy.
     * This constructor is not intended for direct use. Use the static factory methods
     * such as {@link #of(long)}, {@link #of(long, long)}, etc., to create tuple instances.
     */
    LongTuple() {
    }

    /**
     * Creates a LongTuple.LongTuple1 containing a single long value.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.LongTuple1 single = LongTuple.of(42L);
     * long value = single._1;            // returns 42
     *
     * LongTuple.LongTuple1 neg = LongTuple.of(-1L);
     * long negValue = neg._1;            // returns -1
     *
     * LongTuple.LongTuple1 max = LongTuple.of(Long.MAX_VALUE);
     * long maxValue = max._1;            // returns 9223372036854775807
     *
     * LongTuple.LongTuple1 zero = LongTuple.of(0L);
     * zero.arity();                      // returns 1
     * }</pre>
     *
     * @param _1 the long value to store in the tuple
     * @return a new LongTuple.LongTuple1 containing the specified value
     */
    public static LongTuple1 of(final long _1) {
        return new LongTuple1(_1);
    }

    /**
     * Creates a LongTuple.LongTuple2 containing two long values.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.LongTuple2 pair = LongTuple.of(1L, 2L);
     * long sum = pair._1 + pair._2;  // returns 3
     *
     * LongTuple.LongTuple2 negPair = LongTuple.of(-5L, 5L);
     * negPair.sum();                 // returns 0
     *
     * LongTuple.LongTuple2 same = LongTuple.of(7L, 7L);
     * same.min();                    // returns 7
     *
     * LongTuple.LongTuple2 bounds = LongTuple.of(Long.MIN_VALUE, Long.MAX_VALUE);
     * bounds.arity();                // returns 2
     * }</pre>
     *
     * @param _1 the first long value
     * @param _2 the second long value
     * @return a new LongTuple.LongTuple2 containing the specified values
     */
    public static LongTuple2 of(final long _1, final long _2) {
        return new LongTuple2(_1, _2);
    }

    /**
     * Creates a LongTuple.LongTuple3 containing three long values.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.LongTuple3 triple = LongTuple.of(1L, 2L, 3L);
     * triple.average();                    // returns OptionalDouble.of(2.0)
     *
     * LongTuple.LongTuple3 desc = LongTuple.of(5L, 3L, 1L);
     * desc.min();                          // returns 1
     * desc.max();                          // returns 5
     *
     * LongTuple.LongTuple3 neg = LongTuple.of(-3L, 0L, 3L);
     * neg.sum();                           // returns 0
     *
     * LongTuple.LongTuple3 allNeg = LongTuple.of(-3L, -2L, -1L);
     * allNeg.lowerMedian();                     // returns -2
     * }</pre>
     *
     * @param _1 the first long value
     * @param _2 the second long value
     * @param _3 the third long value
     * @return a new LongTuple.LongTuple3 containing the specified values
     */
    public static LongTuple3 of(final long _1, final long _2, final long _3) {
        return new LongTuple3(_1, _2, _3);
    }

    /**
     * Creates a LongTuple.LongTuple4 containing four long values.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.LongTuple4 quad = LongTuple.of(1L, 2L, 3L, 4L);
     * assert quad._1 == 1;
     * assert quad._4 == 4;
     *
     * LongTuple.LongTuple4 even = LongTuple.of(1L, 2L, 3L, 4L);
     * even.lowerMedian();                  // returns 2 (lower of the two middle values when sorted)
     *
     * LongTuple.LongTuple4 neg = LongTuple.of(-4L, -3L, -2L, -1L);
     * neg.sum();                      // returns -10
     *
     * LongTuple.LongTuple4 mixed = LongTuple.of(0L, 0L, 0L, 0L);
     * mixed.min();                    // returns 0
     * }</pre>
     *
     * @param _1 the first long value
     * @param _2 the second long value
     * @param _3 the third long value
     * @param _4 the fourth long value
     * @return a new LongTuple.LongTuple4 containing the specified values
     */
    public static LongTuple4 of(final long _1, final long _2, final long _3, final long _4) {
        return new LongTuple4(_1, _2, _3, _4);
    }

    /**
     * Creates a LongTuple.LongTuple5 containing five long values.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.LongTuple5 quint = LongTuple.of(1L, 2L, 3L, 4L, 5L);
     * assert quint._5 == 5;
     * quint.sum();                    // returns 15
     *
     * LongTuple.LongTuple5 asc = LongTuple.of(10L, 20L, 30L, 40L, 50L);
     * asc.lowerMedian();                   // returns 30 (middle value when sorted)
     *
     * LongTuple.LongTuple5 neg = LongTuple.of(-5L, -4L, -3L, -2L, -1L);
     * neg.max();                      // returns -1
     *
     * LongTuple.LongTuple5 mixed = LongTuple.of(-2L, -1L, 0L, 1L, 2L);
     * mixed.average();                // returns OptionalDouble.of(0.0)
     * }</pre>
     *
     * @param _1 the first long value
     * @param _2 the second long value
     * @param _3 the third long value
     * @param _4 the fourth long value
     * @param _5 the fifth long value
     * @return a new LongTuple.LongTuple5 containing the specified values
     */
    public static LongTuple5 of(final long _1, final long _2, final long _3, final long _4, final long _5) {
        return new LongTuple5(_1, _2, _3, _4, _5);
    }

    /**
     * Creates a LongTuple.LongTuple6 containing six long values.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.LongTuple6 sext = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L);
     * assert sext._6 == 6;
     * sext.sum();                     // returns 21
     *
     * LongTuple.LongTuple6 even = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L);
     * even.lowerMedian();                  // returns 3 (lower of the two middle values when sorted)
     *
     * LongTuple.LongTuple6 neg = LongTuple.of(-6L, -5L, -4L, -3L, -2L, -1L);
     * neg.min();                      // returns -6
     *
     * LongTuple.LongTuple6 zeros = LongTuple.of(0L, 0L, 0L, 0L, 0L, 0L);
     * zeros.average();                // returns OptionalDouble.of(0.0)
     * }</pre>
     *
     * @param _1 the first long value
     * @param _2 the second long value
     * @param _3 the third long value
     * @param _4 the fourth long value
     * @param _5 the fifth long value
     * @param _6 the sixth long value
     * @return a new LongTuple.LongTuple6 containing the specified values
     */
    public static LongTuple6 of(final long _1, final long _2, final long _3, final long _4, final long _5, final long _6) {
        return new LongTuple6(_1, _2, _3, _4, _5, _6);
    }

    /**
     * Creates a LongTuple.LongTuple7 containing seven long values.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.LongTuple7 sept = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L);
     * assert sept._7 == 7;
     * sept.sum();                     // returns 28
     *
     * LongTuple.LongTuple7 asc = LongTuple.of(10L, 20L, 30L, 40L, 50L, 60L, 70L);
     * asc.lowerMedian();                   // returns 40 (middle value when sorted)
     *
     * LongTuple.LongTuple7 allSame = LongTuple.of(5L, 5L, 5L, 5L, 5L, 5L, 5L);
     * allSame.min();                  // returns 5
     * allSame.max();                  // returns 5
     *
     * LongTuple.LongTuple7 neg = LongTuple.of(-7L, -6L, -5L, -4L, -3L, -2L, -1L);
     * neg.average();                  // returns OptionalDouble.of(-4.0)
     * }</pre>
     *
     * @param _1 the first long value
     * @param _2 the second long value
     * @param _3 the third long value
     * @param _4 the fourth long value
     * @param _5 the fifth long value
     * @param _6 the sixth long value
     * @param _7 the seventh long value
     * @return a new LongTuple.LongTuple7 containing the specified values
     */
    public static LongTuple7 of(final long _1, final long _2, final long _3, final long _4, final long _5, final long _6, final long _7) {
        return new LongTuple7(_1, _2, _3, _4, _5, _6, _7);
    }

    /**
     * Creates a LongTuple.LongTuple8 containing eight long values.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.LongTuple8 oct = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L);
     * assert oct._8 == 8;
     * oct.arity();                    // returns 8
     *
     * LongTuple.LongTuple8 asc = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L);
     * asc.sum();                      // returns 36
     *
     * LongTuple.LongTuple8 neg = LongTuple.of(-8L, -7L, -6L, -5L, -4L, -3L, -2L, -1L);
     * neg.min();                      // returns -8
     * neg.max();                      // returns -1
     *
     * LongTuple.LongTuple8 zeros = LongTuple.of(0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L);
     * zeros.sum();                    // returns 0
     * }</pre>
     *
     * @param _1 the first long value
     * @param _2 the second long value
     * @param _3 the third long value
     * @param _4 the fourth long value
     * @param _5 the fifth long value
     * @param _6 the sixth long value
     * @param _7 the seventh long value
     * @param _8 the eighth long value
     * @return a new LongTuple.LongTuple8 containing the specified values
     * @deprecated Consider using a custom class with meaningful property names for better code clarity when dealing with 8 or more long values
     */
    @Deprecated
    public static LongTuple8 of(final long _1, final long _2, final long _3, final long _4, final long _5, final long _6, final long _7, final long _8) {
        return new LongTuple8(_1, _2, _3, _4, _5, _6, _7, _8);
    }

    /**
     * Creates a LongTuple.LongTuple9 containing nine long values.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.LongTuple9 non = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L);
     * assert non._9 == 9;
     * non.arity();                    // returns 9
     *
     * LongTuple.LongTuple9 asc = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L);
     * asc.sum();                      // returns 45
     * asc.lowerMedian();                   // returns 5 (middle element when sorted)
     *
     * LongTuple.LongTuple9 neg = LongTuple.of(-9L, -8L, -7L, -6L, -5L, -4L, -3L, -2L, -1L);
     * neg.min();                      // returns -9
     *
     * LongTuple.LongTuple9 mixed = LongTuple.of(-4L, -3L, -2L, -1L, 0L, 1L, 2L, 3L, 4L);
     * mixed.sum();                    // returns 0
     * }</pre>
     *
     * @param _1 the first long value
     * @param _2 the second long value
     * @param _3 the third long value
     * @param _4 the fourth long value
     * @param _5 the fifth long value
     * @param _6 the sixth long value
     * @param _7 the seventh long value
     * @param _8 the eighth long value
     * @param _9 the ninth long value
     * @return a new LongTuple.LongTuple9 containing the specified values
     * @deprecated Consider using a custom class with meaningful property names for better code clarity when dealing with 9 or more long values
     */
    @Deprecated
    public static LongTuple9 of(final long _1, final long _2, final long _3, final long _4, final long _5, final long _6, final long _7, final long _8,
            final long _9) {
        return new LongTuple9(_1, _2, _3, _4, _5, _6, _7, _8, _9);
    }

    /**
     * Creates a {@code LongTuple} from an array of long values.
     * <p>
     * The size of the returned tuple depends on the length of the input array.
     * This factory method supports arrays with 0 to 9 elements. For {@code null} or empty
     * arrays, returns the shared empty tuple. For arrays with 1-9 elements, returns the
     * corresponding {@code LongTuple1}..{@code LongTuple9} instance. The values are copied
     * into the new tuple; subsequent modifications to the input array do not affect it.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * // Create a 3-element tuple from an array
     * long[] values = {1L, 2L, 3L};
     * LongTuple.LongTuple3 tuple = LongTuple.from(values);
     * tuple.sum();                                           // returns 6
     *
     * // Single element
     * LongTuple.LongTuple1 single = LongTuple.from(new long[]{42L});
     * assert single._1 == 42;
     *
     * // null or empty array returns the shared empty tuple (arity == 0)
     * LongTuple<?> empty = LongTuple.from(new long[0]);
     * empty.arity();                                        // returns 0
     * LongTuple<?> fromNull = LongTuple.from(null);
     * fromNull.arity();                                     // returns 0
     *
     * // Arrays longer than 9 elements throw
     * LongTuple.from(new long[10]);                       // throws IllegalArgumentException
     * }</pre>
     *
     * <p><b>&#9888;&#65039; Warning:</b> The runtime tuple implementation is chosen solely by {@code values} being {@code null} or by {@code values.length}.
     * The generic return type is only type-safe when assigned to the matching arity-specific subtype,
     * or to the base tuple type. Assigning to the wrong arity-specific subtype will result in a
     * {@link ClassCastException} at the assignment site.</p>
     *
     * @param <TP> the base tuple type or matching arity-specific subtype expected by the caller
     * @param values the array of long values; may be {@code null} or empty, in which case the shared empty tuple is returned
     * @return a {@code LongTuple} of the appropriate arity containing the array values, or the shared empty tuple if the array is {@code null} or empty
     * @throws IllegalArgumentException if {@code values} has more than 9 elements
     * @deprecated Use the {@code of(...)} factory methods instead; this method may be removed in a future release.
     * @see #of(long)
     */
    @Deprecated
    @SuppressWarnings({ "unchecked" })
    public static <TP extends LongTuple<TP>> TP from(final long[] values) throws IllegalArgumentException {
        if (values == null || values.length == 0) {
            return (TP) LongTuple0.EMPTY;
        }

        switch (values.length) {
            case 1:
                return (TP) LongTuple.of(values[0]);

            case 2:
                return (TP) LongTuple.of(values[0], values[1]);

            case 3:
                return (TP) LongTuple.of(values[0], values[1], values[2]);

            case 4:
                return (TP) LongTuple.of(values[0], values[1], values[2], values[3]);

            case 5:
                return (TP) LongTuple.of(values[0], values[1], values[2], values[3], values[4]);

            case 6:
                return (TP) LongTuple.of(values[0], values[1], values[2], values[3], values[4], values[5]);

            case 7:
                return (TP) LongTuple.of(values[0], values[1], values[2], values[3], values[4], values[5], values[6]);

            case 8:
                return (TP) LongTuple.of(values[0], values[1], values[2], values[3], values[4], values[5], values[6], values[7]);

            case 9:
                return (TP) LongTuple.of(values[0], values[1], values[2], values[3], values[4], values[5], values[6], values[7], values[8]);

            default:
                throw new IllegalArgumentException("Too many elements (" + values.length + "). Maximum: 9");
        }
    }

    /**
     * Returns the minimum long value in this tuple.
     * <p>
     * For single-element tuples, the element itself is returned.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.LongTuple3 tuple = LongTuple.of(3L, 1L, 2L);
     * long min = tuple.min();                          // returns 1
     *
     * LongTuple.LongTuple1 single = LongTuple.of(42L);
     * long singleMin = single.min();                   // returns 42
     *
     * LongTuple.LongTuple2 negPair = LongTuple.of(-10L, -5L);
     * negPair.min();                                   // returns -10
     *
     * LongTuple.LongTuple2 bounds = LongTuple.of(Long.MIN_VALUE, Long.MAX_VALUE);
     * bounds.min();                                    // returns Long.MIN_VALUE
     *
     * LongTuple<?> empty = LongTuple.from(new long[0]);
     * empty.min();                                     // throws NoSuchElementException
     * }</pre>
     *
     * @return the minimum long value in this tuple
     * @throws NoSuchElementException if the tuple is empty
     * @see #max()
     * @see #lowerMedian()
     */
    public long min() throws NoSuchElementException {
        final long[] a = elements();

        if (a.length == 0) {
            throw new NoSuchElementException("Cannot compute min() for an empty tuple");
        }

        return N.min(a);
    }

    /**
     * Returns the maximum long value in this tuple.
     * <p>
     * For single-element tuples, the element itself is returned.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.LongTuple3 tuple = LongTuple.of(3L, 1L, 2L);
     * long max = tuple.max();                          // returns 3
     *
     * LongTuple.LongTuple1 single = LongTuple.of(42L);
     * long singleMax = single.max();                   // returns 42
     *
     * LongTuple.LongTuple2 negPair = LongTuple.of(-10L, -5L);
     * negPair.max();                                   // returns -5
     *
     * LongTuple.LongTuple2 bounds = LongTuple.of(Long.MIN_VALUE, Long.MAX_VALUE);
     * bounds.max();                                    // returns Long.MAX_VALUE
     *
     * LongTuple<?> empty = LongTuple.from(new long[0]);
     * empty.max();                                     // throws NoSuchElementException
     * }</pre>
     *
     * @return the maximum long value in this tuple
     * @throws NoSuchElementException if the tuple is empty
     * @see #min()
     * @see #lowerMedian()
     */
    public long max() throws NoSuchElementException {
        final long[] a = elements();

        if (a.length == 0) {
            throw new NoSuchElementException("Cannot compute max() for an empty tuple");
        }

        return N.max(a);
    }

    /**
     * Returns the sum of all long values in this tuple as a {@code long}.
     * <p><b>&#9888;&#65039; Warning:</b> This method does not check for overflow. If the true total exceeds the range of
     * {@code long}, the result wraps around according to standard two's-complement long arithmetic
     * rather than throwing an exception. For an empty tuple this method returns {@code 0L}.
     * Contrast with {@link IntTuple#sum()}, which sums in {@code long} precision and throws
     * {@link ArithmeticException} if the total does not fit in an {@code int}.</p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.LongTuple3 tuple = LongTuple.of(1L, 2L, 3L);
     * long sum = tuple.sum();                          // returns 6
     *
     * LongTuple.LongTuple2 pair = LongTuple.of(100L, 200L);
     * long total = pair.sum();                         // returns 300
     *
     * // Empty tuple returns 0
     * LongTuple<?> empty = LongTuple.from(new long[0]);
     * empty.sum();                                     // returns 0
     *
     * // Overflow wraps silently (two's-complement)
     * LongTuple.LongTuple2 overflow = LongTuple.of(Long.MAX_VALUE, 1L);
     * overflow.sum();                                  // returns Long.MIN_VALUE
     *
     * // Negative values
     * LongTuple.LongTuple2 neg = LongTuple.of(-3L, -7L);
     * neg.sum();                                       // returns -10
     * }</pre>
     *
     * @return the sum of all long values in this tuple as a {@code long}, or {@code 0L} if empty
     * @see #average()
     * @see IntTuple#sum()
     */
    public long sum() {
        return N.sum(elements());
    }

    /**
     * Returns the arithmetic mean of all long values in this tuple as an {@code OptionalDouble}.
     * <p>
     * The computation avoids {@code long} overflow. How close the result is to the true mean depends on
     * which of two internal paths is taken, selected by whether any running <i>left-to-right prefix</i>
     * sum overflows {@code long} — not by whether the total does (so permuting or reversing elements that
     * cross the {@code long} overflow boundary in one order but not another can change the rounded result).
     * </p>
     * <p>
     * When no prefix overflows, the exact total is narrowed to {@code double} and then divided. That is
     * the nearest {@code double} to the true mean whenever the total is within 2<sup>53</sup> or the
     * arity is a power of two; otherwise it is that nearest {@code double} or one of its two neighbours, so
     * its distance from the true mean can slightly exceed one ulp. For example
     * {@code LongTuple.of(9007199254740991L, 1L, 1L).average().getAsDouble()} returns {@code 3.0023997515803305E15},
     * one ulp below the true mean {@code 3002399751580331.0}, which is itself exactly representable.
     * </p>
     * <p>
     * When a prefix does overflow, the exact total is divided without being rounded first, so the mean is
     * rounded only once and is the nearest {@code double} to the true mean:
     * {@code LongTuple.of(Long.MAX_VALUE, 1026L).average().getAsDouble()} returns {@code 4.611686018427389E18},
     * and a nine-element tuple built from
     * {@code 6748534329674943672L, 7183318492732822330L, -6748534329674943653L, -7183318492732822325L,
     * -17L, 18L, -5L, -6L, -15L} (exact total {@code -1}) returns {@code -0.1111111111111111}.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.LongTuple3 tuple = LongTuple.of(1L, 2L, 3L);
     * tuple.average();                                 // returns OptionalDouble.of(2.0)
     *
     * // Fractional result
     * LongTuple.LongTuple2 pair = LongTuple.of(1L, 2L);
     * pair.average();                                  // returns OptionalDouble.of(1.5)
     *
     * // Single-element tuple
     * LongTuple.LongTuple1 single = LongTuple.of(7L);
     * single.average();                                // returns OptionalDouble.of(7.0)
     *
     * // All-negative tuple
     * LongTuple.LongTuple2 neg = LongTuple.of(-3L, -1L);
     * neg.average();                                   // returns OptionalDouble.of(-2.0)
     *
     * // Empty tuple returns an empty OptionalDouble
     * LongTuple<?> empty = LongTuple.from(new long[0]);
     * empty.average();                                 // returns OptionalDouble.empty()
     * }</pre>
     *
     * @return the arithmetic mean of all long values in this tuple as an {@code OptionalDouble}, or an empty {@code OptionalDouble} if this tuple is empty
     * @see #sum()
     */
    public OptionalDouble average() {
        final long[] a = elements();

        return a.length == 0 ? OptionalDouble.empty() : OptionalDouble.of(N.average(a));
    }

    /**
     * Returns the conventional statistical median of this tuple as a {@code double}.
     * <p>
     * Elements are ordered by signed numeric value. For an odd arity, this is the middle value when
     * sorted. For an even arity, this is the arithmetic mean of the two middle values. That differs
     * from {@link #lowerMedian()}, which returns a {@code long} and, for even arities, the lower
     * middle element only. The two middle values are summed exactly before the single rounding to
     * {@code double}, so the even-arity mean neither overflows nor rounds twice. Note that half-integer
     * ({@code .5}) midpoints above {@code 2^52} in magnitude cannot be represented exactly in {@code double},
     * and integer values above {@code 2^53} in magnitude may not be; use {@link #lowerMedian()} when exact
     * {@code long} precision is required.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.LongTuple3 t3 = LongTuple.of(30L, 10L, 20L);
     * double median = t3.median();   // 20.0 (middle of sorted: 10, 20, 30)
     *
     * // even arity: mean of the two middle values
     * LongTuple.LongTuple4 t4 = LongTuple.of(10L, 20L, 30L, 40L);
     * double evenMedian = t4.median();   // 25.0 (mean of 20 and 30)
     *
     * // pair
     * LongTuple.LongTuple2 pair = LongTuple.of(10L, 30L);
     * double pairMedian = pair.median();   // 20.0
     *
     * // single element
     * LongTuple.LongTuple1 single = LongTuple.of(7L);
     * double singleMedian = single.median();   // 7.0
     *
     * // empty tuple -> throws NoSuchElementException
     * LongTuple<?> empty = LongTuple.from(new long[0]);
     * empty.median();   // throws NoSuchElementException
     * }</pre>
     *
     * @return the statistical median as a {@code double}
     * @throws NoSuchElementException if the tuple is empty
     * @see #lowerMedian()
     */
    public double median() throws NoSuchElementException {
        final long[] a = toArray();

        if (a.length == 0) {
            throw new NoSuchElementException("Cannot compute median() for an empty tuple");
        }

        // Sort the detached copy directly instead of retaining a cache and copying it again for selection.
        java.util.Arrays.sort(a);
        final int middle = a.length / 2;

        return a.length % 2 == 0 ? medianOf(a[middle - 1], a[middle]) : a[middle];
    }

    private static double medianOf(final long first, final long second) {
        final long sum = first + second;

        if (((first ^ sum) & (second ^ sum)) >= 0) {
            return sum / 2d;
        }

        // Signed long addition overflowed, so both operands have the same sign. Fold the low bit into bit 0
        // (round-to-odd) on the exact 64-bit unsigned magnitude of |first + second| before a single IEEE-754
        // round-to-nearest-even conversion to double, avoiding BigInteger allocation while remaining bit-exact.
        if (first >= 0) {
            return (sum >>> 1) | (sum & 1L);
        }

        final long mag = -sum;
        return mag == 0L ? (double) Long.MIN_VALUE : -((double) ((mag >>> 1) | (mag & 1L)));
    }

    /**
     * Returns the lower median of this tuple as a signed {@code long}.
     * <p>
     * Elements are ordered by signed numeric value. For an odd arity, this is the middle value when
     * sorted. For an even arity, this is the lower of the two middle values when sorted
     * (not their average). Prefer {@link #median()} when you need the conventional statistical
     * median as a {@code double}.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * // odd number of elements: exact middle of sorted sequence
     * LongTuple.LongTuple3 t3 = LongTuple.of(30L, 10L, 20L);
     * long median = t3.lowerMedian();   // 20 (sorted: 10, 20, 30; index 1)
     *
     * // even number of elements: lower middle of sorted sequence
     * LongTuple.LongTuple4 t4 = LongTuple.of(10L, 20L, 30L, 40L);
     * long evenMedian = t4.lowerMedian();   // 20 (sorted: 10, [20], 30, 40; lower of the two middles)
     *
     * // single element
     * LongTuple.LongTuple1 single = LongTuple.of(7L);
     * long singleMedian = single.lowerMedian();   // 7
     *
     * // negative values
     * LongTuple.LongTuple3 neg = LongTuple.of(-30L, -10L, -20L);
     * long negMedian = neg.lowerMedian();   // -20 (sorted: -30, -20, -10)
     *
     * // empty tuple -> throws NoSuchElementException
     * LongTuple<?> empty = LongTuple.from(new long[0]);
     * empty.lowerMedian();   // throws NoSuchElementException
     * }</pre>
     *
     * @return the lower-median long (middle when sorted for odd arity; lower-middle when sorted for even arity)
     * @throws NoSuchElementException if the tuple is empty
     * @see #min()
     * @see #max()
     * @see #median()
     * @see N#lowerMedian(long...)
     */
    public long lowerMedian() throws NoSuchElementException {
        final long[] a = toArray();

        if (a.length == 0) {
            throw new NoSuchElementException("Cannot compute lowerMedian() for an empty tuple");
        }

        java.util.Arrays.sort(a);
        return a[(a.length - 1) / 2];
    }

    /**
     * Returns a tuple with the elements in reverse order.
     * <p>
     * Built-in non-empty tuples return a new tuple instance with all elements in reversed order;
     * the empty tuple returns itself. The original tuple remains unchanged. For example, a tuple
     * (1, 2, 3) becomes (3, 2, 1) when reversed.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.LongTuple2 pair = LongTuple.of(1L, 2L);
     * LongTuple.LongTuple2 reversedPair = pair.reversed();
     * reversedPair.toString();                         // returns "(2, 1)"
     *
     * LongTuple.LongTuple3 tuple = LongTuple.of(1L, 2L, 3L);
     * LongTuple.LongTuple3 reversed = tuple.reversed();
     * reversed.toString();                             // returns "(3, 2, 1)"
     *
     * // Single-element tuple: reverse returns a new tuple with the same element
     * LongTuple.LongTuple1 single = LongTuple.of(42L);
     * assert single.reversed()._1 == 42;
     *
     * // Original is unmodified (immutable)
     * assert pair._1 == 1;
     * }</pre>
     *
     * @return a tuple of the same arity with the elements in reverse order
     */
    public abstract TP reversed();

    /**
     * Checks if this tuple contains the specified long value.
     * <p>
     * This method performs a linear search through all elements in the tuple to determine
     * if any element matches the specified value. Returns {@code true} if at least one
     * element equals the search value, {@code false} otherwise.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.LongTuple3 tuple = LongTuple.of(1L, 2L, 3L);
     * boolean has2 = tuple.contains(2L);               // returns true
     * boolean has5 = tuple.contains(5L);               // returns false
     *
     * LongTuple.LongTuple2 pair = LongTuple.of(10L, 10L);
     * pair.contains(10L);                              // returns true
     * pair.contains(1L);                               // returns false
     *
     * // Negative value search
     * LongTuple.LongTuple2 neg = LongTuple.of(-1L, -2L);
     * neg.contains(-1L);                               // returns true
     * neg.contains(1L);                                // returns false
     *
     * // Empty tuple never contains anything
     * LongTuple<?> empty = LongTuple.from(new long[0]);
     * empty.contains(0L);                              // returns false
     * }</pre>
     *
     * @param value the long value to search for
     * @return {@code true} if the value is found in this tuple, {@code false} otherwise
     */
    public abstract boolean contains(long value);

    /**
     * Returns a new array containing all elements of this tuple.
     * <p>
     * Creates and returns a new array containing all elements of this tuple in order. Modifications
     * to the returned array do not affect the tuple, maintaining immutability. The
     * returned array has the same length as the tuple's arity.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.LongTuple3 tuple = LongTuple.of(1L, 2L, 3L);
     * long[] array = tuple.toArray();                  // returns [1, 2, 3]
     *
     * // Returned array is a defensive copy; mutating it does not affect the tuple
     * array[0] = 99L;
     * assert tuple._1 == 1;
     *
     * LongTuple.LongTuple2 pair = LongTuple.of(10L, 20L);
     * long[] pairArray = pair.toArray();               // returns [10, 20]
     *
     * // Empty tuple returns a zero-length array
     * LongTuple<?> empty = LongTuple.from(new long[0]);
     * assert empty.toArray().length == 0;
     * }</pre>
     *
     * @return a new {@code long[]} array containing all tuple elements in order
     * @see #toList()
     * @see #stream()
     */
    public long[] toArray() {
        return elements().clone();
    }

    /**
     * Returns a new LongList containing all elements of this tuple.
     * <p>
     * Converts this tuple to a mutable {@link LongList} containing all elements
     * in their original order. The returned list is a new instance and modifications
     * to it do not affect the original tuple.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.LongTuple3 tuple = LongTuple.of(1L, 2L, 3L);
     * LongList list = tuple.toList();
     * list.size();                                     // returns 3
     * list.get(0);                                     // returns 1
     *
     * // Mutating the list does not change the tuple
     * list.add(4L);                                    // modifies the copy, not the tuple
     * tuple.arity();                                   // still returns 3
     *
     * LongTuple.LongTuple2 pair = LongTuple.of(10L, 20L);
     * LongList pairList = pair.toList();
     * pairList.get(1);                                 // returns 20
     *
     * // Empty tuple returns an empty list
     * LongTuple<?> empty = LongTuple.from(new long[0]);
     * empty.toList().size();                           // returns 0
     * }</pre>
     *
     * @return a new {@code LongList} containing all tuple elements in order
     * @see #toArray()
     * @see #stream()
     */
    public LongList toList() {
        return LongList.of(toArray());
    }

    /**
     * Performs the given action for each element in this tuple.
     * <p>
     * Iterates through all elements in this tuple in order, executing the provided
     * consumer action for each element. This method is primarily used for side effects
     * such as logging, printing, or updating external state. Because tuples are immutable,
     * the iteration does not modify this tuple.
     * </p>
     *
     * <p>If the action throws, the exception is propagated immediately and the remaining elements
     * are not visited. An empty tuple invokes no action, but still rejects a {@code null} action.</p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.LongTuple3 tuple = LongTuple.of(1L, 2L, 3L);
     * tuple.forEach(v -> System.out.println("Value: " + v));  // Prints (one per line):
     * //   Value: 1
     * //   Value: 2
     * //   Value: 3
     *
     * // Accumulate sum externally
     * long[] total = {0L};
     * tuple.forEach(v -> total[0] += v);
     * assert total[0] == 6;
     *
     * // Empty tuple: action is never called
     * LongTuple<?> empty = LongTuple.from(new long[0]);
     * long[] count = {0L};
     * empty.forEach(v -> count[0]++);                  // action not invoked (empty tuple)
     * assert count[0] == 0;
     *
     * // Null action throws immediately
     * // tuple.forEach(null);                             // throws IllegalArgumentException
     * }</pre>
     *
     * @param <E> the type of exception that may be thrown by the action
     * @param action the action to be performed for each element, must not be {@code null}
     * @throws IllegalArgumentException if {@code action} is {@code null}
     * @throws E if {@code action} throws while processing an element of this tuple
     * @see #stream()
     */
    public <E extends Exception> void forEach(final Throwables.LongConsumer<E> action) throws IllegalArgumentException, E {
        N.checkArgNotNull(action, cs.action);

        for (final long element : elements()) {
            action.accept(element);
        }
    }

    /**
     * Returns a LongStream of all elements in this tuple.
     * <p>
     * Converts this tuple to a sequential {@link LongStream} containing all elements
     * in their original order. This allows using standard stream operations like filter,
     * map, and reduce on the tuple elements.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.LongTuple3 tuple = LongTuple.of(1L, 2L, 3L);
     * long sum = tuple.stream().sum();                 // returns 6
     *
     * LongTuple.LongTuple2 pair = LongTuple.of(10L, 20L);
     * long max = pair.stream().max().getAsLong();      // returns 20
     *
     * // Filter and count elements greater than 1
     * long count = tuple.stream().filter(v -> v > 1L).count();   // returns 2
     *
     * // Empty tuple produces an empty stream
     * LongTuple<?> empty = LongTuple.from(new long[0]);
     * empty.stream().sum();                            // returns 0
     * }</pre>
     *
     * @return a sequential {@code LongStream} containing all tuple elements in order
     * @see #toArray()
     * @see #toList()
     */
    public LongStream stream() {
        final long[] a = elements;

        return LongStream.of(a != null ? a : toArray());
    }

    /**
     * Returns a hash code value for this tuple.
     * <p>
     * The hash code is computed based on the contents of the tuple using a standard
     * algorithm that ensures equal tuples have equal hash codes. This implementation
     * is consistent with {@link #equals(Object)}.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.LongTuple3 a = LongTuple.of(1L, 2L, 3L);
     * LongTuple.LongTuple3 b = LongTuple.of(1L, 2L, 3L);
     * assert a.hashCode() == b.hashCode(); // passes (equal tuples have equal hash codes)
     *
     * // These different element orders produce different hashes; collisions remain possible
     * LongTuple.LongTuple3 c = LongTuple.of(3L, 2L, 1L);
     * assert a.hashCode() != c.hashCode(); // passes
     *
     * // Edge: empty tuple has a stable hash code
     * LongTuple<?> empty = LongTuple.from(new long[0]);
     * assert empty.hashCode() == LongTuple.from(new long[0]).hashCode(); // passes
     * }</pre>
     *
     * @return a hash code value for this tuple
     * @see #equals(Object)
     */
    @Override
    public int hashCode() {
        final long[] a = elements();

        if (a.length == 0) {
            return 1;
        }

        int result = Long.hashCode(a[0]);

        for (int i = 1; i < a.length; i++) {
            result = 31 * result + Long.hashCode(a[i]);
        }

        return result;
    }

    /**
     * Compares this tuple to the specified object for equality.
     *
     * <p>Two tuples are considered equal if and only if either:</p>
     * <ul>
     *   <li>They are the same object (reference equality), or</li>
     *   <li>The other object is non-null, is an instance of the exact same runtime class
     *       (so a {@code LongTuple2} never equals a {@code LongTuple3}), and contains
     *       the same long values in the same order.</li>
     * </ul>
     *
     * <p>This method is consistent with {@link #hashCode()}.</p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.LongTuple3 a = LongTuple.of(1L, 2L, 3L);
     * LongTuple.LongTuple3 b = LongTuple.of(1L, 2L, 3L);
     * a.equals(b);                                     // returns true
     *
     * // Same reference always equal
     * a.equals(a);                                     // returns true
     *
     * // Different element order is not equal
     * LongTuple.LongTuple2 c = LongTuple.of(1L, 2L);
     * LongTuple.LongTuple2 d = LongTuple.of(2L, 1L);
     * c.equals(d);                                     // returns false
     *
     * // Different arity is not equal even if elements overlap
     * LongTuple.LongTuple2 e = LongTuple.of(1L, 2L);
     * LongTuple.LongTuple3 f = LongTuple.of(1L, 2L, 3L);
     * e.equals(f);                                     // returns false
     *
     * // null is never equal
     * a.equals(null);                                  // returns false
     * }</pre>
     *
     * @param obj the object to be compared for equality with this tuple
     * @return {@code true} if the specified object is equal to this tuple, {@code false} otherwise
     * @see #hashCode()
     */
    @Override
    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        } else if (obj == null || !(this.getClass().equals(obj.getClass()))) {
            return false;
        } else {
            return N.equals(elements(), ((LongTuple<?>) obj).elements());
        }
    }

    /**
     * Returns a string representation of this tuple in the form {@code "()"} for an empty tuple
     * or {@code "(e1, e2, ...)"} for a non-empty tuple, with elements separated by {@code ", "}.
     * <p>The arity-specific subclasses override this method with an equivalent specialized implementation.</p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.of(1L, 2L, 3L).toString();   // returns "(1, 2, 3)"
     * LongTuple.from(new long[0]).toString();   // returns "()"
     * }</pre>
     *
     * @return a string representation of this tuple
     */
    @Override
    public String toString() {
        final long[] a = elements();

        if (a.length == 0) {
            return "()";
        }

        final StringBuilder sb = Objectory.createStringBuilder();

        try {
            sb.append('(').append(a[0]);

            for (int i = 1; i < a.length; i++) {
                sb.append(", ").append(a[i]);
            }

            return sb.append(')').toString();
        } finally {
            Objectory.recycle(sb);
        }
    }

    /**
     * Returns the internal array containing all long elements in this tuple.
     * <p><b>&#9888;&#65039; Warning:</b> The returned array is the internal representation of this tuple.
     * Modifying the returned array will compromise the immutability of this tuple.
     * Use {@link #toArray()} instead if you need an array that can be safely modified.
     * </p>
     *
     * @return the internal array of long elements
     */
    abstract long[] elements();

    /**
     * An empty LongTuple containing no elements (arity 0).
     * <p>
     * This type is {@code public} so pattern-matching {@code switch} expressions over the {@code sealed}
     * {@link LongTuple} hierarchy can be exhaustive without a {@code default} branch, while its constructor
     * remains package-private; callers obtain the shared instance via {@link #from(long[])} with a
     * {@code null} or zero-length array. {@link #sum()} returns {@code 0L} and {@link #average()} returns an empty {@code OptionalDouble}, while
     * {@link #min()}, {@link #max()}, {@link #lowerMedian()}, and {@link #median()} all throw
     * {@link java.util.NoSuchElementException}.
     * </p>
     */
    public static final class LongTuple0 extends LongTuple<LongTuple0> {

        /** The shared empty long tuple. */
        private static final LongTuple0 EMPTY = new LongTuple0();

        /**
         * Creates the empty tuple instance.
         */
        LongTuple0() {
        }

        /**
         * Returns the number of elements in this tuple, which is always 0.
         *
         * @return {@code 0}
         */
        @Override
        public int arity() {
            return 0;
        }

        /**
         * Returns the minimum long value in this tuple.
         * Since this tuple is empty, this method always throws an exception.
         *
         * @return never returns normally
         * @throws NoSuchElementException always, because the tuple is empty
         */
        @Override
        public long min() throws NoSuchElementException {
            throw new NoSuchElementException("Cannot compute min() for an empty tuple");
        }

        /**
         * Returns the maximum long value in this tuple.
         * Since this tuple is empty, this method always throws an exception.
         *
         * @return never returns normally
         * @throws NoSuchElementException always, because the tuple is empty
         */
        @Override
        public long max() throws NoSuchElementException {
            throw new NoSuchElementException("Cannot compute max() for an empty tuple");
        }

        /**
         * Returns the sum of all values in this tuple as a long.
         * For an empty tuple, the sum is {@code 0L}.
         *
         * @return {@code 0L}
         */
        @Override
        public long sum() {
            return 0;
        }

        /**
         * Returns the average of all long values in this tuple.
         * Since this tuple is empty, this method always returns an empty {@code OptionalDouble}.
         *
         * @return an empty {@code OptionalDouble}
         */
        @Override
        public OptionalDouble average() {
            return OptionalDouble.empty();
        }

        /**
         * Returns the statistical median of this tuple as a {@code double}.
         * Since this tuple is empty, this method always throws an exception.
         *
         * @return never returns normally
         * @throws NoSuchElementException always, because the tuple is empty
         */
        @Override
        public double median() throws NoSuchElementException {
            throw new NoSuchElementException("Cannot compute median() for an empty tuple");
        }

        /**
         * Returns the lower median long value in this tuple.
         * Since this tuple is empty, this method always throws an exception.
         *
         * @return never returns normally
         * @throws NoSuchElementException always, because the tuple is empty
         */
        @Override
        public long lowerMedian() throws NoSuchElementException {
            throw new NoSuchElementException("Cannot compute lowerMedian() for an empty tuple");
        }

        /**
         * Returns this empty tuple instance.
         * Since this tuple has no elements, reversing has no effect.
         *
         * @return this {@code LongTuple0} instance
         */
        @Override
        public LongTuple0 reversed() {
            return this;
        }

        /**
         * Checks if this tuple contains the specified long value.
         * Since this tuple is empty, this method always returns {@code false}.
         *
         * @param value the long value to search for
         * @return {@code false} always, because the tuple is empty
         */
        @Override
        public boolean contains(final long value) {
            return false;
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public long[] toArray() {
            return new long[0];
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public LongList toList() {
            return new LongList();
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public <E extends Exception> void forEach(final Throwables.LongConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public LongStream stream() {
            return LongStream.empty();
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public int hashCode() {
            return 1;
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public boolean equals(final Object obj) {
            return obj instanceof LongTuple0;
        }

        /**
         * Returns a string representation of this empty tuple.
         *
         * @return {@code "()"}
         */
        @Override
        public String toString() {
            return "()";
        }

        /**
         * Returns the shared empty long array.
         *
         * @return an empty long array
         */
        @Override
        long[] elements() {
            return N.EMPTY_LONG_ARRAY;
        }
    }

    /**
     * A {@code LongTuple} containing exactly one {@code long} element.
     * <p>
     * The value is the public final field {@code _1}. Aggregates such as {@link #min()},
     * {@link #max()}, {@link #median()}, {@link #lowerMedian()}, {@link #sum()}, and {@link #average()} all reflect
     * that single element.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.LongTuple1 single = LongTuple.of(42L);
     * long value = single._1;  // 42
     * }</pre>
     */
    public static final class LongTuple1 extends LongTuple<LongTuple1> {

        /** The single long value stored in this tuple. */
        public final long _1;

        /**
         * Creates a tuple with the single element set to {@code 0}.
         */
        LongTuple1() {
            this(0);
        }

        /**
         * Creates a tuple with the specified value.
         *
         * @param _1 the long value to store in the tuple
         */
        LongTuple1(final long _1) {
            this._1 = _1;
        }

        /**
         * Returns the number of elements in this tuple, which is always 1.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple1 t = LongTuple.of(42L);
         * t.arity();                                       // returns 1
         *
         * LongTuple.LongTuple1 neg = LongTuple.of(-1L);
         * neg.arity();                                     // returns 1
         * }</pre>
         *
         * @return 1
         */
        @Override
        public int arity() {
            return 1;
        }

        /**
         * Returns the minimum value in this tuple.
         * For a single-element tuple, this is the element itself.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple1 t = LongTuple.of(42L);
         * t.min();                                         // returns 42
         *
         * LongTuple.LongTuple1 neg = LongTuple.of(-5L);
         * neg.min();                                       // returns -5
         *
         * LongTuple.LongTuple1 minVal = LongTuple.of(Long.MIN_VALUE);
         * minVal.min();                                    // returns Long.MIN_VALUE
         * }</pre>
         *
         * @return the single element value
         */
        @Override
        public long min() {
            return _1;
        }

        /**
         * Returns the maximum value in this tuple.
         * For a single-element tuple, this is the element itself.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple1 t = LongTuple.of(42L);
         * t.max();                                         // returns 42
         *
         * LongTuple.LongTuple1 neg = LongTuple.of(-5L);
         * neg.max();                                       // returns -5
         *
         * LongTuple.LongTuple1 maxVal = LongTuple.of(Long.MAX_VALUE);
         * maxVal.max();                                    // returns Long.MAX_VALUE
         * }</pre>
         *
         * @return the single element value
         */
        @Override
        public long max() {
            return _1;
        }

        /**
         * Returns the sum of all values in this tuple.
         * For a single-element tuple, this is the element itself.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple1 t = LongTuple.of(7L);
         * long s = t.sum();   // returns 7L
         *
         * LongTuple.LongTuple1 neg = LongTuple.of(-3L);
         * long sn = neg.sum();   // returns -3L
         *
         * LongTuple.LongTuple1 zero = LongTuple.of(0L);
         * long sz = zero.sum();   // returns 0L
         *
         * LongTuple.LongTuple1 boundary = LongTuple.of(Long.MIN_VALUE);
         * long sb = boundary.sum();   // returns Long.MIN_VALUE
         * }</pre>
         *
         * @return the single element value
         */
        @Override
        public long sum() {
            return _1;
        }

        /**
         * Returns the average of all values in this tuple.
         * For a single-element tuple, this is the element widened to {@code double} and wrapped in an
         * {@code OptionalDouble}. Values outside the exact integer range of {@code double} may be rounded;
         * use {@code _1} or {@link #lowerMedian()} when the exact {@code long} value is required.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple1 t = LongTuple.of(7L);
         * t.average();   // returns OptionalDouble.of(7.0)
         *
         * LongTuple.LongTuple1 neg = LongTuple.of(-5L);
         * neg.average();   // returns OptionalDouble.of(-5.0)
         *
         * LongTuple.LongTuple1 zero = LongTuple.of(0L);
         * zero.average();   // returns OptionalDouble.of(0.0)
         *
         * LongTuple.LongTuple1 boundary = LongTuple.of(Long.MAX_VALUE);
         * boundary.average();   // returns OptionalDouble.of((double) Long.MAX_VALUE)
         * }</pre>
         *
         * @return {@code (double) _1} wrapped in an {@code OptionalDouble}
         */
        @Override
        public OptionalDouble average() {
            return OptionalDouble.of(_1);
        }

        /**
         * Returns the statistical median of this one-element tuple as a {@code double}
         * (the element itself, widened). Widening a {@code long} with magnitude above {@code 2^53}
         * to {@code double} can lose low-order bits; use {@link #lowerMedian()} when exact
         * {@code long} precision is required.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple1 t = LongTuple.of(42L);
         * double median = t.median();   // 42.0
         * }</pre>
         *
         * @return {@code (double) _1}
         * @see #lowerMedian()
         */
        @Override
        public double median() {
            return _1;
        }

        /**
         * Returns the lower median of this one-element tuple, which is the element itself.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple1 t = LongTuple.of(42L);
         * t.lowerMedian();                                      // returns 42
         *
         * LongTuple.LongTuple1 neg = LongTuple.of(-5L);
         * neg.lowerMedian();                                    // returns -5
         *
         * LongTuple.LongTuple1 zero = LongTuple.of(0L);
         * zero.lowerMedian();                                   // returns 0
         * }</pre>
         *
         * @return the single element value
         */
        @Override
        public long lowerMedian() {
            return _1;
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         * For a single-element tuple, returns a new tuple with the same value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple1 t = LongTuple.of(42L);
         * LongTuple.LongTuple1 rev = t.reversed();   // new tuple; rev._1 == 42L
         *
         * // reversed tuple is a distinct object
         * LongTuple.LongTuple1 orig = LongTuple.of(1L);
         * LongTuple.LongTuple1 r = orig.reversed();   // r != orig, r._1 == 1L
         *
         * LongTuple.LongTuple1 neg = LongTuple.of(-99L);
         * LongTuple.LongTuple1 rn = neg.reversed();   // rn._1 == -99L
         *
         * LongTuple.LongTuple1 boundary = LongTuple.of(Long.MIN_VALUE);
         * LongTuple.LongTuple1 rb = boundary.reversed();   // rb._1 == Long.MIN_VALUE
         * }</pre>
         *
         * @return a new LongTuple.LongTuple1 with the same value
         */
        @Override
        public LongTuple1 reversed() {
            return new LongTuple1(_1);
        }

        /**
         * Checks if this tuple contains the specified long value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple1 t = LongTuple.of(5L);
         * boolean yes = t.contains(5L);   // returns true
         * boolean no  = t.contains(4L);   // returns false
         *
         * LongTuple.LongTuple1 neg = LongTuple.of(-9L);
         * boolean hasNeg = neg.contains(-9L);   // returns true
         * boolean hasMirror = neg.contains(9L); // returns false
         * }</pre>
         *
         * @param value the long value to search for
         * @return {@code true} if the value equals _1, {@code false} otherwise
         */
        @Override
        public boolean contains(final long value) {
            return _1 == value;
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public <E extends Exception> void forEach(final Throwables.LongConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1);
        }

        /**
         * Returns a hash code value for this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple1 a = LongTuple.of(10L);
         * LongTuple.LongTuple1 b = LongTuple.of(10L);
         * int ha = a.hashCode();   // == Long.hashCode(10L)
         * int hb = b.hashCode();   // == ha (equal tuples have equal hash codes)
         *
         * LongTuple.LongTuple1 neg = LongTuple.of(-1L);
         * int hn = neg.hashCode();   // == Long.hashCode(-1L)
         *
         * LongTuple.LongTuple1 zero = LongTuple.of(0L);
         * int hz = zero.hashCode();   // == Long.hashCode(0L)
         * }</pre>
         *
         * @return the hash code of the single element
         */
        @Override
        public int hashCode() {
            return Long.hashCode(_1);
        }

        /**
         * Compares this tuple to the specified object for equality.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple1 a = LongTuple.of(10L);
         * LongTuple.LongTuple1 b = LongTuple.of(10L);
         * boolean eq = a.equals(b);    // returns true
         *
         * LongTuple.LongTuple1 c = LongTuple.of(20L);
         * boolean ne = a.equals(c);    // returns false
         *
         * boolean self = a.equals(a);  // returns true (same reference)
         *
         * boolean nul = a.equals(null); // returns false
         * }</pre>
         *
         * @param obj the object to compare with
         * @return {@code true} if the object is a LongTuple.LongTuple1 with the same element, {@code false} otherwise
         */
        @Override
        public boolean equals(final Object obj) {
            if (this == obj) {
                return true;
            } else if (!(obj instanceof final LongTuple1 other)) {
                return false;
            } else {
                return _1 == other._1;
            }
        }

        /**
         * Returns a string representation of this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple1 t = LongTuple.of(42L);
         * String s = t.toString();   // returns "(42)"
         *
         * LongTuple.LongTuple1 neg = LongTuple.of(-1L);
         * String sn = neg.toString();   // returns "(-1)"
         *
         * LongTuple.LongTuple1 zero = LongTuple.of(0L);
         * String sz = zero.toString();   // returns "(0)"
         *
         * LongTuple.LongTuple1 big = LongTuple.of(Long.MAX_VALUE);
         * String sb = big.toString();   // returns "(9223372036854775807)"
         * }</pre>
         *
         * @return a string in the format "(_1)"
         */
        @Override
        public String toString() {
            return "(" + _1 + ")";
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public long[] toArray() {
            return new long[] { _1 };
        }

        /**
         * Returns the internal array of long elements.
         * The array is lazily initialized on first access.
         * <p><b>&#9888;&#65039; Warning:</b> The returned array is the internal representation of this tuple.
         * Modifying the returned array will compromise the immutability of this tuple.
         * Use {@link #toArray()} instead if you need an array that can be safely modified.
         * </p>
         *
         * @return the internal array of long elements
         */
        @Override
        long[] elements() {
            long[] a = elements;

            if (a == null) {
                elements = a = new long[] { _1 };
            }

            return a;
        }
    }

    /**
     * A {@code LongTuple} containing exactly two {@code long} elements.
     * <p>
     * Components are the public final fields {@code _1} and {@code _2}. Besides the operations inherited
     * from {@link LongTuple}, this type adds element-unpacking helpers that
     * pass both values to a bi-consumer / bi-function / bi-predicate (distinct from the inherited
     * whole-tuple {@link #accept(Throwables.Consumer) accept},
     * {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter}):
     * </p>
     * <ul>
     *   <li>{@link #accept(Throwables.LongBiConsumer)} — both elements as primitives</li>
     *   <li>{@link #map(Throwables.LongBiFunction)} — map both elements to one result</li>
     *   <li>{@link #filter(Throwables.LongBiPredicate)} — keep this pair in an {@link Optional} if the predicate holds</li>
     * </ul>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.LongTuple2 pair = LongTuple.of(10L, 20L);
     * pair.accept((a, b) -> System.out.println(a + " + " + b + " = " + (a + b)));
     * long product = pair.map((a, b) -> a * b);
     * }</pre>
     */
    public static final class LongTuple2 extends LongTuple<LongTuple2> {

        /** The first long value in this tuple. */
        public final long _1;
        /** The second long value in this tuple. */
        public final long _2;

        /**
         * Creates a tuple with all elements set to {@code 0}.
         */
        LongTuple2() {
            this(0, 0);
        }

        /**
         * Creates a tuple with the specified values.
         *
         * @param _1 the first long value
         * @param _2 the second long value
         */
        LongTuple2(final long _1, final long _2) {
            this._1 = _1;
            this._2 = _2;
        }

        /**
         * Returns the number of elements in this tuple, which is always 2.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple2 t = LongTuple.of(10L, 20L);
         * int n = t.arity();   // returns 2
         *
         * LongTuple.LongTuple2 dup = LongTuple.of(5L, 5L);
         * int nd = dup.arity();   // returns 2
         * }</pre>
         *
         * @return 2
         */
        @Override
        public int arity() {
            return 2;
        }

        /**
         * Returns the minimum value among the two elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple2 t = LongTuple.of(1L, 2L);
         * long mn = t.min();   // returns 1L
         *
         * LongTuple.LongTuple2 neg = LongTuple.of(-5L, 3L);
         * long mnNeg = neg.min();   // returns -5L
         *
         * LongTuple.LongTuple2 dup = LongTuple.of(3L, 3L);
         * long mnDup = dup.min();   // returns 3L (duplicates)
         *
         * LongTuple.LongTuple2 boundary = LongTuple.of(Long.MIN_VALUE, Long.MAX_VALUE);
         * long mnB = boundary.min();   // returns Long.MIN_VALUE
         * }</pre>
         *
         * @return the smaller of _1 and _2
         */
        @Override
        public long min() {
            return Math.min(_1, _2);
        }

        /**
         * Returns the maximum value among the two elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple2 t = LongTuple.of(1L, 2L);
         * long mx = t.max();   // returns 2L
         *
         * LongTuple.LongTuple2 neg = LongTuple.of(-5L, 3L);
         * long mxNeg = neg.max();   // returns 3L
         *
         * LongTuple.LongTuple2 dup = LongTuple.of(3L, 3L);
         * long mxDup = dup.max();   // returns 3L (duplicates)
         *
         * LongTuple.LongTuple2 boundary = LongTuple.of(Long.MIN_VALUE, Long.MAX_VALUE);
         * long mxB = boundary.max();   // returns Long.MAX_VALUE
         * }</pre>
         *
         * @return the larger of _1 and _2
         */
        @Override
        public long max() {
            return Math.max(_1, _2);
        }

        /**
         * Returns the sum of the two elements.
         * Addition uses standard 64-bit two's-complement arithmetic and wraps silently on overflow.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple2 t = LongTuple.of(1L, 2L);
         * long s = t.sum();   // returns 3L
         *
         * LongTuple.LongTuple2 cancel = LongTuple.of(-5L, 5L);
         * long sc = cancel.sum();   // returns 0L
         *
         * // overflow wraps silently (no exception)
         * LongTuple.LongTuple2 overflow = LongTuple.of(Long.MAX_VALUE, 1L);
         * long so = overflow.sum();   // returns Long.MIN_VALUE (wrap-around)
         *
         * LongTuple.LongTuple2 neg = LongTuple.of(-3L, -4L);
         * long sn = neg.sum();   // returns -7L
         * }</pre>
         *
         * @return _1 + _2 as a long
         */
        @Override
        public long sum() {
            return _1 + _2;
        }

        /**
         * Returns the average of the two elements.
         * <p>
         * The result is always the correctly rounded mean and equals {@link #median()}, even when {@code _1 + _2}
         * overflows {@code long}: {@code LongTuple.of(Long.MAX_VALUE, 1026L).average()} returns
         * {@code OptionalDouble.of(4.611686018427389E18)}.
         * </p>
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple2 t = LongTuple.of(1L, 2L);
         * t.average();   // returns OptionalDouble.of(1.5)
         *
         * LongTuple.LongTuple2 cancel = LongTuple.of(-1L, 1L);
         * cancel.average();   // returns OptionalDouble.of(0.0)
         *
         * LongTuple.LongTuple2 same = LongTuple.of(6L, 6L);
         * same.average();   // returns OptionalDouble.of(6.0)
         *
         * LongTuple.LongTuple2 negPair = LongTuple.of(-10L, -4L);
         * negPair.average();   // returns OptionalDouble.of(-7.0)
         * }</pre>
         *
         * @return the arithmetic mean of the two values in an {@code OptionalDouble}, computed without
         *         overflowing intermediate {@code long} addition
         */
        @Override
        public OptionalDouble average() {
            // The pair mean is the pair median: medianOf returns sum / 2d when _1 + _2 fits in a long (as N.average does) and
            // otherwise rounds the exact 65-bit total once, matching N.average's 128-bit path without its addExact retry and division.
            return OptionalDouble.of(medianOf(_1, _2));
        }

        /**
         * Returns the statistical median of this pair: the arithmetic mean of both elements as a
         * {@code double}, computed without intermediate {@code long} overflow. The two values are summed
         * exactly before the single rounding to {@code double}, so the result is correctly rounded.
         * Note that means with magnitude above {@code 2^53} cannot be represented with unit precision in
         * {@code double}; use {@link #lowerMedian()} when exact {@code long} selection is required.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(3L, 7L).median();    // 5.0
         * LongTuple.of(10L, 20L).median();  // 15.0
         * LongTuple.of(-5L, 5L).median();   // 0.0
         * // (Long.MIN_VALUE + Long.MAX_VALUE) / 2 = -0.5 without long overflow
         * LongTuple.of(Long.MIN_VALUE, Long.MAX_VALUE).median();   // -0.5
         * }</pre>
         *
         * @return the mean of both values as a {@code double}, correctly rounded
         * @see #lowerMedian()
         */
        @Override
        public double median() {
            return medianOf(_1, _2);
        }

        /**
         * Returns the lower median of this pair: the smaller of the two signed values.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple2 t = LongTuple.of(1L, 2L);
         * long med = t.lowerMedian();   // returns 1L (lower-middle of sorted [1, 2])
         *
         * LongTuple.LongTuple2 rev = LongTuple.of(5L, -3L);
         * long medRev = rev.lowerMedian();   // returns -3L (lower-middle of sorted [-3, 5])
         *
         * LongTuple.LongTuple2 dup = LongTuple.of(4L, 4L);
         * long medDup = dup.lowerMedian();   // returns 4L
         *
         * LongTuple.LongTuple2 boundary = LongTuple.of(Long.MIN_VALUE, Long.MAX_VALUE);
         * long medB = boundary.lowerMedian();   // returns Long.MIN_VALUE (lower-middle)
         * }</pre>
         *
         * @return {@code min(_1, _2)}
         * @see #median()
         */
        @Override
        public long lowerMedian() {
            return Math.min(_1, _2);
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple2 t = LongTuple.of(10L, 20L);
         * LongTuple.LongTuple2 rev = t.reversed();   // rev._1 == 20L, rev._2 == 10L
         *
         * // reversed tuple is a distinct object
         * LongTuple.LongTuple2 orig = LongTuple.of(1L, 2L);
         * LongTuple.LongTuple2 r = orig.reversed();   // r != orig
         *
         * LongTuple.LongTuple2 dup = LongTuple.of(5L, 5L);
         * LongTuple.LongTuple2 rd = dup.reversed();   // rd._1 == 5L, rd._2 == 5L
         *
         * LongTuple.LongTuple2 neg = LongTuple.of(-1L, 0L);
         * LongTuple.LongTuple2 rn = neg.reversed();   // rn._1 == 0L, rn._2 == -1L
         * }</pre>
         *
         * @return a new LongTuple.LongTuple2 with values (_2, _1)
         */
        @Override
        public LongTuple2 reversed() {
            return new LongTuple2(_2, _1);
        }

        /**
         * Checks if either element equals the specified value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple2 t = LongTuple.of(10L, 20L);
         * boolean has10 = t.contains(10L);   // returns true
         * boolean has20 = t.contains(20L);   // returns true
         * boolean has0  = t.contains(0L);    // returns false
         *
         * LongTuple.LongTuple2 dup = LongTuple.of(7L, 7L);
         * boolean hasDup = dup.contains(7L);   // returns true
         * boolean noVal  = dup.contains(6L);   // returns false
         * }</pre>
         *
         * @param value the long value to search for
         * @return {@code true} if value equals _1 or _2
         */
        @Override
        public boolean contains(final long value) {
            return _1 == value || _2 == value;
        }

        /**
         * Performs the given action for each element in order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple2 t = LongTuple.of(10L, 20L);
         * long[] acc = {0L};
         * t.forEach(v -> acc[0] += v);   // acc[0] == 30L after call
         *
         * LongTuple.LongTuple2 neg = LongTuple.of(-3L, -7L);
         * long[] sum = {0L};
         * neg.forEach(v -> sum[0] += v);   // sum[0] == -10L after call
         * }</pre>
         *
         * @param <E> the type of exception that may be thrown by the action
         * @param action the action to be performed for each element, must not be {@code null}
         * @throws IllegalArgumentException if {@code action} is {@code null}
         * @throws E if {@code action} throws while processing an element of this tuple
         */
        @Override
        public <E extends Exception> void forEach(final Throwables.LongConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1);
            action.accept(_2);
        }

        /**
         * Invokes {@code action} once with both elements ({@code _1}, {@code _2}).
         * <p>
         * This is the element-unpacking overload for pairs. It differs from
         * {@link #accept(Throwables.Consumer)}, which receives this tuple object, and from
         * {@link #forEach(Throwables.LongConsumer)}, which invokes a consumer once per element.
         * </p>
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple2 pair = LongTuple.of(3L, 4L);
         * long[] result = {0L};
         * pair.accept((a, b) -> result[0] = a + b);   // result[0] == 7L
         *
         * LongTuple.LongTuple2 coordinates = LongTuple.of(10L, 20L);
         * long[] out = {0L};
         * coordinates.accept((x, y) -> out[0] = x * y);   // out[0] == 200L
         *
         * // negative values
         * LongTuple.LongTuple2 neg = LongTuple.of(-5L, -3L);
         * long[] negOut = {0L};
         * neg.accept((a, b) -> negOut[0] = a - b);   // negOut[0] == -2L
         *
         * // duplicate values
         * LongTuple.LongTuple2 dup = LongTuple.of(7L, 7L);
         * long[] dupOut = {0L};
         * dup.accept((a, b) -> dupOut[0] = a + b);   // dupOut[0] == 14L
         * }</pre>
         *
         * @param <E> the type of exception that may be thrown by the action
         * @param action the bi-consumer to apply to both elements, must not be {@code null}
         * @throws IllegalArgumentException if {@code action} is {@code null}
         * @throws E if {@code action} throws when invoked with this tuple's elements
         * @see #forEach(Throwables.LongConsumer)
         * @see #map(Throwables.LongBiFunction)
         * @see #accept(Throwables.Consumer)
         */
        public <E extends Exception> void accept(final Throwables.LongBiConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1, _2);
        }

        /**
         * Applies {@code mapper} to both elements ({@code _1}, {@code _2}) and returns the result.
         * <p>
         * Element-unpacking overload for pairs. Distinct from
         * {@link #map(Throwables.Function)}, which receives this tuple object as a single argument.
         * </p>
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple2 pair = LongTuple.of(10L, 3L);
         * Long remainder = pair.map((a, b) -> a % b);   // returns 1L
         *
         * LongTuple.LongTuple2 dimensions = LongTuple.of(5L, 10L);
         * Long area = dimensions.map((width, height) -> width * height);   // returns 50L
         *
         * // negative operands
         * LongTuple.LongTuple2 neg = LongTuple.of(-6L, 2L);
         * Long quot = neg.map((a, b) -> a / b);   // returns -3L
         *
         * // mapper may return null
         * LongTuple.LongTuple2 zero = LongTuple.of(0L, 0L);
         * String nullResult = zero.map((a, b) -> a == b ? null : "different");   // returns null
         * }</pre>
         *
         * @param <U> the type of the result value
         * @param <E> the type of exception that may be thrown by the mapper
         * @param mapper the bi-function to apply to both elements, must not be {@code null}
         * @return the result of applying the bi-function to both elements (may be {@code null})
         * @throws IllegalArgumentException if {@code mapper} is {@code null}
         * @throws E if {@code mapper} throws when applied to this tuple's elements
         * @see #accept(Throwables.LongBiConsumer)
         * @see #filter(Throwables.LongBiPredicate)
         * @see #map(Throwables.Function)
         */
        @MayReturnNull
        public <U, E extends Exception> U map(final Throwables.LongBiFunction<? extends U, E> mapper) throws IllegalArgumentException, E {
            N.checkArgNotNull(mapper, cs.mapper);

            return mapper.apply(_1, _2);
        }

        /**
         * Returns an {@link Optional} containing this pair if {@code predicate} holds for
         * ({@code _1}, {@code _2}); otherwise {@link Optional#empty()}.
         * <p>
         * Element-unpacking overload for pairs. Distinct from
         * {@link #filter(Throwables.Predicate)}, which tests the tuple object as a whole.
         * </p>
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple2 pair = LongTuple.of(10L, 20L);
         * Optional<LongTuple.LongTuple2> present = pair.filter((a, b) -> a < b);   // Optional containing the tuple
         *
         * LongTuple.LongTuple2 values = LongTuple.of(5L, 3L);
         * Optional<LongTuple.LongTuple2> empty = values.filter((a, b) -> a < b);   // empty Optional
         *
         * // negative values: -5 < 0 is true
         * LongTuple.LongTuple2 neg = LongTuple.of(-5L, 0L);
         * Optional<LongTuple.LongTuple2> negPresent = neg.filter((a, b) -> a < b);   // Optional containing the tuple
         *
         * // boundary: both equal Long.MAX_VALUE -> not strictly less
         * LongTuple.LongTuple2 boundary = LongTuple.of(Long.MAX_VALUE, Long.MAX_VALUE);
         * Optional<LongTuple.LongTuple2> boundEmpty = boundary.filter((a, b) -> a < b);   // empty Optional
         * }</pre>
         *
         * @param <E> the type of exception that may be thrown by the predicate
         * @param predicate the bi-predicate to test both elements, must not be {@code null}
         * @return an Optional containing this tuple if the predicate returns {@code true}, empty Optional otherwise
         * @throws IllegalArgumentException if {@code predicate} is {@code null}
         * @throws E if {@code predicate} throws when testing this tuple's elements
         * @see #accept(Throwables.LongBiConsumer)
         * @see #map(Throwables.LongBiFunction)
         * @see #filter(Throwables.Predicate)
         */
        public <E extends Exception> Optional<LongTuple2> filter(final Throwables.LongBiPredicate<E> predicate) throws IllegalArgumentException, E {
            N.checkArgNotNull(predicate, cs.predicate);

            return predicate.test(_1, _2) ? Optional.of(this) : Optional.empty();
        }

        /**
         * Returns a hash code value for this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple2 a = LongTuple.of(3L, 4L);
         * LongTuple.LongTuple2 b = LongTuple.of(3L, 4L);
         * int ha = a.hashCode();   // == 31 * Long.hashCode(3L) + Long.hashCode(4L)
         * int hb = b.hashCode();   // == ha (equal tuples have equal hash codes)
         *
         * // order matters: (3, 4) and (4, 3) have different hash codes
         * LongTuple.LongTuple2 c = LongTuple.of(4L, 3L);
         * int hc = c.hashCode();   // != ha
         *
         * LongTuple.LongTuple2 neg = LongTuple.of(-1L, -2L);
         * int hn = neg.hashCode();   // == 31 * Long.hashCode(-1L) + Long.hashCode(-2L)
         * }</pre>
         *
         * @return a content-based hash code consistent with {@link #equals(Object)}
         */
        @Override
        public int hashCode() {
            return 31 * Long.hashCode(_1) + Long.hashCode(_2);
        }

        /**
         * Compares this tuple to the specified object for equality.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple2 a = LongTuple.of(3L, 4L);
         * LongTuple.LongTuple2 b = LongTuple.of(3L, 4L);
         * boolean eq = a.equals(b);   // returns true
         *
         * // order matters
         * LongTuple.LongTuple2 c = LongTuple.of(4L, 3L);
         * boolean ne = a.equals(c);   // returns false
         *
         * boolean nul = a.equals(null);   // returns false
         *
         * boolean self = a.equals(a);   // returns true (same reference)
         * }</pre>
         *
         * @param obj the object to compare with
         * @return {@code true} if the object is a LongTuple.LongTuple2 with the same elements in the same order, {@code false} otherwise
         */
        @Override
        public boolean equals(final Object obj) {
            if (this == obj) {
                return true;
            } else if (!(obj instanceof final LongTuple2 other)) {
                return false;
            } else {
                return _1 == other._1 && _2 == other._2;
            }
        }

        /**
         * Returns a string representation of this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple2 t = LongTuple.of(1L, 2L);
         * String s = t.toString();   // returns "(1, 2)"
         *
         * LongTuple.LongTuple2 neg = LongTuple.of(-1L, 0L);
         * String sn = neg.toString();   // returns "(-1, 0)"
         *
         * LongTuple.LongTuple2 big = LongTuple.of(Long.MAX_VALUE, Long.MIN_VALUE);
         * String sb = big.toString();   // returns "(9223372036854775807, -9223372036854775808)"
         *
         * LongTuple.LongTuple2 dup = LongTuple.of(5L, 5L);
         * String sd = dup.toString();   // returns "(5, 5)"
         * }</pre>
         *
         * @return a string in the format "(_1, _2)"
         */
        @Override
        public String toString() {
            return "(" + _1 + ", " + _2 + ")";
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public long[] toArray() {
            return new long[] { _1, _2 };
        }

        /**
         * Returns the internal array of long elements.
         * The array is lazily initialized on first access.
         * <p><b>&#9888;&#65039; Warning:</b> The returned array is the internal representation of this tuple.
         * Modifying the returned array will compromise the immutability of this tuple.
         * Use {@link #toArray()} instead if you need an array that can be safely modified.
         * </p>
         *
         * @return the internal array of long elements
         */
        @Override
        long[] elements() {
            long[] a = elements;

            if (a == null) {
                elements = a = new long[] { _1, _2 };
            }

            return a;
        }
    }

    /**
     * A {@code LongTuple} containing exactly three {@code long} elements.
     * <p>
     * Components are the public final fields {@code _1}, {@code _2}, and {@code _3}. In addition to
     * inherited {@link LongTuple} operations, this type provides element-unpacking
     * {@link #accept(Throwables.LongTriConsumer)}, {@link #map(Throwables.LongTriFunction)}, and
     * {@link #filter(Throwables.LongTriPredicate)} helpers that pass all three values as primitives
     * (distinct from the inherited whole-tuple methods on {@link LongTuple}).
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.LongTuple3 triple = LongTuple.of(1L, 2L, 3L);
     * triple.accept((a, b, c) -> System.out.println("Sum: " + (a + b + c)));
     * long product = triple.map((a, b, c) -> a * b * c);
     * }</pre>
     */
    public static final class LongTuple3 extends LongTuple<LongTuple3> {

        /** The first long value in this tuple. */
        public final long _1;
        /** The second long value in this tuple. */
        public final long _2;
        /** The third long value in this tuple. */
        public final long _3;

        /**
         * Creates a tuple with all elements set to {@code 0}.
         */
        LongTuple3() {
            this(0, 0, 0);
        }

        /**
         * Creates a tuple with the specified values.
         *
         * @param _1 the first long value
         * @param _2 the second long value
         * @param _3 the third long value
         */
        LongTuple3(final long _1, final long _2, final long _3) {
            this._1 = _1;
            this._2 = _2;
            this._3 = _3;
        }

        /**
         * Returns the number of elements in this tuple, which is always 3.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple3 t = LongTuple.of(1L, 2L, 3L);
         * int n = t.arity();   // returns 3
         *
         * LongTuple.LongTuple3 all = LongTuple.of(-1L, 0L, 1L);
         * int na = all.arity();   // returns 3
         * }</pre>
         *
         * @return 3
         */
        @Override
        public int arity() {
            return 3;
        }

        /**
         * Returns the minimum value among the three elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple3 t = LongTuple.of(3L, 1L, 2L);
         * long mn = t.min();   // returns 1L
         *
         * LongTuple.LongTuple3 neg = LongTuple.of(-9L, 0L, 5L);
         * long mnN = neg.min();   // returns -9L
         *
         * LongTuple.LongTuple3 dup = LongTuple.of(4L, 4L, 4L);
         * long mnD = dup.min();   // returns 4L (all same)
         *
         * LongTuple.LongTuple3 boundary = LongTuple.of(Long.MIN_VALUE, 0L, Long.MAX_VALUE);
         * long mnB = boundary.min();   // returns Long.MIN_VALUE
         * }</pre>
         *
         * @return the smallest of _1, _2, and _3
         */
        @Override
        public long min() {
            return Math.min(Math.min(_1, _2), _3);
        }

        /**
         * Returns the maximum value among the three elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple3 t = LongTuple.of(3L, 1L, 2L);
         * long mx = t.max();   // returns 3L
         *
         * LongTuple.LongTuple3 neg = LongTuple.of(-9L, 0L, 5L);
         * long mxN = neg.max();   // returns 5L
         *
         * LongTuple.LongTuple3 dup = LongTuple.of(4L, 4L, 4L);
         * long mxD = dup.max();   // returns 4L (all same)
         *
         * LongTuple.LongTuple3 boundary = LongTuple.of(Long.MIN_VALUE, 0L, Long.MAX_VALUE);
         * long mxB = boundary.max();   // returns Long.MAX_VALUE
         * }</pre>
         *
         * @return the largest of _1, _2, and _3
         */
        @Override
        public long max() {
            return Math.max(Math.max(_1, _2), _3);
        }

        /**
         * Returns the sum of all three elements.
         * Addition uses standard 64-bit two's-complement arithmetic and wraps silently on overflow.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple3 t = LongTuple.of(1L, 2L, 3L);
         * long s = t.sum();   // returns 6L
         *
         * LongTuple.LongTuple3 cancel = LongTuple.of(-1L, 0L, 1L);
         * long sc = cancel.sum();   // returns 0L
         *
         * // overflow wraps silently (no exception)
         * LongTuple.LongTuple3 overflow = LongTuple.of(Long.MAX_VALUE, Long.MAX_VALUE, 2L);
         * long so = overflow.sum();   // returns 0L (two's-complement wrap-around)
         *
         * LongTuple.LongTuple3 neg = LongTuple.of(-1L, -2L, -3L);
         * long sn = neg.sum();   // returns -6L
         * }</pre>
         *
         * @return _1 + _2 + _3 as a long
         */
        @Override
        public long sum() {
            return _1 + _2 + _3;
        }

        /**
         * Returns the average of all three elements.
         * <p>
         * The result can differ from the correctly rounded mean only when the total exceeds 2<sup>53</sup> in
         * magnitude and no running left-to-right sum overflows {@code long}; see {@link LongTuple#average()}.
         * </p>
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple3 t = LongTuple.of(1L, 2L, 3L);
         * t.average();   // returns OptionalDouble.of(2.0)
         *
         * LongTuple.LongTuple3 cancel = LongTuple.of(-1L, 0L, 1L);
         * cancel.average();   // returns OptionalDouble.of(0.0)
         *
         * LongTuple.LongTuple3 same = LongTuple.of(6L, 6L, 6L);
         * same.average();   // returns OptionalDouble.of(6.0)
         *
         * LongTuple.LongTuple3 negTri = LongTuple.of(-3L, -6L, -9L);
         * negTri.average();   // returns OptionalDouble.of(-6.0)
         * }</pre>
         *
         * @return the arithmetic mean of the three values in an {@code OptionalDouble}, computed without
         *         overflowing intermediate {@code long} addition
         */
        @Override
        public OptionalDouble average() {
            // Bitwise signed-overflow checks use N.average's left-to-right prefix-overflow boundary without throwing ArithmeticException.
            final long s2 = _1 + _2;
            final long s3 = s2 + _3;

            if ((((_1 ^ s2) & (_2 ^ s2)) | ((s2 ^ s3) & (_3 ^ s3))) < 0) {
                // Rare overflow path: N.average keeps the exact 128-bit total and rounds the mean once (abacus-common 8.3.5+);
                // a per-element quotient/remainder decomposition would round twice and can be several ulps off.
                return OptionalDouble.of(N.average(_1, _2, _3));
            }

            return OptionalDouble.of(s3 / 3d);
        }

        /**
         * Returns the statistical median of this triple as a {@code double}.
         * <p>
         * With three elements the middle value when sorted is both the lower median and the
         * statistical median; the return type is still {@code double} for API consistency with
         * even-arity tuples. Widening a {@code long} with magnitude above {@code 2^53} to
         * {@code double} can lose low-order bits; use {@link #lowerMedian()} when exact
         * {@code long} precision is required.
         * </p>
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(1L, 2L, 3L).median();    // 2.0
         * LongTuple.of(3L, 1L, 2L).median();    // 2.0
         * LongTuple.of(-5L, -10L, 0L).median(); // -5.0
         * }</pre>
         *
         * @return the middle value when sorted, as a {@code double}
         * @see #lowerMedian()
         */
        @Override
        public double median() {
            return N.median(_1, _2, _3);
        }

        /**
         * Returns the lower median of this triple: the middle signed value when the three elements
         * are ordered by signed numeric value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple3 t = LongTuple.of(3L, 1L, 2L);
         * long med = t.lowerMedian();   // returns 2L (middle of sorted [1, 2, 3])
         *
         * LongTuple.LongTuple3 neg = LongTuple.of(-9L, 0L, 5L);
         * long medN = neg.lowerMedian();   // returns 0L (middle of sorted [-9, 0, 5])
         *
         * LongTuple.LongTuple3 dup = LongTuple.of(7L, 7L, 7L);
         * long medD = dup.lowerMedian();   // returns 7L (all same)
         *
         * LongTuple.LongTuple3 sorted = LongTuple.of(1L, 2L, 3L);
         * long medS = sorted.lowerMedian();   // returns 2L
         * }</pre>
         *
         * @return the middle long value when the three elements are sorted
         * @see #median()
         */
        @Override
        public long lowerMedian() {
            return N.median(_1, _2, _3);
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple3 t = LongTuple.of(1L, 2L, 3L);
         * LongTuple.LongTuple3 rev = t.reversed();   // rev._1==3L, rev._2==2L, rev._3==1L
         *
         * // reversed tuple is a distinct object
         * LongTuple.LongTuple3 orig = LongTuple.of(10L, 20L, 30L);
         * LongTuple.LongTuple3 r = orig.reversed();   // r != orig
         *
         * LongTuple.LongTuple3 dup = LongTuple.of(5L, 5L, 5L);
         * LongTuple.LongTuple3 rd = dup.reversed();   // rd._1==5L, rd._2==5L, rd._3==5L
         *
         * LongTuple.LongTuple3 neg = LongTuple.of(-1L, 0L, 1L);
         * LongTuple.LongTuple3 rn = neg.reversed();   // rn._1==1L, rn._2==0L, rn._3==-1L
         * }</pre>
         *
         * @return a new LongTuple.LongTuple3 with values (_3, _2, _1)
         */
        @Override
        public LongTuple3 reversed() {
            return new LongTuple3(_3, _2, _1);
        }

        /**
         * Checks if any element equals the specified value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple3 t = LongTuple.of(1L, 2L, 3L);
         * boolean has1 = t.contains(1L);   // returns true
         * boolean has3 = t.contains(3L);   // returns true
         * boolean has4 = t.contains(4L);   // returns false
         *
         * LongTuple.LongTuple3 dup = LongTuple.of(5L, 5L, 5L);
         * boolean hasDup = dup.contains(5L);   // returns true
         * boolean noVal  = dup.contains(0L);   // returns false
         * }</pre>
         *
         * @param value the long value to search for
         * @return {@code true} if value equals _1, _2, or _3
         */
        @Override
        public boolean contains(final long value) {
            return _1 == value || _2 == value || _3 == value;
        }

        /**
         * Performs the given action for each element in order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple3 t = LongTuple.of(1L, 2L, 3L);
         * long[] acc = {0L};
         * t.forEach(v -> acc[0] += v);   // acc[0] == 6L after call
         *
         * LongTuple.LongTuple3 neg = LongTuple.of(-1L, -2L, -3L);
         * long[] sum = {0L};
         * neg.forEach(v -> sum[0] += v);   // sum[0] == -6L after call
         * }</pre>
         *
         * @param <E> the type of exception that may be thrown by the action
         * @param action the action to be performed for each element, must not be {@code null}
         * @throws IllegalArgumentException if {@code action} is {@code null}
         * @throws E if {@code action} throws while processing an element of this tuple
         */
        @Override
        public <E extends Exception> void forEach(final Throwables.LongConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1);
            action.accept(_2);
            action.accept(_3);
        }

        /**
         * Invokes {@code action} once with all three elements ({@code _1}, {@code _2}, {@code _3}).
         * <p>
         * Element-unpacking overload for triples. Distinct from
         * {@link #accept(Throwables.Consumer)} (whole tuple) and
         * {@link #forEach(Throwables.LongConsumer)} (one call per element).
         * </p>
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple3 triple = LongTuple.of(1L, 2L, 3L);
         * long[] result = {0L};
         * triple.accept((a, b, c) -> result[0] = a + b + c);   // result[0] == 6L
         *
         * LongTuple.LongTuple3 coords = LongTuple.of(2L, 3L, 4L);
         * long[] vol = {0L};
         * coords.accept((l, w, h) -> vol[0] = l * w * h);   // vol[0] == 24L
         *
         * // negative values
         * LongTuple.LongTuple3 neg = LongTuple.of(-1L, -2L, -3L);
         * long[] negOut = {0L};
         * neg.accept((a, b, c) -> negOut[0] = a + b + c);   // negOut[0] == -6L
         *
         * // duplicate values
         * LongTuple.LongTuple3 dup = LongTuple.of(5L, 5L, 5L);
         * long[] dupOut = {0L};
         * dup.accept((a, b, c) -> dupOut[0] = a + b + c);   // dupOut[0] == 15L
         * }</pre>
         *
         * @param <E> the type of exception that may be thrown by the action
         * @param action the tri-consumer to apply to all three elements, must not be {@code null}
         * @throws IllegalArgumentException if {@code action} is {@code null}
         * @throws E if {@code action} throws when invoked with this tuple's elements
         * @see #forEach(Throwables.LongConsumer)
         * @see #map(Throwables.LongTriFunction)
         * @see #accept(Throwables.Consumer)
         */
        public <E extends Exception> void accept(final Throwables.LongTriConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1, _2, _3);
        }

        /**
         * Applies {@code mapper} to all three elements ({@code _1}, {@code _2}, {@code _3}) and returns the result.
         * <p>
         * Element-unpacking overload for triples. Distinct from
         * {@link #map(Throwables.Function)}, which receives this tuple object as a single argument.
         * </p>
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple3 triple = LongTuple.of(2L, 3L, 4L);
         * Long volume = triple.map((l, w, h) -> l * w * h);   // returns 24L
         *
         * LongTuple.LongTuple3 values = LongTuple.of(1L, 2L, 3L);
         * Double avg = values.map((a, b, c) -> (a + b + c) / 3.0);   // returns 2.0
         *
         * // negative operands
         * LongTuple.LongTuple3 neg = LongTuple.of(-1L, -2L, -3L);
         * Long negSum = neg.map((a, b, c) -> a + b + c);   // returns -6L
         *
         * // mapper may return null
         * LongTuple.LongTuple3 zero = LongTuple.of(0L, 0L, 0L);
         * String nullResult = zero.map((a, b, c) -> a == 0 && b == 0 && c == 0 ? null : "non-zero");   // returns null
         * }</pre>
         *
         * @param <U> the type of the result value
         * @param <E> the type of exception that may be thrown by the mapper
         * @param mapper the tri-function to apply to all three elements, must not be {@code null}
         * @return the result of applying the tri-function to all three elements (may be {@code null})
         * @throws IllegalArgumentException if {@code mapper} is {@code null}
         * @throws E if {@code mapper} throws when applied to this tuple's elements
         * @see #accept(Throwables.LongTriConsumer)
         * @see #filter(Throwables.LongTriPredicate)
         * @see #map(Throwables.Function)
         */
        @MayReturnNull
        public <U, E extends Exception> U map(final Throwables.LongTriFunction<? extends U, E> mapper) throws IllegalArgumentException, E {
            N.checkArgNotNull(mapper, cs.mapper);

            return mapper.apply(_1, _2, _3);
        }

        /**
         * Returns an {@link Optional} containing this triple if {@code predicate} holds for
         * ({@code _1}, {@code _2}, {@code _3}); otherwise {@link Optional#empty()}.
         * <p>
         * Element-unpacking overload for triples. Distinct from
         * {@link #filter(Throwables.Predicate)}, which tests the tuple object as a whole.
         * </p>
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple3 triple = LongTuple.of(1L, 2L, 3L);
         * Optional<LongTuple.LongTuple3> present = triple.filter((a, b, c) -> a < b && b < c);   // Optional containing the tuple
         *
         * LongTuple.LongTuple3 descending = LongTuple.of(5L, 4L, 3L);
         * Optional<LongTuple.LongTuple3> empty = descending.filter((a, b, c) -> a < b && b < c);   // empty Optional
         *
         * // negative values: all negative, sum < 0 is true
         * LongTuple.LongTuple3 neg = LongTuple.of(-3L, -2L, -1L);
         * Optional<LongTuple.LongTuple3> negPresent = neg.filter((a, b, c) -> a + b + c < 0);   // Optional containing the tuple
         *
         * // duplicate values: a == b == c is true only when all same
         * LongTuple.LongTuple3 dup = LongTuple.of(7L, 7L, 7L);
         * Optional<LongTuple.LongTuple3> dupPresent = dup.filter((a, b, c) -> a == b && b == c);   // Optional containing the tuple
         * }</pre>
         *
         * @param <E> the type of exception that may be thrown by the predicate
         * @param predicate the tri-predicate to test all three elements, must not be {@code null}
         * @return an Optional containing this tuple if the predicate returns {@code true}, empty Optional otherwise
         * @throws IllegalArgumentException if {@code predicate} is {@code null}
         * @throws E if {@code predicate} throws when testing this tuple's elements
         * @see #accept(Throwables.LongTriConsumer)
         * @see #map(Throwables.LongTriFunction)
         * @see #filter(Throwables.Predicate)
         */
        public <E extends Exception> Optional<LongTuple3> filter(final Throwables.LongTriPredicate<E> predicate) throws IllegalArgumentException, E {
            N.checkArgNotNull(predicate, cs.predicate);

            return predicate.test(_1, _2, _3) ? Optional.of(this) : Optional.empty();
        }

        /**
         * Returns a hash code value for this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple3 a = LongTuple.of(1L, 2L, 3L);
         * LongTuple.LongTuple3 b = LongTuple.of(1L, 2L, 3L);
         * int ha = a.hashCode();   // == (31 * (31 * Long.hashCode(1L) + Long.hashCode(2L))) + Long.hashCode(3L)
         * int hb = b.hashCode();   // == ha (equal tuples have equal hash codes)
         *
         * // order matters: (1, 2, 3) and (3, 2, 1) have different hash codes
         * LongTuple.LongTuple3 c = LongTuple.of(3L, 2L, 1L);
         * int hc = c.hashCode();   // != ha
         *
         * LongTuple.LongTuple3 neg = LongTuple.of(-1L, 0L, 1L);
         * int hn = neg.hashCode();   // consistent with equals
         * }</pre>
         *
         * @return a content-based hash code consistent with {@link #equals(Object)}
         */
        @Override
        public int hashCode() {
            return (31 * (31 * Long.hashCode(_1) + Long.hashCode(_2))) + Long.hashCode(_3);
        }

        /**
         * Compares this tuple to the specified object for equality.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple3 a = LongTuple.of(1L, 2L, 3L);
         * LongTuple.LongTuple3 b = LongTuple.of(1L, 2L, 3L);
         * boolean eq = a.equals(b);   // returns true
         *
         * // order matters
         * LongTuple.LongTuple3 c = LongTuple.of(3L, 2L, 1L);
         * boolean ne = a.equals(c);   // returns false
         *
         * boolean nul = a.equals(null);   // returns false
         *
         * boolean self = a.equals(a);   // returns true (same reference)
         * }</pre>
         *
         * @param obj the object to compare with
         * @return {@code true} if the object is a LongTuple.LongTuple3 with the same elements in the same order, {@code false} otherwise
         */
        @Override
        public boolean equals(final Object obj) {
            if (this == obj) {
                return true;
            } else if (!(obj instanceof final LongTuple3 other)) {
                return false;
            } else {
                return _1 == other._1 && _2 == other._2 && _3 == other._3;
            }
        }

        /**
         * Returns a string representation of this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple3 t = LongTuple.of(1L, 2L, 3L);
         * String s = t.toString();   // returns "(1, 2, 3)"
         *
         * LongTuple.LongTuple3 neg = LongTuple.of(-1L, 0L, 1L);
         * String sn = neg.toString();   // returns "(-1, 0, 1)"
         *
         * LongTuple.LongTuple3 dup = LongTuple.of(5L, 5L, 5L);
         * String sd = dup.toString();   // returns "(5, 5, 5)"
         *
         * LongTuple.LongTuple3 boundary = LongTuple.of(Long.MIN_VALUE, 0L, Long.MAX_VALUE);
         * String sb = boundary.toString();   // returns "(-9223372036854775808, 0, 9223372036854775807)"
         * }</pre>
         *
         * @return a string in the format "(_1, _2, _3)"
         */
        @Override
        public String toString() {
            return "(" + _1 + ", " + _2 + ", " + _3 + ")";
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public long[] toArray() {
            return new long[] { _1, _2, _3 };
        }

        /**
         * Returns the internal array of long elements.
         * The array is lazily initialized on first access.
         * <p><b>&#9888;&#65039; Warning:</b> The returned array is the internal representation of this tuple.
         * Modifying the returned array will compromise the immutability of this tuple.
         * Use {@link #toArray()} instead if you need an array that can be safely modified.
         * </p>
         *
         * @return the internal array of long elements
         */
        @Override
        long[] elements() {
            long[] a = elements;

            if (a == null) {
                elements = a = new long[] { _1, _2, _3 };
            }

            return a;
        }
    }

    /**
     * A {@code LongTuple} containing exactly four {@code long} elements.
     * <p>
     * Components are public final fields {@code _1}…{@code _4}. Unlike arity 2–3, this type does not
     * add element-unpacking {@code accept}/{@code map}/{@code filter} overloads; use
     * {@link #forEach(Throwables.LongConsumer)}, {@link #stream()}, or the inherited whole-tuple
     * helpers on {@link LongTuple}.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.LongTuple4 quad = LongTuple.of(1L, 2L, 3L, 4L);
     * long sum = quad.sum();                            // 10L
     * long min = quad.min();                            // 1L
     * LongTuple.LongTuple4 reversed = quad.reversed();   // (4, 3, 2, 1)
     * }</pre>
     */
    public static final class LongTuple4 extends LongTuple<LongTuple4> {

        /** The first long value in this tuple. */
        public final long _1;
        /** The second long value in this tuple. */
        public final long _2;
        /** The third long value in this tuple. */
        public final long _3;
        /** The fourth long value in this tuple. */
        public final long _4;

        /**
         * Creates a tuple with all elements set to {@code 0}.
         */
        LongTuple4() {
            this(0, 0, 0, 0);
        }

        /**
         * Creates a tuple with the specified values.
         *
         * @param _1 the first long value
         * @param _2 the second long value
         * @param _3 the third long value
         * @param _4 the fourth long value
         */
        LongTuple4(final long _1, final long _2, final long _3, final long _4) {
            this._1 = _1;
            this._2 = _2;
            this._3 = _3;
            this._4 = _4;
        }

        /**
         * Returns the number of elements in this tuple, which is always 4.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple4 t = LongTuple.of(10L, 20L, 30L, 40L);
         * int n = t.arity();   // 4
         *
         * LongTuple.LongTuple4 neg = LongTuple.of(-1L, -2L, -3L, -4L);
         * int n2 = neg.arity();   // 4
         * }</pre>
         *
         * @return 4
         */
        @Override
        public int arity() {
            return 4;
        }

        /**
         * Returns the minimum value among the four elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple4 t = LongTuple.of(3L, 1L, 4L, 2L);
         * long min = t.min();   // 1
         *
         * LongTuple.LongTuple4 neg = LongTuple.of(-5L, -3L, -10L, -1L);
         * long minNeg = neg.min();   // -10
         *
         * LongTuple.LongTuple4 mixed = LongTuple.of(Long.MIN_VALUE, 0L, Long.MAX_VALUE, 1L);
         * long minBound = mixed.min();   // Long.MIN_VALUE
         *
         * LongTuple.LongTuple4 dup = LongTuple.of(7L, 7L, 7L, 7L);
         * long minDup = dup.min();   // 7
         * }</pre>
         *
         * @return the smallest of _1, _2, _3, and _4
         */
        @Override
        public long min() {
            return Math.min(Math.min(_1, _2), Math.min(_3, _4));
        }

        /**
         * Returns the maximum value among the four elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple4 t = LongTuple.of(3L, 1L, 4L, 2L);
         * long max = t.max();   // 4
         *
         * LongTuple.LongTuple4 neg = LongTuple.of(-5L, -3L, -10L, -1L);
         * long maxNeg = neg.max();   // -1
         *
         * LongTuple.LongTuple4 mixed = LongTuple.of(Long.MIN_VALUE, 0L, Long.MAX_VALUE, 1L);
         * long maxBound = mixed.max();   // Long.MAX_VALUE
         *
         * LongTuple.LongTuple4 dup = LongTuple.of(7L, 7L, 7L, 7L);
         * long maxDup = dup.max();   // 7
         * }</pre>
         *
         * @return the largest of _1, _2, _3, and _4
         */
        @Override
        public long max() {
            return Math.max(Math.max(_1, _2), Math.max(_3, _4));
        }

        /**
         * Returns the sum of all four elements.
         * Addition uses standard 64-bit two's-complement arithmetic and wraps silently on overflow.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple4 t = LongTuple.of(1L, 2L, 3L, 4L);
         * long sum = t.sum();   // 10
         *
         * LongTuple.LongTuple4 neg = LongTuple.of(-1L, -2L, -3L, -4L);
         * long sumNeg = neg.sum();   // -10
         *
         * // Sum wraps silently on overflow - no exception is thrown
         * LongTuple.LongTuple4 overflow = LongTuple.of(Long.MAX_VALUE, Long.MAX_VALUE, 0L, 0L);
         * long wrapped = overflow.sum();   // -2  (two's-complement wrap-around)
         *
         * LongTuple.LongTuple4 zeros = LongTuple.of(0L, 0L, 0L, 0L);
         * long zeroSum = zeros.sum();   // 0
         * }</pre>
         *
         * @return _1 + _2 + _3 + _4 as a long
         */
        @Override
        public long sum() {
            return _1 + _2 + _3 + _4;
        }

        /**
         * Returns the average of all four elements.
         * <p>
         * Because the arity is a power of two, the result is the correctly rounded mean, even when the total
         * exceeds 2<sup>53</sup> in magnitude or a running left-to-right sum overflows {@code long}; see
         * {@link LongTuple#average()}.
         * </p>
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple4 t = LongTuple.of(1L, 2L, 3L, 4L);
         * t.average();   // returns OptionalDouble.of(2.5)
         *
         * LongTuple.LongTuple4 neg = LongTuple.of(-3L, -1L, 0L, 2L);
         * neg.average();   // returns OptionalDouble.of(-0.5)
         *
         * LongTuple.LongTuple4 zeros = LongTuple.of(0L, 0L, 0L, 0L);
         * zeros.average();   // returns OptionalDouble.of(0.0)
         *
         * LongTuple.LongTuple4 dup = LongTuple.of(6L, 6L, 6L, 6L);
         * dup.average();   // returns OptionalDouble.of(6.0)
         * }</pre>
         *
         * @return the arithmetic mean of the four values in an {@code OptionalDouble}, computed without
         *         overflowing intermediate {@code long} addition
         */
        @Override
        public OptionalDouble average() {
            // Track left-to-right signed overflow in the sign bit of ovf (N.average's exact-path boundary) without exceptions or array allocation.
            long sum = _1 + _2;
            long ovf = (_1 ^ sum) & (_2 ^ sum);
            long next;
            next = sum + _3;
            ovf |= (sum ^ next) & (_3 ^ next);
            sum = next;
            next = sum + _4;
            ovf |= (sum ^ next) & (_4 ^ next);
            sum = next;

            if (ovf < 0) {
                // Rare overflow path: N.average keeps the exact 128-bit total and rounds the mean once (abacus-common 8.3.5+);
                // a per-element quotient/remainder decomposition would round twice and can be several ulps off.
                return OptionalDouble.of(N.average(_1, _2, _3, _4));
            }

            return OptionalDouble.of(sum / 4d);
        }

        /**
         * Returns the statistical median of this quadruple: the arithmetic mean of the two middle
         * elements when sorted, as a {@code double}, computed without intermediate {@code long}
         * overflow and rounded once. Note that means with magnitude above {@code 2^53} cannot be
         * represented with unit precision in {@code double}; use {@link #lowerMedian()} when exact
         * {@code long} selection is required.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(1L, 2L, 3L, 4L).median();     // 2.5
         * LongTuple.of(4L, 1L, 3L, 2L).median();     // 2.5
         * LongTuple.of(-2L, -1L, 1L, 2L).median();   // 0.0
         * }</pre>
         *
         * @return the mean of the two middle values as a {@code double}, correctly rounded
         * @see #lowerMedian()
         */
        @Override
        public double median() {
            // 4-element sorting network: drop min(lo1, lo2) and max(hi1, hi2) to isolate the two middle values.
            final long lo1 = Math.min(_1, _2);
            final long hi1 = Math.max(_1, _2);
            final long lo2 = Math.min(_3, _4);
            final long hi2 = Math.max(_3, _4);

            return medianOf(Math.max(lo1, lo2), Math.min(hi1, hi2));
        }

        /**
         * Returns the lower median of this quadruple: the lower of the two middle signed values
         * when sorted.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(1L, 2L, 3L, 4L).lowerMedian();     // 2L
         * LongTuple.of(4L, 1L, 3L, 2L).lowerMedian();     // 2L
         * LongTuple.of(-2L, -1L, 1L, 2L).lowerMedian();   // -1L
         * }</pre>
         *
         * @return the lower of the two middle long values when sorted
         * @see #median()
         */
        @Override
        public long lowerMedian() {
            // 4-element sorting network: lower middle is min(max(lo1, lo2), min(hi1, hi2)).
            final long lo1 = Math.min(_1, _2);
            final long hi1 = Math.max(_1, _2);
            final long lo2 = Math.min(_3, _4);
            final long hi2 = Math.max(_3, _4);

            return Math.min(Math.max(lo1, lo2), Math.min(hi1, hi2));
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple4 t = LongTuple.of(1L, 2L, 3L, 4L);
         * LongTuple.LongTuple4 rev = t.reversed();
         * // rev._1==4, rev._2==3, rev._3==2, rev._4==1
         * // rev.toString() returns "(4, 3, 2, 1)"
         *
         * LongTuple.LongTuple4 neg = LongTuple.of(-4L, -3L, -2L, -1L);
         * LongTuple.LongTuple4 revNeg = neg.reversed();
         * // revNeg.toString() returns "(-1, -2, -3, -4)"
         *
         * // Reversing a uniform tuple yields the same values
         * LongTuple.LongTuple4 dup = LongTuple.of(7L, 7L, 7L, 7L);
         * LongTuple.LongTuple4 revDup = dup.reversed();
         * // revDup.toString() returns "(7, 7, 7, 7)"
         *
         * // reversed() returns a new instance, original is unchanged
         * LongTuple.LongTuple4 orig = LongTuple.of(10L, 20L, 30L, 40L);
         * LongTuple.LongTuple4 reversed = orig.reversed();
         * boolean notSame = orig != reversed; // true
         * }</pre>
         *
         * @return a new LongTuple.LongTuple4 with values (_4, _3, _2, _1)
         */
        @Override
        public LongTuple4 reversed() {
            return new LongTuple4(_4, _3, _2, _1);
        }

        /**
         * Checks if any element equals the specified value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple4 t = LongTuple.of(1L, 2L, 3L, 4L);
         * boolean has3 = t.contains(3L);   // true
         * boolean has9 = t.contains(9L);   // false
         *
         * // Negative values
         * LongTuple.LongTuple4 neg = LongTuple.of(-4L, -3L, -2L, -1L);
         * boolean hasNeg3 = neg.contains(-3L);   // true
         * boolean hasZero = neg.contains(0L);    // false
         *
         * // Boundary values
         * LongTuple.LongTuple4 bounds = LongTuple.of(Long.MIN_VALUE, 0L, Long.MAX_VALUE, 1L);
         * boolean hasMin = bounds.contains(Long.MIN_VALUE);   // true
         * boolean hasMax = bounds.contains(Long.MAX_VALUE);   // true
         * }</pre>
         *
         * @param value the long value to search for
         * @return {@code true} if value equals any of the four elements
         */
        @Override
        public boolean contains(final long value) {
            return _1 == value || _2 == value || _3 == value || _4 == value;
        }

        /**
         * Performs the given action for each element in order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple4 t = LongTuple.of(10L, 20L, 30L, 40L);
         * long[] collected = new long[4];
         * int[] idx = {0};
         * t.forEach(v -> collected[idx[0]++] = v);
         * // collected == [10, 20, 30, 40]
         *
         * // Negative values visited in order
         * LongTuple.LongTuple4 neg = LongTuple.of(-4L, -3L, -2L, -1L);
         * java.util.concurrent.atomic.AtomicLong sum = new java.util.concurrent.atomic.AtomicLong();
         * neg.forEach(sum::addAndGet);  // sum.get() == -10
         *
         * // Passing null throws IllegalArgumentException
         * LongTuple.LongTuple4 t2 = LongTuple.of(1L, 2L, 3L, 4L);
         * // t2.forEach(null);   // throws IllegalArgumentException
         * }</pre>
         *
         * @param <E> the type of exception that may be thrown by the action
         * @param action the action to be performed for each element, must not be {@code null}
         * @throws IllegalArgumentException if {@code action} is {@code null}
         * @throws E if {@code action} throws while processing an element of this tuple
         */
        @Override
        public <E extends Exception> void forEach(final Throwables.LongConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1);
            action.accept(_2);
            action.accept(_3);
            action.accept(_4);
        }

        /**
         * Returns a content-based hash code value for this tuple, consistent with {@link #equals(Object)}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple4 t1 = LongTuple.of(1L, 2L, 3L, 4L);
         * LongTuple.LongTuple4 t2 = LongTuple.of(1L, 2L, 3L, 4L);
         * boolean sameHash = t1.hashCode() == t2.hashCode(); // true (equal tuples have same hash)
         *
         * LongTuple.LongTuple4 t3 = LongTuple.of(4L, 3L, 2L, 1L);
         * boolean diffHash = t1.hashCode() != t3.hashCode(); // true (different element order)
         * }</pre>
         *
         * @return a hash code based on all four elements
         */
        @Override
        public int hashCode() {
            return (31 * (31 * (31 * Long.hashCode(_1) + Long.hashCode(_2)) + Long.hashCode(_3))) + Long.hashCode(_4);
        }

        /**
         * Compares this tuple to another object for equality.
         * Two tuples are equal if they are both LongTuple.LongTuple4 instances
         * and all corresponding elements are equal.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple4 t1 = LongTuple.of(1L, 2L, 3L, 4L);
         * LongTuple.LongTuple4 t2 = LongTuple.of(1L, 2L, 3L, 4L);
         * boolean eq = t1.equals(t2);   // true
         *
         * LongTuple.LongTuple4 t3 = LongTuple.of(4L, 3L, 2L, 1L);
         * boolean neq = t1.equals(t3);   // false (different order)
         *
         * // Different arity - never equal
         * LongTuple.LongTuple3 shorter = LongTuple.of(1L, 2L, 3L);
         * boolean diffArity = t1.equals(shorter);   // false
         *
         * boolean notNull = t1.equals(null);   // false
         * }</pre>
         *
         * @param obj the object to compare with
         * @return {@code true} if obj is a LongTuple.LongTuple4 with equal elements, {@code false} otherwise
         */
        @Override
        public boolean equals(final Object obj) {
            if (this == obj) {
                return true;
            } else if (!(obj instanceof final LongTuple4 other)) {
                return false;
            } else {
                return _1 == other._1 && _2 == other._2 && _3 == other._3 && _4 == other._4;
            }
        }

        /**
         * Returns a string representation of this tuple.
         * The format is (_1, _2, _3, _4) where each element is displayed in order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple4 t = LongTuple.of(1L, 2L, 3L, 4L);
         * String s = t.toString();   // "(1, 2, 3, 4)"
         *
         * LongTuple.LongTuple4 neg = LongTuple.of(-4L, -3L, -2L, -1L);
         * String sNeg = neg.toString();   // "(-4, -3, -2, -1)"
         *
         * LongTuple.LongTuple4 zeros = LongTuple.of(0L, 0L, 0L, 0L);
         * String sZero = zeros.toString();   // "(0, 0, 0, 0)"
         *
         * LongTuple.LongTuple4 mixed = LongTuple.of(Long.MIN_VALUE, -1L, 0L, Long.MAX_VALUE);
         * String sMixed = mixed.toString();   // "(-9223372036854775808, -1, 0, 9223372036854775807)"
         * }</pre>
         *
         * @return a string representation in the format "(_1, _2, _3, _4)"
         */
        @Override
        public String toString() {
            return "(" + _1 + ", " + _2 + ", " + _3 + ", " + _4 + ")";
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public long[] toArray() {
            return new long[] { _1, _2, _3, _4 };
        }

        /**
         * Returns the internal array of long elements.
         * The array is lazily initialized on first access.
         * <p><b>&#9888;&#65039; Warning:</b> The returned array is the internal representation of this tuple.
         * Modifying the returned array will compromise the immutability of this tuple.
         * Use {@link #toArray()} instead if you need an array that can be safely modified.
         * </p>
         *
         * @return the internal array of long elements
         */
        @Override
        long[] elements() {
            long[] a = elements;

            if (a == null) {
                elements = a = new long[] { _1, _2, _3, _4 };
            }

            return a;
        }
    }

    /**
     * A {@code LongTuple} containing exactly five {@code long} elements.
     * <p>
     * Provides direct access to elements through public final fields {@code _1} through {@code _5}.
     * Unlike arity 2–3, this type does not add element-unpacking {@code accept}/{@code map}/{@code filter} overloads;
     * use {@link #forEach(Throwables.LongConsumer)}, {@link #stream()}, or the inherited whole-tuple
     * helpers on {@link LongTuple}.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.LongTuple5 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L);
     * tuple.average();                                 // returns OptionalDouble.of(3.0)
     * long median = tuple.lowerMedian();                      // 3
     * LongTuple.LongTuple5 reversed = tuple.reversed();   // (5, 4, 3, 2, 1)
     * }</pre>
     *
     */
    public static final class LongTuple5 extends LongTuple<LongTuple5> {

        /** The first long value in this tuple. */
        public final long _1;
        /** The second long value in this tuple. */
        public final long _2;
        /** The third long value in this tuple. */
        public final long _3;
        /** The fourth long value in this tuple. */
        public final long _4;
        /** The fifth long value in this tuple. */
        public final long _5;

        /**
         * Creates a tuple with all elements set to {@code 0}.
         */
        LongTuple5() {
            this(0, 0, 0, 0, 0);
        }

        /**
         * Creates a tuple with the specified values.
         *
         * @param _1 the first long value
         * @param _2 the second long value
         * @param _3 the third long value
         * @param _4 the fourth long value
         * @param _5 the fifth long value
         */
        LongTuple5(final long _1, final long _2, final long _3, final long _4, final long _5) {
            this._1 = _1;
            this._2 = _2;
            this._3 = _3;
            this._4 = _4;
            this._5 = _5;
        }

        /**
         * Returns the number of elements in this tuple, which is always 5.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple5 t = LongTuple.of(10L, 20L, 30L, 40L, 50L);
         * int n = t.arity();   // 5
         *
         * LongTuple.LongTuple5 neg = LongTuple.of(-1L, -2L, -3L, -4L, -5L);
         * int n2 = neg.arity();   // 5
         * }</pre>
         *
         * @return 5
         */
        @Override
        public int arity() {
            return 5;
        }

        /**
         * Returns the minimum value among the five elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple5 t = LongTuple.of(3L, 1L, 4L, 1L, 5L);
         * long min = t.min();   // 1
         *
         * LongTuple.LongTuple5 neg = LongTuple.of(-5L, -3L, -10L, -1L, -7L);
         * long minNeg = neg.min();   // -10
         *
         * LongTuple.LongTuple5 bounds = LongTuple.of(Long.MIN_VALUE, 0L, 1L, 2L, Long.MAX_VALUE);
         * long minBound = bounds.min();   // Long.MIN_VALUE
         *
         * LongTuple.LongTuple5 dup = LongTuple.of(9L, 9L, 9L, 9L, 9L);
         * long minDup = dup.min();   // 9
         * }</pre>
         *
         * @return the smallest of _1, _2, _3, _4, and _5
         */
        @Override
        public long min() {
            return Math.min(Math.min(Math.min(_1, _2), Math.min(_3, _4)), _5);
        }

        /**
         * Returns the maximum value among the five elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple5 t = LongTuple.of(3L, 1L, 4L, 1L, 5L);
         * long max = t.max();   // 5
         *
         * LongTuple.LongTuple5 neg = LongTuple.of(-5L, -3L, -10L, -1L, -7L);
         * long maxNeg = neg.max();   // -1
         *
         * LongTuple.LongTuple5 bounds = LongTuple.of(Long.MIN_VALUE, 0L, 1L, 2L, Long.MAX_VALUE);
         * long maxBound = bounds.max();   // Long.MAX_VALUE
         *
         * LongTuple.LongTuple5 dup = LongTuple.of(9L, 9L, 9L, 9L, 9L);
         * long maxDup = dup.max();   // 9
         * }</pre>
         *
         * @return the largest of _1, _2, _3, _4, and _5
         */
        @Override
        public long max() {
            return Math.max(Math.max(Math.max(_1, _2), Math.max(_3, _4)), _5);
        }

        /**
         * Returns the sum of all five elements.
         * Addition uses standard 64-bit two's-complement arithmetic and wraps silently on overflow.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple5 t = LongTuple.of(1L, 2L, 3L, 4L, 5L);
         * long sum = t.sum();   // 15
         *
         * LongTuple.LongTuple5 neg = LongTuple.of(-1L, -2L, -3L, -4L, -5L);
         * long sumNeg = neg.sum();   // -15
         *
         * // Sum wraps silently on overflow - no exception is thrown
         * LongTuple.LongTuple5 overflow = LongTuple.of(Long.MAX_VALUE, Long.MAX_VALUE, 0L, 0L, 0L);
         * long wrapped = overflow.sum();   // -2  (two's-complement wrap-around)
         *
         * LongTuple.LongTuple5 zeros = LongTuple.of(0L, 0L, 0L, 0L, 0L);
         * long zeroSum = zeros.sum();   // 0
         * }</pre>
         *
         * @return _1 + _2 + _3 + _4 + _5 as a long
         */
        @Override
        public long sum() {
            return _1 + _2 + _3 + _4 + _5;
        }

        /**
         * Returns the average of all five elements.
         * <p>
         * The result can differ from the correctly rounded mean only when the total exceeds 2<sup>53</sup> in
         * magnitude and no running left-to-right sum overflows {@code long}; see {@link LongTuple#average()}.
         * </p>
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple5 t = LongTuple.of(1L, 2L, 3L, 4L, 5L);
         * t.average();   // returns OptionalDouble.of(3.0)
         *
         * LongTuple.LongTuple5 neg = LongTuple.of(-5L, -2L, 0L, 3L, 7L);
         * neg.average();   // returns OptionalDouble.of(0.6)
         *
         * LongTuple.LongTuple5 zeros = LongTuple.of(0L, 0L, 0L, 0L, 0L);
         * zeros.average();   // returns OptionalDouble.of(0.0)
         *
         * LongTuple.LongTuple5 dup = LongTuple.of(8L, 8L, 8L, 8L, 8L);
         * dup.average();   // returns OptionalDouble.of(8.0)
         * }</pre>
         *
         * @return the arithmetic mean of the five values in an {@code OptionalDouble}, computed without
         *         overflowing intermediate {@code long} addition
         */
        @Override
        public OptionalDouble average() {
            // Track left-to-right signed overflow in the sign bit of ovf (N.average's exact-path boundary) without exceptions or array allocation.
            long sum = _1 + _2;
            long ovf = (_1 ^ sum) & (_2 ^ sum);
            long next;
            next = sum + _3;
            ovf |= (sum ^ next) & (_3 ^ next);
            sum = next;
            next = sum + _4;
            ovf |= (sum ^ next) & (_4 ^ next);
            sum = next;
            next = sum + _5;
            ovf |= (sum ^ next) & (_5 ^ next);
            sum = next;

            if (ovf < 0) {
                // Rare overflow path: N.average keeps the exact 128-bit total and rounds the mean once (abacus-common 8.3.5+);
                // a per-element quotient/remainder decomposition would round twice and can be several ulps off.
                return OptionalDouble.of(N.average(_1, _2, _3, _4, _5));
            }

            return OptionalDouble.of(sum / 5d);
        }

        /**
         * Returns the statistical median of this quintuple as a {@code double}.
         * <p>
         * With five elements the middle value when sorted is both the lower median and the
         * statistical median. Widening a {@code long} with magnitude above {@code 2^53} to
         * {@code double} can lose low-order bits; use {@link #lowerMedian()} when exact
         * {@code long} precision is required.
         * </p>
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(1L, 2L, 3L, 4L, 5L).median();     // 3.0
         * LongTuple.of(5L, 1L, 4L, 2L, 3L).median();     // 3.0
         * LongTuple.of(-2L, -1L, 0L, 1L, 2L).median();   // 0.0
         * }</pre>
         *
         * @return the middle value when sorted, as a {@code double}
         * @see #lowerMedian()
         */
        @Override
        public double median() {
            return lowerMedian();
        }

        /**
         * Returns the lower median of this quintuple: the middle signed value when the five
         * elements are sorted.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(1L, 2L, 3L, 4L, 5L).lowerMedian();     // 3L
         * LongTuple.of(5L, 1L, 4L, 2L, 3L).lowerMedian();     // 3L
         * LongTuple.of(-2L, -1L, 0L, 1L, 2L).lowerMedian();   // 0L
         * }</pre>
         *
         * @return the middle long value when sorted
         * @see #median()
         */
        @Override
        public long lowerMedian() {
            // 6-comparison selection network for the median of 5 elements.
            final long a = Math.min(_1, _2);
            final long b = Math.max(_1, _2);
            final long c = Math.min(_3, _4);
            final long d = Math.max(_3, _4);

            if (a < c) {
                final long e = Math.min(b, _5);
                final long f = Math.max(b, _5);
                return e < c ? Math.min(c, f) : Math.min(e, d);
            } else {
                final long e = Math.min(d, _5);
                final long f = Math.max(d, _5);
                return e < a ? Math.min(a, f) : Math.min(e, b);
            }
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple5 t = LongTuple.of(1L, 2L, 3L, 4L, 5L);
         * LongTuple.LongTuple5 rev = t.reversed();
         * // rev.toString() returns "(5, 4, 3, 2, 1)"
         *
         * LongTuple.LongTuple5 neg = LongTuple.of(-5L, -4L, -3L, -2L, -1L);
         * LongTuple.LongTuple5 revNeg = neg.reversed();
         * // revNeg.toString() returns "(-1, -2, -3, -4, -5)"
         *
         * // Reversing a uniform tuple yields the same values
         * LongTuple.LongTuple5 dup = LongTuple.of(6L, 6L, 6L, 6L, 6L);
         * LongTuple.LongTuple5 revDup = dup.reversed();
         * // revDup.toString() returns "(6, 6, 6, 6, 6)"
         *
         * // reversed() returns a new instance, original is unchanged
         * LongTuple.LongTuple5 orig = LongTuple.of(10L, 20L, 30L, 40L, 50L);
         * LongTuple.LongTuple5 reversed = orig.reversed();
         * boolean notSame = orig != reversed; // true
         * }</pre>
         *
         * @return a new LongTuple.LongTuple5 with values (_5, _4, _3, _2, _1)
         */
        @Override
        public LongTuple5 reversed() {
            return new LongTuple5(_5, _4, _3, _2, _1);
        }

        /**
         * Checks if any element equals the specified value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple5 t = LongTuple.of(1L, 2L, 3L, 4L, 5L);
         * boolean has3 = t.contains(3L);   // true
         * boolean has9 = t.contains(9L);   // false
         *
         * // Negative values
         * LongTuple.LongTuple5 neg = LongTuple.of(-5L, -4L, -3L, -2L, -1L);
         * boolean hasNeg3 = neg.contains(-3L);   // true
         * boolean hasZero = neg.contains(0L);    // false
         *
         * // Duplicate elements - found if any match
         * LongTuple.LongTuple5 dup = LongTuple.of(7L, 7L, 7L, 7L, 7L);
         * boolean hasSeven = dup.contains(7L);   // true
         * boolean hasEight = dup.contains(8L);   // false
         * }</pre>
         *
         * @param value the long value to search for
         * @return {@code true} if value equals any of the five elements
         */
        @Override
        public boolean contains(final long value) {
            return _1 == value || _2 == value || _3 == value || _4 == value || _5 == value;
        }

        /**
         * Performs the given action for each element in order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple5 t = LongTuple.of(10L, 20L, 30L, 40L, 50L);
         * long[] collected = new long[5];
         * int[] idx = {0};
         * t.forEach(v -> collected[idx[0]++] = v);
         * // collected == [10, 20, 30, 40, 50]
         *
         * // Accumulate sum over negative values
         * LongTuple.LongTuple5 neg = LongTuple.of(-5L, -4L, -3L, -2L, -1L);
         * java.util.concurrent.atomic.AtomicLong sum = new java.util.concurrent.atomic.AtomicLong();
         * neg.forEach(sum::addAndGet);  // sum.get() == -15
         *
         * // Passing null throws IllegalArgumentException
         * LongTuple.LongTuple5 t2 = LongTuple.of(1L, 2L, 3L, 4L, 5L);
         * // t2.forEach(null);   // throws IllegalArgumentException
         * }</pre>
         *
         * @param <E> the type of exception that may be thrown by the action
         * @param action the action to be performed for each element, must not be {@code null}
         * @throws IllegalArgumentException if {@code action} is {@code null}
         * @throws E if {@code action} throws while processing an element of this tuple
         */
        @Override
        public <E extends Exception> void forEach(final Throwables.LongConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1);
            action.accept(_2);
            action.accept(_3);
            action.accept(_4);
            action.accept(_5);
        }

        /**
         * Returns a content-based hash code value for this tuple, consistent with {@link #equals(Object)}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple5 t1 = LongTuple.of(1L, 2L, 3L, 4L, 5L);
         * LongTuple.LongTuple5 t2 = LongTuple.of(1L, 2L, 3L, 4L, 5L);
         * boolean sameHash = t1.hashCode() == t2.hashCode(); // true (equal tuples have same hash)
         *
         * LongTuple.LongTuple5 t3 = LongTuple.of(5L, 4L, 3L, 2L, 1L);
         * boolean diffHash = t1.hashCode() != t3.hashCode(); // true (different element order)
         * }</pre>
         *
         * @return a hash code based on all five elements
         */
        @Override
        public int hashCode() {
            return (31 * (31 * (31 * (31 * Long.hashCode(_1) + Long.hashCode(_2)) + Long.hashCode(_3)) + Long.hashCode(_4))) + Long.hashCode(_5);
        }

        /**
         * Compares this tuple to another object for equality.
         * Two tuples are equal if they are both LongTuple.LongTuple5 instances
         * and all corresponding elements are equal.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple5 t1 = LongTuple.of(1L, 2L, 3L, 4L, 5L);
         * LongTuple.LongTuple5 t2 = LongTuple.of(1L, 2L, 3L, 4L, 5L);
         * boolean eq = t1.equals(t2);   // true
         *
         * LongTuple.LongTuple5 t3 = LongTuple.of(5L, 4L, 3L, 2L, 1L);
         * boolean neq = t1.equals(t3);   // false (different order)
         *
         * // Different arity - never equal
         * LongTuple.LongTuple4 shorter = LongTuple.of(1L, 2L, 3L, 4L);
         * boolean diffArity = t1.equals(shorter);   // false
         *
         * boolean notNull = t1.equals(null);   // false
         * }</pre>
         *
         * @param obj the object to compare with
         * @return {@code true} if obj is a LongTuple.LongTuple5 with equal elements, {@code false} otherwise
         */
        @Override
        public boolean equals(final Object obj) {
            if (this == obj) {
                return true;
            } else if (!(obj instanceof final LongTuple5 other)) {
                return false;
            } else {
                return _1 == other._1 && _2 == other._2 && _3 == other._3 && _4 == other._4 && _5 == other._5;
            }
        }

        /**
         * Returns a string representation of this tuple.
         * The format is (_1, _2, _3, _4, _5) where each element is displayed in order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple5 t = LongTuple.of(1L, 2L, 3L, 4L, 5L);
         * String s = t.toString();   // "(1, 2, 3, 4, 5)"
         *
         * LongTuple.LongTuple5 neg = LongTuple.of(-5L, -4L, -3L, -2L, -1L);
         * String sNeg = neg.toString();   // "(-5, -4, -3, -2, -1)"
         *
         * LongTuple.LongTuple5 zeros = LongTuple.of(0L, 0L, 0L, 0L, 0L);
         * String sZero = zeros.toString();   // "(0, 0, 0, 0, 0)"
         *
         * LongTuple.LongTuple5 mixed = LongTuple.of(Long.MIN_VALUE, -1L, 0L, 1L, Long.MAX_VALUE);
         * String sMixed = mixed.toString();   // "(-9223372036854775808, -1, 0, 1, 9223372036854775807)"
         * }</pre>
         *
         * @return a string representation in the format "(_1, _2, _3, _4, _5)"
         */
        @Override
        public String toString() {
            return "(" + _1 + ", " + _2 + ", " + _3 + ", " + _4 + ", " + _5 + ")";
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public long[] toArray() {
            return new long[] { _1, _2, _3, _4, _5 };
        }

        /**
         * Returns the internal array of long elements.
         * The array is lazily initialized on first access.
         * <p><b>&#9888;&#65039; Warning:</b> The returned array is the internal representation of this tuple.
         * Modifying the returned array will compromise the immutability of this tuple.
         * Use {@link #toArray()} instead if you need an array that can be safely modified.
         * </p>
         *
         * @return the internal array of long elements
         */
        @Override
        long[] elements() {
            long[] a = elements;

            if (a == null) {
                elements = a = new long[] { _1, _2, _3, _4, _5 };
            }

            return a;
        }
    }

    /**
     * A {@code LongTuple} containing exactly six {@code long} elements.
     * <p>
     * Provides direct access to elements through public final fields {@code _1} through {@code _6}.
     * Unlike arity 2–3, this type does not add element-unpacking {@code accept}/{@code map}/{@code filter} overloads;
     * use {@link #forEach(Throwables.LongConsumer)}, {@link #stream()}, or the inherited whole-tuple
     * helpers on {@link LongTuple}.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.LongTuple6 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L);
     * long sum = tuple.sum();         // 21
     * tuple.average();                // returns OptionalDouble.of(3.5)
     * }</pre>
     *
     */
    public static final class LongTuple6 extends LongTuple<LongTuple6> {

        /** The first long value in this tuple. */
        public final long _1;
        /** The second long value in this tuple. */
        public final long _2;
        /** The third long value in this tuple. */
        public final long _3;
        /** The fourth long value in this tuple. */
        public final long _4;
        /** The fifth long value in this tuple. */
        public final long _5;
        /** The sixth long value in this tuple. */
        public final long _6;

        /**
         * Creates a tuple with all elements set to {@code 0}.
         */
        LongTuple6() {
            this(0, 0, 0, 0, 0, 0);
        }

        /**
         * Creates a tuple with the specified values.
         *
         * @param _1 the first long value
         * @param _2 the second long value
         * @param _3 the third long value
         * @param _4 the fourth long value
         * @param _5 the fifth long value
         * @param _6 the sixth long value
         */
        LongTuple6(final long _1, final long _2, final long _3, final long _4, final long _5, final long _6) {
            this._1 = _1;
            this._2 = _2;
            this._3 = _3;
            this._4 = _4;
            this._5 = _5;
            this._6 = _6;
        }

        /**
         * Returns the number of elements in this tuple, which is always 6.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple6 t = LongTuple.of(10L, 20L, 30L, 40L, 50L, 60L);
         * int n = t.arity();   // 6
         *
         * LongTuple.LongTuple6 neg = LongTuple.of(-1L, -2L, -3L, -4L, -5L, -6L);
         * int n2 = neg.arity();   // 6
         * }</pre>
         *
         * @return 6
         */
        @Override
        public int arity() {
            return 6;
        }

        /**
         * Returns the minimum value among the six elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple6 t = LongTuple.of(3L, 1L, 4L, 1L, 5L, 9L);
         * long min = t.min();   // 1
         *
         * LongTuple.LongTuple6 neg = LongTuple.of(-5L, -3L, -10L, -1L, -7L, -2L);
         * long minNeg = neg.min();   // -10
         *
         * LongTuple.LongTuple6 bounds = LongTuple.of(Long.MIN_VALUE, 0L, 1L, 2L, 3L, Long.MAX_VALUE);
         * long minBound = bounds.min();   // Long.MIN_VALUE
         *
         * LongTuple.LongTuple6 dup = LongTuple.of(9L, 9L, 9L, 9L, 9L, 9L);
         * long minDup = dup.min();   // 9
         * }</pre>
         *
         * @return the smallest of _1, _2, _3, _4, _5, and _6
         */
        @Override
        public long min() {
            return Math.min(Math.min(Math.min(_1, _2), Math.min(_3, _4)), Math.min(_5, _6));
        }

        /**
         * Returns the maximum value among the six elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple6 t = LongTuple.of(3L, 1L, 4L, 1L, 5L, 9L);
         * long max = t.max();   // 9
         *
         * LongTuple.LongTuple6 neg = LongTuple.of(-5L, -3L, -10L, -1L, -7L, -2L);
         * long maxNeg = neg.max();   // -1
         *
         * LongTuple.LongTuple6 bounds = LongTuple.of(Long.MIN_VALUE, 0L, 1L, 2L, 3L, Long.MAX_VALUE);
         * long maxBound = bounds.max();   // Long.MAX_VALUE
         *
         * LongTuple.LongTuple6 dup = LongTuple.of(9L, 9L, 9L, 9L, 9L, 9L);
         * long maxDup = dup.max();   // 9
         * }</pre>
         *
         * @return the largest of _1, _2, _3, _4, _5, and _6
         */
        @Override
        public long max() {
            return Math.max(Math.max(Math.max(_1, _2), Math.max(_3, _4)), Math.max(_5, _6));
        }

        /**
         * Returns the sum of all six elements.
         * Addition uses standard 64-bit two's-complement arithmetic and wraps silently on overflow.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple6 t = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L);
         * long sum = t.sum();   // 21
         *
         * LongTuple.LongTuple6 neg = LongTuple.of(-1L, -2L, -3L, -4L, -5L, -6L);
         * long sumNeg = neg.sum();   // -21
         *
         * // Sum wraps silently on overflow - no exception is thrown
         * LongTuple.LongTuple6 overflow = LongTuple.of(Long.MAX_VALUE, Long.MAX_VALUE, 0L, 0L, 0L, 0L);
         * long wrapped = overflow.sum();   // -2  (two's-complement wrap-around)
         *
         * LongTuple.LongTuple6 zeros = LongTuple.of(0L, 0L, 0L, 0L, 0L, 0L);
         * long zeroSum = zeros.sum();   // 0
         * }</pre>
         *
         * @return _1 + _2 + _3 + _4 + _5 + _6 as a long
         */
        @Override
        public long sum() {
            return _1 + _2 + _3 + _4 + _5 + _6;
        }

        /**
         * Returns the average of all six elements.
         * <p>
         * The result can differ from the correctly rounded mean only when the total exceeds 2<sup>53</sup> in
         * magnitude and no running left-to-right sum overflows {@code long}; see {@link LongTuple#average()}.
         * </p>
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple6 t = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L);
         * t.average();   // returns OptionalDouble.of(3.5)
         *
         * LongTuple.LongTuple6 neg = LongTuple.of(-3L, -2L, -1L, 0L, 1L, 2L);
         * neg.average();   // returns OptionalDouble.of(-0.5)
         *
         * LongTuple.LongTuple6 zeros = LongTuple.of(0L, 0L, 0L, 0L, 0L, 0L);
         * zeros.average();   // returns OptionalDouble.of(0.0)
         *
         * LongTuple.LongTuple6 dup = LongTuple.of(7L, 7L, 7L, 7L, 7L, 7L);
         * dup.average();   // returns OptionalDouble.of(7.0)
         * }</pre>
         *
         * @return the arithmetic mean of the six values in an {@code OptionalDouble}, computed without
         *         overflowing intermediate {@code long} addition
         */
        @Override
        public OptionalDouble average() {
            // Track left-to-right signed overflow in the sign bit of ovf (N.average's exact-path boundary) without exceptions or array allocation.
            long sum = _1 + _2;
            long ovf = (_1 ^ sum) & (_2 ^ sum);
            long next;
            next = sum + _3;
            ovf |= (sum ^ next) & (_3 ^ next);
            sum = next;
            next = sum + _4;
            ovf |= (sum ^ next) & (_4 ^ next);
            sum = next;
            next = sum + _5;
            ovf |= (sum ^ next) & (_5 ^ next);
            sum = next;
            next = sum + _6;
            ovf |= (sum ^ next) & (_6 ^ next);
            sum = next;

            if (ovf < 0) {
                // Rare overflow path: N.average keeps the exact 128-bit total and rounds the mean once (abacus-common 8.3.5+);
                // a per-element quotient/remainder decomposition would round twice and can be several ulps off.
                return OptionalDouble.of(N.average(_1, _2, _3, _4, _5, _6));
            }

            return OptionalDouble.of(sum / 6d);
        }

        /**
         * Returns the statistical median of this 6-element tuple as a {@code double}:
         * the arithmetic mean of the two middle values when the six elements are sorted.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L).median();   // 3.5
         * LongTuple.of(6L, 1L, 4L, 2L, 5L, 3L).median();   // 3.5
         * }</pre>
         *
         * @return the statistical median of the six elements as a {@code double}
         * @see #lowerMedian()
         */
        @Override
        public double median() {
            // Register selection network for the two middle ranks (2 and 3) without array allocation.
            long v0 = _1, v1 = _2, v2 = _3, v3 = _4, v4 = _5, v5 = _6;
            long t;
            t = v0;
            v0 = Math.min(t, v1);
            v1 = Math.max(t, v1);
            t = v2;
            v2 = Math.min(t, v3);
            v3 = Math.max(t, v3);
            t = v4;
            v4 = Math.min(t, v5);
            v5 = Math.max(t, v5);
            t = v0;
            v0 = Math.min(t, v2);
            v2 = Math.max(t, v2);
            t = v1;
            v1 = Math.min(t, v4);
            v4 = Math.max(t, v4);
            t = v3;
            v3 = Math.min(t, v5);
            v5 = Math.max(t, v5);
            v1 = Math.max(v0, v1);
            t = v2;
            v2 = Math.min(t, v3);
            v3 = Math.max(t, v3);
            v4 = Math.min(v4, v5);
            v2 = Math.max(v1, v2);
            v3 = Math.min(v3, v4);
            return medianOf(v2, v3);
        }

        /**
         * Returns the lower median of this 6-element tuple: the lower of the two middle values when the six elements are sorted.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L).lowerMedian();   // 3L
         * LongTuple.of(6L, 1L, 4L, 2L, 5L, 3L).lowerMedian();   // 3L
         * }</pre>
         *
         * @return the lower-median long value when the six elements are sorted
         * @see #median()
         */
        @Override
        public long lowerMedian() {
            // Register selection network for rank 2 without array allocation.
            long v0 = _1, v1 = _2, v2 = _3, v3 = _4, v4 = _5, v5 = _6;
            long t;
            t = v0;
            v0 = Math.min(t, v1);
            v1 = Math.max(t, v1);
            t = v2;
            v2 = Math.min(t, v3);
            v3 = Math.max(t, v3);
            t = v4;
            v4 = Math.min(t, v5);
            v5 = Math.max(t, v5);
            t = v0;
            v0 = Math.min(t, v2);
            v2 = Math.max(t, v2);
            t = v1;
            v1 = Math.min(t, v4);
            v4 = Math.max(t, v4);
            t = v3;
            v3 = Math.min(t, v5);
            v5 = Math.max(t, v5);
            v1 = Math.max(v0, v1);
            t = v2;
            v2 = Math.min(t, v3);
            v3 = Math.max(t, v3);
            v4 = Math.min(v4, v5);
            v2 = Math.max(v1, v2);
            v3 = Math.min(v3, v4);
            v2 = Math.min(v2, v3);
            return v2;
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple6 t = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L);
         * LongTuple.LongTuple6 rev = t.reversed();
         * // rev.toString() returns "(6, 5, 4, 3, 2, 1)"
         *
         * LongTuple.LongTuple6 neg = LongTuple.of(-6L, -5L, -4L, -3L, -2L, -1L);
         * LongTuple.LongTuple6 revNeg = neg.reversed();
         * // revNeg.toString() returns "(-1, -2, -3, -4, -5, -6)"
         *
         * // Reversing a uniform tuple yields the same values
         * LongTuple.LongTuple6 dup = LongTuple.of(3L, 3L, 3L, 3L, 3L, 3L);
         * LongTuple.LongTuple6 revDup = dup.reversed();
         * // revDup.toString() returns "(3, 3, 3, 3, 3, 3)"
         *
         * // reversed() returns a new instance, original is unchanged
         * LongTuple.LongTuple6 orig = LongTuple.of(10L, 20L, 30L, 40L, 50L, 60L);
         * LongTuple.LongTuple6 reversed = orig.reversed();
         * boolean notSame = orig != reversed; // true
         * }</pre>
         *
         * @return a new LongTuple.LongTuple6 with values (_6, _5, _4, _3, _2, _1)
         */
        @Override
        public LongTuple6 reversed() {
            return new LongTuple6(_6, _5, _4, _3, _2, _1);
        }

        /**
         * Checks if any element equals the specified value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple6 t = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L);
         * boolean has4 = t.contains(4L);   // true
         * boolean has9 = t.contains(9L);   // false
         *
         * // Negative values
         * LongTuple.LongTuple6 neg = LongTuple.of(-6L, -5L, -4L, -3L, -2L, -1L);
         * boolean hasNeg4 = neg.contains(-4L);   // true
         * boolean hasZero = neg.contains(0L);    // false
         *
         * // Duplicate elements - found if any match
         * LongTuple.LongTuple6 dup = LongTuple.of(7L, 7L, 7L, 7L, 7L, 7L);
         * boolean hasSeven = dup.contains(7L);   // true
         * boolean hasEight = dup.contains(8L);   // false
         * }</pre>
         *
         * @param value the long value to search for
         * @return {@code true} if value equals any of the six elements
         */
        @Override
        public boolean contains(final long value) {
            return _1 == value || _2 == value || _3 == value || _4 == value || _5 == value || _6 == value;
        }

        /**
         * Performs the given action for each element in order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple6 t = LongTuple.of(10L, 20L, 30L, 40L, 50L, 60L);
         * long[] collected = new long[6];
         * int[] idx = {0};
         * t.forEach(v -> collected[idx[0]++] = v);
         * // collected == [10, 20, 30, 40, 50, 60]
         *
         * // Accumulate sum over negative values
         * LongTuple.LongTuple6 neg = LongTuple.of(-6L, -5L, -4L, -3L, -2L, -1L);
         * java.util.concurrent.atomic.AtomicLong sum = new java.util.concurrent.atomic.AtomicLong();
         * neg.forEach(sum::addAndGet);  // sum.get() == -21
         *
         * // Passing null throws IllegalArgumentException
         * LongTuple.LongTuple6 t2 = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L);
         * // t2.forEach(null);   // throws IllegalArgumentException
         * }</pre>
         *
         * @param <E> the type of exception that may be thrown by the action
         * @param action the action to be performed for each element, must not be {@code null}
         * @throws IllegalArgumentException if {@code action} is {@code null}
         * @throws E if {@code action} throws while processing an element of this tuple
         */
        @Override
        public <E extends Exception> void forEach(final Throwables.LongConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1);
            action.accept(_2);
            action.accept(_3);
            action.accept(_4);
            action.accept(_5);
            action.accept(_6);
        }

        /**
         * Returns a content-based hash code value for this tuple, consistent with {@link #equals(Object)}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple6 t1 = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L);
         * LongTuple.LongTuple6 t2 = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L);
         * boolean sameHash = t1.hashCode() == t2.hashCode(); // true (equal tuples have same hash)
         *
         * LongTuple.LongTuple6 t3 = LongTuple.of(6L, 5L, 4L, 3L, 2L, 1L);
         * boolean diffHash = t1.hashCode() != t3.hashCode(); // true (different element order)
         * }</pre>
         *
         * @return a hash code based on all six elements
         */
        @Override
        public int hashCode() {
            return (31 * (31 * (31 * (31 * (31 * Long.hashCode(_1) + Long.hashCode(_2)) + Long.hashCode(_3)) + Long.hashCode(_4)) + Long.hashCode(_5)))
                    + Long.hashCode(_6);
        }

        /**
         * Compares this tuple to another object for equality.
         * Two tuples are equal if they are both LongTuple.LongTuple6 instances
         * and all corresponding elements are equal.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple6 t1 = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L);
         * LongTuple.LongTuple6 t2 = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L);
         * boolean eq = t1.equals(t2);   // true
         *
         * LongTuple.LongTuple6 t3 = LongTuple.of(6L, 5L, 4L, 3L, 2L, 1L);
         * boolean neq = t1.equals(t3);   // false (different order)
         *
         * // Different arity - never equal
         * LongTuple.LongTuple5 shorter = LongTuple.of(1L, 2L, 3L, 4L, 5L);
         * boolean diffArity = t1.equals(shorter);   // false
         *
         * boolean notNull = t1.equals(null);   // false
         * }</pre>
         *
         * @param obj the object to compare with
         * @return {@code true} if obj is a LongTuple.LongTuple6 with equal elements, {@code false} otherwise
         */
        @Override
        public boolean equals(final Object obj) {
            if (this == obj) {
                return true;
            } else if (!(obj instanceof final LongTuple6 other)) {
                return false;
            } else {
                return _1 == other._1 && _2 == other._2 && _3 == other._3 && _4 == other._4 && _5 == other._5 && _6 == other._6;
            }
        }

        /**
         * Returns a string representation of this tuple.
         * The format is (_1, _2, _3, _4, _5, _6) where each element is displayed in order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple6 t = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L);
         * String s = t.toString();   // "(1, 2, 3, 4, 5, 6)"
         *
         * LongTuple.LongTuple6 neg = LongTuple.of(-6L, -5L, -4L, -3L, -2L, -1L);
         * String sNeg = neg.toString();   // "(-6, -5, -4, -3, -2, -1)"
         *
         * LongTuple.LongTuple6 zeros = LongTuple.of(0L, 0L, 0L, 0L, 0L, 0L);
         * String sZero = zeros.toString();   // "(0, 0, 0, 0, 0, 0)"
         *
         * LongTuple.LongTuple6 mixed = LongTuple.of(Long.MIN_VALUE, -1L, 0L, 1L, 2L, Long.MAX_VALUE);
         * String sMixed = mixed.toString();   // "(-9223372036854775808, -1, 0, 1, 2, 9223372036854775807)"
         * }</pre>
         *
         * @return a string representation in the format "(_1, _2, _3, _4, _5, _6)"
         */
        @Override
        public String toString() {
            return "(" + _1 + ", " + _2 + ", " + _3 + ", " + _4 + ", " + _5 + ", " + _6 + ")";
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public long[] toArray() {
            return new long[] { _1, _2, _3, _4, _5, _6 };
        }

        /**
         * Returns the internal array of long elements.
         * The array is lazily initialized on first access.
         * <p><b>&#9888;&#65039; Warning:</b> The returned array is the internal representation of this tuple.
         * Modifying the returned array will compromise the immutability of this tuple.
         * Use {@link #toArray()} instead if you need an array that can be safely modified.
         * </p>
         *
         * @return the internal array of long elements
         */
        @Override
        long[] elements() {
            long[] a = elements;

            if (a == null) {
                elements = a = new long[] { _1, _2, _3, _4, _5, _6 };
            }

            return a;
        }
    }

    /**
     * A {@code LongTuple} containing exactly seven {@code long} elements.
     * <p>
     * Provides direct access to elements through public final fields {@code _1} through {@code _7}.
     * Unlike arity 2–3, this type does not add element-unpacking {@code accept}/{@code map}/{@code filter} overloads;
     * use {@link #forEach(Throwables.LongConsumer)}, {@link #stream()}, or the inherited whole-tuple
     * helpers on {@link LongTuple}.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.LongTuple7 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L);
     * long sum = tuple.sum();                            // 28
     * long median = tuple.lowerMedian();                      // 4
     * LongTuple.LongTuple7 reversed = tuple.reversed();   // (7, 6, 5, 4, 3, 2, 1)
     * }</pre>
     *
     */
    public static final class LongTuple7 extends LongTuple<LongTuple7> {

        /** The first long value in this tuple. */
        public final long _1;
        /** The second long value in this tuple. */
        public final long _2;
        /** The third long value in this tuple. */
        public final long _3;
        /** The fourth long value in this tuple. */
        public final long _4;
        /** The fifth long value in this tuple. */
        public final long _5;
        /** The sixth long value in this tuple. */
        public final long _6;
        /** The seventh long value in this tuple. */
        public final long _7;

        /**
         * Creates a tuple with all elements set to {@code 0}.
         */
        LongTuple7() {
            this(0, 0, 0, 0, 0, 0, 0);
        }

        /**
         * Creates a tuple with the specified values.
         *
         * @param _1 the first long value
         * @param _2 the second long value
         * @param _3 the third long value
         * @param _4 the fourth long value
         * @param _5 the fifth long value
         * @param _6 the sixth long value
         * @param _7 the seventh long value
         */
        LongTuple7(final long _1, final long _2, final long _3, final long _4, final long _5, final long _6, final long _7) {
            this._1 = _1;
            this._2 = _2;
            this._3 = _3;
            this._4 = _4;
            this._5 = _5;
            this._6 = _6;
            this._7 = _7;
        }

        /**
         * Returns the number of elements in this tuple, which is always 7.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple7 t = LongTuple.of(10L, 20L, 30L, 40L, 50L, 60L, 70L);
         * int n = t.arity();   // 7
         *
         * LongTuple.LongTuple7 neg = LongTuple.of(-1L, -2L, -3L, -4L, -5L, -6L, -7L);
         * int n2 = neg.arity();   // 7
         * }</pre>
         *
         * @return 7
         */
        @Override
        public int arity() {
            return 7;
        }

        /**
         * Returns the minimum value among the seven elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple7 t = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L);
         * t.min(); // returns 1
         * LongTuple.LongTuple7 t2 = LongTuple.of(-3L, -2L, -1L, 0L, 1L, 2L, 3L);
         * t2.min(); // returns -3
         * LongTuple.LongTuple7 t3 = LongTuple.of(Long.MIN_VALUE, 0L, 0L, 0L, 0L, 0L, 0L);
         * t3.min(); // returns Long.MIN_VALUE
         * LongTuple.LongTuple7 t4 = LongTuple.of(5L, 5L, 5L, 5L, 5L, 5L, 5L);
         * t4.min(); // returns 5
         * }</pre>
         *
         * @return the smallest of _1, _2, _3, _4, _5, _6, and _7
         */
        @Override
        public long min() {
            return Math.min(Math.min(Math.min(_1, _2), Math.min(_3, _4)), Math.min(Math.min(_5, _6), _7));
        }

        /**
         * Returns the maximum value among the seven elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple7 t = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L);
         * t.max(); // returns 7
         * LongTuple.LongTuple7 t2 = LongTuple.of(-3L, -2L, -1L, 0L, 1L, 2L, 3L);
         * t2.max(); // returns 3
         * LongTuple.LongTuple7 t3 = LongTuple.of(Long.MAX_VALUE, 0L, 0L, 0L, 0L, 0L, 0L);
         * t3.max(); // returns Long.MAX_VALUE
         * LongTuple.LongTuple7 t4 = LongTuple.of(-5L, -5L, -5L, -5L, -5L, -5L, -5L);
         * t4.max(); // returns -5
         * }</pre>
         *
         * @return the largest of _1, _2, _3, _4, _5, _6, and _7
         */
        @Override
        public long max() {
            return Math.max(Math.max(Math.max(_1, _2), Math.max(_3, _4)), Math.max(Math.max(_5, _6), _7));
        }

        /**
         * Returns the sum of all seven elements.
         * Addition uses standard 64-bit two's-complement arithmetic and wraps silently on overflow.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple7 t = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L);
         * t.sum(); // returns 28
         * LongTuple.LongTuple7 t2 = LongTuple.of(-3L, -2L, -1L, 0L, 1L, 2L, 3L);
         * t2.sum(); // returns 0
         * LongTuple.LongTuple7 t3 = LongTuple.of(Long.MAX_VALUE, 1L, 0L, 0L, 0L, 0L, 0L);
         * t3.sum(); // returns Long.MIN_VALUE  (overflow wraps silently)
         * LongTuple.LongTuple7 t4 = LongTuple.of(0L, 0L, 0L, 0L, 0L, 0L, 0L);
         * t4.sum(); // returns 0
         * }</pre>
         *
         * @return _1 + _2 + _3 + _4 + _5 + _6 + _7 as a long
         */
        @Override
        public long sum() {
            return _1 + _2 + _3 + _4 + _5 + _6 + _7;
        }

        /**
         * Returns the average of all seven elements.
         * <p>
         * The result can differ from the correctly rounded mean only when the total exceeds 2<sup>53</sup> in
         * magnitude and no running left-to-right sum overflows {@code long}; see {@link LongTuple#average()}.
         * </p>
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple7 t = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L);
         * t.average(); // returns OptionalDouble.of(4.0)
         * LongTuple.LongTuple7 t2 = LongTuple.of(-3L, -2L, -1L, 0L, 1L, 2L, 3L);
         * t2.average(); // returns OptionalDouble.of(0.0)
         * LongTuple.LongTuple7 t3 = LongTuple.of(0L, 0L, 0L, 0L, 0L, 0L, 7L);
         * t3.average(); // returns OptionalDouble.of(1.0)
         * LongTuple.LongTuple7 t4 = LongTuple.of(-7L, -6L, -5L, -4L, -3L, -2L, -1L);
         * t4.average(); // returns OptionalDouble.of(-4.0)
         * }</pre>
         *
         * @return the arithmetic mean of the seven values in an {@code OptionalDouble}, computed without
         *         overflowing intermediate {@code long} addition
         */
        @Override
        public OptionalDouble average() {
            // Track left-to-right signed overflow in the sign bit of ovf (N.average's exact-path boundary) without exceptions or array allocation.
            long sum = _1 + _2;
            long ovf = (_1 ^ sum) & (_2 ^ sum);
            long next;
            next = sum + _3;
            ovf |= (sum ^ next) & (_3 ^ next);
            sum = next;
            next = sum + _4;
            ovf |= (sum ^ next) & (_4 ^ next);
            sum = next;
            next = sum + _5;
            ovf |= (sum ^ next) & (_5 ^ next);
            sum = next;
            next = sum + _6;
            ovf |= (sum ^ next) & (_6 ^ next);
            sum = next;
            next = sum + _7;
            ovf |= (sum ^ next) & (_7 ^ next);
            sum = next;

            if (ovf < 0) {
                // Rare overflow path: N.average keeps the exact 128-bit total and rounds the mean once (abacus-common 8.3.5+);
                // a per-element quotient/remainder decomposition would round twice and can be several ulps off.
                return OptionalDouble.of(N.average(_1, _2, _3, _4, _5, _6, _7));
            }

            return OptionalDouble.of(sum / 7d);
        }

        /**
         * Returns the statistical median of this 7-element tuple as a {@code double}:
         * the middle value when the seven elements are sorted.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L).median();   // 4.0
         * LongTuple.of(7L, 1L, 5L, 2L, 6L, 3L, 4L).median();   // 4.0
         * }</pre>
         *
         * @return the statistical median of the seven elements as a {@code double}
         * @see #lowerMedian()
         */
        @Override
        public double median() {
            return lowerMedian();
        }

        /**
         * Returns the lower median of this 7-element tuple: the middle value when the seven elements are sorted.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L).lowerMedian();   // 4L
         * LongTuple.of(7L, 1L, 5L, 2L, 6L, 3L, 4L).lowerMedian();   // 4L
         * }</pre>
         *
         * @return the lower-median long value when the seven elements are sorted
         * @see #median()
         */
        @Override
        public long lowerMedian() {
            // Register selection network for rank 3 without array allocation.
            long v0 = _1, v1 = _2, v2 = _3, v3 = _4, v4 = _5, v5 = _6, v6 = _7;
            long t;
            t = v1;
            v1 = Math.min(t, v2);
            v2 = Math.max(t, v2);
            t = v3;
            v3 = Math.min(t, v4);
            v4 = Math.max(t, v4);
            t = v5;
            v5 = Math.min(t, v6);
            v6 = Math.max(t, v6);
            t = v0;
            v0 = Math.min(t, v2);
            v2 = Math.max(t, v2);
            t = v3;
            v3 = Math.min(t, v5);
            v5 = Math.max(t, v5);
            t = v4;
            v4 = Math.min(t, v6);
            v6 = Math.max(t, v6);
            t = v0;
            v0 = Math.min(t, v1);
            v1 = Math.max(t, v1);
            t = v4;
            v4 = Math.min(t, v5);
            v5 = Math.max(t, v5);
            v2 = Math.min(v2, v6);
            t = v0;
            v0 = Math.min(t, v4);
            v4 = Math.max(t, v4);
            t = v1;
            v1 = Math.min(t, v5);
            v5 = Math.max(t, v5);
            v3 = Math.max(v0, v3);
            v2 = Math.min(v2, v5);
            v3 = Math.max(v1, v3);
            v2 = Math.min(v2, v4);
            v3 = Math.max(v2, v3);
            return v3;
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple7 t = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L);
         * t.reversed();           // returns (7, 6, 5, 4, 3, 2, 1)
         * t.reversed().reversed(); // returns (1, 2, 3, 4, 5, 6, 7)  (round-trip)
         * LongTuple.LongTuple7 t2 = LongTuple.of(-1L, -2L, -3L, -4L, -5L, -6L, -7L);
         * t2.reversed(); // returns (-7, -6, -5, -4, -3, -2, -1)
         * LongTuple.LongTuple7 t3 = LongTuple.of(5L, 5L, 5L, 5L, 5L, 5L, 5L);
         * t3.reversed().equals(t3); // returns true  (all-duplicate tuple)
         * }</pre>
         *
         * @return a new LongTuple.LongTuple7 with values (_7, _6, _5, _4, _3, _2, _1)
         */
        @Override
        public LongTuple7 reversed() {
            return new LongTuple7(_7, _6, _5, _4, _3, _2, _1);
        }

        /**
         * Checks if any element equals the specified value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple7 t = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L);
         * t.contains(4L); // returns true
         * t.contains(7L); // returns true  (boundary: last element)
         * t.contains(0L); // returns false
         * t.contains(8L); // returns false
         * }</pre>
         *
         * @param value the long value to search for
         * @return {@code true} if value equals any of the seven elements
         */
        @Override
        public boolean contains(final long value) {
            return _1 == value || _2 == value || _3 == value || _4 == value || _5 == value || _6 == value || _7 == value;
        }

        /**
         * Performs the given action for each element in order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple7 t = LongTuple.of(10L, 20L, 30L, 40L, 50L, 60L, 70L);
         * long[] sum = {0};
         * t.forEach(v -> sum[0] += v);
         * assert sum[0] == 280;
         * long[] count = {0};
         * t.forEach(v -> count[0]++);   // counts each element
         * assert count[0] == 7;
         * // t.forEach(null); // throws IllegalArgumentException
         * }</pre>
         *
         * @param <E> the type of exception that may be thrown by the action
         * @param action the action to be performed for each element, must not be {@code null}
         * @throws IllegalArgumentException if {@code action} is {@code null}
         * @throws E if {@code action} throws while processing an element of this tuple
         */
        @Override
        public <E extends Exception> void forEach(final Throwables.LongConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1);
            action.accept(_2);
            action.accept(_3);
            action.accept(_4);
            action.accept(_5);
            action.accept(_6);
            action.accept(_7);
        }

        /**
         * Returns a content-based hash code value for this tuple, consistent with {@link #equals(Object)}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple7 t1 = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L);
         * LongTuple.LongTuple7 t2 = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L);
         * assert t1.hashCode() == t2.hashCode(); // returns true  (equal tuples have equal hash codes)
         * LongTuple.LongTuple7 t4 = LongTuple.of(0L, 0L, 0L, 0L, 0L, 0L, 0L);
         * assert t4.hashCode() == LongTuple.of(0L, 0L, 0L, 0L, 0L, 0L, 0L).hashCode(); // returns true
         * }</pre>
         *
         * @return a hash code based on all seven elements
         */
        @Override
        public int hashCode() {
            return (31 * (31 * (31 * (31 * (31 * (31 * Long.hashCode(_1) + Long.hashCode(_2)) + Long.hashCode(_3)) + Long.hashCode(_4)) + Long.hashCode(_5))
                    + Long.hashCode(_6))) + Long.hashCode(_7);
        }

        /**
         * Compares this tuple to another object for equality.
         * Two tuples are equal if they are both LongTuple.LongTuple7 instances
         * and all corresponding elements are equal.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple7 t1 = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L);
         * LongTuple.LongTuple7 t2 = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L);
         * t1.equals(t2); // returns true
         * t1.equals(t1); // returns true  (reflexive)
         * LongTuple.LongTuple7 t3 = LongTuple.of(7L, 6L, 5L, 4L, 3L, 2L, 1L);
         * t1.equals(t3);   // returns false  (different element order)
         * t1.equals(null); // returns false
         * }</pre>
         *
         * @param obj the object to compare with
         * @return {@code true} if obj is a LongTuple.LongTuple7 with equal elements, {@code false} otherwise
         */
        @Override
        public boolean equals(final Object obj) {
            if (this == obj) {
                return true;
            } else if (!(obj instanceof final LongTuple7 other)) {
                return false;
            } else {
                return _1 == other._1 && _2 == other._2 && _3 == other._3 && _4 == other._4 && _5 == other._5 && _6 == other._6 && _7 == other._7;
            }
        }

        /**
         * Returns a string representation of this tuple.
         * The format is (_1, _2, _3, _4, _5, _6, _7) where each element is displayed in order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple7 t = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L);
         * t.toString(); // returns "(1, 2, 3, 4, 5, 6, 7)"
         * LongTuple.LongTuple7 t2 = LongTuple.of(-1L, -2L, -3L, -4L, -5L, -6L, -7L);
         * t2.toString(); // returns "(-1, -2, -3, -4, -5, -6, -7)"
         * LongTuple.LongTuple7 t3 = LongTuple.of(0L, 0L, 0L, 0L, 0L, 0L, 0L);
         * t3.toString(); // returns "(0, 0, 0, 0, 0, 0, 0)"
         * LongTuple.LongTuple7 t4 = LongTuple.of(Long.MIN_VALUE, Long.MAX_VALUE, 0L, 0L, 0L, 0L, 0L);
         * t4.toString(); // returns "(-9223372036854775808, 9223372036854775807, 0, 0, 0, 0, 0)"
         * }</pre>
         *
         * @return a string representation in the format "(_1, _2, _3, _4, _5, _6, _7)"
         */
        @Override
        public String toString() {
            return "(" + _1 + ", " + _2 + ", " + _3 + ", " + _4 + ", " + _5 + ", " + _6 + ", " + _7 + ")";
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public long[] toArray() {
            return new long[] { _1, _2, _3, _4, _5, _6, _7 };
        }

        /**
         * Returns the internal array of long elements.
         * The array is lazily initialized on first access.
         * <p><b>&#9888;&#65039; Warning:</b> The returned array is the internal representation of this tuple.
         * Modifying the returned array will compromise the immutability of this tuple.
         * Use {@link #toArray()} instead if you need an array that can be safely modified.
         * </p>
         *
         * @return the internal array of long elements
         */
        @Override
        long[] elements() {
            long[] a = elements;

            if (a == null) {
                elements = a = new long[] { _1, _2, _3, _4, _5, _6, _7 };
            }

            return a;
        }
    }

    /**
     * A {@code LongTuple} containing exactly eight {@code long} elements.
     * <p>
     * Provides direct access to elements through public final fields {@code _1} through {@code _8}.
     * Unlike arity 2–3, this type does not add element-unpacking {@code accept}/{@code map}/{@code filter} overloads;
     * use {@link #forEach(Throwables.LongConsumer)}, {@link #stream()}, or the inherited whole-tuple
     * helpers on {@link LongTuple}.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.LongTuple8 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L);
     * long sum = tuple.sum();                   // 36
     * tuple.average();                          // returns OptionalDouble.of(4.5)
     * boolean contains5 = tuple.contains(5L);   // true
     * }</pre>
     *
     * @deprecated Consider using a custom class with meaningful property names for better code clarity when dealing with 8 or more long values
     */
    @Deprecated
    public static final class LongTuple8 extends LongTuple<LongTuple8> {

        /** The first long value in this tuple. */
        public final long _1;
        /** The second long value in this tuple. */
        public final long _2;
        /** The third long value in this tuple. */
        public final long _3;
        /** The fourth long value in this tuple. */
        public final long _4;
        /** The fifth long value in this tuple. */
        public final long _5;
        /** The sixth long value in this tuple. */
        public final long _6;
        /** The seventh long value in this tuple. */
        public final long _7;
        /** The eighth long value in this tuple. */
        public final long _8;

        /**
         * Creates a tuple with all elements set to {@code 0}.
         */
        LongTuple8() {
            this(0, 0, 0, 0, 0, 0, 0, 0);
        }

        /**
         * Creates a tuple with the specified values.
         *
         * @param _1 the first long value
         * @param _2 the second long value
         * @param _3 the third long value
         * @param _4 the fourth long value
         * @param _5 the fifth long value
         * @param _6 the sixth long value
         * @param _7 the seventh long value
         * @param _8 the eighth long value
         */
        LongTuple8(final long _1, final long _2, final long _3, final long _4, final long _5, final long _6, final long _7, final long _8) {
            this._1 = _1;
            this._2 = _2;
            this._3 = _3;
            this._4 = _4;
            this._5 = _5;
            this._6 = _6;
            this._7 = _7;
            this._8 = _8;
        }

        /**
         * Returns the number of elements in this tuple, which is always 8.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple8 t = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L);
         * t.arity(); // returns 8
         * LongTuple.LongTuple8 t2 = LongTuple.of(-1L, -2L, -3L, -4L, -5L, -6L, -7L, -8L);
         * t2.arity(); // returns 8
         * LongTuple.LongTuple8 t3 = LongTuple.of(0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L);
         * t3.arity(); // returns 8
         * }</pre>
         *
         * @return 8
         */
        @Override
        public int arity() {
            return 8;
        }

        /**
         * Returns the minimum value among the eight elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple8 t = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L);
         * t.min(); // returns 1
         * LongTuple.LongTuple8 t2 = LongTuple.of(-4L, -3L, -2L, -1L, 1L, 2L, 3L, 4L);
         * t2.min(); // returns -4
         * LongTuple.LongTuple8 t3 = LongTuple.of(Long.MIN_VALUE, 0L, 0L, 0L, 0L, 0L, 0L, 0L);
         * t3.min(); // returns Long.MIN_VALUE
         * LongTuple.LongTuple8 t4 = LongTuple.of(3L, 3L, 3L, 3L, 3L, 3L, 3L, 3L);
         * t4.min(); // returns 3
         * }</pre>
         *
         * @return the smallest of _1, _2, _3, _4, _5, _6, _7, and _8
         */
        @Override
        public long min() {
            return Math.min(Math.min(Math.min(_1, _2), Math.min(_3, _4)), Math.min(Math.min(_5, _6), Math.min(_7, _8)));
        }

        /**
         * Returns the maximum value among the eight elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple8 t = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L);
         * t.max(); // returns 8
         * LongTuple.LongTuple8 t2 = LongTuple.of(-4L, -3L, -2L, -1L, 1L, 2L, 3L, 4L);
         * t2.max(); // returns 4
         * LongTuple.LongTuple8 t3 = LongTuple.of(Long.MAX_VALUE, 0L, 0L, 0L, 0L, 0L, 0L, 0L);
         * t3.max(); // returns Long.MAX_VALUE
         * LongTuple.LongTuple8 t4 = LongTuple.of(-3L, -3L, -3L, -3L, -3L, -3L, -3L, -3L);
         * t4.max(); // returns -3
         * }</pre>
         *
         * @return the largest of _1, _2, _3, _4, _5, _6, _7, and _8
         */
        @Override
        public long max() {
            return Math.max(Math.max(Math.max(_1, _2), Math.max(_3, _4)), Math.max(Math.max(_5, _6), Math.max(_7, _8)));
        }

        /**
         * Returns the sum of all eight elements.
         * Addition uses standard 64-bit two's-complement arithmetic and wraps silently on overflow.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple8 t = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L);
         * t.sum(); // returns 36
         * LongTuple.LongTuple8 t2 = LongTuple.of(-4L, -3L, -2L, -1L, 1L, 2L, 3L, 4L);
         * t2.sum(); // returns 0
         * LongTuple.LongTuple8 t3 = LongTuple.of(Long.MAX_VALUE, 1L, 0L, 0L, 0L, 0L, 0L, 0L);
         * t3.sum(); // returns Long.MIN_VALUE  (overflow wraps silently)
         * LongTuple.LongTuple8 t4 = LongTuple.of(0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L);
         * t4.sum(); // returns 0
         * }</pre>
         *
         * @return _1 + _2 + _3 + _4 + _5 + _6 + _7 + _8 as a long
         */
        @Override
        public long sum() {
            return _1 + _2 + _3 + _4 + _5 + _6 + _7 + _8;
        }

        /**
         * Returns the average of all eight elements.
         * <p>
         * Because the arity is a power of two, the result is the correctly rounded mean, even when the total
         * exceeds 2<sup>53</sup> in magnitude or a running left-to-right sum overflows {@code long}; see
         * {@link LongTuple#average()}.
         * </p>
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple8 t = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L);
         * t.average(); // returns OptionalDouble.of(4.5)
         * LongTuple.LongTuple8 t2 = LongTuple.of(-4L, -3L, -2L, -1L, 1L, 2L, 3L, 4L);
         * t2.average(); // returns OptionalDouble.of(0.0)
         * LongTuple.LongTuple8 t3 = LongTuple.of(0L, 0L, 0L, 0L, 0L, 0L, 0L, 8L);
         * t3.average(); // returns OptionalDouble.of(1.0)
         * LongTuple.LongTuple8 t4 = LongTuple.of(-8L, -7L, -6L, -5L, -4L, -3L, -2L, -1L);
         * t4.average(); // returns OptionalDouble.of(-4.5)
         * }</pre>
         *
         * @return the arithmetic mean of the eight values in an {@code OptionalDouble}, computed without
         *         overflowing intermediate {@code long} addition
         */
        @Override
        public OptionalDouble average() {
            // Track left-to-right signed overflow in the sign bit of ovf (N.average's exact-path boundary) without exceptions or array allocation.
            long sum = _1 + _2;
            long ovf = (_1 ^ sum) & (_2 ^ sum);
            long next;
            next = sum + _3;
            ovf |= (sum ^ next) & (_3 ^ next);
            sum = next;
            next = sum + _4;
            ovf |= (sum ^ next) & (_4 ^ next);
            sum = next;
            next = sum + _5;
            ovf |= (sum ^ next) & (_5 ^ next);
            sum = next;
            next = sum + _6;
            ovf |= (sum ^ next) & (_6 ^ next);
            sum = next;
            next = sum + _7;
            ovf |= (sum ^ next) & (_7 ^ next);
            sum = next;
            next = sum + _8;
            ovf |= (sum ^ next) & (_8 ^ next);
            sum = next;

            if (ovf < 0) {
                // Rare overflow path: N.average keeps the exact 128-bit total and rounds the mean once (abacus-common 8.3.5+);
                // a per-element quotient/remainder decomposition would round twice and can be several ulps off.
                return OptionalDouble.of(N.average(_1, _2, _3, _4, _5, _6, _7, _8));
            }

            return OptionalDouble.of(sum / 8d);
        }

        /**
         * Returns the statistical median of this 8-element tuple as a {@code double}:
         * the arithmetic mean of the two middle values when the eight elements are sorted.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L).median();   // 4.5
         * LongTuple.of(8L, 1L, 6L, 2L, 7L, 3L, 5L, 4L).median();   // 4.5
         * }</pre>
         *
         * @return the statistical median of the eight elements as a {@code double}
         * @see #lowerMedian()
         */
        @Override
        public double median() {
            // Register selection network for the two middle ranks (3 and 4) without array allocation.
            long v0 = _1, v1 = _2, v2 = _3, v3 = _4, v4 = _5, v5 = _6, v6 = _7, v7 = _8;
            long t;
            t = v0;
            v0 = Math.min(t, v1);
            v1 = Math.max(t, v1);
            t = v2;
            v2 = Math.min(t, v3);
            v3 = Math.max(t, v3);
            t = v4;
            v4 = Math.min(t, v5);
            v5 = Math.max(t, v5);
            t = v6;
            v6 = Math.min(t, v7);
            v7 = Math.max(t, v7);
            t = v0;
            v0 = Math.min(t, v2);
            v2 = Math.max(t, v2);
            t = v1;
            v1 = Math.min(t, v3);
            v3 = Math.max(t, v3);
            t = v4;
            v4 = Math.min(t, v6);
            v6 = Math.max(t, v6);
            t = v5;
            v5 = Math.min(t, v7);
            v7 = Math.max(t, v7);
            t = v1;
            v1 = Math.min(t, v2);
            v2 = Math.max(t, v2);
            t = v5;
            v5 = Math.min(t, v6);
            v6 = Math.max(t, v6);
            v4 = Math.max(v0, v4);
            v3 = Math.min(v3, v7);
            t = v1;
            v1 = Math.min(t, v5);
            v5 = Math.max(t, v5);
            t = v2;
            v2 = Math.min(t, v6);
            v6 = Math.max(t, v6);
            v4 = Math.max(v1, v4);
            v3 = Math.min(v3, v6);
            v4 = Math.max(v2, v4);
            v3 = Math.min(v3, v5);
            return medianOf(v3, v4);
        }

        /**
         * Returns the lower median of this 8-element tuple: the lower of the two middle values when the eight elements are sorted.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L).lowerMedian();   // 4L
         * LongTuple.of(8L, 1L, 6L, 2L, 7L, 3L, 5L, 4L).lowerMedian();   // 4L
         * }</pre>
         *
         * @return the lower-median long value when the eight elements are sorted
         * @see #median()
         */
        @Override
        public long lowerMedian() {
            // Register selection network for rank 3 without array allocation.
            long v0 = _1, v1 = _2, v2 = _3, v3 = _4, v4 = _5, v5 = _6, v6 = _7, v7 = _8;
            long t;
            t = v0;
            v0 = Math.min(t, v1);
            v1 = Math.max(t, v1);
            t = v2;
            v2 = Math.min(t, v3);
            v3 = Math.max(t, v3);
            t = v4;
            v4 = Math.min(t, v5);
            v5 = Math.max(t, v5);
            t = v6;
            v6 = Math.min(t, v7);
            v7 = Math.max(t, v7);
            t = v0;
            v0 = Math.min(t, v2);
            v2 = Math.max(t, v2);
            t = v1;
            v1 = Math.min(t, v3);
            v3 = Math.max(t, v3);
            t = v4;
            v4 = Math.min(t, v6);
            v6 = Math.max(t, v6);
            t = v5;
            v5 = Math.min(t, v7);
            v7 = Math.max(t, v7);
            t = v1;
            v1 = Math.min(t, v2);
            v2 = Math.max(t, v2);
            t = v5;
            v5 = Math.min(t, v6);
            v6 = Math.max(t, v6);
            v4 = Math.max(v0, v4);
            v3 = Math.min(v3, v7);
            t = v1;
            v1 = Math.min(t, v5);
            v5 = Math.max(t, v5);
            t = v2;
            v2 = Math.min(t, v6);
            v6 = Math.max(t, v6);
            v4 = Math.max(v1, v4);
            v3 = Math.min(v3, v6);
            v4 = Math.max(v2, v4);
            v3 = Math.min(v3, v5);
            v3 = Math.min(v3, v4);
            return v3;
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple8 t = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L);
         * t.reversed();           // returns (8, 7, 6, 5, 4, 3, 2, 1)
         * t.reversed().reversed(); // returns (1, 2, 3, 4, 5, 6, 7, 8)  (round-trip)
         * LongTuple.LongTuple8 t2 = LongTuple.of(-1L, -2L, -3L, -4L, -5L, -6L, -7L, -8L);
         * t2.reversed(); // returns (-8, -7, -6, -5, -4, -3, -2, -1)
         * LongTuple.LongTuple8 t3 = LongTuple.of(0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L);
         * t3.reversed().equals(t3); // returns true  (all-zero tuple)
         * }</pre>
         *
         * @return a new LongTuple.LongTuple8 with values (_8, _7, _6, _5, _4, _3, _2, _1)
         */
        @Override
        public LongTuple8 reversed() {
            return new LongTuple8(_8, _7, _6, _5, _4, _3, _2, _1);
        }

        /**
         * Checks if any element equals the specified value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple8 t = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L);
         * t.contains(1L); // returns true  (boundary: first element)
         * t.contains(8L); // returns true  (boundary: last element)
         * t.contains(0L); // returns false
         * t.contains(9L); // returns false
         * }</pre>
         *
         * @param value the long value to search for
         * @return {@code true} if value equals any of the eight elements
         */
        @Override
        public boolean contains(final long value) {
            return _1 == value || _2 == value || _3 == value || _4 == value || _5 == value || _6 == value || _7 == value || _8 == value;
        }

        /**
         * Performs the given action for each element in order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple8 t = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L);
         * long[] sum = {0};
         * t.forEach(v -> sum[0] += v);
         * assert sum[0] == 36;
         * long[] count = {0};
         * t.forEach(v -> count[0]++);   // counts each element
         * assert count[0] == 8;
         * // t.forEach(null); // throws IllegalArgumentException
         * }</pre>
         *
         * @param <E> the type of exception that may be thrown by the action
         * @param action the action to be performed for each element, must not be {@code null}
         * @throws IllegalArgumentException if {@code action} is {@code null}
         * @throws E if {@code action} throws while processing an element of this tuple
         */
        @Override
        public <E extends Exception> void forEach(final Throwables.LongConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1);
            action.accept(_2);
            action.accept(_3);
            action.accept(_4);
            action.accept(_5);
            action.accept(_6);
            action.accept(_7);
            action.accept(_8);
        }

        /**
         * Returns a content-based hash code value for this tuple, consistent with {@link #equals(Object)}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple8 t1 = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L);
         * LongTuple.LongTuple8 t2 = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L);
         * assert t1.hashCode() == t2.hashCode(); // returns true  (equal tuples have equal hash codes)
         * LongTuple.LongTuple8 t4 = LongTuple.of(0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L);
         * assert t4.hashCode() == LongTuple.of(0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L).hashCode(); // returns true
         * }</pre>
         *
         * @return a hash code based on all eight elements
         */
        @Override
        public int hashCode() {
            return (31
                    * (31 * (31 * (31 * (31 * (31 * (31 * Long.hashCode(_1) + Long.hashCode(_2)) + Long.hashCode(_3)) + Long.hashCode(_4)) + Long.hashCode(_5))
                            + Long.hashCode(_6)) + Long.hashCode(_7)))
                    + Long.hashCode(_8);
        }

        /**
         * Compares this tuple to another object for equality.
         * Two tuples are equal if they are both LongTuple.LongTuple8 instances
         * and all corresponding elements are equal.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple8 t1 = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L);
         * LongTuple.LongTuple8 t2 = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L);
         * t1.equals(t2); // returns true
         * t1.equals(t1); // returns true  (reflexive)
         * LongTuple.LongTuple8 t3 = LongTuple.of(8L, 7L, 6L, 5L, 4L, 3L, 2L, 1L);
         * t1.equals(t3);   // returns false  (different element order)
         * t1.equals(null); // returns false
         * }</pre>
         *
         * @param obj the object to compare with
         * @return {@code true} if obj is a LongTuple.LongTuple8 with equal elements, {@code false} otherwise
         */
        @Override
        public boolean equals(final Object obj) {
            if (this == obj) {
                return true;
            } else if (!(obj instanceof final LongTuple8 other)) {
                return false;
            } else {
                return _1 == other._1 && _2 == other._2 && _3 == other._3 && _4 == other._4 && _5 == other._5 && _6 == other._6 && _7 == other._7
                        && _8 == other._8;
            }
        }

        /**
         * Returns a string representation of this tuple.
         * The format is (_1, _2, _3, _4, _5, _6, _7, _8) where each element is displayed in order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple8 t = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L);
         * t.toString(); // returns "(1, 2, 3, 4, 5, 6, 7, 8)"
         * LongTuple.LongTuple8 t2 = LongTuple.of(-1L, -2L, -3L, -4L, -5L, -6L, -7L, -8L);
         * t2.toString(); // returns "(-1, -2, -3, -4, -5, -6, -7, -8)"
         * LongTuple.LongTuple8 t3 = LongTuple.of(0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L);
         * t3.toString(); // returns "(0, 0, 0, 0, 0, 0, 0, 0)"
         * LongTuple.LongTuple8 t4 = LongTuple.of(Long.MIN_VALUE, Long.MAX_VALUE, 0L, 0L, 0L, 0L, 0L, 0L);
         * t4.toString(); // returns "(-9223372036854775808, 9223372036854775807, 0, 0, 0, 0, 0, 0)"
         * }</pre>
         *
         * @return a string representation in the format "(_1, _2, _3, _4, _5, _6, _7, _8)"
         */
        @Override
        public String toString() {
            return "(" + _1 + ", " + _2 + ", " + _3 + ", " + _4 + ", " + _5 + ", " + _6 + ", " + _7 + ", " + _8 + ")";
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public long[] toArray() {
            return new long[] { _1, _2, _3, _4, _5, _6, _7, _8 };
        }

        /**
         * Returns the internal array of long elements.
         * The array is lazily initialized on first access.
         * <p><b>&#9888;&#65039; Warning:</b> The returned array is the internal representation of this tuple.
         * Modifying the returned array will compromise the immutability of this tuple.
         * Use {@link #toArray()} instead if you need an array that can be safely modified.
         * </p>
         *
         * @return the internal array of long elements
         */
        @Override
        long[] elements() {
            long[] a = elements;

            if (a == null) {
                elements = a = new long[] { _1, _2, _3, _4, _5, _6, _7, _8 };
            }

            return a;
        }
    }

    /**
     * A {@code LongTuple} containing exactly nine {@code long} elements.
     * <p>
     * Provides direct access to elements through public final fields {@code _1} through {@code _9}.
     * Unlike arity 2–3, this type does not add element-unpacking {@code accept}/{@code map}/{@code filter} overloads;
     * use {@link #forEach(Throwables.LongConsumer)}, {@link #stream()}, or the inherited whole-tuple
     * helpers on {@link LongTuple}.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.LongTuple9 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L);
     * long sum = tuple.sum();         // 45
     * long median = tuple.lowerMedian();   // 5
     * tuple.average();                // returns OptionalDouble.of(5.0)
     * }</pre>
     *
     * @deprecated Consider using a custom class with meaningful property names for better code clarity when dealing with 9 or more long values
     */
    @Deprecated
    public static final class LongTuple9 extends LongTuple<LongTuple9> {

        /** The first long value in this tuple. */
        public final long _1;
        /** The second long value in this tuple. */
        public final long _2;
        /** The third long value in this tuple. */
        public final long _3;
        /** The fourth long value in this tuple. */
        public final long _4;
        /** The fifth long value in this tuple. */
        public final long _5;
        /** The sixth long value in this tuple. */
        public final long _6;
        /** The seventh long value in this tuple. */
        public final long _7;
        /** The eighth long value in this tuple. */
        public final long _8;
        /** The ninth long value in this tuple. */
        public final long _9;

        /**
         * Creates a tuple with all elements set to {@code 0}.
         */
        LongTuple9() {
            this(0, 0, 0, 0, 0, 0, 0, 0, 0);
        }

        /**
         * Creates a tuple with the specified values.
         *
         * @param _1 the first long value
         * @param _2 the second long value
         * @param _3 the third long value
         * @param _4 the fourth long value
         * @param _5 the fifth long value
         * @param _6 the sixth long value
         * @param _7 the seventh long value
         * @param _8 the eighth long value
         * @param _9 the ninth long value
         */
        LongTuple9(final long _1, final long _2, final long _3, final long _4, final long _5, final long _6, final long _7, final long _8, final long _9) {
            this._1 = _1;
            this._2 = _2;
            this._3 = _3;
            this._4 = _4;
            this._5 = _5;
            this._6 = _6;
            this._7 = _7;
            this._8 = _8;
            this._9 = _9;
        }

        /**
         * Returns the number of elements in this tuple, which is always 9.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple9 t = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L);
         * t.arity(); // returns 9
         * LongTuple.LongTuple9 t2 = LongTuple.of(-1L, -2L, -3L, -4L, -5L, -6L, -7L, -8L, -9L);
         * t2.arity(); // returns 9
         * LongTuple.LongTuple9 t3 = LongTuple.of(0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L);
         * t3.arity(); // returns 9
         * }</pre>
         *
         * @return 9
         */
        @Override
        public int arity() {
            return 9;
        }

        /**
         * Returns the minimum value among the nine elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple9 t = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L);
         * t.min(); // returns 1
         * LongTuple.LongTuple9 t2 = LongTuple.of(-4L, -3L, -2L, -1L, 0L, 1L, 2L, 3L, 4L);
         * t2.min(); // returns -4
         * LongTuple.LongTuple9 t3 = LongTuple.of(Long.MIN_VALUE, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L);
         * t3.min(); // returns Long.MIN_VALUE
         * LongTuple.LongTuple9 t4 = LongTuple.of(2L, 2L, 2L, 2L, 2L, 2L, 2L, 2L, 2L);
         * t4.min(); // returns 2
         * }</pre>
         *
         * @return the smallest of _1, _2, _3, _4, _5, _6, _7, _8, and _9
         */
        @Override
        public long min() {
            return Math.min(Math.min(Math.min(Math.min(_1, _2), Math.min(_3, _4)), Math.min(Math.min(_5, _6), Math.min(_7, _8))), _9);
        }

        /**
         * Returns the maximum value among the nine elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple9 t = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L);
         * t.max(); // returns 9
         * LongTuple.LongTuple9 t2 = LongTuple.of(-4L, -3L, -2L, -1L, 0L, 1L, 2L, 3L, 4L);
         * t2.max(); // returns 4
         * LongTuple.LongTuple9 t3 = LongTuple.of(Long.MAX_VALUE, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L);
         * t3.max(); // returns Long.MAX_VALUE
         * LongTuple.LongTuple9 t4 = LongTuple.of(-2L, -2L, -2L, -2L, -2L, -2L, -2L, -2L, -2L);
         * t4.max(); // returns -2
         * }</pre>
         *
         * @return the largest of _1, _2, _3, _4, _5, _6, _7, _8, and _9
         */
        @Override
        public long max() {
            return Math.max(Math.max(Math.max(Math.max(_1, _2), Math.max(_3, _4)), Math.max(Math.max(_5, _6), Math.max(_7, _8))), _9);
        }

        /**
         * Returns the sum of all nine elements.
         * Addition uses standard 64-bit two's-complement arithmetic and wraps silently on overflow.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple9 t = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L);
         * t.sum(); // returns 45
         * LongTuple.LongTuple9 t2 = LongTuple.of(-4L, -3L, -2L, -1L, 0L, 1L, 2L, 3L, 4L);
         * t2.sum(); // returns 0
         * LongTuple.LongTuple9 t3 = LongTuple.of(Long.MAX_VALUE, 1L, 0L, 0L, 0L, 0L, 0L, 0L, 0L);
         * t3.sum(); // returns Long.MIN_VALUE  (overflow wraps silently)
         * LongTuple.LongTuple9 t4 = LongTuple.of(0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L);
         * t4.sum(); // returns 0
         * }</pre>
         *
         * @return _1 + _2 + _3 + _4 + _5 + _6 + _7 + _8 + _9 as a long
         */
        @Override
        public long sum() {
            return _1 + _2 + _3 + _4 + _5 + _6 + _7 + _8 + _9;
        }

        /**
         * Returns the average of all nine elements.
         * <p>
         * The result can differ from the correctly rounded mean only when the total exceeds 2<sup>53</sup> in
         * magnitude and no running left-to-right sum overflows {@code long}; see {@link LongTuple#average()}.
         * </p>
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple9 t = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L);
         * t.average(); // returns OptionalDouble.of(5.0)
         * LongTuple.LongTuple9 t2 = LongTuple.of(-4L, -3L, -2L, -1L, 0L, 1L, 2L, 3L, 4L);
         * t2.average(); // returns OptionalDouble.of(0.0)
         * LongTuple.LongTuple9 t3 = LongTuple.of(0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 9L);
         * t3.average(); // returns OptionalDouble.of(1.0)
         * LongTuple.LongTuple9 t4 = LongTuple.of(-9L, -8L, -7L, -6L, -5L, -4L, -3L, -2L, -1L);
         * t4.average(); // returns OptionalDouble.of(-5.0)
         * }</pre>
         *
         * @return the arithmetic mean of the nine values in an {@code OptionalDouble}, computed without
         *         overflowing intermediate {@code long} addition
         */
        @Override
        public OptionalDouble average() {
            // Track left-to-right signed overflow in the sign bit of ovf (N.average's exact-path boundary) without exceptions or array allocation.
            long sum = _1 + _2;
            long ovf = (_1 ^ sum) & (_2 ^ sum);
            long next;
            next = sum + _3;
            ovf |= (sum ^ next) & (_3 ^ next);
            sum = next;
            next = sum + _4;
            ovf |= (sum ^ next) & (_4 ^ next);
            sum = next;
            next = sum + _5;
            ovf |= (sum ^ next) & (_5 ^ next);
            sum = next;
            next = sum + _6;
            ovf |= (sum ^ next) & (_6 ^ next);
            sum = next;
            next = sum + _7;
            ovf |= (sum ^ next) & (_7 ^ next);
            sum = next;
            next = sum + _8;
            ovf |= (sum ^ next) & (_8 ^ next);
            sum = next;
            next = sum + _9;
            ovf |= (sum ^ next) & (_9 ^ next);
            sum = next;

            if (ovf < 0) {
                // Rare overflow path: N.average keeps the exact 128-bit total and rounds the mean once (abacus-common 8.3.5+);
                // a per-element quotient/remainder decomposition would round twice and can be several ulps off.
                return OptionalDouble.of(N.average(_1, _2, _3, _4, _5, _6, _7, _8, _9));
            }

            return OptionalDouble.of(sum / 9d);
        }

        /**
         * Returns the statistical median of this 9-element tuple as a {@code double}:
         * the middle value when the nine elements are sorted.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L).median();   // 5.0
         * LongTuple.of(9L, 1L, 7L, 2L, 8L, 3L, 6L, 4L, 5L).median();   // 5.0
         * }</pre>
         *
         * @return the statistical median of the nine elements as a {@code double}
         * @see #lowerMedian()
         */
        @Override
        public double median() {
            return lowerMedian();
        }

        /**
         * Returns the lower median of this 9-element tuple: the middle value when the nine elements are sorted.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L).lowerMedian();   // 5L
         * LongTuple.of(9L, 1L, 7L, 2L, 8L, 3L, 6L, 4L, 5L).lowerMedian();   // 5L
         * }</pre>
         *
         * @return the lower-median long value when the nine elements are sorted
         * @see #median()
         */
        @Override
        public long lowerMedian() {
            // Register selection network for rank 4 without array allocation.
            long v0 = _1, v1 = _2, v2 = _3, v3 = _4, v4 = _5, v5 = _6, v6 = _7, v7 = _8, v8 = _9;
            long t;
            t = v0;
            v0 = Math.min(t, v1);
            v1 = Math.max(t, v1);
            t = v3;
            v3 = Math.min(t, v4);
            v4 = Math.max(t, v4);
            t = v6;
            v6 = Math.min(t, v7);
            v7 = Math.max(t, v7);
            t = v1;
            v1 = Math.min(t, v2);
            v2 = Math.max(t, v2);
            t = v4;
            v4 = Math.min(t, v5);
            v5 = Math.max(t, v5);
            t = v7;
            v7 = Math.min(t, v8);
            v8 = Math.max(t, v8);
            t = v0;
            v0 = Math.min(t, v1);
            v1 = Math.max(t, v1);
            t = v3;
            v3 = Math.min(t, v4);
            v4 = Math.max(t, v4);
            t = v6;
            v6 = Math.min(t, v7);
            v7 = Math.max(t, v7);
            v3 = Math.max(v0, v3);
            v6 = Math.max(v3, v6);
            t = v1;
            v1 = Math.min(t, v4);
            v4 = Math.max(t, v4);
            v4 = Math.min(v4, v7);
            v4 = Math.max(v1, v4);
            t = v2;
            v2 = Math.min(t, v5);
            v5 = Math.max(t, v5);
            v5 = Math.min(v5, v8);
            v2 = Math.min(v2, v5);
            t = v2;
            v2 = Math.min(t, v6);
            v6 = Math.max(t, v6);
            v4 = Math.min(v4, v6);
            v4 = Math.max(v2, v4);
            return v4;
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple9 t = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L);
         * t.reversed();           // returns (9, 8, 7, 6, 5, 4, 3, 2, 1)
         * t.reversed().reversed(); // returns (1, 2, 3, 4, 5, 6, 7, 8, 9)  (round-trip)
         * LongTuple.LongTuple9 t2 = LongTuple.of(-1L, -2L, -3L, -4L, -5L, -6L, -7L, -8L, -9L);
         * t2.reversed(); // returns (-9, -8, -7, -6, -5, -4, -3, -2, -1)
         * LongTuple.LongTuple9 t3 = LongTuple.of(0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L);
         * t3.reversed().equals(t3); // returns true  (all-zero tuple)
         * }</pre>
         *
         * @return a new LongTuple.LongTuple9 with values (_9, _8, _7, _6, _5, _4, _3, _2, _1)
         */
        @Override
        public LongTuple9 reversed() {
            return new LongTuple9(_9, _8, _7, _6, _5, _4, _3, _2, _1);
        }

        /**
         * Checks if any element equals the specified value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple9 t = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L);
         * t.contains(1L);  // returns true  (boundary: first element)
         * t.contains(9L);  // returns true  (boundary: last element)
         * t.contains(0L);  // returns false
         * t.contains(10L); // returns false
         * }</pre>
         *
         * @param value the long value to search for
         * @return {@code true} if value equals any of the nine elements
         */
        @Override
        public boolean contains(final long value) {
            return _1 == value || _2 == value || _3 == value || _4 == value || _5 == value || _6 == value || _7 == value || _8 == value || _9 == value;
        }

        /**
         * Performs the given action for each element in order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple9 t = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L);
         * long[] sum = {0};
         * t.forEach(v -> sum[0] += v);
         * assert sum[0] == 45;
         * long[] count = {0};
         * t.forEach(v -> count[0]++);   // counts each element
         * assert count[0] == 9;
         * // t.forEach(null); // throws IllegalArgumentException
         * }</pre>
         *
         * @param <E> the type of exception that may be thrown by the action
         * @param action the action to be performed for each element, must not be {@code null}
         * @throws IllegalArgumentException if {@code action} is {@code null}
         * @throws E if {@code action} throws while processing an element of this tuple
         */
        @Override
        public <E extends Exception> void forEach(final Throwables.LongConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1);
            action.accept(_2);
            action.accept(_3);
            action.accept(_4);
            action.accept(_5);
            action.accept(_6);
            action.accept(_7);
            action.accept(_8);
            action.accept(_9);
        }

        /**
         * Returns a content-based hash code value for this tuple, consistent with {@link #equals(Object)}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple9 t1 = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L);
         * LongTuple.LongTuple9 t2 = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L);
         * assert t1.hashCode() == t2.hashCode(); // returns true  (equal tuples have equal hash codes)
         * LongTuple.LongTuple9 t4 = LongTuple.of(0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L);
         * assert t4.hashCode() == LongTuple.of(0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L).hashCode(); // returns true
         * }</pre>
         *
         * @return a hash code based on all nine elements
         */
        @Override
        public int hashCode() {
            return (31 * (31
                    * (31 * (31 * (31 * (31 * (31 * (31 * Long.hashCode(_1) + Long.hashCode(_2)) + Long.hashCode(_3)) + Long.hashCode(_4)) + Long.hashCode(_5))
                            + Long.hashCode(_6)) + Long.hashCode(_7))
                    + Long.hashCode(_8))) + Long.hashCode(_9);
        }

        /**
         * Compares this tuple to another object for equality.
         * Two tuples are equal if they are both LongTuple.LongTuple9 instances
         * and all corresponding elements are equal.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple9 t1 = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L);
         * LongTuple.LongTuple9 t2 = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L);
         * t1.equals(t2); // returns true
         * t1.equals(t1); // returns true  (reflexive)
         * LongTuple.LongTuple9 t3 = LongTuple.of(9L, 8L, 7L, 6L, 5L, 4L, 3L, 2L, 1L);
         * t1.equals(t3);   // returns false  (different element order)
         * t1.equals(null); // returns false
         * }</pre>
         *
         * @param obj the object to compare with
         * @return {@code true} if obj is a LongTuple.LongTuple9 with equal elements, {@code false} otherwise
         */
        @Override
        public boolean equals(final Object obj) {
            if (this == obj) {
                return true;
            } else if (!(obj instanceof final LongTuple9 other)) {
                return false;
            } else {
                return _1 == other._1 && _2 == other._2 && _3 == other._3 && _4 == other._4 && _5 == other._5 && _6 == other._6 && _7 == other._7
                        && _8 == other._8 && _9 == other._9;
            }
        }

        /**
         * Returns a string representation of this tuple.
         * The format is (_1, _2, _3, _4, _5, _6, _7, _8, _9) where each element is displayed in order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple9 t = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L);
         * t.toString(); // returns "(1, 2, 3, 4, 5, 6, 7, 8, 9)"
         * LongTuple.LongTuple9 t2 = LongTuple.of(-1L, -2L, -3L, -4L, -5L, -6L, -7L, -8L, -9L);
         * t2.toString(); // returns "(-1, -2, -3, -4, -5, -6, -7, -8, -9)"
         * LongTuple.LongTuple9 t3 = LongTuple.of(0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L);
         * t3.toString(); // returns "(0, 0, 0, 0, 0, 0, 0, 0, 0)"
         * LongTuple.LongTuple9 t4 = LongTuple.of(Long.MIN_VALUE, Long.MAX_VALUE, 0L, 0L, 0L, 0L, 0L, 0L, 0L);
         * t4.toString(); // returns "(-9223372036854775808, 9223372036854775807, 0, 0, 0, 0, 0, 0, 0)"
         * }</pre>
         *
         * @return a string representation in the format "(_1, _2, _3, _4, _5, _6, _7, _8, _9)"
         */
        @Override
        public String toString() {
            return "(" + _1 + ", " + _2 + ", " + _3 + ", " + _4 + ", " + _5 + ", " + _6 + ", " + _7 + ", " + _8 + ", " + _9 + ")";
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public long[] toArray() {
            return new long[] { _1, _2, _3, _4, _5, _6, _7, _8, _9 };
        }

        /**
         * Returns the internal array of long elements.
         * The array is lazily initialized on first access.
         * <p><b>&#9888;&#65039; Warning:</b> The returned array is the internal representation of this tuple.
         * Modifying the returned array will compromise the immutability of this tuple.
         * Use {@link #toArray()} instead if you need an array that can be safely modified.
         * </p>
         *
         * @return the internal array of long elements
         */
        @Override
        long[] elements() {
            long[] a = elements;

            if (a == null) {
                elements = a = new long[] { _1, _2, _3, _4, _5, _6, _7, _8, _9 };
            }

            return a;
        }
    }

}
