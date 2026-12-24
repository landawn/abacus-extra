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
import static com.landawn.abacus.util.ArrayTestSupport.primitiveArray;
import static com.landawn.abacus.util.ArrayTestSupport.primitiveValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.AbstractCollection;
import java.util.Iterator;
import java.util.stream.Stream;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import com.landawn.abacus.util.Arrays.ff;
import com.landawn.abacus.util.Arrays.fff;

class ArraysPrintlnTest {

    @Nested
    class PrintlnTests {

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
        void primitiveRowsPreserveSpecialValuesAcrossTheBufferLimit() {
            final char[] characters = { '\u03A9', '\n', ' ', '\u0000', ',' };
            assertEquals(java.util.Arrays.toString(characters), Arrays.println(characters));

            for (int length : new int[] { 8, Objectory.BUFFER_SIZE / 26, Objectory.BUFFER_SIZE / 26 + 1 }) {
                final double[] values = new double[length];
                java.util.Arrays.fill(values, -Double.MAX_VALUE);
                values[0] = -0d;
                values[1] = Double.NaN;
                values[2] = Double.POSITIVE_INFINITY;
                assertEquals(java.util.Arrays.toString(values), ArrayPrinter.formatPrimitive(values));
            }
        }

        @ParameterizedTest(name = "{0}: null, empty, and ragged printing")
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#printableTypes")
        void println_nullEmptyAndRaggedArrays_preservesStructureAndIndentation(Class<?> elementType) throws Throwable {
            for (int dimensions = 1; dimensions <= 3; dimensions++) {
                java.lang.reflect.Method method = arrayMethod("println", elementType, dimensions, 1);
                assertEquals("null", invokeArrayMethod(method, (Object) null));
                assertEquals("[]", invokeArrayMethod(method, java.lang.reflect.Array.newInstance(elementType, new int[dimensions])));
            }
            Object row = primitiveArray(elementType, 1);
            Object grid = nestedArray(elementType, 2, null, primitiveArray(elementType), row, primitiveArray(elementType));
            String value = String.valueOf(primitiveValue(elementType, 1));
            assertEquals("[null,\n [],\n [" + value + "],\n []]", invokeArrayMethod(arrayMethod("println", elementType, 2, 1), grid));
            Object cube = nestedArray(elementType, 3, null, nestedArray(elementType, 2), grid, nestedArray(elementType, 2, row, row));
            assertEquals("[null,\n [],\n [null,\n  [],\n  [" + value + "],\n  []],\n [[" + value + "],\n  [" + value + "]]]",
                    invokeArrayMethod(arrayMethod("println", elementType, 3, 1), cube));
        }

        @Test
        void doublePrintln_3D_withNulls() {
            double[][][] arr = { { { 1.1, 2.2, 3.3 }, { 4.4, 5.5 } }, { { 6.6, 7.7 }, null, {} }, null };
            String s = Arrays.println(arr);
            assertNotNull(s);
            assertTrue(s.contains("1.1"));
            assertTrue(s.contains("4.4"));
            assertTrue(s.contains("null"));
            assertTrue(s.contains("[]"));
        }

        @Test
        void floatPrintln_specialValues() {
            // Verify NaN and Infinity render via println
            float[] a = { Float.NaN, Float.POSITIVE_INFINITY, 1.5f };
            String s = Arrays.println(a);
            assertNotNull(s);
            assertTrue(s.contains("NaN"));
            assertTrue(s.contains("Infinity"));

            String s2 = Arrays.println(new float[][] { { 1.5f, 2.5f }, null, { 3.5f } });
            assertTrue(s2.contains("1.5"));
            assertTrue(s2.contains("null"));

            String s3 = Arrays.println(new float[][][] { { { 1.5f, 2.5f } }, { { 3.5f } } });
            assertTrue(s3.contains("[[1.5, 2.5]]"));
        }

        @Test
        void longPrintln() {
            String s1 = Arrays.println(new long[] { 1L, 2L, 3L });
            assertNotNull(s1);
            assertTrue(s1.contains("1") && s1.contains("2") && s1.contains("3"));
            String s2 = Arrays.println((long[]) null);
            assertEquals("null", s2);
            String s3 = Arrays.println(new long[0]);
            assertEquals("[]", s3);
        }

        @Test
        void printlnUsesTheSelectedOverloadForIndentation() {
            final Object[][][] cube = { { { "a" }, { "b" } }, null, { { "c" } } };
            assertEquals("[[[a], [b]], null, [[c]]]", Arrays.println((Object[]) cube));
            assertEquals("[[[a], [b]],\n null,\n [[c]]]", Arrays.println((Object[][]) cube));
            assertEquals("[[[a],\n  [b]],\n null,\n [[c]]]", Arrays.println(cube));

            // A primitive cube is also an Object[][] whose elements are primitive arrays.
            final int[][][] numbers = { { { 1 }, { 2 } }, { {}, null } };
            assertEquals("[[[1], [2]], [[], null]]", Arrays.println((Object[]) numbers));
            assertEquals("[[[1], [2]],\n [[], null]]", Arrays.println((Object[][]) numbers));
            assertEquals("[[[1],\n  [2]],\n [[],\n  null]]", Arrays.println(numbers));
        }

        @Test
        void oneAndTwoDimensionalViewsExpandSharedRowsAndMarkOnlyActiveCycles() {
            final Object[] nested = new Object[2];
            final Object[] row = { new int[] { 1, 2 }, nested, null };
            final Object[][] rows = { row, null, {}, row };
            row[2] = row;
            nested[0] = rows;
            nested[1] = row;

            final String rendered = "[[1, 2], [[...], [...]], [...]]";
            assertEquals("[" + rendered + ", null, [], " + rendered + "]", Arrays.println((Object[]) rows));
            assertEquals("[" + rendered + ",\n null,\n [],\n " + rendered + "]", Arrays.println(rows));
        }

        @Test
        void nestedObjectPrintingResetsTraversalBetweenUnevenSiblingsAndRows() {
            final Object[] shared = { "leaf", null };
            final Object[] branch = { new Object[] { shared }, "tail" };
            shared[1] = branch;

            // The same arrays are encountered from different roots. Only the active path is cyclic.
            final Object[][] rows = { { branch, new Object[0], shared }, { shared, branch } };
            final String fromBranch = "[[[leaf, [...]]], tail]";
            final String fromShared = "[leaf, [[[...]], tail]]";
            assertEquals("[[" + fromBranch + ", [], " + fromShared + "],\n [" + fromShared + ", " + fromBranch + "]]", Arrays.println(rows));
        }

