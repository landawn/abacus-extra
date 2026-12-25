package com.landawn.abacus.util;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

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
import com.landawn.abacus.util.stream.ShortStream;
import com.landawn.abacus.util.u.Optional;

class ShortTupleTest {

    @Nested
    class OfTests {

        @Test
        void ofZeroArgumentsReturnsSharedEmptyTuple() {
            ShortTuple0 empty = ShortTuple.of();
            assertEquals(0, empty.arity());
            assertSame(empty, ShortTuple.of());
            assertArrayEquals(new short[0], empty.toArray());
        }

        @ParameterizedTest(name = "of {0}")
        @MethodSource("factoryInputs")
        void ofPreservesFieldsAndOrderAcrossAllArities(short[] values) {
            ShortTuple<?> tuple = createWithOf(values);

            assertEquals(values.length, tuple.arity());
            assertArrayEquals(values, publicFields(tuple));
            assertArrayEquals(values, tuple.toArray());
        }

        private static java.util.stream.Stream<short[]> factoryInputs() {
            return java.util.stream.Stream.of(new short[] { 1 }, new short[] { 1, 2 }, new short[] { 1, 2, 3 }, new short[] { 1, 2, 3, 4 },
                    new short[] { 1, 2, 3, 4, 5 }, new short[] { 1, 2, 3, 4, 5, 6 }, new short[] { 1, 2, 3, 4, 5, 6, 7 },
                    new short[] { 1, 2, 3, 4, 5, 6, 7, 8 }, new short[] { 1, 2, 3, 4, 5, 6, 7, 8, 9 });
        }
    }

    @Nested
    @SuppressWarnings("deprecation")
    class FromTests {

        @ParameterizedTest(name = "from {0}")
        @NullAndEmptySource
        void fromNullOrEmptyReturnsZeroArityTuple(short[] values) {
            ShortTuple0 tuple = assertInstanceOf(ShortTuple0.class, ShortTuple.from(values));
            assertEquals(0, tuple.arity());
            assertSame(ShortTuple.of(), tuple);
        }

        @ParameterizedTest(name = "from {0}")
        @MethodSource("arrayInputs")
        void fromSelectsArityAndPreservesEveryField(short[] values, Class<? extends ShortTuple<?>> expectedType) {
            ShortTuple<?> tuple = assertInstanceOf(expectedType, ShortTuple.from(values.clone()));

            assertEquals(values.length, tuple.arity());
            assertArrayEquals(values, publicFields(tuple));
        }

        private static java.util.stream.Stream<Arguments> arrayInputs() {
            return java.util.stream.Stream.of(Arguments.of(new short[] { 1 }, ShortTuple1.class), Arguments.of(new short[] { 1, 2 }, ShortTuple2.class),
                    Arguments.of(new short[] { 1, 2, 3 }, ShortTuple3.class), Arguments.of(new short[] { 1, 2, 3, 4 }, ShortTuple4.class),
                    Arguments.of(new short[] { 1, 2, 3, 4, 5 }, ShortTuple5.class), Arguments.of(new short[] { 1, 2, 3, 4, 5, 6 }, ShortTuple6.class),
                    Arguments.of(new short[] { 1, 2, 3, 4, 5, 6, 7 }, ShortTuple7.class),
                    Arguments.of(new short[] { 1, 2, 3, 4, 5, 6, 7, 8 }, ShortTuple8.class),
                    Arguments.of(new short[] { 1, 2, 3, 4, 5, 6, 7, 8, 9 }, ShortTuple9.class));
        }

        @Test
        void fromChangingSourceArrayPreservesFields() {
            short[] arr = new short[] { 1, 2, 3 };
            ShortTuple3 tuple = assertInstanceOf(ShortTuple3.class, ShortTuple.from(arr));
            arr[0] = 999;
            assertEquals((short) 1, tuple._1);
        }

        @ParameterizedTest(name = "from {0}")
        @MethodSource("oversizedInputs")
        void fromTenElementsRejectsUnsupportedArity(short[] values) {
            assertThrows(IllegalArgumentException.class, () -> ShortTuple.from(values));
        }

        private static java.util.stream.Stream<short[]> oversizedInputs() {
            return java.util.stream.Stream.of(new short[10], new short[] { 1, 2, 3, 4, 5, 6, 7, 8, 9, 10 });
        }

        @Test
        void fromDefaultValuesSelectsArityForEveryLength() {
            for (int i = 0; i <= 9; i++) {
                short[] array = new short[i];
                ShortTuple<?> tuple = ShortTuple.from(array);
                assertNotNull(tuple);
                assertEquals(i, tuple.arity());
            }
        }
    }

    @Nested
    class ArityTests {

        @ParameterizedTest(name = "arity {0}")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void arityReturnsElementCountAcrossAllArities(int arity) {
            ShortTuple<?> tuple = createWithOf(sampleValues(arity));
            assertEquals(arity, tuple.arity());
        }
    }

    @Nested
    class MinTests {

        @ParameterizedTest(name = "min {0} = {1}")
        @MethodSource("minInputs")
        void minReturnsSmallestComponent(short[] values, short expected) {
            assertEquals(expected, createWithOf(values).min());
        }

