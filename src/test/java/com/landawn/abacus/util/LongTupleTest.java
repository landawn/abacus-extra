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
import java.util.concurrent.atomic.AtomicLong;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import com.landawn.abacus.util.LongTuple.LongTuple0;
import com.landawn.abacus.util.LongTuple.LongTuple1;
import com.landawn.abacus.util.LongTuple.LongTuple2;
import com.landawn.abacus.util.LongTuple.LongTuple3;
import com.landawn.abacus.util.LongTuple.LongTuple4;
import com.landawn.abacus.util.LongTuple.LongTuple5;
import com.landawn.abacus.util.LongTuple.LongTuple6;
import com.landawn.abacus.util.LongTuple.LongTuple7;
import com.landawn.abacus.util.LongTuple.LongTuple8;
import com.landawn.abacus.util.LongTuple.LongTuple9;
import com.landawn.abacus.util.u.Optional;
import com.landawn.abacus.util.stream.LongStream;

class LongTupleTest {

    /** High-precision reference independent of the order of addition and the production rounding code. */
    private static double exactMean(final long... values) {
        java.math.BigInteger sum = java.math.BigInteger.ZERO;
        for (final long value : values) {
            sum = sum.add(java.math.BigInteger.valueOf(value));
        }

        return new java.math.BigDecimal(sum).divide(java.math.BigDecimal.valueOf(values.length), java.math.MathContext.DECIMAL128).doubleValue();
    }

    @Nested
    class OfTests {

        @ParameterizedTest(name = "of {0}")
        @MethodSource("factoryInputs")
        void of_allArities_preservesFieldsAndOrder(long[] values) {
            LongTuple<?> tuple = createWithOf(values);

            assertEquals(values.length, tuple.arity());
            assertArrayEquals(values, publicFields(tuple));
            assertArrayEquals(values, tuple.toArray());
        }

        private static java.util.stream.Stream<long[]> factoryInputs() {
            return java.util.stream.Stream.of(new long[] { 100L }, new long[] { 1L }, new long[] { 42L }, new long[] { 5L }, new long[] { 100L, 200L },
                    new long[] { 10L, 20L }, new long[] { 1L, 2L }, new long[] { 100L, 200L, 300L }, new long[] { 1L, 2L, 3L },
                    new long[] { 100L, 200L, 300L, 400L }, new long[] { 1L, 2L, 3L, 4L }, new long[] { 100L, 200L, 300L, 400L, 500L },
                    new long[] { 1L, 2L, 3L, 4L, 5L }, new long[] { 100L, 200L, 300L, 400L, 500L, 600L }, new long[] { 1L, 2L, 3L, 4L, 5L, 6L },
                    new long[] { 100L, 200L, 300L, 400L, 500L, 600L, 700L }, new long[] { 1L, 2L, 3L, 4L, 5L, 6L, 7L },
                    new long[] { 100L, 200L, 300L, 400L, 500L, 600L, 700L, 800L }, new long[] { 1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L },
                    new long[] { 100L, 200L, 300L, 400L, 500L, 600L, 700L, 800L, 900L }, new long[] { 1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L });
        }
    }

    @Nested
    class FromTests {

        @ParameterizedTest(name = "from {0}")
        @NullAndEmptySource
        void from_nullOrEmpty_returnsZeroArityTuple(long[] values) {
            LongTuple0 tuple = assertInstanceOf(LongTuple0.class, LongTuple.from(values));
            assertEquals(0, tuple.arity());
        }

        @ParameterizedTest(name = "from {0}")
        @MethodSource("arrayInputs")
        void from_selectsArityAndPreservesEveryField(long[] values, Class<? extends LongTuple<?>> expectedType) {
            LongTuple<?> tuple = assertInstanceOf(expectedType, LongTuple.from(values.clone()));

            assertEquals(values.length, tuple.arity());
            assertArrayEquals(values, publicFields(tuple));
        }

        private static java.util.stream.Stream<Arguments> arrayInputs() {
            return java.util.stream.Stream.of(Arguments.of(new long[] { 100L }, LongTuple1.class), Arguments.of(new long[] { 42L }, LongTuple1.class),
                    Arguments.of(new long[] { 1L }, LongTuple1.class), Arguments.of(new long[] { 10L, 20L }, LongTuple2.class),
                    Arguments.of(new long[] { 1L, 2L }, LongTuple2.class), Arguments.of(new long[] { 1L, 2L, 3L }, LongTuple3.class),
                    Arguments.of(new long[] { 10L, 20L, 30L }, LongTuple3.class), Arguments.of(new long[] { 1L, 2L, 3L, 4L }, LongTuple4.class),
                    Arguments.of(new long[] { 100L, 200L, 300L, 400L, 500L }, LongTuple5.class),
                    Arguments.of(new long[] { 1L, 2L, 3L, 4L, 5L }, LongTuple5.class), Arguments.of(new long[] { 1L, 2L, 3L, 4L, 5L, 6L }, LongTuple6.class),
                    Arguments.of(new long[] { 1L, 2L, 3L, 4L, 5L, 6L, 7L }, LongTuple7.class),
                    Arguments.of(new long[] { 1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L }, LongTuple8.class),
                    Arguments.of(new long[] { 100L, 200L, 300L, 400L, 500L, 600L, 700L, 800L, 900L }, LongTuple9.class),
                    Arguments.of(new long[] { 1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L }, LongTuple9.class));
        }

        @ParameterizedTest(name = "from {0}")
        @MethodSource("oversizedInputs")
        void from_tenElements_rejectsUnsupportedArity(long[] values) {
            assertThrows(IllegalArgumentException.class, () -> LongTuple.from(values));
        }

        private static java.util.stream.Stream<long[]> oversizedInputs() {
            return java.util.stream.Stream.of(new long[10], new long[] { 1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L });
        }

        @Test
        void from_changingSourceArray_preservesFields() {
            long[] arr = new long[] { 1L, 2L, 3L };
            var tuple = assertInstanceOf(LongTuple3.class, LongTuple.from(arr));
            arr[0] = 999L;
            assertEquals(1L, tuple._1);
        }
    }

    @Nested
    class ArityTests {

        @ParameterizedTest(name = "{0}")
        @MethodSource("arityCases")
        void arity_inputCases_returnsElementCount(String scenario, LongTuple<?> tuple, int expected) {
            assertEquals(expected, tuple.arity(), scenario);
        }

