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
import com.landawn.abacus.util.u.Optional;
import com.landawn.abacus.util.stream.ByteStream;

class ByteTupleTest {

    @Nested
    class OfTests {

        @ParameterizedTest(name = "of {0}")
        @MethodSource("factoryInputs")
        void of_allArities_preservesFieldsAndOrder(byte[] values) {
            ByteTuple<?> tuple = createWithOf(values);

            assertEquals(values.length, tuple.arity());
            assertArrayEquals(values, publicFields(tuple));
            assertArrayEquals(values, tuple.toArray());
        }

        private static java.util.stream.Stream<byte[]> factoryInputs() {
            return java.util.stream.Stream.of(new byte[] { 1 }, new byte[] { 10 }, new byte[] { 1, 2 }, new byte[] { 10, 20 }, new byte[] { 1, 2, 3 },
                    new byte[] { 10, 20, 30 }, new byte[] { 1, 2, 3, 4 }, new byte[] { 10, 20, 30, 40 }, new byte[] { 1, 2, 3, 4, 5 },
                    new byte[] { 10, 20, 30, 40, 50 }, new byte[] { 1, 2, 3, 4, 5, 6 }, new byte[] { 10, 20, 30, 40, 50, 60 },
                    new byte[] { 1, 2, 3, 4, 5, 6, 7 }, new byte[] { 10, 20, 30, 40, 50, 60, 70 }, new byte[] { 1, 2, 3, 4, 5, 6, 7, 8 },
                    new byte[] { 10, 20, 30, 40, 50, 60, 70, 80 }, new byte[] { 1, 2, 3, 4, 5, 6, 7, 8, 9 }, new byte[] { 10, 20, 30, 40, 50, 60, 70, 80, 90 });
        }
    }

    @Nested
    class FromTests {

        @ParameterizedTest(name = "from {0}")
        @NullAndEmptySource
        void from_nullOrEmpty_returnsZeroArityTuple(byte[] values) {
            ByteTuple0 tuple = assertInstanceOf(ByteTuple0.class, ByteTuple.from(values));
            assertEquals(0, tuple.arity());
        }

        @ParameterizedTest(name = "from {0}")
        @MethodSource("arrayInputs")
        void from_selectsArityAndPreservesEveryField(byte[] values, Class<? extends ByteTuple<?>> expectedType) {
            ByteTuple<?> tuple = assertInstanceOf(expectedType, ByteTuple.from(values.clone()));

            assertEquals(values.length, tuple.arity());
            assertArrayEquals(values, publicFields(tuple));
        }

        private static java.util.stream.Stream<Arguments> arrayInputs() {
            return java.util.stream.Stream.of(Arguments.of(new byte[] { 10 }, ByteTuple1.class), Arguments.of(new byte[] { 1 }, ByteTuple1.class),
                    Arguments.of(new byte[] { 10, 20 }, ByteTuple2.class), Arguments.of(new byte[] { 1, 2 }, ByteTuple2.class),
                    Arguments.of(new byte[] { 10, 20, 30 }, ByteTuple3.class), Arguments.of(new byte[] { 1, 2, 3 }, ByteTuple3.class),
                    Arguments.of(new byte[] { 1, 2, 3, 4 }, ByteTuple4.class), Arguments.of(new byte[] { 1, 2, 3, 4, 5 }, ByteTuple5.class),
                    Arguments.of(new byte[] { 10, 20, 30, 40, 50 }, ByteTuple5.class), Arguments.of(new byte[] { 1, 2, 3, 4, 5, 6 }, ByteTuple6.class),
                    Arguments.of(new byte[] { 1, 2, 3, 4, 5, 6, 7 }, ByteTuple7.class), Arguments.of(new byte[] { 1, 2, 3, 4, 5, 6, 7, 8 }, ByteTuple8.class),
                    Arguments.of(new byte[] { 1, 2, 3, 4, 5, 6, 7, 8, 9 }, ByteTuple9.class),
                    Arguments.of(new byte[] { 10, 20, 30, 40, 50, 60, 70, 80, 90 }, ByteTuple9.class));
        }

        @ParameterizedTest(name = "from {0}")
        @MethodSource("oversizedInputs")
        void from_tenElements_rejectsUnsupportedArity(byte[] values) {
            assertThrows(IllegalArgumentException.class, () -> ByteTuple.from(values));
        }

        private static java.util.stream.Stream<byte[]> oversizedInputs() {
            return java.util.stream.Stream.of(new byte[10], new byte[] { 1, 2, 3, 4, 5, 6, 7, 8, 9, 10 });
        }

