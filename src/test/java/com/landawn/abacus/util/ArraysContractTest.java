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

import static com.landawn.abacus.util.ArrayTestSupport.captureStandardOutput;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;

import com.landawn.abacus.util.Arrays.ff;
import com.landawn.abacus.util.Arrays.fff;

class ArraysContractTest {

    @Nested
    class CrossOperationContractTests {

        @Test
        @ResourceLock(Resources.SYSTEM_OUT)
        void composedMappingPrintsZippedLabelsWithNestedIndentation() {
            final int[][][] cube = { { { 1, 2 }, null }, {}, { { 3 } } };
            final String[][][] labels = Arrays.mapToObj(cube, v -> "v" + v, String.class);
            final String[][][] upper = fff.map(labels, String::toUpperCase);
            final String[][][] tagged = fff.zip(upper, labels, (u, l) -> u + "=" + l, String.class);

            assertArrayEquals(new String[][][] { { { "V1=v1", "V2=v2" }, {} }, {}, { { "V3=v3" } } }, tagged);

            final String expected = "[[[V1=v1, V2=v2],\n  []],\n [],\n [[V3=v3]]]";
            final String output = captureStandardOutput(() -> assertEquals(expected, Arrays.println(tagged)));
            assertEquals(expected + System.lineSeparator(), output);
        }

        @Test
        void updateAndMapHandleNullElementsInObjectCubes() throws Exception {
            // Test updateAll with null elements in array
            Integer[][][] arr = { { { 1, null, 2 } }, { { null, 3 } } };
            fff.updateAll(arr, n -> n == null ? 0 : n * 2);
            assertEquals(2, arr[0][0][0]);
            assertEquals(0, arr[0][0][1]);
            assertEquals(4, arr[0][0][2]);
            assertEquals(0, arr[1][0][0]);
            assertEquals(6, arr[1][0][1]);

            // Test map with function that can handle nulls
            String[][][] strArr = { { { null, "hello" } }, { { null, null } } };
            String[][][] mapped = fff.map(strArr, s -> s == null ? "NULL" : s.toUpperCase());
            assertEquals("NULL", mapped[0][0][0]);
            assertEquals("HELLO", mapped[0][0][1]);
            assertEquals("NULL", mapped[1][0][0]);
            assertEquals("NULL", mapped[1][0][1]);
        }

        @Test
        void updateAllAndZipCallbacks_receiveNullElements() {
            // map/mapToX are covered by ArraysMappingTest and replaceIf by ArraysMutationTest.
            final String[][] updated2 = { { null, "a" }, null };
            ff.updateAll(updated2, s -> s + "!");
            assertArrayEquals(new String[][] { { "null!", "a!" }, null }, updated2);

            final String[][][] updated3 = { { { null, "a" }, null }, null };
            fff.updateAll(updated3, s -> s + "!");
            assertArrayEquals(new String[][][] { { { "null!", "a!" }, null }, null }, updated3);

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
        void functionalArgumentsAreValidatedForEmptyInputs() {
            final Throwables.BooleanFunction<String, RuntimeException> booleanMapper = null;
            final Throwables.IntUnaryOperator<RuntimeException> intOperator = null;
            final Throwables.IntBinaryOperator<RuntimeException> intZipFunction = null;
            final Throwables.Function<String, Integer, RuntimeException> objectMapper = null;

            assertThrows(IllegalArgumentException.class, () -> Arrays.mapToObj((boolean[]) null, booleanMapper, String.class));
            assertThrows(IllegalArgumentException.class, () -> Arrays.updateAll(new int[0][], intOperator));
            assertThrows(IllegalArgumentException.class, () -> Arrays.zip((int[]) null, new int[0], intZipFunction));
            assertThrows(IllegalArgumentException.class, () -> Arrays.ff.map((String[][]) null, objectMapper, Integer.class));
        }

        @Test
        void countFlattenAndMapPreserveTheOrderOfADenseCube() throws Exception {
            // Test with larger arrays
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

            // Test totalElementCount
            long count = fff.totalElementCount(largeArr);
            assertEquals(1000, count);

            // Test flatten
            Integer[] flattened = fff.flatten(largeArr);
            assertEquals(1000, flattened.length);
            assertEquals(0, flattened[0]);
            assertEquals(999, flattened[999]);

            // Test map
            Integer[][][] doubled = fff.map(largeArr, n -> n * 2);
            assertEquals(0, doubled[0][0][0]);
            assertEquals(1998, doubled[9][9][9]);
        }

        @Test
        void cachedPlaneCrossingTheFlatArrayLimitFailsBeforeMutation() {
            // The short middle plane separates two visits of exactly 2^30 elements.
            // Counting can represent their total, but neither flat operation can.
            final int[][] plane = new int[1 << 14][];
            java.util.Arrays.fill(plane, new int[1 << 16]);
            final int[][][] cube = { plane, { null }, plane };
            assertEquals(1L << 31, Arrays.totalElementCount(cube));
            assertThrows(ArithmeticException.class, () -> Arrays.flatten(cube));
            assertThrows(ArithmeticException.class, () -> Arrays.mutateViaFlatArray(cube, flat -> {
                throw new AssertionError("An oversized input must be rejected before invoking the action");
            }));
        }

        @Test
        void aliasedPlanesCanBeCountedBeyondTheFlatArrayLimit() {
            // Aliased 3D planes whose total exceeds Integer.MAX_VALUE (300 * 1_000 * 10_000 = 3_000_000_000L)
            final int[] intRow = new int[10_000];
            final int[][] intPlane = new int[1_000][];
            java.util.Arrays.fill(intPlane, intRow);
            final int[][][] intCube = new int[300][][];
            java.util.Arrays.fill(intCube, intPlane);
            assertEquals(3_000_000_000L, Arrays.totalElementCount(intCube));
            assertThrows(ArithmeticException.class, () -> Arrays.flatten(intCube));

            final String[] objRow = new String[10_000];
            final String[][] objPlane = new String[1_000][];
            java.util.Arrays.fill(objPlane, objRow);
            final String[][][] objCube = new String[300][][];
            java.util.Arrays.fill(objCube, objPlane);
            assertEquals(3_000_000_000L, fff.totalElementCount(objCube));
            assertThrows(ArithmeticException.class, () -> fff.flatten(objCube));

            // Each individual plane can also exceed the range of an int.
            final int[][] largePlane = new int[300_000][];
            java.util.Arrays.fill(largePlane, intRow);
            assertEquals(6_000_000_000L, Arrays.totalElementCount(new int[][][] { largePlane, largePlane }));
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
    }
}
