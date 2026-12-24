package com.landawn.abacus.util;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import com.landawn.abacus.util.stream.IntStream;

class ImmutableIntArrayTest {

    @Nested
    class EmptyTests {

        @Test
        void factoriesShareTheEmptySingleton() {
            assertSame(ImmutableIntArray.empty(), ImmutableIntArray.of());
            assertSame(ImmutableIntArray.empty(), ImmutableIntArray.of((int[]) null));
            assertSame(ImmutableIntArray.empty(), ImmutableIntArray.of(new int[0]));
            assertSame(ImmutableIntArray.empty(), ImmutableIntArray.copyOf(null));
            assertSame(ImmutableIntArray.empty(), ImmutableIntArray.unsafeWrap(null));
        }
    }

    @Nested
    class OfTests {

        @Test
        void snapshotsTheInputBeforeCallerMutation() {
            final int[] source = { 10, 20, 30 };
            final ImmutableIntArray array = ImmutableIntArray.of(source);
            source[0] = 999;

            assertEquals(3, array.length());
            assertArrayEquals(new int[] { 10, 20, 30 }, array.toArray());
            assertEquals(ImmutableIntArray.of(10, 20, 30), array);
            assertEquals(java.util.Arrays.hashCode(new int[] { 10, 20, 30 }), array.hashCode());
            assertEquals("[10, 20, 30]", array.toString());
        }
    }

    @Nested
    class UnsafeWrapTests {

        @Test
        void getReflectsChangesToTheFirstElement() {
            final int[] src = { 1, 2, 3 };
            final ImmutableIntArray array = ImmutableIntArray.unsafeWrap(src);

            src[0] = 99; // documented: unsafeWrap shares the backing array

            assertEquals(99, array.get(0), "unsafeWrap intentionally shares the backing array");
        }

        @Test
        void asMapKeyBecomesUnreachableAfterMutation() {
            final int[] backing = { 1, 2, 3 };
            final ImmutableIntArray key = ImmutableIntArray.unsafeWrap(backing);
            final java.util.Map<ImmutableIntArray, String> map = new java.util.HashMap<>();
            map.put(key, "v");

            backing[0] = 9;

            assertNull(map.get(key), "mutating the wrapped array strands the entry in its original bucket");
        }

        @Test
        void equalityFollowsCallerMutation() {
            final int[] backing = { 1, 2, 3 };
            final ImmutableIntArray a = ImmutableIntArray.unsafeWrap(backing);
            final ImmutableIntArray b = ImmutableIntArray.copyOf(new int[] { 1, 2, 3 });
            assertEquals(a, b);

            backing[0] = 9;

            assertNotEquals(a, b);
        }

        @Test
        void getObservesTheMiddleElementBeforeAndAfterMutation() {
            int[] data = new int[] { 10, 20, 30 };
            ImmutableIntArray array = ImmutableIntArray.unsafeWrap(data);
            assertEquals(20, array.get(1));

            data[1] = 99;
            assertEquals(99, array.get(1));
        }

        @Test
        void hashCodeFollowsCallerMutation() {
            final int[] backing = { 1, 2, 3 };
            final ImmutableIntArray wrapped = ImmutableIntArray.unsafeWrap(backing);
            final int before = wrapped.hashCode();

            backing[0] = 9;

            assertNotEquals(before, wrapped.hashCode(), "hash is content-derived, so it tracks the wrapped array");
        }

        @Test
        void mutationCanPreserveHashCode() {
            final int[] backing = { 0, 31 };
            final ImmutableIntArray wrapped = ImmutableIntArray.unsafeWrap(backing);
            final ImmutableIntArray original = ImmutableIntArray.copyOf(backing);

            backing[0] = 1;
            backing[1] = 0;

            assertNotEquals(original, wrapped);
            assertEquals(original.hashCode(), wrapped.hashCode());
        }

        @ParameterizedTest
        @NullAndEmptySource
        void nullOrEmptyReturnsEmptyValue(int[] input) {
            ImmutableIntArray array = ImmutableIntArray.unsafeWrap(input);

            assertTrue(array.isEmpty());
            assertEquals(0, array.length());
            assertArrayEquals(new int[0], array.stream().toArray());
        }

        @Test
        void preservesLengthAndEndpoints() {
            int[] data = { 1, 2, 3, 4, 5 };
            ImmutableIntArray immutable = ImmutableIntArray.unsafeWrap(data);

            assertEquals(5, immutable.length());
            assertEquals(1, immutable.get(0));
            assertEquals(5, immutable.get(4));
        }

        @Test
        void getReadsTheMiddleElement() {
            int[] data = new int[] { 10, 20, 30 };
            ImmutableIntArray array = ImmutableIntArray.unsafeWrap(data);
            assertEquals(20, array.get(1));
        }
    }

    @Nested
    class CopyOfTests {

        @Test
        void getKeepsTheOriginalValueAfterTheCallerOverwritesIt() {
            int[] data = { 10, 20, 30 };
            ImmutableIntArray array = ImmutableIntArray.copyOf(data);
            assertEquals(10, array.get(0));

            data[0] = 99;
            assertEquals(10, array.get(0));
        }

        @Test
        void asMapKeyStaysReachable() {
            final int[] backing = { 1, 2, 3 };
            final ImmutableIntArray key = ImmutableIntArray.copyOf(backing);
            final java.util.Map<ImmutableIntArray, String> map = new java.util.HashMap<>();
            map.put(key, "v");

            backing[0] = 9;

            assertEquals("v", map.get(key));
        }

        @Test
        void changingTheSourceLeavesTheFirstElementIntact() {
            int[] data = { 1, 2, 3 };
            ImmutableIntArray immutable = ImmutableIntArray.copyOf(data);

            // Modify original array
            data[0] = 99;

            // The immutable array is not affected (defensive copy was made)
            assertEquals(1, immutable.get(0));
        }

        @Test
        void sourceMutationPreservesHashAndFullRange() {
            final int[] backing = { 1, 2, 3 };
            final ImmutableIntArray snapshot = ImmutableIntArray.copyOf(backing);
            final int before = snapshot.hashCode();

            backing[0] = 9;

            assertEquals(before, snapshot.hashCode());
            assertArrayEquals(new int[] { 1, 2, 3 }, snapshot.copyOfRange(0, snapshot.length()));
        }

        @Test
        void largeSnapshotPreservesEndpointsAndMiddleAfterMutation() {
            int[] data = new int[10000];
            for (int i = 0; i < data.length; i++) {
                data[i] = i;
            }

            ImmutableIntArray immutable = ImmutableIntArray.copyOf(data);

            assertEquals(10000, immutable.length());
            assertEquals(0, immutable.get(0));
            assertEquals(9999, immutable.get(9999));

            // Modify original to ensure copy was made
            data[5000] = -1;
            assertEquals(5000, immutable.get(5000));
        }

        @Test
        void largeInputPreservesValuesAndTraversal() {
            int size = 100000;
            int[] data = new int[size];
            for (int i = 0; i < size; i++) {
                data[i] = i;
            }

            ImmutableIntArray array = ImmutableIntArray.copyOf(data);

            assertEquals(size, array.length());
            assertEquals(0, array.get(0));
            assertEquals(size - 1, array.get(size - 1));

            // Test stream on large array
            long sum = array.stream().filter(v -> v % 2 == 0).count();
            assertEquals(size / 2, sum);
        }

        @ParameterizedTest
        @NullAndEmptySource
        void nullOrEmptyReturnsEmptyValue(int[] input) {
            ImmutableIntArray array = ImmutableIntArray.copyOf(input);

            assertTrue(array.isEmpty());
            assertEquals(0, array.length());
            assertArrayEquals(new int[0], array.stream().toArray());
        }

