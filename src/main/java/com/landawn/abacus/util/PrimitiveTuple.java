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
import com.landawn.abacus.util.u.Optional;

/**
 * The sealed base class for immutable tuples of primitive values.
 *
 * <p>Each primitive family has a nested class for every {@link #arity() arity} from zero
 * through nine. Use a factory such as {@link IntTuple#of(int, int) IntTuple.of(1, 2)}.
 * Nonempty tuples expose their elements as public final fields such as
 * {@link IntTuple.IntTuple2#_1 _1} and {@link IntTuple.IntTuple2#_2 _2}.</p>
 *
 * <p>The array factories named {@code from} are deprecated. Prefer {@code of(...)} when
 * the number of elements is known. In every family, {@code from} treats a {@code null}
 * array as empty and rejects arrays of more than nine elements.
 * The eight- and nine-element types and their factories
 * are also deprecated in favor of records or classes with named components.</p>
 *
 * <p>Use {@code PrimitiveTuple<?>} to work with tuples from different families.
 * {@link #reversed()} preserves the primitive type and arity. Empty and single-element
 * tuples return themselves.</p>
 *
 * <pre>{@code
 * PrimitiveTuple<?> tuple = IntTuple.of(1, 2);
 * assert tuple.arity() == 2;
 * assert tuple.reversed().equals(IntTuple.of(2, 1));
 * assert !tuple.equals(LongTuple.of(1L, 2L));
 * }</pre>
 *
 * <h2>Working with callbacks</h2>
 * <p>{@link #accept(Throwables.Consumer) accept}, {@link #map(Throwables.Function) map}, and
 * {@link #filter(Throwables.Predicate) filter} pass the tuple to the callback exactly once,
 * even when the tuple is empty. Pairs and triples also provide overloads that pass the
 * primitive values as separate arguments. Each family's {@code forEach} visits the individual
 * values in order and makes no calls for an empty tuple.</p>
 *
 * <pre>{@code
 * IntTuple.IntTuple2 pair = IntTuple.of(3, 5);
 * int total = pair.map(t -> t.sum());
 * int difference = pair.map((a, b) -> b - a);
 * assert total == 8 && difference == 2;
 * assert IntTuple.of().toOptional().isPresent();
 * }</pre>
 *
 * <h2>Equality and string representation</h2>
 * <p>Tuples are equal when they have the same primitive type, arity, and values in the same order.
 * For example, the empty {@link IntTuple} and the empty {@link LongTuple} are distinct values.
 * Floating-point tuples distinguish signed zeros and treat all NaNs as equal.
 * {@code toString()} formats tuples as {@code "()"} when empty and {@code "(e1, e2, ...)"} otherwise.</p>
 *
 * @param <TP> the concrete tuple type returned by {@link #reversed()}, wrapped by {@link #filter(Throwables.Predicate)}
 *        and {@link #toOptional()}, and passed to whole-tuple callbacks
 * @see BooleanTuple
 * @see ByteTuple
 * @see CharTuple
 * @see ShortTuple
 * @see IntTuple
 * @see LongTuple
 * @see FloatTuple
 * @see DoubleTuple
 */
