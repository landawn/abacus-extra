package com.landawn.abacus.util;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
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
import com.landawn.abacus.util.stream.CharStream;
import com.landawn.abacus.util.u.Optional;

class CharTupleTest {

    @Nested
    class OfTests {

        @Test
        void ofZeroArgumentsReturnsSharedEmptyTuple() {
            CharTuple0 empty = CharTuple.of();
            assertEquals(0, empty.arity());
            assertSame(empty, CharTuple.of());
            assertArrayEquals(new char[0], empty.toArray());
        }

        @ParameterizedTest(name = "of {0}")
        @MethodSource("factoryInputs")
        void ofPreservesFieldsAndOrderAcrossAllArities(char[] values) {
            CharTuple<?> tuple = createWithOf(values);

            assertEquals(values.length, tuple.arity());
            assertArrayEquals(values, publicFields(tuple));
            assertArrayEquals(values, tuple.toArray());
        }

        private static java.util.stream.Stream<char[]> factoryInputs() {
            return java.util.stream.Stream.of(new char[] { 'a' }, new char[] { 'a', 'b' }, new char[] { 'a', 'b', 'c' }, new char[] { 'a', 'b', 'c', 'd' },
                    new char[] { 'a', 'b', 'c', 'd', 'e' }, new char[] { 'a', 'b', 'c', 'd', 'e', 'f' }, new char[] { 'a', 'b', 'c', 'd', 'e', 'f', 'g' },
                    new char[] { 'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h' }, new char[] { 'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i' });
        }
    }

    @Nested
    @SuppressWarnings("deprecation")
    class FromTests {

        @ParameterizedTest(name = "from {0}")
        @NullAndEmptySource
        void fromNullOrEmptyReturnsZeroArityTuple(char[] values) {
            CharTuple0 tuple = assertInstanceOf(CharTuple0.class, CharTuple.from(values));
            assertEquals(0, tuple.arity());
            assertSame(CharTuple.of(), tuple);
        }

        @ParameterizedTest(name = "from {0}")
        @MethodSource("arrayInputs")
        void fromSelectsArityAndPreservesEveryField(char[] values, Class<? extends CharTuple<?>> expectedType) {
            CharTuple<?> tuple = assertInstanceOf(expectedType, CharTuple.from(values.clone()));

            assertEquals(values.length, tuple.arity());
            assertArrayEquals(values, publicFields(tuple));
        }

        private static java.util.stream.Stream<Arguments> arrayInputs() {
            return java.util.stream.Stream.of(Arguments.of(new char[] { 'a' }, CharTuple1.class), Arguments.of(new char[] { 'a', 'b' }, CharTuple2.class),
                    Arguments.of(new char[] { 'a', 'b', 'c' }, CharTuple3.class), Arguments.of(new char[] { 'a', 'b', 'c', 'd' }, CharTuple4.class),
                    Arguments.of(new char[] { 'a', 'b', 'c', 'd', 'e' }, CharTuple5.class),
                    Arguments.of(new char[] { 'a', 'b', 'c', 'd', 'e', 'f' }, CharTuple6.class),
                    Arguments.of(new char[] { 'a', 'b', 'c', 'd', 'e', 'f', 'g' }, CharTuple7.class),
                    Arguments.of(new char[] { 'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h' }, CharTuple8.class),
                    Arguments.of(new char[] { 'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i' }, CharTuple9.class));
        }

        @Test
        void fromChangingSourceArrayPreservesFields() {
            char[] values = { 'A', 'B', 'C' };
            CharTuple3 tuple = assertInstanceOf(CharTuple3.class, CharTuple.from(values));
            values[0] = 'Z';
            assertEquals('A', tuple._1);
        }

        @ParameterizedTest(name = "from {0}")
        @MethodSource("oversizedInputs")
        void fromTenElementsRejectsUnsupportedArity(char[] values) {
            assertThrows(IllegalArgumentException.class, () -> CharTuple.from(values));
        }

