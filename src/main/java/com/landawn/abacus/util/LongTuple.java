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
import com.landawn.abacus.util.stream.LongStream;
import com.landawn.abacus.util.u.Optional;
import com.landawn.abacus.util.u.OptionalDouble;

/**
 * The sealed base class for immutable tuples of zero to nine {@code long} values.
 *
 * <p>Use {@link #of()} for the shared empty tuple or pass individual values to the matching
 * {@code of(...)} overload. Each nested class has a fixed {@link #arity() arity} and stores
 * its values in public final fields named {@code _1}, {@code _2}, and so on, in argument order.</p>
 *
 * <pre>{@code
 * LongTuple.LongTuple2 pair = LongTuple.of(Long.MIN_VALUE, Long.MAX_VALUE);
 * assert pair.lowerMedian() == Long.MIN_VALUE;
 * assert pair.median() == -0.5;
 * }</pre>
 *
 * <p>The array factory {@link #from(long[])} is deprecated. The eight- and nine-argument
 * {@code of(...)} factories and their result types, {@link LongTuple8} and {@link LongTuple9}, are also deprecated.
 * For eight or nine values, prefer a record or class with named components.</p>
 *
 * <h2>Working with tuples</h2>
 * <p>Use {@link #contains(long)} to test membership and {@link #reversed()} to reverse the order.
 * {@link #forEach(Throwables.LongConsumer) forEach} and {@link #stream()} preserve element order.
 * {@link #toArray()} and {@link #toList()} return independent copies.</p>
 *
 * <p>{@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
 * {@link #filter(Throwables.Predicate) filter} pass the whole tuple to the callback exactly once,
 * even when the tuple is empty. {@link LongTuple2} and {@link LongTuple3} also offer overloads
 * that pass the values as separate primitive arguments. {@link #toOptional()} always returns
 * a present optional, including for an empty tuple.</p>
 *
 * <h2>Numeric behavior</h2>
 * <p>Signed {@code long} values range from {@link Long#MIN_VALUE} to {@link Long#MAX_VALUE}.
 * {@link #sum()} returns a {@code long} and wraps on overflow.
 * {@link #average()} returns the arithmetic mean as an {@link OptionalDouble}.
 * Both the mean and the median round the exact result to the nearest {@code double}, with ties
 * rounded to even. Overflow in {@code sum()} does not affect either result.</p>
 *
 * <p>{@link #min()} and {@link #max()} return the smallest and largest values as {@code long}.
 * {@link #lowerMedian()} returns a {@code long} and {@link #median()} returns a {@code double}.
 * Both use the middle element in sorted order when the number of values is odd. When it is even,
 * {@code lowerMedian()} selects the lower middle value and {@code median()} averages the two middle values.</p>
 *
 * <p>For the {@link LongTuple0 empty tuple}, {@link #sum()} returns {@code 0L}, and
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
 * @see FloatTuple
 * @see DoubleTuple
 */