@com.landawn.abacus.annotation.Immutable
public abstract sealed class PrimitiveTuple<TP extends PrimitiveTuple<TP>> implements Immutable
        permits BooleanTuple, ByteTuple, CharTuple, DoubleTuple, FloatTuple, IntTuple, LongTuple, ShortTuple {

    // The no-argument constructors XxxTuple1() through XxxTuple9() of the concrete tuples look unused
    // but must stay: KryoParser needs one to create a tuple before setting its fields, and
    // N.newInstance(Class) uses it too.

    // Package-private marker implemented by the eight empty tuple classes (XxxTuple0) so isEmpty()
    // resolves via a single type check instead of a megamorphic virtual call to arity().
    interface EmptyTuple {
    }

    /**
     * Initializes the base class of a primitive tuple family.
     */
    PrimitiveTuple() {
    }

    static IllegalArgumentException tooManyElements(final int length) {
        return new IllegalArgumentException("Too many elements (" + length + "). Maximum: 9");
    }

    /**
     * Returns the number of elements in this tuple. Each concrete tuple type has a fixed arity.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * IntTuple.of().arity();       // returns 0
     * IntTuple.of(1, 2).arity();   // returns 2
     * }</pre>
     *
     * @return the number of elements, from zero to nine
     * @see #isEmpty()
     */
    public abstract int arity();

    /**
     * Returns {@code true} if this tuple contains no elements ({@link #arity()} is zero).
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * IntTuple.of().isEmpty();       // returns true
     * IntTuple.of(1, 2).isEmpty();   // returns false
     * }</pre>
     *
     * @return {@code true} if this tuple has arity zero, otherwise {@code false}
     * @see #arity()
     */
    public boolean isEmpty() {
        // Widen to Object so Eclipse JDT does not reject instanceof across the two-level sealed hierarchy.
        final Object self = this;
        return self instanceof EmptyTuple;
    }

    /**
     * Returns a tuple of the same primitive type and arity with the elements in reverse order.
     * Empty and single-element tuples return themselves. For larger tuples, the result may
     * be a cached or newly created instance.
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
    public abstract TP reversed();

    /**
     * Returns this tuple as its self type. The cast is safe because the sealed tuple hierarchy binds
     * {@code TP} to the concrete arity-specific subtype.
     *
     * @return this tuple as {@code TP}
     */
    @SuppressWarnings("unchecked")
    private TP self() {
        return (TP) this;
    }

    /**
     * Invokes {@code action} once with this tuple, even when the tuple is empty.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * IntTuple.IntTuple2 pair = IntTuple.of(10, 20);
     * int[] sum = {0};
     * pair.accept(t -> sum[0] = t._1 + t._2);   // sets sum[0] to 30
     * assert sum[0] == 30;
     * }</pre>
     *
     * @param <E> the type of exception the action may throw
     * @param action the non-null action that receives this tuple
     * @throws IllegalArgumentException if {@code action} is {@code null}
     * @throws E if the action throws an exception
     * @see #map(Throwables.Function)
     * @see #filter(Throwables.Predicate)
     */
    public <E extends Exception> void accept(final Throwables.Consumer<? super TP, E> action) throws IllegalArgumentException, E {
        CommonUtil.checkArgNotNull(action, cs.action);

        action.accept(self());
    }

    /**
     * Applies {@code mapper} once to this tuple and returns the result, even when the tuple is empty.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * IntTuple.IntTuple2 pair = IntTuple.of(10, 20);
     * String text = pair.map(t -> t._1 + ":" + t._2);
     * text.equals("10:20");   // returns true
     * pair.map(t -> null);    // returns null
     * }</pre>
     *
     * @param <U> the result type
     * @param <E> the type of exception the mapping function may throw
     * @param mapper the non-null mapping function that receives this tuple
     * @return the result of the mapping function, which may be {@code null}
     * @throws IllegalArgumentException if {@code mapper} is {@code null}
     * @throws E if the mapping function throws an exception
     * @see #accept(Throwables.Consumer)
     * @see #filter(Throwables.Predicate)
     */
    @MayReturnNull
    public <U, E extends Exception> U map(final Throwables.Function<? super TP, ? extends U, E> mapper) throws IllegalArgumentException, E {
        CommonUtil.checkArgNotNull(mapper, cs.mapper);

        return mapper.apply(self());
    }

    /**
     * Returns an {@link Optional} containing this tuple if it matches {@code predicate}.
     * The predicate runs once, even for an empty tuple.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * IntTuple.IntTuple2 pair = IntTuple.of(10, 20);
     * pair.filter(t -> t.sum() > 15).isPresent();           // returns true
     * pair.filter(t -> t.sum() > 50).isEmpty();             // returns true
     * IntTuple.of().filter(t -> t.isEmpty()).isPresent();   // returns true
     * }</pre>
     *
     * @param <E> the type of exception the predicate may throw
     * @param predicate the non-null predicate that receives this tuple
     * @return an {@link Optional} containing this tuple if the predicate returns {@code true},
     *         otherwise {@link Optional#empty()}
     * @throws IllegalArgumentException if {@code predicate} is {@code null}
     * @throws E if the predicate throws an exception
     * @see #accept(Throwables.Consumer)
     * @see #map(Throwables.Function)
     * @see #toOptional()
     */
    public <E extends Exception> Optional<TP> filter(final Throwables.Predicate<? super TP, E> predicate) throws IllegalArgumentException, E {
        CommonUtil.checkArgNotNull(predicate, cs.predicate);

        final TP tuple = self();

        return predicate.test(tuple) ? Optional.of(tuple) : Optional.empty();
    }

    /**
     * Returns a present {@link Optional} containing this tuple, even when the tuple is empty.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * IntTuple.IntTuple2 pair = IntTuple.of(10, 20);
     * assert pair.toOptional().get() == pair;
     * IntTuple.of().toOptional().isPresent();   // returns true
     * }</pre>
     *
     * @return an {@link Optional} containing this tuple
     * @see #filter(Throwables.Predicate)
     */
    public Optional<TP> toOptional() {
        return Optional.of(self());
    }
}
