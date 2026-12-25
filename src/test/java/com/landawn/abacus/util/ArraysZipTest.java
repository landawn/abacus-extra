/*
 * Copyright (C) 2026 HaiYang Li
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except
 * in compliance with the License. You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under the License
 * is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express
 * or implied. See the License for the specific language governing permissions and limitations under
 * the License.
 */
package com.landawn.abacus.util;

import static com.landawn.abacus.util.ArrayTestSupport.ITERATIONS;
import static com.landawn.abacus.util.ArrayTestSupport.arrayMethod;
import static com.landawn.abacus.util.ArrayTestSupport.arrayType;
import static com.landawn.abacus.util.ArrayTestSupport.arrayWithDimensions;
import static com.landawn.abacus.util.ArrayTestSupport.callback;
import static com.landawn.abacus.util.ArrayTestSupport.invokeArrayMethod;
import static com.landawn.abacus.util.ArrayTestSupport.nestedArray;
import static com.landawn.abacus.util.ArrayTestSupport.primitiveArray;
import static com.landawn.abacus.util.ArrayTestSupport.primitiveValue;
import static com.landawn.abacus.util.ArrayTestSupport.randomIntArray;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import com.landawn.abacus.util.Arrays.ff;
import com.landawn.abacus.util.Arrays.fff;

class ArraysZipTest {

    @Nested
    class PrimitiveZipOracleTests {

        @ParameterizedTest(name = "{0}, dimension {1}, {2} operands, defaults={3}")
        @MethodSource("com.landawn.abacus.util.ArraysZipTest#raggedZipCases")
        void preservesRaggedShapesCallbackOrderDefaultsAndInputs(final Class<?> elementType, final int dimensions, final int operands, final boolean padded)
                throws Throwable {
            final int parameterCount = operands * (padded ? 2 : 1) + 1;
            final java.lang.reflect.Method method = arrayMethod("zip", elementType, dimensions, parameterCount);
            final Object[] fixtures = zipFixtures(elementType, dimensions);
            final Object[] defaults = new Object[operands];
            for (int i = 0; i < operands; i++) {
                defaults[i] = primitiveValue(elementType, 9 + i);
            }
            final Object marker = primitiveValue(elementType, 42);
            final int combinations = operands == 2 ? fixtures.length * fixtures.length : fixtures.length * fixtures.length * fixtures.length;
            for (int scenario = 0; scenario < combinations; scenario++) {
                final Object[] inputs = new Object[operands];
                int choices = scenario;
                for (int i = 0; i < operands; i++) {
                    inputs[i] = fixtures[choices % fixtures.length];
                    choices /= fixtures.length;
                }
                final List<List<Object>> expectedCalls = new java.util.ArrayList<>();
                final Object expected = expectedZip(elementType, dimensions, inputs, defaults, padded, marker, expectedCalls);
                final String inputsBefore = java.util.Arrays.deepToString(inputs);
                final List<List<Object>> actualCalls = new java.util.ArrayList<>();
                final Object function = callback(method.getParameterTypes()[parameterCount - 1], values -> {
                    actualCalls.add(java.util.Arrays.asList(values.clone()));
                    return marker;
                });
                final Object[] arguments = new Object[parameterCount];
                System.arraycopy(inputs, 0, arguments, 0, operands);
                if (padded) {
                    System.arraycopy(defaults, 0, arguments, operands, operands);
                }
                arguments[parameterCount - 1] = function;
                final Object actual = invokeArrayMethod(method, arguments);
                assertArrayEquals(new Object[] { expected }, new Object[] { actual }, "scenario " + scenario);
                assertEquals(expectedCalls, actualCalls, "callback order and values for scenario " + scenario);
                assertEquals(inputsBefore, java.util.Arrays.deepToString(inputs), "zip must preserve input arrays");
            }
        }
    }

    @Nested
    class BooleanArrayTests {

        @Test
        void appliesBooleanLogicalOperatorsAcrossAritiesAndDimensions() {
            final boolean[] a = { true, false, true, false };
            final boolean[] b = { false, true, true, false };
            final boolean[] c = { true, true, false, false };

            assertArrayEquals(new boolean[] { false, false, true, false }, Arrays.zip(a, b, (x, y) -> x && y));
            assertArrayEquals(new boolean[] { true, true, true, false }, Arrays.zip(a, b, (x, y) -> x || y));
            assertArrayEquals(new boolean[] { true, true, false, false }, Arrays.zip(a, b, (x, y) -> x ^ y));
            assertArrayEquals(new boolean[] { true, true, false, false }, Arrays.zip(a, b, c, (x, y, z) -> (x || y) && z));

            final boolean[][] gridA = { { true, false }, { false, true } };
            final boolean[][] gridB = { { false, true }, { true, false } };
            assertArrayEquals(new boolean[][] { { true, true }, { true, true } }, Arrays.zip(gridA, gridB, (x, y) -> x ^ y));

            final boolean[][][] cubeA = { { { true, false } } };
            final boolean[][][] cubeB = { { { false, true } } };
            final boolean[][][] cubeC = { { { true, true } } };
            assertArrayEquals(new boolean[][][] { { { false, false } } }, Arrays.zip(cubeA, cubeB, cubeC, (x, y, z) -> x ^ y ^ z));
        }

        @Test
        void propagatesCallbackFailureAcrossDimensionsAndArities() {
            final RuntimeException failure = new RuntimeException("Test exception");
            final Throwables.BooleanBinaryOperator<RuntimeException> binaryError = (x, y) -> {
                throw failure;
            };
            final Throwables.BooleanTernaryOperator<RuntimeException> ternaryError = (x, y, z) -> {
                throw failure;
            };

            assertSame(failure, assertThrows(RuntimeException.class, () -> Arrays.zip(new boolean[] { true }, new boolean[] { false }, binaryError)));
            assertSame(failure, assertThrows(RuntimeException.class,
                    () -> Arrays.zip(new boolean[] { true }, new boolean[] { false }, new boolean[] { true }, ternaryError)));
            assertSame(failure,
                    assertThrows(RuntimeException.class, () -> Arrays.zip(new boolean[][] { { true } }, new boolean[][] { { false } }, binaryError)));
            assertSame(failure, assertThrows(RuntimeException.class,
                    () -> Arrays.zip(new boolean[][][] { { { true } } }, new boolean[][][] { { { false } } }, binaryError)));
        }
    }

    @Nested
    class CharArrayTests {

        @Test
        void appliesCharacterCaseSelectionAndArithmetic() {
            final char[] left = { 'a', 'B', 'c' };
            final char[] right = { 'x', 'y', 'z' };
            assertArrayEquals(new char[] { 'a', 'y', 'c' }, Arrays.zip(left, right, (x, y) -> Character.isLowerCase(x) ? x : y));

            final char[] upper = { 'A', 'B', 'C', 'D' };
            final char[] shift = { 'X', 'Y', 'Z' };
            final char[] digits = { '1', '2' };
            assertArrayEquals(new char[] { 'X', 'Z', '\\' }, Arrays.zip(upper, shift, (x, y) -> (char) (x + y - 'A')));
            assertArrayEquals(new char[] { 'Y', '\\' }, Arrays.zip(upper, shift, digits, (x, y, z) -> (char) (x + y + z - 'A' - '0')));

            final char[][] gridA = { { 'A', 'B' }, { 'C', 'D' } };
            final char[][] gridB = { { 'X', 'Y' }, { '1', '2' } };
            final char[][] gridC = { { 'a', 'b' }, { 'c', 'd' } };
            assertArrayEquals(new char[][] { { 'S', 'T' }, { 'G', 'H' } }, Arrays.zip(gridA, gridB, gridC, (x, y, z) -> (char) ((x + y + z) / 3)));
        }

        @Test
        void propagatesCheckedCallbackFailure() {
            final char[] a = { 'A', 'B', 'C' };
            final char[] b = { 'X', 'Y', 'Z' };
            final Exception failure = new Exception("Test exception");

            final Exception thrown = assertThrows(Exception.class, () -> Arrays.zip(a, b, (Throwables.CharBinaryOperator<Exception>) (x, y) -> {
                throw failure;
            }));
            assertSame(failure, thrown);
        }
    }

    @Nested
    class ByteArrayTests {

        @Test
        void paddedGridAndCubeSumsWrapAtTheByteBoundary() {
            final byte[][] left2d = { { 1, 2 }, { 3 } };
            final byte[][] right2d = { { 10 }, { 20, 30 }, { 40, 50 } };

            final byte[][] zipped2d = Arrays.zip(left2d, right2d, (byte) 100, (byte) 0, (x, y) -> (byte) (x + y));

            assertArrayEquals(new byte[] { 11, 2 }, zipped2d[0]);
            assertArrayEquals(new byte[] { 23, -126 }, zipped2d[1]);
            assertArrayEquals(new byte[] { -116, -106 }, zipped2d[2]);

            final byte[][][] left3d = { { { 1 }, { 2 } } };
            final byte[][][] right3d = { { { 10, 20 } }, { { 30 } } };

            final byte[][][] zipped3d = Arrays.zip(left3d, right3d, (byte) 100, (byte) 0, (x, y) -> (byte) (x + y));

            assertArrayEquals(new byte[] { 11, 120 }, zipped3d[0][0]);
            assertArrayEquals(new byte[] { 2 }, zipped3d[0][1]);
            assertArrayEquals(new byte[] { -126 }, zipped3d[1][0]);
        }
    }

    @Nested
    class ShortArrayTests {

        @Test
        void appliesShortArithmeticAndWrapsOnOverflow() {
            final short[] a = { Short.MAX_VALUE, 10, 20 };
            final short[] b = { 1, 5, 15 };
            assertArrayEquals(new short[] { Short.MIN_VALUE, 15, 35 }, Arrays.zip(a, b, (x, y) -> (short) (x + y)));
            assertArrayEquals(new short[] { Short.MAX_VALUE - 1, 5, 5 }, Arrays.zip(a, b, (x, y) -> (short) (x - y)));
        }
    }

    @Nested
    class IntArrayTests {

