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

import java.math.BigInteger;
import java.util.NoSuchElementException;

import com.landawn.abacus.annotation.MayReturnNull;
import com.landawn.abacus.util.DoubleTuple.DoubleTuple0;
import com.landawn.abacus.util.DoubleTuple.DoubleTuple1;
import com.landawn.abacus.util.DoubleTuple.DoubleTuple2;
import com.landawn.abacus.util.DoubleTuple.DoubleTuple3;
import com.landawn.abacus.util.DoubleTuple.DoubleTuple4;
import com.landawn.abacus.util.DoubleTuple.DoubleTuple5;
import com.landawn.abacus.util.DoubleTuple.DoubleTuple6;
import com.landawn.abacus.util.DoubleTuple.DoubleTuple7;
import com.landawn.abacus.util.DoubleTuple.DoubleTuple8;
import com.landawn.abacus.util.DoubleTuple.DoubleTuple9;
import com.landawn.abacus.util.stream.DoubleStream;
import com.landawn.abacus.util.u.Optional;
import com.landawn.abacus.util.u.OptionalDouble;

/**
 * The sealed base class for immutable tuples of zero to nine {@code double} values.
 *
 * <p>Use {@link #of()} for the shared empty tuple or pass individual values to the matching
 * {@code of(...)} overload. Each nested class has a fixed {@link #arity() arity} and stores
 * its values in public final fields named {@code _1}, {@code _2}, and so on, in argument order.</p>
 *
 * <pre>{@code
 * DoubleTuple.DoubleTuple3 triple = DoubleTuple.of(1.0, Double.NaN, 3.0);
 * assert Double.isNaN(triple.max());
 * assert triple.median() == 3.0;
 * }</pre>
 *
 * <p>The array factory {@link #from(double[])} is deprecated. The eight- and nine-argument
 * {@code of(...)} factories and their result types, {@link DoubleTuple8} and {@link DoubleTuple9}, are also deprecated.
 * For eight or nine values, prefer a record or class with named components.</p>
 *
 * <h2>Working with tuples</h2>
 * <p>Use {@link #contains(double)} to test membership and {@link #reversed()} to reverse the order.
 * {@link #forEach(Throwables.DoubleConsumer) forEach} and {@link #stream()} preserve element order.
 * {@link #toArray()} and {@link #toList()} return independent copies.</p>
 *
 * <p>{@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
 * {@link #filter(Throwables.Predicate) filter} pass the whole tuple to the callback exactly once,
 * even when the tuple is empty. {@link DoubleTuple2} and {@link DoubleTuple3} also offer overloads
 * that pass the values as separate primitive arguments. {@link #toOptional()} always returns
 * a present optional, including for an empty tuple.</p>
 *
 * <h2>Numeric behavior</h2>
 * <p>{@link #min()} and {@link #max()} follow {@link Math#min(double, double)} and
 * {@link Math#max(double, double)}. Both propagate any {@code NaN}.
 * {@link #contains(double)}, {@link #equals(Object)}, and the two median
 * operations use {@link Double#compare(double, double)} semantics. All NaNs compare equal and
 * sort last. All these operations distinguish negative zero from positive zero, with negative zero first.</p>
 *
 * <p>{@link #sum()} uses compensated summation with an exact fallback for large magnitudes.
 * {@link #average()} returns the mean as an {@link OptionalDouble}.
 * For two or more values, the sum and mean match
 * {@link N#sum(double...)} and {@link N#average(double...)}
 * bit for bit, except that the bit pattern of a {@code NaN} result is unspecified.
 * Both operations preserve the sign of a single {@code -0.0}.
 * For example, {@code DoubleTuple.of(-0.0).average()} returns {@code OptionalDouble.of(-0.0)}.</p>
 *
 * <p>{@link #lowerMedian()} and {@link #median()} both return a {@code double}.
 * Both use the middle element in sorted order when the number of values is odd. When it is even,
 * {@code lowerMedian()} selects the lower middle value and {@code median()} averages the two middle values.</p>
 *
 * <p>For the {@link DoubleTuple0 empty tuple}, {@link #sum()} returns {@code 0.0}, and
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
 * @see FloatTuple
 */
