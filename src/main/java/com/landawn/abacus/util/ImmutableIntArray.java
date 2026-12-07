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

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.NoSuchElementException;

import com.landawn.abacus.annotation.Beta;
import com.landawn.abacus.util.stream.IntStream;
import com.landawn.abacus.util.u.OptionalDouble;

/**
 * Immutable-style wrapper around an {@code int[]}.
 *
 * <p><b>&#9888;&#65039; Shared backing:</b> {@link #copyOf(int[])} creates an isolated snapshot, while {@link #unsafeWrap(int[])} keeps the
 * supplied array as backing storage. The latter avoids copying but is only as immutable as the caller's
 * discipline, so prefer {@code copyOf} unless the backing array is exclusively owned for the lifetime of
 * the wrapper.</p>
 *
 * <p>The wrapper itself exposes no mutator methods. For non-empty instances, the stream
 * returned by {@link #stream()} is constructed directly over the backing array; for empty instances it returns a
 * fresh empty stream that is not tied to the backing array. See that method's javadoc for the implications.</p>
 *
 * <p>This class is annotated with {@link Beta @Beta} and its API may evolve in future releases.</p>
 *
 * @see #copyOf(int[])
 * @see #unsafeWrap(int[])
 * @see Immutable
 */
@Beta
@com.landawn.abacus.annotation.Immutable
public final class ImmutableIntArray implements Immutable {
    private static final ImmutableIntArray EMPTY = new ImmutableIntArray(N.EMPTY_INT_ARRAY);

    /**
     * Precision for dividing a total beyond 2<sup>53</sup> in {@link #average()}. A quotient that is not exactly a
     * {@code double} rounding midpoint lies more than 10<sup>-28</sup> (relative) from one, so rounding it to 64 digits
     * cannot change which {@code double} is nearest.
     */
    private static final MathContext AVERAGE_CONTEXT = new MathContext(64, RoundingMode.HALF_EVEN);

    /**
     * Backing storage for this wrapper. Its fixed length also supplies the bounds, avoiding
     * a redundant length field in every wrapper.
     */
    private final int[] elements;

    /**
     * Package-private constructor that retains the provided array as the backing storage
     * without copying. If {@code array} is {@code null} or empty, an empty backing array is used instead.
     *
     * @param array the array to wrap, or {@code null} or empty for an empty backing array
     */
    ImmutableIntArray(final int[] array) {
        elements = array == null || array.length == 0 ? N.EMPTY_INT_ARRAY : array;
    }

    /**
     * Creates an ImmutableIntArray that uses the provided int array as backing storage without copying.
     *
     * <p><b>&#9888;&#65039; Warning:</b> This method does NOT create a defensive copy of a non-empty array.
     * A non-empty array is used directly as the underlying storage (whereas {@code null} or an empty array
     * returns a shared empty instance). For true immutability,
     * the caller must not modify the original array after passing it to this method.
     * If the source array might be modified externally, use {@link #copyOf(int[])} instead.</p>
     *
     * <p>This method is more efficient than {@link #copyOf(int[])} when you know the array
     * will not be modified, as it avoids the overhead of array copying.</p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * // Basic: wrap an existing array and read elements
     * int[] data = new int[] {10, 20, 30};
     * ImmutableIntArray array = ImmutableIntArray.unsafeWrap(data);
     * array.get(0);   // returns 10
     * array.get(1);   // returns 20
     *
     * // Basic: wrap a single-element array
     * ImmutableIntArray single = ImmutableIntArray.unsafeWrap(new int[] {7});
     * single.length();   // returns 1
     *
     * // Edge: null input produces an empty wrapper (no exception)
     * ImmutableIntArray empty = ImmutableIntArray.unsafeWrap(null);
     * empty.length();   // returns 0
     * empty.isEmpty();  // returns true
     *
     * // Edge: CAUTION - mutations to the source array are visible through the wrapper
     * data[1] = 99;
     * array.get(1);   // returns 99  (shared backing array - not a copy!)
     * }</pre>
     *
     * @param array the int array to wrap unsafely, or {@code null} or empty to obtain an empty ImmutableIntArray
     * @return an ImmutableIntArray backed directly by the provided array, or an empty ImmutableIntArray if the input is {@code null} or empty
     * @see #copyOf(int[])
     */
    public static ImmutableIntArray unsafeWrap(final int[] array) {
        return array == null || array.length == 0 ? EMPTY : new ImmutableIntArray(array);
    }

