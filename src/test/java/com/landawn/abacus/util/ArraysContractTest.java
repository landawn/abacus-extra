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

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import com.landawn.abacus.util.Arrays.ff;
import com.landawn.abacus.util.Arrays.fff;

class ArraysContractTest {

    @Nested
    class CrossOperationContractTests {

        @Test
        void composedMapping_formatsNestedResults() {
            final int[][][] cube = { { { 1, 2 }, null }, {}, { { 3 } } };
            final String[][][] labels = Arrays.mapToObj(cube, v -> "v" + v, String.class);
            final String[][][] upper = fff.map(labels, String::toUpperCase);
            final String[][][] tagged = fff.zip(upper, labels, (u, l) -> u + "=" + l, String.class);

            assertArrayEquals(new String[][][] { { { "V1=v1", "V2=v2" }, {} }, {}, { { "V3=v3" } } }, tagged);

            final PrintStream originalOut = System.out;
            final ByteArrayOutputStream captured = new ByteArrayOutputStream();
            final String returned;
            try (PrintStream redirect = new PrintStream(captured, true, StandardCharsets.UTF_8)) {
                System.setOut(redirect);
                returned = Arrays.println(tagged);
            } finally {
                System.setOut(originalOut);
            }

            assertEquals("[[[V1=v1, V2=v2],\n  []],\n [],\n [[V3=v3]]]", returned);
            assertEquals(returned + System.lineSeparator(), captured.toString(StandardCharsets.UTF_8));
        }