        @Test
        void nestedObjectPrintingTracksCyclesAcrossChangesInDepthAndPlane() {
            // Use the same cycle from multiple entry points, before and after the traversal stack grows.
            final Object[] shallow = { null, "end" };
            final Object[] child = { shallow };
            shallow[0] = child;
            final Object[] deep = { null, new int[] { 1, 2 } };
            Object[] leaf = deep;

            for (int i = 0; i < 8; i++) {
                leaf[0] = new Object[1];
                leaf = (Object[]) leaf[0];
            }

            leaf[0] = deep;
            final Object[][] first = { { shallow, deep } };
            final Object[][] last = { null, { child, deep, shallow } };
            final Object[][][] planes = { first, null, {}, last, first };
            final String fromShallow = "[[[...]], end]";
            final String fromChild = "[[[...], end]]";
            final String fromDeep = "[".repeat(9) + "[...]" + "]".repeat(8) + ", [1, 2]]";
            final String firstPlane = "[[" + fromShallow + ", " + fromDeep + "]]";
            final String lastPlane = "[null,\n  [" + fromChild + ", " + fromDeep + ", " + fromShallow + "]]";
            assertEquals("[" + firstPlane + ",\n null,\n [],\n " + lastPlane + ",\n " + firstPlane + "]", Arrays.println(planes));
        }

        @Test
        void nestedObjectPrintingHandlesCyclicArrayElementsAndRepeatedReferences() {
            final Object[] cyclic = new Object[1];
            cyclic[0] = cyclic;
            final String rendered = "[[...]]";

            // The 1D printer used to throw StackOverflowError here instead of rendering the cycle.
            assertEquals("[" + rendered + ", " + rendered + "]", Arrays.println(new Object[] { cyclic, cyclic }));
            final Object[] selfContaining = { "x", null };
            selfContaining[1] = selfContaining;
            assertEquals("[x, [...]]", Arrays.println(selfContaining));
            assertEquals("[[" + rendered + ", " + rendered + "]]", Arrays.println(new Object[][] { { cyclic, cyclic } }));
            assertEquals("[[[" + rendered + ", " + rendered + "]]]", Arrays.println(new Object[][][] { { { cyclic, cyclic } } }));
        }

        @Test
        void nestedObjectPrintingHandlesDeepCyclesAndResumesAtSiblings() {
            final int depth = 20_000;
            final Object[] root = { null, "tail" };
            Object[] leaf = root;

            for (int i = 1; i < depth; i++) {
                final Object[] child = new Object[1];
                leaf[0] = child;
                leaf = child;
            }

            leaf[0] = root;
            final String expected = "[".repeat(depth) + "[...]" + "]".repeat(depth - 1) + ", tail]";
            final PrintStream original = System.out;
            final ByteArrayOutputStream output = new ByteArrayOutputStream();

            try (PrintStream redirect = new PrintStream(output, true, StandardCharsets.UTF_8)) {
                System.setOut(redirect);
                assertEquals(expected, Arrays.println(root));
                assertEquals("[[" + expected + "]]", Arrays.println(new Object[][] { { root } }));
                assertEquals("[[[" + expected + "]]]", Arrays.println(new Object[][][] { { { root } } }));
            } finally {
                System.setOut(original);
            }

            final String newline = System.lineSeparator();
            assertEquals(expected + newline + "[[" + expected + "]]" + newline + "[[[" + expected + "]]]" + newline, output.toString(StandardCharsets.UTF_8));
        }

        @Test
        void nestedObjectPrintingResumesFirstAndLaterChildrenAcrossStackGrowth() {
            Object[] inner = { "leaf" };
            for (int i = 0; i < 12; i++) {
                inner = new Object[] { inner };
            }

            // Encounter the first nonzero child index only after growing the stack.
            // The inner chain then grows it again while the earlier parents are suspended.
            Object[] branch = { "before", inner, "after" };
            for (int i = 0; i < 7; i++) {
                branch = new Object[] { branch, "tail" };
            }

            final String nested = "[".repeat(13) + "leaf" + "]".repeat(13);
            final String expected = "[".repeat(7) + "[before, " + nested + ", after]" + ", tail]".repeat(7);
            assertEquals(expected, Arrays.println(branch));

            // Reuse the same stack depths for both first and later children.
            final Object[] siblings = { inner, branch, new Object[] { "a", inner, "b" }, new Object[] { inner, "c" }, branch };
            assertEquals("[" + nested + ", " + expected + ", [a, " + nested + ", b], [" + nested + ", c], " + expected + "]", Arrays.println(siblings));
        }

        @Test
        void nestedObjectPrintingTracksOnlyAncestorsOfTheCurrentElement() {
            final Object[] child = { new int[] { 1, 2 }, null };
            final Object[] shared = { child, child };
            child[1] = shared;
            final String expected = "[[[1, 2], [...]], [[1, 2], [...]]]";

            assertEquals(expected, Arrays.println(shared));
            assertEquals("[" + expected + ", " + expected + "]", Arrays.println(new Object[] { shared, shared }));
            assertEquals("[[" + expected + "]]", Arrays.println(new Object[][] { { shared } }));
        }

