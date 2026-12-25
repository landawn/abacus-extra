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
                    Arguments.of(new short[] { 5, 2, 8 }, (short) 2), Arguments.of(new short[] { 15, 5, 10 }, (short) 5),
                    Arguments.of(new short[] { -5, -10, 0 }, (short) -10), Arguments.of(new short[] { 5, 2, 8, 1 }, (short) 1),
                    Arguments.of(new short[] { 1, 2, 3, 4, 5 }, (short) 1));
        }

        @Test
        void min_emptyTuple_throwsNoSuchElementException() {
            var concrete = assertInstanceOf(ShortTuple0.class, ShortTuple.from(new short[0]));
            ShortTuple<?> fromNull = ShortTuple.from(null);
            assertThrows(NoSuchElementException.class, concrete::min);
            assertThrows(NoSuchElementException.class, fromNull::min);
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
                    Arguments.of(new short[] { 5, 2, 8 }, (short) 8), Arguments.of(new short[] { 15, 5, 10 }, (short) 15),
                    Arguments.of(new short[] { -5, 0, 10 }, (short) 10), Arguments.of(new short[] { 1, 2, 3, 4, 5 }, (short) 5));
        }

        @Test
        void max_emptyTuple_throwsNoSuchElementException() {
            var concrete = assertInstanceOf(ShortTuple0.class, ShortTuple.from(new short[0]));
            ShortTuple<?> fromNull = ShortTuple.from(null);
            assertThrows(NoSuchElementException.class, concrete::max);
            assertThrows(NoSuchElementException.class, fromNull::max);
        }

        @Test
        void max_halfMaxValuePair_matchesMinAndMax() {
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
                    Arguments.of(new short[] { 5, 2 }, 7), Arguments.of(new short[] { 1, 2, 3 }, 6), Arguments.of(new short[] { 5, 10, 15 }, 30),
                    Arguments.of(new short[] { 10, 20, 30 }, 60), Arguments.of(new short[] { 100, 200, 300 }, 600),
                    Arguments.of(new short[] { 1, 2, 3, 4, 5 }, 15));
        }

        @Test
        void sum_emptyTuple_returnsZero() {
            var concrete = assertInstanceOf(ShortTuple0.class, ShortTuple.from(new short[0]));
            ShortTuple<?> fromNull = ShortTuple.from(null);
            assertEquals(0, concrete.sum());
            assertEquals(0, fromNull.sum());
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
            return java.util.stream.Stream.of(Arguments.of(new short[] { 1 }, 1.0), Arguments.of(new short[] { 5 }, 5.0),
                    Arguments.of(new short[] { 1, 2 }, 1.5), Arguments.of(new short[] { 1, 3 }, 2.0), Arguments.of(new short[] { 4, 6 }, 5.0),
                    Arguments.of(new short[] { -1, 1 }, 0.0), Arguments.of(new short[] { Short.MIN_VALUE, Short.MAX_VALUE }, -0.5),
                    Arguments.of(new short[] { 1, 2, 3 }, 2.0), Arguments.of(new short[] { 5, 10, 15 }, 10.0), Arguments.of(new short[] { 10, 20, 30 }, 20.0),
                    Arguments.of(new short[] { 1, 2, 3, 4 }, 2.5), Arguments.of(new short[] { 1, 2, 3, 4, 5 }, 3.0));
        }

        @Test
        void average_emptyTuple_returnsEmptyOptional() {
            var concrete = assertInstanceOf(ShortTuple0.class, ShortTuple.from(new short[0]));
            ShortTuple<?> fromNull = ShortTuple.from(null);
            assertTrue(concrete.average().isEmpty());
            assertTrue(fromNull.average().isEmpty());
        }
    }

    @Nested
    class MedianTests {

        @Test
        void median_singleton_comparesMedianWithLowerMedian() {
            ShortTuple1 tuple = ShortTuple.of((short) 1);
            assertEquals(1.0, tuple.median());
            assertEquals((short) 1, tuple.lowerMedian());
        }

        @Test
        void median_pair_comparesMedianWithLowerMedian() {
            ShortTuple2 tuple = ShortTuple.of((short) 1, (short) 2);
            assertEquals(1.5, tuple.median());
            assertEquals((short) 1, tuple.lowerMedian());
        }

        @Test
        void median_triple_comparesMedianWithLowerMedian() {
            ShortTuple3 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3);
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
                    Arguments.of(new short[] { 1, 2 }, (short) 1), Arguments.of(new short[] { 5, 2 }, (short) 2),
                    Arguments.of(new short[] { 15, 5, 10 }, (short) 10), Arguments.of(new short[] { 30, 10, 20 }, (short) 20),
                    Arguments.of(new short[] { 1, 3, 2 }, (short) 2), Arguments.of(new short[] { 3, 1, 2 }, (short) 2),
                    Arguments.of(new short[] { 1, 2, 3, 4 }, (short) 2), Arguments.of(new short[] { 5, 10, 15, 20 }, (short) 10),
                    Arguments.of(new short[] { 1, 2, 3, 4, 5 }, (short) 3), Arguments.of(new short[] { 50, 10, 30, 20, 40 }, (short) 30));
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
        void lowerMedian_emptyTuple_throwsNoSuchElementException() {
            var concrete = assertInstanceOf(ShortTuple0.class, ShortTuple.from(new short[0]));
            ShortTuple<?> fromNull = ShortTuple.from(null);
            assertThrows(NoSuchElementException.class, concrete::lowerMedian);
            assertThrows(NoSuchElementException.class, fromNull::lowerMedian);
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
        void reversed_emptyTuple_returnsSameInstance() {
            var concrete = assertInstanceOf(ShortTuple0.class, ShortTuple.from(new short[0]));
            ShortTuple0 reversed = concrete.reversed();
            assertNotNull(reversed);
            assertSame(concrete, reversed);
            assertEquals(0, reversed.arity());

            ShortTuple<?> fromNull = ShortTuple.from(null);
            assertSame(fromNull, fromNull.reversed());
        }

        @Test
        void reversed_singleton_returnsSameInstance() {
            ShortTuple1 tuple = ShortTuple.of((short) 42);
            ShortTuple1 reversed = tuple.reversed();
            assertSame(tuple, reversed);
            assertEquals((short) 42, reversed._1);
        }

        @Test
        void reversed_pair_returnsDistinctTupleWithReversedFields() {
            ShortTuple2 tuple = ShortTuple.of((short) 10, (short) 20);
            ShortTuple2 reversed = tuple.reversed();
            assertNotSame(tuple, reversed);
            assertEquals((short) 20, reversed._1);
            assertEquals((short) 10, reversed._2);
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
        void toArray_returnsDistinctCopies() {
            ShortTuple3 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3);
            short[] arr1 = tuple.toArray();
            short[] arr2 = tuple.toArray();
            assertNotSame(arr1, arr2);
            arr1[0] = 999;
            assertEquals((short) 1, arr2[0]);
            assertEquals((short) 1, tuple._1);
        }

        @Test
        void toArray_emptyTuple_returnsEmptyArray() {
            var concrete = assertInstanceOf(ShortTuple0.class, ShortTuple.from(new short[0]));
            assertEquals(0, concrete.toArray().length);
            assertEquals(0, ShortTuple.from(null).toArray().length);
        }

        @ParameterizedTest(name = "toArray at arity {0}")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void toArray_allNonEmptyArities_exportsEveryComponent(int arity) {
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

        @Test
        void toList_mutationLeavesTupleUnchanged() {
            ShortTuple3 tuple = ShortTuple.of((short) 5, (short) 10, (short) 15);
            ShortList list = tuple.toList();
            list.set(0, (short) 99);
            assertEquals((short) 5, tuple._1);
        }

        @Test
        void toList_emptyTuple_returnsEmptyList() {
            var concrete = assertInstanceOf(ShortTuple0.class, ShortTuple.from(new short[0]));
            assertEquals(0, concrete.toList().size());
            assertEquals(0, ShortTuple.from(null).toList().size());
        }

        @Test
        void toList_smallArities_preservesSizeAndOrder() {
            ShortList list1 = ShortTuple.of((short) 1).toList();
            assertEquals(1, list1.size());
            assertEquals((short) 1, list1.get(0));

            ShortList list2 = ShortTuple.of((short) 1, (short) 2).toList();
            assertEquals(2, list2.size());
            assertEquals((short) 1, list2.get(0));
            assertEquals((short) 2, list2.get(1));

            ShortList list3 = ShortTuple.of((short) 5, (short) 10, (short) 15).toList();
            assertNotNull(list3);
            assertEquals(3, list3.size());
            assertEquals((short) 5, list3.get(0));
            assertEquals((short) 10, list3.get(1));
            assertEquals((short) 15, list3.get(2));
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

        @ParameterizedTest(name = "visits every component in order at arity {0}")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void forEach_visitsEveryComponentInOrder(int arity) {
            short[] expected = sampleValues(arity);
            ShortTuple<?> tuple = createWithOf(expected);
            List<Short> values = new ArrayList<>();
            tuple.forEach(values::add);

            assertEquals(arity, values.size());
            for (int i = 0; i < arity; i++) {
                assertEquals(expected[i], values.get(i));
            }
        }

        @Test
        void forEach_emptyTuple_skipsConsumer() {
            List<Short> result = new ArrayList<>();
            assertInstanceOf(ShortTuple0.class, ShortTuple.from(new short[0])).forEach(result::add);
            ShortTuple.from(null).forEach(result::add);
            assertTrue(result.isEmpty());
        }

        @Test
        void forEach_accumulatesSum() {
            int[] sum = { 0 };
            ShortTuple.of((short) 5, (short) 10, (short) 15).forEach(s -> sum[0] += s);
            assertEquals(30, sum[0]);
        }
    }

    @Nested
    class StreamTests {

        @Test
        void stream_emptyTuple_hasZeroCountAndSum() {
            var concrete = assertInstanceOf(ShortTuple0.class, ShortTuple.from(new short[0]));
            ShortStream stream = concrete.stream();
            assertEquals(0, stream.count());
            assertEquals(0, ShortTuple.from(null).stream().sum());
        }

        @Test
        void stream_singleton_sumsComponent() {
            assertEquals(1, ShortTuple.of((short) 1).stream().sum());
        }

        @Test
        void stream_pair_sumsComponents() {
            assertEquals(3, ShortTuple.of((short) 1, (short) 2).stream().sum());
        }

        @Test
        void stream_triple_exportsFiltersAndSumsComponents() {
            ShortTuple3 tuple = ShortTuple.of((short) 5, (short) 10, (short) 15);
            assertArrayEquals(new short[] { 5, 10, 15 }, tuple.stream().toArray());
            assertEquals(2, tuple.stream().filter(s -> s > 7).count());
            assertEquals(6, ShortTuple.of((short) 1, (short) 2, (short) 3).stream().sum());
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
        void accept_triple_passesTupleToConsumer() {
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
        void accept_pair_invokesConsumerOnceAndPassesComponentsInOrder() {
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
        void accept_pair_propagatesConsumerException() {
            ShortTuple2 pair = ShortTuple.of((short) 3, (short) 4);
            assertThrows(IllegalArgumentException.class, () -> pair.accept((a, b) -> {
                throw new IllegalArgumentException("test");
            }));
        }

        @Test
        void accept_triple_invokesConsumerOnceAndPassesComponentsInOrder() {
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
        void map_pair_supportsArithmeticConstantAndExceptions() {
            ShortTuple2 pair = ShortTuple.of((short) 3, (short) 4);
            assertEquals("test", pair.map((a, b) -> "test"));
            assertEquals(12, (int) pair.map((a, b) -> a * b));
            assertEquals(1, (int) ShortTuple.of((short) 10, (short) 3).map((a, b) -> a % b));

            assertThrows(IllegalArgumentException.class, () -> pair.map((a, b) -> {
                throw new IllegalArgumentException("test");
            }));
        }

        @Test
        void map_triple_supportsWholeTupleAndUnpackedTransformations() {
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
        void filter_pair_returnsPresentOnMatchEmptyOnMismatchAndPropagatesExceptions() {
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
        void filter_triple_supportsWholeTupleAndUnpackedPredicates() {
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
        void hashCode_consistency() {
            ShortTuple3 tuple = ShortTuple.of((short) 1, (short) 2, (short) 3);
            assertEquals(tuple.hashCode(), tuple.hashCode());
        }

        @Test
        void hashCode_matchesValueContract() {
            ShortTuple3 tuple1 = ShortTuple.of((short) 5, (short) 10, (short) 15);
            ShortTuple3 tuple2 = ShortTuple.of((short) 5, (short) 10, (short) 15);
            ShortTuple3 tuple3 = ShortTuple.of((short) 5, (short) 10, (short) 16);

            assertEquals(tuple1.hashCode(), tuple2.hashCode());
            assertNotEquals(tuple1.hashCode(), tuple3.hashCode());

            // Test specific hashcodes (seed 1, matching java.util.Arrays.hashCode)
            ShortTuple1 single = ShortTuple.of((short) 5);
            assertEquals(31 + 5, single.hashCode());

            ShortTuple2 pair = ShortTuple.of((short) 5, (short) 10);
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
            ShortTuple<?> equal = arity == 0 ? new ShortTuple0() : ShortTuple.from(values.clone());
            assertNotSame(tuple, equal);
            assertTrue(tuple.equals(tuple));
            assertTrue(tuple.equals(equal));
            assertTrue(equal.equals(tuple));
            ShortTuple<?> third = arity == 0 ? new ShortTuple0() : ShortTuple.from(values.clone());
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
            ShortTuple9 t = ShortTuple.of(base[0], base[1], base[2], base[3], base[4], base[5], base[6], base[7], base[8]);
            for (int i = 0; i < 9; i++) {
                short[] diff = base.clone();
                diff[i] = (short) (diff[i] + 1);
                ShortTuple9 other = ShortTuple.of(diff[0], diff[1], diff[2], diff[3], diff[4], diff[5], diff[6], diff[7], diff[8]);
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
                    Arguments.of(new short[] { 42 }, "(42)"), Arguments.of(new short[] { 1, 2 }, "(1, 2)"), Arguments.of(new short[] { 5, 10 }, "(5, 10)"),
                    Arguments.of(new short[] { 10, 20 }, "(10, 20)"), Arguments.of(new short[] { 1, 2, 3 }, "(1, 2, 3)"),
                    Arguments.of(new short[] { 5, 10, 15 }, "(5, 10, 15)"), Arguments.of(new short[] { 1, 2, 3, 4 }, "(1, 2, 3, 4)"),
                    Arguments.of(new short[] { 1, 2, 3, 4, 5 }, "(1, 2, 3, 4, 5)"), Arguments.of(new short[] { 1, 2, 3, 4, 5, 6 }, "(1, 2, 3, 4, 5, 6)"),
                    Arguments.of(new short[] { 1, 2, 3, 4, 5, 6, 7 }, "(1, 2, 3, 4, 5, 6, 7)"),
                    Arguments.of(new short[] { 1, 2, 3, 4, 5, 6, 7, 8 }, "(1, 2, 3, 4, 5, 6, 7, 8)"),
                    Arguments.of(new short[] { 1, 2, 3, 4, 5, 6, 7, 8, 9 }, "(1, 2, 3, 4, 5, 6, 7, 8, 9)"));
        }

        @Test
        void toString_emptyTuple_formatsEmptyParentheses() {
            var concrete = assertInstanceOf(ShortTuple0.class, ShortTuple.from(new short[0]));
            assertEquals("()", concrete.toString());
            assertEquals("()", ShortTuple.from(null).toString());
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

        @ParameterizedTest(name = "arity {0}: default exports are detached")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void defaultConstructors_exportDefaultValuesInIndependentArrays(int arity) {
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
        void emptyTuple_operations_obeyEmptyValueContract() {
            ShortTuple<?> empty = ShortTuple.from((short[]) null);
            assertEquals(ShortTuple.from(new short[0]), empty);
            assertFalse(empty.equals("short"));
            assertEquals("()", empty.toString());
            assertEquals(1, empty.hashCode());
        }

        @Test
        void inheritedAggregateEmptyBehavior() {
            final var tuple = assertInstanceOf(ShortTuple0.class, ShortTuple.from(new short[0]));

            assertThrows(NoSuchElementException.class, tuple::min);
            assertThrows(NoSuchElementException.class, tuple::max);
            assertThrows(NoSuchElementException.class, tuple::median);
            assertTrue(tuple.average().isEmpty());
            assertEquals(0, tuple.sum());
        }

        @Test
        void inheritedOperations_preserveTupleValues() {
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

        @Test
        void largeValues_preserveBounds() {
            ShortTuple2 tuple = ShortTuple.of(Short.MAX_VALUE, (short) (Short.MAX_VALUE / 2));
            assertEquals((short) (Short.MAX_VALUE / 2), tuple.min());
            assertEquals(Short.MAX_VALUE, tuple.max());
        }

        @Test
        void singleton_preservesValueAcrossOperations() {
            ShortTuple1 tuple = ShortTuple.of((short) 42);

            assertEquals((short) 42, tuple.min());
            assertEquals((short) 42, tuple.max());
            assertEquals((short) 42, tuple.lowerMedian());
            assertEquals(42, tuple.sum());
            assertEquals(42.0, tuple.average().getAsDouble());
            assertTrue(tuple.contains((short) 42));
        }

        @Test
        void pair_preservesValuesAcrossOperations() {
            ShortTuple2 tuple = ShortTuple.of((short) 5, (short) 10);

            int[] sum = { 0 };
            tuple.accept((a, b) -> sum[0] = a + b);
            assertEquals(15, sum[0]);

            int result = tuple.map((a, b) -> a + b);
            assertEquals(15, result);

            assertTrue(tuple.filter((a, b) -> a < b).isPresent());
            assertFalse(tuple.filter((a, b) -> a > b).isPresent());
        }

        @Test
        void triple_preservesValuesAcrossOperations() {
            ShortTuple3 tuple = ShortTuple.of((short) 5, (short) 10, (short) 15);

            int[] sum = { 0 };
            tuple.accept((a, b, c) -> sum[0] = a + b + c);
            assertEquals(30, sum[0]);

            int result = tuple.map((a, b, c) -> a + b + c);
            assertEquals(30, result);

            assertTrue(tuple.filter((a, b, c) -> a < b && b < c).isPresent());
            assertFalse(tuple.filter((a, b, c) -> a > b).isPresent());
        }

        @ParameterizedTest(name = "arity {0}: preserves values across operations")
        @ValueSource(ints = { 4, 5, 6, 7, 8, 9 })
        void highArity_preservesValuesAcrossOperations(int arity) {
            short[] values = sampleValues(arity);
            short[] changed = values.clone();
            changed[arity - 1] = (short) (changed[arity - 1] + 1);

            ShortTuple<?> tuple = createWithOf(values);
            ShortTuple<?> equalCopy = createWithOf(values);
            ShortTuple<?> different = createWithOf(changed);
            ShortTuple<?> reversed = tuple.reversed();

            assertEquals(arity, tuple.arity());
            short[] reversedFields = publicFields(reversed);
            for (int i = 0; i < arity; i++) {
                assertEquals(values[arity - 1 - i], reversedFields[i]);
            }

            assertTrue(tuple.contains(values[0]));
            assertTrue(tuple.contains(values[arity - 1]));
            assertFalse(tuple.contains((short) 99));
            assertArrayEquals(values, tuple.toArray());

            int expectedSum = arity * (arity + 1) / 2;
            assertEquals((short) 1, tuple.min());
            assertEquals((short) arity, tuple.max());
            assertEquals((short) ((arity + 1) / 2), tuple.lowerMedian());
            assertEquals(expectedSum, tuple.sum());
            assertEquals((double) expectedSum / arity, tuple.average().getAsDouble(), 0.0001);

            assertEquals(tuple.hashCode(), equalCopy.hashCode());
            assertEquals(tuple, equalCopy);
            assertNotEquals(tuple, different);

            String text = tuple.toString();
            assertTrue(text.contains("1"));
            assertTrue(text.contains(String.valueOf(arity)));
        }

        @Test
        void highArity_aggregatesAndMembership_preserveValues() {
            ShortTuple4 tuple4 = ShortTuple.of((short) 9, (short) 1, (short) 7, (short) 3);
            assertEquals((short) 1, tuple4.min());
            assertEquals((short) 9, tuple4.max());
            assertEquals((short) 3, tuple4.lowerMedian());
            assertEquals(20, tuple4.sum());
            assertEquals(5.0, tuple4.average().getAsDouble());
            assertTrue(tuple4.contains((short) 3));

            ShortTuple5 tuple5 = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5);
            assertTrue(tuple5.contains((short) 5));

            ShortTuple6 tuple6 = ShortTuple.of((short) 9, (short) 1, (short) 7, (short) 3, (short) 5, (short) 11);
            assertEquals((short) 5, tuple6.lowerMedian());
            assertTrue(tuple6.contains((short) 11));

            ShortTuple7 tuple7 = ShortTuple.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7);
            assertTrue(tuple7.contains((short) 7));

            ShortTuple8 tuple8 = ShortTuple.of((short) 9, (short) 1, (short) 7, (short) 3, (short) 5, (short) 11, (short) 13, (short) 15);
            assertEquals((short) 7, tuple8.lowerMedian());
            assertTrue(tuple8.contains((short) 15));

            ShortTuple9 tuple9 = ShortTuple.of((short) 9, (short) 1, (short) 7, (short) 3, (short) 5, (short) 11, (short) 13, (short) 15, (short) 17);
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
