package com.landawn.abacus.util;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import com.landawn.abacus.util.DoubleTuple.DoubleTuple1;
import com.landawn.abacus.util.DoubleTuple.DoubleTuple2;
import com.landawn.abacus.util.DoubleTuple.DoubleTuple3;
import com.landawn.abacus.util.FloatTuple.FloatTuple1;
import com.landawn.abacus.util.FloatTuple.FloatTuple2;
import com.landawn.abacus.util.FloatTuple.FloatTuple3;
import com.landawn.abacus.util.IntTuple.IntTuple1;
import com.landawn.abacus.util.IntTuple.IntTuple2;
import com.landawn.abacus.util.IntTuple.IntTuple3;
import com.landawn.abacus.util.LongTuple.LongTuple2;
import com.landawn.abacus.util.LongTuple.LongTuple3;
import com.landawn.abacus.util.u.Optional;

class PrimitiveTupleTest {

    @Nested
    class ArityTests {

        @ParameterizedTest(name = "{0} {1} has arity {2}")
        @MethodSource("tuples")
        void arityCountsFactoryArguments(String family, PrimitiveTuple<?> tuple, int expected) {
            assertEquals(expected, tuple.arity());
        }

        static Stream<Arguments> tuples() {
            return Stream.of(Arguments.of("int", IntTuple.of(10), 1), Arguments.of("int", IntTuple.of(1, 2), 2), Arguments.of("int", IntTuple.of(10, 20), 2),
                    Arguments.of("int", IntTuple.of(1, 2, 3), 3), Arguments.of("int", IntTuple.of(10, 20, 30), 3),
                    Arguments.of("int", IntTuple.of(10, 20, 30, 40), 4), Arguments.of("long", LongTuple.of(10L), 1),
                    Arguments.of("long", LongTuple.of(1L, 2L), 2), Arguments.of("long", LongTuple.of(10L, 20L), 2),
                    Arguments.of("long", LongTuple.of(100L, 200L), 2), Arguments.of("long", LongTuple.of(1L, 2L, 3L), 3),
                    Arguments.of("float", FloatTuple.of(1.0f), 1), Arguments.of("float", FloatTuple.of(1.0f, 2.0f), 2),
                    Arguments.of("float", FloatTuple.of(1.0f, 2.0f, 3.0f), 3), Arguments.of("double", DoubleTuple.of(10.5), 1),
                    Arguments.of("double", DoubleTuple.of(1.0, 2.0), 2), Arguments.of("double", DoubleTuple.of(1.5, 2.5), 2),
                    Arguments.of("double", DoubleTuple.of(10.5, 20.7), 2), Arguments.of("double", DoubleTuple.of(1.0, 2.0, 3.0), 3));
        }

        @Test
        void nonemptyIntTuplesHavePositiveArity() {
            IntTuple1 tuple1 = IntTuple.of(5);
            IntTuple2 tuple2 = IntTuple.of(5, 10);
            IntTuple3 tuple3 = IntTuple.of(5, 10, 15);

            assertTrue(tuple1.arity() > 0);
            assertTrue(tuple2.arity() > 0);
            assertTrue(tuple3.arity() > 0);
        }

        @Test
        void repeatedCallsReturnTheSameArity() {
            IntTuple3 tuple = IntTuple.of(1, 2, 3);
            int arity1 = tuple.arity();
            int arity2 = tuple.arity();
            int arity3 = tuple.arity();

            assertEquals(arity1, arity2);
            assertEquals(arity2, arity3);
        }

        @Test
        void filteringMappingAndWrappingLeaveArityUnchanged() {
            IntTuple1 tuple1 = IntTuple.of(1);
            IntTuple2 tuple2 = IntTuple.of(1, 2);
            IntTuple3 tuple3 = IntTuple.of(1, 2, 3);

            assertEquals(1, tuple1.arity());
            assertEquals(2, tuple2.arity());
            assertEquals(3, tuple3.arity());

            // Arity should be consistent even after operations
            tuple1.filter(t -> true);
            tuple2.map(t -> t._1 + t._2);
            tuple3.toOptional();

            assertEquals(1, tuple1.arity());
            assertEquals(2, tuple2.arity());
            assertEquals(3, tuple3.arity());
        }

        @Test
        void isEmptyMatchesZeroArityAcrossAllTupleFamilies() {
            for (final PrimitiveTuple<?> empty : List.<PrimitiveTuple<?>> of(BooleanTuple.of(), ByteTuple.of(), CharTuple.of(), ShortTuple.of(), IntTuple.of(),
                    LongTuple.of(), FloatTuple.of(), DoubleTuple.of())) {
                assertTrue(empty.isEmpty());
            }

            for (final PrimitiveTuple<?> nonEmpty : List.<PrimitiveTuple<?>> of(BooleanTuple.of(true), ByteTuple.of((byte) 1), CharTuple.of('a'),
                    ShortTuple.of((short) 1), IntTuple.of(1), LongTuple.of(1L), FloatTuple.of(1.0f), DoubleTuple.of(1.0d), IntTuple.of(1, 2),
                    DoubleTuple.of(1.0, 2.0, 3.0))) {
                assertFalse(nonEmpty.isEmpty());
            }
        }
    }

    @Nested
    class AcceptTests {

        @ParameterizedTest(name = "{0} {1}")
        @MethodSource("tuples")
        void acceptPassesTheWholeTupleOnce(String family, PrimitiveTuple<?> tuple) {
            List<PrimitiveTuple<?>> results = new ArrayList<>();
            tuple.accept(results::add);

            assertEquals(1, results.size());
            assertEquals(tuple, results.get(0));
            assertSame(tuple, results.get(0));
        }

        static Stream<Arguments> tuples() {
            return Stream.of(Arguments.of("int", IntTuple.of(10, 20)), Arguments.of("int", IntTuple.of(1, 2, 3)),
                    Arguments.of("float", FloatTuple.of(1.0f, 2.0f)), Arguments.of("float", FloatTuple.of(1.0f, 2.0f, 3.0f)),
                    Arguments.of("double", DoubleTuple.of(1.0, 2.0)), Arguments.of("double", DoubleTuple.of(1.0, 2.0, 3.0)));
        }

        @ParameterizedTest
        @CsvSource({ "5, 10, 15", "10, 20, 30" })
        void acceptStoresTheSumOfBothIntFields(int first, int second, int expected) {
            IntTuple2 tuple = IntTuple.of(first, second);
            AtomicInteger sum = new AtomicInteger();
            tuple.accept(t -> sum.set(t._1 + t._2));
            assertEquals(expected, sum.get());
        }

        @ParameterizedTest
        @CsvSource({ "1.5, 2.5, 0.0001", "10.0, 20.0, 0.001" })
        void acceptCollectsBothDoubleFieldsInOrder(double first, double second, double tolerance) {
            DoubleTuple2 tuple = DoubleTuple.of(first, second);
            List<Double> values = new ArrayList<>();
            tuple.accept(t -> {
                values.add(t._1);
                values.add(t._2);
            });

            assertEquals(2, values.size());
            assertEquals(first, values.get(0), tolerance);
            assertEquals(second, values.get(1), tolerance);
        }

        @Test
        void acceptCollectsBothIntFieldsInOrder() {
            IntTuple2 tuple = IntTuple.of(10, 20);
            List<Integer> values = new ArrayList<>();

            tuple.accept(t -> {
                values.add(t._1);
                values.add(t._2);
            });

            assertEquals(2, values.size());
            assertEquals(10, values.get(0).intValue());
            assertEquals(20, values.get(1).intValue());
        }

        @Test
        void acceptWritesAnIntSumToTheCapturedArray() {
            IntTuple2 tuple = IntTuple.of(1, 2);

            int[] sum = new int[1];
            tuple.accept(t -> sum[0] = t._1 + t._2);

            assertEquals(3, sum[0]);
        }

        @Test
        void acceptAddsOneSumForAnIntTriple() {
            IntTuple3 tuple = IntTuple.of(1, 2, 3);
            List<Integer> sums = new ArrayList<>();

            tuple.accept(t -> sums.add(t._1 + t._2 + t._3));

            assertEquals(1, sums.size());
            assertEquals(6, sums.get(0).intValue());
        }

        @Test
        void acceptExposesAllThreeIntFields() {
            IntTuple3 tuple = IntTuple.of(100, 200, 300);
            int[] values = new int[3];

            tuple.accept(t -> {
                values[0] = t._1;
                values[1] = t._2;
                values[2] = t._3;
            });

            assertEquals(100, values[0]);
            assertEquals(200, values[1]);
            assertEquals(300, values[2]);
        }

        @Test
        void acceptDoublesEachIntFieldInOrder() {
            IntTuple3 tuple = IntTuple.of(1, 2, 3);
            List<Integer> results = new ArrayList<>();

            tuple.accept(t -> {
                results.add(t._1 * 2);
                results.add(t._2 * 2);
                results.add(t._3 * 2);
            });

            assertEquals(3, results.size());
            assertEquals(2, results.get(0).intValue());
            assertEquals(4, results.get(1).intValue());
            assertEquals(6, results.get(2).intValue());
        }

        @Test
        void acceptStoresTheLongProductWithoutNarrowing() {
            LongTuple2 tuple = LongTuple.of(1000L, 2000L);
            long[] result = new long[1];

            tuple.accept(t -> result[0] = t._1 * t._2);

            assertEquals(2000000L, result[0]);
        }

        @Test
        void acceptCollectsBothLongFieldsInOrder() {
            LongTuple2 tuple = LongTuple.of(100L, 200L);
            List<Long> values = new ArrayList<>();

            tuple.accept(t -> {
                values.add(t._1);
                values.add(t._2);
            });

            assertEquals(2, values.size());
            assertEquals(100L, values.get(0).longValue());
            assertEquals(200L, values.get(1).longValue());
        }

        @Test
        void acceptCanStoreANarrowedLongProduct() {
            LongTuple.LongTuple2 tuple = LongTuple.of(100L, 200L);
            AtomicInteger product = new AtomicInteger(0);

            tuple.accept(t -> product.set((int) (t._1 * t._2)));

            assertEquals(20000, product.get());
        }

