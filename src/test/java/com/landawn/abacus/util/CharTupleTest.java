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

import com.landawn.abacus.util.CharTuple.CharTuple0;
import com.landawn.abacus.util.CharTuple.CharTuple1;
import com.landawn.abacus.util.CharTuple.CharTuple2;
import com.landawn.abacus.util.CharTuple.CharTuple3;
import com.landawn.abacus.util.CharTuple.CharTuple4;
import com.landawn.abacus.util.CharTuple.CharTuple5;
import com.landawn.abacus.util.CharTuple.CharTuple6;
import com.landawn.abacus.util.CharTuple.CharTuple7;
import com.landawn.abacus.util.CharTuple.CharTuple8;
import com.landawn.abacus.util.CharTuple.CharTuple9;
import com.landawn.abacus.util.u.Optional;
import com.landawn.abacus.util.stream.CharStream;

class CharTupleTest {

    @Nested
    class OfTests {

        @ParameterizedTest(name = "of {0}")
        @MethodSource("factoryInputs")
        void of_allArities_preservesFieldsAndOrder(char[] values) {
            CharTuple<?> tuple = createWithOf(values);

            assertEquals(values.length, tuple.arity());
            assertArrayEquals(values, publicFields(tuple));
            assertArrayEquals(values, tuple.toArray());
        }

        private static java.util.stream.Stream<char[]> factoryInputs() {
            return java.util.stream.Stream.of(new char[] { 'a' }, new char[] { 'A' }, new char[] { 'a', 'b' }, new char[] { 'A', 'B' },
                    new char[] { 'a', 'b', 'c' }, new char[] { 'A', 'B', 'C' }, new char[] { 'a', 'b', 'c', 'd' }, new char[] { 'A', 'B', 'C', 'D' },
                    new char[] { '1', '2', '3', '4', '5' }, new char[] { 'a', 'b', 'c', 'd', 'e' }, new char[] { 'A', 'B', 'C', 'D', 'E' },
                    new char[] { 'a', 'b', 'c', 'd', 'e', 'f' }, new char[] { 'A', 'B', 'C', 'D', 'E', 'F' }, new char[] { 'a', 'b', 'c', 'd', 'e', 'f', 'g' },
                    new char[] { 'A', 'B', 'C', 'D', 'E', 'F', 'G' }, new char[] { 'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h' },
                    new char[] { 'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H' }, new char[] { 'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i' },
                    new char[] { 'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I' });
        }
    }

    @Nested
    class FromTests {

        @ParameterizedTest(name = "from {0}")
        @NullAndEmptySource
        void from_nullOrEmpty_returnsZeroArityTuple(char[] values) {
            CharTuple0 tuple = assertInstanceOf(CharTuple0.class, CharTuple.from(values));
            assertEquals(0, tuple.arity());
        }

        @ParameterizedTest(name = "from {0}")
        @MethodSource("arrayInputs")
        void from_selectsArityAndPreservesEveryField(char[] values, Class<? extends CharTuple<?>> expectedType) {
            CharTuple<?> tuple = assertInstanceOf(expectedType, CharTuple.from(values.clone()));

            assertEquals(values.length, tuple.arity());
            assertArrayEquals(values, publicFields(tuple));
        }

        private static java.util.stream.Stream<Arguments> arrayInputs() {
            return java.util.stream.Stream.of(Arguments.of(new char[] { 'A' }, CharTuple1.class), Arguments.of(new char[] { 'X' }, CharTuple1.class),
                    Arguments.of(new char[] { 'a' }, CharTuple1.class), Arguments.of(new char[] { 'A', 'B' }, CharTuple2.class),
                    Arguments.of(new char[] { 'X', 'Y' }, CharTuple2.class), Arguments.of(new char[] { 'a', 'b' }, CharTuple2.class),
                    Arguments.of(new char[] { 'A', 'B', 'C' }, CharTuple3.class), Arguments.of(new char[] { 'a', 'b', 'c' }, CharTuple3.class),
                    Arguments.of(new char[] { 'A', 'B', 'C', 'D' }, CharTuple4.class), Arguments.of(new char[] { 'a', 'b', 'c', 'd' }, CharTuple4.class),
                    Arguments.of(new char[] { 'A', 'B', 'C', 'D', 'E' }, CharTuple5.class),
                    Arguments.of(new char[] { 'a', 'b', 'c', 'd', 'e' }, CharTuple5.class),
                    Arguments.of(new char[] { 'A', 'B', 'C', 'D', 'E', 'F' }, CharTuple6.class),
                    Arguments.of(new char[] { 'a', 'b', 'c', 'd', 'e', 'f' }, CharTuple6.class),
                    Arguments.of(new char[] { 'A', 'B', 'C', 'D', 'E', 'F', 'G' }, CharTuple7.class),
                    Arguments.of(new char[] { 'a', 'b', 'c', 'd', 'e', 'f', 'g' }, CharTuple7.class),
                    Arguments.of(new char[] { 'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H' }, CharTuple8.class),
                    Arguments.of(new char[] { 'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h' }, CharTuple8.class),
                    Arguments.of(new char[] { 'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I' }, CharTuple9.class),
                    Arguments.of(new char[] { 'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i' }, CharTuple9.class));
        }

        @ParameterizedTest(name = "from {0}")
        @MethodSource("oversizedInputs")
        void from_tenElements_rejectsUnsupportedArity(char[] values) {
            assertThrows(IllegalArgumentException.class, () -> CharTuple.from(values));
        }

        private static java.util.stream.Stream<char[]> oversizedInputs() {
            return java.util.stream.Stream.of(new char[10], new char[] { 'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J' },
                    new char[] { 'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j' });
        }

        @Test
        void from_defaultValues_selectsArityForEveryLength() {
            for (int i = 0; i <= 9; i++) {
                char[] array = new char[i];
                CharTuple<?> tuple = CharTuple.from(array);
                assertNotNull(tuple);
                assertEquals(i, tuple.arity());
            }
        }
    }

    @Nested
    class ArityTests {

        @ParameterizedTest(name = "{0}")
        @MethodSource("arityCases")
        void arity_inputCases_returnsElementCount(String scenario, CharTuple<?> tuple, int expected) {
            assertEquals(expected, tuple.arity(), scenario);
        }

        private static java.util.stream.Stream<Arguments> arityCases() {
            return java.util.stream.Stream.of(Arguments.of("from(new char[0])", CharTuple.from(new char[0]), 0), Arguments.of("of('a')", CharTuple.of('a'), 1),
                    Arguments.of("of('a', 'b')", CharTuple.of('a', 'b'), 2), Arguments.of("of('a', 'b', 'c')", CharTuple.of('a', 'b', 'c'), 3),
                    Arguments.of("of('a', 'b', 'c', 'd')", CharTuple.of('a', 'b', 'c', 'd'), 4),
                    Arguments.of("of('a', 'b', 'c', 'd', 'e')", CharTuple.of('a', 'b', 'c', 'd', 'e'), 5),
                    Arguments.of("of('a', 'b', 'c', 'd', 'e', 'f')", CharTuple.of('a', 'b', 'c', 'd', 'e', 'f'), 6),
                    Arguments.of("of('a', 'b', 'c', 'd', 'e', 'f', 'g')", CharTuple.of('a', 'b', 'c', 'd', 'e', 'f', 'g'), 7),
                    Arguments.of("of('a', 'b', 'c', 'd', 'e', 'f', 'g', 'h')", CharTuple.of('a', 'b', 'c', 'd', 'e', 'f', 'g', 'h'), 8),
                    Arguments.of("of('a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i')", CharTuple.of('a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i'), 9));
        }
    }

    @Nested
    class MinTests {

        @ParameterizedTest(name = "min {0} = {1}")
        @MethodSource("minInputs")
        void min_returnsSmallestComponent(char[] values, char expected) {
            assertEquals(expected, createWithOf(values).min());
        }

        private static java.util.stream.Stream<Arguments> minInputs() {
            return java.util.stream.Stream.of(Arguments.of(new char[] { 'a' }, 'a'), Arguments.of(new char[] { 'M' }, 'M'),
                    Arguments.of(new char[] { 'A' }, 'A'), Arguments.of(new char[] { 'a', 'b' }, 'a'), Arguments.of(new char[] { 'B', 'A' }, 'A'),
                    Arguments.of(new char[] { 'a', 'b', 'c' }, 'a'), Arguments.of(new char[] { 'Z', 'A', 'M' }, 'A'),
                    Arguments.of(new char[] { 'c', 'a', 'b' }, 'a'), Arguments.of(new char[] { 'C', 'A', 'B' }, 'A'));
        }

        @Test
        void minMaxMedian_largerTuple() {
            CharTuple5 tuple = CharTuple.of('E', 'B', 'D', 'A', 'C');
            assertEquals('A', tuple.min());
            assertEquals('E', tuple.max());
            assertEquals('C', tuple.lowerMedian());
        }

        @Test
        void min_concreteEmptyTuple_throwsNoSuchElementException() {
            var tuple = assertInstanceOf(CharTuple0.class, CharTuple.from(new char[0]));
            assertThrows(NoSuchElementException.class, () -> tuple.min());
        }

        @Test
        void min_emptyTuple_throwsNoSuchElementException() {
            CharTuple<?> tuple = CharTuple.from(new char[0]);
            assertThrows(NoSuchElementException.class, () -> tuple.min());
        }
    }

    @Nested
    class MaxTests {

        @ParameterizedTest(name = "max {0} = {1}")
        @MethodSource("maxInputs")
        void max_returnsLargestComponent(char[] values, char expected) {
            assertEquals(expected, createWithOf(values).max());
        }

        private static java.util.stream.Stream<Arguments> maxInputs() {
            return java.util.stream.Stream.of(Arguments.of(new char[] { 'a' }, 'a'), Arguments.of(new char[] { 'M' }, 'M'),
                    Arguments.of(new char[] { 'A' }, 'A'), Arguments.of(new char[] { 'a', 'b' }, 'b'), Arguments.of(new char[] { 'A', 'B' }, 'B'),
                    Arguments.of(new char[] { 'a', 'b', 'c' }, 'c'), Arguments.of(new char[] { 'Z', 'A', 'M' }, 'Z'),
                    Arguments.of(new char[] { 'c', 'a', 'b' }, 'c'), Arguments.of(new char[] { 'A', 'C', 'B' }, 'C'),
                    Arguments.of(new char[] { 'C', 'A', 'B' }, 'C'));
        }

        @Test
        void max_concreteEmptyTuple_throwsNoSuchElementException() {
            var tuple = assertInstanceOf(CharTuple0.class, CharTuple.from(new char[0]));
            assertThrows(NoSuchElementException.class, () -> tuple.max());
        }

        @Test
        void max_emptyTuple_throwsNoSuchElementException() {
            CharTuple<?> tuple = CharTuple.from(new char[0]);
            assertThrows(NoSuchElementException.class, () -> tuple.max());
        }
    }

    @Nested
    class SumTests {

        @ParameterizedTest(name = "sum {0} = {1}")
        @MethodSource("sumInputs")
        void sum_addsEveryComponent(char[] values, int expected) {
            assertEquals(expected, createWithOf(values).sum());
        }

        private static java.util.stream.Stream<Arguments> sumInputs() {
            return java.util.stream.Stream.of(Arguments.of(new char[] { 'a' }, 97), Arguments.of(new char[] { 'A' }, 65), Arguments.of(new char[] { 'A' }, 'A'),
                    Arguments.of(new char[] { 'a', 'b' }, 195), Arguments.of(new char[] { 'A', 'B' }, 131), Arguments.of(new char[] { 'A', 'B' }, 'A' + 'B'),
                    Arguments.of(new char[] { 'a', 'b', 'c' }, 294), Arguments.of(new char[] { 'A', 'B', 'C' }, 198),
                    Arguments.of(new char[] { 'A', 'B', 'C' }, 'A' + 'B' + 'C'));
        }

        @Test
        void sum_returnsTotal() {
            CharTuple.CharTuple3 tuple = CharTuple.of('a', 'b', 'c');
            int sum = tuple.sum();
            assertEquals('a' + 'b' + 'c', sum);
        }

        @Test
        void sum_concreteEmptyTuple_returnsZero() {
            var tuple = assertInstanceOf(CharTuple0.class, CharTuple.from(new char[0]));
            assertEquals(0, tuple.sum());
        }

        @Test
        void sum_emptyTuple_returnsZero() {
            CharTuple<?> tuple = CharTuple.from(new char[0]);
            assertEquals(0, tuple.sum());
        }
    }

    @Nested
    class AverageTests {

        @ParameterizedTest(name = "average {0} = {1}")
        @MethodSource("averageInputs")
        void average_returnsArithmeticMean(char[] values, double expected) {
            assertEquals(expected, createWithOf(values).average().getAsDouble());
        }

        private static java.util.stream.Stream<Arguments> averageInputs() {
            return java.util.stream.Stream.of(Arguments.of(new char[] { 'a' }, 97.0), Arguments.of(new char[] { 'A' }, 65.0),
                    Arguments.of(new char[] { 'a', 'b' }, 97.5), Arguments.of(new char[] { 'A', 'C' }, 66.0), Arguments.of(new char[] { 'a', 'b', 'c' }, 98.0));
        }