        @Test
        void elementwiseAdditionPreservesInputsAndTruncatesToTheirCommonLength() {
            final java.util.Random r = new java.util.Random(42L);

            for (int it = 0; it < ITERATIONS; it++) {
                final int lenA = r.nextInt(50);
                final int lenB = r.nextInt(50);
                final int[] a = randomIntArray(r, lenA);
                final int[] b = randomIntArray(r, lenB);
                final int[] snapA = a.clone();
                final int[] snapB = b.clone();

                final int[] zipped = Arrays.zip(a, b, (x, y) -> x + y);

                assertArrayEquals(snapA, a, "zip must not mutate a");
                assertArrayEquals(snapB, b, "zip must not mutate b");
                assertEquals(Math.min(lenA, lenB), zipped.length, "zip length is min of inputs");
                for (int i = 0; i < zipped.length; i++) {
                    assertEquals(a[i] + b[i], zipped[i], "zip element-wise at i=" + i);
                }
            }
        }

        @Test
        void addingOneReachesTheMaximumAndThenWrapsToTheMinimum() {
            final int[] maxValues = { Integer.MAX_VALUE, Integer.MAX_VALUE - 1 };
            final int[] ones = { 1, 1 };

            final int[] overflowResult = Arrays.zip(maxValues, ones, (x, y) -> x + y);
            assertEquals(Integer.MIN_VALUE, overflowResult[0]);
            assertEquals(Integer.MAX_VALUE, overflowResult[1]);
        }

        @Test
        void appliesRemainderAndBitwiseOperatorsToCorrespondingElements() {
            final int[] a = { 2, 4, 6, 8 };
            final int[] b = { 1, 3, 5, 7 };

            assertArrayEquals(new int[] { 0, 1, 1, 1 }, Arrays.zip(a, b, (x, y) -> x % y));
            assertArrayEquals(new int[] { 0, 0, 4, 0 }, Arrays.zip(a, b, (x, y) -> x & y));
            assertArrayEquals(new int[] { 3, 7, 7, 15 }, Arrays.zip(a, b, (x, y) -> x | y));
            assertArrayEquals(new int[] { 3, 7, 3, 15 }, Arrays.zip(a, b, (x, y) -> x ^ y));
        }

        @Test
        void propagatesDivisionByZero() {
            final int[] a = { 10, 20, 30 };
            final int[] b = { 2, 0, 5 };

            assertThrows(ArithmeticException.class, () -> Arrays.zip(a, b, (x, y) -> x / y));
        }

        @Test
        void appliesArithmeticAndExtremaToEachPair() {
            final int[] a = { 10, 20, 30 };
            final int[] b = { 1, 2, 3 };

            assertArrayEquals(new int[] { 11, 22, 33 }, Arrays.zip(a, b, (x, y) -> x + y));
            assertArrayEquals(new int[] { 9, 18, 27 }, Arrays.zip(a, b, (x, y) -> x - y));
            assertArrayEquals(new int[] { 10, 40, 90 }, Arrays.zip(a, b, (x, y) -> x * y));
            assertArrayEquals(new int[] { 10, 10, 10 }, Arrays.zip(a, b, (x, y) -> x / y));
            assertArrayEquals(new int[] { 10, 20, 30 }, Arrays.zip(a, b, Math::max));
            assertArrayEquals(new int[] { 1, 2, 3 }, Arrays.zip(a, b, Math::min));
        }

        @Test
        void appliesSumsProductsAndWeightedSumsToEachTriple() {
            final int[] a = { 1, 2, 3 };
            final int[] b = { 10, 20, 30 };
            final int[] c = { 100, 200, 300 };

            assertArrayEquals(new int[] { 111, 222, 333 }, Arrays.zip(a, b, c, (x, y, z) -> x + y + z));
            assertArrayEquals(new int[] { 1000, 8000, 27000 }, Arrays.zip(a, b, c, (x, y, z) -> x * y * z));
            assertArrayEquals(new int[] { 1100, 4400, 9900 }, Arrays.zip(a, b, c, (x, y, z) -> (x + y) * z));
        }

        @Test
        void cubeAdditionAndReverseSubtractionRespectOperandOrder() {
            final int[][][] a = { { { 1, 2 } }, { { 3, 4 } } };
            final int[][][] b = { { { 10, 20 } }, { { 30, 40 } } };

            final int[][][] addResult = Arrays.zip(a, b, (x, y) -> x + y);
            assertArrayEquals(new int[] { 11, 22 }, addResult[0][0]);
            assertArrayEquals(new int[] { 33, 44 }, addResult[1][0]);

            final int[][][] subResult = Arrays.zip(a, b, (x, y) -> y - x);
            assertArrayEquals(new int[] { 9, 18 }, subResult[0][0]);
            assertArrayEquals(new int[] { 27, 36 }, subResult[1][0]);
        }

        @Test
        void zipUsesMinusOneWhenReshapedCubesDifferInWidthAndHeight() {
            final int[][][] a = Arrays.reshape(Array.rangeClosed(1, 9), 2, 3);
            final int[][][] b = Arrays.reshape(Array.repeat(0, 9), 3, 2);
            final int[][][] c = Arrays.zip(a, b, -1, -1, (p1, p2) -> p1 + p2);
            assertEquals(2, c.length);
            assertArrayEquals(new int[][] { { 1, 2, 2 }, { 4, 5, 5 }, { -1, -1 } }, c[0]);
            assertArrayEquals(new int[][] { { 7, 8, 8 }, { -1 } }, c[1]);
        }
    }

    @Nested
    class LongArrayTests {

        @Test
        void appliesArithmeticExtremaAndOverflowWrap() {
            final long[] a = { 10L, 20L, 30L };
            final long[] b = { 3L, 4L, 5L };

            assertArrayEquals(new long[] { 7L, 16L, 25L }, Arrays.zip(a, b, (x, y) -> x - y));
            assertArrayEquals(new long[] { 30L, 80L, 150L }, Arrays.zip(a, b, (x, y) -> x * y));
            assertArrayEquals(new long[] { 3L, 5L, 6L }, Arrays.zip(a, b, (x, y) -> x / y));
            assertArrayEquals(new long[] { 10L, 20L, 30L }, Arrays.zip(a, b, Math::max));

            final long[] overflow = Arrays.zip(new long[] { Long.MAX_VALUE }, new long[] { 1L }, (x, y) -> x + y);
            assertEquals(Long.MIN_VALUE, overflow[0]);
        }

        @Test
        void propagatesBinaryCallbackFailure() {
            final long[] a = { 1L, 2L, 3L };
            final long[] b = { 4L, 5L, 6L };
            final RuntimeException failure = new RuntimeException("Test exception");

            final RuntimeException thrown = assertThrows(RuntimeException.class, () -> Arrays.zip(a, b, (x, y) -> {
                if (x == 2L) {
                    throw failure;
                }
                return x + y;
            }));
            assertSame(failure, thrown);
        }
    }

    @Nested
    class FloatArrayTests {

        @Test
        void preservesNaNInfinityAndSignedZeroSemantics() {
            final float[] a = { 1.5f, Float.NaN, -0.0f, 1.0f };
            final float[] b = { 0.5f, 2.0f, -0.0f, 0.0f };

            final float[] sums = Arrays.zip(a, b, (x, y) -> x + y);
            assertEquals(2.0f, sums[0], 0.0f);
            assertTrue(Float.isNaN(sums[1]));
            assertEquals(Float.floatToRawIntBits(-0.0f), Float.floatToRawIntBits(sums[2]));
            assertEquals(1.0f, sums[3], 0.0f);

            final float[] quotients = Arrays.zip(new float[] { 1.0f, -1.0f, 0.0f }, new float[] { 0.0f, 0.0f, 0.0f }, (x, y) -> x / y);
            assertEquals(Float.POSITIVE_INFINITY, quotients[0]);
            assertEquals(Float.NEGATIVE_INFINITY, quotients[1]);
            assertTrue(Float.isNaN(quotients[2]));
        }
    }

    @Nested
    class DoubleArrayTests {

        @Test
        void preservesNaNInfinityAndSignedZeroSemantics() {
            final double[] a = { 1.5, Double.NaN, -0.0, 1.0 };
            final double[] b = { 0.5, 2.0, -0.0, 0.0 };

            final double[] sums = Arrays.zip(a, b, (x, y) -> x + y);
            assertEquals(2.0, sums[0], 0.0);
            assertTrue(Double.isNaN(sums[1]));
            assertEquals(Double.doubleToRawLongBits(-0.0), Double.doubleToRawLongBits(sums[2]));
            assertEquals(1.0, sums[3], 0.0);

            final double[] quotients = Arrays.zip(new double[] { 1.0, -1.0, 0.0 }, new double[] { 0.0, 0.0, 0.0 }, (x, y) -> x / y);
            assertEquals(Double.POSITIVE_INFINITY, quotients[0]);
            assertEquals(Double.NEGATIVE_INFINITY, quotients[1]);
            assertTrue(Double.isNaN(quotients[2]));
        }
    }

    @Nested
    class ObjectGridTests {

        @Test
        void objectZipsUseDefaultsForExtraRightRows() {
            final Integer[][] empty = {};
            final Integer[][] rows = { null, { 2, 3 } };
            final Object[][] expected = { {}, { 12, 13 } };
            assertArrayEquals(expected, Arrays.ff.zip(empty, rows, 10, 20, Integer::sum, Object.class));
            assertArrayEquals(new Object[][] { {}, { 22, 23 } }, Arrays.ff.zip(rows, empty, 10, 20, Integer::sum, Object.class));

            assertEquals(0, Arrays.ff.zip(rows, empty, Integer::sum, Object.class).length);
            assertEquals(0, Arrays.ff.zip(empty, empty, 10, 20, Integer::sum, Object.class).length);
            assertEquals(0, Arrays.ff.zip(rows, empty, rows, (x, y, z) -> x, Object.class).length);
            assertEquals(0, Arrays.ff.zip(empty, empty, empty, 10, 20, 30, (x, y, z) -> x, Object.class).length);
        }