    /**
     * Creates an ImmutableIntArray containing a defensive copy of the provided array.
     *
     * <p>This method creates a complete copy of the input array, ensuring that any subsequent
     * modifications to the original array will NOT affect the returned ImmutableIntArray.
     * This is the recommended factory method when the source array might be modified after
     * creating the ImmutableIntArray, or when you need guaranteed immutability.</p>
     *
     * <p>Unlike {@link #unsafeWrap(int[])}, which wraps the array directly, this method provides
     * true immutability at the cost of array copying overhead.</p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * // Basic: copy an array and read its elements
     * int[] data = {10, 20, 30};
     * ImmutableIntArray array = ImmutableIntArray.copyOf(data);
     * array.get(0);   // returns 10
     * array.get(2);   // returns 30
     *
     * // Basic: copy a single-element array
     * ImmutableIntArray single = ImmutableIntArray.copyOf(new int[] {42});
     * single.get(0);   // returns 42
     *
     * // Edge: null input produces an empty wrapper (no exception)
     * ImmutableIntArray empty = ImmutableIntArray.copyOf(null);
     * empty.isEmpty();   // returns true
     *
     * // Edge: mutations to the original DO NOT affect the returned wrapper (defensive copy)
     * data[0] = 99;
     * array.get(0);   // still returns 10
     * }</pre>
     *
     * @param array the int array to copy, or {@code null} or empty to obtain an empty ImmutableIntArray
     * @return an ImmutableIntArray containing a defensive copy of the provided array,
     *         or an empty ImmutableIntArray if the input is {@code null} or empty
     * @see #unsafeWrap(int[])
     */
    public static ImmutableIntArray copyOf(final int[] array) {
        return array == null || array.length == 0 ? EMPTY : new ImmutableIntArray(array.clone());
    }

    /**
     * Returns {@code true} if this ImmutableIntArray contains no elements.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * // Basic: non-empty array
     * ImmutableIntArray nonEmpty = ImmutableIntArray.unsafeWrap(new int[] {1, 2, 3});
     * nonEmpty.isEmpty();   // returns false
     *
     * // Basic: array with a single element is not empty
     * ImmutableIntArray single = ImmutableIntArray.unsafeWrap(new int[] {0});
     * single.isEmpty();   // returns false
     *
     * // Edge: explicit empty array
     * ImmutableIntArray empty = ImmutableIntArray.unsafeWrap(new int[0]);
     * empty.isEmpty();   // returns true
     *
     * // Edge: null input is treated as empty
     * ImmutableIntArray fromNull = ImmutableIntArray.unsafeWrap(null);
     * fromNull.isEmpty();   // returns true
     * }</pre>
     *
     * @return {@code true} if {@code length() == 0}; {@code false} otherwise
     * @see #length()
     */
    public boolean isEmpty() {
        return elements.length == 0;
    }

    /**
     * Returns the number of elements in this ImmutableIntArray.
     *
     * <p>The returned value is fixed at construction time and equals the length of the backing
     * {@code int[]}. It is always {@code >= 0}.</p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * // Basic: three-element array
     * ImmutableIntArray array = ImmutableIntArray.unsafeWrap(new int[] {1, 2, 3});
     * array.length();   // returns 3
     *
     * // Basic: single-element array
     * ImmutableIntArray single = ImmutableIntArray.unsafeWrap(new int[] {7});
     * single.length();   // returns 1
     *
     * // Edge: null input maps to length 0
     * ImmutableIntArray empty = ImmutableIntArray.unsafeWrap(null);
     * empty.length();   // returns 0
     *
     * // Edge: explicit empty array
     * ImmutableIntArray explicit = ImmutableIntArray.unsafeWrap(new int[0]);
     * explicit.length();   // returns 0
     * }</pre>
     *
     * @return the number of elements in this array; {@code 0} if empty
     * @see #isEmpty()
     */
    public int length() {
        return elements.length;
    }

