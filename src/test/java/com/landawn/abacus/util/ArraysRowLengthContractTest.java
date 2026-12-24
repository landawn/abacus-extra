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

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.landawn.abacus.util.Arrays.ff;

/** Minimum and maximum row lengths for the same grid or plane. */
class ArraysRowLengthContractTest {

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
    void missingObjectRowsAffectOnlyTheMinimum() {
        Object[][] arr = { { 1, 2, 3 }, { 4, 5 }, null, { 6 } };
        assertEquals(0, ff.minRowLength(arr));
        assertEquals(3, ff.maxRowLength(arr));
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