        @Test
        void objectTargetsPreserveArgumentOrderAcrossAllRowLengthOrderings() {
            // Include ties and absent rows as well as each ordering of the short, middle and long rows.
            final String[][] rows = { null, {}, { "a" }, { "a", null }, { "a", "b", "c" } };

            for (final String[] a : rows) {
                final String[][] left = { a };
                final int na = a == null ? 0 : a.length;

                for (final String[] b : rows) {
                    final String[][] right = { b };
                    final int nb = b == null ? 0 : b.length;
                    final Object[] pair = new Object[Math.max(na, nb)];

                    for (int i = 0; i < pair.length; i++) {
                        pair[i] = (i < na ? a[i] : "X") + "/" + (i < nb ? b[i] : "Y");
                    }

                    final Object[][] padded = Arrays.ff.zip(left, right, "X", "Y", (x, y) -> x + "/" + y, Object.class);
                    assertSame(Object[][].class, padded.getClass());
                    assertArrayEquals(new Object[][] { pair }, padded);
                    assertArrayEquals(new Object[][] { java.util.Arrays.copyOf(pair, Math.min(na, nb)) },
                            Arrays.ff.zip(left, right, (x, y) -> x + "/" + y, Object.class));

                    for (final String[] c : rows) {
                        final String[][] third = { c };
                        final int nc = c == null ? 0 : c.length;
                        final Object[] triple = new Object[Math.max(pair.length, nc)];

                        for (int i = 0; i < triple.length; i++) {
                            triple[i] = (i < pair.length ? pair[i] : "X/Y") + "/" + (i < nc ? c[i] : "Z");
                        }

                        assertArrayEquals(new Object[][] { triple },
                                Arrays.ff.zip(left, right, third, "X", "Y", "Z", (x, y, z) -> x + "/" + y + "/" + z, Object.class));
                        assertArrayEquals(new Object[][] { java.util.Arrays.copyOf(triple, Math.min(Math.min(na, nb), nc)) },
                                Arrays.ff.zip(left, right, third, (x, y, z) -> x + "/" + y + "/" + z, Object.class));
                    }
                }
            }
        }

        @Test
        void sumsCommonCellsOfEqualAndRaggedGrids() {
            final Integer[][] a = { { 1, 2 }, { 3, 4 } };
            final Integer[][] b = { { 10, 20 }, { 30, 40 } };
            final Integer[][] sums = ff.zip(a, b, Integer::sum);
            assertArrayEquals(new Integer[] { 11, 22 }, sums[0]);
            assertArrayEquals(new Integer[] { 33, 44 }, sums[1]);

            final Integer[][] a2 = { { 1, 2, 3 }, { 4, 5 } };
            final Integer[][] b2 = { { 10 }, { 20, 30 }, { 60 } };
            final Integer[][] sums2 = ff.zip(a2, b2, Integer::sum);
            assertEquals(2, sums2.length);
            assertArrayEquals(new Integer[] { 11 }, sums2[0]);
            assertArrayEquals(new Integer[] { 24, 35 }, sums2[1]);

            final Integer[][] a3 = { { 1, 2 }, { 3, 4 }, { 5, 6 } };
            final Integer[][] b3 = { { 10, 20 }, { 30, 40 } };
            final Integer[][] sums3 = ff.zip(a3, b3, Integer::sum);
            assertEquals(2, sums3.length);
            assertArrayEquals(new Integer[] { 11, 22 }, sums3[0]);
            assertArrayEquals(new Integer[] { 33, 44 }, sums3[1]);
        }

        @Test
        void explicitSupertypeTargetAcceptsWiderNumericResults() {
            final Number[][] left = new Integer[][] { { 1, 2 } };
            final Number[][] right = new Number[][] { { 10L, 20L } };
            final Number[][] third = new Number[][] { { 100L, 200L } };

            final Number[][] binary = ff.zip(left, right, (x, y) -> y, Number.class);
            assertEquals(Number[][].class, binary.getClass());
            assertArrayEquals(new Number[] { 10L, 20L }, binary[0]);

            final Number[][] binaryDefaulted = ff.zip((Number[][]) null, right, (Number) 0, (Number) 0L, (x, y) -> y, Number.class);
            assertEquals(Number[][].class, binaryDefaulted.getClass());
            assertArrayEquals(new Number[] { 10L, 20L }, binaryDefaulted[0]);

            final Number[][] ternary = ff.zip(left, right, third, (x, y, z) -> z, Number.class);
            assertEquals(Number[][].class, ternary.getClass());
            assertArrayEquals(new Number[] { 100L, 200L }, ternary[0]);

            final Number[][] ternaryDefaulted = ff.zip(new Integer[][] { { 1 } }, new Number[][] { { 10L }, { 30L } }, new Number[][] { { 100L } }, 0, 0L, 0L,
                    (x, y, z) -> y, Number.class);
            assertEquals(Number[][].class, ternaryDefaulted.getClass());
            assertArrayEquals(new Number[] { 10L }, ternaryDefaulted[0]);
            assertArrayEquals(new Number[] { 30L }, ternaryDefaulted[1]);
        }

        @Test
        void stringTargetConcatenatesNumbersAndStringsOnlyInPairedCells() {
            final Integer[][] a = { { 1, 2 }, { 3, 4 } };
            final String[][] b = { { "a", "b" }, { "c", "d" } };
            final String[][] combined = ff.zip(a, b, (i, s) -> i + s, String.class);
            assertArrayEquals(new String[] { "1a", "2b" }, combined[0]);
            assertArrayEquals(new String[] { "3c", "4d" }, combined[1]);

            final Integer[][] a2 = { { 1 }, { 2, 3 } };
            final String[][] b2 = { { "X", "Y" }, { "Z" } };
            final String[][] combined2 = ff.zip(a2, b2, (i, s) -> i + s, String.class);
            assertArrayEquals(new String[] { "1X" }, combined2[0]);
            assertArrayEquals(new String[] { "2Z" }, combined2[1]);
        }

        @Test
        void explicitStringTargetUsesDefaultsForTrailingCellsAndRows() {
            final String[][] left = { { "a" }, { "b", "c" } };
            final String[][] right = { { "x" } };
            assertArrayEquals(new String[][] { { "a:x" }, { "b:missing-right", "c:missing-right" } },
                    ff.zip(left, right, "missing-left", "missing-right", (a, b) -> a + ":" + b, String.class));

            final Integer[][] a = { { 1 }, { 2, 3 } };
            final String[][] b = { { "X", "Y" }, { "Z" } };
            final String[][] result = ff.zip(a, b, 0, "-", (i, s) -> i + s, String.class);
            assertArrayEquals(new String[] { "1X", "0Y" }, result[0]);
            assertArrayEquals(new String[] { "2Z", "3-" }, result[1]);

            final Integer[][] a2 = { { 1 } };
            final String[][] b2 = { { "A" }, { "B" } };
            final String[][] result2 = ff.zip(a2, b2, 0, "?", (i, s) -> i + s, String.class);
            assertEquals(2, result2.length);
            assertArrayEquals(new String[] { "1A" }, result2[0]);
            assertArrayEquals(new String[] { "0B" }, result2[1]);
        }

        @Test
        void zeroPaddingExtendsEachRowAndPreservesTrailingRows() {
            final Integer[][] a = { { 1, 2 }, { 3 } };
            final Integer[][] b = { { 10 }, { 30, 40 }, { 100 } };
            final Integer[][] sums = ff.zip(a, b, 0, 0, Integer::sum);
            assertEquals(Integer[][].class, sums.getClass());
            assertEquals(3, sums.length);
            assertArrayEquals(new Integer[] { 11, 2 }, sums[0]);
            assertArrayEquals(new Integer[] { 33, 40 }, sums[1]);
            assertArrayEquals(new Integer[] { 100 }, sums[2]);
        }

        @Test
        void padsMissingLeftCellsAndRowsWithDistinctDefault() {
            final Integer[][] aa = { { 1 } };
            final Integer[][] bb = { { 10, 20 }, { 30, 40 } };
            final Integer[][] result = ff.zip(aa, bb, 5, 0, Integer::sum);
            assertEquals(2, result.length);
            assertArrayEquals(new Integer[] { 11, 25 }, result[0]);
            assertArrayEquals(new Integer[] { 35, 45 }, result[1]);
        }

        @Test
        void infersTheResultComponentTypeFromTheLeftDefaultWhenLeftGridIsNull() {
            final Integer[][] b = { { 10, 20 }, { 30 } };
            final Integer[][] out = ff.zip((Integer[][]) null, b, 7, 0, Integer::sum);
            assertEquals(Integer[][].class, out.getClass());
            assertEquals(2, out.length);
            assertArrayEquals(new Integer[] { 17, 27 }, out[0]);
            assertArrayEquals(new Integer[] { 37 }, out[1]);
        }

        @Test
        void rejectsANullLeftGridAndMissingLeftDefault() {
            final Integer[][] b = { { 10 } };

            assertThrows(IllegalArgumentException.class, () -> Arrays.ff.zip((Integer[][]) null, b, null, 0, Integer::sum));
        }

        @Test
        void typeInferenceRequiresANonNullLeftGridWithoutDefaults() {
            final Integer[][] right = { { 1, 2 } };
            final Integer[][] third = { { 3, 4 } };

            assertThrows(IllegalArgumentException.class, () -> ff.zip((Integer[][]) null, right, Integer::sum));
            assertThrows(IllegalArgumentException.class, () -> ff.zip((Integer[][]) null, right, third, (a, b, c) -> a + b + c));
        }

        @Test
        void threeWayZipSumsIntegerGridsAndProjectsCommonCellsOfMixedGrids() {
            final Integer[][] a = { { 1, 2 }, { 3, 4 } };
            final Integer[][] b = { { 10, 20 }, { 30, 40 }, { 50 } };
            final Integer[][] c = { { 100, 200 }, { 300, 400 } };
            final Integer[][] sums = ff.zip(a, b, c, (x, y, z) -> x + y + z);
            assertEquals(2, sums.length);
            assertArrayEquals(new Integer[] { 111, 222 }, sums[0]);
            assertArrayEquals(new Integer[] { 333, 444 }, sums[1]);

            final Integer[][] a2 = { { 1 }, { 2 } };
            final Double[][] b2 = { { 1.5, 2.5 }, { 3.5 } };
            final String[][] c2 = { { "A" }, { "B", "C" } };
            final Integer[][] result = ff.zip(a2, b2, c2, (i, d, s) -> i);
            assertArrayEquals(new Integer[] { 1 }, result[0]);
            assertArrayEquals(new Integer[] { 2 }, result[1]);
        }

        @Test
        void threeWayStringConversionTruncatesRowsAndColumns() {
            final Integer[][] a = { { 1 }, { 2 } };
            final Double[][] b = { { 1.5, 2.5 }, { 3.5 } };
            final String[][] c = { { "A" }, { "B", "C" } };
            final String[][] result = ff.zip(a, b, c, (i, d, s) -> i + ":" + d + ":" + s, String.class);
            assertArrayEquals(new String[] { "1:1.5:A" }, result[0]);
            assertArrayEquals(new String[] { "2:3.5:B" }, result[1]);

            final Integer[][] a2 = { { 1, 2 } };
            final Double[][] b2 = { { 1.1, 2.2 }, { 3.3 } };
            final String[][] c2 = { { "X", "Y" }, { "Z" } };
            final String[][] result2 = ff.zip(a2, b2, c2, (i, d, s) -> i + "-" + d + "-" + s, String.class);
            assertEquals(1, result2.length);
            assertArrayEquals(new String[] { "1-1.1-X", "2-2.2-Y" }, result2[0]);
        }

