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

import com.landawn.abacus.annotation.MayReturnNull;
import com.landawn.abacus.util.BooleanTuple.BooleanTuple0;
import com.landawn.abacus.util.BooleanTuple.BooleanTuple1;
import com.landawn.abacus.util.BooleanTuple.BooleanTuple2;
import com.landawn.abacus.util.BooleanTuple.BooleanTuple3;
import com.landawn.abacus.util.BooleanTuple.BooleanTuple4;
import com.landawn.abacus.util.BooleanTuple.BooleanTuple5;
import com.landawn.abacus.util.BooleanTuple.BooleanTuple6;
import com.landawn.abacus.util.BooleanTuple.BooleanTuple7;
import com.landawn.abacus.util.BooleanTuple.BooleanTuple8;
import com.landawn.abacus.util.BooleanTuple.BooleanTuple9;
import com.landawn.abacus.util.u.Optional;
import com.landawn.abacus.util.stream.Stream;

/**
 * The sealed base class for immutable tuples of zero to nine {@code boolean} values.
 *
 * <p>Use {@link #of()} for the shared empty tuple or pass individual values to the matching
 * {@code of(...)} overload. The factories cache all combinations of one to four values.
 * Each nested class has a fixed {@link #arity() arity} and stores
 * its values in public final fields named {@code _1}, {@code _2}, and so on, in argument order.</p>
 *
 * <pre>{@code
 * BooleanTuple.BooleanTuple3 flags = BooleanTuple.of(true, false, true);
 * assert flags._1;
 * assert flags.stream().filter(b -> b).count() == 2;
 * }</pre>
 *
 * <p>The array factory {@link #from(boolean[])} is deprecated. The eight- and nine-argument
 * {@code of(...)} factories and their result types, {@link BooleanTuple8} and {@link BooleanTuple9}, are also deprecated.
 * For eight or nine values, prefer a record or class with named components.</p>
 *
 * <h2>Working with tuples</h2>
 * <p>Use {@link #contains(boolean)} to test membership and {@link #reversed()} to reverse the order.
 * {@link #forEach(Throwables.BooleanConsumer) forEach} and {@link #stream()} preserve element order.
 * {@link #toArray()} and {@link #toList()} return independent copies.</p>
 *
 * <p>{@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
 * {@link #filter(Throwables.Predicate) filter} pass the whole tuple to the callback exactly once,
 * even when the tuple is empty. {@link BooleanTuple2} and {@link BooleanTuple3} also offer overloads
 * that pass the values as separate primitive arguments. {@link #toOptional()} always returns
 * a present optional, including for an empty tuple.</p>
 *
 * <h2>Boolean values</h2>
 * <p>Boolean tuples have no numeric aggregates. Use {@link #contains(boolean) contains(true)}
 * to test whether any element is true. {@link #stream()} boxes each value as a {@link Boolean}.
 * Use {@link #forEach(Throwables.BooleanConsumer) forEach} to visit the values without boxing.</p>
 *
 * <p>For the {@link BooleanTuple0 empty tuple}, {@code contains} returns {@code false} for
 * either argument and the stream is empty.</p>
 *
 * @param <TP> the concrete tuple type returned by {@link #reversed()}, wrapped by {@link #filter(Throwables.Predicate)}
 *        and {@link #toOptional()}, and passed to whole-tuple callbacks
 * @see PrimitiveTuple
 * @see ByteTuple
 * @see CharTuple
 * @see ShortTuple
 * @see IntTuple
 * @see LongTuple
 * @see FloatTuple
 * @see DoubleTuple
 */
