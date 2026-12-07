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
import com.landawn.abacus.util.u.Optional;
import com.landawn.abacus.util.u.OptionalDouble;
import com.landawn.abacus.util.stream.FloatStream;

/**
 * Base class for immutable tuples of primitive {@code float} values.
 *
 * <p>The nested tuple types model fixed arities from 0 through 9. Prefer the {@code of(...)} factory
 * overloads to create a specific arity; {@link #from(float[])} is deprecated and retained only for
 * compatibility. The base class supplies aggregate, reversal, containment, conversion, streaming, and
 * {@link #forEach(Throwables.FloatConsumer) forEach} iteration helpers (with element-unpacking
 * {@code accept}/{@code map}/{@code filter} overloads on {@link FloatTuple2} and {@link FloatTuple3}),
 * along with inherited whole-tuple helpers
 * {@link #accept(Throwables.Consumer) accept},
 * {@link #map(Throwables.Function) map},
 * {@link #filter(Throwables.Predicate) filter}, and
 * {@link #toOptional() toOptional}.</p>
 *
 * <p>Arity-specific nested types ({@code FloatTuple1} through {@code FloatTuple9}) expose their components as
 * public final fields {@code _1}, {@code _2}, and so on matching that arity. This sealed hierarchy permits only
 * the built-in nested types; all instances are immutable.</p>
 *
 * <p><b>Numeric semantics:</b> {@link #min()} and {@link #max()} follow {@link Math#min(float, float)}
 * and {@link Math#max(float, float)} (propagating {@code NaN} and treating {@code -0.0f} as less than
 * {@code +0.0f}); {@link #sum()} and {@link #average()} return bit-for-bit what {@link N#sum(float...)} and
 * {@link N#average(float...)} return (compensated {@code double} summation with {@code NaN} propagation, with
 * {@code sum()} narrowing its result to {@code float}; the bit pattern of a {@code NaN} result is unspecified), except that a one-element tuple returns its element as is,
 * so {@code FloatTuple.of(-0.0f).sum()} is {@code -0.0f} and {@code FloatTuple.of(-0.0f).average()} is {@code OptionalDouble.of(-0.0)}, whereas {@code N.sum(-0.0f)} and {@code N.average(-0.0f)} yield {@code +0.0}.
 * {@link #median()}, {@link #lowerMedian()}, {@link #contains(float)}, and {@link #equals(Object)}
 * order and compare elements with {@link Float#compare(float, float)} semantics ({@code NaN} equal
 * to itself and greater than any other value, {@code -0.0f} less than {@code 0.0f}).
 * {@link #median()} is the conventional statistical median as a {@code double} (mean of the two middle
 * values when the arity is even). Empty-tuple contracts: {@code sum()} is {@code 0.0f},
 * {@code average()} is empty, and {@code min}/{@code max}/{@code lowerMedian}/{@code median} throw
 * {@link NoSuchElementException}.</p>
 *
 * @param <TP> the concrete {@code FloatTuple} subtype that fluent operations such as {@link #reversed()} return
 * @see BooleanTuple
 * @see ByteTuple
 * @see CharTuple
 * @see ShortTuple
 * @see IntTuple
 * @see LongTuple
 * @see DoubleTuple
 */