        @ParameterizedTest(name = "average {0} = {1} within {2}")
        @MethodSource("averageInputsWithinTolerance")
        void average_returnsArithmeticMeanWithinTolerance(char[] values, double expected, double delta) {
            assertEquals(expected, createWithOf(values).average().getAsDouble(), delta);
        }

        private static java.util.stream.Stream<Arguments> averageInputsWithinTolerance() {
            return java.util.stream.Stream.of(Arguments.of(new char[] { 'a' }, 97.0, 0.001), Arguments.of(new char[] { 'A' }, 65.0, 0.001),
                    Arguments.of(new char[] { 'A' }, 'A', 0.0001), Arguments.of(new char[] { 'A', 'B' }, 65.5, 0.001),
                    Arguments.of(new char[] { 'A', 'B' }, ('A' + 'B') / 2.0, 0.0001), Arguments.of(new char[] { 'a', 'b', 'c' }, 98.0, 0.001),
                    Arguments.of(new char[] { 'A', 'B', 'C' }, 66.0, 0.001), Arguments.of(new char[] { 'A', 'B', 'C' }, ('A' + 'B' + 'C') / 3.0, 0.0001));
        }

        @Test
        void average_returnsMean() {
            CharTuple.CharTuple2 tuple = CharTuple.of('a', 'c');
            double average = tuple.average().getAsDouble();
            assertEquals(('a' + 'c') / 2.0, average, 0.001);
        }

        @Test
        void average_concreteEmptyTuple_returnsEmptyOptional() {
            var tuple = assertInstanceOf(CharTuple0.class, CharTuple.from(new char[0]));
            assertTrue(tuple.average().isEmpty());
        }

        @Test
        void average_emptyTuple_returnsEmptyOptional() {
            CharTuple<?> tuple = CharTuple.from(new char[0]);
            assertTrue(tuple.average().isEmpty());
        }
    }

    @Nested
    class MedianTests {

        @ParameterizedTest(name = "{0}")
        @MethodSource("medianInputs")
        void medianAndLowerMedianUseUnsignedCodeUnits(String scenario, CharTuple<?> tuple, double median, char lowerMedian) {
            assertEquals(median, tuple.median(), scenario);
            assertEquals(lowerMedian, tuple.lowerMedian(), scenario);
        }

        @Test
        void emptyTupleHasNoMedian() {
            assertThrows(NoSuchElementException.class, CharTuple.of()::median);
        }

        @Test
        void medianCountsBothHalvesOfASurrogatePair() {
            final char[] pair = Character.toChars(0x1F600);

            assertEquals(56094.5, CharTuple.of(pair[0], pair[1]).median());
            assertEquals(pair[0], CharTuple.of(pair[0], pair[1], 'A').median());
        }

        private static List<Arguments> medianInputs() {
            return List.of(Arguments.of("single element", CharTuple.of('a'), 97.0, 'a'),
                    Arguments.of("halfway between adjacent elements", CharTuple.of('a', 'b'), 97.5, 'a'),
                    Arguments.of("middle element", CharTuple.of('a', 'b', 'c'), 98.0, 'b'),
                    Arguments.of("unsigned extremes", CharTuple.of(Character.MAX_VALUE, '\0'), 32767.5, '\0'),
                    Arguments.of("middle pair across the sign bit", CharTuple.of((char) 0x8000, '\0', Character.MAX_VALUE, (char) 0x7fff), 32767.5,
                            (char) 0x7fff),
                    Arguments.of("repeated maximum", CharTuple.of(Character.MAX_VALUE, 'a', Character.MAX_VALUE, Character.MAX_VALUE), 65535.0,
                            Character.MAX_VALUE));
        }

        @Test
        void medianIsExactForOddAndEvenAritiesAtTheTopOfTheCharRange() {
            for (int arity = 1; arity <= 9; arity++) {
                // Consecutive values down from 0xFFFF: the median lies exactly halfway between the first and last.
                final char[] values = new char[arity];
                for (int i = 0; i < arity; i++) {
                    values[i] = (char) (Character.MAX_VALUE - i);
                }
                assertEquals(65535d - (arity - 1) / 2d, CharTuple.from(values).median(), "arity " + arity);
            }
        }

        @Test
        void mediansUseUnsignedOrderAcrossTheSignedShortBoundary() {
            for (int arity = 1; arity <= 9; arity++) {
                char[] values = new char[arity];
                for (int mask = 0; mask < 1 << arity; mask++) {
                    for (int i = 0; i < arity; i++) {
                        values[i] = (mask & (1 << i)) == 0 ? (char) 0x7fff : (char) 0x8000;
                    }
                    final int highCount = Integer.bitCount(mask);
                    final char expected = highCount > arity / 2 ? (char) 0x8000 : (char) 0x7fff;
                    final CharTuple<?> tuple = CharTuple.from(values);
                    assertEquals(expected, tuple.lowerMedian());
                    assertEquals(2 * highCount == arity ? 32767.5 : expected, tuple.median());
                }
            }
        }
    }

    @Nested
    class LowerMedianTests {

        @ParameterizedTest(name = "lowerMedian {0} = {1}")
        @MethodSource("lowerMedianInputs")
        void lowerMedian_selectsLowerMiddleValue(char[] values, char expected) {
            assertEquals(expected, createWithOf(values).lowerMedian());
        }

        private static java.util.stream.Stream<Arguments> lowerMedianInputs() {
            return java.util.stream.Stream.of(Arguments.of(new char[] { 'M' }, 'M'), Arguments.of(new char[] { 'a' }, 'a'),
                    Arguments.of(new char[] { 'A' }, 'A'), Arguments.of(new char[] { 'A', 'B' }, 'A'), Arguments.of(new char[] { 'Z', 'A', 'M' }, 'M'),
                    Arguments.of(new char[] { 'c', 'a', 'b' }, 'b'), Arguments.of(new char[] { 'A', 'C', 'B' }, 'B'),
                    Arguments.of(new char[] { 'C', 'A', 'B' }, 'B'), Arguments.of(new char[] { 'A', 'B', 'C', 'D' }, 'B'),
                    Arguments.of(new char[] { 'A', 'B', 'C', 'D', 'E' }, 'C'));
        }

        @Test
        void lowerMedian_emptyTuple_throwsNoSuchElementException() {
            var tuple = assertInstanceOf(CharTuple0.class, CharTuple.from(new char[0]));
            assertThrows(NoSuchElementException.class, () -> tuple.lowerMedian());
        }

        @Test
        void lowerMedian_emptyBaseTuple_throwsNoSuchElementException() {
            CharTuple<?> tuple = CharTuple.from(new char[0]);
            assertThrows(NoSuchElementException.class, () -> tuple.lowerMedian());
        }

        @Test
        void tuple4_lowerMedian_all24PermutationsAndEdgeCases() {
            char[][] cases = { { '\0', 'A', 'a', Character.MAX_VALUE }, { 'a', 'b', 'c', 'd' }, { '\0', '\0', Character.MAX_VALUE, Character.MAX_VALUE },
                    { 'M', 'M', 'M', 'Z' }, { 'A', 'M', 'M', 'Z' }, { 'X', 'X', 'X', 'X' } };

            for (char[] input : cases) {
                int[] count = { 0 };
                forEachPermutation(input.clone(), 0, p -> {
                    count[0]++;
                    char[] sorted = p.clone();
                    java.util.Arrays.sort(sorted);
                    CharTuple4 tuple = CharTuple.of(p[0], p[1], p[2], p[3]);
                    assertEquals(sorted[1], tuple.lowerMedian());
                });
                assertEquals(24, count[0]);
            }
        }

        @Test
        void tuple5_lowerMedian_all120PermutationsAndEdgeCases() {
            char[][] cases = { { '\0', 'A', 'Z', 'a', Character.MAX_VALUE }, { '1', '2', '3', '4', '5' },
                    { '\0', '\0', 'M', Character.MAX_VALUE, Character.MAX_VALUE }, { 'A', 'B', 'B', 'B', 'C' }, { 'A', 'A', 'A', 'Z', 'Z' },
                    { 'A', 'A', 'Z', 'Z', 'Z' }, { 'K', 'K', 'K', 'K', 'K' } };

            for (char[] input : cases) {
                int[] count = { 0 };
                forEachPermutation(input.clone(), 0, p -> {
                    count[0]++;
                    char[] sorted = p.clone();
                    java.util.Arrays.sort(sorted);
                    CharTuple5 tuple = CharTuple.of(p[0], p[1], p[2], p[3], p[4]);
                    assertEquals(sorted[2], tuple.lowerMedian());
                });
                assertEquals(120, count[0]);
            }
        }

        private static void forEachPermutation(char[] arr, int start, java.util.function.Consumer<char[]> consumer) {
            if (start == arr.length) {
                consumer.accept(arr);
                return;
            }
            for (int i = start; i < arr.length; i++) {
                char tmp = arr[start];
                arr[start] = arr[i];
                arr[i] = tmp;
                forEachPermutation(arr, start + 1, consumer);
                arr[i] = arr[start];
                arr[start] = tmp;
            }
        }
    }

    @Nested
    class ReversedTests {

        @ParameterizedTest(name = "reverse all fields at arity {0}")
        @ValueSource(ints = { 2, 3, 4, 5, 6, 7, 8, 9 })
        void reversed_preservesTypeAndReversesEveryField(int arity) {
            char[] values = sampleValues(arity);
            CharTuple<?> tuple = createWithOf(values);
            CharTuple<?> reversed = tuple.reversed();

            assertInstanceOf(tuple.getClass(), reversed);
            assertArrayEquals(values, publicFields(tuple));
            char[] fields = publicFields(reversed);
            for (int i = 0; i < arity; i++) {
                assertEquals(values[arity - 1 - i], fields[i], "field " + (i + 1));
            }
        }

        @ParameterizedTest(name = "reverse {0} to {1}")
        @MethodSource("reversedExamples")
        void reversed_reordersEveryComponent(char[] values, char[] expected) {
            assertArrayEquals(expected, publicFields(createWithOf(values).reversed()));
        }

        private static java.util.stream.Stream<Arguments> reversedExamples() {
            return java.util.stream.Stream.of(Arguments.of(new char[] { 'X', 'Y' }, new char[] { 'Y', 'X' }),
                    Arguments.of(new char[] { 'A', 'B' }, new char[] { 'B', 'A' }), Arguments.of(new char[] { 'A', 'B', 'C' }, new char[] { 'C', 'B', 'A' }),
                    Arguments.of(new char[] { 'A', 'B', 'C', 'D' }, new char[] { 'D', 'C', 'B', 'A' }),
                    Arguments.of(new char[] { 'A', 'B', 'C', 'D', 'E' }, new char[] { 'E', 'D', 'C', 'B', 'A' }),
                    Arguments.of(new char[] { 'A', 'B', 'C', 'D', 'E', 'F' }, new char[] { 'F', 'E', 'D', 'C', 'B', 'A' }),
                    Arguments.of(new char[] { 'A', 'B', 'C', 'D', 'E', 'F', 'G' }, new char[] { 'G', 'F', 'E', 'D', 'C', 'B', 'A' }),
                    Arguments.of(new char[] { 'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H' }, new char[] { 'H', 'G', 'F', 'E', 'D', 'C', 'B', 'A' }),
                    Arguments.of(new char[] { 'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I' }, new char[] { 'I', 'H', 'G', 'F', 'E', 'D', 'C', 'B', 'A' }));
        }

        @Test
        void reversed_singleton_returnsSameInstance() {
            CharTuple.CharTuple1 tuple = CharTuple.of('a');
            CharTuple.CharTuple1 reversed = tuple.reversed();
            assertSame(tuple, reversed);
            assertEquals('a', reversed._1);
        }

        @Test
        void reversed_concreteEmptyTuple_preservesEmptyValue_nonNullResult() {
            var tuple = assertInstanceOf(CharTuple0.class, CharTuple.from(new char[0]));
            CharTuple0 reversed = tuple.reversed();
            assertNotNull(reversed);
            assertEquals(0, reversed.arity());
        }

        @Test
        void reversed_concreteEmptyTuple_preservesEmptyValue() {
            var tuple = assertInstanceOf(CharTuple0.class, CharTuple.from(new char[0]));
            CharTuple<CharTuple0> reversed = tuple.reversed();
            assertNotNull(reversed);
            assertEquals(0, reversed.arity());
        }

        @Test
        void reversed_emptyTuple_preservesEmptyValue() {
            CharTuple<?> tuple = CharTuple.from(new char[0]);
            CharTuple<?> reversed = tuple.reversed();
            assertNotNull(reversed);
            assertEquals(0, reversed.arity());
        }

        @Test
        void reversed_concreteEmptyTuple_returnsSameInstance() {
            var tuple = assertInstanceOf(CharTuple0.class, CharTuple.from(new char[0]));
            CharTuple0 reversed = tuple.reversed();
            assertSame(tuple, reversed);
        }

        @Test
        void reversed_singleton_returnsSameInstance_sameInstance() {
            CharTuple1 tuple = CharTuple.of('A');
            CharTuple1 reversed = tuple.reversed();
            assertEquals('A', reversed._1);
            assertSame(tuple, reversed);
        }

