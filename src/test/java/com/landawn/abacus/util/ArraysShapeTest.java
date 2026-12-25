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

import static com.landawn.abacus.util.ArrayTestSupport.ITERATIONS;
import static com.landawn.abacus.util.ArrayTestSupport.arrayMethod;
import static com.landawn.abacus.util.ArrayTestSupport.arrayType;
import static com.landawn.abacus.util.ArrayTestSupport.invokeArrayMethod;
import static com.landawn.abacus.util.ArrayTestSupport.nestedArray;
import static com.landawn.abacus.util.ArrayTestSupport.newArray;
import static com.landawn.abacus.util.ArrayTestSupport.primitiveArray;
import static com.landawn.abacus.util.ArrayTestSupport.primitiveValue;
import static com.landawn.abacus.util.ArrayTestSupport.randomIntArray;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Method;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import com.landawn.abacus.util.ArrayTestSupport.Value;
import com.landawn.abacus.util.Arrays.ff;
import com.landawn.abacus.util.Arrays.fff;

class ArraysShapeTest {

    @Nested
    class ReshapeTests {

        @ParameterizedTest(name = "{0}: 2D and 3D exact and partial shapes")
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#primitiveTypes")
        void reshapePartitionsRowsAndPlanesForExactAndPartialShapes(final Class<?> type) throws Throwable {
            final Method reshape2D = arrayMethod("reshape", type, 1, 2);
            final Method reshape3D = arrayMethod("reshape", type, 1, 3);

            // 2D exact division (3x2 and 2x3)
            final Object six = primitiveArray(type, 1, 2, 3, 4, 5, 6);
            assertTrue(java.util.Objects.deepEquals(nestedArray(type, 2, primitiveArray(type, 1, 2), primitiveArray(type, 3, 4), primitiveArray(type, 5, 6)),
                    invokeArrayMethod(reshape2D, six, 2)));
            assertTrue(java.util.Objects.deepEquals(nestedArray(type, 2, primitiveArray(type, 1, 2, 3), primitiveArray(type, 4, 5, 6)),
                    invokeArrayMethod(reshape2D, six, 3)));

            // 2D partial last row (5 with cols 2 and 3; 3 with cols 2)
            final Object five = primitiveArray(type, 1, 2, 3, 4, 5);
            assertTrue(java.util.Objects.deepEquals(nestedArray(type, 2, primitiveArray(type, 1, 2), primitiveArray(type, 3, 4), primitiveArray(type, 5)),
                    invokeArrayMethod(reshape2D, five, 2)));
            assertTrue(java.util.Objects.deepEquals(nestedArray(type, 2, primitiveArray(type, 1, 2, 3), primitiveArray(type, 4, 5)),
                    invokeArrayMethod(reshape2D, five, 3)));
            assertTrue(java.util.Objects.deepEquals(nestedArray(type, 2, primitiveArray(type, 1, 2), primitiveArray(type, 3)),
                    invokeArrayMethod(reshape2D, primitiveArray(type, 1, 2, 3), 2)));

            // Single-element 2D and 3D (using value 0, which tests false for boolean)
            final Object singleZero = primitiveArray(type, 0);
            assertTrue(java.util.Objects.deepEquals(nestedArray(type, 2, singleZero), invokeArrayMethod(reshape2D, singleZero, 1)));
            assertTrue(java.util.Objects.deepEquals(nestedArray(type, 2, singleZero), invokeArrayMethod(reshape2D, singleZero, 5)));
            assertTrue(java.util.Objects.deepEquals(nestedArray(type, 3, nestedArray(type, 2, singleZero)), invokeArrayMethod(reshape3D, singleZero, 1, 1)));

            // 3D exact single plane (1x2x3) and exact two planes (2x2x2 and 2x2x3)
            assertTrue(java.util.Objects.deepEquals(nestedArray(type, 3, nestedArray(type, 2, primitiveArray(type, 1, 2, 3), primitiveArray(type, 4, 5, 6))),
                    invokeArrayMethod(reshape3D, six, 2, 3)));

            final Object eight = primitiveArray(type, 1, 2, 3, 4, 5, 6, 7, 8);
            assertTrue(java.util.Objects.deepEquals(nestedArray(type, 3, nestedArray(type, 2, primitiveArray(type, 1, 2), primitiveArray(type, 3, 4)),
                    nestedArray(type, 2, primitiveArray(type, 5, 6), primitiveArray(type, 7, 8))), invokeArrayMethod(reshape3D, eight, 2, 2)));

            final Object twelve = primitiveArray(type, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12);
            assertTrue(java.util.Objects.deepEquals(
                    nestedArray(type, 3, nestedArray(type, 2, primitiveArray(type, 1, 2, 3), primitiveArray(type, 4, 5, 6)),
                            nestedArray(type, 2, primitiveArray(type, 7, 8, 9), primitiveArray(type, 10, 11, 12))),
                    invokeArrayMethod(reshape3D, twelve, 2, 3)));

            // 3D partial last plane with full row (6 -> (2, 2)) and partial last plane with partial last row (7 -> (2, 2), 10 -> (2, 3))
            assertTrue(java.util.Objects.deepEquals(nestedArray(type, 3, nestedArray(type, 2, primitiveArray(type, 1, 2), primitiveArray(type, 3, 4)),
                    nestedArray(type, 2, primitiveArray(type, 5, 6))), invokeArrayMethod(reshape3D, six, 2, 2)));

            final Object seven = primitiveArray(type, 1, 2, 3, 4, 5, 6, 7);
            assertTrue(java.util.Objects.deepEquals(nestedArray(type, 3, nestedArray(type, 2, primitiveArray(type, 1, 2), primitiveArray(type, 3, 4)),
                    nestedArray(type, 2, primitiveArray(type, 5, 6), primitiveArray(type, 7))), invokeArrayMethod(reshape3D, seven, 2, 2)));

            final Object ten = primitiveArray(type, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
            assertTrue(java.util.Objects.deepEquals(nestedArray(type, 3, nestedArray(type, 2, primitiveArray(type, 1, 2, 3), primitiveArray(type, 4, 5, 6)),
                    nestedArray(type, 2, primitiveArray(type, 7, 8, 9), primitiveArray(type, 10))), invokeArrayMethod(reshape3D, ten, 2, 3)));

            // 3D unit blocks (1, 1)
            final Object four = primitiveArray(type, 1, 2, 3, 4);
            assertTrue(java.util.Objects.deepEquals(
                    nestedArray(type, 3, nestedArray(type, 2, primitiveArray(type, 1)), nestedArray(type, 2, primitiveArray(type, 2)),
                            nestedArray(type, 2, primitiveArray(type, 3)), nestedArray(type, 2, primitiveArray(type, 4))),
                    invokeArrayMethod(reshape3D, four, 1, 1)));
        }

        @ParameterizedTest(name = "{0}: rejects non-positive 2D and 3D dimensions")
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#primitiveTypes")
        void reshapeRejectsNonPositiveDimensions(final Class<?> type) throws Throwable {
            final Method reshape2D = arrayMethod("reshape", type, 1, 2);
            final Method reshape3D = arrayMethod("reshape", type, 1, 3);
            final Object input = primitiveArray(type, 1, 2);

            for (final Object candidate : new Object[] { input, null }) {
                for (final int invalid : new int[] { 0, -1, Integer.MIN_VALUE }) {
                    assertThrows(IllegalArgumentException.class, () -> invokeArrayMethod(reshape2D, candidate, invalid));
                    assertThrows(IllegalArgumentException.class, () -> invokeArrayMethod(reshape3D, candidate, invalid, 2));
                    assertThrows(IllegalArgumentException.class, () -> invokeArrayMethod(reshape3D, candidate, 2, invalid));
                    assertThrows(IllegalArgumentException.class, () -> invokeArrayMethod(reshape3D, candidate, invalid, invalid));
                }
            }
        }

        @ParameterizedTest
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#primitiveTypes")
        void oneColumnReshapeAllocatesIndependentRowsAcrossPlaneBoundaries(final Class<?> type) throws Throwable {
            final Object input = primitiveArray(type, 1, 2, 2, 3, 4);
            final Object[] rows = (Object[]) invokeArrayMethod(arrayMethod("reshape", type, 1, 2), input, 1);
            final Object[][] planes = (Object[][]) invokeArrayMethod(arrayMethod("reshape", type, 1, 3), input, 2, 1);

            assertEquals(5, rows.length);
            assertEquals(3, planes.length);
            assertEquals(1, planes[2].length);
            assertNotSame(rows[1], rows[2]);
            assertNotSame(planes[0][1], planes[1][0]);
            for (int i = 0; i < rows.length; i++) {
                final Object row = planes[i / 2][i % 2];
                assertEquals(1, java.lang.reflect.Array.getLength(rows[i]));
                assertEquals(1, java.lang.reflect.Array.getLength(row));
                final Object expected = java.lang.reflect.Array.get(input, i);
                assertEquals(expected, java.lang.reflect.Array.get(rows[i], 0));
                assertEquals(expected, java.lang.reflect.Array.get(row, 0));
            }
        }

        @ParameterizedTest
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#primitiveTypes")
        void reshapeCopiesInputThatFitsInOneRow(final Class<?> type) throws Throwable {
            for (final int columns : new int[] { 3, 4 }) {
                final Object input = primitiveArray(type, 1, 2, 3);
                final Object[] rows = (Object[]) invokeArrayMethod(arrayMethod("reshape", type, 1, 2), input, columns);
                final Object[][] planes = (Object[][]) invokeArrayMethod(arrayMethod("reshape", type, 1, 3), input, 2, columns);

                assertEquals(1, rows.length);
                assertEquals(1, planes.length);
                assertEquals(1, planes[0].length);

                for (final Object row : new Object[] { rows[0], planes[0][0] }) {
                    assertTrue(java.util.Objects.deepEquals(input, row));
                    assertNotSame(input, row);
                    java.lang.reflect.Array.set(row, 0, primitiveValue(type, 2));
                    assertTrue(java.util.Objects.deepEquals(primitiveArray(type, 1, 2, 3), input));
                }
            }
        }

        @ParameterizedTest(name = "{0}: empty reshape")
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#primitiveTypes")
        void reshapeNullOrEmptyVectorReturnsEmptyArrayOfRequestedDimension(final Class<?> elementType) throws Throwable {
            for (final Object input : new Object[] { null, primitiveArray(elementType) }) {
                final Object grid = invokeArrayMethod(arrayMethod("reshape", elementType, 1, 2), input, 2);
                final Object cube = invokeArrayMethod(arrayMethod("reshape", elementType, 1, 3), input, 2, 3);
                assertEquals(arrayType(elementType, 2), grid.getClass());
                assertEquals(arrayType(elementType, 3), cube.getClass());
                assertEquals(0, java.lang.reflect.Array.getLength(grid));
                assertEquals(0, java.lang.reflect.Array.getLength(cube));
            }
        }

        @Test
        void reshapeSplitsNineIntegersIntoFullAndPartialPlanes() {
            final int[] a = Array.rangeClosed(1, 9);
            final int[][] b = Arrays.reshape(a, 2);
            final int[][][] c = Arrays.reshape(a, 2, 2);
            final int[][][] d = Arrays.reshape(a, 3, 2);
            final int[][][] e = Arrays.reshape(a, 2, 3);
            final int[][][] f = Arrays.reshape(a, 3, 3);

            assertArrayEquals(new int[][] { { 1, 2 }, { 3, 4 }, { 5, 6 }, { 7, 8 }, { 9 } }, b);
            assertArrayEquals(new int[][][] { { { 1, 2 }, { 3, 4 } }, { { 5, 6 }, { 7, 8 } }, { { 9 } } }, c);
            assertArrayEquals(new int[][][] { { { 1, 2 }, { 3, 4 }, { 5, 6 } }, { { 7, 8 }, { 9 } } }, d);
            assertArrayEquals(new int[][][] { { { 1, 2, 3 }, { 4, 5, 6 } }, { { 7, 8, 9 } } }, e);
            assertArrayEquals(new int[][][] { { { 1, 2, 3 }, { 4, 5, 6 }, { 7, 8, 9 } } }, f);
        }

        @ParameterizedTest(name = "{0}: 3D reshape allows rowCount * columnCount > Integer.MAX_VALUE")
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#primitiveTypes")
        void reshape3DDimensionProductMayExceedIntegerMaxValue(final Class<?> type) throws Throwable {
            final int rows = 50_000;
            final int columns = 50_000;
            final Object input = primitiveArray(type, 1);
            final Object[][] cube = (Object[][]) invokeArrayMethod(arrayMethod("reshape", type, 1, 3), input, rows, columns);

            assertEquals(1, cube.length);
            assertEquals(1, cube[0].length);
            assertTrue(java.util.Objects.deepEquals(input, cube[0][0]));
        }

        @ParameterizedTest(name = "{0}: 2D and 3D MAX_VALUE and boundary cases")
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#primitiveTypes")
        void reshape2DAnd3DMaxValueAndBoundaryCases(final Class<?> type) throws Throwable {
            final Method reshape2D = arrayMethod("reshape", type, 1, 2);
            final Method reshape3D = arrayMethod("reshape", type, 1, 3);

            // columnCount == Integer.MAX_VALUE
            final Object twoValues = primitiveArray(type, 1, 2);
            final Object[] maxCols2D = (Object[]) invokeArrayMethod(reshape2D, twoValues, Integer.MAX_VALUE);
            assertEquals(1, maxCols2D.length);
            assertTrue(java.util.Objects.deepEquals(twoValues, maxCols2D[0]));

            // 3D with rowCount == Integer.MAX_VALUE and/or columnCount == Integer.MAX_VALUE
            final Object threeValues = primitiveArray(type, 1, 2, 3);
            final Object[][] maxRows3D = (Object[][]) invokeArrayMethod(reshape3D, threeValues, Integer.MAX_VALUE, 2);
            assertEquals(1, maxRows3D.length);
            assertEquals(2, maxRows3D[0].length);
            assertTrue(java.util.Objects.deepEquals(primitiveArray(type, 1, 2), maxRows3D[0][0]));
            assertTrue(java.util.Objects.deepEquals(primitiveArray(type, 3), maxRows3D[0][1]));

            final Object[][] maxCols3D = (Object[][]) invokeArrayMethod(reshape3D, threeValues, 2, Integer.MAX_VALUE);
            assertEquals(1, maxCols3D.length);
            assertEquals(1, maxCols3D[0].length);
            assertTrue(java.util.Objects.deepEquals(threeValues, maxCols3D[0][0]));

            final Object[][] maxBoth3D = (Object[][]) invokeArrayMethod(reshape3D, threeValues, Integer.MAX_VALUE, Integer.MAX_VALUE);
            assertEquals(1, maxBoth3D.length);
            assertEquals(1, maxBoth3D[0].length);
            assertTrue(java.util.Objects.deepEquals(threeValues, maxBoth3D[0][0]));

            final Object singleValue = primitiveArray(type, 1);
            final Object[][] unit3D = (Object[][]) invokeArrayMethod(reshape3D, singleValue, 1, 1);
            assertEquals(1, unit3D.length);
            assertEquals(1, unit3D[0].length);
            assertTrue(java.util.Objects.deepEquals(singleValue, unit3D[0][0]));
        }

        @Test
        void reshapeObjectRowsHandleSingleColumnsAndPartialBlocksWithoutAliasing() {
            final Object[] values = { "a", null, 3, 'd', 5L };
            assertArrayEquals(new Object[0][], Arrays.ff.reshape(new Object[0], 2));
            assertArrayEquals(new Object[0][][], Arrays.fff.reshape(new Object[0], 2, 1));
            final Object[][] single = Arrays.ff.reshape(values, values.length);
            assertNotSame(values, single[0]);
            assertArrayEquals(values, single[0]);
            assertArrayEquals(new Object[][] { { "a" }, { null }, { 3 }, { 'd' }, { 5L } }, Arrays.ff.reshape(values, 1));
            assertArrayEquals(new Object[][] { { "a", null }, { 3, 'd' }, { 5L } }, Arrays.ff.reshape(values, 2));
            assertArrayEquals(new Object[][] { { "a", null }, { 3, 'd' } }, Arrays.ff.reshape(new Object[] { "a", null, 3, 'd' }, 2));
            assertArrayEquals(new Object[][] { { "a", null, 3 }, { 'd', 5L } }, Arrays.ff.reshape(values, 3));
            assertSame(Arrays.fff.reshape(new Object[0], 1, 1), Arrays.ff.reshape(new Object[0][], 1));

            final Object[][][] cube = Arrays.fff.reshape(values, 2, 1);
            assertSame(Object[][][].class, cube.getClass());
            assertArrayEquals(new Object[][][] { { { "a" }, { null } }, { { 3 }, { 'd' } }, { { 5L } } }, cube);
            assertArrayEquals(new Object[][][] { { { "a", null }, { 3, 'd' } }, { { 5L } } }, Arrays.fff.reshape(values, 2, 2));
            assertArrayEquals(new Object[][][] { single }, Arrays.fff.reshape(values, 2, Integer.MAX_VALUE));
            assertArrayEquals(new Object[][][] { { { 1, 2 }, { 3, 4 } }, { { 5, 6 }, { 7 } } }, Arrays.fff.reshape(new Object[] { 1, 2, 3, 4, 5, 6, 7 }, 2, 2));
            cube[0][0][0] = 42;
            assertEquals("a", values[0]);

            final String[] stringValues = { "a", null, "b", "c", "d" };
            assertArrayEquals(new String[0][], Arrays.ff.reshape(new String[0], 2));
            final String[][] singleStringRow = Arrays.ff.reshape(stringValues, stringValues.length);
            assertNotSame(stringValues, singleStringRow[0]);
            assertArrayEquals(stringValues, singleStringRow[0]);
            assertArrayEquals(new String[][] { { "a" }, { null }, { "b" }, { "c" }, { "d" } }, Arrays.ff.reshape(stringValues, 1));
            assertArrayEquals(new String[][] { { "a", null }, { "b", "c" } }, Arrays.ff.reshape(new String[] { "a", null, "b", "c" }, 2));
            assertArrayEquals(new String[][] { { "a", null }, { "b", "c" }, { "d" } }, Arrays.ff.reshape(stringValues, 2));
            assertArrayEquals(new String[][] { { "a", null, "b" }, { "c", "d" } }, Arrays.ff.reshape(stringValues, 3));

            final String[][][] strings = Arrays.fff.reshape(stringValues, 2, 1);
            assertSame(String[][][].class, strings.getClass());
            assertArrayEquals(new String[][][] { { { "a" }, { null } }, { { "b" }, { "c" } }, { { "d" } } }, strings);
        }

        @Test
        void ffReshapeKeepsTheInputRuntimeComponentType() {
            final Number[] src = new Integer[] { 1, 2, 3 };
            final Number[][] resh = Arrays.ff.reshape(src, 2);

            assertEquals(Integer.class, resh.getClass().getComponentType().getComponentType());
            assertThrows(ArrayStoreException.class, () -> resh[0][0] = Double.valueOf(1.5));
        }

        @Test
        void reshapeObjectVectorsIntoRowsWithPartialTails() {
            // Test partial tail
            final Integer[] array = { 1, 2, 3, 4, 5, 6, 7 };
            final Integer[][] reshaped = ff.reshape(array, 3);
            assertEquals(3, reshaped.length);
            assertArrayEquals(new Integer[] { 1, 2, 3 }, reshaped[0]);
            assertArrayEquals(new Integer[] { 4, 5, 6 }, reshaped[1]);
            assertArrayEquals(new Integer[] { 7 }, reshaped[2]);

            // Test exact division
            final Integer[] array2 = { 1, 2, 3, 4, 5, 6 };
            final Integer[][] reshaped2 = ff.reshape(array2, 2);
            assertEquals(3, reshaped2.length);
            assertArrayEquals(new Integer[] { 1, 2 }, reshaped2[0]);
            assertArrayEquals(new Integer[] { 3, 4 }, reshaped2[1]);
            assertArrayEquals(new Integer[] { 5, 6 }, reshaped2[2]);

            // Test single column
            final Integer[] array3 = { 1, 2, 3 };
            final Integer[][] reshaped3 = ff.reshape(array3, 1);
            assertEquals(3, reshaped3.length);
            assertArrayEquals(new Integer[] { 1 }, reshaped3[0]);
            assertArrayEquals(new Integer[] { 2 }, reshaped3[1]);
            assertArrayEquals(new Integer[] { 3 }, reshaped3[2]);

            // Test with columns equal to array length
            final Integer[][] reshaped4 = ff.reshape(array3, 3);
            assertEquals(1, reshaped4.length);
            assertArrayEquals(new Integer[] { 1, 2, 3 }, reshaped4[0]);

            // Test with empty array
            final Integer[] emptyArray = {};
            assertEquals(0, ff.reshape(emptyArray, 1).length);
            assertEquals(0, ff.reshape(emptyArray, 3).length);

            // Test invalid arguments
            assertThrows(IllegalArgumentException.class, () -> ff.reshape(array, 0));
            assertThrows(IllegalArgumentException.class, () -> ff.reshape(array, -1));
            assertThrows(IllegalArgumentException.class, () -> ff.reshape(array, Integer.MIN_VALUE));
            assertThrows(IllegalArgumentException.class, () -> ff.reshape((String[]) null, 2));
        }

        @Test
        void fffReshapeDimensionProductMayExceedIntegerMaxValue() {
            final String[][][] objects = fff.reshape(new String[] { "value" }, 50_000, 50_000);
            assertEquals(String[][][].class, objects.getClass());
            assertEquals(1, objects.length);
            assertEquals(1, objects[0].length);
            assertArrayEquals(new String[] { "value" }, objects[0][0]);
        }

        @Test
        void reshapeObjectVectorsIntoFullAndPartialPlanes() {
            // Test basic reshape
            final Integer[] flat = { 1, 2, 3, 4, 5, 6, 7, 8 };
            final Integer[][][] reshaped = fff.reshape(flat, 2, 2);
            assertArrayEquals(new Integer[][][] { { { 1, 2 }, { 3, 4 } }, { { 5, 6 }, { 7, 8 } } }, reshaped);

            // Test with uneven division
            final Integer[] flat2 = { 1, 2, 3, 4, 5 };
            final Integer[][][] reshaped2 = fff.reshape(flat2, 2, 2);
            assertArrayEquals(new Integer[][][] { { { 1, 2 }, { 3, 4 } }, { { 5 } } }, reshaped2);

            // Test with empty array
            final Integer[] emptyFlat = new Integer[0];
            assertEquals(0, fff.reshape(emptyFlat, 1, 1).length);
            assertEquals(0, fff.reshape(emptyFlat, 2, 2).length);

            // Test with invalid arguments
            assertThrows(IllegalArgumentException.class, () -> fff.reshape(flat, 0, 2));
            assertThrows(IllegalArgumentException.class, () -> fff.reshape(flat, 2, 0));
            assertThrows(IllegalArgumentException.class, () -> fff.reshape(flat, -1, 2));
            assertThrows(IllegalArgumentException.class, () -> fff.reshape(flat, 2, -1));
            assertThrows(IllegalArgumentException.class, () -> fff.reshape(flat, Integer.MIN_VALUE, 2));
            assertThrows(IllegalArgumentException.class, () -> fff.reshape(flat, 2, Integer.MIN_VALUE));
            assertThrows(IllegalArgumentException.class, () -> fff.reshape(null, 2, 2));
        }

        @Test
        void reshape2DAnd3DMaxValueAndBoundaryCasesForObjectsAndPartialBlocks() {
            assertArrayEquals(new String[][] { { "a", "b" } }, ff.reshape(new String[] { "a", "b" }, Integer.MAX_VALUE));
            assertEquals(0, ff.reshape(new String[0], Integer.MAX_VALUE).length);

            assertArrayEquals(new int[][][] { { { 1, 2 }, { 3, 4 }, { 5 } } }, Arrays.reshape(new int[] { 1, 2, 3, 4, 5 }, Integer.MAX_VALUE, 2));
            assertArrayEquals(new int[][][] { { { 1, 2, 3, 4, 5 } } }, Arrays.reshape(new int[] { 1, 2, 3, 4, 5 }, 2, Integer.MAX_VALUE));
            assertArrayEquals(new String[][][] { { { "a", "b" }, { "c" } } }, fff.reshape(new String[] { "a", "b", "c" }, Integer.MAX_VALUE, 2));
            assertArrayEquals(new String[][][] { { { "a", "b", "c" } } }, fff.reshape(new String[] { "a", "b", "c" }, Integer.MAX_VALUE, Integer.MAX_VALUE));
            assertEquals(0, fff.reshape(new String[0], Integer.MAX_VALUE, Integer.MAX_VALUE).length);

            assertArrayEquals(new String[][][] { { { "1", "2" }, { "3", "4" } }, { { "5", "6" }, { "7" } } },
                    fff.reshape(new String[] { "1", "2", "3", "4", "5", "6", "7" }, 2, 2));
        }
    }