        @Test
        void acceptCollectsBothFloatFieldsInOrder() {
            FloatTuple2 tuple = FloatTuple.of(3.0f, 4.0f);
            final List<Float> values = new ArrayList<>();

            tuple.accept(t -> {
                values.add(t._1);
                values.add(t._2);
            });

            assertEquals(2, values.size());
            assertEquals(3.0f, values.get(0), 0.001f);
            assertEquals(4.0f, values.get(1), 0.001f);
        }

        @Test
        void acceptSumsAllThreeFloatFields() {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            final float[] sum = { 0.0f };

            tuple.accept(t -> {
                sum[0] = t._1 + t._2 + t._3;
            });

            assertEquals(6.0f, sum[0], 0.001f);
        }

        @Test
        void acceptAddsFractionalDoubleFields() {
            DoubleTuple2 tuple = DoubleTuple.of(3.14, 2.71);
            double[] result = new double[1];

            tuple.accept(t -> result[0] = t._1 + t._2);

            assertEquals(5.85, result[0], 0.001);
        }

        @Test
        void acceptRunsTheActionWithBothDoubleFields() {
            DoubleTuple.DoubleTuple2 tuple = DoubleTuple.of(2.5, 4.0);
            AtomicBoolean wasExecuted = new AtomicBoolean(false);

            tuple.accept(t -> {
                assertTrue(t._1 > 2.0);
                assertTrue(t._2 > 3.0);
                wasExecuted.set(true);
            });

            assertTrue(wasExecuted.get());
        }

        @ParameterizedTest
        @ValueSource(ints = { Integer.MIN_VALUE, Integer.MAX_VALUE })
        void acceptPreservesBothIntFieldsAtTheLimits(int value) {
            IntTuple2 tuple = IntTuple.of(value, value);
            AtomicInteger calls = new AtomicInteger();
            tuple.accept(t -> {
                calls.incrementAndGet();
                assertEquals(value, t._1);
                assertEquals(value, t._2);
            });
            assertEquals(1, calls.get());
        }

        @ParameterizedTest
        @ValueSource(longs = { Long.MIN_VALUE, Long.MAX_VALUE })
        void acceptPreservesBothLongFieldsAtTheLimits(long value) {
            LongTuple2 tuple = LongTuple.of(value, value);
            AtomicInteger calls = new AtomicInteger();
            tuple.accept(t -> {
                calls.incrementAndGet();
                assertEquals(value, t._1);
                assertEquals(value, t._2);
            });
            assertEquals(1, calls.get());
        }

        @ParameterizedTest
        @ValueSource(doubles = { Double.MIN_VALUE, Double.MAX_VALUE })
        void acceptPreservesBothDoubleFieldsAtTheLimits(double value) {
            DoubleTuple2 tuple = DoubleTuple.of(value, value);
            AtomicInteger calls = new AtomicInteger();
            tuple.accept(t -> {
                calls.incrementAndGet();
                assertEquals(value, t._1);
                assertEquals(value, t._2);
            });
            assertEquals(1, calls.get());
        }

        @Test
        void acceptLogsBothIntFieldsOnce() {
            IntTuple2 tuple = IntTuple.of(5, 10);
            List<String> log = new ArrayList<>();

            tuple.accept(t -> {
                log.add("Processing tuple: " + t._1 + ", " + t._2);
            });

            assertEquals(1, log.size());
            assertEquals("Processing tuple: 5, 10", log.get(0));
        }

        @Test
        void acceptAppendsIntFieldsWithSeparators() {
            IntTuple3 tuple = IntTuple.of(1, 2, 3);
            StringBuilder sb = new StringBuilder();

            tuple.accept(t -> sb.append(t._1).append("-").append(t._2).append("-").append(t._3));

            assertEquals("1-2-3", sb.toString());
        }

        @Test
        void acceptRunsTheSameActionOnEveryCall() {
            IntTuple2 tuple = IntTuple.of(5, 10);
            AtomicInteger callCount = new AtomicInteger(0);

            tuple.accept(t -> callCount.incrementAndGet());
            tuple.accept(t -> callCount.incrementAndGet());
            tuple.accept(t -> callCount.incrementAndGet());

            assertEquals(3, callCount.get());
        }

        @Test
        void acceptRunsIndependentActionsOnTheSameTuple() {
            IntTuple2 tuple = IntTuple.of(10, 20);
            List<Integer> values1 = new ArrayList<>();
            List<Integer> values2 = new ArrayList<>();

            tuple.accept(t -> values1.add(t._1 + t._2));
            tuple.accept(t -> values2.add(t._1 * t._2));

            assertEquals(1, values1.size());
            assertEquals(30, values1.get(0).intValue());
            assertEquals(1, values2.size());
            assertEquals(200, values2.get(0).intValue());
        }

        @Test
        void loggingAnIntPairLeavesItsSumAvailable() {
            IntTuple2 tuple = IntTuple.of(10, 20);
            StringBuilder log = new StringBuilder();

            // Accept for logging
            tuple.accept(t -> log.append("Processing: ").append(t._1).append(", ").append(t._2));

            // Map for calculation
            Integer sum = tuple.map(t -> t._1 + t._2);

            assertEquals("Processing: 10, 20", log.toString());
            assertEquals(30, sum);
        }

        @Test
        void collectingAnIntTripleLeavesItsSumAvailable() {
            IntTuple3 tuple = IntTuple.of(1, 2, 3);
            List<Integer> values = new ArrayList<>();

            tuple.accept(t -> {
                values.add(t._1);
                values.add(t._2);
                values.add(t._3);
            });

            Integer sum = tuple.map(t -> t._1 + t._2 + t._3);

            assertEquals(3, values.size());
            assertEquals(6, sum.intValue());
        }

        @Test
        void collectingAFloatPairLeavesItsSumAvailable() {
            FloatTuple2 tuple = FloatTuple.of(5.0f, 10.0f);
            final List<Float> collected = new ArrayList<>();

            tuple.accept(t -> {
                collected.add(t._1);
                collected.add(t._2);
            });

            Float sum = tuple.map(t -> t._1 + t._2);

            assertEquals(2, collected.size());
            assertEquals(15.0f, sum, 0.001f);
        }

        @Test
        void acceptPropagatesDivisionByZero() {
            IntTuple2 tuple = IntTuple.of(10, 0);

            assertThrows(ArithmeticException.class, () -> {
                tuple.accept(t -> {
                    @SuppressWarnings("unused")
                    int result = t._1 / t._2; // Division by zero
                });
            });
        }

        @Test
        void acceptPropagatesTheActionsIllegalArgumentException() {
            FloatTuple2 tuple = FloatTuple.of(1.0f, 2.0f);

            assertThrows(IllegalArgumentException.class, () -> {
                tuple.accept(t -> {
                    if (t._1 > 0) {
                        throw new IllegalArgumentException("Test exception");
                    }
                });
            });
        }
    }

    @Nested
    class MapTests {

        @Test
        void mapAcceptsASupertypeInputAndACovariantResult() {
            IntTuple.IntTuple2 tuple = IntTuple.of(10, 20);
            Throwables.Function<IntTuple.IntTuple2, String, RuntimeException> fn = t -> t._1 + ":" + t._2;

            CharSequence result = tuple.<CharSequence, RuntimeException> map(fn);

            assertEquals("10:20", result);

            Throwables.Function<PrimitiveTuple<?>, String, RuntimeException> superFn = t -> "arity=" + t.arity();
            CharSequence superResult = tuple.<CharSequence, RuntimeException> map(superFn);

            assertEquals("arity=2", superResult);
        }

        @ParameterizedTest
        @CsvSource({ "1, 2, 3, 6", "-10, 0, 10, 0" })
        void mapReturnsTheBoxedSumOfAllIntFields(int first, int second, int third, int expected) {
            IntTuple3 tuple = IntTuple.of(first, second, third);
            Integer sum = tuple.map(t -> t._1 + t._2 + t._3);
            assertEquals(expected, sum);
        }

        @ParameterizedTest
        @ValueSource(ints = { Integer.MIN_VALUE, Integer.MAX_VALUE })
        void mapCanWidenBothIntFieldsBeforeAdding(int value) {
            IntTuple2 tuple = IntTuple.of(value, value);
            Long sum = tuple.map(t -> (long) t._1 + (long) t._2);
            assertEquals(2L * value, sum.longValue());
        }

        @Test
        void mapReturnsTheSumOfAnIntPair() {
            IntTuple2 tuple = IntTuple.of(3, 4);
            Integer sum = tuple.map(t -> t._1 + t._2);
            assertEquals(7, sum.intValue());
        }

        @Test
        void mapSumsNegativeIntFields() {
            IntTuple2 tuple = IntTuple.of(-10, -20);

            Integer sum = tuple.map(t -> t._1 + t._2);

            assertEquals(-30, sum);
        }

        @Test
        void mapTestsWhetherAnIntSumExceedsTheThreshold() {
            IntTuple2 tuple = IntTuple.of(10, 20);

            Boolean result = tuple.map(t -> t._1 + t._2 > 25);

            assertTrue(result);
        }

        @Test
        void mapJoinsIntFieldsWithAComma() {
            IntTuple2 tuple = IntTuple.of(10, 20);
            String result = tuple.map(t -> t._1 + "," + t._2);
            assertEquals("10,20", result);
        }

        @Test
        void mapFormatsAnIntSum() {
            IntTuple2 tuple = IntTuple.of(5, 10);
            String result = tuple.map(t -> "Sum: " + (t._1 + t._2));
            assertEquals("Sum: 15", result);
        }

        @Test
        void mapLabelsBothIntFields() {
            IntTuple2 tuple = IntTuple.of(10, 20);

            String result = tuple.map(t -> "Values: " + t._1 + ", " + t._2);

            assertEquals("Values: 10, 20", result);
        }

        @Test
        void mapComputesTheDistanceOfAnIntPoint() {
            IntTuple2 tuple = IntTuple.of(3, 4);

            Double distance = tuple.map(t -> Math.sqrt(t._1 * t._1 + t._2 * t._2));

            assertEquals(5.0, distance, 0.001);
        }

        @Test
        void mapUnboxesTheSumOfAnIntTriple() {
            IntTuple3 tuple = IntTuple.of(1, 2, 3);
            int result = tuple.map(t -> t._1 + t._2 + t._3);
            assertEquals(6, result);
        }

