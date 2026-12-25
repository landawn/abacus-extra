package com.landawn.abacus.util;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Random;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

class SmallTupleContractTest {

    @Nested
    class AggregateTests {

        @Test
        void bytePairExtremaAndLowerMedianCoverEveryPairOfSignedValues() {
            for (int first = Byte.MIN_VALUE; first <= Byte.MAX_VALUE; first++) {
                for (int second = Byte.MIN_VALUE; second <= Byte.MAX_VALUE; second++) {
                    final ByteTuple.ByteTuple2 pair = ByteTuple.of((byte) first, (byte) second);
                    final int smaller = first < second ? first : second;
                    assertEquals(smaller, pair.min());
                    assertEquals(smaller, pair.lowerMedian());
                    assertEquals(first > second ? first : second, pair.max());
                    assertEquals((first + second) / 2d, pair.average().getAsDouble());
                }
            }
        }

        @Test
        void highBitReversesTheOrderOfShortAndCharPairsWithIdenticalBits() {
            for (int low = 0; low <= Short.MAX_VALUE; low++) {
                final int high = low | 0x8000;
                final CharTuple.CharTuple2 chars = CharTuple.of((char) high, (char) low);
                final ShortTuple.ShortTuple2 shorts = ShortTuple.of((short) high, (short) low);

                assertEquals((char) low, chars.min());
                assertEquals((char) low, chars.lowerMedian());
                assertEquals((char) high, chars.max());
                assertEquals((high + low) / 2d, chars.average().getAsDouble());
                assertEquals((short) high, shorts.min());
                assertEquals((short) high, shorts.lowerMedian());
                assertEquals((short) low, shorts.max());
                assertEquals(((short) high + low) / 2d, shorts.average().getAsDouble());
            }
        }

        @ParameterizedTest(name = "{0} arity {1}")
        @MethodSource("smallNumericFamilyArities")
        @SuppressWarnings("deprecation")
        void smallNumericAggregatesMatchAnIndependentOracleAtEveryArity(String family, int arity, int minValue, int maxValue) {
            for (final int[] input : aggregateInputs(arity, minValue, maxValue)) {
                final int[] sorted = input.clone();
                java.util.Arrays.sort(sorted);
                final int sum = java.util.Arrays.stream(input).sum();
                final double expectedAverage = (double) sum / arity;
                final double expectedMedian = (sorted[(arity - 1) / 2] + sorted[arity / 2]) / 2d;
                final int expectedLowerMedian = sorted[(arity - 1) / 2];

                switch (family) {
                    case "byte" -> {
                        final byte[] values = new byte[arity];
                        for (int i = 0; i < arity; i++) {
                            values[i] = (byte) input[i];
                        }
                        final ByteTuple<?> tuple = ByteTuple.from(values);
                        assertEquals(sorted[0], tuple.min());
                        assertEquals(sorted[arity - 1], tuple.max());
                        assertEquals(sum, tuple.sum());
                        assertEquals(expectedAverage, tuple.average().getAsDouble());
                        assertEquals(expectedMedian, tuple.median());
                        assertEquals(expectedLowerMedian, tuple.lowerMedian());
                        assertArrayEquals(values, tuple.toArray());
                        assertArrayEquals(values, tuple.stream().toArray());
                    }
                    case "char" -> {
                        final char[] values = new char[arity];
                        for (int i = 0; i < arity; i++) {
                            values[i] = (char) input[i];
                        }
                        final CharTuple<?> tuple = CharTuple.from(values);
                        assertEquals(sorted[0], tuple.min());
                        assertEquals(sorted[arity - 1], tuple.max());
                        assertEquals(sum, tuple.sum());
                        assertEquals(expectedAverage, tuple.average().getAsDouble());
                        assertEquals(expectedMedian, tuple.median());
                        assertEquals(expectedLowerMedian, tuple.lowerMedian());
                        assertArrayEquals(values, tuple.toArray());
                        assertArrayEquals(values, tuple.stream().toArray());
                    }
                    case "short" -> {
                        final short[] values = new short[arity];
                        for (int i = 0; i < arity; i++) {
                            values[i] = (short) input[i];
                        }
                        final ShortTuple<?> tuple = ShortTuple.from(values);
                        assertEquals(sorted[0], tuple.min());
                        assertEquals(sorted[arity - 1], tuple.max());
                        assertEquals(sum, tuple.sum());
                        assertEquals(expectedAverage, tuple.average().getAsDouble());
                        assertEquals(expectedMedian, tuple.median());
                        assertEquals(expectedLowerMedian, tuple.lowerMedian());
                        assertArrayEquals(values, tuple.toArray());
                        assertArrayEquals(values, tuple.stream().toArray());
                    }
                    default -> throw new AssertionError("Unexpected family: " + family);
                }
            }
        }