        @Test
        void preservesLengthAndEndpoints() {
            int[] data = { 10, 20, 30 };
            ImmutableIntArray immutable = ImmutableIntArray.copyOf(data);

            assertEquals(3, immutable.length());
            assertEquals(10, immutable.get(0));
            assertEquals(30, immutable.get(2));
        }

        @Test
        void getReadsTheMiddleElement() {
            int[] data = { 1, 2, 3, 4, 5 };
            ImmutableIntArray immutable = ImmutableIntArray.copyOf(data);
            assertEquals(3, immutable.get(2));
        }

        @Test
        void overwritingBothEndsOfTheSourceLeavesTheSnapshotIntact() {
            int[] data = { 1, 2, 3, 4, 5 };
            ImmutableIntArray array = ImmutableIntArray.copyOf(data);

            // Modify original
            data[0] = 999;
            data[4] = -999;

            // Array should remain unchanged
            assertEquals(1, array.get(0));
            assertEquals(5, array.get(4));
        }

        @Test
        void clearingTheSourceLeavesTheFullRangeIntact() {
            final int[] src = { 1, 2, 3, 4, 5 };
            final ImmutableIntArray array = ImmutableIntArray.copyOf(src);

            java.util.Arrays.fill(src, 0); // mutate the source after copying

            assertArrayEquals(new int[] { 1, 2, 3, 4, 5 }, array.copyOfRange(0, array.length()), "copyOf must take a defensive snapshot");
        }

        @Test
        void rangeSnapshotsMatchSubArraysAndStayIndependent() {
            final int[] source = { Integer.MIN_VALUE, -1, 0, 4, Integer.MAX_VALUE };
            final ImmutableIntArray whole = ImmutableIntArray.copyOf(source);

            for (int from = 0; from <= source.length; from++) {
                for (int to = from; to <= source.length; to++) {
                    final ImmutableIntArray part = ImmutableIntArray.copyOf(source, from, to);
                    assertEquals(whole.subArray(from, to), part);
                    assertArrayEquals(java.util.Arrays.copyOfRange(source, from, to), part.toArray());
                }
            }

            final ImmutableIntArray middle = ImmutableIntArray.copyOf(source, 1, 4);
            final ImmutableIntArray full = ImmutableIntArray.copyOf(source, 0, source.length);
            java.util.Arrays.fill(source, 42);
            assertArrayEquals(new int[] { -1, 0, 4 }, middle.toArray());
            assertEquals(whole, full);
        }

        @ParameterizedTest
        @NullAndEmptySource
        void emptySourcesAllowOnlyTheEmptyRangeAtZero(int[] source) {
            assertSame(ImmutableIntArray.copyOf(source), ImmutableIntArray.copyOf(source, 0, 0));
            assertThrows(IndexOutOfBoundsException.class, () -> ImmutableIntArray.copyOf(source, -1, 0));
            assertThrows(IndexOutOfBoundsException.class, () -> ImmutableIntArray.copyOf(source, 0, 1));
            assertThrows(IndexOutOfBoundsException.class, () -> ImmutableIntArray.copyOf(source, 1, 1));
        }

        @Test
        void rangeSnapshotsRejectReversedOrOutOfBoundsRangesWithoutPadding() {
            final int[] source = { 1, 2, 3 };
            assertThrows(IndexOutOfBoundsException.class, () -> ImmutableIntArray.copyOf(source, 2, 1));
            assertThrows(IndexOutOfBoundsException.class, () -> ImmutableIntArray.copyOf(source, -1, 3));
            assertThrows(IndexOutOfBoundsException.class, () -> ImmutableIntArray.copyOf(source, 0, 4));
            assertThrows(IndexOutOfBoundsException.class, () -> ImmutableIntArray.copyOf(source, 4, 4));
            assertThrows(IndexOutOfBoundsException.class, () -> ImmutableIntArray.copyOf(source, Integer.MIN_VALUE, Integer.MAX_VALUE));
        }
    }

    @Nested
    class IsEmptyTests {

        @Test
        void onlyNullAndZeroLengthInputsAreEmpty() {
            ImmutableIntArray empty = ImmutableIntArray.unsafeWrap(new int[0]);
            assertTrue(empty.isEmpty());

            ImmutableIntArray nonEmpty = ImmutableIntArray.unsafeWrap(new int[] { 1, 2, 3 });
            assertFalse(nonEmpty.isEmpty());

            ImmutableIntArray fromNull = ImmutableIntArray.unsafeWrap(null);
            assertTrue(fromNull.isEmpty());
        }

        @Test
        void multipleElementsAreNotEmpty() {
            ImmutableIntArray array = ImmutableIntArray.unsafeWrap(new int[] { 1, 2, 3 });
            assertFalse(array.isEmpty());
        }

        @Test
        void singleElementIsNotEmpty() {
            ImmutableIntArray array = ImmutableIntArray.unsafeWrap(new int[] { 42 });
            assertFalse(array.isEmpty());
        }
    }

    @Nested
    class LengthTests {

        @ParameterizedTest
        @MethodSource("lengths")
        void reportsTheBackingArrayLength(int[] input, int expected) {
            assertEquals(expected, ImmutableIntArray.unsafeWrap(input).length());
        }

        private static Stream<Arguments> lengths() {
            return Stream.of(Arguments.of(new int[] { 1, 2, 3 }, 3), Arguments.of(new int[100], 100), Arguments.of(new int[] { 42 }, 1));
        }
    }

    @Nested
    class ContainsTests {

        @Test
        void findsTheMiddleValueAndRejectsMissingValuesInPopulatedAndEmptyArrays() {
            ImmutableIntArray array = ImmutableIntArray.unsafeWrap(new int[] { 10, 20, 30, 40, 50 });
            assertTrue(array.contains(30));
            assertFalse(array.contains(99));

            ImmutableIntArray emptyArr = ImmutableIntArray.unsafeWrap(new int[0]);
            assertFalse(emptyArr.contains(1));
        }

        @Test
        void findsBothIntegerLimitsAndZero() {
            ImmutableIntArray array = ImmutableIntArray.unsafeWrap(new int[] { Integer.MIN_VALUE, 0, Integer.MAX_VALUE });
            assertTrue(array.contains(Integer.MIN_VALUE));
            assertTrue(array.contains(0));
            assertTrue(array.contains(Integer.MAX_VALUE));
        }

        @Test
        void emptyArrayContainsNeitherOneNorZero() {
            ImmutableIntArray array = ImmutableIntArray.unsafeWrap(new int[0]);
            assertFalse(array.contains(1));
            assertFalse(array.contains(0));
        }

        @Test
        void singletonContainsOnlyItsElement() {
            ImmutableIntArray array = ImmutableIntArray.unsafeWrap(new int[] { 42 });
            assertTrue(array.contains(42));
            assertFalse(array.contains(43));
        }

        @Test
        void rejectsValuesOutsideTheArray() {
            ImmutableIntArray array = ImmutableIntArray.unsafeWrap(new int[] { 10, 20, 30, 40, 50 });
            assertFalse(array.contains(99));
            assertFalse(array.contains(0));
            assertFalse(array.contains(-1));
        }

        @Test
        void findsFirstMiddleAndLastValues() {
            ImmutableIntArray array = ImmutableIntArray.unsafeWrap(new int[] { 10, 20, 30, 40, 50 });
            assertTrue(array.contains(30));
            assertTrue(array.contains(10));
            assertTrue(array.contains(50));
        }
    }

    @Nested
    class IndexOfTests {

        @Test
        void returnsTheFirstMatchOrMinusOne() {
            assertEquals(-1, ImmutableIntArray.empty().indexOf(1));

            final ImmutableIntArray array = ImmutableIntArray.of(5, 10, 5, 20, 5);
            assertEquals(0, array.indexOf(5));
            assertEquals(1, array.indexOf(10));
            assertEquals(-1, array.indexOf(99));
        }
    }