        @Test
        void mapAveragesIntFieldsAsDoubles() {
            IntTuple3 tuple = IntTuple.of(2, 3, 4);
            Double average = tuple.map(t -> (t._1 + t._2 + t._3) / 3.0);
            assertEquals(3.0, average.doubleValue(), 0.0001);
        }

        @Test
        void mapFormatsTheSumAndProductOfAnIntTriple() {
            IntTuple3 tuple = IntTuple.of(1, 2, 3);
            String result = tuple.map(t -> {
                int sum = t._1 + t._2 + t._3;
                int product = t._1 * t._2 * t._3;
                return "sum=" + sum + ",product=" + product;
            });
            assertEquals("sum=6,product=6", result);
        }

        @Test
        void mapFormatsRgbComponentsAsHex() {
            IntTuple3 tuple = IntTuple.of(255, 128, 0);

            String hexColor = tuple.map(t -> String.format(java.util.Locale.ROOT, "#%02X%02X%02X", t._1, t._2, t._3));

            assertEquals("#FF8000", hexColor);
        }

        @Test
        void mapFormatsALongSum() {
            LongTuple2 tuple = LongTuple.of(100L, 200L);

            String result = tuple.map(t -> "Sum: " + (t._1 + t._2));

            assertEquals("Sum: 300", result);
        }

        @Test
        void mapComparesLongFields() {
            LongTuple2 tuple = LongTuple.of(100L, 200L);
            Boolean result = tuple.map(t -> t._1 < t._2);
            assertTrue(result);
        }

        @Test
        void mapUnboxesALongSum() {
            LongTuple2 tuple = LongTuple.of(100L, 200L);
            long result = tuple.map(t -> t._1 + t._2);
            assertEquals(300L, result);
        }

        @Test
        void mapReadsTheFirstLongAtTheUpperLimit() {
            LongTuple2 tuple = LongTuple.of(Long.MAX_VALUE, 1L);
            Long max = tuple.map(t -> t._1);
            assertEquals(Long.MAX_VALUE, max.longValue());
        }

        @Test
        void mapMultipliesFloatFields() {
            FloatTuple2 tuple = FloatTuple.of(3.0f, 4.0f);
            float result = tuple.map((t) -> t._1 * t._2);
            assertEquals(12.0f, result);
        }

        @Test
        void mapCollectsFloatFieldsIntoAList() {
            FloatTuple2 tuple = FloatTuple.of(10.0f, 20.0f);
            List<Float> result = tuple.map(t -> {
                List<Float> list = new ArrayList<>();
                list.add(t._1);
                list.add(t._2);
                return list;
            });

            assertNotNull(result);
            assertEquals(2, result.size());
            assertEquals(10.0f, result.get(0), 0.001f);
            assertEquals(20.0f, result.get(1), 0.001f);
        }

        @Test
        void mapLabelsBothFloatFields() {
            FloatTuple2 tuple = FloatTuple.of(3.0f, 4.0f);
            String result = tuple.map(t -> "Values: " + t._1 + ", " + t._2);

            assertEquals("Values: 3.0, 4.0", result);
        }

        @Test
        void mapAveragesFloatFieldsAsDoubles() {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            double result = tuple.map(t -> (t._1 + t._2 + t._3) / 3.0);
            assertEquals(2.0, result, 0.001);
        }

        @Test
        void mapCanReadEveryFloatFieldAtAritiesOneThroughThree() {
            FloatTuple1 tuple1 = FloatTuple.of(5.0f);
            FloatTuple2 tuple2 = FloatTuple.of(5.0f, 10.0f);
            FloatTuple3 tuple3 = FloatTuple.of(5.0f, 10.0f, 15.0f);

            assertEquals(1, tuple1.arity());
            assertEquals(2, tuple2.arity());
            assertEquals(3, tuple3.arity());

            Float sum1 = tuple1.map(t -> t._1);
            Float sum2 = tuple2.map(t -> t._1 + t._2);
            Float sum3 = tuple3.map(t -> t._1 + t._2 + t._3);

            assertEquals(5.0f, sum1, 0.001f);
            assertEquals(15.0f, sum2, 0.001f);
            assertEquals(30.0f, sum3, 0.001f);
        }

        @Test
        void mapComputesAreaFromDoubleDimensions() {
            DoubleTuple2 tuple = DoubleTuple.of(10.5, 20.3);

            Double area = tuple.map(t -> t._1 * t._2);

            assertEquals(213.15, area, 0.001);
        }

        @Test
        void mapAddsFractionalDoubleFields() {
            DoubleTuple2 tuple = DoubleTuple.of(2.5, 3.5);
            double result = tuple.map(t -> t._1 + t._2);
            assertEquals(6.0, result);
        }

        @Test
        void mapTruncatesTheSumOfDoubleFields() {
            DoubleTuple2 tuple = DoubleTuple.of(5.7, 3.2);
            Integer result = tuple.map(t -> (int) (t._1 + t._2));
            assertEquals(8, result.intValue());
        }

        @Test
        void mapComputesTheUnboxedDistanceOfADoublePoint() {
            DoubleTuple2 tuple = DoubleTuple.of(3.0, 4.0);
            Double distance = tuple.map(t -> Math.sqrt(t._1 * t._1 + t._2 * t._2));
            assertEquals(5.0, distance.doubleValue(), 0.0001);
        }

        @Test
        void mapComputesTheBoxedDistanceOfADoublePoint() {
            DoubleTuple2 tuple = DoubleTuple.of(3.0, 4.0);
            Double distance = tuple.map(t -> Math.sqrt(t._1 * t._1 + t._2 * t._2));

            assertEquals(5.0, distance, 0.001);
        }

        @Test
        void mapTestsWhetherEveryDoubleFieldIsPositive() {
            DoubleTuple3 tuple = DoubleTuple.of(1.0, 2.0, 3.0);
            boolean result = tuple.map(t -> t._1 > 0 && t._2 > 0 && t._3 > 0);
            assertTrue(result);
        }

        @Test
        void mapSumsAllThreeDoubleFields() {
            DoubleTuple3 tuple = DoubleTuple.of(1.0, 2.0, 3.0);
            Double sum = tuple.map(t -> t._1 + t._2 + t._3);

            assertEquals(6.0, sum, 0.001);
        }

        @Test
        void mapReturnsInfinityWhenTwoMaximumDoublesAreAdded() {
            DoubleTuple2 tuple = DoubleTuple.of(Double.MAX_VALUE, Double.MAX_VALUE);
            Double sum = tuple.map(t -> t._1 + t._2);
            assertEquals(Double.POSITIVE_INFINITY, sum.doubleValue(), 0.0001);
        }

        @Test
        void mapReturnsTheSumOfTwoMinimumPositiveDoubles() {
            DoubleTuple2 tuple = DoubleTuple.of(Double.MIN_VALUE, Double.MIN_VALUE);
            Double sum = tuple.map(t -> t._1 + t._2);
            assertNotNull(sum);
            assertEquals(2 * Double.MIN_VALUE, sum.doubleValue());
        }

        @Test
        void mapReturnsBoxedFloatAndDoubleSums() {
            FloatTuple2 floatTuple = FloatTuple.of(1.5f, 2.5f);
            DoubleTuple2 doubleTuple = DoubleTuple.of(1.5, 2.5);

            Float floatSum = floatTuple.map(t -> t._1 + t._2);
            Double doubleSum = doubleTuple.map(t -> t._1 + t._2);

            assertEquals(4.0f, floatSum, 0.001f);
            assertEquals(4.0, doubleSum, 0.001);
        }

        @Test
        void mapUnboxesFloatAndDoubleSums() {
            FloatTuple2 floatTuple = FloatTuple.of(1.5f, 2.5f);
            DoubleTuple2 doubleTuple = DoubleTuple.of(1.5, 2.5);

            float floatResult = floatTuple.map(t -> t._1 + t._2);
            double doubleResult = doubleTuple.map(t -> t._1 + t._2);

            assertEquals(4.0f, floatResult, 0.001f);
            assertEquals(4.0, doubleResult);
        }

        @Test
        void mapUnboxesIntAndLongSums() {
            IntTuple2 intTuple = IntTuple.of(10, 20);
            LongTuple2 longTuple = LongTuple.of(100L, 200L);

            int intSum = intTuple.map(t -> t._1 + t._2);
            long longSum = longTuple.map(t -> t._1 + t._2);

            assertEquals(30, intSum);
            assertEquals(300L, longSum);
        }

        @Test
        void mapFormatsSumsByFamilyForPairsOfTheSameArity() {
            IntTuple.IntTuple2 intTuple = IntTuple.of(10, 20);
            LongTuple.LongTuple2 longTuple = LongTuple.of(100L, 200L);
            DoubleTuple.DoubleTuple2 doubleTuple = DoubleTuple.of(1.5, 2.5);

            assertEquals(2, intTuple.arity());
            assertEquals(2, longTuple.arity());
            assertEquals(2, doubleTuple.arity());

            String intResult = intTuple.map(t -> "int: " + (t._1 + t._2));
            String longResult = longTuple.map(t -> "long: " + (t._1 + t._2));
            String doubleResult = doubleTuple.map(t -> "double: " + (t._1 + t._2));

            assertEquals("int: 30", intResult);
            assertEquals("long: 300", longResult);
            assertEquals("double: 4.0", doubleResult);
        }

        @Test
        void mapCanCollectFieldsWhileComputingTheSum() {
            IntTuple2 tuple = IntTuple.of(10, 20);
            List<Integer> values = new ArrayList<>();

            Integer sum = tuple.map(t -> {
                values.add(t._1);
                values.add(t._2);
                return t._1 + t._2;
            });

            assertEquals(30, sum.intValue());
            assertEquals(2, values.size());
        }

        @Test
        void independentMappersReadEachIntFieldAndTheirSum() {
            IntTuple2 tuple = IntTuple.of(5, 10);

            String result1 = tuple.map(t -> "First: " + t._1);
            String result2 = tuple.map(t -> "Second: " + t._2);
            String result3 = tuple.map(t -> "Sum: " + (t._1 + t._2));

            assertEquals("First: 5", result1);
            assertEquals("Second: 10", result2);
            assertEquals("Sum: 15", result3);
        }