    /**
     * Returns {@code true} if this ImmutableIntArray contains the specified value.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ImmutableIntArray array = ImmutableIntArray.unsafeWrap(new int[] {10, 20, 30, 40, 50});
     *
     * // Basic: value present at interior position
     * array.contains(30);   // returns true
     *
     * // Basic: value present at first/last position
     * array.contains(10);   // returns true
     * array.contains(50);   // returns true
     *
     * // Edge: value absent
     * array.contains(99);   // returns false
     *
     * // Edge: empty array - always false
     * ImmutableIntArray empty = ImmutableIntArray.unsafeWrap(new int[0]);
     * empty.contains(1);   // returns false
     *
     * // Edge: negative values are matched correctly
     * ImmutableIntArray neg = ImmutableIntArray.unsafeWrap(new int[] {-5, 0, 5});
     * neg.contains(-5);   // returns true
     * neg.contains(1);    // returns false
     * }</pre>
     *
     * @param value the value to search for
     * @return {@code true} if at least one element equals {@code value}; {@code false} otherwise
     *         (including when the array is empty)
     */
    public boolean contains(final int value) {
        for (int i = 0; i < elements.length; i++) {
            if (elements[i] == value) {
                return true;
            }
        }

        return false;
    }

    /**
     * Returns the minimum value among all elements in this array.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * // Basic: minimum of a multi-element array
     * ImmutableIntArray array = ImmutableIntArray.unsafeWrap(new int[] {3, 1, 4, 1, 5});
     * array.min();   // returns 1
     *
     * // Basic: single-element array - the only element is the minimum
     * ImmutableIntArray single = ImmutableIntArray.unsafeWrap(new int[] {42});
     * single.min();   // returns 42
     *
     * // Edge: all-negative values
     * ImmutableIntArray neg = ImmutableIntArray.unsafeWrap(new int[] {-3, -1, -4});
     * neg.min();   // returns -4
     *
     * // Edge: empty array throws NoSuchElementException
     * ImmutableIntArray empty = ImmutableIntArray.unsafeWrap(new int[0]);
     * empty.min();   // throws NoSuchElementException
     * }</pre>
     *
     * @return the minimum int value in this array
     * @throws NoSuchElementException if this array is empty
     * @see #max()
     * @see #sum()
     * @see #average()
     */
    public int min() throws NoSuchElementException {
        final int[] a = elements;

        if (a.length == 0) {
            throw new NoSuchElementException("ImmutableIntArray is empty");
        }

        int min = a[0];

        for (int i = 1; i < a.length; i++) {
            if (a[i] < min) {
                min = a[i];
            }
        }

        return min;
    }

    /**
     * Returns the maximum value among all elements in this array.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * // Basic: maximum of a multi-element array
     * ImmutableIntArray array = ImmutableIntArray.unsafeWrap(new int[] {3, 1, 4, 1, 5});
     * array.max();   // returns 5
     *
     * // Basic: single-element array - the only element is the maximum
     * ImmutableIntArray single = ImmutableIntArray.unsafeWrap(new int[] {-7});
     * single.max();   // returns -7
     *
     * // Edge: all-negative values
     * ImmutableIntArray neg = ImmutableIntArray.unsafeWrap(new int[] {-3, -1, -4});
     * neg.max();   // returns -1
     *
     * // Edge: empty array throws NoSuchElementException
     * ImmutableIntArray empty = ImmutableIntArray.unsafeWrap(new int[0]);
     * empty.max();   // throws NoSuchElementException
     * }</pre>
     *
     * @return the maximum int value in this array
     * @throws NoSuchElementException if this array is empty
     * @see #min()
     * @see #sum()
     * @see #average()
     */
    public int max() throws NoSuchElementException {
        final int[] a = elements;

        if (a.length == 0) {
            throw new NoSuchElementException("ImmutableIntArray is empty");
        }

        int max = a[0];

        for (int i = 1; i < a.length; i++) {
            if (a[i] > max) {
                max = a[i];
            }
        }

        return max;
    }

