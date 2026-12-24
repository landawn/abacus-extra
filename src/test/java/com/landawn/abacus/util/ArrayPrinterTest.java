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

import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class ArrayPrinterTest {

    @ParameterizedTest(name = "{0} doubles")
    @MethodSource("rowLengths")
    void formatPrimitivePreservesSpecialDoublesAcrossTheBufferLimit(int length) {
        final double[] values = new double[length];
        java.util.Arrays.fill(values, -Double.MAX_VALUE);
        values[0] = -0d;
        values[1] = Double.NaN;
        values[2] = Double.POSITIVE_INFINITY;
        assertEquals(java.util.Arrays.toString(values), ArrayPrinter.formatPrimitive(values));
    }

    private static IntStream rowLengths() {
        final int bufferLimit = Objectory.BUFFER_SIZE / 26;
        return IntStream.of(8, bufferLimit, bufferLimit + 1);
    }

    @Test
    void widePrimitiveRowsKeepTheirFormattingAtEachDepth() {
        final boolean[] row = new boolean[32768];
        row[0] = true;
        final String text = java.util.Arrays.toString(row);
        assertEquals(text, ArrayPrinter.formatPrimitive(row));
        assertEquals("[" + text + "]", ArrayPrinter.format1D(new Object[] { row }));
        assertEquals("[" + text + ",\n null]", ArrayPrinter.format2D(new boolean[][] { row, null }));
        assertEquals("[[" + text + "],\n null]", ArrayPrinter.format3D(new boolean[][][] { { row }, null }));
    }

    @Test
    void format3DIndentsPopulatedRowsAfterAnEmptyOrNullFirstPlane() {
        final int[][] plane = { { 1 }, { 2, 3 } };
        assertEquals("[[],\n [[1],\n  [2, 3]]]", ArrayPrinter.format3D(new int[][][] { {}, plane }));
        assertEquals("[null,\n [[1],\n  [2, 3]]]", ArrayPrinter.format3D(new int[][][] { null, plane }));
    }
}
