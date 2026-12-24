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
import static com.landawn.abacus.util.ArrayTestSupport.callback;
import static com.landawn.abacus.util.ArrayTestSupport.invokeArrayMethod;
import static com.landawn.abacus.util.ArrayTestSupport.nestedArray;
import static com.landawn.abacus.util.ArrayTestSupport.primitiveArray;
import static com.landawn.abacus.util.ArrayTestSupport.primitiveValue;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import com.landawn.abacus.util.Arrays.ff;
import com.landawn.abacus.util.Arrays.fff;

class ArraysMutationTest {

    @Nested
    class UpdateAllTests {

        @ParameterizedTest(name = "{0}, dimension {1}: updateAll skips empty input")
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#primitiveArrayCases")
        void updateAll_nullOrEmptyOuterArray_doesNotInvokeCallback(Class<?> elementType, int dimensions) throws Throwable {
            java.lang.reflect.Method method = arrayMethod("updateAll", elementType, dimensions, 2);
            int[] calls = { 0 };
            Object action = callback(method.getParameterTypes()[1], values -> {
                calls[0]++;
                return primitiveValue(elementType, 1);
            });
            for (Object input : new Object[] { null, java.lang.reflect.Array.newInstance(elementType, new int[dimensions]) }) {
                invokeArrayMethod(method, input, action);
            }
            assertEquals(0, calls[0]);
        }

        @Test
        void classJavadoc_updateAll() {
            // updateAll({1,2,3,4,5}, x -> x * x) => {1,4,9,16,25}
            int[] numbers = { 1, 2, 3, 4, 5 };
            Arrays.updateAll(numbers, x -> x * x);
            assertArrayEquals(new int[] { 1, 4, 9, 16, 25 }, numbers);
        }

        @Test
        void doubleUpdateAll_naN_behavior() throws Exception {
            double[] a = { 1.0, Double.NaN, -2.0 };
            Arrays.updateAll(a, x -> Math.abs(x));
            assertEquals(1.0, a[0], 0.0);
            assertTrue(Double.isNaN(a[1])); // abs(NaN) = NaN
            assertEquals(2.0, a[2], 0.0);
        }

        @Test
        void fF_updateAll_null() {
            String[][] arr = null;
            Arrays.ff.updateAll(arr, String::toUpperCase);
            assertNull(arr);
        }

        @Test
        void fF_updateAll_skipsNullSubArrays() throws Exception {
            String[][] arr = { { "a", "b" }, null, { "c" } };
            ff.updateAll(arr, String::toUpperCase);
            assertArrayEquals(new String[] { "A", "B" }, arr[0]);
            assertNull(arr[1]);
            assertArrayEquals(new String[] { "C" }, arr[2]);
        }

        @Test
        void fF_updateAll_valid() {
            String[][] arr = { { "hello", "world" }, { "foo", "bar" } };
            Arrays.ff.updateAll(arr, String::toUpperCase);
            assertEquals("HELLO", arr[0][0]);
            assertEquals("WORLD", arr[0][1]);
            assertEquals("FOO", arr[1][0]);
            assertEquals("BAR", arr[1][1]);
        }

        @Test
        void fFF_updateAll_null() {
            String[][][] arr = null;
            Arrays.fff.updateAll(arr, String::toUpperCase);
            assertNull(arr);
        }

        @Test
        void fFF_updateAll_valid() {
            String[][][] arr = { { { "hello", "world" } }, { { "foo", "bar" } } };
            Arrays.fff.updateAll(arr, String::toUpperCase);
            assertEquals("HELLO", arr[0][0][0]);
            assertEquals("WORLD", arr[0][0][1]);
            assertEquals("FOO", arr[1][0][0]);
            assertEquals("BAR", arr[1][0][1]);
        }

        @Test
        void floatUpdateAll_all_dims() throws Exception {
            float[] a1 = { 1.0f, -2.0f, 3.0f };
            Arrays.updateAll(a1, x -> Math.abs(x));
            assertArrayEquals(new float[] { 1.0f, 2.0f, 3.0f }, a1, 0.0f);

            float[][] a2 = { { 1.0f, -2.0f }, { -3.0f, 4.0f } };
            Arrays.updateAll(a2, x -> x * x);
            assertArrayEquals(new float[] { 1.0f, 4.0f }, a2[0], 0.0f);
            assertArrayEquals(new float[] { 9.0f, 16.0f }, a2[1], 0.0f);

            float[][][] a3 = { { { -1.0f } }, { { 2.0f } } };
            Arrays.updateAll(a3, x -> -x);
            assertArrayEquals(new float[] { 1.0f }, a3[0][0], 0.0f);
            assertArrayEquals(new float[] { -2.0f }, a3[1][0], 0.0f);
        }

        @Test
        void floatUpdateAllNaNExamples() {
            final float[] row = { 1.0f, Float.NaN, 3.0f };
            final float[][] grid = { { Float.NaN, 2.0f } };
            final float[][][] cube = { { { Float.NaN, 1.0f } } };
            Arrays.updateAll(row, x -> x * 2.0f);
            Arrays.updateAll(grid, x -> x * 2.0f);
            Arrays.updateAll(cube, x -> x / 0f);

            assertTrue(Float.isNaN(row[1]));
            assertTrue(Float.isNaN(grid[0][0]));
            assertTrue(Float.isNaN(cube[0][0][0]));
            assertEquals(2.0f, row[0]);
            assertEquals(6.0f, row[2]);
            assertEquals(4.0f, grid[0][1]);
            assertEquals(Float.POSITIVE_INFINITY, cube[0][0][1]);
        }

        @Test
        void intUpdateAll1D() {
            // updateAll({1,2,3}, x -> x*x) => {1,4,9}
            int[] arr = { 1, 2, 3 };
            Arrays.updateAll(arr, x -> x * x);
            assertArrayEquals(new int[] { 1, 4, 9 }, arr);
        }

        @Test
        void intUpdateAll2D() {
            // updateAll({{1,2},{3,4}}, x -> x+10) => {{11,12},{13,14}}
            int[][] arr = { { 1, 2 }, { 3, 4 } };
            Arrays.updateAll(arr, x -> x + 10);
            assertArrayEquals(new int[] { 11, 12 }, arr[0]);
            assertArrayEquals(new int[] { 13, 14 }, arr[1]);
        }

        @Test
        void objectUpdateStoreFailureRetainsEarlierWritesInTheFailingRow() {
            final Number[][][] cube = { { new Number[] { 1 }, new Integer[] { 2, 3 }, new Number[] { 4 } } };
            final List<Number> visited = new ArrayList<>();

            assertThrows(ArrayStoreException.class, () -> Arrays.fff.updateAll(cube, value -> {
                visited.add(value);
                if (value.intValue() == 3) {
                    return Double.valueOf(3.5);
                }
                return Integer.valueOf(value.intValue() * 10);
            }));

            assertEquals(List.of(1, 2, 3), visited);
            assertArrayEquals(new Number[] { 10 }, cube[0][0]);
            assertArrayEquals(new Number[] { 20, 3 }, cube[0][1]);
            assertArrayEquals(new Number[] { 4 }, cube[0][2]);
        }

        @Test
        void symmetry_updateAll_replaceIf_2D_nullSubsAreSkipped() {
            // Both should silently skip null sub-arrays (no NPE) — verify symmetry.
            final int[][] a1 = { { 1 }, null, { 2 } };
            final int[][] a2 = { { 1 }, null, { 2 } };
            assertDoesNotThrow(() -> Arrays.updateAll(a1, i -> i));
            assertDoesNotThrow(() -> Arrays.replaceIf(a2, i -> false, 0));
            // null still null in both
            assertNull(a1[1]);
            assertNull(a2[1]);
        }

        @Test
        void symmetry_updateAll_replaceIf_3D_nullSubsAreSkipped() {
            final int[][][] a1 = { { { 1 } }, null };
            final int[][][] a2 = { { { 1 } }, null };
            assertDoesNotThrow(() -> Arrays.updateAll(a1, i -> i));
            assertDoesNotThrow(() -> Arrays.replaceIf(a2, i -> false, 0));
            assertNull(a1[1]);
            assertNull(a2[1]);
        }

        @Test
        void updateAll() throws Exception {
            // Test with normal array
            String[][] array = { { "hello", "world" }, { "foo", "bar" } };
            ff.updateAll(array, str -> str.toUpperCase());
            assertArrayEquals(new String[] { "HELLO", "WORLD" }, array[0]);
            assertArrayEquals(new String[] { "FOO", "BAR" }, array[1]);

            // Test with null array
            String[][] nullArray = null;
            ff.updateAll(nullArray, str -> str.toUpperCase()); // Should not throw

            // Test with empty array
            String[][] emptyArray = {};
            ff.updateAll(emptyArray, str -> str.toUpperCase()); // Should not throw

            // Test with array containing null sub-arrays
            String[][] arrayWithNulls = { { "a", "b" }, null, { "c", "d" } };
            ff.updateAll(arrayWithNulls, str -> str.toUpperCase());
            assertArrayEquals(new String[] { "A", "B" }, arrayWithNulls[0]);
            assertNull(arrayWithNulls[1]);
            assertArrayEquals(new String[] { "C", "D" }, arrayWithNulls[2]);

            // Test with array containing empty sub-arrays
            String[][] arrayWithEmpty = { { "a", "b" }, {}, { "c", "d" } };
            ff.updateAll(arrayWithEmpty, str -> str.toUpperCase());
            assertArrayEquals(new String[] { "A", "B" }, arrayWithEmpty[0]);
            assertArrayEquals(new String[] {}, arrayWithEmpty[1]);
            assertArrayEquals(new String[] { "C", "D" }, arrayWithEmpty[2]);

            // Test with Integer array
            Integer[][] intArray = { { 1, 2 }, { 3, 4 } };
            ff.updateAll(intArray, i -> i * 2);
            assertArrayEquals(new Integer[] { 2, 4 }, intArray[0]);
            assertArrayEquals(new Integer[] { 6, 8 }, intArray[1]);
        }

        @Test
        void updateAll_1D_boolean_normal() {
            boolean[] arr = { true, false, true, false };
            Arrays.updateAll(arr, b -> !b);
            assertFalse(arr[0]);
            assertTrue(arr[1]);
            assertFalse(arr[2]);
            assertTrue(arr[3]);
        }

        @Test
        void updateAll_1D_boolean_null() {
            boolean[] arr = null;
            assertDoesNotThrow(() -> Arrays.updateAll(arr, b -> !b));
        }

        @Test
        void updateAll_1D_byte_normal() {
            byte[] arr = { 1, 2, 3, 4 };
            Arrays.updateAll(arr, b -> (byte) (b * 2));
            assertEquals(2, arr[0]);
            assertEquals(4, arr[1]);
            assertEquals(8, arr[3]);
        }

        @Test
        void updateAll_1D_char_normal() {
            char[] arr = { 'a', 'b', 'c' };
            Arrays.updateAll(arr, c -> Character.toUpperCase(c));
            assertEquals('A', arr[0]);
            assertEquals('B', arr[1]);
            assertEquals('C', arr[2]);
        }

        @Test
        void updateAll_1D_double_normal() {
            double[] arr = { 1.5, 2.5, 3.5 };
            Arrays.updateAll(arr, d -> d * 2.0);
            assertEquals(3.0, arr[0], 0.001);
            assertEquals(7.0, arr[2], 0.001);
        }

        @Test
        void updateAll_1D_double_null() {
            double[] arr = null;
            assertDoesNotThrow(() -> Arrays.updateAll(arr, d -> d * 2));
        }

        @Test
        void updateAll_1D_float_normal() {
            float[] arr = { 1.0f, 2.0f, 3.0f };
            Arrays.updateAll(arr, f -> f * 2.5f);
            assertEquals(2.5f, arr[0], 0.001f);
            assertEquals(7.5f, arr[2], 0.001f);
        }

        @Test
        void updateAll_1D_int_normal() {
            int[] arr = { 1, 2, 3, 4, 5 };
            Arrays.updateAll(arr, i -> i * 10);
            assertEquals(10, arr[0]);
            assertEquals(50, arr[4]);
        }

        @Test
        void updateAll_1D_int_null() {
            int[] arr = null;
            assertDoesNotThrow(() -> Arrays.updateAll(arr, i -> i * 2));
        }

        @Test
        void updateAll_1D_long_normal() {
            long[] arr = { 100L, 200L, 300L };
            Arrays.updateAll(arr, l -> l * 2);
            assertEquals(200L, arr[0]);
            assertEquals(600L, arr[2]);
        }

        @Test
        void updateAll_1D_short_normal() {
            short[] arr = { 10, 20, 30 };
            Arrays.updateAll(arr, s -> (short) (s * 2));
            assertEquals(20, arr[0]);
            assertEquals(40, arr[1]);
            assertEquals(60, arr[2]);
        }

        @Test
        void updateAll_2D_boolean_normal() {
            boolean[][] arr = { { true, false }, { false, true } };
            Arrays.updateAll(arr, b -> !b);
            assertFalse(arr[0][0]);
            assertTrue(arr[0][1]);
            assertTrue(arr[1][0]);
            assertFalse(arr[1][1]);
        }

        @Test
        void updateAll_2D_byte_normal() {
            byte[][] arr = { { 1, 2 }, { 3, 4 } };
            Arrays.updateAll(arr, b -> (byte) (b + 10));
            assertEquals(11, arr[0][0]);
            assertEquals(14, arr[1][1]);
        }

        @Test
        void updateAll_2D_char_normal() {
            char[][] arr = { { 'a', 'b' }, { 'c', 'd' } };
            Arrays.updateAll(arr, c -> (char) (c + 1));
            assertEquals('b', arr[0][0]);
            assertEquals('e', arr[1][1]);
        }

        @Test
        void updateAll_2D_double_normal() {
            double[][] arr = { { 10.5, 20.5 }, { 30.5, 40.5 } };
            Arrays.updateAll(arr, d -> d - 0.5);
            assertEquals(10.0, arr[0][0], 0.001);
            assertEquals(40.0, arr[1][1], 0.001);
        }

        @Test
        void updateAll_2D_float_normal() {
            float[][] arr = { { 1.5f, 2.5f }, { 3.5f, 4.5f } };
            Arrays.updateAll(arr, f -> f + 0.5f);
            assertEquals(2.0f, arr[0][0], 0.001f);
            assertEquals(5.0f, arr[1][1], 0.001f);
        }

        @Test
        void updateAll_2D_int_normal() {
            int[][] arr = { { 1, 2 }, { 3, 4 } };
            Arrays.updateAll(arr, i -> i + 100);
            assertEquals(101, arr[0][0]);
            assertEquals(104, arr[1][1]);
        }

        @Test
        void updateAll_2D_long_normal() {
            long[][] arr = { { 1000L, 2000L }, { 3000L, 4000L } };
            Arrays.updateAll(arr, l -> l / 1000);
            assertEquals(1L, arr[0][0]);
            assertEquals(4L, arr[1][1]);
        }

        @Test
        void updateAll_2D_short_normal() {
            short[][] arr = { { 100, 200 }, { 300, 400 } };
            Arrays.updateAll(arr, s -> (short) (s / 10));
            assertEquals(10, arr[0][0]);
            assertEquals(40, arr[1][1]);
        }

        @Test
        void updateAll_3D_boolean_normal() {
            boolean[][][] arr = { { { true, false } } };
            Arrays.updateAll(arr, b -> true);
            assertTrue(arr[0][0][0]);
            assertTrue(arr[0][0][1]);
        }

        @Test
        void updateAll_3D_byte_normal() {
            byte[][][] arr = { { { 5, 10 } } };
            Arrays.updateAll(arr, b -> (byte) (b / 5));
            assertEquals(1, arr[0][0][0]);
            assertEquals(2, arr[0][0][1]);
        }

        @Test
        void updateAll_3D_char_normal() {
            char[][][] arr = { { { 'x', 'y' } } };
            Arrays.updateAll(arr, c -> 'z');
            assertEquals('z', arr[0][0][0]);
            assertEquals('z', arr[0][0][1]);
        }

        @Test
        void updateAll_3D_double_normal() {
            double[][][] arr = { { { 100.0, 200.0 } } };
            Arrays.updateAll(arr, d -> d / 100.0);
            assertEquals(1.0, arr[0][0][0], 0.001);
            assertEquals(2.0, arr[0][0][1], 0.001);
        }

        @Test
        void updateAll_3D_float_normal() {
            float[][][] arr = { { { 10.0f, 20.0f } } };
            Arrays.updateAll(arr, f -> f / 10.0f);
            assertEquals(1.0f, arr[0][0][0], 0.001f);
            assertEquals(2.0f, arr[0][0][1], 0.001f);
        }

        @Test
        void updateAll_3D_int_normal() {
            int[][][] arr = { { { 10, 20 }, { 30 } } };
            Arrays.updateAll(arr, i -> i / 10);
            assertEquals(1, arr[0][0][0]);
            assertEquals(3, arr[0][1][0]);
        }

        @Test
        void updateAll_3D_long_normal() {
            long[][][] arr = { { { 50L, 100L } } };
            Arrays.updateAll(arr, l -> l + 5L);
            assertEquals(55L, arr[0][0][0]);
            assertEquals(105L, arr[0][0][1]);
        }

        @Test
        void updateAll_3D_short_normal() {
            short[][][] arr = { { { 50, 75 } } };
            Arrays.updateAll(arr, s -> (short) (s + 5));
            assertEquals(55, arr[0][0][0]);
            assertEquals(80, arr[0][0][1]);
        }

        @Test
        void updateAll_boolean_1D_null() {
            boolean[] arr = null;
            Arrays.updateAll(arr, b -> !b);
            assertNull(arr);
        }

        @Test
        void updateAll_boolean_2D_withNullSub() {
            final boolean[][] a = { { true, false }, null };
            Arrays.updateAll(a, b -> !b);
            assertArrayEquals(new boolean[] { false, true }, a[0]);
            assertNull(a[1]);
        }

        @Test
        void updateAll_boolean_3D_valid() {
            boolean[][][] arr = { { { true }, { false } } };
            Arrays.updateAll(arr, b -> !b);
            assertFalse(arr[0][0][0]);
            assertTrue(arr[0][1][0]);
        }

        @Test
        void updateAll_boolean2D() {
            boolean[][] a = { { true, false }, { true, false } };
            Arrays.updateAll(a, b -> !b);

            assertFalse(a[0][0]);
            assertTrue(a[0][1]);
            assertFalse(a[1][0]);
            assertTrue(a[1][1]);
        }

        @Test
        void updateAll_boolean2DArray() {
            // Test with normal two-dimensional array
            boolean[][] arr = { { true, false }, { false, true } };
            Arrays.updateAll(arr, b -> !b);
            assertArrayEquals(new boolean[] { false, true }, arr[0]);
            assertArrayEquals(new boolean[] { true, false }, arr[1]);

            // Test with empty two-dimensional array
            boolean[][] emptyArr = {};
            Arrays.updateAll(emptyArr, b -> !b);
            assertEquals(0, emptyArr.length);

            // Test with jagged array
            boolean[][] jaggedArr = { { true }, { false, true, false } };
            Arrays.updateAll(jaggedArr, b -> !b);
            assertArrayEquals(new boolean[] { false }, jaggedArr[0]);
            assertArrayEquals(new boolean[] { true, false, true }, jaggedArr[1]);
        }

        @Test
        void updateAll_boolean3D() {
            boolean[][][] a = { { { true, false } } };
            Arrays.updateAll(a, b -> !b);

            assertFalse(a[0][0][0]);
            assertTrue(a[0][0][1]);
        }

        @Test
        void updateAll_boolean3DArray() {
            // Test with normal three-dimensional array
            boolean[][][] arr = { { { true, false } }, { { false, true }, { true, true } } };
            Arrays.updateAll(arr, b -> !b);
            assertArrayEquals(new boolean[] { false, true }, arr[0][0]);
            assertArrayEquals(new boolean[] { true, false }, arr[1][0]);
            assertArrayEquals(new boolean[] { false, false }, arr[1][1]);

            // Test with empty three-dimensional array
            boolean[][][] emptyArr = {};
            Arrays.updateAll(emptyArr, b -> !b);
            assertEquals(0, emptyArr.length);
        }

        @Test
        void updateAll_booleanArray() {
            // Test with normal array - negate all
            boolean[] arr = { true, false, true, false };
            Arrays.updateAll(arr, b -> !b);
            assertArrayEquals(new boolean[] { false, true, false, true }, arr);

            // Test with empty array
            boolean[] emptyArr = {};
            Arrays.updateAll(emptyArr, b -> !b);
            assertArrayEquals(new boolean[] {}, emptyArr);

            // Test with all true
            boolean[] allTrue = { true, true, true };
            Arrays.updateAll(allTrue, b -> false);
            assertArrayEquals(new boolean[] { false, false, false }, allTrue);

            // Test with all false
            boolean[] allFalse = { false, false, false };
            Arrays.updateAll(allFalse, b -> true);
            assertArrayEquals(new boolean[] { true, true, true }, allFalse);
        }

        @Test
        void updateAll_booleanArray_values_true_false_true() {
            boolean[] arr = { true, false, true };
            Arrays.updateAll(arr, b -> !b);

            assertArrayEquals(new boolean[] { false, true, false }, arr);
        }

        @Test
        void updateAll_booleanArray_values_true_false_true_false() {
            boolean[] a = { true, false, true, false };
            Arrays.updateAll(a, b -> !b);

            assertArrayEquals(new boolean[] { false, true, false, true }, a);
        }

        @Test
        void updateAll_booleanArray2D() {
            boolean[][] arr = { { true, false }, { false, true } };
            Arrays.updateAll(arr, b -> !b);

            assertArrayEquals(new boolean[] { false, true }, arr[0]);
            assertArrayEquals(new boolean[] { true, false }, arr[1]);
        }