        static Stream<Arguments> smallNumericFamilyArities() {
            return Stream
                    .of(Arguments.of("byte", (int) Byte.MIN_VALUE, (int) Byte.MAX_VALUE),
                            Arguments.of("char", (int) Character.MIN_VALUE, (int) Character.MAX_VALUE),
                            Arguments.of("short", (int) Short.MIN_VALUE, (int) Short.MAX_VALUE))
                    .flatMap(spec -> {
                        final Object[] args = spec.get();
                        return IntStream.rangeClosed(1, 9).mapToObj(arity -> Arguments.of(args[0], arity, args[1], args[2]));
                    });
        }
    }

    @Nested
    class MedianTests {

        @ParameterizedTest(name = "arity {0}")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        @SuppressWarnings("deprecation")
        void medianPreservesOriginalOrder(final int arity) {
            final byte[] byteValues = { Byte.MAX_VALUE, Byte.MIN_VALUE, 2, -2, 0, 3, -3, 1, -1 };
            final short[] shortValues = { Short.MAX_VALUE, Short.MIN_VALUE, 2000, -2000, 0, 3000, -3000, 1000, -1000 };

            final byte[] expectedBytes = java.util.Arrays.copyOf(byteValues, arity);
            final short[] expectedShorts = java.util.Arrays.copyOf(shortValues, arity);
            final ByteTuple<?> byteTuple = ByteTuple.from(expectedBytes);
            final ShortTuple<?> shortTuple = ShortTuple.from(expectedShorts);
            final byte[] sortedBytes = expectedBytes.clone();
            final short[] sortedShorts = expectedShorts.clone();
            java.util.Arrays.sort(sortedBytes);
            java.util.Arrays.sort(sortedShorts);

            assertEquals((sortedBytes[(arity - 1) / 2] + sortedBytes[arity / 2]) / 2d, byteTuple.median());
            assertEquals((sortedShorts[(arity - 1) / 2] + sortedShorts[arity / 2]) / 2d, shortTuple.median());
            assertArrayEquals(expectedBytes, byteTuple.toArray());
            assertArrayEquals(expectedShorts, shortTuple.toArray());
            assertArrayEquals(expectedBytes, byteTuple.stream().toArray());
            assertArrayEquals(expectedShorts, shortTuple.stream().toArray());
        }

