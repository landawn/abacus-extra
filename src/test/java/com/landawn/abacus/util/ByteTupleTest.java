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

import com.landawn.abacus.util.ByteTuple.ByteTuple0;
import com.landawn.abacus.util.ByteTuple.ByteTuple1;
import com.landawn.abacus.util.ByteTuple.ByteTuple2;
import com.landawn.abacus.util.ByteTuple.ByteTuple3;
import com.landawn.abacus.util.ByteTuple.ByteTuple4;
import com.landawn.abacus.util.ByteTuple.ByteTuple5;
import com.landawn.abacus.util.ByteTuple.ByteTuple6;
import com.landawn.abacus.util.ByteTuple.ByteTuple7;
import com.landawn.abacus.util.ByteTuple.ByteTuple8;
import com.landawn.abacus.util.ByteTuple.ByteTuple9;
import com.landawn.abacus.util.stream.ByteStream;
import com.landawn.abacus.util.u.Optional;

class ByteTupleTest {

    @Nested
    class OfTests {

        @Test
        void ofZeroArgumentsReturnsSharedEmptyTuple() {
            ByteTuple0 empty = ByteTuple.of();
            assertEquals(0, empty.arity());
            assertSame(empty, ByteTuple.of());
            assertArrayEquals(new byte[0], empty.toArray());
        }

        @ParameterizedTest(name = "of {0}")
        @MethodSource("factoryInputs")
        void ofPreservesFieldsAndOrderAcrossAllArities(byte[] values) {
            ByteTuple<?> tuple = createWithOf(values);

            assertEquals(values.length, tuple.arity());
            assertArrayEquals(values, publicFields(tuple));
            assertArrayEquals(values, tuple.toArray());
        }

        private static java.util.stream.Stream<byte[]> factoryInputs() {
            return java.util.stream.Stream.of(new byte[] { 1 }, new byte[] { 1, 2 }, new byte[] { 1, 2, 3 }, new byte[] { 1, 2, 3, 4 },
                    new byte[] { 1, 2, 3, 4, 5 }, new byte[] { 1, 2, 3, 4, 5, 6 }, new byte[] { 1, 2, 3, 4, 5, 6, 7 }, new byte[] { 1, 2, 3, 4, 5, 6, 7, 8 },
                    new byte[] { 1, 2, 3, 4, 5, 6, 7, 8, 9 });
        }
    }

    @Nested
    @SuppressWarnings("deprecation")
    class FromTests {

        @ParameterizedTest(name = "from {0}")
        @NullAndEmptySource
        void fromNullOrEmptyReturnsZeroArityTuple(byte[] values) {
            ByteTuple0 tuple = assertInstanceOf(ByteTuple0.class, ByteTuple.from(values));
            assertEquals(0, tuple.arity());
            assertSame(ByteTuple.of(), tuple);
        }

        @ParameterizedTest(name = "from {0}")
        @MethodSource("arrayInputs")
        void fromSelectsArityAndPreservesEveryField(byte[] values, Class<? extends ByteTuple<?>> expectedType) {
            ByteTuple<?> tuple = assertInstanceOf(expectedType, ByteTuple.from(values.clone()));

            assertEquals(values.length, tuple.arity());
            assertArrayEquals(values, publicFields(tuple));
        }

        private static java.util.stream.Stream<Arguments> arrayInputs() {
            return java.util.stream.Stream.of(Arguments.of(new byte[] { 1 }, ByteTuple1.class), Arguments.of(new byte[] { 1, 2 }, ByteTuple2.class),
                    Arguments.of(new byte[] { 1, 2, 3 }, ByteTuple3.class), Arguments.of(new byte[] { 1, 2, 3, 4 }, ByteTuple4.class),
                    Arguments.of(new byte[] { 1, 2, 3, 4, 5 }, ByteTuple5.class), Arguments.of(new byte[] { 1, 2, 3, 4, 5, 6 }, ByteTuple6.class),
                    Arguments.of(new byte[] { 1, 2, 3, 4, 5, 6, 7 }, ByteTuple7.class), Arguments.of(new byte[] { 1, 2, 3, 4, 5, 6, 7, 8 }, ByteTuple8.class),
                    Arguments.of(new byte[] { 1, 2, 3, 4, 5, 6, 7, 8, 9 }, ByteTuple9.class));
        }

        @Test
        void fromChangingSourceArrayPreservesFields() {
            byte[] values = { 1, 2, 3 };
            ByteTuple3 tuple = assertInstanceOf(ByteTuple3.class, ByteTuple.from(values));
            values[0] = 99;
            assertEquals((byte) 1, tuple._1);
        }

        @ParameterizedTest(name = "from {0}")
        @MethodSource("oversizedInputs")
        void fromTenElementsRejectsUnsupportedArity(byte[] values) {
            assertThrows(IllegalArgumentException.class, () -> ByteTuple.from(values));
        }

        private static java.util.stream.Stream<byte[]> oversizedInputs() {
            return java.util.stream.Stream.of(new byte[10], new byte[] { 1, 2, 3, 4, 5, 6, 7, 8, 9, 10 });
        }