    @Nested
    class FlattenTests {

        @ParameterizedTest(name = "{0}: 2D and 3D flatten in order")
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#primitiveTypes")
        void flattenConcatenatesRowsAndPlanesInOrder(final Class<?> type) throws Throwable {
            final Method flatten2D = arrayMethod("flatten", type, 2, 1);
            final Method flatten3D = arrayMethod("flatten", type, 3, 1);

            // 2D ragged, mixed null/empty, single zero/false element, and empty/null cases
            final Object ragged2D = nestedArray(type, 2, primitiveArray(type, 1, 2), primitiveArray(type, 3, 4, 5), primitiveArray(type, 6));
            assertTrue(java.util.Objects.deepEquals(primitiveArray(type, 1, 2, 3, 4, 5, 6), invokeArrayMethod(flatten2D, ragged2D)));

            final Object sparse2D = nestedArray(type, 2, primitiveArray(type, 1, 2), null, primitiveArray(type), primitiveArray(type, 3));
            assertTrue(java.util.Objects.deepEquals(primitiveArray(type, 1, 2, 3), invokeArrayMethod(flatten2D, sparse2D)));

            final Object single2D = nestedArray(type, 2, primitiveArray(type, 0));
            assertTrue(java.util.Objects.deepEquals(primitiveArray(type, 0), invokeArrayMethod(flatten2D, single2D)));

            for (final Object empty2D : new Object[] { null, nestedArray(type, 2), nestedArray(type, 2, null, primitiveArray(type), null) }) {
                final Object flat = invokeArrayMethod(flatten2D, empty2D);
                assertEquals(arrayType(type, 1), flat.getClass());
                assertEquals(0, java.lang.reflect.Array.getLength(flat));
            }

            // 3D ragged, mixed null/empty planes & rows, single zero/false element, and empty/null cases
            final Object ragged3D = nestedArray(type, 3, nestedArray(type, 2, primitiveArray(type, 1, 2), primitiveArray(type, 3)),
                    nestedArray(type, 2, primitiveArray(type, 4, 5)));
            assertTrue(java.util.Objects.deepEquals(primitiveArray(type, 1, 2, 3, 4, 5), invokeArrayMethod(flatten3D, ragged3D)));

            final Object sparse3D = nestedArray(type, 3, nestedArray(type, 2, null, primitiveArray(type, 1)),
                    nestedArray(type, 2, primitiveArray(type, 2), primitiveArray(type)), null, nestedArray(type, 2));
            assertTrue(java.util.Objects.deepEquals(primitiveArray(type, 1, 2), invokeArrayMethod(flatten3D, sparse3D)));

            final Object single3D = nestedArray(type, 3, nestedArray(type, 2, primitiveArray(type, 0)));
            assertTrue(java.util.Objects.deepEquals(primitiveArray(type, 0), invokeArrayMethod(flatten3D, single3D)));

            final Object emptyRows = nestedArray(type, 2, null, primitiveArray(type));
            for (final Object empty3D : new Object[] { null, nestedArray(type, 3), nestedArray(type, 3, null, nestedArray(type, 2), emptyRows) }) {
                final Object flat = invokeArrayMethod(flatten3D, empty3D);
                assertEquals(arrayType(type, 1), flat.getClass());
                assertEquals(0, java.lang.reflect.Array.getLength(flat));
            }
        }