        private static java.util.stream.Stream<Arguments> minInputs() {
            short halfMax = Short.MAX_VALUE / 2;
            return java.util.stream.Stream.of(Arguments.of(new short[] { 5 }, (short) 5), Arguments.of(new short[] { 5, 2 }, (short) 2),
                    Arguments.of(new short[] { halfMax, halfMax }, halfMax), Arguments.of(new short[] { Short.MAX_VALUE, halfMax }, halfMax),
                    Arguments.of(new short[] { Short.MIN_VALUE, Short.MAX_VALUE }, Short.MIN_VALUE), Arguments.of(new short[] { 5, 2, 8 }, (short) 2),
                    Arguments.of(new short[] { -100, 0, 100 }, (short) -100), Arguments.of(new short[] { -5, -10, -1 }, (short) -10),
                    Arguments.of(new short[] { 0, 0, 0 }, (short) 0), Arguments.of(new short[] { 5, 2, 8, 1 }, (short) 1),
                    Arguments.of(new short[] { 50, 10, 30, 20, 40 }, (short) 10));
        }

        @Test
        void minEmptyTupleThrowsNoSuchElementException() {
            ShortTuple0 concrete = ShortTuple.of();
            ShortTuple<?> base = concrete;
            assertThrows(NoSuchElementException.class, concrete::min);
            assertThrows(NoSuchElementException.class, base::min);
        }
    }

    @Nested
    class MaxTests {

        @ParameterizedTest(name = "max {0} = {1}")
        @MethodSource("maxInputs")
        void maxReturnsLargestComponent(short[] values, short expected) {
            assertEquals(expected, createWithOf(values).max());
        }

        private static java.util.stream.Stream<Arguments> maxInputs() {
            short halfMax = Short.MAX_VALUE / 2;
            return java.util.stream.Stream.of(Arguments.of(new short[] { 5 }, (short) 5), Arguments.of(new short[] { 5, 2 }, (short) 5),
                    Arguments.of(new short[] { halfMax, halfMax }, halfMax), Arguments.of(new short[] { Short.MAX_VALUE, halfMax }, Short.MAX_VALUE),
                    Arguments.of(new short[] { Short.MIN_VALUE, Short.MAX_VALUE }, Short.MAX_VALUE), Arguments.of(new short[] { 5, 2, 8 }, (short) 8),
                    Arguments.of(new short[] { -100, 0, 100 }, (short) 100), Arguments.of(new short[] { -5, -10, -1 }, (short) -1),
                    Arguments.of(new short[] { 0, 0, 0 }, (short) 0), Arguments.of(new short[] { 5, 2, 8, 1 }, (short) 8),
                    Arguments.of(new short[] { 50, 10, 30, 20, 40 }, (short) 50));
        }

        @Test
        void maxEmptyTupleThrowsNoSuchElementException() {
            ShortTuple0 concrete = ShortTuple.of();
            ShortTuple<?> base = concrete;
            assertThrows(NoSuchElementException.class, concrete::max);
            assertThrows(NoSuchElementException.class, base::max);
        }
    }

    @Nested
    class SumTests {

        @ParameterizedTest(name = "sum {0} = {1}")
        @MethodSource("sumInputs")
        void sumAddsEveryComponent(short[] values, int expected) {
            assertEquals(expected, createWithOf(values).sum());
        }

        private static java.util.stream.Stream<Arguments> sumInputs() {
            return java.util.stream.Stream.of(Arguments.of(new short[] { 5 }, 5), Arguments.of(new short[] { 5, 2 }, 7),
                    Arguments.of(new short[] { Short.MAX_VALUE, Short.MAX_VALUE }, 65534), Arguments.of(new short[] { 100, 200, 300 }, 600),
                    Arguments.of(new short[] { -100, 0, 100 }, 0), Arguments.of(new short[] { -5, -10, -1 }, -16), Arguments.of(new short[] { 0, 0, 0 }, 0),
                    Arguments.of(new short[] { 1, 2, 3, 4, 5 }, 15));
        }

        @Test
        void sumEmptyTupleReturnsZero() {
            ShortTuple0 concrete = ShortTuple.of();
            ShortTuple<?> base = concrete;
            assertEquals(0, concrete.sum());
            assertEquals(0, base.sum());
        }
    }

    @Nested
    class AverageTests {

        @ParameterizedTest(name = "average {0} = {1}")
        @MethodSource("averageInputs")
        void averageReturnsArithmeticMean(short[] values, double expected) {
            assertEquals(expected, createWithOf(values).average().getAsDouble());
        }

        private static java.util.stream.Stream<Arguments> averageInputs() {
            return java.util.stream.Stream.of(Arguments.of(new short[] { 5 }, 5.0), Arguments.of(new short[] { 1, 2 }, 1.5),
                    Arguments.of(new short[] { -1, 1 }, 0.0), Arguments.of(new short[] { Short.MIN_VALUE, Short.MAX_VALUE }, -0.5),
                    Arguments.of(new short[] { 10, 20, 30 }, 20.0), Arguments.of(new short[] { 1, 2, 3, 4 }, 2.5),
                    Arguments.of(new short[] { 1, 2, 3, 4, 5 }, 3.0));
        }