        @Test
        void laterMapperCanFormatAnEarlierDistance() {
            IntTuple2 tuple = IntTuple.of(3, 4);

            // Calculate Pythagorean distance
            Double distance = tuple.map(t -> Math.sqrt(t._1 * t._1 + t._2 * t._2));

            // Map again to format
            String formatted = tuple.map(t -> String.format(java.util.Locale.ROOT, "Distance from (%d,%d) is %.1f", t._1, t._2, distance));

            assertEquals("Distance from (3,4) is 5.0", formatted);
        }

        @Test
        void mapReturnsTextProductAndDistanceFromOneIntPair() {
            IntTuple.IntTuple2 tuple = IntTuple.of(3, 4);

            String result = tuple.map(t -> "Sum: " + (t._1 + t._2));
            assertEquals("Sum: 7", result);

            Integer product = tuple.map(t -> t._1 * t._2);
            assertEquals(12, product);

            Double distance = tuple.map(t -> Math.sqrt(t._1 * t._1 + t._2 * t._2));
            assertEquals(5.0, distance, 0.001);
        }

        @Test
        void independentMappersComputeSumProductAndAverage() {
            IntTuple2 tuple = IntTuple.of(3, 4);

            Integer sum = tuple.map(t -> t._1 + t._2);
            Integer product = tuple.map(t -> t._1 * t._2);
            Double average = tuple.map(t -> (t._1 + t._2) / 2.0);

            assertEquals(7, sum.intValue());
            assertEquals(12, product.intValue());
            assertEquals(3.5, average.doubleValue(), 0.0001);
        }

        @Test
        void mapFormatsAndSumsALongTriple() {
            LongTuple.LongTuple3 tuple = LongTuple.of(100L, 200L, 300L);

            String result = tuple.map(t -> String.format(java.util.Locale.ROOT, "Values: %d, %d, %d", t._1, t._2, t._3));
            assertEquals("Values: 100, 200, 300", result);

            Long sum = tuple.map(t -> t._1 + t._2 + t._3);
            assertEquals(600L, sum);
        }

        @Test
        void independentMappersMultiplyDivideAndCompareDoubleFields() {
            DoubleTuple2 tuple = DoubleTuple.of(3.0, 4.0);

            Double product = tuple.map(t -> t._1 * t._2);
            assertEquals(12.0, product, 0.001);

            Double division = tuple.map(t -> t._2 / t._1);
            assertEquals(4.0 / 3.0, division, 0.001);

            Boolean comparison = tuple.map(t -> t._1 < t._2);
            assertTrue(comparison);
        }

        @Test
        void mapComputesAverageAndSignOfADoublePair() {
            DoubleTuple.DoubleTuple2 tuple = DoubleTuple.of(1.5, 2.5);

            Double average = tuple.map(t -> (t._1 + t._2) / 2.0);
            assertEquals(2.0, average, 0.001);

            Boolean allPositive = tuple.map(t -> t._1 > 0 && t._2 > 0);
            assertTrue(allPositive);
        }

        @Test
        void conditionalMapperMayReturnNull() {
            IntTuple2 tuple = IntTuple.of(0, 0);

            String result = tuple.map(t -> t._1 == 0 ? null : "Non-zero");

            assertNull(result);
        }

        @Test
        void unconditionalMapperMayReturnNull() {
            FloatTuple2 tuple = FloatTuple.of(1.0f, 2.0f);
            Object result = tuple.map(t -> null);

            assertNull(result);
        }

        @Test
        void mapPropagatesDivisionByZero() {
            IntTuple2 tuple = IntTuple.of(10, 0);

            assertThrows(ArithmeticException.class, () -> tuple.map(t -> t._1 / t._2));
        }

        @Test
        void mapPropagatesTheMappersArithmeticException() {
            FloatTuple2 tuple = FloatTuple.of(1.0f, 2.0f);

            assertThrows(ArithmeticException.class, () -> {
                tuple.map(t -> {
                    if (t._1 > 0) {
                        throw new ArithmeticException("Test exception");
                    }
                    return 0;
                });
            });
        }
    }

    @Nested
    class FilterTests {

        @Test
        void falsePredicateProducesAnEmptyOptional() {
            IntTuple2 tuple = IntTuple.of(10, 20);

            Optional<IntTuple2> result = tuple.filter(t -> false);

            assertFalse(result.isPresent());
        }

        @Test
        void truePredicateKeepsTheTuple() {
            IntTuple2 tuple = IntTuple.of(10, 20);

            Optional<IntTuple2> result = tuple.filter(t -> true);

            assertTrue(result.isPresent());
            assertEquals(tuple, result.get());
        }

        @Test
        void filterRetainsBothPositiveIntFields() {
            IntTuple2 tuple = IntTuple.of(5, 10);
            Optional<IntTuple2> result = tuple.filter(t -> t._1 > 0 && t._2 > 0);

            assertTrue(result.isPresent());
            assertEquals(5, result.get()._1);
            assertEquals(10, result.get()._2);
        }

        @Test
        void filterReturnsAnEqualIntPairWhenBothFieldsArePositive() {
            IntTuple2 tuple = IntTuple.of(5, 10);
            Optional<IntTuple2> result = tuple.filter(t -> t._1 > 0 && t._2 > 0);
            assertTrue(result.isPresent());
            assertEquals(tuple, result.get());
        }

        @Test
        void positivePairFilterPreservesIdentityAndRejectsMixedSigns() {
            IntTuple.IntTuple2 positivesTuple = IntTuple.of(5, 10);
            IntTuple.IntTuple2 mixedTuple = IntTuple.of(-5, 10);

            Optional<IntTuple.IntTuple2> positiveResult = positivesTuple.filter(t -> t._1 > 0 && t._2 > 0);
            Optional<IntTuple.IntTuple2> mixedResult = mixedTuple.filter(t -> t._1 > 0 && t._2 > 0);

            assertTrue(positiveResult.isPresent());
            assertFalse(mixedResult.isPresent());

            assertSame(positivesTuple, positiveResult.get());
        }

        @Test
        void filterRejectsAPositiveFirstIntWhenANegativeIsRequired() {
            IntTuple2 tuple = IntTuple.of(5, 10);
            Optional<IntTuple2> result = tuple.filter(t -> t._1 < 0);
            assertFalse(result.isPresent());
        }

        @Test
        void filterRejectsAPairWithTheFirstIntBelowTheThreshold() {
            IntTuple2 tuple = IntTuple.of(5, 10);
            Optional<IntTuple2> result = tuple.filter(t -> t._1 > 10);

            assertFalse(result.isPresent());
        }

        @Test
        void filterPreservesAnIntPairAboveTheSumThreshold() {
            IntTuple2 tuple = IntTuple.of(10, 20);

            Optional<IntTuple2> result = tuple.filter(t -> t._1 + t._2 > 25);

            assertTrue(result.isPresent());
            assertEquals(tuple, result.get());
        }

        @Test
        void filterRejectsAnIntPairBelowTheSumThreshold() {
            IntTuple2 tuple = IntTuple.of(5, 10);

            Optional<IntTuple2> result = tuple.filter(t -> t._1 + t._2 > 100);

            assertFalse(result.isPresent());
        }

        @Test
        void filterAcceptsOppositeSignsInOrder() {
            IntTuple2 tuple = IntTuple.of(-5, 10);
            Optional<IntTuple2> result = tuple.filter(t -> t._1 < 0 && t._2 > 0);

            assertTrue(result.isPresent());
        }

        @Test
        void filterRetainsBothNegativeIntFields() {
            IntTuple2 tuple = IntTuple.of(-5, -10);
            Optional<IntTuple2> result = tuple.filter(t -> t._1 < 0 && t._2 < 0);

            assertTrue(result.isPresent());
            assertEquals(-5, result.get()._1);
            assertEquals(-10, result.get()._2);
        }

        @Test
        void filterRejectsANegativePairWhenTheFirstIntMustBePositive() {
            IntTuple2 tuple = IntTuple.of(-5, -10);

            Optional<IntTuple2> result = tuple.filter(t -> t._1 > 0);

            assertFalse(result.isPresent());
        }

        @Test
        void filterRejectsAPositivePairWhenEitherFieldMustBeNegative() {
            IntTuple2 tuple = IntTuple.of(5, 10);
            Optional<IntTuple2> negative = tuple.filter(t -> t._1 < 0 || t._2 < 0);
            assertFalse(negative.isPresent());
        }

        @Test
        void filterChecksBothOrderAndTotalOfAnIntTriple() {
            IntTuple3 tuple = IntTuple.of(10, 20, 30);

            Optional<IntTuple3> result = tuple.filter(t -> t._1 < t._2 && t._2 < t._3 && (t._1 + t._2 + t._3) == 60);

            assertTrue(result.isPresent());
        }

        @Test
        void filterRecognizesThreeEvenInts() {
            IntTuple3 tuple = IntTuple.of(2, 4, 6);
            Optional<IntTuple3> result = tuple.filter(t -> t._1 % 2 == 0 && t._2 % 2 == 0 && t._3 % 2 == 0);

            assertTrue(result.isPresent());
        }

        @Test
        void filterRejectsAPositiveSumWhenANegativeIsRequired() {
            IntTuple3 tuple = IntTuple.of(1, 2, 3);
            Optional<IntTuple3> result = tuple.filter(t -> t._1 + t._2 + t._3 < 0);
            assertFalse(result.isPresent());
        }

        @Test
        void matchingExactSumRetainsAllThreeIntFields() {
            IntTuple3 tuple = IntTuple.of(1, 2, 3);
            Optional<IntTuple3> result = tuple.filter(t -> t._1 + t._2 + t._3 == 6);

            assertTrue(result.isPresent());
            assertEquals(1, result.get()._1);
            assertEquals(2, result.get()._2);
            assertEquals(3, result.get()._3);
        }

        @Test
        void nonmatchingExactSumReturnsAnEmptyOptional() {
            IntTuple3 tuple = IntTuple.of(1, 2, 3);
            Optional<IntTuple3> result = tuple.filter(t -> t._1 + t._2 + t._3 == 10);

            assertFalse(result.isPresent());
        }