        @Test
        void reversed_singleton_returnsSameInstance_uppercase() {
            CharTuple1 tuple = CharTuple.of('A');
            CharTuple1 reversed = tuple.reversed();
            assertNotNull(reversed);
            assertEquals('A', reversed._1);
            assertSame(tuple, reversed);
        }

        @Test
        void reversed_pair_reversesFieldOrder() {
            CharTuple2 tuple = CharTuple.of('A', 'B');
            CharTuple2 reversed = tuple.reversed();
            assertNotNull(reversed);
            assertEquals('B', reversed._1);
            assertEquals('A', reversed._2);
        }

        @Test
        void reversed_triple_reversesFieldOrder() {
            CharTuple3 tuple = CharTuple.of('A', 'B', 'C');
            CharTuple3 reversed = tuple.reversed();
            assertNotNull(reversed);
            assertEquals('C', reversed._1);
            assertEquals('B', reversed._2);
            assertEquals('A', reversed._3);
        }

        @Test
        void reversed_preservesComponentOrderFromLastToFirst() {
            // CharTuple.CharTuple7 tuple = CharTuple.of('M', 'O', 'N', 'D', 'A', 'Y', 'S');
            // CharTuple.CharTuple7 reversed = tuple.reversed();   // ('S', 'Y', 'A', 'D', 'N', 'O', 'M')
            CharTuple.CharTuple7 t = CharTuple.of('M', 'O', 'N', 'D', 'A', 'Y', 'S');
            CharTuple.CharTuple7 reversed = t.reversed();
            assertEquals('S', reversed._1);
            assertEquals('Y', reversed._2);
            assertEquals('A', reversed._3);
            assertEquals('D', reversed._4);
            assertEquals('N', reversed._5);
            assertEquals('O', reversed._6);
            assertEquals('M', reversed._7);
        }
    }

    @Nested
    class ContainsTests {

        @ParameterizedTest(name = "arity {0}: contains checks every component")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void contains_checksEveryComponentAndRejectsMissingValue(int arity) {
            char[] values = new char[arity];
            for (int i = 0; i < arity; i++) {
                values[i] = (char) (i + 1);
            }
            CharTuple<?> tuple = CharTuple.from(values);
            for (char value : values) {
                assertTrue(tuple.contains(value), "missing component " + value);
            }
            assertFalse(tuple.contains((char) 100));
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("containsCases")
        void contains_inputCases_matchExpectedMembership(String scenario, CharTuple<?> tuple, char[] present, char[] absent) {
            for (char value : present) {
                assertTrue(tuple.contains(value), scenario + ": expected to contain " + value);
            }
            for (char value : absent) {
                assertFalse(tuple.contains(value), scenario + ": expected to exclude " + value);
            }
        }

        private static java.util.stream.Stream<Arguments> containsCases() {
            return java.util.stream.Stream.of(Arguments.of("from(new char[0])", CharTuple.from(new char[0]), new char[] {}, new char[] { 'a', 'A' }),
                    Arguments.of("of('a')", CharTuple.of('a'), new char[] { 'a' }, new char[] { 'z' }),
                    Arguments.of("of('A')", CharTuple.of('A'), new char[] { 'A' }, new char[] { 'B' }),
                    Arguments.of("of('a', 'b')", CharTuple.of('a', 'b'), new char[] { 'a' }, new char[] {}),
                    Arguments.of("of('A', 'B')", CharTuple.of('A', 'B'), new char[] { 'A', 'B' }, new char[] { 'C' }),
                    Arguments.of("of('a', 'b', 'c')", CharTuple.of('a', 'b', 'c'), new char[] { 'a', 'b', 'c' }, new char[] { 'x', 'z' }),
                    Arguments.of("of('A', 'B', 'C')", CharTuple.of('A', 'B', 'C'), new char[] { 'A', 'B', 'C' }, new char[] { 'Z', 'D' }),
                    Arguments.of("of('a', 'b', 'c', 'd')", CharTuple.of('a', 'b', 'c', 'd'), new char[] { 'b', 'c', 'd', 'a' }, new char[] { 'z' }),
                    Arguments.of("of('A', 'B', 'C', 'D')", CharTuple.of('A', 'B', 'C', 'D'), new char[] { 'A', 'D' }, new char[] { 'E' }),
                    Arguments.of("of('a', 'b', 'c', 'd', 'e')", CharTuple.of('a', 'b', 'c', 'd', 'e'), new char[] { 'b', 'c', 'd', 'e', 'a' },
                            new char[] { 'z' }),
                    Arguments.of("of('A', 'B', 'C', 'D', 'E')", CharTuple.of('A', 'B', 'C', 'D', 'E'), new char[] { 'E' }, new char[] { 'F' }),
                    Arguments.of("of('X', 'Y', 'Z', 'W', 'V')", CharTuple.of('X', 'Y', 'Z', 'W', 'V'), new char[] { 'X', 'Y', 'Z', 'W', 'V' },
                            new char[] { 'A' }),
                    Arguments.of("of('a', 'b', 'c', 'd', 'e', 'f')", CharTuple.of('a', 'b', 'c', 'd', 'e', 'f'), new char[] { 'b', 'c', 'd', 'e', 'f', 'a' },
                            new char[] { 'z' }),
                    Arguments.of("of('A', 'B', 'C', 'D', 'E', 'F')", CharTuple.of('A', 'B', 'C', 'D', 'E', 'F'), new char[] { 'F' }, new char[] { 'G' }),
                    Arguments.of("of('a', 'b', 'c', 'd', 'e', 'f', 'g')", CharTuple.of('a', 'b', 'c', 'd', 'e', 'f', 'g'),
                            new char[] { 'b', 'c', 'd', 'e', 'f', 'g', 'a' }, new char[] { 'z' }),
                    Arguments.of("of('A', 'B', 'C', 'D', 'E', 'F', 'G')", CharTuple.of('A', 'B', 'C', 'D', 'E', 'F', 'G'), new char[] { 'G' },
                            new char[] { 'H' }),
                    Arguments.of("of('a', 'b', 'c', 'd', 'e', 'f', 'g', 'h')", CharTuple.of('a', 'b', 'c', 'd', 'e', 'f', 'g', 'h'),
                            new char[] { 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'a' }, new char[] { 'z' }),
                    Arguments.of("of('A', 'B', 'C', 'D', 'E', 'F', 'G', 'H')", CharTuple.of('A', 'B', 'C', 'D', 'E', 'F', 'G', 'H'), new char[] { 'H' },
                            new char[] { 'I' }),
                    Arguments.of("of('a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i')", CharTuple.of('a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i'),
                            new char[] { 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'a' }, new char[] { 'z' }),
                    Arguments.of("of('A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I')", CharTuple.of('A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I'),
                            new char[] { 'I' }, new char[] { 'J' }));
        }

        @Test
        void contains_rejectsLetterOutsideSequence() {
            CharTuple.CharTuple8 t = CharTuple.of('A', 'B', 'C', 'D', 'E', 'F', 'G', 'H');
            assertFalse(t.contains('X'));
        }

        @Test
        void contains_findsCharacterBeyondAscii() {
            CharTuple3 tuple = CharTuple.of('\u00FF', '\u0080', '\u0100');
            assertNotNull(tuple);
            assertTrue(tuple.contains('\u0080'));
        }

        @Test
        void contains_findsPunctuation() {
            CharTuple3 tuple = CharTuple.of('!', '@', '#');
            assertTrue(tuple.contains('!'));
            assertTrue(tuple.contains('@'));
            assertTrue(tuple.contains('#'));
        }

        @Test
        void contains_findsWhitespace() {
            CharTuple3 tuple = CharTuple.of('\n', '\t', ' ');
            assertEquals(3, tuple.arity());
            assertTrue(tuple.contains('\n'));
            assertTrue(tuple.contains('\t'));
            assertTrue(tuple.contains(' '));
        }
    }

    @Nested
    class ToArrayTests {

        @Test
        void toArray_independence() {
            CharTuple3 tuple = CharTuple.of('A', 'B', 'C');
            char[] array1 = tuple.toArray();
            char[] array2 = tuple.toArray();
            assertNotSame(array1, array2); // Should be independent copies
            assertArrayEquals(array1, array2);
        }

        @Test
        void toArray_triple_mutationLeavesOriginalValueUnchanged() {
            CharTuple3 tuple = CharTuple.of('A', 'B', 'C');
            char[] array = tuple.toArray();
            array[0] = 'Z';
            assertEquals('A', tuple._1); // Tuple should be unaffected
        }

        @Test
        void toArray_preservesElements() {
            CharTuple.CharTuple3 tuple = CharTuple.of('a', 'b', 'c');
            char[] array = tuple.toArray();

            assertEquals(3, array.length);
            assertEquals('a', array[0]);
            assertEquals('b', array[1]);
            assertEquals('c', array[2]);
        }

        @Test
        void toArray_triple_mutationLeavesOriginalValueUnchanged_uppercase() {
            CharTuple3 tuple = CharTuple.of('A', 'B', 'C');
            char[] array = tuple.toArray();
            assertArrayEquals(new char[] { 'A', 'B', 'C' }, array);

            // Verify it's a copy
            array[0] = 'Z';
            assertEquals('A', tuple._1);
        }

        @Test
        void toArrayModificationDoesNotAffectTuple() {
            CharTuple3 tuple = CharTuple.of('a', 'b', 'c');
            char[] array = tuple.toArray();
            array[0] = 'x';
            assertEquals('a', tuple._1);
        }

        @Test
        void toArray_concreteEmptyTuple_returnsEmptyArray() {
            var tuple = assertInstanceOf(CharTuple0.class, CharTuple.from(new char[0]));
            char[] array = tuple.toArray();
            assertEquals(0, array.length);
        }

        @Test
        void toArray_singleton_exportsExpectedArray() {
            CharTuple1 tuple = CharTuple.of('a');
            char[] array = tuple.toArray();
            assertArrayEquals(new char[] { 'a' }, array);
        }

        @Test
        void toArray_triple_exportsExpectedArray() {
            CharTuple3 tuple = CharTuple.of('a', 'b', 'c');
            char[] array = tuple.toArray();
            assertArrayEquals(new char[] { 'a', 'b', 'c' }, array);
        }

        @Test
        void toArray_concreteEmptyTuple_returnsEmptyArray_nonNullResult() {
            var tuple = assertInstanceOf(CharTuple0.class, CharTuple.from(new char[0]));
            char[] array = tuple.toArray();
            assertNotNull(array);
            assertEquals(0, array.length);
        }

        @Test
        void toArray_singleton_exportsExpectedArray_uppercase() {
            CharTuple1 tuple = CharTuple.of('A');
            char[] array = tuple.toArray();
            assertArrayEquals(new char[] { 'A' }, array);
        }

        @Test
        void toArray_pair_exportsExpectedArray() {
            CharTuple2 tuple = CharTuple.of('A', 'B');
            char[] array = tuple.toArray();
            assertArrayEquals(new char[] { 'A', 'B' }, array);
        }

        @Test
        void toArray_triple_exportsExpectedArray_uppercase() {
            CharTuple3 tuple = CharTuple.of('A', 'B', 'C');
            char[] array = tuple.toArray();
            assertArrayEquals(new char[] { 'A', 'B', 'C' }, array);
        }

        @Test
        void toArray_preservesNineUppercaseLetters() {
            CharTuple.CharTuple9 t = CharTuple.of('A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I');
            assertArrayEquals(new char[] { 'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I' }, t.toArray());
        }

        @Test
        void toArray_eightLetters_preservesLength() {
            CharTuple8 tuple = CharTuple.of('A', 'B', 'C', 'D', 'E', 'F', 'G', 'H');
            assertEquals(8, tuple.arity());
            assertEquals(8, tuple.toArray().length);
        }

        @Test
        void toArray_nineLetters_preservesLength() {
            CharTuple9 tuple = CharTuple.of('A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I');
            assertEquals(9, tuple.arity());
            assertEquals(9, tuple.toArray().length);
        }
    }

    @Nested
    class ToListTests {

        @Test
        void toList_concreteEmptyTuple_returnsEmptyList_nonNullResult() {
            var tuple = assertInstanceOf(CharTuple0.class, CharTuple.from(new char[0]));
            CharList list = tuple.toList();
            assertNotNull(list);
            assertEquals(0, list.size());
        }

        @Test
        void toList_independence() {
            CharTuple3 tuple = CharTuple.of('A', 'B', 'C');
            CharList list = tuple.toList();
            list.set(0, 'Z');
            assertEquals('A', tuple._1); // Tuple should be unaffected
        }

        @Test
        void toList_triple_preservesSizeAndOrder_uppercase() {
            CharTuple3 tuple = CharTuple.of('A', 'B', 'C');
            CharList list = tuple.toList();
            assertEquals(3, list.size());
            assertEquals('A', list.get(0));
            assertEquals('B', list.get(1));
            assertEquals('C', list.get(2));
        }

        @Test
        void toList_preservesElements() {
            CharTuple3 tuple = CharTuple.of('A', 'B', 'C');
            CharList list = tuple.toList();
            assertNotNull(list);
            assertEquals(3, list.size());
            assertEquals('A', list.get(0));
            assertEquals('B', list.get(1));
            assertEquals('C', list.get(2));
        }