        @ParameterizedTest
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#primitiveTypes")
        void flattenRepeatsSparsePlanesAcrossGapsAndResetsTheCopyRange(final Class<?> type) throws Throwable {
            final Object first = nestedArray(type, 2, primitiveArray(type, 1, 2), null, primitiveArray(type), primitiveArray(type, 3));
            final Object second = nestedArray(type, 2, primitiveArray(type, 4));
            final Object empty = nestedArray(type, 2, null, primitiveArray(type));
            final Object cube = nestedArray(type, 3, first, null, nestedArray(type, 2), first, first, empty, empty, second, second, first);
            final Object result = invokeArrayMethod(arrayMethod("flatten", type, 3, 1), cube);
            final Object expected = primitiveArray(type, 1, 2, 3, 1, 2, 3, 1, 2, 3, 4, 4, 1, 2, 3);

            assertTrue(java.util.Objects.deepEquals(expected, result));
        }

        @ParameterizedTest
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#primitiveTypes")
        void flattenFillsBothHalvesWhenACubeHoldsTheSamePlaneTwice(final Class<?> type) throws Throwable {
            final Object plane = nestedArray(type, 2, primitiveArray(type, 1, 2), null, primitiveArray(type, 3));
            final Object result = invokeArrayMethod(arrayMethod("flatten", type, 3, 1), nestedArray(type, 3, plane, plane));

            assertTrue(java.util.Objects.deepEquals(primitiveArray(type, 1, 2, 3, 1, 2, 3), result));
        }

