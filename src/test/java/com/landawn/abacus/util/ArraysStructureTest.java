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

import static com.landawn.abacus.util.ArrayTestSupport.arrayMethod;
import static com.landawn.abacus.util.ArrayTestSupport.invokeArrayMethod;
import static com.landawn.abacus.util.ArrayTestSupport.nestedArray;
import static com.landawn.abacus.util.ArrayTestSupport.newArray;
import static com.landawn.abacus.util.ArrayTestSupport.primitiveArray;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.reflect.Method;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import com.landawn.abacus.util.ArrayTestSupport.Value;
import com.landawn.abacus.util.Arrays.ff;
import com.landawn.abacus.util.Arrays.fff;

class ArraysStructureTest {

    @Nested
    class TotalElementCountTests {

        @ParameterizedTest(name = "{0}: null, empty, ragged, and full element counts")
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#primitiveTypes")
        void totalElementCountCountsPresentValuesInPrimitiveGridsAndCubes(final Class<?> elementType) throws Throwable {
            final Method gridCount = arrayMethod("totalElementCount", elementType, 2, 1);
            final Method cubeCount = arrayMethod("totalElementCount", elementType, 3, 1);

            assertEquals(0L, invokeArrayMethod(gridCount, (Object) null));
            assertEquals(0L, invokeArrayMethod(gridCount, nestedArray(elementType, 2)));
            assertEquals(0L, invokeArrayMethod(gridCount, nestedArray(elementType, 2, null, null)));

            assertEquals(0L, invokeArrayMethod(cubeCount, (Object) null));
            assertEquals(0L, invokeArrayMethod(cubeCount, nestedArray(elementType, 3)));
            assertEquals(0L, invokeArrayMethod(cubeCount, nestedArray(elementType, 3, null, null)));

            final Object rows = nestedArray(elementType, 2, null, primitiveArray(elementType), primitiveArray(elementType, 1),
                    primitiveArray(elementType, 2, 3, 4));
            assertEquals(4L, invokeArrayMethod(gridCount, rows));

            final Object ragged2D = nestedArray(elementType, 2, primitiveArray(elementType, 1, 2), primitiveArray(elementType, 3),
                    primitiveArray(elementType, 4, 5, 6));
            assertEquals(6L, invokeArrayMethod(gridCount, ragged2D));

            final Object cube = nestedArray(elementType, 3, null, nestedArray(elementType, 2), rows,
                    nestedArray(elementType, 2, primitiveArray(elementType, 5)));
            assertEquals(5L, invokeArrayMethod(cubeCount, cube));

            final Object repeated = nestedArray(elementType, 3, rows, null, nestedArray(elementType, 2), rows, rows);
            assertEquals(12L, invokeArrayMethod(cubeCount, repeated));

            final Object fullCube = java.lang.reflect.Array.newInstance(elementType, 2, 3, 4);
            assertEquals(24L, invokeArrayMethod(cubeCount, fullCube));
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

        @Test
        void interleavedPlanesRetainLongCountsThroughOverflow() {
            // Two distinct planes of 2^43 elements share a single row. Interleave the last
            // pair so the overflowing addition uses a cached count even after a long run.
            final byte[][] first = new byte[1 << 20][];
            java.util.Arrays.fill(first, new byte[1 << 23]);
            final byte[][] second = first.clone();
            final byte[][][] cube = new byte[1 << 20][][];
            java.util.Arrays.fill(cube, 0, cube.length / 2 - 1, first);
            java.util.Arrays.fill(cube, cube.length / 2 - 1, cube.length, second);
            cube[cube.length - 2] = first;

            second[0] = null;
            assertEquals(Long.MAX_VALUE - (1L << 42) + 1, Arrays.totalElementCount(cube));
            second[0] = first[0];
            assertThrows(ArithmeticException.class, () -> Arrays.totalElementCount(cube));
        }

        @Test
        void interleavedObjectPlanesCountEmptyAndCovariantRowsAfterReplacement() {
            final Number[][] first = new Integer[128][];
            final Number[][] second = new Double[128][];
            final Number[][][] cube = new Number[120][][];
            java.util.Arrays.setAll(cube, i -> i % 3 == 0 ? first : second);

            first[127] = new Integer[] { 1, null };
            assertEquals(80L, fff.totalElementCount(cube));
            second[0] = new Double[] { 2.0, null, 3.0 };
            assertEquals(320L, fff.totalElementCount(cube));
            first[127] = null;
            assertEquals(240L, fff.totalElementCount(cube));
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

        @Test
        void totalElementCountIgnoresAbsentObjectRows() {
            // Test normal ragged array with null row
            final Object[][] array = { { 1, 2, 3 }, { 4, 5 }, null, { 6 } };
            assertEquals(6L, ff.totalElementCount(array));

            // Test subtype array with leading/trailing nulls
            assertEquals(2L, ff.totalElementCount(new Integer[][] { null, { 1, 2 }, null }));

            // Test empty and null arrays
            assertEquals(0L, ff.totalElementCount(new Object[][] {}));
            assertEquals(0L, ff.totalElementCount((Object[][]) null));

            // Test array with all nulls
            assertEquals(0L, ff.totalElementCount(new Object[][] { null, null, null }));

            // Test array with empty sub-arrays
            assertEquals(5L, ff.totalElementCount(new Object[][] { {}, { 1, 2 }, {}, { 3, 4, 5 } }));

            // Test large array
            final Object[][] largeArray = new Object[1000][];
            for (int i = 0; i < 1000; i++) {
                largeArray[i] = new Object[10];
            }
            assertEquals(10000L, ff.totalElementCount(largeArray));
        }

        @Test
        void totalElementCountIgnoresAbsentPlanesAndRows() {
            // Test with regular array containing null plane
            final Object[][][] array = { { { 1, 2 }, { 3 } }, null, { { 4, 5, 6 } } };
            assertEquals(6L, fff.totalElementCount(array));

            // Test with null and empty arrays
            assertEquals(0L, fff.totalElementCount((Object[][][]) null));
            assertEquals(0L, fff.totalElementCount(new Object[0][][]));

            // Test with all null/empty elements
            assertEquals(0L, fff.totalElementCount(new Object[][][] { null, { null, {} }, { {} } }));

            // Test with mixed null/empty planes and rows (including typed String[][][])
            assertEquals(8L, fff.totalElementCount(new Object[][][] { { { 1, 2, 3 } }, { {} }, { { 4 } }, null, { { 5, 6, 7, 8 } } }));
            assertEquals(3L, fff.totalElementCount(new String[][][] { null, {}, { null, {}, { "a", "b" } }, { { "c" } } }));

            // Test with jagged array
            final Object[][][] jaggedArray = { { { 1 }, { 2, 3 }, { 4, 5, 6 } }, { { 7, 8 } }, { { 9, 10, 11, 12 } } };
            assertEquals(12L, fff.totalElementCount(jaggedArray));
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
    }

    @Nested
    class MinRowLengthTests {

        @ParameterizedTest(name = "{0}: minimum row length")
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
            assertEquals(0, minimum.invoke(null, nestedArray(type, 2, primitiveArray(type))));

            for (int i = 0; i < rows.length; i++) {
                java.lang.reflect.Array.set(matrix, i, null);
                assertEquals(0, minimum.invoke(null, matrix));
                java.lang.reflect.Array.set(matrix, i, newArray(type, 0));
                assertEquals(0, minimum.invoke(null, matrix));
                java.lang.reflect.Array.set(matrix, i, rows[i]);
                assertEquals(2, minimum.invoke(null, matrix));
            }
        }

        @Test
        void genericMinimumRowLengthHandlesNullEmptyRaggedAndUniformObjectRows() {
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

            assertEquals(1, ff.minRowLength(new Object[][] { { 1, 2, 3 }, { 4, 5 }, { 6 } }));
            assertEquals(3, ff.minRowLength(new Object[][] { { 1, 2, 3 }, { 4, 5, 6 }, { 7, 8, 9 } }));
        }
    }

    @Nested
    class MaxRowLengthTests {

        @ParameterizedTest(name = "{0}: maximum row length")
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#primitiveTypes")
        void maxRowLengthNullEmptyAndRaggedArraysIgnoreMissingRows(final Class<?> elementType) throws Throwable {
            final Method method = arrayMethod("maxRowLength", elementType, 2, 1);

            assertEquals(0, invokeArrayMethod(method, (Object) null));
            assertEquals(0, invokeArrayMethod(method, nestedArray(elementType, 2)));
            assertEquals(0, invokeArrayMethod(method, nestedArray(elementType, 2, null, null)));

            // Longest row first, middle, and last (with null and empty rows present)
            final Object longestFirst = nestedArray(elementType, 2, primitiveArray(elementType, 1, 2, 3), primitiveArray(elementType, 4),
                    primitiveArray(elementType, 5, 6));
            final Object longestMiddle = nestedArray(elementType, 2, primitiveArray(elementType, 1, 2), primitiveArray(elementType, 3, 4, 5, 6),
                    primitiveArray(elementType, 7));
            final Object longestLast = nestedArray(elementType, 2, null, primitiveArray(elementType), primitiveArray(elementType, 1),
                    primitiveArray(elementType, 2, 3, 4));

            assertEquals(3, invokeArrayMethod(method, longestFirst));
            assertEquals(4, invokeArrayMethod(method, longestMiddle));
            assertEquals(3, invokeArrayMethod(method, longestLast));
        }

        @Test
        void maxRowLengthHandlesNullEmptyRaggedAndUniformObjectRows() {
            assertEquals(3, ff.maxRowLength(new Object[][] { { 1, 2, 3 }, { 4, 5 }, null, { 6 } }));
            assertEquals(0, ff.maxRowLength(new Object[][] {}));
            assertEquals(0, ff.maxRowLength((Object[][]) null));
            assertEquals(0, ff.maxRowLength(new Object[][] { null, null, null }));
            assertEquals(5, ff.maxRowLength(new Object[][] { {}, { 1, 2 }, { 3, 4, 5, 6, 7 } }));
            assertEquals(2, ff.maxRowLength(new Object[][] { { 1, 2 }, { 3, 4 }, { 5, 6 } }));
        }
    }

    @Nested
    class RowLengthContractTests {

        @ParameterizedTest(name = "{0}: rectangular and missing-row min/max bounds")
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#primitiveTypes")
        void rectangularAndMissingRowsEstablishMinAndMaxBounds(final Class<?> elementType) throws Throwable {
            final Method minMethod = arrayMethod("minRowLength", elementType, 2, 1);
            final Method maxMethod = arrayMethod("maxRowLength", elementType, 2, 1);

            final Object rectangular = java.lang.reflect.Array.newInstance(elementType, 3, 4);
            assertEquals(4, invokeArrayMethod(minMethod, rectangular));
            assertEquals(4, invokeArrayMethod(maxMethod, rectangular));

            final Object withMissing = nestedArray(elementType, 2, primitiveArray(elementType, 1, 2), primitiveArray(elementType, 3, 4, 5), null,
                    primitiveArray(elementType));
            assertEquals(0, invokeArrayMethod(minMethod, withMissing));
            assertEquals(3, invokeArrayMethod(maxMethod, withMissing));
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
