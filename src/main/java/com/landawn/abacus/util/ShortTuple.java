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
import com.landawn.abacus.util.u.Optional;
import com.landawn.abacus.util.u.OptionalDouble;
import com.landawn.abacus.util.stream.ShortStream;

/**
 * Base class for immutable tuples of primitive {@code short} values.
 *
 * <p>The nested tuple types model fixed arities from 0 through 9. Prefer the {@code of(...)} factory
 * overloads to create a specific arity; {@link #from(short[])} is deprecated and retained only for
 * compatibility. The base class supplies aggregate, reversal, containment, conversion, streaming, and
 * {@link #forEach(Throwables.ShortConsumer) forEach} iteration helpers (with element-unpacking
 * {@code accept}/{@code map}/{@code filter} overloads on {@link ShortTuple2} and {@link ShortTuple3}),
 * along with inherited whole-tuple helpers
 * {@link #accept(Throwables.Consumer) accept},
 * {@link #map(Throwables.Function) map},
 * {@link #filter(Throwables.Predicate) filter}, and
 * {@link #toOptional() toOptional}.</p>
 *
 * <p>Arity-specific nested types ({@code ShortTuple1} through {@code ShortTuple9}) expose their components as
 * public final fields {@code _1}, {@code _2}, and so on matching that arity. This sealed hierarchy permits only
 * the built-in nested types; all instances are immutable.</p>
 *
 * <p><b>Numeric semantics:</b> Values are signed {@code short}s (range {@code -32768} to {@code 32767}).
 * {@link #min()}, {@link #max()}, and {@link #lowerMedian()} return {@code short}; {@link #sum()}
 * widens to {@code int} so the total is not truncated to sixteen bits; {@link #average()} and
 * {@link #median()} use {@code double} precision ({@code average} via {@link OptionalDouble}).
 * Empty-tuple contracts: {@code sum()} is {@code 0}, {@code average()} is empty, and
 * {@code min}/{@code max}/{@code lowerMedian}/{@code median} throw {@link NoSuchElementException}.</p>
 *
 * @param <TP> the concrete {@code ShortTuple} subtype that fluent operations such as {@link #reversed()} return
 * @see BooleanTuple
 * @see ByteTuple
 * @see CharTuple
 * @see IntTuple
 * @see LongTuple
 * @see FloatTuple
 * @see DoubleTuple
 */