        @Test
        void updateAll_booleanArray2DNull() {
            assertDoesNotThrow(() -> Arrays.updateAll((boolean[][]) null, b -> b));
        }

        @Test
        void updateAll_booleanArrayEmpty() {
            boolean[] arr = {};
            Arrays.updateAll(arr, b -> !b);
            assertEquals(0, arr.length);
        }

        @Test
        void updateAll_booleanArrayNull() {
            assertDoesNotThrow(() -> Arrays.updateAll((boolean[]) null, b -> b));
        }

        @Test
        void updateAll_byte_basic() {
            final byte[] a = { 1, 2 };
            Arrays.updateAll(a, b -> (byte) (b * 2));
            assertArrayEquals(new byte[] { 2, 4 }, a);
        }

        @Test
        void updateAll_byte2D() {
            byte[][] a = { { 1, 2 }, { 3, 4 } };
            Arrays.updateAll(a, b -> (byte) (b + 10));

            assertEquals(11, a[0][0]);
            assertEquals(12, a[0][1]);
            assertEquals(13, a[1][0]);
            assertEquals(14, a[1][1]);
        }

        @Test
        void updateAll_byte3D() {
            byte[][][] a = { { { 1, 2 } } };
            Arrays.updateAll(a, b -> (byte) (b * 3));

            assertEquals(3, a[0][0][0]);
            assertEquals(6, a[0][0][1]);
        }

        @Test
        void updateAll_byteArray() {
            byte[] a = { 1, 2, 3, 4 };
            Arrays.updateAll(a, b -> (byte) (b * 2));

            assertArrayEquals(new byte[] { 2, 4, 6, 8 }, a);
        }

        @Test
        void updateAll_char_2D_valid() {
            char[][] arr = { { 'a', 'b' }, { 'c', 'd' } };
            Arrays.updateAll(arr, c -> Character.toUpperCase(c));
            assertArrayEquals(new char[] { 'A', 'B' }, arr[0]);
            assertArrayEquals(new char[] { 'C', 'D' }, arr[1]);
        }

        @Test
        void updateAll_char_basic() {
            final char[] a = { 'a', 'b' };
            Arrays.updateAll(a, c -> (char) (c + 1));
            assertArrayEquals(new char[] { 'b', 'c' }, a);
        }

        @Test
        void updateAll_char2D() {
            char[][] a = { { 'a', 'b' }, { 'c', 'd' } };
            Arrays.updateAll(a, c -> Character.toUpperCase(c));

            assertEquals('A', a[0][0]);
            assertEquals('B', a[0][1]);
            assertEquals('C', a[1][0]);
            assertEquals('D', a[1][1]);
        }

        @Test
        void updateAll_char3D() {
            char[][][] a = { { { 'x', 'y' } } };
            Arrays.updateAll(a, c -> Character.toUpperCase(c));

            assertEquals('X', a[0][0][0]);
            assertEquals('Y', a[0][0][1]);
        }

        @Test
        void updateAll_charArray() {
            char[] a = { 'a', 'b', 'c' };
            Arrays.updateAll(a, c -> Character.toUpperCase(c));

            assertArrayEquals(new char[] { 'A', 'B', 'C' }, a);
        }

        @Test
        void updateAll_charArray_values_a_b_c() {
            char[] arr = { 'a', 'b', 'c' };
            Arrays.updateAll(arr, c -> Character.toUpperCase(c));

            assertArrayEquals(new char[] { 'A', 'B', 'C' }, arr);
        }

        @Test
        void updateAll_double_3D_basic() {
            final double[][][] a = { { { 1.0 } }, { { 2.0 } } };
            Arrays.updateAll(a, d -> d * 2.0);
            assertEquals(2.0, a[0][0][0], 0.0);
            assertEquals(4.0, a[1][0][0], 0.0);
        }

        @Test
        void updateAll_double2D() {
            double[][] a = { { 1.0, 2.0 }, { 3.0, 4.0 } };
            Arrays.updateAll(a, d -> d * 5.0);

            assertEquals(5.0, a[0][0], 0.0001);
            assertEquals(10.0, a[0][1], 0.0001);
            assertEquals(15.0, a[1][0], 0.0001);
            assertEquals(20.0, a[1][1], 0.0001);
        }

        @Test
        void updateAll_double3D() {
            double[][][] a = { { { 1.0, 2.0 } } };
            Arrays.updateAll(a, d -> d * 3.0);

            assertEquals(3.0, a[0][0][0], 0.0001);
            assertEquals(6.0, a[0][0][1], 0.0001);
        }

        @Test
        void updateAll_doubleArray() {
            double[] a = { 1.0, 2.0, 3.0 };
            Arrays.updateAll(a, d -> d * 1.5);

            assertArrayEquals(new double[] { 1.5, 3.0, 4.5 }, a, 0.0001);
        }

        @Test
        void updateAll_emptyArray() {
            int[] a = {};
            Arrays.updateAll(a, i -> i * 2);

            assertEquals(0, a.length);
        }

        @Test
        void updateAll_emptyArray_values_new_boolean_0() {
            boolean[] empty = new boolean[0];
            Arrays.updateAll(empty, b -> !b);
            assertEquals(0, empty.length);
        }

        @Test
        void updateAll_float_basic() {
            final float[] a = { 1.5f, 2.5f };
            Arrays.updateAll(a, f -> f * 2.0f);
            assertArrayEquals(new float[] { 3.0f, 5.0f }, a, 0.0f);
        }

        @Test
        void updateAll_float2D() {
            float[][] a = { { 1.0f, 2.0f }, { 3.0f, 4.0f } };
            Arrays.updateAll(a, f -> f * 10.0f);

            assertEquals(10.0f, a[0][0], 0.0001f);
            assertEquals(20.0f, a[0][1], 0.0001f);
            assertEquals(30.0f, a[1][0], 0.0001f);
            assertEquals(40.0f, a[1][1], 0.0001f);
        }

        @Test
        void updateAll_float3D() {
            float[][][] a = { { { 1.0f, 2.0f } } };
            Arrays.updateAll(a, f -> f * 2.5f);

            assertEquals(2.5f, a[0][0][0], 0.0001f);
            assertEquals(5.0f, a[0][0][1], 0.0001f);
        }

        @Test
        void updateAll_floatArray() {
            float[] a = { 1.0f, 2.0f, 3.0f };
            Arrays.updateAll(a, f -> f * 2.0f);

            assertArrayEquals(new float[] { 2.0f, 4.0f, 6.0f }, a, 0.0001f);
        }

        @Test
        void updateAll_int_2D_null_isNoOp() {
            assertDoesNotThrow(() -> Arrays.updateAll((int[][]) null, i -> i + 1));
        }

        @Test
        void updateAll_int_2D_withNullSubArrays_skipped() {
            // Primitive 2D updateAll skips null sub-arrays in-place without throwing NullPointerException.
            final int[][] a = { { 1, 2 }, null, { 3 } };
            Arrays.updateAll(a, i -> i * 10);
            assertArrayEquals(new int[] { 10, 20 }, a[0]);
            assertNull(a[1]);
            assertArrayEquals(new int[] { 30 }, a[2]);
        }

        @Test
        void updateAll_int_3D_withNullSubArrays_skipped() {
            final int[][][] a = { { { 1 }, null }, null, { { 2 } } };
            Arrays.updateAll(a, i -> i + 100);
            assertArrayEquals(new int[] { 101 }, a[0][0]);
            assertNull(a[0][1]);
            assertNull(a[1]);
            assertArrayEquals(new int[] { 102 }, a[2][0]);
        }

        @Test
        void updateAll_int_basic() {
            final int[] a = { 1, 2, 3 };
            Arrays.updateAll(a, i -> i * 10);
            assertArrayEquals(new int[] { 10, 20, 30 }, a);
        }

        @Test
        void updateAll_int_closureMutatesOtherElement_seesNewValues() {
            // updateAll reads a[i], applies op, writes back. If op (via closure)
            // mutates a different index, subsequent iterations see the new value.
            final int[] a = { 1, 2, 3 };
            Arrays.updateAll(a, i -> {
                if (i == 1) {
                    a[2] = 999; // mutate element ahead
                }
                return i + 100;
            });
            // a[0] processed first: 1 → 101
            // a[1] processed: 2 → 102, and side-effect sets a[2] = 999
            // a[2] processed: reads 999 (already mutated), 999 → 1099
            assertEquals(101, a[0]);
            assertEquals(102, a[1]);
            assertEquals(1099, a[2]);
        }

        @Test
        void updateAll_int_empty_isNoOp() {
            final int[] a = new int[0];
            Arrays.updateAll(a, i -> i + 1);
            assertEquals(0, a.length);
        }

        @Test
        void updateAll_int_null_isNoOp() {
            assertDoesNotThrow(() -> Arrays.updateAll((int[]) null, i -> i + 1));
        }

        @Test
        void updateAll_int_operatorThrows_partialMutationVisible() {
            final int[] a = { 1, 2, 3, 4 };
            assertThrows(RuntimeException.class, () -> Arrays.updateAll(a, i -> {
                if (i == 3) {
                    throw new RuntimeException("boom");
                }
                return i * 10;
            }));
            // First two elements mutated; index 2 threw before write; index 3 untouched
            assertEquals(10, a[0]);
            assertEquals(20, a[1]);
            assertEquals(3, a[2]);
            assertEquals(4, a[3]);
        }

        @Test
        void updateAll_int2D() {
            int[][] a = { { 1, 2 }, { 3, 4 } };
            Arrays.updateAll(a, i -> i * 10);

            assertEquals(10, a[0][0]);
            assertEquals(20, a[0][1]);
            assertEquals(30, a[1][0]);
            assertEquals(40, a[1][1]);
        }

        @Test
        void updateAll_int3D() {
            int[][][] a = { { { 1, 2 } } };
            Arrays.updateAll(a, i -> i + 10);

            assertEquals(11, a[0][0][0]);
            assertEquals(12, a[0][0][1]);
        }

        @Test
        void updateAll_intArray() {
            int[] a = { 1, 2, 3, 4, 5 };
            Arrays.updateAll(a, i -> i * 2);

            assertArrayEquals(new int[] { 2, 4, 6, 8, 10 }, a);
        }

        @Test
        void updateAll_long_2D_basic() {
            final long[][] a = { { 1L, 2L }, { 3L } };
            Arrays.updateAll(a, l -> l + 100L);
            assertArrayEquals(new long[] { 101L, 102L }, a[0]);
            assertArrayEquals(new long[] { 103L }, a[1]);
        }

        @Test
        void updateAll_long2D() {
            long[][] a = { { 100L, 200L }, { 300L, 400L } };
            Arrays.updateAll(a, l -> l / 100);

            assertEquals(1L, a[0][0]);
            assertEquals(2L, a[0][1]);
            assertEquals(3L, a[1][0]);
            assertEquals(4L, a[1][1]);
        }

        @Test
        void updateAll_long3D() {
            long[][][] a = { { { 100L, 200L } } };
            Arrays.updateAll(a, l -> l + 50L);

            assertEquals(150L, a[0][0][0]);
            assertEquals(250L, a[0][0][1]);
        }

        @Test
        void updateAll_longArray() {
            long[] a = { 10L, 20L, 30L };
            Arrays.updateAll(a, l -> l / 2);

            assertArrayEquals(new long[] { 5L, 10L, 15L }, a);
        }

        @Test
        void updateAll_short_basic() {
            final short[] a = { 10, 20 };
            Arrays.updateAll(a, s -> (short) (s + 1));
            assertArrayEquals(new short[] { 11, 21 }, a);
        }

        @Test
        void updateAll_short2D() {
            short[][] a = { { 10, 20 }, { 30, 40 } };
            Arrays.updateAll(a, s -> (short) (s / 10));

            assertEquals(1, a[0][0]);
            assertEquals(2, a[0][1]);
            assertEquals(3, a[1][0]);
            assertEquals(4, a[1][1]);
        }

        @Test
        void updateAll_short3D() {
            short[][][] a = { { { 10, 20 } } };
            Arrays.updateAll(a, s -> (short) (s + 5));

            assertEquals(15, a[0][0][0]);
            assertEquals(25, a[0][0][1]);
        }

        @Test
        void updateAll_shortArray() {
            short[] a = { 10, 20, 30 };
            Arrays.updateAll(a, s -> (short) (s / 2));

            assertArrayEquals(new short[] { 5, 10, 15 }, a);
        }

        @Test
        void updateAll_values_hello_world_foo_bar() throws Exception {
            // Test with non-empty array
            String[][][] arr = { { { "hello", "world" } }, { { "foo", "bar" } } };
            fff.updateAll(arr, str -> str.toUpperCase());
            assertEquals("HELLO", arr[0][0][0]);
            assertEquals("WORLD", arr[0][0][1]);
            assertEquals("FOO", arr[1][0][0]);
            assertEquals("BAR", arr[1][0][1]);

            // Test with empty array
            String[][][] emptyArr = new String[0][][];
            fff.updateAll(emptyArr, str -> str.toUpperCase());
            assertEquals(0, emptyArr.length);

            // Test with null elements
            String[][][] nullArr = { null, { null, { "test" } } };
            fff.updateAll(nullArr, str -> str.toUpperCase());
            assertNull(nullArr[0]);
            assertNull(nullArr[1][0]);
            assertEquals("TEST", nullArr[1][1][0]);

            // Test with Integer array
            Integer[][][] intArr = { { { 1, 2, 3 } }, { { 4, 5, 6 } } };
            fff.updateAll(intArr, n -> n * 2);
            assertEquals(2, intArr[0][0][0]);
            assertEquals(4, intArr[0][0][1]);
            assertEquals(6, intArr[0][0][2]);
            assertEquals(8, intArr[1][0][0]);
            assertEquals(10, intArr[1][0][1]);
            assertEquals(12, intArr[1][0][2]);
        }

        @Test
        void updateAllVisitsSharedRowsAtEveryPosition() {
            final boolean[] flags = { true, false };
            final boolean[][] grid = { flags, null, flags };
            final List<Boolean> visitedFlags = new ArrayList<>();

            Arrays.updateAll(grid, value -> {
                visitedFlags.add(value);
                return !value;
            });

            assertEquals(List.of(true, false, false, true), visitedFlags);
            assertArrayEquals(new boolean[] { true, false }, flags);
            assertSame(grid[0], grid[2]);

            final Integer[] row = { 1, 2 };
            final Integer[][][] cube = { { row }, null, { row } };
            final List<Integer> visitedNumbers = new ArrayList<>();

            Arrays.fff.updateAll(cube, value -> {
                visitedNumbers.add(value);
                return value * 10;
            });

            assertEquals(List.of(1, 2, 10, 20), visitedNumbers);
            assertArrayEquals(new Integer[] { 100, 200 }, row);
            assertSame(cube[0][0], cube[2][0]);
        }

        @ParameterizedTest(name = "{0}, dimension {1}: updateAll skips null and empty sub-arrays")
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#nestedPrimitiveArrayCases")
        void updateAll_raggedInput_skipsNullAndEmptySubArrays(Class<?> elementType, int dimensions) throws Throwable {
            Object row = primitiveArray(elementType, 1, 2);
            Object rows = nestedArray(elementType, 2, null, primitiveArray(elementType), row);
            Object input = dimensions == 2 ? rows : nestedArray(elementType, 3, null, nestedArray(elementType, 2), rows);
            java.lang.reflect.Method method = arrayMethod("updateAll", elementType, dimensions, 2);
            int[] calls = { 0 };
            Object operator = callback(method.getParameterTypes()[1], values -> {
                calls[0]++;
                return primitiveValue(elementType, calls[0] + 2);
            });

            invokeArrayMethod(method, input, operator);

            assertEquals(2, calls[0]);
            assertEquals(primitiveValue(elementType, 3), java.lang.reflect.Array.get(row, 0));
            assertEquals(primitiveValue(elementType, 4), java.lang.reflect.Array.get(row, 1));
            assertNull(java.lang.reflect.Array.get(rows, 0));
            assertEquals(0, java.lang.reflect.Array.getLength(java.lang.reflect.Array.get(rows, 1)));
        }

        @Test
        void ffAndFffUpdateAll_skipEmptyPlanesAndRows() {
            String[][] grid = { null, {}, { "a", "b" } };
            ff.updateAll(grid, String::toUpperCase);
            assertNull(grid[0]);
            assertEquals(0, grid[1].length);
            assertArrayEquals(new String[] { "A", "B" }, grid[2]);

            String[][][] cube = { null, {}, { null, {}, { "x", "y" } } };
            fff.updateAll(cube, String::toUpperCase);
            assertNull(cube[0]);
            assertEquals(0, cube[1].length);
            assertNull(cube[2][0]);
            assertEquals(0, cube[2][1].length);
            assertArrayEquals(new String[] { "X", "Y" }, cube[2][2]);
        }
    }

    @Nested
    class ReplaceIfTests {

        @ParameterizedTest(name = "{0}, dimension {1}: replaceIf skips empty input")
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#primitiveArrayCases")
        void replaceIf_nullOrEmptyOuterArray_doesNotInvokeCallback(Class<?> elementType, int dimensions) throws Throwable {
            java.lang.reflect.Method method = arrayMethod("replaceIf", elementType, dimensions, 3);
            int[] calls = { 0 };
            Object action = callback(method.getParameterTypes()[1], values -> {
                calls[0]++;
                return true;
            });
            for (Object input : new Object[] { null, java.lang.reflect.Array.newInstance(elementType, new int[dimensions]) }) {
                invokeArrayMethod(method, input, action, primitiveValue(elementType, 1));
            }
            assertEquals(0, calls[0]);
        }

        @Test
        void doubleReplaceIf_naN_infinity() throws Exception {
            double[][] grid = { { 1.0, -2.0 }, { Double.NaN, 4.0 } };
            Arrays.replaceIf(grid, x -> Double.isNaN(x), 0.0);
            assertArrayEquals(new double[] { 1.0, -2.0 }, grid[0], 0.0);
            assertArrayEquals(new double[] { 0.0, 4.0 }, grid[1], 0.0);

            double[][][] cube = { { { 1.0 }, { Double.POSITIVE_INFINITY } }, { { 3.0 }, { -4.0 } } };
            Arrays.replaceIf(cube, x -> !Double.isFinite(x), -1.0);
            assertEquals(1.0, cube[0][0][0], 0.0);
            assertEquals(-1.0, cube[0][1][0], 0.0);
            assertEquals(3.0, cube[1][0][0], 0.0);
            assertEquals(-4.0, cube[1][1][0], 0.0);
        }

        @Test
        void fF_replaceIf_null() {
            Integer[][] arr = null;
            Arrays.ff.replaceIf(arr, val -> val == null, 0);
            assertNull(arr);
        }

        @Test
        void fF_replaceIf_skipsNullSubArrays() throws Exception {
            Integer[][] arr = { { 1, null, 3 }, null, { null, 5, 6 } };
            ff.replaceIf(arr, val -> val == null, 0);
            assertArrayEquals(new Integer[] { 1, 0, 3 }, arr[0]);
            assertNull(arr[1]);
            assertArrayEquals(new Integer[] { 0, 5, 6 }, arr[2]);
        }

        @Test
        void fF_replaceIf_valid() {
            Integer[][] arr = { { 1, null, 3 }, { null, 5, null } };
            Arrays.ff.replaceIf(arr, val -> val == null, 0);
            assertEquals(1, arr[0][0]);
            assertEquals(0, arr[0][1]);
            assertEquals(3, arr[0][2]);
            assertEquals(0, arr[1][0]);
            assertEquals(5, arr[1][1]);
            assertEquals(0, arr[1][2]);
        }

        @Test
        void fFF_replaceIf_null() {
            Integer[][][] arr = null;
            Arrays.fff.replaceIf(arr, val -> val == null, 0);
            assertNull(arr);
        }

        @Test
        void fFF_replaceIf_skipsNullsAtAllLevels() throws Exception {
            Integer[][][] arr = { { { 1, null, 3 } }, null, { null, { null, 5 } } };
            fff.replaceIf(arr, v -> v == null, 0);
            assertArrayEquals(new Integer[] { 1, 0, 3 }, arr[0][0]);
            assertNull(arr[1]);
            assertNull(arr[2][0]);
            assertArrayEquals(new Integer[] { 0, 5 }, arr[2][1]);
        }

        @Test
        void fFF_replaceIf_valid() {
            Integer[][][] arr = { { { 1, 2, null } }, { { 3, null, 5 } } };
            Arrays.fff.replaceIf(arr, val -> val == null, 0);
            assertEquals(1, arr[0][0][0]);
            assertEquals(2, arr[0][0][1]);
            assertEquals(0, arr[0][0][2]);
            assertEquals(3, arr[1][0][0]);
            assertEquals(0, arr[1][0][1]);
            assertEquals(5, arr[1][0][2]);
        }

        @Test
        void floatReplaceIfWithNaN() throws Exception {
            float[] a1 = { 1.0f, Float.NaN, 3.0f, Float.NaN };
            Arrays.replaceIf(a1, Float::isNaN, 0.0f);
            assertArrayEquals(new float[] { 1.0f, 0.0f, 3.0f, 0.0f }, a1, 0.0f);
        }