    @Nested
    class LastIndexOfTests {

        @Test
        void returnsTheLastMatchOrMinusOne() {
            assertEquals(-1, ImmutableIntArray.empty().lastIndexOf(1));

            final ImmutableIntArray array = ImmutableIntArray.of(5, 10, 5, 20, 5);
            assertEquals(4, array.lastIndexOf(5));
            assertEquals(1, array.lastIndexOf(10));
            assertEquals(-1, array.lastIndexOf(99));
        }
    }

    @Nested
    class MinTests {

        @ParameterizedTest
        @MethodSource("minima")
        void returnsTheSmallestElement(int[] input, int expected) {
            assertEquals(expected, ImmutableIntArray.unsafeWrap(input).min());
        }

        private static Stream<Arguments> minima() {
            return Stream.of(Arguments.of(new int[] { -5, -10, -1, -100 }, -100),
                    Arguments.of(new int[] { Integer.MAX_VALUE, 0, Integer.MIN_VALUE }, Integer.MIN_VALUE), Arguments.of(new int[] { 42 }, 42),
                    Arguments.of(new int[] { 3, 1, 4, 1, 5, 9, 2, 6 }, 1));
        }

        @ParameterizedTest
        @NullAndEmptySource
        void nullAndEmptyInputsHaveNoMinimum(int[] input) {
            final ImmutableIntArray empty = ImmutableIntArray.unsafeWrap(input);
            assertThrows(NoSuchElementException.class, empty::min);
        }
    }

    @Nested
    class MaxTests {

        @ParameterizedTest
        @MethodSource("maxima")
        void returnsTheLargestElement(int[] input, int expected) {
            assertEquals(expected, ImmutableIntArray.unsafeWrap(input).max());
        }

        private static Stream<Arguments> maxima() {
            return Stream.of(Arguments.of(new int[] { -5, -10, -1, -100 }, -1),
                    Arguments.of(new int[] { Integer.MIN_VALUE, 0, Integer.MAX_VALUE }, Integer.MAX_VALUE), Arguments.of(new int[] { 42 }, 42),
                    Arguments.of(new int[] { 3, 1, 4, 1, 5, 9, 2, 6 }, 9));
        }

        @ParameterizedTest
        @NullAndEmptySource
        void nullAndEmptyInputsHaveNoMaximum(int[] input) {
            final ImmutableIntArray empty = ImmutableIntArray.unsafeWrap(input);
            assertThrows(NoSuchElementException.class, empty::max);
        }
    }

    @Nested
    class ExtremaTests {

        @ParameterizedTest
        @ValueSource(ints = { 63, 64, 65, 66, 67, 68 })
        void minAndMaxFindExtremaAtEveryPosition(final int length) {
            final int[] data = new int[length];
            final ImmutableIntArray view = ImmutableIntArray.unsafeWrap(data);

            for (int i = 0; i < length; i++) {
                final int next = (i + 1) % length;
                data[i] = Integer.MIN_VALUE;
                data[next] = Integer.MAX_VALUE;
                assertEquals(Integer.MIN_VALUE, view.min());
                assertEquals(Integer.MAX_VALUE, view.max());
                data[i] = data[next] = 0;
            }
        }
    }

    @Nested
    class SumTests {

        @ParameterizedTest
        @MethodSource("sums")
        void sumsAllElements(int[] input, int expected) {
            assertEquals(expected, ImmutableIntArray.unsafeWrap(input).sum());
        }

        private static Stream<Arguments> sums() {
            return Stream.of(Arguments.of(new int[] { -10, 5, -3, 8 }, 0), Arguments.of(new int[] { 42 }, 42), Arguments.of(new int[] { 1, 2, 3, 4, 5 }, 15));
        }

        @ParameterizedTest
        @NullAndEmptySource
        void nullAndEmptyInputsSumToZero(int[] input) {
            final ImmutableIntArray empty = ImmutableIntArray.unsafeWrap(input);
            assertEquals(0, empty.sum());
        }

        @Test
        void intermediateOverflowCanCancel() {
            assertEquals(Integer.MAX_VALUE, ImmutableIntArray.copyOf(new int[] { Integer.MAX_VALUE, 1, -1 }).sum());
            assertEquals(Integer.MIN_VALUE, ImmutableIntArray.copyOf(new int[] { Integer.MIN_VALUE, -1, 1 }).sum());
        }

        @Test
        void overflowThrows() {
            ImmutableIntArray array = ImmutableIntArray.unsafeWrap(new int[] { Integer.MAX_VALUE, 1 });
            assertThrows(ArithmeticException.class, array::sum);
        }
    }

    @Nested
    class SumToLongTests {

        @Test
        void sumToLongPreservesBothOverflowDirectionsAndTracksSharedStorage() {
            final int[] source = { Integer.MAX_VALUE, Integer.MAX_VALUE };
            final ImmutableIntArray wrapped = ImmutableIntArray.unsafeWrap(source);
            final ImmutableIntArray snapshot = ImmutableIntArray.copyOf(source);

            assertEquals(0L, ImmutableIntArray.copyOf(null).sumToLong());
            assertEquals(4_294_967_294L, wrapped.sumToLong());
            assertThrows(ArithmeticException.class, wrapped::sum);
            source[0] = Integer.MIN_VALUE;
            assertEquals(-1L, wrapped.sumToLong());
            source[1] = Integer.MIN_VALUE;
            assertEquals(-4_294_967_296L, wrapped.sumToLong());
            assertThrows(ArithmeticException.class, wrapped::sum);
            assertEquals(4_294_967_294L, snapshot.sumToLong());
        }
    }

    @Nested
    class AverageTests {

        @ParameterizedTest
        @MethodSource("averages")
        void computesTheMeanEvenWhenTheSumExceedsIntRange(int[] input, double expected) {
            assertEquals(expected, ImmutableIntArray.unsafeWrap(input).average().getAsDouble(), 0.0);
        }

        private static Stream<Arguments> averages() {
            return Stream.of(Arguments.of(new int[] { 7, 7, 7, 7, 7 }, 7.0), Arguments.of(new int[] { -2, -4, -6 }, -4.0),
                    Arguments.of(new int[] { Integer.MAX_VALUE, Integer.MAX_VALUE }, (double) Integer.MAX_VALUE), Arguments.of(new int[] { 42 }, 42.0),
                    Arguments.of(new int[] { 1, 2, 3, 4 }, 2.5));
        }

        @ParameterizedTest
        @NullAndEmptySource
        void nullAndEmptyInputsHaveNoAverage(int[] input) {
            final ImmutableIntArray empty = ImmutableIntArray.unsafeWrap(input);
            assertTrue(empty.average().isEmpty());
        }

        @Test
        void totalBeyondTwoToThe53IsCorrectlyRounded() {
            // The exact total 12,884,898,031,913,517 exceeds 2^53, so (double) total / n rounds twice and gives
            // 2.1474826474051447E9, one ulp away from the double nearest to the true mean.
            final int[] values = new int[6_000_001];
            java.util.Arrays.fill(values, 2_147_482_647);
            java.util.Arrays.fill(values, 0, 2_430_870, 2_147_482_648);

            assertEquals(2.147482647405145E9, ImmutableIntArray.unsafeWrap(values).average().getAsDouble(), 0.0);

            for (int i = 0; i < values.length; i++) {
                values[i] = -values[i];
            }

            assertEquals(-2.147482647405145E9, ImmutableIntArray.unsafeWrap(values).average().getAsDouble(), 0.0);

            // The fractional part of the magnitude now exceeds half an ulp, so round away from zero.
            values[0] -= 4;
            assertEquals(-2.1474826474051456E9, ImmutableIntArray.unsafeWrap(values).average().getAsDouble());
        }