        @Test
        void from_defaultValues_selectsArityForEveryLength() {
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

        @ParameterizedTest(name = "{0}")
        @MethodSource("arityCases")
        void arity_inputCases_returnsElementCount(String scenario, ByteTuple<?> tuple, int expected) {
            assertEquals(expected, tuple.arity(), scenario);
        }

        private static java.util.stream.Stream<Arguments> arityCases() {
            return java.util.stream.Stream.of(Arguments.of("from(new byte[0])", ByteTuple.from(new byte[0]), 0),
                    Arguments.of("of((byte)1)", ByteTuple.of((byte) 1), 1), Arguments.of("of((byte)1, (byte)2)", ByteTuple.of((byte) 1, (byte) 2), 2),
                    Arguments.of("of((byte)1, (byte)2, (byte)3)", ByteTuple.of((byte) 1, (byte) 2, (byte) 3), 3),
                    Arguments.of("of((byte)1, (byte)2, (byte)3, (byte)4)", ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4), 4),
                    Arguments.of("of((byte)1, (byte)2, (byte)3, (byte)4, (byte)5)", ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5), 5),
                    Arguments.of("of((byte)1, (byte)2, (byte)3, (byte)4, (byte)5, (byte)6)",
                            ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5, (byte) 6), 6),
                    Arguments.of("of((byte)1, (byte)2, (byte)3, (byte)4, (byte)5, (byte)6, (byte)7)",
                            ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5, (byte) 6, (byte) 7), 7),
                    Arguments.of("of((byte)1, (byte)2, (byte)3, (byte)4, (byte)5, (byte)6, (byte)7, (byte)8)",
                            ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5, (byte) 6, (byte) 7, (byte) 8), 8),
                    Arguments.of("of((byte)1, (byte)2, (byte)3, (byte)4, (byte)5, (byte)6, (byte)7, (byte)8, (byte)9)",
                            ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5, (byte) 6, (byte) 7, (byte) 8, (byte) 9), 9));
        }
    }

    @Nested
    class MinTests {

        @ParameterizedTest(name = "min {0} = {1}")
        @MethodSource("minInputs")
        void min_returnsSmallestComponent(byte[] values, byte expected) {
            assertEquals(expected, createWithOf(values).min());
        }

        private static java.util.stream.Stream<Arguments> minInputs() {
            return java.util.stream.Stream.of(Arguments.of(new byte[] { 1 }, (byte) 1), Arguments.of(new byte[] { 42 }, (byte) 42),
                    Arguments.of(new byte[] { 10 }, (byte) 10), Arguments.of(new byte[] { 1, 2 }, (byte) 1), Arguments.of(new byte[] { 30, 10 }, (byte) 10),
                    Arguments.of(new byte[] { 20, 10 }, (byte) 10), Arguments.of(new byte[] { 1, 2, 3 }, (byte) 1),
                    Arguments.of(new byte[] { 3, 1, 2 }, (byte) 1), Arguments.of(new byte[] { 30, 10, 20 }, (byte) 10),
                    Arguments.of(new byte[] { 50, 30, 10, 40, 20 }, (byte) 10));
        }

        @Test
        void min_handlesNonemptyAndEmptyTuples() {
            ByteTuple.ByteTuple3 tuple = ByteTuple.of((byte) 30, (byte) 10, (byte) 20);
            assertEquals(10, tuple.min());

            var empty = assertInstanceOf(ByteTuple.ByteTuple0.class, ByteTuple.from(new byte[0]));
            assertThrows(NoSuchElementException.class, () -> empty.min());
        }

        @Test
        void minMaxMedian_largerTuple() {
            ByteTuple5 tuple = ByteTuple.of((byte) 5, (byte) 2, (byte) 8, (byte) 1, (byte) 9);
            assertEquals((byte) 1, tuple.min());
            assertEquals((byte) 9, tuple.max());
            assertEquals((byte) 5, tuple.lowerMedian());
        }

        @Test
        void min_concreteEmptyTuple_throwsNoSuchElementException() {
            var tuple = assertInstanceOf(ByteTuple0.class, ByteTuple.from(new byte[0]));
            assertThrows(NoSuchElementException.class, () -> tuple.min());
        }

        @Test
        void min_emptyTuple_throwsNoSuchElementException() {
            ByteTuple<?> tuple = ByteTuple.from(new byte[0]);
            assertThrows(NoSuchElementException.class, () -> tuple.min());
        }
    }

    @Nested
    class MaxTests {

        @ParameterizedTest(name = "max {0} = {1}")
        @MethodSource("maxInputs")
        void max_returnsLargestComponent(byte[] values, byte expected) {
            assertEquals(expected, createWithOf(values).max());
        }

        private static java.util.stream.Stream<Arguments> maxInputs() {
            return java.util.stream.Stream.of(Arguments.of(new byte[] { 1 }, (byte) 1), Arguments.of(new byte[] { 42 }, (byte) 42),
                    Arguments.of(new byte[] { 10 }, (byte) 10), Arguments.of(new byte[] { 1, 2 }, (byte) 2), Arguments.of(new byte[] { 30, 10 }, (byte) 30),
                    Arguments.of(new byte[] { 10, 20 }, (byte) 20), Arguments.of(new byte[] { 1, 2, 3 }, (byte) 3),
                    Arguments.of(new byte[] { 3, 1, 2 }, (byte) 3), Arguments.of(new byte[] { 10, 30, 20 }, (byte) 30),
                    Arguments.of(new byte[] { 30, 10, 20 }, (byte) 30), Arguments.of(new byte[] { 50, 30, 10, 40, 20 }, (byte) 50));
        }

        @Test
        void max_handlesNonemptyAndEmptyTuples() {
            ByteTuple.ByteTuple3 tuple = ByteTuple.of((byte) 30, (byte) 10, (byte) 20);
            assertEquals(30, tuple.max());

            var empty = assertInstanceOf(ByteTuple.ByteTuple0.class, ByteTuple.from(new byte[0]));
            assertThrows(NoSuchElementException.class, () -> empty.max());
        }

        @Test
        void max_concreteEmptyTuple_throwsNoSuchElementException() {
            var tuple = assertInstanceOf(ByteTuple0.class, ByteTuple.from(new byte[0]));
            assertThrows(NoSuchElementException.class, () -> tuple.max());
        }

        @Test
        void max_emptyTuple_throwsNoSuchElementException() {
            ByteTuple<?> tuple = ByteTuple.from(new byte[0]);
            assertThrows(NoSuchElementException.class, () -> tuple.max());
        }
    }

    @Nested
    class SumTests {

        @ParameterizedTest(name = "sum {0} = {1}")
        @MethodSource("sumInputs")
        void sum_addsEveryComponent(byte[] values, int expected) {
            assertEquals(expected, createWithOf(values).sum());
        }

        private static java.util.stream.Stream<Arguments> sumInputs() {
            return java.util.stream.Stream.of(Arguments.of(new byte[] { 1 }, 1), Arguments.of(new byte[] { 42 }, 42), Arguments.of(new byte[] { 10 }, 10),
                    Arguments.of(new byte[] { 1, 2 }, 3), Arguments.of(new byte[] { 10, 20 }, 30), Arguments.of(new byte[] { 1, 2, 3 }, 6),
                    Arguments.of(new byte[] { 10, 20, 30 }, 60), Arguments.of(new byte[] { 10, 20, 30, 40, 50 }, 150));
        }

        @Test
        void sum_handlesNonemptyAndEmptyTuples() {
            ByteTuple.ByteTuple3 tuple = ByteTuple.of((byte) 10, (byte) 20, (byte) 30);
            assertEquals(60, tuple.sum());

            var empty = assertInstanceOf(ByteTuple.ByteTuple0.class, ByteTuple.from(new byte[0]));
            assertEquals(0, empty.sum());
        }

        @Test
        void sum_concreteEmptyTuple_returnsZero() {
            var tuple = assertInstanceOf(ByteTuple0.class, ByteTuple.from(new byte[0]));
            assertEquals(0, tuple.sum());
        }

        @Test
        void sum_emptyTuple_returnsZero() {
            ByteTuple<?> tuple = ByteTuple.from(new byte[0]);
            assertEquals(0, tuple.sum());
        }
    }

    @Nested
    class AverageTests {

        @ParameterizedTest(name = "average {0} = {1}")
        @MethodSource("averageInputs")
        void average_returnsArithmeticMean(byte[] values, double expected) {
            assertEquals(expected, createWithOf(values).average().getAsDouble());
        }

        private static java.util.stream.Stream<Arguments> averageInputs() {
            return java.util.stream.Stream.of(Arguments.of(new byte[] { 1 }, 1.0), Arguments.of(new byte[] { 42 }, 42.0),
                    Arguments.of(new byte[] { 1, 2 }, 1.5), Arguments.of(new byte[] { 10, 20 }, 15.0), Arguments.of(new byte[] { 1, 2, 3 }, 2.0),
                    Arguments.of(new byte[] { 10, 20, 30 }, 20.0), Arguments.of(new byte[] { 10, 20, 30, 40, 50 }, 30.0));
        }

        @ParameterizedTest(name = "average {0} = {1} within {2}")
        @MethodSource("averageInputsWithinTolerance")
        void average_returnsArithmeticMeanWithinTolerance(byte[] values, double expected, double delta) {
            assertEquals(expected, createWithOf(values).average().getAsDouble(), delta);
        }

        private static java.util.stream.Stream<Arguments> averageInputsWithinTolerance() {
            return java.util.stream.Stream.of(Arguments.of(new byte[] { 1 }, 1.0, 0.001), Arguments.of(new byte[] { 10 }, 10.0, 0.0001),
                    Arguments.of(new byte[] { 1, 2, 3 }, 2.0, 0.001));
        }

        @Test
        void average_handlesNonemptyAndEmptyTuples() {
            ByteTuple.ByteTuple3 tuple = ByteTuple.of((byte) 10, (byte) 20, (byte) 30);
            assertEquals(20.0, tuple.average().getAsDouble());

            var empty = assertInstanceOf(ByteTuple.ByteTuple0.class, ByteTuple.from(new byte[0]));
            assertTrue(empty.average().isEmpty());
        }

        @Test
        void average_concreteEmptyTuple_returnsEmptyOptional() {
            var tuple = assertInstanceOf(ByteTuple0.class, ByteTuple.from(new byte[0]));
            assertTrue(tuple.average().isEmpty());
        }

        @Test
        void average_emptyTuple_returnsEmptyOptional() {
            ByteTuple<?> tuple = ByteTuple.from(new byte[0]);
            assertTrue(tuple.average().isEmpty());
        }
    }

    @Nested
    class MedianTests {

        @Test
        void median_singleton_comparesMedianWithLowerMedian() {
            ByteTuple.ByteTuple1 tuple = ByteTuple.of((byte) 1);
            assertEquals(1.0, tuple.median());
            assertEquals((byte) 1, tuple.lowerMedian());
        }

        @Test
        void median_pair_comparesMedianWithLowerMedian() {
            ByteTuple.ByteTuple2 tuple = ByteTuple.of((byte) 1, (byte) 2);
            assertEquals(1.5, tuple.median());
            assertEquals((byte) 1, tuple.lowerMedian());
        }

        @Test
        void median_triple_comparesMedianWithLowerMedian() {
            ByteTuple.ByteTuple3 tuple = ByteTuple.of((byte) 1, (byte) 2, (byte) 3);
            assertEquals(2.0, tuple.median());
            assertEquals((byte) 2, tuple.lowerMedian());
        }

        @Test
        void tuple4_medianAndLowerMedian_all24PermutationsAndEdgeCases() {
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
        void tuple5_medianAndLowerMedian_all120PermutationsAndEdgeCases() {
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
        void lowerMedian_selectsLowerMiddleValue(byte[] values, byte expected) {
            assertEquals(expected, createWithOf(values).lowerMedian());
        }

        private static java.util.stream.Stream<Arguments> lowerMedianInputs() {
            return java.util.stream.Stream.of(Arguments.of(new byte[] { 1 }, (byte) 1), Arguments.of(new byte[] { 42 }, (byte) 42),
                    Arguments.of(new byte[] { 10 }, (byte) 10), Arguments.of(new byte[] { 30, 10 }, (byte) 10), Arguments.of(new byte[] { 10, 20 }, (byte) 10),
                    Arguments.of(new byte[] { 3, 1, 2 }, (byte) 2), Arguments.of(new byte[] { 10, 30, 20 }, (byte) 20),
                    Arguments.of(new byte[] { 30, 10, 20 }, (byte) 20), Arguments.of(new byte[] { 10, 20, 30, 40 }, (byte) 20));
        }

        @Test
        void lowerMedian_evenArityDocExampleDiffersFromMedian() {
            final ByteTuple.ByteTuple4 t = ByteTuple.of((byte) 10, (byte) 20, (byte) 30, (byte) 40);
            assertEquals((byte) 20, t.lowerMedian());
            assertEquals(25.0, t.median());
        }

        @Test
        void lowerMedian_selectsOrderedComponent() {
            ByteTuple.ByteTuple3 tuple = ByteTuple.of((byte) 30, (byte) 10, (byte) 20);
            assertEquals(20, tuple.lowerMedian());

            var empty = assertInstanceOf(ByteTuple.ByteTuple0.class, ByteTuple.from(new byte[0]));
            assertThrows(NoSuchElementException.class, () -> empty.lowerMedian());
        }

        @Test
        void lowerMedian_emptyTuple_throwsNoSuchElementException() {
            var tuple = assertInstanceOf(ByteTuple0.class, ByteTuple.from(new byte[0]));
            assertThrows(NoSuchElementException.class, () -> tuple.lowerMedian());
        }

        @Test
        void lowerMedian_emptyBaseTuple_throwsNoSuchElementException() {
            ByteTuple<?> tuple = ByteTuple.from(new byte[0]);
            assertThrows(NoSuchElementException.class, () -> tuple.lowerMedian());
        }
    }

    @Nested
    class ReversedTests {

        @ParameterizedTest(name = "reverse all fields at arity {0}")
        @ValueSource(ints = { 2, 3, 4, 5, 6, 7, 8, 9 })
        void reversed_preservesTypeAndReversesEveryField(int arity) {
            byte[] values = sampleValues(arity);
            ByteTuple<?> tuple = createWithOf(values);
            ByteTuple<?> reversed = tuple.reversed();

            assertInstanceOf(tuple.getClass(), reversed);
            assertArrayEquals(values, publicFields(tuple));
            byte[] fields = publicFields(reversed);
            for (int i = 0; i < arity; i++) {
                assertEquals(values[arity - 1 - i], fields[i], "field " + (i + 1));
            }
        }

        @Test
        void reversed_singleton_returnsSameInstance() {
            ByteTuple.ByteTuple1 tuple = ByteTuple.of((byte) 1);
            ByteTuple.ByteTuple1 reversed = tuple.reversed();
            assertSame(tuple, reversed);
            assertEquals(1, reversed._1);
        }

        @Test
        void reversed_reversesElementOrder() {
            // Test Tuple0
            var empty = assertInstanceOf(ByteTuple.ByteTuple0.class, ByteTuple.from(new byte[0]));
            ByteTuple.ByteTuple0 reversedEmpty = empty.reversed();
            assertEquals(0, reversedEmpty.arity());

            // Test Tuple1
            ByteTuple.ByteTuple1 tuple1 = ByteTuple.of((byte) 10);
            ByteTuple.ByteTuple1 reversed1 = tuple1.reversed();
            assertEquals(10, reversed1._1);

            // Test Tuple2
            ByteTuple.ByteTuple2 tuple2 = ByteTuple.of((byte) 10, (byte) 20);
            ByteTuple.ByteTuple2 reversed2 = tuple2.reversed();
            assertEquals(20, reversed2._1);
            assertEquals(10, reversed2._2);

            // Test Tuple3
            ByteTuple.ByteTuple3 tuple3 = ByteTuple.of((byte) 10, (byte) 20, (byte) 30);
            ByteTuple.ByteTuple3 reversed3 = tuple3.reversed();
            assertEquals(30, reversed3._1);
            assertEquals(20, reversed3._2);
            assertEquals(10, reversed3._3);

            // Test larger tuples
            ByteTuple.ByteTuple5 tuple5 = ByteTuple.of((byte) 10, (byte) 20, (byte) 30, (byte) 40, (byte) 50);
            ByteTuple.ByteTuple5 reversed5 = tuple5.reversed();
            assertEquals(50, reversed5._1);
            assertEquals(40, reversed5._2);
            assertEquals(30, reversed5._3);
            assertEquals(20, reversed5._4);
            assertEquals(10, reversed5._5);
        }

        @Test
        void reversed_concreteEmptyTuple_preservesEmptyValue() {
            var tuple = assertInstanceOf(ByteTuple0.class, ByteTuple.from(new byte[0]));
            ByteTuple<ByteTuple0> reversed = tuple.reversed();
            assertNotNull(reversed);
            assertEquals(0, reversed.arity());
        }

        @Test
        void reversed_emptyTuple_preservesEmptyValue() {
            ByteTuple<?> tuple = ByteTuple.from(new byte[0]);
            ByteTuple<?> reversed = tuple.reversed();
            assertNotNull(reversed);
            assertEquals(0, reversed.arity());
        }

        @Test
        void reversed_concreteEmptyTuple_preservesEmptyValue_nonNullResult() {
            var tuple = assertInstanceOf(ByteTuple0.class, ByteTuple.from(new byte[0]));
            ByteTuple0 reversed = tuple.reversed();
            assertNotNull(reversed);
            assertEquals(tuple, reversed);
        }

        @Test
        void reversed_concreteEmptyTuple_returnsSameInstance() {
            var tuple = assertInstanceOf(ByteTuple0.class, ByteTuple.from(new byte[0]));
            ByteTuple0 reversed = tuple.reversed();
            assertSame(tuple, reversed);
        }

        @Test
        void reversed_singleton_returnsSameInstance_multiplesOfTen() {
            ByteTuple1 tuple = ByteTuple.of((byte) 10);
            ByteTuple1 reversed = tuple.reversed();
            assertNotNull(reversed);
            assertSame(tuple, reversed);
            assertEquals((byte) 10, reversed._1);
        }

        @Test
        void reversed_pair_returnsDistinctTupleWithReversedFields() {
            ByteTuple2 tuple = ByteTuple.of((byte) 10, (byte) 20);
            ByteTuple2 reversed = tuple.reversed();
            assertNotNull(reversed);
            assertNotSame(tuple, reversed);
            assertEquals((byte) 20, reversed._1);
            assertEquals((byte) 10, reversed._2);
        }

        @Test
        void reversed_triple_returnsDistinctTupleWithReversedFields() {
            ByteTuple3 tuple = ByteTuple.of((byte) 10, (byte) 20, (byte) 30);
            ByteTuple3 reversed = tuple.reversed();
            assertNotNull(reversed);
            assertNotSame(tuple, reversed);
            assertEquals((byte) 30, reversed._1);
            assertEquals((byte) 20, reversed._2);
            assertEquals((byte) 10, reversed._3);
        }

        @Test
        void reversed_fiveComponents_reversesFieldOrder() {
            ByteTuple5 tuple = ByteTuple.of((byte) 10, (byte) 20, (byte) 30, (byte) 40, (byte) 50);
            ByteTuple5 reversed = tuple.reversed();
            assertNotNull(reversed);
            assertEquals((byte) 50, reversed._1);
            assertEquals((byte) 40, reversed._2);
            assertEquals((byte) 30, reversed._3);
            assertEquals((byte) 20, reversed._4);
            assertEquals((byte) 10, reversed._5);
        }
    }

    @Nested
    class ContainsTests {

        @ParameterizedTest(name = "arity {0}: contains checks every component")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void contains_checksEveryComponentAndRejectsMissingValue(int arity) {
            byte[] values = new byte[arity];
            for (int i = 0; i < arity; i++) {
                values[i] = (byte) (i + 1);
            }
            ByteTuple<?> tuple = ByteTuple.from(values);
            for (byte value : values) {
                assertTrue(tuple.contains(value), "missing component " + value);
            }
            assertFalse(tuple.contains((byte) 100));
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("containsCases")
        void contains_inputCases_matchExpectedMembership(String scenario, ByteTuple<?> tuple, byte[] present, byte[] absent) {
            for (byte value : present) {
                assertTrue(tuple.contains(value), scenario + ": expected to contain " + value);
            }
            for (byte value : absent) {
                assertFalse(tuple.contains(value), scenario + ": expected to exclude " + value);
            }
        }

        private static java.util.stream.Stream<Arguments> containsCases() {
            return java.util.stream.Stream.of(
                    Arguments.of("from(new byte[0])", ByteTuple.from(new byte[0]), new byte[] {}, new byte[] { (byte) 10, (byte) 1, (byte) 20 }),
                    Arguments.of("of((byte)1)", ByteTuple.of((byte) 1), new byte[] { (byte) 1 }, new byte[] { (byte) 99 }),
                    Arguments.of("of((byte)10)", ByteTuple.of((byte) 10), new byte[] { (byte) 10 }, new byte[] { (byte) 20 }),
                    Arguments.of("of((byte)1, (byte)2)", ByteTuple.of((byte) 1, (byte) 2), new byte[] { (byte) 1 }, new byte[] {}),
                    Arguments.of("of((byte)10, (byte)20)", ByteTuple.of((byte) 10, (byte) 20), new byte[] { (byte) 10, (byte) 20 }, new byte[] { (byte) 30 }),
                    Arguments.of("of((byte)1, (byte)2, (byte)3)", ByteTuple.of((byte) 1, (byte) 2, (byte) 3), new byte[] { (byte) 1, (byte) 2, (byte) 3 },
                            new byte[] { (byte) 99 }),
                    Arguments.of("of((byte)10, (byte)20, (byte)30)", ByteTuple.of((byte) 10, (byte) 20, (byte) 30),
                            new byte[] { (byte) 10, (byte) 20, (byte) 30 }, new byte[] { (byte) 40 }),
                    Arguments.of("of((byte)1, (byte)2, (byte)3, (byte)4)", ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4),
                            new byte[] { (byte) 2, (byte) 3, (byte) 4, (byte) 1 }, new byte[] { (byte) 99, (byte) 5 }),
                    Arguments.of("of((byte)1, (byte)2, (byte)3, (byte)4, (byte)5)", ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5),
                            new byte[] { (byte) 2, (byte) 3, (byte) 4, (byte) 5, (byte) 1 }, new byte[] { (byte) 99, (byte) 6 }),
                    Arguments.of("of((byte)10, (byte)20, (byte)30, (byte)40, (byte)50)", ByteTuple.of((byte) 10, (byte) 20, (byte) 30, (byte) 40, (byte) 50),
                            new byte[] { (byte) 10, (byte) 50 }, new byte[] { (byte) 60 }),
                    Arguments.of("of((byte)1, (byte)2, (byte)3, (byte)4, (byte)5, (byte)6)",
                            ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5, (byte) 6),
                            new byte[] { (byte) 2, (byte) 3, (byte) 4, (byte) 5, (byte) 6, (byte) 1 }, new byte[] { (byte) 99, (byte) 7 }),
                    Arguments.of("of((byte)1, (byte)2, (byte)3, (byte)4, (byte)5, (byte)6, (byte)7)",
                            ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5, (byte) 6, (byte) 7),
                            new byte[] { (byte) 2, (byte) 3, (byte) 4, (byte) 5, (byte) 6, (byte) 7, (byte) 1 }, new byte[] { (byte) 99, (byte) 8 }),
                    Arguments.of("of((byte)10, (byte)20, (byte)30, (byte)40, (byte)50, (byte)60, (byte)70)",
                            ByteTuple.of((byte) 10, (byte) 20, (byte) 30, (byte) 40, (byte) 50, (byte) 60, (byte) 70), new byte[] { (byte) 70 },
                            new byte[] { (byte) 80 }),
                    Arguments.of("of((byte)1, (byte)2, (byte)3, (byte)4, (byte)5, (byte)6, (byte)7, (byte)8)",
                            ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5, (byte) 6, (byte) 7, (byte) 8),
                            new byte[] { (byte) 2, (byte) 3, (byte) 4, (byte) 5, (byte) 6, (byte) 7, (byte) 8, (byte) 1 }, new byte[] { (byte) 99, (byte) 9 }),
                    Arguments.of("of((byte)1, (byte)2, (byte)3, (byte)4, (byte)5, (byte)6, (byte)7, (byte)8, (byte)9)",
                            ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5, (byte) 6, (byte) 7, (byte) 8, (byte) 9),
                            new byte[] { (byte) 2, (byte) 3, (byte) 4, (byte) 5, (byte) 6, (byte) 7, (byte) 8, (byte) 9, (byte) 1 },
                            new byte[] { (byte) 99, (byte) 10 }));
        }
    }

    @Nested
    class ToArrayTests {

        @Test
        void toArray_immutability() {
            ByteTuple2 tuple = ByteTuple.of((byte) 10, (byte) 20);
            byte[] array1 = tuple.toArray();
            byte[] array2 = tuple.toArray();
            assertNotSame(array1, array2);
        }

        @Test
        void toArray_independence() {
            ByteTuple3 tuple = ByteTuple.of((byte) 10, (byte) 20, (byte) 30);
            byte[] array = tuple.toArray();
            array[0] = 99;
            assertEquals((byte) 10, tuple._1); // Tuple should be unaffected
        }

        @Test
        void toArray_preservesElements() {
            ByteTuple.ByteTuple3 tuple = ByteTuple.of((byte) 10, (byte) 20, (byte) 30);
            byte[] array = tuple.toArray();
            assertEquals(3, array.length);
            assertEquals(10, array[0]);
            assertEquals(20, array[1]);
            assertEquals(30, array[2]);

            // Ensure it's a copy
            array[0] = 100;
            assertEquals(10, tuple._1);
        }

        @Test
        void toArray_triple_mutationLeavesOriginalValueUnchanged() {
            ByteTuple3 tuple = ByteTuple.of((byte) 10, (byte) 20, (byte) 30);
            byte[] array = tuple.toArray();
            assertArrayEquals(new byte[] { 10, 20, 30 }, array);

            // Verify it's a copy
            array[0] = 99;
            assertEquals((byte) 10, tuple._1);
        }

        @Test
        void toArrayModificationDoesNotAffectTuple() {
            ByteTuple3 tuple = ByteTuple.of((byte) 1, (byte) 2, (byte) 3);
            byte[] array = tuple.toArray();
            array[0] = (byte) 100;
            assertEquals((byte) 1, tuple._1);
        }

        @Test
        void toArray_concreteEmptyTuple_returnsEmptyArray() {
            var tuple = assertInstanceOf(ByteTuple0.class, ByteTuple.from(new byte[0]));
            byte[] array = tuple.toArray();
            assertEquals(0, array.length);
        }

        @Test
        void toArray_singleton_exportsExpectedArray_arrayComparison() {
            ByteTuple1 tuple = ByteTuple.of((byte) 1);
            byte[] array = tuple.toArray();
            assertArrayEquals(new byte[] { (byte) 1 }, array);
        }

        @Test
        void toArray_triple_exportsExpectedArray_startsWithOne() {
            ByteTuple3 tuple = ByteTuple.of((byte) 1, (byte) 2, (byte) 3);
            byte[] array = tuple.toArray();
            assertArrayEquals(new byte[] { (byte) 1, (byte) 2, (byte) 3 }, array);
        }

        @Test
        void toArray_concreteEmptyTuple_returnsEmptyArray_nonNullResult() {
            var tuple = assertInstanceOf(ByteTuple0.class, ByteTuple.from(new byte[0]));
            byte[] array = tuple.toArray();
            assertNotNull(array);
            assertEquals(0, array.length);
        }

        @Test
        void toArray_singleton_preservesLengthAndOrder() {
            ByteTuple1 tuple = ByteTuple.of((byte) 10);
            byte[] array = tuple.toArray();
            assertNotNull(array);
            assertEquals(1, array.length);
            assertEquals((byte) 10, array[0]);
        }

        @Test
        void toArray_singleton_exportsExpectedArray() {
            ByteTuple1 tuple = ByteTuple.of((byte) 10);
            byte[] array = tuple.toArray();
            assertArrayEquals(new byte[] { 10 }, array);
        }

        @Test
        void toArray_pair_exportsExpectedArray_multiplesOfTen() {
            ByteTuple2 tuple = ByteTuple.of((byte) 10, (byte) 20);
            byte[] array = tuple.toArray();
            assertNotNull(array);
            assertEquals(2, array.length);
            assertArrayEquals(new byte[] { 10, 20 }, array);
        }

        @Test
        void toArray_pair_exportsExpectedArray() {
            ByteTuple2 tuple = ByteTuple.of((byte) 10, (byte) 20);
            byte[] array = tuple.toArray();
            assertArrayEquals(new byte[] { 10, 20 }, array);
        }

        @Test
        void toArray_triple_exportsExpectedArray_multiplesOfTen() {
            ByteTuple3 tuple = ByteTuple.of((byte) 10, (byte) 20, (byte) 30);
            byte[] array = tuple.toArray();
            assertNotNull(array);
            assertArrayEquals(new byte[] { 10, 20, 30 }, array);
        }

        @Test
        void toArray_triple_exportsExpectedArray() {
            ByteTuple3 tuple = ByteTuple.of((byte) 10, (byte) 20, (byte) 30);
            byte[] array = tuple.toArray();
            assertArrayEquals(new byte[] { 10, 20, 30 }, array);
        }
    }

    @Nested
    class ToListTests {

        @Test
        void toList_independence() {
            ByteTuple3 tuple = ByteTuple.of((byte) 10, (byte) 20, (byte) 30);
            ByteList list = tuple.toList();
            list.set(0, (byte) 99);
            assertEquals((byte) 10, tuple._1); // Tuple should be unaffected
        }

        @Test
        void toList_preservesElements() {
            ByteTuple.ByteTuple3 tuple = ByteTuple.of((byte) 10, (byte) 20, (byte) 30);
            ByteList list = tuple.toList();
            assertEquals(3, list.size());
            assertEquals(10, list.get(0));
            assertEquals(20, list.get(1));
            assertEquals(30, list.get(2));
        }

        @Test
        void toList_concreteEmptyTuple_returnsEmptyList() {
            var tuple = assertInstanceOf(ByteTuple0.class, ByteTuple.from(new byte[0]));
            ByteList list = tuple.toList();
            assertEquals(0, list.size());
        }

        @Test
        void toList_singleton_preservesSizeAndOrder() {
            ByteTuple1 tuple = ByteTuple.of((byte) 1);
            ByteList list = tuple.toList();
            assertEquals(1, list.size());
            assertEquals((byte) 1, list.get(0));
        }

        @Test
        void toList_triple_preservesSizeAndOrder() {
            ByteTuple3 tuple = ByteTuple.of((byte) 1, (byte) 2, (byte) 3);
            ByteList list = tuple.toList();
            assertEquals(3, list.size());
            assertEquals((byte) 1, list.get(0));
            assertEquals((byte) 2, list.get(1));
            assertEquals((byte) 3, list.get(2));
        }

        @Test
        void toList_aritiesFourToNine_preservesSizeAndOrder() {
            ByteTuple4 tuple4 = ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4);
            ByteList list4 = tuple4.toList();
            assertEquals(4, list4.size());
            assertEquals((byte) 4, list4.get(3));

            ByteTuple9 tuple9 = ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5, (byte) 6, (byte) 7, (byte) 8, (byte) 9);
            ByteList list9 = tuple9.toList();
            assertEquals(9, list9.size());
            assertEquals((byte) 9, list9.get(8));
        }

        @Test
        void toList_concreteEmptyTuple_returnsEmptyList_nonNullResult() {
            var tuple = assertInstanceOf(ByteTuple0.class, ByteTuple.from(new byte[0]));
            ByteList list = tuple.toList();
            assertNotNull(list);
            assertEquals(0, list.size());
        }

        @Test
        void toList_concreteEmptyTuple_returnsEmptyList_isEmpty() {
            var tuple = assertInstanceOf(ByteTuple0.class, ByteTuple.from(new byte[0]));
            ByteList list = tuple.toList();
            assertNotNull(list);
            assertTrue(list.isEmpty());
        }

        @Test
        void toList_singleton_preservesSizeAndOrder_multiplesOfTen() {
            ByteTuple1 tuple = ByteTuple.of((byte) 10);
            ByteList list = tuple.toList();
            assertNotNull(list);
            assertEquals(1, list.size());
            assertEquals((byte) 10, list.get(0));
        }

        @Test
        void toList_pair_preservesSizeAndOrder() {
            ByteTuple2 tuple = ByteTuple.of((byte) 10, (byte) 20);
            ByteList list = tuple.toList();
            assertNotNull(list);
            assertEquals(2, list.size());
            assertEquals((byte) 10, list.get(0));
            assertEquals((byte) 20, list.get(1));
        }

        @Test
        void toList_pair_preservesSize() {
            ByteTuple2 tuple = ByteTuple.of((byte) 10, (byte) 20);
            ByteList list = tuple.toList();
            assertNotNull(list);
            assertEquals(2, list.size());
        }

        @Test
        void toList_triple_preservesSizeAndOrder_multiplesOfTen() {
            ByteTuple3 tuple = ByteTuple.of((byte) 10, (byte) 20, (byte) 30);
            ByteList list = tuple.toList();
            assertNotNull(list);
            assertEquals(3, list.size());
            assertEquals((byte) 10, list.get(0));
            assertEquals((byte) 20, list.get(1));
            assertEquals((byte) 30, list.get(2));
        }
    }

    @Nested
    class ForEachTests {

        @ParameterizedTest(name = "one callback per component at arity {0}")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void forEach_callsConsumerOncePerComponent(int arity) {
            ByteTuple<?> tuple = createWithOf(sampleValues(arity));
            List<Integer> count = new ArrayList<>();
            tuple.forEach(v -> count.add(1));
            assertEquals(arity, count.size());
        }

        @ParameterizedTest(name = "collects {0}")
        @MethodSource("collectsInputs")
        void forEach_collectsEveryComponent(byte[] input) {
            ByteTuple<?> tuple = createWithOf(input);
            List<Byte> values = new ArrayList<>();
            tuple.forEach(values::add);
            assertEquals(input.length, values.size());
        }

        private static java.util.stream.Stream<byte[]> collectsInputs() {
            return java.util.stream.Stream.of(new byte[] { 1, 2, 3, 4 }, new byte[] { 1, 2, 3, 4, 5 }, new byte[] { 1, 2, 3, 4, 5, 6 },
                    new byte[] { 1, 2, 3, 4, 5, 6, 7 }, new byte[] { 1, 2, 3, 4, 5, 6, 7, 8 }, new byte[] { 1, 2, 3, 4, 5, 6, 7, 8, 9 });
        }

        @Test
        void forEach_visitsElements() {
            ByteTuple.ByteTuple3 tuple = ByteTuple.of((byte) 10, (byte) 20, (byte) 30);
            int[] sum = { 0 };
            tuple.forEach(b -> sum[0] += b);
            assertEquals(60, sum[0]);

            // Test Tuple2 forEach
            ByteTuple.ByteTuple2 tuple2 = ByteTuple.of((byte) 10, (byte) 20);
            int[] count = { 0 };
            tuple2.forEach(b -> count[0]++);
            assertEquals(2, count[0]);
        }

        @Test
        void forEach_withException() {
            ByteTuple2 tuple = ByteTuple.of((byte) 10, (byte) 20);
            assertThrows(RuntimeException.class, () -> {
                tuple.forEach(b -> {
                    if (b == 20) {
                        throw new RuntimeException("test exception");
                    }
                });
            });
        }

        @Test
        void forEach_concreteEmptyTuple_skipsConsumer() {
            var tuple = assertInstanceOf(ByteTuple0.class, ByteTuple.from(new byte[0]));
            List<Byte> result = new ArrayList<>();
            tuple.forEach(i -> result.add(i));
            assertEquals(0, result.size());
        }

        @Test
        void forEach_singleton_visitsComponentsInOrder() {
            ByteTuple1 tuple = ByteTuple.of((byte) 1);
            List<Byte> result = new ArrayList<>();
            tuple.forEach(i -> result.add(i));
            assertEquals(1, result.size());
            assertEquals(Byte.valueOf((byte) 1), result.get(0));
        }

        @Test
        void forEach_pair_visitsComponentsInOrder() {
            ByteTuple2 tuple = ByteTuple.of((byte) 10, (byte) 20);
            List<Byte> result = new ArrayList<>();
            tuple.forEach(i -> result.add(i));
            assertEquals(2, result.size());
            assertEquals(Byte.valueOf((byte) 10), result.get(0));
            assertEquals(Byte.valueOf((byte) 20), result.get(1));
        }

        @Test
        void forEach_triple_visitsComponentsInOrder_boxedComponents() {
            ByteTuple3 tuple = ByteTuple.of((byte) 1, (byte) 2, (byte) 3);
            List<Byte> result = new ArrayList<>();
            tuple.forEach(i -> result.add(i));
            assertEquals(3, result.size());
            assertEquals(Byte.valueOf((byte) 1), result.get(0));
            assertEquals(Byte.valueOf((byte) 2), result.get(1));
            assertEquals(Byte.valueOf((byte) 3), result.get(2));
        }

        @Test
        void forEach_triple_visitsComponentsInOrder_multiplesOfTen() {
            ByteTuple3 tuple = ByteTuple.of((byte) 10, (byte) 20, (byte) 30);
            List<Byte> result = new ArrayList<>();
            tuple.forEach(i -> result.add(i));
            assertEquals(3, result.size());
            assertEquals(Byte.valueOf((byte) 30), result.get(2));
        }

        @Test
        void forEach_fourComponents_visitsComponentsInOrder() {
            ByteTuple4 tuple = ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4);
            List<Byte> result = new ArrayList<>();
            tuple.forEach(i -> result.add(i));
            assertEquals(4, result.size());
            assertEquals(Byte.valueOf((byte) 4), result.get(3));
        }

        @Test
        void forEach_concreteEmptyTuple_skipsConsumer_lambdaConsumer() throws Exception {
            var tuple = assertInstanceOf(ByteTuple0.class, ByteTuple.from(new byte[0]));
            List<Byte> results = new ArrayList<>();
            tuple.forEach(b -> results.add(b));
            assertEquals(0, results.size());
        }

        @Test
        void forEach_singleton_visitsComponentsInOrder_multiplesOfTen() throws Exception {
            ByteTuple1 tuple = ByteTuple.of((byte) 10);
            List<Byte> results = new ArrayList<>();
            tuple.forEach(b -> results.add(b));
            assertEquals(1, results.size());
            assertEquals((byte) 10, results.get(0).byteValue());
        }

        @Test
        void forEach_pair_collectsComponentsInOrder() {
            ByteTuple2 tuple = ByteTuple.of((byte) 10, (byte) 20);
            List<Byte> values = new ArrayList<>();
            tuple.forEach(values::add);
            assertEquals(2, values.size());
            assertEquals((byte) 10, values.get(0));
            assertEquals((byte) 20, values.get(1));
        }

        @Test
        void forEach_triple_visitsComponentsInOrder() throws Exception {
            ByteTuple3 tuple = ByteTuple.of((byte) 10, (byte) 20, (byte) 30);
            List<Byte> results = new ArrayList<>();
            tuple.forEach(b -> results.add(b));
            assertEquals(3, results.size());
            assertEquals((byte) 10, results.get(0).byteValue());
            assertEquals((byte) 20, results.get(1).byteValue());
            assertEquals((byte) 30, results.get(2).byteValue());
        }
    }

    @Nested
    class StreamTests {

        @Test
        void stream_visitsElements() {
            ByteTuple.ByteTuple3 tuple = ByteTuple.of((byte) 10, (byte) 20, (byte) 30);
            byte[] array = tuple.stream().toArray();
            assertEquals(3, array.length);
            assertEquals(10, array[0]);
            assertEquals(20, array[1]);
            assertEquals(30, array[2]);

            long count = tuple.stream().filter(b -> b > 15).count();
            assertEquals(2, count);
        }

        @Test
        void stream_concreteEmptyTuple_countsComponents() {
            var tuple = assertInstanceOf(ByteTuple0.class, ByteTuple.from(new byte[0]));
            ByteStream stream = tuple.stream();
            assertEquals(0, stream.count());
        }

        @Test
        void stream_singleton_sumsComponents_typedStream() {
            ByteTuple1 tuple = ByteTuple.of((byte) 1);
            ByteStream stream = tuple.stream();
            assertEquals(1, stream.sum());
        }

        @Test
        void stream_triple_sumsComponents() {
            ByteTuple3 tuple = ByteTuple.of((byte) 1, (byte) 2, (byte) 3);
            ByteStream stream = tuple.stream();
            assertEquals(6, stream.sum());
        }

        @Test
        void stream_aritiesFourToNine_sumsComponents() {
            ByteTuple4 tuple4 = ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4);
            assertEquals(10, tuple4.stream().sum());

            ByteTuple9 tuple9 = ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5, (byte) 6, (byte) 7, (byte) 8, (byte) 9);
            assertEquals(45, tuple9.stream().sum());
        }

        @Test
        void stream_concreteEmptyTuple_countsComponents_inlineStream() {
            var tuple = assertInstanceOf(ByteTuple0.class, ByteTuple.from(new byte[0]));
            long count = tuple.stream().count();
            assertEquals(0, count);
        }

        @Test
        void stream_singleton_countsComponents() {
            ByteTuple1 tuple = ByteTuple.of((byte) 10);
            long count = tuple.stream().count();
            assertEquals(1, count);
        }

        @Test
        void stream_singleton_sumsComponents() {
            ByteTuple1 tuple = ByteTuple.of((byte) 10);
            int sum = tuple.stream().sum();
            assertEquals(10, sum);
        }

        @Test
        void stream_pair_countsComponents() {
            ByteTuple2 tuple = ByteTuple.of((byte) 10, (byte) 20);
            long count = tuple.stream().count();
            assertEquals(2, count);
        }

        @Test
        void stream_pair_countsTrueValues() {
            ByteTuple2 tuple = ByteTuple.of((byte) 10, (byte) 20);
            long count = tuple.stream().filter(b -> b > 15).count();
            assertEquals(1, count);
        }

        @Test
        void tuple3_stream_sum() {
            ByteTuple3 tuple = ByteTuple.of((byte) 10, (byte) 20, (byte) 30);
            int sum = tuple.stream().sum();
            assertEquals(60, sum);
        }
    }

    @Nested
    class AcceptTests {

        @Test
        void accept_triple_passesTupleToConsumer() {
            ByteTuple3 tuple = ByteTuple.of((byte) 1, (byte) 2, (byte) 3);
            List<Byte> result = new ArrayList<>();
            tuple.accept(t -> {
                result.add(t._1);
                result.add(t._2);
                result.add(t._3);
            });
            assertEquals(3, result.size());
            assertEquals((byte) 1, result.get(0));
            assertEquals((byte) 2, result.get(1));
            assertEquals((byte) 3, result.get(2));
        }

        @Test
        void accept_pair_invokesConsumerOnce() {
            ByteTuple.ByteTuple2 tuple = ByteTuple.of((byte) 1, (byte) 2);
            List<Integer> count = new ArrayList<>();
            tuple.accept((a, b) -> count.add(1));
            assertEquals(1, count.size());
        }

        @Test
        void accept_triple_invokesConsumerOnce() {
            ByteTuple.ByteTuple3 tuple = ByteTuple.of((byte) 1, (byte) 2, (byte) 3);
            List<Integer> count = new ArrayList<>();
            tuple.accept((a, b, c) -> count.add(1));
            assertEquals(1, count.size());
        }

        @Test
        void accept_pair_combinesComponentsInConsumer() {
            ByteTuple2 tuple = ByteTuple.of((byte) 10, (byte) 20);
            List<Integer> results = new ArrayList<>();
            tuple.accept((a, b) -> results.add(a + b));
            assertEquals(1, results.size());
            assertEquals(30, results.get(0));
        }

        @Test
        void accept_pair_passesComponentsInOrder() throws Exception {
            ByteTuple2 tuple = ByteTuple.of((byte) 10, (byte) 20);
            List<Byte> results = new ArrayList<>();
            tuple.accept((a, b) -> {
                results.add(a);
                results.add(b);
            });
            assertEquals(2, results.size());
            assertEquals((byte) 10, results.get(0).byteValue());
            assertEquals((byte) 20, results.get(1).byteValue());
        }

        @Test
        void accept_pair_passesComponentsInOrder_boxedComponents() {
            ByteTuple2 tuple = ByteTuple.of((byte) 3, (byte) 4);
            List<Byte> result = new ArrayList<>();
            tuple.accept((a, b) -> {
                result.add(a);
                result.add(b);
            });
            assertEquals(2, result.size());
            assertEquals(Byte.valueOf((byte) 3), result.get(0));
            assertEquals(Byte.valueOf((byte) 4), result.get(1));
        }

        @Test
        void accept_triple_combinesComponentsInConsumer() {
            ByteTuple3 tuple = ByteTuple.of((byte) 10, (byte) 20, (byte) 30);
            List<Integer> results = new ArrayList<>();
            tuple.accept((a, b, c) -> results.add(a + b + c));
            assertEquals(1, results.size());
            assertEquals(60, results.get(0));
        }

        @Test
        void accept_triple_passesComponentsInOrder() throws Exception {
            ByteTuple3 tuple = ByteTuple.of((byte) 10, (byte) 20, (byte) 30);
            List<Byte> results = new ArrayList<>();
            tuple.accept((a, b, c) -> {
                results.add(a);
                results.add(b);
                results.add(c);
            });
            assertEquals(3, results.size());
            assertEquals((byte) 10, results.get(0).byteValue());
            assertEquals((byte) 20, results.get(1).byteValue());
            assertEquals((byte) 30, results.get(2).byteValue());
        }

        @Test
        void accept_triple_passesComponentsInOrder_boxedComponents() {
            ByteTuple3 tuple = ByteTuple.of((byte) 1, (byte) 2, (byte) 3);
            List<Byte> result = new ArrayList<>();
            tuple.accept((a, b, c) -> {
                result.add(a);
                result.add(b);
                result.add(c);
            });
            assertEquals(3, result.size());
            assertEquals(Byte.valueOf((byte) 1), result.get(0));
            assertEquals(Byte.valueOf((byte) 2), result.get(1));
            assertEquals(Byte.valueOf((byte) 3), result.get(2));
        }
    }

    @Nested
    class MapTests {

        @Test
        void map_pair_returnsConstantFromMapper() {
            ByteTuple.ByteTuple2 tuple = ByteTuple.of((byte) 1, (byte) 2);
            String result = tuple.map((a, b) -> "test");
            assertEquals("test", result);
        }

        @Test
        void map_triple_returnsConstantFromMapper() {
            ByteTuple.ByteTuple3 tuple = ByteTuple.of((byte) 1, (byte) 2, (byte) 3);
            String result = tuple.map((a, b, c) -> "test");
            assertEquals("test", result);
        }

        @Test
        void map_triple_sumsFieldsUsingTupleMapper() {
            ByteTuple3 tuple = ByteTuple.of((byte) 1, (byte) 2, (byte) 3);
            int result = tuple.map(t -> t._1 + t._2 + t._3);
            assertEquals(6, result);
        }

        @Test
        void map_pair_addsComponents_multiplesOfTen() {
            ByteTuple2 tuple = ByteTuple.of((byte) 10, (byte) 20);
            Integer result = tuple.map((a, b) -> (int) (a + b));
            assertEquals(30, result);
        }

        @Test
        void tuple2_map_multiply() throws Exception {
            ByteTuple2 tuple = ByteTuple.of((byte) 5, (byte) 6);
            int result = tuple.map((a, b) -> a * b);
            assertEquals(30, result);
        }

        @Test
        void map_pair_addsComponents() throws Exception {
            ByteTuple2 tuple = ByteTuple.of((byte) 10, (byte) 20);
            int result = tuple.map((a, b) -> a + b);
            assertEquals(30, result);
        }

        @Test
        void map_pair_computesProduct() {
            ByteTuple2 tuple = ByteTuple.of((byte) 3, (byte) 4);
            int result = tuple.map((a, b) -> a * b);
            assertEquals(12, result);
        }

        @Test
        void map_triple_addsComponents_multiplesOfTen() {
            ByteTuple3 tuple = ByteTuple.of((byte) 10, (byte) 20, (byte) 30);
            Integer result = tuple.map((a, b, c) -> (int) (a + b + c));
            assertEquals(60, result);
        }

        @Test
        void map_triple_selectsLargestValue() throws Exception {
            ByteTuple3 tuple = ByteTuple.of((byte) 10, (byte) 30, (byte) 20);
            byte result = tuple.map((a, b, c) -> (byte) Math.max(a, Math.max(b, c)));
            assertEquals((byte) 30, result);
        }

        @Test
        void map_triple_addsComponents() throws Exception {
            ByteTuple3 tuple = ByteTuple.of((byte) 10, (byte) 20, (byte) 30);
            int result = tuple.map((a, b, c) -> a + b + c);
            assertEquals(60, result);
        }

        @Test
        void map_triple_computesProduct() {
            ByteTuple3 tuple = ByteTuple.of((byte) 1, (byte) 2, (byte) 3);
            int result = tuple.map((a, b, c) -> a * b * c);
            assertEquals(6, result);
        }
    }

    @Nested
    class FilterTests {

        @Test
        void filter_pair_keepsOnlyMatchingValues() {
            ByteTuple.ByteTuple2 tuple = ByteTuple.of((byte) 1, (byte) 2);
            assertTrue(tuple.filter((a, b) -> true).isPresent());
            assertFalse(tuple.filter((a, b) -> false).isPresent());
        }

        @Test
        void filter_triple_keepsOnlyMatchingValues() {
            ByteTuple.ByteTuple3 tuple = ByteTuple.of((byte) 1, (byte) 2, (byte) 3);
            assertTrue(tuple.filter((a, b, c) -> true).isPresent());
            assertFalse(tuple.filter((a, b, c) -> false).isPresent());
        }

        @Test
        void filter_triple_matchReturnsPresentValue() {
            ByteTuple3 tuple = ByteTuple.of((byte) 1, (byte) 2, (byte) 3);
            var result = tuple.filter(t -> t._1 == (byte) 1);
            assertTrue(result.isPresent());
            assertEquals(tuple, result.get());
        }

        @Test
        void filter_triple_nonMatchReturnsEmpty_tupleCallback() {
            ByteTuple3 tuple = ByteTuple.of((byte) 1, (byte) 2, (byte) 3);
            var result = tuple.filter(t -> t._1 == (byte) 99);
            assertFalse(result.isPresent());
        }

        @Test
        void tuple2_filter_fail() throws Exception {
            ByteTuple2 tuple = ByteTuple.of((byte) 20, (byte) 10);
            Optional<ByteTuple2> result = tuple.filter((a, b) -> a < b);
            assertFalse(result.isPresent());
        }

        @Test
        void filter_pair_nonMatchReturnsEmpty_multiplesOfTen() {
            ByteTuple2 tuple = ByteTuple.of((byte) 10, (byte) 20);
            Optional<ByteTuple2> result = tuple.filter((a, b) -> a > b);
            assertFalse(result.isPresent());
        }

        @Test
        void tuple2_filter_pass() throws Exception {
            ByteTuple2 tuple = ByteTuple.of((byte) 10, (byte) 20);
            Optional<ByteTuple2> result = tuple.filter((a, b) -> a < b);
            assertTrue(result.isPresent());
            assertEquals(tuple, result.get());
        }

        @Test
        void filter_pair_nonMatchReturnsEmpty() {
            ByteTuple2 tuple = ByteTuple.of((byte) 3, (byte) 4);
            var result = tuple.filter((a, b) -> a + b > 10);
            assertFalse(result.isPresent());
        }

        @Test
        void filter_pair_matchReturnsPresentValue() {
            ByteTuple2 tuple = ByteTuple.of((byte) 3, (byte) 4);
            var result = tuple.filter((a, b) -> a + b > 5);
            assertTrue(result.isPresent());
            assertEquals(tuple, result.get());
        }

        @Test
        void tuple3_filter_fail() throws Exception {
            ByteTuple3 tuple = ByteTuple.of((byte) 10, (byte) 20, (byte) 30);
            Optional<ByteTuple3> result = tuple.filter((a, b, c) -> a > b);
            assertFalse(result.isPresent());
        }

        @Test
        void filter_triple_matchReturnsPresentValue_multiplesOfTen() {
            ByteTuple3 tuple = ByteTuple.of((byte) 10, (byte) 20, (byte) 30);
            Optional<ByteTuple3> result = tuple.filter((a, b, c) -> a < b && b < c);
            assertTrue(result.isPresent());
        }

        @Test
        void filter_triple_nonMatchReturnsEmpty_ascendingOrder() {
            ByteTuple3 tuple = ByteTuple.of((byte) 30, (byte) 20, (byte) 10);
            Optional<ByteTuple3> result = tuple.filter((a, b, c) -> a < b && b < c);
            assertFalse(result.isPresent());
        }

        @Test
        void filter_triple_nonMatchReturnsEmpty() {
            ByteTuple3 tuple = ByteTuple.of((byte) 10, (byte) 20, (byte) 30);
            Optional<ByteTuple3> result = tuple.filter((a, b, c) -> a > c);
            assertFalse(result.isPresent());
        }

        @Test
        void tuple3_filter_pass() throws Exception {
            ByteTuple3 tuple = ByteTuple.of((byte) 10, (byte) 20, (byte) 30);
            Optional<ByteTuple3> result = tuple.filter((a, b, c) -> a < b && b < c);
            assertTrue(result.isPresent());
            assertEquals(tuple, result.get());
        }

        @Test
        void filter_triple_nonMatchReturnsEmpty_sumAboveTen() {
            ByteTuple3 tuple = ByteTuple.of((byte) 1, (byte) 2, (byte) 3);
            var result = tuple.filter((a, b, c) -> a + b + c > 10);
            assertFalse(result.isPresent());
        }

        @Test
        void filter_triple_matchReturnsPresentValue_sumAboveFive() {
            ByteTuple3 tuple = ByteTuple.of((byte) 1, (byte) 2, (byte) 3);
            var result = tuple.filter((a, b, c) -> a + b + c > 5);
            assertTrue(result.isPresent());
            assertEquals(tuple, result.get());
        }
    }

    @Nested
    class ToOptionalTests {

        @Test
        void toOptional_wrapsValue() {
            ByteTuple3 tuple = ByteTuple.of((byte) 1, (byte) 2, (byte) 3);
            var result = tuple.toOptional();
            assertTrue(result.isPresent());
            assertEquals(tuple, result.get());
        }
    }

    @Nested
    class HashCodeTests {

        @ParameterizedTest(name = "same values at arity {0}")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void hashCode_equalInputs_produceEqualHashes(int arity) {
            byte[] values = sampleValues(arity);
            ByteTuple<?> first = createWithOf(values);
            ByteTuple<?> second = createWithOf(values);

            assertEquals(first.hashCode(), second.hashCode());
        }

        @Test
        void equalTuplesStillShareHashCodes() {
            assertEquals(ByteTuple.of((byte) 1, (byte) 2, (byte) 3).hashCode(), ByteTuple.of((byte) 1, (byte) 2, (byte) 3).hashCode());
            assertEquals(ByteTuple.of((byte) 1, (byte) 2, (byte) 3), ByteTuple.of((byte) 1, (byte) 2, (byte) 3));
        }

        @Test
        void hashCode_consistency() {
            ByteTuple3 tuple = ByteTuple.of((byte) 10, (byte) 20, (byte) 30);
            int hash1 = tuple.hashCode();
            int hash2 = tuple.hashCode();
            assertEquals(hash1, hash2);
        }

        @Test
        void hashCode_matchesValueContract() {
            ByteTuple.ByteTuple3 tuple1 = ByteTuple.of((byte) 10, (byte) 20, (byte) 30);
            ByteTuple.ByteTuple3 tuple2 = ByteTuple.of((byte) 10, (byte) 20, (byte) 30);
            ByteTuple.ByteTuple3 tuple3 = ByteTuple.of((byte) 10, (byte) 20, (byte) 31);

            assertEquals(tuple1.hashCode(), tuple2.hashCode());
            assertNotEquals(tuple1.hashCode(), tuple3.hashCode());

            // Test specific hashcodes (seed 1, matching java.util.Arrays.hashCode)
            ByteTuple.ByteTuple1 single = ByteTuple.of((byte) 10);
            assertEquals(31 + 10, single.hashCode());

            ByteTuple.ByteTuple2 pair = ByteTuple.of((byte) 10, (byte) 20);
            assertEquals(31 * (31 + 10) + 20, pair.hashCode());
        }

        @Test
        void permutedTriplesCanShareAHashWithoutBeingEqual() {
            final ByteTuple3 first = ByteTuple.of((byte) 1, (byte) 0, (byte) 32);
            final ByteTuple3 second = ByteTuple.of((byte) 0, (byte) 32, (byte) 1);

            assertEquals(first.hashCode(), second.hashCode());
            assertNotEquals(first, second);
        }

        @Test
        void subclassHashCodeMatchesArrayBasedHash() {
            // Non-empty overrides use seed 1, matching CommonUtil.hashCode(byte[]) and java.util.Arrays.hashCode(byte[]).
            assertEquals(31 * (31 + 1) + 2, ByteTuple.of((byte) 1, (byte) 2).hashCode());
            assertEquals(CommonUtil.hashCode(ByteTuple.of((byte) 1, (byte) 2).toArray()), ByteTuple.of((byte) 1, (byte) 2).hashCode());

            assertEquals(31 + 5, ByteTuple.of((byte) 5).hashCode());
            assertEquals(CommonUtil.hashCode(ByteTuple.of((byte) 5).toArray()), ByteTuple.of((byte) 5).hashCode());
        }

        @Test
        void hashCode_concreteEmptyTuple_equalValuesHaveEqualHashes() {
            var tuple1 = assertInstanceOf(ByteTuple0.class, ByteTuple.from(new byte[0]));
            var tuple2 = assertInstanceOf(ByteTuple0.class, ByteTuple.from(new byte[0]));
            assertEquals(tuple1.hashCode(), tuple2.hashCode());
        }

        @Test
        void hashCode_singleton_equalValuesHaveEqualHashes() {
            ByteTuple1 tuple1 = ByteTuple.of((byte) 10);
            ByteTuple1 tuple2 = ByteTuple.of((byte) 10);
            ByteTuple1 tuple3 = ByteTuple.of((byte) 20);

            assertEquals(tuple1.hashCode(), tuple2.hashCode());
            assertEquals(31 + 10, tuple1.hashCode());
            assertEquals(31 + 20, tuple3.hashCode());
        }

        @Test
        void hashCode_pair_equalValuesHaveEqualHashes() {
            ByteTuple2 tuple1 = ByteTuple.of((byte) 10, (byte) 20);
            ByteTuple2 tuple2 = ByteTuple.of((byte) 10, (byte) 20);
            assertEquals(tuple1.hashCode(), tuple2.hashCode());
        }

        @Test
        void hashCode_pair_distinguishesDifferentInputs() {
            ByteTuple2 tuple1 = ByteTuple.of((byte) 10, (byte) 20);
            ByteTuple2 tuple2 = ByteTuple.of((byte) 20, (byte) 10);
            assertNotEquals(tuple1.hashCode(), tuple2.hashCode());
        }

        @Test
        void hashCode_triple_equalValuesHaveEqualHashes() {
            ByteTuple3 tuple1 = ByteTuple.of((byte) 10, (byte) 20, (byte) 30);
            ByteTuple3 tuple2 = ByteTuple.of((byte) 10, (byte) 20, (byte) 30);
            assertEquals(tuple1.hashCode(), tuple2.hashCode());
        }

        @Test
        void emptyTupleUsesTheArrayBasedHash() {
            final ByteTuple<?> empty = ByteTuple.from(new byte[0]);
            assertEquals(1, empty.hashCode());
            assertEquals(CommonUtil.hashCode(empty.toArray()), empty.hashCode());
        }
    }

    @Nested
    class EqualsTests {

        @ParameterizedTest(name = "arity {0}: equality value contract")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void equals_allArities_obeysValueContract(int arity) {
            byte[] values = new byte[arity];
            for (int i = 0; i < arity; i++) {
                values[i] = (byte) (i + 1);
            }
            ByteTuple<?> tuple = ByteTuple.from(values);
            // A separately constructed empty value verifies equality independently of the factory singleton.
            ByteTuple<?> equal = arity == 0 ? new ByteTuple.ByteTuple0() : ByteTuple.from(values.clone());
            assertNotSame(tuple, equal);
            assertTrue(tuple.equals(tuple));
            assertTrue(tuple.equals(equal));
            assertTrue(equal.equals(tuple));
            ByteTuple<?> third = arity == 0 ? new ByteTuple.ByteTuple0() : ByteTuple.from(values.clone());
            assertNotSame(equal, third);
            assertTrue(equal.equals(third));
            assertTrue(tuple.equals(third), "equality must be transitive");
            assertEquals(tuple.hashCode(), equal.hashCode());
            assertFalse(tuple.equals(null));
            assertFalse(tuple.equals(new Object()));

            for (int i = 0; i < arity; i++) {
                byte[] changed = values.clone();
                changed[i] = (byte) 100;
                ByteTuple<?> different = ByteTuple.from(changed);
                assertFalse(tuple.equals(different), "component " + i);
                assertFalse(different.equals(tuple), "component " + i);
            }

            for (int otherArity = 0; otherArity <= 9; otherArity++) {
                if (otherArity != arity) {
                    ByteTuple<?> differentArity = ByteTuple.from(java.util.Arrays.copyOf(values, otherArity));
                    assertFalse(tuple.equals(differentArity), "different arity " + otherArity);
                    assertFalse(differentArity.equals(tuple), "reverse comparison with arity " + otherArity);
                }
            }
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("equalityCases")
        void equals_inputCases_comparesValuesAndTypes(String scenario, ByteTuple<?> tuple, Object other, boolean expected) {
            assertTrue(tuple.equals(tuple), scenario + ": reflexivity");
            assertEquals(expected, tuple.equals(other), scenario + ": forward comparison");
            if (other != null) {
                assertEquals(expected, other.equals(tuple), scenario + ": reverse comparison");
            }
            if (expected) {
                assertEquals(tuple.hashCode(), other.hashCode(), scenario + ": equal values must have equal hashes");
            }
        }

        @Test
        void arity9_equalsAndHashCode_differInOneField() {
            byte[] base = { 10, 20, 30, 40, 50, 60, 70, 80, 90 };
            ByteTuple.ByteTuple9 t = ByteTuple.of(base[0], base[1], base[2], base[3], base[4], base[5], base[6], base[7], base[8]);
            for (int i = 0; i < 9; i++) {
                byte[] diff = base.clone();
                diff[i] = (byte) (diff[i] + 1);
                ByteTuple.ByteTuple9 other = ByteTuple.of(diff[0], diff[1], diff[2], diff[3], diff[4], diff[5], diff[6], diff[7], diff[8]);
                assertNotEquals(t, other, "field _" + (i + 1) + " should affect equals");
                assertNotEquals(t.hashCode(), other.hashCode(), "field _" + (i + 1) + " should affect hashCode");
            }
        }

        private static java.util.stream.Stream<Arguments> equalityCases() {
            return java.util.stream.Stream.of(
                    Arguments.of("from(new byte[0]) versus from(new byte[0])", ByteTuple.from(new byte[0]), ByteTuple.from(new byte[0]), true),
                    Arguments.of("of((byte)1) versus of((byte)1)", ByteTuple.of((byte) 1), ByteTuple.of((byte) 1), true),
                    Arguments.of("of((byte)1) versus of((byte)99)", ByteTuple.of((byte) 1), ByteTuple.of((byte) 99), false),
                    Arguments.of("of((byte)10) versus \"10\"", ByteTuple.of((byte) 10), "10", false),
                    Arguments.of("of((byte)10) versus \"not a tuple\"", ByteTuple.of((byte) 10), "not a tuple", false),
                    Arguments.of("of((byte)10) versus 10", ByteTuple.of((byte) 10), 10, false),
                    Arguments.of("of((byte)10) versus of((byte)10, (byte)20)", ByteTuple.of((byte) 10), ByteTuple.of((byte) 10, (byte) 20), false),
                    Arguments.of("of((byte)10) versus of((byte)10)", ByteTuple.of((byte) 10), ByteTuple.of((byte) 10), true),
                    Arguments.of("of((byte)10) versus of((byte)20)", ByteTuple.of((byte) 10), ByteTuple.of((byte) 20), false),
                    Arguments.of("of((byte)10) versus null", ByteTuple.of((byte) 10), null, false),
                    Arguments.of("of((byte)1, (byte)2) versus of((byte)1, (byte)2)", ByteTuple.of((byte) 1, (byte) 2), ByteTuple.of((byte) 1, (byte) 2), true),
                    Arguments.of("of((byte)1, (byte)2) versus of((byte)1, (byte)3)", ByteTuple.of((byte) 1, (byte) 2), ByteTuple.of((byte) 1, (byte) 3), false),
                    Arguments.of("of((byte)10, (byte)20) versus of((byte)10, (byte)20, (byte)30)", ByteTuple.of((byte) 10, (byte) 20),
                            ByteTuple.of((byte) 10, (byte) 20, (byte) 30), false),
                    Arguments.of("of((byte)10, (byte)20) versus of((byte)10, (byte)20)", ByteTuple.of((byte) 10, (byte) 20), ByteTuple.of((byte) 10, (byte) 20),
                            true),
                    Arguments.of("of((byte)10, (byte)20) versus of((byte)10, (byte)21)", ByteTuple.of((byte) 10, (byte) 20), ByteTuple.of((byte) 10, (byte) 21),
                            false),
                    Arguments.of("of((byte)10, (byte)20) versus of((byte)20, (byte)10)", ByteTuple.of((byte) 10, (byte) 20), ByteTuple.of((byte) 20, (byte) 10),
                            false),
                    Arguments.of("of((byte)10, (byte)20) versus null", ByteTuple.of((byte) 10, (byte) 20), null, false),
                    Arguments.of("of((byte)1, (byte)2, (byte)3) versus \"not a tuple\"", ByteTuple.of((byte) 1, (byte) 2, (byte) 3), "not a tuple", false),
                    Arguments.of("of((byte)1, (byte)2, (byte)3) versus of((byte)1, (byte)2, (byte)3)", ByteTuple.of((byte) 1, (byte) 2, (byte) 3),
                            ByteTuple.of((byte) 1, (byte) 2, (byte) 3), true),
                    Arguments.of("of((byte)1, (byte)2, (byte)3) versus of((byte)1, (byte)2, (byte)4)", ByteTuple.of((byte) 1, (byte) 2, (byte) 3),
                            ByteTuple.of((byte) 1, (byte) 2, (byte) 4), false),
                    Arguments.of("of((byte)1, (byte)2, (byte)3) versus null", ByteTuple.of((byte) 1, (byte) 2, (byte) 3), null, false),
                    Arguments.of("of((byte)10, (byte)20, (byte)30) versus \"not a tuple\"", ByteTuple.of((byte) 10, (byte) 20, (byte) 30), "not a tuple",
                            false),
                    Arguments.of("of((byte)10, (byte)20, (byte)30) versus of((byte)10, (byte)20, (byte)30)", ByteTuple.of((byte) 10, (byte) 20, (byte) 30),
                            ByteTuple.of((byte) 10, (byte) 20, (byte) 30), true),
                    Arguments.of("of((byte)10, (byte)20, (byte)30) versus of((byte)10, (byte)20, (byte)31)", ByteTuple.of((byte) 10, (byte) 20, (byte) 30),
                            ByteTuple.of((byte) 10, (byte) 20, (byte) 31), false),
                    Arguments.of("of((byte)10, (byte)20, (byte)30) versus of((byte)10, (byte)20, (byte)40)", ByteTuple.of((byte) 10, (byte) 20, (byte) 30),
                            ByteTuple.of((byte) 10, (byte) 20, (byte) 40), false),
                    Arguments.of("of((byte)10, (byte)20, (byte)30) versus of((byte)10, (byte)20)", ByteTuple.of((byte) 10, (byte) 20, (byte) 30),
                            ByteTuple.of((byte) 10, (byte) 20), false),
                    Arguments.of("of((byte)10, (byte)20, (byte)30) versus of((byte)30, (byte)20, (byte)10)", ByteTuple.of((byte) 10, (byte) 20, (byte) 30),
                            ByteTuple.of((byte) 30, (byte) 20, (byte) 10), false),
                    Arguments.of("of((byte)10, (byte)20, (byte)30) versus null", ByteTuple.of((byte) 10, (byte) 20, (byte) 30), null, false),
                    Arguments.of("of((byte)1, (byte)2, (byte)3, (byte)4) versus \"not a tuple\"", ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4),
                            "not a tuple", false),
                    Arguments.of("of((byte)1, (byte)2, (byte)3, (byte)4) versus \"tuple4\"", ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4), "tuple4",
                            false),
                    Arguments.of("of((byte)1, (byte)2, (byte)3, (byte)4) versus of((byte)1, (byte)2, (byte)3, (byte)4)",
                            ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4), ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4), true),
                    Arguments.of("of((byte)1, (byte)2, (byte)3, (byte)4) versus of((byte)1, (byte)2, (byte)3, (byte)9)",
                            ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4), ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 9), false),
                    Arguments.of("of((byte)1, (byte)2, (byte)3, (byte)4, (byte)5) versus \"not a tuple\"",
                            ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5), "not a tuple", false),
                    Arguments.of("of((byte)1, (byte)2, (byte)3, (byte)4, (byte)5) versus \"tuple5\"",
                            ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5), "tuple5", false),
                    Arguments.of("of((byte)1, (byte)2, (byte)3, (byte)4, (byte)5) versus of((byte)1, (byte)2, (byte)3, (byte)4, (byte)5)",
                            ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5), ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5),
                            true),
                    Arguments.of("of((byte)1, (byte)2, (byte)3, (byte)4, (byte)5) versus of((byte)1, (byte)2, (byte)3, (byte)4, (byte)9)",
                            ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5), ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 9),
                            false),
                    Arguments.of("of((byte)1, (byte)2, (byte)3, (byte)4, (byte)5, (byte)6) versus \"not a tuple\"",
                            ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5, (byte) 6), "not a tuple", false),
                    Arguments.of("of((byte)1, (byte)2, (byte)3, (byte)4, (byte)5, (byte)6) versus \"tuple6\"",
                            ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5, (byte) 6), "tuple6", false),
                    Arguments.of("of((byte)1, (byte)2, (byte)3, (byte)4, (byte)5, (byte)6) versus of((byte)1, (byte)2, (byte)3, (byte)4, (byte)5, (byte)6)",
                            ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5, (byte) 6),
                            ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5, (byte) 6), true),
                    Arguments.of("of((byte)1, (byte)2, (byte)3, (byte)4, (byte)5, (byte)6) versus of((byte)1, (byte)2, (byte)3, (byte)4, (byte)5, (byte)9)",
                            ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5, (byte) 6),
                            ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5, (byte) 9), false),
                    Arguments.of("of((byte)1, (byte)2, (byte)3, (byte)4, (byte)5, (byte)6, (byte)7) versus \"not a tuple\"",
                            ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5, (byte) 6, (byte) 7), "not a tuple", false),
                    Arguments.of("of((byte)1, (byte)2, (byte)3, (byte)4, (byte)5, (byte)6, (byte)7) versus \"tuple7\"",
                            ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5, (byte) 6, (byte) 7), "tuple7", false),
                    Arguments.of(
                            "of((byte)1, (byte)2, (byte)3, (byte)4, (byte)5, (byte)6, (byte)7) versus of((byte)1, (byte)2, (byte)3, (byte)4, (byte)5, (byte)6, (byte)7)",
                            ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5, (byte) 6, (byte) 7),
                            ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5, (byte) 6, (byte) 7), true),
                    Arguments.of(
                            "of((byte)1, (byte)2, (byte)3, (byte)4, (byte)5, (byte)6, (byte)7) versus of((byte)1, (byte)2, (byte)3, (byte)4, (byte)5, (byte)6, (byte)9)",
                            ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5, (byte) 6, (byte) 7),
                            ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5, (byte) 6, (byte) 9), false),
                    Arguments.of("of((byte)10, (byte)20, (byte)30, (byte)40, (byte)50, (byte)60, (byte)70) versus \"tuple\"",
                            ByteTuple.of((byte) 10, (byte) 20, (byte) 30, (byte) 40, (byte) 50, (byte) 60, (byte) 70), "tuple", false),
                    Arguments.of(
                            "of((byte)10, (byte)20, (byte)30, (byte)40, (byte)50, (byte)60, (byte)70) versus of((byte)10, (byte)20, (byte)30, (byte)40, (byte)50, (byte)60, (byte)70)",
                            ByteTuple.of((byte) 10, (byte) 20, (byte) 30, (byte) 40, (byte) 50, (byte) 60, (byte) 70),
                            ByteTuple.of((byte) 10, (byte) 20, (byte) 30, (byte) 40, (byte) 50, (byte) 60, (byte) 70), true),
                    Arguments.of(
                            "of((byte)10, (byte)20, (byte)30, (byte)40, (byte)50, (byte)60, (byte)70) versus of((byte)10, (byte)20, (byte)30, (byte)40, (byte)50, (byte)60, (byte)71)",
                            ByteTuple.of((byte) 10, (byte) 20, (byte) 30, (byte) 40, (byte) 50, (byte) 60, (byte) 70),
                            ByteTuple.of((byte) 10, (byte) 20, (byte) 30, (byte) 40, (byte) 50, (byte) 60, (byte) 71), false),
                    Arguments.of("of((byte)1, (byte)2, (byte)3, (byte)4, (byte)5, (byte)6, (byte)7, (byte)8) versus \"not a tuple\"",
                            ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5, (byte) 6, (byte) 7, (byte) 8), "not a tuple", false),
                    Arguments.of("of((byte)1, (byte)2, (byte)3, (byte)4, (byte)5, (byte)6, (byte)7, (byte)8) versus \"tuple8\"",
                            ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5, (byte) 6, (byte) 7, (byte) 8), "tuple8", false),
                    Arguments.of(
                            "of((byte)1, (byte)2, (byte)3, (byte)4, (byte)5, (byte)6, (byte)7, (byte)8) versus of((byte)1, (byte)2, (byte)3, (byte)4, (byte)5, (byte)6, (byte)7, (byte)8)",
                            ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5, (byte) 6, (byte) 7, (byte) 8),
                            ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5, (byte) 6, (byte) 7, (byte) 8), true),
                    Arguments.of(
                            "of((byte)1, (byte)2, (byte)3, (byte)4, (byte)5, (byte)6, (byte)7, (byte)8) versus of((byte)1, (byte)2, (byte)3, (byte)4, (byte)5, (byte)6, (byte)7, (byte)9)",
                            ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5, (byte) 6, (byte) 7, (byte) 8),
                            ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5, (byte) 6, (byte) 7, (byte) 9), false),
                    Arguments.of("of((byte)10, (byte)20, (byte)30, (byte)40, (byte)50, (byte)60, (byte)70, (byte)80) versus \"tuple\"",
                            ByteTuple.of((byte) 10, (byte) 20, (byte) 30, (byte) 40, (byte) 50, (byte) 60, (byte) 70, (byte) 80), "tuple", false),
                    Arguments.of(
                            "of((byte)10, (byte)20, (byte)30, (byte)40, (byte)50, (byte)60, (byte)70, (byte)80) versus of((byte)10, (byte)20, (byte)30, (byte)40, (byte)50, (byte)60, (byte)70, (byte)80)",
                            ByteTuple.of((byte) 10, (byte) 20, (byte) 30, (byte) 40, (byte) 50, (byte) 60, (byte) 70, (byte) 80),
                            ByteTuple.of((byte) 10, (byte) 20, (byte) 30, (byte) 40, (byte) 50, (byte) 60, (byte) 70, (byte) 80), true),
                    Arguments.of(
                            "of((byte)10, (byte)20, (byte)30, (byte)40, (byte)50, (byte)60, (byte)70, (byte)80) versus of((byte)10, (byte)20, (byte)30, (byte)40, (byte)50, (byte)60, (byte)70, (byte)81)",
                            ByteTuple.of((byte) 10, (byte) 20, (byte) 30, (byte) 40, (byte) 50, (byte) 60, (byte) 70, (byte) 80),
                            ByteTuple.of((byte) 10, (byte) 20, (byte) 30, (byte) 40, (byte) 50, (byte) 60, (byte) 70, (byte) 81), false),
                    Arguments.of("of((byte)1, (byte)2, (byte)3, (byte)4, (byte)5, (byte)6, (byte)7, (byte)8, (byte)9) versus \"not a tuple\"",
                            ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5, (byte) 6, (byte) 7, (byte) 8, (byte) 9), "not a tuple", false),
                    Arguments.of("of((byte)1, (byte)2, (byte)3, (byte)4, (byte)5, (byte)6, (byte)7, (byte)8, (byte)9) versus \"tuple9\"",
                            ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5, (byte) 6, (byte) 7, (byte) 8, (byte) 9), "tuple9", false),
                    Arguments.of(
                            "of((byte)1, (byte)2, (byte)3, (byte)4, (byte)5, (byte)6, (byte)7, (byte)8, (byte)9) versus of((byte)1, (byte)2, (byte)3, (byte)4, (byte)5, (byte)6, (byte)7, (byte)8, (byte)0)",
                            ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5, (byte) 6, (byte) 7, (byte) 8, (byte) 9),
                            ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5, (byte) 6, (byte) 7, (byte) 8, (byte) 0), false),
                    Arguments.of(
                            "of((byte)1, (byte)2, (byte)3, (byte)4, (byte)5, (byte)6, (byte)7, (byte)8, (byte)9) versus of((byte)1, (byte)2, (byte)3, (byte)4, (byte)5, (byte)6, (byte)7, (byte)8, (byte)9)",
                            ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5, (byte) 6, (byte) 7, (byte) 8, (byte) 9),
                            ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5, (byte) 6, (byte) 7, (byte) 8, (byte) 9), true),
                    Arguments.of("of((byte)10, (byte)20, (byte)30, (byte)40, (byte)50, (byte)60, (byte)70, (byte)80, (byte)90) versus \"tuple\"",
                            ByteTuple.of((byte) 10, (byte) 20, (byte) 30, (byte) 40, (byte) 50, (byte) 60, (byte) 70, (byte) 80, (byte) 90), "tuple", false),
                    Arguments.of(
                            "of((byte)10, (byte)20, (byte)30, (byte)40, (byte)50, (byte)60, (byte)70, (byte)80, (byte)90) versus of((byte)10, (byte)20, (byte)30, (byte)40, (byte)50, (byte)60, (byte)70, (byte)80, (byte)90)",
                            ByteTuple.of((byte) 10, (byte) 20, (byte) 30, (byte) 40, (byte) 50, (byte) 60, (byte) 70, (byte) 80, (byte) 90),
                            ByteTuple.of((byte) 10, (byte) 20, (byte) 30, (byte) 40, (byte) 50, (byte) 60, (byte) 70, (byte) 80, (byte) 90), true),
                    Arguments.of(
                            "of((byte)10, (byte)20, (byte)30, (byte)40, (byte)50, (byte)60, (byte)70, (byte)80, (byte)90) versus of((byte)10, (byte)20, (byte)30, (byte)40, (byte)50, (byte)60, (byte)70, (byte)80, (byte)91)",
                            ByteTuple.of((byte) 10, (byte) 20, (byte) 30, (byte) 40, (byte) 50, (byte) 60, (byte) 70, (byte) 80, (byte) 90),
                            ByteTuple.of((byte) 10, (byte) 20, (byte) 30, (byte) 40, (byte) 50, (byte) 60, (byte) 70, (byte) 80, (byte) 91), false));
        }

        @Test
        void equals_swappedComponents_areDistinct() {
            ByteTuple2 tuple1 = ByteTuple.of((byte) 10, (byte) 20);
            ByteTuple2 tuple2 = ByteTuple.of((byte) 20, (byte) 10);
            assertNotEquals(tuple1, tuple2);
            assertEquals((byte) 10, tuple1._1);
            assertEquals((byte) 20, tuple2._1);
        }
    }

    @Nested
    class ToStringTests {

        @ParameterizedTest(name = "formats {0} as {1}")
        @MethodSource("formattedValues")
        void toString_formatsComponentsInOrder(byte[] values, String expected) {
            assertEquals(expected, createWithOf(values).toString());
        }

        private static java.util.stream.Stream<Arguments> formattedValues() {
            return java.util.stream.Stream.of(Arguments.of(new byte[] { 1 }, "(1)"), Arguments.of(new byte[] { 10 }, "(10)"),
                    Arguments.of(new byte[] { 1, 2 }, "(1, 2)"), Arguments.of(new byte[] { 10, 20 }, "(10, 20)"),
                    Arguments.of(new byte[] { 1, 2, 3 }, "(1, 2, 3)"), Arguments.of(new byte[] { 10, 20, 30 }, "(10, 20, 30)"),
                    Arguments.of(new byte[] { 1, 2, 3, 4 }, "(1, 2, 3, 4)"), Arguments.of(new byte[] { 1, 2, 3, 4, 5 }, "(1, 2, 3, 4, 5)"),
                    Arguments.of(new byte[] { 1, 2, 3, 4, 5, 6 }, "(1, 2, 3, 4, 5, 6)"),
                    Arguments.of(new byte[] { 1, 2, 3, 4, 5, 6, 7 }, "(1, 2, 3, 4, 5, 6, 7)"),
                    Arguments.of(new byte[] { 1, 2, 3, 4, 5, 6, 7, 8 }, "(1, 2, 3, 4, 5, 6, 7, 8)"),
                    Arguments.of(new byte[] { 1, 2, 3, 4, 5, 6, 7, 8, 9 }, "(1, 2, 3, 4, 5, 6, 7, 8, 9)"));
        }

        @Test
        void toString_formatsValue() {
            var empty = assertInstanceOf(ByteTuple.ByteTuple0.class, ByteTuple.from(new byte[0]));
            assertEquals("()", empty.toString());

            ByteTuple.ByteTuple1 single = ByteTuple.of((byte) 10);
            assertEquals("(10)", single.toString());

            ByteTuple.ByteTuple2 pair = ByteTuple.of((byte) 10, (byte) 20);
            assertEquals("(10, 20)", pair.toString());

            ByteTuple.ByteTuple3 triple = ByteTuple.of((byte) 10, (byte) 20, (byte) 30);
            assertEquals("(10, 20, 30)", triple.toString());
        }

        @Test
        void toString_concreteEmptyTuple_formatsParenthesizedComponents() {
            var tuple = assertInstanceOf(ByteTuple0.class, ByteTuple.from(new byte[0]));
            assertEquals("()", tuple.toString());
        }

        @Test
        void toString_singleton_includesComponentText() {
            ByteTuple1 tuple = ByteTuple.of((byte) 1);
            String str = tuple.toString();
            assertTrue(str.contains("1"));
        }

        @Test
        void toString_triple_includesComponentText() {
            ByteTuple3 tuple = ByteTuple.of((byte) 1, (byte) 2, (byte) 3);
            String str = tuple.toString();
            assertTrue(str.contains("1"));
            assertTrue(str.contains("2"));
            assertTrue(str.contains("3"));
        }

        @Test
        void toString_emptyTuple_formatsParenthesizedComponents() {
            ByteTuple<?> tuple = ByteTuple.from(new byte[0]);
            assertEquals("()", tuple.toString());
        }
    }

    @Nested
    class ContractTests {

        @Test
        void triple_minimumMaximumAndAverage() {
            // byte min = triple.min();   // 10
            // byte max = triple.max();   // 30
            // triple.average();   // OptionalDouble.of(20.0)
            ByteTuple.ByteTuple3 triple = ByteTuple.of((byte) 10, (byte) 20, (byte) 30);
            assertEquals((byte) 10, triple.min());
            assertEquals((byte) 30, triple.max());
            assertEquals(20.0, triple.average().getAsDouble(), 0.001);
        }

        @ParameterizedTest(name = "arity {0}: default exports are detached")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void defaultConstructors_exportDefaultValuesInIndependentArrays(int arity) {
            ByteTuple<?> tuple = switch (arity) {
                case 1 -> new ByteTuple.ByteTuple1();
                case 2 -> new ByteTuple.ByteTuple2();
                case 3 -> new ByteTuple.ByteTuple3();
                case 4 -> new ByteTuple.ByteTuple4();
                case 5 -> new ByteTuple.ByteTuple5();
                case 6 -> new ByteTuple.ByteTuple6();
                case 7 -> new ByteTuple.ByteTuple7();
                case 8 -> new ByteTuple.ByteTuple8();
                case 9 -> new ByteTuple.ByteTuple9();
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
        void emptyTuple_operations_obeyEmptyValueContract() {
            ByteTuple<?> empty = ByteTuple.from((byte[]) null);
            assertEquals(ByteTuple.from(new byte[0]), empty);
            assertFalse(empty.equals("byte"));
            assertEquals("()", empty.toString());
            assertEquals(1, empty.hashCode());
        }

        @Test
        void extremeValues_preserveBounds() {
            ByteTuple2 tuple = ByteTuple.of(Byte.MIN_VALUE, Byte.MAX_VALUE);
            assertEquals(Byte.MIN_VALUE, tuple.min());
            assertEquals(Byte.MAX_VALUE, tuple.max());
        }

        @Test
        void inheritedAggregateEmptyBehavior() {
            final var tuple = assertInstanceOf(ByteTuple.ByteTuple0.class, ByteTuple.from(new byte[0]));

            assertThrows(NoSuchElementException.class, tuple::min);
            assertThrows(NoSuchElementException.class, tuple::max);
            assertThrows(NoSuchElementException.class, tuple::median);
            assertTrue(tuple.average().isEmpty());
            assertEquals(0, tuple.sum());
        }

        @Test
        void inheritedOperations_preserveTupleValues() throws Exception {
            final ByteTuple.ByteTuple4 tuple = ByteTuple.of((byte) 9, (byte) 2, (byte) 5, (byte) 1);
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

        @Test
        void aggregates_handleNegativeValues() {
            ByteTuple3 tuple = ByteTuple.of((byte) -10, (byte) -20, (byte) -30);
            assertEquals((byte) -30, tuple.min());
            assertEquals((byte) -10, tuple.max());
            assertEquals(-60, tuple.sum());
        }

        @Test
        void oppositeValuesAndZero_preserveExtremaLowerMedianAndSum() {
            ByteTuple3 tuple = ByteTuple.of((byte) -10, (byte) 0, (byte) 10);
            assertEquals((byte) -10, tuple.min());
            assertEquals((byte) 10, tuple.max());
            assertEquals((byte) 0, tuple.lowerMedian());
            assertEquals(0, tuple.sum());
        }

        @Test
        void tuple_mixedSignValues() {
            ByteTuple4 tuple = ByteTuple.of((byte) -5, (byte) 10, (byte) -3, (byte) 8);
            assertEquals((byte) -5, tuple.min());
            assertEquals((byte) 10, tuple.max());
            assertEquals(10, tuple.sum());
        }

        @Test
        void tuple_negativeValues() {
            ByteTuple3 tuple = ByteTuple.of((byte) -10, (byte) 20, (byte) -30);
            assertEquals((byte) -30, tuple.min());
            assertEquals((byte) 20, tuple.max());
            assertEquals(-20, tuple.sum());
        }

        @Test
        void tuple_zeroValues() {
            ByteTuple3 tuple = ByteTuple.of((byte) 0, (byte) 0, (byte) 0);
            assertTrue(tuple.contains((byte) 0));
            assertEquals(0, tuple.sum());
            assertEquals(0.0, tuple.average().getAsDouble());
        }

        @Test
        void singleton_preservesValueAcrossOperations() {
            ByteTuple.ByteTuple1 tuple = ByteTuple.of((byte) 10);

            // Test min/max/median/sum/average
            assertEquals(10, tuple.min());
            assertEquals(10, tuple.max());
            assertEquals(10, tuple.lowerMedian());
            assertEquals(10, tuple.sum());
            assertEquals(10.0, tuple.average().getAsDouble());
        }

        @Test
        void pair_preservesValuesAcrossOperations() {
            ByteTuple.ByteTuple2 tuple = ByteTuple.of((byte) 10, (byte) 20);

            // Test accept
            int[] sum = { 0 };
            tuple.accept((a, b) -> sum[0] = a + b);
            assertEquals(30, sum[0]);

            // Test map
            int result = tuple.map((a, b) -> a + b);
            assertEquals(30, result);

            // Test filter
            assertTrue(tuple.filter((a, b) -> a < b).isPresent());
            assertFalse(tuple.filter((a, b) -> a > b).isPresent());
        }

        @Test
        void triple_preservesValuesAcrossOperations() {
            ByteTuple.ByteTuple3 tuple = ByteTuple.of((byte) 10, (byte) 20, (byte) 30);

            // Test accept
            int[] sum = { 0 };
            tuple.accept((a, b, c) -> sum[0] = a + b + c);
            assertEquals(60, sum[0]);

            // Test map
            int result = tuple.map((a, b, c) -> a + b + c);
            assertEquals(60, result);

            // Test filter
            assertTrue(tuple.filter((a, b, c) -> a < b && b < c).isPresent());
            assertFalse(tuple.filter((a, b, c) -> a > b).isPresent());
        }

        @Test
        void tuple4_consecutiveValues_preserveStatisticsMembershipAndReverseOrder() {
            ByteTuple4 tuple = ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4);
            assertEquals(4, tuple.arity());
            assertEquals((byte) 1, tuple.min());
            assertEquals((byte) 4, tuple.max());
            assertEquals(10, tuple.sum());
            assertEquals(2.5, tuple.average().getAsDouble(), 0.0001);
            assertTrue(tuple.contains((byte) 3));
            ByteTuple4 reversed = tuple.reversed();
            assertEquals((byte) 4, reversed._1);
            assertEquals((byte) 1, reversed._4);
        }

        @Test
        void tuple4_preservesValuesAcrossOperations() {
            ByteTuple4 tuple = ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4);

            // Test reverse
            ByteTuple4 reversed = tuple.reversed();
            assertEquals((byte) 4, reversed._1);
            assertEquals((byte) 3, reversed._2);
            assertEquals((byte) 2, reversed._3);
            assertEquals((byte) 1, reversed._4);

            // Test contains
            assertTrue(tuple.contains((byte) 1));
            assertTrue(tuple.contains((byte) 4));
            assertFalse(tuple.contains((byte) 99));

            // Test toArray
            assertArrayEquals(new byte[] { 1, 2, 3, 4 }, tuple.toArray());

            // Test min/max/median/sum/average via base class
            assertEquals((byte) 1, tuple.min());
            assertEquals((byte) 4, tuple.max());
            assertEquals((byte) 2, tuple.lowerMedian());
            assertEquals(10, tuple.sum());
            assertEquals(2.5, tuple.average().getAsDouble(), 0.001);

            // Test hashCode and equals
            ByteTuple4 tuple2 = ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4);
            ByteTuple4 tuple3 = ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 5);
            assertEquals(tuple.hashCode(), tuple2.hashCode());
            assertEquals(tuple, tuple2);
            assertNotEquals(tuple, tuple3);

            // Test toString
            String str = tuple.toString();
            assertTrue(str.contains("1"));
            assertTrue(str.contains("4"));
        }

        @Test
        void tuple5_consecutiveValues_preserveStatisticsAndMembership() {
            ByteTuple5 tuple = ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5);
            assertEquals(5, tuple.arity());
            assertEquals((byte) 1, tuple.min());
            assertEquals((byte) 5, tuple.max());
            assertEquals((byte) 3, tuple.lowerMedian());
            assertEquals(15, tuple.sum());
            assertTrue(tuple.contains((byte) 3));
        }

        @Test
        void tuple5_preservesValuesAcrossOperations() {
            ByteTuple5 tuple = ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5);

            // Test reverse
            ByteTuple5 reversed = tuple.reversed();
            assertEquals((byte) 5, reversed._1);
            assertEquals((byte) 1, reversed._5);

            // Test contains
            assertTrue(tuple.contains((byte) 1));
            assertTrue(tuple.contains((byte) 5));
            assertFalse(tuple.contains((byte) 99));

            // Test toArray
            assertArrayEquals(new byte[] { 1, 2, 3, 4, 5 }, tuple.toArray());

            // Test statistical operations
            assertEquals((byte) 1, tuple.min());
            assertEquals((byte) 5, tuple.max());
            assertEquals((byte) 3, tuple.lowerMedian());
            assertEquals(15, tuple.sum());
            assertEquals(3.0, tuple.average().getAsDouble(), 0.001);

            // Test equals
            ByteTuple5 tuple2 = ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5);
            assertEquals(tuple, tuple2);
        }

        @Test
        void tuple6_consecutiveValues_preserveExtremaSumAndAverage() {
            ByteTuple6 tuple = ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5, (byte) 6);
            assertEquals(6, tuple.arity());
            assertEquals((byte) 1, tuple.min());
            assertEquals((byte) 6, tuple.max());
            assertEquals(21, tuple.sum());
            assertEquals(3.5, tuple.average().getAsDouble(), 0.0001);
        }

        @Test
        void tuple6_preservesValuesAcrossOperations() {
            ByteTuple6 tuple = ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5, (byte) 6);

            // Test reverse
            ByteTuple6 reversed = tuple.reversed();
            assertEquals((byte) 6, reversed._1);
            assertEquals((byte) 1, reversed._6);

            // Test contains
            assertTrue(tuple.contains((byte) 1));
            assertTrue(tuple.contains((byte) 6));
            assertFalse(tuple.contains((byte) 99));

            // Test toArray
            assertArrayEquals(new byte[] { 1, 2, 3, 4, 5, 6 }, tuple.toArray());

            // Test statistical operations
            assertEquals((byte) 1, tuple.min());
            assertEquals((byte) 6, tuple.max());
            assertEquals(21, tuple.sum());
            assertEquals(3.5, tuple.average().getAsDouble(), 0.001);
        }

        @Test
        void tuple7_preservesLowerMedianAndExportLength() {
            ByteTuple7 tuple = ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5, (byte) 6, (byte) 7);
            assertEquals(7, tuple.arity());
            assertEquals((byte) 4, tuple.lowerMedian());
            assertEquals(7, tuple.toArray().length);
        }

        @Test
        void tuple7_preservesValuesAcrossOperations() {
            ByteTuple7 tuple = ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5, (byte) 6, (byte) 7);

            // Test reverse
            ByteTuple7 reversed = tuple.reversed();
            assertEquals((byte) 7, reversed._1);
            assertEquals((byte) 1, reversed._7);

            // Test contains
            assertTrue(tuple.contains((byte) 1));
            assertTrue(tuple.contains((byte) 7));
            assertFalse(tuple.contains((byte) 99));

            // Test toArray
            assertArrayEquals(new byte[] { 1, 2, 3, 4, 5, 6, 7 }, tuple.toArray());

            // Test statistical operations
            assertEquals((byte) 1, tuple.min());
            assertEquals((byte) 7, tuple.max());
            assertEquals(28, tuple.sum());
            assertEquals(4.0, tuple.average().getAsDouble(), 0.001);
        }

        @Test
        void tuple8_consecutiveValues_preserveLengthAndSum() {
            ByteTuple8 tuple = ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5, (byte) 6, (byte) 7, (byte) 8);
            assertEquals(8, tuple.arity());
            assertEquals(8, tuple.toArray().length);
            assertEquals(36, tuple.sum());
        }

        @Test
        void tuple8_preservesValuesAcrossOperations() {
            ByteTuple8 tuple = ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5, (byte) 6, (byte) 7, (byte) 8);

            // Test reverse
            ByteTuple8 reversed = tuple.reversed();
            assertEquals((byte) 8, reversed._1);
            assertEquals((byte) 1, reversed._8);

            // Test contains
            assertTrue(tuple.contains((byte) 1));
            assertTrue(tuple.contains((byte) 8));
            assertFalse(tuple.contains((byte) 99));

            // Test toArray
            assertArrayEquals(new byte[] { 1, 2, 3, 4, 5, 6, 7, 8 }, tuple.toArray());

            // Test statistical operations
            assertEquals((byte) 1, tuple.min());
            assertEquals((byte) 8, tuple.max());
            assertEquals(36, tuple.sum());
            assertEquals(4.5, tuple.average().getAsDouble(), 0.001);
        }

        @Test
        void tuple9_consecutiveValues_preserveLengthSumAndAverage() {
            ByteTuple9 tuple = ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5, (byte) 6, (byte) 7, (byte) 8, (byte) 9);
            assertEquals(9, tuple.arity());
            assertEquals(9, tuple.toArray().length);
            assertEquals(45, tuple.sum());
            assertEquals(5.0, tuple.average().getAsDouble(), 0.0001);
        }

        @Test
        void tuple9_preservesValuesAcrossOperations() {
            ByteTuple9 tuple = ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5, (byte) 6, (byte) 7, (byte) 8, (byte) 9);

            // Test reverse
            ByteTuple9 reversed = tuple.reversed();
            assertEquals((byte) 9, reversed._1);
            assertEquals((byte) 1, reversed._9);

            // Test contains
            assertTrue(tuple.contains((byte) 1));
            assertTrue(tuple.contains((byte) 9));
            assertFalse(tuple.contains((byte) 99));

            // Test toArray
            assertArrayEquals(new byte[] { 1, 2, 3, 4, 5, 6, 7, 8, 9 }, tuple.toArray());

            // Test statistical operations
            assertEquals((byte) 1, tuple.min());
            assertEquals((byte) 9, tuple.max());
            assertEquals(45, tuple.sum());
            assertEquals(5.0, tuple.average().getAsDouble(), 0.001);
        }

        @Test
        void highArity_aggregatesAndMembership_preserveValues() {
            ByteTuple.ByteTuple4 tuple4 = ByteTuple.of((byte) 9, (byte) 1, (byte) 7, (byte) 3);
            assertEquals((byte) 1, tuple4.min());
            assertEquals((byte) 9, tuple4.max());
            assertEquals((byte) 3, tuple4.lowerMedian());
            assertEquals(20, tuple4.sum());
            assertEquals(5.0, tuple4.average().getAsDouble());
            assertTrue(tuple4.contains((byte) 3));

            ByteTuple.ByteTuple5 tuple5 = ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5);
            assertTrue(tuple5.contains((byte) 5));

            ByteTuple.ByteTuple6 tuple6 = ByteTuple.of((byte) 9, (byte) 1, (byte) 7, (byte) 3, (byte) 5, (byte) 11);
            assertEquals((byte) 5, tuple6.lowerMedian());
            assertTrue(tuple6.contains((byte) 11));

            ByteTuple.ByteTuple7 tuple7 = ByteTuple.of((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5, (byte) 6, (byte) 7);
            assertTrue(tuple7.contains((byte) 7));

            ByteTuple.ByteTuple8 tuple8 = ByteTuple.of((byte) 9, (byte) 1, (byte) 7, (byte) 3, (byte) 5, (byte) 11, (byte) 13, (byte) 15);
            assertEquals((byte) 7, tuple8.lowerMedian());
            assertTrue(tuple8.contains((byte) 15));

            ByteTuple.ByteTuple9 tuple9 = ByteTuple.of((byte) 9, (byte) 1, (byte) 7, (byte) 3, (byte) 5, (byte) 11, (byte) 13, (byte) 15, (byte) 17);
            assertEquals((byte) 9, tuple9.lowerMedian());
            assertTrue(tuple9.contains((byte) 17));
        }

        @Test
        void tuple0_fastPathOverrides_preserveContract() {
            var empty = assertInstanceOf(ByteTuple0.class, ByteTuple.from(new byte[0]));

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

            assertThrows(IllegalArgumentException.class, () -> empty.forEach(null));
            int[] invoked = { 0 };
            empty.forEach(v -> invoked[0]++);
            assertEquals(0, invoked[0]);

            assertEquals(0, empty.stream().count());
            assertEquals(1, empty.hashCode());
            assertTrue(empty.equals(empty));
            assertTrue(empty.equals(new ByteTuple0()));
            assertFalse(empty.equals(null));
            assertFalse(empty.equals("()"));
            assertFalse(empty.equals(ByteTuple.of((byte) 0)));
        }

        @Test
        void tuple2To9_minMaxSumAverage_matchesReferenceAcrossBoundariesAndPositions() {
            byte[] mixedPool = { Byte.MIN_VALUE, (byte) -64, (byte) -1, (byte) 0, (byte) 1, (byte) 33, (byte) 64, (byte) 100, Byte.MAX_VALUE };

            for (int arity = 2; arity <= 9; arity++) {
                List<byte[]> inputs = new ArrayList<>();

                byte[] allMin = new byte[arity];
                java.util.Arrays.fill(allMin, Byte.MIN_VALUE);
                inputs.add(allMin);

                byte[] allMax = new byte[arity];
                java.util.Arrays.fill(allMax, Byte.MAX_VALUE);
                inputs.add(allMax);

                byte[] alternating = new byte[arity];
                for (int i = 0; i < arity; i++) {
                    alternating[i] = (i % 2 == 0) ? Byte.MIN_VALUE : Byte.MAX_VALUE;
                }
                inputs.add(alternating);

                inputs.add(java.util.Arrays.copyOf(mixedPool, arity));

                for (int pos = 0; pos < arity; pos++) {
                    byte[] singleMin = new byte[arity];
                    singleMin[pos] = Byte.MIN_VALUE;
                    inputs.add(singleMin);

                    byte[] singleMax = new byte[arity];
                    singleMax[pos] = Byte.MAX_VALUE;
                    inputs.add(singleMax);
                }

                for (byte[] arr : inputs) {
                    ByteTuple<?> tuple = ByteTuple.from(arr);
                    assertEquals(N.min(arr), tuple.min());
                    assertEquals(N.max(arr), tuple.max());
                    assertEquals(N.sum(arr), tuple.sum());
                    assertEquals(N.average(arr), tuple.average().getAsDouble());
                    assertArrayEquals(arr, tuple.toArray());
                }
            }
        }
    }

    private static ByteTuple<?> createWithOf(byte[] values) {
        return switch (values.length) {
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

    private static byte[] publicFields(ByteTuple<?> tuple) {
        return switch (tuple) {
            case ByteTuple1 t -> new byte[] { t._1 };
            case ByteTuple2 t -> new byte[] { t._1, t._2 };
            case ByteTuple3 t -> new byte[] { t._1, t._2, t._3 };
            case ByteTuple4 t -> new byte[] { t._1, t._2, t._3, t._4 };
            case ByteTuple5 t -> new byte[] { t._1, t._2, t._3, t._4, t._5 };
            case ByteTuple6 t -> new byte[] { t._1, t._2, t._3, t._4, t._5, t._6 };
            case ByteTuple7 t -> new byte[] { t._1, t._2, t._3, t._4, t._5, t._6, t._7 };
            case ByteTuple8 t -> new byte[] { t._1, t._2, t._3, t._4, t._5, t._6, t._7, t._8 };
            case ByteTuple9 t -> new byte[] { t._1, t._2, t._3, t._4, t._5, t._6, t._7, t._8, t._9 };
            default -> throw new IllegalArgumentException("Expected a nonempty tuple");
        };
    }

    private static byte[] sampleValues(int arity) {
        byte[] values = { 1, 2, 3, 4, 5, 6, 7, 8, 9 };
        return java.util.Arrays.copyOf(values, arity);
    }
}