        @Test
        void objectReplacementStoreFailureRetainsEarlierRows() {
            final Object[][] grid = { { "first" }, new String[] { "second" }, { "third" } };
            final List<Object> visited = new ArrayList<>();

            assertThrows(ArrayStoreException.class, () -> Arrays.ff.replaceIf(grid, value -> {
                visited.add(value);
                return true;
            }, Integer.valueOf(1)));

            assertEquals(List.of("first", "second"), visited);
            assertArrayEquals(new Object[] { 1 }, grid[0]);
            assertArrayEquals(new Object[] { "second" }, grid[1]);
            assertArrayEquals(new Object[] { "third" }, grid[2]);

            final Object[][][] cube = { null, {}, { null, {}, { "first" }, new String[] { "second" } }, { { "third" } } };
            final List<Object> cubeVisited = new ArrayList<>();

            assertThrows(ArrayStoreException.class, () -> Arrays.fff.replaceIf(cube, value -> {
                cubeVisited.add(value);
                return true;
            }, Integer.valueOf(9)));

            assertEquals(List.of("first", "second"), cubeVisited);
            assertArrayEquals(new Object[] { 9 }, cube[2][2]);
            assertArrayEquals(new Object[] { "second" }, cube[2][3]);
            assertArrayEquals(new Object[] { "third" }, cube[3][0]);
        }

        @ParameterizedTest(name = "{0}, dimension {1}: replaceIf skips null and empty sub-arrays")
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#nestedPrimitiveArrayCases")
        void replaceIf_raggedInput_skipsNullAndEmptySubArrays(Class<?> elementType, int dimensions) throws Throwable {
            Object row = primitiveArray(elementType, 1, 2);
            Object rows = nestedArray(elementType, 2, null, primitiveArray(elementType), row);
            Object input = dimensions == 2 ? rows : nestedArray(elementType, 3, null, nestedArray(elementType, 2), rows);
            java.lang.reflect.Method method = arrayMethod("replaceIf", elementType, dimensions, 3);
            Object targetMatch = primitiveValue(elementType, 1);
            Object replacement = primitiveValue(elementType, 5);
            int[] calls = { 0 };
            Object predicate = callback(method.getParameterTypes()[1], values -> {
                calls[0]++;
                return targetMatch.equals(values[0]);
            });

            invokeArrayMethod(method, input, predicate, replacement);

            assertEquals(2, calls[0]);
            assertEquals(replacement, java.lang.reflect.Array.get(row, 0));
            assertEquals(primitiveValue(elementType, 2), java.lang.reflect.Array.get(row, 1));
            assertNull(java.lang.reflect.Array.get(rows, 0));
            assertEquals(0, java.lang.reflect.Array.getLength(java.lang.reflect.Array.get(rows, 1)));
        }

        @Test
        void replaceIf() throws Exception {
            // Test replacing null values
            Integer[][] array = { { 1, null, 3 }, { null, 5, 6 } };
            ff.replaceIf(array, val -> val == null, 0);
            assertArrayEquals(new Integer[] { 1, 0, 3 }, array[0]);
            assertArrayEquals(new Integer[] { 0, 5, 6 }, array[1]);

            // Test replacing based on condition
            Integer[][] array2 = { { 1, 2, 3 }, { 4, 5, 6 } };
            ff.replaceIf(array2, val -> val > 3, -1);
            assertArrayEquals(new Integer[] { 1, 2, 3 }, array2[0]);
            assertArrayEquals(new Integer[] { -1, -1, -1 }, array2[1]);

            // Test with null array
            Integer[][] nullArray = null;
            ff.replaceIf(nullArray, val -> val == null, 0); // Should not throw

            // Test with empty array
            Integer[][] emptyArray = {};
            ff.replaceIf(emptyArray, val -> val == null, 0); // Should not throw

            // Test with array containing null sub-arrays
            Integer[][] arrayWithNulls = { { 1, 2 }, null, { 3, 4 } };
            ff.replaceIf(arrayWithNulls, val -> val > 2, 0);
            assertArrayEquals(new Integer[] { 1, 2 }, arrayWithNulls[0]);
            assertNull(arrayWithNulls[1]);
            assertArrayEquals(new Integer[] { 0, 0 }, arrayWithNulls[2]);

            // Test with String array
            String[][] stringArray = { { "a", "b", null }, { "c", null, "d" } };
            ff.replaceIf(stringArray, val -> val == null, "empty");
            assertArrayEquals(new String[] { "a", "b", "empty" }, stringArray[0]);
            assertArrayEquals(new String[] { "c", "empty", "d" }, stringArray[1]);
        }

        @Test
        void replaceIf_1D_boolean_normal() {
            boolean[] arr = { true, false, true, false };
            Arrays.replaceIf(arr, b -> b, false);
            assertFalse(arr[0]);
            assertFalse(arr[1]);
            assertFalse(arr[2]);
            assertFalse(arr[3]);
        }

        @Test
        void replaceIf_1D_boolean_null() {
            boolean[] arr = null;
            assertDoesNotThrow(() -> Arrays.replaceIf(arr, b -> b, false));
        }

        @Test
        void replaceIf_1D_byte_normal() {
            byte[] arr = { 1, 2, 3, 4, 5 };
            Arrays.replaceIf(arr, b -> b % 2 == 0, (byte) 0);
            assertEquals(1, arr[0]);
            assertEquals(0, arr[1]);
            assertEquals(3, arr[2]);
            assertEquals(0, arr[3]);
            assertEquals(5, arr[4]);
        }

        @Test
        void replaceIf_1D_char_normal() {
            char[] arr = { 'a', 'b', 'c', 'd' };
            Arrays.replaceIf(arr, c -> c < 'c', 'x');
            assertEquals('x', arr[0]);
            assertEquals('x', arr[1]);
            assertEquals('c', arr[2]);
            assertEquals('d', arr[3]);
        }

        @Test
        void replaceIf_1D_double_normal() {
            double[] arr = { 1.5, 2.5, 3.5, 4.5 };
            Arrays.replaceIf(arr, d -> d > 3.0, 0.0);
            assertEquals(1.5, arr[0], 0.001);
            assertEquals(2.5, arr[1], 0.001);
            assertEquals(0.0, arr[2], 0.001);
            assertEquals(0.0, arr[3], 0.001);
        }

        @Test
        void replaceIf_1D_double_null() {
            double[] arr = null;
            assertDoesNotThrow(() -> Arrays.replaceIf(arr, d -> d > 0, 0.0));
        }

        @Test
        void replaceIf_1D_float_normal() {
            float[] arr = { 1.0f, 2.0f, 3.0f, 4.0f };
            Arrays.replaceIf(arr, f -> f > 2.5f, 0.0f);
            assertEquals(1.0f, arr[0], 0.001f);
            assertEquals(2.0f, arr[1], 0.001f);
            assertEquals(0.0f, arr[2], 0.001f);
            assertEquals(0.0f, arr[3], 0.001f);
        }

        @Test
        void replaceIf_1D_int_normal() {
            int[] arr = { 1, 2, 3, 4, 5 };
            Arrays.replaceIf(arr, i -> i > 3, 0);
            assertEquals(1, arr[0]);
            assertEquals(2, arr[1]);
            assertEquals(3, arr[2]);
            assertEquals(0, arr[3]);
            assertEquals(0, arr[4]);
        }

        @Test
        void replaceIf_1D_int_null() {
            int[] arr = null;
            assertDoesNotThrow(() -> Arrays.replaceIf(arr, i -> i > 0, 0));
        }

        @Test
        void replaceIf_1D_long_normal() {
            long[] arr = { 100L, 200L, 300L, 400L };
            Arrays.replaceIf(arr, l -> l >= 300L, 0L);
            assertEquals(100L, arr[0]);
            assertEquals(200L, arr[1]);
            assertEquals(0L, arr[2]);
            assertEquals(0L, arr[3]);
        }

        @Test
        void replaceIf_1D_short_normal() {
            short[] arr = { 10, 20, 30, 40 };
            Arrays.replaceIf(arr, s -> s > 20, (short) 0);
            assertEquals(10, arr[0]);
            assertEquals(20, arr[1]);
            assertEquals(0, arr[2]);
            assertEquals(0, arr[3]);
        }

        @Test
        void replaceIf_2D_boolean_normal() {
            boolean[][] arr = { { true, false }, { false, true } };
            Arrays.replaceIf(arr, b -> !b, true);
            assertTrue(arr[0][0]);
            assertTrue(arr[0][1]);
            assertTrue(arr[1][0]);
            assertTrue(arr[1][1]);
        }

        @Test
        void replaceIf_2D_byte_normal() {
            byte[][] arr = { { 1, 2, 3 }, { 4, 5, 6 } };
            Arrays.replaceIf(arr, b -> b > 3, (byte) 99);
            assertEquals(1, arr[0][0]);
            assertEquals(2, arr[0][1]);
            assertEquals(99, arr[1][0]);
        }

        @Test
        void replaceIf_2D_char_normal() {
            char[][] arr = { { 'a', 'b' }, { 'c', 'd' } };
            Arrays.replaceIf(arr, c -> c == 'b' || c == 'd', 'z');
            assertEquals('a', arr[0][0]);
            assertEquals('z', arr[0][1]);
            assertEquals('c', arr[1][0]);
            assertEquals('z', arr[1][1]);
        }

        @Test
        void replaceIf_2D_double_normal() {
            double[][] arr = { { 10.5, 20.5 }, { 30.5, 40.5 } };
            Arrays.replaceIf(arr, d -> d < 25.0, 100.0);
            assertEquals(100.0, arr[0][0], 0.001);
            assertEquals(100.0, arr[0][1], 0.001);
            assertEquals(30.5, arr[1][0], 0.001);
            assertEquals(40.5, arr[1][1], 0.001);
        }

        @Test
        void replaceIf_2D_float_normal() {
            float[][] arr = { { 1.5f, 2.5f }, { 3.5f, 4.5f } };
            Arrays.replaceIf(arr, f -> f < 3.0f, 9.9f);
            assertEquals(9.9f, arr[0][0], 0.001f);
            assertEquals(9.9f, arr[0][1], 0.001f);
            assertEquals(3.5f, arr[1][0], 0.001f);
            assertEquals(4.5f, arr[1][1], 0.001f);
        }

        @Test
        void replaceIf_2D_int_normal() {
            int[][] arr = { { 1, 2, 3 }, { 4, 5, 6 } };
            Arrays.replaceIf(arr, i -> i % 2 == 0, -1);
            assertEquals(1, arr[0][0]);
            assertEquals(-1, arr[0][1]);
            assertEquals(3, arr[0][2]);
            assertEquals(-1, arr[1][0]);
        }

        @Test
        void replaceIf_2D_long_normal() {
            long[][] arr = { { 1000L, 2000L }, { 3000L, 4000L } };
            Arrays.replaceIf(arr, l -> l < 3000L, 999L);
            assertEquals(999L, arr[0][0]);
            assertEquals(999L, arr[0][1]);
            assertEquals(3000L, arr[1][0]);
            assertEquals(4000L, arr[1][1]);
        }

        @Test
        void replaceIf_2D_short_normal() {
            short[][] arr = { { 100, 200 }, { 300, 400 } };
            Arrays.replaceIf(arr, s -> s >= 300, (short) 999);
            assertEquals(100, arr[0][0]);
            assertEquals(200, arr[0][1]);
            assertEquals(999, arr[1][0]);
            assertEquals(999, arr[1][1]);
        }

        @Test
        void replaceIf_3D_boolean_normal() {
            boolean[][][] arr = { { { true, false } } };
            Arrays.replaceIf(arr, b -> b, false);
            assertFalse(arr[0][0][0]);
            assertFalse(arr[0][0][1]);
        }

        @Test
        void replaceIf_3D_byte_normal() {
            byte[][][] arr = { { { 10, 20, 30 } } };
            Arrays.replaceIf(arr, b -> b >= 20, (byte) 0);
            assertEquals(10, arr[0][0][0]);
            assertEquals(0, arr[0][0][1]);
            assertEquals(0, arr[0][0][2]);
        }

        @Test
        void replaceIf_3D_char_normal() {
            char[][][] arr = { { { 'p', 'q' } } };
            Arrays.replaceIf(arr, c -> c == 'p', 'r');
            assertEquals('r', arr[0][0][0]);
            assertEquals('q', arr[0][0][1]);
        }

        @Test
        void replaceIf_3D_double_normal() {
            double[][][] arr = { { { 5.5, 10.5 } } };
            Arrays.replaceIf(arr, d -> d == 10.5, 99.9);
            assertEquals(5.5, arr[0][0][0], 0.001);
            assertEquals(99.9, arr[0][0][1], 0.001);
        }

        @Test
        void replaceIf_3D_float_normal() {
            float[][][] arr = { { { 10.0f, 20.0f } } };
            Arrays.replaceIf(arr, f -> f == 20.0f, 200.0f);
            assertEquals(10.0f, arr[0][0][0], 0.001f);
            assertEquals(200.0f, arr[0][0][1], 0.001f);
        }

        @Test
        void replaceIf_3D_int_normal() {
            int[][][] arr = { { { 10, 20, 30 } } };
            Arrays.replaceIf(arr, i -> i == 20, 200);
            assertEquals(10, arr[0][0][0]);
            assertEquals(200, arr[0][0][1]);
            assertEquals(30, arr[0][0][2]);
        }

        @Test
        void replaceIf_3D_long_normal() {
            long[][][] arr = { { { 50L, 100L, 150L } } };
            Arrays.replaceIf(arr, l -> l == 100L, 999L);
            assertEquals(50L, arr[0][0][0]);
            assertEquals(999L, arr[0][0][1]);
            assertEquals(150L, arr[0][0][2]);
        }

        @Test
        void replaceIf_3D_short_normal() {
            short[][][] arr = { { { 50, 60, 70 } } };
            Arrays.replaceIf(arr, s -> s == 60, (short) 100);
            assertEquals(50, arr[0][0][0]);
            assertEquals(100, arr[0][0][1]);
            assertEquals(70, arr[0][0][2]);
        }

        @Test
        void replaceIf_allMatches() {
            int[] a = { 2, 4, 6, 8 };
            Arrays.replaceIf(a, i -> i % 2 == 0, 0);

            assertArrayEquals(new int[] { 0, 0, 0, 0 }, a);
        }

        @Test
        void replaceIf_boolean_1D_null() {
            boolean[] arr = null;
            Arrays.replaceIf(arr, b -> b, false);
            assertNull(arr);
        }

        @Test
        void replaceIf_boolean_1D_valid() {
            boolean[] arr = { true, false, true, false };
            Arrays.replaceIf(arr, b -> b, false);
            assertArrayEquals(new boolean[] { false, false, false, false }, arr);
        }

        @Test
        void replaceIf_boolean_2D_valid() {
            boolean[][] arr = { { true, false }, { true, true } };
            Arrays.replaceIf(arr, b -> !b, true);
            assertArrayEquals(new boolean[] { true, true }, arr[0]);
            assertArrayEquals(new boolean[] { true, true }, arr[1]);
        }

        @Test
        void replaceIf_boolean_2D_withNullSub() {
            final boolean[][] a = { { true, false, true }, null };
            Arrays.replaceIf(a, b -> b, false);
            assertArrayEquals(new boolean[] { false, false, false }, a[0]);
            assertNull(a[1]);
        }

        @Test
        void replaceIf_boolean2D() {
            boolean[][] a = { { true, false }, { true, false } };
            Arrays.replaceIf(a, b -> b, false);

            assertFalse(a[0][0]);
            assertFalse(a[0][1]);
            assertFalse(a[1][0]);
            assertFalse(a[1][1]);
        }

        @Test
        void replaceIf_boolean2DArray() {
            // Test with normal two-dimensional array
            boolean[][] arr = { { true, false }, { true, true } };
            Arrays.replaceIf(arr, b -> b, false);
            assertArrayEquals(new boolean[] { false, false }, arr[0]);
            assertArrayEquals(new boolean[] { false, false }, arr[1]);

            // Test with empty two-dimensional array
            boolean[][] emptyArr = {};
            Arrays.replaceIf(emptyArr, b -> b, false);
            assertEquals(0, emptyArr.length);
        }

        @Test
        void replaceIf_boolean3D() {
            boolean[][][] a = { { { true, false, true } } };
            Arrays.replaceIf(a, b -> b, false);

            assertFalse(a[0][0][0]);
            assertFalse(a[0][0][1]);
            assertFalse(a[0][0][2]);
        }

        @Test
        void replaceIf_boolean3DArray() {
            // Test with normal three-dimensional array
            boolean[][][] arr = { { { true, false } }, { { false, true } } };
            Arrays.replaceIf(arr, b -> !b, true);
            assertArrayEquals(new boolean[] { true, true }, arr[0][0]);
            assertArrayEquals(new boolean[] { true, true }, arr[1][0]);

            // Test with empty three-dimensional array
            boolean[][][] emptyArr = {};
            Arrays.replaceIf(emptyArr, b -> b, false);
            assertEquals(0, emptyArr.length);
        }

        @Test
        void replaceIf_booleanArray() {
            // Test replacing all true values with false
            boolean[] arr = { true, false, true, false, true };
            Arrays.replaceIf(arr, b -> b, false);
            assertArrayEquals(new boolean[] { false, false, false, false, false }, arr);

            // Test replacing all false values with true
            boolean[] arr2 = { true, false, true, false };
            Arrays.replaceIf(arr2, b -> !b, true);
            assertArrayEquals(new boolean[] { true, true, true, true }, arr2);

            // Test with empty array
            boolean[] emptyArr = {};
            Arrays.replaceIf(emptyArr, b -> b, false);
            assertArrayEquals(new boolean[] {}, emptyArr);

            // Test with no matches
            boolean[] noMatch = { false, false, false };
            Arrays.replaceIf(noMatch, b -> b, false);
            assertArrayEquals(new boolean[] { false, false, false }, noMatch);
        }

        @Test
        void replaceIf_booleanArray_values_true_false_true_false_true() {
            boolean[] a = { true, false, true, false, true };
            Arrays.replaceIf(a, b -> b, false);

            assertArrayEquals(new boolean[] { false, false, false, false, false }, a);
        }

        @Test
        void replaceIf_booleanArrayEmpty() {
            boolean[] arr = {};
            Arrays.replaceIf(arr, b -> true, false);
            assertEquals(0, arr.length);
        }

        @Test
        void replaceIf_booleanArrayNull() {
            assertDoesNotThrow(() -> Arrays.replaceIf((boolean[]) null, b -> true, false));
        }

        @Test
        void replaceIf_byte_basic() {
            final byte[] a = { 1, 2, 3 };
            Arrays.replaceIf(a, b -> b > 1, (byte) 9);
            assertArrayEquals(new byte[] { 1, 9, 9 }, a);
        }

        @Test
        void replaceIf_byte2D() {
            byte[][] a = { { 1, 2, 3 }, { 4, 5, 6 } };
            Arrays.replaceIf(a, b -> b % 2 == 0, (byte) 0);

            assertEquals(1, a[0][0]);
            assertEquals(0, a[0][1]);
            assertEquals(3, a[0][2]);
            assertEquals(0, a[1][0]);
            assertEquals(5, a[1][1]);
            assertEquals(0, a[1][2]);
        }

        @Test
        void replaceIf_byte3D() {
            byte[][][] a = { { { 1, 2, 3, 4, 5 } } };
            Arrays.replaceIf(a, b -> b > 3, (byte) 9);

            assertEquals(1, a[0][0][0]);
            assertEquals(2, a[0][0][1]);
            assertEquals(3, a[0][0][2]);
            assertEquals(9, a[0][0][3]);
            assertEquals(9, a[0][0][4]);
        }

        @Test
        void replaceIf_byteArray() {
            byte[] a = { 1, 2, 3, 4, 5 };
            Arrays.replaceIf(a, b -> b > 3, (byte) 0);

            assertArrayEquals(new byte[] { 1, 2, 3, 0, 0 }, a);
        }

        @Test
        void replaceIf_char_1D_valid() {
            char[] arr = { 'a', 'b', 'a', 'c' };
            Arrays.replaceIf(arr, c -> c == 'a', 'X');
            assertArrayEquals(new char[] { 'X', 'b', 'X', 'c' }, arr);
        }

        @Test
        void replaceIf_char_2D_valid() {
            char[][] arr = { { 'a', 'b' }, { 'a', 'a' } };
            Arrays.replaceIf(arr, c -> c == 'a', 'Z');
            assertArrayEquals(new char[] { 'Z', 'b' }, arr[0]);
            assertArrayEquals(new char[] { 'Z', 'Z' }, arr[1]);
        }

        @Test
        void replaceIf_char_basic() {
            final char[] a = { 'a', 'b', 'c' };
            Arrays.replaceIf(a, c -> c == 'b', 'X');
            assertArrayEquals(new char[] { 'a', 'X', 'c' }, a);
        }

        @Test
        void replaceIf_char2D() {
            char[][] a = { { 'a', 'b' }, { 'c', 'd' } };
            Arrays.replaceIf(a, c -> c == 'b' || c == 'd', 'x');

            assertEquals('a', a[0][0]);
            assertEquals('x', a[0][1]);
            assertEquals('c', a[1][0]);
            assertEquals('x', a[1][1]);
        }

        @Test
        void replaceIf_char3D() {
            char[][][] a = { { { 'a', 'b', 'c' } } };
            Arrays.replaceIf(a, c -> c == 'b', 'z');

            assertEquals('a', a[0][0][0]);
            assertEquals('z', a[0][0][1]);
            assertEquals('c', a[0][0][2]);
        }

        @Test
        void replaceIf_charArray() {
            char[] a = { 'a', 'b', 'c', 'd' };
            Arrays.replaceIf(a, c -> c == 'b' || c == 'd', 'x');

            assertArrayEquals(new char[] { 'a', 'x', 'c', 'x' }, a);
        }

        @Test
        void replaceIf_charArray_values_a_b_c_a() {
            char[] arr = { 'a', 'b', 'c', 'a' };
            Arrays.replaceIf(arr, c -> c == 'a', 'x');

            assertArrayEquals(new char[] { 'x', 'b', 'c', 'x' }, arr);
        }

