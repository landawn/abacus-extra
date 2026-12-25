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
import com.landawn.abacus.util.CharTuple.CharTuple0;
import com.landawn.abacus.util.CharTuple.CharTuple1;
import com.landawn.abacus.util.CharTuple.CharTuple2;
import com.landawn.abacus.util.CharTuple.CharTuple3;
import com.landawn.abacus.util.CharTuple.CharTuple4;
import com.landawn.abacus.util.CharTuple.CharTuple5;
import com.landawn.abacus.util.CharTuple.CharTuple6;
import com.landawn.abacus.util.CharTuple.CharTuple7;
import com.landawn.abacus.util.CharTuple.CharTuple8;
import com.landawn.abacus.util.CharTuple.CharTuple9;
import com.landawn.abacus.util.stream.CharStream;
import com.landawn.abacus.util.u.Optional;
import com.landawn.abacus.util.u.OptionalDouble;

/**
 * The sealed base class for immutable tuples of zero to nine {@code char} values.
 *
 * <p>Use {@link #of()} for the shared empty tuple or pass individual values to the matching
 * {@code of(...)} overload. Each nested class has a fixed {@link #arity() arity} and stores
 * its values in public final fields named {@code _1}, {@code _2}, and so on, in argument order.</p>
 *
 * <pre>{@code
 * CharTuple.CharTuple2 pair = CharTuple.of('A', 'B');
 * assert pair.lowerMedian() == 'A';
 * assert pair.median() == 65.5;
 * }</pre>
 *
 * <p>The array factory {@link #from(char[])} is deprecated. The eight- and nine-argument
 * {@code of(...)} factories and their result types, {@link CharTuple8} and {@link CharTuple9}, are also deprecated.
 * For eight or nine values, prefer a record or class with named components.</p>
 *
 * <h2>Working with tuples</h2>
 * <p>Use {@link #contains(char)} to test membership and {@link #reversed()} to reverse the order.
 * {@link #forEach(Throwables.CharConsumer) forEach} and {@link #stream()} preserve element order.
 * {@link #toArray()} and {@link #toList()} return independent copies.</p>
 *
 * <p>{@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
 * {@link #filter(Throwables.Predicate) filter} pass the whole tuple to the callback exactly once,
 * even when the tuple is empty. {@link CharTuple2} and {@link CharTuple3} also offer overloads
 * that pass the values as separate primitive arguments. {@link #toOptional()} always returns
 * a present optional, including for an empty tuple.</p>
 *
 * <h2>Numeric behavior</h2>
 * <p>Each {@code char} is an unsigned UTF-16 code unit from {@code 0} to {@code 65535}.
 * A surrogate pair contributes two values. {@link #sum()} returns the exact total as an {@code int}.
 * {@link #average()} returns the arithmetic mean as an {@link OptionalDouble}.</p>
 *
 * <p>{@link #min()} and {@link #max()} return the smallest and largest values as {@code char}.
 * {@link #lowerMedian()} returns a {@code char} and {@link #median()} returns a {@code double}.
 * Both use the middle element in sorted order when the number of values is odd. When it is even,
 * {@code lowerMedian()} selects the lower middle value and {@code median()} averages the two middle values.</p>
 *
 * <p>For the {@link CharTuple0 empty tuple}, {@link #sum()} returns {@code 0}, and
 * {@link #average()} returns an empty {@link OptionalDouble}.
 * {@link #min()}, {@link #max()}, {@link #lowerMedian()}, and {@link #median()} throw
 * {@link NoSuchElementException}.</p>
 *
 * @param <TP> the concrete tuple type returned by {@link #reversed()}, wrapped by {@link #filter(Throwables.Predicate)}
 *        and {@link #toOptional()}, and passed to whole-tuple callbacks
 * @see PrimitiveTuple
 * @see BooleanTuple
 * @see ByteTuple
 * @see ShortTuple
 * @see IntTuple
 * @see LongTuple
 * @see FloatTuple
 * @see DoubleTuple
 */