        @ParameterizedTest
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#primitiveTypes")
        void flattenRepeatsSmallPlanesForEveryRunLength(final Class<?> type) throws Throwable {
            final Object plane = nestedArray(type, 2, primitiveArray(type, 1, 2), null, primitiveArray(type, 3));
            final Object other = nestedArray(type, 2, primitiveArray(type, 4));

            // A run is filled by copying a growing part of the output, so include lengths
            // that end with a full copy and lengths that end with a partial one.
            for (int run = 1; run <= 9; run++) {
                final Object[] planes = new Object[run + 2];
                java.util.Arrays.fill(planes, plane);
                planes[0] = other;
                planes[run + 1] = other;

                final int[] expected = new int[3 * run + 2];
                java.util.Arrays.setAll(expected, i -> (i + 2) % 3 + 1);
                expected[0] = 4;
                expected[expected.length - 1] = 4;

                final Object result = invokeArrayMethod(arrayMethod("flatten", type, 3, 1), nestedArray(type, 3, planes));
                assertTrue(java.util.Objects.deepEquals(primitiveArray(type, expected), result), type + " run of " + run);
            }
        }

        @ParameterizedTest
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#primitiveTypes")
        void flattenCountsSmallPlanesBeforeTheFirstLargeOne(final Class<?> type) throws Throwable {
            // The first plane with 64 or more rows hands the rest of the cube to the shared
            // flatten code, which must add to the count already taken from the small planes.
            final Object small = nestedArray(type, 2, primitiveArray(type, 1, 2), null, primitiveArray(type, 4));
            final Object[] large = (Object[]) nestedArray(type, 2, new Object[64]);
            large[0] = primitiveArray(type, 3);
            large[63] = primitiveArray(type, 5, 6);
            final Object cube = nestedArray(type, 3, small, null, large, large, small);
            final Object result = invokeArrayMethod(arrayMethod("flatten", type, 3, 1), cube);

            assertTrue(java.util.Objects.deepEquals(primitiveArray(type, 1, 2, 4, 3, 5, 6, 3, 5, 6, 1, 2, 4), result));
        }