        private static java.util.stream.Stream<char[]> oversizedInputs() {
            return java.util.stream.Stream.of(new char[10], new char[] { 'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j' });
        }

        @Test
        void fromDefaultValuesSelectsArityForEveryLength() {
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

        @ParameterizedTest(name = "arity {0}")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void arityReturnsElementCountAcrossAllArities(int arity) {
            CharTuple<?> tuple = createWithOf(sampleValues(arity));
            assertEquals(arity, tuple.arity());
        }
    }

    @Nested
    class MinTests {

        @ParameterizedTest(name = "min {0} = {1}")
        @MethodSource("minInputs")
        void minReturnsSmallestComponent(char[] values, char expected) {
            assertEquals(expected, createWithOf(values).min());
        }

        private static java.util.stream.Stream<Arguments> minInputs() {
            return java.util.stream.Stream.of(Arguments.of(new char[] { 'M' }, 'M'), Arguments.of(new char[] { 'B', 'A' }, 'A'),
                    Arguments.of(new char[] { 'a', 'A' }, 'A'), Arguments.of(new char[] { 'A', 'a' }, 'A'),
                    Arguments.of(new char[] { Character.MAX_VALUE, '\0' }, '\0'), Arguments.of(new char[] { '0', '1', '2' }, '0'),
                    Arguments.of(new char[] { 'Z', 'A', 'M' }, 'A'), Arguments.of(new char[] { '!', '@', '#' }, '!'),
                    Arguments.of(new char[] { 'E', 'B', 'D', 'A', 'C' }, 'A'));
        }

        @Test
        void minEmptyTupleThrowsNoSuchElementException() {
            CharTuple0 concrete = CharTuple.of();
            CharTuple<?> base = concrete;
            assertThrows(NoSuchElementException.class, concrete::min);
            assertThrows(NoSuchElementException.class, base::min);
        }
    }

    @Nested
    class MaxTests {

        @ParameterizedTest(name = "max {0} = {1}")
        @MethodSource("maxInputs")
        void maxReturnsLargestComponent(char[] values, char expected) {
            assertEquals(expected, createWithOf(values).max());
        }

        private static java.util.stream.Stream<Arguments> maxInputs() {
            return java.util.stream.Stream.of(Arguments.of(new char[] { 'M' }, 'M'), Arguments.of(new char[] { 'A', 'B' }, 'B'),
                    Arguments.of(new char[] { 'a', 'A' }, 'a'), Arguments.of(new char[] { 'A', 'a' }, 'a'),
                    Arguments.of(new char[] { '\0', Character.MAX_VALUE }, Character.MAX_VALUE), Arguments.of(new char[] { '0', '1', '2' }, '2'),
                    Arguments.of(new char[] { 'Z', 'A', 'M' }, 'Z'), Arguments.of(new char[] { '!', '@', '#' }, '@'),
                    Arguments.of(new char[] { 'E', 'B', 'D', 'A', 'C' }, 'E'));
        }

        @Test
        void maxEmptyTupleThrowsNoSuchElementException() {
            CharTuple0 concrete = CharTuple.of();
            CharTuple<?> base = concrete;
            assertThrows(NoSuchElementException.class, concrete::max);
            assertThrows(NoSuchElementException.class, base::max);
        }
    }

    @Nested
    class SumTests {

        @ParameterizedTest(name = "sum {0} = {1}")
        @MethodSource("sumInputs")
        void sumAddsEveryComponent(char[] values, int expected) {
            assertEquals(expected, createWithOf(values).sum());
        }

        private static java.util.stream.Stream<Arguments> sumInputs() {
            return java.util.stream.Stream.of(Arguments.of(new char[] { 'a' }, 97), Arguments.of(new char[] { 'A', 'B' }, 131),
                    Arguments.of(new char[] { 'a', 'b', 'c' }, 294), Arguments.of(new char[] { 'A', 'B', 'C' }, 198),
                    Arguments.of(new char[] { 'A', 'E', 'C', 'B', 'D' }, 335));
        }

