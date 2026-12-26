package com.landawn.abacus.util;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.stream.Stream;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

/** Contracts implemented separately by the primitive families, outside the PrimitiveTuple API. */
class TupleFamilyContractTest {

    @Nested
    class OfTests {

        @Test
        @SuppressWarnings("deprecation")
        void oversizedArrayFactoriesReportActualLengthAndMaximumArity() {
            final int length = 17;
            for (final Executable factory : List.<Executable> of(() -> BooleanTuple.from(new boolean[length]), () -> ByteTuple.from(new byte[length]),
                    () -> CharTuple.from(new char[length]), () -> ShortTuple.from(new short[length]), () -> IntTuple.from(new int[length]),
                    () -> LongTuple.from(new long[length]), () -> FloatTuple.from(new float[length]), () -> DoubleTuple.from(new double[length]))) {
                assertEquals("Too many elements (17). Maximum: 9", assertThrows(IllegalArgumentException.class, factory).getMessage());
            }
        }

        @Test
        @SuppressWarnings("deprecation")
        void zeroArgumentFactoriesReturnTheSharedEmptyTuples() {
            final BooleanTuple.BooleanTuple0 booleans = BooleanTuple.of();
            final ByteTuple.ByteTuple0 bytes = ByteTuple.of();
            final CharTuple.CharTuple0 chars = CharTuple.of();
            final ShortTuple.ShortTuple0 shorts = ShortTuple.of();
            final IntTuple.IntTuple0 ints = IntTuple.of();
            final LongTuple.LongTuple0 longs = LongTuple.of();
            final FloatTuple.FloatTuple0 floats = FloatTuple.of();
            final DoubleTuple.DoubleTuple0 doubles = DoubleTuple.of();

            assertSame(BooleanTuple.from(new boolean[0]), booleans);
            assertSame(ByteTuple.from(new byte[0]), bytes);
            assertSame(CharTuple.from(new char[0]), chars);
            assertSame(ShortTuple.from(new short[0]), shorts);
            assertSame(IntTuple.from(new int[0]), ints);
            assertSame(LongTuple.from(new long[0]), longs);
            assertSame(FloatTuple.from(new float[0]), floats);
            assertSame(DoubleTuple.from(new double[0]), doubles);

            for (final PrimitiveTuple<?> empty : List.<PrimitiveTuple<?>> of(booleans, bytes, chars, shorts, ints, longs, floats, doubles)) {
                assertEquals(0, empty.arity());
                assertTrue(empty.isEmpty());
                assertEquals("()", empty.toString());
            }
        }
    }

    @Nested
    class AggregateTests {

        @ParameterizedTest(name = "{0}")
        @MethodSource("emptyNumericAggregates")
        void emptyBaseTypeAggregatesReturnIdentityOrThrowNamedFailuresAcrossNumericFamilies(String family, Executable min, Executable max, Executable median,
                Executable lowerMedian, Runnable sumAndAverageCheck) {
            assertEquals("Cannot compute min() for an empty tuple", assertThrows(NoSuchElementException.class, min).getMessage());
            assertEquals("Cannot compute max() for an empty tuple", assertThrows(NoSuchElementException.class, max).getMessage());
            assertEquals("Cannot compute median() for an empty tuple", assertThrows(NoSuchElementException.class, median).getMessage());
            assertEquals("Cannot compute lowerMedian() for an empty tuple", assertThrows(NoSuchElementException.class, lowerMedian).getMessage());
            sumAndAverageCheck.run();
        }

        static Stream<Arguments> emptyNumericAggregates() {
            final ByteTuple<?> emptyByte = ByteTuple.of();
            final CharTuple<?> emptyChar = CharTuple.of();
            final ShortTuple<?> emptyShort = ShortTuple.of();
            final IntTuple<?> emptyInt = IntTuple.of();
            final LongTuple<?> emptyLong = LongTuple.of();
            final FloatTuple<?> emptyFloat = FloatTuple.of();
            final DoubleTuple<?> emptyDouble = DoubleTuple.of();

            return Stream.of(Arguments.of("byte", (Executable) emptyByte::min, (Executable) emptyByte::max, (Executable) emptyByte::median,
                    (Executable) emptyByte::lowerMedian, (Runnable) () -> {
                        assertEquals(0, emptyByte.sum());
                        assertTrue(emptyByte.average().isEmpty());
                    }), Arguments.of("char", (Executable) emptyChar::min, (Executable) emptyChar::max, (Executable) emptyChar::median,
                            (Executable) emptyChar::lowerMedian, (Runnable) () -> {
                                assertEquals(0, emptyChar.sum());
                                assertTrue(emptyChar.average().isEmpty());
                            }),
                    Arguments.of("short", (Executable) emptyShort::min, (Executable) emptyShort::max, (Executable) emptyShort::median,
                            (Executable) emptyShort::lowerMedian, (Runnable) () -> {
                                assertEquals(0, emptyShort.sum());
                                assertTrue(emptyShort.average().isEmpty());
                            }),
                    Arguments.of("int", (Executable) emptyInt::min, (Executable) emptyInt::max, (Executable) emptyInt::median,
                            (Executable) emptyInt::lowerMedian, (Runnable) () -> {
                                assertEquals(0, emptyInt.sum());
                                assertTrue(emptyInt.average().isEmpty());
                            }),
                    Arguments.of("long", (Executable) emptyLong::min, (Executable) emptyLong::max, (Executable) emptyLong::median,
                            (Executable) emptyLong::lowerMedian, (Runnable) () -> {
                                assertEquals(0L, emptyLong.sum());
                                assertTrue(emptyLong.average().isEmpty());
                            }),
                    Arguments.of("float", (Executable) emptyFloat::min, (Executable) emptyFloat::max, (Executable) emptyFloat::median,
                            (Executable) emptyFloat::lowerMedian, (Runnable) () -> {
                                assertEquals(0, Float.compare(0.0f, emptyFloat.sum()));
                                assertEquals(0.0, emptyFloat.sumToDouble());
                                assertTrue(emptyFloat.average().isEmpty());
                            }),
                    Arguments.of("double", (Executable) emptyDouble::min, (Executable) emptyDouble::max, (Executable) emptyDouble::median,
                            (Executable) emptyDouble::lowerMedian, (Runnable) () -> {
                                assertEquals(0, Double.compare(0.0, emptyDouble.sum()));
                                assertTrue(emptyDouble.average().isEmpty());
                            }));
        }