        @Test
        void zeroMeanIsPresent() {
            final ImmutableIntArray balanced = ImmutableIntArray.copyOf(new int[] { -1, 1 });
            assertTrue(balanced.average().isPresent());
            assertEquals(0.0, balanced.average().getAsDouble());
        }
    }

    @Nested
    class GetTests {

        @Test
        void returnsBothIntegerLimitsAndZeroAtTheirOriginalIndices() {
            int[] data = { Integer.MAX_VALUE, Integer.MIN_VALUE, 0 };
            ImmutableIntArray array = ImmutableIntArray.unsafeWrap(data);

            assertEquals(Integer.MAX_VALUE, array.get(0));
            assertEquals(Integer.MIN_VALUE, array.get(1));
            assertEquals(0, array.get(2));
        }

        @Test
        void readsTheMiddleAndBothEndpoints() {
            ImmutableIntArray array = ImmutableIntArray.unsafeWrap(new int[] { 5, 10, 15, 20 });
            assertEquals(10, array.get(1));
            assertEquals(5, array.get(0));
            assertEquals(20, array.get(array.length() - 1));
        }

        @Test
        void emptyArrayRejectsIndexZero() {
            ImmutableIntArray immutable = ImmutableIntArray.unsafeWrap(new int[0]);

            assertThrows(IndexOutOfBoundsException.class, () -> immutable.get(0));
        }

        @Test
        void rejectsIndicesAtOrBeyondLength() {
            int[] data = { 1, 2, 3 };
            ImmutableIntArray immutable = ImmutableIntArray.unsafeWrap(data);

            assertThrows(IndexOutOfBoundsException.class, () -> immutable.get(3));
            assertThrows(IndexOutOfBoundsException.class, () -> immutable.get(100));
        }

        @Test
        void rejectsNegativeIndices() {
            int[] data = { 1, 2, 3 };
            ImmutableIntArray immutable = ImmutableIntArray.unsafeWrap(data);

            assertThrows(IndexOutOfBoundsException.class, () -> immutable.get(-1));
        }

        @Test
        void invalidIndicesPreserveTheArrayAccessExceptionType() {
            // By design, get(index) is a bare array access (no N.checkElementIndex call), so an
            // out-of-range index surfaces as ArrayIndexOutOfBoundsException.
            ImmutableIntArray immutable = ImmutableIntArray.unsafeWrap(new int[] { 1, 2, 3 });

            for (int badIndex : new int[] { -1, 3, 100 }) {
                assertThrows(ArrayIndexOutOfBoundsException.class, () -> immutable.get(badIndex));
            }
        }

        @Test
        void readsEveryValueInOrder() {
            int[] data = { 5, 10, 15, 20, 25 };
            ImmutableIntArray immutable = ImmutableIntArray.unsafeWrap(data);

            assertEquals(5, immutable.get(0));
            assertEquals(10, immutable.get(1));
            assertEquals(15, immutable.get(2));
            assertEquals(20, immutable.get(3));
            assertEquals(25, immutable.get(4));
        }
    }

    @Nested
    class ForEachTests {

        @Test
        void emptyArrayNeverCallsTheAction() {
            ImmutableIntArray immutable = ImmutableIntArray.unsafeWrap(new int[0]);

            List<Integer> result = new ArrayList<>();
            immutable.forEach(v -> result.add(v));

            assertEquals(0, result.size());
        }

        @Test
        void rejectsNullAction() {
            int[] data = { 1, 2, 3 };
            ImmutableIntArray immutable = ImmutableIntArray.unsafeWrap(data);

            assertThrows(IllegalArgumentException.class, () -> immutable.forEach(null));
        }

        @Test
        void visitsValuesInArrayOrder() {
            int[] data = { 10, 20, 30, 40, 50 };
            ImmutableIntArray immutable = ImmutableIntArray.unsafeWrap(data);

            List<Integer> result = new ArrayList<>();
            immutable.forEach(v -> result.add(v));

            for (int i = 0; i < data.length; i++) {
                assertEquals(data[i], result.get(i));
            }
        }

        @Test
        void propagatesCheckedExceptionAndStops() {
            final ImmutableIntArray array = ImmutableIntArray.copyOf(new int[] { 10, 20, 30 });
            final IOException failure = new IOException("stop at the second element");
            final List<Integer> visited = new ArrayList<>();

            assertSame(failure, assertThrows(IOException.class, () -> array.forEach(value -> {
                visited.add(value);
                if (value == 20) {
                    throw failure;
                }
            })));
            assertEquals(List.of(10, 20), visited);
        }

        @Test
        void visitsAllElementsFromFirstToLast() {
            int[] data = { 1, 2, 3, 4, 5 };
            ImmutableIntArray immutable = ImmutableIntArray.unsafeWrap(data);

            List<Integer> result = new ArrayList<>();
            immutable.forEach(v -> result.add(v));

            assertEquals(5, result.size());
            assertEquals(1, result.get(0));
            assertEquals(5, result.get(4));
        }

        @Test
        void accumulatesValuesInAnAtomicCounter() {
            int[] data = { 1, 2, 3, 4, 5 };
            ImmutableIntArray immutable = ImmutableIntArray.unsafeWrap(data);

            AtomicInteger sum = new AtomicInteger(0);
            immutable.forEach(v -> sum.addAndGet(v));

            assertEquals(15, sum.get());
        }

        @Test
        void accumulatesValuesInAnArrayCell() {
            ImmutableIntArray array = ImmutableIntArray.unsafeWrap(new int[] { 1, 2, 3, 4, 5 });
            int[] sum = { 0 };
            array.forEach(value -> sum[0] += value);
            assertEquals(15, sum[0]);
        }

        @Test
        void unsafeTraversalObservesChangedValuesWithinFixedBounds() {
            final int[] backing = { 1, 2, 3 };
            final ImmutableIntArray array = ImmutableIntArray.unsafeWrap(backing);
            final ImmutableIntArray snapshot = array.subArray(0, array.length());
            final int[] visited = new int[backing.length];
            final int[] nextIndex = { 0 };

            array.forEach(value -> {
                visited[nextIndex[0]++] = value;
                backing[1] = 20;
            });

            assertArrayEquals(new int[] { 1, 20, 3 }, visited);
            assertEquals(3, nextIndex[0]);
            assertEquals(3, array.length());
            assertFalse(array.isEmpty());
            assertTrue(array.contains(20));
            assertFalse(array.contains(2));

            array.forEachIndexed((index, value) -> {
                visited[index] = value;
                backing[2] = 30;
            });

            assertArrayEquals(new int[] { 1, 20, 30 }, visited);
            assertArrayEquals(new int[] { 1, 2, 3 }, snapshot.stream().toArray());
            assertEquals(1, array.min());
            assertEquals(30, array.max());
        }
    }

    @Nested
    class ForEachIndexedTests {

        @Test
        void emptyArrayNeverCallsTheAction() {
            ImmutableIntArray immutable = ImmutableIntArray.unsafeWrap(new int[0]);

            List<String> result = new ArrayList<>();
            immutable.forEachIndexed((index, value) -> result.add(index + ":" + value));

            assertEquals(0, result.size());
        }

        @Test
        void rejectsNullAction() {
            int[] data = { 1, 2, 3 };
            ImmutableIntArray immutable = ImmutableIntArray.unsafeWrap(data);

            assertThrows(IllegalArgumentException.class, () -> immutable.forEachIndexed(null));
        }