        @Test
        void filterAcceptsAnIntTripleAboveTheSumThreshold() {
            IntTuple3 tuple = IntTuple.of(1, 2, 3);
            Optional<IntTuple3> result = tuple.filter(t -> t._1 + t._2 + t._3 > 5);
            assertTrue(result.isPresent());
        }

        @Test
        void filterAcceptsALargeLongSum() {
            LongTuple2 tuple = LongTuple.of(1000L, 2000L);

            Optional<LongTuple2> result = tuple.filter(t -> t._1 + t._2 > 2500L);

            assertTrue(result.isPresent());
        }

        @Test
        void descendingOrderPredicateRejectsAscendingLongs() {
            LongTuple2 tuple = LongTuple.of(100L, 200L);
            Optional<LongTuple2> result = tuple.filter(t -> t._1 > t._2);
            assertFalse(result.isPresent());
        }

        @Test
        void ascendingOrderPredicateKeepsBothLongFields() {
            LongTuple2 tuple = LongTuple.of(100L, 200L);
            Optional<LongTuple2> result = tuple.filter(t -> t._1 < t._2);

            assertTrue(result.isPresent());
            assertEquals(100L, result.get()._1);
            assertEquals(200L, result.get()._2);
        }

        @Test
        void filterRejectsAPositiveFirstFloatWhenANegativeIsRequired() {
            FloatTuple2 tuple = FloatTuple.of(1.5f, 2.5f);
            Optional<FloatTuple2> result = tuple.filter(t -> t._1 < 0.0f);
            assertFalse(result.isPresent());
        }

        @Test
        void filterAcceptsAFirstFloatAboveOne() {
            FloatTuple2 tuple = FloatTuple.of(1.5f, 2.5f);
            Optional<FloatTuple2> result = tuple.filter(t -> t._1 > 1.0f);
            assertTrue(result.isPresent());
        }

        @Test
        void negativeFirstFieldFilterRejectsFiveAndTen() {
            FloatTuple2 tuple = FloatTuple.of(5.0f, 10.0f);
            Optional<FloatTuple2> result = tuple.filter(t -> t._1 < 0);

            assertFalse(result.isPresent());
        }

        @Test
        void positivePairFilterPreservesBothFloats() {
            FloatTuple2 tuple = FloatTuple.of(5.0f, 10.0f);
            Optional<FloatTuple2> result = tuple.filter(t -> t._1 > 0 && t._2 > 0);

            assertTrue(result.isPresent());
            assertEquals(tuple, result.get());
        }

        @Test
        void filterRejectsATripleWhoseFirstFloatIsBelowTen() {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            Optional<FloatTuple3> result = tuple.filter(t -> t._1 > 10.0f);
            assertFalse(result.isPresent());
        }

        @Test
        void filterAcceptsAFloatTripleWhoseSumExceedsFive() {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            Optional<FloatTuple3> result = tuple.filter(t -> t._1 + t._2 + t._3 > 5.0f);
            assertTrue(result.isPresent());
        }

        @Test
        void filterRejectsADoubleSumAboveTheExclusiveUpperBound() {
            DoubleTuple2 tuple = DoubleTuple.of(3.5, 4.5);
            Optional<DoubleTuple2> result = tuple.filter(t -> t._1 + t._2 < 5.0);
            assertFalse(result.isPresent());
        }

        @Test
        void filterKeepsBothDoublesWhenTheirSumExceedsTen() {
            DoubleTuple2 tuple = DoubleTuple.of(3.5, 7.5);
            Optional<DoubleTuple2> result = tuple.filter(t -> t._1 + t._2 > 10.0);

            assertTrue(result.isPresent());
            assertEquals(3.5, result.get()._1, 0.0001);
            assertEquals(7.5, result.get()._2, 0.0001);
        }

        @Test
        void filterRejectsADoubleSumBelowTen() {
            DoubleTuple2 tuple = DoubleTuple.of(3.5, 4.5);
            Optional<DoubleTuple2> result = tuple.filter(t -> t._1 + t._2 > 10.0);

            assertFalse(result.isPresent());
        }

        @Test
        void filterAcceptsAnExactDoubleSum() {
            DoubleTuple2 tuple = DoubleTuple.of(3.5, 4.5);
            Optional<DoubleTuple2> result = tuple.filter(t -> t._1 + t._2 == 8.0);
            assertTrue(result.isPresent());
        }

        @Test
        void coordinatesPassGeographicBoundsButFailRestrictedLatitude() {
            DoubleTuple2 coords = DoubleTuple.of(45.5, -122.6);

            Optional<DoubleTuple2> validCoords = coords.filter(t -> t._1 >= -90 && t._1 <= 90 && // valid latitude
                    t._2 >= -180 && t._2 <= 180 // valid longitude
            );

            assertTrue(validCoords.isPresent());

            Optional<DoubleTuple2> invalidCoords = coords.filter(t -> t._1 >= 0 && t._1 <= 45 // restricted latitude
            );

            assertFalse(invalidCoords.isPresent());
        }

        @Test
        void negativeFirstFieldFilterRejectsAPositiveDoubleTriple() {
            DoubleTuple3 tuple = DoubleTuple.of(1.0, 2.0, 3.0);
            Optional<DoubleTuple3> result = tuple.filter(t -> t._1 < 0);
            assertFalse(result.isPresent());
        }

        @Test
        void filterAcceptsThreePositiveDoubles() {
            DoubleTuple3 tuple = DoubleTuple.of(1.0, 2.0, 3.0);
            Optional<DoubleTuple3> result = tuple.filter(t -> t._1 > 0 && t._2 > 0 && t._3 > 0);
            assertTrue(result.isPresent());
        }

        @Test
        void coordinateFilterChecksLatitudeAndLongitudeInATriple() {
            DoubleTuple3 tuple = DoubleTuple.of(45.5, -122.6, 100.0);
            Optional<DoubleTuple3> result = tuple.filter(t -> t._1 >= -90 && t._1 <= 90 && // valid latitude
                    t._2 >= -180 && t._2 <= 180 // valid longitude
            );

            assertTrue(result.isPresent());
        }

        @ParameterizedTest
        @CsvSource({ "10, 20, 30, Sum is: 60", "1, 2, 3, Sum too small" })
        void filterMapsOnlySumsAboveFifty(int first, int second, int third, String expected) {
            IntTuple3 tuple = IntTuple.of(first, second, third);
            String result = tuple.filter(t -> t._1 + t._2 + t._3 > 50).map(t -> "Sum is: " + (t._1 + t._2 + t._3)).orElse("Sum too small");

            assertEquals(expected, result);
        }

        @ParameterizedTest
        @CsvSource({ "1.5, 2.7, true", "-1.5, -2.7, false" })
        void filterKeepsOnlyDoublePairsWithTwoPositiveFields(double first, double second, boolean expected) {
            DoubleTuple2 tuple = DoubleTuple.of(first, second);
            Optional<DoubleTuple2> result = tuple.filter(t -> t._1 > 0 && t._2 > 0);
            assertEquals(expected, result.isPresent());
        }

        @ParameterizedTest
        @CsvSource({ "1000, 2000, 3000, true", "1, 2, 3, false" })
        void filterKeepsOnlyLongTriplesWithAllFieldsAboveOneHundred(long first, long second, long third, boolean expected) {
            LongTuple3 tuple = LongTuple.of(first, second, third);
            Optional<LongTuple3> result = tuple.filter(t -> t._1 > 100 && t._2 > 100 && t._3 > 100);
            assertEquals(expected, result.isPresent());
        }

        @Test
        void independentPredicatesReadTheSameIntPair() {
            IntTuple2 tuple = IntTuple.of(5, 10);

            Optional<IntTuple2> filter1 = tuple.filter(t -> t._1 > 0);
            Optional<IntTuple2> filter2 = tuple.filter(t -> t._1 < 10);
            Optional<IntTuple2> filter3 = tuple.filter(t -> t._1 == 5 && t._2 == 10);

            assertTrue(filter1.isPresent());
            assertTrue(filter2.isPresent());
            assertTrue(filter3.isPresent());
        }

        @Test
        void consecutiveFiltersRetainAMatchingFloatTriple() {
            FloatTuple3 tuple = FloatTuple.of(10.0f, 20.0f, 30.0f);

            Optional<FloatTuple3> result = tuple.filter(t -> t._1 > 0).filter(t -> t._2 > 15).filter(t -> t._3 > 25);

            assertTrue(result.isPresent());
            assertEquals(tuple, result.get());
        }

        @Test
        void rejectedIntPairLeavesMappedDescriptionEmpty() {
            IntTuple.IntTuple2 tuple = IntTuple.of(1, 2);

            Optional<String> result = tuple.filter(t -> t._1 > 10) // This will fail
                    .map(t -> "Large values: " + t._1 + ", " + t._2);

            assertFalse(result.isPresent());
        }

        @Test
        void matchingFirstIntAllowsMappingThePairToItsSum() {
            IntTuple2 tuple = IntTuple.of(5, 10);
            Optional<Integer> result = tuple.filter(t -> t._1 > 0).map(t -> t._1 + t._2);

            assertTrue(result.isPresent());
            assertEquals(15, result.get().intValue());
        }

        @Test
        void rejectedFirstIntLeavesTheMappedSumEmpty() {
            IntTuple2 tuple = IntTuple.of(5, 10);
            Optional<Integer> result = tuple.filter(t -> t._1 > 10).map(t -> t._1 + t._2);

            assertFalse(result.isPresent());
        }

        @Test
        void positiveIntPairMapsToASumLabel() {
            IntTuple2 tuple = IntTuple.of(5, 10);
            Optional<String> result = tuple.filter(t -> t._1 > 0 && t._2 > 0).map(t -> "Sum: " + (t._1 + t._2));
            assertTrue(result.isPresent());
            assertEquals("Sum: 15", result.get());
        }

        @Test
        void rejectedIntPairLeavesTheMappedSumLabelEmpty() {
            IntTuple2 tuple = IntTuple.of(5, 10);
            Optional<String> result = tuple.filter(t -> t._1 < 0).map(t -> "Sum: " + (t._1 + t._2));
            assertFalse(result.isPresent());
        }