        @Test
        void replaceIf_double_naNReplacement_isWritten() {
            final double[] a = { 1.0, 2.0, 3.0 };
            Arrays.replaceIf(a, d -> d == 2.0, Double.NaN);
            assertEquals(1.0, a[0], 0.0);
            assertTrue(Double.isNaN(a[1]), "Element at index 1 should be NaN");
            assertEquals(3.0, a[2], 0.0);
        }

        @Test
        void replaceIf_double_predicateOnNaN_quirk() {
            // NaN != NaN. A predicate `d -> d == Double.NaN` will NEVER match NaN.
            // Use Double.isNaN(d) instead.
            final double[] a = { 1.0, Double.NaN, 3.0 };
            Arrays.replaceIf(a, d -> d == Double.NaN, -1.0); // bogus predicate
            // Nothing replaced — because NaN == NaN is false
            assertEquals(1.0, a[0], 0.0);
            assertTrue(Double.isNaN(a[1]));
            assertEquals(3.0, a[2], 0.0);

            // Now use proper Double.isNaN predicate — NaN gets replaced
            Arrays.replaceIf(a, Double::isNaN, -1.0);
            assertEquals(-1.0, a[1], 0.0);
        }

        @Test
        void replaceIf_double2D() {
            double[][] a = { { 1.0, 2.0, 3.0 }, { 4.0, 5.0, 6.0 } };
            Arrays.replaceIf(a, d -> d < 3.0, 0.0);

            assertEquals(0.0, a[0][0], 0.0001);
            assertEquals(0.0, a[0][1], 0.0001);
            assertEquals(3.0, a[0][2], 0.0001);
            assertEquals(4.0, a[1][0], 0.0001);
        }

        @Test
        void replaceIf_double3D() {
            double[][][] a = { { { 1.1, 2.2, 3.3, 4.4 } } };
            Arrays.replaceIf(a, d -> d > 3.0, 0.0);

            assertEquals(1.1, a[0][0][0], 0.0001);
            assertEquals(2.2, a[0][0][1], 0.0001);
            assertEquals(0.0, a[0][0][2], 0.0001);
            assertEquals(0.0, a[0][0][3], 0.0001);
        }

        @Test
        void replaceIf_doubleArray() {
            double[] a = { 1.0, 2.0, 3.0, 4.0, 5.0 };
            Arrays.replaceIf(a, d -> d > 3.0, 0.0);

            assertArrayEquals(new double[] { 1.0, 2.0, 3.0, 0.0, 0.0 }, a, 0.0001);
        }

        @Test
        void replaceIf_emptyArray() {
            boolean[] empty = new boolean[0];
            Arrays.replaceIf(empty, b -> true, false);
            assertEquals(0, empty.length);
        }

        @Test
        void replaceIf_float_naNReplacement() {
            final float[] a = { 1.0f, 2.0f };
            Arrays.replaceIf(a, f -> f == 1.0f, Float.NaN);
            assertTrue(Float.isNaN(a[0]));
            assertEquals(2.0f, a[1], 0.0f);
        }

        @Test
        void replaceIf_float2D() {
            float[][] a = { { 1.0f, 2.0f }, { 3.0f, 4.0f } };
            Arrays.replaceIf(a, f -> f > 2.5f, 0.0f);

            assertEquals(1.0f, a[0][0], 0.0001f);
            assertEquals(2.0f, a[0][1], 0.0001f);
            assertEquals(0.0f, a[1][0], 0.0001f);
            assertEquals(0.0f, a[1][1], 0.0001f);
        }

        @Test
        void replaceIf_float3D() {
            float[][][] a = { { { 1.0f, 2.0f, 3.0f } } };
            Arrays.replaceIf(a, f -> f >= 2.0f, 0.0f);

            assertEquals(1.0f, a[0][0][0], 0.0001f);
            assertEquals(0.0f, a[0][0][1], 0.0001f);
            assertEquals(0.0f, a[0][0][2], 0.0001f);
        }

        @Test
        void replaceIf_floatArray() {
            float[] a = { 1.0f, 2.0f, 3.0f, 4.0f };
            Arrays.replaceIf(a, f -> f > 2.5f, 0.0f);

            assertArrayEquals(new float[] { 1.0f, 2.0f, 0.0f, 0.0f }, a, 0.0001f);
        }

        @Test
        void replaceIf_int_2D_withNullSubArrays_skipped() {
            final int[][] a = { { 1, 2, 3 }, null, { 4, 5 } };
            Arrays.replaceIf(a, i -> i % 2 == 0, 0);
            assertArrayEquals(new int[] { 1, 0, 3 }, a[0]);
            assertNull(a[1]);
            assertArrayEquals(new int[] { 0, 5 }, a[2]);
        }

        @Test
        void replaceIf_int_3D_withNullSubArrays_skipped() {
            final int[][][] a = { { { 1, 2 }, null }, null, { { 3, 4 } } };
            Arrays.replaceIf(a, i -> i > 2, 99);
            assertArrayEquals(new int[] { 1, 2 }, a[0][0]);
            assertNull(a[0][1]);
            assertNull(a[1]);
            assertArrayEquals(new int[] { 99, 99 }, a[2][0]);
        }

        @Test
        void replaceIf_int_null_isNoOp() {
            assertDoesNotThrow(() -> Arrays.replaceIf((int[]) null, i -> true, 999));
        }

        @Test
        void replaceIf_int_predicateMatchesAll_allReplaced() {
            final int[] a = { 1, 2, 3 };
            Arrays.replaceIf(a, i -> true, -1);
            assertArrayEquals(new int[] { -1, -1, -1 }, a);
        }

        @Test
        void replaceIf_int_predicateMatchesNone_unchanged() {
            final int[] a = { 1, 2, 3 };
            Arrays.replaceIf(a, i -> i > 100, 0);
            assertArrayEquals(new int[] { 1, 2, 3 }, a);
        }

        @Test
        void replaceIf_int2D() {
            int[][] a = { { 1, 2, 3 }, { 4, 5, 6 } };
            Arrays.replaceIf(a, i -> i % 2 == 0, 0);

            assertEquals(1, a[0][0]);
            assertEquals(0, a[0][1]);
            assertEquals(3, a[0][2]);
            assertEquals(0, a[1][0]);
        }

        @Test
        void replaceIf_int3D() {
            int[][][] a = { { { 1, 2, 3, 4, 5 } } };
            Arrays.replaceIf(a, i -> i > 3, 99);

            assertEquals(1, a[0][0][0]);
            assertEquals(2, a[0][0][1]);
            assertEquals(3, a[0][0][2]);
            assertEquals(99, a[0][0][3]);
            assertEquals(99, a[0][0][4]);
        }

        @Test
        void replaceIf_intArray() {
            int[] a = { 1, 2, 3, 4, 5 };
            Arrays.replaceIf(a, i -> i % 2 == 0, 0);

            assertArrayEquals(new int[] { 1, 0, 3, 0, 5 }, a);
        }

        @Test
        void replaceIf_long_2D_basic() {
            final long[][] a = { { 1L, 2L }, { 3L, 4L } };
            Arrays.replaceIf(a, l -> l % 2 == 0, 999L);
            assertArrayEquals(new long[] { 1L, 999L }, a[0]);
            assertArrayEquals(new long[] { 3L, 999L }, a[1]);
        }

        @Test
        void replaceIf_long2D() {
            long[][] a = { { 100L, 200L }, { 300L, 400L } };
            Arrays.replaceIf(a, l -> l >= 300L, 0L);

            assertEquals(100L, a[0][0]);
            assertEquals(200L, a[0][1]);
            assertEquals(0L, a[1][0]);
            assertEquals(0L, a[1][1]);
        }

        @Test
        void replaceIf_long3D() {
            long[][][] a = { { { 100L, 200L, 300L } } };
            Arrays.replaceIf(a, l -> l == 200L, 999L);

            assertEquals(100L, a[0][0][0]);
            assertEquals(999L, a[0][0][1]);
            assertEquals(300L, a[0][0][2]);
        }

        @Test
        void replaceIf_longArray() {
            long[] a = { 100L, 200L, 300L };
            Arrays.replaceIf(a, l -> l == 200L, 0L);

            assertArrayEquals(new long[] { 100L, 0L, 300L }, a);
        }

        @Test
        void replaceIf_noMatches() {
            int[] a = { 1, 3, 5, 7 };
            Arrays.replaceIf(a, i -> i % 2 == 0, 0);

            assertArrayEquals(new int[] { 1, 3, 5, 7 }, a);
        }

        @Test
        void replaceIf_predicateThrows_propagates() {
            final int[] a = { 1, 2, 3 };
            assertThrows(RuntimeException.class, () -> Arrays.replaceIf(a, i -> {
                if (i == 2) {
                    throw new RuntimeException("boom");
                }
                return false;
            }, 0));
            // Before exception, only one element was tested and not replaced
            assertArrayEquals(new int[] { 1, 2, 3 }, a);
        }

        @Test
        void replaceIf_short_basic() {
            final short[] a = { 1, 2, 3 };
            Arrays.replaceIf(a, s -> s == 2, (short) 99);
            assertArrayEquals(new short[] { 1, 99, 3 }, a);
        }

        @Test
        void replaceIf_short2D() {
            short[][] a = { { 10, 20, 30 }, { 40, 50, 60 } };
            Arrays.replaceIf(a, s -> s > 30, (short) 0);

            assertEquals(10, a[0][0]);
            assertEquals(20, a[0][1]);
            assertEquals(30, a[0][2]);
            assertEquals(0, a[1][0]);
            assertEquals(0, a[1][1]);
            assertEquals(0, a[1][2]);
        }

        @Test
        void replaceIf_short3D() {
            short[][][] a = { { { 10, 20, 30, 40 } } };
            Arrays.replaceIf(a, s -> s <= 20, (short) 0);

            assertEquals(0, a[0][0][0]);
            assertEquals(0, a[0][0][1]);
            assertEquals(30, a[0][0][2]);
            assertEquals(40, a[0][0][3]);
        }

        @Test
        void replaceIf_shortArray() {
            short[] a = { 10, 20, 30, 40 };
            Arrays.replaceIf(a, s -> s >= 30, (short) 0);

            assertArrayEquals(new short[] { 10, 20, 0, 0 }, a);
        }

        @Test
        void replaceIf_values_1_2_null_3_null_5() throws Exception {
            // Test replacing null values
            Integer[][][] arr = { { { 1, 2, null } }, { { 3, null, 5 } } };
            fff.replaceIf(arr, val -> val == null, 0);
            assertEquals(1, arr[0][0][0]);
            assertEquals(2, arr[0][0][1]);
            assertEquals(0, arr[0][0][2]);
            assertEquals(3, arr[1][0][0]);
            assertEquals(0, arr[1][0][1]);
            assertEquals(5, arr[1][0][2]);

            // Test replacing based on condition
            Integer[][][] arr2 = { { { 1, 2, 3 } }, { { 4, 5, 6 } } };
            fff.replaceIf(arr2, val -> val > 3, -1);
            assertEquals(1, arr2[0][0][0]);
            assertEquals(2, arr2[0][0][1]);
            assertEquals(3, arr2[0][0][2]);
            assertEquals(-1, arr2[1][0][0]);
            assertEquals(-1, arr2[1][0][1]);
            assertEquals(-1, arr2[1][0][2]);

            // Test with empty array
            Integer[][][] emptyArr = new Integer[0][][];
            fff.replaceIf(emptyArr, val -> val == null, 0);
            assertEquals(0, emptyArr.length);

            // Test with String array
            String[][][] strArr = { { { "apple", "banana" } }, { { "cat", "dog" } } };
            fff.replaceIf(strArr, str -> str.length() > 3, "***");
            assertEquals("***", strArr[0][0][0]);
            assertEquals("***", strArr[0][0][1]);
            assertEquals("cat", strArr[1][0][0]);
            assertEquals("dog", strArr[1][0][1]);
        }

        @Test
        void replaceIfObservesEarlierReplacementsInSharedRows() {
            final int[] row = { 1, 2 };
            final int[][][] cube = { { row }, null, { row } };
            final List<Integer> visitedNumbers = new ArrayList<>();

            Arrays.replaceIf(cube, value -> {
                visitedNumbers.add(value);
                return value > 0;
            }, 0);

            assertEquals(List.of(1, 2, 0, 0), visitedNumbers);
            assertArrayEquals(new int[] { 0, 0 }, row);

            final String[] words = { "old" };
            final String[][] grid = { words, null, words };
            final List<String> visitedWords = new ArrayList<>();

            Arrays.ff.replaceIf(grid, value -> {
                visitedWords.add(value);
                return value.equals("old");
            }, "new");

            assertEquals(List.of("old", "new"), visitedWords);
            assertArrayEquals(new String[] { "new" }, words);
        }

        @Test
        void replacementCallbackFailureRetainsEarlierRowsAndStopsTraversal() {
            final int[][] grid = { { 1, 2 }, null, { 3, 4 }, { 5 } };
            final IOException failure = new IOException("stop replacing");
            final List<Integer> visited = new ArrayList<>();

            assertSame(failure, assertThrows(IOException.class, () -> Arrays.replaceIf(grid, value -> {
                visited.add(value);
                if (value == 4) {
                    throw failure;
                }
                return true;
            }, 0)));

            assertEquals(List.of(1, 2, 3, 4), visited);
            assertArrayEquals(new int[] { 0, 0 }, grid[0]);
            assertArrayEquals(new int[] { 0, 4 }, grid[2]);
            assertArrayEquals(new int[] { 5 }, grid[3]);
        }
    }

    @Nested
    class MutateViaFlatArrayTests {

        @ParameterizedTest(name = "{0}, dimension {1}: empty flat mutation")
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#nestedPrimitiveArrayCases")
        void mutateViaFlatArray_nullOrEmptyOuterArray_skipsAction(Class<?> elementType, int dimensions) throws Throwable {
            java.lang.reflect.Method method = arrayMethod("mutateViaFlatArray", elementType, dimensions, 2);
            int[] calls = { 0 };
            Object action = callback(method.getParameterTypes()[1], values -> {
                calls[0]++;
                return null;
            });
            invokeArrayMethod(method, null, action);
            invokeArrayMethod(method, java.lang.reflect.Array.newInstance(elementType, new int[dimensions]), action);
            assertEquals(0, calls[0]);
        }

        @ParameterizedTest(name = "{0}, dimension {1}: ragged flat mutation")
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#nestedPrimitiveArrayCases")
        void mutateViaFlatArray_raggedInput_updatesValuesAndPreservesEmptyBranches(Class<?> elementType, int dimensions) throws Throwable {
            Object row = primitiveArray(elementType, 1, 2);
            Object rows = nestedArray(elementType, 2, null, primitiveArray(elementType), row);
            Object input = dimensions == 2 ? rows : nestedArray(elementType, 3, null, nestedArray(elementType, 2), rows);
            java.lang.reflect.Method method = arrayMethod("mutateViaFlatArray", elementType, dimensions, 2);
            int[] calls = { 0 };
            Object action = callback(method.getParameterTypes()[1], values -> {
                calls[0]++;
                Object flat = values[0];
                assertEquals(2, java.lang.reflect.Array.getLength(flat));
                assertEquals(primitiveValue(elementType, 1), java.lang.reflect.Array.get(flat, 0));
                assertEquals(primitiveValue(elementType, 2), java.lang.reflect.Array.get(flat, 1));
                java.lang.reflect.Array.set(flat, 0, primitiveValue(elementType, 3));
                java.lang.reflect.Array.set(flat, 1, primitiveValue(elementType, 4));
                return null;
            });
            invokeArrayMethod(method, input, action);
            assertEquals(1, calls[0]);
            assertEquals(primitiveValue(elementType, 3), java.lang.reflect.Array.get(row, 0));
            assertEquals(primitiveValue(elementType, 4), java.lang.reflect.Array.get(row, 1));
            assertNull(java.lang.reflect.Array.get(rows, 0));
            assertEquals(0, java.lang.reflect.Array.getLength(java.lang.reflect.Array.get(rows, 1)));
            assertSame(row, java.lang.reflect.Array.get(rows, 2));
        }

        @Test
        void ff_mutateViaFlatArray_assignableValue_succeeds() {
            final Object[][] a = { new Object[] { 3, 1 }, new Object[] { 2 } };

            Arrays.ff.mutateViaFlatArray(a, flat -> java.util.Arrays.sort(flat));

            assertArrayEquals(new Object[] { 1, 2 }, a[0]);
            assertArrayEquals(new Object[] { 3 }, a[1]);
        }

        @Test
        void ff_mutateViaFlatArray_narrowerRowType_throwsArrayStoreException() {
            // flatten() allocates by the OUTER component type (Object[]), so storing an Integer is
            // legal in the flat array but illegal for the String[] row it is copied back into.
            final Object[][] a = { new String[] { "x", "y" } };

            assertThrows(ArrayStoreException.class, () -> Arrays.ff.mutateViaFlatArray(a, flat -> flat[0] = Integer.valueOf(1)));
        }

        @Test
        void fF_mutateViaFlatArray_null() {
            String[][] arr = null;
            assertDoesNotThrow(() -> Arrays.ff.mutateViaFlatArray(arr, flat -> {
                throw new RuntimeException("Should not be called");
            }));
        }

        @Test
        void ff_mutateViaFlatArray_nullAndEmpty_areNoOps() {
            assertDoesNotThrow(() -> Arrays.ff.mutateViaFlatArray((Object[][]) null, flat -> flat[0] = 1));
            assertDoesNotThrow(() -> Arrays.fff.mutateViaFlatArray((Object[][][]) null, flat -> flat[0] = 1));

            final Object[][] empty = {};
            assertDoesNotThrow(() -> Arrays.ff.mutateViaFlatArray(empty, flat -> java.util.Arrays.sort(flat)));
            assertEquals(0, empty.length);

            final Object[][] emptyRows = { new Object[0], null };
            assertDoesNotThrow(() -> Arrays.ff.mutateViaFlatArray(emptyRows, flat -> java.util.Arrays.sort(flat)));
            assertEquals(0, emptyRows[0].length);
            assertNull(emptyRows[1]);
        }

        @Test
        void fF_mutateViaFlatArray_sortsAcrossRows() throws Exception {
            Integer[][] arr = { { 3, 1, 4 }, { 1, 5, 9 } };
            ff.mutateViaFlatArray(arr, t -> java.util.Arrays.sort(t));
            assertArrayEquals(new Integer[] { 1, 1, 3 }, arr[0]);
            assertArrayEquals(new Integer[] { 4, 5, 9 }, arr[1]);
        }

        @Test
        void ff_mutateViaFlatArray_storeFailure_alsoPartiallyUpdatesTheFailingRow() {
            // System.arraycopy copies the assignable prefix before throwing, so the row that fails is
            // itself left half-written when the offending element is not the first one.
            final Object[][] a = { new Object[] { "a", "b" }, new String[] { "c", "d" } };

            assertThrows(ArrayStoreException.class, () -> Arrays.ff.mutateViaFlatArray(a, flat -> {
                flat[0] = 0;
                flat[1] = 1;
                flat[2] = "KEPT";
                flat[3] = Integer.valueOf(3);
            }));

            assertArrayEquals(new Object[] { 0, 1 }, a[0]);
            assertArrayEquals(new Object[] { "KEPT", "d" }, a[1], "the failing row keeps the elements copied before the offending one");
        }

        @Test
        void selfReferentialRowCanIntroduceAnExtraDestinationDuringCopyBack() {
            final Object[][] grid = new Object[2][];
            grid[0] = grid;
            final Object[] tail = { "unchanged" };

            assertThrows(IndexOutOfBoundsException.class, () -> ff.mutateViaFlatArray(grid, flat -> {
                // The first copy consumes both elements and makes the second row nonempty.
                flat[0] = null;
                flat[1] = tail;
            }));
            assertNull(grid[0]);
            assertSame(tail, grid[1]);
            assertArrayEquals(new Object[] { "unchanged" }, tail);
        }

        @Test
        void ff_mutateViaFlatArray_storeFailure_leavesArrayPartiallyModified() {
            // row 0 is a plain Object[] and is copied back successfully; row 1 is a String[] and fails.
            final Object[][] a = { new Object[] { "a", "b" }, new String[] { "c", "d" } };

            assertThrows(ArrayStoreException.class, () -> Arrays.ff.mutateViaFlatArray(a, flat -> {
                for (int i = 0; i < flat.length; i++) {
                    flat[i] = Integer.valueOf(i);
                }
            }));

            assertArrayEquals(new Object[] { 0, 1 }, a[0], "rows copied before the failure keep their new values");
            assertArrayEquals(new Object[] { "c", "d" }, a[1], "this failing row is untouched only because its very first element fails");
        }

        @Test
        void ff_mutateViaFlatArray_uniformRowType_hasNoStoreHazard() {
            // when the declared type already matches the rows there is no widening gap at all
            final String[][] a = { { "b", "a" } };

            Arrays.ff.mutateViaFlatArray(a, flat -> java.util.Arrays.sort(flat));

            assertArrayEquals(new String[] { "a", "b" }, a[0]);
        }

        @Test
        void fF_mutateViaFlatArray_valid() {
            Integer[][] arr = { { 3, 1, 4 }, { 1, 5, 9 } };
            Arrays.ff.mutateViaFlatArray(arr, flat -> java.util.Arrays.sort(flat));
            assertArrayEquals(new Integer[] { 1, 1, 3 }, arr[0]);
            assertArrayEquals(new Integer[] { 4, 5, 9 }, arr[1]);
        }

        @Test
        void fff_mutateViaFlatArray_narrowerRowType_throwsArrayStoreException() {
            final Object[][][] a = { { new String[] { "p", "q" } } };

            assertThrows(ArrayStoreException.class, () -> Arrays.fff.mutateViaFlatArray(a, flat -> flat[0] = Integer.valueOf(9)));
        }

