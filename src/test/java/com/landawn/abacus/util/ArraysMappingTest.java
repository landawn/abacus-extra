/*
 * Copyright (C) 2024 HaiYang Li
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

import static com.landawn.abacus.util.ArrayTestSupport.arrayMethod;
import static com.landawn.abacus.util.ArrayTestSupport.arrayType;
import static com.landawn.abacus.util.ArrayTestSupport.callback;
import static com.landawn.abacus.util.ArrayTestSupport.invokeArrayMethod;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.io.Serializable;
import java.lang.reflect.Array;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Stream;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;

import com.landawn.abacus.util.Arrays.f;
import com.landawn.abacus.util.Arrays.ff;
import com.landawn.abacus.util.Arrays.fff;

class ArraysMappingTest {

    private record Cell(String label) {
    }

    private record EmptyMappingCase(String label, Class<?> expectedType, Function<AtomicInteger, Object> onNull, Function<AtomicInteger, Object> onEmpty) {
        @Override
        public String toString() {
            return label;
        }
    }

    @Nested
    class MapToObjTests {

        @ParameterizedTest(name = "{0}, dimension {1}: null and empty outer arrays")
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#primitiveArrayCases")
        void nullOrEmptyOuterArrayPreservesResultTypeWithoutCallingMapper(Class<?> elementType, int dimensions) throws Throwable {
            final Method method = arrayMethod("mapToObj", elementType, dimensions, 3);
            final int[] calls = { 0 };
            final Object mapper = callback(method.getParameterTypes()[1], values -> {
                calls[0]++;
                return "unexpected";
            });

            for (final Object input : new Object[] { null, Array.newInstance(elementType, new int[dimensions]) }) {
                for (final Class<?> targetType : new Class<?>[] { Object.class, String.class, Integer.class }) {
                    final Object result = invokeArrayMethod(method, input, mapper, targetType);
                    assertNotNull(result);
                    assertEquals(arrayType(targetType, dimensions), result.getClass());
                    assertEquals(0, Array.getLength(result));
                }
            }
            assertEquals(0, calls[0]);
        }

        @ParameterizedTest(name = "{0}, dimension {1}: transforms values across Object, String, and generic target paths")
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#primitiveArrayCases")
        void transformsPrimitiveArraysAndPreservesRuntimeTypeAndRaggedStructure(Class<?> elementType, int dimensions) throws Throwable {
            final Method method = arrayMethod("mapToObj", elementType, dimensions, 3);
            final String prefix = elementType.getSimpleName() + ":";
            final Object cellMapper = callback(method.getParameterTypes()[1], args -> new Cell(prefix + args[0]));
            final Object stringMapper = callback(method.getParameterTypes()[1], args -> prefix + args[0]);

            final String s1 = prefix + ArrayTestSupport.primitiveValue(elementType, 1);
            final String sNeg2 = prefix + ArrayTestSupport.primitiveValue(elementType, -2);
            final String s3 = prefix + ArrayTestSupport.primitiveValue(elementType, 3);
            final Cell c1 = new Cell(s1);
            final Cell cNeg2 = new Cell(sNeg2);
            final Cell c3 = new Cell(s3);

            switch (dimensions) {
                case 1 -> {
                    final Object vector = ArrayTestSupport.primitiveArray(elementType, 1, -2, 3);
                    final Object[] asObject = (Object[]) invokeArrayMethod(method, vector, stringMapper, Object.class);
                    assertEquals(Object[].class, asObject.getClass());
                    assertArrayEquals(new Object[] { s1, sNeg2, s3 }, asObject);

                    final String[] asString = (String[]) invokeArrayMethod(method, vector, stringMapper, String.class);
                    assertEquals(String[].class, asString.getClass());
                    assertArrayEquals(new String[] { s1, sNeg2, s3 }, asString);

                    final Cell[] asCell = (Cell[]) invokeArrayMethod(method, vector, cellMapper, Cell.class);
                    assertEquals(Cell[].class, asCell.getClass());
                    assertArrayEquals(new Cell[] { c1, cNeg2, c3 }, asCell);
                }
                case 2 -> {
                    final Object pairRow = ArrayTestSupport.primitiveArray(elementType, 1, -2);
                    final Object grid = ArrayTestSupport.nestedArray(elementType, 2, pairRow, null, ArrayTestSupport.primitiveArray(elementType),
                            ArrayTestSupport.primitiveArray(elementType, 3));
                    final Object[][] asObject = (Object[][]) invokeArrayMethod(method, grid, stringMapper, Object.class);
                    assertEquals(Object[][].class, asObject.getClass());
                    assertArrayEquals(new Object[][] { { s1, sNeg2 }, {}, {}, { s3 } }, asObject);

                    final String[][] asString = (String[][]) invokeArrayMethod(method, grid, stringMapper, String.class);
                    assertEquals(String[][].class, asString.getClass());
                    assertEquals(String[].class, asString[1].getClass());
                    assertArrayEquals(new String[][] { { s1, sNeg2 }, {}, {}, { s3 } }, asString);

                    final Cell[][] asCell = (Cell[][]) invokeArrayMethod(method, grid, cellMapper, Cell.class);
                    assertEquals(Cell[][].class, asCell.getClass());
                    assertEquals(Cell[].class, asCell[1].getClass());
                    assertArrayEquals(new Cell[][] { { c1, cNeg2 }, {}, {}, { c3 } }, asCell);
                }
                case 3 -> {
                    final Object singleRow = ArrayTestSupport.primitiveArray(elementType, 3);
                    final Object plane = ArrayTestSupport.nestedArray(elementType, 2, singleRow, null, ArrayTestSupport.primitiveArray(elementType));
                    final Object cube = ArrayTestSupport.nestedArray(elementType, 3, plane, null, ArrayTestSupport.nestedArray(elementType, 2));
                    final Object[][][] asObject = (Object[][][]) invokeArrayMethod(method, cube, stringMapper, Object.class);
                    assertEquals(Object[][][].class, asObject.getClass());
                    assertArrayEquals(new Object[][][] { { { s3 }, {}, {} }, {}, {} }, asObject);

                    final String[][][] asString = (String[][][]) invokeArrayMethod(method, cube, stringMapper, String.class);
                    assertEquals(String[][][].class, asString.getClass());
                    assertEquals(String[][].class, asString[1].getClass());
                    assertEquals(String[].class, asString[0][1].getClass());
                    assertArrayEquals(new String[][][] { { { s3 }, {}, {} }, {}, {} }, asString);

                    final Cell[][][] asCell = (Cell[][][]) invokeArrayMethod(method, cube, cellMapper, Cell.class);
                    assertEquals(Cell[][][].class, asCell.getClass());
                    assertEquals(Cell[][].class, asCell[1].getClass());
                    assertEquals(Cell[].class, asCell[0][1].getClass());
                    assertArrayEquals(new Cell[][][] { { { c3 }, {}, {} }, {}, {} }, asCell);
                }
                default -> throw new AssertionError("Unexpected dimension: " + dimensions);
            }
        }

        @Test
        void primitiveGridsMappedToObjectKeepMixedResultsAndNormalizeEmptyRows() {
            final Object[][][] grids = { Arrays.mapToObj(new boolean[][] { null, {}, { true, false } }, v -> v ? "yes" : 0, Object.class),
                    Arrays.mapToObj(new byte[][] { null, {}, { 1, 0 } }, v -> v == 1 ? "yes" : 0, Object.class),
                    Arrays.mapToObj(new char[][] { null, {}, { 1, 0 } }, v -> v == 1 ? "yes" : 0, Object.class),
                    Arrays.mapToObj(new short[][] { null, {}, { 1, 0 } }, v -> v == 1 ? "yes" : 0, Object.class),
                    Arrays.mapToObj(new int[][] { null, {}, { 1, 0 } }, v -> v == 1 ? "yes" : 0, Object.class),
                    Arrays.mapToObj(new long[][] { null, {}, { 1, 0 } }, v -> v == 1 ? "yes" : 0, Object.class),
                    Arrays.mapToObj(new float[][] { null, {}, { 1, 0 } }, v -> v == 1 ? "yes" : 0, Object.class),
                    Arrays.mapToObj(new double[][] { null, {}, { 1, 0 } }, v -> v == 1 ? "yes" : 0, Object.class) };

            for (final Object[][] grid : grids) {
                assertSame(Object[][].class, grid.getClass());
                assertSame(grid[0], grid[1]);
                assertArrayEquals(new Object[][] { {}, {}, { "yes", 0 } }, grid);
            }
        }

        @ParameterizedTest(name = "{0}: array-valued target adds dimension and maps shared planes separately")
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#primitiveTypes")
        void preservesArrayValuedTargetsAndMapsEachSharedPlaneSeparately(Class<?> elementType) throws Throwable {
            final Method method = arrayMethod("mapToObj", elementType, 3, 3);
            final Object row = ArrayTestSupport.primitiveArray(elementType, 1);
            final Object plane = ArrayTestSupport.nestedArray(elementType, 2, row, null, ArrayTestSupport.primitiveArray(elementType));
            final Object cube = ArrayTestSupport.nestedArray(elementType, 3, plane, null, ArrayTestSupport.nestedArray(elementType, 2), plane);
            final int[] calls = { 0 };
            final Object mapper = callback(method.getParameterTypes()[1], args -> new int[] { ++calls[0] });

            // Each int[] returned by the mapper is one element, adding a fourth dimension to the result.
            final int[][][][] result = (int[][][][]) invokeArrayMethod(method, cube, mapper, int[].class);
            assertArrayEquals(new int[][][][] { { { { 1 } }, {}, {} }, {}, {}, { { { 2 } }, {}, {} } }, result);
            assertEquals(2, calls[0]);
            assertNotSame(result[0], result[3]);
            assertNotSame(result[0][0], result[3][0]);
        }

        @Test
        void preservesNullValuesReturnedByMapper() {
            final String[] vector = Arrays.mapToObj(new int[] { 1, 2, 3 }, i -> i == 2 ? null : "v" + i, String.class);
            assertEquals(String[].class, vector.getClass());
            assertArrayEquals(new String[] { "v1", null, "v3" }, vector);

            final String[][] grid = Arrays.mapToObj(new int[][] { { 1, 2 }, null, { 3 } }, i -> i == 2 ? null : "v" + i, String.class);
            assertEquals(String[][].class, grid.getClass());
            assertArrayEquals(new String[][] { { "v1", null }, {}, { "v3" } }, grid);
        }

        @Test
        void passesBoundaryAndSpecialFloatingPointValuesToMapper() {
            assertArrayEquals(new String[] { "true", "false" }, Arrays.mapToObj(new boolean[] { true, false }, String::valueOf, String.class));
            assertArrayEquals(new Integer[] { 0, 65535 }, Arrays.mapToObj(new char[] { '\0', Character.MAX_VALUE }, c -> (int) c, Integer.class));
            assertArrayEquals(new String[] { "-128", "127" }, Arrays.mapToObj(new byte[] { Byte.MIN_VALUE, Byte.MAX_VALUE }, String::valueOf, String.class));
            assertArrayEquals(new String[] { "-32768", "32767" },
                    Arrays.mapToObj(new short[] { Short.MIN_VALUE, Short.MAX_VALUE }, String::valueOf, String.class));
            assertArrayEquals(new String[] { "-2147483648", "2147483647" },
                    Arrays.mapToObj(new int[] { Integer.MIN_VALUE, Integer.MAX_VALUE }, String::valueOf, String.class));
            assertArrayEquals(new String[] { String.valueOf(Long.MIN_VALUE), String.valueOf(Long.MAX_VALUE) },
                    Arrays.mapToObj(new long[] { Long.MIN_VALUE, Long.MAX_VALUE }, String::valueOf, String.class));

            final Integer[] floatBits = Arrays.mapToObj(new float[] { Float.NaN, -0.0f, 0.0f, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY },
                    Float::floatToIntBits, Integer.class);
            assertArrayEquals(new Integer[] { Float.floatToIntBits(Float.NaN), Float.floatToIntBits(-0.0f), Float.floatToIntBits(0.0f),
                    Float.floatToIntBits(Float.POSITIVE_INFINITY), Float.floatToIntBits(Float.NEGATIVE_INFINITY) }, floatBits);

            final Long[] doubleBits = Arrays.mapToObj(new double[] { Double.NaN, -0.0d, 0.0d, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY },
                    Double::doubleToLongBits, Long.class);
            assertArrayEquals(new Long[] { Double.doubleToLongBits(Double.NaN), Double.doubleToLongBits(-0.0d), Double.doubleToLongBits(0.0d),
                    Double.doubleToLongBits(Double.POSITIVE_INFINITY), Double.doubleToLongBits(Double.NEGATIVE_INFINITY) }, doubleBits);
        }

        @Test
        void mapsLargeIntVectorPreservingBothEnds() {
            final int size = 10_000;
            final int[] input = new int[size];
            for (int i = 0; i < size; i++) {
                input[i] = i;
            }

            final String[] result = Arrays.mapToObj(input, i -> "Item:" + i, String.class);
            assertEquals(String[].class, result.getClass());
            assertEquals(size, result.length);
            assertEquals("Item:0", result[0]);
            assertEquals("Item:9999", result[size - 1]);
        }

        @Test
        void propagatesCheckedAndRuntimeExceptionsAtFailingElement() {
            final int[] input = { 1, 2, 3 };
            final int[] checkedCalls = { 0 };
            final Throwables.IntFunction<String, IOException> checkedMapper = i -> {
                checkedCalls[0]++;
                if (i == 2) {
                    throw new IOException("conversion failed");
                }
                return String.valueOf(i);
            };
            final IOException checked = assertThrows(IOException.class, () -> Arrays.mapToObj(input, checkedMapper, String.class));
            assertEquals("conversion failed", checked.getMessage());
            assertEquals(2, checkedCalls[0]);

            final RuntimeException runtime = assertThrows(RuntimeException.class, () -> Arrays.mapToObj(input, i -> {
                if (i == 2) {
                    throw new RuntimeException("boom");
                }
                return "v" + i;
            }, String.class));
            assertEquals("boom", runtime.getMessage());
        }
    }

    @Nested
    class PrimitiveCrossTypeMappingTests {

        @ParameterizedTest(name = "{0}")
        @MethodSource("emptyCrossTypeCases")
        void nullAndEmptyOuterArraysReturnEmptyWithoutCallingMapper(EmptyMappingCase testCase) {
            final AtomicInteger calls = new AtomicInteger();

            final Object fromNull = testCase.onNull().apply(calls);
            assertNotNull(fromNull);
            assertEquals(testCase.expectedType(), fromNull.getClass());
            assertEquals(0, Array.getLength(fromNull));

            final Object fromEmpty = testCase.onEmpty().apply(calls);
            assertNotNull(fromEmpty);
            assertEquals(testCase.expectedType(), fromEmpty.getClass());
            assertEquals(0, Array.getLength(fromEmpty));

            assertEquals(0, calls.get());
        }

        private static Stream<EmptyMappingCase> emptyCrossTypeCases() {
            return Stream.of(//
                    new EmptyMappingCase("int[] -> long[]", long[].class, c -> Arrays.mapToLong((int[]) null, i -> c.incrementAndGet()),
                            c -> Arrays.mapToLong(new int[0], i -> c.incrementAndGet())),
                    new EmptyMappingCase("int[][] -> long[][]", long[][].class, c -> Arrays.mapToLong((int[][]) null, i -> c.incrementAndGet()),
                            c -> Arrays.mapToLong(new int[0][], i -> c.incrementAndGet())),
                    new EmptyMappingCase("int[][][] -> long[][][]", long[][][].class, c -> Arrays.mapToLong((int[][][]) null, i -> c.incrementAndGet()),
                            c -> Arrays.mapToLong(new int[0][][], i -> c.incrementAndGet())),
                    new EmptyMappingCase("int[] -> double[]", double[].class, c -> Arrays.mapToDouble((int[]) null, i -> c.incrementAndGet()),
                            c -> Arrays.mapToDouble(new int[0], i -> c.incrementAndGet())),
                    new EmptyMappingCase("int[][] -> double[][]", double[][].class, c -> Arrays.mapToDouble((int[][]) null, i -> c.incrementAndGet()),
                            c -> Arrays.mapToDouble(new int[0][], i -> c.incrementAndGet())),
                    new EmptyMappingCase("int[][][] -> double[][][]", double[][][].class, c -> Arrays.mapToDouble((int[][][]) null, i -> c.incrementAndGet()),
                            c -> Arrays.mapToDouble(new int[0][][], i -> c.incrementAndGet())),
                    new EmptyMappingCase("long[] -> int[]", int[].class, c -> Arrays.mapToInt((long[]) null, l -> c.incrementAndGet()),
                            c -> Arrays.mapToInt(new long[0], l -> c.incrementAndGet())),
                    new EmptyMappingCase("long[][] -> int[][]", int[][].class, c -> Arrays.mapToInt((long[][]) null, l -> c.incrementAndGet()),
                            c -> Arrays.mapToInt(new long[0][], l -> c.incrementAndGet())),
                    new EmptyMappingCase("long[][][] -> int[][][]", int[][][].class, c -> Arrays.mapToInt((long[][][]) null, l -> c.incrementAndGet()),
                            c -> Arrays.mapToInt(new long[0][][], l -> c.incrementAndGet())),
                    new EmptyMappingCase("long[] -> double[]", double[].class, c -> Arrays.mapToDouble((long[]) null, l -> c.incrementAndGet()),
                            c -> Arrays.mapToDouble(new long[0], l -> c.incrementAndGet())),
                    new EmptyMappingCase("long[][] -> double[][]", double[][].class, c -> Arrays.mapToDouble((long[][]) null, l -> c.incrementAndGet()),
                            c -> Arrays.mapToDouble(new long[0][], l -> c.incrementAndGet())),
                    new EmptyMappingCase("long[][][] -> double[][][]", double[][][].class, c -> Arrays.mapToDouble((long[][][]) null, l -> c.incrementAndGet()),
                            c -> Arrays.mapToDouble(new long[0][][], l -> c.incrementAndGet())),
                    new EmptyMappingCase("double[] -> int[]", int[].class, c -> Arrays.mapToInt((double[]) null, d -> c.incrementAndGet()),
                            c -> Arrays.mapToInt(new double[0], d -> c.incrementAndGet())),
                    new EmptyMappingCase("double[][] -> int[][]", int[][].class, c -> Arrays.mapToInt((double[][]) null, d -> c.incrementAndGet()),
                            c -> Arrays.mapToInt(new double[0][], d -> c.incrementAndGet())),
                    new EmptyMappingCase("double[][][] -> int[][][]", int[][][].class, c -> Arrays.mapToInt((double[][][]) null, d -> c.incrementAndGet()),
                            c -> Arrays.mapToInt(new double[0][][], d -> c.incrementAndGet())),
                    new EmptyMappingCase("double[] -> long[]", long[].class, c -> Arrays.mapToLong((double[]) null, d -> c.incrementAndGet()),
                            c -> Arrays.mapToLong(new double[0], d -> c.incrementAndGet())),
                    new EmptyMappingCase("double[][] -> long[][]", long[][].class, c -> Arrays.mapToLong((double[][]) null, d -> c.incrementAndGet()),
                            c -> Arrays.mapToLong(new double[0][], d -> c.incrementAndGet())),
                    new EmptyMappingCase("double[][][] -> long[][][]", long[][][].class, c -> Arrays.mapToLong((double[][][]) null, d -> c.incrementAndGet()),
                            c -> Arrays.mapToLong(new double[0][][], d -> c.incrementAndGet())));
        }

        @Test
        void intMapToLongScalesBeyondIntRangeAndPreservesRaggedStructure() {
            assertArrayEquals(new long[] { -1_000_000_000L, 0L, 1_000_000_000L, 3_000_000_000L },
                    Arrays.mapToLong(new int[] { -1, 0, 1, 3 }, i -> i * 1_000_000_000L));
            assertArrayEquals(new long[] { 4200L }, Arrays.mapToLong(new int[] { 42 }, i -> i * 100L));

            final int[][] grid = { { 1, 2, 3 }, null, {}, { 4 } };
            assertArrayEquals(new long[][] { { 10L, 20L, 30L }, {}, {}, { 40L } }, Arrays.mapToLong(grid, i -> i * 10L));

            final int[][][] cube = { { { 1, 2 }, null, {} }, null, { { 3, 4 } } };
            assertArrayEquals(new long[][][] { { { 1L, 4L }, {}, {} }, {}, { { 9L, 16L } } }, Arrays.mapToLong(cube, i -> (long) i * i));
        }

        @Test
        void intMapToDoubleAppliesFloatingPointTransformsAndPreservesRaggedStructure() {
            assertArrayEquals(new double[] { 0.5, 1.0, 1.5, 2.0 }, Arrays.mapToDouble(new int[] { 1, 2, 3, 4 }, i -> i / 2.0));

            final double[] roots = Arrays.mapToDouble(new int[] { 10, 20, 30 }, Math::sqrt);
            assertArrayEquals(new double[] { Math.sqrt(10), Math.sqrt(20), Math.sqrt(30) }, roots, 1e-12);

            final int[][] grid = { { 1, 2 }, null, {}, { 3 } };
            assertArrayEquals(new double[][] { { 0.5, 1.0 }, {}, {}, { 1.5 } }, Arrays.mapToDouble(grid, i -> i * 0.5));

            final int[][][] cube = { { { 1, 2 }, null, {} }, null, { { 3 } } };
            assertArrayEquals(new double[][][] { { { 0.5, 1.0 }, {}, {} }, {}, { { 1.5 } } }, Arrays.mapToDouble(cube, i -> i * 0.5));
        }

        @Test
        void intMapToLongAndDoubleHandleLargeVector() {
            final int size = 1_000;
            final int[] input = new int[size];
            for (int i = 0; i < size; i++) {
                input[i] = i;
            }

            final long[] squares = Arrays.mapToLong(input, i -> (long) i * i);
            assertEquals(size, squares.length);
            assertEquals(0L, squares[0]);
            assertEquals(998_001L, squares[size - 1]);

            final double[] roots = Arrays.mapToDouble(input, Math::sqrt);
            assertEquals(size, roots.length);
            assertEquals(0.0, roots[0], 0.0);
            assertEquals(Math.sqrt(999), roots[size - 1], 1e-12);
        }

        @Test
        void longMapToIntHandlesNarrowingOverflowAndRaggedStructure() {
            assertArrayEquals(new int[] { -1, 0, 0 }, Arrays.mapToInt(new long[] { Long.MAX_VALUE, 0L, Long.MIN_VALUE }, l -> (int) l));
            assertArrayEquals(new int[] { 1, 2, 0xFFFF }, Arrays.mapToInt(new long[] { 1L, 2L, Long.MAX_VALUE }, l -> (int) (l & 0xFFFF)));

            final long[][] grid = { { 2L, 4L }, null, {}, { 6L } };
            assertArrayEquals(new int[][] { { 1, 2 }, {}, {}, { 3 } }, Arrays.mapToInt(grid, l -> (int) (l / 2)));

            final long[][][] cube = { { { 2L, 4L }, null, {} }, null, { { 6L } } };
            assertArrayEquals(new int[][][] { { { 1, 2 }, {}, {} }, {}, { { 3 } } }, Arrays.mapToInt(cube, l -> (int) (l / 2)));
        }

        @Test
        void longMapToDoubleScalesValuesAndPreservesRaggedStructure() {
            assertArrayEquals(new double[] { 1.0, 2.0, 3.0 }, Arrays.mapToDouble(new long[] { 100L, 200L, 300L }, l -> l / 100.0));

            final long[][] grid = { { 100L, 200L }, null, {}, { 300L } };
            assertArrayEquals(new double[][] { { 1.0, 2.0 }, {}, {}, { 3.0 } }, Arrays.mapToDouble(grid, l -> l / 100.0));

            final long[][][] cube = { { { 100L, 200L }, null, {} }, null, { { 300L } } };
            assertArrayEquals(new double[][][] { { { 1.0, 2.0 }, {}, {} }, {}, { { 3.0 } } }, Arrays.mapToDouble(cube, l -> l * 0.01));
        }

        @Test
        void doubleMapToIntSupportsRoundingTruncationAndRaggedStructure() {
            assertArrayEquals(new int[] { 2, 3, 3, 5 }, Arrays.mapToInt(new double[] { 1.5, 2.7, 3.2, 4.9 }, d -> (int) Math.round(d)));
            assertArrayEquals(new int[] { -2, -2, -4 }, Arrays.mapToInt(new double[] { -1.7, -2.3, -3.9 }, d -> (int) Math.round(d)));
            assertArrayEquals(new int[] { 1, -2, 3, 0, Integer.MAX_VALUE },
                    Arrays.mapToInt(new double[] { 1.7, -2.3, 3.999, Double.NaN, Double.POSITIVE_INFINITY }, d -> (int) d));

            final double[][] grid = { { 1.5, 2.7 }, null, {}, { 3.2 } };
            assertArrayEquals(new int[][] { { 2, 3 }, {}, {}, { 3 } }, Arrays.mapToInt(grid, d -> (int) Math.round(d)));

            final double[][][] cube = { { { 1.5, 2.7 }, null, {} }, null, { { 5.1, 6.8 } } };
            assertArrayEquals(new int[][][] { { { 2, 3 }, {}, {} }, {}, { { 6, 7 } } }, Arrays.mapToInt(cube, d -> (int) Math.ceil(d)));
        }

        @Test
        void doubleMapToLongSupportsRoundingTruncationLargeValuesAndRaggedStructure() {
            assertArrayEquals(new long[] { 2L, 3L, 3L, 4L }, Arrays.mapToLong(new double[] { 1.5, 2.7, 3.2, 3.9 }, Math::round));
            assertArrayEquals(new long[] { 1L, -2L, 10_000_000_000L }, Arrays.mapToLong(new double[] { 1.7, -2.3, 1e10 }, d -> (long) d));
            assertArrayEquals(new long[] { 1050L, 2075L, 3025L }, Arrays.mapToLong(new double[] { 10.50, 20.75, 30.25 }, d -> (long) (d * 100)));

            final double[][] grid = { { 1.9, 2.1 }, null, {}, { 3.5 } };
            assertArrayEquals(new long[][] { { 2L, 2L }, {}, {}, { 4L } }, Arrays.mapToLong(grid, Math::round));

            final double[][][] cube = { { { 99.9, 199.9 }, null, {} }, null, { { 30.5 } } };
            assertArrayEquals(new long[][][] { { { 99L, 199L }, {}, {} }, {}, { { 30L } } }, Arrays.mapToLong(cube, d -> (long) Math.floor(d)));
        }

        @Test
        void propagatesCheckedAndRuntimeExceptionsFromCrossTypeMappers() {
            final Throwables.IntToLongFunction<IOException> checkedIntToLong = i -> {
                if (i == 2) {
                    throw new IOException("checked failure");
                }
                return i * 1000L;
            };
            assertEquals("checked failure", assertThrows(IOException.class, () -> Arrays.mapToLong(new int[] { 1, 2, 3 }, checkedIntToLong)).getMessage());

            assertEquals("boom", assertThrows(RuntimeException.class, () -> Arrays.mapToDouble(new int[] { 1, 2 }, i -> {
                throw new RuntimeException("boom");
            })).getMessage());

            assertEquals("invalid value", assertThrows(IllegalArgumentException.class, () -> Arrays.mapToDouble(new long[] { 1L, 2L, 3L }, l -> {
                if (l == 2L) {
                    throw new IllegalArgumentException("invalid value");
                }
                return l * 0.5;
            })).getMessage());
        }
    }

    @Nested
    class ObjectMapTests {

        @ParameterizedTest(name = "f.map({0}) returns empty Integer[]")
        @NullAndEmptySource
        void vectorMapReturnsEmptyTypedArrayWithoutCallingMapper(String[] input) {
            final AtomicInteger calls = new AtomicInteger();
            final Integer[] result = f.map(input, s -> {
                calls.incrementAndGet();
                return Integer.valueOf(s);
            }, Integer.class);
            assertEquals(Integer[].class, result.getClass());
            assertEquals(0, result.length);
            assertEquals(0, calls.get());
        }

        @Test
        void vectorMapTransformsChainsHandlesNullElementsAndPropagatesExceptions() {
            final String[] input = { "1", "2", "3" };
            final Integer[] parsed = f.map(input, Integer::valueOf, Integer.class);
            assertEquals(Integer[].class, parsed.getClass());
            assertArrayEquals(new Integer[] { 1, 2, 3 }, parsed);

            final String[] labeled = f.map(parsed, i -> "Value: " + (i * 2), String.class);
            assertArrayEquals(new String[] { "Value: 2", "Value: 4", "Value: 6" }, labeled);

            final String[] withNull = f.map(new String[] { "1", null, "3" }, s -> s == null ? "NULL" : s, String.class);
            assertArrayEquals(new String[] { "1", "NULL", "3" }, withNull);

            assertThrows(NumberFormatException.class, () -> f.map(new String[] { "1", "abc", "3" }, Integer::valueOf, Integer.class));
        }

        @Test
        void arrayValuedTargetElementTypePreservesRequestedRuntimeComponentType() {
            final Integer[] row = { 1, null };
            // Results of different array types must all fit, so the target cannot narrow to one of them.
            final Object[][] expected = { { "one" }, new Integer[] { 2 } };
            final Object[][] mapped = f.map(row, value -> value == null ? new Integer[] { 2 } : new Object[] { "one" }, Object[].class);
            assertSame(Object[][].class, mapped.getClass());
            assertArrayEquals(expected, mapped);

            final Object[][][] grid = ff.map(new Integer[][] { null, row }, value -> value == null ? new Integer[] { 2 } : new Object[] { "one" },
                    Object[].class);
            assertSame(Object[][][].class, grid.getClass());
            assertSame(Object[][].class, grid[1].getClass());
            assertArrayEquals(new Object[][][] { {}, expected }, grid);
        }

        @Test
        void objectTargetResultsKeepMixedValuesAndNormalizeEmptyRowsAndPlanes() {
            final Integer[] row = { 1, null, 3 };
            final Object[] expected = { 1, "missing", 3 };
            final Object[] mapped = f.map(row, value -> value == null ? "missing" : value, Object.class);
            assertSame(Object[].class, mapped.getClass());
            assertArrayEquals(expected, mapped);

            final Integer[][][] source = { null, {}, { null, {}, row } };
            final Object[][][] cube = fff.map(source, value -> value == null ? "missing" : value, Object.class);
            assertSame(Object[][][].class, cube.getClass());
            assertArrayEquals(new Object[][][] { {}, {}, { {}, {}, expected } }, cube);
            assertSame(cube[0], cube[1]);
            assertSame(cube[2][0], cube[2][1]);
            assertArrayEquals(cube, fff.map(cube, value -> value));
            assertSame(cube[0], ff.map((Integer[][]) null, value -> value, Object.class));
            assertEquals(0, fff.map((Integer[][][]) null, value -> value, Object.class).length);
        }

        @Test
        void inferredGridMapPreservesRuntimeTypeAndRaggedStructureAndRejectsNullInput() {
            assertThrows(IllegalArgumentException.class, () -> ff.map((Integer[][]) null, x -> x * 2));

            final Number[][] emptyGrid = new Integer[0][];
            final Number[][] mappedEmpty = ff.map(emptyGrid, n -> n);
            assertEquals(Integer[][].class, mappedEmpty.getClass());
            assertEquals(0, mappedEmpty.length);

            final Integer[][] emptyRows = { {}, {}, {} };
            final Integer[][] mappedEmptyRows = ff.map(emptyRows, n -> n + 1);
            assertEquals(Integer[][].class, mappedEmptyRows.getClass());
            assertArrayEquals(new Integer[][] { {}, {}, {} }, mappedEmptyRows);

            final Number[][] jagged = new Integer[][] { { 1, 2 }, null, {}, { 3, 4, 5 } };
            final Number[][] mappedJagged = ff.map(jagged, n -> n.intValue() * 2);
            assertEquals(Integer[][].class, mappedJagged.getClass());
            assertArrayEquals(new Integer[][] { { 2, 4 }, {}, {}, { 6, 8, 10 } }, mappedJagged);

            // Declared Number[][] holds mixed subtypes and nulls without narrowing the array component type.
            final Number[][] mixedNumbers = { { 1, 2L }, { 3.0, 4f } };
            final Number[][] mappedMixed = ff.map(mixedNumbers, n -> n.intValue() == 2 ? null : n);
            assertEquals(Number[][].class, mappedMixed.getClass());
            assertEquals(Integer.valueOf(1), mappedMixed[0][0]);
            assertNull(mappedMixed[0][1]);
            assertEquals(Double.valueOf(3.0), mappedMixed[1][0]);
            assertEquals(Float.valueOf(4f), mappedMixed[1][1]);

            final Object[][] objects = { { "a", "bb" } };
            final Object[][] mappedObjects = ff.map(objects, s -> ((String) s).length() % 2 == 0 ? (Object) 1L : (Object) 1);
            assertEquals(Object[][].class, mappedObjects.getClass());
            assertArrayEquals(new Object[][] { { 1, 1L } }, mappedObjects);

            assertArrayEquals(new String[][] { { "A", "B" }, { "C", "D" } }, ff.map(new String[][] { { "a", "b" }, { "c", "d" } }, String::toUpperCase));
        }

        @Test
        void explicitTargetGridMapHandlesNullEmptyRaggedAndSupertypeTargets() {
            final Integer[][] fromNull = ff.map((String[][]) null, Integer::parseInt, Integer.class);
            assertEquals(Integer[][].class, fromNull.getClass());
            assertEquals(0, fromNull.length);

            final Integer[][] fromEmpty = ff.map(new String[0][], Integer::parseInt, Integer.class);
            assertEquals(Integer[][].class, fromEmpty.getClass());
            assertEquals(0, fromEmpty.length);

            final String[][] ragged = { { "1", "2" }, null, {}, { "3" } };
            final Integer[][] parsed = ff.map(ragged, Integer::parseInt, Integer.class);
            assertEquals(Integer[][].class, parsed.getClass());
            assertArrayEquals(new Integer[][] { { 1, 2 }, {}, {}, { 3 } }, parsed);

            // Explicit target allows widening beyond the runtime component type of the input array.
            final Serializable[][] backedByIntegers = new Integer[][] { { 1 } };
            assertThrows(IllegalArgumentException.class, () -> ff.map(backedByIntegers, x -> "s"));
            final Serializable[][] widened = ff.map(backedByIntegers, x -> "s", Serializable.class);
            assertEquals(Serializable[][].class, widened.getClass());
            assertArrayEquals(new Serializable[][] { { "s" } }, widened);

            final Number[][] numberInput = new Integer[][] { {}, { 1, 2 } };
            assertArrayEquals(new Number[][] { {}, { 2L, 3L } }, ff.map(numberInput, n -> n.longValue() + 1L, Number.class));
        }

        @Test
        void inferredCubeMapPreservesRuntimeTypeAndRaggedStructureAndRejectsNullInput() {
            assertThrows(IllegalArgumentException.class, () -> fff.map((Integer[][][]) null, n -> n * 2));

            final Number[][][] emptyCube = new Integer[0][][];
            final Number[][][] mappedEmpty = fff.map(emptyCube, n -> n);
            assertEquals(Integer[][][].class, mappedEmpty.getClass());
            assertEquals(0, mappedEmpty.length);

            final Number[][][] jagged = new Integer[][][] { { { 1, 2 }, null, {} }, null, {}, { { 3 } } };
            final Number[][][] mappedJagged = fff.map(jagged, n -> n.intValue() * 3);
            assertEquals(Integer[][][].class, mappedJagged.getClass());
            assertArrayEquals(new Integer[][][] { { { 3, 6 }, {}, {} }, {}, {}, { { 9 } } }, mappedJagged);

            final String[][][] strCube = { null, {}, { null, {}, { "hi" } } };
            assertArrayEquals(new String[][][] { {}, {}, { {}, {}, { "HI" } } }, fff.map(strCube, String::toUpperCase));
        }

        @Test
        void explicitTargetCubeMapHandlesNullEmptyRaggedAndNullElements() {
            final Integer[][][] fromNull = fff.map((String[][][]) null, Integer::parseInt, Integer.class);
            assertEquals(Integer[][][].class, fromNull.getClass());
            assertEquals(0, fromNull.length);

            final Integer[][][] fromEmpty = fff.map(new String[0][][], Integer::parseInt, Integer.class);
            assertEquals(Integer[][][].class, fromEmpty.getClass());
            assertEquals(0, fromEmpty.length);

            final Integer[][][] mixed = { { { 1, null }, null }, null, {}, { { null, 2 } } };
            final String[][][] mapped = fff.map(mixed, n -> n == null ? "NULL" : n.toString(), String.class);
            assertEquals(String[][][].class, mapped.getClass());
            assertArrayEquals(new String[][][] { { { "1", "NULL" }, {} }, {}, {}, { { "NULL", "2" } } }, mapped);

            final Number[][][] backedByIntegers = new Integer[][][] { { { 1, 2 } } };
            final Number[][][] widened = fff.map(backedByIntegers, n -> n.longValue() + 1L, Number.class);
            assertEquals(Number[][][].class, widened.getClass());
            assertArrayEquals(new Number[][][] { { { 2L, 3L } } }, widened);
        }

        @Test
        void inferredObjectMapAcceptsPecsFunctionAndUnaryOperatorCompatibilityOverload() throws NoSuchMethodException {
            // Verify both JVM method descriptors exist for binary compatibility with 3.9.4 clients and PECS callers.
            assertEquals(Object[][].class, ff.class.getMethod("map", Object[][].class, Throwables.UnaryOperator.class).getReturnType());
            assertEquals(Object[][].class, ff.class.getMethod("map", Object[][].class, Throwables.Function.class).getReturnType());
            assertEquals(Object[][][].class, fff.class.getMethod("map", Object[][][].class, Throwables.UnaryOperator.class).getReturnType());
            assertEquals(Object[][][].class, fff.class.getMethod("map", Object[][][].class, Throwables.Function.class).getReturnType());

            final Throwables.Function<Number, Integer, RuntimeException> toInt = n -> n.intValue() * 2;
            final Number[][] grid = { { 1, 2.5 }, null, {} };
            final Number[][] mappedGrid = ff.map(grid, toInt);
            assertEquals(Number[][].class, mappedGrid.getClass());
            assertArrayEquals(new Number[][] { { 2, 4 }, {}, {} }, mappedGrid);

            final Number[][][] cube = { { { 3L, 4.9 }, null }, null, {} };
            final Number[][][] mappedCube = fff.map(cube, toInt);
            assertEquals(Number[][][].class, mappedCube.getClass());
            assertArrayEquals(new Number[][][] { { { 6, 8 }, {} }, {}, {} }, mappedCube);

            // Explicit UnaryOperator compatibility delegate behaves identically.
            final Throwables.UnaryOperator<Integer, RuntimeException> inc = n -> n + 1;
            assertArrayEquals(new Integer[][] { { 2, 3 } }, ff.map(new Integer[][] { { 1, 2 } }, inc));
            assertArrayEquals(new Integer[][][] { { { 4 } } }, fff.map(new Integer[][][] { { { 3 } } }, inc));
        }

        @Test
        void objectMappingAllocatesFreshRowsButRetainsReturnedElementReferences() {
            final StringBuilder value = new StringBuilder("original");
            final StringBuilder[] row = { value };
            final StringBuilder[][] grid = { row, row };
            final StringBuilder[][] inferred = ff.map(grid, element -> element.append('!'));

            assertNotSame(grid, inferred);
            assertNotSame(row, inferred[0]);
            assertNotSame(inferred[0], inferred[1]);
            assertSame(value, inferred[0][0]);
            assertSame(value, inferred[1][0]);
            assertEquals("original!!", grid[0][0].toString());

            final StringBuilder[][][] cube = { grid };
            final StringBuilder[][][] explicit = fff.map(cube, element -> element, StringBuilder.class);

            assertNotSame(cube, explicit);
            assertNotSame(grid, explicit[0]);
            assertNotSame(row, explicit[0][0]);
            assertNotSame(explicit[0][0], explicit[0][1]);
            assertSame(value, explicit[0][0][0]);
            assertSame(value, explicit[0][1][0]);
        }
    }

    @Nested
    class ObjectMapToPrimitiveTests {

        @ParameterizedTest(name = "{0}")
        @MethodSource("emptyObjectToPrimitiveCases")
        void nullAndEmptyOuterArraysReturnEmptyWithoutCallingMapper(EmptyMappingCase testCase) {
            final AtomicInteger calls = new AtomicInteger();

            final Object fromNull = testCase.onNull().apply(calls);
            assertNotNull(fromNull);
            assertEquals(testCase.expectedType(), fromNull.getClass());
            assertEquals(0, Array.getLength(fromNull));

            final Object fromEmpty = testCase.onEmpty().apply(calls);
            assertNotNull(fromEmpty);
            assertEquals(testCase.expectedType(), fromEmpty.getClass());
            assertEquals(0, Array.getLength(fromEmpty));

            assertEquals(0, calls.get());
        }

        private static Stream<EmptyMappingCase> emptyObjectToPrimitiveCases() {
            return Stream.of(//
                    new EmptyMappingCase("f.mapToBoolean", boolean[].class, c -> f.mapToBoolean((String[]) null, s -> c.incrementAndGet() > 0),
                            c -> f.mapToBoolean(new String[0], s -> c.incrementAndGet() > 0)),
                    new EmptyMappingCase("ff.mapToBoolean", boolean[][].class, c -> ff.mapToBoolean((String[][]) null, s -> c.incrementAndGet() > 0),
                            c -> ff.mapToBoolean(new String[0][], s -> c.incrementAndGet() > 0)),
                    new EmptyMappingCase("fff.mapToBoolean", boolean[][][].class, c -> fff.mapToBoolean((String[][][]) null, s -> c.incrementAndGet() > 0),
                            c -> fff.mapToBoolean(new String[0][][], s -> c.incrementAndGet() > 0)),
                    new EmptyMappingCase("f.mapToChar", char[].class, c -> f.mapToChar((String[]) null, s -> (char) c.incrementAndGet()),
                            c -> f.mapToChar(new String[0], s -> (char) c.incrementAndGet())),
                    new EmptyMappingCase("ff.mapToChar", char[][].class, c -> ff.mapToChar((String[][]) null, s -> (char) c.incrementAndGet()),
                            c -> ff.mapToChar(new String[0][], s -> (char) c.incrementAndGet())),
                    new EmptyMappingCase("fff.mapToChar", char[][][].class, c -> fff.mapToChar((String[][][]) null, s -> (char) c.incrementAndGet()),
                            c -> fff.mapToChar(new String[0][][], s -> (char) c.incrementAndGet())),
                    new EmptyMappingCase("f.mapToByte", byte[].class, c -> f.mapToByte((String[]) null, s -> (byte) c.incrementAndGet()),
                            c -> f.mapToByte(new String[0], s -> (byte) c.incrementAndGet())),
                    new EmptyMappingCase("ff.mapToByte", byte[][].class, c -> ff.mapToByte((String[][]) null, s -> (byte) c.incrementAndGet()),
                            c -> ff.mapToByte(new String[0][], s -> (byte) c.incrementAndGet())),
                    new EmptyMappingCase("fff.mapToByte", byte[][][].class, c -> fff.mapToByte((String[][][]) null, s -> (byte) c.incrementAndGet()),
                            c -> fff.mapToByte(new String[0][][], s -> (byte) c.incrementAndGet())),
                    new EmptyMappingCase("f.mapToShort", short[].class, c -> f.mapToShort((String[]) null, s -> (short) c.incrementAndGet()),
                            c -> f.mapToShort(new String[0], s -> (short) c.incrementAndGet())),
                    new EmptyMappingCase("ff.mapToShort", short[][].class, c -> ff.mapToShort((String[][]) null, s -> (short) c.incrementAndGet()),
                            c -> ff.mapToShort(new String[0][], s -> (short) c.incrementAndGet())),
                    new EmptyMappingCase("fff.mapToShort", short[][][].class, c -> fff.mapToShort((String[][][]) null, s -> (short) c.incrementAndGet()),
                            c -> fff.mapToShort(new String[0][][], s -> (short) c.incrementAndGet())),
                    new EmptyMappingCase("f.mapToInt", int[].class, c -> f.mapToInt((String[]) null, s -> c.incrementAndGet()),
                            c -> f.mapToInt(new String[0], s -> c.incrementAndGet())),
                    new EmptyMappingCase("ff.mapToInt", int[][].class, c -> ff.mapToInt((String[][]) null, s -> c.incrementAndGet()),
                            c -> ff.mapToInt(new String[0][], s -> c.incrementAndGet())),
                    new EmptyMappingCase("fff.mapToInt", int[][][].class, c -> fff.mapToInt((String[][][]) null, s -> c.incrementAndGet()),
                            c -> fff.mapToInt(new String[0][][], s -> c.incrementAndGet())),
                    new EmptyMappingCase("f.mapToLong", long[].class, c -> f.mapToLong((String[]) null, s -> c.incrementAndGet()),
                            c -> f.mapToLong(new String[0], s -> c.incrementAndGet())),
                    new EmptyMappingCase("ff.mapToLong", long[][].class, c -> ff.mapToLong((String[][]) null, s -> c.incrementAndGet()),
                            c -> ff.mapToLong(new String[0][], s -> c.incrementAndGet())),
                    new EmptyMappingCase("fff.mapToLong", long[][][].class, c -> fff.mapToLong((String[][][]) null, s -> c.incrementAndGet()),
                            c -> fff.mapToLong(new String[0][][], s -> c.incrementAndGet())),
                    new EmptyMappingCase("f.mapToFloat", float[].class, c -> f.mapToFloat((String[]) null, s -> c.incrementAndGet()),
                            c -> f.mapToFloat(new String[0], s -> c.incrementAndGet())),
                    new EmptyMappingCase("ff.mapToFloat", float[][].class, c -> ff.mapToFloat((String[][]) null, s -> c.incrementAndGet()),
                            c -> ff.mapToFloat(new String[0][], s -> c.incrementAndGet())),
                    new EmptyMappingCase("fff.mapToFloat", float[][][].class, c -> fff.mapToFloat((String[][][]) null, s -> c.incrementAndGet()),
                            c -> fff.mapToFloat(new String[0][][], s -> c.incrementAndGet())),
                    new EmptyMappingCase("f.mapToDouble", double[].class, c -> f.mapToDouble((String[]) null, s -> c.incrementAndGet()),
                            c -> f.mapToDouble(new String[0], s -> c.incrementAndGet())),
                    new EmptyMappingCase("ff.mapToDouble", double[][].class, c -> ff.mapToDouble((String[][]) null, s -> c.incrementAndGet()),
                            c -> ff.mapToDouble(new String[0][], s -> c.incrementAndGet())),
                    new EmptyMappingCase("fff.mapToDouble", double[][][].class, c -> fff.mapToDouble((String[][][]) null, s -> c.incrementAndGet()),
                            c -> fff.mapToDouble(new String[0][][], s -> c.incrementAndGet())));
        }

        @ParameterizedTest(name = "string lengths -> {0} across 1D/2D/3D")
        @MethodSource("stringLengthTargets")
        void mapsStringLengthsAcrossDimensionsForNumericTargets(String targetName, Object expected1D, Object actual1D, Object expected2D, Object actual2D,
                Object expected3D, Object actual3D) {
            assertArrayEquals(new Object[] { expected1D }, new Object[] { actual1D });
            assertArrayEquals((Object[]) expected2D, (Object[]) actual2D);
            assertArrayEquals((Object[]) expected3D, (Object[]) actual3D);
        }

        private static Stream<Arguments> stringLengthTargets() {
            final String[] v = { "a", "ab", "abc" };
            final String[][] g = { { "a", "ab" }, { "abc" } };
            final String[][][] c = { { { "a", "ab" } }, { { "abc" } } };

            return Stream.of(//
                    Arguments.of("byte", new byte[] { 1, 2, 3 }, f.mapToByte(v, s -> (byte) s.length()), new byte[][] { { 1, 2 }, { 3 } },
                            ff.mapToByte(g, s -> (byte) s.length()), new byte[][][] { { { 1, 2 } }, { { 3 } } }, fff.mapToByte(c, s -> (byte) s.length())),
                    Arguments.of("short", new short[] { 1, 2, 3 }, f.mapToShort(v, s -> (short) s.length()), new short[][] { { 1, 2 }, { 3 } },
                            ff.mapToShort(g, s -> (short) s.length()), new short[][][] { { { 1, 2 } }, { { 3 } } }, fff.mapToShort(c, s -> (short) s.length())),
                    Arguments.of("int", new int[] { 1, 2, 3 }, f.mapToInt(v, String::length), new int[][] { { 1, 2 }, { 3 } }, ff.mapToInt(g, String::length),
                            new int[][][] { { { 1, 2 } }, { { 3 } } }, fff.mapToInt(c, String::length)),
                    Arguments.of("long", new long[] { 1L, 2L, 3L }, f.mapToLong(v, s -> (long) s.length()), new long[][] { { 1L, 2L }, { 3L } },
                            ff.mapToLong(g, s -> (long) s.length()), new long[][][] { { { 1L, 2L } }, { { 3L } } }, fff.mapToLong(c, s -> (long) s.length())),
                    Arguments.of("float", new float[] { 1f, 2f, 3f }, f.mapToFloat(v, s -> (float) s.length()), new float[][] { { 1f, 2f }, { 3f } },
                            ff.mapToFloat(g, s -> (float) s.length()), new float[][][] { { { 1f, 2f } }, { { 3f } } },
                            fff.mapToFloat(c, s -> (float) s.length())),
                    Arguments.of("double", new double[] { 1.0, 2.0, 3.0 }, f.mapToDouble(v, s -> (double) s.length()), new double[][] { { 1.0, 2.0 }, { 3.0 } },
                            ff.mapToDouble(g, s -> (double) s.length()), new double[][][] { { { 1.0, 2.0 } }, { { 3.0 } } },
                            fff.mapToDouble(c, s -> (double) s.length())));
        }

        @Test
        void mapToBooleanEvaluatesPredicatesAcrossDimensions() {
            assertArrayEquals(new boolean[] { true, false, true, false }, f.mapToBoolean(new String[] { "hello", "hi", "world", "go" }, s -> s.length() > 3));
            assertArrayEquals(new boolean[][] { { false, true }, {}, { true, false } },
                    ff.mapToBoolean(new Integer[][] { { 1, 2 }, null, { 4, 5 } }, x -> x % 2 == 0));
            assertArrayEquals(new boolean[][][] { { { false, true, false } }, {}, { { true, false, true } } },
                    fff.mapToBoolean(new Integer[][][] { { { 1, 2, 3 } }, null, { { 4, 5, 6 } } }, n -> n % 2 == 0));
        }

        @Test
        void mapToCharExtractsCharactersAndCodeUnitsAcrossDimensions() {
            assertArrayEquals(new char[] { 'a', 'b', 'c' }, f.mapToChar(new String[] { "apple", "banana", "cherry" }, s -> s.charAt(0)));
            assertArrayEquals(new char[] { '\0', 'A', Character.MAX_VALUE }, f.mapToChar(new Integer[] { 0, 65, 65535 }, i -> (char) i.intValue()));
            assertArrayEquals(new char[][] { { 'b', 'e' }, {}, { 'h' } }, ff.mapToChar(new String[][] { { "abc", "def" }, null, { "ghi" } }, s -> s.charAt(1)));
            assertArrayEquals(new char[][][] { { { 'A', 'B' } }, {}, { { 'C' } } },
                    fff.mapToChar(new Integer[][][] { { { 65, 66 } }, null, { { 67 } } }, n -> (char) n.intValue()));
        }

        @Test
        void mapToByteParsesAndNarrowsWithBoundaryAndOverflowWrappingAcrossDimensions() {
            assertArrayEquals(new byte[] { 127, -128, 0 }, f.mapToByte(new Integer[] { 127, -128, 0 }, Integer::byteValue));
            assertArrayEquals(new byte[] { -128, 0, 127 }, f.mapToByte(new Integer[] { 128, 256, -129 }, Integer::byteValue));
            assertArrayEquals(new byte[] { 1, 2, 3 }, f.mapToByte(new String[] { "1", "2", "3" }, Byte::parseByte));
            assertArrayEquals(new byte[][] { { 10, 20 }, {}, { 30 } }, ff.mapToByte(new Integer[][] { { 10, 20 }, null, { 30 } }, Integer::byteValue));
            assertArrayEquals(new byte[][][] { { { 10, 20 } }, {}, { { 30 } } },
                    fff.mapToByte(new Integer[][][] { { { 10, 20 } }, null, { { 30 } } }, Integer::byteValue));
        }

        @Test
        void mapToShortParsesAndNarrowsWithBoundaryAndOverflowWrappingAcrossDimensions() {
            assertArrayEquals(new short[] { 32767, -32768, 0 }, f.mapToShort(new Integer[] { 32767, -32768, 0 }, Integer::shortValue));
            assertArrayEquals(new short[] { -32768, 32767 }, f.mapToShort(new Integer[] { 32768, -32769 }, Integer::shortValue));
            assertArrayEquals(new short[] { 1000, 2000, 3000 }, f.mapToShort(new String[] { "1000", "2000", "3000" }, Short::parseShort));
            assertArrayEquals(new short[][] { { 100, 200 }, {}, { 300 } },
                    ff.mapToShort(new String[][] { { "100", "200" }, null, { "300" } }, Short::parseShort));
            assertArrayEquals(new short[][][] { { { 1000, 2000 } }, {}, { { 3000 } } },
                    fff.mapToShort(new Integer[][][] { { { 1000, 2000 } }, null, { { 3000 } } }, Integer::shortValue));
        }

        @Test
        void mapToIntParsesAndExtractsIntegersAcrossDimensions() {
            assertArrayEquals(new int[] { 1, 10, 100 }, f.mapToInt(new String[] { "1", "10", "100" }, Integer::parseInt));
            assertArrayEquals(new int[][] { { 1, 2 }, {}, { 3, 4 } }, ff.mapToInt(new String[][] { { "1", "2" }, null, { "3", "4" } }, Integer::parseInt));
            assertArrayEquals(new int[][][] { { { 1, 2 } }, {}, { { 3, 4 } } },
                    fff.mapToInt(new Double[][][] { { { 1.5, 2.7 } }, null, { { 3.1, 4.9 } } }, Double::intValue));
        }

        @Test
        void mapToLongParsesAndWidensLongsAcrossDimensions() {
            assertArrayEquals(new long[] { 100L, 200L, 300L }, f.mapToLong(new String[] { "100", "200", "300" }, Long::parseLong));
            assertArrayEquals(new long[][] { { 100L, 200L }, {}, { 300L } },
                    ff.mapToLong(new String[][] { { "100", "200" }, null, { "300" } }, Long::parseLong));
            assertArrayEquals(new long[][][] { { { 1_000_000L } }, {}, { { 2_000_000L } } },
                    fff.mapToLong(new String[][][] { { { "1000000" } }, null, { { "2000000" } } }, Long::parseLong));
        }

        @Test
        void mapToFloatParsesAndConvertsFloatsAcrossDimensions() {
            assertArrayEquals(new float[] { 1.5f, 2.5f, 3.5f }, f.mapToFloat(new String[] { "1.5", "2.5", "3.5" }, Float::parseFloat));
            assertArrayEquals(new float[][] { { 1.1f, 2.2f }, {}, { 3.3f } },
                    ff.mapToFloat(new String[][] { { "1.1", "2.2" }, null, { "3.3" } }, Float::parseFloat));
            assertArrayEquals(new float[][][] { { { 1.5f, 2.7f } }, {}, { { 3.14f, 4.2f } } },
                    fff.mapToFloat(new String[][][] { { { "1.5", "2.7" } }, null, { { "3.14", "4.2" } } }, Float::parseFloat));
        }

        @Test
        void mapToDoubleParsesDecimalsAndScientificNotationAcrossDimensions() {
            assertArrayEquals(new double[] { 1.1, 2.2, 3.3 }, f.mapToDouble(new String[] { "1.1", "2.2", "3.3" }, Double::parseDouble));
            assertArrayEquals(new double[][] { { 1.1, 2.2 }, {}, { 3.3 } },
                    ff.mapToDouble(new String[][] { { "1.1", "2.2" }, null, { "3.3" } }, Double::parseDouble));
            assertArrayEquals(new double[][][] { { { 1.23e10, 4.56e-5 } }, {}, { { 7.89e15 } } },
                    fff.mapToDouble(new String[][][] { { { "1.23e10", "4.56e-5" } }, null, { { "7.89e15" } } }, Double::parseDouble));
        }
    }

    @Nested
    class MappingContractTests {

        @Test
        void objectToPrimitiveMappersNormalizeNullAndEmptySubArraysAcrossAllTargets() {
            final Integer[][] a2 = { { 1, 2 }, null, {} };
            final List<Object> results2 = List.of(ff.mapToBoolean(a2, x -> x > 1), ff.mapToChar(a2, x -> (char) x.intValue()),
                    ff.mapToByte(a2, Integer::byteValue), ff.mapToShort(a2, Integer::shortValue), ff.mapToInt(a2, Integer::intValue),
                    ff.mapToLong(a2, Integer::longValue), ff.mapToFloat(a2, Integer::floatValue), ff.mapToDouble(a2, Integer::doubleValue));

            for (final Object result : results2) {
                final Object[] rows = (Object[]) result;
                assertEquals(3, rows.length);
                assertEquals(2, Array.getLength(rows[0]));
                assertNotNull(rows[1]);
                assertEquals(0, Array.getLength(rows[1]));
                assertEquals(0, Array.getLength(rows[2]));
            }

            final Integer[][][] a3 = { { { 1 }, null }, null, { {} } };
            final List<Object> results3 = List.of(fff.mapToBoolean(a3, x -> x > 1), fff.mapToChar(a3, x -> (char) x.intValue()),
                    fff.mapToByte(a3, Integer::byteValue), fff.mapToShort(a3, Integer::shortValue), fff.mapToInt(a3, Integer::intValue),
                    fff.mapToLong(a3, Integer::longValue), fff.mapToFloat(a3, Integer::floatValue), fff.mapToDouble(a3, Integer::doubleValue));

            for (final Object result : results3) {
                final Object[] slices = (Object[]) result;
                assertEquals(3, slices.length);
                final Object[] first = (Object[]) slices[0];
                assertEquals(2, first.length);
                assertEquals(1, Array.getLength(first[0]));
                assertNotNull(first[1]);
                assertEquals(0, Array.getLength(first[1]));
                assertNotNull(slices[1]);
                assertEquals(0, Array.getLength(slices[1]));
                assertEquals(1, Array.getLength(slices[2]));
                assertEquals(0, Array.getLength(((Object[]) slices[2])[0]));
            }
        }

        @Test
        void objectMappersAreInvokedForNullElements() {
            final String[] a1 = { "abc", null };
            final String[][] a2 = { a1 };
            final String[][][] a3 = { a2 };

            final String[] mapped = { "abc", "none" };
            assertArrayEquals(mapped, f.map(a1, s -> s == null ? "none" : s, String.class));
            assertArrayEquals(new String[][] { mapped }, ff.map(a2, s -> s == null ? "none" : s));
            assertArrayEquals(new String[][] { mapped }, ff.map(a2, s -> s == null ? "none" : s, String.class));
            assertArrayEquals(new String[][][] { { mapped } }, fff.map(a3, s -> s == null ? "none" : s));
            assertArrayEquals(new String[][][] { { mapped } }, fff.map(a3, s -> s == null ? "none" : s, String.class));

            final boolean[] booleans = { false, true };
            assertArrayEquals(booleans, f.mapToBoolean(a1, s -> s == null));
            assertArrayEquals(new boolean[][] { booleans }, ff.mapToBoolean(a2, s -> s == null));
            assertArrayEquals(new boolean[][][] { { booleans } }, fff.mapToBoolean(a3, s -> s == null));

            final char[] chars = { 'a', '?' };
            assertArrayEquals(chars, f.mapToChar(a1, s -> s == null ? '?' : s.charAt(0)));
            assertArrayEquals(new char[][] { chars }, ff.mapToChar(a2, s -> s == null ? '?' : s.charAt(0)));
            assertArrayEquals(new char[][][] { { chars } }, fff.mapToChar(a3, s -> s == null ? '?' : s.charAt(0)));

            final byte[] bytes = { 3, -1 };
            assertArrayEquals(bytes, f.mapToByte(a1, s -> (byte) (s == null ? -1 : s.length())));
            assertArrayEquals(new byte[][] { bytes }, ff.mapToByte(a2, s -> (byte) (s == null ? -1 : s.length())));
            assertArrayEquals(new byte[][][] { { bytes } }, fff.mapToByte(a3, s -> (byte) (s == null ? -1 : s.length())));

            final short[] shorts = { 3, -1 };
            assertArrayEquals(shorts, f.mapToShort(a1, s -> (short) (s == null ? -1 : s.length())));
            assertArrayEquals(new short[][] { shorts }, ff.mapToShort(a2, s -> (short) (s == null ? -1 : s.length())));
            assertArrayEquals(new short[][][] { { shorts } }, fff.mapToShort(a3, s -> (short) (s == null ? -1 : s.length())));

            final int[] ints = { 3, -1 };
            assertArrayEquals(ints, f.mapToInt(a1, s -> s == null ? -1 : s.length()));
            assertArrayEquals(new int[][] { ints }, ff.mapToInt(a2, s -> s == null ? -1 : s.length()));
            assertArrayEquals(new int[][][] { { ints } }, fff.mapToInt(a3, s -> s == null ? -1 : s.length()));

            final long[] longs = { 3, -1 };
            assertArrayEquals(longs, f.mapToLong(a1, s -> s == null ? -1 : s.length()));
            assertArrayEquals(new long[][] { longs }, ff.mapToLong(a2, s -> s == null ? -1 : s.length()));
            assertArrayEquals(new long[][][] { { longs } }, fff.mapToLong(a3, s -> s == null ? -1 : s.length()));

            final float[] floats = { 3, -1 };
            assertArrayEquals(floats, f.mapToFloat(a1, s -> s == null ? -1 : s.length()));
            assertArrayEquals(new float[][] { floats }, ff.mapToFloat(a2, s -> s == null ? -1 : s.length()));
            assertArrayEquals(new float[][][] { { floats } }, fff.mapToFloat(a3, s -> s == null ? -1 : s.length()));

            final double[] doubles = { 3, -1 };
            assertArrayEquals(doubles, f.mapToDouble(a1, s -> s == null ? -1 : s.length()));
            assertArrayEquals(new double[][] { doubles }, ff.mapToDouble(a2, s -> s == null ? -1 : s.length()));
            assertArrayEquals(new double[][][] { { doubles } }, fff.mapToDouble(a3, s -> s == null ? -1 : s.length()));

            // Null elements are not skipped, so a mapper that dereferences its argument fails.
            assertThrows(NullPointerException.class, () -> f.mapToInt(a1, String::length));
            assertThrows(NullPointerException.class, () -> ff.mapToInt(a2, String::length));
            assertThrows(NullPointerException.class, () -> fff.mapToInt(a3, String::length));
        }

        @Test
        void callbackExceptionsPropagateAfterLeadingNullAndEmptySubArrays() {
            final IllegalStateException failure = new IllegalStateException("from callback");

            assertSame(failure, assertThrows(IllegalStateException.class, () -> ff.map(new Integer[][] { null, {}, { 1 } }, n -> {
                throw failure;
            })));
            assertSame(failure, assertThrows(IllegalStateException.class, () -> fff.map(new Integer[][][] { null, {}, { null, {}, { 1 } } }, n -> {
                throw failure;
            })));
            assertSame(failure, assertThrows(IllegalStateException.class, () -> ff.mapToInt(new Integer[][] { null, {}, { 1 } }, n -> {
                throw failure;
            })));
            assertSame(failure, assertThrows(IllegalStateException.class, () -> Arrays.mapToLong(new int[][] { null, {}, { 1 } }, n -> {
                throw failure;
            })));
        }

        @Test
        void crossTypePipelinePreservesValuesAcrossPrimitiveAndObjectStages() {
            final int[] original = { 1, 2, 3, 4, 5 };

            // Chain: int[] -> long[] -> double[] -> String[]
            final long[] squared = Arrays.mapToLong(original, i -> (long) i * i);
            final double[] halved = Arrays.mapToDouble(squared, l -> l / 2.0);
            final String[] formatted = Arrays.mapToObj(halved, d -> String.format(Locale.ROOT, "%.1f", d), String.class);

            assertArrayEquals(new String[] { "0.5", "2.0", "4.5", "8.0", "12.5" }, formatted);
        }
    }
}