        @Test
        void lowerMedianSelectsTheLowerElementWhileMedianAveragesTheMiddlePair() {
            assertEquals((byte) 2, ByteTuple.of((byte) 4, (byte) 1, (byte) 3, (byte) 2).lowerMedian());
            assertEquals(2.5d, ByteTuple.of((byte) 4, (byte) 1, (byte) 3, (byte) 2).median());

            assertEquals('B', CharTuple.of('D', 'A', 'C', 'B').lowerMedian());

            assertEquals((short) 2, ShortTuple.of((short) 4, (short) 1, (short) 3, (short) 2).lowerMedian());
            assertEquals(2.5d, ShortTuple.of((short) 4, (short) 1, (short) 3, (short) 2).median());

            final IntTuple.IntTuple4 ints = IntTuple.of(4, 1, 3, 2);
            assertEquals(2, ints.lowerMedian());
            assertEquals(2.5d, ints.median());
            assertEquals(-0.5d, IntTuple.of(Integer.MIN_VALUE, Integer.MAX_VALUE).median());

            assertEquals(2L, LongTuple.of(4L, 1L, 3L, 2L).lowerMedian());
            assertEquals(2.5d, LongTuple.of(4L, 1L, 3L, 2L).median());
            assertEquals(-0.5d, LongTuple.of(Long.MIN_VALUE, Long.MAX_VALUE).median());

            assertEquals(2f, FloatTuple.of(4f, 1f, 3f, 2f).lowerMedian());
            assertEquals(2.5d, FloatTuple.of(4f, 1f, 3f, 2f).median());

            final DoubleTuple.DoubleTuple4 doubles = DoubleTuple.of(4d, 1d, 3d, 2d);
            assertEquals(2d, doubles.lowerMedian());
            assertEquals(2.5d, doubles.median());
            assertEquals(4d, doubles._1);
            assertEquals(Double.MAX_VALUE, DoubleTuple.of(Double.MAX_VALUE, Double.MAX_VALUE).median());
            assertTrue(Double.isNaN(DoubleTuple.of(1d, Double.NaN).median()));
        }

