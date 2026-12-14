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
 * the number of elements is known. The eight- and nine-element types and their factories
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

    PrimitiveTuple() {
    }

    /**
     * Returns the fixed number of elements stored by this tuple type.
     *
     * @return the number of elements in this tuple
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
     * @return {@code true} if this tuple has arity zero; {@code false} otherwise
     * @see #arity()
     */
    public boolean isEmpty() {
        return arity() == 0;
    }

    /**
     * Returns a tuple of the same primitive type and arity in reverse element order.
     * Empty and single-element tuples return themselves. Larger tuples return a tuple with elements
     * in reverse order, which may be a cached or newly created instance; callers must not rely on
     * reference identity.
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
     * Passes this tuple to the given action.
     * The action is invoked exactly once, including when this tuple has arity zero.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * IntTuple.IntTuple2 pair = IntTuple.of(10, 20);
     * int[] sum = {0};
     * pair.accept(t -> sum[0] = t._1 + t._2);   // sum[0] becomes 30
     * }</pre>
     *
     * @param <E> the type of exception that may be thrown by the action
     * @param action the action to invoke with this tuple as its input, must not be {@code null}
     * @throws IllegalArgumentException if {@code action} is {@code null}
     * @throws E if {@code action} throws when invoked with this tuple
     * @see #map(Throwables.Function)
     * @see #filter(Throwables.Predicate)
     */
    public <E extends Exception> void accept(final Throwables.Consumer<? super TP, E> action) throws IllegalArgumentException, E {
        N.checkArgNotNull(action, cs.action);

        action.accept(self());
    }

    /**
     * Applies the supplied mapper to this tuple and returns the result.
     * The mapper is invoked exactly once, including when this tuple has arity zero.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * IntTuple.IntTuple2 pair = IntTuple.of(10, 20);
     * String formatted = pair.map(t -> t._1 + ":" + t._2);   // returns "10:20"
     * }</pre>
     *
     * @param <U> the type of the result produced by the mapping function
     * @param <E> the type of exception that may be thrown by the mapper
     * @param mapper the function to apply with this tuple as its input, must not be {@code null}
     * @return the value produced by the mapper; may be {@code null} if the mapper returns {@code null}
     * @throws IllegalArgumentException if {@code mapper} is {@code null}
     * @throws E if {@code mapper} throws when applied to this tuple
     * @see #accept(Throwables.Consumer)
     * @see #filter(Throwables.Predicate)
     */
    @MayReturnNull
    public <U, E extends Exception> U map(final Throwables.Function<? super TP, ? extends U, E> mapper) throws IllegalArgumentException, E {
        N.checkArgNotNull(mapper, cs.mapper);

        return mapper.apply(self());
    }

    /**
     * Tests this tuple with the given predicate and returns it wrapped in an {@link Optional}
     * if the predicate is satisfied, or an empty {@link Optional} otherwise.
     * The predicate is invoked exactly once, including when this tuple has arity zero.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * IntTuple.IntTuple2 pair = IntTuple.of(10, 20);
     * pair.filter(t -> t.sum() > 15).isPresent();   // returns true
     * pair.filter(t -> t.sum() > 50).isEmpty();     // returns true
     * }</pre>
     *
     * @param <E> the type of exception that may be thrown by the predicate
     * @param predicate the predicate to evaluate against this tuple, must not be {@code null}
     * @return an {@link Optional} containing this tuple if the predicate returns {@code true};
     *         otherwise {@link Optional#empty()}
     * @throws IllegalArgumentException if {@code predicate} is {@code null}
     * @throws E if {@code predicate} throws while testing this tuple
     * @see #map(Throwables.Function)
     * @see #toOptional()
     */
    public <E extends Exception> Optional<TP> filter(final Throwables.Predicate<? super TP, E> predicate) throws IllegalArgumentException, E {
        N.checkArgNotNull(predicate, cs.predicate);

        final TP tuple = self();

        return predicate.test(tuple) ? Optional.of(tuple) : Optional.empty();
    }

    /**
     * Returns this tuple wrapped in a non-empty {@link Optional}.
     * A tuple with arity zero is still a value, so its optional is also non-empty.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * IntTuple.IntTuple2 pair = IntTuple.of(10, 20);
     * Optional<IntTuple.IntTuple2> opt = pair.toOptional();   // non-empty Optional containing pair
     * }</pre>
     *
     * @return an {@link Optional} containing this tuple; never empty
     * @see #filter(Throwables.Predicate)
     */
    public Optional<TP> toOptional() {
        return Optional.of(self());
    }
}