@SuppressWarnings("java:S116")
@com.landawn.abacus.annotation.Immutable
public abstract sealed class BooleanTuple<TP extends BooleanTuple<TP>> extends PrimitiveTuple<TP> permits BooleanTuple0, BooleanTuple1, BooleanTuple2,
        BooleanTuple3, BooleanTuple4, BooleanTuple5, BooleanTuple6, BooleanTuple7, BooleanTuple8, BooleanTuple9 {

    // Precomputed constants for multiplication-free hashCode() matching Arrays.hashCode(boolean[]).
    // Boolean.hashCode(false) = 1237, Boolean.hashCode(true) = 1231 (delta = -6).
    private static final int HASH_DELTA_0 = -6;
    private static final int HASH_DELTA_1 = HASH_DELTA_0 * 31;
    private static final int HASH_DELTA_2 = HASH_DELTA_1 * 31;
    private static final int HASH_DELTA_3 = HASH_DELTA_2 * 31;
    private static final int HASH_DELTA_4 = HASH_DELTA_3 * 31;
    private static final int HASH_DELTA_5 = HASH_DELTA_4 * 31;
    private static final int HASH_DELTA_6 = HASH_DELTA_5 * 31;
    private static final int HASH_DELTA_7 = HASH_DELTA_6 * 31;
    private static final int HASH_DELTA_8 = HASH_DELTA_7 * 31;

    private static final int BASE_HASH_1 = 31 + 1237;
    private static final int BASE_HASH_2 = 31 * BASE_HASH_1 + 1237;
    private static final int BASE_HASH_3 = 31 * BASE_HASH_2 + 1237;
    private static final int BASE_HASH_4 = 31 * BASE_HASH_3 + 1237;
    private static final int BASE_HASH_5 = 31 * BASE_HASH_4 + 1237;
    private static final int BASE_HASH_6 = 31 * BASE_HASH_5 + 1237;
    private static final int BASE_HASH_7 = 31 * BASE_HASH_6 + 1237;
    private static final int BASE_HASH_8 = 31 * BASE_HASH_7 + 1237;
    private static final int BASE_HASH_9 = 31 * BASE_HASH_8 + 1237;

    /**
     * Initializes the base class of the nested {@code boolean} tuple types.
     */
    BooleanTuple() {
    }

    /**
     * Returns the shared empty {@code boolean} tuple.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * BooleanTuple.BooleanTuple0 empty = BooleanTuple.of();
     * empty.arity();   // returns 0
     * }</pre>
     *
     * @return the shared tuple of arity zero
     */
    public static BooleanTuple0 of() {
        return BooleanTuple0.EMPTY;
    }

    /**
     * Returns a cached {@link BooleanTuple1} containing one {@code boolean} value.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * BooleanTuple.BooleanTuple1 single = BooleanTuple.of(true);
     * assert single._1 == true;
     * assert single == BooleanTuple.of(true);
     * }</pre>
     *
     * @param _1 the only {@code boolean} value
     * @return a cached tuple containing the specified value
     */
    public static BooleanTuple1 of(final boolean _1) {
        return _1 ? BooleanTuple1.TRUE : BooleanTuple1.FALSE;
    }

    /**
     * Returns a cached {@link BooleanTuple2} containing two {@code boolean} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * BooleanTuple.BooleanTuple2 pair = BooleanTuple.of(true, false);
     * assert pair._1 == true;
     * assert pair._2 == false;
     * assert pair == BooleanTuple.of(true, false);
     * }</pre>
     *
     * @param _1 the first {@code boolean} value
     * @param _2 the second {@code boolean} value
     * @return a cached tuple containing the specified values
     */
    public static BooleanTuple2 of(final boolean _1, final boolean _2) {
        return BooleanTuple2.CACHE[(_1 ? 2 : 0) | (_2 ? 1 : 0)];
    }

    /**
     * Returns a cached {@link BooleanTuple3} containing three {@code boolean} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * BooleanTuple.BooleanTuple3 triple = BooleanTuple.of(true, false, true);
     * assert triple._1 == true;
     * assert triple._3 == true;
     * assert triple == BooleanTuple.of(true, false, true);
     * }</pre>
     *
     * @param _1 the first {@code boolean} value
     * @param _2 the second {@code boolean} value
     * @param _3 the third {@code boolean} value
     * @return a cached tuple containing the specified values
     */
    public static BooleanTuple3 of(final boolean _1, final boolean _2, final boolean _3) {
        return BooleanTuple3.CACHE[(_1 ? 4 : 0) | (_2 ? 2 : 0) | (_3 ? 1 : 0)];
    }

    /**
     * Returns a cached {@link BooleanTuple4} containing four {@code boolean} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * BooleanTuple.BooleanTuple4 tuple = BooleanTuple.of(true, false, true, false);
     * assert tuple._1 == true;
     * assert tuple._4 == false;
     * assert tuple == BooleanTuple.of(true, false, true, false);
     * }</pre>
     *
     * @param _1 the first {@code boolean} value
     * @param _2 the second {@code boolean} value
     * @param _3 the third {@code boolean} value
     * @param _4 the fourth {@code boolean} value
     * @return a cached tuple containing the specified values
     */
    public static BooleanTuple4 of(final boolean _1, final boolean _2, final boolean _3, final boolean _4) {
        return BooleanTuple4.CACHE[(_1 ? 8 : 0) | (_2 ? 4 : 0) | (_3 ? 2 : 0) | (_4 ? 1 : 0)];
    }

    /**
     * Creates a new {@link BooleanTuple5} containing five {@code boolean} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * BooleanTuple.BooleanTuple5 tuple = BooleanTuple.of(true, false, true, false, true);
     * assert tuple._1 == true;
     * assert tuple._5 == true;
     * }</pre>
     *
     * @param _1 the first {@code boolean} value
     * @param _2 the second {@code boolean} value
     * @param _3 the third {@code boolean} value
     * @param _4 the fourth {@code boolean} value
     * @param _5 the fifth {@code boolean} value
     * @return a new tuple containing the specified values
     */
    public static BooleanTuple5 of(final boolean _1, final boolean _2, final boolean _3, final boolean _4, final boolean _5) {
        return new BooleanTuple5(_1, _2, _3, _4, _5);
    }

    /**
     * Creates a new {@link BooleanTuple6} containing six {@code boolean} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * BooleanTuple.BooleanTuple6 tuple = BooleanTuple.of(true, false, true, false, true, false);
     * assert tuple._1 == true;
     * assert tuple._6 == false;
     * }</pre>
     *
     * @param _1 the first {@code boolean} value
     * @param _2 the second {@code boolean} value
     * @param _3 the third {@code boolean} value
     * @param _4 the fourth {@code boolean} value
     * @param _5 the fifth {@code boolean} value
     * @param _6 the sixth {@code boolean} value
     * @return a new tuple containing the specified values
     */
    public static BooleanTuple6 of(final boolean _1, final boolean _2, final boolean _3, final boolean _4, final boolean _5, final boolean _6) {
        return new BooleanTuple6(_1, _2, _3, _4, _5, _6);
    }

    /**
     * Creates a new {@link BooleanTuple7} containing seven {@code boolean} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * BooleanTuple.BooleanTuple7 tuple = BooleanTuple.of(true, false, true, false, true, false, true);
     * assert tuple._1 == true;
     * assert tuple._7 == true;
     * }</pre>
     *
     * @param _1 the first {@code boolean} value
     * @param _2 the second {@code boolean} value
     * @param _3 the third {@code boolean} value
     * @param _4 the fourth {@code boolean} value
     * @param _5 the fifth {@code boolean} value
     * @param _6 the sixth {@code boolean} value
     * @param _7 the seventh {@code boolean} value
     * @return a new tuple containing the specified values
     */
    public static BooleanTuple7 of(final boolean _1, final boolean _2, final boolean _3, final boolean _4, final boolean _5, final boolean _6,
            final boolean _7) {
        return new BooleanTuple7(_1, _2, _3, _4, _5, _6, _7);
    }

    /**
     * Creates a new {@link BooleanTuple8} containing eight {@code boolean} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * BooleanTuple.BooleanTuple8 tuple = BooleanTuple.of(true, false, true, false, true, false, true, false);
     * assert tuple._1 == true;
     * assert tuple._8 == false;
     * }</pre>
     *
     * @param _1 the first {@code boolean} value
     * @param _2 the second {@code boolean} value
     * @param _3 the third {@code boolean} value
     * @param _4 the fourth {@code boolean} value
     * @param _5 the fifth {@code boolean} value
     * @param _6 the sixth {@code boolean} value
     * @param _7 the seventh {@code boolean} value
     * @param _8 the eighth {@code boolean} value
     * @return a new tuple containing the specified values
     * @deprecated Prefer a record or class with named components for eight {@code boolean} values.
     */
    @Deprecated
    public static BooleanTuple8 of(final boolean _1, final boolean _2, final boolean _3, final boolean _4, final boolean _5, final boolean _6, final boolean _7,
            final boolean _8) {
        return new BooleanTuple8(_1, _2, _3, _4, _5, _6, _7, _8);
    }

    /**
     * Creates a new {@link BooleanTuple9} containing nine {@code boolean} values in argument order.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * BooleanTuple.BooleanTuple9 tuple = BooleanTuple.of(true, false, true, false, true, false, true, false, true);
     * assert tuple._1 == true;
     * assert tuple._9 == true;
     * }</pre>
     *
     * @param _1 the first {@code boolean} value
     * @param _2 the second {@code boolean} value
     * @param _3 the third {@code boolean} value
     * @param _4 the fourth {@code boolean} value
     * @param _5 the fifth {@code boolean} value
     * @param _6 the sixth {@code boolean} value
     * @param _7 the seventh {@code boolean} value
     * @param _8 the eighth {@code boolean} value
     * @param _9 the ninth {@code boolean} value
     * @return a new tuple containing the specified values
     * @deprecated Prefer a record or class with named components for nine {@code boolean} values.
     */
    @Deprecated
    public static BooleanTuple9 of(final boolean _1, final boolean _2, final boolean _3, final boolean _4, final boolean _5, final boolean _6, final boolean _7,
            final boolean _8, final boolean _9) {
        return new BooleanTuple9(_1, _2, _3, _4, _5, _6, _7, _8, _9);
    }

    /**
     * Copies up to nine values into a tuple whose arity is determined by the array length.
     * A {@code null} or empty array yields the shared empty tuple. Subsequent changes to the
     * array leave the tuple unchanged.
     *
     * <p>Because the arity depends on the array length at runtime, this method returns
     * {@code BooleanTuple<?>}. Use pattern matching to narrow the concrete subtype, or call an
     * {@code of(...)} overload when the arity is known.</p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * boolean[] values = {true, false};
     * BooleanTuple<?> tuple = BooleanTuple.from(values);
     * if (tuple instanceof BooleanTuple.BooleanTuple2 pair) {
     *     assert pair._1 == values[0] && pair._2 == values[1];
     * }
     * BooleanTuple.from(null).arity();   // returns 0
     * BooleanTuple.from(new boolean[10]);   // throws IllegalArgumentException
     * }</pre>
     *
     * @param values the values in array order, or {@code null} for an empty tuple
     * @return the tuple of the corresponding arity
     * @throws IllegalArgumentException if the array has more than nine elements
     * @deprecated Prefer the {@code of(...)} overloads when the arity is known.
     * @see #of()
     * @see #of(boolean)
     */
    @Deprecated
    public static BooleanTuple<?> from(final boolean[] values) throws IllegalArgumentException {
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
     * Returns a tuple of the same type and arity with the elements in reverse order.
     * Empty and single-element tuples return themselves. For two to four elements,
     * the result is the cached tuple for the reversed values. Larger tuples return a new instance.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * BooleanTuple.BooleanTuple2 pair = BooleanTuple.of(true, false);
     * pair.reversed().equals(BooleanTuple.of(false, true));   // returns true
     * pair.reversed().reversed().equals(pair);                // returns true
     * }</pre>
     *
     * @return the reversed tuple
     */
    @Override
    public abstract TP reversed();

    /**
     * Tests whether any element equals {@code value}. An empty tuple returns {@code false}.
     * Use {@code !contains(false)} to test whether all elements are true, including for an empty tuple.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * BooleanTuple.BooleanTuple2 pair = BooleanTuple.of(true, false);
     * pair.contains(true);                // returns true
     * pair.contains(false);               // returns true
     * BooleanTuple.of().contains(true);   // returns false
     * }</pre>
     *
     * @param value the value to search for
     * @return {@code true} if an element equals {@code value}, otherwise {@code false}
     */
    public abstract boolean contains(boolean value);

    /**
     * Returns a new array of length {@link #arity()} in tuple order. Changing the array
     * leaves this tuple unchanged.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * BooleanTuple.BooleanTuple2 pair = BooleanTuple.of(true, false);
     * boolean[] values = pair.toArray();
     * values[0] = false;
     * assert pair._1 == true;
     * }</pre>
     *
     * @return a new array containing the elements in tuple order
     * @see #toList()
     * @see #stream()
     */
    public abstract boolean[] toArray();

    /**
     * Returns a new mutable {@link BooleanList} in tuple order. Changing the list leaves
     * this tuple and any previously returned lists unchanged.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * BooleanTuple.BooleanTuple2 pair = BooleanTuple.of(true, false);
     * BooleanList values = pair.toList();
     * values.add(true);   // adds a third element to the list
     * assert values.size() == 3 && pair.arity() == 2;
     * }</pre>
     *
     * @return a new mutable list containing the elements in tuple order
     * @see #toArray()
     * @see #stream()
     */
    public BooleanList toList() {
        return BooleanList.of(toArray());
    }

    /**
     * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
     * If the action throws, the exception propagates immediately and iteration stops.
     * An empty tuple checks for a {@code null} action but never invokes it.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * BooleanTuple.BooleanTuple2 pair = BooleanTuple.of(true, false);
     * BooleanList seen = new BooleanList();
     * pair.forEach(seen::add);           // visits the elements in order
     * seen.equals(pair.toList());        // returns true
     * BooleanTuple.of().forEach(null);   // throws IllegalArgumentException
     * }</pre>
     *
     * @param <E> the type of exception the action may throw
     * @param action the non-null action to invoke for each element
     * @throws IllegalArgumentException if {@code action} is {@code null}
     * @throws E if the action throws an exception
     * @see #stream()
     * @see #accept(Throwables.Consumer)
     */
    public abstract <E extends Exception> void forEach(Throwables.BooleanConsumer<E> action) throws IllegalArgumentException, E;

    /**
     * Returns a sequential {@link Stream} of boxed {@link Boolean} values in tuple order.
     * Each call returns an independent stream.
     * Use {@link #forEach(Throwables.BooleanConsumer) forEach} to visit the values without boxing.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * BooleanTuple.BooleanTuple2 pair = BooleanTuple.of(true, false);
     * pair.stream().count();                // returns 2L
     * BooleanTuple.of().stream().count();   // returns 0L
     * }</pre>
     *
     * @return a sequential stream of boxed elements in tuple order
     * @see #toArray()
     * @see #toList()
     * @see #forEach(Throwables.BooleanConsumer)
     */
    public abstract Stream<Boolean> stream();

    // Only called with primitive boolean fields. The varargs array is deliberate in two ways:
    // - It is new for every stream. Stream.toCollection can pass a writable view of it to the target
    //   collection's addAll, so a shared array would let that collection change what later streams return.
    // - It is an Object[], not a Boolean[]. Before abacus-common 8.3.5, Stream.toArray() kept the runtime
    //   type of this array, so storing any other object in the result threw ArrayStoreException.
    @SuppressWarnings("unchecked")
    private static Stream<Boolean> boxedStream(final Object... values) {
        return (Stream<Boolean>) (Stream<?>) Stream.of(values);
    }

    /**
     * Returns a hash code based on the elements in tuple order.
     * The result matches {@link java.util.Arrays#hashCode(boolean[]) Arrays.hashCode(toArray())}
     * without allocating an array. The empty tuple has hash code {@code 1}.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * BooleanTuple.BooleanTuple2 pair = BooleanTuple.of(true, false);
     * assert pair.hashCode() == java.util.Arrays.hashCode(pair.toArray());
     * BooleanTuple.of().hashCode();   // returns 1
     * }</pre>
     *
     * @return a hash code consistent with {@link #equals(Object)}
     * @see #equals(Object)
     */
    @Override
    public abstract int hashCode();

    /**
     * Tests whether {@code obj} is a {@code BooleanTuple} with the same arity and equal elements in the same order.
     * Tuples of different primitive types are distinct.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * BooleanTuple.BooleanTuple2 pair = BooleanTuple.of(true, false);
     * pair.equals(BooleanTuple.of(true, false));   // returns true
     * pair.equals(BooleanTuple.of());              // returns false
     * pair.equals(BooleanTuple.of(false, true));   // returns false
     * pair.equals(null);                           // returns false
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
     * BooleanTuple.of(true, false).toString();   // returns "(true, false)"
     * BooleanTuple.of().toString();              // returns "()"
     * }</pre>
     *
     * @return the string representation of this tuple
     */
    @Override
    public abstract String toString();

    /**
     * The empty {@link BooleanTuple} (arity zero).
     *
     * <p>Use {@link BooleanTuple#of()} to obtain the shared instance. The constructor is package-private.
     * Because this type is public, a {@code switch} over {@link BooleanTuple} can match all ten arities
     * without a {@code default} branch.</p>
     *
     * <p>{@link #reversed()} returns this instance. {@link #contains(boolean)} always returns
     * {@code false}, and {@link #stream()} returns an empty stream.</p>
     *
     * <pre>{@code
     * BooleanTuple.BooleanTuple0 empty = BooleanTuple.of();
     * assert empty.reversed() == empty;
     * assert empty.toOptional().isPresent();
     * }</pre>
     *
     * @see BooleanTuple#of()
     */
    public static final class BooleanTuple0 extends BooleanTuple<BooleanTuple0> implements EmptyTuple {
        /** The shared empty {@code boolean} tuple. */
        private static final BooleanTuple0 EMPTY = new BooleanTuple0();

        /** Constructs an empty tuple. */
        BooleanTuple0() {
        }

        /**
         * Returns the number of elements in this tuple, which is always {@code 0}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * BooleanTuple.of().arity();   // returns 0
         * }</pre>
         *
         * @return {@code 0}
         */
        @Override
        public int arity() {
            return 0;
        }

        /**
         * Returns this tuple because it has no elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * BooleanTuple.BooleanTuple0 empty = BooleanTuple.of();
         * assert empty.reversed() == empty;
         * }</pre>
         *
         * @return {@code this}
         */
        @Override
        public BooleanTuple0 reversed() {
            return this;
        }

        /**
         * Returns {@code false} because this tuple has no elements.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * BooleanTuple.of().contains(true);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code false}
         */
        @Override
        public boolean contains(final boolean value) {
            return false;
        }

        /**
         * Returns the string {@code "()"} for this empty tuple.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * BooleanTuple.of().toString();   // returns "()"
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
        public boolean[] toArray() {
            return new boolean[0];
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public BooleanList toList() {
            return new BooleanList();
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public <E extends Exception> void forEach(final Throwables.BooleanConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public Stream<Boolean> stream() {
            return Stream.empty();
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
            return obj instanceof BooleanTuple0;
        }

    }

    /**
     * An immutable tuple of one {@code boolean} value.
     *
     * <p>The public final field {@link #_1} holds the only value.
     * {@link #reversed()} returns this instance.</p>
     *
     * <pre>{@code
     * BooleanTuple.BooleanTuple1 single = BooleanTuple.of(true);
     * assert single._1 == true;
     * assert single.reversed() == single;
     * }</pre>
     *
     * @see BooleanTuple#of(boolean)
     */
    public static final class BooleanTuple1 extends BooleanTuple<BooleanTuple1> {

        private static final BooleanTuple1 FALSE = new BooleanTuple1(false);
        private static final BooleanTuple1 TRUE = new BooleanTuple1(true);

        /** The only {@code boolean} value in this tuple. */
        public final boolean _1;

        /** Constructs a tuple with its element set to {@code false}. */
        BooleanTuple1() {
            this(false);
        }

        /**
         * Constructs a tuple with the specified value.
         *
         * @param _1 the only {@code boolean} value
         */
        BooleanTuple1(final boolean _1) {
            this._1 = _1;
        }

        /**
         * Returns the number of elements in this tuple, which is always {@code 1}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * BooleanTuple.of(true).arity();   // returns 1
         * }</pre>
         *
         * @return {@code 1}
         */
        @Override
        public int arity() {
            return 1;
        }

        /**
         * Returns this tuple because its only element stays in place.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * BooleanTuple.BooleanTuple1 single = BooleanTuple.of(true);
         * assert single.reversed() == single;
         * }</pre>
         *
         * @return {@code this}
         */
        @Override
        public BooleanTuple1 reversed() {
            return this;
        }

        /**
         * Tests whether the only element equals {@code value}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * BooleanTuple.BooleanTuple1 single = BooleanTuple.of(true);
         * single.contains(true);    // returns true
         * single.contains(false);   // returns false
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if {@code _1} equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final boolean value) {
            return _1 == value;
        }

        /**
         * Returns a hash code based on the single element.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * BooleanTuple.BooleanTuple1 single = BooleanTuple.of(true);
         * assert single.hashCode() == java.util.Arrays.hashCode(single.toArray());
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            return _1 ? 1262 : 1268;
        }

        /**
         * Tests whether {@code obj} is a {@code BooleanTuple1} with an equal element.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * BooleanTuple.BooleanTuple1 single = BooleanTuple.of(true);
         * var same = BooleanTuple.of(true);
         * single.equals(same);                // returns true
         * single.equals(BooleanTuple.of());   // returns false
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
            } else if (!(obj instanceof final BooleanTuple1 other)) {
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
         * BooleanTuple.of(true).toString();   // returns "(true)"
         * }</pre>
         *
         * @return the string representation of this tuple
         */
        @Override
        public String toString() {
            return _1 ? "(true)" : "(false)";
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public boolean[] toArray() {
            return new boolean[] { _1 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public BooleanList toList() {
            return BooleanList.of(new boolean[] { _1 });
        }

        /**
         * Invokes {@code action} once with {@code _1}, passing the primitive value directly.
         * If the action throws, the exception propagates immediately.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * BooleanTuple.BooleanTuple1 single = BooleanTuple.of(true);
         * BooleanList seen = new BooleanList();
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
        public <E extends Exception> void forEach(final Throwables.BooleanConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1);
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public Stream<Boolean> stream() {
            return boxedStream(_1);
        }

    }

    /**
     * An immutable tuple of two {@code boolean} values.
     *
     * <p>The public final fields {@link #_1} and {@link #_2} hold the values in argument order.</p>
     *
     * <p>The overloads {@link #accept(Throwables.BooleanBiConsumer) accept},
     * {@link #map(Throwables.BooleanBiFunction) map}, and {@link #filter(Throwables.BooleanBiPredicate) filter}
     * pass both primitive values as separate arguments. The inherited
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} methods pass the whole pair as one argument.</p>
     *
     * <pre>{@code
     * BooleanTuple.BooleanTuple2 pair = BooleanTuple.of(true, false);
     * assert pair.map((a, b) -> a && !b);
     * assert pair.map(t -> t.arity()) == 2;
     * }</pre>
     *
     * @see BooleanTuple#of(boolean, boolean)
     */
    public static final class BooleanTuple2 extends BooleanTuple<BooleanTuple2> {

        // Indexed by (_1 ? 2 : 0) | (_2 ? 1 : 0); the first component is the high bit.
        private static final BooleanTuple2[] CACHE = { new BooleanTuple2(false, false), new BooleanTuple2(false, true), new BooleanTuple2(true, false),
                new BooleanTuple2(true, true) };

        /** The first {@code boolean} value in this tuple. */
        public final boolean _1;
        /** The second {@code boolean} value in this tuple. */
        public final boolean _2;

        /** Constructs a tuple with all elements set to {@code false}. */
        BooleanTuple2() {
            this(false, false);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code boolean} value
         * @param _2 the second {@code boolean} value
         */
        BooleanTuple2(final boolean _1, final boolean _2) {
            this._1 = _1;
            this._2 = _2;
        }

        /**
         * Returns the number of elements in this tuple, which is always {@code 2}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * BooleanTuple.of(true, false).arity();   // returns 2
         * }</pre>
         *
         * @return {@code 2}
         */
        @Override
        public int arity() {
            return 2;
        }

        /**
         * Returns a cached tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * BooleanTuple.BooleanTuple2 pair = BooleanTuple.of(true, false);
         * assert pair.reversed()._1 == pair._2;
         * assert pair.reversed()._2 == pair._1;
         * }</pre>
         *
         * @return a cached tuple containing {@code (_2, _1)}
         */
        @Override
        public BooleanTuple2 reversed() {
            return BooleanTuple.of(_2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * BooleanTuple.BooleanTuple2 pair = BooleanTuple.of(true, false);
         * pair.contains(true);    // returns true
         * pair.contains(false);   // returns true
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final boolean value) {
            return _1 == value || _2 == value;
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         * Use {@link #accept(Throwables.BooleanBiConsumer) accept} to pass both elements in one call.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * BooleanTuple.BooleanTuple2 pair = BooleanTuple.of(true, false);
         * BooleanList seen = new BooleanList();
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
         * @see #accept(Throwables.BooleanBiConsumer)
         */
        @Override
        public <E extends Exception> void forEach(final Throwables.BooleanConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1);
            action.accept(_2);
        }

        /**
         * Invokes {@code action} once with {@code (_1, _2)} as separate primitive arguments.
         * The inherited {@link #accept(Throwables.Consumer) accept} method passes the whole pair as one argument.
         * Use {@link #forEach(Throwables.BooleanConsumer) forEach} to visit each element separately.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * BooleanTuple.BooleanTuple2 pair = BooleanTuple.of(true, false);
         * StringBuilder text = new StringBuilder();
         * pair.accept((a, b) -> text.append(a).append(", ").append(b));   // appends "true, false"
         * text.toString().equals("true, false");                          // returns true
         * }</pre>
         *
         * @param <E> the type of exception the action may throw
         * @param action the non-null action that receives both elements in tuple order
         * @throws IllegalArgumentException if {@code action} is {@code null}
         * @throws E if the action throws an exception
         * @see #accept(Throwables.Consumer)
         * @see #forEach(Throwables.BooleanConsumer)
         * @see #map(Throwables.BooleanBiFunction)
         * @see #filter(Throwables.BooleanBiPredicate)
         */
        public <E extends Exception> void accept(final Throwables.BooleanBiConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1, _2);
        }

        /**
         * Applies {@code mapper} once to {@code (_1, _2)} as separate primitive arguments.
         * The inherited {@link #map(Throwables.Function) map} method passes the whole pair as one argument.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * BooleanTuple.BooleanTuple2 pair = BooleanTuple.of(true, false);
         * boolean parity = pair.map((a, b) -> a ^ b);
         * assert parity;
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
         * @see #accept(Throwables.BooleanBiConsumer)
         * @see #filter(Throwables.BooleanBiPredicate)
         */
        @MayReturnNull
        public <U, E extends Exception> U map(final Throwables.BooleanBiFunction<? extends U, E> mapper) throws IllegalArgumentException, E {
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
         * BooleanTuple.BooleanTuple2 pair = BooleanTuple.of(true, false);
         * pair.filter((a, b) -> a && !b).isPresent();   // returns true
         * pair.filter((a, b) -> a && b).isEmpty();      // returns true
         * }</pre>
         *
         * @param <E> the type of exception the predicate may throw
         * @param predicate the non-null predicate that receives both elements in tuple order
         * @return an {@link Optional} containing this tuple if the predicate returns {@code true},
         *         otherwise {@link Optional#empty()}
         * @throws IllegalArgumentException if {@code predicate} is {@code null}
         * @throws E if the predicate throws an exception
         * @see #filter(Throwables.Predicate)
         * @see #accept(Throwables.BooleanBiConsumer)
         * @see #map(Throwables.BooleanBiFunction)
         * @see #toOptional()
         */
        public <E extends Exception> Optional<BooleanTuple2> filter(final Throwables.BooleanBiPredicate<E> predicate) throws IllegalArgumentException, E {
            N.checkArgNotNull(predicate, cs.predicate);

            return predicate.test(_1, _2) ? Optional.of(this) : Optional.empty();
        }

        /**
         * Returns a hash code based on the elements in tuple order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * BooleanTuple.BooleanTuple2 pair = BooleanTuple.of(true, false);
         * assert pair.hashCode() == java.util.Arrays.hashCode(pair.toArray());
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            return (_1 ? BASE_HASH_2 + HASH_DELTA_1 : BASE_HASH_2) + (_2 ? HASH_DELTA_0 : 0);
        }

        /**
         * Tests whether {@code obj} is a {@code BooleanTuple2} with equal elements in the same order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * BooleanTuple.BooleanTuple2 pair = BooleanTuple.of(true, false);
         * var same = BooleanTuple.of(true, false);
         * pair.equals(same);                // returns true
         * pair.equals(BooleanTuple.of());   // returns false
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
            } else if (!(obj instanceof final BooleanTuple2 other)) {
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
         * BooleanTuple.of(true, false).toString();   // returns "(true, false)"
         * }</pre>
         *
         * @return the string representation of this tuple
         */
        @Override
        public String toString() {
            return _1 ? (_2 ? "(true, true)" : "(true, false)") : (_2 ? "(false, true)" : "(false, false)");
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public boolean[] toArray() {
            return new boolean[] { _1, _2 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public BooleanList toList() {
            return BooleanList.of(new boolean[] { _1, _2 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public Stream<Boolean> stream() {
            return boxedStream(_1, _2);
        }

    }

    /**
     * An immutable tuple of three {@code boolean} values.
     *
     * <p>The public final fields {@link #_1}, {@link #_2}, and {@link #_3} hold the values in argument order.</p>
     *
     * <p>The overloads {@link #accept(Throwables.BooleanTriConsumer) accept},
     * {@link #map(Throwables.BooleanTriFunction) map}, and {@link #filter(Throwables.BooleanTriPredicate) filter}
     * pass all three primitive values as separate arguments. The inherited
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} methods pass the whole triple as one argument.</p>
     *
     * <pre>{@code
     * BooleanTuple.BooleanTuple3 triple = BooleanTuple.of(true, false, true);
     * assert triple.map((a, b, c) -> a && !b && c);
     * assert triple.map(t -> t.arity()) == 3;
     * }</pre>
     *
     * @see BooleanTuple#of(boolean, boolean, boolean)
     */
    public static final class BooleanTuple3 extends BooleanTuple<BooleanTuple3> {

        // Indexed by (_1 ? 4 : 0) | (_2 ? 2 : 0) | (_3 ? 1 : 0); the first component is the high bit.
        private static final BooleanTuple3[] CACHE = { new BooleanTuple3(false, false, false), new BooleanTuple3(false, false, true),
                new BooleanTuple3(false, true, false), new BooleanTuple3(false, true, true), new BooleanTuple3(true, false, false),
                new BooleanTuple3(true, false, true), new BooleanTuple3(true, true, false), new BooleanTuple3(true, true, true) };

        private static final String[] TO_STRING_CACHE = { "(false, false, false)", "(false, false, true)", "(false, true, false)", "(false, true, true)",
                "(true, false, false)", "(true, false, true)", "(true, true, false)", "(true, true, true)" };

        /** The first {@code boolean} value in this tuple. */
        public final boolean _1;
        /** The second {@code boolean} value in this tuple. */
        public final boolean _2;
        /** The third {@code boolean} value in this tuple. */
        public final boolean _3;

        /** Constructs a tuple with all elements set to {@code false}. */
        BooleanTuple3() {
            this(false, false, false);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code boolean} value
         * @param _2 the second {@code boolean} value
         * @param _3 the third {@code boolean} value
         */
        BooleanTuple3(final boolean _1, final boolean _2, final boolean _3) {
            this._1 = _1;
            this._2 = _2;
            this._3 = _3;
        }

        /**
         * Returns the number of elements in this tuple, which is always {@code 3}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * BooleanTuple.of(true, false, true).arity();   // returns 3
         * }</pre>
         *
         * @return {@code 3}
         */
        @Override
        public int arity() {
            return 3;
        }

        /**
         * Returns a cached tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * BooleanTuple.BooleanTuple3 triple = BooleanTuple.of(true, true, false);
         * assert triple.reversed()._1 == triple._3;
         * assert triple.reversed()._3 == triple._1;
         * }</pre>
         *
         * @return a cached tuple containing {@code (_3, _2, _1)}
         */
        @Override
        public BooleanTuple3 reversed() {
            return BooleanTuple.of(_3, _2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * BooleanTuple.BooleanTuple3 triple = BooleanTuple.of(true, false, true);
         * triple.contains(true);    // returns true
         * triple.contains(false);   // returns true
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final boolean value) {
            return _1 == value || _2 == value || _3 == value;
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         * Use {@link #accept(Throwables.BooleanTriConsumer) accept} to pass all three elements in one call.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * BooleanTuple.BooleanTuple3 triple = BooleanTuple.of(true, false, true);
         * BooleanList seen = new BooleanList();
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
         * @see #accept(Throwables.BooleanTriConsumer)
         */
        @Override
        public <E extends Exception> void forEach(final Throwables.BooleanConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1);
            action.accept(_2);
            action.accept(_3);
        }

        /**
         * Invokes {@code action} once with {@code (_1, _2, _3)} as separate primitive arguments.
         * The inherited {@link #accept(Throwables.Consumer) accept} method passes the whole triple as one argument.
         * Use {@link #forEach(Throwables.BooleanConsumer) forEach} to visit each element separately.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * BooleanTuple.BooleanTuple3 triple = BooleanTuple.of(true, false, true);
         * StringBuilder text = new StringBuilder();
         * triple.accept((a, b, c) -> text.append(a).append(", ").append(b).append(", ").append(c));   // appends "true, false, true"
         * text.toString().equals("true, false, true");                                                // returns true
         * }</pre>
         *
         * @param <E> the type of exception the action may throw
         * @param action the non-null action that receives the three elements in tuple order
         * @throws IllegalArgumentException if {@code action} is {@code null}
         * @throws E if the action throws an exception
         * @see #accept(Throwables.Consumer)
         * @see #forEach(Throwables.BooleanConsumer)
         * @see #map(Throwables.BooleanTriFunction)
         * @see #filter(Throwables.BooleanTriPredicate)
         */
        public <E extends Exception> void accept(final Throwables.BooleanTriConsumer<E> action) throws IllegalArgumentException, E {
            N.checkArgNotNull(action, cs.action);

            action.accept(_1, _2, _3);
        }

        /**
         * Applies {@code mapper} once to {@code (_1, _2, _3)} as separate primitive arguments.
         * The inherited {@link #map(Throwables.Function) map} method passes the whole triple as one argument.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * BooleanTuple.BooleanTuple3 triple = BooleanTuple.of(true, false, true);
         * boolean parity = triple.map((a, b, c) -> a ^ b ^ c);
         * assert !parity;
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
         * @see #accept(Throwables.BooleanTriConsumer)
         * @see #filter(Throwables.BooleanTriPredicate)
         */
        @MayReturnNull
        public <U, E extends Exception> U map(final Throwables.BooleanTriFunction<? extends U, E> mapper) throws IllegalArgumentException, E {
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
         * BooleanTuple.BooleanTuple3 triple = BooleanTuple.of(true, false, true);
         * triple.filter((a, b, c) -> a && !b && c).isPresent();   // returns true
         * triple.filter((a, b, c) -> a && b && c).isEmpty();      // returns true
         * }</pre>
         *
         * @param <E> the type of exception the predicate may throw
         * @param predicate the non-null predicate that receives the three elements in tuple order
         * @return an {@link Optional} containing this tuple if the predicate returns {@code true},
         *         otherwise {@link Optional#empty()}
         * @throws IllegalArgumentException if {@code predicate} is {@code null}
         * @throws E if the predicate throws an exception
         * @see #filter(Throwables.Predicate)
         * @see #accept(Throwables.BooleanTriConsumer)
         * @see #map(Throwables.BooleanTriFunction)
         * @see #toOptional()
         */
        public <E extends Exception> Optional<BooleanTuple3> filter(final Throwables.BooleanTriPredicate<E> predicate) throws IllegalArgumentException, E {
            N.checkArgNotNull(predicate, cs.predicate);

            return predicate.test(_1, _2, _3) ? Optional.of(this) : Optional.empty();
        }

        /**
         * Returns a hash code based on the elements in tuple order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * BooleanTuple.BooleanTuple3 triple = BooleanTuple.of(true, false, true);
         * assert triple.hashCode() == java.util.Arrays.hashCode(triple.toArray());
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            return (_1 ? BASE_HASH_3 + HASH_DELTA_2 : BASE_HASH_3) + ((_2 ? HASH_DELTA_1 : 0) + (_3 ? HASH_DELTA_0 : 0));
        }

        /**
         * Tests whether {@code obj} is a {@code BooleanTuple3} with equal elements in the same order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * BooleanTuple.BooleanTuple3 triple = BooleanTuple.of(true, false, true);
         * var same = BooleanTuple.of(true, false, true);
         * triple.equals(same);                // returns true
         * triple.equals(BooleanTuple.of());   // returns false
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
            } else if (!(obj instanceof final BooleanTuple3 other)) {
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
         * BooleanTuple.of(true, false, true).toString();   // returns "(true, false, true)"
         * }</pre>
         *
         * @return the string representation of this tuple
         */
        @Override
        public String toString() {
            return TO_STRING_CACHE[(_1 ? 4 : 0) | (_2 ? 2 : 0) | (_3 ? 1 : 0)];
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public boolean[] toArray() {
            return new boolean[] { _1, _2, _3 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public BooleanList toList() {
            return BooleanList.of(new boolean[] { _1, _2, _3 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public Stream<Boolean> stream() {
            return boxedStream(_1, _2, _3);
        }

    }

    /**
     * An immutable tuple of four {@code boolean} values.
     *
     * <p>The public final fields {@link #_1} through {@link #_4} hold the values in argument order.
     * Use {@link #forEach(Throwables.BooleanConsumer) forEach} or {@link #stream()} to visit individual values.
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} operate on the whole tuple.</p>
     *
     * <pre>{@code
     * BooleanTuple.BooleanTuple4 tuple = BooleanTuple.of(true, false, true, false);
     * assert tuple._1 == true;
     * assert tuple.reversed()._1 == tuple._4;
     * }</pre>
     *
     * @see BooleanTuple#of(boolean, boolean, boolean, boolean)
     */
    public static final class BooleanTuple4 extends BooleanTuple<BooleanTuple4> {

        private static final BooleanTuple4[] CACHE = new BooleanTuple4[16];

        static {
            // The first component is the high bit, matching the factory and string table.
            for (int bits = 0; bits < CACHE.length; bits++) {
                CACHE[bits] = new BooleanTuple4((bits & 8) != 0, (bits & 4) != 0, (bits & 2) != 0, (bits & 1) != 0);
            }
        }

        private static final String[] TO_STRING_CACHE = { "(false, false, false, false)", "(false, false, false, true)", "(false, false, true, false)",
                "(false, false, true, true)", "(false, true, false, false)", "(false, true, false, true)", "(false, true, true, false)",
                "(false, true, true, true)", "(true, false, false, false)", "(true, false, false, true)", "(true, false, true, false)",
                "(true, false, true, true)", "(true, true, false, false)", "(true, true, false, true)", "(true, true, true, false)",
                "(true, true, true, true)" };

        /** The first {@code boolean} value in this tuple. */
        public final boolean _1;
        /** The second {@code boolean} value in this tuple. */
        public final boolean _2;
        /** The third {@code boolean} value in this tuple. */
        public final boolean _3;
        /** The fourth {@code boolean} value in this tuple. */
        public final boolean _4;

        /** Constructs a tuple with all elements set to {@code false}. */
        BooleanTuple4() {
            this(false, false, false, false);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code boolean} value
         * @param _2 the second {@code boolean} value
         * @param _3 the third {@code boolean} value
         * @param _4 the fourth {@code boolean} value
         */
        BooleanTuple4(final boolean _1, final boolean _2, final boolean _3, final boolean _4) {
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
         * BooleanTuple.of(true, false, true, false).arity();   // returns 4
         * }</pre>
         *
         * @return {@code 4}
         */
        @Override
        public int arity() {
            return 4;
        }

        /**
         * Returns a cached tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * BooleanTuple.BooleanTuple4 tuple = BooleanTuple.of(true, false, true, false);
         * assert tuple.reversed()._1 == tuple._4;
         * assert tuple.reversed()._4 == tuple._1;
         * }</pre>
         *
         * @return a cached tuple containing {@code (_4, _3, _2, _1)}
         */
        @Override
        public BooleanTuple4 reversed() {
            return BooleanTuple.of(_4, _3, _2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * BooleanTuple.BooleanTuple4 tuple = BooleanTuple.of(true, false, true, false);
         * tuple.contains(true);    // returns true
         * tuple.contains(false);   // returns true
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final boolean value) {
            return _1 == value || _2 == value || _3 == value || _4 == value;
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * BooleanTuple.BooleanTuple4 tuple = BooleanTuple.of(true, false, true, false);
         * BooleanList seen = new BooleanList();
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
        public <E extends Exception> void forEach(final Throwables.BooleanConsumer<E> action) throws IllegalArgumentException, E {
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
         * BooleanTuple.BooleanTuple4 tuple = BooleanTuple.of(true, false, true, false);
         * assert tuple.hashCode() == java.util.Arrays.hashCode(tuple.toArray());
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            return ((_1 ? BASE_HASH_4 + HASH_DELTA_3 : BASE_HASH_4) + (_2 ? HASH_DELTA_2 : 0)) + ((_3 ? HASH_DELTA_1 : 0) + (_4 ? HASH_DELTA_0 : 0));
        }

        /**
         * Tests whether {@code obj} is a {@code BooleanTuple4} with equal elements in the same order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * BooleanTuple.BooleanTuple4 tuple = BooleanTuple.of(true, false, true, false);
         * var same = BooleanTuple.of(true, false, true, false);
         * tuple.equals(same);                // returns true
         * tuple.equals(BooleanTuple.of());   // returns false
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
            } else if (!(obj instanceof final BooleanTuple4 other)) {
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
         * BooleanTuple.of(true, false, true, false).toString();   // returns "(true, false, true, false)"
         * }</pre>
         *
         * @return the string representation of this tuple
         */
        @Override
        public String toString() {
            return TO_STRING_CACHE[(_1 ? 8 : 0) | (_2 ? 4 : 0) | (_3 ? 2 : 0) | (_4 ? 1 : 0)];
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public boolean[] toArray() {
            return new boolean[] { _1, _2, _3, _4 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public BooleanList toList() {
            return BooleanList.of(new boolean[] { _1, _2, _3, _4 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public Stream<Boolean> stream() {
            return boxedStream(_1, _2, _3, _4);
        }

    }

    /**
     * An immutable tuple of five {@code boolean} values.
     *
     * <p>The public final fields {@link #_1} through {@link #_5} hold the values in argument order.
     * Use {@link #forEach(Throwables.BooleanConsumer) forEach} or {@link #stream()} to visit individual values.
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} operate on the whole tuple.</p>
     *
     * <pre>{@code
     * BooleanTuple.BooleanTuple5 tuple = BooleanTuple.of(true, false, true, true, false);
     * assert tuple._1 == true;
     * assert tuple.reversed()._1 == tuple._5;
     * }</pre>
     *
     * @see BooleanTuple#of(boolean, boolean, boolean, boolean, boolean)
     */
    public static final class BooleanTuple5 extends BooleanTuple<BooleanTuple5> {

        private static final class ToStringCache {
            static final String[] CACHE = new String[32];

            static {
                for (int bits = 0; bits < CACHE.length; bits++) {
                    CACHE[bits] = "(" + ((bits & 16) != 0) + ", " + ((bits & 8) != 0) + ", " + ((bits & 4) != 0) + ", " + ((bits & 2) != 0) + ", "
                            + ((bits & 1) != 0) + ")";
                }
            }
        }

        /** The first {@code boolean} value in this tuple. */
        public final boolean _1;
        /** The second {@code boolean} value in this tuple. */
        public final boolean _2;
        /** The third {@code boolean} value in this tuple. */
        public final boolean _3;
        /** The fourth {@code boolean} value in this tuple. */
        public final boolean _4;
        /** The fifth {@code boolean} value in this tuple. */
        public final boolean _5;

        /** Constructs a tuple with all elements set to {@code false}. */
        BooleanTuple5() {
            this(false, false, false, false, false);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code boolean} value
         * @param _2 the second {@code boolean} value
         * @param _3 the third {@code boolean} value
         * @param _4 the fourth {@code boolean} value
         * @param _5 the fifth {@code boolean} value
         */
        BooleanTuple5(final boolean _1, final boolean _2, final boolean _3, final boolean _4, final boolean _5) {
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
         * BooleanTuple.of(true, false, true, false, true).arity();   // returns 5
         * }</pre>
         *
         * @return {@code 5}
         */
        @Override
        public int arity() {
            return 5;
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * BooleanTuple.BooleanTuple5 tuple = BooleanTuple.of(true, false, true, true, false);
         * assert tuple.reversed()._1 == tuple._5;
         * assert tuple.reversed()._5 == tuple._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_5, _4, _3, _2, _1)}
         */
        @Override
        public BooleanTuple5 reversed() {
            return new BooleanTuple5(_5, _4, _3, _2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * BooleanTuple.BooleanTuple5 tuple = BooleanTuple.of(true, false, true, false, true);
         * tuple.contains(true);    // returns true
         * tuple.contains(false);   // returns true
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final boolean value) {
            return _1 == value || _2 == value || _3 == value || _4 == value || _5 == value;
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * BooleanTuple.BooleanTuple5 tuple = BooleanTuple.of(true, false, true, false, true);
         * BooleanList seen = new BooleanList();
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
        public <E extends Exception> void forEach(final Throwables.BooleanConsumer<E> action) throws IllegalArgumentException, E {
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
         * BooleanTuple.BooleanTuple5 tuple = BooleanTuple.of(true, false, true, false, true);
         * assert tuple.hashCode() == java.util.Arrays.hashCode(tuple.toArray());
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            return (((_1 ? BASE_HASH_5 + HASH_DELTA_4 : BASE_HASH_5) + (_2 ? HASH_DELTA_3 : 0)) + ((_3 ? HASH_DELTA_2 : 0) + (_4 ? HASH_DELTA_1 : 0)))
                    + (_5 ? HASH_DELTA_0 : 0);
        }

        /**
         * Tests whether {@code obj} is a {@code BooleanTuple5} with equal elements in the same order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * BooleanTuple.BooleanTuple5 tuple = BooleanTuple.of(true, false, true, false, true);
         * var copy = BooleanTuple.of(true, false, true, false, true);
         * tuple.equals(copy);                // returns true
         * tuple.equals(BooleanTuple.of());   // returns false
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
            } else if (!(obj instanceof final BooleanTuple5 other)) {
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
         * BooleanTuple.of(true, false, true, false, true).toString();   // returns "(true, false, true, false, true)"
         * }</pre>
         *
         * @return the string representation of this tuple
         */
        @Override
        public String toString() {
            return ToStringCache.CACHE[(_1 ? 16 : 0) | (_2 ? 8 : 0) | (_3 ? 4 : 0) | (_4 ? 2 : 0) | (_5 ? 1 : 0)];
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public boolean[] toArray() {
            return new boolean[] { _1, _2, _3, _4, _5 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public BooleanList toList() {
            return BooleanList.of(new boolean[] { _1, _2, _3, _4, _5 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public Stream<Boolean> stream() {
            return boxedStream(_1, _2, _3, _4, _5);
        }

    }

    /**
     * An immutable tuple of six {@code boolean} values.
     *
     * <p>The public final fields {@link #_1} through {@link #_6} hold the values in argument order.
     * Use {@link #forEach(Throwables.BooleanConsumer) forEach} or {@link #stream()} to visit individual values.
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} operate on the whole tuple.</p>
     *
     * <pre>{@code
     * BooleanTuple.BooleanTuple6 tuple = BooleanTuple.of(true, false, true, false, true, false);
     * assert tuple._1 == true;
     * assert tuple.reversed()._1 == tuple._6;
     * }</pre>
     *
     * @see BooleanTuple#of(boolean, boolean, boolean, boolean, boolean, boolean)
     */
    public static final class BooleanTuple6 extends BooleanTuple<BooleanTuple6> {

        private static final class ToStringCache {
            static final String[] CACHE = new String[64];

            static {
                for (int bits = 0; bits < CACHE.length; bits++) {
                    CACHE[bits] = "(" + ((bits & 32) != 0) + ", " + ((bits & 16) != 0) + ", " + ((bits & 8) != 0) + ", " + ((bits & 4) != 0) + ", "
                            + ((bits & 2) != 0) + ", " + ((bits & 1) != 0) + ")";
                }
            }
        }

        /** The first {@code boolean} value in this tuple. */
        public final boolean _1;
        /** The second {@code boolean} value in this tuple. */
        public final boolean _2;
        /** The third {@code boolean} value in this tuple. */
        public final boolean _3;
        /** The fourth {@code boolean} value in this tuple. */
        public final boolean _4;
        /** The fifth {@code boolean} value in this tuple. */
        public final boolean _5;
        /** The sixth {@code boolean} value in this tuple. */
        public final boolean _6;

        /** Constructs a tuple with all elements set to {@code false}. */
        BooleanTuple6() {
            this(false, false, false, false, false, false);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code boolean} value
         * @param _2 the second {@code boolean} value
         * @param _3 the third {@code boolean} value
         * @param _4 the fourth {@code boolean} value
         * @param _5 the fifth {@code boolean} value
         * @param _6 the sixth {@code boolean} value
         */
        BooleanTuple6(final boolean _1, final boolean _2, final boolean _3, final boolean _4, final boolean _5, final boolean _6) {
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
         * BooleanTuple.of(true, false, true, false, true, false).arity();   // returns 6
         * }</pre>
         *
         * @return {@code 6}
         */
        @Override
        public int arity() {
            return 6;
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * BooleanTuple.BooleanTuple6 tuple = BooleanTuple.of(true, false, true, false, true, false);
         * assert tuple.reversed()._1 == tuple._6;
         * assert tuple.reversed()._6 == tuple._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_6, _5, _4, _3, _2, _1)}
         */
        @Override
        public BooleanTuple6 reversed() {
            return new BooleanTuple6(_6, _5, _4, _3, _2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * BooleanTuple.BooleanTuple6 tuple = BooleanTuple.of(true, false, true, false, true, false);
         * tuple.contains(true);    // returns true
         * tuple.contains(false);   // returns true
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final boolean value) {
            return _1 == value || _2 == value || _3 == value || _4 == value || _5 == value || _6 == value;
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * BooleanTuple.BooleanTuple6 tuple = BooleanTuple.of(true, false, true, false, true, false);
         * BooleanList seen = new BooleanList();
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
        public <E extends Exception> void forEach(final Throwables.BooleanConsumer<E> action) throws IllegalArgumentException, E {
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
         * BooleanTuple.BooleanTuple6 tuple = BooleanTuple.of(true, false, true, false, true, false);
         * assert tuple.hashCode() == java.util.Arrays.hashCode(tuple.toArray());
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            return (((_1 ? BASE_HASH_6 + HASH_DELTA_5 : BASE_HASH_6) + (_2 ? HASH_DELTA_4 : 0)) + ((_3 ? HASH_DELTA_3 : 0) + (_4 ? HASH_DELTA_2 : 0)))
                    + ((_5 ? HASH_DELTA_1 : 0) + (_6 ? HASH_DELTA_0 : 0));
        }

        /**
         * Tests whether {@code obj} is a {@code BooleanTuple6} with equal elements in the same order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * BooleanTuple.BooleanTuple6 tuple = BooleanTuple.of(true, false, true, false, true, false);
         * var copy = BooleanTuple.of(true, false, true, false, true, false);
         * tuple.equals(copy);                // returns true
         * tuple.equals(BooleanTuple.of());   // returns false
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
            } else if (!(obj instanceof final BooleanTuple6 other)) {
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
         * var tuple = BooleanTuple.of(true, false, true, false, true, false);
         * tuple.toString();   // returns "(true, false, true, false, true, false)"
         * }</pre>
         *
         * @return the string representation of this tuple
         */
        @Override
        public String toString() {
            return ToStringCache.CACHE[(_1 ? 32 : 0) | (_2 ? 16 : 0) | (_3 ? 8 : 0) | (_4 ? 4 : 0) | (_5 ? 2 : 0) | (_6 ? 1 : 0)];
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public boolean[] toArray() {
            return new boolean[] { _1, _2, _3, _4, _5, _6 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public BooleanList toList() {
            return BooleanList.of(new boolean[] { _1, _2, _3, _4, _5, _6 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public Stream<Boolean> stream() {
            return boxedStream(_1, _2, _3, _4, _5, _6);
        }

    }

    /**
     * An immutable tuple of seven {@code boolean} values.
     *
     * <p>The public final fields {@link #_1} through {@link #_7} hold the values in argument order.
     * Use {@link #forEach(Throwables.BooleanConsumer) forEach} or {@link #stream()} to visit individual values.
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} operate on the whole tuple.</p>
     *
     * <pre>{@code
     * BooleanTuple.BooleanTuple7 tuple = BooleanTuple.of(true, false, true, false, true, true, false);
     * assert tuple._1 == true;
     * assert tuple.reversed()._1 == tuple._7;
     * }</pre>
     *
     * @see BooleanTuple#of(boolean, boolean, boolean, boolean, boolean, boolean, boolean)
     */
    public static final class BooleanTuple7 extends BooleanTuple<BooleanTuple7> {

        /** The first {@code boolean} value in this tuple. */
        public final boolean _1;
        /** The second {@code boolean} value in this tuple. */
        public final boolean _2;
        /** The third {@code boolean} value in this tuple. */
        public final boolean _3;
        /** The fourth {@code boolean} value in this tuple. */
        public final boolean _4;
        /** The fifth {@code boolean} value in this tuple. */
        public final boolean _5;
        /** The sixth {@code boolean} value in this tuple. */
        public final boolean _6;
        /** The seventh {@code boolean} value in this tuple. */
        public final boolean _7;

        /** Constructs a tuple with all elements set to {@code false}. */
        BooleanTuple7() {
            this(false, false, false, false, false, false, false);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code boolean} value
         * @param _2 the second {@code boolean} value
         * @param _3 the third {@code boolean} value
         * @param _4 the fourth {@code boolean} value
         * @param _5 the fifth {@code boolean} value
         * @param _6 the sixth {@code boolean} value
         * @param _7 the seventh {@code boolean} value
         */
        BooleanTuple7(final boolean _1, final boolean _2, final boolean _3, final boolean _4, final boolean _5, final boolean _6, final boolean _7) {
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
         * BooleanTuple.of(true, false, true, false, true, false, true).arity();   // returns 7
         * }</pre>
         *
         * @return {@code 7}
         */
        @Override
        public int arity() {
            return 7;
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * BooleanTuple.BooleanTuple7 tuple = BooleanTuple.of(true, false, true, false, true, true, false);
         * assert tuple.reversed()._1 == tuple._7;
         * assert tuple.reversed()._7 == tuple._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_7, _6, _5, _4, _3, _2, _1)}
         */
        @Override
        public BooleanTuple7 reversed() {
            return new BooleanTuple7(_7, _6, _5, _4, _3, _2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * BooleanTuple.BooleanTuple7 tuple = BooleanTuple.of(true, false, true, false, true, false, true);
         * tuple.contains(true);    // returns true
         * tuple.contains(false);   // returns true
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final boolean value) {
            return _1 == value || _2 == value || _3 == value || _4 == value || _5 == value || _6 == value || _7 == value;
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * BooleanTuple.BooleanTuple7 tuple = BooleanTuple.of(true, false, true, false, true, false, true);
         * BooleanList seen = new BooleanList();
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
        public <E extends Exception> void forEach(final Throwables.BooleanConsumer<E> action) throws IllegalArgumentException, E {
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
         * BooleanTuple.BooleanTuple7 tuple = BooleanTuple.of(true, false, true, false, true, false, true);
         * assert tuple.hashCode() == java.util.Arrays.hashCode(tuple.toArray());
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            return (((_1 ? BASE_HASH_7 + HASH_DELTA_6 : BASE_HASH_7) + (_2 ? HASH_DELTA_5 : 0)) + ((_3 ? HASH_DELTA_4 : 0) + (_4 ? HASH_DELTA_3 : 0)))
                    + (((_5 ? HASH_DELTA_2 : 0) + (_6 ? HASH_DELTA_1 : 0)) + (_7 ? HASH_DELTA_0 : 0));
        }

        /**
         * Tests whether {@code obj} is a {@code BooleanTuple7} with equal elements in the same order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * BooleanTuple.BooleanTuple7 tuple = BooleanTuple.of(true, false, true, false, true, false, true);
         * var copy = BooleanTuple.of(true, false, true, false, true, false, true);
         * tuple.equals(copy);                // returns true
         * tuple.equals(BooleanTuple.of());   // returns false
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
            } else if (!(obj instanceof final BooleanTuple7 other)) {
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
         * var tuple = BooleanTuple.of(true, false, true, false, true, false, true);
         * tuple.toString();   // returns "(true, false, true, false, true, false, true)"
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
        public boolean[] toArray() {
            return new boolean[] { _1, _2, _3, _4, _5, _6, _7 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public BooleanList toList() {
            return BooleanList.of(new boolean[] { _1, _2, _3, _4, _5, _6, _7 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public Stream<Boolean> stream() {
            return boxedStream(_1, _2, _3, _4, _5, _6, _7);
        }

    }

    /**
     * An immutable tuple of eight {@code boolean} values.
     *
     * <p>The public final fields {@link #_1} through {@link #_8} hold the values in argument order.
     * Use {@link #forEach(Throwables.BooleanConsumer) forEach} or {@link #stream()} to visit individual values.
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} operate on the whole tuple.</p>
     *
     * <pre>{@code
     * BooleanTuple.BooleanTuple8 tuple = BooleanTuple.of(true, false, true, false, true, false, true, false);
     * assert tuple._1 == true;
     * assert tuple.reversed()._1 == tuple._8;
     * }</pre>
     *
     * @see BooleanTuple#of(boolean, boolean, boolean, boolean, boolean, boolean, boolean, boolean)
     * @deprecated Prefer a record or class with named components for eight {@code boolean} values.
     */
    @Deprecated
    public static final class BooleanTuple8 extends BooleanTuple<BooleanTuple8> {

        /** The first {@code boolean} value in this tuple. */
        public final boolean _1;
        /** The second {@code boolean} value in this tuple. */
        public final boolean _2;
        /** The third {@code boolean} value in this tuple. */
        public final boolean _3;
        /** The fourth {@code boolean} value in this tuple. */
        public final boolean _4;
        /** The fifth {@code boolean} value in this tuple. */
        public final boolean _5;
        /** The sixth {@code boolean} value in this tuple. */
        public final boolean _6;
        /** The seventh {@code boolean} value in this tuple. */
        public final boolean _7;
        /** The eighth {@code boolean} value in this tuple. */
        public final boolean _8;

        /** Constructs a tuple with all elements set to {@code false}. */
        BooleanTuple8() {
            this(false, false, false, false, false, false, false, false);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code boolean} value
         * @param _2 the second {@code boolean} value
         * @param _3 the third {@code boolean} value
         * @param _4 the fourth {@code boolean} value
         * @param _5 the fifth {@code boolean} value
         * @param _6 the sixth {@code boolean} value
         * @param _7 the seventh {@code boolean} value
         * @param _8 the eighth {@code boolean} value
         */
        BooleanTuple8(final boolean _1, final boolean _2, final boolean _3, final boolean _4, final boolean _5, final boolean _6, final boolean _7,
                final boolean _8) {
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
         * BooleanTuple.of(true, false, true, false, true, false, true, false).arity();   // returns 8
         * }</pre>
         *
         * @return {@code 8}
         */
        @Override
        public int arity() {
            return 8;
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * BooleanTuple.BooleanTuple8 tuple = BooleanTuple.of(true, false, true, false, true, false, true, false);
         * assert tuple.reversed()._1 == tuple._8;
         * assert tuple.reversed()._8 == tuple._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_8, _7, _6, _5, _4, _3, _2, _1)}
         */
        @Override
        public BooleanTuple8 reversed() {
            return new BooleanTuple8(_8, _7, _6, _5, _4, _3, _2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * BooleanTuple.BooleanTuple8 tuple = BooleanTuple.of(true, false, true, false, true, false, true, false);
         * tuple.contains(true);    // returns true
         * tuple.contains(false);   // returns true
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final boolean value) {
            return _1 == value || _2 == value || _3 == value || _4 == value || _5 == value || _6 == value || _7 == value || _8 == value;
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * BooleanTuple.BooleanTuple8 tuple = BooleanTuple.of(true, false, true, false, true, false, true, false);
         * BooleanList seen = new BooleanList();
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
        public <E extends Exception> void forEach(final Throwables.BooleanConsumer<E> action) throws IllegalArgumentException, E {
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
         * BooleanTuple.BooleanTuple8 tuple = BooleanTuple.of(true, false, true, false, true, false, true, false);
         * assert tuple.hashCode() == java.util.Arrays.hashCode(tuple.toArray());
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            return (((_1 ? BASE_HASH_8 + HASH_DELTA_7 : BASE_HASH_8) + (_2 ? HASH_DELTA_6 : 0)) + ((_3 ? HASH_DELTA_5 : 0) + (_4 ? HASH_DELTA_4 : 0)))
                    + (((_5 ? HASH_DELTA_3 : 0) + (_6 ? HASH_DELTA_2 : 0)) + ((_7 ? HASH_DELTA_1 : 0) + (_8 ? HASH_DELTA_0 : 0)));
        }

        /**
         * Tests whether {@code obj} is a {@code BooleanTuple8} with equal elements in the same order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * BooleanTuple.BooleanTuple8 tuple = BooleanTuple.of(true, false, true, false, true, false, true, false);
         * var copy = BooleanTuple.of(true, false, true, false, true, false, true, false);
         * tuple.equals(copy);                // returns true
         * tuple.equals(BooleanTuple.of());   // returns false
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
            } else if (!(obj instanceof final BooleanTuple8 other)) {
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
         * var tuple = BooleanTuple.of(true, false, true, false, true, false, true, false);
         * tuple.toString();   // returns "(true, false, true, false, true, false, true, false)"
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
        public boolean[] toArray() {
            return new boolean[] { _1, _2, _3, _4, _5, _6, _7, _8 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public BooleanList toList() {
            return BooleanList.of(new boolean[] { _1, _2, _3, _4, _5, _6, _7, _8 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public Stream<Boolean> stream() {
            return boxedStream(_1, _2, _3, _4, _5, _6, _7, _8);
        }

    }

    /**
     * An immutable tuple of nine {@code boolean} values.
     *
     * <p>The public final fields {@link #_1} through {@link #_9} hold the values in argument order.
     * Use {@link #forEach(Throwables.BooleanConsumer) forEach} or {@link #stream()} to visit individual values.
     * {@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
     * {@link #filter(Throwables.Predicate) filter} operate on the whole tuple.</p>
     *
     * <pre>{@code
     * BooleanTuple.BooleanTuple9 tuple = BooleanTuple.of(true, false, true, false, true, false, true, true, false);
     * assert tuple._1 == true;
     * assert tuple.reversed()._1 == tuple._9;
     * }</pre>
     *
     * @see BooleanTuple#of(boolean, boolean, boolean, boolean, boolean, boolean, boolean, boolean, boolean)
     * @deprecated Prefer a record or class with named components for nine {@code boolean} values.
     */
    @Deprecated
    public static final class BooleanTuple9 extends BooleanTuple<BooleanTuple9> {

        /** The first {@code boolean} value in this tuple. */
        public final boolean _1;
        /** The second {@code boolean} value in this tuple. */
        public final boolean _2;
        /** The third {@code boolean} value in this tuple. */
        public final boolean _3;
        /** The fourth {@code boolean} value in this tuple. */
        public final boolean _4;
        /** The fifth {@code boolean} value in this tuple. */
        public final boolean _5;
        /** The sixth {@code boolean} value in this tuple. */
        public final boolean _6;
        /** The seventh {@code boolean} value in this tuple. */
        public final boolean _7;
        /** The eighth {@code boolean} value in this tuple. */
        public final boolean _8;
        /** The ninth {@code boolean} value in this tuple. */
        public final boolean _9;

        /** Constructs a tuple with all elements set to {@code false}. */
        BooleanTuple9() {
            this(false, false, false, false, false, false, false, false, false);
        }

        /**
         * Constructs a tuple with the specified values in argument order.
         *
         * @param _1 the first {@code boolean} value
         * @param _2 the second {@code boolean} value
         * @param _3 the third {@code boolean} value
         * @param _4 the fourth {@code boolean} value
         * @param _5 the fifth {@code boolean} value
         * @param _6 the sixth {@code boolean} value
         * @param _7 the seventh {@code boolean} value
         * @param _8 the eighth {@code boolean} value
         * @param _9 the ninth {@code boolean} value
         */
        BooleanTuple9(final boolean _1, final boolean _2, final boolean _3, final boolean _4, final boolean _5, final boolean _6, final boolean _7,
                final boolean _8, final boolean _9) {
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
         * BooleanTuple.of(true, false, true, false, true, false, true, false, true).arity();   // returns 9
         * }</pre>
         *
         * @return {@code 9}
         */
        @Override
        public int arity() {
            return 9;
        }

        /**
         * Returns a new tuple with the elements in reverse order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * BooleanTuple.BooleanTuple9 tuple = BooleanTuple.of(true, false, true, false, true, false, true, true, false);
         * assert tuple.reversed()._1 == tuple._9;
         * assert tuple.reversed()._9 == tuple._1;
         * }</pre>
         *
         * @return a new tuple containing {@code (_9, _8, _7, _6, _5, _4, _3, _2, _1)}
         */
        @Override
        public BooleanTuple9 reversed() {
            return new BooleanTuple9(_9, _8, _7, _6, _5, _4, _3, _2, _1);
        }

        /**
         * Tests whether any element equals {@code value}.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * BooleanTuple.BooleanTuple9 tuple = BooleanTuple.of(true, false, true, false, true, false, true, false, true);
         * tuple.contains(true);    // returns true
         * tuple.contains(false);   // returns true
         * }</pre>
         *
         * @param value the value to search for
         * @return {@code true} if an element equals {@code value}, otherwise {@code false}
         */
        @Override
        public boolean contains(final boolean value) {
            return _1 == value || _2 == value || _3 == value || _4 == value || _5 == value || _6 == value || _7 == value || _8 == value || _9 == value;
        }

        /**
         * Invokes {@code action} once per element in tuple order, passing the primitive value directly.
         * If the action throws, the exception propagates immediately and iteration stops.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * BooleanTuple.BooleanTuple9 tuple = BooleanTuple.of(true, false, true, false, true, false, true, false, true);
         * BooleanList seen = new BooleanList();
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
        public <E extends Exception> void forEach(final Throwables.BooleanConsumer<E> action) throws IllegalArgumentException, E {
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
         * BooleanTuple.BooleanTuple9 tuple = BooleanTuple.of(true, false, true, false, true, false, true, false, true);
         * assert tuple.hashCode() == java.util.Arrays.hashCode(tuple.toArray());
         * }</pre>
         *
         * @return a hash code consistent with {@link #equals(Object)}
         * @see #equals(Object)
         */
        @Override
        public int hashCode() {
            return ((((_1 ? BASE_HASH_9 + HASH_DELTA_8 : BASE_HASH_9) + (_2 ? HASH_DELTA_7 : 0)) + ((_3 ? HASH_DELTA_6 : 0) + (_4 ? HASH_DELTA_5 : 0)))
                    + (((_5 ? HASH_DELTA_4 : 0) + (_6 ? HASH_DELTA_3 : 0)) + ((_7 ? HASH_DELTA_2 : 0) + (_8 ? HASH_DELTA_1 : 0)))) + (_9 ? HASH_DELTA_0 : 0);
        }

        /**
         * Tests whether {@code obj} is a {@code BooleanTuple9} with equal elements in the same order.
         *
         * <p><b>Usage Examples:</b></p>
         * <pre>{@code
         * BooleanTuple.BooleanTuple9 tuple = BooleanTuple.of(true, false, true, false, true, false, true, false, true);
         * var copy = BooleanTuple.of(true, false, true, false, true, false, true, false, true);
         * tuple.equals(copy);                // returns true
         * tuple.equals(BooleanTuple.of());   // returns false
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
            } else if (!(obj instanceof final BooleanTuple9 other)) {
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
         * var tuple = BooleanTuple.of(true, false, true, false, true, false, true, false, true);
         * tuple.toString();   // returns "(true, false, true, false, true, false, true, false, true)"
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
        public boolean[] toArray() {
            return new boolean[] { _1, _2, _3, _4, _5, _6, _7, _8, _9 };
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public BooleanList toList() {
            return BooleanList.of(new boolean[] { _1, _2, _3, _4, _5, _6, _7, _8, _9 });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public Stream<Boolean> stream() {
            return boxedStream(_1, _2, _3, _4, _5, _6, _7, _8, _9);
        }

    }

}