        @Test
        void nestedObjectPrintingDetectsAncestorCyclesImmediately() {
            // Cycle detection tracks active ancestors from the outermost array, matching 1D behavior.
            final Object[] row = { 1, null };
            row[1] = row;
            assertEquals("[[1, [...]]]", Arrays.println(new Object[][] { row }));
            assertEquals("[[[1, [...]]]]", Arrays.println(new Object[][][] { { row } }));

            final Object[][] matrix = { { 1, null } };
            matrix[0][1] = matrix;
            assertEquals("[[1, [...]]]", Arrays.println(matrix));

            final Object[][][] cube = { { { 1, null } } };
            cube[0][0][1] = cube;
            assertEquals("[[[1, [...]]]]", Arrays.println(cube));

            // Covariant self-referential outer arrays: selfRow[0] == selfRow and selfPlane[0] == selfPlane.
            final Object[][] selfRow = new Object[1][];
            selfRow[0] = selfRow;
            assertEquals("[[...]]", Arrays.println(selfRow));

            final Object[][][] selfPlane = new Object[1][][];
            selfPlane[0] = selfPlane;
            assertEquals("[[...]]", Arrays.println(selfPlane));

            final Object[][][] cubeAsRow = new Object[1][1][];
            cubeAsRow[0][0] = cubeAsRow;
            assertEquals("[[[...]]]", Arrays.println(cubeAsRow));

            // 3D row == plane (plane != outer) and nested == plane (plane != outer, plane != row).
            final Object[][] selfRowPlane = new Object[1][];
            selfRowPlane[0] = selfRowPlane;
            assertEquals("[[[...]]]", Arrays.println(new Object[][][] { selfRowPlane }));

            final Object[][] planeCycle = { { 1, null } };
            planeCycle[0][1] = planeCycle;
            assertEquals("[[[1, [...]]]]", Arrays.println(new Object[][][] { planeCycle }));

            // Deeply nested arrays can point back to the enclosing cube, plane or row.
            final Object[] deep2Outer = { null };
            final Object[][] mat2Outer = { { deep2Outer } };
            deep2Outer[0] = mat2Outer;
            assertEquals("[[[[...]]]]", Arrays.println(mat2Outer));

            final Object[] deep2Row = { null };
            final Object[] row2 = { deep2Row };
            deep2Row[0] = row2;
            assertEquals("[[[[...]]]]", Arrays.println(new Object[][] { row2 }));

            final Object[] deep3 = { null, null, null };
            final Object[] row3 = { deep3 };
            final Object[][] plane3 = { row3 };
            final Object[][][] cube3 = { plane3 };
            deep3[0] = cube3;
            deep3[1] = plane3;
            deep3[2] = row3;
            assertEquals("[[[[[...], [...], [...]]]]]", Arrays.println(cube3));

            // Deeper nested cycle inside appendObjects (depth > 0) referring back to both inner and enclosing ancestors.
            final Object[] leaf = { null, null };
            final Object[] mid = { leaf };
            final Object[][] matDeep = { { mid } };
            leaf[0] = mid;
            leaf[1] = matDeep;
            assertEquals("[[[[[...], [...]]]]]", Arrays.println(matDeep));

            // Shared (non-cyclic) sibling rows and planes still expand on every branch.
            final Object[] sharedRow = { "x", new int[0], new int[] { 7, 8 } };
            assertEquals("[[x, [], [7, 8]],\n [x, [], [7, 8]]]", Arrays.println(new Object[][] { sharedRow, sharedRow }));
            final Object[][] sharedPlane = { sharedRow };
            assertEquals("[[[x, [], [7, 8]]],\n [[x, [], [7, 8]]]]", Arrays.println(new Object[][][] { sharedPlane, sharedPlane }));
        }

        @Test
        void characterPrintingKeepsLineBreaksInValuesSeparateFromTheConsoleTerminator() {
            final char[] row = { '\n', '\u03A9', '\r' };
            final String expectedRow = "[\n, \u03A9, \r]";
            final String expectedGrid = "[" + expectedRow + ",\n null,\n []]";
            final String expectedCube = "[[" + expectedRow + ",\n  []],\n null]";
            final PrintStream original = System.out;
            final ByteArrayOutputStream output = new ByteArrayOutputStream();

            try (PrintStream redirect = new PrintStream(output, true, StandardCharsets.UTF_8)) {
                System.setOut(redirect);
                assertEquals(expectedRow, Arrays.println(row));
                assertEquals(expectedGrid, Arrays.println(new char[][] { row, null, {} }));
                assertEquals(expectedCube, Arrays.println(new char[][][] { { row, {} }, null }));
            } finally {
                System.setOut(original);
            }

            final String newline = System.lineSeparator();
            assertEquals(expectedRow + newline + expectedGrid + newline + expectedCube + newline, output.toString(StandardCharsets.UTF_8));
        }

        @Test
        void boxedPrimitivesAndOtherNumbersRetainTheirTextAtEveryDepth() {
            final Object[] values = { Byte.MIN_VALUE, Short.MIN_VALUE, Integer.MIN_VALUE, Long.MIN_VALUE, true, false, '\u03A9', -0.0f, 0.0d, Float.NaN,
                    Float.MIN_VALUE, Double.MAX_VALUE, Float.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, new java.math.BigDecimal("1.2300"), null };
            final String expected = java.util.Arrays.toString(values);

            assertEquals(expected, Arrays.println(values));
            assertEquals("[" + expected + "]", Arrays.println(new Object[][] { values }));
            assertEquals("[[" + expected + "]]", Arrays.println(new Object[][][] { { values } }));
            assertEquals("[" + expected + ", " + expected + "]", Arrays.println(new Object[] { values, values }));
        }

        @Test
        void customCharSequenceUsesItsOwnToStringAtEveryDepth() {
            // StringBuilder.append(CharSequence) would expose the characters instead.
            final CharSequence value = new CharSequence() {
                @Override
                public int length() {
                    return 3;
                }

                @Override
                public char charAt(final int index) {
                    return "raw".charAt(index);
                }

                @Override
                public CharSequence subSequence(final int start, final int end) {
                    return "raw".subSequence(start, end);
                }

                @Override
                public String toString() {
                    return "formatted";
                }
            };

            assertEquals("[formatted]", Arrays.println(new Object[] { value }));
            assertEquals("[[formatted]]", Arrays.println(new Object[][] { { value } }));
            assertEquals("[[[formatted]]]", Arrays.println(new Object[][][] { { { value } } }));
            assertEquals("[[formatted], formatted]", Arrays.println(new Object[] { new Object[] { value }, value }));
        }

        @Test
        void nestedObjectPrintingPreservesNonArrayToStringRepresentations() {
            final Object value = new AbstractCollection<>() {
                @Override
                public Iterator<Object> iterator() {
                    throw new AssertionError("Printing a non-array element must use its toString method");
                }

                @Override
                public int size() {
                    return 1;
                }

                @Override
                public String toString() {
                    return "custom value";
                }
            };

            assertEquals("[custom value]", Arrays.println(new Object[] { value }));
            assertEquals("[[custom value]]", Arrays.println(new Object[][] { { value } }));
            assertEquals("[[[custom value]]]", Arrays.println(new Object[][][] { { { value } } }));

            // An array nested inside a collection is not expanded: the collection's own toString() shows its identity.
            final java.util.List<int[]> listOfArray = java.util.List.of(new int[] { 1, 2 });
            assertEquals("[" + listOfArray + "]", Arrays.println(new Object[] { listOfArray }));
            assertEquals("[[" + listOfArray + "]]", Arrays.println(new Object[][] { { listOfArray } }));
            assertEquals("[[[" + listOfArray + "]]]", Arrays.println(new Object[][][] { { { listOfArray } } }));
            assertTrue(Arrays.println(new Object[] { listOfArray }).startsWith("[[[I@"));
        }