        @Test
        void baseTypeAggregatesDispatchPolymorphicallyForIntegralFamilies() {
            final ByteTuple<?> byteValues = ByteTuple.of((byte) 5, (byte) -1, (byte) 2);
            final ByteTuple<?> bytePair = ByteTuple.of((byte) 10, (byte) 30);
            assertEquals((byte) -1, byteValues.min());
            assertEquals((byte) 5, byteValues.max());
            assertEquals(6, byteValues.sum());
            assertEquals(2.0, byteValues.average().getAsDouble());
            assertEquals(2.0, byteValues.median());
            assertEquals((byte) 2, byteValues.lowerMedian());
            assertEquals(20.0, bytePair.median());
            assertEquals((byte) 10, bytePair.lowerMedian());
            assertArrayEquals(new byte[] { 5, -1, 2 }, byteValues.toArray());

            final CharTuple<?> charValues = CharTuple.of('b', 'A', 'c');
            final CharTuple<?> charPair = CharTuple.of('d', 'b');
            assertEquals('A', charValues.min());
            assertEquals('c', charValues.max());
            assertEquals('A' + 'b' + 'c', charValues.sum());
            assertEquals(('A' + 'b' + 'c') / 3d, charValues.average().getAsDouble());
            assertEquals(98d, charValues.median());
            assertEquals('b', charValues.lowerMedian());
            assertEquals(99d, charPair.median());
            assertEquals('b', charPair.lowerMedian());
            assertEquals(32767.5d, CharTuple.of(Character.MAX_VALUE, Character.MIN_VALUE).median());
            assertArrayEquals(new char[] { 'b', 'A', 'c' }, charValues.toArray());

            final ShortTuple<?> shortValues = ShortTuple.of((short) 30_000, (short) -30_000, (short) 1);
            final ShortTuple<?> shortPair = ShortTuple.of((short) 10, (short) 30);
            assertEquals((short) -30_000, shortValues.min());
            assertEquals((short) 30_000, shortValues.max());
            assertEquals(1, shortValues.sum());
            assertEquals(1.0 / 3.0, shortValues.average().getAsDouble());
            assertEquals(1.0, shortValues.median());
            assertEquals((short) 1, shortValues.lowerMedian());
            assertEquals(20.0, shortPair.median());
            assertEquals((short) 10, shortPair.lowerMedian());
            assertArrayEquals(new short[] { 30_000, -30_000, 1 }, shortValues.toArray());

            final IntTuple<?> intValues = IntTuple.of(30, 10, 20);
            final IntTuple<?> intEven = IntTuple.of(8, 2, 6, 4);
            final IntTuple<?> intPair = IntTuple.of(-5, -1);
            assertEquals(10, intValues.min());
            assertEquals(30, intValues.max());
            assertEquals(60, intValues.sum());
            assertEquals(20.0, intValues.average().getAsDouble());
            assertEquals(20.0, intValues.median());
            assertEquals(20, intValues.lowerMedian());
            assertEquals(5.0, intEven.median());
            assertEquals(4, intEven.lowerMedian());
            assertEquals(-3.0, intPair.median());
            assertEquals(-5, intPair.lowerMedian());
            assertArrayEquals(new int[] { 30, 10, 20 }, intValues.toArray());
            assertThrows(ArithmeticException.class, () -> IntTuple.of(Integer.MAX_VALUE, 1).sum());
            assertThrows(ArithmeticException.class, () -> IntTuple.of(Integer.MIN_VALUE, -1).sum());
            assertEquals(Integer.MAX_VALUE, IntTuple.of(Integer.MAX_VALUE, Integer.MAX_VALUE).average().getAsDouble());

            final LongTuple<?> longValues = LongTuple.of(30L, 10L, 20L);
            assertEquals(10L, longValues.min());
            assertEquals(30L, longValues.max());
            assertEquals(60L, longValues.sum());
            assertEquals(20.0, longValues.average().getAsDouble());
            assertEquals(20.0, longValues.median());
            assertEquals(20L, longValues.lowerMedian());
            assertEquals(25.0, LongTuple.of(10L, 20L, 30L, 40L).median());
            assertEquals(10L, LongTuple.of(10L, 40L).lowerMedian());
            assertEquals(Long.MIN_VALUE, LongTuple.of(Long.MAX_VALUE, 1L).sum());
            assertEquals(Long.MAX_VALUE, LongTuple.of(Long.MIN_VALUE, -1L).sum());
            assertArrayEquals(new long[] { 30L, 10L, 20L }, longValues.toArray());
        }

        @Test
        void baseTypeAggregatesDispatchPolymorphicallyForFloatingPointFamilies() {
            final FloatTuple<?> floatValues = FloatTuple.of(3.0f, 1.0f, 2.0f);
            final FloatTuple<?> floatZeros = FloatTuple.of(0.0f, -0.0f);
            final FloatTuple<?> floatNaN = FloatTuple.of(1.0f, Float.NaN);
            final FloatTuple<?> floatSingle = FloatTuple.of(-4.5f);

            assertEquals(0, Float.compare(1.0f, floatValues.min()));
            assertEquals(0, Float.compare(3.0f, floatValues.max()));
            assertEquals(0, Float.compare(6.0f, floatValues.sum()));
            assertEquals(6.0, floatValues.sumToDouble());
            assertEquals(2.0, floatValues.average().getAsDouble());
            assertEquals(2.0, floatValues.median());
            assertEquals(0, Float.compare(2.0f, floatValues.lowerMedian()));
            assertEquals(2.5, FloatTuple.of(1.0f, 2.0f, 3.0f, 4.0f).median());
            assertEquals(0, Float.compare(1.0f, FloatTuple.of(1.0f, 4.0f).lowerMedian()));
            assertEquals(0, Float.compare(-0.0f, floatZeros.min()));
            assertEquals(0, Float.compare(0.0f, floatZeros.max()));
            assertEquals(0, Float.compare(0.0f, FloatTuple.of(-0.0f, -0.0f).sum()));
            assertTrue(Float.isNaN(floatNaN.min()));
            assertTrue(Float.isNaN(floatNaN.max()));
            assertTrue(Float.isNaN(floatNaN.sum()));
            assertTrue(Double.isNaN(floatNaN.sumToDouble()));
            assertTrue(Double.isNaN(FloatTuple.of(Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY).median()));
            assertEquals(0, Float.compare(Float.POSITIVE_INFINITY, FloatTuple.of(1.0f, Float.POSITIVE_INFINITY).sum()));
            assertEquals(0, Float.compare(-4.5f, floatSingle.min()));
            assertEquals(0, Float.compare(-4.5f, floatSingle.max()));
            assertArrayEquals(new float[] { 3.0f, 1.0f, 2.0f }, floatValues.toArray());

            final DoubleTuple<?> doubleValues = DoubleTuple.of(3.0, 1.0, 2.0);
            final DoubleTuple<?> doubleZeros = DoubleTuple.of(0.0, -0.0);
            final DoubleTuple<?> doubleNaN = DoubleTuple.of(1.0, Double.NaN);
            final DoubleTuple<?> doubleOverflow = DoubleTuple.of(Double.MAX_VALUE, Double.MAX_VALUE, Double.NEGATIVE_INFINITY);
            final DoubleTuple<?> doubleSingle = DoubleTuple.of(-4.5);

            assertEquals(0, Double.compare(1.0, doubleValues.min()));
            assertEquals(0, Double.compare(3.0, doubleValues.max()));
            assertEquals(0, Double.compare(6.0, doubleValues.sum()));
            assertEquals(2.0, doubleValues.average().getAsDouble());
            assertEquals(2.0, doubleValues.median());
            assertEquals(0, Double.compare(2.0, doubleValues.lowerMedian()));
            assertEquals(2.5, DoubleTuple.of(1.0, 2.0, 3.0, 4.0).median());
            assertEquals(0, Double.compare(1.0, DoubleTuple.of(1.0, 4.0).lowerMedian()));
            assertEquals(0, Double.compare(-0.0, doubleZeros.min()));
            assertEquals(0, Double.compare(0.0, doubleZeros.max()));
            assertEquals(0, Double.compare(0.0, DoubleTuple.of(-0.0, -0.0).sum()));
            assertTrue(Double.isNaN(doubleNaN.min()));
            assertTrue(Double.isNaN(doubleNaN.max()));
            assertTrue(Double.isNaN(doubleNaN.sum()));
            assertEquals(0, Double.compare(Double.NEGATIVE_INFINITY, doubleOverflow.sum()));
            assertEquals(0, Double.compare(Double.NEGATIVE_INFINITY, doubleOverflow.average().getAsDouble()));
            assertEquals(Double.MAX_VALUE, DoubleTuple.of(Double.MAX_VALUE, Double.MAX_VALUE).average().getAsDouble());
            assertTrue(Double.isNaN(DoubleTuple.of(Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY).median()));
            assertEquals(0, Double.compare(-4.5, doubleSingle.min()));
            assertEquals(0, Double.compare(-4.5, doubleSingle.max()));
            assertArrayEquals(new double[] { 3.0, 1.0, 2.0 }, doubleValues.toArray());
        }