        @Test
        void visitsIndicesConsecutivelyFromZero() {
            int[] data = { 5, 10, 15, 20 };
            ImmutableIntArray immutable = ImmutableIntArray.unsafeWrap(data);

            AtomicInteger expectedIndex = new AtomicInteger(0);
            immutable.forEachIndexed((index, value) -> {
                assertEquals(expectedIndex.get(), index);
                expectedIndex.incrementAndGet();
            });
            assertEquals(data.length, expectedIndex.get());
        }

        @Test
        void propagatesCheckedExceptionAndStops() {
            final ImmutableIntArray array = ImmutableIntArray.copyOf(new int[] { 10, 20, 30 });
            final IOException failure = new IOException("stop at index one");
            final List<String> visited = new ArrayList<>();

            assertSame(failure, assertThrows(IOException.class, () -> array.forEachIndexed((index, value) -> {
                visited.add(index + ":" + value);
                if (index == 1) {
                    throw failure;
                }
            })));
            assertEquals(List.of("0:10", "1:20"), visited);
        }

        @Test
        void passesIndexBeforeValue() {
            int[] data = { 10, 20, 30 };
            ImmutableIntArray immutable = ImmutableIntArray.unsafeWrap(data);

            List<String> result = new ArrayList<>();
            immutable.forEachIndexed((index, value) -> result.add(index + ":" + value));

            assertEquals(3, result.size());
            assertEquals("0:10", result.get(0));
            assertEquals("1:20", result.get(1));
            assertEquals("2:30", result.get(2));
        }

        @Test
        void pairsEachIndexWithItsOriginalValue() {
            int[] data = { 100, 200, 300, 400 };
            ImmutableIntArray immutable = ImmutableIntArray.unsafeWrap(data);

            List<Integer> indices = new ArrayList<>();
            List<Integer> values = new ArrayList<>();
            immutable.forEachIndexed((index, value) -> {
                indices.add(index);
                values.add(value);
            });

            for (int i = 0; i < data.length; i++) {
                assertEquals(i, indices.get(i));
                assertEquals(data[i], values.get(i));
            }
        }
    }

    @Nested
    class StreamTests {

        @Test
        void streamsOpenedBeforeMutationRespectFactoryOwnership() {
            final int[] input = { 5, 3, 1 };
            final ImmutableIntArray snapshot = ImmutableIntArray.of(input);
            final ImmutableIntArray view = ImmutableIntArray.unsafeWrap(input);

            try (IntStream copied = snapshot.stream();
                 IntStream shared = view.stream()) {
                input[1] = 9;
                assertArrayEquals(new int[] { 5, 3, 1 }, copied.toArray());
                assertArrayEquals(new int[] { 5, 9, 1 }, shared.toArray());
            }
        }

        @Test
        void streamTransformsAndMutableExportsLeaveSnapshotsIntact() {
            final int[] source = { 4, -2, 7, 4, 0 };
            final ImmutableIntArray copy = ImmutableIntArray.copyOf(source);
            final int originalHash = copy.hashCode();
            final int[] exported = copy.stream().toArray();
            exported[0] = 100;
            final IntList values = copy.stream().toIntList();
            values.set(1, 200);
            final IntList rotated = copy.stream().rotated(1).toIntList();
            rotated.set(0, 300);

            assertArrayEquals(new int[] { -2, 0, 4, 4, 7 }, copy.stream().sorted().toArray());
            assertArrayEquals(new int[] { 0, 4, 7, -2, 4 }, copy.stream().reversed().toArray());
            assertEquals(4, copy.stream().kthLargest(2).getAsInt());
            assertEquals(originalHash, copy.hashCode());
            assertArrayEquals(source, copy.toArray());
        }

        @Test
        void emptyCopiesKeepIndependentStreamLifecycles() {
            final ImmutableIntArray first = ImmutableIntArray.copyOf(new int[0]);
            final ImmutableIntArray second = ImmutableIntArray.copyOf(new int[0]);
            assertEquals(first, second);
            assertEquals(first.hashCode(), second.hashCode());

            final var closedStream = first.stream();
            final var liveStream = first.stream();
            closedStream.close();

            assertEquals(0, liveStream.count());
            assertEquals(0, second.stream().count());
            assertEquals(0, first.sum());
            assertTrue(first.average().isEmpty());
            assertThrows(IllegalArgumentException.class, () -> first.forEach(null));
            assertThrows(IllegalArgumentException.class, () -> first.forEachIndexed(null));
        }

        @Test
        void copiedStreamIgnoresLaterSourceChanges() {
            final int[] src = { 1, 2, 3 };
            final ImmutableIntArray array = ImmutableIntArray.copyOf(src);

            java.util.Arrays.fill(src, 0); // mutate the source after copying

            assertArrayEquals(new int[] { 1, 2, 3 }, array.stream().toArray(), "stream over a copyOf snapshot must be isolated from the source");
        }

        @Test
        void wrappedStreamObservesSourceChanges() {
            final int[] src = { 1, 2, 3 };
            final ImmutableIntArray array = ImmutableIntArray.unsafeWrap(src);

            src[0] = 99; // documented: stream() is constructed directly over the backing array

            assertArrayEquals(new int[] { 99, 2, 3 }, array.stream().toArray(), "stream over an unsafeWrap view must observe source mutations");
        }

        @Test
        void emptyStreamHasZeroCount() {
            ImmutableIntArray immutable = ImmutableIntArray.unsafeWrap(new int[0]);

            IntStream stream = immutable.stream();

            assertEquals(0, stream.count());
        }

        @Test
        void countsEvenValues() {
            int[] data = { 1, 2, 3, 4, 5, 6, 7, 8, 9, 10 };
            ImmutableIntArray immutable = ImmutableIntArray.unsafeWrap(data);

            long count = immutable.stream().filter(v -> v % 2 == 0).count();

            assertEquals(5, count);
        }

        @Test
        void collectsEvenValuesInEncounterOrder() {
            ImmutableIntArray array = ImmutableIntArray.unsafeWrap(new int[] { 1, 2, 3, 4, 5 });

            int[] evens = array.stream().filter(x -> x % 2 == 0).toArray();
            assertArrayEquals(new int[] { 2, 4 }, evens);
        }

        @Test
        void independentLifecycleForEmptyAndNonEmptyArrays() {
            for (final int[] data : new int[][] { {}, { 3, 1, 2 } }) {
                final ImmutableIntArray immutable = ImmutableIntArray.copyOf(data);
                final IntStream first = immutable.stream();
                final IntStream second = immutable.stream();

                assertNotSame(first, second);
                first.close();
                assertThrows(IllegalStateException.class, first::count);
                assertArrayEquals(data, second.toArray());
                assertThrows(IllegalStateException.class, second::count);
                assertArrayEquals(data, immutable.stream().toArray());
            }
        }

        @Test
        void sumsDoubledValues() {
            int[] data = { 1, 2, 3, 4, 5 };
            ImmutableIntArray immutable = ImmutableIntArray.unsafeWrap(data);

            int sum = immutable.stream().map(v -> v * 2).sum();

            assertEquals(30, sum);
        }

        @Test
        void findsMinimumInsideUnsortedInput() {
            int[] data = { 30, 10, 50, 20, 40 };
            ImmutableIntArray immutable = ImmutableIntArray.unsafeWrap(data);

            int min = immutable.stream().min().orElse(0);

            assertEquals(10, min);
        }

        @Test
        void sortsDescendingInputIntoAscendingOrder() {
            int[] data = { 5, 4, 3, 2, 1 };
            ImmutableIntArray immutable = ImmutableIntArray.unsafeWrap(data);

            int[] result = immutable.stream().sorted().toArray();

            assertArrayEquals(new int[] { 1, 2, 3, 4, 5 }, result);
        }

        @Test
        void sumsEveryValue() {
            int[] data = { 1, 2, 3, 4, 5 };
            ImmutableIntArray immutable = ImmutableIntArray.unsafeWrap(data);

            IntStream stream = immutable.stream();

            int sum = stream.sum();
            assertEquals(15, sum);
        }