        @Test
        void toList_singleton_preservesSizeAndOrder_uppercase() {
            CharTuple1 tuple = CharTuple.of('A');
            CharList list = tuple.toList();
            assertEquals(1, list.size());
            assertEquals('A', list.get(0));
        }

        @Test
        void toList_concreteEmptyTuple_returnsEmptyList() {
            var tuple = assertInstanceOf(CharTuple0.class, CharTuple.from(new char[0]));
            CharList list = tuple.toList();
            assertEquals(0, list.size());
        }

        @Test
        void toList_singleton_preservesSizeAndOrder() {
            CharTuple1 tuple = CharTuple.of('a');
            CharList list = tuple.toList();
            assertEquals(1, list.size());
            assertEquals('a', list.get(0));
        }

        @Test
        void toList_triple_preservesSizeAndOrder() {
            CharTuple3 tuple = CharTuple.of('a', 'b', 'c');
            CharList list = tuple.toList();
            assertEquals(3, list.size());
            assertEquals('a', list.get(0));
            assertEquals('b', list.get(1));
            assertEquals('c', list.get(2));
        }

        @Test
        void toList_aritiesFourToNine_preservesSizeAndOrder() {
            CharTuple4 tuple4 = CharTuple.of('a', 'b', 'c', 'd');
            CharList list4 = tuple4.toList();
            assertEquals(4, list4.size());
            assertEquals('d', list4.get(3));

            CharTuple9 tuple9 = CharTuple.of('a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i');
            CharList list9 = tuple9.toList();
            assertEquals(9, list9.size());
            assertEquals('i', list9.get(8));
        }

        @Test
        void toList_concreteEmptyTuple_returnsEmptyList_isEmpty() {
            var tuple = assertInstanceOf(CharTuple0.class, CharTuple.from(new char[0]));
            CharList list = tuple.toList();
            assertNotNull(list);
            assertTrue(list.isEmpty());
        }

        @Test
        void toList_singleton_preservesSizeAndOrder_nonNullResult() {
            CharTuple1 tuple = CharTuple.of('A');
            CharList list = tuple.toList();
            assertNotNull(list);
            assertEquals(1, list.size());
            assertEquals('A', list.get(0));
        }

        @Test
        void toList_pair_preservesSize() {
            CharTuple2 tuple = CharTuple.of('A', 'B');
            CharList list = tuple.toList();
            assertNotNull(list);
            assertEquals(2, list.size());
        }
    }

    @Nested
    class ForEachTests {

        @ParameterizedTest(name = "one callback per component at arity {0}")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void forEach_callsConsumerOncePerComponent(int arity) {
            CharTuple<?> tuple = createWithOf(sampleValues(arity));
            List<Integer> count = new ArrayList<>();
            tuple.forEach(v -> count.add(1));
            assertEquals(arity, count.size());
        }

        @ParameterizedTest(name = "collects {0}")
        @MethodSource("collectsInputs")
        void forEach_collectsEveryComponent(char[] input) {
            CharTuple<?> tuple = createWithOf(input);
            List<Character> values = new ArrayList<>();
            tuple.forEach(values::add);
            assertEquals(input.length, values.size());
        }

        private static java.util.stream.Stream<char[]> collectsInputs() {
            return java.util.stream.Stream.of(new char[] { 'A', 'B', 'C' }, new char[] { 'A', 'B', 'C', 'D' }, new char[] { 'A', 'B', 'C', 'D', 'E' },
                    new char[] { 'A', 'B', 'C', 'D', 'E', 'F' }, new char[] { 'A', 'B', 'C', 'D', 'E', 'F', 'G' },
                    new char[] { 'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H' }, new char[] { 'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I' });
        }

        @Test
        void forEach_concreteEmptyTuple_skipsConsumer_counter() {
            var tuple = assertInstanceOf(CharTuple0.class, CharTuple.from(new char[0]));
            AtomicInteger count = new AtomicInteger(0);
            tuple.forEach(c -> count.incrementAndGet());
            assertEquals(0, count.get());
        }

        @Test
        void forEach_pair_collectsComponentsInOrder_methodReference() {
            CharTuple2 tuple = CharTuple.of('A', 'B');
            List<Character> visited = new ArrayList<>();
            tuple.forEach(visited::add);
            assertEquals(2, visited.size());
            assertEquals('A', visited.get(0));
            assertEquals('B', visited.get(1));
        }

        @Test
        void forEach_triple_collectsComponentsInOrder() {
            CharTuple3 tuple = CharTuple.of('X', 'Y', 'Z');
            List<Character> visited = new ArrayList<>();
            tuple.forEach(visited::add);
            assertEquals(3, visited.size());
            assertEquals('X', visited.get(0));
            assertEquals('Y', visited.get(1));
            assertEquals('Z', visited.get(2));
        }

        @Test
        void forEach_withException() {
            CharTuple2 tuple = CharTuple.of('A', 'B');
            assertThrows(RuntimeException.class, () -> {
                tuple.forEach(c -> {
                    if (c == 'B') {
                        throw new RuntimeException("test exception");
                    }
                });
            });
        }

        @Test
        void forEach_concreteEmptyTuple_skipsConsumer() {
            var tuple = assertInstanceOf(CharTuple0.class, CharTuple.from(new char[0]));
            List<Character> result = new ArrayList<>();
            tuple.forEach(i -> result.add(i));
            assertEquals(0, result.size());
        }

        @Test
        void forEach_singleton_visitsComponentsInOrder() {
            CharTuple1 tuple = CharTuple.of('a');
            List<Character> result = new ArrayList<>();
            tuple.forEach(i -> result.add(i));
            assertEquals(1, result.size());
            assertEquals(Character.valueOf('a'), result.get(0));
        }

        @Test
        void forEach_pair_visitsComponentsInOrder() {
            CharTuple2 tuple = CharTuple.of('x', 'y');
            List<Character> result = new ArrayList<>();
            tuple.forEach(i -> result.add(i));
            assertEquals(2, result.size());
            assertEquals(Character.valueOf('x'), result.get(0));
            assertEquals(Character.valueOf('y'), result.get(1));
        }

        @Test
        void forEach_triple_visitsComponentsInOrder() {
            CharTuple3 tuple = CharTuple.of('a', 'b', 'c');
            List<Character> result = new ArrayList<>();
            tuple.forEach(i -> result.add(i));
            assertEquals(3, result.size());
            assertEquals(Character.valueOf('a'), result.get(0));
            assertEquals(Character.valueOf('b'), result.get(1));
            assertEquals(Character.valueOf('c'), result.get(2));
        }

        @Test
        void forEach_triple_visitsComponentsInOrder_boxedComponents() {
            CharTuple3 tuple = CharTuple.of('x', 'y', 'z');
            List<Character> result = new ArrayList<>();
            tuple.forEach(i -> result.add(i));
            assertEquals(3, result.size());
            assertEquals(Character.valueOf('z'), result.get(2));
        }

        @Test
        void forEach_fourComponents_visitsComponentsInOrder() {
            CharTuple4 tuple = CharTuple.of('a', 'b', 'c', 'd');
            List<Character> result = new ArrayList<>();
            tuple.forEach(i -> result.add(i));
            assertEquals(4, result.size());
            assertEquals(Character.valueOf('d'), result.get(3));
        }

        @Test
        void forEach_concreteEmptyTuple_skipsConsumer_methodReference() {
            var tuple = assertInstanceOf(CharTuple0.class, CharTuple.from(new char[0]));
            List<Character> collected = new ArrayList<>();
            tuple.forEach(collected::add);
            assertTrue(collected.isEmpty());
        }

        @Test
        void forEach_singleton_collectsComponentsInOrder() {
            CharTuple1 tuple = CharTuple.of('A');
            List<Character> collected = new ArrayList<>();
            tuple.forEach(collected::add);
            assertEquals(1, collected.size());
            assertEquals('A', collected.get(0));
        }

        @Test
        void forEach_pair_collectsComponentsInOrder_uppercase() {
            CharTuple2 tuple = CharTuple.of('A', 'B');
            List<Character> values = new ArrayList<>();
            tuple.forEach(values::add);
            assertEquals(2, values.size());
            assertEquals('A', values.get(0));
            assertEquals('B', values.get(1));
        }

        @Test
        void forEach_pair_collectsComponentsInOrder() {
            CharTuple2 tuple = CharTuple.of('A', 'B');
            List<Character> collected = new ArrayList<>();
            tuple.forEach(collected::add);
            assertEquals(2, collected.size());
            assertEquals('A', collected.get(0));
            assertEquals('B', collected.get(1));
        }
    }

    @Nested
    class StreamTests {

        @Test
        void stream_concreteEmptyTuple_sumsComponents() {
            var tuple = assertInstanceOf(CharTuple0.class, CharTuple.from(new char[0]));
            int sum = tuple.stream().sum();
            assertEquals(0, sum);
        }

        @Test
        void stream_triple_sumsComponents_inlineStream() {
            CharTuple3 tuple = CharTuple.of('A', 'B', 'C'); // 65 + 66 + 67 = 198
            int sum = tuple.stream().sum();
            assertEquals(198, sum);
        }

        @Test
        void stream_triple_sumsComponents_uppercase() {
            CharTuple3 tuple = CharTuple.of('A', 'B', 'C');
            int sum = tuple.stream().sum();
            assertEquals('A' + 'B' + 'C', sum);
        }

        @Test
        void stream_visitsElements() {
            CharTuple.CharTuple3 tuple = CharTuple.of('a', 'b', 'c');
            long count = tuple.stream().count();

            assertEquals(3, count);
        }

        @Test
        void stream_concreteEmptyTuple_countsComponents() {
            var tuple = assertInstanceOf(CharTuple0.class, CharTuple.from(new char[0]));
            CharStream stream = tuple.stream();
            assertEquals(0, stream.count());
        }

        @Test
        void stream_singleton_sumsComponents() {
            CharTuple1 tuple = CharTuple.of('a');
            CharStream stream = tuple.stream();
            assertEquals(97, stream.sum());
        }

        @Test
        void stream_triple_sumsComponents() {
            CharTuple3 tuple = CharTuple.of('a', 'b', 'c');
            CharStream stream = tuple.stream();
            assertEquals(294, stream.sum());
        }

        @Test
        void stream_aritiesFourToNine_sumsComponents() {
            CharTuple4 tuple4 = CharTuple.of('a', 'b', 'c', 'd');
            assertEquals(394, tuple4.stream().sum());

            CharTuple9 tuple9 = CharTuple.of('a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i');
            assertEquals(909, tuple9.stream().sum());
        }

        @Test
        void stream_concreteEmptyTuple_countsComponents_inlineStream() {
            var tuple = assertInstanceOf(CharTuple0.class, CharTuple.from(new char[0]));
            long count = tuple.stream().count();
            assertEquals(0, count);
        }

        @Test
        void stream_singleton_sumsComponents_inlineStream() {
            CharTuple1 tuple = CharTuple.of('A');
            int sum = tuple.stream().sum();
            assertEquals('A', sum);
        }

        @Test
        void stream_pair_countsComponents() {
            CharTuple2 tuple = CharTuple.of('A', 'B');
            long count = tuple.stream().count();
            assertEquals(2, count);
        }
    }

    @Nested
    class AcceptTests {

        @Test
        void accept_pair_passesComponentsInOrder_uppercase() {
            CharTuple2 tuple = CharTuple.of('A', 'B');
            List<Character> captured = new ArrayList<>();
            tuple.accept((a, b) -> {
                captured.add(a);
                captured.add(b);
            });
            assertEquals(2, captured.size());
            assertEquals('A', captured.get(0));
            assertEquals('B', captured.get(1));
        }

        @Test
        void accept_triple_passesComponentsInOrder_uppercase() {
            CharTuple3 tuple = CharTuple.of('A', 'B', 'C');
            List<Character> captured = new ArrayList<>();
            tuple.accept((a, b, c) -> {
                captured.add(a);
                captured.add(b);
                captured.add(c);
            });
            assertEquals(3, captured.size());
            assertEquals('A', captured.get(0));
            assertEquals('B', captured.get(1));
            assertEquals('C', captured.get(2));
        }

        @Test
        void accept_triple_passesTupleToConsumer() {
            CharTuple3 tuple = CharTuple.of('a', 'b', 'c');
            List<Character> result = new ArrayList<>();
            tuple.accept(t -> {
                result.add(t._1);
                result.add(t._2);
                result.add(t._3);
            });
            assertEquals(3, result.size());
            assertEquals(Character.valueOf('a'), result.get(0));
            assertEquals(Character.valueOf('b'), result.get(1));
            assertEquals(Character.valueOf('c'), result.get(2));
        }

        @Test
        void accept_pair_invokesConsumerOnce() {
            CharTuple.CharTuple2 tuple = CharTuple.of('a', 'b');
            List<Integer> count = new ArrayList<>();
            tuple.accept((a, b) -> count.add(1));
            assertEquals(1, count.size());
        }