        @Test
        void statisticalMedianReturnsDoubleAndIsNotDeprecated() throws ReflectiveOperationException {
            for (final Class<?> family : List.of(ByteTuple.class, CharTuple.class, ShortTuple.class, IntTuple.class, LongTuple.class, FloatTuple.class,
                    DoubleTuple.class)) {
                assertEquals(double.class, family.getMethod("median").getReturnType());
                assertFalse(family.getMethod("median").isAnnotationPresent(Deprecated.class));
            }
        }

        @ParameterizedTest(name = "arity {0}")
        @ValueSource(ints = { 6, 7, 8, 9 })
        void highAritySelectionsDeclareNoExceptions(int arity) throws ReflectiveOperationException {
            for (final Class<?> family : List.of(ByteTuple.class, CharTuple.class, ShortTuple.class, IntTuple.class, LongTuple.class, FloatTuple.class,
                    DoubleTuple.class)) {
                final Class<?> subtype = Class.forName(family.getName() + "$" + family.getSimpleName() + arity);
                assertEquals(0, subtype.getDeclaredMethod("median").getExceptionTypes().length, subtype::getName);
                assertEquals(0, subtype.getDeclaredMethod("lowerMedian").getExceptionTypes().length, subtype::getName);
            }
        }
    }

    @Nested
    class ToArrayTests {

        @ParameterizedTest(name = "{0}")
        @MethodSource("detachedExportChecks")
        void exportsAreDetachedAcrossAllFamilies(String family, Runnable check) {
            check.run();
        }

        static Stream<Arguments> detachedExportChecks() {
            return Stream.of(Arguments.of("boolean", (Runnable) () -> {
                BooleanTuple<?> triple = BooleanTuple.of(true, false, true);
                boolean[] exported = triple.toArray();
                assertArrayEquals(new boolean[] { true, false, true }, exported);
                assertNotSame(exported, triple.toArray());
                exported[0] = false;
                assertTrue(triple.toArray()[0]);
                assertArrayEquals(new boolean[0], BooleanTuple.of().toArray());
            }), Arguments.of("byte", (Runnable) () -> {
                ByteTuple<?> pair = ByteTuple.of((byte) 1, (byte) -2);
                byte[] exported = pair.toArray();
                assertArrayEquals(new byte[] { 1, -2 }, exported);
                assertNotSame(exported, pair.toArray());
                exported[0] = 99;
                assertEquals((byte) 1, pair.toArray()[0]);
                assertArrayEquals(new byte[0], ByteTuple.of().toArray());
            }), Arguments.of("char", (Runnable) () -> {
                CharTuple<?> pair = CharTuple.of('A', 'Z');
                char[] exported = pair.toArray();
                assertArrayEquals(new char[] { 'A', 'Z' }, exported);
                assertNotSame(exported, pair.toArray());
                exported[0] = 'X';
                assertEquals('A', pair.toArray()[0]);
                assertArrayEquals(new char[0], CharTuple.of().toArray());
            }), Arguments.of("short", (Runnable) () -> {
                ShortTuple<?> pair = ShortTuple.of((short) -5, (short) 9);
                short[] exported = pair.toArray();
                assertArrayEquals(new short[] { -5, 9 }, exported);
                assertNotSame(exported, pair.toArray());
                exported[0] = 99;
                assertEquals((short) -5, pair.toArray()[0]);
                assertArrayEquals(new short[0], ShortTuple.of().toArray());
            }), Arguments.of("int", (Runnable) () -> {
                IntTuple<?> pair = IntTuple.of(10, 20);
                int[] exported = pair.toArray();
                assertArrayEquals(new int[] { 10, 20 }, exported);
                assertNotSame(exported, pair.toArray());
                exported[0] = 99;
                assertEquals(10, pair.toArray()[0]);
                assertArrayEquals(new int[0], IntTuple.of().toArray());
            }), Arguments.of("long", (Runnable) () -> {
                LongTuple<?> pair = LongTuple.of(Long.MIN_VALUE, Long.MAX_VALUE);
                long[] exported = pair.toArray();
                assertArrayEquals(new long[] { Long.MIN_VALUE, Long.MAX_VALUE }, exported);
                assertNotSame(exported, pair.toArray());
                exported[0] = 99L;
                assertEquals(Long.MIN_VALUE, pair.toArray()[0]);
                assertArrayEquals(new long[0], LongTuple.of().toArray());
            }), Arguments.of("float", (Runnable) () -> {
                FloatTuple<?> pair = FloatTuple.of(Float.NaN, -0.0f);
                float[] exported = pair.toArray();
                assertEquals(2, exported.length);
                assertTrue(Float.isNaN(exported[0]));
                assertEquals(Float.floatToRawIntBits(-0.0f), Float.floatToRawIntBits(exported[1]));
                assertNotSame(exported, pair.toArray());
                exported[1] = 1.0f;
                assertEquals(Float.floatToRawIntBits(-0.0f), Float.floatToRawIntBits(pair.toArray()[1]));
                assertArrayEquals(new float[0], FloatTuple.of().toArray());
            }), Arguments.of("double", (Runnable) () -> {
                DoubleTuple<?> pair = DoubleTuple.of(Double.NaN, -0.0);
                double[] exported = pair.toArray();
                assertEquals(2, exported.length);
                assertTrue(Double.isNaN(exported[0]));
                assertEquals(Double.doubleToRawLongBits(-0.0), Double.doubleToRawLongBits(exported[1]));
                assertNotSame(exported, pair.toArray());
                exported[1] = 1.0;
                assertEquals(Double.doubleToRawLongBits(-0.0), Double.doubleToRawLongBits(pair.toArray()[1]));
                assertArrayEquals(new double[0], DoubleTuple.of().toArray());
            }));
        }
    }