        @Test
        void averageEmptyTupleReturnsEmptyOptional() {
            ShortTuple0 concrete = ShortTuple.of();
            ShortTuple<?> base = concrete;
            assertTrue(concrete.average().isEmpty());
            assertTrue(base.average().isEmpty());
        }
    }

    @Nested
    class MedianTests {

        @ParameterizedTest(name = "{0}")
        @MethodSource("medianInputs")
        void medianAndLowerMedianMatchForSmallAndEvenArities(String scenario, ShortTuple<?> tuple, double median, short lowerMedian) {
            assertEquals(median, tuple.median(), scenario);
            assertEquals(lowerMedian, tuple.lowerMedian(), scenario);
        }

        @SuppressWarnings("deprecation")
        private static List<Arguments> medianInputs() {
            return List.of(Arguments.of("singleton", ShortTuple.of((short) 1), 1.0, (short) 1),
                    Arguments.of("pair", ShortTuple.of((short) 1, (short) 2), 1.5, (short) 1),
                    Arguments.of("triple", ShortTuple.of((short) 1, (short) 2, (short) 3), 2.0, (short) 2),
                    Arguments.of("even arity four", ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4), 2.5, (short) 2),
                    Arguments.of("even arity six", ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6), 3.5, (short) 3),
                    Arguments.of("even arity eight", ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8), 4.5,
                            (short) 4));
        }

        @Test
        void emptyTupleHasNoMedian() {
            ShortTuple0 concrete = ShortTuple.of();
            ShortTuple<?> base = concrete;
            assertThrows(NoSuchElementException.class, concrete::median);
            assertThrows(NoSuchElementException.class, base::median);
        }

        @Test
        void tuple4MedianAndLowerMedianCoverAll24PermutationsAndEdgeCases() {
            short[][] cases = { { Short.MIN_VALUE, (short) -1, (short) 0, Short.MAX_VALUE }, { (short) 1, (short) 2, (short) 3, (short) 4 },
                    { (short) -4000, (short) -3000, (short) -2000, (short) -1000 }, { (short) 5, (short) 5, (short) 10, (short) 10 },
                    { (short) 5, (short) 5, (short) 5, (short) 10 }, { (short) 1, (short) 2, (short) 2, (short) 3 },
                    { Short.MIN_VALUE, Short.MIN_VALUE, Short.MAX_VALUE, Short.MAX_VALUE }, { (short) 7, (short) 7, (short) 7, (short) 7 } };

            for (short[] input : cases) {
                int[] count = { 0 };
                forEachPermutation(input.clone(), 0, p -> {
                    count[0]++;
                    short[] sorted = p.clone();
                    java.util.Arrays.sort(sorted);
                    ShortTuple4 tuple = ShortTuple.of(p[0], p[1], p[2], p[3]);
                    assertEquals((sorted[1] + sorted[2]) / 2d, tuple.median());
                    assertEquals(sorted[1], tuple.lowerMedian());
                });
                assertEquals(24, count[0]);
            }
        }

        @Test
        void tuple5MedianAndLowerMedianCoverAll120PermutationsAndEdgeCases() {
            short[][] cases = { { Short.MIN_VALUE, (short) -1, (short) 0, (short) 1, Short.MAX_VALUE },
                    { (short) 100, (short) 200, (short) 300, (short) 400, (short) 500 }, { (short) 1, (short) 2, (short) 2, (short) 2, (short) 3 },
                    { (short) 1, (short) 1, (short) 2, (short) 3, (short) 3 },
                    { Short.MIN_VALUE, Short.MIN_VALUE, (short) 0, Short.MAX_VALUE, Short.MAX_VALUE },
                    { (short) -10, (short) -10, (short) -10, (short) 5, (short) 5 }, { (short) -10, (short) -10, (short) 5, (short) 5, (short) 5 },
                    { (short) 5, (short) 5, (short) 5, (short) 5, (short) 5 } };

            for (short[] input : cases) {
                int[] count = { 0 };
                forEachPermutation(input.clone(), 0, p -> {
                    count[0]++;
                    short[] sorted = p.clone();
                    java.util.Arrays.sort(sorted);
                    ShortTuple5 tuple = ShortTuple.of(p[0], p[1], p[2], p[3], p[4]);
                    assertEquals(sorted[2], tuple.median());
                    assertEquals(sorted[2], tuple.lowerMedian());
                });
                assertEquals(120, count[0]);
            }
        }

        private static void forEachPermutation(short[] arr, int start, java.util.function.Consumer<short[]> consumer) {
            if (start == arr.length) {
                consumer.accept(arr);
                return;
            }
            for (int i = start; i < arr.length; i++) {
                short tmp = arr[start];
                arr[start] = arr[i];
                arr[i] = tmp;
                forEachPermutation(arr, start + 1, consumer);
                arr[i] = arr[start];
                arr[start] = tmp;
            }
        }
    }

    @Nested
    class LowerMedianTests {

        @ParameterizedTest(name = "lowerMedian {0} = {1}")
        @MethodSource("lowerMedianInputs")
        void lowerMedianSelectsLowerMiddleValue(short[] values, short expected) {
            assertEquals(expected, createWithOf(values).lowerMedian());
        }

        private static java.util.stream.Stream<Arguments> lowerMedianInputs() {
            return java.util.stream.Stream.of(Arguments.of(new short[] { 5 }, (short) 5), Arguments.of(new short[] { 5, 2 }, (short) 2),
                    Arguments.of(new short[] { 15, 5, 10 }, (short) 10), Arguments.of(new short[] { 1, 3, 2 }, (short) 2),
                    Arguments.of(new short[] { 5, 10, 15, 20 }, (short) 10), Arguments.of(new short[] { 50, 10, 30, 20, 40 }, (short) 30),
                    Arguments.of(new short[] { 9, 1, 7, 3, 5, 11 }, (short) 5), Arguments.of(new short[] { 9, 1, 7, 3, 5, 11, 13, 15 }, (short) 7),
                    Arguments.of(new short[] { 9, 1, 7, 3, 5, 11, 13, 15, 17 }, (short) 9));
        }

        @Test
        void lowerMedianEmptyTupleThrowsNoSuchElementException() {
            ShortTuple0 concrete = ShortTuple.of();
            ShortTuple<?> base = concrete;
            assertThrows(NoSuchElementException.class, concrete::lowerMedian);
            assertThrows(NoSuchElementException.class, base::lowerMedian);
        }
    }

    @Nested
    class ReversedTests {

        @ParameterizedTest(name = "arity {0} returns same instance")
        @ValueSource(ints = { 0, 1 })
        void reversedEmptyAndSingletonReturnSameInstance(int arity) {
            ShortTuple<?> tuple = createWithOf(sampleValues(arity));
            ShortTuple<?> reversed = tuple.reversed();

            assertNotNull(reversed);
            assertSame(tuple, reversed);
            assertEquals(arity, reversed.arity());
            assertEquals(tuple, reversed);
        }

        @ParameterizedTest(name = "reverse all fields at arity {0}")
        @ValueSource(ints = { 2, 3, 4, 5, 6, 7, 8, 9 })
        void reversedPreservesTypeAndReversesEveryField(int arity) {
            short[] values = sampleValues(arity);
            ShortTuple<?> tuple = createWithOf(values);
            ShortTuple<?> reversed = tuple.reversed();

            assertInstanceOf(tuple.getClass(), reversed);
            assertNotSame(tuple, reversed);
            assertArrayEquals(values, publicFields(tuple));
            short[] fields = publicFields(reversed);
            for (int i = 0; i < arity; i++) {
                assertEquals(values[arity - 1 - i], fields[i], "field " + (i + 1));
            }
        }
    }

    @Nested
    class ContainsTests {

        @ParameterizedTest(name = "arity {0}: contains checks every component")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void containsChecksEveryComponentAndRejectsMissingValue(int arity) {
            short[] values = sampleValues(arity);
            ShortTuple<?> tuple = createWithOf(values);
            for (short value : values) {
                assertTrue(tuple.contains(value), "missing component " + value);
            }
            assertFalse(tuple.contains((short) 0));
            assertFalse(tuple.contains((short) 100));
        }

        @Test
        void containsHandlesZeroAndBoundaryValues() {
            ShortTuple3 zeros = ShortTuple.of((short) 0, (short) 0, (short) 0);
            assertTrue(zeros.contains((short) 0));
            assertFalse(zeros.contains((short) 1));

            ShortTuple3 bounds = ShortTuple.of(Short.MIN_VALUE, (short) 0, Short.MAX_VALUE);
            assertTrue(bounds.contains(Short.MIN_VALUE));
            assertTrue(bounds.contains((short) 0));
            assertTrue(bounds.contains(Short.MAX_VALUE));
            assertFalse(bounds.contains((short) 1));
        }
    }

    @Nested
    class ToArrayTests {

        @Test
        void toArrayReturnsDistinctCopiesAndMutationLeavesTupleUnchanged() {
            ShortTuple3 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3);
            short[] arr1 = tuple.toArray();
            short[] arr2 = tuple.toArray();

            assertNotSame(arr1, arr2);
            assertArrayEquals(new short[] { 1, 2, 3 }, arr1);

            arr1[0] = 999;
            assertEquals((short) 1, arr2[0]);
            assertEquals((short) 1, tuple._1);
        }

        @Test
        void toArrayEmptyTupleReturnsDistinctEmptyArrays() {
            ShortTuple0 tuple = ShortTuple.of();
            short[] first = tuple.toArray();
            short[] second = tuple.toArray();

            assertNotNull(first);
            assertEquals(0, first.length);
            assertNotSame(first, second);
        }

        @ParameterizedTest(name = "toArray at arity {0}")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void toArrayExportsEveryComponentAcrossNonEmptyArities(int arity) {
            short[] expected = sampleValues(arity);
            ShortTuple<?> tuple = createWithOf(expected);
            short[] exported = tuple.toArray();

            assertNotNull(exported);
            assertEquals(arity, exported.length);
            assertArrayEquals(expected, exported);
        }
    }

    @Nested
    class ToListTests {

        @ParameterizedTest(name = "toList at arity {0}")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void toListPreservesSizeAndOrderAcrossAllArities(int arity) {
            short[] expected = sampleValues(arity);
            ShortList list = createWithOf(expected).toList();

            assertNotNull(list);
            assertEquals(arity, list.size());
            assertEquals(arity == 0, list.isEmpty());
            for (int i = 0; i < arity; i++) {
                assertEquals(expected[i], list.get(i));
            }
        }

        @Test
        void toListMutationLeavesTupleAndSubsequentExportsUnchanged() {
            ShortTuple0 empty = ShortTuple.of();
            ShortList emptyList1 = empty.toList();
            ShortList emptyList2 = empty.toList();
            assertNotSame(emptyList1, emptyList2);
            emptyList1.add((short) 7);
            assertTrue(empty.toList().isEmpty());

            ShortTuple3 tuple = ShortTuple.of((short) 5, (short) 10, (short) 15);
            ShortList list = tuple.toList();
            list.set(0, (short) 99);
            assertEquals((short) 5, tuple._1);
            assertEquals((short) 5, tuple.toList().get(0));
        }
    }

    @Nested
    class ForEachTests {

        @ParameterizedTest(name = "visits every component in order at arity {0}")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void forEachVisitsEveryComponentInOrder(int arity) {
            short[] expected = sampleValues(arity);
            ShortTuple<?> tuple = createWithOf(expected);
            List<Short> values = new ArrayList<>();
            int[] sum = { 0 };
            tuple.forEach(s -> {
                values.add(s);
                sum[0] += s;
            });

            assertEquals(arity, values.size());
            assertEquals(arity * (arity + 1) / 2, sum[0]);
            for (int i = 0; i < arity; i++) {
                assertEquals(expected[i], values.get(i));
            }
        }

        @Test
        void forEachPropagatesConsumerException() {
            ShortTuple2 tuple = ShortTuple.of((short) 5, (short) 10);
            assertThrows(RuntimeException.class, () -> tuple.forEach(s -> {
                if (s == 10) {
                    throw new RuntimeException("test exception");
                }
            }));
        }
    }

    @Nested
    class StreamTests {

        @ParameterizedTest(name = "stream at arity {0}")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void streamPreservesElementsCountAndSumAcrossAllArities(int arity) {
            short[] expected = sampleValues(arity);
            ShortTuple<?> tuple = createWithOf(expected);
            ShortStream stream = tuple.stream();

            assertArrayEquals(expected, stream.toArray());
            assertEquals(arity, tuple.stream().count());
            assertEquals(arity * (arity + 1) / 2, tuple.stream().sum());
        }

        @Test
        void streamSupportsFiltering() {
            assertEquals(2, ShortTuple.of((short) 5, (short) 10, (short) 15).stream().filter(s -> s > 7).count());
        }
    }

    @Nested
    class AcceptTests {

        @Test
        void acceptTriplePassesWholeTupleToConsumer() {
            ShortTuple3 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3);
            List<Short> result = new ArrayList<>();
            tuple.accept(t -> {
                result.add(t._1);
                result.add(t._2);
                result.add(t._3);
            });
            assertEquals(List.of((short) 1, (short) 2, (short) 3), result);
        }

        @Test
        void acceptPairInvokesConsumerOnceWithComponentsInOrder() {
            ShortTuple2 tuple = ShortTuple.of((short) 3, (short) 5);
            List<Short> captured = new ArrayList<>();
            int[] product = { 0 };
            int[] sum = { 0 };

            tuple.accept((a, b) -> {
                captured.add(a);
                captured.add(b);
                product[0] = a * b;
                sum[0] = a + b;
            });

            assertEquals(List.of((short) 3, (short) 5), captured);
            assertEquals(15, product[0]);
            assertEquals(8, sum[0]);
        }

        @Test
        void acceptPairPropagatesConsumerException() {
            ShortTuple2 pair = ShortTuple.of((short) 3, (short) 4);
            assertThrows(IllegalArgumentException.class, () -> pair.accept((a, b) -> {
                throw new IllegalArgumentException("test");
            }));
        }

        @Test
        void acceptTripleInvokesConsumerOnceWithComponentsInOrder() {
            ShortTuple3 tuple = ShortTuple.of((short) 3, (short) 4, (short) 5);
            List<Short> captured = new ArrayList<>();
            int[] sum = { 0 };

            tuple.accept((a, b, c) -> {
                captured.add(a);
                captured.add(b);
                captured.add(c);
                sum[0] = a + b + c;
            });

            assertEquals(List.of((short) 3, (short) 4, (short) 5), captured);
            assertEquals(12, sum[0]);
        }
    }

    @Nested
    class MapTests {

        @Test
        void mapPairSupportsArithmeticConstantAndExceptionPropagation() {
            ShortTuple2 pair = ShortTuple.of((short) 3, (short) 4);
            assertEquals("test", pair.map((a, b) -> "test"));
            assertEquals(12, (int) pair.map((a, b) -> a * b));
            assertEquals(1, (int) ShortTuple.of((short) 10, (short) 3).map((a, b) -> a % b));

            assertThrows(IllegalArgumentException.class, () -> pair.map((a, b) -> {
                throw new IllegalArgumentException("test");
            }));
        }

        @Test
        void mapTripleSupportsWholeTupleAndUnpackedTransformations() {
            ShortTuple3 triple = ShortTuple.of((short) 1, (short) 2, (short) 3);
            assertEquals(6, (int) triple.map(t -> t._1 + t._2 + t._3));
            assertEquals("test", triple.map((a, b, c) -> "test"));
            assertEquals(6, (int) triple.map((a, b, c) -> a * b * c));
            assertEquals(24, (int) ShortTuple.of((short) 2, (short) 3, (short) 4).map((l, w, h) -> l * w * h));
        }
    }

    @Nested
    class FilterTests {

        @Test
        void filterPairReturnsPresentOnMatchEmptyOnMismatchAndPropagatesExceptions() {
            ShortTuple2 pair = ShortTuple.of((short) 3, (short) 4);
            assertTrue(pair.filter((a, b) -> true).isPresent());
            assertFalse(pair.filter((a, b) -> false).isPresent());

            Optional<ShortTuple2> matchedSum = pair.filter((a, b) -> a + b > 5);
            assertTrue(matchedSum.isPresent());
            assertEquals(pair, matchedSum.get());
            assertFalse(pair.filter((a, b) -> a + b > 10).isPresent());
            assertFalse(ShortTuple.of((short) 1, (short) 1).filter((a, b) -> a + b > 5).isPresent());

            Optional<ShortTuple2> matchedOrder = pair.filter((a, b) -> a < b);
            assertTrue(matchedOrder.isPresent());
            assertEquals(pair, matchedOrder.get());
            assertFalse(pair.filter((a, b) -> a > b).isPresent());
            assertFalse(ShortTuple.of((short) 20, (short) 10).filter((a, b) -> a < b).isPresent());

            assertThrows(IllegalArgumentException.class, () -> pair.filter((a, b) -> {
                throw new IllegalArgumentException("test");
            }));
        }

        @Test
        void filterTripleSupportsWholeTupleAndUnpackedPredicates() {
            ShortTuple3 triple = ShortTuple.of((short) 1, (short) 2, (short) 3);
            Optional<ShortTuple3> wholeMatch = triple.filter(t -> t._1 == (short) 1);
            assertTrue(wholeMatch.isPresent());
            assertEquals(triple, wholeMatch.get());
            assertFalse(triple.filter(t -> t._1 == (short) 99).isPresent());

            assertTrue(triple.filter((a, b, c) -> true).isPresent());
            assertFalse(triple.filter((a, b, c) -> false).isPresent());

            Optional<ShortTuple3> sumMatch = triple.filter((a, b, c) -> a + b + c > 5);
            assertTrue(sumMatch.isPresent());
            assertEquals(triple, sumMatch.get());
            assertFalse(triple.filter((a, b, c) -> a + b + c > 10).isPresent());

            Optional<ShortTuple3> orderMatch = triple.filter((a, b, c) -> a < b && b < c);
            assertTrue(orderMatch.isPresent());
            assertEquals(triple, orderMatch.get());
            assertFalse(triple.filter((a, b, c) -> a > b).isPresent());
            assertFalse(ShortTuple.of((short) 3, (short) 2, (short) 1).filter((a, b, c) -> a < b && b < c).isPresent());
        }
    }

    @Nested
    class ToOptionalTests {

        @Test
        void toOptionalWrapsTuple() {
            ShortTuple3 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3);
            var result = tuple.toOptional();
            assertTrue(result.isPresent());
            assertEquals(tuple, result.get());
        }
    }

    @Nested
    class HashCodeTests {

        @ParameterizedTest(name = "arity {0}")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void hashCodeMatchesArrayHashAndIsConsistentAcrossAllArities(int arity) {
            short[] values = sampleValues(arity);
            ShortTuple<?> first = createWithOf(values);
            ShortTuple<?> second = createWithOf(values);

            assertEquals(first.hashCode(), first.hashCode());
            assertEquals(first.hashCode(), second.hashCode());
            assertEquals(java.util.Arrays.hashCode(values), first.hashCode());
        }

        @Test
        void hashCodeMatchesFormulaAndDistinguishesDifferentValues() {
            assertEquals(1, ShortTuple.of().hashCode());
            assertEquals(31 + 5, ShortTuple.of((short) 5).hashCode());
            assertEquals(31 * (31 + 5) + 10, ShortTuple.of((short) 5, (short) 10).hashCode());

            assertNotEquals(ShortTuple.of((short) 1).hashCode(), ShortTuple.of((short) 2).hashCode());
            assertNotEquals(ShortTuple.of((short) 5, (short) 10, (short) 15).hashCode(), ShortTuple.of((short) 5, (short) 10, (short) 16).hashCode());
        }

        @Test
        void permutedTriplesCanShareHashWithoutBeingEqual() {
            final ShortTuple3 first = ShortTuple.of((short) 1, (short) 0, (short) 32);
            final ShortTuple3 second = ShortTuple.of((short) 0, (short) 32, (short) 1);

            assertEquals(first.hashCode(), second.hashCode());
            assertNotEquals(first, second);
            assertNotEquals(second, first);
        }
    }

    @Nested
    class EqualsTests {

        @ParameterizedTest(name = "arity {0}: equality value contract")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void equalsAllAritiesObeysValueContract(int arity) {
            short[] values = sampleValues(arity);
            ShortTuple<?> tuple = createWithOf(values);
            // A separately constructed empty value verifies equality independently of the factory singleton.
            ShortTuple<?> equal = arity == 0 ? new ShortTuple0() : createWithOf(values.clone());
            ShortTuple<?> third = arity == 0 ? new ShortTuple0() : createWithOf(values.clone());

            assertNotSame(tuple, equal);
            assertNotSame(equal, third);
            assertTrue(tuple.equals(tuple));
            assertTrue(tuple.equals(equal));
            assertTrue(equal.equals(tuple));
            assertTrue(equal.equals(third));
            assertTrue(tuple.equals(third), "equality must be transitive");
            assertEquals(tuple.hashCode(), equal.hashCode());
            assertFalse(tuple.equals(null));
            assertFalse(tuple.equals("not a tuple"));
            assertFalse(tuple.equals(new Object()));

            for (int i = 0; i < arity; i++) {
                short[] changed = values.clone();
                changed[i] = (short) (changed[i] + 1);
                ShortTuple<?> different = createWithOf(changed);
                assertFalse(tuple.equals(different), "component " + i);
                assertFalse(different.equals(tuple), "component " + i);
                assertNotEquals(tuple.hashCode(), different.hashCode(), "component " + i + " should affect hashCode");
            }

            for (int otherArity = 0; otherArity <= 9; otherArity++) {
                if (otherArity != arity) {
                    ShortTuple<?> differentArity = createWithOf(java.util.Arrays.copyOf(values, otherArity));
                    assertFalse(tuple.equals(differentArity), "different arity " + otherArity);
                    assertFalse(differentArity.equals(tuple), "reverse comparison with arity " + otherArity);
                }
            }
        }

        @Test
        void equalsSwappedComponentsAreDistinct() {
            assertNotEquals(ShortTuple.of((short) 5, (short) 10), ShortTuple.of((short) 10, (short) 5));
            assertNotEquals(ShortTuple.of((short) 5, (short) 10, (short) 15), ShortTuple.of((short) 15, (short) 10, (short) 5));
        }
    }

    @Nested
    class ToStringTests {

        @Test
        void toStringEmptyTupleFormatsEmptyParentheses() {
            ShortTuple0 concrete = ShortTuple.of();
            ShortTuple<?> base = concrete;
            assertEquals("()", concrete.toString());
            assertEquals("()", base.toString());
        }

        @ParameterizedTest(name = "formats {0} as {1}")
        @MethodSource("formattedValues")
        void toStringFormatsComponentsInOrder(short[] values, String expected) {
            assertEquals(expected, createWithOf(values).toString());
        }

        private static java.util.stream.Stream<Arguments> formattedValues() {
            return java.util.stream.Stream.of(Arguments.of(new short[] { 1 }, "(1)"), Arguments.of(new short[] { 1, 2 }, "(1, 2)"),
                    Arguments.of(new short[] { -5, 0, 5 }, "(-5, 0, 5)"), Arguments.of(new short[] { 1, 2, 3 }, "(1, 2, 3)"),
                    Arguments.of(new short[] { 1, 2, 3, 4 }, "(1, 2, 3, 4)"), Arguments.of(new short[] { 1, 2, 3, 4, 5 }, "(1, 2, 3, 4, 5)"),
                    Arguments.of(new short[] { 1, 2, 3, 4, 5, 6 }, "(1, 2, 3, 4, 5, 6)"),
                    Arguments.of(new short[] { 1, 2, 3, 4, 5, 6, 7 }, "(1, 2, 3, 4, 5, 6, 7)"),
                    Arguments.of(new short[] { 1, 2, 3, 4, 5, 6, 7, 8 }, "(1, 2, 3, 4, 5, 6, 7, 8)"),
                    Arguments.of(new short[] { 1, 2, 3, 4, 5, 6, 7, 8, 9 }, "(1, 2, 3, 4, 5, 6, 7, 8, 9)"));
        }
    }

    @Nested
    class ContractTests {

        @ParameterizedTest(name = "arity {0}: default exports are detached")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        @SuppressWarnings("deprecation")
        void defaultConstructorsExportDefaultValuesInIndependentArrays(int arity) {
            ShortTuple<?> tuple = switch (arity) {
                case 1 -> new ShortTuple1();
                case 2 -> new ShortTuple2();
                case 3 -> new ShortTuple3();
                case 4 -> new ShortTuple4();
                case 5 -> new ShortTuple5();
                case 6 -> new ShortTuple6();
                case 7 -> new ShortTuple7();
                case 8 -> new ShortTuple8();
                case 9 -> new ShortTuple9();
                default -> throw new IllegalArgumentException("Unsupported tuple arity: " + arity);
            };
            short[] expected = new short[arity];
            short[] first = tuple.toArray();
            short[] second = tuple.toArray();

            assertEquals(arity, tuple.arity());
            assertArrayEquals(expected, first);
            assertArrayEquals(expected, second);
            assertNotSame(first, second);
            first[0] = 1;
            assertArrayEquals(expected, second, "each export must have independent storage");
            assertArrayEquals(expected, tuple.toArray(), "mutating an export must not affect the tuple");
        }

        @Test
        void emptyTupleObeysEmptyValueContract() {
            ShortTuple0 empty = ShortTuple.of();

            assertThrows(NoSuchElementException.class, empty::min);
            assertThrows(NoSuchElementException.class, empty::max);
            assertThrows(NoSuchElementException.class, empty::median);
            assertThrows(NoSuchElementException.class, empty::lowerMedian);
            assertTrue(empty.average().isEmpty());
            assertEquals(0, empty.sum());

            short[] a1 = empty.toArray();
            short[] a2 = empty.toArray();
            assertEquals(0, a1.length);
            assertNotSame(a1, a2);

            ShortList l1 = empty.toList();
            ShortList l2 = empty.toList();
            assertTrue(l1.isEmpty());
            assertNotSame(l1, l2);
            l1.add((short) 7);
            assertEquals(1, l1.size());
            assertTrue(empty.toList().isEmpty());

            int[] invoked = { 0 };
            empty.forEach(v -> invoked[0]++);
            assertEquals(0, invoked[0]);

            assertEquals(0, empty.stream().count());
            assertEquals("()", empty.toString());
            assertEquals(1, empty.hashCode());
            assertTrue(empty.equals(empty));
            assertTrue(empty.equals(new ShortTuple0()));
            assertFalse(empty.equals(null));
            assertFalse(empty.equals("()"));
            assertFalse(empty.equals(ShortTuple.of((short) 0)));
        }

        @Test
        void unsortedTuple4PreservesValuesAcrossOperations() {
            final ShortTuple4 tuple = ShortTuple.of((short) 9, (short) 2, (short) 5, (short) 1);
            final short[] firstArray = tuple.toArray();
            final short[] secondArray = tuple.toArray();
            final List<Short> visited = new ArrayList<>();

            tuple.forEach(visited::add);

            assertEquals(1, tuple.min());
            assertEquals(9, tuple.max());
            assertEquals(2, tuple.lowerMedian());
            assertEquals(17, tuple.sum());
            assertEquals(4.25, tuple.average().getAsDouble());
            assertArrayEquals(new short[] { 9, 2, 5, 1 }, firstArray);
            assertArrayEquals(firstArray, secondArray);
            assertNotSame(firstArray, secondArray);
            assertEquals(ShortList.of((short) 9, (short) 2, (short) 5, (short) 1), tuple.toList());
            assertEquals(visited, tuple.stream().boxed().toList());
            assertEquals(tuple.hashCode(), ShortTuple.of((short) 9, (short) 2, (short) 5, (short) 1).hashCode());
            assertTrue(tuple.equals(tuple));
            assertTrue(tuple.equals(ShortTuple.of((short) 9, (short) 2, (short) 5, (short) 1)));
            assertFalse(tuple.equals(ShortTuple.of((short) 9, (short) 2, (short) 5, (short) 2)));
            assertFalse(tuple.equals(null));
            assertFalse(tuple.equals("not a tuple"));
            assertEquals("(9, 2, 5, 1)", tuple.toString());
            assertArrayEquals(new short[] { 1, 5, 2, 9 }, tuple.reversed().toArray());
        }
    }

    @SuppressWarnings("deprecation")
    private static ShortTuple<?> createWithOf(short[] values) {
        return switch (values.length) {
            case 0 -> ShortTuple.of();
            case 1 -> ShortTuple.of(values[0]);
            case 2 -> ShortTuple.of(values[0], values[1]);
            case 3 -> ShortTuple.of(values[0], values[1], values[2]);
            case 4 -> ShortTuple.of(values[0], values[1], values[2], values[3]);
            case 5 -> ShortTuple.of(values[0], values[1], values[2], values[3], values[4]);
            case 6 -> ShortTuple.of(values[0], values[1], values[2], values[3], values[4], values[5]);
            case 7 -> ShortTuple.of(values[0], values[1], values[2], values[3], values[4], values[5], values[6]);
            case 8 -> ShortTuple.of(values[0], values[1], values[2], values[3], values[4], values[5], values[6], values[7]);
            case 9 -> ShortTuple.of(values[0], values[1], values[2], values[3], values[4], values[5], values[6], values[7], values[8]);
            default -> throw new IllegalArgumentException("Unsupported tuple arity: " + values.length);
        };
    }

    @SuppressWarnings("deprecation")
    private static short[] publicFields(ShortTuple<?> tuple) {
        return switch (tuple) {
            case ShortTuple0 ignored -> new short[0];
            case ShortTuple1 t -> new short[] { t._1 };
            case ShortTuple2 t -> new short[] { t._1, t._2 };
            case ShortTuple3 t -> new short[] { t._1, t._2, t._3 };
            case ShortTuple4 t -> new short[] { t._1, t._2, t._3, t._4 };
            case ShortTuple5 t -> new short[] { t._1, t._2, t._3, t._4, t._5 };
            case ShortTuple6 t -> new short[] { t._1, t._2, t._3, t._4, t._5, t._6 };
            case ShortTuple7 t -> new short[] { t._1, t._2, t._3, t._4, t._5, t._6, t._7 };
            case ShortTuple8 t -> new short[] { t._1, t._2, t._3, t._4, t._5, t._6, t._7, t._8 };
            case ShortTuple9 t -> new short[] { t._1, t._2, t._3, t._4, t._5, t._6, t._7, t._8, t._9 };
        };
    }

    private static short[] sampleValues(int arity) {
        short[] values = { 1, 2, 3, 4, 5, 6, 7, 8, 9 };
        return java.util.Arrays.copyOf(values, arity);
    }
}
