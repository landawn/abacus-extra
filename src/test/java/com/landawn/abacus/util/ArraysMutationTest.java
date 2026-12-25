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
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import com.landawn.abacus.util.Arrays.ff;
import com.landawn.abacus.util.Arrays.fff;

class ArraysMutationTest {

    @Nested
    class UpdateAllTests {

        @ParameterizedTest(name = "{0}, dimension {1}: updateAll skips empty input")
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#primitiveArrayCases")
        void nullOrEmptyOuterArrayDoesNotInvokeCallback(final Class<?> elementType, final int dimensions) throws Throwable {
            final java.lang.reflect.Method method = arrayMethod("updateAll", elementType, dimensions, 2);
            final int[] calls = { 0 };
            final Object action = callback(method.getParameterTypes()[1], values -> {
                calls[0]++;
                return primitiveValue(elementType, 1);
            });
            for (final Object input : new Object[] { null, java.lang.reflect.Array.newInstance(elementType, new int[dimensions]) }) {
                invokeArrayMethod(method, input, action);
            }
            assertEquals(0, calls[0]);
        }

        @ParameterizedTest(name = "{0}, dimension {1}: updateAll skips null and empty sub-arrays")
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#nestedPrimitiveArrayCases")
        void raggedInputSkipsNullAndEmptySubArrays(final Class<?> elementType, final int dimensions) throws Throwable {
            final Object row = primitiveArray(elementType, 1, 2);
            final Object rows = nestedArray(elementType, 2, null, primitiveArray(elementType), row);
            final Object input = dimensions == 2 ? rows : nestedArray(elementType, 3, null, nestedArray(elementType, 2), rows);
            final java.lang.reflect.Method method = arrayMethod("updateAll", elementType, dimensions, 2);
            final int[] calls = { 0 };
            final Object operator = callback(method.getParameterTypes()[1], values -> {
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

        @ParameterizedTest(name = "{0}, dimension {1}: updateAll transforms every element in place")
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#primitiveArrayCases")
        void transformsEveryPrimitiveElementInPlaceAcrossDimensions(final Class<?> elementType, final int dimensions) throws Throwable {
            final Object row1 = primitiveArray(elementType, 1, 2);
            final Object row2 = primitiveArray(elementType, 3);
            final Object input = switch (dimensions) {
                case 1 -> primitiveArray(elementType, 1, 2, 3);
                case 2 -> nestedArray(elementType, 2, row1, row2);
                default -> nestedArray(elementType, 3, nestedArray(elementType, 2, row1), nestedArray(elementType, 2, row2));
            };
            final java.lang.reflect.Method method = arrayMethod("updateAll", elementType, dimensions, 2);
            final int[] index = { 0 };
            final Object operator = callback(method.getParameterTypes()[1], values -> {
                final int i = index[0]++;
                assertEquals(primitiveValue(elementType, i + 1), values[0]);
                return elementType == boolean.class ? !(Boolean) values[0] : primitiveValue(elementType, i + 10);
            });

            invokeArrayMethod(method, input, operator);

            assertEquals(3, index[0]);
            final Object expected0 = elementType == boolean.class ? Boolean.FALSE : primitiveValue(elementType, 10);
            final Object expected1 = elementType == boolean.class ? Boolean.TRUE : primitiveValue(elementType, 11);
            final Object expected2 = elementType == boolean.class ? Boolean.FALSE : primitiveValue(elementType, 12);
            if (dimensions == 1) {
                assertEquals(expected0, java.lang.reflect.Array.get(input, 0));
                assertEquals(expected1, java.lang.reflect.Array.get(input, 1));
                assertEquals(expected2, java.lang.reflect.Array.get(input, 2));
            } else {
                assertEquals(expected0, java.lang.reflect.Array.get(row1, 0));
                assertEquals(expected1, java.lang.reflect.Array.get(row1, 1));
                assertEquals(expected2, java.lang.reflect.Array.get(row2, 0));
            }
        }

        @Test
        void constantOperatorsReplaceAllBooleanEntries() {
            final boolean[] allTrue = { true, true, true };
            Arrays.updateAll(allTrue, b -> false);
            assertArrayEquals(new boolean[] { false, false, false }, allTrue);

            final boolean[] allFalse = { false, false, false };
            Arrays.updateAll(allFalse, b -> true);
            assertArrayEquals(new boolean[] { true, true, true }, allFalse);
        }

        @Test
        void closureMutatingLaterElementIsObservedInSubsequentIteration() {
            // updateAll reads a[i], applies op, writes back. If op (via closure)
            // mutates a different index, subsequent iterations see the new value.
            final int[] a = { 1, 2, 3 };
            Arrays.updateAll(a, i -> {
                if (i == 1) {
                    a[2] = 999; // mutate element ahead
                }
                return i + 100;
            });
            assertArrayEquals(new int[] { 101, 102, 1099 }, a);
        }

        @Test
        void operatorFailureLeavesEarlierMutationsVisible() {
            final int[] a = { 1, 2, 3, 4 };
            assertThrows(RuntimeException.class, () -> Arrays.updateAll(a, i -> {
                if (i == 3) {
                    throw new RuntimeException("boom");
                }
                return i * 10;
            }));
            // First two elements mutated; index 2 threw before write; index 3 untouched.
            assertArrayEquals(new int[] { 10, 20, 3, 4 }, a);
        }

        @Test
        void floatUpdateAllHandlesNaNAndInfinity() {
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
        void doubleUpdateAllHandlesNaNAndNegativeZero() {
            final double[] a = { 1.0, Double.NaN, -2.0, -0.0 };
            Arrays.updateAll(a, Math::abs);
            assertEquals(1.0, a[0], 0.0);
            assertTrue(Double.isNaN(a[1]));
            assertEquals(2.0, a[2], 0.0);
            assertEquals(Double.doubleToRawLongBits(0.0), Double.doubleToRawLongBits(a[3]));
        }

        @Test
        void objectGridUpdateAllTransformsInPlaceAndSkipsEmptyBranches() {
            final int[] calls = { 0 };
            ff.updateAll((String[][]) null, s -> {
                calls[0]++;
                return s;
            });
            ff.updateAll(new String[0][], s -> {
                calls[0]++;
                return s;
            });
            assertEquals(0, calls[0]);

            final String[][] grid = { null, {}, { "hello", "world" }, { "foo" } };
            ff.updateAll(grid, String::toUpperCase);
            assertNull(grid[0]);
            assertEquals(0, grid[1].length);
            assertArrayEquals(new String[] { "HELLO", "WORLD" }, grid[2]);
            assertArrayEquals(new String[] { "FOO" }, grid[3]);

            final Integer[][] intGrid = { { 1, 2 }, { 3, 4 } };
            ff.updateAll(intGrid, i -> i * 2);
            assertArrayEquals(new Integer[] { 2, 4 }, intGrid[0]);
            assertArrayEquals(new Integer[] { 6, 8 }, intGrid[1]);
        }

        @Test
        void objectCubeUpdateAllTransformsInPlaceAndSkipsEmptyBranches() {
            final int[] calls = { 0 };
            fff.updateAll((String[][][]) null, s -> {
                calls[0]++;
                return s;
            });
            fff.updateAll(new String[0][][], s -> {
                calls[0]++;
                return s;
            });
            assertEquals(0, calls[0]);

            final String[][][] cube = { null, {}, { null, {}, { "hello", "world" } }, { { "foo", "bar" } } };
            fff.updateAll(cube, String::toUpperCase);
            assertNull(cube[0]);
            assertEquals(0, cube[1].length);
            assertNull(cube[2][0]);
            assertEquals(0, cube[2][1].length);
            assertArrayEquals(new String[] { "HELLO", "WORLD" }, cube[2][2]);
            assertArrayEquals(new String[] { "FOO", "BAR" }, cube[3][0]);

            final Integer[][][] intCube = { { { 1, 2, 3 } }, { { 4, 5, 6 } } };
            fff.updateAll(intCube, n -> n * 2);
            assertArrayEquals(new Integer[] { 2, 4, 6 }, intCube[0][0]);
            assertArrayEquals(new Integer[] { 8, 10, 12 }, intCube[1][0]);
        }

        @Test
        void objectUpdateAllPassesNullElementsToCallback() {
            final String[][] updated2 = { { null, "a" }, null };
            ff.updateAll(updated2, s -> s + "!");
            assertArrayEquals(new String[][] { { "null!", "a!" }, null }, updated2);

            final String[][][] updated3 = { { { null, "a" }, null }, null };
            fff.updateAll(updated3, s -> s + "!");
            assertArrayEquals(new String[][][] { { { "null!", "a!" }, null }, null }, updated3);

            final Integer[][][] numbers = { { { 1, null, 2 } }, { { null, 3 } } };
            fff.updateAll(numbers, n -> n == null ? 0 : n * 2);
            assertArrayEquals(new Integer[] { 2, 0, 4 }, numbers[0][0]);
            assertArrayEquals(new Integer[] { 0, 6 }, numbers[1][0]);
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
    }

    @Nested
    class ReplaceIfTests {

        @ParameterizedTest(name = "{0}, dimension {1}: replaceIf skips empty input")
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#primitiveArrayCases")
        void nullOrEmptyOuterArrayDoesNotInvokeCallback(final Class<?> elementType, final int dimensions) throws Throwable {
            final java.lang.reflect.Method method = arrayMethod("replaceIf", elementType, dimensions, 3);
            final int[] calls = { 0 };
            final Object action = callback(method.getParameterTypes()[1], values -> {
                calls[0]++;
                return true;
            });
            for (final Object input : new Object[] { null, java.lang.reflect.Array.newInstance(elementType, new int[dimensions]) }) {
                invokeArrayMethod(method, input, action, primitiveValue(elementType, 1));
            }
            assertEquals(0, calls[0]);
        }

        @ParameterizedTest(name = "{0}, dimension {1}: replaceIf skips null and empty sub-arrays")
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#nestedPrimitiveArrayCases")
        void raggedInputSkipsNullAndEmptySubArrays(final Class<?> elementType, final int dimensions) throws Throwable {
            final Object row = primitiveArray(elementType, 1, 2);
            final Object rows = nestedArray(elementType, 2, null, primitiveArray(elementType), row);
            final Object input = dimensions == 2 ? rows : nestedArray(elementType, 3, null, nestedArray(elementType, 2), rows);
            final java.lang.reflect.Method method = arrayMethod("replaceIf", elementType, dimensions, 3);
            final Object targetMatch = primitiveValue(elementType, 1);
            final Object replacement = primitiveValue(elementType, 5);
            final int[] calls = { 0 };
            final Object predicate = callback(method.getParameterTypes()[1], values -> {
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

        @ParameterizedTest(name = "{0}, dimension {1}: replaceIf handles partial, all, and no matches")
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#primitiveArrayCases")
        void replacesMatchingPrimitiveElementsInPlaceAcrossDimensions(final Class<?> elementType, final int dimensions) throws Throwable {
            final java.lang.reflect.Method method = arrayMethod("replaceIf", elementType, dimensions, 3);
            final Object target = primitiveValue(elementType, 1);
            final Object untouched = primitiveValue(elementType, 2);
            final Object replacement = primitiveValue(elementType, 0);

            // Partial match
            final Object partialRow1 = primitiveArray(elementType, 1, 2);
            final Object partialRow2 = primitiveArray(elementType, 1);
            final Object partialInput = switch (dimensions) {
                case 1 -> primitiveArray(elementType, 1, 2, 1);
                case 2 -> nestedArray(elementType, 2, partialRow1, partialRow2);
                default -> nestedArray(elementType, 3, nestedArray(elementType, 2, partialRow1), nestedArray(elementType, 2, partialRow2));
            };
            invokeArrayMethod(method, partialInput, callback(method.getParameterTypes()[1], values -> target.equals(values[0])), replacement);
            if (dimensions == 1) {
                assertEquals(replacement, java.lang.reflect.Array.get(partialInput, 0));
                assertEquals(untouched, java.lang.reflect.Array.get(partialInput, 1));
                assertEquals(replacement, java.lang.reflect.Array.get(partialInput, 2));
            } else {
                assertEquals(replacement, java.lang.reflect.Array.get(partialRow1, 0));
                assertEquals(untouched, java.lang.reflect.Array.get(partialRow1, 1));
                assertEquals(replacement, java.lang.reflect.Array.get(partialRow2, 0));
            }

            // All match
            final Object allRow = primitiveArray(elementType, 1, 2);
            final Object allInput = dimensions == 1 ? allRow
                    : dimensions == 2 ? nestedArray(elementType, 2, allRow) : nestedArray(elementType, 3, nestedArray(elementType, 2, allRow));
            invokeArrayMethod(method, allInput, callback(method.getParameterTypes()[1], values -> true), replacement);
            assertEquals(replacement, java.lang.reflect.Array.get(allRow, 0));
            assertEquals(replacement, java.lang.reflect.Array.get(allRow, 1));

            // No match
            final Object noneRow = primitiveArray(elementType, 1, 2);
            final Object noneInput = dimensions == 1 ? noneRow
                    : dimensions == 2 ? nestedArray(elementType, 2, noneRow) : nestedArray(elementType, 3, nestedArray(elementType, 2, noneRow));
            invokeArrayMethod(method, noneInput, callback(method.getParameterTypes()[1], values -> false), replacement);
            assertEquals(target, java.lang.reflect.Array.get(noneRow, 0));
            assertEquals(untouched, java.lang.reflect.Array.get(noneRow, 1));
        }

        @Test
        void booleanReplaceIfSupportsBothFalseToTrueAndTrueToFalse() {
            final boolean[] toTrue = { true, false, true, false };
            Arrays.replaceIf(toTrue, b -> !b, true);
            assertArrayEquals(new boolean[] { true, true, true, true }, toTrue);

            final boolean[] toFalse = { true, false, true, false };
            Arrays.replaceIf(toFalse, b -> b, false);
            assertArrayEquals(new boolean[] { false, false, false, false }, toFalse);
        }

        @Test
        void predicateFailureInVectorPropagatesBeforeMutation() {
            final int[] a = { 1, 2, 3 };
            assertThrows(RuntimeException.class, () -> Arrays.replaceIf(a, i -> {
                if (i == 2) {
                    throw new RuntimeException("boom");
                }
                return false;
            }, 0));
            assertArrayEquals(new int[] { 1, 2, 3 }, a);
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

        @Test
        void floatReplaceIfHandlesNaNPredicatesAndReplacements() {
            final float[] withNaN = { 1.0f, Float.NaN, 3.0f, Float.NaN };
            Arrays.replaceIf(withNaN, Float::isNaN, 0.0f);
            assertArrayEquals(new float[] { 1.0f, 0.0f, 3.0f, 0.0f }, withNaN, 0.0f);

            final float[] replacedWithNaN = { 1.0f, 2.0f };
            Arrays.replaceIf(replacedWithNaN, f -> f == 1.0f, Float.NaN);
            assertTrue(Float.isNaN(replacedWithNaN[0]));
            assertEquals(2.0f, replacedWithNaN[1], 0.0f);
        }

        @Test
        void doubleReplaceIfHandlesNaNReplacementAndEqualityQuirk() {
            final double[] replacedWithNaN = { 1.0, 2.0, 3.0 };
            Arrays.replaceIf(replacedWithNaN, d -> d == 2.0, Double.NaN);
            assertEquals(1.0, replacedWithNaN[0], 0.0);
            assertTrue(Double.isNaN(replacedWithNaN[1]), "Element at index 1 should be NaN");
            assertEquals(3.0, replacedWithNaN[2], 0.0);

            // NaN != NaN: a predicate `d -> d == Double.NaN` never matches NaN; Double::isNaN does.
            final double[] withNaN = { 1.0, Double.NaN, 3.0 };
            Arrays.replaceIf(withNaN, d -> d == Double.NaN, -1.0);
            assertEquals(1.0, withNaN[0], 0.0);
            assertTrue(Double.isNaN(withNaN[1]));
            assertEquals(3.0, withNaN[2], 0.0);

            Arrays.replaceIf(withNaN, Double::isNaN, -1.0);
            assertEquals(-1.0, withNaN[1], 0.0);
        }

        @Test
        void doubleReplaceIfHandlesNaNAndInfinityInNestedArrays() {
            final double[][] grid = { { 1.0, -2.0 }, { Double.NaN, 4.0 } };
            Arrays.replaceIf(grid, Double::isNaN, 0.0);
            assertArrayEquals(new double[] { 1.0, -2.0 }, grid[0], 0.0);
            assertArrayEquals(new double[] { 0.0, 4.0 }, grid[1], 0.0);

            final double[][][] cube = { { { 1.0 }, { Double.POSITIVE_INFINITY } }, { { 3.0 }, { -4.0 } } };
            Arrays.replaceIf(cube, x -> !Double.isFinite(x), -1.0);
            assertEquals(1.0, cube[0][0][0], 0.0);
            assertEquals(-1.0, cube[0][1][0], 0.0);
            assertEquals(3.0, cube[1][0][0], 0.0);
            assertEquals(-4.0, cube[1][1][0], 0.0);
        }

        @Test
        void objectGridReplaceIfHandlesNullElementsAndEmptyBranches() {
            final int[] calls = { 0 };
            ff.replaceIf((Integer[][]) null, val -> {
                calls[0]++;
                return true;
            }, 0);
            ff.replaceIf(new Integer[0][], val -> {
                calls[0]++;
                return true;
            }, 0);
            assertEquals(0, calls[0]);

            final Integer[][] withNulls = { { 1, null, 3 }, null, {}, { null, 5, 6 } };
            ff.replaceIf(withNulls, val -> val == null, 0);
            assertArrayEquals(new Integer[] { 1, 0, 3 }, withNulls[0]);
            assertNull(withNulls[1]);
            assertEquals(0, withNulls[2].length);
            assertArrayEquals(new Integer[] { 0, 5, 6 }, withNulls[3]);

            final Integer[][] byCondition = { { 1, 2, 3 }, { 4, 5, 6 } };
            ff.replaceIf(byCondition, val -> val > 3, -1);
            assertArrayEquals(new Integer[] { 1, 2, 3 }, byCondition[0]);
            assertArrayEquals(new Integer[] { -1, -1, -1 }, byCondition[1]);

            final String[][] strings = { { "a", "b", null }, { "c", null, "d" } };
            ff.replaceIf(strings, val -> val == null, "empty");
            assertArrayEquals(new String[] { "a", "b", "empty" }, strings[0]);
            assertArrayEquals(new String[] { "c", "empty", "d" }, strings[1]);
        }

        @Test
        void objectCubeReplaceIfHandlesNullElementsAndEmptyBranches() {
            final int[] calls = { 0 };
            fff.replaceIf((Integer[][][]) null, val -> {
                calls[0]++;
                return true;
            }, 0);
            fff.replaceIf(new Integer[0][][], val -> {
                calls[0]++;
                return true;
            }, 0);
            assertEquals(0, calls[0]);

            final Integer[][][] withNulls = { { { 1, null, 3 } }, null, { null, {}, { null, 5 } } };
            fff.replaceIf(withNulls, val -> val == null, 0);
            assertArrayEquals(new Integer[] { 1, 0, 3 }, withNulls[0][0]);
            assertNull(withNulls[1]);
            assertNull(withNulls[2][0]);
            assertEquals(0, withNulls[2][1].length);
            assertArrayEquals(new Integer[] { 0, 5 }, withNulls[2][2]);

            final Integer[][][] byCondition = { { { 1, 2, 3 } }, { { 4, 5, 6 } } };
            fff.replaceIf(byCondition, val -> val > 3, -1);
            assertArrayEquals(new Integer[] { 1, 2, 3 }, byCondition[0][0]);
            assertArrayEquals(new Integer[] { -1, -1, -1 }, byCondition[1][0]);

            final String[][][] strings = { { { "apple", "banana" } }, { { "cat", "dog" } } };
            fff.replaceIf(strings, str -> str.length() > 3, "***");
            assertArrayEquals(new String[] { "***", "***" }, strings[0][0]);
            assertArrayEquals(new String[] { "cat", "dog" }, strings[1][0]);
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
    }

    @Nested
    class MutateViaFlatArrayTests {

        @ParameterizedTest(name = "{0}, dimension {1}: empty flat mutation")
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#nestedPrimitiveArrayCases")
        void nullOrEmptyOuterArraySkipsAction(final Class<?> elementType, final int dimensions) throws Throwable {
            final java.lang.reflect.Method method = arrayMethod("mutateViaFlatArray", elementType, dimensions, 2);
            final int[] calls = { 0 };
            final Object action = callback(method.getParameterTypes()[1], values -> {
                calls[0]++;
                return null;
            });
            invokeArrayMethod(method, null, action);
            invokeArrayMethod(method, java.lang.reflect.Array.newInstance(elementType, new int[dimensions]), action);
            assertEquals(0, calls[0]);
        }

        @ParameterizedTest(name = "{0}, dimension {1}: ragged flat mutation")
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#nestedPrimitiveArrayCases")
        void raggedInputUpdatesValuesAndPreservesEmptyBranches(final Class<?> elementType, final int dimensions) throws Throwable {
            final Object row = primitiveArray(elementType, 1, 2);
            final Object rows = nestedArray(elementType, 2, null, primitiveArray(elementType), row);
            final Object input = dimensions == 2 ? rows : nestedArray(elementType, 3, null, nestedArray(elementType, 2), rows);
            final java.lang.reflect.Method method = arrayMethod("mutateViaFlatArray", elementType, dimensions, 2);
            final int[] calls = { 0 };
            final Object action = callback(method.getParameterTypes()[1], values -> {
                calls[0]++;
                final Object flat = values[0];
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

        @ParameterizedTest(name = "{0}, dimension {1}: visits every element in row order")
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#nestedPrimitiveArrayCases")
        void nestedPrimitiveArraysVisitEveryElementInOrder(final Class<?> elementType, final int dimensions) throws Throwable {
            final Object firstRow = primitiveArray(elementType, 1, 2);
            final Object secondRow = primitiveArray(elementType, 3);
            final Object grid = nestedArray(elementType, 2, firstRow, secondRow);
            final Object input = dimensions == 2 ? grid : nestedArray(elementType, 3, grid, nestedArray(elementType, 2, primitiveArray(elementType, 4)));
            final int expectedLength = dimensions == 2 ? 3 : 4;
            final java.lang.reflect.Method method = arrayMethod("mutateViaFlatArray", elementType, dimensions, 2);
            final int[] visited = { 0 };
            final Object action = callback(method.getParameterTypes()[1], values -> {
                final Object flat = values[0];
                final int length = java.lang.reflect.Array.getLength(flat);
                visited[0] += length;
                assertEquals(expectedLength, length);
                for (int i = 0; i < expectedLength; i++) {
                    assertEquals(primitiveValue(elementType, i + 1), java.lang.reflect.Array.get(flat, i));
                }
                return null;
            });

            invokeArrayMethod(method, input, action);
            assertEquals(expectedLength, visited[0]);
        }

        @ParameterizedTest(name = "{0}, dimension {1}: sorts across nested rows and preserves null/empty branches")
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#nestedPrimitiveArrayCases")
        void sortsNestedPrimitiveArraysPreservingRaggedAndNullBranches(final Class<?> elementType, final int dimensions) throws Throwable {
            final Object row1 = primitiveArray(elementType, 3, 2);
            final Object row2 = primitiveArray(elementType, 4, 1);
            final Object emptyRow = primitiveArray(elementType);
            final Object input = dimensions == 2 ? nestedArray(elementType, 2, row1, null, emptyRow, row2)
                    : nestedArray(elementType, 3, nestedArray(elementType, 2, row1, null), null, nestedArray(elementType, 2),
                            nestedArray(elementType, 2, emptyRow, row2));
            final java.lang.reflect.Method method = arrayMethod("mutateViaFlatArray", elementType, dimensions, 2);
            final Object sortAction = callback(method.getParameterTypes()[1], values -> {
                final Object flat = values[0];
                if (flat instanceof boolean[] a) {
                    CommonUtil.sort(a);
                } else if (flat instanceof char[] a) {
                    java.util.Arrays.sort(a);
                } else if (flat instanceof byte[] a) {
                    java.util.Arrays.sort(a);
                } else if (flat instanceof short[] a) {
                    java.util.Arrays.sort(a);
                } else if (flat instanceof int[] a) {
                    java.util.Arrays.sort(a);
                } else if (flat instanceof long[] a) {
                    java.util.Arrays.sort(a);
                } else if (flat instanceof float[] a) {
                    java.util.Arrays.sort(a);
                } else if (flat instanceof double[] a) {
                    java.util.Arrays.sort(a);
                }
                return null;
            });

            invokeArrayMethod(method, input, sortAction);

            final Object expectedRow1 = elementType == boolean.class ? new boolean[] { false, false } : primitiveArray(elementType, 1, 2);
            final Object expectedRow2 = elementType == boolean.class ? new boolean[] { true, true } : primitiveArray(elementType, 3, 4);
            assertTrue(java.util.Objects.deepEquals(expectedRow1, row1));
            assertTrue(java.util.Objects.deepEquals(expectedRow2, row2));
            assertEquals(0, java.lang.reflect.Array.getLength(emptyRow));
            if (dimensions == 2) {
                assertNull(java.lang.reflect.Array.get(input, 1));
            } else {
                assertNull(java.lang.reflect.Array.get(java.lang.reflect.Array.get(input, 0), 1));
                assertNull(java.lang.reflect.Array.get(input, 1));
                assertEquals(0, java.lang.reflect.Array.getLength(java.lang.reflect.Array.get(input, 2)));
            }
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

        @ParameterizedTest
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#primitiveTypes")
        void largePlaneAfterSmallOnesReadsItsOwnValues(final Class<?> type) throws Throwable {
            // The first plane with 64 or more rows hands the rest of the cube to the shared
            // copy-back code, which must continue after the values used by the small planes.
            final Object first = primitiveArray(type, 0, 0);
            final Object second = primitiveArray(type, 0);
            final Object head = primitiveArray(type, 0, 0);
            final Object tail = primitiveArray(type, 0, 0);
            final Object last = primitiveArray(type, 1);
            final Object[] large = (Object[]) nestedArray(type, 2, new Object[64]);
            large[0] = head;
            large[63] = tail;
            final Object cube = nestedArray(type, 3, nestedArray(type, 2, first, second), null, large, nestedArray(type, 2, last));
            final var method = arrayMethod("mutateViaFlatArray", type, 3, 2);
            final Object action = callback(method.getParameterTypes()[1], args -> {
                // Even and odd values also tell the small and large planes apart for boolean.
                System.arraycopy(primitiveArray(type, 2, 4, 6, 1, 3, 5, 7, 8), 0, args[0], 0, 8);
                return null;
            });

            invokeArrayMethod(method, cube, action);

            assertTrue(java.util.Objects.deepEquals(primitiveArray(type, 2, 4), first));
            assertTrue(java.util.Objects.deepEquals(primitiveArray(type, 6), second));
            assertTrue(java.util.Objects.deepEquals(primitiveArray(type, 1, 3), head));
            assertTrue(java.util.Objects.deepEquals(primitiveArray(type, 5, 7), tail));
            assertTrue(java.util.Objects.deepEquals(primitiveArray(type, 8), last));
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
        void flatBooleanMutationPropagatesTheOriginalCheckedException() {
            final boolean[][] input = { { true, false }, { true } };
            final Exception failure = new Exception("Test exception");

            final Exception thrown = assertThrows(Exception.class, () -> Arrays.mutateViaFlatArray(input, flat -> {
                throw failure;
            }));
            assertSame(failure, thrown);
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
        void objectFlatMutationSkipsActionForNullOrEmptyOuterArrays() {
            final int[] calls = { 0 };
            ff.mutateViaFlatArray((Object[][]) null, flat -> calls[0]++);
            ff.mutateViaFlatArray(new Object[0][], flat -> calls[0]++);
            fff.mutateViaFlatArray((Object[][][]) null, flat -> calls[0]++);
            fff.mutateViaFlatArray(new Object[0][][], flat -> calls[0]++);
            assertEquals(0, calls[0]);
        }

        @Test
        void flatMutationInvokesActionForNonemptyOuterArraysWithoutElements() {
            final int[] calls = { 0 };
            final int[][] emptyIntRows = { null, {} };
            Arrays.mutateViaFlatArray(emptyIntRows, flat -> {
                assertEquals(0, flat.length);
                calls[0]++;
            });
            assertNull(emptyIntRows[0]);
            assertEquals(0, emptyIntRows[1].length);

            Arrays.mutateViaFlatArray(new int[][][] { null, { null, {} } }, flat -> {
                assertEquals(0, flat.length);
                calls[0]++;
            });

            final String[][] emptyStringRows = { null, {} };
            Arrays.ff.mutateViaFlatArray(emptyStringRows, flat -> {
                assertEquals(String[].class, flat.getClass());
                assertEquals(0, flat.length);
                calls[0]++;
            });
            assertNull(emptyStringRows[0]);
            assertEquals(0, emptyStringRows[1].length);

            Arrays.fff.mutateViaFlatArray(new String[][][] { null, { null, {} } }, flat -> {
                assertEquals(String[].class, flat.getClass());
                assertEquals(0, flat.length);
                calls[0]++;
            });
            assertEquals(4, calls[0]);
        }

        @Test
        void objectGridMutateViaFlatArraySortsAndPreservesMissingRows() {
            final Object[][] objects = { new Object[] { 3, 1 }, new Object[] { 2 } };
            ff.mutateViaFlatArray(objects, java.util.Arrays::sort);
            assertArrayEquals(new Object[] { 1, 2 }, objects[0]);
            assertArrayEquals(new Object[] { 3 }, objects[1]);

            final String[][] strings = { { "b", "a" } };
            ff.mutateViaFlatArray(strings, java.util.Arrays::sort);
            assertArrayEquals(new String[] { "a", "b" }, strings[0]);

            final Integer[][] array = { { 3, 1, 4 }, { 1, 5, 9 } };
            ff.mutateViaFlatArray(array, java.util.Arrays::sort);
            assertArrayEquals(new Integer[] { 1, 1, 3 }, array[0]);
            assertArrayEquals(new Integer[] { 4, 5, 9 }, array[1]);

            final Integer[][] withNullAndEmpty = { { 5, 3 }, null, {}, { 1, 4 } };
            ff.mutateViaFlatArray(withNullAndEmpty, java.util.Arrays::sort);
            assertArrayEquals(new Integer[] { 1, 3 }, withNullAndEmpty[0]);
            assertNull(withNullAndEmpty[1]);
            assertArrayEquals(new Integer[0], withNullAndEmpty[2]);
            assertArrayEquals(new Integer[] { 4, 5 }, withNullAndEmpty[3]);

            final Integer[][] scaled = { { 1, 2 }, { 3, 4 } };
            ff.mutateViaFlatArray(scaled, arr -> {
                for (int i = 0; i < arr.length; i++) {
                    arr[i] = arr[i] * 10;
                }
            });
            assertArrayEquals(new Integer[] { 10, 20 }, scaled[0]);
            assertArrayEquals(new Integer[] { 30, 40 }, scaled[1]);
        }

        @Test
        void objectCubeMutateViaFlatArraySortsAndPreservesMissingPlanes() {
            final Integer[][][] sorted = { { { 5, 2 } }, { { 9, 1 } }, { { 3, 7 } } };
            fff.mutateViaFlatArray(sorted, java.util.Arrays::sort);
            assertArrayEquals(new Integer[] { 1, 2 }, sorted[0][0]);
            assertArrayEquals(new Integer[] { 3, 5 }, sorted[1][0]);
            assertArrayEquals(new Integer[] { 7, 9 }, sorted[2][0]);

            final Integer[][][] reversed = { { { 1, 2 } }, { { 3, 4 } } };
            fff.mutateViaFlatArray(reversed, flat -> {
                for (int i = 0; i < flat.length / 2; i++) {
                    final Integer temp = flat[i];
                    flat[i] = flat[flat.length - 1 - i];
                    flat[flat.length - 1 - i] = temp;
                }
            });
            assertArrayEquals(new Integer[] { 4, 3 }, reversed[0][0]);
            assertArrayEquals(new Integer[] { 2, 1 }, reversed[1][0]);

            final Integer[][][] mixed = { { { 1, 2 } }, null, { {} }, { { 3, 4 } } };
            fff.mutateViaFlatArray(mixed, flat -> {
                for (int i = 0; i < flat.length; i++) {
                    flat[i] = flat[i] * 10;
                }
            });
            assertArrayEquals(new Integer[] { 10, 20 }, mixed[0][0]);
            assertNull(mixed[1]);
            assertEquals(0, mixed[2][0].length);
            assertArrayEquals(new Integer[] { 30, 40 }, mixed[3][0]);
        }

        @Test
        void objectGridStoreFailureLeavesEarlierRowsModified() {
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
        void objectGridStoreFailureAlsoPartiallyUpdatesTheFailingRow() {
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
        void objectCubeStoreFailureThrowsForNarrowerRowType() {
            final Object[][][] a = { { new String[] { "p", "q" } } };

            assertThrows(ArrayStoreException.class, () -> Arrays.fff.mutateViaFlatArray(a, flat -> flat[0] = Integer.valueOf(9)));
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
        void objectFlatMutationPreservesArrayValuedElementTypes() {
            final int[] value = { 1, 2 };
            final int[][][] grid = { { value }, null, {} };
            final int[][][][] cube = { grid, null };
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
        void objectFlatMutationReportsRowsGrownByTheCallback() {
            final String[][][] cube = { { { "a" }, { "b" } } };

            assertThrows(IndexOutOfBoundsException.class, () -> Arrays.fff.mutateViaFlatArray(cube, flat -> {
                flat[0] = "updated";
                cube[0][1] = new String[2];
            }));
            assertArrayEquals(new String[] { "updated" }, cube[0][0]);
            assertArrayEquals(new String[2], cube[0][1]);
        }

        @ParameterizedTest(name = "{0}: 3-element copyBackRows, grown length-2 row, and 1/2-plane 3D fast paths")
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#primitiveTypes")
        void primitiveFlatMutationCoversMultiElementRowsGrownRowsAndSmallCubePaths(final Class<?> type) throws Throwable {
            final java.lang.reflect.Method mutate2D = arrayMethod("mutateViaFlatArray", type, 2, 2);
            final java.lang.reflect.Method mutate3D = arrayMethod("mutateViaFlatArray", type, 3, 2);
            final Object nop2D = callback(mutate2D.getParameterTypes()[1], args -> null);
            final Object nop3D = callback(mutate3D.getParameterTypes()[1], args -> null);

            // 3-element row hits the System.arraycopy branch in copyBackRows
            final Object threeElementRow = primitiveArray(type, 1, 2, 3);
            final Object gridWithThree = nestedArray(type, 2, threeElementRow);
            final Object updateThree = callback(mutate2D.getParameterTypes()[1], args -> {
                java.lang.reflect.Array.set(args[0], 0, primitiveValue(type, 4));
                java.lang.reflect.Array.set(args[0], 2, primitiveValue(type, 5));
                return null;
            });
            invokeArrayMethod(mutate2D, gridWithThree, updateThree);
            assertTrue(java.util.Objects.deepEquals(primitiveArray(type, 4, 2, 5), threeElementRow));

            // Growing a 1-element row to length 2 during action hits rowLen == 2 && source.length - offset < 2
            final Object grownGrid = nestedArray(type, 2, primitiveArray(type, 1));
            final Object replacement = primitiveArray(type, 7, 8);
            final Object growAction = callback(mutate2D.getParameterTypes()[1], args -> {
                java.lang.reflect.Array.set(grownGrid, 0, replacement);
                return null;
            });
            assertThrows(IndexOutOfBoundsException.class, () -> invokeArrayMethod(mutate2D, grownGrid, growAction));
            assertTrue(java.util.Objects.deepEquals(primitiveArray(type, 7, 8), replacement));

            // 3D len == 1 fast path: null plane, empty plane, populated plane
            invokeArrayMethod(mutate3D, nestedArray(type, 3, (Object) null), nop3D);
            invokeArrayMethod(mutate3D, nestedArray(type, 3, nestedArray(type, 2)), nop3D);
            final Object singlePlaneRow = primitiveArray(type, 1, 2, 3);
            final Object singlePlaneCube = nestedArray(type, 3, nestedArray(type, 2, singlePlaneRow));
            final Object updateSinglePlane = callback(mutate3D.getParameterTypes()[1], args -> {
                java.lang.reflect.Array.set(args[0], 1, primitiveValue(type, 6));
                return null;
            });
            invokeArrayMethod(mutate3D, singlePlaneCube, updateSinglePlane);
            assertTrue(java.util.Objects.deepEquals(primitiveArray(type, 1, 6, 3), singlePlaneRow));

            // 3D len == 2 fast path: null and empty planes in either slot
            final Object emptyPlane = nestedArray(type, 2);
            final Object populatedPlane = nestedArray(type, 2, primitiveArray(type, 1));
            invokeArrayMethod(mutate3D, nestedArray(type, 3, null, populatedPlane), nop3D);
            invokeArrayMethod(mutate3D, nestedArray(type, 3, emptyPlane, populatedPlane), nop3D);
            invokeArrayMethod(mutate3D, nestedArray(type, 3, populatedPlane, null), nop3D);
            invokeArrayMethod(mutate3D, nestedArray(type, 3, populatedPlane, emptyPlane), nop3D);
        }

        @Test
        void objectFlatMutationCoversTwoElementRowsGrownRowsAndSmallCubePaths() {
            // Length-2 row + empty row in Object copyBackRows
            final String[][] grid = { {}, { "a", "b" } };
            Arrays.ff.mutateViaFlatArray(grid, flat -> {
                flat[0] = "x";
                flat[1] = "y";
            });
            assertArrayEquals(new String[][] { {}, { "x", "y" } }, grid);

            // 3D len == 1, len == 2, and len >= 3 with null and empty planes
            Arrays.fff.mutateViaFlatArray(new String[][][] { null }, flat -> assertEquals(0, flat.length));
            Arrays.fff.mutateViaFlatArray(new String[][][] { new String[0][] }, flat -> assertEquals(0, flat.length));
            final String[][][] singlePlane = { { { "p", "q" } } };
            Arrays.fff.mutateViaFlatArray(singlePlane, flat -> flat[1] = "r");
            assertArrayEquals(new String[][][] { { { "p", "r" } } }, singlePlane);

            Arrays.fff.mutateViaFlatArray(new String[][][] { null, { { "a" } } }, flat -> flat[0] = "b");
            Arrays.fff.mutateViaFlatArray(new String[][][] { new String[0][], { { "a" } } }, flat -> flat[0] = "b");
            Arrays.fff.mutateViaFlatArray(new String[][][] { { { "a" } }, null }, flat -> flat[0] = "b");
            Arrays.fff.mutateViaFlatArray(new String[][][] { { { "a" } }, new String[0][] }, flat -> flat[0] = "b");
            final String[][][] threePlanes = { null, new String[0][], { { "a", "b" } } };
            Arrays.fff.mutateViaFlatArray(threePlanes, flat -> flat[0] = "z");
            assertArrayEquals(new String[] { "z", "b" }, threePlanes[2][0]);

            // Large 4096-row repeated Object[][][] plane activates SparseRows and mayAliasPlanes,
            // exercising copyBackRows(Object[][], Object[], int, SparseRows): empty row, length-2 row, and grown length-2 row.
            final Object[][] largePlane = new Object[4096][];
            largePlane[0] = new Object[0];
            largePlane[1] = new Object[] { "a", "b" };
            final Object[][][] largeCube = { largePlane, { { "c" } }, largePlane };
            Arrays.fff.mutateViaFlatArray(largeCube, flat -> {
                flat[3] = "x";
                flat[4] = "y";
            });
            assertArrayEquals(new Object[] { "x", "y" }, largePlane[1]);

            final Object[][] growPlane = new Object[4096][];
            growPlane[0] = new Object[] { "only" };
            final Object[] grownRow = { "k1", "k2" };
            final Object[][][] growCube = { growPlane, null, growPlane };
            assertThrows(IndexOutOfBoundsException.class, () -> Arrays.fff.mutateViaFlatArray(growCube, flat -> {
                flat[0] = "v0";
                flat[1] = "v1";
                growPlane[0] = grownRow;
            }));
            // Visit 1 wrote {"v0", "v1"} into grownRow; visit 2 fails atomically because remaining length is 0 < 2.
            assertArrayEquals(new Object[] { "v0", "v1" }, grownRow);
        }
    }
}