        @Test
        void accept_triple_invokesConsumerOnce() {
            CharTuple.CharTuple3 tuple = CharTuple.of('a', 'b', 'c');
            List<Integer> count = new ArrayList<>();
            tuple.accept((a, b, c) -> count.add(1));
            assertEquals(1, count.size());
        }

        @Test
        void accept_pair_combinesComponentsInConsumer() {
            CharTuple2 tuple = CharTuple.of('A', 'B');
            List<String> results = new ArrayList<>();
            tuple.accept((a, b) -> results.add("" + a + b));
            assertEquals(1, results.size());
            assertEquals("AB", results.get(0));
        }

        @Test
        void accept_pair_passesComponentsInOrder() {
            CharTuple2 tuple = CharTuple.of('A', 'B');
            List<Character> collected = new ArrayList<>();
            tuple.accept((a, b) -> {
                collected.add(a);
                collected.add(b);
            });
            assertEquals(2, collected.size());
            assertEquals('A', collected.get(0));
            assertEquals('B', collected.get(1));
        }

        @Test
        void accept_pair_passesComponentsInOrder_boxedComponents() {
            CharTuple2 tuple = CharTuple.of('c', 'd');
            List<Character> result = new ArrayList<>();
            tuple.accept((a, b) -> {
                result.add(a);
                result.add(b);
            });
            assertEquals(2, result.size());
            assertEquals(Character.valueOf('c'), result.get(0));
            assertEquals(Character.valueOf('d'), result.get(1));
        }

        @Test
        void accept_triple_combinesComponentsInConsumer() {
            CharTuple3 tuple = CharTuple.of('A', 'B', 'C');
            List<String> results = new ArrayList<>();
            tuple.accept((a, b, c) -> results.add("" + a + b + c));
            assertEquals(1, results.size());
            assertEquals("ABC", results.get(0));
        }

        @Test
        void accept_triple_passesComponentsInOrder() {
            CharTuple3 tuple = CharTuple.of('A', 'B', 'C');
            List<Character> collected = new ArrayList<>();
            tuple.accept((a, b, c) -> {
                collected.add(a);
                collected.add(b);
                collected.add(c);
            });
            assertEquals(3, collected.size());
        }

        @Test
        void accept_triple_passesComponentsInOrder_boxedComponents() {
            CharTuple3 tuple = CharTuple.of('a', 'b', 'c');
            List<Character> result = new ArrayList<>();
            tuple.accept((a, b, c) -> {
                result.add(a);
                result.add(b);
                result.add(c);
            });
            assertEquals(3, result.size());
            assertEquals(Character.valueOf('a'), result.get(0));
            assertEquals(Character.valueOf('b'), result.get(1));
            assertEquals(Character.valueOf('c'), result.get(2));
        }
    }

    @Nested
    class MapTests {

        @Test
        void map_pair_returnsConstantFromMapper() {
            CharTuple.CharTuple2 tuple = CharTuple.of('a', 'b');
            String result = tuple.map((a, b) -> "test");
            assertEquals("test", result);
        }

        @Test
        void map_triple_returnsConstantFromMapper() {
            CharTuple.CharTuple3 tuple = CharTuple.of('a', 'b', 'c');
            String result = tuple.map((a, b, c) -> "test");
            assertEquals("test", result);
        }

        @Test
        void callbackNullGuards_andNullMapResult() {
            CharTuple.CharTuple2 tuple2 = CharTuple.of('a', 'b');

            assertThrows(IllegalArgumentException.class, () -> tuple2.forEach(null));
            assertThrows(IllegalArgumentException.class, () -> tuple2.accept((Throwables.CharBiConsumer<RuntimeException>) null));
            assertThrows(IllegalArgumentException.class, () -> tuple2.map((Throwables.CharBiFunction<String, RuntimeException>) null));
            assertThrows(IllegalArgumentException.class, () -> tuple2.filter((Throwables.CharBiPredicate<RuntimeException>) null));

            Object mapped = tuple2.map((a, b) -> null);
            assertEquals(null, mapped);
        }

        @Test
        void map_triple_formatsComponents() {
            CharTuple3 tuple = CharTuple.of('a', 'b', 'c');
            String result = tuple.map(t -> "" + t._1 + t._2 + t._3);
            assertEquals("abc", result);
        }

        @Test
        void map_pair_formatsComponents_uppercase() {
            CharTuple2 tuple = CharTuple.of('A', 'B');
            String result = tuple.map((a, b) -> "" + a + b);
            assertEquals("AB", result);
        }

        @Test
        void map_pair_formatsComponents() {
            CharTuple2 tuple = CharTuple.of('c', 'd');
            String result = tuple.map((a, b) -> String.valueOf(a) + String.valueOf(b));
            assertEquals("cd", result);
        }

        @Test
        void map_triple_formatsComponents_uppercase() {
            CharTuple3 tuple = CharTuple.of('A', 'B', 'C');
            String result = tuple.map((a, b, c) -> "" + a + b + c);
            assertEquals("ABC", result);
        }

        @Test
        void map_triple_formatsComponents_lowercase() {
            CharTuple3 tuple = CharTuple.of('a', 'b', 'c');
            String result = tuple.map((a, b, c) -> String.valueOf(a) + String.valueOf(b) + String.valueOf(c));
            assertEquals("abc", result);
        }
    }

    @Nested
    class FilterTests {

        @Test
        void filter_pair_keepsOnlyMatchingValues() {
            CharTuple.CharTuple2 tuple = CharTuple.of('a', 'b');
            assertTrue(tuple.filter((a, b) -> true).isPresent());
            assertFalse(tuple.filter((a, b) -> false).isPresent());
        }

        @Test
        void filter_triple_keepsOnlyMatchingValues() {
            CharTuple.CharTuple3 tuple = CharTuple.of('a', 'b', 'c');
            assertTrue(tuple.filter((a, b, c) -> true).isPresent());
            assertFalse(tuple.filter((a, b, c) -> false).isPresent());
        }

        @Test
        void filter_pair_nonMatchReturnsEmpty_ascendingOrder() {
            CharTuple2 tuple = CharTuple.of('Z', 'A');
            Optional<CharTuple2> result = tuple.filter((a, b) -> a < b);
            assertFalse(result.isPresent());
        }

        @Test
        void filter_triple_matchReturnsPresentValue_ascendingOrder() {
            CharTuple3 tuple = CharTuple.of('A', 'B', 'C');
            Optional<CharTuple3> result = tuple.filter((a, b, c) -> a < b && b < c);
            assertTrue(result.isPresent());
            assertEquals(tuple, result.get());
        }

        @Test
        void filter_triple_matchReturnsPresentValue() {
            CharTuple3 tuple = CharTuple.of('a', 'b', 'c');
            var result = tuple.filter(t -> t._1 == 'a');
            assertTrue(result.isPresent());
            assertEquals(tuple, result.get());
        }

        @Test
        void filter_triple_nonMatchReturnsEmpty_tupleCallback() {
            CharTuple3 tuple = CharTuple.of('a', 'b', 'c');
            var result = tuple.filter(t -> t._1 == 'z');
            assertFalse(result.isPresent());
        }

        @Test
        void filter_pair_matchReturnsPresentValue_ascendingOrder() {
            CharTuple2 tuple = CharTuple.of('A', 'B');
            Optional<CharTuple2> result = tuple.filter((a, b) -> a < b);
            assertTrue(result.isPresent());
            assertEquals(tuple, result.get());
        }

        @Test
        void filter_descendingPair_rejectsIncreasingOrderPredicate() {
            CharTuple2 tuple = CharTuple.of('B', 'A');
            Optional<CharTuple2> result = tuple.filter((a, b) -> a < b);
            assertFalse(result.isPresent());
        }

        @Test
        void filter_pair_nonMatchReturnsEmpty() {
            CharTuple2 tuple = CharTuple.of('A', 'B');
            Optional<CharTuple2> result = tuple.filter((a, b) -> a > b);
            assertFalse(result.isPresent());
        }

        @Test
        void filter_pair_nonMatchReturnsEmpty_descendingOrder() {
            CharTuple2 tuple = CharTuple.of('c', 'd');
            var result = tuple.filter((a, b) -> a > b);
            assertFalse(result.isPresent());
        }

        @Test
        void filter_pair_matchReturnsPresentValue() {
            CharTuple2 tuple = CharTuple.of('c', 'd');
            var result = tuple.filter((a, b) -> a < b);
            assertTrue(result.isPresent());
            assertEquals(tuple, result.get());
        }

        @Test
        void filter_triple_matchReturnsPresentValue_uppercase() {
            CharTuple3 tuple = CharTuple.of('A', 'B', 'C');
            Optional<CharTuple3> result = tuple.filter((a, b, c) -> a < b && b < c);
            assertTrue(result.isPresent());
        }

        @Test
        void filter_triple_nonMatchReturnsEmpty_ascendingOrder() {
            CharTuple3 tuple = CharTuple.of('C', 'B', 'A');
            Optional<CharTuple3> result = tuple.filter((a, b, c) -> a < b && b < c);
            assertFalse(result.isPresent());
        }

        @Test
        void filter_triple_nonMatchReturnsEmpty() {
            CharTuple3 tuple = CharTuple.of('A', 'B', 'C');
            Optional<CharTuple3> result = tuple.filter((a, b, c) -> a > c);
            assertFalse(result.isPresent());
        }

        @Test
        void filter_triple_nonMatchReturnsEmpty_firstGreaterThanThird() {
            CharTuple3 tuple = CharTuple.of('a', 'b', 'c');
            var result = tuple.filter((a, b, c) -> a > c);
            assertFalse(result.isPresent());
        }

        @Test
        void filter_triple_matchReturnsPresentValue_lowercase() {
            CharTuple3 tuple = CharTuple.of('a', 'b', 'c');
            var result = tuple.filter((a, b, c) -> a < b && b < c);
            assertTrue(result.isPresent());
            assertEquals(tuple, result.get());
        }
    }

    @Nested
    class ToOptionalTests {

        @Test
        void toOptional_wrapsValue() {
            CharTuple3 tuple = CharTuple.of('a', 'b', 'c');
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
            char[] values = sampleValues(arity);
            CharTuple<?> first = createWithOf(values);
            CharTuple<?> second = createWithOf(values);

            assertEquals(first.hashCode(), second.hashCode());
        }

        @Test
        void hashCode_consistency() {
            CharTuple3 tuple = CharTuple.of('A', 'B', 'C');
            int hash1 = tuple.hashCode();
            int hash2 = tuple.hashCode();
            assertEquals(hash1, hash2);
        }

        @Test
        void hashCode_differentValues() {
            CharTuple2 tuple1 = CharTuple.of('A', 'B');
            CharTuple2 tuple2 = CharTuple.of('X', 'Y');
            assertNotEquals(tuple1.hashCode(), tuple2.hashCode());
        }

        @Test
        void hashCode_concreteEmptyTuple_matchesExpectedHash() {
            var tuple = assertInstanceOf(CharTuple0.class, CharTuple.from(new char[0]));
            assertEquals(1, tuple.hashCode());
        }

        @Test
        void hashCode_matchesValueContract() {
            CharTuple.CharTuple3 tuple1 = CharTuple.of('x', 'y', 'z');
            CharTuple.CharTuple3 tuple2 = CharTuple.of('x', 'y', 'z');
            CharTuple.CharTuple3 tuple3 = CharTuple.of('a', 'b', 'c');

            assertEquals(tuple1.hashCode(), tuple2.hashCode());
            assertNotEquals(tuple1.hashCode(), tuple3.hashCode());
        }

        @Test
        void hashCode_singleton_equalValuesHaveEqualHashes_uppercase() {
            CharTuple1 tuple1 = CharTuple.of('A');
            CharTuple1 tuple2 = CharTuple.of('A');
            CharTuple1 tuple3 = CharTuple.of('B');

            assertEquals(tuple1.hashCode(), tuple2.hashCode());
            assertEquals(31 + 65, tuple1.hashCode()); // 31 + ASCII value of 'A'
            assertEquals(31 + 66, tuple3.hashCode()); // 31 + ASCII value of 'B'
        }

        @Test
        void hashCode_singleton_equalValuesHaveEqualHashes() {
            CharTuple1 tuple1 = CharTuple.of('A');
            CharTuple1 tuple2 = CharTuple.of('A');
            assertEquals(tuple1.hashCode(), tuple2.hashCode());
        }

        @Test
        void hashCode_pair_equalValuesHaveEqualHashes() {
            CharTuple2 tuple1 = CharTuple.of('A', 'B');
            CharTuple2 tuple2 = CharTuple.of('A', 'B');
            assertEquals(tuple1.hashCode(), tuple2.hashCode());
        }

        @Test
        void hashCode_triple_equalValuesHaveEqualHashes() {
            CharTuple3 tuple1 = CharTuple.of('A', 'B', 'C');
            CharTuple3 tuple2 = CharTuple.of('A', 'B', 'C');
            assertEquals(tuple1.hashCode(), tuple2.hashCode());
        }
    }

    @Nested
    class EqualsTests {

        @Test
        void reorderedElementsCanCollideWithoutComparingEqual() {
            final CharTuple3 first = CharTuple.of('B', 'A', 'a');
            final CharTuple3 rotated = CharTuple.of('A', 'a', 'B');

            assertEquals(first.hashCode(), rotated.hashCode());
            assertNotEquals(first, rotated);
            assertNotEquals(rotated, first);
        }

