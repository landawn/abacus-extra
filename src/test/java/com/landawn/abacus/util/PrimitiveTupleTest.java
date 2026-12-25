package com.landawn.abacus.util;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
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
            assertEquals(expected == 0, tuple.isEmpty());
        }

        static Stream<Arguments> tuples() {
            return Stream.of(Arguments.of("boolean", BooleanTuple.of(), 0), Arguments.of("boolean", BooleanTuple.of(true), 1),
                    Arguments.of("boolean", BooleanTuple.of(true, false), 2), Arguments.of("boolean", BooleanTuple.of(true, false, true), 3),
                    Arguments.of("byte", ByteTuple.of(), 0), Arguments.of("byte", ByteTuple.of((byte) 1), 1),
                    Arguments.of("byte", ByteTuple.of((byte) 1, (byte) 2), 2), Arguments.of("byte", ByteTuple.of((byte) 1, (byte) 2, (byte) 3), 3),
                    Arguments.of("char", CharTuple.of(), 0), Arguments.of("char", CharTuple.of('a'), 1), Arguments.of("char", CharTuple.of('a', 'b'), 2),
                    Arguments.of("char", CharTuple.of('a', 'b', 'c'), 3), Arguments.of("short", ShortTuple.of(), 0),
                    Arguments.of("short", ShortTuple.of((short) 1), 1), Arguments.of("short", ShortTuple.of((short) 1, (short) 2), 2),
                    Arguments.of("short", ShortTuple.of((short) 1, (short) 2, (short) 3), 3), Arguments.of("int", IntTuple.of(), 0),
                    Arguments.of("int", IntTuple.of(10), 1), Arguments.of("int", IntTuple.of(1, 2), 2), Arguments.of("int", IntTuple.of(10, 20, 30), 3),
                    Arguments.of("int", IntTuple.of(10, 20, 30, 40), 4), Arguments.of("long", LongTuple.of(), 0), Arguments.of("long", LongTuple.of(10L), 1),
                    Arguments.of("long", LongTuple.of(100L, 200L), 2), Arguments.of("long", LongTuple.of(1L, 2L, 3L), 3),
                    Arguments.of("float", FloatTuple.of(), 0), Arguments.of("float", FloatTuple.of(1.0f), 1),
                    Arguments.of("float", FloatTuple.of(1.0f, 2.0f), 2), Arguments.of("float", FloatTuple.of(1.0f, 2.0f, 3.0f), 3),
                    Arguments.of("double", DoubleTuple.of(), 0), Arguments.of("double", DoubleTuple.of(10.5), 1),
                    Arguments.of("double", DoubleTuple.of(1.5, 2.5), 2), Arguments.of("double", DoubleTuple.of(1.0, 2.0, 3.0), 3));
        }

        @Test
        void repeatedCallsAndOperationsLeaveArityUnchanged() {
            IntTuple1 tuple1 = IntTuple.of(1);
            IntTuple2 tuple2 = IntTuple.of(1, 2);
            IntTuple3 tuple3 = IntTuple.of(1, 2, 3);

            assertEquals(1, tuple1.arity());
            assertEquals(2, tuple2.arity());
            assertEquals(3, tuple3.arity());
            assertEquals(tuple3.arity(), tuple3.arity());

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
                assertEquals(0, empty.arity());
            }

            for (final PrimitiveTuple<?> nonEmpty : List.<PrimitiveTuple<?>> of(BooleanTuple.of(true), ByteTuple.of((byte) 1), CharTuple.of('a'),
                    ShortTuple.of((short) 1), IntTuple.of(1), LongTuple.of(1L), FloatTuple.of(1.0f), DoubleTuple.of(1.0d), IntTuple.of(1, 2),
                    DoubleTuple.of(1.0, 2.0, 3.0))) {
                assertFalse(nonEmpty.isEmpty());
                assertTrue(nonEmpty.arity() > 0);
            }
        }
    }

    @Nested
    class ReversedTests {

        @ParameterizedTest(name = "{0} {1}")
        @MethodSource("selfReversingTuples")
        void emptyAndSingletonTuplesReturnSameInstanceWhenReversed(String family, PrimitiveTuple<?> tuple) {
            PrimitiveTuple<?> reversed = tuple.reversed();

            assertSame(tuple, reversed);
            assertEquals(tuple.arity(), reversed.arity());
        }

        static Stream<Arguments> selfReversingTuples() {
            return Stream.of(Arguments.of("boolean0", BooleanTuple.of()), Arguments.of("boolean1", BooleanTuple.of(true)),
                    Arguments.of("byte0", ByteTuple.of()), Arguments.of("byte1", ByteTuple.of((byte) 7)), Arguments.of("char0", CharTuple.of()),
                    Arguments.of("char1", CharTuple.of('Z')), Arguments.of("short0", ShortTuple.of()), Arguments.of("short1", ShortTuple.of((short) 7)),
                    Arguments.of("int0", IntTuple.of()), Arguments.of("int1", IntTuple.of(7)), Arguments.of("long0", LongTuple.of()),
                    Arguments.of("long1", LongTuple.of(7L)), Arguments.of("float0", FloatTuple.of()), Arguments.of("float1", FloatTuple.of(7.0f)),
                    Arguments.of("double0", DoubleTuple.of()), Arguments.of("double1", DoubleTuple.of(7.0)));
        }

        @ParameterizedTest(name = "{0}: {1} -> {2}")
        @MethodSource("multiElementTuples")
        void polymorphicReversedPreservesTypeArityAndInvolution(String family, PrimitiveTuple<?> tuple, PrimitiveTuple<?> expected) {
            PrimitiveTuple<?> reversed = tuple.reversed();

            assertEquals(tuple.getClass(), reversed.getClass());
            assertEquals(tuple.arity(), reversed.arity());
            assertEquals(expected, reversed);
            assertEquals(tuple, reversed.reversed());
        }

        static Stream<Arguments> multiElementTuples() {
            return Stream.of(Arguments.of("boolean2", BooleanTuple.of(true, false), BooleanTuple.of(false, true)),
                    Arguments.of("boolean3", BooleanTuple.of(true, false, false), BooleanTuple.of(false, false, true)),
                    Arguments.of("byte2", ByteTuple.of((byte) 1, (byte) 2), ByteTuple.of((byte) 2, (byte) 1)),
                    Arguments.of("byte3", ByteTuple.of((byte) 1, (byte) 2, (byte) 3), ByteTuple.of((byte) 3, (byte) 2, (byte) 1)),
                    Arguments.of("char2", CharTuple.of('a', 'b'), CharTuple.of('b', 'a')),
                    Arguments.of("char3", CharTuple.of('a', 'b', 'c'), CharTuple.of('c', 'b', 'a')),
                    Arguments.of("short2", ShortTuple.of((short) 1, (short) 2), ShortTuple.of((short) 2, (short) 1)),
                    Arguments.of("short3", ShortTuple.of((short) 1, (short) 2, (short) 3), ShortTuple.of((short) 3, (short) 2, (short) 1)),
                    Arguments.of("int2", IntTuple.of(10, 20), IntTuple.of(20, 10)), Arguments.of("int3", IntTuple.of(1, 2, 3), IntTuple.of(3, 2, 1)),
                    Arguments.of("long2", LongTuple.of(10L, 20L), LongTuple.of(20L, 10L)),
                    Arguments.of("long3", LongTuple.of(1L, 2L, 3L), LongTuple.of(3L, 2L, 1L)),
                    Arguments.of("float2", FloatTuple.of(1.5f, 2.5f), FloatTuple.of(2.5f, 1.5f)),
                    Arguments.of("float3", FloatTuple.of(1.0f, 2.0f, 3.0f), FloatTuple.of(3.0f, 2.0f, 1.0f)),
                    Arguments.of("double2", DoubleTuple.of(1.5, 2.5), DoubleTuple.of(2.5, 1.5)),
                    Arguments.of("double3", DoubleTuple.of(1.0, 2.0, 3.0), DoubleTuple.of(3.0, 2.0, 1.0)));
        }
    }

    @Nested
    class AcceptTests {

        @ParameterizedTest(name = "{0} {1}")
        @MethodSource("allFamilyTuples")
        void acceptPassesTheWholeTupleOnceAcrossAllFamilies(String family, PrimitiveTuple<?> tuple) {
            List<PrimitiveTuple<?>> results = new ArrayList<>();
            tuple.accept(results::add);

            assertEquals(1, results.size());
            assertSame(tuple, results.get(0));
            assertEquals(tuple, results.get(0));
        }

        static Stream<Arguments> allFamilyTuples() {
            return Stream.of(Arguments.of("boolean0", BooleanTuple.of()), Arguments.of("boolean2", BooleanTuple.of(true, false)),
                    Arguments.of("boolean3", BooleanTuple.of(true, false, true)), Arguments.of("byte0", ByteTuple.of()),
                    Arguments.of("byte2", ByteTuple.of((byte) 1, (byte) 2)), Arguments.of("byte3", ByteTuple.of((byte) 1, (byte) 2, (byte) 3)),
                    Arguments.of("char0", CharTuple.of()), Arguments.of("char2", CharTuple.of('a', 'b')), Arguments.of("char3", CharTuple.of('a', 'b', 'c')),
                    Arguments.of("short0", ShortTuple.of()), Arguments.of("short2", ShortTuple.of((short) 1, (short) 2)),
                    Arguments.of("short3", ShortTuple.of((short) 1, (short) 2, (short) 3)), Arguments.of("int0", IntTuple.of()),
                    Arguments.of("int2", IntTuple.of(10, 20)), Arguments.of("int3", IntTuple.of(1, 2, 3)), Arguments.of("long0", LongTuple.of()),
                    Arguments.of("long2", LongTuple.of(100L, 200L)), Arguments.of("long3", LongTuple.of(1L, 2L, 3L)), Arguments.of("float0", FloatTuple.of()),
                    Arguments.of("float2", FloatTuple.of(1.0f, 2.0f)), Arguments.of("float3", FloatTuple.of(1.0f, 2.0f, 3.0f)),
                    Arguments.of("double0", DoubleTuple.of()), Arguments.of("double2", DoubleTuple.of(1.0, 2.0)),
                    Arguments.of("double3", DoubleTuple.of(1.0, 2.0, 3.0)));
        }

        @Test
        void acceptAcceptsSupertypeConsumer() {
            IntTuple2 tuple = IntTuple.of(10, 20);
            List<String> log = new ArrayList<>();
            Throwables.Consumer<PrimitiveTuple<?>, RuntimeException> superConsumer = t -> log.add(t.arity() + ":" + t);

            tuple.accept(superConsumer);

            assertEquals(List.of("2:(10, 20)"), log);
        }

        @Test
        void acceptExposesPrimitiveFieldsInOrderAcrossNumericFamilies() {
            AtomicInteger intSum = new AtomicInteger();
            IntTuple.of(10, 20).accept(t -> intSum.set(t._1 + t._2));
            assertEquals(30, intSum.get());

            int[] intTriple = new int[3];
            IntTuple.of(100, 200, 300).accept(t -> {
                intTriple[0] = t._1;
                intTriple[1] = t._2;
                intTriple[2] = t._3;
            });
            assertArrayEquals(new int[] { 100, 200, 300 }, intTriple);

            long[] longProduct = new long[1];
            LongTuple.of(1000L, 2000L).accept(t -> longProduct[0] = t._1 * t._2);
            assertEquals(2_000_000L, longProduct[0]);

            float[] floatSum = new float[1];
            FloatTuple.of(1.0f, 2.0f, 3.0f).accept(t -> floatSum[0] = t._1 + t._2 + t._3);
            assertEquals(6.0f, floatSum[0], 0.001f);

            double[] doubleSum = new double[1];
            DoubleTuple.of(3.14, 2.71).accept(t -> doubleSum[0] = t._1 + t._2);
            assertEquals(5.85, doubleSum[0], 0.001);
        }

        @ParameterizedTest
        @ValueSource(ints = { Integer.MIN_VALUE, Integer.MAX_VALUE })
        void acceptPreservesIntLimits(int value) {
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
        void acceptPreservesLongLimits(long value) {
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
        void acceptPreservesDoubleLimits(double value) {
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
        void acceptRunsRepeatedAndIndependentActionsWithoutAffectingSubsequentMap() {
            IntTuple2 tuple = IntTuple.of(10, 20);
            AtomicInteger callCount = new AtomicInteger(0);
            StringBuilder log = new StringBuilder();
            List<Integer> sums = new ArrayList<>();
            List<Integer> products = new ArrayList<>();

            tuple.accept(t -> callCount.incrementAndGet());
            tuple.accept(t -> log.append(t._1).append(", ").append(t._2));
            tuple.accept(t -> sums.add(t._1 + t._2));
            tuple.accept(t -> products.add(t._1 * t._2));

            assertEquals(1, callCount.get());
            assertEquals("10, 20", log.toString());
            assertEquals(List.of(30), sums);
            assertEquals(List.of(200), products);
            assertEquals(30, (int) tuple.map(t -> t._1 + t._2));
        }

        @Test
        void acceptPropagatesCheckedAndUncheckedExceptions() {
            IntTuple2 intTuple = IntTuple.of(10, 0);
            assertThrows(ArithmeticException.class, () -> intTuple.accept(t -> {
                @SuppressWarnings("unused")
                int result = t._1 / t._2;
            }));

            FloatTuple2 floatTuple = FloatTuple.of(1.0f, 2.0f);
            assertThrows(IllegalArgumentException.class, () -> floatTuple.accept(t -> {
                throw new IllegalArgumentException("Test exception");
            }));

            IOException checked = new IOException("io failure");
            assertSame(checked, assertThrows(IOException.class, () -> intTuple.accept(t -> {
                throw checked;
            })));
        }
    }

    @Nested
    class MapTests {

        @Test
        void mapAcceptsASupertypeInputAndACovariantResult() {
            IntTuple2 tuple = IntTuple.of(10, 20);
            Throwables.Function<IntTuple2, String, RuntimeException> fn = t -> t._1 + ":" + t._2;

            CharSequence result = tuple.<CharSequence, RuntimeException> map(fn);
            assertEquals("10:20", result);

            Throwables.Function<PrimitiveTuple<?>, String, RuntimeException> superFn = t -> "arity=" + t.arity();
            CharSequence superResult = tuple.<CharSequence, RuntimeException> map(superFn);
            assertEquals("arity=2", superResult);
        }

        @ParameterizedTest(name = "{0}: {1} -> {2}")
        @MethodSource("allFamilyMappings")
        void mapTransformsWholeTupleAcrossAllFamilies(String scenario, PrimitiveTuple<?> tuple, Object expected) {
            String mapped = tuple.map(t -> t.arity() + ":" + t);

            assertEquals(expected, mapped, scenario);
        }

        static Stream<Arguments> allFamilyMappings() {
            return Stream.of(Arguments.of("boolean0", BooleanTuple.of(), "0:()"), Arguments.of("boolean2", BooleanTuple.of(true, false), "2:(true, false)"),
                    Arguments.of("byte2", ByteTuple.of((byte) 1, (byte) 2), "2:(1, 2)"), Arguments.of("char2", CharTuple.of('A', 'B'), "2:(A, B)"),
                    Arguments.of("short2", ShortTuple.of((short) 10, (short) 20), "2:(10, 20)"), Arguments.of("int2", IntTuple.of(10, 20), "2:(10, 20)"),
                    Arguments.of("long2", LongTuple.of(100L, 200L), "2:(100, 200)"), Arguments.of("float2", FloatTuple.of(1.5f, 2.5f), "2:(1.5, 2.5)"),
                    Arguments.of("double2", DoubleTuple.of(1.5, 2.5), "2:(1.5, 2.5)"));
        }

        @ParameterizedTest
        @CsvSource({ "1, 2, 3, 6", "-10, 0, 10, 0" })
        void mapComputesSumOfIntTriples(int first, int second, int third, int expected) {
            IntTuple3 tuple = IntTuple.of(first, second, third);
            int sum = tuple.map(t -> t._1 + t._2 + t._3);
            assertEquals(expected, sum);
        }

        @ParameterizedTest
        @ValueSource(ints = { Integer.MIN_VALUE, Integer.MAX_VALUE })
        void mapWidensIntLimitsBeforeAdding(int value) {
            IntTuple2 tuple = IntTuple.of(value, value);
            Long sum = tuple.map(t -> (long) t._1 + (long) t._2);
            assertEquals(2L * value, sum.longValue());
        }

        @Test
        void mapSupportsTypedCalculationsAndFormattingAcrossNumericFamilies() {
            assertEquals("#FF8000", IntTuple.of(255, 128, 0).map(t -> String.format(Locale.ROOT, "#%02X%02X%02X", t._1, t._2, t._3)));
            assertEquals(5.0, IntTuple.of(3, 4).map(t -> Math.sqrt(t._1 * t._1 + t._2 * t._2)), 0.001);
            assertEquals(3.0, IntTuple.of(2, 3, 4).map(t -> (t._1 + t._2 + t._3) / 3.0), 0.0001);

            LongTuple2 longs = LongTuple.of(100L, 200L);
            assertEquals(300L, (long) longs.map(t -> t._1 + t._2));
            assertTrue((boolean) longs.map(t -> t._1 < t._2));
            assertEquals(Long.MAX_VALUE, (long) LongTuple.of(Long.MAX_VALUE, 1L).map(t -> t._1));
            assertEquals(600L, (long) LongTuple.of(100L, 200L, 300L).map(t -> t._1 + t._2 + t._3));

            FloatTuple2 floats = FloatTuple.of(1.5f, 2.5f);
            assertEquals(4.0f, floats.map(t -> t._1 + t._2), 0.001f);
            assertEquals(12.0f, (float) FloatTuple.of(3.0f, 4.0f).map(t -> t._1 * t._2));
            assertEquals(2.0, FloatTuple.of(1.0f, 2.0f, 3.0f).map(t -> (t._1 + t._2 + t._3) / 3.0), 0.001);

            DoubleTuple2 doubles = DoubleTuple.of(3.0, 4.0);
            assertEquals(5.0, doubles.map(t -> Math.sqrt(t._1 * t._1 + t._2 * t._2)), 0.0001);
            assertEquals(213.15, DoubleTuple.of(10.5, 20.3).map(t -> t._1 * t._2), 0.001);
            assertEquals(8, (int) DoubleTuple.of(5.7, 3.2).map(t -> (int) (t._1 + t._2)));
            assertEquals(6.0, DoubleTuple.of(1.0, 2.0, 3.0).map(t -> t._1 + t._2 + t._3), 0.001);
            assertEquals(Double.POSITIVE_INFINITY, DoubleTuple.of(Double.MAX_VALUE, Double.MAX_VALUE).map(t -> t._1 + t._2));
            assertEquals(2 * Double.MIN_VALUE, DoubleTuple.of(Double.MIN_VALUE, Double.MIN_VALUE).map(t -> t._1 + t._2));
        }

        @Test
        void independentMappersReadSameTupleRepeatedly() {
            IntTuple2 tuple = IntTuple.of(3, 4);

            assertEquals(7, (int) tuple.map(t -> t._1 + t._2));
            assertEquals(12, (int) tuple.map(t -> t._1 * t._2));
            assertEquals(3.5, tuple.map(t -> (t._1 + t._2) / 2.0), 0.0001);
            double distance = tuple.map(t -> Math.sqrt(t._1 * t._1 + t._2 * t._2));
            assertEquals("Distance from (3,4) is 5.0", tuple.map(t -> String.format(Locale.ROOT, "Distance from (%d,%d) is %.1f", t._1, t._2, distance)));
        }

        @Test
        void mapMayReturnNullConditionallyOrUnconditionally() {
            assertNull(IntTuple.of(0, 0).map(t -> t._1 == 0 ? null : "Non-zero"));
            assertNull(FloatTuple.of(1.0f, 2.0f).map(t -> null));
        }

        @Test
        void mapPropagatesCheckedAndUncheckedExceptions() {
            IntTuple2 intTuple = IntTuple.of(10, 0);
            assertThrows(ArithmeticException.class, () -> intTuple.map(t -> t._1 / t._2));

            FloatTuple2 floatTuple = FloatTuple.of(1.0f, 2.0f);
            assertThrows(ArithmeticException.class, () -> floatTuple.map(t -> {
                throw new ArithmeticException("Test exception");
            }));

            IOException checked = new IOException("map io failure");
            assertSame(checked, assertThrows(IOException.class, () -> intTuple.map(t -> {
                throw checked;
            })));
        }
    }

    @Nested
    class FilterTests {

        @ParameterizedTest(name = "{0} {1}")
        @MethodSource("allFamilyTuples")
        void filterPreservesIdentityOnMatchAndReturnsEmptyOnMismatchAcrossAllFamilies(String family, PrimitiveTuple<?> tuple) {
            Optional<? extends PrimitiveTuple<?>> matched = tuple.filter(t -> true);
            Optional<? extends PrimitiveTuple<?>> rejected = tuple.filter(t -> false);

            assertTrue(matched.isPresent());
            assertSame(tuple, matched.get());
            assertFalse(rejected.isPresent());
        }

        static Stream<Arguments> allFamilyTuples() {
            return Stream.of(Arguments.of("boolean0", BooleanTuple.of()), Arguments.of("boolean2", BooleanTuple.of(true, false)),
                    Arguments.of("byte2", ByteTuple.of((byte) 1, (byte) 2)), Arguments.of("char2", CharTuple.of('a', 'b')),
                    Arguments.of("short2", ShortTuple.of((short) 1, (short) 2)), Arguments.of("int2", IntTuple.of(10, 20)),
                    Arguments.of("long2", LongTuple.of(100L, 200L)), Arguments.of("float2", FloatTuple.of(1.5f, 2.5f)),
                    Arguments.of("double2", DoubleTuple.of(1.5, 2.5)));
        }

        @Test
        void filterAcceptsSupertypePredicate() {
            IntTuple2 tuple = IntTuple.of(5, 10);
            Throwables.Predicate<PrimitiveTuple<?>, RuntimeException> isPair = t -> t.arity() == 2;
            Throwables.Predicate<PrimitiveTuple<?>, RuntimeException> isEmpty = PrimitiveTuple::isEmpty;

            Optional<IntTuple2> matched = tuple.filter(isPair);
            assertTrue(matched.isPresent());
            assertSame(tuple, matched.get());
            assertFalse(tuple.filter(isEmpty).isPresent());
        }

        @Test
        void positivePairFilterPreservesIdentityAndRejectsMixedSigns() {
            IntTuple2 positivesTuple = IntTuple.of(5, 10);
            IntTuple2 mixedTuple = IntTuple.of(-5, 10);

            Optional<IntTuple2> positiveResult = positivesTuple.filter(t -> t._1 > 0 && t._2 > 0);
            Optional<IntTuple2> mixedResult = mixedTuple.filter(t -> t._1 > 0 && t._2 > 0);

            assertTrue(positiveResult.isPresent());
            assertSame(positivesTuple, positiveResult.get());
            assertEquals(5, positiveResult.get()._1);
            assertEquals(10, positiveResult.get()._2);
            assertFalse(mixedResult.isPresent());
        }

        @Test
        void filterEvaluatesFieldPredicatesAcrossNumericFamilies() {
            IntTuple3 intTriple = IntTuple.of(10, 20, 30);
            assertTrue(intTriple.filter(t -> t._1 < t._2 && t._2 < t._3 && (t._1 + t._2 + t._3) == 60).isPresent());
            assertFalse(intTriple.filter(t -> t._1 + t._2 + t._3 < 0).isPresent());

            LongTuple2 longPair = LongTuple.of(100L, 200L);
            Optional<LongTuple2> ascendingLongs = longPair.filter(t -> t._1 < t._2);
            assertTrue(ascendingLongs.isPresent());
            assertSame(longPair, ascendingLongs.get());
            assertFalse(longPair.filter(t -> t._1 > t._2).isPresent());

            FloatTuple3 floatTriple = FloatTuple.of(10.0f, 20.0f, 30.0f);
            Optional<FloatTuple3> chainedFloats = floatTriple.filter(t -> t._1 > 0).filter(t -> t._2 > 15).filter(t -> t._3 > 25);
            assertTrue(chainedFloats.isPresent());
            assertSame(floatTriple, chainedFloats.get());
            assertFalse(floatTriple.filter(t -> t._1 < 0).isPresent());

            DoubleTuple2 coords = DoubleTuple.of(45.5, -122.6);
            assertTrue(coords.filter(t -> t._1 >= -90 && t._1 <= 90 && t._2 >= -180 && t._2 <= 180).isPresent());
            assertFalse(coords.filter(t -> t._1 >= 0 && t._1 <= 45).isPresent());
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
        void filterComposesWithMapAndIfPresent() {
            AtomicInteger captured = new AtomicInteger(0);
            IntTuple.of(10, 20, 30).filter(t -> t._1 + t._2 + t._3 > 50).map(t -> t._1 + t._2 + t._3).ifPresent(captured::set);
            assertEquals(60, captured.get());

            assertFalse(IntTuple.of(1, 2).filter(t -> t._1 > 10).map(t -> t._1 + t._2).isPresent());

            Optional<Float> distance = FloatTuple.of(3.0f, 4.0f).filter(t -> t._1 > 0 && t._2 > 0).map(t -> (float) Math.sqrt(t._1 * t._1 + t._2 * t._2));
            assertTrue(distance.isPresent());
            assertEquals(5.0f, distance.get(), 0.001f);

            Optional<String> doubleSum = DoubleTuple.of(1.0, 2.0, 3.0).filter(t -> t._1 + t._2 + t._3 > 5).map(t -> "Sum is: " + (t._1 + t._2 + t._3));
            assertTrue(doubleSum.isPresent());
            assertEquals("Sum is: 6.0", doubleSum.get());
        }

        @Test
        void filterPropagatesCheckedAndUncheckedExceptions() {
            IntTuple2 intTuple = IntTuple.of(10, 0);
            assertThrows(ArithmeticException.class, () -> intTuple.filter(t -> t._1 / t._2 > 5));

            FloatTuple2 floatTuple = FloatTuple.of(1.0f, 2.0f);
            assertThrows(IllegalStateException.class, () -> floatTuple.filter(t -> {
                throw new IllegalStateException("Test exception");
            }));

            IOException checked = new IOException("filter io failure");
            assertSame(checked, assertThrows(IOException.class, () -> intTuple.filter(t -> {
                throw checked;
            })));
        }
    }

    @Nested
    class ToOptionalTests {

        @ParameterizedTest(name = "{0} {1}")
        @MethodSource("tuples")
        void toOptionalContainsTheOriginalTuple(String family, PrimitiveTuple<?> tuple) {
            Optional<? extends PrimitiveTuple<?>> first = tuple.toOptional();
            Optional<? extends PrimitiveTuple<?>> second = tuple.toOptional();

            assertTrue(first.isPresent());
            assertSame(tuple, first.get());
            assertEquals(tuple, first.get());
            assertSame(first.get(), second.get());
        }

        static Stream<Arguments> tuples() {
            return Stream.of(Arguments.of("boolean0", BooleanTuple.of()), Arguments.of("boolean2", BooleanTuple.of(true, false)),
                    Arguments.of("byte0", ByteTuple.of()), Arguments.of("byte2", ByteTuple.of((byte) 1, (byte) 2)), Arguments.of("char0", CharTuple.of()),
                    Arguments.of("char2", CharTuple.of('a', 'b')), Arguments.of("short0", ShortTuple.of()),
                    Arguments.of("short2", ShortTuple.of((short) 1, (short) 2)), Arguments.of("int0", IntTuple.of()), Arguments.of("int1", IntTuple.of(42)),
                    Arguments.of("int2", IntTuple.of(10, 20)), Arguments.of("int3", IntTuple.of(1, 2, 3)), Arguments.of("long0", LongTuple.of()),
                    Arguments.of("long2", LongTuple.of(Long.MAX_VALUE, Long.MIN_VALUE)), Arguments.of("long3", LongTuple.of(1L, 2L, 3L)),
                    Arguments.of("float0", FloatTuple.of()), Arguments.of("float2", FloatTuple.of(1.0f, 2.0f)),
                    Arguments.of("float3", FloatTuple.of(1.0f, 2.0f, 3.0f)), Arguments.of("double0", DoubleTuple.of()),
                    Arguments.of("double2", DoubleTuple.of(1.5, 2.5)), Arguments.of("double3", DoubleTuple.of(1.1, 2.2, 3.3)));
        }

        @Test
        void toOptionalSupportsFallbackIfPresentFilterAndMap() {
            IntTuple2 intPair = IntTuple.of(10, 20);
            assertSame(intPair, intPair.toOptional().orElse(IntTuple.of(0, 0)));

            DoubleTuple1 doubleSingle = DoubleTuple.of(42.0);
            assertEquals(0.0, doubleSingle.toOptional().filter(t -> t._1 > 100).orElse(DoubleTuple.of(0.0))._1, 0.001);

            AtomicBoolean executed = new AtomicBoolean(false);
            DoubleTuple.of(3.14, 2.71).toOptional().ifPresent(t -> executed.set(true));
            assertTrue(executed.get());

            List<Float> collected = new ArrayList<>();
            FloatTuple.of(3.14f, 2.71f).toOptional().ifPresent(t -> {
                collected.add(t._1);
                collected.add(t._2);
            });
            assertEquals(List.of(3.14f, 2.71f), collected);

            assertEquals("Positive: 5", IntTuple.of(5, 10).toOptional().filter(t -> t._1 > 0).map(t -> "Positive: " + t._1).orElse("Not positive"));
            assertEquals("Coordinates: (10.0, 20.0, 30.0)",
                    FloatTuple.of(10.0f, 20.0f, 30.0f)
                            .toOptional()
                            .filter(t -> t._1 > 0 && t._2 > 0 && t._3 > 0)
                            .map(t -> String.format(Locale.ROOT, "Coordinates: (%.1f, %.1f, %.1f)", t._1, t._2, t._3))
                            .orElse("Invalid coordinates"));
            assertEquals(2.0,
                    DoubleTuple.of(1.0, 2.0, 3.0).toOptional().filter(t -> t._1 > 0 && t._2 > 0 && t._3 > 0).map(t -> (t._1 + t._2 + t._3) / 3.0).orElse(0.0));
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
        void emptyTuplesRemainValuesForWholeTupleCallbacks() {
            final PrimitiveTuple<?>[] tuples = { BooleanTuple.from(null), ByteTuple.from(null), CharTuple.from(null), ShortTuple.from(null),
                    IntTuple.from(null), LongTuple.from(null), FloatTuple.from(null), DoubleTuple.from(null) };

            for (final PrimitiveTuple<?> tuple : tuples) {
                final int[] calls = new int[3];

                assertEquals(0, tuple.arity());
                tuple.accept(value -> {
                    assertSame(tuple, value);
                    calls[0]++;
                });
                assertSame(tuple, tuple.map(value -> {
                    calls[1]++;
                    return value;
                }));
                assertSame(tuple, tuple.filter(value -> {
                    assertSame(tuple, value);
                    calls[2]++;
                    return true;
                }).get());
                assertArrayEquals(new int[] { 1, 1, 1 }, calls);
                assertTrue(tuple.filter(value -> false).isEmpty());
                assertSame(tuple, tuple.toOptional().get());
            }
        }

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
            assertThrows(IllegalArgumentException.class, () -> IntTuple.of(1, 2).accept((Throwables.Consumer<IntTuple2, RuntimeException>) null));
            assertThrows(IllegalArgumentException.class, () -> LongTuple.of(1L, 2L, 3L).filter((Throwables.Predicate<LongTuple3, RuntimeException>) null));
        }

        @Test
        void wholeTupleOperationsAgreeAndLeaveTuplesUnchanged() {
            IntTuple2 intPair = IntTuple.of(1, 2);
            intPair.accept(t -> {
                assertEquals(1, t._1);
                assertEquals(2, t._2);
            });
            assertEquals(3, (int) intPair.map(t -> t._1 + t._2));
            assertTrue(intPair.filter(t -> t._1 > 0).isPresent());
            assertSame(intPair, intPair.toOptional().get());
            assertEquals(1, intPair._1);
            assertEquals(2, intPair._2);

            LongTuple2 longPair = LongTuple.of(100L, 200L);
            longPair.accept(t -> {
                assertEquals(100L, t._1);
                assertEquals(200L, t._2);
            });
            assertEquals(300L, (long) longPair.map(t -> t._1 + t._2));
            assertTrue(longPair.filter(t -> t._1 < t._2).isPresent());
            assertSame(longPair, longPair.toOptional().get());
            assertEquals(100L, longPair._1);
            assertEquals(200L, longPair._2);

            DoubleTuple2 doublePair = DoubleTuple.of(1.5, 2.5);
            doublePair.accept(t -> {
                assertEquals(1.5, t._1, 0.0001);
                assertEquals(2.5, t._2, 0.0001);
            });
            assertEquals(4.0, doublePair.map(t -> t._1 + t._2), 0.0001);
            assertTrue(doublePair.filter(t -> t._1 > 0).isPresent());
            assertSame(doublePair, doublePair.toOptional().get());
            assertEquals(1.5, doublePair._1, 0.0001);
            assertEquals(2.5, doublePair._2, 0.0001);
        }

        @Test
        void wholeTupleOperationsHandleZeroNegativeAndCancellingValues() {
            IntTuple2 zeroInts = IntTuple.of(0, 0);
            assertEquals(0, (int) zeroInts.map(t -> t._1 + t._2));
            assertTrue(zeroInts.filter(t -> t._1 == 0 && t._2 == 0).isPresent());

            IntTuple2 negativeInts = IntTuple.of(-5, -10);
            assertEquals(-15, (int) negativeInts.map(t -> t._1 + t._2));
            assertTrue(negativeInts.filter(t -> t._1 < 0 && t._2 < 0).isPresent());

            FloatTuple3 negativeFloats = FloatTuple.of(-1.0f, -2.0f, -3.0f);
            assertTrue(negativeFloats.filter(t -> t._1 < 0 && t._2 < 0 && t._3 < 0).isPresent());
            assertEquals(-6.0f, negativeFloats.map(t -> t._1 + t._2 + t._3), 0.001f);

            DoubleTuple2 zeroDoubles = DoubleTuple.of(0.0, 0.0);
            assertTrue(zeroDoubles.filter(t -> t._1 == 0.0).isPresent());
            assertEquals(0.0, zeroDoubles.map(t -> t._1 + t._2), 0.001);

            DoubleTuple3 cancellingDoubles = DoubleTuple.of(-5.0, 0.0, 5.0);
            assertTrue(cancellingDoubles.filter(t -> t._2 == 0.0).isPresent());
            assertEquals(0.0, cancellingDoubles.map(t -> t._1 + t._2 + t._3), 0.001);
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
