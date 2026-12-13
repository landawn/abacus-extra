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
 * Common base class for the immutable primitive tuple families in this package.
 *
 * <p>Use {@code PrimitiveTuple<?>} to handle tuples of different primitive types together.
 * The common operations work on the whole tuple, including empty tuples. To access individual
 * elements, use the appropriate family or match a concrete type such as {@link IntTuple.IntTuple2}.</p>
 *
 * <p>Tuples compare equal only within the same primitive family and arity, with equal values in
 * the same order. For example, the empty {@link IntTuple} and the empty {@link LongTuple} are
 * distinct values. Floating-point families distinguish signed zeros and treat all NaNs as equal.</p>
 *
 * <pre>{@code
 * PrimitiveTuple<?> tuple = IntTuple.of(1, 2);
 * assert tuple.arity() == 2;
 * assert tuple.reversed().equals(IntTuple.of(2, 1));
 * assert !tuple.equals(LongTuple.of(1L, 2L));
 * }</pre>
 *
 * @param <TP> the concrete tuple subtype (self-type), used so that helper methods such as
 *             {@link #accept(Throwables.Consumer)}, {@link #map(Throwables.Function)}, and
 *             {@link #filter(Throwables.Predicate)} operate on the concrete subtype rather than
 *             this abstract base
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
     */
    public abstract int arity();

    /**
     * Returns a tuple of the same primitive type and arity in reverse element order.
     * Empty and single-element tuples return themselves. Larger tuples return a new instance,
     * even when their elements form a palindrome.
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