        @Test
        void threeWaySumPadsThroughTheLongestGrid() {
            final Integer[][] a = { { 1 }, { 2, 3 } };
            final Integer[][] b = { { 10, 20 } };
            final Integer[][] c = { { 100 }, { 200, 300 }, { 400 } };
            final Integer[][] sums = ff.zip(a, b, c, 0, 0, 0, (x, y, z) -> x + y + z);
            assertEquals(3, sums.length);
            assertArrayEquals(new Integer[] { 111, 20 }, sums[0]);
            assertArrayEquals(new Integer[] { 202, 303 }, sums[1]);
            assertArrayEquals(new Integer[] { 400 }, sums[2]);
        }

        @Test
        void paddedResultTypeComesFromTheLeftGridOrItsDefault() {
            final Number[][] b = { { 10L, 20L } };

            final Number[][] fromA = ff.zip(new Number[][] { { 1 } }, b, 0, 0L, (x, y) -> y);
            assertEquals(Number[][].class, fromA.getClass());
            assertEquals(20L, fromA[0][1]);

            final Number[][] fromDefault = ff.zip((Number[][]) null, b, (Number) 0, (Number) 0L, (x, y) -> x);
            assertEquals(Integer[][].class, fromDefault.getClass());

            final Number[][] fromDefault3 = ff.zip((Number[][]) null, b, b, (Number) 0, (Number) 0L, (Number) 0L, (x, y, z) -> x);
            assertEquals(Integer[][].class, fromDefault3.getClass());

            final Number[][] fromA3 = ff.zip(new Number[][] { { 1 } }, b, b, 0, 0L, 0L, (x, y, z) -> z);
            assertEquals(Number[][].class, fromA3.getClass());
        }

        @Test
        void threeWaySumWithZeroDefaultsAcceptsANullLeftGrid() {
            final Integer[][] b = { { 10 }, { 20, 30 } };
            final Integer[][] c = { { 1, 2 }, { 3 } };
            final Integer[][] result = Arrays.ff.zip((Integer[][]) null, b, c, 0, 0, 0, (x, y, z) -> x + y + z);

            assertEquals(2, result.length);
            assertArrayEquals(new Integer[] { 11, 2 }, result[0]);
            assertArrayEquals(new Integer[] { 23, 30 }, result[1]);
        }

        @Test
        void threeWayStringConversionPadsMissingCellsAndAcceptsThreeNullGrids() {
            final Integer[][] a = { { 1 } };
            final String[][] b = { { "X", "Y" } };
            final Double[][] c = { { 0.5 }, { 1.5, 2.5 } };
            final String[][] result = ff.zip(a, b, c, 0, "-", 0.0, (i, s, d) -> i + s + d, String.class);
            assertArrayEquals(new String[] { "1X0.5", "0Y0.0" }, result[0]);
            assertArrayEquals(new String[] { "0-1.5", "0-2.5" }, result[1]);

            final String[][] result2 = ff.zip((Integer[][]) null, (String[][]) null, (Double[][]) null, 1, "A", 1.0, (i, s, d) -> i + s + d, String.class);
            assertEquals(0, result2.length);
        }
    }

    @Nested
    class ObjectCubeTests {

        @Test
        void objectTargetsZipMissingPlanesRowsAndElementsWithAndWithoutDefaults() {
            final Integer[][][] a = { null, { { 1, 2 }, null }, { { 3 } } };
            final Integer[][][] b = { {}, { { 4 }, { 5 } } };
            final Integer[][][] c = { null, { { 6, 7, 8 } }, null, { { 9 } } };

            final Object[][][] pairs = Arrays.fff.zip(a, b, (x, y) -> 10 * x + y, Object.class);
            assertSame(Object[][][].class, pairs.getClass());
            assertArrayEquals(new Object[][][] { {}, { { 14 }, {} } }, pairs);
            assertArrayEquals(new Object[][][] { {}, { { 14, 20 }, { 5 } }, { { 30 } } }, Arrays.fff.zip(a, b, 0, 0, (x, y) -> 10 * x + y, Object.class));
            assertArrayEquals(new Object[][][] { {}, { { 146 } } }, Arrays.fff.zip(a, b, c, (x, y, z) -> 100 * x + 10 * y + z, Object.class));
            assertArrayEquals(new Object[][][] { {}, { { 146, 207, 8 }, { 50 } }, { { 300 } }, { { 9 } } },
                    Arrays.fff.zip(a, b, c, 0, 0, 0, (x, y, z) -> 100 * x + 10 * y + z, Object.class));

            final Integer[][][] empty = {};
            assertArrayEquals(new Object[][][] { {}, { {}, { 12, 13 } } },
                    Arrays.fff.zip(empty, new Integer[][][] { null, { null, { 2, 3 } } }, 10, 20, Integer::sum, Object.class));
            assertEquals(0, Arrays.fff.zip(a, empty, Integer::sum, Object.class).length);
            assertEquals(0, Arrays.fff.zip(empty, empty, 0, 0, Integer::sum, Object.class).length);
            assertEquals(0, Arrays.fff.zip(a, b, empty, (x, y, z) -> x, Object.class).length);
            assertEquals(0, Arrays.fff.zip(empty, empty, empty, 0, 0, 0, (x, y, z) -> x, Object.class).length);
        }

        @Test
        void matchingTypesSupportSummingAndConcatenatingPairedCells() {
            final Integer[][][] a = { { { 1, 2 } }, { { 3, 4 } } };
            final Integer[][][] b = { { { 10, 20 } }, { { 30, 40 } } };
            final Integer[][][] sum = fff.zip(a, b, Integer::sum);
            assertArrayEquals(new Integer[] { 11, 22 }, sum[0][0]);
            assertArrayEquals(new Integer[] { 33, 44 }, sum[1][0]);

            final Integer[][][] a2 = { { { 1, 2 } }, { { 3, 4 } }, { { 5, 6 } } };
            final Integer[][][] b2 = { { { 10, 20 } }, { { 30, 40 } } };
            final Integer[][][] sum2 = fff.zip(a2, b2, Integer::sum);
            assertEquals(2, sum2.length);
            assertArrayEquals(new Integer[] { 11, 22 }, sum2[0][0]);
            assertArrayEquals(new Integer[] { 33, 44 }, sum2[1][0]);

            final String[][][] strA = { { { "a", "b" }, { "c", "d" } }, { { "1", "2" }, { "3", "4" } } };
            final String[][][] strB = { { { "a", "b" }, { "c", "d" } }, { { "1", "2" }, { "3", "4" } } };
            assertArrayEquals(new String[][][] { { { "aa", "bb" }, { "cc", "dd" } }, { { "11", "22" }, { "33", "44" } } },
                    fff.zip(strA, strB, (s1, s2) -> s1 + s2));
        }

        @Test
        void explicitSupertypeTargetAcceptsWiderResults() {
            final java.io.Serializable[][][] serializableLeft = new Integer[][][] { { { 1 } } };
            final String[][][] stringRight = { { { "x" } } };
            final java.io.Serializable[][][] serializableOut = fff.zip(serializableLeft, stringRight, (x, y) -> y, java.io.Serializable.class);
            assertEquals(java.io.Serializable[][][].class, serializableOut.getClass());
            assertEquals("x", serializableOut[0][0][0]);

            final Number[][][] left = new Integer[][][] { { { 1, 2 } } };
            final Number[][][] right = new Number[][][] { { { 10L, 20L } } };
            final Number[][][] third = new Number[][][] { { { 100L, 200L } } };

            final Number[][][] binaryDefaulted = fff.zip(new Integer[][][] { { { 1 } } }, right, 0, 0L, (x, y) -> y, Number.class);
            assertEquals(Number[][][].class, binaryDefaulted.getClass());
            assertArrayEquals(new Number[] { 10L, 20L }, binaryDefaulted[0][0]);

            final Number[][][] ternary = fff.zip(left, right, third, (x, y, z) -> z, Number.class);
            assertEquals(Number[][][].class, ternary.getClass());
            assertArrayEquals(new Number[] { 100L, 200L }, ternary[0][0]);

            final Number[][][] ternaryDefaulted = fff.zip(new Integer[][][] { { { 1 } } }, new Number[][][] { { { 10L } }, { { 30L } } },
                    new Number[][][] { { { 100L } } }, 0, 0L, 0L, (x, y, z) -> y, Number.class);
            assertEquals(Number[][][].class, ternaryDefaulted.getClass());
            assertArrayEquals(new Number[] { 10L }, ternaryDefaulted[0][0]);
            assertArrayEquals(new Number[] { 30L }, ternaryDefaulted[1][0]);
        }

        @Test
        void explicitStringTargetCombinesLettersAndFormattedNumbers() {
            final Integer[][][] numbers = { { { 1, 2 } } };
            final String[][][] strings = { { { "a", "b" } } };
            final String[][][] combined = fff.zip(numbers, strings, (n, s) -> n + s, String.class);
            assertArrayEquals(new String[] { "1a", "2b" }, combined[0][0]);

            final Double[][][] doubles = { { { 1.5, 2.5 } }, { { 3.5, 4.5 } } };
            final Integer[][][] ints = { { { 1, 2 } }, { { 3, 4 } } };
            final String[][][] result = fff.zip(doubles, ints, (d, i) -> String.format(java.util.Locale.ROOT, "%.1f:%d", d, i), String.class);
            assertArrayEquals(new String[] { "1.5:1", "2.5:2" }, result[0][0]);
            assertArrayEquals(new String[] { "3.5:3", "4.5:4" }, result[1][0]);
        }

        @Test
        void missingRightPlanesUseTheRightDefault() {
            final String[][][] left = { { { "a" } }, { { "b" }, { "c", "d" } } };
            final String[][][] right = { { { "x" } } };
            final String[][][] result = fff.zip(left, right, "missing-left", "missing-right", (a, b) -> a + ":" + b, String.class);
            assertArrayEquals(new String[][][] { { { "a:x" } }, { { "b:missing-right" }, { "c:missing-right", "d:missing-right" } } }, result);
        }

