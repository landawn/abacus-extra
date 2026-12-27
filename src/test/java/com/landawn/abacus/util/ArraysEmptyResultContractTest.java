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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.landawn.abacus.util.Arrays.fff;

/** Empty reference and primitive storage is shared across array operations. */
class ArraysEmptyResultContractTest {

    @Test
    void bootstrapComponentTypesDoNotRetainTheLibraryLoader() throws IOException, InterruptedException {
        // Isolate class unloading from the test runner's own class references and GC settings.
        ArrayTestSupport.assertRunsWithHeapLimit(CacheUnloading.class, 64);
    }

    private static final class CacheUnloading {
        public static void main(final String[] args) throws Exception {
            final WeakReference<ClassLoader> reference = populateCache();

            for (int attempt = 0; attempt < 50 && !reference.refersTo(null); attempt++) {
                System.gc();
                Thread.sleep(20);
            }

            assertTrue(reference.refersTo(null), "The bootstrap component's cache entry retained the library loader");
        }

        private static WeakReference<ClassLoader> populateCache() throws Exception {
            // Load only Arrays and its nested classes in the disposable loader. Keep abacus-common
            // and its logging infrastructure in the parent, as in a container with shared dependencies.
            final String arrays = Arrays.class.getName();
            final ClassLoader parent = new ClassLoader(Arrays.class.getClassLoader()) {
                @Override
                protected Class<?> loadClass(final String name, final boolean resolve) throws ClassNotFoundException {
                    if (name.equals(arrays) || name.startsWith(arrays + "$")) {
                        throw new ClassNotFoundException(name);
                    }
                    return super.loadClass(name, resolve);
                }
            };

            final URL location = Arrays.class.getProtectionDomain().getCodeSource().getLocation();
            try (URLClassLoader loader = new URLClassLoader(new URL[] { location }, parent)) {
                final Class<?> ff = Class.forName(Arrays.ff.class.getName(), true, loader);
                assertSame(loader, ff.getClassLoader());
                final Method reshape2D = ff.getMethod("reshape", Object[].class, int.class);
                final Object matrix = reshape2D.invoke(null, new Integer[0], 1);
                assertSame(Integer[][].class, matrix.getClass());
                assertSame(matrix, reshape2D.invoke(null, new Integer[0], 2));

                final Class<?> fff = Class.forName(Arrays.fff.class.getName(), true, loader);
                assertSame(loader, fff.getClassLoader());
                final Method reshape3D = fff.getMethod("reshape", Object[].class, int.class, int.class);
                final Object cube = reshape3D.invoke(null, new Integer[0], 1, 1);
                assertSame(Integer[][][].class, cube.getClass());
                assertSame(cube, reshape3D.invoke(null, new Integer[0], 2, 2));
                return new WeakReference<>(loader);
            }
        }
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
    }
}