@SuppressWarnings("java:S116")
@com.landawn.abacus.annotation.Immutable
public abstract sealed class DoubleTuple<TP extends DoubleTuple<TP>> extends PrimitiveTuple<TP>
        permits DoubleTuple0, DoubleTuple1, DoubleTuple2, DoubleTuple3, DoubleTuple4, DoubleTuple5, DoubleTuple6, DoubleTuple7, DoubleTuple8, DoubleTuple9 {

    // StringBuilder can reserve 24 characters before formatting even a short double.
    // Include two more per element for the parentheses and separators to avoid growing the buffer.
    private static final int CHARS_PER_ELEMENT = 26;

    /**
     * Initializes the base class of the nested {@code double} tuple types.
     */
    DoubleTuple() {
    }

    /**
     * Returns the shared empty {@code double} tuple.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * DoubleTuple.DoubleTuple0 empty = DoubleTuple.of();
     * empty.arity();   // returns 0
     * }</pre>
     *
     * @return the shared tuple of arity zero
     */
    public static DoubleTuple0 of() {
        return DoubleTuple0.EMPTY;
    }

    /**
     * Creates a new {@link DoubleTuple1} containing one {@code double} value.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * DoubleTuple.DoubleTuple1 single = DoubleTuple.of(1.0);
     * assert single._1 == 1.0;
     * }</pre>
     *
     * @param _1 the only {@code double} value
     * @return a new tuple containing the specified value
     */
    public static DoubleTuple1 of(final double _1) {
        return new DoubleTuple1(_1);
    }

    /**
     * Creates a new {@link DoubleTuple2} containing two {@code double} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * DoubleTuple.DoubleTuple2 pair = DoubleTuple.of(1.0, 2.0);
     * assert pair._1 == 1.0;
     * assert pair._2 == 2.0;
     * }</pre>
     *
     * @param _1 the first {@code double} value
     * @param _2 the second {@code double} value
     * @return a new tuple containing the specified values
     */
    public static DoubleTuple2 of(final double _1, final double _2) {
        return new DoubleTuple2(_1, _2);
    }

    /**
     * Creates a new {@link DoubleTuple3} containing three {@code double} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * DoubleTuple.DoubleTuple3 triple = DoubleTuple.of(1.0, 2.0, 3.0);
     * assert triple._1 == 1.0;
     * assert triple._3 == 3.0;
     * }</pre>
     *
     * @param _1 the first {@code double} value
     * @param _2 the second {@code double} value
     * @param _3 the third {@code double} value
     * @return a new tuple containing the specified values
     */
    public static DoubleTuple3 of(final double _1, final double _2, final double _3) {
        return new DoubleTuple3(_1, _2, _3);
    }

    /**
     * Creates a new {@link DoubleTuple4} containing four {@code double} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * DoubleTuple.DoubleTuple4 tuple = DoubleTuple.of(1.0, 2.0, 3.0, 4.0);
     * assert tuple._1 == 1.0;
     * assert tuple._4 == 4.0;
     * }</pre>
     *
     * @param _1 the first {@code double} value
     * @param _2 the second {@code double} value
     * @param _3 the third {@code double} value
     * @param _4 the fourth {@code double} value
     * @return a new tuple containing the specified values
     */
    public static DoubleTuple4 of(final double _1, final double _2, final double _3, final double _4) {
        return new DoubleTuple4(_1, _2, _3, _4);
    }

    /**
     * Creates a new {@link DoubleTuple5} containing five {@code double} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * DoubleTuple.DoubleTuple5 tuple = DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0);
     * assert tuple._1 == 1.0;
     * assert tuple._5 == 5.0;
     * }</pre>
     *
     * @param _1 the first {@code double} value
     * @param _2 the second {@code double} value
     * @param _3 the third {@code double} value
     * @param _4 the fourth {@code double} value
     * @param _5 the fifth {@code double} value
     * @return a new tuple containing the specified values
     */
    public static DoubleTuple5 of(final double _1, final double _2, final double _3, final double _4, final double _5) {
        return new DoubleTuple5(_1, _2, _3, _4, _5);
    }

    /**
     * Creates a new {@link DoubleTuple6} containing six {@code double} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * DoubleTuple.DoubleTuple6 tuple = DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0);
     * assert tuple._1 == 1.0;
     * assert tuple._6 == 6.0;
     * }</pre>
     *
     * @param _1 the first {@code double} value
     * @param _2 the second {@code double} value
     * @param _3 the third {@code double} value
     * @param _4 the fourth {@code double} value
     * @param _5 the fifth {@code double} value
     * @param _6 the sixth {@code double} value
     * @return a new tuple containing the specified values
     */
    public static DoubleTuple6 of(final double _1, final double _2, final double _3, final double _4, final double _5, final double _6) {
        return new DoubleTuple6(_1, _2, _3, _4, _5, _6);
    }

    /**
     * Creates a new {@link DoubleTuple7} containing seven {@code double} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * DoubleTuple.DoubleTuple7 tuple = DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0);
     * assert tuple._1 == 1.0;
     * assert tuple._7 == 7.0;
     * }</pre>
     *
     * @param _1 the first {@code double} value
     * @param _2 the second {@code double} value
     * @param _3 the third {@code double} value
     * @param _4 the fourth {@code double} value
     * @param _5 the fifth {@code double} value
     * @param _6 the sixth {@code double} value
     * @param _7 the seventh {@code double} value
     * @return a new tuple containing the specified values
     */
    public static DoubleTuple7 of(final double _1, final double _2, final double _3, final double _4, final double _5, final double _6, final double _7) {
        return new DoubleTuple7(_1, _2, _3, _4, _5, _6, _7);
    }

    /**
     * Creates a new {@link DoubleTuple8} containing eight {@code double} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * DoubleTuple.DoubleTuple8 tuple = DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0);
     * assert tuple._1 == 1.0;
     * assert tuple._8 == 8.0;
     * }</pre>
     *
     * @param _1 the first {@code double} value
     * @param _2 the second {@code double} value
     * @param _3 the third {@code double} value
     * @param _4 the fourth {@code double} value
     * @param _5 the fifth {@code double} value
     * @param _6 the sixth {@code double} value
     * @param _7 the seventh {@code double} value
     * @param _8 the eighth {@code double} value
     * @return a new tuple containing the specified values
     * @deprecated Prefer a record or class with named components for eight {@code double} values.
     */
    @Deprecated
    public static DoubleTuple8 of(final double _1, final double _2, final double _3, final double _4, final double _5, final double _6, final double _7,
            final double _8) {
        return new DoubleTuple8(_1, _2, _3, _4, _5, _6, _7, _8);
    }

    /**
     * Creates a new {@link DoubleTuple9} containing nine {@code double} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * DoubleTuple.DoubleTuple9 tuple = DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0, 9.0);
     * assert tuple._1 == 1.0;
     * assert tuple._9 == 9.0;
     * }</pre>
     *
     * @param _1 the first {@code double} value
     * @param _2 the second {@code double} value
     * @param _3 the third {@code double} value
     * @param _4 the fourth {@code double} value
     * @param _5 the fifth {@code double} value
     * @param _6 the sixth {@code double} value
     * @param _7 the seventh {@code double} value
     * @param _8 the eighth {@code double} value
     * @param _9 the ninth {@code double} value
     * @return a new tuple containing the specified values
     * @deprecated Prefer a record or class with named components for nine {@code double} values.
     */
    @Deprecated
    public static DoubleTuple9 of(final double _1, final double _2, final double _3, final double _4, final double _5, final double _6, final double _7,
            final double _8, final double _9) {
        return new DoubleTuple9(_1, _2, _3, _4, _5, _6, _7, _8, _9);
    }

    /**
     * Copies up to nine values into a tuple whose arity is determined by the array length.
     * A {@code null} or empty array yields the shared empty tuple. Subsequent changes to the
     * array leave the tuple unchanged.
     *
     * <p>Because the arity depends on the array length at runtime, this method returns
     * {@code DoubleTuple<?>}. Use pattern matching to narrow the concrete subtype, or call an
     * {@code of(...)} overload when the arity is known.</p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * double[] values = {1d, 2d};
     * DoubleTuple<?> tuple = DoubleTuple.from(values);
     * if (tuple instanceof DoubleTuple.DoubleTuple2 pair) {
     *     assert pair._1 == values[0] && pair._2 == values[1];
     * }
     * DoubleTuple.from(null).arity();   // returns 0
     * DoubleTuple.from(new double[10]);   // throws IllegalArgumentException
     * }</pre>
     *
     * @param values the values in array order, or {@code null} for an empty tuple
     * @return the tuple of the corresponding arity
     * @throws IllegalArgumentException if the array has more than nine elements
     * @deprecated Prefer the {@code of(...)} overloads when the arity is known.
     * @see #of()
     * @see #of(double)
     */
    @Deprecated
    public static DoubleTuple<?> from(final double[] values) throws IllegalArgumentException {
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
     * As in {@link Math#min(double, double)}, any {@code NaN} produces {@code NaN},
     * and negative zero is less than positive zero.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * DoubleTuple.of(3.0, 1.0, 2.0).min();     // returns 1.0
     * DoubleTuple.of(1.0, Double.NaN).min();   // returns Double.NaN
     * DoubleTuple.of().min();                  // throws NoSuchElementException
     * }</pre>
     *
     * @return the smallest element
     * @throws NoSuchElementException if this tuple is empty
     * @see #max()
     * @see #median()
     * @see #lowerMedian()
     */
    public abstract double min() throws NoSuchElementException;

    /**
     * Returns the largest element in this tuple.
     * As in {@link Math#max(double, double)}, any {@code NaN} produces {@code NaN},
     * and negative zero is less than positive zero.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * DoubleTuple.of(3.0, 1.0, 2.0).max();     // returns 3.0
     * DoubleTuple.of(1.0, Double.NaN).max();   // returns Double.NaN
     * DoubleTuple.of().max();                  // throws NoSuchElementException
     * }</pre>
     *
     * @return the largest element
     * @throws NoSuchElementException if this tuple is empty
     * @see #min()
     * @see #median()
     * @see #lowerMedian()
     */
    public abstract double max() throws NoSuchElementException;

    /**
     * Returns the sum of the elements as a {@code double}.
     * A single element retains its sign, including {@code -0.0}. For two or more elements,
     * summation starts at positive zero and matches {@link N#sum(double...)}. A tuple of two
     * negative zeros therefore sums to positive zero.
     *
     * <p>For three or more finite values, compensated summation reduces rounding error.
     * The result can still depend on element order. For example, summing
     * {@code (1.0, 1.0E16, 1.0E-16, 1.0E-16)} gives {@code 1.0E16}, while reversing the
     * order gives {@code 1.0000000000000002E16}.</p>
     *
     * <p>If a finite element or running total reaches {@code 2^960} in magnitude, the exact
     * finite sum is rounded once to the nearest {@code double}, with ties rounded to even.
     * This allows large values to cancel even after an intermediate overflow. A magnitude
     * at least half an ulp beyond {@link Double#MAX_VALUE} rounds to infinity of the
     * corresponding sign. A smaller excess rounds to the largest finite value of that sign.</p>
     *
     * <p>A {@code NaN} or infinities of both signs yield {@code NaN}. Otherwise an infinite
     * element determines the sign of the infinite sum, even when the finite elements alone
     * would overflow in the opposite direction.</p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * DoubleTuple.of(1.0, 2.0, 3.0).sum();                        // returns 6.0
     * DoubleTuple.of().sum();                                     // returns 0.0
     * DoubleTuple.of(1.0E16, 1.0, -1.0E16).sum();                 // returns 1.0
     * DoubleTuple.of(Double.MAX_VALUE, Double.MAX_VALUE).sum();   // returns Double.POSITIVE_INFINITY
     * DoubleTuple.of(1.0, Double.NaN).sum();                      // returns Double.NaN
     * }</pre>
     *
     * @return the sum, or {@code 0.0} if this tuple is empty
     * @see #average()
     */
    public abstract double sum();

    /**
     * Returns the arithmetic mean of the elements as an {@link OptionalDouble}.
     * A single element retains its sign, including {@code -0.0}. For two or more elements,
     * the result matches {@link N#average(double...)}. Averaging two or more negative zeros
     * gives positive zero. A negative total can round to negative zero on division, as for
     * {@code DoubleTuple.of(-Double.MIN_VALUE, 0.0)}.
     *
     * <p>For finite elements, the mean normally divides {@link #sum()} by the arity.
     * Rounding can depend on element order. If an element or running total reaches
     * {@code 2^960} in magnitude, division precedes rounding of the exact total.
     * This keeps the mean finite even if {@code sum()} overflows.</p>
     *
     * <p>A {@code NaN} or infinities of both signs yield {@code NaN}. Otherwise an infinite
     * element determines the sign of the infinite mean.</p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * DoubleTuple.of(1.0, 2.0).average().getAsDouble();                             // returns 1.5
     * DoubleTuple.of().average().isEmpty();                                         // returns true
     * DoubleTuple.of(Double.MAX_VALUE, Double.MAX_VALUE).average().getAsDouble();   // returns Double.MAX_VALUE
     * DoubleTuple.of(1.0, Double.NaN).average().getAsDouble();                      // returns Double.NaN
     * }</pre>
     *
     * @return the arithmetic mean, or {@link OptionalDouble#empty()} if this tuple is empty
     * @see #sum()
     */
    public abstract OptionalDouble average();

    /**
     * Returns the statistical median as a {@code double}.
     * For odd arities, the result is the middle element in sorted order. For even arities,
     * the result is the arithmetic mean of the two middle elements. Use {@link #lowerMedian()}
     * to select the lower of those elements.
     *
     * <p>Ordering follows {@link Double#compare(double, double)}. Negative zero precedes positive zero,
     * and all NaNs sort after positive infinity.</p>
     *
     * <p>The midpoint of two finite values is computed without overflow, including for
     * {@link Double#MAX_VALUE}. A pair of negative zeros has a negative-zero midpoint.
     * The result is {@code NaN} if a middle value is {@code NaN} or the two middle values are opposite
     * infinities. Both {@link #min()} and {@link #max()} propagate any {@code NaN}.</p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * DoubleTuple.of(3.0, 1.0, 2.0).median();          // returns 2.0
     * DoubleTuple.of(4.0, 1.0, 3.0, 2.0).median();     // returns 2.5
     * DoubleTuple.of(1.0, Double.NaN, 2.0).median();   // returns 2.0
     * DoubleTuple.of().median();                       // throws NoSuchElementException
     * }</pre>
     *
     * @return the statistical median
     * @throws NoSuchElementException if this tuple is empty
     * @see #lowerMedian()
     * @see #average()
     * @see #min()
     * @see #max()
     * @see N#median(double...)
     */
    public abstract double median() throws NoSuchElementException;

    /**
     * Returns the lower median as a {@code double}.
     * For odd arities, the result is the middle element in sorted order. For even arities,
     * the result is the lower of the two middle elements. Use {@link #median()} for their mean.
     *
     * <p>Ordering follows {@link Double#compare(double, double)}. Negative zero precedes positive zero,
     * and all NaNs sort after positive infinity.</p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * DoubleTuple.of(3.0, 1.0, 2.0).lowerMedian();          // returns 2.0
     * DoubleTuple.of(4.0, 1.0, 3.0, 2.0).lowerMedian();     // returns 2.0
     * DoubleTuple.of(1.0, Double.NaN, 2.0).lowerMedian();   // returns 2.0
     * DoubleTuple.of().lowerMedian();                       // throws NoSuchElementException
     * }</pre>
     *
     * @return the lower median
     * @throws NoSuchElementException if this tuple is empty
     * @see #median()
     * @see #min()
     * @see #max()
     * @see N#lowerMedian(double...)
     */
    public abstract double lowerMedian() throws NoSuchElementException;

    /**
     * Returns a tuple of the same type and arity with the elements in reverse order.
     * Empty and single-element tuples return themselves. Larger tuples return a new instance.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * DoubleTuple.DoubleTuple2 pair = DoubleTuple.of(1.0, 2.0);
     * pair.reversed().equals(DoubleTuple.of(2.0, 1.0));   // returns true
     * pair.reversed().reversed().equals(pair);            // returns true
     * }</pre>
     *
     * @return the reversed tuple
     */
    @Override
    public abstract TP reversed();

    /**
     * Tests whether any element equals {@code value}. An empty tuple returns {@code false}.
     * Matching follows {@link Double#compare(double, double)}. All NaNs match each other,
     * and negative zero is distinct from positive zero.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * DoubleTuple.DoubleTuple2 pair = DoubleTuple.of(1.0, 2.0);
     * pair.contains(1.0);                                // returns true
     * pair.contains(10.0);                               // returns false
     * DoubleTuple.of().contains(1.0);                    // returns false
     * DoubleTuple.of(Double.NaN).contains(Double.NaN);   // returns true
     * DoubleTuple.of(-0.0).contains(0.0);                // returns false
     * }</pre>
     *
     * @param value the value to search for
     * @return {@code true} if an element equals {@code value}, otherwise {@code false}
     * @see Double#compare(double, double)
     */
    public abstract boolean contains(double value);

    /**
     * Returns a new array of length {@link #arity()} in tuple order. Changing the array
     * leaves this tuple unchanged.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * DoubleTuple.DoubleTuple2 pair = DoubleTuple.of(1.0, 2.0);
     * double[] values = pair.toArray();
     * values[0] = 2.0;
     * assert pair._1 == 1.0;
     * }</pre>
     *
     * @return a new array containing the elements in tuple order
     * @see #toList()
     * @see #stream()
     */
    public abstract double[] toArray();

    /**
     * Returns a new mutable {@link DoubleList} in tuple order. Changing the list leaves
     * this tuple and any previously returned lists unchanged.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * DoubleTuple.DoubleTuple2 pair = DoubleTuple.of(1.0, 2.0);
     * DoubleList values = pair.toList();
     * values.add(3.0);   // adds a third element to the list
     * assert values.size() == 3 && pair.arity() == 2;
     * }</pre>
     *
     * @return a new mutable list containing the elements in tuple order
     * @see #toArray()
     * @see #stream()
     */
    public DoubleList toList() {
        return DoubleList.of(toArray());
    }

    /**
     * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
     * If the action throws, the exception propagates immediately and iteration stops.
     * An empty tuple checks for a {@code null} action but never invokes it.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * DoubleTuple.DoubleTuple2 pair = DoubleTuple.of(1.0, 2.0);
     * DoubleList seen = new DoubleList();
     * pair.forEach(seen::add);          // visits the elements in order
     * seen.equals(pair.toList());       // returns true
     * DoubleTuple.of().forEach(null);   // throws IllegalArgumentException
     * }</pre>
     *
     * @param <E> the type of exception the action may throw
     * @param action the non-null action to invoke for each element
     * @throws IllegalArgumentException if {@code action} is {@code null}
     * @throws E if the action throws an exception
     * @see #stream()
     * @see #accept(Throwables.Consumer)
     */
    public abstract <E extends Exception> void forEach(Throwables.DoubleConsumer<E> action) throws IllegalArgumentException, E;

    /**
     * Returns a sequential {@link DoubleStream} in tuple order.
     * Each call returns an independent stream.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * DoubleTuple.DoubleTuple2 pair = DoubleTuple.of(1.0, 2.0);
     * pair.stream().count();               // returns 2L
     * DoubleTuple.of().stream().count();   // returns 0L
     * }</pre>
     *
     * @return a sequential stream of elements in tuple order
     * @see #toArray()
     * @see #toList()
     * @see #forEach(Throwables.DoubleConsumer)
     */
    public DoubleStream stream() {
        return DoubleStream.of(toArray());
    }

    /**
     * Returns a hash code based on the elements in tuple order.
     * Element hashes are derived from {@link Double#hashCode(double)}.
     * All NaNs hash alike, and the two signed zeros have distinct element hashes. The empty tuple has hash code {@code 1}.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * DoubleTuple.DoubleTuple2 pair = DoubleTuple.of(1.0, 2.0);
     * assert pair.hashCode() == DoubleTuple.of(1.0, 2.0).hashCode();
     * DoubleTuple.of().hashCode();   // returns 1
     * assert DoubleTuple.of(Double.NaN).hashCode() == DoubleTuple.of(-Double.NaN).hashCode();
     * }</pre>
     *
     * @return a hash code consistent with {@link #equals(Object)}
     * @see #equals(Object)
     */
    @Override
    public abstract int hashCode();

    /**
     * Tests whether {@code obj} is a {@code DoubleTuple} with the same arity and equal elements in the same order.
     * Tuples of different primitive types are distinct.
     * As in {@link Double#compare(double, double)}, all NaNs compare equal and negative zero differs from positive zero.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * DoubleTuple.DoubleTuple2 pair = DoubleTuple.of(1.0, 2.0);
     * pair.equals(DoubleTuple.of(1.0, 2.0));              // returns true
     * pair.equals(DoubleTuple.of());                      // returns false
     * pair.equals(DoubleTuple.of(2.0, 1.0));              // returns false
     * pair.equals(null);                                  // returns false
     * DoubleTuple.of(-0.0).equals(DoubleTuple.of(0.0));   // returns false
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
     * DoubleTuple.of(1.0, 2.0).toString();   // returns "(1.0, 2.0)"
     * DoubleTuple.of().toString();           // returns "()"
     * }</pre>
     *
     * @return the string representation of this tuple
     */
    @Override
    public abstract String toString();

    // Match N.sum and N.average. When the triangle-inequality sum of magnitudes is below 2^959,
    // no element or partial sum (for arity <= 9) can reach 2^960, infinity, or NaN. Only the cold
    // path checks non-finite inputs (via a single-pass 1/16-scaled sum with zero allocation) and
    // preserves the exact 2^960 threshold before falling back to exactFiniteResult.
    private static final double EXACT_THRESHOLD = 0x1p960;
    private static final double FAST_SUM_LIMIT = 0x1p959;
    private static final double NON_FINITE_SCALE = 0.0625d;

    private static boolean needsExactSum(final double value) {
        return !(Math.abs(value) < EXACT_THRESHOLD);
    }

    private static double exceptionalResult(final DoubleTuple<?> tuple, final double scaledSum, final boolean average) {
        // For <= 9 finite doubles, |sum(_i * 0.0625d)| <= (9/16) * Double.MAX_VALUE < Double.MAX_VALUE,
        // so scaledSum cannot overflow for finite inputs. Any non-finite scaledSum is therefore the
        // exact sum and mean (NaN for any NaN or opposite infinities, else the lone infinity) with
        // zero array allocation and zero polymorphic scans.
        if (!Double.isFinite(scaledSum)) {
            return scaledSum;
        }

        // All elements are finite with sum(|_i|) >= 2^959. Re-run compensated summation with the
        // exact 2^960 per-step boundary check so cancellation in [2^959, 2^960) still matches N.sum.
        final double[] values = tuple.toArray();
        double sum = 0d;
        double c = 0d;

        for (final double value : values) {
            if (needsExactSum(value)) {
                return exactFiniteResult(values, average ? values.length : 1);
            }

            final double next = sum + value;

            if (needsExactSum(next)) {
                return exactFiniteResult(values, average ? values.length : 1);
            }

            c += roundoff(sum, value, next);
            sum = next;
        }

        final double total = sum + c;
        return average ? total / values.length : total;
    }

    private static double exactFiniteResult(final double[] values, final int divisor) {
        // Use the smallest nonzero operand's ulp as a common unit. Using Double.MIN_VALUE
        // unconditionally can add over 2,000 trailing zero bits to every intermediate sum.
        int minExponent = Double.MAX_EXPONENT;
        int maxExponent = Double.MIN_EXPONENT;

        for (final double value : values) {
            if (value != 0d) {
                // Subnormals and the smallest normal numbers share the same ulp.
                final int exponent = Math.max(Double.MIN_EXPONENT, Math.getExponent(value));
                minExponent = Math.min(minExponent, exponent);
                maxExponent = Math.max(maxExponent, exponent);
            }
        }

        // A tuple has at most nine elements. Shifting each 53-bit significand left by up to six bits
        // keeps the sum's magnitude below 9 * 2^59 < 2^63, so the sum fits in a signed long.
        // Reaching the 2^960 threshold in <= 9 terms implies maxExponent >= 956, so highExponent >= 950 and
        // scale >= 898, and the final scaling cannot underflow. Because maxExponent <= 1023, scale is also
        // at most 971, so factor (2^-scale) is a normal number and multiplying by it is exact.
        final int highExponent = maxExponent - 6;

        if (minExponent >= highExponent) {
            final int scale = minExponent - (Double.PRECISION - 1);
            final double factor = Math.scalb(1d, -scale);
            long total = 0;

            for (final double value : values) {
                total += (long) (value * factor);
            }

            return Math.scalb(IntegralMean.of(total, divisor), scale);
        }

        // Group the largest operands before widening them. Opposing huge terms can
        // cancel in a long, avoiding repeated shifts and additions of up to 2,098 bits.
        final double highFactor = Math.scalb(1d, Double.PRECISION - 1 - highExponent);
        long high = 0;
        BigInteger total = BigInteger.ZERO;

        for (final double value : values) {
            if (value != 0d) {
                final int exponent = Math.max(Double.MIN_EXPONENT, Math.getExponent(value));

                if (exponent >= highExponent) {
                    high += (long) (value * highFactor);
                } else {
                    final long significand = (long) Math.scalb(value, Double.PRECISION - 1 - exponent);
                    total = total.add(BigInteger.valueOf(significand).shiftLeft(exponent - minExponent));
                }
            }
        }

        if (high != 0) {
            total = total.add(BigInteger.valueOf(high).shiftLeft(highExponent - minExponent));
        }

        return roundExactTotal(total, minExponent, divisor);
    }

    private static double roundExactTotal(final BigInteger total, final int minExponent, final int divisor) {
        // Keep up to 63 leading bits. A negative shift pads a short total after cancellation
        // to retain fractional bits during division, stopping at the Double.MIN_VALUE unit.
        final BigInteger magnitude = total.abs();
        final int shift = Math.max(Double.MIN_EXPONENT - minExponent, magnitude.bitLength() - (Long.SIZE - 1));
        final long head = magnitude.shiftRight(shift).longValue();

        // One step represents one ulp of the result, or one Double.MIN_VALUE for subnormals.
        // When shift > 0, head has 63 bits (>= 2^62), so head / divisor >= 2^62 / 9 > 2^58,
        // forcing dropped >= 6 and making step even; thus a < 1 discarded tail can only break an exact tie.
        final int dropped = Math.max(0, Long.SIZE - Long.numberOfLeadingZeros(head / divisor) - Double.PRECISION);
        final long step = (long) divisor << dropped;
        final long whole = head / step;
        final long twiceRemainder = (head % step) * 2;
        final boolean roundUp = twiceRemainder > step || (twiceRemainder == step && ((whole & 1L) != 0 || (shift > 0 && magnitude.getLowestSetBit() < shift)));
        final double rounded = roundUp ? whole + 1 : whole;

        // Negate after conversion to preserve -0.0 if a negative mean underflows.
        return Math.scalb(total.signum() < 0 ? -rounded : rounded, shift + dropped + minExponent - (Double.PRECISION - 1));
    }

    // Mix Double.hashCode via a 32-bit bijection (Murmur3 avalanche step) so even-arity tuples do not
    // deterministically collide with their element-wise negations under the 31-multiplier polynomial
    // (31 * 2^31 + 2^31 == 0 mod 2^32) and small-double coordinates do not cluster after HashMap's
    // own (h ^ (h >>> 16)) bucket spreading.
    private static int elementHash(final double value) {
        int h = Double.hashCode(value);
        h ^= h >>> 16;
        h *= 0x85ebca6b;
        return h ^ (h >>> 13);
    }

    // Raw-bit equality matches Double.compare(a, b) == 0 for all finite/infinite values (including -0.0 != +0.0)
    // without NaN canonicalization or FP branch overhead; NaN payloads match via the short-circuit fallback.
    private static boolean same(final double a, final double b) {
        return Double.doubleToRawLongBits(a) == Double.doubleToRawLongBits(b) || (Double.isNaN(a) && Double.isNaN(b));
    }

    // Recover the part lost when rounding sum + value to next via Neumaier's formula (package-private
    // for reuse by FloatTuple). Subtracting next from the larger-magnitude operand first keeps the
    // subtraction exact for finite sums (callers must ensure next is finite or discard the correction
    // when non-finite), and Neumaier's 2-FP-add critical path is faster than Knuth 2Sum under HotSpot C2.
    static double roundoff(final double sum, final double value, final double next) {
        return Math.abs(sum) >= Math.abs(value) ? (sum - next) + value : (value - next) + sum;
    }

    // Flat unrolled compensated sums for the fast path (all magnitudes and partial sums < 2^960).
    // Start at 0d + _1 so an all-negative-zero input sums to +0.0, matching N.sum bit-for-bit.
    private static double compensatedSum(final double _1, final double _2, final double _3) {
        final double s1 = 0d + _1;
        final double s2 = s1 + _2;
        double c = roundoff(s1, _2, s2);
        final double s3 = s2 + _3;
        c += roundoff(s2, _3, s3);

        return s3 + c;
    }

    private static double compensatedSum(final double _1, final double _2, final double _3, final double _4) {
        final double s1 = 0d + _1;
        final double s2 = s1 + _2;
        double c = roundoff(s1, _2, s2);
        final double s3 = s2 + _3;
        c += roundoff(s2, _3, s3);
        final double s4 = s3 + _4;
        c += roundoff(s3, _4, s4);

        return s4 + c;
    }

    private static double compensatedSum(final double _1, final double _2, final double _3, final double _4, final double _5) {
        final double s1 = 0d + _1;
        final double s2 = s1 + _2;
        double c = roundoff(s1, _2, s2);
        final double s3 = s2 + _3;
        c += roundoff(s2, _3, s3);
        final double s4 = s3 + _4;
        c += roundoff(s3, _4, s4);
        final double s5 = s4 + _5;
        c += roundoff(s4, _5, s5);

        return s5 + c;
    }

    private static double compensatedSum(final double _1, final double _2, final double _3, final double _4, final double _5, final double _6) {
        final double s1 = 0d + _1;
        final double s2 = s1 + _2;
        double c = roundoff(s1, _2, s2);
        final double s3 = s2 + _3;
        c += roundoff(s2, _3, s3);
        final double s4 = s3 + _4;
        c += roundoff(s3, _4, s4);
        final double s5 = s4 + _5;
        c += roundoff(s4, _5, s5);
        final double s6 = s5 + _6;
        c += roundoff(s5, _6, s6);

        return s6 + c;
    }

    private static double compensatedSum(final double _1, final double _2, final double _3, final double _4, final double _5, final double _6,
            final double _7) {
        final double s1 = 0d + _1;
        final double s2 = s1 + _2;
        double c = roundoff(s1, _2, s2);
        final double s3 = s2 + _3;
        c += roundoff(s2, _3, s3);
        final double s4 = s3 + _4;
        c += roundoff(s3, _4, s4);
        final double s5 = s4 + _5;
        c += roundoff(s4, _5, s5);
        final double s6 = s5 + _6;
        c += roundoff(s5, _6, s6);
        final double s7 = s6 + _7;
        c += roundoff(s6, _7, s7);

        return s7 + c;
    }

    private static double compensatedSum(final double _1, final double _2, final double _3, final double _4, final double _5, final double _6, final double _7,
            final double _8) {
        final double s1 = 0d + _1;
        final double s2 = s1 + _2;
        double c = roundoff(s1, _2, s2);
        final double s3 = s2 + _3;
        c += roundoff(s2, _3, s3);
        final double s4 = s3 + _4;
        c += roundoff(s3, _4, s4);
        final double s5 = s4 + _5;
        c += roundoff(s4, _5, s5);
        final double s6 = s5 + _6;
        c += roundoff(s5, _6, s6);
        final double s7 = s6 + _7;
        c += roundoff(s6, _7, s7);
        final double s8 = s7 + _8;
        c += roundoff(s7, _8, s8);

        return s8 + c;
    }

    private static double compensatedSum(final double _1, final double _2, final double _3, final double _4, final double _5, final double _6, final double _7,
            final double _8, final double _9) {
        final double s1 = 0d + _1;
        final double s2 = s1 + _2;
        double c = roundoff(s1, _2, s2);
        final double s3 = s2 + _3;
        c += roundoff(s2, _3, s3);
        final double s4 = s3 + _4;
        c += roundoff(s3, _4, s4);
        final double s5 = s4 + _5;
        c += roundoff(s4, _5, s5);
        final double s6 = s5 + _6;
        c += roundoff(s5, _6, s6);
        final double s7 = s6 + _7;
        c += roundoff(s6, _7, s7);
        final double s8 = s7 + _8;
        c += roundoff(s7, _8, s8);
        final double s9 = s8 + _9;
        c += roundoff(s8, _9, s9);

        return s9 + c;
    }

    /**
     * The empty {@link DoubleTuple} (arity zero).
     *
     * <p>Use {@link DoubleTuple#of()} to obtain the shared instance. The constructor is package-private.
     * Because this type is public, a {@code switch} over {@link DoubleTuple} can match all ten arities
     * without a {@code default} branch.</p>
     *
     * <p>{@link #reversed()} returns this instance. {@link #contains(double)} always returns
     * {@code false}, and {@link #stream()} returns an empty stream.</p>
     *
     * <p>{@link #sum()} returns {@code 0.0}, and
     * {@link #average()} returns an empty {@link OptionalDouble}.
     * {@link #min()}, {@link #max()}, {@link #lowerMedian()}, and {@link #median()} throw
     * {@link NoSuchElementException}.</p>
     *
     * <pre>{@code
     * DoubleTuple.DoubleTuple0 empty = DoubleTuple.of();
     * assert empty.reversed() == empty;
     * assert empty.toOptional().isPresent();
     * }</pre>
     *
     * @see DoubleTuple#of()
     */
    public static final class DoubleTuple0 extends DoubleTuple<DoubleTuple0> implements EmptyTuple {

        /** The shared empty {@code double} tuple. */
        private static final DoubleTuple0 EMPTY = new DoubleTuple0();

        /**
         * Constructs an empty tuple.
         */
        DoubleTuple0() {
        }

        /**
         * Returns the number of elements in this tuple, which is always {@code 0}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of().arity();   // returns 0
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
         * DoubleTuple.of().min();   // throws NoSuchElementException
         * }</pre>
         *
         * @return never returns normally
         * @throws NoSuchElementException always
         * @see #max()
         */
        @Override
        public double min() throws NoSuchElementException {
            throw new NoSuchElementException("Cannot compute min() for an empty tuple");
        }

        /**
         * Always throws {@link NoSuchElementException} because this tuple is empty.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of().max();   // throws NoSuchElementException
         * }</pre>
         *
         * @return never returns normally
         * @throws NoSuchElementException always
         * @see #min()
         */
        @Override
        public double max() throws NoSuchElementException {
            throw new NoSuchElementException("Cannot compute max() for an empty tuple");
        }

        /**
         * Returns {@code 0.0} because this tuple has no elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of().sum();   // returns 0.0
         * }</pre>
         *
         * @return {@code 0.0}
         * @see #average()
         */
        @Override
        public double sum() {
            return 0;
        }

        /**
         * Returns an empty {@link OptionalDouble} because this tuple has no elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of().average().isEmpty();   // returns true
         * }</pre>
         *
         * @return {@link OptionalDouble#empty()}
         * @see #sum()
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
         * DoubleTuple.of().median();   // throws NoSuchElementException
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
         * DoubleTuple.of().lowerMedian();   // throws NoSuchElementException
         * }</pre>
         *
         * @return never returns normally
         * @throws NoSuchElementException always
         * @see #median()
         */
        @Override
        public double lowerMedian() throws NoSuchElementException {
            throw new NoSuchElementException("Cannot compute lowerMedian() for an empty tuple");
        }

        /**
         * Returns this tuple because it has no elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.DoubleTuple0 empty = DoubleTuple.of();
         * assert empty.reversed() == empty;
         * }</pre>
         *
         * @return {@code this}
         */
        @Override
        public DoubleTuple0 reversed() {
            return this;
        }

        /**
         * Returns {@code false} because this tuple has no elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of().contains(1.0);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code false}
         */
        @Override
        public boolean contains(final double value) {
            return false;
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public double[] toArray() {
            return new double[0];
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public DoubleList toList() {
            return new DoubleList();
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public <E extends Exception> void forEach(final Throwables.DoubleConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public DoubleStream stream() {
            return DoubleStream.empty();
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
            return obj instanceof DoubleTuple0;
        }

        /**
         * Returns the string {@code "()"} for this empty tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of().toString();   // returns "()"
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
     * An immutable tuple of one {@code double} value.
     *
     * <p>The public final field {@link #_1} holds the only value.
     * {@link #reversed()} returns this instance.</p>
     *
     * <p>{@link #min()}, {@link #max()}, {@link #sum()}, {@link #median()}, and {@link #lowerMedian()} return the
     * value of {@code _1}, and {@link #average()} returns an {@link OptionalDouble} containing it.
     * All preserve negative zero.</p>
     *
     * <pre>{@code
     * DoubleTuple.DoubleTuple1 single = DoubleTuple.of(1.0);
     * assert single._1 == 1.0;
     * assert single.reversed() == single;
     * }</pre>
     *
     * @see DoubleTuple#of(double)
     */
    public static final class DoubleTuple1 extends DoubleTuple<DoubleTuple1> {

        /** The only {@code double} value in this tuple. */
        public final double _1;

        /**
         * Constructs a tuple with its element set to {@code 0.0}.
         */
        DoubleTuple1() {
            this(0);
        }

        /**
         * Constructs a tuple with the specified value.
         *
         * @param _1 the only {@code double} value
         */
        DoubleTuple1(final double _1) {
            this._1 = _1;
        }

        /**
         * Returns the number of elements in this tuple, which is always {@code 1}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of(1.0).arity();   // returns 1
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
         * DoubleTuple.of(1.0).min();   // returns 1.0
         * }</pre>
         *
         * @return {@code _1}
         * @see #max()
         */
        @Override
        public double min() {
            return _1;
        }

        /**
         * Returns the only element in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of(1.0).max();   // returns 1.0
         * }</pre>
         *
         * @return {@code _1}
         * @see #min()
         */
        @Override
        public double max() {
            return _1;
        }

        /**
         * Returns the only element as a {@code double}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of(1.0).sum();   // returns 1.0
         * }</pre>
         *
         * @return {@code _1}
         * @see #average()
         * @see DoubleTuple#sum()
         */
        @Override
        public double sum() {
            return _1;
        }

        /**
         * Returns an {@link OptionalDouble} containing the only element.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of(1.0).average().getAsDouble();   // returns 1.0
         * }</pre>
         *
         * @return an {@link OptionalDouble} containing the arithmetic mean
         * @see #sum()
         * @see DoubleTuple#average()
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
         * DoubleTuple.of(1.0).median();   // returns 1.0
         * }</pre>
         *
         * @return {@code _1}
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
         * DoubleTuple.of(1.0).lowerMedian();   // returns 1.0
         * }</pre>
         *
         * @return {@code _1}
         * @see #median()
         */
        @Override
        public double lowerMedian() {
            return _1;
        }

        /**
         * Returns this tuple because its only element stays in place.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.DoubleTuple1 single = DoubleTuple.of(1.0);
         * assert single.reversed() == single;
         * }</pre>
         *
         * @return {@code this}
         */
        @Override
        public DoubleTuple1 reversed() {
            return this;
        }

        /**
         * Tests whether the only element equals {@code value}.
         * Matching follows {@link Double#compare(double, double)}. All NaNs match each other,
         * and negative zero is distinct from positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.DoubleTuple1 single = DoubleTuple.of(1.0);
         * single.contains(1.0);    // returns true
         * single.contains(10.0);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if {@code _1} equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final double value) {
            return same(_1, value);
        }

        /**
         * Invokes {@code action} once with {@code _1}, passing the primitive value directly.
         * If the action throws, the exception propagates immediately.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.DoubleTuple1 single = DoubleTuple.of(1.0);
         * DoubleList seen = new DoubleList();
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
        public <E extends Exception> void forEach(final Throwables.DoubleConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1);
        }

        /**
         * Returns a hash code based on the single element.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.DoubleTuple1 single = DoubleTuple.of(1.0);
         * assert single.hashCode() == DoubleTuple.of(1.0).hashCode();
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
         * Tests whether {@code obj} is a {@code DoubleTuple1} with an equal element.
         * As in {@link Double#compare(double, double)}, all NaNs compare equal and negative zero differs from positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.DoubleTuple1 single = DoubleTuple.of(1.0);
         * var copy = DoubleTuple.of(1.0);
         * single.equals(copy);               // returns true
         * single.equals(DoubleTuple.of());   // returns false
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
            } else if (!(obj instanceof final DoubleTuple1 other)) {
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
         * DoubleTuple.of(1.0).toString();   // returns "(1.0)"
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
        public double[] toArray() {
            return new double[] { _1 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public DoubleList toList() {
            return DoubleList.of(new double[] { _1 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public DoubleStream stream() {
            return DoubleStream.of(new double[] { _1 });
        }

    }

    /**
     * An immutable tuple of two {@code double} values.
     *
     * <p>The public final fields {@link #_1} and {@link #_2} hold the values in argument order.</p>
     *
     * <p>The overloads {@link #accept(Throwables.DoubleBiConsumer) accept},
     * {@link #map(Throwables.DoubleBiFunction) map}, and {@link #filter(Throwables.DoubleBiPredicate) filter}
     * pass both primitive values as separate arguments. The inherited
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} methods pass the whole pair as one argument.</p>
     *
     * <pre>{@code
     * DoubleTuple.DoubleTuple2 pair = DoubleTuple.of(1.0, 2.0);
     * assert pair.map((a, b) -> a < b);
     * assert pair.map(t -> t.arity()) == 2;
     * }</pre>
     *
     * @see DoubleTuple#of(double, double)
     */
    public static final class DoubleTuple2 extends DoubleTuple<DoubleTuple2> {

        /** The first {@code double} value in this tuple. */
        public final double _1;
        /** The second {@code double} value in this tuple. */
        public final double _2;

        /**
         * Constructs a tuple with all elements set to {@code 0.0}.
         */
        DoubleTuple2() {
            this(0, 0);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code double} value
         * @param _2 the second {@code double} value
         */
        DoubleTuple2(final double _1, final double _2) {
            this._1 = _1;
            this._2 = _2;
        }

        /**
         * Returns the number of elements in this tuple, which is always {@code 2}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of(1.0, 2.0).arity();   // returns 2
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
         * DoubleTuple.of(2.0, 1.0).min();   // returns 1.0
         * }</pre>
         *
         * @return the smallest element
         * @see #max()
         */
        @Override
        public double min() {
            return Math.min(_1, _2);
        }

        /**
         * Returns the largest element in this tuple.
         * Any {@code NaN} produces {@code NaN}. Negative zero is less than positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of(2.0, 1.0).max();   // returns 2.0
         * }</pre>
         *
         * @return the largest element
         * @see #min()
         */
        @Override
        public double max() {
            return Math.max(_1, _2);
        }

        /**
         * Returns the sum of the elements as a {@code double}.
         * A {@code NaN} or infinities of both signs yield {@code NaN}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of(1.0, 2.0).sum();   // returns 3.0
         * }</pre>
         *
         * @return the sum of the elements
         * @see #average()
         * @see DoubleTuple#sum()
         */
        @Override
        public double sum() {
            // Starting from 0.0 preserves +0.0 for (-0.0, -0.0) and matches two-element compensated summation in N.sum bit-for-bit
            // (apart from the unspecified bit pattern of a NaN result): the compensation term is the exact rounding error of
            // _1 + _2, so adding it back leaves the rounded sum unchanged.
            return 0.0 + _1 + _2;
        }

        /**
         * Returns the arithmetic mean of the elements as an {@link OptionalDouble}.
         * Finite values yield a finite mean even if {@link #sum()} overflows.
         * For two negative zeros, the mean is positive zero and {@link #median()} is negative zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of(1.0, 2.0).average().getAsDouble();     // returns 1.5
         * DoubleTuple.of(-0.0, -0.0).average().getAsDouble();   // returns 0.0
         * }</pre>
         *
         * @return an {@link OptionalDouble} containing the arithmetic mean
         * @see #sum()
         * @see DoubleTuple#average()
         */
        @Override
        public OptionalDouble average() {
            // N.average starts at +0.0. In contrast, median() preserves two negative zeros.
            return OptionalDouble.of(FloatingMedian.midpoint(0d + _1, _2));
        }

        /**
         * Returns the arithmetic mean of the two elements as a {@code double}.
         * The mean of two finite values cannot overflow. A pair of negative zeros has a negative-zero midpoint.
         * Any {@code NaN} or opposite infinities yield {@code NaN}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of(2.0, 1.0).median();     // returns 1.5
         * DoubleTuple.of(-0.0, -0.0).median();   // returns -0.0
         * }</pre>
         *
         * @return the statistical median
         * @see #lowerMedian()
         */
        @Override
        public double median() {
            return FloatingMedian.midpoint(_1, _2);
        }

        /**
         * Returns the smaller of the two elements under {@link Double#compare(double, double)}.
         * NaNs sort last, and negative zero precedes positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of(2.0, 1.0).lowerMedian();   // returns 1.0
         * }</pre>
         *
         * @return the lower median
         * @see #median()
         */
        @Override
        public double lowerMedian() {
            final double min = Math.min(_1, _2);
            return Double.isNaN(min) ? (Double.isNaN(_2) ? _1 : _2) : min;
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.DoubleTuple2 pair = DoubleTuple.of(1.0, 2.0);
         * assert pair.reversed()._1 == pair._2;
         * assert pair.reversed()._2 == pair._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_2, _1)}
         */
        @Override
        public DoubleTuple2 reversed() {
            return new DoubleTuple2(_2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         * Matching follows {@link Double#compare(double, double)}. All NaNs match each other,
         * and negative zero is distinct from positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.DoubleTuple2 pair = DoubleTuple.of(1.0, 2.0);
         * pair.contains(1.0);    // returns true
         * pair.contains(10.0);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final double value) {
            if (Double.isNaN(value)) {
                return Double.isNaN(_1) || Double.isNaN(_2);
            }

            // For non-NaN values, raw bit equality matches Double.compare == 0 (distinguishing -0.0 from +0.0).
            final long bits = Double.doubleToRawLongBits(value);
            return Double.doubleToRawLongBits(_1) == bits || Double.doubleToRawLongBits(_2) == bits;
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         * Use {@link #accept(Throwables.DoubleBiConsumer) accept} to pass both elements in one call.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.DoubleTuple2 pair = DoubleTuple.of(1.0, 2.0);
         * DoubleList seen = new DoubleList();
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
         * @see #accept(Throwables.DoubleBiConsumer)
         */
        @Override
        public <E extends Exception> void forEach(final Throwables.DoubleConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1);
            action.accept(_2);
        }

        /**
         * Invokes {@code action} once with {@code (_1, _2)} as separate primitive arguments.
         * The inherited {@link #accept(Throwables.Consumer) accept} method passes the whole pair as one argument.
         * Use {@link #forEach(Throwables.DoubleConsumer) forEach} to visit each element separately.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.DoubleTuple2 pair = DoubleTuple.of(1.0, 2.0);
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
         * @see #forEach(Throwables.DoubleConsumer)
         * @see #map(Throwables.DoubleBiFunction)
         * @see #filter(Throwables.DoubleBiPredicate)
         */
        public <E extends Exception> void accept(final Throwables.DoubleBiConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1, _2);
        }

        /**
         * Applies {@code mapper} once to {@code (_1, _2)} as separate primitive arguments.
         * The inherited {@link #map(Throwables.Function) map} method passes the whole pair as one argument.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.DoubleTuple2 pair = DoubleTuple.of(1.0, 2.0);
         * double sum = pair.map((a, b) -> a + b);
         * assert sum == 3.0;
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
         * @see #accept(Throwables.DoubleBiConsumer)
         * @see #filter(Throwables.DoubleBiPredicate)
         */
        @MayReturnNull
        public <U, E extends Exception> U map(final Throwables.DoubleBiFunction<? extends U, E> mapper) throws IllegalArgumentException, E {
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
         * DoubleTuple.DoubleTuple2 pair = DoubleTuple.of(1.0, 2.0);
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
         * @see #accept(Throwables.DoubleBiConsumer)
         * @see #map(Throwables.DoubleBiFunction)
         * @see #toOptional()
         */
        public <E extends Exception> Optional<DoubleTuple2> filter(final Throwables.DoubleBiPredicate<E> predicate) throws IllegalArgumentException, E {
            N.checkArgNotNull(predicate, cs.predicate);

            return predicate.test(_1, _2) ? Optional.of(this) : Optional.empty();
        }

        /**
         * Returns a hash code based on the elements in tuple order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.DoubleTuple2 pair = DoubleTuple.of(1.0, 2.0);
         * assert pair.hashCode() == DoubleTuple.of(1.0, 2.0).hashCode();
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            return 31 * (31 + elementHash(_1)) + elementHash(_2);
        }

        /**
         * Tests whether {@code obj} is a {@code DoubleTuple2} with equal elements in the same order.
         * As in {@link Double#compare(double, double)}, all NaNs compare equal and negative zero differs from positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.DoubleTuple2 pair = DoubleTuple.of(1.0, 2.0);
         * var copy = DoubleTuple.of(1.0, 2.0);
         * pair.equals(copy);               // returns true
         * pair.equals(DoubleTuple.of());   // returns false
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
            } else if (!(obj instanceof final DoubleTuple2 other)) {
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
         * DoubleTuple.of(1.0, 2.0).toString();   // returns "(1.0, 2.0)"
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
        public double[] toArray() {
            return new double[] { _1, _2 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public DoubleList toList() {
            return DoubleList.of(new double[] { _1, _2 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public DoubleStream stream() {
            return DoubleStream.of(new double[] { _1, _2 });
        }

    }

    /**
     * An immutable tuple of three {@code double} values.
     *
     * <p>The public final fields {@link #_1}, {@link #_2}, and {@link #_3} hold the values in argument order.</p>
     *
     * <p>The overloads {@link #accept(Throwables.DoubleTriConsumer) accept},
     * {@link #map(Throwables.DoubleTriFunction) map}, and {@link #filter(Throwables.DoubleTriPredicate) filter}
     * pass all three primitive values as separate arguments. The inherited
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} methods pass the whole triple as one argument.</p>
     *
     * <pre>{@code
     * DoubleTuple.DoubleTuple3 triple = DoubleTuple.of(1.0, 2.0, 3.0);
     * assert triple.map((a, b, c) -> a < b && b < c);
     * assert triple.map(t -> t.arity()) == 3;
     * }</pre>
     *
     * @see DoubleTuple#of(double, double, double)
     */
    public static final class DoubleTuple3 extends DoubleTuple<DoubleTuple3> {

        /** The first {@code double} value in this tuple. */
        public final double _1;
        /** The second {@code double} value in this tuple. */
        public final double _2;
        /** The third {@code double} value in this tuple. */
        public final double _3;

        /**
         * Constructs a tuple with all elements set to {@code 0.0}.
         */
        DoubleTuple3() {
            this(0, 0, 0);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code double} value
         * @param _2 the second {@code double} value
         * @param _3 the third {@code double} value
         */
        DoubleTuple3(final double _1, final double _2, final double _3) {
            this._1 = _1;
            this._2 = _2;
            this._3 = _3;
        }

        /**
         * Returns the number of elements in this tuple, which is always {@code 3}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of(1.0, 2.0, 3.0).arity();   // returns 3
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
         * DoubleTuple.of(3.0, 2.0, 1.0).min();   // returns 1.0
         * }</pre>
         *
         * @return the smallest element
         * @see #max()
         */
        @Override
        public double min() {
            return Math.min(Math.min(_1, _2), _3);
        }

        /**
         * Returns the largest element in this tuple.
         * Any {@code NaN} produces {@code NaN}. Negative zero is less than positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of(3.0, 2.0, 1.0).max();   // returns 3.0
         * }</pre>
         *
         * @return the largest element
         * @see #min()
         */
        @Override
        public double max() {
            return Math.max(Math.max(_1, _2), _3);
        }

        /**
         * Returns the sum of the elements as a {@code double}.
         * A {@code NaN} or infinities of both signs yield {@code NaN}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of(1.0, 2.0, 3.0).sum();          // returns 6.0
         * DoubleTuple.of(1.0E16, 1.0, -1.0E16).sum();   // returns 1.0
         * }</pre>
         *
         * @return the sum of the elements
         * @see #average()
         * @see DoubleTuple#sum()
         */
        @Override
        public double sum() {
            if ((Math.abs(_1) + Math.abs(_2)) + Math.abs(_3) < FAST_SUM_LIMIT) {
                return compensatedSum(_1, _2, _3);
            }

            return exceptionalResult(this, scaledSum(), false);
        }

        private double scaledSum() {
            return (_1 * NON_FINITE_SCALE + _2 * NON_FINITE_SCALE) + _3 * NON_FINITE_SCALE;
        }

        /**
         * Returns the arithmetic mean of the elements as an {@link OptionalDouble}.
         * Finite values yield a finite mean even if {@link #sum()} overflows.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of(1.0, 2.0, 3.0).average().getAsDouble();   // returns 2.0
         * }</pre>
         *
         * @return an {@link OptionalDouble} containing the arithmetic mean
         * @see #sum()
         * @see DoubleTuple#average()
         */
        @Override
        public OptionalDouble average() {
            final double mean = (Math.abs(_1) + Math.abs(_2)) + Math.abs(_3) < FAST_SUM_LIMIT ? compensatedSum(_1, _2, _3) / 3d
                    : exceptionalResult(this, scaledSum(), true);

            return OptionalDouble.of(mean);
        }

        /**
         * Returns the middle element in sorted order.
         * Ordering follows {@link Double#compare(double, double)}. NaNs sort last, and negative zero precedes positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of(3.0, 2.0, 1.0).median();   // returns 2.0
         * }</pre>
         *
         * @return the statistical median
         * @see #lowerMedian()
         */
        @Override
        public double median() {
            return lowerMedian();
        }

        /**
         * Returns the middle element in sorted order.
         * Ordering follows {@link Double#compare(double, double)}. NaNs sort last, and negative zero precedes positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of(3.0, 2.0, 1.0).lowerMedian();   // returns 2.0
         * }</pre>
         *
         * @return the lower median
         * @see #median()
         */
        @Override
        public double lowerMedian() {
            return FloatingMedian.of(_1, _2, _3);
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.DoubleTuple3 triple = DoubleTuple.of(1.0, 2.0, 3.0);
         * assert triple.reversed()._1 == triple._3;
         * assert triple.reversed()._3 == triple._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_3, _2, _1)}
         */
        @Override
        public DoubleTuple3 reversed() {
            return new DoubleTuple3(_3, _2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         * Matching follows {@link Double#compare(double, double)}. All NaNs match each other,
         * and negative zero is distinct from positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.DoubleTuple3 triple = DoubleTuple.of(1.0, 2.0, 3.0);
         * triple.contains(1.0);    // returns true
         * triple.contains(10.0);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final double value) {
            if (Double.isNaN(value)) {
                return Double.isNaN(_1) || Double.isNaN(_2) || Double.isNaN(_3);
            }

            // For non-NaN values, raw bit equality matches Double.compare == 0 (distinguishing -0.0 from +0.0).
            final long bits = Double.doubleToRawLongBits(value);
            return Double.doubleToRawLongBits(_1) == bits || Double.doubleToRawLongBits(_2) == bits || Double.doubleToRawLongBits(_3) == bits;
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         * Use {@link #accept(Throwables.DoubleTriConsumer) accept} to pass all three elements in one call.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.DoubleTuple3 triple = DoubleTuple.of(1.0, 2.0, 3.0);
         * DoubleList seen = new DoubleList();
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
         * @see #accept(Throwables.DoubleTriConsumer)
         */
        @Override
        public <E extends Exception> void forEach(final Throwables.DoubleConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1);
            action.accept(_2);
            action.accept(_3);
        }

        /**
         * Invokes {@code action} once with {@code (_1, _2, _3)} as separate primitive arguments.
         * The inherited {@link #accept(Throwables.Consumer) accept} method passes the whole triple as one argument.
         * Use {@link #forEach(Throwables.DoubleConsumer) forEach} to visit each element separately.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.DoubleTuple3 triple = DoubleTuple.of(1.0, 2.0, 3.0);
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
         * @see #forEach(Throwables.DoubleConsumer)
         * @see #map(Throwables.DoubleTriFunction)
         * @see #filter(Throwables.DoubleTriPredicate)
         */
        public <E extends Exception> void accept(final Throwables.DoubleTriConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1, _2, _3);
        }

        /**
         * Applies {@code mapper} once to {@code (_1, _2, _3)} as separate primitive arguments.
         * The inherited {@link #map(Throwables.Function) map} method passes the whole triple as one argument.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.DoubleTuple3 triple = DoubleTuple.of(1.0, 2.0, 3.0);
         * double sum = triple.map((a, b, c) -> a + b + c);
         * assert sum == 6.0;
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
         * @see #accept(Throwables.DoubleTriConsumer)
         * @see #filter(Throwables.DoubleTriPredicate)
         */
        @MayReturnNull
        public <U, E extends Exception> U map(final Throwables.DoubleTriFunction<? extends U, E> mapper) throws IllegalArgumentException, E {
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
         * DoubleTuple.DoubleTuple3 triple = DoubleTuple.of(1.0, 2.0, 3.0);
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
         * @see #accept(Throwables.DoubleTriConsumer)
         * @see #map(Throwables.DoubleTriFunction)
         * @see #toOptional()
         */
        public <E extends Exception> Optional<DoubleTuple3> filter(final Throwables.DoubleTriPredicate<E> predicate) throws IllegalArgumentException, E {
            N.checkArgNotNull(predicate, cs.predicate);

            return predicate.test(_1, _2, _3) ? Optional.of(this) : Optional.empty();
        }

        /**
         * Returns a hash code based on the elements in tuple order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.DoubleTuple3 triple = DoubleTuple.of(1.0, 2.0, 3.0);
         * assert triple.hashCode() == DoubleTuple.of(1.0, 2.0, 3.0).hashCode();
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            final int result = 31 * (31 + elementHash(_1)) + elementHash(_2);
            return 31 * result + elementHash(_3);
        }

        /**
         * Tests whether {@code obj} is a {@code DoubleTuple3} with equal elements in the same order.
         * As in {@link Double#compare(double, double)}, all NaNs compare equal and negative zero differs from positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.DoubleTuple3 triple = DoubleTuple.of(1.0, 2.0, 3.0);
         * var copy = DoubleTuple.of(1.0, 2.0, 3.0);
         * triple.equals(copy);               // returns true
         * triple.equals(DoubleTuple.of());   // returns false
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
            } else if (!(obj instanceof final DoubleTuple3 other)) {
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
         * DoubleTuple.of(1.0, 2.0, 3.0).toString();   // returns "(1.0, 2.0, 3.0)"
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
        public double[] toArray() {
            return new double[] { _1, _2, _3 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public DoubleList toList() {
            return DoubleList.of(new double[] { _1, _2, _3 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public DoubleStream stream() {
            return DoubleStream.of(new double[] { _1, _2, _3 });
        }

    }

    /**
     * An immutable tuple of four {@code double} values.
     *
     * <p>The public final fields {@link #_1} through {@link #_4} hold the values in argument order.
     * Use {@link #forEach(Throwables.DoubleConsumer) forEach} or {@link #stream()} to visit individual values.
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} operate on the whole tuple.</p>
     *
     * <pre>{@code
     * DoubleTuple.DoubleTuple4 tuple = DoubleTuple.of(1.0, 2.0, 3.0, 4.0);
     * assert tuple._1 == 1.0;
     * assert tuple.reversed()._1 == tuple._4;
     * }</pre>
     *
     * @see DoubleTuple#of(double, double, double, double)
     */
    public static final class DoubleTuple4 extends DoubleTuple<DoubleTuple4> {

        /** The first {@code double} value in this tuple. */
        public final double _1;
        /** The second {@code double} value in this tuple. */
        public final double _2;
        /** The third {@code double} value in this tuple. */
        public final double _3;
        /** The fourth {@code double} value in this tuple. */
        public final double _4;

        /**
         * Constructs a tuple with all elements set to {@code 0.0}.
         */
        DoubleTuple4() {
            this(0, 0, 0, 0);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code double} value
         * @param _2 the second {@code double} value
         * @param _3 the third {@code double} value
         * @param _4 the fourth {@code double} value
         */
        DoubleTuple4(final double _1, final double _2, final double _3, final double _4) {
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
         * DoubleTuple.of(1.0, 2.0, 3.0, 4.0).arity();   // returns 4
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
         * DoubleTuple.of(4.0, 3.0, 2.0, 1.0).min();   // returns 1.0
         * }</pre>
         *
         * @return the smallest element
         * @see #max()
         */
        @Override
        public double min() {
            return Math.min(Math.min(_1, _2), Math.min(_3, _4));
        }

        /**
         * Returns the largest element in this tuple.
         * Any {@code NaN} produces {@code NaN}. Negative zero is less than positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of(4.0, 3.0, 2.0, 1.0).max();   // returns 4.0
         * }</pre>
         *
         * @return the largest element
         * @see #min()
         */
        @Override
        public double max() {
            return Math.max(Math.max(_1, _2), Math.max(_3, _4));
        }

        /**
         * Returns the sum of the elements as a {@code double}.
         * A {@code NaN} or infinities of both signs yield {@code NaN}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of(1.0, 2.0, 3.0, 4.0).sum();   // returns 10.0
         * }</pre>
         *
         * @return the sum of the elements
         * @see #average()
         * @see DoubleTuple#sum()
         */
        @Override
        public double sum() {
            if ((Math.abs(_1) + Math.abs(_2)) + (Math.abs(_3) + Math.abs(_4)) < FAST_SUM_LIMIT) {
                return compensatedSum(_1, _2, _3, _4);
            }

            return exceptionalResult(this, scaledSum(), false);
        }

        private double scaledSum() {
            return (_1 * NON_FINITE_SCALE + _2 * NON_FINITE_SCALE) + (_3 * NON_FINITE_SCALE + _4 * NON_FINITE_SCALE);
        }

        /**
         * Returns the arithmetic mean of the elements as an {@link OptionalDouble}.
         * Finite values yield a finite mean even if {@link #sum()} overflows.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of(1.0, 2.0, 3.0, 4.0).average().getAsDouble();   // returns 2.5
         * }</pre>
         *
         * @return an {@link OptionalDouble} containing the arithmetic mean
         * @see #sum()
         * @see DoubleTuple#average()
         */
        @Override
        public OptionalDouble average() {
            final double mean = (Math.abs(_1) + Math.abs(_2)) + (Math.abs(_3) + Math.abs(_4)) < FAST_SUM_LIMIT ? compensatedSum(_1, _2, _3, _4) * 0.25d
                    : exceptionalResult(this, scaledSum(), true);

            return OptionalDouble.of(mean);
        }

        /**
         * Returns the arithmetic mean of the two middle elements in sorted order as a {@code double}.
         * Ordering follows {@link Double#compare(double, double)}. NaNs sort last, and negative zero precedes positive zero.
         * The mean of two finite values cannot overflow. Opposite infinities yield {@code NaN}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of(4.0, 3.0, 2.0, 1.0).median();   // returns 2.5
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
         * Ordering follows {@link Double#compare(double, double)}. NaNs sort last, and negative zero precedes positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of(4.0, 3.0, 2.0, 1.0).lowerMedian();   // returns 2.0
         * }</pre>
         *
         * @return the lower median
         * @see #median()
         */
        @Override
        public double lowerMedian() {
            return FloatingMedian.lower(_1, _2, _3, _4);
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.DoubleTuple4 tuple = DoubleTuple.of(1.0, 2.0, 3.0, 4.0);
         * assert tuple.reversed()._1 == tuple._4;
         * assert tuple.reversed()._4 == tuple._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_4, _3, _2, _1)}
         */
        @Override
        public DoubleTuple4 reversed() {
            return new DoubleTuple4(_4, _3, _2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         * Matching follows {@link Double#compare(double, double)}. All NaNs match each other,
         * and negative zero is distinct from positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.DoubleTuple4 tuple = DoubleTuple.of(1.0, 2.0, 3.0, 4.0);
         * tuple.contains(1.0);    // returns true
         * tuple.contains(10.0);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final double value) {
            if (Double.isNaN(value)) {
                return Double.isNaN(_1) || Double.isNaN(_2) || Double.isNaN(_3) || Double.isNaN(_4);
            }

            // For non-NaN values, raw bit equality matches Double.compare == 0 (distinguishing -0.0 from +0.0).
            final long bits = Double.doubleToRawLongBits(value);
            return Double.doubleToRawLongBits(_1) == bits || Double.doubleToRawLongBits(_2) == bits || Double.doubleToRawLongBits(_3) == bits
                    || Double.doubleToRawLongBits(_4) == bits;
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.DoubleTuple4 tuple = DoubleTuple.of(1.0, 2.0, 3.0, 4.0);
         * DoubleList seen = new DoubleList();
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
        public <E extends Exception> void forEach(final Throwables.DoubleConsumer<E> action) throws IllegalArgumentException, E {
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
         * DoubleTuple.DoubleTuple4 tuple = DoubleTuple.of(1.0, 2.0, 3.0, 4.0);
         * assert tuple.hashCode() == DoubleTuple.of(1.0, 2.0, 3.0, 4.0).hashCode();
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            int result = 31 * (31 + elementHash(_1)) + elementHash(_2);
            result = 31 * result + elementHash(_3);
            return 31 * result + elementHash(_4);
        }

        /**
         * Tests whether {@code obj} is a {@code DoubleTuple4} with equal elements in the same order.
         * As in {@link Double#compare(double, double)}, all NaNs compare equal and negative zero differs from positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.DoubleTuple4 tuple = DoubleTuple.of(1.0, 2.0, 3.0, 4.0);
         * var copy = DoubleTuple.of(1.0, 2.0, 3.0, 4.0);
         * tuple.equals(copy);               // returns true
         * tuple.equals(DoubleTuple.of());   // returns false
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
            } else if (!(obj instanceof final DoubleTuple4 other)) {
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
         * DoubleTuple.of(1.0, 2.0, 3.0, 4.0).toString();   // returns "(1.0, 2.0, 3.0, 4.0)"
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
        public double[] toArray() {
            return new double[] { _1, _2, _3, _4 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public DoubleList toList() {
            return DoubleList.of(new double[] { _1, _2, _3, _4 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public DoubleStream stream() {
            return DoubleStream.of(new double[] { _1, _2, _3, _4 });
        }

    }

    /**
     * An immutable tuple of five {@code double} values.
     *
     * <p>The public final fields {@link #_1} through {@link #_5} hold the values in argument order.
     * Use {@link #forEach(Throwables.DoubleConsumer) forEach} or {@link #stream()} to visit individual values.
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} operate on the whole tuple.</p>
     *
     * <pre>{@code
     * DoubleTuple.DoubleTuple5 tuple = DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0);
     * assert tuple._1 == 1.0;
     * assert tuple.reversed()._1 == tuple._5;
     * }</pre>
     *
     * @see DoubleTuple#of(double, double, double, double, double)
     */
    public static final class DoubleTuple5 extends DoubleTuple<DoubleTuple5> {

        /** The first {@code double} value in this tuple. */
        public final double _1;
        /** The second {@code double} value in this tuple. */
        public final double _2;
        /** The third {@code double} value in this tuple. */
        public final double _3;
        /** The fourth {@code double} value in this tuple. */
        public final double _4;
        /** The fifth {@code double} value in this tuple. */
        public final double _5;

        /**
         * Constructs a tuple with all elements set to {@code 0.0}.
         */
        DoubleTuple5() {
            this(0, 0, 0, 0, 0);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code double} value
         * @param _2 the second {@code double} value
         * @param _3 the third {@code double} value
         * @param _4 the fourth {@code double} value
         * @param _5 the fifth {@code double} value
         */
        DoubleTuple5(final double _1, final double _2, final double _3, final double _4, final double _5) {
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
         * DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0).arity();   // returns 5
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
         * DoubleTuple.of(5.0, 4.0, 3.0, 2.0, 1.0).min();   // returns 1.0
         * }</pre>
         *
         * @return the smallest element
         * @see #max()
         */
        @Override
        public double min() {
            return Math.min(Math.min(Math.min(_1, _2), Math.min(_3, _4)), _5);
        }

        /**
         * Returns the largest element in this tuple.
         * Any {@code NaN} produces {@code NaN}. Negative zero is less than positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of(5.0, 4.0, 3.0, 2.0, 1.0).max();   // returns 5.0
         * }</pre>
         *
         * @return the largest element
         * @see #min()
         */
        @Override
        public double max() {
            return Math.max(Math.max(Math.max(_1, _2), Math.max(_3, _4)), _5);
        }

        /**
         * Returns the sum of the elements as a {@code double}.
         * A {@code NaN} or infinities of both signs yield {@code NaN}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0).sum();   // returns 15.0
         * }</pre>
         *
         * @return the sum of the elements
         * @see #average()
         * @see DoubleTuple#sum()
         */
        @Override
        public double sum() {
            if (((Math.abs(_1) + Math.abs(_2)) + (Math.abs(_3) + Math.abs(_4))) + Math.abs(_5) < FAST_SUM_LIMIT) {
                return compensatedSum(_1, _2, _3, _4, _5);
            }

            return exceptionalResult(this, scaledSum(), false);
        }

        private double scaledSum() {
            return ((_1 * NON_FINITE_SCALE + _2 * NON_FINITE_SCALE) + (_3 * NON_FINITE_SCALE + _4 * NON_FINITE_SCALE)) + _5 * NON_FINITE_SCALE;
        }

        /**
         * Returns the arithmetic mean of the elements as an {@link OptionalDouble}.
         * Finite values yield a finite mean even if {@link #sum()} overflows.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0).average().getAsDouble();   // returns 3.0
         * }</pre>
         *
         * @return an {@link OptionalDouble} containing the arithmetic mean
         * @see #sum()
         * @see DoubleTuple#average()
         */
        @Override
        public OptionalDouble average() {
            final double mean = ((Math.abs(_1) + Math.abs(_2)) + (Math.abs(_3) + Math.abs(_4))) + Math.abs(_5) < FAST_SUM_LIMIT
                    ? compensatedSum(_1, _2, _3, _4, _5) / 5d
                    : exceptionalResult(this, scaledSum(), true);

            return OptionalDouble.of(mean);
        }

        /**
         * Returns the middle element in sorted order.
         * Ordering follows {@link Double#compare(double, double)}. NaNs sort last, and negative zero precedes positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of(5.0, 4.0, 3.0, 2.0, 1.0).median();   // returns 3.0
         * }</pre>
         *
         * @return the statistical median
         * @see #lowerMedian()
         */
        @Override
        public double median() {
            return lowerMedian();
        }

        /**
         * Returns the middle element in sorted order.
         * Ordering follows {@link Double#compare(double, double)}. NaNs sort last, and negative zero precedes positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of(5.0, 4.0, 3.0, 2.0, 1.0).lowerMedian();   // returns 3.0
         * }</pre>
         *
         * @return the lower median
         * @see #median()
         */
        @Override
        public double lowerMedian() {
            return FloatingMedian.of(_1, _2, _3, _4, _5);
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.DoubleTuple5 tuple = DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0);
         * assert tuple.reversed()._1 == tuple._5;
         * assert tuple.reversed()._5 == tuple._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_5, _4, _3, _2, _1)}
         */
        @Override
        public DoubleTuple5 reversed() {
            return new DoubleTuple5(_5, _4, _3, _2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         * Matching follows {@link Double#compare(double, double)}. All NaNs match each other,
         * and negative zero is distinct from positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.DoubleTuple5 tuple = DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0);
         * tuple.contains(1.0);    // returns true
         * tuple.contains(10.0);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final double value) {
            if (Double.isNaN(value)) {
                return Double.isNaN(_1) || Double.isNaN(_2) || Double.isNaN(_3) || Double.isNaN(_4) || Double.isNaN(_5);
            }

            // For non-NaN values, raw bit equality matches Double.compare == 0 (distinguishing -0.0 from +0.0).
            final long bits = Double.doubleToRawLongBits(value);
            return Double.doubleToRawLongBits(_1) == bits || Double.doubleToRawLongBits(_2) == bits || Double.doubleToRawLongBits(_3) == bits
                    || Double.doubleToRawLongBits(_4) == bits || Double.doubleToRawLongBits(_5) == bits;
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.DoubleTuple5 tuple = DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0);
         * DoubleList seen = new DoubleList();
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
        public <E extends Exception> void forEach(final Throwables.DoubleConsumer<E> action) throws IllegalArgumentException, E {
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
         * DoubleTuple.DoubleTuple5 tuple = DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0);
         * assert tuple.hashCode() == DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0).hashCode();
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            int result = 31 * (31 + elementHash(_1)) + elementHash(_2);
            result = 31 * result + elementHash(_3);
            result = 31 * result + elementHash(_4);
            return 31 * result + elementHash(_5);
        }

        /**
         * Tests whether {@code obj} is a {@code DoubleTuple5} with equal elements in the same order.
         * As in {@link Double#compare(double, double)}, all NaNs compare equal and negative zero differs from positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.DoubleTuple5 tuple = DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0);
         * var copy = DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0);
         * tuple.equals(copy);               // returns true
         * tuple.equals(DoubleTuple.of());   // returns false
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
            } else if (!(obj instanceof final DoubleTuple5 other)) {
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
         * DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0).toString();   // returns "(1.0, 2.0, 3.0, 4.0, 5.0)"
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
        public double[] toArray() {
            return new double[] { _1, _2, _3, _4, _5 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public DoubleList toList() {
            return DoubleList.of(new double[] { _1, _2, _3, _4, _5 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public DoubleStream stream() {
            return DoubleStream.of(new double[] { _1, _2, _3, _4, _5 });
        }

    }

    /**
     * An immutable tuple of six {@code double} values.
     *
     * <p>The public final fields {@link #_1} through {@link #_6} hold the values in argument order.
     * Use {@link #forEach(Throwables.DoubleConsumer) forEach} or {@link #stream()} to visit individual values.
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} operate on the whole tuple.</p>
     *
     * <pre>{@code
     * DoubleTuple.DoubleTuple6 tuple = DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0);
     * assert tuple._1 == 1.0;
     * assert tuple.reversed()._1 == tuple._6;
     * }</pre>
     *
     * @see DoubleTuple#of(double, double, double, double, double, double)
     */
    public static final class DoubleTuple6 extends DoubleTuple<DoubleTuple6> {

        /** The first {@code double} value in this tuple. */
        public final double _1;
        /** The second {@code double} value in this tuple. */
        public final double _2;
        /** The third {@code double} value in this tuple. */
        public final double _3;
        /** The fourth {@code double} value in this tuple. */
        public final double _4;
        /** The fifth {@code double} value in this tuple. */
        public final double _5;
        /** The sixth {@code double} value in this tuple. */
        public final double _6;

        /**
         * Constructs a tuple with all elements set to {@code 0.0}.
         */
        DoubleTuple6() {
            this(0, 0, 0, 0, 0, 0);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code double} value
         * @param _2 the second {@code double} value
         * @param _3 the third {@code double} value
         * @param _4 the fourth {@code double} value
         * @param _5 the fifth {@code double} value
         * @param _6 the sixth {@code double} value
         */
        DoubleTuple6(final double _1, final double _2, final double _3, final double _4, final double _5, final double _6) {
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
         * DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0).arity();   // returns 6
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
         * DoubleTuple.of(6.0, 5.0, 4.0, 3.0, 2.0, 1.0).min();   // returns 1.0
         * }</pre>
         *
         * @return the smallest element
         * @see #max()
         */
        @Override
        public double min() {
            return Math.min(Math.min(Math.min(_1, _2), Math.min(_3, _4)), Math.min(_5, _6));
        }

        /**
         * Returns the largest element in this tuple.
         * Any {@code NaN} produces {@code NaN}. Negative zero is less than positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of(6.0, 5.0, 4.0, 3.0, 2.0, 1.0).max();   // returns 6.0
         * }</pre>
         *
         * @return the largest element
         * @see #min()
         */
        @Override
        public double max() {
            return Math.max(Math.max(Math.max(_1, _2), Math.max(_3, _4)), Math.max(_5, _6));
        }

        /**
         * Returns the sum of the elements as a {@code double}.
         * A {@code NaN} or infinities of both signs yield {@code NaN}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0).sum();   // returns 21.0
         * }</pre>
         *
         * @return the sum of the elements
         * @see #average()
         * @see DoubleTuple#sum()
         */
        @Override
        public double sum() {
            if (((Math.abs(_1) + Math.abs(_2)) + (Math.abs(_3) + Math.abs(_4))) + (Math.abs(_5) + Math.abs(_6)) < FAST_SUM_LIMIT) {
                return compensatedSum(_1, _2, _3, _4, _5, _6);
            }

            return exceptionalResult(this, scaledSum(), false);
        }

        private double scaledSum() {
            return ((_1 * NON_FINITE_SCALE + _2 * NON_FINITE_SCALE) + (_3 * NON_FINITE_SCALE + _4 * NON_FINITE_SCALE))
                    + (_5 * NON_FINITE_SCALE + _6 * NON_FINITE_SCALE);
        }

        /**
         * Returns the arithmetic mean of the elements as an {@link OptionalDouble}.
         * Finite values yield a finite mean even if {@link #sum()} overflows.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0).average().getAsDouble();   // returns 3.5
         * }</pre>
         *
         * @return an {@link OptionalDouble} containing the arithmetic mean
         * @see #sum()
         * @see DoubleTuple#average()
         */
        @Override
        public OptionalDouble average() {
            final double mean = ((Math.abs(_1) + Math.abs(_2)) + (Math.abs(_3) + Math.abs(_4))) + (Math.abs(_5) + Math.abs(_6)) < FAST_SUM_LIMIT
                    ? compensatedSum(_1, _2, _3, _4, _5, _6) / 6d
                    : exceptionalResult(this, scaledSum(), true);

            return OptionalDouble.of(mean);
        }

        /**
         * Returns the arithmetic mean of the two middle elements in sorted order as a {@code double}.
         * Ordering follows {@link Double#compare(double, double)}. NaNs sort last, and negative zero precedes positive zero.
         * The mean of two finite values cannot overflow. Opposite infinities yield {@code NaN}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of(6.0, 5.0, 4.0, 3.0, 2.0, 1.0).median();   // returns 3.5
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
         * Ordering follows {@link Double#compare(double, double)}. NaNs sort last, and negative zero precedes positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of(6.0, 5.0, 4.0, 3.0, 2.0, 1.0).lowerMedian();   // returns 3.0
         * }</pre>
         *
         * @return the lower median
         * @see #median()
         */
        @Override
        public double lowerMedian() {
            return FloatingMedian.lower(_1, _2, _3, _4, _5, _6);
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.DoubleTuple6 tuple = DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0);
         * assert tuple.reversed()._1 == tuple._6;
         * assert tuple.reversed()._6 == tuple._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_6, _5, _4, _3, _2, _1)}
         */
        @Override
        public DoubleTuple6 reversed() {
            return new DoubleTuple6(_6, _5, _4, _3, _2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         * Matching follows {@link Double#compare(double, double)}. All NaNs match each other,
         * and negative zero is distinct from positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.DoubleTuple6 tuple = DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0);
         * tuple.contains(1.0);    // returns true
         * tuple.contains(10.0);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final double value) {
            if (Double.isNaN(value)) {
                return Double.isNaN(_1) || Double.isNaN(_2) || Double.isNaN(_3) || Double.isNaN(_4) || Double.isNaN(_5) || Double.isNaN(_6);
            }

            // For non-NaN values, raw bit equality matches Double.compare == 0 (distinguishing -0.0 from +0.0).
            final long bits = Double.doubleToRawLongBits(value);
            return Double.doubleToRawLongBits(_1) == bits || Double.doubleToRawLongBits(_2) == bits || Double.doubleToRawLongBits(_3) == bits
                    || Double.doubleToRawLongBits(_4) == bits || Double.doubleToRawLongBits(_5) == bits || Double.doubleToRawLongBits(_6) == bits;
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.DoubleTuple6 tuple = DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0);
         * DoubleList seen = new DoubleList();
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
        public <E extends Exception> void forEach(final Throwables.DoubleConsumer<E> action) throws IllegalArgumentException, E {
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
         * DoubleTuple.DoubleTuple6 tuple = DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0);
         * assert tuple.hashCode() == DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0).hashCode();
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            int result = 31 * (31 + elementHash(_1)) + elementHash(_2);
            result = 31 * result + elementHash(_3);
            result = 31 * result + elementHash(_4);
            result = 31 * result + elementHash(_5);
            return 31 * result + elementHash(_6);
        }

        /**
         * Tests whether {@code obj} is a {@code DoubleTuple6} with equal elements in the same order.
         * As in {@link Double#compare(double, double)}, all NaNs compare equal and negative zero differs from positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.DoubleTuple6 tuple = DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0);
         * var copy = DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0);
         * tuple.equals(copy);               // returns true
         * tuple.equals(DoubleTuple.of());   // returns false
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
            } else if (!(obj instanceof final DoubleTuple6 other)) {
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
         * DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0).toString();   // returns "(1.0, 2.0, 3.0, 4.0, 5.0, 6.0)"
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
        public double[] toArray() {
            return new double[] { _1, _2, _3, _4, _5, _6 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public DoubleList toList() {
            return DoubleList.of(new double[] { _1, _2, _3, _4, _5, _6 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public DoubleStream stream() {
            return DoubleStream.of(new double[] { _1, _2, _3, _4, _5, _6 });
        }

    }

    /**
     * An immutable tuple of seven {@code double} values.
     *
     * <p>The public final fields {@link #_1} through {@link #_7} hold the values in argument order.
     * Use {@link #forEach(Throwables.DoubleConsumer) forEach} or {@link #stream()} to visit individual values.
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} operate on the whole tuple.</p>
     *
     * <pre>{@code
     * DoubleTuple.DoubleTuple7 tuple = DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0);
     * assert tuple._1 == 1.0;
     * assert tuple.reversed()._1 == tuple._7;
     * }</pre>
     *
     * @see DoubleTuple#of(double, double, double, double, double, double, double)
     */
    public static final class DoubleTuple7 extends DoubleTuple<DoubleTuple7> {

        /** The first {@code double} value in this tuple. */
        public final double _1;
        /** The second {@code double} value in this tuple. */
        public final double _2;
        /** The third {@code double} value in this tuple. */
        public final double _3;
        /** The fourth {@code double} value in this tuple. */
        public final double _4;
        /** The fifth {@code double} value in this tuple. */
        public final double _5;
        /** The sixth {@code double} value in this tuple. */
        public final double _6;
        /** The seventh {@code double} value in this tuple. */
        public final double _7;

        /**
         * Constructs a tuple with all elements set to {@code 0.0}.
         */
        DoubleTuple7() {
            this(0, 0, 0, 0, 0, 0, 0);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code double} value
         * @param _2 the second {@code double} value
         * @param _3 the third {@code double} value
         * @param _4 the fourth {@code double} value
         * @param _5 the fifth {@code double} value
         * @param _6 the sixth {@code double} value
         * @param _7 the seventh {@code double} value
         */
        DoubleTuple7(final double _1, final double _2, final double _3, final double _4, final double _5, final double _6, final double _7) {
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
         * DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0).arity();   // returns 7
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
         * DoubleTuple.of(7.0, 6.0, 5.0, 4.0, 3.0, 2.0, 1.0).min();   // returns 1.0
         * }</pre>
         *
         * @return the smallest element
         * @see #max()
         */
        @Override
        public double min() {
            return Math.min(Math.min(Math.min(_1, _2), Math.min(_3, _4)), Math.min(Math.min(_5, _6), _7));
        }

        /**
         * Returns the largest element in this tuple.
         * Any {@code NaN} produces {@code NaN}. Negative zero is less than positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of(7.0, 6.0, 5.0, 4.0, 3.0, 2.0, 1.0).max();   // returns 7.0
         * }</pre>
         *
         * @return the largest element
         * @see #min()
         */
        @Override
        public double max() {
            return Math.max(Math.max(Math.max(_1, _2), Math.max(_3, _4)), Math.max(Math.max(_5, _6), _7));
        }

        /**
         * Returns the sum of the elements as a {@code double}.
         * A {@code NaN} or infinities of both signs yield {@code NaN}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0).sum();   // returns 28.0
         * }</pre>
         *
         * @return the sum of the elements
         * @see #average()
         * @see DoubleTuple#sum()
         */
        @Override
        public double sum() {
            if (((Math.abs(_1) + Math.abs(_2)) + (Math.abs(_3) + Math.abs(_4))) + ((Math.abs(_5) + Math.abs(_6)) + Math.abs(_7)) < FAST_SUM_LIMIT) {
                return compensatedSum(_1, _2, _3, _4, _5, _6, _7);
            }

            return exceptionalResult(this, scaledSum(), false);
        }

        private double scaledSum() {
            return ((_1 * NON_FINITE_SCALE + _2 * NON_FINITE_SCALE) + (_3 * NON_FINITE_SCALE + _4 * NON_FINITE_SCALE))
                    + ((_5 * NON_FINITE_SCALE + _6 * NON_FINITE_SCALE) + _7 * NON_FINITE_SCALE);
        }

        /**
         * Returns the arithmetic mean of the elements as an {@link OptionalDouble}.
         * Finite values yield a finite mean even if {@link #sum()} overflows.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0).average().getAsDouble();   // returns 4.0
         * }</pre>
         *
         * @return an {@link OptionalDouble} containing the arithmetic mean
         * @see #sum()
         * @see DoubleTuple#average()
         */
        @Override
        public OptionalDouble average() {
            final double mean = ((Math.abs(_1) + Math.abs(_2)) + (Math.abs(_3) + Math.abs(_4)))
                    + ((Math.abs(_5) + Math.abs(_6)) + Math.abs(_7)) < FAST_SUM_LIMIT ? compensatedSum(_1, _2, _3, _4, _5, _6, _7) / 7d
                            : exceptionalResult(this, scaledSum(), true);

            return OptionalDouble.of(mean);
        }

        /**
         * Returns the middle element in sorted order.
         * Ordering follows {@link Double#compare(double, double)}. NaNs sort last, and negative zero precedes positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of(7.0, 6.0, 5.0, 4.0, 3.0, 2.0, 1.0).median();   // returns 4.0
         * }</pre>
         *
         * @return the statistical median
         * @see #lowerMedian()
         */
        @Override
        public double median() {
            return lowerMedian();
        }

        /**
         * Returns the middle element in sorted order.
         * Ordering follows {@link Double#compare(double, double)}. NaNs sort last, and negative zero precedes positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of(7.0, 6.0, 5.0, 4.0, 3.0, 2.0, 1.0).lowerMedian();   // returns 4.0
         * }</pre>
         *
         * @return the lower median
         * @see #median()
         */
        @Override
        public double lowerMedian() {
            return FloatingMedian.of(_1, _2, _3, _4, _5, _6, _7);
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.DoubleTuple7 tuple = DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0);
         * assert tuple.reversed()._1 == tuple._7;
         * assert tuple.reversed()._7 == tuple._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_7, _6, _5, _4, _3, _2, _1)}
         */
        @Override
        public DoubleTuple7 reversed() {
            return new DoubleTuple7(_7, _6, _5, _4, _3, _2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         * Matching follows {@link Double#compare(double, double)}. All NaNs match each other,
         * and negative zero is distinct from positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.DoubleTuple7 tuple = DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0);
         * tuple.contains(1.0);    // returns true
         * tuple.contains(10.0);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final double value) {
            if (Double.isNaN(value)) {
                return Double.isNaN(_1) || Double.isNaN(_2) || Double.isNaN(_3) || Double.isNaN(_4) || Double.isNaN(_5) || Double.isNaN(_6) || Double.isNaN(_7);
            }

            // For non-NaN values, raw bit equality matches Double.compare == 0 (distinguishing -0.0 from +0.0).
            final long bits = Double.doubleToRawLongBits(value);
            return Double.doubleToRawLongBits(_1) == bits || Double.doubleToRawLongBits(_2) == bits || Double.doubleToRawLongBits(_3) == bits
                    || Double.doubleToRawLongBits(_4) == bits || Double.doubleToRawLongBits(_5) == bits || Double.doubleToRawLongBits(_6) == bits
                    || Double.doubleToRawLongBits(_7) == bits;
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.DoubleTuple7 tuple = DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0);
         * DoubleList seen = new DoubleList();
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
        public <E extends Exception> void forEach(final Throwables.DoubleConsumer<E> action) throws IllegalArgumentException, E {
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
         * DoubleTuple.DoubleTuple7 tuple = DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0);
         * assert tuple.hashCode() == DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0).hashCode();
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            int result = 31 * (31 + elementHash(_1)) + elementHash(_2);
            result = 31 * result + elementHash(_3);
            result = 31 * result + elementHash(_4);
            result = 31 * result + elementHash(_5);
            result = 31 * result + elementHash(_6);
            return 31 * result + elementHash(_7);
        }

        /**
         * Tests whether {@code obj} is a {@code DoubleTuple7} with equal elements in the same order.
         * As in {@link Double#compare(double, double)}, all NaNs compare equal and negative zero differs from positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.DoubleTuple7 tuple = DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0);
         * var copy = DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0);
         * tuple.equals(copy);               // returns true
         * tuple.equals(DoubleTuple.of());   // returns false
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
            } else if (!(obj instanceof final DoubleTuple7 other)) {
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
         * var tuple = DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0);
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
        public double[] toArray() {
            return new double[] { _1, _2, _3, _4, _5, _6, _7 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public DoubleList toList() {
            return DoubleList.of(new double[] { _1, _2, _3, _4, _5, _6, _7 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public DoubleStream stream() {
            return DoubleStream.of(new double[] { _1, _2, _3, _4, _5, _6, _7 });
        }

    }

    /**
     * An immutable tuple of eight {@code double} values.
     *
     * <p>The public final fields {@link #_1} through {@link #_8} hold the values in argument order.
     * Use {@link #forEach(Throwables.DoubleConsumer) forEach} or {@link #stream()} to visit individual values.
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} operate on the whole tuple.</p>
     *
     * <pre>{@code
     * DoubleTuple.DoubleTuple8 tuple = DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0);
     * assert tuple._1 == 1.0;
     * assert tuple.reversed()._1 == tuple._8;
     * }</pre>
     *
     * @see DoubleTuple#of(double, double, double, double, double, double, double, double)
     * @deprecated Prefer a record or class with named components for eight {@code double} values.
     */
    @Deprecated
    public static final class DoubleTuple8 extends DoubleTuple<DoubleTuple8> {

        /** The first {@code double} value in this tuple. */
        public final double _1;
        /** The second {@code double} value in this tuple. */
        public final double _2;
        /** The third {@code double} value in this tuple. */
        public final double _3;
        /** The fourth {@code double} value in this tuple. */
        public final double _4;
        /** The fifth {@code double} value in this tuple. */
        public final double _5;
        /** The sixth {@code double} value in this tuple. */
        public final double _6;
        /** The seventh {@code double} value in this tuple. */
        public final double _7;
        /** The eighth {@code double} value in this tuple. */
        public final double _8;

        /**
         * Constructs a tuple with all elements set to {@code 0.0}.
         */
        DoubleTuple8() {
            this(0, 0, 0, 0, 0, 0, 0, 0);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code double} value
         * @param _2 the second {@code double} value
         * @param _3 the third {@code double} value
         * @param _4 the fourth {@code double} value
         * @param _5 the fifth {@code double} value
         * @param _6 the sixth {@code double} value
         * @param _7 the seventh {@code double} value
         * @param _8 the eighth {@code double} value
         */
        DoubleTuple8(final double _1, final double _2, final double _3, final double _4, final double _5, final double _6, final double _7, final double _8) {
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
         * DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0).arity();   // returns 8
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
         * DoubleTuple.of(8.0, 7.0, 6.0, 5.0, 4.0, 3.0, 2.0, 1.0).min();   // returns 1.0
         * }</pre>
         *
         * @return the smallest element
         * @see #max()
         */
        @Override
        public double min() {
            return Math.min(Math.min(Math.min(_1, _2), Math.min(_3, _4)), Math.min(Math.min(_5, _6), Math.min(_7, _8)));
        }

        /**
         * Returns the largest element in this tuple.
         * Any {@code NaN} produces {@code NaN}. Negative zero is less than positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of(8.0, 7.0, 6.0, 5.0, 4.0, 3.0, 2.0, 1.0).max();   // returns 8.0
         * }</pre>
         *
         * @return the largest element
         * @see #min()
         */
        @Override
        public double max() {
            return Math.max(Math.max(Math.max(_1, _2), Math.max(_3, _4)), Math.max(Math.max(_5, _6), Math.max(_7, _8)));
        }

        /**
         * Returns the sum of the elements as a {@code double}.
         * A {@code NaN} or infinities of both signs yield {@code NaN}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0).sum();   // returns 36.0
         * }</pre>
         *
         * @return the sum of the elements
         * @see #average()
         * @see DoubleTuple#sum()
         */
        @Override
        public double sum() {
            if (((Math.abs(_1) + Math.abs(_2)) + (Math.abs(_3) + Math.abs(_4)))
                    + ((Math.abs(_5) + Math.abs(_6)) + (Math.abs(_7) + Math.abs(_8))) < FAST_SUM_LIMIT) {
                return compensatedSum(_1, _2, _3, _4, _5, _6, _7, _8);
            }

            return exceptionalResult(this, scaledSum(), false);
        }

        private double scaledSum() {
            return ((_1 * NON_FINITE_SCALE + _2 * NON_FINITE_SCALE) + (_3 * NON_FINITE_SCALE + _4 * NON_FINITE_SCALE))
                    + ((_5 * NON_FINITE_SCALE + _6 * NON_FINITE_SCALE) + (_7 * NON_FINITE_SCALE + _8 * NON_FINITE_SCALE));
        }

        /**
         * Returns the arithmetic mean of the elements as an {@link OptionalDouble}.
         * Finite values yield a finite mean even if {@link #sum()} overflows.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0).average().getAsDouble();   // returns 4.5
         * }</pre>
         *
         * @return an {@link OptionalDouble} containing the arithmetic mean
         * @see #sum()
         * @see DoubleTuple#average()
         */
        @Override
        public OptionalDouble average() {
            final double mean = ((Math.abs(_1) + Math.abs(_2)) + (Math.abs(_3) + Math.abs(_4)))
                    + ((Math.abs(_5) + Math.abs(_6)) + (Math.abs(_7) + Math.abs(_8))) < FAST_SUM_LIMIT ? compensatedSum(_1, _2, _3, _4, _5, _6, _7, _8) * 0.125d
                            : exceptionalResult(this, scaledSum(), true);

            return OptionalDouble.of(mean);
        }

        /**
         * Returns the arithmetic mean of the two middle elements in sorted order as a {@code double}.
         * Ordering follows {@link Double#compare(double, double)}. NaNs sort last, and negative zero precedes positive zero.
         * The mean of two finite values cannot overflow. Opposite infinities yield {@code NaN}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of(8.0, 7.0, 6.0, 5.0, 4.0, 3.0, 2.0, 1.0).median();   // returns 4.5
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
         * Ordering follows {@link Double#compare(double, double)}. NaNs sort last, and negative zero precedes positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of(8.0, 7.0, 6.0, 5.0, 4.0, 3.0, 2.0, 1.0).lowerMedian();   // returns 4.0
         * }</pre>
         *
         * @return the lower median
         * @see #median()
         */
        @Override
        public double lowerMedian() {
            return FloatingMedian.lower(_1, _2, _3, _4, _5, _6, _7, _8);
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.DoubleTuple8 tuple = DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0);
         * assert tuple.reversed()._1 == tuple._8;
         * assert tuple.reversed()._8 == tuple._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_8, _7, _6, _5, _4, _3, _2, _1)}
         */
        @Override
        public DoubleTuple8 reversed() {
            return new DoubleTuple8(_8, _7, _6, _5, _4, _3, _2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         * Matching follows {@link Double#compare(double, double)}. All NaNs match each other,
         * and negative zero is distinct from positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.DoubleTuple8 tuple = DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0);
         * tuple.contains(1.0);    // returns true
         * tuple.contains(10.0);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final double value) {
            if (Double.isNaN(value)) {
                return Double.isNaN(_1) || Double.isNaN(_2) || Double.isNaN(_3) || Double.isNaN(_4) || Double.isNaN(_5) || Double.isNaN(_6) || Double.isNaN(_7)
                        || Double.isNaN(_8);
            }

            // For non-NaN values, raw bit equality matches Double.compare == 0 (distinguishing -0.0 from +0.0).
            final long bits = Double.doubleToRawLongBits(value);
            return Double.doubleToRawLongBits(_1) == bits || Double.doubleToRawLongBits(_2) == bits || Double.doubleToRawLongBits(_3) == bits
                    || Double.doubleToRawLongBits(_4) == bits || Double.doubleToRawLongBits(_5) == bits || Double.doubleToRawLongBits(_6) == bits
                    || Double.doubleToRawLongBits(_7) == bits || Double.doubleToRawLongBits(_8) == bits;
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.DoubleTuple8 tuple = DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0);
         * DoubleList seen = new DoubleList();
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
        public <E extends Exception> void forEach(final Throwables.DoubleConsumer<E> action) throws IllegalArgumentException, E {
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
         * DoubleTuple.DoubleTuple8 tuple = DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0);
         * assert tuple.hashCode() == DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0).hashCode();
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            int result = 31 * (31 + elementHash(_1)) + elementHash(_2);
            result = 31 * result + elementHash(_3);
            result = 31 * result + elementHash(_4);
            result = 31 * result + elementHash(_5);
            result = 31 * result + elementHash(_6);
            result = 31 * result + elementHash(_7);
            return 31 * result + elementHash(_8);
        }

        /**
         * Tests whether {@code obj} is a {@code DoubleTuple8} with equal elements in the same order.
         * As in {@link Double#compare(double, double)}, all NaNs compare equal and negative zero differs from positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.DoubleTuple8 tuple = DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0);
         * var copy = DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0);
         * tuple.equals(copy);               // returns true
         * tuple.equals(DoubleTuple.of());   // returns false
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
            } else if (!(obj instanceof final DoubleTuple8 other)) {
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
         * var tuple = DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0);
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
        public double[] toArray() {
            return new double[] { _1, _2, _3, _4, _5, _6, _7, _8 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public DoubleList toList() {
            return DoubleList.of(new double[] { _1, _2, _3, _4, _5, _6, _7, _8 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public DoubleStream stream() {
            return DoubleStream.of(new double[] { _1, _2, _3, _4, _5, _6, _7, _8 });
        }

    }

    /**
     * An immutable tuple of nine {@code double} values.
     *
     * <p>The public final fields {@link #_1} through {@link #_9} hold the values in argument order.
     * Use {@link #forEach(Throwables.DoubleConsumer) forEach} or {@link #stream()} to visit individual values.
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} operate on the whole tuple.</p>
     *
     * <pre>{@code
     * DoubleTuple.DoubleTuple9 tuple = DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0, 9.0);
     * assert tuple._1 == 1.0;
     * assert tuple.reversed()._1 == tuple._9;
     * }</pre>
     *
     * @see DoubleTuple#of(double, double, double, double, double, double, double, double, double)
     * @deprecated Prefer a record or class with named components for nine {@code double} values.
     */
    @Deprecated
    public static final class DoubleTuple9 extends DoubleTuple<DoubleTuple9> {

        /** The first {@code double} value in this tuple. */
        public final double _1;
        /** The second {@code double} value in this tuple. */
        public final double _2;
        /** The third {@code double} value in this tuple. */
        public final double _3;
        /** The fourth {@code double} value in this tuple. */
        public final double _4;
        /** The fifth {@code double} value in this tuple. */
        public final double _5;
        /** The sixth {@code double} value in this tuple. */
        public final double _6;
        /** The seventh {@code double} value in this tuple. */
        public final double _7;
        /** The eighth {@code double} value in this tuple. */
        public final double _8;
        /** The ninth {@code double} value in this tuple. */
        public final double _9;

        /**
         * Constructs a tuple with all elements set to {@code 0.0}.
         */
        DoubleTuple9() {
            this(0, 0, 0, 0, 0, 0, 0, 0, 0);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code double} value
         * @param _2 the second {@code double} value
         * @param _3 the third {@code double} value
         * @param _4 the fourth {@code double} value
         * @param _5 the fifth {@code double} value
         * @param _6 the sixth {@code double} value
         * @param _7 the seventh {@code double} value
         * @param _8 the eighth {@code double} value
         * @param _9 the ninth {@code double} value
         */
        DoubleTuple9(final double _1, final double _2, final double _3, final double _4, final double _5, final double _6, final double _7, final double _8,
                final double _9) {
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
         * DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0, 9.0).arity();   // returns 9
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
         * DoubleTuple.of(9.0, 8.0, 7.0, 6.0, 5.0, 4.0, 3.0, 2.0, 1.0).min();   // returns 1.0
         * }</pre>
         *
         * @return the smallest element
         * @see #max()
         */
        @Override
        public double min() {
            return Math.min(Math.min(Math.min(Math.min(_1, _2), Math.min(_3, _4)), Math.min(Math.min(_5, _6), Math.min(_7, _8))), _9);
        }

        /**
         * Returns the largest element in this tuple.
         * Any {@code NaN} produces {@code NaN}. Negative zero is less than positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of(9.0, 8.0, 7.0, 6.0, 5.0, 4.0, 3.0, 2.0, 1.0).max();   // returns 9.0
         * }</pre>
         *
         * @return the largest element
         * @see #min()
         */
        @Override
        public double max() {
            return Math.max(Math.max(Math.max(Math.max(_1, _2), Math.max(_3, _4)), Math.max(Math.max(_5, _6), Math.max(_7, _8))), _9);
        }

        /**
         * Returns the sum of the elements as a {@code double}.
         * A {@code NaN} or infinities of both signs yield {@code NaN}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0, 9.0).sum();   // returns 45.0
         * }</pre>
         *
         * @return the sum of the elements
         * @see #average()
         * @see DoubleTuple#sum()
         */
        @Override
        public double sum() {
            if ((((Math.abs(_1) + Math.abs(_2)) + (Math.abs(_3) + Math.abs(_4))) + ((Math.abs(_5) + Math.abs(_6)) + (Math.abs(_7) + Math.abs(_8))))
                    + Math.abs(_9) < FAST_SUM_LIMIT) {
                return compensatedSum(_1, _2, _3, _4, _5, _6, _7, _8, _9);
            }

            return exceptionalResult(this, scaledSum(), false);
        }

        private double scaledSum() {
            return (((_1 * NON_FINITE_SCALE + _2 * NON_FINITE_SCALE) + (_3 * NON_FINITE_SCALE + _4 * NON_FINITE_SCALE))
                    + ((_5 * NON_FINITE_SCALE + _6 * NON_FINITE_SCALE) + (_7 * NON_FINITE_SCALE + _8 * NON_FINITE_SCALE))) + _9 * NON_FINITE_SCALE;
        }

        /**
         * Returns the arithmetic mean of the elements as an {@link OptionalDouble}.
         * Finite values yield a finite mean even if {@link #sum()} overflows.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0, 9.0).average().getAsDouble();   // returns 5.0
         * }</pre>
         *
         * @return an {@link OptionalDouble} containing the arithmetic mean
         * @see #sum()
         * @see DoubleTuple#average()
         */
        @Override
        public OptionalDouble average() {
            final double mean = (((Math.abs(_1) + Math.abs(_2)) + (Math.abs(_3) + Math.abs(_4)))
                    + ((Math.abs(_5) + Math.abs(_6)) + (Math.abs(_7) + Math.abs(_8)))) + Math.abs(_9) < FAST_SUM_LIMIT
                            ? compensatedSum(_1, _2, _3, _4, _5, _6, _7, _8, _9) / 9d
                            : exceptionalResult(this, scaledSum(), true);

            return OptionalDouble.of(mean);
        }

        /**
         * Returns the middle element in sorted order.
         * Ordering follows {@link Double#compare(double, double)}. NaNs sort last, and negative zero precedes positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of(9.0, 8.0, 7.0, 6.0, 5.0, 4.0, 3.0, 2.0, 1.0).median();   // returns 5.0
         * }</pre>
         *
         * @return the statistical median
         * @see #lowerMedian()
         */
        @Override
        public double median() {
            return lowerMedian();
        }

        /**
         * Returns the middle element in sorted order.
         * Ordering follows {@link Double#compare(double, double)}. NaNs sort last, and negative zero precedes positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.of(9.0, 8.0, 7.0, 6.0, 5.0, 4.0, 3.0, 2.0, 1.0).lowerMedian();   // returns 5.0
         * }</pre>
         *
         * @return the lower median
         * @see #median()
         */
        @Override
        public double lowerMedian() {
            return FloatingMedian.of(_1, _2, _3, _4, _5, _6, _7, _8, _9);
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.DoubleTuple9 tuple = DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0, 9.0);
         * assert tuple.reversed()._1 == tuple._9;
         * assert tuple.reversed()._9 == tuple._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_9, _8, _7, _6, _5, _4, _3, _2, _1)}
         */
        @Override
        public DoubleTuple9 reversed() {
            return new DoubleTuple9(_9, _8, _7, _6, _5, _4, _3, _2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         * Matching follows {@link Double#compare(double, double)}. All NaNs match each other,
         * and negative zero is distinct from positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.DoubleTuple9 tuple = DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0, 9.0);
         * tuple.contains(1.0);    // returns true
         * tuple.contains(10.0);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final double value) {
            if (Double.isNaN(value)) {
                return Double.isNaN(_1) || Double.isNaN(_2) || Double.isNaN(_3) || Double.isNaN(_4) || Double.isNaN(_5) || Double.isNaN(_6) || Double.isNaN(_7)
                        || Double.isNaN(_8) || Double.isNaN(_9);
            }

            // For non-NaN values, raw bit equality matches Double.compare == 0 (distinguishing -0.0 from +0.0).
            final long bits = Double.doubleToRawLongBits(value);
            return Double.doubleToRawLongBits(_1) == bits || Double.doubleToRawLongBits(_2) == bits || Double.doubleToRawLongBits(_3) == bits
                    || Double.doubleToRawLongBits(_4) == bits || Double.doubleToRawLongBits(_5) == bits || Double.doubleToRawLongBits(_6) == bits
                    || Double.doubleToRawLongBits(_7) == bits || Double.doubleToRawLongBits(_8) == bits || Double.doubleToRawLongBits(_9) == bits;
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.DoubleTuple9 tuple = DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0, 9.0);
         * DoubleList seen = new DoubleList();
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
        public <E extends Exception> void forEach(final Throwables.DoubleConsumer<E> action) throws IllegalArgumentException, E {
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
         * DoubleTuple.DoubleTuple9 tuple = DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0, 9.0);
         * assert tuple.hashCode() == DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0, 9.0).hashCode();
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            int result = 31 * (31 + elementHash(_1)) + elementHash(_2);
            result = 31 * result + elementHash(_3);
            result = 31 * result + elementHash(_4);
            result = 31 * result + elementHash(_5);
            result = 31 * result + elementHash(_6);
            result = 31 * result + elementHash(_7);
            result = 31 * result + elementHash(_8);
            return 31 * result + elementHash(_9);
        }

        /**
         * Tests whether {@code obj} is a {@code DoubleTuple9} with equal elements in the same order.
         * As in {@link Double#compare(double, double)}, all NaNs compare equal and negative zero differs from positive zero.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * DoubleTuple.DoubleTuple9 tuple = DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0, 9.0);
         * var copy = DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0, 9.0);
         * tuple.equals(copy);               // returns true
         * tuple.equals(DoubleTuple.of());   // returns false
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
            } else if (!(obj instanceof final DoubleTuple9 other)) {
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
         * var tuple = DoubleTuple.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0, 9.0);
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
        public double[] toArray() {
            return new double[] { _1, _2, _3, _4, _5, _6, _7, _8, _9 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public DoubleList toList() {
            return DoubleList.of(new double[] { _1, _2, _3, _4, _5, _6, _7, _8, _9 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public DoubleStream stream() {
            return DoubleStream.of(new double[] { _1, _2, _3, _4, _5, _6, _7, _8, _9 });
        }

    }

}
