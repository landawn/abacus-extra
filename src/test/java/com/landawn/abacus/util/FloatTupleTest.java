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

import com.landawn.abacus.util.FloatTuple.FloatTuple0;
import com.landawn.abacus.util.FloatTuple.FloatTuple1;
import com.landawn.abacus.util.FloatTuple.FloatTuple2;
import com.landawn.abacus.util.FloatTuple.FloatTuple3;
import com.landawn.abacus.util.FloatTuple.FloatTuple4;
import com.landawn.abacus.util.FloatTuple.FloatTuple5;
import com.landawn.abacus.util.FloatTuple.FloatTuple6;
import com.landawn.abacus.util.FloatTuple.FloatTuple7;
import com.landawn.abacus.util.FloatTuple.FloatTuple8;
import com.landawn.abacus.util.FloatTuple.FloatTuple9;
import com.landawn.abacus.util.u.Optional;
import com.landawn.abacus.util.stream.FloatStream;

class FloatTupleTest {

    @Nested
    class OfTests {

        @ParameterizedTest(name = "of {0}")
        @MethodSource("factoryInputs")
        void of_allArities_preservesFieldsAndOrder(float[] values) {
            FloatTuple<?> tuple = createWithOf(values);

            assertEquals(values.length, tuple.arity());
            assertArrayEquals(values, publicFields(tuple));
            assertArrayEquals(values, tuple.toArray());
        }

        private static java.util.stream.Stream<float[]> factoryInputs() {
            return java.util.stream.Stream.of(new float[] { 1.0F }, new float[] { 1.5F }, new float[] { 3.14F }, new float[] { 5.0F },
                    new float[] { 1.0F, 2.0F }, new float[] { 1.5F, 2.5F }, new float[] { Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY },
                    new float[] { 1.0F, 2.0F, 3.0F }, new float[] { 1.5F, 2.5F, 3.5F }, new float[] { 1.0F, 2.0F, 3.0F, 4.0F },
                    new float[] { 1.5F, 2.5F, 3.5F, 4.5F }, new float[] { 1.0F, 2.0F, 3.0F, 4.0F, 5.0F }, new float[] { 1.5F, 2.5F, 3.5F, 4.5F, 5.5F },
                    new float[] { 1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F }, new float[] { 1.5F, 2.5F, 3.5F, 4.5F, 5.5F, 6.5F },
                    new float[] { 1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F, 7.0F }, new float[] { 1.5F, 2.5F, 3.5F, 4.5F, 5.5F, 6.5F, 7.5F },
                    new float[] { 1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F, 7.0F, 8.0F }, new float[] { 1.5F, 2.5F, 3.5F, 4.5F, 5.5F, 6.5F, 7.5F, 8.5F },
                    new float[] { 1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F, 7.0F, 8.0F, 9.0F }, new float[] { 1.5F, 2.5F, 3.5F, 4.5F, 5.5F, 6.5F, 7.5F, 8.5F, 9.5F });
        }

        @Test
        void of_preservesNaNAndFinitePairComponents() {
            FloatTuple2 tuple = FloatTuple.of(Float.NaN, 1.0f);
            assertTrue(Float.isNaN(tuple._1));
            assertEquals(1.0f, tuple._2, 0.0001f);
        }
    }

    @Nested
    class FromTests {

        @ParameterizedTest(name = "from {0}")
        @NullAndEmptySource
        void from_nullOrEmpty_returnsZeroArityTuple(float[] values) {
            FloatTuple0 tuple = assertInstanceOf(FloatTuple0.class, FloatTuple.from(values));
            assertEquals(0, tuple.arity());
        }

        @ParameterizedTest(name = "from {0}")
        @MethodSource("arrayInputs")
        void from_selectsArityAndPreservesEveryField(float[] values, Class<? extends FloatTuple<?>> expectedType) {
            FloatTuple<?> tuple = assertInstanceOf(expectedType, FloatTuple.from(values.clone()));

            assertEquals(values.length, tuple.arity());
            assertArrayEquals(values, publicFields(tuple));
        }

        private static java.util.stream.Stream<Arguments> arrayInputs() {
            return java.util.stream.Stream.of(Arguments.of(new float[] { 5.5f }, FloatTuple1.class),
                    Arguments.of(new float[] { 1.1f, 2.2f }, FloatTuple2.class), Arguments.of(new float[] { 1.0f, 2.0f, 3.0f }, FloatTuple3.class),
                    Arguments.of(new float[] { 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f }, FloatTuple9.class));
        }

        @ParameterizedTest(name = "from {0}")
        @MethodSource("oversizedInputs")
        void from_tenElements_rejectsUnsupportedArity(float[] values) {
            assertThrows(IllegalArgumentException.class, () -> FloatTuple.from(values));
        }

        private static java.util.stream.Stream<float[]> oversizedInputs() {
            return java.util.stream.Stream.of(new float[10], new float[] { 1, 2, 3, 4, 5, 6, 7, 8, 9, 10 });
        }

        @ParameterizedTest(name = "from {0} within {2}")
        @MethodSource("arrayInputsWithTolerance")
        void from_preservesFieldsWithinTolerance(float[] values, Class<? extends FloatTuple<?>> expectedType, float delta) {
            FloatTuple<?> tuple = assertInstanceOf(expectedType, FloatTuple.from(values.clone()));

            assertEquals(values.length, tuple.arity());
            assertArrayEquals(values, publicFields(tuple), delta);
        }

        private static java.util.stream.Stream<Arguments> arrayInputsWithTolerance() {
            return java.util.stream.Stream.of(Arguments.of(new float[] { 42.0f }, FloatTuple1.class, 0.0001f),
                    Arguments.of(new float[] { 1.5f }, FloatTuple1.class, DELTA), Arguments.of(new float[] { 1.0f }, FloatTuple1.class, 0.001f),
                    Arguments.of(new float[] { 42.0f }, FloatTuple1.class, 0.001f), Arguments.of(new float[] { 1.0f, 2.0f }, FloatTuple2.class, 0.001f),
                    Arguments.of(new float[] { 1.0f, 2.0f, 3.0f }, FloatTuple3.class, 0.0001f),
                    Arguments.of(new float[] { 1.0f, 2.0f, 3.0f }, FloatTuple3.class, 0.001f),
                    Arguments.of(new float[] { 1.0f, 2.0f, 3.0f, 4.0f }, FloatTuple4.class, 0.001f),
                    Arguments.of(new float[] { 1.5f, 2.5f, 3.5f, 4.5f, 5.5f }, FloatTuple5.class, DELTA),
                    Arguments.of(new float[] { 1.0f, 2.0f, 3.0f, 4.0f, 5.0f }, FloatTuple5.class, 0.001f),
                    Arguments.of(new float[] { 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f }, FloatTuple6.class, 0.001f),
                    Arguments.of(new float[] { 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f }, FloatTuple7.class, 0.001f),
                    Arguments.of(new float[] { 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f }, FloatTuple8.class, 0.001f),
                    Arguments.of(new float[] { 1.5f, 2.5f, 3.5f, 4.5f, 5.5f, 6.5f, 7.5f, 8.5f, 9.5f }, FloatTuple9.class, DELTA),
                    Arguments.of(new float[] { 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f }, FloatTuple9.class, 0.001f));
        }
    }

    @Nested
    class ArityTests {

        @ParameterizedTest(name = "{0}")
        @MethodSource("arityCases")
        void arity_inputCases_returnsElementCount(String scenario, FloatTuple<?> tuple, int expected) {
            assertEquals(expected, tuple.arity(), scenario);
        }