@SuppressWarnings("java:S116")
@com.landawn.abacus.annotation.Immutable
public abstract sealed class CharTuple<TP extends CharTuple<TP>> extends PrimitiveTuple<TP>
        permits CharTuple0, CharTuple1, CharTuple2, CharTuple3, CharTuple4, CharTuple5, CharTuple6, CharTuple7, CharTuple8, CharTuple9 {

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
     * Initializes the base class of the nested {@code char} tuple types.
     */
    CharTuple() {
    }

    /**
     * Returns the shared empty {@code char} tuple.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * CharTuple.CharTuple0 empty = CharTuple.of();
     * empty.arity();   // returns 0
     * }</pre>
     *
     * @return the shared tuple of arity zero
     */
    public static CharTuple0 of() {
        return CharTuple0.EMPTY;
    }

    /**
     * Creates a new {@link CharTuple1} containing one {@code char} value.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * CharTuple.CharTuple1 single = CharTuple.of('A');
     * assert single._1 == 'A';
     * }</pre>
     *
     * @param _1 the only {@code char} value
     * @return a new tuple containing the specified value
     */
    public static CharTuple1 of(final char _1) {
        return new CharTuple1(_1);
    }

    /**
     * Creates a new {@link CharTuple2} containing two {@code char} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * CharTuple.CharTuple2 pair = CharTuple.of('A', 'B');
     * assert pair._1 == 'A';
     * assert pair._2 == 'B';
     * }</pre>
     *
     * @param _1 the first {@code char} value
     * @param _2 the second {@code char} value
     * @return a new tuple containing the specified values
     */
    public static CharTuple2 of(final char _1, final char _2) {
        return new CharTuple2(_1, _2);
    }

    /**
     * Creates a new {@link CharTuple3} containing three {@code char} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * CharTuple.CharTuple3 triple = CharTuple.of('A', 'B', 'C');
     * assert triple._1 == 'A';
     * assert triple._3 == 'C';
     * }</pre>
     *
     * @param _1 the first {@code char} value
     * @param _2 the second {@code char} value
     * @param _3 the third {@code char} value
     * @return a new tuple containing the specified values
     */
    public static CharTuple3 of(final char _1, final char _2, final char _3) {
        return new CharTuple3(_1, _2, _3);
    }

    /**
     * Creates a new {@link CharTuple4} containing four {@code char} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * CharTuple.CharTuple4 tuple = CharTuple.of('A', 'B', 'C', 'D');
     * assert tuple._1 == 'A';
     * assert tuple._4 == 'D';
     * }</pre>
     *
     * @param _1 the first {@code char} value
     * @param _2 the second {@code char} value
     * @param _3 the third {@code char} value
     * @param _4 the fourth {@code char} value
     * @return a new tuple containing the specified values
     */
    public static CharTuple4 of(final char _1, final char _2, final char _3, final char _4) {
        return new CharTuple4(_1, _2, _3, _4);
    }

    /**
     * Creates a new {@link CharTuple5} containing five {@code char} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * CharTuple.CharTuple5 tuple = CharTuple.of('A', 'B', 'C', 'D', 'E');
     * assert tuple._1 == 'A';
     * assert tuple._5 == 'E';
     * }</pre>
     *
     * @param _1 the first {@code char} value
     * @param _2 the second {@code char} value
     * @param _3 the third {@code char} value
     * @param _4 the fourth {@code char} value
     * @param _5 the fifth {@code char} value
     * @return a new tuple containing the specified values
     */
    public static CharTuple5 of(final char _1, final char _2, final char _3, final char _4, final char _5) {
        return new CharTuple5(_1, _2, _3, _4, _5);
    }

    /**
     * Creates a new {@link CharTuple6} containing six {@code char} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * CharTuple.CharTuple6 tuple = CharTuple.of('A', 'B', 'C', 'D', 'E', 'F');
     * assert tuple._1 == 'A';
     * assert tuple._6 == 'F';
     * }</pre>
     *
     * @param _1 the first {@code char} value
     * @param _2 the second {@code char} value
     * @param _3 the third {@code char} value
     * @param _4 the fourth {@code char} value
     * @param _5 the fifth {@code char} value
     * @param _6 the sixth {@code char} value
     * @return a new tuple containing the specified values
     */
    public static CharTuple6 of(final char _1, final char _2, final char _3, final char _4, final char _5, final char _6) {
        return new CharTuple6(_1, _2, _3, _4, _5, _6);
    }

    /**
     * Creates a new {@link CharTuple7} containing seven {@code char} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * CharTuple.CharTuple7 tuple = CharTuple.of('A', 'B', 'C', 'D', 'E', 'F', 'G');
     * assert tuple._1 == 'A';
     * assert tuple._7 == 'G';
     * }</pre>
     *
     * @param _1 the first {@code char} value
     * @param _2 the second {@code char} value
     * @param _3 the third {@code char} value
     * @param _4 the fourth {@code char} value
     * @param _5 the fifth {@code char} value
     * @param _6 the sixth {@code char} value
     * @param _7 the seventh {@code char} value
     * @return a new tuple containing the specified values
     */
    public static CharTuple7 of(final char _1, final char _2, final char _3, final char _4, final char _5, final char _6, final char _7) {
        return new CharTuple7(_1, _2, _3, _4, _5, _6, _7);
    }

    /**
     * Creates a new {@link CharTuple8} containing eight {@code char} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * CharTuple.CharTuple8 tuple = CharTuple.of('A', 'B', 'C', 'D', 'E', 'F', 'G', 'H');
     * assert tuple._1 == 'A';
     * assert tuple._8 == 'H';
     * }</pre>
     *
     * @param _1 the first {@code char} value
     * @param _2 the second {@code char} value
     * @param _3 the third {@code char} value
     * @param _4 the fourth {@code char} value
     * @param _5 the fifth {@code char} value
     * @param _6 the sixth {@code char} value
     * @param _7 the seventh {@code char} value
     * @param _8 the eighth {@code char} value
     * @return a new tuple containing the specified values
     * @deprecated Prefer a record or class with named components for eight {@code char} values.
     */
    @Deprecated
    public static CharTuple8 of(final char _1, final char _2, final char _3, final char _4, final char _5, final char _6, final char _7, final char _8) {
        return new CharTuple8(_1, _2, _3, _4, _5, _6, _7, _8);
    }

    /**
     * Creates a new {@link CharTuple9} containing nine {@code char} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * CharTuple.CharTuple9 tuple = CharTuple.of('A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I');
     * assert tuple._1 == 'A';
     * assert tuple._9 == 'I';
     * }</pre>
     *
     * @param _1 the first {@code char} value
     * @param _2 the second {@code char} value
     * @param _3 the third {@code char} value
     * @param _4 the fourth {@code char} value
     * @param _5 the fifth {@code char} value
     * @param _6 the sixth {@code char} value
     * @param _7 the seventh {@code char} value
     * @param _8 the eighth {@code char} value
     * @param _9 the ninth {@code char} value
     * @return a new tuple containing the specified values
     * @deprecated Prefer a record or class with named components for nine {@code char} values.
     */
    @Deprecated
    public static CharTuple9 of(final char _1, final char _2, final char _3, final char _4, final char _5, final char _6, final char _7, final char _8,
            final char _9) {
        return new CharTuple9(_1, _2, _3, _4, _5, _6, _7, _8, _9);
    }

    /**
     * Copies up to nine values into a tuple whose arity is determined by the array length.
     * A {@code null} or empty array yields the shared empty tuple. Subsequent changes to the
     * array leave the tuple unchanged.
     *
     * <p>Because the arity depends on the array length at runtime, this method returns
     * {@code CharTuple<?>}. Use pattern matching to narrow the concrete subtype, or call an
     * {@code of(...)} overload when the arity is known.</p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * char[] values = {'A', 'B'};
     * CharTuple<?> tuple = CharTuple.from(values);
     * if (tuple instanceof CharTuple.CharTuple2 pair) {
     *     assert pair._1 == values[0] && pair._2 == values[1];
     * }
     * CharTuple.from(null).arity();   // returns 0
     * CharTuple.from(new char[10]);   // throws IllegalArgumentException
     * }</pre>
     *
     * @param values the values in array order, or {@code null} for an empty tuple
     * @return the tuple of the corresponding arity
     * @throws IllegalArgumentException if the array has more than nine elements
     * @deprecated Prefer the {@code of(...)} overloads when the arity is known.
     * @see #of()
     * @see #of(char)
     */
    @Deprecated
    public static CharTuple<?> from(final char[] values) throws IllegalArgumentException {
        if (values == null || values.length == 0) {
            return CharTuple0.EMPTY;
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
     * Elements are compared as unsigned UTF-16 code units, so {@code 'Z'} precedes {@code 'a'}.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * CharTuple.of('C', 'A', 'B').min();   // returns 'A'
     * CharTuple.of('a', 'Z').min();        // returns 'Z'
     * CharTuple.of().min();                // throws NoSuchElementException
     * }</pre>
     *
     * @return the smallest element
     * @throws NoSuchElementException if this tuple is empty
     * @see #max()
     * @see #median()
     * @see #lowerMedian()
     */
    public abstract char min() throws NoSuchElementException;

    /**
     * Returns the largest element in this tuple.
     * Elements are compared as unsigned UTF-16 code units, so {@code 'Z'} precedes {@code 'a'}.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * CharTuple.of('C', 'A', 'B').max();   // returns 'C'
     * CharTuple.of('a', 'Z').max();        // returns 'a'
     * CharTuple.of().max();                // throws NoSuchElementException
     * }</pre>
     *
     * @return the largest element
     * @throws NoSuchElementException if this tuple is empty
     * @see #min()
     * @see #median()
     * @see #lowerMedian()
     */
    public abstract char max() throws NoSuchElementException;

    /**
     * Returns the sum of the elements as an {@code int}.
     * Each element contributes its unsigned UTF-16 code unit value. The largest possible total,
     * {@code 9 * Character.MAX_VALUE} (589815), fits in an {@code int}.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * CharTuple.of('A', 'B', 'C').sum();                             // returns 198
     * CharTuple.of().sum();                                          // returns 0
     * CharTuple.of(Character.MAX_VALUE, Character.MAX_VALUE).sum();  // returns 131070
     * }</pre>
     *
     * @return the sum, or {@code 0} if this tuple is empty
     * @see #average()
     */
    public abstract int sum();

    /**
     * Returns the arithmetic mean of the elements as an {@link OptionalDouble}.
     * The exact sum is divided by the arity in {@code double} precision.
     * Each element contributes its unsigned UTF-16 code unit value.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * CharTuple.of('A', 'B').average().getAsDouble();   // returns 65.5
     * CharTuple.of().average().isEmpty();               // returns true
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
     * Elements are ordered by unsigned UTF-16 code unit value.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * CharTuple.of('C', 'A', 'B').median();        // returns 66.0
     * CharTuple.of('D', 'A', 'C', 'B').median();   // returns 66.5
     * CharTuple.of().median();                     // throws NoSuchElementException
     * }</pre>
     *
     * @return the statistical median
     * @throws NoSuchElementException if this tuple is empty
     * @see #lowerMedian()
     * @see #average()
     * @see #min()
     * @see #max()
     */
    public abstract double median() throws NoSuchElementException;

    /**
     * Returns the lower median as a {@code char}.
     * For odd arities, the result is the middle element in sorted order. For even arities,
     * the result is the lower of the two middle elements. Use {@link #median()} for their mean.
     * Elements are ordered by unsigned UTF-16 code unit value.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * CharTuple.of('C', 'A', 'B').lowerMedian();        // returns 'B'
     * CharTuple.of('D', 'A', 'C', 'B').lowerMedian();   // returns 'B'
     * CharTuple.of().lowerMedian();                     // throws NoSuchElementException
     * }</pre>
     *
     * @return the lower median
     * @throws NoSuchElementException if this tuple is empty
     * @see #median()
     * @see #min()
     * @see #max()
     * @see N#lowerMedian(char...)
     */
    public abstract char lowerMedian() throws NoSuchElementException;

    /**
     * Returns a tuple of the same type and arity with the elements in reverse order.
     * Empty and single-element tuples return themselves. Larger tuples return a new instance.
     *
     * <p>Reversal operates on individual UTF-16 code units. It also reverses the two halves of
     * a surrogate pair, so it does not preserve supplementary Unicode characters.</p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * CharTuple.CharTuple2 pair = CharTuple.of('A', 'B');
     * pair.reversed().equals(CharTuple.of('B', 'A'));   // returns true
     * pair.reversed().reversed().equals(pair);          // returns true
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
     * CharTuple.CharTuple2 pair = CharTuple.of('A', 'B');
     * pair.contains('A');             // returns true
     * pair.contains('J');             // returns false
     * CharTuple.of().contains('A');   // returns false
     * }</pre>
     *
     * @param value the value to search for
     * @return {@code true} if an element equals {@code value}, otherwise {@code false}
     */
    public abstract boolean contains(char value);

    /**
     * Returns a new array of length {@link #arity()} in tuple order. Changing the array
     * leaves this tuple unchanged.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * CharTuple.CharTuple2 pair = CharTuple.of('A', 'B');
     * char[] values = pair.toArray();
     * values[0] = 'B';
     * assert pair._1 == 'A';
     * }</pre>
     *
     * @return a new array containing the elements in tuple order
     * @see #toList()
     * @see #stream()
     */
    public abstract char[] toArray();

    /**
     * Returns a new mutable {@link CharList} in tuple order. Changing the list leaves
     * this tuple and any previously returned lists unchanged.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * CharTuple.CharTuple2 pair = CharTuple.of('A', 'B');
     * CharList values = pair.toList();
     * values.add('C');   // adds a third element to the list
     * assert values.size() == 3 && pair.arity() == 2;
     * }</pre>
     *
     * @return a new mutable list containing the elements in tuple order
     * @see #toArray()
     * @see #stream()
     */
    public CharList toList() {
        return CharList.of(toArray());
    }

    /**
     * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
     * If the action throws, the exception propagates immediately and iteration stops.
     * An empty tuple checks for a {@code null} action but never invokes it.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * CharTuple.CharTuple2 pair = CharTuple.of('A', 'B');
     * CharList seen = new CharList();
     * pair.forEach(seen::add);        // visits the elements in order
     * seen.equals(pair.toList());     // returns true
     * CharTuple.of().forEach(null);   // throws IllegalArgumentException
     * }</pre>
     *
     * @param <E> the type of exception the action may throw
     * @param action the non-null action to invoke for each element
     * @throws IllegalArgumentException if {@code action} is {@code null}
     * @throws E if the action throws an exception
     * @see #stream()
     * @see #accept(Throwables.Consumer)
     */
    public abstract <E extends Exception> void forEach(Throwables.CharConsumer<E> action) throws IllegalArgumentException, E;

    /**
     * Returns a sequential {@link CharStream} in tuple order.
     * Each call returns an independent stream.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * CharTuple.CharTuple2 pair = CharTuple.of('A', 'B');
     * pair.stream().count();             // returns 2L
     * CharTuple.of().stream().count();   // returns 0L
     * }</pre>
     *
     * @return a sequential stream of elements in tuple order
     * @see #toArray()
     * @see #toList()
     * @see #forEach(Throwables.CharConsumer)
     */
    public CharStream stream() {
        return CharStream.of(toArray());
    }

    /**
     * Returns a hash code based on the elements in tuple order.
     * The result matches {@link java.util.Arrays#hashCode(char[]) Arrays.hashCode(toArray())}
     * without allocating an array. The empty tuple has hash code {@code 1}.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * CharTuple.CharTuple2 pair = CharTuple.of('A', 'B');
     * assert pair.hashCode() == java.util.Arrays.hashCode(pair.toArray());
     * CharTuple.of().hashCode();   // returns 1
     * }</pre>
     *
     * @return a hash code consistent with {@link #equals(Object)}
     * @see #equals(Object)
     */
    @Override
    public abstract int hashCode();

    /**
     * Tests whether {@code obj} is a {@code CharTuple} with the same arity and equal elements in the same order.
     * Tuples of different primitive types are distinct.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * CharTuple.CharTuple2 pair = CharTuple.of('A', 'B');
     * pair.equals(CharTuple.of('A', 'B'));   // returns true
     * pair.equals(CharTuple.of());           // returns false
     * pair.equals(CharTuple.of('B', 'A'));   // returns false
     * pair.equals(null);                     // returns false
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
     * Each {@code char} appears without quotes or escaping, including commas, parentheses, and line breaks.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * CharTuple.of('A', 'B').toString();   // returns "(A, B)"
     * CharTuple.of().toString();           // returns "()"
     * }</pre>
     *
     * @return the string representation of this tuple
     */
    @Override
    public abstract String toString();

    /**
     * The empty {@link CharTuple} (arity zero).
     *
     * <p>Use {@link CharTuple#of()} to obtain the shared instance. The constructor is package-private.
     * Because this type is public, a {@code switch} over {@link CharTuple} can match all ten arities
     * without a {@code default} branch.</p>
     *
     * <p>{@link #reversed()} returns this instance. {@link #contains(char)} always returns
     * {@code false}, and {@link #stream()} returns an empty stream.</p>
     *
     * <p>{@link #sum()} returns {@code 0}, and
     * {@link #average()} returns an empty {@link OptionalDouble}.
     * {@link #min()}, {@link #max()}, {@link #lowerMedian()}, and {@link #median()} throw
     * {@link NoSuchElementException}.</p>
     *
     * <pre>{@code
     * CharTuple.CharTuple0 empty = CharTuple.of();
     * assert empty.reversed() == empty;
     * assert empty.toOptional().isPresent();
     * }</pre>
     *
     * @see CharTuple#of()
     */
    public static final class CharTuple0 extends CharTuple<CharTuple0> implements EmptyTuple {

        /** The shared empty {@code char} tuple. */
        private static final CharTuple0 EMPTY = new CharTuple0();

        /**
         * Constructs an empty tuple.
         */
        CharTuple0() {
        }

        /**
         * Returns the number of elements in this tuple, which is always {@code 0}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of().arity();   // returns 0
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
         * CharTuple.of().min();   // throws NoSuchElementException
         * }</pre>
         *
         * @return never returns normally
         * @throws NoSuchElementException always
         * @see #max()
         */
        @Override
        public char min() throws NoSuchElementException {
            throw new NoSuchElementException("Cannot compute min() for an empty tuple");
        }

        /**
         * Always throws {@link NoSuchElementException} because this tuple is empty.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of().max();   // throws NoSuchElementException
         * }</pre>
         *
         * @return never returns normally
         * @throws NoSuchElementException always
         * @see #min()
         */
        @Override
        public char max() throws NoSuchElementException {
            throw new NoSuchElementException("Cannot compute max() for an empty tuple");
        }

        /**
         * Returns {@code 0} because this tuple has no elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of().sum();   // returns 0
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
         * CharTuple.of().average().isEmpty();   // returns true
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
         * CharTuple.of().median();   // throws NoSuchElementException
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
         * CharTuple.of().lowerMedian();   // throws NoSuchElementException
         * }</pre>
         *
         * @return never returns normally
         * @throws NoSuchElementException always
         * @see #median()
         */
        @Override
        public char lowerMedian() throws NoSuchElementException {
            throw new NoSuchElementException("Cannot compute lowerMedian() for an empty tuple");
        }

        /**
         * Returns this tuple because it has no elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.CharTuple0 empty = CharTuple.of();
         * assert empty.reversed() == empty;
         * }</pre>
         *
         * @return {@code this}
         */
        @Override
        public CharTuple0 reversed() {
            return this;
        }

        /**
         * Returns {@code false} because this tuple has no elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of().contains('A');   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code false}
         */
        @Override
        public boolean contains(final char value) {
            return false;
        }

        /**
         * Returns the string {@code "()"} for this empty tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of().toString();   // returns "()"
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
        public char[] toArray() {
            return new char[0];
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public CharList toList() {
            return new CharList();
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public <E extends Exception> void forEach(final Throwables.CharConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public CharStream stream() {
            return CharStream.empty();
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
            return obj instanceof CharTuple0;
        }
    }

    /**
     * An immutable tuple of one {@code char} value.
     *
     * <p>The public final field {@link #_1} holds the only value.
     * {@link #reversed()} returns this instance.</p>
     *
     * <p>{@link #min()}, {@link #max()}, {@link #sum()}, and {@link #lowerMedian()} return the value of {@code _1}.
     * Both {@link #median()} and {@link #average()} use its {@code double} value.
     * The numeric value is the unsigned UTF-16 code unit.</p>
     *
     * <pre>{@code
     * CharTuple.CharTuple1 single = CharTuple.of('A');
     * assert single._1 == 'A';
     * assert single.reversed() == single;
     * }</pre>
     *
     * @see CharTuple#of(char)
     */
    public static final class CharTuple1 extends CharTuple<CharTuple1> {

        /** The only {@code char} value in this tuple. */
        public final char _1;

        /**
         * Constructs a tuple with its element set to {@code (char) 0}.
         */
        CharTuple1() {
            this((char) 0);
        }

        /**
         * Constructs a tuple with the specified value.
         *
         * @param _1 the only {@code char} value
         */
        CharTuple1(final char _1) {
            this._1 = _1;
        }

        /**
         * Returns the number of elements in this tuple, which is always {@code 1}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('A').arity();   // returns 1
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
         * CharTuple.of('A').min();   // returns 'A'
         * }</pre>
         *
         * @return {@code _1}
         * @see #max()
         */
        @Override
        public char min() {
            return _1;
        }

        /**
         * Returns the only element in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('A').max();   // returns 'A'
         * }</pre>
         *
         * @return {@code _1}
         * @see #min()
         */
        @Override
        public char max() {
            return _1;
        }

        /**
         * Returns the only element as an {@code int}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('A').sum();   // returns 65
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
         * CharTuple.of('A').average().getAsDouble();   // returns 65.0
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
         * CharTuple.of('A').median();   // returns 65.0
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
         * CharTuple.of('A').lowerMedian();   // returns 'A'
         * }</pre>
         *
         * @return {@code _1}
         * @see #median()
         */
        @Override
        public char lowerMedian() {
            return _1;
        }

        /**
         * Returns this tuple because its only element stays in place.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.CharTuple1 single = CharTuple.of('A');
         * assert single.reversed() == single;
         * }</pre>
         *
         * @return {@code this}
         */
        @Override
        public CharTuple1 reversed() {
            return this;
        }

        /**
         * Tests whether the only element equals {@code value}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.CharTuple1 single = CharTuple.of('A');
         * single.contains('A');   // returns true
         * single.contains('J');   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if {@code _1} equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final char value) {
            return _1 == value;
        }

        /**
         * Returns a hash code based on the single element.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.CharTuple1 single = CharTuple.of('A');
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
         * Tests whether {@code obj} is a {@code CharTuple1} with an equal element.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.CharTuple1 single = CharTuple.of('A');
         * var copy = CharTuple.of('A');
         * single.equals(copy);             // returns true
         * single.equals(CharTuple.of());   // returns false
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
            } else if (!(obj instanceof final CharTuple1 other)) {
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
         * CharTuple.of('A').toString();   // returns "(A)"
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
        public char[] toArray() {
            return new char[] { _1 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public CharList toList() {
            return CharList.of(new char[] { _1 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public CharStream stream() {
            return CharStream.of(new char[] { _1 });
        }

        /**
         * Invokes {@code action} once with {@code _1}, passing the primitive value directly.
         * If the action throws, the exception propagates immediately.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.CharTuple1 single = CharTuple.of('A');
         * CharList seen = new CharList();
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
        public <E extends Exception> void forEach(final Throwables.CharConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1);
        }
    }

    /**
     * An immutable tuple of two {@code char} values.
     *
     * <p>The public final fields {@link #_1} and {@link #_2} hold the values in argument order.</p>
     *
     * <p>The overloads {@link #accept(Throwables.CharBiConsumer) accept},
     * {@link #map(Throwables.CharBiFunction) map}, and {@link #filter(Throwables.CharBiPredicate) filter}
     * pass both primitive values as separate arguments. The inherited
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} methods pass the whole pair as one argument.</p>
     *
     * <pre>{@code
     * CharTuple.CharTuple2 pair = CharTuple.of('A', 'B');
     * assert pair.map((a, b) -> a < b);
     * assert pair.map(t -> t.arity()) == 2;
     * }</pre>
     *
     * @see CharTuple#of(char, char)
     */
    public static final class CharTuple2 extends CharTuple<CharTuple2> {

        /** The first {@code char} value in this tuple. */
        public final char _1;
        /** The second {@code char} value in this tuple. */
        public final char _2;

        /**
         * Constructs a tuple with all elements set to {@code (char) 0}.
         */
        CharTuple2() {
            this((char) 0, (char) 0);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code char} value
         * @param _2 the second {@code char} value
         */
        CharTuple2(final char _1, final char _2) {
            this._1 = _1;
            this._2 = _2;
        }

        /**
         * Returns the number of elements in this tuple, which is always {@code 2}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('A', 'B').arity();   // returns 2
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
         * Elements are compared as unsigned UTF-16 code units.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('B', 'A').min();   // returns 'A'
         * }</pre>
         *
         * @return the smallest element
         * @see #max()
         */
        @Override
        public char min() {
            return (char) Math.min(_1, _2);
        }

        /**
         * Returns the largest element in this tuple.
         * Elements are compared as unsigned UTF-16 code units.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('B', 'A').max();   // returns 'B'
         * }</pre>
         *
         * @return the largest element
         * @see #min()
         */
        @Override
        public char max() {
            return (char) Math.max(_1, _2);
        }

        /**
         * Returns the sum of the elements as an {@code int}.
         * Each element contributes its unsigned UTF-16 code unit value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('A', 'B').sum();   // returns 131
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
         * Each element contributes its unsigned UTF-16 code unit value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('A', 'B').average().getAsDouble();   // returns 65.5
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
         * CharTuple.of('B', 'A').median();   // returns 65.5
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
         * Elements are ordered by unsigned UTF-16 code unit value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('B', 'A').lowerMedian();   // returns 'A'
         * }</pre>
         *
         * @return the lower median
         * @see #median()
         */
        @Override
        public char lowerMedian() {
            return min();
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.CharTuple2 pair = CharTuple.of('A', 'B');
         * assert pair.reversed()._1 == pair._2;
         * assert pair.reversed()._2 == pair._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_2, _1)}
         */
        @Override
        public CharTuple2 reversed() {
            return new CharTuple2(_2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.CharTuple2 pair = CharTuple.of('A', 'B');
         * pair.contains('A');   // returns true
         * pair.contains('J');   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final char value) {
            return _1 == value || _2 == value;
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         * Use {@link #accept(Throwables.CharBiConsumer) accept} to pass both elements in one call.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.CharTuple2 pair = CharTuple.of('A', 'B');
         * CharList seen = new CharList();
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
         * @see #accept(Throwables.CharBiConsumer)
         */
        @Override
        public <E extends Exception> void forEach(final Throwables.CharConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1);
            action.accept(_2);
        }

        /**
         * Invokes {@code action} once with {@code (_1, _2)} as separate primitive arguments.
         * The inherited {@link #accept(Throwables.Consumer) accept} method passes the whole pair as one argument.
         * Use {@link #forEach(Throwables.CharConsumer) forEach} to visit each element separately.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.CharTuple2 pair = CharTuple.of('A', 'B');
         * StringBuilder text = new StringBuilder();
         * pair.accept((a, b) -> text.append(a).append(", ").append(b));   // appends "A, B"
         * text.toString().equals("A, B");                                 // returns true
         * }</pre>
         *
         * @param <E> the type of exception the action may throw
         * @param action the non-null action that receives both elements in tuple order
         * @throws IllegalArgumentException if {@code action} is {@code null}
         * @throws E if the action throws an exception
         * @see #accept(Throwables.Consumer)
         * @see #forEach(Throwables.CharConsumer)
         * @see #map(Throwables.CharBiFunction)
         * @see #filter(Throwables.CharBiPredicate)
         */
        public <E extends Exception> void accept(final Throwables.CharBiConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1, _2);
        }

        /**
         * Applies {@code mapper} once to {@code (_1, _2)} as separate primitive arguments.
         * The inherited {@link #map(Throwables.Function) map} method passes the whole pair as one argument.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.CharTuple2 pair = CharTuple.of('A', 'B');
         * int sum = pair.map((a, b) -> a + b);
         * assert sum == 131;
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
         * @see #accept(Throwables.CharBiConsumer)
         * @see #filter(Throwables.CharBiPredicate)
         */
        @MayReturnNull
        public <U, E extends Exception> U map(final Throwables.CharBiFunction<? extends U, E> mapper) throws IllegalArgumentException, E {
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
         * CharTuple.CharTuple2 pair = CharTuple.of('A', 'B');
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
         * @see #accept(Throwables.CharBiConsumer)
         * @see #map(Throwables.CharBiFunction)
         * @see #toOptional()
         */
        public <E extends Exception> Optional<CharTuple2> filter(final Throwables.CharBiPredicate<E> predicate) throws IllegalArgumentException, E {
            N.checkArgNotNull(predicate, cs.predicate);

            return predicate.test(_1, _2) ? Optional.of(this) : Optional.empty();
        }

        /**
         * Returns a hash code based on the elements in tuple order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.CharTuple2 pair = CharTuple.of('A', 'B');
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
         * Tests whether {@code obj} is a {@code CharTuple2} with equal elements in the same order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.CharTuple2 pair = CharTuple.of('A', 'B');
         * var copy = CharTuple.of('A', 'B');
         * pair.equals(copy);             // returns true
         * pair.equals(CharTuple.of());   // returns false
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
            } else if (!(obj instanceof final CharTuple2 other)) {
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
         * CharTuple.of('A', 'B').toString();   // returns "(A, B)"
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
        public char[] toArray() {
            return new char[] { _1, _2 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public CharList toList() {
            return CharList.of(new char[] { _1, _2 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public CharStream stream() {
            return CharStream.of(new char[] { _1, _2 });
        }
    }

    /**
     * An immutable tuple of three {@code char} values.
     *
     * <p>The public final fields {@link #_1}, {@link #_2}, and {@link #_3} hold the values in argument order.</p>
     *
     * <p>The overloads {@link #accept(Throwables.CharTriConsumer) accept},
     * {@link #map(Throwables.CharTriFunction) map}, and {@link #filter(Throwables.CharTriPredicate) filter}
     * pass all three primitive values as separate arguments. The inherited
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} methods pass the whole triple as one argument.</p>
     *
     * <pre>{@code
     * CharTuple.CharTuple3 triple = CharTuple.of('A', 'B', 'C');
     * assert triple.map((a, b, c) -> a < b && b < c);
     * assert triple.map(t -> t.arity()) == 3;
     * }</pre>
     *
     * @see CharTuple#of(char, char, char)
     */
    public static final class CharTuple3 extends CharTuple<CharTuple3> {

        /** The first {@code char} value in this tuple. */
        public final char _1;
        /** The second {@code char} value in this tuple. */
        public final char _2;
        /** The third {@code char} value in this tuple. */
        public final char _3;

        /**
         * Constructs a tuple with all elements set to {@code (char) 0}.
         */
        CharTuple3() {
            this((char) 0, (char) 0, (char) 0);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code char} value
         * @param _2 the second {@code char} value
         * @param _3 the third {@code char} value
         */
        CharTuple3(final char _1, final char _2, final char _3) {
            this._1 = _1;
            this._2 = _2;
            this._3 = _3;
        }

        /**
         * Returns the number of elements in this tuple, which is always {@code 3}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('A', 'B', 'C').arity();   // returns 3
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
         * Elements are compared as unsigned UTF-16 code units.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('C', 'B', 'A').min();   // returns 'A'
         * }</pre>
         *
         * @return the smallest element
         * @see #max()
         */
        @Override
        public char min() {
            return (char) Math.min(Math.min(_1, _2), _3);
        }

        /**
         * Returns the largest element in this tuple.
         * Elements are compared as unsigned UTF-16 code units.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('C', 'B', 'A').max();   // returns 'C'
         * }</pre>
         *
         * @return the largest element
         * @see #min()
         */
        @Override
        public char max() {
            return (char) Math.max(Math.max(_1, _2), _3);
        }

        /**
         * Returns the sum of the elements as an {@code int}.
         * Each element contributes its unsigned UTF-16 code unit value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('A', 'B', 'C').sum();   // returns 198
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
         * Each element contributes its unsigned UTF-16 code unit value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('A', 'B', 'C').average().getAsDouble();   // returns 66.0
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
         * Elements are ordered by unsigned UTF-16 code unit value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('C', 'B', 'A').median();   // returns 66.0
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
         * Elements are ordered by unsigned UTF-16 code unit value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('C', 'B', 'A').lowerMedian();   // returns 'B'
         * }</pre>
         *
         * @return the lower median
         * @see #median()
         */
        @Override
        public char lowerMedian() {
            return (char) IntegralMedian.of(_1, _2, _3);
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.CharTuple3 triple = CharTuple.of('A', 'B', 'C');
         * assert triple.reversed()._1 == triple._3;
         * assert triple.reversed()._3 == triple._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_3, _2, _1)}
         */
        @Override
        public CharTuple3 reversed() {
            return new CharTuple3(_3, _2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.CharTuple3 triple = CharTuple.of('A', 'B', 'C');
         * triple.contains('A');   // returns true
         * triple.contains('J');   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final char value) {
            return _1 == value || _2 == value || _3 == value;
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         * Use {@link #accept(Throwables.CharTriConsumer) accept} to pass all three elements in one call.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.CharTuple3 triple = CharTuple.of('A', 'B', 'C');
         * CharList seen = new CharList();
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
         * @see #accept(Throwables.CharTriConsumer)
         */
        @Override
        public <E extends Exception> void forEach(final Throwables.CharConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1);
            action.accept(_2);
            action.accept(_3);
        }

        /**
         * Invokes {@code action} once with {@code (_1, _2, _3)} as separate primitive arguments.
         * The inherited {@link #accept(Throwables.Consumer) accept} method passes the whole triple as one argument.
         * Use {@link #forEach(Throwables.CharConsumer) forEach} to visit each element separately.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.CharTuple3 triple = CharTuple.of('A', 'B', 'C');
         * StringBuilder text = new StringBuilder();
         * triple.accept((a, b, c) -> text.append(a).append(", ").append(b).append(", ").append(c));   // appends "A, B, C"
         * text.toString().equals("A, B, C");                                                          // returns true
         * }</pre>
         *
         * @param <E> the type of exception the action may throw
         * @param action the non-null action that receives the three elements in tuple order
         * @throws IllegalArgumentException if {@code action} is {@code null}
         * @throws E if the action throws an exception
         * @see #accept(Throwables.Consumer)
         * @see #forEach(Throwables.CharConsumer)
         * @see #map(Throwables.CharTriFunction)
         * @see #filter(Throwables.CharTriPredicate)
         */
        public <E extends Exception> void accept(final Throwables.CharTriConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1, _2, _3);
        }

        /**
         * Applies {@code mapper} once to {@code (_1, _2, _3)} as separate primitive arguments.
         * The inherited {@link #map(Throwables.Function) map} method passes the whole triple as one argument.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.CharTuple3 triple = CharTuple.of('A', 'B', 'C');
         * int sum = triple.map((a, b, c) -> a + b + c);
         * assert sum == 198;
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
         * @see #accept(Throwables.CharTriConsumer)
         * @see #filter(Throwables.CharTriPredicate)
         */
        @MayReturnNull
        public <U, E extends Exception> U map(final Throwables.CharTriFunction<? extends U, E> mapper) throws IllegalArgumentException, E {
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
         * CharTuple.CharTuple3 triple = CharTuple.of('A', 'B', 'C');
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
         * @see #accept(Throwables.CharTriConsumer)
         * @see #map(Throwables.CharTriFunction)
         * @see #toOptional()
         */
        public <E extends Exception> Optional<CharTuple3> filter(final Throwables.CharTriPredicate<E> predicate) throws IllegalArgumentException, E {
            N.checkArgNotNull(predicate, cs.predicate);

            return predicate.test(_1, _2, _3) ? Optional.of(this) : Optional.empty();
        }

        /**
         * Returns a hash code based on the elements in tuple order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.CharTuple3 triple = CharTuple.of('A', 'B', 'C');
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
         * Tests whether {@code obj} is a {@code CharTuple3} with equal elements in the same order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.CharTuple3 triple = CharTuple.of('A', 'B', 'C');
         * var copy = CharTuple.of('A', 'B', 'C');
         * triple.equals(copy);             // returns true
         * triple.equals(CharTuple.of());   // returns false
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
            } else if (!(obj instanceof final CharTuple3 other)) {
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
         * CharTuple.of('A', 'B', 'C').toString();   // returns "(A, B, C)"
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
        public char[] toArray() {
            return new char[] { _1, _2, _3 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public CharList toList() {
            return CharList.of(new char[] { _1, _2, _3 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public CharStream stream() {
            return CharStream.of(new char[] { _1, _2, _3 });
        }
    }

    /**
     * An immutable tuple of four {@code char} values.
     *
     * <p>The public final fields {@link #_1} through {@link #_4} hold the values in argument order.
     * Use {@link #forEach(Throwables.CharConsumer) forEach} or {@link #stream()} to visit individual values.
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} operate on the whole tuple.</p>
     *
     * <pre>{@code
     * CharTuple.CharTuple4 tuple = CharTuple.of('A', 'B', 'C', 'D');
     * assert tuple._1 == 'A';
     * assert tuple.reversed()._1 == tuple._4;
     * }</pre>
     *
     * @see CharTuple#of(char, char, char, char)
     */
    public static final class CharTuple4 extends CharTuple<CharTuple4> {

        /** The first {@code char} value in this tuple. */
        public final char _1;
        /** The second {@code char} value in this tuple. */
        public final char _2;
        /** The third {@code char} value in this tuple. */
        public final char _3;
        /** The fourth {@code char} value in this tuple. */
        public final char _4;

        /**
         * Constructs a tuple with all elements set to {@code (char) 0}.
         */
        CharTuple4() {
            this((char) 0, (char) 0, (char) 0, (char) 0);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code char} value
         * @param _2 the second {@code char} value
         * @param _3 the third {@code char} value
         * @param _4 the fourth {@code char} value
         */
        CharTuple4(final char _1, final char _2, final char _3, final char _4) {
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
         * CharTuple.of('A', 'B', 'C', 'D').arity();   // returns 4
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
         * Elements are compared as unsigned UTF-16 code units.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('D', 'C', 'B', 'A').min();   // returns 'A'
         * }</pre>
         *
         * @return the smallest element
         * @see #max()
         */
        @Override
        public char min() {
            return (char) Math.min(Math.min(_1, _2), Math.min(_3, _4));
        }

        /**
         * Returns the largest element in this tuple.
         * Elements are compared as unsigned UTF-16 code units.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('D', 'C', 'B', 'A').max();   // returns 'D'
         * }</pre>
         *
         * @return the largest element
         * @see #min()
         */
        @Override
        public char max() {
            return (char) Math.max(Math.max(_1, _2), Math.max(_3, _4));
        }

        /**
         * Returns the sum of the elements as an {@code int}.
         * Each element contributes its unsigned UTF-16 code unit value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('A', 'B', 'C', 'D').sum();   // returns 266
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
         * Each element contributes its unsigned UTF-16 code unit value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('A', 'B', 'C', 'D').average().getAsDouble();   // returns 66.5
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
         * Elements are ordered by unsigned UTF-16 code unit value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('D', 'C', 'B', 'A').median();   // returns 66.5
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
         * Elements are ordered by unsigned UTF-16 code unit value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('D', 'C', 'B', 'A').lowerMedian();   // returns 'B'
         * }</pre>
         *
         * @return the lower median
         * @see #median()
         */
        @Override
        public char lowerMedian() {
            return (char) IntegralMedian.lower(_1, _2, _3, _4);
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.CharTuple4 tuple = CharTuple.of('A', 'B', 'C', 'D');
         * assert tuple.reversed()._1 == tuple._4;
         * assert tuple.reversed()._4 == tuple._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_4, _3, _2, _1)}
         */
        @Override
        public CharTuple4 reversed() {
            return new CharTuple4(_4, _3, _2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.CharTuple4 tuple = CharTuple.of('A', 'B', 'C', 'D');
         * tuple.contains('A');   // returns true
         * tuple.contains('J');   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final char value) {
            return (_1 == value) | (_2 == value) | (_3 == value) | (_4 == value);
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.CharTuple4 tuple = CharTuple.of('A', 'B', 'C', 'D');
         * CharList seen = new CharList();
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
        public <E extends Exception> void forEach(final Throwables.CharConsumer<E> action) throws IllegalArgumentException, E {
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
         * CharTuple.CharTuple4 tuple = CharTuple.of('A', 'B', 'C', 'D');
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
         * Tests whether {@code obj} is a {@code CharTuple4} with equal elements in the same order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.CharTuple4 tuple = CharTuple.of('A', 'B', 'C', 'D');
         * var copy = CharTuple.of('A', 'B', 'C', 'D');
         * tuple.equals(copy);             // returns true
         * tuple.equals(CharTuple.of());   // returns false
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
            } else if (!(obj instanceof final CharTuple4 other)) {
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
         * CharTuple.of('A', 'B', 'C', 'D').toString();   // returns "(A, B, C, D)"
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
        public char[] toArray() {
            return new char[] { _1, _2, _3, _4 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public CharList toList() {
            return CharList.of(new char[] { _1, _2, _3, _4 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public CharStream stream() {
            return CharStream.of(new char[] { _1, _2, _3, _4 });
        }
    }

    /**
     * An immutable tuple of five {@code char} values.
     *
     * <p>The public final fields {@link #_1} through {@link #_5} hold the values in argument order.
     * Use {@link #forEach(Throwables.CharConsumer) forEach} or {@link #stream()} to visit individual values.
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} operate on the whole tuple.</p>
     *
     * <pre>{@code
     * CharTuple.CharTuple5 tuple = CharTuple.of('A', 'B', 'C', 'D', 'E');
     * assert tuple._1 == 'A';
     * assert tuple.reversed()._1 == tuple._5;
     * }</pre>
     *
     * @see CharTuple#of(char, char, char, char, char)
     */
    public static final class CharTuple5 extends CharTuple<CharTuple5> {

        /** The first {@code char} value in this tuple. */
        public final char _1;
        /** The second {@code char} value in this tuple. */
        public final char _2;
        /** The third {@code char} value in this tuple. */
        public final char _3;
        /** The fourth {@code char} value in this tuple. */
        public final char _4;
        /** The fifth {@code char} value in this tuple. */
        public final char _5;

        /**
         * Constructs a tuple with all elements set to {@code (char) 0}.
         */
        CharTuple5() {
            this((char) 0, (char) 0, (char) 0, (char) 0, (char) 0);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code char} value
         * @param _2 the second {@code char} value
         * @param _3 the third {@code char} value
         * @param _4 the fourth {@code char} value
         * @param _5 the fifth {@code char} value
         */
        CharTuple5(final char _1, final char _2, final char _3, final char _4, final char _5) {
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
         * CharTuple.of('A', 'B', 'C', 'D', 'E').arity();   // returns 5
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
         * Elements are compared as unsigned UTF-16 code units.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('E', 'D', 'C', 'B', 'A').min();   // returns 'A'
         * }</pre>
         *
         * @return the smallest element
         * @see #max()
         */
        @Override
        public char min() {
            return (char) Math.min(Math.min(Math.min(_1, _2), Math.min(_3, _4)), _5);
        }

        /**
         * Returns the largest element in this tuple.
         * Elements are compared as unsigned UTF-16 code units.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('E', 'D', 'C', 'B', 'A').max();   // returns 'E'
         * }</pre>
         *
         * @return the largest element
         * @see #min()
         */
        @Override
        public char max() {
            return (char) Math.max(Math.max(Math.max(_1, _2), Math.max(_3, _4)), _5);
        }

        /**
         * Returns the sum of the elements as an {@code int}.
         * Each element contributes its unsigned UTF-16 code unit value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('A', 'B', 'C', 'D', 'E').sum();   // returns 335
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
         * Each element contributes its unsigned UTF-16 code unit value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('A', 'B', 'C', 'D', 'E').average().getAsDouble();   // returns 67.0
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
         * Elements are ordered by unsigned UTF-16 code unit value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('E', 'D', 'C', 'B', 'A').median();   // returns 67.0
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
         * Elements are ordered by unsigned UTF-16 code unit value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('E', 'D', 'C', 'B', 'A').lowerMedian();   // returns 'C'
         * }</pre>
         *
         * @return the lower median
         * @see #median()
         */
        @Override
        public char lowerMedian() {
            return (char) IntegralMedian.of(_1, _2, _3, _4, _5);
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.CharTuple5 tuple = CharTuple.of('A', 'B', 'C', 'D', 'E');
         * assert tuple.reversed()._1 == tuple._5;
         * assert tuple.reversed()._5 == tuple._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_5, _4, _3, _2, _1)}
         */
        @Override
        public CharTuple5 reversed() {
            return new CharTuple5(_5, _4, _3, _2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.CharTuple5 tuple = CharTuple.of('A', 'B', 'C', 'D', 'E');
         * tuple.contains('A');   // returns true
         * tuple.contains('J');   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final char value) {
            return (_1 == value) | (_2 == value) | (_3 == value) | (_4 == value) | (_5 == value);
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.CharTuple5 tuple = CharTuple.of('A', 'B', 'C', 'D', 'E');
         * CharList seen = new CharList();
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
        public <E extends Exception> void forEach(final Throwables.CharConsumer<E> action) throws IllegalArgumentException, E {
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
         * CharTuple.CharTuple5 tuple = CharTuple.of('A', 'B', 'C', 'D', 'E');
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
         * Tests whether {@code obj} is a {@code CharTuple5} with equal elements in the same order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.CharTuple5 tuple = CharTuple.of('A', 'B', 'C', 'D', 'E');
         * var copy = CharTuple.of('A', 'B', 'C', 'D', 'E');
         * tuple.equals(copy);             // returns true
         * tuple.equals(CharTuple.of());   // returns false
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
            } else if (!(obj instanceof final CharTuple5 other)) {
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
         * CharTuple.of('A', 'B', 'C', 'D', 'E').toString();   // returns "(A, B, C, D, E)"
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
        public char[] toArray() {
            return new char[] { _1, _2, _3, _4, _5 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public CharList toList() {
            return CharList.of(new char[] { _1, _2, _3, _4, _5 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public CharStream stream() {
            return CharStream.of(new char[] { _1, _2, _3, _4, _5 });
        }
    }

    /**
     * An immutable tuple of six {@code char} values.
     *
     * <p>The public final fields {@link #_1} through {@link #_6} hold the values in argument order.
     * Use {@link #forEach(Throwables.CharConsumer) forEach} or {@link #stream()} to visit individual values.
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} operate on the whole tuple.</p>
     *
     * <pre>{@code
     * CharTuple.CharTuple6 tuple = CharTuple.of('A', 'B', 'C', 'D', 'E', 'F');
     * assert tuple._1 == 'A';
     * assert tuple.reversed()._1 == tuple._6;
     * }</pre>
     *
     * @see CharTuple#of(char, char, char, char, char, char)
     */
    public static final class CharTuple6 extends CharTuple<CharTuple6> {

        /** The first {@code char} value in this tuple. */
        public final char _1;
        /** The second {@code char} value in this tuple. */
        public final char _2;
        /** The third {@code char} value in this tuple. */
        public final char _3;
        /** The fourth {@code char} value in this tuple. */
        public final char _4;
        /** The fifth {@code char} value in this tuple. */
        public final char _5;
        /** The sixth {@code char} value in this tuple. */
        public final char _6;

        /**
         * Constructs a tuple with all elements set to {@code (char) 0}.
         */
        CharTuple6() {
            this((char) 0, (char) 0, (char) 0, (char) 0, (char) 0, (char) 0);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code char} value
         * @param _2 the second {@code char} value
         * @param _3 the third {@code char} value
         * @param _4 the fourth {@code char} value
         * @param _5 the fifth {@code char} value
         * @param _6 the sixth {@code char} value
         */
        CharTuple6(final char _1, final char _2, final char _3, final char _4, final char _5, final char _6) {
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
         * CharTuple.of('A', 'B', 'C', 'D', 'E', 'F').arity();   // returns 6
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
         * Elements are compared as unsigned UTF-16 code units.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('F', 'E', 'D', 'C', 'B', 'A').min();   // returns 'A'
         * }</pre>
         *
         * @return the smallest element
         * @see #max()
         */
        @Override
        public char min() {
            return (char) Math.min(Math.min(Math.min(_1, _2), Math.min(_3, _4)), Math.min(_5, _6));
        }

        /**
         * Returns the largest element in this tuple.
         * Elements are compared as unsigned UTF-16 code units.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('F', 'E', 'D', 'C', 'B', 'A').max();   // returns 'F'
         * }</pre>
         *
         * @return the largest element
         * @see #min()
         */
        @Override
        public char max() {
            return (char) Math.max(Math.max(Math.max(_1, _2), Math.max(_3, _4)), Math.max(_5, _6));
        }

        /**
         * Returns the sum of the elements as an {@code int}.
         * Each element contributes its unsigned UTF-16 code unit value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('A', 'B', 'C', 'D', 'E', 'F').sum();   // returns 405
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
         * Each element contributes its unsigned UTF-16 code unit value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('A', 'B', 'C', 'D', 'E', 'F').average().getAsDouble();   // returns 67.5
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
         * Elements are ordered by unsigned UTF-16 code unit value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('F', 'E', 'D', 'C', 'B', 'A').median();   // returns 67.5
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
         * Elements are ordered by unsigned UTF-16 code unit value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('F', 'E', 'D', 'C', 'B', 'A').lowerMedian();   // returns 'C'
         * }</pre>
         *
         * @return the lower median
         * @see #median()
         */
        @Override
        public char lowerMedian() {
            return (char) IntegralMedian.lower(_1, _2, _3, _4, _5, _6);
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.CharTuple6 tuple = CharTuple.of('A', 'B', 'C', 'D', 'E', 'F');
         * assert tuple.reversed()._1 == tuple._6;
         * assert tuple.reversed()._6 == tuple._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_6, _5, _4, _3, _2, _1)}
         */
        @Override
        public CharTuple6 reversed() {
            return new CharTuple6(_6, _5, _4, _3, _2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.CharTuple6 tuple = CharTuple.of('A', 'B', 'C', 'D', 'E', 'F');
         * tuple.contains('A');   // returns true
         * tuple.contains('J');   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final char value) {
            return (_1 == value) | (_2 == value) | (_3 == value) | (_4 == value) | (_5 == value) | (_6 == value);
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.CharTuple6 tuple = CharTuple.of('A', 'B', 'C', 'D', 'E', 'F');
         * CharList seen = new CharList();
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
        public <E extends Exception> void forEach(final Throwables.CharConsumer<E> action) throws IllegalArgumentException, E {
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
         * CharTuple.CharTuple6 tuple = CharTuple.of('A', 'B', 'C', 'D', 'E', 'F');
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
         * Tests whether {@code obj} is a {@code CharTuple6} with equal elements in the same order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.CharTuple6 tuple = CharTuple.of('A', 'B', 'C', 'D', 'E', 'F');
         * var copy = CharTuple.of('A', 'B', 'C', 'D', 'E', 'F');
         * tuple.equals(copy);             // returns true
         * tuple.equals(CharTuple.of());   // returns false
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
            } else if (!(obj instanceof final CharTuple6 other)) {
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
         * CharTuple.of('A', 'B', 'C', 'D', 'E', 'F').toString();   // returns "(A, B, C, D, E, F)"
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
        public char[] toArray() {
            return new char[] { _1, _2, _3, _4, _5, _6 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public CharList toList() {
            return CharList.of(new char[] { _1, _2, _3, _4, _5, _6 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public CharStream stream() {
            return CharStream.of(new char[] { _1, _2, _3, _4, _5, _6 });
        }
    }

    /**
     * An immutable tuple of seven {@code char} values.
     *
     * <p>The public final fields {@link #_1} through {@link #_7} hold the values in argument order.
     * Use {@link #forEach(Throwables.CharConsumer) forEach} or {@link #stream()} to visit individual values.
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} operate on the whole tuple.</p>
     *
     * <pre>{@code
     * CharTuple.CharTuple7 tuple = CharTuple.of('A', 'B', 'C', 'D', 'E', 'F', 'G');
     * assert tuple._1 == 'A';
     * assert tuple.reversed()._1 == tuple._7;
     * }</pre>
     *
     * @see CharTuple#of(char, char, char, char, char, char, char)
     */
    public static final class CharTuple7 extends CharTuple<CharTuple7> {

        /** The first {@code char} value in this tuple. */
        public final char _1;
        /** The second {@code char} value in this tuple. */
        public final char _2;
        /** The third {@code char} value in this tuple. */
        public final char _3;
        /** The fourth {@code char} value in this tuple. */
        public final char _4;
        /** The fifth {@code char} value in this tuple. */
        public final char _5;
        /** The sixth {@code char} value in this tuple. */
        public final char _6;
        /** The seventh {@code char} value in this tuple. */
        public final char _7;

        /**
         * Constructs a tuple with all elements set to {@code (char) 0}.
         */
        CharTuple7() {
            this((char) 0, (char) 0, (char) 0, (char) 0, (char) 0, (char) 0, (char) 0);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code char} value
         * @param _2 the second {@code char} value
         * @param _3 the third {@code char} value
         * @param _4 the fourth {@code char} value
         * @param _5 the fifth {@code char} value
         * @param _6 the sixth {@code char} value
         * @param _7 the seventh {@code char} value
         */
        CharTuple7(final char _1, final char _2, final char _3, final char _4, final char _5, final char _6, final char _7) {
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
         * CharTuple.of('A', 'B', 'C', 'D', 'E', 'F', 'G').arity();   // returns 7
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
         * Elements are compared as unsigned UTF-16 code units.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('G', 'F', 'E', 'D', 'C', 'B', 'A').min();   // returns 'A'
         * }</pre>
         *
         * @return the smallest element
         * @see #max()
         */
        @Override
        public char min() {
            return (char) Math.min(Math.min(Math.min(_1, _2), Math.min(_3, _4)), Math.min(Math.min(_5, _6), _7));
        }

        /**
         * Returns the largest element in this tuple.
         * Elements are compared as unsigned UTF-16 code units.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('G', 'F', 'E', 'D', 'C', 'B', 'A').max();   // returns 'G'
         * }</pre>
         *
         * @return the largest element
         * @see #min()
         */
        @Override
        public char max() {
            return (char) Math.max(Math.max(Math.max(_1, _2), Math.max(_3, _4)), Math.max(Math.max(_5, _6), _7));
        }

        /**
         * Returns the sum of the elements as an {@code int}.
         * Each element contributes its unsigned UTF-16 code unit value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('A', 'B', 'C', 'D', 'E', 'F', 'G').sum();   // returns 476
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
         * Each element contributes its unsigned UTF-16 code unit value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('A', 'B', 'C', 'D', 'E', 'F', 'G').average().getAsDouble();   // returns 68.0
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
         * Elements are ordered by unsigned UTF-16 code unit value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('G', 'F', 'E', 'D', 'C', 'B', 'A').median();   // returns 68.0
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
         * Elements are ordered by unsigned UTF-16 code unit value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('G', 'F', 'E', 'D', 'C', 'B', 'A').lowerMedian();   // returns 'D'
         * }</pre>
         *
         * @return the lower median
         * @see #median()
         */
        @Override
        public char lowerMedian() {
            return (char) IntegralMedian.of(_1, _2, _3, _4, _5, _6, _7);
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.CharTuple7 tuple = CharTuple.of('A', 'B', 'C', 'D', 'E', 'F', 'G');
         * assert tuple.reversed()._1 == tuple._7;
         * assert tuple.reversed()._7 == tuple._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_7, _6, _5, _4, _3, _2, _1)}
         */
        @Override
        public CharTuple7 reversed() {
            return new CharTuple7(_7, _6, _5, _4, _3, _2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.CharTuple7 tuple = CharTuple.of('A', 'B', 'C', 'D', 'E', 'F', 'G');
         * tuple.contains('A');   // returns true
         * tuple.contains('J');   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final char value) {
            return (_1 == value) | (_2 == value) | (_3 == value) | (_4 == value) | (_5 == value) | (_6 == value) | (_7 == value);
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.CharTuple7 tuple = CharTuple.of('A', 'B', 'C', 'D', 'E', 'F', 'G');
         * CharList seen = new CharList();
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
        public <E extends Exception> void forEach(final Throwables.CharConsumer<E> action) throws IllegalArgumentException, E {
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
         * CharTuple.CharTuple7 tuple = CharTuple.of('A', 'B', 'C', 'D', 'E', 'F', 'G');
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
         * Tests whether {@code obj} is a {@code CharTuple7} with equal elements in the same order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.CharTuple7 tuple = CharTuple.of('A', 'B', 'C', 'D', 'E', 'F', 'G');
         * var copy = CharTuple.of('A', 'B', 'C', 'D', 'E', 'F', 'G');
         * tuple.equals(copy);             // returns true
         * tuple.equals(CharTuple.of());   // returns false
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
            } else if (!(obj instanceof final CharTuple7 other)) {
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
         * CharTuple.of('A', 'B', 'C', 'D', 'E', 'F', 'G').toString();   // returns "(A, B, C, D, E, F, G)"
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
        public char[] toArray() {
            return new char[] { _1, _2, _3, _4, _5, _6, _7 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public CharList toList() {
            return CharList.of(new char[] { _1, _2, _3, _4, _5, _6, _7 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public CharStream stream() {
            return CharStream.of(new char[] { _1, _2, _3, _4, _5, _6, _7 });
        }
    }

    /**
     * An immutable tuple of eight {@code char} values.
     *
     * <p>The public final fields {@link #_1} through {@link #_8} hold the values in argument order.
     * Use {@link #forEach(Throwables.CharConsumer) forEach} or {@link #stream()} to visit individual values.
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} operate on the whole tuple.</p>
     *
     * <pre>{@code
     * CharTuple.CharTuple8 tuple = CharTuple.of('A', 'B', 'C', 'D', 'E', 'F', 'G', 'H');
     * assert tuple._1 == 'A';
     * assert tuple.reversed()._1 == tuple._8;
     * }</pre>
     *
     * @see CharTuple#of(char, char, char, char, char, char, char, char)
     * @deprecated Prefer a record or class with named components for eight {@code char} values.
     */
    @Deprecated
    public static final class CharTuple8 extends CharTuple<CharTuple8> {

        /** The first {@code char} value in this tuple. */
        public final char _1;
        /** The second {@code char} value in this tuple. */
        public final char _2;
        /** The third {@code char} value in this tuple. */
        public final char _3;
        /** The fourth {@code char} value in this tuple. */
        public final char _4;
        /** The fifth {@code char} value in this tuple. */
        public final char _5;
        /** The sixth {@code char} value in this tuple. */
        public final char _6;
        /** The seventh {@code char} value in this tuple. */
        public final char _7;
        /** The eighth {@code char} value in this tuple. */
        public final char _8;

        /**
         * Constructs a tuple with all elements set to {@code (char) 0}.
         */
        CharTuple8() {
            this((char) 0, (char) 0, (char) 0, (char) 0, (char) 0, (char) 0, (char) 0, (char) 0);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code char} value
         * @param _2 the second {@code char} value
         * @param _3 the third {@code char} value
         * @param _4 the fourth {@code char} value
         * @param _5 the fifth {@code char} value
         * @param _6 the sixth {@code char} value
         * @param _7 the seventh {@code char} value
         * @param _8 the eighth {@code char} value
         */
        CharTuple8(final char _1, final char _2, final char _3, final char _4, final char _5, final char _6, final char _7, final char _8) {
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
         * CharTuple.of('A', 'B', 'C', 'D', 'E', 'F', 'G', 'H').arity();   // returns 8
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
         * Elements are compared as unsigned UTF-16 code units.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('H', 'G', 'F', 'E', 'D', 'C', 'B', 'A').min();   // returns 'A'
         * }</pre>
         *
         * @return the smallest element
         * @see #max()
         */
        @Override
        public char min() {
            return (char) Math.min(Math.min(Math.min(_1, _2), Math.min(_3, _4)), Math.min(Math.min(_5, _6), Math.min(_7, _8)));
        }

        /**
         * Returns the largest element in this tuple.
         * Elements are compared as unsigned UTF-16 code units.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('H', 'G', 'F', 'E', 'D', 'C', 'B', 'A').max();   // returns 'H'
         * }</pre>
         *
         * @return the largest element
         * @see #min()
         */
        @Override
        public char max() {
            return (char) Math.max(Math.max(Math.max(_1, _2), Math.max(_3, _4)), Math.max(Math.max(_5, _6), Math.max(_7, _8)));
        }

        /**
         * Returns the sum of the elements as an {@code int}.
         * Each element contributes its unsigned UTF-16 code unit value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('A', 'B', 'C', 'D', 'E', 'F', 'G', 'H').sum();   // returns 548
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
         * Each element contributes its unsigned UTF-16 code unit value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('A', 'B', 'C', 'D', 'E', 'F', 'G', 'H').average().getAsDouble();   // returns 68.5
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
         * Elements are ordered by unsigned UTF-16 code unit value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('H', 'G', 'F', 'E', 'D', 'C', 'B', 'A').median();   // returns 68.5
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
         * Elements are ordered by unsigned UTF-16 code unit value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('H', 'G', 'F', 'E', 'D', 'C', 'B', 'A').lowerMedian();   // returns 'D'
         * }</pre>
         *
         * @return the lower median
         * @see #median()
         */
        @Override
        public char lowerMedian() {
            return (char) IntegralMedian.lower(_1, _2, _3, _4, _5, _6, _7, _8);
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.CharTuple8 tuple = CharTuple.of('A', 'B', 'C', 'D', 'E', 'F', 'G', 'H');
         * assert tuple.reversed()._1 == tuple._8;
         * assert tuple.reversed()._8 == tuple._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_8, _7, _6, _5, _4, _3, _2, _1)}
         */
        @Override
        public CharTuple8 reversed() {
            return new CharTuple8(_8, _7, _6, _5, _4, _3, _2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.CharTuple8 tuple = CharTuple.of('A', 'B', 'C', 'D', 'E', 'F', 'G', 'H');
         * tuple.contains('A');   // returns true
         * tuple.contains('J');   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final char value) {
            return (_1 == value) | (_2 == value) | (_3 == value) | (_4 == value) | (_5 == value) | (_6 == value) | (_7 == value) | (_8 == value);
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.CharTuple8 tuple = CharTuple.of('A', 'B', 'C', 'D', 'E', 'F', 'G', 'H');
         * CharList seen = new CharList();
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
        public <E extends Exception> void forEach(final Throwables.CharConsumer<E> action) throws IllegalArgumentException, E {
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
         * CharTuple.CharTuple8 tuple = CharTuple.of('A', 'B', 'C', 'D', 'E', 'F', 'G', 'H');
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
         * Tests whether {@code obj} is a {@code CharTuple8} with equal elements in the same order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.CharTuple8 tuple = CharTuple.of('A', 'B', 'C', 'D', 'E', 'F', 'G', 'H');
         * var copy = CharTuple.of('A', 'B', 'C', 'D', 'E', 'F', 'G', 'H');
         * tuple.equals(copy);             // returns true
         * tuple.equals(CharTuple.of());   // returns false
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
            } else if (!(obj instanceof final CharTuple8 other)) {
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
         * CharTuple.of('A', 'B', 'C', 'D', 'E', 'F', 'G', 'H').toString();   // returns "(A, B, C, D, E, F, G, H)"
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
        public char[] toArray() {
            return new char[] { _1, _2, _3, _4, _5, _6, _7, _8 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public CharList toList() {
            return CharList.of(new char[] { _1, _2, _3, _4, _5, _6, _7, _8 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public CharStream stream() {
            return CharStream.of(new char[] { _1, _2, _3, _4, _5, _6, _7, _8 });
        }
    }

    /**
     * An immutable tuple of nine {@code char} values.
     *
     * <p>The public final fields {@link #_1} through {@link #_9} hold the values in argument order.
     * Use {@link #forEach(Throwables.CharConsumer) forEach} or {@link #stream()} to visit individual values.
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} operate on the whole tuple.</p>
     *
     * <pre>{@code
     * CharTuple.CharTuple9 tuple = CharTuple.of('A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I');
     * assert tuple._1 == 'A';
     * assert tuple.reversed()._1 == tuple._9;
     * }</pre>
     *
     * @see CharTuple#of(char, char, char, char, char, char, char, char, char)
     * @deprecated Prefer a record or class with named components for nine {@code char} values.
     */
    @Deprecated
    public static final class CharTuple9 extends CharTuple<CharTuple9> {

        /** The first {@code char} value in this tuple. */
        public final char _1;
        /** The second {@code char} value in this tuple. */
        public final char _2;
        /** The third {@code char} value in this tuple. */
        public final char _3;
        /** The fourth {@code char} value in this tuple. */
        public final char _4;
        /** The fifth {@code char} value in this tuple. */
        public final char _5;
        /** The sixth {@code char} value in this tuple. */
        public final char _6;
        /** The seventh {@code char} value in this tuple. */
        public final char _7;
        /** The eighth {@code char} value in this tuple. */
        public final char _8;
        /** The ninth {@code char} value in this tuple. */
        public final char _9;

        /**
         * Constructs a tuple with all elements set to {@code (char) 0}.
         */
        CharTuple9() {
            this((char) 0, (char) 0, (char) 0, (char) 0, (char) 0, (char) 0, (char) 0, (char) 0, (char) 0);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code char} value
         * @param _2 the second {@code char} value
         * @param _3 the third {@code char} value
         * @param _4 the fourth {@code char} value
         * @param _5 the fifth {@code char} value
         * @param _6 the sixth {@code char} value
         * @param _7 the seventh {@code char} value
         * @param _8 the eighth {@code char} value
         * @param _9 the ninth {@code char} value
         */
        CharTuple9(final char _1, final char _2, final char _3, final char _4, final char _5, final char _6, final char _7, final char _8, final char _9) {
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
         * CharTuple.of('A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I').arity();   // returns 9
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
         * Elements are compared as unsigned UTF-16 code units.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('I', 'H', 'G', 'F', 'E', 'D', 'C', 'B', 'A').min();   // returns 'A'
         * }</pre>
         *
         * @return the smallest element
         * @see #max()
         */
        @Override
        public char min() {
            return (char) Math.min(Math.min(Math.min(Math.min(_1, _2), Math.min(_3, _4)), Math.min(Math.min(_5, _6), Math.min(_7, _8))), _9);
        }

        /**
         * Returns the largest element in this tuple.
         * Elements are compared as unsigned UTF-16 code units.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('I', 'H', 'G', 'F', 'E', 'D', 'C', 'B', 'A').max();   // returns 'I'
         * }</pre>
         *
         * @return the largest element
         * @see #min()
         */
        @Override
        public char max() {
            return (char) Math.max(Math.max(Math.max(Math.max(_1, _2), Math.max(_3, _4)), Math.max(Math.max(_5, _6), Math.max(_7, _8))), _9);
        }

        /**
         * Returns the sum of the elements as an {@code int}.
         * Each element contributes its unsigned UTF-16 code unit value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I').sum();   // returns 621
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
         * Each element contributes its unsigned UTF-16 code unit value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I').average().getAsDouble();   // returns 69.0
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
         * Elements are ordered by unsigned UTF-16 code unit value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('I', 'H', 'G', 'F', 'E', 'D', 'C', 'B', 'A').median();   // returns 69.0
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
         * Elements are ordered by unsigned UTF-16 code unit value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.of('I', 'H', 'G', 'F', 'E', 'D', 'C', 'B', 'A').lowerMedian();   // returns 'E'
         * }</pre>
         *
         * @return the lower median
         * @see #median()
         */
        @Override
        public char lowerMedian() {
            return (char) IntegralMedian.of(_1, _2, _3, _4, _5, _6, _7, _8, _9);
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.CharTuple9 tuple = CharTuple.of('A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I');
         * assert tuple.reversed()._1 == tuple._9;
         * assert tuple.reversed()._9 == tuple._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_9, _8, _7, _6, _5, _4, _3, _2, _1)}
         */
        @Override
        public CharTuple9 reversed() {
            return new CharTuple9(_9, _8, _7, _6, _5, _4, _3, _2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.CharTuple9 tuple = CharTuple.of('A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I');
         * tuple.contains('A');   // returns true
         * tuple.contains('J');   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final char value) {
            return (_1 == value) | (_2 == value) | (_3 == value) | (_4 == value) | (_5 == value) | (_6 == value) | (_7 == value) | (_8 == value)
                    | (_9 == value);
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.CharTuple9 tuple = CharTuple.of('A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I');
         * CharList seen = new CharList();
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
        public <E extends Exception> void forEach(final Throwables.CharConsumer<E> action) throws IllegalArgumentException, E {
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
         * CharTuple.CharTuple9 tuple = CharTuple.of('A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I');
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
         * Tests whether {@code obj} is a {@code CharTuple9} with equal elements in the same order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * CharTuple.CharTuple9 tuple = CharTuple.of('A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I');
         * var copy = CharTuple.of('A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I');
         * tuple.equals(copy);             // returns true
         * tuple.equals(CharTuple.of());   // returns false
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
            } else if (!(obj instanceof final CharTuple9 other)) {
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
         * var tuple = CharTuple.of('A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I');
         * tuple.toString();   // returns "(A, B, C, D, E, F, G, H, I)"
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
        public char[] toArray() {
            return new char[] { _1, _2, _3, _4, _5, _6, _7, _8, _9 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public CharList toList() {
            return CharList.of(new char[] { _1, _2, _3, _4, _5, _6, _7, _8, _9 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public CharStream stream() {
            return CharStream.of(new char[] { _1, _2, _3, _4, _5, _6, _7, _8, _9 });
        }
    }

}
