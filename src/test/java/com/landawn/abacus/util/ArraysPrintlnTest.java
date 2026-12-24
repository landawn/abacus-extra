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
import static com.landawn.abacus.util.ArrayTestSupport.captureStandardOutput;
import static com.landawn.abacus.util.ArrayTestSupport.invokeArrayMethod;
import static com.landawn.abacus.util.ArrayTestSupport.nestedArray;
import static com.landawn.abacus.util.ArrayTestSupport.primitiveArray;
import static com.landawn.abacus.util.ArrayTestSupport.primitiveValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.AbstractCollection;
import java.util.Iterator;
import java.util.function.Supplier;
import java.util.stream.Stream;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import com.landawn.abacus.util.Arrays.ff;
import com.landawn.abacus.util.Arrays.fff;

@ResourceLock(Resources.SYSTEM_OUT)
class ArraysPrintlnTest {

    @Nested
    class PrintlnTests {

        @Test
        void printlnPreservesWhitespaceAndControlCharacters() {
            final char[] characters = { '\u03A9', '\n', ' ', '\u0000', ',' };
            assertEquals(java.util.Arrays.toString(characters), Arrays.println(characters));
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
            final String output = captureStandardOutput(() -> {
                assertEquals(expected, Arrays.println(root));
                assertEquals("[[" + expected + "]]", Arrays.println(new Object[][] { { root } }));
                assertEquals("[[[" + expected + "]]]", Arrays.println(new Object[][][] { { { root } } }));
            });

            final String newline = System.lineSeparator();
            assertEquals(expected + newline + "[[" + expected + "]]" + newline + "[[[" + expected + "]]]" + newline, output);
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
            final String output = captureStandardOutput(() -> {
                assertEquals(expectedRow, Arrays.println(row));
                assertEquals(expectedGrid, Arrays.println(new char[][] { row, null, {} }));
                assertEquals(expectedCube, Arrays.println(new char[][][] { { row, {} }, null }));
            });

            final String newline = System.lineSeparator();
            assertEquals(expectedRow + newline + expectedGrid + newline + expectedCube + newline, output);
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
        void printlnDistinguishesNullAndEmptyBranchesInObjectCubes() {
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
        void printlnPreservesNewlinesWithinObjectText() {
            final Object multilineElem = new Object() {
                @Override
                public String toString() {
                    return "line1\nline2";
                }
            };
            final String s = Arrays.println(new Object[] { multilineElem, "x" });
            assertEquals("[line1\nline2, x]", s);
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

        @ParameterizedTest(name = "{0} returns {2}")
        @MethodSource("vectors")
        void printlnRendersElementsInOrder(String type, Supplier<String> print, String expected) {
            assertEquals(expected, print.get(), type);
        }

        private static Stream<Arguments> vectors() {
            return Stream.of(printed("Object[]", () -> Arrays.println(new Object[] { "a", "b", "c" }), "[a, b, c]"),
                    printed("Object[]", () -> Arrays.println(new Object[] { "test", null, 42 }), "[test, null, 42]"),
                    printed("Object[]", () -> Arrays.println(new Object[] { "Hello", "World", 123 }), "[Hello, World, 123]"),
                    printed("Object[]", () -> Arrays.println(new Object[] {}), "[]"),
                    printed("Object[]", () -> Arrays.println(new Object[] { "Hello", "World", 123, 45.6 }), "[Hello, World, 123, 45.6]"),
                    printed("Object[]", () -> Arrays.println((Object[]) null), "null"),
                    printed("Object[]", () -> Arrays.println(new Object[] { "Hello", 123, "World" }), "[Hello, 123, World]"),
                    printed("boolean[]", () -> Arrays.println(new boolean[] { true, false, true }), "[true, false, true]"),
                    printed("boolean[]", () -> Arrays.println(new boolean[] { true, false, true, false }), "[true, false, true, false]"),
                    printed("boolean[]", () -> Arrays.println((boolean[]) null), "null"), printed("boolean[]", () -> Arrays.println(new boolean[] {}), "[]"),
                    printed("char[]", () -> Arrays.println(new char[] { 'a', 'b', 'c' }), "[a, b, c]"),
                    printed("char[]", () -> Arrays.println(new char[] { 'a', 'b', 'c', 'd' }), "[a, b, c, d]"),
                    printed("byte[]", () -> Arrays.println(new byte[] { 1, 2, 3, 4, 5 }), "[1, 2, 3, 4, 5]"),
                    printed("byte[]", () -> Arrays.println(new byte[] { 1, 2, 3 }), "[1, 2, 3]"),
                    printed("byte[]", () -> Arrays.println(new byte[] { 1, 2, 3, 4 }), "[1, 2, 3, 4]"),
                    printed("short[]", () -> Arrays.println(new short[] { 1, 2, 3 }), "[1, 2, 3]"),
                    printed("short[]", () -> Arrays.println(new short[] { 10, 20, 30 }), "[10, 20, 30]"),
                    printed("int[]", () -> Arrays.println(new int[] { 1, 2, 3 }), "[1, 2, 3]"),
                    printed("int[]", () -> Arrays.println(new int[] { 1, 2, 3, 4, 5 }), "[1, 2, 3, 4, 5]"),
                    printed("int[]", () -> Arrays.println(new int[] {}), "[]"), printed("int[]", () -> Arrays.println((int[]) null), "null"),
                    printed("long[]", () -> Arrays.println((long[]) null), "null"), printed("long[]", () -> Arrays.println(new long[] {}), "[]"),
                    printed("long[]", () -> Arrays.println(new long[] { 1L, 2L, 3L }), "[1, 2, 3]"),
                    printed("long[]", () -> Arrays.println(new long[] { 100L, 200L, 300L }), "[100, 200, 300]"),
                    printed("float[]", () -> Arrays.println(new float[] { Float.NaN, Float.POSITIVE_INFINITY, 1.5f }), "[NaN, Infinity, 1.5]"),
                    printed("float[]", () -> Arrays.println(new float[] { Float.NaN, 2.5f }), "[NaN, 2.5]"),
                    printed("float[]", () -> Arrays.println(new float[] { 1.0f, 2.0f, 3.0f }), "[1.0, 2.0, 3.0]"),
                    printed("float[]", () -> Arrays.println(new float[] { 1.1f, 2.2f, 3.3f }), "[1.1, 2.2, 3.3]"),
                    printed("double[]", () -> Arrays.println(new double[] { Double.NaN, 1.5 }), "[NaN, 1.5]"),
                    printed("double[]", () -> Arrays.println(new double[] { 1.0, 2.0, 3.0 }), "[1.0, 2.0, 3.0]"),
                    printed("double[]", () -> Arrays.println(new double[] { 1.5, 2.5, 3.5 }), "[1.5, 2.5, 3.5]"));
        }

        @ParameterizedTest(name = "{0} returns {2}")
        @MethodSource("grids")
        void printlnSeparatesRowsWithIndentedNewlines(String type, Supplier<String> print, String expected) {
            assertEquals(expected, print.get(), type);
        }

        private static Stream<Arguments> grids() {
            return Stream.of(printed("Object[][]", () -> Arrays.println(new Object[][] { { "a", "b" }, { "c", "d" } }), "[[a, b],\n [c, d]]"),
                    printed("Object[][]", () -> Arrays.println(new Object[][] { { "A", "B" }, { "C", "D" } }), "[[A, B],\n [C, D]]"),
                    printed("Object[][]", () -> Arrays.println(new Object[][] { { "A", "B" }, { "C", "D" }, { "E", "F" } }), "[[A, B],\n [C, D],\n [E, F]]"),
                    printed("Object[][]", () -> Arrays.println((Object[][]) null), "null"),
                    printed("Object[][]", () -> Arrays.println(new Object[][] { { "A", "B" }, null, { "C" } }), "[[A, B],\n null,\n [C]]"),
                    printed("Object[][]", () -> Arrays.println(new Object[][] {}), "[]"),
                    printed("boolean[][]", () -> Arrays.println(new boolean[][] { { true, false }, { false, true } }), "[[true, false],\n [false, true]]"),
                    printed("boolean[][]", () -> Arrays.println((boolean[][]) null), "null"),
                    printed("char[][]", () -> Arrays.println(new char[][] { { 'a', 'b' }, null, {} }), "[[a, b],\n null,\n []]"),
                    printed("char[][]", () -> Arrays.println(new char[][] { { 'a', 'b' }, { 'c', 'd' } }), "[[a, b],\n [c, d]]"),
                    printed("byte[][]", () -> Arrays.println(new byte[][] { { 1, 2 }, null, {} }), "[[1, 2],\n null,\n []]"),
                    printed("byte[][]", () -> Arrays.println(new byte[][] { { 1, 2 }, { 3, 4 } }), "[[1, 2],\n [3, 4]]"),
                    printed("short[][]", () -> Arrays.println(new short[][] { { 10, 20 }, null, {} }), "[[10, 20],\n null,\n []]"),
                    printed("short[][]", () -> Arrays.println(new short[][] { { 1, 2 }, { 3, 4 } }), "[[1, 2],\n [3, 4]]"),
                    printed("short[][]", () -> Arrays.println(new short[][] { { 10, 20 }, { 30, 40 } }), "[[10, 20],\n [30, 40]]"),
                    printed("int[][]", () -> Arrays.println(new int[][] { { 1, 2 }, null, {} }), "[[1, 2],\n null,\n []]"),
                    printed("int[][]", () -> Arrays.println(new int[][] { { 1, 2 }, { 3, 4 } }), "[[1, 2],\n [3, 4]]"),
                    printed("int[][]", () -> Arrays.println(new int[][] { { 1, 2 }, { 3, 4 }, { 5, 6 } }), "[[1, 2],\n [3, 4],\n [5, 6]]"),
                    printed("int[][]", () -> Arrays.println(new int[][] {}), "[]"), printed("int[][]", () -> Arrays.println((int[][]) null), "null"),
                    printed("long[][]", () -> Arrays.println(new long[][] { { 1L, 2L }, null, {} }), "[[1, 2],\n null,\n []]"),
                    printed("long[][]", () -> Arrays.println(new long[][] { { 1L, 2L }, { 3L, 4L } }), "[[1, 2],\n [3, 4]]"),
                    printed("long[][]", () -> Arrays.println(new long[][] { { 100L, 200L }, { 300L, 400L } }), "[[100, 200],\n [300, 400]]"),
                    printed("float[][]", () -> Arrays.println(new float[][] { { 1.5f, 2.5f }, null, { 3.5f } }), "[[1.5, 2.5],\n null,\n [3.5]]"),
                    printed("float[][]", () -> Arrays.println(new float[][] { { 1.5f, 2.5f }, null, {} }), "[[1.5, 2.5],\n null,\n []]"),
                    printed("float[][]", () -> Arrays.println(new float[][] { { 1.0f, 2.0f }, { 3.0f, 4.0f } }), "[[1.0, 2.0],\n [3.0, 4.0]]"),
                    printed("float[][]", () -> Arrays.println(new float[][] { { 1.1f, 2.2f }, { 3.3f, 4.4f } }), "[[1.1, 2.2],\n [3.3, 4.4]]"),
                    printed("double[][]", () -> Arrays.println(new double[][] { { 1.5, 2.5 }, null, {} }), "[[1.5, 2.5],\n null,\n []]"),
                    printed("double[][]", () -> Arrays.println(new double[][] { { 1.0, 2.0 }, { 3.0, 4.0 } }), "[[1.0, 2.0],\n [3.0, 4.0]]"),
                    printed("double[][]", () -> Arrays.println(new double[][] { { 1.5, 2.5 }, { 3.5, 4.5 } }), "[[1.5, 2.5],\n [3.5, 4.5]]"));
        }

        @ParameterizedTest(name = "{0} returns {2}")
        @MethodSource("cubes")
        void printlnIndentsRowsWithinPlanes(String type, Supplier<String> print, String expected) {
            assertEquals(expected, print.get(), type);
        }

        private static Stream<Arguments> cubes() {
            return Stream.of(printed("Object[][][]", () -> Arrays.println(new Object[][][] { { { "a" } } }), "[[[a]]]"),
                    printed("Object[][][]", () -> Arrays.println(new Object[][][] { { { "A", "B" } }, { { "C", "D" } } }), "[[[A, B]],\n [[C, D]]]"),
                    printed("Object[][][]", () -> Arrays.println(new Object[][][] { { { "A" } } }), "[[[A]]]"),
                    printed("Object[][][]", () -> Arrays.println(new Object[][][] {}), "[]"),
                    printed("Object[][][]", () -> Arrays.println(new Object[][][] { { { "A", "B" }, { "C" } }, { { "D" } } }), "[[[A, B],\n  [C]],\n [[D]]]"),
                    printed("Object[][][]", () -> Arrays.println((Object[][][]) null), "null"),
                    printed("boolean[][][]", () -> Arrays.println(new boolean[][][] { { { true } } }), "[[[true]]]"),
                    printed("boolean[][][]", () -> Arrays.println(new boolean[][][] { { { true, false } }, null }), "[[[true, false]],\n null]"),
                    printed("boolean[][][]", () -> Arrays.println(new boolean[][][] { { { true, false } } }), "[[[true, false]]]"),
                    printed("boolean[][][]", () -> Arrays.println(new boolean[][][] { { { true, false }, { true } }, { { false } } }),
                            "[[[true, false],\n  [true]],\n [[false]]]"),
                    printed("boolean[][][]", () -> Arrays.println((boolean[][][]) null), "null"),
                    printed("char[][][]", () -> Arrays.println(new char[][][] { { { 'a', 'b' } }, { { 'c' } } }), "[[[a, b]],\n [[c]]]"),
                    printed("char[][][]", () -> Arrays.println(new char[][][] { { { 'a', 'b' } } }), "[[[a, b]]]"),
                    printed("byte[][][]", () -> Arrays.println(new byte[][][] { { { 1, 2 } }, { { 3 } } }), "[[[1, 2]],\n [[3]]]"),
                    printed("byte[][][]", () -> Arrays.println(new byte[][][] { { { 1, 2 } } }), "[[[1, 2]]]"),
                    printed("short[][][]", () -> Arrays.println(new short[][][] { { { 4, 5 } }, { { 6 } } }), "[[[4, 5]],\n [[6]]]"),
                    printed("short[][][]", () -> Arrays.println(new short[][][] { { { 1, 2 } } }), "[[[1, 2]]]"),
                    printed("short[][][]", () -> Arrays.println(new short[][][] { { { 10, 20 } } }), "[[[10, 20]]]"),
                    printed("int[][][]", () -> Arrays.println(new int[][][] { { { 1 }, null, {} }, null, {} }), "[[[1],\n  null,\n  []],\n null,\n []]"),
                    printed("int[][][]", () -> Arrays.println(new int[][][] { { { 1, 2 } } }), "[[[1, 2]]]"),
                    printed("int[][][]", () -> Arrays.println(new int[][][] { { { 1, 2 }, { 3 } }, { { 4 } } }), "[[[1, 2],\n  [3]],\n [[4]]]"),
                    printed("int[][][]", () -> Arrays.println((int[][][]) null), "null"),
                    printed("long[][][]", () -> Arrays.println(new long[][][] { { { 7L, 8L } }, { { 9L } } }), "[[[7, 8]],\n [[9]]]"),
                    printed("long[][][]", () -> Arrays.println(new long[][][] { { { 1L, 2L } } }), "[[[1, 2]]]"),
                    printed("long[][][]", () -> Arrays.println(new long[][][] { { { 100L, 200L } } }), "[[[100, 200]]]"),
                    printed("float[][][]", () -> Arrays.println(new float[][][] { { { 1.5f, 2.5f } }, { { 3.5f } } }), "[[[1.5, 2.5]],\n [[3.5]]]"),
                    printed("float[][][]", () -> Arrays.println(new float[][][] { { { 1.0f, 2.0f } } }), "[[[1.0, 2.0]]]"),
                    printed("float[][][]", () -> Arrays.println(new float[][][] { { { 1.1f, 2.2f } } }), "[[[1.1, 2.2]]]"),
                    printed("double[][][]", () -> Arrays.println(new double[][][] { { { 1.1, 2.2, 3.3 }, { 4.4, 5.5 } }, { { 6.6, 7.7 }, null, {} }, null }),
                            "[[[1.1, 2.2, 3.3],\n  [4.4, 5.5]],\n [[6.6, 7.7],\n  null,\n  []],\n null]"),
                    printed("double[][][]", () -> Arrays.println(new double[][][] { { { 1.0, 2.0 } } }), "[[[1.0, 2.0]]]"),
                    printed("double[][][]", () -> Arrays.println(new double[][][] { { { 1.5, 2.5 } } }), "[[[1.5, 2.5]]]"));
        }

        private static Arguments printed(String type, Supplier<String> print, String expected) {
            return Arguments.of(type, print, expected);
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