        @ParameterizedTest(name = "arity {0}")
        @ValueSource(ints = { 6, 7, 8, 9 })
        @SuppressWarnings("deprecation")
        void medianSelectionsPreserveDescendingStreamOrder(int arity) {
            final byte[] bytes = new byte[arity];
            final short[] shorts = new short[arity];
            final char[] chars = new char[arity];
            for (int i = 0; i < arity; i++) {
                bytes[i] = (byte) (50 - i * 11);
                shorts[i] = (short) (5000 - i * 1111);
                chars[i] = (char) ('z' - i * 3);
            }

            final ByteTuple<?> bt = ByteTuple.from(bytes);
            final ShortTuple<?> st = ShortTuple.from(shorts);
            final CharTuple<?> ct = CharTuple.from(chars);

            assertEquals(N.median(bytes), bt.median());
            assertEquals(N.lowerMedian(bytes), bt.lowerMedian());
            assertEquals(N.median(shorts), st.median());
            assertEquals(N.lowerMedian(shorts), st.lowerMedian());
            // These code units are in descending order, so the two middle positions are already known.
            assertEquals((chars[(arity - 1) / 2] + chars[arity / 2]) / 2d, ct.median());
            assertEquals(N.lowerMedian(chars), ct.lowerMedian());

            assertArrayEquals(bytes, bt.stream().toArray());
            assertArrayEquals(shorts, st.stream().toArray());
            assertArrayEquals(chars, ct.stream().toArray());
        }
    }

    @Nested
    class ReversedTests {

        @Test
        void charReversalReversesSurrogateCodeUnitsIndividually() {
            final char[] supplementaryCharacter = Character.toChars(0x1F600);
            final CharTuple.CharTuple3 tuple = CharTuple.of(supplementaryCharacter[0], supplementaryCharacter[1], 'x');

            assertArrayEquals(new char[] { 'x', supplementaryCharacter[1], supplementaryCharacter[0] }, tuple.reversed().toArray());
            assertEquals(tuple, tuple.reversed().reversed());
            assertArrayEquals(new char[] { supplementaryCharacter[0], supplementaryCharacter[1], 'x' }, tuple.toArray());
        }
    }

    @Nested
    class ExportTests {