    /**
     * Returns the sum of all elements in this array as an {@code int}.
     *
     * <p>For an empty array this method returns {@code 0}. Elements are accumulated in a {@code long},
     * so intermediate totals may exceed the {@code int} range and later cancel. An
     * {@link ArithmeticException} is thrown only if the final sum is outside the {@code int} range.</p>
     *
     * <p>Unlike {@link #min()} and {@link #max()}, this method does not throw on an empty array.</p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * // Basic: sum of positive elements
     * ImmutableIntArray array = ImmutableIntArray.unsafeWrap(new int[] {1, 2, 3, 4});
     * array.sum();   // returns 10
     *
     * // Basic: single-element sum equals that element
     * ImmutableIntArray single = ImmutableIntArray.unsafeWrap(new int[] {100});
     * single.sum();   // returns 100
     *
     * // Edge: empty array returns 0 (no exception)
     * ImmutableIntArray empty = ImmutableIntArray.unsafeWrap(null);
     * empty.sum();   // returns 0
     *
     * // Edge: negative elements are summed correctly
     * ImmutableIntArray neg = ImmutableIntArray.unsafeWrap(new int[] {-1, -2, -3});
     * neg.sum();   // returns -6
     *
     * // Edge: sum overflow throws ArithmeticException
     * ImmutableIntArray overflow = ImmutableIntArray.unsafeWrap(new int[] {Integer.MAX_VALUE, 1});
     * overflow.sum();   // throws ArithmeticException
     * }</pre>
     *
     * @return the sum of all elements in this array as an {@code int}, or {@code 0} if empty
     * @throws ArithmeticException if the final sum is outside the {@code int} range
     * @see #average()
     * @see #min()
     * @see #max()
     */
    public int sum() throws ArithmeticException {
        return Math.toIntExact(sumToLong());
    }

    /**
     * Returns the arithmetic mean of all elements in this array as an {@code OptionalDouble}.
     *
     * <p>The mean is represented as a {@code double}, including any fractional part. The optional
     * distinguishes an empty array from a non-empty array whose mean is zero.</p>
     *
     * <p>Unlike {@link #sum()}, this method still returns a mean when the final sum exceeds the
     * {@code int} range: the total is accumulated exactly in a {@code long}, and the result is the {@code double}
     * nearest to the true mean, even when the total exceeds 2<sup>53</sup> in magnitude.</p>
     *
     * <p>Unlike {@link #min()} and {@link #max()}, this method does not throw on an empty array;
     * it returns an empty {@code OptionalDouble} instead.</p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * // Basic: fractional average
     * ImmutableIntArray array = ImmutableIntArray.unsafeWrap(new int[] {1, 2, 3, 4});
     * array.average();   // returns OptionalDouble.of(2.5)
     *
     * // Basic: whole-number average
     * ImmutableIntArray even = ImmutableIntArray.unsafeWrap(new int[] {2, 4, 6});
     * even.average();   // returns OptionalDouble.of(4.0)
     *
     * // Edge: empty array returns an empty OptionalDouble (no exception)
     * ImmutableIntArray empty = ImmutableIntArray.unsafeWrap(null);
     * empty.average();   // returns OptionalDouble.empty()
     *
     * // Edge: single-element average equals that element as double
     * ImmutableIntArray single = ImmutableIntArray.unsafeWrap(new int[] {10});
     * single.average();   // returns OptionalDouble.of(10.0)
     * }</pre>
     *
     * @return the average of all elements in this array as an {@code OptionalDouble}, or an empty {@code OptionalDouble} if empty
     * @see #sum()
     * @see #min()
     * @see #max()
     */
    public OptionalDouble average() {
        final int len = elements.length;

        if (len == 0) {
            return OptionalDouble.empty();
        }

        final long total = sumToLong();

        // Converting a total beyond 2^53 to double already rounds, so dividing it would round twice (N.average does).
        // That needs more than 4,194,304 elements; divide such totals exactly so the mean is rounded only once.
        if (Math.abs(total) <= 1L << 53) {
            return OptionalDouble.of((double) total / len);
        }

        return OptionalDouble.of(new BigDecimal(total).divide(BigDecimal.valueOf(len), AVERAGE_CONTEXT).doubleValue());
    }

    private long sumToLong() {
        long total = 0L;

        for (final int element : elements) {
            total += element;
        }

        return total;
    }