@SuppressWarnings("java:S116")
@com.landawn.abacus.annotation.Immutable
public abstract sealed class LongTuple<TP extends LongTuple<TP>> extends PrimitiveTuple<TP>
        permits LongTuple0, LongTuple1, LongTuple2, LongTuple3, LongTuple4, LongTuple5, LongTuple6, LongTuple7, LongTuple8, LongTuple9 {

    /**
     * Initializes the base class of the nested {@code long} tuple types.
     */
    LongTuple() {
    }

    /**
     * Returns the shared empty {@code long} tuple.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.LongTuple0 empty = LongTuple.of();
     * empty.arity();   // returns 0
     * }</pre>
     *
     * @return the shared tuple of arity zero
     */
    public static LongTuple0 of() {
        return LongTuple0.EMPTY;
    }

    /**
     * Creates a new {@link LongTuple1} containing one {@code long} value.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.LongTuple1 single = LongTuple.of(1L);
     * assert single._1 == 1L;
     * }</pre>
     *
     * @param _1 the only {@code long} value
     * @return a new tuple containing the specified value
     */
    public static LongTuple1 of(final long _1) {
        return new LongTuple1(_1);
    }

    /**
     * Creates a new {@link LongTuple2} containing two {@code long} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.LongTuple2 pair = LongTuple.of(1L, 2L);
     * assert pair._1 == 1L;
     * assert pair._2 == 2L;
     * }</pre>
     *
     * @param _1 the first {@code long} value
     * @param _2 the second {@code long} value
     * @return a new tuple containing the specified values
     */
    public static LongTuple2 of(final long _1, final long _2) {
        return new LongTuple2(_1, _2);
    }

    /**
     * Creates a new {@link LongTuple3} containing three {@code long} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.LongTuple3 triple = LongTuple.of(1L, 2L, 3L);
     * assert triple._1 == 1L;
     * assert triple._3 == 3L;
     * }</pre>
     *
     * @param _1 the first {@code long} value
     * @param _2 the second {@code long} value
     * @param _3 the third {@code long} value
     * @return a new tuple containing the specified values
     */
    public static LongTuple3 of(final long _1, final long _2, final long _3) {
        return new LongTuple3(_1, _2, _3);
    }

    /**
     * Creates a new {@link LongTuple4} containing four {@code long} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.LongTuple4 tuple = LongTuple.of(1L, 2L, 3L, 4L);
     * assert tuple._1 == 1L;
     * assert tuple._4 == 4L;
     * }</pre>
     *
     * @param _1 the first {@code long} value
     * @param _2 the second {@code long} value
     * @param _3 the third {@code long} value
     * @param _4 the fourth {@code long} value
     * @return a new tuple containing the specified values
     */
    public static LongTuple4 of(final long _1, final long _2, final long _3, final long _4) {
        return new LongTuple4(_1, _2, _3, _4);
    }

    /**
     * Creates a new {@link LongTuple5} containing five {@code long} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.LongTuple5 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L);
     * assert tuple._1 == 1L;
     * assert tuple._5 == 5L;
     * }</pre>
     *
     * @param _1 the first {@code long} value
     * @param _2 the second {@code long} value
     * @param _3 the third {@code long} value
     * @param _4 the fourth {@code long} value
     * @param _5 the fifth {@code long} value
     * @return a new tuple containing the specified values
     */
    public static LongTuple5 of(final long _1, final long _2, final long _3, final long _4, final long _5) {
        return new LongTuple5(_1, _2, _3, _4, _5);
    }

    /**
     * Creates a new {@link LongTuple6} containing six {@code long} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.LongTuple6 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L);
     * assert tuple._1 == 1L;
     * assert tuple._6 == 6L;
     * }</pre>
     *
     * @param _1 the first {@code long} value
     * @param _2 the second {@code long} value
     * @param _3 the third {@code long} value
     * @param _4 the fourth {@code long} value
     * @param _5 the fifth {@code long} value
     * @param _6 the sixth {@code long} value
     * @return a new tuple containing the specified values
     */
    public static LongTuple6 of(final long _1, final long _2, final long _3, final long _4, final long _5, final long _6) {
        return new LongTuple6(_1, _2, _3, _4, _5, _6);
    }

    /**
     * Creates a new {@link LongTuple7} containing seven {@code long} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.LongTuple7 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L);
     * assert tuple._1 == 1L;
     * assert tuple._7 == 7L;
     * }</pre>
     *
     * @param _1 the first {@code long} value
     * @param _2 the second {@code long} value
     * @param _3 the third {@code long} value
     * @param _4 the fourth {@code long} value
     * @param _5 the fifth {@code long} value
     * @param _6 the sixth {@code long} value
     * @param _7 the seventh {@code long} value
     * @return a new tuple containing the specified values
     */
    public static LongTuple7 of(final long _1, final long _2, final long _3, final long _4, final long _5, final long _6, final long _7) {
        return new LongTuple7(_1, _2, _3, _4, _5, _6, _7);
    }

    /**
     * Creates a new {@link LongTuple8} containing eight {@code long} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.LongTuple8 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L);
     * assert tuple._1 == 1L;
     * assert tuple._8 == 8L;
     * }</pre>
     *
     * @param _1 the first {@code long} value
     * @param _2 the second {@code long} value
     * @param _3 the third {@code long} value
     * @param _4 the fourth {@code long} value
     * @param _5 the fifth {@code long} value
     * @param _6 the sixth {@code long} value
     * @param _7 the seventh {@code long} value
     * @param _8 the eighth {@code long} value
     * @return a new tuple containing the specified values
     * @deprecated Prefer a record or class with named components for eight {@code long} values.
     */
    @Deprecated
    public static LongTuple8 of(final long _1, final long _2, final long _3, final long _4, final long _5, final long _6, final long _7, final long _8) {
        return new LongTuple8(_1, _2, _3, _4, _5, _6, _7, _8);
    }

    /**
     * Creates a new {@link LongTuple9} containing nine {@code long} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.LongTuple9 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L);
     * assert tuple._1 == 1L;
     * assert tuple._9 == 9L;
     * }</pre>
     *
     * @param _1 the first {@code long} value
     * @param _2 the second {@code long} value
     * @param _3 the third {@code long} value
     * @param _4 the fourth {@code long} value
     * @param _5 the fifth {@code long} value
     * @param _6 the sixth {@code long} value
     * @param _7 the seventh {@code long} value
     * @param _8 the eighth {@code long} value
     * @param _9 the ninth {@code long} value
     * @return a new tuple containing the specified values
     * @deprecated Prefer a record or class with named components for nine {@code long} values.
     */
    @Deprecated
    public static LongTuple9 of(final long _1, final long _2, final long _3, final long _4, final long _5, final long _6, final long _7, final long _8,
            final long _9) {
        return new LongTuple9(_1, _2, _3, _4, _5, _6, _7, _8, _9);
    }

    /**
     * Copies up to nine values into a tuple whose arity is determined by the array length.
     * A {@code null} or empty array yields the shared empty tuple. Subsequent changes to the
     * array leave the tuple unchanged.
     *
     * <p>Because the arity depends on the array length at runtime, this method returns
     * {@code LongTuple<?>}. Use pattern matching to narrow the concrete subtype, or call an
     * {@code of(...)} overload when the arity is known.</p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * long[] values = {1L, 2L};
     * LongTuple<?> tuple = LongTuple.from(values);
     * if (tuple instanceof LongTuple.LongTuple2 pair) {
     *     assert pair._1 == values[0] && pair._2 == values[1];
     * }
     * LongTuple.from(null).arity();   // returns 0
     * LongTuple.from(new long[10]);   // throws IllegalArgumentException
     * }</pre>
     *
     * @param values the values in array order, or {@code null} for an empty tuple
     * @return the tuple of the corresponding arity
     * @throws IllegalArgumentException if the array has more than nine elements
     * @deprecated Prefer the {@code of(...)} overloads when the arity is known.
     * @see #of()
     * @see #of(long)
     */
    @Deprecated
    public static LongTuple<?> from(final long[] values) throws IllegalArgumentException {
        if (values == null || values.length == 0) {
            return LongTuple0.EMPTY;
        }

        return switch (values.length) {
            case 1 -> of(values[0]);
            case 2 -> of(values[0], values[1]);
            case 3 -> of(values[0], values[1], values[2]);
            case 4 -> of(values[0], values[1], values[2], values[3]);
            case 5 -> of(values[0], values[1], values[2], values[3], values[4]);
            case 6 -> of(values[0], values[1], values[2], values[3], values[4], values[5]);
            case 7 -> of(values[0], values[1], values[2], values[3], values[4], values[5], values[6]);
            case 8 -> of(values[0], values[1], values[2], values[3], values[4], values[5], values[6], values[7]);
            case 9 -> of(values[0], values[1], values[2], values[3], values[4], values[5], values[6], values[7], values[8]);
            default -> throwTooManyElements(values.length);
        };
    }

    private static LongTuple<?> throwTooManyElements(final int length) {
        throw new IllegalArgumentException("Too many elements (" + length + "). Maximum: 9");
    }

    /**
     * Returns the smallest element in this tuple.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.of(3L, 1L, 2L).min();   // returns 1L
     * LongTuple.of().min();             // throws NoSuchElementException
     * }</pre>
     *
     * @return the smallest element
     * @throws NoSuchElementException if this tuple is empty
     * @see #max()
     * @see #median()
     * @see #lowerMedian()
     */
    public abstract long min() throws NoSuchElementException;

    /**
     * Returns the largest element in this tuple.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.of(3L, 1L, 2L).max();   // returns 3L
     * LongTuple.of().max();             // throws NoSuchElementException
     * }</pre>
     *
     * @return the largest element
     * @throws NoSuchElementException if this tuple is empty
     * @see #min()
     * @see #median()
     * @see #lowerMedian()
     */
    public abstract long max() throws NoSuchElementException;

    /**
     * Returns the sum of the elements as a {@code long}.
     * The result wraps on overflow according to Java's two's-complement arithmetic.
     * Overflow does not affect the result of {@link #average()} or {@link #median()}.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.of(1L, 2L, 3L).sum();           // returns 6L
     * LongTuple.of().sum();                     // returns 0L
     * LongTuple.of(Long.MAX_VALUE, 1L).sum();   // returns Long.MIN_VALUE
     * }</pre>
     *
     * @return the sum, or {@code 0L} if this tuple is empty
     * @see #average()
     * @see IntTuple#sum()
     */
    public abstract long sum();

    /**
     * Returns the arithmetic mean of the elements as an {@link OptionalDouble}.
     *
     * <p>The result is the nearest {@code double} to the exact mean, with ties rounded to even.
     * Reordering the elements does not affect the result, even when a partial sum overflows
     * {@code long}. The mean uses the exact total even if {@link #sum()} wraps.</p>
     *
     * <p>For example, the mean of {@link Long#MIN_VALUE} and {@link Long#MAX_VALUE} is
     * {@code -0.5}. Converting the operands to {@code double} before adding them would
     * lose that half-unit.</p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.of(1L, 2L).average().getAsDouble();                           // returns 1.5
     * LongTuple.of().average().isEmpty();                                     // returns true
     * LongTuple.of(Long.MIN_VALUE, Long.MAX_VALUE).average().getAsDouble();   // returns -0.5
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
     * <p>The exact median is rounded once to the nearest {@code double}, with ties rounded to even.
     * The midpoint cannot overflow. Values above {@code 2^53} in magnitude may lose integer
     * precision, and half-integer midpoints above {@code 2^52} in magnitude lose their fractional part.</p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.of(3L, 1L, 2L).median();                       // returns 2.0
     * LongTuple.of(4L, 1L, 3L, 2L).median();                   // returns 2.5
     * LongTuple.of(Long.MIN_VALUE, Long.MAX_VALUE).median();   // returns -0.5
     * LongTuple.of().median();                                 // throws NoSuchElementException
     * }</pre>
     *
     * @return the statistical median
     * @throws NoSuchElementException if this tuple is empty
     * @see #lowerMedian()
     * @see #average()
     * @see #min()
     * @see #max()
     * @see N#median(long...)
     */
    public abstract double median() throws NoSuchElementException;

    /**
     * Returns the lower median as a {@code long}.
     * For odd arities, the result is the middle element in sorted order. For even arities,
     * the result is the lower of the two middle elements. Use {@link #median()} for their mean.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.of(3L, 1L, 2L).lowerMedian();       // returns 2L
     * LongTuple.of(4L, 1L, 3L, 2L).lowerMedian();   // returns 2L
     * LongTuple.of().lowerMedian();                 // throws NoSuchElementException
     * }</pre>
     *
     * @return the lower median
     * @throws NoSuchElementException if this tuple is empty
     * @see #median()
     * @see #min()
     * @see #max()
     * @see N#lowerMedian(long...)
     */
    public abstract long lowerMedian() throws NoSuchElementException;

    /**
     * Returns a tuple of the same type and arity with the elements in reverse order.
     * Empty and single-element tuples return themselves. Larger tuples return a new instance.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.LongTuple2 pair = LongTuple.of(1L, 2L);
     * pair.reversed().equals(LongTuple.of(2L, 1L));   // returns true
     * pair.reversed().reversed().equals(pair);        // returns true
     * }</pre>
     *
     * @return the reversed tuple
     */
    @Override
    public abstract TP reversed();

    /**
     * Tests whether any element equals {@code value}. An empty tuple returns {@code false}.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.LongTuple2 pair = LongTuple.of(1L, 2L);
     * pair.contains(1L);             // returns true
     * pair.contains(10L);            // returns false
     * LongTuple.of().contains(1L);   // returns false
     * }</pre>
     *
     * @param value the value to search for
     * @return {@code true} if an element equals {@code value}, otherwise {@code false}
     */
    public abstract boolean contains(long value);

    /**
     * Returns a new array of length {@link #arity()} in tuple order. Changing the array
     * leaves this tuple unchanged.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.LongTuple2 pair = LongTuple.of(1L, 2L);
     * long[] values = pair.toArray();
     * values[0] = 2L;
     * assert pair._1 == 1L;
     * }</pre>
     *
     * @return a new array containing the elements in tuple order
     * @see #toList()
     * @see #stream()
     */
    public abstract long[] toArray();

    /**
     * Returns a new mutable {@link LongList} in tuple order. Changing the list leaves
     * this tuple and any previously returned lists unchanged.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.LongTuple2 pair = LongTuple.of(1L, 2L);
     * LongList values = pair.toList();
     * values.add(3L);   // adds a third element to the list
     * assert values.size() == 3 && pair.arity() == 2;
     * }</pre>
     *
     * @return a new mutable list containing the elements in tuple order
     * @see #toArray()
     * @see #stream()
     */
    public LongList toList() {
        return LongList.of(toArray());
    }

    /**
     * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
     * If the action throws, the exception propagates immediately and iteration stops.
     * An empty tuple checks for a {@code null} action but never invokes it.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.LongTuple2 pair = LongTuple.of(1L, 2L);
     * LongList seen = new LongList();
     * pair.forEach(seen::add);        // visits the elements in order
     * seen.equals(pair.toList());     // returns true
     * LongTuple.of().forEach(null);   // throws IllegalArgumentException
     * }</pre>
     *
     * @param <E> the type of exception the action may throw
     * @param action the non-null action to invoke for each element
     * @throws IllegalArgumentException if {@code action} is {@code null}
     * @throws E if the action throws an exception
     * @see #stream()
     * @see #accept(Throwables.Consumer)
     */
    public abstract <E extends Exception> void forEach(Throwables.LongConsumer<E> action) throws IllegalArgumentException, E;

    /**
     * Returns a sequential {@link LongStream} in tuple order.
     * Each call returns an independent stream.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.LongTuple2 pair = LongTuple.of(1L, 2L);
     * pair.stream().count();             // returns 2L
     * LongTuple.of().stream().count();   // returns 0L
     * }</pre>
     *
     * @return a sequential stream of elements in tuple order
     * @see #toArray()
     * @see #toList()
     * @see #forEach(Throwables.LongConsumer)
     */
    public LongStream stream() {
        return LongStream.of(toArray());
    }

    /**
     * Returns a hash code based on the elements in tuple order.
     * The result matches {@link java.util.Arrays#hashCode(long[]) Arrays.hashCode(toArray())}
     * without allocating an array. The empty tuple has hash code {@code 1}.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.LongTuple2 pair = LongTuple.of(1L, 2L);
     * assert pair.hashCode() == java.util.Arrays.hashCode(pair.toArray());
     * LongTuple.of().hashCode();   // returns 1
     * }</pre>
     *
     * @return a hash code consistent with {@link #equals(Object)}
     * @see #equals(Object)
     */
    @Override
    public abstract int hashCode();

    /**
     * Tests whether {@code obj} is a {@code LongTuple} with the same arity and equal elements in the same order.
     * Tuples of different primitive types are distinct.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * LongTuple.LongTuple2 pair = LongTuple.of(1L, 2L);
     * pair.equals(LongTuple.of(1L, 2L));   // returns true
     * pair.equals(LongTuple.of());         // returns false
     * pair.equals(LongTuple.of(2L, 1L));   // returns false
     * pair.equals(null);                   // returns false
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
     * LongTuple.of(1L, 2L).toString();   // returns "(1, 2)"
     * LongTuple.of().toString();         // returns "()"
     * }</pre>
     *
     * @return the string representation of this tuple
     */
    @Override
    public abstract String toString();

    /**
     * The empty {@link LongTuple} (arity zero).
     *
     * <p>Use {@link LongTuple#of()} to obtain the shared instance. The constructor is package-private.
     * Because this type is public, a {@code switch} over {@link LongTuple} can match all ten arities
     * without a {@code default} branch.</p>
     *
     * <p>{@link #reversed()} returns this instance. {@link #contains(long)} always returns
     * {@code false}, and {@link #stream()} returns an empty stream.</p>
     *
     * <p>{@link #sum()} returns {@code 0L}, and
     * {@link #average()} returns an empty {@link OptionalDouble}.
     * {@link #min()}, {@link #max()}, {@link #lowerMedian()}, and {@link #median()} throw
     * {@link NoSuchElementException}.</p>
     *
     * <pre>{@code
     * LongTuple.LongTuple0 empty = LongTuple.of();
     * assert empty.reversed() == empty;
     * assert empty.toOptional().isPresent();
     * }</pre>
     *
     * @see LongTuple#of()
     */
    public static final class LongTuple0 extends LongTuple<LongTuple0> implements EmptyTuple {

        /** The shared empty {@code long} tuple. */
        private static final LongTuple0 EMPTY = new LongTuple0();

        /**
         * Constructs an empty tuple.
         */
        LongTuple0() {
        }

        /**
         * Returns the number of elements in this tuple, which is always {@code 0}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of().arity();   // returns 0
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
         * LongTuple.of().min();   // throws NoSuchElementException
         * }</pre>
         *
         * @return never returns normally
         * @throws NoSuchElementException always
         * @see #max()
         */
        @Override
        public long min() throws NoSuchElementException {
            throw new NoSuchElementException("Cannot compute min() for an empty tuple");
        }

        /**
         * Always throws {@link NoSuchElementException} because this tuple is empty.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of().max();   // throws NoSuchElementException
         * }</pre>
         *
         * @return never returns normally
         * @throws NoSuchElementException always
         * @see #min()
         */
        @Override
        public long max() throws NoSuchElementException {
            throw new NoSuchElementException("Cannot compute max() for an empty tuple");
        }

        /**
         * Returns {@code 0L} because this tuple has no elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of().sum();   // returns 0L
         * }</pre>
         *
         * @return {@code 0L}
         * @see #average()
         */
        @Override
        public long sum() {
            return 0;
        }

        /**
         * Returns an empty {@link OptionalDouble} because this tuple has no elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of().average().isEmpty();   // returns true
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
         * LongTuple.of().median();   // throws NoSuchElementException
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
         * LongTuple.of().lowerMedian();   // throws NoSuchElementException
         * }</pre>
         *
         * @return never returns normally
         * @throws NoSuchElementException always
         * @see #median()
         */
        @Override
        public long lowerMedian() throws NoSuchElementException {
            throw new NoSuchElementException("Cannot compute lowerMedian() for an empty tuple");
        }

        /**
         * Returns this tuple because it has no elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple0 empty = LongTuple.of();
         * assert empty.reversed() == empty;
         * }</pre>
         *
         * @return {@code this}
         */
        @Override
        public LongTuple0 reversed() {
            return this;
        }

        /**
         * Returns {@code false} because this tuple has no elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of().contains(1L);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code false}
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
         * Returns the string {@code "()"} for this empty tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of().toString();   // returns "()"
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
     * An immutable tuple of one {@code long} value.
     *
     * <p>The public final field {@link #_1} holds the only value.
     * {@link #reversed()} returns this instance.</p>
     *
     * <p>{@link #min()}, {@link #max()}, {@link #sum()}, and {@link #lowerMedian()} return the value of {@code _1}.
     * Both {@link #median()} and {@link #average()} use its {@code double} value.
     * Converting a large {@code long} to {@code double} can lose precision.</p>
     *
     * <pre>{@code
     * LongTuple.LongTuple1 single = LongTuple.of(1L);
     * assert single._1 == 1L;
     * assert single.reversed() == single;
     * }</pre>
     *
     * @see LongTuple#of(long)
     */
    public static final class LongTuple1 extends LongTuple<LongTuple1> {

        /** The only {@code long} value in this tuple. */
        public final long _1;

        /**
         * Constructs a tuple with its element set to {@code 0L}.
         */
        LongTuple1() {
            this(0);
        }

        /**
         * Constructs a tuple with the specified value.
         *
         * @param _1 the only {@code long} value
         */
        LongTuple1(final long _1) {
            this._1 = _1;
        }

        /**
         * Returns the number of elements in this tuple, which is always {@code 1}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(1L).arity();   // returns 1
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
         * LongTuple.of(1L).min();   // returns 1L
         * }</pre>
         *
         * @return {@code _1}
         * @see #max()
         */
        @Override
        public long min() {
            return _1;
        }

        /**
         * Returns the only element in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(1L).max();   // returns 1L
         * }</pre>
         *
         * @return {@code _1}
         * @see #min()
         */
        @Override
        public long max() {
            return _1;
        }

        /**
         * Returns the only element as a {@code long}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(1L).sum();   // returns 1L
         * }</pre>
         *
         * @return {@code _1}
         * @see #average()
         */
        @Override
        public long sum() {
            return _1;
        }

        /**
         * Returns an {@link OptionalDouble} containing the only element converted to {@code double}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(1L).average().getAsDouble();   // returns 1.0
         * }</pre>
         *
         * @return an {@link OptionalDouble} containing the arithmetic mean
         * @see #sum()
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
         * LongTuple.of(1L).median();   // returns 1.0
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
         * LongTuple.of(1L).lowerMedian();   // returns 1L
         * }</pre>
         *
         * @return {@code _1}
         * @see #median()
         */
        @Override
        public long lowerMedian() {
            return _1;
        }

        /**
         * Returns this tuple because its only element stays in place.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple1 single = LongTuple.of(1L);
         * assert single.reversed() == single;
         * }</pre>
         *
         * @return {@code this}
         */
        @Override
        public LongTuple1 reversed() {
            return this;
        }

        /**
         * Tests whether the only element equals {@code value}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple1 single = LongTuple.of(1L);
         * single.contains(1L);    // returns true
         * single.contains(10L);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if {@code _1} equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final long value) {
            return _1 == value;
        }

        /**
         * Invokes {@code action} once with {@code _1}, passing the primitive value directly.
         * If the action throws, the exception propagates immediately.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple1 single = LongTuple.of(1L);
         * LongList seen = new LongList();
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
        public <E extends Exception> void forEach(final Throwables.LongConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1);
        }

        /**
         * Returns a hash code based on the single element.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple1 single = LongTuple.of(1L);
         * assert single.hashCode() == java.util.Arrays.hashCode(single.toArray());
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            return 31 + Long.hashCode(_1);
        }

        /**
         * Tests whether {@code obj} is a {@code LongTuple1} with an equal element.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple1 single = LongTuple.of(1L);
         * var copy = LongTuple.of(1L);
         * single.equals(copy);             // returns true
         * single.equals(LongTuple.of());   // returns false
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
            } else if (!(obj instanceof final LongTuple1 other)) {
                return false;
            } else {
                return _1 == other._1;
            }
        }

        /**
         * Returns the single element enclosed in parentheses.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(1L).toString();   // returns "(1)"
         * }</pre>
         *
         * @return the string representation of this tuple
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
         * {@inheritDoc}
         */
        @Override
        public LongList toList() {
            return LongList.of(new long[] { _1 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public LongStream stream() {
            return LongStream.of(new long[] { _1 });
        }
    }

    /**
     * An immutable tuple of two {@code long} values.
     *
     * <p>The public final fields {@link #_1} and {@link #_2} hold the values in argument order.</p>
     *
     * <p>The overloads {@link #accept(Throwables.LongBiConsumer) accept},
     * {@link #map(Throwables.LongBiFunction) map}, and {@link #filter(Throwables.LongBiPredicate) filter}
     * pass both primitive values as separate arguments. The inherited
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} methods pass the whole pair as one argument.</p>
     *
     * <pre>{@code
     * LongTuple.LongTuple2 pair = LongTuple.of(1L, 2L);
     * assert pair.map((a, b) -> a < b);
     * assert pair.map(t -> t.arity()) == 2;
     * }</pre>
     *
     * @see LongTuple#of(long, long)
     */
    public static final class LongTuple2 extends LongTuple<LongTuple2> {

        /** The first {@code long} value in this tuple. */
        public final long _1;
        /** The second {@code long} value in this tuple. */
        public final long _2;

        /**
         * Constructs a tuple with all elements set to {@code 0L}.
         */
        LongTuple2() {
            this(0, 0);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code long} value
         * @param _2 the second {@code long} value
         */
        LongTuple2(final long _1, final long _2) {
            this._1 = _1;
            this._2 = _2;
        }

        /**
         * Returns the number of elements in this tuple, which is always {@code 2}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(1L, 2L).arity();   // returns 2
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
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(2L, 1L).min();   // returns 1L
         * }</pre>
         *
         * @return the smallest element
         * @see #max()
         */
        @Override
        public long min() {
            return Math.min(_1, _2);
        }

        /**
         * Returns the largest element in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(2L, 1L).max();   // returns 2L
         * }</pre>
         *
         * @return the largest element
         * @see #min()
         */
        @Override
        public long max() {
            return Math.max(_1, _2);
        }

        /**
         * Returns the sum of the elements as a {@code long}.
         * The result wraps on overflow.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(1L, 2L).sum();               // returns 3L
         * LongTuple.of(Long.MAX_VALUE, 1L).sum();   // returns Long.MIN_VALUE
         * }</pre>
         *
         * @return the sum of the elements
         * @see #average()
         */
        @Override
        public long sum() {
            return _1 + _2;
        }

        /**
         * Returns the arithmetic mean of the elements as an {@link OptionalDouble}.
         * The exact mean is rounded once to the nearest {@code double}, with ties rounded to even.
         * This holds even when {@link #sum()} wraps.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(1L, 2L).average().getAsDouble();                           // returns 1.5
         * LongTuple.of(Long.MAX_VALUE, Long.MAX_VALUE).average().getAsDouble();   // returns (double) Long.MAX_VALUE
         * }</pre>
         *
         * @return an {@link OptionalDouble} containing the arithmetic mean
         * @see #sum()
         */
        @Override
        public OptionalDouble average() {
            return OptionalDouble.of(median());
        }

        /**
         * Returns the arithmetic mean of the two elements as a {@code double}.
         * The exact result is rounded once to the nearest {@code double}, with ties rounded to even.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(2L, 1L).median();                           // returns 1.5
         * LongTuple.of(Long.MIN_VALUE, Long.MAX_VALUE).median();   // returns -0.5
         * }</pre>
         *
         * @return the statistical median
         * @see #lowerMedian()
         */
        @Override
        public double median() {
            return IntegralMean.ofPair(_1, _2);
        }

        /**
         * Returns the smaller of the two elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(2L, 1L).lowerMedian();   // returns 1L
         * }</pre>
         *
         * @return the lower median
         * @see #median()
         */
        @Override
        public long lowerMedian() {
            return min();
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple2 pair = LongTuple.of(1L, 2L);
         * assert pair.reversed()._1 == pair._2;
         * assert pair.reversed()._2 == pair._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_2, _1)}
         */
        @Override
        public LongTuple2 reversed() {
            return new LongTuple2(_2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple2 pair = LongTuple.of(1L, 2L);
         * pair.contains(1L);    // returns true
         * pair.contains(10L);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final long value) {
            return _1 == value || _2 == value;
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         * Use {@link #accept(Throwables.LongBiConsumer) accept} to pass both elements in one call.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple2 pair = LongTuple.of(1L, 2L);
         * LongList seen = new LongList();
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
         * @see #accept(Throwables.LongBiConsumer)
         */
        @Override
        public <E extends Exception> void forEach(final Throwables.LongConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1);
            action.accept(_2);
        }

        /**
         * Invokes {@code action} once with {@code (_1, _2)} as separate primitive arguments.
         * The inherited {@link #accept(Throwables.Consumer) accept} method passes the whole pair as one argument.
         * Use {@link #forEach(Throwables.LongConsumer) forEach} to visit each element separately.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple2 pair = LongTuple.of(1L, 2L);
         * StringBuilder text = new StringBuilder();
         * pair.accept((a, b) -> text.append(a).append(", ").append(b));   // appends "1, 2"
         * text.toString().equals("1, 2");                                 // returns true
         * }</pre>
         *
         * @param <E> the type of exception the action may throw
         * @param action the non-null action that receives both elements in tuple order
         * @throws IllegalArgumentException if {@code action} is {@code null}
         * @throws E if the action throws an exception
         * @see #accept(Throwables.Consumer)
         * @see #forEach(Throwables.LongConsumer)
         * @see #map(Throwables.LongBiFunction)
         * @see #filter(Throwables.LongBiPredicate)
         */
        public <E extends Exception> void accept(final Throwables.LongBiConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1, _2);
        }

        /**
         * Applies {@code mapper} once to {@code (_1, _2)} as separate primitive arguments.
         * The inherited {@link #map(Throwables.Function) map} method passes the whole pair as one argument.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple2 pair = LongTuple.of(1L, 2L);
         * long sum = pair.map((a, b) -> a + b);
         * assert sum == 3L;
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
         * @see #accept(Throwables.LongBiConsumer)
         * @see #filter(Throwables.LongBiPredicate)
         */
        @MayReturnNull
        public <U, E extends Exception> U map(final Throwables.LongBiFunction<? extends U, E> mapper) throws IllegalArgumentException, E {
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
         * LongTuple.LongTuple2 pair = LongTuple.of(1L, 2L);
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
         * @see #accept(Throwables.LongBiConsumer)
         * @see #map(Throwables.LongBiFunction)
         * @see #toOptional()
         */
        public <E extends Exception> Optional<LongTuple2> filter(final Throwables.LongBiPredicate<E> predicate) throws IllegalArgumentException, E {
            N.checkArgNotNull(predicate, cs.predicate);

            return predicate.test(_1, _2) ? Optional.of(this) : Optional.empty();
        }

        /**
         * Returns a hash code based on the elements in tuple order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple2 pair = LongTuple.of(1L, 2L);
         * assert pair.hashCode() == java.util.Arrays.hashCode(pair.toArray());
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            return 31 * (31 + Long.hashCode(_1)) + Long.hashCode(_2);
        }

        /**
         * Tests whether {@code obj} is a {@code LongTuple2} with equal elements in the same order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple2 pair = LongTuple.of(1L, 2L);
         * var copy = LongTuple.of(1L, 2L);
         * pair.equals(copy);             // returns true
         * pair.equals(LongTuple.of());   // returns false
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
            } else if (!(obj instanceof final LongTuple2 other)) {
                return false;
            } else {
                return _1 == other._1 && _2 == other._2;
            }
        }

        /**
         * Returns the elements in tuple order, enclosed in parentheses and separated by {@code ", "}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(1L, 2L).toString();   // returns "(1, 2)"
         * }</pre>
         *
         * @return the string representation of this tuple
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
         * {@inheritDoc}
         */
        @Override
        public LongList toList() {
            return LongList.of(new long[] { _1, _2 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public LongStream stream() {
            return LongStream.of(new long[] { _1, _2 });
        }
    }

    /**
     * An immutable tuple of three {@code long} values.
     *
     * <p>The public final fields {@link #_1}, {@link #_2}, and {@link #_3} hold the values in argument order.</p>
     *
     * <p>The overloads {@link #accept(Throwables.LongTriConsumer) accept},
     * {@link #map(Throwables.LongTriFunction) map}, and {@link #filter(Throwables.LongTriPredicate) filter}
     * pass all three primitive values as separate arguments. The inherited
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} methods pass the whole triple as one argument.</p>
     *
     * <pre>{@code
     * LongTuple.LongTuple3 triple = LongTuple.of(1L, 2L, 3L);
     * assert triple.map((a, b, c) -> a < b && b < c);
     * assert triple.map(t -> t.arity()) == 3;
     * }</pre>
     *
     * @see LongTuple#of(long, long, long)
     */
    public static final class LongTuple3 extends LongTuple<LongTuple3> {

        /** The first {@code long} value in this tuple. */
        public final long _1;
        /** The second {@code long} value in this tuple. */
        public final long _2;
        /** The third {@code long} value in this tuple. */
        public final long _3;

        /**
         * Constructs a tuple with all elements set to {@code 0L}.
         */
        LongTuple3() {
            this(0, 0, 0);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code long} value
         * @param _2 the second {@code long} value
         * @param _3 the third {@code long} value
         */
        LongTuple3(final long _1, final long _2, final long _3) {
            this._1 = _1;
            this._2 = _2;
            this._3 = _3;
        }

        /**
         * Returns the number of elements in this tuple, which is always {@code 3}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(1L, 2L, 3L).arity();   // returns 3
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
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(3L, 2L, 1L).min();   // returns 1L
         * }</pre>
         *
         * @return the smallest element
         * @see #max()
         */
        @Override
        public long min() {
            return Math.min(Math.min(_1, _2), _3);
        }

        /**
         * Returns the largest element in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(3L, 2L, 1L).max();   // returns 3L
         * }</pre>
         *
         * @return the largest element
         * @see #min()
         */
        @Override
        public long max() {
            return Math.max(Math.max(_1, _2), _3);
        }

        /**
         * Returns the sum of the elements as a {@code long}.
         * The result wraps on overflow.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(1L, 2L, 3L).sum();   // returns 6L
         * }</pre>
         *
         * @return the sum of the elements
         * @see #average()
         */
        @Override
        public long sum() {
            return _1 + _2 + _3;
        }

        /**
         * Returns the arithmetic mean of the elements as an {@link OptionalDouble}.
         * The exact mean is rounded once to the nearest {@code double}, with ties rounded to even.
         * This holds even when {@link #sum()} wraps.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(1L, 2L, 3L).average().getAsDouble();   // returns 2.0
         * }</pre>
         *
         * @return an {@link OptionalDouble} containing the arithmetic mean
         * @see #sum()
         */
        @Override
        public OptionalDouble average() {
            // For arities 3, 5, 6, 7 and 9 the high parts let IntegralMean recover any overflow in sum().
            // Arities 4 and 8 do the same inline because dividing by those counts is a shift.
            final long high = ((_1 >> 4) + (_2 >> 4)) + (_3 >> 4);
            return OptionalDouble.of(IntegralMean.ofTuple(sum(), high, 3));
        }

        /**
         * Returns the middle element in sorted order, converted to {@code double}.
         * The exact result is rounded once to the nearest {@code double}, with ties rounded to even.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(3L, 2L, 1L).median();   // returns 2.0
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
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(3L, 2L, 1L).lowerMedian();   // returns 2L
         * }</pre>
         *
         * @return the lower median
         * @see #median()
         */
        @Override
        public long lowerMedian() {
            return IntegralMedian.of(_1, _2, _3);
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple3 triple = LongTuple.of(1L, 2L, 3L);
         * assert triple.reversed()._1 == triple._3;
         * assert triple.reversed()._3 == triple._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_3, _2, _1)}
         */
        @Override
        public LongTuple3 reversed() {
            return new LongTuple3(_3, _2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple3 triple = LongTuple.of(1L, 2L, 3L);
         * triple.contains(1L);    // returns true
         * triple.contains(10L);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final long value) {
            return _1 == value || _2 == value || _3 == value;
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         * Use {@link #accept(Throwables.LongTriConsumer) accept} to pass all three elements in one call.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple3 triple = LongTuple.of(1L, 2L, 3L);
         * LongList seen = new LongList();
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
         * @see #accept(Throwables.LongTriConsumer)
         */
        @Override
        public <E extends Exception> void forEach(final Throwables.LongConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1);
            action.accept(_2);
            action.accept(_3);
        }

        /**
         * Invokes {@code action} once with {@code (_1, _2, _3)} as separate primitive arguments.
         * The inherited {@link #accept(Throwables.Consumer) accept} method passes the whole triple as one argument.
         * Use {@link #forEach(Throwables.LongConsumer) forEach} to visit each element separately.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple3 triple = LongTuple.of(1L, 2L, 3L);
         * StringBuilder text = new StringBuilder();
         * triple.accept((a, b, c) -> text.append(a).append(", ").append(b).append(", ").append(c));   // appends "1, 2, 3"
         * text.toString().equals("1, 2, 3");                                                          // returns true
         * }</pre>
         *
         * @param <E> the type of exception the action may throw
         * @param action the non-null action that receives the three elements in tuple order
         * @throws IllegalArgumentException if {@code action} is {@code null}
         * @throws E if the action throws an exception
         * @see #accept(Throwables.Consumer)
         * @see #forEach(Throwables.LongConsumer)
         * @see #map(Throwables.LongTriFunction)
         * @see #filter(Throwables.LongTriPredicate)
         */
        public <E extends Exception> void accept(final Throwables.LongTriConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1, _2, _3);
        }

        /**
         * Applies {@code mapper} once to {@code (_1, _2, _3)} as separate primitive arguments.
         * The inherited {@link #map(Throwables.Function) map} method passes the whole triple as one argument.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple3 triple = LongTuple.of(1L, 2L, 3L);
         * long sum = triple.map((a, b, c) -> a + b + c);
         * assert sum == 6L;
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
         * @see #accept(Throwables.LongTriConsumer)
         * @see #filter(Throwables.LongTriPredicate)
         */
        @MayReturnNull
        public <U, E extends Exception> U map(final Throwables.LongTriFunction<? extends U, E> mapper) throws IllegalArgumentException, E {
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
         * LongTuple.LongTuple3 triple = LongTuple.of(1L, 2L, 3L);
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
         * @see #accept(Throwables.LongTriConsumer)
         * @see #map(Throwables.LongTriFunction)
         * @see #toOptional()
         */
        public <E extends Exception> Optional<LongTuple3> filter(final Throwables.LongTriPredicate<E> predicate) throws IllegalArgumentException, E {
            N.checkArgNotNull(predicate, cs.predicate);

            return predicate.test(_1, _2, _3) ? Optional.of(this) : Optional.empty();
        }

        /**
         * Returns a hash code based on the elements in tuple order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple3 triple = LongTuple.of(1L, 2L, 3L);
         * assert triple.hashCode() == java.util.Arrays.hashCode(triple.toArray());
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            int result = 31 * (31 + Long.hashCode(_1)) + Long.hashCode(_2);
            return 31 * result + Long.hashCode(_3);
        }

        /**
         * Tests whether {@code obj} is a {@code LongTuple3} with equal elements in the same order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple3 triple = LongTuple.of(1L, 2L, 3L);
         * var copy = LongTuple.of(1L, 2L, 3L);
         * triple.equals(copy);             // returns true
         * triple.equals(LongTuple.of());   // returns false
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
            } else if (!(obj instanceof final LongTuple3 other)) {
                return false;
            } else {
                return _1 == other._1 && _2 == other._2 && _3 == other._3;
            }
        }

        /**
         * Returns the elements in tuple order, enclosed in parentheses and separated by {@code ", "}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(1L, 2L, 3L).toString();   // returns "(1, 2, 3)"
         * }</pre>
         *
         * @return the string representation of this tuple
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
         * {@inheritDoc}
         */
        @Override
        public LongList toList() {
            return LongList.of(new long[] { _1, _2, _3 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public LongStream stream() {
            return LongStream.of(new long[] { _1, _2, _3 });
        }
    }

    /**
     * An immutable tuple of four {@code long} values.
     *
     * <p>The public final fields {@link #_1} through {@link #_4} hold the values in argument order.
     * Use {@link #forEach(Throwables.LongConsumer) forEach} or {@link #stream()} to visit individual values.
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} operate on the whole tuple.</p>
     *
     * <pre>{@code
     * LongTuple.LongTuple4 tuple = LongTuple.of(1L, 2L, 3L, 4L);
     * assert tuple._1 == 1L;
     * assert tuple.reversed()._1 == tuple._4;
     * }</pre>
     *
     * @see LongTuple#of(long, long, long, long)
     */
    public static final class LongTuple4 extends LongTuple<LongTuple4> {

        /** The first {@code long} value in this tuple. */
        public final long _1;
        /** The second {@code long} value in this tuple. */
        public final long _2;
        /** The third {@code long} value in this tuple. */
        public final long _3;
        /** The fourth {@code long} value in this tuple. */
        public final long _4;

        /**
         * Constructs a tuple with all elements set to {@code 0L}.
         */
        LongTuple4() {
            this(0, 0, 0, 0);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code long} value
         * @param _2 the second {@code long} value
         * @param _3 the third {@code long} value
         * @param _4 the fourth {@code long} value
         */
        LongTuple4(final long _1, final long _2, final long _3, final long _4) {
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
         * LongTuple.of(1L, 2L, 3L, 4L).arity();   // returns 4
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
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(4L, 3L, 2L, 1L).min();   // returns 1L
         * }</pre>
         *
         * @return the smallest element
         * @see #max()
         */
        @Override
        public long min() {
            return Math.min(Math.min(_1, _2), Math.min(_3, _4));
        }

        /**
         * Returns the largest element in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(4L, 3L, 2L, 1L).max();   // returns 4L
         * }</pre>
         *
         * @return the largest element
         * @see #min()
         */
        @Override
        public long max() {
            return Math.max(Math.max(_1, _2), Math.max(_3, _4));
        }

        /**
         * Returns the sum of the elements as a {@code long}.
         * The result wraps on overflow.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(1L, 2L, 3L, 4L).sum();   // returns 10L
         * }</pre>
         *
         * @return the sum of the elements
         * @see #average()
         */
        @Override
        public long sum() {
            return (_1 + _2) + (_3 + _4);
        }

        /**
         * Returns the arithmetic mean of the elements as an {@link OptionalDouble}.
         * The exact mean is rounded once to the nearest {@code double}, with ties rounded to even.
         * This holds even when {@link #sum()} wraps.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(1L, 2L, 3L, 4L).average().getAsDouble();   // returns 2.5
         * }</pre>
         *
         * @return an {@link OptionalDouble} containing the arithmetic mean
         * @see #sum()
         */
        @Override
        public OptionalDouble average() {
            final long sum = sum();
            final long high = ((_1 >> 2) + (_2 >> 2)) + ((_3 >> 2) + (_4 >> 2));
            final long carry = (sum >> 2) - high;
            final double mean;

            if ((carry & ~3L) == 0) {
                mean = sum * 0.25d;
            } else {
                final long scaled = high + (carry & 3L);
                mean = (sum & 3L) == 0 ? scaled : (scaled | 1L);
            }

            return OptionalDouble.of(mean);
        }

        /**
         * Returns the arithmetic mean of the two middle elements in sorted order as a {@code double}.
         * The exact result is rounded once to the nearest {@code double}, with ties rounded to even.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(4L, 3L, 2L, 1L).median();   // returns 2.5
         * }</pre>
         *
         * @return the statistical median
         * @see #lowerMedian()
         */
        @Override
        public double median() {
            return IntegralMedian.of(_1, _2, _3, _4);
        }

        /**
         * Returns the lower of the two middle elements in sorted order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(4L, 3L, 2L, 1L).lowerMedian();   // returns 2L
         * }</pre>
         *
         * @return the lower median
         * @see #median()
         */
        @Override
        public long lowerMedian() {
            return IntegralMedian.lower(_1, _2, _3, _4);
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple4 tuple = LongTuple.of(1L, 2L, 3L, 4L);
         * assert tuple.reversed()._1 == tuple._4;
         * assert tuple.reversed()._4 == tuple._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_4, _3, _2, _1)}
         */
        @Override
        public LongTuple4 reversed() {
            return new LongTuple4(_4, _3, _2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple4 tuple = LongTuple.of(1L, 2L, 3L, 4L);
         * tuple.contains(1L);    // returns true
         * tuple.contains(10L);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final long value) {
            return _1 == value || _2 == value || _3 == value || _4 == value;
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple4 tuple = LongTuple.of(1L, 2L, 3L, 4L);
         * LongList seen = new LongList();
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
        public <E extends Exception> void forEach(final Throwables.LongConsumer<E> action) throws IllegalArgumentException, E {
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
         * LongTuple.LongTuple4 tuple = LongTuple.of(1L, 2L, 3L, 4L);
         * assert tuple.hashCode() == java.util.Arrays.hashCode(tuple.toArray());
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            int result = 31 * (31 + Long.hashCode(_1)) + Long.hashCode(_2);
            result = 31 * result + Long.hashCode(_3);
            return 31 * result + Long.hashCode(_4);
        }

        /**
         * Tests whether {@code obj} is a {@code LongTuple4} with equal elements in the same order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple4 tuple = LongTuple.of(1L, 2L, 3L, 4L);
         * var copy = LongTuple.of(1L, 2L, 3L, 4L);
         * tuple.equals(copy);             // returns true
         * tuple.equals(LongTuple.of());   // returns false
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
            } else if (!(obj instanceof final LongTuple4 other)) {
                return false;
            } else {
                return _1 == other._1 && _2 == other._2 && _3 == other._3 && _4 == other._4;
            }
        }

        /**
         * Returns the elements in tuple order, enclosed in parentheses and separated by {@code ", "}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(1L, 2L, 3L, 4L).toString();   // returns "(1, 2, 3, 4)"
         * }</pre>
         *
         * @return the string representation of this tuple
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
         * {@inheritDoc}
         */
        @Override
        public LongList toList() {
            return LongList.of(new long[] { _1, _2, _3, _4 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public LongStream stream() {
            return LongStream.of(new long[] { _1, _2, _3, _4 });
        }
    }

    /**
     * An immutable tuple of five {@code long} values.
     *
     * <p>The public final fields {@link #_1} through {@link #_5} hold the values in argument order.
     * Use {@link #forEach(Throwables.LongConsumer) forEach} or {@link #stream()} to visit individual values.
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} operate on the whole tuple.</p>
     *
     * <pre>{@code
     * LongTuple.LongTuple5 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L);
     * assert tuple._1 == 1L;
     * assert tuple.reversed()._1 == tuple._5;
     * }</pre>
     *
     * @see LongTuple#of(long, long, long, long, long)
     */
    public static final class LongTuple5 extends LongTuple<LongTuple5> {

        /** The first {@code long} value in this tuple. */
        public final long _1;
        /** The second {@code long} value in this tuple. */
        public final long _2;
        /** The third {@code long} value in this tuple. */
        public final long _3;
        /** The fourth {@code long} value in this tuple. */
        public final long _4;
        /** The fifth {@code long} value in this tuple. */
        public final long _5;

        /**
         * Constructs a tuple with all elements set to {@code 0L}.
         */
        LongTuple5() {
            this(0, 0, 0, 0, 0);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code long} value
         * @param _2 the second {@code long} value
         * @param _3 the third {@code long} value
         * @param _4 the fourth {@code long} value
         * @param _5 the fifth {@code long} value
         */
        LongTuple5(final long _1, final long _2, final long _3, final long _4, final long _5) {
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
         * LongTuple.of(1L, 2L, 3L, 4L, 5L).arity();   // returns 5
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
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(5L, 4L, 3L, 2L, 1L).min();   // returns 1L
         * }</pre>
         *
         * @return the smallest element
         * @see #max()
         */
        @Override
        public long min() {
            return Math.min(Math.min(Math.min(_1, _2), Math.min(_3, _4)), _5);
        }

        /**
         * Returns the largest element in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(5L, 4L, 3L, 2L, 1L).max();   // returns 5L
         * }</pre>
         *
         * @return the largest element
         * @see #min()
         */
        @Override
        public long max() {
            return Math.max(Math.max(Math.max(_1, _2), Math.max(_3, _4)), _5);
        }

        /**
         * Returns the sum of the elements as a {@code long}.
         * The result wraps on overflow.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(1L, 2L, 3L, 4L, 5L).sum();   // returns 15L
         * }</pre>
         *
         * @return the sum of the elements
         * @see #average()
         */
        @Override
        public long sum() {
            return ((_1 + _2) + (_3 + _4)) + _5;
        }

        /**
         * Returns the arithmetic mean of the elements as an {@link OptionalDouble}.
         * The exact mean is rounded once to the nearest {@code double}, with ties rounded to even.
         * This holds even when {@link #sum()} wraps.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(1L, 2L, 3L, 4L, 5L).average().getAsDouble();   // returns 3.0
         * }</pre>
         *
         * @return an {@link OptionalDouble} containing the arithmetic mean
         * @see #sum()
         */
        @Override
        public OptionalDouble average() {
            final long high = (((_1 >> 4) + (_2 >> 4)) + ((_3 >> 4) + (_4 >> 4))) + (_5 >> 4);
            return OptionalDouble.of(IntegralMean.ofTuple(sum(), high, 5));
        }

        /**
         * Returns the middle element in sorted order, converted to {@code double}.
         * The exact result is rounded once to the nearest {@code double}, with ties rounded to even.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(5L, 4L, 3L, 2L, 1L).median();   // returns 3.0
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
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(5L, 4L, 3L, 2L, 1L).lowerMedian();   // returns 3L
         * }</pre>
         *
         * @return the lower median
         * @see #median()
         */
        @Override
        public long lowerMedian() {
            return IntegralMedian.of(_1, _2, _3, _4, _5);
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple5 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L);
         * assert tuple.reversed()._1 == tuple._5;
         * assert tuple.reversed()._5 == tuple._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_5, _4, _3, _2, _1)}
         */
        @Override
        public LongTuple5 reversed() {
            return new LongTuple5(_5, _4, _3, _2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple5 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L);
         * tuple.contains(1L);    // returns true
         * tuple.contains(10L);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final long value) {
            return _1 == value || _2 == value || _3 == value || _4 == value || _5 == value;
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple5 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L);
         * LongList seen = new LongList();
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
        public <E extends Exception> void forEach(final Throwables.LongConsumer<E> action) throws IllegalArgumentException, E {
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
         * LongTuple.LongTuple5 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L);
         * assert tuple.hashCode() == java.util.Arrays.hashCode(tuple.toArray());
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            int result = 31 * (31 + Long.hashCode(_1)) + Long.hashCode(_2);
            result = 31 * result + Long.hashCode(_3);
            result = 31 * result + Long.hashCode(_4);
            return 31 * result + Long.hashCode(_5);
        }

        /**
         * Tests whether {@code obj} is a {@code LongTuple5} with equal elements in the same order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple5 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L);
         * var copy = LongTuple.of(1L, 2L, 3L, 4L, 5L);
         * tuple.equals(copy);             // returns true
         * tuple.equals(LongTuple.of());   // returns false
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
            } else if (!(obj instanceof final LongTuple5 other)) {
                return false;
            } else {
                return _1 == other._1 && _2 == other._2 && _3 == other._3 && _4 == other._4 && _5 == other._5;
            }
        }

        /**
         * Returns the elements in tuple order, enclosed in parentheses and separated by {@code ", "}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(1L, 2L, 3L, 4L, 5L).toString();   // returns "(1, 2, 3, 4, 5)"
         * }</pre>
         *
         * @return the string representation of this tuple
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
         * {@inheritDoc}
         */
        @Override
        public LongList toList() {
            return LongList.of(new long[] { _1, _2, _3, _4, _5 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public LongStream stream() {
            return LongStream.of(new long[] { _1, _2, _3, _4, _5 });
        }
    }

    /**
     * An immutable tuple of six {@code long} values.
     *
     * <p>The public final fields {@link #_1} through {@link #_6} hold the values in argument order.
     * Use {@link #forEach(Throwables.LongConsumer) forEach} or {@link #stream()} to visit individual values.
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} operate on the whole tuple.</p>
     *
     * <pre>{@code
     * LongTuple.LongTuple6 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L);
     * assert tuple._1 == 1L;
     * assert tuple.reversed()._1 == tuple._6;
     * }</pre>
     *
     * @see LongTuple#of(long, long, long, long, long, long)
     */
    public static final class LongTuple6 extends LongTuple<LongTuple6> {

        /** The first {@code long} value in this tuple. */
        public final long _1;
        /** The second {@code long} value in this tuple. */
        public final long _2;
        /** The third {@code long} value in this tuple. */
        public final long _3;
        /** The fourth {@code long} value in this tuple. */
        public final long _4;
        /** The fifth {@code long} value in this tuple. */
        public final long _5;
        /** The sixth {@code long} value in this tuple. */
        public final long _6;

        /**
         * Constructs a tuple with all elements set to {@code 0L}.
         */
        LongTuple6() {
            this(0, 0, 0, 0, 0, 0);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code long} value
         * @param _2 the second {@code long} value
         * @param _3 the third {@code long} value
         * @param _4 the fourth {@code long} value
         * @param _5 the fifth {@code long} value
         * @param _6 the sixth {@code long} value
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
         * Returns the number of elements in this tuple, which is always {@code 6}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L).arity();   // returns 6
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
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(6L, 5L, 4L, 3L, 2L, 1L).min();   // returns 1L
         * }</pre>
         *
         * @return the smallest element
         * @see #max()
         */
        @Override
        public long min() {
            return Math.min(Math.min(Math.min(_1, _2), Math.min(_3, _4)), Math.min(_5, _6));
        }

        /**
         * Returns the largest element in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(6L, 5L, 4L, 3L, 2L, 1L).max();   // returns 6L
         * }</pre>
         *
         * @return the largest element
         * @see #min()
         */
        @Override
        public long max() {
            return Math.max(Math.max(Math.max(_1, _2), Math.max(_3, _4)), Math.max(_5, _6));
        }

        /**
         * Returns the sum of the elements as a {@code long}.
         * The result wraps on overflow.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L).sum();   // returns 21L
         * }</pre>
         *
         * @return the sum of the elements
         * @see #average()
         */
        @Override
        public long sum() {
            return ((_1 + _2) + (_3 + _4)) + (_5 + _6);
        }

        /**
         * Returns the arithmetic mean of the elements as an {@link OptionalDouble}.
         * The exact mean is rounded once to the nearest {@code double}, with ties rounded to even.
         * This holds even when {@link #sum()} wraps.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L).average().getAsDouble();   // returns 3.5
         * }</pre>
         *
         * @return an {@link OptionalDouble} containing the arithmetic mean
         * @see #sum()
         */
        @Override
        public OptionalDouble average() {
            final long high = (((_1 >> 4) + (_2 >> 4)) + ((_3 >> 4) + (_4 >> 4))) + ((_5 >> 4) + (_6 >> 4));
            return OptionalDouble.of(IntegralMean.ofTuple(sum(), high, 6));
        }

        /**
         * Returns the arithmetic mean of the two middle elements in sorted order as a {@code double}.
         * The exact result is rounded once to the nearest {@code double}, with ties rounded to even.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(6L, 5L, 4L, 3L, 2L, 1L).median();   // returns 3.5
         * }</pre>
         *
         * @return the statistical median
         * @see #lowerMedian()
         */
        @Override
        public double median() {
            return IntegralMedian.of(_1, _2, _3, _4, _5, _6);
        }

        /**
         * Returns the lower of the two middle elements in sorted order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(6L, 5L, 4L, 3L, 2L, 1L).lowerMedian();   // returns 3L
         * }</pre>
         *
         * @return the lower median
         * @see #median()
         */
        @Override
        public long lowerMedian() {
            return IntegralMedian.lower(_1, _2, _3, _4, _5, _6);
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple6 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L);
         * assert tuple.reversed()._1 == tuple._6;
         * assert tuple.reversed()._6 == tuple._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_6, _5, _4, _3, _2, _1)}
         */
        @Override
        public LongTuple6 reversed() {
            return new LongTuple6(_6, _5, _4, _3, _2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple6 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L);
         * tuple.contains(1L);    // returns true
         * tuple.contains(10L);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final long value) {
            return _1 == value || _2 == value || _3 == value || _4 == value || _5 == value || _6 == value;
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple6 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L);
         * LongList seen = new LongList();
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
         * Returns a hash code based on the elements in tuple order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple6 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L);
         * assert tuple.hashCode() == java.util.Arrays.hashCode(tuple.toArray());
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            int result = 31 * (31 + Long.hashCode(_1)) + Long.hashCode(_2);
            result = 31 * result + Long.hashCode(_3);
            result = 31 * result + Long.hashCode(_4);
            result = 31 * result + Long.hashCode(_5);
            return 31 * result + Long.hashCode(_6);
        }

        /**
         * Tests whether {@code obj} is a {@code LongTuple6} with equal elements in the same order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple6 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L);
         * var copy = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L);
         * tuple.equals(copy);             // returns true
         * tuple.equals(LongTuple.of());   // returns false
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
            } else if (!(obj instanceof final LongTuple6 other)) {
                return false;
            } else {
                return _1 == other._1 && _2 == other._2 && _3 == other._3 && _4 == other._4 && _5 == other._5 && _6 == other._6;
            }
        }

        /**
         * Returns the elements in tuple order, enclosed in parentheses and separated by {@code ", "}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L).toString();   // returns "(1, 2, 3, 4, 5, 6)"
         * }</pre>
         *
         * @return the string representation of this tuple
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
         * {@inheritDoc}
         */
        @Override
        public LongList toList() {
            return LongList.of(new long[] { _1, _2, _3, _4, _5, _6 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public LongStream stream() {
            return LongStream.of(new long[] { _1, _2, _3, _4, _5, _6 });
        }
    }

    /**
     * An immutable tuple of seven {@code long} values.
     *
     * <p>The public final fields {@link #_1} through {@link #_7} hold the values in argument order.
     * Use {@link #forEach(Throwables.LongConsumer) forEach} or {@link #stream()} to visit individual values.
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} operate on the whole tuple.</p>
     *
     * <pre>{@code
     * LongTuple.LongTuple7 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L);
     * assert tuple._1 == 1L;
     * assert tuple.reversed()._1 == tuple._7;
     * }</pre>
     *
     * @see LongTuple#of(long, long, long, long, long, long, long)
     */
    public static final class LongTuple7 extends LongTuple<LongTuple7> {

        /** The first {@code long} value in this tuple. */
        public final long _1;
        /** The second {@code long} value in this tuple. */
        public final long _2;
        /** The third {@code long} value in this tuple. */
        public final long _3;
        /** The fourth {@code long} value in this tuple. */
        public final long _4;
        /** The fifth {@code long} value in this tuple. */
        public final long _5;
        /** The sixth {@code long} value in this tuple. */
        public final long _6;
        /** The seventh {@code long} value in this tuple. */
        public final long _7;

        /**
         * Constructs a tuple with all elements set to {@code 0L}.
         */
        LongTuple7() {
            this(0, 0, 0, 0, 0, 0, 0);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code long} value
         * @param _2 the second {@code long} value
         * @param _3 the third {@code long} value
         * @param _4 the fourth {@code long} value
         * @param _5 the fifth {@code long} value
         * @param _6 the sixth {@code long} value
         * @param _7 the seventh {@code long} value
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
         * Returns the number of elements in this tuple, which is always {@code 7}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L).arity();   // returns 7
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
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(7L, 6L, 5L, 4L, 3L, 2L, 1L).min();   // returns 1L
         * }</pre>
         *
         * @return the smallest element
         * @see #max()
         */
        @Override
        public long min() {
            return Math.min(Math.min(Math.min(_1, _2), Math.min(_3, _4)), Math.min(Math.min(_5, _6), _7));
        }

        /**
         * Returns the largest element in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(7L, 6L, 5L, 4L, 3L, 2L, 1L).max();   // returns 7L
         * }</pre>
         *
         * @return the largest element
         * @see #min()
         */
        @Override
        public long max() {
            return Math.max(Math.max(Math.max(_1, _2), Math.max(_3, _4)), Math.max(Math.max(_5, _6), _7));
        }

        /**
         * Returns the sum of the elements as a {@code long}.
         * The result wraps on overflow.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L).sum();   // returns 28L
         * }</pre>
         *
         * @return the sum of the elements
         * @see #average()
         */
        @Override
        public long sum() {
            return ((_1 + _2) + (_3 + _4)) + ((_5 + _6) + _7);
        }

        /**
         * Returns the arithmetic mean of the elements as an {@link OptionalDouble}.
         * The exact mean is rounded once to the nearest {@code double}, with ties rounded to even.
         * This holds even when {@link #sum()} wraps.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L).average().getAsDouble();   // returns 4.0
         * }</pre>
         *
         * @return an {@link OptionalDouble} containing the arithmetic mean
         * @see #sum()
         */
        @Override
        public OptionalDouble average() {
            final long high = (((_1 >> 4) + (_2 >> 4)) + ((_3 >> 4) + (_4 >> 4))) + (((_5 >> 4) + (_6 >> 4)) + (_7 >> 4));
            return OptionalDouble.of(IntegralMean.ofTuple(sum(), high, 7));
        }

        /**
         * Returns the middle element in sorted order, converted to {@code double}.
         * The exact result is rounded once to the nearest {@code double}, with ties rounded to even.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(7L, 6L, 5L, 4L, 3L, 2L, 1L).median();   // returns 4.0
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
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(7L, 6L, 5L, 4L, 3L, 2L, 1L).lowerMedian();   // returns 4L
         * }</pre>
         *
         * @return the lower median
         * @see #median()
         */
        @Override
        public long lowerMedian() {
            return IntegralMedian.of(_1, _2, _3, _4, _5, _6, _7);
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple7 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L);
         * assert tuple.reversed()._1 == tuple._7;
         * assert tuple.reversed()._7 == tuple._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_7, _6, _5, _4, _3, _2, _1)}
         */
        @Override
        public LongTuple7 reversed() {
            return new LongTuple7(_7, _6, _5, _4, _3, _2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple7 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L);
         * tuple.contains(1L);    // returns true
         * tuple.contains(10L);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final long value) {
            return _1 == value || _2 == value || _3 == value || _4 == value || _5 == value || _6 == value || _7 == value;
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple7 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L);
         * LongList seen = new LongList();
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
         * Returns a hash code based on the elements in tuple order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple7 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L);
         * assert tuple.hashCode() == java.util.Arrays.hashCode(tuple.toArray());
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            int result = 31 * (31 + Long.hashCode(_1)) + Long.hashCode(_2);
            result = 31 * result + Long.hashCode(_3);
            result = 31 * result + Long.hashCode(_4);
            result = 31 * result + Long.hashCode(_5);
            result = 31 * result + Long.hashCode(_6);
            return 31 * result + Long.hashCode(_7);
        }

        /**
         * Tests whether {@code obj} is a {@code LongTuple7} with equal elements in the same order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple7 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L);
         * var copy = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L);
         * tuple.equals(copy);             // returns true
         * tuple.equals(LongTuple.of());   // returns false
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
            } else if (!(obj instanceof final LongTuple7 other)) {
                return false;
            } else {
                return _1 == other._1 && _2 == other._2 && _3 == other._3 && _4 == other._4 && _5 == other._5 && _6 == other._6 && _7 == other._7;
            }
        }

        /**
         * Returns the elements in tuple order, enclosed in parentheses and separated by {@code ", "}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L).toString();   // returns "(1, 2, 3, 4, 5, 6, 7)"
         * }</pre>
         *
         * @return the string representation of this tuple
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
         * {@inheritDoc}
         */
        @Override
        public LongList toList() {
            return LongList.of(new long[] { _1, _2, _3, _4, _5, _6, _7 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public LongStream stream() {
            return LongStream.of(new long[] { _1, _2, _3, _4, _5, _6, _7 });
        }
    }

    /**
     * An immutable tuple of eight {@code long} values.
     *
     * <p>The public final fields {@link #_1} through {@link #_8} hold the values in argument order.
     * Use {@link #forEach(Throwables.LongConsumer) forEach} or {@link #stream()} to visit individual values.
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} operate on the whole tuple.</p>
     *
     * <pre>{@code
     * LongTuple.LongTuple8 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L);
     * assert tuple._1 == 1L;
     * assert tuple.reversed()._1 == tuple._8;
     * }</pre>
     *
     * @see LongTuple#of(long, long, long, long, long, long, long, long)
     * @deprecated Prefer a record or class with named components for eight {@code long} values.
     */
    @Deprecated
    public static final class LongTuple8 extends LongTuple<LongTuple8> {

        /** The first {@code long} value in this tuple. */
        public final long _1;
        /** The second {@code long} value in this tuple. */
        public final long _2;
        /** The third {@code long} value in this tuple. */
        public final long _3;
        /** The fourth {@code long} value in this tuple. */
        public final long _4;
        /** The fifth {@code long} value in this tuple. */
        public final long _5;
        /** The sixth {@code long} value in this tuple. */
        public final long _6;
        /** The seventh {@code long} value in this tuple. */
        public final long _7;
        /** The eighth {@code long} value in this tuple. */
        public final long _8;

        /**
         * Constructs a tuple with all elements set to {@code 0L}.
         */
        LongTuple8() {
            this(0, 0, 0, 0, 0, 0, 0, 0);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code long} value
         * @param _2 the second {@code long} value
         * @param _3 the third {@code long} value
         * @param _4 the fourth {@code long} value
         * @param _5 the fifth {@code long} value
         * @param _6 the sixth {@code long} value
         * @param _7 the seventh {@code long} value
         * @param _8 the eighth {@code long} value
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
         * Returns the number of elements in this tuple, which is always {@code 8}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L).arity();   // returns 8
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
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(8L, 7L, 6L, 5L, 4L, 3L, 2L, 1L).min();   // returns 1L
         * }</pre>
         *
         * @return the smallest element
         * @see #max()
         */
        @Override
        public long min() {
            return Math.min(Math.min(Math.min(_1, _2), Math.min(_3, _4)), Math.min(Math.min(_5, _6), Math.min(_7, _8)));
        }

        /**
         * Returns the largest element in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(8L, 7L, 6L, 5L, 4L, 3L, 2L, 1L).max();   // returns 8L
         * }</pre>
         *
         * @return the largest element
         * @see #min()
         */
        @Override
        public long max() {
            return Math.max(Math.max(Math.max(_1, _2), Math.max(_3, _4)), Math.max(Math.max(_5, _6), Math.max(_7, _8)));
        }

        /**
         * Returns the sum of the elements as a {@code long}.
         * The result wraps on overflow.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L).sum();   // returns 36L
         * }</pre>
         *
         * @return the sum of the elements
         * @see #average()
         */
        @Override
        public long sum() {
            return ((_1 + _2) + (_3 + _4)) + ((_5 + _6) + (_7 + _8));
        }

        /**
         * Returns the arithmetic mean of the elements as an {@link OptionalDouble}.
         * The exact mean is rounded once to the nearest {@code double}, with ties rounded to even.
         * This holds even when {@link #sum()} wraps.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L).average().getAsDouble();   // returns 4.5
         * }</pre>
         *
         * @return an {@link OptionalDouble} containing the arithmetic mean
         * @see #sum()
         */
        @Override
        public OptionalDouble average() {
            final long sum = sum();
            final long high = (((_1 >> 3) + (_2 >> 3)) + ((_3 >> 3) + (_4 >> 3))) + (((_5 >> 3) + (_6 >> 3)) + ((_7 >> 3) + (_8 >> 3)));
            final long carry = (sum >> 3) - high;
            final double mean;

            if ((carry & ~7L) == 0) {
                mean = sum * 0.125d;
            } else {
                final long scaled = high + (carry & 7L);
                mean = (sum & 7L) == 0 ? scaled : (scaled | 1L);
            }

            return OptionalDouble.of(mean);
        }

        /**
         * Returns the arithmetic mean of the two middle elements in sorted order as a {@code double}.
         * The exact result is rounded once to the nearest {@code double}, with ties rounded to even.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(8L, 7L, 6L, 5L, 4L, 3L, 2L, 1L).median();   // returns 4.5
         * }</pre>
         *
         * @return the statistical median
         * @see #lowerMedian()
         */
        @Override
        public double median() {
            return IntegralMedian.of(_1, _2, _3, _4, _5, _6, _7, _8);
        }

        /**
         * Returns the lower of the two middle elements in sorted order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(8L, 7L, 6L, 5L, 4L, 3L, 2L, 1L).lowerMedian();   // returns 4L
         * }</pre>
         *
         * @return the lower median
         * @see #median()
         */
        @Override
        public long lowerMedian() {
            return IntegralMedian.lower(_1, _2, _3, _4, _5, _6, _7, _8);
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple8 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L);
         * assert tuple.reversed()._1 == tuple._8;
         * assert tuple.reversed()._8 == tuple._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_8, _7, _6, _5, _4, _3, _2, _1)}
         */
        @Override
        public LongTuple8 reversed() {
            return new LongTuple8(_8, _7, _6, _5, _4, _3, _2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple8 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L);
         * tuple.contains(1L);    // returns true
         * tuple.contains(10L);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final long value) {
            return _1 == value || _2 == value || _3 == value || _4 == value || _5 == value || _6 == value || _7 == value || _8 == value;
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple8 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L);
         * LongList seen = new LongList();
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
         * Returns a hash code based on the elements in tuple order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple8 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L);
         * assert tuple.hashCode() == java.util.Arrays.hashCode(tuple.toArray());
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            int result = 31 * (31 + Long.hashCode(_1)) + Long.hashCode(_2);
            result = 31 * result + Long.hashCode(_3);
            result = 31 * result + Long.hashCode(_4);
            result = 31 * result + Long.hashCode(_5);
            result = 31 * result + Long.hashCode(_6);
            result = 31 * result + Long.hashCode(_7);
            return 31 * result + Long.hashCode(_8);
        }

        /**
         * Tests whether {@code obj} is a {@code LongTuple8} with equal elements in the same order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple8 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L);
         * var copy = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L);
         * tuple.equals(copy);             // returns true
         * tuple.equals(LongTuple.of());   // returns false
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
            } else if (!(obj instanceof final LongTuple8 other)) {
                return false;
            } else {
                return _1 == other._1 && _2 == other._2 && _3 == other._3 && _4 == other._4 && _5 == other._5 && _6 == other._6 && _7 == other._7
                        && _8 == other._8;
            }
        }

        /**
         * Returns the elements in tuple order, enclosed in parentheses and separated by {@code ", "}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L).toString();   // returns "(1, 2, 3, 4, 5, 6, 7, 8)"
         * }</pre>
         *
         * @return the string representation of this tuple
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
         * {@inheritDoc}
         */
        @Override
        public LongList toList() {
            return LongList.of(new long[] { _1, _2, _3, _4, _5, _6, _7, _8 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public LongStream stream() {
            return LongStream.of(new long[] { _1, _2, _3, _4, _5, _6, _7, _8 });
        }
    }

    /**
     * An immutable tuple of nine {@code long} values.
     *
     * <p>The public final fields {@link #_1} through {@link #_9} hold the values in argument order.
     * Use {@link #forEach(Throwables.LongConsumer) forEach} or {@link #stream()} to visit individual values.
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} operate on the whole tuple.</p>
     *
     * <pre>{@code
     * LongTuple.LongTuple9 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L);
     * assert tuple._1 == 1L;
     * assert tuple.reversed()._1 == tuple._9;
     * }</pre>
     *
     * @see LongTuple#of(long, long, long, long, long, long, long, long, long)
     * @deprecated Prefer a record or class with named components for nine {@code long} values.
     */
    @Deprecated
    public static final class LongTuple9 extends LongTuple<LongTuple9> {

        /** The first {@code long} value in this tuple. */
        public final long _1;
        /** The second {@code long} value in this tuple. */
        public final long _2;
        /** The third {@code long} value in this tuple. */
        public final long _3;
        /** The fourth {@code long} value in this tuple. */
        public final long _4;
        /** The fifth {@code long} value in this tuple. */
        public final long _5;
        /** The sixth {@code long} value in this tuple. */
        public final long _6;
        /** The seventh {@code long} value in this tuple. */
        public final long _7;
        /** The eighth {@code long} value in this tuple. */
        public final long _8;
        /** The ninth {@code long} value in this tuple. */
        public final long _9;

        /**
         * Constructs a tuple with all elements set to {@code 0L}.
         */
        LongTuple9() {
            this(0, 0, 0, 0, 0, 0, 0, 0, 0);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code long} value
         * @param _2 the second {@code long} value
         * @param _3 the third {@code long} value
         * @param _4 the fourth {@code long} value
         * @param _5 the fifth {@code long} value
         * @param _6 the sixth {@code long} value
         * @param _7 the seventh {@code long} value
         * @param _8 the eighth {@code long} value
         * @param _9 the ninth {@code long} value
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
         * Returns the number of elements in this tuple, which is always {@code 9}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L).arity();   // returns 9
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
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(9L, 8L, 7L, 6L, 5L, 4L, 3L, 2L, 1L).min();   // returns 1L
         * }</pre>
         *
         * @return the smallest element
         * @see #max()
         */
        @Override
        public long min() {
            return Math.min(Math.min(Math.min(Math.min(_1, _2), Math.min(_3, _4)), Math.min(Math.min(_5, _6), Math.min(_7, _8))), _9);
        }

        /**
         * Returns the largest element in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(9L, 8L, 7L, 6L, 5L, 4L, 3L, 2L, 1L).max();   // returns 9L
         * }</pre>
         *
         * @return the largest element
         * @see #min()
         */
        @Override
        public long max() {
            return Math.max(Math.max(Math.max(Math.max(_1, _2), Math.max(_3, _4)), Math.max(Math.max(_5, _6), Math.max(_7, _8))), _9);
        }

        /**
         * Returns the sum of the elements as a {@code long}.
         * The result wraps on overflow.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L).sum();   // returns 45L
         * }</pre>
         *
         * @return the sum of the elements
         * @see #average()
         */
        @Override
        public long sum() {
            return (((_1 + _2) + (_3 + _4)) + ((_5 + _6) + (_7 + _8))) + _9;
        }

        /**
         * Returns the arithmetic mean of the elements as an {@link OptionalDouble}.
         * The exact mean is rounded once to the nearest {@code double}, with ties rounded to even.
         * This holds even when {@link #sum()} wraps.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L).average().getAsDouble();   // returns 5.0
         * }</pre>
         *
         * @return an {@link OptionalDouble} containing the arithmetic mean
         * @see #sum()
         */
        @Override
        public OptionalDouble average() {
            final long high = ((((_1 >> 4) + (_2 >> 4)) + ((_3 >> 4) + (_4 >> 4))) + (((_5 >> 4) + (_6 >> 4)) + ((_7 >> 4) + (_8 >> 4)))) + (_9 >> 4);
            return OptionalDouble.of(IntegralMean.ofTuple(sum(), high, 9));
        }

        /**
         * Returns the middle element in sorted order, converted to {@code double}.
         * The exact result is rounded once to the nearest {@code double}, with ties rounded to even.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(9L, 8L, 7L, 6L, 5L, 4L, 3L, 2L, 1L).median();   // returns 5.0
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
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(9L, 8L, 7L, 6L, 5L, 4L, 3L, 2L, 1L).lowerMedian();   // returns 5L
         * }</pre>
         *
         * @return the lower median
         * @see #median()
         */
        @Override
        public long lowerMedian() {
            return IntegralMedian.of(_1, _2, _3, _4, _5, _6, _7, _8, _9);
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple9 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L);
         * assert tuple.reversed()._1 == tuple._9;
         * assert tuple.reversed()._9 == tuple._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_9, _8, _7, _6, _5, _4, _3, _2, _1)}
         */
        @Override
        public LongTuple9 reversed() {
            return new LongTuple9(_9, _8, _7, _6, _5, _4, _3, _2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple9 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L);
         * tuple.contains(1L);    // returns true
         * tuple.contains(10L);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final long value) {
            return _1 == value || _2 == value || _3 == value || _4 == value || _5 == value || _6 == value || _7 == value || _8 == value || _9 == value;
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple9 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L);
         * LongList seen = new LongList();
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
         * Returns a hash code based on the elements in tuple order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple9 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L);
         * assert tuple.hashCode() == java.util.Arrays.hashCode(tuple.toArray());
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            int result = 31 * (31 + Long.hashCode(_1)) + Long.hashCode(_2);
            result = 31 * result + Long.hashCode(_3);
            result = 31 * result + Long.hashCode(_4);
            result = 31 * result + Long.hashCode(_5);
            result = 31 * result + Long.hashCode(_6);
            result = 31 * result + Long.hashCode(_7);
            result = 31 * result + Long.hashCode(_8);
            return 31 * result + Long.hashCode(_9);
        }

        /**
         * Tests whether {@code obj} is a {@code LongTuple9} with equal elements in the same order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.LongTuple9 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L);
         * var copy = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L);
         * tuple.equals(copy);             // returns true
         * tuple.equals(LongTuple.of());   // returns false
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
            } else if (!(obj instanceof final LongTuple9 other)) {
                return false;
            } else {
                return _1 == other._1 && _2 == other._2 && _3 == other._3 && _4 == other._4 && _5 == other._5 && _6 == other._6 && _7 == other._7
                        && _8 == other._8 && _9 == other._9;
            }
        }

        /**
         * Returns the elements in tuple order, enclosed in parentheses and separated by {@code ", "}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L).toString();   // returns "(1, 2, 3, 4, 5, 6, 7, 8, 9)"
         * }</pre>
         *
         * @return the string representation of this tuple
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
         * {@inheritDoc}
         */
        @Override
        public LongList toList() {
            return LongList.of(new long[] { _1, _2, _3, _4, _5, _6, _7, _8, _9 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public LongStream stream() {
            return LongStream.of(new long[] { _1, _2, _3, _4, _5, _6, _7, _8, _9 });
        }
    }

}