        @Test
        void sumsSquaredValues() {
            ImmutableIntArray array = ImmutableIntArray.unsafeWrap(new int[] { 1, 2, 3, 4, 5 });
            int sumOfSquares = array.stream().map(x -> x * x).sum();
            assertEquals(55, sumOfSquares);
        }

        @ParameterizedTest
        @MethodSource("maxima")
        void findsMaximumInSortedAndUnsortedInputs(int[] input, int expected) {
            assertEquals(expected, ImmutableIntArray.unsafeWrap(input).stream().max().orElse(0));
        }

        private static Stream<Arguments> maxima() {
            return Stream.of(Arguments.of(new int[] { 10, 50, 30, 20, 40 }, 50), Arguments.of(new int[] { 1, 2, 3, 4, 5 }, 5));
        }
    }

    @Nested
    class ToArrayTests {

        @Test
        void exportsRemainIndependentOfTheSourceAndEachOther() {
            final int[] source = { Integer.MIN_VALUE, 0, Integer.MAX_VALUE };
            final ImmutableIntArray snapshot = ImmutableIntArray.copyOf(source);
            final ImmutableIntArray view = ImmutableIntArray.unsafeWrap(source);
            final int[] before = view.toArray();

            source[1] = 42;
            final int[] after = view.toArray();
            assertArrayEquals(new int[] { Integer.MIN_VALUE, 0, Integer.MAX_VALUE }, before);
            assertArrayEquals(source, after);
            assertArrayEquals(before, snapshot.toArray());

            after[0] = -1;
            final int[] exported = snapshot.toArray();
            exported[2] = -1;
            assertEquals(Integer.MIN_VALUE, view.get(0));
            assertEquals(Integer.MAX_VALUE, snapshot.get(2));
            assertArrayEquals(before, snapshot.toArray());
        }

        @Test
        void emptyExportsUseFreshArrays() {
            final ImmutableIntArray empty = ImmutableIntArray.copyOf(null);
            final int[] first = empty.toArray();
            assertEquals(0, first.length);
            assertNotSame(first, empty.toArray());
        }
    }

    @Nested
    class ToListTests {

        @Test
        void returnsAnIndependentMutableListInEncounterOrder() {
            assertTrue(ImmutableIntArray.empty().toList().isEmpty());

            final ImmutableIntArray array = ImmutableIntArray.of(5, 10, 5, 20, 5);
            final IntList list = array.toList();
            assertEquals(IntList.of(5, 10, 5, 20, 5), list);
            list.set(0, 999);
            list.add(42);
            assertArrayEquals(new int[] { 5, 10, 5, 20, 5 }, array.toArray());
        }
    }

    @Nested
    class SubArrayTests {

        @Test
        void allFactoriesAndSubrangesUseTheBackingArrayBounds() {
            for (final int[] input : new int[][] { null, {}, { 7 }, { Integer.MIN_VALUE, 0, Integer.MAX_VALUE, -1 } }) {
                final int[] expected = input == null ? new int[0] : input;

                for (final ImmutableIntArray array : new ImmutableIntArray[] { new ImmutableIntArray(input), ImmutableIntArray.unsafeWrap(input),
                        ImmutableIntArray.copyOf(input) }) {
                    assertEquals(expected.length, array.length());
                    assertEquals(expected.length == 0, array.isEmpty());

                    for (int from = 0; from <= expected.length; from++) {
                        for (int to = from; to <= expected.length; to++) {
                            final int[] range = java.util.Arrays.copyOfRange(expected, from, to);
                            final ImmutableIntArray subArray = array.subArray(from, to);
                            final int[] visited = new int[range.length];
                            final int[] nextIndex = { 0 };

                            assertEquals(range.length, subArray.length());
                            assertEquals(range.length == 0, subArray.isEmpty());
                            assertArrayEquals(range, array.copyOfRange(from, to));
                            assertArrayEquals(range, subArray.stream().toArray());
                            subArray.forEachIndexed((index, value) -> {
                                assertEquals(nextIndex[0]++, index);
                                visited[index] = value;
                            });
                            assertEquals(range.length, nextIndex[0]);
                            assertArrayEquals(range, visited);
                            assertThrows(ArrayIndexOutOfBoundsException.class, () -> subArray.get(range.length));
                        }
                    }

                    assertThrows(IndexOutOfBoundsException.class, () -> array.subArray(0, expected.length + 1));
                    assertThrows(IndexOutOfBoundsException.class, () -> array.copyOfRange(0, expected.length + 1));
                }
            }
        }

        @Test
        void fullRangeComparesEqualAndMatchingBoundsAreEmpty() {
            ImmutableIntArray immutable = ImmutableIntArray.unsafeWrap(new int[] { 1, 2, 3 });

            assertEquals(immutable, immutable.subArray(0, immutable.length()));
            assertTrue(immutable.subArray(1, 1).isEmpty());
        }

        @Test
        void rejectsNegativeOversizedAndReversedBounds() {
            ImmutableIntArray immutable = ImmutableIntArray.unsafeWrap(new int[] { 1, 2, 3 });

            assertThrows(IndexOutOfBoundsException.class, () -> immutable.subArray(-1, 2));
            assertThrows(IndexOutOfBoundsException.class, () -> immutable.subArray(0, 4));
            assertThrows(IndexOutOfBoundsException.class, () -> immutable.subArray(2, 1));
        }

        @Test
        void fullRangeOnUnsafeWrapReturnsIndependentSnapshot() {
            final int[] data = { 10, 20, 30 };
            final ImmutableIntArray wrapped = ImmutableIntArray.unsafeWrap(data);
            final ImmutableIntArray full = wrapped.subArray(0, wrapped.length());

            assertNotSame(wrapped, full);
            assertEquals(wrapped, full);

            data[1] = 99;
            assertEquals(99, wrapped.get(1));
            assertEquals(20, full.get(1));
            assertArrayEquals(new int[] { 10, 20, 30 }, full.copyOfRange(0, full.length()));
        }

        @Test
        void partialRangeCopiesTheSelectedElements() {
            int[] data = { 10, 20, 30, 40, 50 };
            ImmutableIntArray immutable = ImmutableIntArray.unsafeWrap(data);

            ImmutableIntArray subArray = immutable.subArray(1, 4);

            assertArrayEquals(new int[] { 20, 30, 40 }, subArray.stream().toArray());
            data[2] = 99;
            assertEquals(30, subArray.get(1));
        }
    }

    @Nested
    class CopyOfRangeTests {

        @Test
        void copiesHalfOpenRangesIncludingPrefixAndEmptyRange() {
            ImmutableIntArray array = ImmutableIntArray.unsafeWrap(new int[] { 10, 20, 30, 40, 50 });

            int[] range = array.copyOfRange(1, 4);
            assertArrayEquals(new int[] { 20, 30, 40 }, range);
            assertEquals(3, range.length);

            int[] first3 = array.copyOfRange(0, 3);
            assertArrayEquals(new int[] { 10, 20, 30 }, first3);

            int[] empty = array.copyOfRange(2, 2);
            assertEquals(0, empty.length);
        }

        @Test
        void rejectsUpperBoundsBeyondLengthInsteadOfPadding() {
            ImmutableIntArray immutable = ImmutableIntArray.unsafeWrap(new int[] { 10, 20, 30, 40, 50 });

            assertArrayEquals(new int[] { 20, 30, 40 }, immutable.copyOfRange(1, 4));
            assertThrows(IndexOutOfBoundsException.class, () -> immutable.copyOfRange(0, 6));
        }