        @Test
        void infersTheResultComponentTypeFromTheLeftDefaultWhenLeftCubeIsNull() {
            final Integer[][][] b = { { { 10, 20 } } };
            final Integer[][][] out = fff.zip((Integer[][][]) null, b, 5, 0, Integer::sum);
            assertEquals(Integer[][][].class, out.getClass());
            assertArrayEquals(new Integer[] { 15, 25 }, out[0][0]);
        }

        @Test
        void rejectsMissingTypeHintsEvenWithANonNullRightCube() {
            final Integer[][][] right = { { { 1 } } };

            assertThrows(IllegalArgumentException.class, () -> fff.zip((Integer[][][]) null, right, null, 0, Integer::sum));
        }

        @Test
        void paddedZipSupportsIntegerSumsAndStringConcatenation() {
            final Integer[][][] a = { { { 1, 2 } } };
            final Integer[][][] b = { { { 10 } }, { { 20, 30 } } };
            final Integer[][][] result = fff.zip(a, b, 0, 0, Integer::sum);
            assertEquals(2, result.length);
            assertArrayEquals(new Integer[] { 11, 2 }, result[0][0]);
            assertArrayEquals(new Integer[] { 20, 30 }, result[1][0]);

            final String[][][] strA = { { { "a" } } };
            final String[][][] strB = { { { "1", "2" } }, { { "3" } } };
            final String[][][] strResult = fff.zip(strA, strB, "X", "Y", (s1, s2) -> s1 + s2);
            assertEquals(2, strResult.length);
            assertArrayEquals(new String[] { "a1", "X2" }, strResult[0][0]);
            assertArrayEquals(new String[] { "X3" }, strResult[1][0]);
        }

        @Test
        void stringConversionUsesDefaultsForAbsentCellsAndPlanes() {
            final Integer[][][] nums = { { { 1 } } };
            final String[][][] strs = { { { "a", "b" } }, { { "c" } } };
            final String[][][] result = fff.zip(nums, strs, 0, "x", (n, s) -> n + "-" + s, String.class);
            assertEquals(2, result.length);
            assertArrayEquals(new String[] { "1-a", "0-b" }, result[0][0]);
            assertArrayEquals(new String[] { "0-c" }, result[1][0]);

            final Integer[][][] shortArr = { { { 1 } } };
            final Double[][][] longArr = { { { 1.1 } }, { { 2.2, 3.3 } }, { { 4.4 } } };
            final String[][][] combined = fff.zip(shortArr, longArr, -1, 0.0, (i, d) -> String.format(java.util.Locale.ROOT, "%d:%.1f", i, d), String.class);
            assertEquals(3, combined.length);
            assertArrayEquals(new String[] { "1:1.1" }, combined[0][0]);
            assertArrayEquals(new String[] { "-1:2.2", "-1:3.3" }, combined[1][0]);
            assertArrayEquals(new String[] { "-1:4.4" }, combined[2][0]);
        }

        @Test
        void typeInferenceRequiresANonNullLeftCubeWithoutDefaults() {
            final Integer[][][] right = { { { 1, 2 } } };
            final Integer[][][] third = { { { 3, 4 } } };

            assertThrows(IllegalArgumentException.class, () -> fff.zip((Integer[][][]) null, right, Integer::sum));
            assertThrows(IllegalArgumentException.class, () -> fff.zip((Integer[][][]) null, right, third, (a, b, c) -> a + b + c));
        }

        @Test
        void explicitStringTargetCombinesThreeDifferentTypes() {
            final Integer[][][] nums = { { { 1 } } };
            final String[][][] strs = { { { "a" } } };
            final Double[][][] dbls = { { { 2.5 } } };
            final String[][][] result = fff.zip(nums, strs, dbls, (n, s, d) -> n + s + d, String.class);
            assertEquals("1a2.5", result[0][0][0]);

            final Integer[][][] ints = { { { 1, 2 } }, { { 3, 4 } } };
            final String[][][] strings = { { { "A", "B" } }, { { "C", "D" } } };
            final Boolean[][][] bools = { { { true, false } }, { { false, true } } };
            final String[][][] combined = fff.zip(ints, strings, bools, (i, s, b) -> String.format(java.util.Locale.ROOT, "%d-%s-%s", i, s, b ? "Y" : "N"),
                    String.class);
            assertArrayEquals(new String[] { "1-A-Y", "2-B-N" }, combined[0][0]);
            assertArrayEquals(new String[] { "3-C-N", "4-D-Y" }, combined[1][0]);
        }

        @Test
        void threeWaySumCombinesOnlyTheCommonPlanes() {
            final Integer[][][] a = { { { 1, 2 } } };
            final Integer[][][] b = { { { 10, 20 } } };
            final Integer[][][] c = { { { 100, 200 } } };
            final Integer[][][] sum = fff.zip(a, b, c, (x, y, z) -> x + y + z);
            assertArrayEquals(new Integer[] { 111, 222 }, sum[0][0]);

            final Integer[][][] a2 = { { { 1, 2 } }, { { 3, 4 } } };
            final Integer[][][] b2 = { { { 10, 20 } } };
            final Integer[][][] c2 = { { { 100, 200 } }, { { 300, 400 } }, { { 500, 600 } } };
            final Integer[][][] sum2 = fff.zip(a2, b2, c2, (x, y, z) -> x + y + z);
            assertEquals(1, sum2.length);
            assertArrayEquals(new Integer[] { 111, 222 }, sum2[0][0]);
        }

        @Test
        void threeWaySumPadsThroughTheLongestCube() {
            final Integer[][][] a = { { { 1 } } };
            final Integer[][][] b = { { { 10, 20 } } };
            final Integer[][][] c = { { {} }, { { 100 } } };
            final Integer[][][] result = fff.zip(a, b, c, 0, 0, 0, (x, y, z) -> x + y + z);
            assertEquals(2, result.length);
            assertArrayEquals(new Integer[] { 11, 20 }, result[0][0]);
            assertArrayEquals(new Integer[] { 100 }, result[1][0]);
        }

        @Test
        void paddedResultTypeComesFromTheLeftCubeOrItsDefault() {
            final Number[][][] b = { { { 10L, 20L } } };

            final Number[][][] fromA = fff.zip(new Number[][][] { { { 1 } } }, b, 0, 0L, (x, y) -> y);
            assertEquals(Number[][][].class, fromA.getClass());
            assertEquals(20L, fromA[0][0][1]);

            final Number[][][] fromDefault = fff.zip((Number[][][]) null, b, (Number) 0, (Number) 0L, (x, y) -> x);
            assertEquals(Integer[][][].class, fromDefault.getClass());

            final Number[][][] fromDefault3 = fff.zip((Number[][][]) null, b, b, (Number) 0, (Number) 0L, (Number) 0L, (x, y, z) -> x);
            assertEquals(Integer[][][].class, fromDefault3.getClass());

            final Number[][][] fromA3 = fff.zip(new Number[][][] { { { 1 } } }, b, b, 0, 0L, 0L, (x, y, z) -> z);
            assertEquals(Number[][][].class, fromA3.getClass());
        }

        @Test
        void threeWaySumDistinguishesZeroAndNegativeDefaults() {
            final Integer[][][] a = { { { 1 } } };
            final Integer[][][] b = { { { 10, 20 } } };
            final Integer[][][] c = { { {}, { 100 } } };
            final Integer[][][] result = fff.zip(a, b, c, 0, 0, 0, (x, y, z) -> x + y + z);
            assertEquals(1, result.length);
            assertArrayEquals(new Integer[] { 11, 20 }, result[0][0]);
            assertArrayEquals(new Integer[] { 100 }, result[0][1]);

            final Integer[][][] a2 = { { { 1, 2 } }, { { 3 } } };
            final Integer[][][] b2 = { { { 10 } } };
            final Integer[][][] c2 = { { { 100, 200, 300 } } };
            final Integer[][][] sum = fff.zip(a2, b2, c2, -1, -10, -100, (x, y, z) -> x + y + z);
            assertEquals(2, sum.length);
            assertArrayEquals(new Integer[] { 111, 192, 289 }, sum[0][0]);
            assertArrayEquals(new Integer[] { -107 }, sum[1][0]);
        }

        @Test
        void threeWayStringConversionAppliesTypeSpecificDefaults() {
            final Integer[][][] a = { { { 1 } } };
            final String[][][] b = { { { "a", "b" } } };
            final Double[][][] c = { { { 1.1 } }, { { 2.2 } } };
            final String[][][] result = fff.zip(a, b, c, 0, "x", 0.0, (i, s, d) -> i + s + d, String.class);
            assertEquals(2, result.length);
            assertArrayEquals(new String[] { "1a1.1", "0b0.0" }, result[0][0]);
            assertArrayEquals(new String[] { "0x2.2" }, result[1][0]);

            final Integer[][][] ints = { { { 1 } } };
            final String[][][] strs = { { { "A", "B" } }, { { "C" } } };
            final Boolean[][][] bools = { { { true } }, { { false, true } }, { { false } } };
            final String[][][] combined = fff.zip(ints, strs, bools, -1, "?", false,
                    (i, s, f) -> String.format(java.util.Locale.ROOT, "[%d,%s,%s]", i, s, f ? "T" : "F"), String.class);
            assertEquals(3, combined.length);
            assertArrayEquals(new String[] { "[1,A,T]", "[-1,B,F]" }, combined[0][0]);
            assertArrayEquals(new String[] { "[-1,C,F]", "[-1,?,T]" }, combined[1][0]);
            assertArrayEquals(new String[] { "[-1,?,F]" }, combined[2][0]);
        }
    }

    @Nested
    class ObjectArrayContractTests {

        @Test
        void defaultedZipValidatesTheCallbackBeforeAllocatingItsResult() {
            final Object defaultValue = arrayWithDimensions(255);
            final List<Executable> operations = List.of(//
                    () -> Arrays.ff.<Object, Object, RuntimeException> zip(null, null, defaultValue, null, null),
                    () -> Arrays.ff.<Object, Object, Object, RuntimeException> zip(null, null, null, defaultValue, null, null, null),
                    () -> Arrays.fff.<Object, Object, RuntimeException> zip(null, null, defaultValue, null, null),
                    () -> Arrays.fff.<Object, Object, Object, RuntimeException> zip(null, null, null, defaultValue, null, null, null));

            for (final Executable operation : operations) {
                final IllegalArgumentException failure = assertThrows(IllegalArgumentException.class, operation);
                assertEquals("'zipFunction' cannot be null", failure.getMessage());
            }
        }

