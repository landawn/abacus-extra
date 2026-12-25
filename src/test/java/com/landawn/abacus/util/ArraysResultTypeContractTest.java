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

import static com.landawn.abacus.util.ArrayTestSupport.arrayWithDimensions;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Runtime component types and array stores for explicit and inferred mapping and zip results. */
class ArraysResultTypeContractTest {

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
                () -> Arrays.mapToObj((int[]) null, ignored -> "", targetElementType), () -> Arrays.mapToObj((int[][]) null, ignored -> "", targetElementType),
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
                () -> Arrays.f.map((String[]) null, ignored -> "", targetElementType), () -> Arrays.ff.map((String[][]) null, ignored -> "", targetElementType),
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

    @ParameterizedTest(name = "reject primitive target {0}")
    @ValueSource(classes = { boolean.class, char.class, byte.class, short.class, int.class, long.class, float.class, double.class, void.class })
    @SuppressWarnings("unchecked")
    void explicitTargetOperationsRejectPrimitiveTargetTypesBeforeCallingCallbacks(final Class<?> rawTargetType) {
        final Class<Object> targetElementType = (Class<Object>) rawTargetType;
        final String[] a1 = { "a" };
        final String[][] a2 = { a1 };
        final String[][][] a3 = { a2 };
        final int[] calls = { 0 };
        final List<Executable> operations = List.of(//
                () -> Arrays.mapToObj(new boolean[] { true }, ignored -> {
                    calls[0]++;
                    return "";
                }, targetElementType), () -> Arrays.mapToObj(new boolean[][] { { true } }, ignored -> {
                    calls[0]++;
                    return "";
                }, targetElementType), () -> Arrays.mapToObj(new boolean[][][] { { { true } } }, ignored -> {
                    calls[0]++;
                    return "";
                }, targetElementType), () -> Arrays.mapToObj(new char[] { 'a' }, ignored -> {
                    calls[0]++;
                    return "";
                }, targetElementType), () -> Arrays.mapToObj(new char[][] { { 'a' } }, ignored -> {
                    calls[0]++;
                    return "";
                }, targetElementType), () -> Arrays.mapToObj(new char[][][] { { { 'a' } } }, ignored -> {
                    calls[0]++;
                    return "";
                }, targetElementType), () -> Arrays.mapToObj(new byte[] { 1 }, ignored -> {
                    calls[0]++;
                    return "";
                }, targetElementType), () -> Arrays.mapToObj(new byte[][] { { 1 } }, ignored -> {
                    calls[0]++;
                    return "";
                }, targetElementType), () -> Arrays.mapToObj(new byte[][][] { { { 1 } } }, ignored -> {
                    calls[0]++;
                    return "";
                }, targetElementType), () -> Arrays.mapToObj(new short[] { 1 }, ignored -> {
                    calls[0]++;
                    return "";
                }, targetElementType), () -> Arrays.mapToObj(new short[][] { { 1 } }, ignored -> {
                    calls[0]++;
                    return "";
                }, targetElementType), () -> Arrays.mapToObj(new short[][][] { { { 1 } } }, ignored -> {
                    calls[0]++;
                    return "";
                }, targetElementType), () -> Arrays.mapToObj(new int[] { 1 }, ignored -> {
                    calls[0]++;
                    return "";
                }, targetElementType), () -> Arrays.mapToObj(new int[][] { { 1 } }, ignored -> {
                    calls[0]++;
                    return "";
                }, targetElementType), () -> Arrays.mapToObj(new int[][][] { { { 1 } } }, ignored -> {
                    calls[0]++;
                    return "";
                }, targetElementType), () -> Arrays.mapToObj(new long[] { 1L }, ignored -> {
                    calls[0]++;
                    return "";
                }, targetElementType), () -> Arrays.mapToObj(new long[][] { { 1L } }, ignored -> {
                    calls[0]++;
                    return "";
                }, targetElementType), () -> Arrays.mapToObj(new long[][][] { { { 1L } } }, ignored -> {
                    calls[0]++;
                    return "";
                }, targetElementType), () -> Arrays.mapToObj(new float[] { 1f }, ignored -> {
                    calls[0]++;
                    return "";
                }, targetElementType), () -> Arrays.mapToObj(new float[][] { { 1f } }, ignored -> {
                    calls[0]++;
                    return "";
                }, targetElementType), () -> Arrays.mapToObj(new float[][][] { { { 1f } } }, ignored -> {
                    calls[0]++;
                    return "";
                }, targetElementType), () -> Arrays.mapToObj(new double[] { 1d }, ignored -> {
                    calls[0]++;
                    return "";
                }, targetElementType), () -> Arrays.mapToObj(new double[][] { { 1d } }, ignored -> {
                    calls[0]++;
                    return "";
                }, targetElementType), () -> Arrays.mapToObj(new double[][][] { { { 1d } } }, ignored -> {
                    calls[0]++;
                    return "";
                }, targetElementType), () -> Arrays.f.map(a1, ignored -> {
                    calls[0]++;
                    return "";
                }, targetElementType), () -> Arrays.ff.map(a2, ignored -> {
                    calls[0]++;
                    return "";
                }, targetElementType), () -> Arrays.ff.zip(a2, a2, (left, right) -> {
                    calls[0]++;
                    return "";
                }, targetElementType), () -> Arrays.ff.zip(a2, a2, "", "", (left, right) -> {
                    calls[0]++;
                    return "";
                }, targetElementType), () -> Arrays.ff.zip(a2, a2, a2, (first, second, third) -> {
                    calls[0]++;
                    return "";
                }, targetElementType), () -> Arrays.ff.zip(a2, a2, a2, "", "", "", (first, second, third) -> {
                    calls[0]++;
                    return "";
                }, targetElementType), () -> Arrays.fff.map(a3, ignored -> {
                    calls[0]++;
                    return "";
                }, targetElementType), () -> Arrays.fff.zip(a3, a3, (left, right) -> {
                    calls[0]++;
                    return "";
                }, targetElementType), () -> Arrays.fff.zip(a3, a3, "", "", (left, right) -> {
                    calls[0]++;
                    return "";
                }, targetElementType), () -> Arrays.fff.zip(a3, a3, a3, (first, second, third) -> {
                    calls[0]++;
                    return "";
                }, targetElementType), () -> Arrays.fff.zip(a3, a3, a3, "", "", "", (first, second, third) -> {
                    calls[0]++;
                    return "";
                }, targetElementType));

        assertEquals(35, operations.size());
        for (final Executable operation : operations) {
            final IllegalArgumentException error = assertThrows(IllegalArgumentException.class, operation);
            assertTrue(error.getMessage().contains("reference type"), error.getMessage());
        }
        assertEquals(0, calls[0]);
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
                () -> Arrays.ff.zip(grid, grid, (left, right) -> 1.5d, integerType), () -> Arrays.ff.zip(grid, null, 0, 0, (left, right) -> 1.5d, integerType),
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
                () -> Arrays.fff.zip(null, null, (left, right) -> null, type253), () -> Arrays.fff.zip(null, null, null, null, (left, right) -> null, type253),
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
    @SuppressWarnings("unchecked")
    void inferredGenericOperationsPreserveCallbackArrayStoreExceptions() {
        final Integer[][] a2 = { { 1 } };
        final Integer[][] b2 = { { 2 } };
        final Integer[][] c2 = { { 3 } };
        final Integer[][][] a3 = { a2 };
        final Integer[][][] b3 = { b2 };
        final Integer[][][] c3 = { c2 };
        final ArrayStoreException failure = new ArrayStoreException("from callback");

        assertSame(failure, assertThrows(ArrayStoreException.class, () -> Arrays.ff.map(a2, value -> {
            throw failure;
        })));
        assertSame(failure, assertThrows(ArrayStoreException.class, () -> Arrays.ff.zip(a2, b2, (left, right) -> {
            throw failure;
        })));
        assertSame(failure, assertThrows(ArrayStoreException.class, () -> Arrays.ff.zip(a2, b2, 0, 0, (left, right) -> {
            throw failure;
        })));
        assertSame(failure, assertThrows(ArrayStoreException.class, () -> Arrays.ff.zip(a2, b2, c2, (first, second, third) -> {
            throw failure;
        })));
        assertSame(failure, assertThrows(ArrayStoreException.class, () -> Arrays.ff.zip(a2, b2, c2, 0, 0, 0, (first, second, third) -> {
            throw failure;
        })));

        assertSame(failure, assertThrows(ArrayStoreException.class, () -> Arrays.fff.map(a3, value -> {
            throw failure;
        })));
        assertSame(failure, assertThrows(ArrayStoreException.class, () -> Arrays.fff.zip(a3, b3, (left, right) -> {
            throw failure;
        })));
        assertSame(failure, assertThrows(ArrayStoreException.class, () -> Arrays.fff.zip(a3, b3, 0, 0, (left, right) -> {
            throw failure;
        })));
        assertSame(failure, assertThrows(ArrayStoreException.class, () -> Arrays.fff.zip(a3, b3, c3, (first, second, third) -> {
            throw failure;
        })));
        assertSame(failure, assertThrows(ArrayStoreException.class, () -> Arrays.fff.zip(a3, b3, c3, 0, 0, 0, (first, second, third) -> {
            throw failure;
        })));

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
    void inferredOperationsFormatArrayTargetElementTypesWithReadableTypeNames() {
        final Object[][][] grid = new String[][][] { { { "a" } } };
        final Object[][][][] cube = new String[][][][] { (String[][][]) grid };

        final IllegalArgumentException map2dError = assertThrows(IllegalArgumentException.class, () -> Arrays.ff.map(grid, ignored -> new Integer[] { 1 }));
        assertTrue(map2dError.getMessage().contains("java.lang.String[]"), map2dError.getMessage());

        final IllegalArgumentException map3dError = assertThrows(IllegalArgumentException.class, () -> Arrays.fff.map(cube, ignored -> new Integer[] { 1 }));
        assertTrue(map3dError.getMessage().contains("java.lang.String[]"), map3dError.getMessage());

        final IllegalArgumentException zip2dError = assertThrows(IllegalArgumentException.class,
                () -> Arrays.ff.zip(grid, grid, (left, right) -> new Integer[] { 1 }));
        assertTrue(zip2dError.getMessage().contains("java.lang.String[]"), zip2dError.getMessage());
    }
}