    @Nested
    class ForEachTests {

        @ParameterizedTest(name = "{0}")
        @MethodSource("forEachCases")
        void baseTypeForEachVisitsElementsInOrderAndSkipsEmptyAcrossAllFamilies(String family, Runnable check) {
            check.run();
        }

        static Stream<Arguments> forEachCases() {
            return Stream.of(Arguments.of("boolean", (Runnable) () -> {
                final List<Boolean> seen = new ArrayList<>();
                BooleanTuple.of(true, false, true).forEach(seen::add);
                assertEquals(List.of(true, false, true), seen);
                final int[] emptyCalls = { 0 };
                BooleanTuple.of().forEach(value -> emptyCalls[0]++);
                assertEquals(0, emptyCalls[0]);
            }), Arguments.of("byte", (Runnable) () -> {
                final List<Byte> seen = new ArrayList<>();
                ByteTuple.of((byte) 3, (byte) 1, (byte) 2).forEach(seen::add);
                assertEquals(List.of((byte) 3, (byte) 1, (byte) 2), seen);
                final int[] emptyCalls = { 0 };
                ByteTuple.of().forEach(value -> emptyCalls[0]++);
                assertEquals(0, emptyCalls[0]);
            }), Arguments.of("char", (Runnable) () -> {
                final List<Character> seen = new ArrayList<>();
                CharTuple.of('C', 'A', 'B').forEach(seen::add);
                assertEquals(List.of('C', 'A', 'B'), seen);
                final int[] emptyCalls = { 0 };
                CharTuple.of().forEach(value -> emptyCalls[0]++);
                assertEquals(0, emptyCalls[0]);
            }), Arguments.of("short", (Runnable) () -> {
                final List<Short> seen = new ArrayList<>();
                ShortTuple.of((short) 3, (short) 1, (short) 2).forEach(seen::add);
                assertEquals(List.of((short) 3, (short) 1, (short) 2), seen);
                final int[] emptyCalls = { 0 };
                ShortTuple.of().forEach(value -> emptyCalls[0]++);
                assertEquals(0, emptyCalls[0]);
            }), Arguments.of("int", (Runnable) () -> {
                final List<Integer> seen = new ArrayList<>();
                IntTuple.of(4, 5, 6).forEach(seen::add);
                assertEquals(List.of(4, 5, 6), seen);
                final int[] emptyCalls = { 0 };
                IntTuple.of().forEach(value -> emptyCalls[0]++);
                assertEquals(0, emptyCalls[0]);
            }), Arguments.of("long", (Runnable) () -> {
                final List<Long> seen = new ArrayList<>();
                LongTuple.of(3L, 1L, 2L).forEach(seen::add);
                assertEquals(List.of(3L, 1L, 2L), seen);
                final int[] emptyCalls = { 0 };
                LongTuple.of().forEach(value -> emptyCalls[0]++);
                assertEquals(0, emptyCalls[0]);
            }), Arguments.of("float", (Runnable) () -> {
                final List<Float> seen = new ArrayList<>();
                FloatTuple.of(3.0f, 1.0f, 2.0f).forEach(seen::add);
                assertEquals(List.of(3.0f, 1.0f, 2.0f), seen);
                final int[] emptyCalls = { 0 };
                FloatTuple.of().forEach(value -> emptyCalls[0]++);
                assertEquals(0, emptyCalls[0]);
            }), Arguments.of("double", (Runnable) () -> {
                final List<Double> seen = new ArrayList<>();
                DoubleTuple.of(3.0, 1.0, 2.0).forEach(seen::add);
                assertEquals(List.of(3.0, 1.0, 2.0), seen);
                final int[] emptyCalls = { 0 };
                DoubleTuple.of().forEach(value -> emptyCalls[0]++);
                assertEquals(0, emptyCalls[0]);
            }));
        }