        @Test
        void defaultedZipValidatesCallbackBeforeTypeInferenceInputs() {
            final List<Executable> nullCallbackOps = List.of(//
                    () -> Arrays.ff.<Object, Object, RuntimeException> zip(null, null, null, null, null),
                    () -> Arrays.ff.<Object, Object, Object, RuntimeException> zip(null, null, null, null, null, null, null),
                    () -> Arrays.fff.<Object, Object, RuntimeException> zip(null, null, null, null, null),
                    () -> Arrays.fff.<Object, Object, Object, RuntimeException> zip(null, null, null, null, null, null, null));

            for (final Executable operation : nullCallbackOps) {
                final IllegalArgumentException failure = assertThrows(IllegalArgumentException.class, operation);
                assertEquals("'zipFunction' cannot be null", failure.getMessage());
            }

            final List<Executable> missingTypeOps = List.of(//
                    () -> Arrays.ff.<Object, Object, RuntimeException> zip(null, null, null, null, (x, y) -> x),
                    () -> Arrays.ff.<Object, Object, Object, RuntimeException> zip(null, null, null, null, null, null, (x, y, z) -> x),
                    () -> Arrays.fff.<Object, Object, RuntimeException> zip(null, null, null, null, (x, y) -> x),
                    () -> Arrays.fff.<Object, Object, Object, RuntimeException> zip(null, null, null, null, null, null, (x, y, z) -> x));

            for (final Executable operation : missingTypeOps) {
                final IllegalArgumentException failure = assertThrows(IllegalArgumentException.class, operation);
                assertEquals("Unable to infer target element type: both 'a' and 'defaultValueA' are null. Use the overload with targetElementType.",
                        failure.getMessage());
            }
        }

        @Test
        void defaultedZipInfersArrayValuedDefaultsWithoutLosingADimension() {
            final String[] defaultValue = { "default" };
            final Integer[][] other2D = { { 1, 2 } };
            final Integer[][][] other3D = { other2D };
            final String[][][] binary2D = Arrays.ff.<String[], Integer, RuntimeException> zip(null, other2D, defaultValue, 0, (left, right) -> left);
            final String[][][] ternary2D = Arrays.ff.<String[], Integer, Integer, RuntimeException> zip(null, other2D, other2D, defaultValue, 0, 0,
                    (first, second, third) -> first);
            final String[][][][] binary3D = Arrays.fff.<String[], Integer, RuntimeException> zip(null, other3D, defaultValue, 0, (left, right) -> left);
            final String[][][][] ternary3D = Arrays.fff.<String[], Integer, Integer, RuntimeException> zip(null, other3D, other3D, defaultValue, 0, 0,
                    (first, second, third) -> first);

            assertEquals(String[][][].class, binary2D.getClass());
            assertEquals(String[][][].class, ternary2D.getClass());
            assertEquals(String[][][][].class, binary3D.getClass());
            assertEquals(String[][][][].class, ternary3D.getClass());
            assertSame(defaultValue, binary2D[0][0]);
            assertSame(defaultValue, binary2D[0][1]);
            assertSame(defaultValue, ternary2D[0][0]);
            assertSame(defaultValue, ternary2D[0][1]);
            assertSame(defaultValue, binary3D[0][0][0]);
            assertSame(defaultValue, binary3D[0][0][1]);
            assertSame(defaultValue, ternary3D[0][0][0]);
            assertSame(defaultValue, ternary3D[0][0][1]);
        }

        @Test
        void objectZipCallbacksReceiveNullElements() {
            final String[][] a = { { null, "a" } };
            final String[][] b = { { "b", null } };
            final String[][] c = { { null, null } };
            final String[][] two = { { "null/b", "a/null" } };
            final String[][] three = { { "null/b/null", "a/null/null" } };

            assertArrayEquals(two, ff.zip(a, b, (x, y) -> x + "/" + y));
            assertArrayEquals(two, ff.zip(a, b, (x, y) -> x + "/" + y, String.class));
            assertArrayEquals(three, ff.zip(a, b, c, (x, y, z) -> x + "/" + y + "/" + z));
            assertArrayEquals(three, ff.zip(a, b, c, (x, y, z) -> x + "/" + y + "/" + z, String.class));

            final String[][][] a3 = { a };
            final String[][][] b3 = { b };
            final String[][][] c3 = { c };
            assertArrayEquals(new String[][][] { two }, fff.zip(a3, b3, (x, y) -> x + "/" + y));
            assertArrayEquals(new String[][][] { two }, fff.zip(a3, b3, (x, y) -> x + "/" + y, String.class));
            assertArrayEquals(new String[][][] { three }, fff.zip(a3, b3, c3, (x, y, z) -> x + "/" + y + "/" + z));
            assertArrayEquals(new String[][][] { three }, fff.zip(a3, b3, c3, (x, y, z) -> x + "/" + y + "/" + z, String.class));
        }

        @Test
        void nullDefaultsReachTheCallbackForMissingCells() {
            final Integer[][] left = { { 1, 2 }, null };
            final Integer[][] right = { { 5 } };
            final Integer[][] expected = { { 6, 2 }, {} };

            assertArrayEquals(expected, ff.zip(left, right, 0, null, (x, y) -> y == null ? x : x + y));
            assertArrayEquals(expected, ff.zip(left, right, null, null, (x, y) -> y == null ? x : x + y, Integer.class));
            assertArrayEquals(new Integer[][][] { expected },
                    fff.zip(new Integer[][][] { left }, new Integer[][][] { right }, 0, null, (x, y) -> y == null ? x : x + y));

            // The first default can be null when the first array supplies the result type, even if that array is empty.
            assertArrayEquals(new Integer[][] { { 1 }, {} }, ff.zip(new Integer[0][], new Integer[][] { { 1 }, null }, null, 0, (x, y) -> x == null ? y : -1));
            assertArrayEquals(new Integer[][][] { { { 1 }, {} } },
                    fff.zip(new Integer[0][][], new Integer[][][] { { { 1 }, null } }, null, 0, (x, y) -> x == null ? y : -1));
        }

        @Test
        void defaultsFillMissingPositionsAndNeverReplaceExistingNullElements() {
            // Null sub-arrays and null planes use defaults, while explicit null elements are preserved.
            final String[][] left = { { null, "a" }, null, { "b" } };
            final String[][] right = { { "x" }, { null }, null };
            final String[][] expectedWithNullRows = { { "null/x", "a/R" }, { "L/null" }, { "b/R" } };
            assertArrayEquals(expectedWithNullRows, ff.zip(left, right, "L", "R", (a, b) -> a + "/" + b));
            assertArrayEquals(new String[][][] { expectedWithNullRows, { { "L/null" } } },
                    fff.zip(new String[][][] { left, null }, new String[][][] { right, { { null } } }, "L", "R", (a, b) -> a + "/" + b, String.class));

            // Row 0 has a null in every input. In rows 1 and 2, one input is empty and the others hold nulls, so each
            // input is checked both where all inputs have an element and where another input needs its default.
            final String[][] a = { { null }, { null }, {} };
            final String[][] b = { { null }, { null }, { null } };
            final String[][] c = { { null }, {}, { null } };
            final String[][] two = { { "null/null" }, { "null/C" }, { "A/null" } };
            final String[][] three = { { "null/null/null" }, { "null/null/C" }, { "A/null/null" } };

            assertArrayEquals(two, ff.zip(a, c, "A", "C", (x, y) -> x + "/" + y));
            assertArrayEquals(two, ff.zip(a, c, "A", "C", (x, y) -> x + "/" + y, String.class));
            assertArrayEquals(three, ff.zip(a, b, c, "A", "B", "C", (x, y, z) -> x + "/" + y + "/" + z));
            assertArrayEquals(three, ff.zip(a, b, c, "A", "B", "C", (x, y, z) -> x + "/" + y + "/" + z, String.class));

            final String[][][] a3 = { a };
            final String[][][] b3 = { b };
            final String[][][] c3 = { c };
            assertArrayEquals(new String[][][] { two }, fff.zip(a3, c3, "A", "C", (x, y) -> x + "/" + y));
            assertArrayEquals(new String[][][] { two }, fff.zip(a3, c3, "A", "C", (x, y) -> x + "/" + y, String.class));
            assertArrayEquals(new String[][][] { three }, fff.zip(a3, b3, c3, "A", "B", "C", (x, y, z) -> x + "/" + y + "/" + z));
            assertArrayEquals(new String[][][] { three }, fff.zip(a3, b3, c3, "A", "B", "C", (x, y, z) -> x + "/" + y + "/" + z, String.class));
        }

        private enum BodyEnum {
            FIRST {
                @Override
                BodyEnum next() {
                    return SECOND;
                }
            },
            SECOND {
                @Override
                BodyEnum next() {
                    return FIRST;
                }
            };

            abstract BodyEnum next();
        }

        @Test
        void defaultedZipInfersDeclaringEnumClassForEnumConstantsWithClassBodies() {
            // BodyEnum.FIRST has runtime class BodyEnum$1; inferring BodyEnum lets sibling constant BodyEnum.SECOND be stored.
            final BodyEnum[][] b2 = { { BodyEnum.FIRST, BodyEnum.SECOND } };
            final BodyEnum[][] r2Two = Arrays.ff.zip(null, b2, BodyEnum.FIRST, BodyEnum.SECOND, (x, y) -> y.next());
            assertEquals(BodyEnum[][].class, r2Two.getClass());
            assertArrayEquals(new BodyEnum[][] { { BodyEnum.SECOND, BodyEnum.FIRST } }, r2Two);

            final BodyEnum[][] r2Three = Arrays.ff.zip(null, b2, null, BodyEnum.FIRST, BodyEnum.SECOND, BodyEnum.FIRST, (x, y, z) -> y.next());
            assertEquals(BodyEnum[][].class, r2Three.getClass());
            assertArrayEquals(new BodyEnum[][] { { BodyEnum.SECOND, BodyEnum.FIRST } }, r2Three);

            final BodyEnum[][][] b3 = { { { BodyEnum.FIRST, BodyEnum.SECOND } } };
            final BodyEnum[][][] r3Two = Arrays.fff.zip(null, b3, BodyEnum.FIRST, BodyEnum.SECOND, (x, y) -> y.next());
            assertEquals(BodyEnum[][][].class, r3Two.getClass());
            assertArrayEquals(new BodyEnum[][][] { { { BodyEnum.SECOND, BodyEnum.FIRST } } }, r3Two);

            final BodyEnum[][][] r3Three = Arrays.fff.zip(null, b3, null, BodyEnum.FIRST, BodyEnum.SECOND, BodyEnum.FIRST, (x, y, z) -> y.next());
            assertEquals(BodyEnum[][][].class, r3Three.getClass());
            assertArrayEquals(new BodyEnum[][][] { { { BodyEnum.SECOND, BodyEnum.FIRST } } }, r3Three);
        }