        @ParameterizedTest
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#primitiveTypes")
        void primitiveFlattenPreservesEmptyResultIdentityAndSparseShapes(final Class<?> type) throws Exception {
            final Object emptyRow = newArray(type, 0);
            final Object emptyMatrix = newArray(emptyRow.getClass(), 3);
            java.lang.reflect.Array.set(emptyMatrix, 1, emptyRow);
            final Object emptyCube = newArray(emptyMatrix.getClass(), 4);
            java.lang.reflect.Array.set(emptyCube, 1, newArray(emptyRow.getClass(), 0));
            java.lang.reflect.Array.set(emptyCube, 2, emptyMatrix);

            for (final Object input : new Object[] { emptyMatrix, emptyCube }) {
                final Method flatten = Arrays.class.getMethod("flatten", input.getClass());
                final Object result = flatten.invoke(null, input);
                assertEquals(emptyRow.getClass(), result.getClass());
                assertEquals(0, java.lang.reflect.Array.getLength(result));
                assertNotSame(emptyRow, result);
                assertSame(result, flatten.invoke(null, input));
                assertSame(result, flatten.invoke(null, (Object) null));
            }

            final Object row = newArray(type, 1);
            java.lang.reflect.Array.set(emptyMatrix, 2, row);

            for (final Object input : new Object[] { emptyMatrix, emptyCube }) {
                final Method flatten = Arrays.class.getMethod("flatten", input.getClass());
                final Object result = flatten.invoke(null, input);
                assertEquals(row.getClass(), result.getClass());
                assertEquals(1, java.lang.reflect.Array.getLength(result));
                assertEquals(java.lang.reflect.Array.get(row, 0), java.lang.reflect.Array.get(result, 0));
                assertNotSame(row, result);
                assertNotSame(result, flatten.invoke(null, input));
            }
        }

        @ParameterizedTest(name = "{0} overflow in one grid or across two planes")
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#primitiveTypes")
        void flattenRejectsOverflowInOneGridOrAcrossTwoPlanes(final Class<?> componentType) throws Exception {
            final Object sharedRow = java.lang.reflect.Array.newInstance(componentType, 1 << 16);

            // 2D: 2^15 + 2 rows of 2^16 elements = 2^31 + 2^17 elements.
            final Object[] aliased2D = (Object[]) java.lang.reflect.Array.newInstance(sharedRow.getClass(), (1 << 15) + 2);
            java.util.Arrays.fill(aliased2D, sharedRow);
            assertFlattenOverflows(aliased2D, componentType + "[][]");

            // 3D: two planes of 2^14 + 1 rows each; either plane alone (2^30 + 2^16 elements) fits, both together do not.
            final Object[] halfPlane = (Object[]) java.lang.reflect.Array.newInstance(sharedRow.getClass(), (1 << 14) + 1);
            java.util.Arrays.fill(halfPlane, sharedRow);
            final Object[] split3D = (Object[]) java.lang.reflect.Array.newInstance(halfPlane.getClass(), 2);
            split3D[0] = halfPlane;
            split3D[1] = halfPlane;
            assertFlattenOverflows(split3D, componentType + "[][][]");
        }

        @ParameterizedTest(name = "{0} overflow across many small planes")
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#primitiveTypes")
        void flattenRejectsOverflowAcrossManySmallPlanes(final Class<?> componentType) throws Exception {
            final Object sharedRow = newArray(componentType, 1 << 16);
            final Object[] plane = (Object[]) newArray(sharedRow.getClass(), 63);
            java.util.Arrays.fill(plane, sharedRow);

            // 521 planes of 63 * 2^16 elements hold 2,151,088,128 elements. One plane fewer would still fit in an int.
            final Object[] cube = (Object[]) newArray(plane.getClass(), 521);
            java.util.Arrays.fill(cube, plane);
            assertFlattenOverflows(cube, componentType + "[][][]");
        }

        private void assertFlattenOverflows(final Object array, final String description) throws Exception {
            final Method flatten = Arrays.class.getMethod("flatten", array.getClass());
            final java.lang.reflect.InvocationTargetException e = assertThrows(java.lang.reflect.InvocationTargetException.class,
                    () -> flatten.invoke(null, array), description);
            assertInstanceOf(ArithmeticException.class, e.getCause(), description);
        }

        @Test
        void flattenRejectsOverflowForObjectGridsAndCubes() {
            final String[] sharedObjRow = new String[1 << 16];
            final String[][] aliasedObj2D = new String[(1 << 15) + 2][];
            java.util.Arrays.fill(aliasedObj2D, sharedObjRow);
            assertThrows(ArithmeticException.class, () -> Arrays.ff.flatten(aliasedObj2D));

            final String[][][] aliasedObj3D = { aliasedObj2D };
            assertThrows(ArithmeticException.class, () -> Arrays.fff.flatten(aliasedObj3D));

            // 3D object arrays: two planes that each fit below Integer.MAX_VALUE but exceed it together (catches a per-plane counter).
            final String[][] halfObjPlane = new String[(1 << 14) + 1][];
            java.util.Arrays.fill(halfObjPlane, sharedObjRow);
            assertThrows(ArithmeticException.class, () -> Arrays.fff.flatten(new String[][][] { halfObjPlane, halfObjPlane }));
        }

        @Test
        void flattenCountsAllEntriesInABooleanCheckerboard() {
            final boolean[][] largeNested = new boolean[100][100];
            for (int i = 0; i < 100; i++) {
                for (int j = 0; j < 100; j++) {
                    largeNested[i][j] = (i + j) % 2 == 0;
                }
            }
            final boolean[] largeFlattened = Arrays.flatten(largeNested);
            assertEquals(10000, largeFlattened.length);
        }

        @ParameterizedTest
        @ValueSource(ints = { 2, 3, 4, 7, 8, 9, 31, 32, 33 })
        void flattenCopiesWholeAndPartialBatchesAcrossGaps(final int repeats) {
            final int[][] plane = new int[4096][];
            plane[0] = new int[] { 1, 2 };
            plane[4095] = new int[] { 3 };
            final int[][][] cube = new int[repeats + 6][][];
            cube[0] = new int[][] { { 8 } };
            cube[1] = plane;
            cube[3] = new int[0][];
            java.util.Arrays.fill(cube, 4, 4 + repeats, plane);
            cube[4 + repeats] = new int[][] { { 9 } };
            cube[5 + repeats] = plane;

            final int[] expected = new int[3 * (repeats + 2) + 2];
            expected[0] = 8;
            for (int i = 1; i < expected.length - 4; i++) {
                expected[i] = (i - 1) % 3 + 1;
            }
            System.arraycopy(new int[] { 9, 1, 2, 3 }, 0, expected, expected.length - 4, 4);
            assertArrayEquals(expected, Arrays.flatten(cube));
        }