        @Test
        void passingIntTripleDeliversItsSumToTheConsumer() {
            IntTuple3 tuple = IntTuple.of(10, 20, 30);
            AtomicInteger result = new AtomicInteger(0);

            tuple.filter(t -> t._1 + t._2 + t._3 > 50).map(t -> t._1 + t._2 + t._3).ifPresent(sum -> result.set(sum));

            assertEquals(60, result.get());
        }

        @Test
        void orderedIntTripleExposesItsTotal() {
            IntTuple3 tuple = IntTuple.of(100, 200, 300);

            Optional<IntTuple3> filtered = tuple.filter(t -> t._1 < t._2 && t._2 < t._3);
            String result = filtered.isPresent() ? "Total: " + (filtered.get()._1 + filtered.get()._2 + filtered.get()._3) : "Invalid sequence";

            assertEquals("Total: 600", result);
        }

        @Test
        void positiveFloatPairMapsToADistance() {
            FloatTuple2 tuple = FloatTuple.of(3.0f, 4.0f);
            Optional<Float> result = tuple.filter(t -> t._1 > 0 && t._2 > 0).map(t -> (float) Math.sqrt(t._1 * t._1 + t._2 * t._2));
            assertTrue(result.isPresent());
            assertEquals(5.0f, result.get(), 0.001f);
        }

        @Test
        void passingFloatTripleMapsToItsSum() {
            FloatTuple3 tuple = FloatTuple.of(10.0f, 20.0f, 30.0f);

            Optional<Float> result = tuple.filter(t -> t._1 + t._2 + t._3 > 50).map(t -> t._1 + t._2 + t._3);

            assertTrue(result.isPresent());
            assertEquals(60.0f, result.get(), 0.001f);
        }

        @Test
        void rejectedFloatTripleLeavesTheMappedSumEmpty() {
            FloatTuple3 tuple = FloatTuple.of(10.0f, 20.0f, 30.0f);

            Optional<Float> result = tuple.filter(t -> t._1 + t._2 + t._3 > 100).map(t -> t._1 + t._2 + t._3);

            assertFalse(result.isPresent());
        }

        @Test
        void ascendingDoublePairMapsToItsSum() {
            DoubleTuple2 tuple = DoubleTuple.of(2.5, 3.5);
            Optional<Double> result = tuple.filter(t -> t._1 < t._2).map(t -> t._1 + t._2);
            assertTrue(result.isPresent());
            assertEquals(6.0, result.get());
        }

        @Test
        void passingDoubleTripleDeliversTheFormattedSum() {
            DoubleTuple3 tuple = DoubleTuple.of(1.0, 2.0, 3.0);

            Optional<String> result = tuple.filter(t -> t._1 + t._2 + t._3 > 5).map(t -> "Sum is: " + (t._1 + t._2 + t._3));

            result.ifPresent(s -> assertEquals("Sum is: 6.0", s));
            assertTrue(result.isPresent());
        }

        @Test
        void filterPropagatesDivisionByZero() {
            IntTuple2 tuple = IntTuple.of(10, 0);

            assertThrows(ArithmeticException.class, () -> tuple.filter(t -> t._1 / t._2 > 5));
        }

        @Test
        void filterPropagatesThePredicatesIllegalStateException() {
            FloatTuple2 tuple = FloatTuple.of(1.0f, 2.0f);

            assertThrows(IllegalStateException.class, () -> {
                tuple.filter(t -> {
                    if (t._1 > 0) {
                        throw new IllegalStateException("Test exception");
                    }
                    return true;
                });
            });
        }
    }

    @Nested
    class ToOptionalTests {

        @ParameterizedTest(name = "{0} {1}")
        @MethodSource("tuples")
        void toOptionalContainsTheOriginalTuple(String family, PrimitiveTuple<?> tuple) {
            Optional<? extends PrimitiveTuple<?>> result = tuple.toOptional();
            assertTrue(result.isPresent());
            assertEquals(tuple, result.get());
            assertSame(tuple, result.get());
        }

        static Stream<Arguments> tuples() {
            return Stream.of(Arguments.of("int", IntTuple.of(1)), Arguments.of("int", IntTuple.of(1, 2)), Arguments.of("int", IntTuple.of(10, 20)),
                    Arguments.of("int", IntTuple.of(1, 2, 3)), Arguments.of("long", LongTuple.of(1L, 2L)), Arguments.of("long", LongTuple.of(100L, 200L)),
                    Arguments.of("long", LongTuple.of(1L, 2L, 3L)), Arguments.of("float", FloatTuple.of(1.0f, 2.0f)),
                    Arguments.of("float", FloatTuple.of(1.0f, 2.0f, 3.0f)), Arguments.of("double", DoubleTuple.of(1.0, 2.0)),
                    Arguments.of("double", DoubleTuple.of(1.5, 2.5)), Arguments.of("double", DoubleTuple.of(1.0, 2.0, 3.0)));
        }

        @ParameterizedTest
        @CsvSource({ "1, 2", "0, 0", "-1, -2" })
        void toOptionalRetainsBothIntFields(int first, int second) {
            IntTuple2 tuple = IntTuple.of(first, second);
            Optional<IntTuple2> optional = tuple.toOptional();
            assertTrue(optional.isPresent());
            assertEquals(first, optional.get()._1);
            assertEquals(second, optional.get()._2);
        }

        @Test
        void toOptionalPreservesSingletonIdentityAndValue() {
            IntTuple.IntTuple1 tuple = IntTuple.of(42);

            Optional<IntTuple.IntTuple1> optional = tuple.toOptional();

            assertTrue(optional.isPresent());
            assertSame(tuple, optional.get());
            assertEquals(42, optional.get()._1);
        }

        @Test
        void toOptionalRetainsAllThreeIntFields() {
            IntTuple3 tuple = IntTuple.of(1, 2, 3);
            Optional<IntTuple3> optional = tuple.toOptional();

            assertTrue(optional.isPresent());
            assertEquals(1, optional.get()._1);
            assertEquals(2, optional.get()._2);
            assertEquals(3, optional.get()._3);
        }

        @Test
        void toOptionalPreservesLongPairIdentityAndFields() {
            LongTuple.LongTuple2 tuple = LongTuple.of(100L, 200L);

            Optional<LongTuple.LongTuple2> optional = tuple.toOptional();

            assertTrue(optional.isPresent());
            assertSame(tuple, optional.get());
            assertEquals(100L, optional.get()._1);
            assertEquals(200L, optional.get()._2);
        }

        @Test
        void toOptionalRetainsBothLongExtrema() {
            LongTuple2 tuple = LongTuple.of(Long.MAX_VALUE, Long.MIN_VALUE);
            Optional<LongTuple2> optional = tuple.toOptional();

            assertTrue(optional.isPresent());
            assertEquals(Long.MAX_VALUE, optional.get()._1);
            assertEquals(Long.MIN_VALUE, optional.get()._2);
        }

        @Test
        void toOptionalRetainsBothFractionalDoubleFields() {
            DoubleTuple2 tuple = DoubleTuple.of(1.5, 2.5);
            Optional<DoubleTuple2> optional = tuple.toOptional();

            assertTrue(optional.isPresent());
            assertEquals(1.5, optional.get()._1, 0.0001);
            assertEquals(2.5, optional.get()._2, 0.0001);
        }

        @Test
        void toOptionalPreservesDoubleTripleIdentityAndFields() {
            DoubleTuple.DoubleTuple3 tuple = DoubleTuple.of(1.1, 2.2, 3.3);

            Optional<DoubleTuple.DoubleTuple3> optional = tuple.toOptional();

            assertTrue(optional.isPresent());
            assertSame(tuple, optional.get());
            assertEquals(1.1, optional.get()._1, 0.001);
            assertEquals(2.2, optional.get()._2, 0.001);
            assertEquals(3.3, optional.get()._3, 0.001);
        }

        @Test
        void repeatedCallsReturnEqualContents() {
            IntTuple2 tuple = IntTuple.of(10, 20);

            Optional<IntTuple2> result1 = tuple.toOptional();
            Optional<IntTuple2> result2 = tuple.toOptional();

            assertEquals(result1.get(), result2.get());
        }

        @Test
        void presentIntPairTakesPrecedenceOverTheFallback() {
            IntTuple2 tuple = IntTuple.of(10, 20);

            IntTuple2 result = tuple.toOptional().orElse(IntTuple.of(0, 0));

            assertEquals(tuple, result);
        }

        @Test
        void rejectedDoubleSingletonUsesTheFallback() {
            DoubleTuple1 tuple = DoubleTuple.of(42.0);

            DoubleTuple1 result = tuple.toOptional().filter(t -> t._1 > 100).orElse(DoubleTuple.of(0.0));

            assertEquals(0.0, result._1, 0.001);
        }

        @Test
        void ifPresentRunsForADoublePair() {
            DoubleTuple2 tuple = DoubleTuple.of(3.14, 2.71);
            AtomicBoolean executed = new AtomicBoolean(false);

            tuple.toOptional().ifPresent(t -> executed.set(true));

            assertTrue(executed.get());
        }

        @Test
        void ifPresentExposesBothFloatFieldsInOrder() {
            FloatTuple2 tuple = FloatTuple.of(3.14f, 2.71f);
            final List<Float> values = new ArrayList<>();

            tuple.toOptional().ifPresent(t -> {
                values.add(t._1);
                values.add(t._2);
            });

            assertEquals(2, values.size());
            assertEquals(3.14f, values.get(0), 0.001f);
            assertEquals(2.71f, values.get(1), 0.001f);
        }

        @Test
        void filterKeepsThePairWhenTheFirstIntExceedsFive() {
            IntTuple2 tuple = IntTuple.of(10, 20);

            Optional<IntTuple2> result = tuple.toOptional().filter(t -> t._1 > 5);

            assertTrue(result.isPresent());
        }

        @Test
        void filterKeepsBothPositiveIntFields() {
            IntTuple2 tuple = IntTuple.of(5, 10);
            Optional<IntTuple2> optional = tuple.toOptional();
            Optional<IntTuple2> filtered = optional.filter(t -> t._1 > 0 && t._2 > 0);

            assertTrue(filtered.isPresent());
            assertEquals(5, filtered.get()._1);
            assertEquals(10, filtered.get()._2);
        }

