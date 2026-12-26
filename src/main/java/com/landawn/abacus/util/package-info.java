/*
 * Copyright (C) 2026 HaiYang Li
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

/**
 * Provides supplemental, primitive-specialized value types and array operations for Abacus.
 *
 * <h2>API overview</h2>
 * <ul>
 *   <li>{@link com.landawn.abacus.util.Arrays} supplies bulk operations for one-, two-, and
 *       three-dimensional arrays. Primitive-array overloads and {@code println} for object arrays are
 *       declared directly on {@code Arrays}; other object-array operations are grouped by
 *       dimensionality in {@link com.landawn.abacus.util.Arrays.f Arrays.f},
 *       {@link com.landawn.abacus.util.Arrays.ff Arrays.ff}, and
 *       {@link com.landawn.abacus.util.Arrays.fff Arrays.fff}.</li>
 *   <li>{@link com.landawn.abacus.util.ImmutableIntArray} is a read-only, value-oriented wrapper
 *       around an {@code int} array, with factory, search, aggregate, traversal, streaming, and range
 *       operations.</li>
 *   <li>{@link com.landawn.abacus.util.Points} groups point/value records under
 *       {@link com.landawn.abacus.util.Points.D2 Points.D2} and
 *       {@link com.landawn.abacus.util.Points.D3 Points.D3}. Coordinate and primitive payload types
 *       are {@code byte}, {@code int}, {@code long}, and {@code double}; payloads may also be
 *       generic object values.</li>
 *   <li>The sealed {@link com.landawn.abacus.util.PrimitiveTuple} hierarchy includes
 *       {@link com.landawn.abacus.util.BooleanTuple},
 *       {@link com.landawn.abacus.util.ByteTuple}, {@link com.landawn.abacus.util.CharTuple},
 *       {@link com.landawn.abacus.util.ShortTuple}, {@link com.landawn.abacus.util.IntTuple},
 *       {@link com.landawn.abacus.util.LongTuple}, {@link com.landawn.abacus.util.FloatTuple}, and
 *       {@link com.landawn.abacus.util.DoubleTuple}. Each family provides immutable tuples
 *       with fixed arities from zero through nine elements (arities eight and nine and the
 *       {@code from(...)} array factories are deprecated). Each family's no-argument
 *       {@code of()} factory returns its shared empty tuple, for example
 *       {@link com.landawn.abacus.util.IntTuple#of() IntTuple.of()}. Use {@code PrimitiveTuple<?>}
 *       to inspect or reverse tuples of different families together. Reversing an empty or
 *       single-element tuple returns the same instance. All families except {@code BooleanTuple}
 *       provide numeric aggregates. For a positive even arity, {@code lowerMedian()} selects the
 *       lower middle value and {@code median()} returns the mean of the two middle values.
 *       Both throw {@link java.util.NoSuchElementException} on empty tuples. Floating-point
 *       medians order {@code -0.0} before {@code +0.0} and all NaNs after positive infinity.
 *       Character aggregates treat each UTF-16 code unit as an unsigned integer.
 *       For a wider sum, use {@link com.landawn.abacus.util.IntTuple#sumToLong() IntTuple.sumToLong()}
 *       or {@link com.landawn.abacus.util.FloatTuple#sumToDouble() FloatTuple.sumToDouble()}.</li>
 * </ul>
 *
 * <h2>Ragged arrays and shared storage</h2>
 * <p>Array operations visit each occurrence of a row or plane in index order. A null row
 * contributes no elements, while a null entry in an object row occupies a slot. For example,
 * a shared row occurs twice in this grid, so both of its slots appear twice in the result.</p>
 * <pre>{@code
 * String[] row = { "a", null };
 * String[][] grid = { row, null, row };
 * long count = Arrays.ff.totalElementCount(grid);  // 4
 * String[] flat = Arrays.ff.flatten(grid);         // ["a", null, "a", null]
 * }</pre>
 * <p>Counting uses a {@code long}. Flattening and mutation via a flat array require the
 * count to fit in an {@code int} and the temporary or result array to fit in the JVM.</p>
 *
 * <h2>Mutation and ownership</h2>
 * <ul>
 *   <li>Array operations named {@code map}, {@code mapToXxx}, {@code reshape}, {@code flatten},
 *       {@code zip}, or {@code toXxx} return a result array without writing to the input slots.
 *       Empty results may use a shared empty-array constant.</li>
 *   <li>{@code updateAll} and {@code replaceIf} write each change immediately. A shared row
 *       can therefore be updated more than once. For a nonempty outer array, {@code mutateViaFlatArray}
 *       passes a flat array to the action and copies its contents back only after the action returns
 *       normally. Each occurrence of a shared row has its own range in the flat array. The last
 *       copy to that row wins. A failure during copying can leave earlier writes in place.</li>
 *   <li>Object-array transformations do not defensively copy the element objects. Callbacks receive
 *       the original references and may mutate those objects; callback side effects are not rolled
 *       back if a later invocation throws.</li>
 *   <li>{@link com.landawn.abacus.util.ImmutableIntArray#copyOf(int[]) ImmutableIntArray.copyOf}
 *       and {@link com.landawn.abacus.util.ImmutableIntArray#of(int...) ImmutableIntArray.of}
 *       make a defensive copy. Use
 *       {@link com.landawn.abacus.util.ImmutableIntArray#copyOf(int[], int, int) copyOf(array, from, to)}
 *       to snapshot a range without copying the whole array first.
 *       {@link com.landawn.abacus.util.ImmutableIntArray#toArray() toArray} and
 *       {@link com.landawn.abacus.util.ImmutableIntArray#toList() toList} copy all elements.
 *       {@link com.landawn.abacus.util.ImmutableIntArray#copyOfRange(int, int) copyOfRange}
 *       and {@link com.landawn.abacus.util.ImmutableIntArray#subArray(int, int) subArray} copy
 *       the selected range, even when it covers the full array. An empty {@code subArray}
 *       returns the shared empty instance.
 *       {@link com.landawn.abacus.util.ImmutableIntArray#unsafeWrap(int[]) ImmutableIntArray.unsafeWrap}
 *       retains a nonempty source array. External changes can affect traversal, equality and hashing.</li>
 *   <li>Primitive tuples are immutable. Modifying the result of {@code toArray()} or {@code toList()}
 *       leaves the tuple unchanged. Use {@code forEach} to visit values without creating an array.</li>
 *   <li>Point records retain their object payloads by reference. A mutable payload can change the
 *       point's equality and hash code. Keep those values stable while using a point as a map key.</li>
 *   <li>Null, empty-input, range, overflow, and ragged-array behavior is method-specific; consult
 *       the selected method's contract rather than assuming a package-wide policy.</li>
 * </ul>
 *
 * <h2>Naming guide</h2>
 * <p>In the array API, {@code mapToXxx} applies a caller-supplied mapping function and returns the
 * named target type, while {@code toXxx} performs a built-in primitive conversion. Tuple
 * {@code arity()} and {@code ImmutableIntArray.length()} both report element counts in their respective
 * domains. Functional parameters use the checked-exception-capable interfaces from
 * {@link com.landawn.abacus.util.Throwables}.</p>
 *
 * <h2>Stability and dependencies</h2>
 * <p>Types annotated with {@link com.landawn.abacus.annotation.Beta Beta} may evolve between
 * releases. This package builds on the collections, functional interfaces, optionals, and streams
 * supplied by the {@code abacus-common} artifact.</p>
 */
package com.landawn.abacus.util;