        @Test
        void flattenReusesOnlyCompletedRangesOfLargeInterleavedPlanes() {
            final int[][] first = new int[4096][];
            final int[][] empty = new int[first.length][];
            final int[][] second = new int[first.length][];
            first[0] = new int[] { 1, 2 };
            first[first.length - 1] = new int[] { 3 };
            second[7] = new int[] { 4 };
            // An empty plane and the plane after it can have the same starting offset.
            // A nonconsecutive repeat can also be followed immediately by a consecutive one.
            final int[][][] cube = { first, empty, second, first, second, null, second, empty, first, first };
            final int[] flat = Arrays.flatten(cube);
            assertArrayEquals(new int[] { 1, 2, 3, 4, 1, 2, 3, 4, 4, 1, 2, 3, 1, 2, 3 }, flat);

            flat[0] = -1;
            assertEquals(1, flat[4]);
            assertEquals(1, first[0][0]);
            first[0][0] = 5;
            assertArrayEquals(new int[] { 5, 2, 3, 4, 5, 2, 3, 4, 4, 5, 2, 3, 5, 2, 3 }, Arrays.flatten(cube));
        }

        @Test
        void flattenCopiesTheInitialRunBeforeReusingItsValues() {
            // The sizing pass sees the whole run before the first copy. Reuse must start
            // with the first completed range, even when another plane separates later visits.
            final int[][] plane = new int[4096][];
            plane[0] = new int[] { 1, 2 };
            plane[plane.length - 1] = new int[] { 3 };
            final int[][][] cube = { plane, plane, null, plane, { { 4 } }, plane };
            assertArrayEquals(new int[] { 1, 2, 3, 1, 2, 3, 1, 2, 3, 4, 1, 2, 3 }, Arrays.flatten(cube));
        }

        @Test
        void flattenSkipsInterleavedEmptyPlanesAtTheSameOffset() {
            // Over four billion logical row positions precede the only value. Revisiting an
            // empty range at its original offset must not trigger another scan of the plane.
            final int[][] left = new int[1 << 16][];
            final int[][] right = new int[left.length][];
            right[0] = new int[0];
            final int[][][] cube = new int[left.length + 1][][];
            java.util.Arrays.setAll(cube, i -> (i & 1) == 0 ? left : right);
            cube[cube.length - 1] = new int[][] { { 42 } };
            assertArrayEquals(new int[] { 42 }, Arrays.flatten(cube));
        }

        @Test
        void flattenHandlesLargeLogicalShapesWithFewPhysicalRows() {
            // An aliased sparse plane represents over four billion row positions with just two small reference arrays.
            final int[][] plane = new int[1 << 16][];
            final int[][][] cube = new int[1 << 16][][];
            java.util.Arrays.fill(cube, plane);
            assertEquals(0, Arrays.flatten(cube).length);

            plane[plane.length - 1] = new int[] { 7 };
            final int[] flat = Arrays.flatten(cube);
            assertEquals(cube.length, flat.length);
            assertTrue(java.util.Arrays.stream(flat).allMatch(value -> value == 7));

            plane[0] = new int[1 << 15];
            assertThrows(ArithmeticException.class, () -> Arrays.flatten(cube));
        }

        @Test
        void flattenReturnsIndependentCopy() {
            final int[][] a = { { 1, 2, 3 }, { 4, 5 }, { 6 } };
            final int[] flat = Arrays.flatten(a);
            java.util.Arrays.fill(flat, 999);
            // Mutating the flattened result must not affect the source structure.
            assertArrayEquals(new int[] { 1, 2, 3 }, a[0]);
            assertArrayEquals(new int[] { 4, 5 }, a[1]);
            assertArrayEquals(new int[] { 6 }, a[2]);
        }

        @Test
        void floatingPointFlattenPreservesNaNAndSignedZero() {
            final float[][] floatGrid = { { 1.0f, Float.NaN }, { -0.0f, 4.0f } };
            final float[] flatFloat = Arrays.flatten(floatGrid);
            assertEquals(4, flatFloat.length);
            assertEquals(1.0f, flatFloat[0], 0.0f);
            assertTrue(Float.isNaN(flatFloat[1]));
            assertEquals(Float.floatToRawIntBits(-0.0f), Float.floatToRawIntBits(flatFloat[2]));
            assertEquals(4.0f, flatFloat[3], 0.0f);

            final double[][][] doubleCube = { { { Double.NaN, -0.0d } }, { { 2.5d } } };
            final double[] flatDouble = Arrays.flatten(doubleCube);
            assertEquals(3, flatDouble.length);
            assertTrue(Double.isNaN(flatDouble[0]));
            assertEquals(Double.doubleToRawLongBits(-0.0d), Double.doubleToRawLongBits(flatDouble[1]));
            assertEquals(2.5d, flatDouble[2], 0.0d);
        }

        @Test
        void wideInputKeepsTheWideComponentType() {
            final Object[][] wide = new Object[][] { { 1 }, { 2 } };
            final Object[] flat = Arrays.ff.flatten(wide);

            assertEquals(Object.class, flat.getClass().getComponentType());
            assertDoesNotThrow(() -> flat[0] = Double.valueOf(1.5));
        }

        @Test
        void ffFlattenKeepsTheInputRuntimeComponentType() {
            final Number[][] grid = new Integer[][] { { 1 }, { 2 } };
            final Number[] flat = Arrays.ff.flatten(grid);

            assertEquals(Integer.class, flat.getClass().getComponentType(), "narrower than the declared Number[]");
            assertArrayEquals(new Integer[] { 1, 2 }, flat);
            assertThrows(ArrayStoreException.class, () -> flat[0] = Double.valueOf(1.5));
        }

        @Test
        void flattenObjectRowsSkipsNullAndEmptyRows() {
            // Test normal flatten
            final Integer[][] array = { { 1, 2 }, { 3, 4, 5 }, { 6 } };
            assertArrayEquals(new Integer[] { 1, 2, 3, 4, 5, 6 }, ff.flatten(array));

            // Test mixed null and empty sub-arrays
            final Integer[][] mixed = { { 1, 2 }, null, {}, { 3, 4, 5 }, { 6 } };
            assertArrayEquals(new Integer[] { 1, 2, 3, 4, 5, 6 }, ff.flatten(mixed));

            // Test empty and all-null arrays
            assertArrayEquals(new Integer[] {}, ff.flatten(new Integer[][] {}));
            assertArrayEquals(new Integer[] {}, ff.flatten(new Integer[][] { null, null, null }));

            // Test String array
            final String[][] stringArray = { { "a", "b" }, { "c", "d", "e" } };
            assertArrayEquals(new String[] { "a", "b", "c", "d", "e" }, ff.flatten(stringArray));
        }

        @Test
        void genericEmptyFlattenPreservesRuntimeTypesAndSharesEmptyArrays() {
            final Value[][] matrix = { null, new Value[0] };
            final Value[][][] cube = { null, new Value[0][], matrix };
            final Value[] flatMatrix = Arrays.ff.flatten(matrix);
            final Value[] flatCube = Arrays.fff.flatten(cube);
            assertEquals(Value[].class, flatMatrix.getClass());
            assertEquals(Value[].class, flatCube.getClass());
            assertEquals(0, flatMatrix.length);
            assertEquals(0, flatCube.length);
            assertNotSame(matrix[1], flatMatrix);
            assertSame(flatMatrix, Arrays.ff.flatten(matrix));
            assertSame(flatCube, Arrays.fff.flatten(cube));
            assertSame(flatMatrix, flatCube);
            assertEquals(String[].class, Arrays.ff.flatten(new String[][] { null, {} }).getClass());
            assertEquals(String[].class, Arrays.fff.flatten(new String[][][] { null, { null, {} } }).getClass());
            assertThrows(IllegalArgumentException.class, () -> Arrays.ff.flatten((Object[][]) null));
            assertThrows(IllegalArgumentException.class, () -> Arrays.fff.flatten((Object[][][]) null));
        }