        @Test
        void edgeCasesWithNullElements() throws Exception {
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
        void zipDefaults_neverReplaceExistingNullElements() {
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

        @Test
        void explicitTargetElementTypeIsValidated() {
            final Class<String> targetElementType = null;
            final List<Executable> calls = List.of(//
                    () -> Arrays.mapToObj((boolean[]) null, ignored -> "", targetElementType),
                    () -> Arrays.mapToObj((boolean[][]) null, ignored -> "", targetElementType),
                    () -> Arrays.mapToObj((boolean[][][]) null, ignored -> "", targetElementType),
                    () -> Arrays.mapToObj((char[]) null, ignored -> "", targetElementType),
                    () -> Arrays.mapToObj((char[][]) null, ignored -> "", targetElementType),
                    () -> Arrays.mapToObj((char[][][]) null, ignored -> "", targetElementType),
                    () -> Arrays.mapToObj((byte[]) null, ignored -> "", targetElementType),
                    () -> Arrays.mapToObj((byte[][]) null, ignored -> "", targetElementType),
                    () -> Arrays.mapToObj((byte[][][]) null, ignored -> "", targetElementType),
                    () -> Arrays.mapToObj((short[]) null, ignored -> "", targetElementType),
                    () -> Arrays.mapToObj((short[][]) null, ignored -> "", targetElementType),
                    () -> Arrays.mapToObj((short[][][]) null, ignored -> "", targetElementType),
                    () -> Arrays.mapToObj((int[]) null, ignored -> "", targetElementType),
                    () -> Arrays.mapToObj((int[][]) null, ignored -> "", targetElementType),
                    () -> Arrays.mapToObj((int[][][]) null, ignored -> "", targetElementType),
                    () -> Arrays.mapToObj((long[]) null, ignored -> "", targetElementType),
                    () -> Arrays.mapToObj((long[][]) null, ignored -> "", targetElementType),
                    () -> Arrays.mapToObj((long[][][]) null, ignored -> "", targetElementType),
                    () -> Arrays.mapToObj((float[]) null, ignored -> "", targetElementType),
                    () -> Arrays.mapToObj((float[][]) null, ignored -> "", targetElementType),
                    () -> Arrays.mapToObj((float[][][]) null, ignored -> "", targetElementType),
                    () -> Arrays.mapToObj((double[]) null, ignored -> "", targetElementType),
                    () -> Arrays.mapToObj((double[][]) null, ignored -> "", targetElementType),
                    () -> Arrays.mapToObj((double[][][]) null, ignored -> "", targetElementType),
                    () -> Arrays.f.map((String[]) null, ignored -> "", targetElementType),
                    () -> Arrays.ff.map((String[][]) null, ignored -> "", targetElementType),
                    () -> Arrays.ff.zip((String[][]) null, (String[][]) null, (left, right) -> "", targetElementType),
                    () -> Arrays.ff.zip((String[][]) null, (String[][]) null, "", "", (left, right) -> "", targetElementType),
                    () -> Arrays.ff.zip((String[][]) null, (String[][]) null, (String[][]) null, (first, second, third) -> "", targetElementType),
                    () -> Arrays.ff.zip((String[][]) null, (String[][]) null, (String[][]) null, "", "", "", (first, second, third) -> "", targetElementType),
                    () -> Arrays.fff.map((String[][][]) null, ignored -> "", targetElementType),
                    () -> Arrays.fff.zip((String[][][]) null, (String[][][]) null, (left, right) -> "", targetElementType),
                    () -> Arrays.fff.zip((String[][][]) null, (String[][][]) null, "", "", (left, right) -> "", targetElementType),
                    () -> Arrays.fff.zip((String[][][]) null, (String[][][]) null, (String[][][]) null, (first, second, third) -> "", targetElementType),
                    () -> Arrays.fff.zip((String[][][]) null, (String[][][]) null, (String[][][]) null, "", "", "", (first, second, third) -> "",
                            targetElementType));

            for (final Executable call : calls) {
                final IllegalArgumentException error = assertThrows(IllegalArgumentException.class, call);
                assertEquals("'targetElementType' cannot be null", error.getMessage());
            }
        }

        @Test
        @SuppressWarnings("unchecked")
        void explicitTargetOperationsRejectValuesIncompatibleWithTheRuntimeClass() {
            // An unchecked class token can disagree with its generic type, so the array store remains a runtime check.
            final Class<Number> integerType = (Class<Number>) (Class<?>) Integer.class;
            final Number[][] grid = { { 1 } };
            final Number[][][] cube = { grid };
            final List<Executable> operations = List.of(//
                    () -> Arrays.mapToObj(new boolean[] { true }, value -> 1.5d, integerType),
                    () -> Arrays.mapToObj(new int[][] { { 1 } }, value -> 1.5d, integerType),
                    () -> Arrays.mapToObj(new double[][][] { { { 1 } } }, value -> 1.5d, integerType), () -> Arrays.f.map(grid[0], value -> 1.5d, integerType),
                    () -> Arrays.ff.map(grid, value -> 1.5d, integerType), () -> Arrays.fff.map(cube, value -> 1.5d, integerType),
                    () -> Arrays.ff.zip(grid, grid, (left, right) -> 1.5d, integerType),
                    () -> Arrays.ff.zip(grid, null, 0, 0, (left, right) -> 1.5d, integerType),
                    () -> Arrays.ff.zip(grid, grid, grid, (first, second, third) -> 1.5d, integerType),
                    () -> Arrays.ff.zip(grid, null, null, 0, 0, 0, (first, second, third) -> 1.5d, integerType),
                    () -> Arrays.fff.zip(cube, cube, (left, right) -> 1.5d, integerType),
                    () -> Arrays.fff.zip(cube, null, 0, 0, (left, right) -> 1.5d, integerType),
                    () -> Arrays.fff.zip(cube, cube, cube, (first, second, third) -> 1.5d, integerType),
                    () -> Arrays.fff.zip(cube, null, null, 0, 0, 0, (first, second, third) -> 1.5d, integerType));

            for (final Executable operation : operations) {
                assertThrows(ArrayStoreException.class, operation);
            }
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
        @SuppressWarnings("unchecked")
        void inferredGenericOperationsPreserveCallbackArrayStoreExceptions() {
            final Integer[][] a2 = { { 1 } };
            final Integer[][] b2 = { { 2 } };
            final Integer[][] c2 = { { 3 } };
            final Integer[][][] a3 = { a2 };
            final Integer[][][] b3 = { b2 };
            final Integer[][][] c3 = { c2 };
            final ArrayStoreException failure = new ArrayStoreException("from callback");

            assertTrue(assertThrows(ArrayStoreException.class, () -> Arrays.ff.map(a2, value -> {
                throw failure;
            })) == failure);
            assertTrue(assertThrows(ArrayStoreException.class, () -> Arrays.ff.zip(a2, b2, (left, right) -> {
                throw failure;
            })) == failure);
            assertTrue(assertThrows(ArrayStoreException.class, () -> Arrays.ff.zip(a2, b2, 0, 0, (left, right) -> {
                throw failure;
            })) == failure);
            assertTrue(assertThrows(ArrayStoreException.class, () -> Arrays.ff.zip(a2, b2, c2, (first, second, third) -> {
                throw failure;
            })) == failure);
            assertTrue(assertThrows(ArrayStoreException.class, () -> Arrays.ff.zip(a2, b2, c2, 0, 0, 0, (first, second, third) -> {
                throw failure;
            })) == failure);

            assertTrue(assertThrows(ArrayStoreException.class, () -> Arrays.fff.map(a3, value -> {
                throw failure;
            })) == failure);
            assertTrue(assertThrows(ArrayStoreException.class, () -> Arrays.fff.zip(a3, b3, (left, right) -> {
                throw failure;
            })) == failure);
            assertTrue(assertThrows(ArrayStoreException.class, () -> Arrays.fff.zip(a3, b3, 0, 0, (left, right) -> {
                throw failure;
            })) == failure);
            assertTrue(assertThrows(ArrayStoreException.class, () -> Arrays.fff.zip(a3, b3, c3, (first, second, third) -> {
                throw failure;
            })) == failure);
            assertTrue(assertThrows(ArrayStoreException.class, () -> Arrays.fff.zip(a3, b3, c3, 0, 0, 0, (first, second, third) -> {
                throw failure;
            })) == failure);

            final Number[][] narrowRuntimeType = new Integer[][] { { 1 } };
            assertThrows(IllegalArgumentException.class, () -> Arrays.ff.map(narrowRuntimeType, value -> 1.5d));

            final Class<Number> integerRuntimeType = (Class<Number>) (Class<?>) Integer.class;
            final ArrayStoreException nestedStorageFailure = assertThrows(ArrayStoreException.class, () -> Arrays.ff.map(a2, value -> {
                Arrays.f.map(new Integer[] { 1 }, ignored -> 1.5d, integerRuntimeType);
                return value;
            }));
            assertEquals(ArrayStoreException.class, nestedStorageFailure.getClass());
        }

        @Test
        void largeArrayOperations() throws Exception {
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
        @SuppressWarnings("unchecked")
        void resultTypesCannotExceedTheJvmArrayDimensionLimit() {
            final Class<Object> type252 = (Class<Object>) (Class<?>) arrayWithDimensions(252).getClass();
            final Class<Object> type253 = (Class<Object>) (Class<?>) arrayWithDimensions(253).getClass();
            final Class<Object> type254 = (Class<Object>) (Class<?>) arrayWithDimensions(254).getClass();
            final Class<Object> type255 = (Class<Object>) (Class<?>) arrayWithDimensions(255).getClass();
            final List<Executable> operations = List.of(//
                    () -> Arrays.mapToObj((boolean[]) null, value -> null, type255), () -> Arrays.mapToObj((boolean[][]) null, value -> null, type254),
                    () -> Arrays.mapToObj((boolean[][][]) null, value -> null, type253), () -> Arrays.mapToObj((char[]) null, value -> null, type255),
                    () -> Arrays.mapToObj((char[][]) null, value -> null, type254), () -> Arrays.mapToObj((char[][][]) null, value -> null, type253),
                    () -> Arrays.mapToObj((byte[]) null, value -> null, type255), () -> Arrays.mapToObj((byte[][]) null, value -> null, type254),
                    () -> Arrays.mapToObj((byte[][][]) null, value -> null, type253), () -> Arrays.mapToObj((short[]) null, value -> null, type255),
                    () -> Arrays.mapToObj((short[][]) null, value -> null, type254), () -> Arrays.mapToObj((short[][][]) null, value -> null, type253),
                    () -> Arrays.mapToObj((int[]) null, value -> null, type255), () -> Arrays.mapToObj((int[][]) null, value -> null, type254),
                    () -> Arrays.mapToObj((int[][][]) null, value -> null, type253), () -> Arrays.mapToObj((long[]) null, value -> null, type255),
                    () -> Arrays.mapToObj((long[][]) null, value -> null, type254), () -> Arrays.mapToObj((long[][][]) null, value -> null, type253),
                    () -> Arrays.mapToObj((float[]) null, value -> null, type255), () -> Arrays.mapToObj((float[][]) null, value -> null, type254),
                    () -> Arrays.mapToObj((float[][][]) null, value -> null, type253), () -> Arrays.mapToObj((double[]) null, value -> null, type255),
                    () -> Arrays.mapToObj((double[][]) null, value -> null, type254), () -> Arrays.mapToObj((double[][][]) null, value -> null, type253),
                    () -> Arrays.f.map((Object[]) null, value -> null, type255), () -> Arrays.ff.map((Object[][]) null, value -> null, type254),
                    () -> Arrays.fff.map((Object[][][]) null, value -> null, type253), () -> Arrays.ff.zip(null, null, (left, right) -> null, type254),
                    () -> Arrays.ff.zip(null, null, null, null, (left, right) -> null, type254),
                    () -> Arrays.ff.zip(null, null, null, (first, second, third) -> null, type254),
                    () -> Arrays.ff.zip(null, null, null, null, null, null, (first, second, third) -> null, type254),
                    () -> Arrays.ff.zip(null, null, arrayWithDimensions(254), null, (left, right) -> left),
                    () -> Arrays.ff.zip(null, null, null, arrayWithDimensions(254), null, null, (first, second, third) -> first),
                    () -> Arrays.fff.zip(null, null, (left, right) -> null, type253),
                    () -> Arrays.fff.zip(null, null, null, null, (left, right) -> null, type253),
                    () -> Arrays.fff.zip(null, null, null, (first, second, third) -> null, type253),
                    () -> Arrays.fff.zip(null, null, null, null, null, null, (first, second, third) -> null, type253),
                    () -> Arrays.fff.zip(null, null, arrayWithDimensions(253), null, (left, right) -> left),
                    () -> Arrays.fff.zip(null, null, null, arrayWithDimensions(253), null, null, (first, second, third) -> first),
                    () -> Arrays.ff.reshape(arrayWithDimensions(255), 1), () -> Arrays.fff.reshape(arrayWithDimensions(254), 1, 1));

            for (final Executable operation : operations) {
                final IllegalArgumentException e = assertThrows(IllegalArgumentException.class, operation);
                // Surfaced as Array.newInstance's own IAE, not a translated Class.arrayType() UnsupportedOperationException
                // whose message would just be "java.lang.IllegalArgumentException".
                assertFalse(e.getCause() instanceof UnsupportedOperationException, String.valueOf(e.getCause()));
                assertNotEquals(IllegalArgumentException.class.getName(), e.getMessage());
            }

            // The 255-dimension boundary itself is legal, including on empty inputs.
            assertEquals(type255, Arrays.mapToObj((int[]) null, value -> null, type254).getClass());
            assertEquals(type255, Arrays.ff.map((Object[][]) null, value -> null, type253).getClass());
            assertEquals(type255, Arrays.mapToObj((int[][]) null, value -> null, type253).getClass());
            assertEquals(type255, Arrays.mapToObj((int[][][]) null, value -> null, type252).getClass());
            assertEquals(type255, Arrays.fff.map((Object[][][]) null, value -> null, type252).getClass());
            assertEquals(type255, Arrays.ff.reshape(arrayWithDimensions(254), 1).getClass());
            assertEquals(type255, Arrays.fff.reshape(arrayWithDimensions(253), 1, 1).getClass());
        }

        @Test
        void inferredGenericOperationsTranslateIncompatibleStoresWithArrayStoreCause() {
            final Number[][] grid = new Integer[][] { { 1 } };
            final Number[][][] cube = new Integer[][][] { (Integer[][]) grid };

            final List<Executable> operations = List.of(//
                    () -> Arrays.ff.map(grid, value -> 1.5d), () -> Arrays.ff.zip(grid, grid, (left, right) -> 1.5d),
                    () -> Arrays.ff.zip(grid, null, 0, 0, (left, right) -> 1.5d),
                    () -> Arrays.ff.zip((Number[][]) null, grid, (Number) 0, (Number) 0, (left, right) -> 1.5d),
                    () -> Arrays.ff.zip(grid, grid, grid, (first, second, third) -> 1.5d),
                    () -> Arrays.ff.zip(grid, null, null, 0, 0, 0, (first, second, third) -> 1.5d), () -> Arrays.fff.map(cube, value -> 1.5d),
                    () -> Arrays.fff.zip(cube, cube, (left, right) -> 1.5d), () -> Arrays.fff.zip(cube, null, 0, 0, (left, right) -> 1.5d),
                    () -> Arrays.fff.zip((Number[][][]) null, cube, (Number) 0, (Number) 0, (left, right) -> 1.5d),
                    () -> Arrays.fff.zip(cube, cube, cube, (first, second, third) -> 1.5d),
                    () -> Arrays.fff.zip(cube, null, null, 0, 0, 0, (first, second, third) -> 1.5d));

            for (final Executable operation : operations) {
                final IllegalArgumentException error = assertThrows(IllegalArgumentException.class, operation);
                assertInstanceOf(ArrayStoreException.class, error.getCause());
                assertTrue(error.getMessage().contains(Integer.class.getName()));
            }
        }

        @Test
        void inferredGenericDefaultZipWithNullFirstArrayPropagatesCallbackArrayStoreException() {
            final Integer[][] b2 = { { 2 } };
            final Integer[][] c2 = { { 3 } };
            final Integer[][][] b3 = { b2 };
            final Integer[][][] c3 = { c2 };
            final ArrayStoreException failure = new ArrayStoreException("callback failure with null first input");

            assertSame(failure, assertThrows(ArrayStoreException.class, () -> Arrays.ff.zip((Integer[][]) null, b2, 0, 0, (left, right) -> {
                throw failure;
            })));
            assertSame(failure, assertThrows(ArrayStoreException.class, () -> Arrays.ff.zip((Integer[][]) null, b2, c2, 0, 0, 0, (first, second, third) -> {
                throw failure;
            })));
            assertSame(failure, assertThrows(ArrayStoreException.class, () -> Arrays.fff.zip((Integer[][][]) null, b3, 0, 0, (left, right) -> {
                throw failure;
            })));
            assertSame(failure, assertThrows(ArrayStoreException.class, () -> Arrays.fff.zip((Integer[][][]) null, b3, c3, 0, 0, 0, (first, second, third) -> {
                throw failure;
            })));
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

        @Test
        void inferredOperationsFormatArrayTargetElementTypesWithReadableTypeNames() {
            final Object[][][] grid = new String[][][] { { { "a" } } };
            final Object[][][][] cube = new String[][][][] { (String[][][]) grid };

            final IllegalArgumentException map2dError = assertThrows(IllegalArgumentException.class, () -> Arrays.ff.map(grid, ignored -> new Integer[] { 1 }));
            assertTrue(map2dError.getMessage().contains("java.lang.String[]"), map2dError.getMessage());

            final IllegalArgumentException map3dError = assertThrows(IllegalArgumentException.class,
                    () -> Arrays.fff.map(cube, ignored -> new Integer[] { 1 }));
            assertTrue(map3dError.getMessage().contains("java.lang.String[]"), map3dError.getMessage());

            final IllegalArgumentException zip2dError = assertThrows(IllegalArgumentException.class,
                    () -> Arrays.ff.zip(grid, grid, (left, right) -> new Integer[] { 1 }));
            assertTrue(zip2dError.getMessage().contains("java.lang.String[]"), zip2dError.getMessage());
        }

        @Test
        void emptyReferenceResultsReuseStorageByRuntimeArrayClass() {
            final class Cell {
            }

            final Cell[][] matrix = Arrays.ff.reshape(new Cell[0], 3);
            final Cell[][][] cube = Arrays.fff.reshape(new Cell[0], 2, 3);
            assertEquals(Cell[][].class, matrix.getClass());
            assertEquals(Cell[][][].class, cube.getClass());
            assertEquals(0, matrix.length);
            assertEquals(0, cube.length);

            assertSame(matrix, Arrays.mapToObj((int[][]) null, i -> new Cell(), Cell.class));
            assertSame(cube, Arrays.mapToObj(new double[0][][], i -> new Cell(), Cell.class));
            assertSame(matrix, Arrays.ff.map(matrix, value -> value));
            assertSame(cube, Arrays.fff.map((String[][][]) null, value -> new Cell(), Cell.class));
            assertSame(matrix, Arrays.ff.zip(matrix, matrix, (a, b) -> a));
            assertSame(cube, Arrays.fff.zip(cube, cube, cube, null, null, null, (a, b, c) -> c, Cell.class));

            final Cell[][][] sparse = Arrays.mapToObj(new int[][][] { null, {}, { null } }, i -> new Cell(), Cell.class);
            assertSame(matrix, sparse[0]);
            assertSame(matrix, sparse[1]);
            assertSame(Arrays.mapToObj((int[]) null, i -> new Cell(), Cell.class), sparse[2][0]);
        }

        @Test
        void sparseObjectMappingsAndZipsKeepTheRuntimeTypeOfArrayValuedElements() {
            final Integer[][][] source = { null, {}, { null, {}, { 7 } } };
            final String[] label = { "value" };
            final List<String[][][][]> results = List.of(fff.map(source, x -> label, String[].class), fff.zip(source, source, (x, y) -> label, String[].class),
                    fff.zip(source, source, 0, 0, (x, y) -> label, String[].class), fff.zip(source, source, source, (x, y, z) -> label, String[].class),
                    fff.zip(source, source, source, 0, 0, 0, (x, y, z) -> label, String[].class), fff.zip((String[][][][]) null, source, label, 0, (x, y) -> x),
                    fff.zip((String[][][][]) null, source, source, label, 0, 0, (x, y, z) -> x));

            final String[][][] emptyPlane = Arrays.ff.reshape(new String[0][], 1);
            final String[][] emptyRow = Arrays.f.map((Integer[]) null, x -> label, String[].class);
            for (final String[][][][] result : results) {
                assertEquals(String[][][][].class, result.getClass());
                assertSame(emptyPlane, result[0]);
                assertSame(emptyPlane, result[1]);
                assertSame(emptyRow, result[2][0]);
                assertSame(emptyRow, result[2][1]);
                assertSame(label, result[2][2][0]);
            }
        }

        @Test
        void sparseMappingsConversionsZipsAndReshapesReuseSharedZeroLengthArrays() {
            final class CustomCell {
            }

            // Reference empty-array cache reuses empty 1D rows and 2D planes across planes and separate calls.
            final int[][][] sparseCube = { null, { null, {}, { 1 } }, { {} } };
            final CustomCell[][][] mapped1 = Arrays.mapToObj(sparseCube, v -> new CustomCell(), CustomCell.class);
            final CustomCell[][][] mapped2 = Arrays.mapToObj(sparseCube, v -> new CustomCell(), CustomCell.class);
            assertSame(mapped1[0], mapped2[0]);
            assertSame(mapped1[1][0], mapped1[1][1]);
            assertSame(mapped1[1][0], mapped1[2][0]);
            assertSame(mapped1[1][0], mapped2[1][0]);

            final CustomCell[] empty1 = Arrays.f.map((String[]) null, s -> new CustomCell(), CustomCell.class);
            final CustomCell[] empty2 = Arrays.f.map(new String[0], s -> new CustomCell(), CustomCell.class);
            assertSame(empty1, empty2);

            // Primitive 1D/2D/3D empty results reuse shared empty constants.
            assertSame(CommonUtil.EMPTY_INT_ARRAY, Arrays.zip(new int[0], new int[] { 1 }, Integer::sum));
            assertSame(CommonUtil.EMPTY_INT_ARRAY, Arrays.zip((int[]) null, (int[]) null, 0, 0, Integer::sum));
            assertSame(Arrays.reshape((int[]) null, 3), Arrays.reshape(new int[0], 3));
            assertSame(Arrays.reshape((int[]) null, 2, 3), Arrays.reshape(new int[0], 2, 3));
            assertSame(Arrays.toInt((byte[][]) null), Arrays.toInt(new byte[0][]));
            assertSame(Arrays.toInt((byte[][][]) null), Arrays.toInt(new byte[0][][]));
            assertSame(Arrays.zip((int[][]) null, new int[][] { { 1 } }, Integer::sum), Arrays.reshape((int[]) null, 2));
            assertSame(Arrays.zip((int[][][]) null, new int[][][] { { { 1 } } }, Integer::sum), Arrays.reshape((int[]) null, 2, 2));

            // Default-value 2D/3D zips of two null inputs (maxLen == 0) and the other numeric families share the same constants.
            assertSame(Arrays.reshape((int[]) null, 2), Arrays.zip((int[][]) null, (int[][]) null, 0, 0, Integer::sum));
            assertSame(Arrays.reshape((int[]) null, 2, 2), Arrays.zip((int[][][]) null, (int[][][]) null, 0, 0, Integer::sum));
            assertSame(CommonUtil.EMPTY_LONG_ARRAY, Arrays.zip(new long[0], new long[] { 1L }, Long::sum));
            assertSame(Arrays.reshape((long[]) null, 2), Arrays.zip((long[][]) null, (long[][]) null, 0L, 0L, Long::sum));
            assertSame(Arrays.reshape((long[]) null, 2, 2), Arrays.zip((long[][][]) null, (long[][][]) null, 0L, 0L, Long::sum));
            assertSame(CommonUtil.EMPTY_FLOAT_ARRAY, Arrays.zip(new float[0], new float[] { 1f }, (x, y) -> x + y));
            assertSame(Arrays.reshape((float[]) null, 2), Arrays.zip((float[][]) null, (float[][]) null, 0f, 0f, (x, y) -> x + y));
            assertSame(Arrays.reshape((float[]) null, 2, 2), Arrays.zip((float[][][]) null, (float[][][]) null, 0f, 0f, (x, y) -> x + y));
            assertSame(CommonUtil.EMPTY_DOUBLE_ARRAY, Arrays.zip(new double[0], new double[] { 1d }, Double::sum));
            assertSame(Arrays.reshape((double[]) null, 2), Arrays.zip((double[][]) null, (double[][]) null, 0d, 0d, Double::sum));
            assertSame(Arrays.reshape((double[]) null, 2, 2), Arrays.zip((double[][][]) null, (double[][][]) null, 0d, 0d, Double::sum));
            assertSame(Arrays.reshape((long[]) null, 2), Arrays.mapToLong((int[][]) null, v -> v));
            assertSame(Arrays.reshape((double[]) null, 2, 2), Arrays.mapToDouble((int[][][]) null, v -> v));
            assertSame(Arrays.reshape((long[]) null, 2), Arrays.toLong(new int[0][]));
            assertSame(Arrays.reshape((double[]) null, 2, 2), Arrays.toDouble(new float[0][][]));

            // columnCount == Integer.MAX_VALUE: reshape now advances its source offset by the copied row length, so no
            // offset arithmetic approaches the int limit (the old offset += columnCount only overflowed after the last row).
            assertArrayEquals(new int[][] { { 1, 2, 3 } }, Arrays.reshape(new int[] { 1, 2, 3 }, Integer.MAX_VALUE));
            assertArrayEquals(new int[][][] { { { 1, 2, 3 } } }, Arrays.reshape(new int[] { 1, 2, 3 }, Integer.MAX_VALUE, Integer.MAX_VALUE));
            assertArrayEquals(new String[][] { { "a", "b" } }, Arrays.ff.reshape(new String[] { "a", "b" }, Integer.MAX_VALUE));
            assertArrayEquals(new String[][][] { { { "a", "b" } } }, Arrays.fff.reshape(new String[] { "a", "b" }, Integer.MAX_VALUE, Integer.MAX_VALUE));
        }

        @Test
        void flattenFailsFastWithArithmeticExceptionWhenAliasedCountExceedsMaxInt() {
            final int[] sharedIntRow = new int[1 << 16];
            final int[][] aliasedInt2D = new int[(1 << 15) + 2][];
            java.util.Arrays.fill(aliasedInt2D, sharedIntRow);
            assertThrows(ArithmeticException.class, () -> Arrays.flatten(aliasedInt2D));

            final int[][][] aliasedInt3D = { aliasedInt2D };
            assertThrows(ArithmeticException.class, () -> Arrays.flatten(aliasedInt3D));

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
        void flattenFailsFastForEveryPrimitiveTypeIn2DAnd3D() throws Exception {
            // Each primitive family counts its own rows. The 3D overloads also check
            // the combined length as they add each plane.
            final Class<?>[] componentTypes = { boolean.class, char.class, byte.class, short.class, int.class, long.class, float.class, double.class };

            for (final Class<?> componentType : componentTypes) {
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
        }

        private void assertFlattenOverflows(final Object array, final String description) throws Exception {
            final java.lang.reflect.Method flatten = Arrays.class.getMethod("flatten", array.getClass());
            final java.lang.reflect.InvocationTargetException e = assertThrows(java.lang.reflect.InvocationTargetException.class,
                    () -> flatten.invoke(null, array), description);
            assertInstanceOf(ArithmeticException.class, e.getCause(), description);
        }
    }

    private static Object[] arrayWithDimensions(final int dimensions) {
        return (Object[]) java.lang.reflect.Array.newInstance(Object.class, new int[dimensions]);
    }
}