        @Test
        void emptyOuterArraysPreserveInferredRuntimeTypes() {
            assertEquals(Integer[][].class, ff.zip(new Integer[0][], new Integer[0][], Integer::sum).getClass());
            assertEquals(Integer[][].class, ff.zip(new Integer[0][], new Integer[0][], 0, 0, Integer::sum).getClass());
            assertEquals(Integer[][].class, ff.zip(new Integer[0][], new Integer[0][], new Integer[0][], (x, y, z) -> x + y + z).getClass());
            assertEquals(Integer[][].class, ff.zip(new Integer[0][], new Integer[0][], new Integer[0][], 0, 0, 0, (x, y, z) -> x + y + z).getClass());
            assertEquals(Integer[][][].class, fff.zip(new Integer[0][][], new Integer[0][][], Integer::sum).getClass());
            assertEquals(Integer[][][].class, fff.zip(new Integer[0][][], new Integer[0][][], 0, 0, Integer::sum).getClass());
            assertEquals(Integer[][][].class, fff.zip(new Integer[0][][], new Integer[0][][], new Integer[0][][], (x, y, z) -> x + y + z).getClass());
            assertEquals(Integer[][][].class, fff.zip(new Integer[0][][], new Integer[0][][], new Integer[0][][], 0, 0, 0, (x, y, z) -> x + y + z).getClass());
        }

        @Test
        void defaultedObjectZipTreatsNullSubarraysAsEmpty() {
            final Integer[][] left2 = { null, { 1, 2 } };
            final Integer[][] right2 = { { 10 }, null };
            assertArrayEquals(new Integer[][] { { 10 }, { 1, 2 } }, ff.zip(left2, right2, 0, 0, Integer::sum));

            final Integer[][][] left3 = { null, { null, { 1 } } };
            final Integer[][][] right3 = { { { 5 } }, { { 2 }, null } };
            assertArrayEquals(new Integer[][][] { { { 5 } }, { { 2 }, { 1 } } }, fff.zip(left3, right3, 0, 0, Integer::sum));
        }

        @Test
        void inferredZipSupportsCovariantReturnTypesAndEmptySubarrays() {
            final Throwables.BiFunction<Number, Number, Integer, RuntimeException> covBi = (x, y) -> x.intValue() + y.intValue();
            final Throwables.TriFunction<Number, Number, Number, Integer, RuntimeException> covTri = (x, y, z) -> x.intValue() + y.intValue() + z.intValue();
            final Number[][] num2A = { null, {}, { 1, 2 } };
            final Number[][] num2B = { null, {}, { 10, 20 } };
            final Number[][] num2C = { null, {}, { 100, 200 } };
            final Number[][][] num3A = { null, num2A, num2A, num2A };
            final Number[][][] num3B = { num2B, {}, num2B, num2B };
            final Number[][][] num3C = { num2C, num2C, null, num2C };

            assertArrayEquals(new Number[][] { {}, {}, { 11, 22 } }, ff.zip(num2A, num2B, covBi));
            assertArrayEquals(new Number[][] { {}, {}, { 11, 22 } }, ff.zip(num2A, num2B, 0, 0, covBi));
            assertArrayEquals(new Number[][] { {}, {}, { 111, 222 } }, ff.zip(num2A, num2B, num2C, covTri));
            assertArrayEquals(new Number[][] { {}, {}, { 111, 222 } }, ff.zip(num2A, num2B, num2C, 0, 0, 0, covTri));
            assertArrayEquals(new Number[][][] { {}, {}, { {}, {}, { 11, 22 } }, { {}, {}, { 11, 22 } } }, fff.zip(num3A, num3B, covBi));
            assertArrayEquals(new Number[][][] { { {}, {}, { 10, 20 } }, { {}, {}, { 1, 2 } }, { {}, {}, { 11, 22 } }, { {}, {}, { 11, 22 } } },
                    fff.zip(num3A, num3B, 0, 0, covBi));
            assertArrayEquals(new Number[][][] { {}, {}, {}, { {}, {}, { 111, 222 } } }, fff.zip(num3A, num3B, num3C, covTri));
            assertArrayEquals(new Number[][][] { { {}, {}, { 110, 220 } }, { {}, {}, { 101, 202 } }, { {}, {}, { 11, 22 } }, { {}, {}, { 111, 222 } } },
                    fff.zip(num3A, num3B, num3C, 0, 0, 0, covTri));
            assertArrayEquals(new Number[][][] { {}, {} }, fff.zip(new Number[][][] { null, {} }, new Number[][][] { {}, null }, 0, 0, covBi));
            assertArrayEquals(new Number[][][] { {}, {} },
                    fff.zip(new Number[][][] { null, {} }, new Number[][][] { {}, null }, new Number[][][] { null, {} }, 0, 0, 0, covTri));
        }

        @Test
        void explicitTargetZipReusesEmptySubarraysAcrossJaggedPlanes() {
            final Throwables.BiFunction<Number, Number, Integer, RuntimeException> covBi = (x, y) -> x.intValue() + y.intValue();
            final Throwables.TriFunction<Number, Number, Number, Integer, RuntimeException> covTri = (x, y, z) -> x.intValue() + y.intValue() + z.intValue();
            final Number[][] num2A = { null, {}, { 1, 2 } };
            final Number[][] num2B = { null, {}, { 10, 20 } };
            final Number[][] num2C = { null, {}, { 100, 200 } };
            final Number[][][] num3A = { null, num2A, num2A, num2A };
            final Number[][][] num3B = { num2B, {}, num2B, num2B };
            final Number[][][] num3C = { num2C, num2C, null, num2C };

            assertArrayEquals(new Integer[][][] { {}, {}, { {}, {}, { 11, 22 } }, { {}, {}, { 11, 22 } } }, fff.zip(num3A, num3B, covBi, Integer.class));
            assertArrayEquals(new Integer[][][] { {}, {} }, fff.zip(new Number[][][] { null, {} }, new Number[][][] { {}, null }, 0, 0, covBi, Integer.class));
            assertArrayEquals(new Integer[][][] { {}, {}, {}, { {}, {}, { 111, 222 } } }, fff.zip(num3A, num3B, num3C, covTri, Integer.class));
            assertArrayEquals(new Integer[][][] { {}, {} },
                    fff.zip(new Number[][][] { null, {} }, new Number[][][] { {}, null }, new Number[][][] { null, {} }, 0, 0, 0, covTri, Integer.class));
        }