        @Test
        void baseTypeForEachStopsImmediatelyWhenActionThrows() {
            final BooleanTuple<?> booleans = BooleanTuple.of(true, false);
            final List<Boolean> seenBooleans = new ArrayList<>();
            final IllegalStateException booleanFailure = assertThrows(IllegalStateException.class, () -> booleans.forEach(value -> {
                seenBooleans.add(value);
                if (!value) {
                    throw new IllegalStateException("stop");
                }
            }));
            assertEquals("stop", booleanFailure.getMessage());
            assertEquals(List.of(true, false), seenBooleans);

            final IntTuple<?> ints = IntTuple.of(4, 5, 6);
            final List<Integer> seenInts = new ArrayList<>();
            final IllegalStateException intFailure = assertThrows(IllegalStateException.class, () -> ints.forEach(value -> {
                seenInts.add(value);
                if (value == 5) {
                    throw new IllegalStateException("stop");
                }
            }));
            assertEquals("stop", intFailure.getMessage());
            assertEquals(List.of(4, 5), seenInts);
        }
    }

    @Nested
    class StreamTests {

        @Test
        void booleanStreamPreservesEncounterOrder() {
            final BooleanTuple<?> booleans = BooleanTuple.of(true, false, true);
            assertEquals(List.of(true, false, true), booleans.stream().toList());
        }

        @Test
        void modifyingOneStreamResultLeavesLaterStreamsUnchanged() {
            final IntTuple<?> ints = IntTuple.of(7, 8, 9);
            final int[] streamed = ints.stream().toArray();
            streamed[0] = 0;
            assertArrayEquals(new int[] { 7, 8, 9 }, ints.stream().toArray());
        }
    }

    @Nested
    class MapTests {

        @Test
        void unpackingMappersAcceptCovariantReturnTypesForPairsAndTriples() {
            Throwables.BooleanBiFunction<String, RuntimeException> boolBi = (a, b) -> a + ":" + b;
            Throwables.BooleanTriFunction<String, RuntimeException> boolTri = (a, b, c) -> a + ":" + b + ":" + c;
            assertEquals("true:false", BooleanTuple.of(true, false).<CharSequence, RuntimeException> map(boolBi));
            assertEquals("true:false:true", BooleanTuple.of(true, false, true).<CharSequence, RuntimeException> map(boolTri));

            Throwables.ByteBiFunction<Integer, RuntimeException> byteBi = (a, b) -> a + b;
            Throwables.ByteTriFunction<Integer, RuntimeException> byteTri = (a, b, c) -> a + b + c;
            assertEquals(3, ByteTuple.of((byte) 1, (byte) 2).<Number, RuntimeException> map(byteBi));
            assertEquals(6, ByteTuple.of((byte) 1, (byte) 2, (byte) 3).<Number, RuntimeException> map(byteTri));

            Throwables.CharBiFunction<String, RuntimeException> charBi = (a, b) -> "" + a + b;
            Throwables.CharTriFunction<String, RuntimeException> charTri = (a, b, c) -> "" + a + b + c;
            assertEquals("ab", CharTuple.of('a', 'b').<CharSequence, RuntimeException> map(charBi));
            assertEquals("abc", CharTuple.of('a', 'b', 'c').<CharSequence, RuntimeException> map(charTri));

            Throwables.ShortBiFunction<Integer, RuntimeException> shortBi = (a, b) -> a + b;
            Throwables.ShortTriFunction<Integer, RuntimeException> shortTri = (a, b, c) -> a + b + c;
            assertEquals(30, ShortTuple.of((short) 10, (short) 20).<Number, RuntimeException> map(shortBi));
            assertEquals(60, ShortTuple.of((short) 10, (short) 20, (short) 30).<Number, RuntimeException> map(shortTri));

            Throwables.IntBiFunction<Integer, RuntimeException> intBi = Integer::sum;
            Throwables.IntTriFunction<Integer, RuntimeException> intTri = (a, b, c) -> a + b + c;
            assertEquals(30, IntTuple.of(10, 20).<Number, RuntimeException> map(intBi));
            assertEquals(60, IntTuple.of(10, 20, 30).<Number, RuntimeException> map(intTri));

            Throwables.LongBiFunction<Long, RuntimeException> longBi = Long::sum;
            Throwables.LongTriFunction<Long, RuntimeException> longTri = (a, b, c) -> a + b + c;
            assertEquals(30L, LongTuple.of(10L, 20L).<Number, RuntimeException> map(longBi));
            assertEquals(60L, LongTuple.of(10L, 20L, 30L).<Number, RuntimeException> map(longTri));

            Throwables.FloatBiFunction<Float, RuntimeException> floatBi = Float::sum;
            Throwables.FloatTriFunction<Float, RuntimeException> floatTri = (a, b, c) -> a + b + c;
            assertEquals(3.0f, FloatTuple.of(1.0f, 2.0f).<Number, RuntimeException> map(floatBi));
            assertEquals(6.0f, FloatTuple.of(1.0f, 2.0f, 3.0f).<Number, RuntimeException> map(floatTri));

            Throwables.DoubleBiFunction<Double, RuntimeException> doubleBi = Double::sum;
            Throwables.DoubleTriFunction<Double, RuntimeException> doubleTri = (a, b, c) -> a + b + c;
            assertEquals(3.0, DoubleTuple.of(1.0, 2.0).<Number, RuntimeException> map(doubleBi));
            assertEquals(6.0, DoubleTuple.of(1.0, 2.0, 3.0).<Number, RuntimeException> map(doubleTri));
        }
    }

