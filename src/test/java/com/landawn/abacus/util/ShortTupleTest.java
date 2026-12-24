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
import java.util.concurrent.atomic.AtomicInteger;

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
import com.landawn.abacus.util.u.Optional;
import com.landawn.abacus.util.stream.ShortStream;

class ShortTupleTest {

    @Nested
    class OfTests {

        @ParameterizedTest(name = "of {0}")
        @MethodSource("factoryInputs")
        void of_allArities_preservesFieldsAndOrder(short[] values) {
            ShortTuple<?> tuple = createWithOf(values);

            assertEquals(values.length, tuple.arity());
            assertArrayEquals(values, publicFields(tuple));
            assertArrayEquals(values, tuple.toArray());
        }

        private static java.util.stream.Stream<short[]> factoryInputs() {
            return java.util.stream.Stream.of(new short[] { 1 }, new short[] { 42 }, new short[] { 5 }, new short[] { 1, 2 }, new short[] { 10, 20 },
                    new short[] { 5, 10 }, new short[] { 1, 2, 3 }, new short[] { 5, 10, 15 }, new short[] { 1, 2, 3, 4 }, new short[] { 5, 10, 15, 20 },
                    new short[] { 1, 2, 3, 4, 5 }, new short[] { 5, 10, 15, 20, 25 }, new short[] { 1, 2, 3, 4, 5, 6 }, new short[] { 5, 10, 15, 20, 25, 30 },
                    new short[] { 1, 2, 3, 4, 5, 6, 7 }, new short[] { 5, 10, 15, 20, 25, 30, 35 }, new short[] { 1, 2, 3, 4, 5, 6, 7, 8 },
                    new short[] { 5, 10, 15, 20, 25, 30, 35, 40 }, new short[] { 1, 2, 3, 4, 5, 6, 7, 8, 9 },
                    new short[] { 5, 10, 15, 20, 25, 30, 35, 40, 45 });
        }
    }

    @Nested
    class FromTests {

        @ParameterizedTest(name = "from {0}")
        @NullAndEmptySource
        void from_nullOrEmpty_returnsZeroArityTuple(short[] values) {
            ShortTuple0 tuple = assertInstanceOf(ShortTuple0.class, ShortTuple.from(values));
            assertEquals(0, tuple.arity());
        }

        @ParameterizedTest(name = "from {0}")
        @MethodSource("arrayInputs")
        void from_selectsArityAndPreservesEveryField(short[] values, Class<? extends ShortTuple<?>> expectedType) {
            ShortTuple<?> tuple = assertInstanceOf(expectedType, ShortTuple.from(values.clone()));

            assertEquals(values.length, tuple.arity());
            assertArrayEquals(values, publicFields(tuple));
        }

        private static java.util.stream.Stream<Arguments> arrayInputs() {
            return java.util.stream.Stream.of(Arguments.of(new short[] { 42 }, ShortTuple1.class), Arguments.of(new short[] { 5 }, ShortTuple1.class),
                    Arguments.of(new short[] { 1 }, ShortTuple1.class), Arguments.of(new short[] { 1, 2 }, ShortTuple2.class),
                    Arguments.of(new short[] { 1, 2, 3 }, ShortTuple3.class), Arguments.of(new short[] { 10, 20, 30 }, ShortTuple3.class),
                    Arguments.of(new short[] { 1, 2, 3, 4 }, ShortTuple4.class), Arguments.of(new short[] { 5, 10, 15, 20, 25 }, ShortTuple5.class),
                    Arguments.of(new short[] { 1, 2, 3, 4, 5 }, ShortTuple5.class), Arguments.of(new short[] { 1, 2, 3, 4, 5, 6 }, ShortTuple6.class),
                    Arguments.of(new short[] { 1, 2, 3, 4, 5, 6, 7 }, ShortTuple7.class),
                    Arguments.of(new short[] { 1, 2, 3, 4, 5, 6, 7, 8 }, ShortTuple8.class),
                    Arguments.of(new short[] { 5, 10, 15, 20, 25, 30, 35, 40, 45 }, ShortTuple9.class),
                    Arguments.of(new short[] { 1, 2, 3, 4, 5, 6, 7, 8, 9 }, ShortTuple9.class));
        }

        @ParameterizedTest(name = "from {0}")
        @MethodSource("oversizedInputs")
        void from_tenElements_rejectsUnsupportedArity(short[] values) {
            assertThrows(IllegalArgumentException.class, () -> ShortTuple.from(values));
        }

        private static java.util.stream.Stream<short[]> oversizedInputs() {
            return java.util.stream.Stream.of(new short[10], new short[] { 1, 2, 3, 4, 5, 6, 7, 8, 9, 10 });
        }

        @Test
        void from_changingSourceArray_preservesFields() {
            short[] arr = new short[] { 1, 2, 3 };
            var tuple = assertInstanceOf(ShortTuple3.class, ShortTuple.from(arr));
            arr[0] = 999;
            assertEquals((short) 1, tuple._1);
        }
    }

    @Nested
    class ArityTests {

        @ParameterizedTest(name = "{0}")
        @MethodSource("arityCases")
        void arity_inputCases_returnsElementCount(String scenario, ShortTuple<?> tuple, int expected) {
            assertEquals(expected, tuple.arity(), scenario);
        }