    /**
     * Returns the int element at the specified index in this ImmutableIntArray.
     *
     * <p>The index is zero-based, meaning the first element is at index 0 and the
     * last element is at index {@code length() - 1}. Out-of-range indices throw
     * {@link ArrayIndexOutOfBoundsException}.</p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ImmutableIntArray array = ImmutableIntArray.unsafeWrap(new int[] {5, 10, 15, 20});
     *
     * // Basic: access by various valid indices
     * array.get(0);                    // returns 5
     * array.get(1);                    // returns 10
     * array.get(array.length() - 1);   // returns 20
     *
     * // Basic: access last element of single-element array
     * ImmutableIntArray single = ImmutableIntArray.unsafeWrap(new int[] {42});
     * single.get(0);   // returns 42
     *
     * // Edge: negative index throws ArrayIndexOutOfBoundsException
     * array.get(-1);   // throws ArrayIndexOutOfBoundsException
     *
     * // Edge: index >= length() throws ArrayIndexOutOfBoundsException
     * array.get(4);   // throws ArrayIndexOutOfBoundsException
     * }</pre>
     *
     * @param index the zero-based index of the element to retrieve; must be {@code >= 0} and {@code < length()}
     * @return the int element at the specified index
     * @throws ArrayIndexOutOfBoundsException if {@code index < 0} or {@code index >= length()}
     * @see #length()
     */
    public int get(final int index) throws ArrayIndexOutOfBoundsException {
        return elements[index];
    }

    /**
     * Performs the given action for each element in this ImmutableIntArray.
     *
     * <p>The action is executed sequentially for each element in array order, starting
     * from index 0 and proceeding to index {@code length() - 1}. The action receives
     * each element value as a primitive int.</p>
     *
     * <p>If the action throws, traversal stops immediately and the same exception is propagated.
     * Side effects from earlier invocations are not rolled back.</p>
     *
     * <p>This method is useful for performing side effects on each element, such as
     * printing, accumulating values, or updating external state. For transformations
     * or filtering, consider using the {@link #stream()} method instead.</p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ImmutableIntArray array = ImmutableIntArray.unsafeWrap(new int[] {1, 2, 3, 4, 5});
     *
     * // Basic: accumulate a sum across all elements
     * int[] sum = {0};
     * array.forEach(value -> sum[0] += value);
     * assert sum[0] == 15;
     *
     * // Basic: collect each value into a list
     * java.util.List<Integer> list = new java.util.ArrayList<>();
     * array.forEach(value -> list.add(value));   // adds each value to list
     * list.size();                               // returns 5
     * list.get(0);                               // returns 1
     *
     * // Edge: empty array - action is never invoked
     * ImmutableIntArray empty = ImmutableIntArray.unsafeWrap(new int[0]);
     * int[] count = {0};
     * empty.forEach(v -> count[0]++);   // action not invoked (empty)
     * assert count[0] == 0;
     *
     * // Edge: null action throws IllegalArgumentException
     * array.forEach(null);   // throws IllegalArgumentException
     * }</pre>
     *
     * @param <E> the type of exception that the action may throw
     * @param action the action to be performed for each element, must not be {@code null}
     * @throws IllegalArgumentException if {@code action} is {@code null}
     * @throws E if {@code action.accept(element)} throws for an element of this array
     * @see #forEachIndexed(Throwables.IntIntConsumer)
     * @see #stream()
     */
    public <E extends Exception> void forEach(final Throwables.IntConsumer<E> action) throws IllegalArgumentException, E {
        N.checkArgNotNull(action, cs.action);

        for (int i = 0; i < elements.length; i++) {
            action.accept(elements[i]);
        }
    }