        private static java.util.stream.Stream<Arguments> arityCases() {
            return java.util.stream.Stream.of(Arguments.of("from(null)", LongTuple.from(null), 0),
                    Arguments.of("from(new long[0])", LongTuple.from(new long[0]), 0), Arguments.of("of(1L)", LongTuple.of(1L), 1),
                    Arguments.of("of(1L, 2L)", LongTuple.of(1L, 2L), 2), Arguments.of("of(1L, 2L, 3L)", LongTuple.of(1L, 2L, 3L), 3),
                    Arguments.of("of(1L, 2L, 3L, 4L)", LongTuple.of(1L, 2L, 3L, 4L), 4),
                    Arguments.of("of(1L, 2L, 3L, 4L, 5L)", LongTuple.of(1L, 2L, 3L, 4L, 5L), 5),
                    Arguments.of("of(1L, 2L, 3L, 4L, 5L, 6L)", LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L), 6),
                    Arguments.of("of(1L, 2L, 3L, 4L, 5L, 6L, 7L)", LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L), 7),
                    Arguments.of("of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L)", LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L), 8),
                    Arguments.of("of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L)", LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L), 9));
        }

        @Test
        void arity_matchesEveryFactoryOverload() {
            var t0 = assertInstanceOf(LongTuple0.class, LongTuple.from(null));
            LongTuple1 t1 = LongTuple.of(1L);
            LongTuple2 t2 = LongTuple.of(1L, 2L);
            LongTuple3 t3 = LongTuple.of(1L, 2L, 3L);
            LongTuple4 t4 = LongTuple.of(1L, 2L, 3L, 4L);
            LongTuple5 t5 = LongTuple.of(1L, 2L, 3L, 4L, 5L);
            LongTuple6 t6 = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L);
            LongTuple7 t7 = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L);
            LongTuple8 t8 = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L);
            LongTuple9 t9 = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L);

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
        void min_returnsSmallestComponent(long[] values, long expected) {
            assertEquals(expected, createWithOf(values).min());
        }

        private static java.util.stream.Stream<Arguments> minInputs() {
            return java.util.stream.Stream.of(Arguments.of(new long[] { 1L }, 1L), Arguments.of(new long[] { 5L }, 5L), Arguments.of(new long[] { 42L }, 42L),
                    Arguments.of(new long[] { 1L, 2L }, 1L), Arguments.of(new long[] { 3L, 1L }, 1L), Arguments.of(new long[] { 5L, 2L }, 2L),
                    Arguments.of(new long[] { 1L, 2L, 3L }, 1L), Arguments.of(new long[] { 3L, 1L, 2L }, 1L), Arguments.of(new long[] { 5L, 2L, 8L }, 2L),
                    Arguments.of(new long[] { 5L, 2L, 8L, 1L }, 1L));
        }

        @Test
        void min_nullArray_throwsNoSuchElementException() {
            assertThrows(NoSuchElementException.class, () -> LongTuple.from(null).min());
        }

        @Test
        void min_handlesNonemptyAndEmptyTuples() {
            LongTuple.LongTuple3 tuple = LongTuple.of(300L, 100L, 200L);
            assertEquals(100L, tuple.min());

            var empty = assertInstanceOf(LongTuple.LongTuple0.class, LongTuple.from(new long[0]));
            assertThrows(NoSuchElementException.class, () -> empty.min());
        }

        @Test
        void min_mixedSignsAndAscendingValues_returnsSmallestValue() {
            assertEquals(2L, LongTuple.of(5L, 2L, 8L).min());
            assertEquals(1L, LongTuple.of(1L, 2L, 3L, 4L, 5L).min());
            assertEquals(-10L, LongTuple.of(-5L, -10L, 0L).min());
        }

        @Test
        void min_concreteEmptyTuple_throwsNoSuchElementException() {
            var tuple = assertInstanceOf(LongTuple0.class, LongTuple.from(new long[0]));
            assertThrows(NoSuchElementException.class, () -> tuple.min());
        }

        @Test
        void min_emptyBaseTuple_throwsNoSuchElementException() {
            LongTuple<?> tuple = LongTuple.from(null);
            assertThrows(NoSuchElementException.class, () -> tuple.min());
        }

        @Test
        void tuple4_minMaxMedian() {
            LongTuple4 tuple = LongTuple.of(10L, 5L, 15L, 20L);
            assertEquals(5L, tuple.min());
            assertEquals(20L, tuple.max());
            assertEquals(10L, tuple.lowerMedian());
        }
    }

    @Nested
    class MaxTests {

        @ParameterizedTest(name = "max {0} = {1}")
        @MethodSource("maxInputs")
        void max_returnsLargestComponent(long[] values, long expected) {
            assertEquals(expected, createWithOf(values).max());
        }

        private static java.util.stream.Stream<Arguments> maxInputs() {
            return java.util.stream.Stream.of(Arguments.of(new long[] { 1L }, 1L), Arguments.of(new long[] { 5L }, 5L), Arguments.of(new long[] { 42L }, 42L),
                    Arguments.of(new long[] { 1L, 2L }, 2L), Arguments.of(new long[] { 3L, 1L }, 3L), Arguments.of(new long[] { 5L, 2L }, 5L),
                    Arguments.of(new long[] { 1L, 2L, 3L }, 3L), Arguments.of(new long[] { 3L, 1L, 2L }, 3L), Arguments.of(new long[] { 5L, 2L, 8L }, 8L));
        }

        @Test
        void max_nullArray_throwsNoSuchElementException() {
            assertThrows(NoSuchElementException.class, () -> LongTuple.from(null).max());
        }

        @Test
        void max_handlesNonemptyAndEmptyTuples() {
            LongTuple.LongTuple3 tuple = LongTuple.of(300L, 100L, 200L);
            assertEquals(300L, tuple.max());

            var empty = assertInstanceOf(LongTuple.LongTuple0.class, LongTuple.from(new long[0]));
            assertThrows(NoSuchElementException.class, () -> empty.max());
        }

        @Test
        void max_mixedSignsAndAscendingValues_returnsLargestValue() {
            assertEquals(8L, LongTuple.of(5L, 2L, 8L).max());
            assertEquals(5L, LongTuple.of(1L, 2L, 3L, 4L, 5L).max());
            assertEquals(10L, LongTuple.of(-5L, 0L, 10L).max());
        }

        @Test
        void max_concreteEmptyTuple_throwsNoSuchElementException() {
            var tuple = assertInstanceOf(LongTuple0.class, LongTuple.from(new long[0]));
            assertThrows(NoSuchElementException.class, () -> tuple.max());
        }

        @Test
        void max_emptyBaseTuple_throwsNoSuchElementException() {
            LongTuple<?> tuple = LongTuple.from(null);
            assertThrows(NoSuchElementException.class, () -> tuple.max());
        }
    }

    @Nested
    class SumTests {

        @ParameterizedTest(name = "sum {0} = {1}")
        @MethodSource("sumInputs")
        void sum_addsEveryComponent(long[] values, long expected) {
            assertEquals(expected, createWithOf(values).sum());
        }

        private static java.util.stream.Stream<Arguments> sumInputs() {
            return java.util.stream.Stream.of(Arguments.of(new long[] { 1L }, 1L), Arguments.of(new long[] { 5L }, 5L), Arguments.of(new long[] { 42L }, 42L),
                    Arguments.of(new long[] { 1L, 2L }, 3L), Arguments.of(new long[] { 10L, 20L }, 30L), Arguments.of(new long[] { 1L, 2L, 3L }, 6L),
                    Arguments.of(new long[] { 10L, 20L, 30L }, 60L), Arguments.of(new long[] { 10L, 20L, 30L, 40L, 50L }, 150L));
        }

        @Test
        void sum_overflowWrapsSilently() {
            assertEquals(Long.MIN_VALUE, LongTuple.of(Long.MAX_VALUE, 1L).sum());
            assertEquals(Long.MAX_VALUE, LongTuple.of(Long.MIN_VALUE, -1L).sum());
            assertEquals(-2L, LongTuple.of(Long.MAX_VALUE, Long.MAX_VALUE).sum());
            assertEquals(Long.MAX_VALUE - 1, LongTuple.of(Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE, 1L).sum());
        }

        @Test
        void sum_handlesNonemptyAndEmptyTuples() {
            LongTuple.LongTuple3 tuple = LongTuple.of(100L, 200L, 300L);
            assertEquals(600L, tuple.sum());

            var empty = assertInstanceOf(LongTuple.LongTuple0.class, LongTuple.from(new long[0]));
            assertEquals(0L, empty.sum());
        }

        @Test
        void sum_handlesTriplesFiveValuesAndNullInput() {
            assertEquals(60L, LongTuple.of(10L, 20L, 30L).sum());
            assertEquals(15L, LongTuple.of(1L, 2L, 3L, 4L, 5L).sum());
            assertEquals(0L, LongTuple.from(null).sum());
        }

        @Test
        void sum_concreteEmptyTuple_returnsZero() {
            var tuple = assertInstanceOf(LongTuple0.class, LongTuple.from(new long[0]));
            assertEquals(0L, tuple.sum());
        }

        @Test
        void sum_emptyBaseTuple_returnsZero() {
            LongTuple<?> tuple = LongTuple.from(null);
            assertEquals(0L, tuple.sum());
        }
    }

    @Nested
    class AverageTests {

        @ParameterizedTest(name = "average {0} = {1}")
        @MethodSource("averageInputs")
        void average_returnsArithmeticMean(long[] values, double expected) {
            assertEquals(expected, createWithOf(values).average().getAsDouble());
        }

        private static java.util.stream.Stream<Arguments> averageInputs() {
            return java.util.stream.Stream.of(Arguments.of(new long[] { 1L }, 1d), Arguments.of(new long[] { 1L, 2L }, 1.5d),
                    Arguments.of(new long[] { 1L, 2L, 3L }, 2d));
        }

        @ParameterizedTest(name = "average {0} = {1} within {2}")
        @MethodSource("averageInputsWithinTolerance")
        void average_returnsArithmeticMeanWithinTolerance(long[] values, double expected, double delta) {
            assertEquals(expected, createWithOf(values).average().getAsDouble(), delta);
        }

        private static java.util.stream.Stream<Arguments> averageInputsWithinTolerance() {
            return java.util.stream.Stream.of(Arguments.of(new long[] { 5L }, 5.0, 0.0001), Arguments.of(new long[] { 42L }, 42.0, 0.001),
                    Arguments.of(new long[] { 1L }, 1.0, 0.001), Arguments.of(new long[] { 1L, 3L }, 2.0, 0.0001),
                    Arguments.of(new long[] { 10L, 20L }, 15.0, 0.001), Arguments.of(new long[] { 1L, 2L, 3L }, 2.0, 0.0001),
                    Arguments.of(new long[] { 10L, 20L, 30L }, 20.0, 0.001), Arguments.of(new long[] { 1L, 2L, 3L }, 2.0, 0.001),
                    Arguments.of(new long[] { 10L, 20L, 30L, 40L, 50L, 60L }, 35.0, 0.001));
        }

        @Test
        void average_nullArray_returnsEmptyOptional() {
            assertTrue(LongTuple.from(null).average().isEmpty());
        }

        @Test
        void average_handlesNonemptyAndEmptyTuples() {
            LongTuple.LongTuple3 tuple = LongTuple.of(100L, 200L, 300L);
            assertEquals(200.0, tuple.average().getAsDouble());

            var empty = assertInstanceOf(LongTuple.LongTuple0.class, LongTuple.from(new long[0]));
            assertTrue(empty.average().isEmpty());
        }

        @Test
        void average_threeAndFiveValues_returnsMean() {
            assertEquals(20.0, LongTuple.of(10L, 20L, 30L).average().getAsDouble(), 0.0001);
            assertEquals(3.0, LongTuple.of(1L, 2L, 3L, 4L, 5L).average().getAsDouble(), 0.0001);
        }

        @Test
        void averageDoesNotOverflow() {
            assertEquals(Long.MAX_VALUE, LongTuple.of(Long.MAX_VALUE, Long.MAX_VALUE).average().getAsDouble());
            assertEquals(Long.MIN_VALUE, LongTuple.of(Long.MIN_VALUE, Long.MIN_VALUE).average().getAsDouble());
            assertEquals(-0.5d, LongTuple.of(Long.MAX_VALUE, Long.MIN_VALUE).average().getAsDouble());

            LongTuple.LongTuple8 tuple8 = LongTuple.of(Long.MAX_VALUE, Long.MIN_VALUE, 1L, -1L, 5L, -5L, 9L, -9L);
            assertEquals(-0.125d, tuple8.average().getAsDouble());

            LongTuple.LongTuple9 tuple9 = LongTuple.of(Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE,
                    Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE);
            assertEquals(Long.MAX_VALUE, tuple9.average().getAsDouble());
        }

        @Test
        void average_concreteEmptyTuple_returnsEmptyOptional() {
            var tuple = assertInstanceOf(LongTuple0.class, LongTuple.from(new long[0]));
            assertTrue(tuple.average().isEmpty());
        }

        @Test
        void average_emptyBaseTuple_returnsEmptyOptional() {
            LongTuple<?> tuple = LongTuple.from(null);
            assertTrue(tuple.average().isEmpty());
        }

        @Nested
        class RoundingTests {

            @Test
            void average_roundsOnlyOnceWhenTotalIsNotRepresentable() {
                final long[] values = { 9007199254741009L, 0L, 0L, 0L, 0L };
                assertEquals(1.8014398509482018E15, exactMean(values));
                assertEquals(exactMean(values), LongTuple.from(values).average().getAsDouble());
            }

            @Test
            void average_isIndependentOfPrefixOverflowAndOrder() {
                for (int arity = 3; arity <= 9; arity++) {
                    for (final int sign : new int[] { -1, 1 }) {
                        // The first two values cancel. In reverse order they force a wider sum.
                        // Pick totals for which converting to double before division loses precision.
                        final long total = sign * ((1L << 53) + (arity == 5 ? 3 : 1));
                        final long[] values = new long[arity];
                        values[0] = -sign * Long.MAX_VALUE;
                        values[1] = sign * Long.MAX_VALUE;
                        values[2] = total;
                        final LongTuple<?> tuple = LongTuple.from(values);
                        final LongTuple<?> reversed = tuple.reversed();
                        assertFalse(prefixOverflows(values));
                        assertTrue(prefixOverflows(reversed.toArray()));

                        final double expected = exactMean(values);
                        if (arity != 4 && arity != 8) {
                            assertNotEquals(expected, (double) total / arity);
                        }
                        assertEquals(expected, tuple.average().getAsDouble());
                        assertEquals(expected, reversed.average().getAsDouble());
                    }
                }
            }

            @Test
            void average_documentedExample() {
                assertEquals(3002399751580331.0, LongTuple.of(9007199254740991L, 1L, 1L).average().getAsDouble());
                assertEquals(-3002399751580331.0, LongTuple.of(-9007199254740991L, -1L, -1L).average().getAsDouble());
            }

            @Test
            void average_isCorrectlyRoundedWhenTotalFitsIn2Pow53() {
                assertEquals(exactMean(1L, 2L, 3L), LongTuple.of(1L, 2L, 3L).average().getAsDouble());
                assertEquals(exactMean(-3L, -1L), LongTuple.of(-3L, -1L).average().getAsDouble());
                final long big = (1L << 53) / 3;
                assertEquals(exactMean(big, big, big), LongTuple.of(big, big, big).average().getAsDouble());
            }

            @Test
            void average_isCorrectlyRoundedForPowerOfTwoAritiesWhenTheTotalDoesNotOverflow() {
                // Keep every partial sum within range for arities 2, 4 and 8.
                final long v = Long.MAX_VALUE / 8;
                assertEquals(exactMean(v, v), LongTuple.of(v, v).average().getAsDouble());
                assertEquals(exactMean(v, v, v, v), LongTuple.of(v, v, v, v).average().getAsDouble());
                assertEquals(exactMean(v, v, v, v, v, v, v, v), LongTuple.of(v, v, v, v, v, v, v, v).average().getAsDouble());
            }

            @Test
            void average_powerOfTwoAritiesAreCorrectlyRoundedForTotalsBeyond2Pow53() {
                // Converting the total to double rounds once. Dividing by four or eight only changes the exponent.
                final java.util.Random r = new java.util.Random(20261103L);
                int beyond = 0;
                for (int i = 0; i < 20000; i++) {
                    final int n = i % 2 == 0 ? 4 : 8;
                    final long[] v = new long[n];
                    for (int j = 0; j < n; j++) {
                        v[j] = r.nextLong() >> 3;
                    }
                    assertFalse(prefixOverflows(v));
                    final long total = java.util.Arrays.stream(v).sum();
                    if (Math.abs(total) > 1L << 53 && (long) (double) total != total) {
                        beyond++;
                    }
                    assertEquals(exactMean(v), LongTuple.from(v).average().getAsDouble(), () -> java.util.Arrays.toString(v));
                }
                assertTrue(beyond > 10000, "the sample must exercise totals that do not fit a double exactly, got " + beyond);
            }

            @Test
            void average_isCorrectlyRoundedOnTheOverflowBranch() {
                // The unit above the midpoint must survive even when the total overflows.
                assertTrue(prefixOverflows(Long.MAX_VALUE, 1026L));
                final double got = LongTuple.of(Long.MAX_VALUE, 1026L).average().getAsDouble();
                assertEquals(4.611686018427389E18, exactMean(Long.MAX_VALUE, 1026L));
                assertEquals(exactMean(Long.MAX_VALUE, 1026L), got);
            }

            @Test
            void average_preservesBothSidesOfHalfwayCasesOutsideTheLongRange() {
                for (int n = 2; n <= 9; n++) {
                    // Choose a power of two whose n-fold sum is at least 2^63.
                    final long base = Long.highestOneBit(Long.MAX_VALUE / n) * 2;
                    final long halfUlp = (long) Math.ulp((double) base) / 2;
                    for (final int sign : new int[] { -1, 1 }) {
                        for (final long midpoint : new long[] { base + halfUlp, base + 3 * halfUlp }) {
                            final long[] values = new long[n];
                            java.util.Arrays.fill(values, sign * midpoint);
                            for (int delta = -1; delta <= 1; delta++) {
                                values[0] = sign * (midpoint + delta);
                                final LongTuple<?> tuple = LongTuple.from(values);
                                assertEquals(exactMean(values), tuple.average().getAsDouble(), () -> java.util.Arrays.toString(values));
                                if (n == 2) {
                                    assertEquals(exactMean(values), tuple.median());
                                }
                            }
                        }
                    }
                }
            }

            @Test
            void average_matchesExactMeanAndNAverageForEveryArityWithPrefixOverflow() {
                // Regression guard: every LongTuple2..9 override must return the correctly rounded mean (bit-identical to
                // N.average) whenever a running prefix overflows.
                final java.util.Random r = new java.util.Random(20261206L);
                for (int n = 2; n <= 9; n++) {
                    int overflowing = 0;
                    for (int i = 0; i < 20000; i++) {
                        final long[] v = new long[n];
                        for (int j = 0; j < n; j++) {
                            v[j] = (i & 1) == 0 ? r.nextLong() : (r.nextBoolean() ? Long.MAX_VALUE - r.nextInt(1 << 20) : Long.MIN_VALUE + r.nextInt(1 << 20));
                        }
                        if (!prefixOverflows(v)) {
                            continue;
                        }
                        overflowing++;
                        final LongTuple<?> t = LongTuple.from(v);
                        final double got = t.average().getAsDouble();
                        assertEquals(Double.doubleToLongBits(exactMean(v)), Double.doubleToLongBits(got), () -> java.util.Arrays.toString(v));
                        assertEquals(Double.doubleToLongBits(N.average(v)), Double.doubleToLongBits(got), () -> java.util.Arrays.toString(v));
                    }
                    assertTrue(overflowing > 1000, "arity " + n + " must include enough overflowing prefixes, got " + overflowing);
                }
            }

            /** Detects inputs for which a left-to-right long sum would overflow. */
            private boolean prefixOverflows(final long... xs) {
                long acc = 0;
                for (final long x : xs) {
                    try {
                        acc = Math.addExact(acc, x);
                    } catch (final ArithmeticException e) {
                        return true;
                    }
                }
                return false;
            }

            @Test
            void average_isCorrectlyRoundedOnTheNonOverflowBranch() {
                final java.util.Random r = new java.util.Random(20260916L);
                int checked = 0;
                for (int i = 0; i < 40000; i++) {
                    final int n = 2 + r.nextInt(8);
                    final long[] v = new long[n];
                    for (int j = 0; j < n; j++) {
                        v[j] = r.nextLong();
                    }
                    if (prefixOverflows(v)) {
                        continue;
                    }
                    checked++;
                    final double got = LongTuple.from(v).average().getAsDouble();
                    final double want = exactMean(v);
                    assertEquals(want, got, () -> java.util.Arrays.toString(v));
                }
                assertTrue(checked > 1000, "the sample must actually reach the non-overflow branch, got " + checked);
            }

            @Test
            void average_isExactWhenAnOverflowingPrefixNearlyCancels() {
                // Near-total cancellation of large elements leaves an exact total of -1, so the mean must be the
                // nearest double to -1/9 (the old quotient/remainder fallback returned -0.11111111111111072, 28 ulps off).
                final long[] v = { 6748534329674943672L, 7183318492732822330L, -6748534329674943653L, -7183318492732822325L, -17L, 18L, -5L, -6L, -15L };
                assertTrue(prefixOverflows(v));
                assertEquals(-1L, java.util.Arrays.stream(v).reduce(0L, Long::sum), "the exact total is -1");

                final double got = LongTuple.from(v).average().getAsDouble();
                assertEquals(-0.1111111111111111, exactMean(v));
                assertEquals(exactMean(v), got);
            }

            @Test
            void average_avoidsLongOverflow() {
                // the first documented sentence: overflow is genuinely avoided (unlike sum(), which wraps)
                assertEquals(Long.MAX_VALUE, LongTuple.of(Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE).average().getAsDouble());
                assertEquals(Long.MIN_VALUE, LongTuple.of(Long.MIN_VALUE, Long.MIN_VALUE, Long.MIN_VALUE).average().getAsDouble());
            }

            @Test
            void average_emptyAndSingle() {
                assertFalse(LongTuple.from(new long[0]).average().isPresent());
                assertEquals(7.0, LongTuple.of(7L).average().getAsDouble());
                // 2^53 is exact in double; 2^53 + 1 rounds once on widening to 2^53 (while _1 / lowerMedian() retains 2^53 + 1)
                long exactBoundary = 1L << 53;
                long unrepresentable = exactBoundary + 1L;
                assertEquals(exactBoundary, LongTuple.of(exactBoundary).average().getAsDouble());
                assertEquals(Double.doubleToRawLongBits(unrepresentable), Double.doubleToRawLongBits(LongTuple.of(unrepresentable).average().getAsDouble()));
                assertEquals(Double.doubleToRawLongBits(unrepresentable), Double.doubleToRawLongBits(LongTuple.of(unrepresentable).median()));
                assertEquals(unrepresentable, LongTuple.of(unrepresentable).lowerMedian());
            }
        }
    }

    @Nested
    class MedianTests {

        @Nested
        class PairRoundingTests {

            @Test
            void pairMedian_isCorrectlyRoundedAbove2Pow53() {
                // the old hand-rolled formula widened the exact long quotient sum to double before adding
                // the half-bit, losing the last place here
                assertEquals(9.007199254740994E15, LongTuple.of(9007199254740993L, 9007199254740995L).median());
                assertEquals(9.007199254740994E15, LongTuple.of(18014398509481985L, 2L).median());
                assertEquals(9.007199254740994E15, LongTuple.of(18014398509481986L, 1L).median());
            }

            @Test
            void pairMedian_matchesTheArity4PathOnTheSameMiddlePair() {
                final long a = 9007199254740993L, b = 9007199254740995L;
                assertEquals(LongTuple.of(Long.MIN_VALUE, a, b, Long.MAX_VALUE).median(), LongTuple.of(a, b).median());
                // it also agrees with average() here, because this pair does not overflow the long total
                assertEquals(LongTuple.of(a, b).average().getAsDouble(), LongTuple.of(a, b).median());
            }

            @Test
            void pairMedian_agreesWithAverageOnTheOverflowBranch() {
                // Both median() and average() now round the exact pair total once, so they agree even when _1 + _2
                // overflows long (average() used to be one ulp lower here: 4.611686018427388E18).
                assertEquals(4.611686018427389E18, LongTuple.of(Long.MAX_VALUE, 1026L).median());
                assertEquals(4.611686018427389E18, LongTuple.of(Long.MAX_VALUE, 1026L).average().getAsDouble());
                assertEquals(LongTuple.of(Long.MIN_VALUE, -1026L).median(), LongTuple.of(Long.MIN_VALUE, -1026L).average().getAsDouble());
            }

            @Test
            void pairMedian_documentedExamplesUnchanged() {
                assertEquals(5.0, LongTuple.of(3L, 7L).median());
                assertEquals(15.0, LongTuple.of(10L, 20L).median());
                assertEquals(0.0, LongTuple.of(-5L, 5L).median());
                assertEquals(20.0, LongTuple.of(10L, 30L).median());
                // still no intermediate long overflow
                assertEquals(-0.5, LongTuple.of(Long.MIN_VALUE, Long.MAX_VALUE).median());
            }

            @Test
            void pairMedian_extremesAndNearCancelling() {
                assertEquals(Long.MAX_VALUE, LongTuple.of(Long.MAX_VALUE, Long.MAX_VALUE).median());
                assertEquals(Long.MIN_VALUE, LongTuple.of(Long.MIN_VALUE, Long.MIN_VALUE).median());
                assertEquals(0.0, LongTuple.of(0L, 0L).median());
                assertEquals(500.0, LongTuple.of(-5614431094282083852L, 5614431094282084852L).median());
                assertEquals(-3.5, LongTuple.of(-3L, -4L).median());
            }

            @Test
            void pairMedian_matchesExactReferenceOverRandomPairs() {
                final java.util.Random r = new java.util.Random(20260916L);
                for (int i = 0; i < 50000; i++) {
                    final long a = r.nextLong(), b = r.nextLong();
                    assertEquals(exactMean(a, b), LongTuple.of(a, b).median(), "median() not correctly rounded for " + a + "," + b);
                }
            }
        }

        @Test
        void tuple4_medianAndLowerMedian_all24Permutations() {
            long[][] datasets = { { 1L, 2L, 3L, 4L }, { -5L, -5L, 10L, 10L }, { 7L, 7L, 7L, 7L }, { Long.MIN_VALUE, -1L, 0L, Long.MAX_VALUE },
                    { Long.MIN_VALUE, Long.MIN_VALUE, Long.MAX_VALUE, Long.MAX_VALUE },
                    { Long.MAX_VALUE - 2L, Long.MAX_VALUE - 1L, Long.MAX_VALUE, Long.MAX_VALUE },
                    { Long.MIN_VALUE, Long.MIN_VALUE, Long.MIN_VALUE + 1L, Long.MIN_VALUE + 2L },
                    { 9007199254740992L, 9007199254740993L, 9007199254740995L, 9007199254740996L } };

            for (long[] base : datasets) {
                long[] expected = base.clone();
                java.util.Arrays.sort(expected);
                long expectedLower = expected[1];
                double expectedMedian = LongTuple.of(expected[1], expected[2]).median();

                forEachPermutation(base.clone(), 0, perm -> {
                    LongTuple4 tuple = LongTuple.of(perm[0], perm[1], perm[2], perm[3]);
                    assertEquals(Double.doubleToLongBits(expectedMedian), Double.doubleToLongBits(tuple.median()));
                    assertEquals(expectedLower, tuple.lowerMedian());
                });
            }
        }

        @Test
        void tuple5_medianAndLowerMedian_all120Permutations() {
            long[][] datasets = { { 1L, 2L, 3L, 4L, 5L }, { -10L, -10L, 0L, 5L, 5L }, { 42L, 42L, 42L, 42L, 42L },
                    { Long.MIN_VALUE, -1L, 0L, 1L, Long.MAX_VALUE }, { Long.MIN_VALUE, Long.MIN_VALUE, 0L, Long.MAX_VALUE, Long.MAX_VALUE },
                    { 9007199254740992L, 9007199254740993L, 9007199254740995L, 9007199254740997L, 9007199254740999L } };

            for (long[] base : datasets) {
                long[] expected = base.clone();
                java.util.Arrays.sort(expected);
                long expectedLower = expected[2];
                double expectedMedian = expectedLower;

                forEachPermutation(base.clone(), 0, perm -> {
                    LongTuple5 tuple = LongTuple.of(perm[0], perm[1], perm[2], perm[3], perm[4]);
                    assertEquals(expectedLower, tuple.lowerMedian());
                    assertEquals(Double.doubleToLongBits(expectedMedian), Double.doubleToLongBits(tuple.median()));
                });
            }
        }

        private static void forEachPermutation(long[] arr, int start, java.util.function.Consumer<long[]> action) {
            if (start == arr.length) {
                action.accept(arr);
                return;
            }
            for (int i = start; i < arr.length; i++) {
                long tmp = arr[start];
                arr[start] = arr[i];
                arr[i] = tmp;
                forEachPermutation(arr, start + 1, action);
                arr[i] = arr[start];
                arr[start] = tmp;
            }
        }
    }

    @Nested
    class LowerMedianTests {

        @ParameterizedTest(name = "lowerMedian {0} = {1}")
        @MethodSource("lowerMedianInputs")
        void lowerMedian_selectsLowerMiddleValue(long[] values, long expected) {
            assertEquals(expected, createWithOf(values).lowerMedian());
        }

        private static java.util.stream.Stream<Arguments> lowerMedianInputs() {
            return java.util.stream.Stream.of(Arguments.of(new long[] { 1L }, 1L), Arguments.of(new long[] { 5L }, 5L), Arguments.of(new long[] { 42L }, 42L),
                    Arguments.of(new long[] { 1L, 2L }, 1L), Arguments.of(new long[] { 5L, 2L }, 2L), Arguments.of(new long[] { 1L, 2L, 3L }, 2L),
                    Arguments.of(new long[] { 30L, 10L, 20L }, 20L), Arguments.of(new long[] { 3L, 1L, 2L }, 2L),
                    Arguments.of(new long[] { 1L, 2L, 3L, 4L }, 2L), Arguments.of(new long[] { 1L, 3L, 5L, 7L, 9L, 11L, 13L }, 7L));
        }

        @Test
        void lowerMedian_ascendingPair_returnsFirstComponent() {
            LongTuple2 tuple = LongTuple.of(1L, 2L);
            long median = tuple.lowerMedian();
            assertEquals(1L, median);
        }

        @Test
        void lowerMedian_nullArray_throwsNoSuchElementException() {
            assertThrows(NoSuchElementException.class, () -> LongTuple.from(null).lowerMedian());
        }

        @Test
        void lowerMedian_fourComponents_selectsLowerMiddle() {
            LongTuple4 tuple = LongTuple.of(1L, 2L, 3L, 4L);
            long median = tuple.lowerMedian();
            assertEquals(2L, median);
        }

        @Test
        void lowerMedian_fiveComponents_selectsMiddle() {
            LongTuple5 tuple = LongTuple.of(50L, 10L, 30L, 20L, 40L);
            long median = tuple.lowerMedian();
            assertEquals(30L, median);
        }

        @Test
        void lowerMedian_selectsOrderedComponent() {
            LongTuple.LongTuple3 tuple = LongTuple.of(300L, 100L, 200L);
            assertEquals(200L, tuple.lowerMedian());

            LongTuple.LongTuple4 evenTuple = LongTuple.of(100L, 200L, 300L, 400L);
            assertEquals(200L, evenTuple.lowerMedian()); // even arity returns the lower of the two middle values: 200L

            var empty = assertInstanceOf(LongTuple.LongTuple0.class, LongTuple.from(new long[0]));
            assertThrows(NoSuchElementException.class, () -> empty.lowerMedian());
        }

        @Test
        void lowerMedian_selectsMiddleOrLowerOfMiddlePair() {
            // Odd number of elements - returns middle value
            assertEquals(2L, LongTuple.of(3L, 1L, 2L).lowerMedian());
            assertEquals(3L, LongTuple.of(1L, 2L, 3L, 4L, 5L).lowerMedian());

            // Even number of elements - returns lower middle value
            assertEquals(2L, LongTuple.of(1L, 2L, 3L, 4L).lowerMedian());
        }

        @Test
        void lowerMedian_emptyTuple_throwsNoSuchElementException() {
            var tuple = assertInstanceOf(LongTuple0.class, LongTuple.from(new long[0]));
            assertThrows(NoSuchElementException.class, () -> tuple.lowerMedian());
        }

        @Test
        void lowerMedian_emptyBaseTuple_throwsNoSuchElementException() {
            LongTuple<?> tuple = LongTuple.from(null);
            assertThrows(NoSuchElementException.class, () -> tuple.lowerMedian());
        }
    }

    @Nested
    class ReversedTests {

        @ParameterizedTest(name = "reverse all fields at arity {0}")
        @ValueSource(ints = { 2, 3, 4, 5, 6, 7, 8, 9 })
        void reversed_preservesTypeAndReversesEveryField(int arity) {
            long[] values = sampleValues(arity);
            LongTuple<?> tuple = createWithOf(values);
            LongTuple<?> reversed = tuple.reversed();

            assertInstanceOf(tuple.getClass(), reversed);
            assertArrayEquals(values, publicFields(tuple));
            long[] fields = publicFields(reversed);
            for (int i = 0; i < arity; i++) {
                assertEquals(values[arity - 1 - i], fields[i], "field " + (i + 1));
            }
        }

        @Test
        void reversed_concreteEmptyTuple_returnsSameInstance() {
            var tuple = assertInstanceOf(LongTuple0.class, LongTuple.from(new long[0]));
            LongTuple0 reversed = tuple.reversed();
            assertSame(tuple, reversed);
        }

        @Test
        void reversed_singleton_returnsSameInstance() {
            LongTuple.LongTuple1 tuple = LongTuple.of(1L);
            LongTuple.LongTuple1 reversed = tuple.reversed();
            assertSame(tuple, reversed);
            assertEquals(1L, reversed._1);
        }

        @Test
        void reversed_singleton_preservesComponent() {
            LongTuple1 tuple = LongTuple.of(5L);
            LongTuple1 reversed = tuple.reversed();
            assertEquals(5L, reversed._1);
        }

        @Test
        void reversed_reversesElementOrder() {
            // Test Tuple0
            var empty = assertInstanceOf(LongTuple.LongTuple0.class, LongTuple.from(new long[0]));
            LongTuple.LongTuple0 reversedEmpty = empty.reversed();
            assertEquals(0, reversedEmpty.arity());

            // Test Tuple1
            LongTuple.LongTuple1 tuple1 = LongTuple.of(100L);
            LongTuple.LongTuple1 reversed1 = tuple1.reversed();
            assertEquals(100L, reversed1._1);

            // Test Tuple2
            LongTuple.LongTuple2 tuple2 = LongTuple.of(100L, 200L);
            LongTuple.LongTuple2 reversed2 = tuple2.reversed();
            assertEquals(200L, reversed2._1);
            assertEquals(100L, reversed2._2);

            // Test Tuple3
            LongTuple.LongTuple3 tuple3 = LongTuple.of(100L, 200L, 300L);
            LongTuple.LongTuple3 reversed3 = tuple3.reversed();
            assertEquals(300L, reversed3._1);
            assertEquals(200L, reversed3._2);
            assertEquals(100L, reversed3._3);

            // Test larger tuples
            LongTuple.LongTuple5 tuple5 = LongTuple.of(100L, 200L, 300L, 400L, 500L);
            LongTuple.LongTuple5 reversed5 = tuple5.reversed();
            assertEquals(500L, reversed5._1);
            assertEquals(400L, reversed5._2);
            assertEquals(300L, reversed5._3);
            assertEquals(200L, reversed5._4);
            assertEquals(100L, reversed5._5);
        }

        @Test
        void reversed_nullArray_preservesEmptyValue_zeroSize() {
            LongTuple<?> reversed = LongTuple.from(null).reversed();
            assertEquals(0, reversed.arity());
        }

        @Test
        void reversed_singleton_preservesComponent_fortyTwo() {
            LongTuple1 reversed = LongTuple.of(42L).reversed();
            assertEquals(42L, reversed._1);
        }

        @Test
        void reversed_pair_reversesFieldOrder() {
            LongTuple2 reversed = LongTuple.of(10L, 20L).reversed();
            assertEquals(20L, reversed._1);
            assertEquals(10L, reversed._2);
        }

        @Test
        void reversed_triple_reversesFieldOrder() {
            LongTuple3 reversed = LongTuple.of(1L, 2L, 3L).reversed();
            assertEquals(3L, reversed._1);
            assertEquals(2L, reversed._2);
            assertEquals(1L, reversed._3);
        }

        @Test
        void reversed_concreteEmptyTuple_preservesEmptyValue() {
            var tuple = assertInstanceOf(LongTuple0.class, LongTuple.from(new long[0]));
            LongTuple<LongTuple0> reversed = tuple.reversed();
            assertNotNull(reversed);
            assertEquals(0, reversed.arity());
        }

        @Test
        void reversed_nullArray_preservesEmptyValue() {
            LongTuple<?> tuple = LongTuple.from(null);
            assertNotNull(tuple.reversed());
        }

        @Test
        void reversed_fourComponents_swapsOuterFields() {
            LongTuple4 tuple = LongTuple.of(1L, 2L, 3L, 4L);
            LongTuple4 reversed = tuple.reversed();
            assertEquals(4L, reversed._1);
            assertEquals(3L, reversed._2);
            assertEquals(2L, reversed._3);
            assertEquals(1L, reversed._4);
        }
    }

    @Nested
    class ContainsTests {

        @ParameterizedTest(name = "arity {0}: contains checks every component")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void contains_checksEveryComponentAndRejectsMissingValue(int arity) {
            long[] values = new long[arity];
            for (int i = 0; i < arity; i++) {
                values[i] = i + 1;
            }
            LongTuple<?> tuple = LongTuple.from(values);
            for (long value : values) {
                assertTrue(tuple.contains(value), "missing component " + value);
            }
            assertFalse(tuple.contains(100));
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("containsCases")
        void contains_inputCases_matchExpectedMembership(String scenario, LongTuple<?> tuple, long[] present, long[] absent) {
            for (long value : present) {
                assertTrue(tuple.contains(value), scenario + ": expected to contain " + value);
            }
            for (long value : absent) {
                assertFalse(tuple.contains(value), scenario + ": expected to exclude " + value);
            }
        }

        private static java.util.stream.Stream<Arguments> containsCases() {
            return java.util.stream.Stream.of(Arguments.of("from(new long[0])", LongTuple.from(new long[0]), new long[] {}, new long[] { 1L, 100L }),
                    Arguments.of("from(null)", LongTuple.from(null), new long[] {}, new long[] { 10L, 1L }),
                    Arguments.of("of(100L)", LongTuple.of(100L), new long[] { 100L }, new long[] { 200L }),
                    Arguments.of("of(1L)", LongTuple.of(1L), new long[] { 1L }, new long[] { 99L }),
                    Arguments.of("of(42L)", LongTuple.of(42L), new long[] { 42L }, new long[] { 43L, 100L }),
                    Arguments.of("of(5L)", LongTuple.of(5L), new long[] { 5L }, new long[] { 10L }),
                    Arguments.of("of(10L, 20L)", LongTuple.of(10L, 20L), new long[] { 20L }, new long[] { 40L }),
                    Arguments.of("of(1L, 2L)", LongTuple.of(1L, 2L), new long[] { 1L, 2L }, new long[] { 3L }),
                    Arguments.of("of(100L, 200L, 300L)", LongTuple.of(100L, 200L, 300L), new long[] { 100L, 200L, 300L }, new long[] { 400L }),
                    Arguments.of("of(10L, 20L, 30L)", LongTuple.of(10L, 20L, 30L), new long[] { 20L, 10L, 30L }, new long[] { 40L }),
                    Arguments.of("of(1L, 2L, 3L)", LongTuple.of(1L, 2L, 3L), new long[] { 1L, 2L, 3L }, new long[] { 5L, 99L }),
                    Arguments.of("of(1L, 2L, 3L, 4L)", LongTuple.of(1L, 2L, 3L, 4L), new long[] { 1L, 4L }, new long[] { 5L }),
                    Arguments.of("of(1L, 2L, 3L, 4L, 5L)", LongTuple.of(1L, 2L, 3L, 4L, 5L), new long[] { 1L, 5L }, new long[] { 10L }),
                    Arguments.of("of(1L, 2L, 3L, 4L, 5L, 6L)", LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L), new long[] { 1L, 6L }, new long[] { 7L }),
                    Arguments.of("of(100L, 200L, 300L, 400L, 500L, 600L, 700L)", LongTuple.of(100L, 200L, 300L, 400L, 500L, 600L, 700L), new long[] { 700L },
                            new long[] { 800L }),
                    Arguments.of("of(1L, 2L, 3L, 4L, 5L, 6L, 7L)", LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L), new long[] { 1L, 7L }, new long[] { 8L }),
                    Arguments.of("of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L)", LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L), new long[] { 1L, 8L }, new long[] { 9L }),
                    Arguments.of("of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L)", LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L), new long[] { 1L, 9L },
                            new long[] { 10L }));
        }
    }

    @Nested
    class ToArrayTests {

        @Test
        void toArray_nullArray_returnsEmptyArray() {
            long[] array = LongTuple.from(null).toArray();
            assertEquals(0, array.length);
        }

        @Test
        void toArray_independence() {
            LongTuple3 tuple = LongTuple.of(1L, 2L, 3L);
            long[] arr1 = tuple.toArray();
            long[] arr2 = tuple.toArray();
            arr1[0] = 999L;
            assertEquals(1L, arr2[0]);
        }

        @Test
        void toArray_modification() {
            LongTuple3 tuple = LongTuple.of(1L, 2L, 3L);
            long[] array = tuple.toArray();
            array[0] = 99L;
            assertEquals(1L, tuple._1);
        }

        @Test
        void toArray_preservesElements() {
            LongTuple.LongTuple3 tuple = LongTuple.of(100L, 200L, 300L);
            long[] array = tuple.toArray();
            assertEquals(3, array.length);
            assertEquals(100L, array[0]);
            assertEquals(200L, array[1]);
            assertEquals(300L, array[2]);

            // Ensure it's a copy
            array[0] = 1000L;
            assertEquals(100L, tuple._1);
        }

        @Test
        void toArray_triple_preservesLengthAndOrder() {
            LongTuple3 tuple = LongTuple.of(1L, 2L, 3L);
            long[] array = tuple.toArray();
            assertEquals(3, array.length);
            assertEquals(1L, array[0]);
            assertEquals(2L, array[1]);
            assertEquals(3L, array[2]);
        }

        @Test
        void toArray_triple_mutationLeavesNextExportUnchanged() {
            long[] array = LongTuple.of(1L, 2L, 3L).toArray();
            assertArrayEquals(new long[] { 1L, 2L, 3L }, array);

            // Test that modifications to returned array don't affect tuple
            array[0] = 999L;
            assertEquals(1L, LongTuple.of(1L, 2L, 3L).toArray()[0]);
        }

        @Test
        void toArray_singleton_exportsExpectedArray_fortyTwo() {
            LongTuple1 tuple = LongTuple.of(42L);
            long[] array = tuple.toArray();
            assertArrayEquals(new long[] { 42L }, array);
        }

        @Test
        void toArray_pair_exportsExpectedArray() {
            LongTuple2 tuple = LongTuple.of(10L, 20L);
            long[] array = tuple.toArray();
            assertArrayEquals(new long[] { 10L, 20L }, array);
        }

        @Test
        void toArray_triple_exportsExpectedArray() {
            LongTuple3 tuple = LongTuple.of(1L, 2L, 3L);
            long[] array = tuple.toArray();
            assertArrayEquals(new long[] { 1L, 2L, 3L }, array);
        }

        @Test
        void toArrayModificationDoesNotAffectTuple() {
            LongTuple3 tuple = LongTuple.of(1L, 2L, 3L);
            long[] array = tuple.toArray();
            array[0] = 999L;
            assertEquals(1L, tuple._1);
        }

        @Test
        void toArray_concreteEmptyTuple_returnsEmptyArray() {
            var tuple = assertInstanceOf(LongTuple0.class, LongTuple.from(new long[0]));
            long[] array = tuple.toArray();
            assertEquals(0, array.length);
        }

        @Test
        void toArray_singleton_exportsExpectedArray() {
            LongTuple1 tuple = LongTuple.of(1L);
            long[] array = tuple.toArray();
            assertArrayEquals(new long[] { 1L }, array);
        }
    }

    @Nested
    class ToListTests {

        @Test
        void toList_nullArray_returnsEmptyList() {
            LongList list = LongTuple.from(null).toList();
            assertEquals(0, list.size());
        }

        @Test
        void toList_preservesElements() {
            LongTuple.LongTuple3 tuple = LongTuple.of(100L, 200L, 300L);
            LongList list = tuple.toList();
            assertEquals(3, list.size());
            assertEquals(100L, list.get(0));
            assertEquals(200L, list.get(1));
            assertEquals(300L, list.get(2));
        }

        @Test
        void toList_triple_preservesFirstComponent() {
            LongTuple3 tuple = LongTuple.of(1L, 2L, 3L);
            LongList list = tuple.toList();
            assertEquals(3, list.size());
            assertEquals(1L, list.get(0));
        }

        @Test
        void toList_triple_preservesSizeAndOrder() {
            LongList list = LongTuple.of(1L, 2L, 3L).toList();
            assertNotNull(list);
            assertEquals(3, list.size());
            assertEquals(1L, list.get(0));
            assertEquals(2L, list.get(1));
            assertEquals(3L, list.get(2));
        }

        @Test
        void toList_singleton_preservesSizeAndOrder_fortyTwo() {
            LongTuple1 tuple = LongTuple.of(42L);
            LongList list = tuple.toList();
            assertEquals(1, list.size());
            assertEquals(42L, list.get(0));
        }

        @Test
        void toList_pair_preservesSizeAndOrder() {
            LongTuple2 tuple = LongTuple.of(10L, 20L);
            LongList list = tuple.toList();
            assertEquals(2, list.size());
            assertEquals(10L, list.get(0));
            assertEquals(20L, list.get(1));
        }

        @Test
        void toList_triple_preservesLastComponent() {
            LongTuple3 tuple = LongTuple.of(1L, 2L, 3L);
            LongList list = tuple.toList();
            assertEquals(3, list.size());
            assertEquals(3L, list.get(2));
        }

        @Test
        void toList_concreteEmptyTuple_returnsEmptyList() {
            var tuple = assertInstanceOf(LongTuple0.class, LongTuple.from(new long[0]));
            LongList list = tuple.toList();
            assertEquals(0, list.size());
        }

        @Test
        void toList_singleton_preservesSizeAndOrder() {
            LongTuple1 tuple = LongTuple.of(1L);
            LongList list = tuple.toList();
            assertEquals(1, list.size());
            assertEquals(1L, list.get(0));
        }

        @Test
        void toList_triple_preservesSizeAndOrder_startsWithOne() {
            LongTuple3 tuple = LongTuple.of(1L, 2L, 3L);
            LongList list = tuple.toList();
            assertEquals(3, list.size());
            assertEquals(1L, list.get(0));
            assertEquals(2L, list.get(1));
            assertEquals(3L, list.get(2));
        }

        @Test
        void toList_aritiesFourToNine_preservesSizeAndOrder() {
            LongTuple4 tuple4 = LongTuple.of(1L, 2L, 3L, 4L);
            LongList list4 = tuple4.toList();
            assertEquals(4, list4.size());
            assertEquals(4L, list4.get(3));

            LongTuple9 tuple9 = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L);
            LongList list9 = tuple9.toList();
            assertEquals(9, list9.size());
            assertEquals(9L, list9.get(8));
        }
    }

    @Nested
    class ForEachTests {

        @ParameterizedTest(name = "one callback per component at arity {0}")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void forEach_callsConsumerOncePerComponent(int arity) {
            LongTuple<?> tuple = createWithOf(sampleValues(arity));
            List<Integer> count = new ArrayList<>();
            tuple.forEach(v -> count.add(1));
            assertEquals(arity, count.size());
        }

        @ParameterizedTest(name = "collects {0}")
        @MethodSource("collectsInputs")
        void forEach_collectsEveryComponent(long[] input) {
            LongTuple<?> tuple = createWithOf(input);
            List<Long> values = new ArrayList<>();
            tuple.forEach(values::add);
            assertEquals(input.length, values.size());
        }

        private static java.util.stream.Stream<long[]> collectsInputs() {
            return java.util.stream.Stream.of(new long[] { 1L, 2L, 3L }, new long[] { 1L, 2L, 3L, 4L, 5L });
        }

        @Test
        void forEach_pair_collectsComponentsInOrder() throws Exception {
            LongTuple2 tuple = LongTuple.of(1L, 2L);
            List<Long> values = new ArrayList<>();
            tuple.forEach(values::add);
            assertEquals(2, values.size());
            assertEquals(1L, values.get(0).longValue());
            assertEquals(2L, values.get(1).longValue());
        }

        @Test
        void forEach_nullArray_skipsConsumer() {
            AtomicLong sum = new AtomicLong(0);
            LongTuple.from(null).forEach(sum::addAndGet);
            assertEquals(0L, sum.get());
        }

        @Test
        void forEach_singleton_accumulatesComponentSum() {
            LongTuple1 tuple = LongTuple.of(42L);
            AtomicLong sum = new AtomicLong(0);
            tuple.forEach(value -> sum.addAndGet(value));
            assertEquals(42L, sum.get());
        }

        @Test
        void forEach_pair_accumulatesComponentSum() {
            LongTuple2 tuple = LongTuple.of(10L, 20L);
            AtomicLong sum = new AtomicLong(0);
            tuple.forEach(value -> sum.addAndGet(value));
            assertEquals(30L, sum.get());
        }

        @Test
        void forEach_triple_accumulatesComponentSum_startsWithOne() {
            LongTuple3 tuple = LongTuple.of(1L, 2L, 3L);
            AtomicLong sum = new AtomicLong(0);
            tuple.forEach(value -> sum.addAndGet(value));
            assertEquals(6L, sum.get());
        }

        @Test
        void forEach_visitsElements() {
            LongTuple.LongTuple3 tuple = LongTuple.of(100L, 200L, 300L);
            long[] sum = { 0L };
            tuple.forEach(l -> sum[0] += l);
            assertEquals(600L, sum[0]);

            // Test Tuple2 forEach
            LongTuple.LongTuple2 tuple2 = LongTuple.of(100L, 200L);
            int[] count = { 0 };
            tuple2.forEach(l -> count[0]++);
            assertEquals(2, count[0]);
        }

        @Test
        void forEach_triple_accumulatesComponentSum() {
            LongTuple3 tuple = LongTuple.of(1L, 2L, 3L);
            AtomicLong sum = new AtomicLong(0);
            tuple.forEach(sum::addAndGet);
            assertEquals(6L, sum.get());
        }

        @Test
        void forEach_concreteEmptyTuple_skipsConsumer() {
            var tuple = assertInstanceOf(LongTuple0.class, LongTuple.from(new long[0]));
            List<Long> result = new ArrayList<>();
            tuple.forEach(i -> result.add(i));
            assertEquals(0, result.size());
        }

        @Test
        void forEach_singleton_visitsComponentsInOrder() {
            LongTuple1 tuple = LongTuple.of(1L);
            List<Long> result = new ArrayList<>();
            tuple.forEach(i -> result.add(i));
            assertEquals(1, result.size());
            assertEquals(Long.valueOf(1L), result.get(0));
        }

        @Test
        void forEach_pair_visitsComponentsInOrder() {
            LongTuple2 tuple = LongTuple.of(10L, 20L);
            List<Long> result = new ArrayList<>();
            tuple.forEach(i -> result.add(i));
            assertEquals(2, result.size());
            assertEquals(Long.valueOf(10L), result.get(0));
            assertEquals(Long.valueOf(20L), result.get(1));
        }

        @Test
        void forEach_triple_visitsComponentsInOrder() {
            LongTuple3 tuple = LongTuple.of(1L, 2L, 3L);
            List<Long> result = new ArrayList<>();
            tuple.forEach(i -> result.add(i));
            assertEquals(3, result.size());
            assertEquals(Long.valueOf(1L), result.get(0));
            assertEquals(Long.valueOf(2L), result.get(1));
            assertEquals(Long.valueOf(3L), result.get(2));
        }

        @Test
        void forEach_triple_visitsComponentsInOrder_multiplesOfTen() {
            LongTuple3 tuple = LongTuple.of(10L, 20L, 30L);
            List<Long> result = new ArrayList<>();
            tuple.forEach(i -> result.add(i));
            assertEquals(3, result.size());
            assertEquals(Long.valueOf(30L), result.get(2));
        }

        @Test
        void forEach_fourComponents_visitsComponentsInOrder() {
            LongTuple4 tuple = LongTuple.of(1L, 2L, 3L, 4L);
            List<Long> result = new ArrayList<>();
            tuple.forEach(i -> result.add(i));
            assertEquals(4, result.size());
            assertEquals(Long.valueOf(4L), result.get(3));
        }
    }

    @Nested
    class StreamTests {

        @Test
        void stream_nullArray_sumsComponents() {
            long sum = LongTuple.from(null).stream().sum();
            assertEquals(0L, sum);
        }

        @Test
        void stream_singleton_sumsComponents_inlineStream() {
            LongTuple1 tuple = LongTuple.of(42L);
            long sum = tuple.stream().sum();
            assertEquals(42L, sum);
        }

        @Test
        void stream_pair_sumsComponents() {
            LongTuple2 tuple = LongTuple.of(10L, 20L);
            long sum = tuple.stream().sum();
            assertEquals(30L, sum);
        }

        @Test
        void stream_triple_sumsComponents_inlineStream() {
            LongTuple3 tuple = LongTuple.of(1L, 2L, 3L);
            long sum = tuple.stream().sum();
            assertEquals(6L, sum);
        }

        @Test
        void stream_visitsElements() {
            LongTuple.LongTuple3 tuple = LongTuple.of(100L, 200L, 300L);
            long[] array = tuple.stream().toArray();
            assertEquals(3, array.length);
            assertEquals(100L, array[0]);
            assertEquals(200L, array[1]);
            assertEquals(300L, array[2]);

            long count = tuple.stream().filter(l -> l > 150L).count();
            assertEquals(2, count);
        }

        @Test
        void stream_triple_sumsComponents() {
            long sum = LongTuple.of(1L, 2L, 3L).stream().sum();
            assertEquals(6L, sum);
        }

        @Test
        void stream_concreteEmptyTuple_countsComponents() {
            var tuple = assertInstanceOf(LongTuple0.class, LongTuple.from(new long[0]));
            LongStream stream = tuple.stream();
            assertEquals(0, stream.count());
        }

        @Test
        void stream_singleton_sumsComponents() {
            LongTuple1 tuple = LongTuple.of(1L);
            LongStream stream = tuple.stream();
            assertEquals(1L, stream.sum());
        }

        @Test
        void stream_triple_sumsComponents_startsWithOne() {
            LongTuple3 tuple = LongTuple.of(1L, 2L, 3L);
            LongStream stream = tuple.stream();
            assertEquals(6L, stream.sum());
        }

        @Test
        void stream_aritiesFourToNine_sumsComponents() {
            LongTuple4 tuple4 = LongTuple.of(1L, 2L, 3L, 4L);
            assertEquals(10L, tuple4.stream().sum());

            LongTuple9 tuple9 = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L);
            assertEquals(45L, tuple9.stream().sum());
        }

        @Test
        void streamExportsAreIndependentForArities1To9() {
            for (int arity = 1; arity <= 9; arity++) {
                long[] input = new long[arity];
                for (int i = 0; i < arity; i++) {
                    input[i] = i * 7L - 11L;
                }

                LongTuple<?> tuple = LongTuple.from(input);
                long[] first = tuple.stream().toArray();
                long[] second = tuple.stream().toArray();
                assertNotSame(first, second, "arity=" + arity);
                assertArrayEquals(input, first, "arity=" + arity);
                first[0]++;
                assertArrayEquals(input, second);
                assertArrayEquals(input, tuple.toArray());
            }
        }
    }

    @Nested
    class AcceptTests {

        @Test
        void accept_pair_combinesComponentsInConsumer_atomicResult() {
            LongTuple2 tuple = LongTuple.of(3L, 4L);
            AtomicLong result = new AtomicLong(0);
            tuple.accept((a, b) -> result.set(a + b));
            assertEquals(7L, result.get());
        }

        @Test
        void accept_triple_combinesComponentsInConsumer_atomicResult() {
            LongTuple3 tuple = LongTuple.of(1L, 2L, 3L);
            AtomicLong result = new AtomicLong(0);
            tuple.accept((a, b, c) -> result.set(a + b + c));
            assertEquals(6L, result.get());
        }

        @Test
        void accept_pair_combinesComponentsInConsumer() {
            LongTuple2 pair = LongTuple.of(3L, 4L);
            AtomicLong sum = new AtomicLong(0);
            pair.accept((a, b) -> sum.set(a + b));
            assertEquals(7L, sum.get());
        }

        @Test
        void accept2_exception() throws Exception {
            LongTuple2 pair = LongTuple.of(3L, 4L);
            assertThrows(IllegalArgumentException.class, () -> pair.accept((a, b) -> {
                throw new IllegalArgumentException("test");
            }));
        }

        @Test
        void accept_triple_combinesComponentsInConsumer() {
            LongTuple3 triple = LongTuple.of(3L, 4L, 5L);
            AtomicLong sum = new AtomicLong(0);
            triple.accept((a, b, c) -> sum.set(a + b + c));
            assertEquals(12L, sum.get());
        }

        @Test
        void accept_triple_passesTupleToConsumer() {
            LongTuple3 tuple = LongTuple.of(1L, 2L, 3L);
            List<Long> result = new ArrayList<>();
            tuple.accept(t -> {
                result.add(t._1);
                result.add(t._2);
                result.add(t._3);
            });
            assertEquals(3, result.size());
            assertEquals(1L, result.get(0));
            assertEquals(2L, result.get(1));
            assertEquals(3L, result.get(2));
        }

        @Test
        void accept_pair_writesSumToArray() throws Exception {
            LongTuple2 tuple = LongTuple.of(3L, 4L);
            final long[] result = new long[1];
            tuple.accept((a, b) -> result[0] = a + b);
            assertEquals(7L, result[0]);
        }

        @Test
        void accept_pair_invokesConsumerOnce() {
            LongTuple.LongTuple2 tuple = LongTuple.of(1L, 2L);
            List<Integer> count = new ArrayList<>();
            tuple.accept((a, b) -> count.add(1));
            assertEquals(1, count.size());
        }

        @Test
        void accept_triple_writesSumToArray() throws Exception {
            LongTuple3 tuple = LongTuple.of(1L, 2L, 3L);
            final long[] result = new long[1];
            tuple.accept((a, b, c) -> result[0] = a + b + c);
            assertEquals(6L, result[0]);
        }

        @Test
        void accept_triple_invokesConsumerOnce() {
            LongTuple.LongTuple3 tuple = LongTuple.of(1L, 2L, 3L);
            List<Integer> count = new ArrayList<>();
            tuple.accept((a, b, c) -> count.add(1));
            assertEquals(1, count.size());
        }

        @Test
        void accept_pair_passesComponentsInOrder() {
            LongTuple2 tuple = LongTuple.of(3L, 4L);
            List<Long> result = new ArrayList<>();
            tuple.accept((a, b) -> {
                result.add(a);
                result.add(b);
            });
            assertEquals(2, result.size());
            assertEquals(Long.valueOf(3L), result.get(0));
            assertEquals(Long.valueOf(4L), result.get(1));
        }

        @Test
        void accept_triple_passesComponentsInOrder() {
            LongTuple3 tuple = LongTuple.of(1L, 2L, 3L);
            List<Long> result = new ArrayList<>();
            tuple.accept((a, b, c) -> {
                result.add(a);
                result.add(b);
                result.add(c);
            });
            assertEquals(3, result.size());
            assertEquals(Long.valueOf(1L), result.get(0));
            assertEquals(Long.valueOf(2L), result.get(1));
            assertEquals(Long.valueOf(3L), result.get(2));
        }
    }

    @Nested
    class MapTests {

        @Test
        void map_pair_computesProduct() throws Exception {
            LongTuple2 tuple = LongTuple.of(3L, 4L);
            Long result = tuple.map((a, b) -> a * b);
            assertEquals(12L, result.longValue());
        }

        @Test
        void map_pair_returnsConstantFromMapper() {
            LongTuple.LongTuple2 tuple = LongTuple.of(1L, 2L);
            String result = tuple.map((a, b) -> "test");
            assertNotNull(result);
        }

        @Test
        void map_triple_computesProduct_startsWithOne() throws Exception {
            LongTuple3 tuple = LongTuple.of(1L, 2L, 3L);
            Long result = tuple.map((a, b, c) -> a * b * c);
            assertEquals(6L, result.longValue());
        }

        @Test
        void map_triple_returnsConstantFromMapper() {
            LongTuple.LongTuple3 tuple = LongTuple.of(1L, 2L, 3L);
            String result = tuple.map((a, b, c) -> "test");
            assertNotNull(result);
        }

        @Test
        void map_pair_computesRemainder_multiplesOfTen() {
            LongTuple2 tuple = LongTuple.of(10L, 3L);
            long result = tuple.map((a, b) -> a % b);
            assertEquals(1L, result);
        }

        @Test
        void map_pair_formatsComponents_multiplesOfTen() {
            LongTuple2 tuple = LongTuple.of(10L, 20L);
            String result = tuple.map((a, b) -> "Sum: " + (a + b));
            assertEquals("Sum: 30", result);
        }

        @Test
        void map_triple_computesProduct_startsWithTwo() {
            LongTuple3 tuple = LongTuple.of(2L, 3L, 4L);
            long result = tuple.map((a, b, c) -> a * b * c);
            assertEquals(24L, result);
        }

        @Test
        void map_triple_identifiesPythagoreanTriple() {
            LongTuple3 tuple = LongTuple.of(3L, 4L, 5L);
            String result = tuple.map((a, b, c) -> {
                if (a * a + b * b == c * c) {
                    return "Pythagorean triple!";
                }
                return "Not a Pythagorean triple";
            });
            assertEquals("Pythagorean triple!", result);
        }

        @Test
        void map_pair_formatsComponents() {
            // LongTuple.LongTuple2 dimensions = LongTuple.of(5L, 10L);
            // Long area = dimensions.map((width, height) -> width * height);  // 50
            LongTuple.LongTuple2 dimensions = LongTuple.of(5L, 10L);
            Long longArea = dimensions.map((width, height) -> width * height);
            assertEquals(50L, longArea);

            // LongTuple.LongTuple2 coords = LongTuple.of(3L, 4L);
            // String result = coords.map((x, y) -> "(" + x + ", " + y + ")");  // "(3, 4)"
            LongTuple.LongTuple2 coords = LongTuple.of(3L, 4L);
            String result = coords.map((x, y) -> "(" + x + ", " + y + ")");
            assertEquals("(3, 4)", result);
        }

        @Test
        void map2_exception() {
            LongTuple2 pair = LongTuple.of(3L, 4L);
            assertThrows(IllegalArgumentException.class, () -> pair.map((a, b) -> {
                throw new IllegalArgumentException("test");
            }));
        }

        @Test
        void map_pair_computesRemainder() {
            LongTuple2 pair = LongTuple.of(10L, 3L);
            long remainder = pair.map((a, b) -> a % b);
            assertEquals(1L, remainder);
        }

        @Test
        void map_triple_formatsComponents() {
            // LongTuple.LongTuple3 triple = LongTuple.of(2L, 3L, 4L);
            // long volume = triple.map((l, w, h) -> l * w * h);   // 24
            LongTuple.LongTuple3 triple = LongTuple.of(2L, 3L, 4L);
            long volume = triple.map((l, w, h) -> l * w * h);
            assertEquals(24L, volume);

            // LongTuple.LongTuple3 dimensions2 = LongTuple.of(10L, 20L, 30L);
            // String formatted = dimensions2.map((x, y, z) -> x + "x" + y + "x" + z);  // "10x20x30"
            LongTuple.LongTuple3 dimensions2 = LongTuple.of(10L, 20L, 30L);
            String formatted = dimensions2.map((x, y, z) -> x + "x" + y + "x" + z);
            assertEquals("10x20x30", formatted);

            // LongTuple.LongTuple3 values = LongTuple.of(1L, 2L, 3L);
            // Double avg = values.map((a, b, c) -> (a + b + c) / 3.0);  // 2.0
            LongTuple.LongTuple3 values = LongTuple.of(1L, 2L, 3L);
            Double avg = values.map((a, b, c) -> (a + b + c) / 3.0);
            assertEquals(2.0, avg, 0.001);
        }

        @Test
        void map_triple_computesProduct() {
            LongTuple3 triple = LongTuple.of(2L, 3L, 4L);
            long volume = triple.map((l, w, h) -> l * w * h);
            assertEquals(24L, volume);
        }

        @Test
        void map_triple_sumsFieldsUsingTupleMapper() {
            LongTuple3 tuple = LongTuple.of(1L, 2L, 3L);
            long result = tuple.map(t -> t._1 + t._2 + t._3);
            assertEquals(6L, result);
        }

        @Test
        void map_pair_computesProduct_startsWithThree() {
            LongTuple2 tuple = LongTuple.of(3L, 4L);
            long result = tuple.map((a, b) -> a * b);
            assertEquals(12L, result);
        }

        @Test
        void map_triple_computesProduct_productOfFirstThreeIntegers() {
            LongTuple3 tuple = LongTuple.of(1L, 2L, 3L);
            long result = tuple.map((a, b, c) -> a * b * c);
            assertEquals(6L, result);
        }
    }

    @Nested
    class FilterTests {

        @Test
        void filter_pair_keepsOnlyMatchingValues() {
            LongTuple.LongTuple2 tuple = LongTuple.of(1L, 2L);
            assertTrue(tuple.filter((a, b) -> true).isPresent());
            assertFalse(tuple.filter((a, b) -> false).isPresent());
        }

        @Test
        void filter_pair_nonMatchReturnsEmpty() throws Exception {
            LongTuple2 tuple = LongTuple.of(1L, 1L);
            Optional<LongTuple2> result = tuple.filter((a, b) -> a + b > 5);
            assertFalse(result.isPresent());
        }

        @Test
        void filter_pair_matchReturnsPresentValue() throws Exception {
            LongTuple2 tuple = LongTuple.of(3L, 4L);
            Optional<LongTuple2> result = tuple.filter((a, b) -> a + b > 5);
            assertTrue(result.isPresent());
            assertEquals(tuple, result.get());
        }

        @Test
        void filter_triple_sumAboveFive_returnsPresentValue() throws Exception {
            LongTuple3 tuple = LongTuple.of(1L, 2L, 3L);
            Optional<LongTuple3> result = tuple.filter((a, b, c) -> a + b + c > 5);
            assertTrue(result.isPresent());
        }

        @Test
        void filter_triple_keepsOnlyMatchingValues() {
            LongTuple.LongTuple3 tuple = LongTuple.of(1L, 2L, 3L);
            assertTrue(tuple.filter((a, b, c) -> true).isPresent());
            assertFalse(tuple.filter((a, b, c) -> false).isPresent());
        }

        @Test
        void filter_pair_matchReturnsPresentValue_ascendingOrder() {
            LongTuple2 tuple = LongTuple.of(10L, 20L);
            Optional<LongTuple2> result = tuple.filter((a, b) -> a < b);
            assertTrue(result.isPresent());
            assertEquals(tuple, result.get());
        }

        @Test
        void filter_pair_nonMatchReturnsEmpty_multiplesOfTen() {
            LongTuple2 tuple = LongTuple.of(10L, 20L);
            Optional<LongTuple2> result = tuple.filter((a, b) -> a > b);
            assertFalse(result.isPresent());
        }

        @Test
        void filter_triple_matchReturnsPresentValue_startsWithOne() {
            LongTuple3 tuple = LongTuple.of(1L, 2L, 3L);
            Optional<LongTuple3> result = tuple.filter((a, b, c) -> a < b && b < c);
            assertTrue(result.isPresent());
        }

        @Test
        void filter_triple_nonMatchReturnsEmpty_startsWithOne() {
            LongTuple3 tuple = LongTuple.of(1L, 2L, 3L);
            Optional<LongTuple3> result = tuple.filter((a, b, c) -> a > b);
            assertFalse(result.isPresent());
        }

        @Test
        void filter_pair_keepsOnlyMatchingValues_multiplesOfTen() {
            // LongTuple.LongTuple2 pair = LongTuple.of(10L, 20L);
            // u.Optional<LongTuple.LongTuple2> result = pair.filter((a, b) -> a < b);   // Optional containing the tuple
            LongTuple.LongTuple2 pair = LongTuple.of(10L, 20L);
            Optional<LongTuple.LongTuple2> result = pair.filter((a, b) -> a < b);
            assertTrue(result.isPresent());

            // LongTuple.LongTuple2 values = LongTuple.of(5L, 3L);
            // u.Optional<LongTuple.LongTuple2> empty = values.filter((a, b) -> a < b);  // Empty Optional
            LongTuple.LongTuple2 values = LongTuple.of(5L, 3L);
            Optional<LongTuple.LongTuple2> empty = values.filter((a, b) -> a < b);
            assertFalse(empty.isPresent());
        }

        @Test
        void filter2_exception() {
            LongTuple2 pair = LongTuple.of(3L, 4L);
            assertThrows(IllegalArgumentException.class, () -> pair.filter((a, b) -> {
                throw new IllegalArgumentException("test");
            }));
        }

        @Test
        void filter_pair_nonMatchReturnsEmpty_ascendingOrder() {
            LongTuple2 pair = LongTuple.of(20L, 10L);
            Optional<LongTuple2> result = pair.filter((a, b) -> a < b);
            assertFalse(result.isPresent());
        }

        @Test
        void filter_pair_matchReturnsPresentValue_multiplesOfTen() {
            LongTuple2 pair = LongTuple.of(10L, 20L);
            Optional<LongTuple2> result = pair.filter((a, b) -> a < b);
            assertTrue(result.isPresent());
            assertEquals(pair, result.get());
        }

        @Test
        void filter_triple_keepsOnlyMatchingValues_startsWithOne() {
            // LongTuple.LongTuple3 triple = LongTuple.of(1L, 2L, 3L);
            // result = triple.filter((a, b, c) -> a < b && b < c);   // Optional containing the tuple
            LongTuple.LongTuple3 triple = LongTuple.of(1L, 2L, 3L);
            Optional<LongTuple.LongTuple3> result = triple.filter((a, b, c) -> a < b && b < c);
            assertTrue(result.isPresent());

            // LongTuple.LongTuple3 descending = LongTuple.of(5L, 4L, 3L);
            // empty = descending.filter((a, b, c) -> a < b && b < c);  // Empty Optional
            LongTuple.LongTuple3 descending = LongTuple.of(5L, 4L, 3L);
            Optional<LongTuple.LongTuple3> empty = descending.filter((a, b, c) -> a < b && b < c);
            assertFalse(empty.isPresent());
        }

        @Test
        void filter_triple_nonMatchReturnsEmpty() {
            LongTuple3 triple = LongTuple.of(3L, 2L, 1L);
            Optional<LongTuple3> result = triple.filter((a, b, c) -> a < b && b < c);
            assertFalse(result.isPresent());
        }

        @Test
        void filter_triple_matchReturnsPresentValue() {
            LongTuple3 triple = LongTuple.of(1L, 2L, 3L);
            Optional<LongTuple3> result = triple.filter((a, b, c) -> a < b && b < c);
            assertTrue(result.isPresent());
            assertEquals(triple, result.get());
        }

        @Test
        void filter_triple_matchReturnsPresentValue_tupleCallback() {
            LongTuple3 tuple = LongTuple.of(1L, 2L, 3L);
            var result = tuple.filter(t -> t._1 == 1L);
            assertTrue(result.isPresent());
            assertEquals(tuple, result.get());
        }

        @Test
        void filter_triple_nonMatchReturnsEmpty_tupleCallback() {
            LongTuple3 tuple = LongTuple.of(1L, 2L, 3L);
            var result = tuple.filter(t -> t._1 == 99L);
            assertFalse(result.isPresent());
        }

        @Test
        void filter_pair_nonMatchReturnsEmpty_sumAboveTen() {
            LongTuple2 tuple = LongTuple.of(3L, 4L);
            var result = tuple.filter((a, b) -> a + b > 10L);
            assertFalse(result.isPresent());
        }

        @Test
        void filter_pair_matchReturnsPresentValue_sumAboveFive() {
            LongTuple2 tuple = LongTuple.of(3L, 4L);
            var result = tuple.filter((a, b) -> a + b > 5L);
            assertTrue(result.isPresent());
            assertEquals(tuple, result.get());
        }

        @Test
        void filter_triple_nonMatchReturnsEmpty_sumAboveTen() {
            LongTuple3 tuple = LongTuple.of(1L, 2L, 3L);
            var result = tuple.filter((a, b, c) -> a + b + c > 10L);
            assertFalse(result.isPresent());
        }

        @Test
        void filter_triple_matchReturnsPresentValue_sumAboveFive() {
            LongTuple3 tuple = LongTuple.of(1L, 2L, 3L);
            var result = tuple.filter((a, b, c) -> a + b + c > 5L);
            assertTrue(result.isPresent());
            assertEquals(tuple, result.get());
        }
    }

    @Nested
    class ToOptionalTests {

        @Test
        void toOptional_wrapsValue() {
            LongTuple3 tuple = LongTuple.of(1L, 2L, 3L);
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
            long[] values = sampleValues(arity);
            LongTuple<?> first = createWithOf(values);
            LongTuple<?> second = createWithOf(values);

            assertEquals(first.hashCode(), second.hashCode());
        }

        @ParameterizedTest(name = "ordered element hashes at arity {0}")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void hashCode_allNonemptyArities_combinesEachElementOnce(int arity) {
            long[] values = { Long.MIN_VALUE, 7L, Long.MAX_VALUE, -23L, 0L, 42L, 419L, -101L, 0x76543210fedcba98L };
            long[] slice = java.util.Arrays.copyOf(values, arity);

            assertEquals(java.util.Arrays.hashCode(slice), LongTuple.from(slice).hashCode());
        }

        @Test
        void hashCode_singleton_equalValuesHaveEqualHashes() {
            LongTuple1 tuple1 = LongTuple.of(5L);
            LongTuple1 tuple2 = LongTuple.of(5L);
            assertEquals(tuple1.hashCode(), tuple2.hashCode());
        }

        @Test
        void hashCode_consistency() {
            LongTuple3 tuple = LongTuple.of(1L, 2L, 3L);
            int hash1 = tuple.hashCode();
            int hash2 = tuple.hashCode();
            assertEquals(hash1, hash2);
        }

        @Test
        void hashCode_matchesValueContract() {
            LongTuple.LongTuple3 tuple1 = LongTuple.of(100L, 200L, 300L);
            LongTuple.LongTuple3 tuple2 = LongTuple.of(100L, 200L, 300L);
            LongTuple.LongTuple3 tuple3 = LongTuple.of(100L, 200L, 301L);

            assertEquals(tuple1.hashCode(), tuple2.hashCode());
            assertNotEquals(tuple1.hashCode(), tuple3.hashCode());

            // Test specific hashcodes (seed 1, matching java.util.Arrays.hashCode)
            LongTuple.LongTuple1 single = LongTuple.of(100L);
            assertEquals(31 + Long.hashCode(100L), single.hashCode());

            LongTuple.LongTuple2 pair = LongTuple.of(100L, 200L);
            assertEquals(31 * (31 + Long.hashCode(100L)) + Long.hashCode(200L), pair.hashCode());
        }

        @Test
        void hashCode_singleton_equalValuesHaveEqualHashes_fortyTwo() {
            LongTuple1 tuple1 = LongTuple.of(42L);
            LongTuple1 tuple2 = LongTuple.of(42L);
            assertEquals(tuple1.hashCode(), tuple2.hashCode());
        }

        @Test
        void hashCode_singleton_distinguishesDifferentInputs() {
            LongTuple1 tuple1 = LongTuple.of(42L);
            LongTuple1 tuple2 = LongTuple.of(100L);
            assertNotEquals(tuple1.hashCode(), tuple2.hashCode());
        }

        @Test
        void hashCode_pair_equalValuesHaveEqualHashes() {
            LongTuple2 tuple1 = LongTuple.of(10L, 20L);
            LongTuple2 tuple2 = LongTuple.of(10L, 20L);
            assertEquals(tuple1.hashCode(), tuple2.hashCode());
        }
    }

    @Nested
    class EqualsTests {

        @ParameterizedTest(name = "arity {0}: equality value contract")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void equals_allArities_obeysValueContract(int arity) {
            long[] values = new long[arity];
            for (int i = 0; i < arity; i++) {
                values[i] = i + 1;
            }
            LongTuple<?> tuple = LongTuple.from(values);
            // A separately constructed empty value verifies equality independently of the factory singleton.
            LongTuple<?> equal = arity == 0 ? new LongTuple.LongTuple0() : LongTuple.from(values.clone());
            assertNotSame(tuple, equal);
            assertTrue(tuple.equals(tuple));
            assertTrue(tuple.equals(equal));
            assertTrue(equal.equals(tuple));
            LongTuple<?> third = arity == 0 ? new LongTuple.LongTuple0() : LongTuple.from(values.clone());
            assertNotSame(equal, third);
            assertTrue(equal.equals(third));
            assertTrue(tuple.equals(third), "equality must be transitive");
            assertEquals(tuple.hashCode(), equal.hashCode());
            assertFalse(tuple.equals(null));
            assertFalse(tuple.equals(new Object()));

            for (int i = 0; i < arity; i++) {
                long[] changed = values.clone();
                changed[i] = 100;
                LongTuple<?> different = LongTuple.from(changed);
                assertFalse(tuple.equals(different), "component " + i);
                assertFalse(different.equals(tuple), "component " + i);
            }

            for (int otherArity = 0; otherArity <= 9; otherArity++) {
                if (otherArity != arity) {
                    LongTuple<?> differentArity = LongTuple.from(java.util.Arrays.copyOf(values, otherArity));
                    assertFalse(tuple.equals(differentArity), "different arity " + otherArity);
                    assertFalse(differentArity.equals(tuple), "reverse comparison with arity " + otherArity);
                }
            }
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("equalityCases")
        void equals_inputCases_comparesValuesAndTypes(String scenario, LongTuple<?> tuple, Object other, boolean expected) {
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
            long[] base = { 10L, 20L, 30L, 40L, 50L, 60L, 70L, 80L, 90L };
            LongTuple.LongTuple9 t = LongTuple.of(base[0], base[1], base[2], base[3], base[4], base[5], base[6], base[7], base[8]);
            for (int i = 0; i < 9; i++) {
                long[] diff = base.clone();
                diff[i] = diff[i] + 1L;
                LongTuple.LongTuple9 other = LongTuple.of(diff[0], diff[1], diff[2], diff[3], diff[4], diff[5], diff[6], diff[7], diff[8]);
                assertNotEquals(t, other, "field _" + (i + 1) + " should affect equals");
                assertNotEquals(t.hashCode(), other.hashCode(), "field _" + (i + 1) + " should affect hashCode");
            }
        }

        private static java.util.stream.Stream<Arguments> equalityCases() {
            return java.util.stream.Stream.of(Arguments.of("from(null) versus from(new long[0])", LongTuple.from(null), LongTuple.from(new long[0]), true),
                    Arguments.of("of(100L) versus \"not a tuple\"", LongTuple.of(100L), "not a tuple", false),
                    Arguments.of("of(100L) versus of(100L)", LongTuple.of(100L), LongTuple.of(100L), true),
                    Arguments.of("of(100L) versus of(200L)", LongTuple.of(100L), LongTuple.of(200L), false),
                    Arguments.of("of(1L) versus of(1L)", LongTuple.of(1L), LongTuple.of(1L), true),
                    Arguments.of("of(1L) versus of(99L)", LongTuple.of(1L), LongTuple.of(99L), false),
                    Arguments.of("of(42L) versus of(100L)", LongTuple.of(42L), LongTuple.of(100L), false),
                    Arguments.of("of(42L) versus of(42L)", LongTuple.of(42L), LongTuple.of(42L), true),
                    Arguments.of("of(42L) versus null", LongTuple.of(42L), null, false),
                    Arguments.of("of(5L) versus \"string\"", LongTuple.of(5L), "string", false),
                    Arguments.of("of(5L) versus of(10L)", LongTuple.of(5L), LongTuple.of(10L), false),
                    Arguments.of("of(5L) versus of(5L)", LongTuple.of(5L), LongTuple.of(5L), true),
                    Arguments.of("of(5L) versus null", LongTuple.of(5L), null, false),
                    Arguments.of("of(100L, 200L) versus of(100L, 200L)", LongTuple.of(100L, 200L), LongTuple.of(100L, 200L), true),
                    Arguments.of("of(100L, 200L) versus of(100L, 201L)", LongTuple.of(100L, 200L), LongTuple.of(100L, 201L), false),
                    Arguments.of("of(10L, 20L) versus of(10L, 20L)", LongTuple.of(10L, 20L), LongTuple.of(10L, 20L), true),
                    Arguments.of("of(10L, 20L) versus of(10L, 30L)", LongTuple.of(10L, 20L), LongTuple.of(10L, 30L), false),
                    Arguments.of("of(1L, 2L) versus of(1L, 2L, 3L)", LongTuple.of(1L, 2L), LongTuple.of(1L, 2L, 3L), false),
                    Arguments.of("of(1L, 2L) versus of(1L, 2L)", LongTuple.of(1L, 2L), LongTuple.of(1L, 2L), true),
                    Arguments.of("of(1L, 2L) versus of(1L, 3L)", LongTuple.of(1L, 2L), LongTuple.of(1L, 3L), false),
                    Arguments.of("of(100L, 200L, 300L) versus \"not a tuple\"", LongTuple.of(100L, 200L, 300L), "not a tuple", false),
                    Arguments.of("of(100L, 200L, 300L) versus of(100L, 200L, 300L)", LongTuple.of(100L, 200L, 300L), LongTuple.of(100L, 200L, 300L), true),
                    Arguments.of("of(100L, 200L, 300L) versus of(100L, 200L, 301L)", LongTuple.of(100L, 200L, 300L), LongTuple.of(100L, 200L, 301L), false),
                    Arguments.of("of(100L, 200L, 300L) versus of(100L, 200L)", LongTuple.of(100L, 200L, 300L), LongTuple.of(100L, 200L), false),
                    Arguments.of("of(100L, 200L, 300L) versus null", LongTuple.of(100L, 200L, 300L), null, false),
                    Arguments.of("of(1L, 2L, 3L) versus \"not a tuple\"", LongTuple.of(1L, 2L, 3L), "not a tuple", false),
                    Arguments.of("of(1L, 2L, 3L) versus of(1L, 2L, 3L)", LongTuple.of(1L, 2L, 3L), LongTuple.of(1L, 2L, 3L), true),
                    Arguments.of("of(1L, 2L, 3L) versus of(1L, 2L, 4L)", LongTuple.of(1L, 2L, 3L), LongTuple.of(1L, 2L, 4L), false),
                    Arguments.of("of(1L, 2L, 3L) versus null", LongTuple.of(1L, 2L, 3L), null, false),
                    Arguments.of("of(1L, 2L, 3L, 4L) versus \"tuple4\"", LongTuple.of(1L, 2L, 3L, 4L), "tuple4", false),
                    Arguments.of("of(1L, 2L, 3L, 4L) versus of(1L, 2L, 3L, 4L)", LongTuple.of(1L, 2L, 3L, 4L), LongTuple.of(1L, 2L, 3L, 4L), true),
                    Arguments.of("of(1L, 2L, 3L, 4L) versus of(1L, 2L, 3L, 9L)", LongTuple.of(1L, 2L, 3L, 4L), LongTuple.of(1L, 2L, 3L, 9L), false),
                    Arguments.of("of(1L, 2L, 3L, 4L, 5L) versus \"tuple5\"", LongTuple.of(1L, 2L, 3L, 4L, 5L), "tuple5", false),
                    Arguments.of("of(1L, 2L, 3L, 4L, 5L) versus of(1L, 2L, 3L, 4L, 5L)", LongTuple.of(1L, 2L, 3L, 4L, 5L), LongTuple.of(1L, 2L, 3L, 4L, 5L),
                            true),
                    Arguments.of(
                            "of(1L, 2L, 3L, 4L, 5L) versus of(1L, 2L, 3L, 4L, 9L)", LongTuple.of(1L, 2L, 3L, 4L, 5L), LongTuple.of(1L, 2L, 3L, 4L, 9L), false),
                    Arguments.of("of(1L, 2L, 3L, 4L, 5L, 6L) versus \"tuple6\"", LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L), "tuple6", false),
                    Arguments.of("of(1L, 2L, 3L, 4L, 5L, 6L) versus of(1L, 2L, 3L, 4L, 5L, 6L)", LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L),
                            LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L), true),
                    Arguments.of("of(1L, 2L, 3L, 4L, 5L, 6L) versus of(1L, 2L, 3L, 4L, 5L, 9L)", LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L),
                            LongTuple.of(1L, 2L, 3L, 4L, 5L, 9L), false),
                    Arguments.of("of(100L, 200L, 300L, 400L, 500L, 600L, 700L) versus \"tuple\"", LongTuple.of(100L, 200L, 300L, 400L, 500L, 600L, 700L),
                            "tuple", false),
                    Arguments.of("of(100L, 200L, 300L, 400L, 500L, 600L, 700L) versus of(100L, 200L, 300L, 400L, 500L, 600L, 700L)",
                            LongTuple.of(100L, 200L, 300L, 400L, 500L, 600L, 700L), LongTuple.of(100L, 200L, 300L, 400L, 500L, 600L, 700L), true),
                    Arguments.of("of(100L, 200L, 300L, 400L, 500L, 600L, 700L) versus of(100L, 200L, 300L, 400L, 500L, 600L, 701L)",
                            LongTuple.of(100L, 200L, 300L, 400L, 500L, 600L, 700L), LongTuple.of(100L, 200L, 300L, 400L, 500L, 600L, 701L), false),
                    Arguments.of("of(1L, 2L, 3L, 4L, 5L, 6L, 7L) versus \"tuple7\"", LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L), "tuple7", false),
                    Arguments.of("of(1L, 2L, 3L, 4L, 5L, 6L, 7L) versus of(1L, 2L, 3L, 4L, 5L, 6L, 7L)", LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L),
                            LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L), true),
                    Arguments.of("of(1L, 2L, 3L, 4L, 5L, 6L, 7L) versus of(1L, 2L, 3L, 4L, 5L, 6L, 9L)", LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L),
                            LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 9L), false),
                    Arguments.of("of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L) versus \"tuple8\"", LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L), "tuple8", false),
                    Arguments.of("of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L) versus of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L)", LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L),
                            LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L), true),
                    Arguments.of("of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L) versus of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 9L)", LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L),
                            LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 9L), false),
                    Arguments.of("of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L) versus \"tuple9\"", LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L), "tuple9", false),
                    Arguments.of("of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L) versus of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 0L)",
                            LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L), LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 0L), false),
                    Arguments.of("of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L) versus of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L)",
                            LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L), LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L), true));
        }
    }

    @Nested
    class ToStringTests {

        @ParameterizedTest(name = "formats {0} as {1}")
        @MethodSource("formattedValues")
        void toString_formatsComponentsInOrder(long[] values, String expected) {
            assertEquals(expected, createWithOf(values).toString());
        }

        private static java.util.stream.Stream<Arguments> formattedValues() {
            return java.util.stream.Stream.of(Arguments.of(new long[] { 1L }, "(1)"), Arguments.of(new long[] { 5L }, "(5)"),
                    Arguments.of(new long[] { 42L }, "(42)"), Arguments.of(new long[] { 1L, 2L }, "(1, 2)"), Arguments.of(new long[] { 10L, 20L }, "(10, 20)"),
                    Arguments.of(new long[] { 1L, 2L, 3L }, "(1, 2, 3)"), Arguments.of(new long[] { 1L, 2L, 3L, 4L }, "(1, 2, 3, 4)"),
                    Arguments.of(new long[] { 1L, 2L, 3L, 4L, 5L }, "(1, 2, 3, 4, 5)"),
                    Arguments.of(new long[] { 1L, 2L, 3L, 4L, 5L, 6L }, "(1, 2, 3, 4, 5, 6)"),
                    Arguments.of(new long[] { 1L, 2L, 3L, 4L, 5L, 6L, 7L }, "(1, 2, 3, 4, 5, 6, 7)"),
                    Arguments.of(new long[] { 1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L }, "(1, 2, 3, 4, 5, 6, 7, 8)"),
                    Arguments.of(new long[] { 1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L }, "(1, 2, 3, 4, 5, 6, 7, 8, 9)"));
        }

        @Test
        void toString_formatsValue() {
            var empty = assertInstanceOf(LongTuple.LongTuple0.class, LongTuple.from(new long[0]));
            assertEquals("()", empty.toString());

            LongTuple.LongTuple1 single = LongTuple.of(100L);
            assertEquals("(100)", single.toString());

            LongTuple.LongTuple2 pair = LongTuple.of(100L, 200L);
            assertEquals("(100, 200)", pair.toString());

            LongTuple.LongTuple3 triple = LongTuple.of(100L, 200L, 300L);
            assertEquals("(100, 200, 300)", triple.toString());
        }

        @Test
        void toString_parenthesizesSingletonPairAndTriple() {
            assertEquals("(42)", LongTuple.of(42L).toString());
            assertEquals("(10, 20)", LongTuple.of(10L, 20L).toString());
            assertEquals("(1, 2, 3)", LongTuple.of(1L, 2L, 3L).toString());
            assertEquals("()", LongTuple.from(null).toString());
        }

        @Test
        void toString_concreteEmptyTuple_formatsParenthesizedComponents() {
            var tuple = assertInstanceOf(LongTuple0.class, LongTuple.from(new long[0]));
            assertEquals("()", tuple.toString());
        }

        @Test
        void toString_singleton_includesComponentText() {
            LongTuple1 tuple = LongTuple.of(1L);
            String str = tuple.toString();
            assertTrue(str.contains("1"));
        }

        @Test
        void toString_triple_includesComponentText() {
            LongTuple3 tuple = LongTuple.of(1L, 2L, 3L);
            String str = tuple.toString();
            assertTrue(str.contains("1"));
            assertTrue(str.contains("2"));
            assertTrue(str.contains("3"));
        }

        @Test
        void toString_nullArray_formatsParenthesizedComponents() {
            LongTuple<?> tuple = LongTuple.from(null);
            assertEquals("()", tuple.toString());
        }
    }

    @Nested
    class ContractTests {

        @ParameterizedTest(name = "signed values {0}")
        @MethodSource("signedValues")
        void signedValues_preserveMinimumMaximumAndTotal(long[] values, long min, long max, long total) {
            LongTuple<?> tuple = createWithOf(values);

            assertEquals(min, tuple.min());
            assertEquals(max, tuple.max());
            assertEquals(total, tuple.sum());
        }

        private static java.util.stream.Stream<Arguments> signedValues() {
            return java.util.stream.Stream.of(Arguments.of(new long[] { -100L, 0L, 100L }, -100L, 100L, 0L),
                    Arguments.of(new long[] { -1L, -2L, -3L }, -3L, -1L, -6L), Arguments.of(new long[] { -5L, -10L, -1L }, -10L, -1L, -16L),
                    Arguments.of(new long[] { 0L, 1L, 2L }, 0L, 2L, 3L), Arguments.of(new long[] { 0L, 0L, 0L }, 0L, 0L, 0L));
        }

        @Test
        void arity4_statisticalOperations() {
            LongTuple4 tuple = LongTuple.of(1L, 2L, 3L, 4L);
            assertEquals(1L, tuple.min());
            assertEquals(4L, tuple.max());
            assertEquals(10L, tuple.sum());
            assertEquals(2.5, tuple.average().getAsDouble(), 0.0001);
        }

        @Test
        void eightValues_preserveAggregateResults() {
            LongTuple.LongTuple8 t = LongTuple.of(7L, 3L, 5L, 1L, 8L, 4L, 2L, 6L);
            assertEquals(1L, t.min());
            assertEquals(8L, t.max());
            assertEquals(4L, t.lowerMedian());
            assertEquals(36L, t.sum());
            assertEquals(36.0 / 8.0, t.average().getAsDouble(), 0d);
        }

        @Test
        void nineValues_preserveAggregateResults() {
            LongTuple.LongTuple9 t = LongTuple.of(7L, 3L, 5L, 1L, 8L, 4L, 2L, 6L, 9L);
            assertEquals(1L, t.min());
            assertEquals(9L, t.max());
            assertEquals(5L, t.lowerMedian());
            assertEquals(45L, t.sum());
            assertEquals(45.0 / 9.0, t.average().getAsDouble(), 0d);
        }

        @Test
        void baseType_preservesValuesAcrossInheritedOperations() {
            final LongTuple.LongTuple4 tuple = LongTuple.of(4L, 1L, 3L, 2L);
            final long[] copy = tuple.toArray();
            copy[0] = 99L;

            assertEquals(1L, tuple.min());
            assertEquals(4L, tuple.max());
            assertEquals(2L, tuple.lowerMedian());
            assertEquals(10L, tuple.sum());
            assertEquals(2.5, tuple.average().getAsDouble());
            assertEquals(-0.5d, LongTuple.of(Long.MAX_VALUE, Long.MIN_VALUE).average().getAsDouble());
            assertTrue(tuple.contains(3L));
            assertFalse(tuple.contains(8L));
            assertEquals(4L, tuple.toArray()[0]);
            assertTrue(tuple.equals(LongTuple.of(4L, 1L, 3L, 2L)));
            assertFalse(tuple.equals(LongTuple.of(4L, 1L, 3L, 9L)));
            assertFalse(tuple.equals(null));
            assertEquals("(4, 1, 3, 2)", tuple.toString());
        }

        @Test
        void triple_minimumMaximumAndAverage() {
            // long min = triple.min();         // 1
            // long max = triple.max();         // 3
            // OptionalDouble avg = triple.average();   // OptionalDouble.of(2.0)
            LongTuple.LongTuple3 triple = LongTuple.of(1L, 2L, 3L);
            assertEquals(1L, triple.min());
            assertEquals(3L, triple.max());
            assertEquals(2.0, triple.average().getAsDouble(), 0.001);
        }

        @ParameterizedTest(name = "arity {0}: default exports are detached")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void defaultConstructors_exportDefaultValuesInIndependentArrays(int arity) {
            LongTuple<?> tuple = switch (arity) {
                case 1 -> new LongTuple.LongTuple1();
                case 2 -> new LongTuple.LongTuple2();
                case 3 -> new LongTuple.LongTuple3();
                case 4 -> new LongTuple.LongTuple4();
                case 5 -> new LongTuple.LongTuple5();
                case 6 -> new LongTuple.LongTuple6();
                case 7 -> new LongTuple.LongTuple7();
                case 8 -> new LongTuple.LongTuple8();
                case 9 -> new LongTuple.LongTuple9();
                default -> throw new IllegalArgumentException("Unsupported tuple arity: " + arity);
            };
            long[] expected = new long[arity];
            long[] first = tuple.toArray();
            long[] second = tuple.toArray();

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
            LongTuple<?> empty = LongTuple.from((long[]) null);
            assertEquals(LongTuple.from(new long[0]), empty);
            assertFalse(empty.equals("long"));
            assertEquals("()", empty.toString());
            assertEquals(1, empty.hashCode());
        }

        @Test
        void defaultConstructors_zeroInitialization() {
            final LongTuple1 tuple1 = new LongTuple1();
            final LongTuple2 tuple2 = new LongTuple2();
            final LongTuple3 tuple3 = new LongTuple3();
            final LongTuple4 tuple4 = new LongTuple4();
            final LongTuple5 tuple5 = new LongTuple5();
            final LongTuple6 tuple6 = new LongTuple6();
            final LongTuple7 tuple7 = new LongTuple7();
            final LongTuple8 tuple8 = new LongTuple8();
            final LongTuple9 tuple9 = new LongTuple9();

            assertArrayEquals(new long[] { 0L }, tuple1.toArray());
            assertArrayEquals(new long[] { 0L }, tuple1.toArray());
            assertArrayEquals(new long[] { 0L, 0L }, tuple2.toArray());
            assertArrayEquals(new long[] { 0L, 0L }, tuple2.toArray());
            assertArrayEquals(new long[] { 0L, 0L, 0L }, tuple3.toArray());
            assertArrayEquals(new long[] { 0L, 0L, 0L }, tuple3.toArray());
            assertArrayEquals(new long[] { 0L, 0L, 0L, 0L }, tuple4.toArray());
            assertArrayEquals(new long[] { 0L, 0L, 0L, 0L }, tuple4.toArray());
            assertArrayEquals(new long[] { 0L, 0L, 0L, 0L, 0L }, tuple5.toArray());
            assertArrayEquals(new long[] { 0L, 0L, 0L, 0L, 0L }, tuple5.toArray());
            assertArrayEquals(new long[] { 0L, 0L, 0L, 0L, 0L, 0L }, tuple6.toArray());
            assertArrayEquals(new long[] { 0L, 0L, 0L, 0L, 0L, 0L }, tuple6.toArray());
            assertArrayEquals(new long[] { 0L, 0L, 0L, 0L, 0L, 0L, 0L }, tuple7.toArray());
            assertArrayEquals(new long[] { 0L, 0L, 0L, 0L, 0L, 0L, 0L }, tuple7.toArray());
            assertArrayEquals(new long[] { 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L }, tuple8.toArray());
            assertArrayEquals(new long[] { 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L }, tuple8.toArray());
            assertArrayEquals(new long[] { 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L }, tuple9.toArray());
            assertArrayEquals(new long[] { 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L }, tuple9.toArray());
        }

        @Test
        void inheritedAggregateEmptyBehavior() {
            final var tuple = assertInstanceOf(LongTuple.LongTuple0.class, LongTuple.from(new long[0]));

            assertThrows(NoSuchElementException.class, tuple::min);
            assertThrows(NoSuchElementException.class, tuple::max);
            assertThrows(NoSuchElementException.class, tuple::median);
            assertTrue(tuple.average().isEmpty());
            assertEquals(0L, tuple.sum());
        }

        @Test
        void highArity_aggregatesAndExports_preserveValues() {
            final LongTuple4 tuple4 = LongTuple.of(1L, 2L, 3L, 4L);
            final LongTuple5 tuple5 = LongTuple.of(1L, 2L, 3L, 4L, 5L);
            final LongTuple6 tuple6 = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L);
            final LongTuple7 tuple7 = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L);
            final LongTuple8 tuple8 = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L);
            final LongTuple9 tuple9 = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L);

            assertTrue(tuple4.contains(2L));
            assertTrue(tuple4.contains(3L));
            assertTrue(tuple5.contains(4L));
            assertTrue(tuple6.contains(5L));
            assertTrue(tuple7.contains(6L));
            assertTrue(tuple8.contains(7L));
            assertTrue(tuple9.contains(8L));
            assertFalse(tuple9.contains(10L));

            assertTrue(tuple4.equals(tuple4));
            assertFalse(tuple4.equals("not a tuple"));
            assertFalse(tuple4.equals(LongTuple.of(1L, 2L, 3L, 9L)));
            assertTrue(tuple5.equals(tuple5));
            assertFalse(tuple5.equals("not a tuple"));
            assertFalse(tuple5.equals(LongTuple.of(1L, 2L, 3L, 4L, 9L)));
            assertTrue(tuple6.equals(tuple6));
            assertFalse(tuple6.equals("not a tuple"));
            assertFalse(tuple6.equals(LongTuple.of(1L, 2L, 3L, 4L, 5L, 9L)));
            assertTrue(tuple7.equals(tuple7));
            assertFalse(tuple7.equals("not a tuple"));
            assertFalse(tuple7.equals(LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 9L)));
            assertTrue(tuple8.equals(tuple8));
            assertFalse(tuple8.equals("not a tuple"));
            assertFalse(tuple8.equals(LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 9L)));
            assertTrue(tuple9.equals(tuple9));
            assertFalse(tuple9.equals("not a tuple"));
            assertFalse(tuple9.equals(LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 10L)));
        }

        @Test
        void largeValues_preserveBounds() {
            LongTuple2 tuple = LongTuple.of(Long.MAX_VALUE, Long.MAX_VALUE / 2);
            assertEquals(Long.MAX_VALUE / 2, tuple.min());
            assertEquals(Long.MAX_VALUE, tuple.max());
        }

        @Test
        void singleton_preservesValueAcrossOperations() {
            LongTuple.LongTuple1 tuple = LongTuple.of(100L);

            // Test min/max/median/sum/average
            assertEquals(100L, tuple.min());
            assertEquals(100L, tuple.max());
            assertEquals(100L, tuple.lowerMedian());
            assertEquals(100L, tuple.sum());
            assertEquals(100.0, tuple.average().getAsDouble());
        }

        @Test
        void pair_preservesValuesAcrossOperations() {
            LongTuple.LongTuple2 tuple = LongTuple.of(100L, 200L);

            // Test accept
            long[] sum = { 0L };
            tuple.accept((a, b) -> sum[0] = a + b);
            assertEquals(300L, sum[0]);

            // Test map
            long result = tuple.map((a, b) -> a + b);
            assertEquals(300L, result);

            // Test filter
            assertTrue(tuple.filter((a, b) -> a < b).isPresent());
            assertFalse(tuple.filter((a, b) -> a > b).isPresent());
        }

        @Test
        void triple_preservesValuesAcrossOperations() {
            LongTuple.LongTuple3 tuple = LongTuple.of(100L, 200L, 300L);

            // Test accept
            long[] sum = { 0L };
            tuple.accept((a, b, c) -> sum[0] = a + b + c);
            assertEquals(600L, sum[0]);

            // Test map
            long result = tuple.map((a, b, c) -> a + b + c);
            assertEquals(600L, result);

            // Test filter
            assertTrue(tuple.filter((a, b, c) -> a < b && b < c).isPresent());
            assertFalse(tuple.filter((a, b, c) -> a > b).isPresent());
        }

        @Test
        void tuple4_preservesValuesAcrossOperations() {
            LongTuple4 tuple = LongTuple.of(1L, 2L, 3L, 4L);

            // Test reverse
            LongTuple4 reversed = tuple.reversed();
            assertEquals(4L, reversed._1);
            assertEquals(3L, reversed._2);
            assertEquals(2L, reversed._3);
            assertEquals(1L, reversed._4);

            // Test contains
            assertTrue(tuple.contains(1L));
            assertTrue(tuple.contains(4L));
            assertFalse(tuple.contains(99L));

            // Test toArray
            assertArrayEquals(new long[] { 1L, 2L, 3L, 4L }, tuple.toArray());

            // Test min/max/median/sum/average via base class
            assertEquals(1L, tuple.min());
            assertEquals(4L, tuple.max());
            assertEquals(2L, tuple.lowerMedian());
            assertEquals(10L, tuple.sum());
            assertEquals(2.5, tuple.average().getAsDouble(), 0.001);

            // Test hashCode and equals
            LongTuple4 tuple2 = LongTuple.of(1L, 2L, 3L, 4L);
            LongTuple4 tuple3 = LongTuple.of(1L, 2L, 3L, 5L);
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
            LongTuple5 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L);
            assertEquals(5, tuple.arity());
            assertEquals(1L, tuple.min());
            assertEquals(5L, tuple.max());
            assertEquals(3L, tuple.lowerMedian());
            assertEquals(15L, tuple.sum());
            assertEquals(3.0, tuple.average().getAsDouble(), 0.001);
            assertTrue(tuple.contains(3L));
            assertFalse(tuple.contains(10L));
        }

        @Test
        void tuple5_preservesValuesAcrossOperations() {
            LongTuple5 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L);

            // Test reverse
            LongTuple5 reversed = tuple.reversed();
            assertEquals(5L, reversed._1);
            assertEquals(1L, reversed._5);

            // Test contains
            assertTrue(tuple.contains(1L));
            assertTrue(tuple.contains(5L));
            assertFalse(tuple.contains(99L));

            // Test toArray
            assertArrayEquals(new long[] { 1L, 2L, 3L, 4L, 5L }, tuple.toArray());

            // Test statistical operations
            assertEquals(1L, tuple.min());
            assertEquals(5L, tuple.max());
            assertEquals(3L, tuple.lowerMedian());
            assertEquals(15L, tuple.sum());
            assertEquals(3.0, tuple.average().getAsDouble(), 0.001);

            // Test equals
            LongTuple5 tuple2 = LongTuple.of(1L, 2L, 3L, 4L, 5L);
            assertEquals(tuple, tuple2);
        }

        @Test
        void tuple6_consecutiveValues_preserveExtremaAndSum() {
            LongTuple6 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L);
            assertEquals(6, tuple.arity());
            assertEquals(1L, tuple.min());
            assertEquals(6L, tuple.max());
            assertEquals(21L, tuple.sum());
        }

        @Test
        void tuple6_preservesValuesAcrossOperations() {
            LongTuple6 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L);

            // Test reverse
            LongTuple6 reversed = tuple.reversed();
            assertEquals(6L, reversed._1);
            assertEquals(1L, reversed._6);

            // Test contains
            assertTrue(tuple.contains(1L));
            assertTrue(tuple.contains(6L));
            assertFalse(tuple.contains(99L));

            // Test toArray
            assertArrayEquals(new long[] { 1L, 2L, 3L, 4L, 5L, 6L }, tuple.toArray());

            // Test statistical operations
            assertEquals(1L, tuple.min());
            assertEquals(6L, tuple.max());
            assertEquals(21L, tuple.sum());
            assertEquals(3.5, tuple.average().getAsDouble(), 0.001);
        }

        @Test
        void tuple7_consecutiveValues_preserveLowerMedianAndSum() {
            LongTuple7 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L);
            assertEquals(7, tuple.arity());
            assertEquals(4L, tuple.lowerMedian());
            assertEquals(28L, tuple.sum());
        }

        @Test
        void tuple7_preservesValuesAcrossOperations() {
            LongTuple7 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L);

            // Test reverse
            LongTuple7 reversed = tuple.reversed();
            assertEquals(7L, reversed._1);
            assertEquals(1L, reversed._7);

            // Test contains
            assertTrue(tuple.contains(1L));
            assertTrue(tuple.contains(7L));
            assertFalse(tuple.contains(99L));

            // Test toArray
            assertArrayEquals(new long[] { 1L, 2L, 3L, 4L, 5L, 6L, 7L }, tuple.toArray());

            // Test statistical operations
            assertEquals(1L, tuple.min());
            assertEquals(7L, tuple.max());
            assertEquals(28L, tuple.sum());
            assertEquals(4.0, tuple.average().getAsDouble(), 0.001);
        }

        @Test
        void tuple8_preservesValuesAcrossOperations() {
            LongTuple8 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L);

            // Test reverse
            LongTuple8 reversed = tuple.reversed();
            assertEquals(8L, reversed._1);
            assertEquals(1L, reversed._8);

            // Test contains
            assertTrue(tuple.contains(1L));
            assertTrue(tuple.contains(8L));
            assertFalse(tuple.contains(99L));

            // Test toArray
            assertArrayEquals(new long[] { 1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L }, tuple.toArray());

            // Test statistical operations
            assertEquals(1L, tuple.min());
            assertEquals(8L, tuple.max());
            assertEquals(36L, tuple.sum());
            assertEquals(4.5, tuple.average().getAsDouble(), 0.001);
        }

        @Test
        void tuple9_preservesValuesAcrossOperations() {
            LongTuple9 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L);

            // Test reverse
            LongTuple9 reversed = tuple.reversed();
            assertEquals(9L, reversed._1);
            assertEquals(1L, reversed._9);

            // Test contains
            assertTrue(tuple.contains(1L));
            assertTrue(tuple.contains(9L));
            assertFalse(tuple.contains(99L));

            // Test toArray
            assertArrayEquals(new long[] { 1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L }, tuple.toArray());

            // Test statistical operations
            assertEquals(1L, tuple.min());
            assertEquals(9L, tuple.max());
            assertEquals(45L, tuple.sum());
            assertEquals(5.0, tuple.average().getAsDouble(), 0.001);
        }

        @Test
        void wideRange_preservesExtrema() {
            long max = Long.MAX_VALUE / 2;
            LongTuple2 tuple = LongTuple.of(max, max);
            assertEquals(max, tuple.min());
            assertEquals(max, tuple.max());
        }

        @Test
        void singleton_preservesMembershipAndStatistics() {
            LongTuple1 tuple = LongTuple.of(42L);
            assertEquals(42L, tuple.min());
            assertEquals(42L, tuple.max());
            assertEquals(42L, tuple.lowerMedian());
            assertEquals(42L, tuple.sum());
            assertEquals(42.0, tuple.average().getAsDouble(), 0.0001);
            assertTrue(tuple.contains(42L));
        }

        @Test
        void highArity_aggregatesAndMembership_preserveValues() {
            LongTuple.LongTuple4 tuple4 = LongTuple.of(9L, 1L, 7L, 3L);
            assertEquals(1L, tuple4.min());
            assertEquals(9L, tuple4.max());
            assertEquals(3L, tuple4.lowerMedian());
            assertEquals(20L, tuple4.sum());
            assertEquals(5.0, tuple4.average().getAsDouble());
            assertTrue(tuple4.contains(3L));

            LongTuple.LongTuple5 tuple5 = LongTuple.of(1L, 2L, 3L, 4L, 5L);
            assertTrue(tuple5.contains(5L));

            LongTuple.LongTuple6 tuple6 = LongTuple.of(9L, 1L, 7L, 3L, 5L, 11L);
            assertEquals(5L, tuple6.lowerMedian());
            assertTrue(tuple6.contains(11L));

            LongTuple.LongTuple7 tuple7 = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L);
            assertTrue(tuple7.contains(7L));

            LongTuple.LongTuple8 tuple8 = LongTuple.of(9L, 1L, 7L, 3L, 5L, 11L, 13L, 15L);
            assertEquals(7L, tuple8.lowerMedian());
            assertTrue(tuple8.contains(15L));

            LongTuple.LongTuple9 tuple9 = LongTuple.of(9L, 1L, 7L, 3L, 5L, 11L, 13L, 15L, 17L);
            assertEquals(9L, tuple9.lowerMedian());
            assertTrue(tuple9.contains(17L));
        }

        @Test
        void tuple0_fastPaths_preserveContract() {
            var empty = assertInstanceOf(LongTuple0.class, LongTuple.from(new long[0]));

            long[] a1 = empty.toArray();
            long[] a2 = empty.toArray();
            assertEquals(0, a1.length);
            assertNotSame(a1, a2);

            LongList l1 = empty.toList();
            LongList l2 = empty.toList();
            assertTrue(l1.isEmpty());
            assertNotSame(l1, l2);
            l1.add(99L);
            assertTrue(l2.isEmpty());

            assertThrows(IllegalArgumentException.class, () -> empty.forEach(null));
            AtomicLong count = new AtomicLong();
            empty.forEach(v -> count.incrementAndGet());
            assertEquals(0L, count.get());

            assertEquals(0L, empty.stream().count());
            assertEquals(1, empty.hashCode());
            assertTrue(empty.equals(empty));
            assertTrue(empty.equals(new LongTuple0()));
            assertFalse(empty.equals(null));
            assertFalse(empty.equals(LongTuple.of(0L)));
            assertFalse(empty.equals("not a tuple"));
        }

        @Test
        void tuple2To9_extremaWrappingSumAndCorrectlyRoundedAverage() {
            for (int arity = 2; arity <= 9; arity++) {
                // min/max extremes at every index
                for (int pos = 0; pos < arity; pos++) {
                    long[] minArr = new long[arity];
                    java.util.Arrays.fill(minArr, 10L);
                    minArr[pos] = Long.MIN_VALUE;
                    LongTuple<?> minTuple = LongTuple.from(minArr);
                    assertEquals(Long.MIN_VALUE, minTuple.min(), "min arity=" + arity + " pos=" + pos);
                    assertEquals(10L, minTuple.max(), "max arity=" + arity + " pos=" + pos);

                    long[] maxArr = new long[arity];
                    java.util.Arrays.fill(maxArr, -10L);
                    maxArr[pos] = Long.MAX_VALUE;
                    LongTuple<?> maxTuple = LongTuple.from(maxArr);
                    assertEquals(-10L, maxTuple.min(), "min2 arity=" + arity + " pos=" + pos);
                    assertEquals(Long.MAX_VALUE, maxTuple.max(), "max2 arity=" + arity + " pos=" + pos);
                }

                // Non-overflow fast path
                long[] normal = new long[arity];
                for (int i = 0; i < arity; i++) {
                    normal[i] = (i + 1) * 1000000007L;
                }
                assertSumAndAverage(normal);

                // Largest possible exact total
                long[] allMax = new long[arity];
                java.util.Arrays.fill(allMax, Long.MAX_VALUE);
                assertSumAndAverage(allMax);

                // Smallest possible exact total
                long[] allMin = new long[arity];
                java.util.Arrays.fill(allMin, Long.MIN_VALUE);
                assertSumAndAverage(allMin);

                // First-time overflow at every position 1..arity-1 (and later cancellation when pos < arity - 1)
                for (int pos = 1; pos < arity; pos++) {
                    long[] posAtK = new long[arity];
                    posAtK[0] = Long.MAX_VALUE;
                    posAtK[pos] = 1L;
                    assertSumAndAverage(posAtK);

                    long[] negAtK = new long[arity];
                    negAtK[0] = Long.MIN_VALUE;
                    negAtK[pos] = -1L;
                    assertSumAndAverage(negAtK);

                    if (pos < arity - 1) {
                        long[] cancelAfterPos = new long[arity];
                        cancelAfterPos[0] = Long.MAX_VALUE;
                        cancelAfterPos[pos] = Long.MAX_VALUE;
                        cancelAfterPos[pos + 1] = Long.MIN_VALUE;
                        assertSumAndAverage(cancelAfterPos);

                        long[] negCancelAfterPos = new long[arity];
                        negCancelAfterPos[0] = Long.MIN_VALUE;
                        negCancelAfterPos[pos] = Long.MIN_VALUE;
                        negCancelAfterPos[pos + 1] = Long.MAX_VALUE;
                        assertSumAndAverage(negCancelAfterPos);
                    }
                }
            }
        }

        private static void assertSumAndAverage(long[] values) {
            final LongTuple<?> tuple = LongTuple.from(values);
            assertEquals(java.util.Arrays.stream(values).sum(), tuple.sum());
            assertEquals(exactMean(values), tuple.average().getAsDouble());
        }

        @Test
        void fourConsecutiveLongs_sumAndMinimum() {
            LongTuple.LongTuple4 quad = LongTuple.of(1L, 2L, 3L, 4L);
            assertEquals(10L, quad.sum());
            assertEquals(1L, quad.min());
        }

        @Test
        void fiveConsecutiveLongs_averageAndLowerMedian() {
            LongTuple.LongTuple5 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L);
            assertEquals(3.0, tuple.average().getAsDouble(), 0.001);
            assertEquals(3L, tuple.lowerMedian());
        }

        @Test
        void sixConsecutiveLongs_sumAndAverage() {
            LongTuple.LongTuple6 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L);
            assertEquals(21L, tuple.sum());
            assertEquals(3.5, tuple.average().getAsDouble(), 0.001);
        }

        @Test
        void sevenConsecutiveLongs_sumAndLowerMedian() {
            LongTuple.LongTuple7 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L);
            assertEquals(28L, tuple.sum());
            assertEquals(4L, tuple.lowerMedian());
        }

        @Test
        void eightConsecutiveLongs_preserveAggregates() {
            LongTuple.LongTuple8 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L);
            assertEquals(36L, tuple.sum());
            assertEquals(4.5, tuple.average().getAsDouble(), 0.001);
            assertTrue(tuple.contains(5L));
        }

        @Test
        void nineConsecutiveLongs_preserveAggregates() {
            LongTuple.LongTuple9 tuple = LongTuple.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L);
            assertEquals(45L, tuple.sum());
            assertEquals(5L, tuple.lowerMedian());
            assertEquals(5.0, tuple.average().getAsDouble(), 0.001);
        }
    }

    private static LongTuple<?> createWithOf(long[] values) {
        return switch (values.length) {
            case 1 -> LongTuple.of(values[0]);
            case 2 -> LongTuple.of(values[0], values[1]);
            case 3 -> LongTuple.of(values[0], values[1], values[2]);
            case 4 -> LongTuple.of(values[0], values[1], values[2], values[3]);
            case 5 -> LongTuple.of(values[0], values[1], values[2], values[3], values[4]);
            case 6 -> LongTuple.of(values[0], values[1], values[2], values[3], values[4], values[5]);
            case 7 -> LongTuple.of(values[0], values[1], values[2], values[3], values[4], values[5], values[6]);
            case 8 -> LongTuple.of(values[0], values[1], values[2], values[3], values[4], values[5], values[6], values[7]);
            case 9 -> LongTuple.of(values[0], values[1], values[2], values[3], values[4], values[5], values[6], values[7], values[8]);
            default -> throw new IllegalArgumentException("Unsupported tuple arity: " + values.length);
        };
    }

    private static long[] publicFields(LongTuple<?> tuple) {
        return switch (tuple) {
            case LongTuple1 t -> new long[] { t._1 };
            case LongTuple2 t -> new long[] { t._1, t._2 };
            case LongTuple3 t -> new long[] { t._1, t._2, t._3 };
            case LongTuple4 t -> new long[] { t._1, t._2, t._3, t._4 };
            case LongTuple5 t -> new long[] { t._1, t._2, t._3, t._4, t._5 };
            case LongTuple6 t -> new long[] { t._1, t._2, t._3, t._4, t._5, t._6 };
            case LongTuple7 t -> new long[] { t._1, t._2, t._3, t._4, t._5, t._6, t._7 };
            case LongTuple8 t -> new long[] { t._1, t._2, t._3, t._4, t._5, t._6, t._7, t._8 };
            case LongTuple9 t -> new long[] { t._1, t._2, t._3, t._4, t._5, t._6, t._7, t._8, t._9 };
            default -> throw new IllegalArgumentException("Expected a nonempty tuple");
        };
    }

    private static long[] sampleValues(int arity) {
        long[] values = { 1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L };
        return java.util.Arrays.copyOf(values, arity);
    }
}