        @Test
        void nestedClassesDoNotDeclarePrintlnHelpers() {
            assertThrows(NoSuchMethodException.class, () -> ff.class.getDeclaredMethod("println", Object[][].class));
            assertThrows(NoSuchMethodException.class, () -> fff.class.getDeclaredMethod("println", Object[][][].class));
        }

        @Test
        void objectPrintingExpandsArrayPayloadsWithTheSameElementFormattingAtEveryDepth() {
            final Object value = new Object[] { new Object[] { "leaf", new boolean[] { true } }, new String[0] };
            final String rendered = "[[leaf, [true]], []]";

            assertEquals("[" + rendered + "]", Arrays.println(new Object[] { value }));
            assertEquals("[[" + rendered + "]]", Arrays.println(new Object[][] { { value } }));
            assertEquals("[[[" + rendered + "]]]", Arrays.println(new Object[][][] { { { value } } }));
        }

        @Test
        void objectPrintingPropagatesElementConversionFailures() {
            final IllegalStateException failure = new IllegalStateException("element conversion failed");
            final Object value = new Object() {
                @Override
                public String toString() {
                    throw failure;
                }
            };

            assertSame(failure, assertThrows(IllegalStateException.class, () -> Arrays.println(new Object[] { value })));
            assertSame(failure, assertThrows(IllegalStateException.class, () -> Arrays.println(new Object[][] { { value } })));
            assertSame(failure, assertThrows(IllegalStateException.class, () -> Arrays.println(new Object[][][] { { { value } } })));
        }

        @Test
        void printAndReturn_primitiveCubesWithValues() {
            String charCube = Arrays.println(new char[][][] { { { 'a', 'b' } }, { { 'c' } } });
            String byteCube = Arrays.println(new byte[][][] { { { 1, 2 } }, { { 3 } } });
            String shortCube = Arrays.println(new short[][][] { { { 4, 5 } }, { { 6 } } });
            String longCube = Arrays.println(new long[][][] { { { 7L, 8L } }, { { 9L } } });
            String floatCube = Arrays.println(new float[][][] { { { 1.5f, 2.5f } }, { { 3.5f } } });

            assertTrue(charCube.contains("[[a, b]]"));
            assertTrue(byteCube.contains("[[1, 2]]"));
            assertTrue(shortCube.contains("[[4, 5]]"));
            assertTrue(longCube.contains("[[7, 8]]"));
            assertTrue(floatCube.contains("[[1.5, 2.5]]"));
        }

        @Test
        void println() {
            // Test with normal array
            String[][][] data = { { { "a", "b" } }, { { "c", "d" }, { "e" } } };
            String output = Arrays.println(data);
            assertEquals("[[[a, b]],\n [[c, d],\n  [e]]]", output);

            // Test with null array
            String nullOutput = Arrays.println((Object[][][]) null);
            assertEquals("null", nullOutput);

            // Test with empty array
            String[][][] emptyArray = new String[0][][];
            String emptyOutput = Arrays.println(emptyArray);
            assertEquals("[]", emptyOutput);

            // Test with null sub-arrays
            Integer[][][] mixedArray = { { { 1, 2 } }, null, { { 3, 4 } } };
            String mixedOutput = Arrays.println(mixedArray);
            assertEquals("[[[1, 2]],\n null,\n [[3, 4]]]", mixedOutput);

            // Test with empty sub-arrays
            Integer[][][] emptySubArrays = { { { 1 } }, { {} }, { { 2 } } };
            String emptySubOutput = Arrays.println(emptySubArrays);
            assertEquals("[[[1]],\n [[]],\n [[2]]]", emptySubOutput);
        }

        @Test
        void println_1D_booleanArray_normal() {
            boolean[] arr = { true, false, true, false };
            String result = Arrays.println(arr);
            assertEquals("[true, false, true, false]", result);
        }

        @Test
        void println_1D_booleanArray_null() {
            boolean[] arr = null;
            String result = Arrays.println(arr);
            assertEquals("null", result);
        }

        @Test
        void println_1D_byteArray() {
            byte[] arr = { 1, 2, 3 };
            String result = Arrays.println(arr);
            assertEquals("[1, 2, 3]", result);
        }

        @Test
        void println_1D_byteArray_normal() {
            byte[] arr = { 1, 2, 3, 4 };
            String result = Arrays.println(arr);
            assertEquals("[1, 2, 3, 4]", result);
        }

        @Test
        void println_1D_charArray() {
            char[] arr = { 'a', 'b', 'c' };
            String result = Arrays.println(arr);
            assertEquals("[a, b, c]", result);
        }

        @Test
        void println_1D_charArray_normal() {
            char[] arr = { 'a', 'b', 'c', 'd' };
            String result = Arrays.println(arr);
            assertEquals("[a, b, c, d]", result);
        }

        @Test
        void println_1D_doubleArray() {
            double[] arr = { 1.0, 2.0, 3.0 };
            String result = Arrays.println(arr);
            assertEquals("[1.0, 2.0, 3.0]", result);
        }

        @Test
        void println_1D_doubleArray_normal() {
            double[] arr = { 1.5, 2.5, 3.5 };
            String result = Arrays.println(arr);
            assertEquals("[1.5, 2.5, 3.5]", result);
        }

        @Test
        void println_1D_floatArray() {
            float[] arr = { 1.0f, 2.0f, 3.0f };
            String result = Arrays.println(arr);
            assertEquals("[1.0, 2.0, 3.0]", result);
        }

        @Test
        void println_1D_floatArray_normal() {
            float[] arr = { 1.1f, 2.2f, 3.3f };
            String result = Arrays.println(arr);
            assertEquals("[1.1, 2.2, 3.3]", result);
        }

        @Test
        void println_1D_intArray() {
            int[] arr = { 1, 2, 3 };
            String result = Arrays.println(arr);
            assertEquals("[1, 2, 3]", result);
        }

        @Test
        void println_1D_intArray_normal() {
            int[] arr = { 1, 2, 3, 4, 5 };
            String result = Arrays.println(arr);
            assertEquals("[1, 2, 3, 4, 5]", result);
        }

        @Test
        void println_1D_longArray() {
            long[] arr = { 1L, 2L, 3L };
            String result = Arrays.println(arr);
            assertEquals("[1, 2, 3]", result);
        }