@SuppressWarnings({ "java:S116", "java:S2160", "java:S1845" })
@com.landawn.abacus.annotation.Immutable
public abstract sealed class FloatTuple<TP extends FloatTuple<TP>> extends PrimitiveTuple<TP>
        permits FloatTuple0, FloatTuple1, FloatTuple2, FloatTuple3, FloatTuple4, FloatTuple5, FloatTuple6, FloatTuple7, FloatTuple8, FloatTuple9 {

    /** Internal element storage for non-empty tuples; lazily initialized when {@link #elements()} is first called. */
    volatile float[] elements;

    /**
     * Package-private constructor for the nested arity-specific subclasses permitted by this sealed hierarchy.
     * This constructor is not intended for direct use. Use the static factory methods
     * such as {@link #of(float)}, {@link #of(float, float)}, etc., to create tuple instances.
     */
    FloatTuple() {
    }

    /**
     * Creates a FloatTuple.FloatTuple1 containing a single float value.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.FloatTuple1 single = FloatTuple.of(3.14f);
     * assert single._1 == 3.14f;
     * single.arity();                                  // returns 1
     *
     * // Edge: NaN is a valid element
     * FloatTuple.FloatTuple1 nanTuple = FloatTuple.of(Float.NaN);
     * Float.isNaN(nanTuple._1);                        // returns true
     *
     * // Edge: positive infinity
     * FloatTuple.FloatTuple1 infTuple = FloatTuple.of(Float.POSITIVE_INFINITY);
     * assert infTuple._1 == Float.POSITIVE_INFINITY;
     *
     * // Edge: single-element operations all delegate to _1
     * FloatTuple.of(5.0f).min();                       // returns 5.0f
     * FloatTuple.of(5.0f).max();                       // returns 5.0f
     * }</pre>
     *
     * @param _1 the float value to store in the tuple
     * @return a new FloatTuple.FloatTuple1 containing the specified value
     */
    public static FloatTuple1 of(final float _1) {
        return new FloatTuple1(_1);
    }

    /**
     * Creates a FloatTuple.FloatTuple2 containing two float values.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.FloatTuple2 pair = FloatTuple.of(1.5f, 2.5f);
     * assert pair._1 == 1.5f;
     * assert pair._2 == 2.5f;
     *
     * // Reverse produces a new tuple with elements swapped
     * assert pair.reversed()._1 == 2.5f;
     *
     * // Edge: NaN element - min/max propagate NaN
     * FloatTuple.FloatTuple2 nanPair = FloatTuple.of(1.0f, Float.NaN);
     * Float.isNaN(nanPair.min());                      // returns true
     *
     * // Edge: infinity element
     * FloatTuple.of(1.0f, Float.POSITIVE_INFINITY).max();  // returns Float.POSITIVE_INFINITY
     * }</pre>
     *
     * @param _1 the first float value
     * @param _2 the second float value
     * @return a new FloatTuple.FloatTuple2 containing the specified values
     */
    public static FloatTuple2 of(final float _1, final float _2) {
        return new FloatTuple2(_1, _2);
    }

    /**
     * Creates a FloatTuple.FloatTuple3 containing three float values.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.FloatTuple3 triple = FloatTuple.of(1.0f, 2.0f, 3.0f);
     * assert triple._3 == 3.0f;
     * triple.sum();                                    // returns 6.0f
     *
     * // Median of three: middle value when sorted
     * FloatTuple.of(30.0f, 10.0f, 20.0f).lowerMedian();    // returns 20.0f
     *
     * // Edge: NaN propagates through sum
     * FloatTuple.of(1.0f, Float.NaN, 3.0f).sum();     // returns NaN (NaN propagates)
     *
     * // Edge: reversed triple
     * assert FloatTuple.of(1.0f, 2.0f, 3.0f).reversed()._1 == 3.0f;
     * }</pre>
     *
     * @param _1 the first float value
     * @param _2 the second float value
     * @param _3 the third float value
     * @return a new FloatTuple.FloatTuple3 containing the specified values
     */
    public static FloatTuple3 of(final float _1, final float _2, final float _3) {
        return new FloatTuple3(_1, _2, _3);
    }

    /**
     * Creates a FloatTuple.FloatTuple4 containing four float values.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.FloatTuple4 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f);
     * assert tuple._4 == 4.0f;
     * tuple.sum();                                     // returns 10.0f
     *
     * // Lower median of four (even count): lower middle value when sorted
     * FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f).lowerMedian(); // returns 2.0f
     *
     * // Edge: all negative values
     * FloatTuple.of(-4.0f, -1.0f, -3.0f, -2.0f).min(); // returns -4.0f
     *
     * // Edge: NaN propagates through average
     * Double.isNaN(FloatTuple.of(1.0f, Float.NaN, 3.0f, 4.0f).average().getAsDouble()); // returns true
     * }</pre>
     *
     * @param _1 the first float value
     * @param _2 the second float value
     * @param _3 the third float value
     * @param _4 the fourth float value
     * @return a new FloatTuple.FloatTuple4 containing the specified values
     */
    public static FloatTuple4 of(final float _1, final float _2, final float _3, final float _4) {
        return new FloatTuple4(_1, _2, _3, _4);
    }

    /**
     * Creates a FloatTuple.FloatTuple5 containing five float values.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.FloatTuple5 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f);
     * tuple.lowerMedian();                                  // returns 3.0f
     * tuple.average();                                 // returns OptionalDouble.of(3.0)
     *
     * // Reverse produces a new tuple
     * assert tuple.reversed()._1 == 5.0f;
     *
     * // Edge: NaN propagates through max
     * Float.isNaN(FloatTuple.of(1.0f, 2.0f, Float.NaN, 4.0f, 5.0f).max()); // returns true
     *
     * // Edge: infinity - max is infinity
     * FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, Float.POSITIVE_INFINITY).max(); // returns Float.POSITIVE_INFINITY
     * }</pre>
     *
     * @param _1 the first float value
     * @param _2 the second float value
     * @param _3 the third float value
     * @param _4 the fourth float value
     * @param _5 the fifth float value
     * @return a new FloatTuple.FloatTuple5 containing the specified values
     */
    public static FloatTuple5 of(final float _1, final float _2, final float _3, final float _4, final float _5) {
        return new FloatTuple5(_1, _2, _3, _4, _5);
    }

    /**
     * Creates a FloatTuple.FloatTuple6 containing six float values.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.FloatTuple6 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f);
     * tuple.sum();                                     // returns 21.0f
     * tuple.average();                                 // returns OptionalDouble.of(3.5)
     *
     * // Lower median of six (even count): lower middle value when sorted
     * FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f).lowerMedian();  // returns 3.0f
     *
     * // Edge: NaN in sum
     * Float.isNaN(FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, Float.NaN).sum()); // returns true
     *
     * // Edge: contains check with a specific value
     * FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f).contains(4.0f); // returns true
     * }</pre>
     *
     * @param _1 the first float value
     * @param _2 the second float value
     * @param _3 the third float value
     * @param _4 the fourth float value
     * @param _5 the fifth float value
     * @param _6 the sixth float value
     * @return a new FloatTuple.FloatTuple6 containing the specified values
     */
    public static FloatTuple6 of(final float _1, final float _2, final float _3, final float _4, final float _5, final float _6) {
        return new FloatTuple6(_1, _2, _3, _4, _5, _6);
    }

    /**
     * Creates a FloatTuple.FloatTuple7 containing seven float values.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.FloatTuple7 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f);
     * tuple.lowerMedian();                                  // returns 4.0f
     * tuple.sum();                                     // returns 28.0f
     *
     * // Reverse produces a new tuple with elements in opposite order
     * FloatTuple.FloatTuple7 reversed = tuple.reversed();
     * assert reversed._1 == 7.0f;
     * assert reversed._7 == 1.0f;
     *
     * // Edge: NaN propagates through min
     * Float.isNaN(FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, Float.NaN).min()); // returns true
     *
     * // Edge: negative infinity is the minimum
     * FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, Float.NEGATIVE_INFINITY).min(); // returns Float.NEGATIVE_INFINITY
     * }</pre>
     *
     * @param _1 the first float value
     * @param _2 the second float value
     * @param _3 the third float value
     * @param _4 the fourth float value
     * @param _5 the fifth float value
     * @param _6 the sixth float value
     * @param _7 the seventh float value
     * @return a new FloatTuple.FloatTuple7 containing the specified values
     */
    public static FloatTuple7 of(final float _1, final float _2, final float _3, final float _4, final float _5, final float _6, final float _7) {
        return new FloatTuple7(_1, _2, _3, _4, _5, _6, _7);
    }

    /**
     * Creates a FloatTuple.FloatTuple8 containing eight float values.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.FloatTuple8 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f);
     * assert tuple.toArray().length == 8;
     * tuple.sum();                                     // returns 36.0f
     *
     * // Lower median of eight (even count): lower middle value when sorted
     * tuple.lowerMedian();                                  // returns 4.0f
     *
     * // Edge: contains check
     * tuple.contains(8.0f);                            // returns true
     * tuple.contains(9.0f);                            // returns false
     *
     * // Edge: NaN element - average produces NaN
     * Double.isNaN(FloatTuple.of(1.0f,2.0f,3.0f,4.0f,5.0f,6.0f,7.0f,Float.NaN).average().getAsDouble()); // returns true
     * }</pre>
     *
     * @param _1 the first float value
     * @param _2 the second float value
     * @param _3 the third float value
     * @param _4 the fourth float value
     * @param _5 the fifth float value
     * @param _6 the sixth float value
     * @param _7 the seventh float value
     * @param _8 the eighth float value
     * @return a new FloatTuple.FloatTuple8 containing the specified values
     * @deprecated Consider using a custom class with meaningful property names for better code clarity when dealing with 8 or more float values
     */
    @Deprecated
    public static FloatTuple8 of(final float _1, final float _2, final float _3, final float _4, final float _5, final float _6, final float _7,
            final float _8) {
        return new FloatTuple8(_1, _2, _3, _4, _5, _6, _7, _8);
    }

    /**
     * Creates a FloatTuple.FloatTuple9 containing nine float values.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.FloatTuple9 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f);
     * tuple.sum();                                     // returns 45.0f
     * tuple.lowerMedian();                                  // returns 5.0f
     *
     * // Reverse produces a new tuple with elements in opposite order
     * FloatTuple.FloatTuple9 reversed = tuple.reversed();
     * assert reversed._1 == 9.0f;
     * assert reversed._9 == 1.0f;
     *
     * // Edge: NaN propagates through sum
     * Float.isNaN(FloatTuple.of(1.0f,2.0f,3.0f,4.0f,Float.NaN,6.0f,7.0f,8.0f,9.0f).sum()); // returns true
     *
     * // Edge: infinity - max is infinity
     * FloatTuple.of(1.0f,2.0f,3.0f,4.0f,5.0f,6.0f,7.0f,8.0f,Float.POSITIVE_INFINITY).max(); // returns Float.POSITIVE_INFINITY
     * }</pre>
     *
     * @param _1 the first float value
     * @param _2 the second float value
     * @param _3 the third float value
     * @param _4 the fourth float value
     * @param _5 the fifth float value
     * @param _6 the sixth float value
     * @param _7 the seventh float value
     * @param _8 the eighth float value
     * @param _9 the ninth float value
     * @return a new FloatTuple.FloatTuple9 containing the specified values
     * @deprecated Consider using a custom class with meaningful property names for better code clarity when dealing with 9 or more float values
     */
    @Deprecated
    public static FloatTuple9 of(final float _1, final float _2, final float _3, final float _4, final float _5, final float _6, final float _7, final float _8,
            final float _9) {
        return new FloatTuple9(_1, _2, _3, _4, _5, _6, _7, _8, _9);
    }

    /**
     * Creates a FloatTuple from an array of float values.
     * <p>
     * The size of the returned tuple depends on the length of the input array.
     * This factory method supports arrays with 0 to 9 elements. For {@code null} or empty
     * arrays, returns the shared empty tuple. For arrays with 1-9 elements, returns the
     * corresponding {@code FloatTuple1}..{@code FloatTuple9} instance. The values are copied
     * into the new tuple; subsequent modifications to the input array do not affect it.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * // Three-element array produces a FloatTuple3
     * FloatTuple.FloatTuple3 t3 = FloatTuple.from(new float[]{1.0f, 2.0f, 3.0f});
     * assert t3._1 == 1.0f;
     *
     * // Single-element array produces a FloatTuple1
     * FloatTuple.FloatTuple1 t1 = FloatTuple.from(new float[]{3.14f});
     * assert t1._1 == 3.14f;
     *
     * // null or empty array produces the empty (arity-0) tuple
     * FloatTuple.from(null).arity();                 // returns 0
     * FloatTuple.from(new float[0]).arity();         // returns 0
     *
     * // Array longer than 9 throws IllegalArgumentException
     * FloatTuple.from(new float[10]);                // throws IllegalArgumentException
     * }</pre>
     *
     * <p><b>&#9888;&#65039; Warning:</b> The runtime tuple implementation is chosen solely by {@code values} being {@code null} or by {@code values.length}.
     * The generic return type is only type-safe when assigned to the matching arity-specific subtype,
     * or to the base tuple type. Assigning to the wrong arity-specific subtype will result in a
     * {@link ClassCastException} at the assignment site.</p>
     *
     * @param <TP> the base tuple type or matching arity-specific subtype expected by the caller
     * @param values the array of float values; may be {@code null} or empty, in which case the shared empty tuple is returned
     * @return a {@code FloatTuple} of the appropriate arity containing the array values, or the shared empty tuple if the array is {@code null} or empty
     * @throws IllegalArgumentException if {@code values} has more than 9 elements
     * @deprecated Use the {@code of(...)} factory methods instead; this method may be removed in a future release.
     * @see #of(float)
     */
    @Deprecated
    @SuppressWarnings({ "unchecked" })
    public static <TP extends FloatTuple<TP>> TP from(final float[] values) throws IllegalArgumentException {
        if (values == null || values.length == 0) {
            return (TP) FloatTuple0.EMPTY;
        }

        switch (values.length) {
            case 1:
                return (TP) FloatTuple.of(values[0]);

            case 2:
                return (TP) FloatTuple.of(values[0], values[1]);

            case 3:
                return (TP) FloatTuple.of(values[0], values[1], values[2]);

            case 4:
                return (TP) FloatTuple.of(values[0], values[1], values[2], values[3]);

            case 5:
                return (TP) FloatTuple.of(values[0], values[1], values[2], values[3], values[4]);

            case 6:
                return (TP) FloatTuple.of(values[0], values[1], values[2], values[3], values[4], values[5]);

            case 7:
                return (TP) FloatTuple.of(values[0], values[1], values[2], values[3], values[4], values[5], values[6]);

            case 8:
                return (TP) FloatTuple.of(values[0], values[1], values[2], values[3], values[4], values[5], values[6], values[7]);

            case 9:
                return (TP) FloatTuple.of(values[0], values[1], values[2], values[3], values[4], values[5], values[6], values[7], values[8]);

            default:
                throw new IllegalArgumentException("Too many elements (" + values.length + "). Maximum: 9");
        }
    }

    /**
     * Returns the minimum float value in this tuple.
     * <p>
     * This method finds and returns the smallest float value among all elements
     * in the tuple. For tuples with a single element, returns that element.
     * </p>
     * <p>
     * Comparisons are performed pairwise with {@link Math#min(float, float)}, so any
     * {@code NaN} element causes the result to be {@code NaN}, and {@code -0.0f} is
     * treated as smaller than {@code +0.0f}.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.of(3.0f, 1.0f, 2.0f).min();          // returns 1.0f
     * FloatTuple.of(2.5f, 1.5f).min();                // returns 1.5f
     *
     * // Edge: NaN propagates - any NaN element makes result NaN
     * Float.isNaN(FloatTuple.of(1.0f, Float.NaN).min());           // returns true
     *
     * // Edge: negative infinity is the minimum
     * FloatTuple.of(0.0f, Float.NEGATIVE_INFINITY).min();           // returns Float.NEGATIVE_INFINITY
     *
     * // Edge: empty tuple throws NoSuchElementException
     * FloatTuple.from(new float[0]).min();                        // throws NoSuchElementException
     * }</pre>
     *
     * @return the minimum float value in this tuple
     * @throws NoSuchElementException if the tuple is empty
     * @see #max()
     * @see #lowerMedian()
     * @see Math#min(float, float)
     */
    public float min() throws NoSuchElementException {
        final float[] a = elements();

        if (a.length == 0) {
            throw new NoSuchElementException("Cannot compute min() for an empty tuple");
        }

        return N.min(a);
    }

    /**
     * Returns the maximum float value in this tuple.
     * <p>
     * This method finds and returns the largest float value among all elements
     * in the tuple. For tuples with a single element, returns that element.
     * </p>
     * <p>
     * Comparisons are performed pairwise with {@link Math#max(float, float)}, so any
     * {@code NaN} element causes the result to be {@code NaN}, and {@code +0.0f} is
     * treated as larger than {@code -0.0f}.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.of(3.0f, 1.0f, 2.0f).max();          // returns 3.0f
     * FloatTuple.of(1.5f, 2.5f).max();                // returns 2.5f
     *
     * // Edge: NaN propagates - any NaN element makes result NaN
     * Float.isNaN(FloatTuple.of(1.0f, Float.NaN).max());           // returns true
     *
     * // Edge: positive infinity is the maximum
     * FloatTuple.of(1.0f, Float.POSITIVE_INFINITY).max();           // returns Float.POSITIVE_INFINITY
     *
     * // Edge: empty tuple throws NoSuchElementException
     * FloatTuple.from(new float[0]).max();                        // throws NoSuchElementException
     * }</pre>
     *
     * @return the maximum float value in this tuple
     * @throws NoSuchElementException if the tuple is empty
     * @see #min()
     * @see #lowerMedian()
     * @see Math#max(float, float)
     */
    public float max() throws NoSuchElementException {
        final float[] a = elements();

        if (a.length == 0) {
            throw new NoSuchElementException("Cannot compute max() for an empty tuple");
        }

        return N.max(a);
    }

    /**
     * Returns the sum of all float values in this tuple.
     * <p>
     * For an empty tuple, returns {@code 0.0f}. If any element is {@code NaN},
     * the result is {@code NaN}. Infinities follow standard IEEE-754 addition rules
     * (e.g. {@code +INF + -INF} produces {@code NaN}).
     * </p>
     * <p>
     * For arities two and above, elements are accumulated in {@code double} precision with compensated
     * (Kahan-Babuska / Neumaier) summation, exactly as {@link N#sum(float...)} does, and the final result is
     * narrowed to {@code float}. This can differ from plain left-to-right {@code float} addition such as
     * {@code _1 + _2 + ...} and generally reduces rounding error: {@code FloatTuple.of(1.0f, 1.0E38f, -1.0E38f).sum()}
     * is {@code 1.0f}, whereas {@code 1.0f + 1.0E38f + -1.0E38f} is {@code 0.0f}.
     * Narrowing the compensated {@code double} total to {@code float} is a second rounding, so even without
     * cancellation the result is not always the correctly rounded {@code float} sum:
     * {@code FloatTuple.of(1.0f, 0x1p-24f, 0x1p-60f).sum()} is {@code 1.0f}, although the exact total rounds to
     * {@code 1.0000001f}.
     * A total too large in magnitude for {@code float} narrows to an infinity:
     * {@code FloatTuple.of(Float.MAX_VALUE, Float.MAX_VALUE).sum()} is {@code Infinity}.
     * The sign of a zero result is not preserved at arity two or above:
     * {@code FloatTuple.of(-0.0f, -0.0f).sum()} is {@code +0.0f}, whereas plain IEEE-754 addition of two
     * negative zeros yields {@code -0.0f}.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.of(1.0f, 2.0f, 3.0f).sum();          // returns 6.0f
     * FloatTuple.of(1.5f, 2.5f).sum();                // returns 4.0f
     *
     * // Edge: empty tuple returns 0.0f (no exception)
     * FloatTuple.from(new float[0]).sum();            // returns 0.0f
     *
     * // Edge: NaN propagates through sum
     * Float.isNaN(FloatTuple.of(1.0f, Float.NaN).sum());           // returns true
     *
     * // Edge: infinity
     * FloatTuple.of(1.0f, Float.POSITIVE_INFINITY).sum();          // returns Float.POSITIVE_INFINITY
     * }</pre>
     *
     * @return the sum of all float values in this tuple, or {@code 0.0f} if empty
     * @see #average()
     */
    public float sum() {
        final float[] a = elements();

        return a.length == 0 ? 0.0f : (float) sumToDouble(a);
    }

    /**
     * Returns the arithmetic mean of all float values in this tuple.
     * <p>
     * The computation uses {@code double} precision, and the returned {@code OptionalDouble} is empty
     * if this tuple has no elements. If any element is {@code NaN}, the mean is {@code NaN}.
     * Infinities follow standard IEEE-754 rules.
     * </p>
     * <p>
     * Widening each {@code float} to {@code double} preserves its actual binary value, not the decimal
     * spelling used to create it. For example, {@code FloatTuple.of(0.1f).average().getAsDouble()}
     * is {@code 0.10000000149011612}, not {@code 0.1d}. The result is not narrowed back to {@code float}.
     * </p>
     * <p>
     * Unlike {@link #sum()}, the mean is not reported as infinity merely because the total exceeds the
     * {@code float} range: {@code FloatTuple.of(Float.MAX_VALUE, Float.MAX_VALUE)} has a {@code sum()} of
     * {@code Infinity} but its {@code average()} contains {@code 3.4028234663852886E38}. As with {@code sum()},
     * the sign of a zero result is not preserved at arity two or above.
     * The mean divides the same compensated {@code double} total that {@code sum()} narrows, as
     * {@link N#average(float...)} does: {@code FloatTuple.of(1.0f, 1.0E38f, -1.0E38f).average()} contains
     * {@code 0.3333333333333333}.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.of(1.0f, 2.0f, 3.0f).average();      // returns OptionalDouble.of(2.0)
     * FloatTuple.of(1.0f, 2.0f).average();            // returns OptionalDouble.of(1.5)
     *
     * // Edge: empty tuple returns an empty OptionalDouble
     * FloatTuple.from(new float[0]).average();        // returns OptionalDouble.empty()
     *
     * // Edge: NaN propagates - result is Double NaN
     * Double.isNaN(FloatTuple.of(1.0f, Float.NaN).average().getAsDouble());      // returns true
     *
     * // Edge: infinity
     * FloatTuple.of(1.0f, Float.POSITIVE_INFINITY).average();      // returns OptionalDouble.of(Double.POSITIVE_INFINITY)
     * }</pre>
     *
     * @return the average of all float values in this tuple as an {@code OptionalDouble}, or an empty {@code OptionalDouble} if this tuple is empty
     * @see #sum()
     */
    public OptionalDouble average() {
        final float[] a = elements();

        return a.length == 0 ? OptionalDouble.empty() : OptionalDouble.of(sumToDouble(a) / a.length);
    }

    /**
     * Returns the conventional statistical median of this tuple as a {@code double}.
     * <p>
     * Elements are ordered with {@link Float#compare(float, float)} semantics ({@code NaN} largest;
     * {@code -0.0f} less than {@code +0.0f}). For an odd arity, this is the middle value when sorted.
     * For an even arity, this is the arithmetic mean of the two middle values. That differs from
     * {@link #lowerMedian()}, which returns a {@code float} and, for even arities, only the lower
     * middle element.
     * </p>
     * <p>
     * The even-arity mean is IEEE-754 arithmetic, so a tuple whose two middle values are
     * {@code +Infinity} and {@code -Infinity} yields {@code NaN} even though neither {@link #min()} nor
     * {@link #max()} is {@code NaN} for that tuple. (A tuple that actually contains {@code NaN}
     * propagates it through {@code min()} and {@code max()} instead, while {@code median()} orders it
     * last and may not select it at all.)
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.FloatTuple3 t3 = FloatTuple.of(30.0f, 10.0f, 20.0f);
     * double median = t3.median();   // 20.0
     *
     * FloatTuple.FloatTuple4 t4 = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f);
     * double evenMedian = t4.median();   // 2.5 (mean of 2.0f and 3.0f)
     *
     * FloatTuple.FloatTuple2 pair = FloatTuple.of(10.0f, 30.0f);
     * double pairMedian = pair.median();   // 20.0
     *
     * FloatTuple.FloatTuple1 single = FloatTuple.of(7.0f);
     * double singleMedian = single.median();   // 7.0
     *
     * FloatTuple<?> empty = FloatTuple.from(new float[0]);
     * // empty.median();   // throws NoSuchElementException
     * }</pre>
     *
     * @return the statistical median as a {@code double}
     * @throws NoSuchElementException if the tuple is empty
     * @see #lowerMedian()
     */
    public double median() throws NoSuchElementException {
        final float[] a = toArray();

        if (a.length == 0) {
            throw new NoSuchElementException("Cannot compute median() for an empty tuple");
        }

        // Sort the detached copy directly instead of retaining a cache and copying it again for selection.
        java.util.Arrays.sort(a);
        final int middle = a.length / 2;

        return a.length % 2 == 0 ? ((double) a[middle - 1] + a[middle]) / 2d : a[middle];
    }

    /**
     * Returns the lower median of this tuple as a {@code float}.
     * <p>
     * Ordering uses {@link Float#compare(float, float)} ({@code NaN} largest; {@code -0.0f} less than
     * {@code +0.0f}). For an odd arity, this is the middle value when sorted. For an even arity, this is
     * the lower of the two middle values (not their average). Prefer {@link #median()} for the
     * conventional statistical median as a {@code double}.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * // Odd number of elements - returns middle value in sorted order
     * FloatTuple.FloatTuple3 tuple3 = FloatTuple.of(30.0f, 10.0f, 20.0f);
     * float median = tuple3.lowerMedian();   // 20.0f (sorted: 10.0f, 20.0f, 30.0f)
     *
     * // Even number of elements - returns lower middle value
     * FloatTuple.FloatTuple4 tuple4 = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f);
     * float median2 = tuple4.lowerMedian();   // 2.0f
     *
     * // NaN sorts as the largest value (Float.compare semantics)
     * FloatTuple.FloatTuple3 nanTuple = FloatTuple.of(1.0f, Float.NaN, 2.0f);
     * float medNaN = nanTuple.lowerMedian();   // 2.0f
     *
     * // Empty tuple throws NoSuchElementException
     * FloatTuple<?> empty = FloatTuple.from(new float[0]);
     * // empty.lowerMedian();   // throws NoSuchElementException
     * }</pre>
     *
     * @return the lower-median element (middle when sorted for odd arity; lower-middle for even arity)
     * @throws NoSuchElementException if the tuple is empty
     * @see #min()
     * @see #max()
     * @see #median()
     * @see N#lowerMedian(float...)
     */
    public float lowerMedian() throws NoSuchElementException {
        final float[] a = toArray();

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
     * (1.0f, 2.0f, 3.0f) becomes (3.0f, 2.0f, 1.0f) when reversed.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.FloatTuple3 t = FloatTuple.of(1.0f, 2.0f, 3.0f);
     * FloatTuple.FloatTuple3 r = t.reversed();
     * assert r._1 == 3.0f;
     * assert r._3 == 1.0f;
     *
     * // Original is unchanged
     * assert t._1 == 1.0f;
     *
     * // Edge: single-element tuple reversed is the same element
     * assert FloatTuple.of(5.0f).reversed()._1 == 5.0f;
     *
     * // Edge: empty tuple reverses to itself
     * FloatTuple.from(new float[0]).reversed().arity(); // returns 0
     * }</pre>
     *
     * @return a tuple of the same arity with the elements in reverse order
     */
    public abstract TP reversed();

    /**
     * Checks if this tuple contains the specified float value.
     * <p>
     * This method performs a linear search through all elements in the tuple to determine
     * if any element matches the specified value. Returns {@code true} if at least one
     * element equals the search value, {@code false} otherwise.
     * </p>
     * <p>
     * Comparisons follow {@link Float#compare(float, float)} semantics: {@code NaN} is
     * considered equal to {@code NaN}, and {@code +0.0f} and {@code -0.0f} are not considered equal.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.of(1.0f, 2.0f, 3.0f).contains(2.0f);  // returns true
     * FloatTuple.of(1.0f, 2.0f, 3.0f).contains(5.0f);  // returns false
     *
     * // Edge: NaN is found when NaN is present (Float.compare semantics: NaN == NaN)
     * FloatTuple.of(1.0f, Float.NaN).contains(Float.NaN);          // returns true
     *
     * // Edge: empty tuple never contains any value
     * FloatTuple.from(new float[0]).contains(0.0f);               // returns false
     * }</pre>
     *
     * @param value the float value to search for
     * @return {@code true} if the value is found in this tuple, {@code false} otherwise
     * @see Float#compare(float, float)
     */
    public abstract boolean contains(float value);

    /**
     * Returns a new array containing all elements of this tuple.
     * <p>
     * Creates and returns a new array containing all elements of this tuple in order. Changes to the
     * returned array do not affect the tuple because tuples are immutable.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * float[] a = FloatTuple.of(1.0f, 2.0f, 3.0f).toArray();
     * assert a.length == 3;
     * assert a[0] == 1.0f;
     *
     * // Mutating the returned array does not affect the tuple
     * FloatTuple.FloatTuple2 t = FloatTuple.of(1.0f, 2.0f);
     * float[] copy = t.toArray();
     * copy[0] = 99.0f;
     * assert t._1 == 1.0f;
     *
     * // Edge: empty tuple returns a zero-length array (not null)
     * assert FloatTuple.from(new float[0]).toArray().length == 0;
     *
     * // Edge: single element
     * assert Float.isNaN(FloatTuple.of(Float.NaN).toArray()[0]); // NaN element is preserved
     * }</pre>
     *
     * @return a new float array containing all tuple elements
     * @see #toList()
     * @see #stream()
     */
    public float[] toArray() {
        return elements().clone();
    }

    /**
     * Returns a new FloatList containing all elements of this tuple.
     * <p>
     * This method converts the tuple into a mutable FloatList. The returned list is a new
     * instance, and modifications to it will not affect the original tuple.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatList list = FloatTuple.of(1.0f, 2.0f, 3.0f).toList();
     * list.size();                                     // returns 3
     * list.get(0);                                     // returns 1.0f
     *
     * // Mutating the returned list does not affect the tuple
     * FloatTuple.FloatTuple2 t = FloatTuple.of(1.5f, 2.5f);
     * FloatList l = t.toList();
     * l.add(4.0f);                                    // modifies the copy, not the tuple
     * t.arity();                                      // still returns 2
     *
     * // Edge: empty tuple returns an empty list (not null)
     * FloatTuple.from(new float[0]).toList().size(); // returns 0
     *
     * // Edge: NaN element is preserved in the list
     * Float.isNaN(FloatTuple.of(Float.NaN).toList().get(0));        // returns true
     * }</pre>
     *
     * @return a new FloatList containing all tuple elements
     * @see #toArray()
     * @see #stream()
     */
    public FloatList toList() {
        return FloatList.of(toArray());
    }

    /**
     * Performs the given action for each element in this tuple, in order from
     * {@code _1} to the highest-indexed field.
     * <p>
     * This method iterates through all elements in the tuple in order, applying the specified
     * consumer action to each element. The action is performed for its side effects only.
     * For an empty tuple this method returns immediately without invoking the consumer.
     * </p>
     *
     * <p>If the action throws, the exception is propagated immediately and the remaining elements
     * are not visited. An empty tuple invokes no action, but still rejects a {@code null} action.</p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * // Collect elements into a list in encounter order
     * FloatList collected = FloatList.of();
     * FloatTuple.of(1.0f, 2.0f, 3.0f).forEach(collected::add); // adds each value to collected
     * collected.size();                                        // returns 3
     * collected.get(0);                                        // returns 1.0f
     *
     * // Action receives elements left-to-right
     * FloatTuple.of(1.5f, 2.5f).forEach(f -> System.out.print(f + " ")); // prints "1.5 2.5 "
     *
     * // Edge: empty tuple - action is never invoked
     * FloatList empty = FloatList.of();
     * FloatTuple.from(new float[0]).forEach(empty::add); // action not invoked (empty tuple)
     * empty.size();                                      // returns 0
     *
     * // Edge: NaN element is passed to the action as-is
     * FloatList nanList = FloatList.of();
     * FloatTuple.of(Float.NaN).forEach(nanList::add); // adds the NaN element to nanList
     * Float.isNaN(nanList.get(0));                    // returns true
     * }</pre>
     *
     * @param <E> the type of exception that may be thrown by the action
     * @param action the action to be performed for each element; must not be {@code null}
     * @throws IllegalArgumentException if {@code action} is {@code null}
     * @throws E if {@code action} throws while processing a tuple element
     * @see #stream()
     */
    public <E extends Exception> void forEach(final Throwables.FloatConsumer<E> action) throws IllegalArgumentException, E {
        N.checkArgNotNull(action, cs.action);

        for (final float element : elements()) {
            action.accept(element);
        }
    }

    /**
     * Returns a FloatStream of all elements in this tuple.
     * <p>
     * This method creates a sequential FloatStream with all elements from the tuple.
     * The stream provides a functional programming interface for processing the tuple elements
     * through operations like filter, map, and reduce.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.of(1.0f, 2.0f, 3.0f).stream().sum();                   // returns 6.0
     * FloatTuple.of(1.5f, 2.5f).stream().filter(f -> f > 2.0f).count(); // returns 1
     *
     * // Edge: empty tuple produces an empty stream
     * FloatTuple.from(new float[0]).stream().count();             // returns 0
     *
     * // Edge: NaN element is streamed as-is
     * FloatTuple.of(Float.NaN).stream().count();                    // returns 1
     * }</pre>
     *
     * @return a FloatStream containing all tuple elements
     * @see #toArray()
     * @see #toList()
     */
    public FloatStream stream() {
        final float[] a = elements;

        return FloatStream.of(a != null ? a : toArray());
    }

    /**
     * Returns a hash code value for this tuple.
     * <p>
     * The hash code is computed from the contents of the tuple's elements using
     * {@link Float#hashCode(float)} for each element (which is bit-pattern based,
     * so {@code +0.0f} and {@code -0.0f} hash differently and {@code NaN} hashes
     * to a single canonical value). Tuples with identical elements in the same
     * order have the same hash code. This implementation is consistent with
     * {@link #equals(Object)}.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * // Equal tuples have equal hash codes
     * assert FloatTuple.of(1.0f, 2.0f).hashCode() == FloatTuple.of(1.0f, 2.0f).hashCode(); // returns true
     *
     * // Edge: NaN hashes to a canonical non-zero value
     * assert FloatTuple.of(Float.NaN).hashCode() == FloatTuple.of(Float.NaN).hashCode(); // returns true
     *
     * // Edge: empty tuple has a stable hash code
     * assert FloatTuple.from(new float[0]).hashCode() == FloatTuple.from(new float[0]).hashCode(); // returns true
     * }</pre>
     *
     * @return a hash code value for this tuple
     * @see #equals(Object)
     */
    @Override
    public int hashCode() {
        final float[] a = elements();

        if (a.length == 0) {
            return 1;
        }

        int result = Float.hashCode(a[0]);

        for (int i = 1; i < a.length; i++) {
            result = 31 * result + Float.hashCode(a[i]);
        }

        return result;
    }

    /**
     * Compares this tuple to the specified object for equality.
     * <p>
     * Two tuples are considered equal if and only if:
     * </p>
     * <ul>
     * <li>They are of the exact same runtime class (e.g., both {@code FloatTuple.FloatTuple2});
     *     a {@code FloatTuple1} is never equal to a {@code FloatTuple2}, regardless of element values</li>
     * <li>They contain the same elements in the same order</li>
     * </ul>
     * <p>
     * Element comparisons follow {@link Float#compare(float, float)} semantics:
     * {@code NaN} is treated as equal to {@code NaN}, and {@code +0.0f} is not equal to {@code -0.0f}.
     * This method adheres to the general contract of {@link Object#equals(Object)}.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * // Same arity and same element values
     * FloatTuple.of(1.0f, 2.0f).equals(FloatTuple.of(1.0f, 2.0f));   // returns true
     *
     * // Different element order - not equal
     * FloatTuple.of(1.0f, 2.0f).equals(FloatTuple.of(2.0f, 1.0f));   // returns false
     *
     * // Edge: different arity - never equal even if elements overlap
     * FloatTuple.of(1.0f).equals(FloatTuple.of(1.0f, 0.0f));          // returns false
     *
     * // Edge: NaN is equal to NaN (Float.compare semantics)
     * FloatTuple.of(Float.NaN).equals(FloatTuple.of(Float.NaN));       // returns true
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
            return N.equals(elements(), ((FloatTuple<?>) obj).elements());
        }
    }

    /**
     * Returns a string representation of this tuple in the form {@code "()"} for an empty tuple
     * or {@code "(e1, e2, ...)"} for a non-empty tuple, with elements separated by {@code ", "}.
     * <p>The arity-specific subclasses override this method with an equivalent specialized implementation.</p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.of(1.0f, 2.0f, 3.0f).toString();   // returns "(1.0, 2.0, 3.0)"
     * FloatTuple.from(new float[0]).toString();   // returns "()"
     * }</pre>
     *
     * @return a string representation of this tuple
     */
    @Override
    public String toString() {
        final float[] a = elements();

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
     * Returns the internal array containing all float elements in this tuple.
     * <p><b>&#9888;&#65039; Warning:</b> The returned array is the internal representation of this tuple.
     * Modifying the returned array will compromise the immutability of this tuple.
     * Use {@link #toArray()} instead if you need an array that can be safely modified.
     * </p>
     *
     * @return the internal array of float elements
     */
    abstract float[] elements();

    /**
     * Computes the compensated (Kahan-Babuska / Neumaier) sum in {@code double} precision without allocating a
     * temporary {@code float[]}, mirroring abacus-common's {@code N.compensatedSum(float[])} that backs
     * {@link N#sum(float...)} and {@link N#average(float...)}, so the results are bit-identical (apart from the unspecified
     * bit pattern of a {@code NaN} result). Up to nine finite
     * {@code float} values cannot overflow a {@code double}, so a non-finite total arises only from non-finite
     * elements, and then the plain IEEE-754 sum of the elements ({@code simpleSum}) is the result.
     */
    private static double sumToDouble(final float[] a) {
        double simpleSum = 0.0d;
        double sum = 0.0d;
        double correction = 0.0d;

        for (final float v : a) {
            final double dv = v;
            simpleSum += dv;
            final double next = sum + dv;
            correction -= Math.abs(sum) >= Math.abs(dv) ? (sum - next) + dv : (dv - next) + sum;
            sum = next;
        }

        return Double.isFinite(simpleSum) ? sum - correction : simpleSum;
    }

    private static double sumToDouble(final float _1, final float _2, final float _3) {
        final double simpleSum = 0.0d + _1 + _2 + _3;
        if (!Double.isFinite(simpleSum)) {
            return simpleSum;
        }
        double sum = 0.0d + _1;
        double correction = 0.0d;
        double dv, next;
        dv = _2;
        next = sum + dv;
        correction -= Math.abs(sum) >= Math.abs(dv) ? (sum - next) + dv : (dv - next) + sum;
        sum = next;
        dv = _3;
        next = sum + dv;
        correction -= Math.abs(sum) >= Math.abs(dv) ? (sum - next) + dv : (dv - next) + sum;
        sum = next;
        return sum - correction;
    }

    private static double sumToDouble(final float _1, final float _2, final float _3, final float _4) {
        final double simpleSum = 0.0d + _1 + _2 + _3 + _4;
        if (!Double.isFinite(simpleSum)) {
            return simpleSum;
        }
        double sum = 0.0d + _1;
        double correction = 0.0d;
        double dv, next;
        dv = _2;
        next = sum + dv;
        correction -= Math.abs(sum) >= Math.abs(dv) ? (sum - next) + dv : (dv - next) + sum;
        sum = next;
        dv = _3;
        next = sum + dv;
        correction -= Math.abs(sum) >= Math.abs(dv) ? (sum - next) + dv : (dv - next) + sum;
        sum = next;
        dv = _4;
        next = sum + dv;
        correction -= Math.abs(sum) >= Math.abs(dv) ? (sum - next) + dv : (dv - next) + sum;
        sum = next;
        return sum - correction;
    }

    private static double sumToDouble(final float _1, final float _2, final float _3, final float _4, final float _5) {
        final double simpleSum = 0.0d + _1 + _2 + _3 + _4 + _5;
        if (!Double.isFinite(simpleSum)) {
            return simpleSum;
        }
        double sum = 0.0d + _1;
        double correction = 0.0d;
        double dv, next;
        dv = _2;
        next = sum + dv;
        correction -= Math.abs(sum) >= Math.abs(dv) ? (sum - next) + dv : (dv - next) + sum;
        sum = next;
        dv = _3;
        next = sum + dv;
        correction -= Math.abs(sum) >= Math.abs(dv) ? (sum - next) + dv : (dv - next) + sum;
        sum = next;
        dv = _4;
        next = sum + dv;
        correction -= Math.abs(sum) >= Math.abs(dv) ? (sum - next) + dv : (dv - next) + sum;
        sum = next;
        dv = _5;
        next = sum + dv;
        correction -= Math.abs(sum) >= Math.abs(dv) ? (sum - next) + dv : (dv - next) + sum;
        sum = next;
        return sum - correction;
    }

    private static double sumToDouble(final float _1, final float _2, final float _3, final float _4, final float _5, final float _6) {
        final double simpleSum = 0.0d + _1 + _2 + _3 + _4 + _5 + _6;
        if (!Double.isFinite(simpleSum)) {
            return simpleSum;
        }
        double sum = 0.0d + _1;
        double correction = 0.0d;
        double dv, next;
        dv = _2;
        next = sum + dv;
        correction -= Math.abs(sum) >= Math.abs(dv) ? (sum - next) + dv : (dv - next) + sum;
        sum = next;
        dv = _3;
        next = sum + dv;
        correction -= Math.abs(sum) >= Math.abs(dv) ? (sum - next) + dv : (dv - next) + sum;
        sum = next;
        dv = _4;
        next = sum + dv;
        correction -= Math.abs(sum) >= Math.abs(dv) ? (sum - next) + dv : (dv - next) + sum;
        sum = next;
        dv = _5;
        next = sum + dv;
        correction -= Math.abs(sum) >= Math.abs(dv) ? (sum - next) + dv : (dv - next) + sum;
        sum = next;
        dv = _6;
        next = sum + dv;
        correction -= Math.abs(sum) >= Math.abs(dv) ? (sum - next) + dv : (dv - next) + sum;
        sum = next;
        return sum - correction;
    }

    private static double sumToDouble(final float _1, final float _2, final float _3, final float _4, final float _5, final float _6, final float _7) {
        final double simpleSum = 0.0d + _1 + _2 + _3 + _4 + _5 + _6 + _7;
        if (!Double.isFinite(simpleSum)) {
            return simpleSum;
        }
        double sum = 0.0d + _1;
        double correction = 0.0d;
        double dv, next;
        dv = _2;
        next = sum + dv;
        correction -= Math.abs(sum) >= Math.abs(dv) ? (sum - next) + dv : (dv - next) + sum;
        sum = next;
        dv = _3;
        next = sum + dv;
        correction -= Math.abs(sum) >= Math.abs(dv) ? (sum - next) + dv : (dv - next) + sum;
        sum = next;
        dv = _4;
        next = sum + dv;
        correction -= Math.abs(sum) >= Math.abs(dv) ? (sum - next) + dv : (dv - next) + sum;
        sum = next;
        dv = _5;
        next = sum + dv;
        correction -= Math.abs(sum) >= Math.abs(dv) ? (sum - next) + dv : (dv - next) + sum;
        sum = next;
        dv = _6;
        next = sum + dv;
        correction -= Math.abs(sum) >= Math.abs(dv) ? (sum - next) + dv : (dv - next) + sum;
        sum = next;
        dv = _7;
        next = sum + dv;
        correction -= Math.abs(sum) >= Math.abs(dv) ? (sum - next) + dv : (dv - next) + sum;
        sum = next;
        return sum - correction;
    }

    private static double sumToDouble(final float _1, final float _2, final float _3, final float _4, final float _5, final float _6, final float _7,
            final float _8) {
        final double simpleSum = 0.0d + _1 + _2 + _3 + _4 + _5 + _6 + _7 + _8;
        if (!Double.isFinite(simpleSum)) {
            return simpleSum;
        }
        double sum = 0.0d + _1;
        double correction = 0.0d;
        double dv, next;
        dv = _2;
        next = sum + dv;
        correction -= Math.abs(sum) >= Math.abs(dv) ? (sum - next) + dv : (dv - next) + sum;
        sum = next;
        dv = _3;
        next = sum + dv;
        correction -= Math.abs(sum) >= Math.abs(dv) ? (sum - next) + dv : (dv - next) + sum;
        sum = next;
        dv = _4;
        next = sum + dv;
        correction -= Math.abs(sum) >= Math.abs(dv) ? (sum - next) + dv : (dv - next) + sum;
        sum = next;
        dv = _5;
        next = sum + dv;
        correction -= Math.abs(sum) >= Math.abs(dv) ? (sum - next) + dv : (dv - next) + sum;
        sum = next;
        dv = _6;
        next = sum + dv;
        correction -= Math.abs(sum) >= Math.abs(dv) ? (sum - next) + dv : (dv - next) + sum;
        sum = next;
        dv = _7;
        next = sum + dv;
        correction -= Math.abs(sum) >= Math.abs(dv) ? (sum - next) + dv : (dv - next) + sum;
        sum = next;
        dv = _8;
        next = sum + dv;
        correction -= Math.abs(sum) >= Math.abs(dv) ? (sum - next) + dv : (dv - next) + sum;
        sum = next;
        return sum - correction;
    }

    private static double sumToDouble(final float _1, final float _2, final float _3, final float _4, final float _5, final float _6, final float _7,
            final float _8, final float _9) {
        final double simpleSum = 0.0d + _1 + _2 + _3 + _4 + _5 + _6 + _7 + _8 + _9;
        if (!Double.isFinite(simpleSum)) {
            return simpleSum;
        }
        double sum = 0.0d + _1;
        double correction = 0.0d;
        double dv, next;
        dv = _2;
        next = sum + dv;
        correction -= Math.abs(sum) >= Math.abs(dv) ? (sum - next) + dv : (dv - next) + sum;
        sum = next;
        dv = _3;
        next = sum + dv;
        correction -= Math.abs(sum) >= Math.abs(dv) ? (sum - next) + dv : (dv - next) + sum;
        sum = next;
        dv = _4;
        next = sum + dv;
        correction -= Math.abs(sum) >= Math.abs(dv) ? (sum - next) + dv : (dv - next) + sum;
        sum = next;
        dv = _5;
        next = sum + dv;
        correction -= Math.abs(sum) >= Math.abs(dv) ? (sum - next) + dv : (dv - next) + sum;
        sum = next;
        dv = _6;
        next = sum + dv;
        correction -= Math.abs(sum) >= Math.abs(dv) ? (sum - next) + dv : (dv - next) + sum;
        sum = next;
        dv = _7;
        next = sum + dv;
        correction -= Math.abs(sum) >= Math.abs(dv) ? (sum - next) + dv : (dv - next) + sum;
        sum = next;
        dv = _8;
        next = sum + dv;
        correction -= Math.abs(sum) >= Math.abs(dv) ? (sum - next) + dv : (dv - next) + sum;
        sum = next;
        dv = _9;
        next = sum + dv;
        correction -= Math.abs(sum) >= Math.abs(dv) ? (sum - next) + dv : (dv - next) + sum;
        sum = next;
        return sum - correction;
    }

    /**
     * An empty {@code FloatTuple} (arity 0).
     * <p>
     * This type is {@code public} so pattern-matching {@code switch} expressions over the {@code sealed}
     * {@link FloatTuple} hierarchy can be exhaustive without a {@code default} branch, while its constructor
     * remains package-private; callers obtain the shared instance via {@link #from(float[])} with a
     * {@code null} or zero-length array (deprecated). Aggregate contracts for the empty instance:
     * {@link #sum()} is {@code 0.0f}, {@link #average()} is empty, and
     * {@link #min()}, {@link #max()}, {@link #lowerMedian()}, and {@link #median()} throw
     * {@link NoSuchElementException}. {@link #reversed()} returns this same instance.
     * </p>
     */
    public static final class FloatTuple0 extends FloatTuple<FloatTuple0> {

        /** The shared empty float tuple. */
        private static final FloatTuple0 EMPTY = new FloatTuple0();

        /**
         * Package-private constructor for internal use.
         */
        FloatTuple0() {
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
         * Returns the minimum value in this tuple.
         * Since this tuple is empty, this method always throws an exception.
         *
         * @return never returns normally
         * @throws NoSuchElementException always, because the tuple is empty
         */
        @Override
        public float min() throws NoSuchElementException {
            throw new NoSuchElementException("Cannot compute min() for an empty tuple");
        }

        /**
         * Returns the maximum value in this tuple.
         * Since this tuple is empty, this method always throws an exception.
         *
         * @return never returns normally
         * @throws NoSuchElementException always, because the tuple is empty
         */
        @Override
        public float max() throws NoSuchElementException {
            throw new NoSuchElementException("Cannot compute max() for an empty tuple");
        }

        /**
         * Returns the sum of all elements in this tuple.
         * For an empty tuple, the sum is {@code 0.0f}.
         *
         * @return {@code 0.0f}
         */
        @Override
        public float sum() {
            return 0;
        }

        /**
         * Returns the average of all elements in this tuple.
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
         * Returns the lower median value in this tuple.
         * Since this tuple is empty, this method always throws an exception.
         *
         * @return never returns normally
         * @throws NoSuchElementException always, because the tuple is empty
         */
        @Override
        public float lowerMedian() throws NoSuchElementException {
            throw new NoSuchElementException("Cannot compute lowerMedian() for an empty tuple");
        }

        /**
         * Returns this empty tuple instance.
         * Since this tuple has no elements, reversing has no effect.
         *
         * @return this {@code FloatTuple0} instance
         */
        @Override
        public FloatTuple0 reversed() {
            return this;
        }

        /**
         * Checks if this tuple contains the specified float value.
         * Since this tuple is empty, this method always returns {@code false}.
         *
         * @param value the float value to search for
         * @return {@code false} always, because the tuple is empty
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
         * Returns a string representation of this empty tuple.
         *
         * @return {@code "()"}
         */
        @Override
        public String toString() {
            return "()";
        }

        /**
         * Returns the shared empty float array.
         *
         * @return an empty float array
         */
        @Override
        float[] elements() {
            return N.EMPTY_FLOAT_ARRAY;
        }
    }

    /**
     * A {@code FloatTuple} containing exactly one {@code float} element.
     * <p>
     * The value is the public final field {@code _1}. Aggregates such as {@link #min()},
     * {@link #max()}, {@link #median()}, {@link #lowerMedian()}, {@link #sum()}, and {@link #average()} all reflect
     * that single element.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.FloatTuple1 tuple = FloatTuple.of(42.0f);
     * float value = tuple._1;   // 42.0f
     * float min = tuple.min();  // 42.0f (single element)
     * float max = tuple.max();  // 42.0f (single element)
     * }</pre>
     */
    public static final class FloatTuple1 extends FloatTuple<FloatTuple1> {

        /** The single float value in this tuple. */
        public final float _1;

        /**
         * Package-private no-arg constructor; the element is initialized to {@code 0.0f}.
         */
        FloatTuple1() {
            this(0);
        }

        /**
         * Package-private constructor creating a tuple with the specified element.
         *
         * @param _1 the float value to store in the tuple
         */
        FloatTuple1(final float _1) {
            this._1 = _1;
        }

        /**
         * Returns the number of elements in this tuple, which is always 1.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(3.0f).arity();                     // returns 1
         * FloatTuple.of(Float.NaN).arity();                // returns 1
         *
         * // Edge: arity is always 1 regardless of value
         * FloatTuple.of(Float.POSITIVE_INFINITY).arity();  // returns 1
         *
         * // Edge: compare to empty tuple arity
         * FloatTuple.from(new float[0]).arity();         // returns 0
         * }</pre>
         *
         * @return 1
         */
        @Override
        public int arity() {
            return 1;
        }

        /**
         * Returns the minimum value in this tuple, which is the single element.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(3.0f).min();                       // returns 3.0f
         * FloatTuple.of(-1.5f).min();                      // returns -1.5f
         *
         * // Edge: NaN - single-element min is the element itself
         * Float.isNaN(FloatTuple.of(Float.NaN).min());     // returns true
         *
         * // Edge: infinity
         * FloatTuple.of(Float.NEGATIVE_INFINITY).min();    // returns Float.NEGATIVE_INFINITY
         * }</pre>
         *
         * @return the value of {@code _1}
         */
        @Override
        public float min() {
            return _1;
        }

        /**
         * Returns the maximum value in this tuple, which is the single element.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(3.0f).max();                       // returns 3.0f
         * FloatTuple.of(-1.5f).max();                      // returns -1.5f
         *
         * // Edge: NaN - single-element max is the element itself
         * Float.isNaN(FloatTuple.of(Float.NaN).max());     // returns true
         *
         * // Edge: infinity
         * FloatTuple.of(Float.POSITIVE_INFINITY).max();    // returns Float.POSITIVE_INFINITY
         * }</pre>
         *
         * @return the value of {@code _1}
         */
        @Override
        public float max() {
            return _1;
        }

        /**
         * Returns the sum of elements in this tuple, which is the single element.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple1 t = FloatTuple.of(2.5f);
         * float s = t.sum();   // returns 2.5f
         *
         * FloatTuple.FloatTuple1 neg = FloatTuple.of(-3.0f);
         * float ns = neg.sum();   // returns -3.0f
         *
         * FloatTuple.FloatTuple1 inf = FloatTuple.of(Float.POSITIVE_INFINITY);
         * float is = inf.sum();   // returns Float.POSITIVE_INFINITY
         *
         * FloatTuple.FloatTuple1 nan = FloatTuple.of(Float.NaN);
         * float ns2 = nan.sum();   // returns NaN
         * }</pre>
         *
         * @return the value of {@code _1}
         */
        @Override
        public float sum() {
            return _1;
        }

        /**
         * Returns the average of elements in this tuple, which is the single element.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple1 t = FloatTuple.of(4.0f);
         * t.average();   // returns OptionalDouble.of(4.0)
         *
         * FloatTuple.FloatTuple1 neg = FloatTuple.of(-1.0f);
         * neg.average();   // returns OptionalDouble.of(-1.0)
         *
         * FloatTuple.FloatTuple1 inf = FloatTuple.of(Float.POSITIVE_INFINITY);
         * inf.average();   // returns OptionalDouble.of(Double.POSITIVE_INFINITY)
         *
         * FloatTuple.FloatTuple1 nan = FloatTuple.of(Float.NaN);
         * nan.average();   // returns OptionalDouble.of(Double.NaN)
         * }</pre>
         *
         * @return the value of {@code _1} as an {@code OptionalDouble}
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
         * FloatTuple.FloatTuple1 t = FloatTuple.of(42.0f);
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
         * FloatTuple.FloatTuple1 t = FloatTuple.of(7.5f);
         * float median = t.lowerMedian();   // 7.5f
         *
         * // Zero is a valid element
         * FloatTuple.FloatTuple1 zero = FloatTuple.of(0.0f);
         * float medianZero = zero.lowerMedian();   // 0.0f
         *
         * // NaN element: lowerMedian() returns NaN
         * FloatTuple.FloatTuple1 nan = FloatTuple.of(Float.NaN);
         * float medianNaN = nan.lowerMedian();   // NaN
         * }</pre>
         *
         * @return the value of {@code _1}
         */
        @Override
        public float lowerMedian() {
            return _1;
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         * For a single-element tuple, the returned tuple has the same content,
         * but a fresh instance is allocated rather than returning {@code this}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple1 tuple = FloatTuple.of(3.14f);
         * FloatTuple.FloatTuple1 reversed = tuple.reversed();   // returns a new tuple (3.14f)
         * boolean sameInstance = (tuple == reversed);          // returns false
         *
         * FloatTuple.FloatTuple1 neg = FloatTuple.of(-7.5f);
         * FloatTuple.FloatTuple1 negRev = neg.reversed();   // returns a new tuple (-7.5f)
         *
         * FloatTuple.FloatTuple1 nanTuple = FloatTuple.of(Float.NaN);
         * FloatTuple.FloatTuple1 nanRev = nanTuple.reversed();   // returns a new tuple (NaN)
         * }</pre>
         *
         * @return a new {@code FloatTuple1} with the same value as this tuple
         */
        @Override
        public FloatTuple1 reversed() {
            return new FloatTuple1(_1);
        }

        /**
         * Checks if this tuple contains the specified float value.
         * Uses {@link Float#compare(float, float)} semantics, so {@code NaN}
         * matches {@code NaN} and {@code +0.0f} does not match {@code -0.0f}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple1 t = FloatTuple.of(1.5f);
         * boolean found = t.contains(1.5f);     // returns true
         * boolean missing = t.contains(2.0f);   // returns false
         *
         * FloatTuple.FloatTuple1 nanTuple = FloatTuple.of(Float.NaN);
         * boolean nanFound = nanTuple.contains(Float.NaN);   // returns true (NaN matches NaN)
         *
         * FloatTuple.FloatTuple1 infTuple = FloatTuple.of(Float.POSITIVE_INFINITY);
         * boolean infFound = infTuple.contains(Float.POSITIVE_INFINITY);        // returns true
         * boolean negInfMissing = infTuple.contains(Float.NEGATIVE_INFINITY);   // returns false
         * }</pre>
         *
         * @param value the float value to search for
         * @return {@code true} if {@code _1} equals {@code value}, {@code false} otherwise
         */
        @Override
        public boolean contains(final float value) {
            return N.equals(_1, value);
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public <E extends Exception> void forEach(final Throwables.FloatConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1);
        }

        /**
         * Returns a hash code for this tuple based on its single element.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple1 t = FloatTuple.of(1.0f);
         * int h = t.hashCode();   // returns Float.hashCode(1.0f)
         *
         * FloatTuple.FloatTuple1 same = FloatTuple.of(1.0f);
         * boolean sameHash = (t.hashCode() == same.hashCode()); // returns true
         *
         * FloatTuple.FloatTuple1 neg = FloatTuple.of(-1.0f);
         * boolean diffHash = (t.hashCode() != neg.hashCode()); // returns true
         *
         * FloatTuple.FloatTuple1 nanTuple = FloatTuple.of(Float.NaN);
         * int nanHash = nanTuple.hashCode();   // returns Float.hashCode(Float.NaN)
         * }</pre>
         *
         * @return the hash code
         */
        @Override
        public int hashCode() {
            return Float.hashCode(_1);
        }

        /**
         * Compares this tuple to another object for equality.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple1 t1 = FloatTuple.of(2.0f);
         * FloatTuple.FloatTuple1 t2 = FloatTuple.of(2.0f);
         * boolean equal = t1.equals(t2);   // returns true
         *
         * FloatTuple.FloatTuple1 t3 = FloatTuple.of(3.0f);
         * boolean notEqual = t1.equals(t3);   // returns false
         *
         * boolean notSameType = t1.equals(FloatTuple.of(2.0f, 0.0f));   // returns false
         *
         * FloatTuple.FloatTuple1 nanA = FloatTuple.of(Float.NaN);
         * FloatTuple.FloatTuple1 nanB = FloatTuple.of(Float.NaN);
         * boolean nanEqual = nanA.equals(nanB);   // returns true (NaN matches NaN via Float.compare)
         * }</pre>
         *
         * @param obj the object to compare with
         * @return {@code true} if obj is a FloatTuple.FloatTuple1 with equal value
         */
        @Override
        public boolean equals(final Object obj) {
            if (this == obj) {
                return true;
            } else if (!(obj instanceof final FloatTuple1 other)) {
                return false;
            } else {
                return N.equals(_1, other._1);
            }
        }

        /**
         * Returns a string representation of this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple1 t = FloatTuple.of(1.0f);
         * String s = t.toString();   // returns "(1.0)"
         *
         * FloatTuple.FloatTuple1 neg = FloatTuple.of(-3.5f);
         * String ns = neg.toString();   // returns "(-3.5)"
         *
         * FloatTuple.FloatTuple1 inf = FloatTuple.of(Float.POSITIVE_INFINITY);
         * String is = inf.toString();   // returns "(Infinity)"
         *
         * FloatTuple.FloatTuple1 nan = FloatTuple.of(Float.NaN);
         * String ns2 = nan.toString();   // returns "(NaN)"
         * }</pre>
         *
         * @return {@code "(_1)"}
         */
        @Override
        public String toString() {
            return "(" + _1 + ")";
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public float[] toArray() {
            return new float[] { _1 };
        }

        /**
         * Returns the internal array of float elements.
         * The array is lazily initialized on first access.
         * <p><b>&#9888;&#65039; Warning:</b> The returned array is the internal representation of this tuple.
         * Modifying the returned array will compromise the immutability of this tuple.
         * Use {@link #toArray()} instead if you need an array that can be safely modified.
         * </p>
         *
         * @return the internal array of float elements
         */
        @Override
        float[] elements() {
            float[] a = elements;

            if (a == null) {
                elements = a = new float[] { _1 };
            }

            return a;
        }
    }

    /**
     * A {@code FloatTuple} containing exactly two {@code float} elements.
     * <p>
     * Components are the public final fields {@code _1} and {@code _2}. Besides the operations inherited
     * from {@link FloatTuple}, this type adds element-unpacking helpers that
     * pass both values to a bi-consumer / bi-function / bi-predicate (distinct from the inherited
     * whole-tuple {@link #accept(Throwables.Consumer) accept},
     * {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter}):
     * </p>
     * <ul>
     *   <li>{@link #accept(Throwables.FloatBiConsumer)} — both elements as primitives</li>
     *   <li>{@link #map(Throwables.FloatBiFunction)} — map both elements to one result</li>
     *   <li>{@link #filter(Throwables.FloatBiPredicate)} — keep this pair in an {@link Optional} if the predicate holds</li>
     * </ul>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.FloatTuple2 t = FloatTuple.of(1.5f, 2.5f);
     * float first = t._1;        // 1.5f
     * float second = t._2;       // 2.5f
     * float sum = t.sum();       // 4.0f
     * float min = t.min();       // 1.5f
     * float max = t.max();       // 2.5f
     * t.average();               // returns OptionalDouble.of(2.0)
     * }</pre>
     */
    public static final class FloatTuple2 extends FloatTuple<FloatTuple2> {

        /** The first float value in this tuple. */
        public final float _1;
        /** The second float value in this tuple. */
        public final float _2;

        /**
         * Package-private no-arg constructor; all elements are initialized to {@code 0.0f}.
         */
        FloatTuple2() {
            this(0, 0);
        }

        /**
         * Package-private constructor creating a tuple with the specified elements.
         *
         * @param _1 the first float value
         * @param _2 the second float value
         */
        FloatTuple2(final float _1, final float _2) {
            this._1 = _1;
            this._2 = _2;
        }

        /**
         * Returns the number of elements in this tuple, which is always 2.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple2 t = FloatTuple.of(1.0f, 2.0f);
         * int n = t.arity();   // returns 2
         *
         * FloatTuple.FloatTuple2 neg = FloatTuple.of(-1.0f, -2.0f);
         * int n2 = neg.arity();   // returns 2
         *
         * FloatTuple.FloatTuple2 nan = FloatTuple.of(Float.NaN, Float.NaN);
         * int n3 = nan.arity();   // returns 2
         *
         * FloatTuple.FloatTuple2 inf = FloatTuple.of(Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY);
         * int n4 = inf.arity();   // returns 2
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
         * If either element is {@code NaN}, the result is {@code NaN}, and {@code -0.0f} is
         * treated as less than {@code +0.0f}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple2 t = FloatTuple.of(3.0f, 1.5f);
         * float mn = t.min();   // returns 1.5f
         *
         * FloatTuple.FloatTuple2 neg = FloatTuple.of(-5.0f, -1.0f);
         * float mnNeg = neg.min();   // returns -5.0f
         *
         * FloatTuple.FloatTuple2 infT = FloatTuple.of(Float.POSITIVE_INFINITY, 0.0f);
         * float mnInf = infT.min();   // returns 0.0f
         *
         * FloatTuple.FloatTuple2 nanT = FloatTuple.of(Float.NaN, 1.0f);
         * float mnNan = nanT.min();   // returns NaN
         * }</pre>
         *
         * @return the smaller of {@code _1} and {@code _2}
         */
        @Override
        public float min() {
            return Math.min(_1, _2);
        }

        /**
         * Returns the maximum value among the two elements.
         * If either element is {@code NaN}, the result is {@code NaN}, and {@code +0.0f} is
         * treated as greater than {@code -0.0f}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple2 t = FloatTuple.of(3.0f, 1.5f);
         * float mx = t.max();   // returns 3.0f
         *
         * FloatTuple.FloatTuple2 neg = FloatTuple.of(-5.0f, -1.0f);
         * float mxNeg = neg.max();   // returns -1.0f
         *
         * FloatTuple.FloatTuple2 infT = FloatTuple.of(Float.POSITIVE_INFINITY, 0.0f);
         * float mxInf = infT.max();   // returns Float.POSITIVE_INFINITY
         *
         * FloatTuple.FloatTuple2 nanT = FloatTuple.of(Float.NaN, 1.0f);
         * float mxNan = nanT.max();   // returns NaN
         * }</pre>
         *
         * @return the larger of {@code _1} and {@code _2}
         */
        @Override
        public float max() {
            return Math.max(_1, _2);
        }

        /**
         * Returns the sum of the two elements.
         * If either element is {@code NaN} the result is {@code NaN}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple2 t = FloatTuple.of(1.5f, 2.5f);
         * float s = t.sum();   // returns 4.0f
         *
         * FloatTuple.FloatTuple2 neg = FloatTuple.of(-3.0f, 1.0f);
         * float ns = neg.sum();   // returns -2.0f
         *
         * FloatTuple.FloatTuple2 infT = FloatTuple.of(Float.POSITIVE_INFINITY, 1.0f);
         * float is = infT.sum();   // returns Float.POSITIVE_INFINITY
         *
         * FloatTuple.FloatTuple2 nanT = FloatTuple.of(Float.NaN, 1.0f);
         * float nanS = nanT.sum();   // returns NaN
         * }</pre>
         *
         * @return the sum of {@code _1} and {@code _2}
         */
        @Override
        public float sum() {
            // Starting from 0.0d preserves +0.0 for (-0.0f, -0.0f) and matches two-element Neumaier summation in N.sum bit-for-bit
            // (apart from the unspecified bit pattern of a NaN result).
            return (float) (0.0d + _1 + _2);
        }

        /**
         * Returns the arithmetic mean of the two elements as an {@code OptionalDouble}.
         * If either element is {@code NaN} the result is {@code NaN}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple2 t = FloatTuple.of(1.0f, 3.0f);
         * t.average();   // returns OptionalDouble.of(2.0)
         *
         * FloatTuple.FloatTuple2 neg = FloatTuple.of(-3.0f, -1.0f);
         * neg.average();   // returns OptionalDouble.of(-2.0)
         *
         * FloatTuple.FloatTuple2 infT = FloatTuple.of(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY);
         * infT.average();   // returns OptionalDouble.of(Double.POSITIVE_INFINITY)
         *
         * FloatTuple.FloatTuple2 nanT = FloatTuple.of(Float.NaN, 1.0f);
         * nanT.average();   // returns OptionalDouble.of(Double.NaN)
         * }</pre>
         *
         * @return the average of {@code _1} and {@code _2} as an {@code OptionalDouble}
         */
        @Override
        public OptionalDouble average() {
            // Starting from 0.0d preserves +0.0 for (-0.0f, -0.0f) and matches two-element Neumaier summation in N.average bit-for-bit
            // (apart from the unspecified bit pattern of a NaN result).
            return OptionalDouble.of((0.0d + _1 + _2) / 2d);
        }

        /**
         * Returns the statistical median of this pair: the arithmetic mean of both elements as a
         * {@code double}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(3.0f, 7.0f).median();    // 5.0
         * FloatTuple.of(10.0f, 20.0f).median();  // 15.0
         * FloatTuple.of(-5.0f, 5.0f).median();   // 0.0
         * }</pre>
         *
         * @return {@code ((double) _1 + (double) _2) / 2d}; both operands are widened before addition
         *         so finite {@code float} values cannot overflow the intermediate sum
         * @see #lowerMedian()
         */
        @Override
        public double median() {
            return ((double) _1 + (double) _2) / 2d;
        }

        /**
         * Returns the lower median of this pair: the smaller of the two values under
         * {@link Float#compare(float, float)}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * float med1 = FloatTuple.of(3.0f, 4.0f).lowerMedian();   // 3.0f  (lower of the two)
         * float med2 = FloatTuple.of(4.0f, 3.0f).lowerMedian();   // 3.0f  (order does not matter)
         *
         * // negative values - still returns the lesser
         * float med3 = FloatTuple.of(-3.0f, -1.0f).lowerMedian();   // -3.0f
         *
         * // NaN is ordered above finite values
         * float medNaN = FloatTuple.of(3.0f, Float.NaN).lowerMedian();   // 3.0f
         *
         * // equal values
         * float medEq = FloatTuple.of(2.5f, 2.5f).lowerMedian();   // 2.5f
         * }</pre>
         *
         * @return the lower of {@code _1} and {@code _2} according to {@link Float#compare(float, float)}
         * @see #median()
         */
        @Override
        public float lowerMedian() {
            return Float.compare(_1, _2) <= 0 ? _1 : _2;
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple2 tuple = FloatTuple.of(1.5f, 2.5f);
         * FloatTuple.FloatTuple2 reversed = tuple.reversed();   // returns (2.5, 1.5)
         *
         * FloatTuple.FloatTuple2 neg = FloatTuple.of(-3.0f, 4.0f);
         * FloatTuple.FloatTuple2 negRev = neg.reversed();   // returns (4.0, -3.0)
         *
         * FloatTuple.FloatTuple2 nanT = FloatTuple.of(Float.NaN, 1.0f);
         * FloatTuple.FloatTuple2 nanRev = nanT.reversed();   // returns (1.0, NaN)
         *
         * FloatTuple.FloatTuple2 infT = FloatTuple.of(0.0f, Float.POSITIVE_INFINITY);
         * FloatTuple.FloatTuple2 infRev = infT.reversed();   // returns (Infinity, 0.0)
         * }</pre>
         *
         * @return a new FloatTuple.FloatTuple2 with (_2, _1)
         */
        @Override
        public FloatTuple2 reversed() {
            return new FloatTuple2(_2, _1);
        }

        /**
         * Checks if this tuple contains the specified float value.
         * Comparisons use {@link Float#compare(float, float)} semantics, so {@code NaN}
         * matches {@code NaN} and {@code +0.0f} does not match {@code -0.0f}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple2 t = FloatTuple.of(1.0f, 2.0f);
         * boolean found = t.contains(2.0f);     // returns true
         * boolean missing = t.contains(3.0f);   // returns false
         *
         * FloatTuple.FloatTuple2 nanT = FloatTuple.of(Float.NaN, 1.0f);
         * boolean nanFound = nanT.contains(Float.NaN);   // returns true
         *
         * FloatTuple.FloatTuple2 infT = FloatTuple.of(Float.POSITIVE_INFINITY, 0.0f);
         * boolean infFound = infT.contains(Float.POSITIVE_INFINITY);        // returns true
         * boolean negInfMissing = infT.contains(Float.NEGATIVE_INFINITY);   // returns false
         * }</pre>
         *
         * @param value the float value to search for
         * @return {@code true} if {@code _1} or {@code _2} equals {@code value},
         *         {@code false} otherwise
         */
        @Override
        public boolean contains(final float value) {
            if (Float.isNaN(value)) {
                return Float.isNaN(_1) || Float.isNaN(_2);
            }

            final int bits = Float.floatToRawIntBits(value);
            return Float.floatToRawIntBits(_1) == bits || Float.floatToRawIntBits(_2) == bits;
        }

        /**
         * Performs the given action for each element in order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple2 t = FloatTuple.of(1.0f, 2.0f);
         * java.util.List<Float> list = new java.util.ArrayList<>();
         * t.forEach(list::add);   // list becomes [1.0f, 2.0f]
         *
         * FloatTuple.FloatTuple2 neg = FloatTuple.of(-3.0f, 5.0f);
         * float[] sum = {0f};
         * neg.forEach(v -> sum[0] += v);   // sum[0] becomes 2.0f
         *
         * FloatTuple.FloatTuple2 nanT = FloatTuple.of(Float.NaN, 1.0f);
         * java.util.List<Float> nanList = new java.util.ArrayList<>();
         * nanT.forEach(nanList::add);   // nanList contains [NaN, 1.0f]
         *
         * FloatTuple.FloatTuple2 infT = FloatTuple.of(Float.POSITIVE_INFINITY, 2.0f);
         * java.util.List<Float> infList = new java.util.ArrayList<>();
         * infT.forEach(infList::add);   // infList contains [Infinity, 2.0f]
         * }</pre>
         *
         * @param <E> the type of exception that may be thrown by the action
         * @param action the action to perform; must not be {@code null}
         * @throws IllegalArgumentException if {@code action} is {@code null}
         * @throws E if {@code action} throws while processing a tuple element
         */
        @Override
        public <E extends Exception> void forEach(final Throwables.FloatConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1);
            action.accept(_2);
        }

        /**
         * Invokes {@code action} once with both elements ({@code _1}, {@code _2}).
         * <p>
         * This is the element-unpacking overload for pairs. It differs from
         * {@link #accept(Throwables.Consumer)}, which receives this tuple object, and from
         * {@link #forEach(Throwables.FloatConsumer)}, which invokes a consumer once per element.
         * </p>
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple2 tuple = FloatTuple.of(3.0f, 4.0f);
         * tuple.accept((a, b) -> System.out.println(a + " + " + b + " = " + (a + b)));
         * // Prints: 3.0 + 4.0 = 7.0
         *
         * FloatTuple.FloatTuple2 neg = FloatTuple.of(-1.0f, -2.0f);
         * float[] result = {0f};
         * neg.accept((a, b) -> result[0] = a + b);   // result[0] becomes -3.0f
         *
         * FloatTuple.FloatTuple2 nanT = FloatTuple.of(Float.NaN, 1.0f);
         * float[] nanResult = {0f};
         * nanT.accept((a, b) -> nanResult[0] = a + b);   // nanResult[0] is NaN
         *
         * FloatTuple.FloatTuple2 infT = FloatTuple.of(Float.POSITIVE_INFINITY, 1.0f);
         * float[] infResult = {0f};
         * infT.accept((a, b) -> infResult[0] = a + b);   // infResult[0] is Float.POSITIVE_INFINITY
         * }</pre>
         *
         * @param <E> the type of exception that may be thrown by the action
         * @param action the bi-consumer to apply to both elements, must not be {@code null}
         * @throws IllegalArgumentException if {@code action} is {@code null}
         * @throws E if {@code action} throws when invoked with this tuple's elements
         * @see #forEach(Throwables.FloatConsumer)
         * @see #map(Throwables.FloatBiFunction)
         * @see #accept(Throwables.Consumer)
         */
        public <E extends Exception> void accept(final Throwables.FloatBiConsumer<E> action) throws IllegalArgumentException, E {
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
         * FloatTuple.FloatTuple2 tuple = FloatTuple.of(3.0f, 4.0f);
         * float product = tuple.map((a, b) -> a * b);   // returns 12.0f
         *
         * FloatTuple.FloatTuple2 point = FloatTuple.of(3.0f, 4.0f);
         * Double distance = point.map((x, y) -> Math.sqrt(x * x + y * y));   // returns 5.0
         *
         * FloatTuple.FloatTuple2 nanT = FloatTuple.of(Float.NaN, 1.0f);
         * float nanProd = nanT.map((a, b) -> a * b);   // returns NaN
         *
         * FloatTuple.FloatTuple2 infT = FloatTuple.of(Float.POSITIVE_INFINITY, 2.0f);
         * float infProd = infT.map((a, b) -> a * b);   // returns Float.POSITIVE_INFINITY
         * }</pre>
         *
         * @param <U> the type of the result value
         * @param <E> the type of exception that may be thrown by the mapper
         * @param mapper the bi-function to apply to both elements, must not be {@code null}
         * @return the result of applying the bi-function to both elements (may be {@code null})
         * @throws IllegalArgumentException if {@code mapper} is {@code null}
         * @throws E if {@code mapper} throws when applied to this tuple's elements
         * @see #accept(Throwables.FloatBiConsumer)
         * @see #filter(Throwables.FloatBiPredicate)
         * @see #map(Throwables.Function)
         */
        @MayReturnNull
        public <U, E extends Exception> U map(final Throwables.FloatBiFunction<? extends U, E> mapper) throws IllegalArgumentException, E {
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
         * FloatTuple.FloatTuple2 tuple = FloatTuple.of(3.0f, 4.0f);
         * Optional<FloatTuple.FloatTuple2> result = tuple.filter((a, b) -> a + b > 5);
         * // result.isPresent() returns true (since 3.0f + 4.0f = 7.0f > 5)
         *
         * FloatTuple.FloatTuple2 small = FloatTuple.of(1.0f, 2.0f);
         * Optional<FloatTuple.FloatTuple2> empty = small.filter((a, b) -> a + b > 10);
         * // empty.isPresent() returns false (since 1.0f + 2.0f = 3.0f is not > 10)
         *
         * FloatTuple.FloatTuple2 neg = FloatTuple.of(-1.0f, -2.0f);
         * Optional<FloatTuple.FloatTuple2> negResult = neg.filter((a, b) -> a < 0 && b < 0);
         * // negResult.isPresent() returns true (both are negative)
         *
         * FloatTuple.FloatTuple2 infT = FloatTuple.of(Float.POSITIVE_INFINITY, 1.0f);
         * Optional<FloatTuple.FloatTuple2> infResult = infT.filter((a, b) -> Float.isInfinite(a));
         * // infResult.isPresent() returns true
         * }</pre>
         *
         * @param <E> the type of exception that may be thrown by the predicate
         * @param predicate the bi-predicate to test both elements, must not be {@code null}
         * @return an Optional containing this tuple if the predicate returns {@code true}, empty Optional otherwise
         * @throws IllegalArgumentException if {@code predicate} is {@code null}
         * @throws E if {@code predicate} throws while testing this tuple's elements
         * @see #accept(Throwables.FloatBiConsumer)
         * @see #map(Throwables.FloatBiFunction)
         * @see #filter(Throwables.Predicate)
         */
        public <E extends Exception> Optional<FloatTuple2> filter(final Throwables.FloatBiPredicate<E> predicate) throws IllegalArgumentException, E {
            N.checkArgNotNull(predicate, cs.predicate);

            return predicate.test(_1, _2) ? Optional.of(this) : Optional.empty();
        }

        /**
         * Returns a hash code for this tuple based on both elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple2 t1 = FloatTuple.of(1.0f, 2.0f);
         * FloatTuple.FloatTuple2 t2 = FloatTuple.of(1.0f, 2.0f);
         * boolean sameHash = (t1.hashCode() == t2.hashCode()); // returns true
         *
         * FloatTuple.FloatTuple2 t3 = FloatTuple.of(2.0f, 1.0f);
         * boolean diffHash = (t1.hashCode() != t3.hashCode()); // returns true (order matters)
         *
         * FloatTuple.FloatTuple2 nanT = FloatTuple.of(Float.NaN, Float.NaN);
         * int nanHash = nanT.hashCode();   // consistent hash for NaN values
         *
         * FloatTuple.FloatTuple2 infT = FloatTuple.of(Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY);
         * int infHash = infT.hashCode();   // consistent hash for infinity values
         * }</pre>
         *
         * @return the hash code
         */
        @Override
        public int hashCode() {
            int result = Float.hashCode(_1);
            return 31 * result + Float.hashCode(_2);
        }

        /**
         * Compares this tuple to another object for equality.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple2 t1 = FloatTuple.of(1.0f, 2.0f);
         * FloatTuple.FloatTuple2 t2 = FloatTuple.of(1.0f, 2.0f);
         * boolean equal = t1.equals(t2);   // returns true
         *
         * FloatTuple.FloatTuple2 t3 = FloatTuple.of(2.0f, 1.0f);
         * boolean notEqual = t1.equals(t3);   // returns false (different order)
         *
         * boolean notSameType = t1.equals(FloatTuple.of(1.0f, 2.0f, 0.0f));   // returns false
         *
         * FloatTuple.FloatTuple2 nanA = FloatTuple.of(Float.NaN, 1.0f);
         * FloatTuple.FloatTuple2 nanB = FloatTuple.of(Float.NaN, 1.0f);
         * boolean nanEqual = nanA.equals(nanB);   // returns true (NaN matches NaN via Float.compare)
         * }</pre>
         *
         * @param obj the object to compare with
         * @return {@code true} if obj is a FloatTuple.FloatTuple2 with equal elements
         */
        @Override
        public boolean equals(final Object obj) {
            if (this == obj) {
                return true;
            } else if (!(obj instanceof final FloatTuple2 other)) {
                return false;
            } else {
                return N.equals(_1, other._1) && N.equals(_2, other._2);
            }
        }

        /**
         * Returns a string representation of this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple2 t = FloatTuple.of(1.0f, 2.0f);
         * String s = t.toString();   // returns "(1.0, 2.0)"
         *
         * FloatTuple.FloatTuple2 neg = FloatTuple.of(-3.5f, 4.5f);
         * String ns = neg.toString();   // returns "(-3.5, 4.5)"
         *
         * FloatTuple.FloatTuple2 inf = FloatTuple.of(Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY);
         * String is = inf.toString();   // returns "(Infinity, -Infinity)"
         *
         * FloatTuple.FloatTuple2 nan = FloatTuple.of(Float.NaN, 0.0f);
         * String ns2 = nan.toString();   // returns "(NaN, 0.0)"
         * }</pre>
         *
         * @return {@code "(_1, _2)"}
         */
        @Override
        public String toString() {
            return "(" + _1 + ", " + _2 + ")";
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public float[] toArray() {
            return new float[] { _1, _2 };
        }

        /**
         * Returns the internal array of float elements.
         * The array is lazily initialized on first access.
         * <p><b>&#9888;&#65039; Warning:</b> The returned array is the internal representation of this tuple.
         * Modifying the returned array will compromise the immutability of this tuple.
         * Use {@link #toArray()} instead if you need an array that can be safely modified.
         * </p>
         *
         * @return the internal array of float elements
         */
        @Override
        float[] elements() {
            float[] a = elements;

            if (a == null) {
                elements = a = new float[] { _1, _2 };
            }

            return a;
        }
    }

    /**
     * A {@code FloatTuple} containing exactly three {@code float} elements.
     * <p>
     * Components are the public final fields {@code _1}, {@code _2}, and {@code _3}. In addition to
     * inherited {@link FloatTuple} operations, this type provides element-unpacking
     * {@link #accept(Throwables.FloatTriConsumer)}, {@link #map(Throwables.FloatTriFunction)}, and
     * {@link #filter(Throwables.FloatTriPredicate)} helpers that pass all three values as primitives
     * (distinct from the inherited whole-tuple methods on {@link FloatTuple}).
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.FloatTuple3 tuple = FloatTuple.of(10.0f, 20.0f, 30.0f);
     * float first = tuple._1;   // 10.0f
     * float second = tuple._2;  // 20.0f
     * float third = tuple._3;   // 30.0f
     *
     * // Using statistical operations
     * float min = tuple.min();         // 10
     * float max = tuple.max();         // 30
     * OptionalDouble avg = tuple.average();   // OptionalDouble.of(20.0)
     * }</pre>
     */
    public static final class FloatTuple3 extends FloatTuple<FloatTuple3> {

        /** The first float value in this tuple. */
        public final float _1;
        /** The second float value in this tuple. */
        public final float _2;
        /** The third float value in this tuple. */
        public final float _3;

        /**
         * Package-private no-arg constructor; all elements are initialized to {@code 0.0f}.
         */
        FloatTuple3() {
            this(0, 0, 0);
        }

        /**
         * Package-private constructor creating a tuple with the specified elements.
         *
         * @param _1 the first float value
         * @param _2 the second float value
         * @param _3 the third float value
         */
        FloatTuple3(final float _1, final float _2, final float _3) {
            this._1 = _1;
            this._2 = _2;
            this._3 = _3;
        }

        /**
         * Returns the number of elements in this tuple, which is always 3.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple3 t = FloatTuple.of(1.0f, 2.0f, 3.0f);
         * int n = t.arity();   // returns 3
         *
         * FloatTuple.FloatTuple3 neg = FloatTuple.of(-1.0f, -2.0f, -3.0f);
         * int n2 = neg.arity();   // returns 3
         *
         * FloatTuple.FloatTuple3 nan = FloatTuple.of(Float.NaN, Float.NaN, Float.NaN);
         * int n3 = nan.arity();   // returns 3
         *
         * FloatTuple.FloatTuple3 mixed = FloatTuple.of(0.0f, Float.POSITIVE_INFINITY, Float.NaN);
         * int n4 = mixed.arity();   // returns 3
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
         * If any element is {@code NaN}, the result is {@code NaN}, and {@code -0.0f} is
         * treated as less than {@code +0.0f}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple3 t = FloatTuple.of(3.0f, 1.0f, 2.0f);
         * float mn = t.min();   // returns 1.0f
         *
         * FloatTuple.FloatTuple3 neg = FloatTuple.of(-5.0f, -1.0f, -3.0f);
         * float mnNeg = neg.min();   // returns -5.0f
         *
         * FloatTuple.FloatTuple3 infT = FloatTuple.of(Float.POSITIVE_INFINITY, 0.0f, 1.0f);
         * float mnInf = infT.min();   // returns 0.0f
         *
         * FloatTuple.FloatTuple3 nanT = FloatTuple.of(Float.NaN, 1.0f, 2.0f);
         * float mnNan = nanT.min();   // returns NaN
         * }</pre>
         *
         * @return the smallest of {@code _1}, {@code _2}, and {@code _3}
         */
        @Override
        public float min() {
            return Math.min(Math.min(_1, _2), _3);
        }

        /**
         * Returns the maximum value among the three elements.
         * If any element is {@code NaN}, the result is {@code NaN}, and {@code +0.0f} is
         * treated as greater than {@code -0.0f}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple3 t = FloatTuple.of(3.0f, 1.0f, 2.0f);
         * float mx = t.max();   // returns 3.0f
         *
         * FloatTuple.FloatTuple3 neg = FloatTuple.of(-5.0f, -1.0f, -3.0f);
         * float mxNeg = neg.max();   // returns -1.0f
         *
         * FloatTuple.FloatTuple3 infT = FloatTuple.of(Float.POSITIVE_INFINITY, 0.0f, 1.0f);
         * float mxInf = infT.max();   // returns Float.POSITIVE_INFINITY
         *
         * FloatTuple.FloatTuple3 nanT = FloatTuple.of(Float.NaN, 1.0f, 2.0f);
         * float mxNan = nanT.max();   // returns NaN
         * }</pre>
         *
         * @return the largest of {@code _1}, {@code _2}, and {@code _3}
         */
        @Override
        public float max() {
            return Math.max(Math.max(_1, _2), _3);
        }

        /**
         * Returns the sum of the three elements.
         * If any element is {@code NaN}, the result is {@code NaN}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple3 t = FloatTuple.of(1.0f, 2.0f, 3.0f);
         * float s = t.sum();   // returns 6.0f
         *
         * FloatTuple.FloatTuple3 neg = FloatTuple.of(-1.0f, -2.0f, -3.0f);
         * float ns = neg.sum();   // returns -6.0f
         *
         * FloatTuple.FloatTuple3 infT = FloatTuple.of(Float.POSITIVE_INFINITY, 1.0f, 2.0f);
         * float is = infT.sum();   // returns Float.POSITIVE_INFINITY
         *
         * FloatTuple.FloatTuple3 nanT = FloatTuple.of(Float.NaN, 1.0f, 2.0f);
         * float nanS = nanT.sum();   // returns NaN
         * }</pre>
         *
         * @return the sum of {@code _1}, {@code _2}, and {@code _3}
         */
        @Override
        public float sum() {
            return (float) sumToDouble(_1, _2, _3);
        }

        /**
         * Returns the arithmetic mean of the three elements as an {@code OptionalDouble}.
         * If any element is {@code NaN}, the result is {@code NaN}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple3 t = FloatTuple.of(1.0f, 2.0f, 3.0f);
         * t.average();   // returns OptionalDouble.of(2.0)
         *
         * FloatTuple.FloatTuple3 neg = FloatTuple.of(-3.0f, 0.0f, 3.0f);
         * neg.average();   // returns OptionalDouble.of(0.0)
         *
         * FloatTuple.FloatTuple3 infT = FloatTuple.of(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY);
         * infT.average();   // returns OptionalDouble.of(Double.POSITIVE_INFINITY)
         *
         * FloatTuple.FloatTuple3 nanT = FloatTuple.of(Float.NaN, 1.0f, 2.0f);
         * nanT.average();   // returns OptionalDouble.of(Double.NaN)
         * }</pre>
         *
         * @return the average of {@code _1}, {@code _2}, and {@code _3} as an {@code OptionalDouble}
         */
        @Override
        public OptionalDouble average() {
            return OptionalDouble.of(sumToDouble(_1, _2, _3) / 3d);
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
         * FloatTuple.of(1.0f, 2.0f, 3.0f).median();    // 2.0
         * FloatTuple.of(3.0f, 1.0f, 2.0f).median();    // 2.0
         * FloatTuple.of(-5.0f, -10.0f, 0.0f).median(); // -5.0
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
         * Returns the lower median of this triple: the middle value under
         * {@link Float#compare(float, float)} ordering.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * float med1 = FloatTuple.of(1.0f, 2.0f, 3.0f).lowerMedian();   // 2.0f
         * float med2 = FloatTuple.of(-5.0f, 0.0f, 3.0f).lowerMedian();  // 0.0f
         *
         * // NaN sorts as largest (Float.compare semantics)
         * float medNaN = FloatTuple.of(1.0f, 3.0f, Float.NaN).lowerMedian();   // 3.0f
         *
         * // duplicate middle value
         * float medDup = FloatTuple.of(2.0f, 2.0f, 5.0f).lowerMedian();   // 2.0f
         * }</pre>
         *
         * @return the middle value when the three elements are sorted
         * @see #median()
         */
        @Override
        public float lowerMedian() {
            return N.median(_1, _2, _3);
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
         * FloatTuple.FloatTuple3 reversed = tuple.reversed();   // returns (3.0, 2.0, 1.0)
         *
         * FloatTuple.FloatTuple3 neg = FloatTuple.of(-1.0f, 0.0f, 1.0f);
         * FloatTuple.FloatTuple3 negRev = neg.reversed();   // returns (1.0, 0.0, -1.0)
         *
         * FloatTuple.FloatTuple3 nanT = FloatTuple.of(Float.NaN, 1.0f, 2.0f);
         * FloatTuple.FloatTuple3 nanRev = nanT.reversed();   // returns (2.0, 1.0, NaN)
         *
         * FloatTuple.FloatTuple3 infT = FloatTuple.of(0.0f, Float.POSITIVE_INFINITY, 1.0f);
         * FloatTuple.FloatTuple3 infRev = infT.reversed();   // returns (1.0, Infinity, 0.0)
         * }</pre>
         *
         * @return a new FloatTuple.FloatTuple3 with (_3, _2, _1)
         */
        @Override
        public FloatTuple3 reversed() {
            return new FloatTuple3(_3, _2, _1);
        }

        /**
         * Checks if this tuple contains the specified float value.
         * Comparisons use {@link Float#compare(float, float)} semantics, so {@code NaN}
         * matches {@code NaN} and {@code +0.0f} does not match {@code -0.0f}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple3 t = FloatTuple.of(1.0f, 2.0f, 3.0f);
         * boolean found = t.contains(2.0f);     // returns true
         * boolean missing = t.contains(4.0f);   // returns false
         *
         * FloatTuple.FloatTuple3 nanT = FloatTuple.of(Float.NaN, 1.0f, 2.0f);
         * boolean nanFound = nanT.contains(Float.NaN);   // returns true
         *
         * FloatTuple.FloatTuple3 infT = FloatTuple.of(Float.POSITIVE_INFINITY, 0.0f, 1.0f);
         * boolean infFound = infT.contains(Float.POSITIVE_INFINITY);        // returns true
         * boolean negInfMissing = infT.contains(Float.NEGATIVE_INFINITY);   // returns false
         * }</pre>
         *
         * @param value the float value to search for
         * @return {@code true} if any of {@code _1}, {@code _2}, {@code _3} equals
         *         {@code value}, {@code false} otherwise
         */
        @Override
        public boolean contains(final float value) {
            if (Float.isNaN(value)) {
                return Float.isNaN(_1) || Float.isNaN(_2) || Float.isNaN(_3);
            }

            final int bits = Float.floatToRawIntBits(value);
            return Float.floatToRawIntBits(_1) == bits || Float.floatToRawIntBits(_2) == bits || Float.floatToRawIntBits(_3) == bits;
        }

        /**
         * Performs the given action for each element in order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple3 t = FloatTuple.of(1.0f, 2.0f, 3.0f);
         * java.util.List<Float> list = new java.util.ArrayList<>();
         * t.forEach(list::add);   // list becomes [1.0f, 2.0f, 3.0f]
         *
         * FloatTuple.FloatTuple3 neg = FloatTuple.of(-1.0f, 0.0f, 1.0f);
         * float[] sum = {0f};
         * neg.forEach(v -> sum[0] += v);   // sum[0] becomes 0.0f
         *
         * FloatTuple.FloatTuple3 nanT = FloatTuple.of(Float.NaN, 1.0f, 2.0f);
         * java.util.List<Float> nanList = new java.util.ArrayList<>();
         * nanT.forEach(nanList::add);   // nanList contains [NaN, 1.0f, 2.0f]
         *
         * FloatTuple.FloatTuple3 infT = FloatTuple.of(Float.POSITIVE_INFINITY, 2.0f, 3.0f);
         * java.util.List<Float> infList = new java.util.ArrayList<>();
         * infT.forEach(infList::add);   // infList contains [Infinity, 2.0f, 3.0f]
         * }</pre>
         *
         * @param <E> the type of exception that may be thrown by the action
         * @param action the action to perform; must not be {@code null}
         * @throws IllegalArgumentException if {@code action} is {@code null}
         * @throws E if {@code action} throws while processing a tuple element
         */
        @Override
        public <E extends Exception> void forEach(final Throwables.FloatConsumer<E> action) throws IllegalArgumentException, E {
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
         * {@link #forEach(Throwables.FloatConsumer)} (one call per element).
         * </p>
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
         * tuple.accept((a, b, c) -> System.out.println("Sum: " + (a + b + c)));  // Prints: Sum: 6.0
         *
         * FloatTuple.FloatTuple3 neg = FloatTuple.of(-1.0f, -2.0f, -3.0f);
         * float[] result = {0f};
         * neg.accept((a, b, c) -> result[0] = a + b + c);   // result[0] becomes -6.0f
         *
         * FloatTuple.FloatTuple3 nanT = FloatTuple.of(Float.NaN, 1.0f, 2.0f);
         * float[] nanResult = {0f};
         * nanT.accept((a, b, c) -> nanResult[0] = a + b + c);   // nanResult[0] is NaN
         *
         * FloatTuple.FloatTuple3 infT = FloatTuple.of(Float.POSITIVE_INFINITY, 1.0f, 2.0f);
         * float[] infResult = {0f};
         * infT.accept((a, b, c) -> infResult[0] = a + b + c);   // infResult[0] is Float.POSITIVE_INFINITY
         * }</pre>
         *
         * @param <E> the type of exception that may be thrown by the action
         * @param action the tri-consumer to apply to all three elements, must not be {@code null}
         * @throws IllegalArgumentException if {@code action} is {@code null}
         * @throws E if {@code action} throws when invoked with this tuple's elements
         * @see #forEach(Throwables.FloatConsumer)
         * @see #map(Throwables.FloatTriFunction)
         * @see #accept(Throwables.Consumer)
         */
        public <E extends Exception> void accept(final Throwables.FloatTriConsumer<E> action) throws IllegalArgumentException, E {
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
         * FloatTuple.FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
         * float product = tuple.map((a, b, c) -> a * b * c);   // returns 6.0f
         *
         * FloatTuple.FloatTuple3 point = FloatTuple.of(1.0f, 2.0f, 2.0f);
         * Double distance = point.map((x, y, z) -> Math.sqrt(x*x + y*y + z*z));   // returns 3.0
         *
         * FloatTuple.FloatTuple3 nanT = FloatTuple.of(Float.NaN, 1.0f, 2.0f);
         * float nanProd = nanT.map((a, b, c) -> a * b * c);   // returns NaN
         *
         * FloatTuple.FloatTuple3 infT = FloatTuple.of(Float.POSITIVE_INFINITY, 1.0f, 2.0f);
         * float infProd = infT.map((a, b, c) -> a * b * c);   // returns Float.POSITIVE_INFINITY
         * }</pre>
         *
         * @param <U> the type of the result value
         * @param <E> the type of exception that may be thrown by the mapper
         * @param mapper the tri-function to apply to all three elements, must not be {@code null}
         * @return the result of applying the tri-function to all three elements (may be {@code null})
         * @throws IllegalArgumentException if {@code mapper} is {@code null}
         * @throws E if {@code mapper} throws when applied to this tuple's elements
         * @see #accept(Throwables.FloatTriConsumer)
         * @see #filter(Throwables.FloatTriPredicate)
         * @see #map(Throwables.Function)
         */
        @MayReturnNull
        public <U, E extends Exception> U map(final Throwables.FloatTriFunction<? extends U, E> mapper) throws IllegalArgumentException, E {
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
         * FloatTuple.FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
         * Optional<FloatTuple.FloatTuple3> result = tuple.filter((a, b, c) -> a + b + c > 5);
         * // result.isPresent() returns true (since 1.0f + 2.0f + 3.0f = 6.0f > 5)
         *
         * FloatTuple.FloatTuple3 small = FloatTuple.of(1.0f, 1.0f, 1.0f);
         * Optional<FloatTuple.FloatTuple3> empty = small.filter((a, b, c) -> a + b + c > 10);
         * // empty.isPresent() returns false (since 1.0f + 1.0f + 1.0f = 3.0f is not > 10)
         *
         * FloatTuple.FloatTuple3 neg = FloatTuple.of(-1.0f, -2.0f, -3.0f);
         * Optional<FloatTuple.FloatTuple3> negResult = neg.filter((a, b, c) -> a < 0 && b < 0 && c < 0);
         * // negResult.isPresent() returns true (all are negative)
         *
         * FloatTuple.FloatTuple3 infT = FloatTuple.of(Float.POSITIVE_INFINITY, 1.0f, 2.0f);
         * Optional<FloatTuple.FloatTuple3> infResult = infT.filter((a, b, c) -> Float.isInfinite(a));
         * // infResult.isPresent() returns true
         * }</pre>
         *
         * @param <E> the type of exception that may be thrown by the predicate
         * @param predicate the tri-predicate to test all three elements, must not be {@code null}
         * @return an Optional containing this tuple if the predicate returns {@code true}, empty Optional otherwise
         * @throws IllegalArgumentException if {@code predicate} is {@code null}
         * @throws E if {@code predicate} throws while testing this tuple's elements
         * @see #accept(Throwables.FloatTriConsumer)
         * @see #map(Throwables.FloatTriFunction)
         * @see #filter(Throwables.Predicate)
         */
        public <E extends Exception> Optional<FloatTuple3> filter(final Throwables.FloatTriPredicate<E> predicate) throws IllegalArgumentException, E {
            N.checkArgNotNull(predicate, cs.predicate);

            return predicate.test(_1, _2, _3) ? Optional.of(this) : Optional.empty();
        }

        /**
         * Returns a hash code for this tuple based on all three elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple3 t1 = FloatTuple.of(1.0f, 2.0f, 3.0f);
         * FloatTuple.FloatTuple3 t2 = FloatTuple.of(1.0f, 2.0f, 3.0f);
         * boolean sameHash = (t1.hashCode() == t2.hashCode()); // returns true
         *
         * FloatTuple.FloatTuple3 t3 = FloatTuple.of(3.0f, 2.0f, 1.0f);
         * boolean diffHash = (t1.hashCode() != t3.hashCode()); // returns true (order matters)
         *
         * FloatTuple.FloatTuple3 nanT = FloatTuple.of(Float.NaN, Float.NaN, Float.NaN);
         * int nanHash = nanT.hashCode();   // consistent hash for NaN values
         *
         * FloatTuple.FloatTuple3 infT = FloatTuple.of(Float.POSITIVE_INFINITY, 0.0f, Float.NEGATIVE_INFINITY);
         * int infHash = infT.hashCode();   // consistent hash for infinity values
         * }</pre>
         *
         * @return the hash code
         */
        @Override
        public int hashCode() {
            int result = Float.hashCode(_1);
            result = 31 * result + Float.hashCode(_2);
            return 31 * result + Float.hashCode(_3);
        }

        /**
         * Compares this tuple to another object for equality.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple3 t1 = FloatTuple.of(1.0f, 2.0f, 3.0f);
         * FloatTuple.FloatTuple3 t2 = FloatTuple.of(1.0f, 2.0f, 3.0f);
         * boolean equal = t1.equals(t2);   // returns true
         *
         * FloatTuple.FloatTuple3 t3 = FloatTuple.of(3.0f, 2.0f, 1.0f);
         * boolean notEqual = t1.equals(t3);   // returns false (different order)
         *
         * boolean notSameType = t1.equals(FloatTuple.of(1.0f, 2.0f));   // returns false
         *
         * FloatTuple.FloatTuple3 nanA = FloatTuple.of(Float.NaN, 1.0f, 2.0f);
         * FloatTuple.FloatTuple3 nanB = FloatTuple.of(Float.NaN, 1.0f, 2.0f);
         * boolean nanEqual = nanA.equals(nanB);   // returns true (NaN matches NaN via Float.compare)
         * }</pre>
         *
         * @param obj the object to compare with
         * @return {@code true} if obj is a FloatTuple.FloatTuple3 with equal elements
         */
        @Override
        public boolean equals(final Object obj) {
            if (this == obj) {
                return true;
            } else if (!(obj instanceof final FloatTuple3 other)) {
                return false;
            } else {
                return N.equals(_1, other._1) && N.equals(_2, other._2) && N.equals(_3, other._3);
            }
        }

        /**
         * Returns a string representation of this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple3 t = FloatTuple.of(1.0f, 2.0f, 3.0f);
         * String s = t.toString();   // returns "(1.0, 2.0, 3.0)"
         *
         * FloatTuple.FloatTuple3 neg = FloatTuple.of(-1.0f, -2.0f, -3.0f);
         * String ns = neg.toString();   // returns "(-1.0, -2.0, -3.0)"
         *
         * FloatTuple.FloatTuple3 inf = FloatTuple.of(Float.POSITIVE_INFINITY, 0.0f, Float.NEGATIVE_INFINITY);
         * String is = inf.toString();   // returns "(Infinity, 0.0, -Infinity)"
         *
         * FloatTuple.FloatTuple3 nan = FloatTuple.of(Float.NaN, 1.0f, 2.0f);
         * String ns2 = nan.toString();   // returns "(NaN, 1.0, 2.0)"
         * }</pre>
         *
         * @return {@code "(_1, _2, _3)"}
         */
        @Override
        public String toString() {
            return "(" + _1 + ", " + _2 + ", " + _3 + ")";
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public float[] toArray() {
            return new float[] { _1, _2, _3 };
        }

        /**
         * Returns the internal array of float elements.
         * The array is lazily initialized on first access.
         * <p><b>&#9888;&#65039; Warning:</b> The returned array is the internal representation of this tuple.
         * Modifying the returned array will compromise the immutability of this tuple.
         * Use {@link #toArray()} instead if you need an array that can be safely modified.
         * </p>
         *
         * @return the internal array of float elements
         */
        @Override
        float[] elements() {
            float[] a = elements;

            if (a == null) {
                elements = a = new float[] { _1, _2, _3 };
            }

            return a;
        }
    }

    /**
     * A {@code FloatTuple} containing exactly four {@code float} elements.
     * <p>
     * Components are public final fields {@code _1}…{@code _4}. Unlike arity 2–3, this type does not
     * add element-unpacking {@code accept}/{@code map}/{@code filter} overloads; use
     * {@link #forEach(Throwables.FloatConsumer)}, {@link #stream()}, or the inherited whole-tuple
     * helpers on {@link FloatTuple}.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.FloatTuple4 tuple = FloatTuple.of(10.0f, 20.0f, 30.0f, 40.0f);
     * float first = tuple._1;         // 10.0f
     * float fourth = tuple._4;        // 40.0f
     * // even arity: sorted 10,20,30,40 -> lower middle 20; statistical median 25.0
     * float lowerMed = tuple.lowerMedian();  // 20
     * double med = tuple.median();          // 25.0
     * }</pre>
     */
    public static final class FloatTuple4 extends FloatTuple<FloatTuple4> {

        /** The first float value in this tuple. */
        public final float _1;
        /** The second float value in this tuple. */
        public final float _2;
        /** The third float value in this tuple. */
        public final float _3;
        /** The fourth float value in this tuple. */
        public final float _4;

        /**
         * Package-private no-arg constructor; all elements are initialized to {@code 0.0f}.
         */
        FloatTuple4() {
            this(0, 0, 0, 0);
        }

        /**
         * Package-private constructor creating a tuple with the specified elements.
         *
         * @param _1 the first float value
         * @param _2 the second float value
         * @param _3 the third float value
         * @param _4 the fourth float value
         */
        FloatTuple4(final float _1, final float _2, final float _3, final float _4) {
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
         * FloatTuple.FloatTuple4 t = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f);
         * int n = t.arity();   // returns 4
         *
         * FloatTuple.FloatTuple4 neg = FloatTuple.of(-1.5f, -2.5f, -3.5f, -4.5f);
         * int n2 = neg.arity();   // returns 4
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
         * Any {@code NaN} element causes the result to be {@code NaN}, and {@code -0.0f} is
         * treated as less than {@code +0.0f}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple4 t = FloatTuple.of(3.0f, 1.0f, 4.0f, 2.0f);
         * float m = t.min();   // returns 1.0f
         *
         * FloatTuple.FloatTuple4 dups = FloatTuple.of(5.0f, 5.0f, 5.0f, 5.0f);
         * float m2 = dups.min();   // returns 5.0f
         *
         * FloatTuple.FloatTuple4 withNeg = FloatTuple.of(-3.0f, 1.0f, 2.0f, -1.0f);
         * float m3 = withNeg.min();   // returns -3.0f
         *
         * FloatTuple.FloatTuple4 withNaN = FloatTuple.of(Float.NaN, 1.0f, 2.0f, 3.0f);
         * float m4 = withNaN.min();   // returns NaN
         * }</pre>
         *
         * @return the smallest of {@code _1}, {@code _2}, {@code _3}, and {@code _4}
         */
        @Override
        public float min() {
            return Math.min(Math.min(_1, _2), Math.min(_3, _4));
        }

        /**
         * Returns the maximum value among the four elements.
         * Any {@code NaN} element causes the result to be {@code NaN}, and {@code +0.0f} is
         * treated as greater than {@code -0.0f}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple4 t = FloatTuple.of(3.0f, 1.0f, 4.0f, 2.0f);
         * float m = t.max();   // returns 4.0f
         *
         * FloatTuple.FloatTuple4 dups = FloatTuple.of(5.0f, 5.0f, 5.0f, 5.0f);
         * float m2 = dups.max();   // returns 5.0f
         *
         * FloatTuple.FloatTuple4 withNeg = FloatTuple.of(-3.0f, -1.0f, -2.0f, -4.0f);
         * float m3 = withNeg.max();   // returns -1.0f
         *
         * FloatTuple.FloatTuple4 withNaN = FloatTuple.of(Float.NaN, 1.0f, 2.0f, 3.0f);
         * float m4 = withNaN.max();   // returns NaN
         * }</pre>
         *
         * @return the largest of {@code _1}, {@code _2}, {@code _3}, and {@code _4}
         */
        @Override
        public float max() {
            return Math.max(Math.max(_1, _2), Math.max(_3, _4));
        }

        /**
         * Returns the sum of the four elements.
         * If any element is {@code NaN}, the result is {@code NaN}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple4 t = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f);
         * float s = t.sum();   // returns 10.0f
         *
         * FloatTuple.FloatTuple4 neg = FloatTuple.of(-1.0f, -2.0f, -3.0f, -4.0f);
         * float s2 = neg.sum();   // returns -10.0f
         *
         * FloatTuple.FloatTuple4 withNaN = FloatTuple.of(Float.NaN, 1.0f, 2.0f, 3.0f);
         * float s3 = withNaN.sum();   // returns NaN
         *
         * FloatTuple.FloatTuple4 withInf = FloatTuple.of(Float.POSITIVE_INFINITY, 1.0f, 2.0f, 3.0f);
         * float s4 = withInf.sum();   // returns Float.POSITIVE_INFINITY
         * }</pre>
         *
         * @return the sum of {@code _1}, {@code _2}, {@code _3}, and {@code _4}
         */
        @Override
        public float sum() {
            return (float) sumToDouble(_1, _2, _3, _4);
        }

        /**
         * Returns the arithmetic mean of the four elements as an {@code OptionalDouble}.
         * If any element is {@code NaN}, the result is {@code NaN}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple4 t = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f);
         * t.average();   // returns OptionalDouble.of(2.5)
         *
         * FloatTuple.FloatTuple4 neg = FloatTuple.of(-1.0f, -2.0f, -3.0f, -4.0f);
         * neg.average();   // returns OptionalDouble.of(-2.5)
         *
         * FloatTuple.FloatTuple4 withNaN = FloatTuple.of(Float.NaN, 1.0f, 2.0f, 3.0f);
         * withNaN.average();   // returns OptionalDouble.of(Double.NaN)
         *
         * FloatTuple.FloatTuple4 withInf = FloatTuple.of(Float.POSITIVE_INFINITY, 1.0f, 2.0f, 3.0f);
         * withInf.average();   // returns OptionalDouble.of(Double.POSITIVE_INFINITY)
         * }</pre>
         *
         * @return the average of {@code _1}, {@code _2}, {@code _3}, and {@code _4} as an {@code OptionalDouble}
         */
        @Override
        public OptionalDouble average() {
            return OptionalDouble.of(sumToDouble(_1, _2, _3, _4) / 4d);
        }

        /**
         * Returns the statistical median of this quadruple: the arithmetic mean of the two middle
         * elements under {@link Float#compare(float, float)} ordering, as a {@code double}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f).median();   // 2.5
         * FloatTuple.of(4.0f, 1.0f, 3.0f, 2.0f).median();   // 2.5
         * }</pre>
         *
         * @return the arithmetic mean of the two middle values as a {@code double}
         * @see #lowerMedian()
         */
        @Override
        public double median() {
            // 4-element sorting network under Float.compare ordering to isolate the two middle values.
            final float lo1, hi1;
            if (Float.compare(_1, _2) <= 0) {
                lo1 = _1;
                hi1 = _2;
            } else {
                lo1 = _2;
                hi1 = _1;
            }

            final float lo2, hi2;
            if (Float.compare(_3, _4) <= 0) {
                lo2 = _3;
                hi2 = _4;
            } else {
                lo2 = _4;
                hi2 = _3;
            }

            final float mid1 = Float.compare(lo1, lo2) >= 0 ? lo1 : lo2;
            final float mid2 = Float.compare(hi1, hi2) <= 0 ? hi1 : hi2;

            return ((double) mid1 + (double) mid2) / 2d;
        }

        /**
         * Returns the lower median of this quadruple: the lower of the two middle values under
         * {@link Float#compare(float, float)} ordering.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f).lowerMedian();   // 2.0f
         * FloatTuple.of(4.0f, 1.0f, 3.0f, 2.0f).lowerMedian();   // 2.0f
         * }</pre>
         *
         * @return the lower of the two middle float values when sorted
         * @see #median()
         */
        @Override
        public float lowerMedian() {
            // 4-element sorting network under Float.compare ordering: lower middle is min(mid1, mid2).
            final float lo1, hi1;
            if (Float.compare(_1, _2) <= 0) {
                lo1 = _1;
                hi1 = _2;
            } else {
                lo1 = _2;
                hi1 = _1;
            }

            final float lo2, hi2;
            if (Float.compare(_3, _4) <= 0) {
                lo2 = _3;
                hi2 = _4;
            } else {
                lo2 = _4;
                hi2 = _3;
            }

            final float mid1 = Float.compare(lo1, lo2) >= 0 ? lo1 : lo2;
            final float mid2 = Float.compare(hi1, hi2) <= 0 ? hi1 : hi2;

            return Float.compare(mid1, mid2) <= 0 ? mid1 : mid2;
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple4 t = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f);
         * FloatTuple.FloatTuple4 r = t.reversed();
         * // r._1 == 4.0f, r._2 == 3.0f, r._3 == 2.0f, r._4 == 1.0f
         *
         * FloatTuple.FloatTuple4 dups = FloatTuple.of(1.5f, 1.5f, 2.5f, 2.5f);
         * FloatTuple.FloatTuple4 r2 = dups.reversed();
         * // r2._1 == 2.5f, r2._2 == 2.5f, r2._3 == 1.5f, r2._4 == 1.5f
         *
         * FloatTuple.FloatTuple4 neg = FloatTuple.of(-1.0f, -2.0f, -3.0f, -4.0f);
         * FloatTuple.FloatTuple4 r3 = neg.reversed();
         * // r3._1 == -4.0f, r3._2 == -3.0f, r3._3 == -2.0f, r3._4 == -1.0f
         *
         * FloatTuple.FloatTuple4 withNaN = FloatTuple.of(Float.NaN, 1.0f, 2.0f, 3.0f);
         * FloatTuple.FloatTuple4 r4 = withNaN.reversed();
         * // r4._1 == 3.0f, r4._4 is NaN
         * }</pre>
         *
         * @return a new FloatTuple.FloatTuple4 with (_4, _3, _2, _1)
         */
        @Override
        public FloatTuple4 reversed() {
            return new FloatTuple4(_4, _3, _2, _1);
        }

        /**
         * Checks if this tuple contains the specified float value.
         * Comparisons use {@link Float#compare(float, float)} semantics, so {@code NaN}
         * matches {@code NaN} and {@code +0.0f} does not match {@code -0.0f}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple4 t = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f);
         * boolean b1 = t.contains(2.0f);   // returns true
         * boolean b2 = t.contains(5.0f);   // returns false
         *
         * FloatTuple.FloatTuple4 withNaN = FloatTuple.of(Float.NaN, 1.0f, 2.0f, 3.0f);
         * boolean b3 = withNaN.contains(Float.NaN);   // returns true
         *
         * FloatTuple.FloatTuple4 withInf = FloatTuple.of(Float.POSITIVE_INFINITY, 1.0f, 2.0f, 3.0f);
         * boolean b4 = withInf.contains(Float.POSITIVE_INFINITY);   // returns true
         * boolean b5 = withInf.contains(Float.NEGATIVE_INFINITY);   // returns false
         * }</pre>
         *
         * @param value the float value to search for
         * @return {@code true} if any of {@code _1} through {@code _4} equals
         *         {@code value}, {@code false} otherwise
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
         * Performs the given action for each element in order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple4 t = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f);
         * java.util.List<Float> list = new java.util.ArrayList<>();
         * t.forEach(e -> list.add(e));   // list becomes [1.0, 2.0, 3.0, 4.0]
         *
         * float[] sum = {0.0f};
         * t.forEach(e -> sum[0] += e);   // sum[0] == 10.0f
         *
         * FloatTuple.FloatTuple4 neg = FloatTuple.of(-1.0f, -2.0f, -3.0f, -4.0f);
         * java.util.List<Float> neg2 = new java.util.ArrayList<>();
         * neg.forEach(e -> neg2.add(e));   // neg2 becomes [-1.0, -2.0, -3.0, -4.0]
         *
         * // forEach(null) throws IllegalArgumentException
         * }</pre>
         *
         * @param <E> the type of exception that may be thrown by the action
         * @param action the action to perform; must not be {@code null}
         * @throws IllegalArgumentException if {@code action} is {@code null}
         * @throws E if {@code action} throws while processing a tuple element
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
         * Returns a hash code for this tuple based on all four elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple4 t1 = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f);
         * FloatTuple.FloatTuple4 t2 = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f);
         * boolean same = (t1.hashCode() == t2.hashCode()); // returns true
         *
         * FloatTuple.FloatTuple4 t3 = FloatTuple.of(4.0f, 3.0f, 2.0f, 1.0f);
         * boolean diff = (t1.hashCode() == t3.hashCode());   // returns false (different order)
         *
         * FloatTuple.FloatTuple4 withNaN = FloatTuple.of(Float.NaN, 2.0f, 3.0f, 4.0f);
         * int h = withNaN.hashCode();   // well-defined (NaN values use the canonical NaN hash)
         *
         * FloatTuple.FloatTuple4 neg = FloatTuple.of(-1.0f, -2.0f, -3.0f, -4.0f);
         * int h2 = neg.hashCode();
         * boolean collision = (h2 == t1.hashCode()); // returns true: unequal tuples can share a hash code
         * boolean unequal = !neg.equals(t1);         // returns true
         * }</pre>
         *
         * @return the hash code
         */
        @Override
        public int hashCode() {
            int result = Float.hashCode(_1);
            result = 31 * result + Float.hashCode(_2);
            result = 31 * result + Float.hashCode(_3);
            return 31 * result + Float.hashCode(_4);
        }

        /**
         * Compares this tuple to another object for equality.
         * Element equality follows {@link Float#compare(float, float)} / {@code N.equals} semantics:
         * {@code NaN} equals {@code NaN}, and {@code +0.0f} is not equal to {@code -0.0f}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple4 t1 = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f);
         * FloatTuple.FloatTuple4 t2 = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f);
         * boolean eq = t1.equals(t2);   // returns true
         *
         * FloatTuple.FloatTuple4 t3 = FloatTuple.of(4.0f, 3.0f, 2.0f, 1.0f);
         * boolean ne = t1.equals(t3);   // returns false
         *
         * FloatTuple.FloatTuple4 withNaN = FloatTuple.of(Float.NaN, 2.0f, 3.0f, 4.0f);
         * boolean nanEq = withNaN.equals(FloatTuple.of(Float.NaN, 2.0f, 3.0f, 4.0f));   // returns true
         *
         * boolean notEq = t1.equals("not a tuple");   // returns false
         * }</pre>
         *
         * @param obj the object to compare with
         * @return {@code true} if obj is a FloatTuple.FloatTuple4 with equal elements
         */
        @Override
        public boolean equals(final Object obj) {
            if (this == obj) {
                return true;
            } else if (!(obj instanceof final FloatTuple4 other)) {
                return false;
            } else {
                return N.equals(_1, other._1) && N.equals(_2, other._2) && N.equals(_3, other._3) && N.equals(_4, other._4);
            }
        }

        /**
         * Returns a string representation of this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple4 t = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f);
         * String s = t.toString();   // returns "(1.0, 2.0, 3.0, 4.0)"
         *
         * FloatTuple.FloatTuple4 neg = FloatTuple.of(-1.5f, -2.5f, -3.5f, -4.5f);
         * String s2 = neg.toString();   // returns "(-1.5, -2.5, -3.5, -4.5)"
         *
         * FloatTuple.FloatTuple4 withNaN = FloatTuple.of(Float.NaN, 1.0f, 2.0f, 3.0f);
         * String s3 = withNaN.toString();   // returns "(NaN, 1.0, 2.0, 3.0)"
         *
         * FloatTuple.FloatTuple4 withInf = FloatTuple.of(Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY, 0.0f, 0.0f);
         * String s4 = withInf.toString();   // returns "(Infinity, -Infinity, 0.0, 0.0)"
         * }</pre>
         *
         * @return {@code "(_1, _2, _3, _4)"}
         */
        @Override
        public String toString() {
            return "(" + _1 + ", " + _2 + ", " + _3 + ", " + _4 + ")";
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public float[] toArray() {
            return new float[] { _1, _2, _3, _4 };
        }

        /**
         * Returns the internal array of float elements.
         * The array is lazily initialized on first access.
         * <p><b>&#9888;&#65039; Warning:</b> The returned array is the internal representation of this tuple.
         * Modifying the returned array will compromise the immutability of this tuple.
         * Use {@link #toArray()} instead if you need an array that can be safely modified.
         * </p>
         *
         * @return the internal array of float elements
         */
        @Override
        float[] elements() {
            float[] a = elements;

            if (a == null) {
                elements = a = new float[] { _1, _2, _3, _4 };
            }

            return a;
        }
    }

    /**
     * A {@code FloatTuple} containing exactly five {@code float} elements.
     * <p>
     * Provides direct access to elements through public final fields {@code _1} through {@code _5}.
     * Unlike arity 2–3, this type does not
     * add element-unpacking {@code accept}/{@code map}/{@code filter} overloads; use
     * {@link #forEach(Throwables.FloatConsumer)}, {@link #stream()}, or the inherited whole-tuple
     * helpers on {@link FloatTuple}.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.FloatTuple5 tuple = FloatTuple.of(10.0f, 20.0f, 30.0f, 40.0f, 50.0f);
     * float first = tuple._1;  // 10.0f
     * float fifth = tuple._5;  // 50.0f
     * float sum = tuple.sum();  // 150.0f
     * }</pre>
     *
     */
    public static final class FloatTuple5 extends FloatTuple<FloatTuple5> {

        /** The first float value in this tuple. */
        public final float _1;
        /** The second float value in this tuple. */
        public final float _2;
        /** The third float value in this tuple. */
        public final float _3;
        /** The fourth float value in this tuple. */
        public final float _4;
        /** The fifth float value in this tuple. */
        public final float _5;

        /**
         * Package-private no-arg constructor; all elements are initialized to {@code 0.0f}.
         */
        FloatTuple5() {
            this(0, 0, 0, 0, 0);
        }

        /**
         * Package-private constructor creating a tuple with the specified elements.
         *
         * @param _1 the first float value
         * @param _2 the second float value
         * @param _3 the third float value
         * @param _4 the fourth float value
         * @param _5 the fifth float value
         */
        FloatTuple5(final float _1, final float _2, final float _3, final float _4, final float _5) {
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
         * FloatTuple.FloatTuple5 t = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f);
         * int n = t.arity();   // returns 5
         *
         * FloatTuple.FloatTuple5 neg = FloatTuple.of(-1.5f, -2.5f, -3.5f, -4.5f, -5.5f);
         * int n2 = neg.arity();   // returns 5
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
         * Any {@code NaN} element causes the result to be {@code NaN}, and {@code -0.0f} is
         * treated as less than {@code +0.0f}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple5 t = FloatTuple.of(3.0f, 1.0f, 5.0f, 2.0f, 4.0f);
         * float m = t.min();   // returns 1.0f
         *
         * FloatTuple.FloatTuple5 dups = FloatTuple.of(7.0f, 7.0f, 7.0f, 7.0f, 7.0f);
         * float m2 = dups.min();   // returns 7.0f
         *
         * FloatTuple.FloatTuple5 withNeg = FloatTuple.of(-5.0f, 1.0f, 2.0f, 3.0f, 4.0f);
         * float m3 = withNeg.min();   // returns -5.0f
         *
         * FloatTuple.FloatTuple5 withNaN = FloatTuple.of(Float.NaN, 1.0f, 2.0f, 3.0f, 4.0f);
         * float m4 = withNaN.min();   // returns NaN
         * }</pre>
         *
         * @return the smallest of {@code _1} through {@code _5}
         */
        @Override
        public float min() {
            return Math.min(Math.min(Math.min(_1, _2), Math.min(_3, _4)), _5);
        }

        /**
         * Returns the maximum value among the five elements.
         * Any {@code NaN} element causes the result to be {@code NaN}, and {@code +0.0f} is
         * treated as greater than {@code -0.0f}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple5 t = FloatTuple.of(3.0f, 1.0f, 5.0f, 2.0f, 4.0f);
         * float m = t.max();   // returns 5.0f
         *
         * FloatTuple.FloatTuple5 dups = FloatTuple.of(7.0f, 7.0f, 7.0f, 7.0f, 7.0f);
         * float m2 = dups.max();   // returns 7.0f
         *
         * FloatTuple.FloatTuple5 withNeg = FloatTuple.of(-5.0f, -1.0f, -2.0f, -3.0f, -4.0f);
         * float m3 = withNeg.max();   // returns -1.0f
         *
         * FloatTuple.FloatTuple5 withNaN = FloatTuple.of(Float.NaN, 1.0f, 2.0f, 3.0f, 4.0f);
         * float m4 = withNaN.max();   // returns NaN
         * }</pre>
         *
         * @return the largest of {@code _1} through {@code _5}
         */
        @Override
        public float max() {
            return Math.max(Math.max(Math.max(_1, _2), Math.max(_3, _4)), _5);
        }

        /**
         * Returns the sum of the five elements.
         * If any element is {@code NaN}, the result is {@code NaN}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple5 t = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f);
         * float s = t.sum();   // returns 15.0f
         *
         * FloatTuple.FloatTuple5 neg = FloatTuple.of(-1.0f, -2.0f, -3.0f, -4.0f, -5.0f);
         * float s2 = neg.sum();   // returns -15.0f
         *
         * FloatTuple.FloatTuple5 withNaN = FloatTuple.of(Float.NaN, 1.0f, 2.0f, 3.0f, 4.0f);
         * float s3 = withNaN.sum();   // returns NaN
         *
         * FloatTuple.FloatTuple5 withInf = FloatTuple.of(Float.POSITIVE_INFINITY, 1.0f, 2.0f, 3.0f, 4.0f);
         * float s4 = withInf.sum();   // returns Float.POSITIVE_INFINITY
         * }</pre>
         *
         * @return the sum of {@code _1} through {@code _5}
         */
        @Override
        public float sum() {
            return (float) sumToDouble(_1, _2, _3, _4, _5);
        }

        /**
         * Returns the arithmetic mean of the five elements as an {@code OptionalDouble}.
         * If any element is {@code NaN}, the result is {@code NaN}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple5 t = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f);
         * t.average();   // returns OptionalDouble.of(3.0)
         *
         * FloatTuple.FloatTuple5 neg = FloatTuple.of(-1.0f, -2.0f, -3.0f, -4.0f, -5.0f);
         * neg.average();   // returns OptionalDouble.of(-3.0)
         *
         * FloatTuple.FloatTuple5 withNaN = FloatTuple.of(Float.NaN, 1.0f, 2.0f, 3.0f, 4.0f);
         * withNaN.average();   // returns OptionalDouble.of(Double.NaN)
         *
         * FloatTuple.FloatTuple5 withInf = FloatTuple.of(Float.POSITIVE_INFINITY, 1.0f, 2.0f, 3.0f, 4.0f);
         * withInf.average();   // returns OptionalDouble.of(Double.POSITIVE_INFINITY)
         * }</pre>
         *
         * @return the average of {@code _1} through {@code _5} as an {@code OptionalDouble}
         */
        @Override
        public OptionalDouble average() {
            return OptionalDouble.of(sumToDouble(_1, _2, _3, _4, _5) / 5d);
        }

        /**
         * Returns the statistical median of this quintuple as a {@code double}.
         * <p>
         * With five elements the middle value when sorted under {@link Float#compare(float, float)}
         * is both the lower median and the statistical median.
         * </p>
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f).median();   // 3.0
         * FloatTuple.of(5.0f, 1.0f, 4.0f, 2.0f, 3.0f).median();   // 3.0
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
         * Returns the lower median of this quintuple: the middle value under
         * {@link Float#compare(float, float)} ordering.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f).lowerMedian();   // 3.0f
         * FloatTuple.of(5.0f, 1.0f, 4.0f, 2.0f, 3.0f).lowerMedian();   // 3.0f
         * }</pre>
         *
         * @return the middle float value when sorted
         * @see #median()
         */
        @Override
        public float lowerMedian() {
            // 6-comparison selection network for the median of 5 elements under Float.compare ordering.
            final float a, b;
            if (Float.compare(_1, _2) <= 0) {
                a = _1;
                b = _2;
            } else {
                a = _2;
                b = _1;
            }

            final float c, d;
            if (Float.compare(_3, _4) <= 0) {
                c = _3;
                d = _4;
            } else {
                c = _4;
                d = _3;
            }

            final float e, f;
            if (Float.compare(a, c) < 0) {
                if (Float.compare(b, _5) <= 0) {
                    e = b;
                    f = _5;
                } else {
                    e = _5;
                    f = b;
                }

                if (Float.compare(e, c) < 0) {
                    return Float.compare(c, f) <= 0 ? c : f;
                } else {
                    return Float.compare(e, d) <= 0 ? e : d;
                }
            } else {
                if (Float.compare(d, _5) <= 0) {
                    e = d;
                    f = _5;
                } else {
                    e = _5;
                    f = d;
                }

                if (Float.compare(e, a) < 0) {
                    return Float.compare(a, f) <= 0 ? a : f;
                } else {
                    return Float.compare(e, b) <= 0 ? e : b;
                }
            }
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple5 t = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f);
         * FloatTuple.FloatTuple5 r = t.reversed();
         * // r._1 == 5.0f, r._2 == 4.0f, r._3 == 3.0f, r._4 == 2.0f, r._5 == 1.0f
         *
         * FloatTuple.FloatTuple5 dups = FloatTuple.of(1.5f, 1.5f, 2.5f, 2.5f, 3.5f);
         * FloatTuple.FloatTuple5 r2 = dups.reversed();
         * // r2._1 == 3.5f, r2._5 == 1.5f
         *
         * FloatTuple.FloatTuple5 neg = FloatTuple.of(-1.0f, -2.0f, -3.0f, -4.0f, -5.0f);
         * FloatTuple.FloatTuple5 r3 = neg.reversed();
         * // r3._1 == -5.0f, r3._5 == -1.0f
         *
         * FloatTuple.FloatTuple5 withNaN = FloatTuple.of(Float.NaN, 1.0f, 2.0f, 3.0f, 4.0f);
         * FloatTuple.FloatTuple5 r4 = withNaN.reversed();
         * // r4._1 == 4.0f, r4._5 is NaN
         * }</pre>
         *
         * @return a new FloatTuple.FloatTuple5 with (_5, _4, _3, _2, _1)
         */
        @Override
        public FloatTuple5 reversed() {
            return new FloatTuple5(_5, _4, _3, _2, _1);
        }

        /**
         * Checks if this tuple contains the specified float value.
         * Comparisons use {@link Float#compare(float, float)} semantics, so {@code NaN}
         * matches {@code NaN} and {@code +0.0f} does not match {@code -0.0f}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple5 t = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f);
         * boolean b1 = t.contains(3.0f);   // returns true
         * boolean b2 = t.contains(6.0f);   // returns false
         *
         * FloatTuple.FloatTuple5 withNaN = FloatTuple.of(Float.NaN, 1.0f, 2.0f, 3.0f, 4.0f);
         * boolean b3 = withNaN.contains(Float.NaN);   // returns true
         *
         * FloatTuple.FloatTuple5 withInf = FloatTuple.of(Float.NEGATIVE_INFINITY, 1.0f, 2.0f, 3.0f, 4.0f);
         * boolean b4 = withInf.contains(Float.NEGATIVE_INFINITY);   // returns true
         * boolean b5 = withInf.contains(Float.POSITIVE_INFINITY);   // returns false
         * }</pre>
         *
         * @param value the float value to search for
         * @return {@code true} if any of {@code _1} through {@code _5} equals
         *         {@code value}, {@code false} otherwise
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
         * Performs the given action for each element in order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple5 t = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f);
         * java.util.List<Float> list = new java.util.ArrayList<>();
         * t.forEach(e -> list.add(e));   // list becomes [1.0, 2.0, 3.0, 4.0, 5.0]
         *
         * float[] sum = {0.0f};
         * t.forEach(e -> sum[0] += e);   // sum[0] == 15.0f
         *
         * FloatTuple.FloatTuple5 neg = FloatTuple.of(-1.0f, -2.0f, -3.0f, -4.0f, -5.0f);
         * java.util.List<Float> neg2 = new java.util.ArrayList<>();
         * neg.forEach(e -> neg2.add(e));   // neg2 becomes [-1.0, -2.0, -3.0, -4.0, -5.0]
         *
         * // forEach(null) throws IllegalArgumentException
         * }</pre>
         *
         * @param <E> the type of exception that may be thrown by the action
         * @param action the action to perform; must not be {@code null}
         * @throws IllegalArgumentException if {@code action} is {@code null}
         * @throws E if {@code action} throws while processing a tuple element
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
         * Returns a hash code for this tuple based on all five elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple5 t1 = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f);
         * FloatTuple.FloatTuple5 t2 = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f);
         * boolean same = (t1.hashCode() == t2.hashCode()); // returns true
         *
         * FloatTuple.FloatTuple5 t3 = FloatTuple.of(5.0f, 4.0f, 3.0f, 2.0f, 1.0f);
         * boolean diff = (t1.hashCode() == t3.hashCode());   // returns false
         *
         * FloatTuple.FloatTuple5 withNaN = FloatTuple.of(Float.NaN, 2.0f, 3.0f, 4.0f, 5.0f);
         * int h = withNaN.hashCode();   // well-defined (NaN values use the canonical NaN hash)
         *
         * FloatTuple.FloatTuple5 neg = FloatTuple.of(-1.0f, -2.0f, -3.0f, -4.0f, -5.0f);
         * int h2 = neg.hashCode();   // well-defined, differs from positive counterpart
         * }</pre>
         *
         * @return the hash code
         */
        @Override
        public int hashCode() {
            int result = Float.hashCode(_1);
            result = 31 * result + Float.hashCode(_2);
            result = 31 * result + Float.hashCode(_3);
            result = 31 * result + Float.hashCode(_4);
            return 31 * result + Float.hashCode(_5);
        }

        /**
         * Compares this tuple to another object for equality.
         * Element equality follows {@link Float#compare(float, float)} / {@code N.equals} semantics:
         * {@code NaN} equals {@code NaN}, and {@code +0.0f} is not equal to {@code -0.0f}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple5 t1 = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f);
         * FloatTuple.FloatTuple5 t2 = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f);
         * boolean eq = t1.equals(t2);   // returns true
         *
         * FloatTuple.FloatTuple5 t3 = FloatTuple.of(5.0f, 4.0f, 3.0f, 2.0f, 1.0f);
         * boolean ne = t1.equals(t3);   // returns false
         *
         * FloatTuple.FloatTuple5 withNaN = FloatTuple.of(Float.NaN, 2.0f, 3.0f, 4.0f, 5.0f);
         * boolean nanEq = withNaN.equals(FloatTuple.of(Float.NaN, 2.0f, 3.0f, 4.0f, 5.0f));   // returns true
         *
         * boolean notEq = t1.equals("not a tuple");   // returns false
         * }</pre>
         *
         * @param obj the object to compare with
         * @return {@code true} if obj is a FloatTuple.FloatTuple5 with equal elements
         */
        @Override
        public boolean equals(final Object obj) {
            if (this == obj) {
                return true;
            } else if (!(obj instanceof final FloatTuple5 other)) {
                return false;
            } else {
                return N.equals(_1, other._1) && N.equals(_2, other._2) && N.equals(_3, other._3) && N.equals(_4, other._4) && N.equals(_5, other._5);
            }
        }

        /**
         * Returns a string representation of this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple5 t = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f);
         * String s = t.toString();   // returns "(1.0, 2.0, 3.0, 4.0, 5.0)"
         *
         * FloatTuple.FloatTuple5 neg = FloatTuple.of(-1.5f, -2.5f, -3.5f, -4.5f, -5.5f);
         * String s2 = neg.toString();   // returns "(-1.5, -2.5, -3.5, -4.5, -5.5)"
         *
         * FloatTuple.FloatTuple5 withNaN = FloatTuple.of(Float.NaN, 1.0f, 2.0f, 3.0f, 4.0f);
         * String s3 = withNaN.toString();   // returns "(NaN, 1.0, 2.0, 3.0, 4.0)"
         *
         * FloatTuple.FloatTuple5 withInf = FloatTuple.of(Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY, 0.0f, 0.0f, 1.0f);
         * String s4 = withInf.toString();   // returns "(Infinity, -Infinity, 0.0, 0.0, 1.0)"
         * }</pre>
         *
         * @return {@code "(_1, _2, _3, _4, _5)"}
         */
        @Override
        public String toString() {
            return "(" + _1 + ", " + _2 + ", " + _3 + ", " + _4 + ", " + _5 + ")";
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public float[] toArray() {
            return new float[] { _1, _2, _3, _4, _5 };
        }

        /**
         * Returns the internal array of float elements.
         * The array is lazily initialized on first access.
         * <p><b>&#9888;&#65039; Warning:</b> The returned array is the internal representation of this tuple.
         * Modifying the returned array will compromise the immutability of this tuple.
         * Use {@link #toArray()} instead if you need an array that can be safely modified.
         * </p>
         *
         * @return the internal array of float elements
         */
        @Override
        float[] elements() {
            float[] a = elements;

            if (a == null) {
                elements = a = new float[] { _1, _2, _3, _4, _5 };
            }

            return a;
        }
    }

    /**
     * A {@code FloatTuple} containing exactly six {@code float} elements.
     * <p>
     * Provides direct access to elements through public final fields {@code _1} through {@code _6}.
     * Unlike arity 2–3, this type does not
     * add element-unpacking {@code accept}/{@code map}/{@code filter} overloads; use
     * {@link #forEach(Throwables.FloatConsumer)}, {@link #stream()}, or the inherited whole-tuple
     * helpers on {@link FloatTuple}.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.FloatTuple6 tuple = FloatTuple.of(10.0f, 20.0f, 30.0f, 40.0f, 50.0f, 60.0f);
     * float first = tuple._1;                            // 10.0f
     * float sixth = tuple._6;                            // 60.0f
     * FloatTuple.FloatTuple6 reversed = tuple.reversed();  // (60, 50, 40, 30, 20, 10)
     * }</pre>
     *
     */
    public static final class FloatTuple6 extends FloatTuple<FloatTuple6> {

        /** The first float value in this tuple. */
        public final float _1;
        /** The second float value in this tuple. */
        public final float _2;
        /** The third float value in this tuple. */
        public final float _3;
        /** The fourth float value in this tuple. */
        public final float _4;
        /** The fifth float value in this tuple. */
        public final float _5;
        /** The sixth float value in this tuple. */
        public final float _6;

        /**
         * Package-private no-arg constructor; all elements are initialized to {@code 0.0f}.
         */
        FloatTuple6() {
            this(0, 0, 0, 0, 0, 0);
        }

        /**
         * Package-private constructor creating a tuple with the specified elements.
         *
         * @param _1 the first float value
         * @param _2 the second float value
         * @param _3 the third float value
         * @param _4 the fourth float value
         * @param _5 the fifth float value
         * @param _6 the sixth float value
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
         * Returns the number of elements in this tuple, which is always 6.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple6 t = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f);
         * int n = t.arity();   // returns 6
         *
         * FloatTuple.FloatTuple6 neg = FloatTuple.of(-1.5f, -2.5f, -3.5f, -4.5f, -5.5f, -6.5f);
         * int n2 = neg.arity();   // returns 6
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
         * Any {@code NaN} element causes the result to be {@code NaN}, and {@code -0.0f} is
         * treated as less than {@code +0.0f}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple6 t = FloatTuple.of(3.0f, 1.0f, 6.0f, 2.0f, 5.0f, 4.0f);
         * float m = t.min();   // returns 1.0f
         *
         * FloatTuple.FloatTuple6 dups = FloatTuple.of(9.0f, 9.0f, 9.0f, 9.0f, 9.0f, 9.0f);
         * float m2 = dups.min();   // returns 9.0f
         *
         * FloatTuple.FloatTuple6 withNeg = FloatTuple.of(-6.0f, 1.0f, 2.0f, 3.0f, 4.0f, 5.0f);
         * float m3 = withNeg.min();   // returns -6.0f
         *
         * FloatTuple.FloatTuple6 withNaN = FloatTuple.of(Float.NaN, 1.0f, 2.0f, 3.0f, 4.0f, 5.0f);
         * float m4 = withNaN.min();   // returns NaN
         * }</pre>
         *
         * @return the smallest of {@code _1} through {@code _6}
         */
        @Override
        public float min() {
            return Math.min(Math.min(Math.min(_1, _2), Math.min(_3, _4)), Math.min(_5, _6));
        }

        /**
         * Returns the maximum value among the six elements.
         * Any {@code NaN} element causes the result to be {@code NaN}, and {@code +0.0f} is
         * treated as greater than {@code -0.0f}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple6 t = FloatTuple.of(3.0f, 1.0f, 6.0f, 2.0f, 5.0f, 4.0f);
         * float m = t.max();   // returns 6.0f
         *
         * FloatTuple.FloatTuple6 dups = FloatTuple.of(9.0f, 9.0f, 9.0f, 9.0f, 9.0f, 9.0f);
         * float m2 = dups.max();   // returns 9.0f
         *
         * FloatTuple.FloatTuple6 withNeg = FloatTuple.of(-6.0f, -5.0f, -4.0f, -3.0f, -2.0f, -1.0f);
         * float m3 = withNeg.max();   // returns -1.0f
         *
         * FloatTuple.FloatTuple6 withNaN = FloatTuple.of(Float.NaN, 1.0f, 2.0f, 3.0f, 4.0f, 5.0f);
         * float m4 = withNaN.max();   // returns NaN
         * }</pre>
         *
         * @return the largest of {@code _1} through {@code _6}
         */
        @Override
        public float max() {
            return Math.max(Math.max(Math.max(_1, _2), Math.max(_3, _4)), Math.max(_5, _6));
        }

        /**
         * Returns the sum of the six elements.
         * If any element is {@code NaN}, the result is {@code NaN}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple6 t = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f);
         * float s = t.sum();   // returns 21.0f
         *
         * FloatTuple.FloatTuple6 neg = FloatTuple.of(-1.0f, -2.0f, -3.0f, -4.0f, -5.0f, -6.0f);
         * float s2 = neg.sum();   // returns -21.0f
         *
         * FloatTuple.FloatTuple6 withNaN = FloatTuple.of(Float.NaN, 1.0f, 2.0f, 3.0f, 4.0f, 5.0f);
         * float s3 = withNaN.sum();   // returns NaN
         *
         * FloatTuple.FloatTuple6 withInf = FloatTuple.of(Float.POSITIVE_INFINITY, 1.0f, 2.0f, 3.0f, 4.0f, 5.0f);
         * float s4 = withInf.sum();   // returns Float.POSITIVE_INFINITY
         * }</pre>
         *
         * @return the sum of {@code _1} through {@code _6}
         */
        @Override
        public float sum() {
            return (float) sumToDouble(_1, _2, _3, _4, _5, _6);
        }

        /**
         * Returns the arithmetic mean of the six elements as an {@code OptionalDouble}.
         * If any element is {@code NaN}, the result is {@code NaN}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple6 t = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f);
         * t.average();   // returns OptionalDouble.of(3.5)
         *
         * FloatTuple.FloatTuple6 neg = FloatTuple.of(-1.0f, -2.0f, -3.0f, -4.0f, -5.0f, -6.0f);
         * neg.average();   // returns OptionalDouble.of(-3.5)
         *
         * FloatTuple.FloatTuple6 withNaN = FloatTuple.of(Float.NaN, 1.0f, 2.0f, 3.0f, 4.0f, 5.0f);
         * withNaN.average();   // returns OptionalDouble.of(Double.NaN)
         *
         * FloatTuple.FloatTuple6 withInf = FloatTuple.of(Float.POSITIVE_INFINITY, 1.0f, 2.0f, 3.0f, 4.0f, 5.0f);
         * withInf.average();   // returns OptionalDouble.of(Double.POSITIVE_INFINITY)
         * }</pre>
         *
         * @return the average of {@code _1} through {@code _6} as an {@code OptionalDouble}
         */
        @Override
        public OptionalDouble average() {
            return OptionalDouble.of(sumToDouble(_1, _2, _3, _4, _5, _6) / 6d);
        }

        /**
         * Returns the statistical median of this 6-element tuple as a {@code double}:
         * the arithmetic mean of the two middle values when the six elements are sorted
         * under {@link Float#compare(float, float)} ordering ({@code NaN} largest, {@code -0.0f} before {@code 0.0f}).
         * The mean is IEEE-754 arithmetic, so {@code +Infinity} and {@code -Infinity} middle values yield {@code NaN}; see {@link FloatTuple#median()}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f).median();   // 3.5
         * FloatTuple.of(6.0f, 1.0f, 4.0f, 2.0f, 5.0f, 3.0f).median();   // 3.5
         * }</pre>
         *
         * @return the statistical median of the six elements as a {@code double}
         * @see #lowerMedian()
         */
        @Override
        public double median() {
            // Register selection network for the two middle ranks (2 and 3) without array allocation.
            float v0 = _1, v1 = _2, v2 = _3, v3 = _4, v4 = _5, v5 = _6;
            float t;
            if (Float.compare(v0, v1) > 0) {
                t = v0;
                v0 = v1;
                v1 = t;
            }
            if (Float.compare(v2, v3) > 0) {
                t = v2;
                v2 = v3;
                v3 = t;
            }
            if (Float.compare(v4, v5) > 0) {
                t = v4;
                v4 = v5;
                v5 = t;
            }
            if (Float.compare(v0, v2) > 0) {
                t = v0;
                v0 = v2;
                v2 = t;
            }
            if (Float.compare(v1, v4) > 0) {
                t = v1;
                v1 = v4;
                v4 = t;
            }
            if (Float.compare(v3, v5) > 0) {
                t = v3;
                v3 = v5;
                v5 = t;
            }
            if (Float.compare(v0, v1) > 0) {
                v1 = v0;
            }
            if (Float.compare(v2, v3) > 0) {
                t = v2;
                v2 = v3;
                v3 = t;
            }
            if (Float.compare(v4, v5) > 0) {
                v4 = v5;
            }
            if (Float.compare(v1, v2) > 0) {
                v2 = v1;
            }
            if (Float.compare(v3, v4) > 0) {
                v3 = v4;
            }
            return ((double) v2 + v3) / 2d;
        }

        /**
         * Returns the lower median of this 6-element tuple: the lower of the two middle values when the six elements are sorted
         * under {@link Float#compare(float, float)} ordering ({@code NaN} largest, {@code -0.0f} before {@code 0.0f}).
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f).lowerMedian();   // 3.0f
         * FloatTuple.of(6.0f, 1.0f, 4.0f, 2.0f, 5.0f, 3.0f).lowerMedian();   // 3.0f
         * }</pre>
         *
         * @return the lower-median float value when the six elements are sorted
         * @see #median()
         */
        @Override
        public float lowerMedian() {
            // Register selection network for rank 2 without array allocation.
            float v0 = _1, v1 = _2, v2 = _3, v3 = _4, v4 = _5, v5 = _6;
            float t;
            if (Float.compare(v0, v1) > 0) {
                t = v0;
                v0 = v1;
                v1 = t;
            }
            if (Float.compare(v2, v3) > 0) {
                t = v2;
                v2 = v3;
                v3 = t;
            }
            if (Float.compare(v4, v5) > 0) {
                t = v4;
                v4 = v5;
                v5 = t;
            }
            if (Float.compare(v0, v2) > 0) {
                t = v0;
                v0 = v2;
                v2 = t;
            }
            if (Float.compare(v1, v4) > 0) {
                t = v1;
                v1 = v4;
                v4 = t;
            }
            if (Float.compare(v3, v5) > 0) {
                t = v3;
                v3 = v5;
                v5 = t;
            }
            if (Float.compare(v0, v1) > 0) {
                v1 = v0;
            }
            if (Float.compare(v2, v3) > 0) {
                t = v2;
                v2 = v3;
                v3 = t;
            }
            if (Float.compare(v4, v5) > 0) {
                v4 = v5;
            }
            if (Float.compare(v1, v2) > 0) {
                v2 = v1;
            }
            if (Float.compare(v3, v4) > 0) {
                v3 = v4;
            }
            if (Float.compare(v2, v3) > 0) {
                v2 = v3;
            }
            return v2;
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple6 t = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f);
         * FloatTuple.FloatTuple6 r = t.reversed();
         * // r._1 == 6.0f, r._2 == 5.0f, r._3 == 4.0f, r._4 == 3.0f, r._5 == 2.0f, r._6 == 1.0f
         *
         * FloatTuple.FloatTuple6 dups = FloatTuple.of(1.5f, 1.5f, 2.5f, 2.5f, 3.5f, 3.5f);
         * FloatTuple.FloatTuple6 r2 = dups.reversed();
         * // r2._1 == 3.5f, r2._6 == 1.5f
         *
         * FloatTuple.FloatTuple6 neg = FloatTuple.of(-1.0f, -2.0f, -3.0f, -4.0f, -5.0f, -6.0f);
         * FloatTuple.FloatTuple6 r3 = neg.reversed();
         * // r3._1 == -6.0f, r3._6 == -1.0f
         *
         * FloatTuple.FloatTuple6 withNaN = FloatTuple.of(Float.NaN, 1.0f, 2.0f, 3.0f, 4.0f, 5.0f);
         * FloatTuple.FloatTuple6 r4 = withNaN.reversed();
         * // r4._1 == 5.0f, r4._6 is NaN
         * }</pre>
         *
         * @return a new FloatTuple.FloatTuple6 with (_6, _5, _4, _3, _2, _1)
         */
        @Override
        public FloatTuple6 reversed() {
            return new FloatTuple6(_6, _5, _4, _3, _2, _1);
        }

        /**
         * Checks if this tuple contains the specified float value.
         * Comparisons use {@link Float#compare(float, float)} semantics, so {@code NaN}
         * matches {@code NaN} and {@code +0.0f} does not match {@code -0.0f}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple6 t = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f);
         * boolean b1 = t.contains(4.0f);   // returns true
         * boolean b2 = t.contains(7.0f);   // returns false
         *
         * FloatTuple.FloatTuple6 withNaN = FloatTuple.of(Float.NaN, 1.0f, 2.0f, 3.0f, 4.0f, 5.0f);
         * boolean b3 = withNaN.contains(Float.NaN);   // returns true
         *
         * FloatTuple.FloatTuple6 withInf = FloatTuple.of(Float.NEGATIVE_INFINITY, 1.0f, 2.0f, 3.0f, 4.0f, 5.0f);
         * boolean b4 = withInf.contains(Float.NEGATIVE_INFINITY);   // returns true
         * boolean b5 = withInf.contains(Float.POSITIVE_INFINITY);   // returns false
         * }</pre>
         *
         * @param value the float value to search for
         * @return {@code true} if any of {@code _1} through {@code _6} equals
         *         {@code value}, {@code false} otherwise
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
         * Performs the given action for each element in order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple6 t = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f);
         * java.util.List<Float> list = new java.util.ArrayList<>();
         * t.forEach(e -> list.add(e));   // list becomes [1.0, 2.0, 3.0, 4.0, 5.0, 6.0]
         *
         * float[] sum = {0.0f};
         * t.forEach(e -> sum[0] += e);   // sum[0] == 21.0f
         *
         * FloatTuple.FloatTuple6 neg = FloatTuple.of(-1.0f, -2.0f, -3.0f, -4.0f, -5.0f, -6.0f);
         * java.util.List<Float> neg2 = new java.util.ArrayList<>();
         * neg.forEach(e -> neg2.add(e));   // neg2 becomes [-1.0, -2.0, -3.0, -4.0, -5.0, -6.0]
         *
         * // forEach(null) throws IllegalArgumentException
         * }</pre>
         *
         * @param <E> the type of exception that may be thrown by the action
         * @param action the action to perform; must not be {@code null}
         * @throws IllegalArgumentException if {@code action} is {@code null}
         * @throws E if {@code action} throws while processing a tuple element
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
         * Returns a hash code for this tuple based on all six elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple6 t1 = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f);
         * FloatTuple.FloatTuple6 t2 = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f);
         * boolean same = (t1.hashCode() == t2.hashCode()); // returns true
         *
         * FloatTuple.FloatTuple6 t3 = FloatTuple.of(6.0f, 5.0f, 4.0f, 3.0f, 2.0f, 1.0f);
         * boolean diff = (t1.hashCode() == t3.hashCode());   // returns false
         *
         * FloatTuple.FloatTuple6 withNaN = FloatTuple.of(Float.NaN, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f);
         * int h = withNaN.hashCode();   // well-defined (NaN values use the canonical NaN hash)
         *
         * FloatTuple.FloatTuple6 neg = FloatTuple.of(-1.0f, -2.0f, -3.0f, -4.0f, -5.0f, -6.0f);
         * int h2 = neg.hashCode();
         * boolean collision = (h2 == t1.hashCode()); // returns true: unequal tuples can share a hash code
         * boolean unequal = !neg.equals(t1);         // returns true
         * }</pre>
         *
         * @return the hash code
         */
        @Override
        public int hashCode() {
            int result = Float.hashCode(_1);
            result = 31 * result + Float.hashCode(_2);
            result = 31 * result + Float.hashCode(_3);
            result = 31 * result + Float.hashCode(_4);
            result = 31 * result + Float.hashCode(_5);
            return 31 * result + Float.hashCode(_6);
        }

        /**
         * Compares this tuple to another object for equality.
         * Element equality follows {@link Float#compare(float, float)} / {@code N.equals} semantics:
         * {@code NaN} equals {@code NaN}, and {@code +0.0f} is not equal to {@code -0.0f}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple6 t1 = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f);
         * FloatTuple.FloatTuple6 t2 = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f);
         * boolean eq = t1.equals(t2);   // returns true
         *
         * FloatTuple.FloatTuple6 t3 = FloatTuple.of(6.0f, 5.0f, 4.0f, 3.0f, 2.0f, 1.0f);
         * boolean ne = t1.equals(t3);   // returns false
         *
         * FloatTuple.FloatTuple6 withNaN = FloatTuple.of(Float.NaN, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f);
         * boolean nanEq = withNaN.equals(FloatTuple.of(Float.NaN, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f));   // returns true
         *
         * boolean notEq = t1.equals("not a tuple");   // returns false
         * }</pre>
         *
         * @param obj the object to compare with
         * @return {@code true} if obj is a FloatTuple.FloatTuple6 with equal elements
         */
        @Override
        public boolean equals(final Object obj) {
            if (this == obj) {
                return true;
            } else if (!(obj instanceof final FloatTuple6 other)) {
                return false;
            } else {
                return N.equals(_1, other._1) && N.equals(_2, other._2) && N.equals(_3, other._3) && N.equals(_4, other._4) && N.equals(_5, other._5)
                        && N.equals(_6, other._6);
            }
        }

        /**
         * Returns a string representation of this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple6 t = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f);
         * String s = t.toString();   // returns "(1.0, 2.0, 3.0, 4.0, 5.0, 6.0)"
         *
         * FloatTuple.FloatTuple6 neg = FloatTuple.of(-1.5f, -2.5f, -3.5f, -4.5f, -5.5f, -6.5f);
         * String s2 = neg.toString();   // returns "(-1.5, -2.5, -3.5, -4.5, -5.5, -6.5)"
         *
         * FloatTuple.FloatTuple6 withNaN = FloatTuple.of(Float.NaN, 1.0f, 2.0f, 3.0f, 4.0f, 5.0f);
         * String s3 = withNaN.toString();   // returns "(NaN, 1.0, 2.0, 3.0, 4.0, 5.0)"
         *
         * FloatTuple.FloatTuple6 withInf = FloatTuple.of(Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY, 0.0f, 0.0f, 1.0f, 2.0f);
         * String s4 = withInf.toString();   // returns "(Infinity, -Infinity, 0.0, 0.0, 1.0, 2.0)"
         * }</pre>
         *
         * @return {@code "(_1, _2, _3, _4, _5, _6)"}
         */
        @Override
        public String toString() {
            return "(" + _1 + ", " + _2 + ", " + _3 + ", " + _4 + ", " + _5 + ", " + _6 + ")";
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public float[] toArray() {
            return new float[] { _1, _2, _3, _4, _5, _6 };
        }

        /**
         * Returns the internal array of float elements.
         * The array is lazily initialized on first access.
         * <p><b>&#9888;&#65039; Warning:</b> The returned array is the internal representation of this tuple.
         * Modifying the returned array will compromise the immutability of this tuple.
         * Use {@link #toArray()} instead if you need an array that can be safely modified.
         * </p>
         *
         * @return the internal array of float elements
         */
        @Override
        float[] elements() {
            float[] a = elements;

            if (a == null) {
                elements = a = new float[] { _1, _2, _3, _4, _5, _6 };
            }

            return a;
        }
    }

    /**
     * A {@code FloatTuple} containing exactly seven {@code float} elements.
     * <p>
     * Provides direct access to elements through public final fields {@code _1} through {@code _7}.
     * Unlike arity 2–3, this type does not
     * add element-unpacking {@code accept}/{@code map}/{@code filter} overloads; use
     * {@link #forEach(Throwables.FloatConsumer)}, {@link #stream()}, or the inherited whole-tuple
     * helpers on {@link FloatTuple}.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.FloatTuple7 tuple = FloatTuple.of(10.0f, 20.0f, 30.0f, 40.0f, 50.0f, 60.0f, 70.0f);
     * float first = tuple._1;           // 10.0f
     * float seventh = tuple._7;         // 70.0f
     * float[] array = tuple.toArray();  // [10, 20, 30, 40, 50, 60, 70]
     * }</pre>
     *
     */
    public static final class FloatTuple7 extends FloatTuple<FloatTuple7> {

        /** The first float value in this tuple. */
        public final float _1;
        /** The second float value in this tuple. */
        public final float _2;
        /** The third float value in this tuple. */
        public final float _3;
        /** The fourth float value in this tuple. */
        public final float _4;
        /** The fifth float value in this tuple. */
        public final float _5;
        /** The sixth float value in this tuple. */
        public final float _6;
        /** The seventh float value in this tuple. */
        public final float _7;

        /**
         * Package-private no-arg constructor; all elements are initialized to {@code 0.0f}.
         */
        FloatTuple7() {
            this(0, 0, 0, 0, 0, 0, 0);
        }

        /**
         * Package-private constructor creating a tuple with the specified elements.
         *
         * @param _1 the first float value
         * @param _2 the second float value
         * @param _3 the third float value
         * @param _4 the fourth float value
         * @param _5 the fifth float value
         * @param _6 the sixth float value
         * @param _7 the seventh float value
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
         * Returns the number of elements in this tuple, which is always 7.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple7 t = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f);
         * int n = t.arity();   // returns 7
         *
         * FloatTuple.FloatTuple7 neg = FloatTuple.of(-1.0f, -2.0f, -3.0f, -4.0f, -5.0f, -6.0f, -7.0f);
         * int n2 = neg.arity();   // returns 7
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
         * Any {@code NaN} element causes the result to be {@code NaN}, and {@code -0.0f} is
         * treated as less than {@code +0.0f}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple7 t = FloatTuple.of(3.0f, 1.0f, 4.0f, 1.5f, 9.0f, 2.6f, 5.3f);
         * float mn = t.min(); // returns 1.0f
         *
         * FloatTuple.FloatTuple7 neg = FloatTuple.of(-3.0f, -1.0f, -4.0f, -1.5f, -9.0f, -2.6f, -5.3f);
         * float negMn = neg.min(); // returns -9.0f
         *
         * FloatTuple.FloatTuple7 withNaN = FloatTuple.of(Float.NaN, 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f);
         * float nanMn = withNaN.min(); // returns NaN
         *
         * FloatTuple.FloatTuple7 withInf = FloatTuple.of(Float.NEGATIVE_INFINITY, 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f);
         * float infMn = withInf.min(); // returns Float.NEGATIVE_INFINITY
         * }</pre>
         *
         * @return the smallest of {@code _1} through {@code _7}
         */
        @Override
        public float min() {
            return Math.min(Math.min(Math.min(_1, _2), Math.min(_3, _4)), Math.min(Math.min(_5, _6), _7));
        }

        /**
         * Returns the maximum value among the seven elements.
         * Any {@code NaN} element causes the result to be {@code NaN}, and {@code +0.0f} is
         * treated as greater than {@code -0.0f}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple7 t = FloatTuple.of(3.0f, 1.0f, 4.0f, 1.5f, 9.0f, 2.6f, 5.3f);
         * float mx = t.max(); // returns 9.0f
         *
         * FloatTuple.FloatTuple7 neg = FloatTuple.of(-3.0f, -1.0f, -4.0f, -1.5f, -9.0f, -2.6f, -5.3f);
         * float negMx = neg.max(); // returns -1.0f
         *
         * FloatTuple.FloatTuple7 withNaN = FloatTuple.of(Float.NaN, 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f);
         * float nanMx = withNaN.max(); // returns NaN
         *
         * FloatTuple.FloatTuple7 withInf = FloatTuple.of(Float.POSITIVE_INFINITY, 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f);
         * float infMx = withInf.max(); // returns Float.POSITIVE_INFINITY
         * }</pre>
         *
         * @return the largest of {@code _1} through {@code _7}
         */
        @Override
        public float max() {
            return Math.max(Math.max(Math.max(_1, _2), Math.max(_3, _4)), Math.max(Math.max(_5, _6), _7));
        }

        /**
         * Returns the sum of the seven elements.
         * If any element is {@code NaN}, the result is {@code NaN}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple7 t = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f);
         * float s = t.sum(); // returns 28.0f
         *
         * FloatTuple.FloatTuple7 neg = FloatTuple.of(-1.0f, -2.0f, -3.0f, -4.0f, -5.0f, -6.0f, -7.0f);
         * float negS = neg.sum(); // returns -28.0f
         *
         * FloatTuple.FloatTuple7 withNaN = FloatTuple.of(Float.NaN, 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f);
         * float nanS = withNaN.sum(); // returns NaN
         *
         * FloatTuple.FloatTuple7 withInf = FloatTuple.of(Float.POSITIVE_INFINITY, 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f);
         * float infS = withInf.sum(); // returns Float.POSITIVE_INFINITY
         * }</pre>
         *
         * @return the sum of {@code _1} through {@code _7}
         */
        @Override
        public float sum() {
            return (float) sumToDouble(_1, _2, _3, _4, _5, _6, _7);
        }

        /**
         * Returns the arithmetic mean of the seven elements as an {@code OptionalDouble}.
         * If any element is {@code NaN}, the result is {@code NaN}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple7 t = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f);
         * t.average(); // returns OptionalDouble.of(4.0)
         *
         * FloatTuple.FloatTuple7 neg = FloatTuple.of(-1.0f, -2.0f, -3.0f, -4.0f, -5.0f, -6.0f, -7.0f);
         * neg.average(); // returns OptionalDouble.of(-4.0)
         *
         * FloatTuple.FloatTuple7 withNaN = FloatTuple.of(Float.NaN, 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f);
         * withNaN.average(); // returns OptionalDouble.of(Double.NaN)
         *
         * FloatTuple.FloatTuple7 withInf = FloatTuple.of(Float.POSITIVE_INFINITY, 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f);
         * withInf.average(); // returns OptionalDouble.of(Double.POSITIVE_INFINITY)
         * }</pre>
         *
         * @return the average of {@code _1} through {@code _7} as an {@code OptionalDouble}
         */
        @Override
        public OptionalDouble average() {
            return OptionalDouble.of(sumToDouble(_1, _2, _3, _4, _5, _6, _7) / 7d);
        }

        /**
         * Returns the statistical median of this 7-element tuple as a {@code double}:
         * the middle value when the seven elements are sorted
         * under {@link Float#compare(float, float)} ordering ({@code NaN} largest, {@code -0.0f} before {@code 0.0f}).
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f).median();   // 4.0
         * FloatTuple.of(7.0f, 1.0f, 5.0f, 2.0f, 6.0f, 3.0f, 4.0f).median();   // 4.0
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
         * Returns the lower median of this 7-element tuple: the middle value when the seven elements are sorted
         * under {@link Float#compare(float, float)} ordering ({@code NaN} largest, {@code -0.0f} before {@code 0.0f}).
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f).lowerMedian();   // 4.0f
         * FloatTuple.of(7.0f, 1.0f, 5.0f, 2.0f, 6.0f, 3.0f, 4.0f).lowerMedian();   // 4.0f
         * }</pre>
         *
         * @return the lower-median float value when the seven elements are sorted
         * @see #median()
         */
        @Override
        public float lowerMedian() {
            // Register selection network for rank 3 without array allocation.
            float v0 = _1, v1 = _2, v2 = _3, v3 = _4, v4 = _5, v5 = _6, v6 = _7;
            float t;
            if (Float.compare(v1, v2) > 0) {
                t = v1;
                v1 = v2;
                v2 = t;
            }
            if (Float.compare(v3, v4) > 0) {
                t = v3;
                v3 = v4;
                v4 = t;
            }
            if (Float.compare(v5, v6) > 0) {
                t = v5;
                v5 = v6;
                v6 = t;
            }
            if (Float.compare(v0, v2) > 0) {
                t = v0;
                v0 = v2;
                v2 = t;
            }
            if (Float.compare(v3, v5) > 0) {
                t = v3;
                v3 = v5;
                v5 = t;
            }
            if (Float.compare(v4, v6) > 0) {
                t = v4;
                v4 = v6;
                v6 = t;
            }
            if (Float.compare(v0, v1) > 0) {
                t = v0;
                v0 = v1;
                v1 = t;
            }
            if (Float.compare(v4, v5) > 0) {
                t = v4;
                v4 = v5;
                v5 = t;
            }
            if (Float.compare(v2, v6) > 0) {
                v2 = v6;
            }
            if (Float.compare(v0, v4) > 0) {
                t = v0;
                v0 = v4;
                v4 = t;
            }
            if (Float.compare(v1, v5) > 0) {
                t = v1;
                v1 = v5;
                v5 = t;
            }
            if (Float.compare(v0, v3) > 0) {
                v3 = v0;
            }
            if (Float.compare(v2, v5) > 0) {
                v2 = v5;
            }
            if (Float.compare(v1, v3) > 0) {
                v3 = v1;
            }
            if (Float.compare(v2, v4) > 0) {
                v2 = v4;
            }
            if (Float.compare(v2, v3) > 0) {
                v3 = v2;
            }
            return v3;
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple7 t = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f);
         * FloatTuple.FloatTuple7 reversed = t.reversed(); // returns (7.0, 6.0, 5.0, 4.0, 3.0, 2.0, 1.0)
         *
         * FloatTuple.FloatTuple7 dup = FloatTuple.of(1.0f, 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 5.0f);
         * FloatTuple.FloatTuple7 dupRev = dup.reversed(); // returns (5.0, 5.0, 4.0, 3.0, 2.0, 1.0, 1.0)
         *
         * FloatTuple.FloatTuple7 neg = FloatTuple.of(-1.0f, -2.0f, -3.0f, Float.NaN, Float.POSITIVE_INFINITY, -6.0f, -7.0f);
         * float revFirst = neg.reversed()._1; // returns -7.0f
         *
         * FloatTuple.FloatTuple7 same = FloatTuple.of(5.0f, 5.0f, 5.0f, 5.0f, 5.0f, 5.0f, 5.0f);
         * FloatTuple.FloatTuple7 sameRev = same.reversed(); // returns (5.0, 5.0, 5.0, 5.0, 5.0, 5.0, 5.0)
         * }</pre>
         *
         * @return a new FloatTuple.FloatTuple7 with (_7, _6, _5, _4, _3, _2, _1)
         */
        @Override
        public FloatTuple7 reversed() {
            return new FloatTuple7(_7, _6, _5, _4, _3, _2, _1);
        }

        /**
         * Checks if this tuple contains the specified float value.
         * Comparisons use {@link Float#compare(float, float)} semantics, so {@code NaN}
         * matches {@code NaN} and {@code +0.0f} does not match {@code -0.0f}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple7 t = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f);
         * boolean has3 = t.contains(3.0f); // returns true
         * boolean has8 = t.contains(8.0f); // returns false
         *
         * FloatTuple.FloatTuple7 withNaN = FloatTuple.of(1.0f, 2.0f, Float.NaN, 4.0f, 5.0f, 6.0f, 7.0f);
         * boolean hasNaN = withNaN.contains(Float.NaN); // returns true
         *
         * FloatTuple.FloatTuple7 withInf = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, Float.POSITIVE_INFINITY);
         * boolean hasInf = withInf.contains(Float.POSITIVE_INFINITY); // returns true
         * boolean hasMissing = withInf.contains(-1.0f);               // returns false
         * }</pre>
         *
         * @param value the float value to search for
         * @return {@code true} if any of {@code _1} through {@code _7} equals
         *         {@code value}, {@code false} otherwise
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
         * Performs the given action for each element in order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple7 t = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f);
         * float[] collected = new float[7];
         * int[] idx = {0};
         * t.forEach(v -> collected[idx[0]++] = v); // collected == {1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f}
         *
         * float[] sum = {0.0f};
         * t.forEach(v -> sum[0] += v); // sum[0] == 28.0f
         *
         * // null action throws IllegalArgumentException
         * // t.forEach(null); // throws IllegalArgumentException
         *
         * FloatTuple.FloatTuple7 neg = FloatTuple.of(-1.0f, -2.0f, -3.0f, -4.0f, -5.0f, -6.0f, -7.0f);
         * float[] negSum = {0.0f};
         * neg.forEach(v -> negSum[0] += v); // negSum[0] == -28.0f
         * }</pre>
         *
         * @param <E> the type of exception that may be thrown by the action
         * @param action the action to perform; must not be {@code null}
         * @throws IllegalArgumentException if {@code action} is {@code null}
         * @throws E if {@code action} throws while processing a tuple element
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
         * Returns a hash code for this tuple based on all seven elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple7 t1 = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f);
         * FloatTuple.FloatTuple7 t2 = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f);
         * boolean sameHash = t1.hashCode() == t2.hashCode(); // returns true (equal tuples)
         *
         * FloatTuple.FloatTuple7 t3 = FloatTuple.of(7.0f, 6.0f, 5.0f, 4.0f, 3.0f, 2.0f, 1.0f);
         * boolean diffHash = t1.hashCode() == t3.hashCode(); // returns false (order matters)
         *
         * FloatTuple.FloatTuple7 nanTuple = FloatTuple.of(Float.NaN, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f);
         * int nanHash = nanTuple.hashCode(); // well-defined (NaN values use the canonical NaN hash)
         *
         * FloatTuple.FloatTuple7 negZero = FloatTuple.of(-0.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f);
         * FloatTuple.FloatTuple7 posZero = FloatTuple.of(0.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f);
         * boolean zeroDiff = negZero.hashCode() == posZero.hashCode(); // returns false (-0.0 vs +0.0)
         * }</pre>
         *
         * @return the hash code
         */
        @Override
        public int hashCode() {
            int result = Float.hashCode(_1);
            result = 31 * result + Float.hashCode(_2);
            result = 31 * result + Float.hashCode(_3);
            result = 31 * result + Float.hashCode(_4);
            result = 31 * result + Float.hashCode(_5);
            result = 31 * result + Float.hashCode(_6);
            return 31 * result + Float.hashCode(_7);
        }

        /**
         * Compares this tuple to another object for equality.
         * Element equality follows {@link Float#compare(float, float)} / {@code N.equals} semantics:
         * {@code NaN} equals {@code NaN}, and {@code +0.0f} is not equal to {@code -0.0f}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple7 t1 = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f);
         * FloatTuple.FloatTuple7 t2 = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f);
         * boolean eq = t1.equals(t2); // returns true
         *
         * FloatTuple.FloatTuple7 t3 = FloatTuple.of(7.0f, 6.0f, 5.0f, 4.0f, 3.0f, 2.0f, 1.0f);
         * boolean neq = t1.equals(t3); // returns false (different order)
         *
         * FloatTuple.FloatTuple7 nanTuple1 = FloatTuple.of(Float.NaN, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f);
         * FloatTuple.FloatTuple7 nanTuple2 = FloatTuple.of(Float.NaN, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f);
         * boolean nanEq = nanTuple1.equals(nanTuple2); // returns true (NaN equals NaN via Float.compare)
         *
         * boolean nullEq = t1.equals(null); // returns false
         * }</pre>
         *
         * @param obj the object to compare with
         * @return {@code true} if obj is a FloatTuple.FloatTuple7 with equal elements
         */
        @Override
        public boolean equals(final Object obj) {
            if (this == obj) {
                return true;
            } else if (!(obj instanceof final FloatTuple7 other)) {
                return false;
            } else {
                return N.equals(_1, other._1) && N.equals(_2, other._2) && N.equals(_3, other._3) && N.equals(_4, other._4) && N.equals(_5, other._5)
                        && N.equals(_6, other._6) && N.equals(_7, other._7);
            }
        }

        /**
         * Returns a string representation of this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple7 t = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f);
         * String s = t.toString(); // returns "(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0)"
         *
         * FloatTuple.FloatTuple7 neg = FloatTuple.of(-1.0f, -2.0f, -3.0f, -4.0f, -5.0f, -6.0f, -7.0f);
         * String negS = neg.toString(); // returns "(-1.0, -2.0, -3.0, -4.0, -5.0, -6.0, -7.0)"
         *
         * FloatTuple.FloatTuple7 special = FloatTuple.of(Float.NaN, Float.POSITIVE_INFINITY, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f);
         * String specS = special.toString(); // returns "(NaN, Infinity, 0.0, 0.0, 0.0, 0.0, 0.0)"
         *
         * FloatTuple.FloatTuple7 zeros = FloatTuple.of(0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f);
         * String zeroS = zeros.toString(); // returns "(0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0)"
         * }</pre>
         *
         * @return {@code "(_1, _2, _3, _4, _5, _6, _7)"}
         */
        @Override
        public String toString() {
            return "(" + _1 + ", " + _2 + ", " + _3 + ", " + _4 + ", " + _5 + ", " + _6 + ", " + _7 + ")";
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public float[] toArray() {
            return new float[] { _1, _2, _3, _4, _5, _6, _7 };
        }

        /**
         * Returns the internal array of float elements.
         * The array is lazily initialized on first access.
         * <p><b>&#9888;&#65039; Warning:</b> The returned array is the internal representation of this tuple.
         * Modifying the returned array will compromise the immutability of this tuple.
         * Use {@link #toArray()} instead if you need an array that can be safely modified.
         * </p>
         *
         * @return the internal array of float elements
         */
        @Override
        float[] elements() {
            float[] a = elements;

            if (a == null) {
                elements = a = new float[] { _1, _2, _3, _4, _5, _6, _7 };
            }

            return a;
        }
    }

    /**
     * A {@code FloatTuple} containing exactly eight {@code float} elements.
     * <p>
     * Provides direct access to elements through public final fields {@code _1} through {@code _8}.
     * Unlike arity 2–3, this type does not
     * add element-unpacking {@code accept}/{@code map}/{@code filter} overloads; use
     * {@link #forEach(Throwables.FloatConsumer)}, {@link #stream()}, or the inherited whole-tuple
     * helpers on {@link FloatTuple}.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.FloatTuple8 tuple = FloatTuple.of(10.0f, 20.0f, 30.0f, 40.0f, 50.0f, 60.0f, 70.0f, 80.0f);
     * float first = tuple._1;   // 10.0f
     * float eighth = tuple._8;  // 80.0f
     * FloatList list = tuple.toList();
     * }</pre>
     *
     * @deprecated Consider using a custom class with meaningful property names for better code clarity when dealing with 8 or more float values
     */
    @Deprecated
    public static final class FloatTuple8 extends FloatTuple<FloatTuple8> {

        /** The first float value in this tuple. */
        public final float _1;
        /** The second float value in this tuple. */
        public final float _2;
        /** The third float value in this tuple. */
        public final float _3;
        /** The fourth float value in this tuple. */
        public final float _4;
        /** The fifth float value in this tuple. */
        public final float _5;
        /** The sixth float value in this tuple. */
        public final float _6;
        /** The seventh float value in this tuple. */
        public final float _7;
        /** The eighth float value in this tuple. */
        public final float _8;

        /**
         * Package-private no-arg constructor; all elements are initialized to {@code 0.0f}.
         */
        FloatTuple8() {
            this(0, 0, 0, 0, 0, 0, 0, 0);
        }

        /**
         * Package-private constructor creating a tuple with the specified elements.
         *
         * @param _1 the first float value
         * @param _2 the second float value
         * @param _3 the third float value
         * @param _4 the fourth float value
         * @param _5 the fifth float value
         * @param _6 the sixth float value
         * @param _7 the seventh float value
         * @param _8 the eighth float value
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
         * Returns the number of elements in this tuple, which is always 8.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple8 t = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f);
         * int a = t.arity(); // returns 8
         *
         * FloatTuple.FloatTuple8 zeros = FloatTuple.of(0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f);
         * int za = zeros.arity(); // returns 8
         *
         * FloatTuple.FloatTuple8 neg = FloatTuple.of(-1.0f, -2.0f, -3.0f, -4.0f, -5.0f, -6.0f, -7.0f, -8.0f);
         * int na = neg.arity(); // returns 8
         *
         * FloatTuple.FloatTuple8 mixed = FloatTuple.of(Float.NaN, Float.POSITIVE_INFINITY, 0.0f, -0.0f, 1.0f, 2.0f, 3.0f, 4.0f);
         * int ma = mixed.arity(); // returns 8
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
         * Any {@code NaN} element causes the result to be {@code NaN}, and {@code -0.0f} is
         * treated as less than {@code +0.0f}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple8 t = FloatTuple.of(3.0f, 1.0f, 4.0f, 1.5f, 9.0f, 2.6f, 5.3f, 8.0f);
         * float mn = t.min(); // returns 1.0f
         *
         * FloatTuple.FloatTuple8 neg = FloatTuple.of(-3.0f, -1.0f, -4.0f, -1.5f, -9.0f, -2.6f, -5.3f, -8.0f);
         * float negMn = neg.min(); // returns -9.0f
         *
         * FloatTuple.FloatTuple8 withNaN = FloatTuple.of(Float.NaN, 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f);
         * float nanMn = withNaN.min(); // returns NaN
         *
         * FloatTuple.FloatTuple8 withInf = FloatTuple.of(Float.NEGATIVE_INFINITY, 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f);
         * float infMn = withInf.min(); // returns Float.NEGATIVE_INFINITY
         * }</pre>
         *
         * @return the smallest of {@code _1} through {@code _8}
         */
        @Override
        public float min() {
            return Math.min(Math.min(Math.min(_1, _2), Math.min(_3, _4)), Math.min(Math.min(_5, _6), Math.min(_7, _8)));
        }

        /**
         * Returns the maximum value among the eight elements.
         * Any {@code NaN} element causes the result to be {@code NaN}, and {@code +0.0f} is
         * treated as greater than {@code -0.0f}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple8 t = FloatTuple.of(3.0f, 1.0f, 4.0f, 1.5f, 9.0f, 2.6f, 5.3f, 8.0f);
         * float mx = t.max(); // returns 9.0f
         *
         * FloatTuple.FloatTuple8 neg = FloatTuple.of(-3.0f, -1.0f, -4.0f, -1.5f, -9.0f, -2.6f, -5.3f, -8.0f);
         * float negMx = neg.max(); // returns -1.0f
         *
         * FloatTuple.FloatTuple8 withNaN = FloatTuple.of(Float.NaN, 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f);
         * float nanMx = withNaN.max(); // returns NaN
         *
         * FloatTuple.FloatTuple8 withInf = FloatTuple.of(Float.POSITIVE_INFINITY, 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f);
         * float infMx = withInf.max(); // returns Float.POSITIVE_INFINITY
         * }</pre>
         *
         * @return the largest of {@code _1} through {@code _8}
         */
        @Override
        public float max() {
            return Math.max(Math.max(Math.max(_1, _2), Math.max(_3, _4)), Math.max(Math.max(_5, _6), Math.max(_7, _8)));
        }

        /**
         * Returns the sum of the eight elements.
         * If any element is {@code NaN}, the result is {@code NaN}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple8 t = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f);
         * float s = t.sum(); // returns 36.0f
         *
         * FloatTuple.FloatTuple8 neg = FloatTuple.of(-1.0f, -2.0f, -3.0f, -4.0f, -5.0f, -6.0f, -7.0f, -8.0f);
         * float negS = neg.sum(); // returns -36.0f
         *
         * FloatTuple.FloatTuple8 withNaN = FloatTuple.of(Float.NaN, 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f);
         * float nanS = withNaN.sum(); // returns NaN
         *
         * FloatTuple.FloatTuple8 withInf = FloatTuple.of(Float.POSITIVE_INFINITY, 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f);
         * float infS = withInf.sum(); // returns Float.POSITIVE_INFINITY
         * }</pre>
         *
         * @return the sum of {@code _1} through {@code _8}
         */
        @Override
        public float sum() {
            return (float) sumToDouble(_1, _2, _3, _4, _5, _6, _7, _8);
        }

        /**
         * Returns the arithmetic mean of the eight elements as an {@code OptionalDouble}.
         * If any element is {@code NaN}, the result is {@code NaN}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple8 t = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f);
         * t.average(); // returns OptionalDouble.of(4.5)
         *
         * FloatTuple.FloatTuple8 neg = FloatTuple.of(-1.0f, -2.0f, -3.0f, -4.0f, -5.0f, -6.0f, -7.0f, -8.0f);
         * neg.average(); // returns OptionalDouble.of(-4.5)
         *
         * FloatTuple.FloatTuple8 withNaN = FloatTuple.of(Float.NaN, 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f);
         * withNaN.average(); // returns OptionalDouble.of(Double.NaN)
         *
         * FloatTuple.FloatTuple8 withInf = FloatTuple.of(Float.POSITIVE_INFINITY, 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f);
         * withInf.average(); // returns OptionalDouble.of(Double.POSITIVE_INFINITY)
         * }</pre>
         *
         * @return the average of {@code _1} through {@code _8} as an {@code OptionalDouble}
         */
        @Override
        public OptionalDouble average() {
            return OptionalDouble.of(sumToDouble(_1, _2, _3, _4, _5, _6, _7, _8) / 8d);
        }

        /**
         * Returns the statistical median of this 8-element tuple as a {@code double}:
         * the arithmetic mean of the two middle values when the eight elements are sorted
         * under {@link Float#compare(float, float)} ordering ({@code NaN} largest, {@code -0.0f} before {@code 0.0f}).
         * The mean is IEEE-754 arithmetic, so {@code +Infinity} and {@code -Infinity} middle values yield {@code NaN}; see {@link FloatTuple#median()}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f).median();   // 4.5
         * FloatTuple.of(8.0f, 1.0f, 6.0f, 2.0f, 7.0f, 3.0f, 5.0f, 4.0f).median();   // 4.5
         * }</pre>
         *
         * @return the statistical median of the eight elements as a {@code double}
         * @see #lowerMedian()
         */
        @Override
        public double median() {
            // Register selection network for the two middle ranks (3 and 4) without array allocation.
            float v0 = _1, v1 = _2, v2 = _3, v3 = _4, v4 = _5, v5 = _6, v6 = _7, v7 = _8;
            float t;
            if (Float.compare(v0, v1) > 0) {
                t = v0;
                v0 = v1;
                v1 = t;
            }
            if (Float.compare(v2, v3) > 0) {
                t = v2;
                v2 = v3;
                v3 = t;
            }
            if (Float.compare(v4, v5) > 0) {
                t = v4;
                v4 = v5;
                v5 = t;
            }
            if (Float.compare(v6, v7) > 0) {
                t = v6;
                v6 = v7;
                v7 = t;
            }
            if (Float.compare(v0, v2) > 0) {
                t = v0;
                v0 = v2;
                v2 = t;
            }
            if (Float.compare(v1, v3) > 0) {
                t = v1;
                v1 = v3;
                v3 = t;
            }
            if (Float.compare(v4, v6) > 0) {
                t = v4;
                v4 = v6;
                v6 = t;
            }
            if (Float.compare(v5, v7) > 0) {
                t = v5;
                v5 = v7;
                v7 = t;
            }
            if (Float.compare(v1, v2) > 0) {
                t = v1;
                v1 = v2;
                v2 = t;
            }
            if (Float.compare(v5, v6) > 0) {
                t = v5;
                v5 = v6;
                v6 = t;
            }
            if (Float.compare(v0, v4) > 0) {
                v4 = v0;
            }
            if (Float.compare(v3, v7) > 0) {
                v3 = v7;
            }
            if (Float.compare(v1, v5) > 0) {
                t = v1;
                v1 = v5;
                v5 = t;
            }
            if (Float.compare(v2, v6) > 0) {
                t = v2;
                v2 = v6;
                v6 = t;
            }
            if (Float.compare(v1, v4) > 0) {
                v4 = v1;
            }
            if (Float.compare(v3, v6) > 0) {
                v3 = v6;
            }
            if (Float.compare(v2, v4) > 0) {
                v4 = v2;
            }
            if (Float.compare(v3, v5) > 0) {
                v3 = v5;
            }
            return ((double) v3 + v4) / 2d;
        }

        /**
         * Returns the lower median of this 8-element tuple: the lower of the two middle values when the eight elements are sorted
         * under {@link Float#compare(float, float)} ordering ({@code NaN} largest, {@code -0.0f} before {@code 0.0f}).
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f).lowerMedian();   // 4.0f
         * FloatTuple.of(8.0f, 1.0f, 6.0f, 2.0f, 7.0f, 3.0f, 5.0f, 4.0f).lowerMedian();   // 4.0f
         * }</pre>
         *
         * @return the lower-median float value when the eight elements are sorted
         * @see #median()
         */
        @Override
        public float lowerMedian() {
            // Register selection network for rank 3 without array allocation.
            float v0 = _1, v1 = _2, v2 = _3, v3 = _4, v4 = _5, v5 = _6, v6 = _7, v7 = _8;
            float t;
            if (Float.compare(v0, v1) > 0) {
                t = v0;
                v0 = v1;
                v1 = t;
            }
            if (Float.compare(v2, v3) > 0) {
                t = v2;
                v2 = v3;
                v3 = t;
            }
            if (Float.compare(v4, v5) > 0) {
                t = v4;
                v4 = v5;
                v5 = t;
            }
            if (Float.compare(v6, v7) > 0) {
                t = v6;
                v6 = v7;
                v7 = t;
            }
            if (Float.compare(v0, v2) > 0) {
                t = v0;
                v0 = v2;
                v2 = t;
            }
            if (Float.compare(v1, v3) > 0) {
                t = v1;
                v1 = v3;
                v3 = t;
            }
            if (Float.compare(v4, v6) > 0) {
                t = v4;
                v4 = v6;
                v6 = t;
            }
            if (Float.compare(v5, v7) > 0) {
                t = v5;
                v5 = v7;
                v7 = t;
            }
            if (Float.compare(v1, v2) > 0) {
                t = v1;
                v1 = v2;
                v2 = t;
            }
            if (Float.compare(v5, v6) > 0) {
                t = v5;
                v5 = v6;
                v6 = t;
            }
            if (Float.compare(v0, v4) > 0) {
                v4 = v0;
            }
            if (Float.compare(v3, v7) > 0) {
                v3 = v7;
            }
            if (Float.compare(v1, v5) > 0) {
                t = v1;
                v1 = v5;
                v5 = t;
            }
            if (Float.compare(v2, v6) > 0) {
                t = v2;
                v2 = v6;
                v6 = t;
            }
            if (Float.compare(v1, v4) > 0) {
                v4 = v1;
            }
            if (Float.compare(v3, v6) > 0) {
                v3 = v6;
            }
            if (Float.compare(v2, v4) > 0) {
                v4 = v2;
            }
            if (Float.compare(v3, v5) > 0) {
                v3 = v5;
            }
            if (Float.compare(v3, v4) > 0) {
                v3 = v4;
            }
            return v3;
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple8 t = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f);
         * FloatTuple.FloatTuple8 reversed = t.reversed(); // returns (8.0, 7.0, 6.0, 5.0, 4.0, 3.0, 2.0, 1.0)
         *
         * FloatTuple.FloatTuple8 dup = FloatTuple.of(1.0f, 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 5.0f, 6.0f);
         * FloatTuple.FloatTuple8 dupRev = dup.reversed(); // returns (6.0, 5.0, 5.0, 4.0, 3.0, 2.0, 1.0, 1.0)
         *
         * FloatTuple.FloatTuple8 withSpecial = FloatTuple.of(Float.NaN, Float.POSITIVE_INFINITY, 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, Float.NEGATIVE_INFINITY);
         * float revFirst = withSpecial.reversed()._1; // returns Float.NEGATIVE_INFINITY
         *
         * FloatTuple.FloatTuple8 same = FloatTuple.of(5.0f, 5.0f, 5.0f, 5.0f, 5.0f, 5.0f, 5.0f, 5.0f);
         * FloatTuple.FloatTuple8 sameRev = same.reversed(); // returns (5.0, 5.0, 5.0, 5.0, 5.0, 5.0, 5.0, 5.0)
         * }</pre>
         *
         * @return a new FloatTuple.FloatTuple8 with (_8, _7, _6, _5, _4, _3, _2, _1)
         */
        @Override
        public FloatTuple8 reversed() {
            return new FloatTuple8(_8, _7, _6, _5, _4, _3, _2, _1);
        }

        /**
         * Checks if this tuple contains the specified float value.
         * Comparisons use {@link Float#compare(float, float)} semantics, so {@code NaN}
         * matches {@code NaN} and {@code +0.0f} does not match {@code -0.0f}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple8 t = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f);
         * boolean has3 = t.contains(3.0f); // returns true
         * boolean has9 = t.contains(9.0f); // returns false
         *
         * FloatTuple.FloatTuple8 withNaN = FloatTuple.of(1.0f, 2.0f, Float.NaN, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f);
         * boolean hasNaN = withNaN.contains(Float.NaN); // returns true
         *
         * FloatTuple.FloatTuple8 withInf = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, Float.POSITIVE_INFINITY);
         * boolean hasInf = withInf.contains(Float.POSITIVE_INFINITY); // returns true
         * boolean hasMissing = withInf.contains(-1.0f);               // returns false
         * }</pre>
         *
         * @param value the float value to search for
         * @return {@code true} if any of {@code _1} through {@code _8} equals
         *         {@code value}, {@code false} otherwise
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
         * Performs the given action for each element in order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple8 t = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f);
         * float[] collected = new float[8];
         * int[] idx = {0};
         * t.forEach(v -> collected[idx[0]++] = v); // collected == {1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f}
         *
         * float[] sum = {0.0f};
         * t.forEach(v -> sum[0] += v); // sum[0] == 36.0f
         *
         * // null action throws IllegalArgumentException
         * // t.forEach(null); // throws IllegalArgumentException
         *
         * FloatTuple.FloatTuple8 neg = FloatTuple.of(-1.0f, -2.0f, -3.0f, -4.0f, -5.0f, -6.0f, -7.0f, -8.0f);
         * float[] negSum = {0.0f};
         * neg.forEach(v -> negSum[0] += v); // negSum[0] == -36.0f
         * }</pre>
         *
         * @param <E> the type of exception that may be thrown by the action
         * @param action the action to perform; must not be {@code null}
         * @throws IllegalArgumentException if {@code action} is {@code null}
         * @throws E if {@code action} throws while processing a tuple element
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
         * Returns a hash code for this tuple based on all eight elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple8 t1 = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f);
         * FloatTuple.FloatTuple8 t2 = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f);
         * boolean sameHash = t1.hashCode() == t2.hashCode(); // returns true (equal tuples)
         *
         * FloatTuple.FloatTuple8 t3 = FloatTuple.of(8.0f, 7.0f, 6.0f, 5.0f, 4.0f, 3.0f, 2.0f, 1.0f);
         * boolean diffHash = t1.hashCode() == t3.hashCode(); // returns false (order matters)
         *
         * FloatTuple.FloatTuple8 nanTuple = FloatTuple.of(Float.NaN, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f);
         * int nanHash = nanTuple.hashCode(); // well-defined (NaN values use the canonical NaN hash)
         *
         * FloatTuple.FloatTuple8 negZero = FloatTuple.of(-0.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f);
         * FloatTuple.FloatTuple8 posZero = FloatTuple.of(0.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f);
         * boolean zeroDiff = negZero.hashCode() == posZero.hashCode(); // returns false (-0.0 vs +0.0)
         * }</pre>
         *
         * @return the hash code
         */
        @Override
        public int hashCode() {
            int result = Float.hashCode(_1);
            result = 31 * result + Float.hashCode(_2);
            result = 31 * result + Float.hashCode(_3);
            result = 31 * result + Float.hashCode(_4);
            result = 31 * result + Float.hashCode(_5);
            result = 31 * result + Float.hashCode(_6);
            result = 31 * result + Float.hashCode(_7);
            return 31 * result + Float.hashCode(_8);
        }

        /**
         * Compares this tuple to another object for equality.
         * Element equality follows {@link Float#compare(float, float)} / {@code N.equals} semantics:
         * {@code NaN} equals {@code NaN}, and {@code +0.0f} is not equal to {@code -0.0f}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple8 t1 = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f);
         * FloatTuple.FloatTuple8 t2 = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f);
         * boolean eq = t1.equals(t2); // returns true
         *
         * FloatTuple.FloatTuple8 t3 = FloatTuple.of(8.0f, 7.0f, 6.0f, 5.0f, 4.0f, 3.0f, 2.0f, 1.0f);
         * boolean neq = t1.equals(t3); // returns false (different order)
         *
         * FloatTuple.FloatTuple8 nanTuple1 = FloatTuple.of(Float.NaN, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f);
         * FloatTuple.FloatTuple8 nanTuple2 = FloatTuple.of(Float.NaN, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f);
         * boolean nanEq = nanTuple1.equals(nanTuple2); // returns true (NaN equals NaN via Float.compare)
         *
         * boolean nullEq = t1.equals(null); // returns false
         * }</pre>
         *
         * @param obj the object to compare with
         * @return {@code true} if obj is a FloatTuple.FloatTuple8 with equal elements
         */
        @Override
        public boolean equals(final Object obj) {
            if (this == obj) {
                return true;
            } else if (!(obj instanceof final FloatTuple8 other)) {
                return false;
            } else {
                return N.equals(_1, other._1) && N.equals(_2, other._2) && N.equals(_3, other._3) && N.equals(_4, other._4) && N.equals(_5, other._5)
                        && N.equals(_6, other._6) && N.equals(_7, other._7) && N.equals(_8, other._8);
            }
        }

        /**
         * Returns a string representation of this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple8 t = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f);
         * String s = t.toString(); // returns "(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0)"
         *
         * FloatTuple.FloatTuple8 neg = FloatTuple.of(-1.0f, -2.0f, -3.0f, -4.0f, -5.0f, -6.0f, -7.0f, -8.0f);
         * String negS = neg.toString(); // returns "(-1.0, -2.0, -3.0, -4.0, -5.0, -6.0, -7.0, -8.0)"
         *
         * FloatTuple.FloatTuple8 special = FloatTuple.of(Float.NaN, Float.POSITIVE_INFINITY, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f);
         * String specS = special.toString(); // returns "(NaN, Infinity, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0)"
         *
         * FloatTuple.FloatTuple8 zeros = FloatTuple.of(0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f);
         * String zeroS = zeros.toString(); // returns "(0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0)"
         * }</pre>
         *
         * @return {@code "(_1, _2, _3, _4, _5, _6, _7, _8)"}
         */
        @Override
        public String toString() {
            return "(" + _1 + ", " + _2 + ", " + _3 + ", " + _4 + ", " + _5 + ", " + _6 + ", " + _7 + ", " + _8 + ")";
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public float[] toArray() {
            return new float[] { _1, _2, _3, _4, _5, _6, _7, _8 };
        }

        /**
         * Returns the internal array of float elements.
         * The array is lazily initialized on first access.
         * <p><b>&#9888;&#65039; Warning:</b> The returned array is the internal representation of this tuple.
         * Modifying the returned array will compromise the immutability of this tuple.
         * Use {@link #toArray()} instead if you need an array that can be safely modified.
         * </p>
         *
         * @return the internal array of float elements
         */
        @Override
        float[] elements() {
            float[] a = elements;

            if (a == null) {
                elements = a = new float[] { _1, _2, _3, _4, _5, _6, _7, _8 };
            }

            return a;
        }
    }

    /**
     * A {@code FloatTuple} containing exactly nine {@code float} elements.
     * <p>
     * Provides direct access to elements through public final fields {@code _1} through {@code _9}.
     * Unlike arity 2–3, this type does not
     * add element-unpacking {@code accept}/{@code map}/{@code filter} overloads; use
     * {@link #forEach(Throwables.FloatConsumer)}, {@link #stream()}, or the inherited whole-tuple
     * helpers on {@link FloatTuple}.
     * </p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * FloatTuple.FloatTuple9 tuple = FloatTuple.of(10.0f, 20.0f, 30.0f, 40.0f, 50.0f, 60.0f, 70.0f, 80.0f, 90.0f);
     * float first = tuple._1;      // 10.0f
     * float ninth = tuple._9;      // 90.0f
     * int arity = tuple.arity();  // 9
     * }</pre>
     *
     * @deprecated Consider using a custom class with meaningful property names for better code clarity when dealing with 9 or more float values
     */
    @Deprecated
    public static final class FloatTuple9 extends FloatTuple<FloatTuple9> {

        /** The first float value in this tuple. */
        public final float _1;
        /** The second float value in this tuple. */
        public final float _2;
        /** The third float value in this tuple. */
        public final float _3;
        /** The fourth float value in this tuple. */
        public final float _4;
        /** The fifth float value in this tuple. */
        public final float _5;
        /** The sixth float value in this tuple. */
        public final float _6;
        /** The seventh float value in this tuple. */
        public final float _7;
        /** The eighth float value in this tuple. */
        public final float _8;
        /** The ninth float value in this tuple. */
        public final float _9;

        /**
         * Package-private no-arg constructor; all elements are initialized to {@code 0.0f}.
         */
        FloatTuple9() {
            this(0, 0, 0, 0, 0, 0, 0, 0, 0);
        }

        /**
         * Package-private constructor creating a tuple with the specified elements.
         *
         * @param _1 the first float value
         * @param _2 the second float value
         * @param _3 the third float value
         * @param _4 the fourth float value
         * @param _5 the fifth float value
         * @param _6 the sixth float value
         * @param _7 the seventh float value
         * @param _8 the eighth float value
         * @param _9 the ninth float value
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
         * Returns the number of elements in this tuple, which is always 9.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple9 t = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f);
         * int a = t.arity(); // returns 9
         *
         * FloatTuple.FloatTuple9 zeros = FloatTuple.of(0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f);
         * int za = zeros.arity(); // returns 9
         *
         * FloatTuple.FloatTuple9 neg = FloatTuple.of(-1.0f, -2.0f, -3.0f, -4.0f, -5.0f, -6.0f, -7.0f, -8.0f, -9.0f);
         * int na = neg.arity(); // returns 9
         *
         * FloatTuple.FloatTuple9 mixed = FloatTuple.of(Float.NaN, Float.POSITIVE_INFINITY, 0.0f, -0.0f, 1.0f, 2.0f, 3.0f, 4.0f, 5.0f);
         * int ma = mixed.arity(); // returns 9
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
         * Any {@code NaN} element causes the result to be {@code NaN}, and {@code -0.0f} is
         * treated as less than {@code +0.0f}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple9 t = FloatTuple.of(3.0f, 1.0f, 4.0f, 1.5f, 9.0f, 2.6f, 5.3f, 8.0f, 7.0f);
         * float mn = t.min(); // returns 1.0f
         *
         * FloatTuple.FloatTuple9 neg = FloatTuple.of(-3.0f, -1.0f, -4.0f, -1.5f, -9.0f, -2.6f, -5.3f, -8.0f, -7.0f);
         * float negMn = neg.min(); // returns -9.0f
         *
         * FloatTuple.FloatTuple9 withNaN = FloatTuple.of(Float.NaN, 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f);
         * float nanMn = withNaN.min(); // returns NaN
         *
         * FloatTuple.FloatTuple9 withInf = FloatTuple.of(Float.NEGATIVE_INFINITY, 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f);
         * float infMn = withInf.min(); // returns Float.NEGATIVE_INFINITY
         * }</pre>
         *
         * @return the smallest of {@code _1} through {@code _9}
         */
        @Override
        public float min() {
            return Math.min(Math.min(Math.min(Math.min(_1, _2), Math.min(_3, _4)), Math.min(Math.min(_5, _6), Math.min(_7, _8))), _9);
        }

        /**
         * Returns the maximum value among the nine elements.
         * Any {@code NaN} element causes the result to be {@code NaN}, and {@code +0.0f} is
         * treated as greater than {@code -0.0f}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple9 t = FloatTuple.of(3.0f, 1.0f, 4.0f, 1.5f, 9.0f, 2.6f, 5.3f, 8.0f, 7.0f);
         * float mx = t.max(); // returns 9.0f
         *
         * FloatTuple.FloatTuple9 neg = FloatTuple.of(-3.0f, -1.0f, -4.0f, -1.5f, -9.0f, -2.6f, -5.3f, -8.0f, -7.0f);
         * float negMx = neg.max(); // returns -1.0f
         *
         * FloatTuple.FloatTuple9 withNaN = FloatTuple.of(Float.NaN, 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f);
         * float nanMx = withNaN.max(); // returns NaN
         *
         * FloatTuple.FloatTuple9 withInf = FloatTuple.of(Float.POSITIVE_INFINITY, 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f);
         * float infMx = withInf.max(); // returns Float.POSITIVE_INFINITY
         * }</pre>
         *
         * @return the largest of {@code _1} through {@code _9}
         */
        @Override
        public float max() {
            return Math.max(Math.max(Math.max(Math.max(_1, _2), Math.max(_3, _4)), Math.max(Math.max(_5, _6), Math.max(_7, _8))), _9);
        }

        /**
         * Returns the sum of the nine elements.
         * If any element is {@code NaN}, the result is {@code NaN}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple9 t = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f);
         * float s = t.sum(); // returns 45.0f
         *
         * FloatTuple.FloatTuple9 neg = FloatTuple.of(-1.0f, -2.0f, -3.0f, -4.0f, -5.0f, -6.0f, -7.0f, -8.0f, -9.0f);
         * float negS = neg.sum(); // returns -45.0f
         *
         * FloatTuple.FloatTuple9 withNaN = FloatTuple.of(Float.NaN, 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f);
         * float nanS = withNaN.sum(); // returns NaN
         *
         * FloatTuple.FloatTuple9 withInf = FloatTuple.of(Float.POSITIVE_INFINITY, 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f);
         * float infS = withInf.sum(); // returns Float.POSITIVE_INFINITY
         * }</pre>
         *
         * @return the sum of {@code _1} through {@code _9}
         */
        @Override
        public float sum() {
            return (float) sumToDouble(_1, _2, _3, _4, _5, _6, _7, _8, _9);
        }

        /**
         * Returns the arithmetic mean of the nine elements as an {@code OptionalDouble}.
         * If any element is {@code NaN}, the result is {@code NaN}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple9 t = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f);
         * t.average(); // returns OptionalDouble.of(5.0)
         *
         * FloatTuple.FloatTuple9 neg = FloatTuple.of(-1.0f, -2.0f, -3.0f, -4.0f, -5.0f, -6.0f, -7.0f, -8.0f, -9.0f);
         * neg.average(); // returns OptionalDouble.of(-5.0)
         *
         * FloatTuple.FloatTuple9 withNaN = FloatTuple.of(Float.NaN, 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f);
         * withNaN.average(); // returns OptionalDouble.of(Double.NaN)
         *
         * FloatTuple.FloatTuple9 withInf = FloatTuple.of(Float.POSITIVE_INFINITY, 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f);
         * withInf.average(); // returns OptionalDouble.of(Double.POSITIVE_INFINITY)
         * }</pre>
         *
         * @return the average of {@code _1} through {@code _9} as an {@code OptionalDouble}
         */
        @Override
        public OptionalDouble average() {
            return OptionalDouble.of(sumToDouble(_1, _2, _3, _4, _5, _6, _7, _8, _9) / 9d);
        }

        /**
         * Returns the statistical median of this 9-element tuple as a {@code double}:
         * the middle value when the nine elements are sorted
         * under {@link Float#compare(float, float)} ordering ({@code NaN} largest, {@code -0.0f} before {@code 0.0f}).
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f).median();   // 5.0
         * FloatTuple.of(9.0f, 1.0f, 7.0f, 2.0f, 8.0f, 3.0f, 6.0f, 4.0f, 5.0f).median();   // 5.0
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
         * Returns the lower median of this 9-element tuple: the middle value when the nine elements are sorted
         * under {@link Float#compare(float, float)} ordering ({@code NaN} largest, {@code -0.0f} before {@code 0.0f}).
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f).lowerMedian();   // 5.0f
         * FloatTuple.of(9.0f, 1.0f, 7.0f, 2.0f, 8.0f, 3.0f, 6.0f, 4.0f, 5.0f).lowerMedian();   // 5.0f
         * }</pre>
         *
         * @return the lower-median float value when the nine elements are sorted
         * @see #median()
         */
        @Override
        public float lowerMedian() {
            // Register selection network for rank 4 without array allocation.
            float v0 = _1, v1 = _2, v2 = _3, v3 = _4, v4 = _5, v5 = _6, v6 = _7, v7 = _8, v8 = _9;
            float t;
            if (Float.compare(v0, v1) > 0) {
                t = v0;
                v0 = v1;
                v1 = t;
            }
            if (Float.compare(v3, v4) > 0) {
                t = v3;
                v3 = v4;
                v4 = t;
            }
            if (Float.compare(v6, v7) > 0) {
                t = v6;
                v6 = v7;
                v7 = t;
            }
            if (Float.compare(v1, v2) > 0) {
                t = v1;
                v1 = v2;
                v2 = t;
            }
            if (Float.compare(v4, v5) > 0) {
                t = v4;
                v4 = v5;
                v5 = t;
            }
            if (Float.compare(v7, v8) > 0) {
                t = v7;
                v7 = v8;
                v8 = t;
            }
            if (Float.compare(v0, v1) > 0) {
                t = v0;
                v0 = v1;
                v1 = t;
            }
            if (Float.compare(v3, v4) > 0) {
                t = v3;
                v3 = v4;
                v4 = t;
            }
            if (Float.compare(v6, v7) > 0) {
                t = v6;
                v6 = v7;
                v7 = t;
            }
            if (Float.compare(v0, v3) > 0) {
                v3 = v0;
            }
            if (Float.compare(v3, v6) > 0) {
                v6 = v3;
            }
            if (Float.compare(v1, v4) > 0) {
                t = v1;
                v1 = v4;
                v4 = t;
            }
            if (Float.compare(v4, v7) > 0) {
                v4 = v7;
            }
            if (Float.compare(v1, v4) > 0) {
                v4 = v1;
            }
            if (Float.compare(v2, v5) > 0) {
                t = v2;
                v2 = v5;
                v5 = t;
            }
            if (Float.compare(v5, v8) > 0) {
                v5 = v8;
            }
            if (Float.compare(v2, v5) > 0) {
                v2 = v5;
            }
            if (Float.compare(v2, v6) > 0) {
                t = v2;
                v2 = v6;
                v6 = t;
            }
            if (Float.compare(v4, v6) > 0) {
                v4 = v6;
            }
            if (Float.compare(v2, v4) > 0) {
                v4 = v2;
            }
            return v4;
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple9 t = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f);
         * FloatTuple.FloatTuple9 reversed = t.reversed(); // returns (9.0, 8.0, 7.0, 6.0, 5.0, 4.0, 3.0, 2.0, 1.0)
         *
         * FloatTuple.FloatTuple9 dup = FloatTuple.of(1.0f, 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 5.0f, 6.0f, 7.0f);
         * FloatTuple.FloatTuple9 dupRev = dup.reversed(); // returns (7.0, 6.0, 5.0, 5.0, 4.0, 3.0, 2.0, 1.0, 1.0)
         *
         * FloatTuple.FloatTuple9 withSpecial = FloatTuple.of(Float.NaN, Float.POSITIVE_INFINITY, 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, Float.NEGATIVE_INFINITY);
         * float revFirst = withSpecial.reversed()._1; // returns Float.NEGATIVE_INFINITY
         *
         * FloatTuple.FloatTuple9 same = FloatTuple.of(5.0f, 5.0f, 5.0f, 5.0f, 5.0f, 5.0f, 5.0f, 5.0f, 5.0f);
         * FloatTuple.FloatTuple9 sameRev = same.reversed(); // returns (5.0, 5.0, 5.0, 5.0, 5.0, 5.0, 5.0, 5.0, 5.0)
         * }</pre>
         *
         * @return a new FloatTuple.FloatTuple9 with (_9, _8, _7, _6, _5, _4, _3, _2, _1)
         */
        @Override
        public FloatTuple9 reversed() {
            return new FloatTuple9(_9, _8, _7, _6, _5, _4, _3, _2, _1);
        }

        /**
         * Checks if this tuple contains the specified float value.
         * Comparisons use {@link Float#compare(float, float)} semantics, so {@code NaN}
         * matches {@code NaN} and {@code +0.0f} does not match {@code -0.0f}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple9 t = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f);
         * boolean has3 = t.contains(3.0f);   // returns true
         * boolean has10 = t.contains(10.0f); // returns false
         *
         * FloatTuple.FloatTuple9 withNaN = FloatTuple.of(1.0f, 2.0f, Float.NaN, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f);
         * boolean hasNaN = withNaN.contains(Float.NaN); // returns true
         *
         * FloatTuple.FloatTuple9 withInf = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, Float.POSITIVE_INFINITY);
         * boolean hasInf = withInf.contains(Float.POSITIVE_INFINITY); // returns true
         * boolean hasMissing = withInf.contains(-1.0f);               // returns false
         * }</pre>
         *
         * @param value the float value to search for
         * @return {@code true} if any of {@code _1} through {@code _9} equals
         *         {@code value}, {@code false} otherwise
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
         * Performs the given action for each element in order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple9 t = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f);
         * float[] collected = new float[9];
         * int[] idx = {0};
         * t.forEach(v -> collected[idx[0]++] = v); // collected == {1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f}
         *
         * float[] sum = {0.0f};
         * t.forEach(v -> sum[0] += v); // sum[0] == 45.0f
         *
         * // null action throws IllegalArgumentException
         * // t.forEach(null); // throws IllegalArgumentException
         *
         * FloatTuple.FloatTuple9 neg = FloatTuple.of(-1.0f, -2.0f, -3.0f, -4.0f, -5.0f, -6.0f, -7.0f, -8.0f, -9.0f);
         * float[] negSum = {0.0f};
         * neg.forEach(v -> negSum[0] += v); // negSum[0] == -45.0f
         * }</pre>
         *
         * @param <E> the type of exception that may be thrown by the action
         * @param action the action to perform; must not be {@code null}
         * @throws IllegalArgumentException if {@code action} is {@code null}
         * @throws E if {@code action} throws while processing a tuple element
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
         * Returns a hash code for this tuple based on all nine elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple9 t1 = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f);
         * FloatTuple.FloatTuple9 t2 = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f);
         * boolean sameHash = t1.hashCode() == t2.hashCode(); // returns true (equal tuples)
         *
         * FloatTuple.FloatTuple9 t3 = FloatTuple.of(9.0f, 8.0f, 7.0f, 6.0f, 5.0f, 4.0f, 3.0f, 2.0f, 1.0f);
         * boolean diffHash = t1.hashCode() == t3.hashCode(); // returns false (order matters)
         *
         * FloatTuple.FloatTuple9 nanTuple = FloatTuple.of(Float.NaN, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f);
         * int nanHash = nanTuple.hashCode(); // well-defined (NaN values use the canonical NaN hash)
         *
         * FloatTuple.FloatTuple9 negZero = FloatTuple.of(-0.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f);
         * FloatTuple.FloatTuple9 posZero = FloatTuple.of(0.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f);
         * boolean zeroDiff = negZero.hashCode() == posZero.hashCode(); // returns false (-0.0 vs +0.0)
         * }</pre>
         *
         * @return the hash code
         */
        @Override
        public int hashCode() {
            int result = Float.hashCode(_1);
            result = 31 * result + Float.hashCode(_2);
            result = 31 * result + Float.hashCode(_3);
            result = 31 * result + Float.hashCode(_4);
            result = 31 * result + Float.hashCode(_5);
            result = 31 * result + Float.hashCode(_6);
            result = 31 * result + Float.hashCode(_7);
            result = 31 * result + Float.hashCode(_8);
            return 31 * result + Float.hashCode(_9);
        }

        /**
         * Compares this tuple to another object for equality.
         * Element equality follows {@link Float#compare(float, float)} / {@code N.equals} semantics:
         * {@code NaN} equals {@code NaN}, and {@code +0.0f} is not equal to {@code -0.0f}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple9 t1 = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f);
         * FloatTuple.FloatTuple9 t2 = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f);
         * boolean eq = t1.equals(t2); // returns true
         *
         * FloatTuple.FloatTuple9 t3 = FloatTuple.of(9.0f, 8.0f, 7.0f, 6.0f, 5.0f, 4.0f, 3.0f, 2.0f, 1.0f);
         * boolean neq = t1.equals(t3); // returns false (different order)
         *
         * FloatTuple.FloatTuple9 nanTuple1 = FloatTuple.of(Float.NaN, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f);
         * FloatTuple.FloatTuple9 nanTuple2 = FloatTuple.of(Float.NaN, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f);
         * boolean nanEq = nanTuple1.equals(nanTuple2); // returns true (NaN equals NaN via Float.compare)
         *
         * boolean nullEq = t1.equals(null); // returns false
         * }</pre>
         *
         * @param obj the object to compare with
         * @return {@code true} if obj is a FloatTuple.FloatTuple9 with equal elements
         */
        @Override
        public boolean equals(final Object obj) {
            if (this == obj) {
                return true;
            } else if (!(obj instanceof final FloatTuple9 other)) {
                return false;
            } else {
                return N.equals(_1, other._1) && N.equals(_2, other._2) && N.equals(_3, other._3) && N.equals(_4, other._4) && N.equals(_5, other._5)
                        && N.equals(_6, other._6) && N.equals(_7, other._7) && N.equals(_8, other._8) && N.equals(_9, other._9);
            }
        }

        /**
         * Returns a string representation of this tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * FloatTuple.FloatTuple9 t = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f);
         * String s = t.toString(); // returns "(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0, 9.0)"
         *
         * FloatTuple.FloatTuple9 neg = FloatTuple.of(-1.0f, -2.0f, -3.0f, -4.0f, -5.0f, -6.0f, -7.0f, -8.0f, -9.0f);
         * String negS = neg.toString(); // returns "(-1.0, -2.0, -3.0, -4.0, -5.0, -6.0, -7.0, -8.0, -9.0)"
         *
         * FloatTuple.FloatTuple9 special = FloatTuple.of(Float.NaN, Float.POSITIVE_INFINITY, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f);
         * String specS = special.toString(); // returns "(NaN, Infinity, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0)"
         *
         * FloatTuple.FloatTuple9 zeros = FloatTuple.of(0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f);
         * String zeroS = zeros.toString(); // returns "(0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0)"
         * }</pre>
         *
         * @return {@code "(_1, _2, _3, _4, _5, _6, _7, _8, _9)"}
         */
        @Override
        public String toString() {
            return "(" + _1 + ", " + _2 + ", " + _3 + ", " + _4 + ", " + _5 + ", " + _6 + ", " + _7 + ", " + _8 + ", " + _9 + ")";
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public float[] toArray() {
            return new float[] { _1, _2, _3, _4, _5, _6, _7, _8, _9 };
        }

        /**
         * Returns the internal array of float elements.
         * The array is lazily initialized on first access.
         * <p><b>&#9888;&#65039; Warning:</b> The returned array is the internal representation of this tuple.
         * Modifying the returned array will compromise the immutability of this tuple.
         * Use {@link #toArray()} instead if you need an array that can be safely modified.
         * </p>
         *
         * @return the internal array of float elements
         */
        @Override
        float[] elements() {
            float[] a = elements;

            if (a == null) {
                elements = a = new float[] { _1, _2, _3, _4, _5, _6, _7, _8, _9 };
            }

            return a;
        }
    }

}