        @Test
        void emptyRangeReturnsFreshEmptyArray() {
            final ImmutableIntArray array = ImmutableIntArray.copyOf(new int[] { 10, 20, 30 });
            final int[] first = array.copyOfRange(1, 1);
            final int[] second = array.copyOfRange(1, 1);

            assertEquals(0, first.length);
            assertEquals(0, second.length);
            assertNotSame(first, second);
            assertNotSame(CommonUtil.EMPTY_INT_ARRAY, first);
            assertNotSame(CommonUtil.EMPTY_INT_ARRAY, second);

            final ImmutableIntArray empty = ImmutableIntArray.copyOf(null);
            final int[] fromEmptyFirst = empty.copyOfRange(0, 0);
            final int[] fromEmptySecond = empty.copyOfRange(0, 0);

            assertEquals(0, fromEmptyFirst.length);
            assertNotSame(fromEmptyFirst, fromEmptySecond);
            assertNotSame(CommonUtil.EMPTY_INT_ARRAY, fromEmptyFirst);
        }

        @Test
        void clearingAnExportedRangeLeavesTheSnapshotIntact() {
            final ImmutableIntArray array = ImmutableIntArray.copyOf(new int[] { 10, 20, 30, 40 });
            final int[] range = array.copyOfRange(1, 4);
            java.util.Arrays.fill(range, -1);
            // Mutating the returned range must not affect the immutable instance.
            assertArrayEquals(new int[] { 10, 20, 30, 40 }, array.copyOfRange(0, 4));
        }
    }

    @Nested
    class HashCodeTests {

        @Test
        void nullAndEmptyViewsCompareEqualAndHaveEqualHashes() {
            final ImmutableIntArray fromNull = ImmutableIntArray.unsafeWrap(null);
            final ImmutableIntArray fromEmpty = ImmutableIntArray.unsafeWrap(new int[0]);

            assertEquals(fromNull.hashCode(), fromEmpty.hashCode());
            assertEquals(fromNull, fromEmpty);
        }

        @Test
        void repeatedCallsReturnTheSameHash() {
            int[] data = { 10, 20, 30 };
            ImmutableIntArray array = ImmutableIntArray.unsafeWrap(data);

            int hash1 = array.hashCode();
            int hash2 = array.hashCode();

            assertEquals(hash1, hash2);
        }

        @Test
        void disjointTriplesProduceDifferentHashes() {
            ImmutableIntArray array1 = ImmutableIntArray.unsafeWrap(new int[] { 1, 2, 3 });
            ImmutableIntArray array2 = ImmutableIntArray.unsafeWrap(new int[] { 4, 5, 6 });

            assertNotEquals(array1.hashCode(), array2.hashCode());
        }

        @Test
        void emptyViewAndNullSnapshotHaveEqualHashes() {
            ImmutableIntArray array1 = ImmutableIntArray.unsafeWrap(new int[0]);
            ImmutableIntArray array2 = ImmutableIntArray.copyOf(null);

            assertEquals(array1.hashCode(), array2.hashCode());
        }

        @Test
        void viewAndCopyOfTheSameArrayHaveEqualHashes() {
            int[] data = { 1, 2, 3, 4, 5 };
            ImmutableIntArray array1 = ImmutableIntArray.unsafeWrap(data);
            ImmutableIntArray array2 = ImmutableIntArray.copyOf(data);

            assertEquals(array1.hashCode(), array2.hashCode());
        }

        @Test
        void independentArraysWithEqualElementsHaveEqualHashes() {
            ImmutableIntArray array1 = ImmutableIntArray.unsafeWrap(new int[] { 1, 2, 3 });
            ImmutableIntArray array2 = ImmutableIntArray.copyOf(new int[] { 1, 2, 3 });

            assertEquals(array1.hashCode(), array2.hashCode());
        }
    }

    @Nested
    class EqualsTests {

        @Test
        void comparesElementsAcrossFactoriesAndRejectsRawArrays() {
            ImmutableIntArray array1 = ImmutableIntArray.unsafeWrap(new int[] { 1, 2, 3 });
            ImmutableIntArray array2 = ImmutableIntArray.copyOf(new int[] { 1, 2, 3 });
            ImmutableIntArray array3 = ImmutableIntArray.unsafeWrap(new int[] { 1, 2, 4 });

            assertTrue(array1.equals(array2));
            assertFalse(array1.equals(array3));
            assertFalse(array1.equals(new int[] { 1, 2, 3 }));
        }

        @Test
        void rejectsADifferentLastElement() {
            ImmutableIntArray array1 = ImmutableIntArray.unsafeWrap(new int[] { 1, 2, 3 });
            ImmutableIntArray array2 = ImmutableIntArray.unsafeWrap(new int[] { 1, 2, 4 });

            assertFalse(array1.equals(array2));
        }

        @Test
        void rejectsALongerArrayWithTheSamePrefix() {
            ImmutableIntArray array1 = ImmutableIntArray.unsafeWrap(new int[] { 1, 2, 3 });
            ImmutableIntArray array2 = ImmutableIntArray.unsafeWrap(new int[] { 1, 2, 3, 4 });

            assertFalse(array1.equals(array2));
        }

        @Test
        void rejectsStrings() {
            ImmutableIntArray array = ImmutableIntArray.unsafeWrap(new int[] { 1, 2, 3 });
            String notAnArray = "not an array";

            assertFalse(array.equals(notAnArray));
        }

        @Test
        void emptyViewEqualsANullSnapshot() {
            ImmutableIntArray array1 = ImmutableIntArray.unsafeWrap(new int[0]);
            ImmutableIntArray array2 = ImmutableIntArray.copyOf(null);

            assertTrue(array1.equals(array2));
        }

        @Test
        void viewAndCopyCompareEqualInBothDirections() {
            int[] data = { 1, 2, 3, 4, 5 };
            ImmutableIntArray array1 = ImmutableIntArray.unsafeWrap(data);
            ImmutableIntArray array2 = ImmutableIntArray.copyOf(data);

            assertTrue(array1.equals(array2));
            assertTrue(array2.equals(array1));
        }

        @Test
        void rejectsNull() {
            ImmutableIntArray array = ImmutableIntArray.unsafeWrap(new int[] { 1, 2, 3 });

            assertFalse(array.equals(null));
        }

        @Test
        void equalsItself() {
            int[] data = { 1, 2, 3 };
            ImmutableIntArray array = ImmutableIntArray.unsafeWrap(data);

            assertTrue(array.equals(array));
        }

        @Test
        void equalityIsTransitiveAcrossCopiesAndViews() {
            int[] data = { 1, 2, 3 };
            ImmutableIntArray array1 = ImmutableIntArray.unsafeWrap(data);
            ImmutableIntArray array2 = ImmutableIntArray.copyOf(data);
            ImmutableIntArray array3 = ImmutableIntArray.unsafeWrap(data.clone());

            assertTrue(array1.equals(array2));
            assertTrue(array2.equals(array3));
            assertTrue(array1.equals(array3));
        }
    }

    @Nested
    class ToStringTests {

        @ParameterizedTest
        @MethodSource("formattedArrays")
        void formatsEveryElementInOrder(int[] input, String expected) {
            assertEquals(expected, ImmutableIntArray.unsafeWrap(input).toString());
        }

        private static Stream<Arguments> formattedArrays() {
            return Stream.of(Arguments.of(new int[] { 1, 2, 3 }, "[1, 2, 3]"), Arguments.of(null, "[]"), Arguments.of(new int[] { 42 }, "[42]"),
                    Arguments.of(new int[0], "[]"), Arguments.of(new int[] { -1, -2, -3 }, "[-1, -2, -3]"));
        }