        @Test
        void fFF_mutateViaFlatArray_null() {
            String[][][] arr = null;
            assertDoesNotThrow(() -> Arrays.fff.mutateViaFlatArray(arr, flat -> {
                throw new RuntimeException("Should not be called");
            }));
        }

        @Test
        void fFF_mutateViaFlatArray_sortsAcrossAllLevels() throws Exception {
            Integer[][][] arr = { { { 5, 2 } }, { { 9, 1 } }, { { 3, 7 } } };
            fff.mutateViaFlatArray(arr, t -> java.util.Arrays.sort(t));
            assertArrayEquals(new Integer[] { 1, 2 }, arr[0][0]);
            assertArrayEquals(new Integer[] { 3, 5 }, arr[1][0]);
            assertArrayEquals(new Integer[] { 7, 9 }, arr[2][0]);
        }

        @Test
        void fFF_mutateViaFlatArray_valid() {
            Integer[][][] arr = { { { 5, 2 } }, { { 9, 1 } }, { { 3, 7 } } };
            Arrays.fff.mutateViaFlatArray(arr, flat -> java.util.Arrays.sort(flat));
            assertArrayEquals(new Integer[] { 1, 2 }, arr[0][0]);
            assertArrayEquals(new Integer[] { 3, 5 }, arr[1][0]);
            assertArrayEquals(new Integer[] { 7, 9 }, arr[2][0]);
        }

        @Test
        void flatMutationCopiesIntoRowsPresentAfterAction() {
            final int[][] grid = { { 1, 2 }, { 3 } };
            Arrays.mutateViaFlatArray(grid, flat -> {
                flat[0] = 10;
                flat[1] = 20;
                flat[2] = 30;
                grid[0] = new int[1];
            });

            // The shorter replacement row consumes one element; the unused suffix is not copied.
            assertArrayEquals(new int[] { 10 }, grid[0]);
            assertArrayEquals(new int[] { 20 }, grid[1]);

            final String[][][] cube = { { { "a", "b" } } };
            Arrays.fff.mutateViaFlatArray(cube, flat -> {
                flat[0] = "updated";
                cube[0] = new String[][] { new String[1], new String[1] };
            });

            // Copy-back follows the replacement block's two rows, not the original one-row shape.
            assertEquals(2, cube[0].length);
            assertArrayEquals(new String[] { "updated" }, cube[0][0]);
            assertArrayEquals(new String[] { "b" }, cube[0][1]);
        }

        @Test
        void flatMutationDoesNotCopyBackWhenActionThrows() {
            final IOException failure = new IOException("action failed after editing the temporary array");
            final int[][] grid = { { 1, 2 } };
            final int[][][] cube = { { { 3, 4 } } };
            final String[][] objects = { { "a", "b" } };
            final String[][][] objectCube = { { { "c", "d" } } };
            final List<Executable> calls = List.of(//
                    () -> Arrays.mutateViaFlatArray(grid, flat -> {
                        flat[0] = 99;
                        throw failure;
                    }), () -> Arrays.mutateViaFlatArray(cube, flat -> {
                        flat[0] = 99;
                        throw failure;
                    }), () -> Arrays.ff.mutateViaFlatArray(objects, flat -> {
                        flat[0] = "changed";
                        throw failure;
                    }), () -> Arrays.fff.mutateViaFlatArray(objectCube, flat -> {
                        flat[0] = "changed";
                        throw failure;
                    }));

            for (final Executable call : calls) {
                assertSame(failure, assertThrows(IOException.class, call));
            }
            assertArrayEquals(new int[] { 1, 2 }, grid[0]);
            assertArrayEquals(new int[] { 3, 4 }, cube[0][0]);
            assertArrayEquals(new String[] { "a", "b" }, objects[0]);
            assertArrayEquals(new String[] { "c", "d" }, objectCube[0][0]);
        }

        @Test
        void flatMutationDoesNotRollbackStructuralChangesWhenActionThrows() {
            final IOException failure = new IOException("action changed the structure");
            final int[] originalRow = { 1, 2 };
            final int[] replacementRow = { 7 };
            final int[][] grid = { originalRow };
            assertSame(failure, assertThrows(IOException.class, () -> Arrays.mutateViaFlatArray(grid, flat -> {
                flat[0] = 99;
                grid[0] = replacementRow;
                throw failure;
            })));
            assertSame(replacementRow, grid[0]);
            assertArrayEquals(new int[] { 7 }, replacementRow);
            assertArrayEquals(new int[] { 1, 2 }, originalRow);

            final String[][] originalBlock = { { "original" } };
            final String[][] replacementBlock = { { "replacement" }, { "kept" } };
            final String[][][] cube = { originalBlock };
            assertSame(failure, assertThrows(IOException.class, () -> Arrays.fff.mutateViaFlatArray(cube, flat -> {
                flat[0] = "temporary";
                cube[0] = replacementBlock;
                throw failure;
            })));
            assertSame(replacementBlock, cube[0]);
            assertArrayEquals(new String[] { "replacement" }, replacementBlock[0]);
            assertArrayEquals(new String[] { "kept" }, replacementBlock[1]);
            assertArrayEquals(new String[] { "original" }, originalBlock[0]);
        }

        @Test
        void flatMutationInvokesActionForNonemptyOuterArraysWithoutElements() {
            final int[] calls = { 0 };
            Arrays.mutateViaFlatArray(new int[][] { null, {} }, flat -> {
                assertEquals(0, flat.length);
                calls[0]++;
            });
            Arrays.mutateViaFlatArray(new int[][][] { null, { null, {} } }, flat -> {
                assertEquals(0, flat.length);
                calls[0]++;
            });
            Arrays.ff.mutateViaFlatArray(new String[][] { null, {} }, flat -> {
                assertEquals(String[].class, flat.getClass());
                assertEquals(0, flat.length);
                calls[0]++;
            });
            Arrays.fff.mutateViaFlatArray(new String[][][] { null, { null, {} } }, flat -> {
                assertEquals(String[].class, flat.getClass());
                assertEquals(0, flat.length);
                calls[0]++;
            });
            assertEquals(4, calls[0]);
        }

        @Test
        void mutateViaFlatArray() throws Exception {
            // Test sorting all elements
            Integer[][] array = { { 3, 1, 4 }, { 1, 5, 9 } };
            ff.mutateViaFlatArray(array, arr -> java.util.Arrays.sort(arr));
            assertArrayEquals(new Integer[] { 1, 1, 3 }, array[0]);
            assertArrayEquals(new Integer[] { 4, 5, 9 }, array[1]);

            // Test with null sub-arrays
            Integer[][] arrayWithNulls = { { 5, 3 }, null, { 1, 4 } };
            ff.mutateViaFlatArray(arrayWithNulls, arr -> java.util.Arrays.sort(arr));
            assertArrayEquals(new Integer[] { 1, 3 }, arrayWithNulls[0]);
            assertNull(arrayWithNulls[1]);
            assertArrayEquals(new Integer[] { 4, 5 }, arrayWithNulls[2]);

            // Test with empty sub-arrays
            Integer[][] arrayWithEmpty = { { 5, 3 }, {}, { 1, 4 } };
            ff.mutateViaFlatArray(arrayWithEmpty, arr -> java.util.Arrays.sort(arr));
            assertArrayEquals(new Integer[] { 1, 3 }, arrayWithEmpty[0]);
            assertArrayEquals(new Integer[] {}, arrayWithEmpty[1]);
            assertArrayEquals(new Integer[] { 4, 5 }, arrayWithEmpty[2]);

            // Test with empty array
            Integer[][] emptyArray = {};
            ff.mutateViaFlatArray(emptyArray, arr -> java.util.Arrays.sort(arr)); // Should not throw

            // Test with null array
            Integer[][] nullArray = null;
            ff.mutateViaFlatArray(nullArray, arr -> java.util.Arrays.sort(arr)); // Should not throw

            // Test with custom operation
            Integer[][] array2 = { { 1, 2 }, { 3, 4 } };
            ff.mutateViaFlatArray(array2, arr -> {
                for (int i = 0; i < arr.length; i++) {
                    arr[i] = arr[i] * 10;
                }
            });
            assertArrayEquals(new Integer[] { 10, 20 }, array2[0]);
            assertArrayEquals(new Integer[] { 30, 40 }, array2[1]);
        }

        @Test
        void mutateViaFlatArray_2D_boolean_normal() {
            boolean[][] arr = { { true, false }, { false, true } };
            final int[] count = { 0 };
            Arrays.mutateViaFlatArray(arr, subArr -> count[0] += subArr.length);
            assertEquals(4, count[0]);
        }

        @Test
        void mutateViaFlatArray_2D_byte_normal() {
            byte[][] arr = { { 1, 2 }, { 3, 4 } };
            final int[] count = { 0 };
            Arrays.mutateViaFlatArray(arr, subArr -> count[0] += subArr.length);
            assertEquals(4, count[0]);
        }

        @Test
        void mutateViaFlatArray_2D_char_normal() {
            char[][] arr = { { 'a', 'b' }, { 'c' } };
            final int[] count = { 0 };
            Arrays.mutateViaFlatArray(arr, subArr -> count[0] += subArr.length);
            assertEquals(3, count[0]);
        }

        @Test
        void mutateViaFlatArray_2D_double_normal() {
            double[][] arr = { { 1.5, 2.5 }, { 3.5, 4.5 } };
            final double[] sum = { 0.0 };
            Arrays.mutateViaFlatArray(arr, subArr -> {
                for (double val : subArr) {
                    sum[0] += val;
                }
            });
            assertEquals(12.0, sum[0], 0.001);
        }

        @Test
        void mutateViaFlatArray_2D_emptyOuter_isNoop() {
            // null input -> no-op (and no NPE)
            Arrays.mutateViaFlatArray((int[][]) null, t -> java.util.Arrays.sort(t));
            // empty outer -> no-op
            final int[][] empty = new int[0][];
            Arrays.mutateViaFlatArray(empty, t -> java.util.Arrays.sort(t));
            assertEquals(0, empty.length);
        }

        @Test
        void mutateViaFlatArray_2D_float_normal() {
            float[][] arr = { { 1.1f, 2.2f }, { 3.3f } };
            final int[] count = { 0 };
            Arrays.mutateViaFlatArray(arr, subArr -> count[0] += subArr.length);
            assertEquals(3, count[0]);
        }

        @Test
        void mutateViaFlatArray_2D_int_normal() {
            int[][] arr = { { 1, 2, 3 }, { 4, 5 } };
            final int[] sum = { 0 };
            Arrays.mutateViaFlatArray(arr, subArr -> {
                for (int val : subArr) {
                    sum[0] += val;
                }
            });
            assertEquals(15, sum[0]);
        }

        @Test
        void mutateViaFlatArray_2D_int_null() {
            int[][] arr = null;
            final int[] sum = { 0 };
            Arrays.mutateViaFlatArray(arr, subArr -> sum[0]++); // Should not throw exception
            assertEquals(0, sum[0]);
        }

        @Test
        void mutateViaFlatArray_2D_long_normal() {
            long[][] arr = { { 100L, 200L }, { 300L } };
            final int[] count = { 0 };
            Arrays.mutateViaFlatArray(arr, subArr -> count[0] += subArr.length);
            assertEquals(3, count[0]);
        }

        @Test
        void mutateViaFlatArray_2D_nullAction_throws() {
            final int[][] a = { { 1, 2 } };
            assertThrows(IllegalArgumentException.class, () -> Arrays.mutateViaFlatArray(a, null));
        }

        @Test
        void mutateViaFlatArray_2D_nullRowsArePreserved_byte() {
            final byte[][] a = new byte[][] { { 3, 1 }, null, {}, { 7, 2 } };
            Arrays.mutateViaFlatArray(a, t -> java.util.Arrays.sort(t));
            assertNull(a[1]);
            assertEquals(0, a[2].length);
            assertArrayEquals(new byte[] { 1, 2 }, a[0]);
            assertArrayEquals(new byte[] { 3, 7 }, a[3]);
        }

        @Test
        void mutateViaFlatArray_2D_nullRowsArePreserved_int() {
            // null rows must remain null after the round-trip.
            final int[][] a = new int[][] { { 3, 1 }, null, {}, { 7, 2 } };
            Arrays.mutateViaFlatArray(a, t -> java.util.Arrays.sort(t));
            // flattened = {3,1,7,2} -> sorted = {1,2,3,7}; copy back row-by-row, null/empty skipped.
            assertNull(a[1]);
            assertEquals(0, a[2].length);
            assertArrayEquals(new int[] { 1, 2 }, a[0]);
            assertArrayEquals(new int[] { 3, 7 }, a[3]);
        }

        @Test
        void mutateViaFlatArray_2D_short_normal() {
            short[][] arr = { { 10, 20 }, { 30 } };
            final int[] count = { 0 };
            Arrays.mutateViaFlatArray(arr, subArr -> count[0] += subArr.length);
            assertEquals(3, count[0]);
        }

        @Test
        void mutateViaFlatArray_2D_sortPreservesJaggedStructure_double() {
            final double[][] a = new double[][] { { 3.0, 1.0, 4.0 }, { 1.5, 5.0, 9.5 } };
            Arrays.mutateViaFlatArray(a, t -> java.util.Arrays.sort(t));
            assertArrayEquals(new double[] { 1.0, 1.5, 3.0 }, a[0]);
            assertArrayEquals(new double[] { 4.0, 5.0, 9.5 }, a[1]);
        }

        @Test
        void mutateViaFlatArray_2D_sortPreservesJaggedStructure_int() {
            final int[][] a = new int[][] { { 3, 1, 4 }, { 1, 5, 9 } };
            Arrays.mutateViaFlatArray(a, t -> java.util.Arrays.sort(t));
            assertArrayEquals(new int[] { 1, 1, 3 }, a[0]);
            assertArrayEquals(new int[] { 4, 5, 9 }, a[1]);
        }

        @Test
        void mutateViaFlatArray_3D_boolean_normal() {
            boolean[][][] arr = { { { true, false } }, { { true } } };
            final int[] count = { 0 };
            Arrays.mutateViaFlatArray(arr, subArr -> count[0] += subArr.length);
            assertEquals(3, count[0]);
        }

        @Test
        void mutateViaFlatArray_3D_byte_normal() {
            byte[][][] arr = { { { 1, 2 } }, { { 3 } } };
            final int[] count = { 0 };
            Arrays.mutateViaFlatArray(arr, subArr -> count[0] += subArr.length);
            assertEquals(3, count[0]);
        }

        @Test
        void mutateViaFlatArray_3D_char_normal() {
            char[][][] arr = { { { 'x', 'y' } }, { { 'z' } } };
            final int[] sum = { 0 };
            Arrays.mutateViaFlatArray(arr, subArr -> sum[0] += subArr.length);
            assertEquals(3, sum[0]);
        }

        @Test
        void mutateViaFlatArray_3D_double_normal() {
            double[][][] arr = { { { 10.5, 20.5 } }, { { 30.5 } } };
            final int[] count = { 0 };
            Arrays.mutateViaFlatArray(arr, subArr -> count[0] += subArr.length);
            assertEquals(3, count[0]);
        }

        @Test
        void mutateViaFlatArray_3D_float_normal() {
            float[][][] arr = { { { 1.0f, 2.0f } }, { { 3.0f } } };
            final int[] count = { 0 };
            Arrays.mutateViaFlatArray(arr, subArr -> count[0] += subArr.length);
            assertEquals(3, count[0]);
        }

        @Test
        void mutateViaFlatArray_3D_int_normal() {
            int[][][] arr = { { { 1, 2 }, { 3 } }, { { 4 } } };
            final int[] count = { 0 };
            Arrays.mutateViaFlatArray(arr, subArr -> count[0] += subArr.length);
            assertEquals(4, count[0]);
        }

        @Test
        void mutateViaFlatArray_3D_long_normal() {
            long[][][] arr = { { { 1000L, 2000L } }, { { 3000L } } };
            final int[] count = { 0 };
            Arrays.mutateViaFlatArray(arr, subArr -> count[0] += subArr.length);
            assertEquals(3, count[0]);
        }

        @Test
        void mutateViaFlatArray_3D_short_normal() {
            short[][][] arr = { { { 100, 200 } }, { { 300 } } };
            final int[] count = { 0 };
            Arrays.mutateViaFlatArray(arr, subArr -> count[0] += subArr.length);
            assertEquals(3, count[0]);
        }

        @Test
        void mutateViaFlatArray_3D_sortPreservesNested_int() {
            final int[][][] a = new int[][][] { { { 5, 2 }, null }, { {}, { 8, 1 } } };
            Arrays.mutateViaFlatArray(a, t -> java.util.Arrays.sort(t));
            // flattened: {5,2,8,1} -> sorted {1,2,5,8}
            assertArrayEquals(new int[] { 1, 2 }, a[0][0]);
            assertNull(a[0][1]);
            assertEquals(0, a[1][0].length);
            assertArrayEquals(new int[] { 5, 8 }, a[1][1]);
        }

        @Test
        void mutateViaFlatArray_3D_sortPreservesNested_short() {
            final short[][][] a = new short[][][] { { { 5, 2 }, null }, { {}, { 8, 1 } } };
            Arrays.mutateViaFlatArray(a, t -> java.util.Arrays.sort(t));
            assertArrayEquals(new short[] { 1, 2 }, a[0][0]);
            assertNull(a[0][1]);
            assertEquals(0, a[1][0].length);
            assertArrayEquals(new short[] { 5, 8 }, a[1][1]);
        }

        @Test
        void mutateViaFlatArray_boolean_2D_null() {
            boolean[][] arr = null;
            assertDoesNotThrow(() -> Arrays.mutateViaFlatArray(arr, flat -> {
                // Should not execute
                throw new RuntimeException("Should not be called");
            }));
        }

        @Test
        void mutateViaFlatArray_boolean_2D_valid() {
            boolean[][] arr = { { true, false, true }, { false, true, false } };
            Arrays.mutateViaFlatArray(arr, flat -> {
                for (int i = 0; i < flat.length; i++) {
                    flat[i] = !flat[i];
                }
            });
            assertArrayEquals(new boolean[] { false, true, false }, arr[0]);
            assertArrayEquals(new boolean[] { true, false, true }, arr[1]);
        }

        @Test
        void mutateViaFlatArray_boolean_3D_valid() {
            boolean[][][] arr = { { { true, false } }, { { false, true } } };
            Arrays.mutateViaFlatArray(arr, flat -> {
                for (int i = 0; i < flat.length; i++) {
                    flat[i] = true;
                }
            });
            assertTrue(arr[0][0][0]);
            assertTrue(arr[0][0][1]);
            assertTrue(arr[1][0][0]);
            assertTrue(arr[1][0][1]);
        }

        @Test
        void mutateViaFlatArray_boolean2D() {
            boolean[][] a = { { true, false }, { true, false } };
            List<Boolean> result = new ArrayList<>();

            Arrays.mutateViaFlatArray(a, subArray -> {
                for (boolean val : subArray) {
                    result.add(val);
                }
            });

            assertEquals(4, result.size());
            assertTrue(result.get(0));
            assertFalse(result.get(1));
        }

        @Test
        void mutateViaFlatArray_boolean2DArray() {
            // Test sorting operation
            boolean[][] arr = { { true, false, true }, { false, true } };
            Arrays.mutateViaFlatArray(arr, flatArr -> {
                // Sort to have all false values first
                CommonUtil.sort(flatArr);
            });
            // After sorting, false values come first
            assertArrayEquals(new boolean[] { false, false, true }, arr[0]);
            assertArrayEquals(new boolean[] { true, true }, arr[1]);

            // Test with operation that sets all to true
            boolean[][] arr2 = { { true, false }, { false, true } };
            Arrays.mutateViaFlatArray(arr2, flatArr -> {
                for (int i = 0; i < flatArr.length; i++) {
                    flatArr[i] = true;
                }
            });
            assertArrayEquals(new boolean[] { true, true }, arr2[0]);
            assertArrayEquals(new boolean[] { true, true }, arr2[1]);

            // Test with empty array
            boolean[][] emptyArr = {};
            Arrays.mutateViaFlatArray(emptyArr, flatArr -> {
                // Should not be called
                fail("Operation should not be called on empty array");
            });

            // Test with array containing empty sub-arrays
            boolean[][] mixedArr = { { true, false }, {}, { true } };
            Arrays.mutateViaFlatArray(mixedArr, flatArr -> {
                for (int i = 0; i < flatArr.length; i++) {
                    flatArr[i] = !flatArr[i];
                }
            });
            assertArrayEquals(new boolean[] { false, true }, mixedArr[0]);
            assertArrayEquals(new boolean[] {}, mixedArr[1]);
            assertArrayEquals(new boolean[] { false }, mixedArr[2]);
        }

        @Test
        void mutateViaFlatArray_boolean3D() {
            boolean[][][] a = { { { true, false } }, { { true } } };
            List<Boolean> result = new ArrayList<>();

            Arrays.mutateViaFlatArray(a, subArray -> {
                for (boolean val : subArray) {
                    result.add(val);
                }
            });

            assertEquals(3, result.size());
        }