        @Test
        @SuppressWarnings("deprecation")
        void booleanExportsStayDetached() {
            final boolean[] values = { true, false, false, true, false, true, true, false, true };

            for (int arity = 0; arity <= values.length; arity++) {
                final boolean[] expected = java.util.Arrays.copyOf(values, arity);
                final BooleanTuple<?> tuple = BooleanTuple.from(expected);
                final boolean[] exported = tuple.toArray();
                final BooleanList list = tuple.toList();

                assertArrayEquals(expected, exported);
                assertArrayEquals(expected, list.toArray());
                assertNotSame(exported, tuple.toArray());
                assertNotSame(list, tuple.toList());

                if (arity > 0) {
                    exported[0] = !exported[0];
                    list.set(0, !expected[0]);
                    assertArrayEquals(expected, tuple.toArray());
                    assertArrayEquals(expected, tuple.toList().toArray());
                }

                assertEquals(BooleanList.of(expected).boxed(), tuple.stream().toList());
            }
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("smallNumericExportCases")
        @SuppressWarnings("deprecation")
        void smallNumericExportsAndLowerMedianPreserveOrder(String family, int[] rawValues, int[] expectedMedians) {
            for (int arity = 0; arity <= rawValues.length; arity++) {
                switch (family) {
                    case "byte" -> {
                        final byte[] expected = new byte[arity];
                        for (int i = 0; i < arity; i++) {
                            expected[i] = (byte) rawValues[i];
                        }
                        final ByteTuple<?> tuple = ByteTuple.from(expected);
                        final byte[] exported = tuple.toArray();
                        final ByteList list = tuple.toList();

                        assertArrayEquals(expected, exported);
                        assertArrayEquals(expected, list.toArray());
                        assertNotSame(exported, tuple.toArray());
                        assertNotSame(list, tuple.toList());

                        if (arity == 0) {
                            assertThrows(NoSuchElementException.class, tuple::lowerMedian);
                        } else {
                            exported[0] = 11;
                            list.set(0, (byte) 12);
                            assertArrayEquals(expected, tuple.toArray());
                            assertArrayEquals(expected, tuple.toList().toArray());
                            assertEquals((byte) expectedMedians[arity - 1], tuple.lowerMedian());
                        }

                        assertArrayEquals(expected, tuple.toArray());
                        assertArrayEquals(expected, tuple.stream().toArray());
                    }
                    case "char" -> {
                        final char[] expected = new char[arity];
                        for (int i = 0; i < arity; i++) {
                            expected[i] = (char) rawValues[i];
                        }
                        final CharTuple<?> tuple = CharTuple.from(expected);
                        final char[] exported = tuple.toArray();
                        final CharList list = tuple.toList();

                        assertArrayEquals(expected, exported);
                        assertArrayEquals(expected, list.toArray());
                        assertNotSame(exported, tuple.toArray());
                        assertNotSame(list, tuple.toList());

                        if (arity == 0) {
                            assertThrows(NoSuchElementException.class, tuple::lowerMedian);
                        } else {
                            exported[0] = 11;
                            list.set(0, (char) 12);
                            assertArrayEquals(expected, tuple.toArray());
                            assertArrayEquals(expected, tuple.toList().toArray());
                            assertEquals((char) expectedMedians[arity - 1], tuple.lowerMedian());
                        }

                        assertArrayEquals(expected, tuple.toArray());
                        assertArrayEquals(expected, tuple.stream().toArray());
                    }
                    case "short" -> {
                        final short[] expected = new short[arity];
                        for (int i = 0; i < arity; i++) {
                            expected[i] = (short) rawValues[i];
                        }
                        final ShortTuple<?> tuple = ShortTuple.from(expected);
                        final short[] exported = tuple.toArray();
                        final ShortList list = tuple.toList();

                        assertArrayEquals(expected, exported);
                        assertArrayEquals(expected, list.toArray());
                        assertNotSame(exported, tuple.toArray());
                        assertNotSame(list, tuple.toList());

                        if (arity == 0) {
                            assertThrows(NoSuchElementException.class, tuple::lowerMedian);
                        } else {
                            exported[0] = 11;
                            list.set(0, (short) 12);
                            assertArrayEquals(expected, tuple.toArray());
                            assertArrayEquals(expected, tuple.toList().toArray());
                            assertEquals((short) expectedMedians[arity - 1], tuple.lowerMedian());
                        }

                        assertArrayEquals(expected, tuple.toArray());
                        assertArrayEquals(expected, tuple.stream().toArray());
                    }
                    default -> throw new AssertionError("Unexpected family: " + family);
                }
            }
        }

        static Stream<Arguments> smallNumericExportCases() {
            return Stream.of(
                    Arguments.of("byte", new int[] { Byte.MAX_VALUE, Byte.MIN_VALUE, 0, -1, 1, Byte.MIN_VALUE, Byte.MAX_VALUE, 42, -42 },
                            new int[] { Byte.MAX_VALUE, Byte.MIN_VALUE, 0, -1, 0, -1, 0, 0, 0 }),
                    Arguments.of("char", new int[] { Character.MAX_VALUE, 0, 0x8000, 127, 128, 0xD800, 0xDFFF, 1, Character.MAX_VALUE },
                            new int[] { Character.MAX_VALUE, 0, 0x8000, 127, 128, 128, 0x8000, 128, 0x8000 }),
                    Arguments.of("short", new int[] { Short.MAX_VALUE, Short.MIN_VALUE, 0, -1, 1, Short.MIN_VALUE, Short.MAX_VALUE, 1024, -1024 },
                            new int[] { Short.MAX_VALUE, Short.MIN_VALUE, 0, -1, 0, -1, 0, 0, 0 }));
        }
    }

    @Nested
    class ForEachTests {

