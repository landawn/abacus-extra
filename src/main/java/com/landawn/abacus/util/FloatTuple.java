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
import com.landawn.abacus.util.FloatTuple.FloatTuple0;
import com.landawn.abacus.util.FloatTuple.FloatTuple1;
import com.landawn.abacus.util.FloatTuple.FloatTuple2;
import com.landawn.abacus.util.FloatTuple.FloatTuple3;
import com.landawn.abacus.util.FloatTuple.FloatTuple4;
import com.landawn.abacus.util.FloatTuple.FloatTuple5;
import com.landawn.abacus.util.FloatTuple.FloatTuple6;
import com.landawn.abacus.util.FloatTuple.FloatTuple7;
import com.landawn.abacus.util.FloatTuple.FloatTuple8;
import com.landawn.abacus.util.FloatTuple.FloatTuple9;
import com.landawn.abacus.util.stream.FloatStream;
import com.landawn.abacus.util.u.Optional;
import com.landawn.abacus.util.u.OptionalDouble;

/**
 * The sealed base class for immutable tuples of zero to nine {@code float} values.
 *
 * <p>Use {@link #of()} for the shared empty tuple or pass individual values to the matching
 * {@code of(...)} overload. Each nested class has a fixed {@link #arity() arity} and stores
 * its values in public final fields named {@code _1}, {@code _2}, and so on, in argument order.</p>
 *
 * <pre>{@code
 * FloatTuple.FloatTuple2 pair = FloatTuple.of(16_777_216f, 1f);
 * assert pair.sum() == 16_777_216f;
 * assert pair.sumToDouble() == 16_777_217.0;
 * }</pre>
 *
 * <p>The array factory {@link #from(float[])} is deprecated. The eight- and nine-argument
 * {@code of(...)} factories and their result types, {@link FloatTuple8} and {@link FloatTuple9}, are also deprecated.
 * For eight or nine values, prefer a record or class with named components.</p>
 *
 * <h2>Working with tuples</h2>
 * <p>Use {@link #contains(float)} to test membership and {@link #reversed()} to reverse the order.
 * {@link #forEach(Throwables.FloatConsumer) forEach} and {@link #stream()} preserve element order.
 * {@link #toArray()} and {@link #toList()} return independent copies.</p>
 *
 * <p>{@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
 * {@link #filter(Throwables.Predicate) filter} pass the whole tuple to the callback exactly once,
 * even when the tuple is empty. {@link FloatTuple2} and {@link FloatTuple3} also offer overloads
 * that pass the values as separate primitive arguments. {@link #toOptional()} always returns
 * a present optional, including for an empty tuple.</p>
 *
 * <h2>Numeric behavior</h2>
 * <p>{@link #min()} and {@link #max()} follow {@link Math#min(float, float)} and
 * {@link Math#max(float, float)}. Both propagate any {@code NaN}.
 * {@link #contains(float)}, {@link #equals(Object)}, and the two median
 * operations use {@link Float#compare(float, float)} semantics. All NaNs compare equal and
 * sort last. All these operations distinguish negative zero from positive zero, with negative zero first.</p>
 *
 * <p>{@link #sumToDouble()} returns the compensated {@code double} total.
 * {@link #sum()} returns that total rounded to a {@code float}.
 * {@link #average()} returns the mean as an {@link OptionalDouble}.
 * For two or more values, the two sums and the mean match
 * {@link N#sumToDouble(float...)}, {@link N#sum(float...)}, and {@link N#average(float...)}
 * bit for bit, except that the bit pattern of a {@code NaN} result is unspecified.
 * All three operations preserve the sign of a single {@code -0.0f}.
 * For example, {@code FloatTuple.of(-0.0f).average()} returns {@code OptionalDouble.of(-0.0)}.</p>
 *
 * <p>{@link #lowerMedian()} returns a {@code float} and {@link #median()} returns a {@code double}.
 * Both use the middle element in sorted order when the number of values is odd. When it is even,
 * {@code lowerMedian()} selects the lower middle value and {@code median()} averages the two middle values.</p>
 *
 * <p>For the {@link FloatTuple0 empty tuple}, {@link #sum()} returns {@code 0.0f},
 * {@link #sumToDouble()} returns {@code 0.0}, and
 * {@link #average()} returns an empty {@link OptionalDouble}.
 * {@link #min()}, {@link #max()}, {@link #lowerMedian()}, and {@link #median()} throw
 * {@link NoSuchElementException}.</p>
 *
 * @param <TP> the concrete tuple type returned by {@link #reversed()}, wrapped by {@link #filter(Throwables.Predicate)}
 *        and {@link #toOptional()}, and passed to whole-tuple callbacks
 * @see PrimitiveTuple
 * @see BooleanTuple
 * @see ByteTuple
 * @see CharTuple
 * @see ShortTuple
 * @see IntTuple
 * @see LongTuple
 * @see DoubleTuple
 */