        @Test
        void println_1D_longArray_normal() {
            long[] arr = { 100L, 200L, 300L };
            String result = Arrays.println(arr);
            assertEquals("[100, 200, 300]", result);
        }

        @Test
        void println_1D_objectArray() {
            Object[] arr = { "Hello", "World", 123 };
            String result = Arrays.println(arr);
            assertEquals("[Hello, World, 123]", result);
        }

        @Test
        void println_1D_objectArray_empty() {
            Object[] arr = {};
            String result = Arrays.println(arr);
            assertEquals("[]", result);
        }

        @Test
        void println_1D_objectArray_normal() {
            Object[] arr = { "Hello", "World", 123, 45.6 };
            String result = Arrays.println(arr);
            assertEquals("[Hello, World, 123, 45.6]", result);
        }

        @Test
        void println_1D_objectArray_null() {
            Object[] arr = null;
            String result = Arrays.println(arr);
            assertEquals("null", result);
        }

        @Test
        void println_1D_shortArray() {
            short[] arr = { 1, 2, 3 };
            String result = Arrays.println(arr);
            assertEquals("[1, 2, 3]", result);
        }

        @Test
        void println_1D_shortArray_normal() {
            short[] arr = { 10, 20, 30 };
            String result = Arrays.println(arr);
            assertEquals("[10, 20, 30]", result);
        }

        @Test
        void println_1D_withEmptyArray() {
            String result = Arrays.println(new Object[0]);
            assertEquals("[]", result);
        }

        @Test
        void println_1D_withNullArray() {
            String result = Arrays.println((Object[]) null);
            assertEquals("null", result);
        }

        @Test
        void println_1D_withValidArray() {
            Object[] arr = { "Hello", 123, "World" };
            String result = Arrays.println(arr);
            assertEquals("[Hello, 123, World]", result);
        }

        @Test
        void println_2D_booleanArray_normal() {
            boolean[][] arr = { { true, false }, { false, true } };
            String result = Arrays.println(arr);
            assertEquals("[[true, false],\n [false, true]]", result);
        }

        @Test
        void println_2D_byteArray_normal() {
            byte[][] arr = { { 1, 2 }, { 3, 4 } };
            String result = Arrays.println(arr);
            assertEquals("[[1, 2],\n [3, 4]]", result);
        }

        @Test
        void println_2D_charArray_normal() {
            char[][] arr = { { 'a', 'b' }, { 'c', 'd' } };
            String result = Arrays.println(arr);
            assertEquals("[[a, b],\n [c, d]]", result);
        }

        @Test
        void println_2D_doubleArray() {
            double[][] arr = { { 1.0, 2.0 }, { 3.0, 4.0 } };
            String result = Arrays.println(arr);
            assertEquals("[[1.0, 2.0],\n [3.0, 4.0]]", result);
        }

        @Test
        void println_2D_doubleArray_normal() {
            double[][] arr = { { 1.5, 2.5 }, { 3.5, 4.5 } };
            String result = Arrays.println(arr);
            assertEquals("[[1.5, 2.5],\n [3.5, 4.5]]", result);
        }

        @Test
        void println_2D_floatArray() {
            float[][] arr = { { 1.0f, 2.0f }, { 3.0f, 4.0f } };
            String result = Arrays.println(arr);
            assertEquals("[[1.0, 2.0],\n [3.0, 4.0]]", result);
        }

        @Test
        void println_2D_floatArray_normal() {
            float[][] arr = { { 1.1f, 2.2f }, { 3.3f, 4.4f } };
            String result = Arrays.println(arr);
            assertEquals("[[1.1, 2.2],\n [3.3, 4.4]]", result);
        }

        @Test
        void println_2D_intArray() {
            int[][] arr = { { 1, 2 }, { 3, 4 } };
            String result = Arrays.println(arr);
            assertEquals("[[1, 2],\n [3, 4]]", result);
        }

        @Test
        void println_2D_intArray_normal() {
            int[][] arr = { { 1, 2 }, { 3, 4 }, { 5, 6 } };
            String result = Arrays.println(arr);
            assertEquals("[[1, 2],\n [3, 4],\n [5, 6]]", result);
        }

        @Test
        void println_2D_longArray() {
            long[][] arr = { { 1L, 2L }, { 3L, 4L } };
            String result = Arrays.println(arr);
            assertEquals("[[1, 2],\n [3, 4]]", result);
        }

        @Test
        void println_2D_longArray_normal() {
            long[][] arr = { { 100L, 200L }, { 300L, 400L } };
            String result = Arrays.println(arr);
            assertEquals("[[100, 200],\n [300, 400]]", result);
        }

        @Test
        void println_2D_objectArray() {
            Object[][] arr = { { "A", "B" }, { "C", "D" } };
            String result = Arrays.println(arr);
            assertEquals("[[A, B],\n [C, D]]", result);
        }

        @Test
        void println_2D_objectArray_normal() {
            Object[][] arr = { { "A", "B" }, { "C", "D" }, { "E", "F" } };
            String result = Arrays.println(arr);
            assertEquals("[[A, B],\n [C, D],\n [E, F]]", result);
        }

        @Test
        void println_2D_objectArray_null() {
            Object[][] arr = null;
            String result = Arrays.println(arr);
            assertEquals("null", result);
        }

        @Test
        void println_2D_objectArray_withNullSubArray() {
            Object[][] arr = { { "A", "B" }, null, { "C" } };
            String result = Arrays.println(arr);
            assertEquals("[[A, B],\n null,\n [C]]", result);
        }

        @Test
        void println_2D_shortArray() {
            short[][] arr = { { 1, 2 }, { 3, 4 } };
            String result = Arrays.println(arr);
            assertEquals("[[1, 2],\n [3, 4]]", result);
        }

        @Test
        void println_2D_shortArray_normal() {
            short[][] arr = { { 10, 20 }, { 30, 40 } };
            String result = Arrays.println(arr);
            assertEquals("[[10, 20],\n [30, 40]]", result);
        }

        @Test
        void println_2D_withEmptyArray() {
            String result = Arrays.println(new Object[0][]);
            assertEquals("[]", result);
        }

        @Test
        void println_2D_withNullArray() {
            String result = Arrays.println((Object[][]) null);
            assertEquals("null", result);
        }

        @Test
        void println_3D_booleanArray() {
            boolean[][][] arr = { { { true, false } } };
            String result = Arrays.println(arr);
            assertEquals("[[[true, false]]]", result);
        }