    /**
     * Performs the given action for each element in this ImmutableIntArray, providing both the index and value.
     *
     * <p>The action is executed sequentially for each element in array order, starting from index 0
     * and proceeding to index {@code length() - 1}. For each element, the action receives two int parameters:
     * the element's index (first parameter) and the element's value (second parameter).</p>
     *
     * <p>If the action throws, later indices are not visited and the same exception is propagated.
     * Side effects from earlier invocations are not rolled back.</p>
     *
     * <p>This method is useful when you need to know the position of each element during iteration,
     * such as for creating index-based mappings or when the index is needed for computation.</p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ImmutableIntArray array = ImmutableIntArray.unsafeWrap(new int[] {10, 20, 30});
     *
     * // Basic: capture (index, value) pairs into parallel arrays
     * int[] indices = new int[3];
     * int[] values = new int[3];
     * array.forEachIndexed((index, value) -> {
     *     indices[index] = index;
     *     values[index] = value;
     * });
     * assert indices[2] == 2;
     * assert values[2] == 30;
     *
     * // Basic: build a map from index to value
     * java.util.Map<Integer, Integer> map = new java.util.HashMap<>();
     * array.forEachIndexed((index, value) -> map.put(index, value));   // puts each index -> value into map
     * map.get(1);                                                      // returns 20
     *
     * // Edge: empty array - action is never invoked
     * ImmutableIntArray empty = ImmutableIntArray.unsafeWrap(new int[0]);
     * int[] count = {0};
     * empty.forEachIndexed((i, v) -> count[0]++);   // action not invoked (empty)
     * assert count[0] == 0;
     *
     * // Edge: null action throws IllegalArgumentException
     * array.forEachIndexed(null);   // throws IllegalArgumentException
     * }</pre>
     *
     * @param <E> the type of exception that the action may throw
     * @param action the action to be performed for each element, receiving the index (first parameter)
     *               and value (second parameter) as primitive ints, must not be {@code null}
     * @throws IllegalArgumentException if {@code action} is {@code null}
     * @throws E if {@code action.accept(index, element)} throws for an index and element of this array
     * @see #forEach(Throwables.IntConsumer)
     */
    public <E extends Exception> void forEachIndexed(final Throwables.IntIntConsumer<E> action) throws IllegalArgumentException, E {
        N.checkArgNotNull(action, cs.action);

        for (int i = 0; i < elements.length; i++) {
            action.accept(i, elements[i]);
        }
    }

    /**
     * Returns an IntStream containing all elements of this ImmutableIntArray.
     *
     * <p>The returned stream provides a functional programming interface for processing
     * the array elements, supporting operations such as filtering, mapping, reduction,
     * and collection. The stream processes elements in array order (from index 0 to
     * {@code length() - 1}).</p>
     *
     * <p>Each call creates a fresh stream, including for an empty array. A stream is single-use:
     * after a terminal operation or an explicit close, obtain another stream from this method
     * for another traversal. Closing one stream does not close other streams from this wrapper.</p>
     *
     * <p>This method is useful for applying functional transformations and operations
     * on the array elements without manually iterating through them.</p>
     *
     * <p><b>&#9888;&#65039; Warning:</b> For non-empty arrays, the returned stream is constructed directly over the backing
     * array; it does not make a defensive copy. When this wrapper was created via {@link #unsafeWrap(int[])},
     * the backing array is the caller-supplied array, so mutations before or during stream traversal can be
     * observable through the returned stream. Use {@link #copyOf(int[])} to build the wrapper from a defensive copy if you require
     * full isolation from the original source array.</p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ImmutableIntArray array = ImmutableIntArray.unsafeWrap(new int[] {1, 2, 3, 4, 5});
     *
     * // Basic: sum all elements via stream terminal operation
     * array.stream().sum();   // returns 15
     *
     * // Basic: map each element to its square and sum
     * array.stream().map(x -> x * x).sum();   // returns 55  (1+4+9+16+25)
     *
     * // Edge: filter to even elements and collect to array
     * array.stream().filter(x -> x % 2 == 0).toArray();   // returns {2, 4}
     *
     * // Edge: empty array produces an empty stream
     * ImmutableIntArray empty = ImmutableIntArray.unsafeWrap(new int[0]);
     * empty.stream().sum();   // returns 0
     * }</pre>
     *
     * @return an IntStream containing all elements of this ImmutableIntArray in order
     */
    public IntStream stream() {
        return IntStream.of(elements);
    }