@SuppressWarnings("java:S116")
@com.landawn.abacus.annotation.Immutable
public abstract sealed class FloatTuple<TP extends FloatTuple<TP>> extends PrimitiveTuple<TP>
        permits FloatTuple0, FloatTuple1, FloatTuple2, FloatTuple3, FloatTuple4, FloatTuple5, FloatTuple6, FloatTuple7, FloatTuple8, FloatTuple9 {

    // StringBuilder can reserve 15 characters before formatting even a short float.
    // Include two more per element for the parentheses and separators to avoid growing the buffer.
    private static final int CHARS_PER_ELEMENT = 17;

    // Powers of 31 (mod 2^32) for parallel polynomial hashCode evaluation.
    private static final int P1 = 31;
    private static final int P2 = P1 * 31;
    private static final int P3 = P2 * 31;
    private static final int P4 = P3 * 31;
    private static final int P5 = P4 * 31;
    private static final int P6 = P5 * 31;
    private static final int P7 = P6 * 31;
    private static final int P8 = P7 * 31;
    private static final int P9 = P8 * 31;

    /**
     * Initializes the base class of the nested {@code float} tuple types.
     */
    FloatTuple() {
    }

    /**
     * Returns the shared empty {@code float} tuple.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.FloatTuple0 empty = FloatTuple.of();
     * empty.arity();   // returns 0
     * }</pre>
     *
     * @return the shared tuple of arity zero
     */
    public static FloatTuple0 of() {
        return FloatTuple0.EMPTY;
    }

    /**
     * Creates a new {@link FloatTuple1} containing one {@code float} value.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.FloatTuple1 single = FloatTuple.of(1.0f);
     * assert single._1 == 1.0f;
     * }</pre>
     *
     * @param _1 the only {@code float} value
     * @return a new tuple containing the specified value
     */
    public static FloatTuple1 of(final float _1) {
        return new FloatTuple1(_1);
    }

    /**
     * Creates a new {@link FloatTuple2} containing two {@code float} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.FloatTuple2 pair = FloatTuple.of(1.0f, 2.0f);
     * assert pair._1 == 1.0f;
     * assert pair._2 == 2.0f;
     * }</pre>
     *
     * @param _1 the first {@code float} value
     * @param _2 the second {@code float} value
     * @return a new tuple containing the specified values
     */
    public static FloatTuple2 of(final float _1, final float _2) {
        return new FloatTuple2(_1, _2);
    }

    /**
     * Creates a new {@link FloatTuple3} containing three {@code float} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.FloatTuple3 triple = FloatTuple.of(1.0f, 2.0f, 3.0f);
     * assert triple._1 == 1.0f;
     * assert triple._3 == 3.0f;
     * }</pre>
     *
     * @param _1 the first {@code float} value
     * @param _2 the second {@code float} value
     * @param _3 the third {@code float} value
     * @return a new tuple containing the specified values
     */
    public static FloatTuple3 of(final float _1, final float _2, final float _3) {
        return new FloatTuple3(_1, _2, _3);
    }

    /**
     * Creates a new {@link FloatTuple4} containing four {@code float} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.FloatTuple4 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f);
     * assert tuple._1 == 1.0f;
     * assert tuple._4 == 4.0f;
     * }</pre>
     *
     * @param _1 the first {@code float} value
     * @param _2 the second {@code float} value
     * @param _3 the third {@code float} value
     * @param _4 the fourth {@code float} value
     * @return a new tuple containing the specified values
     */
    public static FloatTuple4 of(final float _1, final float _2, final float _3, final float _4) {
        return new FloatTuple4(_1, _2, _3, _4);
    }

    /**
     * Creates a new {@link FloatTuple5} containing five {@code float} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.FloatTuple5 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f);
     * assert tuple._1 == 1.0f;
     * assert tuple._5 == 5.0f;
     * }</pre>
     *
     * @param _1 the first {@code float} value
     * @param _2 the second {@code float} value
     * @param _3 the third {@code float} value
     * @param _4 the fourth {@code float} value
     * @param _5 the fifth {@code float} value
     * @return a new tuple containing the specified values
     */
    public static FloatTuple5 of(final float _1, final float _2, final float _3, final float _4, final float _5) {
        return new FloatTuple5(_1, _2, _3, _4, _5);
    }

    /**
     * Creates a new {@link FloatTuple6} containing six {@code float} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.FloatTuple6 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f);
     * assert tuple._1 == 1.0f;
     * assert tuple._6 == 6.0f;
     * }</pre>
     *
     * @param _1 the first {@code float} value
     * @param _2 the second {@code float} value
     * @param _3 the third {@code float} value
     * @param _4 the fourth {@code float} value
     * @param _5 the fifth {@code float} value
     * @param _6 the sixth {@code float} value
     * @return a new tuple containing the specified values
     */
    public static FloatTuple6 of(final float _1, final float _2, final float _3, final float _4, final float _5, final float _6) {
        return new FloatTuple6(_1, _2, _3, _4, _5, _6);
    }

    /**
     * Creates a new {@link FloatTuple7} containing seven {@code float} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.FloatTuple7 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f);
     * assert tuple._1 == 1.0f;
     * assert tuple._7 == 7.0f;
     * }</pre>
     *
     * @param _1 the first {@code float} value
     * @param _2 the second {@code float} value
     * @param _3 the third {@code float} value
     * @param _4 the fourth {@code float} value
     * @param _5 the fifth {@code float} value
     * @param _6 the sixth {@code float} value
     * @param _7 the seventh {@code float} value
     * @return a new tuple containing the specified values
     */
    public static FloatTuple7 of(final float _1, final float _2, final float _3, final float _4, final float _5, final float _6, final float _7) {
        return new FloatTuple7(_1, _2, _3, _4, _5, _6, _7);
    }

    /**
     * Creates a new {@link FloatTuple8} containing eight {@code float} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.FloatTuple8 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f);
     * assert tuple._1 == 1.0f;
     * assert tuple._8 == 8.0f;
     * }</pre>
     *
     * @param _1 the first {@code float} value
     * @param _2 the second {@code float} value
     * @param _3 the third {@code float} value
     * @param _4 the fourth {@code float} value
     * @param _5 the fifth {@code float} value
     * @param _6 the sixth {@code float} value
     * @param _7 the seventh {@code float} value
     * @param _8 the eighth {@code float} value
     * @return a new tuple containing the specified values
     * @deprecated Prefer a record or class with named components for eight {@code float} values.
     */
    @Deprecated
    public static FloatTuple8 of(final float _1, final float _2, final float _3, final float _4, final float _5, final float _6, final float _7,
            final float _8) {
        return new FloatTuple8(_1, _2, _3, _4, _5, _6, _7, _8);
    }

    /**
     * Creates a new {@link FloatTuple9} containing nine {@code float} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.FloatTuple9 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f);
     * assert tuple._1 == 1.0f;
     * assert tuple._9 == 9.0f;
     * }</pre>
     *
     * @param _1 the first {@code float} value
     * @param _2 the second {@code float} value
     * @param _3 the third {@code float} value
     * @param _4 the fourth {@code float} value
     * @param _5 the fifth {@code float} value
     * @param _6 the sixth {@code float} value
     * @param _7 the seventh {@code float} value
     * @param _8 the eighth {@code float} value
     * @param _9 the ninth {@code float} value
     * @return a new tuple containing the specified values
     * @deprecated Prefer a record or class with named components for nine {@code float} values.
     */
    @Deprecated
    public static FloatTuple9 of(final float _1, final float _2, final float _3, final float _4, final float _5, final float _6, final float _7, final float _8,
            final float _9) {
        return new FloatTuple9(_1, _2, _3, _4, _5, _6, _7, _8, _9);
    }

    /**
     * Copies up to nine values into a tuple whose arity is determined by the array length.
     * A {@code null} or empty array yields the shared empty tuple. Subsequent changes to the
     * array leave the tuple unchanged.
     *
     * <p>Because the arity depends on the array length at runtime, this method returns
     * {@code FloatTuple<?>}. Use pattern matching to narrow the concrete subtype, or call an
     * {@code of(...)} overload when the arity is known.</p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * float[] values = {1f, 2f};
     * FloatTuple<?> tuple = FloatTuple.from(values);
     * if (tuple instanceof FloatTuple.FloatTuple2 pair) {
     *     assert pair._1 == values[0] && pair._2 == values[1];
     * }
     * FloatTuple.from(null).arity();   // returns 0
     * FloatTuple.from(new float[10]);   // throws IllegalArgumentException
     * }</pre>
     *
     * @param values the values in array order, or {@code null} for an empty tuple
     * @return the tuple of the corresponding arity
     * @throws IllegalArgumentException if the array has more than nine elements
     * @deprecated Prefer the {@code of(...)} overloads when the arity is known.
     * @see #of()
     * @see #of(float)
     */
    @Deprecated
    public static FloatTuple<?> from(final float[] values) throws IllegalArgumentException {
        return switch (values == null ? 0 : values.length) {
            case 0 -> of();
            case 1 -> of(values[0]);
            case 2 -> of(values[0], values[1]);
            case 3 -> of(values[0], values[1], values[2]);
            case 4 -> of(values[0], values[1], values[2], values[3]);
            case 5 -> of(values[0], values[1], values[2], values[3], values[4]);
            case 6 -> of(values[0], values[1], values[2], values[3], values[4], values[5]);
            case 7 -> of(values[0], values[1], values[2], values[3], values[4], values[5], values[6]);
            case 8 -> of(values[0], values[1], values[2], values[3], values[4], values[5], values[6], values[7]);
            case 9 -> of(values[0], values[1], values[2], values[3], values[4], values[5], values[6], values[7], values[8]);
            default -> throw new IllegalArgumentException("Too many elements (" + values.length + "). Maximum: 9");
        };
    }

    /**
     * Returns the smallest element in this tuple.
     * As in {@link Math#min(float, float)}, any {@code NaN} produces {@code NaN},
     * and negative zero is less than positive zero.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.of(3.0f, 1.0f, 2.0f).min();   // returns 1.0f
     * FloatTuple.of(1.0f, Float.NaN).min();    // returns Float.NaN
     * FloatTuple.of().min();                   // throws NoSuchElementException
     * }</pre>
     *
     * @return the smallest element
     * @throws NoSuchElementException if this tuple is empty
     * @see #max()
     * @see #median()
     * @see #lowerMedian()
     */
    public abstract float min() throws NoSuchElementException;

    /**
     * Returns the largest element in this tuple.
     * As in {@link Math#max(float, float)}, any {@code NaN} produces {@code NaN},
     * and negative zero is less than positive zero.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.of(3.0f, 1.0f, 2.0f).max();   // returns 3.0f
     * FloatTuple.of(1.0f, Float.NaN).max();    // returns Float.NaN
     * FloatTuple.of().max();                   // throws NoSuchElementException
     * }</pre>
     *
     * @return the largest element
     * @throws NoSuchElementException if this tuple is empty
     * @see #min()
     * @see #median()
     * @see #lowerMedian()
     */
    public abstract float max() throws NoSuchElementException;

    /**
     * Returns the sum of the elements as a {@code float}.
     * A single element retains its sign, including {@code -0.0f}. For two or more elements,
     * summation starts at positive zero and matches {@link N#sum(float...)}. A tuple of two
     * negative zeros therefore sums to positive zero.
     *
     * <p>Pairs use direct addition. For three or more elements, {@link #sumToDouble()} uses
     * compensated summation and the result is rounded to {@code float}. Compensation reduces
     * rounding error, but the order of the elements can affect the result. Rounding twice can
     * also affect the last bit. For example, {@code FloatTuple.of(1.0f, 0x1p-24f, 0x1p-60f).sum()}
     * returns {@code 1.0f}, though the exact sum rounds to {@code 1.0000001f}.</p>
     *
     * <p>A finite {@link #sumToDouble()} total at least half an ulp beyond {@link Float#MAX_VALUE}
     * in magnitude rounds to infinity of the corresponding sign. A smaller excess rounds to the
     * largest finite value of that sign. A {@code NaN} or infinities of both signs yield {@code NaN}.
     * Otherwise an infinite element determines the sign of the infinite sum.</p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.of(1.0f, 2.0f, 3.0f).sum();                   // returns 6.0f
     * FloatTuple.of().sum();                                   // returns 0.0f
     * FloatTuple.of(1.0f, 1.0E38f, -1.0E38f).sum();            // returns 1.0f
     * FloatTuple.of(Float.MAX_VALUE, Float.MAX_VALUE).sum();   // returns Float.POSITIVE_INFINITY
     * FloatTuple.of(1.0f, Float.NaN).sum();                    // returns Float.NaN
     * }</pre>
     *
     * @return the sum, or {@code 0.0f} if this tuple is empty
     * @see #sumToDouble()
     * @see #average()
     */
    public abstract float sum();

    /**
     * Returns the compensated {@code double} total used by {@link #average()} before division.
     * Narrowing this total to {@code float} gives {@link #sum()}. A tuple of finite {@code float} values always
     * has a finite {@code double} total, even when its {@code float} sum overflows.
     *
     * <p>An empty tuple returns positive zero. A single value is widened directly, preserving
     * negative zero. For two or more values, summation starts at positive zero and follows
     * {@link N#sumToDouble(float...)}. Compensation reduces rounding error but the result can
     * depend on encounter order. A {@code NaN} or infinities of both signs yield {@code NaN}. Otherwise an
     * infinite value determines the sign of the infinite total.</p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.of(16_777_216f, 1f).sumToDouble();                    // returns 16777217.0
     * FloatTuple.of(16_777_216f, 1f).sum();                            // returns 16777216.0f
     * FloatTuple.of(Float.MAX_VALUE, Float.MAX_VALUE).sumToDouble();   // returns 6.805646932770577E38
     * }</pre>
     *
     * @return the double-precision total, or {@code 0.0} if empty
     * @see #sum()
     * @see #average()
     * @see IntTuple#sumToLong()
     */
    public abstract double sumToDouble();

    /**
     * Returns the arithmetic mean of the elements as an {@link OptionalDouble}.
     * A single element is converted directly to {@code double}, preserving negative zero
     * and the exact binary value of the {@code float}. For example, the mean of a single
     * {@code 0.1f} is {@code 0.10000000149011612}.
     *
     * <p>For two or more elements, the mean is {@link #sumToDouble()} divided by the arity,
     * as in {@link N#average(float...)}. A finite input always gives a finite mean, even if
     * {@link #sum()} overflows. Averaging two or more negative zeros gives positive zero.</p>
     *
     * <p>A {@code NaN} or infinities of both signs yield {@code NaN}. Otherwise an infinite
     * element determines the sign of the infinite mean.</p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.of(1.0f, 2.0f).average().getAsDouble();        // returns 1.5
     * FloatTuple.of().average().isEmpty();                      // returns true
     * var tuple = FloatTuple.of(Float.MAX_VALUE, Float.MAX_VALUE);
     * tuple.average().getAsDouble();                            // returns (double) Float.MAX_VALUE
     * FloatTuple.of(1.0f, Float.NaN).average().getAsDouble();   // returns Double.NaN
     * }</pre>
     *
     * @return the arithmetic mean, or {@link OptionalDouble#empty()} if this tuple is empty
     * @see #sum()
     * @see #sumToDouble()
     */
    public abstract OptionalDouble average();

    /**
     * Returns the statistical median as a {@code double}.
     * For odd arities, the result is the middle element in sorted order. For even arities,
     * the result is the arithmetic mean of the two middle elements. Use {@link #lowerMedian()}
     * to select the lower of those elements.
     *
     * <p>Ordering follows {@link Float#compare(float, float)}. Negative zero precedes positive zero,
     * and all NaNs sort after positive infinity.</p>
     *
     * <p>Both middle values are widened to {@code double} before addition, so the midpoint of
     * two finite floats cannot overflow. A pair of negative zeros has a negative-zero midpoint.
     * The result is {@code NaN} if a middle value is {@code NaN} or the two middle values are opposite
     * infinities. Both {@link #min()} and {@link #max()} propagate any {@code NaN}.</p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.of(3.0f, 1.0f, 2.0f).median();         // returns 2.0
     * FloatTuple.of(4.0f, 1.0f, 3.0f, 2.0f).median();   // returns 2.5
     * FloatTuple.of(1.0f, Float.NaN, 2.0f).median();    // returns 2.0
     * FloatTuple.of().median();                         // throws NoSuchElementException
     * }</pre>
     *
     * @return the statistical median
     * @throws NoSuchElementException if this tuple is empty
     * @see #lowerMedian()
     * @see #average()
     * @see #min()
     * @see #max()
     * @see N#median(float...)
     */
    public abstract double median() throws NoSuchElementException;

    /**
     * Returns the lower median as a {@code float}.
     * For odd arities, the result is the middle element in sorted order. For even arities,
     * the result is the lower of the two middle elements. Use {@link #median()} for their mean.
     *
     * <p>Ordering follows {@link Float#compare(float, float)}. Negative zero precedes positive zero,
     * and all NaNs sort after positive infinity.</p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.of(3.0f, 1.0f, 2.0f).lowerMedian();         // returns 2.0f
     * FloatTuple.of(4.0f, 1.0f, 3.0f, 2.0f).lowerMedian();   // returns 2.0f
     * FloatTuple.of(1.0f, Float.NaN, 2.0f).lowerMedian();    // returns 2.0f
     * FloatTuple.of().lowerMedian();                         // throws NoSuchElementException
     * }</pre>
     *
     * @return the lower median
     * @throws NoSuchElementException if this tuple is empty
     * @see #median()
     * @see #min()
     * @see #max()
     * @see N#lowerMedian(float...)
     */
    public abstract float lowerMedian() throws NoSuchElementException;

    /**
     * Returns a tuple of the same type and arity with the elements in reverse order.
     * Empty and single-element tuples return themselves. Larger tuples return a new instance.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.FloatTuple2 pair = FloatTuple.of(1.0f, 2.0f);
     * pair.reversed().equals(FloatTuple.of(2.0f, 1.0f));   // returns true
     * pair.reversed().reversed().equals(pair);             // returns true
     * }</pre>
     *
     * @return the reversed tuple
     */
    @Override
    public abstract TP reversed();

    /**
     * Tests whether any element equals {@code value}. An empty tuple returns {@code false}.
     * Matching follows {@link Float#compare(float, float)}. All NaNs match each other,
     * and negative zero is distinct from positive zero.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.FloatTuple2 pair = FloatTuple.of(1.0f, 2.0f);
     * pair.contains(1.0f);                            // returns true
     * pair.contains(10.0f);                           // returns false
     * FloatTuple.of().contains(1.0f);                 // returns false
     * FloatTuple.of(Float.NaN).contains(Float.NaN);   // returns true
     * FloatTuple.of(-0.0f).contains(0.0f);            // returns false
     * }</pre>
     *
     * @param value the value to search for
     * @return {@code true} if an element equals {@code value}, otherwise {@code false}
     * @see Float#compare(float, float)
     */
    public abstract boolean contains(float value);

    /**
     * Returns a new array of length {@link #arity()} in tuple order. Changing the array
     * leaves this tuple unchanged.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.FloatTuple2 pair = FloatTuple.of(1.0f, 2.0f);
     * float[] values = pair.toArray();
     * values[0] = 2.0f;
     * assert pair._1 == 1.0f;
     * }</pre>
     *
     * @return a new array containing the elements in tuple order
     * @see #toList()
     * @see #stream()
     */
    public abstract float[] toArray();

    /**
     * Returns a new mutable {@link FloatList} in tuple order. Changing the list leaves
     * this tuple and any previously returned lists unchanged.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.FloatTuple2 pair = FloatTuple.of(1.0f, 2.0f);
     * FloatList values = pair.toList();
     * values.add(3.0f);   // adds a third element to the list
     * assert values.size() == 3 && pair.arity() == 2;
     * }</pre>
     *
     * @return a new mutable list containing the elements in tuple order
     * @see #toArray()
     * @see #stream()
     */
    public FloatList toList() {
        return FloatList.of(toArray());
    }

    /**
     * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
     * If the action throws, the exception propagates immediately and iteration stops.
     * An empty tuple checks for a {@code null} action but never invokes it.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.FloatTuple2 pair = FloatTuple.of(1.0f, 2.0f);
     * FloatList seen = new FloatList();
     * pair.forEach(seen::add);         // visits the elements in order
     * seen.equals(pair.toList());      // returns true
     * FloatTuple.of().forEach(null);   // throws IllegalArgumentException
     * }</pre>
     *
     * @param <E> the type of exception the action may throw
     * @param action the non-null action to invoke for each element
     * @throws IllegalArgumentException if {@code action} is {@code null}
     * @throws E if the action throws an exception
     * @see #stream()
     * @see #accept(Throwables.Consumer)
     */
    public abstract <E extends Exception> void forEach(Throwables.FloatConsumer<E> action) throws IllegalArgumentException, E;

    /**
     * Returns a sequential {@link FloatStream} in tuple order.
     * Each call returns an independent stream.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.FloatTuple2 pair = FloatTuple.of(1.0f, 2.0f);
     * pair.stream().count();              // returns 2L
     * FloatTuple.of().stream().count();   // returns 0L
     * }</pre>
     *
     * @return a sequential stream of elements in tuple order
     * @see #toArray()
     * @see #toList()
     * @see #forEach(Throwables.FloatConsumer)
     */
    public FloatStream stream() {
        return FloatStream.of(toArray());
    }

    /**
     * Returns a hash code based on the elements in tuple order.
     * Element hashes are derived from {@link Float#hashCode(float)}.
     * All NaNs hash alike, and the two signed zeros have distinct element hashes. The empty tuple has hash code {@code 1}.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.FloatTuple2 pair = FloatTuple.of(1.0f, 2.0f);
     * assert pair.hashCode() == FloatTuple.of(1.0f, 2.0f).hashCode();
     * FloatTuple.of().hashCode();   // returns 1
     * assert FloatTuple.of(Float.NaN).hashCode() == FloatTuple.of(-Float.NaN).hashCode();
     * }</pre>
     *
     * @return a hash code consistent with {@link #equals(Object)}
     * @see #equals(Object)
     */
    @Override
    public abstract int hashCode();

    /**
     * Tests whether {@code obj} is a {@code FloatTuple} with the same arity and equal elements in the same order.
     * Tuples of different primitive types are distinct.
     * As in {@link Float#compare(float, float)}, all NaNs compare equal and negative zero differs from positive zero.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.FloatTuple2 pair = FloatTuple.of(1.0f, 2.0f);
     * pair.equals(FloatTuple.of(1.0f, 2.0f));             // returns true
     * pair.equals(FloatTuple.of());                       // returns false
     * pair.equals(FloatTuple.of(2.0f, 1.0f));             // returns false
     * pair.equals(null);                                  // returns false
     * FloatTuple.of(-0.0f).equals(FloatTuple.of(0.0f));   // returns false
     * }</pre>
     *
     * @param obj the object to compare with this tuple
     * @return {@code true} if the tuples are equal, otherwise {@code false}
     * @see #hashCode()
     */
    @Override
    public abstract boolean equals(Object obj);

    /**
     * Returns the elements in tuple order, enclosed in parentheses and separated by {@code ", "}.
     * An empty tuple is formatted as {@code "()"}.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.of(1.0f, 2.0f).toString();   // returns "(1.0, 2.0)"
     * FloatTuple.of().toString();             // returns "()"
     * }</pre>
     *
     * @return the string representation of this tuple
     */
    @Override
    public abstract String toString();

    // Mix Float.hashCode via a 32-bit bijection (Murmur3 avalanche step) so even-arity tuples do not
    // deterministically collide with their element-wise negations under the 31-multiplier polynomial
    // (31 * 2^31 + 2^31 == 0 mod 2^32) and small-float coordinates do not cluster after HashMap's
    // own (h ^ (h >>> 16)) bucket spreading.
    private static int elementHash(final float value) {
        int h = Float.hashCode(value);
        h ^= h >>> 16;
        h *= 0x85ebca6b;
        return h ^ (h >>> 13);
    }

    // Raw-bit equality matches Float.compare(a, b) == 0 for all finite/infinite values (including -0.0f != +0.0f)
    // without NaN canonicalization or FP branch overhead; NaN payloads match via the short-circuit fallback.
    private static boolean same(final float a, final float b) {
        return Float.floatToRawIntBits(a) == Float.floatToRawIntBits(b) || (Float.isNaN(a) && Float.isNaN(b));
    }

    // Flat unrolled compensated sums matching N.sumToDouble(float...) without varargs or recursion.
    // Start at 0d + _1 to normalize all-negative-zero sums to +0.0. Nine finite floats fit comfortably
    // in a double; any non-finite input yields a non-finite sN, which must be returned directly since
    // infinity minus infinity in the compensation term would turn a single infinity into NaN.
    private static double compensatedSum(final float _1, final float _2, final float _3) {
        final double s1 = 0d + _1;
        final double s2 = s1 + _2;
        double c = DoubleTuple.roundoff(s1, _2, s2);
        final double s3 = s2 + _3;
        c += DoubleTuple.roundoff(s2, _3, s3);

        return Double.isFinite(s3) ? s3 + c : s3;
    }

    private static double compensatedSum(final float _1, final float _2, final float _3, final float _4) {
        final double s1 = 0d + _1;
        final double s2 = s1 + _2;
        double c = DoubleTuple.roundoff(s1, _2, s2);
        final double s3 = s2 + _3;
        c += DoubleTuple.roundoff(s2, _3, s3);
        final double s4 = s3 + _4;
        c += DoubleTuple.roundoff(s3, _4, s4);

        return Double.isFinite(s4) ? s4 + c : s4;
    }

    private static double compensatedSum(final float _1, final float _2, final float _3, final float _4, final float _5) {
        final double s1 = 0d + _1;
        final double s2 = s1 + _2;
        double c = DoubleTuple.roundoff(s1, _2, s2);
        final double s3 = s2 + _3;
        c += DoubleTuple.roundoff(s2, _3, s3);
        final double s4 = s3 + _4;
        c += DoubleTuple.roundoff(s3, _4, s4);
        final double s5 = s4 + _5;
        c += DoubleTuple.roundoff(s4, _5, s5);

        return Double.isFinite(s5) ? s5 + c : s5;
    }

    private static double compensatedSum(final float _1, final float _2, final float _3, final float _4, final float _5, final float _6) {
        final double s1 = 0d + _1;
        final double s2 = s1 + _2;
        double c = DoubleTuple.roundoff(s1, _2, s2);
        final double s3 = s2 + _3;
        c += DoubleTuple.roundoff(s2, _3, s3);
        final double s4 = s3 + _4;
        c += DoubleTuple.roundoff(s3, _4, s4);
        final double s5 = s4 + _5;
        c += DoubleTuple.roundoff(s4, _5, s5);
        final double s6 = s5 + _6;
        c += DoubleTuple.roundoff(s5, _6, s6);

        return Double.isFinite(s6) ? s6 + c : s6;
    }

    private static double compensatedSum(final float _1, final float _2, final float _3, final float _4, final float _5, final float _6, final float _7) {
        final double s1 = 0d + _1;
        final double s2 = s1 + _2;
        double c = DoubleTuple.roundoff(s1, _2, s2);
        final double s3 = s2 + _3;
        c += DoubleTuple.roundoff(s2, _3, s3);
        final double s4 = s3 + _4;
        c += DoubleTuple.roundoff(s3, _4, s4);
        final double s5 = s4 + _5;
        c += DoubleTuple.roundoff(s4, _5, s5);
        final double s6 = s5 + _6;
        c += DoubleTuple.roundoff(s5, _6, s6);
        final double s7 = s6 + _7;
        c += DoubleTuple.roundoff(s6, _7, s7);

        return Double.isFinite(s7) ? s7 + c : s7;
    }

    private static double compensatedSum(final float _1, final float _2, final float _3, final float _4, final float _5, final float _6, final float _7,
            final float _8) {
        final double s1 = 0d + _1;
        final double s2 = s1 + _2;
        double c = DoubleTuple.roundoff(s1, _2, s2);
        final double s3 = s2 + _3;
        c += DoubleTuple.roundoff(s2, _3, s3);
        final double s4 = s3 + _4;
        c += DoubleTuple.roundoff(s3, _4, s4);
        final double s5 = s4 + _5;
        c += DoubleTuple.roundoff(s4, _5, s5);
        final double s6 = s5 + _6;
        c += DoubleTuple.roundoff(s5, _6, s6);
        final double s7 = s6 + _7;
        c += DoubleTuple.roundoff(s6, _7, s7);
        final double s8 = s7 + _8;
        c += DoubleTuple.roundoff(s7, _8, s8);

        return Double.isFinite(s8) ? s8 + c : s8;
    }

    private static double compensatedSum(final float _1, final float _2, final float _3, final float _4, final float _5, final float _6, final float _7,
            final float _8, final float _9) {
        final double s1 = 0d + _1;
        final double s2 = s1 + _2;
        double c = DoubleTuple.roundoff(s1, _2, s2);
        final double s3 = s2 + _3;
        c += DoubleTuple.roundoff(s2, _3, s3);
        final double s4 = s3 + _4;
        c += DoubleTuple.roundoff(s3, _4, s4);
        final double s5 = s4 + _5;
        c += DoubleTuple.roundoff(s4, _5, s5);
        final double s6 = s5 + _6;
        c += DoubleTuple.roundoff(s5, _6, s6);
        final double s7 = s6 + _7;
        c += DoubleTuple.roundoff(s6, _7, s7);
        final double s8 = s7 + _8;
        c += DoubleTuple.roundoff(s7, _8, s8);
        final double s9 = s8 + _9;
        c += DoubleTuple.roundoff(s8, _9, s9);

        return Double.isFinite(s9) ? s9 + c : s9;
    }

    /**
     * The empty {@link FloatTuple} (arity zero).
     *
     * <p>Use {@link FloatTuple#of()} to obtain the shared instance. The constructor is package-private.
     * Because this type is public, a {@code switch} over {@link FloatTuple} can match all ten arities
     * without a {@code default} branch.</p>
     *
     * <p>{@link #reversed()} returns this instance. {@link #contains(float)} always returns
     * {@code false}, and {@link #stream()} returns an empty stream.</p>
     *
     * <p>{@link #sum()} returns {@code 0.0f},
     * {@link #sumToDouble()} returns {@code 0.0}, and
     * {@link #average()} returns an empty {@link OptionalDouble}.
     * {@link #min()}, {@link #max()}, {@link #lowerMedian()}, and {@link #median()} throw
     * {@link NoSuchElementException}.</p>
     *
     * <pre>{@code
     * FloatTuple.FloatTuple0 empty = FloatTuple.of();
     * assert empty.reversed() == empty;
     * assert empty.toOptional().isPresent();
     * }</pre>
     *
     * @see FloatTuple#of()
     */
    public static final class FloatTuple0 extends FloatTuple<FloatTuple0> implements EmptyTuple {

        /** The shared empty {@code float} tuple. */
        private static final FloatTuple0 EMPTY = new FloatTuple0();

        /**
         * Constructs an empty tuple.
         */
        FloatTuple0() {
        }

        /**
         * Returns the number of elements in this tuple, which is always {@code 0}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of().arity();   // returns 0
         * }</pre>
         *
         * @return {@code 0}
         */
        @Override
        public int arity() {
            return 0;
        }

        /**
         * Always throws {@link NoSuchElementException} because this tuple is empty.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of().min();   // throws NoSuchElementException
         * }</pre>
         *
         * @return never returns normally
         * @throws NoSuchElementException always
         * @see #max()
         */
        @Override
        public float min() throws NoSuchElementException {
            throw new NoSuchElementException("Cannot compute min() for an empty tuple");
        }

        /**
         * Always throws {@link NoSuchElementException} because this tuple is empty.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of().max();   // throws NoSuchElementException
         * }</pre>
         *
         * @return never returns normally
         * @throws NoSuchElementException always
         * @see #min()
         */
        @Override
        public float max() throws NoSuchElementException {
            throw new NoSuchElementException("Cannot compute max() for an empty tuple");
        }

        /**
         * Returns {@code 0.0f} because this tuple has no elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of().sum();   // returns 0.0f
         * }</pre>
         *
         * @return {@code 0.0f}
         * @see #sumToDouble()
         * @see #average()
         * @see FloatTuple#sum()
         */
        @Override
        public float sum() {
            return 0;
        }

        /**
         * Returns {@code 0.0} because this tuple has no elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of().sumToDouble();   // returns 0.0
         * }</pre>
         *
         * @return {@code 0.0}
         * @see #sum()
         * @see #average()
         * @see FloatTuple#sumToDouble()
         */
        @Override
        public double sumToDouble() {
            return 0d;
        }

        /**
         * Returns an empty {@link OptionalDouble} because this tuple has no elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of().average().isEmpty();   // returns true
         * }</pre>
         *
         * @return {@link OptionalDouble#empty()}
         * @see #sum()
         * @see #sumToDouble()
         * @see FloatTuple#average()
         */
        @Override
        public OptionalDouble average() {
            return OptionalDouble.empty();
        }

        /**
         * Always throws {@link NoSuchElementException} because this tuple is empty.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of().median();   // throws NoSuchElementException
         * }</pre>
         *
         * @return never returns normally
         * @throws NoSuchElementException always
         * @see #lowerMedian()
         */
        @Override
        public double median() throws NoSuchElementException {
            throw new NoSuchElementException("Cannot compute median() for an empty tuple");
        }

        /**
         * Always throws {@link NoSuchElementException} because this tuple is empty.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of().lowerMedian();   // throws NoSuchElementException
         * }</pre>
         *
         * @return never returns normally
         * @throws NoSuchElementException always
         * @see #median()
         */
        @Override
        public float lowerMedian() throws NoSuchElementException {
            throw new NoSuchElementException("Cannot compute lowerMedian() for an empty tuple");
        }

        /**
         * Returns this tuple because it has no elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple0 empty = FloatTuple.of();
         * assert empty.reversed() == empty;
         * }</pre>
         *
         * @return {@code this}
         */
        @Override
        public FloatTuple0 reversed() {
            return this;
        }

        /**
         * Returns {@code false} because this tuple has no elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of().contains(1.0f);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code false}
         */
        @Override
        public boolean contains(final float value) {
            return false;
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public float[] toArray() {
            return new float[0];
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public FloatList toList() {
            return new FloatList();
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public <E extends Exception> void forEach(final Throwables.FloatConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public FloatStream stream() {
            return FloatStream.empty();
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
            return obj instanceof FloatTuple0;
        }

        /**
         * Returns the string {@code "()"} for this empty tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of().toString();   // returns "()"
         * }</pre>
         *
         * @return {@code "()"}
         */
        @Override
        public String toString() {
            return "()";
        }

    }

    /**
     * An immutable tuple of one {@code float} value.
     *
     * <p>The public final field {@link #_1} holds the only value.
     * {@link #reversed()} returns this instance.</p>
     *
     * <p>{@link #min()}, {@link #max()}, {@link #sum()}, and {@link #lowerMedian()} return the value of {@code _1}.
     * {@link #sumToDouble()}, {@link #median()}, and {@link #average()} use its {@code double} value. All preserve negative zero.</p>
     *
     * <pre>{@code
     * FloatTuple.FloatTuple1 single = FloatTuple.of(1.0f);
     * assert single._1 == 1.0f;
     * assert single.reversed() == single;
     * }</pre>
     *
     * @see FloatTuple#of(float)
     */
    public static final class FloatTuple1 extends FloatTuple<FloatTuple1> {

        /** The only {@code float} value in this tuple. */
        public final float _1;

        /**
         * Constructs a tuple with its element set to {@code 0.0f}.
         */
        FloatTuple1() {
            this(0);
        }

        /**
         * Constructs a tuple with the specified value.
         *
         * @param _1 the only {@code float} value
         */
        FloatTuple1(final float _1) {
            this._1 = _1;
        }

        /**
         * Returns the number of elements in this tuple, which is always {@code 1}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f).arity();   // returns 1
         * }</pre>
         *
         * @return {@code 1}
         */
        @Override
        public int arity() {
            return 1;
        }

        /**
         * Returns the only element in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f).min();   // returns 1.0f
         * }</pre>
         *
         * @return {@code _1}
         * @see #max()
         */
        @Override
        public float min() {
            return _1;
        }

        /**
         * Returns the only element in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f).max();   // returns 1.0f
         * }</pre>
         *
         * @return {@code _1}
         * @see #min()
         */
        @Override
        public float max() {
            return _1;
        }

        /**
         * Returns the only element as a {@code float}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f).sum();   // returns 1.0f
         * }</pre>
         *
         * @return {@code _1}
         * @see #sumToDouble()
         * @see #average()
         * @see FloatTuple#sum()
         */
        @Override
        public float sum() {
            return _1;
        }

        /**
         * Returns the only element widened to a {@code double}, preserving negative zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f).sumToDouble();   // returns 1.0
         * }</pre>
         *
         * @return {@code (double) _1}
         * @see #sum()
         * @see #average()
         * @see FloatTuple#sumToDouble()
         */
        @Override
        public double sumToDouble() {
            return _1;
        }

        /**
         * Returns an {@link OptionalDouble} containing the only element converted to {@code double}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f).average().getAsDouble();   // returns 1.0
         * }</pre>
         *
         * @return an {@link OptionalDouble} containing the arithmetic mean
         * @see #sum()
         * @see #sumToDouble()
         * @see FloatTuple#average()
         */
        @Override
        public OptionalDouble average() {
            return OptionalDouble.of(_1);
        }

        /**
         * Returns the only element as a {@code double}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f).median();   // returns 1.0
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
         * Returns the only element.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f).lowerMedian();   // returns 1.0f
         * }</pre>
         *
         * @return {@code _1}
         * @see #median()
         */
        @Override
        public float lowerMedian() {
            return _1;
        }

        /**
         * Returns this tuple because its only element stays in place.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple1 single = FloatTuple.of(1.0f);
         * assert single.reversed() == single;
         * }</pre>
         *
         * @return {@code this}
         */
        @Override
        public FloatTuple1 reversed() {
            return this;
        }

        /**
         * Tests whether the only element equals {@code value}.
         * Matching follows {@link Float#compare(float, float)}. All NaNs match each other,
         * and negative zero is distinct from positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple1 single = FloatTuple.of(1.0f);
         * single.contains(1.0f);    // returns true
         * single.contains(10.0f);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if {@code _1} equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final float value) {
            return same(_1, value);
        }

        /**
         * Invokes {@code action} once with {@code _1}, passing the primitive value directly.
         * If the action throws, the exception propagates immediately.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple1 single = FloatTuple.of(1.0f);
         * FloatList seen = new FloatList();
         * single.forEach(seen::add);      // visits the only element
         * seen.equals(single.toList());   // returns true
         * }</pre>
         *
         * @param <E> the type of exception the action may throw
         * @param action the non-null action to invoke for the element
         * @throws IllegalArgumentException if {@code action} is {@code null}
         * @throws E if the action throws an exception
         * @see #stream()
         * @see #accept(Throwables.Consumer)
         */
        @Override
        public <E extends Exception> void forEach(final Throwables.FloatConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1);
        }

        /**
         * Returns a hash code based on the single element.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple1 single = FloatTuple.of(1.0f);
         * assert single.hashCode() == FloatTuple.of(1.0f).hashCode();
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            return 31 + elementHash(_1);
        }

        /**
         * Tests whether {@code obj} is a {@code FloatTuple1} with an equal element.
         * As in {@link Float#compare(float, float)}, all NaNs compare equal and negative zero differs from positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple1 single = FloatTuple.of(1.0f);
         * var copy = FloatTuple.of(1.0f);
         * single.equals(copy);              // returns true
         * single.equals(FloatTuple.of());   // returns false
         * }</pre>
         *
         * @param obj the object to compare with this tuple
         * @return {@code true} if the tuples are equal, otherwise {@code false}
         * @see #hashCode()
         */
        @Override
        public boolean equals(final Object obj) {
            if (this == obj) {
                return true;
            } else if (!(obj instanceof final FloatTuple1 other)) {
                return false;
            } else {
                return same(_1, other._1);
            }
        }

        /**
         * Returns the single element enclosed in parentheses.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f).toString();   // returns "(1.0)"
         * }</pre>
         *
         * @return the string representation of this tuple
         */
        @Override
        public String toString() {
            return new StringBuilder(CHARS_PER_ELEMENT).append('(').append(_1).append(')').toString();
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public float[] toArray() {
            return new float[] { _1 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public FloatList toList() {
            return FloatList.of(new float[] { _1 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public FloatStream stream() {
            return FloatStream.of(new float[] { _1 });
        }

    }

    /**
     * An immutable tuple of two {@code float} values.
     *
     * <p>The public final fields {@link #_1} and {@link #_2} hold the values in argument order.</p>
     *
     * <p>The overloads {@link #accept(Throwables.FloatBiConsumer) accept},
     * {@link #map(Throwables.FloatBiFunction) map}, and {@link #filter(Throwables.FloatBiPredicate) filter}
     * pass both primitive values as separate arguments. The inherited
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} methods pass the whole pair as one argument.</p>
     *
     * <pre>{@code
     * FloatTuple.FloatTuple2 pair = FloatTuple.of(1.0f, 2.0f);
     * assert pair.map((a, b) -> a < b);
     * assert pair.map(t -> t.arity()) == 2;
     * }</pre>
     *
     * @see FloatTuple#of(float, float)
     */
    public static final class FloatTuple2 extends FloatTuple<FloatTuple2> {

        /** The first {@code float} value in this tuple. */
        public final float _1;
        /** The second {@code float} value in this tuple. */
        public final float _2;

        /**
         * Constructs a tuple with all elements set to {@code 0.0f}.
         */
        FloatTuple2() {
            this(0, 0);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code float} value
         * @param _2 the second {@code float} value
         */
        FloatTuple2(final float _1, final float _2) {
            this._1 = _1;
            this._2 = _2;
        }

        /**
         * Returns the number of elements in this tuple, which is always {@code 2}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f, 2.0f).arity();   // returns 2
         * }</pre>
         *
         * @return {@code 2}
         */
        @Override
        public int arity() {
            return 2;
        }

        /**
         * Returns the smallest element in this tuple.
         * Any {@code NaN} produces {@code NaN}. Negative zero is less than positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(2.0f, 1.0f).min();   // returns 1.0f
         * }</pre>
         *
         * @return the smallest element
         * @see #max()
         */
        @Override
        public float min() {
            return Math.min(_1, _2);
        }

        /**
         * Returns the largest element in this tuple.
         * Any {@code NaN} produces {@code NaN}. Negative zero is less than positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(2.0f, 1.0f).max();   // returns 2.0f
         * }</pre>
         *
         * @return the largest element
         * @see #min()
         */
        @Override
        public float max() {
            return Math.max(_1, _2);
        }

        /**
         * Returns the sum of the elements as a {@code float}.
         * The total is rounded to a {@code float}. A {@code NaN} or infinities of both signs yield {@code NaN}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f, 2.0f).sum();   // returns 3.0f
         * }</pre>
         *
         * @return the sum of the elements
         * @see #sumToDouble()
         * @see #average()
         * @see FloatTuple#sum()
         */
        @Override
        public float sum() {
            // For two floats, an exponent gap of at most 25 needs at most 50 bits for the exact
            // sum. Wider gaps cannot affect float rounding. Starting at +0f preserves the result
            // of narrowing sumToDouble() even for two negative zeros.
            return 0f + _1 + _2;
        }

        /**
         * Returns the {@code double}-precision total used by {@link #average()} before division.
         * Finite {@code float} values always yield a finite {@code double} total, even when {@link #sum()} overflows.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(16_777_216f, 1f).sumToDouble();   // returns 16777217.0
         * }</pre>
         *
         * @return the {@code double}-precision total
         * @see #sum()
         * @see #average()
         * @see FloatTuple#sumToDouble()
         */
        @Override
        public double sumToDouble() {
            // Starting at positive zero keeps (-0f, -0f) consistent with longer tuples.
            return 0d + _1 + _2;
        }

        /**
         * Returns the arithmetic mean of the elements as an {@link OptionalDouble}.
         * The mean uses {@link #sumToDouble()}, so finite values yield a finite mean even if {@link #sum()} overflows.
         * For two negative zeros, the mean is positive zero and {@link #median()} is negative zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f, 2.0f).average().getAsDouble();     // returns 1.5
         * FloatTuple.of(-0.0f, -0.0f).average().getAsDouble();   // returns 0.0
         * }</pre>
         *
         * @return an {@link OptionalDouble} containing the arithmetic mean
         * @see #sum()
         * @see #sumToDouble()
         * @see FloatTuple#average()
         */
        @Override
        public OptionalDouble average() {
            return OptionalDouble.of(sumToDouble() * 0.5d);
        }

        /**
         * Returns the arithmetic mean of the two elements as a {@code double}.
         * The mean of two finite values cannot overflow. A pair of negative zeros has a negative-zero midpoint.
         * Any {@code NaN} or opposite infinities yield {@code NaN}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(2.0f, 1.0f).median();     // returns 1.5
         * FloatTuple.of(-0.0f, -0.0f).median();   // returns -0.0
         * }</pre>
         *
         * @return the statistical median
         * @see #lowerMedian()
         */
        @Override
        public double median() {
            return ((double) _1 + (double) _2) * 0.5d;
        }

        /**
         * Returns the smaller of the two elements under {@link Float#compare(float, float)}.
         * NaNs sort last, and negative zero precedes positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(2.0f, 1.0f).lowerMedian();   // returns 1.0f
         * }</pre>
         *
         * @return the lower median
         * @see #median()
         */
        @Override
        public float lowerMedian() {
            final float min = Math.min(_1, _2);
            return Float.isNaN(min) ? (Float.isNaN(_2) ? _1 : _2) : min;
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple2 pair = FloatTuple.of(1.0f, 2.0f);
         * assert pair.reversed()._1 == pair._2;
         * assert pair.reversed()._2 == pair._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_2, _1)}
         */
        @Override
        public FloatTuple2 reversed() {
            return new FloatTuple2(_2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         * Matching follows {@link Float#compare(float, float)}. All NaNs match each other,
         * and negative zero is distinct from positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple2 pair = FloatTuple.of(1.0f, 2.0f);
         * pair.contains(1.0f);    // returns true
         * pair.contains(10.0f);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final float value) {
            if (Float.isNaN(value)) {
                return Float.isNaN(_1) || Float.isNaN(_2);
            }

            // For non-NaN values, raw bit equality matches Float.compare == 0 (distinguishing -0.0f from +0.0f).
            final int bits = Float.floatToRawIntBits(value);
            return Float.floatToRawIntBits(_1) == bits || Float.floatToRawIntBits(_2) == bits;
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         * Use {@link #accept(Throwables.FloatBiConsumer) accept} to pass both elements in one call.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple2 pair = FloatTuple.of(1.0f, 2.0f);
         * FloatList seen = new FloatList();
         * pair.forEach(seen::add);      // visits the elements in order
         * seen.equals(pair.toList());   // returns true
         * }</pre>
         *
         * @param <E> the type of exception the action may throw
         * @param action the non-null action to invoke for each element
         * @throws IllegalArgumentException if {@code action} is {@code null}
         * @throws E if the action throws an exception
         * @see #stream()
         * @see #accept(Throwables.Consumer)
         * @see #accept(Throwables.FloatBiConsumer)
         */
        @Override
        public <E extends Exception> void forEach(final Throwables.FloatConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1);
            action.accept(_2);
        }

        /**
         * Invokes {@code action} once with {@code (_1, _2)} as separate primitive arguments.
         * The inherited {@link #accept(Throwables.Consumer) accept} method passes the whole pair as one argument.
         * Use {@link #forEach(Throwables.FloatConsumer) forEach} to visit each element separately.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple2 pair = FloatTuple.of(1.0f, 2.0f);
         * StringBuilder text = new StringBuilder();
         * pair.accept((a, b) -> text.append(a).append(", ").append(b));   // appends "1.0, 2.0"
         * text.toString().equals("1.0, 2.0");                             // returns true
         * }</pre>
         *
         * @param <E> the type of exception the action may throw
         * @param action the non-null action that receives both elements in tuple order
         * @throws IllegalArgumentException if {@code action} is {@code null}
         * @throws E if the action throws an exception
         * @see #accept(Throwables.Consumer)
         * @see #forEach(Throwables.FloatConsumer)
         * @see #map(Throwables.FloatBiFunction)
         * @see #filter(Throwables.FloatBiPredicate)
         */
        public <E extends Exception> void accept(final Throwables.FloatBiConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1, _2);
        }

        /**
         * Applies {@code mapper} once to {@code (_1, _2)} as separate primitive arguments.
         * The inherited {@link #map(Throwables.Function) map} method passes the whole pair as one argument.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple2 pair = FloatTuple.of(1.0f, 2.0f);
         * float sum = pair.map((a, b) -> a + b);
         * assert sum == 3.0f;
         * pair.map((a, b) -> null);   // returns null
         * }</pre>
         *
         * @param <U> the result type
         * @param <E> the type of exception the mapping function may throw
         * @param mapper the non-null mapping function that receives both elements in tuple order
         * @return the result of the mapping function, which may be {@code null}
         * @throws IllegalArgumentException if {@code mapper} is {@code null}
         * @throws E if the mapping function throws an exception
         * @see #map(Throwables.Function)
         * @see #accept(Throwables.FloatBiConsumer)
         * @see #filter(Throwables.FloatBiPredicate)
         */
        @MayReturnNull
        public <U, E extends Exception> U map(final Throwables.FloatBiFunction<? extends U, E> mapper) throws IllegalArgumentException, E {
            N.checkArgNotNull(mapper, cs.mapper);

            return mapper.apply(_1, _2);
        }

        /**
         * Tests this tuple by invoking {@code predicate} once with {@code (_1, _2)} as separate primitive arguments.
         * The inherited {@link #filter(Throwables.Predicate) filter} method passes the whole pair as one argument.
         * The result contains this tuple only if the predicate returns {@code true}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple2 pair = FloatTuple.of(1.0f, 2.0f);
         * pair.filter((a, b) -> a < b).isPresent();   // returns true
         * pair.filter((a, b) -> a > b).isEmpty();     // returns true
         * }</pre>
         *
         * @param <E> the type of exception the predicate may throw
         * @param predicate the non-null predicate that receives both elements in tuple order
         * @return an {@link Optional} containing this tuple if the predicate returns {@code true},
         *         otherwise {@link Optional#empty()}
         * @throws IllegalArgumentException if {@code predicate} is {@code null}
         * @throws E if the predicate throws an exception
         * @see #filter(Throwables.Predicate)
         * @see #accept(Throwables.FloatBiConsumer)
         * @see #map(Throwables.FloatBiFunction)
         * @see #toOptional()
         */
        public <E extends Exception> Optional<FloatTuple2> filter(final Throwables.FloatBiPredicate<E> predicate) throws IllegalArgumentException, E {
            N.checkArgNotNull(predicate, cs.predicate);

            return predicate.test(_1, _2) ? Optional.of(this) : Optional.empty();
        }

        /**
         * Returns a hash code based on the elements in tuple order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple2 pair = FloatTuple.of(1.0f, 2.0f);
         * assert pair.hashCode() == FloatTuple.of(1.0f, 2.0f).hashCode();
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            return P1 * elementHash(_1) + (P2 + elementHash(_2));
        }

        /**
         * Tests whether {@code obj} is a {@code FloatTuple2} with equal elements in the same order.
         * As in {@link Float#compare(float, float)}, all NaNs compare equal and negative zero differs from positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple2 pair = FloatTuple.of(1.0f, 2.0f);
         * var copy = FloatTuple.of(1.0f, 2.0f);
         * pair.equals(copy);              // returns true
         * pair.equals(FloatTuple.of());   // returns false
         * }</pre>
         *
         * @param obj the object to compare with this tuple
         * @return {@code true} if the tuples are equal, otherwise {@code false}
         * @see #hashCode()
         */
        @Override
        public boolean equals(final Object obj) {
            if (this == obj) {
                return true;
            } else if (!(obj instanceof final FloatTuple2 other)) {
                return false;
            } else {
                return same(_1, other._1) && same(_2, other._2);
            }
        }

        /**
         * Returns the elements in tuple order, enclosed in parentheses and separated by {@code ", "}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f, 2.0f).toString();   // returns "(1.0, 2.0)"
         * }</pre>
         *
         * @return the string representation of this tuple
         */
        @Override
        public String toString() {
            return new StringBuilder(arity() * CHARS_PER_ELEMENT).append('(').append(_1).append(", ").append(_2).append(')').toString();
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public float[] toArray() {
            return new float[] { _1, _2 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public FloatList toList() {
            return FloatList.of(new float[] { _1, _2 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public FloatStream stream() {
            return FloatStream.of(new float[] { _1, _2 });
        }

    }

    /**
     * An immutable tuple of three {@code float} values.
     *
     * <p>The public final fields {@link #_1}, {@link #_2}, and {@link #_3} hold the values in argument order.</p>
     *
     * <p>The overloads {@link #accept(Throwables.FloatTriConsumer) accept},
     * {@link #map(Throwables.FloatTriFunction) map}, and {@link #filter(Throwables.FloatTriPredicate) filter}
     * pass all three primitive values as separate arguments. The inherited
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} methods pass the whole triple as one argument.</p>
     *
     * <pre>{@code
     * FloatTuple.FloatTuple3 triple = FloatTuple.of(1.0f, 2.0f, 3.0f);
     * assert triple.map((a, b, c) -> a < b && b < c);
     * assert triple.map(t -> t.arity()) == 3;
     * }</pre>
     *
     * @see FloatTuple#of(float, float, float)
     */
    public static final class FloatTuple3 extends FloatTuple<FloatTuple3> {

        /** The first {@code float} value in this tuple. */
        public final float _1;
        /** The second {@code float} value in this tuple. */
        public final float _2;
        /** The third {@code float} value in this tuple. */
        public final float _3;

        /**
         * Constructs a tuple with all elements set to {@code 0.0f}.
         */
        FloatTuple3() {
            this(0, 0, 0);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code float} value
         * @param _2 the second {@code float} value
         * @param _3 the third {@code float} value
         */
        FloatTuple3(final float _1, final float _2, final float _3) {
            this._1 = _1;
            this._2 = _2;
            this._3 = _3;
        }

        /**
         * Returns the number of elements in this tuple, which is always {@code 3}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f, 2.0f, 3.0f).arity();   // returns 3
         * }</pre>
         *
         * @return {@code 3}
         */
        @Override
        public int arity() {
            return 3;
        }

        /**
         * Returns the smallest element in this tuple.
         * Any {@code NaN} produces {@code NaN}. Negative zero is less than positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(3.0f, 2.0f, 1.0f).min();   // returns 1.0f
         * }</pre>
         *
         * @return the smallest element
         * @see #max()
         */
        @Override
        public float min() {
            return Math.min(Math.min(_1, _2), _3);
        }

        /**
         * Returns the largest element in this tuple.
         * Any {@code NaN} produces {@code NaN}. Negative zero is less than positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(3.0f, 2.0f, 1.0f).max();   // returns 3.0f
         * }</pre>
         *
         * @return the largest element
         * @see #min()
         */
        @Override
        public float max() {
            return Math.max(Math.max(_1, _2), _3);
        }

        /**
         * Returns the sum of the elements as a {@code float}.
         * The total is rounded to a {@code float}. A {@code NaN} or infinities of both signs yield {@code NaN}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f, 2.0f, 3.0f).sum();          // returns 6.0f
         * FloatTuple.of(1.0f, 1.0E38f, -1.0E38f).sum();   // returns 1.0f
         * }</pre>
         *
         * @return the sum of the elements
         * @see #sumToDouble()
         * @see #average()
         * @see FloatTuple#sum()
         */
        @Override
        public float sum() {
            return (float) sumToDouble();
        }

        /**
         * Returns the compensated {@code double}-precision total used by {@link #average()} before division.
         * Finite {@code float} values always yield a finite {@code double} total, even when {@link #sum()} overflows.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f, 2.0f, 3.0f).sumToDouble();   // returns 6.0
         * }</pre>
         *
         * @return the {@code double}-precision total
         * @see #sum()
         * @see #average()
         * @see FloatTuple#sumToDouble()
         */
        @Override
        public double sumToDouble() {
            return compensatedSum(_1, _2, _3);
        }

        /**
         * Returns the arithmetic mean of the elements as an {@link OptionalDouble}.
         * The mean uses {@link #sumToDouble()}, so finite values yield a finite mean even if {@link #sum()} overflows.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f, 2.0f, 3.0f).average().getAsDouble();   // returns 2.0
         * }</pre>
         *
         * @return an {@link OptionalDouble} containing the arithmetic mean
         * @see #sum()
         * @see #sumToDouble()
         * @see FloatTuple#average()
         */
        @Override
        public OptionalDouble average() {
            return OptionalDouble.of(sumToDouble() / 3d);
        }

        /**
         * Returns the middle element in sorted order, converted to {@code double}.
         * Ordering follows {@link Float#compare(float, float)}. NaNs sort last, and negative zero precedes positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(3.0f, 2.0f, 1.0f).median();   // returns 2.0
         * }</pre>
         *
         * @return the statistical median
         * @see #lowerMedian()
         */
        @Override
        public double median() {
            return FloatingMedian.of(_1, _2, _3);
        }

        /**
         * Returns the middle element in sorted order.
         * Ordering follows {@link Float#compare(float, float)}. NaNs sort last, and negative zero precedes positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(3.0f, 2.0f, 1.0f).lowerMedian();   // returns 2.0f
         * }</pre>
         *
         * @return the lower median
         * @see #median()
         */
        @Override
        public float lowerMedian() {
            return FloatingMedian.of(_1, _2, _3);
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple3 triple = FloatTuple.of(1.0f, 2.0f, 3.0f);
         * assert triple.reversed()._1 == triple._3;
         * assert triple.reversed()._3 == triple._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_3, _2, _1)}
         */
        @Override
        public FloatTuple3 reversed() {
            return new FloatTuple3(_3, _2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         * Matching follows {@link Float#compare(float, float)}. All NaNs match each other,
         * and negative zero is distinct from positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple3 triple = FloatTuple.of(1.0f, 2.0f, 3.0f);
         * triple.contains(1.0f);    // returns true
         * triple.contains(10.0f);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final float value) {
            if (Float.isNaN(value)) {
                return Float.isNaN(_1) || Float.isNaN(_2) || Float.isNaN(_3);
            }

            // For non-NaN values, raw bit equality matches Float.compare == 0 (distinguishing -0.0f from +0.0f).
            final int bits = Float.floatToRawIntBits(value);
            return Float.floatToRawIntBits(_1) == bits || Float.floatToRawIntBits(_2) == bits || Float.floatToRawIntBits(_3) == bits;
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         * Use {@link #accept(Throwables.FloatTriConsumer) accept} to pass all three elements in one call.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple3 triple = FloatTuple.of(1.0f, 2.0f, 3.0f);
         * FloatList seen = new FloatList();
         * triple.forEach(seen::add);      // visits the elements in order
         * seen.equals(triple.toList());   // returns true
         * }</pre>
         *
         * @param <E> the type of exception the action may throw
         * @param action the non-null action to invoke for each element
         * @throws IllegalArgumentException if {@code action} is {@code null}
         * @throws E if the action throws an exception
         * @see #stream()
         * @see #accept(Throwables.Consumer)
         * @see #accept(Throwables.FloatTriConsumer)
         */
        @Override
        public <E extends Exception> void forEach(final Throwables.FloatConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1);
            action.accept(_2);
            action.accept(_3);
        }

        /**
         * Invokes {@code action} once with {@code (_1, _2, _3)} as separate primitive arguments.
         * The inherited {@link #accept(Throwables.Consumer) accept} method passes the whole triple as one argument.
         * Use {@link #forEach(Throwables.FloatConsumer) forEach} to visit each element separately.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple3 triple = FloatTuple.of(1.0f, 2.0f, 3.0f);
         * StringBuilder text = new StringBuilder();
         * triple.accept((a, b, c) -> text.append(a).append(", ").append(b).append(", ").append(c));   // appends "1.0, 2.0, 3.0"
         * text.toString().equals("1.0, 2.0, 3.0");                                                    // returns true
         * }</pre>
         *
         * @param <E> the type of exception the action may throw
         * @param action the non-null action that receives the three elements in tuple order
         * @throws IllegalArgumentException if {@code action} is {@code null}
         * @throws E if the action throws an exception
         * @see #accept(Throwables.Consumer)
         * @see #forEach(Throwables.FloatConsumer)
         * @see #map(Throwables.FloatTriFunction)
         * @see #filter(Throwables.FloatTriPredicate)
         */
        public <E extends Exception> void accept(final Throwables.FloatTriConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1, _2, _3);
        }

        /**
         * Applies {@code mapper} once to {@code (_1, _2, _3)} as separate primitive arguments.
         * The inherited {@link #map(Throwables.Function) map} method passes the whole triple as one argument.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple3 triple = FloatTuple.of(1.0f, 2.0f, 3.0f);
         * float sum = triple.map((a, b, c) -> a + b + c);
         * assert sum == 6.0f;
         * triple.map((a, b, c) -> null);   // returns null
         * }</pre>
         *
         * @param <U> the result type
         * @param <E> the type of exception the mapping function may throw
         * @param mapper the non-null mapping function that receives the three elements in tuple order
         * @return the result of the mapping function, which may be {@code null}
         * @throws IllegalArgumentException if {@code mapper} is {@code null}
         * @throws E if the mapping function throws an exception
         * @see #map(Throwables.Function)
         * @see #accept(Throwables.FloatTriConsumer)
         * @see #filter(Throwables.FloatTriPredicate)
         */
        @MayReturnNull
        public <U, E extends Exception> U map(final Throwables.FloatTriFunction<? extends U, E> mapper) throws IllegalArgumentException, E {
            N.checkArgNotNull(mapper, cs.mapper);

            return mapper.apply(_1, _2, _3);
        }

        /**
         * Tests this tuple by invoking {@code predicate} once with {@code (_1, _2, _3)} as separate primitive arguments.
         * The inherited {@link #filter(Throwables.Predicate) filter} method passes the whole triple as one argument.
         * The result contains this tuple only if the predicate returns {@code true}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple3 triple = FloatTuple.of(1.0f, 2.0f, 3.0f);
         * triple.filter((a, b, c) -> a < b && b < c).isPresent();   // returns true
         * triple.filter((a, b, c) -> a > b && b > c).isEmpty();     // returns true
         * }</pre>
         *
         * @param <E> the type of exception the predicate may throw
         * @param predicate the non-null predicate that receives the three elements in tuple order
         * @return an {@link Optional} containing this tuple if the predicate returns {@code true},
         *         otherwise {@link Optional#empty()}
         * @throws IllegalArgumentException if {@code predicate} is {@code null}
         * @throws E if the predicate throws an exception
         * @see #filter(Throwables.Predicate)
         * @see #accept(Throwables.FloatTriConsumer)
         * @see #map(Throwables.FloatTriFunction)
         * @see #toOptional()
         */
        public <E extends Exception> Optional<FloatTuple3> filter(final Throwables.FloatTriPredicate<E> predicate) throws IllegalArgumentException, E {
            N.checkArgNotNull(predicate, cs.predicate);

            return predicate.test(_1, _2, _3) ? Optional.of(this) : Optional.empty();
        }

        /**
         * Returns a hash code based on the elements in tuple order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple3 triple = FloatTuple.of(1.0f, 2.0f, 3.0f);
         * assert triple.hashCode() == FloatTuple.of(1.0f, 2.0f, 3.0f).hashCode();
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            return (P2 * elementHash(_1) + P1 * elementHash(_2)) + (P3 + elementHash(_3));
        }

        /**
         * Tests whether {@code obj} is a {@code FloatTuple3} with equal elements in the same order.
         * As in {@link Float#compare(float, float)}, all NaNs compare equal and negative zero differs from positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple3 triple = FloatTuple.of(1.0f, 2.0f, 3.0f);
         * var copy = FloatTuple.of(1.0f, 2.0f, 3.0f);
         * triple.equals(copy);              // returns true
         * triple.equals(FloatTuple.of());   // returns false
         * }</pre>
         *
         * @param obj the object to compare with this tuple
         * @return {@code true} if the tuples are equal, otherwise {@code false}
         * @see #hashCode()
         */
        @Override
        public boolean equals(final Object obj) {
            if (this == obj) {
                return true;
            } else if (!(obj instanceof final FloatTuple3 other)) {
                return false;
            } else {
                return same(_1, other._1) && same(_2, other._2) && same(_3, other._3);
            }
        }

        /**
         * Returns the elements in tuple order, enclosed in parentheses and separated by {@code ", "}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f, 2.0f, 3.0f).toString();   // returns "(1.0, 2.0, 3.0)"
         * }</pre>
         *
         * @return the string representation of this tuple
         */
        @Override
        public String toString() {
            return new StringBuilder(arity() * CHARS_PER_ELEMENT).append('(').append(_1).append(", ").append(_2).append(", ").append(_3).append(')').toString();
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public float[] toArray() {
            return new float[] { _1, _2, _3 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public FloatList toList() {
            return FloatList.of(new float[] { _1, _2, _3 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public FloatStream stream() {
            return FloatStream.of(new float[] { _1, _2, _3 });
        }

    }

    /**
     * An immutable tuple of four {@code float} values.
     *
     * <p>The public final fields {@link #_1} through {@link #_4} hold the values in argument order.
     * Use {@link #forEach(Throwables.FloatConsumer) forEach} or {@link #stream()} to visit individual values.
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} operate on the whole tuple.</p>
     *
     * <pre>{@code
     * FloatTuple.FloatTuple4 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f);
     * assert tuple._1 == 1.0f;
     * assert tuple.reversed()._1 == tuple._4;
     * }</pre>
     *
     * @see FloatTuple#of(float, float, float, float)
     */
    public static final class FloatTuple4 extends FloatTuple<FloatTuple4> {

        /** The first {@code float} value in this tuple. */
        public final float _1;
        /** The second {@code float} value in this tuple. */
        public final float _2;
        /** The third {@code float} value in this tuple. */
        public final float _3;
        /** The fourth {@code float} value in this tuple. */
        public final float _4;

        /**
         * Constructs a tuple with all elements set to {@code 0.0f}.
         */
        FloatTuple4() {
            this(0, 0, 0, 0);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code float} value
         * @param _2 the second {@code float} value
         * @param _3 the third {@code float} value
         * @param _4 the fourth {@code float} value
         */
        FloatTuple4(final float _1, final float _2, final float _3, final float _4) {
            this._1 = _1;
            this._2 = _2;
            this._3 = _3;
            this._4 = _4;
        }

        /**
         * Returns the number of elements in this tuple, which is always {@code 4}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f).arity();   // returns 4
         * }</pre>
         *
         * @return {@code 4}
         */
        @Override
        public int arity() {
            return 4;
        }

        /**
         * Returns the smallest element in this tuple.
         * Any {@code NaN} produces {@code NaN}. Negative zero is less than positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(4.0f, 3.0f, 2.0f, 1.0f).min();   // returns 1.0f
         * }</pre>
         *
         * @return the smallest element
         * @see #max()
         */
        @Override
        public float min() {
            return Math.min(Math.min(_1, _2), Math.min(_3, _4));
        }

        /**
         * Returns the largest element in this tuple.
         * Any {@code NaN} produces {@code NaN}. Negative zero is less than positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(4.0f, 3.0f, 2.0f, 1.0f).max();   // returns 4.0f
         * }</pre>
         *
         * @return the largest element
         * @see #min()
         */
        @Override
        public float max() {
            return Math.max(Math.max(_1, _2), Math.max(_3, _4));
        }

        /**
         * Returns the sum of the elements as a {@code float}.
         * The total is rounded to a {@code float}. A {@code NaN} or infinities of both signs yield {@code NaN}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f).sum();   // returns 10.0f
         * }</pre>
         *
         * @return the sum of the elements
         * @see #sumToDouble()
         * @see #average()
         * @see FloatTuple#sum()
         */
        @Override
        public float sum() {
            return (float) sumToDouble();
        }

        /**
         * Returns the compensated {@code double}-precision total used by {@link #average()} before division.
         * Finite {@code float} values always yield a finite {@code double} total, even when {@link #sum()} overflows.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f).sumToDouble();   // returns 10.0
         * }</pre>
         *
         * @return the {@code double}-precision total
         * @see #sum()
         * @see #average()
         * @see FloatTuple#sumToDouble()
         */
        @Override
        public double sumToDouble() {
            return compensatedSum(_1, _2, _3, _4);
        }

        /**
         * Returns the arithmetic mean of the elements as an {@link OptionalDouble}.
         * The mean uses {@link #sumToDouble()}, so finite values yield a finite mean even if {@link #sum()} overflows.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f).average().getAsDouble();   // returns 2.5
         * }</pre>
         *
         * @return an {@link OptionalDouble} containing the arithmetic mean
         * @see #sum()
         * @see #sumToDouble()
         * @see FloatTuple#average()
         */
        @Override
        public OptionalDouble average() {
            return OptionalDouble.of(sumToDouble() * 0.25d);
        }

        /**
         * Returns the arithmetic mean of the two middle elements in sorted order as a {@code double}.
         * Ordering follows {@link Float#compare(float, float)}. NaNs sort last, and negative zero precedes positive zero.
         * The mean of two finite values cannot overflow. Opposite infinities yield {@code NaN}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(4.0f, 3.0f, 2.0f, 1.0f).median();   // returns 2.5
         * }</pre>
         *
         * @return the statistical median
         * @see #lowerMedian()
         */
        @Override
        public double median() {
            return FloatingMedian.of(_1, _2, _3, _4);
        }

        /**
         * Returns the lower of the two middle elements in sorted order.
         * Ordering follows {@link Float#compare(float, float)}. NaNs sort last, and negative zero precedes positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(4.0f, 3.0f, 2.0f, 1.0f).lowerMedian();   // returns 2.0f
         * }</pre>
         *
         * @return the lower median
         * @see #median()
         */
        @Override
        public float lowerMedian() {
            return FloatingMedian.lower(_1, _2, _3, _4);
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple4 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f);
         * assert tuple.reversed()._1 == tuple._4;
         * assert tuple.reversed()._4 == tuple._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_4, _3, _2, _1)}
         */
        @Override
        public FloatTuple4 reversed() {
            return new FloatTuple4(_4, _3, _2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         * Matching follows {@link Float#compare(float, float)}. All NaNs match each other,
         * and negative zero is distinct from positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple4 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f);
         * tuple.contains(1.0f);    // returns true
         * tuple.contains(10.0f);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final float value) {
            if (Float.isNaN(value)) {
                return Float.isNaN(_1) || Float.isNaN(_2) || Float.isNaN(_3) || Float.isNaN(_4);
            }

            // For non-NaN values, raw bit equality matches Float.compare == 0 (distinguishing -0.0f from +0.0f).
            final int bits = Float.floatToRawIntBits(value);
            return Float.floatToRawIntBits(_1) == bits || Float.floatToRawIntBits(_2) == bits || Float.floatToRawIntBits(_3) == bits
                    || Float.floatToRawIntBits(_4) == bits;
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple4 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f);
         * FloatList seen = new FloatList();
         * tuple.forEach(seen::add);      // visits the elements in order
         * seen.equals(tuple.toList());   // returns true
         * }</pre>
         *
         * @param <E> the type of exception the action may throw
         * @param action the non-null action to invoke for each element
         * @throws IllegalArgumentException if {@code action} is {@code null}
         * @throws E if the action throws an exception
         * @see #stream()
         * @see #accept(Throwables.Consumer)
         */
        @Override
        public <E extends Exception> void forEach(final Throwables.FloatConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1);
            action.accept(_2);
            action.accept(_3);
            action.accept(_4);
        }

        /**
         * Returns a hash code based on the elements in tuple order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple4 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f);
         * assert tuple.hashCode() == FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f).hashCode();
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            return (P3 * elementHash(_1) + P2 * elementHash(_2)) + (P1 * elementHash(_3) + (P4 + elementHash(_4)));
        }

        /**
         * Tests whether {@code obj} is a {@code FloatTuple4} with equal elements in the same order.
         * As in {@link Float#compare(float, float)}, all NaNs compare equal and negative zero differs from positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple4 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f);
         * var copy = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f);
         * tuple.equals(copy);              // returns true
         * tuple.equals(FloatTuple.of());   // returns false
         * }</pre>
         *
         * @param obj the object to compare with this tuple
         * @return {@code true} if the tuples are equal, otherwise {@code false}
         * @see #hashCode()
         */
        @Override
        public boolean equals(final Object obj) {
            if (this == obj) {
                return true;
            } else if (!(obj instanceof final FloatTuple4 other)) {
                return false;
            } else {
                return same(_1, other._1) && same(_2, other._2) && same(_3, other._3) && same(_4, other._4);
            }
        }

        /**
         * Returns the elements in tuple order, enclosed in parentheses and separated by {@code ", "}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f).toString();   // returns "(1.0, 2.0, 3.0, 4.0)"
         * }</pre>
         *
         * @return the string representation of this tuple
         */
        @Override
        public String toString() {
            return new StringBuilder(arity() * CHARS_PER_ELEMENT).append('(')
                    .append(_1)
                    .append(", ")
                    .append(_2)
                    .append(", ")
                    .append(_3)
                    .append(", ")
                    .append(_4)
                    .append(')')
                    .toString();
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public float[] toArray() {
            return new float[] { _1, _2, _3, _4 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public FloatList toList() {
            return FloatList.of(new float[] { _1, _2, _3, _4 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public FloatStream stream() {
            return FloatStream.of(new float[] { _1, _2, _3, _4 });
        }

    }

    /**
     * An immutable tuple of five {@code float} values.
     *
     * <p>The public final fields {@link #_1} through {@link #_5} hold the values in argument order.
     * Use {@link #forEach(Throwables.FloatConsumer) forEach} or {@link #stream()} to visit individual values.
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} operate on the whole tuple.</p>
     *
     * <pre>{@code
     * FloatTuple.FloatTuple5 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f);
     * assert tuple._1 == 1.0f;
     * assert tuple.reversed()._1 == tuple._5;
     * }</pre>
     *
     * @see FloatTuple#of(float, float, float, float, float)
     */
    public static final class FloatTuple5 extends FloatTuple<FloatTuple5> {

        /** The first {@code float} value in this tuple. */
        public final float _1;
        /** The second {@code float} value in this tuple. */
        public final float _2;
        /** The third {@code float} value in this tuple. */
        public final float _3;
        /** The fourth {@code float} value in this tuple. */
        public final float _4;
        /** The fifth {@code float} value in this tuple. */
        public final float _5;

        /**
         * Constructs a tuple with all elements set to {@code 0.0f}.
         */
        FloatTuple5() {
            this(0, 0, 0, 0, 0);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code float} value
         * @param _2 the second {@code float} value
         * @param _3 the third {@code float} value
         * @param _4 the fourth {@code float} value
         * @param _5 the fifth {@code float} value
         */
        FloatTuple5(final float _1, final float _2, final float _3, final float _4, final float _5) {
            this._1 = _1;
            this._2 = _2;
            this._3 = _3;
            this._4 = _4;
            this._5 = _5;
        }

        /**
         * Returns the number of elements in this tuple, which is always {@code 5}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f).arity();   // returns 5
         * }</pre>
         *
         * @return {@code 5}
         */
        @Override
        public int arity() {
            return 5;
        }

        /**
         * Returns the smallest element in this tuple.
         * Any {@code NaN} produces {@code NaN}. Negative zero is less than positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(5.0f, 4.0f, 3.0f, 2.0f, 1.0f).min();   // returns 1.0f
         * }</pre>
         *
         * @return the smallest element
         * @see #max()
         */
        @Override
        public float min() {
            return Math.min(Math.min(Math.min(_1, _2), Math.min(_3, _4)), _5);
        }

        /**
         * Returns the largest element in this tuple.
         * Any {@code NaN} produces {@code NaN}. Negative zero is less than positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(5.0f, 4.0f, 3.0f, 2.0f, 1.0f).max();   // returns 5.0f
         * }</pre>
         *
         * @return the largest element
         * @see #min()
         */
        @Override
        public float max() {
            return Math.max(Math.max(Math.max(_1, _2), Math.max(_3, _4)), _5);
        }

        /**
         * Returns the sum of the elements as a {@code float}.
         * The total is rounded to a {@code float}. A {@code NaN} or infinities of both signs yield {@code NaN}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f).sum();   // returns 15.0f
         * }</pre>
         *
         * @return the sum of the elements
         * @see #sumToDouble()
         * @see #average()
         * @see FloatTuple#sum()
         */
        @Override
        public float sum() {
            return (float) sumToDouble();
        }

        /**
         * Returns the compensated {@code double}-precision total used by {@link #average()} before division.
         * Finite {@code float} values always yield a finite {@code double} total, even when {@link #sum()} overflows.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f).sumToDouble();   // returns 15.0
         * }</pre>
         *
         * @return the {@code double}-precision total
         * @see #sum()
         * @see #average()
         * @see FloatTuple#sumToDouble()
         */
        @Override
        public double sumToDouble() {
            return compensatedSum(_1, _2, _3, _4, _5);
        }

        /**
         * Returns the arithmetic mean of the elements as an {@link OptionalDouble}.
         * The mean uses {@link #sumToDouble()}, so finite values yield a finite mean even if {@link #sum()} overflows.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f).average().getAsDouble();   // returns 3.0
         * }</pre>
         *
         * @return an {@link OptionalDouble} containing the arithmetic mean
         * @see #sum()
         * @see #sumToDouble()
         * @see FloatTuple#average()
         */
        @Override
        public OptionalDouble average() {
            return OptionalDouble.of(sumToDouble() / 5d);
        }

        /**
         * Returns the middle element in sorted order, converted to {@code double}.
         * Ordering follows {@link Float#compare(float, float)}. NaNs sort last, and negative zero precedes positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(5.0f, 4.0f, 3.0f, 2.0f, 1.0f).median();   // returns 3.0
         * }</pre>
         *
         * @return the statistical median
         * @see #lowerMedian()
         */
        @Override
        public double median() {
            return FloatingMedian.of(_1, _2, _3, _4, _5);
        }

        /**
         * Returns the middle element in sorted order.
         * Ordering follows {@link Float#compare(float, float)}. NaNs sort last, and negative zero precedes positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(5.0f, 4.0f, 3.0f, 2.0f, 1.0f).lowerMedian();   // returns 3.0f
         * }</pre>
         *
         * @return the lower median
         * @see #median()
         */
        @Override
        public float lowerMedian() {
            return FloatingMedian.of(_1, _2, _3, _4, _5);
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple5 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f);
         * assert tuple.reversed()._1 == tuple._5;
         * assert tuple.reversed()._5 == tuple._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_5, _4, _3, _2, _1)}
         */
        @Override
        public FloatTuple5 reversed() {
            return new FloatTuple5(_5, _4, _3, _2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         * Matching follows {@link Float#compare(float, float)}. All NaNs match each other,
         * and negative zero is distinct from positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple5 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f);
         * tuple.contains(1.0f);    // returns true
         * tuple.contains(10.0f);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final float value) {
            if (Float.isNaN(value)) {
                return Float.isNaN(_1) || Float.isNaN(_2) || Float.isNaN(_3) || Float.isNaN(_4) || Float.isNaN(_5);
            }

            // For non-NaN values, raw bit equality matches Float.compare == 0 (distinguishing -0.0f from +0.0f).
            final int bits = Float.floatToRawIntBits(value);
            return Float.floatToRawIntBits(_1) == bits || Float.floatToRawIntBits(_2) == bits || Float.floatToRawIntBits(_3) == bits
                    || Float.floatToRawIntBits(_4) == bits || Float.floatToRawIntBits(_5) == bits;
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple5 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f);
         * FloatList seen = new FloatList();
         * tuple.forEach(seen::add);      // visits the elements in order
         * seen.equals(tuple.toList());   // returns true
         * }</pre>
         *
         * @param <E> the type of exception the action may throw
         * @param action the non-null action to invoke for each element
         * @throws IllegalArgumentException if {@code action} is {@code null}
         * @throws E if the action throws an exception
         * @see #stream()
         * @see #accept(Throwables.Consumer)
         */
        @Override
        public <E extends Exception> void forEach(final Throwables.FloatConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1);
            action.accept(_2);
            action.accept(_3);
            action.accept(_4);
            action.accept(_5);
        }

        /**
         * Returns a hash code based on the elements in tuple order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple5 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f);
         * assert tuple.hashCode() == FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f).hashCode();
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            return ((P4 * elementHash(_1) + P3 * elementHash(_2)) + (P2 * elementHash(_3) + P1 * elementHash(_4))) + (P5 + elementHash(_5));
        }

        /**
         * Tests whether {@code obj} is a {@code FloatTuple5} with equal elements in the same order.
         * As in {@link Float#compare(float, float)}, all NaNs compare equal and negative zero differs from positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple5 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f);
         * var copy = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f);
         * tuple.equals(copy);              // returns true
         * tuple.equals(FloatTuple.of());   // returns false
         * }</pre>
         *
         * @param obj the object to compare with this tuple
         * @return {@code true} if the tuples are equal, otherwise {@code false}
         * @see #hashCode()
         */
        @Override
        public boolean equals(final Object obj) {
            if (this == obj) {
                return true;
            } else if (!(obj instanceof final FloatTuple5 other)) {
                return false;
            } else {
                return same(_1, other._1) && same(_2, other._2) && same(_3, other._3) && same(_4, other._4) && same(_5, other._5);
            }
        }

        /**
         * Returns the elements in tuple order, enclosed in parentheses and separated by {@code ", "}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f).toString();   // returns "(1.0, 2.0, 3.0, 4.0, 5.0)"
         * }</pre>
         *
         * @return the string representation of this tuple
         */
        @Override
        public String toString() {
            return new StringBuilder(arity() * CHARS_PER_ELEMENT).append('(')
                    .append(_1)
                    .append(", ")
                    .append(_2)
                    .append(", ")
                    .append(_3)
                    .append(", ")
                    .append(_4)
                    .append(", ")
                    .append(_5)
                    .append(')')
                    .toString();
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public float[] toArray() {
            return new float[] { _1, _2, _3, _4, _5 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public FloatList toList() {
            return FloatList.of(new float[] { _1, _2, _3, _4, _5 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public FloatStream stream() {
            return FloatStream.of(new float[] { _1, _2, _3, _4, _5 });
        }

    }

    /**
     * An immutable tuple of six {@code float} values.
     *
     * <p>The public final fields {@link #_1} through {@link #_6} hold the values in argument order.
     * Use {@link #forEach(Throwables.FloatConsumer) forEach} or {@link #stream()} to visit individual values.
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} operate on the whole tuple.</p>
     *
     * <pre>{@code
     * FloatTuple.FloatTuple6 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f);
     * assert tuple._1 == 1.0f;
     * assert tuple.reversed()._1 == tuple._6;
     * }</pre>
     *
     * @see FloatTuple#of(float, float, float, float, float, float)
     */
    public static final class FloatTuple6 extends FloatTuple<FloatTuple6> {

        /** The first {@code float} value in this tuple. */
        public final float _1;
        /** The second {@code float} value in this tuple. */
        public final float _2;
        /** The third {@code float} value in this tuple. */
        public final float _3;
        /** The fourth {@code float} value in this tuple. */
        public final float _4;
        /** The fifth {@code float} value in this tuple. */
        public final float _5;
        /** The sixth {@code float} value in this tuple. */
        public final float _6;

        /**
         * Constructs a tuple with all elements set to {@code 0.0f}.
         */
        FloatTuple6() {
            this(0, 0, 0, 0, 0, 0);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code float} value
         * @param _2 the second {@code float} value
         * @param _3 the third {@code float} value
         * @param _4 the fourth {@code float} value
         * @param _5 the fifth {@code float} value
         * @param _6 the sixth {@code float} value
         */
        FloatTuple6(final float _1, final float _2, final float _3, final float _4, final float _5, final float _6) {
            this._1 = _1;
            this._2 = _2;
            this._3 = _3;
            this._4 = _4;
            this._5 = _5;
            this._6 = _6;
        }

        /**
         * Returns the number of elements in this tuple, which is always {@code 6}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f).arity();   // returns 6
         * }</pre>
         *
         * @return {@code 6}
         */
        @Override
        public int arity() {
            return 6;
        }

        /**
         * Returns the smallest element in this tuple.
         * Any {@code NaN} produces {@code NaN}. Negative zero is less than positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(6.0f, 5.0f, 4.0f, 3.0f, 2.0f, 1.0f).min();   // returns 1.0f
         * }</pre>
         *
         * @return the smallest element
         * @see #max()
         */
        @Override
        public float min() {
            return Math.min(Math.min(Math.min(_1, _2), Math.min(_3, _4)), Math.min(_5, _6));
        }

        /**
         * Returns the largest element in this tuple.
         * Any {@code NaN} produces {@code NaN}. Negative zero is less than positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(6.0f, 5.0f, 4.0f, 3.0f, 2.0f, 1.0f).max();   // returns 6.0f
         * }</pre>
         *
         * @return the largest element
         * @see #min()
         */
        @Override
        public float max() {
            return Math.max(Math.max(Math.max(_1, _2), Math.max(_3, _4)), Math.max(_5, _6));
        }

        /**
         * Returns the sum of the elements as a {@code float}.
         * The total is rounded to a {@code float}. A {@code NaN} or infinities of both signs yield {@code NaN}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f).sum();   // returns 21.0f
         * }</pre>
         *
         * @return the sum of the elements
         * @see #sumToDouble()
         * @see #average()
         * @see FloatTuple#sum()
         */
        @Override
        public float sum() {
            return (float) sumToDouble();
        }

        /**
         * Returns the compensated {@code double}-precision total used by {@link #average()} before division.
         * Finite {@code float} values always yield a finite {@code double} total, even when {@link #sum()} overflows.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f).sumToDouble();   // returns 21.0
         * }</pre>
         *
         * @return the {@code double}-precision total
         * @see #sum()
         * @see #average()
         * @see FloatTuple#sumToDouble()
         */
        @Override
        public double sumToDouble() {
            return compensatedSum(_1, _2, _3, _4, _5, _6);
        }

        /**
         * Returns the arithmetic mean of the elements as an {@link OptionalDouble}.
         * The mean uses {@link #sumToDouble()}, so finite values yield a finite mean even if {@link #sum()} overflows.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f).average().getAsDouble();   // returns 3.5
         * }</pre>
         *
         * @return an {@link OptionalDouble} containing the arithmetic mean
         * @see #sum()
         * @see #sumToDouble()
         * @see FloatTuple#average()
         */
        @Override
        public OptionalDouble average() {
            return OptionalDouble.of(sumToDouble() / 6d);
        }

        /**
         * Returns the arithmetic mean of the two middle elements in sorted order as a {@code double}.
         * Ordering follows {@link Float#compare(float, float)}. NaNs sort last, and negative zero precedes positive zero.
         * The mean of two finite values cannot overflow. Opposite infinities yield {@code NaN}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(6.0f, 5.0f, 4.0f, 3.0f, 2.0f, 1.0f).median();   // returns 3.5
         * }</pre>
         *
         * @return the statistical median
         * @see #lowerMedian()
         */
        @Override
        public double median() {
            return FloatingMedian.of(_1, _2, _3, _4, _5, _6);
        }

        /**
         * Returns the lower of the two middle elements in sorted order.
         * Ordering follows {@link Float#compare(float, float)}. NaNs sort last, and negative zero precedes positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(6.0f, 5.0f, 4.0f, 3.0f, 2.0f, 1.0f).lowerMedian();   // returns 3.0f
         * }</pre>
         *
         * @return the lower median
         * @see #median()
         */
        @Override
        public float lowerMedian() {
            return FloatingMedian.lower(_1, _2, _3, _4, _5, _6);
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple6 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f);
         * assert tuple.reversed()._1 == tuple._6;
         * assert tuple.reversed()._6 == tuple._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_6, _5, _4, _3, _2, _1)}
         */
        @Override
        public FloatTuple6 reversed() {
            return new FloatTuple6(_6, _5, _4, _3, _2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         * Matching follows {@link Float#compare(float, float)}. All NaNs match each other,
         * and negative zero is distinct from positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple6 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f);
         * tuple.contains(1.0f);    // returns true
         * tuple.contains(10.0f);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final float value) {
            if (Float.isNaN(value)) {
                return Float.isNaN(_1) || Float.isNaN(_2) || Float.isNaN(_3) || Float.isNaN(_4) || Float.isNaN(_5) || Float.isNaN(_6);
            }

            // For non-NaN values, raw bit equality matches Float.compare == 0 (distinguishing -0.0f from +0.0f).
            final int bits = Float.floatToRawIntBits(value);
            return Float.floatToRawIntBits(_1) == bits || Float.floatToRawIntBits(_2) == bits || Float.floatToRawIntBits(_3) == bits
                    || Float.floatToRawIntBits(_4) == bits || Float.floatToRawIntBits(_5) == bits || Float.floatToRawIntBits(_6) == bits;
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple6 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f);
         * FloatList seen = new FloatList();
         * tuple.forEach(seen::add);      // visits the elements in order
         * seen.equals(tuple.toList());   // returns true
         * }</pre>
         *
         * @param <E> the type of exception the action may throw
         * @param action the non-null action to invoke for each element
         * @throws IllegalArgumentException if {@code action} is {@code null}
         * @throws E if the action throws an exception
         * @see #stream()
         * @see #accept(Throwables.Consumer)
         */
        @Override
        public <E extends Exception> void forEach(final Throwables.FloatConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1);
            action.accept(_2);
            action.accept(_3);
            action.accept(_4);
            action.accept(_5);
            action.accept(_6);
        }

        /**
         * Returns a hash code based on the elements in tuple order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple6 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f);
         * assert tuple.hashCode() == FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f).hashCode();
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            return ((P5 * elementHash(_1) + P4 * elementHash(_2)) + (P3 * elementHash(_3) + P2 * elementHash(_4)))
                    + (P1 * elementHash(_5) + (P6 + elementHash(_6)));
        }

        /**
         * Tests whether {@code obj} is a {@code FloatTuple6} with equal elements in the same order.
         * As in {@link Float#compare(float, float)}, all NaNs compare equal and negative zero differs from positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple6 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f);
         * var copy = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f);
         * tuple.equals(copy);              // returns true
         * tuple.equals(FloatTuple.of());   // returns false
         * }</pre>
         *
         * @param obj the object to compare with this tuple
         * @return {@code true} if the tuples are equal, otherwise {@code false}
         * @see #hashCode()
         */
        @Override
        public boolean equals(final Object obj) {
            if (this == obj) {
                return true;
            } else if (!(obj instanceof final FloatTuple6 other)) {
                return false;
            } else {
                return same(_1, other._1) && same(_2, other._2) && same(_3, other._3) && same(_4, other._4) && same(_5, other._5) && same(_6, other._6);
            }
        }

        /**
         * Returns the elements in tuple order, enclosed in parentheses and separated by {@code ", "}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f).toString();   // returns "(1.0, 2.0, 3.0, 4.0, 5.0, 6.0)"
         * }</pre>
         *
         * @return the string representation of this tuple
         */
        @Override
        public String toString() {
            return new StringBuilder(arity() * CHARS_PER_ELEMENT).append('(')
                    .append(_1)
                    .append(", ")
                    .append(_2)
                    .append(", ")
                    .append(_3)
                    .append(", ")
                    .append(_4)
                    .append(", ")
                    .append(_5)
                    .append(", ")
                    .append(_6)
                    .append(')')
                    .toString();
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public float[] toArray() {
            return new float[] { _1, _2, _3, _4, _5, _6 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public FloatList toList() {
            return FloatList.of(new float[] { _1, _2, _3, _4, _5, _6 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public FloatStream stream() {
            return FloatStream.of(new float[] { _1, _2, _3, _4, _5, _6 });
        }

    }

    /**
     * An immutable tuple of seven {@code float} values.
     *
     * <p>The public final fields {@link #_1} through {@link #_7} hold the values in argument order.
     * Use {@link #forEach(Throwables.FloatConsumer) forEach} or {@link #stream()} to visit individual values.
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} operate on the whole tuple.</p>
     *
     * <pre>{@code
     * FloatTuple.FloatTuple7 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f);
     * assert tuple._1 == 1.0f;
     * assert tuple.reversed()._1 == tuple._7;
     * }</pre>
     *
     * @see FloatTuple#of(float, float, float, float, float, float, float)
     */
    public static final class FloatTuple7 extends FloatTuple<FloatTuple7> {

        /** The first {@code float} value in this tuple. */
        public final float _1;
        /** The second {@code float} value in this tuple. */
        public final float _2;
        /** The third {@code float} value in this tuple. */
        public final float _3;
        /** The fourth {@code float} value in this tuple. */
        public final float _4;
        /** The fifth {@code float} value in this tuple. */
        public final float _5;
        /** The sixth {@code float} value in this tuple. */
        public final float _6;
        /** The seventh {@code float} value in this tuple. */
        public final float _7;

        /**
         * Constructs a tuple with all elements set to {@code 0.0f}.
         */
        FloatTuple7() {
            this(0, 0, 0, 0, 0, 0, 0);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code float} value
         * @param _2 the second {@code float} value
         * @param _3 the third {@code float} value
         * @param _4 the fourth {@code float} value
         * @param _5 the fifth {@code float} value
         * @param _6 the sixth {@code float} value
         * @param _7 the seventh {@code float} value
         */
        FloatTuple7(final float _1, final float _2, final float _3, final float _4, final float _5, final float _6, final float _7) {
            this._1 = _1;
            this._2 = _2;
            this._3 = _3;
            this._4 = _4;
            this._5 = _5;
            this._6 = _6;
            this._7 = _7;
        }

        /**
         * Returns the number of elements in this tuple, which is always {@code 7}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f).arity();   // returns 7
         * }</pre>
         *
         * @return {@code 7}
         */
        @Override
        public int arity() {
            return 7;
        }

        /**
         * Returns the smallest element in this tuple.
         * Any {@code NaN} produces {@code NaN}. Negative zero is less than positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(7.0f, 6.0f, 5.0f, 4.0f, 3.0f, 2.0f, 1.0f).min();   // returns 1.0f
         * }</pre>
         *
         * @return the smallest element
         * @see #max()
         */
        @Override
        public float min() {
            return Math.min(Math.min(Math.min(_1, _2), Math.min(_3, _4)), Math.min(Math.min(_5, _6), _7));
        }

        /**
         * Returns the largest element in this tuple.
         * Any {@code NaN} produces {@code NaN}. Negative zero is less than positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(7.0f, 6.0f, 5.0f, 4.0f, 3.0f, 2.0f, 1.0f).max();   // returns 7.0f
         * }</pre>
         *
         * @return the largest element
         * @see #min()
         */
        @Override
        public float max() {
            return Math.max(Math.max(Math.max(_1, _2), Math.max(_3, _4)), Math.max(Math.max(_5, _6), _7));
        }

        /**
         * Returns the sum of the elements as a {@code float}.
         * The total is rounded to a {@code float}. A {@code NaN} or infinities of both signs yield {@code NaN}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f).sum();   // returns 28.0f
         * }</pre>
         *
         * @return the sum of the elements
         * @see #sumToDouble()
         * @see #average()
         * @see FloatTuple#sum()
         */
        @Override
        public float sum() {
            return (float) sumToDouble();
        }

        /**
         * Returns the compensated {@code double}-precision total used by {@link #average()} before division.
         * Finite {@code float} values always yield a finite {@code double} total, even when {@link #sum()} overflows.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f).sumToDouble();   // returns 28.0
         * }</pre>
         *
         * @return the {@code double}-precision total
         * @see #sum()
         * @see #average()
         * @see FloatTuple#sumToDouble()
         */
        @Override
        public double sumToDouble() {
            return compensatedSum(_1, _2, _3, _4, _5, _6, _7);
        }

        /**
         * Returns the arithmetic mean of the elements as an {@link OptionalDouble}.
         * The mean uses {@link #sumToDouble()}, so finite values yield a finite mean even if {@link #sum()} overflows.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f).average().getAsDouble();   // returns 4.0
         * }</pre>
         *
         * @return an {@link OptionalDouble} containing the arithmetic mean
         * @see #sum()
         * @see #sumToDouble()
         * @see FloatTuple#average()
         */
        @Override
        public OptionalDouble average() {
            return OptionalDouble.of(sumToDouble() / 7d);
        }

        /**
         * Returns the middle element in sorted order, converted to {@code double}.
         * Ordering follows {@link Float#compare(float, float)}. NaNs sort last, and negative zero precedes positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(7.0f, 6.0f, 5.0f, 4.0f, 3.0f, 2.0f, 1.0f).median();   // returns 4.0
         * }</pre>
         *
         * @return the statistical median
         * @see #lowerMedian()
         */
        @Override
        public double median() {
            return FloatingMedian.of(_1, _2, _3, _4, _5, _6, _7);
        }

        /**
         * Returns the middle element in sorted order.
         * Ordering follows {@link Float#compare(float, float)}. NaNs sort last, and negative zero precedes positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(7.0f, 6.0f, 5.0f, 4.0f, 3.0f, 2.0f, 1.0f).lowerMedian();   // returns 4.0f
         * }</pre>
         *
         * @return the lower median
         * @see #median()
         */
        @Override
        public float lowerMedian() {
            return FloatingMedian.of(_1, _2, _3, _4, _5, _6, _7);
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple7 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f);
         * assert tuple.reversed()._1 == tuple._7;
         * assert tuple.reversed()._7 == tuple._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_7, _6, _5, _4, _3, _2, _1)}
         */
        @Override
        public FloatTuple7 reversed() {
            return new FloatTuple7(_7, _6, _5, _4, _3, _2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         * Matching follows {@link Float#compare(float, float)}. All NaNs match each other,
         * and negative zero is distinct from positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple7 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f);
         * tuple.contains(1.0f);    // returns true
         * tuple.contains(10.0f);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final float value) {
            if (Float.isNaN(value)) {
                return Float.isNaN(_1) || Float.isNaN(_2) || Float.isNaN(_3) || Float.isNaN(_4) || Float.isNaN(_5) || Float.isNaN(_6) || Float.isNaN(_7);
            }

            // For non-NaN values, raw bit equality matches Float.compare == 0 (distinguishing -0.0f from +0.0f).
            final int bits = Float.floatToRawIntBits(value);
            return Float.floatToRawIntBits(_1) == bits || Float.floatToRawIntBits(_2) == bits || Float.floatToRawIntBits(_3) == bits
                    || Float.floatToRawIntBits(_4) == bits || Float.floatToRawIntBits(_5) == bits || Float.floatToRawIntBits(_6) == bits
                    || Float.floatToRawIntBits(_7) == bits;
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple7 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f);
         * FloatList seen = new FloatList();
         * tuple.forEach(seen::add);      // visits the elements in order
         * seen.equals(tuple.toList());   // returns true
         * }</pre>
         *
         * @param <E> the type of exception the action may throw
         * @param action the non-null action to invoke for each element
         * @throws IllegalArgumentException if {@code action} is {@code null}
         * @throws E if the action throws an exception
         * @see #stream()
         * @see #accept(Throwables.Consumer)
         */
        @Override
        public <E extends Exception> void forEach(final Throwables.FloatConsumer<E> action) throws IllegalArgumentException, E {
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
         * Returns a hash code based on the elements in tuple order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple7 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f);
         * assert tuple.hashCode() == FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f).hashCode();
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            return ((P6 * elementHash(_1) + P5 * elementHash(_2)) + (P4 * elementHash(_3) + P3 * elementHash(_4)))
                    + ((P2 * elementHash(_5) + P1 * elementHash(_6)) + (P7 + elementHash(_7)));
        }

        /**
         * Tests whether {@code obj} is a {@code FloatTuple7} with equal elements in the same order.
         * As in {@link Float#compare(float, float)}, all NaNs compare equal and negative zero differs from positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple7 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f);
         * var copy = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f);
         * tuple.equals(copy);              // returns true
         * tuple.equals(FloatTuple.of());   // returns false
         * }</pre>
         *
         * @param obj the object to compare with this tuple
         * @return {@code true} if the tuples are equal, otherwise {@code false}
         * @see #hashCode()
         */
        @Override
        public boolean equals(final Object obj) {
            if (this == obj) {
                return true;
            } else if (!(obj instanceof final FloatTuple7 other)) {
                return false;
            } else {
                return same(_1, other._1) && same(_2, other._2) && same(_3, other._3) && same(_4, other._4) && same(_5, other._5) && same(_6, other._6)
                        && same(_7, other._7);
            }
        }

        /**
         * Returns the elements in tuple order, enclosed in parentheses and separated by {@code ", "}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * var tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f);
         * tuple.toString();   // returns "(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0)"
         * }</pre>
         *
         * @return the string representation of this tuple
         */
        @Override
        public String toString() {
            return new StringBuilder(arity() * CHARS_PER_ELEMENT).append('(')
                    .append(_1)
                    .append(", ")
                    .append(_2)
                    .append(", ")
                    .append(_3)
                    .append(", ")
                    .append(_4)
                    .append(", ")
                    .append(_5)
                    .append(", ")
                    .append(_6)
                    .append(", ")
                    .append(_7)
                    .append(')')
                    .toString();
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public float[] toArray() {
            return new float[] { _1, _2, _3, _4, _5, _6, _7 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public FloatList toList() {
            return FloatList.of(new float[] { _1, _2, _3, _4, _5, _6, _7 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public FloatStream stream() {
            return FloatStream.of(new float[] { _1, _2, _3, _4, _5, _6, _7 });
        }

    }

    /**
     * An immutable tuple of eight {@code float} values.
     *
     * <p>The public final fields {@link #_1} through {@link #_8} hold the values in argument order.
     * Use {@link #forEach(Throwables.FloatConsumer) forEach} or {@link #stream()} to visit individual values.
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} operate on the whole tuple.</p>
     *
     * <pre>{@code
     * FloatTuple.FloatTuple8 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f);
     * assert tuple._1 == 1.0f;
     * assert tuple.reversed()._1 == tuple._8;
     * }</pre>
     *
     * @see FloatTuple#of(float, float, float, float, float, float, float, float)
     * @deprecated Prefer a record or class with named components for eight {@code float} values.
     */
    @Deprecated
    public static final class FloatTuple8 extends FloatTuple<FloatTuple8> {

        /** The first {@code float} value in this tuple. */
        public final float _1;
        /** The second {@code float} value in this tuple. */
        public final float _2;
        /** The third {@code float} value in this tuple. */
        public final float _3;
        /** The fourth {@code float} value in this tuple. */
        public final float _4;
        /** The fifth {@code float} value in this tuple. */
        public final float _5;
        /** The sixth {@code float} value in this tuple. */
        public final float _6;
        /** The seventh {@code float} value in this tuple. */
        public final float _7;
        /** The eighth {@code float} value in this tuple. */
        public final float _8;

        /**
         * Constructs a tuple with all elements set to {@code 0.0f}.
         */
        FloatTuple8() {
            this(0, 0, 0, 0, 0, 0, 0, 0);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code float} value
         * @param _2 the second {@code float} value
         * @param _3 the third {@code float} value
         * @param _4 the fourth {@code float} value
         * @param _5 the fifth {@code float} value
         * @param _6 the sixth {@code float} value
         * @param _7 the seventh {@code float} value
         * @param _8 the eighth {@code float} value
         */
        FloatTuple8(final float _1, final float _2, final float _3, final float _4, final float _5, final float _6, final float _7, final float _8) {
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
         * Returns the number of elements in this tuple, which is always {@code 8}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f).arity();   // returns 8
         * }</pre>
         *
         * @return {@code 8}
         */
        @Override
        public int arity() {
            return 8;
        }

        /**
         * Returns the smallest element in this tuple.
         * Any {@code NaN} produces {@code NaN}. Negative zero is less than positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(8.0f, 7.0f, 6.0f, 5.0f, 4.0f, 3.0f, 2.0f, 1.0f).min();   // returns 1.0f
         * }</pre>
         *
         * @return the smallest element
         * @see #max()
         */
        @Override
        public float min() {
            return Math.min(Math.min(Math.min(_1, _2), Math.min(_3, _4)), Math.min(Math.min(_5, _6), Math.min(_7, _8)));
        }

        /**
         * Returns the largest element in this tuple.
         * Any {@code NaN} produces {@code NaN}. Negative zero is less than positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(8.0f, 7.0f, 6.0f, 5.0f, 4.0f, 3.0f, 2.0f, 1.0f).max();   // returns 8.0f
         * }</pre>
         *
         * @return the largest element
         * @see #min()
         */
        @Override
        public float max() {
            return Math.max(Math.max(Math.max(_1, _2), Math.max(_3, _4)), Math.max(Math.max(_5, _6), Math.max(_7, _8)));
        }

        /**
         * Returns the sum of the elements as a {@code float}.
         * The total is rounded to a {@code float}. A {@code NaN} or infinities of both signs yield {@code NaN}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f).sum();   // returns 36.0f
         * }</pre>
         *
         * @return the sum of the elements
         * @see #sumToDouble()
         * @see #average()
         * @see FloatTuple#sum()
         */
        @Override
        public float sum() {
            return (float) sumToDouble();
        }

        /**
         * Returns the compensated {@code double}-precision total used by {@link #average()} before division.
         * Finite {@code float} values always yield a finite {@code double} total, even when {@link #sum()} overflows.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f).sumToDouble();   // returns 36.0
         * }</pre>
         *
         * @return the {@code double}-precision total
         * @see #sum()
         * @see #average()
         * @see FloatTuple#sumToDouble()
         */
        @Override
        public double sumToDouble() {
            return compensatedSum(_1, _2, _3, _4, _5, _6, _7, _8);
        }

        /**
         * Returns the arithmetic mean of the elements as an {@link OptionalDouble}.
         * The mean uses {@link #sumToDouble()}, so finite values yield a finite mean even if {@link #sum()} overflows.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f).average().getAsDouble();   // returns 4.5
         * }</pre>
         *
         * @return an {@link OptionalDouble} containing the arithmetic mean
         * @see #sum()
         * @see #sumToDouble()
         * @see FloatTuple#average()
         */
        @Override
        public OptionalDouble average() {
            return OptionalDouble.of(sumToDouble() * 0.125d);
        }

        /**
         * Returns the arithmetic mean of the two middle elements in sorted order as a {@code double}.
         * Ordering follows {@link Float#compare(float, float)}. NaNs sort last, and negative zero precedes positive zero.
         * The mean of two finite values cannot overflow. Opposite infinities yield {@code NaN}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(8.0f, 7.0f, 6.0f, 5.0f, 4.0f, 3.0f, 2.0f, 1.0f).median();   // returns 4.5
         * }</pre>
         *
         * @return the statistical median
         * @see #lowerMedian()
         */
        @Override
        public double median() {
            return FloatingMedian.of(_1, _2, _3, _4, _5, _6, _7, _8);
        }

        /**
         * Returns the lower of the two middle elements in sorted order.
         * Ordering follows {@link Float#compare(float, float)}. NaNs sort last, and negative zero precedes positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(8.0f, 7.0f, 6.0f, 5.0f, 4.0f, 3.0f, 2.0f, 1.0f).lowerMedian();   // returns 4.0f
         * }</pre>
         *
         * @return the lower median
         * @see #median()
         */
        @Override
        public float lowerMedian() {
            return FloatingMedian.lower(_1, _2, _3, _4, _5, _6, _7, _8);
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple8 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f);
         * assert tuple.reversed()._1 == tuple._8;
         * assert tuple.reversed()._8 == tuple._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_8, _7, _6, _5, _4, _3, _2, _1)}
         */
        @Override
        public FloatTuple8 reversed() {
            return new FloatTuple8(_8, _7, _6, _5, _4, _3, _2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         * Matching follows {@link Float#compare(float, float)}. All NaNs match each other,
         * and negative zero is distinct from positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple8 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f);
         * tuple.contains(1.0f);    // returns true
         * tuple.contains(10.0f);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final float value) {
            if (Float.isNaN(value)) {
                return Float.isNaN(_1) || Float.isNaN(_2) || Float.isNaN(_3) || Float.isNaN(_4) || Float.isNaN(_5) || Float.isNaN(_6) || Float.isNaN(_7)
                        || Float.isNaN(_8);
            }

            // For non-NaN values, raw bit equality matches Float.compare == 0 (distinguishing -0.0f from +0.0f).
            final int bits = Float.floatToRawIntBits(value);
            return Float.floatToRawIntBits(_1) == bits || Float.floatToRawIntBits(_2) == bits || Float.floatToRawIntBits(_3) == bits
                    || Float.floatToRawIntBits(_4) == bits || Float.floatToRawIntBits(_5) == bits || Float.floatToRawIntBits(_6) == bits
                    || Float.floatToRawIntBits(_7) == bits || Float.floatToRawIntBits(_8) == bits;
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple8 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f);
         * FloatList seen = new FloatList();
         * tuple.forEach(seen::add);      // visits the elements in order
         * seen.equals(tuple.toList());   // returns true
         * }</pre>
         *
         * @param <E> the type of exception the action may throw
         * @param action the non-null action to invoke for each element
         * @throws IllegalArgumentException if {@code action} is {@code null}
         * @throws E if the action throws an exception
         * @see #stream()
         * @see #accept(Throwables.Consumer)
         */
        @Override
        public <E extends Exception> void forEach(final Throwables.FloatConsumer<E> action) throws IllegalArgumentException, E {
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
         * Returns a hash code based on the elements in tuple order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple8 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f);
         * assert tuple.hashCode() == FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f).hashCode();
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            return ((P7 * elementHash(_1) + P6 * elementHash(_2)) + (P5 * elementHash(_3) + P4 * elementHash(_4)))
                    + ((P3 * elementHash(_5) + P2 * elementHash(_6)) + (P1 * elementHash(_7) + (P8 + elementHash(_8))));
        }

        /**
         * Tests whether {@code obj} is a {@code FloatTuple8} with equal elements in the same order.
         * As in {@link Float#compare(float, float)}, all NaNs compare equal and negative zero differs from positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple8 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f);
         * var copy = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f);
         * tuple.equals(copy);              // returns true
         * tuple.equals(FloatTuple.of());   // returns false
         * }</pre>
         *
         * @param obj the object to compare with this tuple
         * @return {@code true} if the tuples are equal, otherwise {@code false}
         * @see #hashCode()
         */
        @Override
        public boolean equals(final Object obj) {
            if (this == obj) {
                return true;
            } else if (!(obj instanceof final FloatTuple8 other)) {
                return false;
            } else {
                return same(_1, other._1) && same(_2, other._2) && same(_3, other._3) && same(_4, other._4) && same(_5, other._5) && same(_6, other._6)
                        && same(_7, other._7) && same(_8, other._8);
            }
        }

        /**
         * Returns the elements in tuple order, enclosed in parentheses and separated by {@code ", "}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * var tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f);
         * tuple.toString();   // returns "(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0)"
         * }</pre>
         *
         * @return the string representation of this tuple
         */
        @Override
        public String toString() {
            return new StringBuilder(arity() * CHARS_PER_ELEMENT).append('(')
                    .append(_1)
                    .append(", ")
                    .append(_2)
                    .append(", ")
                    .append(_3)
                    .append(", ")
                    .append(_4)
                    .append(", ")
                    .append(_5)
                    .append(", ")
                    .append(_6)
                    .append(", ")
                    .append(_7)
                    .append(", ")
                    .append(_8)
                    .append(')')
                    .toString();
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public float[] toArray() {
            return new float[] { _1, _2, _3, _4, _5, _6, _7, _8 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public FloatList toList() {
            return FloatList.of(new float[] { _1, _2, _3, _4, _5, _6, _7, _8 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public FloatStream stream() {
            return FloatStream.of(new float[] { _1, _2, _3, _4, _5, _6, _7, _8 });
        }

    }

    /**
     * An immutable tuple of nine {@code float} values.
     *
     * <p>The public final fields {@link #_1} through {@link #_9} hold the values in argument order.
     * Use {@link #forEach(Throwables.FloatConsumer) forEach} or {@link #stream()} to visit individual values.
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} operate on the whole tuple.</p>
     *
     * <pre>{@code
     * FloatTuple.FloatTuple9 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f);
     * assert tuple._1 == 1.0f;
     * assert tuple.reversed()._1 == tuple._9;
     * }</pre>
     *
     * @see FloatTuple#of(float, float, float, float, float, float, float, float, float)
     * @deprecated Prefer a record or class with named components for nine {@code float} values.
     */
    @Deprecated
    public static final class FloatTuple9 extends FloatTuple<FloatTuple9> {

        /** The first {@code float} value in this tuple. */
        public final float _1;
        /** The second {@code float} value in this tuple. */
        public final float _2;
        /** The third {@code float} value in this tuple. */
        public final float _3;
        /** The fourth {@code float} value in this tuple. */
        public final float _4;
        /** The fifth {@code float} value in this tuple. */
        public final float _5;
        /** The sixth {@code float} value in this tuple. */
        public final float _6;
        /** The seventh {@code float} value in this tuple. */
        public final float _7;
        /** The eighth {@code float} value in this tuple. */
        public final float _8;
        /** The ninth {@code float} value in this tuple. */
        public final float _9;

        /**
         * Constructs a tuple with all elements set to {@code 0.0f}.
         */
        FloatTuple9() {
            this(0, 0, 0, 0, 0, 0, 0, 0, 0);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code float} value
         * @param _2 the second {@code float} value
         * @param _3 the third {@code float} value
         * @param _4 the fourth {@code float} value
         * @param _5 the fifth {@code float} value
         * @param _6 the sixth {@code float} value
         * @param _7 the seventh {@code float} value
         * @param _8 the eighth {@code float} value
         * @param _9 the ninth {@code float} value
         */
        FloatTuple9(final float _1, final float _2, final float _3, final float _4, final float _5, final float _6, final float _7, final float _8,
                final float _9) {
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
         * Returns the number of elements in this tuple, which is always {@code 9}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f).arity();   // returns 9
         * }</pre>
         *
         * @return {@code 9}
         */
        @Override
        public int arity() {
            return 9;
        }

        /**
         * Returns the smallest element in this tuple.
         * Any {@code NaN} produces {@code NaN}. Negative zero is less than positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(9.0f, 8.0f, 7.0f, 6.0f, 5.0f, 4.0f, 3.0f, 2.0f, 1.0f).min();   // returns 1.0f
         * }</pre>
         *
         * @return the smallest element
         * @see #max()
         */
        @Override
        public float min() {
            return Math.min(Math.min(Math.min(Math.min(_1, _2), Math.min(_3, _4)), Math.min(Math.min(_5, _6), Math.min(_7, _8))), _9);
        }

        /**
         * Returns the largest element in this tuple.
         * Any {@code NaN} produces {@code NaN}. Negative zero is less than positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(9.0f, 8.0f, 7.0f, 6.0f, 5.0f, 4.0f, 3.0f, 2.0f, 1.0f).max();   // returns 9.0f
         * }</pre>
         *
         * @return the largest element
         * @see #min()
         */
        @Override
        public float max() {
            return Math.max(Math.max(Math.max(Math.max(_1, _2), Math.max(_3, _4)), Math.max(Math.max(_5, _6), Math.max(_7, _8))), _9);
        }

        /**
         * Returns the sum of the elements as a {@code float}.
         * The total is rounded to a {@code float}. A {@code NaN} or infinities of both signs yield {@code NaN}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f).sum();   // returns 45.0f
         * }</pre>
         *
         * @return the sum of the elements
         * @see #sumToDouble()
         * @see #average()
         * @see FloatTuple#sum()
         */
        @Override
        public float sum() {
            return (float) sumToDouble();
        }

        /**
         * Returns the compensated {@code double}-precision total used by {@link #average()} before division.
         * Finite {@code float} values always yield a finite {@code double} total, even when {@link #sum()} overflows.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f).sumToDouble();   // returns 45.0
         * }</pre>
         *
         * @return the {@code double}-precision total
         * @see #sum()
         * @see #average()
         * @see FloatTuple#sumToDouble()
         */
        @Override
        public double sumToDouble() {
            return compensatedSum(_1, _2, _3, _4, _5, _6, _7, _8, _9);
        }

        /**
         * Returns the arithmetic mean of the elements as an {@link OptionalDouble}.
         * The mean uses {@link #sumToDouble()}, so finite values yield a finite mean even if {@link #sum()} overflows.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * var tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f);
         * tuple.average().getAsDouble();   // returns 5.0
         * }</pre>
         *
         * @return an {@link OptionalDouble} containing the arithmetic mean
         * @see #sum()
         * @see #sumToDouble()
         * @see FloatTuple#average()
         */
        @Override
        public OptionalDouble average() {
            return OptionalDouble.of(sumToDouble() / 9d);
        }

        /**
         * Returns the middle element in sorted order, converted to {@code double}.
         * Ordering follows {@link Float#compare(float, float)}. NaNs sort last, and negative zero precedes positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(9.0f, 8.0f, 7.0f, 6.0f, 5.0f, 4.0f, 3.0f, 2.0f, 1.0f).median();   // returns 5.0
         * }</pre>
         *
         * @return the statistical median
         * @see #lowerMedian()
         */
        @Override
        public double median() {
            return FloatingMedian.of(_1, _2, _3, _4, _5, _6, _7, _8, _9);
        }

        /**
         * Returns the middle element in sorted order.
         * Ordering follows {@link Float#compare(float, float)}. NaNs sort last, and negative zero precedes positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(9.0f, 8.0f, 7.0f, 6.0f, 5.0f, 4.0f, 3.0f, 2.0f, 1.0f).lowerMedian();   // returns 5.0f
         * }</pre>
         *
         * @return the lower median
         * @see #median()
         */
        @Override
        public float lowerMedian() {
            return FloatingMedian.of(_1, _2, _3, _4, _5, _6, _7, _8, _9);
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple9 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f);
         * assert tuple.reversed()._1 == tuple._9;
         * assert tuple.reversed()._9 == tuple._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_9, _8, _7, _6, _5, _4, _3, _2, _1)}
         */
        @Override
        public FloatTuple9 reversed() {
            return new FloatTuple9(_9, _8, _7, _6, _5, _4, _3, _2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         * Matching follows {@link Float#compare(float, float)}. All NaNs match each other,
         * and negative zero is distinct from positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple9 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f);
         * tuple.contains(1.0f);    // returns true
         * tuple.contains(10.0f);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final float value) {
            if (Float.isNaN(value)) {
                return Float.isNaN(_1) || Float.isNaN(_2) || Float.isNaN(_3) || Float.isNaN(_4) || Float.isNaN(_5) || Float.isNaN(_6) || Float.isNaN(_7)
                        || Float.isNaN(_8) || Float.isNaN(_9);
            }

            // For non-NaN values, raw bit equality matches Float.compare == 0 (distinguishing -0.0f from +0.0f).
            final int bits = Float.floatToRawIntBits(value);
            return Float.floatToRawIntBits(_1) == bits || Float.floatToRawIntBits(_2) == bits || Float.floatToRawIntBits(_3) == bits
                    || Float.floatToRawIntBits(_4) == bits || Float.floatToRawIntBits(_5) == bits || Float.floatToRawIntBits(_6) == bits
                    || Float.floatToRawIntBits(_7) == bits || Float.floatToRawIntBits(_8) == bits || Float.floatToRawIntBits(_9) == bits;
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple9 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f);
         * FloatList seen = new FloatList();
         * tuple.forEach(seen::add);      // visits the elements in order
         * seen.equals(tuple.toList());   // returns true
         * }</pre>
         *
         * @param <E> the type of exception the action may throw
         * @param action the non-null action to invoke for each element
         * @throws IllegalArgumentException if {@code action} is {@code null}
         * @throws E if the action throws an exception
         * @see #stream()
         * @see #accept(Throwables.Consumer)
         */
        @Override
        public <E extends Exception> void forEach(final Throwables.FloatConsumer<E> action) throws IllegalArgumentException, E {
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
         * Returns a hash code based on the elements in tuple order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple9 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f);
         * assert tuple.hashCode() == FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f).hashCode();
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            final int lo = (P8 * elementHash(_1) + P7 * elementHash(_2)) + (P6 * elementHash(_3) + P5 * elementHash(_4));
            final int hi = (P4 * elementHash(_5) + P3 * elementHash(_6)) + (P2 * elementHash(_7) + P1 * elementHash(_8));
            return (lo + hi) + (P9 + elementHash(_9));
        }

        /**
         * Tests whether {@code obj} is a {@code FloatTuple9} with equal elements in the same order.
         * As in {@link Float#compare(float, float)}, all NaNs compare equal and negative zero differs from positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple9 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f);
         * var copy = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f);
         * tuple.equals(copy);              // returns true
         * tuple.equals(FloatTuple.of());   // returns false
         * }</pre>
         *
         * @param obj the object to compare with this tuple
         * @return {@code true} if the tuples are equal, otherwise {@code false}
         * @see #hashCode()
         */
        @Override
        public boolean equals(final Object obj) {
            if (this == obj) {
                return true;
            } else if (!(obj instanceof final FloatTuple9 other)) {
                return false;
            } else {
                return same(_1, other._1) && same(_2, other._2) && same(_3, other._3) && same(_4, other._4) && same(_5, other._5) && same(_6, other._6)
                        && same(_7, other._7) && same(_8, other._8) && same(_9, other._9);
            }
        }

        /**
         * Returns the elements in tuple order, enclosed in parentheses and separated by {@code ", "}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * var tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f);
         * tuple.toString();   // returns "(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0, 9.0)"
         * }</pre>
         *
         * @return the string representation of this tuple
         */
        @Override
        public String toString() {
            return new StringBuilder(arity() * CHARS_PER_ELEMENT).append('(')
                    .append(_1)
                    .append(", ")
                    .append(_2)
                    .append(", ")
                    .append(_3)
                    .append(", ")
                    .append(_4)
                    .append(", ")
                    .append(_5)
                    .append(", ")
                    .append(_6)
                    .append(", ")
                    .append(_7)
                    .append(", ")
                    .append(_8)
                    .append(", ")
                    .append(_9)
                    .append(')')
                    .toString();
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public float[] toArray() {
            return new float[] { _1, _2, _3, _4, _5, _6, _7, _8, _9 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public FloatList toList() {
            return FloatList.of(new float[] { _1, _2, _3, _4, _5, _6, _7, _8, _9 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public FloatStream stream() {
            return FloatStream.of(new float[] { _1, _2, _3, _4, _5, _6, _7, _8, _9 });
        }

    }

}
