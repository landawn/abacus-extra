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
import com.landawn.abacus.util.IntTuple.IntTuple0;
import com.landawn.abacus.util.IntTuple.IntTuple1;
import com.landawn.abacus.util.IntTuple.IntTuple2;
import com.landawn.abacus.util.IntTuple.IntTuple3;
import com.landawn.abacus.util.IntTuple.IntTuple4;
import com.landawn.abacus.util.IntTuple.IntTuple5;
import com.landawn.abacus.util.IntTuple.IntTuple6;
import com.landawn.abacus.util.IntTuple.IntTuple7;
import com.landawn.abacus.util.IntTuple.IntTuple8;
import com.landawn.abacus.util.IntTuple.IntTuple9;
import com.landawn.abacus.util.stream.IntStream;
import com.landawn.abacus.util.u.Optional;
import com.landawn.abacus.util.u.OptionalDouble;

/**
 * The sealed base class for immutable tuples of zero to nine {@code int} values.
 *
 * <p>Use {@link #of()} for the shared empty tuple or pass individual values to the matching
 * {@code of(...)} overload. Each nested class has a fixed {@link #arity() arity} and stores
 * its values in public final fields named {@code _1}, {@code _2}, and so on, in argument order.</p>
 *
 * <pre>{@code
 * IntTuple.IntTuple2 pair = IntTuple.of(Integer.MAX_VALUE, 1);
 * assert pair.sumToLong() == 2_147_483_648L;
 * assert pair.average().getAsDouble() == 1_073_741_824.0;
 * }</pre>
 *
 * <p>The array factory {@link #from(int[])} is deprecated. The eight- and nine-argument
 * {@code of(...)} factories and their result types, {@link IntTuple8} and {@link IntTuple9}, are also deprecated.
 * For eight or nine values, prefer a record or class with named components.</p>
 *
 * <h2>Working with tuples</h2>
 * <p>Use {@link #contains(int)} to test membership and {@link #reversed()} to reverse the order.
 * {@link #forEach(Throwables.IntConsumer) forEach} and {@link #stream()} preserve element order.
 * {@link #toArray()} and {@link #toList()} return independent copies.</p>
 *
 * <p>{@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
 * {@link #filter(Throwables.Predicate) filter} pass the whole tuple to the callback exactly once,
 * even when the tuple is empty. {@link IntTuple2} and {@link IntTuple3} also offer overloads
 * that pass the values as separate primitive arguments. {@link #toOptional()} always returns
 * a present optional, including for an empty tuple.</p>
 *
 * <h2>Numeric behavior</h2>
 * <p>Signed {@code int} values range from {@link Integer#MIN_VALUE} to {@link Integer#MAX_VALUE}.
 * {@link #sum()} returns an {@code int} and throws {@link ArithmeticException} only if the
 * final total falls outside the {@code int} range. {@link #sumToLong()} always returns the exact total.
 * {@link #average()} returns the arithmetic mean as an {@link OptionalDouble}.</p>
 *
 * <p>{@link #min()} and {@link #max()} return the smallest and largest values as {@code int}.
 * {@link #lowerMedian()} returns an {@code int} and {@link #median()} returns a {@code double}.
 * Both use the middle element in sorted order when the number of values is odd. When it is even,
 * {@code lowerMedian()} selects the lower middle value and {@code median()} averages the two middle values.</p>
 *
 * <p>For the {@link IntTuple0 empty tuple}, {@link #sum()} returns {@code 0},
 * {@link #sumToLong()} returns {@code 0L}, and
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
 * @see LongTuple
 * @see FloatTuple
 * @see DoubleTuple
 */
