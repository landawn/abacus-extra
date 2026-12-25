/*
 * Copyright (C) 2026 HaiYang Li
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.landawn.abacus.util;

import static com.landawn.abacus.util.ArrayTestSupport.arrayMethod;
import static com.landawn.abacus.util.ArrayTestSupport.invokeArrayMethod;
import static com.landawn.abacus.util.ArrayTestSupport.nestedArray;
import static com.landawn.abacus.util.ArrayTestSupport.newArray;
import static com.landawn.abacus.util.ArrayTestSupport.primitiveArray;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.reflect.Method;
import java.util.stream.Stream;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import com.landawn.abacus.util.ArrayTestSupport.Value;
import com.landawn.abacus.util.Arrays.ff;
import com.landawn.abacus.util.Arrays.fff;

class ArraysStructureTest {

    @Nested
    class TotalElementCountTests {

        @ParameterizedTest(name = "{0}: null and ragged element counts")
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#primitiveTypes")
        void totalElementCount_nullAndRaggedArrays_countOnlyPresentValues(Class<?> elementType) throws Throwable {
            java.lang.reflect.Method gridCount = arrayMethod("totalElementCount", elementType, 2, 1);
            java.lang.reflect.Method cubeCount = arrayMethod("totalElementCount", elementType, 3, 1);
            assertEquals(0L, invokeArrayMethod(gridCount, (Object) null));
            assertEquals(0L, invokeArrayMethod(cubeCount, (Object) null));
            Object rows = nestedArray(elementType, 2, null, primitiveArray(elementType), primitiveArray(elementType, 1), primitiveArray(elementType, 2, 3, 4));
            Object cube = nestedArray(elementType, 3, null, nestedArray(elementType, 2), rows);
            assertEquals(4L, invokeArrayMethod(gridCount, rows));
            assertEquals(4L, invokeArrayMethod(cubeCount, cube));

            Object repeated = nestedArray(elementType, 3, rows, null, nestedArray(elementType, 2), rows, rows);
            assertEquals(12L, invokeArrayMethod(cubeCount, repeated));
        }

        @ParameterizedTest(name = "boolean[][] {0} gives {1}")
        @MethodSource("booleanGrids")
        void countsPresentElementsInBooleanGrids(boolean[][] input, int expected) {
            assertEquals(expected, Arrays.totalElementCount(input));
        }

        private static Stream<Arguments> booleanGrids() {
            return Stream.of(//
                    Arguments.of(new boolean[][] { { true, false, true }, null, { false, true, false } }, 6),
                    Arguments.of(new boolean[][] { { true, false }, { true, false, true } }, 5), Arguments.of(null, 0),
                    Arguments.of(new boolean[][] { { true, false }, { true }, { false, true, false } }, 6),
                    Arguments.of(new boolean[][] { { true }, null, { false, false } }, 3),
                    Arguments.of(new boolean[][] { { true, false }, { true }, { true, false, true } }, 6),
                    Arguments.of(new boolean[][] { null, { true, false, true }, null, {} }, 3), Arguments.of(new boolean[][] {}, 0));
        }

        @ParameterizedTest(name = "boolean[][][] {0} gives {1}")
        @MethodSource("booleanCubes")
        void countsPresentElementsInBooleanCubes(boolean[][][] input, int expected) {
            assertEquals(expected, Arrays.totalElementCount(input));
        }

        private static Stream<Arguments> booleanCubes() {
            return Stream.of(//
                    Arguments.of(new boolean[][][] { { { true, false }, { true } }, { { false, true, false } } }, 6),
                    Arguments.of(new boolean[][][] { { { true, false }, { true } }, { { false } } }, 4),
                    Arguments.of(new boolean[][][] { { { true, false }, { true } } }, 3), Arguments.of(null, 0));
        }

        @ParameterizedTest(name = "char[][] {0} gives {1}")
        @MethodSource("charGrids")
        void countsPresentElementsInCharGrids(char[][] input, int expected) {
            assertEquals(expected, Arrays.totalElementCount(input));
        }

        private static Stream<Arguments> charGrids() {
            return Stream.of(//
                    Arguments.of(new char[][] { { 'a', 'b' }, { 'c' }, { 'd', 'e', 'f' } }, 6),
                    Arguments.of(new char[][] { { 'a', 'b' }, { 'c', 'd', 'e' } }, 5));
        }

        @Test
        void totalCountOfElements_char3D_addsRaggedRowLengths() {
            char[][][] a = { { { 'a', 'b' }, { 'c' } }, { { 'd' } } };
            long result = Arrays.totalElementCount(a);
            assertEquals(4, result);
        }

        @Test
        void interleavedPlanesCountEachOccurrenceAndObserveChangesBetweenCalls() {
            // The two planes share a row but have different lengths, and the total does not fit in an int.
            final int side = 1 << 11;
            final byte[][] first = new byte[side][];
            final byte[][] second = new byte[side + 1][];
            final byte[] row = new byte[side];
            java.util.Arrays.fill(first, row);
            second[side] = row;
            final byte[][][] cube = new byte[side][][];
            java.util.Arrays.setAll(cube, i -> (i & 1) == 0 ? first : second);

            final long pairs = side / 2;
            assertEquals(pairs * (side + 1) * side, Arrays.totalElementCount(cube));
            second[side] = null;
            assertEquals(pairs * side * side, Arrays.totalElementCount(cube));
        }

        @ParameterizedTest(name = "byte[][] {0} gives {1}")
        @MethodSource("byteGrids")
        void countsPresentElementsInByteGrids(byte[][] input, int expected) {
            assertEquals(expected, Arrays.totalElementCount(input));
        }

        private static Stream<Arguments> byteGrids() {
            return Stream.of(//
                    Arguments.of(new byte[][] { { 1, 2, 3 }, null, { 4, 5 } }, 5), Arguments.of(new byte[][] { { 1, 2 }, { 3 }, { 4, 5, 6 } }, 6));
        }

        @Test
        void manyDistinctPlanesKeepLongCountsWhenRepeated() {
            // The last plane's rows share storage but contribute 2^31 elements
            // per visit, more than a flat array can hold.
            final int distinct = 80;
            final byte[][][] cube = new byte[2 * distinct][][];
            long smallCount = 0;
            for (int i = 0; i < distinct - 1; i++) {
                final byte[][] plane = new byte[4096][];
                plane[i] = new byte[i + 1];
                cube[i] = plane;
                smallCount += i + 1;
            }

            final byte[][] large = new byte[1 << 15][];
            java.util.Arrays.fill(large, new byte[1 << 16]);
            cube[distinct - 1] = large;
            System.arraycopy(cube, 0, cube, distinct, distinct);
            assertEquals(2 * (smallCount + (1L << 31)), Arrays.totalElementCount(cube));
        }

        @ParameterizedTest(name = "byte[][][] {0} gives {1}")
        @MethodSource("byteCubes")
        void countsPresentElementsInByteCubes(byte[][][] input, int expected) {
            assertEquals(expected, Arrays.totalElementCount(input));
        }

        private static Stream<Arguments> byteCubes() {
            return Stream.of(//
                    Arguments.of(new byte[][][] { { { 1, 2 }, { 3 } }, { { 4, 5, 6 } } }, 6),
                    Arguments.of(new byte[][][] { { { 1, 2 }, { 3 } }, { { 4 } } }, 4));
        }

        @Test
        void totalCountOfElements_short2D_addsRaggedRowLengths() {
            short[][] a = { { 1, 2 }, { 3 }, { 4, 5, 6 } };
            long result = Arrays.totalElementCount(a);
            assertEquals(6, result);
        }

        @Test
        void totalCountOfElements_short3D_addsRaggedRowLengths() {
            short[][][] a = { { { 1, 2 }, { 3 } }, { { 4 } } };
            long result = Arrays.totalElementCount(a);
            assertEquals(4, result);
        }

        @ParameterizedTest(name = "int[][] {0} gives {1}")
        @MethodSource("intGrids")
        void countsPresentElementsInIntGrids(int[][] input, int expected) {
            assertEquals(expected, Arrays.totalElementCount(input));
        }

        private static Stream<Arguments> intGrids() {
            return Stream.of(//
                    Arguments.of(new int[][] { { 1, 2 }, { 3, 4, 5 }, null, {} }, 5), Arguments.of(new int[][] { { 1, 2, 3 }, { 4, 5 } }, 5),
                    Arguments.of(new int[][] { { 1, 2 }, { 3 }, { 4, 5, 6 } }, 6), Arguments.of(new int[][] { null, { 1, 2 }, null }, 2));
        }

        @Test
        void totalElementCountMultipliesAllDimensionsOfAFullCube() {
            // 2x3x4 cube => 24 total elements
            int[][][] cube = new int[2][3][4];
            long totalElements = Arrays.totalElementCount(cube);
            assertEquals(24, totalElements);
        }

        @ParameterizedTest(name = "{0}: total above Long.MAX_VALUE")
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#printableTypes")
        void totalElementCountRejectsLongOverflowAcrossRepeatedPlanes(final Class<?> type) throws Throwable {
            // Sharing one row and one plane gives 2^21 planes of 2^42 elements in a few arrays.
            final int size = 1 << 21;
            final Object row = newArray(type, size);
            final Object[] plane = (Object[]) newArray(row.getClass(), size);
            java.util.Arrays.fill(plane, row);
            final Object[] cube = (Object[]) newArray(plane.getClass(), size);
            java.util.Arrays.fill(cube, 1, size, plane);
            final Method count = type == Object.class ? fff.class.getMethod("totalElementCount", Object[][][].class)
                    : arrayMethod("totalElementCount", type, 3, 1);

            // The largest total below the limit is 2^63 - 2^42. Filling the empty slot reaches 2^63.
            assertEquals(Long.MAX_VALUE - (1L << 42) + 1, invokeArrayMethod(count, (Object) cube));
            cube[0] = plane;
            assertThrows(ArithmeticException.class, () -> invokeArrayMethod(count, (Object) cube));
        }

        @ParameterizedTest(name = "int[][][] {0} gives {1}")
        @MethodSource("intCubes")
        void countsPresentElementsInIntCubes(int[][][] input, int expected) {
            assertEquals(expected, Arrays.totalElementCount(input));
        }

        private static Stream<Arguments> intCubes() {
            return Stream.of(//
                    Arguments.of(new int[][][] { { { 1 }, { 2, 3 } }, null, { { 4, 5, 6 } } }, 6),
                    Arguments.of(new int[][][] { { { 1, 2 }, { 3 } }, { { 4 } } }, 4));
        }

        @ParameterizedTest(name = "long[][] {0} gives {1}")
        @MethodSource("longGrids")
        void countsPresentElementsInLongGrids(long[][] input, long expected) {
            assertEquals(expected, Arrays.totalElementCount(input));
        }

        private static Stream<Arguments> longGrids() {
            return Stream.of(//
                    Arguments.of(new long[][] { { 1L, 2L }, { 3L, 4L, 5L }, null }, 5L), Arguments.of(new long[][] { { 1L, 2L }, { 3L }, { 4L, 5L, 6L } }, 6L));
        }

        @ParameterizedTest(name = "long[][][] {0} gives {1}")
        @MethodSource("longCubes")
        void countsPresentElementsInLongCubes(long[][][] input, long expected) {
            assertEquals(expected, Arrays.totalElementCount(input));
        }

        private static Stream<Arguments> longCubes() {
            return Stream.of(//
                    Arguments.of(new long[][][] { { { 1L }, { 2L, 3L } }, null, { { 4L, 5L, 6L } } }, 6L),
                    Arguments.of(new long[][][] { { { 1L, 2L }, { 3L } }, { { 4L } } }, 4L));
        }

        @ParameterizedTest(name = "float[][] {0} gives {1}")
        @MethodSource("floatGrids")
        void countsPresentElementsInFloatGrids(float[][] input, long expected) {
            assertEquals(expected, Arrays.totalElementCount(input));
        }

        private static Stream<Arguments> floatGrids() {
            return Stream.of(//
                    Arguments.of(new float[][] { { 1.0f }, { 2.0f, 3.0f }, null }, 3L),
                    Arguments.of(new float[][] { { 1.0f, 2.0f }, { 3.0f }, { 4.0f, 5.0f, 6.0f } }, 6L));
        }

        @ParameterizedTest(name = "float[][][] {0} gives {1}")
        @MethodSource("floatCubes")
        void countsPresentElementsInFloatCubes(float[][][] input, long expected) {
            assertEquals(expected, Arrays.totalElementCount(input));
        }

        private static Stream<Arguments> floatCubes() {
            return Stream.of(//
                    Arguments.of(new float[][][] { { { 1.0f } }, { { 2.0f, 3.0f }, null }, null }, 3L),
                    Arguments.of(new float[][][] { { { 1.0f, 2.0f }, { 3.0f } }, { { 4.0f } } }, 4L), Arguments.of(new float[][][] { null, null }, 0L));
        }

        @Test
        void totalCountOfElements_double2D_addsRaggedRowLengths() {
            double[][] a = { { 1.0, 2.0 }, { 3.0 }, { 4.0, 5.0, 6.0 } };
            long result = Arrays.totalElementCount(a);
            assertEquals(6, result);
        }

        @ParameterizedTest(name = "double[][][] {0} gives {1}")
        @MethodSource("doubleCubes")
        void countsPresentElementsInDoubleCubes(double[][][] input, int expected) {
            assertEquals(expected, Arrays.totalElementCount(input));
        }

        private static Stream<Arguments> doubleCubes() {
            return Stream.of(//
                    Arguments.of(new double[][][] { { { 1.0, 2.0 }, { 3.0 } }, { { 4.0, 5.0 } } }, 5),
                    Arguments.of(new double[][][] { { { 1.0, 2.0 }, { 3.0 } }, { { 4.0 } } }, 4));
        }

        @Test
        void totalElementCountIgnoresAbsentObjectRows() {
            // Test normal array
            Object[][] array = { { 1, 2, 3 }, { 4, 5 }, null, { 6 } };
            long total = ff.totalElementCount(array);
            assertEquals(6, total);

            // Test empty array
            Object[][] emptyArray = {};
            assertEquals(0, ff.totalElementCount(emptyArray));

            // Test null array
            Object[][] nullArray = null;
            assertEquals(0, ff.totalElementCount(nullArray));

            // Test array with all nulls
            Object[][] isAllNulls = { null, null, null };
            assertEquals(0, ff.totalElementCount(isAllNulls));

            // Test array with empty sub-arrays
            Object[][] withEmpty = { {}, { 1, 2 }, {}, { 3, 4, 5 } };
            assertEquals(5, ff.totalElementCount(withEmpty));

            // Test large array
            Object[][] largeArray = new Object[1000][];
            for (int i = 0; i < 1000; i++) {
                largeArray[i] = new Object[10];
            }
            assertEquals(10000, ff.totalElementCount(largeArray));
        }

        @ParameterizedTest(name = "Object[][] {0} gives {1}")
        @MethodSource("objectGrids")
        void countsPresentElementsInObjectGrids(Object[][] input, long expected) {
            assertEquals(expected, ff.totalElementCount(input));
        }

        private static Stream<Arguments> objectGrids() {
            return Stream.of(//
                    Arguments.of(new Object[][] { { "a", "b" }, { "c" }, { "d", "e", "f" } }, 6L), Arguments.of(new Integer[][] { null, { 1, 2 }, null }, 2L));
        }

        @Test
        void totalElementCountIgnoresAbsentPlanesAndRows() {
            // Test with regular array
            Object[][][] array = { { { 1, 2 }, { 3 } }, null, { { 4, 5, 6 } } };
            long count = fff.totalElementCount(array);
            assertEquals(6, count);

            // Test with empty array
            Object[][][] emptyArray = new Object[0][][];
            long emptyCount = fff.totalElementCount(emptyArray);
            assertEquals(0, emptyCount);

            // Test with all null/empty elements
            Object[][][] nullArray = { null, { null, {} }, { {} } };
            long nullCount = fff.totalElementCount(nullArray);
            assertEquals(0, nullCount);

            // Test with mixed elements
            Object[][][] mixedArray = { { { 1, 2, 3 } }, { {} }, { { 4 } }, null, { { 5, 6, 7, 8 } } };
            long mixedCount = fff.totalElementCount(mixedArray);
            assertEquals(8, mixedCount);

            // Test with jagged array
            Object[][][] jaggedArray = { { { 1 }, { 2, 3 }, { 4, 5, 6 } }, { { 7, 8 } }, { { 9, 10, 11, 12 } } };
            long jaggedCount = fff.totalElementCount(jaggedArray);
            assertEquals(12, jaggedCount);
        }

        @Test
        void firstPlaneKeepsItsFullCountAcrossAShortPlane() {
            // A single occurrence contributes more than 32 bits. Truncating its count
            // would leave only the extra element in each row.
            final int side = 1 << 16;
            final Object[][] first = new Object[side][];
            java.util.Arrays.fill(first, new Object[side + 1]);
            final Object[][][] cube = { first, null, { { "gap" } }, {}, first };
            assertEquals(2L * side * (side + 1) + 1, fff.totalElementCount(cube));
        }

        @Test
        void totalElementCountCountsRepeatedPlanesAcrossGapsAndRecountsAfterMutation() {
            final int[][] first = { { 1, 2 }, null };
            final int[][] second = { {}, { 3, 4, 5 } };
            final int[][][] cube = { null, first, first, null, null, second, second, {}, first };
            assertEquals(12L, Arrays.totalElementCount(cube));

            first[1] = new int[2];
            assertEquals(18L, Arrays.totalElementCount(cube));

            final String[][] names = { { null, "A" }, null };
            assertEquals(6L, Arrays.fff.totalElementCount(new String[][][] { names, names, null, {}, names }));
        }

        @ParameterizedTest(name = "Object[][][] {0} gives {1}")
        @MethodSource("objectCubes")
        void countsPresentElementsInObjectCubes(Object[][][] input, int expected) {
            assertEquals(expected, fff.totalElementCount(input));
        }

        private static Stream<Arguments> objectCubes() {
            return Stream.of(//
                    Arguments.of(new Object[][][] { { { "a", "b" }, { "c" } }, { { "d", "e", "f" } } }, 6),
                    Arguments.of(new Object[][][] { { { 1, 2 }, { 3 } }, null, { null, { 4, 5, 6 } } }, 6));
        }

        @Test
        void totalElementCountSkipsMissingPlanesAndRowsOfEveryType() {
            // Jagged/null planes across all 8 primitive types + Object[][][]
            assertEquals(3L, Arrays.totalElementCount(new boolean[][][] { null, {}, { null, {}, { true, false } }, { { true } } }));
            assertEquals(3L, Arrays.totalElementCount(new char[][][] { null, {}, { null, {}, { 'a', 'b' } }, { { 'c' } } }));
            assertEquals(3L, Arrays.totalElementCount(new byte[][][] { null, {}, { null, {}, { 1, 2 } }, { { 3 } } }));
            assertEquals(3L, Arrays.totalElementCount(new short[][][] { null, {}, { null, {}, { 1, 2 } }, { { 3 } } }));
            assertEquals(3L, Arrays.totalElementCount(new int[][][] { null, {}, { null, {}, { 1, 2 } }, { { 3 } } }));
            assertEquals(3L, Arrays.totalElementCount(new long[][][] { null, {}, { null, {}, { 1L, 2L } }, { { 3L } } }));
            assertEquals(3L, Arrays.totalElementCount(new float[][][] { null, {}, { null, {}, { 1f, 2f } }, { { 3f } } }));
            assertEquals(3L, Arrays.totalElementCount(new double[][][] { null, {}, { null, {}, { 1d, 2d } }, { { 3d } } }));
            assertEquals(3L, fff.totalElementCount(new String[][][] { null, {}, { null, {}, { "a", "b" } }, { { "c" } } }));
        }
    }

    @Nested
    class MinRowLengthTests {

        @ParameterizedTest
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#primitiveTypes")
        void minimumRowLengthPreservesResultsForEveryPrimitiveType(final Class<?> type) throws Exception {
            final Object[] rows = { newArray(type, 3), newArray(type, 2), newArray(type, 4) };
            final Object matrix = newArray(rows[0].getClass(), rows.length);
            final Method minimum = Arrays.class.getMethod("minRowLength", matrix.getClass());

            for (int i = 0; i < rows.length; i++) {
                java.lang.reflect.Array.set(matrix, i, rows[i]);
            }

            assertEquals(2, minimum.invoke(null, matrix));
            assertEquals(0, minimum.invoke(null, new Object[] { null }));
            assertEquals(0, minimum.invoke(null, newArray(rows[0].getClass(), 0)));

            for (int i = 0; i < rows.length; i++) {
                java.lang.reflect.Array.set(matrix, i, null);
                assertEquals(0, minimum.invoke(null, matrix));
                java.lang.reflect.Array.set(matrix, i, newArray(type, 0));
                assertEquals(0, minimum.invoke(null, matrix));
                java.lang.reflect.Array.set(matrix, i, rows[i]);
                assertEquals(2, minimum.invoke(null, matrix));
            }
        }

        @ParameterizedTest(name = "boolean[][] {0} gives {1}")
        @MethodSource("booleanGrids")
        void minRowLengthTreatsMissingRowsAsEmptyInBooleanGrids(boolean[][] input, int expected) {
            assertEquals(expected, Arrays.minRowLength(input));
        }

        private static Stream<Arguments> booleanGrids() {
            return Stream.of(//
                    Arguments.of(new boolean[][] { { true, false, true }, { false }, { true, false } }, 1), Arguments.of(null, 0),
                    Arguments.of(new boolean[][] { { true, false }, null, { true } }, 0),
                    Arguments.of(new boolean[][] { { true, false }, { true }, { true, false, true } }, 1),
                    Arguments.of(new boolean[][] { { true, false, true }, { true } }, 1), Arguments.of(new boolean[][] {}, 0));
        }

        @Test
        void shortestCharRowCanBeInTheMiddle() {
            char[][] a = { { 'a', 'b' }, { 'c' }, { 'd', 'e', 'f' } };
            int result = Arrays.minRowLength(a);

            assertEquals(1, result);
        }

        @Test
        void minRowLengthFindsTheShortestByteRow() {
            // {{1,2,3},{4,5},{6,7,8,9}} => minLen 2
            byte[][] array = { { 1, 2, 3 }, { 4, 5 }, { 6, 7, 8, 9 } };
            assertEquals(2, Arrays.minRowLength(array));
        }

        @ParameterizedTest(name = "int[][] {0} gives {1}")
        @MethodSource("intGrids")
        void minRowLengthTreatsMissingRowsAsEmptyInIntGrids(int[][] input, int expected) {
            assertEquals(expected, Arrays.minRowLength(input));
        }

        private static Stream<Arguments> intGrids() {
            return Stream.of(//
                    Arguments.of(new int[][] { { 1, 2, 3 }, { 4, 5 }, null, { 6 } }, 0), Arguments.of(new int[][] { { 1, 2, 3 }, { 4, 5 }, { 6, 7, 8, 9 } }, 2),
                    Arguments.of(new int[][] { {} }, 0), Arguments.of(new int[][] { { 1, 2 }, { 3 }, { 4, 5, 6 } }, 1),
                    Arguments.of(new int[][] { null, { 1 }, null, { 1, 2 } }, 0));
        }

        @Test
        void minRowLength_2D_double() {
            double[][] arr = { { 1.0, 2.0 }, { 3.0, 4.0, 5.0 }, { 6.0 } };
            int minLen = Arrays.minRowLength(arr);
            assertEquals(1, minLen);
        }

        @Test
        void minRowLengthFindsTheShortestObjectRow() {
            Object[][] arr = { { "a", "b", "c" }, { "d" }, { "e", "f" } };
            int minLen = Arrays.ff.minRowLength(arr);
            assertEquals(1, minLen);
        }

        @Test
        void genericMinimumRowLengthHandlesNullAndEmptyRowsAtEveryPosition() {
            final Object[][] rows = { new String[3], new Number[2], new Value[4] };
            assertEquals(2, Arrays.ff.minRowLength(rows));
            assertEquals(0, Arrays.ff.minRowLength(null));
            assertEquals(0, Arrays.ff.minRowLength(new Object[0][]));

            for (int i = 0; i < rows.length; i++) {
                final Object[] original = rows[i];
                rows[i] = null;
                assertEquals(0, Arrays.ff.minRowLength(rows));
                rows[i] = new Object[0];
                assertEquals(0, Arrays.ff.minRowLength(rows));
                rows[i] = original;
                assertEquals(2, Arrays.ff.minRowLength(rows));
            }
        }

        @Test
        void minRowLengthTreatsMissingObjectRowsAsEmpty() {
            // Test normal array
            Object[][] array = { { 1, 2, 3 }, { 4, 5 }, null, { 6 } };
            int minLen = ff.minRowLength(array);
            assertEquals(0, minLen); // null counts as 0

            // Test without null
            Object[][] array2 = { { 1, 2, 3 }, { 4, 5 }, { 6 } };
            int minLen2 = ff.minRowLength(array2);
            assertEquals(1, minLen2);

            // Test empty array
            Object[][] emptyArray = {};
            assertEquals(0, ff.minRowLength(emptyArray));

            // Test null array
            Object[][] nullArray = null;
            assertEquals(0, ff.minRowLength(nullArray));

            // Test with empty sub-arrays
            Object[][] withEmpty = { {}, { 1, 2 }, { 3, 4, 5 } };
            assertEquals(0, ff.minRowLength(withEmpty));

            // Test uniform length
            Object[][] uniform = { { 1, 2, 3 }, { 4, 5, 6 }, { 7, 8, 9 } };
            assertEquals(3, ff.minRowLength(uniform));
        }
    }

    @Nested
    class MaxRowLengthTests {

        @ParameterizedTest(name = "{0}: maximum row length")
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#primitiveTypes")
        void maxRowLength_nullEmptyAndRaggedArrays_ignoreMissingRows(Class<?> elementType) throws Throwable {
            java.lang.reflect.Method method = arrayMethod("maxRowLength", elementType, 2, 1);
            assertEquals(0, invokeArrayMethod(method, (Object) null));
            assertEquals(0, invokeArrayMethod(method, nestedArray(elementType, 2)));
            Object rows = nestedArray(elementType, 2, null, primitiveArray(elementType), primitiveArray(elementType, 1), primitiveArray(elementType, 2, 3, 4));
            assertEquals(3, invokeArrayMethod(method, rows));
        }

        @ParameterizedTest(name = "boolean[][] {0} gives {1}")
        @MethodSource("booleanGrids")
        void maxRowLengthIgnoresMissingRowsInBooleanGrids(boolean[][] input, int expected) {
            assertEquals(expected, Arrays.maxRowLength(input));
        }

        private static Stream<Arguments> booleanGrids() {
            return Stream.of(//
                    Arguments.of(new boolean[][] { { true, false, true }, { false }, { true, false } }, 3),
                    Arguments.of(new boolean[][] { { true, false }, { true, false, true }, { false } }, 3), Arguments.of(null, 0),
                    Arguments.of(new boolean[][] { { true }, null, { true, false, false } }, 3),
                    Arguments.of(new boolean[][] { { true, false }, { true }, { true, false, true } }, 3),
                    Arguments.of(new boolean[][] { { true, false, true }, { true } }, 3), Arguments.of(new boolean[][] {}, 0));
        }

        @Test
        void longestCharRowCanBeLast() {
            char[][] a = { { 'a', 'b' }, { 'c' }, { 'd', 'e', 'f' } };
            int result = Arrays.maxRowLength(a);

            assertEquals(3, result);
        }

        @Test
        void maxRowLengthFindsTheLongestByteRowDespiteANullRow() {
            // {{1,2}, null, {3,4,5,6}} => maxLen 4
            byte[][] array = { { 1, 2 }, null, { 3, 4, 5, 6 } };
            assertEquals(4, Arrays.maxRowLength(array));
        }

        @ParameterizedTest(name = "int[][] {0} gives {1}")
        @MethodSource("intGrids")
        void maxRowLengthIgnoresMissingRowsInIntGrids(int[][] input, int expected) {
            assertEquals(expected, Arrays.maxRowLength(input));
        }

        private static Stream<Arguments> intGrids() {
            return Stream.of(//
                    Arguments.of(new int[][] { { 1 }, { 2, 3 }, null, { 4, 5, 6 } }, 3), Arguments.of(new int[][] { { 1, 2 }, { 3, 4, 5, 6 }, { 7 } }, 4),
                    Arguments.of(new int[][] { null, null }, 0), Arguments.of(new int[][] { { 1, 2 }, { 3 }, { 4, 5, 6 } }, 3));
        }

        @Test
        void maxRowLength_2D_double() {
            double[][] arr = { { 1.0 }, { 2.0, 3.0 }, { 4.0, 5.0, 6.0 } };
            int maxLen = Arrays.maxRowLength(arr);
            assertEquals(3, maxLen);
        }

        @Test
        void maxRowLengthFindsTheLongestObjectRow() {
            Object[][] arr = { { "a", "b", "c" }, { "d" }, { "e", "f" } };
            int maxLen = Arrays.ff.maxRowLength(arr);
            assertEquals(3, maxLen);
        }

        @Test
        void maxRowLengthHandlesNullEmptyAndUniformObjectRows() {
            // Test normal array
            Object[][] array = { { 1, 2, 3 }, { 4, 5 }, null, { 6 } };
            int maxLen = ff.maxRowLength(array);
            assertEquals(3, maxLen);

            // Test empty array
            Object[][] emptyArray = {};
            assertEquals(0, ff.maxRowLength(emptyArray));

            // Test null array
            Object[][] nullArray = null;
            assertEquals(0, ff.maxRowLength(nullArray));

            // Test with all nulls
            Object[][] isAllNulls = { null, null, null };
            assertEquals(0, ff.maxRowLength(isAllNulls));

            // Test with empty sub-arrays
            Object[][] withEmpty = { {}, { 1, 2 }, { 3, 4, 5, 6, 7 } };
            assertEquals(5, ff.maxRowLength(withEmpty));

            // Test uniform length
            Object[][] uniform = { { 1, 2 }, { 3, 4 }, { 5, 6 } };
            assertEquals(2, ff.maxRowLength(uniform));
        }
    }

    @Nested
    class RowLengthContractTests {

        @Test
        void rectangularRowsHaveEqualMinimumAndMaximumLengths() {
            // {{1,2,3,4},{5,6,7,8},{9,10,11,12}} => minLen=4, maxLen=4
            int[][] array2D = { { 1, 2, 3, 4 }, { 5, 6, 7, 8 }, { 9, 10, 11, 12 } };
            assertEquals(4, Arrays.minRowLength(array2D));
            assertEquals(4, Arrays.maxRowLength(array2D));
        }

        @Test
        void missingLongRowsAffectOnlyTheMinimum() {
            long[][] a = { { 1L, 2L, 3L }, { 4L, 5L }, null, { 6L } };
            assertEquals(0, Arrays.minRowLength(a));
            assertEquals(3, Arrays.maxRowLength(a));
        }

        @Test
        void missingFloatRowsAffectOnlyTheMinimum() {
            float[][] grid = { { 1.0f, 2.0f }, { 3.0f }, null };
            assertEquals(0, Arrays.minRowLength(grid));
            float[][] grid2 = { { 1.0f }, { 2.0f, 3.0f, 4.0f }, null };
            assertEquals(3, Arrays.maxRowLength(grid2));
        }

        @Test
        void doubleTotalElementCountAndMinMax() {
            double[][] grid = { { 1, 2 }, { 3, 4, 5 }, null, {} };
            assertEquals(5L, Arrays.totalElementCount(grid));
            double[][][] cube = { { { 1 }, { 2, 3 } }, null, { { 4 } } };
            assertEquals(4L, Arrays.totalElementCount(cube));
            assertEquals(0, Arrays.minRowLength(grid));
            assertEquals(3, Arrays.maxRowLength(grid));
        }

        @Test
        void rowLengthBoundsCountRowsWhenViewingCubesAsGrids() {
            final String[][] a = { { "a", "b" }, { "c", "d", "d" } };
            final String[][][] b = { { { "a", "b" } }, { { "1", "2" }, { "3", "4" } } };
            final int[][][] c = Arrays.reshape(Array.rangeClosed(1, 9), 2, 3);

            assertEquals(2, ff.minRowLength(a));
            assertEquals(3, ff.maxRowLength(a));
            assertEquals(1, ff.minRowLength(b));
            assertEquals(2, ff.maxRowLength(b));
            assertEquals(1, ff.minRowLength(c));
            assertEquals(2, ff.maxRowLength(c));
        }
    }
}