        @Test
        void mutateViaFlatArray_boolean3DArray() {
            // Test with normal three-dimensional array
            boolean[][][] arr = { { { true, false } }, { { false, true }, { true, true } } };
            Arrays.mutateViaFlatArray(arr, flatArr -> {
                // Reverse all values
                for (int i = 0; i < flatArr.length; i++) {
                    flatArr[i] = !flatArr[i];
                }
            });
            assertArrayEquals(new boolean[] { false, true }, arr[0][0]);
            assertArrayEquals(new boolean[] { true, false }, arr[1][0]);
            assertArrayEquals(new boolean[] { false, false }, arr[1][1]);

            // Test with empty three-dimensional array
            boolean[][][] emptyArr = {};
            Arrays.mutateViaFlatArray(emptyArr, flatArr -> {
                // Should not be called
                fail("Operation should not be called on empty array");
            });

            // Test counting operation
            boolean[][][] countArr = { { { true, false, true } }, { { false, false } } };
            int[] trueCount = { 0 };
            Arrays.mutateViaFlatArray(countArr, flatArr -> {
                for (boolean b : flatArr) {
                    if (b) {
                        trueCount[0]++;
                    }
                }
            });
            assertEquals(2, trueCount[0]);
        }

        @Test
        void mutateViaFlatArray_booleanArray2D() {
            boolean[][] arr = { { true, false }, { true, false } };
            int[] count = { 0 };

            Arrays.mutateViaFlatArray(arr, subArray -> count[0] += subArray.length);

            assertEquals(4, count[0]);
        }

        @Test
        void mutateViaFlatArray_booleanArray2DNull() {
            boolean[] invoked = { false };
            assertDoesNotThrow(() -> Arrays.mutateViaFlatArray((boolean[][]) null, subArray -> invoked[0] = true));
            assertFalse(invoked[0], "The callback should not run for a null 2D array");
        }

        @Test
        void mutateViaFlatArray_double2D() {
            double[][] a = { { 1.0, 2.0 }, { 3.0, 4.0 } };
            List<Double> result = new ArrayList<>();

            Arrays.mutateViaFlatArray(a, subArray -> {
                for (double val : subArray) {
                    result.add(val);
                }
            });

            assertEquals(4, result.size());
            assertEquals(1.0, result.get(0), 0.0001);
        }

        @Test
        void mutateViaFlatArray_int2D() {
            int[][] a = { { 1, 2 }, { 3, 4 } };
            List<Integer> result = new ArrayList<>();

            Arrays.mutateViaFlatArray(a, subArray -> {
                for (int val : subArray) {
                    result.add(val);
                }
            });

            assertEquals(4, result.size());
            assertEquals(1, result.get(0));
            assertEquals(4, result.get(3));
        }

        @Test
        void mutateViaFlatArray_int3D() {
            int[][][] a = { { { 1, 2 } }, { { 3 } } };
            List<Integer> result = new ArrayList<>();

            Arrays.mutateViaFlatArray(a, subArray -> {
                for (int val : subArray) {
                    result.add(val);
                }
            });

            assertEquals(3, result.size());
        }

        @Test
        void mutateViaFlatArray_rejectsNullActionForEmptyInputs() {
            assertThrows(IllegalArgumentException.class, () -> Arrays.mutateViaFlatArray((boolean[][]) null, null));
            assertThrows(IllegalArgumentException.class, () -> Arrays.mutateViaFlatArray(new int[0][][], null));
            assertThrows(IllegalArgumentException.class, () -> ff.mutateViaFlatArray((Integer[][]) null, null));
            assertThrows(IllegalArgumentException.class, () -> ff.mutateViaFlatArray(new Integer[0][], null));
            assertThrows(IllegalArgumentException.class, () -> fff.mutateViaFlatArray((Integer[][][]) null, null));
            assertThrows(IllegalArgumentException.class, () -> fff.mutateViaFlatArray(new Integer[0][][], null));
        }

        @Test
        void mutateViaFlatArray_values_5_2_9_1_3_7() throws Exception {
            // Test sorting all elements
            Integer[][][] arr = { { { 5, 2 } }, { { 9, 1 } }, { { 3, 7 } } };
            fff.mutateViaFlatArray(arr, flat -> java.util.Arrays.sort(flat));
            assertEquals(1, arr[0][0][0]);
            assertEquals(2, arr[0][0][1]);
            assertEquals(3, arr[1][0][0]);
            assertEquals(5, arr[1][0][1]);
            assertEquals(7, arr[2][0][0]);
            assertEquals(9, arr[2][0][1]);

            // Test reversing elements
            Integer[][][] arr2 = { { { 1, 2 } }, { { 3, 4 } } };
            fff.mutateViaFlatArray(arr2, flat -> {
                for (int i = 0; i < flat.length / 2; i++) {
                    Integer temp = flat[i];
                    flat[i] = flat[flat.length - 1 - i];
                    flat[flat.length - 1 - i] = temp;
                }
            });
            assertEquals(4, arr2[0][0][0]);
            assertEquals(3, arr2[0][0][1]);
            assertEquals(2, arr2[1][0][0]);
            assertEquals(1, arr2[1][0][1]);

            // Test with empty array
            Integer[][][] emptyArr = new Integer[0][][];
            fff.mutateViaFlatArray(emptyArr, flat -> java.util.Arrays.sort(flat));
            assertEquals(0, emptyArr.length);

            // Test with null and empty sub-arrays
            Integer[][][] mixedArr = { { { 1, 2 } }, null, { {} }, { { 3, 4 } } };
            fff.mutateViaFlatArray(mixedArr, flat -> {
                for (int i = 0; i < flat.length; i++) {
                    flat[i] = flat[i] * 10;
                }
            });
            assertEquals(10, mixedArr[0][0][0]);
            assertEquals(20, mixedArr[0][0][1]);
            assertEquals(30, mixedArr[3][0][0]);
            assertEquals(40, mixedArr[3][0][1]);
        }

        @Test
        void mutateViaFlatArray_withException() {
            boolean[][] arr = { { true, false }, { true } };

            assertThrows(Exception.class, () -> {
                Arrays.mutateViaFlatArray(arr, flatArr -> {
                    throw new Exception("Test exception");
                });
            });
        }

        @Test
        void objectFlatMutationReportsRowsGrownByTheCallback() {
            final String[][][] cube = { { { "a" }, { "b" } } };

            assertThrows(IndexOutOfBoundsException.class, () -> Arrays.fff.mutateViaFlatArray(cube, flat -> {
                flat[0] = "updated";
                cube[0][1] = new String[2];
            }));
            assertArrayEquals(new String[] { "updated" }, cube[0][0]);
            assertArrayEquals(new String[2], cube[0][1]);
        }

        @Test
        void objectFlatMutationSharesElementObjectsEvenWhenActionThrows() {
            final StringBuilder value = new StringBuilder("before");
            final StringBuilder[][] grid = { { value } };
            final StringBuilder[][][] cube = { { { value } } };
            final IOException failure = new IOException("action failed");
            final Throwables.Consumer<StringBuilder[], IOException> action = flat -> {
                flat[0].append("-changed");
                flat[0] = new StringBuilder("replacement");
                throw failure;
            };

            assertSame(failure, assertThrows(IOException.class, () -> Arrays.ff.mutateViaFlatArray(grid, action)));
            assertSame(value, grid[0][0]);
            assertEquals("before-changed", value.toString());
            assertSame(failure, assertThrows(IOException.class, () -> Arrays.fff.mutateViaFlatArray(cube, action)));
            assertSame(value, cube[0][0][0]);
            assertEquals("before-changed-changed", value.toString());
        }

        @Test
        void objectFlatMutationUsesTemporaryCopyAndLastSharedRowWins() {
            final String[] row = { "a", "b" };
            final String[][] grid = { row, null, row };
            Arrays.ff.mutateViaFlatArray(grid, flat -> {
                assertArrayEquals(new String[] { "a", "b", "a", "b" }, flat);
                for (int i = 0; i < flat.length; i++) {
                    flat[i] = "v" + i;
                }
                assertArrayEquals(new String[] { "a", "b" }, row);
            });
            assertArrayEquals(new String[] { "v2", "v3" }, row);
            assertSame(grid[0], grid[2]);

            final String[] cubeRow = { "c", "d" };
            final String[][][] cube = { { cubeRow }, null, { cubeRow } };
            Arrays.fff.mutateViaFlatArray(cube, flat -> {
                for (int i = 0; i < flat.length; i++) {
                    flat[i] = "w" + i;
                }
                assertArrayEquals(new String[] { "c", "d" }, cubeRow);
            });
            assertArrayEquals(new String[] { "w2", "w3" }, cubeRow);
            assertSame(cube[0][0], cube[2][0]);
        }

        @Test
        void objectFlattenAndFlatMutationPreserveArrayValuedElementTypes() {
            final int[] value = { 1, 2 };
            final int[][][] grid = { { value }, null, {} };
            final int[][][][] cube = { grid, null };
            final int[][] flatGrid = Arrays.ff.flatten(grid);
            final int[][] flatCube = Arrays.fff.flatten(cube);

            assertEquals(int[][].class, flatGrid.getClass());
            assertEquals(int[][].class, flatCube.getClass());
            assertEquals(1, flatGrid.length);
            assertEquals(1, flatCube.length);
            assertSame(value, flatGrid[0]);
            assertSame(value, flatCube[0]);
            assertEquals(int[][].class, Arrays.ff.flatten(new int[0][][]).getClass());
            assertEquals(int[][].class, Arrays.fff.flatten(new int[0][][][]).getClass());

            final int[] replacement = { 3 };
            Arrays.ff.mutateViaFlatArray(grid, flat -> {
                assertEquals(int[][].class, flat.getClass());
                flat[0] = replacement;
                assertSame(value, grid[0][0]);
            });
            assertSame(replacement, grid[0][0]);
            Arrays.fff.mutateViaFlatArray(cube, flat -> {
                assertEquals(int[][].class, flat.getClass());
                flat[0] = value;
                assertSame(replacement, cube[0][0][0]);
            });
            assertSame(value, cube[0][0][0]);
        }

        @Test
        void primitiveFlatMutationReportsRowsGrownByTheCallback() {
            final int[][] grid = { { 1 }, { 2 } };

            assertThrows(IndexOutOfBoundsException.class, () -> Arrays.mutateViaFlatArray(grid, flat -> {
                flat[0] = 7;
                grid[1] = new int[2];
            }));
            assertArrayEquals(new int[] { 7 }, grid[0]);
            assertArrayEquals(new int[2], grid[1]);
        }

        @Test
        void repeatedPlanesGetSeparateFlatRangesAndTheLastWriteWins() {
            final int[][] plane = { { 1, 2 }, null, { 3 } };
            final int[][][] cube = { plane, null, {}, plane };
            Arrays.mutateViaFlatArray(cube, flat -> {
                assertArrayEquals(new int[] { 1, 2, 3, 1, 2, 3 }, flat);
                flat[0] = 4;
                flat[4] = 5;
                flat[5] = 6;
            });
            assertArrayEquals(new int[][] { { 1, 5 }, null, { 6 } }, plane);
        }

        @ParameterizedTest
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#primitiveTypes")
        void repeatedSparsePlanesPreserveDuplicateRowsAndOffsets(final Class<?> type) throws Throwable {
            final Object shared = primitiveArray(type, 0);
            final Object tail = primitiveArray(type, 1, 2);
            final Object sparse = nestedArray(type, 2, null, shared, primitiveArray(type), shared, null);
            final Object dense = nestedArray(type, 2, tail);
            final Object cube = nestedArray(type, 3, sparse, null, sparse, nestedArray(type, 2), sparse, dense, dense);
            final var method = arrayMethod("mutateViaFlatArray", type, 3, 2);
            final Object action = callback(method.getParameterTypes()[1], args -> {
                final Object replacement = primitiveArray(type, 1, 2, 3, 4, 6, 5, 7, 8, 10, 9);
                System.arraycopy(replacement, 0, args[0], 0, 10);
                return null;
            });

            invokeArrayMethod(method, cube, action);

            assertTrue(java.util.Objects.deepEquals(primitiveArray(type, 5), shared));
            assertTrue(java.util.Objects.deepEquals(primitiveArray(type, 10, 9), tail));
        }

        @Test
        void consecutivePlaneCopyBackFitsInABoundedHeap() throws IOException, InterruptedException {
            // Isolate the heap limit from the test runner. The inputs and flat array fit in 110 MiB,
            // but an extra array of eight million row references would exhaust the heap during write-back.
            final String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
            final String classPath = System.getProperty("surefire.test.class.path", System.getProperty("java.class.path"));
            final Process child = new ProcessBuilder(java, "-Xmx110m", "-cp", classPath, RepeatedPlaneCopy.class.getName()).inheritIO().start();

            try {
                assertTrue(child.waitFor(60, TimeUnit.SECONDS), "Timed out copying repeated planes");
                assertEquals(0, child.exitValue(), "Repeated plane copy-back failed in the bounded heap");
            } finally {
                child.destroyForcibly();
            }
        }

        private static final class RepeatedPlaneCopy {
            public static void main(final String[] args) {
                final byte[][] plane = new byte[1 << 24][];
                final byte[] shared = { 0 };
                java.util.Arrays.fill(plane, 0, plane.length / 2, shared);

                // Leave a gap before the third visit. The second write then goes through the bounded
                // row compactor even when adjacent primitive copies can skip an intermediate write.
                for (final int visits : new int[] { 2, 3 }) {
                    final byte[][][] cube = visits == 2 ? new byte[][][] { plane, plane } : new byte[][][] { plane, plane, null, plane };
                    Arrays.mutateViaFlatArray(cube, flat -> {
                        for (int i = 1; i <= visits; i++) {
                            flat[i * (plane.length / 2) - 1] = (byte) i;
                        }
                    });
                    assertEquals(visits, shared[0], "The last occurrence must win");
                }
            }
        }

        @Test
        void repeatedSparsePlanesCanHaveBillionsOfLogicalRows() {
            final int[][] plane = new int[1 << 16][];
            final int[][][] cube = new int[1 << 16][][];
            java.util.Arrays.fill(cube, plane);
            Arrays.mutateViaFlatArray(cube, flat -> assertEquals(0, flat.length));

            plane[plane.length - 1] = new int[] { 1 };
            Arrays.mutateViaFlatArray(cube, flat -> {
                assertEquals(cube.length, flat.length);
                flat[flat.length - 1] = 42;
            });
            assertEquals(42, plane[plane.length - 1][0]);
        }

        @Test
        void repeatedLargePlanesKeepCopyOrderAcrossGapsAndTrailingPairs() {
            final int[][] first = new int[4096][];
            final int[][] second = new int[first.length][];
            final int[][] third = new int[first.length][];
            first[0] = new int[] { 1 };
            second[second.length - 1] = new int[] { 2 };
            third[1] = new int[] { 3 };
            final int[][][] cube = { first, first, null, {}, first, second, second, third, third, null, {} };

            Arrays.mutateViaFlatArray(cube, flat -> {
                assertArrayEquals(new int[] { 1, 1, 1, 2, 2, 3, 3 }, flat);
                java.util.Arrays.setAll(flat, i -> 10 + i);
            });

            assertEquals(12, first[0][0]);
            assertEquals(14, second[second.length - 1][0]);
            assertEquals(16, third[1][0]);
        }

        @Test
        void finalVisitToFirstSparsePlaneSkipsEmptyRowsAndWinsSharedWrites() {
            final int[] shared = { 1 };
            final int[][] first = new int[4096][];
            first[0] = new int[0];
            first[1] = shared;
            first[first.length - 1] = new int[] { 2 };
            final int[][] other = new int[first.length][];
            other[0] = shared;
            other[1] = new int[] { 3 };
            final int[][][] cube = { first, { { 4 } }, first, other, first };

            Arrays.mutateViaFlatArray(cube, flat -> {
                assertArrayEquals(new int[] { 1, 2, 4, 1, 2, 1, 3, 1, 2 }, flat);
                java.util.Arrays.setAll(flat, i -> 10 + i);
            });

            assertEquals(12, cube[1][0][0]);
            assertEquals(16, other[1][0]);
            assertEquals(17, shared[0]);
            assertEquals(18, first[first.length - 1][0]);
        }

        @Test
        void interleavedSparsePlanesKeepDistinctFlatRangesAndUseTheCurrentRows() {
            final int[][] left = new int[1 << 16][];
            final int[][] right = new int[left.length][];
            final int[] shared = { 10 };
            left[0] = shared;
            left[left.length - 1] = new int[] { 11 };
            right[1] = shared;
            // A prefix of distinct empty planes fills the cache. The suffix evicts both
            // repeated planes before flattening starts copying their four billion row slots.
            final int distinct = 80;
            final int visits = 1 << 16;
            final int[][][] cube = new int[distinct + visits + distinct][][];
            for (int i = 0; i < distinct; i++) {
                cube[i] = new int[4096][];
                cube[cube.length - 1 - i] = cube[i];
            }
            for (int i = 0; i < visits; i += 2) {
                cube[distinct + i] = left;
                cube[distinct + i + 1] = right;
            }

            final int end = 3 * visits / 2;
            Arrays.mutateViaFlatArray(cube, flat -> {
                assertEquals(end, flat.length);
                for (int i = 0; i < flat.length; i++) {
                    assertEquals(i % 3 == 1 ? 11 : 10, flat[i]);
                    flat[i] = i;
                }
                // The action redirects one of the two shared destinations before copy-back.
                right[1] = new int[1];
            });

            assertEquals(end - 3, shared[0]);
            assertEquals(end - 2, left[left.length - 1][0]);
            assertEquals(end - 1, right[1][0]);
        }

        @ParameterizedTest
        @CsvSource({ "64, 0, 64", "64, 0, 4096", "1, 63, 4096", "0, 64, 64", "0, 72, 64", "72, 72, 64" })
        void mixedSizeCyclesKeepLargePlanesCached(final int smallPrefixPlanes, final int largePrefixPlanes, final int interveningRows) {
            final int prefix = smallPrefixPlanes + largePrefixPlanes;
            final int visits = 512;
            final int[][] large = new int[1 << 19][];
            large[large.length - 1] = new int[] { 9 };
            final int[][][] cycle = new int[9][][];
            for (int i = 0; i < cycle.length - 1; i++) {
                cycle[i] = new int[interveningRows][];
                cycle[i][i] = new int[] { i + 1 };
            }
            cycle[cycle.length - 1] = large;

            // A nine-plane cycle exceeds the eight rotating slots. Large planes must be able
            // to reclaim retained slots, and small planes must never displace a large one.
            final int[][][] cube = new int[prefix + visits * cycle.length][][];
            for (int i = 0; i < prefix; i++) {
                cube[i] = new int[i < smallPrefixPlanes ? 64 : 4096][];
            }
            for (int i = prefix; i < cube.length; i += cycle.length) {
                System.arraycopy(cycle, 0, cube, i, cycle.length);
            }

            final int[] scans = { 0 };
            assertEquals(visits * cycle.length, flattenedLength(cube, plane -> {
                if (plane == large) {
                    scans[0]++;
                }
                return Math.toIntExact(Arrays.totalElementCount(plane));
            }));
            assertEquals(1, scans[0]);

            Arrays.mutateViaFlatArray(cube, flat -> {
                assertEquals(visits * cycle.length, flat.length);
                for (int i = 0; i < flat.length; i++) {
                    assertEquals(i % cycle.length + 1, flat[i]);
                    flat[i] = i;
                }
                assertPlaneCompactedOnRepeat(cube, flat, large, visits);
            });
            for (int i = 0; i < cycle.length - 1; i++) {
                assertEquals((visits - 1) * cycle.length + i, cycle[i][i][0]);
            }
            assertEquals(visits * cycle.length - 1, large[large.length - 1][0]);
        }

        @Test
        void smallPlanesCanReuseSpareRotatingSlotsAfterALargePrefix() {
            final int[][][] cube = new int[64 + 8 * 32][][];
            final int[][][] cycle = new int[8][][];
            java.util.Arrays.setAll(cycle, i -> new int[i == 0 ? 4096 : 2048][]);
            java.util.Arrays.setAll(cube, i -> i < 64 ? new int[4096][] : cycle[i % cycle.length]);

            final int[] scans = { 0 };
            assertEquals(0, flattenedLength(cube, plane -> {
                scans[0]++;
                return Math.toIntExact(Arrays.totalElementCount(plane));
            }));
            assertEquals(64 + cycle.length, scans[0]);
        }

        @ParameterizedTest
        @CsvSource({ "64, 9", "65, 8", "71, 2" })
        void smallCyclesOneOverCapacityKeepUsingTheAvailableSlots(final int largePrefix, final int cycle) {
            // The cycle exceeds the spare capacity by one. Evicting the next plane
            // on every miss would force a full scan on every visit.
            final int visits = 128;
            final int[][][] small = new int[cycle][64][];
            for (int i = 0; i < cycle; i++) {
                small[i][0] = new int[] { i };
            }
            final int[][][] cube = new int[largePrefix + visits * cycle][][];
            java.util.Arrays.setAll(cube, i -> i < largePrefix ? new int[4096][] : small[(i - largePrefix) % cycle]);

            final int[] scans = { 0 };
            assertEquals(visits * cycle, flattenedLength(cube, plane -> {
                if (plane.length == 64) {
                    scans[0]++;
                }
                return Math.toIntExact(Arrays.totalElementCount(plane));
            }));
            final int[] fullCopies = { 0 };
            Arrays.copyBackPlanes(cube, new int[visits * cycle], (rows, source, offset) -> {
                if (rows.length == 64) {
                    fullCopies[0]++;
                }
                return offset + Math.toIntExact(Arrays.totalElementCount(rows));
            });
            assertEquals(cycle - 1 + visits, scans[0]);
            assertEquals(cycle - 1 + visits, fullCopies[0]);
        }

