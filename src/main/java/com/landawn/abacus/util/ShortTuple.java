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
import com.landawn.abacus.util.ShortTuple.ShortTuple0;
import com.landawn.abacus.util.ShortTuple.ShortTuple1;
import com.landawn.abacus.util.ShortTuple.ShortTuple2;
import com.landawn.abacus.util.ShortTuple.ShortTuple3;
import com.landawn.abacus.util.ShortTuple.ShortTuple4;
import com.landawn.abacus.util.ShortTuple.ShortTuple5;
import com.landawn.abacus.util.ShortTuple.ShortTuple6;
import com.landawn.abacus.util.ShortTuple.ShortTuple7;
import com.landawn.abacus.util.ShortTuple.ShortTuple8;
import com.landawn.abacus.util.ShortTuple.ShortTuple9;
import com.landawn.abacus.util.stream.ShortStream;
import com.landawn.abacus.util.u.Optional;
import com.landawn.abacus.util.u.OptionalDouble;

/**
 * The sealed base class for immutable tuples of zero to nine {@code short} values.
 *
 * <p>Use {@link #of()} for the shared empty tuple or pass individual values to the matching
 * {@code of(...)} overload. Each nested class has a fixed {@link #arity() arity} and stores
 * its values in public final fields named {@code _1}, {@code _2}, and so on, in argument order.</p>
 *
 * <pre>{@code
 * ShortTuple.ShortTuple2 pair = ShortTuple.of((short) 30_000, (short) 20_000);
 * assert pair._1 == 30_000;
 * assert pair.sum() == 50_000;
 * }</pre>
 *
 * <p>The array factory {@link #from(short[])} is deprecated. The eight- and nine-argument
 * {@code of(...)} factories and their result types, {@link ShortTuple8} and {@link ShortTuple9}, are also deprecated.
 * For eight or nine values, prefer a record or class with named components.</p>
 *
 * <h2>Working with tuples</h2>
 * <p>Use {@link #contains(short)} to test membership and {@link #reversed()} to reverse the order.
 * {@link #forEach(Throwables.ShortConsumer) forEach} and {@link #stream()} preserve element order.
 * {@link #toArray()} and {@link #toList()} return independent copies.</p>
 *
 * <p>{@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
 * {@link #filter(Throwables.Predicate) filter} pass the whole tuple to the callback exactly once,
 * even when the tuple is empty. {@link ShortTuple2} and {@link ShortTuple3} also offer overloads
 * that pass the values as separate primitive arguments. {@link #toOptional()} always returns
 * a present optional, including for an empty tuple.</p>
 *
 * <h2>Numeric behavior</h2>
 * <p>Signed {@code short} values range from {@code -32768} to {@code 32767}.
 * {@link #sum()} returns the exact total as an {@code int}.
 * {@link #average()} returns the arithmetic mean as an {@link OptionalDouble}.</p>
 *
 * <p>{@link #min()} and {@link #max()} return the smallest and largest values as {@code short}.
 * {@link #lowerMedian()} returns a {@code short} and {@link #median()} returns a {@code double}.
 * Both use the middle element in sorted order when the number of values is odd. When it is even,
 * {@code lowerMedian()} selects the lower middle value and {@code median()} averages the two middle values.</p>
 *
 * <p>For the {@link ShortTuple0 empty tuple}, {@link #sum()} returns {@code 0}, and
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
 * @see IntTuple
 * @see LongTuple
 * @see FloatTuple
 * @see DoubleTuple
 */