        @Test
        void genericFlattenPreservesArrayValuedElementTypes() {
            final int[][][] matrix = { null, new int[0][] };
            final int[][][][] cube = { null, matrix };
            final int[][] flatMatrix = Arrays.ff.flatten(matrix);
            final int[][] flatCube = Arrays.fff.flatten(cube);
            assertEquals(int[][].class, flatMatrix.getClass());
            assertEquals(int[][].class, flatCube.getClass());
            assertEquals(0, flatMatrix.length);
            assertEquals(0, flatCube.length);
            assertSame(flatMatrix, Arrays.ff.flatten(matrix));
            assertSame(flatCube, Arrays.fff.flatten(cube));
            assertSame(flatMatrix, flatCube);

            final int[] element = { 7 };
            matrix[1] = new int[][] { element };
            assertSame(element, Arrays.ff.flatten(matrix)[0]);
            assertSame(element, Arrays.fff.flatten(cube)[0]);
        }

        @Test
        void fffFlattenSamePlaneTwiceFillsBothHalves() {
            final Integer[][] plane = { { 1, 2 }, null, { 3 } };
            assertArrayEquals(new Integer[] { 1, 2, 3, 1, 2, 3 }, Arrays.fff.flatten(new Integer[][][] { plane, plane }));
        }

        @Test
        void flattenObjectCubesInPlaneAndRowOrder() {
            // Test basic flatten
            final Integer[][][] cube = { { { 1, 2 } }, { { 3 } }, { { 4, 5, 6 } } };
            final Integer[] flat = fff.flatten(cube);
            assertEquals(Integer.class, flat.getClass().getComponentType());
            assertArrayEquals(new Integer[] { 1, 2, 3, 4, 5, 6 }, flat);

            // Test jagged cube with nulls and empty sub-arrays at all levels
            final Integer[][][] jagged = { { { 1, 2 }, null, { 3 } }, null, {}, { {}, { 4, 5 } } };
            assertArrayEquals(new Integer[] { 1, 2, 3, 4, 5 }, fff.flatten(jagged));

            // Test empty and all null/empty cubes
            assertEquals(0, fff.flatten(new Integer[0][][]).length);
            assertEquals(0, fff.flatten(new Integer[][][] { null, { null, {} }, { {} } }).length);
        }

        @Test
        void flattenBatchedPlanesKeepsTheRuntimeComponentTypeWhenWidened() {
            final Integer[][] plane = { { 1000, null }, null, { 2000 } };
            final Number[][][] cube = new Integer[][][] { plane, plane, plane, plane, plane, null, { { 3000 } } };
            final Number[] flat = fff.flatten(cube);

            assertEquals(Integer[].class, flat.getClass());
            assertEquals(16, flat.length);
            for (int i = 0; i < 15; i += 3) {
                assertSame(plane[0][0], flat[i]);
                assertSame(plane[0][1], flat[i + 1]);
                assertSame(plane[2][0], flat[i + 2]);
            }
            assertEquals(3000, flat[15]);
        }

        @Test
        void flattenRepeatsObjectReferencesWithoutLosingRuntimeType() {
            final int[] element = { 42 };
            final int[][][] plane = { null, { element, null } };
            final int[][][][] cube = { plane, {}, null, plane, plane };
            final Object[][][] widened = cube;
            final Object[] flat = fff.flatten(widened);

            assertEquals(int[][].class, flat.getClass());
            assertEquals(6, flat.length);
            for (int i = 0; i < flat.length; i += 2) {
                assertSame(element, flat[i]);
                assertNull(flat[i + 1]);
            }
        }

        @Test
        void flattenTwoLargeSparsePlanesPreservesBoundaryRowsAndNulls() {
            final Integer[][] first = new Integer[4096][];
            final Integer[][] second = new Integer[8192][];
            first[first.length - 1] = new Integer[] { 1, null };
            second[0] = new Integer[] { 2 };
            second[second.length - 1] = new Integer[] { 3, 4 };
            final Integer[][][] cube = { first, second };
            assertEquals(5L, fff.totalElementCount(cube));
            assertArrayEquals(new Integer[] { 1, null, 2, 3, 4 }, fff.flatten(cube));
        }

        @Test
        void flattenInterleavedArrayElementsPreservesTheirIdentityAndRuntimeType() {
            final int[] element = { 7 };
            final int[][][] plane = new int[4096][][];
            plane[plane.length - 1] = new int[][] { element, null };
            final int[][][] other = { { { 9 } } };
            final Object[][][] cube = new int[][][][] { other, plane, other, plane, plane };

            final Object[] flat = fff.flatten(cube);
            assertEquals(int[][].class, flat.getClass());
            assertEquals(8, flat.length);
            assertSame(other[0][0], flat[0]);
            assertSame(other[0][0], flat[3]);
            for (final int index : new int[] { 1, 4, 6 }) {
                assertSame(element, flat[index]);
                assertNull(flat[index + 1]);
            }
        }

        @Test
        void flattenRevisitsManyDistinctSparsePlanesInInputOrder() {
            // Recycle entries during both sizing and copying. A stale offset would duplicate
            // a different plane's element even though the total length would still be correct.
            final int distinct = 80;
            final Integer[][][] cube = new Integer[distinct * 2][][];
            for (int i = 0; i < distinct; i++) {
                final Integer[][] plane = new Integer[4096][];
                plane[plane.length - i - 1] = new Integer[] { i };
                cube[i] = plane;
                cube[i + distinct] = plane;
            }

            final Integer[] expected = new Integer[cube.length];
            java.util.Arrays.setAll(expected, i -> i % distinct);
            assertArrayEquals(expected, fff.flatten(cube));
        }

        @ParameterizedTest(name = "{0}: single-row 2D and two-plane / large-empty 3D flatten fast paths")
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#primitiveTypes")
        void primitiveFlattenCoversSingleRowTwoPlaneAndEmptyLargePlanePaths(final Class<?> type) throws Throwable {
            final Method flatten2D = arrayMethod("flatten", type, 2, 1);
            final Method flatten3D = arrayMethod("flatten", type, 3, 1);
            final Object empty1D = primitiveArray(type);
            final Object singleRow = primitiveArray(type, 1);
            final Object emptyPlane = nestedArray(type, 2);
            final Object populatedPlane = nestedArray(type, 2, singleRow);

            // 2D single-row empty/null fast path
            assertEquals(0, java.lang.reflect.Array.getLength(invokeArrayMethod(flatten2D, nestedArray(type, 2, (Object) null))));
            assertEquals(0, java.lang.reflect.Array.getLength(invokeArrayMethod(flatten2D, nestedArray(type, 2, empty1D))));

            // 3D two-plane fast path: all-empty, first-empty, second-empty, and aliased planes
            assertEquals(0, java.lang.reflect.Array.getLength(invokeArrayMethod(flatten3D, nestedArray(type, 3, null, emptyPlane))));
            assertEquals(0, java.lang.reflect.Array.getLength(invokeArrayMethod(flatten3D, nestedArray(type, 3, emptyPlane, emptyPlane))));
            assertTrue(java.util.Objects.deepEquals(singleRow, invokeArrayMethod(flatten3D, nestedArray(type, 3, null, populatedPlane))));
            assertTrue(java.util.Objects.deepEquals(singleRow, invokeArrayMethod(flatten3D, nestedArray(type, 3, populatedPlane, null))));
            assertTrue(java.util.Objects.deepEquals(primitiveArray(type, 1, 1),
                    invokeArrayMethod(flatten3D, nestedArray(type, 3, populatedPlane, populatedPlane))));

            // 3D flattenPlanesFrom empty-result factory branch (large sparse plane with zero total elements)
            final Class<?> rowType = empty1D.getClass();
            final Object largeEmptyPlane = java.lang.reflect.Array.newInstance(rowType, 64);
            final Object largeEmptyCube = nestedArray(type, 3, largeEmptyPlane, null, largeEmptyPlane);
            assertEquals(0, java.lang.reflect.Array.getLength(invokeArrayMethod(flatten3D, largeEmptyCube)));
        }

