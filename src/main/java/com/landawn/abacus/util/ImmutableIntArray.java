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

import com.landawn.abacus.annotation.Beta;
import com.landawn.abacus.util.stream.IntStream;
import com.landawn.abacus.util.u.OptionalDouble;

/**
 * Read-only wrapper around an {@code int[]}. Use {@link #of(int...)}, {@link #copyOf(int[])}, or
 * {@link #copyOf(int[], int, int)} for an immutable snapshot, or {@link #empty()} for the shared
 * empty instance.
 *
 * <p>{@link #unsafeWrap(int[])} avoids copying by retaining the supplied array.
 * Use it only when the caller can prevent writes for the lifetime of the wrapper.
 * External writes can change equality, hash codes, and the values seen during traversal.</p>
 *
 * <p>{@link #stream()} reads from the backing array. Use {@link #toArray()} or {@link #toList()}
 * for an independent mutable copy of all elements, or {@link #copyOfRange(int, int)} for a selected range.
 * {@link #subArray(int, int)} wraps a copied range in another read-only instance.</p>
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

    // For longer scans, min() and max() keep eight independent running values.
    // Short scans cost less with the simple loop alone.
    private static final int GROUPED_EXTREMA_THRESHOLD = 64;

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
     * Returns the shared empty {@code ImmutableIntArray}.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ImmutableIntArray empty = ImmutableIntArray.empty();
     * empty.isEmpty();   // returns true
     * empty.length();    // returns 0
     * }</pre>
     *
     * @return the shared empty {@code ImmutableIntArray}
     * @see #of(int...)
     * @see #copyOf(int[])
     */
    public static ImmutableIntArray empty() {
        return EMPTY;
    }

    /**
     * Returns an {@code ImmutableIntArray} containing the supplied elements.
     * The returned instance stores a defensive copy of non-empty input, so later mutations
     * to a caller-supplied array cannot affect it.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ImmutableIntArray values = ImmutableIntArray.of(10, 20, 30);
     * values.length();   // returns 3
     * values.get(1);     // returns 20
     *
     * int[] input = {5, 3, 1};
     * ImmutableIntArray snapshot = ImmutableIntArray.of(input);
     * input[1] = 9;
     * snapshot.get(1);   // returns 3
     *
     * ImmutableIntArray empty = ImmutableIntArray.of();
     * empty.isEmpty();   // returns true
     * }</pre>
     *
     * @param elements the elements to include, or {@code null} or empty for the shared empty instance
     * @return an {@code ImmutableIntArray} containing the supplied elements, or the shared empty instance if {@code elements} is {@code null} or empty
     * @see #empty()
     * @see #copyOf(int[])
     */
    public static ImmutableIntArray of(final int... elements) {
        return copyOf(elements);
    }

    /**
     * Wraps the supplied array in constant time without copying its contents.
     * Changes to the original array remain visible through this wrapper. Use {@link #copyOf(int[])}
     * when the array might be modified later.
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
     * @param array the array to retain, possibly {@code null}
     * @return a view of the supplied array, or the shared empty instance for {@code null} or empty input
     * @see #copyOf(int[])
     * @see #empty()
     */
    public static ImmutableIntArray unsafeWrap(final int[] array) {
        return array == null || array.length == 0 ? EMPTY : new ImmutableIntArray(array);
    }

    /**
     * Takes an immutable snapshot of the supplied array. Subsequent changes to the source
     * cannot affect this wrapper, its streams, or its hash code.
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
     * @param array the array to copy, possibly {@code null}
     * @return a snapshot of the supplied array, or the shared empty instance for {@code null} or empty input
     * @see #copyOf(int[], int, int)
     * @see #unsafeWrap(int[])
     */
    public static ImmutableIntArray copyOf(final int[] array) {
        return array == null || array.length == 0 ? EMPTY : new ImmutableIntArray(array.clone());
    }

    /**
     * Takes a snapshot of the range {@code [fromIndex, toIndex)}. Only the selected elements
     * are copied, so a small snapshot does not retain the rest of the source array.
     * Equal endpoints return the shared empty instance. The range is never padded.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * int[] readings = {10, 20, 30, 40};
     * ImmutableIntArray middle = ImmutableIntArray.copyOf(readings, 1, 3);
     * readings[1] = 0;
     * assert middle.get(0) == 20 && middle.get(1) == 30;
     * ImmutableIntArray.copyOf(null, 0, 0).isEmpty();   // returns true
     * }</pre>
     *
     * @param array the source array, with {@code null} treated as an array of length zero
     * @param fromIndex the starting index, inclusive
     * @param toIndex the ending index, exclusive
     * @return an independent snapshot of the selected range, or the shared empty instance if {@code fromIndex == toIndex}
     * @throws IndexOutOfBoundsException if the range is reversed or either endpoint falls outside
     *         {@code [0, length]}, where {@code length} is the source length
     * @see #copyOf(int[])
     * @see #subArray(int, int)
     */
    public static ImmutableIntArray copyOf(final int[] array, final int fromIndex, final int toIndex) throws IndexOutOfBoundsException {
        N.checkFromToIndex(fromIndex, toIndex, N.len(array));

        final int len = toIndex - fromIndex;

        if (len == 0) {
            return EMPTY;
        }

        final int[] copy = new int[len];
        System.arraycopy(array, fromIndex, copy, 0, len);
        return new ImmutableIntArray(copy);
    }

    /**
     * Returns {@code true} if this array contains no elements.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ImmutableIntArray.of(0).isEmpty();          // returns false
     * ImmutableIntArray.empty().isEmpty();        // returns true
     * ImmutableIntArray.copyOf(null).isEmpty();   // returns true
     * }</pre>
     *
     * @return {@code true} if {@code length() == 0}; {@code false} otherwise
     * @see #length()
     */
    public boolean isEmpty() {
        return elements.length == 0;
    }

    /**
     * Returns the number of elements. The length is fixed even for a view created with
     * {@link #unsafeWrap(int[])}.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ImmutableIntArray.of(1, 2, 3).length();   // returns 3
     * ImmutableIntArray.empty().length();       // returns 0
     * }</pre>
     *
     * @return the number of elements in this array; {@code 0} if empty
     * @see #isEmpty()
     */
    public int length() {
        return elements.length;
    }

    /**
     * Returns {@code true} if this array contains the specified {@code value}.
     * Searches from the start of this array, stopping at the first matching element.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ImmutableIntArray array = ImmutableIntArray.of(-5, 0, 5);
     * array.contains(-5);                       // returns true
     * array.contains(1);                        // returns false
     * ImmutableIntArray.empty().contains(1);    // returns false
     * }</pre>
     *
     * @param value the value to search for
     * @return {@code true} if at least one element equals {@code value}
     * @see #indexOf(int)
     * @see #lastIndexOf(int)
     */
    public boolean contains(final int value) {
        return indexOf(value) >= 0;
    }

    /**
     * Returns the zero-based index of the first occurrence of {@code value} in this array,
     * or {@code -1} if this array does not contain {@code value}.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ImmutableIntArray array = ImmutableIntArray.of(10, 20, 30, 20);
     * array.indexOf(20);                       // returns 1
     * array.indexOf(99);                       // returns -1
     * ImmutableIntArray.empty().indexOf(10);   // returns -1
     * }</pre>
     *
     * @param value the value to search for
     * @return the index of the first occurrence of {@code value}, or {@code -1} if absent
     * @see #lastIndexOf(int)
     * @see #contains(int)
     */
    public int indexOf(final int value) {
        final int[] a = elements;

        for (int i = 0, len = a.length; i < len; i++) {
            if (a[i] == value) {
                return i;
            }
        }

        return -1;
    }

    /**
     * Returns the zero-based index of the last occurrence of {@code value} in this array,
     * or {@code -1} if this array does not contain {@code value}.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ImmutableIntArray array = ImmutableIntArray.of(10, 20, 30, 20);
     * array.lastIndexOf(20);                       // returns 3
     * array.lastIndexOf(99);                       // returns -1
     * ImmutableIntArray.empty().lastIndexOf(10);   // returns -1
     * }</pre>
     *
     * @param value the value to search for
     * @return the index of the last occurrence of {@code value}, or {@code -1} if absent
     * @see #indexOf(int)
     * @see #contains(int)
     */
    public int lastIndexOf(final int value) {
        final int[] a = elements;

        for (int i = a.length - 1; i >= 0; i--) {
            if (a[i] == value) {
                return i;
            }
        }

        return -1;
    }

    /**
     * Returns the minimum value among all elements in this array.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * // Basic: minimum of a multi-element array
     * ImmutableIntArray array = ImmutableIntArray.of(3, 1, 4, 1, 5);
     * array.min();   // returns 1
     *
     * // Basic: single-element array - the only element is the minimum
     * ImmutableIntArray single = ImmutableIntArray.of(42);
     * single.min();   // returns 42
     *
     * // Edge: all-negative values
     * ImmutableIntArray neg = ImmutableIntArray.of(-3, -1, -4);
     * neg.min();   // returns -4
     *
     * // Edge: empty array throws NoSuchElementException
     * ImmutableIntArray empty = ImmutableIntArray.empty();
     * empty.min();   // throws NoSuchElementException
     * }</pre>
     *
     * @return the minimum int value in this array
     * @throws NoSuchElementException if this array is empty
     * @see #max()
     * @see #sum()
     * @see #sumToLong()
     * @see #average()
     */
    public int min() throws NoSuchElementException {
        final int[] a = elements;
        final int len = a.length;

        if (len == 0) {
            throw new NoSuchElementException("ImmutableIntArray is empty");
        }

        if (len >= GROUPED_EXTREMA_THRESHOLD) {
            int m0 = a[0];
            int m1 = a[1];
            int m2 = a[2];
            int m3 = a[3];
            int m4 = a[4];
            int m5 = a[5];
            int m6 = a[6];
            int m7 = a[7];
            int i = 8;
            final int limit = len - 7;

            for (; i < limit; i += 8) {
                m0 = Math.min(m0, a[i]);
                m1 = Math.min(m1, a[i + 1]);
                m2 = Math.min(m2, a[i + 2]);
                m3 = Math.min(m3, a[i + 3]);
                m4 = Math.min(m4, a[i + 4]);
                m5 = Math.min(m5, a[i + 5]);
                m6 = Math.min(m6, a[i + 6]);
                m7 = Math.min(m7, a[i + 7]);
            }

            int min = Math.min(Math.min(Math.min(m0, m1), Math.min(m2, m3)), Math.min(Math.min(m4, m5), Math.min(m6, m7)));

            for (; i < len; i++) {
                min = Math.min(min, a[i]);
            }

            return min;
        }

        int min = a[0];

        for (int i = 1; i < len; i++) {
            min = Math.min(min, a[i]);
        }

        return min;
    }

    /**
     * Returns the maximum value among all elements in this array.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * // Basic: maximum of a multi-element array
     * ImmutableIntArray array = ImmutableIntArray.of(3, 1, 4, 1, 5);
     * array.max();   // returns 5
     *
     * // Basic: single-element array - the only element is the maximum
     * ImmutableIntArray single = ImmutableIntArray.of(-7);
     * single.max();   // returns -7
     *
     * // Edge: all-negative values
     * ImmutableIntArray neg = ImmutableIntArray.of(-3, -1, -4);
     * neg.max();   // returns -1
     *
     * // Edge: empty array throws NoSuchElementException
     * ImmutableIntArray empty = ImmutableIntArray.empty();
     * empty.max();   // throws NoSuchElementException
     * }</pre>
     *
     * @return the maximum int value in this array
     * @throws NoSuchElementException if this array is empty
     * @see #min()
     * @see #sum()
     * @see #sumToLong()
     * @see #average()
     */
    public int max() throws NoSuchElementException {
        final int[] a = elements;
        final int len = a.length;

        if (len == 0) {
            throw new NoSuchElementException("ImmutableIntArray is empty");
        }

        if (len >= GROUPED_EXTREMA_THRESHOLD) {
            int m0 = a[0];
            int m1 = a[1];
            int m2 = a[2];
            int m3 = a[3];
            int m4 = a[4];
            int m5 = a[5];
            int m6 = a[6];
            int m7 = a[7];
            int i = 8;
            final int limit = len - 7;

            for (; i < limit; i += 8) {
                m0 = Math.max(m0, a[i]);
                m1 = Math.max(m1, a[i + 1]);
                m2 = Math.max(m2, a[i + 2]);
                m3 = Math.max(m3, a[i + 3]);
                m4 = Math.max(m4, a[i + 4]);
                m5 = Math.max(m5, a[i + 5]);
                m6 = Math.max(m6, a[i + 6]);
                m7 = Math.max(m7, a[i + 7]);
            }

            int max = Math.max(Math.max(Math.max(m0, m1), Math.max(m2, m3)), Math.max(Math.max(m4, m5), Math.max(m6, m7)));

            for (; i < len; i++) {
                max = Math.max(max, a[i]);
            }

            return max;
        }

        int max = a[0];

        for (int i = 1; i < len; i++) {
            max = Math.max(max, a[i]);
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
     * <p>Use {@link #sumToLong()} if the total may fall outside the {@code int} range.</p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * // Basic: sum of positive elements
     * ImmutableIntArray array = ImmutableIntArray.of(1, 2, 3, 4);
     * array.sum();   // returns 10
     *
     * // Basic: single-element sum equals that element
     * ImmutableIntArray single = ImmutableIntArray.of(100);
     * single.sum();   // returns 100
     *
     * // Edge: empty array returns 0 (no exception)
     * ImmutableIntArray empty = ImmutableIntArray.empty();
     * empty.sum();   // returns 0
     *
     * // Edge: negative elements are summed correctly
     * ImmutableIntArray neg = ImmutableIntArray.of(-1, -2, -3);
     * neg.sum();   // returns -6
     *
     * // Edge: sum overflow throws ArithmeticException
     * ImmutableIntArray overflow = ImmutableIntArray.of(Integer.MAX_VALUE, 1);
     * overflow.sum();   // throws ArithmeticException
     * }</pre>
     *
     * @return the sum of all elements in this array as an {@code int}, or {@code 0} if empty
     * @throws ArithmeticException if the final sum is outside the {@code int} range
     * @see #sumToLong()
     * @see #average()
     * @see #min()
     * @see #max()
     */
    public int sum() throws ArithmeticException {
        return Math.toIntExact(sumToLong());
    }

    /**
     * Returns the exact sum of the elements as a {@code long}. Every possible Java
     * {@code int[]} has fewer than 2<sup>31</sup> elements, each of magnitude at most
     * 2<sup>31</sup>, so the total always fits.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ImmutableIntArray values = ImmutableIntArray.copyOf(new int[] {Integer.MAX_VALUE, 1});
     * values.sumToLong();   // returns 2147483648L
     * }</pre>
     *
     * @return the exact total, or zero if empty
     * @see #sum()
     * @see #average()
     */
    public long sumToLong() {
        long total = 0L;

        for (final int element : elements) {
            total += element;
        }

        return total;
    }

    /**
     * Returns the arithmetic mean of all elements in this array as an Abacus {@link OptionalDouble}.
     *
     * <p>The mean is represented as a {@code double}, including any fractional part. The optional
     * distinguishes an empty array from a non-empty array whose mean is zero.</p>
     *
     * <p>Unlike {@link #sum()}, this method still returns a mean when the final sum exceeds the
     * {@code int} range: the total is accumulated exactly in a {@code long}, and the result is the {@code double}
     * nearest to the true mean, even when the total exceeds 2<sup>53</sup> in magnitude.
     * Ties round to the value with an even significand.</p>
     *
     * <p>Unlike {@link #min()} and {@link #max()}, this method does not throw on an empty array;
     * it returns an empty {@link OptionalDouble} instead.</p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * // Basic: fractional average
     * ImmutableIntArray array = ImmutableIntArray.of(1, 2, 3, 4);
     * array.average();   // returns OptionalDouble.of(2.5)
     *
     * // Basic: whole-number average
     * ImmutableIntArray even = ImmutableIntArray.of(2, 4, 6);
     * even.average();   // returns OptionalDouble.of(4.0)
     *
     * // Edge: empty array returns an empty OptionalDouble (no exception)
     * ImmutableIntArray empty = ImmutableIntArray.empty();
     * empty.average();   // returns OptionalDouble.empty()
     *
     * // Edge: single-element average equals that element as double
     * ImmutableIntArray single = ImmutableIntArray.of(10);
     * single.average();   // returns OptionalDouble.of(10.0)
     * }</pre>
     *
     * @return the average of all elements in this array as an {@link OptionalDouble}, or an empty {@link OptionalDouble} if empty
     * @see #sum()
     * @see #sumToLong()
     * @see #min()
     * @see #max()
     */
    public OptionalDouble average() {
        final int len = elements.length;

        if (len == 0) {
            return OptionalDouble.empty();
        }

        final long total = sumToLong();
        // When len <= 2^22, |total| <= 2^22 * 2^31 = 2^53, so both total and len convert exactly to double.
        return OptionalDouble.of(len <= (1 << 22) ? (double) total / len : IntegralMean.of(total, len));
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
     * ImmutableIntArray array = ImmutableIntArray.of(5, 10, 15, 20);
     *
     * // Basic: access by various valid indices
     * array.get(0);                    // returns 5
     * array.get(1);                    // returns 10
     * array.get(array.length() - 1);   // returns 20
     *
     * // Basic: access last element of single-element array
     * ImmutableIntArray single = ImmutableIntArray.of(42);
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
     * ImmutableIntArray array = ImmutableIntArray.of(1, 2, 3, 4, 5);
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
     * ImmutableIntArray empty = ImmutableIntArray.empty();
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

        for (final int element : elements) {
            action.accept(element);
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
     * ImmutableIntArray array = ImmutableIntArray.of(10, 20, 30);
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
     * ImmutableIntArray empty = ImmutableIntArray.empty();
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

        final int[] a = elements;

        for (int i = 0, len = a.length; i < len; i++) {
            action.accept(i, a[i]);
        }
    }

    /**
     * Returns an Abacus {@link IntStream} over the current elements of this array.
     *
     * <p>Each call creates a fresh, single-use stream in index order, even for an empty array.
     * Closing one stream has no effect on other streams from this wrapper.</p>
     *
     * <p>The stream reads the backing array directly. Changes to a source supplied to
     * {@link #unsafeWrap(int[])} may be visible before or during traversal.
     * Use {@link #toArray()} to take a snapshot without creating a stream.</p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ImmutableIntArray array = ImmutableIntArray.of(1, 2, 3, 4, 5);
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
     * ImmutableIntArray empty = ImmutableIntArray.empty();
     * empty.stream().sum();   // returns 0
     * }</pre>
     *
     * @return an IntStream containing all elements of this ImmutableIntArray in order
     */
    public IntStream stream() {
        return IntStream.of(elements);
    }

    /**
     * Copies all current elements into a new array in index order.
     * The result is independent of the backing array, even for {@link #unsafeWrap(int[])}.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * int[] source = {10, 20};
     * ImmutableIntArray view = ImmutableIntArray.unsafeWrap(source);
     * int[] copy = view.toArray();
     * copy[0] = -1;
     * assert view.get(0) == 10;
     * source[1] = 30;
     * assert copy[1] == 20;
     * }</pre>
     *
     * @return a newly allocated array, including when this wrapper is empty
     * @see #toList()
     * @see #copyOfRange(int, int)
     * @see #copyOf(int[])
     */
    public int[] toArray() {
        return elements.clone();
    }

    /**
     * Copies all current elements into a new mutable {@link IntList} in index order.
     * Modifying the returned list does not affect this wrapper.
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ImmutableIntArray values = ImmutableIntArray.of(10, 20, 30);
     * IntList list = values.toList();
     * list.add(40);   // appends to the independent list
     * assert values.length() == 3;
     * assert list.size() == 4;
     * }</pre>
     *
     * @return a new mutable {@link IntList} containing all elements of this array
     * @see #toArray()
     */
    public IntList toList() {
        return elements.length == 0 ? new IntList() : IntList.of(elements.clone());
    }

    /**
     * Returns an ImmutableIntArray containing the elements in the specified range.
     *
     * <p>The half-open range {@code [fromIndex, toIndex)} is copied even when it spans
     * the entire backing array. Equal endpoints return the shared empty instance, including when
     * both equal {@link #length()}. The result is never padded.
     * To obtain the same range as a plain {@code int[]}, use {@link #copyOfRange(int, int)} instead.</p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ImmutableIntArray array = ImmutableIntArray.of(10, 20, 30, 40, 50);
     * ImmutableIntArray middle = array.subArray(1, 4);
     * middle.toString();      // returns "[20, 30, 40]"
     * array.subArray(2, 2);   // returns an empty ImmutableIntArray
     * }</pre>
     *
     * @param fromIndex the starting index (inclusive), must be {@code >= 0}
     * @param toIndex the ending index (exclusive), must be {@code <= length()}
     * @return an ImmutableIntArray containing the elements in {@code [fromIndex, toIndex)}, or the shared empty instance if {@code fromIndex == toIndex}
     * @throws IndexOutOfBoundsException if {@code fromIndex < 0}, {@code toIndex > length()},
     *                                   or {@code fromIndex > toIndex}
     * @see #copyOf(int[], int, int)
     * @see #copyOfRange(int, int)
     */
    public ImmutableIntArray subArray(final int fromIndex, final int toIndex) throws IndexOutOfBoundsException {
        N.checkFromToIndex(fromIndex, toIndex, elements.length);

        final int len = toIndex - fromIndex;

        if (len == 0) {
            return EMPTY;
        }

        // Even a full-range snapshot must detach from arrays retained by unsafeWrap.
        final int[] copy = new int[len];
        System.arraycopy(elements, fromIndex, copy, 0, len);
        return new ImmutableIntArray(copy);
    }

    /**
     * Returns a new int array containing a copy of the elements in the specified range.
     *
     * <p>The half-open range {@code [fromIndex, toIndex)} must fit within this array.
     * An end index beyond {@link #length()} is rejected, so the result is never padded.
     * Use {@link #subArray(int, int)} for an {@code ImmutableIntArray} containing the same range.</p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ImmutableIntArray array = ImmutableIntArray.of(10, 20, 30, 40, 50);
     * array.copyOfRange(1, 4);    // returns {20, 30, 40}
     * array.copyOfRange(2, 2);    // returns {}
     * array.copyOfRange(0, 10);   // throws IndexOutOfBoundsException
     * }</pre>
     *
     * @param fromIndex the starting index (inclusive), must be {@code >= 0}
     * @param toIndex the ending index (exclusive), must be {@code <= length()}
     * @return a newly allocated int array containing the elements in {@code [fromIndex, toIndex)}
     * @throws IndexOutOfBoundsException if {@code fromIndex < 0}, {@code toIndex > length()},
     *                                   or {@code fromIndex > toIndex}
     * @see #subArray(int, int)
     * @see #toArray()
     */
    public int[] copyOfRange(final int fromIndex, final int toIndex) throws IndexOutOfBoundsException {
        N.checkFromToIndex(fromIndex, toIndex, elements.length);

        final int len = toIndex - fromIndex;

        if (len == 0) {
            return new int[0];
        }

        final int[] copy = new int[len];
        System.arraycopy(elements, fromIndex, copy, 0, len);
        return copy;
    }

    /**
     * Computes the hash of the current elements using {@link java.util.Arrays#hashCode(int[])}.
     * Equal arrays have the same hash code. Unequal arrays can also share a hash code.
     *
     * <p>Changing the source of an {@link #unsafeWrap(int[])} view can change its hash code
     * and make lookups in a {@link java.util.HashMap} or {@link java.util.HashSet} fail.
     * Use {@link #copyOf(int[])} to obtain a stable key.</p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * // Basic: two wrappers with the same contents have the same hash code
     * ImmutableIntArray array1 = ImmutableIntArray.of(1, 2, 3);
     * ImmutableIntArray array2 = ImmutableIntArray.copyOf(new int[] {1, 2, 3});
     * assert array1.hashCode() == array2.hashCode();
     *
     * // Basic: this reordered example has a different hash code
     * ImmutableIntArray reversed = ImmutableIntArray.of(3, 2, 1);
     * assert array1.hashCode() != reversed.hashCode();
     *
     * // Edge: two empty wrappers have the same hash code
     * ImmutableIntArray empty1 = ImmutableIntArray.empty();
     * ImmutableIntArray empty2 = ImmutableIntArray.copyOf(null);
     * assert empty1.hashCode() == empty2.hashCode();
     *
     * // A hash collision between unequal arrays
     * ImmutableIntArray left = ImmutableIntArray.of(0, 31);
     * ImmutableIntArray right = ImmutableIntArray.of(1, 0);
     * assert left.hashCode() == right.hashCode();
     * left.equals(right);   // returns false
     * }</pre>
     *
     * @return a hash code value for this ImmutableIntArray based on its contents
     * @see #equals(Object)
     * @see #unsafeWrap(int[])
     */
    @Override
    public int hashCode() {
        return java.util.Arrays.hashCode(elements);
    }

    /**
     * Compares two {@code ImmutableIntArray} instances by their current contents using
     * {@link java.util.Arrays#equals(int[], int[])}. A raw {@code int[]} always compares unequal.
     *
     * <p>Changing the source of an {@link #unsafeWrap(int[])} view can affect equality.
     * Use {@link #copyOf(int[])} or {@link #of(int...)} when equality must be stable.</p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * ImmutableIntArray array1 = ImmutableIntArray.of(1, 2, 3);
     * ImmutableIntArray array2 = ImmutableIntArray.copyOf(new int[] {1, 2, 3});
     * ImmutableIntArray array3 = ImmutableIntArray.of(1, 2, 4);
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
     * ImmutableIntArray shorter = ImmutableIntArray.of(1, 2);
     * array1.equals(shorter);   // returns false
     * }</pre>
     *
     * @param obj the object to compare with this ImmutableIntArray
     * @return {@code true} if the specified object is an ImmutableIntArray with the same elements
     *         in the same order; {@code false} otherwise
     * @see #hashCode()
     * @see #unsafeWrap(int[])
     */
    @Override
    public boolean equals(final Object obj) {
        return this == obj || (obj instanceof ImmutableIntArray other && java.util.Arrays.equals(elements, other.elements));
    }

    /**
     * Returns a string representation of this ImmutableIntArray.
     *
     * <p>The string representation consists of the array elements enclosed in square brackets
     * ({@code "[]"}) and separated by commas and spaces ({@code ", "}). This format is
     * consistent with {@link java.util.Arrays#toString(int[])} and provides a human-readable
     * representation of the array contents.</p>
     *
     * <p>If another thread changes an array shared through {@link #unsafeWrap(int[])}, the
     * result may contain values observed at different times. Use {@link #copyOf(int[])} before
     * sharing the array when the representation must remain stable.</p>
     *
     * <p><b>Usage Examples:</b></p>
     * <pre>{@code
     * // Basic: multi-element array
     * ImmutableIntArray array = ImmutableIntArray.of(1, 2, 3);
     * array.toString();   // returns "[1, 2, 3]"
     *
     * // Basic: array with negative values
     * ImmutableIntArray neg = ImmutableIntArray.of(-1, 0, 1);
     * neg.toString();   // returns "[-1, 0, 1]"
     *
     * // Edge: empty array
     * ImmutableIntArray empty = ImmutableIntArray.empty();
     * empty.toString();   // returns "[]"
     *
     * // Edge: single-element array
     * ImmutableIntArray single = ImmutableIntArray.of(42);
     * single.toString();   // returns "[42]"
     * }</pre>
     *
     * @return a string representation of this ImmutableIntArray in the format {@code "[element1, element2, ...]"}
     */
    @Override
    public String toString() {
        return ArrayPrinter.formatInts(elements);
    }
}