@SuppressWarnings("java:S116")
@com.landawn.abacus.annotation.Immutable
public abstract sealed class ShortTuple<TP extends ShortTuple<TP>> extends PrimitiveTuple<TP>
        permits ShortTuple0, ShortTuple1, ShortTuple2, ShortTuple3, ShortTuple4, ShortTuple5, ShortTuple6, ShortTuple7, ShortTuple8, ShortTuple9 {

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
     * Initializes the base class of the nested {@code short} tuple types.
     */
    ShortTuple() {
    }

    /**
     * Returns the shared empty {@code short} tuple.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.ShortTuple0 empty = ShortTuple.of();
     * empty.arity();   // returns 0
     * }</pre>
     *
     * @return the shared tuple of arity zero
     */
    public static ShortTuple0 of() {
        return ShortTuple0.EMPTY;
    }

    /**
     * Creates a new {@link ShortTuple1} containing one {@code short} value.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.ShortTuple1 single = ShortTuple.of((short) 1);
     * assert single._1 == 1;
     * }</pre>
     *
     * @param _1 the only {@code short} value
     * @return a new tuple containing the specified value
     */
    public static ShortTuple1 of(final short _1) {
        return new ShortTuple1(_1);
    }

    /**
     * Creates a new {@link ShortTuple2} containing two {@code short} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.ShortTuple2 pair = ShortTuple.of((short) 1, (short) 2);
     * assert pair._1 == 1;
     * assert pair._2 == 2;
     * }</pre>
     *
     * @param _1 the first {@code short} value
     * @param _2 the second {@code short} value
     * @return a new tuple containing the specified values
     */
    public static ShortTuple2 of(final short _1, final short _2) {
        return new ShortTuple2(_1, _2);
    }

    /**
     * Creates a new {@link ShortTuple3} containing three {@code short} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.ShortTuple3 triple = ShortTuple.of((short) 1, (short) 2, (short) 3);
     * assert triple._1 == 1;
     * assert triple._3 == 3;
     * }</pre>
     *
     * @param _1 the first {@code short} value
     * @param _2 the second {@code short} value
     * @param _3 the third {@code short} value
     * @return a new tuple containing the specified values
     */
    public static ShortTuple3 of(final short _1, final short _2, final short _3) {
        return new ShortTuple3(_1, _2, _3);
    }

    /**
     * Creates a new {@link ShortTuple4} containing four {@code short} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.ShortTuple4 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4);
     * assert tuple._1 == 1;
     * assert tuple._4 == 4;
     * }</pre>
     *
     * @param _1 the first {@code short} value
     * @param _2 the second {@code short} value
     * @param _3 the third {@code short} value
     * @param _4 the fourth {@code short} value
     * @return a new tuple containing the specified values
     */
    public static ShortTuple4 of(final short _1, final short _2, final short _3, final short _4) {
        return new ShortTuple4(_1, _2, _3, _4);
    }

    /**
     * Creates a new {@link ShortTuple5} containing five {@code short} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.ShortTuple5 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5);
     * assert tuple._1 == 1;
     * assert tuple._5 == 5;
     * }</pre>
     *
     * @param _1 the first {@code short} value
     * @param _2 the second {@code short} value
     * @param _3 the third {@code short} value
     * @param _4 the fourth {@code short} value
     * @param _5 the fifth {@code short} value
     * @return a new tuple containing the specified values
     */
    public static ShortTuple5 of(final short _1, final short _2, final short _3, final short _4, final short _5) {
        return new ShortTuple5(_1, _2, _3, _4, _5);
    }

    /**
     * Creates a new {@link ShortTuple6} containing six {@code short} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.ShortTuple6 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6);
     * assert tuple._1 == 1;
     * assert tuple._6 == 6;
     * }</pre>
     *
     * @param _1 the first {@code short} value
     * @param _2 the second {@code short} value
     * @param _3 the third {@code short} value
     * @param _4 the fourth {@code short} value
     * @param _5 the fifth {@code short} value
     * @param _6 the sixth {@code short} value
     * @return a new tuple containing the specified values
     */
    public static ShortTuple6 of(final short _1, final short _2, final short _3, final short _4, final short _5, final short _6) {
        return new ShortTuple6(_1, _2, _3, _4, _5, _6);
    }

    /**
     * Creates a new {@link ShortTuple7} containing seven {@code short} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.ShortTuple7 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7);
     * assert tuple._1 == 1;
     * assert tuple._7 == 7;
     * }</pre>
     *
     * @param _1 the first {@code short} value
     * @param _2 the second {@code short} value
     * @param _3 the third {@code short} value
     * @param _4 the fourth {@code short} value
     * @param _5 the fifth {@code short} value
     * @param _6 the sixth {@code short} value
     * @param _7 the seventh {@code short} value
     * @return a new tuple containing the specified values
     */
    public static ShortTuple7 of(final short _1, final short _2, final short _3, final short _4, final short _5, final short _6, final short _7) {
        return new ShortTuple7(_1, _2, _3, _4, _5, _6, _7);
    }

    /**
     * Creates a new {@link ShortTuple8} containing eight {@code short} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.ShortTuple8 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8);
     * assert tuple._1 == 1;
     * assert tuple._8 == 8;
     * }</pre>
     *
     * @param _1 the first {@code short} value
     * @param _2 the second {@code short} value
     * @param _3 the third {@code short} value
     * @param _4 the fourth {@code short} value
     * @param _5 the fifth {@code short} value
     * @param _6 the sixth {@code short} value
     * @param _7 the seventh {@code short} value
     * @param _8 the eighth {@code short} value
     * @return a new tuple containing the specified values
     * @deprecated Prefer a record or class with named components for eight {@code short} values.
     */
    @Deprecated
    public static ShortTuple8 of(final short _1, final short _2, final short _3, final short _4, final short _5, final short _6, final short _7,
            final short _8) {
        return new ShortTuple8(_1, _2, _3, _4, _5, _6, _7, _8);
    }

    /**
     * Creates a new {@link ShortTuple9} containing nine {@code short} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.ShortTuple9 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8, (short) 9);
     * assert tuple._1 == 1;
     * assert tuple._9 == 9;
     * }</pre>
     *
     * @param _1 the first {@code short} value
     * @param _2 the second {@code short} value
     * @param _3 the third {@code short} value
     * @param _4 the fourth {@code short} value
     * @param _5 the fifth {@code short} value
     * @param _6 the sixth {@code short} value
     * @param _7 the seventh {@code short} value
     * @param _8 the eighth {@code short} value
     * @param _9 the ninth {@code short} value
     * @return a new tuple containing the specified values
     * @deprecated Prefer a record or class with named components for nine {@code short} values.
     */
    @Deprecated
    public static ShortTuple9 of(final short _1, final short _2, final short _3, final short _4, final short _5, final short _6, final short _7, final short _8,
            final short _9) {
        return new ShortTuple9(_1, _2, _3, _4, _5, _6, _7, _8, _9);
    }

    /**
     * Copies up to nine values into a tuple whose arity is determined by the array length.
     * A {@code null} or empty array yields the shared empty tuple. Subsequent changes to the
     * array leave the tuple unchanged.
     *
     * <p>Because the arity depends on the array length at runtime, this method returns
     * {@code ShortTuple<?>}. Use pattern matching to narrow the concrete subtype, or call an
     * {@code of(...)} overload when the arity is known.</p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * short[] values = {1, 2};
     * ShortTuple<?> tuple = ShortTuple.from(values);
     * if (tuple instanceof ShortTuple.ShortTuple2 pair) {
     *     assert pair._1 == values[0] && pair._2 == values[1];
     * }
     * ShortTuple.from(null).arity();   // returns 0
     * ShortTuple.from(new short[10]);   // throws IllegalArgumentException
     * }</pre>
     *
     * @param values the values in array order, or {@code null} for an empty tuple
     * @return the tuple of the corresponding arity
     * @throws IllegalArgumentException if the array has more than nine elements
     * @deprecated Prefer the {@code of(...)} overloads when the arity is known.
     * @see #of()
     * @see #of(short)
     */
    @Deprecated
    public static ShortTuple<?> from(final short[] values) throws IllegalArgumentException {
        if (values == null || values.length == 0) {
            return ShortTuple0.EMPTY;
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
            default -> throw tooManyElements(values.length);
        };
    }

    private static IllegalArgumentException tooManyElements(final int length) {
        return new IllegalArgumentException("Too many elements (" + length + "). Maximum: 9");
    }

    /**
     * Returns the smallest element in this tuple.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.of((short) 3, (short) 1, (short) 2).min();   // returns 1
     * ShortTuple.of().min();                                  // throws NoSuchElementException
     * }</pre>
     *
     * @return the smallest element
     * @throws NoSuchElementException if this tuple is empty
     * @see #max()
     * @see #median()
     * @see #lowerMedian()
     */
    public abstract short min() throws NoSuchElementException;

    /**
     * Returns the largest element in this tuple.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.of((short) 3, (short) 1, (short) 2).max();   // returns 3
     * ShortTuple.of().max();                                  // throws NoSuchElementException
     * }</pre>
     *
     * @return the largest element
     * @throws NoSuchElementException if this tuple is empty
     * @see #min()
     * @see #median()
     * @see #lowerMedian()
     */
    public abstract short max() throws NoSuchElementException;

    /**
     * Returns the sum of the elements as an {@code int}.
     * Each signed {@code short} value is widened to {@code int} before addition.
     * The sum of at most nine such values always fits in an {@code int}.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.of((short) 1, (short) 2, (short) 3).sum();   // returns 6
     * ShortTuple.of().sum();                                  // returns 0
     * ShortTuple.of((short) 30_000, (short) 20_000).sum();    // returns 50000
     * }</pre>
     *
     * @return the sum, or {@code 0} if this tuple is empty
     * @see #average()
     */
    public abstract int sum();

    /**
     * Returns the arithmetic mean of the elements as an {@link OptionalDouble}.
     * The exact sum is divided by the arity in {@code double} precision.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.of((short) 1, (short) 2).average().getAsDouble();   // returns 1.5
     * ShortTuple.of().average().isEmpty();                           // returns true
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
     * The result is exact for both odd and even arities.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.of((short) 3, (short) 1, (short) 2).median();              // returns 2.0
     * ShortTuple.of((short) 4, (short) 1, (short) 3, (short) 2).median();   // returns 2.5
     * ShortTuple.of().median();                                             // throws NoSuchElementException
     * }</pre>
     *
     * @return the statistical median
     * @throws NoSuchElementException if this tuple is empty
     * @see #lowerMedian()
     * @see #average()
     * @see #min()
     * @see #max()
     * @see N#median(short...)
     */
    public abstract double median() throws NoSuchElementException;

    /**
     * Returns the lower median as a {@code short}.
     * For odd arities, the result is the middle element in sorted order. For even arities,
     * the result is the lower of the two middle elements. Use {@link #median()} for their mean.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.of((short) 3, (short) 1, (short) 2).lowerMedian();              // returns 2
     * ShortTuple.of((short) 4, (short) 1, (short) 3, (short) 2).lowerMedian();   // returns 2
     * ShortTuple.of().lowerMedian();                                             // throws NoSuchElementException
     * }</pre>
     *
     * @return the lower median
     * @throws NoSuchElementException if this tuple is empty
     * @see #median()
     * @see #min()
     * @see #max()
     * @see N#lowerMedian(short...)
     */
    public abstract short lowerMedian() throws NoSuchElementException;

    /**
     * Returns a tuple of the same type and arity with the elements in reverse order.
     * Empty and single-element tuples return themselves. Larger tuples return a new instance.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.ShortTuple2 pair = ShortTuple.of((short) 1, (short) 2);
     * pair.reversed().equals(ShortTuple.of((short) 2, (short) 1));   // returns true
     * pair.reversed().reversed().equals(pair);                       // returns true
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
     * ShortTuple.ShortTuple2 pair = ShortTuple.of((short) 1, (short) 2);
     * pair.contains((short) 1);              // returns true
     * pair.contains((short) 10);             // returns false
     * ShortTuple.of().contains((short) 1);   // returns false
     * }</pre>
     *
     * @param value the value to search for
     * @return {@code true} if an element equals {@code value}, otherwise {@code false}
     */
    public abstract boolean contains(short value);

    /**
     * Returns a new array of length {@link #arity()} in tuple order. Changing the array
     * leaves this tuple unchanged.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.ShortTuple2 pair = ShortTuple.of((short) 1, (short) 2);
     * short[] values = pair.toArray();
     * values[0] = (short) 2;
     * assert pair._1 == 1;
     * }</pre>
     *
     * @return a new array containing the elements in tuple order
     * @see #toList()
     * @see #stream()
     */
    public abstract short[] toArray();

    /**
     * Returns a new mutable {@link ShortList} in tuple order. Changing the list leaves
     * this tuple and any previously returned lists unchanged.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.ShortTuple2 pair = ShortTuple.of((short) 1, (short) 2);
     * ShortList values = pair.toList();
     * values.add((short) 3);   // adds a third element to the list
     * assert values.size() == 3 && pair.arity() == 2;
     * }</pre>
     *
     * @return a new mutable list containing the elements in tuple order
     * @see #toArray()
     * @see #stream()
     */
    public ShortList toList() {
        return ShortList.of(toArray());
    }

    /**
     * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
     * If the action throws, the exception propagates immediately and iteration stops.
     * An empty tuple checks for a {@code null} action but never invokes it.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.ShortTuple2 pair = ShortTuple.of((short) 1, (short) 2);
     * ShortList seen = new ShortList();
     * pair.forEach(seen::add);         // visits the elements in order
     * seen.equals(pair.toList());      // returns true
     * ShortTuple.of().forEach(null);   // throws IllegalArgumentException
     * }</pre>
     *
     * @param <E> the type of exception the action may throw
     * @param action the non-null action to invoke for each element
     * @throws IllegalArgumentException if {@code action} is {@code null}
     * @throws E if the action throws an exception
     * @see #stream()
     * @see #accept(Throwables.Consumer)
     */
    public abstract <E extends Exception> void forEach(Throwables.ShortConsumer<E> action) throws IllegalArgumentException, E;

    /**
     * Returns a sequential {@link ShortStream} in tuple order.
     * Each call returns an independent stream.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.ShortTuple2 pair = ShortTuple.of((short) 1, (short) 2);
     * pair.stream().count();              // returns 2L
     * ShortTuple.of().stream().count();   // returns 0L
     * }</pre>
     *
     * @return a sequential stream of elements in tuple order
     * @see #toArray()
     * @see #toList()
     * @see #forEach(Throwables.ShortConsumer)
     */
    public ShortStream stream() {
        return ShortStream.of(toArray());
    }

    /**
     * Returns a hash code based on the elements in tuple order.
     * The result matches {@link java.util.Arrays#hashCode(short[]) Arrays.hashCode(toArray())}
     * without allocating an array. The empty tuple has hash code {@code 1}.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.ShortTuple2 pair = ShortTuple.of((short) 1, (short) 2);
     * assert pair.hashCode() == java.util.Arrays.hashCode(pair.toArray());
     * ShortTuple.of().hashCode();   // returns 1
     * }</pre>
     *
     * @return a hash code consistent with {@link #equals(Object)}
     * @see #equals(Object)
     */
    @Override
    public abstract int hashCode();

    /**
     * Tests whether {@code obj} is a {@code ShortTuple} with the same arity and equal elements in the same order.
     * Tuples of different primitive types are distinct.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.ShortTuple2 pair = ShortTuple.of((short) 1, (short) 2);
     * pair.equals(ShortTuple.of((short) 1, (short) 2));   // returns true
     * pair.equals(ShortTuple.of());                       // returns false
     * pair.equals(ShortTuple.of((short) 2, (short) 1));   // returns false
     * pair.equals(null);                                  // returns false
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
     * ShortTuple.of((short) 1, (short) 2).toString();   // returns "(1, 2)"
     * ShortTuple.of().toString();                       // returns "()"
     * }</pre>
     *
     * @return the string representation of this tuple
     */
    @Override
    public abstract String toString();

    /**
     * The empty {@link ShortTuple} (arity zero).
     *
     * <p>Use {@link ShortTuple#of()} to obtain the shared instance. The constructor is package-private.
     * Because this type is public, a {@code switch} over {@link ShortTuple} can match all ten arities
     * without a {@code default} branch.</p>
     *
     * <p>{@link #reversed()} returns this instance. {@link #contains(short)} always returns
     * {@code false}, and {@link #stream()} returns an empty stream.</p>
     *
     * <p>{@link #sum()} returns {@code 0}, and
     * {@link #average()} returns an empty {@link OptionalDouble}.
     * {@link #min()}, {@link #max()}, {@link #lowerMedian()}, and {@link #median()} throw
     * {@link NoSuchElementException}.</p>
     *
     * <pre>{@code
     * ShortTuple.ShortTuple0 empty = ShortTuple.of();
     * assert empty.reversed() == empty;
     * assert empty.toOptional().isPresent();
     * }</pre>
     *
     * @see ShortTuple#of()
     */
    public static final class ShortTuple0 extends ShortTuple<ShortTuple0> implements EmptyTuple {

        /** The shared empty {@code short} tuple. */
        private static final ShortTuple0 EMPTY = new ShortTuple0();

        /**
         * Constructs an empty tuple.
         */
        ShortTuple0() {
        }

        /**
         * Returns the number of elements in this tuple, which is always {@code 0}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of().arity();   // returns 0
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
         * ShortTuple.of().min();   // throws NoSuchElementException
         * }</pre>
         *
         * @return never returns normally
         * @throws NoSuchElementException always
         * @see #max()
         */
        @Override
        public short min() throws NoSuchElementException {
            throw new NoSuchElementException("Cannot compute min() for an empty tuple");
        }

        /**
         * Always throws {@link NoSuchElementException} because this tuple is empty.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of().max();   // throws NoSuchElementException
         * }</pre>
         *
         * @return never returns normally
         * @throws NoSuchElementException always
         * @see #min()
         */
        @Override
        public short max() throws NoSuchElementException {
            throw new NoSuchElementException("Cannot compute max() for an empty tuple");
        }

        /**
         * Returns {@code 0} because this tuple has no elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of().sum();   // returns 0
         * }</pre>
         *
         * @return {@code 0}
         * @see #average()
         */
        @Override
        public int sum() {
            return 0;
        }

        /**
         * Returns an empty {@link OptionalDouble} because this tuple has no elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of().average().isEmpty();   // returns true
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
         * ShortTuple.of().median();   // throws NoSuchElementException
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
         * ShortTuple.of().lowerMedian();   // throws NoSuchElementException
         * }</pre>
         *
         * @return never returns normally
         * @throws NoSuchElementException always
         * @see #median()
         */
        @Override
        public short lowerMedian() throws NoSuchElementException {
            throw new NoSuchElementException("Cannot compute lowerMedian() for an empty tuple");
        }

        /**
         * Returns this tuple because it has no elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple0 empty = ShortTuple.of();
         * assert empty.reversed() == empty;
         * }</pre>
         *
         * @return {@code this}
         */
        @Override
        public ShortTuple0 reversed() {
            return this;
        }

        /**
         * Returns {@code false} because this tuple has no elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of().contains((short) 1);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code false}
         */
        @Override
        public boolean contains(final short value) {
            return false;
        }

        /**
         * Returns the string {@code "()"} for this empty tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of().toString();   // returns "()"
         * }</pre>
         *
         * @return {@code "()"}
         */
        @Override
        public String toString() {
            return "()";
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public short[] toArray() {
            return new short[0];
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public ShortList toList() {
            return new ShortList();
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public <E extends Exception> void forEach(final Throwables.ShortConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public ShortStream stream() {
            return ShortStream.empty();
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
            return obj instanceof ShortTuple0;
        }
    }

    /**
     * An immutable tuple of one {@code short} value.
     *
     * <p>The public final field {@link #_1} holds the only value.
     * {@link #reversed()} returns this instance.</p>
     *
     * <p>{@link #min()}, {@link #max()}, {@link #sum()}, and {@link #lowerMedian()} return the value of {@code _1}.
     * Both {@link #median()} and {@link #average()} use its {@code double} value.</p>
     *
     * <pre>{@code
     * ShortTuple.ShortTuple1 single = ShortTuple.of((short) 1);
     * assert single._1 == 1;
     * assert single.reversed() == single;
     * }</pre>
     *
     * @see ShortTuple#of(short)
     */
    public static final class ShortTuple1 extends ShortTuple<ShortTuple1> {

        /** The only {@code short} value in this tuple. */
        public final short _1;

        /**
         * Constructs a tuple with its element set to {@code 0}.
         */
        ShortTuple1() {
            this((short) 0);
        }

        /**
         * Constructs a tuple with the specified value.
         *
         * @param _1 the only {@code short} value
         */
        ShortTuple1(final short _1) {
            this._1 = _1;
        }

        /**
         * Returns the number of elements in this tuple, which is always {@code 1}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of((short) 1).arity();   // returns 1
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
         * ShortTuple.of((short) 1).min();   // returns 1
         * }</pre>
         *
         * @return {@code _1}
         * @see #max()
         */
        @Override
        public short min() {
            return _1;
        }

        /**
         * Returns the only element in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of((short) 1).max();   // returns 1
         * }</pre>
         *
         * @return {@code _1}
         * @see #min()
         */
        @Override
        public short max() {
            return _1;
        }

        /**
         * Returns the only element as an {@code int}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of((short) 1).sum();   // returns 1
         * }</pre>
         *
         * @return {@code (int) _1}
         * @see #average()
         */
        @Override
        public int sum() {
            return _1;
        }

        /**
         * Returns an {@link OptionalDouble} containing the only element converted to {@code double}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of((short) 1).average().getAsDouble();   // returns 1.0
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
         * ShortTuple.of((short) 1).median();   // returns 1.0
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
         * ShortTuple.of((short) 1).lowerMedian();   // returns 1
         * }</pre>
         *
         * @return {@code _1}
         * @see #median()
         */
        @Override
        public short lowerMedian() {
            return _1;
        }

        /**
         * Returns this tuple because its only element stays in place.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple1 single = ShortTuple.of((short) 1);
         * assert single.reversed() == single;
         * }</pre>
         *
         * @return {@code this}
         */
        @Override
        public ShortTuple1 reversed() {
            return this;
        }

        /**
         * Tests whether the only element equals {@code value}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple1 single = ShortTuple.of((short) 1);
         * single.contains((short) 1);    // returns true
         * single.contains((short) 10);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if {@code _1} equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final short value) {
            return _1 == value;
        }

        /**
         * Returns a hash code based on the single element.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple1 single = ShortTuple.of((short) 1);
         * assert single.hashCode() == java.util.Arrays.hashCode(single.toArray());
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            return 31 + _1;
        }

        /**
         * Tests whether {@code obj} is a {@code ShortTuple1} with an equal element.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple1 single = ShortTuple.of((short) 1);
         * var copy = ShortTuple.of((short) 1);
         * single.equals(copy);              // returns true
         * single.equals(ShortTuple.of());   // returns false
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
            } else if (!(obj instanceof final ShortTuple1 other)) {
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
         * ShortTuple.of((short) 1).toString();   // returns "(1)"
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
        public short[] toArray() {
            return new short[] { _1 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public ShortList toList() {
            return ShortList.of(new short[] { _1 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public ShortStream stream() {
            return ShortStream.of(new short[] { _1 });
        }

        /**
         * Invokes {@code action} once with {@code _1}, passing the primitive value directly.
         * If the action throws, the exception propagates immediately.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple1 single = ShortTuple.of((short) 1);
         * ShortList seen = new ShortList();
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
        public <E extends Exception> void forEach(final Throwables.ShortConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1);
        }
    }

    /**
     * An immutable tuple of two {@code short} values.
     *
     * <p>The public final fields {@link #_1} and {@link #_2} hold the values in argument order.</p>
     *
     * <p>The overloads {@link #accept(Throwables.ShortBiConsumer) accept},
     * {@link #map(Throwables.ShortBiFunction) map}, and {@link #filter(Throwables.ShortBiPredicate) filter}
     * pass both primitive values as separate arguments. The inherited
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} methods pass the whole pair as one argument.</p>
     *
     * <pre>{@code
     * ShortTuple.ShortTuple2 pair = ShortTuple.of((short) 1, (short) 2);
     * assert pair.map((a, b) -> a < b);
     * assert pair.map(t -> t.arity()) == 2;
     * }</pre>
     *
     * @see ShortTuple#of(short, short)
     */
    public static final class ShortTuple2 extends ShortTuple<ShortTuple2> {

        /** The first {@code short} value in this tuple. */
        public final short _1;
        /** The second {@code short} value in this tuple. */
        public final short _2;

        /**
         * Constructs a tuple with all elements set to {@code 0}.
         */
        ShortTuple2() {
            this((short) 0, (short) 0);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code short} value
         * @param _2 the second {@code short} value
         */
        ShortTuple2(final short _1, final short _2) {
            this._1 = _1;
            this._2 = _2;
        }

        /**
         * Returns the number of elements in this tuple, which is always {@code 2}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of((short) 1, (short) 2).arity();   // returns 2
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
         * ShortTuple.of((short) 2, (short) 1).min();   // returns 1
         * }</pre>
         *
         * @return the smallest element
         * @see #max()
         */
        @Override
        public short min() {
            return (short) Math.min(_1, _2);
        }

        /**
         * Returns the largest element in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of((short) 2, (short) 1).max();   // returns 2
         * }</pre>
         *
         * @return the largest element
         * @see #min()
         */
        @Override
        public short max() {
            return (short) Math.max(_1, _2);
        }

        /**
         * Returns the sum of the elements as an {@code int}.
         * The exact total always fits in an {@code int}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of((short) 1, (short) 2).sum();   // returns 3
         * }</pre>
         *
         * @return the sum of the elements
         * @see #average()
         */
        @Override
        public int sum() {
            return _1 + _2;
        }

        /**
         * Returns the arithmetic mean of the elements as an {@link OptionalDouble}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of((short) 1, (short) 2).average().getAsDouble();   // returns 1.5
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
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of((short) 2, (short) 1).median();   // returns 1.5
         * }</pre>
         *
         * @return the statistical median
         * @see #lowerMedian()
         */
        @Override
        public double median() {
            return sum() * 0.5d;
        }

        /**
         * Returns the smaller of the two elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of((short) 2, (short) 1).lowerMedian();   // returns 1
         * }</pre>
         *
         * @return the lower median
         * @see #median()
         */
        @Override
        public short lowerMedian() {
            return min();
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple2 pair = ShortTuple.of((short) 1, (short) 2);
         * assert pair.reversed()._1 == pair._2;
         * assert pair.reversed()._2 == pair._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_2, _1)}
         */
        @Override
        public ShortTuple2 reversed() {
            return new ShortTuple2(_2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple2 pair = ShortTuple.of((short) 1, (short) 2);
         * pair.contains((short) 1);    // returns true
         * pair.contains((short) 10);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final short value) {
            return _1 == value || _2 == value;
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         * Use {@link #accept(Throwables.ShortBiConsumer) accept} to pass both elements in one call.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple2 pair = ShortTuple.of((short) 1, (short) 2);
         * ShortList seen = new ShortList();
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
         * @see #accept(Throwables.ShortBiConsumer)
         */
        @Override
        public <E extends Exception> void forEach(final Throwables.ShortConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1);
            action.accept(_2);
        }

        /**
         * Invokes {@code action} once with {@code (_1, _2)} as separate primitive arguments.
         * The inherited {@link #accept(Throwables.Consumer) accept} method passes the whole pair as one argument.
         * Use {@link #forEach(Throwables.ShortConsumer) forEach} to visit each element separately.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple2 pair = ShortTuple.of((short) 1, (short) 2);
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
         * @see #forEach(Throwables.ShortConsumer)
         * @see #map(Throwables.ShortBiFunction)
         * @see #filter(Throwables.ShortBiPredicate)
         */
        public <E extends Exception> void accept(final Throwables.ShortBiConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1, _2);
        }

        /**
         * Applies {@code mapper} once to {@code (_1, _2)} as separate primitive arguments.
         * The inherited {@link #map(Throwables.Function) map} method passes the whole pair as one argument.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple2 pair = ShortTuple.of((short) 1, (short) 2);
         * int sum = pair.map((a, b) -> a + b);
         * assert sum == 3;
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
         * @see #accept(Throwables.ShortBiConsumer)
         * @see #filter(Throwables.ShortBiPredicate)
         */
        @MayReturnNull
        public <U, E extends Exception> U map(final Throwables.ShortBiFunction<? extends U, E> mapper) throws IllegalArgumentException, E {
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
         * ShortTuple.ShortTuple2 pair = ShortTuple.of((short) 1, (short) 2);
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
         * @see #accept(Throwables.ShortBiConsumer)
         * @see #map(Throwables.ShortBiFunction)
         * @see #toOptional()
         */
        public <E extends Exception> Optional<ShortTuple2> filter(final Throwables.ShortBiPredicate<E> predicate) throws IllegalArgumentException, E {
            N.checkArgNotNull(predicate, cs.predicate);

            return predicate.test(_1, _2) ? Optional.of(this) : Optional.empty();
        }

        /**
         * Returns a hash code based on the elements in tuple order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple2 pair = ShortTuple.of((short) 1, (short) 2);
         * assert pair.hashCode() == java.util.Arrays.hashCode(pair.toArray());
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            return (P2 + _2) + 31 * _1;
        }

        /**
         * Tests whether {@code obj} is a {@code ShortTuple2} with equal elements in the same order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple2 pair = ShortTuple.of((short) 1, (short) 2);
         * var copy = ShortTuple.of((short) 1, (short) 2);
         * pair.equals(copy);              // returns true
         * pair.equals(ShortTuple.of());   // returns false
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
            } else if (!(obj instanceof final ShortTuple2 other)) {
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
         * ShortTuple.of((short) 1, (short) 2).toString();   // returns "(1, 2)"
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
        public short[] toArray() {
            return new short[] { _1, _2 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public ShortList toList() {
            return ShortList.of(new short[] { _1, _2 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public ShortStream stream() {
            return ShortStream.of(new short[] { _1, _2 });
        }
    }

    /**
     * An immutable tuple of three {@code short} values.
     *
     * <p>The public final fields {@link #_1}, {@link #_2}, and {@link #_3} hold the values in argument order.</p>
     *
     * <p>The overloads {@link #accept(Throwables.ShortTriConsumer) accept},
     * {@link #map(Throwables.ShortTriFunction) map}, and {@link #filter(Throwables.ShortTriPredicate) filter}
     * pass all three primitive values as separate arguments. The inherited
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} methods pass the whole triple as one argument.</p>
     *
     * <pre>{@code
     * ShortTuple.ShortTuple3 triple = ShortTuple.of((short) 1, (short) 2, (short) 3);
     * assert triple.map((a, b, c) -> a < b && b < c);
     * assert triple.map(t -> t.arity()) == 3;
     * }</pre>
     *
     * @see ShortTuple#of(short, short, short)
     */
    public static final class ShortTuple3 extends ShortTuple<ShortTuple3> {

        /** The first {@code short} value in this tuple. */
        public final short _1;
        /** The second {@code short} value in this tuple. */
        public final short _2;
        /** The third {@code short} value in this tuple. */
        public final short _3;

        /**
         * Constructs a tuple with all elements set to {@code 0}.
         */
        ShortTuple3() {
            this((short) 0, (short) 0, (short) 0);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code short} value
         * @param _2 the second {@code short} value
         * @param _3 the third {@code short} value
         */
        ShortTuple3(final short _1, final short _2, final short _3) {
            this._1 = _1;
            this._2 = _2;
            this._3 = _3;
        }

        /**
         * Returns the number of elements in this tuple, which is always {@code 3}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of((short) 1, (short) 2, (short) 3).arity();   // returns 3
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
         * ShortTuple.of((short) 3, (short) 2, (short) 1).min();   // returns 1
         * }</pre>
         *
         * @return the smallest element
         * @see #max()
         */
        @Override
        public short min() {
            return (short) Math.min(Math.min(_1, _2), _3);
        }

        /**
         * Returns the largest element in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of((short) 3, (short) 2, (short) 1).max();   // returns 3
         * }</pre>
         *
         * @return the largest element
         * @see #min()
         */
        @Override
        public short max() {
            return (short) Math.max(Math.max(_1, _2), _3);
        }

        /**
         * Returns the sum of the elements as an {@code int}.
         * The exact total always fits in an {@code int}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of((short) 1, (short) 2, (short) 3).sum();   // returns 6
         * }</pre>
         *
         * @return the sum of the elements
         * @see #average()
         */
        @Override
        public int sum() {
            return _1 + _2 + _3;
        }

        /**
         * Returns the arithmetic mean of the elements as an {@link OptionalDouble}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of((short) 1, (short) 2, (short) 3).average().getAsDouble();   // returns 2.0
         * }</pre>
         *
         * @return an {@link OptionalDouble} containing the arithmetic mean
         * @see #sum()
         */
        @Override
        public OptionalDouble average() {
            return OptionalDouble.of(sum() / 3d);
        }

        /**
         * Returns the middle element in sorted order, converted to {@code double}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of((short) 3, (short) 2, (short) 1).median();   // returns 2.0
         * }</pre>
         *
         * @return the statistical median
         * @see #lowerMedian()
         */
        @Override
        public double median() {
            return IntegralMedian.of(_1, _2, _3);
        }

        /**
         * Returns the middle element in sorted order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of((short) 3, (short) 2, (short) 1).lowerMedian();   // returns 2
         * }</pre>
         *
         * @return the lower median
         * @see #median()
         */
        @Override
        public short lowerMedian() {
            return (short) IntegralMedian.of(_1, _2, _3);
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple3 triple = ShortTuple.of((short) 1, (short) 2, (short) 3);
         * assert triple.reversed()._1 == triple._3;
         * assert triple.reversed()._3 == triple._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_3, _2, _1)}
         */
        @Override
        public ShortTuple3 reversed() {
            return new ShortTuple3(_3, _2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple3 triple = ShortTuple.of((short) 1, (short) 2, (short) 3);
         * triple.contains((short) 1);    // returns true
         * triple.contains((short) 10);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final short value) {
            return _1 == value || _2 == value || _3 == value;
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         * Use {@link #accept(Throwables.ShortTriConsumer) accept} to pass all three elements in one call.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple3 triple = ShortTuple.of((short) 1, (short) 2, (short) 3);
         * ShortList seen = new ShortList();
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
         * @see #accept(Throwables.ShortTriConsumer)
         */
        @Override
        public <E extends Exception> void forEach(final Throwables.ShortConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1);
            action.accept(_2);
            action.accept(_3);
        }

        /**
         * Invokes {@code action} once with {@code (_1, _2, _3)} as separate primitive arguments.
         * The inherited {@link #accept(Throwables.Consumer) accept} method passes the whole triple as one argument.
         * Use {@link #forEach(Throwables.ShortConsumer) forEach} to visit each element separately.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple3 triple = ShortTuple.of((short) 1, (short) 2, (short) 3);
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
         * @see #forEach(Throwables.ShortConsumer)
         * @see #map(Throwables.ShortTriFunction)
         * @see #filter(Throwables.ShortTriPredicate)
         */
        public <E extends Exception> void accept(final Throwables.ShortTriConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1, _2, _3);
        }

        /**
         * Applies {@code mapper} once to {@code (_1, _2, _3)} as separate primitive arguments.
         * The inherited {@link #map(Throwables.Function) map} method passes the whole triple as one argument.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple3 triple = ShortTuple.of((short) 1, (short) 2, (short) 3);
         * int sum = triple.map((a, b, c) -> a + b + c);
         * assert sum == 6;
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
         * @see #accept(Throwables.ShortTriConsumer)
         * @see #filter(Throwables.ShortTriPredicate)
         */
        @MayReturnNull
        public <U, E extends Exception> U map(final Throwables.ShortTriFunction<? extends U, E> mapper) throws IllegalArgumentException, E {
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
         * ShortTuple.ShortTuple3 triple = ShortTuple.of((short) 1, (short) 2, (short) 3);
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
         * @see #accept(Throwables.ShortTriConsumer)
         * @see #map(Throwables.ShortTriFunction)
         * @see #toOptional()
         */
        public <E extends Exception> Optional<ShortTuple3> filter(final Throwables.ShortTriPredicate<E> predicate) throws IllegalArgumentException, E {
            N.checkArgNotNull(predicate, cs.predicate);

            return predicate.test(_1, _2, _3) ? Optional.of(this) : Optional.empty();
        }

        /**
         * Returns a hash code based on the elements in tuple order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple3 triple = ShortTuple.of((short) 1, (short) 2, (short) 3);
         * assert triple.hashCode() == java.util.Arrays.hashCode(triple.toArray());
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            return (P3 + _3) + (P2 * _1 + 31 * _2);
        }

        /**
         * Tests whether {@code obj} is a {@code ShortTuple3} with equal elements in the same order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple3 triple = ShortTuple.of((short) 1, (short) 2, (short) 3);
         * var copy = ShortTuple.of((short) 1, (short) 2, (short) 3);
         * triple.equals(copy);              // returns true
         * triple.equals(ShortTuple.of());   // returns false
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
            } else if (!(obj instanceof final ShortTuple3 other)) {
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
         * ShortTuple.of((short) 1, (short) 2, (short) 3).toString();   // returns "(1, 2, 3)"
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
        public short[] toArray() {
            return new short[] { _1, _2, _3 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public ShortList toList() {
            return ShortList.of(new short[] { _1, _2, _3 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public ShortStream stream() {
            return ShortStream.of(new short[] { _1, _2, _3 });
        }
    }

    /**
     * An immutable tuple of four {@code short} values.
     *
     * <p>The public final fields {@link #_1} through {@link #_4} hold the values in argument order.
     * Use {@link #forEach(Throwables.ShortConsumer) forEach} or {@link #stream()} to visit individual values.
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} operate on the whole tuple.</p>
     *
     * <pre>{@code
     * ShortTuple.ShortTuple4 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4);
     * assert tuple._1 == 1;
     * assert tuple.reversed()._1 == tuple._4;
     * }</pre>
     *
     * @see ShortTuple#of(short, short, short, short)
     */
    public static final class ShortTuple4 extends ShortTuple<ShortTuple4> {

        /** The first {@code short} value in this tuple. */
        public final short _1;
        /** The second {@code short} value in this tuple. */
        public final short _2;
        /** The third {@code short} value in this tuple. */
        public final short _3;
        /** The fourth {@code short} value in this tuple. */
        public final short _4;

        /**
         * Constructs a tuple with all elements set to {@code 0}.
         */
        ShortTuple4() {
            this((short) 0, (short) 0, (short) 0, (short) 0);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code short} value
         * @param _2 the second {@code short} value
         * @param _3 the third {@code short} value
         * @param _4 the fourth {@code short} value
         */
        ShortTuple4(final short _1, final short _2, final short _3, final short _4) {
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
         * ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4).arity();   // returns 4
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
         * ShortTuple.of((short) 4, (short) 3, (short) 2, (short) 1).min();   // returns 1
         * }</pre>
         *
         * @return the smallest element
         * @see #max()
         */
        @Override
        public short min() {
            return (short) Math.min(Math.min(_1, _2), Math.min(_3, _4));
        }

        /**
         * Returns the largest element in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of((short) 4, (short) 3, (short) 2, (short) 1).max();   // returns 4
         * }</pre>
         *
         * @return the largest element
         * @see #min()
         */
        @Override
        public short max() {
            return (short) Math.max(Math.max(_1, _2), Math.max(_3, _4));
        }

        /**
         * Returns the sum of the elements as an {@code int}.
         * The exact total always fits in an {@code int}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4).sum();   // returns 10
         * }</pre>
         *
         * @return the sum of the elements
         * @see #average()
         */
        @Override
        public int sum() {
            return (_1 + _2) + (_3 + _4);
        }

        /**
         * Returns the arithmetic mean of the elements as an {@link OptionalDouble}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4).average().getAsDouble();   // returns 2.5
         * }</pre>
         *
         * @return an {@link OptionalDouble} containing the arithmetic mean
         * @see #sum()
         */
        @Override
        public OptionalDouble average() {
            return OptionalDouble.of(sum() * 0.25d);
        }

        /**
         * Returns the arithmetic mean of the two middle elements in sorted order as a {@code double}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of((short) 4, (short) 3, (short) 2, (short) 1).median();   // returns 2.5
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
         * ShortTuple.of((short) 4, (short) 3, (short) 2, (short) 1).lowerMedian();   // returns 2
         * }</pre>
         *
         * @return the lower median
         * @see #median()
         */
        @Override
        public short lowerMedian() {
            return (short) IntegralMedian.lower(_1, _2, _3, _4);
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple4 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4);
         * assert tuple.reversed()._1 == tuple._4;
         * assert tuple.reversed()._4 == tuple._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_4, _3, _2, _1)}
         */
        @Override
        public ShortTuple4 reversed() {
            return new ShortTuple4(_4, _3, _2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple4 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4);
         * tuple.contains((short) 1);    // returns true
         * tuple.contains((short) 10);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final short value) {
            return (_1 == value) | (_2 == value) | (_3 == value) | (_4 == value);
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple4 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4);
         * ShortList seen = new ShortList();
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
        public <E extends Exception> void forEach(final Throwables.ShortConsumer<E> action) throws IllegalArgumentException, E {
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
         * ShortTuple.ShortTuple4 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4);
         * assert tuple.hashCode() == java.util.Arrays.hashCode(tuple.toArray());
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            return ((P4 + _4) + 31 * _3) + (P3 * _1 + P2 * _2);
        }

        /**
         * Tests whether {@code obj} is a {@code ShortTuple4} with equal elements in the same order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple4 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4);
         * var copy = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4);
         * tuple.equals(copy);              // returns true
         * tuple.equals(ShortTuple.of());   // returns false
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
            } else if (!(obj instanceof final ShortTuple4 other)) {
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
         * ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4).toString();   // returns "(1, 2, 3, 4)"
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
        public short[] toArray() {
            return new short[] { _1, _2, _3, _4 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public ShortList toList() {
            return ShortList.of(new short[] { _1, _2, _3, _4 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public ShortStream stream() {
            return ShortStream.of(new short[] { _1, _2, _3, _4 });
        }
    }

    /**
     * An immutable tuple of five {@code short} values.
     *
     * <p>The public final fields {@link #_1} through {@link #_5} hold the values in argument order.
     * Use {@link #forEach(Throwables.ShortConsumer) forEach} or {@link #stream()} to visit individual values.
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} operate on the whole tuple.</p>
     *
     * <pre>{@code
     * ShortTuple.ShortTuple5 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5);
     * assert tuple._1 == 1;
     * assert tuple.reversed()._1 == tuple._5;
     * }</pre>
     *
     * @see ShortTuple#of(short, short, short, short, short)
     */
    public static final class ShortTuple5 extends ShortTuple<ShortTuple5> {

        /** The first {@code short} value in this tuple. */
        public final short _1;
        /** The second {@code short} value in this tuple. */
        public final short _2;
        /** The third {@code short} value in this tuple. */
        public final short _3;
        /** The fourth {@code short} value in this tuple. */
        public final short _4;
        /** The fifth {@code short} value in this tuple. */
        public final short _5;

        /**
         * Constructs a tuple with all elements set to {@code 0}.
         */
        ShortTuple5() {
            this((short) 0, (short) 0, (short) 0, (short) 0, (short) 0);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code short} value
         * @param _2 the second {@code short} value
         * @param _3 the third {@code short} value
         * @param _4 the fourth {@code short} value
         * @param _5 the fifth {@code short} value
         */
        ShortTuple5(final short _1, final short _2, final short _3, final short _4, final short _5) {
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
         * ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5).arity();   // returns 5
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
         * ShortTuple.of((short) 5, (short) 4, (short) 3, (short) 2, (short) 1).min();   // returns 1
         * }</pre>
         *
         * @return the smallest element
         * @see #max()
         */
        @Override
        public short min() {
            return (short) Math.min(Math.min(Math.min(_1, _2), Math.min(_3, _4)), _5);
        }

        /**
         * Returns the largest element in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of((short) 5, (short) 4, (short) 3, (short) 2, (short) 1).max();   // returns 5
         * }</pre>
         *
         * @return the largest element
         * @see #min()
         */
        @Override
        public short max() {
            return (short) Math.max(Math.max(Math.max(_1, _2), Math.max(_3, _4)), _5);
        }

        /**
         * Returns the sum of the elements as an {@code int}.
         * The exact total always fits in an {@code int}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5).sum();   // returns 15
         * }</pre>
         *
         * @return the sum of the elements
         * @see #average()
         */
        @Override
        public int sum() {
            return ((_1 + _2) + (_3 + _4)) + _5;
        }

        /**
         * Returns the arithmetic mean of the elements as an {@link OptionalDouble}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * var tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5);
         * tuple.average().getAsDouble();   // returns 3.0
         * }</pre>
         *
         * @return an {@link OptionalDouble} containing the arithmetic mean
         * @see #sum()
         */
        @Override
        public OptionalDouble average() {
            return OptionalDouble.of(sum() / 5d);
        }

        /**
         * Returns the middle element in sorted order, converted to {@code double}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of((short) 5, (short) 4, (short) 3, (short) 2, (short) 1).median();   // returns 3.0
         * }</pre>
         *
         * @return the statistical median
         * @see #lowerMedian()
         */
        @Override
        public double median() {
            return IntegralMedian.of(_1, _2, _3, _4, _5);
        }

        /**
         * Returns the middle element in sorted order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of((short) 5, (short) 4, (short) 3, (short) 2, (short) 1).lowerMedian();   // returns 3
         * }</pre>
         *
         * @return the lower median
         * @see #median()
         */
        @Override
        public short lowerMedian() {
            return (short) IntegralMedian.of(_1, _2, _3, _4, _5);
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple5 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5);
         * assert tuple.reversed()._1 == tuple._5;
         * assert tuple.reversed()._5 == tuple._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_5, _4, _3, _2, _1)}
         */
        @Override
        public ShortTuple5 reversed() {
            return new ShortTuple5(_5, _4, _3, _2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple5 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5);
         * tuple.contains((short) 1);    // returns true
         * tuple.contains((short) 10);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final short value) {
            return (_1 == value) | (_2 == value) | (_3 == value) | (_4 == value) | (_5 == value);
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple5 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5);
         * ShortList seen = new ShortList();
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
        public <E extends Exception> void forEach(final Throwables.ShortConsumer<E> action) throws IllegalArgumentException, E {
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
         * ShortTuple.ShortTuple5 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5);
         * assert tuple.hashCode() == java.util.Arrays.hashCode(tuple.toArray());
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            return ((P5 + _5) + (P4 * _1 + P3 * _2)) + (P2 * _3 + 31 * _4);
        }

        /**
         * Tests whether {@code obj} is a {@code ShortTuple5} with equal elements in the same order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple5 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5);
         * var copy = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5);
         * tuple.equals(copy);              // returns true
         * tuple.equals(ShortTuple.of());   // returns false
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
            } else if (!(obj instanceof final ShortTuple5 other)) {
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
         * var tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5);
         * tuple.toString();   // returns "(1, 2, 3, 4, 5)"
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
        public short[] toArray() {
            return new short[] { _1, _2, _3, _4, _5 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public ShortList toList() {
            return ShortList.of(new short[] { _1, _2, _3, _4, _5 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public ShortStream stream() {
            return ShortStream.of(new short[] { _1, _2, _3, _4, _5 });
        }
    }

    /**
     * An immutable tuple of six {@code short} values.
     *
     * <p>The public final fields {@link #_1} through {@link #_6} hold the values in argument order.
     * Use {@link #forEach(Throwables.ShortConsumer) forEach} or {@link #stream()} to visit individual values.
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} operate on the whole tuple.</p>
     *
     * <pre>{@code
     * ShortTuple.ShortTuple6 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6);
     * assert tuple._1 == 1;
     * assert tuple.reversed()._1 == tuple._6;
     * }</pre>
     *
     * @see ShortTuple#of(short, short, short, short, short, short)
     */
    public static final class ShortTuple6 extends ShortTuple<ShortTuple6> {

        /** The first {@code short} value in this tuple. */
        public final short _1;
        /** The second {@code short} value in this tuple. */
        public final short _2;
        /** The third {@code short} value in this tuple. */
        public final short _3;
        /** The fourth {@code short} value in this tuple. */
        public final short _4;
        /** The fifth {@code short} value in this tuple. */
        public final short _5;
        /** The sixth {@code short} value in this tuple. */
        public final short _6;

        /**
         * Constructs a tuple with all elements set to {@code 0}.
         */
        ShortTuple6() {
            this((short) 0, (short) 0, (short) 0, (short) 0, (short) 0, (short) 0);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code short} value
         * @param _2 the second {@code short} value
         * @param _3 the third {@code short} value
         * @param _4 the fourth {@code short} value
         * @param _5 the fifth {@code short} value
         * @param _6 the sixth {@code short} value
         */
        ShortTuple6(final short _1, final short _2, final short _3, final short _4, final short _5, final short _6) {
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
         * ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6).arity();   // returns 6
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
         * ShortTuple.of((short) 6, (short) 5, (short) 4, (short) 3, (short) 2, (short) 1).min();   // returns 1
         * }</pre>
         *
         * @return the smallest element
         * @see #max()
         */
        @Override
        public short min() {
            return (short) Math.min(Math.min(Math.min(_1, _2), Math.min(_3, _4)), Math.min(_5, _6));
        }

        /**
         * Returns the largest element in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of((short) 6, (short) 5, (short) 4, (short) 3, (short) 2, (short) 1).max();   // returns 6
         * }</pre>
         *
         * @return the largest element
         * @see #min()
         */
        @Override
        public short max() {
            return (short) Math.max(Math.max(Math.max(_1, _2), Math.max(_3, _4)), Math.max(_5, _6));
        }

        /**
         * Returns the sum of the elements as an {@code int}.
         * The exact total always fits in an {@code int}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6).sum();   // returns 21
         * }</pre>
         *
         * @return the sum of the elements
         * @see #average()
         */
        @Override
        public int sum() {
            return ((_1 + _2) + (_3 + _4)) + (_5 + _6);
        }

        /**
         * Returns the arithmetic mean of the elements as an {@link OptionalDouble}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * var tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6);
         * tuple.average().getAsDouble();   // returns 3.5
         * }</pre>
         *
         * @return an {@link OptionalDouble} containing the arithmetic mean
         * @see #sum()
         */
        @Override
        public OptionalDouble average() {
            return OptionalDouble.of(sum() / 6d);
        }

        /**
         * Returns the arithmetic mean of the two middle elements in sorted order as a {@code double}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of((short) 6, (short) 5, (short) 4, (short) 3, (short) 2, (short) 1).median();   // returns 3.5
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
         * ShortTuple.of((short) 6, (short) 5, (short) 4, (short) 3, (short) 2, (short) 1).lowerMedian();   // returns 3
         * }</pre>
         *
         * @return the lower median
         * @see #median()
         */
        @Override
        public short lowerMedian() {
            return (short) IntegralMedian.lower(_1, _2, _3, _4, _5, _6);
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple6 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6);
         * assert tuple.reversed()._1 == tuple._6;
         * assert tuple.reversed()._6 == tuple._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_6, _5, _4, _3, _2, _1)}
         */
        @Override
        public ShortTuple6 reversed() {
            return new ShortTuple6(_6, _5, _4, _3, _2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple6 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6);
         * tuple.contains((short) 1);    // returns true
         * tuple.contains((short) 10);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final short value) {
            return (_1 == value) | (_2 == value) | (_3 == value) | (_4 == value) | (_5 == value) | (_6 == value);
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple6 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6);
         * ShortList seen = new ShortList();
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
        public <E extends Exception> void forEach(final Throwables.ShortConsumer<E> action) throws IllegalArgumentException, E {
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
         * ShortTuple.ShortTuple6 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6);
         * assert tuple.hashCode() == java.util.Arrays.hashCode(tuple.toArray());
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            return ((P6 + _6) + (P5 * _1 + P4 * _2)) + ((P3 * _3 + P2 * _4) + 31 * _5);
        }

        /**
         * Tests whether {@code obj} is a {@code ShortTuple6} with equal elements in the same order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple6 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6);
         * var copy = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6);
         * tuple.equals(copy);              // returns true
         * tuple.equals(ShortTuple.of());   // returns false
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
            } else if (!(obj instanceof final ShortTuple6 other)) {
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
         * var tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6);
         * tuple.toString();   // returns "(1, 2, 3, 4, 5, 6)"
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
        public short[] toArray() {
            return new short[] { _1, _2, _3, _4, _5, _6 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public ShortList toList() {
            return ShortList.of(new short[] { _1, _2, _3, _4, _5, _6 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public ShortStream stream() {
            return ShortStream.of(new short[] { _1, _2, _3, _4, _5, _6 });
        }
    }

    /**
     * An immutable tuple of seven {@code short} values.
     *
     * <p>The public final fields {@link #_1} through {@link #_7} hold the values in argument order.
     * Use {@link #forEach(Throwables.ShortConsumer) forEach} or {@link #stream()} to visit individual values.
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} operate on the whole tuple.</p>
     *
     * <pre>{@code
     * ShortTuple.ShortTuple7 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7);
     * assert tuple._1 == 1;
     * assert tuple.reversed()._1 == tuple._7;
     * }</pre>
     *
     * @see ShortTuple#of(short, short, short, short, short, short, short)
     */
    public static final class ShortTuple7 extends ShortTuple<ShortTuple7> {

        /** The first {@code short} value in this tuple. */
        public final short _1;
        /** The second {@code short} value in this tuple. */
        public final short _2;
        /** The third {@code short} value in this tuple. */
        public final short _3;
        /** The fourth {@code short} value in this tuple. */
        public final short _4;
        /** The fifth {@code short} value in this tuple. */
        public final short _5;
        /** The sixth {@code short} value in this tuple. */
        public final short _6;
        /** The seventh {@code short} value in this tuple. */
        public final short _7;

        /**
         * Constructs a tuple with all elements set to {@code 0}.
         */
        ShortTuple7() {
            this((short) 0, (short) 0, (short) 0, (short) 0, (short) 0, (short) 0, (short) 0);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code short} value
         * @param _2 the second {@code short} value
         * @param _3 the third {@code short} value
         * @param _4 the fourth {@code short} value
         * @param _5 the fifth {@code short} value
         * @param _6 the sixth {@code short} value
         * @param _7 the seventh {@code short} value
         */
        ShortTuple7(final short _1, final short _2, final short _3, final short _4, final short _5, final short _6, final short _7) {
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
         * ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7).arity();   // returns 7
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
         * ShortTuple.of((short) 7, (short) 6, (short) 5, (short) 4, (short) 3, (short) 2, (short) 1).min();   // returns 1
         * }</pre>
         *
         * @return the smallest element
         * @see #max()
         */
        @Override
        public short min() {
            return (short) Math.min(Math.min(Math.min(_1, _2), Math.min(_3, _4)), Math.min(Math.min(_5, _6), _7));
        }

        /**
         * Returns the largest element in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of((short) 7, (short) 6, (short) 5, (short) 4, (short) 3, (short) 2, (short) 1).max();   // returns 7
         * }</pre>
         *
         * @return the largest element
         * @see #min()
         */
        @Override
        public short max() {
            return (short) Math.max(Math.max(Math.max(_1, _2), Math.max(_3, _4)), Math.max(Math.max(_5, _6), _7));
        }

        /**
         * Returns the sum of the elements as an {@code int}.
         * The exact total always fits in an {@code int}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7).sum();   // returns 28
         * }</pre>
         *
         * @return the sum of the elements
         * @see #average()
         */
        @Override
        public int sum() {
            return ((_1 + _2) + (_3 + _4)) + ((_5 + _6) + _7);
        }

        /**
         * Returns the arithmetic mean of the elements as an {@link OptionalDouble}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * var tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7);
         * tuple.average().getAsDouble();   // returns 4.0
         * }</pre>
         *
         * @return an {@link OptionalDouble} containing the arithmetic mean
         * @see #sum()
         */
        @Override
        public OptionalDouble average() {
            return OptionalDouble.of(sum() / 7d);
        }

        /**
         * Returns the middle element in sorted order, converted to {@code double}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of((short) 7, (short) 6, (short) 5, (short) 4, (short) 3, (short) 2, (short) 1).median();   // returns 4.0
         * }</pre>
         *
         * @return the statistical median
         * @see #lowerMedian()
         */
        @Override
        public double median() {
            return IntegralMedian.of(_1, _2, _3, _4, _5, _6, _7);
        }

        /**
         * Returns the middle element in sorted order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of((short) 7, (short) 6, (short) 5, (short) 4, (short) 3, (short) 2, (short) 1).lowerMedian();   // returns 4
         * }</pre>
         *
         * @return the lower median
         * @see #median()
         */
        @Override
        public short lowerMedian() {
            return (short) IntegralMedian.of(_1, _2, _3, _4, _5, _6, _7);
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple7 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7);
         * assert tuple.reversed()._1 == tuple._7;
         * assert tuple.reversed()._7 == tuple._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_7, _6, _5, _4, _3, _2, _1)}
         */
        @Override
        public ShortTuple7 reversed() {
            return new ShortTuple7(_7, _6, _5, _4, _3, _2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple7 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7);
         * tuple.contains((short) 1);    // returns true
         * tuple.contains((short) 10);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final short value) {
            return (_1 == value) | (_2 == value) | (_3 == value) | (_4 == value) | (_5 == value) | (_6 == value) | (_7 == value);
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple7 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7);
         * ShortList seen = new ShortList();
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
        public <E extends Exception> void forEach(final Throwables.ShortConsumer<E> action) throws IllegalArgumentException, E {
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
         * ShortTuple.ShortTuple7 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7);
         * assert tuple.hashCode() == java.util.Arrays.hashCode(tuple.toArray());
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            return ((P7 + _7) + (P6 * _1 + P5 * _2)) + ((P4 * _3 + P3 * _4) + (P2 * _5 + 31 * _6));
        }

        /**
         * Tests whether {@code obj} is a {@code ShortTuple7} with equal elements in the same order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple7 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7);
         * var copy = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7);
         * tuple.equals(copy);              // returns true
         * tuple.equals(ShortTuple.of());   // returns false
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
            } else if (!(obj instanceof final ShortTuple7 other)) {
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
         * var tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7);
         * tuple.toString();   // returns "(1, 2, 3, 4, 5, 6, 7)"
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
        public short[] toArray() {
            return new short[] { _1, _2, _3, _4, _5, _6, _7 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public ShortList toList() {
            return ShortList.of(new short[] { _1, _2, _3, _4, _5, _6, _7 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public ShortStream stream() {
            return ShortStream.of(new short[] { _1, _2, _3, _4, _5, _6, _7 });
        }
    }

    /**
     * An immutable tuple of eight {@code short} values.
     *
     * <p>The public final fields {@link #_1} through {@link #_8} hold the values in argument order.
     * Use {@link #forEach(Throwables.ShortConsumer) forEach} or {@link #stream()} to visit individual values.
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} operate on the whole tuple.</p>
     *
     * <pre>{@code
     * ShortTuple.ShortTuple8 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8);
     * assert tuple._1 == 1;
     * assert tuple.reversed()._1 == tuple._8;
     * }</pre>
     *
     * @see ShortTuple#of(short, short, short, short, short, short, short, short)
     * @deprecated Prefer a record or class with named components for eight {@code short} values.
     */
    @Deprecated
    public static final class ShortTuple8 extends ShortTuple<ShortTuple8> {

        /** The first {@code short} value in this tuple. */
        public final short _1;
        /** The second {@code short} value in this tuple. */
        public final short _2;
        /** The third {@code short} value in this tuple. */
        public final short _3;
        /** The fourth {@code short} value in this tuple. */
        public final short _4;
        /** The fifth {@code short} value in this tuple. */
        public final short _5;
        /** The sixth {@code short} value in this tuple. */
        public final short _6;
        /** The seventh {@code short} value in this tuple. */
        public final short _7;
        /** The eighth {@code short} value in this tuple. */
        public final short _8;

        /**
         * Constructs a tuple with all elements set to {@code 0}.
         */
        ShortTuple8() {
            this((short) 0, (short) 0, (short) 0, (short) 0, (short) 0, (short) 0, (short) 0, (short) 0);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code short} value
         * @param _2 the second {@code short} value
         * @param _3 the third {@code short} value
         * @param _4 the fourth {@code short} value
         * @param _5 the fifth {@code short} value
         * @param _6 the sixth {@code short} value
         * @param _7 the seventh {@code short} value
         * @param _8 the eighth {@code short} value
         */
        ShortTuple8(final short _1, final short _2, final short _3, final short _4, final short _5, final short _6, final short _7, final short _8) {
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
         * ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8).arity();   // returns 8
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
         * ShortTuple.of((short) 8, (short) 7, (short) 6, (short) 5, (short) 4, (short) 3, (short) 2, (short) 1).min();   // returns 1
         * }</pre>
         *
         * @return the smallest element
         * @see #max()
         */
        @Override
        public short min() {
            return (short) Math.min(Math.min(Math.min(_1, _2), Math.min(_3, _4)), Math.min(Math.min(_5, _6), Math.min(_7, _8)));
        }

        /**
         * Returns the largest element in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of((short) 8, (short) 7, (short) 6, (short) 5, (short) 4, (short) 3, (short) 2, (short) 1).max();   // returns 8
         * }</pre>
         *
         * @return the largest element
         * @see #min()
         */
        @Override
        public short max() {
            return (short) Math.max(Math.max(Math.max(_1, _2), Math.max(_3, _4)), Math.max(Math.max(_5, _6), Math.max(_7, _8)));
        }

        /**
         * Returns the sum of the elements as an {@code int}.
         * The exact total always fits in an {@code int}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8).sum();   // returns 36
         * }</pre>
         *
         * @return the sum of the elements
         * @see #average()
         */
        @Override
        public int sum() {
            return ((_1 + _2) + (_3 + _4)) + ((_5 + _6) + (_7 + _8));
        }

        /**
         * Returns the arithmetic mean of the elements as an {@link OptionalDouble}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * var tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8);
         * tuple.average().getAsDouble();   // returns 4.5
         * }</pre>
         *
         * @return an {@link OptionalDouble} containing the arithmetic mean
         * @see #sum()
         */
        @Override
        public OptionalDouble average() {
            return OptionalDouble.of(sum() * 0.125d);
        }

        /**
         * Returns the arithmetic mean of the two middle elements in sorted order as a {@code double}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of((short) 8, (short) 7, (short) 6, (short) 5, (short) 4, (short) 3, (short) 2, (short) 1).median();   // returns 4.5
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
         * ShortTuple.of((short) 8, (short) 7, (short) 6, (short) 5, (short) 4, (short) 3, (short) 2, (short) 1).lowerMedian();   // returns 4
         * }</pre>
         *
         * @return the lower median
         * @see #median()
         */
        @Override
        public short lowerMedian() {
            return (short) IntegralMedian.lower(_1, _2, _3, _4, _5, _6, _7, _8);
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple8 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8);
         * assert tuple.reversed()._1 == tuple._8;
         * assert tuple.reversed()._8 == tuple._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_8, _7, _6, _5, _4, _3, _2, _1)}
         */
        @Override
        public ShortTuple8 reversed() {
            return new ShortTuple8(_8, _7, _6, _5, _4, _3, _2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple8 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8);
         * tuple.contains((short) 1);    // returns true
         * tuple.contains((short) 10);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final short value) {
            return (_1 == value) | (_2 == value) | (_3 == value) | (_4 == value) | (_5 == value) | (_6 == value) | (_7 == value) | (_8 == value);
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple8 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8);
         * ShortList seen = new ShortList();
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
        public <E extends Exception> void forEach(final Throwables.ShortConsumer<E> action) throws IllegalArgumentException, E {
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
         * ShortTuple.ShortTuple8 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8);
         * assert tuple.hashCode() == java.util.Arrays.hashCode(tuple.toArray());
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            return (((P8 + _8) + (P7 * _1 + P6 * _2)) + (P5 * _3 + P4 * _4)) + ((P3 * _5 + P2 * _6) + 31 * _7);
        }

        /**
         * Tests whether {@code obj} is a {@code ShortTuple8} with equal elements in the same order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple8 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8);
         * var copy = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8);
         * tuple.equals(copy);              // returns true
         * tuple.equals(ShortTuple.of());   // returns false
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
            } else if (!(obj instanceof final ShortTuple8 other)) {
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
         * var tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8);
         * tuple.toString();   // returns "(1, 2, 3, 4, 5, 6, 7, 8)"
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
        public short[] toArray() {
            return new short[] { _1, _2, _3, _4, _5, _6, _7, _8 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public ShortList toList() {
            return ShortList.of(new short[] { _1, _2, _3, _4, _5, _6, _7, _8 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public ShortStream stream() {
            return ShortStream.of(new short[] { _1, _2, _3, _4, _5, _6, _7, _8 });
        }
    }

    /**
     * An immutable tuple of nine {@code short} values.
     *
     * <p>The public final fields {@link #_1} through {@link #_9} hold the values in argument order.
     * Use {@link #forEach(Throwables.ShortConsumer) forEach} or {@link #stream()} to visit individual values.
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} operate on the whole tuple.</p>
     *
     * <pre>{@code
     * ShortTuple.ShortTuple9 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8, (short) 9);
     * assert tuple._1 == 1;
     * assert tuple.reversed()._1 == tuple._9;
     * }</pre>
     *
     * @see ShortTuple#of(short, short, short, short, short, short, short, short, short)
     * @deprecated Prefer a record or class with named components for nine {@code short} values.
     */
    @Deprecated
    public static final class ShortTuple9 extends ShortTuple<ShortTuple9> {

        /** The first {@code short} value in this tuple. */
        public final short _1;
        /** The second {@code short} value in this tuple. */
        public final short _2;
        /** The third {@code short} value in this tuple. */
        public final short _3;
        /** The fourth {@code short} value in this tuple. */
        public final short _4;
        /** The fifth {@code short} value in this tuple. */
        public final short _5;
        /** The sixth {@code short} value in this tuple. */
        public final short _6;
        /** The seventh {@code short} value in this tuple. */
        public final short _7;
        /** The eighth {@code short} value in this tuple. */
        public final short _8;
        /** The ninth {@code short} value in this tuple. */
        public final short _9;

        /**
         * Constructs a tuple with all elements set to {@code 0}.
         */
        ShortTuple9() {
            this((short) 0, (short) 0, (short) 0, (short) 0, (short) 0, (short) 0, (short) 0, (short) 0, (short) 0);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code short} value
         * @param _2 the second {@code short} value
         * @param _3 the third {@code short} value
         * @param _4 the fourth {@code short} value
         * @param _5 the fifth {@code short} value
         * @param _6 the sixth {@code short} value
         * @param _7 the seventh {@code short} value
         * @param _8 the eighth {@code short} value
         * @param _9 the ninth {@code short} value
         */
        ShortTuple9(final short _1, final short _2, final short _3, final short _4, final short _5, final short _6, final short _7, final short _8,
                final short _9) {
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
         * ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8, (short) 9).arity();   // returns 9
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
         * ShortTuple.of((short) 9, (short) 8, (short) 7, (short) 6, (short) 5, (short) 4, (short) 3, (short) 2, (short) 1).min();   // returns 1
         * }</pre>
         *
         * @return the smallest element
         * @see #max()
         */
        @Override
        public short min() {
            return (short) Math.min(Math.min(Math.min(Math.min(_1, _2), Math.min(_3, _4)), Math.min(Math.min(_5, _6), Math.min(_7, _8))), _9);
        }

        /**
         * Returns the largest element in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of((short) 9, (short) 8, (short) 7, (short) 6, (short) 5, (short) 4, (short) 3, (short) 2, (short) 1).max();   // returns 9
         * }</pre>
         *
         * @return the largest element
         * @see #min()
         */
        @Override
        public short max() {
            return (short) Math.max(Math.max(Math.max(Math.max(_1, _2), Math.max(_3, _4)), Math.max(Math.max(_5, _6), Math.max(_7, _8))), _9);
        }

        /**
         * Returns the sum of the elements as an {@code int}.
         * The exact total always fits in an {@code int}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8, (short) 9).sum();   // returns 45
         * }</pre>
         *
         * @return the sum of the elements
         * @see #average()
         */
        @Override
        public int sum() {
            return (((_1 + _2) + (_3 + _4)) + ((_5 + _6) + (_7 + _8))) + _9;
        }

        /**
         * Returns the arithmetic mean of the elements as an {@link OptionalDouble}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * var tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8, (short) 9);
         * tuple.average().getAsDouble();   // returns 5.0
         * }</pre>
         *
         * @return an {@link OptionalDouble} containing the arithmetic mean
         * @see #sum()
         */
        @Override
        public OptionalDouble average() {
            return OptionalDouble.of(sum() / 9d);
        }

        /**
         * Returns the middle element in sorted order, converted to {@code double}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of((short) 9, (short) 8, (short) 7, (short) 6, (short) 5, (short) 4, (short) 3, (short) 2, (short) 1).median();   // returns 5.0
         * }</pre>
         *
         * @return the statistical median
         * @see #lowerMedian()
         */
        @Override
        public double median() {
            return IntegralMedian.of(_1, _2, _3, _4, _5, _6, _7, _8, _9);
        }

        /**
         * Returns the middle element in sorted order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of((short) 9, (short) 8, (short) 7, (short) 6, (short) 5, (short) 4, (short) 3, (short) 2, (short) 1).lowerMedian();   // returns 5
         * }</pre>
         *
         * @return the lower median
         * @see #median()
         */
        @Override
        public short lowerMedian() {
            return (short) IntegralMedian.of(_1, _2, _3, _4, _5, _6, _7, _8, _9);
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple9 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8, (short) 9);
         * assert tuple.reversed()._1 == tuple._9;
         * assert tuple.reversed()._9 == tuple._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_9, _8, _7, _6, _5, _4, _3, _2, _1)}
         */
        @Override
        public ShortTuple9 reversed() {
            return new ShortTuple9(_9, _8, _7, _6, _5, _4, _3, _2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple9 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8, (short) 9);
         * tuple.contains((short) 1);    // returns true
         * tuple.contains((short) 10);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final short value) {
            return (_1 == value) | (_2 == value) | (_3 == value) | (_4 == value) | (_5 == value) | (_6 == value) | (_7 == value) | (_8 == value)
                    | (_9 == value);
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple9 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8, (short) 9);
         * ShortList seen = new ShortList();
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
        public <E extends Exception> void forEach(final Throwables.ShortConsumer<E> action) throws IllegalArgumentException, E {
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
         * ShortTuple.ShortTuple9 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8, (short) 9);
         * assert tuple.hashCode() == java.util.Arrays.hashCode(tuple.toArray());
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            return (((P9 + _9) + (P8 * _1 + P7 * _2)) + (P6 * _3 + P5 * _4)) + ((P4 * _5 + P3 * _6) + (P2 * _7 + 31 * _8));
        }

        /**
         * Tests whether {@code obj} is a {@code ShortTuple9} with equal elements in the same order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple9 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8, (short) 9);
         * var copy = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8, (short) 9);
         * tuple.equals(copy);              // returns true
         * tuple.equals(ShortTuple.of());   // returns false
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
            } else if (!(obj instanceof final ShortTuple9 other)) {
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
         * var tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8, (short) 9);
         * tuple.toString();   // returns "(1, 2, 3, 4, 5, 6, 7, 8, 9)"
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
        public short[] toArray() {
            return new short[] { _1, _2, _3, _4, _5, _6, _7, _8, _9 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public ShortList toList() {
            return ShortList.of(new short[] { _1, _2, _3, _4, _5, _6, _7, _8, _9 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public ShortStream stream() {
            return ShortStream.of(new short[] { _1, _2, _3, _4, _5, _6, _7, _8, _9 });
        }
    }

}