        @Test
        void println_3D_booleanArray_normal() {
            boolean[][][] arr = { { { true, false }, { true } }, { { false } } };
            String result = Arrays.println(arr);
            assertEquals("[[[true, false],\n  [true]],\n [[false]]]", result);
        }

        @Test
        void println_3D_byteArray_normal() {
            byte[][][] arr = { { { 1, 2 } } };
            String result = Arrays.println(arr);
            assertEquals("[[[1, 2]]]", result);
        }

        @Test
        void println_3D_charArray_normal() {
            char[][][] arr = { { { 'a', 'b' } } };
            String result = Arrays.println(arr);
            assertEquals("[[[a, b]]]", result);
        }

        @Test
        void println_3D_doubleArray() {
            double[][][] arr = { { { 1.0, 2.0 } } };
            String result = Arrays.println(arr);
            assertEquals("[[[1.0, 2.0]]]", result);
        }

        @Test
        void println_3D_doubleArray_normal() {
            double[][][] arr = { { { 1.5, 2.5 } } };
            String result = Arrays.println(arr);
            assertEquals("[[[1.5, 2.5]]]", result);
        }

        @Test
        void println_3D_floatArray() {
            float[][][] arr = { { { 1.0f, 2.0f } } };
            String result = Arrays.println(arr);
            assertEquals("[[[1.0, 2.0]]]", result);
        }

        @Test
        void println_3D_floatArray_normal() {
            float[][][] arr = { { { 1.1f, 2.2f } } };
            String result = Arrays.println(arr);
            assertEquals("[[[1.1, 2.2]]]", result);
        }

        @Test
        void println_3D_intArray() {
            int[][][] arr = { { { 1, 2 } } };
            String result = Arrays.println(arr);
            assertEquals("[[[1, 2]]]", result);
        }

        @Test
        void println_3D_intArray_normal() {
            int[][][] arr = { { { 1, 2 }, { 3 } }, { { 4 } } };
            String result = Arrays.println(arr);
            assertEquals("[[[1, 2],\n  [3]],\n [[4]]]", result);
        }

        @Test
        void println_3D_longArray() {
            long[][][] arr = { { { 1L, 2L } } };
            String result = Arrays.println(arr);
            assertEquals("[[[1, 2]]]", result);
        }

        @Test
        void println_3D_longArray_normal() {
            long[][][] arr = { { { 100L, 200L } } };
            String result = Arrays.println(arr);
            assertEquals("[[[100, 200]]]", result);
        }

        @Test
        void println_3D_objectArray() {
            Object[][][] arr = { { { "A" } } };
            String result = Arrays.println(arr);
            assertEquals("[[[A]]]", result);
        }

        @Test
        void println_3D_objectArray_empty() {
            Object[][][] arr = {};
            String result = Arrays.println(arr);
            assertEquals("[]", result);
        }

        @Test
        void println_3D_objectArray_normal() {
            Object[][][] arr = { { { "A", "B" }, { "C" } }, { { "D" } } };
            String result = Arrays.println(arr);
            assertEquals("[[[A, B],\n  [C]],\n [[D]]]", result);
        }

        @Test
        void println_3D_shortArray() {
            short[][][] arr = { { { 1, 2 } } };
            String result = Arrays.println(arr);
            assertEquals("[[[1, 2]]]", result);
        }

        @Test
        void println_3D_shortArray_normal() {
            short[][][] arr = { { { 10, 20 } } };
            String result = Arrays.println(arr);
            assertEquals("[[[10, 20]]]", result);
        }

        @Test
        void println_3D_withEmptyArray() {
            String result = Arrays.println(new Object[0][][]);
            assertEquals("[]", result);
        }

        @Test
        void println_3D_withNullArray() {
            String result = Arrays.println((Object[][][]) null);
            assertEquals("null", result);
        }

        @Test
        void println_boolean_1D_empty() {
            String result = Arrays.println(new boolean[0]);
            assertEquals("[]", result);
        }

        @Test
        void println_boolean_1D_null() {
            String result = Arrays.println((boolean[]) null);
            assertEquals("null", result);
        }

        @Test
        void println_boolean_3D_consistent() {
            final boolean[][][] a = { { { true, false } }, null };
            final String s = Arrays.println(a);
            assertTrue(s.contains("true"));
            assertTrue(s.contains("false"));
            assertTrue(s.contains("null"));
        }

        @Test
        void println_booleanArray() {
            boolean[] arr = { true, false, true };
            String result = Arrays.println(arr);

            assertEquals("[true, false, true]", result);
        }

        @Test
        void println_booleanArray2DNull() {
            String result = Arrays.println((boolean[][]) null);
            assertEquals("null", result);
        }

        @Test
        void println_booleanArray3D() {
            boolean[][][] arr = { { { true } } };
            String result = Arrays.println(arr);

            assertEquals("[[[true]]]", result);
        }

        @Test
        void println_booleanArray3DNull() {
            String result = Arrays.println((boolean[][][]) null);
            assertEquals("null", result);
        }

        @Test
        void println_booleanArrayEmpty() {
            boolean[] arr = {};
            String result = Arrays.println(arr);
            assertEquals("[]", result);
        }

        @Test
        void println_byte_2D_consistent() {
            final byte[][] a = { { 1, 2 }, null, {} };
            final String s = Arrays.println(a);
            assertTrue(s.contains("[1, 2]"));
            assertTrue(s.contains("null"));
            assertTrue(s.contains("[]"));
        }

        @Test
        void println_char_2D_consistent() {
            final char[][] a = { { 'a', 'b' }, null, {} };
            final String s = Arrays.println(a);
            assertTrue(s.contains("[a, b]"));
            assertTrue(s.contains("null"));
            assertTrue(s.contains("[]"));
        }

        @Test
        void println_double_2D_consistent() {
            final double[][] a = { { 1.5, 2.5 }, null, {} };
            final String s = Arrays.println(a);
            assertTrue(s.contains("1.5"));
            assertTrue(s.contains("null"));
            assertTrue(s.contains("[]"));
        }

        @Test
        void println_double_naN_appears() {
            final String s = Arrays.println(new double[] { Double.NaN, 1.5 });
            assertTrue(s.contains("NaN"), "Expected NaN in output: " + s);
        }

