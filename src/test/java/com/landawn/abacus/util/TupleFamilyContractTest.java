package com.landawn.abacus.util;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.stream.Stream;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import com.landawn.abacus.util.IntTuple.IntTuple2;

/** Contracts implemented separately by the primitive families, outside the PrimitiveTuple API. */
class TupleFamilyContractTest {

    @Nested
    class OfTests {

        @Test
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

        @Test
        void emptyTupleFailuresNameTheRequestedAggregate() {
            assertEquals("Cannot compute min() for an empty tuple",
                    assertThrows(NoSuchElementException.class, () -> ByteTuple.from((byte[]) null).min()).getMessage());
            assertEquals("Cannot compute max() for an empty tuple",
                    assertThrows(NoSuchElementException.class, () -> IntTuple.from((int[]) null).max()).getMessage());
            assertEquals("Cannot compute lowerMedian() for an empty tuple",
                    assertThrows(NoSuchElementException.class, () -> DoubleTuple.from((double[]) null).lowerMedian()).getMessage());
            assertEquals("Cannot compute median() for an empty tuple",
                    assertThrows(NoSuchElementException.class, () -> DoubleTuple.from((double[]) null).median()).getMessage());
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
        void statisticalMedianReturnsDoubleAndIsNotDeprecated() throws ReflectiveOperationException {
            for (final Class<?> family : List.of(ByteTuple.class, ShortTuple.class, IntTuple.class, LongTuple.class, FloatTuple.class, DoubleTuple.class)) {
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
    class ForEachTests {

        @Test
        void forEachRejectsNullConsumerForEmptyAndNonEmptyTuples() {
            assertThrows(IllegalArgumentException.class, () -> BooleanTuple.from(new boolean[0]).forEach(null));
            assertThrows(IllegalArgumentException.class, () -> BooleanTuple.of(true, false).forEach(null));
            assertThrows(IllegalArgumentException.class, () -> ByteTuple.from(new byte[0]).forEach(null));
            assertThrows(IllegalArgumentException.class, () -> ByteTuple.of((byte) 1, (byte) 2).forEach(null));
            assertThrows(IllegalArgumentException.class, () -> CharTuple.from(new char[0]).forEach(null));
            assertThrows(IllegalArgumentException.class, () -> CharTuple.of('a', 'b').forEach(null));
            assertThrows(IllegalArgumentException.class, () -> DoubleTuple.from(new double[0]).forEach(null));
            assertThrows(IllegalArgumentException.class, () -> DoubleTuple.of(1.0, 2.0).forEach(null));
            assertThrows(IllegalArgumentException.class, () -> FloatTuple.from(new float[0]).forEach(null));
            assertThrows(IllegalArgumentException.class, () -> FloatTuple.of(1.0f, 2.0f).forEach(null));
            assertThrows(IllegalArgumentException.class, () -> IntTuple.from(new int[0]).forEach(null));
            assertThrows(IllegalArgumentException.class, () -> IntTuple.of(1, 2).forEach(null));
            assertThrows(IllegalArgumentException.class, () -> LongTuple.from(new long[0]).forEach(null));
            assertThrows(IllegalArgumentException.class, () -> LongTuple.of(1L, 2L).forEach(null));
            assertThrows(IllegalArgumentException.class, () -> ShortTuple.from(new short[0]).forEach(null));
            assertThrows(IllegalArgumentException.class, () -> ShortTuple.of((short) 1, (short) 2).forEach(null));
        }

        @Test
        void singletonForEachNamesTheMissingAction() {
            assertEquals("'action' cannot be null", assertThrows(IllegalArgumentException.class, () -> BooleanTuple.of(true).forEach(null)).getMessage());
            assertEquals("'action' cannot be null", assertThrows(IllegalArgumentException.class, () -> ByteTuple.of((byte) 1).forEach(null)).getMessage());
            assertEquals("'action' cannot be null", assertThrows(IllegalArgumentException.class, () -> CharTuple.of('a').forEach(null)).getMessage());
            assertEquals("'action' cannot be null", assertThrows(IllegalArgumentException.class, () -> ShortTuple.of((short) 1).forEach(null)).getMessage());
            assertEquals("'action' cannot be null", assertThrows(IllegalArgumentException.class, () -> IntTuple.of(1).forEach(null)).getMessage());
            assertEquals("'action' cannot be null", assertThrows(IllegalArgumentException.class, () -> LongTuple.of(1L).forEach(null)).getMessage());
            assertEquals("'action' cannot be null", assertThrows(IllegalArgumentException.class, () -> FloatTuple.of(1F).forEach(null)).getMessage());
            assertEquals("'action' cannot be null", assertThrows(IllegalArgumentException.class, () -> DoubleTuple.of(1D).forEach(null)).getMessage());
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
    class AcceptTests {

        @Test
        void unpackingAcceptRejectsANullIntPairConsumer() {
            IntTuple2 tuple = IntTuple.of(10, 20);

            assertThrows(IllegalArgumentException.class, () -> tuple.accept((Throwables.IntBiConsumer<RuntimeException>) null));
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

        @Test
        void unpackingMapRejectsANullIntPairMapper() {
            IntTuple2 tuple = IntTuple.of(10, 20);

            assertThrows(IllegalArgumentException.class, () -> tuple.map((Throwables.IntBiFunction<String, RuntimeException>) null));
        }
    }

    @Nested
    class FilterTests {

        @Test
        void unpackingFilterRejectsANullIntPairPredicate() {
            IntTuple2 tuple = IntTuple.of(10, 20);

            assertThrows(IllegalArgumentException.class, () -> tuple.filter((Throwables.IntBiPredicate<RuntimeException>) null));
        }
    }

    @Nested
    class ExportAndEqualityTests {

        @Test
        void booleanExportsAreDetachedAndEqualityIncludesEveryField() {
            BooleanTuple<?> empty = BooleanTuple.of();
            BooleanTuple<?> single = BooleanTuple.of(true);
            BooleanTuple<?> triple = BooleanTuple.of(true, false, true);
            BooleanTuple.BooleanTuple3 tripleCopy = BooleanTuple.of(true, false, true);
            BooleanTuple.BooleanTuple3 tripleDiff = BooleanTuple.of(true, true, true);

            boolean[] exported = triple.toArray();
            assertArrayEquals(new boolean[] { true, false, true }, exported);
            assertNotSame(exported, triple.toArray());
            exported[0] = false;
            assertTrue(triple.toArray()[0]);
            assertArrayEquals(new boolean[0], empty.toArray());

            assertEquals(1, empty.hashCode());
            assertEquals(java.util.Arrays.hashCode(new boolean[] { true }), single.hashCode());
            assertEquals(java.util.Arrays.hashCode(new boolean[] { false }), BooleanTuple.of(false).hashCode());
            assertEquals(tripleCopy.hashCode(), triple.hashCode());

            assertTrue(triple.equals(triple));
            assertTrue(triple.equals(tripleCopy));
            assertFalse(triple.equals(tripleDiff));
            assertFalse(triple.equals(single));
            assertFalse(triple.equals(null));
            assertFalse(triple.equals("not a tuple"));
        }

        @Test
        void byteExportsAreDetachedAndEqualityIncludesBothFields() {
            ByteTuple<?> byteEmpty = ByteTuple.of();
            ByteTuple<?> bytePair = ByteTuple.of((byte) 1, (byte) -2);
            byte[] byteArr = bytePair.toArray();
            assertArrayEquals(new byte[] { 1, -2 }, byteArr);
            assertNotSame(byteArr, bytePair.toArray());
            assertArrayEquals(new byte[0], byteEmpty.toArray());
            assertEquals(1, byteEmpty.hashCode());
            assertEquals(java.util.Arrays.hashCode(new byte[] { 1, -2 }), bytePair.hashCode());
            assertTrue(bytePair.equals(bytePair));
            assertTrue(bytePair.equals(ByteTuple.of((byte) 1, (byte) -2)));
            assertFalse(bytePair.equals(ByteTuple.of((byte) 1, (byte) 3)));
            assertFalse(bytePair.equals(ByteTuple.of((byte) 1)));
            assertFalse(bytePair.equals(null));
        }

        @Test
        void charExportsAreDetachedAndEqualityIncludesBothFields() {
            CharTuple<?> charEmpty = CharTuple.of();
            CharTuple<?> charPair = CharTuple.of('A', 'Z');
            char[] charArr = charPair.toArray();
            assertArrayEquals(new char[] { 'A', 'Z' }, charArr);
            assertNotSame(charArr, charPair.toArray());
            assertArrayEquals(new char[0], charEmpty.toArray());
            assertEquals(1, charEmpty.hashCode());
            assertEquals(java.util.Arrays.hashCode(new char[] { 'A', 'Z' }), charPair.hashCode());
            assertTrue(charPair.equals(charPair));
            assertTrue(charPair.equals(CharTuple.of('A', 'Z')));
            assertFalse(charPair.equals(CharTuple.of('A', 'B')));
            assertFalse(charPair.equals(CharTuple.of('A')));
            assertFalse(charPair.equals(null));
        }

        @Test
        void shortExportsAreDetachedAndEqualityIncludesBothFields() {
            ShortTuple<?> shortEmpty = ShortTuple.of();
            ShortTuple<?> shortPair = ShortTuple.of((short) -5, (short) 9);
            short[] shortArr = shortPair.toArray();
            assertArrayEquals(new short[] { -5, 9 }, shortArr);
            assertNotSame(shortArr, shortPair.toArray());
            assertArrayEquals(new short[0], shortEmpty.toArray());
            assertEquals(1, shortEmpty.hashCode());
            assertEquals(java.util.Arrays.hashCode(new short[] { -5, 9 }), shortPair.hashCode());
            assertTrue(shortPair.equals(shortPair));
            assertTrue(shortPair.equals(ShortTuple.of((short) -5, (short) 9)));
            assertFalse(shortPair.equals(ShortTuple.of((short) -5, (short) 0)));
            assertFalse(shortPair.equals(ShortTuple.of((short) -5)));
            assertFalse(shortPair.equals(null));
        }

        @Test
        void intExportsAreDetachedAndEqualityIncludesBothFields() {
            IntTuple<?> intEmpty = IntTuple.of();
            IntTuple<?> intPair = IntTuple.of(10, 20);
            int[] intArr = intPair.toArray();
            assertArrayEquals(new int[] { 10, 20 }, intArr);
            assertNotSame(intArr, intPair.toArray());
            assertArrayEquals(new int[0], intEmpty.toArray());
            assertEquals(1, intEmpty.hashCode());
            assertEquals(java.util.Arrays.hashCode(new int[] { 10, 20 }), intPair.hashCode());
            assertTrue(intPair.equals(intPair));
            assertTrue(intPair.equals(IntTuple.of(10, 20)));
            assertFalse(intPair.equals(IntTuple.of(10, 21)));
            assertFalse(intPair.equals(IntTuple.of(10)));
            assertFalse(intPair.equals(null));
        }

        @Test
        void longExportsAreDetachedAndEqualityIncludesBothFields() {
            LongTuple<?> longEmpty = LongTuple.of();
            LongTuple<?> longPair = LongTuple.of(Long.MIN_VALUE, Long.MAX_VALUE);
            long[] longArr = longPair.toArray();
            assertArrayEquals(new long[] { Long.MIN_VALUE, Long.MAX_VALUE }, longArr);
            assertNotSame(longArr, longPair.toArray());
            assertArrayEquals(new long[0], longEmpty.toArray());
            assertEquals(1, longEmpty.hashCode());
            assertEquals(java.util.Arrays.hashCode(new long[] { Long.MIN_VALUE, Long.MAX_VALUE }), longPair.hashCode());
            assertTrue(longPair.equals(longPair));
            assertTrue(longPair.equals(LongTuple.of(Long.MIN_VALUE, Long.MAX_VALUE)));
            assertFalse(longPair.equals(LongTuple.of(Long.MIN_VALUE, 0L)));
            assertFalse(longPair.equals(LongTuple.of(Long.MIN_VALUE)));
            assertFalse(longPair.equals(null));
        }

        @Test
        void floatExportsAreDetachedAndEqualityCanonicalizesNaNsButDistinguishesSignedZero() {
            FloatTuple<?> floatEmpty = FloatTuple.of();
            FloatTuple<?> floatNaN = FloatTuple.of(Float.NaN, -0.0f);
            FloatTuple<?> floatPayloadNaN = FloatTuple.of(Float.intBitsToFloat(0x7fc00001), -0.0f);
            float[] floatArr = floatNaN.toArray();
            assertEquals(2, floatArr.length);
            assertNotSame(floatArr, floatNaN.toArray());
            assertArrayEquals(new float[0], floatEmpty.toArray());
            assertEquals(1, floatEmpty.hashCode());
            assertEquals(31 * (31 + mixHash(Float.hashCode(Float.NaN))) + mixHash(Float.hashCode(-0.0f)), floatNaN.hashCode());
            assertEquals(floatNaN.hashCode(), floatPayloadNaN.hashCode());
            assertNotEquals(FloatTuple.of(0.0f).hashCode(), FloatTuple.of(-0.0f).hashCode());
            assertTrue(floatNaN.equals(floatNaN));
            assertTrue(floatNaN.equals(floatPayloadNaN));
            assertFalse(floatNaN.equals(FloatTuple.of(Float.NaN, 0.0f)));
            assertFalse(floatNaN.equals(FloatTuple.of(Float.NaN)));
            assertFalse(floatNaN.equals(null));
        }

        @Test
        void doubleExportsAreDetachedAndEqualityCanonicalizesNaNsButDistinguishesSignedZero() {
            DoubleTuple<?> doubleEmpty = DoubleTuple.of();
            DoubleTuple<?> doubleNaN = DoubleTuple.of(Double.NaN, -0.0);
            DoubleTuple<?> doublePayloadNaN = DoubleTuple.of(Double.longBitsToDouble(0x7ff8000000000001L), -0.0);
            double[] doubleArr = doubleNaN.toArray();
            assertEquals(2, doubleArr.length);
            assertNotSame(doubleArr, doubleNaN.toArray());
            assertArrayEquals(new double[0], doubleEmpty.toArray());
            assertEquals(1, doubleEmpty.hashCode());
            assertEquals(31 * (31 + mixHash(Double.hashCode(Double.NaN))) + mixHash(Double.hashCode(-0.0)), doubleNaN.hashCode());
            assertEquals(doubleNaN.hashCode(), doublePayloadNaN.hashCode());
            assertNotEquals(DoubleTuple.of(0.0).hashCode(), DoubleTuple.of(-0.0).hashCode());
            assertTrue(doubleNaN.equals(doubleNaN));
            assertTrue(doubleNaN.equals(doublePayloadNaN));
            assertFalse(doubleNaN.equals(DoubleTuple.of(Double.NaN, 0.0)));
            assertFalse(doubleNaN.equals(DoubleTuple.of(Double.NaN)));
            assertFalse(doubleNaN.equals(null));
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

        private int mixHash(int h) {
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

        static Stream<Arguments> formattedTuples() {
            return Stream.of(Arguments.of(BooleanTuple.of(), "()"), Arguments.of(BooleanTuple.of(true), "(true)"),
                    Arguments.of(BooleanTuple.of(true, false, true), "(true, false, true)"), Arguments.of(ByteTuple.of(), "()"),
                    Arguments.of(ByteTuple.of((byte) 1, (byte) -2, (byte) 3), "(1, -2, 3)"), Arguments.of(CharTuple.of(), "()"),
                    Arguments.of(CharTuple.of('A', 'Z'), "(A, Z)"), Arguments.of(ShortTuple.of(), "()"),
                    Arguments.of(ShortTuple.of((short) -5, (short) 9), "(-5, 9)"), Arguments.of(IntTuple.of(), "()"),
                    Arguments.of(IntTuple.of(10, 20, 30), "(10, 20, 30)"), Arguments.of(LongTuple.of(), "()"),
                    Arguments.of(LongTuple.of(Long.MIN_VALUE, Long.MAX_VALUE), "(" + Long.MIN_VALUE + ", " + Long.MAX_VALUE + ")"),
                    Arguments.of(FloatTuple.of(), "()"), Arguments.of(FloatTuple.of(Float.NaN, -0.0f), "(NaN, -0.0)"), Arguments.of(DoubleTuple.of(), "()"),
                    Arguments.of(DoubleTuple.of(Double.NaN, -0.0, Double.POSITIVE_INFINITY), "(NaN, -0.0, Infinity)"));
        }
    }
}