    @Nested
    class EqualityAndHashCodeTests {

        @ParameterizedTest
        @ValueSource(ints = { 2, 3, 4, 5, 6, 7, 8, 9 })
        @SuppressWarnings("deprecation")
        void equalityChecksEveryPositionEvenWhenThePrefixMatches(int arity) {
            final boolean[] flags = new boolean[arity];
            final byte[] bytes = new byte[arity];
            final char[] chars = new char[arity];
            final int[] ints = new int[arity];
            final BooleanTuple<?> allFalse = BooleanTuple.from(flags);
            final ByteTuple<?> zeroBytes = ByteTuple.from(bytes);
            final CharTuple<?> zeroChars = CharTuple.from(chars);
            final IntTuple<?> zeroInts = IntTuple.from(ints);

            for (int i = 0; i < arity; i++) {
                flags[i] = true;
                bytes[i] = Byte.MIN_VALUE;
                chars[i] = Character.MAX_VALUE;
                ints[i] = Integer.MIN_VALUE;
                assertNotEquals(allFalse, BooleanTuple.from(flags));
                assertNotEquals(zeroBytes, ByteTuple.from(bytes));
                assertNotEquals(zeroChars, CharTuple.from(chars));
                assertNotEquals(zeroInts, IntTuple.from(ints));
                flags[i] = false;
                bytes[i] = 0;
                chars[i] = 0;
                ints[i] = 0;
            }

            assertEquals(allFalse, BooleanTuple.from(flags));
            assertEquals(zeroBytes, ByteTuple.from(bytes));
            assertEquals(zeroChars, CharTuple.from(chars));
            assertEquals(zeroInts, IntTuple.from(ints));
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("equalityAndHashCodeCases")
        void equalityAndHashCodeIncludeEveryFieldAcrossAllFamilies(String family, PrimitiveTuple<?> empty, PrimitiveTuple<?> sample,
                PrimitiveTuple<?> equalCopy, PrimitiveTuple<?> differentValue, PrimitiveTuple<?> differentArity, int expectedSampleHash) {
            assertEquals(1, empty.hashCode());
            assertEquals(expectedSampleHash, sample.hashCode());
            assertEquals(equalCopy.hashCode(), sample.hashCode());

            assertTrue(sample.equals(sample));
            assertTrue(sample.equals(equalCopy));
            assertFalse(sample.equals(differentValue));
            assertFalse(sample.equals(differentArity));
            assertFalse(sample.equals(null));
            assertFalse(sample.equals("not a tuple"));
        }

        static Stream<Arguments> equalityAndHashCodeCases() {
            return Stream.of(
                    Arguments.of("boolean", BooleanTuple.of(), BooleanTuple.of(true, false, true), BooleanTuple.of(true, false, true),
                            BooleanTuple.of(true, true, true), BooleanTuple.of(true), java.util.Arrays.hashCode(new boolean[] { true, false, true })),
                    Arguments.of("byte", ByteTuple.of(), ByteTuple.of((byte) 1, (byte) -2), ByteTuple.of((byte) 1, (byte) -2), ByteTuple.of((byte) 1, (byte) 3),
                            ByteTuple.of((byte) 1), java.util.Arrays.hashCode(new byte[] { 1, -2 })),
                    Arguments.of("char", CharTuple.of(), CharTuple.of('A', 'Z'), CharTuple.of('A', 'Z'), CharTuple.of('A', 'B'), CharTuple.of('A'),
                            java.util.Arrays.hashCode(new char[] { 'A', 'Z' })),
                    Arguments.of("short", ShortTuple.of(), ShortTuple.of((short) -5, (short) 9), ShortTuple.of((short) -5, (short) 9),
                            ShortTuple.of((short) -5, (short) 0), ShortTuple.of((short) -5), java.util.Arrays.hashCode(new short[] { -5, 9 })),
                    Arguments.of("int", IntTuple.of(), IntTuple.of(10, 20), IntTuple.of(10, 20), IntTuple.of(10, 21), IntTuple.of(10),
                            java.util.Arrays.hashCode(new int[] { 10, 20 })),
                    Arguments.of("long", LongTuple.of(), LongTuple.of(Long.MIN_VALUE, Long.MAX_VALUE), LongTuple.of(Long.MIN_VALUE, Long.MAX_VALUE),
                            LongTuple.of(Long.MIN_VALUE, 0L), LongTuple.of(Long.MIN_VALUE),
                            java.util.Arrays.hashCode(new long[] { Long.MIN_VALUE, Long.MAX_VALUE })),
                    Arguments.of("float", FloatTuple.of(), FloatTuple.of(Float.NaN, -0.0f), FloatTuple.of(Float.intBitsToFloat(0x7fc00001), -0.0f),
                            FloatTuple.of(Float.NaN, 0.0f), FloatTuple.of(Float.NaN),
                            31 * (31 + mixHash(Float.hashCode(Float.NaN))) + mixHash(Float.hashCode(-0.0f))),
                    Arguments.of("double", DoubleTuple.of(), DoubleTuple.of(Double.NaN, -0.0),
                            DoubleTuple.of(Double.longBitsToDouble(0x7ff8000000000001L), -0.0), DoubleTuple.of(Double.NaN, 0.0), DoubleTuple.of(Double.NaN),
                            31 * (31 + mixHash(Double.hashCode(Double.NaN))) + mixHash(Double.hashCode(-0.0))));
        }

        @Test
        void singletonHashesMatchBooleanArraysAndDistinguishSignedZeros() {
            assertEquals(java.util.Arrays.hashCode(new boolean[] { true }), BooleanTuple.of(true).hashCode());
            assertEquals(java.util.Arrays.hashCode(new boolean[] { false }), BooleanTuple.of(false).hashCode());
            assertNotEquals(FloatTuple.of(0.0f).hashCode(), FloatTuple.of(-0.0f).hashCode());
            assertNotEquals(DoubleTuple.of(0.0).hashCode(), DoubleTuple.of(-0.0).hashCode());
        }

        @Test
        void primitiveFamiliesRemainDistinctEvenWhenHashesMatch() {
            final List<PrimitiveTuple<?>> empty = List.of(BooleanTuple.of(), ByteTuple.of(), CharTuple.of(), ShortTuple.of(), IntTuple.of(), LongTuple.of(),
                    FloatTuple.of(), DoubleTuple.of());
            final List<PrimitiveTuple<?>> zeros = List.of(ByteTuple.of((byte) 0), CharTuple.of('\0'), ShortTuple.of((short) 0), IntTuple.of(0),
                    LongTuple.of(0L), FloatTuple.of(0f), DoubleTuple.of(0d));

            for (final List<PrimitiveTuple<?>> tuples : List.of(empty, zeros)) {
                assertEquals(tuples.size(), Set.copyOf(tuples).size());
                for (final PrimitiveTuple<?> left : tuples) {
                    for (final PrimitiveTuple<?> right : tuples) {
                        if (left != right) {
                            assertEquals(left.hashCode(), right.hashCode());
                            assertNotEquals(left, right);
                        }
                    }
                }
            }
        }

        private static int mixHash(int h) {
            h ^= h >>> 16;
            h *= 0x85ebca6b;
            return h ^ (h >>> 13);
        }
    }