    /**
     * Returns an ImmutableIntArray containing the elements in the specified range.
     *
     * <p>The range follows the half-open interval convention: {@code [fromIndex, toIndex)}.
     * For non-empty ranges, the returned object owns a copied array, so it is independent of this object's
     * backing storage; empty ranges return an empty ImmutableIntArray.
     * Both indices must be within this array; the result is never padded.
     * To obtain the same range as a plain {@code int[]}, use {@link #copyOfRange(int, int)} instead.</p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ImmutableIntArray array = ImmutableIntArray.unsafeWrap(new int[] {10, 20, 30, 40, 50});
     * ImmutableIntArray middle = array.subArray(1, 4);
     * middle.toString();      // returns "[20, 30, 40]"
     * array.subArray(2, 2);   // returns an empty ImmutableIntArray
     * }</pre>
     *
     * @param fromIndex the starting index (inclusive), must be {@code >= 0}
     * @param toIndex the ending index (exclusive), must be {@code <= length()}
     * @return an ImmutableIntArray containing the elements in {@code [fromIndex, toIndex)}
     * @throws IndexOutOfBoundsException if {@code fromIndex < 0}, {@code toIndex > length()},
     *                                   or {@code fromIndex > toIndex}
     * @see #copyOfRange(int, int)
     */
    public ImmutableIntArray subArray(final int fromIndex, final int toIndex) throws IndexOutOfBoundsException {
        N.checkFromToIndex(fromIndex, toIndex, elements.length);

        if (fromIndex == toIndex) {
            return EMPTY;
        }

        // Always copy for non-empty ranges (including [0, elements.length)) so instances created via
        // unsafeWrap do not leak shared backing storage into the returned sub-array.
        return new ImmutableIntArray(java.util.Arrays.copyOfRange(elements, fromIndex, toIndex));
    }

    /**
     * Returns a new int array containing a copy of the elements in the specified range.
     *
     * <p>The range follows the half-open interval convention: {@code [fromIndex, toIndex)}.
     * To obtain the same range as an {@code ImmutableIntArray}, use {@link #subArray(int, int)} instead.</p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ImmutableIntArray array = ImmutableIntArray.unsafeWrap(new int[] {10, 20, 30, 40, 50});
     * array.copyOfRange(1, 4);   // returns {20, 30, 40}
     * array.copyOfRange(2, 2);   // returns {}
     * array.copyOfRange(0, 10);  // throws IndexOutOfBoundsException
     * }</pre>
     *
     * @param fromIndex the starting index (inclusive), must be {@code >= 0}
     * @param toIndex the ending index (exclusive), must be {@code <= length()}
     * @return a newly allocated int array containing the elements in {@code [fromIndex, toIndex)}
     * @throws IndexOutOfBoundsException if {@code fromIndex < 0}, {@code toIndex > length()},
     *                                   or {@code fromIndex > toIndex}
     * @see #subArray(int, int)
     */
    public int[] copyOfRange(final int fromIndex, final int toIndex) throws IndexOutOfBoundsException {
        N.checkFromToIndex(fromIndex, toIndex, elements.length);

        // The range is already validated above, so copy directly; java.util.Arrays.copyOfRange always allocates
        // a new array (including for empty ranges), as the @return contract requires.
        return java.util.Arrays.copyOfRange(elements, fromIndex, toIndex);
    }

    /**
     * Returns a hash code value for this ImmutableIntArray.
     *
     * <p>The hash code is computed based on the contents of the underlying array,
     * following the same contract as {@link java.util.Arrays#hashCode(int[])}.
     * Two ImmutableIntArray instances with the same elements in the same order
     * will produce the same hash code.</p>
     *
     * <p>This method satisfies the general contract of {@link Object#hashCode()}:
     * if two ImmutableIntArray instances are equal according to {@link #equals(Object)},
     * then calling this method on each will produce the same integer result.</p>
     *
     * <p><b>&#9888;&#65039; Stability:</b> the hash code is derived from the contents, so an instance created by
     * {@link #unsafeWrap(int[])} has a guaranteed stable hash code while the wrapped array remains unmodified.
     * A mutation can change the hash code, although different contents can have the same hash code.
     * Mutating that array after the instance has been used as a {@link java.util.HashMap} key or
     * {@link java.util.HashSet} element can make lookups fail. Use {@link #copyOf(int[])} for keys.</p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * // Basic: two wrappers with the same contents have the same hash code
     * ImmutableIntArray array1 = ImmutableIntArray.unsafeWrap(new int[] {1, 2, 3});
     * ImmutableIntArray array2 = ImmutableIntArray.copyOf(new int[] {1, 2, 3});
     * assert array1.hashCode() == array2.hashCode();
     *
     * // Basic: this reordered example has a different hash code
     * ImmutableIntArray reversed = ImmutableIntArray.unsafeWrap(new int[] {3, 2, 1});
     * assert array1.hashCode() != reversed.hashCode();
     *
     * // Edge: two empty wrappers have the same hash code
     * ImmutableIntArray empty1 = ImmutableIntArray.unsafeWrap(new int[0]);
     * ImmutableIntArray empty2 = ImmutableIntArray.copyOf(null);
     * assert empty1.hashCode() == empty2.hashCode();
     *
     * // Edge: distinct content typically (but not always) produces a distinct hash
     * ImmutableIntArray array3 = ImmutableIntArray.unsafeWrap(new int[] {1, 2, 4});
     * // array1.hashCode() == array3.hashCode() - typically false
     * }</pre>
     *
     * @return a hash code value for this ImmutableIntArray based on its contents
     * @see #equals(Object)
     * @see #unsafeWrap(int[])
     */
    @Override
    public int hashCode() {
        return N.hashCode(elements);
    }