@SuppressWarnings({ "java:S116", "java:S2160", "java:S1845" })
@com.landawn.abacus.annotation.Immutable
public abstract sealed class ShortTuple<TP extends ShortTuple<TP>> extends PrimitiveTuple<TP>
        permits ShortTuple0, ShortTuple1, ShortTuple2, ShortTuple3, ShortTuple4, ShortTuple5, ShortTuple6, ShortTuple7, ShortTuple8, ShortTuple9 {

    /** Internal element storage for non-empty tuples; lazily initialized when {@link #elements()} is first called. */
    volatile short[] elements;

    /**
     * Package-private constructor for the nested arity-specific subclasses permitted by this sealed hierarchy.
     * This constructor is not intended for direct use. Use the static factory methods
     * such as {@link #of(short)}, {@link #of(short, short)}, etc., to create tuple instances.
     */
    ShortTuple() {
    }

    /**
     * Creates a ShortTuple.ShortTuple1 containing a single short value.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.ShortTuple1 t = ShortTuple.of((short) 42);
     * short val = t._1;                  // returns 42
     * int arity = t.arity();             // returns 1
     *
     * // Edge: zero value
     * ShortTuple.ShortTuple1 zero = ShortTuple.of((short) 0);
     * assert zero._1 == 0;
     *
     * // Edge: minimum short value
     * ShortTuple.ShortTuple1 minVal = ShortTuple.of(Short.MIN_VALUE);
     * assert minVal._1 == -32768;
     * }</pre>
     *
     * @param _1 the short value to store in the tuple
     * @return a new ShortTuple.ShortTuple1 containing the specified value
     */
    public static ShortTuple1 of(final short _1) {
        return new ShortTuple1(_1);
    }

    /**
     * Creates a ShortTuple.ShortTuple2 containing two short values.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.ShortTuple2 pair = ShortTuple.of((short) 1, (short) 2);
     * assert pair._1 == 1;
     * assert pair._2 == 2;
     * pair.sum();                        // returns 3
     *
     * // Edge: negative values
     * ShortTuple.ShortTuple2 neg = ShortTuple.of((short) -5, (short) 5);
     * neg.sum();                         // returns 0
     * neg.min();                         // returns -5
     *
     * // Edge: equal values
     * ShortTuple.ShortTuple2 same = ShortTuple.of((short) 10, (short) 10);
     * same.min();                        // returns 10
     * same.max();                        // returns 10
     * }</pre>
     *
     * @param _1 the first short value
     * @param _2 the second short value
     * @return a new ShortTuple.ShortTuple2 containing the specified values
     */
    public static ShortTuple2 of(final short _1, final short _2) {
        return new ShortTuple2(_1, _2);
    }

    /**
     * Creates a ShortTuple.ShortTuple3 containing three short values.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.ShortTuple3 t = ShortTuple.of((short) 1, (short) 2, (short) 3);
     * t.sum();                           // returns 6
     * t.average();                       // returns OptionalDouble.of(2.0)
     * t.toString();                      // returns "(1, 2, 3)"
     *
     * // Edge: unsorted input - min/max/median still correct
     * ShortTuple.ShortTuple3 unordered = ShortTuple.of((short) 3, (short) 1, (short) 2);
     * unordered.min();                   // returns 1
     * unordered.max();                   // returns 3
     * unordered.lowerMedian();                // returns 2
     *
     * // Edge: all negative
     * ShortTuple.ShortTuple3 neg = ShortTuple.of((short) -3, (short) -1, (short) -2);
     * neg.min();                         // returns -3
     * neg.max();                         // returns -1
     * }</pre>
     *
     * @param _1 the first short value
     * @param _2 the second short value
     * @param _3 the third short value
     * @return a new ShortTuple.ShortTuple3 containing the specified values
     */
    public static ShortTuple3 of(final short _1, final short _2, final short _3) {
        return new ShortTuple3(_1, _2, _3);
    }

    /**
     * Creates a ShortTuple.ShortTuple4 containing four short values.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.ShortTuple4 t = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4);
     * assert t._1 == 1;
     * assert t._4 == 4;
     * t.sum();                           // returns 10
     * t.average();                       // returns OptionalDouble.of(2.5)
     *
     * // Edge: even arity - lowerMedian returns lower middle
     * t.lowerMedian();                        // returns 2 (lower of the two middle values when sorted)
     *
     * // Edge: boundary short values
     * ShortTuple.ShortTuple4 bounds = ShortTuple.of(Short.MIN_VALUE, (short) 0, (short) 0, Short.MAX_VALUE);
     * bounds.min();                      // returns -32768
     * bounds.max();                      // returns 32767
     * }</pre>
     *
     * @param _1 the first short value
     * @param _2 the second short value
     * @param _3 the third short value
     * @param _4 the fourth short value
     * @return a new ShortTuple.ShortTuple4 containing the specified values
     */
    public static ShortTuple4 of(final short _1, final short _2, final short _3, final short _4) {
        return new ShortTuple4(_1, _2, _3, _4);
    }

    /**
     * Creates a ShortTuple.ShortTuple5 containing five short values.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.ShortTuple5 t = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5);
     * assert t._5 == 5;
     * t.arity();                         // returns 5
     * t.sum();                           // returns 15
     * t.lowerMedian();                        // returns 3
     *
     * // Edge: reverse preserves all elements
     * ShortTuple.ShortTuple5 rev = t.reversed();
     * assert rev._1 == 5;
     * assert rev._5 == 1;
     *
     * // Edge: contains check
     * t.contains((short) 3);             // returns true
     * t.contains((short) 9);             // returns false
     * }</pre>
     *
     * @param _1 the first short value
     * @param _2 the second short value
     * @param _3 the third short value
     * @param _4 the fourth short value
     * @param _5 the fifth short value
     * @return a new ShortTuple.ShortTuple5 containing the specified values
     */
    public static ShortTuple5 of(final short _1, final short _2, final short _3, final short _4, final short _5) {
        return new ShortTuple5(_1, _2, _3, _4, _5);
    }

    /**
     * Creates a ShortTuple.ShortTuple6 containing six short values.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.ShortTuple6 t = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6);
     * assert t._6 == 6;
     * t.arity();                         // returns 6
     * t.sum();                           // returns 21
     *
     * // Edge: even arity - lowerMedian returns lower middle value
     * t.lowerMedian();                        // returns 3 (lower of middle pair [3,4] when sorted)
     *
     * // Edge: toArray has correct length
     * assert t.toArray().length == 6;
     *
     * // Edge: stream count
     * t.stream().count();                // returns 6
     * }</pre>
     *
     * @param _1 the first short value
     * @param _2 the second short value
     * @param _3 the third short value
     * @param _4 the fourth short value
     * @param _5 the fifth short value
     * @param _6 the sixth short value
     * @return a new ShortTuple.ShortTuple6 containing the specified values
     */
    public static ShortTuple6 of(final short _1, final short _2, final short _3, final short _4, final short _5, final short _6) {
        return new ShortTuple6(_1, _2, _3, _4, _5, _6);
    }

    /**
     * Creates a ShortTuple.ShortTuple7 containing seven short values.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.ShortTuple7 t = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7);
     * assert t._7 == 7;
     * t.arity();                         // returns 7
     * t.sum();                           // returns 28
     *
     * // Edge: odd arity median is true middle element
     * t.lowerMedian();                        // returns 4
     *
     * // Edge: reverse has correct endpoints
     * ShortTuple.ShortTuple7 rev = t.reversed();
     * assert rev._1 == 7;
     * assert rev._7 == 1;
     *
     * // Edge: toList size
     * t.toList().size();                 // returns 7
     * }</pre>
     *
     * @param _1 the first short value
     * @param _2 the second short value
     * @param _3 the third short value
     * @param _4 the fourth short value
     * @param _5 the fifth short value
     * @param _6 the sixth short value
     * @param _7 the seventh short value
     * @return a new ShortTuple.ShortTuple7 containing the specified values
     */
    public static ShortTuple7 of(final short _1, final short _2, final short _3, final short _4, final short _5, final short _6, final short _7) {
        return new ShortTuple7(_1, _2, _3, _4, _5, _6, _7);
    }

    /**
     * Creates a ShortTuple.ShortTuple8 containing eight short values.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.ShortTuple8 t = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4,
     *         (short) 5, (short) 6, (short) 7, (short) 8);
     * assert t._8 == 8;
     * t.arity();                         // returns 8
     * t.sum();                           // returns 36
     *
     * // Edge: even arity - lowerMedian returns lower middle value
     * t.lowerMedian();                        // returns 4 (lower of middle pair [4,5] when sorted)
     *
     * // Edge: contains boundary
     * t.contains((short) 1);             // returns true
     * t.contains((short) 9);             // returns false
     *
     * // Edge: reverse endpoints
     * ShortTuple.ShortTuple8 rev = t.reversed();
     * assert rev._1 == 8;
     * assert rev._8 == 1;
     * }</pre>
     *
     * @param _1 the first short value
     * @param _2 the second short value
     * @param _3 the third short value
     * @param _4 the fourth short value
     * @param _5 the fifth short value
     * @param _6 the sixth short value
     * @param _7 the seventh short value
     * @param _8 the eighth short value
     * @return a new ShortTuple.ShortTuple8 containing the specified values
     * @deprecated Consider using a custom class with meaningful property names for better code clarity when dealing with 8 or more short values
     */
    @Deprecated
    public static ShortTuple8 of(final short _1, final short _2, final short _3, final short _4, final short _5, final short _6, final short _7,
            final short _8) {
        return new ShortTuple8(_1, _2, _3, _4, _5, _6, _7, _8);
    }

    /**
     * Creates a ShortTuple.ShortTuple9 containing nine short values.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.ShortTuple9 t = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5,
     *         (short) 6, (short) 7, (short) 8, (short) 9);
     * assert t._9 == 9;
     * t.arity();                         // returns 9
     * t.sum();                           // returns 45
     *
     * // Edge: odd arity median is the true middle element
     * t.lowerMedian();                        // returns 5
     *
     * // Edge: reverse endpoints
     * ShortTuple.ShortTuple9 rev = t.reversed();
     * assert rev._1 == 9;
     * assert rev._9 == 1;
     *
     * // Edge: toArray length
     * assert t.toArray().length == 9;
     * }</pre>
     *
     * @param _1 the first short value
     * @param _2 the second short value
     * @param _3 the third short value
     * @param _4 the fourth short value
     * @param _5 the fifth short value
     * @param _6 the sixth short value
     * @param _7 the seventh short value
     * @param _8 the eighth short value
     * @param _9 the ninth short value
     * @return a new ShortTuple.ShortTuple9 containing the specified values
     * @deprecated Consider using a custom class with meaningful property names for better code clarity when dealing with 9 or more short values
     */
    @Deprecated
    public static ShortTuple9 of(final short _1, final short _2, final short _3, final short _4, final short _5, final short _6, final short _7, final short _8,
            final short _9) {
        return new ShortTuple9(_1, _2, _3, _4, _5, _6, _7, _8, _9);
    }

    /**
     * Creates a ShortTuple from an array of short values.
     * <p>
     * The size of the returned tuple depends on the length of the input array.
     * This factory method supports arrays with 0 to 9 elements. For {@code null} or empty
     * arrays, returns the shared empty tuple. For arrays with 1-9 elements, returns the
     * corresponding {@code ShortTuple1}..{@code ShortTuple9} instance. The values are copied
     * into the new tuple; subsequent modifications to the input array do not affect it.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * // Typical 3-element array
     * short[] values = {1, 2, 3};
     * ShortTuple.ShortTuple3 t3 = ShortTuple.from(values);
     * assert t3._1 == 1;
     * assert t3._3 == 3;
     *
     * // Typical 1-element array
     * ShortTuple.ShortTuple1 t1 = ShortTuple.from(new short[]{42});
     * assert t1._1 == 42;
     *
     * // Edge: null input returns the empty tuple
     * ShortTuple<?> fromNull = ShortTuple.from(null);
     * fromNull.arity();                  // returns 0
     *
     * // Edge: empty array returns the empty tuple
     * ShortTuple<?> fromEmpty = ShortTuple.from(new short[0]);
     * fromEmpty.toString();              // returns "()"
     *
     * // Edge: array length > 9 throws IllegalArgumentException
     * ShortTuple.from(new short[10]); // throws IllegalArgumentException
     * }</pre>
     *
     * <p><b>&#9888;&#65039; Warning:</b> The runtime tuple implementation is chosen solely by {@code values} being {@code null} or by {@code values.length}.
     * The generic return type is only type-safe when assigned to the matching arity-specific subtype,
     * or to the base tuple type. Assigning to the wrong arity-specific subtype will result in a
     * {@link ClassCastException} at the assignment site.</p>
     *
     * @param <TP> the base tuple type or matching arity-specific subtype expected by the caller
     * @param values the array of short values; may be {@code null} or empty, in which case the shared empty tuple is returned
     * @return a {@code ShortTuple} of the appropriate arity containing the array values, or the shared empty tuple if the array is {@code null} or empty
     * @throws IllegalArgumentException if {@code values} has more than 9 elements
     * @deprecated Use the {@code of(...)} factory methods instead; this method may be removed in a future release.
     * @see #of(short)
     */
    @Deprecated
    @SuppressWarnings({ "unchecked" })
    public static <TP extends ShortTuple<TP>> TP from(final short[] values) throws IllegalArgumentException {
        if (values == null || values.length == 0) {
            return (TP) ShortTuple0.EMPTY;
        }

        switch (values.length) {
            case 1:
                return (TP) ShortTuple.of(values[0]);

            case 2:
                return (TP) ShortTuple.of(values[0], values[1]);

            case 3:
                return (TP) ShortTuple.of(values[0], values[1], values[2]);

            case 4:
                return (TP) ShortTuple.of(values[0], values[1], values[2], values[3]);

            case 5:
                return (TP) ShortTuple.of(values[0], values[1], values[2], values[3], values[4]);

            case 6:
                return (TP) ShortTuple.of(values[0], values[1], values[2], values[3], values[4], values[5]);

            case 7:
                return (TP) ShortTuple.of(values[0], values[1], values[2], values[3], values[4], values[5], values[6]);

            case 8:
                return (TP) ShortTuple.of(values[0], values[1], values[2], values[3], values[4], values[5], values[6], values[7]);

            case 9:
                return (TP) ShortTuple.of(values[0], values[1], values[2], values[3], values[4], values[5], values[6], values[7], values[8]);

            default:
                throw new IllegalArgumentException("Too many elements (" + values.length + "). Maximum: 9");
        }
    }

    /**
     * Returns the minimum (smallest) short value in this tuple.
     * <p>
     * For a single-element tuple, returns that element. Uses signed short comparison.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.ShortTuple3 t = ShortTuple.of((short) 3, (short) 1, (short) 2);
     * t.min();                           // returns 1
     *
     * ShortTuple.ShortTuple1 single = ShortTuple.of((short) 42);
     * single.min();                      // returns 42
     *
     * // Edge: negative values
     * ShortTuple.ShortTuple3 neg = ShortTuple.of((short) -1, (short) -3, (short) -2);
     * neg.min();                         // returns -3
     *
     * // Edge: empty tuple throws
     * ShortTuple<?> empty = ShortTuple.from(new short[0]);
     * empty.min();                       // throws NoSuchElementException
     * }</pre>
     *
     * @return the minimum short value in this tuple
     * @throws NoSuchElementException if the tuple is empty
     * @see #max()
     * @see #median()
     * @see #lowerMedian()
     */
    public short min() throws NoSuchElementException {
        final short[] a = elements();

        if (a.length == 0) {
            throw new NoSuchElementException("Cannot compute min() for an empty tuple");
        }

        return N.min(a);
    }

    /**
     * Returns the maximum (largest) short value in this tuple.
     * <p>
     * For a single-element tuple, returns that element. Uses signed short comparison.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.ShortTuple3 t = ShortTuple.of((short) 3, (short) 1, (short) 2);
     * t.max();                           // returns 3
     *
     * ShortTuple.ShortTuple1 single = ShortTuple.of((short) 42);
     * single.max();                      // returns 42
     *
     * // Edge: negative values
     * ShortTuple.ShortTuple3 neg = ShortTuple.of((short) -1, (short) -3, (short) -2);
     * neg.max();                         // returns -1
     *
     * // Edge: empty tuple throws
     * ShortTuple<?> empty = ShortTuple.from(new short[0]);
     * empty.max();                       // throws NoSuchElementException
     * }</pre>
     *
     * @return the maximum short value in this tuple
     * @throws NoSuchElementException if the tuple is empty
     * @see #min()
     * @see #median()
     * @see #lowerMedian()
     */
    public short max() throws NoSuchElementException {
        final short[] a = elements();

        if (a.length == 0) {
            throw new NoSuchElementException("Cannot compute max() for an empty tuple");
        }

        return N.max(a);
    }

    /**
     * Returns the sum of all short values in this tuple as an {@code int}.
     * <p>
     * While this tuple stores short values, the sum is returned as an {@code int}
     * to prevent overflow when adding multiple short values together. For an empty
     * tuple the sum is {@code 0}.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.ShortTuple3 t = ShortTuple.of((short) 1, (short) 2, (short) 3);
     * t.sum();                           // returns 6  (int, not short)
     *
     * // result can exceed the short range; returned as int (not truncated)
     * ShortTuple.ShortTuple2 pair = ShortTuple.of((short) 20000, (short) 20000);
     * pair.sum();                        // returns 40000
     *
     * // Edge: empty tuple returns 0
     * ShortTuple<?> empty = ShortTuple.from(new short[0]);
     * empty.sum();                       // returns 0
     *
     * // Edge: negative values cancel
     * ShortTuple.ShortTuple2 neg = ShortTuple.of((short) -5, (short) 5);
     * neg.sum();                         // returns 0
     * }</pre>
     *
     * @return the sum of all short values in this tuple as an {@code int}; {@code 0} for an empty tuple
     * @see #average()
     */
    public int sum() {
        return N.sum(elements());
    }

    /**
     * Returns the average of all short values in this tuple as an {@code OptionalDouble}.
     * <p>
     * The arithmetic mean is represented as a {@code double}, including any fractional part.
     * The optional distinguishes an empty tuple from a non-empty tuple whose mean is zero.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.ShortTuple4 t = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4);
     * t.average();                       // returns OptionalDouble.of(2.5)
     *
     * ShortTuple.ShortTuple3 whole = ShortTuple.of((short) 1, (short) 2, (short) 3);
     * whole.average();                   // returns OptionalDouble.of(2.0)
     *
     * // Edge: single element
     * ShortTuple.ShortTuple1 single = ShortTuple.of((short) 7);
     * single.average();                  // returns OptionalDouble.of(7.0)
     *
     * // Edge: empty tuple returns an empty OptionalDouble
     * ShortTuple<?> empty = ShortTuple.from(new short[0]);
     * empty.average();                   // returns OptionalDouble.empty()
     * }</pre>
     *
     * @return the average of all short values in this tuple as an {@code OptionalDouble}, or an empty {@code OptionalDouble} if this tuple is empty
     * @see #sum()
     */
    public OptionalDouble average() {
        final short[] a = elements();

        return a.length == 0 ? OptionalDouble.empty() : OptionalDouble.of(N.average(a));
    }

    /**
     * Returns the conventional statistical median of this tuple as a {@code double}.
     * <p>
     * Elements are ordered by signed numeric value. For an odd arity, this is the middle value when
     * sorted. For an even arity, this is the arithmetic mean of the two middle values. That differs
     * from {@link #lowerMedian()}, which returns a {@code short} and, for even arities, the lower
     * middle element only.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.ShortTuple3 t3 = ShortTuple.of((short) 30, (short) 10, (short) 20);
     * double median = t3.median();   // 20.0 (middle of sorted: 10, 20, 30)
     *
     * // even arity: mean of the two middle values
     * ShortTuple.ShortTuple4 t4 = ShortTuple.of((short) 10, (short) 20, (short) 30, (short) 40);
     * double evenMedian = t4.median();   // 25.0 (mean of 20 and 30)
     *
     * // pair
     * ShortTuple.ShortTuple2 pair = ShortTuple.of((short) 10, (short) 30);
     * double pairMedian = pair.median();   // 20.0
     *
     * // single element
     * ShortTuple.ShortTuple1 single = ShortTuple.of((short) 7);
     * double singleMedian = single.median();   // 7.0
     *
     * // empty tuple -> throws NoSuchElementException
     * ShortTuple<?> empty = ShortTuple.from(new short[0]);
     * empty.median();   // throws NoSuchElementException
     * }</pre>
     *
     * @return the statistical median as a {@code double}
     * @throws NoSuchElementException if the tuple is empty
     * @see #lowerMedian()
     */
    public double median() throws NoSuchElementException {
        final short[] a = toArray();

        if (a.length == 0) {
            throw new NoSuchElementException("Cannot compute median() for an empty tuple");
        }

        // Sort the detached copy directly instead of retaining a cache and copying it again for selection.
        java.util.Arrays.sort(a);
        final int middle = a.length / 2;

        return a.length % 2 == 0 ? (a[middle - 1] + a[middle]) / 2d : a[middle];
    }

    /**
     * Returns the lower median of this tuple as a signed {@code short}.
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
     * ShortTuple.ShortTuple3 t3 = ShortTuple.of((short) 30, (short) 10, (short) 20);
     * short median = t3.lowerMedian();   // 20 (sorted: 10, 20, 30; index 1)
     *
     * // even number of elements: lower middle of sorted sequence
     * ShortTuple.ShortTuple4 t4 = ShortTuple.of((short) 10, (short) 20, (short) 30, (short) 40);
     * short evenMedian = t4.lowerMedian();   // 20 (sorted: 10, [20], 30, 40; lower of the two middles)
     *
     * // single element
     * ShortTuple.ShortTuple1 single = ShortTuple.of((short) 7);
     * short singleMedian = single.lowerMedian();   // 7
     *
     * // negative values
     * ShortTuple.ShortTuple3 neg = ShortTuple.of((short) -30, (short) -10, (short) -20);
     * short negMedian = neg.lowerMedian();   // -20 (sorted: -30, -20, -10)
     *
     * // empty tuple -> throws NoSuchElementException
     * ShortTuple<?> empty = ShortTuple.from(new short[0]);
     * empty.lowerMedian();   // throws NoSuchElementException
     * }</pre>
     *
     * @return the lower-median short (middle when sorted for odd arity; lower-middle when sorted for even arity)
     * @throws NoSuchElementException if the tuple is empty
     * @see #min()
     * @see #max()
     * @see #median()
     * @see N#lowerMedian(short...)
     */
    public short lowerMedian() throws NoSuchElementException {
        final short[] a = toArray();

        if (a.length == 0) {
            throw new NoSuchElementException("Cannot compute lowerMedian() for an empty tuple");
        }

        java.util.Arrays.sort(a);

        return a[(a.length - 1) / 2];
    }

    /**
     * Returns a tuple with the elements in reverse order.
     * <p>
     * Non-empty built-in tuples return a new tuple instance of the same arity-specific
     * subtype with all elements in reversed order; the empty tuple returns itself. The
     * original tuple remains unchanged as tuples are immutable.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.ShortTuple2 pair = ShortTuple.of((short) 1, (short) 2);
     * ShortTuple.ShortTuple2 rev2 = pair.reversed();
     * assert rev2._1 == 2;
     * assert rev2._2 == 1;
     *
     * ShortTuple.ShortTuple3 t3 = ShortTuple.of((short) 1, (short) 2, (short) 3);
     * ShortTuple.ShortTuple3 rev3 = t3.reversed();
     * rev3.toString();                   // returns "(3, 2, 1)"
     *
     * // single-element tuple reverses to an equal tuple
     * ShortTuple.ShortTuple1 t1 = ShortTuple.of((short) 9);
     * assert t1.reversed()._1 == 9;
     *
     * // Edge: empty tuple - returns the same instance
     * ShortTuple<?> empty = ShortTuple.from(new short[0]);
     * empty.reversed().arity();           // returns 0
     * }</pre>
     *
     * @return a tuple of the same arity with the elements in reverse order
     */
    public abstract TP reversed();

    /**
     * Checks if this tuple contains the specified short value.
     * <p>
     * Returns {@code true} if at least one element of this tuple equals the specified
     * value, {@code false} otherwise. For an empty tuple, always returns {@code false}.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.ShortTuple3 t = ShortTuple.of((short) 1, (short) 2, (short) 3);
     * t.contains((short) 2);             // returns true
     * t.contains((short) 5);             // returns false
     *
     * // Duplicate values - still found
     * ShortTuple.ShortTuple2 dup = ShortTuple.of((short) 10, (short) 10);
     * dup.contains((short) 10);          // returns true
     *
     * // Edge: empty tuple never contains anything
     * ShortTuple<?> empty = ShortTuple.from(new short[0]);
     * empty.contains((short) 0);         // returns false
     *
     * // Edge: negative value search
     * ShortTuple.ShortTuple2 neg = ShortTuple.of((short) -1, (short) -2);
     * neg.contains((short) -1);          // returns true
     * neg.contains((short) 1);           // returns false
     * }</pre>
     *
     * @param value the short value to search for
     * @return {@code true} if the value is found in this tuple, {@code false} otherwise
     */
    public abstract boolean contains(short value);

    /**
     * Returns a new array containing all elements of this tuple.
     * <p>
     * Creates and returns a new array containing all elements of this tuple in order. Modifications
     * to the returned array do not affect the tuple, preserving immutability. The
     * returned array has length equal to the tuple's arity.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.ShortTuple3 t = ShortTuple.of((short) 1, (short) 2, (short) 3);
     * short[] a = t.toArray();         // returns [1, 2, 3]
     * a[0] = 99;                       // does NOT modify the tuple - it is a defensive copy
     * assert t._1 == 1;
     *
     * ShortTuple.ShortTuple2 pair = ShortTuple.of((short) 10, (short) 20);
     * pair.toArray();                    // returns [10, 20]
     *
     * // Edge: empty tuple returns zero-length array
     * ShortTuple<?> empty = ShortTuple.from(new short[0]);
     * assert empty.toArray().length == 0;
     *
     * // Edge: single element
     * ShortTuple.ShortTuple1 single = ShortTuple.of((short) 5);
     * single.toArray();                  // returns [5]
     * }</pre>
     *
     * @return a new {@code short[]} array containing all tuple elements in order
     * @see #toList()
     * @see #stream()
     */
    public short[] toArray() {
        return elements().clone();
    }

    /**
     * Returns a new {@link ShortList} containing all elements of this tuple.
     * <p>
     * Converts this tuple to a mutable {@code ShortList} containing all elements
     * in their original order. The returned list is backed by a fresh array;
     * modifications to it do not affect this tuple.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.ShortTuple3 t = ShortTuple.of((short) 1, (short) 2, (short) 3);
     * ShortList list = t.toList();
     * list.size();                       // returns 3
     * list.get(0);                       // returns 1
     *
     * ShortTuple.ShortTuple2 pair = ShortTuple.of((short) 10, (short) 20);
     * pair.toList().get(1);              // returns 20
     *
     * // Edge: empty tuple gives empty list
     * ShortTuple<?> empty = ShortTuple.from(new short[0]);
     * empty.toList().size();             // returns 0
     *
     * // Edge: list is mutable but independent - adding does not affect tuple
     * list.add((short) 4);               // modifies the copy, not the tuple
     * t.arity();                         // still returns 3
     * }</pre>
     *
     * @return a new {@code ShortList} containing all tuple elements in order
     * @see #toArray()
     * @see #stream()
     */
    public ShortList toList() {
        return ShortList.of(toArray());
    }

    /**
     * Performs the given action for each element in this tuple.
     * <p>
     * Invokes the action once per element from left to right. Does not modify this
     * tuple. Primarily used for side effects such as logging, printing, or updating
     * external state. A {@code null} action results in {@link IllegalArgumentException}.
     * </p>
     *
     * <p>If the action throws, the exception is propagated immediately and the remaining elements
     * are not visited. An empty tuple invokes no action, but still rejects a {@code null} action.</p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.ShortTuple3 t = ShortTuple.of((short) 1, (short) 2, (short) 3);
     *
     * // Accumulate sum externally
     * java.util.concurrent.atomic.AtomicInteger total = new java.util.concurrent.atomic.AtomicInteger();
     * t.forEach(v -> total.addAndGet(v));   // adds each value to total
     * total.get();                          // returns 6
     *
     * // Collect visited values
     * java.util.List<Short> visited = new java.util.ArrayList<>();
     * t.forEach(v -> visited.add(v));   // collects each value into visited
     * java.util.List<Short> expected = java.util.List.of((short) 1, (short) 2, (short) 3);
     * assert visited.equals(expected);   // same encounter order as the tuple
     *
     * // Edge: empty tuple - consumer is never called
     * ShortTuple<?> empty = ShortTuple.from(new short[0]);
     * java.util.concurrent.atomic.AtomicInteger cnt = new java.util.concurrent.atomic.AtomicInteger();
     * empty.forEach(v -> cnt.incrementAndGet());   // action not invoked (empty tuple)
     * cnt.get();                                   // returns 0
     *
     * // Edge: null action throws
     * // t.forEach(null);                   // throws IllegalArgumentException
     * }</pre>
     *
     * @param <E> the type of exception that may be thrown by the action
     * @param action the action to be performed for each element, must not be {@code null}
     * @throws IllegalArgumentException if {@code action} is {@code null}
     * @throws E if {@code action} throws while processing an element of this tuple
     * @see #stream()
     */
    public <E extends Exception> void forEach(final Throwables.ShortConsumer<E> action) throws IllegalArgumentException, E {
        N.checkArgNotNull(action, cs.action);

        for (final short element : elements()) {
            action.accept(element);
        }
    }

    /**
     * Returns a {@link ShortStream} of all elements in this tuple.
     * <p>
     * Converts this tuple to a sequential {@code ShortStream} containing all elements
     * in their original order. This allows using standard stream operations like filter,
     * map, and reduce on the tuple elements.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.ShortTuple3 t = ShortTuple.of((short) 1, (short) 2, (short) 3);
     * t.stream().sum();                  // returns 6
     *
     * ShortTuple.ShortTuple2 pair = ShortTuple.of((short) 10, (short) 20);
     * pair.stream().max().getAsShort();  // returns 20
     *
     * // Edge: empty tuple produces empty stream
     * ShortTuple<?> empty = ShortTuple.from(new short[0]);
     * empty.stream().sum();              // returns 0
     * empty.stream().count();            // returns 0
     *
     * // Edge: filter and count
     * ShortTuple.ShortTuple3 t2 = ShortTuple.of((short) 1, (short) -2, (short) 3);
     * t2.stream().filter(v -> v > 0).count();  // returns 2
     * }</pre>
     *
     * @return a sequential {@code ShortStream} containing all tuple elements in order
     * @see #toArray()
     * @see #toList()
     */
    public ShortStream stream() {
        final short[] a = elements;

        return ShortStream.of(a != null ? a : toArray());
    }

    /**
     * Returns a hash code value for this tuple.
     * <p>
     * The hash code is content-based and consistent with {@link #equals(Object)}:
     * equal tuples produce equal hash codes.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.ShortTuple3 a = ShortTuple.of((short) 1, (short) 2, (short) 3);
     * ShortTuple.ShortTuple3 b = ShortTuple.of((short) 1, (short) 2, (short) 3);
     * boolean same = a.hashCode() == b.hashCode(); // true
     *
     * // Edge: empty tuple has a stable hash
     * ShortTuple<?> empty = ShortTuple.from(new short[0]);
     * empty.hashCode();                  // does not throw
     *
     * // Edge: single-element tuple
     * ShortTuple.ShortTuple1 t1 = ShortTuple.of((short) 0);
     * t1.hashCode();                     // does not throw
     * }</pre>
     *
     * @return a hash code value for this tuple
     * @see #equals(Object)
     */
    @Override
    public int hashCode() {
        final short[] a = elements();

        if (a.length == 0) {
            return 1;
        }

        int result = a[0];

        for (int i = 1; i < a.length; i++) {
            result = 31 * result + a[i];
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
     *       (so a {@code ShortTuple2} never equals a {@code ShortTuple3}), and contains
     *       the same short values in the same order.</li>
     * </ul>
     *
     * <p>This method is consistent with {@link #hashCode()}.</p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.ShortTuple3 a = ShortTuple.of((short) 1, (short) 2, (short) 3);
     * ShortTuple.ShortTuple3 b = ShortTuple.of((short) 1, (short) 2, (short) 3);
     * a.equals(b);                       // returns true
     *
     * // Different values in same arity
     * ShortTuple.ShortTuple3 c = ShortTuple.of((short) 3, (short) 2, (short) 1);
     * a.equals(c);                       // returns false
     *
     * // Edge: different arity is never equal
     * ShortTuple.ShortTuple2 d = ShortTuple.of((short) 1, (short) 2);
     * a.equals(d);                       // returns false
     *
     * // Edge: null is never equal
     * a.equals(null);                    // returns false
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
            return N.equals(elements(), ((ShortTuple<?>) obj).elements());
        }
    }

    /**
     * Returns a string representation of this tuple in the form {@code "()"} for an empty tuple
     * or {@code "(e1, e2, ...)"} for a non-empty tuple, with elements separated by {@code ", "}.
     * <p>The arity-specific subclasses override this method with an equivalent specialized implementation.</p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.of((short) 1, (short) 2, (short) 3).toString();   // returns "(1, 2, 3)"
     * ShortTuple.from(new short[0]).toString();   // returns "()"
     * }</pre>
     *
     * @return a string representation of this tuple
     */
    @Override
    public String toString() {
        final short[] a = elements();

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
     * Returns the internal array containing all short elements in this tuple.
     * <p><b>&#9888;&#65039; Warning:</b> The returned array is the internal representation of this tuple.
     * Modifying the returned array will compromise the immutability of this tuple.
     * Use {@link #toArray()} instead if you need an array that can be safely modified.
     * </p>
     *
     * @return the internal array of short elements
     */
    abstract short[] elements();

    private static short minOf(final short a, final short b) {
        return a <= b ? a : b;
    }

    private static short maxOf(final short a, final short b) {
        return a >= b ? a : b;
    }

    /**
     * An empty ShortTuple containing no elements (arity 0).
     * <p>
     * This type is {@code public} so pattern-matching {@code switch} expressions over the {@code sealed}
     * {@link ShortTuple} hierarchy can be exhaustive without a {@code default} branch, while its constructor
     * remains package-private; callers obtain the shared instance via {@link #from(short[])} with a
     * {@code null} or zero-length array. {@link #sum()} returns 0 and {@link #average()} returns an empty {@code OptionalDouble}, while
     * {@link #min()}, {@link #max()}, {@link #lowerMedian()}, and {@link #median()} all throw {@link java.util.NoSuchElementException}.
     * </p>
     */
    public static final class ShortTuple0 extends ShortTuple<ShortTuple0> {

        /** The shared empty short tuple. */
        private static final ShortTuple0 EMPTY = new ShortTuple0();

        /**
         * Package-private constructor for internal use only; the empty tuple is exposed as a shared
         * singleton via {@link ShortTuple#from(short[])}.
         */
        ShortTuple0() {
        }

        /**
         * Returns the number of elements in this tuple, which is always 0.
         *
         * @return 0
         */
        @Override
        public int arity() {
            return 0;
        }

        /**
         * Returns the minimum short value in this tuple.
         * Since this tuple is empty, this method always throws an exception.
         *
         * @return never returns normally
         * @throws NoSuchElementException always, because the tuple is empty
         */
        @Override
        public short min() throws NoSuchElementException {
            throw new NoSuchElementException("Cannot compute min() for an empty tuple");
        }

        /**
         * Returns the maximum short value in this tuple.
         * Since this tuple is empty, this method always throws an exception.
         *
         * @return never returns normally
         * @throws NoSuchElementException always, because the tuple is empty
         */
        @Override
        public short max() throws NoSuchElementException {
            throw new NoSuchElementException("Cannot compute max() for an empty tuple");
        }

        /**
         * Returns the sum of all short values in this tuple as an int.
         * For an empty tuple, the sum is {@code 0}.
         *
         * @return {@code 0}
         */
        @Override
        public int sum() {
            return 0;
        }

        /**
         * Returns the average of all short values in this tuple.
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
         * Returns the lower median short value in this tuple.
         * Since this tuple is empty, this method always throws an exception.
         *
         * @return never returns normally
         * @throws NoSuchElementException always, because the tuple is empty
         */
        @Override
        public short lowerMedian() throws NoSuchElementException {
            throw new NoSuchElementException("Cannot compute lowerMedian() for an empty tuple");
        }

        /**
         * Returns this empty tuple instance.
         * Since this tuple has no elements, reversing has no effect.
         *
         * @return this {@code ShortTuple0} instance
         */
        @Override
        public ShortTuple0 reversed() {
            return this;
        }

        /**
         * Checks if this tuple contains the specified short value.
         * Since this tuple is empty, this method always returns {@code false}.
         *
         * @param value the short value to search for
         * @return {@code false} always, because the tuple is empty
         */
        @Override
        public boolean contains(final short value) {
            return false;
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

        /**
         * Returns the shared empty short array.
         *
         * @return an empty short array
         */
        @Override
        short[] elements() {
            return N.EMPTY_SHORT_ARRAY;
        }
    }

    /**
     * A {@code ShortTuple} containing exactly one {@code short} element.
     * <p>
     * The value is the public final field {@code _1}. Aggregates such as {@link #min()},
     * {@link #max()}, {@link #median()}, {@link #lowerMedian()}, {@link #sum()}, and {@link #average()} all reflect
     * that single element.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.ShortTuple1 single = ShortTuple.of((short) 42);
     * short value = single._1;   // 42
     * short min = single.min();  // 42 (single element)
     * }</pre>
     */
    public static final class ShortTuple1 extends ShortTuple<ShortTuple1> {

        /** The single short value stored in this tuple. */
        public final short _1;

        /**
         * Package-private no-argument constructor for internal use only; creates a tuple with the
         * element set to {@code 0}. Tuples are normally created via the {@code ShortTuple.of(...)} factory methods.
         */
        ShortTuple1() {
            this((short) 0);
        }

        /**
         * Package-private constructor for internal use only. Tuples are normally created via the
         * {@code ShortTuple.of(...)} factory methods.
         *
         * @param _1 the short value to store in the tuple
         */
        ShortTuple1(final short _1) {
            this._1 = _1;
        }

        /**
         * Returns the number of elements in this tuple, which is always 1.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple1 t = ShortTuple.of((short) 42);
         * t.arity();                         // returns 1
         *
         * // Edge: zero value - arity still 1
         * ShortTuple.of((short) 0).arity();  // returns 1
         *
         * // Edge: negative value - arity still 1
         * ShortTuple.of((short) -1).arity(); // returns 1
         * }</pre>
         *
         * @return 1
         */
        @Override
        public int arity() {
            return 1;
        }

        /**
         * Returns the minimum short value in this tuple.
         * Since this tuple contains only one element, it returns that element.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple1 t = ShortTuple.of((short) 7);
         * t.min();                           // returns 7
         *
         * ShortTuple.ShortTuple1 t2 = ShortTuple.of((short) -100);
         * t2.min();                          // returns -100
         *
         * // Edge: zero
         * ShortTuple.of((short) 0).min();    // returns 0
         *
         * // Edge: Short.MAX_VALUE
         * ShortTuple.of(Short.MAX_VALUE).min(); // returns 32767
         * }</pre>
         *
         * @return the single short value in this tuple
         */
        @Override
        public short min() {
            return _1;
        }

        /**
         * Returns the maximum short value in this tuple.
         * Since this tuple contains only one element, it returns that element.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple1 t = ShortTuple.of((short) 7);
         * t.max();                           // returns 7
         *
         * ShortTuple.ShortTuple1 t2 = ShortTuple.of((short) -100);
         * t2.max();                          // returns -100
         *
         * // Edge: zero
         * ShortTuple.of((short) 0).max();    // returns 0
         *
         * // Edge: Short.MIN_VALUE
         * ShortTuple.of(Short.MIN_VALUE).max(); // returns -32768
         * }</pre>
         *
         * @return the single short value in this tuple
         */
        @Override
        public short max() {
            return _1;
        }

        /**
         * Returns the sum of all short values in this tuple as an int.
         * Since this tuple contains only one element, it returns that element widened to an {@code int}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple1 t = ShortTuple.of((short) 7);
         * int s = t.sum();   // returns 7
         *
         * ShortTuple.ShortTuple1 neg = ShortTuple.of((short) -3);
         * int ns = neg.sum();   // returns -3
         *
         * ShortTuple.ShortTuple1 maxVal = ShortTuple.of(Short.MAX_VALUE);
         * int ms = maxVal.sum();   // returns 32767 (widened to int, no overflow)
         *
         * ShortTuple.ShortTuple1 minVal = ShortTuple.of(Short.MIN_VALUE);
         * int mn = minVal.sum();   // returns -32768
         * }</pre>
         *
         * @return the single short value widened to an {@code int} (sign-extended)
         */
        @Override
        public int sum() {
            return _1;
        }

        /**
         * Returns the average of all short values in this tuple as an OptionalDouble.
         * Since this tuple contains only one element, it returns that element wrapped in an {@code OptionalDouble}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple1 t = ShortTuple.of((short) 5);
         * t.average();   // returns OptionalDouble.of(5.0)
         *
         * ShortTuple.ShortTuple1 neg = ShortTuple.of((short) -10);
         * neg.average();   // returns OptionalDouble.of(-10.0)
         *
         * ShortTuple.ShortTuple1 zero = ShortTuple.of((short) 0);
         * zero.average();   // returns OptionalDouble.of(0.0)
         *
         * ShortTuple.ShortTuple1 maxVal = ShortTuple.of(Short.MAX_VALUE);
         * maxVal.average();   // returns OptionalDouble.of(32767.0)
         * }</pre>
         *
         * @return the single short value wrapped in an {@code OptionalDouble}
         */
        @Override
        public OptionalDouble average() {
            return OptionalDouble.of(_1);
        }

        /**
         * Returns the statistical median of this one-element tuple as a {@code double}
         * (the element itself, widened).
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple1 t = ShortTuple.of((short) 42);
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
         * ShortTuple.ShortTuple1 t = ShortTuple.of((short) 42);
         * short median = t.lowerMedian();   // 42
         *
         * ShortTuple.ShortTuple1 zero = ShortTuple.of((short) 0);
         * short zeroMedian = zero.lowerMedian();   // 0
         *
         * // minimum short value
         * ShortTuple.ShortTuple1 minShort = ShortTuple.of((short) -32768);
         * short minMedian = minShort.lowerMedian();   // -32768
         *
         * // maximum short value
         * ShortTuple.ShortTuple1 maxShort = ShortTuple.of((short) 32767);
         * short maxMedian = maxShort.lowerMedian();   // 32767
         * }</pre>
         *
         * @return the single short value in this tuple
         */
        @Override
        public short lowerMedian() {
            return _1;
        }

        /**
         * Returns a new ShortTuple.ShortTuple1 with the same element.
         * Since this tuple has only one element, reversing has no effect on the contained value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple1 t = ShortTuple.of((short) 42);
         * ShortTuple.ShortTuple1 rev = t.reversed();
         * // rev._1 == 42  (same value, new instance)
         *
         * ShortTuple.ShortTuple1 neg = ShortTuple.of((short) -1);
         * ShortTuple.ShortTuple1 negRev = neg.reversed();
         * // negRev._1 == -1
         *
         * ShortTuple.ShortTuple1 maxVal = ShortTuple.of(Short.MAX_VALUE);
         * ShortTuple.ShortTuple1 maxRev = maxVal.reversed();
         * // maxRev._1 == Short.MAX_VALUE
         *
         * ShortTuple.ShortTuple1 dup = ShortTuple.of((short) 0);
         * // dup.reversed()._1 == 0
         * }</pre>
         *
         * @return a new ShortTuple.ShortTuple1 with the same element
         */
        @Override
        public ShortTuple1 reversed() {
            return new ShortTuple1(_1);
        }

        /**
         * Checks if this tuple contains the specified short value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple1 t = ShortTuple.of((short) 5);
         * boolean hasFive = t.contains((short) 5);   // returns true
         * boolean hasSix  = t.contains((short) 6);   // returns false
         *
         * ShortTuple.ShortTuple1 neg = ShortTuple.of((short) -1);
         * boolean hasNeg  = neg.contains((short) -1);   // returns true
         * boolean hasZero = neg.contains((short) 0);    // returns false
         *
         * ShortTuple.ShortTuple1 minVal = ShortTuple.of(Short.MIN_VALUE);
         * boolean hasMin = minVal.contains(Short.MIN_VALUE);   // returns true
         * }</pre>
         *
         * @param value the short value to search for
         * @return {@code true} if the element equals {@code value}, {@code false} otherwise
         */
        @Override
        public boolean contains(final short value) {
            return _1 == value;
        }

        /**
         * Returns a hash code value for this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple1 t = ShortTuple.of((short) 7);
         * int h = t.hashCode();   // returns 7
         *
         * ShortTuple.ShortTuple1 neg = ShortTuple.of((short) -3);
         * int nh = neg.hashCode();   // returns -3
         *
         * ShortTuple.ShortTuple1 zero = ShortTuple.of((short) 0);
         * int zh = zero.hashCode();   // returns 0
         *
         * // Equal tuples have equal hash codes
         * ShortTuple.ShortTuple1 a = ShortTuple.of((short) 10);
         * ShortTuple.ShortTuple1 b = ShortTuple.of((short) 10);
         * // a.hashCode() == b.hashCode()  -> true
         * }</pre>
         *
         * @return the single short element widened to an {@code int} (sign-extended)
         */
        @Override
        public int hashCode() {
            return _1;
        }

        /**
         * Compares this tuple to the specified object for equality.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple1 a = ShortTuple.of((short) 5);
         * ShortTuple.ShortTuple1 b = ShortTuple.of((short) 5);
         * boolean eq = a.equals(b);   // returns true
         *
         * ShortTuple.ShortTuple1 c = ShortTuple.of((short) 6);
         * boolean neq = a.equals(c);   // returns false
         *
         * boolean selfEq = a.equals(a);   // returns true (same reference)
         *
         * boolean nullEq = a.equals(null);   // returns false
         * }</pre>
         *
         * @param obj the object to be compared for equality with this tuple
         * @return {@code true} if the specified object is a ShortTuple.ShortTuple1 with the same element, {@code false} otherwise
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
         * Returns a string representation of this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple1 t = ShortTuple.of((short) 3);
         * String s = t.toString();   // returns "(3)"
         *
         * ShortTuple.ShortTuple1 neg = ShortTuple.of((short) -7);
         * String ns = neg.toString();   // returns "(-7)"
         *
         * ShortTuple.ShortTuple1 zero = ShortTuple.of((short) 0);
         * String zs = zero.toString();   // returns "(0)"
         *
         * ShortTuple.ShortTuple1 maxVal = ShortTuple.of(Short.MAX_VALUE);
         * String ms = maxVal.toString();   // returns "(32767)"
         * }</pre>
         *
         * @return a string representation in the format "(element)"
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
        public <E extends Exception> void forEach(final Throwables.ShortConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1);
        }

        /**
         * Returns the internal array of short elements.
         * The array is lazily initialized on first access.
         * <p><b>&#9888;&#65039; Warning:</b> The returned array is the internal representation of this tuple.
         * Modifying the returned array will compromise the immutability of this tuple.
         * Use {@link #toArray()} instead if you need an array that can be safely modified.
         * </p>
         *
         * @return the internal array of short elements
         */
        @Override
        short[] elements() {
            short[] a = elements;

            if (a == null) {
                elements = a = new short[] { _1 };
            }

            return a;
        }
    }

    /**
     * A {@code ShortTuple} containing exactly two {@code short} elements.
     * <p>
     * Components are the public final fields {@code _1} and {@code _2}. Besides the operations from
     * {@link ShortTuple}, this type adds element-unpacking helpers that
     * pass both values to a bi-consumer / bi-function / bi-predicate (distinct from the whole-tuple
     * {@code accept}/{@code map}/{@code filter} on the base tuple type):
     * </p>
     * <ul>
     *   <li>{@link #accept(Throwables.ShortBiConsumer)} — both elements as primitives</li>
     *   <li>{@link #map(Throwables.ShortBiFunction)} — map both elements to one result</li>
     *   <li>{@link #filter(Throwables.ShortBiPredicate)} — keep this pair in an {@link Optional} if the predicate holds</li>
     * </ul>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.ShortTuple2 pair = ShortTuple.of((short)3, (short)5);
     * int product = pair.map((a, b) -> a * b);   // 15
     * }</pre>
     */
    public static final class ShortTuple2 extends ShortTuple<ShortTuple2> {

        /** The first short value in this tuple. */
        public final short _1;
        /** The second short value in this tuple. */
        public final short _2;

        /**
         * Package-private no-argument constructor for internal use only; creates a tuple with all
         * elements set to {@code 0}. Tuples are normally created via the {@code ShortTuple.of(...)} factory methods.
         */
        ShortTuple2() {
            this((short) 0, (short) 0);
        }

        /**
         * Package-private constructor for internal use only. Tuples are normally created via the
         * {@code ShortTuple.of(...)} factory methods.
         *
         * @param _1 the first short value
         * @param _2 the second short value
         */
        ShortTuple2(final short _1, final short _2) {
            this._1 = _1;
            this._2 = _2;
        }

        /**
         * Returns the number of elements in this tuple, which is always 2.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple2 t = ShortTuple.of((short) 1, (short) 2);
         * int n = t.arity();   // returns 2
         *
         * ShortTuple.ShortTuple2 neg = ShortTuple.of((short) -5, (short) -3);
         * int nn = neg.arity();   // returns 2
         *
         * ShortTuple.ShortTuple2 bounds = ShortTuple.of(Short.MIN_VALUE, Short.MAX_VALUE);
         * int bn = bounds.arity();   // returns 2
         *
         * ShortTuple.ShortTuple2 dups = ShortTuple.of((short) 0, (short) 0);
         * int dn = dups.arity();   // returns 2
         * }</pre>
         *
         * @return 2
         */
        @Override
        public int arity() {
            return 2;
        }

        /**
         * Returns the minimum short value in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple2 t = ShortTuple.of((short) 3, (short) 7);
         * short min = t.min();   // returns 3
         *
         * ShortTuple.ShortTuple2 rev = ShortTuple.of((short) 7, (short) 3);
         * short rmin = rev.min();   // returns 3
         *
         * ShortTuple.ShortTuple2 neg = ShortTuple.of((short) -5, (short) -1);
         * short nmin = neg.min();   // returns -5
         *
         * ShortTuple.ShortTuple2 bounds = ShortTuple.of(Short.MIN_VALUE, Short.MAX_VALUE);
         * short bmin = bounds.min();   // returns Short.MIN_VALUE (-32768)
         * }</pre>
         *
         * @return the smaller of the two short values
         */
        @Override
        public short min() {
            return minOf(_1, _2);
        }

        /**
         * Returns the maximum short value in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple2 t = ShortTuple.of((short) 3, (short) 7);
         * short max = t.max();   // returns 7
         *
         * ShortTuple.ShortTuple2 rev = ShortTuple.of((short) 7, (short) 3);
         * short rmax = rev.max();   // returns 7
         *
         * ShortTuple.ShortTuple2 neg = ShortTuple.of((short) -5, (short) -1);
         * short nmax = neg.max();   // returns -1
         *
         * ShortTuple.ShortTuple2 bounds = ShortTuple.of(Short.MIN_VALUE, Short.MAX_VALUE);
         * short bmax = bounds.max();   // returns Short.MAX_VALUE (32767)
         * }</pre>
         *
         * @return the larger of the two short values
         */
        @Override
        public short max() {
            return maxOf(_1, _2);
        }

        /**
         * Returns the sum of all short values in this tuple as an int.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple2 t = ShortTuple.of((short) 3, (short) 7);
         * int sum = t.sum();   // returns 10
         *
         * ShortTuple.ShortTuple2 neg = ShortTuple.of((short) -3, (short) -7);
         * int nsum = neg.sum();   // returns -10
         *
         * ShortTuple.ShortTuple2 mixed = ShortTuple.of((short) -5, (short) 5);
         * int msum = mixed.sum();   // returns 0
         *
         * ShortTuple.ShortTuple2 bounds = ShortTuple.of(Short.MAX_VALUE, Short.MAX_VALUE);
         * int bsum = bounds.sum();   // returns 65534 (no int overflow)
         * }</pre>
         *
         * @return the sum of both short values as an {@code int}
         */
        @Override
        public int sum() {
            return _1 + _2;
        }

        /**
         * Returns the average of all short values in this tuple as an OptionalDouble.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple2 t = ShortTuple.of((short) 3, (short) 7);
         * t.average();   // returns OptionalDouble.of(5.0)
         *
         * ShortTuple.ShortTuple2 odd = ShortTuple.of((short) 1, (short) 2);
         * odd.average();   // returns OptionalDouble.of(1.5)
         *
         * ShortTuple.ShortTuple2 neg = ShortTuple.of((short) -3, (short) -7);
         * neg.average();   // returns OptionalDouble.of(-5.0)
         *
         * ShortTuple.ShortTuple2 mixed = ShortTuple.of((short) -1, (short) 1);
         * mixed.average();   // returns OptionalDouble.of(0.0)
         * }</pre>
         *
         * @return the average of both short values as an {@code OptionalDouble}
         */
        @Override
        public OptionalDouble average() {
            return OptionalDouble.of((_1 + _2) / 2d);
        }

        /**
         * Returns the statistical median of this pair: the arithmetic mean of both elements as a
         * {@code double} (not truncated to {@code short}).
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of((short) 3, (short) 7).median();    // 5.0
         * ShortTuple.of((short) 10, (short) 20).median();  // 15.0
         * ShortTuple.of((short) -5, (short) 5).median();   // 0.0
         * // (-32768 + 32767) / 2 = -0.5
         * ShortTuple.of(Short.MIN_VALUE, Short.MAX_VALUE).median();   // -0.5
         * }</pre>
         *
         * @return {@code (_1 + _2) / 2.0}
         * @see #lowerMedian()
         */
        @Override
        public double median() {
            return (_1 + _2) / 2d;
        }

        /**
         * Returns the lower median of this pair: the smaller of the two signed values.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * // sorted(3, 7) -> lower middle = 3
         * ShortTuple.of((short) 3, (short) 7).lowerMedian();    // returns 3
         * ShortTuple.of((short) 7, (short) 3).lowerMedian();    // returns 3
         *
         * // same values
         * ShortTuple.of((short) 5, (short) 5).lowerMedian();    // returns 5
         *
         * // negative and boundary
         * ShortTuple.of((short) -5, (short) -10).lowerMedian();               // returns -10
         * ShortTuple.of(Short.MIN_VALUE, Short.MAX_VALUE).lowerMedian();      // returns -32768
         * }</pre>
         *
         * @return {@code min(_1, _2)}
         * @see #median()
         */
        @Override
        public short lowerMedian() {
            return minOf(_1, _2);
        }

        /**
         * Returns a new ShortTuple.ShortTuple2 with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple2 t = ShortTuple.of((short) 1, (short) 2);
         * ShortTuple.ShortTuple2 rev = t.reversed();
         * // rev._1 == 2, rev._2 == 1
         *
         * ShortTuple.ShortTuple2 neg = ShortTuple.of((short) -5, (short) 10);
         * ShortTuple.ShortTuple2 nrev = neg.reversed();
         * // nrev._1 == 10, nrev._2 == -5
         *
         * ShortTuple.ShortTuple2 dups = ShortTuple.of((short) 3, (short) 3);
         * ShortTuple.ShortTuple2 drev = dups.reversed();
         * // drev._1 == 3, drev._2 == 3
         *
         * ShortTuple.ShortTuple2 bounds = ShortTuple.of(Short.MIN_VALUE, Short.MAX_VALUE);
         * ShortTuple.ShortTuple2 brev = bounds.reversed();
         * // brev._1 == Short.MAX_VALUE, brev._2 == Short.MIN_VALUE
         * }</pre>
         *
         * @return a new ShortTuple.ShortTuple2 with the elements swapped
         */
        @Override
        public ShortTuple2 reversed() {
            return new ShortTuple2(_2, _1);
        }

        /**
         * Checks if this tuple contains the specified short value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple2 t = ShortTuple.of((short) 3, (short) 7);
         * boolean hasThree = t.contains((short) 3);   // returns true
         * boolean hasSeven = t.contains((short) 7);   // returns true
         * boolean hasFive  = t.contains((short) 5);   // returns false
         *
         * ShortTuple.ShortTuple2 neg = ShortTuple.of((short) -5, (short) -1);
         * boolean hasNeg = neg.contains((short) -5);   // returns true
         * boolean hasPos = neg.contains((short) 5);    // returns false
         *
         * ShortTuple.ShortTuple2 bounds = ShortTuple.of(Short.MIN_VALUE, Short.MAX_VALUE);
         * boolean hasMin = bounds.contains(Short.MIN_VALUE);   // returns true
         * }</pre>
         *
         * @param value the short value to search for
         * @return {@code true} if the value is found in this tuple, {@code false} otherwise
         */
        @Override
        public boolean contains(final short value) {
            return _1 == value || _2 == value;
        }

        /**
         * Performs the given action for each element in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple2 t = ShortTuple.of((short) 3, (short) 7);
         * // Iterate and print each element
         * t.forEach(v -> System.out.println(v));  // Prints: 3 then 7
         *
         * // Accumulate sum externally
         * int[] total = {0};
         * t.forEach(v -> total[0] += v);
         * // total[0] == 10
         *
         * ShortTuple.ShortTuple2 neg = ShortTuple.of((short) -5, (short) -1);
         * int[] nTotal = {0};
         * neg.forEach(v -> nTotal[0] += v);
         * // nTotal[0] == -6
         *
         * ShortTuple.ShortTuple2 bounds = ShortTuple.of(Short.MIN_VALUE, Short.MAX_VALUE);
         * int[] count = {0};
         * bounds.forEach(v -> count[0]++);  // count[0] == 2
         * }</pre>
         *
         * @param <E> the type of exception that may be thrown by the action
         * @param action the action to be performed for each element, must not be {@code null}
         * @throws IllegalArgumentException if {@code action} is {@code null}
         * @throws E if {@code action} throws while processing an element of this tuple
         */
        @Override
        public <E extends Exception> void forEach(final Throwables.ShortConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1);
            action.accept(_2);
        }

        /**
         * Invokes {@code action} once with both elements ({@code _1}, {@code _2}).
         * <p>
         * This is the element-unpacking overload for pairs. It differs from
         * {@link #accept(Throwables.Consumer)}, which receives this tuple object, and from
         * {@link #forEach(Throwables.ShortConsumer)}, which invokes a consumer once per element.
         * </p>
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple2 pair = ShortTuple.of((short) 3, (short) 5);
         * pair.accept((a, b) -> System.out.println(a + " + " + b + " = " + (a + b)));
         * // Prints: 3 + 5 = 8
         *
         * int[] result = {0};
         * pair.accept((a, b) -> result[0] = a * b);
         * // result[0] == 15
         *
         * ShortTuple.ShortTuple2 neg = ShortTuple.of((short) -2, (short) 4);
         * int[] diff = {0};
         * neg.accept((a, b) -> diff[0] = b - a);
         * // diff[0] == 6
         *
         * ShortTuple.ShortTuple2 bounds = ShortTuple.of(Short.MIN_VALUE, Short.MAX_VALUE);
         * int[] sum = {0};
         * bounds.accept((a, b) -> sum[0] = a + b);
         * // sum[0] == -1
         * }</pre>
         *
         * @param <E> the type of exception that may be thrown by the action
         * @param action the bi-consumer to apply to both elements, must not be {@code null}
         * @throws IllegalArgumentException if {@code action} is {@code null}
         * @throws E if {@code action} throws when invoked with this tuple's elements
         * @see #forEach(Throwables.ShortConsumer)
         * @see #map(Throwables.ShortBiFunction)
         * @see #accept(Throwables.Consumer)
         */
        public <E extends Exception> void accept(final Throwables.ShortBiConsumer<E> action) throws IllegalArgumentException, E {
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
         * ShortTuple.ShortTuple2 pair = ShortTuple.of((short) 3, (short) 5);
         * int product = pair.map((a, b) -> a * b);   // returns 15
         *
         * String desc = pair.map((a, b) -> a + " and " + b);   // returns "3 and 5"
         *
         * ShortTuple.ShortTuple2 neg = ShortTuple.of((short) -2, (short) 4);
         * int diff = neg.map((a, b) -> b - a);   // returns 6
         *
         * // Mapper returning null is allowed (@MayReturnNull)
         * Object nullResult = pair.map((a, b) -> null);   // returns null
         * }</pre>
         *
         * @param <U> the type of the result value
         * @param <E> the type of exception that may be thrown by the mapper
         * @param mapper the bi-function to apply to both elements, must not be {@code null}
         * @return the result of applying the bi-function to both elements (may be {@code null})
         * @throws IllegalArgumentException if {@code mapper} is {@code null}
         * @throws E if {@code mapper} throws when applied to this tuple's elements
         * @see #accept(Throwables.ShortBiConsumer)
         * @see #filter(Throwables.ShortBiPredicate)
         * @see #map(Throwables.Function)
         */
        @MayReturnNull
        public <U, E extends Exception> U map(final Throwables.ShortBiFunction<? extends U, E> mapper) throws IllegalArgumentException, E {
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
         * ShortTuple.ShortTuple2 pair = ShortTuple.of((short) 3, (short) 5);
         * Optional<ShortTuple.ShortTuple2> result = pair.filter((a, b) -> a < b);
         * // result.isPresent() == true (since 3 < 5)
         *
         * Optional<ShortTuple.ShortTuple2> empty = pair.filter((a, b) -> a > b);
         * // empty.isPresent() == false (since 3 is not > 5)
         *
         * ShortTuple.ShortTuple2 neg = ShortTuple.of((short) -5, (short) -1);
         * Optional<ShortTuple.ShortTuple2> negResult = neg.filter((a, b) -> a < 0 && b < 0);
         * // negResult.isPresent() == true (both negative)
         *
         * ShortTuple.ShortTuple2 eq = ShortTuple.of((short) 4, (short) 4);
         * Optional<ShortTuple.ShortTuple2> eqEmpty = eq.filter((a, b) -> a != b);
         * // eqEmpty.isPresent() == false (values are equal)
         * }</pre>
         *
         * @param <E> the type of exception that may be thrown by the predicate
         * @param predicate the bi-predicate to test both elements, must not be {@code null}
         * @return an Optional containing this tuple if the predicate returns {@code true}, empty Optional otherwise
         * @throws IllegalArgumentException if {@code predicate} is {@code null}
         * @throws E if {@code predicate} throws when testing this tuple's elements
         * @see #accept(Throwables.ShortBiConsumer)
         * @see #map(Throwables.ShortBiFunction)
         * @see #filter(Throwables.Predicate)
         */
        public <E extends Exception> Optional<ShortTuple2> filter(final Throwables.ShortBiPredicate<E> predicate) throws IllegalArgumentException, E {
            N.checkArgNotNull(predicate, cs.predicate);

            return predicate.test(_1, _2) ? Optional.of(this) : Optional.empty();
        }

        /**
         * Returns a hash code value for this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple2 t = ShortTuple.of((short) 1, (short) 2);
         * int h = t.hashCode();   // returns 31 * 1 + 2 == 33
         *
         * ShortTuple.ShortTuple2 same = ShortTuple.of((short) 1, (short) 2);
         * // t.hashCode() == same.hashCode()  -> true
         *
         * ShortTuple.ShortTuple2 diff = ShortTuple.of((short) 2, (short) 1);
         * // t.hashCode() != diff.hashCode()  -> likely true (order matters)
         *
         * ShortTuple.ShortTuple2 neg = ShortTuple.of((short) -1, (short) -2);
         * int nh = neg.hashCode();   // returns 31 * (-1) + (-2) == -33
         * }</pre>
         *
         * @return a hash code value calculated from both elements
         */
        @Override
        public int hashCode() {
            return 31 * _1 + _2;
        }

        /**
         * Compares this tuple to the specified object for equality.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple2 a = ShortTuple.of((short) 3, (short) 5);
         * ShortTuple.ShortTuple2 b = ShortTuple.of((short) 3, (short) 5);
         * boolean eq = a.equals(b);   // returns true
         *
         * ShortTuple.ShortTuple2 c = ShortTuple.of((short) 5, (short) 3);
         * boolean neq = a.equals(c);   // returns false (order matters)
         *
         * boolean selfEq = a.equals(a);   // returns true (same reference)
         *
         * boolean nullEq = a.equals(null);   // returns false
         * }</pre>
         *
         * @param obj the object to be compared for equality with this tuple
         * @return {@code true} if the specified object is a ShortTuple.ShortTuple2 with the same elements in the same order, {@code false} otherwise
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
         * Returns a string representation of this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple2 t = ShortTuple.of((short) 3, (short) 5);
         * String s = t.toString();   // returns "(3, 5)"
         *
         * ShortTuple.ShortTuple2 neg = ShortTuple.of((short) -1, (short) -2);
         * String ns = neg.toString();   // returns "(-1, -2)"
         *
         * ShortTuple.ShortTuple2 zero = ShortTuple.of((short) 0, (short) 0);
         * String zs = zero.toString();   // returns "(0, 0)"
         *
         * ShortTuple.ShortTuple2 bounds = ShortTuple.of(Short.MIN_VALUE, Short.MAX_VALUE);
         * String bs = bounds.toString();   // returns "(-32768, 32767)"
         * }</pre>
         *
         * @return a string representation in the format "(element1, element2)"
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
         * Returns the internal array of short elements.
         * The array is lazily initialized on first access.
         * <p><b>&#9888;&#65039; Warning:</b> The returned array is the internal representation of this tuple.
         * Modifying the returned array will compromise the immutability of this tuple.
         * Use {@link #toArray()} instead if you need an array that can be safely modified.
         * </p>
         *
         * @return the internal array of short elements
         */
        @Override
        short[] elements() {
            short[] a = elements;

            if (a == null) {
                elements = a = new short[] { _1, _2 };
            }

            return a;
        }
    }

    /**
     * A {@code ShortTuple} containing exactly three {@code short} elements.
     * <p>
     * Components are the public final fields {@code _1}, {@code _2}, and {@code _3}. In addition to
     * {@link ShortTuple} operations, this type provides element-unpacking
     * {@link #accept(Throwables.ShortTriConsumer)}, {@link #map(Throwables.ShortTriFunction)}, and
     * {@link #filter(Throwables.ShortTriPredicate)} helpers that pass all three values as primitives
     * (distinct from the whole-tuple methods on the base tuple type).
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.ShortTuple3 triple = ShortTuple.of((short)2, (short)3, (short)5);
     * int sum = triple.map((a, b, c) -> a + b + c);   // 10
     * }</pre>
     */
    public static final class ShortTuple3 extends ShortTuple<ShortTuple3> {

        /** The first short value in this tuple. */
        public final short _1;
        /** The second short value in this tuple. */
        public final short _2;
        /** The third short value in this tuple. */
        public final short _3;

        /**
         * Package-private no-argument constructor for internal use only; creates a tuple with all
         * elements set to {@code 0}. Tuples are normally created via the {@code ShortTuple.of(...)} factory methods.
         */
        ShortTuple3() {
            this((short) 0, (short) 0, (short) 0);
        }

        /**
         * Package-private constructor for internal use only. Tuples are normally created via the
         * {@code ShortTuple.of(...)} factory methods.
         *
         * @param _1 the first short value
         * @param _2 the second short value
         * @param _3 the third short value
         */
        ShortTuple3(final short _1, final short _2, final short _3) {
            this._1 = _1;
            this._2 = _2;
            this._3 = _3;
        }

        /**
         * Returns the number of elements in this tuple, which is always 3.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple3 t = ShortTuple.of((short) 1, (short) 2, (short) 3);
         * int n = t.arity();   // returns 3
         *
         * ShortTuple.ShortTuple3 neg = ShortTuple.of((short) -1, (short) -2, (short) -3);
         * int nn = neg.arity();   // returns 3
         *
         * ShortTuple.ShortTuple3 bounds = ShortTuple.of(Short.MIN_VALUE, (short) 0, Short.MAX_VALUE);
         * int bn = bounds.arity();   // returns 3
         *
         * ShortTuple.ShortTuple3 dups = ShortTuple.of((short) 5, (short) 5, (short) 5);
         * int dn = dups.arity();   // returns 3
         * }</pre>
         *
         * @return 3
         */
        @Override
        public int arity() {
            return 3;
        }

        /**
         * Returns the minimum short value in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple3 t = ShortTuple.of((short) 3, (short) 1, (short) 2);
         * short min = t.min();   // returns 1
         *
         * ShortTuple.ShortTuple3 neg = ShortTuple.of((short) -1, (short) -5, (short) -3);
         * short nmin = neg.min();   // returns -5
         *
         * ShortTuple.ShortTuple3 dups = ShortTuple.of((short) 4, (short) 4, (short) 4);
         * short dmin = dups.min();   // returns 4
         *
         * ShortTuple.ShortTuple3 bounds = ShortTuple.of(Short.MIN_VALUE, (short) 0, Short.MAX_VALUE);
         * short bmin = bounds.min();   // returns Short.MIN_VALUE (-32768)
         * }</pre>
         *
         * @return the smallest of the three short values
         */
        @Override
        public short min() {
            return minOf(minOf(_1, _2), _3);
        }

        /**
         * Returns the maximum short value in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple3 t = ShortTuple.of((short) 3, (short) 1, (short) 2);
         * short max = t.max();   // returns 3
         *
         * ShortTuple.ShortTuple3 neg = ShortTuple.of((short) -1, (short) -5, (short) -3);
         * short nmax = neg.max();   // returns -1
         *
         * ShortTuple.ShortTuple3 dups = ShortTuple.of((short) 4, (short) 4, (short) 4);
         * short dmax = dups.max();   // returns 4
         *
         * ShortTuple.ShortTuple3 bounds = ShortTuple.of(Short.MIN_VALUE, (short) 0, Short.MAX_VALUE);
         * short bmax = bounds.max();   // returns Short.MAX_VALUE (32767)
         * }</pre>
         *
         * @return the largest of the three short values
         */
        @Override
        public short max() {
            return maxOf(maxOf(_1, _2), _3);
        }

        /**
         * Returns the sum of all short values in this tuple as an int.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple3 t = ShortTuple.of((short) 1, (short) 2, (short) 3);
         * int sum = t.sum();   // returns 6
         *
         * ShortTuple.ShortTuple3 neg = ShortTuple.of((short) -1, (short) -2, (short) -3);
         * int nsum = neg.sum();   // returns -6
         *
         * ShortTuple.ShortTuple3 mixed = ShortTuple.of((short) -5, (short) 0, (short) 5);
         * int msum = mixed.sum();   // returns 0
         *
         * ShortTuple.ShortTuple3 maxVals = ShortTuple.of(Short.MAX_VALUE, Short.MAX_VALUE, Short.MAX_VALUE);
         * int bsum = maxVals.sum();   // returns 98301 (no int overflow)
         * }</pre>
         *
         * @return the sum of all three short values as an {@code int}
         */
        @Override
        public int sum() {
            return _1 + _2 + _3;
        }

        /**
         * Returns the average of all short values in this tuple as an OptionalDouble.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple3 t = ShortTuple.of((short) 1, (short) 2, (short) 3);
         * t.average();   // returns OptionalDouble.of(2.0)
         *
         * ShortTuple.ShortTuple3 odd = ShortTuple.of((short) 0, (short) 1, (short) 2);
         * odd.average();   // returns OptionalDouble.of(1.0)
         *
         * ShortTuple.ShortTuple3 neg = ShortTuple.of((short) -3, (short) -3, (short) -3);
         * neg.average();   // returns OptionalDouble.of(-3.0)
         *
         * ShortTuple.ShortTuple3 mixed = ShortTuple.of((short) -1, (short) 0, (short) 1);
         * mixed.average();   // returns OptionalDouble.of(0.0)
         * }</pre>
         *
         * @return the average of all three short values as an {@code OptionalDouble}
         */
        @Override
        public OptionalDouble average() {
            return OptionalDouble.of((_1 + _2 + _3) / 3d);
        }

        /**
         * Returns the statistical median of this triple as a {@code double}.
         * <p>
         * With three elements the middle value when sorted is both the lower median and the
         * statistical median; the return type is still {@code double} for API consistency with
         * even-arity tuples.
         * </p>
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of((short) 1, (short) 2, (short) 3).median();   // 2.0
         * ShortTuple.of((short) 3, (short) 1, (short) 2).median();   // 2.0
         * ShortTuple.of((short) -5, (short) -10, (short) 0).median(); // -5.0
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
         * Returns the lower median of this triple: the middle signed value when the three elements
         * are ordered by signed numeric value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * // sorted(1, 2, 3) -> middle = 2
         * ShortTuple.of((short) 1, (short) 2, (short) 3).lowerMedian();   // returns 2
         * ShortTuple.of((short) 3, (short) 1, (short) 2).lowerMedian();   // returns 2
         *
         * // all same
         * ShortTuple.of((short) 5, (short) 5, (short) 5).lowerMedian();   // returns 5
         *
         * // negative and boundary
         * ShortTuple.of((short) -5, (short) -10, (short) 0).lowerMedian();              // returns -5
         * ShortTuple.of(Short.MIN_VALUE, (short) 0, Short.MAX_VALUE).lowerMedian();     // returns 0
         * }</pre>
         *
         * @return the middle short value when the three elements are sorted
         * @see #median()
         */
        @Override
        public short lowerMedian() {
            return (short) Math.max(Math.min(_1, _2), Math.min(Math.max(_1, _2), _3));
        }

        /**
         * Returns a new ShortTuple.ShortTuple3 with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple3 t = ShortTuple.of((short) 1, (short) 2, (short) 3);
         * ShortTuple.ShortTuple3 rev = t.reversed();
         * // rev._1 == 3, rev._2 == 2, rev._3 == 1
         *
         * ShortTuple.ShortTuple3 neg = ShortTuple.of((short) -1, (short) -2, (short) -3);
         * ShortTuple.ShortTuple3 nrev = neg.reversed();
         * // nrev._1 == -3, nrev._2 == -2, nrev._3 == -1
         *
         * ShortTuple.ShortTuple3 dups = ShortTuple.of((short) 5, (short) 5, (short) 5);
         * ShortTuple.ShortTuple3 drev = dups.reversed();
         * // drev._1 == 5, drev._2 == 5, drev._3 == 5
         *
         * ShortTuple.ShortTuple3 bounds = ShortTuple.of(Short.MIN_VALUE, (short) 0, Short.MAX_VALUE);
         * ShortTuple.ShortTuple3 brev = bounds.reversed();
         * // brev._1 == Short.MAX_VALUE, brev._2 == 0, brev._3 == Short.MIN_VALUE
         * }</pre>
         *
         * @return a new ShortTuple.ShortTuple3 with the elements in reverse order
         */
        @Override
        public ShortTuple3 reversed() {
            return new ShortTuple3(_3, _2, _1);
        }

        /**
         * Checks if this tuple contains the specified short value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple3 t = ShortTuple.of((short) 1, (short) 2, (short) 3);
         * boolean hasTwo   = t.contains((short) 2);   // returns true
         * boolean hasFour  = t.contains((short) 4);   // returns false
         *
         * ShortTuple.ShortTuple3 neg = ShortTuple.of((short) -5, (short) -3, (short) -1);
         * boolean hasNeg   = neg.contains((short) -3);   // returns true
         * boolean hasZero  = neg.contains((short) 0);    // returns false
         *
         * ShortTuple.ShortTuple3 bounds = ShortTuple.of(Short.MIN_VALUE, (short) 0, Short.MAX_VALUE);
         * boolean hasMax   = bounds.contains(Short.MAX_VALUE);   // returns true
         * }</pre>
         *
         * @param value the short value to search for
         * @return {@code true} if the value is found in this tuple, {@code false} otherwise
         */
        @Override
        public boolean contains(final short value) {
            return _1 == value || _2 == value || _3 == value;
        }

        /**
         * Performs the given action for each element in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple3 t = ShortTuple.of((short) 1, (short) 2, (short) 3);
         * // Print each element
         * t.forEach(v -> System.out.println(v));  // Prints: 1 then 2 then 3
         *
         * // Accumulate sum externally
         * int[] total = {0};
         * t.forEach(v -> total[0] += v);
         * // total[0] == 6
         *
         * ShortTuple.ShortTuple3 neg = ShortTuple.of((short) -1, (short) -2, (short) -3);
         * int[] nTotal = {0};
         * neg.forEach(v -> nTotal[0] += v);
         * // nTotal[0] == -6
         *
         * ShortTuple.ShortTuple3 bounds = ShortTuple.of(Short.MIN_VALUE, (short) 0, Short.MAX_VALUE);
         * int[] count = {0};
         * bounds.forEach(v -> count[0]++);  // count[0] == 3
         * }</pre>
         *
         * @param <E> the type of exception that may be thrown by the action
         * @param action the action to be performed for each element, must not be {@code null}
         * @throws IllegalArgumentException if {@code action} is {@code null}
         * @throws E if {@code action} throws while processing an element of this tuple
         */
        @Override
        public <E extends Exception> void forEach(final Throwables.ShortConsumer<E> action) throws IllegalArgumentException, E {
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
         * {@link #forEach(Throwables.ShortConsumer)} (one call per element).
         * </p>
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple3 triple = ShortTuple.of((short) 2, (short) 3, (short) 5);
         * triple.accept((a, b, c) -> System.out.println(a + " + " + b + " + " + c + " = " + (a + b + c)));
         * // Prints: 2 + 3 + 5 = 10
         *
         * int[] product = {1};
         * triple.accept((a, b, c) -> product[0] = a * b * c);
         * // product[0] == 30
         *
         * ShortTuple.ShortTuple3 neg = ShortTuple.of((short) -1, (short) -2, (short) -3);
         * int[] sum = {0};
         * neg.accept((a, b, c) -> sum[0] = a + b + c);
         * // sum[0] == -6
         *
         * ShortTuple.ShortTuple3 bounds = ShortTuple.of(Short.MIN_VALUE, (short) 0, Short.MAX_VALUE);
         * int[] count = {0};
         * bounds.accept((a, b, c) -> { count[0] = (a < 0) ? 1 : 0; count[0] += (b == 0) ? 1 : 0; count[0] += (c > 0) ? 1 : 0; });
         * // count[0] == 3 (all three conditions true)
         * }</pre>
         *
         * @param <E> the type of exception that may be thrown by the action
         * @param action the tri-consumer to apply to all three elements, must not be {@code null}
         * @throws IllegalArgumentException if {@code action} is {@code null}
         * @throws E if {@code action} throws when invoked with this tuple's elements
         * @see #forEach(Throwables.ShortConsumer)
         * @see #map(Throwables.ShortTriFunction)
         * @see #accept(Throwables.Consumer)
         */
        public <E extends Exception> void accept(final Throwables.ShortTriConsumer<E> action) throws IllegalArgumentException, E {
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
         * ShortTuple.ShortTuple3 triple = ShortTuple.of((short) 2, (short) 3, (short) 5);
         * int product = triple.map((a, b, c) -> a * b * c);   // returns 30
         *
         * String desc = triple.map((a, b, c) -> a + ", " + b + ", " + c);   // returns "2, 3, 5"
         *
         * ShortTuple.ShortTuple3 neg = ShortTuple.of((short) -1, (short) -2, (short) -3);
         * int negSum = neg.map((a, b, c) -> a + b + c);   // returns -6
         *
         * // Mapper returning null is allowed (@MayReturnNull)
         * Object nullResult = triple.map((a, b, c) -> null);   // returns null
         * }</pre>
         *
         * @param <U> the type of the result value
         * @param <E> the type of exception that may be thrown by the mapper
         * @param mapper the tri-function to apply to all three elements, must not be {@code null}
         * @return the result of applying the tri-function to all three elements (may be {@code null})
         * @throws IllegalArgumentException if {@code mapper} is {@code null}
         * @throws E if {@code mapper} throws when applied to this tuple's elements
         * @see #accept(Throwables.ShortTriConsumer)
         * @see #filter(Throwables.ShortTriPredicate)
         * @see #map(Throwables.Function)
         */
        @MayReturnNull
        public <U, E extends Exception> U map(final Throwables.ShortTriFunction<? extends U, E> mapper) throws IllegalArgumentException, E {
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
         * ShortTuple.ShortTuple3 triple = ShortTuple.of((short) 2, (short) 3, (short) 5);
         * Optional<ShortTuple.ShortTuple3> result = triple.filter((a, b, c) -> a < b && b < c);
         * // result.isPresent() == true (since 2 < 3 < 5)
         *
         * Optional<ShortTuple.ShortTuple3> empty = triple.filter((a, b, c) -> a + b + c > 20);
         * // empty.isPresent() == false (since 2 + 3 + 5 = 10 is not > 20)
         *
         * ShortTuple.ShortTuple3 neg = ShortTuple.of((short) -3, (short) -2, (short) -1);
         * Optional<ShortTuple.ShortTuple3> negResult = neg.filter((a, b, c) -> a < 0);
         * // negResult.isPresent() == true (a == -3 < 0)
         *
         * ShortTuple.ShortTuple3 dups = ShortTuple.of((short) 5, (short) 5, (short) 5);
         * Optional<ShortTuple.ShortTuple3> dupsEmpty = dups.filter((a, b, c) -> a != b);
         * // dupsEmpty.isPresent() == false (all equal)
         * }</pre>
         *
         * @param <E> the type of exception that may be thrown by the predicate
         * @param predicate the tri-predicate to test all three elements, must not be {@code null}
         * @return an Optional containing this tuple if the predicate returns {@code true}, empty Optional otherwise
         * @throws IllegalArgumentException if {@code predicate} is {@code null}
         * @throws E if {@code predicate} throws when testing this tuple's elements
         * @see #accept(Throwables.ShortTriConsumer)
         * @see #map(Throwables.ShortTriFunction)
         * @see #filter(Throwables.Predicate)
         */
        public <E extends Exception> Optional<ShortTuple3> filter(final Throwables.ShortTriPredicate<E> predicate) throws IllegalArgumentException, E {
            N.checkArgNotNull(predicate, cs.predicate);

            return predicate.test(_1, _2, _3) ? Optional.of(this) : Optional.empty();
        }

        /**
         * Returns a hash code value for this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple3 t = ShortTuple.of((short) 1, (short) 2, (short) 3);
         * int h = t.hashCode();   // returns (31 * (31 * 1 + 2)) + 3 == 1026
         *
         * ShortTuple.ShortTuple3 same = ShortTuple.of((short) 1, (short) 2, (short) 3);
         * // t.hashCode() == same.hashCode()  -> true
         *
         * ShortTuple.ShortTuple3 diff = ShortTuple.of((short) 3, (short) 2, (short) 1);
         * // t.hashCode() != diff.hashCode()  -> likely true (order matters)
         *
         * ShortTuple.ShortTuple3 neg = ShortTuple.of((short) -1, (short) -2, (short) -3);
         * int nh = neg.hashCode();   // returns (31 * (31 * (-1) + (-2))) + (-3) == -1026
         * }</pre>
         *
         * @return a hash code value calculated from all three elements
         */
        @Override
        public int hashCode() {
            return (31 * (31 * _1 + _2)) + _3;
        }

        /**
         * Compares this tuple to the specified object for equality.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple3 a = ShortTuple.of((short) 1, (short) 2, (short) 3);
         * ShortTuple.ShortTuple3 b = ShortTuple.of((short) 1, (short) 2, (short) 3);
         * boolean eq = a.equals(b);   // returns true
         *
         * ShortTuple.ShortTuple3 c = ShortTuple.of((short) 3, (short) 2, (short) 1);
         * boolean neq = a.equals(c);   // returns false (order matters)
         *
         * boolean selfEq = a.equals(a);   // returns true (same reference)
         *
         * boolean nullEq = a.equals(null);   // returns false
         * }</pre>
         *
         * @param obj the object to be compared for equality with this tuple
         * @return {@code true} if the specified object is a ShortTuple.ShortTuple3 with the same elements in the same order, {@code false} otherwise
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
         * Returns a string representation of this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple3 t = ShortTuple.of((short) 1, (short) 2, (short) 3);
         * String s = t.toString();   // returns "(1, 2, 3)"
         *
         * ShortTuple.ShortTuple3 neg = ShortTuple.of((short) -1, (short) -2, (short) -3);
         * String ns = neg.toString();   // returns "(-1, -2, -3)"
         *
         * ShortTuple.ShortTuple3 zero = ShortTuple.of((short) 0, (short) 0, (short) 0);
         * String zs = zero.toString();   // returns "(0, 0, 0)"
         *
         * ShortTuple.ShortTuple3 bounds = ShortTuple.of(Short.MIN_VALUE, (short) 0, Short.MAX_VALUE);
         * String bs = bounds.toString();   // returns "(-32768, 0, 32767)"
         * }</pre>
         *
         * @return a string representation in the format "(element1, element2, element3)"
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
         * Returns the internal array of short elements.
         * The array is lazily initialized on first access.
         * <p><b>&#9888;&#65039; Warning:</b> The returned array is the internal representation of this tuple.
         * Modifying the returned array will compromise the immutability of this tuple.
         * Use {@link #toArray()} instead if you need an array that can be safely modified.
         * </p>
         *
         * @return the internal array of short elements
         */
        @Override
        short[] elements() {
            short[] a = elements;

            if (a == null) {
                elements = a = new short[] { _1, _2, _3 };
            }

            return a;
        }
    }

    /**
     * A {@code ShortTuple} containing exactly four {@code short} elements.
     * <p>
     * Components are public final fields {@code _1}…{@code _4}. Unlike arity 2–3, this type does not
     * add element-unpacking {@code accept}/{@code map}/{@code filter} overloads; use
     * {@link #forEach(Throwables.ShortConsumer)}, {@link #stream()}, or the inherited whole-tuple helpers on
     * {@link ShortTuple}.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.ShortTuple4 quad = ShortTuple.of((short)1, (short)2, (short)3, (short)4);
     * quad.average();   // returns OptionalDouble.of(2.5)
     * }</pre>
     */
    public static final class ShortTuple4 extends ShortTuple<ShortTuple4> {

        /** The first short value in this tuple. */
        public final short _1;
        /** The second short value in this tuple. */
        public final short _2;
        /** The third short value in this tuple. */
        public final short _3;
        /** The fourth short value in this tuple. */
        public final short _4;

        /**
         * Package-private no-argument constructor for internal use only; creates a tuple with all
         * elements set to {@code 0}. Tuples are normally created via the {@code ShortTuple.of(...)} factory methods.
         */
        ShortTuple4() {
            this((short) 0, (short) 0, (short) 0, (short) 0);
        }

        /**
         * Package-private constructor for internal use only. Tuples are normally created via the
         * {@code ShortTuple.of(...)} factory methods.
         *
         * @param _1 the first short value
         * @param _2 the second short value
         * @param _3 the third short value
         * @param _4 the fourth short value
         */
        ShortTuple4(final short _1, final short _2, final short _3, final short _4) {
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
         * ShortTuple.ShortTuple4 t = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4);
         * t.arity(); // returns 4
         *
         * ShortTuple.ShortTuple4 t2 = ShortTuple.of((short) -1, (short) 0, (short) 5, (short) 10);
         * t2.arity(); // returns 4
         * }</pre>
         *
         * @return 4
         */
        @Override
        public int arity() {
            return 4;
        }

        /**
         * Returns the minimum short value in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple4 t = ShortTuple.of((short) 3, (short) 1, (short) 4, (short) 2);
         * t.min(); // returns (short) 1
         *
         * ShortTuple.ShortTuple4 t2 = ShortTuple.of(Short.MIN_VALUE, (short) -1, (short) 0, Short.MAX_VALUE);
         * t2.min(); // returns Short.MIN_VALUE (-32768)
         *
         * ShortTuple.ShortTuple4 t3 = ShortTuple.of((short) 5, (short) 5, (short) 5, (short) 5);
         * t3.min(); // returns (short) 5  (all duplicates)
         * }</pre>
         *
         * @return the smallest of the four short values
         */
        @Override
        public short min() {
            return minOf(minOf(_1, _2), minOf(_3, _4));
        }

        /**
         * Returns the maximum short value in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple4 t = ShortTuple.of((short) 3, (short) 1, (short) 4, (short) 2);
         * t.max(); // returns (short) 4
         *
         * ShortTuple.ShortTuple4 t2 = ShortTuple.of(Short.MIN_VALUE, (short) -1, (short) 0, Short.MAX_VALUE);
         * t2.max(); // returns Short.MAX_VALUE (32767)
         *
         * ShortTuple.ShortTuple4 t3 = ShortTuple.of((short) -5, (short) -5, (short) -5, (short) -5);
         * t3.max(); // returns (short) -5  (all duplicates)
         * }</pre>
         *
         * @return the largest of the four short values
         */
        @Override
        public short max() {
            return maxOf(maxOf(_1, _2), maxOf(_3, _4));
        }

        /**
         * Returns the sum of all short values in this tuple as an int.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple4 t = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4);
         * t.sum(); // returns 10
         *
         * ShortTuple.ShortTuple4 t2 = ShortTuple.of((short) -1, (short) -2, (short) -3, (short) -4);
         * t2.sum(); // returns -10
         *
         * ShortTuple.ShortTuple4 t3 = ShortTuple.of(Short.MIN_VALUE, (short) -1, (short) 0, Short.MAX_VALUE);
         * t3.sum(); // returns -2  (int arithmetic; no overflow with 4 elements)
         *
         * ShortTuple.ShortTuple4 t4 = ShortTuple.of((short) 0, (short) 0, (short) 0, (short) 0);
         * t4.sum(); // returns 0
         * }</pre>
         *
         * @return the sum of all four short values as an {@code int}
         */
        @Override
        public int sum() {
            return _1 + _2 + _3 + _4;
        }

        /**
         * Returns the average of all short values in this tuple as an OptionalDouble.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple4 t = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4);
         * t.average(); // returns OptionalDouble.of(2.5)
         *
         * ShortTuple.ShortTuple4 t2 = ShortTuple.of((short) -1, (short) -2, (short) -3, (short) -4);
         * t2.average(); // returns OptionalDouble.of(-2.5)
         *
         * ShortTuple.ShortTuple4 t3 = ShortTuple.of((short) 0, (short) 0, (short) 0, (short) 0);
         * t3.average(); // returns OptionalDouble.of(0.0)
         *
         * ShortTuple.ShortTuple4 t4 = ShortTuple.of(Short.MIN_VALUE, (short) -1, (short) 0, Short.MAX_VALUE);
         * t4.average(); // returns OptionalDouble.of(-0.5)
         * }</pre>
         *
         * @return the average of all four short values as an {@code OptionalDouble}
         */
        @Override
        public OptionalDouble average() {
            return OptionalDouble.of((_1 + _2 + _3 + _4) / 4d);
        }

        /**
         * Returns the statistical median of this 4-element tuple as a {@code double}:
         * the arithmetic mean of the two middle signed values when sorted.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4).median();   // 2.5
         * ShortTuple.of((short) 4, (short) 1, (short) 3, (short) 2).median();   // 2.5
         * }</pre>
         *
         * @return the mean of the two middle short values when sorted, as a {@code double}
         * @see #lowerMedian()
         */
        @Override
        public double median() {
            // 4-element sorting-network selection: pairwise order (_1, _2) and (_3, _4);
            // the two middle values are max(lo1, lo2) and min(hi1, hi2).
            final short lo1 = minOf(_1, _2);
            final short hi1 = maxOf(_1, _2);
            final short lo2 = minOf(_3, _4);
            final short hi2 = maxOf(_3, _4);

            return (maxOf(lo1, lo2) + minOf(hi1, hi2)) / 2d;
        }

        /**
         * Returns the lower median of this 4-element tuple: the lower of the two middle signed values when sorted.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4).lowerMedian();   // (short) 2
         * ShortTuple.of((short) 4, (short) 1, (short) 3, (short) 2).lowerMedian();   // (short) 2
         * }</pre>
         *
         * @return the lower-middle short value when the four elements are sorted
         * @see #median()
         */
        @Override
        public short lowerMedian() {
            // 4-element sorting-network selection: pairwise order (_1, _2) and (_3, _4);
            // the lower middle value is min(max(lo1, lo2), min(hi1, hi2)).
            final short lo1 = minOf(_1, _2);
            final short hi1 = maxOf(_1, _2);
            final short lo2 = minOf(_3, _4);
            final short hi2 = maxOf(_3, _4);

            return minOf(maxOf(lo1, lo2), minOf(hi1, hi2));
        }

        /**
         * Returns a new ShortTuple.ShortTuple4 with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple4 t = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4);
         * t.reversed(); // returns ShortTuple4 with toString() "(4, 3, 2, 1)"
         *
         * ShortTuple.ShortTuple4 t2 = ShortTuple.of((short) -1, (short) 0, Short.MIN_VALUE, Short.MAX_VALUE);
         * ShortTuple.ShortTuple4 r2 = t2.reversed();
         * // r2._1 == Short.MAX_VALUE, r2._2 == Short.MIN_VALUE, r2._3 == (short) 0, r2._4 == (short) -1
         *
         * ShortTuple.ShortTuple4 t3 = ShortTuple.of((short) 5, (short) 5, (short) 5, (short) 5);
         * t3.reversed(); // returns ShortTuple4 equal to original (all duplicates)
         * }</pre>
         *
         * @return a new ShortTuple.ShortTuple4 with the elements in reverse order
         */
        @Override
        public ShortTuple4 reversed() {
            return new ShortTuple4(_4, _3, _2, _1);
        }

        /**
         * Checks if this tuple contains the specified short value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple4 t = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4);
         * t.contains((short) 1); // returns true
         * t.contains((short) 4); // returns true
         * t.contains((short) 5); // returns false
         * t.contains((short) 0); // returns false
         *
         * ShortTuple.ShortTuple4 t2 = ShortTuple.of(Short.MIN_VALUE, (short) -1, (short) 0, Short.MAX_VALUE);
         * t2.contains(Short.MIN_VALUE); // returns true
         * t2.contains((short) 1);       // returns false
         * }</pre>
         *
         * @param value the short value to search for
         * @return {@code true} if the value is found in this tuple, {@code false} otherwise
         */
        @Override
        public boolean contains(final short value) {
            return _1 == value || _2 == value || _3 == value || _4 == value;
        }

        /**
         * Performs the given action for each element in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple4 t = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4);
         * java.util.List<Short> list = new java.util.ArrayList<>();
         * t.forEach(v -> list.add(v)); // list becomes [1, 2, 3, 4] in order
         *
         * ShortTuple.ShortTuple4 t2 = ShortTuple.of((short) -1, (short) 0, (short) 1, (short) 2);
         * int[] sum = {0};
         * t2.forEach(v -> sum[0] += v); // sum[0] becomes 2
         *
         * // t.forEach(null); // throws IllegalArgumentException
         * }</pre>
         *
         * @param <E> the type of exception that may be thrown by the action
         * @param action the action to be performed for each element, must not be {@code null}
         * @throws IllegalArgumentException if {@code action} is {@code null}
         * @throws E if {@code action} throws while processing an element of this tuple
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
         * Returns a hash code value for this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple4 t1 = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4);
         * ShortTuple.ShortTuple4 t2 = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4);
         * boolean same = t1.hashCode() == t2.hashCode(); // true
         *
         * }</pre>
         *
         * @return a hash code value calculated from all four elements
         */
        @Override
        public int hashCode() {
            return (31 * (31 * (31 * _1 + _2) + _3)) + _4;
        }

        /**
         * Compares this tuple to the specified object for equality.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple4 t1 = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4);
         * ShortTuple.ShortTuple4 t2 = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4);
         * t1.equals(t2); // returns true
         *
         * ShortTuple.ShortTuple4 t3 = ShortTuple.of((short) 4, (short) 3, (short) 2, (short) 1);
         * t1.equals(t3); // returns false (different order)
         *
         * t1.equals(null);   // returns false
         * t1.equals("text"); // returns false (different type)
         * }</pre>
         *
         * @param obj the object to be compared for equality with this tuple
         * @return {@code true} if the specified object is a ShortTuple.ShortTuple4 with the same elements in the same order, {@code false} otherwise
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
         * Returns a string representation of this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple4 t = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4);
         * t.toString(); // returns "(1, 2, 3, 4)"
         *
         * ShortTuple.ShortTuple4 t2 = ShortTuple.of((short) -1, (short) 0, (short) -100, (short) 100);
         * t2.toString(); // returns "(-1, 0, -100, 100)"
         * }</pre>
         *
         * @return a string representation in the format "(element1, element2, element3, element4)"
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
         * Returns the internal array of short elements.
         * The array is lazily initialized on first access.
         * <p><b>&#9888;&#65039; Warning:</b> The returned array is the internal representation of this tuple.
         * Modifying the returned array will compromise the immutability of this tuple.
         * Use {@link #toArray()} instead if you need an array that can be safely modified.
         * </p>
         *
         * @return the internal array of short elements
         */
        @Override
        short[] elements() {
            short[] a = elements;

            if (a == null) {
                elements = a = new short[] { _1, _2, _3, _4 };
            }

            return a;
        }
    }

    /**
     * A {@code ShortTuple} containing exactly five {@code short} elements.
     * <p>
     * Provides direct access to elements through public final fields {@code _1} through {@code _5}.
     * Unlike arity 2–3, this type does not add element-unpacking {@code accept}/{@code map}/{@code filter}
     * overloads; use {@link #forEach(Throwables.ShortConsumer)}, {@link #stream()}, or the inherited whole-tuple helpers on
     * {@link ShortTuple}.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.ShortTuple5 tuple = ShortTuple.of((short)1, (short)2, (short)3, (short)4, (short)5);
     * short median = tuple.lowerMedian();   // 3
     * }</pre>
     */
    public static final class ShortTuple5 extends ShortTuple<ShortTuple5> {

        /** The first short value in this tuple. */
        public final short _1;
        /** The second short value in this tuple. */
        public final short _2;
        /** The third short value in this tuple. */
        public final short _3;
        /** The fourth short value in this tuple. */
        public final short _4;
        /** The fifth short value in this tuple. */
        public final short _5;

        /**
         * Package-private no-argument constructor for internal use only; creates a tuple with all
         * elements set to {@code 0}. Tuples are normally created via the {@code ShortTuple.of(...)} factory methods.
         */
        ShortTuple5() {
            this((short) 0, (short) 0, (short) 0, (short) 0, (short) 0);
        }

        /**
         * Package-private constructor for internal use only. Tuples are normally created via the
         * {@code ShortTuple.of(...)} factory methods.
         *
         * @param _1 the first short value
         * @param _2 the second short value
         * @param _3 the third short value
         * @param _4 the fourth short value
         * @param _5 the fifth short value
         */
        ShortTuple5(final short _1, final short _2, final short _3, final short _4, final short _5) {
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
         * ShortTuple.ShortTuple5 t = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5);
         * t.arity(); // returns 5
         *
         * ShortTuple.ShortTuple5 t2 = ShortTuple.of(Short.MIN_VALUE, (short) -1, (short) 0, (short) 1, Short.MAX_VALUE);
         * t2.arity(); // returns 5
         * }</pre>
         *
         * @return 5
         */
        @Override
        public int arity() {
            return 5;
        }

        /**
         * Returns the minimum short value in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple5 t = ShortTuple.of((short) 3, (short) 1, (short) 4, (short) 2, (short) 5);
         * t.min(); // returns (short) 1
         *
         * ShortTuple.ShortTuple5 t2 = ShortTuple.of(Short.MIN_VALUE, (short) -1, (short) 0, (short) 1, Short.MAX_VALUE);
         * t2.min(); // returns Short.MIN_VALUE (-32768)
         *
         * ShortTuple.ShortTuple5 t3 = ShortTuple.of((short) 7, (short) 7, (short) 7, (short) 7, (short) 7);
         * t3.min(); // returns (short) 7  (all duplicates)
         * }</pre>
         *
         * @return the smallest of the five short values
         */
        @Override
        public short min() {
            return minOf(minOf(minOf(_1, _2), minOf(_3, _4)), _5);
        }

        /**
         * Returns the maximum short value in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple5 t = ShortTuple.of((short) 3, (short) 1, (short) 4, (short) 2, (short) 5);
         * t.max(); // returns (short) 5
         *
         * ShortTuple.ShortTuple5 t2 = ShortTuple.of(Short.MIN_VALUE, (short) -1, (short) 0, (short) 1, Short.MAX_VALUE);
         * t2.max(); // returns Short.MAX_VALUE (32767)
         *
         * ShortTuple.ShortTuple5 t3 = ShortTuple.of((short) -3, (short) -3, (short) -3, (short) -3, (short) -3);
         * t3.max(); // returns (short) -3  (all duplicates)
         * }</pre>
         *
         * @return the largest of the five short values
         */
        @Override
        public short max() {
            return maxOf(maxOf(maxOf(_1, _2), maxOf(_3, _4)), _5);
        }

        /**
         * Returns the sum of all short values in this tuple as an int.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple5 t = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5);
         * t.sum(); // returns 15
         *
         * ShortTuple.ShortTuple5 t2 = ShortTuple.of((short) -1, (short) -2, (short) -3, (short) -4, (short) -5);
         * t2.sum(); // returns -15
         *
         * ShortTuple.ShortTuple5 t3 = ShortTuple.of((short) 0, (short) 0, (short) 0, (short) 0, (short) 0);
         * t3.sum(); // returns 0
         *
         * ShortTuple.ShortTuple5 t4 = ShortTuple.of((short) -5, (short) -3, (short) -1, (short) 1, (short) 3);
         * t4.sum(); // returns -5
         * }</pre>
         *
         * @return the sum of all five short values as an {@code int}
         */
        @Override
        public int sum() {
            return _1 + _2 + _3 + _4 + _5;
        }

        /**
         * Returns the average of all short values in this tuple as an OptionalDouble.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple5 t = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5);
         * t.average(); // returns OptionalDouble.of(3.0)
         *
         * ShortTuple.ShortTuple5 t2 = ShortTuple.of((short) -5, (short) -3, (short) -1, (short) 1, (short) 3);
         * t2.average(); // returns OptionalDouble.of(-1.0)
         *
         * ShortTuple.ShortTuple5 t3 = ShortTuple.of((short) 0, (short) 0, (short) 0, (short) 0, (short) 0);
         * t3.average(); // returns OptionalDouble.of(0.0)
         *
         * ShortTuple.ShortTuple5 t4 = ShortTuple.of((short) -2, (short) -1, (short) 0, (short) 1, (short) 2);
         * t4.average(); // returns OptionalDouble.of(0.0)
         * }</pre>
         *
         * @return the average of all five short values as an {@code OptionalDouble}
         */
        @Override
        public OptionalDouble average() {
            return OptionalDouble.of((_1 + _2 + _3 + _4 + _5) / 5d);
        }

        /**
         * Returns the statistical median of this 5-element tuple as a {@code double}:
         * the middle signed value when the five elements are sorted.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5).median();   // 3.0
         * ShortTuple.of((short) 5, (short) 1, (short) 4, (short) 2, (short) 3).median();   // 3.0
         * }</pre>
         *
         * @return the middle short value when sorted, as a {@code double}
         * @see #lowerMedian()
         */
        @Override
        public double median() {
            return lowerMedian();
        }

        /**
         * Returns the lower median of this 5-element tuple: the middle signed value when the five
         * elements are ordered by signed numeric value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5).lowerMedian();   // (short) 3
         * ShortTuple.of((short) 5, (short) 1, (short) 4, (short) 2, (short) 3).lowerMedian();   // (short) 3
         * }</pre>
         *
         * @return the middle short value when the five elements are sorted
         * @see #median()
         */
        @Override
        public short lowerMedian() {
            // Optimal 6-comparison register selection network for median of 5:
            // order (_1, _2) -> (a, b) and (_3, _4) -> (c, d), drop min(a, c) (which is <= at least 3 elements),
            // pair its partner with _5 -> (e, f), then select the 2nd smallest of the remaining two ordered pairs.
            final short a, b, c, d;
            if (_1 <= _2) {
                a = _1;
                b = _2;
            } else {
                a = _2;
                b = _1;
            }
            if (_3 <= _4) {
                c = _3;
                d = _4;
            } else {
                c = _4;
                d = _3;
            }

            if (a < c) {
                final short e = b <= _5 ? b : _5;
                final short f = b <= _5 ? _5 : b;
                return e < c ? (c < f ? c : f) : (e < d ? e : d);
            } else {
                final short e = d <= _5 ? d : _5;
                final short f = d <= _5 ? _5 : d;
                return e < a ? (a < f ? a : f) : (e < b ? e : b);
            }
        }

        /**
         * Returns a new ShortTuple.ShortTuple5 with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple5 t = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5);
         * t.reversed(); // returns ShortTuple5 with toString() "(5, 4, 3, 2, 1)"
         *
         * ShortTuple.ShortTuple5 t2 = ShortTuple.of((short) -1, (short) 0, (short) 1, (short) 2, (short) 3);
         * t2.reversed(); // returns ShortTuple5 with toString() "(3, 2, 1, 0, -1)"
         *
         * ShortTuple.ShortTuple5 t3 = ShortTuple.of(Short.MIN_VALUE, (short) -1, (short) 0, (short) 1, Short.MAX_VALUE);
         * ShortTuple.ShortTuple5 r3 = t3.reversed();
         * // r3._1 == Short.MAX_VALUE, r3._5 == Short.MIN_VALUE
         * }</pre>
         *
         * @return a new ShortTuple.ShortTuple5 with the elements in reverse order
         */
        @Override
        public ShortTuple5 reversed() {
            return new ShortTuple5(_5, _4, _3, _2, _1);
        }

        /**
         * Checks if this tuple contains the specified short value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple5 t = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5);
         * t.contains((short) 1); // returns true
         * t.contains((short) 5); // returns true
         * t.contains((short) 0); // returns false
         * t.contains((short) 6); // returns false
         *
         * ShortTuple.ShortTuple5 t2 = ShortTuple.of(Short.MIN_VALUE, (short) -1, (short) 0, (short) 1, Short.MAX_VALUE);
         * t2.contains(Short.MIN_VALUE); // returns true
         * t2.contains((short) 2);       // returns false
         * }</pre>
         *
         * @param value the short value to search for
         * @return {@code true} if the value is found in this tuple, {@code false} otherwise
         */
        @Override
        public boolean contains(final short value) {
            return _1 == value || _2 == value || _3 == value || _4 == value || _5 == value;
        }

        /**
         * Performs the given action for each element in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple5 t = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5);
         * java.util.List<Short> list = new java.util.ArrayList<>();
         * t.forEach(v -> list.add(v)); // list becomes [1, 2, 3, 4, 5] in order
         *
         * ShortTuple.ShortTuple5 t2 = ShortTuple.of((short) -2, (short) -1, (short) 0, (short) 1, (short) 2);
         * int[] sum = {0};
         * t2.forEach(v -> sum[0] += v); // sum[0] becomes 0
         *
         * // t.forEach(null); // throws IllegalArgumentException
         * }</pre>
         *
         * @param <E> the type of exception that may be thrown by the action
         * @param action the action to be performed for each element, must not be {@code null}
         * @throws IllegalArgumentException if {@code action} is {@code null}
         * @throws E if {@code action} throws while processing an element of this tuple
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
         * Returns a hash code value for this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple5 t1 = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5);
         * ShortTuple.ShortTuple5 t2 = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5);
         * boolean same = t1.hashCode() == t2.hashCode(); // true
         *
         * }</pre>
         *
         * @return a hash code value calculated from all five elements
         */
        @Override
        public int hashCode() {
            return (31 * (31 * (31 * (31 * _1 + _2) + _3) + _4)) + _5;
        }

        /**
         * Compares this tuple to the specified object for equality.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple5 t1 = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5);
         * ShortTuple.ShortTuple5 t2 = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5);
         * t1.equals(t2); // returns true
         *
         * ShortTuple.ShortTuple5 t3 = ShortTuple.of((short) 5, (short) 4, (short) 3, (short) 2, (short) 1);
         * t1.equals(t3); // returns false (different order)
         *
         * t1.equals(null);   // returns false
         * t1.equals("text"); // returns false (different type)
         * }</pre>
         *
         * @param obj the object to be compared for equality with this tuple
         * @return {@code true} if the specified object is a ShortTuple.ShortTuple5 with the same elements in the same order, {@code false} otherwise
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
         * Returns a string representation of this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple5 t = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5);
         * t.toString(); // returns "(1, 2, 3, 4, 5)"
         *
         * ShortTuple.ShortTuple5 t2 = ShortTuple.of((short) -1, (short) 0, (short) -100, (short) 100, (short) 50);
         * t2.toString(); // returns "(-1, 0, -100, 100, 50)"
         * }</pre>
         *
         * @return a string representation in the format "(element1, element2, element3, element4, element5)"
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
         * Returns the internal array of short elements.
         * The array is lazily initialized on first access.
         * <p><b>&#9888;&#65039; Warning:</b> The returned array is the internal representation of this tuple.
         * Modifying the returned array will compromise the immutability of this tuple.
         * Use {@link #toArray()} instead if you need an array that can be safely modified.
         * </p>
         *
         * @return the internal array of short elements
         */
        @Override
        short[] elements() {
            short[] a = elements;

            if (a == null) {
                elements = a = new short[] { _1, _2, _3, _4, _5 };
            }

            return a;
        }
    }

    /**
     * A {@code ShortTuple} containing exactly six {@code short} elements.
     * <p>
     * Provides direct access to elements through public final fields {@code _1} through {@code _6}.
     * Unlike arity 2–3, this type does not add element-unpacking {@code accept}/{@code map}/{@code filter}
     * overloads; use {@link #forEach(Throwables.ShortConsumer)}, {@link #stream()}, or the inherited whole-tuple helpers on
     * {@link ShortTuple}.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.ShortTuple6 tuple = ShortTuple.of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6);
     * int sum = tuple.sum();   // 21
     * }</pre>
     */
    public static final class ShortTuple6 extends ShortTuple<ShortTuple6> {

        /** The first short value in this tuple. */
        public final short _1;
        /** The second short value in this tuple. */
        public final short _2;
        /** The third short value in this tuple. */
        public final short _3;
        /** The fourth short value in this tuple. */
        public final short _4;
        /** The fifth short value in this tuple. */
        public final short _5;
        /** The sixth short value in this tuple. */
        public final short _6;

        /**
         * Package-private no-argument constructor for internal use only; creates a tuple with all
         * elements set to {@code 0}. Tuples are normally created via the {@code ShortTuple.of(...)} factory methods.
         */
        ShortTuple6() {
            this((short) 0, (short) 0, (short) 0, (short) 0, (short) 0, (short) 0);
        }

        /**
         * Package-private constructor for internal use only. Tuples are normally created via the
         * {@code ShortTuple.of(...)} factory methods.
         *
         * @param _1 the first short value
         * @param _2 the second short value
         * @param _3 the third short value
         * @param _4 the fourth short value
         * @param _5 the fifth short value
         * @param _6 the sixth short value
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
         * Returns the number of elements in this tuple, which is always 6.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple6 t = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6);
         * t.arity(); // returns 6
         *
         * ShortTuple.ShortTuple6 t2 = ShortTuple.of(Short.MIN_VALUE, (short) -1, (short) 0, (short) 1, (short) 2, Short.MAX_VALUE);
         * t2.arity(); // returns 6
         * }</pre>
         *
         * @return 6
         */
        @Override
        public int arity() {
            return 6;
        }

        /**
         * Returns the minimum short value in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple6 t = ShortTuple.of((short) 3, (short) 1, (short) 4, (short) 2, (short) 6, (short) 5);
         * t.min(); // returns (short) 1
         *
         * ShortTuple.ShortTuple6 t2 = ShortTuple.of(Short.MIN_VALUE, (short) -1, (short) 0, (short) 1, (short) 2, Short.MAX_VALUE);
         * t2.min(); // returns Short.MIN_VALUE (-32768)
         *
         * ShortTuple.ShortTuple6 t3 = ShortTuple.of((short) 5, (short) 5, (short) 5, (short) 5, (short) 5, (short) 5);
         * t3.min(); // returns (short) 5  (all duplicates)
         * }</pre>
         *
         * @return the smallest of the six short values
         */
        @Override
        public short min() {
            return minOf(minOf(minOf(_1, _2), minOf(_3, _4)), minOf(_5, _6));
        }

        /**
         * Returns the maximum short value in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple6 t = ShortTuple.of((short) 3, (short) 1, (short) 4, (short) 2, (short) 6, (short) 5);
         * t.max(); // returns (short) 6
         *
         * ShortTuple.ShortTuple6 t2 = ShortTuple.of(Short.MIN_VALUE, (short) -1, (short) 0, (short) 1, (short) 2, Short.MAX_VALUE);
         * t2.max(); // returns Short.MAX_VALUE (32767)
         *
         * ShortTuple.ShortTuple6 t3 = ShortTuple.of((short) -7, (short) -7, (short) -7, (short) -7, (short) -7, (short) -7);
         * t3.max(); // returns (short) -7  (all duplicates)
         * }</pre>
         *
         * @return the largest of the six short values
         */
        @Override
        public short max() {
            return maxOf(maxOf(maxOf(_1, _2), maxOf(_3, _4)), maxOf(_5, _6));
        }

        /**
         * Returns the sum of all short values in this tuple as an int.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple6 t = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6);
         * t.sum(); // returns 21
         *
         * ShortTuple.ShortTuple6 t2 = ShortTuple.of((short) -1, (short) -2, (short) -3, (short) -4, (short) -5, (short) -6);
         * t2.sum(); // returns -21
         *
         * ShortTuple.ShortTuple6 t3 = ShortTuple.of((short) 0, (short) 0, (short) 0, (short) 0, (short) 0, (short) 0);
         * t3.sum(); // returns 0
         *
         * ShortTuple.ShortTuple6 t4 = ShortTuple.of((short) -3, (short) -2, (short) -1, (short) 1, (short) 2, (short) 3);
         * t4.sum(); // returns 0
         * }</pre>
         *
         * @return the sum of all six short values as an {@code int}
         */
        @Override
        public int sum() {
            return _1 + _2 + _3 + _4 + _5 + _6;
        }

        /**
         * Returns the average of all short values in this tuple as an OptionalDouble.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple6 t = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6);
         * t.average(); // returns OptionalDouble.of(3.5)
         *
         * ShortTuple.ShortTuple6 t2 = ShortTuple.of((short) 0, (short) 0, (short) 0, (short) 0, (short) 0, (short) 0);
         * t2.average(); // returns OptionalDouble.of(0.0)
         *
         * ShortTuple.ShortTuple6 t3 = ShortTuple.of((short) -3, (short) -2, (short) -1, (short) 1, (short) 2, (short) 3);
         * t3.average(); // returns OptionalDouble.of(0.0)
         *
         * ShortTuple.ShortTuple6 t4 = ShortTuple.of((short) -1, (short) -2, (short) -3, (short) -4, (short) -5, (short) -6);
         * t4.average(); // returns OptionalDouble.of(-3.5)
         * }</pre>
         *
         * @return the average of all six short values as an {@code OptionalDouble}
         */
        @Override
        public OptionalDouble average() {
            return OptionalDouble.of((_1 + _2 + _3 + _4 + _5 + _6) / 6d);
        }

        /**
         * Returns the statistical median of this 6-element tuple as a {@code double}:
         * the arithmetic mean of the two middle values when the six elements are sorted.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6).median();   // 3.5
         * ShortTuple.of((short) 6, (short) 1, (short) 4, (short) 2, (short) 5, (short) 3).median();   // 3.5
         * }</pre>
         *
         * @return the statistical median of the six elements as a {@code double}
         * @see #lowerMedian()
         */
        @Override
        public double median() {
            // Register selection network for the two middle ranks (2 and 3) without array allocation.
            short v0 = _1, v1 = _2, v2 = _3, v3 = _4, v4 = _5, v5 = _6;
            short t;
            if (v0 > v1) {
                t = v0;
                v0 = v1;
                v1 = t;
            }
            if (v2 > v3) {
                t = v2;
                v2 = v3;
                v3 = t;
            }
            if (v4 > v5) {
                t = v4;
                v4 = v5;
                v5 = t;
            }
            if (v0 > v2) {
                t = v0;
                v0 = v2;
                v2 = t;
            }
            if (v1 > v4) {
                t = v1;
                v1 = v4;
                v4 = t;
            }
            if (v3 > v5) {
                t = v3;
                v3 = v5;
                v5 = t;
            }
            v1 = maxOf(v0, v1);
            if (v2 > v3) {
                t = v2;
                v2 = v3;
                v3 = t;
            }
            v4 = minOf(v4, v5);
            v2 = maxOf(v1, v2);
            v3 = minOf(v3, v4);
            return (v2 + v3) / 2d;
        }

        /**
         * Returns the lower median of this 6-element tuple: the lower of the two middle values when the six elements are sorted.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6).lowerMedian();   // (short) 3
         * ShortTuple.of((short) 6, (short) 1, (short) 4, (short) 2, (short) 5, (short) 3).lowerMedian();   // (short) 3
         * }</pre>
         *
         * @return the lower-median short value when the six elements are sorted
         * @see #median()
         */
        @Override
        public short lowerMedian() {
            // Register selection network for rank 2 without array allocation.
            short v0 = _1, v1 = _2, v2 = _3, v3 = _4, v4 = _5, v5 = _6;
            short t;
            if (v0 > v1) {
                t = v0;
                v0 = v1;
                v1 = t;
            }
            if (v2 > v3) {
                t = v2;
                v2 = v3;
                v3 = t;
            }
            if (v4 > v5) {
                t = v4;
                v4 = v5;
                v5 = t;
            }
            if (v0 > v2) {
                t = v0;
                v0 = v2;
                v2 = t;
            }
            if (v1 > v4) {
                t = v1;
                v1 = v4;
                v4 = t;
            }
            if (v3 > v5) {
                t = v3;
                v3 = v5;
                v5 = t;
            }
            v1 = maxOf(v0, v1);
            if (v2 > v3) {
                t = v2;
                v2 = v3;
                v3 = t;
            }
            v4 = minOf(v4, v5);
            v2 = maxOf(v1, v2);
            v3 = minOf(v3, v4);
            v2 = minOf(v2, v3);
            return v2;
        }

        /**
         * Returns a new ShortTuple.ShortTuple6 with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple6 t = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6);
         * t.reversed(); // returns ShortTuple6 with toString() "(6, 5, 4, 3, 2, 1)"
         *
         * ShortTuple.ShortTuple6 t2 = ShortTuple.of(Short.MIN_VALUE, (short) -1, (short) 0, (short) 1, (short) 2, Short.MAX_VALUE);
         * ShortTuple.ShortTuple6 r2 = t2.reversed();
         * // r2._1 == Short.MAX_VALUE, r2._6 == Short.MIN_VALUE
         *
         * ShortTuple.ShortTuple6 t3 = ShortTuple.of((short) 5, (short) 5, (short) 5, (short) 5, (short) 5, (short) 5);
         * t3.reversed(); // returns ShortTuple6 equal to original (all duplicates)
         * }</pre>
         *
         * @return a new ShortTuple.ShortTuple6 with the elements in reverse order
         */
        @Override
        public ShortTuple6 reversed() {
            return new ShortTuple6(_6, _5, _4, _3, _2, _1);
        }

        /**
         * Checks if this tuple contains the specified short value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple6 t = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6);
         * t.contains((short) 1); // returns true
         * t.contains((short) 6); // returns true
         * t.contains((short) 0); // returns false
         * t.contains((short) 7); // returns false
         *
         * ShortTuple.ShortTuple6 t2 = ShortTuple.of(Short.MIN_VALUE, (short) -1, (short) 0, (short) 1, (short) 2, Short.MAX_VALUE);
         * t2.contains(Short.MIN_VALUE); // returns true
         * t2.contains((short) 3);       // returns false
         * }</pre>
         *
         * @param value the short value to search for
         * @return {@code true} if the value is found in this tuple, {@code false} otherwise
         */
        @Override
        public boolean contains(final short value) {
            return _1 == value || _2 == value || _3 == value || _4 == value || _5 == value || _6 == value;
        }

        /**
         * Performs the given action for each element in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple6 t = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6);
         * java.util.List<Short> list = new java.util.ArrayList<>();
         * t.forEach(v -> list.add(v)); // list becomes [1, 2, 3, 4, 5, 6] in order
         *
         * ShortTuple.ShortTuple6 t2 = ShortTuple.of((short) -3, (short) -2, (short) -1, (short) 1, (short) 2, (short) 3);
         * int[] sum = {0};
         * t2.forEach(v -> sum[0] += v); // sum[0] becomes 0
         *
         * // t.forEach(null); // throws IllegalArgumentException
         * }</pre>
         *
         * @param <E> the type of exception that may be thrown by the action
         * @param action the action to be performed for each element, must not be {@code null}
         * @throws IllegalArgumentException if {@code action} is {@code null}
         * @throws E if {@code action} throws while processing an element of this tuple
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
         * Returns a hash code value for this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple6 t1 = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6);
         * ShortTuple.ShortTuple6 t2 = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6);
         * boolean same = t1.hashCode() == t2.hashCode(); // true
         *
         * }</pre>
         *
         * @return a hash code value calculated from all six elements
         */
        @Override
        public int hashCode() {
            return (31 * (31 * (31 * (31 * (31 * _1 + _2) + _3) + _4) + _5)) + _6;
        }

        /**
         * Compares this tuple to the specified object for equality.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple6 t1 = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6);
         * ShortTuple.ShortTuple6 t2 = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6);
         * t1.equals(t2); // returns true
         *
         * ShortTuple.ShortTuple6 t3 = ShortTuple.of((short) 6, (short) 5, (short) 4, (short) 3, (short) 2, (short) 1);
         * t1.equals(t3); // returns false (different order)
         *
         * t1.equals(null);   // returns false
         * t1.equals("text"); // returns false (different type)
         * }</pre>
         *
         * @param obj the object to be compared for equality with this tuple
         * @return {@code true} if the specified object is a ShortTuple.ShortTuple6 with the same elements in the same order, {@code false} otherwise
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
         * Returns a string representation of this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple6 t = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6);
         * t.toString(); // returns "(1, 2, 3, 4, 5, 6)"
         *
         * ShortTuple.ShortTuple6 t2 = ShortTuple.of((short) -1, (short) 0, (short) -100, (short) 100, (short) 50, (short) -50);
         * t2.toString(); // returns "(-1, 0, -100, 100, 50, -50)"
         * }</pre>
         *
         * @return a string representation in the format "(element1, element2, element3, element4, element5, element6)"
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
         * Returns the internal array of short elements.
         * The array is lazily initialized on first access.
         * <p><b>&#9888;&#65039; Warning:</b> The returned array is the internal representation of this tuple.
         * Modifying the returned array will compromise the immutability of this tuple.
         * Use {@link #toArray()} instead if you need an array that can be safely modified.
         * </p>
         *
         * @return the internal array of short elements
         */
        @Override
        short[] elements() {
            short[] a = elements;

            if (a == null) {
                elements = a = new short[] { _1, _2, _3, _4, _5, _6 };
            }

            return a;
        }
    }

    /**
     * A {@code ShortTuple} containing exactly seven {@code short} elements.
     * <p>
     * Provides direct access to elements through public final fields {@code _1} through {@code _7}.
     * Unlike arity 2–3, this type does not add element-unpacking {@code accept}/{@code map}/{@code filter}
     * overloads; use {@link #forEach(Throwables.ShortConsumer)}, {@link #stream()}, or the inherited whole-tuple helpers on
     * {@link ShortTuple}.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.ShortTuple7 tuple = ShortTuple.of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7);
     * ShortTuple.ShortTuple7 reversed = tuple.reversed();   // (7, 6, 5, 4, 3, 2, 1)
     * }</pre>
     */
    public static final class ShortTuple7 extends ShortTuple<ShortTuple7> {

        /** The first short value in this tuple. */
        public final short _1;
        /** The second short value in this tuple. */
        public final short _2;
        /** The third short value in this tuple. */
        public final short _3;
        /** The fourth short value in this tuple. */
        public final short _4;
        /** The fifth short value in this tuple. */
        public final short _5;
        /** The sixth short value in this tuple. */
        public final short _6;
        /** The seventh short value in this tuple. */
        public final short _7;

        /**
         * Package-private no-argument constructor for internal use only; creates a tuple with all
         * elements set to {@code 0}. Tuples are normally created via the {@code ShortTuple.of(...)} factory methods.
         */
        ShortTuple7() {
            this((short) 0, (short) 0, (short) 0, (short) 0, (short) 0, (short) 0, (short) 0);
        }

        /**
         * Package-private constructor for internal use only. Tuples are normally created via the
         * {@code ShortTuple.of(...)} factory methods.
         *
         * @param _1 the first short value
         * @param _2 the second short value
         * @param _3 the third short value
         * @param _4 the fourth short value
         * @param _5 the fifth short value
         * @param _6 the sixth short value
         * @param _7 the seventh short value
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
         * Returns the number of elements in this tuple, which is always 7.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple7 t = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7);
         * t.arity(); // returns 7
         *
         * ShortTuple.ShortTuple7 t2 = ShortTuple.of(Short.MIN_VALUE, (short) -1, (short) 0, (short) 1, (short) 2, (short) 3, Short.MAX_VALUE);
         * t2.arity(); // returns 7
         * }</pre>
         *
         * @return 7
         */
        @Override
        public int arity() {
            return 7;
        }

        /**
         * Returns the minimum short value in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple7 t = ShortTuple.of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7);
         * short min = t.min();   // returns 1
         *
         * ShortTuple.ShortTuple7 t2 = ShortTuple.of((short)-5, (short)-3, (short)0, (short)2, (short)4, (short)6, (short)8);
         * short min2 = t2.min();   // returns -5
         *
         * ShortTuple.ShortTuple7 t3 = ShortTuple.of(Short.MIN_VALUE, (short)0, (short)1, (short)2, (short)3, (short)4, (short)5);
         * short min3 = t3.min();   // returns Short.MIN_VALUE
         *
         * ShortTuple.ShortTuple7 t4 = ShortTuple.of((short)7, (short)7, (short)7, (short)7, (short)7, (short)7, (short)7);
         * short min4 = t4.min();   // returns 7 (all equal)
         * }</pre>
         *
         * @return the smallest of the seven short values
         */
        @Override
        public short min() {
            return minOf(minOf(minOf(_1, _2), minOf(_3, _4)), minOf(minOf(_5, _6), _7));
        }

        /**
         * Returns the maximum short value in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple7 t = ShortTuple.of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7);
         * short max = t.max();   // returns 7
         *
         * ShortTuple.ShortTuple7 t2 = ShortTuple.of((short)-5, (short)-3, (short)0, (short)2, (short)4, (short)6, (short)8);
         * short max2 = t2.max();   // returns 8
         *
         * ShortTuple.ShortTuple7 t3 = ShortTuple.of((short)0, (short)1, (short)2, (short)3, (short)4, (short)5, Short.MAX_VALUE);
         * short max3 = t3.max();   // returns Short.MAX_VALUE
         *
         * ShortTuple.ShortTuple7 t4 = ShortTuple.of((short)3, (short)3, (short)3, (short)3, (short)3, (short)3, (short)3);
         * short max4 = t4.max();   // returns 3 (all equal)
         * }</pre>
         *
         * @return the largest of the seven short values
         */
        @Override
        public short max() {
            return maxOf(maxOf(maxOf(_1, _2), maxOf(_3, _4)), maxOf(maxOf(_5, _6), _7));
        }

        /**
         * Returns the sum of all short values in this tuple as an int.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple7 t = ShortTuple.of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7);
         * int sum = t.sum();   // returns 28
         *
         * ShortTuple.ShortTuple7 t2 = ShortTuple.of((short)-3, (short)-2, (short)-1, (short)0, (short)1, (short)2, (short)3);
         * int sum2 = t2.sum();   // returns 0
         *
         * ShortTuple.ShortTuple7 t3 = ShortTuple.of((short)0, (short)0, (short)0, (short)0, (short)0, (short)0, (short)0);
         * int sum3 = t3.sum();   // returns 0
         *
         * ShortTuple.ShortTuple7 t4 = ShortTuple.of(Short.MAX_VALUE, Short.MAX_VALUE, (short)0, (short)0, (short)0, (short)0, (short)0);
         * int sum4 = t4.sum();   // returns 65534 (no overflow since result is int)
         * }</pre>
         *
         * @return the sum of all seven short values as an {@code int}
         */
        @Override
        public int sum() {
            return _1 + _2 + _3 + _4 + _5 + _6 + _7;
        }

        /**
         * Returns the average of all short values in this tuple as an OptionalDouble.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple7 t = ShortTuple.of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7);
         * t.average();   // returns OptionalDouble.of(4.0)
         *
         * ShortTuple.ShortTuple7 t2 = ShortTuple.of((short)-3, (short)-2, (short)-1, (short)0, (short)1, (short)2, (short)3);
         * t2.average();   // returns OptionalDouble.of(0.0)
         *
         * ShortTuple.ShortTuple7 t3 = ShortTuple.of((short)1, (short)1, (short)1, (short)1, (short)1, (short)1, (short)1);
         * t3.average();   // returns OptionalDouble.of(1.0)
         *
         * ShortTuple.ShortTuple7 t4 = ShortTuple.of((short)0, (short)0, (short)0, (short)1, (short)1, (short)1, (short)1);
         * t4.average();   // returns OptionalDouble.of(~0.5714) (4.0 / 7.0)
         * }</pre>
         *
         * @return the average of all seven short values as an {@code OptionalDouble}
         */
        @Override
        public OptionalDouble average() {
            return OptionalDouble.of((_1 + _2 + _3 + _4 + _5 + _6 + _7) / 7d);
        }

        /**
         * Returns the statistical median of this 7-element tuple as a {@code double}:
         * the middle value when the seven elements are sorted.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7).median();   // 4.0
         * ShortTuple.of((short) 7, (short) 1, (short) 5, (short) 2, (short) 6, (short) 3, (short) 4).median();   // 4.0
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
         * ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7).lowerMedian();   // (short) 4
         * ShortTuple.of((short) 7, (short) 1, (short) 5, (short) 2, (short) 6, (short) 3, (short) 4).lowerMedian();   // (short) 4
         * }</pre>
         *
         * @return the lower-median short value when the seven elements are sorted
         * @see #median()
         */
        @Override
        public short lowerMedian() {
            // Register selection network for rank 3 without array allocation.
            short v0 = _1, v1 = _2, v2 = _3, v3 = _4, v4 = _5, v5 = _6, v6 = _7;
            short t;
            if (v1 > v2) {
                t = v1;
                v1 = v2;
                v2 = t;
            }
            if (v3 > v4) {
                t = v3;
                v3 = v4;
                v4 = t;
            }
            if (v5 > v6) {
                t = v5;
                v5 = v6;
                v6 = t;
            }
            if (v0 > v2) {
                t = v0;
                v0 = v2;
                v2 = t;
            }
            if (v3 > v5) {
                t = v3;
                v3 = v5;
                v5 = t;
            }
            if (v4 > v6) {
                t = v4;
                v4 = v6;
                v6 = t;
            }
            if (v0 > v1) {
                t = v0;
                v0 = v1;
                v1 = t;
            }
            if (v4 > v5) {
                t = v4;
                v4 = v5;
                v5 = t;
            }
            v2 = minOf(v2, v6);
            if (v0 > v4) {
                t = v0;
                v0 = v4;
                v4 = t;
            }
            if (v1 > v5) {
                t = v1;
                v1 = v5;
                v5 = t;
            }
            v3 = maxOf(v0, v3);
            v2 = minOf(v2, v5);
            v3 = maxOf(v1, v3);
            v2 = minOf(v2, v4);
            v3 = maxOf(v2, v3);
            return v3;
        }

        /**
         * Returns a new ShortTuple.ShortTuple7 with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple7 t = ShortTuple.of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7);
         * ShortTuple.ShortTuple7 r = t.reversed();   // returns (7, 6, 5, 4, 3, 2, 1)
         *
         * ShortTuple.ShortTuple7 t2 = ShortTuple.of((short)-1, (short)0, (short)1, (short)2, (short)3, (short)4, (short)5);
         * ShortTuple.ShortTuple7 r2 = t2.reversed();   // returns (5, 4, 3, 2, 1, 0, -1)
         *
         * ShortTuple.ShortTuple7 t3 = ShortTuple.of((short)3, (short)3, (short)3, (short)3, (short)3, (short)3, (short)3);
         * ShortTuple.ShortTuple7 r3 = t3.reversed();   // returns (3, 3, 3, 3, 3, 3, 3) (identical, all same)
         *
         * ShortTuple.ShortTuple7 t4 = ShortTuple.of(Short.MIN_VALUE, (short)0, (short)0, (short)0, (short)0, (short)0, Short.MAX_VALUE);
         * ShortTuple.ShortTuple7 r4 = t4.reversed();   // r4._1 == Short.MAX_VALUE, r4._7 == Short.MIN_VALUE
         * }</pre>
         *
         * @return a new ShortTuple.ShortTuple7 with the elements in reverse order
         */
        @Override
        public ShortTuple7 reversed() {
            return new ShortTuple7(_7, _6, _5, _4, _3, _2, _1);
        }

        /**
         * Checks if this tuple contains the specified short value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple7 t = ShortTuple.of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7);
         * boolean b1 = t.contains((short)1);   // returns true (first element)
         * boolean b2 = t.contains((short)7);   // returns true (last element)
         * boolean b3 = t.contains((short)0);   // returns false
         * boolean b4 = t.contains((short)8);   // returns false
         *
         * ShortTuple.ShortTuple7 t2 = ShortTuple.of((short)-1, (short)-2, (short)-3, (short)-4, (short)-5, (short)-6, (short)-7);
         * boolean b5 = t2.contains((short)-7);   // returns true
         * boolean b6 = t2.contains((short)7);    // returns false (wrong sign)
         * }</pre>
         *
         * @param value the short value to search for
         * @return {@code true} if the value is found in this tuple, {@code false} otherwise
         */
        @Override
        public boolean contains(final short value) {
            return _1 == value || _2 == value || _3 == value || _4 == value || _5 == value || _6 == value || _7 == value;
        }

        /**
         * Performs the given action for each element in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple7 t = ShortTuple.of((short)10, (short)20, (short)30, (short)40, (short)50, (short)60, (short)70);
         * int[] sum = {0};
         * t.forEach(v -> sum[0] += v);   // sum[0] == 280 after iteration
         *
         * ShortTuple.ShortTuple7 t2 = ShortTuple.of((short)-1, (short)-2, (short)-3, (short)-4, (short)-5, (short)-6, (short)-7);
         * int[] count = {0};
         * t2.forEach(v -> { if (v < 0) count[0]++; });   // count[0] == 7 (all negative)
         *
         * // t.forEach(null);   // throws IllegalArgumentException
         * }</pre>
         *
         * @param <E> the type of exception that may be thrown by the action
         * @param action the action to be performed for each element, must not be {@code null}
         * @throws IllegalArgumentException if {@code action} is {@code null}
         * @throws E if {@code action} throws while processing an element of this tuple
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
         * Returns a hash code value for this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple7 t1 = ShortTuple.of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7);
         * ShortTuple.ShortTuple7 t2 = ShortTuple.of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7);
         * boolean same = t1.hashCode() == t2.hashCode(); // true
         *
         * ShortTuple.ShortTuple7 t3 = ShortTuple.of((short)7, (short)6, (short)5, (short)4, (short)3, (short)2, (short)1);
         * boolean diff = (t1.hashCode() == t3.hashCode());   // returns false (order matters)
         *
         * ShortTuple.ShortTuple7 t4 = ShortTuple.of((short)0, (short)0, (short)0, (short)0, (short)0, (short)0, (short)0);
         * int h = t4.hashCode();   // returns 0 (all-zero tuple)
         * }</pre>
         *
         * @return a hash code value calculated from all seven elements
         */
        @Override
        public int hashCode() {
            return (31 * (31 * (31 * (31 * (31 * (31 * _1 + _2) + _3) + _4) + _5) + _6)) + _7;
        }

        /**
         * Compares this tuple to the specified object for equality.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple7 t1 = ShortTuple.of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7);
         * ShortTuple.ShortTuple7 t2 = ShortTuple.of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7);
         * boolean eq = t1.equals(t2);   // returns true
         *
         * boolean self = t1.equals(t1);   // returns true (reflexive)
         *
         * ShortTuple.ShortTuple7 t3 = ShortTuple.of((short)7, (short)6, (short)5, (short)4, (short)3, (short)2, (short)1);
         * boolean neq = t1.equals(t3);   // returns false (different order)
         *
         * boolean nullCheck = t1.equals(null);       // returns false
         * boolean typeCheck = t1.equals("string");   // returns false (wrong type)
         * }</pre>
         *
         * @param obj the object to be compared for equality with this tuple
         * @return {@code true} if the specified object is a ShortTuple.ShortTuple7 with the same elements in the same order, {@code false} otherwise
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
         * Returns a string representation of this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple7 t = ShortTuple.of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7);
         * String s = t.toString();   // returns "(1, 2, 3, 4, 5, 6, 7)"
         *
         * ShortTuple.ShortTuple7 t2 = ShortTuple.of((short)-1, (short)-2, (short)-3, (short)-4, (short)-5, (short)-6, (short)-7);
         * String s2 = t2.toString();   // returns "(-1, -2, -3, -4, -5, -6, -7)"
         *
         * ShortTuple.ShortTuple7 t3 = ShortTuple.of((short)0, (short)0, (short)0, (short)0, (short)0, (short)0, (short)0);
         * String s3 = t3.toString();   // returns "(0, 0, 0, 0, 0, 0, 0)"
         * }</pre>
         *
         * @return a string representation in the format "(element1, element2, element3, element4, element5, element6, element7)"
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
         * Returns the internal array of short elements.
         * The array is lazily initialized on first access.
         * <p><b>&#9888;&#65039; Warning:</b> The returned array is the internal representation of this tuple.
         * Modifying the returned array will compromise the immutability of this tuple.
         * Use {@link #toArray()} instead if you need an array that can be safely modified.
         * </p>
         *
         * @return the internal array of short elements
         */
        @Override
        short[] elements() {
            short[] a = elements;

            if (a == null) {
                elements = a = new short[] { _1, _2, _3, _4, _5, _6, _7 };
            }

            return a;
        }
    }

    /**
     * A {@code ShortTuple} containing exactly eight {@code short} elements.
     * <p>
     * Provides direct access to elements through public final fields {@code _1} through {@code _8}.
     * Unlike arity 2–3, this type does not add element-unpacking {@code accept}/{@code map}/{@code filter}
     * overloads; use {@link #forEach(Throwables.ShortConsumer)}, {@link #stream()}, or the inherited whole-tuple helpers on
     * {@link ShortTuple}.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.ShortTuple8 tuple = ShortTuple.of((short)1, (short)2, (short)3, (short)4,
     *                                    (short)5, (short)6, (short)7, (short)8);
     * boolean contains5 = tuple.contains((short)5);   // true
     * }</pre>
     *
     * @deprecated Consider using a custom class with meaningful property names for better code clarity when dealing with 8 or more short values
     */
    @Deprecated
    public static final class ShortTuple8 extends ShortTuple<ShortTuple8> {

        /** The first short value in this tuple. */
        public final short _1;
        /** The second short value in this tuple. */
        public final short _2;
        /** The third short value in this tuple. */
        public final short _3;
        /** The fourth short value in this tuple. */
        public final short _4;
        /** The fifth short value in this tuple. */
        public final short _5;
        /** The sixth short value in this tuple. */
        public final short _6;
        /** The seventh short value in this tuple. */
        public final short _7;
        /** The eighth short value in this tuple. */
        public final short _8;

        /**
         * Package-private no-argument constructor for internal use only; creates a tuple with all
         * elements set to {@code 0}. Tuples are normally created via the {@code ShortTuple.of(...)} factory methods.
         */
        ShortTuple8() {
            this((short) 0, (short) 0, (short) 0, (short) 0, (short) 0, (short) 0, (short) 0, (short) 0);
        }

        /**
         * Package-private constructor for internal use only. Tuples are normally created via the
         * {@code ShortTuple.of(...)} factory methods.
         *
         * @param _1 the first short value
         * @param _2 the second short value
         * @param _3 the third short value
         * @param _4 the fourth short value
         * @param _5 the fifth short value
         * @param _6 the sixth short value
         * @param _7 the seventh short value
         * @param _8 the eighth short value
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
         * Returns the number of elements in this tuple, which is always 8.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple8 t = ShortTuple.of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7, (short)8);
         * int n = t.arity();   // returns 8
         *
         * ShortTuple.ShortTuple8 t2 = ShortTuple.of((short)0, (short)0, (short)0, (short)0, (short)0, (short)0, (short)0, (short)0);
         * int n2 = t2.arity();   // returns 8 (always 8, regardless of values)
         *
         * ShortTuple.ShortTuple8 t3 = ShortTuple.of(Short.MIN_VALUE, Short.MAX_VALUE, (short)0, (short)0, (short)0, (short)0, (short)0, (short)0);
         * int n3 = t3.arity();   // returns 8
         * }</pre>
         *
         * @return 8
         */
        @Override
        public int arity() {
            return 8;
        }

        /**
         * Returns the minimum short value in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple8 t = ShortTuple.of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7, (short)8);
         * short min = t.min();   // returns 1
         *
         * ShortTuple.ShortTuple8 t2 = ShortTuple.of(Short.MIN_VALUE, (short)0, (short)1, (short)2, (short)3, (short)4, (short)5, (short)6);
         * short min2 = t2.min();   // returns Short.MIN_VALUE
         *
         * ShortTuple.ShortTuple8 t3 = ShortTuple.of((short)-8, (short)-6, (short)-4, (short)-2, (short)0, (short)2, (short)4, (short)6);
         * short min3 = t3.min();   // returns -8
         *
         * ShortTuple.ShortTuple8 t4 = ShortTuple.of((short)5, (short)5, (short)5, (short)5, (short)5, (short)5, (short)5, (short)5);
         * short min4 = t4.min();   // returns 5 (all equal)
         * }</pre>
         *
         * @return the smallest of the eight short values
         */
        @Override
        public short min() {
            return minOf(minOf(minOf(_1, _2), minOf(_3, _4)), minOf(minOf(_5, _6), minOf(_7, _8)));
        }

        /**
         * Returns the maximum short value in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple8 t = ShortTuple.of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7, (short)8);
         * short max = t.max();   // returns 8
         *
         * ShortTuple.ShortTuple8 t2 = ShortTuple.of((short)0, (short)1, (short)2, (short)3, (short)4, (short)5, (short)6, Short.MAX_VALUE);
         * short max2 = t2.max();   // returns Short.MAX_VALUE
         *
         * ShortTuple.ShortTuple8 t3 = ShortTuple.of((short)-8, (short)-6, (short)-4, (short)-2, (short)0, (short)2, (short)4, (short)6);
         * short max3 = t3.max();   // returns 6
         *
         * ShortTuple.ShortTuple8 t4 = ShortTuple.of((short)9, (short)9, (short)9, (short)9, (short)9, (short)9, (short)9, (short)9);
         * short max4 = t4.max();   // returns 9 (all equal)
         * }</pre>
         *
         * @return the largest of the eight short values
         */
        @Override
        public short max() {
            return maxOf(maxOf(maxOf(_1, _2), maxOf(_3, _4)), maxOf(maxOf(_5, _6), maxOf(_7, _8)));
        }

        /**
         * Returns the sum of all short values in this tuple as an int.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple8 t = ShortTuple.of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7, (short)8);
         * int sum = t.sum();   // returns 36
         *
         * ShortTuple.ShortTuple8 t2 = ShortTuple.of((short)-4, (short)-3, (short)-2, (short)-1, (short)0, (short)1, (short)2, (short)3);
         * int sum2 = t2.sum();   // returns -4
         *
         * ShortTuple.ShortTuple8 t3 = ShortTuple.of((short)0, (short)0, (short)0, (short)0, (short)0, (short)0, (short)0, (short)0);
         * int sum3 = t3.sum();   // returns 0
         *
         * ShortTuple.ShortTuple8 t4 = ShortTuple.of(Short.MAX_VALUE, Short.MAX_VALUE, (short)0, (short)0, (short)0, (short)0, (short)0, (short)0);
         * int sum4 = t4.sum();   // returns 65534 (no overflow since result is int)
         * }</pre>
         *
         * @return the sum of all eight short values as an {@code int}
         */
        @Override
        public int sum() {
            return _1 + _2 + _3 + _4 + _5 + _6 + _7 + _8;
        }

        /**
         * Returns the average of all short values in this tuple as an OptionalDouble.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple8 t = ShortTuple.of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7, (short)8);
         * t.average();   // returns OptionalDouble.of(4.5)
         *
         * ShortTuple.ShortTuple8 t2 = ShortTuple.of((short)0, (short)0, (short)0, (short)0, (short)0, (short)0, (short)0, (short)0);
         * t2.average();   // returns OptionalDouble.of(0.0)
         *
         * ShortTuple.ShortTuple8 t3 = ShortTuple.of((short)-4, (short)-3, (short)-2, (short)-1, (short)0, (short)1, (short)2, (short)3);
         * t3.average();   // returns OptionalDouble.of(-0.5) (sum=-4, divided by 8)
         *
         * ShortTuple.ShortTuple8 t4 = ShortTuple.of((short)1, (short)1, (short)1, (short)1, (short)1, (short)1, (short)1, (short)1);
         * t4.average();   // returns OptionalDouble.of(1.0)
         * }</pre>
         *
         * @return the average of all eight short values as an {@code OptionalDouble}
         */
        @Override
        public OptionalDouble average() {
            return OptionalDouble.of((_1 + _2 + _3 + _4 + _5 + _6 + _7 + _8) / 8d);
        }

        /**
         * Returns the statistical median of this 8-element tuple as a {@code double}:
         * the arithmetic mean of the two middle values when the eight elements are sorted.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8).median();   // 4.5
         * ShortTuple.of((short) 8, (short) 1, (short) 6, (short) 2, (short) 7, (short) 3, (short) 5, (short) 4).median();   // 4.5
         * }</pre>
         *
         * @return the statistical median of the eight elements as a {@code double}
         * @see #lowerMedian()
         */
        @Override
        public double median() {
            // Register selection network for the two middle ranks (3 and 4) without array allocation.
            short v0 = _1, v1 = _2, v2 = _3, v3 = _4, v4 = _5, v5 = _6, v6 = _7, v7 = _8;
            short t;
            if (v0 > v1) {
                t = v0;
                v0 = v1;
                v1 = t;
            }
            if (v2 > v3) {
                t = v2;
                v2 = v3;
                v3 = t;
            }
            if (v4 > v5) {
                t = v4;
                v4 = v5;
                v5 = t;
            }
            if (v6 > v7) {
                t = v6;
                v6 = v7;
                v7 = t;
            }
            if (v0 > v2) {
                t = v0;
                v0 = v2;
                v2 = t;
            }
            if (v1 > v3) {
                t = v1;
                v1 = v3;
                v3 = t;
            }
            if (v4 > v6) {
                t = v4;
                v4 = v6;
                v6 = t;
            }
            if (v5 > v7) {
                t = v5;
                v5 = v7;
                v7 = t;
            }
            if (v1 > v2) {
                t = v1;
                v1 = v2;
                v2 = t;
            }
            if (v5 > v6) {
                t = v5;
                v5 = v6;
                v6 = t;
            }
            v4 = maxOf(v0, v4);
            v3 = minOf(v3, v7);
            if (v1 > v5) {
                t = v1;
                v1 = v5;
                v5 = t;
            }
            if (v2 > v6) {
                t = v2;
                v2 = v6;
                v6 = t;
            }
            v4 = maxOf(v1, v4);
            v3 = minOf(v3, v6);
            v4 = maxOf(v2, v4);
            v3 = minOf(v3, v5);
            return (v3 + v4) / 2d;
        }

        /**
         * Returns the lower median of this 8-element tuple: the lower of the two middle values when the eight elements are sorted.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8).lowerMedian();   // (short) 4
         * ShortTuple.of((short) 8, (short) 1, (short) 6, (short) 2, (short) 7, (short) 3, (short) 5, (short) 4).lowerMedian();   // (short) 4
         * }</pre>
         *
         * @return the lower-median short value when the eight elements are sorted
         * @see #median()
         */
        @Override
        public short lowerMedian() {
            // Register selection network for rank 3 without array allocation.
            short v0 = _1, v1 = _2, v2 = _3, v3 = _4, v4 = _5, v5 = _6, v6 = _7, v7 = _8;
            short t;
            if (v0 > v1) {
                t = v0;
                v0 = v1;
                v1 = t;
            }
            if (v2 > v3) {
                t = v2;
                v2 = v3;
                v3 = t;
            }
            if (v4 > v5) {
                t = v4;
                v4 = v5;
                v5 = t;
            }
            if (v6 > v7) {
                t = v6;
                v6 = v7;
                v7 = t;
            }
            if (v0 > v2) {
                t = v0;
                v0 = v2;
                v2 = t;
            }
            if (v1 > v3) {
                t = v1;
                v1 = v3;
                v3 = t;
            }
            if (v4 > v6) {
                t = v4;
                v4 = v6;
                v6 = t;
            }
            if (v5 > v7) {
                t = v5;
                v5 = v7;
                v7 = t;
            }
            if (v1 > v2) {
                t = v1;
                v1 = v2;
                v2 = t;
            }
            if (v5 > v6) {
                t = v5;
                v5 = v6;
                v6 = t;
            }
            v4 = maxOf(v0, v4);
            v3 = minOf(v3, v7);
            if (v1 > v5) {
                t = v1;
                v1 = v5;
                v5 = t;
            }
            if (v2 > v6) {
                t = v2;
                v2 = v6;
                v6 = t;
            }
            v4 = maxOf(v1, v4);
            v3 = minOf(v3, v6);
            v4 = maxOf(v2, v4);
            v3 = minOf(v3, v5);
            v3 = minOf(v3, v4);
            return v3;
        }

        /**
         * Returns a new ShortTuple.ShortTuple8 with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple8 t = ShortTuple.of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7, (short)8);
         * ShortTuple.ShortTuple8 r = t.reversed();   // returns (8, 7, 6, 5, 4, 3, 2, 1)
         *
         * ShortTuple.ShortTuple8 t2 = ShortTuple.of((short)-1, (short)0, (short)1, (short)2, (short)3, (short)4, (short)5, (short)6);
         * ShortTuple.ShortTuple8 r2 = t2.reversed();   // returns (6, 5, 4, 3, 2, 1, 0, -1)
         *
         * ShortTuple.ShortTuple8 t3 = ShortTuple.of((short)3, (short)3, (short)3, (short)3, (short)3, (short)3, (short)3, (short)3);
         * ShortTuple.ShortTuple8 r3 = t3.reversed();   // returns (3, 3, 3, 3, 3, 3, 3, 3) (identical, all same)
         *
         * ShortTuple.ShortTuple8 t4 = ShortTuple.of(Short.MIN_VALUE, (short)0, (short)0, (short)0, (short)0, (short)0, (short)0, Short.MAX_VALUE);
         * ShortTuple.ShortTuple8 r4 = t4.reversed();   // r4._1 == Short.MAX_VALUE, r4._8 == Short.MIN_VALUE
         * }</pre>
         *
         * @return a new ShortTuple.ShortTuple8 with the elements in reverse order
         */
        @Override
        public ShortTuple8 reversed() {
            return new ShortTuple8(_8, _7, _6, _5, _4, _3, _2, _1);
        }

        /**
         * Checks if this tuple contains the specified short value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple8 t = ShortTuple.of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7, (short)8);
         * boolean b1 = t.contains((short)1);   // returns true (first element)
         * boolean b2 = t.contains((short)8);   // returns true (last element)
         * boolean b3 = t.contains((short)0);   // returns false
         * boolean b4 = t.contains((short)9);   // returns false
         *
         * ShortTuple.ShortTuple8 t2 = ShortTuple.of((short)-1, (short)-2, (short)-3, (short)-4, (short)-5, (short)-6, (short)-7, (short)-8);
         * boolean b5 = t2.contains((short)-8);   // returns true
         * boolean b6 = t2.contains((short)8);    // returns false (wrong sign)
         * }</pre>
         *
         * @param value the short value to search for
         * @return {@code true} if the value is found in this tuple, {@code false} otherwise
         */
        @Override
        public boolean contains(final short value) {
            return _1 == value || _2 == value || _3 == value || _4 == value || _5 == value || _6 == value || _7 == value || _8 == value;
        }

        /**
         * Performs the given action for each element in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple8 t = ShortTuple.of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7, (short)8);
         * int[] sum = {0};
         * t.forEach(v -> sum[0] += v);   // sum[0] == 36 after iteration
         *
         * ShortTuple.ShortTuple8 t2 = ShortTuple.of((short)-1, (short)-2, (short)-3, (short)-4, (short)-5, (short)-6, (short)-7, (short)-8);
         * int[] count = {0};
         * t2.forEach(v -> { if (v < 0) count[0]++; });   // count[0] == 8 (all negative)
         *
         * // t.forEach(null);   // throws IllegalArgumentException
         * }</pre>
         *
         * @param <E> the type of exception that may be thrown by the action
         * @param action the action to be performed for each element, must not be {@code null}
         * @throws IllegalArgumentException if {@code action} is {@code null}
         * @throws E if {@code action} throws while processing an element of this tuple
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
         * Returns a hash code value for this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple8 t1 = ShortTuple.of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7, (short)8);
         * ShortTuple.ShortTuple8 t2 = ShortTuple.of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7, (short)8);
         * boolean same = t1.hashCode() == t2.hashCode(); // true
         *
         * ShortTuple.ShortTuple8 t3 = ShortTuple.of((short)8, (short)7, (short)6, (short)5, (short)4, (short)3, (short)2, (short)1);
         * boolean diff = (t1.hashCode() == t3.hashCode());   // returns false (order matters)
         *
         * ShortTuple.ShortTuple8 t4 = ShortTuple.of((short)0, (short)0, (short)0, (short)0, (short)0, (short)0, (short)0, (short)0);
         * int h = t4.hashCode();   // returns 0 (all-zero tuple)
         * }</pre>
         *
         * @return a hash code value calculated from all eight elements
         */
        @Override
        public int hashCode() {
            return (31 * (31 * (31 * (31 * (31 * (31 * (31 * _1 + _2) + _3) + _4) + _5) + _6) + _7)) + _8;
        }

        /**
         * Compares this tuple to the specified object for equality.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple8 t1 = ShortTuple.of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7, (short)8);
         * ShortTuple.ShortTuple8 t2 = ShortTuple.of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7, (short)8);
         * boolean eq = t1.equals(t2);   // returns true
         *
         * boolean self = t1.equals(t1);   // returns true (reflexive)
         *
         * ShortTuple.ShortTuple8 t3 = ShortTuple.of((short)8, (short)7, (short)6, (short)5, (short)4, (short)3, (short)2, (short)1);
         * boolean neq = t1.equals(t3);   // returns false (different order)
         *
         * boolean nullCheck = t1.equals(null);       // returns false
         * boolean typeCheck = t1.equals("string");   // returns false (wrong type)
         * }</pre>
         *
         * @param obj the object to be compared for equality with this tuple
         * @return {@code true} if the specified object is a ShortTuple.ShortTuple8 with the same elements in the same order, {@code false} otherwise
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
         * Returns a string representation of this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple8 t = ShortTuple.of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7, (short)8);
         * String s = t.toString();   // returns "(1, 2, 3, 4, 5, 6, 7, 8)"
         *
         * ShortTuple.ShortTuple8 t2 = ShortTuple.of((short)-1, (short)-2, (short)-3, (short)-4, (short)-5, (short)-6, (short)-7, (short)-8);
         * String s2 = t2.toString();   // returns "(-1, -2, -3, -4, -5, -6, -7, -8)"
         *
         * ShortTuple.ShortTuple8 t3 = ShortTuple.of((short)0, (short)0, (short)0, (short)0, (short)0, (short)0, (short)0, (short)0);
         * String s3 = t3.toString();   // returns "(0, 0, 0, 0, 0, 0, 0, 0)"
         * }</pre>
         *
         * @return a string representation in the format "(element1, element2, ..., element8)"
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
         * Returns the internal array of short elements.
         * The array is lazily initialized on first access.
         * <p><b>&#9888;&#65039; Warning:</b> The returned array is the internal representation of this tuple.
         * Modifying the returned array will compromise the immutability of this tuple.
         * Use {@link #toArray()} instead if you need an array that can be safely modified.
         * </p>
         *
         * @return the internal array of short elements
         */
        @Override
        short[] elements() {
            short[] a = elements;

            if (a == null) {
                elements = a = new short[] { _1, _2, _3, _4, _5, _6, _7, _8 };
            }

            return a;
        }
    }

    /**
     * A {@code ShortTuple} containing exactly nine {@code short} elements.
     * <p>
     * Provides direct access to elements through public final fields {@code _1} through {@code _9}.
     * Unlike arity 2–3, this type does not add element-unpacking {@code accept}/{@code map}/{@code filter}
     * overloads; use {@link #forEach(Throwables.ShortConsumer)}, {@link #stream()}, or the inherited whole-tuple helpers on
     * {@link ShortTuple}.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ShortTuple.ShortTuple9 tuple = ShortTuple.of((short)1, (short)2, (short)3, (short)4, (short)5,
     *                                    (short)6, (short)7, (short)8, (short)9);
     * tuple.average();   // returns OptionalDouble.of(5.0)
     * }</pre>
     *
     * @deprecated Consider using a custom class with meaningful property names for better code clarity when dealing with 9 or more short values
     */
    @Deprecated
    public static final class ShortTuple9 extends ShortTuple<ShortTuple9> {

        /** The first short value in this tuple. */
        public final short _1;
        /** The second short value in this tuple. */
        public final short _2;
        /** The third short value in this tuple. */
        public final short _3;
        /** The fourth short value in this tuple. */
        public final short _4;
        /** The fifth short value in this tuple. */
        public final short _5;
        /** The sixth short value in this tuple. */
        public final short _6;
        /** The seventh short value in this tuple. */
        public final short _7;
        /** The eighth short value in this tuple. */
        public final short _8;
        /** The ninth short value in this tuple. */
        public final short _9;

        /**
         * Package-private no-argument constructor for internal use only; creates a tuple with all
         * elements set to {@code 0}. Tuples are normally created via the {@code ShortTuple.of(...)} factory methods.
         */
        ShortTuple9() {
            this((short) 0, (short) 0, (short) 0, (short) 0, (short) 0, (short) 0, (short) 0, (short) 0, (short) 0);
        }

        /**
         * Package-private constructor for internal use only. Tuples are normally created via the
         * {@code ShortTuple.of(...)} factory methods.
         *
         * @param _1 the first short value
         * @param _2 the second short value
         * @param _3 the third short value
         * @param _4 the fourth short value
         * @param _5 the fifth short value
         * @param _6 the sixth short value
         * @param _7 the seventh short value
         * @param _8 the eighth short value
         * @param _9 the ninth short value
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
         * Returns the number of elements in this tuple, which is always 9.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple9 t = ShortTuple.of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7, (short)8, (short)9);
         * int n = t.arity();   // returns 9
         *
         * ShortTuple.ShortTuple9 t2 = ShortTuple.of((short)0, (short)0, (short)0, (short)0, (short)0, (short)0, (short)0, (short)0, (short)0);
         * int n2 = t2.arity();   // returns 9 (always 9, regardless of values)
         *
         * ShortTuple.ShortTuple9 t3 = ShortTuple.of(Short.MIN_VALUE, Short.MAX_VALUE, (short)0, (short)0, (short)0, (short)0, (short)0, (short)0, (short)0);
         * int n3 = t3.arity();   // returns 9
         * }</pre>
         *
         * @return 9
         */
        @Override
        public int arity() {
            return 9;
        }

        /**
         * Returns the minimum short value in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple9 t = ShortTuple.of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7, (short)8, (short)9);
         * short min = t.min();   // returns 1
         *
         * ShortTuple.ShortTuple9 t2 = ShortTuple.of(Short.MIN_VALUE, (short)0, (short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7);
         * short min2 = t2.min();   // returns Short.MIN_VALUE
         *
         * ShortTuple.ShortTuple9 t3 = ShortTuple.of((short)-9, (short)-7, (short)-5, (short)-3, (short)-1, (short)1, (short)3, (short)5, (short)7);
         * short min3 = t3.min();   // returns -9
         *
         * ShortTuple.ShortTuple9 t4 = ShortTuple.of((short)4, (short)4, (short)4, (short)4, (short)4, (short)4, (short)4, (short)4, (short)4);
         * short min4 = t4.min();   // returns 4 (all equal)
         * }</pre>
         *
         * @return the smallest of the nine short values
         */
        @Override
        public short min() {
            return minOf(minOf(minOf(minOf(_1, _2), minOf(_3, _4)), minOf(minOf(_5, _6), minOf(_7, _8))), _9);
        }

        /**
         * Returns the maximum short value in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple9 t = ShortTuple.of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7, (short)8, (short)9);
         * short max = t.max();   // returns 9
         *
         * ShortTuple.ShortTuple9 t2 = ShortTuple.of((short)0, (short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7, Short.MAX_VALUE);
         * short max2 = t2.max();   // returns Short.MAX_VALUE
         *
         * ShortTuple.ShortTuple9 t3 = ShortTuple.of((short)-9, (short)-7, (short)-5, (short)-3, (short)-1, (short)1, (short)3, (short)5, (short)7);
         * short max3 = t3.max();   // returns 7
         *
         * ShortTuple.ShortTuple9 t4 = ShortTuple.of((short)2, (short)2, (short)2, (short)2, (short)2, (short)2, (short)2, (short)2, (short)2);
         * short max4 = t4.max();   // returns 2 (all equal)
         * }</pre>
         *
         * @return the largest of the nine short values
         */
        @Override
        public short max() {
            return maxOf(maxOf(maxOf(maxOf(_1, _2), maxOf(_3, _4)), maxOf(maxOf(_5, _6), maxOf(_7, _8))), _9);
        }

        /**
         * Returns the sum of all short values in this tuple as an int.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple9 t = ShortTuple.of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7, (short)8, (short)9);
         * int sum = t.sum();   // returns 45
         *
         * ShortTuple.ShortTuple9 t2 = ShortTuple.of((short)-4, (short)-3, (short)-2, (short)-1, (short)0, (short)1, (short)2, (short)3, (short)4);
         * int sum2 = t2.sum();   // returns 0
         *
         * ShortTuple.ShortTuple9 t3 = ShortTuple.of((short)0, (short)0, (short)0, (short)0, (short)0, (short)0, (short)0, (short)0, (short)0);
         * int sum3 = t3.sum();   // returns 0
         *
         * ShortTuple.ShortTuple9 t4 = ShortTuple.of(Short.MAX_VALUE, Short.MAX_VALUE, (short)0, (short)0, (short)0, (short)0, (short)0, (short)0, (short)0);
         * int sum4 = t4.sum();   // returns 65534 (no overflow since result is int)
         * }</pre>
         *
         * @return the sum of all nine short values as an {@code int}
         */
        @Override
        public int sum() {
            return _1 + _2 + _3 + _4 + _5 + _6 + _7 + _8 + _9;
        }

        /**
         * Returns the average of all short values in this tuple as an OptionalDouble.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple9 t = ShortTuple.of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7, (short)8, (short)9);
         * t.average();   // returns OptionalDouble.of(5.0)
         *
         * ShortTuple.ShortTuple9 t2 = ShortTuple.of((short)-4, (short)-3, (short)-2, (short)-1, (short)0, (short)1, (short)2, (short)3, (short)4);
         * t2.average();   // returns OptionalDouble.of(0.0)
         *
         * ShortTuple.ShortTuple9 t3 = ShortTuple.of((short)0, (short)0, (short)0, (short)0, (short)0, (short)0, (short)0, (short)0, (short)0);
         * t3.average();   // returns OptionalDouble.of(0.0)
         *
         * ShortTuple.ShortTuple9 t4 = ShortTuple.of((short)1, (short)1, (short)1, (short)1, (short)1, (short)1, (short)1, (short)1, (short)1);
         * t4.average();   // returns OptionalDouble.of(1.0)
         * }</pre>
         *
         * @return the average of all nine short values as an {@code OptionalDouble}
         */
        @Override
        public OptionalDouble average() {
            return OptionalDouble.of((_1 + _2 + _3 + _4 + _5 + _6 + _7 + _8 + _9) / 9d);
        }

        /**
         * Returns the statistical median of this 9-element tuple as a {@code double}:
         * the middle value when the nine elements are sorted.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8, (short) 9).median();   // 5.0
         * ShortTuple.of((short) 9, (short) 1, (short) 7, (short) 2, (short) 8, (short) 3, (short) 6, (short) 4, (short) 5).median();   // 5.0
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
         * ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8, (short) 9).lowerMedian();   // (short) 5
         * ShortTuple.of((short) 9, (short) 1, (short) 7, (short) 2, (short) 8, (short) 3, (short) 6, (short) 4, (short) 5).lowerMedian();   // (short) 5
         * }</pre>
         *
         * @return the lower-median short value when the nine elements are sorted
         * @see #median()
         */
        @Override
        public short lowerMedian() {
            // Register selection network for rank 4 without array allocation.
            short v0 = _1, v1 = _2, v2 = _3, v3 = _4, v4 = _5, v5 = _6, v6 = _7, v7 = _8, v8 = _9;
            short t;
            if (v0 > v1) {
                t = v0;
                v0 = v1;
                v1 = t;
            }
            if (v3 > v4) {
                t = v3;
                v3 = v4;
                v4 = t;
            }
            if (v6 > v7) {
                t = v6;
                v6 = v7;
                v7 = t;
            }
            if (v1 > v2) {
                t = v1;
                v1 = v2;
                v2 = t;
            }
            if (v4 > v5) {
                t = v4;
                v4 = v5;
                v5 = t;
            }
            if (v7 > v8) {
                t = v7;
                v7 = v8;
                v8 = t;
            }
            if (v0 > v1) {
                t = v0;
                v0 = v1;
                v1 = t;
            }
            if (v3 > v4) {
                t = v3;
                v3 = v4;
                v4 = t;
            }
            if (v6 > v7) {
                t = v6;
                v6 = v7;
                v7 = t;
            }
            v3 = maxOf(v0, v3);
            v6 = maxOf(v3, v6);
            if (v1 > v4) {
                t = v1;
                v1 = v4;
                v4 = t;
            }
            v4 = minOf(v4, v7);
            v4 = maxOf(v1, v4);
            if (v2 > v5) {
                t = v2;
                v2 = v5;
                v5 = t;
            }
            v5 = minOf(v5, v8);
            v2 = minOf(v2, v5);
            if (v2 > v6) {
                t = v2;
                v2 = v6;
                v6 = t;
            }
            v4 = minOf(v4, v6);
            v4 = maxOf(v2, v4);
            return v4;
        }

        /**
         * Returns a new ShortTuple.ShortTuple9 with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple9 t = ShortTuple.of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7, (short)8, (short)9);
         * ShortTuple.ShortTuple9 r = t.reversed();   // returns (9, 8, 7, 6, 5, 4, 3, 2, 1)
         *
         * ShortTuple.ShortTuple9 t2 = ShortTuple.of((short)-1, (short)0, (short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7);
         * ShortTuple.ShortTuple9 r2 = t2.reversed();   // returns (7, 6, 5, 4, 3, 2, 1, 0, -1)
         *
         * ShortTuple.ShortTuple9 t3 = ShortTuple.of((short)0, (short)0, (short)0, (short)0, (short)0, (short)0, (short)0, (short)0, (short)0);
         * ShortTuple.ShortTuple9 r3 = t3.reversed();   // returns (0, 0, 0, 0, 0, 0, 0, 0, 0) (identical, all zero)
         *
         * ShortTuple.ShortTuple9 t4 = ShortTuple.of(Short.MIN_VALUE, (short)0, (short)0, (short)0, (short)0, (short)0, (short)0, (short)0, Short.MAX_VALUE);
         * ShortTuple.ShortTuple9 r4 = t4.reversed();   // r4._1 == Short.MAX_VALUE, r4._9 == Short.MIN_VALUE
         * }</pre>
         *
         * @return a new ShortTuple.ShortTuple9 with the elements in reverse order
         */
        @Override
        public ShortTuple9 reversed() {
            return new ShortTuple9(_9, _8, _7, _6, _5, _4, _3, _2, _1);
        }

        /**
         * Checks if this tuple contains the specified short value.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple9 t = ShortTuple.of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7, (short)8, (short)9);
         * boolean b1 = t.contains((short)1);    // returns true (first element)
         * boolean b2 = t.contains((short)9);    // returns true (last element)
         * boolean b3 = t.contains((short)0);    // returns false
         * boolean b4 = t.contains((short)10);   // returns false
         *
         * ShortTuple.ShortTuple9 t2 = ShortTuple.of((short)-1, (short)-2, (short)-3, (short)-4, (short)-5, (short)-6, (short)-7, (short)-8, (short)-9);
         * boolean b5 = t2.contains((short)-9);   // returns true
         * boolean b6 = t2.contains((short)9);    // returns false (wrong sign)
         * }</pre>
         *
         * @param value the short value to search for
         * @return {@code true} if the value is found in this tuple, {@code false} otherwise
         */
        @Override
        public boolean contains(final short value) {
            return _1 == value || _2 == value || _3 == value || _4 == value || _5 == value || _6 == value || _7 == value || _8 == value || _9 == value;
        }

        /**
         * Performs the given action for each element in this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple9 t = ShortTuple.of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7, (short)8, (short)9);
         * int[] sum = {0};
         * t.forEach(v -> sum[0] += v);   // sum[0] == 45 after iteration
         *
         * ShortTuple.ShortTuple9 t2 = ShortTuple.of((short)-1, (short)-2, (short)-3, (short)-4, (short)-5, (short)-6, (short)-7, (short)-8, (short)-9);
         * int[] count = {0};
         * t2.forEach(v -> { if (v < 0) count[0]++; });   // count[0] == 9 (all negative)
         *
         * // t.forEach(null);   // throws IllegalArgumentException
         * }</pre>
         *
         * @param <E> the type of exception that may be thrown by the action
         * @param action the action to be performed for each element, must not be {@code null}
         * @throws IllegalArgumentException if {@code action} is {@code null}
         * @throws E if {@code action} throws while processing an element of this tuple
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
         * Returns a hash code value for this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple9 t1 = ShortTuple.of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7, (short)8, (short)9);
         * ShortTuple.ShortTuple9 t2 = ShortTuple.of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7, (short)8, (short)9);
         * boolean same = t1.hashCode() == t2.hashCode(); // true
         *
         * ShortTuple.ShortTuple9 t3 = ShortTuple.of((short)9, (short)8, (short)7, (short)6, (short)5, (short)4, (short)3, (short)2, (short)1);
         * boolean diff = (t1.hashCode() == t3.hashCode());   // returns false (order matters)
         *
         * ShortTuple.ShortTuple9 t4 = ShortTuple.of((short)0, (short)0, (short)0, (short)0, (short)0, (short)0, (short)0, (short)0, (short)0);
         * int h = t4.hashCode();   // returns 0 (all-zero tuple)
         * }</pre>
         *
         * @return a hash code value calculated from all nine elements
         */
        @Override
        public int hashCode() {
            return (31 * (31 * (31 * (31 * (31 * (31 * (31 * (31 * _1 + _2) + _3) + _4) + _5) + _6) + _7) + _8)) + _9;
        }

        /**
         * Compares this tuple to the specified object for equality.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple9 t1 = ShortTuple.of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7, (short)8, (short)9);
         * ShortTuple.ShortTuple9 t2 = ShortTuple.of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7, (short)8, (short)9);
         * boolean eq = t1.equals(t2);   // returns true
         *
         * boolean self = t1.equals(t1);   // returns true (reflexive)
         *
         * ShortTuple.ShortTuple9 t3 = ShortTuple.of((short)9, (short)8, (short)7, (short)6, (short)5, (short)4, (short)3, (short)2, (short)1);
         * boolean neq = t1.equals(t3);   // returns false (different order)
         *
         * boolean nullCheck = t1.equals(null);       // returns false
         * boolean typeCheck = t1.equals("string");   // returns false (wrong type)
         * }</pre>
         *
         * @param obj the object to be compared for equality with this tuple
         * @return {@code true} if the specified object is a ShortTuple.ShortTuple9 with the same elements in the same order, {@code false} otherwise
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
         * Returns a string representation of this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * ShortTuple.ShortTuple9 t = ShortTuple.of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7, (short)8, (short)9);
         * String s = t.toString();   // returns "(1, 2, 3, 4, 5, 6, 7, 8, 9)"
         *
         * ShortTuple.ShortTuple9 t2 = ShortTuple.of((short)-1, (short)-2, (short)-3, (short)-4, (short)-5, (short)-6, (short)-7, (short)-8, (short)-9);
         * String s2 = t2.toString();   // returns "(-1, -2, -3, -4, -5, -6, -7, -8, -9)"
         *
         * ShortTuple.ShortTuple9 t3 = ShortTuple.of((short)0, (short)0, (short)0, (short)0, (short)0, (short)0, (short)0, (short)0, (short)0);
         * String s3 = t3.toString();   // returns "(0, 0, 0, 0, 0, 0, 0, 0, 0)"
         * }</pre>
         *
         * @return a string representation in the format "(element1, element2, ..., element9)"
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
         * Returns the internal array of short elements.
         * The array is lazily initialized on first access.
         * <p><b>&#9888;&#65039; Warning:</b> The returned array is the internal representation of this tuple.
         * Modifying the returned array will compromise the immutability of this tuple.
         * Use {@link #toArray()} instead if you need an array that can be safely modified.
         * </p>
         *
         * @return the internal array of short elements
         */
        @Override
        short[] elements() {
            short[] a = elements;

            if (a == null) {
                elements = a = new short[] { _1, _2, _3, _4, _5, _6, _7, _8, _9 };
            }

            return a;
        }
    }

}