    @Nested
    class ToStringTests {

        @ParameterizedTest(name = "[{index}] {1}")
        @MethodSource("formattedTuples")
        void toStringDelimitsElementsInEncounterOrder(PrimitiveTuple<?> tuple, String expected) {
            assertEquals(expected, tuple.toString());
        }

        @ParameterizedTest
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        @SuppressWarnings("deprecation")
        void floatingTupleTextPreservesFullWidthValues(int arity) {
            final double[] doubles = new double[arity];
            final float[] floats = new float[arity];
            java.util.Arrays.fill(doubles, -1.2345678901234567E-100);
            java.util.Arrays.fill(floats, -1.00000075E-36f);

            assertEquals("(" + String.join(", ", java.util.Collections.nCopies(arity, Double.toString(doubles[0]))) + ")",
                    DoubleTuple.from(doubles).toString());
            assertEquals("(" + String.join(", ", java.util.Collections.nCopies(arity, Float.toString(floats[0]))) + ")", FloatTuple.from(floats).toString());
        }

        static Stream<Arguments> formattedTuples() {
            return Stream.of(Arguments.of(BooleanTuple.of(), "()"), Arguments.of(BooleanTuple.of(true), "(true)"),
                    Arguments.of(BooleanTuple.of(true, false, true), "(true, false, true)"), Arguments.of(ByteTuple.of(), "()"),
                    Arguments.of(ByteTuple.of(Byte.MIN_VALUE), "(-128)"), Arguments.of(ByteTuple.of((byte) 1, (byte) -2, (byte) 3), "(1, -2, 3)"),
                    Arguments.of(CharTuple.of(), "()"), Arguments.of(CharTuple.of('A', 'Z'), "(A, Z)"), Arguments.of(ShortTuple.of(), "()"),
                    Arguments.of(ShortTuple.of((short) -5, (short) 9), "(-5, 9)"), Arguments.of(IntTuple.of(), "()"),
                    Arguments.of(IntTuple.of(10, 20, 30), "(10, 20, 30)"), Arguments.of(LongTuple.of(), "()"),
                    Arguments.of(LongTuple.of(Long.MIN_VALUE, Long.MAX_VALUE), "(" + Long.MIN_VALUE + ", " + Long.MAX_VALUE + ")"),
                    Arguments.of(FloatTuple.of(), "()"), Arguments.of(FloatTuple.of(Float.NaN, -0.0f), "(NaN, -0.0)"), Arguments.of(DoubleTuple.of(), "()"),
                    Arguments.of(DoubleTuple.of(Double.NaN, -0.0, Double.POSITIVE_INFINITY), "(NaN, -0.0, Infinity)"));
        }
    }
}