        @Test
        void println_float_2D_consistent() {
            final float[][] a = { { 1.5f, 2.5f }, null, {} };
            final String s = Arrays.println(a);
            assertTrue(s.contains("1.5"));
            assertTrue(s.contains("null"));
            assertTrue(s.contains("[]"));
        }

        @Test
        void println_float_naN_appears() {
            final String s = Arrays.println(new float[] { Float.NaN, 2.5f });
            assertTrue(s.contains("NaN"), "Expected NaN in output: " + s);
        }

        @Test
        void println_int_2D_empty_returnsBrackets() {
            assertEquals("[]", Arrays.println(new int[0][]));
        }

        @Test
        void println_int_2D_null_returnsNullLiteral() {
            assertEquals("null", Arrays.println((int[][]) null));
        }

        @Test
        void println_int_2D_nullSubArray_writesNullToken() {
            final int[][] a = { { 1, 2 }, null, {} };
            final String s = Arrays.println(a);
            assertTrue(s.contains("[1, 2]"), "Should contain row [1, 2]: " + s);
            assertTrue(s.contains("null"), "Should contain 'null' token for null sub-array: " + s);
            assertTrue(s.contains("[]"), "Should contain '[]' token for empty sub-array: " + s);
        }

        @Test
        void println_int_3D_mixedNullsAndEmpties() {
            final int[][][] a = { { { 1 }, null, {} }, null, {} };
            final String s = Arrays.println(a);
            // 3D method handles outer null/empty at index level explicitly
            assertTrue(s.contains("null"));
            assertTrue(s.contains("[]"));
            assertTrue(s.contains("[1]"));
        }

        @Test
        void println_int_3D_null_returnsNullLiteral() {
            assertEquals("null", Arrays.println((int[][][]) null));
        }

        @Test
        void println_int_empty_returnsBracketsString() {
            assertEquals("[]", Arrays.println(new int[0]));
        }

        @Test
        void println_int_null_returnsNullLiteral() {
            assertEquals("null", Arrays.println((int[]) null));
        }

        @Test
        void println_long_2D_consistent() {
            final long[][] a = { { 1L, 2L }, null, {} };
            final String s = Arrays.println(a);
            assertTrue(s.contains("[1, 2]"));
            assertTrue(s.contains("null"));
            assertTrue(s.contains("[]"));
        }

        @Test
        void println_object_1D_empty() {
            assertEquals("[]", Arrays.println(new Object[0]));
        }

        @Test
        void println_object_1D_multilineToString() {
            // An element whose toString contains a newline — does println cope?
            final Object multilineElem = new Object() {
                @Override
                public String toString() {
                    return "line1\nline2";
                }
            };
            final String s = Arrays.println(new Object[] { multilineElem, "x" });
            assertTrue(s.contains("line1"));
            assertTrue(s.contains("line2"));
            assertTrue(s.contains("x"));
        }

        @Test
        void println_object_1D_null() {
            assertEquals("null", Arrays.println((Object[]) null));
        }

        @Test
        void println_object_2D_empty() {
            assertEquals("[]", Arrays.println(new Object[0][]));
        }

        @Test
        void println_object_2D_null() {
            assertEquals("null", Arrays.println((Object[][]) null));
        }

        @Test
        void println_object_3D_null() {
            assertEquals("null", Arrays.println((Object[][][]) null));
        }

        @Test
        void println_object2DArray() {
            // Test with normal two-dimensional array
            Object[][] arr = { { "A", "B" }, { "C", "D" } };
            String result = Arrays.println(arr);
            assertEquals("[[A, B],\n [C, D]]", result);

            // Test with null two-dimensional array
            Object[][] nullArr = null;
            String nullResult = Arrays.println(nullArr);
            assertEquals("null", nullResult);
        }

        @Test
        void println_object3DArray() {
            // Test with normal three-dimensional array
            Object[][][] arr = { { { "A", "B" } }, { { "C", "D" } } };
            String result = Arrays.println(arr);
            assertEquals("[[[A, B]],\n [[C, D]]]", result);

            // Test with null three-dimensional array
            Object[][][] nullArr = null;
            String nullResult = Arrays.println(nullArr);
            assertEquals("null", nullResult);
        }

        @Test
        void println_objectArray() {
            // Test with normal array
            Object[] arr = { "Hello", "World", 123 };
            String result = Arrays.println(arr);
            assertTrue(result.contains("Hello"));
            assertTrue(result.contains("World"));
            assertTrue(result.contains("123"));

            // Test with empty array
            Object[] emptyArr = {};
            String emptyResult = Arrays.println(emptyArr);
            assertEquals("[]", emptyResult.trim());

            // Test with null array
            Object[] nullArr = null;
            String nullResult = Arrays.println(nullArr);
            assertEquals("null", nullResult.trim());

            // Test with array containing nulls
            Object[] nullsArr = { "test", null, 42 };
            String nullsResult = Arrays.println(nullsArr);
            assertTrue(nullsResult.contains("test"));
            assertTrue(nullsResult.contains("null"));
            assertTrue(nullsResult.contains("42"));
        }

        @Test
        void println_objectArray_values_a_b_c() {
            Object[] arr = { "a", "b", "c" };
            String result = Arrays.println(arr);

            assertEquals("[a, b, c]", result);
        }

        @Test
        void println_objectArray2D() {
            Object[][] arr = { { "a", "b" }, { "c", "d" } };
            String result = Arrays.println(arr);

            assertEquals("[[a, b],\n [c, d]]", result);
        }

        @Test
        void println_objectArray3D() {
            Object[][][] arr = { { { "a" } } };
            String result = Arrays.println(arr);

            assertEquals("[[[a]]]", result);
        }

        @Test
        void println_short_2D_consistent() {
            final short[][] a = { { 10, 20 }, null, {} };
            final String s = Arrays.println(a);
            assertTrue(s.contains("[10, 20]"));
            assertTrue(s.contains("null"));
            assertTrue(s.contains("[]"));
        }

        @Test
        void printlnBooleanArray() {
            // println({true,false,true}) => "[true, false, true]"
            boolean[] arr = { true, false, true };
            String result = Arrays.println(arr);
            assertTrue(result.contains("[true, false, true]"));
        }

        @Test
        void printlnByteArray() {
            // println({1,2,3,4,5}) => "[1, 2, 3, 4, 5]"
            byte[] array = { 1, 2, 3, 4, 5 };
            String result = Arrays.println(array);
            assertTrue(result.contains("[1, 2, 3, 4, 5]"));
        }