        @ParameterizedTest
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 32, 1024 })
        void toStringMatchesJdkAcrossLengthsAndElementWidths(final int length) {
            final int[] values = { Integer.MIN_VALUE, Integer.MAX_VALUE, -1, 0, 1, -999, 9999, -1000, 10000 };
            final int[] data = new int[length];
            final ImmutableIntArray view = ImmutableIntArray.unsafeWrap(data);

            for (int offset = 0; offset < values.length; offset++) {
                for (int i = 0; i < length; i++) {
                    data[i] = values[(i + offset) % values.length];
                }

                assertEquals(java.util.Arrays.toString(data), view.toString());
            }
        }
    }

    @Nested
    class EmptyArrayTests {

        @Test
        void emptyFactoriesAndEmptySubArrayShareSingletonWithIndependentStreams() {
            final ImmutableIntArray fromUnsafeNull = ImmutableIntArray.unsafeWrap(null);
            final ImmutableIntArray fromUnsafeEmpty = ImmutableIntArray.unsafeWrap(new int[0]);
            final ImmutableIntArray fromCopyNull = ImmutableIntArray.copyOf(null);
            final ImmutableIntArray fromCopyEmpty = ImmutableIntArray.copyOf(new int[0]);
            final ImmutableIntArray nonEmpty = ImmutableIntArray.copyOf(new int[] { 1, 2, 3 });
            final ImmutableIntArray fromSubArrayStart = nonEmpty.subArray(0, 0);
            final ImmutableIntArray fromSubArrayMid = nonEmpty.subArray(2, 2);
            final ImmutableIntArray fromSubArrayEnd = nonEmpty.subArray(3, 3);
            final ImmutableIntArray fromEmptySubArray = fromCopyEmpty.subArray(0, 0);

            assertSame(fromUnsafeNull, fromUnsafeEmpty);
            assertSame(fromUnsafeNull, fromCopyNull);
            assertSame(fromUnsafeNull, fromCopyEmpty);
            assertSame(fromUnsafeNull, fromSubArrayStart);
            assertSame(fromUnsafeNull, fromSubArrayMid);
            assertSame(fromUnsafeNull, fromSubArrayEnd);
            assertSame(fromUnsafeNull, fromEmptySubArray);

            final IntStream firstStream = fromUnsafeNull.stream();
            final IntStream secondStream = fromCopyEmpty.stream();
            assertNotSame(firstStream, secondStream);
            firstStream.close();
            assertThrows(IllegalStateException.class, firstStream::count);
            assertEquals(0, secondStream.count());
            assertEquals(0, fromSubArrayMid.stream().count());
        }
    }

    @Nested
    class AggregateContractTests {

        @Test
        void aggregatesAndAccessorsAgreeWithSeededInput() {
            final java.util.Random r = new java.util.Random(20260516L);

            for (int it = 0; it < 300; it++) {
                final int len = 1 + r.nextInt(64); // non-empty
                final int[] data = randomData(r, len);
                final ImmutableIntArray array = ImmutableIntArray.copyOf(data);

                long expectedSum = 0;
                int expectedMin = data[0];
                int expectedMax = data[0];
                for (final int v : data) {
                    expectedSum += v;
                    expectedMin = Math.min(expectedMin, v);
                    expectedMax = Math.max(expectedMax, v);
                }

                assertEquals(len, array.length());
                assertFalse(array.isEmpty());
                assertEquals((int) expectedSum, array.sum());
                assertEquals(expectedMin, array.min());
                assertEquals(expectedMax, array.max());
                assertEquals(expectedSum / (double) len, array.average().getAsDouble(), 1e-9);

                // get(i), stream(), copyOfRange(0,len) and forEach must all agree.
                assertArrayEquals(data, array.stream().toArray());
                assertArrayEquals(data, array.copyOfRange(0, len));
                for (int i = 0; i < len; i++) {
                    assertEquals(data[i], array.get(i));
                }
                final int[] viaForEach = new int[len];
                final int[] idx = { 0 };
                array.forEach(v -> viaForEach[idx[0]++] = v);
                assertArrayEquals(data, viaForEach);
            }
        }

        @Test
        void concurrentReadersSeeConsistentAggregatesAndStreamContents() throws Exception {
            final java.util.Random r = new java.util.Random(7L);
            final int[] data = randomData(r, 1000);
            final ImmutableIntArray array = ImmutableIntArray.copyOf(data);

            long expectedSum = 0;
            int expectedMin = data[0];
            int expectedMax = data[0];
            for (final int v : data) {
                expectedSum += v;
                expectedMin = Math.min(expectedMin, v);
                expectedMax = Math.max(expectedMax, v);
            }
            final int finalSum = (int) expectedSum;
            final int finalMin = expectedMin;
            final int finalMax = expectedMax;

            final int threads = 16;
            final java.util.concurrent.ExecutorService pool = java.util.concurrent.Executors.newFixedThreadPool(threads);
            try {
                final java.util.concurrent.CountDownLatch start = new java.util.concurrent.CountDownLatch(1);
                final java.util.List<java.util.concurrent.Future<Boolean>> futures = new ArrayList<>();

                for (int t = 0; t < threads; t++) {
                    futures.add(pool.submit(() -> {
                        start.await();
                        for (int i = 0; i < 2000; i++) {
                            if (array.sum() != finalSum || array.min() != finalMin || array.max() != finalMax
                                    || !java.util.Arrays.equals(data, array.stream().toArray())) {
                                return Boolean.FALSE;
                            }
                        }
                        return Boolean.TRUE;
                    }));
                }

                start.countDown();
                for (final java.util.concurrent.Future<Boolean> f : futures) {
                    assertTrue(f.get(30, java.util.concurrent.TimeUnit.SECONDS), "concurrent reads of an immutable instance must stay consistent");
                }
            } finally {
                pool.shutdownNow();
            }
        }

        @Test
        void emptyCopyHasZeroSumAbsentAverageAndNoExtrema() {
            final ImmutableIntArray empty = ImmutableIntArray.copyOf(new int[0]);
            assertTrue(empty.isEmpty());
            assertEquals(0, empty.length());
            assertEquals(0, empty.sum());
            assertTrue(empty.average().isEmpty());
            assertThrows(NoSuchElementException.class, empty::min);
            assertThrows(NoSuchElementException.class, empty::max);
        }

        @Test
        void extremaAndAverageRemainExactAcrossSumOverflowBoundaries() {
            final ImmutableIntArray singleMin = ImmutableIntArray.copyOf(new int[] { Integer.MIN_VALUE });
            assertEquals(Integer.MIN_VALUE, singleMin.min());
            assertEquals(Integer.MIN_VALUE, singleMin.max());
            assertEquals(Integer.MIN_VALUE, singleMin.sum());
            assertEquals(Integer.MIN_VALUE, singleMin.average().getAsDouble());

            final ImmutableIntArray exactMax = ImmutableIntArray.copyOf(new int[] { Integer.MAX_VALUE - 10, 10 });
            assertEquals(Integer.MAX_VALUE, exactMax.sum());

            final ImmutableIntArray overflow = ImmutableIntArray.copyOf(new int[] { Integer.MAX_VALUE, Integer.MAX_VALUE });
            assertThrows(ArithmeticException.class, overflow::sum);
            // average() accumulates in 64-bit long, so it must still succeed when sum() overflows int.
            assertEquals(Integer.MAX_VALUE, overflow.average().getAsDouble());

            final ImmutableIntArray underflow = ImmutableIntArray.copyOf(new int[] { Integer.MIN_VALUE, -1 });
            assertThrows(ArithmeticException.class, underflow::sum);
            assertEquals((Integer.MIN_VALUE - 1.0d) / 2.0d, underflow.average().getAsDouble());
        }
    }

    private int[] randomData(final java.util.Random r, final int len) {
        final int[] a = new int[len];
        for (int i = 0; i < len; i++) {
            a[i] = r.nextInt(2001) - 1000;
        }
        return a;
    }
}