@SuppressWarnings("java:S116")
@com.landawn.abacus.annotation.Immutable
public abstract sealed class IntTuple<TP extends IntTuple<TP>> extends PrimitiveTuple<TP>
        permits IntTuple0, IntTuple1, IntTuple2, IntTuple3, IntTuple4, IntTuple5, IntTuple6, IntTuple7, IntTuple8, IntTuple9 {

    private static final int P1 = 31;
    private static final int P2 = P1 * 31;
    private static final int P3 = P2 * 31;
    private static final int P4 = P3 * 31;
    private static final int P5 = P4 * 31;
    private static final int P6 = P5 * 31;
    private static final int P7 = P6 * 31;

    /**
     * Initializes the base class of the nested {@code int} tuple types.
     */
    IntTuple() {
    }

    /**
     * Returns the shared empty {@code int} tuple.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * IntTuple.IntTuple0 empty = IntTuple.of();
     * empty.arity();   // returns 0
     * }</pre>
     *
     * @return the shared tuple of arity zero
     */
    public static IntTuple0 of() {
        return IntTuple0.EMPTY;
    }

    /**
     * Creates a new {@link IntTuple1} containing one {@code int} value.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * IntTuple.IntTuple1 single = IntTuple.of(1);
     * assert single._1 == 1;
     * }</pre>
     *
     * @param _1 the only {@code int} value
     * @return a new tuple containing the specified value
     */
    public static IntTuple1 of(final int _1) {
        return new IntTuple1(_1);
    }

    /**
     * Creates a new {@link IntTuple2} containing two {@code int} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * IntTuple.IntTuple2 pair = IntTuple.of(1, 2);
     * assert pair._1 == 1;
     * assert pair._2 == 2;
     * }</pre>
     *
     * @param _1 the first {@code int} value
     * @param _2 the second {@code int} value
     * @return a new tuple containing the specified values
     */
    public static IntTuple2 of(final int _1, final int _2) {
        return new IntTuple2(_1, _2);
    }

    /**
     * Creates a new {@link IntTuple3} containing three {@code int} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * IntTuple.IntTuple3 triple = IntTuple.of(1, 2, 3);
     * assert triple._1 == 1;
     * assert triple._3 == 3;
     * }</pre>
     *
     * @param _1 the first {@code int} value
     * @param _2 the second {@code int} value
     * @param _3 the third {@code int} value
     * @return a new tuple containing the specified values
     */
    public static IntTuple3 of(final int _1, final int _2, final int _3) {
        return new IntTuple3(_1, _2, _3);
    }

    /**
     * Creates a new {@link IntTuple4} containing four {@code int} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * IntTuple.IntTuple4 tuple = IntTuple.of(1, 2, 3, 4);
     * assert tuple._1 == 1;
     * assert tuple._4 == 4;
     * }</pre>
     *
     * @param _1 the first {@code int} value
     * @param _2 the second {@code int} value
     * @param _3 the third {@code int} value
     * @param _4 the fourth {@code int} value
     * @return a new tuple containing the specified values
     */
    public static IntTuple4 of(final int _1, final int _2, final int _3, final int _4) {
        return new IntTuple4(_1, _2, _3, _4);
    }

    /**
     * Creates a new {@link IntTuple5} containing five {@code int} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * IntTuple.IntTuple5 tuple = IntTuple.of(1, 2, 3, 4, 5);
     * assert tuple._1 == 1;
     * assert tuple._5 == 5;
     * }</pre>
     *
     * @param _1 the first {@code int} value
     * @param _2 the second {@code int} value
     * @param _3 the third {@code int} value
     * @param _4 the fourth {@code int} value
     * @param _5 the fifth {@code int} value
     * @return a new tuple containing the specified values
     */
    public static IntTuple5 of(final int _1, final int _2, final int _3, final int _4, final int _5) {
        return new IntTuple5(_1, _2, _3, _4, _5);
    }

    /**
     * Creates a new {@link IntTuple6} containing six {@code int} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * IntTuple.IntTuple6 tuple = IntTuple.of(1, 2, 3, 4, 5, 6);
     * assert tuple._1 == 1;
     * assert tuple._6 == 6;
     * }</pre>
     *
     * @param _1 the first {@code int} value
     * @param _2 the second {@code int} value
     * @param _3 the third {@code int} value
     * @param _4 the fourth {@code int} value
     * @param _5 the fifth {@code int} value
     * @param _6 the sixth {@code int} value
     * @return a new tuple containing the specified values
     */
    public static IntTuple6 of(final int _1, final int _2, final int _3, final int _4, final int _5, final int _6) {
        return new IntTuple6(_1, _2, _3, _4, _5, _6);
    }

    /**
     * Creates a new {@link IntTuple7} containing seven {@code int} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * IntTuple.IntTuple7 tuple = IntTuple.of(1, 2, 3, 4, 5, 6, 7);
     * assert tuple._1 == 1;
     * assert tuple._7 == 7;
     * }</pre>
     *
     * @param _1 the first {@code int} value
     * @param _2 the second {@code int} value
     * @param _3 the third {@code int} value
     * @param _4 the fourth {@code int} value
     * @param _5 the fifth {@code int} value
     * @param _6 the sixth {@code int} value
     * @param _7 the seventh {@code int} value
     * @return a new tuple containing the specified values
     */
    public static IntTuple7 of(final int _1, final int _2, final int _3, final int _4, final int _5, final int _6, final int _7) {
        return new IntTuple7(_1, _2, _3, _4, _5, _6, _7);
    }

    /**
     * Creates a new {@link IntTuple8} containing eight {@code int} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * IntTuple.IntTuple8 tuple = IntTuple.of(1, 2, 3, 4, 5, 6, 7, 8);
     * assert tuple._1 == 1;
     * assert tuple._8 == 8;
     * }</pre>
     *
     * @param _1 the first {@code int} value
     * @param _2 the second {@code int} value
     * @param _3 the third {@code int} value
     * @param _4 the fourth {@code int} value
     * @param _5 the fifth {@code int} value
     * @param _6 the sixth {@code int} value
     * @param _7 the seventh {@code int} value
     * @param _8 the eighth {@code int} value
     * @return a new tuple containing the specified values
     * @deprecated Prefer a record or class with named components for eight {@code int} values.
     */
    @Deprecated
    public static IntTuple8 of(final int _1, final int _2, final int _3, final int _4, final int _5, final int _6, final int _7, final int _8) {
        return new IntTuple8(_1, _2, _3, _4, _5, _6, _7, _8);
    }

    /**
     * Creates a new {@link IntTuple9} containing nine {@code int} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * IntTuple.IntTuple9 tuple = IntTuple.of(1, 2, 3, 4, 5, 6, 7, 8, 9);
     * assert tuple._1 == 1;
     * assert tuple._9 == 9;
     * }</pre>
     *
     * @param _1 the first {@code int} value
     * @param _2 the second {@code int} value
     * @param _3 the third {@code int} value
     * @param _4 the fourth {@code int} value
     * @param _5 the fifth {@code int} value
     * @param _6 the sixth {@code int} value
     * @param _7 the seventh {@code int} value
     * @param _8 the eighth {@code int} value
     * @param _9 the ninth {@code int} value
     * @return a new tuple containing the specified values
     * @deprecated Prefer a record or class with named components for nine {@code int} values.
     */
    @Deprecated
    public static IntTuple9 of(final int _1, final int _2, final int _3, final int _4, final int _5, final int _6, final int _7, final int _8, final int _9) {
        return new IntTuple9(_1, _2, _3, _4, _5, _6, _7, _8, _9);
    }

    /**
     * Copies up to nine values into a tuple whose arity is determined by the array length.
     * A {@code null} or empty array yields the shared empty tuple. Subsequent changes to the
     * array leave the tuple unchanged.
     *
     * <p>Because the arity depends on the array length at runtime, this method returns
     * {@code IntTuple<?>}. Use pattern matching to narrow the concrete subtype, or call an
     * {@code of(...)} overload when the arity is known.</p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * int[] values = {1, 2};
     * IntTuple<?> tuple = IntTuple.from(values);
     * if (tuple instanceof IntTuple.IntTuple2 pair) {
     *     assert pair._1 == values[0] && pair._2 == values[1];
     * }
     * IntTuple.from(null).arity();   // returns 0
     * IntTuple.from(new int[10]);   // throws IllegalArgumentException
     * }</pre>
     *
     * @param values the values in array order, or {@code null} for an empty tuple
     * @return the tuple of the corresponding arity
     * @throws IllegalArgumentException if the array has more than nine elements
     * @deprecated Prefer the {@code of(...)} overloads when the arity is known.
     * @see #of()
     * @see #of(int)
     */
    @Deprecated
    public static IntTuple<?> from(final int[] values) throws IllegalArgumentException {
        if (values == null || values.length == 0) {
            return IntTuple0.EMPTY;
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

    private static IntTuple<?> throwTooManyElements(final int length) {
        throw new IllegalArgumentException("Too many elements (" + length + "). Maximum: 9");
    }

    /**
     * Returns the smallest element in this tuple.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * IntTuple.of(3, 1, 2).min();   // returns 1
     * IntTuple.of().min();          // throws NoSuchElementException
     * }</pre>
     *
     * @return the smallest element
     * @throws NoSuchElementException if this tuple is empty
     * @see #max()
     * @see #median()
     * @see #lowerMedian()
     */
    public abstract int min() throws NoSuchElementException;

    /**
     * Returns the largest element in this tuple.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * IntTuple.of(3, 1, 2).max();   // returns 3
     * IntTuple.of().max();          // throws NoSuchElementException
     * }</pre>
     *
     * @return the largest element
     * @throws NoSuchElementException if this tuple is empty
     * @see #min()
     * @see #median()
     * @see #lowerMedian()
     */
    public abstract int max() throws NoSuchElementException;

    /**
     * Returns the sum of the elements as an {@code int}.
     * Only the final total must fit in an {@code int}. Intermediate sums may exceed that range
     * when later values cancel them. Use {@link #sumToLong()} for the exact total.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * IntTuple.of(1, 2, 3).sum();                    // returns 6
     * IntTuple.of().sum();                           // returns 0
     * IntTuple.of(Integer.MAX_VALUE, 1, -1).sum();   // returns Integer.MAX_VALUE
     * IntTuple.of(Integer.MAX_VALUE, 1).sum();       // throws ArithmeticException
     * }</pre>
     *
     * @return the sum, or {@code 0} if this tuple is empty
     * @throws ArithmeticException if the final sum does not fit in an {@code int}
     * @see #sumToLong()
     * @see #average()
     * @see LongTuple#sum()
     */
    public abstract int sum() throws ArithmeticException;

    /**
     * Returns the exact total as a {@code long}. The sum of at most nine {@code int}
     * values always fits, even when {@link #sum()} would throw.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * IntTuple.of(Integer.MAX_VALUE, 1).sumToLong();   // returns 2147483648L
     * IntTuple.of().sumToLong();                       // returns 0L
     * }</pre>
     *
     * @return the exact total, or {@code 0L} if this tuple is empty
     * @see #sum()
     * @see #average()
     * @see ImmutableIntArray#sumToLong()
     */
    public abstract long sumToLong();

    /**
     * Returns the arithmetic mean of the elements as an {@link OptionalDouble}.
     * The exact sum is divided by the arity in {@code double} precision.
     * The sum from {@link #sumToLong()} fits exactly in a {@code double} even when
     * {@link #sum()} would overflow. Only the division can introduce rounding.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * IntTuple.of(1, 2).average().getAsDouble();                                   // returns 1.5
     * IntTuple.of().average().isEmpty();                                           // returns true
     * IntTuple.of(Integer.MAX_VALUE, Integer.MAX_VALUE).average().getAsDouble();   // returns 2147483647.0
     * }</pre>
     *
     * @return the arithmetic mean, or {@link OptionalDouble#empty()} if this tuple is empty
     * @see #sum()
     * @see #sumToLong()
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
     * IntTuple.of(3, 1, 2).median();      // returns 2.0
     * IntTuple.of(4, 1, 3, 2).median();   // returns 2.5
     * IntTuple.of().median();             // throws NoSuchElementException
     * }</pre>
     *
     * @return the statistical median
     * @throws NoSuchElementException if this tuple is empty
     * @see #lowerMedian()
     * @see #average()
     * @see #min()
     * @see #max()
     * @see N#median(int...)
     */
    public abstract double median() throws NoSuchElementException;

    /**
     * Returns the lower median as an {@code int}.
     * For odd arities, the result is the middle element in sorted order. For even arities,
     * the result is the lower of the two middle elements. Use {@link #median()} for their mean.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * IntTuple.of(3, 1, 2).lowerMedian();      // returns 2
     * IntTuple.of(4, 1, 3, 2).lowerMedian();   // returns 2
     * IntTuple.of().lowerMedian();             // throws NoSuchElementException
     * }</pre>
     *
     * @return the lower median
     * @throws NoSuchElementException if this tuple is empty
     * @see #median()
     * @see #min()
     * @see #max()
     * @see N#lowerMedian(int...)
     */
    public abstract int lowerMedian() throws NoSuchElementException;

    /**
     * Returns a tuple of the same type and arity with the elements in reverse order.
     * Empty and single-element tuples return themselves. Larger tuples return a new instance.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * IntTuple.IntTuple2 pair = IntTuple.of(1, 2);
     * pair.reversed().equals(IntTuple.of(2, 1));   // returns true
     * pair.reversed().reversed().equals(pair);     // returns true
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
     * IntTuple.IntTuple2 pair = IntTuple.of(1, 2);
     * pair.contains(1);            // returns true
     * pair.contains(10);           // returns false
     * IntTuple.of().contains(1);   // returns false
     * }</pre>
     *
     * @param value the value to search for
     * @return {@code true} if an element equals {@code value}, otherwise {@code false}
     */
    public abstract boolean contains(int value);

    /**
     * Returns a new array of length {@link #arity()} in tuple order. Changing the array
     * leaves this tuple unchanged.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * IntTuple.IntTuple2 pair = IntTuple.of(1, 2);
     * int[] values = pair.toArray();
     * values[0] = 2;
     * assert pair._1 == 1;
     * }</pre>
     *
     * @return a new array containing the elements in tuple order
     * @see #toList()
     * @see #stream()
     */
    public abstract int[] toArray();

    /**
     * Returns a new mutable {@link IntList} in tuple order. Changing the list leaves
     * this tuple and any previously returned lists unchanged.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * IntTuple.IntTuple2 pair = IntTuple.of(1, 2);
     * IntList values = pair.toList();
     * values.add(3);   // adds a third element to the list
     * assert values.size() == 3 && pair.arity() == 2;
     * }</pre>
     *
     * @return a new mutable list containing the elements in tuple order
     * @see #toArray()
     * @see #stream()
     */
    public IntList toList() {
        return IntList.of(toArray());
    }

    /**
     * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
     * If the action throws, the exception propagates immediately and iteration stops.
     * An empty tuple checks for a {@code null} action but never invokes it.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * IntTuple.IntTuple2 pair = IntTuple.of(1, 2);
     * IntList seen = new IntList();
     * pair.forEach(seen::add);       // visits the elements in order
     * seen.equals(pair.toList());    // returns true
     * IntTuple.of().forEach(null);   // throws IllegalArgumentException
     * }</pre>
     *
     * @param <E> the type of exception the action may throw
     * @param action the non-null action to invoke for each element
     * @throws IllegalArgumentException if {@code action} is {@code null}
     * @throws E if the action throws an exception
     * @see #stream()
     * @see #accept(Throwables.Consumer)
     */
    public abstract <E extends Exception> void forEach(Throwables.IntConsumer<E> action) throws IllegalArgumentException, E;

    /**
     * Returns a sequential {@link IntStream} in tuple order.
     * Each call returns an independent stream.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * IntTuple.IntTuple2 pair = IntTuple.of(1, 2);
     * pair.stream().count();            // returns 2L
     * IntTuple.of().stream().count();   // returns 0L
     * }</pre>
     *
     * @return a sequential stream of elements in tuple order
     * @see #toArray()
     * @see #toList()
     * @see #forEach(Throwables.IntConsumer)
     */
    public IntStream stream() {
        return IntStream.of(toArray());
    }

    /**
     * Returns a hash code based on the elements in tuple order.
     * The result matches {@link java.util.Arrays#hashCode(int[]) Arrays.hashCode(toArray())}
     * without allocating an array. The empty tuple has hash code {@code 1}.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * IntTuple.IntTuple2 pair = IntTuple.of(1, 2);
     * assert pair.hashCode() == java.util.Arrays.hashCode(pair.toArray());
     * IntTuple.of().hashCode();   // returns 1
     * }</pre>
     *
     * @return a hash code consistent with {@link #equals(Object)}
     * @see #equals(Object)
     */
    @Override
    public abstract int hashCode();

    /**
     * Tests whether {@code obj} is an {@code IntTuple} with the same arity and equal elements in the same order.
     * Tuples of different primitive types are distinct.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * IntTuple.IntTuple2 pair = IntTuple.of(1, 2);
     * pair.equals(IntTuple.of(1, 2));   // returns true
     * pair.equals(IntTuple.of());       // returns false
     * pair.equals(IntTuple.of(2, 1));   // returns false
     * pair.equals(null);                // returns false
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
     * IntTuple.of(1, 2).toString();   // returns "(1, 2)"
     * IntTuple.of().toString();       // returns "()"
     * }</pre>
     *
     * @return the string representation of this tuple
     */
    @Override
    public abstract String toString();

    /**
     * The empty {@link IntTuple} (arity zero).
     *
     * <p>Use {@link IntTuple#of()} to obtain the shared instance. The constructor is package-private.
     * Because this type is public, a {@code switch} over {@link IntTuple} can match all ten arities
     * without a {@code default} branch.</p>
     *
     * <p>{@link #reversed()} returns this instance. {@link #contains(int)} always returns
     * {@code false}, and {@link #stream()} returns an empty stream.</p>
     *
     * <p>{@link #sum()} returns {@code 0},
     * {@link #sumToLong()} returns {@code 0L}, and
     * {@link #average()} returns an empty {@link OptionalDouble}.
     * {@link #min()}, {@link #max()}, {@link #lowerMedian()}, and {@link #median()} throw
     * {@link NoSuchElementException}.</p>
     *
     * <pre>{@code
     * IntTuple.IntTuple0 empty = IntTuple.of();
     * assert empty.reversed() == empty;
     * assert empty.toOptional().isPresent();
     * }</pre>
     *
     * @see IntTuple#of()
     */
    public static final class IntTuple0 extends IntTuple<IntTuple0> implements EmptyTuple {

        /** The shared empty {@code int} tuple. */
        private static final IntTuple0 EMPTY = new IntTuple0();

        /**
         * Constructs an empty tuple.
         */
        IntTuple0() {
        }

        /**
         * Returns the number of elements in this tuple, which is always {@code 0}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of().arity();   // returns 0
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
         * IntTuple.of().min();   // throws NoSuchElementException
         * }</pre>
         *
         * @return never returns normally
         * @throws NoSuchElementException always
         * @see #max()
         */
        @Override
        public int min() throws NoSuchElementException {
            throw new NoSuchElementException("Cannot compute min() for an empty tuple");
        }

        /**
         * Always throws {@link NoSuchElementException} because this tuple is empty.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of().max();   // throws NoSuchElementException
         * }</pre>
         *
         * @return never returns normally
         * @throws NoSuchElementException always
         * @see #min()
         */
        @Override
        public int max() throws NoSuchElementException {
            throw new NoSuchElementException("Cannot compute max() for an empty tuple");
        }

        /**
         * Returns {@code 0} because this tuple has no elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of().sum();   // returns 0
         * }</pre>
         *
         * @return {@code 0}
         * @see #sumToLong()
         * @see #average()
         */
        @Override
        public int sum() {
            return 0;
        }

        /**
         * Returns {@code 0L} because this tuple has no elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of().sumToLong();   // returns 0L
         * }</pre>
         *
         * @return {@code 0L}
         * @see #sum()
         * @see #average()
         */
        @Override
        public long sumToLong() {
            return 0L;
        }

        /**
         * Returns an empty {@link OptionalDouble} because this tuple has no elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of().average().isEmpty();   // returns true
         * }</pre>
         *
         * @return {@link OptionalDouble#empty()}
         * @see #sum()
         * @see #sumToLong()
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
         * IntTuple.of().median();   // throws NoSuchElementException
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
         * IntTuple.of().lowerMedian();   // throws NoSuchElementException
         * }</pre>
         *
         * @return never returns normally
         * @throws NoSuchElementException always
         * @see #median()
         */
        @Override
        public int lowerMedian() throws NoSuchElementException {
            throw new NoSuchElementException("Cannot compute lowerMedian() for an empty tuple");
        }

        /**
         * Returns this tuple because it has no elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.IntTuple0 empty = IntTuple.of();
         * assert empty.reversed() == empty;
         * }</pre>
         *
         * @return {@code this}
         */
        @Override
        public IntTuple0 reversed() {
            return this;
        }

        /**
         * Returns {@code false} because this tuple has no elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of().contains(1);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code false}
         */
        @Override
        public boolean contains(final int value) {
            return false;
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public int[] toArray() {
            return new int[0];
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public IntList toList() {
            return new IntList();
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public <E extends Exception> void forEach(final Throwables.IntConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public IntStream stream() {
            return IntStream.empty();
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
            return obj instanceof IntTuple0;
        }

        /**
         * Returns the string {@code "()"} for this empty tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of().toString();   // returns "()"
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
     * An immutable tuple of one {@code int} value.
     *
     * <p>The public final field {@link #_1} holds the only value.
     * {@link #reversed()} returns this instance.</p>
     *
     * <p>{@link #min()}, {@link #max()}, {@link #sum()}, and {@link #lowerMedian()} return the value of {@code _1}.
     * {@link #sumToLong()} widens {@code _1} to {@code long}, and both {@link #median()} and {@link #average()}
     * use its {@code double} value.</p>
     *
     * <pre>{@code
     * IntTuple.IntTuple1 single = IntTuple.of(1);
     * assert single._1 == 1;
     * assert single.reversed() == single;
     * }</pre>
     *
     * @see IntTuple#of(int)
     */
    public static final class IntTuple1 extends IntTuple<IntTuple1> {

        /** The only {@code int} value in this tuple. */
        public final int _1;

        /**
         * Constructs a tuple with its element set to {@code 0}.
         */
        IntTuple1() {
            this(0);
        }

        /**
         * Constructs a tuple with the specified value.
         *
         * @param _1 the only {@code int} value
         */
        IntTuple1(final int _1) {
            this._1 = _1;
        }

        /**
         * Returns the number of elements in this tuple, which is always {@code 1}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of(1).arity();   // returns 1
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
         * IntTuple.of(1).min();   // returns 1
         * }</pre>
         *
         * @return {@code _1}
         * @see #max()
         */
        @Override
        public int min() {
            return _1;
        }

        /**
         * Returns the only element in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of(1).max();   // returns 1
         * }</pre>
         *
         * @return {@code _1}
         * @see #min()
         */
        @Override
        public int max() {
            return _1;
        }

        /**
         * Returns the only element as an {@code int}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of(1).sum();   // returns 1
         * }</pre>
         *
         * @return {@code _1}
         * @see #sumToLong()
         * @see #average()
         */
        @Override
        public int sum() {
            return _1;
        }

        /**
         * Returns the only element widened to a {@code long}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of(1).sumToLong();   // returns 1L
         * }</pre>
         *
         * @return {@code (long) _1}
         * @see #sum()
         * @see #average()
         */
        @Override
        public long sumToLong() {
            return _1;
        }

        /**
         * Returns an {@link OptionalDouble} containing the only element converted to {@code double}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of(1).average().getAsDouble();   // returns 1.0
         * }</pre>
         *
         * @return an {@link OptionalDouble} containing the arithmetic mean
         * @see #sum()
         * @see #sumToLong()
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
         * IntTuple.of(1).median();   // returns 1.0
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
         * IntTuple.of(1).lowerMedian();   // returns 1
         * }</pre>
         *
         * @return {@code _1}
         * @see #median()
         */
        @Override
        public int lowerMedian() {
            return _1;
        }

        /**
         * Returns this tuple because its only element stays in place.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.IntTuple1 single = IntTuple.of(1);
         * assert single.reversed() == single;
         * }</pre>
         *
         * @return {@code this}
         */
        @Override
        public IntTuple1 reversed() {
            return this;
        }

        /**
         * Tests whether the only element equals {@code value}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.IntTuple1 single = IntTuple.of(1);
         * single.contains(1);    // returns true
         * single.contains(10);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if {@code _1} equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final int value) {
            return _1 == value;
        }

        /**
         * Invokes {@code action} once with {@code _1}, passing the primitive value directly.
         * If the action throws, the exception propagates immediately.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.IntTuple1 single = IntTuple.of(1);
         * IntList seen = new IntList();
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
        public <E extends Exception> void forEach(final Throwables.IntConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1);
        }

        /**
         * Returns a hash code based on the single element.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.IntTuple1 single = IntTuple.of(1);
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
         * Tests whether {@code obj} is an {@code IntTuple1} with an equal element.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.IntTuple1 single = IntTuple.of(1);
         * var copy = IntTuple.of(1);
         * single.equals(copy);            // returns true
         * single.equals(IntTuple.of());   // returns false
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
            } else if (!(obj instanceof final IntTuple1 other)) {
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
         * IntTuple.of(1).toString();   // returns "(1)"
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
        public int[] toArray() {
            return new int[] { _1 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public IntList toList() {
            return IntList.of(new int[] { _1 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public IntStream stream() {
            return IntStream.of(new int[] { _1 });
        }
    }

    /**
     * An immutable tuple of two {@code int} values.
     *
     * <p>The public final fields {@link #_1} and {@link #_2} hold the values in argument order.</p>
     *
     * <p>The overloads {@link #accept(Throwables.IntBiConsumer) accept},
     * {@link #map(Throwables.IntBiFunction) map}, and {@link #filter(Throwables.IntBiPredicate) filter}
     * pass both primitive values as separate arguments. The inherited
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} methods pass the whole pair as one argument.</p>
     *
     * <pre>{@code
     * IntTuple.IntTuple2 pair = IntTuple.of(1, 2);
     * assert pair.map((a, b) -> a < b);
     * assert pair.map(t -> t.arity()) == 2;
     * }</pre>
     *
     * @see IntTuple#of(int, int)
     */
    public static final class IntTuple2 extends IntTuple<IntTuple2> {

        /** The first {@code int} value in this tuple. */
        public final int _1;
        /** The second {@code int} value in this tuple. */
        public final int _2;

        /**
         * Constructs a tuple with all elements set to {@code 0}.
         */
        IntTuple2() {
            this(0, 0);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code int} value
         * @param _2 the second {@code int} value
         */
        IntTuple2(final int _1, final int _2) {
            this._1 = _1;
            this._2 = _2;
        }

        /**
         * Returns the number of elements in this tuple, which is always {@code 2}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of(1, 2).arity();   // returns 2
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
         * IntTuple.of(2, 1).min();   // returns 1
         * }</pre>
         *
         * @return the smallest element
         * @see #max()
         */
        @Override
        public int min() {
            return Math.min(_1, _2);
        }

        /**
         * Returns the largest element in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of(2, 1).max();   // returns 2
         * }</pre>
         *
         * @return the largest element
         * @see #min()
         */
        @Override
        public int max() {
            return Math.max(_1, _2);
        }

        /**
         * Returns the sum of the two elements as an {@code int}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of(1, 2).sum();                   // returns 3
         * IntTuple.of(Integer.MAX_VALUE, 1).sum();   // throws ArithmeticException
         * }</pre>
         *
         * @return the sum of the elements
         * @throws ArithmeticException if the sum does not fit in an {@code int}
         * @see #sumToLong()
         * @see #average()
         */
        @Override
        public int sum() throws ArithmeticException {
            return Math.addExact(_1, _2);
        }

        /**
         * Returns the exact sum of the elements as a {@code long}, even when {@link #sum()} would overflow.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of(Integer.MAX_VALUE, 1).sumToLong();   // returns 2147483648L
         * }</pre>
         *
         * @return the exact sum of the elements as a {@code long}
         * @see #sum()
         * @see #average()
         */
        @Override
        public long sumToLong() {
            return (long) _1 + _2;
        }

        /**
         * Returns the arithmetic mean of the elements as an {@link OptionalDouble}.
         * The mean uses the exact total from {@link #sumToLong()}, even when {@link #sum()} would overflow.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of(1, 2).average().getAsDouble();   // returns 1.5
         * }</pre>
         *
         * @return an {@link OptionalDouble} containing the arithmetic mean
         * @see #sum()
         * @see #sumToLong()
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
         * IntTuple.of(2, 1).median();   // returns 1.5
         * }</pre>
         *
         * @return the statistical median
         * @see #lowerMedian()
         */
        @Override
        public double median() {
            return sumToLong() * 0.5d;
        }

        /**
         * Returns the smaller of the two elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of(2, 1).lowerMedian();   // returns 1
         * }</pre>
         *
         * @return the lower median
         * @see #median()
         */
        @Override
        public int lowerMedian() {
            return min();
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.IntTuple2 pair = IntTuple.of(1, 2);
         * assert pair.reversed()._1 == pair._2;
         * assert pair.reversed()._2 == pair._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_2, _1)}
         */
        @Override
        public IntTuple2 reversed() {
            return new IntTuple2(_2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.IntTuple2 pair = IntTuple.of(1, 2);
         * pair.contains(1);    // returns true
         * pair.contains(10);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final int value) {
            return _1 == value || _2 == value;
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         * Use {@link #accept(Throwables.IntBiConsumer) accept} to pass both elements in one call.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.IntTuple2 pair = IntTuple.of(1, 2);
         * IntList seen = new IntList();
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
         * @see #accept(Throwables.IntBiConsumer)
         */
        @Override
        public <E extends Exception> void forEach(final Throwables.IntConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1);
            action.accept(_2);
        }

        /**
         * Invokes {@code action} once with {@code (_1, _2)} as separate primitive arguments.
         * The inherited {@link #accept(Throwables.Consumer) accept} method passes the whole pair as one argument.
         * Use {@link #forEach(Throwables.IntConsumer) forEach} to visit each element separately.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.IntTuple2 pair = IntTuple.of(1, 2);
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
         * @see #forEach(Throwables.IntConsumer)
         * @see #map(Throwables.IntBiFunction)
         * @see #filter(Throwables.IntBiPredicate)
         */
        public <E extends Exception> void accept(final Throwables.IntBiConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1, _2);
        }

        /**
         * Applies {@code mapper} once to {@code (_1, _2)} as separate primitive arguments.
         * The inherited {@link #map(Throwables.Function) map} method passes the whole pair as one argument.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.IntTuple2 pair = IntTuple.of(1, 2);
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
         * @see #accept(Throwables.IntBiConsumer)
         * @see #filter(Throwables.IntBiPredicate)
         */
        @MayReturnNull
        public <U, E extends Exception> U map(final Throwables.IntBiFunction<? extends U, E> mapper) throws IllegalArgumentException, E {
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
         * IntTuple.IntTuple2 pair = IntTuple.of(1, 2);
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
         * @see #accept(Throwables.IntBiConsumer)
         * @see #map(Throwables.IntBiFunction)
         * @see #toOptional()
         */
        public <E extends Exception> Optional<IntTuple2> filter(final Throwables.IntBiPredicate<E> predicate) throws IllegalArgumentException, E {
            N.checkArgNotNull(predicate, cs.predicate);

            return predicate.test(_1, _2) ? Optional.of(this) : Optional.empty();
        }

        /**
         * Returns a hash code based on the elements in tuple order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.IntTuple2 pair = IntTuple.of(1, 2);
         * assert pair.hashCode() == java.util.Arrays.hashCode(pair.toArray());
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            return P1 * _1 + (P2 + _2);
        }

        /**
         * Tests whether {@code obj} is an {@code IntTuple2} with equal elements in the same order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.IntTuple2 pair = IntTuple.of(1, 2);
         * var copy = IntTuple.of(1, 2);
         * pair.equals(copy);            // returns true
         * pair.equals(IntTuple.of());   // returns false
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
            } else if (!(obj instanceof final IntTuple2 other)) {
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
         * IntTuple.of(1, 2).toString();   // returns "(1, 2)"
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
        public int[] toArray() {
            return new int[] { _1, _2 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public IntList toList() {
            return IntList.of(new int[] { _1, _2 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public IntStream stream() {
            return IntStream.of(new int[] { _1, _2 });
        }
    }

    /**
     * An immutable tuple of three {@code int} values.
     *
     * <p>The public final fields {@link #_1}, {@link #_2}, and {@link #_3} hold the values in argument order.</p>
     *
     * <p>The overloads {@link #accept(Throwables.IntTriConsumer) accept},
     * {@link #map(Throwables.IntTriFunction) map}, and {@link #filter(Throwables.IntTriPredicate) filter}
     * pass all three primitive values as separate arguments. The inherited
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} methods pass the whole triple as one argument.</p>
     *
     * <pre>{@code
     * IntTuple.IntTuple3 triple = IntTuple.of(1, 2, 3);
     * assert triple.map((a, b, c) -> a < b && b < c);
     * assert triple.map(t -> t.arity()) == 3;
     * }</pre>
     *
     * @see IntTuple#of(int, int, int)
     */
    public static final class IntTuple3 extends IntTuple<IntTuple3> {

        /** The first {@code int} value in this tuple. */
        public final int _1;
        /** The second {@code int} value in this tuple. */
        public final int _2;
        /** The third {@code int} value in this tuple. */
        public final int _3;

        /**
         * Constructs a tuple with all elements set to {@code 0}.
         */
        IntTuple3() {
            this(0, 0, 0);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code int} value
         * @param _2 the second {@code int} value
         * @param _3 the third {@code int} value
         */
        IntTuple3(final int _1, final int _2, final int _3) {
            this._1 = _1;
            this._2 = _2;
            this._3 = _3;
        }

        /**
         * Returns the number of elements in this tuple, which is always {@code 3}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of(1, 2, 3).arity();   // returns 3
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
         * IntTuple.of(3, 2, 1).min();   // returns 1
         * }</pre>
         *
         * @return the smallest element
         * @see #max()
         */
        @Override
        public int min() {
            return Math.min(Math.min(_1, _2), _3);
        }

        /**
         * Returns the largest element in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of(3, 2, 1).max();   // returns 3
         * }</pre>
         *
         * @return the largest element
         * @see #min()
         */
        @Override
        public int max() {
            return Math.max(Math.max(_1, _2), _3);
        }

        /**
         * Returns the sum of the elements as an {@code int}.
         * Only the final total must fit in an {@code int}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of(1, 2, 3).sum();                    // returns 6
         * IntTuple.of(Integer.MAX_VALUE, 1, -1).sum();   // returns Integer.MAX_VALUE
         * }</pre>
         *
         * @return the sum of the elements
         * @throws ArithmeticException if the final sum does not fit in an {@code int}
         * @see #sumToLong()
         * @see #average()
         */
        @Override
        public int sum() throws ArithmeticException {
            return Math.toIntExact(sumToLong());
        }

        /**
         * Returns the exact sum of the elements as a {@code long}, even when {@link #sum()} would overflow.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of(1, 2, 3).sumToLong();   // returns 6L
         * }</pre>
         *
         * @return the exact sum of the elements as a {@code long}
         * @see #sum()
         * @see #average()
         */
        @Override
        public long sumToLong() {
            return (long) _1 + _2 + _3;
        }

        /**
         * Returns the arithmetic mean of the elements as an {@link OptionalDouble}.
         * The mean uses the exact total from {@link #sumToLong()}, even when {@link #sum()} would overflow.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of(1, 2, 3).average().getAsDouble();   // returns 2.0
         * }</pre>
         *
         * @return an {@link OptionalDouble} containing the arithmetic mean
         * @see #sum()
         * @see #sumToLong()
         */
        @Override
        public OptionalDouble average() {
            return OptionalDouble.of(sumToLong() / 3d);
        }

        /**
         * Returns the middle element in sorted order, converted to {@code double}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of(3, 2, 1).median();   // returns 2.0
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
         * IntTuple.of(3, 2, 1).lowerMedian();   // returns 2
         * }</pre>
         *
         * @return the lower median
         * @see #median()
         */
        @Override
        public int lowerMedian() {
            return IntegralMedian.of(_1, _2, _3);
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.IntTuple3 triple = IntTuple.of(1, 2, 3);
         * assert triple.reversed()._1 == triple._3;
         * assert triple.reversed()._3 == triple._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_3, _2, _1)}
         */
        @Override
        public IntTuple3 reversed() {
            return new IntTuple3(_3, _2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.IntTuple3 triple = IntTuple.of(1, 2, 3);
         * triple.contains(1);    // returns true
         * triple.contains(10);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final int value) {
            return _1 == value || _2 == value || _3 == value;
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         * Use {@link #accept(Throwables.IntTriConsumer) accept} to pass all three elements in one call.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.IntTuple3 triple = IntTuple.of(1, 2, 3);
         * IntList seen = new IntList();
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
         * @see #accept(Throwables.IntTriConsumer)
         */
        @Override
        public <E extends Exception> void forEach(final Throwables.IntConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1);
            action.accept(_2);
            action.accept(_3);
        }

        /**
         * Invokes {@code action} once with {@code (_1, _2, _3)} as separate primitive arguments.
         * The inherited {@link #accept(Throwables.Consumer) accept} method passes the whole triple as one argument.
         * Use {@link #forEach(Throwables.IntConsumer) forEach} to visit each element separately.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.IntTuple3 triple = IntTuple.of(1, 2, 3);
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
         * @see #forEach(Throwables.IntConsumer)
         * @see #map(Throwables.IntTriFunction)
         * @see #filter(Throwables.IntTriPredicate)
         */
        public <E extends Exception> void accept(final Throwables.IntTriConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1, _2, _3);
        }

        /**
         * Applies {@code mapper} once to {@code (_1, _2, _3)} as separate primitive arguments.
         * The inherited {@link #map(Throwables.Function) map} method passes the whole triple as one argument.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.IntTuple3 triple = IntTuple.of(1, 2, 3);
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
         * @see #accept(Throwables.IntTriConsumer)
         * @see #filter(Throwables.IntTriPredicate)
         */
        @MayReturnNull
        public <U, E extends Exception> U map(final Throwables.IntTriFunction<? extends U, E> mapper) throws IllegalArgumentException, E {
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
         * IntTuple.IntTuple3 triple = IntTuple.of(1, 2, 3);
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
         * @see #accept(Throwables.IntTriConsumer)
         * @see #map(Throwables.IntTriFunction)
         * @see #toOptional()
         */
        public <E extends Exception> Optional<IntTuple3> filter(final Throwables.IntTriPredicate<E> predicate) throws IllegalArgumentException, E {
            N.checkArgNotNull(predicate, cs.predicate);

            return predicate.test(_1, _2, _3) ? Optional.of(this) : Optional.empty();
        }

        /**
         * Returns a hash code based on the elements in tuple order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.IntTuple3 triple = IntTuple.of(1, 2, 3);
         * assert triple.hashCode() == java.util.Arrays.hashCode(triple.toArray());
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            return (P2 * _1 + P1 * _2) + (P3 + _3);
        }

        /**
         * Tests whether {@code obj} is an {@code IntTuple3} with equal elements in the same order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.IntTuple3 triple = IntTuple.of(1, 2, 3);
         * var copy = IntTuple.of(1, 2, 3);
         * triple.equals(copy);            // returns true
         * triple.equals(IntTuple.of());   // returns false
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
            } else if (!(obj instanceof final IntTuple3 other)) {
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
         * IntTuple.of(1, 2, 3).toString();   // returns "(1, 2, 3)"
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
        public int[] toArray() {
            return new int[] { _1, _2, _3 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public IntList toList() {
            return IntList.of(new int[] { _1, _2, _3 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public IntStream stream() {
            return IntStream.of(new int[] { _1, _2, _3 });
        }
    }

    /**
     * An immutable tuple of four {@code int} values.
     *
     * <p>The public final fields {@link #_1} through {@link #_4} hold the values in argument order.
     * Use {@link #forEach(Throwables.IntConsumer) forEach} or {@link #stream()} to visit individual values.
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} operate on the whole tuple.</p>
     *
     * <pre>{@code
     * IntTuple.IntTuple4 tuple = IntTuple.of(1, 2, 3, 4);
     * assert tuple._1 == 1;
     * assert tuple.reversed()._1 == tuple._4;
     * }</pre>
     *
     * @see IntTuple#of(int, int, int, int)
     */
    public static final class IntTuple4 extends IntTuple<IntTuple4> {

        /** The first {@code int} value in this tuple. */
        public final int _1;
        /** The second {@code int} value in this tuple. */
        public final int _2;
        /** The third {@code int} value in this tuple. */
        public final int _3;
        /** The fourth {@code int} value in this tuple. */
        public final int _4;

        /**
         * Constructs a tuple with all elements set to {@code 0}.
         */
        IntTuple4() {
            this(0, 0, 0, 0);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code int} value
         * @param _2 the second {@code int} value
         * @param _3 the third {@code int} value
         * @param _4 the fourth {@code int} value
         */
        IntTuple4(final int _1, final int _2, final int _3, final int _4) {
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
         * IntTuple.of(1, 2, 3, 4).arity();   // returns 4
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
         * IntTuple.of(4, 3, 2, 1).min();   // returns 1
         * }</pre>
         *
         * @return the smallest element
         * @see #max()
         */
        @Override
        public int min() {
            return Math.min(Math.min(_1, _2), Math.min(_3, _4));
        }

        /**
         * Returns the largest element in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of(4, 3, 2, 1).max();   // returns 4
         * }</pre>
         *
         * @return the largest element
         * @see #min()
         */
        @Override
        public int max() {
            return Math.max(Math.max(_1, _2), Math.max(_3, _4));
        }

        /**
         * Returns the sum of the elements as an {@code int}.
         * Only the final total must fit in an {@code int}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of(1, 2, 3, 4).sum();   // returns 10
         * }</pre>
         *
         * @return the sum of the elements
         * @throws ArithmeticException if the final sum does not fit in an {@code int}
         * @see #sumToLong()
         * @see #average()
         */
        @Override
        public int sum() throws ArithmeticException {
            return Math.toIntExact(sumToLong());
        }

        /**
         * Returns the exact sum of the elements as a {@code long}, even when {@link #sum()} would overflow.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of(1, 2, 3, 4).sumToLong();   // returns 10L
         * }</pre>
         *
         * @return the exact sum of the elements as a {@code long}
         * @see #sum()
         * @see #average()
         */
        @Override
        public long sumToLong() {
            return ((long) _1 + _2) + ((long) _3 + _4);
        }

        /**
         * Returns the arithmetic mean of the elements as an {@link OptionalDouble}.
         * The mean uses the exact total from {@link #sumToLong()}, even when {@link #sum()} would overflow.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of(1, 2, 3, 4).average().getAsDouble();   // returns 2.5
         * }</pre>
         *
         * @return an {@link OptionalDouble} containing the arithmetic mean
         * @see #sum()
         * @see #sumToLong()
         */
        @Override
        public OptionalDouble average() {
            return OptionalDouble.of(sumToLong() * 0.25d);
        }

        /**
         * Returns the arithmetic mean of the two middle elements in sorted order as a {@code double}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of(4, 3, 2, 1).median();   // returns 2.5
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
         * IntTuple.of(4, 3, 2, 1).lowerMedian();   // returns 2
         * }</pre>
         *
         * @return the lower median
         * @see #median()
         */
        @Override
        public int lowerMedian() {
            return IntegralMedian.lower(_1, _2, _3, _4);
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.IntTuple4 tuple = IntTuple.of(1, 2, 3, 4);
         * assert tuple.reversed()._1 == tuple._4;
         * assert tuple.reversed()._4 == tuple._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_4, _3, _2, _1)}
         */
        @Override
        public IntTuple4 reversed() {
            return new IntTuple4(_4, _3, _2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.IntTuple4 tuple = IntTuple.of(1, 2, 3, 4);
         * tuple.contains(1);    // returns true
         * tuple.contains(10);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final int value) {
            return _1 == value || _2 == value || _3 == value || _4 == value;
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.IntTuple4 tuple = IntTuple.of(1, 2, 3, 4);
         * IntList seen = new IntList();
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
        public <E extends Exception> void forEach(final Throwables.IntConsumer<E> action) throws IllegalArgumentException, E {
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
         * IntTuple.IntTuple4 tuple = IntTuple.of(1, 2, 3, 4);
         * assert tuple.hashCode() == java.util.Arrays.hashCode(tuple.toArray());
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            return (P3 * _1 + P2 * _2) + (P1 * _3 + (P4 + _4));
        }

        /**
         * Tests whether {@code obj} is an {@code IntTuple4} with equal elements in the same order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.IntTuple4 tuple = IntTuple.of(1, 2, 3, 4);
         * var copy = IntTuple.of(1, 2, 3, 4);
         * tuple.equals(copy);            // returns true
         * tuple.equals(IntTuple.of());   // returns false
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
            } else if (!(obj instanceof final IntTuple4 other)) {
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
         * IntTuple.of(1, 2, 3, 4).toString();   // returns "(1, 2, 3, 4)"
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
        public int[] toArray() {
            return new int[] { _1, _2, _3, _4 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public IntList toList() {
            return IntList.of(new int[] { _1, _2, _3, _4 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public IntStream stream() {
            return IntStream.of(new int[] { _1, _2, _3, _4 });
        }
    }

    /**
     * An immutable tuple of five {@code int} values.
     *
     * <p>The public final fields {@link #_1} through {@link #_5} hold the values in argument order.
     * Use {@link #forEach(Throwables.IntConsumer) forEach} or {@link #stream()} to visit individual values.
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} operate on the whole tuple.</p>
     *
     * <pre>{@code
     * IntTuple.IntTuple5 tuple = IntTuple.of(1, 2, 3, 4, 5);
     * assert tuple._1 == 1;
     * assert tuple.reversed()._1 == tuple._5;
     * }</pre>
     *
     * @see IntTuple#of(int, int, int, int, int)
     */
    public static final class IntTuple5 extends IntTuple<IntTuple5> {

        /** The first {@code int} value in this tuple. */
        public final int _1;
        /** The second {@code int} value in this tuple. */
        public final int _2;
        /** The third {@code int} value in this tuple. */
        public final int _3;
        /** The fourth {@code int} value in this tuple. */
        public final int _4;
        /** The fifth {@code int} value in this tuple. */
        public final int _5;

        /**
         * Constructs a tuple with all elements set to {@code 0}.
         */
        IntTuple5() {
            this(0, 0, 0, 0, 0);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code int} value
         * @param _2 the second {@code int} value
         * @param _3 the third {@code int} value
         * @param _4 the fourth {@code int} value
         * @param _5 the fifth {@code int} value
         */
        IntTuple5(final int _1, final int _2, final int _3, final int _4, final int _5) {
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
         * IntTuple.of(1, 2, 3, 4, 5).arity();   // returns 5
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
         * IntTuple.of(5, 4, 3, 2, 1).min();   // returns 1
         * }</pre>
         *
         * @return the smallest element
         * @see #max()
         */
        @Override
        public int min() {
            return Math.min(Math.min(Math.min(_1, _2), Math.min(_3, _4)), _5);
        }

        /**
         * Returns the largest element in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of(5, 4, 3, 2, 1).max();   // returns 5
         * }</pre>
         *
         * @return the largest element
         * @see #min()
         */
        @Override
        public int max() {
            return Math.max(Math.max(Math.max(_1, _2), Math.max(_3, _4)), _5);
        }

        /**
         * Returns the sum of the elements as an {@code int}.
         * Only the final total must fit in an {@code int}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of(1, 2, 3, 4, 5).sum();   // returns 15
         * }</pre>
         *
         * @return the sum of the elements
         * @throws ArithmeticException if the final sum does not fit in an {@code int}
         * @see #sumToLong()
         * @see #average()
         */
        @Override
        public int sum() throws ArithmeticException {
            return Math.toIntExact(sumToLong());
        }

        /**
         * Returns the exact sum of the elements as a {@code long}, even when {@link #sum()} would overflow.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of(1, 2, 3, 4, 5).sumToLong();   // returns 15L
         * }</pre>
         *
         * @return the exact sum of the elements as a {@code long}
         * @see #sum()
         * @see #average()
         */
        @Override
        public long sumToLong() {
            return (((long) _1 + _2) + ((long) _3 + _4)) + _5;
        }

        /**
         * Returns the arithmetic mean of the elements as an {@link OptionalDouble}.
         * The mean uses the exact total from {@link #sumToLong()}, even when {@link #sum()} would overflow.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of(1, 2, 3, 4, 5).average().getAsDouble();   // returns 3.0
         * }</pre>
         *
         * @return an {@link OptionalDouble} containing the arithmetic mean
         * @see #sum()
         * @see #sumToLong()
         */
        @Override
        public OptionalDouble average() {
            return OptionalDouble.of(sumToLong() / 5d);
        }

        /**
         * Returns the middle element in sorted order, converted to {@code double}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of(5, 4, 3, 2, 1).median();   // returns 3.0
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
         * IntTuple.of(5, 4, 3, 2, 1).lowerMedian();   // returns 3
         * }</pre>
         *
         * @return the lower median
         * @see #median()
         */
        @Override
        public int lowerMedian() {
            return IntegralMedian.of(_1, _2, _3, _4, _5);
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.IntTuple5 tuple = IntTuple.of(1, 2, 3, 4, 5);
         * assert tuple.reversed()._1 == tuple._5;
         * assert tuple.reversed()._5 == tuple._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_5, _4, _3, _2, _1)}
         */
        @Override
        public IntTuple5 reversed() {
            return new IntTuple5(_5, _4, _3, _2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.IntTuple5 tuple = IntTuple.of(1, 2, 3, 4, 5);
         * tuple.contains(1);    // returns true
         * tuple.contains(10);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final int value) {
            return _1 == value || _2 == value || _3 == value || _4 == value || _5 == value;
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.IntTuple5 tuple = IntTuple.of(1, 2, 3, 4, 5);
         * IntList seen = new IntList();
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
        public <E extends Exception> void forEach(final Throwables.IntConsumer<E> action) throws IllegalArgumentException, E {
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
         * IntTuple.IntTuple5 tuple = IntTuple.of(1, 2, 3, 4, 5);
         * assert tuple.hashCode() == java.util.Arrays.hashCode(tuple.toArray());
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            return ((P4 * _1 + P3 * _2) + (P2 * _3 + P1 * _4)) + (P5 + _5);
        }

        /**
         * Tests whether {@code obj} is an {@code IntTuple5} with equal elements in the same order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.IntTuple5 tuple = IntTuple.of(1, 2, 3, 4, 5);
         * var copy = IntTuple.of(1, 2, 3, 4, 5);
         * tuple.equals(copy);            // returns true
         * tuple.equals(IntTuple.of());   // returns false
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
            } else if (!(obj instanceof final IntTuple5 other)) {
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
         * IntTuple.of(1, 2, 3, 4, 5).toString();   // returns "(1, 2, 3, 4, 5)"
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
        public int[] toArray() {
            return new int[] { _1, _2, _3, _4, _5 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public IntList toList() {
            return IntList.of(new int[] { _1, _2, _3, _4, _5 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public IntStream stream() {
            return IntStream.of(new int[] { _1, _2, _3, _4, _5 });
        }
    }

    /**
     * An immutable tuple of six {@code int} values.
     *
     * <p>The public final fields {@link #_1} through {@link #_6} hold the values in argument order.
     * Use {@link #forEach(Throwables.IntConsumer) forEach} or {@link #stream()} to visit individual values.
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} operate on the whole tuple.</p>
     *
     * <pre>{@code
     * IntTuple.IntTuple6 tuple = IntTuple.of(1, 2, 3, 4, 5, 6);
     * assert tuple._1 == 1;
     * assert tuple.reversed()._1 == tuple._6;
     * }</pre>
     *
     * @see IntTuple#of(int, int, int, int, int, int)
     */
    public static final class IntTuple6 extends IntTuple<IntTuple6> {

        /** The first {@code int} value in this tuple. */
        public final int _1;
        /** The second {@code int} value in this tuple. */
        public final int _2;
        /** The third {@code int} value in this tuple. */
        public final int _3;
        /** The fourth {@code int} value in this tuple. */
        public final int _4;
        /** The fifth {@code int} value in this tuple. */
        public final int _5;
        /** The sixth {@code int} value in this tuple. */
        public final int _6;

        /**
         * Constructs a tuple with all elements set to {@code 0}.
         */
        IntTuple6() {
            this(0, 0, 0, 0, 0, 0);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code int} value
         * @param _2 the second {@code int} value
         * @param _3 the third {@code int} value
         * @param _4 the fourth {@code int} value
         * @param _5 the fifth {@code int} value
         * @param _6 the sixth {@code int} value
         */
        IntTuple6(final int _1, final int _2, final int _3, final int _4, final int _5, final int _6) {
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
         * IntTuple.of(1, 2, 3, 4, 5, 6).arity();   // returns 6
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
         * IntTuple.of(6, 5, 4, 3, 2, 1).min();   // returns 1
         * }</pre>
         *
         * @return the smallest element
         * @see #max()
         */
        @Override
        public int min() {
            return Math.min(Math.min(Math.min(_1, _2), Math.min(_3, _4)), Math.min(_5, _6));
        }

        /**
         * Returns the largest element in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of(6, 5, 4, 3, 2, 1).max();   // returns 6
         * }</pre>
         *
         * @return the largest element
         * @see #min()
         */
        @Override
        public int max() {
            return Math.max(Math.max(Math.max(_1, _2), Math.max(_3, _4)), Math.max(_5, _6));
        }

        /**
         * Returns the sum of the elements as an {@code int}.
         * Only the final total must fit in an {@code int}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of(1, 2, 3, 4, 5, 6).sum();   // returns 21
         * }</pre>
         *
         * @return the sum of the elements
         * @throws ArithmeticException if the final sum does not fit in an {@code int}
         * @see #sumToLong()
         * @see #average()
         */
        @Override
        public int sum() throws ArithmeticException {
            return Math.toIntExact(sumToLong());
        }

        /**
         * Returns the exact sum of the elements as a {@code long}, even when {@link #sum()} would overflow.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of(1, 2, 3, 4, 5, 6).sumToLong();   // returns 21L
         * }</pre>
         *
         * @return the exact sum of the elements as a {@code long}
         * @see #sum()
         * @see #average()
         */
        @Override
        public long sumToLong() {
            return (((long) _1 + _2) + ((long) _3 + _4)) + ((long) _5 + _6);
        }

        /**
         * Returns the arithmetic mean of the elements as an {@link OptionalDouble}.
         * The mean uses the exact total from {@link #sumToLong()}, even when {@link #sum()} would overflow.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of(1, 2, 3, 4, 5, 6).average().getAsDouble();   // returns 3.5
         * }</pre>
         *
         * @return an {@link OptionalDouble} containing the arithmetic mean
         * @see #sum()
         * @see #sumToLong()
         */
        @Override
        public OptionalDouble average() {
            return OptionalDouble.of(sumToLong() / 6d);
        }

        /**
         * Returns the arithmetic mean of the two middle elements in sorted order as a {@code double}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of(6, 5, 4, 3, 2, 1).median();   // returns 3.5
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
         * IntTuple.of(6, 5, 4, 3, 2, 1).lowerMedian();   // returns 3
         * }</pre>
         *
         * @return the lower median
         * @see #median()
         */
        @Override
        public int lowerMedian() {
            return IntegralMedian.lower(_1, _2, _3, _4, _5, _6);
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.IntTuple6 tuple = IntTuple.of(1, 2, 3, 4, 5, 6);
         * assert tuple.reversed()._1 == tuple._6;
         * assert tuple.reversed()._6 == tuple._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_6, _5, _4, _3, _2, _1)}
         */
        @Override
        public IntTuple6 reversed() {
            return new IntTuple6(_6, _5, _4, _3, _2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.IntTuple6 tuple = IntTuple.of(1, 2, 3, 4, 5, 6);
         * tuple.contains(1);    // returns true
         * tuple.contains(10);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final int value) {
            return _1 == value || _2 == value || _3 == value || _4 == value || _5 == value || _6 == value;
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.IntTuple6 tuple = IntTuple.of(1, 2, 3, 4, 5, 6);
         * IntList seen = new IntList();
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
        public <E extends Exception> void forEach(final Throwables.IntConsumer<E> action) throws IllegalArgumentException, E {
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
         * IntTuple.IntTuple6 tuple = IntTuple.of(1, 2, 3, 4, 5, 6);
         * assert tuple.hashCode() == java.util.Arrays.hashCode(tuple.toArray());
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            return ((P5 * _1 + P4 * _2) + (P3 * _3 + P2 * _4)) + (P1 * _5 + (P6 + _6));
        }

        /**
         * Tests whether {@code obj} is an {@code IntTuple6} with equal elements in the same order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.IntTuple6 tuple = IntTuple.of(1, 2, 3, 4, 5, 6);
         * var copy = IntTuple.of(1, 2, 3, 4, 5, 6);
         * tuple.equals(copy);            // returns true
         * tuple.equals(IntTuple.of());   // returns false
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
            } else if (!(obj instanceof final IntTuple6 other)) {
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
         * IntTuple.of(1, 2, 3, 4, 5, 6).toString();   // returns "(1, 2, 3, 4, 5, 6)"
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
        public int[] toArray() {
            return new int[] { _1, _2, _3, _4, _5, _6 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public IntList toList() {
            return IntList.of(new int[] { _1, _2, _3, _4, _5, _6 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public IntStream stream() {
            return IntStream.of(new int[] { _1, _2, _3, _4, _5, _6 });
        }
    }

    /**
     * An immutable tuple of seven {@code int} values.
     *
     * <p>The public final fields {@link #_1} through {@link #_7} hold the values in argument order.
     * Use {@link #forEach(Throwables.IntConsumer) forEach} or {@link #stream()} to visit individual values.
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} operate on the whole tuple.</p>
     *
     * <pre>{@code
     * IntTuple.IntTuple7 tuple = IntTuple.of(1, 2, 3, 4, 5, 6, 7);
     * assert tuple._1 == 1;
     * assert tuple.reversed()._1 == tuple._7;
     * }</pre>
     *
     * @see IntTuple#of(int, int, int, int, int, int, int)
     */
    public static final class IntTuple7 extends IntTuple<IntTuple7> {

        /** The first {@code int} value in this tuple. */
        public final int _1;
        /** The second {@code int} value in this tuple. */
        public final int _2;
        /** The third {@code int} value in this tuple. */
        public final int _3;
        /** The fourth {@code int} value in this tuple. */
        public final int _4;
        /** The fifth {@code int} value in this tuple. */
        public final int _5;
        /** The sixth {@code int} value in this tuple. */
        public final int _6;
        /** The seventh {@code int} value in this tuple. */
        public final int _7;

        /**
         * Constructs a tuple with all elements set to {@code 0}.
         */
        IntTuple7() {
            this(0, 0, 0, 0, 0, 0, 0);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code int} value
         * @param _2 the second {@code int} value
         * @param _3 the third {@code int} value
         * @param _4 the fourth {@code int} value
         * @param _5 the fifth {@code int} value
         * @param _6 the sixth {@code int} value
         * @param _7 the seventh {@code int} value
         */
        IntTuple7(final int _1, final int _2, final int _3, final int _4, final int _5, final int _6, final int _7) {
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
         * IntTuple.of(1, 2, 3, 4, 5, 6, 7).arity();   // returns 7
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
         * IntTuple.of(7, 6, 5, 4, 3, 2, 1).min();   // returns 1
         * }</pre>
         *
         * @return the smallest element
         * @see #max()
         */
        @Override
        public int min() {
            return Math.min(Math.min(Math.min(_1, _2), Math.min(_3, _4)), Math.min(Math.min(_5, _6), _7));
        }

        /**
         * Returns the largest element in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of(7, 6, 5, 4, 3, 2, 1).max();   // returns 7
         * }</pre>
         *
         * @return the largest element
         * @see #min()
         */
        @Override
        public int max() {
            return Math.max(Math.max(Math.max(_1, _2), Math.max(_3, _4)), Math.max(Math.max(_5, _6), _7));
        }

        /**
         * Returns the sum of the elements as an {@code int}.
         * Only the final total must fit in an {@code int}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of(1, 2, 3, 4, 5, 6, 7).sum();   // returns 28
         * }</pre>
         *
         * @return the sum of the elements
         * @throws ArithmeticException if the final sum does not fit in an {@code int}
         * @see #sumToLong()
         * @see #average()
         */
        @Override
        public int sum() throws ArithmeticException {
            return Math.toIntExact(sumToLong());
        }

        /**
         * Returns the exact sum of the elements as a {@code long}, even when {@link #sum()} would overflow.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of(1, 2, 3, 4, 5, 6, 7).sumToLong();   // returns 28L
         * }</pre>
         *
         * @return the exact sum of the elements as a {@code long}
         * @see #sum()
         * @see #average()
         */
        @Override
        public long sumToLong() {
            return (((long) _1 + _2) + ((long) _3 + _4)) + (((long) _5 + _6) + _7);
        }

        /**
         * Returns the arithmetic mean of the elements as an {@link OptionalDouble}.
         * The mean uses the exact total from {@link #sumToLong()}, even when {@link #sum()} would overflow.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of(1, 2, 3, 4, 5, 6, 7).average().getAsDouble();   // returns 4.0
         * }</pre>
         *
         * @return an {@link OptionalDouble} containing the arithmetic mean
         * @see #sum()
         * @see #sumToLong()
         */
        @Override
        public OptionalDouble average() {
            return OptionalDouble.of(sumToLong() / 7d);
        }

        /**
         * Returns the middle element in sorted order, converted to {@code double}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of(7, 6, 5, 4, 3, 2, 1).median();   // returns 4.0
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
         * IntTuple.of(7, 6, 5, 4, 3, 2, 1).lowerMedian();   // returns 4
         * }</pre>
         *
         * @return the lower median
         * @see #median()
         */
        @Override
        public int lowerMedian() {
            return IntegralMedian.of(_1, _2, _3, _4, _5, _6, _7);
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.IntTuple7 tuple = IntTuple.of(1, 2, 3, 4, 5, 6, 7);
         * assert tuple.reversed()._1 == tuple._7;
         * assert tuple.reversed()._7 == tuple._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_7, _6, _5, _4, _3, _2, _1)}
         */
        @Override
        public IntTuple7 reversed() {
            return new IntTuple7(_7, _6, _5, _4, _3, _2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.IntTuple7 tuple = IntTuple.of(1, 2, 3, 4, 5, 6, 7);
         * tuple.contains(1);    // returns true
         * tuple.contains(10);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final int value) {
            return _1 == value || _2 == value || _3 == value || _4 == value || _5 == value || _6 == value || _7 == value;
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.IntTuple7 tuple = IntTuple.of(1, 2, 3, 4, 5, 6, 7);
         * IntList seen = new IntList();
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
        public <E extends Exception> void forEach(final Throwables.IntConsumer<E> action) throws IllegalArgumentException, E {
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
         * IntTuple.IntTuple7 tuple = IntTuple.of(1, 2, 3, 4, 5, 6, 7);
         * assert tuple.hashCode() == java.util.Arrays.hashCode(tuple.toArray());
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            return ((P6 * _1 + P5 * _2) + (P4 * _3 + P3 * _4)) + ((P2 * _5 + P1 * _6) + (P7 + _7));
        }

        /**
         * Tests whether {@code obj} is an {@code IntTuple7} with equal elements in the same order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.IntTuple7 tuple = IntTuple.of(1, 2, 3, 4, 5, 6, 7);
         * var copy = IntTuple.of(1, 2, 3, 4, 5, 6, 7);
         * tuple.equals(copy);            // returns true
         * tuple.equals(IntTuple.of());   // returns false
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
            } else if (!(obj instanceof final IntTuple7 other)) {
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
         * IntTuple.of(1, 2, 3, 4, 5, 6, 7).toString();   // returns "(1, 2, 3, 4, 5, 6, 7)"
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
        public int[] toArray() {
            return new int[] { _1, _2, _3, _4, _5, _6, _7 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public IntList toList() {
            return IntList.of(new int[] { _1, _2, _3, _4, _5, _6, _7 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public IntStream stream() {
            return IntStream.of(new int[] { _1, _2, _3, _4, _5, _6, _7 });
        }
    }

    /**
     * An immutable tuple of eight {@code int} values.
     *
     * <p>The public final fields {@link #_1} through {@link #_8} hold the values in argument order.
     * Use {@link #forEach(Throwables.IntConsumer) forEach} or {@link #stream()} to visit individual values.
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} operate on the whole tuple.</p>
     *
     * <pre>{@code
     * IntTuple.IntTuple8 tuple = IntTuple.of(1, 2, 3, 4, 5, 6, 7, 8);
     * assert tuple._1 == 1;
     * assert tuple.reversed()._1 == tuple._8;
     * }</pre>
     *
     * @see IntTuple#of(int, int, int, int, int, int, int, int)
     * @deprecated Prefer a record or class with named components for eight {@code int} values.
     */
    @Deprecated
    public static final class IntTuple8 extends IntTuple<IntTuple8> {

        /** The first {@code int} value in this tuple. */
        public final int _1;
        /** The second {@code int} value in this tuple. */
        public final int _2;
        /** The third {@code int} value in this tuple. */
        public final int _3;
        /** The fourth {@code int} value in this tuple. */
        public final int _4;
        /** The fifth {@code int} value in this tuple. */
        public final int _5;
        /** The sixth {@code int} value in this tuple. */
        public final int _6;
        /** The seventh {@code int} value in this tuple. */
        public final int _7;
        /** The eighth {@code int} value in this tuple. */
        public final int _8;

        /**
         * Constructs a tuple with all elements set to {@code 0}.
         */
        IntTuple8() {
            this(0, 0, 0, 0, 0, 0, 0, 0);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code int} value
         * @param _2 the second {@code int} value
         * @param _3 the third {@code int} value
         * @param _4 the fourth {@code int} value
         * @param _5 the fifth {@code int} value
         * @param _6 the sixth {@code int} value
         * @param _7 the seventh {@code int} value
         * @param _8 the eighth {@code int} value
         */
        IntTuple8(final int _1, final int _2, final int _3, final int _4, final int _5, final int _6, final int _7, final int _8) {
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
         * IntTuple.of(1, 2, 3, 4, 5, 6, 7, 8).arity();   // returns 8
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
         * IntTuple.of(8, 7, 6, 5, 4, 3, 2, 1).min();   // returns 1
         * }</pre>
         *
         * @return the smallest element
         * @see #max()
         */
        @Override
        public int min() {
            return Math.min(Math.min(Math.min(_1, _2), Math.min(_3, _4)), Math.min(Math.min(_5, _6), Math.min(_7, _8)));
        }

        /**
         * Returns the largest element in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of(8, 7, 6, 5, 4, 3, 2, 1).max();   // returns 8
         * }</pre>
         *
         * @return the largest element
         * @see #min()
         */
        @Override
        public int max() {
            return Math.max(Math.max(Math.max(_1, _2), Math.max(_3, _4)), Math.max(Math.max(_5, _6), Math.max(_7, _8)));
        }

        /**
         * Returns the sum of the elements as an {@code int}.
         * Only the final total must fit in an {@code int}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of(1, 2, 3, 4, 5, 6, 7, 8).sum();   // returns 36
         * }</pre>
         *
         * @return the sum of the elements
         * @throws ArithmeticException if the final sum does not fit in an {@code int}
         * @see #sumToLong()
         * @see #average()
         */
        @Override
        public int sum() throws ArithmeticException {
            return Math.toIntExact(sumToLong());
        }

        /**
         * Returns the exact sum of the elements as a {@code long}, even when {@link #sum()} would overflow.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of(1, 2, 3, 4, 5, 6, 7, 8).sumToLong();   // returns 36L
         * }</pre>
         *
         * @return the exact sum of the elements as a {@code long}
         * @see #sum()
         * @see #average()
         */
        @Override
        public long sumToLong() {
            return (((long) _1 + _2) + ((long) _3 + _4)) + (((long) _5 + _6) + ((long) _7 + _8));
        }

        /**
         * Returns the arithmetic mean of the elements as an {@link OptionalDouble}.
         * The mean uses the exact total from {@link #sumToLong()}, even when {@link #sum()} would overflow.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of(1, 2, 3, 4, 5, 6, 7, 8).average().getAsDouble();   // returns 4.5
         * }</pre>
         *
         * @return an {@link OptionalDouble} containing the arithmetic mean
         * @see #sum()
         * @see #sumToLong()
         */
        @Override
        public OptionalDouble average() {
            return OptionalDouble.of(sumToLong() * 0.125d);
        }

        /**
         * Returns the arithmetic mean of the two middle elements in sorted order as a {@code double}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of(8, 7, 6, 5, 4, 3, 2, 1).median();   // returns 4.5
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
         * IntTuple.of(8, 7, 6, 5, 4, 3, 2, 1).lowerMedian();   // returns 4
         * }</pre>
         *
         * @return the lower median
         * @see #median()
         */
        @Override
        public int lowerMedian() {
            return IntegralMedian.lower(_1, _2, _3, _4, _5, _6, _7, _8);
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.IntTuple8 tuple = IntTuple.of(1, 2, 3, 4, 5, 6, 7, 8);
         * assert tuple.reversed()._1 == tuple._8;
         * assert tuple.reversed()._8 == tuple._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_8, _7, _6, _5, _4, _3, _2, _1)}
         */
        @Override
        public IntTuple8 reversed() {
            return new IntTuple8(_8, _7, _6, _5, _4, _3, _2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.IntTuple8 tuple = IntTuple.of(1, 2, 3, 4, 5, 6, 7, 8);
         * tuple.contains(1);    // returns true
         * tuple.contains(10);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final int value) {
            return _1 == value || _2 == value || _3 == value || _4 == value || _5 == value || _6 == value || _7 == value || _8 == value;
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.IntTuple8 tuple = IntTuple.of(1, 2, 3, 4, 5, 6, 7, 8);
         * IntList seen = new IntList();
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
        public <E extends Exception> void forEach(final Throwables.IntConsumer<E> action) throws IllegalArgumentException, E {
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
         * IntTuple.IntTuple8 tuple = IntTuple.of(1, 2, 3, 4, 5, 6, 7, 8);
         * assert tuple.hashCode() == java.util.Arrays.hashCode(tuple.toArray());
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            int result = 31 * (31 + _1) + _2;
            result = 31 * result + _3;
            result = 31 * result + _4;
            result = 31 * result + _5;
            result = 31 * result + _6;
            result = 31 * result + _7;
            return 31 * result + _8;
        }

        /**
         * Tests whether {@code obj} is an {@code IntTuple8} with equal elements in the same order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.IntTuple8 tuple = IntTuple.of(1, 2, 3, 4, 5, 6, 7, 8);
         * var copy = IntTuple.of(1, 2, 3, 4, 5, 6, 7, 8);
         * tuple.equals(copy);            // returns true
         * tuple.equals(IntTuple.of());   // returns false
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
            } else if (!(obj instanceof final IntTuple8 other)) {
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
         * IntTuple.of(1, 2, 3, 4, 5, 6, 7, 8).toString();   // returns "(1, 2, 3, 4, 5, 6, 7, 8)"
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
        public int[] toArray() {
            return new int[] { _1, _2, _3, _4, _5, _6, _7, _8 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public IntList toList() {
            return IntList.of(new int[] { _1, _2, _3, _4, _5, _6, _7, _8 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public IntStream stream() {
            return IntStream.of(new int[] { _1, _2, _3, _4, _5, _6, _7, _8 });
        }
    }

    /**
     * An immutable tuple of nine {@code int} values.
     *
     * <p>The public final fields {@link #_1} through {@link #_9} hold the values in argument order.
     * Use {@link #forEach(Throwables.IntConsumer) forEach} or {@link #stream()} to visit individual values.
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} operate on the whole tuple.</p>
     *
     * <pre>{@code
     * IntTuple.IntTuple9 tuple = IntTuple.of(1, 2, 3, 4, 5, 6, 7, 8, 9);
     * assert tuple._1 == 1;
     * assert tuple.reversed()._1 == tuple._9;
     * }</pre>
     *
     * @see IntTuple#of(int, int, int, int, int, int, int, int, int)
     * @deprecated Prefer a record or class with named components for nine {@code int} values.
     */
    @Deprecated
    public static final class IntTuple9 extends IntTuple<IntTuple9> {

        /** The first {@code int} value in this tuple. */
        public final int _1;
        /** The second {@code int} value in this tuple. */
        public final int _2;
        /** The third {@code int} value in this tuple. */
        public final int _3;
        /** The fourth {@code int} value in this tuple. */
        public final int _4;
        /** The fifth {@code int} value in this tuple. */
        public final int _5;
        /** The sixth {@code int} value in this tuple. */
        public final int _6;
        /** The seventh {@code int} value in this tuple. */
        public final int _7;
        /** The eighth {@code int} value in this tuple. */
        public final int _8;
        /** The ninth {@code int} value in this tuple. */
        public final int _9;

        /**
         * Constructs a tuple with all elements set to {@code 0}.
         */
        IntTuple9() {
            this(0, 0, 0, 0, 0, 0, 0, 0, 0);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code int} value
         * @param _2 the second {@code int} value
         * @param _3 the third {@code int} value
         * @param _4 the fourth {@code int} value
         * @param _5 the fifth {@code int} value
         * @param _6 the sixth {@code int} value
         * @param _7 the seventh {@code int} value
         * @param _8 the eighth {@code int} value
         * @param _9 the ninth {@code int} value
         */
        IntTuple9(final int _1, final int _2, final int _3, final int _4, final int _5, final int _6, final int _7, final int _8, final int _9) {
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
         * IntTuple.of(1, 2, 3, 4, 5, 6, 7, 8, 9).arity();   // returns 9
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
         * IntTuple.of(9, 8, 7, 6, 5, 4, 3, 2, 1).min();   // returns 1
         * }</pre>
         *
         * @return the smallest element
         * @see #max()
         */
        @Override
        public int min() {
            return Math.min(Math.min(Math.min(Math.min(_1, _2), Math.min(_3, _4)), Math.min(Math.min(_5, _6), Math.min(_7, _8))), _9);
        }

        /**
         * Returns the largest element in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of(9, 8, 7, 6, 5, 4, 3, 2, 1).max();   // returns 9
         * }</pre>
         *
         * @return the largest element
         * @see #min()
         */
        @Override
        public int max() {
            return Math.max(Math.max(Math.max(Math.max(_1, _2), Math.max(_3, _4)), Math.max(Math.max(_5, _6), Math.max(_7, _8))), _9);
        }

        /**
         * Returns the sum of the elements as an {@code int}.
         * Only the final total must fit in an {@code int}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of(1, 2, 3, 4, 5, 6, 7, 8, 9).sum();   // returns 45
         * }</pre>
         *
         * @return the sum of the elements
         * @throws ArithmeticException if the final sum does not fit in an {@code int}
         * @see #sumToLong()
         * @see #average()
         */
        @Override
        public int sum() throws ArithmeticException {
            return Math.toIntExact(sumToLong());
        }

        /**
         * Returns the exact sum of the elements as a {@code long}, even when {@link #sum()} would overflow.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of(1, 2, 3, 4, 5, 6, 7, 8, 9).sumToLong();   // returns 45L
         * }</pre>
         *
         * @return the exact sum of the elements as a {@code long}
         * @see #sum()
         * @see #average()
         */
        @Override
        public long sumToLong() {
            return ((((long) _1 + _2) + ((long) _3 + _4)) + (((long) _5 + _6) + ((long) _7 + _8))) + _9;
        }

        /**
         * Returns the arithmetic mean of the elements as an {@link OptionalDouble}.
         * The mean uses the exact total from {@link #sumToLong()}, even when {@link #sum()} would overflow.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of(1, 2, 3, 4, 5, 6, 7, 8, 9).average().getAsDouble();   // returns 5.0
         * }</pre>
         *
         * @return an {@link OptionalDouble} containing the arithmetic mean
         * @see #sum()
         * @see #sumToLong()
         */
        @Override
        public OptionalDouble average() {
            return OptionalDouble.of(sumToLong() / 9d);
        }

        /**
         * Returns the middle element in sorted order, converted to {@code double}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.of(9, 8, 7, 6, 5, 4, 3, 2, 1).median();   // returns 5.0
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
         * IntTuple.of(9, 8, 7, 6, 5, 4, 3, 2, 1).lowerMedian();   // returns 5
         * }</pre>
         *
         * @return the lower median
         * @see #median()
         */
        @Override
        public int lowerMedian() {
            return IntegralMedian.of(_1, _2, _3, _4, _5, _6, _7, _8, _9);
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.IntTuple9 tuple = IntTuple.of(1, 2, 3, 4, 5, 6, 7, 8, 9);
         * assert tuple.reversed()._1 == tuple._9;
         * assert tuple.reversed()._9 == tuple._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_9, _8, _7, _6, _5, _4, _3, _2, _1)}
         */
        @Override
        public IntTuple9 reversed() {
            return new IntTuple9(_9, _8, _7, _6, _5, _4, _3, _2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.IntTuple9 tuple = IntTuple.of(1, 2, 3, 4, 5, 6, 7, 8, 9);
         * tuple.contains(1);    // returns true
         * tuple.contains(10);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final int value) {
            return _1 == value || _2 == value || _3 == value || _4 == value || _5 == value || _6 == value || _7 == value || _8 == value || _9 == value;
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.IntTuple9 tuple = IntTuple.of(1, 2, 3, 4, 5, 6, 7, 8, 9);
         * IntList seen = new IntList();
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
        public <E extends Exception> void forEach(final Throwables.IntConsumer<E> action) throws IllegalArgumentException, E {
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
         * IntTuple.IntTuple9 tuple = IntTuple.of(1, 2, 3, 4, 5, 6, 7, 8, 9);
         * assert tuple.hashCode() == java.util.Arrays.hashCode(tuple.toArray());
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            int result = 31 * (31 + _1) + _2;
            result = 31 * result + _3;
            result = 31 * result + _4;
            result = 31 * result + _5;
            result = 31 * result + _6;
            result = 31 * result + _7;
            result = 31 * result + _8;
            return 31 * result + _9;
        }

        /**
         * Tests whether {@code obj} is an {@code IntTuple9} with equal elements in the same order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * IntTuple.IntTuple9 tuple = IntTuple.of(1, 2, 3, 4, 5, 6, 7, 8, 9);
         * var copy = IntTuple.of(1, 2, 3, 4, 5, 6, 7, 8, 9);
         * tuple.equals(copy);            // returns true
         * tuple.equals(IntTuple.of());   // returns false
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
            } else if (!(obj instanceof final IntTuple9 other)) {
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
         * IntTuple.of(1, 2, 3, 4, 5, 6, 7, 8, 9).toString();   // returns "(1, 2, 3, 4, 5, 6, 7, 8, 9)"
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
        public int[] toArray() {
            return new int[] { _1, _2, _3, _4, _5, _6, _7, _8, _9 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public IntList toList() {
            return IntList.of(new int[] { _1, _2, _3, _4, _5, _6, _7, _8, _9 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public IntStream stream() {
            return IntStream.of(new int[] { _1, _2, _3, _4, _5, _6, _7, _8, _9 });
        }
    }

}