        @Test
        void filterAndMapDescribeTheFirstPositiveInt() {
            IntTuple2 tuple = IntTuple.of(5, 10);

            String result = tuple.toOptional().filter(t -> t._1 > 0).map(t -> "Positive: " + t._1).orElse("Not positive");

            assertEquals("Positive: 5", result);
        }

        @Test
        void mapFormatsAllThreeIntCoordinates() {
            IntTuple3 tuple = IntTuple.of(10, 20, 30);

            String result = tuple.toOptional().map(t -> "Coordinates: " + t._1 + ", " + t._2 + ", " + t._3).orElse("No coordinates");

            assertEquals("Coordinates: 10, 20, 30", result);
        }

        @Test
        void filterAndMapFormatTheProductOfThreeInts() {
            IntTuple3 tuple = IntTuple.of(1, 2, 3);
            String result = tuple.toOptional().filter(t -> t._1 + t._2 + t._3 > 5).map(t -> "Product: " + (t._1 * t._2 * t._3)).orElse("Not valid");
            assertEquals("Product: 6", result);
        }

        @Test
        void filterAndMapFormatTheAverageOfThreeFloats() {
            FloatTuple3 tuple = FloatTuple.of(1.0f, 2.0f, 3.0f);
            String result = tuple.toOptional().filter(t -> t._1 + t._2 + t._3 > 5).map(t -> "Average: " + ((t._1 + t._2 + t._3) / 3.0f)).orElse("Not valid");
            assertEquals("Average: 2.0", result);
        }

        @Test
        void filterAndMapFormatPositiveFloatCoordinates() {
            FloatTuple3 coords = FloatTuple.of(10.0f, 20.0f, 30.0f);

            String description = coords.toOptional()
                    .filter(t -> t._1 > 0 && t._2 > 0 && t._3 > 0)
                    .map(t -> String.format(java.util.Locale.ROOT, "Coordinates: (%.1f, %.1f, %.1f)", t._1, t._2, t._3))
                    .orElse("Invalid coordinates");

            assertEquals("Coordinates: (10.0, 20.0, 30.0)", description);
        }

        @Test
        void filterAndMapFormatTheSumOfThreeDoubles() {
            DoubleTuple3 tuple = DoubleTuple.of(10.0, 20.0, 30.0);

            String result = tuple.toOptional().filter(t -> t._1 > 0).map(t -> "Sum: " + (t._1 + t._2 + t._3)).orElse("Invalid");

            assertEquals("Sum: 60.0", result);
        }

        @Test
        void filterAndMapAverageThreePositiveDoubles() {
            DoubleTuple3 tuple = DoubleTuple.of(1.0, 2.0, 3.0);
            Double result = tuple.toOptional().filter(t -> t._1 > 0 && t._2 > 0 && t._3 > 0).map(t -> (t._1 + t._2 + t._3) / 3.0).orElse(0.0);
            assertEquals(2.0, result);
        }
    }

    @Nested
    class TypeHierarchyTests {

        @Test
        void baseIsSealedToBuiltInFamilies() {
            assertTrue(PrimitiveTuple.class.isSealed(), "PrimitiveTuple should be sealed");
            assertTrue(Modifier.isAbstract(PrimitiveTuple.class.getModifiers()), "PrimitiveTuple should be abstract");

            final Class<?>[] actualPermittedTypes = PrimitiveTuple.class.getPermittedSubclasses();
            final Class<?>[] expectedPermittedTypes = { BooleanTuple.class, ByteTuple.class, CharTuple.class, DoubleTuple.class, FloatTuple.class,
                    IntTuple.class, LongTuple.class, ShortTuple.class };

            assertEquals(expectedPermittedTypes.length, actualPermittedTypes.length);
            assertEquals(Set.of(expectedPermittedTypes), Set.of(actualPermittedTypes));

            for (final Class<?> permittedType : expectedPermittedTypes) {
                assertTrue(PrimitiveTuple.class.isAssignableFrom(permittedType));
                assertTrue(permittedType.isSealed(), permittedType.getSimpleName() + " should be sealed");
            }
        }

        @Test
        void familiesAreSealedToBuiltInArities() {
            assertSealedTupleFamily(BooleanTuple.class, BooleanTuple.BooleanTuple0.class, BooleanTuple.BooleanTuple1.class, BooleanTuple.BooleanTuple2.class,
                    BooleanTuple.BooleanTuple3.class, BooleanTuple.BooleanTuple4.class, BooleanTuple.BooleanTuple5.class, BooleanTuple.BooleanTuple6.class,
                    BooleanTuple.BooleanTuple7.class, BooleanTuple.BooleanTuple8.class, BooleanTuple.BooleanTuple9.class);
            assertSealedTupleFamily(ByteTuple.class, ByteTuple.ByteTuple0.class, ByteTuple.ByteTuple1.class, ByteTuple.ByteTuple2.class,
                    ByteTuple.ByteTuple3.class, ByteTuple.ByteTuple4.class, ByteTuple.ByteTuple5.class, ByteTuple.ByteTuple6.class, ByteTuple.ByteTuple7.class,
                    ByteTuple.ByteTuple8.class, ByteTuple.ByteTuple9.class);
            assertSealedTupleFamily(CharTuple.class, CharTuple.CharTuple0.class, CharTuple.CharTuple1.class, CharTuple.CharTuple2.class,
                    CharTuple.CharTuple3.class, CharTuple.CharTuple4.class, CharTuple.CharTuple5.class, CharTuple.CharTuple6.class, CharTuple.CharTuple7.class,
                    CharTuple.CharTuple8.class, CharTuple.CharTuple9.class);
            assertSealedTupleFamily(DoubleTuple.class, DoubleTuple.DoubleTuple0.class, DoubleTuple.DoubleTuple1.class, DoubleTuple.DoubleTuple2.class,
                    DoubleTuple.DoubleTuple3.class, DoubleTuple.DoubleTuple4.class, DoubleTuple.DoubleTuple5.class, DoubleTuple.DoubleTuple6.class,
                    DoubleTuple.DoubleTuple7.class, DoubleTuple.DoubleTuple8.class, DoubleTuple.DoubleTuple9.class);
            assertSealedTupleFamily(FloatTuple.class, FloatTuple.FloatTuple0.class, FloatTuple.FloatTuple1.class, FloatTuple.FloatTuple2.class,
                    FloatTuple.FloatTuple3.class, FloatTuple.FloatTuple4.class, FloatTuple.FloatTuple5.class, FloatTuple.FloatTuple6.class,
                    FloatTuple.FloatTuple7.class, FloatTuple.FloatTuple8.class, FloatTuple.FloatTuple9.class);
            assertSealedTupleFamily(IntTuple.class, IntTuple.IntTuple0.class, IntTuple.IntTuple1.class, IntTuple.IntTuple2.class, IntTuple.IntTuple3.class,
                    IntTuple.IntTuple4.class, IntTuple.IntTuple5.class, IntTuple.IntTuple6.class, IntTuple.IntTuple7.class, IntTuple.IntTuple8.class,
                    IntTuple.IntTuple9.class);
            assertSealedTupleFamily(LongTuple.class, LongTuple.LongTuple0.class, LongTuple.LongTuple1.class, LongTuple.LongTuple2.class,
                    LongTuple.LongTuple3.class, LongTuple.LongTuple4.class, LongTuple.LongTuple5.class, LongTuple.LongTuple6.class, LongTuple.LongTuple7.class,
                    LongTuple.LongTuple8.class, LongTuple.LongTuple9.class);
            assertSealedTupleFamily(ShortTuple.class, ShortTuple.ShortTuple0.class, ShortTuple.ShortTuple1.class, ShortTuple.ShortTuple2.class,
                    ShortTuple.ShortTuple3.class, ShortTuple.ShortTuple4.class, ShortTuple.ShortTuple5.class, ShortTuple.ShortTuple6.class,
                    ShortTuple.ShortTuple7.class, ShortTuple.ShortTuple8.class, ShortTuple.ShortTuple9.class);
        }

        /** KryoParser and N.newInstance(Class) need these constructors. */
        @Test
        void everyNonemptyTupleHasANoArgumentConstructor() {
            int count = 0;

            for (final Class<?> family : PrimitiveTuple.class.getPermittedSubclasses()) {
                for (final Class<?> type : family.getDeclaredClasses()) {
                    if (family.isAssignableFrom(type) && !type.getSimpleName().endsWith("0")) {
                        final PrimitiveTuple<?> tuple = (PrimitiveTuple<?>) assertDoesNotThrow(() -> type.getDeclaredConstructor().newInstance(),
                                type.getSimpleName());
                        assertEquals(type.getSimpleName(), family.getSimpleName() + tuple.arity());
                        count++;
                    }
                }
            }

            assertEquals(72, count);
        }

        @Test
        void sealedHierarchyExposesPublicZeroArityTypesWithImmutableStorage() {
            final Class<?>[] families = { BooleanTuple.class, ByteTuple.class, CharTuple.class, ShortTuple.class, IntTuple.class, LongTuple.class,
                    FloatTuple.class, DoubleTuple.class };
            final Class<?>[] zeroTypes = { BooleanTuple.BooleanTuple0.class, ByteTuple.ByteTuple0.class, CharTuple.CharTuple0.class,
                    ShortTuple.ShortTuple0.class, IntTuple.IntTuple0.class, LongTuple.LongTuple0.class, FloatTuple.FloatTuple0.class,
                    DoubleTuple.DoubleTuple0.class };

            for (int i = 0; i < families.length; i++) {
                final Class<?> family = families[i];
                final Class<?> zeroType = zeroTypes[i];

                // *Tuple0 must be public static final so external Java 21+ pattern-matching switches are exhaustive without default.
                assertTrue(Modifier.isPublic(zeroType.getModifiers()), zeroType.getSimpleName() + " should be public");
                assertTrue(Modifier.isStatic(zeroType.getModifiers()), zeroType.getSimpleName() + " should be static");
                assertTrue(Modifier.isFinal(zeroType.getModifiers()), zeroType.getSimpleName() + " should be final");

                // *Tuple0 constructors remain non-public so the singleton empty instance cannot be bypassed externally.
                for (final var ctor : zeroType.getDeclaredConstructors()) {
                    assertFalse(Modifier.isPublic(ctor.getModifiers()), zeroType.getSimpleName() + " constructor must not be public");
                    assertFalse(Modifier.isProtected(ctor.getModifiers()), zeroType.getSimpleName() + " constructor must not be protected");
                }

                // Include inherited fields so a mutable array on a common base cannot slip into every tuple.
                for (final Class<?> subtype : family.getPermittedSubclasses()) {
                    for (Class<?> type = subtype; type != Object.class; type = type.getSuperclass()) {
                        for (final var field : type.getDeclaredFields()) {
                            if (!Modifier.isStatic(field.getModifiers())) {
                                assertTrue(Modifier.isFinal(field.getModifiers()) && field.getType().isPrimitive(), field::toString);
                            }
                        }
                    }
                }

                for (final var ctor : family.getDeclaredConstructors()) {
                    assertFalse(Modifier.isPublic(ctor.getModifiers()) || Modifier.isProtected(ctor.getModifiers()));
                }
            }
        }