        @ParameterizedTest(name = "arity {0}")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        @SuppressWarnings("deprecation")
        void forEachStopsImmediatelyAndPropagatesTheOriginalCheckedExceptionAtEveryArity(final int arity) {
            final boolean[] booleans = { true, false, true, true, false, false, true, false, true };
            final byte[] bytes = { Byte.MIN_VALUE, 1, -2, 3, -4, 5, -6, 7, Byte.MAX_VALUE };
            final char[] chars = { 0, 'a', 'b', 'c', 'd', 'e', 'f', 'g', Character.MAX_VALUE };
            final short[] shorts = { Short.MIN_VALUE, 1, -2, 3, -4, 5, -6, 7, Short.MAX_VALUE };

            final int stopAfter = Math.min(2, arity);
            final int[] calls = new int[4];
            final IOException failure = new IOException("callback failure");
            final BooleanTuple<?> booleanTuple = BooleanTuple.from(java.util.Arrays.copyOf(booleans, arity));
            final ByteTuple<?> byteTuple = ByteTuple.from(java.util.Arrays.copyOf(bytes, arity));
            final CharTuple<?> charTuple = CharTuple.from(java.util.Arrays.copyOf(chars, arity));
            final ShortTuple<?> shortTuple = ShortTuple.from(java.util.Arrays.copyOf(shorts, arity));

            assertSame(failure, assertThrows(IOException.class, () -> booleanTuple.forEach(value -> {
                assertEquals(booleans[calls[0]++], value);
                if (calls[0] == stopAfter) {
                    throw failure;
                }
            })));
            assertSame(failure, assertThrows(IOException.class, () -> byteTuple.forEach(value -> {
                assertEquals(bytes[calls[1]++], value);
                if (calls[1] == stopAfter) {
                    throw failure;
                }
            })));
            assertSame(failure, assertThrows(IOException.class, () -> charTuple.forEach(value -> {
                assertEquals(chars[calls[2]++], value);
                if (calls[2] == stopAfter) {
                    throw failure;
                }
            })));
            assertSame(failure, assertThrows(IOException.class, () -> shortTuple.forEach(value -> {
                assertEquals(shorts[calls[3]++], value);
                if (calls[3] == stopAfter) {
                    throw failure;
                }
            })));
            assertArrayEquals(new int[] { stopAfter, stopAfter, stopAfter, stopAfter }, calls);
        }

        @Test
        void singletonForEachVisitsTheFieldOnce() {
            final BooleanTuple.BooleanTuple1 booleanTuple = BooleanTuple.of(true);
            final ByteTuple.ByteTuple1 byteTuple = ByteTuple.of(Byte.MIN_VALUE);
            final CharTuple.CharTuple1 charTuple = CharTuple.of(Character.MAX_VALUE);
            final ShortTuple.ShortTuple1 shortTuple = ShortTuple.of(Short.MIN_VALUE);
            final int[] calls = new int[4];

            booleanTuple.forEach(value -> {
                assertEquals(true, value);
                calls[0]++;
            });
            byteTuple.forEach(value -> {
                assertEquals(Byte.MIN_VALUE, value);
                calls[1]++;
            });
            charTuple.forEach(value -> {
                assertEquals(Character.MAX_VALUE, value);
                calls[2]++;
            });
            shortTuple.forEach(value -> {
                assertEquals(Short.MIN_VALUE, value);
                calls[3]++;
            });
            assertArrayEquals(new int[] { 1, 1, 1, 1 }, calls);
        }
    }

    @Nested
    class ValueContractTests {