    /**
     * Compares this ImmutableIntArray with the specified object for equality.
     *
     * <p>Returns {@code true} if and only if the specified object is also an ImmutableIntArray
     * and both arrays contain the same elements in the same order. This method follows the
     * same contract as {@link java.util.Arrays#equals(int[], int[])}.</p>
     *
     * <p>Two ImmutableIntArray instances are considered equal if:</p>
     * <ul>
     *   <li>They have the same length</li>
     *   <li>For every index {@code i}, {@code this.get(i) == other.get(i)}</li>
     * </ul>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ImmutableIntArray array1 = ImmutableIntArray.unsafeWrap(new int[] {1, 2, 3});
     * ImmutableIntArray array2 = ImmutableIntArray.copyOf(new int[] {1, 2, 3});
     * ImmutableIntArray array3 = ImmutableIntArray.unsafeWrap(new int[] {1, 2, 4});
     *
     * // Basic: same elements in same order - equal
     * array1.equals(array2);   // returns true
     *
     * // Basic: same length but different content - not equal
     * array1.equals(array3);   // returns false
     *
     * // Edge: a raw int[] is never equal to an ImmutableIntArray
     * array1.equals(new int[] {1, 2, 3});   // returns false
     *
     * // Edge: null is never equal
     * array1.equals(null);   // returns false
     *
     * // Edge: different lengths are not equal
     * ImmutableIntArray shorter = ImmutableIntArray.unsafeWrap(new int[] {1, 2});
     * array1.equals(shorter);   // returns false
     * }</pre>
     *
     * <p><b>&#9888;&#65039; Shared backing:</b> equality is decided by the current contents, so two instances
     * created by {@link #unsafeWrap(int[])} can start out equal and stop being equal if a caller mutates
     * either wrapped array. Use {@link #copyOf(int[])} when equality must be stable.</p>
     *
     * @param obj the object to compare with this ImmutableIntArray
     * @return {@code true} if the specified object is an ImmutableIntArray with the same elements
     *         in the same order; {@code false} otherwise
     * @see #hashCode()
     * @see #unsafeWrap(int[])
     */
    @Override
    public boolean equals(final Object obj) {
        return obj instanceof ImmutableIntArray other && N.equals(elements, other.elements);
    }

    /**
     * Returns a string representation of this ImmutableIntArray.
     *
     * <p>The string representation consists of the array elements enclosed in square brackets
     * ({@code "[]"}) and separated by commas and spaces ({@code ", "}). This format is
     * consistent with {@link java.util.Arrays#toString(int[])} and provides a human-readable
     * representation of the array contents.</p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * // Basic: multi-element array
     * ImmutableIntArray array = ImmutableIntArray.unsafeWrap(new int[] {1, 2, 3});
     * array.toString();   // returns "[1, 2, 3]"
     *
     * // Basic: array with negative values
     * ImmutableIntArray neg = ImmutableIntArray.unsafeWrap(new int[] {-1, 0, 1});
     * neg.toString();   // returns "[-1, 0, 1]"
     *
     * // Edge: empty array
     * ImmutableIntArray empty = ImmutableIntArray.unsafeWrap(null);
     * empty.toString();   // returns "[]"
     *
     * // Edge: single-element array
     * ImmutableIntArray single = ImmutableIntArray.unsafeWrap(new int[] {42});
     * single.toString();   // returns "[42]"
     * }</pre>
     *
     * @return a string representation of this ImmutableIntArray in the format {@code "[element1, element2, ...]"}
     */
    @Override
    public String toString() {
        return N.toString(elements);
    }
}