        @ParameterizedTest(name = "arity {0}: equality value contract")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void equals_allArities_obeysValueContract(int arity) {
            char[] values = new char[arity];
            for (int i = 0; i < arity; i++) {
                values[i] = (char) (i + 1);
            }
            CharTuple<?> tuple = CharTuple.from(values);
            // A separately constructed empty value verifies equality independently of the factory singleton.
            CharTuple<?> equal = arity == 0 ? new CharTuple.CharTuple0() : CharTuple.from(values.clone());
            assertNotSame(tuple, equal);
            assertTrue(tuple.equals(tuple));
            assertTrue(tuple.equals(equal));
            assertTrue(equal.equals(tuple));
            CharTuple<?> third = arity == 0 ? new CharTuple.CharTuple0() : CharTuple.from(values.clone());
            assertNotSame(equal, third);
            assertTrue(equal.equals(third));
            assertTrue(tuple.equals(third), "equality must be transitive");
            assertEquals(tuple.hashCode(), equal.hashCode());
            assertFalse(tuple.equals(null));
            assertFalse(tuple.equals(new Object()));

            for (int i = 0; i < arity; i++) {
                char[] changed = values.clone();
                changed[i] = (char) 100;
                CharTuple<?> different = CharTuple.from(changed);
                assertFalse(tuple.equals(different), "component " + i);
                assertFalse(different.equals(tuple), "component " + i);
            }

            for (int otherArity = 0; otherArity <= 9; otherArity++) {
                if (otherArity != arity) {
                    CharTuple<?> differentArity = CharTuple.from(java.util.Arrays.copyOf(values, otherArity));
                    assertFalse(tuple.equals(differentArity), "different arity " + otherArity);
                    assertFalse(differentArity.equals(tuple), "reverse comparison with arity " + otherArity);
                }
            }
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("equalityCases")
        void equals_inputCases_comparesValuesAndTypes(String scenario, CharTuple<?> tuple, Object other, boolean expected) {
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
            char[] base = { 'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i' };
            CharTuple9 t = CharTuple.of(base[0], base[1], base[2], base[3], base[4], base[5], base[6], base[7], base[8]);
            for (int i = 0; i < 9; i++) {
                char[] diff = base.clone();
                diff[i] = (char) (diff[i] + 1);
                CharTuple9 other = CharTuple.of(diff[0], diff[1], diff[2], diff[3], diff[4], diff[5], diff[6], diff[7], diff[8]);
                assertNotEquals(t, other, "field _" + (i + 1) + " should affect equals");
                assertNotEquals(t.hashCode(), other.hashCode(), "field _" + (i + 1) + " should affect hashCode");
            }
        }

        private static java.util.stream.Stream<Arguments> equalityCases() {
            return java.util.stream.Stream.of(Arguments.of("of('a') versus of('a')", CharTuple.of('a'), CharTuple.of('a'), true),
                    Arguments.of("of('a') versus of('z')", CharTuple.of('a'), CharTuple.of('z'), false),
                    Arguments.of("of('A') versus \"not a tuple\"", CharTuple.of('A'), "not a tuple", false),
                    Arguments.of("of('A') versus of('A', 'B')", CharTuple.of('A'), CharTuple.of('A', 'B'), false),
                    Arguments.of("of('A') versus of('A')", CharTuple.of('A'), CharTuple.of('A'), true),
                    Arguments.of("of('A') versus of('B')", CharTuple.of('A'), CharTuple.of('B'), false),
                    Arguments.of("of('A') versus null", CharTuple.of('A'), null, false),
                    Arguments.of("of('a', 'b') versus of('a', 'b')", CharTuple.of('a', 'b'), CharTuple.of('a', 'b'), true),
                    Arguments.of("of('a', 'b') versus of('a', 'c')", CharTuple.of('a', 'b'), CharTuple.of('a', 'c'), false),
                    Arguments.of("of('A', 'B') versus \"AB\"", CharTuple.of('A', 'B'), "AB", false),
                    Arguments.of("of('A', 'B') versus of('A', 'B', 'C')", CharTuple.of('A', 'B'), CharTuple.of('A', 'B', 'C'), false),
                    Arguments.of("of('A', 'B') versus of('A', 'B')", CharTuple.of('A', 'B'), CharTuple.of('A', 'B'), true),
                    Arguments.of("of('A', 'B') versus of('B', 'A')", CharTuple.of('A', 'B'), CharTuple.of('B', 'A'), false),
                    Arguments.of("of('A', 'B') versus of('X', 'Y')", CharTuple.of('A', 'B'), CharTuple.of('X', 'Y'), false),
                    Arguments.of("of('A', 'B') versus null", CharTuple.of('A', 'B'), null, false),
                    Arguments.of("of('a', 'b', 'c') versus \"not a tuple\"", CharTuple.of('a', 'b', 'c'), "not a tuple", false),
                    Arguments.of("of('a', 'b', 'c') versus of('a', 'b', 'c')", CharTuple.of('a', 'b', 'c'), CharTuple.of('a', 'b', 'c'), true),
                    Arguments.of("of('a', 'b', 'c') versus of('a', 'b', 'd')", CharTuple.of('a', 'b', 'c'), CharTuple.of('a', 'b', 'd'), false),
                    Arguments.of("of('a', 'b', 'c') versus null", CharTuple.of('a', 'b', 'c'), null, false),
                    Arguments.of("of('A', 'B', 'C') versus of('A', 'B', 'C')", CharTuple.of('A', 'B', 'C'), CharTuple.of('A', 'B', 'C'), true),
                    Arguments.of("of('A', 'B', 'C') versus of('A', 'B', 'D')", CharTuple.of('A', 'B', 'C'), CharTuple.of('A', 'B', 'D'), false),
                    Arguments.of("of('A', 'B', 'C') versus of('C', 'B', 'A')", CharTuple.of('A', 'B', 'C'), CharTuple.of('C', 'B', 'A'), false),
                    Arguments.of("of('x', 'y', 'z') versus of('a', 'b', 'c')", CharTuple.of('x', 'y', 'z'), CharTuple.of('a', 'b', 'c'), false),
                    Arguments.of("of('x', 'y', 'z') versus of('x', 'y', 'z')", CharTuple.of('x', 'y', 'z'), CharTuple.of('x', 'y', 'z'), true),
                    Arguments.of("of('x', 'y', 'z') versus null", CharTuple.of('x', 'y', 'z'), null, false),
                    Arguments.of("of('a', 'b', 'c', 'd') versus \"not a tuple\"", CharTuple.of('a', 'b', 'c', 'd'), "not a tuple", false),
                    Arguments.of("of('a', 'b', 'c', 'd') versus \"tuple4\"", CharTuple.of('a', 'b', 'c', 'd'), "tuple4", false),
                    Arguments.of("of('a', 'b', 'c', 'd') versus of('a', 'b', 'c', 'd')", CharTuple.of('a', 'b', 'c', 'd'), CharTuple.of('a', 'b', 'c', 'd'),
                            true),
                    Arguments.of("of('a', 'b', 'c', 'd') versus of('a', 'b', 'c', 'z')", CharTuple.of('a', 'b', 'c', 'd'), CharTuple.of('a', 'b', 'c', 'z'),
                            false),
                    Arguments.of("of('a', 'b', 'c', 'd', 'e') versus \"not a tuple\"", CharTuple.of('a', 'b', 'c', 'd', 'e'), "not a tuple", false),
                    Arguments.of("of('a', 'b', 'c', 'd', 'e') versus \"tuple5\"", CharTuple.of('a', 'b', 'c', 'd', 'e'), "tuple5", false),
                    Arguments.of("of('a', 'b', 'c', 'd', 'e') versus of('a', 'b', 'c', 'd', 'e')", CharTuple.of('a', 'b', 'c', 'd', 'e'),
                            CharTuple.of('a', 'b', 'c', 'd', 'e'), true),
                    Arguments.of("of('a', 'b', 'c', 'd', 'e') versus of('a', 'b', 'c', 'd', 'z')", CharTuple.of('a', 'b', 'c', 'd', 'e'),
                            CharTuple.of('a', 'b', 'c', 'd', 'z'), false),
                    Arguments.of("of('a', 'b', 'c', 'd', 'e', 'f') versus \"not a tuple\"", CharTuple.of('a', 'b', 'c', 'd', 'e', 'f'), "not a tuple", false),
                    Arguments.of("of('a', 'b', 'c', 'd', 'e', 'f') versus \"tuple6\"", CharTuple.of('a', 'b', 'c', 'd', 'e', 'f'), "tuple6", false),
                    Arguments.of("of('a', 'b', 'c', 'd', 'e', 'f') versus of('a', 'b', 'c', 'd', 'e', 'f')", CharTuple.of('a', 'b', 'c', 'd', 'e', 'f'),
                            CharTuple.of('a', 'b', 'c', 'd', 'e', 'f'), true),
                    Arguments.of("of('a', 'b', 'c', 'd', 'e', 'f') versus of('a', 'b', 'c', 'd', 'e', 'z')", CharTuple.of('a', 'b', 'c', 'd', 'e', 'f'),
                            CharTuple.of('a', 'b', 'c', 'd', 'e', 'z'), false),
                    Arguments.of("of('a', 'b', 'c', 'd', 'e', 'f', 'g') versus \"not a tuple\"", CharTuple.of('a', 'b', 'c', 'd', 'e', 'f', 'g'), "not a tuple",
                            false),
                    Arguments.of("of('a', 'b', 'c', 'd', 'e', 'f', 'g') versus \"tuple\"", CharTuple.of('a', 'b', 'c', 'd', 'e', 'f', 'g'), "tuple", false),
                    Arguments.of("of('a', 'b', 'c', 'd', 'e', 'f', 'g') versus \"tuple7\"", CharTuple.of('a', 'b', 'c', 'd', 'e', 'f', 'g'), "tuple7", false),
                    Arguments.of("of('a', 'b', 'c', 'd', 'e', 'f', 'g') versus of('a', 'b', 'c', 'd', 'e', 'f', 'g')",
                            CharTuple.of('a', 'b', 'c', 'd', 'e', 'f', 'g'), CharTuple.of('a', 'b', 'c', 'd', 'e', 'f', 'g'), true),
                    Arguments.of("of('a', 'b', 'c', 'd', 'e', 'f', 'g') versus of('a', 'b', 'c', 'd', 'e', 'f', 'x')",
                            CharTuple.of('a', 'b', 'c', 'd', 'e', 'f', 'g'), CharTuple.of('a', 'b', 'c', 'd', 'e', 'f', 'x'), false),
                    Arguments.of("of('a', 'b', 'c', 'd', 'e', 'f', 'g') versus of('a', 'b', 'c', 'd', 'e', 'f', 'z')",
                            CharTuple.of('a', 'b', 'c', 'd', 'e', 'f', 'g'), CharTuple.of('a', 'b', 'c', 'd', 'e', 'f', 'z'), false),
                    Arguments.of("of('a', 'b', 'c', 'd', 'e', 'f', 'g', 'h') versus \"not a tuple\"", CharTuple.of('a', 'b', 'c', 'd', 'e', 'f', 'g', 'h'),
                            "not a tuple", false),
                    Arguments.of("of('a', 'b', 'c', 'd', 'e', 'f', 'g', 'h') versus \"tuple\"", CharTuple.of('a', 'b', 'c', 'd', 'e', 'f', 'g', 'h'), "tuple",
                            false),
                    Arguments.of("of('a', 'b', 'c', 'd', 'e', 'f', 'g', 'h') versus \"tuple8\"", CharTuple.of('a', 'b', 'c', 'd', 'e', 'f', 'g', 'h'), "tuple8",
                            false),
                    Arguments.of("of('a', 'b', 'c', 'd', 'e', 'f', 'g', 'h') versus of('a', 'b', 'c', 'd', 'e', 'f', 'g', 'h')",
                            CharTuple.of('a', 'b', 'c', 'd', 'e', 'f', 'g', 'h'), CharTuple.of('a', 'b', 'c', 'd', 'e', 'f', 'g', 'h'), true),
                    Arguments.of("of('a', 'b', 'c', 'd', 'e', 'f', 'g', 'h') versus of('a', 'b', 'c', 'd', 'e', 'f', 'g', 'x')",
                            CharTuple.of('a', 'b', 'c', 'd', 'e', 'f', 'g', 'h'), CharTuple.of('a', 'b', 'c', 'd', 'e', 'f', 'g', 'x'), false),
                    Arguments.of("of('a', 'b', 'c', 'd', 'e', 'f', 'g', 'h') versus of('a', 'b', 'c', 'd', 'e', 'f', 'g', 'z')",
                            CharTuple.of('a', 'b', 'c', 'd', 'e', 'f', 'g', 'h'), CharTuple.of('a', 'b', 'c', 'd', 'e', 'f', 'g', 'z'), false),
                    Arguments.of("of('a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i') versus \"not a tuple\"",
                            CharTuple.of('a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i'), "not a tuple", false),
                    Arguments.of("of('a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i') versus \"tuple\"", CharTuple.of('a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i'),
                            "tuple", false),
                    Arguments.of("of('a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i') versus \"tuple9\"", CharTuple.of('a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i'),
                            "tuple9", false),
                    Arguments.of("of('a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i') versus of('a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i')",
                            CharTuple.of('a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i'), CharTuple.of('a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i'), true),
                    Arguments.of("of('a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i') versus of('a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'x')",
                            CharTuple.of('a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i'), CharTuple.of('a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'x'), false),
                    Arguments.of("of('a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i') versus of('a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'z')",
                            CharTuple.of('a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i'), CharTuple.of('a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'z'), false));
        }
    }

    @Nested
    class ToStringTests {

        @ParameterizedTest(name = "formats {0} as {1}")
        @MethodSource("formattedValues")
        void toString_formatsComponentsInOrder(char[] values, String expected) {
            assertEquals(expected, createWithOf(values).toString());
        }

        private static java.util.stream.Stream<Arguments> formattedValues() {
            return java.util.stream.Stream.of(Arguments.of(new char[] { 'a' }, "(a)"), Arguments.of(new char[] { 'A' }, "(A)"),
                    Arguments.of(new char[] { 'a', 'b' }, "(a, b)"), Arguments.of(new char[] { 'A', 'B' }, "(A, B)"),
                    Arguments.of(new char[] { 'a', 'b', 'c' }, "(a, b, c)"), Arguments.of(new char[] { 'A', 'B', 'C' }, "(A, B, C)"),
                    Arguments.of(new char[] { 'a', 'b', 'c', 'd' }, "(a, b, c, d)"), Arguments.of(new char[] { 'a', 'b', 'c', 'd', 'e' }, "(a, b, c, d, e)"),
                    Arguments.of(new char[] { 'a', 'b', 'c', 'd', 'e', 'f' }, "(a, b, c, d, e, f)"),
                    Arguments.of(new char[] { 'a', 'b', 'c', 'd', 'e', 'f', 'g' }, "(a, b, c, d, e, f, g)"),
                    Arguments.of(new char[] { 'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h' }, "(a, b, c, d, e, f, g, h)"),
                    Arguments.of(new char[] { 'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i' }, "(a, b, c, d, e, f, g, h, i)"));
        }

        @Test
        void toStringPreservesDelimitersAndLineBreaks() {
            assertEquals("(,, ))", CharTuple.of(',', ')').toString());
            assertEquals("(A, \n, B)", CharTuple.of('A', '\n', 'B').toString());
        }

        @Test
        void toString_formatsValue() {
            CharTuple.CharTuple2 tuple = CharTuple.of('a', 'b');
            String result = tuple.toString();
            assertTrue(result.contains("a"));
            assertTrue(result.contains("b"));
        }

        @Test
        void toStringForHigherArityUsesTupleFormat() {
            assertEquals("(a, b, c, d)", CharTuple.of('a', 'b', 'c', 'd').toString());
            assertEquals("(a, b, c, d, e, f, g, h, i)", CharTuple.of('a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i').toString());
        }

        @Test
        void toString_concreteEmptyTuple_formatsParenthesizedComponents() {
            var tuple = assertInstanceOf(CharTuple0.class, CharTuple.from(new char[0]));
            assertEquals("()", tuple.toString());
        }

        @Test
        void toString_singleton_includesComponentText() {
            CharTuple1 tuple = CharTuple.of('a');
            String str = tuple.toString();
            assertTrue(str.contains("a"));
        }

        @Test
        void toString_triple_includesComponentText() {
            CharTuple3 tuple = CharTuple.of('a', 'b', 'c');
            String str = tuple.toString();
            assertTrue(str.contains("a"));
            assertTrue(str.contains("b"));
            assertTrue(str.contains("c"));
        }

        @Test
        void toString_emptyTuple_formatsParenthesizedComponents() {
            CharTuple<?> tuple = CharTuple.from(new char[0]);
            assertEquals("()", tuple.toString());
        }
    }

    @Nested
    class ContractTests {

        @Test
        void mappedPairAndTriple_followDocumentedExamples() {
            final int mapped = CharTuple.of('A', 'B').map((a, b) -> a + b);
            assertEquals(131, mapped);

            final CharTuple.CharTuple3 t3 = CharTuple.of('A', 'B', 'C');
            assertEquals('A', t3.min());
            assertEquals('C', t3.max());
            assertEquals(66.0, t3.average().getAsDouble());

            assertEquals('B', CharTuple.of('A', 'B', 'C', 'D').lowerMedian());
            assertEquals(335, CharTuple.of('A', 'B', 'C', 'D', 'E').sum());
            assertEquals("(F, E, D, C, B, A)", CharTuple.of('A', 'B', 'C', 'D', 'E', 'F').reversed().toString());
            assertArrayEquals(new char[] { 'A', 'B', 'C', 'D', 'E', 'F', 'G' }, CharTuple.of('A', 'B', 'C', 'D', 'E', 'F', 'G').toArray());
            assertEquals(9, CharTuple.of('A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I').arity());
        }

        @Test
        void triple_minimumMaximumAndAverage() {
            // char min = triple.min();   // 'A'
            // char max = triple.max();   // 'C'
            // OptionalDouble avg = triple.average();   // OptionalDouble.of(66.0) (average of ASCII values)
            CharTuple.CharTuple3 triple = CharTuple.of('A', 'B', 'C');
            assertEquals('A', triple.min());
            assertEquals('C', triple.max());
            assertEquals(66.0, triple.average().getAsDouble(), 0.001);
        }

        @ParameterizedTest(name = "arity {0}: default exports are detached")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void defaultConstructors_exportDefaultValuesInIndependentArrays(int arity) {
            CharTuple<?> tuple = switch (arity) {
                case 1 -> new CharTuple.CharTuple1();
                case 2 -> new CharTuple.CharTuple2();
                case 3 -> new CharTuple.CharTuple3();
                case 4 -> new CharTuple.CharTuple4();
                case 5 -> new CharTuple.CharTuple5();
                case 6 -> new CharTuple.CharTuple6();
                case 7 -> new CharTuple.CharTuple7();
                case 8 -> new CharTuple.CharTuple8();
                case 9 -> new CharTuple.CharTuple9();
                default -> throw new IllegalArgumentException("Unsupported tuple arity: " + arity);
            };
            char[] expected = new char[arity];
            char[] first = tuple.toArray();
            char[] second = tuple.toArray();

            assertEquals(arity, tuple.arity());
            assertArrayEquals(expected, first);
            assertArrayEquals(expected, second);
            assertNotSame(first, second);
            first[0] = 'A';
            assertArrayEquals(expected, second, "each export must have independent storage");
            assertArrayEquals(expected, tuple.toArray(), "mutating an export must not affect the tuple");
        }

        @Test
        void emptyTuple_operations_obeyEmptyValueContract() {
            CharTuple<?> empty = CharTuple.from((char[]) null);
            assertEquals(CharTuple.from(new char[0]), empty);
            assertFalse(empty.equals("char"));
            assertEquals("()", empty.toString());
            assertEquals(1, empty.hashCode());
        }

        @Test
        void digitCharacters_preserveCodePointStatistics() {
            CharTuple3 tuple = CharTuple.of('1', '2', '3');
            assertEquals('1', tuple.min());
            assertEquals('3', tuple.max());
            assertEquals('2', tuple.lowerMedian());
        }

        @Test
        void inheritedAggregateEmptyBehavior() {
            final var tuple = assertInstanceOf(CharTuple.CharTuple0.class, CharTuple.from(new char[0]));

            assertThrows(NoSuchElementException.class, tuple::min);
            assertThrows(NoSuchElementException.class, tuple::max);
            assertTrue(tuple.average().isEmpty());
            assertEquals(0, tuple.sum());
        }

        @Test
        void inheritedOperations_preserveTupleValues() throws Exception {
            final CharTuple.CharTuple4 tuple = CharTuple.of('d', 'a', 'c', 'b');
            final char[] firstArray = tuple.toArray();
            final char[] secondArray = tuple.toArray();
            final List<Character> visited = new ArrayList<>();

            tuple.forEach(visited::add);

            assertEquals('a', tuple.min());
            assertEquals('d', tuple.max());
            assertEquals('b', tuple.lowerMedian());
            assertEquals('d' + 'a' + 'c' + 'b', tuple.sum());
            assertEquals(('d' + 'a' + 'c' + 'b') / 4.0, tuple.average().getAsDouble(), 0.001);
            assertArrayEquals(new char[] { 'd', 'a', 'c', 'b' }, firstArray);
            assertArrayEquals(firstArray, secondArray);
            assertNotSame(firstArray, secondArray);
            assertEquals(CharList.of('d', 'a', 'c', 'b'), tuple.toList());
            assertEquals(visited, tuple.stream().boxed().toList());
            assertEquals(tuple.hashCode(), CharTuple.of('d', 'a', 'c', 'b').hashCode());
            assertTrue(tuple.equals(tuple));
            assertTrue(tuple.equals(CharTuple.of('d', 'a', 'c', 'b')));
            assertFalse(tuple.equals(CharTuple.of('d', 'a', 'c', 'z')));
            assertFalse(tuple.equals(null));
            assertFalse(tuple.equals("not a tuple"));
            assertEquals("(d, a, c, b)", tuple.toString());
            assertArrayEquals(new char[] { 'b', 'c', 'a', 'd' }, tuple.reversed().toArray());
        }

        @Test
        void lowercaseLetters_preserveAggregates() {
            CharTuple3 tuple = CharTuple.of('a', 'b', 'c');
            assertEquals('a', tuple.min());
            assertEquals('c', tuple.max());
            assertEquals(294, tuple.sum()); // 97 + 98 + 99
        }

        @Test
        void mixedCase_extremaFollowCharacterOrder() {
            CharTuple2 tuple = CharTuple.of('a', 'A');
            assertEquals('A', tuple.min()); // uppercase has lower ASCII value
            assertEquals('a', tuple.max());
        }

        @Test
        void upperAndLowerCaseLetters_haveDistinctBounds() {
            CharTuple2 tuple = CharTuple.of('A', 'a');
            assertEquals('A', tuple.min()); // 'A' = 65, 'a' = 97
            assertEquals('a', tuple.max());
        }

        @Test
        void numericCharacters_preserveAggregates() {
            CharTuple3 tuple = CharTuple.of('0', '1', '2');
            assertEquals('0', tuple.min());
            assertEquals('2', tuple.max());
            assertEquals('1', tuple.lowerMedian());
        }

        @Test
        void singleElement_allOperations() {
            CharTuple1 tuple = CharTuple.of('X');
            assertEquals('X', tuple.min());
            assertEquals('X', tuple.max());
            assertEquals('X', tuple.lowerMedian());
            assertEquals('X', tuple.average().getAsDouble()); // 88.0
            assertEquals(88, tuple.sum());
            assertTrue(tuple.contains('X'));
            assertFalse(tuple.contains('Y'));
            CharTuple1 reversed = tuple.reversed();
            assertEquals('X', reversed._1);
        }

        @Test
        void punctuation_extremaFollowCharacterOrder() {
            CharTuple3 tuple = CharTuple.of('!', '@', '#');
            assertEquals('!', tuple.min());
            assertEquals('@', tuple.max());
        }

        @Test
        void aggregates_agreeOnComponentValues() {
            CharTuple5 tuple = CharTuple.of('A', 'E', 'C', 'B', 'D');
            assertEquals('A', tuple.min());
            assertEquals('E', tuple.max());
            assertEquals('C', tuple.lowerMedian());
            assertEquals(65 + 69 + 67 + 66 + 68, tuple.sum()); // A(65)+E(69)+C(67)+B(66)+D(68)
            assertTrue(tuple.average().getAsDouble() > 0);
        }

        @Test
        void tuple4_ascendingLetters_preserveBoundsMembershipAndReverseOrder() {
            CharTuple4 tuple = CharTuple.of('A', 'B', 'C', 'D');
            assertEquals(4, tuple.arity());
            assertEquals('A', tuple.min());
            assertEquals('D', tuple.max());
            assertTrue(tuple.contains('C'));
            CharTuple4 reversed = tuple.reversed();
            assertEquals('D', reversed._1);
            assertEquals('A', reversed._4);
        }

        @Test
        void tuple4_preservesValuesAcrossOperations() {
            CharTuple4 tuple = CharTuple.of('a', 'b', 'c', 'd');

            // Test reverse
            CharTuple4 reversed = tuple.reversed();
            assertEquals('d', reversed._1);
            assertEquals('c', reversed._2);
            assertEquals('b', reversed._3);
            assertEquals('a', reversed._4);

            // Test contains
            assertTrue(tuple.contains('a'));
            assertTrue(tuple.contains('d'));
            assertFalse(tuple.contains('z'));

            // Test toArray
            assertArrayEquals(new char[] { 'a', 'b', 'c', 'd' }, tuple.toArray());

            // Test min/max/median/sum/average via base class
            assertEquals('a', tuple.min());
            assertEquals('d', tuple.max());
            assertEquals('b', tuple.lowerMedian());
            assertEquals(394, tuple.sum()); // 97+98+99+100
            assertEquals(98.5, tuple.average().getAsDouble(), 0.001);

            // Test hashCode and equals
            CharTuple4 tuple2 = CharTuple.of('a', 'b', 'c', 'd');
            CharTuple4 tuple3 = CharTuple.of('a', 'b', 'c', 'e');
            assertEquals(tuple.hashCode(), tuple2.hashCode());
            assertEquals(tuple, tuple2);
            assertNotEquals(tuple, tuple3);

            // Test toString
            String str = tuple.toString();
            assertTrue(str.contains("a"));
            assertTrue(str.contains("d"));
        }

        @Test
        void tuple5_ascendingLetters_preserveBoundsMiddleAndMembership() {
            CharTuple5 tuple = CharTuple.of('A', 'B', 'C', 'D', 'E');
            assertEquals(5, tuple.arity());
            assertEquals('A', tuple.min());
            assertEquals('E', tuple.max());
            assertEquals('C', tuple.lowerMedian());
            assertTrue(tuple.contains('C'));
        }

        @Test
        void tuple5_preservesValuesAcrossOperations() {
            CharTuple5 tuple = CharTuple.of('a', 'b', 'c', 'd', 'e');

            // Test reverse
            CharTuple5 reversed = tuple.reversed();
            assertEquals('e', reversed._1);
            assertEquals('a', reversed._5);

            // Test contains
            assertTrue(tuple.contains('a'));
            assertTrue(tuple.contains('e'));
            assertFalse(tuple.contains('z'));

            // Test toArray
            assertArrayEquals(new char[] { 'a', 'b', 'c', 'd', 'e' }, tuple.toArray());

            // Test statistical operations
            assertEquals('a', tuple.min());
            assertEquals('e', tuple.max());
            assertEquals('c', tuple.lowerMedian());
            assertEquals(495, tuple.sum()); // 97+98+99+100+101
            assertEquals(99.0, tuple.average().getAsDouble(), 0.001);

            // Test equals
            CharTuple5 tuple2 = CharTuple.of('a', 'b', 'c', 'd', 'e');
            assertEquals(tuple, tuple2);
        }

        @Test
        void tuple6_ascendingLetters_preserveBounds() {
            CharTuple6 tuple = CharTuple.of('A', 'B', 'C', 'D', 'E', 'F');
            assertEquals(6, tuple.arity());
            assertEquals('A', tuple.min());
            assertEquals('F', tuple.max());
        }

        @Test
        void tuple6_preservesValuesAcrossOperations() {
            CharTuple6 tuple = CharTuple.of('a', 'b', 'c', 'd', 'e', 'f');

            // Test reverse
            CharTuple6 reversed = tuple.reversed();
            assertEquals('f', reversed._1);
            assertEquals('a', reversed._6);

            // Test contains
            assertTrue(tuple.contains('a'));
            assertTrue(tuple.contains('f'));
            assertFalse(tuple.contains('z'));

            // Test toArray
            assertArrayEquals(new char[] { 'a', 'b', 'c', 'd', 'e', 'f' }, tuple.toArray());

            // Test statistical operations
            assertEquals('a', tuple.min());
            assertEquals('f', tuple.max());
            assertEquals(597, tuple.sum()); // 97+98+99+100+101+102
            assertEquals(99.5, tuple.average().getAsDouble(), 0.001);
        }

        @Test
        void tuple7_preservesLowerMedianAndExportLength() {
            CharTuple7 tuple = CharTuple.of('A', 'B', 'C', 'D', 'E', 'F', 'G');
            assertEquals(7, tuple.arity());
            assertEquals('D', tuple.lowerMedian());
            assertEquals(7, tuple.toArray().length);
        }

        @Test
        void tuple7_preservesValuesAcrossOperations() {
            CharTuple7 tuple = CharTuple.of('a', 'b', 'c', 'd', 'e', 'f', 'g');

            // Test reverse
            CharTuple7 reversed = tuple.reversed();
            assertEquals('g', reversed._1);
            assertEquals('a', reversed._7);

            // Test contains
            assertTrue(tuple.contains('a'));
            assertTrue(tuple.contains('g'));
            assertFalse(tuple.contains('z'));

            // Test toArray
            assertArrayEquals(new char[] { 'a', 'b', 'c', 'd', 'e', 'f', 'g' }, tuple.toArray());

            // Test statistical operations
            assertEquals('a', tuple.min());
            assertEquals('g', tuple.max());
            assertEquals(700, tuple.sum()); // 97+98+99+100+101+102+103
            assertEquals(100.0, tuple.average().getAsDouble(), 0.001);
        }

        @Test
        void tuple8_preservesValuesAcrossOperations() {
            CharTuple8 tuple = CharTuple.of('a', 'b', 'c', 'd', 'e', 'f', 'g', 'h');

            // Test reverse
            CharTuple8 reversed = tuple.reversed();
            assertEquals('h', reversed._1);
            assertEquals('a', reversed._8);

            // Test contains
            assertTrue(tuple.contains('a'));
            assertTrue(tuple.contains('h'));
            assertFalse(tuple.contains('z'));

            // Test toArray
            assertArrayEquals(new char[] { 'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h' }, tuple.toArray());

            // Test statistical operations
            assertEquals('a', tuple.min());
            assertEquals('h', tuple.max());
            assertEquals(804, tuple.sum()); // 97+98+99+100+101+102+103+104
            assertEquals(100.5, tuple.average().getAsDouble(), 0.001);
        }

        @Test
        void tuple9_preservesValuesAcrossOperations() {
            CharTuple9 tuple = CharTuple.of('a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i');

            // Test reverse
            CharTuple9 reversed = tuple.reversed();
            assertEquals('i', reversed._1);
            assertEquals('a', reversed._9);

            // Test contains
            assertTrue(tuple.contains('a'));
            assertTrue(tuple.contains('i'));
            assertFalse(tuple.contains('z'));

            // Test toArray
            assertArrayEquals(new char[] { 'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i' }, tuple.toArray());

            // Test statistical operations
            assertEquals('a', tuple.min());
            assertEquals('i', tuple.max());
            assertEquals(909, tuple.sum()); // 97+98+99+100+101+102+103+104+105
            assertEquals(101.0, tuple.average().getAsDouble(), 0.001);
        }

        @Test
        void whitespace_isSearchableAndPrintable() {
            CharTuple2 tuple = CharTuple.of(' ', '\t');
            assertTrue(tuple.contains(' '));
            assertTrue(tuple.contains('\t'));
            assertNotNull(tuple.toString());
        }

        @Test
        void highArity_aggregatesAndMembership_preserveValues() {
            CharTuple.CharTuple4 tuple4 = CharTuple.of('i', 'a', 'g', 'c');
            assertEquals('a', tuple4.min());
            assertEquals('i', tuple4.max());
            assertEquals('c', tuple4.lowerMedian());
            assertEquals('i' + 'a' + 'g' + 'c', tuple4.sum());
            assertEquals(((double) 'i' + 'a' + 'g' + 'c') / 4, tuple4.average().getAsDouble());
            assertTrue(tuple4.contains('c'));

            CharTuple.CharTuple5 tuple5 = CharTuple.of('a', 'b', 'c', 'd', 'e');
            assertTrue(tuple5.contains('e'));

            CharTuple.CharTuple6 tuple6 = CharTuple.of('i', 'a', 'g', 'c', 'e', 'k');
            assertEquals('e', tuple6.lowerMedian());
            assertTrue(tuple6.contains('k'));

            CharTuple.CharTuple7 tuple7 = CharTuple.of('a', 'b', 'c', 'd', 'e', 'f', 'g');
            assertTrue(tuple7.contains('g'));

            CharTuple.CharTuple8 tuple8 = CharTuple.of('i', 'a', 'g', 'c', 'e', 'k', 'm', 'o');
            assertEquals('g', tuple8.lowerMedian());
            assertTrue(tuple8.contains('o'));

            CharTuple.CharTuple9 tuple9 = CharTuple.of('i', 'a', 'g', 'c', 'e', 'k', 'm', 'o', 'q');
            assertEquals('i', tuple9.lowerMedian());
            assertTrue(tuple9.contains('q'));
        }

        @Test
        void tuple0_fastPathOverrides_preserveContract() {
            var empty = assertInstanceOf(CharTuple0.class, CharTuple.from(new char[0]));

            char[] a1 = empty.toArray();
            char[] a2 = empty.toArray();
            assertEquals(0, a1.length);
            assertNotSame(a1, a2);

            CharList l1 = empty.toList();
            CharList l2 = empty.toList();
            assertTrue(l1.isEmpty());
            assertNotSame(l1, l2);
            l1.add('A');
            assertEquals(1, l1.size());
            assertTrue(empty.toList().isEmpty());

            assertThrows(IllegalArgumentException.class, () -> empty.forEach(null));
            int[] invoked = { 0 };
            empty.forEach(v -> invoked[0]++);
            assertEquals(0, invoked[0]);

            assertEquals(0, empty.stream().count());
            assertEquals(1, empty.hashCode());
            assertTrue(empty.equals(empty));
            assertTrue(empty.equals(new CharTuple0()));
            assertFalse(empty.equals(null));
            assertFalse(empty.equals("()"));
            assertFalse(empty.equals(CharTuple.of('\0')));
        }

        @Test
        void tuple2To9_minMaxSumAverage_matchesReferenceAcrossBoundariesAndPositions() {
            char[] mixedPool = { '\0', ' ', '0', 'A', 'Z', 'a', 'z', '\u00FF', Character.MAX_VALUE };

            for (int arity = 2; arity <= 9; arity++) {
                List<char[]> inputs = new ArrayList<>();

                char[] allMin = new char[arity];
                java.util.Arrays.fill(allMin, '\0');
                inputs.add(allMin);

                char[] allMax = new char[arity];
                java.util.Arrays.fill(allMax, Character.MAX_VALUE);
                inputs.add(allMax);

                char[] alternating = new char[arity];
                for (int i = 0; i < arity; i++) {
                    alternating[i] = (i % 2 == 0) ? '\0' : Character.MAX_VALUE;
                }
                inputs.add(alternating);

                inputs.add(java.util.Arrays.copyOf(mixedPool, arity));

                for (int pos = 0; pos < arity; pos++) {
                    char[] singleMin = new char[arity];
                    java.util.Arrays.fill(singleMin, 'M');
                    singleMin[pos] = '\0';
                    inputs.add(singleMin);

                    char[] singleMax = new char[arity];
                    java.util.Arrays.fill(singleMax, 'M');
                    singleMax[pos] = Character.MAX_VALUE;
                    inputs.add(singleMax);
                }

                for (char[] arr : inputs) {
                    CharTuple<?> tuple = CharTuple.from(arr);
                    assertEquals(N.min(arr), tuple.min());
                    assertEquals(N.max(arr), tuple.max());
                    assertEquals(N.sum(arr), tuple.sum());
                    assertEquals(N.average(arr), tuple.average().getAsDouble());
                    assertArrayEquals(arr, tuple.toArray());
                }
            }
        }
    }

    private static CharTuple<?> createWithOf(char[] values) {
        return switch (values.length) {
            case 1 -> CharTuple.of(values[0]);
            case 2 -> CharTuple.of(values[0], values[1]);
            case 3 -> CharTuple.of(values[0], values[1], values[2]);
            case 4 -> CharTuple.of(values[0], values[1], values[2], values[3]);
            case 5 -> CharTuple.of(values[0], values[1], values[2], values[3], values[4]);
            case 6 -> CharTuple.of(values[0], values[1], values[2], values[3], values[4], values[5]);
            case 7 -> CharTuple.of(values[0], values[1], values[2], values[3], values[4], values[5], values[6]);
            case 8 -> CharTuple.of(values[0], values[1], values[2], values[3], values[4], values[5], values[6], values[7]);
            case 9 -> CharTuple.of(values[0], values[1], values[2], values[3], values[4], values[5], values[6], values[7], values[8]);
            default -> throw new IllegalArgumentException("Unsupported tuple arity: " + values.length);
        };
    }

    private static char[] publicFields(CharTuple<?> tuple) {
        return switch (tuple) {
            case CharTuple1 t -> new char[] { t._1 };
            case CharTuple2 t -> new char[] { t._1, t._2 };
            case CharTuple3 t -> new char[] { t._1, t._2, t._3 };
            case CharTuple4 t -> new char[] { t._1, t._2, t._3, t._4 };
            case CharTuple5 t -> new char[] { t._1, t._2, t._3, t._4, t._5 };
            case CharTuple6 t -> new char[] { t._1, t._2, t._3, t._4, t._5, t._6 };
            case CharTuple7 t -> new char[] { t._1, t._2, t._3, t._4, t._5, t._6, t._7 };
            case CharTuple8 t -> new char[] { t._1, t._2, t._3, t._4, t._5, t._6, t._7, t._8 };
            case CharTuple9 t -> new char[] { t._1, t._2, t._3, t._4, t._5, t._6, t._7, t._8, t._9 };
            default -> throw new IllegalArgumentException("Expected a nonempty tuple");
        };
    }

    private static char[] sampleValues(int arity) {
        char[] values = { 'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i' };
        return java.util.Arrays.copyOf(values, arity);
    }
}