        @ParameterizedTest
        @ValueSource(ints = { 4096, 32768 })
        void largePlaneCycleJustBeyondTheRotatingCapacityStillReusesScans(final int lastPlaneRows) {
            // A one-time prefix occupies the 64 retained slots. Naive rotation through the
            // remaining eight slots would evict the very next plane on every visit.
            final int prefix = 64;
            final int visits = 32;
            final int[][][] cycle = new int[9][][];
            for (int i = 0; i < cycle.length; i++) {
                cycle[i] = new int[i == cycle.length - 1 ? lastPlaneRows : 4096][];
                cycle[i][0] = new int[] { i };
            }
            final int[][][] cube = new int[prefix + visits * cycle.length][][];
            java.util.Arrays.setAll(cube, i -> i < prefix ? new int[4096][] : cycle[(i - prefix) % cycle.length]);

            final int[] rowsScanned = { 0 };
            final int[] rowsCopied = { 0 };
            assertEquals(visits * cycle.length, flattenedLength(cube, plane -> {
                if (plane[0] != null) {
                    rowsScanned[0] += plane.length;
                }
                return Math.toIntExact(Arrays.totalElementCount(plane));
            }));
            Arrays.copyBackPlanes(cube, new int[visits * cycle.length], (rows, source, offset) -> {
                if (rows.length > 1 && rows[0] != null) {
                    rowsCopied[0] += rows.length;
                }
                return offset + Math.toIntExact(Arrays.totalElementCount(rows));
            });
            // After the first pass, allow one 4096-row miss per cycle. Counting rows
            // also catches repeatedly missing the largest plane while caching smaller ones.
            final int budget = (cycle.length - 1 + visits - 1) * 4096 + lastPlaneRows;
            assertTrue(rowsScanned[0] <= budget, "Rows scanned while counting: " + rowsScanned[0]);
            assertTrue(rowsCopied[0] <= budget, "Rows scanned during copy-back: " + rowsCopied[0]);

            Arrays.mutateViaFlatArray(cube, flat -> {
                assertEquals(visits * cycle.length, flat.length);
                for (int i = 0; i < flat.length; i++) {
                    assertEquals(i % cycle.length, flat[i]);
                    flat[i] = i;
                }
            });
            for (int i = 0; i < cycle.length; i++) {
                assertEquals((visits - 1) * cycle.length + i, cycle[i][0][0]);
            }
        }

        @ParameterizedTest
        @CsvSource({ "64, 64", "4096, 4096", "64, 1024", "4096, 65536" })
        void fullCacheAdmitsAPlaneReusedBeforeAnyCurrentCandidate(final int rows, final int candidateRows) {
            final int[][] hot = new int[rows][];
            hot[rows - 1] = new int[] { 1 };
            final int[][] gap = new int[1][];
            final int visits = 32;
            final int[][][] cube = new int[72 + 2 * visits + 8][][];
            for (int i = 0; i < 72; i++) {
                cube[i] = new int[i < 64 ? 4096 : candidateRows][];
            }
            for (int i = 72; i < 72 + 2 * visits; i += 2) {
                cube[i] = hot;
                cube[i + 1] = gap;
            }
            // Every eviction candidate appears in the lookahead window, but only
            // after all 32 visits to the new plane. Those visits justify displacing
            // even a candidate with 16 times as many rows.
            System.arraycopy(cube, 64, cube, cube.length - 8, 8);
            assertSharedPlaneScannedOnce(cube, hot, visits);
        }

        @ParameterizedTest
        @CsvSource({ "4095, 64", "2048, 128" })
        void aShorterReuseDistanceDoesNotEvictAMuchMoreExpensivePlane(final int wideRows, final int shortRows) {
            // Only one slot remains. Each pair of short scans costs less than
            // scanning the wider plane once, even though the short plane repeats first.
            final int[][] wide = new int[wideRows][];
            wide[wideRows - 1] = new int[] { 1 };
            final int[][] narrow = new int[shortRows][];
            final int[][] gap = new int[1][];
            final int cycles = 128;
            final int[][][] cube = new int[72 + 4 * cycles][][];
            for (int i = 0; i < 71; i++) {
                cube[i] = new int[4096][];
            }
            cube[71] = wide;
            for (int i = 72; i < cube.length; i += 4) {
                cube[i] = narrow;
                cube[i + 1] = gap;
                cube[i + 2] = narrow;
                cube[i + 3] = wide;
            }
            assertSharedPlaneScannedOnce(cube, wide, cycles + 1);
        }

        @Test
        void largerOneOffPlanesDoNotDisplaceARecurringShortPlane() {
            final int[][] shared = new int[64][];
            shared[63] = new int[] { 1 };
            final int visits = 16;
            final int[][][] cube = new int[71 + visits * 2][][];
            // Only one slot is available. A larger plane that never recurs
            // cannot save a scan, regardless of the size of the cached plane.
            java.util.Arrays.setAll(cube, i -> i < 71 ? new int[4096][] : (i % 2 == 1 ? shared : new int[4095][]));
            assertSharedPlaneScannedOnce(cube, shared, visits);
        }

        @ParameterizedTest
        @CsvSource({ "64, 8", "64, 9", "72, 16", "80, 32" })
        void recurringSmallPlanesDisplaceOneTimeSmallPlanes(final int prefix, final int cycle) {
            // Pinning the first 64 small planes would leave only eight slots for the cycle.
            assertSmallPlaneCycle(prefix, cycle, 1024 * cycle);
        }

        @ParameterizedTest
        @ValueSource(ints = { 63, 64, 65, 72 })
        void sampleDetectsCyclesUpToTheFullCacheCapacity(final int cycle) {
            // A cycle filling all 72 slots first repeats at position 73.
            assertSmallPlaneCycle(0, cycle, 100 * cycle);
        }

        @ParameterizedTest
        @CsvSource({ "1, 63", "500, 500" })
        void aUniquePlaneAtTheStartOfTheSampleDoesNotHideLaterRepeats(final int prefix, final int visits) {
            assertSmallPlaneCycle(prefix, 2, visits);
        }

        private static void assertSmallPlaneCycle(final int prefix, final int cycle, final int visits) {
            final int[][][] cube = new int[prefix + visits][][];
            for (int i = 0; i < prefix + cycle; i++) {
                cube[i] = new int[64][];
                cube[i][63] = new int[] { i };
            }
            for (int i = prefix + cycle; i < cube.length; i++) {
                cube[i] = cube[i - cycle];
            }

            final int[] scans = { 0 };
            assertEquals(cube.length, flattenedLength(cube, plane -> {
                scans[0]++;
                return Math.toIntExact(Arrays.totalElementCount(plane));
            }));
            assertEquals(prefix + cycle, scans[0]);

            Arrays.mutateViaFlatArray(cube, flat -> {
                final int[] fullCopies = { 0 };
                Arrays.copyBackPlanes(cube, flat, (rows, source, offset) -> {
                    if (rows.length == 64) {
                        fullCopies[0]++;
                    }
                    return offset + 1;
                });
                assertEquals(prefix + cycle, fullCopies[0]);
                assertEquals(cube.length, flat.length);
                for (int i = 0; i < flat.length; i++) {
                    assertEquals(i < prefix ? i : prefix + (i - prefix) % cycle, flat[i]);
                    flat[i] = i;
                }
            });
            for (int i = cube.length - cycle; i < cube.length; i++) {
                assertEquals(i, cube[i][63][0]);
            }
        }

        @ParameterizedTest
        @ValueSource(ints = { 4096, 4098 })
        void alternatingUniquePlanesDoNotHideASharedSmallPlane(final int length) {
            // Moving the middle of the sample by one slot must not change the scan count.
            final int[][] shared = new int[2048][];
            shared[shared.length - 1] = new int[] { 7 };
            final int[][][] cube = new int[length][][];
            java.util.Arrays.setAll(cube, i -> i % 2 == 0 ? new int[64][] : shared);
            assertSharedPlaneScannedOnce(cube, shared, length / 2);
        }

        @Test
        void sampleFindsASmallPlaneAfterNullEmptyAndMixedSizePlanes() {
            final int[][] shared = new int[4095][];
            shared[shared.length - 1] = new int[] { 7 };
            final int[][][] cube = new int[73][][];
            cube[1] = new int[0][];
            cube[2] = new int[63][];
            cube[3] = new int[4096][];
            cube[4] = new int[64][];
            // Keep the three visits nonconsecutive so the previous-plane shortcut cannot help.
            cube[68] = shared;
            cube[69] = new int[1][];
            cube[70] = shared;
            cube[71] = new int[1][];
            cube[72] = shared;
            assertSharedPlaneScannedOnce(cube, shared, 3);
        }

        /** Flattens the array and reports each plane scanned by the sizing pass to {@code countPlane}. */
        private static int flattenedLength(final int[][][] cube, final java.util.function.ToIntFunction<int[][]> countPlane) {
            return Arrays.flattenPlanes(cube, countPlane, (planes, length) -> new int[length],
                    (plane, flat, offset) -> offset + Math.toIntExact(Arrays.totalElementCount(plane))).length;
        }

        private static void assertSharedPlaneScannedOnce(final int[][][] cube, final int[][] shared, final int visits) {
            final int[] scans = { 0 };
            assertEquals(visits, flattenedLength(cube, plane -> {
                if (plane == shared) {
                    scans[0]++;
                }
                return Math.toIntExact(Arrays.totalElementCount(plane));
            }));
            assertEquals(1, scans[0]);
            assertPlaneCompactedOnRepeat(cube, Arrays.flatten(cube), shared, visits);
        }

        @Test
        void replacingCachedSmallPlanesDiscardsTheirCompactedRows() {
            // Each entry has already been compacted when it is recycled for another plane.
            final Integer[][][] cube = new Integer[80 * 3][][];
            for (int i = 0; i < cube.length; i += 3) {
                final Integer[][] plane = new Integer[64][];
                plane[63] = new Integer[] { i };
                java.util.Arrays.fill(cube, i, i + 3, plane);
            }

            fff.mutateViaFlatArray(cube, flat -> java.util.Arrays.setAll(flat, i -> i));
            for (int i = 0; i < cube.length; i += 3) {
                assertEquals(i + 2, cube[i][63][0]);
            }
        }

        @Test
        void smallerPlanesLeaveCopyBackSpaceForALargeSparsePlane() {
            final int distinct = 64;
            final int populated = 1024;
            final int visits = 512;
            final int[][][] cube = new int[2 * (distinct + visits)][][];
            // The second pass could spend all 65,536 references before the large plane appears.
            for (int i = 0; i < distinct; i++) {
                final int[][] plane = new int[2 * populated][];
                java.util.Arrays.fill(plane, 0, populated, new int[] { i });
                cube[i] = plane;
                cube[distinct + i] = plane;
            }
            final int[][] large = new int[1 << 19][];
            large[large.length - 1] = new int[] { -1 };
            final int[][] separator = new int[1][];
            for (int i = 2 * distinct; i < cube.length; i += 2) {
                cube[i] = separator;
                cube[i + 1] = large;
            }

            final int prefix = 2 * distinct * populated;
            Arrays.mutateViaFlatArray(cube, flat -> {
                assertEquals(prefix + visits, flat.length);
                assertPlaneCompactedOnRepeat(cube, flat, large, visits);
                java.util.Arrays.setAll(flat, i -> i);
            });
            assertEquals(prefix - 1, cube[distinct - 1][0][0]);
            assertEquals(prefix + visits - 1, large[large.length - 1][0]);
        }

        @Test
        void twoVisitPlanesDoNotSpendTheCopyBackBudgetBeforeAFrequentRepeat() {
            // The two groups would each consume 32,768 references on their final visit.
            final int distinct = 32;
            final int visits = 512;
            final int[][][] cube = new int[2 * distinct + 4 + 2 * visits][][];
            for (int i = 0; i < distinct; i++) {
                final int[][] small = new int[2048][];
                java.util.Arrays.fill(small, 0, 1024, new int[] { i });
                cube[i] = small;
                cube[distinct + i] = small;
            }
            final int[][] pair = new int[65536][];
            java.util.Arrays.fill(pair, 0, 32768, new int[] { -1 });
            final int[][] separator = new int[1][];
            final int[][] large = new int[1 << 19][];
            large[large.length - 1] = new int[] { -2 };
            for (int i = 2 * distinct; i < cube.length; i += 2) {
                cube[i] = i < 2 * distinct + 4 ? pair : large;
                cube[i + 1] = separator;
            }

            final int prefix = 2 * (distinct * 1024 + 32768);
            Arrays.mutateViaFlatArray(cube, flat -> {
                assertEquals(prefix + visits, flat.length);
                assertPlaneCompactedOnRepeat(cube, flat, large, visits);
                java.util.Arrays.setAll(flat, i -> i);
            });
            assertEquals(2 * distinct * 1024 - 1, cube[distinct - 1][0][0]);
            assertEquals(prefix - 1, pair[0][0]);
            assertEquals(prefix + visits - 1, large[large.length - 1][0]);
        }

        @ParameterizedTest
        @CsvSource({ "2, 2, 2", "72, 3, 1", "73, 2, 2", "73, 4, 2" })
        void sparseRowsAreReusedEvenBeyondTheLookaheadWindow(final int distance, final int visits, final int fullCopies) {
            final int[][] plane = new int[4096][];
            plane[23] = new int[] { 7 };
            final int[][] gap = new int[1][];
            final int[][][] cube = new int[visits * distance][][];
            java.util.Arrays.setAll(cube, i -> i % distance == 0 ? plane : gap);

            final List<int[][]> copies = new ArrayList<>();
            Arrays.copyBackPlanes(cube, new int[visits], (rows, source, offset) -> {
                if (rows == gap) {
                    return offset;
                }
                copies.add(rows);
                return offset + 1;
            });

            assertEquals(visits, copies.size());
            for (int i = 0; i < fullCopies; i++) {
                assertSame(plane, copies.get(i));
            }
            for (int i = fullCopies; i < visits; i++) {
                assertSame(copies.get(fullCopies), copies.get(i));
                assertEquals(1, copies.get(i).length);
                assertSame(plane[23], copies.get(i)[0]);
            }
        }

        @ParameterizedTest
        @CsvSource({ "32768, 1", "32769, 3" })
        void largePlaneUsesOnlyTheRemainingCopyBackBudget(final int populated, final int expectedFullVisits) {
            // Thirty-two planes can use the small-plane allowance. The next one must
            // leave the remaining 32,768 slots available for a larger plane.
            final int distinct = 33;
            // A third pass ensures each compacted array can actually be reused.
            final int[][][] cube = new int[3 * distinct + 5][][];
            for (int i = 0; i < distinct; i++) {
                final int[][] small = new int[2048][];
                java.util.Arrays.fill(small, 0, 1024, new int[] { i });
                cube[i] = small;
                cube[distinct + i] = small;
                cube[2 * distinct + i] = small;
            }
            final int[][] large = new int[1 << 17][];
            java.util.Arrays.fill(large, 0, populated, new int[] { -1 });
            for (int i = 3 * distinct; i < cube.length; i++) {
                cube[i] = (i - 3 * distinct) % 2 == 0 ? large : new int[1][];
            }

            final int[] compactedSmallRows = { 0 };
            final int[] fullVisits = { 0 };
            Arrays.copyBackPlanes(cube, new int[3 * distinct * 1024 + 3 * populated], (rows, source, offset) -> {
                if (rows.length == 1024) {
                    compactedSmallRows[0] += rows.length;
                } else if (rows == large) {
                    fullVisits[0]++;
                }
                return offset + Math.toIntExact(Arrays.totalElementCount(rows));
            });
            assertEquals(2 * 32768, compactedSmallRows[0]);
            assertEquals(expectedFullVisits, fullVisits[0]);
        }

        // Observe the actual row arrays handed to the copier without relying on elapsed time.
        private static void assertPlaneCompactedOnRepeat(final int[][][] cube, final int[] flat, final int[][] plane, final int visits) {
            final int[] full = { 0 };
            final int[] compact = { 0 };
            Arrays.copyBackPlanes(cube, flat, (rows, source, offset) -> {
                if (rows == plane) {
                    full[0]++;
                } else if (rows.length == 1 && rows[0] == plane[plane.length - 1]) {
                    compact[0]++;
                }
                return offset + Math.toIntExact(Arrays.totalElementCount(rows));
            });
            assertEquals(1, full[0]);
            assertEquals(visits - 1, compact[0]);
        }

        @Test
        void sparsePlaneCanRepeatConsecutivelyAfterAnInterveningPlane() {
            // A plane with more than 1,024 populated rows can now share the total row budget.
            final int count = 1025;
            final int[][] large = new int[8192][];
            for (int i = 0; i < count; i++) {
                large[i * 7] = new int[] { i };
            }

            final int[][] separator = { { -1 } };
            final int[][][] cube = { separator, large, separator, large, large, large };
            Arrays.mutateViaFlatArray(cube, flat -> {
                assertEquals(2 + 4 * count, flat.length);
                assertEquals(-1, flat[0]);
                assertEquals(-1, flat[count + 1]);
                java.util.Arrays.setAll(flat, i -> i);
            });

            assertEquals(count + 1, separator[0][0]);
            for (int i = 0; i < count; i++) {
                assertEquals(2 + 3 * count + i, large[i * 7][0]);
            }
        }

        @Test
        void twoLargePlanesCopyBackToTheRowsPresentAfterTheAction() {
            final int[][] first = new int[4096][];
            final int[][] second = new int[4096][];
            first[0] = new int[] { 1 };
            second[second.length - 1] = new int[] { 2, 3 };
            final int[][][] cube = { first, second };

            Arrays.mutateViaFlatArray(cube, flat -> {
                assertArrayEquals(new int[] { 1, 2, 3 }, flat);
                cube[0] = second;
                cube[1] = first;
            });

            assertArrayEquals(new int[] { 1, 2 }, second[second.length - 1]);
            assertArrayEquals(new int[] { 3 }, first[0]);
        }

        @Test
        void writesReachBothRetainedAndEvictedPlanesOnEveryPass() {
            // Revisit more planes than the cache holds in reverse order to ensure that
            // evicting a plane cannot change the winner for a shared destination.
            final int distinct = 80;
            final Integer[][][] cube = new Integer[2 * distinct][][];
            final Integer[] shared = { -1 };
            for (int i = 0; i < distinct; i++) {
                final Integer[][] plane = new Integer[4096][];
                plane[i] = new Integer[] { i };
                plane[plane.length - 1] = shared;
                cube[i] = plane;
                cube[cube.length - 1 - i] = plane;
            }

            fff.mutateViaFlatArray(cube, flat -> {
                assertEquals(4 * distinct, flat.length);
                for (int i = 0; i < cube.length; i++) {
                    assertEquals(Math.min(i, cube.length - 1 - i), flat[2 * i]);
                    assertEquals(-1, flat[2 * i + 1]);
                }
                java.util.Arrays.setAll(flat, i -> i);
            });

            for (int i = 0; i < distinct; i++) {
                assertEquals(2 * (cube.length - 1 - i), cube[i][i][0]);
            }
            assertEquals(4 * distinct - 1, shared[0]);
        }

        @Test
        void interleavedPlanesStillCopyBackInOrderWhenTheRowCacheFills() {
            // Fill the entire sparse-row budget with aliases to one row. The next repeated
            // plane must still receive each range, including a consecutive repeat.
            final int count = 1 << 16;
            final int[] shared = { 7 };
            final int[][] large = new int[count * 2][];
            java.util.Arrays.fill(large, count, large.length, shared);
            final int[][] small = new int[4096][];
            small[0] = new int[] { 8, 9 };
            final int[][] gap = { { 10 } };
            final int[][][] cube = { gap, large, small, large, small, small, large };
            Arrays.mutateViaFlatArray(cube, flat -> {
                assertEquals(3 * count + 7, flat.length);
                assertEquals(8, flat[count + 1]);
                assertEquals(9, flat[2 * count + 6]);
                java.util.Arrays.setAll(flat, i -> i);
            });

            assertEquals(0, gap[0][0]);
            assertArrayEquals(new int[] { 2 * count + 5, 2 * count + 6 }, small[0]);
            assertEquals(3 * count + 6, shared[0]);
        }

        @ParameterizedTest
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#printableTypes")
        void onlyPrimitiveCopiesWithACompleteOverwriteSkipTheMiddleVisit(final Class<?> type) {
            // Integer uses the supplied copier, avoiding the special path for rows that can alias planes.
            final Class<?> elementType = type.isPrimitive() ? type : Integer.class;
            final Object plane = nestedArray(elementType, 2, primitiveArray(elementType, 0), primitiveArray(elementType, 0, 0));
            final Object[][] cube = (Object[][]) nestedArray(elementType, 3, plane, plane, plane);
            final List<Integer> offsets = new ArrayList<>();
            final Arrays.PlaneCopier<Object> copier = (rows, source, offset) -> {
                offsets.add(offset);
                for (final Object row : rows) {
                    final int length = java.lang.reflect.Array.getLength(row);
                    System.arraycopy(source, offset, row, 0, length);
                    offset += length;
                }
                return offset;
            };

            // Six values remain after the first copy. The next two visits fit exactly.
            Arrays.copyBackPlanes(cube, java.lang.reflect.Array.newInstance(elementType, 9), copier);
            assertEquals(type.isPrimitive() ? List.of(0, 6) : List.of(0, 3, 6), offsets);

            // A longer run can skip more than one complete intermediate copy.
            offsets.clear();
            final Object[][] fourVisits = (Object[][]) nestedArray(elementType, 3, plane, plane, plane, plane);
            Arrays.copyBackPlanes(fourVisits, java.lang.reflect.Array.newInstance(elementType, 12), copier);
            assertEquals(type.isPrimitive() ? List.of(0, 9) : List.of(0, 3, 6, 9), offsets);

            // One fewer value makes the last visit fail. The middle copy must have run.
            offsets.clear();
            assertThrows(IndexOutOfBoundsException.class, () -> Arrays.copyBackPlanes(cube, java.lang.reflect.Array.newInstance(elementType, 8), copier));
            assertEquals(List.of(0, 3, 6), offsets);
        }

