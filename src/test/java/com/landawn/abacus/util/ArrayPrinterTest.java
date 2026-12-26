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
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

class ArrayPrinterTest {

    @Nested
    class FormatPrimitiveTests {

        @ParameterizedTest
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5 })
        void shortRowsKeepEachValueInItsPosition(final int length) {
            final boolean[] flags = new boolean[length];
            final char[] chars = new char[length];
            final byte[] bytes = new byte[length];
            final short[] shorts = new short[length];
            final int[] ints = new int[length];
            final long[] longs = new long[length];
            final float[] floats = new float[length];
            final double[] doubles = new double[length];
            final Integer[] boxedInts = new Integer[length];
            final Long[] boxedLongs = new Long[length];
            final Double[] boxedDoubles = new Double[length];

            // Neighboring values differ, so printing one of them twice changes the text.
            for (int i = 0; i < length; i++) {
                flags[i] = (i & 1) == 0;
                chars[i] = (char) ('\u0101' - i);
                bytes[i] = (byte) (Byte.MIN_VALUE + i * 37);
                shorts[i] = (short) (Short.MIN_VALUE + i * 9_999);
                ints[i] = Integer.MIN_VALUE + i;
                longs[i] = Long.MIN_VALUE + i;
                floats[i] = i == 0 ? -0f : i + 0.5f;
                doubles[i] = i == 0 ? Double.NaN : -i - 0.25;
                boxedInts[i] = i == 1 ? null : ints[i];
                boxedLongs[i] = i == 1 ? null : longs[i];
                boxedDoubles[i] = i == 1 ? null : doubles[i];
            }

            assertEquals(java.util.Arrays.toString(flags), ArrayPrinter.formatPrimitive(flags));
            assertEquals(java.util.Arrays.toString(chars), ArrayPrinter.formatPrimitive(chars));
            assertEquals(java.util.Arrays.toString(bytes), ArrayPrinter.formatPrimitive(bytes));
            assertEquals(java.util.Arrays.toString(shorts), ArrayPrinter.formatPrimitive(shorts));
            assertEquals(java.util.Arrays.toString(ints), ArrayPrinter.formatPrimitive(ints));
            assertEquals(java.util.Arrays.toString(longs), ArrayPrinter.formatPrimitive(longs));
            assertEquals(java.util.Arrays.toString(floats), ArrayPrinter.formatPrimitive(floats));
            assertEquals(java.util.Arrays.toString(doubles), ArrayPrinter.formatPrimitive(doubles));
            assertEquals(java.util.Arrays.toString(boxedInts), ArrayPrinter.format1D(boxedInts));
            assertEquals(java.util.Arrays.toString(boxedLongs), ArrayPrinter.format1D(boxedLongs));
            assertEquals(java.util.Arrays.toString(boxedDoubles), ArrayPrinter.format1D(boxedDoubles));
        }

        @Test
        void singleElementBooleanRowFormatsBothFalseAndTrue() {
            assertEquals("[false]", ArrayPrinter.formatPrimitive(new boolean[] { false }));
            assertEquals("[true]", ArrayPrinter.formatPrimitive(new boolean[] { true }));
        }

        @ParameterizedTest
        @ValueSource(ints = { 5, 6, 7, 8, 9, 23, 24, 25, 31, 32, 33, 47, 48, 49, 128 })
        void shortAndLongerRowsPreserveTheirTextAtFormatSwitches(int length) {
            final boolean[] flags = new boolean[length];
            final char[] chars = new char[length];
            final byte[] bytes = new byte[length];
            final short[] shorts = new short[length];
            final int[] ints = new int[length];

            for (int i = 0; i < length; i++) {
                flags[i] = (i & 1) == 0;
                chars[i] = (char) (255 - i);
                bytes[i] = (byte) (Byte.MIN_VALUE + i * 7);
                shorts[i] = (short) (Short.MAX_VALUE - i * 1493);
                ints[i] = i % 2 == 0 ? Integer.MIN_VALUE + i : i;
            }

            assertEquals(java.util.Arrays.toString(flags), ArrayPrinter.formatPrimitive(flags));
            assertEquals(java.util.Arrays.toString(chars), ArrayPrinter.formatPrimitive(chars));
            chars[length - 1] = '\u0100';
            assertEquals(java.util.Arrays.toString(chars), ArrayPrinter.formatPrimitive(chars));
            assertEquals(java.util.Arrays.toString(bytes), ArrayPrinter.formatPrimitive(bytes));
            assertEquals(java.util.Arrays.toString(shorts), ArrayPrinter.formatPrimitive(shorts));
            assertEquals(java.util.Arrays.toString(ints), ArrayPrinter.formatPrimitive(ints));
            assertEquals(java.util.Arrays.toString(ints), ImmutableIntArray.of(ints).toString());
        }

        @ParameterizedTest(name = "{0} characters")
        @MethodSource("characterRowLengths")
        void characterRowsPreserveLatin1AndWideValuesAtEachBufferBoundary(final int length) {
            final char[] row = new char[length];
            java.util.Arrays.fill(row, '\u00ff');
            assertEquals(java.util.Arrays.toString(row), ArrayPrinter.formatPrimitive(row));

            for (final int index : new int[] { 0, length / 2, length - 1 }) {
                row[index] = '\u0100';
                assertEquals(java.util.Arrays.toString(row), ArrayPrinter.formatPrimitive(row));
                row[index] = '\u00ff';
            }

            java.util.Arrays.fill(row, '\u4e2d');
            assertEquals(java.util.Arrays.toString(row), ArrayPrinter.formatPrimitive(row));
        }

        private static IntStream characterRowLengths() {
            final int limit = Objectory.BUFFER_SIZE / 3;
            return IntStream.of(48, 49, 63, 64, 65, limit - 1, limit, limit + 1);
        }
    }

    @Nested
    class LargePrimitiveAndNumericEncoderTests {

        @Test
        void longRowsPreserveValuesJustAboveTheIntRange() {
            // The encoder switches to int arithmetic once a value fits. Cover both signs from below
            // 2^31 to above 2^32, on rows long enough to use the encoder.
            final int length = Objectory.BUFFER_SIZE / 22 + 1;
            final long[] row = new long[length];
            final Long[] boxed = new Long[length];

            for (int i = 0; i < length; i++) {
                final long magnitude = Integer.MAX_VALUE - 1L + i * 3_000_017L;
                row[i] = (i & 1) == 0 ? magnitude : -magnitude;
                boxed[i] = row[i];
            }

            assertTrue(Math.abs(row[length - 1]) > 1L << 32);
            assertEquals(java.util.Arrays.toString(row), ArrayPrinter.formatPrimitive(row));
            assertEquals(java.util.Arrays.toString(boxed), ArrayPrinter.format1D(boxed));
        }

        @Test
        void primitiveRowsPreserveExtremaAtTheWorstCaseBufferBoundary() {
            for (final int width : new int[] { 6, 7, 8, 13, 22 }) {
                for (final int length : new int[] { Objectory.BUFFER_SIZE / width, Objectory.BUFFER_SIZE / width + 1 }) {
                    final boolean[] flags = new boolean[length];
                    final byte[] bytes = new byte[length];
                    final short[] shorts = new short[length];
                    final int[] ints = new int[length];
                    final long[] longs = new long[length];
                    java.util.Arrays.fill(bytes, Byte.MIN_VALUE);
                    java.util.Arrays.fill(shorts, Short.MIN_VALUE);
                    java.util.Arrays.fill(ints, Integer.MIN_VALUE);
                    java.util.Arrays.fill(longs, Long.MIN_VALUE);

                    assertEquals(java.util.Arrays.toString(flags), ArrayPrinter.formatPrimitive(flags));
                    assertEquals(java.util.Arrays.toString(bytes), ArrayPrinter.formatPrimitive(bytes));
                    assertEquals(java.util.Arrays.toString(shorts), ArrayPrinter.formatPrimitive(shorts));
                    assertEquals(java.util.Arrays.toString(ints), ArrayPrinter.formatPrimitive(ints));
                    assertEquals(java.util.Arrays.toString(longs), ArrayPrinter.formatPrimitive(longs));
                }
            }
        }

        @Test
        void decimalEncodersCoverEveryByteAndShort() {
            final byte[] bytes = new byte[1 << Byte.SIZE];
            final short[] shorts = new short[1 << Short.SIZE];

            for (int i = 0; i < bytes.length; i++) {
                bytes[i] = (byte) i;
            }
            for (int i = 0; i < shorts.length; i++) {
                shorts[i] = (short) i;
            }

            assertEquals(java.util.Arrays.toString(bytes), ArrayPrinter.formatPrimitive(bytes));
            assertEquals(java.util.Arrays.toString(shorts), ArrayPrinter.formatPrimitive(shorts));
        }

        @Test
        void decimalEncodersHandlePowersOfTenExtremaAndBoxedNulls() {
            // Cross both the element-count cutoff and the actual pooled byte capacity.
            final int limit = Objectory.BUFFER_SIZE;
            for (final int length : new int[] { limit / 22, limit / 22 + 1, limit / 13, limit / 13 + 1, limit }) {
                final long[] longs = new long[length];
                final int[] ints = new int[length];
                int index = 0;

                for (long power = 1;; power *= 10) {
                    for (int step = -1; step <= 1; step++) {
                        final long value = power + step;
                        longs[index] = value;
                        longs[index + 1] = -value;
                        ints[index] = (int) value;
                        ints[index + 1] = (int) -value;
                        index += 2;
                    }

                    if (power > Long.MAX_VALUE / 10) {
                        break;
                    }
                }

                longs[index] = Long.MIN_VALUE;
                longs[index + 1] = Long.MAX_VALUE;
                ints[index] = Integer.MIN_VALUE;
                ints[index + 1] = Integer.MAX_VALUE;

                assertEquals(java.util.Arrays.toString(longs), ArrayPrinter.formatPrimitive(longs));
                assertEquals(java.util.Arrays.toString(ints), ArrayPrinter.formatPrimitive(ints));

                final Long[] boxedLongs = java.util.Arrays.stream(longs).boxed().toArray(Long[]::new);
                final Integer[] boxedInts = java.util.Arrays.stream(ints).boxed().toArray(Integer[]::new);
                for (final int i : new int[] { 0, length / 2, length - 1 }) {
                    boxedLongs[i] = null;
                    boxedInts[i] = null;
                }

                assertEquals(java.util.Arrays.toString(boxedLongs), ArrayPrinter.format1D(boxedLongs));
                assertEquals(java.util.Arrays.toString(boxedInts), ArrayPrinter.format1D(boxedInts));
            }
        }

        @ParameterizedTest(name = "{0} doubles")
        @MethodSource("doubleRowLengths")
        void formatPrimitivePreservesSpecialDoublesAcrossTheBufferLimit(int length) {
            final double[] values = new double[length];
            java.util.Arrays.fill(values, -1.2345678901234567E-100); // 24 characters
            assertEquals(java.util.Arrays.toString(values), ArrayPrinter.formatPrimitive(values));
            assertEquals(java.util.Arrays.toString(values), ArrayPrinter.format1D(java.util.Arrays.stream(values).boxed().toArray(Double[]::new)));

            values[0] = -0d;
            values[1] = Double.NaN;
            values[2] = Double.POSITIVE_INFINITY;
            assertEquals(java.util.Arrays.toString(values), ArrayPrinter.formatPrimitive(values));

            final Double[] boxed = java.util.Arrays.stream(values).boxed().toArray(Double[]::new);
            boxed[3] = null;
            assertEquals(java.util.Arrays.toString(boxed), ArrayPrinter.format1D(boxed));
        }

        private static IntStream doubleRowLengths() {
            final int bufferLimit = Objectory.BUFFER_SIZE / 26;
            return IntStream.of(8, bufferLimit - 1, bufferLimit, bufferLimit + 1, Objectory.BUFFER_SIZE / 24);
        }

        @ParameterizedTest(name = "{0} floats")
        @MethodSource("floatRowLengths")
        void floatRowsPreserveWideAndSpecialValuesAcrossTheBufferLimit(final int length) {
            final float[] row = new float[length];
            java.util.Arrays.fill(row, -1.00000075E-36f); // 15 characters
            assertEquals(java.util.Arrays.toString(row), ArrayPrinter.formatPrimitive(row));

            row[0] = Float.NaN;
            row[1] = -0f;
            row[2] = Float.NEGATIVE_INFINITY;
            row[length - 1] = Float.MIN_VALUE;
            assertEquals(java.util.Arrays.toString(row), ArrayPrinter.formatPrimitive(row));
        }

        private static IntStream floatRowLengths() {
            final int limit = Objectory.BUFFER_SIZE / 17;
            return IntStream.of(limit - 1, limit, limit + 1, Objectory.BUFFER_SIZE / 16);
        }

        @Test
        void floatingRowsPreserveEveryValueWhenWidthChangesBetweenBatches() {
            final int maxShortRow = Objectory.BUFFER_SIZE / 5;

            for (final int length : new int[] { maxShortRow - 1, maxShortRow, maxShortRow + 1, maxShortRow * 2 }) {
                final double[] doubles = new double[length];
                final float[] floats = new float[length];
                final Double[] boxed = new Double[length];

                for (int i = 0; i < length; i++) {
                    doubles[i] = i < length / 2 ? 0d : -Math.PI * i;
                    floats[i] = i % 3 == 0 ? -Float.MAX_VALUE : -0f;
                    boxed[i] = i % 7 == 0 ? null : doubles[i];
                }

                assertEquals(java.util.Arrays.toString(doubles), ArrayPrinter.formatPrimitive(doubles));
                assertEquals(java.util.Arrays.toString(floats), ArrayPrinter.formatPrimitive(floats));
                assertEquals(java.util.Arrays.toString(boxed), ArrayPrinter.format1D(boxed));
            }
        }
    }

    @Nested
    class FormatObjectAndMultidimensionalTests {

        @Test
        void stringRowsPreserveNullsEmptyTextAndWideCharacters() {
            final String[] row = { null, "", "a", "\u0101", "b", "x".repeat(Objectory.BUFFER_SIZE) };
            for (int size = 1; size <= row.length; size++) {
                final String[] prefix = java.util.Arrays.copyOf(row, size);
                assertEquals(java.util.Arrays.toString(prefix), ArrayPrinter.format1D(prefix));
            }

            assertEquals("[null,\n [],\n " + java.util.Arrays.toString(row) + "]", ArrayPrinter.format2D(new String[][] { null, {}, row }));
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

        @ParameterizedTest
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#primitiveTypes")
        void typedRowsPreserveRaggedLayoutAcrossTheBufferLimit(final Class<?> type) {
            final int length = Objectory.BUFFER_SIZE / 3 + 1;
            final Object row = java.lang.reflect.Array.newInstance(type, length);
            final Object empty = java.lang.reflect.Array.newInstance(type, 0);
            for (int i = 0; i < length; i++) {
                java.lang.reflect.Array.set(row, i, ArrayTestSupport.primitiveValue(type, i - length / 2));
            }

            final Object[] matrix = (Object[]) ArrayTestSupport.nestedArray(type, 2, null, empty, row);
            final Object[][] cube = (Object[][]) ArrayTestSupport.nestedArray(type, 3, null, ArrayTestSupport.nestedArray(type, 2), matrix);
            final String rowText = java.util.Arrays.deepToString(new Object[] { row });
            final String text = rowText.substring(1, rowText.length() - 1);
            assertEquals("[null,\n [],\n " + text + "]", ArrayPrinter.format2D(matrix));
            assertEquals("[null,\n [],\n [null,\n  [],\n  " + text + "]]", ArrayPrinter.format3D(cube));
        }

        @Test
        void format3DIndentsPopulatedRowsAfterAnEmptyOrNullFirstPlane() {
            final int[][] plane = { { 1 }, { 2, 3 } };
            assertEquals("[[],\n [[1],\n  [2, 3]]]", ArrayPrinter.format3D(new int[][][] { {}, plane }));
            assertEquals("[null,\n [[1],\n  [2, 3]]]", ArrayPrinter.format3D(new int[][][] { null, plane }));
        }

        @Test
        void format3DStringsHandlesNullPlanesEmptyPlanesNullRowsEmptyRowsAndNullElements() {
            final String[][][] cube = { null, {}, { null, {}, { null, "", "a", "bc" }, { "d" } } };
            assertEquals("[null,\n [],\n [null,\n  [],\n  [null, , a, bc],\n  [d]]]", ArrayPrinter.format3D(cube));
            assertEquals("null", ArrayPrinter.format3D(null));
            assertEquals("[]", ArrayPrinter.format3D(new String[0][][]));
        }

        @Test
        void formatLargeByteRowsAndNestedLongFloatingRowsPreserveAllDigitWidths() {
            final byte[] largeBytes = new byte[Objectory.BUFFER_SIZE];
            for (int i = 0; i < largeBytes.length; i++) {
                largeBytes[i] = (byte) ((i % 256) - 128);
            }
            assertEquals(java.util.Arrays.toString(largeBytes), ArrayPrinter.formatPrimitive(largeBytes));

            final float[] longFloats = new float[20];
            final double[] longDoubles = new double[20];
            for (int i = 0; i < 20; i++) {
                longFloats[i] = i * 0.5f;
                longDoubles[i] = i * 0.25;
            }
            assertEquals("[" + java.util.Arrays.toString(longFloats) + ", " + java.util.Arrays.toString(longDoubles) + "]",
                    ArrayPrinter.format1D(new Object[] { longFloats, longDoubles }));

            assertEquals("[[]]", ArrayPrinter.format3D(new Object[][][] { {} }));
            assertEquals("[null]", ArrayPrinter.format3D(new Object[][][] { null }));
        }
    }

    @Nested
    class ConcurrencyAndMemoryTests {

        @Test
        void rowsStayWellFormedWhenValuesChangeWidthDuringFormatting() throws InterruptedException {
            // Allow a mixture of old and new values. The delimiters and each individual value must still be intact.
            final int length = 200;
            final int large = Objectory.BUFFER_SIZE / 6 + 1;
            final boolean[] booleans = new boolean[length];
            final char[] chars = new char[length];
            final byte[] bytes = new byte[length];
            final short[] shorts = new short[length];
            final int[] ints = new int[length];
            // Even one-digit values fill the pooled buffer at this length. The printer then sizes the
            // buffer from the measured text, so a few wider values are enough to outgrow it.
            final int many = Objectory.BUFFER_SIZE / 3;
            final boolean[] manyBooleans = new boolean[many];
            final byte[] manyBytes = new byte[many];
            final short[] manyShorts = new short[many];
            final int[] wideInts = new int[large];
            final long[] longs = new long[large];
            final Integer[] boxedInts = new Integer[large];
            final Long[] boxedLongs = new Long[large];
            final ImmutableIntArray view = ImmutableIntArray.unsafeWrap(ints);
            final CountDownLatch started = new CountDownLatch(1);
            final Thread writer = Thread.ofPlatform().daemon().start(() -> {
                boolean wide = false;
                while (!Thread.currentThread().isInterrupted()) {
                    java.util.Arrays.fill(booleans, wide);
                    java.util.Arrays.fill(chars, wide ? '\u0101' : 'a');
                    java.util.Arrays.fill(bytes, wide ? Byte.MIN_VALUE : (byte) 0);
                    java.util.Arrays.fill(shorts, wide ? Short.MIN_VALUE : (short) 0);
                    java.util.Arrays.fill(ints, wide ? Integer.MIN_VALUE : 0);
                    java.util.Arrays.fill(manyBooleans, wide);
                    java.util.Arrays.fill(manyBytes, wide ? Byte.MIN_VALUE : (byte) 0);
                    java.util.Arrays.fill(manyShorts, wide ? Short.MIN_VALUE : (short) 0);
                    java.util.Arrays.fill(wideInts, wide ? Integer.MIN_VALUE : 0);
                    java.util.Arrays.fill(longs, wide ? Long.MIN_VALUE : 0L);
                    java.util.Arrays.fill(boxedInts, wide ? Integer.MIN_VALUE : null);
                    java.util.Arrays.fill(boxedLongs, wide ? Long.MIN_VALUE : null);
                    started.countDown();
                    wide = !wide;
                }
            });

            try {
                assertTrue(started.await(10, TimeUnit.SECONDS), "Writer did not initialize the rows");
                for (int i = 0; i < 32; i++) {
                    assertRow(ArrayPrinter.formatPrimitive(booleans), length, "true", "false");
                    assertRow(ArrayPrinter.formatPrimitive(chars), length, "a", "\u0101");
                    assertRow(ArrayPrinter.formatPrimitive(bytes), length, "0", "-128");
                    assertRow(ArrayPrinter.formatPrimitive(shorts), length, "0", "-32768");
                    assertRow(view.toString(), length, "0", "-2147483648");
                    assertRow(ArrayPrinter.formatPrimitive(manyBooleans), many, "true", "false");
                    assertRow(ArrayPrinter.formatPrimitive(manyBytes), many, "0", "-128");
                    assertRow(ArrayPrinter.formatPrimitive(manyShorts), many, "0", "-32768");
                    assertRow(ArrayPrinter.formatPrimitive(wideInts), large, "0", "-2147483648");
                    assertRow(ArrayPrinter.formatPrimitive(longs), large, "0", "-9223372036854775808");
                    assertRow(ArrayPrinter.format1D(boxedInts), large, "null", "-2147483648");
                    assertRow(ArrayPrinter.format1D(boxedLongs), large, "null", "-9223372036854775808");
                }
            } finally {
                writer.interrupt();
                writer.join();
            }
        }

        private static void assertRow(final String text, final int length, final String first, final String second) {
            assertTrue(text.startsWith("[") && text.endsWith("]"));
            final String[] values = text.substring(1, text.length() - 1).split(", ", -1);
            assertEquals(length, values.length);
            for (final String value : values) {
                assertTrue(first.equals(value) || second.equals(value), value);
            }
        }

        @Test
        void floatingRowsStayCompactAfterUnicodeBuilderReuse() throws IOException, InterruptedException {
            // Use a fresh pool so both measurements borrow the same builder, independent of test order.
            ArrayTestSupport.assertRunsWithHeapLimit(UnicodeBuilderReuse.class, 64);
        }

        @Test
        void largeFloatingRowsFitInABoundedHeap() throws IOException, InterruptedException {
            ArrayTestSupport.assertRunsWithHeapLimit(LargeFloatingRows.class, 64);
        }

        @Test
        void largeMatricesAndCubesFitInABoundedHeap() throws IOException, InterruptedException {
            ArrayTestSupport.assertRunsWithHeapLimit(LargeTypedRows.class, 64);
        }
    }

    private static final class LargeTypedRows {
        public static void main(final String[] args) {
            // The input, result and one correctly sized builder fit. A doubled builder does not.
            checkWideIntegers();
            assertEquals(16_000_004, ArrayPrinter.format3D(new float[1][1][3_200_000]).length());
        }

        private static void checkWideIntegers() {
            final int[][] matrix = new int[1][1_500_000];
            java.util.Arrays.fill(matrix[0], Integer.MIN_VALUE);
            assertEquals(19_500_002, ArrayPrinter.format2D(matrix).length());
        }
    }

    private static final class UnicodeBuilderReuse {
        public static void main(final String[] args) {
            final double[] doubles = new double[Objectory.BUFFER_SIZE / 24];
            java.util.Arrays.fill(doubles, -Double.MAX_VALUE);
            final String expected = java.util.Arrays.toString(doubles);
            assertEquals(expected, ArrayPrinter.formatPrimitive(doubles));

            final long clean = minimumAllocatedBytes(doubles);
            final StringBuilder buffer = Objectory.createStringBuilder();
            buffer.append('\u20ac');
            Objectory.recycle(buffer); // Clearing the length can leave the backing storage in UTF-16.

            final long reused = minimumAllocatedBytes(doubles);
            assertEquals(expected, ArrayPrinter.formatPrimitive(doubles));
            if (clean > 0 && reused > 0) {
                // Allow VM overhead while catching a second, full-size UTF-16 allocation.
                assertTrue(reused < clean + clean / 2, () -> "Bytes per formatted row grew from " + clean + " to " + reused);
            }

            final float[] floats = new float[Objectory.BUFFER_SIZE / 17 + 1];
            java.util.Arrays.fill(floats, -1.00000075E-36f);
            assertEquals(java.util.Arrays.toString(floats), ArrayPrinter.formatPrimitive(floats));

            final Double[] boxed = java.util.Arrays.stream(doubles).boxed().toArray(Double[]::new);
            boxed[1] = null;
            assertEquals(java.util.Arrays.toString(boxed), ArrayPrinter.format1D(boxed));
        }

        private static long minimumAllocatedBytes(final double[] row) {
            if (!(ManagementFactory.getThreadMXBean() instanceof com.sun.management.ThreadMXBean bean) || !bean.isThreadAllocatedMemorySupported()
                    || !bean.isThreadAllocatedMemoryEnabled()) {
                return -1;
            }

            // Discard one-off class initialization costs without imposing a timing requirement.
            long minimum = Long.MAX_VALUE;
            for (int i = 0; i < 8; i++) {
                final long before = bean.getCurrentThreadAllocatedBytes();
                final String text = ArrayPrinter.formatPrimitive(row);
                minimum = Math.min(minimum, bean.getCurrentThreadAllocatedBytes() - before);
                assertTrue(text.length() > Objectory.BUFFER_SIZE);
            }
            return minimum;
        }
    }

    private static final class LargeFloatingRows {
        public static void main(final String[] args) {
            // Each result fits with its input and a compact builder. Reserving 12 or 18 characters
            // per value can exhaust the heap when StringBuilder copies the result to a String.
            assertEquals(10_000_000, ArrayPrinter.formatPrimitive(new double[2_000_000]).length());
            assertEquals(16_000_000, ArrayPrinter.formatPrimitive(new float[3_200_000]).length());
            assertEquals(15_000_000, ArrayPrinter.format1D(new Double[2_500_000]).length());

            // A wide value at each of 32 evenly spaced sample points makes this mostly-zero row
            // look five times larger than it is. Shifting by one makes the sample miss every wide value.
            final double[] periodic = new double[1_736_001];
            for (int i = 0; i < periodic.length; i += 56_000) {
                periodic[i] = -1.2345678901234567E-100;
            }
            assertEquals(periodic.length * 5 + 32 * 21, ArrayPrinter.formatPrimitive(periodic).length());
            System.arraycopy(periodic, 0, periodic, 1, periodic.length - 1);
            periodic[0] = 0d;
            assertEquals(periodic.length * 5 + 31 * 21, ArrayPrinter.formatPrimitive(periodic).length());
        }
    }
}