        @Test
        void sumEmptyTupleReturnsZero() {
            CharTuple0 concrete = CharTuple.of();
            CharTuple<?> base = concrete;
            assertEquals(0, concrete.sum());
            assertEquals(0, base.sum());
        }
    }

    @Nested
    class AverageTests {

        @ParameterizedTest(name = "average {0} = {1}")
        @MethodSource("averageInputs")
        void averageReturnsArithmeticMean(char[] values, double expected) {
            assertEquals(expected, createWithOf(values).average().getAsDouble());
        }

        private static java.util.stream.Stream<Arguments> averageInputs() {
            return java.util.stream.Stream.of(Arguments.of(new char[] { 'a' }, 97.0), Arguments.of(new char[] { 'a', 'b' }, 97.5),
                    Arguments.of(new char[] { 'a', 'c' }, 98.0), Arguments.of(new char[] { 'A', 'B', 'C' }, 66.0),
                    Arguments.of(new char[] { 'A', 'E', 'C', 'B', 'D' }, 67.0));
        }

        @Test
        void averageEmptyTupleReturnsEmptyOptional() {
            CharTuple0 concrete = CharTuple.of();
            CharTuple<?> base = concrete;
            assertTrue(concrete.average().isEmpty());
            assertTrue(base.average().isEmpty());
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
        void emptyTupleHasNoMedian() {
            CharTuple0 concrete = CharTuple.of();
            CharTuple<?> base = concrete;
            assertThrows(NoSuchElementException.class, concrete::median);
            assertThrows(NoSuchElementException.class, base::median);
        }

        @Test
        void medianCountsBothHalvesOfSurrogatePair() {
            final char[] pair = Character.toChars(0x1F600);

            assertEquals(56094.5, CharTuple.of(pair[0], pair[1]).median());
            assertEquals(pair[0], CharTuple.of(pair[0], pair[1], 'A').median());
        }

        @Test
        void medianIsExactForOddAndEvenAritiesAtTopOfCharRange() {
            for (int arity = 1; arity <= 9; arity++) {
                // Consecutive values down from 0xFFFF: the median lies exactly halfway between the first and last.
                final char[] values = new char[arity];
                for (int i = 0; i < arity; i++) {
                    values[i] = (char) (Character.MAX_VALUE - i);
                }
                assertEquals(65535d - (arity - 1) / 2d, createWithOf(values).median(), "arity " + arity);
            }
        }

        @Test
        void mediansUseUnsignedOrderAcrossSignedShortBoundary() {
            for (int arity = 1; arity <= 9; arity++) {
                char[] values = new char[arity];
                for (int mask = 0; mask < 1 << arity; mask++) {
                    for (int i = 0; i < arity; i++) {
                        values[i] = (mask & (1 << i)) == 0 ? (char) 0x7fff : (char) 0x8000;
                    }
                    final int highCount = Integer.bitCount(mask);
                    final char expected = highCount > arity / 2 ? (char) 0x8000 : (char) 0x7fff;
                    final CharTuple<?> tuple = createWithOf(values);
                    assertEquals(expected, tuple.lowerMedian());
                    assertEquals(2 * highCount == arity ? 32767.5 : expected, tuple.median());
                }
            }
        }

        @Test
        void tuple4MedianAndLowerMedianCoverAll24PermutationsAndEdgeCases() {
            char[][] cases = { { '\0', 'A', 'a', Character.MAX_VALUE }, { 'a', 'b', 'c', 'd' }, { '\0', '\0', Character.MAX_VALUE, Character.MAX_VALUE },
                    { 'M', 'M', 'M', 'Z' }, { 'A', 'M', 'M', 'Z' }, { 'X', 'X', 'X', 'X' } };

            for (char[] input : cases) {
                int[] count = { 0 };
                forEachPermutation(input.clone(), 0, p -> {
                    count[0]++;
                    char[] sorted = p.clone();
                    java.util.Arrays.sort(sorted);
                    CharTuple4 tuple = CharTuple.of(p[0], p[1], p[2], p[3]);
                    assertEquals((sorted[1] + sorted[2]) / 2d, tuple.median());
                    assertEquals(sorted[1], tuple.lowerMedian());
                });
                assertEquals(24, count[0]);
            }
        }

        @Test
        void tuple5MedianAndLowerMedianCoverAll120PermutationsAndEdgeCases() {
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
                    assertEquals(sorted[2], tuple.median());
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
    class LowerMedianTests {

        @ParameterizedTest(name = "lowerMedian {0} = {1}")
        @MethodSource("lowerMedianInputs")
        void lowerMedianSelectsLowerMiddleValue(char[] values, char expected) {
            assertEquals(expected, createWithOf(values).lowerMedian());
        }

        private static java.util.stream.Stream<Arguments> lowerMedianInputs() {
            return java.util.stream.Stream.of(Arguments.of(new char[] { 'M' }, 'M'), Arguments.of(new char[] { 'B', 'A' }, 'A'),
                    Arguments.of(new char[] { '0', '1', '2' }, '1'), Arguments.of(new char[] { 'Z', 'A', 'M' }, 'M'),
                    Arguments.of(new char[] { 'A', 'B', 'C', 'D' }, 'B'), Arguments.of(new char[] { 'E', 'B', 'D', 'A', 'C' }, 'C'),
                    Arguments.of(new char[] { 'i', 'a', 'g', 'c', 'e', 'k' }, 'e'), Arguments.of(new char[] { 'i', 'a', 'g', 'c', 'e', 'k', 'm', 'o' }, 'g'),
                    Arguments.of(new char[] { 'i', 'a', 'g', 'c', 'e', 'k', 'm', 'o', 'q' }, 'i'));
        }

        @Test
        void lowerMedianEmptyTupleThrowsNoSuchElementException() {
            CharTuple0 concrete = CharTuple.of();
            CharTuple<?> base = concrete;
            assertThrows(NoSuchElementException.class, concrete::lowerMedian);
            assertThrows(NoSuchElementException.class, base::lowerMedian);
        }
    }

    @Nested
    class ReversedTests {

        @ParameterizedTest(name = "arity {0} returns same instance")
        @ValueSource(ints = { 0, 1 })
        void reversedEmptyAndSingletonReturnSameInstance(int arity) {
            CharTuple<?> tuple = createWithOf(sampleValues(arity));
            CharTuple<?> reversed = tuple.reversed();

            assertNotNull(reversed);
            assertSame(tuple, reversed);
            assertEquals(arity, reversed.arity());
            assertEquals(tuple, reversed);
        }

        @ParameterizedTest(name = "reverse all fields at arity {0}")
        @ValueSource(ints = { 2, 3, 4, 5, 6, 7, 8, 9 })
        void reversedPreservesTypeAndReversesEveryField(int arity) {
            char[] values = sampleValues(arity);
            CharTuple<?> tuple = createWithOf(values);
            CharTuple<?> reversed = tuple.reversed();

            assertInstanceOf(tuple.getClass(), reversed);
            assertNotSame(tuple, reversed);
            assertArrayEquals(values, publicFields(tuple));
            char[] fields = publicFields(reversed);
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
            char[] values = sampleValues(arity);
            CharTuple<?> tuple = createWithOf(values);
            for (char value : values) {
                assertTrue(tuple.contains(value), "missing component " + value);
            }
            assertFalse(tuple.contains('\0'));
            assertFalse(tuple.contains('z'));
        }

        @Test
        void containsFindsSpecialCharacters() {
            CharTuple3 nonAscii = CharTuple.of('\u00FF', '\u0080', '\u0100');
            assertTrue(nonAscii.contains('\u0080'));

            CharTuple3 punctuation = CharTuple.of('!', '@', '#');
            assertTrue(punctuation.contains('!'));
            assertTrue(punctuation.contains('@'));
            assertTrue(punctuation.contains('#'));

            CharTuple3 whitespace = CharTuple.of('\n', '\t', ' ');
            assertEquals(3, whitespace.arity());
            assertTrue(whitespace.contains('\n'));
            assertTrue(whitespace.contains('\t'));
            assertTrue(whitespace.contains(' '));
        }
    }

    @Nested
    class ToArrayTests {

        @Test
        void toArrayReturnsDistinctCopiesAndMutationLeavesTupleUnchanged() {
            CharTuple3 tuple = CharTuple.of('A', 'B', 'C');
            char[] array1 = tuple.toArray();
            char[] array2 = tuple.toArray();

            assertNotSame(array1, array2);
            assertArrayEquals(new char[] { 'A', 'B', 'C' }, array1);

            array1[0] = 'Z';
            assertEquals('A', tuple._1);
            assertEquals('A', array2[0]);
        }

        @Test
        void toArrayEmptyTupleReturnsDistinctEmptyArrays() {
            CharTuple0 tuple = CharTuple.of();
            char[] first = tuple.toArray();
            char[] second = tuple.toArray();

            assertNotNull(first);
            assertEquals(0, first.length);
            assertNotSame(first, second);
        }

        @ParameterizedTest(name = "toArray at arity {0}")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void toArrayExportsEveryComponentAcrossNonEmptyArities(int arity) {
            char[] expected = sampleValues(arity);
            CharTuple<?> tuple = createWithOf(expected);
            char[] exported = tuple.toArray();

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
            char[] expected = sampleValues(arity);
            CharList list = createWithOf(expected).toList();

            assertNotNull(list);
            assertEquals(arity, list.size());
            assertEquals(arity == 0, list.isEmpty());
            for (int i = 0; i < arity; i++) {
                assertEquals(expected[i], list.get(i));
            }
        }

        @Test
        void toListMutationLeavesTupleAndSubsequentExportsUnchanged() {
            CharTuple0 empty = CharTuple.of();
            CharList emptyList1 = empty.toList();
            CharList emptyList2 = empty.toList();
            assertNotSame(emptyList1, emptyList2);
            emptyList1.add('A');
            assertTrue(empty.toList().isEmpty());

            CharTuple3 tuple = CharTuple.of('A', 'B', 'C');
            CharList list = tuple.toList();
            list.set(0, 'Z');
            assertEquals('A', tuple._1);
            assertEquals('A', tuple.toList().get(0));
        }
    }

    @Nested
    class ForEachTests {

        @ParameterizedTest(name = "visits every component in order at arity {0}")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void forEachVisitsEveryComponentInOrder(int arity) {
            char[] expected = sampleValues(arity);
            CharTuple<?> tuple = createWithOf(expected);
            List<Character> values = new ArrayList<>();
            tuple.forEach(values::add);

            assertEquals(arity, values.size());
            for (int i = 0; i < arity; i++) {
                assertEquals(expected[i], values.get(i));
            }
        }

        @Test
        void forEachPropagatesConsumerException() {
            CharTuple2 tuple = CharTuple.of('A', 'B');
            assertThrows(RuntimeException.class, () -> tuple.forEach(c -> {
                if (c == 'B') {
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
            char[] expected = sampleValues(arity);
            int expectedSum = 0;
            for (char c : expected) {
                expectedSum += c;
            }

            CharTuple<?> tuple = createWithOf(expected);
            CharStream stream = tuple.stream();

            assertArrayEquals(expected, stream.toArray());
            assertEquals(arity, tuple.stream().count());
            assertEquals(expectedSum, tuple.stream().sum());
        }
    }

    @Nested
    class AcceptTests {

        @Test
        void acceptTriplePassesWholeTupleToConsumer() {
            CharTuple3 tuple = CharTuple.of('a', 'b', 'c');
            List<Character> result = new ArrayList<>();
            tuple.accept(t -> {
                result.add(t._1);
                result.add(t._2);
                result.add(t._3);
            });
            assertEquals(List.of('a', 'b', 'c'), result);
        }

        @Test
        void acceptPairInvokesConsumerOnceWithComponentsInOrder() {
            CharTuple2 tuple = CharTuple.of('A', 'B');
            List<Character> captured = new ArrayList<>();
            List<String> combined = new ArrayList<>();

            tuple.accept((a, b) -> {
                captured.add(a);
                captured.add(b);
                combined.add("" + a + b);
            });

            assertEquals(List.of('A', 'B'), captured);
            assertEquals(List.of("AB"), combined);
        }

        @Test
        void acceptTripleInvokesConsumerOnceWithComponentsInOrder() {
            CharTuple3 tuple = CharTuple.of('A', 'B', 'C');
            List<Character> captured = new ArrayList<>();
            List<String> combined = new ArrayList<>();

            tuple.accept((a, b, c) -> {
                captured.add(a);
                captured.add(b);
                captured.add(c);
                combined.add("" + a + b + c);
            });

            assertEquals(List.of('A', 'B', 'C'), captured);
            assertEquals(List.of("ABC"), combined);
        }
    }

    @Nested
    class MapTests {

        @Test
        void mapAllowsNullReturnValue() {
            CharTuple2 tuple = CharTuple.of('a', 'b');
            assertNull(tuple.map((a, b) -> null));
        }

        @Test
        void mapPairSupportsStringArithmeticAndConstantTransformations() {
            CharTuple2 pair = CharTuple.of('A', 'B');
            assertEquals("test", pair.map((a, b) -> "test"));
            assertEquals("AB", pair.map((a, b) -> "" + a + b));
            assertEquals(131, (int) pair.map((a, b) -> a + b));
        }

        @Test
        void mapTripleSupportsWholeTupleAndUnpackedTransformations() {
            CharTuple3 triple = CharTuple.of('a', 'b', 'c');
            assertEquals("abc", triple.map(t -> "" + t._1 + t._2 + t._3));
            assertEquals("test", triple.map((a, b, c) -> "test"));
            assertEquals("abc", triple.map((a, b, c) -> "" + a + b + c));
        }
    }

    @Nested
    class FilterTests {

        @Test
        void filterPairReturnsPresentOnMatchAndEmptyOnMismatch() {
            CharTuple2 ascending = CharTuple.of('A', 'B');
            assertTrue(ascending.filter((a, b) -> true).isPresent());
            assertFalse(ascending.filter((a, b) -> false).isPresent());

            Optional<CharTuple2> matched = ascending.filter((a, b) -> a < b);
            assertTrue(matched.isPresent());
            assertEquals(ascending, matched.get());
            assertFalse(ascending.filter((a, b) -> a > b).isPresent());

            CharTuple2 descending = CharTuple.of('Z', 'A');
            assertFalse(descending.filter((a, b) -> a < b).isPresent());
        }

        @Test
        void filterTripleSupportsWholeTupleAndUnpackedPredicates() {
            CharTuple3 lower = CharTuple.of('a', 'b', 'c');
            Optional<CharTuple3> wholeMatch = lower.filter(t -> t._1 == 'a');
            assertTrue(wholeMatch.isPresent());
            assertEquals(lower, wholeMatch.get());
            assertFalse(lower.filter(t -> t._1 == 'z').isPresent());

            assertTrue(lower.filter((a, b, c) -> true).isPresent());
            assertFalse(lower.filter((a, b, c) -> false).isPresent());

            CharTuple3 ascending = CharTuple.of('A', 'B', 'C');
            Optional<CharTuple3> orderMatch = ascending.filter((a, b, c) -> a < b && b < c);
            assertTrue(orderMatch.isPresent());
            assertEquals(ascending, orderMatch.get());
            assertFalse(ascending.filter((a, b, c) -> a > c).isPresent());

            CharTuple3 descending = CharTuple.of('C', 'B', 'A');
            assertFalse(descending.filter((a, b, c) -> a < b && b < c).isPresent());
        }
    }

    @Nested
    class ToOptionalTests {

        @Test
        void toOptionalWrapsTuple() {
            CharTuple3 tuple = CharTuple.of('a', 'b', 'c');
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
            char[] values = sampleValues(arity);
            CharTuple<?> first = createWithOf(values);
            CharTuple<?> second = createWithOf(values);

            assertEquals(first.hashCode(), first.hashCode());
            assertEquals(first.hashCode(), second.hashCode());
            assertEquals(java.util.Arrays.hashCode(values), first.hashCode());
        }

        @Test
        void hashCodeMatchesFormulaAndDistinguishesDifferentValues() {
            assertEquals(1, CharTuple.of().hashCode());
            assertEquals(31 + 65, CharTuple.of('A').hashCode());
            assertEquals(31 + 66, CharTuple.of('B').hashCode());

            assertNotEquals(CharTuple.of('A', 'B').hashCode(), CharTuple.of('X', 'Y').hashCode());
            assertNotEquals(CharTuple.of('x', 'y', 'z').hashCode(), CharTuple.of('a', 'b', 'c').hashCode());
        }

        @Test
        void reorderedElementsCanCollideWithoutComparingEqual() {
            final CharTuple3 first = CharTuple.of('B', 'A', 'a');
            final CharTuple3 rotated = CharTuple.of('A', 'a', 'B');

            assertEquals(first.hashCode(), rotated.hashCode());
            assertNotEquals(first, rotated);
            assertNotEquals(rotated, first);
        }
    }

    @Nested
    class EqualsTests {

        @ParameterizedTest(name = "arity {0}: equality value contract")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void equalsAllAritiesObeysValueContract(int arity) {
            char[] values = sampleValues(arity);
            CharTuple<?> tuple = createWithOf(values);
            // A separately constructed empty value verifies equality independently of the factory singleton.
            CharTuple<?> equal = arity == 0 ? new CharTuple0() : createWithOf(values.clone());
            CharTuple<?> third = arity == 0 ? new CharTuple0() : createWithOf(values.clone());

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
                char[] changed = values.clone();
                changed[i] = (char) (changed[i] + 1);
                CharTuple<?> different = createWithOf(changed);
                assertFalse(tuple.equals(different), "component " + i);
                assertFalse(different.equals(tuple), "component " + i);
                assertNotEquals(tuple.hashCode(), different.hashCode(), "component " + i + " should affect hashCode");
            }

            for (int otherArity = 0; otherArity <= 9; otherArity++) {
                if (otherArity != arity) {
                    CharTuple<?> differentArity = createWithOf(java.util.Arrays.copyOf(values, otherArity));
                    assertFalse(tuple.equals(differentArity), "different arity " + otherArity);
                    assertFalse(differentArity.equals(tuple), "reverse comparison with arity " + otherArity);
                }
            }
        }

        @Test
        void equalsSwappedComponentsAreDistinct() {
            assertNotEquals(CharTuple.of('A', 'B'), CharTuple.of('B', 'A'));
            assertNotEquals(CharTuple.of('A', 'B', 'C'), CharTuple.of('C', 'B', 'A'));
        }
    }

    @Nested
    class ToStringTests {

        @Test
        void toStringEmptyTupleFormatsEmptyParentheses() {
            CharTuple0 concrete = CharTuple.of();
            CharTuple<?> base = concrete;
            assertEquals("()", concrete.toString());
            assertEquals("()", base.toString());
        }

        @ParameterizedTest(name = "formats {0} as {1}")
        @MethodSource("formattedValues")
        void toStringFormatsComponentsInOrder(char[] values, String expected) {
            assertEquals(expected, createWithOf(values).toString());
        }

        private static java.util.stream.Stream<Arguments> formattedValues() {
            return java.util.stream.Stream.of(Arguments.of(new char[] { 'a' }, "(a)"), Arguments.of(new char[] { 'a', 'b' }, "(a, b)"),
                    Arguments.of(new char[] { 'a', 'b', 'c' }, "(a, b, c)"), Arguments.of(new char[] { 'a', 'b', 'c', 'd' }, "(a, b, c, d)"),
                    Arguments.of(new char[] { 'a', 'b', 'c', 'd', 'e' }, "(a, b, c, d, e)"),
                    Arguments.of(new char[] { 'a', 'b', 'c', 'd', 'e', 'f' }, "(a, b, c, d, e, f)"),
                    Arguments.of(new char[] { 'a', 'b', 'c', 'd', 'e', 'f', 'g' }, "(a, b, c, d, e, f, g)"),
                    Arguments.of(new char[] { 'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h' }, "(a, b, c, d, e, f, g, h)"),
                    Arguments.of(new char[] { 'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i' }, "(a, b, c, d, e, f, g, h, i)"));
        }

        @Test
        void toStringPreservesDelimitersAndWhitespace() {
            assertEquals("(,, ))", CharTuple.of(',', ')').toString());
            assertEquals("(A, \n, B)", CharTuple.of('A', '\n', 'B').toString());
            assertEquals("( , \t)", CharTuple.of(' ', '\t').toString());
        }
    }

    @Nested
    class ContractTests {

        @ParameterizedTest(name = "arity {0}: default exports are detached")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        @SuppressWarnings("deprecation")
        void defaultConstructorsExportDefaultValuesInIndependentArrays(int arity) {
            CharTuple<?> tuple = switch (arity) {
                case 1 -> new CharTuple1();
                case 2 -> new CharTuple2();
                case 3 -> new CharTuple3();
                case 4 -> new CharTuple4();
                case 5 -> new CharTuple5();
                case 6 -> new CharTuple6();
                case 7 -> new CharTuple7();
                case 8 -> new CharTuple8();
                case 9 -> new CharTuple9();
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
        void emptyTupleObeysEmptyValueContract() {
            CharTuple0 empty = CharTuple.of();

            assertThrows(NoSuchElementException.class, empty::min);
            assertThrows(NoSuchElementException.class, empty::max);
            assertThrows(NoSuchElementException.class, empty::median);
            assertThrows(NoSuchElementException.class, empty::lowerMedian);
            assertTrue(empty.average().isEmpty());
            assertEquals(0, empty.sum());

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

            int[] invoked = { 0 };
            empty.forEach(v -> invoked[0]++);
            assertEquals(0, invoked[0]);

            assertEquals(0, empty.stream().count());
            assertEquals("()", empty.toString());
            assertEquals(1, empty.hashCode());
            assertTrue(empty.equals(empty));
            assertTrue(empty.equals(new CharTuple0()));
            assertFalse(empty.equals(null));
            assertFalse(empty.equals("()"));
            assertFalse(empty.equals(CharTuple.of('\0')));
        }

        @Test
        void unsortedTuple4PreservesValuesAcrossOperations() {
            final CharTuple4 tuple = CharTuple.of('d', 'a', 'c', 'b');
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
    }

    @SuppressWarnings("deprecation")
    private static CharTuple<?> createWithOf(char[] values) {
        return switch (values.length) {
            case 0 -> CharTuple.of();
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

    @SuppressWarnings("deprecation")
    private static char[] publicFields(CharTuple<?> tuple) {
        return switch (tuple) {
            case CharTuple0 ignored -> new char[0];
            case CharTuple1 t -> new char[] { t._1 };
            case CharTuple2 t -> new char[] { t._1, t._2 };
            case CharTuple3 t -> new char[] { t._1, t._2, t._3 };
            case CharTuple4 t -> new char[] { t._1, t._2, t._3, t._4 };
            case CharTuple5 t -> new char[] { t._1, t._2, t._3, t._4, t._5 };
            case CharTuple6 t -> new char[] { t._1, t._2, t._3, t._4, t._5, t._6 };
            case CharTuple7 t -> new char[] { t._1, t._2, t._3, t._4, t._5, t._6, t._7 };
            case CharTuple8 t -> new char[] { t._1, t._2, t._3, t._4, t._5, t._6, t._7, t._8 };
            case CharTuple9 t -> new char[] { t._1, t._2, t._3, t._4, t._5, t._6, t._7, t._8, t._9 };
        };
    }

    private static char[] sampleValues(int arity) {
        char[] values = { 'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i' };
        return java.util.Arrays.copyOf(values, arity);
    }
}