        @Test
        void exactObjectArrayAndObjectTargetFastPathsCoverAllTwoAndThreeWayZipOverloads() {
            final Object[][] obj2A = { { "a" }, null, {}, { "b", "c" } };
            final Object[][] obj2B = { { 1 }, {}, null };
            final Object[][] obj2C = { { true, false }, null };

            // ff.zip 2-way inferred (a.getClass() == Object[][].class) and explicit String/Object targets with empty inputs
            assertEquals(Object[][].class, ff.zip(obj2A, obj2B, (x, y) -> x + ":" + y).getClass());
            assertArrayEquals(new Object[][] { { "a:1" }, {}, {} }, ff.zip(obj2A, obj2B, (x, y) -> x + ":" + y));
            assertArrayEquals(new String[0][], ff.zip((String[][]) null, new String[][] { { "x" } }, (x, y) -> x + y, String.class));
            assertArrayEquals(new String[0][], ff.zip(new String[][] { { "x" } }, (String[][]) null, (x, y) -> x + y, String.class));
            assertArrayEquals(new String[][] { {}, { "ab" } }, ff.zip(new String[][] { null, { "a" } }, new String[][] { { "x" }, { "b" } }, (x, y) -> x + y));

            // ff.zip 2-way defaulted: Object[][] fast path, null a with Object default, empty b with typed default, explicit empty
            assertArrayEquals(new Object[][] { { "a:1" }, {}, {}, { "b:0", "c:0" } }, ff.zip(obj2A, obj2B, "D", 0, (x, y) -> x + ":" + y));
            assertArrayEquals(new Object[][] { { "D:1" }, {}, {} }, ff.zip((Object[][]) null, obj2B, new Object(), 0, (x, y) -> "D:" + y));
            assertArrayEquals(new String[0][], ff.zip((String[][]) null, (String[][]) null, "D", "E", (x, y) -> x + y));
            assertArrayEquals(new String[0][], ff.zip((String[][]) null, (String[][]) null, "D", "E", (x, y) -> x + y, String.class));

            // ff.zip 3-way inferred (Object[][]) and explicit empty inputs + lazy emptyRow allocation
            assertEquals(Object[][].class, ff.zip(obj2A, obj2B, obj2C, (x, y, z) -> x + ":" + y + ":" + z).getClass());
            assertArrayEquals(new Object[][] { { "a:1:true" }, {} }, ff.zip(obj2A, obj2B, obj2C, (x, y, z) -> x + ":" + y + ":" + z));
            assertArrayEquals(new String[0][], ff.zip((String[][]) null, new String[][] { { "b" } }, new String[][] { { "c" } }, (x, y, z) -> x, String.class));
            assertArrayEquals(new String[0][], ff.zip(new String[][] { { "a" } }, (String[][]) null, new String[][] { { "c" } }, (x, y, z) -> x, String.class));
            assertArrayEquals(new String[0][], ff.zip(new String[][] { { "a" } }, new String[][] { { "b" } }, (String[][]) null, (x, y, z) -> x, String.class));
            assertArrayEquals(new String[][] { {}, { "abc" } },
                    ff.zip(new String[][] { null, { "a" } }, new String[][] { { "x" }, { "b" } }, new String[][] { { "y" }, { "c" } }, (x, y, z) -> x + y + z));

            // ff.zip 3-way defaulted: Object[][], null a with Object default, empty b & c with typed default, explicit all-empty, and zipTailDirect (lenB < lenC < lenA)
            assertArrayEquals(new Object[][] { { "a:1:true", "D:0:false" }, {}, {}, { "b:0:false", "c:0:false" } },
                    ff.zip(obj2A, obj2B, obj2C, "D", 0, false, (x, y, z) -> x + ":" + y + ":" + z));
            assertArrayEquals(new Object[][] { { "D:1:true", "D:0:false" }, {}, {} },
                    ff.zip((Object[][]) null, obj2B, obj2C, new Object(), 0, false, (x, y, z) -> "D:" + y + ":" + z));
            assertArrayEquals(new String[0][], ff.zip((String[][]) null, (String[][]) null, (String[][]) null, "D", "E", "F", (x, y, z) -> x + y + z));
            assertArrayEquals(new String[][] { { "DEF" } },
                    ff.zip((String[][]) null, (String[][]) null, new String[][] { { "F" } }, "D", "E", "z", (x, y, z) -> x + y + z));
            assertArrayEquals(new String[0][],
                    ff.zip((String[][]) null, (String[][]) null, (String[][]) null, "D", "E", "F", (x, y, z) -> x + y + z, String.class));
            assertArrayEquals(new String[][] { { "DEF" } },
                    ff.zip((String[][]) null, new String[][] { { "E" } }, (String[][]) null, "D", "e", "F", (x, y, z) -> x + y + z, String.class));
            assertArrayEquals(new String[][] { { "DEF" } },
                    ff.zip((String[][]) null, (String[][]) null, new String[][] { { "F" } }, "D", "E", "f", (x, y, z) -> x + y + z, String.class));
            assertArrayEquals(new String[][] { { "a1/b1/c1", "a2/B/c2", "a3/B/C", "a4/B/C" } }, ff.zip(new String[][] { { "a1", "a2", "a3", "a4" } },
                    new String[][] { { "b1" } }, new String[][] { { "c1", "c2" } }, "A", "B", "C", (x, y, z) -> x + "/" + y + "/" + z, String.class));

            // fff.zip 2-way & 3-way Object[][][] fast paths, trailing empty/non-empty planes, and empty-input shortcuts
            final Object[][][] obj3A = { { { "a" } }, null, {}, { { "tail" } } };
            final Object[][][] obj3B = { { { 1 } }, {} };
            final Object[][][] obj3C = { { { true } } };

            assertEquals(Object[][][].class, fff.zip(obj3A, obj3B, (x, y) -> x + ":" + y).getClass());
            assertArrayEquals(new Object[][][] { { { "a:1" } }, {} }, fff.zip(obj3A, obj3B, (x, y) -> x + ":" + y));
            assertArrayEquals(new Object[][][] { {} }, fff.zip(new Object[][][] { { { "a" } } }, new Object[][][] { null }, (x, y) -> x));
            assertArrayEquals(new String[0][][], fff.zip((String[][][]) null, new String[][][] { { { "b" } } }, (x, y) -> x, String.class));
            assertArrayEquals(new String[0][][], fff.zip(new String[][][] { { { "a" } } }, (String[][][]) null, (x, y) -> x, String.class));

            assertArrayEquals(new Object[][][] { { { "a:1" } }, {}, {}, { { "tail:0" } } }, fff.zip(obj3A, obj3B, "D", 0, (x, y) -> x + ":" + y));
            assertArrayEquals(new Object[][][] { { { "D:1" } } },
                    fff.zip(new Object[][][] { null }, new Object[][][] { { { 1 } } }, "D", 0, (x, y) -> x + ":" + y));
            assertArrayEquals(new Object[][][] { { { "D:1" } }, {} }, fff.zip((Object[][][]) null, obj3B, new Object(), 0, (x, y) -> "D:" + y));
            assertArrayEquals(new String[0][][], fff.zip((String[][][]) null, (String[][][]) null, "D", "E", (x, y) -> x + y));
            assertArrayEquals(new String[0][][], fff.zip((String[][][]) null, (String[][][]) null, "D", "E", (x, y) -> x + y, String.class));
            assertArrayEquals(new String[][][] { { { "DE" } } },
                    fff.zip((String[][][]) null, new String[][][] { { { "E" } } }, "D", "e", (x, y) -> x + y, String.class));
            // Trigger lazy emptyPlane allocation and reuse in fff.zipUnchecked when lenA < maxLen and lenB < maxLen
            assertArrayEquals(new String[][][] { { { "a1" } }, {}, { { "D2" } } },
                    fff.zip(new String[][][] { { { "a" } } }, new String[][][] { { { "1" } }, null, { { "2" } } }, "D", "E", (x, y) -> x + y));
            assertArrayEquals(new String[][][] { { { "a1" } }, {}, {}, { { "bE" } } },
                    fff.zip(new String[][][] { { { "a" } }, null, {}, { { "b" } } }, new String[][][] { { { "1" } } }, "D", "E", (x, y) -> x + y));

            assertEquals(Object[][][].class, fff.zip(obj3A, obj3B, obj3C, (x, y, z) -> x + ":" + y + ":" + z).getClass());
            assertArrayEquals(new Object[][][] { { { "a:1:true" } } }, fff.zip(obj3A, obj3B, obj3C, (x, y, z) -> x + ":" + y + ":" + z));
            assertArrayEquals(new Object[][][] { {}, {}, {} }, fff.zip(new Object[][][] { null, { { "a" } }, { { "a" } } },
                    new Object[][][] { { { "b" } }, null, { { "b" } } }, new Object[][][] { { { "c" } }, { { "c" } }, null }, (x, y, z) -> x));
            assertArrayEquals(new String[0][][],
                    fff.zip((String[][][]) null, new String[][][] { { { "b" } } }, new String[][][] { { { "c" } } }, (x, y, z) -> x, String.class));
            assertArrayEquals(new String[0][][],
                    fff.zip(new String[][][] { { { "a" } } }, (String[][][]) null, new String[][][] { { { "c" } } }, (x, y, z) -> x, String.class));
            assertArrayEquals(new String[0][][],
                    fff.zip(new String[][][] { { { "a" } } }, new String[][][] { { { "b" } } }, (String[][][]) null, (x, y, z) -> x, String.class));

            assertArrayEquals(new Object[][][] { { { "a:1:true" } }, {}, {}, { { "tail:0:false" } } },
                    fff.zip(obj3A, obj3B, obj3C, "D", 0, false, (x, y, z) -> x + ":" + y + ":" + z));
            assertArrayEquals(new Object[][][] { { { "D:1:true" } }, {} },
                    fff.zip((Object[][][]) null, obj3B, obj3C, new Object(), 0, false, (x, y, z) -> "D:" + y + ":" + z));
            assertArrayEquals(new String[0][][], fff.zip((String[][][]) null, (String[][][]) null, (String[][][]) null, "D", "E", "F", (x, y, z) -> x + y + z));
            assertArrayEquals(new String[][][] { { { "DEF" } } },
                    fff.zip((String[][][]) null, (String[][][]) null, new String[][][] { { { "F" } } }, "D", "E", "f", (x, y, z) -> x + y + z));
            assertArrayEquals(new String[0][][],
                    fff.zip((String[][][]) null, (String[][][]) null, (String[][][]) null, "D", "E", "F", (x, y, z) -> x + y + z, String.class));
            assertArrayEquals(new String[][][] { { { "DEF" } } },
                    fff.zip((String[][][]) null, new String[][][] { { { "E" } } }, (String[][][]) null, "D", "e", "F", (x, y, z) -> x + y + z, String.class));
            assertArrayEquals(new String[][][] { { { "DEF" } } },
                    fff.zip((String[][][]) null, (String[][][]) null, new String[][][] { { { "F" } } }, "D", "E", "f", (x, y, z) -> x + y + z, String.class));
        }
    }

    private static Stream<Arguments> raggedZipCases() {
        return ArrayTestSupport.primitiveTypes()
                .flatMap(type -> java.util.stream.IntStream.rangeClosed(1, 3)
                        .boxed()
                        .flatMap(dimensions -> Stream.of(2, 3)
                                .flatMap(operands -> Stream.of(false, true).map(padded -> Arguments.of(type, dimensions, operands, padded)))));
    }

    private static Object[] zipFixtures(final Class<?> type, final int dimensions) {
        Object single = primitiveArray(type, 1);
        Object ragged = primitiveArray(type, 2, 3);
        for (int depth = 2; depth <= dimensions; depth++) {
            single = nestedArray(type, depth, single);
            final Object empty = java.lang.reflect.Array.newInstance(type, new int[depth - 1]);
            ragged = nestedArray(type, depth, null, empty, ragged, singleChild(type, depth - 1));
        }
        return new Object[] { null, java.lang.reflect.Array.newInstance(type, new int[dimensions]), single, ragged };
    }

    private static Object singleChild(final Class<?> type, final int dimensions) {
        Object result = primitiveArray(type, 4);
        for (int depth = 2; depth <= dimensions; depth++) {
            result = nestedArray(type, depth, result);
        }
        return result;
    }

    // Declarative shape oracle: each dimension uses the shortest input without
    // defaults and the longest input with defaults, independently of the optimized
    // typed overloads. Record every leaf argument tuple as well as the result shape.
    private static Object expectedZip(final Class<?> type, final int dimensions, final Object[] inputs, final Object[] defaults, final boolean padded,
            final Object marker, final List<List<Object>> calls) {
        final int[] lengths = java.util.Arrays.stream(inputs).mapToInt(input -> input == null ? 0 : java.lang.reflect.Array.getLength(input)).toArray();
        final int length = padded ? java.util.Arrays.stream(lengths).max().orElseThrow() : java.util.Arrays.stream(lengths).min().orElseThrow();
        final Class<?> componentType = dimensions == 1 ? type : arrayType(type, dimensions - 1);
        final Object result = java.lang.reflect.Array.newInstance(componentType, length);
        for (int position = 0; position < length; position++) {
            final Object[] values = new Object[inputs.length];
            for (int operand = 0; operand < inputs.length; operand++) {
                values[operand] = position < lengths[operand] ? java.lang.reflect.Array.get(inputs[operand], position)
                        : dimensions == 1 ? defaults[operand] : null;
            }
            if (dimensions == 1) {
                calls.add(java.util.Arrays.asList(values));
                java.lang.reflect.Array.set(result, position, marker);
            } else {
                java.lang.reflect.Array.set(result, position, expectedZip(type, dimensions - 1, values, defaults, padded, marker, calls));
            }
        }
        return result;
    }
}