        @Test
        void fromDefaultValuesSelectsArityForEveryLength() {
            for (int i = 0; i <= 9; i++) {
                byte[] array = new byte[i];
                ByteTuple<?> tuple = ByteTuple.from(array);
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
            ByteTuple<?> tuple = createWithOf(sampleValues(arity));
            assertEquals(arity, tuple.arity());
        }
    }

    @Nested
    class MinTests {

        @ParameterizedTest(name = "min {0} = {1}")
        @MethodSource("minInputs")
        void minReturnsSmallestComponent(byte[] values, byte expected) {
            assertEquals(expected, createWithOf(values).min());
        }

        private static java.util.stream.Stream<Arguments> minInputs() {
            return java.util.stream.Stream.of(Arguments.of(new byte[] { 42 }, (byte) 42), Arguments.of(new byte[] { 1, 2 }, (byte) 1),
                    Arguments.of(new byte[] { 30, 10 }, (byte) 10), Arguments.of(new byte[] { Byte.MIN_VALUE, Byte.MAX_VALUE }, Byte.MIN_VALUE),
                    Arguments.of(new byte[] { 3, 1, 2 }, (byte) 1), Arguments.of(new byte[] { -10, -20, -30 }, (byte) -30),
                    Arguments.of(new byte[] { -10, 0, 10 }, (byte) -10), Arguments.of(new byte[] { -10, 20, -30 }, (byte) -30),
                    Arguments.of(new byte[] { 0, 0, 0 }, (byte) 0), Arguments.of(new byte[] { -5, 10, -3, 8 }, (byte) -5),
                    Arguments.of(new byte[] { 5, 2, 8, 1, 9 }, (byte) 1));
        }

        @Test
        void minEmptyTupleThrowsNoSuchElementException() {
            ByteTuple0 concrete = ByteTuple.of();
            ByteTuple<?> base = concrete;
            assertThrows(NoSuchElementException.class, concrete::min);
            assertThrows(NoSuchElementException.class, base::min);
        }
    }

    @Nested
    class MaxTests {

        @ParameterizedTest(name = "max {0} = {1}")
        @MethodSource("maxInputs")
        void maxReturnsLargestComponent(byte[] values, byte expected) {
            assertEquals(expected, createWithOf(values).max());
        }

        private static java.util.stream.Stream<Arguments> maxInputs() {
            return java.util.stream.Stream.of(Arguments.of(new byte[] { 42 }, (byte) 42), Arguments.of(new byte[] { 1, 2 }, (byte) 2),
                    Arguments.of(new byte[] { 30, 10 }, (byte) 30), Arguments.of(new byte[] { Byte.MIN_VALUE, Byte.MAX_VALUE }, Byte.MAX_VALUE),
                    Arguments.of(new byte[] { 10, 30, 20 }, (byte) 30), Arguments.of(new byte[] { -10, -20, -30 }, (byte) -10),
                    Arguments.of(new byte[] { -10, 0, 10 }, (byte) 10), Arguments.of(new byte[] { -10, 20, -30 }, (byte) 20),
                    Arguments.of(new byte[] { 0, 0, 0 }, (byte) 0), Arguments.of(new byte[] { -5, 10, -3, 8 }, (byte) 10),
                    Arguments.of(new byte[] { 5, 2, 8, 1, 9 }, (byte) 9));
        }

        @Test
        void maxEmptyTupleThrowsNoSuchElementException() {
            ByteTuple0 concrete = ByteTuple.of();
            ByteTuple<?> base = concrete;
            assertThrows(NoSuchElementException.class, concrete::max);
            assertThrows(NoSuchElementException.class, base::max);
        }
    }

    @Nested
    class SumTests {

        @ParameterizedTest(name = "sum {0} = {1}")
        @MethodSource("sumInputs")
        void sumAddsEveryComponent(byte[] values, int expected) {
            assertEquals(expected, createWithOf(values).sum());
        }

        private static java.util.stream.Stream<Arguments> sumInputs() {
            return java.util.stream.Stream.of(Arguments.of(new byte[] { 42 }, 42), Arguments.of(new byte[] { 1, 2 }, 3),
                    Arguments.of(new byte[] { Byte.MAX_VALUE, Byte.MAX_VALUE }, 254), Arguments.of(new byte[] { 1, 2, 3 }, 6),
                    Arguments.of(new byte[] { -10, -20, -30 }, -60), Arguments.of(new byte[] { -10, 0, 10 }, 0), Arguments.of(new byte[] { -10, 20, -30 }, -20),
                    Arguments.of(new byte[] { 0, 0, 0 }, 0), Arguments.of(new byte[] { -5, 10, -3, 8 }, 10),
                    Arguments.of(new byte[] { 10, 20, 30, 40, 50 }, 150));
        }

        @Test
        void sumEmptyTupleReturnsZero() {
            ByteTuple0 concrete = ByteTuple.of();
            ByteTuple<?> base = concrete;
            assertEquals(0, concrete.sum());
            assertEquals(0, base.sum());
        }
    }

    @Nested
    class AverageTests {