        @Test
        void objectAndTypedFlattenCoverSingleRowTwoPlaneAndRepeatedObjectPlanePaths() {
            // Exact Object[][] fast paths in ff.flatten
            assertSame(CommonUtil.EMPTY_OBJECT_ARRAY, ff.flatten(new Object[0][]));
            assertSame(CommonUtil.EMPTY_OBJECT_ARRAY, ff.flatten(new Object[][] { null }));
            assertSame(CommonUtil.EMPTY_OBJECT_ARRAY, ff.flatten(new Object[][] { {} }));
            assertSame(CommonUtil.EMPTY_OBJECT_ARRAY, ff.flatten(new Object[][] { null, {} }));
            assertArrayEquals(new Object[] { "a", "b" }, ff.flatten(new Object[][] { { "a", "b" } }));
            assertArrayEquals(new String[0], ff.flatten(new String[][] { null }));

            // Exact Object[][][] and typed String[][][] fast paths in fff.flatten
            assertSame(CommonUtil.EMPTY_OBJECT_ARRAY, fff.flatten(new Object[0][][]));
            assertSame(CommonUtil.EMPTY_OBJECT_ARRAY, fff.flatten(new Object[][][] { null }));
            assertSame(CommonUtil.EMPTY_OBJECT_ARRAY, fff.flatten(new Object[][][] { { {} } }));
            assertSame(CommonUtil.EMPTY_OBJECT_ARRAY, fff.flatten(new Object[][][] { null, {} }));
            assertArrayEquals(new String[0], fff.flatten(new String[][][] { null }));
            assertArrayEquals(new String[0], fff.flatten(new String[][][] { { {} } }));
            assertArrayEquals(new Object[] { "a", "b" }, fff.flatten(new Object[][][] { { { "a" } }, { { "b" } } }));

            // flattenPlanesFrom with exact Object[][][] for both empty and populated large planes
            final Object[][] largeEmpty = new Object[64][];
            assertSame(CommonUtil.EMPTY_OBJECT_ARRAY, fff.flatten(new Object[][][] { largeEmpty, null, largeEmpty }));
            final Object[][] largePopulated = new Object[64][];
            largePopulated[0] = new Object[] { "x" };
            assertArrayEquals(new Object[] { "x", "x", "x" }, fff.flatten(new Object[][][] { largePopulated, largePopulated, largePopulated }));

            // Consecutive repeats + zero-element planes in small-plane Object[][][] flatten loop
            assertSame(CommonUtil.EMPTY_OBJECT_ARRAY, fff.flatten(new Object[][][] { null, {}, new Object[][] { {} } }));
            final Object[][] zeroElementPlane = { {} };
            final Object[][] smallPlane = { { "v" } };
            final Object[][] otherPlane = { { "w" } };
            assertArrayEquals(new Object[] { "v", "v", "w", "w" }, fff.flatten(new Object[][][] { smallPlane, smallPlane, otherPlane, otherPlane }));
            assertArrayEquals(new Object[] { "v", "v", "w" },
                    fff.flatten(new Object[][][] { zeroElementPlane, zeroElementPlane, smallPlane, smallPlane, otherPlane }));
            assertArrayEquals(new Object[] { "v", "v", "v", "w" }, fff.flatten(new Object[][][] { smallPlane, smallPlane, smallPlane, otherPlane }));
            assertArrayEquals(new Object[] { "v", "v", "v", "v" },
                    fff.flatten(new Object[][][] { zeroElementPlane, smallPlane, smallPlane, smallPlane, smallPlane }));
        }
    }

    @Nested
    class ShapeContractTests {

        @Test
        void flattenRecoversTheOriginalBooleanVectorAfterReshape() {
            final boolean[] original = { true, false, true, false, true, false };
            final boolean[][] reshaped = Arrays.reshape(original, 3);
            final boolean[] flattened = Arrays.flatten(reshaped);

            assertArrayEquals(original, flattened);
        }

        @Test
        void fffFlattenAndReshapeKeepTheInputRuntimeComponentType() {
            final Number[][][] cube = new Integer[][][] { { { 1 } } };
            assertEquals(Integer.class, Arrays.fff.flatten(cube).getClass().getComponentType());

            final Number[] src = new Integer[] { 1, 2, 3 };
            final Number[][][] resh = Arrays.fff.reshape(src, 2, 2);
            assertEquals(Integer.class, resh.getClass().getComponentType().getComponentType().getComponentType());
        }

        @Test
        void flattenReshape2DRoundTrips() {
            final java.util.Random r = new java.util.Random(20260516L);

            for (int it = 0; it < ITERATIONS; it++) {
                final int len = r.nextInt(200); // include 0 (empty)
                final int cols = 1 + r.nextInt(20);
                final int[] a = randomIntArray(r, len);
                final int[] snapshot = a.clone();

                final int[][] reshaped = Arrays.reshape(a, cols);
                assertArrayEquals(snapshot, a, "reshape must not mutate its input");
                assertArrayEquals(a, Arrays.flatten(reshaped), "flatten(reshape(a, cols)) must equal a for len=" + len + ", cols=" + cols);

                if (len > 0) {
                    final int fullRows = len / cols;
                    final int rem = len % cols;
                    final int expectedRows = fullRows + (rem == 0 ? 0 : 1);
                    assertEquals(expectedRows, reshaped.length, "row count");
                    for (int i = 0; i < fullRows; i++) {
                        assertEquals(cols, reshaped[i].length, "full rows must have exactly cols elements");
                    }
                    if (rem != 0) {
                        assertEquals(rem, reshaped[reshaped.length - 1].length, "last (partial) row length");
                    }
                }
            }
        }

        @Test
        void flattenReshape3DRoundTrips() {
            final java.util.Random r = new java.util.Random(987654321L);

            for (int it = 0; it < ITERATIONS; it++) {
                final int len = r.nextInt(200);
                final int rows = 1 + r.nextInt(8);
                final int cols = 1 + r.nextInt(8);
                final int[] a = randomIntArray(r, len);
                final int[] snapshot = a.clone();

                final int[][][] reshaped = Arrays.reshape(a, rows, cols);
                assertArrayEquals(snapshot, a, "3D reshape must not mutate its input");
                assertArrayEquals(a, Arrays.flatten(reshaped),
                        "flatten(reshape(a, rows, cols)) must equal a for len=" + len + ", rows=" + rows + ", cols=" + cols);

                // Total element count across all blocks/rows must equal len.
                long total = 0;
                for (final int[][] block : reshaped) {
                    for (final int[] row : block) {
                        total += row.length;
                    }
                }
                assertEquals(len, total, "reshaped element count");
            }
        }

        @Test
        void countFlattenAndMapPreserveTheOrderOfADenseCube() {
            int size = 10;
            Integer[][][] largeArr = new Integer[size][][];
            for (int i = 0; i < size; i++) {
                largeArr[i] = new Integer[size][];
                for (int j = 0; j < size; j++) {
                    largeArr[i][j] = new Integer[size];
                    for (int k = 0; k < size; k++) {
                        largeArr[i][j][k] = i * 100 + j * 10 + k;
                    }
                }
            }

            assertEquals(1000, fff.totalElementCount(largeArr));

            Integer[] flattened = fff.flatten(largeArr);
            assertEquals(1000, flattened.length);
            assertEquals(0, flattened[0]);
            assertEquals(999, flattened[999]);

            Integer[][][] doubled = fff.map(largeArr, n -> n * 2);
            assertEquals(0, doubled[0][0][0]);
            assertEquals(1998, doubled[9][9][9]);
        }
    }
}