        @Test
        void patternMatchingCoversEveryIntArityWithoutADefaultBranch() {
            // Exhaustive pattern-matching switch over sealed IntTuple<?> without a default branch.
            final List<IntTuple<?>> samples = List.<IntTuple<?>> of(IntTuple.from(new int[0]), IntTuple.of(1), IntTuple.of(1, 2), IntTuple.of(1, 2, 3),
                    IntTuple.of(1, 2, 3, 4), IntTuple.of(1, 2, 3, 4, 5), IntTuple.of(1, 2, 3, 4, 5, 6), IntTuple.of(1, 2, 3, 4, 5, 6, 7),
                    IntTuple.of(1, 2, 3, 4, 5, 6, 7, 8), IntTuple.of(1, 2, 3, 4, 5, 6, 7, 8, 9));

            for (int expectedArity = 0; expectedArity < samples.size(); expectedArity++) {
                final IntTuple<?> sample = samples.get(expectedArity);
                final int matchedArity = switch (sample) {
                    case IntTuple.IntTuple0 ignored -> 0;
                    case IntTuple.IntTuple1 ignored -> 1;
                    case IntTuple.IntTuple2 ignored -> 2;
                    case IntTuple.IntTuple3 ignored -> 3;
                    case IntTuple.IntTuple4 ignored -> 4;
                    case IntTuple.IntTuple5 ignored -> 5;
                    case IntTuple.IntTuple6 ignored -> 6;
                    case IntTuple.IntTuple7 ignored -> 7;
                    case IntTuple.IntTuple8 ignored -> 8;
                    case IntTuple.IntTuple9 ignored -> 9;
                };
                assertEquals(expectedArity, matchedArity);
            }
        }
    }

    @Nested
    class ContractTests {

        @Test
        void baseAcceptMapFilterRejectNullCallbackForEmptyAndNonEmptyTuples() {
            assertEquals("'action' cannot be null", assertThrows(IllegalArgumentException.class, () -> IntTuple.of(1).accept(null)).getMessage());
            assertEquals("'mapper' cannot be null", assertThrows(IllegalArgumentException.class, () -> LongTuple.of(1L).map(null)).getMessage());
            assertEquals("'predicate' cannot be null", assertThrows(IllegalArgumentException.class, () -> ShortTuple.of((short) 1).filter(null)).getMessage());
            assertThrows(IllegalArgumentException.class, () -> ByteTuple.of((byte) 1).accept(null));
            assertThrows(IllegalArgumentException.class, () -> IntTuple.from(new int[0]).map(null));
            assertThrows(IllegalArgumentException.class, () -> LongTuple.from(new long[0]).filter(null));
            assertThrows(IllegalArgumentException.class, () -> ShortTuple.from(new short[0]).accept(null));
            assertThrows(IllegalArgumentException.class, () -> ByteTuple.from(new byte[0]).map(null));
            assertThrows(IllegalArgumentException.class, () -> IntTuple.of(1, 2).accept((Throwables.Consumer<IntTuple.IntTuple2, RuntimeException>) null));
            assertThrows(IllegalArgumentException.class,
                    () -> LongTuple.of(1L, 2L, 3L).filter((Throwables.Predicate<LongTuple.LongTuple3, RuntimeException>) null));
        }

        @Test
        void wholeTupleOperationsAgreeOnBothIntFields() {
            IntTuple2 tuple = IntTuple.of(1, 2);
            assertEquals(2, tuple.arity());

            tuple.accept(t -> {
                assertEquals(1, t._1);
                assertEquals(2, t._2);
            });

            Integer sum = tuple.map(t -> t._1 + t._2);
            assertEquals(3, sum.intValue());

            Optional<IntTuple2> opt = tuple.filter(t -> t._1 > 0);
            assertTrue(opt.isPresent());
        }

        @Test
        void wholeTupleOperationsAgreeOnBothLongFields() {
            LongTuple2 tuple = LongTuple.of(100L, 200L);
            assertEquals(2, tuple.arity());

            tuple.accept(t -> {
                assertEquals(100L, t._1);
                assertEquals(200L, t._2);
            });

            Long sum = tuple.map(t -> t._1 + t._2);
            assertEquals(300L, sum.longValue());

            Optional<LongTuple2> opt = tuple.filter(t -> t._1 < t._2);
            assertTrue(opt.isPresent());
        }

        @Test
        void wholeTupleOperationsAgreeOnBothDoubleFields() {
            DoubleTuple2 tuple = DoubleTuple.of(1.5, 2.5);
            assertEquals(2, tuple.arity());

            tuple.accept(t -> {
                assertEquals(1.5, t._1, 0.0001);
                assertEquals(2.5, t._2, 0.0001);
            });

            Double sum = tuple.map(t -> t._1 + t._2);
            assertEquals(4.0, sum.doubleValue(), 0.0001);

            Optional<DoubleTuple2> opt = tuple.filter(t -> t._1 > 0);
            assertTrue(opt.isPresent());
        }

        @Test
        void operationsLeaveIntFieldsUnchanged() {
            IntTuple2 tuple = IntTuple.of(1, 2);

            // Operations should not modify original
            tuple.map(t -> t._1 + 100);
            tuple.filter(t -> t._1 > 0);
            tuple.toOptional();

            // Original values should remain unchanged
            assertEquals(1, tuple._1);
            assertEquals(2, tuple._2);
        }

        @Test
        void operationsLeaveLongFieldsUnchanged() {
            LongTuple2 tuple = LongTuple.of(100L, 200L);

            tuple.map(t -> t._1 * 2);
            tuple.filter(t -> t._1 > 50L);
            tuple.toOptional();

            assertEquals(100L, tuple._1);
            assertEquals(200L, tuple._2);
        }

        @Test
        void operationsLeaveDoubleFieldsUnchanged() {
            DoubleTuple2 tuple = DoubleTuple.of(1.5, 2.5);

            tuple.map(t -> t._1 * 2);
            tuple.filter(t -> t._1 > 1.0);
            tuple.toOptional();

            assertEquals(1.5, tuple._1, 0.0001);
            assertEquals(2.5, tuple._2, 0.0001);
        }

        @Test
        void acceptAndMapReadBothZeroIntFields() {
            IntTuple2 tuple = IntTuple.of(0, 0);

            tuple.accept(t -> {
                assertEquals(0, t._1);
                assertEquals(0, t._2);
            });

            Integer sum = tuple.map(t -> t._1 + t._2);
            assertEquals(0, sum);
        }

        @Test
        void mapAndFilterSeeTheSameZeroIntFields() {
            IntTuple2 tuple = IntTuple.of(0, 0);
            Integer sum = tuple.map(t -> t._1 + t._2);
            assertEquals(0, sum.intValue());

            Optional<IntTuple2> filtered = tuple.filter(t -> t._1 == 0);
            assertTrue(filtered.isPresent());
        }

        @Test
        void mapAndFilterSeeTheSameNegativeIntFields() {
            IntTuple2 tuple = IntTuple.of(-5, -10);
            Integer sum = tuple.map(t -> t._1 + t._2);
            assertEquals(-15, sum.intValue());

            Optional<IntTuple2> filtered = tuple.filter(t -> t._1 < 0 && t._2 < 0);
            assertTrue(filtered.isPresent());
        }

        @Test
        void filterAndMapSeeTheSameNegativeFloatFields() {
            FloatTuple3 tuple = FloatTuple.of(-1.0f, -2.0f, -3.0f);

            assertTrue(tuple.filter(t -> t._1 < 0 && t._2 < 0 && t._3 < 0).isPresent());
            assertEquals(-6.0f, tuple.map(t -> t._1 + t._2 + t._3), 0.001f);
        }

        @Test
        void filterAndMapSeeTheSameZeroDoubleFields() {
            DoubleTuple2 tuple = DoubleTuple.of(0.0, 0.0);

            assertTrue(tuple.filter(t -> t._1 == 0.0).isPresent());
            assertEquals(0.0, tuple.map(t -> t._1 + t._2), 0.001);
        }

        @Test
        void filterAndMapSeeTheMiddleZeroAndCancellingDoubles() {
            DoubleTuple3 tuple = DoubleTuple.of(-5.0, 0.0, 5.0);

            assertTrue(tuple.filter(t -> t._2 == 0.0).isPresent());
            assertEquals(0.0, tuple.map(t -> t._1 + t._2 + t._3), 0.001);
        }
    }

    private static void assertSealedTupleFamily(final Class<?> tupleType, final Class<?>... permittedTypes) {
        assertTrue(tupleType.isSealed(), tupleType.getSimpleName() + " should be sealed");
        assertTrue(Modifier.isAbstract(tupleType.getModifiers()), tupleType.getSimpleName() + " should be abstract");

        final Class<?>[] actualPermittedTypes = tupleType.getPermittedSubclasses();

        assertEquals(permittedTypes.length, actualPermittedTypes.length);
        assertEquals(Set.of(permittedTypes), Set.of(actualPermittedTypes));

        for (final Class<?> permittedType : permittedTypes) {
            assertTrue(tupleType.isAssignableFrom(permittedType));
            assertTrue(Modifier.isFinal(permittedType.getModifiers()), permittedType.getSimpleName() + " should be final");
        }
    }
}