        private static java.util.stream.Stream<Arguments> arityCases() {
            return java.util.stream.Stream.of(Arguments.of("from(null)", ShortTuple.from(null), 0),
                    Arguments.of("from(new short[0])", ShortTuple.from(new short[0]), 0), Arguments.of("of((short)1)", ShortTuple.of((short) 1), 1),
                    Arguments.of("of((short)1, (short)2)", ShortTuple.of((short) 1, (short) 2), 2),
                    Arguments.of("of((short)1, (short)2, (short)3)", ShortTuple.of((short) 1, (short) 2, (short) 3), 3),
                    Arguments.of("of((short)1, (short)2, (short)3, (short)4)", ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4), 4),
                    Arguments.of("of((short)1, (short)2, (short)3, (short)4, (short)5)", ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5),
                            5),
                    Arguments.of("of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6)",
                            ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6), 6),
                    Arguments.of("of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7)",
                            ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7), 7),
                    Arguments.of("of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7, (short)8)",
                            ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8), 8),
                    Arguments.of("of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7, (short)8, (short)9)",
                            ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8, (short) 9), 9));
        }

        @Test
        void arity_matchesEveryFactoryOverload() {
            var t0 = assertInstanceOf(ShortTuple0.class, ShortTuple.from(null));
            ShortTuple1 t1 = ShortTuple.of((short) 1);
            ShortTuple2 t2 = ShortTuple.of((short) 1, (short) 2);
            ShortTuple3 t3 = ShortTuple.of((short) 1, (short) 2, (short) 3);
            ShortTuple4 t4 = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4);
            ShortTuple5 t5 = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5);
            ShortTuple6 t6 = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6);
            ShortTuple7 t7 = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7);
            ShortTuple8 t8 = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8);
            ShortTuple9 t9 = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8, (short) 9);

            assertEquals(0, t0.arity());
            assertEquals(1, t1.arity());
            assertEquals(2, t2.arity());
            assertEquals(3, t3.arity());
            assertEquals(4, t4.arity());
            assertEquals(5, t5.arity());
            assertEquals(6, t6.arity());
            assertEquals(7, t7.arity());
            assertEquals(8, t8.arity());
            assertEquals(9, t9.arity());
        }
    }

    @Nested
    class MinTests {

        @ParameterizedTest(name = "min {0} = {1}")
        @MethodSource("minInputs")
        void min_returnsSmallestComponent(short[] values, short expected) {
            assertEquals(expected, createWithOf(values).min());
        }

        private static java.util.stream.Stream<Arguments> minInputs() {
            return java.util.stream.Stream.of(Arguments.of(new short[] { 1 }, (short) 1), Arguments.of(new short[] { 5 }, (short) 5),
                    Arguments.of(new short[] { 1, 2 }, (short) 1), Arguments.of(new short[] { 3, 1 }, (short) 1), Arguments.of(new short[] { 5, 2 }, (short) 2),
                    Arguments.of(new short[] { 1, 2, 3 }, (short) 1), Arguments.of(new short[] { 3, 1, 2 }, (short) 1),
                    Arguments.of(new short[] { 5, 2, 8 }, (short) 2), Arguments.of(new short[] { 5, 2, 8, 1 }, (short) 1));
        }

        @Test
        void min_nullArray_throwsNoSuchElementException() {
            assertThrows(NoSuchElementException.class, () -> ShortTuple.from(null).min());
        }

        @Test
        void min_handlesNonemptyAndEmptyTuples() {
            ShortTuple.ShortTuple3 tuple = ShortTuple.of((short) 15, (short) 5, (short) 10);
            assertEquals(5, tuple.min());

            var empty = assertInstanceOf(ShortTuple.ShortTuple0.class, ShortTuple.from(new short[0]));
            assertThrows(NoSuchElementException.class, () -> empty.min());
        }

        @Test
        void min_mixedSignsAndAscendingValues_returnsSmallestValue() {
            assertEquals((short) 2, ShortTuple.of((short) 5, (short) 2, (short) 8).min());
            assertEquals((short) 1, ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5).min());
            assertEquals((short) -10, ShortTuple.of((short) -5, (short) -10, (short) 0).min());
        }

        @Test
        void min_concreteEmptyTuple_throwsNoSuchElementException() {
            var tuple = assertInstanceOf(ShortTuple0.class, ShortTuple.from(new short[0]));
            assertThrows(NoSuchElementException.class, () -> tuple.min());
        }

        @Test
        void min_emptyBaseTuple_throwsNoSuchElementException() {
            ShortTuple<?> tuple = ShortTuple.from(null);
            assertThrows(NoSuchElementException.class, () -> tuple.min());
        }
    }

    @Nested
    class MaxTests {

        @ParameterizedTest(name = "max {0} = {1}")
        @MethodSource("maxInputs")
        void max_returnsLargestComponent(short[] values, short expected) {
            assertEquals(expected, createWithOf(values).max());
        }

        private static java.util.stream.Stream<Arguments> maxInputs() {
            return java.util.stream.Stream.of(Arguments.of(new short[] { 1 }, (short) 1), Arguments.of(new short[] { 5 }, (short) 5),
                    Arguments.of(new short[] { 1, 2 }, (short) 2), Arguments.of(new short[] { 3, 1 }, (short) 3), Arguments.of(new short[] { 5, 2 }, (short) 5),
                    Arguments.of(new short[] { 1, 2, 3 }, (short) 3), Arguments.of(new short[] { 3, 1, 2 }, (short) 3),
                    Arguments.of(new short[] { 5, 2, 8 }, (short) 8));
        }

        @Test
        void max_nullArray_throwsNoSuchElementException() {
            assertThrows(NoSuchElementException.class, () -> ShortTuple.from(null).max());
        }

        @Test
        void max_handlesNonemptyAndEmptyTuples() {
            ShortTuple.ShortTuple3 tuple = ShortTuple.of((short) 15, (short) 5, (short) 10);
            assertEquals(15, tuple.max());

            var empty = assertInstanceOf(ShortTuple.ShortTuple0.class, ShortTuple.from(new short[0]));
            assertThrows(NoSuchElementException.class, () -> empty.max());
        }

        @Test
        void max_mixedSignsAndAscendingValues_returnsLargestValue() {
            assertEquals((short) 8, ShortTuple.of((short) 5, (short) 2, (short) 8).max());
            assertEquals((short) 5, ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5).max());
            assertEquals((short) 10, ShortTuple.of((short) -5, (short) 0, (short) 10).max());
        }

        @Test
        void max_concreteEmptyTuple_throwsNoSuchElementException() {
            var tuple = assertInstanceOf(ShortTuple0.class, ShortTuple.from(new short[0]));
            assertThrows(NoSuchElementException.class, () -> tuple.max());
        }

        @Test
        void max_emptyBaseTuple_throwsNoSuchElementException() {
            ShortTuple<?> tuple = ShortTuple.from(null);
            assertThrows(NoSuchElementException.class, () -> tuple.max());
        }

        @Test
        void withMaxValues() {
            short max = Short.MAX_VALUE / 2;
            ShortTuple2 tuple = ShortTuple.of(max, max);
            assertEquals(max, tuple.min());
            assertEquals(max, tuple.max());
        }
    }

    @Nested
    class SumTests {

        @ParameterizedTest(name = "sum {0} = {1}")
        @MethodSource("sumInputs")
        void sum_addsEveryComponent(short[] values, int expected) {
            assertEquals(expected, createWithOf(values).sum());
        }

        private static java.util.stream.Stream<Arguments> sumInputs() {
            return java.util.stream.Stream.of(Arguments.of(new short[] { 1 }, 1), Arguments.of(new short[] { 5 }, 5), Arguments.of(new short[] { 1, 2 }, 3),
                    Arguments.of(new short[] { 5, 2 }, 7), Arguments.of(new short[] { 1, 2, 3 }, 6));
        }

        @Test
        void sum_returnsInt() {
            ShortTuple3 tuple = ShortTuple.of((short) 100, (short) 200, (short) 300);
            int sum = tuple.sum();
            assertEquals(600, sum);
            // Note: sum() returns int (not short) for ShortTuple
        }

        @Test
        void sum_handlesNonemptyAndEmptyTuples() {
            ShortTuple.ShortTuple3 tuple = ShortTuple.of((short) 5, (short) 10, (short) 15);
            assertEquals(30, tuple.sum());

            var empty = assertInstanceOf(ShortTuple.ShortTuple0.class, ShortTuple.from(new short[0]));
            assertEquals(0, empty.sum());
        }

        @Test
        void sum_handlesTriplesFiveValuesAndNullInput() {
            assertEquals(60, ShortTuple.of((short) 10, (short) 20, (short) 30).sum());
            assertEquals(15, ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5).sum());
            assertEquals(0, ShortTuple.from(null).sum());
        }

        @Test
        void sum_concreteEmptyTuple_returnsZero() {
            var tuple = assertInstanceOf(ShortTuple0.class, ShortTuple.from(new short[0]));
            assertEquals(0, tuple.sum());
        }

        @Test
        void sum_emptyBaseTuple_returnsZero() {
            ShortTuple<?> tuple = ShortTuple.from(null);
            assertEquals(0, tuple.sum());
        }
    }

    @Nested
    class AverageTests {

        @ParameterizedTest(name = "average {0} = {1}")
        @MethodSource("averageInputs")
        void average_returnsArithmeticMean(short[] values, double expected) {
            assertEquals(expected, createWithOf(values).average().getAsDouble());
        }

        private static java.util.stream.Stream<Arguments> averageInputs() {
            return java.util.stream.Stream.of(Arguments.of(new short[] { 1 }, 1.0), Arguments.of(new short[] { 1, 2 }, 1.5),
                    Arguments.of(new short[] { 1, 2, 3 }, 2.0));
        }

        @ParameterizedTest(name = "average {0} = {1} within {2}")
        @MethodSource("averageInputsWithinTolerance")
        void average_returnsArithmeticMeanWithinTolerance(short[] values, double expected, double delta) {
            assertEquals(expected, createWithOf(values).average().getAsDouble(), delta);
        }

        private static java.util.stream.Stream<Arguments> averageInputsWithinTolerance() {
            return java.util.stream.Stream.of(Arguments.of(new short[] { 5 }, 5.0, 0.0001), Arguments.of(new short[] { 5 }, 5.0, 0.001),
                    Arguments.of(new short[] { 1 }, 1.0, 0.001), Arguments.of(new short[] { 1, 3 }, 2.0, 0.0001),
                    Arguments.of(new short[] { 4, 6 }, 5.0, 0.001), Arguments.of(new short[] { 1, 2, 3 }, 2.0, 0.0001),
                    Arguments.of(new short[] { 1, 2, 3 }, 2.0, 0.001), Arguments.of(new short[] { 1, 2, 3, 4 }, 2.5, 0.001));
        }

        @Test
        void average_nullArray_returnsEmptyOptional() {
            assertTrue(ShortTuple.from(null).average().isEmpty());
        }

        @Test
        void average_handlesNonemptyAndEmptyTuples() {
            ShortTuple.ShortTuple3 tuple = ShortTuple.of((short) 5, (short) 10, (short) 15);
            assertEquals(10.0, tuple.average().getAsDouble());

            final ShortTuple.ShortTuple2 balanced = ShortTuple.of((short) -1, (short) 1);
            assertTrue(balanced.average().isPresent());
            assertEquals(0.0, balanced.average().getAsDouble());
            assertEquals(-0.5, ShortTuple.of(Short.MIN_VALUE, Short.MAX_VALUE).average().getAsDouble());

            var empty = assertInstanceOf(ShortTuple.ShortTuple0.class, ShortTuple.from(new short[0]));
            assertTrue(empty.average().isEmpty());
        }

        @Test
        void average_threeAndFiveValues_returnsMean() {
            assertEquals(20.0, ShortTuple.of((short) 10, (short) 20, (short) 30).average().getAsDouble(), 0.0001);
            assertEquals(3.0, ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5).average().getAsDouble(), 0.0001);
        }

        @Test
        void average_concreteEmptyTuple_returnsEmptyOptional() {
            var tuple = assertInstanceOf(ShortTuple0.class, ShortTuple.from(new short[0]));
            assertTrue(tuple.average().isEmpty());
        }

        @Test
        void average_emptyBaseTuple_returnsEmptyOptional() {
            ShortTuple<?> tuple = ShortTuple.from(null);
            assertTrue(tuple.average().isEmpty());
        }
    }

    @Nested
    class MedianTests {

        @Test
        void median_singleton_comparesMedianWithLowerMedian() {
            ShortTuple.ShortTuple1 tuple = ShortTuple.of((short) 1);
            assertEquals(1.0, tuple.median());
            assertEquals((short) 1, tuple.lowerMedian());
        }

        @Test
        void median_pair_comparesMedianWithLowerMedian() {
            ShortTuple.ShortTuple2 tuple = ShortTuple.of((short) 1, (short) 2);
            assertEquals(1.5, tuple.median());
            assertEquals((short) 1, tuple.lowerMedian());
        }

        @Test
        void median_triple_comparesMedianWithLowerMedian() {
            ShortTuple.ShortTuple3 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3);
            assertEquals(2.0, tuple.median());
            assertEquals((short) 2, tuple.lowerMedian());
        }

        @Test
        void tuple4_medianAndLowerMedian_all24PermutationsAndEdgeCases() {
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
        void tuple5_medianAndLowerMedian_all120PermutationsAndEdgeCases() {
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
        void lowerMedian_selectsLowerMiddleValue(short[] values, short expected) {
            assertEquals(expected, createWithOf(values).lowerMedian());
        }

        private static java.util.stream.Stream<Arguments> lowerMedianInputs() {
            return java.util.stream.Stream.of(Arguments.of(new short[] { 5 }, (short) 5), Arguments.of(new short[] { 1 }, (short) 1),
                    Arguments.of(new short[] { 5, 2 }, (short) 2), Arguments.of(new short[] { 30, 10, 20 }, (short) 20),
                    Arguments.of(new short[] { 1, 3, 2 }, (short) 2), Arguments.of(new short[] { 3, 1, 2 }, (short) 2),
                    Arguments.of(new short[] { 1, 2, 3, 4 }, (short) 2));
        }

        @Test
        void lowerMedian_evenArityDocExamplesDifferFromMedian() {
            assertEquals((short) 2, ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4).lowerMedian());
            assertEquals(2.5, ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4).median());
            assertEquals((short) 3, ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6).lowerMedian());
            assertEquals(3.5, ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6).median());
            assertEquals((short) 4, ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8).lowerMedian());
            assertEquals(4.5, ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8).median());
        }

        @Test
        void lowerMedian_ascendingPair_returnsFirstComponent() {
            ShortTuple2 tuple = ShortTuple.of((short) 1, (short) 2);
            short median = tuple.lowerMedian();
            assertEquals((short) 1, median);
        }

        @Test
        void lowerMedian_nullArray_throwsNoSuchElementException() {
            assertThrows(NoSuchElementException.class, () -> ShortTuple.from(null).lowerMedian());
        }

        @Test
        void lowerMedian_fourComponents_selectsLowerMiddle() {
            ShortTuple4 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4);
            short median = tuple.lowerMedian();
            assertEquals((short) 2, median);
        }

        @Test
        void lowerMedian_fiveComponents_selectsMiddle() {
            ShortTuple5 tuple = ShortTuple.of((short) 50, (short) 10, (short) 30, (short) 20, (short) 40);
            short median = tuple.lowerMedian();
            assertEquals((short) 30, median);
        }

        @Test
        void lowerMedian_selectsOrderedComponent() {
            ShortTuple.ShortTuple3 tuple = ShortTuple.of((short) 15, (short) 5, (short) 10);
            assertEquals(10, tuple.lowerMedian());

            ShortTuple.ShortTuple4 evenTuple = ShortTuple.of((short) 5, (short) 10, (short) 15, (short) 20);
            assertEquals((short) 10, evenTuple.lowerMedian()); // even arity returns the lower of the two middle values: 10

            var empty = assertInstanceOf(ShortTuple.ShortTuple0.class, ShortTuple.from(new short[0]));
            assertThrows(NoSuchElementException.class, () -> empty.lowerMedian());
        }

        @Test
        void lowerMedian_selectsMiddleOrLowerOfMiddlePair() {
            // Odd number of elements - returns middle value
            assertEquals((short) 2, ShortTuple.of((short) 3, (short) 1, (short) 2).lowerMedian());
            assertEquals((short) 3, ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5).lowerMedian());

            // Even number of elements - returns lower middle value
            assertEquals((short) 2, ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4).lowerMedian());
        }

        @Test
        void lowerMedian_emptyTuple_throwsNoSuchElementException() {
            var tuple = assertInstanceOf(ShortTuple0.class, ShortTuple.from(new short[0]));
            assertThrows(NoSuchElementException.class, () -> tuple.lowerMedian());
        }

        @Test
        void lowerMedian_emptyBaseTuple_throwsNoSuchElementException() {
            ShortTuple<?> tuple = ShortTuple.from(null);
            assertThrows(NoSuchElementException.class, () -> tuple.lowerMedian());
        }
    }

    @Nested
    class ReversedTests {

        @ParameterizedTest(name = "reverse all fields at arity {0}")
        @ValueSource(ints = { 2, 3, 4, 5, 6, 7, 8, 9 })
        void reversed_preservesTypeAndReversesEveryField(int arity) {
            short[] values = sampleValues(arity);
            ShortTuple<?> tuple = createWithOf(values);
            ShortTuple<?> reversed = tuple.reversed();

            assertInstanceOf(tuple.getClass(), reversed);
            assertArrayEquals(values, publicFields(tuple));
            short[] fields = publicFields(reversed);
            for (int i = 0; i < arity; i++) {
                assertEquals(values[arity - 1 - i], fields[i], "field " + (i + 1));
            }
        }

        @Test
        void reversed_concreteEmptyTuple_returnsSameInstance() {
            var tuple = assertInstanceOf(ShortTuple0.class, ShortTuple.from(new short[0]));
            ShortTuple0 reversed = tuple.reversed();
            assertSame(tuple, reversed);
        }

        @Test
        void reversed_singleton_returnsSameInstance() {
            ShortTuple.ShortTuple1 tuple = ShortTuple.of((short) 1);
            ShortTuple.ShortTuple1 reversed = tuple.reversed();
            assertSame(tuple, reversed);
            assertEquals(1, reversed._1);
        }

        @Test
        void reversed_singleton_preservesComponent() {
            ShortTuple1 tuple = ShortTuple.of((short) 5);
            ShortTuple1 reversed = tuple.reversed();
            assertEquals((short) 5, reversed._1);
        }

        @Test
        void reversed_reversesElementOrder() {
            // Test Tuple0
            var empty = assertInstanceOf(ShortTuple.ShortTuple0.class, ShortTuple.from(new short[0]));
            ShortTuple.ShortTuple0 reversedEmpty = empty.reversed();
            assertEquals(0, reversedEmpty.arity());

            // Test Tuple1
            ShortTuple.ShortTuple1 tuple1 = ShortTuple.of((short) 5);
            ShortTuple.ShortTuple1 reversed1 = tuple1.reversed();
            assertEquals(5, reversed1._1);

            // Test Tuple2
            ShortTuple.ShortTuple2 tuple2 = ShortTuple.of((short) 5, (short) 10);
            ShortTuple.ShortTuple2 reversed2 = tuple2.reversed();
            assertEquals(10, reversed2._1);
            assertEquals(5, reversed2._2);

            // Test Tuple3
            ShortTuple.ShortTuple3 tuple3 = ShortTuple.of((short) 5, (short) 10, (short) 15);
            ShortTuple.ShortTuple3 reversed3 = tuple3.reversed();
            assertEquals(15, reversed3._1);
            assertEquals(10, reversed3._2);
            assertEquals(5, reversed3._3);

            // Test larger tuples
            ShortTuple.ShortTuple5 tuple5 = ShortTuple.of((short) 5, (short) 10, (short) 15, (short) 20, (short) 25);
            ShortTuple.ShortTuple5 reversed5 = tuple5.reversed();
            assertEquals(25, reversed5._1);
            assertEquals(20, reversed5._2);
            assertEquals(15, reversed5._3);
            assertEquals(10, reversed5._4);
            assertEquals(5, reversed5._5);
        }

        @Test
        void reversed_nullArray_preservesEmptyValue_zeroSize() {
            ShortTuple<?> reversed = ShortTuple.from(null).reversed();
            assertEquals(0, reversed.arity());
        }

        @Test
        void reversed_singleton_preservesComponent_fortyTwo() {
            ShortTuple1 reversed = ShortTuple.of((short) 42).reversed();
            assertEquals((short) 42, reversed._1);
        }

        @Test
        void reversed_pair_reversesFieldOrder() {
            ShortTuple2 reversed = ShortTuple.of((short) 10, (short) 20).reversed();
            assertEquals((short) 20, reversed._1);
            assertEquals((short) 10, reversed._2);
        }

        @Test
        void reversed_triple_reversesFieldOrder() {
            ShortTuple3 reversed = ShortTuple.of((short) 1, (short) 2, (short) 3).reversed();
            assertEquals((short) 3, reversed._1);
            assertEquals((short) 2, reversed._2);
            assertEquals((short) 1, reversed._3);
        }

        @Test
        void reversed_concreteEmptyTuple_preservesEmptyValue() {
            var tuple = assertInstanceOf(ShortTuple0.class, ShortTuple.from(new short[0]));
            ShortTuple<ShortTuple0> reversed = tuple.reversed();
            assertNotNull(reversed);
            assertEquals(0, reversed.arity());
        }

        @Test
        void reversed_nullArray_preservesEmptyValue() {
            ShortTuple<?> tuple = ShortTuple.from(null);
            assertNotNull(tuple.reversed());
        }

        @Test
        void reversed_fourComponents_swapsOuterFields() {
            ShortTuple4 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4);
            ShortTuple4 reversed = tuple.reversed();
            assertEquals((short) 4, reversed._1);
            assertEquals((short) 3, reversed._2);
            assertEquals((short) 2, reversed._3);
            assertEquals((short) 1, reversed._4);
        }
    }

    @Nested
    class ContainsTests {

        @ParameterizedTest(name = "arity {0}: contains checks every component")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void contains_checksEveryComponentAndRejectsMissingValue(int arity) {
            short[] values = new short[arity];
            for (int i = 0; i < arity; i++) {
                values[i] = (short) (i + 1);
            }
            ShortTuple<?> tuple = ShortTuple.from(values);
            for (short value : values) {
                assertTrue(tuple.contains(value), "missing component " + value);
            }
            assertFalse(tuple.contains((short) 100));
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("containsCases")
        void contains_inputCases_matchExpectedMembership(String scenario, ShortTuple<?> tuple, short[] present, short[] absent) {
            for (short value : present) {
                assertTrue(tuple.contains(value), scenario + ": expected to contain " + value);
            }
            for (short value : absent) {
                assertFalse(tuple.contains(value), scenario + ": expected to exclude " + value);
            }
        }

        private static java.util.stream.Stream<Arguments> containsCases() {
            return java.util.stream.Stream.of(
                    Arguments.of("from(new short[0])", ShortTuple.from(new short[0]), new short[] {}, new short[] { (short) 1, (short) 5 }),
                    Arguments.of("from(null)", ShortTuple.from(null), new short[] {}, new short[] { (short) 10, (short) 1 }),
                    Arguments.of("of((short)1)", ShortTuple.of((short) 1), new short[] { (short) 1 }, new short[] { (short) 2, (short) 99 }),
                    Arguments.of("of((short)42)", ShortTuple.of((short) 42), new short[] { (short) 42 }, new short[] { (short) 43 }),
                    Arguments.of("of((short)5)", ShortTuple.of((short) 5), new short[] { (short) 5 }, new short[] { (short) 10 }),
                    Arguments.of("of((short)1, (short)2)", ShortTuple.of((short) 1, (short) 2), new short[] { (short) 1, (short) 2 },
                            new short[] { (short) 3, (short) 5 }),
                    Arguments.of("of((short)1, (short)2, (short)3)", ShortTuple.of((short) 1, (short) 2, (short) 3),
                            new short[] { (short) 1, (short) 2, (short) 3 }, new short[] { (short) 5, (short) 99 }),
                    Arguments.of("of((short)10, (short)20, (short)30)", ShortTuple.of((short) 10, (short) 20, (short) 30),
                            new short[] { (short) 20, (short) 10, (short) 30 }, new short[] { (short) 40 }),
                    Arguments.of("of((short)5, (short)10, (short)15)", ShortTuple.of((short) 5, (short) 10, (short) 15),
                            new short[] { (short) 5, (short) 10, (short) 15 }, new short[] { (short) 20 }),
                    Arguments.of("of((short)1, (short)2, (short)3, (short)4)", ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4),
                            new short[] { (short) 2, (short) 3, (short) 4, (short) 1 }, new short[] { (short) 99, (short) 5 }),
                    Arguments.of("of((short)1, (short)2, (short)3, (short)4, (short)5)", ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5),
                            new short[] { (short) 2, (short) 3, (short) 4, (short) 5, (short) 1 }, new short[] { (short) 99, (short) 10 }),
                    Arguments.of("of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6)",
                            ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6),
                            new short[] { (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 1 }, new short[] { (short) 99, (short) 7 }),
                    Arguments.of("of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7)",
                            ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7),
                            new short[] { (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 1 }, new short[] { (short) 99, (short) 8 }),
                    Arguments.of("of((short)5, (short)10, (short)15, (short)20, (short)25, (short)30, (short)35)",
                            ShortTuple.of((short) 5, (short) 10, (short) 15, (short) 20, (short) 25, (short) 30, (short) 35), new short[] { (short) 35 },
                            new short[] { (short) 40 }),
                    Arguments.of("of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7, (short)8)",
                            ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8),
                            new short[] { (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8, (short) 1 },
                            new short[] { (short) 99, (short) 9 }),
                    Arguments.of("of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7, (short)8, (short)9)",
                            ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8, (short) 9),
                            new short[] { (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8, (short) 9, (short) 1 },
                            new short[] { (short) 99, (short) 10 }));
        }
    }

    @Nested
    class ToArrayTests {

        @Test
        void toArray_nullArray_returnsEmptyArray() {
            short[] array = ShortTuple.from(null).toArray();
            assertEquals(0, array.length);
        }

        @Test
        void toArray_independence() {
            ShortTuple3 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3);
            short[] arr1 = tuple.toArray();
            short[] arr2 = tuple.toArray();
            arr1[0] = 999;
            assertEquals((short) 1, arr2[0]);
        }

        @Test
        void toArray_modification() {
            ShortTuple3 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3);
            short[] array = tuple.toArray();
            array[0] = (short) 99;
            assertEquals((short) 1, tuple._1);
        }

        @Test
        void toArray_preservesElements() {
            ShortTuple.ShortTuple3 tuple = ShortTuple.of((short) 5, (short) 10, (short) 15);
            short[] array = tuple.toArray();
            assertEquals(3, array.length);
            assertEquals(5, array[0]);
            assertEquals(10, array[1]);
            assertEquals(15, array[2]);

            // Ensure it's a copy
            array[0] = 50;
            assertEquals(5, tuple._1);
        }

        @Test
        void toArray_triple_preservesLengthAndOrder() {
            ShortTuple3 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3);
            short[] array = tuple.toArray();
            assertEquals(3, array.length);
            assertEquals((short) 1, array[0]);
            assertEquals((short) 2, array[1]);
            assertEquals((short) 3, array[2]);
        }

        @Test
        void toArray_triple_mutationLeavesNextExportUnchanged() {
            short[] array = ShortTuple.of((short) 1, (short) 2, (short) 3).toArray();
            assertArrayEquals(new short[] { 1, 2, 3 }, array);

            // Test that modifications to returned array don't affect tuple
            array[0] = 999;
            assertEquals((short) 1, ShortTuple.of((short) 1, (short) 2, (short) 3).toArray()[0]);
        }

        @Test
        void toArray_singleton_exportsExpectedArray_arrayComparison() {
            ShortTuple1 tuple = ShortTuple.of((short) 1);
            short[] array = tuple.toArray();
            assertArrayEquals(new short[] { 1 }, array);
        }

        @Test
        void toArray_pair_exportsExpectedArray() {
            ShortTuple2 tuple = ShortTuple.of((short) 1, (short) 2);
            short[] array = tuple.toArray();
            assertArrayEquals(new short[] { 1, 2 }, array);
        }

        @Test
        void toArray_triple_exportsExpectedArray_startsWithOne() {
            ShortTuple3 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3);
            short[] array = tuple.toArray();
            assertArrayEquals(new short[] { 1, 2, 3 }, array);
        }

        @Test
        void toArrayModificationDoesNotAffectTuple() {
            ShortTuple3 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3);
            short[] array = tuple.toArray();
            array[0] = (short) 100;
            assertEquals((short) 1, tuple._1);
        }

        @Test
        void toArray_concreteEmptyTuple_returnsEmptyArray() {
            var tuple = assertInstanceOf(ShortTuple0.class, ShortTuple.from(new short[0]));
            short[] array = tuple.toArray();
            assertEquals(0, array.length);
        }

        @Test
        void toArray_singleton_exportsExpectedArray() {
            ShortTuple1 tuple = ShortTuple.of((short) 1);
            short[] array = tuple.toArray();
            assertArrayEquals(new short[] { (short) 1 }, array);
        }

        @Test
        void toArray_triple_exportsExpectedArray() {
            ShortTuple3 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3);
            short[] array = tuple.toArray();
            assertArrayEquals(new short[] { (short) 1, (short) 2, (short) 3 }, array);
        }
    }

    @Nested
    class ToListTests {

        @Test
        void toList_nullArray_returnsEmptyList() {
            ShortList list = ShortTuple.from(null).toList();
            assertEquals(0, list.size());
        }

        @Test
        void toList_preservesElements() {
            ShortTuple.ShortTuple3 tuple = ShortTuple.of((short) 5, (short) 10, (short) 15);
            ShortList list = tuple.toList();
            assertEquals(3, list.size());
            assertEquals(5, list.get(0));
            assertEquals(10, list.get(1));
            assertEquals(15, list.get(2));
        }

        @Test
        void toList_triple_preservesFirstComponent() {
            ShortTuple3 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3);
            ShortList list = tuple.toList();
            assertEquals(3, list.size());
            assertEquals((short) 1, list.get(0));
        }

        @Test
        void toList_triple_preservesSizeAndOrder() {
            ShortList list = ShortTuple.of((short) 1, (short) 2, (short) 3).toList();
            assertNotNull(list);
            assertEquals(3, list.size());
            assertEquals((short) 1, list.get(0));
            assertEquals((short) 2, list.get(1));
            assertEquals((short) 3, list.get(2));
        }

        @Test
        void toList_singleton_preservesSizeAndOrder() {
            ShortTuple1 tuple = ShortTuple.of((short) 1);
            ShortList list = tuple.toList();
            assertEquals(1, list.size());
            assertEquals((short) 1, list.get(0));
        }

        @Test
        void toList_pair_preservesSizeAndOrder() {
            ShortTuple2 tuple = ShortTuple.of((short) 1, (short) 2);
            ShortList list = tuple.toList();
            assertEquals(2, list.size());
            assertEquals((short) 1, list.get(0));
            assertEquals((short) 2, list.get(1));
        }

        @Test
        void toList_triple_preservesLastComponent() {
            ShortTuple3 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3);
            ShortList list = tuple.toList();
            assertEquals(3, list.size());
            assertEquals((short) 3, list.get(2));
        }

        @Test
        void toList_concreteEmptyTuple_returnsEmptyList() {
            var tuple = assertInstanceOf(ShortTuple0.class, ShortTuple.from(new short[0]));
            ShortList list = tuple.toList();
            assertEquals(0, list.size());
        }

        @Test
        void toList_triple_preservesSizeAndOrder_startsWithOne() {
            ShortTuple3 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3);
            ShortList list = tuple.toList();
            assertEquals(3, list.size());
            assertEquals((short) 1, list.get(0));
            assertEquals((short) 2, list.get(1));
            assertEquals((short) 3, list.get(2));
        }

        @Test
        void toList_aritiesFourToNine_preservesSizeAndOrder() {
            ShortTuple4 tuple4 = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4);
            ShortList list4 = tuple4.toList();
            assertEquals(4, list4.size());
            assertEquals((short) 4, list4.get(3));

            ShortTuple9 tuple9 = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8, (short) 9);
            ShortList list9 = tuple9.toList();
            assertEquals(9, list9.size());
            assertEquals((short) 9, list9.get(8));
        }
    }

    @Nested
    class ForEachTests {

        @ParameterizedTest(name = "one callback per component at arity {0}")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void forEach_callsConsumerOncePerComponent(int arity) {
            ShortTuple<?> tuple = createWithOf(sampleValues(arity));
            List<Integer> count = new ArrayList<>();
            tuple.forEach(v -> count.add(1));
            assertEquals(arity, count.size());
        }

        @ParameterizedTest(name = "collects {0}")
        @MethodSource("collectsInputs")
        void forEach_collectsEveryComponent(short[] input) {
            ShortTuple<?> tuple = createWithOf(input);
            List<Short> values = new ArrayList<>();
            tuple.forEach(values::add);
            assertEquals(input.length, values.size());
        }

        private static java.util.stream.Stream<short[]> collectsInputs() {
            return java.util.stream.Stream.of(new short[] { 1, 2, 3 }, new short[] { 1, 2, 3, 4, 5 });
        }

        @ParameterizedTest(name = "counts {0}")
        @MethodSource("countsInputs")
        void forEach_countsEveryComponent(short[] input) {
            ShortTuple<?> tuple = createWithOf(input);
            AtomicInteger count = new AtomicInteger(0);
            tuple.forEach(value -> count.incrementAndGet());
            assertEquals(input.length, count.get());
        }

        private static java.util.stream.Stream<short[]> countsInputs() {
            return java.util.stream.Stream.of(new short[] { 1, 2, 3, 4, 5 }, new short[] { 1, 2, 3, 4, 5, 6 }, new short[] { 1, 2, 3, 4, 5, 6, 7 },
                    new short[] { 1, 2, 3, 4, 5, 6, 7, 8 }, new short[] { 1, 2, 3, 4, 5, 6, 7, 8, 9 });
        }

        @Test
        void forEach_pair_collectsComponentsInOrder() throws Exception {
            ShortTuple2 tuple = ShortTuple.of((short) 1, (short) 2);
            List<Short> values = new ArrayList<>();
            tuple.forEach(values::add);
            assertEquals(2, values.size());
            assertEquals((short) 1, values.get(0).shortValue());
            assertEquals((short) 2, values.get(1).shortValue());
        }

        @Test
        void forEach_nullArray_skipsConsumer() {
            AtomicInteger sum = new AtomicInteger(0);
            ShortTuple.from(null).forEach(v -> sum.addAndGet(v));
            assertEquals(0, sum.get());
        }

        @Test
        void forEach_singleton_accumulatesComponentSum() {
            ShortTuple1 tuple = ShortTuple.of((short) 1);
            AtomicInteger sum = new AtomicInteger(0);
            tuple.forEach(value -> sum.addAndGet(value));
            assertEquals(1, sum.get());
        }

        @Test
        void forEach_pair_accumulatesComponentSum() {
            ShortTuple2 tuple = ShortTuple.of((short) 1, (short) 2);
            AtomicInteger sum = new AtomicInteger(0);
            tuple.forEach(value -> sum.addAndGet(value));
            assertEquals(3, sum.get());
        }

        @Test
        void forEach_triple_accumulatesComponentSum_sumOfFirstThreeIntegers() {
            ShortTuple3 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3);
            AtomicInteger sum = new AtomicInteger(0);
            tuple.forEach(value -> sum.addAndGet(value));
            assertEquals(6, sum.get());
        }

        @Test
        void forEach_fourComponents_accumulatesComponentSum() {
            ShortTuple4 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4);
            AtomicInteger sum = new AtomicInteger(0);
            tuple.forEach(value -> sum.addAndGet(value));
            assertEquals(10, sum.get());
        }

        @Test
        void forEach_visitsElements() {
            ShortTuple.ShortTuple3 tuple = ShortTuple.of((short) 5, (short) 10, (short) 15);
            int[] sum = { 0 };
            tuple.forEach(s -> sum[0] += s);
            assertEquals(30, sum[0]);

            // Test Tuple2 forEach
            ShortTuple.ShortTuple2 tuple2 = ShortTuple.of((short) 5, (short) 10);
            int[] count = { 0 };
            tuple2.forEach(s -> count[0]++);
            assertEquals(2, count[0]);
        }

        @Test
        void forEach_triple_accumulatesComponentSum() {
            ShortTuple3 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3);
            AtomicInteger sum = new AtomicInteger(0);
            tuple.forEach(v -> sum.addAndGet(v));
            assertEquals(6, sum.get());
        }

        @Test
        void forEach_concreteEmptyTuple_skipsConsumer() {
            var tuple = assertInstanceOf(ShortTuple0.class, ShortTuple.from(new short[0]));
            List<Short> result = new ArrayList<>();
            tuple.forEach(i -> result.add(i));
            assertEquals(0, result.size());
        }

        @Test
        void forEach_singleton_visitsComponentsInOrder() {
            ShortTuple1 tuple = ShortTuple.of((short) 1);
            List<Short> result = new ArrayList<>();
            tuple.forEach(i -> result.add(i));
            assertEquals(1, result.size());
            assertEquals(Short.valueOf((short) 1), result.get(0));
        }

        @Test
        void forEach_pair_visitsComponentsInOrder() {
            ShortTuple2 tuple = ShortTuple.of((short) 10, (short) 20);
            List<Short> result = new ArrayList<>();
            tuple.forEach(i -> result.add(i));
            assertEquals(2, result.size());
            assertEquals(Short.valueOf((short) 10), result.get(0));
            assertEquals(Short.valueOf((short) 20), result.get(1));
        }

        @Test
        void forEach_triple_visitsComponentsInOrder() {
            ShortTuple3 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3);
            List<Short> result = new ArrayList<>();
            tuple.forEach(i -> result.add(i));
            assertEquals(3, result.size());
            assertEquals(Short.valueOf((short) 1), result.get(0));
            assertEquals(Short.valueOf((short) 2), result.get(1));
            assertEquals(Short.valueOf((short) 3), result.get(2));
        }

        @Test
        void forEach_triple_visitsComponentsInOrder_multiplesOfTen() {
            ShortTuple3 tuple = ShortTuple.of((short) 10, (short) 20, (short) 30);
            List<Short> result = new ArrayList<>();
            tuple.forEach(i -> result.add(i));
            assertEquals(3, result.size());
            assertEquals(Short.valueOf((short) 30), result.get(2));
        }

        @Test
        void forEach_fourComponents_visitsComponentsInOrder() {
            ShortTuple4 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4);
            List<Short> result = new ArrayList<>();
            tuple.forEach(i -> result.add(i));
            assertEquals(4, result.size());
            assertEquals(Short.valueOf((short) 4), result.get(3));
        }
    }

    @Nested
    class StreamTests {

        @Test
        void stream_nullArray_sumsComponents() {
            int sum = ShortTuple.from(null).stream().sum();
            assertEquals(0, sum);
        }

        @Test
        void stream_singleton_sumsComponents_inlineStream() {
            ShortTuple1 tuple = ShortTuple.of((short) 1);
            int sum = tuple.stream().sum();
            assertEquals(1, sum);
        }

        @Test
        void stream_pair_sumsComponents() {
            ShortTuple2 tuple = ShortTuple.of((short) 1, (short) 2);
            int sum = tuple.stream().sum();
            assertEquals(3, sum);
        }

        @Test
        void stream_triple_sumsComponents_inlineStream() {
            ShortTuple3 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3);
            int sum = tuple.stream().sum();
            assertEquals(6, sum);
        }

        @Test
        void stream_visitsElements() {
            ShortTuple.ShortTuple3 tuple = ShortTuple.of((short) 5, (short) 10, (short) 15);
            short[] array = tuple.stream().toArray();
            assertEquals(3, array.length);
            assertEquals(5, array[0]);
            assertEquals(10, array[1]);
            assertEquals(15, array[2]);

            long count = tuple.stream().filter(s -> s > 7).count();
            assertEquals(2, count);
        }

        @Test
        void stream_triple_sumsComponents() {
            int sum = ShortTuple.of((short) 1, (short) 2, (short) 3).stream().sum();
            assertEquals(6, sum);
        }

        @Test
        void stream_concreteEmptyTuple_countsComponents() {
            var tuple = assertInstanceOf(ShortTuple0.class, ShortTuple.from(new short[0]));
            ShortStream stream = tuple.stream();
            assertEquals(0, stream.count());
        }

        @Test
        void stream_singleton_sumsComponents() {
            ShortTuple1 tuple = ShortTuple.of((short) 1);
            ShortStream stream = tuple.stream();
            assertEquals(1, stream.sum());
        }

        @Test
        void stream_triple_sumsComponents_typedStream() {
            ShortTuple3 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3);
            ShortStream stream = tuple.stream();
            assertEquals(6, stream.sum());
        }

        @Test
        void stream_aritiesFourToNine_sumsComponents() {
            ShortTuple4 tuple4 = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4);
            assertEquals(10, tuple4.stream().sum());

            ShortTuple9 tuple9 = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8, (short) 9);
            assertEquals(45, tuple9.stream().sum());
        }
    }

    @Nested
    class AcceptTests {

        @Test
        void accept_pair_passesFactorsToConsumer() {
            ShortTuple2 tuple = ShortTuple.of((short) 3, (short) 5);
            AtomicInteger result = new AtomicInteger(0);
            tuple.accept((a, b) -> result.set(a * b));
            assertEquals(15, result.get());
        }

        @Test
        void accept_triple_combinesComponentsInConsumer_atomicResult() {
            ShortTuple3 tuple = ShortTuple.of((short) 2, (short) 3, (short) 5);
            AtomicInteger result = new AtomicInteger(0);
            tuple.accept((a, b, c) -> result.set(a + b + c));
            assertEquals(10, result.get());
        }

        @Test
        void accept_pair_combinesComponentsInConsumer() {
            ShortTuple2 pair = ShortTuple.of((short) 3, (short) 4);
            AtomicInteger sum = new AtomicInteger(0);
            pair.accept((a, b) -> sum.set(a + b));
            assertEquals(7, sum.get());
        }

        @Test
        void accept2_exception() throws Exception {
            ShortTuple2 pair = ShortTuple.of((short) 3, (short) 4);
            assertThrows(IllegalArgumentException.class, () -> pair.accept((a, b) -> {
                throw new IllegalArgumentException("test");
            }));
        }

        @Test
        void accept_triple_combinesComponentsInConsumer() {
            ShortTuple3 triple = ShortTuple.of((short) 3, (short) 4, (short) 5);
            AtomicInteger sum = new AtomicInteger(0);
            triple.accept((a, b, c) -> sum.set(a + b + c));
            assertEquals(12, sum.get());
        }

        @Test
        void accept_triple_passesTupleToConsumer() {
            ShortTuple3 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3);
            List<Short> result = new ArrayList<>();
            tuple.accept(t -> {
                result.add(t._1);
                result.add(t._2);
                result.add(t._3);
            });
            assertEquals(3, result.size());
            assertEquals((short) 1, result.get(0));
            assertEquals((short) 2, result.get(1));
            assertEquals((short) 3, result.get(2));
        }

        @Test
        void accept_pair_writesSumToArray() throws Exception {
            ShortTuple2 tuple = ShortTuple.of((short) 3, (short) 4);
            final int[] result = new int[1];
            tuple.accept((a, b) -> result[0] = a + b);
            assertEquals(7, result[0]);
        }

        @Test
        void accept_pair_invokesConsumerOnce() {
            ShortTuple.ShortTuple2 tuple = ShortTuple.of((short) 1, (short) 2);
            List<Integer> count = new ArrayList<>();
            tuple.accept((a, b) -> count.add(1));
            assertEquals(1, count.size());
        }

        @Test
        void accept_triple_writesSumToArray() throws Exception {
            ShortTuple3 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3);
            final int[] result = new int[1];
            tuple.accept((a, b, c) -> result[0] = a + b + c);
            assertEquals(6, result[0]);
        }

        @Test
        void accept_triple_invokesConsumerOnce() {
            ShortTuple.ShortTuple3 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3);
            List<Integer> count = new ArrayList<>();
            tuple.accept((a, b, c) -> count.add(1));
            assertEquals(1, count.size());
        }

        @Test
        void accept_pair_passesComponentsInOrder() {
            ShortTuple2 tuple = ShortTuple.of((short) 3, (short) 4);
            List<Short> result = new ArrayList<>();
            tuple.accept((a, b) -> {
                result.add(a);
                result.add(b);
            });
            assertEquals(2, result.size());
            assertEquals(Short.valueOf((short) 3), result.get(0));
            assertEquals(Short.valueOf((short) 4), result.get(1));
        }

        @Test
        void accept_triple_passesComponentsInOrder() {
            ShortTuple3 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3);
            List<Short> result = new ArrayList<>();
            tuple.accept((a, b, c) -> {
                result.add(a);
                result.add(b);
                result.add(c);
            });
            assertEquals(3, result.size());
            assertEquals(Short.valueOf((short) 1), result.get(0));
            assertEquals(Short.valueOf((short) 2), result.get(1));
            assertEquals(Short.valueOf((short) 3), result.get(2));
        }
    }

    @Nested
    class MapTests {

        @Test
        void map_pair_computesProduct() throws Exception {
            ShortTuple2 tuple = ShortTuple.of((short) 3, (short) 4);
            Integer result = tuple.map((a, b) -> a * b);
            assertEquals(12, result.intValue());
        }

        @Test
        void map_pair_returnsConstantFromMapper() {
            ShortTuple.ShortTuple2 tuple = ShortTuple.of((short) 1, (short) 2);
            String result = tuple.map((a, b) -> "test");
            assertEquals("test", result);
        }

        @Test
        void map_triple_computesProduct() throws Exception {
            ShortTuple3 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3);
            Integer result = tuple.map((a, b, c) -> a * b * c);
            assertEquals(6, result.intValue());
        }

        @Test
        void map_triple_returnsConstantFromMapper() {
            ShortTuple.ShortTuple3 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3);
            String result = tuple.map((a, b, c) -> "test");
            assertEquals("test", result);
        }

        @Test
        void map_pair_computesProduct_threeTimesFive() {
            ShortTuple2 tuple = ShortTuple.of((short) 3, (short) 5);
            int result = tuple.map((a, b) -> a * b);
            assertEquals(15, result);
        }

        @Test
        void map_triple_computesProduct_primeFactors() {
            ShortTuple3 tuple = ShortTuple.of((short) 2, (short) 3, (short) 5);
            int result = tuple.map((a, b, c) -> a * b * c);
            assertEquals(30, result);
        }

        @Test
        void map_pair_computesRemainder() {
            ShortTuple2 pair = ShortTuple.of((short) 10, (short) 3);
            int remainder = pair.map((a, b) -> a % b);
            assertEquals(1, remainder);
        }

        @Test
        void map2_exception() {
            ShortTuple2 pair = ShortTuple.of((short) 3, (short) 4);
            assertThrows(IllegalArgumentException.class, () -> pair.map((a, b) -> {
                throw new IllegalArgumentException("test");
            }));
        }

        @Test
        void map_triple_computesProduct_startsWithTwo() {
            ShortTuple3 triple = ShortTuple.of((short) 2, (short) 3, (short) 4);
            int volume = triple.map((l, w, h) -> l * w * h);
            assertEquals(24, volume);
        }

        @Test
        void map_triple_sumsFieldsUsingTupleMapper() {
            ShortTuple3 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3);
            int result = tuple.map(t -> t._1 + t._2 + t._3);
            assertEquals(6, result);
        }

        @Test
        void map_pair_computesProduct_startsWithThree() {
            ShortTuple2 tuple = ShortTuple.of((short) 3, (short) 4);
            int result = tuple.map((a, b) -> a * b);
            assertEquals(12, result);
        }

        @Test
        void map_triple_computesProduct_productOfFirstThreeIntegers() {
            ShortTuple3 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3);
            int result = tuple.map((a, b, c) -> a * b * c);
            assertEquals(6, result);
        }
    }

    @Nested
    class FilterTests {

        @Test
        void filter_pair_keepsOnlyMatchingValues() {
            ShortTuple.ShortTuple2 tuple = ShortTuple.of((short) 1, (short) 2);
            assertTrue(tuple.filter((a, b) -> true).isPresent());
            assertFalse(tuple.filter((a, b) -> false).isPresent());
        }

        @Test
        void filter_pair_nonMatchReturnsEmpty() throws Exception {
            ShortTuple2 tuple = ShortTuple.of((short) 1, (short) 1);
            Optional<ShortTuple2> result = tuple.filter((a, b) -> a + b > 5);
            assertFalse(result.isPresent());
        }

        @Test
        void filter_pair_matchReturnsPresentValue() throws Exception {
            ShortTuple2 tuple = ShortTuple.of((short) 3, (short) 4);
            Optional<ShortTuple2> result = tuple.filter((a, b) -> a + b > 5);
            assertTrue(result.isPresent());
            assertEquals(tuple, result.get());
        }

        @Test
        void filter_triple_sumAboveFive_returnsPresentValue() throws Exception {
            ShortTuple3 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3);
            Optional<ShortTuple3> result = tuple.filter((a, b, c) -> a + b + c > 5);
            assertTrue(result.isPresent());
        }

        @Test
        void filter_triple_keepsOnlyMatchingValues() {
            ShortTuple.ShortTuple3 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3);
            assertTrue(tuple.filter((a, b, c) -> true).isPresent());
            assertFalse(tuple.filter((a, b, c) -> false).isPresent());
        }

        @Test
        void filter_pair_matchReturnsPresentValue_ascendingOrder() {
            ShortTuple2 tuple = ShortTuple.of((short) 3, (short) 5);
            Optional<ShortTuple2> result = tuple.filter((a, b) -> a < b);
            assertTrue(result.isPresent());
            assertEquals(tuple, result.get());
        }

        @Test
        void filter_pair_nonMatchReturnsEmpty_descendingOrder() {
            ShortTuple2 tuple = ShortTuple.of((short) 3, (short) 5);
            Optional<ShortTuple2> result = tuple.filter((a, b) -> a > b);
            assertFalse(result.isPresent());
        }

        @Test
        void filter_triple_matchReturnsPresentValue_startsWithTwo() {
            ShortTuple3 tuple = ShortTuple.of((short) 2, (short) 3, (short) 5);
            Optional<ShortTuple3> result = tuple.filter((a, b, c) -> a < b && b < c);
            assertTrue(result.isPresent());
        }

        @Test
        void filter_triple_nonMatchReturnsEmpty_startsWithTwo() {
            ShortTuple3 tuple = ShortTuple.of((short) 2, (short) 3, (short) 5);
            Optional<ShortTuple3> result = tuple.filter((a, b, c) -> a > b);
            assertFalse(result.isPresent());
        }

        @Test
        void filter2_exception() {
            ShortTuple2 pair = ShortTuple.of((short) 3, (short) 4);
            assertThrows(IllegalArgumentException.class, () -> pair.filter((a, b) -> {
                throw new IllegalArgumentException("test");
            }));
        }

        @Test
        void filter_pair_nonMatchReturnsEmpty_ascendingOrder() {
            ShortTuple2 pair = ShortTuple.of((short) 20, (short) 10);
            Optional<ShortTuple2> result = pair.filter((a, b) -> a < b);
            assertFalse(result.isPresent());
        }

        @Test
        void filter_pair_matchReturnsPresentValue_multiplesOfTen() {
            ShortTuple2 pair = ShortTuple.of((short) 10, (short) 20);
            Optional<ShortTuple2> result = pair.filter((a, b) -> a < b);
            assertTrue(result.isPresent());
            assertEquals(pair, result.get());
        }

        @Test
        void filter_triple_nonMatchReturnsEmpty() {
            ShortTuple3 triple = ShortTuple.of((short) 3, (short) 2, (short) 1);
            Optional<ShortTuple3> result = triple.filter((a, b, c) -> a < b && b < c);
            assertFalse(result.isPresent());
        }

        @Test
        void filter_triple_matchReturnsPresentValue() {
            ShortTuple3 triple = ShortTuple.of((short) 1, (short) 2, (short) 3);
            Optional<ShortTuple3> result = triple.filter((a, b, c) -> a < b && b < c);
            assertTrue(result.isPresent());
            assertEquals(triple, result.get());
        }

        @Test
        void filter_triple_matchReturnsPresentValue_tupleCallback() {
            ShortTuple3 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3);
            var result = tuple.filter(t -> t._1 == (short) 1);
            assertTrue(result.isPresent());
            assertEquals(tuple, result.get());
        }

        @Test
        void filter_triple_nonMatchReturnsEmpty_tupleCallback() {
            ShortTuple3 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3);
            var result = tuple.filter(t -> t._1 == (short) 99);
            assertFalse(result.isPresent());
        }

        @Test
        void filter_pair_nonMatchReturnsEmpty_sumAboveTen() {
            ShortTuple2 tuple = ShortTuple.of((short) 3, (short) 4);
            var result = tuple.filter((a, b) -> a + b > 10);
            assertFalse(result.isPresent());
        }

        @Test
        void filter_pair_matchReturnsPresentValue_sumAboveFive() {
            ShortTuple2 tuple = ShortTuple.of((short) 3, (short) 4);
            var result = tuple.filter((a, b) -> a + b > 5);
            assertTrue(result.isPresent());
            assertEquals(tuple, result.get());
        }

        @Test
        void filter_triple_nonMatchReturnsEmpty_sumAboveTen() {
            ShortTuple3 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3);
            var result = tuple.filter((a, b, c) -> a + b + c > 10);
            assertFalse(result.isPresent());
        }

        @Test
        void filter_triple_matchReturnsPresentValue_sumAboveFive() {
            ShortTuple3 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3);
            var result = tuple.filter((a, b, c) -> a + b + c > 5);
            assertTrue(result.isPresent());
            assertEquals(tuple, result.get());
        }
    }

    @Nested
    class ToOptionalTests {

        @Test
        void toOptional_wrapsValue() {
            ShortTuple3 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3);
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
            short[] values = sampleValues(arity);
            ShortTuple<?> first = createWithOf(values);
            ShortTuple<?> second = createWithOf(values);

            assertEquals(first.hashCode(), second.hashCode());
        }

        @Test
        void hashCode_singleton_equalValuesHaveEqualHashes() {
            ShortTuple1 tuple1 = ShortTuple.of((short) 5);
            ShortTuple1 tuple2 = ShortTuple.of((short) 5);
            assertEquals(tuple1.hashCode(), tuple2.hashCode());
        }

        @Test
        void hashCode_consistency() {
            ShortTuple3 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3);
            int hash1 = tuple.hashCode();
            int hash2 = tuple.hashCode();
            assertEquals(hash1, hash2);
        }

        @Test
        void hashCode_matchesValueContract() {
            ShortTuple.ShortTuple3 tuple1 = ShortTuple.of((short) 5, (short) 10, (short) 15);
            ShortTuple.ShortTuple3 tuple2 = ShortTuple.of((short) 5, (short) 10, (short) 15);
            ShortTuple.ShortTuple3 tuple3 = ShortTuple.of((short) 5, (short) 10, (short) 16);

            assertEquals(tuple1.hashCode(), tuple2.hashCode());
            assertNotEquals(tuple1.hashCode(), tuple3.hashCode());

            // Test specific hashcodes (seed 1, matching java.util.Arrays.hashCode)
            ShortTuple.ShortTuple1 single = ShortTuple.of((short) 5);
            assertEquals(31 + 5, single.hashCode());

            ShortTuple.ShortTuple2 pair = ShortTuple.of((short) 5, (short) 10);
            assertEquals(31 * (31 + 5) + 10, pair.hashCode());
        }

        @Test
        void hashCode_singleton_distinguishesDifferentInputs() {
            ShortTuple1 tuple1 = ShortTuple.of((short) 1);
            ShortTuple1 tuple2 = ShortTuple.of((short) 2);
            assertNotEquals(tuple1.hashCode(), tuple2.hashCode());
        }
    }

    @Nested
    class EqualsTests {

        @ParameterizedTest(name = "arity {0}: equality value contract")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void equals_allArities_obeysValueContract(int arity) {
            short[] values = new short[arity];
            for (int i = 0; i < arity; i++) {
                values[i] = (short) (i + 1);
            }
            ShortTuple<?> tuple = ShortTuple.from(values);
            // A separately constructed empty value verifies equality independently of the factory singleton.
            ShortTuple<?> equal = arity == 0 ? new ShortTuple.ShortTuple0() : ShortTuple.from(values.clone());
            assertNotSame(tuple, equal);
            assertTrue(tuple.equals(tuple));
            assertTrue(tuple.equals(equal));
            assertTrue(equal.equals(tuple));
            ShortTuple<?> third = arity == 0 ? new ShortTuple.ShortTuple0() : ShortTuple.from(values.clone());
            assertNotSame(equal, third);
            assertTrue(equal.equals(third));
            assertTrue(tuple.equals(third), "equality must be transitive");
            assertEquals(tuple.hashCode(), equal.hashCode());
            assertFalse(tuple.equals(null));
            assertFalse(tuple.equals(new Object()));

            for (int i = 0; i < arity; i++) {
                short[] changed = values.clone();
                changed[i] = (short) 100;
                ShortTuple<?> different = ShortTuple.from(changed);
                assertFalse(tuple.equals(different), "component " + i);
                assertFalse(different.equals(tuple), "component " + i);
            }

            for (int otherArity = 0; otherArity <= 9; otherArity++) {
                if (otherArity != arity) {
                    ShortTuple<?> differentArity = ShortTuple.from(java.util.Arrays.copyOf(values, otherArity));
                    assertFalse(tuple.equals(differentArity), "different arity " + otherArity);
                    assertFalse(differentArity.equals(tuple), "reverse comparison with arity " + otherArity);
                }
            }
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("equalityCases")
        void equals_inputCases_comparesValuesAndTypes(String scenario, ShortTuple<?> tuple, Object other, boolean expected) {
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
            short[] base = { 10, 20, 30, 40, 50, 60, 70, 80, 90 };
            ShortTuple.ShortTuple9 t = ShortTuple.of(base[0], base[1], base[2], base[3], base[4], base[5], base[6], base[7], base[8]);
            for (int i = 0; i < 9; i++) {
                short[] diff = base.clone();
                diff[i] = (short) (diff[i] + 1);
                ShortTuple.ShortTuple9 other = ShortTuple.of(diff[0], diff[1], diff[2], diff[3], diff[4], diff[5], diff[6], diff[7], diff[8]);
                assertNotEquals(t, other, "field _" + (i + 1) + " should affect equals");
                assertNotEquals(t.hashCode(), other.hashCode(), "field _" + (i + 1) + " should affect hashCode");
            }
        }

        private static java.util.stream.Stream<Arguments> equalityCases() {
            return java.util.stream.Stream.of(Arguments.of("from(null) versus from(new short[0])", ShortTuple.from(null), ShortTuple.from(new short[0]), true),
                    Arguments.of("of((short)1) versus null", ShortTuple.of((short) 1), null, false),
                    Arguments.of("of((short)1) versus of((short)1)", ShortTuple.of((short) 1), ShortTuple.of((short) 1), true),
                    Arguments.of("of((short)1) versus of((short)2)", ShortTuple.of((short) 1), ShortTuple.of((short) 2), false),
                    Arguments.of("of((short)1) versus of((short)99)", ShortTuple.of((short) 1), ShortTuple.of((short) 99), false),
                    Arguments.of("of((short)5) versus \"not a tuple\"", ShortTuple.of((short) 5), "not a tuple", false),
                    Arguments.of("of((short)5) versus \"string\"", ShortTuple.of((short) 5), "string", false),
                    Arguments.of("of((short)5) versus null", ShortTuple.of((short) 5), null, false),
                    Arguments.of("of((short)5) versus of((short)10)", ShortTuple.of((short) 5), ShortTuple.of((short) 10), false),
                    Arguments.of("of((short)5) versus of((short)5)", ShortTuple.of((short) 5), ShortTuple.of((short) 5), true),
                    Arguments.of("of((short)1, (short)2) versus of((short)1, (short)2, (short)3)", ShortTuple.of((short) 1, (short) 2),
                            ShortTuple.of((short) 1, (short) 2, (short) 3), false),
                    Arguments.of("of((short)1, (short)2) versus of((short)1, (short)2)", ShortTuple.of((short) 1, (short) 2),
                            ShortTuple.of((short) 1, (short) 2), true),
                    Arguments.of("of((short)1, (short)2) versus of((short)1, (short)3)", ShortTuple.of((short) 1, (short) 2),
                            ShortTuple.of((short) 1, (short) 3), false),
                    Arguments.of("of((short)5, (short)10) versus of((short)5, (short)10)", ShortTuple.of((short) 5, (short) 10),
                            ShortTuple.of((short) 5, (short) 10), true),
                    Arguments.of("of((short)5, (short)10) versus of((short)5, (short)11)", ShortTuple.of((short) 5, (short) 10),
                            ShortTuple.of((short) 5, (short) 11), false),
                    Arguments.of(
                            "of((short)1, (short)2, (short)3) versus \"not a tuple\"", ShortTuple.of((short) 1, (short) 2, (short) 3), "not a tuple", false),
                    Arguments.of("of((short)1, (short)2, (short)3) versus null", ShortTuple.of((short) 1, (short) 2, (short) 3), null, false),
                    Arguments.of("of((short)1, (short)2, (short)3) versus of((short)1, (short)2, (short)3)", ShortTuple.of((short) 1, (short) 2, (short) 3),
                            ShortTuple.of((short) 1, (short) 2, (short) 3), true),
                    Arguments.of("of((short)1, (short)2, (short)3) versus of((short)1, (short)2, (short)4)", ShortTuple.of((short) 1, (short) 2, (short) 3),
                            ShortTuple.of((short) 1, (short) 2, (short) 4), false),
                    Arguments.of("of((short)5, (short)10, (short)15) versus \"not a tuple\"", ShortTuple.of((short) 5, (short) 10, (short) 15), "not a tuple",
                            false),
                    Arguments.of("of((short)5, (short)10, (short)15) versus null", ShortTuple.of((short) 5, (short) 10, (short) 15), null, false),
                    Arguments.of("of((short)5, (short)10, (short)15) versus of((short)5, (short)10, (short)15)",
                            ShortTuple.of((short) 5, (short) 10, (short) 15), ShortTuple.of((short) 5, (short) 10, (short) 15), true),
                    Arguments.of("of((short)5, (short)10, (short)15) versus of((short)5, (short)10, (short)16)",
                            ShortTuple.of((short) 5, (short) 10, (short) 15), ShortTuple.of((short) 5, (short) 10, (short) 16), false),
                    Arguments.of("of((short)5, (short)10, (short)15) versus of((short)5, (short)10)", ShortTuple.of((short) 5, (short) 10, (short) 15),
                            ShortTuple.of((short) 5, (short) 10), false),
                    Arguments.of("of((short)1, (short)2, (short)3, (short)4) versus \"not a tuple\"", ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4),
                            "not a tuple", false),
                    Arguments.of("of((short)1, (short)2, (short)3, (short)4) versus \"tuple4\"", ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4),
                            "tuple4", false),
                    Arguments.of("of((short)1, (short)2, (short)3, (short)4) versus of((short)1, (short)2, (short)3, (short)4)",
                            ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4), ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4), true),
                    Arguments.of("of((short)1, (short)2, (short)3, (short)4) versus of((short)1, (short)2, (short)3, (short)9)",
                            ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4), ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 9), false),
                    Arguments.of("of((short)1, (short)2, (short)3, (short)4, (short)5) versus \"not a tuple\"",
                            ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5), "not a tuple", false),
                    Arguments.of("of((short)1, (short)2, (short)3, (short)4, (short)5) versus \"tuple5\"",
                            ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5), "tuple5", false),
                    Arguments.of("of((short)1, (short)2, (short)3, (short)4, (short)5) versus of((short)1, (short)2, (short)3, (short)4, (short)5)",
                            ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5),
                            ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5), true),
                    Arguments.of("of((short)1, (short)2, (short)3, (short)4, (short)5) versus of((short)1, (short)2, (short)3, (short)4, (short)9)",
                            ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5),
                            ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 9), false),
                    Arguments.of("of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6) versus \"not a tuple\"",
                            ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6), "not a tuple", false),
                    Arguments.of("of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6) versus \"tuple6\"",
                            ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6), "tuple6", false),
                    Arguments.of(
                            "of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6) versus of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6)",
                            ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6),
                            ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6), true),
                    Arguments.of(
                            "of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6) versus of((short)1, (short)2, (short)3, (short)4, (short)5, (short)9)",
                            ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6),
                            ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 9), false),
                    Arguments.of("of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7) versus \"not a tuple\"",
                            ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7), "not a tuple", false),
                    Arguments.of("of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7) versus \"tuple7\"",
                            ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7), "tuple7", false),
                    Arguments.of(
                            "of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7) versus of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7)",
                            ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7),
                            ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7), true),
                    Arguments.of(
                            "of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7) versus of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)9)",
                            ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7),
                            ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 9), false),
                    Arguments.of("of((short)5, (short)10, (short)15, (short)20, (short)25, (short)30, (short)35) versus \"tuple\"",
                            ShortTuple.of((short) 5, (short) 10, (short) 15, (short) 20, (short) 25, (short) 30, (short) 35), "tuple", false),
                    Arguments.of(
                            "of((short)5, (short)10, (short)15, (short)20, (short)25, (short)30, (short)35) versus of((short)5, (short)10, (short)15, (short)20, (short)25, (short)30, (short)35)",
                            ShortTuple.of((short) 5, (short) 10, (short) 15, (short) 20, (short) 25, (short) 30, (short) 35),
                            ShortTuple.of((short) 5, (short) 10, (short) 15, (short) 20, (short) 25, (short) 30, (short) 35), true),
                    Arguments.of(
                            "of((short)5, (short)10, (short)15, (short)20, (short)25, (short)30, (short)35) versus of((short)5, (short)10, (short)15, (short)20, (short)25, (short)30, (short)36)",
                            ShortTuple.of((short) 5, (short) 10, (short) 15, (short) 20, (short) 25, (short) 30, (short) 35),
                            ShortTuple.of((short) 5, (short) 10, (short) 15, (short) 20, (short) 25, (short) 30, (short) 36), false),
                    Arguments.of("of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7, (short)8) versus \"not a tuple\"",
                            ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8), "not a tuple", false),
                    Arguments.of("of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7, (short)8) versus \"tuple8\"",
                            ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8), "tuple8", false),
                    Arguments.of(
                            "of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7, (short)8) versus of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7, (short)8)",
                            ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8),
                            ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8), true),
                    Arguments.of(
                            "of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7, (short)8) versus of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7, (short)9)",
                            ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8),
                            ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 9), false),
                    Arguments.of("of((short)5, (short)10, (short)15, (short)20, (short)25, (short)30, (short)35, (short)40) versus \"tuple\"",
                            ShortTuple.of((short) 5, (short) 10, (short) 15, (short) 20, (short) 25, (short) 30, (short) 35, (short) 40), "tuple", false),
                    Arguments.of(
                            "of((short)5, (short)10, (short)15, (short)20, (short)25, (short)30, (short)35, (short)40) versus of((short)5, (short)10, (short)15, (short)20, (short)25, (short)30, (short)35, (short)40)",
                            ShortTuple.of((short) 5, (short) 10, (short) 15, (short) 20, (short) 25, (short) 30, (short) 35, (short) 40),
                            ShortTuple.of((short) 5, (short) 10, (short) 15, (short) 20, (short) 25, (short) 30, (short) 35, (short) 40), true),
                    Arguments.of(
                            "of((short)5, (short)10, (short)15, (short)20, (short)25, (short)30, (short)35, (short)40) versus of((short)5, (short)10, (short)15, (short)20, (short)25, (short)30, (short)35, (short)41)",
                            ShortTuple.of((short) 5, (short) 10, (short) 15, (short) 20, (short) 25, (short) 30, (short) 35, (short) 40),
                            ShortTuple.of((short) 5, (short) 10, (short) 15, (short) 20, (short) 25, (short) 30, (short) 35, (short) 41), false),
                    Arguments.of("of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7, (short)8, (short)9) versus \"not a tuple\"",
                            ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8, (short) 9), "not a tuple",
                            false),
                    Arguments.of("of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7, (short)8, (short)9) versus \"tuple9\"",
                            ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8, (short) 9), "tuple9", false),
                    Arguments.of(
                            "of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7, (short)8, (short)9) versus of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7, (short)8, (short)0)",
                            ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8, (short) 9),
                            ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8, (short) 0), false),
                    Arguments.of(
                            "of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7, (short)8, (short)9) versus of((short)1, (short)2, (short)3, (short)4, (short)5, (short)6, (short)7, (short)8, (short)9)",
                            ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8, (short) 9),
                            ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8, (short) 9), true),
                    Arguments.of("of((short)5, (short)10, (short)15, (short)20, (short)25, (short)30, (short)35, (short)40, (short)45) versus \"tuple\"",
                            ShortTuple.of((short) 5, (short) 10, (short) 15, (short) 20, (short) 25, (short) 30, (short) 35, (short) 40, (short) 45), "tuple",
                            false),
                    Arguments.of(
                            "of((short)5, (short)10, (short)15, (short)20, (short)25, (short)30, (short)35, (short)40, (short)45) versus of((short)5, (short)10, (short)15, (short)20, (short)25, (short)30, (short)35, (short)40, (short)45)",
                            ShortTuple.of((short) 5, (short) 10, (short) 15, (short) 20, (short) 25, (short) 30, (short) 35, (short) 40, (short) 45),
                            ShortTuple.of((short) 5, (short) 10, (short) 15, (short) 20, (short) 25, (short) 30, (short) 35, (short) 40, (short) 45), true),
                    Arguments.of(
                            "of((short)5, (short)10, (short)15, (short)20, (short)25, (short)30, (short)35, (short)40, (short)45) versus of((short)5, (short)10, (short)15, (short)20, (short)25, (short)30, (short)35, (short)40, (short)46)",
                            ShortTuple.of((short) 5, (short) 10, (short) 15, (short) 20, (short) 25, (short) 30, (short) 35, (short) 40, (short) 45),
                            ShortTuple.of((short) 5, (short) 10, (short) 15, (short) 20, (short) 25, (short) 30, (short) 35, (short) 40, (short) 46), false));
        }
    }

    @Nested
    class ToStringTests {

        @ParameterizedTest(name = "formats {0} as {1}")
        @MethodSource("formattedValues")
        void toString_formatsComponentsInOrder(short[] values, String expected) {
            assertEquals(expected, createWithOf(values).toString());
        }

        private static java.util.stream.Stream<Arguments> formattedValues() {
            return java.util.stream.Stream.of(Arguments.of(new short[] { 1 }, "(1)"), Arguments.of(new short[] { 5 }, "(5)"),
                    Arguments.of(new short[] { 1, 2 }, "(1, 2)"), Arguments.of(new short[] { 1, 2, 3 }, "(1, 2, 3)"),
                    Arguments.of(new short[] { 1, 2, 3, 4 }, "(1, 2, 3, 4)"), Arguments.of(new short[] { 1, 2, 3, 4, 5 }, "(1, 2, 3, 4, 5)"),
                    Arguments.of(new short[] { 1, 2, 3, 4, 5, 6 }, "(1, 2, 3, 4, 5, 6)"),
                    Arguments.of(new short[] { 1, 2, 3, 4, 5, 6, 7 }, "(1, 2, 3, 4, 5, 6, 7)"),
                    Arguments.of(new short[] { 1, 2, 3, 4, 5, 6, 7, 8 }, "(1, 2, 3, 4, 5, 6, 7, 8)"),
                    Arguments.of(new short[] { 1, 2, 3, 4, 5, 6, 7, 8, 9 }, "(1, 2, 3, 4, 5, 6, 7, 8, 9)"));
        }

        @Test
        void toString_formatsValue() {
            var empty = assertInstanceOf(ShortTuple.ShortTuple0.class, ShortTuple.from(new short[0]));
            assertEquals("()", empty.toString());

            ShortTuple.ShortTuple1 single = ShortTuple.of((short) 5);
            assertEquals("(5)", single.toString());

            ShortTuple.ShortTuple2 pair = ShortTuple.of((short) 5, (short) 10);
            assertEquals("(5, 10)", pair.toString());

            ShortTuple.ShortTuple3 triple = ShortTuple.of((short) 5, (short) 10, (short) 15);
            assertEquals("(5, 10, 15)", triple.toString());
        }

        @Test
        void toString_parenthesizesSingletonPairAndTriple() {
            assertEquals("(42)", ShortTuple.of((short) 42).toString());
            assertEquals("(10, 20)", ShortTuple.of((short) 10, (short) 20).toString());
            assertEquals("(1, 2, 3)", ShortTuple.of((short) 1, (short) 2, (short) 3).toString());
            assertEquals("()", ShortTuple.from(null).toString());
        }

        @Test
        void toString_concreteEmptyTuple_formatsParenthesizedComponents() {
            var tuple = assertInstanceOf(ShortTuple0.class, ShortTuple.from(new short[0]));
            assertEquals("()", tuple.toString());
        }

        @Test
        void toString_singleton_includesComponentText() {
            ShortTuple1 tuple = ShortTuple.of((short) 1);
            String str = tuple.toString();
            assertTrue(str.contains("1"));
        }

        @Test
        void toString_triple_includesComponentText() {
            ShortTuple3 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3);
            String str = tuple.toString();
            assertTrue(str.contains("1"));
            assertTrue(str.contains("2"));
            assertTrue(str.contains("3"));
        }

        @Test
        void toString_nullArray_formatsParenthesizedComponents() {
            ShortTuple<?> tuple = ShortTuple.from(null);
            assertEquals("()", tuple.toString());
        }
    }

    @Nested
    class ContractTests {

        @ParameterizedTest(name = "signed values {0}")
        @MethodSource("signedValues")
        void signedValues_preserveMinimumMaximumAndTotal(short[] values, short min, short max, int total) {
            ShortTuple<?> tuple = createWithOf(values);

            assertEquals(min, tuple.min());
            assertEquals(max, tuple.max());
            assertEquals(total, tuple.sum());
        }

        private static java.util.stream.Stream<Arguments> signedValues() {
            return java.util.stream.Stream.of(Arguments.of(new short[] { -100, 0, 100 }, (short) -100, (short) 100, 0),
                    Arguments.of(new short[] { -1, -2, -3 }, (short) -3, (short) -1, -6),
                    Arguments.of(new short[] { -5, -10, -1 }, (short) -10, (short) -1, -16), Arguments.of(new short[] { 0, 1, 2 }, (short) 0, (short) 2, 3),
                    Arguments.of(new short[] { 0, 0, 0 }, (short) 0, (short) 0, 0));
        }

        @Test
        void arity4_statisticalOperations() {
            ShortTuple4 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4);
            assertEquals((short) 1, tuple.min());
            assertEquals((short) 4, tuple.max());
            assertEquals(10, tuple.sum());
            assertEquals(2.5, tuple.average().getAsDouble(), 0.0001);
        }

        @Test
        void triple_minimumMaximumAndAverage() {
            // short min = triple.min();         // 1
            // short max = triple.max();         // 3
            // triple.average();    // OptionalDouble.of(2.0)
            ShortTuple.ShortTuple3 triple = ShortTuple.of((short) 1, (short) 2, (short) 3);
            assertEquals((short) 1, triple.min());
            assertEquals((short) 3, triple.max());
            assertEquals(2.0, triple.average().getAsDouble(), 0.001);
        }

        @ParameterizedTest(name = "arity {0}: default exports are detached")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void defaultConstructors_exportDefaultValuesInIndependentArrays(int arity) {
            ShortTuple<?> tuple = switch (arity) {
                case 1 -> new ShortTuple.ShortTuple1();
                case 2 -> new ShortTuple.ShortTuple2();
                case 3 -> new ShortTuple.ShortTuple3();
                case 4 -> new ShortTuple.ShortTuple4();
                case 5 -> new ShortTuple.ShortTuple5();
                case 6 -> new ShortTuple.ShortTuple6();
                case 7 -> new ShortTuple.ShortTuple7();
                case 8 -> new ShortTuple.ShortTuple8();
                case 9 -> new ShortTuple.ShortTuple9();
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
        void emptyTuple_operations_obeyEmptyValueContract() {
            ShortTuple<?> empty = ShortTuple.from((short[]) null);
            assertEquals(ShortTuple.from(new short[0]), empty);
            assertFalse(empty.equals("short"));
            assertEquals("()", empty.toString());
            assertEquals(1, empty.hashCode());
        }

        @Test
        void inheritedAggregateEmptyBehavior() {
            final var tuple = assertInstanceOf(ShortTuple.ShortTuple0.class, ShortTuple.from(new short[0]));

            assertThrows(NoSuchElementException.class, tuple::min);
            assertThrows(NoSuchElementException.class, tuple::max);
            assertThrows(NoSuchElementException.class, tuple::median);
            assertTrue(tuple.average().isEmpty());
            assertEquals(0, tuple.sum());
        }

        @Test
        void inheritedOperations_preserveTupleValues() throws Exception {
            final ShortTuple.ShortTuple4 tuple = ShortTuple.of((short) 9, (short) 2, (short) 5, (short) 1);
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

        @Test
        void largeValues_preserveBounds() {
            ShortTuple2 tuple = ShortTuple.of(Short.MAX_VALUE, (short) (Short.MAX_VALUE / 2));
            assertEquals((short) (Short.MAX_VALUE / 2), tuple.min());
            assertEquals(Short.MAX_VALUE, tuple.max());
        }

        @Test
        void singleton_preservesValueAcrossOperations() {
            ShortTuple.ShortTuple1 tuple = ShortTuple.of((short) 5);

            // Test min/max/median/sum/average
            assertEquals(5, tuple.min());
            assertEquals(5, tuple.max());
            assertEquals(5, tuple.lowerMedian());
            assertEquals(5, tuple.sum());
            assertEquals(5.0, tuple.average().getAsDouble());
        }

        @Test
        void pair_preservesValuesAcrossOperations() {
            ShortTuple.ShortTuple2 tuple = ShortTuple.of((short) 5, (short) 10);

            // Test accept
            int[] sum = { 0 };
            tuple.accept((a, b) -> sum[0] = a + b);
            assertEquals(15, sum[0]);

            // Test map
            int result = tuple.map((a, b) -> a + b);
            assertEquals(15, result);

            // Test filter
            assertTrue(tuple.filter((a, b) -> a < b).isPresent());
            assertFalse(tuple.filter((a, b) -> a > b).isPresent());
        }

        @Test
        void triple_preservesValuesAcrossOperations() {
            ShortTuple.ShortTuple3 tuple = ShortTuple.of((short) 5, (short) 10, (short) 15);

            // Test accept
            int[] sum = { 0 };
            tuple.accept((a, b, c) -> sum[0] = a + b + c);
            assertEquals(30, sum[0]);

            // Test map
            int result = tuple.map((a, b, c) -> a + b + c);
            assertEquals(30, result);

            // Test filter
            assertTrue(tuple.filter((a, b, c) -> a < b && b < c).isPresent());
            assertFalse(tuple.filter((a, b, c) -> a > b).isPresent());
        }

        @Test
        void tuple4_preservesValuesAcrossOperations() {
            ShortTuple4 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4);

            // Test reverse
            ShortTuple4 reversed = tuple.reversed();
            assertEquals((short) 4, reversed._1);
            assertEquals((short) 3, reversed._2);
            assertEquals((short) 2, reversed._3);
            assertEquals((short) 1, reversed._4);

            // Test contains
            assertTrue(tuple.contains((short) 1));
            assertTrue(tuple.contains((short) 4));
            assertFalse(tuple.contains((short) 99));

            // Test toArray
            assertArrayEquals(new short[] { 1, 2, 3, 4 }, tuple.toArray());

            // Test min/max/median/sum/average via base class
            assertEquals((short) 1, tuple.min());
            assertEquals((short) 4, tuple.max());
            assertEquals((short) 2, tuple.lowerMedian());
            assertEquals(10, tuple.sum());
            assertEquals(2.5, tuple.average().getAsDouble(), 0.001);

            // Test hashCode and equals
            ShortTuple4 tuple2 = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4);
            ShortTuple4 tuple3 = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 5);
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
            ShortTuple5 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5);
            assertEquals(5, tuple.arity());
            assertEquals((short) 1, tuple.min());
            assertEquals((short) 5, tuple.max());
            assertEquals((short) 3, tuple.lowerMedian());
            assertEquals(15, tuple.sum());
            assertEquals(3.0, tuple.average().getAsDouble(), 0.001);
            assertTrue(tuple.contains((short) 3));
            assertFalse(tuple.contains((short) 10));
        }

        @Test
        void tuple5_preservesValuesAcrossOperations() {
            ShortTuple5 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5);

            // Test reverse
            ShortTuple5 reversed = tuple.reversed();
            assertEquals((short) 5, reversed._1);
            assertEquals((short) 1, reversed._5);

            // Test contains
            assertTrue(tuple.contains((short) 1));
            assertTrue(tuple.contains((short) 5));
            assertFalse(tuple.contains((short) 99));

            // Test toArray
            assertArrayEquals(new short[] { 1, 2, 3, 4, 5 }, tuple.toArray());

            // Test statistical operations
            assertEquals((short) 1, tuple.min());
            assertEquals((short) 5, tuple.max());
            assertEquals((short) 3, tuple.lowerMedian());
            assertEquals(15, tuple.sum());
            assertEquals(3.0, tuple.average().getAsDouble(), 0.001);

            // Test equals
            ShortTuple5 tuple2 = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5);
            assertEquals(tuple, tuple2);
        }

        @Test
        void tuple6_consecutiveValues_preserveExtremaAndSum() {
            ShortTuple6 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6);
            assertEquals(6, tuple.arity());
            assertEquals((short) 1, tuple.min());
            assertEquals((short) 6, tuple.max());
            assertEquals(21, tuple.sum());
        }

        @Test
        void tuple6_preservesValuesAcrossOperations() {
            ShortTuple6 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6);

            // Test reverse
            ShortTuple6 reversed = tuple.reversed();
            assertEquals((short) 6, reversed._1);
            assertEquals((short) 1, reversed._6);

            // Test contains
            assertTrue(tuple.contains((short) 1));
            assertTrue(tuple.contains((short) 6));
            assertFalse(tuple.contains((short) 99));

            // Test toArray
            assertArrayEquals(new short[] { 1, 2, 3, 4, 5, 6 }, tuple.toArray());

            // Test statistical operations
            assertEquals((short) 1, tuple.min());
            assertEquals((short) 6, tuple.max());
            assertEquals(21, tuple.sum());
            assertEquals(3.5, tuple.average().getAsDouble(), 0.001);
        }

        @Test
        void tuple7_consecutiveValues_preserveLowerMedianAndSum() {
            ShortTuple7 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7);
            assertEquals(7, tuple.arity());
            assertEquals((short) 4, tuple.lowerMedian());
            assertEquals(28, tuple.sum());
        }

        @Test
        void tuple7_preservesValuesAcrossOperations() {
            ShortTuple7 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7);

            // Test reverse
            ShortTuple7 reversed = tuple.reversed();
            assertEquals((short) 7, reversed._1);
            assertEquals((short) 1, reversed._7);

            // Test contains
            assertTrue(tuple.contains((short) 1));
            assertTrue(tuple.contains((short) 7));
            assertFalse(tuple.contains((short) 99));

            // Test toArray
            assertArrayEquals(new short[] { 1, 2, 3, 4, 5, 6, 7 }, tuple.toArray());

            // Test statistical operations
            assertEquals((short) 1, tuple.min());
            assertEquals((short) 7, tuple.max());
            assertEquals(28, tuple.sum());
            assertEquals(4.0, tuple.average().getAsDouble(), 0.001);
        }

        @Test
        void tuple8_consecutiveValues_preserveMaximumAndSum() {
            ShortTuple8 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8);
            assertEquals(8, tuple.arity());
            assertEquals((short) 8, tuple.max());
            assertEquals(36, tuple.sum());
        }

        @Test
        void tuple8_preservesValuesAcrossOperations() {
            ShortTuple8 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8);

            // Test reverse
            ShortTuple8 reversed = tuple.reversed();
            assertEquals((short) 8, reversed._1);
            assertEquals((short) 1, reversed._8);

            // Test contains
            assertTrue(tuple.contains((short) 1));
            assertTrue(tuple.contains((short) 8));
            assertFalse(tuple.contains((short) 99));

            // Test toArray
            assertArrayEquals(new short[] { 1, 2, 3, 4, 5, 6, 7, 8 }, tuple.toArray());

            // Test statistical operations
            assertEquals((short) 1, tuple.min());
            assertEquals((short) 8, tuple.max());
            assertEquals(36, tuple.sum());
            assertEquals(4.5, tuple.average().getAsDouble(), 0.001);
        }

        @Test
        void tuple9_consecutiveValues_preserveLowerMedianSumAndAverage() {
            ShortTuple9 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8, (short) 9);
            assertEquals(9, tuple.arity());
            assertEquals((short) 5, tuple.lowerMedian());
            assertEquals(45, tuple.sum());
            assertEquals(5.0, tuple.average().getAsDouble(), 0.001);
        }

        @Test
        void tuple9_preservesValuesAcrossOperations() {
            ShortTuple9 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7, (short) 8, (short) 9);

            // Test reverse
            ShortTuple9 reversed = tuple.reversed();
            assertEquals((short) 9, reversed._1);
            assertEquals((short) 1, reversed._9);

            // Test contains
            assertTrue(tuple.contains((short) 1));
            assertTrue(tuple.contains((short) 9));
            assertFalse(tuple.contains((short) 99));

            // Test toArray
            assertArrayEquals(new short[] { 1, 2, 3, 4, 5, 6, 7, 8, 9 }, tuple.toArray());

            // Test statistical operations
            assertEquals((short) 1, tuple.min());
            assertEquals((short) 9, tuple.max());
            assertEquals(45, tuple.sum());
            assertEquals(5.0, tuple.average().getAsDouble(), 0.001);
        }

        @Test
        void singleton_preservesMembershipAndStatistics() {
            ShortTuple1 tuple = ShortTuple.of((short) 42);
            assertEquals((short) 42, tuple.min());
            assertEquals((short) 42, tuple.max());
            assertEquals((short) 42, tuple.lowerMedian());
            assertEquals(42, tuple.sum());
            assertEquals(42.0, tuple.average().getAsDouble(), 0.0001);
            assertTrue(tuple.contains((short) 42));
        }

        @Test
        void highArity_aggregatesAndMembership_preserveValues() {
            ShortTuple.ShortTuple4 tuple4 = ShortTuple.of((short) 9, (short) 1, (short) 7, (short) 3);
            assertEquals((short) 1, tuple4.min());
            assertEquals((short) 9, tuple4.max());
            assertEquals((short) 3, tuple4.lowerMedian());
            assertEquals(20, tuple4.sum());
            assertEquals(5.0, tuple4.average().getAsDouble());
            assertTrue(tuple4.contains((short) 3));

            ShortTuple.ShortTuple5 tuple5 = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5);
            assertTrue(tuple5.contains((short) 5));

            ShortTuple.ShortTuple6 tuple6 = ShortTuple.of((short) 9, (short) 1, (short) 7, (short) 3, (short) 5, (short) 11);
            assertEquals((short) 5, tuple6.lowerMedian());
            assertTrue(tuple6.contains((short) 11));

            ShortTuple.ShortTuple7 tuple7 = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7);
            assertTrue(tuple7.contains((short) 7));

            ShortTuple.ShortTuple8 tuple8 = ShortTuple.of((short) 9, (short) 1, (short) 7, (short) 3, (short) 5, (short) 11, (short) 13, (short) 15);
            assertEquals((short) 7, tuple8.lowerMedian());
            assertTrue(tuple8.contains((short) 15));

            ShortTuple.ShortTuple9 tuple9 = ShortTuple.of((short) 9, (short) 1, (short) 7, (short) 3, (short) 5, (short) 11, (short) 13, (short) 15,
                    (short) 17);
            assertEquals((short) 9, tuple9.lowerMedian());
            assertTrue(tuple9.contains((short) 17));
        }

        @Test
        void tuple0_fastPathOverrides_preserveContract() {
            var empty = assertInstanceOf(ShortTuple0.class, ShortTuple.from(new short[0]));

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

            assertThrows(IllegalArgumentException.class, () -> empty.forEach(null));
            int[] invoked = { 0 };
            empty.forEach(v -> invoked[0]++);
            assertEquals(0, invoked[0]);

            assertEquals(0, empty.stream().count());
            assertEquals(1, empty.hashCode());
            assertTrue(empty.equals(empty));
            assertTrue(empty.equals(new ShortTuple0()));
            assertFalse(empty.equals(null));
            assertFalse(empty.equals("()"));
            assertFalse(empty.equals(ShortTuple.of((short) 0)));
        }

        @Test
        void tuple2To9_minMaxSumAverage_matchesReferenceAcrossBoundariesAndPositions() {
            short[] mixedPool = { Short.MIN_VALUE, (short) -10000, (short) -1, (short) 0, (short) 1, (short) 333, (short) 10000, (short) 20000,
                    Short.MAX_VALUE };

            for (int arity = 2; arity <= 9; arity++) {
                List<short[]> inputs = new ArrayList<>();

                short[] allMin = new short[arity];
                java.util.Arrays.fill(allMin, Short.MIN_VALUE);
                inputs.add(allMin);

                short[] allMax = new short[arity];
                java.util.Arrays.fill(allMax, Short.MAX_VALUE);
                inputs.add(allMax);

                short[] alternating = new short[arity];
                for (int i = 0; i < arity; i++) {
                    alternating[i] = (i % 2 == 0) ? Short.MIN_VALUE : Short.MAX_VALUE;
                }
                inputs.add(alternating);

                inputs.add(java.util.Arrays.copyOf(mixedPool, arity));

                for (int pos = 0; pos < arity; pos++) {
                    short[] singleMin = new short[arity];
                    singleMin[pos] = Short.MIN_VALUE;
                    inputs.add(singleMin);

                    short[] singleMax = new short[arity];
                    singleMax[pos] = Short.MAX_VALUE;
                    inputs.add(singleMax);
                }

                for (short[] arr : inputs) {
                    ShortTuple<?> tuple = ShortTuple.from(arr);
                    assertEquals(N.min(arr), tuple.min());
                    assertEquals(N.max(arr), tuple.max());
                    assertEquals(N.sum(arr), tuple.sum());
                    assertEquals(N.average(arr), tuple.average().getAsDouble());
                    assertArrayEquals(arr, tuple.toArray());
                }
            }
        }
    }

    private static ShortTuple<?> createWithOf(short[] values) {
        return switch (values.length) {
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

    private static short[] publicFields(ShortTuple<?> tuple) {
        return switch (tuple) {
            case ShortTuple1 t -> new short[] { t._1 };
            case ShortTuple2 t -> new short[] { t._1, t._2 };
            case ShortTuple3 t -> new short[] { t._1, t._2, t._3 };
            case ShortTuple4 t -> new short[] { t._1, t._2, t._3, t._4 };
            case ShortTuple5 t -> new short[] { t._1, t._2, t._3, t._4, t._5 };
            case ShortTuple6 t -> new short[] { t._1, t._2, t._3, t._4, t._5, t._6 };
            case ShortTuple7 t -> new short[] { t._1, t._2, t._3, t._4, t._5, t._6, t._7 };
            case ShortTuple8 t -> new short[] { t._1, t._2, t._3, t._4, t._5, t._6, t._7, t._8 };
            case ShortTuple9 t -> new short[] { t._1, t._2, t._3, t._4, t._5, t._6, t._7, t._8, t._9 };
            default -> throw new IllegalArgumentException("Expected a nonempty tuple");
        };
    }

    private static short[] sampleValues(int arity) {
        short[] values = { 1, 2, 3, 4, 5, 6, 7, 8, 9 };
        return java.util.Arrays.copyOf(values, arity);
    }
}