        @Test
        void printlnObjectArrayEmpty() {
            // println(empty Object[]) => "[]"
            Object[] empty = new Object[0];
            String result = Arrays.println(empty);
            assertTrue(result.contains("[]"));
        }

        @Test
        void printlnObjectArrayNull() {
            // println((Object[]) null) => "null"
            String result = Arrays.println((Object[]) null);
            assertTrue(result.contains("null"));
        }

        @Test
        void printlnPrimitiveCubes_emptyInput() {
            assertEquals("[]", Arrays.println(new char[0][][]));
            assertEquals("[]", Arrays.println(new byte[0][][]));
            assertEquals("[]", Arrays.println(new short[0][][]));
            assertEquals("[]", Arrays.println(new int[0][][]));
            assertEquals("[]", Arrays.println(new long[0][][]));
            assertEquals("[]", Arrays.println(new float[0][][]));
            assertEquals("[]", Arrays.println(new double[0][][]));
        }

        @ParameterizedTest
        @MethodSource("com.landawn.abacus.util.ArraysPrintlnTest#arrayValues")
        void threeDimensionalPrintingRendersArrayValuedElementsByContent(final Object value, final String renderedValue) {
            final Object[][][] cube = { { { value }, null, {} }, null, {} };

            assertEquals("[[[" + renderedValue + "],\n  null,\n  []],\n null,\n []]", Arrays.println(cube));
        }

        @ParameterizedTest
        @MethodSource("com.landawn.abacus.util.ArraysPrintlnTest#arrayValues")
        void twoDimensionalPrintingRendersArrayValuedElementsByContent(final Object value, final String renderedValue) {
            final Object[] row = { value, "tail", null };
            final Object[][] grid = { row, null, {} };

            assertEquals("[" + renderedValue + ", tail, null]", Arrays.println(row));
            assertEquals("[[" + renderedValue + ", tail, null],\n null,\n []]", Arrays.println(grid));
        }

        @Test
        void println_2DAnd3D_allPrimitiveTypesExactFormattingWithNullEmptySingleMulti() {
            assertEquals("[null,\n [],\n [true],\n [false, true]]", Arrays.println(new boolean[][] { null, {}, { true }, { false, true } }));
            assertEquals("[null,\n [],\n [null,\n  [],\n  [true],\n  [false, true]]]",
                    Arrays.println(new boolean[][][] { null, {}, { null, {}, { true }, { false, true } } }));

            assertEquals("[null,\n [],\n [a],\n [b, c]]", Arrays.println(new char[][] { null, {}, { 'a' }, { 'b', 'c' } }));
            assertEquals("[null,\n [],\n [null,\n  [],\n  [a],\n  [b, c]]]", Arrays.println(new char[][][] { null, {}, { null, {}, { 'a' }, { 'b', 'c' } } }));

            assertEquals("[null,\n [],\n [1],\n [2, 3]]", Arrays.println(new byte[][] { null, {}, { 1 }, { 2, 3 } }));
            assertEquals("[null,\n [],\n [null,\n  [],\n  [1],\n  [2, 3]]]", Arrays.println(new byte[][][] { null, {}, { null, {}, { 1 }, { 2, 3 } } }));

            assertEquals("[null,\n [],\n [10],\n [20, 30]]", Arrays.println(new short[][] { null, {}, { 10 }, { 20, 30 } }));
            assertEquals("[null,\n [],\n [null,\n  [],\n  [10],\n  [20, 30]]]", Arrays.println(new short[][][] { null, {}, { null, {}, { 10 }, { 20, 30 } } }));

            assertEquals("[null,\n [],\n [100],\n [200, 300]]", Arrays.println(new int[][] { null, {}, { 100 }, { 200, 300 } }));
            assertEquals("[null,\n [],\n [null,\n  [],\n  [100],\n  [200, 300]]]",
                    Arrays.println(new int[][][] { null, {}, { null, {}, { 100 }, { 200, 300 } } }));

            assertEquals("[null,\n [],\n [1000],\n [2000, 3000]]", Arrays.println(new long[][] { null, {}, { 1000L }, { 2000L, 3000L } }));
            assertEquals("[null,\n [],\n [null,\n  [],\n  [1000],\n  [2000, 3000]]]",
                    Arrays.println(new long[][][] { null, {}, { null, {}, { 1000L }, { 2000L, 3000L } } }));

            assertEquals("[null,\n [],\n [1.5],\n [2.5, 3.5]]", Arrays.println(new float[][] { null, {}, { 1.5f }, { 2.5f, 3.5f } }));
            assertEquals("[null,\n [],\n [null,\n  [],\n  [1.5],\n  [2.5, 3.5]]]",
                    Arrays.println(new float[][][] { null, {}, { null, {}, { 1.5f }, { 2.5f, 3.5f } } }));

            assertEquals("[null,\n [],\n [1.25],\n [2.25, 3.25]]", Arrays.println(new double[][] { null, {}, { 1.25d }, { 2.25d, 3.25d } }));
            assertEquals("[null,\n [],\n [null,\n  [],\n  [1.25],\n  [2.25, 3.25]]]",
                    Arrays.println(new double[][][] { null, {}, { null, {}, { 1.25d }, { 2.25d, 3.25d } } }));

            assertEquals("[null,\n [],\n [x],\n [y, z]]", Arrays.println(new Object[][] { null, {}, { "x" }, { "y", "z" } }));
            assertEquals("[null,\n [],\n [null,\n  [],\n  [x],\n  [y, z]]]",
                    Arrays.println(new Object[][][] { null, {}, { null, {}, { "x" }, { "y", "z" } } }));
        }
    }

    static Stream<Arguments> arrayValues() {
        return Stream.of(Arguments.of(new boolean[] { true, false }, "[true, false]"), Arguments.of(new char[] { 'a', 'b' }, "[a, b]"),
                Arguments.of(new byte[] { 1, -2 }, "[1, -2]"), Arguments.of(new short[] { 3, -4 }, "[3, -4]"), Arguments.of(new int[] { 5, -6 }, "[5, -6]"),
                Arguments.of(new long[] { 7, -8 }, "[7, -8]"), Arguments.of(new float[] { 1.5f, -2.5f }, "[1.5, -2.5]"),
                Arguments.of(new double[] { 3.5d, -4.5d }, "[3.5, -4.5]"),
                Arguments.of(new Object[] { "nested", new int[] { 9, 10 }, null }, "[nested, [9, 10], null]"), Arguments.of(new Object[0], "[]"));
    }
}