        private static java.util.stream.Stream<Arguments> arityCases() {
            return java.util.stream.Stream.of(Arguments.of("from(new float[0])", FloatTuple.from(new float[0]), 0),
                    Arguments.of("of(1.0F)", FloatTuple.of(1.0F), 1), Arguments.of("of(1.0F, 2.0F)", FloatTuple.of(1.0F, 2.0F), 2),
                    Arguments.of("of(1.0F, 2.0F, 3.0F)", FloatTuple.of(1.0F, 2.0F, 3.0F), 3),
                    Arguments.of("of(1.0F, 2.0F, 3.0F, 4.0F)", FloatTuple.of(1.0F, 2.0F, 3.0F, 4.0F), 4),
                    Arguments.of("of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F)", FloatTuple.of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F), 5),
                    Arguments.of("of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F)", FloatTuple.of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F), 6),
                    Arguments.of("of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F, 7.0F)", FloatTuple.of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F, 7.0F), 7),
                    Arguments.of("of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F, 7.0F, 8.0F)", FloatTuple.of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F, 7.0F, 8.0F), 8),
                    Arguments.of("of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F, 7.0F, 8.0F, 9.0F)",
                            FloatTuple.of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F, 7.0F, 8.0F, 9.0F), 9));
        }
    }

    @Nested
    class MinTests {

        @ParameterizedTest(name = "min {0} = {1}")
        @MethodSource("minInputs")
        void min_returnsSmallestComponent(float[] values, float expected) {
            assertEquals(expected, createWithOf(values).min());
        }

        private static java.util.stream.Stream<Arguments> minInputs() {
            return java.util.stream.Stream.of(Arguments.of(new float[] { 1.0f }, 1.0f), Arguments.of(new float[] { 5.5f }, 5.5f),
                    Arguments.of(new float[] { 1.0f, 2.0f }, 1.0f), Arguments.of(new float[] { 1.0f, 2.0f, 3.0f }, 1.0f),
                    Arguments.of(new float[] { 3.0f, 1.0f, 2.0f }, 1.0f), Arguments.of(new float[] { 10.5f, -3.2f, 0.0f, 7.1f, -10.0f }, -10.0f));
        }

        @ParameterizedTest(name = "min {0} = {1} within {2}")
        @MethodSource("minInputsWithinTolerance")
        void min_returnsSmallestComponentWithinTolerance(float[] values, float expected, float delta) {
            assertEquals(expected, createWithOf(values).min(), delta);
        }

        private static java.util.stream.Stream<Arguments> minInputsWithinTolerance() {
            return java.util.stream.Stream.of(Arguments.of(new float[] { 5.0f }, 5.0f, 0.0001f), Arguments.of(new float[] { 1.0f }, 1.0f, 0.001f),
                    Arguments.of(new float[] { 42.0f }, 42.0f, 0.001f), Arguments.of(new float[] { 3.0f, 1.0f }, 1.0f, 0.0001f),
                    Arguments.of(new float[] { 3.0f, 1.0f, 2.0f }, 1.0f, 0.0001f), Arguments.of(new float[] { 3.0f, 1.0f, 2.0f }, 1.0f, 0.001f),
                    Arguments.of(new float[] { -5.0f, -1.0f, -10.0f }, -10.0f, 0.001f));
        }

        @Test
        void baseMinMax_naNPropagationAndEmpty() {
            // Tuple containing a NaN element should produce NaN min/max (was previously
            // incorrectly skipping NaN via N.min/N.max).
            final FloatTuple.FloatTuple4 tupleWithNaN = FloatTuple.of(1.0f, Float.NaN, 2.0f, 3.0f);
            assertTrue(Float.isNaN(tupleWithNaN.min()), "min() should propagate NaN");
            assertTrue(Float.isNaN(tupleWithNaN.max()), "max() should propagate NaN");

            // NaN in trailing position also propagates (covers loop tail).
            final FloatTuple.FloatTuple4 tupleNaNLast = FloatTuple.of(1.0f, 2.0f, 3.0f, Float.NaN);
            assertTrue(Float.isNaN(tupleNaNLast.min()));
            assertTrue(Float.isNaN(tupleNaNLast.max()));

            // Without NaN, results are still correct.
            final FloatTuple.FloatTuple4 tuple = FloatTuple.of(4.5f, 1.5f, 3.5f, 2.5f);
            assertEquals(1.5f, tuple.min(), 0.0f);
            assertEquals(4.5f, tuple.max(), 0.0f);

            // Single element including NaN still propagates.
            final FloatTuple.FloatTuple1 onlyNaN = FloatTuple.of(Float.NaN);
            assertTrue(Float.isNaN(onlyNaN.min()));
            assertTrue(Float.isNaN(onlyNaN.max()));

            // Median follows Float.compare ordering, where NaN sorts after finite values.
            assertEquals(1.0f, FloatTuple.of(1.0f, Float.NaN).lowerMedian(), 0.0f);
            assertEquals(1.0f, FloatTuple.of(Float.NaN, 1.0f).lowerMedian(), 0.0f);

            // Empty min/max/median must throw NoSuchElementException; average() returns an empty OptionalDouble.
            final var empty = assertInstanceOf(FloatTuple.FloatTuple0.class, FloatTuple.from(new float[0]));
            assertThrows(NoSuchElementException.class, empty::min);
            assertThrows(NoSuchElementException.class, empty::max);
            assertThrows(NoSuchElementException.class, empty::median);
            assertTrue(empty.average().isEmpty());
        }

        @Test
        void min_emptyTuple_throwsNoSuchElementException() {
            FloatTuple<?> tuple = FloatTuple.from(new float[0]);
            assertThrows(NoSuchElementException.class, tuple::min);
        }

        @Test
        void min_handlesNonemptyAndEmptyTuples() {
            FloatTuple.FloatTuple3 tuple = FloatTuple.of(3.5f, 1.5f, 2.5f);
            assertEquals(1.5f, tuple.min(), DELTA);

            var empty = assertInstanceOf(FloatTuple.FloatTuple0.class, FloatTuple.from(new float[0]));
            assertThrows(NoSuchElementException.class, () -> empty.min());
        }

        @Test
        void min_unsortedTripleAndDescendingPair_returnsSmallerValue() {
            // FloatTuple.FloatTuple3 tuple = FloatTuple.of(3.0f, 1.0f, 2.0f);
            // float min = tuple.min();   // 1.0f
            FloatTuple.FloatTuple3 tuple = FloatTuple.of(3.0f, 1.0f, 2.0f);
            assertEquals(1.0f, tuple.min(), 0.001f);

            // FloatTuple.FloatTuple2 pair = FloatTuple.of(2.5f, 1.5f);
            // float minPair = pair.min();   // 1.5f
            FloatTuple.FloatTuple2 pair = FloatTuple.of(2.5f, 1.5f);
            assertEquals(1.5f, pair.min(), 0.001f);
        }

        @Test
        void minMax_nanPropagation_arity4to9() {
            final float n = Float.NaN;

            assertTrue(Float.isNaN(FloatTuple.of(1f, n, 2f, 3f).min()));
            assertTrue(Float.isNaN(FloatTuple.of(1f, n, 2f, 3f).max()));
            assertTrue(Float.isNaN(FloatTuple.of(1f, 2f, 3f, 4f, n).min()));
            assertTrue(Float.isNaN(FloatTuple.of(1f, 2f, 3f, 4f, n).max()));
            assertTrue(Float.isNaN(FloatTuple.of(n, 2f, 3f, 4f, 5f, 6f).min()));
            assertTrue(Float.isNaN(FloatTuple.of(n, 2f, 3f, 4f, 5f, 6f).max()));
            assertTrue(Float.isNaN(FloatTuple.of(1f, 2f, 3f, n, 5f, 6f, 7f).min()));
            assertTrue(Float.isNaN(FloatTuple.of(1f, 2f, 3f, n, 5f, 6f, 7f).max()));
            assertTrue(Float.isNaN(FloatTuple.of(1f, 2f, 3f, 4f, 5f, 6f, 7f, n).min()));
            assertTrue(Float.isNaN(FloatTuple.of(1f, 2f, 3f, 4f, 5f, 6f, 7f, n).max()));
            assertTrue(Float.isNaN(FloatTuple.of(1f, 2f, 3f, 4f, 5f, 6f, 7f, 8f, n).min()));
            assertTrue(Float.isNaN(FloatTuple.of(1f, 2f, 3f, 4f, 5f, 6f, 7f, 8f, n).max()));

            // Without NaN, results are still correct.
            assertEquals(1f, FloatTuple.of(4f, 1f, 3f, 2f).min(), 0f);
            assertEquals(4f, FloatTuple.of(4f, 1f, 3f, 2f).max(), 0f);
            assertEquals(1f, FloatTuple.of(4f, 1f, 3f, 2f, 5f).min(), 0f);
            assertEquals(5f, FloatTuple.of(4f, 1f, 3f, 2f, 5f).max(), 0f);
            assertEquals(1f, FloatTuple.of(4f, 1f, 3f, 2f, 5f, 6f).min(), 0f);
            assertEquals(6f, FloatTuple.of(4f, 1f, 3f, 2f, 5f, 6f).max(), 0f);
            assertEquals(1f, FloatTuple.of(4f, 1f, 3f, 2f, 5f, 6f, 7f).min(), 0f);
            assertEquals(7f, FloatTuple.of(4f, 1f, 3f, 2f, 5f, 6f, 7f).max(), 0f);
            assertEquals(1f, FloatTuple.of(4f, 1f, 3f, 2f, 5f, 6f, 7f, 8f).min(), 0f);
            assertEquals(8f, FloatTuple.of(4f, 1f, 3f, 2f, 5f, 6f, 7f, 8f).max(), 0f);
            assertEquals(1f, FloatTuple.of(4f, 1f, 3f, 2f, 5f, 6f, 7f, 8f, 9f).min(), 0f);
            assertEquals(9f, FloatTuple.of(4f, 1f, 3f, 2f, 5f, 6f, 7f, 8f, 9f).max(), 0f);
        }

        @Test
        void min_concreteEmptyTuple_throwsNoSuchElementException() {
            var tuple = assertInstanceOf(FloatTuple0.class, FloatTuple.from(new float[0]));
            assertThrows(NoSuchElementException.class, () -> tuple.min());
        }
    }

    @Nested
    class MaxTests {

        @ParameterizedTest(name = "max {0} = {1}")
        @MethodSource("maxInputs")
        void max_returnsLargestComponent(float[] values, float expected) {
            assertEquals(expected, createWithOf(values).max());
        }

        private static java.util.stream.Stream<Arguments> maxInputs() {
            return java.util.stream.Stream.of(Arguments.of(new float[] { 1.0f }, 1.0f), Arguments.of(new float[] { 5.5f }, 5.5f),
                    Arguments.of(new float[] { 1.0f, 2.0f }, 2.0f), Arguments.of(new float[] { 1.0f, 2.0f, 3.0f }, 3.0f),
                    Arguments.of(new float[] { 3.0f, 1.0f, 2.0f }, 3.0f), Arguments.of(new float[] { 10.5f, -3.2f, 0.0f, 7.1f, -10.0f }, 10.5f));
        }

        @ParameterizedTest(name = "max {0} = {1} within {2}")
        @MethodSource("maxInputsWithinTolerance")
        void max_returnsLargestComponentWithinTolerance(float[] values, float expected, float delta) {
            assertEquals(expected, createWithOf(values).max(), delta);
        }

        private static java.util.stream.Stream<Arguments> maxInputsWithinTolerance() {
            return java.util.stream.Stream.of(Arguments.of(new float[] { 5.0f }, 5.0f, 0.0001f), Arguments.of(new float[] { 1.0f }, 1.0f, 0.001f),
                    Arguments.of(new float[] { 42.0f }, 42.0f, 0.001f), Arguments.of(new float[] { 3.0f, 1.0f }, 3.0f, 0.0001f),
                    Arguments.of(new float[] { 3.0f, 1.0f, 2.0f }, 3.0f, 0.0001f), Arguments.of(new float[] { 3.0f, 1.0f, 2.0f }, 3.0f, 0.001f),
                    Arguments.of(new float[] { 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f }, 7.0f, 0.001f));
        }

        @Test
        void max_emptyTuple_throwsNoSuchElementException() {
            FloatTuple<?> tuple = FloatTuple.from(new float[0]);
            assertThrows(NoSuchElementException.class, tuple::max);
        }

        @Test
        void max_handlesNonemptyAndEmptyTuples() {
            FloatTuple.FloatTuple3 tuple = FloatTuple.of(3.5f, 1.5f, 2.5f);
            assertEquals(3.5f, tuple.max(), DELTA);

            var empty = assertInstanceOf(FloatTuple.FloatTuple0.class, FloatTuple.from(new float[0]));
            assertThrows(NoSuchElementException.class, () -> empty.max());
        }

        @Test
        void max_concreteEmptyTuple_throwsNoSuchElementException() {
            var tuple = assertInstanceOf(FloatTuple0.class, FloatTuple.from(new float[0]));
            assertThrows(NoSuchElementException.class, () -> tuple.max());
        }
    }

    @Nested
    class SumTests {

        @ParameterizedTest(name = "sum {0} = {1}")
        @MethodSource("sumInputs")
        void sum_addsEveryComponent(float[] values, float expected) {
            assertEquals(expected, createWithOf(values).sum());
        }

        private static java.util.stream.Stream<Arguments> sumInputs() {
            return java.util.stream.Stream.of(Arguments.of(new float[] { 1.0f }, 1.0f), Arguments.of(new float[] { 1.0f, 2.0f }, 3.0f),
                    Arguments.of(new float[] { 1.0f, 2.0f, 3.0f }, 6.0f), Arguments.of(new float[] { 1.0f, 2.0f, 3.0f, 4.0f, 5.0f }, 15.0f));
        }

        @ParameterizedTest(name = "sum {0} = {1} within {2}")
        @MethodSource("sumInputsWithinTolerance")
        void sum_addsEveryComponentWithinTolerance(float[] values, float expected, float delta) {
            assertEquals(expected, createWithOf(values).sum(), delta);
        }

        private static java.util.stream.Stream<Arguments> sumInputsWithinTolerance() {
            return java.util.stream.Stream.of(Arguments.of(new float[] { 5.0f }, 5.0f, 0.0001f), Arguments.of(new float[] { 3.14f }, 3.14f, 0.001f),
                    Arguments.of(new float[] { 1.0f }, 1.0f, 0.001f), Arguments.of(new float[] { 42.0f }, 42.0f, 0.001f),
                    Arguments.of(new float[] { 1.5f, 2.5f }, 4.0f, 0.0001f), Arguments.of(new float[] { 1.0f, 2.0f, 3.0f }, 6.0f, 0.0001f),
                    Arguments.of(new float[] { 1.0f, 2.0f, 3.0f }, 6.0f, 0.001f), Arguments.of(new float[] { 1.0f, 2.0f, 3.0f, 4.0f }, 10.0f, 0.001f),
                    Arguments.of(new float[] { 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f }, 21.0f, 0.001f),
                    Arguments.of(new float[] { 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f }, 45.0f, 0.001f));
        }

        @Test
        void pairSumRoundsBothSidesOfEachPowerOfTwo() {
            // The spacing just below a power of two is half that above it. Start where both
            // midpoints can be represented as float offsets from the power of two.
            for (int exponent = Float.MIN_EXPONENT + 2; exponent <= Float.MAX_EXPONENT; exponent++) {
                final float power = Math.scalb(1f, exponent);
                final float above = Math.ulp(power) / 2;
                final float below = above / 2;

                assertEquals(power, FloatTuple.of(power, above).sum());
                assertEquals(Math.nextUp(power), FloatTuple.of(power, Math.nextUp(above)).sum());
                assertEquals(power, FloatTuple.of(power, -below).sum());
                assertEquals(Math.nextDown(power), FloatTuple.of(power, -Math.nextUp(below)).sum());
            }
        }

        @ParameterizedTest(name = "sumToDouble at arity {0}")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void sumToDouble_allArities_retainsUnitsBeyondFloatPrecision(int arity) {
            float[] values = new float[arity];
            if (arity > 0) {
                values[0] = 0x1p24f;
                java.util.Arrays.fill(values, 1, arity, 1f);
            }

            FloatTuple<?> tuple = FloatTuple.from(values);
            double expected = arity == 0 ? 0d : 16_777_216d + (arity - 1);

            assertEquals(expected, tuple.sumToDouble());
            assertEquals((float) expected, tuple.sum());
            if (arity == 0) {
                assertTrue(tuple.average().isEmpty());
            } else {
                assertEquals(expected / arity, tuple.average().getAsDouble());
            }
        }

        @Test
        void sum_concreteEmptyTuple_returnsZero_withinOneTenThousandth() {
            var tuple = assertInstanceOf(FloatTuple0.class, FloatTuple.from(new float[0]));
            assertEquals(0.0f, tuple.sum(), 0.0001f);
        }

        @Test
        void sum_emptyAndNaN() {
            assertEquals(0.0f, FloatTuple.from(new float[0]).sum());
            assertTrue(Float.isNaN(FloatTuple.of(1.0f, Float.NaN).sum()));
            assertTrue(Float.isNaN(FloatTuple.of(Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY).sum()));
        }

        @Test
        void sum_isCompensatedNotLeftToRight() {
            // accumulated in double, so the two trailing units survive
            final float big = Float.parseFloat("16777216"), one = 1f;
            assertEquals(1.6777218E7f, FloatTuple.of(big, one, one).sum());
            assertEquals(1.6777216E7f, big + one + one, "plain left-to-right addition loses both units");

            // The double accumulator also avoids intermediate float overflow before cancellation.
            assertEquals(Float.MAX_VALUE, FloatTuple.of(Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE).sum());
            assertEquals(-Float.MAX_VALUE, FloatTuple.of(-Float.MAX_VALUE, -Float.MAX_VALUE, Float.MAX_VALUE).sum());
        }

        @Test
        void sum_narrowingTheCompensatedTotalRoundsAgain() {
            // The double total drops 2^-60 and lands exactly on the float midpoint 1 + 2^-24, which narrows to even
            // (1.0f), although the exact total lies above that midpoint and rounds to Math.nextUp(1.0f).
            assertEquals(1.0f, FloatTuple.of(1.0f, 0x1p-24f, 0x1p-60f).sum());
            assertEquals(Math.nextUp(1.0f), (float) (1.0 + 0x1p-24 + 0x1p-52), "a total just above the midpoint rounds up");
        }

        @Test
        void sum_losesSignOfZeroBeyondArityOne() {
            assertEquals(Float.floatToRawIntBits(-0.0f), Float.floatToRawIntBits(FloatTuple.of(-0.0f).sum()));
            assertEquals(Float.floatToRawIntBits(0.0f), Float.floatToRawIntBits(FloatTuple.of(-0.0f, -0.0f).sum()));
            final float negZero = Float.parseFloat("-0.0");
            assertEquals(Float.floatToRawIntBits(-0.0f), Float.floatToRawIntBits(negZero + negZero));
        }

        @Test
        void sum_handlesNonemptyAndEmptyTuples() {
            FloatTuple.FloatTuple3 tuple = FloatTuple.of(1.5f, 2.5f, 3.0f);
            assertEquals(7.0f, tuple.sum(), DELTA);

            var empty = assertInstanceOf(FloatTuple.FloatTuple0.class, FloatTuple.from(new float[0]));
            assertEquals(0.0f, empty.sum(), DELTA);
        }

        @Test
        void sum_emptyTuple_returnsZero() {
            FloatTuple<?> tuple = FloatTuple.from(new float[0]);
            assertEquals(0.0f, tuple.sum());
        }

        @Test
        void sum_concreteEmptyTuple_returnsZero() {
            var tuple = assertInstanceOf(FloatTuple0.class, FloatTuple.from(new float[0]));
            assertEquals(0.0f, tuple.sum(), 0.001f);
        }

        @Test
        void widerTotalsCanDifferEvenWhenRoundedSumsAndMeansAreEqual() {
            final FloatTuple<?> first = FloatTuple.of(1.5f, 0x1p-52f, 0f);
            final FloatTuple<?> second = FloatTuple.of(1.5f, 0x1p-52f, 0x1p-52f);
            assertEquals(first.sum(), second.sum());
            assertEquals(first.average(), second.average());
            assertEquals(Math.nextUp(1.5d), first.sumToDouble());
            assertEquals(Math.nextUp(Math.nextUp(1.5d)), second.sumToDouble());
        }

        @Test
        void sumRoundsToInfinityOnlyAtTheOverflowMidpoint() {
            // The spacing at Float.MAX_VALUE is 2^104. Straddle the half-step with adjacent floats.
            final float belowHalfStep = Math.nextDown(0x1p103f);
            for (final float sign : new float[] { -1f, 1f }) {
                final float largest = sign * Float.MAX_VALUE;
                final FloatTuple<?> below = FloatTuple.of(largest, sign * belowHalfStep);
                final FloatTuple<?> midpoint = FloatTuple.of(largest, sign * 0x1p103f);
                assertEquals((double) largest + sign * belowHalfStep, below.sumToDouble());
                assertEquals(largest, below.sum());
                assertEquals(largest + sign * 0x1p103d, midpoint.sumToDouble());
                assertEquals(sign * Float.POSITIVE_INFINITY, midpoint.sum());
            }
        }

        @Test
        void sumOverflowDependsOnTheRoundedDoubleTotal() {
            // The exact total is 2^70 below the overflow midpoint, but its nearest double is the midpoint itself.
            final float[] values = { Float.MAX_VALUE, 0x1p103f, -0x1p70f };
            final FloatTuple<?> tuple = FloatTuple.of(values[0], values[1], values[2]);

            assertEquals(Float.MAX_VALUE + 0x1p103d, tuple.sumToDouble());
            assertEquals(Float.POSITIVE_INFINITY, tuple.sum());
            assertEquals(N.sum(values), tuple.sum());
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("doubleTotals")
        void sumToDouble_specialValues_preservesCompensationAndSigns(String scenario, FloatTuple<?> tuple, double expected) {
            assertEquals(expected, tuple.sumToDouble(), scenario);
            assertEquals((float) expected, tuple.sum(), scenario);
            assertEquals(expected / tuple.arity(), tuple.average().getAsDouble(), scenario);
        }

        private static java.util.stream.Stream<Arguments> doubleTotals() {
            return java.util.stream.Stream.of(Arguments.of("single negative zero", FloatTuple.of(-0f), -0d),
                    Arguments.of("two negative zeros", FloatTuple.of(-0f, -0f), 0d),
                    Arguments.of("positive float overflow", FloatTuple.of(Float.MAX_VALUE, Float.MAX_VALUE), 2d * Float.MAX_VALUE),
                    Arguments.of("negative float overflow", FloatTuple.of(-Float.MAX_VALUE, -Float.MAX_VALUE), -2d * Float.MAX_VALUE),
                    Arguments.of("subnormal survives cancellation", FloatTuple.of(Float.MAX_VALUE, Float.MIN_VALUE, -Float.MAX_VALUE),
                            (double) Float.MIN_VALUE),
                    Arguments.of("float midpoint", FloatTuple.of(1f, 0x1p-24f, 0x1p-60f), 1d + 0x1p-24),
                    Arguments.of("infinity", FloatTuple.of(Float.POSITIVE_INFINITY, 1f, -1f), Double.POSITIVE_INFINITY),
                    Arguments.of("opposite infinities", FloatTuple.of(Float.NEGATIVE_INFINITY, 1f, Float.POSITIVE_INFINITY), Double.NaN),
                    Arguments.of("NaN", FloatTuple.of(1f, Float.NaN, 2f, 3f), Double.NaN));
        }
    }

    @Nested
    class AverageTests {

        @ParameterizedTest(name = "average {0} = {1}")
        @MethodSource("averageInputs")
        void average_returnsArithmeticMean(float[] values, double expected) {
            assertEquals(expected, createWithOf(values).average().getAsDouble());
        }

        private static java.util.stream.Stream<Arguments> averageInputs() {
            return java.util.stream.Stream.of(Arguments.of(new float[] { 1.0f }, 1d), Arguments.of(new float[] { 5.0f }, 5.0),
                    Arguments.of(new float[] { 1.0f, 2.0f }, 1.5d), Arguments.of(new float[] { 1.0f, 2.0f, 3.0f }, 2d),
                    Arguments.of(new float[] { 1.0f, 2.0f, 3.0f }, 2.0), Arguments.of(new float[] { 2.0f, 4.0f, 6.0f, 8.0f, 10.0f }, 6.0));
        }

        @ParameterizedTest(name = "average {0} = {1} within {2}")
        @MethodSource("averageInputsWithinTolerance")
        void average_returnsArithmeticMeanWithinTolerance(float[] values, double expected, double delta) {
            assertEquals(expected, createWithOf(values).average().getAsDouble(), delta);
        }

        private static java.util.stream.Stream<Arguments> averageInputsWithinTolerance() {
            return java.util.stream.Stream.of(Arguments.of(new float[] { 5.0f }, 5.0, 0.0001), Arguments.of(new float[] { 1.0f }, 1.0, 0.001),
                    Arguments.of(new float[] { 42.0f }, 42.0, 0.001), Arguments.of(new float[] { 1.0f, 3.0f }, 2.0, 0.0001),
                    Arguments.of(new float[] { 10.0f, 20.0f }, 15.0, 0.001), Arguments.of(new float[] { 1.0f, 2.0f, 3.0f }, 2.0, 0.0001),
                    Arguments.of(new float[] { 1.0f, 2.0f, 3.0f }, 2.0, 0.001), Arguments.of(new float[] { 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f }, 3.5, 0.001));
        }

        @Test
        void average_emptyTuple_returnsEmptyOptional() {
            FloatTuple<?> tuple = FloatTuple.from(new float[0]);
            assertTrue(tuple.average().isEmpty());
        }

        @Test
        void average_isOverflowSafeUnlikeSum() {
            assertEquals(Float.POSITIVE_INFINITY, FloatTuple.of(Float.MAX_VALUE, Float.MAX_VALUE).sum());
            assertEquals(3.4028234663852886E38, FloatTuple.of(Float.MAX_VALUE, Float.MAX_VALUE).average().getAsDouble());
        }

        @Test
        void average_losesSignOfZeroBeyondArityOne() {
            assertEquals(Double.doubleToRawLongBits(-0.0), Double.doubleToRawLongBits(FloatTuple.of(-0.0f).average().getAsDouble()));
            assertEquals(Double.doubleToRawLongBits(0.0), Double.doubleToRawLongBits(FloatTuple.of(-0.0f, -0.0f).average().getAsDouble()));
        }

        @Test
        void average_handlesNonemptyAndEmptyTuples() {
            FloatTuple.FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            assertEquals(2.0f, tuple.average().getAsDouble(), DELTA);

            var empty = assertInstanceOf(FloatTuple.FloatTuple0.class, FloatTuple.from(new float[0]));
            assertTrue(empty.average().isEmpty());
        }

        @Test
        void averageAndMedianPreserveFiniteFloatBoundaries() {
            for (int len = 2; len <= 9; len++) {
                final float[] values = new float[len];

                for (int i = 0; i < len; i++) {
                    values[i] = Float.MAX_VALUE;
                }

                assertEquals(Float.MAX_VALUE, FloatTuple.from(values).average().getAsDouble(), "average for arity " + len);
                assertEquals(Float.MAX_VALUE, FloatTuple.from(values).median(), "median for arity " + len);
            }

            assertEquals(-(double) Float.MAX_VALUE, FloatTuple.of(-Float.MAX_VALUE, -Float.MAX_VALUE).median());
            assertEquals(Float.MIN_VALUE, FloatTuple.of(Float.MIN_VALUE, Float.MIN_VALUE).median());
            assertEquals(Float.MAX_VALUE, FloatTuple.of(0f, Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE).median());
        }

        @Test
        void average_concreteEmptyTuple_returnsEmptyOptional() {
            var tuple = assertInstanceOf(FloatTuple0.class, FloatTuple.from(new float[0]));
            assertTrue(tuple.average().isEmpty());
        }

        @Test
        void average_finiteCancellationIsRecoveredInEitherOrder() {
            assertEquals(0.3333333333333333, FloatTuple.of(1.0f, 1.0E38f, -1.0E38f).average().getAsDouble());
            assertEquals(0.3333333333333333, FloatTuple.of(1.0E38f, -1.0E38f, 1.0f).average().getAsDouble());
            assertEquals(1.0f, FloatTuple.of(1.0f, 1.0E38f, -1.0E38f).sum());
            assertEquals(0.0f, 1.0f + 1.0E38f + -1.0E38f, "plain float addition loses the 1.0f");
        }
    }

    @Nested
    class MedianTests {

        @Test
        void median_emptyTuple_throwsNoSuchElementException() {
            FloatTuple<?> tuple = FloatTuple.from(new float[0]);
            assertThrows(NoSuchElementException.class, tuple::median);
        }

        @Test
        void median_usesTheMiddlePairWhenInfinitiesArePresent() {
            final FloatTuple.FloatTuple2 t = FloatTuple.of(Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY);
            assertEquals(Float.NEGATIVE_INFINITY, t.min());
            assertEquals(Float.POSITIVE_INFINITY, t.max());
            assertTrue(Double.isNaN(t.median()));
            assertEquals(Float.NEGATIVE_INFINITY, t.lowerMedian());

            assertEquals(2.5d, FloatTuple.of(Float.NEGATIVE_INFINITY, 2f, 3f, Float.POSITIVE_INFINITY).median());
        }

        @ParameterizedTest
        @ValueSource(ints = { 3, 5, 7, 9 })
        void oddMedianWidensTheSelectedFloatExactly(final int arity) {
            final float[] values = new float[arity];
            java.util.Arrays.fill(values, 0, arity / 2, Float.NEGATIVE_INFINITY);
            java.util.Arrays.fill(values, arity / 2, arity - 1, Float.NaN);

            for (final float middle : new float[] { -Float.MIN_VALUE, -0f, 0f, Float.MIN_VALUE, Float.MAX_VALUE, Float.POSITIVE_INFINITY, Float.NaN }) {
                values[arity - 1] = middle;
                final FloatTuple<?> tuple = FloatTuple.from(values);

                assertEquals(middle, tuple.median());
                assertEquals(middle, tuple.lowerMedian());
            }
        }

        @Test
        void median_usesTotalOrderingSoNaNSortsLast() {
            assertEquals(3.0, FloatTuple.of(1.0f, Float.NaN, 3.0f).median());
        }

        @Test
        void medians_matchSortedOrderForAllPlacementsOfSpecialValues() {
            float alternateNaN = Float.intBitsToFloat(0xffc01234);
            float[][] pairs = { { -0.0f, +0.0f }, { Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY }, { Float.POSITIVE_INFINITY, alternateNaN },
                    { Float.MAX_VALUE, Float.NaN }, { -Float.MIN_VALUE, +0.0f } };

            for (int arity = 4; arity <= 9; arity++) {
                float[] values = new float[arity];
                for (float[] pair : pairs) {
                    for (int mask = 0; mask < 1 << arity; mask++) {
                        for (int i = 0; i < arity; i++) {
                            values[i] = pair[(mask >>> i) & 1];
                        }

                        FloatTuple<?> tuple = FloatTuple.from(values);
                        java.util.Arrays.sort(values);
                        float lower = values[(arity - 1) / 2];
                        float upper = values[arity / 2];
                        double expected = Float.compare(lower, upper) == 0 ? lower : ((double) lower + upper) / 2d;
                        assertEquals(lower, tuple.lowerMedian());
                        assertEquals(expected, tuple.median());
                    }
                }
            }
        }

        @Test
        void tuple4_medianAndLowerMedian_all24Permutations() {
            float[][] datasets = { { 1.0f, 2.0f, 3.0f, 4.0f }, { -5.0f, -5.0f, 10.0f, 10.0f }, { 7.5f, 7.5f, 7.5f, 7.5f },
                    { Float.NEGATIVE_INFINITY, -0.0f, 0.0f, Float.POSITIVE_INFINITY },
                    { Float.NEGATIVE_INFINITY, Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY }, { -0.0f, 0.0f, 1.0f, Float.NaN },
                    { Float.NEGATIVE_INFINITY, -1.0f, Float.POSITIVE_INFINITY, Float.NaN },
                    { Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE },
                    { -Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE }, { -0.0f, -0.0f, 0.0f, 0.0f }, { -0.0f, -0.0f, -0.0f, -0.0f } };

            for (float[] base : datasets) {
                float[] expected = base.clone();
                java.util.Arrays.sort(expected);
                double expectedMedian = ((double) expected[1] + (double) expected[2]) / 2d;
                float expectedLower = expected[1];

                forEachPermutation(base.clone(), 0, perm -> {
                    FloatTuple4 tuple = FloatTuple.of(perm[0], perm[1], perm[2], perm[3]);
                    assertEquals(Double.doubleToLongBits(expectedMedian), Double.doubleToLongBits(tuple.median()));
                    assertEquals(Float.floatToIntBits(expectedLower), Float.floatToIntBits(tuple.lowerMedian()));
                });
            }
        }

        @Test
        void tuple5_medianAndLowerMedian_all120Permutations() {
            float[][] datasets = { { 1.0f, 2.0f, 3.0f, 4.0f, 5.0f }, { -10.0f, -10.0f, 0.0f, 5.0f, 5.0f },
                    { Float.NEGATIVE_INFINITY, -0.0f, 0.0f, Float.POSITIVE_INFINITY, Float.NaN }, { -0.0f, -0.0f, 0.0f, 0.0f, Float.NaN },
                    { Float.NaN, Float.NaN, 1.0f, -1.0f, 0.0f } };

            for (float[] base : datasets) {
                float[] expected = base.clone();
                java.util.Arrays.sort(expected);
                float expectedLower = expected[2];
                double expectedMedian = expectedLower;

                forEachPermutation(base.clone(), 0, perm -> {
                    FloatTuple5 tuple = FloatTuple.of(perm[0], perm[1], perm[2], perm[3], perm[4]);
                    assertEquals(Float.floatToIntBits(expectedLower), Float.floatToIntBits(tuple.lowerMedian()));
                    assertEquals(Double.doubleToLongBits(expectedMedian), Double.doubleToLongBits(tuple.median()));
                });
            }
        }

        private static void forEachPermutation(float[] arr, int start, java.util.function.Consumer<float[]> action) {
            if (start == arr.length) {
                action.accept(arr);
                return;
            }
            for (int i = start; i < arr.length; i++) {
                float tmp = arr[start];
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
        void lowerMedian_selectsLowerMiddleValue(float[] values, float expected) {
            assertEquals(expected, createWithOf(values).lowerMedian());
        }

        private static java.util.stream.Stream<Arguments> lowerMedianInputs() {
            return java.util.stream.Stream.of(Arguments.of(new float[] { 1.0f }, 1.0f), Arguments.of(new float[] { 5.5f }, 5.5f),
                    Arguments.of(new float[] { 1.0f, 2.0f }, 1.0f), Arguments.of(new float[] { 1.0f, 2.0f, 3.0f }, 2.0f),
                    Arguments.of(new float[] { 30.0f, 10.0f, 20.0f }, 20.0f), Arguments.of(new float[] { 1.0f, 2.0f, 3.0f, 4.0f }, 2.0f));
        }

        @ParameterizedTest(name = "lowerMedian {0} = {1} within {2}")
        @MethodSource("lowerMedianInputsWithinTolerance")
        void lowerMedian_selectsLowerMiddleValueWithinTolerance(float[] values, float expected, float delta) {
            assertEquals(expected, createWithOf(values).lowerMedian(), delta);
        }

        private static java.util.stream.Stream<Arguments> lowerMedianInputsWithinTolerance() {
            return java.util.stream.Stream.of(Arguments.of(new float[] { 5.0f }, 5.0f, 0.0001f), Arguments.of(new float[] { 1.0f }, 1.0f, 0.001f),
                    Arguments.of(new float[] { 42.0f }, 42.0f, 0.001f), Arguments.of(new float[] { 30.0f, 10.0f, 20.0f }, 20.0f, 0.0001f),
                    Arguments.of(new float[] { 3.0f, 1.0f, 2.0f }, 2.0f, 0.001f), Arguments.of(new float[] { 30.0f, 10.0f, 20.0f }, 20.0f, 0.001f),
                    Arguments.of(new float[] { 1.0f, 2.0f, 3.0f, 4.0f }, 2.0f, 0.001f),
                    Arguments.of(new float[] { 1.0f, 2.0f, 3.0f, 4.0f, 5.0f }, 3.0f, 0.001f),
                    Arguments.of(new float[] { 5.0f, 1.0f, 3.0f, 2.0f, 4.0f }, 3.0f, 0.001f));
        }

        @Test
        void lowerMedian_evenArityDocExamplesDifferFromMedian() {
            assertEquals(2.0f, FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f).lowerMedian());
            assertEquals(2.5, FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f).median());
            assertEquals(3.0f, FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f).lowerMedian());
            assertEquals(3.5, FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f).median());
            assertEquals(4.0f, FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f).lowerMedian());
            assertEquals(4.5, FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f).median());
        }

        @Test
        void arity3_lowerMedian_ordersSpecialValuesLikeFloatCompare() {
            final float[] values = { Float.NaN, Float.NEGATIVE_INFINITY, -1.0f, -0.0f, 0.0f, 1.0f, Float.POSITIVE_INFINITY };

            for (final float a : values) {
                for (final float b : values) {
                    for (final float c : values) {
                        final float[] sorted = { a, b, c };
                        java.util.Arrays.sort(sorted);
                        final float actual = FloatTuple.of(a, b, c).lowerMedian();
                        assertEquals(0, Float.compare(sorted[1], actual), () -> "(" + a + ", " + b + ", " + c + ") -> " + actual);
                    }
                }
            }
        }

        @Test
        void lowerMedian_ascendingPair_returnsFirstComponent() {
            FloatTuple2 tuple = FloatTuple.of(1.0f, 2.0f);
            float median = tuple.lowerMedian();
            assertEquals(1.0f, median, 0f);
        }

        @Test
        void lowerMedian_selectsOrderedComponent() {
            FloatTuple.FloatTuple3 tuple = FloatTuple.of(3.5f, 1.5f, 2.5f);
            assertEquals(2.5f, tuple.lowerMedian(), DELTA);

            FloatTuple.FloatTuple4 evenTuple = FloatTuple.of(1.5f, 2.5f, 3.5f, 4.5f);
            assertEquals(2.5f, evenTuple.lowerMedian(), DELTA);

            var empty = assertInstanceOf(FloatTuple.FloatTuple0.class, FloatTuple.from(new float[0]));
            assertThrows(NoSuchElementException.class, () -> empty.lowerMedian());
        }

        @Test
        void lowerMedian_emptyTuple_throwsNoSuchElementException() {
            var tuple = assertInstanceOf(FloatTuple0.class, FloatTuple.from(new float[0]));
            assertThrows(NoSuchElementException.class, () -> tuple.lowerMedian());
        }
    }

    @Nested
    class ReversedTests {

        @ParameterizedTest(name = "reverse all fields at arity {0}")
        @ValueSource(ints = { 2, 3, 4, 5, 6, 7, 8, 9 })
        void reversed_preservesTypeAndReversesEveryField(int arity) {
            float[] values = sampleValues(arity);
            FloatTuple<?> tuple = createWithOf(values);
            FloatTuple<?> reversed = tuple.reversed();

            assertInstanceOf(tuple.getClass(), reversed);
            assertArrayEquals(values, publicFields(tuple));
            float[] fields = publicFields(reversed);
            for (int i = 0; i < arity; i++) {
                assertEquals(values[arity - 1 - i], fields[i], "field " + (i + 1));
            }
        }

        @Test
        void reversed_concreteEmptyTuple_returnsSameInstance() {
            var tuple = assertInstanceOf(FloatTuple0.class, FloatTuple.from(new float[0]));
            FloatTuple0 reversed = tuple.reversed();
            assertSame(tuple, reversed);
        }

        @Test
        void reversed_singleton_returnsSameInstance() {
            FloatTuple.FloatTuple1 tuple = FloatTuple.of(1.0f);
            FloatTuple.FloatTuple1 reversed = tuple.reversed();
            assertSame(tuple, reversed);
            assertEquals(1.0f, reversed._1);
        }

        @Test
        void reversed_singleton_preservesComponent() {
            FloatTuple1 tuple = FloatTuple.of(5.0f);
            FloatTuple1 reversed = tuple.reversed();
            assertEquals(5.0f, reversed._1, 0.0001f);
        }

        @Test
        void reversed_pair_reversesFieldOrder() {
            FloatTuple2 tuple = FloatTuple.of(1.0f, 2.0f);
            FloatTuple2 reversed = tuple.reversed();
            assertEquals(2.0f, reversed._1, 0.0001f);
            assertEquals(1.0f, reversed._2, 0.0001f);
        }

        @Test
        void reversed_triple_reversesFieldOrder() {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            FloatTuple3 reversed = tuple.reversed();
            assertEquals(3.0f, reversed._1, 0.0001f);
            assertEquals(2.0f, reversed._2, 0.0001f);
            assertEquals(1.0f, reversed._3, 0.0001f);
        }

        @Test
        void reversed_reversesElementOrder() {
            // Test Tuple0
            var empty = assertInstanceOf(FloatTuple.FloatTuple0.class, FloatTuple.from(new float[0]));
            FloatTuple.FloatTuple0 reversedEmpty = empty.reversed();
            assertEquals(0, reversedEmpty.arity());

            // Test Tuple1
            FloatTuple.FloatTuple1 tuple1 = FloatTuple.of(1.5f);
            FloatTuple.FloatTuple1 reversed1 = tuple1.reversed();
            assertEquals(1.5f, reversed1._1, DELTA);

            // Test Tuple2
            FloatTuple.FloatTuple2 tuple2 = FloatTuple.of(1.5f, 2.5f);
            FloatTuple.FloatTuple2 reversed2 = tuple2.reversed();
            assertEquals(2.5f, reversed2._1, DELTA);
            assertEquals(1.5f, reversed2._2, DELTA);

            // Test Tuple3
            FloatTuple.FloatTuple3 tuple3 = FloatTuple.of(1.5f, 2.5f, 3.5f);
            FloatTuple.FloatTuple3 reversed3 = tuple3.reversed();
            assertEquals(3.5f, reversed3._1, DELTA);
            assertEquals(2.5f, reversed3._2, DELTA);
            assertEquals(1.5f, reversed3._3, DELTA);

            // Test larger tuples
            FloatTuple.FloatTuple5 tuple5 = FloatTuple.of(1.5f, 2.5f, 3.5f, 4.5f, 5.5f);
            FloatTuple.FloatTuple5 reversed5 = tuple5.reversed();
            assertEquals(5.5f, reversed5._1, DELTA);
            assertEquals(4.5f, reversed5._2, DELTA);
            assertEquals(3.5f, reversed5._3, DELTA);
            assertEquals(2.5f, reversed5._4, DELTA);
            assertEquals(1.5f, reversed5._5, DELTA);
        }

        @Test
        void reversed_emptyTuple_preservesEmptyValue() {
            FloatTuple<?> tuple = FloatTuple.from(new float[0]);
            FloatTuple<?> reversed = tuple.reversed();
            assertEquals(0, reversed.arity());
        }

        @Test
        void reversed_singleton_preservesComponent_fractionalInput() {
            FloatTuple1 tuple = FloatTuple.of(5.5f);
            FloatTuple1 reversed = tuple.reversed();
            assertEquals(5.5f, reversed._1);
        }

        @Test
        void reversed_concreteEmptyTuple_preservesEmptyValue() {
            var tuple = assertInstanceOf(FloatTuple0.class, FloatTuple.from(new float[0]));
            FloatTuple<FloatTuple0> reversed = tuple.reversed();
            assertNotNull(reversed);
            assertEquals(0, reversed.arity());
        }

        @Test
        void reversed_singleton_preservesComponent_startsWithOne() {
            FloatTuple1 tuple = FloatTuple.of(1.0f);
            FloatTuple1 reversed = tuple.reversed();
            assertEquals(1.0f, reversed._1, 0.001f);
        }

        @Test
        void reversed_singleton_preservesComponent_fortyTwo() {
            FloatTuple1 tuple = FloatTuple.of(42.0f);
            FloatTuple1 reversed = tuple.reversed();
            assertEquals(42.0f, reversed._1, 0.001f);
        }

        @Test
        void reversed_pair_reversesFieldOrder_startsWithOne() {
            FloatTuple2 tuple = FloatTuple.of(1.0f, 2.0f);
            FloatTuple2 reversed = tuple.reversed();
            assertEquals(2.0f, reversed._1, 0.001f);
            assertEquals(1.0f, reversed._2, 0.001f);
        }

        @Test
        void reversed_triple_reversesFieldOrder_startsWithOne() {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            FloatTuple3 reversed = tuple.reversed();
            assertEquals(3.0f, reversed._1, 0.001f);
            assertEquals(2.0f, reversed._2, 0.001f);
            assertEquals(1.0f, reversed._3, 0.001f);
        }

        @Test
        void reversed_nineComponents_reversesFieldOrder() {
            FloatTuple9 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f);
            FloatTuple9 reversed = tuple.reversed();
            assertEquals(9.0f, reversed._1, 0.001f);
            assertEquals(1.0f, reversed._9, 0.001f);
        }

        @Test
        void reversed_fourComponents_swapsOuterFields() {
            FloatTuple4 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f);
            FloatTuple4 reversed = tuple.reversed();
            assertEquals(4.0f, reversed._1, 0.0001f);
            assertEquals(3.0f, reversed._2, 0.0001f);
            assertEquals(2.0f, reversed._3, 0.0001f);
            assertEquals(1.0f, reversed._4, 0.0001f);
        }
    }

    @Nested
    class ContainsTests {

        @ParameterizedTest(name = "arity {0}: contains checks every component")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void contains_checksEveryComponentAndRejectsMissingValue(int arity) {
            float[] values = new float[arity];
            for (int i = 0; i < arity; i++) {
                values[i] = i + 1;
            }
            FloatTuple<?> tuple = FloatTuple.from(values);
            for (float value : values) {
                assertTrue(tuple.contains(value), "missing component " + value);
            }
            assertFalse(tuple.contains(100));
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("containsCases")
        void contains_inputCases_matchExpectedMembership(String scenario, FloatTuple<?> tuple, float[] present, float[] absent) {
            for (float value : present) {
                assertTrue(tuple.contains(value), scenario + ": expected to contain " + value);
            }
            for (float value : absent) {
                assertFalse(tuple.contains(value), scenario + ": expected to exclude " + value);
            }
        }

        @ParameterizedTest(name = "arity {0}: special values at every position")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void contains_specialValues_matchesNaNAndDistinguishesSignedZero(int arity) {
            float[] specialValues = { Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY, 0.0F, -0.0F };
            for (float special : specialValues) {
                for (int position = 0; position < arity; position++) {
                    float[] values = new float[arity];
                    java.util.Arrays.fill(values, 42.0F);
                    values[position] = special;
                    FloatTuple<?> tuple = FloatTuple.from(values);
                    String scenario = "component " + position + ": " + special;
                    assertTrue(tuple.contains(special), scenario);
                    if (Float.isNaN(special)) {
                        assertTrue(tuple.contains(Float.intBitsToFloat(0x7fc00001)), scenario + ": alternate NaN payload");
                    } else if (special == 0.0F) {
                        assertFalse(tuple.contains(-special), scenario + ": opposite signed zero");
                    }
                }
            }
        }

        private static java.util.stream.Stream<Arguments> containsCases() {
            return java.util.stream.Stream.of(Arguments.of("from(new float[0])", FloatTuple.from(new float[0]), new float[] {}, new float[] { 1.0F, 1.5F }),
                    Arguments.of("of(1.0F)", FloatTuple.of(1.0F), new float[] { 1.0F }, new float[] { 99.0F }),
                    Arguments.of("of(1.5F)", FloatTuple.of(1.5F), new float[] { 1.5F }, new float[] { 2.5F }),
                    Arguments.of("of(42.0F)", FloatTuple.of(42.0F), new float[] { 42.0F }, new float[] { 41.0F }),
                    Arguments.of("of(5.0F)", FloatTuple.of(5.0F), new float[] { 5.0F }, new float[] { 10.0F }),
                    Arguments.of("of(5.5F)", FloatTuple.of(5.5F), new float[] { 5.5F }, new float[] { 3.3F }),
                    Arguments.of("of(1.0F, 2.0F)", FloatTuple.of(1.0F, 2.0F), new float[] { 1.0F, 2.0F }, new float[] { 3.0F }),
                    Arguments.of("of(Float.NaN, 1.0F)", FloatTuple.of(Float.NaN, 1.0F), new float[] { Float.NaN }, new float[] {}),
                    Arguments.of("of(1.0F, 2.0F, 3.0F)", FloatTuple.of(1.0F, 2.0F, 3.0F), new float[] { 1.0F, 2.0F, 3.0F }, new float[] { 5.0F, 4.0F, 99.0F }),
                    Arguments.of("of(1.5F, 2.5F, 3.5F)", FloatTuple.of(1.5F, 2.5F, 3.5F), new float[] { 1.5F, 2.5F, 3.5F }, new float[] { 4.5F }),
                    Arguments.of("of(1.0F, 2.0F, 3.0F, 4.0F)", FloatTuple.of(1.0F, 2.0F, 3.0F, 4.0F), new float[] { 1.0F }, new float[] {}),
                    Arguments.of("of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F)", FloatTuple.of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F), new float[] { 1.0F }, new float[] {}),
                    Arguments.of("of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F)", FloatTuple.of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F), new float[] { 1.0F },
                            new float[] {}),
                    Arguments.of("of(1.5F, 2.5F, 3.5F, 4.5F, 5.5F, 6.5F)", FloatTuple.of(1.5F, 2.5F, 3.5F, 4.5F, 5.5F, 6.5F), new float[] { 6.5F },
                            new float[] { 10.5F }),
                    Arguments.of("of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F, 7.0F)", FloatTuple.of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F, 7.0F), new float[] { 1.0F },
                            new float[] {}),
                    Arguments.of("of(1.5F, 2.5F, 3.5F, 4.5F, 5.5F, 6.5F, 7.5F)", FloatTuple.of(1.5F, 2.5F, 3.5F, 4.5F, 5.5F, 6.5F, 7.5F), new float[] { 7.5F },
                            new float[] { 8.5F }),
                    Arguments.of("of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F, 7.0F, 8.0F)", FloatTuple.of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F, 7.0F, 8.0F),
                            new float[] { 1.0F }, new float[] {}),
                    Arguments.of("of(1.5F, 2.5F, 3.5F, 4.5F, 5.5F, 6.5F, 7.5F, 8.5F)", FloatTuple.of(1.5F, 2.5F, 3.5F, 4.5F, 5.5F, 6.5F, 7.5F, 8.5F),
                            new float[] { 8.5F }, new float[] { 10.5F }),
                    Arguments.of("of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F, 7.0F, 8.0F, 9.0F)",
                            FloatTuple.of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F, 7.0F, 8.0F, 9.0F), new float[] { 1.0F, 5.0F }, new float[] { 10.0F }),
                    Arguments.of("of(1.5F, 2.5F, 3.5F, 4.5F, 5.5F, 6.5F, 7.5F, 8.5F, 9.5F)",
                            FloatTuple.of(1.5F, 2.5F, 3.5F, 4.5F, 5.5F, 6.5F, 7.5F, 8.5F, 9.5F), new float[] { 9.5F }, new float[] { 10.5F }));
        }

        @Test
        void contains_matchesNaNAndDistinguishesSignedZero() {
            // ---- contains() must treat NaN as equal to NaN across all arities. ----
            assertTrue(FloatTuple.of(Float.NaN).contains(Float.NaN));
            assertTrue(FloatTuple.of(1f, Float.NaN).contains(Float.NaN));
            assertTrue(FloatTuple.of(1f, 2f, Float.NaN).contains(Float.NaN));
            assertTrue(FloatTuple.of(1f, 2f, 3f, Float.NaN).contains(Float.NaN));
            assertTrue(FloatTuple.of(1f, 2f, 3f, 4f, Float.NaN).contains(Float.NaN));
            assertTrue(FloatTuple.of(1f, 2f, 3f, 4f, 5f, Float.NaN).contains(Float.NaN));
            assertTrue(FloatTuple.of(1f, 2f, 3f, 4f, 5f, 6f, Float.NaN).contains(Float.NaN));
            assertTrue(FloatTuple.of(1f, 2f, 3f, 4f, 5f, 6f, 7f, Float.NaN).contains(Float.NaN));
            assertTrue(FloatTuple.of(1f, 2f, 3f, 4f, 5f, 6f, 7f, 8f, Float.NaN).contains(Float.NaN));

            // ---- contains() must NOT treat +0.0f and -0.0f as equal. ----
            assertFalse(FloatTuple.of(0.0f).contains(-0.0f));
            assertFalse(FloatTuple.of(-0.0f).contains(0.0f));
            assertFalse(FloatTuple.of(1f, 0.0f).contains(-0.0f));
            assertFalse(FloatTuple.of(1f, 2f, 0.0f).contains(-0.0f));
            assertFalse(FloatTuple.of(1f, 2f, 3f, 0.0f).contains(-0.0f));
            assertFalse(FloatTuple.of(1f, 2f, 3f, 4f, 0.0f).contains(-0.0f));
            // Same value matches with sign preserved.
            assertTrue(FloatTuple.of(0.0f).contains(0.0f));
            assertTrue(FloatTuple.of(-0.0f).contains(-0.0f));

            // ---- equals() must treat NaN as equal to NaN. ----
            assertEquals(FloatTuple.of(Float.NaN), FloatTuple.of(Float.NaN));
            assertEquals(FloatTuple.of(1f, Float.NaN), FloatTuple.of(1f, Float.NaN));
            assertEquals(FloatTuple.of(1f, 2f, Float.NaN), FloatTuple.of(1f, 2f, Float.NaN));
            assertEquals(FloatTuple.of(1f, 2f, 3f, Float.NaN), FloatTuple.of(1f, 2f, 3f, Float.NaN));
            assertEquals(FloatTuple.of(1f, 2f, 3f, 4f, 5f, 6f, 7f, 8f, Float.NaN), FloatTuple.of(1f, 2f, 3f, 4f, 5f, 6f, 7f, 8f, Float.NaN));

            // ---- equals() must NOT treat +0.0f and -0.0f as equal. ----
            assertNotEquals(FloatTuple.of(0.0f), FloatTuple.of(-0.0f));
            assertNotEquals(FloatTuple.of(0.0f, 1f), FloatTuple.of(-0.0f, 1f));
            assertNotEquals(FloatTuple.of(1f, 0.0f, 2f), FloatTuple.of(1f, -0.0f, 2f));
            assertNotEquals(FloatTuple.of(1f, 2f, 0.0f, 3f), FloatTuple.of(1f, 2f, -0.0f, 3f));
            assertNotEquals(FloatTuple.of(1f, 2f, 3f, 0.0f, 4f), FloatTuple.of(1f, 2f, 3f, -0.0f, 4f));
        }

        @Test
        void containsHandlesNaNPayloadsAndSignedZeroAtEveryNonEmptyArity() {
            float nonCanonicalNaN1 = Float.intBitsToFloat(0x7fc00001);
            float nonCanonicalNaN2 = Float.intBitsToFloat(0x7fc00002);

            for (int arity = 1; arity <= 9; arity++) {
                for (int pos = 0; pos < arity; pos++) {
                    float[] arrWithNonCanonNaN = new float[arity];
                    java.util.Arrays.fill(arrWithNonCanonNaN, 1.0f);
                    arrWithNonCanonNaN[pos] = nonCanonicalNaN1;
                    FloatTuple<?> nanTuple = FloatTuple.from(arrWithNonCanonNaN);
                    assertTrue(nanTuple.contains(Float.NaN), "canonical NaN arity=" + arity + " pos=" + pos);
                    assertTrue(nanTuple.contains(nonCanonicalNaN1), "same payload NaN arity=" + arity + " pos=" + pos);
                    assertTrue(nanTuple.contains(nonCanonicalNaN2), "other payload NaN arity=" + arity + " pos=" + pos);
                    assertFalse(nanTuple.contains(2.0f));

                    float[] arrNegZero = new float[arity];
                    java.util.Arrays.fill(arrNegZero, 5.0f);
                    arrNegZero[pos] = -0.0f;
                    FloatTuple<?> negZeroTuple = FloatTuple.from(arrNegZero);
                    assertTrue(negZeroTuple.contains(-0.0f), "-0.0f arity=" + arity + " pos=" + pos);
                    assertFalse(negZeroTuple.contains(0.0f), "+0.0f mismatch arity=" + arity + " pos=" + pos);
                    assertFalse(negZeroTuple.contains(Float.NaN));
                    assertFalse(negZeroTuple.contains(nonCanonicalNaN1));

                    float[] arrPosZero = new float[arity];
                    java.util.Arrays.fill(arrPosZero, 5.0f);
                    arrPosZero[pos] = 0.0f;
                    FloatTuple<?> posZeroTuple = FloatTuple.from(arrPosZero);
                    assertTrue(posZeroTuple.contains(0.0f), "+0.0f arity=" + arity + " pos=" + pos);
                    assertFalse(posZeroTuple.contains(-0.0f), "-0.0f mismatch arity=" + arity + " pos=" + pos);
                }
            }
        }
    }

    @Nested
    class ToArrayTests {

        @Test
        void toArray_independence() {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            float[] array1 = tuple.toArray();
            float[] array2 = tuple.toArray();
            assertNotSame(array1, array2);
            assertArrayEquals(array1, array2);
        }

        @Test
        void toArray_modification() {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            float[] array = tuple.toArray();
            array[0] = 99.0f;
            assertEquals(1.0f, tuple._1, 0.0001f);
        }

        @Test
        void toArray_preservesElements() {
            FloatTuple.FloatTuple3 tuple = FloatTuple.of(1.5f, 2.5f, 3.5f);
            float[] array = tuple.toArray();
            assertEquals(3, array.length);
            assertEquals(1.5f, array[0], DELTA);
            assertEquals(2.5f, array[1], DELTA);
            assertEquals(3.5f, array[2], DELTA);

            // Ensure it's a copy
            array[0] = 10.5f;
            assertEquals(1.5f, tuple._1, DELTA);
        }

        @Test
        void toArray_triple_preservesLengthAndOrder() {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            float[] array = tuple.toArray();
            assertEquals(3, array.length);
            assertEquals(1.0f, array[0], 0.0001f);
            assertEquals(2.0f, array[1], 0.0001f);
            assertEquals(3.0f, array[2], 0.0001f);
        }

        @Test
        void toArray_triple_exportsExpectedArray_startsWithOne() {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            float[] array = tuple.toArray();
            assertArrayEquals(new float[] { 1.0f, 2.0f, 3.0f }, array);
        }

        @Test
        void toArrayImmutable() {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            float[] array1 = tuple.toArray();
            float[] array2 = tuple.toArray();
            array1[0] = 999.0f;
            assertEquals(1.0f, array2[0], 0.001f);
        }

        @Test
        void toArrayModificationDoesNotAffectTuple() {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            float[] array = tuple.toArray();
            array[0] = 999.0f;
            assertEquals(1.0f, tuple._1, 0.001f);
        }

        @Test
        void toArray_concreteEmptyTuple_returnsEmptyArray() {
            var tuple = assertInstanceOf(FloatTuple0.class, FloatTuple.from(new float[0]));
            float[] array = tuple.toArray();
            assertEquals(0, array.length);
        }

        @Test
        void toArray_singleton_exportsExpectedArray_startsWithOne() {
            FloatTuple1 tuple = FloatTuple.of(1.0f);
            float[] array = tuple.toArray();
            assertArrayEquals(new float[] { 1.0f }, array, 0.001f);
        }

        @Test
        void toArray_singleton_exportsExpectedArray() {
            FloatTuple1 tuple = FloatTuple.of(42.0f);
            float[] array = tuple.toArray();
            assertArrayEquals(new float[] { 42.0f }, array, 0.001f);
        }

        @Test
        void toArray_triple_exportsExpectedArray() {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            float[] array = tuple.toArray();
            assertArrayEquals(new float[] { 1.0f, 2.0f, 3.0f }, array, 0.001f);
        }

        @Test
        void toArray_nineComponents_preservesLengthAndOrder() {
            FloatTuple9 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f);
            float[] array = tuple.toArray();
            assertEquals(9, array.length);
            assertEquals(1.0f, array[0], 0.001f);
            assertEquals(9.0f, array[8], 0.001f);
        }
    }

    @Nested
    class ToListTests {

        @Test
        void toList_preservesElements() {
            FloatTuple.FloatTuple3 tuple = FloatTuple.of(1.5f, 2.5f, 3.5f);
            FloatList list = tuple.toList();
            assertEquals(3, list.size());
            assertEquals(1.5f, list.get(0), DELTA);
            assertEquals(2.5f, list.get(1), DELTA);
            assertEquals(3.5f, list.get(2), DELTA);
        }

        @Test
        void toList_triple_preservesFirstComponent() {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            FloatList list = tuple.toList();
            assertEquals(3, list.size());
            assertEquals(1.0f, list.get(0), 0.0001f);
        }

        @Test
        void toList_singleton_preservesSizeAndOrder_fractionalInput() {
            FloatTuple1 tuple = FloatTuple.of(5.5f);
            FloatList list = tuple.toList();
            assertNotNull(list);
            assertEquals(1, list.size());
            assertEquals(5.5f, list.get(0));
        }

        @Test
        void toList_triple_preservesSizeAndOrder_endpoints() {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            FloatList list = tuple.toList();
            assertNotNull(list);
            assertEquals(3, list.size());
            assertEquals(1.0f, list.get(0));
            assertEquals(3.0f, list.get(2));
        }

        @Test
        void toList_concreteEmptyTuple_returnsEmptyList() {
            var tuple = assertInstanceOf(FloatTuple0.class, FloatTuple.from(new float[0]));
            FloatList list = tuple.toList();
            assertEquals(0, list.size());
        }

        @Test
        void toList_singleton_preservesSizeAndOrder_startsWithOne() {
            FloatTuple1 tuple = FloatTuple.of(1.0f);
            FloatList list = tuple.toList();
            assertEquals(1, list.size());
            assertEquals(1.0f, list.get(0), 0.001f);
        }

        @Test
        void toList_singleton_preservesSizeAndOrder() {
            FloatTuple1 tuple = FloatTuple.of(42.0f);
            FloatList list = tuple.toList();
            assertEquals(1, list.size());
            assertEquals(42.0f, list.get(0), 0.001f);
        }

        @Test
        void toList_triple_preservesSizeAndOrder_startsWithOne() {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            FloatList list = tuple.toList();
            assertEquals(3, list.size());
            assertEquals(1.0f, list.get(0), 0.001f);
            assertEquals(2.0f, list.get(1), 0.001f);
            assertEquals(3.0f, list.get(2), 0.001f);
        }

        @Test
        void toList_triple_preservesSizeAndOrder() {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            FloatList list = tuple.toList();
            assertEquals(3, list.size());
            assertEquals(1.0f, list.get(0), 0.001f);
            assertEquals(3.0f, list.get(2), 0.001f);
        }

        @Test
        void toList_aritiesFourToNine_preservesSizeAndOrder() {
            FloatTuple4 tuple4 = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f);
            FloatList list4 = tuple4.toList();
            assertEquals(4, list4.size());
            assertEquals(4.0f, list4.get(3), 0.001f);

            FloatTuple9 tuple9 = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f);
            FloatList list9 = tuple9.toList();
            assertEquals(9, list9.size());
            assertEquals(9.0f, list9.get(8), 0.001f);
        }
    }

    @Nested
    class ForEachTests {

        @ParameterizedTest(name = "one callback per component at arity {0}")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void forEach_callsConsumerOncePerComponent(int arity) {
            FloatTuple<?> tuple = createWithOf(sampleValues(arity));
            List<Integer> count = new ArrayList<>();
            tuple.forEach(v -> count.add(1));
            assertEquals(arity, count.size());
        }

        @ParameterizedTest(name = "collects {0}")
        @MethodSource("collectsInputs")
        void forEach_collectsEveryComponent(float[] input) {
            FloatTuple<?> tuple = createWithOf(input);
            List<Float> values = new ArrayList<>();
            tuple.forEach(values::add);
            assertEquals(input.length, values.size());
        }

        private static java.util.stream.Stream<float[]> collectsInputs() {
            return java.util.stream.Stream.of(new float[] { 1.0f, 2.0f, 3.0f }, new float[] { 1.0f, 2.0f, 3.0f, 4.0f, 5.0f });
        }

        @Test
        void forEach_pair_collectsComponentsInOrder() throws Exception {
            FloatTuple2 tuple = FloatTuple.of(1.0f, 2.0f);
            List<Float> values = new ArrayList<>();
            tuple.forEach(values::add);
            assertEquals(2, values.size());
            assertEquals(1.0f, values.get(0), 0.0001f);
            assertEquals(2.0f, values.get(1), 0.0001f);
        }

        @Test
        void forEach_singleton_collectsComponentsInOrder_fractionalInput() {
            FloatTuple1 tuple = FloatTuple.of(5.5f);
            List<Float> collected = new ArrayList<>();
            tuple.forEach(collected::add);
            assertEquals(1, collected.size());
            assertEquals(5.5f, collected.get(0));
        }

        @Test
        void forEach_triple_collectsComponentsInOrder_methodReference() {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            List<Float> collected = new ArrayList<>();
            tuple.forEach(collected::add);
            assertEquals(3, collected.size());
            assertEquals(1.0f, collected.get(0));
            assertEquals(3.0f, collected.get(2));
        }

        @Test
        void forEach_visitsElements() {
            FloatTuple.FloatTuple3 tuple = FloatTuple.of(1.5f, 2.5f, 3.0f);
            float[] sum = { 0.0f };
            tuple.forEach(f -> sum[0] += f);
            assertEquals(7.0f, sum[0], DELTA);

            // Test Tuple2 forEach
            FloatTuple.FloatTuple2 tuple2 = FloatTuple.of(1.5f, 2.5f);
            int[] count = { 0 };
            tuple2.forEach(f -> count[0]++);
            assertEquals(2, count[0]);
        }

        @Test
        void forEach_concreteEmptyTuple_skipsConsumer() {
            var tuple = assertInstanceOf(FloatTuple0.class, FloatTuple.from(new float[0]));
            List<Float> result = new ArrayList<>();
            tuple.forEach(i -> result.add(i));
            assertEquals(0, result.size());
        }

        @Test
        void forEach_concreteEmptyTuple_skipsConsumer_methodReference() {
            var tuple = assertInstanceOf(FloatTuple0.class, FloatTuple.from(new float[0]));
            final List<Float> collected = new ArrayList<>();
            tuple.forEach(collected::add);
            assertEquals(0, collected.size());
        }

        @Test
        void forEach_singleton_visitsComponentsInOrder() {
            FloatTuple1 tuple = FloatTuple.of(1.0f);
            List<Float> result = new ArrayList<>();
            tuple.forEach(i -> result.add(i));
            assertEquals(1, result.size());
            assertEquals(Float.valueOf(1.0f), result.get(0));
        }

        @Test
        void forEach_singleton_collectsComponentsInOrder() {
            FloatTuple1 tuple = FloatTuple.of(42.0f);
            final List<Float> collected = new ArrayList<>();
            tuple.forEach(collected::add);
            assertEquals(1, collected.size());
            assertEquals(42.0f, collected.get(0), 0.001f);
        }

        @Test
        void forEach_pair_collectsComponentsInOrder_methodReference() {
            FloatTuple2 tuple = FloatTuple.of(10.0f, 20.0f);
            final List<Float> collected = new ArrayList<>();
            tuple.forEach(collected::add);
            assertEquals(2, collected.size());
            assertEquals(10.0f, collected.get(0), 0.001f);
            assertEquals(20.0f, collected.get(1), 0.001f);
        }

        @Test
        void forEach_pair_visitsComponentsInOrder() {
            FloatTuple2 tuple = FloatTuple.of(10.0f, 20.0f);
            List<Float> result = new ArrayList<>();
            tuple.forEach(i -> result.add(i));
            assertEquals(2, result.size());
            assertEquals(Float.valueOf(10.0f), result.get(0));
            assertEquals(Float.valueOf(20.0f), result.get(1));
        }

        @Test
        void forEach_triple_visitsComponentsInOrder() {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            List<Float> result = new ArrayList<>();
            tuple.forEach(i -> result.add(i));
            assertEquals(3, result.size());
            assertEquals(Float.valueOf(1.0f), result.get(0));
            assertEquals(Float.valueOf(2.0f), result.get(1));
            assertEquals(Float.valueOf(3.0f), result.get(2));
        }

        @Test
        void forEach_triple_collectsComponentsInOrder() {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            final List<Float> collected = new ArrayList<>();
            tuple.forEach(collected::add);
            assertEquals(3, collected.size());
            assertEquals(1.0f, collected.get(0), 0.001f);
            assertEquals(2.0f, collected.get(1), 0.001f);
            assertEquals(3.0f, collected.get(2), 0.001f);
        }

        @Test
        void forEach_triple_visitsComponentsInOrder_boxedComponents() {
            FloatTuple3 tuple = FloatTuple.of(10.0f, 20.0f, 30.0f);
            List<Float> result = new ArrayList<>();
            tuple.forEach(i -> result.add(i));
            assertEquals(3, result.size());
            assertEquals(Float.valueOf(30.0f), result.get(2));
        }

        @Test
        void forEach_fourComponents_visitsComponentsInOrder() {
            FloatTuple4 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f);
            List<Float> result = new ArrayList<>();
            tuple.forEach(i -> result.add(i));
            assertEquals(4, result.size());
            assertEquals(Float.valueOf(4.0f), result.get(3));
        }
    }

    @Nested
    class StreamTests {

        @Test
        void stream_triple_sumsComponents_startsWithOne() {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            double sum = tuple.stream().sum();
            assertEquals(6.0, sum);
        }

        @Test
        void stream_fiveComponents_countsComponents() {
            FloatTuple5 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f);
            long count = tuple.stream().count();
            assertEquals(5, count);
        }

        @Test
        void stream_visitsElements() {
            FloatTuple.FloatTuple3 tuple = FloatTuple.of(1.5f, 2.5f, 3.5f);
            float[] array = tuple.stream().toArray();
            assertEquals(3, array.length);
            assertEquals(1.5f, array[0], DELTA);
            assertEquals(2.5f, array[1], DELTA);
            assertEquals(3.5f, array[2], DELTA);

            long count = tuple.stream().filter(f -> f > 2.0f).count();
            assertEquals(2, count);
        }

        @Test
        void stream_triple_sumsComponents_inlineStream() {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            double sum = tuple.stream().sum();
            assertEquals(6.0, sum, 0.0001);
        }

        @Test
        void stream_concreteEmptyTuple_countsComponents() {
            var tuple = assertInstanceOf(FloatTuple0.class, FloatTuple.from(new float[0]));
            FloatStream stream = tuple.stream();
            assertEquals(0, stream.count());
        }

        @Test
        void stream_singleton_sumsComponents() {
            FloatTuple1 tuple = FloatTuple.of(1.0f);
            FloatStream stream = tuple.stream();
            assertEquals(1.0f, stream.sum(), 0.001f);
        }

        @Test
        void stream_singleton_countsComponents() {
            FloatTuple1 tuple = FloatTuple.of(42.0f);
            FloatStream stream = tuple.stream();
            assertEquals(1, stream.count());
        }

        @Test
        void stream_triple_sumsComponents_typedStream() {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            FloatStream stream = tuple.stream();
            assertEquals(6.0f, stream.sum(), 0.001f);
        }

        @Test
        void stream_triple_sumsComponents() {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            float sum = (float) tuple.stream().sum();
            assertEquals(6.0f, sum, 0.001f);
        }

        @Test
        void stream_aritiesFourToNine_sumsComponents() {
            FloatTuple4 tuple4 = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f);
            assertEquals(10.0f, tuple4.stream().sum(), 0.001f);

            FloatTuple9 tuple9 = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f);
            assertEquals(45.0f, tuple9.stream().sum(), 0.001f);
        }

        @Test
        void stream_fiveComponents_visitsComponents() {
            FloatTuple5 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f);
            float max = tuple.stream().max().getAsFloat();
            assertEquals(5.0f, max, 0.001f);
        }

        @Test
        void toArray_mutationsDoNotAffectStreamsAcrossAllArities() {
            for (int arity = 1; arity <= 9; arity++) {
                float[] input = new float[arity];
                for (int i = 0; i < arity; i++) {
                    input[i] = i * 1.5f - 3.0f;
                }

                FloatTuple<?> tuple = FloatTuple.from(input);
                final var stream = tuple.stream();
                float[] first = tuple.toArray();
                first[0] = Float.NaN;
                assertArrayEquals(input, stream.toArray(), "arity=" + arity);
                assertArrayEquals(input, tuple.toArray(), "arity=" + arity);
            }
        }
    }

    @Nested
    class AcceptTests {

        @Test
        void accept_invokesAction() throws Exception {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            List<FloatTuple3> results = new ArrayList<>();
            tuple.accept(results::add);
            assertEquals(1, results.size());
            assertEquals(tuple, results.get(0));
        }

        @Test
        void accept_triple_passesTupleToConsumer() {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            List<Float> result = new ArrayList<>();
            tuple.accept(t -> {
                result.add(t._1);
                result.add(t._2);
                result.add(t._3);
            });
            assertEquals(3, result.size());
            assertEquals(1.0f, result.get(0), 0.001f);
            assertEquals(2.0f, result.get(1), 0.001f);
            assertEquals(3.0f, result.get(2), 0.001f);
        }

        @Test
        void accept_pair_writesSumToArray() throws Exception {
            FloatTuple2 tuple = FloatTuple.of(3.0f, 4.0f);
            final float[] result = new float[1];
            tuple.accept((a, b) -> result[0] = a + b);
            assertEquals(7.0f, result[0], 0.0001f);
        }

        @Test
        void accept_pair_invokesConsumerOnce() {
            FloatTuple.FloatTuple2 tuple = FloatTuple.of(1.0f, 2.0f);
            List<Integer> count = new ArrayList<>();
            tuple.accept((a, b) -> count.add(1));
            assertEquals(1, count.size());
        }

        @Test
        void accept_triple_writesSumToArray() throws Exception {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            final float[] result = new float[1];
            tuple.accept((a, b, c) -> result[0] = a + b + c);
            assertEquals(6.0f, result[0], 0.0001f);
        }

        @Test
        void accept_triple_invokesConsumerOnce() {
            FloatTuple.FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            List<Integer> count = new ArrayList<>();
            tuple.accept((a, b, c) -> count.add(1));
            assertEquals(1, count.size());
        }

        @Test
        void accept_pair_passesComponentsInOrder_startsWithThree() throws Exception {
            FloatTuple2 tuple = FloatTuple.of(3.0f, 4.0f);
            List<Float> results = new ArrayList<>();
            tuple.accept((a, b) -> {
                results.add(a);
                results.add(b);
            });
            assertEquals(2, results.size());
            assertEquals(3.0f, results.get(0));
            assertEquals(4.0f, results.get(1));
        }

        @Test
        void accept_pair_passesComponentsInOrder_boxedComponents() {
            FloatTuple2 tuple = FloatTuple.of(3.0f, 4.0f);
            List<Float> result = new ArrayList<>();
            tuple.accept((a, b) -> {
                result.add(a);
                result.add(b);
            });
            assertEquals(2, result.size());
            assertEquals(Float.valueOf(3.0f), result.get(0));
            assertEquals(Float.valueOf(4.0f), result.get(1));
        }

        @Test
        void accept_pair_passesComponentsInOrder() {
            FloatTuple2 tuple = FloatTuple.of(3.0f, 4.0f);
            final List<Float> values = new ArrayList<>();
            tuple.accept((a, b) -> {
                values.add(a);
                values.add(b);
            });
            assertEquals(2, values.size());
            assertEquals(3.0f, values.get(0), 0.001f);
            assertEquals(4.0f, values.get(1), 0.001f);
        }

        @Test
        void accept_triple_passesComponentsInOrder_startsWithOne() throws Exception {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            List<Float> results = new ArrayList<>();
            tuple.accept((a, b, c) -> {
                results.add(a);
                results.add(b);
                results.add(c);
            });
            assertEquals(3, results.size());
            assertEquals(1.0f, results.get(0));
            assertEquals(3.0f, results.get(2));
        }

        @Test
        void accept_triple_passesComponentsInOrder_boxedComponents() {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            List<Float> result = new ArrayList<>();
            tuple.accept((a, b, c) -> {
                result.add(a);
                result.add(b);
                result.add(c);
            });
            assertEquals(3, result.size());
            assertEquals(Float.valueOf(1.0f), result.get(0));
            assertEquals(Float.valueOf(2.0f), result.get(1));
            assertEquals(Float.valueOf(3.0f), result.get(2));
        }

        @Test
        void accept_triple_passesComponentsInOrder() {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            final List<Float> values = new ArrayList<>();
            tuple.accept((a, b, c) -> {
                values.add(a);
                values.add(b);
                values.add(c);
            });
            assertEquals(3, values.size());
            assertEquals(1.0f, values.get(0), 0.001f);
            assertEquals(2.0f, values.get(1), 0.001f);
            assertEquals(3.0f, values.get(2), 0.001f);
        }
    }

    @Nested
    class MapTests {

        @Test
        void map_pair_computesProduct() throws Exception {
            FloatTuple2 tuple = FloatTuple.of(3.0f, 4.0f);
            Float result = tuple.map((a, b) -> a * b);
            assertEquals(12.0f, result, 0.0001f);
        }

        @Test
        void map_pair_returnsConstantFromMapper() {
            FloatTuple.FloatTuple2 tuple = FloatTuple.of(1.0f, 2.0f);
            String result = tuple.map((a, b) -> "test");
            assertNotNull(result);
        }

        @Test
        void map_triple_computesProduct() throws Exception {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            Float result = tuple.map((a, b, c) -> a * b * c);
            assertEquals(6.0f, result, 0.0001f);
        }

        @Test
        void map_triple_returnsConstantFromMapper() {
            FloatTuple.FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            String result = tuple.map((a, b, c) -> "test");
            assertNotNull(result);
        }

        @Test
        void map_returnsMappedValue() throws Exception {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            String result = tuple.map(t -> "Sum: " + (t._1 + t._2 + t._3));
            assertEquals("Sum: 6.0", result);
        }

        @Test
        void map_triple_sumsFieldsUsingTupleMapper() {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            float result = tuple.map(t -> t._1 + t._2 + t._3);
            assertEquals(6.0f, result, 0.001f);
        }

        @Test
        void map_pair_computesProduct_floatResult() throws Exception {
            FloatTuple2 tuple = FloatTuple.of(3.0f, 4.0f);
            float product = tuple.map((a, b) -> a * b);
            assertEquals(12.0f, product);
        }

        @Test
        void map_pair_computesProduct_startsWithThree() {
            FloatTuple2 tuple = FloatTuple.of(3.0f, 4.0f);
            float result = tuple.map((a, b) -> a * b);
            assertEquals(12.0f, result, 0.001f);
        }

        @Test
        void map_triple_computesProduct_floatResult() throws Exception {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            float product = tuple.map((a, b, c) -> a * b * c);
            assertEquals(6.0f, product);
        }

        @Test
        void map_triple_computesProduct_startsWithOne() {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            float result = tuple.map((a, b, c) -> a * b * c);
            assertEquals(6.0f, result, 0.001f);
        }
    }

    @Nested
    class FilterTests {

        @Test
        void filter_pair_keepsOnlyMatchingValues() {
            FloatTuple.FloatTuple2 tuple = FloatTuple.of(1.0f, 2.0f);
            assertTrue(tuple.filter((a, b) -> true).isPresent());
            assertFalse(tuple.filter((a, b) -> false).isPresent());
        }

        @Test
        void filter_pair_nonMatchReturnsEmpty() throws Exception {
            FloatTuple2 tuple = FloatTuple.of(1.0f, 1.0f);
            Optional<FloatTuple2> result = tuple.filter((a, b) -> a + b > 5);
            assertFalse(result.isPresent());
        }

        @Test
        void filter_pair_matchReturnsPresentValue() throws Exception {
            FloatTuple2 tuple = FloatTuple.of(3.0f, 4.0f);
            Optional<FloatTuple2> result = tuple.filter((a, b) -> a + b > 5);
            assertTrue(result.isPresent());
            assertEquals(tuple, result.get());
        }

        @Test
        void filter_triple_sumAboveFive_returnsPresentValue() throws Exception {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            Optional<FloatTuple3> result = tuple.filter((a, b, c) -> a + b + c > 5);
            assertTrue(result.isPresent());
        }

        @Test
        void filter_triple_keepsOnlyMatchingValues() {
            FloatTuple.FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            assertTrue(tuple.filter((a, b, c) -> true).isPresent());
            assertFalse(tuple.filter((a, b, c) -> false).isPresent());
        }

        @Test
        void filter_appliesPredicate() throws Exception {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            Optional<FloatTuple3> result = tuple.filter(t -> t._1 > 0);
            assertTrue(result.isPresent());

            Optional<FloatTuple3> result2 = tuple.filter(t -> t._1 < 0);
            assertFalse(result2.isPresent());
        }

        @Test
        void filter_triple_matchReturnsPresentValue() {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            var result = tuple.filter(t -> t._1 == 1.0f);
            assertTrue(result.isPresent());
            assertEquals(tuple, result.get());
        }

        @Test
        void filter_triple_nonMatchReturnsEmpty() {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            var result = tuple.filter(t -> t._1 == 99.0f);
            assertFalse(result.isPresent());
        }

        @Test
        void filter_pair_comparesSumAgainstThreshold() throws Exception {
            FloatTuple2 tuple = FloatTuple.of(3.0f, 4.0f);
            Optional<FloatTuple2> result = tuple.filter((a, b) -> a + b > 5);
            assertTrue(result.isPresent());

            Optional<FloatTuple2> result2 = tuple.filter((a, b) -> a + b < 5);
            assertFalse(result2.isPresent());
        }

        @Test
        void filter_pair_keepsOnlyMatchingValues_sumAboveFive() {
            FloatTuple2 tuple = FloatTuple.of(3.0f, 4.0f);
            assertTrue(tuple.filter((a, b) -> a + b > 5).isPresent());
            assertFalse(tuple.filter((a, b) -> a + b > 10).isPresent());
        }

        @Test
        void filter_pair_nonMatchReturnsEmpty_sumAboveTen() {
            FloatTuple2 tuple = FloatTuple.of(3.0f, 4.0f);
            var result = tuple.filter((a, b) -> a + b > 10.0f);
            assertFalse(result.isPresent());
        }

        @Test
        void filter_pair_matchReturnsPresentValue_sumAboveFive() {
            FloatTuple2 tuple = FloatTuple.of(3.0f, 4.0f);
            var result = tuple.filter((a, b) -> a + b > 5.0f);
            assertTrue(result.isPresent());
            assertEquals(tuple, result.get());
        }

        @Test
        void filter_triple_comparesSumAgainstThreshold() throws Exception {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            Optional<FloatTuple3> result = tuple.filter((a, b, c) -> a + b + c > 5);
            assertTrue(result.isPresent());

            Optional<FloatTuple3> result2 = tuple.filter((a, b, c) -> a + b + c < 5);
            assertFalse(result2.isPresent());
        }

        @Test
        void filter_triple_keepsOnlyMatchingValues_sumAboveFive() {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            assertTrue(tuple.filter((a, b, c) -> a + b + c > 5).isPresent());
            assertFalse(tuple.filter((a, b, c) -> a + b + c > 10).isPresent());
        }

        @Test
        void filter_triple_nonMatchReturnsEmpty_sumAboveTen() {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            var result = tuple.filter((a, b, c) -> a + b + c > 10.0f);
            assertFalse(result.isPresent());
        }

        @Test
        void filter_triple_matchReturnsPresentValue_sumAboveFive() {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            var result = tuple.filter((a, b, c) -> a + b + c > 5.0f);
            assertTrue(result.isPresent());
            assertEquals(tuple, result.get());
        }
    }

    @Nested
    class HashCodeTests {

        @ParameterizedTest(name = "same values at arity {0}")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void hashCode_equalInputs_produceEqualHashes(int arity) {
            float[] values = sampleValues(arity);
            FloatTuple<?> first = createWithOf(values);
            FloatTuple<?> second = createWithOf(values);

            assertEquals(first.hashCode(), second.hashCode());
        }

        @ParameterizedTest(name = "ordered element hashes at arity {0}")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void hashCode_allNonemptyArities_combinesEachElementOnce(int arity) {
            float[] values = { -0f, Float.intBitsToFloat(0x7fc00001), Float.MIN_VALUE, Float.MAX_VALUE, 0f, 7f, -23f, Float.POSITIVE_INFINITY, -1.5f };
            int expected = 1;

            for (int i = 0; i < arity; i++) {
                expected = 31 * expected + mixFloatHash(values[i]);
            }

            assertEquals(expected, FloatTuple.from(java.util.Arrays.copyOf(values, arity)).hashCode());
        }

        private int mixFloatHash(final float value) {
            int h = Float.hashCode(value);
            h ^= h >>> 16;
            h *= 0x85ebca6b;
            return h ^ (h >>> 13);
        }

        @Test
        void hashCode_singleton_equalValuesHaveEqualHashes() {
            FloatTuple1 tuple1 = FloatTuple.of(5.0f);
            FloatTuple1 tuple2 = FloatTuple.of(5.0f);
            assertEquals(tuple1.hashCode(), tuple2.hashCode());
        }

        @Test
        void floatSemantics_hashCode_naN_and_signedZero() {
            // NaN: equal -> equal hash.
            assertEquals(FloatTuple.of(Float.NaN).hashCode(), FloatTuple.of(Float.NaN).hashCode());
            assertEquals(FloatTuple.of(1f, Float.NaN).hashCode(), FloatTuple.of(1f, Float.NaN).hashCode());
            assertEquals(FloatTuple.of(Float.NaN, 2f, 3f, 4f, 5f, 6f, 7f, 8f, 9f).hashCode(),
                    FloatTuple.of(Float.NaN, 2f, 3f, 4f, 5f, 6f, 7f, 8f, 9f).hashCode());

            // +0.0f vs -0.0f: not equal; bit-pattern hash differs.
            assertNotEquals(FloatTuple.of(0.0f).hashCode(), FloatTuple.of(-0.0f).hashCode());
            assertNotEquals(FloatTuple.of(1f, 0.0f).hashCode(), FloatTuple.of(1f, -0.0f).hashCode());
            assertNotEquals(FloatTuple.of(0.0f, 1f, 2f).hashCode(), FloatTuple.of(-0.0f, 1f, 2f).hashCode());
        }

        @Test
        void hashCode_consistency() {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            int hash1 = tuple.hashCode();
            int hash2 = tuple.hashCode();
            assertEquals(hash1, hash2);
        }

        @Test
        void hashCode_different() {
            FloatTuple3 tuple1 = FloatTuple.of(1.0f, 2.0f, 3.0f);
            FloatTuple3 tuple2 = FloatTuple.of(1.0f, 2.0f, 4.0f);
            assertNotEquals(tuple1.hashCode(), tuple2.hashCode());
        }

        @Test
        void hashCode_matchesValueContract() {
            FloatTuple.FloatTuple3 tuple1 = FloatTuple.of(1.5f, 2.5f, 3.5f);
            FloatTuple.FloatTuple3 tuple2 = FloatTuple.of(1.5f, 2.5f, 3.5f);
            FloatTuple.FloatTuple3 tuple3 = FloatTuple.of(1.5f, 2.5f, 4.6f);

            assertEquals(tuple1.hashCode(), tuple2.hashCode());
            assertNotEquals(tuple1.hashCode(), tuple3.hashCode());

            // Test specific hashcodes (seed 1 with mixed Float.hashCode)
            FloatTuple.FloatTuple1 single = FloatTuple.of(1.5f);
            final int h1 = mixFloatHash(1.5f);
            final int h2 = mixFloatHash(2.5f);
            assertEquals(31 + h1, single.hashCode());

            FloatTuple.FloatTuple2 pair = FloatTuple.of(1.5f, 2.5f);
            assertEquals(31 * (31 + h1) + h2, pair.hashCode());
        }

        @Test
        void hashCode_signChangesAvoidSystematicCollisionsForEvenArities() {
            final FloatTuple.FloatTuple2 positive2 = FloatTuple.of(1.0f, 2.0f);
            final FloatTuple.FloatTuple2 negative2 = FloatTuple.of(-1.0f, -2.0f);
            assertNotEquals(positive2, negative2);
            assertNotEquals(positive2.hashCode(), negative2.hashCode());

            final FloatTuple.FloatTuple4 positive4 = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f);
            final FloatTuple.FloatTuple4 negative4 = FloatTuple.of(-1.0f, -2.0f, -3.0f, -4.0f);
            assertNotEquals(positive4, negative4);
            assertNotEquals(positive4.hashCode(), negative4.hashCode());

            final FloatTuple.FloatTuple6 positive6 = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f);
            final FloatTuple.FloatTuple6 negative6 = FloatTuple.of(-1.0f, -2.0f, -3.0f, -4.0f, -5.0f, -6.0f);
            assertNotEquals(positive6, negative6);
            assertNotEquals(positive6.hashCode(), negative6.hashCode());

            final FloatTuple.FloatTuple8 positive8 = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f);
            final FloatTuple.FloatTuple8 negative8 = FloatTuple.of(-1.0f, -2.0f, -3.0f, -4.0f, -5.0f, -6.0f, -7.0f, -8.0f);
            assertNotEquals(positive8, negative8);
            assertNotEquals(positive8.hashCode(), negative8.hashCode());

            assertNotEquals(FloatTuple.of(0.0f, 0.0f).hashCode(), FloatTuple.of(-0.0f, -0.0f).hashCode());
        }

        @Test
        void hashCode_hashMapBucketDistributionAvoidsClusteringOnCoordinateGrids() {
            // Simulates HashMap's (h ^ (h >>> 16)) & (cap - 1) spreading across 2,048 buckets.
            // A pure (h ^ (h >>> 16)) element mixer would cancel with HashMap spreading and collapse to ~28 buckets.
            final int capacity = 2048;
            final int[] positiveBuckets = new int[capacity];
            final int[] signedBuckets = new int[capacity];

            for (int x = 0; x < 32; x++) {
                for (int y = 0; y < 32; y++) {
                    final int hPos = FloatTuple.of(x, y).hashCode();
                    positiveBuckets[(hPos ^ (hPos >>> 16)) & (capacity - 1)]++;

                    final int hSigned = FloatTuple.of(x - 16, y - 16).hashCode();
                    signedBuckets[(hSigned ^ (hSigned >>> 16)) & (capacity - 1)]++;
                }
            }

            assertGoodBucketDistribution(positiveBuckets, 700, 10);
            assertGoodBucketDistribution(signedBuckets, 700, 10);

            final int[] singleBuckets = new int[capacity];
            for (int x = 0; x < 1024; x++) {
                final int h = FloatTuple.of(x).hashCode();
                singleBuckets[(h ^ (h >>> 16)) & (capacity - 1)]++;
            }
            assertGoodBucketDistribution(singleBuckets, 700, 10);

            final int[] tripleBuckets = new int[capacity];
            for (int x = 0; x < 10; x++) {
                for (int y = 0; y < 10; y++) {
                    for (int z = 0; z < 10; z++) {
                        final int h = FloatTuple.of(x, y, z).hashCode();
                        tripleBuckets[(h ^ (h >>> 16)) & (capacity - 1)]++;
                    }
                }
            }
            assertGoodBucketDistribution(tripleBuckets, 700, 10);
        }

        private void assertGoodBucketDistribution(final int[] buckets, final int minOccupied, final int maxBucketSize) {
            int occupied = 0;
            int largest = 0;
            for (final int count : buckets) {
                if (count > 0) {
                    occupied++;
                    if (count > largest) {
                        largest = count;
                    }
                }
            }
            final int actualOccupied = occupied;
            final int actualLargest = largest;
            assertTrue(actualOccupied >= minOccupied, () -> "Expected >= " + minOccupied + " occupied buckets, got " + actualOccupied);
            assertTrue(actualLargest <= maxBucketSize, () -> "Expected largest bucket <= " + maxBucketSize + ", got " + actualLargest);
        }

        @Test
        void hashCode_concreteEmptyTuple_equalValuesHaveEqualHashes() {
            var tuple1 = assertInstanceOf(FloatTuple0.class, FloatTuple.from(new float[0]));
            var tuple2 = assertInstanceOf(FloatTuple0.class, FloatTuple.from(new float[0]));
            assertEquals(tuple1.hashCode(), tuple2.hashCode());
        }

        @Test
        void hashCode_singleton_equalValuesHaveEqualHashes_fortyTwo() {
            FloatTuple1 tuple1 = FloatTuple.of(42.0f);
            FloatTuple1 tuple2 = FloatTuple.of(42.0f);
            assertEquals(tuple1.hashCode(), tuple2.hashCode());
        }
    }

    @Nested
    class EqualsTests {

        @ParameterizedTest(name = "arity {0}: equality value contract")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void equals_allArities_obeysValueContract(int arity) {
            float[] values = new float[arity];
            for (int i = 0; i < arity; i++) {
                values[i] = i + 1;
            }
            FloatTuple<?> tuple = FloatTuple.from(values);
            // A separately constructed empty value verifies equality independently of the factory singleton.
            FloatTuple<?> equal = arity == 0 ? new FloatTuple.FloatTuple0() : FloatTuple.from(values.clone());
            assertNotSame(tuple, equal);
            assertTrue(tuple.equals(tuple));
            assertTrue(tuple.equals(equal));
            assertTrue(equal.equals(tuple));
            FloatTuple<?> third = arity == 0 ? new FloatTuple.FloatTuple0() : FloatTuple.from(values.clone());
            assertNotSame(equal, third);
            assertTrue(equal.equals(third));
            assertTrue(tuple.equals(third), "equality must be transitive");
            assertEquals(tuple.hashCode(), equal.hashCode());
            assertFalse(tuple.equals(null));
            assertFalse(tuple.equals(new Object()));

            for (int i = 0; i < arity; i++) {
                float[] changed = values.clone();
                changed[i] = 100;
                FloatTuple<?> different = FloatTuple.from(changed);
                assertFalse(tuple.equals(different), "component " + i);
                assertFalse(different.equals(tuple), "component " + i);
            }

            for (int otherArity = 0; otherArity <= 9; otherArity++) {
                if (otherArity != arity) {
                    FloatTuple<?> differentArity = FloatTuple.from(java.util.Arrays.copyOf(values, otherArity));
                    assertFalse(tuple.equals(differentArity), "different arity " + otherArity);
                    assertFalse(differentArity.equals(tuple), "reverse comparison with arity " + otherArity);
                }
            }
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("equalityCases")
        void equals_inputCases_comparesValuesAndTypes(String scenario, FloatTuple<?> tuple, Object other, boolean expected) {
            assertTrue(tuple.equals(tuple), scenario + ": reflexivity");
            assertEquals(expected, tuple.equals(other), scenario + ": forward comparison");
            if (other != null) {
                assertEquals(expected, other.equals(tuple), scenario + ": reverse comparison");
            }
            if (expected) {
                assertEquals(tuple.hashCode(), other.hashCode(), scenario + ": equal values must have equal hashes");
            }
        }

        @ParameterizedTest(name = "arity {0}: special values at every position")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void equals_specialValues_preservesFloatingPointValueSemantics(int arity) {
            float[] specialValues = { Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY, 0.0F, -0.0F };
            for (float special : specialValues) {
                for (int position = 0; position < arity; position++) {
                    float[] values = new float[arity];
                    java.util.Arrays.fill(values, 42.0F);
                    values[position] = special;
                    FloatTuple<?> tuple = FloatTuple.from(values);
                    String scenario = "component " + position + ": " + special;
                    float[] matchingValues = values.clone();
                    if (Float.isNaN(special)) {
                        matchingValues[position] = Float.intBitsToFloat(0x7fc00001);
                    }
                    FloatTuple<?> equal = FloatTuple.from(matchingValues);
                    assertTrue(tuple.equals(equal), scenario);
                    assertTrue(equal.equals(tuple), scenario + ": reverse comparison");
                    assertEquals(tuple.hashCode(), equal.hashCode(), scenario);
                    matchingValues[position] = special == 0.0F ? -special : 0.0F;
                    FloatTuple<?> different = FloatTuple.from(matchingValues);
                    assertFalse(tuple.equals(different), scenario);
                    assertFalse(different.equals(tuple), scenario + ": reverse comparison");
                }
            }
        }

        @Test
        void arity9_equalsAndHashCode_differInOneField() {
            float[] base = { 10f, 20f, 30f, 40f, 50f, 60f, 70f, 80f, 90f };
            FloatTuple.FloatTuple9 t = FloatTuple.of(base[0], base[1], base[2], base[3], base[4], base[5], base[6], base[7], base[8]);
            for (int i = 0; i < 9; i++) {
                float[] diff = base.clone();
                diff[i] = diff[i] + 1.0f;
                FloatTuple.FloatTuple9 other = FloatTuple.of(diff[0], diff[1], diff[2], diff[3], diff[4], diff[5], diff[6], diff[7], diff[8]);
                assertNotEquals(t, other, "field _" + (i + 1) + " should affect equals");
                assertNotEquals(t.hashCode(), other.hashCode(), "field _" + (i + 1) + " should affect hashCode");
            }
        }

        @Test
        void equals_followsFloatCompareSemanticsAtArities4And9() {
            // identical to DoubleTuple's documented rule: NaN == NaN, but +0.0f != -0.0f
            assertEquals(FloatTuple.of(Float.NaN, 2f, 3f, 4f), FloatTuple.of(Float.NaN, 2f, 3f, 4f));
            assertNotEquals(FloatTuple.of(0.0f, 1f, 2f, 3f), FloatTuple.of(-0.0f, 1f, 2f, 3f));
            assertNotEquals(FloatTuple.of(0.0f, 1f, 2f, 3f).hashCode(), FloatTuple.of(-0.0f, 1f, 2f, 3f).hashCode());

            assertEquals(FloatTuple.of(Float.NaN, 2f, 3f, 4f, 5f, 6f, 7f, 8f, 9f), FloatTuple.of(Float.NaN, 2f, 3f, 4f, 5f, 6f, 7f, 8f, 9f));
            assertNotEquals(FloatTuple.of(0.0f, 2f, 3f, 4f, 5f, 6f, 7f, 8f, 9f), FloatTuple.of(-0.0f, 2f, 3f, 4f, 5f, 6f, 7f, 8f, 9f));
        }

        private static java.util.stream.Stream<Arguments> equalityCases() {
            return java.util.stream.Stream.of(
                    Arguments.of("from(new float[0]) versus from(new float[0])", FloatTuple.from(new float[0]), FloatTuple.from(new float[0]), true),
                    Arguments.of("of(1.0F) versus of(1.0F)", FloatTuple.of(1.0F), FloatTuple.of(1.0F), true),
                    Arguments.of("of(1.0F) versus of(99.0F)", FloatTuple.of(1.0F), FloatTuple.of(99.0F), false),
                    Arguments.of("of(1.5F) versus \"not a tuple\"", FloatTuple.of(1.5F), "not a tuple", false),
                    Arguments.of("of(1.5F) versus of(1.5F)", FloatTuple.of(1.5F), FloatTuple.of(1.5F), true),
                    Arguments.of("of(1.5F) versus of(2.5F)", FloatTuple.of(1.5F), FloatTuple.of(2.5F), false),
                    Arguments.of("of(42.0F) versus of(42.0F)", FloatTuple.of(42.0F), FloatTuple.of(42.0F), true),
                    Arguments.of("of(5.0F) versus \"string\"", FloatTuple.of(5.0F), "string", false),
                    Arguments.of("of(5.0F) versus of(10.0F)", FloatTuple.of(5.0F), FloatTuple.of(10.0F), false),
                    Arguments.of("of(5.0F) versus of(5.0F)", FloatTuple.of(5.0F), FloatTuple.of(5.0F), true),
                    Arguments.of("of(5.0F) versus null", FloatTuple.of(5.0F), null, false),
                    Arguments.of("of(5.5F) versus of(5.5F, 1.0F)", FloatTuple.of(5.5F), FloatTuple.of(5.5F, 1.0F), false),
                    Arguments.of("of(5.5F) versus of(5.5F)", FloatTuple.of(5.5F), FloatTuple.of(5.5F), true),
                    Arguments.of("of(5.5F) versus null", FloatTuple.of(5.5F), null, false),
                    Arguments.of("of(1.0F, 2.0F) versus of(1.0F, 2.0F, 3.0F)", FloatTuple.of(1.0F, 2.0F), FloatTuple.of(1.0F, 2.0F, 3.0F), false),
                    Arguments.of("of(1.0F, 2.0F) versus of(1.0F, 2.0F)", FloatTuple.of(1.0F, 2.0F), FloatTuple.of(1.0F, 2.0F), true),
                    Arguments.of("of(1.0F, 2.0F) versus of(1.0F, 3.0F)", FloatTuple.of(1.0F, 2.0F), FloatTuple.of(1.0F, 3.0F), false),
                    Arguments.of("of(1.0F, 2.0F) versus of(2.0F, 3.0F)", FloatTuple.of(1.0F, 2.0F), FloatTuple.of(2.0F, 3.0F), false),
                    Arguments.of("of(1.0F, 2.0F) versus null", FloatTuple.of(1.0F, 2.0F), null, false),
                    Arguments.of("of(1.5F, 2.5F) versus of(1.5F, 2.5F)", FloatTuple.of(1.5F, 2.5F), FloatTuple.of(1.5F, 2.5F), true),
                    Arguments.of("of(1.5F, 2.5F) versus of(1.5F, 2.6F)", FloatTuple.of(1.5F, 2.5F), FloatTuple.of(1.5F, 2.6F), false),
                    Arguments.of("of(1.0F, 2.0F, 3.0F) versus \"not a tuple\"", FloatTuple.of(1.0F, 2.0F, 3.0F), "not a tuple", false),
                    Arguments.of("of(1.0F, 2.0F, 3.0F) versus of(1.0F, 2.0F, 3.0F)", FloatTuple.of(1.0F, 2.0F, 3.0F), FloatTuple.of(1.0F, 2.0F, 3.0F), true),
                    Arguments.of("of(1.0F, 2.0F, 3.0F) versus of(1.0F, 2.0F, 4.0F)", FloatTuple.of(1.0F, 2.0F, 3.0F), FloatTuple.of(1.0F, 2.0F, 4.0F), false),
                    Arguments.of("of(1.0F, 2.0F, 3.0F) versus null", FloatTuple.of(1.0F, 2.0F, 3.0F), null, false),
                    Arguments.of("of(1.5F, 2.5F, 3.5F) versus \"not a tuple\"", FloatTuple.of(1.5F, 2.5F, 3.5F), "not a tuple", false),
                    Arguments.of("of(1.5F, 2.5F, 3.5F) versus of(1.5F, 2.5F, 3.5F)", FloatTuple.of(1.5F, 2.5F, 3.5F), FloatTuple.of(1.5F, 2.5F, 3.5F), true),
                    Arguments.of("of(1.5F, 2.5F, 3.5F) versus of(1.5F, 2.5F, 3.6F)", FloatTuple.of(1.5F, 2.5F, 3.5F), FloatTuple.of(1.5F, 2.5F, 3.6F), false),
                    Arguments.of("of(1.5F, 2.5F, 3.5F) versus of(1.5F, 2.5F)", FloatTuple.of(1.5F, 2.5F, 3.5F), FloatTuple.of(1.5F, 2.5F), false),
                    Arguments.of("of(1.5F, 2.5F, 3.5F) versus null", FloatTuple.of(1.5F, 2.5F, 3.5F), null, false),
                    Arguments.of("of(1.0F, 2.0F, 3.0F, 4.0F) versus \"tuple4\"", FloatTuple.of(1.0F, 2.0F, 3.0F, 4.0F), "tuple4", false),
                    Arguments.of("of(1.0F, 2.0F, 3.0F, 4.0F) versus of(1.0F, 2.0F, 3.0F, 4.0F)", FloatTuple.of(1.0F, 2.0F, 3.0F, 4.0F),
                            FloatTuple.of(1.0F, 2.0F, 3.0F, 4.0F), true),
                    Arguments.of("of(1.0F, 2.0F, 3.0F, 4.0F) versus of(1.0F, 2.0F, 3.0F, 9.0F)", FloatTuple.of(1.0F, 2.0F, 3.0F, 4.0F),
                            FloatTuple.of(1.0F, 2.0F, 3.0F, 9.0F), false),
                    Arguments.of("of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F) versus \"tuple5\"", FloatTuple.of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F), "tuple5", false),
                    Arguments.of("of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F) versus of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F)", FloatTuple.of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F),
                            FloatTuple.of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F), true),
                    Arguments.of("of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F) versus of(1.0F, 2.0F, 3.0F, 4.0F, 9.0F)", FloatTuple.of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F),
                            FloatTuple.of(1.0F, 2.0F, 3.0F, 4.0F, 9.0F), false),
                    Arguments.of("of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F) versus \"tuple6\"", FloatTuple.of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F), "tuple6",
                            false),
                    Arguments.of("of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F) versus of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F)",
                            FloatTuple.of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F), FloatTuple.of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F), true),
                    Arguments.of("of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F) versus of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 9.0F)",
                            FloatTuple.of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F), FloatTuple.of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 9.0F), false),
                    Arguments.of("of(1.5F, 2.5F, 3.5F, 4.5F, 5.5F, 6.5F) versus \"tuple\"", FloatTuple.of(1.5F, 2.5F, 3.5F, 4.5F, 5.5F, 6.5F), "tuple", false),
                    Arguments.of("of(1.5F, 2.5F, 3.5F, 4.5F, 5.5F, 6.5F) versus of(1.5F, 2.5F, 3.5F, 4.5F, 5.5F, 6.5F)",
                            FloatTuple.of(1.5F, 2.5F, 3.5F, 4.5F, 5.5F, 6.5F), FloatTuple.of(1.5F, 2.5F, 3.5F, 4.5F, 5.5F, 6.5F), true),
                    Arguments.of("of(1.5F, 2.5F, 3.5F, 4.5F, 5.5F, 6.5F) versus of(1.5F, 2.5F, 3.5F, 4.5F, 5.5F, 7.5F)",
                            FloatTuple.of(1.5F, 2.5F, 3.5F, 4.5F, 5.5F, 6.5F), FloatTuple.of(1.5F, 2.5F, 3.5F, 4.5F, 5.5F, 7.5F), false),
                    Arguments.of("of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F, 7.0F) versus \"tuple7\"", FloatTuple.of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F, 7.0F),
                            "tuple7", false),
                    Arguments.of("of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F, 7.0F) versus of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F, 7.0F)",
                            FloatTuple.of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F, 7.0F), FloatTuple.of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F, 7.0F), true),
                    Arguments.of("of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F, 7.0F) versus of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F, 9.0F)",
                            FloatTuple.of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F, 7.0F), FloatTuple.of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F, 9.0F), false),
                    Arguments.of("of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F, 7.0F, 8.0F) versus \"tuple8\"",
                            FloatTuple.of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F, 7.0F, 8.0F), "tuple8", false),
                    Arguments.of("of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F, 7.0F, 8.0F) versus of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F, 7.0F, 8.0F)",
                            FloatTuple.of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F, 7.0F, 8.0F), FloatTuple.of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F, 7.0F, 8.0F), true),
                    Arguments.of("of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F, 7.0F, 8.0F) versus of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F, 7.0F, 9.0F)",
                            FloatTuple.of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F, 7.0F, 8.0F), FloatTuple.of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F, 7.0F, 9.0F),
                            false),
                    Arguments.of("of(1.5F, 2.5F, 3.5F, 4.5F, 5.5F, 6.5F, 7.5F, 8.5F) versus \"tuple\"",
                            FloatTuple.of(1.5F, 2.5F, 3.5F, 4.5F, 5.5F, 6.5F, 7.5F, 8.5F), "tuple", false),
                    Arguments.of("of(1.5F, 2.5F, 3.5F, 4.5F, 5.5F, 6.5F, 7.5F, 8.5F) versus of(1.5F, 2.5F, 3.5F, 4.5F, 5.5F, 6.5F, 7.5F, 8.5F)",
                            FloatTuple.of(1.5F, 2.5F, 3.5F, 4.5F, 5.5F, 6.5F, 7.5F, 8.5F), FloatTuple.of(1.5F, 2.5F, 3.5F, 4.5F, 5.5F, 6.5F, 7.5F, 8.5F), true),
                    Arguments.of("of(1.5F, 2.5F, 3.5F, 4.5F, 5.5F, 6.5F, 7.5F, 8.5F) versus of(1.5F, 2.5F, 3.5F, 4.5F, 5.5F, 6.5F, 7.5F, 9.5F)",
                            FloatTuple.of(1.5F, 2.5F, 3.5F, 4.5F, 5.5F, 6.5F, 7.5F, 8.5F), FloatTuple.of(1.5F, 2.5F, 3.5F, 4.5F, 5.5F, 6.5F, 7.5F, 9.5F),
                            false),
                    Arguments.of("of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F, 7.0F, 8.0F, 9.0F) versus \"tuple9\"",
                            FloatTuple.of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F, 7.0F, 8.0F, 9.0F), "tuple9", false),
                    Arguments.of("of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F, 7.0F, 8.0F, 9.0F) versus of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F, 7.0F, 8.0F, 0.0F)",
                            FloatTuple.of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F, 7.0F, 8.0F, 9.0F),
                            FloatTuple.of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F, 7.0F, 8.0F, 0.0F), false),
                    Arguments.of("of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F, 7.0F, 8.0F, 9.0F) versus of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F, 7.0F, 8.0F, 9.0F)",
                            FloatTuple.of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F, 7.0F, 8.0F, 9.0F),
                            FloatTuple.of(1.0F, 2.0F, 3.0F, 4.0F, 5.0F, 6.0F, 7.0F, 8.0F, 9.0F), true),
                    Arguments.of("of(1.5F, 2.5F, 3.5F, 4.5F, 5.5F, 6.5F, 7.5F, 8.5F, 9.5F) versus \"tuple\"",
                            FloatTuple.of(1.5F, 2.5F, 3.5F, 4.5F, 5.5F, 6.5F, 7.5F, 8.5F, 9.5F), "tuple", false),
                    Arguments.of("of(1.5F, 2.5F, 3.5F, 4.5F, 5.5F, 6.5F, 7.5F, 8.5F, 9.5F) versus of(1.5F, 2.5F, 3.5F, 4.5F, 5.5F, 6.5F, 7.5F, 8.5F, 10.5F)",
                            FloatTuple.of(1.5F, 2.5F, 3.5F, 4.5F, 5.5F, 6.5F, 7.5F, 8.5F, 9.5F),
                            FloatTuple.of(1.5F, 2.5F, 3.5F, 4.5F, 5.5F, 6.5F, 7.5F, 8.5F, 10.5F), false),
                    Arguments.of("of(1.5F, 2.5F, 3.5F, 4.5F, 5.5F, 6.5F, 7.5F, 8.5F, 9.5F) versus of(1.5F, 2.5F, 3.5F, 4.5F, 5.5F, 6.5F, 7.5F, 8.5F, 9.5F)",
                            FloatTuple.of(1.5F, 2.5F, 3.5F, 4.5F, 5.5F, 6.5F, 7.5F, 8.5F, 9.5F),
                            FloatTuple.of(1.5F, 2.5F, 3.5F, 4.5F, 5.5F, 6.5F, 7.5F, 8.5F, 9.5F), true));
        }
    }

    @Nested
    class ToStringTests {

        @ParameterizedTest(name = "formats {0} as {1}")
        @MethodSource("formattedValues")
        void toString_formatsComponentsInOrder(float[] values, String expected) {
            assertEquals(expected, createWithOf(values).toString());
        }

        private static java.util.stream.Stream<Arguments> formattedValues() {
            return java.util.stream.Stream.of(Arguments.of(new float[] { 1.0f }, "(1.0)"), Arguments.of(new float[] { 5.0f }, "(5.0)"),
                    Arguments.of(new float[] { 42.0f }, "(42.0)"), Arguments.of(new float[] { 1.0f, 2.0f }, "(1.0, 2.0)"),
                    Arguments.of(new float[] { 1.0f, 2.0f, 3.0f }, "(1.0, 2.0, 3.0)"),
                    Arguments.of(new float[] { 1.0f, 2.0f, 3.0f, 4.0f }, "(1.0, 2.0, 3.0, 4.0)"),
                    Arguments.of(new float[] { 1.0f, 2.0f, 3.0f, 4.0f, 5.0f }, "(1.0, 2.0, 3.0, 4.0, 5.0)"),
                    Arguments.of(new float[] { 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f }, "(1.0, 2.0, 3.0, 4.0, 5.0, 6.0)"),
                    Arguments.of(new float[] { 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f }, "(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0)"),
                    Arguments.of(new float[] { 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f }, "(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0)"),
                    Arguments.of(new float[] { 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f }, "(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0, 9.0)"));
        }

        @Test
        void toString_emptyTuple_formatsParenthesizedComponents() {
            FloatTuple<?> tuple = FloatTuple.from(new float[0]);
            String str = tuple.toString();
            assertEquals("()", str);
        }

        @Test
        void toString_formatsValue() {
            var empty = assertInstanceOf(FloatTuple.FloatTuple0.class, FloatTuple.from(new float[0]));
            assertEquals("()", empty.toString());

            FloatTuple.FloatTuple1 single = FloatTuple.of(1.5f);
            assertEquals("(1.5)", single.toString());

            FloatTuple.FloatTuple2 pair = FloatTuple.of(1.5f, 2.5f);
            assertEquals("(1.5, 2.5)", pair.toString());

            FloatTuple.FloatTuple3 triple = FloatTuple.of(1.5f, 2.5f, 3.5f);
            assertEquals("(1.5, 2.5, 3.5)", triple.toString());
        }

        @Test
        void toString_singleton_includesComponentText_fractionalInput() {
            FloatTuple1 tuple = FloatTuple.of(5.5f);
            String str = tuple.toString();
            assertNotNull(str);
            assertTrue(str.contains("5.5"));
        }

        @Test
        void toString_triple_includesComponentText_startsWithOne() {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            String str = tuple.toString();
            assertNotNull(str);
            assertTrue(str.contains("1.0"));
            assertTrue(str.contains("2.0"));
            assertTrue(str.contains("3.0"));
        }

        @Test
        void toString_concreteEmptyTuple_formatsParenthesizedComponents() {
            var tuple = assertInstanceOf(FloatTuple0.class, FloatTuple.from(new float[0]));
            assertEquals("()", tuple.toString());
        }

        @Test
        void toString_singleton_includesComponentText() {
            FloatTuple1 tuple = FloatTuple.of(1.0f);
            String str = tuple.toString();
            assertTrue(str.contains("1.0"));
        }

        @Test
        void toString_triple_includesComponentText() {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            String str = tuple.toString();
            assertTrue(str.contains("1.0"));
            assertTrue(str.contains("2.0"));
            assertTrue(str.contains("3.0"));
        }
    }

    @Nested
    class ContractTests {

        @ParameterizedTest(name = "signed values {0} within {4}")
        @MethodSource("signedValues")
        void signedValues_preserveMinimumMaximumAndTotal(float[] values, float min, float max, float total, float delta) {
            FloatTuple<?> tuple = createWithOf(values);

            assertEquals(min, tuple.min(), delta);
            assertEquals(max, tuple.max(), delta);
            assertEquals(total, tuple.sum(), delta);
        }

        private static java.util.stream.Stream<Arguments> signedValues() {
            return java.util.stream.Stream.of(Arguments.of(new float[] { -1.0f, -2.0f, -3.0f }, -3.0f, -1.0f, -6.0f, 0.001f),
                    Arguments.of(new float[] { -1.0f, -2.0f, -3.0f }, -3.0f, -1.0f, -6.0f, 0.0001f),
                    Arguments.of(new float[] { 0.0f, 0.0f, 0.0f }, 0.0f, 0.0f, 0.0f, 0.001f),
                    Arguments.of(new float[] { 0.0f, 0.0f, 0.0f }, 0.0f, 0.0f, 0.0f, 0.0001f),
                    Arguments.of(new float[] { -2.0f, 0.0f, 5.0f, -1.0f, 3.0f }, -2.0f, 5.0f, 5.0f, 0.001f));
        }

        @Test
        void arity4_statisticalOperations() {
            FloatTuple4 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f);
            assertEquals(1.0f, tuple.min(), 0.0001f);
            assertEquals(4.0f, tuple.max(), 0.0001f);
            assertEquals(10.0f, tuple.sum(), 0.0001f);
            assertEquals(2.5, tuple.average().getAsDouble(), 0.0001);
        }

        @Test
        void baseType_preservesValuesAcrossInheritedOperations() {
            final FloatTuple.FloatTuple4 tuple = FloatTuple.of(4.5f, 1.5f, 3.5f, 2.5f);
            final float[] copy = tuple.toArray();
            copy[0] = 99.5f;

            assertEquals(1.5f, tuple.min(), DELTA);
            assertEquals(4.5f, tuple.max(), DELTA);
            assertEquals(2.5f, tuple.lowerMedian(), DELTA);
            assertEquals(12.0f, tuple.sum(), DELTA);
            assertEquals(3.0, tuple.average().getAsDouble(), DELTA);
            assertTrue(tuple.contains(3.5f));
            assertFalse(tuple.contains(8.5f));
            assertEquals(4.5f, tuple.toArray()[0], DELTA);
            assertTrue(tuple.equals(FloatTuple.of(4.5f, 1.5f, 3.5f, 2.5f)));
            assertFalse(tuple.equals(FloatTuple.of(4.5f, 1.5f, 3.5f, 9.5f)));
            assertFalse(tuple.equals(null));
            assertEquals("(4.5, 1.5, 3.5, 2.5)", tuple.toString());
        }

        @Test
        void triple_minimumMaximumAndAverage() {
            // float min = triple.min();   // 1.0f
            // float max = triple.max();   // 3.0f
            // OptionalDouble avg = triple.average();   // OptionalDouble.of(2.0)
            FloatTuple.FloatTuple3 triple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            assertEquals(1.0f, triple.min(), 0.001f);
            assertEquals(3.0f, triple.max(), 0.001f);
            assertEquals(2.0, triple.average().getAsDouble(), 0.001);
        }

        @Test
        void sumAndAverage_matchUpstreamCompensatedSummationBitForBit() {
            // sum() and average() reimplement N.sum(float...) and N.average(float...) per arity, so they must match them bit for bit.
            // Random bit patterns cover subnormals, infinities, NaN payloads, and wide magnitude ranges.
            final java.util.Random random = new java.util.Random(20261102L);
            final float[] specials = { 0.0f, -0.0f, 1.0f, -1.0f, 0x1p-24f, 16777216f, Float.MIN_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE, Float.NaN,
                    Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY };

            for (int round = 0; round < 50_000; round++) {
                final float[] values = new float[2 + round % 8];

                for (int i = 0; i < values.length; i++) {
                    values[i] = random.nextInt(4) == 0 ? specials[random.nextInt(specials.length)] : Float.intBitsToFloat(random.nextInt());
                }

                final FloatTuple<?> tuple = FloatTuple.from(values);

                assertEquals(Float.floatToIntBits(N.sum(values)), Float.floatToIntBits(tuple.sum()), () -> java.util.Arrays.toString(values));
                assertEquals(Double.doubleToLongBits(N.average(values)), Double.doubleToLongBits(tuple.average().getAsDouble()),
                        () -> java.util.Arrays.toString(values));
            }
        }

        @ParameterizedTest(name = "arity {0}: default exports are detached")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void defaultConstructors_exportDefaultValuesInIndependentArrays(int arity) {
            FloatTuple<?> tuple = switch (arity) {
                case 1 -> new FloatTuple.FloatTuple1();
                case 2 -> new FloatTuple.FloatTuple2();
                case 3 -> new FloatTuple.FloatTuple3();
                case 4 -> new FloatTuple.FloatTuple4();
                case 5 -> new FloatTuple.FloatTuple5();
                case 6 -> new FloatTuple.FloatTuple6();
                case 7 -> new FloatTuple.FloatTuple7();
                case 8 -> new FloatTuple.FloatTuple8();
                case 9 -> new FloatTuple.FloatTuple9();
                default -> throw new IllegalArgumentException("Unsupported tuple arity: " + arity);
            };
            float[] expected = new float[arity];
            float[] first = tuple.toArray();
            float[] second = tuple.toArray();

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
            FloatTuple<?> empty = FloatTuple.from((float[]) null);
            assertEquals(FloatTuple.from(new float[0]), empty);
            assertFalse(empty.equals("float"));
            assertEquals("()", empty.toString());
            assertEquals(1, empty.hashCode());
        }

        @Test
        void defaultConstructors_zeroInitialization() {
            final FloatTuple1 tuple1 = new FloatTuple1();
            final FloatTuple2 tuple2 = new FloatTuple2();
            final FloatTuple3 tuple3 = new FloatTuple3();
            final FloatTuple4 tuple4 = new FloatTuple4();
            final FloatTuple5 tuple5 = new FloatTuple5();
            final FloatTuple6 tuple6 = new FloatTuple6();
            final FloatTuple7 tuple7 = new FloatTuple7();
            final FloatTuple8 tuple8 = new FloatTuple8();
            final FloatTuple9 tuple9 = new FloatTuple9();

            assertArrayEquals(new float[] { 0.0f }, tuple1.toArray(), DELTA);
            assertArrayEquals(new float[] { 0.0f }, tuple1.toArray(), DELTA);
            assertArrayEquals(new float[] { 0.0f, 0.0f }, tuple2.toArray(), DELTA);
            assertArrayEquals(new float[] { 0.0f, 0.0f }, tuple2.toArray(), DELTA);
            assertArrayEquals(new float[] { 0.0f, 0.0f, 0.0f }, tuple3.toArray(), DELTA);
            assertArrayEquals(new float[] { 0.0f, 0.0f, 0.0f }, tuple3.toArray(), DELTA);
            assertArrayEquals(new float[] { 0.0f, 0.0f, 0.0f, 0.0f }, tuple4.toArray(), DELTA);
            assertArrayEquals(new float[] { 0.0f, 0.0f, 0.0f, 0.0f }, tuple4.toArray(), DELTA);
            assertArrayEquals(new float[] { 0.0f, 0.0f, 0.0f, 0.0f, 0.0f }, tuple5.toArray(), DELTA);
            assertArrayEquals(new float[] { 0.0f, 0.0f, 0.0f, 0.0f, 0.0f }, tuple5.toArray(), DELTA);
            assertArrayEquals(new float[] { 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f }, tuple6.toArray(), DELTA);
            assertArrayEquals(new float[] { 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f }, tuple6.toArray(), DELTA);
            assertArrayEquals(new float[] { 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f }, tuple7.toArray(), DELTA);
            assertArrayEquals(new float[] { 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f }, tuple7.toArray(), DELTA);
            assertArrayEquals(new float[] { 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f }, tuple8.toArray(), DELTA);
            assertArrayEquals(new float[] { 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f }, tuple8.toArray(), DELTA);
            assertArrayEquals(new float[] { 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f }, tuple9.toArray(), DELTA);
            assertArrayEquals(new float[] { 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f }, tuple9.toArray(), DELTA);
        }

        @Test
        void floatSemantics_aggregatesWithSpecialValues() {
            // Sum: +INF + (-INF) = NaN (IEEE-754); NaN propagates through sum/average.
            assertTrue(Float.isNaN(FloatTuple.of(Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY).sum()));
            assertTrue(Float.isNaN(FloatTuple.of(1f, 2f, Float.NaN).sum()));
            assertTrue(Double.isNaN(FloatTuple.of(1f, 2f, Float.NaN).average().getAsDouble()));

            // Min/max with -0.0f vs +0.0f: Math.min/max treats -0.0f as strictly less than +0.0f.
            assertEquals(Float.floatToRawIntBits(-0.0f), Float.floatToRawIntBits(FloatTuple.of(0.0f, -0.0f).min()));
            assertEquals(Float.floatToRawIntBits(+0.0f), Float.floatToRawIntBits(FloatTuple.of(0.0f, -0.0f).max()));
            // Same for higher arities (Tuple4-9 use Math.min/max chains).
            assertEquals(Float.floatToRawIntBits(-0.0f), Float.floatToRawIntBits(FloatTuple.of(1f, 0.0f, 2f, -0.0f, 3f, 4f, 5f, 6f, 7f).min()));

            // Median for 2 elements uses Float.compare ordering, where NaN sorts last.
            assertFalse(Float.isNaN(FloatTuple.of(1f, Float.NaN).lowerMedian()));
        }

        @Test
        void highArity_aggregatesAndExports_preserveValues() {
            final FloatTuple4 tuple4 = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f);
            final FloatTuple5 tuple5 = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f);
            final FloatTuple6 tuple6 = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f);
            final FloatTuple7 tuple7 = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f);
            final FloatTuple8 tuple8 = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f);
            final FloatTuple9 tuple9 = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f);

            assertTrue(tuple4.contains(2.0f));
            assertTrue(tuple4.contains(3.0f));
            assertTrue(tuple5.contains(4.0f));
            assertTrue(tuple6.contains(5.0f));
            assertTrue(tuple7.contains(6.0f));
            assertTrue(tuple8.contains(7.0f));
            assertTrue(tuple9.contains(8.0f));
            assertFalse(tuple9.contains(10.0f));

            assertTrue(tuple4.equals(tuple4));
            assertFalse(tuple4.equals("not a tuple"));
            assertFalse(tuple4.equals(FloatTuple.of(1.0f, 2.0f, 3.0f, 9.0f)));
            assertTrue(tuple5.equals(tuple5));
            assertFalse(tuple5.equals("not a tuple"));
            assertFalse(tuple5.equals(FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 9.0f)));
            assertTrue(tuple6.equals(tuple6));
            assertFalse(tuple6.equals("not a tuple"));
            assertFalse(tuple6.equals(FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 9.0f)));
            assertTrue(tuple7.equals(tuple7));
            assertFalse(tuple7.equals("not a tuple"));
            assertFalse(tuple7.equals(FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 9.0f)));
            assertTrue(tuple8.equals(tuple8));
            assertFalse(tuple8.equals("not a tuple"));
            assertFalse(tuple8.equals(FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 9.0f)));
            assertTrue(tuple9.equals(tuple9));
            assertFalse(tuple9.equals("not a tuple"));
            assertFalse(tuple9.equals(FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 10.0f)));
        }

        @Test
        void largeValues_preserveBounds() {
            FloatTuple2 tuple = FloatTuple.of(Float.MAX_VALUE, Float.MAX_VALUE / 2);
            assertEquals(Float.MAX_VALUE / 2, tuple.min(), 0.0001f);
            assertEquals(Float.MAX_VALUE, tuple.max(), 0.0001f);
        }

        @Test
        void singleton_preservesValueAcrossOperations() {
            FloatTuple.FloatTuple1 tuple = FloatTuple.of(1.5f);

            // Test min/max/median/sum/average
            assertEquals(1.5f, tuple.min(), DELTA);
            assertEquals(1.5f, tuple.max(), DELTA);
            assertEquals(1.5f, tuple.lowerMedian(), DELTA);
            assertEquals(1.5f, tuple.sum(), DELTA);
            assertEquals(1.5f, tuple.average().getAsDouble(), DELTA);
        }

        @Test
        void pair_preservesValuesAcrossOperations() {
            FloatTuple.FloatTuple2 tuple = FloatTuple.of(1.5f, 2.5f);

            // Test accept
            float[] sum = { 0.0f };
            tuple.accept((a, b) -> sum[0] = a + b);
            assertEquals(4.0f, sum[0], DELTA);

            // Test map
            float result = tuple.map((a, b) -> a + b);
            assertEquals(4.0f, result, DELTA);

            // Test filter
            assertTrue(tuple.filter((a, b) -> a < b).isPresent());
            assertFalse(tuple.filter((a, b) -> a > b).isPresent());
        }

        @Test
        void triple_preservesValuesAcrossOperations() {
            FloatTuple.FloatTuple3 tuple = FloatTuple.of(1.5f, 2.5f, 3.5f);

            // Test accept
            float[] sum = { 0.0f };
            tuple.accept((a, b, c) -> sum[0] = a + b + c);
            assertEquals(7.5f, sum[0], DELTA);

            // Test map
            float result = tuple.map((a, b, c) -> a + b + c);
            assertEquals(7.5f, result, DELTA);

            // Test filter
            assertTrue(tuple.filter((a, b, c) -> a < b && b < c).isPresent());
            assertFalse(tuple.filter((a, b, c) -> a > b).isPresent());
        }

        @Test
        void tuple4_preservesValuesAcrossOperations() {
            FloatTuple4 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f);

            // Test reverse
            FloatTuple4 reversed = tuple.reversed();
            assertEquals(4.0f, reversed._1, 0.001f);
            assertEquals(3.0f, reversed._2, 0.001f);
            assertEquals(2.0f, reversed._3, 0.001f);
            assertEquals(1.0f, reversed._4, 0.001f);

            // Test contains
            assertTrue(tuple.contains(1.0f));
            assertTrue(tuple.contains(4.0f));
            assertFalse(tuple.contains(99.0f));

            // Test toArray
            assertArrayEquals(new float[] { 1.0f, 2.0f, 3.0f, 4.0f }, tuple.toArray(), 0.001f);

            // Test min/max/median/sum/average via base class
            assertEquals(1.0f, tuple.min(), 0.001f);
            assertEquals(4.0f, tuple.max(), 0.001f);
            assertEquals(2.0f, tuple.lowerMedian(), 0.001f);
            assertEquals(10.0f, tuple.sum(), 0.001f);
            assertEquals(2.5, tuple.average().getAsDouble(), 0.001);

            // Test hashCode and equals
            FloatTuple4 tuple2 = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f);
            FloatTuple4 tuple3 = FloatTuple.of(1.0f, 2.0f, 3.0f, 5.0f);
            assertEquals(tuple.hashCode(), tuple2.hashCode());
            assertEquals(tuple, tuple2);
            assertNotEquals(tuple, tuple3);

            // Test toString
            String str = tuple.toString();
            assertTrue(str.contains("1.0"));
            assertTrue(str.contains("4.0"));
        }

        @Test
        void tuple5_preservesValuesAcrossOperations() {
            FloatTuple5 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f);

            // Test reverse
            FloatTuple5 reversed = tuple.reversed();
            assertEquals(5.0f, reversed._1, 0.001f);
            assertEquals(1.0f, reversed._5, 0.001f);

            // Test contains
            assertTrue(tuple.contains(1.0f));
            assertTrue(tuple.contains(5.0f));
            assertFalse(tuple.contains(99.0f));

            // Test toArray
            assertArrayEquals(new float[] { 1.0f, 2.0f, 3.0f, 4.0f, 5.0f }, tuple.toArray(), 0.001f);

            // Test statistical operations
            assertEquals(1.0f, tuple.min(), 0.001f);
            assertEquals(5.0f, tuple.max(), 0.001f);
            assertEquals(3.0f, tuple.lowerMedian(), 0.001f);
            assertEquals(15.0f, tuple.sum(), 0.001f);
            assertEquals(3.0, tuple.average().getAsDouble(), 0.001);

            // Test equals
            FloatTuple5 tuple2 = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f);
            assertEquals(tuple, tuple2);
        }

        @Test
        void tuple6_preservesValuesAcrossOperations() {
            FloatTuple6 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f);

            // Test reverse
            FloatTuple6 reversed = tuple.reversed();
            assertEquals(6.0f, reversed._1, 0.001f);
            assertEquals(1.0f, reversed._6, 0.001f);

            // Test contains
            assertTrue(tuple.contains(1.0f));
            assertTrue(tuple.contains(6.0f));
            assertFalse(tuple.contains(99.0f));

            // Test toArray
            assertArrayEquals(new float[] { 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f }, tuple.toArray(), 0.001f);

            // Test statistical operations
            assertEquals(1.0f, tuple.min(), 0.001f);
            assertEquals(6.0f, tuple.max(), 0.001f);
            assertEquals(21.0f, tuple.sum(), 0.001f);
            assertEquals(3.5, tuple.average().getAsDouble(), 0.001);
        }

        @Test
        void tuple7_preservesValuesAcrossOperations() {
            FloatTuple7 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f);

            // Test reverse
            FloatTuple7 reversed = tuple.reversed();
            assertEquals(7.0f, reversed._1, 0.001f);
            assertEquals(1.0f, reversed._7, 0.001f);

            // Test contains
            assertTrue(tuple.contains(1.0f));
            assertTrue(tuple.contains(7.0f));
            assertFalse(tuple.contains(99.0f));

            // Test toArray
            assertArrayEquals(new float[] { 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f }, tuple.toArray(), 0.001f);

            // Test statistical operations
            assertEquals(1.0f, tuple.min(), 0.001f);
            assertEquals(7.0f, tuple.max(), 0.001f);
            assertEquals(28.0f, tuple.sum(), 0.001f);
            assertEquals(4.0, tuple.average().getAsDouble(), 0.001);
        }

        @Test
        void tuple8_preservesValuesAcrossOperations() {
            FloatTuple8 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f);

            // Test reverse
            FloatTuple8 reversed = tuple.reversed();
            assertEquals(8.0f, reversed._1, 0.001f);
            assertEquals(1.0f, reversed._8, 0.001f);

            // Test contains
            assertTrue(tuple.contains(1.0f));
            assertTrue(tuple.contains(8.0f));
            assertFalse(tuple.contains(99.0f));

            // Test toArray
            assertArrayEquals(new float[] { 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f }, tuple.toArray(), 0.001f);

            // Test statistical operations
            assertEquals(1.0f, tuple.min(), 0.001f);
            assertEquals(8.0f, tuple.max(), 0.001f);
            assertEquals(36.0f, tuple.sum(), 0.001f);
            assertEquals(4.5, tuple.average().getAsDouble(), 0.001);
        }

        @Test
        void tuple9_preservesValuesAcrossOperations() {
            FloatTuple9 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f);

            // Test reverse
            FloatTuple9 reversed = tuple.reversed();
            assertEquals(9.0f, reversed._1, 0.001f);
            assertEquals(1.0f, reversed._9, 0.001f);

            // Test contains
            assertTrue(tuple.contains(1.0f));
            assertTrue(tuple.contains(9.0f));
            assertFalse(tuple.contains(99.0f));

            // Test toArray
            assertArrayEquals(new float[] { 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f }, tuple.toArray(), 0.001f);

            // Test statistical operations
            assertEquals(1.0f, tuple.min(), 0.001f);
            assertEquals(9.0f, tuple.max(), 0.001f);
            assertEquals(45.0f, tuple.sum(), 0.001f);
            assertEquals(5.0, tuple.average().getAsDouble(), 0.001);
        }

        @Test
        void highArity_aggregatesAndMembership_preserveValues() {
            FloatTuple.FloatTuple4 tuple4 = FloatTuple.of(9f, 1f, 7f, 3f);
            assertEquals(1f, tuple4.min(), 0.0f);
            assertEquals(9f, tuple4.max(), 0.0f);
            assertEquals(3f, tuple4.lowerMedian(), 0.0f);
            assertEquals(20f, tuple4.sum(), 0.0f);
            assertEquals(5.0, tuple4.average().getAsDouble());
            assertTrue(tuple4.contains(3f));

            FloatTuple.FloatTuple5 tuple5 = FloatTuple.of(1f, 2f, 3f, 4f, 5f);
            assertTrue(tuple5.contains(5f));

            FloatTuple.FloatTuple6 tuple6 = FloatTuple.of(9f, 1f, 7f, 3f, 5f, 11f);
            assertEquals(5f, tuple6.lowerMedian(), 0.0f);
            assertTrue(tuple6.contains(11f));

            FloatTuple.FloatTuple7 tuple7 = FloatTuple.of(1f, 2f, 3f, 4f, 5f, 6f, 7f);
            assertTrue(tuple7.contains(7f));

            FloatTuple.FloatTuple8 tuple8 = FloatTuple.of(9f, 1f, 7f, 3f, 5f, 11f, 13f, 15f);
            assertEquals(7f, tuple8.lowerMedian(), 0.0f);
            assertTrue(tuple8.contains(15f));

            FloatTuple.FloatTuple9 tuple9 = FloatTuple.of(9f, 1f, 7f, 3f, 5f, 11f, 13f, 15f, 17f);
            assertEquals(9f, tuple9.lowerMedian(), 0.0f);
            assertTrue(tuple9.contains(17f));
        }

        @Test
        void tuple0_fastPaths_preserveContract() {
            var empty = assertInstanceOf(FloatTuple0.class, FloatTuple.from(new float[0]));

            float[] a1 = empty.toArray();
            float[] a2 = empty.toArray();
            assertEquals(0, a1.length);
            assertNotSame(a1, a2);

            FloatList l1 = empty.toList();
            FloatList l2 = empty.toList();
            assertTrue(l1.isEmpty());
            assertNotSame(l1, l2);
            l1.add(99.0f);
            assertTrue(l2.isEmpty());

            assertThrows(IllegalArgumentException.class, () -> empty.forEach(null));
            int[] count = { 0 };
            empty.forEach(v -> count[0]++);
            assertEquals(0, count[0]);

            assertEquals(0L, empty.stream().count());
            assertEquals(1, empty.hashCode());
            assertTrue(empty.equals(empty));
            assertTrue(empty.equals(new FloatTuple0()));
            assertFalse(empty.equals(null));
            assertFalse(empty.equals(FloatTuple.of(0.0f)));
            assertFalse(empty.equals("not a tuple"));
        }

        @Test
        void tuple2_sumAndAverage_matchNBitForBit() {
            float[][] pairs = { { -0.0f, -0.0f }, { 0.0f, -0.0f }, { -0.0f, 0.0f }, { 0.0f, 0.0f }, { Float.MAX_VALUE, Float.MAX_VALUE },
                    { Float.MAX_VALUE, -Float.MAX_VALUE }, { Float.MAX_VALUE, Float.MIN_VALUE }, { 1.0f, Float.MIN_VALUE }, { 1.0f, 2.5f }, { Float.NaN, 1.0f },
                    { 1.0f, Float.NaN }, { Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY }, { Float.POSITIVE_INFINITY, 1.0f },
                    { Float.NEGATIVE_INFINITY, -1.0f } };

            for (float[] pair : pairs) {
                FloatTuple2 t = FloatTuple.of(pair[0], pair[1]);
                assertEquals(Float.floatToIntBits(N.sum(pair)), Float.floatToIntBits(t.sum()));
                assertEquals(Double.doubleToLongBits(N.average(pair)), Double.doubleToLongBits(t.average().getAsDouble()));
            }
        }

        @Test
        void sumAndAverage_nonFiniteInputsAtEveryPosition() {
            for (int arity = 3; arity <= 9; arity++) {
                for (int position = 0; position < arity; position++) {
                    float[] values = new float[arity];
                    java.util.Arrays.fill(values, Float.MAX_VALUE);
                    values[position] = Float.NEGATIVE_INFINITY;
                    FloatTuple<?> tuple = FloatTuple.from(values);
                    assertEquals(Float.NEGATIVE_INFINITY, tuple.sum());
                    assertEquals(Double.NEGATIVE_INFINITY, tuple.average().getAsDouble());

                    values[(position + 1) % arity] = Float.POSITIVE_INFINITY;
                    tuple = FloatTuple.from(values);
                    assertTrue(Float.isNaN(tuple.sum()));
                    assertTrue(Double.isNaN(tuple.average().getAsDouble()));
                }
            }
        }

        @Test
        void sumAndAverage_keepTheCorrectionAcrossEachPosition() {
            for (int arity = 3; arity <= 9; arity++) {
                for (int i = 0; i + 2 < arity; i++) {
                    float[] values = new float[arity];
                    values[i] = Float.MAX_VALUE;
                    values[i + 1] = Float.MIN_VALUE;
                    values[i + 2] = -Float.MAX_VALUE;

                    FloatTuple<?> tuple = FloatTuple.from(values);
                    assertEquals(Float.MIN_VALUE, tuple.sum());
                    assertEquals((double) Float.MIN_VALUE / arity, tuple.average().getAsDouble());
                }
            }
        }

        @Test
        void tuple3To9_sumAndAverage_matchNBitForBit() {
            for (int arity = 3; arity <= 9; arity++) {
                float[] compensated = new float[arity];
                compensated[0] = 1.0f;
                compensated[1] = 1.0e38f;
                compensated[2] = -1.0e38f;
                for (int i = 3; i < arity; i++) {
                    compensated[i] = i * 0.25f;
                }
                assertSumAndAverageMatchN(compensated);

                float[] allMax = new float[arity];
                java.util.Arrays.fill(allMax, Float.MAX_VALUE);
                assertSumAndAverageMatchN(allMax);

                float[] allMin = new float[arity];
                java.util.Arrays.fill(allMin, -Float.MAX_VALUE);
                assertSumAndAverageMatchN(allMin);

                float[] negZeros = new float[arity];
                java.util.Arrays.fill(negZeros, -0.0f);
                assertSumAndAverageMatchN(negZeros);

                float nonCanonNaN = Float.intBitsToFloat(0x7fc00001);
                for (int pos = 0; pos < arity; pos++) {
                    float[] withNaN = new float[arity];
                    java.util.Arrays.fill(withNaN, 1.25f);
                    withNaN[pos] = Float.NaN;
                    assertSumAndAverageMatchN(withNaN);

                    float[] withPayloadNaN = new float[arity];
                    java.util.Arrays.fill(withPayloadNaN, 1.25f);
                    withPayloadNaN[pos] = nonCanonNaN;
                    assertSumAndAverageMatchN(withPayloadNaN);
                }
            }
        }

        @Test
        void tuple2To9_minAndMax_balancedTreeHandlesNaNAndSignedZeroAtEveryPosition() {
            for (int arity = 2; arity <= 9; arity++) {
                for (int pos = 0; pos < arity; pos++) {
                    float[] withNaN = new float[arity];
                    java.util.Arrays.fill(withNaN, 1.0f);
                    withNaN[pos] = Float.NaN;
                    FloatTuple<?> nanTuple = FloatTuple.from(withNaN);
                    assertTrue(Float.isNaN(nanTuple.min()), "min NaN arity=" + arity + " pos=" + pos);
                    assertTrue(Float.isNaN(nanTuple.max()), "max NaN arity=" + arity + " pos=" + pos);

                    float[] oneNegZero = new float[arity];
                    java.util.Arrays.fill(oneNegZero, 0.0f);
                    oneNegZero[pos] = -0.0f;
                    FloatTuple<?> oneNegTuple = FloatTuple.from(oneNegZero);
                    assertEquals(Float.floatToRawIntBits(-0.0f), Float.floatToRawIntBits(oneNegTuple.min()), "min -0.0f arity=" + arity + " pos=" + pos);
                    assertEquals(Float.floatToRawIntBits(0.0f), Float.floatToRawIntBits(oneNegTuple.max()), "max +0.0f arity=" + arity + " pos=" + pos);

                    float[] onePosZero = new float[arity];
                    java.util.Arrays.fill(onePosZero, -0.0f);
                    onePosZero[pos] = 0.0f;
                    FloatTuple<?> onePosTuple = FloatTuple.from(onePosZero);
                    assertEquals(Float.floatToRawIntBits(-0.0f), Float.floatToRawIntBits(onePosTuple.min()), "min2 -0.0f arity=" + arity + " pos=" + pos);
                    assertEquals(Float.floatToRawIntBits(0.0f), Float.floatToRawIntBits(onePosTuple.max()), "max2 +0.0f arity=" + arity + " pos=" + pos);
                }
            }
        }

        private static void assertSumAndAverageMatchN(float[] values) {
            float expectedSum = N.sum(values);
            double expectedAvg = N.average(values);

            FloatTuple<?> tuple = FloatTuple.from(values);
            assertEquals(Float.floatToIntBits(expectedSum), Float.floatToIntBits(tuple.sum()));
            assertEquals(Double.doubleToLongBits(N.sumToDouble(values)), Double.doubleToLongBits(tuple.sumToDouble()));
            assertEquals(Double.doubleToLongBits(expectedAvg), Double.doubleToLongBits(tuple.average().getAsDouble()));
        }
    }

    private static FloatTuple<?> createWithOf(float[] values) {
        return switch (values.length) {
            case 1 -> FloatTuple.of(values[0]);
            case 2 -> FloatTuple.of(values[0], values[1]);
            case 3 -> FloatTuple.of(values[0], values[1], values[2]);
            case 4 -> FloatTuple.of(values[0], values[1], values[2], values[3]);
            case 5 -> FloatTuple.of(values[0], values[1], values[2], values[3], values[4]);
            case 6 -> FloatTuple.of(values[0], values[1], values[2], values[3], values[4], values[5]);
            case 7 -> FloatTuple.of(values[0], values[1], values[2], values[3], values[4], values[5], values[6]);
            case 8 -> FloatTuple.of(values[0], values[1], values[2], values[3], values[4], values[5], values[6], values[7]);
            case 9 -> FloatTuple.of(values[0], values[1], values[2], values[3], values[4], values[5], values[6], values[7], values[8]);
            default -> throw new IllegalArgumentException("Unsupported tuple arity: " + values.length);
        };
    }

    private static float[] publicFields(FloatTuple<?> tuple) {
        return switch (tuple) {
            case FloatTuple1 t -> new float[] { t._1 };
            case FloatTuple2 t -> new float[] { t._1, t._2 };
            case FloatTuple3 t -> new float[] { t._1, t._2, t._3 };
            case FloatTuple4 t -> new float[] { t._1, t._2, t._3, t._4 };
            case FloatTuple5 t -> new float[] { t._1, t._2, t._3, t._4, t._5 };
            case FloatTuple6 t -> new float[] { t._1, t._2, t._3, t._4, t._5, t._6 };
            case FloatTuple7 t -> new float[] { t._1, t._2, t._3, t._4, t._5, t._6, t._7 };
            case FloatTuple8 t -> new float[] { t._1, t._2, t._3, t._4, t._5, t._6, t._7, t._8 };
            case FloatTuple9 t -> new float[] { t._1, t._2, t._3, t._4, t._5, t._6, t._7, t._8, t._9 };
            default -> throw new IllegalArgumentException("Expected a nonempty tuple");
        };
    }

    private static float[] sampleValues(int arity) {
        float[] values = { 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f };
        return java.util.Arrays.copyOf(values, arity);
    }

    private static final float DELTA = 0.0001f;
}