        @ParameterizedTest(name = "average {0} = {1}")
        @MethodSource("averageInputs")
        void averageReturnsArithmeticMean(byte[] values, double expected) {
            assertEquals(expected, createWithOf(values).average().getAsDouble());
        }

        private static java.util.stream.Stream<Arguments> averageInputs() {
            return java.util.stream.Stream.of(Arguments.of(new byte[] { 42 }, 42.0), Arguments.of(new byte[] { 1, 2 }, 1.5),
                    Arguments.of(new byte[] { Byte.MIN_VALUE, Byte.MAX_VALUE }, -0.5), Arguments.of(new byte[] { 1, 2, 3 }, 2.0),
                    Arguments.of(new byte[] { -10, 0, 10 }, 0.0), Arguments.of(new byte[] { 0, 0, 0 }, 0.0),
                    Arguments.of(new byte[] { 10, 20, 30, 40, 50 }, 30.0));
        }

        @Test
        void averageEmptyTupleReturnsEmptyOptional() {
            ByteTuple0 concrete = ByteTuple.of();
            ByteTuple<?> base = concrete;
            assertTrue(concrete.average().isEmpty());
            assertTrue(base.average().isEmpty());
        }
    }

    @Nested
    class MedianTests {

        @ParameterizedTest(name = "{0}")
        @MethodSource("medianInputs")
        void medianAndLowerMedianMatchForSmallAndEvenArities(String scenario, ByteTuple<?> tuple, double median, byte lowerMedian) {
            assertEquals(median, tuple.median(), scenario);
            assertEquals(lowerMedian, tuple.lowerMedian(), scenario);
        }

        private static List<Arguments> medianInputs() {
            return List.of(Arguments.of("singleton", ByteTuple.of((byte) 1), 1.0, (byte) 1),
                    Arguments.of("pair", ByteTuple.of((byte) 1, (byte) 2), 1.5, (byte) 1),
                    Arguments.of("triple", ByteTuple.of((byte) 1, (byte) 2, (byte) 3), 2.0, (byte) 2),
                    Arguments.of("even arity four", ByteTuple.of((byte) 10, (byte) 20, (byte) 30, (byte) 40), 25.0, (byte) 20));
        }

        @Test
        void emptyTupleHasNoMedian() {
            ByteTuple0 concrete = ByteTuple.of();
            ByteTuple<?> base = concrete;
            assertThrows(NoSuchElementException.class, concrete::median);
            assertThrows(NoSuchElementException.class, base::median);
        }

        @Test
        void tuple4MedianAndLowerMedianCoverAll24PermutationsAndEdgeCases() {
            byte[][] cases = { { Byte.MIN_VALUE, (byte) -1, (byte) 0, Byte.MAX_VALUE }, { (byte) 1, (byte) 2, (byte) 3, (byte) 4 },
                    { (byte) -40, (byte) -30, (byte) -20, (byte) -10 }, { (byte) 5, (byte) 5, (byte) 10, (byte) 10 },
                    { (byte) 5, (byte) 5, (byte) 5, (byte) 10 }, { (byte) 1, (byte) 2, (byte) 2, (byte) 3 },
                    { Byte.MIN_VALUE, Byte.MIN_VALUE, Byte.MAX_VALUE, Byte.MAX_VALUE }, { (byte) 7, (byte) 7, (byte) 7, (byte) 7 } };

            for (byte[] input : cases) {
                int[] count = { 0 };
                forEachPermutation(input.clone(), 0, p -> {
                    count[0]++;
                    byte[] sorted = p.clone();
                    java.util.Arrays.sort(sorted);
                    ByteTuple4 tuple = ByteTuple.of(p[0], p[1], p[2], p[3]);
                    assertEquals((sorted[1] + sorted[2]) / 2d, tuple.median());
                    assertEquals(sorted[1], tuple.lowerMedian());
                });
                assertEquals(24, count[0]);
            }
        }

        @Test
        void tuple5MedianAndLowerMedianCoverAll120PermutationsAndEdgeCases() {
            byte[][] cases = { { Byte.MIN_VALUE, (byte) -1, (byte) 0, (byte) 1, Byte.MAX_VALUE }, { (byte) 10, (byte) 20, (byte) 30, (byte) 40, (byte) 50 },
                    { (byte) 1, (byte) 2, (byte) 2, (byte) 2, (byte) 3 }, { (byte) 1, (byte) 1, (byte) 2, (byte) 3, (byte) 3 },
                    { Byte.MIN_VALUE, Byte.MIN_VALUE, (byte) 0, Byte.MAX_VALUE, Byte.MAX_VALUE }, { (byte) -10, (byte) -10, (byte) -10, (byte) 5, (byte) 5 },
                    { (byte) -10, (byte) -10, (byte) 5, (byte) 5, (byte) 5 }, { (byte) 5, (byte) 5, (byte) 5, (byte) 5, (byte) 5 } };

            for (byte[] input : cases) {
                int[] count = { 0 };
                forEachPermutation(input.clone(), 0, p -> {
                    count[0]++;
                    byte[] sorted = p.clone();
                    java.util.Arrays.sort(sorted);
                    ByteTuple5 tuple = ByteTuple.of(p[0], p[1], p[2], p[3], p[4]);
                    assertEquals(sorted[2], tuple.median());
                    assertEquals(sorted[2], tuple.lowerMedian());
                });
                assertEquals(120, count[0]);
            }
        }