        @Test
        @SuppressWarnings("deprecation")
        void integralHashesIncludeEveryFieldInOrderEvenAfterOverflow() {
            final byte[] bytes = { Byte.MIN_VALUE, Byte.MAX_VALUE, -1, 0, 1, 86, -65, 2, -3 };
            final char[] chars = { Character.MAX_VALUE, 0x8000, 0, 0x7fff, 1, 0xd800, 0xdc00, 17, 65534 };
            final short[] shorts = { Short.MIN_VALUE, Short.MAX_VALUE, -1, 0, 1, 16000, -6000, 10, -100 };

            for (int arity = 0; arity <= 9; arity++) {
                final byte[] b = java.util.Arrays.copyOf(bytes, arity);
                final char[] c = java.util.Arrays.copyOf(chars, arity);
                final short[] s = java.util.Arrays.copyOf(shorts, arity);

                assertEquals(java.util.Arrays.hashCode(b), ByteTuple.from(b).hashCode());
                assertEquals(java.util.Arrays.hashCode(c), CharTuple.from(c).hashCode());
                assertEquals(java.util.Arrays.hashCode(s), ShortTuple.from(s).hashCode());
            }

            // Seed 1 distinguishes leading zeros across different arities (unlike seed 0).
            assertNotEquals(ByteTuple.of((byte) 0).hashCode(), ByteTuple.of((byte) 0, (byte) 0).hashCode());
            assertNotEquals(ByteTuple.of((byte) 7).hashCode(), ByteTuple.of((byte) 0, (byte) 7).hashCode());
            assertNotEquals(CharTuple.of('\0').hashCode(), CharTuple.of('\0', '\0').hashCode());
            assertNotEquals(CharTuple.of('A').hashCode(), CharTuple.of('\0', 'A').hashCode());
            assertNotEquals(ShortTuple.of((short) 0).hashCode(), ShortTuple.of((short) 0, (short) 0).hashCode());
            assertNotEquals(ShortTuple.of((short) 7).hashCode(), ShortTuple.of((short) 0, (short) 7).hashCode());
        }

        @Test
        @SuppressWarnings("deprecation")
        void everyBooleanPatternPreservesValueAndHashContractsAcrossAllArities() {
            for (int arity = 0; arity <= 9; arity++) {
                for (int pattern = 0; pattern < 1 << arity; pattern++) {
                    final boolean[] values = new boolean[arity];
                    final boolean[] reversed = new boolean[arity];

                    for (int i = 0; i < arity; i++) {
                        values[i] = (pattern & 1 << i) != 0;
                        reversed[arity - i - 1] = values[i];
                    }

                    final BooleanTuple<?> tuple = BooleanTuple.from(values);
                    final BooleanTuple<?> copy = BooleanTuple.from(values.clone());

                    assertEquals(arity, tuple.arity());
                    assertEquals(pattern != 0, tuple.contains(true));
                    assertEquals(arity > 0 && pattern != (1 << arity) - 1, tuple.contains(false));
                    assertEquals(tuple, copy);
                    assertEquals(tuple.hashCode(), copy.hashCode());
                    assertEquals(java.util.Arrays.hashCode(values), tuple.hashCode());
                    assertArrayEquals(values, tuple.toArray());
                    assertArrayEquals(reversed, tuple.reversed().toArray());
                    assertEquals(tuple, tuple.reversed().reversed());
                }
            }
        }
    }

    private static List<int[]> aggregateInputs(final int arity, final int minValue, final int maxValue) {
        final List<int[]> inputs = new ArrayList<>();

        for (final int repeated : new int[] { minValue, maxValue, 0 }) {
            final int[] values = new int[arity];
            java.util.Arrays.fill(values, repeated);
            inputs.add(values);
        }

        final int[] alternating = new int[arity];
        for (int i = 0; i < arity; i++) {
            alternating[i] = i % 2 == 0 ? minValue : maxValue;
        }
        inputs.add(alternating);

        for (int position = 0; position < arity; position++) {
            final int[] minimumAtPosition = new int[arity];
            final int[] maximumAtPosition = new int[arity];
            java.util.Arrays.fill(minimumAtPosition, maxValue);
            java.util.Arrays.fill(maximumAtPosition, minValue);
            minimumAtPosition[position] = minValue;
            maximumAtPosition[position] = maxValue;
            inputs.add(minimumAtPosition);
            inputs.add(maximumAtPosition);
        }

        final Random random = new Random(0x5EEDL + arity + minValue);
        for (int sample = 0; sample < 32; sample++) {
            final int[] values = new int[arity];
            for (int i = 0; i < arity; i++) {
                values[i] = minValue + random.nextInt(maxValue - minValue + 1);
            }
            inputs.add(values);
        }

        return inputs;
    }
}