        @Test
        void consecutiveSparsePlanesRetainTheLastCompleteCopyBeforeFailure() {
            final int[][] plane = new int[4096][];
            plane[0] = new int[1];
            plane[4095] = new int[1];
            final int[][][] cube = new int[7][][];
            java.util.Arrays.fill(cube, plane);

            assertThrows(IndexOutOfBoundsException.class, () -> Arrays.mutateViaFlatArray(cube, flat -> {
                java.util.Arrays.setAll(flat, i -> i);
                plane[4095] = new int[2];
            }));
            assertArrayEquals(new int[] { 12 }, plane[0]);
            assertArrayEquals(new int[] { 10, 11 }, plane[4095]);
        }

        @ParameterizedTest
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#primitiveTypes")
        void repeatedPrimitivePlanePreservesTheLastCompleteCopyBeforeAPartialFailure(final Class<?> type) {
            final Object tail = primitiveArray(type, 0, 0);
            final Object[] plane = (Object[]) nestedArray(type, 2, null, tail);
            final Object cube = nestedArray(type, 3, plane, plane, plane, plane, plane);
            final java.lang.reflect.Method mutate = arrayMethod("mutateViaFlatArray", type, 3, 2);
            final Object action = callback(mutate.getParameterTypes()[1], args -> {
                // Ten values fit three full visits and the first row of the fourth visit.
                plane[0] = primitiveArray(type, 0);
                final Object values = primitiveArray(type, 1, 2, 3, 4, 5, 6, 7, 9, 8, 10);
                System.arraycopy(values, 0, args[0], 0, 10);
                return null;
            });

            assertThrows(IndexOutOfBoundsException.class, () -> invokeArrayMethod(mutate, cube, action));
            assertTrue(java.util.Objects.deepEquals(primitiveArray(type, 10), plane[0]));
            assertTrue(java.util.Objects.deepEquals(primitiveArray(type, 9, 8), tail));
        }

        @Test
        void consecutivePrimitivePlanesUsePostActionLengthsAndKeepTheNextPlaneAligned() {
            final int[][] plane = { { 1 }, { 2, 3 } };
            final int[][] end = { { 4, 5 } };
            final int[][][] cube = { plane, plane, plane, null, plane, plane, plane, end };

            Arrays.mutateViaFlatArray(cube, flat -> {
                assertEquals(20, flat.length);
                plane[1] = null;
                java.util.Arrays.setAll(flat, i -> i + 1);
            });

            assertArrayEquals(new int[] { 6 }, plane[0]);
            assertArrayEquals(new int[] { 7, 8 }, end[0]);
        }

        @Test
        void interleavedSparsePlanesCountEveryVisitAndFollowReplacedRows() {
            final int[][] left = new int[256][];
            final int[][] right = new int[128][];
            left[17] = new int[] { 1 };
            left[18] = new int[] { 2, 3 };
            right[1] = new int[0];
            right[127] = new int[] { 4 };

            final int[][][] pattern = { null, new int[0][], left, right };
            final int[][][] cube = new int[4096][][];
            java.util.Arrays.setAll(cube, i -> pattern[i % pattern.length]);
            cube[0] = new int[128][]; // A distinct, empty first plane precedes the repeating pattern.
            assertEquals(cube.length, Arrays.totalElementCount(cube));

            final int[] detached = left[18];
            Arrays.mutateViaFlatArray(cube, flat -> {
                assertEquals(cube.length, flat.length);
                for (int i = 0; i < flat.length; i++) {
                    assertEquals(1 + i % 4, flat[i]);
                    flat[i] = i;
                }
                left[18] = new int[2];
            });

            final int end = cube.length;
            assertArrayEquals(new int[] { end - 4 }, left[17]);
            assertArrayEquals(new int[] { end - 3, end - 2 }, left[18]);
            assertArrayEquals(new int[] { end - 1 }, right[127]);
            assertArrayEquals(new int[] { 2, 3 }, detached);
        }

        @Test
        void repeatedPlaneGrownDuringActionRetainsWritesBeforeRunningOutOfElements() {
            final int[][] plane = { null, { 1, 2 }, null, null };
            final int[][][] cube = { plane, plane };
            assertThrows(IndexOutOfBoundsException.class, () -> Arrays.mutateViaFlatArray(cube, flat -> {
                plane[0] = new int[1];
                java.util.Arrays.setAll(flat, i -> i + 10);
            }));
            // The second occurrence has enough data for its first row only.
            assertArrayEquals(new int[] { 13 }, plane[0]);
            assertArrayEquals(new int[] { 11, 12 }, plane[1]);
        }

        @Test
        void repeatedObjectPlaneStopsAtTheFirstIncompatibleStore() {
            final String[] row = { "a", "b" };
            final Object[][] plane = { null, row, {} };
            final Object[][][] cube = { plane, plane, plane };
            assertThrows(ArrayStoreException.class, () -> fff.mutateViaFlatArray(cube, flat -> {
                flat[1] = "first";
                flat[2] = "second";
                flat[3] = 42;
                flat[4] = "unreachable";
            }));
            assertArrayEquals(new String[] { "second", "first" }, row);
        }

        @ParameterizedTest
        @ValueSource(ints = { 4, 4096 })
        void selfReferentialPlaneReadsReplacementRowsDuringCopyBack(final int size) {
            final Object[][] plane = new Object[size][];
            plane[0] = plane;
            final Object[][][] cube = { plane, plane, plane };
            final Object[] replacement = { "before" };
            fff.mutateViaFlatArray(cube, flat -> {
                // Writing the second range into the plane itself changes the next destination.
                flat[size] = null;
                flat[size + 1] = replacement;
                flat[2 * size] = "second";
                flat[2 * size + 1] = "third";
            });
            assertNull(plane[0]);
            assertSame(replacement, plane[1]);
            assertEquals("third", replacement[0]);
        }

        @Test
        void writingToTheOuterArrayAsARowRedirectsLaterPlanes() {
            final Object[][][] cube = new Object[3][][];
            final Object[][] original = { { "old" } };
            final Object[][] replacement = { { "before", "before" } };
            cube[0] = new Object[][] { cube };
            cube[1] = original;
            cube[2] = original;

            fff.mutateViaFlatArray(cube, flat -> {
                // The first row is the outer array. Its three stores redirect both
                // remaining values to a new plane before the next plane is read.
                assertEquals(5, flat.length);
                assertSame(cube[0], flat[0]);
                assertSame(original, flat[1]);
                assertSame(original, flat[2]);
                flat[1] = replacement;
                flat[2] = null;
                flat[3] = "first";
                flat[4] = "second";
            });

            assertSame(cube, cube[0][0]);
            assertSame(replacement, cube[1]);
            assertNull(cube[2]);
            assertArrayEquals(new Object[] { "first", "second" }, replacement[0]);
            assertArrayEquals(new Object[] { "old" }, original[0]);
        }

        @Test
        void interleavedObjectPlaneReadsRowsReplacedByAnEarlierCopy() {
            final Object[] original = { "initial" };
            final Object[] replacement = { "new" };
            final Object[][] plane = new Object[8192][];
            plane[0] = original;
            final Object[][] gap = { { "gap" } };
            // The fifth plane uses the whole shared plane as a row, so copying it can replace plane[0].
            final Object[][][] cube = { gap, plane, gap, plane, { plane }, plane };
            fff.mutateViaFlatArray(cube, flat -> {
                flat[3] = "second";
                flat[4] = replacement;
                flat[flat.length - 1] = "third";
            });

            assertSame(replacement, plane[0]);
            assertArrayEquals(new Object[] { "second" }, original);
            assertArrayEquals(new Object[] { "third" }, replacement);
        }

        @Test
        void writingIntoAnEmptyPlaneAsARowCanIntroduceANarrowerDestination() {
            final Object[][] empty = new Object[4096][];
            final Object[][] gap = { { "gap" } };
            final String[] inserted = { "old", "keep" };
            final Object[][][] tail = { gap, empty, gap, empty, { empty }, empty, { { "new", 42 } } };
            // Put the empty plane in a rotating slot. Invalidation must also reach entries
            // admitted after the cache first filled.
            final int prefix = 80;
            final Object[][][] cube = new Object[prefix + tail.length][][];
            for (int i = 0; i < prefix; i++) {
                cube[i] = new Object[4096][];
            }
            System.arraycopy(tail, 0, cube, prefix, tail.length);

            // The first two visits find no populated rows. Copying into the plane itself then
            // inserts a String[] just before its next visit, which must fail at the integer.
            assertThrows(ArrayStoreException.class, () -> fff.mutateViaFlatArray(cube, flat -> {
                assertEquals(empty.length + 4, flat.length);
                flat[2 + empty.length - 1] = inserted;
            }));
            assertSame(inserted, empty[empty.length - 1]);
            assertArrayEquals(new String[] { "new", "keep" }, inserted);
        }

        @Test
        void primitiveFlatMutationUsesTemporaryCopyAndLastSharedRowWins() {
            final int[] row = { 1, 2 };
            final int[][] grid = { row, null, row };
            Arrays.mutateViaFlatArray(grid, flat -> {
                assertArrayEquals(new int[] { 1, 2, 1, 2 }, flat);
                for (int i = 0; i < flat.length; i++) {
                    flat[i] = i + 10;
                }
                assertArrayEquals(new int[] { 1, 2 }, row);
            });
            assertArrayEquals(new int[] { 12, 13 }, row);
            assertSame(grid[0], grid[2]);

            final int[] cubeRow = { 3, 4 };
            final int[][][] cube = { { cubeRow }, null, { cubeRow } };
            Arrays.mutateViaFlatArray(cube, flat -> {
                for (int i = 0; i < flat.length; i++) {
                    flat[i] = i + 20;
                }
                assertArrayEquals(new int[] { 3, 4 }, cubeRow);
            });
            assertArrayEquals(new int[] { 22, 23 }, cubeRow);
            assertSame(cube[0][0], cube[2][0]);
        }

        @Test
        void mutateViaFlatArray_byteGrid_sortsValuesInRowOrder() {
            // mutateViaFlatArray({{3,1},{4,2}}, t -> sort(t)) => {{1,2},{3,4}}
            byte[][] arr = { { 3, 1 }, { 4, 2 } };
            Arrays.mutateViaFlatArray(arr, t -> java.util.Arrays.sort(t));
            assertArrayEquals(new byte[] { 1, 2 }, arr[0]);
            assertArrayEquals(new byte[] { 3, 4 }, arr[1]);
        }

        @Test
        void mutateViaFlatArray_doubleCube_sortsValuesInRowOrder() {
            double[][][] cube = { { { 9.0, 2.0 } }, { { 5.0 }, { 1.0 } } };
            Arrays.mutateViaFlatArray(cube, arr -> java.util.Arrays.sort(arr));
            assertArrayEquals(new double[] { 1.0, 2.0 }, cube[0][0], 0.0);
            assertArrayEquals(new double[] { 5.0 }, cube[1][0], 0.0);
            assertArrayEquals(new double[] { 9.0 }, cube[1][1], 0.0);
        }

        @Test
        void mutateViaFlatArray_floatGrid_sortsValuesInRowOrder() {
            float[][] grid = { { 4.0f, 1.0f }, { 3.0f, 2.0f } };
            Arrays.mutateViaFlatArray(grid, t -> java.util.Arrays.sort(t));
            assertArrayEquals(new float[] { 1.0f, 2.0f }, grid[0], 0.0f);
            assertArrayEquals(new float[] { 3.0f, 4.0f }, grid[1], 0.0f);
        }

        @ParameterizedTest
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#printableTypes")
        void compactedPlanesSkipDistinctEmptyRowsAndRetainAliasesInOrder(final Class<?> type) {
            // Integer rows use the ordinary reference copier, so we can inspect the same
            // compact representation for all nine array types.
            final Class<?> elementType = type.isPrimitive() ? type : Integer.class;
            final Object[] plane = (Object[]) java.lang.reflect.Array.newInstance(elementType, 4096, 0);
            final Object first = primitiveArray(elementType, 1);
            final Object shared = primitiveArray(elementType, 2);
            final Object last = primitiveArray(elementType, 3);
            // Gaps of seven, eight and nine rows straddle the switch to typed scanning.
            // The neighboring rows and aliases must survive both passes in order.
            plane[0] = first;
            plane[8] = shared;
            plane[17] = first;
            plane[27] = shared;
            plane[28] = last;
            plane[456] = null;
            plane[789] = shared;
            plane[plane.length - 1] = last;
            final Object[] expected = { first, shared, first, shared, last, shared, last };
            final Object separator = nestedArray(elementType, 2, (Object) null);
            final Object[][] cube = (Object[][]) nestedArray(elementType, 3, plane, separator, plane, separator, plane);

            final List<Object[]> copies = new ArrayList<>();
            Arrays.copyBackPlanes(cube, java.lang.reflect.Array.newInstance(elementType, expected.length * 3), (rows, source, offset) -> {
                if (rows == separator) {
                    return offset;
                }
                copies.add(rows);
                return offset + expected.length;
            });

            assertEquals(3, copies.size());
            assertSame(plane, copies.get(0));
            final Object[] compact = copies.get(1);
            assertSame(plane.getClass(), compact.getClass());
            assertEquals(expected.length, compact.length);
            for (int i = 0; i < expected.length; i++) {
                assertSame(expected[i], compact[i]);
            }
            assertSame(compact, copies.get(2));
        }

        @Test
        void sparseRepeatedReferencePlanesExerciseAllCompactionBranchesAndPenultimateSkip() {
            // 3 visits per plane trigger compaction on visit 2 (indices 4..7 < 10) and cache reuse on visit 3 (indices 8..11).
            final String[][] emptyPlane = new String[4096][];
            emptyPlane[10] = new String[0];

            final String[][] oneRowPlane = new String[4096][];
            oneRowPlane[2048] = new String[] { "a", "b" };

            final String[][] twoRowPlane = new String[4096][];
            twoRowPlane[100] = new String[] { "c" };
            twoRowPlane[200] = new String[0]; // empty row inside [first, last]
            twoRowPlane[3900] = new String[] { "d", "e" };

            final String[][] densePlane = new String[4096][];
            final String[] sharedDenseRow = new String[] { "z" };
            java.util.Arrays.fill(densePlane, 0, 2049, sharedDenseRow); // count > plane.length / 2 hits dense fallback

            final String[][][] compactedCube = { emptyPlane, oneRowPlane, twoRowPlane, densePlane, emptyPlane, oneRowPlane, twoRowPlane, densePlane, emptyPlane,
                    oneRowPlane, twoRowPlane, densePlane };
            final int perVisit = 2 + 3 + 2049;
            Arrays.fff.mutateViaFlatArray(compactedCube, flat -> {
                assertEquals(perVisit * 3, flat.length);
                final int lastVisitOffset = perVisit * 2;
                flat[lastVisitOffset] = "a_final";
                flat[lastVisitOffset + 1] = "b_final";
                flat[lastVisitOffset + 2] = "c_final";
                flat[lastVisitOffset + 3] = "d_final";
                flat[lastVisitOffset + 4] = "e_final";
                flat[flat.length - 1] = "z_final";
            });
            assertArrayEquals(new String[] { "a_final", "b_final" }, oneRowPlane[2048]);
            assertArrayEquals(new String[] { "c_final" }, twoRowPlane[100]);
            assertArrayEquals(new String[] { "d_final", "e_final" }, twoRowPlane[3900]);
            assertArrayEquals(new String[] { "z_final" }, sharedDenseRow);

            // Penultimate-slot 2-visit pattern {A, B, A, B}: index 2 hits the penultimate non-compaction skip.
            final String[][][] penultimateCube = { oneRowPlane, twoRowPlane, oneRowPlane, twoRowPlane };
            Arrays.fff.mutateViaFlatArray(penultimateCube, flat -> {
                assertEquals(10, flat.length);
                for (int i = 0; i < flat.length; i++) {
                    flat[i] = "p" + i;
                }
            });
            assertArrayEquals(new String[] { "p5", "p6" }, oneRowPlane[2048]);
            assertArrayEquals(new String[] { "p7" }, twoRowPlane[100]);
            assertArrayEquals(new String[] { "p8", "p9" }, twoRowPlane[3900]);

            // Self-referential Object[][] plane (row == plane) triggers direct traversal fallback with mayAliasPlanes == true.
            final Object[][] selfPlane = new Object[4096][];
            selfPlane[100] = selfPlane;
            final Object[] sentinelRow = { "sentinel" };
            final Object[][][] aliasingCube = { selfPlane, selfPlane, selfPlane };
            Arrays.fff.mutateViaFlatArray(aliasingCube, flat -> {
                assertEquals(4096 * 3, flat.length);
                // Mutate slot 50 (before self-reference slot 100) on the final visit so visit 3 does not revisit it.
                flat[4096 * 2 + 50] = sentinelRow;
            });
            assertSame(sentinelRow, selfPlane[50]);

            // Array-valued element type (String[][][][], where elementType is String[]) hits Object[].class.isAssignableFrom(elementType).
            final String[][][] arrayElementPlane = new String[4096][][];
            arrayElementPlane[100] = new String[][] { { "old1" } };
            arrayElementPlane[3900] = new String[][] { { "old2" } };
            final String[][][][] arrayElementCube = { arrayElementPlane, arrayElementPlane, arrayElementPlane };
            final String[] updatedFirst = { "new1" };
            final String[] updatedSecond = { "new2" };
            Arrays.fff.mutateViaFlatArray(arrayElementCube, flat -> {
                assertEquals(6, flat.length);
                flat[4] = updatedFirst;
                flat[5] = updatedSecond;
            });
            assertSame(updatedFirst, arrayElementPlane[100][0]);
            assertSame(updatedSecond, arrayElementPlane[3900][0]);
        }

        @ParameterizedTest(name = "{0}: 3-visit sparse primitive planes exercise all compaction branches")
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#primitiveTypes")
        void sparseRepeatedPrimitivePlanesExerciseAllCompactorBranches(final Class<?> type) throws Throwable {
            final Class<?> rowType = primitiveArray(type).getClass();
            final Class<?> planeType = java.lang.reflect.Array.newInstance(rowType, 0).getClass();
            final Class<?> cubeType = java.lang.reflect.Array.newInstance(planeType, 0).getClass();

            final Object emptyPlane = java.lang.reflect.Array.newInstance(rowType, 4096);
            java.lang.reflect.Array.set(emptyPlane, 10, primitiveArray(type));

            final Object oneRow = primitiveArray(type, 1);
            final Object oneRowPlane = java.lang.reflect.Array.newInstance(rowType, 4096);
            java.lang.reflect.Array.set(oneRowPlane, 2048, oneRow);

            final Object firstRow = primitiveArray(type, 1);
            final Object lastRow = primitiveArray(type, 0, 1);
            final Object twoRowPlane = java.lang.reflect.Array.newInstance(rowType, 4096);
            java.lang.reflect.Array.set(twoRowPlane, 100, firstRow);
            java.lang.reflect.Array.set(twoRowPlane, 200, primitiveArray(type)); // empty row inside [first, last]
            java.lang.reflect.Array.set(twoRowPlane, 3900, lastRow);

            final Object denseRow = primitiveArray(type, 1);
            final Object densePlane = java.lang.reflect.Array.newInstance(rowType, 4096);
            for (int i = 0; i <= 2048; i++) {
                java.lang.reflect.Array.set(densePlane, i, denseRow); // count == 2049 > limit (2048) hits dense fallback
            }

            // 3 visits per plane trigger compaction on visit 2 (indices 4..7 < 10) and cache reuse on visit 3 (indices 8..11).
            final Object cube = java.lang.reflect.Array.newInstance(planeType, 12);
            final Object[] pattern = { emptyPlane, oneRowPlane, twoRowPlane, densePlane };
            for (int i = 0; i < 12; i++) {
                java.lang.reflect.Array.set(cube, i, pattern[i % 4]);
            }

            final int perVisit = 1 + 3 + 2049;
            // Distinct expected values per slot verify row-order and offset copy-back, not just branch execution.
            final Object expectedOne = primitiveValue(type, type == boolean.class ? 0 : 10);
            final Object expectedFirst = primitiveValue(type, type == boolean.class ? 0 : 11);
            final Object expectedLast0 = primitiveValue(type, type == boolean.class ? 1 : 12);
            final Object expectedLast1 = primitiveValue(type, type == boolean.class ? 0 : 13);
            final Object expectedDense = primitiveValue(type, type == boolean.class ? 0 : 14);
            final java.lang.reflect.Method mutate = Arrays.class.getMethod("mutateViaFlatArray", cubeType,
                    arrayMethod("mutateViaFlatArray", type, 3, 2).getParameterTypes()[1]);
            final Object action = callback(mutate.getParameterTypes()[1], args -> {
                final Object flat = args[0];
                assertEquals(perVisit * 3, java.lang.reflect.Array.getLength(flat));
                final int lastVisitOffset = perVisit * 2;
                java.lang.reflect.Array.set(flat, lastVisitOffset, expectedOne);
                java.lang.reflect.Array.set(flat, lastVisitOffset + 1, expectedFirst);
                java.lang.reflect.Array.set(flat, lastVisitOffset + 2, expectedLast0);
                java.lang.reflect.Array.set(flat, lastVisitOffset + 3, expectedLast1);
                java.lang.reflect.Array.set(flat, perVisit * 3 - 1, expectedDense);
                return null;
            });

            invokeArrayMethod(mutate, cube, action);

            assertEquals(expectedOne, java.lang.reflect.Array.get(oneRow, 0));
            assertEquals(expectedFirst, java.lang.reflect.Array.get(firstRow, 0));
            assertEquals(expectedLast0, java.lang.reflect.Array.get(lastRow, 0));
            assertEquals(expectedLast1, java.lang.reflect.Array.get(lastRow, 1));
            assertEquals(expectedDense, java.lang.reflect.Array.get(denseRow, 0));
        }
    }
}