        private static void forEachPermutation(byte[] arr, int start, java.util.function.Consumer<byte[]> consumer) {
            if (start == arr.length) {
                consumer.accept(arr);
                return;
            }
            for (int i = start; i < arr.length; i++) {
                byte tmp = arr[start];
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
        void lowerMedianSelectsLowerMiddleValue(byte[] values, byte expected) {
            assertEquals(expected, createWithOf(values).lowerMedian());
        }

        private static java.util.stream.Stream<Arguments> lowerMedianInputs() {
            return java.util.stream.Stream.of(Arguments.of(new byte[] { 42 }, (byte) 42), Arguments.of(new byte[] { 30, 10 }, (byte) 10),
                    Arguments.of(new byte[] { 3, 1, 2 }, (byte) 2), Arguments.of(new byte[] { -10, 0, 10 }, (byte) 0),
                    Arguments.of(new byte[] { 10, 20, 30, 40 }, (byte) 20), Arguments.of(new byte[] { 5, 2, 8, 1, 9 }, (byte) 5),
                    Arguments.of(new byte[] { 9, 1, 7, 3, 5, 11 }, (byte) 5), Arguments.of(new byte[] { 9, 1, 7, 3, 5, 11, 13, 15 }, (byte) 7),
                    Arguments.of(new byte[] { 9, 1, 7, 3, 5, 11, 13, 15, 17 }, (byte) 9));
        }

        @Test
        void lowerMedianEmptyTupleThrowsNoSuchElementException() {
            ByteTuple0 concrete = ByteTuple.of();
            ByteTuple<?> base = concrete;
            assertThrows(NoSuchElementException.class, concrete::lowerMedian);
            assertThrows(NoSuchElementException.class, base::lowerMedian);
        }
    }

    @Nested
    class ReversedTests {

        @ParameterizedTest(name = "arity {0} returns same instance")
        @ValueSource(ints = { 0, 1 })
        void reversedEmptyAndSingletonReturnSameInstance(int arity) {
            ByteTuple<?> tuple = createWithOf(sampleValues(arity));
            ByteTuple<?> reversed = tuple.reversed();

            assertNotNull(reversed);
            assertSame(tuple, reversed);
            assertEquals(arity, reversed.arity());
            assertEquals(tuple, reversed);
        }

        @ParameterizedTest(name = "reverse all fields at arity {0}")
        @ValueSource(ints = { 2, 3, 4, 5, 6, 7, 8, 9 })
        void reversedPreservesTypeAndReversesEveryField(int arity) {
            byte[] values = sampleValues(arity);
            ByteTuple<?> tuple = createWithOf(values);
            ByteTuple<?> reversed = tuple.reversed();

            assertInstanceOf(tuple.getClass(), reversed);
            assertNotSame(tuple, reversed);
            assertArrayEquals(values, publicFields(tuple));
            byte[] fields = publicFields(reversed);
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
            byte[] values = sampleValues(arity);
            ByteTuple<?> tuple = createWithOf(values);
            for (byte value : values) {
                assertTrue(tuple.contains(value), "missing component " + value);
            }
            assertFalse(tuple.contains((byte) 0));
            assertFalse(tuple.contains((byte) 100));
        }

        @Test
        void containsHandlesZeroAndBoundaryValues() {
            ByteTuple3 zeros = ByteTuple.of((byte) 0, (byte) 0, (byte) 0);
            assertTrue(zeros.contains((byte) 0));
            assertFalse(zeros.contains((byte) 1));

            ByteTuple3 bounds = ByteTuple.of(Byte.MIN_VALUE, (byte) 0, Byte.MAX_VALUE);
            assertTrue(bounds.contains(Byte.MIN_VALUE));
            assertTrue(bounds.contains((byte) 0));
            assertTrue(bounds.contains(Byte.MAX_VALUE));
            assertFalse(bounds.contains((byte) 1));
        }
    }

    @Nested
    class ToArrayTests {

        @Test
        void toArrayReturnsDistinctCopiesAndMutationLeavesTupleUnchanged() {
            ByteTuple3 tuple = ByteTuple.of((byte) 10, (byte) 20, (byte) 30);
            byte[] array1 = tuple.toArray();
            byte[] array2 = tuple.toArray();

            assertNotSame(array1, array2);
            assertArrayEquals(new byte[] { 10, 20, 30 }, array1);

            array1[0] = 99;
            assertEquals((byte) 10, tuple._1);
            assertEquals((byte) 10, array2[0]);
        }

        @Test
        void toArrayEmptyTupleReturnsDistinctEmptyArrays() {
            ByteTuple0 tuple = ByteTuple.of();
            byte[] first = tuple.toArray();
            byte[] second = tuple.toArray();

            assertNotNull(first);
            assertEquals(0, first.length);
            assertNotSame(first, second);
        }

        @ParameterizedTest(name = "toArray at arity {0}")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void toArrayExportsEveryComponentAcrossNonEmptyArities(int arity) {
            byte[] expected = sampleValues(arity);
            ByteTuple<?> tuple = createWithOf(expected);
            byte[] exported = tuple.toArray();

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
            byte[] expected = sampleValues(arity);
            ByteList list = createWithOf(expected).toList();

            assertNotNull(list);
            assertEquals(arity, list.size());
            assertEquals(arity == 0, list.isEmpty());
            for (int i = 0; i < arity; i++) {
                assertEquals(expected[i], list.get(i));
            }
        }

        @Test
        void toListMutationLeavesTupleAndSubsequentExportsUnchanged() {
            ByteTuple0 empty = ByteTuple.of();
            ByteList emptyList1 = empty.toList();
            ByteList emptyList2 = empty.toList();
            assertNotSame(emptyList1, emptyList2);
            emptyList1.add((byte) 7);
            assertTrue(empty.toList().isEmpty());

            ByteTuple3 tuple = ByteTuple.of((byte) 10, (byte) 20, (byte) 30);
            ByteList list = tuple.toList();
            list.set(0, (byte) 99);
            assertEquals((byte) 10, tuple._1);
            assertEquals((byte) 10, tuple.toList().get(0));
        }
    }

    @Nested
    class ForEachTests {

        @ParameterizedTest(name = "visits every component in order at arity {0}")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void forEachVisitsEveryComponentInOrder(int arity) {
            byte[] expected = sampleValues(arity);
            ByteTuple<?> tuple = createWithOf(expected);
            List<Byte> values = new ArrayList<>();
            int[] sum = { 0 };
            tuple.forEach(b -> {
                values.add(b);
                sum[0] += b;
            });

            assertEquals(arity, values.size());
            assertEquals(arity * (arity + 1) / 2, sum[0]);
            for (int i = 0; i < arity; i++) {
                assertEquals(expected[i], values.get(i));
            }
        }

        @Test
        void forEachPropagatesConsumerException() {
            ByteTuple2 tuple = ByteTuple.of((byte) 10, (byte) 20);
            assertThrows(RuntimeException.class, () -> tuple.forEach(b -> {
                if (b == 20) {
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
            byte[] expected = sampleValues(arity);
            ByteTuple<?> tuple = createWithOf(expected);
            ByteStream stream = tuple.stream();

            assertArrayEquals(expected, stream.toArray());
            assertEquals(arity, tuple.stream().count());
            assertEquals(arity * (arity + 1) / 2, tuple.stream().sum());
        }

        @Test
        void streamSupportsFiltering() {
            assertEquals(1, ByteTuple.of((byte) 10, (byte) 20).stream().filter(b -> b > 15).count());
            assertEquals(2, ByteTuple.of((byte) 10, (byte) 20, (byte) 30).stream().filter(b -> b > 15).count());
        }
    }

    @Nested
    class AcceptTests {

        @Test
        void acceptTriplePassesWholeTupleToConsumer() {
            ByteTuple3 tuple = ByteTuple.of((byte) 1, (byte) 2, (byte) 3);
            List<Byte> result = new ArrayList<>();
            tuple.accept(t -> {
                result.add(t._1);
                result.add(t._2);
                result.add(t._3);
            });
            assertEquals(List.of((byte) 1, (byte) 2, (byte) 3), result);
        }

        @Test
        void acceptPairInvokesConsumerOnceWithComponentsInOrder() {
            ByteTuple2 tuple = ByteTuple.of((byte) 10, (byte) 20);
            List<Byte> results = new ArrayList<>();
            List<Integer> sums = new ArrayList<>();

            tuple.accept((a, b) -> {
                results.add(a);
                results.add(b);
                sums.add(a + b);
            });

            assertEquals(List.of((byte) 10, (byte) 20), results);
            assertEquals(List.of(30), sums);
        }

        @Test
        void acceptTripleInvokesConsumerOnceWithComponentsInOrder() {
            ByteTuple3 tuple = ByteTuple.of((byte) 10, (byte) 20, (byte) 30);
            List<Byte> results = new ArrayList<>();
            List<Integer> sums = new ArrayList<>();

            tuple.accept((a, b, c) -> {
                results.add(a);
                results.add(b);
                results.add(c);
                sums.add(a + b + c);
            });

            assertEquals(List.of((byte) 10, (byte) 20, (byte) 30), results);
            assertEquals(List.of(60), sums);
        }
    }

    @Nested
    class MapTests {

        @Test
        void mapPairSupportsArithmeticAndConstantTransformations() {
            ByteTuple2 pair = ByteTuple.of((byte) 10, (byte) 20);
            assertEquals("test", pair.map((a, b) -> "test"));
            assertEquals(30, (int) pair.map((a, b) -> a + b));
            assertEquals(12, (int) ByteTuple.of((byte) 3, (byte) 4).map((a, b) -> a * b));
        }

        @Test
        void mapTripleSupportsWholeTupleAndUnpackedTransformations() {
            ByteTuple3 small = ByteTuple.of((byte) 1, (byte) 2, (byte) 3);
            assertEquals(6, (int) small.map(t -> t._1 + t._2 + t._3));
            assertEquals("test", small.map((a, b, c) -> "test"));
            assertEquals(6, (int) small.map((a, b, c) -> a * b * c));

            ByteTuple3 tens = ByteTuple.of((byte) 10, (byte) 20, (byte) 30);
            assertEquals(60, (int) tens.map((a, b, c) -> a + b + c));
            assertEquals((byte) 30, (byte) ByteTuple.of((byte) 10, (byte) 30, (byte) 20).map((a, b, c) -> (byte) Math.max(a, Math.max(b, c))));
        }
    }

    @Nested
    class FilterTests {

        @Test
        void filterPairReturnsPresentOnMatchAndEmptyOnMismatch() {
            ByteTuple2 ascending = ByteTuple.of((byte) 10, (byte) 20);
            assertTrue(ascending.filter((a, b) -> true).isPresent());
            assertFalse(ascending.filter((a, b) -> false).isPresent());

            Optional<ByteTuple2> matchedOrder = ascending.filter((a, b) -> a < b);
            assertTrue(matchedOrder.isPresent());
            assertEquals(ascending, matchedOrder.get());
            assertFalse(ascending.filter((a, b) -> a > b).isPresent());

            ByteTuple2 descending = ByteTuple.of((byte) 20, (byte) 10);
            assertFalse(descending.filter((a, b) -> a < b).isPresent());

            ByteTuple2 pair = ByteTuple.of((byte) 3, (byte) 4);
            Optional<ByteTuple2> matchedSum = pair.filter((a, b) -> a + b > 5);
            assertTrue(matchedSum.isPresent());
            assertEquals(pair, matchedSum.get());
            assertFalse(pair.filter((a, b) -> a + b > 10).isPresent());
        }

        @Test
        void filterTripleSupportsWholeTupleAndUnpackedPredicates() {
            ByteTuple3 small = ByteTuple.of((byte) 1, (byte) 2, (byte) 3);
            Optional<ByteTuple3> wholeMatch = small.filter(t -> t._1 == (byte) 1);
            assertTrue(wholeMatch.isPresent());
            assertEquals(small, wholeMatch.get());
            assertFalse(small.filter(t -> t._1 == (byte) 99).isPresent());

            assertTrue(small.filter((a, b, c) -> true).isPresent());
            assertFalse(small.filter((a, b, c) -> false).isPresent());

            Optional<ByteTuple3> sumMatch = small.filter((a, b, c) -> a + b + c > 5);
            assertTrue(sumMatch.isPresent());
            assertEquals(small, sumMatch.get());
            assertFalse(small.filter((a, b, c) -> a + b + c > 10).isPresent());

            ByteTuple3 ascending = ByteTuple.of((byte) 10, (byte) 20, (byte) 30);
            Optional<ByteTuple3> orderMatch = ascending.filter((a, b, c) -> a < b && b < c);
            assertTrue(orderMatch.isPresent());
            assertEquals(ascending, orderMatch.get());
            assertFalse(ascending.filter((a, b, c) -> a > b).isPresent());
            assertFalse(ascending.filter((a, b, c) -> a > c).isPresent());

            ByteTuple3 descending = ByteTuple.of((byte) 30, (byte) 20, (byte) 10);
            assertFalse(descending.filter((a, b, c) -> a < b && b < c).isPresent());
        }
    }

    @Nested
    class ToOptionalTests {

        @Test
        void toOptionalWrapsTuple() {
            ByteTuple3 tuple = ByteTuple.of((byte) 1, (byte) 2, (byte) 3);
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
            byte[] values = sampleValues(arity);
            ByteTuple<?> first = createWithOf(values);
            ByteTuple<?> second = createWithOf(values);

            assertEquals(first.hashCode(), first.hashCode());
            assertEquals(first.hashCode(), second.hashCode());
            assertEquals(java.util.Arrays.hashCode(values), first.hashCode());
            assertEquals(CommonUtil.hashCode(first.toArray()), first.hashCode());
        }

        @Test
        void hashCodeMatchesFormulaAndDistinguishesOrderAndValues() {
            assertEquals(1, ByteTuple.of().hashCode());
            assertEquals(31 + 10, ByteTuple.of((byte) 10).hashCode());
            assertEquals(31 + 20, ByteTuple.of((byte) 20).hashCode());
            assertEquals(31 * (31 + 10) + 20, ByteTuple.of((byte) 10, (byte) 20).hashCode());

            assertNotEquals(ByteTuple.of((byte) 10, (byte) 20).hashCode(), ByteTuple.of((byte) 20, (byte) 10).hashCode());
            assertNotEquals(ByteTuple.of((byte) 10, (byte) 20, (byte) 30).hashCode(), ByteTuple.of((byte) 10, (byte) 20, (byte) 31).hashCode());
        }

        @Test
        void permutedTriplesCanShareHashWithoutBeingEqual() {
            final ByteTuple3 first = ByteTuple.of((byte) 1, (byte) 0, (byte) 32);
            final ByteTuple3 second = ByteTuple.of((byte) 0, (byte) 32, (byte) 1);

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
            byte[] values = sampleValues(arity);
            ByteTuple<?> tuple = createWithOf(values);
            // A separately constructed empty value verifies equality independently of the factory singleton.
            ByteTuple<?> equal = arity == 0 ? new ByteTuple0() : createWithOf(values.clone());
            ByteTuple<?> third = arity == 0 ? new ByteTuple0() : createWithOf(values.clone());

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
            assertFalse(tuple.equals(10));
            assertFalse(tuple.equals(new Object()));

            for (int i = 0; i < arity; i++) {
                byte[] changed = values.clone();
                changed[i] = (byte) (changed[i] + 1);
                ByteTuple<?> different = createWithOf(changed);
                assertFalse(tuple.equals(different), "component " + i);
                assertFalse(different.equals(tuple), "component " + i);
                assertNotEquals(tuple.hashCode(), different.hashCode(), "component " + i + " should affect hashCode");
            }

            for (int otherArity = 0; otherArity <= 9; otherArity++) {
                if (otherArity != arity) {
                    ByteTuple<?> differentArity = createWithOf(java.util.Arrays.copyOf(values, otherArity));
                    assertFalse(tuple.equals(differentArity), "different arity " + otherArity);
                    assertFalse(differentArity.equals(tuple), "reverse comparison with arity " + otherArity);
                }
            }
        }

        @Test
        void equalsSwappedComponentsAreDistinct() {
            ByteTuple2 pair1 = ByteTuple.of((byte) 10, (byte) 20);
            ByteTuple2 pair2 = ByteTuple.of((byte) 20, (byte) 10);
            assertNotEquals(pair1, pair2);
            assertEquals((byte) 10, pair1._1);
            assertEquals((byte) 20, pair2._1);

            assertNotEquals(ByteTuple.of((byte) 10, (byte) 20, (byte) 30), ByteTuple.of((byte) 30, (byte) 20, (byte) 10));
        }
    }

    @Nested
    class ToStringTests {

        @Test
        void toStringEmptyTupleFormatsEmptyParentheses() {
            ByteTuple0 concrete = ByteTuple.of();
            ByteTuple<?> base = concrete;
            assertEquals("()", concrete.toString());
            assertEquals("()", base.toString());
        }

        @ParameterizedTest(name = "formats {0} as {1}")
        @MethodSource("formattedValues")
        void toStringFormatsComponentsInOrder(byte[] values, String expected) {
            assertEquals(expected, createWithOf(values).toString());
        }

        private static java.util.stream.Stream<Arguments> formattedValues() {
            return java.util.stream.Stream.of(Arguments.of(new byte[] { 1 }, "(1)"), Arguments.of(new byte[] { 1, 2 }, "(1, 2)"),
                    Arguments.of(new byte[] { -1, 0, 1 }, "(-1, 0, 1)"), Arguments.of(new byte[] { 1, 2, 3 }, "(1, 2, 3)"),
                    Arguments.of(new byte[] { 1, 2, 3, 4 }, "(1, 2, 3, 4)"), Arguments.of(new byte[] { 1, 2, 3, 4, 5 }, "(1, 2, 3, 4, 5)"),
                    Arguments.of(new byte[] { 1, 2, 3, 4, 5, 6 }, "(1, 2, 3, 4, 5, 6)"),
                    Arguments.of(new byte[] { 1, 2, 3, 4, 5, 6, 7 }, "(1, 2, 3, 4, 5, 6, 7)"),
                    Arguments.of(new byte[] { 1, 2, 3, 4, 5, 6, 7, 8 }, "(1, 2, 3, 4, 5, 6, 7, 8)"),
                    Arguments.of(new byte[] { 1, 2, 3, 4, 5, 6, 7, 8, 9 }, "(1, 2, 3, 4, 5, 6, 7, 8, 9)"));
        }
    }

    @Nested
    class ContractTests {

        @ParameterizedTest(name = "arity {0}: default exports are detached")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        @SuppressWarnings("deprecation")
        void defaultConstructorsExportDefaultValuesInIndependentArrays(int arity) {
            ByteTuple<?> tuple = switch (arity) {
                case 1 -> new ByteTuple1();
                case 2 -> new ByteTuple2();
                case 3 -> new ByteTuple3();
                case 4 -> new ByteTuple4();
                case 5 -> new ByteTuple5();
                case 6 -> new ByteTuple6();
                case 7 -> new ByteTuple7();
                case 8 -> new ByteTuple8();
                case 9 -> new ByteTuple9();
                default -> throw new IllegalArgumentException("Unsupported tuple arity: " + arity);
            };
            byte[] expected = new byte[arity];
            byte[] first = tuple.toArray();
            byte[] second = tuple.toArray();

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
            ByteTuple0 empty = ByteTuple.of();

            assertThrows(NoSuchElementException.class, empty::min);
            assertThrows(NoSuchElementException.class, empty::max);
            assertThrows(NoSuchElementException.class, empty::median);
            assertThrows(NoSuchElementException.class, empty::lowerMedian);
            assertTrue(empty.average().isEmpty());
            assertEquals(0, empty.sum());

            byte[] a1 = empty.toArray();
            byte[] a2 = empty.toArray();
            assertEquals(0, a1.length);
            assertNotSame(a1, a2);

            ByteList l1 = empty.toList();
            ByteList l2 = empty.toList();
            assertTrue(l1.isEmpty());
            assertNotSame(l1, l2);
            l1.add((byte) 7);
            assertEquals(1, l1.size());
            assertTrue(empty.toList().isEmpty());

            int[] invoked = { 0 };
            empty.forEach(v -> invoked[0]++);
            assertEquals(0, invoked[0]);

            assertEquals(0, empty.stream().count());
            assertEquals("()", empty.toString());
            assertEquals(1, empty.hashCode());
            assertTrue(empty.equals(empty));
            assertTrue(empty.equals(new ByteTuple0()));
            assertFalse(empty.equals(null));
            assertFalse(empty.equals("()"));
            assertFalse(empty.equals(ByteTuple.of((byte) 0)));
        }

        @Test
        void unsortedTuple4PreservesValuesAcrossOperations() {
            final ByteTuple4 tuple = ByteTuple.of((byte) 9, (byte) 2, (byte) 5, (byte) 1);
            final byte[] firstArray = tuple.toArray();
            final byte[] secondArray = tuple.toArray();
            final List<Byte> visited = new ArrayList<>();

            tuple.forEach(visited::add);

            assertEquals(1, tuple.min());
            assertEquals(9, tuple.max());
            assertEquals(2, tuple.lowerMedian());
            assertEquals(17, tuple.sum());
            assertEquals(4.25, tuple.average().getAsDouble());
            assertArrayEquals(new byte[] { 9, 2, 5, 1 }, firstArray);
            assertArrayEquals(firstArray, secondArray);
            assertNotSame(firstArray, secondArray);
            assertEquals(ByteList.of((byte) 9, (byte) 2, (byte) 5, (byte) 1), tuple.toList());
            assertEquals(visited, tuple.stream().boxed().toList());
            assertEquals(tuple.hashCode(), ByteTuple.of((byte) 9, (byte) 2, (byte) 5, (byte) 1).hashCode());
            assertTrue(tuple.equals(tuple));
            assertTrue(tuple.equals(ByteTuple.of((byte) 9, (byte) 2, (byte) 5, (byte) 1)));
            assertFalse(tuple.equals(ByteTuple.of((byte) 9, (byte) 2, (byte) 5, (byte) 2)));
            assertFalse(tuple.equals(null));
            assertFalse(tuple.equals("not a tuple"));
            assertEquals("(9, 2, 5, 1)", tuple.toString());
            assertArrayEquals(new byte[] { 1, 5, 2, 9 }, tuple.reversed().toArray());
        }
    }

    @SuppressWarnings("deprecation")
    private static ByteTuple<?> createWithOf(byte[] values) {
        return switch (values.length) {
            case 0 -> ByteTuple.of();
            case 1 -> ByteTuple.of(values[0]);
            case 2 -> ByteTuple.of(values[0], values[1]);
            case 3 -> ByteTuple.of(values[0], values[1], values[2]);
            case 4 -> ByteTuple.of(values[0], values[1], values[2], values[3]);
            case 5 -> ByteTuple.of(values[0], values[1], values[2], values[3], values[4]);
            case 6 -> ByteTuple.of(values[0], values[1], values[2], values[3], values[4], values[5]);
            case 7 -> ByteTuple.of(values[0], values[1], values[2], values[3], values[4], values[5], values[6]);
            case 8 -> ByteTuple.of(values[0], values[1], values[2], values[3], values[4], values[5], values[6], values[7]);
            case 9 -> ByteTuple.of(values[0], values[1], values[2], values[3], values[4], values[5], values[6], values[7], values[8]);
            default -> throw new IllegalArgumentException("Unsupported tuple arity: " + values.length);
        };
    }

    @SuppressWarnings("deprecation")
    private static byte[] publicFields(ByteTuple<?> tuple) {
        return switch (tuple) {
            case ByteTuple0 ignored -> new byte[0];
            case ByteTuple1 t -> new byte[] { t._1 };
            case ByteTuple2 t -> new byte[] { t._1, t._2 };
            case ByteTuple3 t -> new byte[] { t._1, t._2, t._3 };
            case ByteTuple4 t -> new byte[] { t._1, t._2, t._3, t._4 };
            case ByteTuple5 t -> new byte[] { t._1, t._2, t._3, t._4, t._5 };
            case ByteTuple6 t -> new byte[] { t._1, t._2, t._3, t._4, t._5, t._6 };
            case ByteTuple7 t -> new byte[] { t._1, t._2, t._3, t._4, t._5, t._6, t._7 };
            case ByteTuple8 t -> new byte[] { t._1, t._2, t._3, t._4, t._5, t._6, t._7, t._8 };
            case ByteTuple9 t -> new byte[] { t._1, t._2, t._3, t._4, t._5, t._6, t._7, t._8, t._9 };
        };
    }

    private static byte[] sampleValues(int arity) {
        byte[] values = { 1, 2, 3, 4, 5, 6, 7, 8, 9 };
        return java.util.Arrays.copyOf(values, arity);
    }
}
