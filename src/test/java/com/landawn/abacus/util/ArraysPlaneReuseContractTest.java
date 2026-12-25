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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import com.landawn.abacus.util.Arrays.fff;

/** Repeated planes during flat-array sizing, copying and mutation write-back. */
class ArraysPlaneReuseContractTest {

    @Nested
    class FlattenPlanesFromTests {

        @Test
        void smallPlanesCanReuseSpareRotatingSlotsAfterALargePrefix() {
            final int[][][] cube = new int[64 + 8 * 32][][];
            final int[][][] cycle = new int[8][][];
            java.util.Arrays.setAll(cycle, i -> new int[i == 0 ? 4096 : 2048][]);
            java.util.Arrays.setAll(cube, i -> i < 64 ? new int[4096][] : cycle[i % cycle.length]);

            final int[] scans = { 0 };
            assertEquals(0, flattenedLength(cube, plane -> {
                scans[0]++;
                return Math.toIntExact(Arrays.totalElementCount(plane));
            }));
            assertEquals(64 + cycle.length, scans[0]);
        }

        @ParameterizedTest
        @CsvSource({ "64, 64", "4096, 4096", "64, 1024", "4096, 65536" })
        void fullCacheAdmitsAPlaneReusedBeforeAnyCurrentCandidate(final int rows, final int candidateRows) {
            final int[][] hot = new int[rows][];
            hot[rows - 1] = new int[] { 1 };
            final int[][] gap = new int[1][];
            final int visits = 32;
            final int[][][] cube = new int[72 + 2 * visits + 8][][];
            for (int i = 0; i < 72; i++) {
                cube[i] = new int[i < 64 ? 4096 : candidateRows][];
            }
            for (int i = 72; i < 72 + 2 * visits; i += 2) {
                cube[i] = hot;
                cube[i + 1] = gap;
            }
            // Every eviction candidate appears in the lookahead window, but only
            // after all 32 visits to the new plane. Those visits justify displacing
            // even a candidate with 16 times as many rows.
            System.arraycopy(cube, 64, cube, cube.length - 8, 8);
            assertSharedPlaneScannedOnce(cube, hot, visits);
        }

        @ParameterizedTest
        @CsvSource({ "4095, 64", "2048, 128" })
        void aShorterReuseDistanceDoesNotEvictAMuchMoreExpensivePlane(final int wideRows, final int shortRows) {
            // Only one slot remains. Each pair of short scans costs less than
            // scanning the wider plane once, even though the short plane repeats first.
            final int[][] wide = new int[wideRows][];
            wide[wideRows - 1] = new int[] { 1 };
            final int[][] narrow = new int[shortRows][];
            final int[][] gap = new int[1][];
            final int cycles = 128;
            final int[][][] cube = new int[72 + 4 * cycles][][];
            for (int i = 0; i < 71; i++) {
                cube[i] = new int[4096][];
            }
            cube[71] = wide;
            for (int i = 72; i < cube.length; i += 4) {
                cube[i] = narrow;
                cube[i + 1] = gap;
                cube[i + 2] = narrow;
                cube[i + 3] = wide;
            }
            assertSharedPlaneScannedOnce(cube, wide, cycles + 1);
        }

        @Test
        void largerOneOffPlanesDoNotDisplaceARecurringShortPlane() {
            final int[][] shared = new int[64][];
            shared[63] = new int[] { 1 };
            final int visits = 16;
            final int[][][] cube = new int[71 + visits * 2][][];
            // Only one slot is available. A larger plane that never recurs
            // cannot save a scan, regardless of the size of the cached plane.
            java.util.Arrays.setAll(cube, i -> i < 71 ? new int[4096][] : (i % 2 == 1 ? shared : new int[4095][]));
            assertSharedPlaneScannedOnce(cube, shared, visits);
        }

        @ParameterizedTest
        @ValueSource(ints = { 4096, 4098 })
        void alternatingUniquePlanesDoNotHideASharedSmallPlane(final int length) {
            // Moving the middle of the sample by one slot must not change the scan count.
            final int[][] shared = new int[2048][];
            shared[shared.length - 1] = new int[] { 7 };
            final int[][][] cube = new int[length][][];
            java.util.Arrays.setAll(cube, i -> i % 2 == 0 ? new int[64][] : shared);
            assertSharedPlaneScannedOnce(cube, shared, length / 2);
        }

        @Test
        void sampleFindsASmallPlaneAfterNullEmptyAndMixedSizePlanes() {
            final int[][] shared = new int[4095][];
            shared[shared.length - 1] = new int[] { 7 };
            final int[][][] cube = new int[73][][];
            cube[1] = new int[0][];
            cube[2] = new int[63][];
            cube[3] = new int[4096][];
            cube[4] = new int[64][];
            // Keep the three visits nonconsecutive so the previous-plane shortcut cannot help.
            cube[68] = shared;
            cube[69] = new int[1][];
            cube[70] = shared;
            cube[71] = new int[1][];
            cube[72] = shared;
            assertSharedPlaneScannedOnce(cube, shared, 3);
        }

        @ParameterizedTest
        @CsvSource({ "64, 9", "65, 8", "71, 2" })
        void smallCyclesOneOverCapacityKeepUsingTheAvailableSlots(final int largePrefix, final int cycle) {
            // The cycle exceeds the spare capacity by one. Evicting the next plane
            // on every miss would force a full scan on every visit.
            final int visits = 128;
            final int[][][] small = new int[cycle][64][];
            for (int i = 0; i < cycle; i++) {
                small[i][0] = new int[] { i };
            }
            final int[][][] cube = new int[largePrefix + visits * cycle][][];
            java.util.Arrays.setAll(cube, i -> i < largePrefix ? new int[4096][] : small[(i - largePrefix) % cycle]);

            final int[] scans = { 0 };
            assertEquals(visits * cycle, flattenedLength(cube, plane -> {
                if (plane.length == 64) {
                    scans[0]++;
                }
                return Math.toIntExact(Arrays.totalElementCount(plane));
            }));
            final int[] fullCopies = { 0 };
            copyBackPlanes(cube, new int[visits * cycle], (rows, source, offset) -> {
                if (rows.length == 64) {
                    fullCopies[0]++;
                }
                return offset + Math.toIntExact(Arrays.totalElementCount(rows));
            });
            assertEquals(cycle - 1 + visits, scans[0]);
            assertEquals(cycle - 1 + visits, fullCopies[0]);
        }
    }

    @Nested
    class CopyBackPlanesTests {

        @ParameterizedTest
        @CsvSource({ "2, 2, 2", "72, 3, 1", "73, 2, 2", "73, 4, 2" })
        void sparseRowsAreReusedEvenBeyondTheLookaheadWindow(final int distance, final int visits, final int fullCopies) {
            final int[][] plane = new int[4096][];
            plane[23] = new int[] { 7 };
            final int[][] gap = new int[1][];
            final int[][][] cube = new int[visits * distance][][];
            java.util.Arrays.setAll(cube, i -> i % distance == 0 ? plane : gap);

            final List<int[][]> copies = new ArrayList<>();
            copyBackPlanes(cube, new int[visits], (rows, source, offset) -> {
                if (rows == gap) {
                    return offset;
                }
                copies.add(rows);
                return offset + 1;
            });

            assertEquals(visits, copies.size());
            for (int i = 0; i < fullCopies; i++) {
                assertSame(plane, copies.get(i));
            }
            for (int i = fullCopies; i < visits; i++) {
                assertSame(copies.get(fullCopies), copies.get(i));
                assertEquals(1, copies.get(i).length);
                assertSame(plane[23], copies.get(i)[0]);
            }
        }

        @ParameterizedTest
        @CsvSource({ "32768, 1", "32769, 3" })
        void largePlaneUsesOnlyTheRemainingCopyBackBudget(final int populated, final int expectedFullVisits) {
            // Thirty-two planes can use the small-plane allowance. The next one must
            // leave the remaining 32,768 slots available for a larger plane.
            final int distinct = 33;
            // A third pass ensures each compacted array can actually be reused.
            final int[][][] cube = new int[3 * distinct + 5][][];
            for (int i = 0; i < distinct; i++) {
                final int[][] small = new int[2048][];
                java.util.Arrays.fill(small, 0, 1024, new int[] { i });
                cube[i] = small;
                cube[distinct + i] = small;
                cube[2 * distinct + i] = small;
            }
            final int[][] large = new int[1 << 17][];
            java.util.Arrays.fill(large, 0, populated, new int[] { -1 });
            for (int i = 3 * distinct; i < cube.length; i++) {
                cube[i] = (i - 3 * distinct) % 2 == 0 ? large : new int[1][];
            }

            final int[] compactedSmallRows = { 0 };
            final int[] fullVisits = { 0 };
            copyBackPlanes(cube, new int[3 * distinct * 1024 + 3 * populated], (rows, source, offset) -> {
                if (rows.length == 1024) {
                    compactedSmallRows[0] += rows.length;
                } else if (rows == large) {
                    fullVisits[0]++;
                }
                return offset + Math.toIntExact(Arrays.totalElementCount(rows));
            });
            assertEquals(2 * 32768, compactedSmallRows[0]);
            assertEquals(expectedFullVisits, fullVisits[0]);
        }

        @ParameterizedTest
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#printableTypes")
        void onlyPrimitiveCopiesWithACompleteOverwriteSkipTheMiddleVisit(final Class<?> type) {
            // Integer uses the supplied copier, avoiding the special path for rows that can alias planes.
            final Class<?> elementType = type.isPrimitive() ? type : Integer.class;
            final Object plane = nestedArray(elementType, 2, primitiveArray(elementType, 0), primitiveArray(elementType, 0, 0));
            final Object[][] cube = (Object[][]) nestedArray(elementType, 3, plane, plane, plane);
            final List<Integer> offsets = new ArrayList<>();
            final Arrays.PlaneCopier<Object> copier = (rows, source, offset) -> {
                offsets.add(offset);
                for (final Object row : rows) {
                    final int length = java.lang.reflect.Array.getLength(row);
                    System.arraycopy(source, offset, row, 0, length);
                    offset += length;
                }
                return offset;
            };

            // Six values remain after the first copy. The next two visits fit exactly.
            copyBackPlanes(cube, java.lang.reflect.Array.newInstance(elementType, 9), copier);
            assertEquals(type.isPrimitive() ? List.of(0, 6) : List.of(0, 3, 6), offsets);

            // A longer run can skip more than one complete intermediate copy.
            offsets.clear();
            final Object[][] fourVisits = (Object[][]) nestedArray(elementType, 3, plane, plane, plane, plane);
            copyBackPlanes(fourVisits, java.lang.reflect.Array.newInstance(elementType, 12), copier);
            assertEquals(type.isPrimitive() ? List.of(0, 9) : List.of(0, 3, 6, 9), offsets);

            // One fewer value makes the last visit fail. The middle copy must have run.
            offsets.clear();
            assertThrows(IndexOutOfBoundsException.class, () -> copyBackPlanes(cube, java.lang.reflect.Array.newInstance(elementType, 8), copier));
            assertEquals(List.of(0, 3, 6), offsets);
        }

        @ParameterizedTest
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#printableTypes")
        void compactedPlanesSkipDistinctEmptyRowsAndRetainAliasesInOrder(final Class<?> type) {
            // Integer rows use the ordinary reference copier, so we can inspect the same
            // compact representation for all nine array types.
            final Class<?> elementType = type.isPrimitive() ? type : Integer.class;
            final Object[] plane = (Object[]) java.lang.reflect.Array.newInstance(elementType, 4096, 0);
            final Object first = primitiveArray(elementType, 1);
            final Object shared = primitiveArray(elementType, 2);
            final Object last = primitiveArray(elementType, 3);
            // Leave gaps of seven, eight and nine empty rows between the first rows with values.
            // The neighboring rows and aliases must survive the counting and copying passes in order.
            plane[0] = first;
            plane[8] = shared;
            plane[17] = first;
            plane[27] = shared;
            plane[28] = last;
            plane[456] = null;
            plane[789] = shared;
            plane[plane.length - 1] = last;
            final Object[] expected = { first, shared, first, shared, last, shared, last };
            final Object separator = nestedArray(elementType, 2, (Object) null);
            final Object[][] cube = (Object[][]) nestedArray(elementType, 3, plane, separator, plane, separator, plane);

            final List<Object[]> copies = new ArrayList<>();
            copyBackPlanes(cube, java.lang.reflect.Array.newInstance(elementType, expected.length * 3), (rows, source, offset) -> {
                if (rows == separator) {
                    return offset;
                }
                copies.add(rows);
                return offset + expected.length;
            });

            assertEquals(3, copies.size());
            assertSame(plane, copies.get(0));
            final Object[] compact = copies.get(1);
            assertSame(plane.getClass(), compact.getClass());
            assertEquals(expected.length, compact.length);
            for (int i = 0; i < expected.length; i++) {
                assertSame(expected[i], compact[i]);
            }
            assertSame(compact, copies.get(2));
        }
    }

    @Nested
    class MutateViaFlatArrayPlaneReuseTests {

        @ParameterizedTest
        @CsvSource({ "64, 0, 64", "64, 0, 4096", "1, 63, 4096", "0, 64, 64", "0, 72, 64", "72, 72, 64" })
        void mixedSizeCyclesKeepLargePlanesCached(final int smallPrefixPlanes, final int largePrefixPlanes, final int interveningRows) {
            final int prefix = smallPrefixPlanes + largePrefixPlanes;
            final int visits = 512;
            final int[][] large = new int[1 << 19][];
            large[large.length - 1] = new int[] { 9 };
            final int[][][] cycle = new int[9][][];
            for (int i = 0; i < cycle.length - 1; i++) {
                cycle[i] = new int[interveningRows][];
                cycle[i][i] = new int[] { i + 1 };
            }
            cycle[cycle.length - 1] = large;

            // A nine-plane cycle exceeds the eight rotating slots. Large planes must be able
            // to reclaim retained slots, and small planes must never displace a large one.
            final int[][][] cube = new int[prefix + visits * cycle.length][][];
            for (int i = 0; i < prefix; i++) {
                cube[i] = new int[i < smallPrefixPlanes ? 64 : 4096][];
            }
            for (int i = prefix; i < cube.length; i += cycle.length) {
                System.arraycopy(cycle, 0, cube, i, cycle.length);
            }

            final int[] scans = { 0 };
            assertEquals(visits * cycle.length, flattenedLength(cube, plane -> {
                if (plane == large) {
                    scans[0]++;
                }
                return Math.toIntExact(Arrays.totalElementCount(plane));
            }));
            assertEquals(1, scans[0]);

            Arrays.mutateViaFlatArray(cube, flat -> {
                assertEquals(visits * cycle.length, flat.length);
                for (int i = 0; i < flat.length; i++) {
                    assertEquals(i % cycle.length + 1, flat[i]);
                    flat[i] = i;
                }
                assertPlaneCompactedOnRepeat(cube, flat, large, visits);
            });
            for (int i = 0; i < cycle.length - 1; i++) {
                assertEquals((visits - 1) * cycle.length + i, cycle[i][i][0]);
            }
            assertEquals(visits * cycle.length - 1, large[large.length - 1][0]);
        }

        @ParameterizedTest
        @ValueSource(ints = { 4096, 32768 })
        void largePlaneCycleJustBeyondTheRotatingCapacityStillReusesScans(final int lastPlaneRows) {
            // A one-time prefix occupies the 64 retained slots. Naive rotation through the
            // remaining eight slots would evict the very next plane on every visit.
            final int prefix = 64;
            final int visits = 32;
            final int[][][] cycle = new int[9][][];
            for (int i = 0; i < cycle.length; i++) {
                cycle[i] = new int[i == cycle.length - 1 ? lastPlaneRows : 4096][];
                cycle[i][0] = new int[] { i };
            }
            final int[][][] cube = new int[prefix + visits * cycle.length][][];
            java.util.Arrays.setAll(cube, i -> i < prefix ? new int[4096][] : cycle[(i - prefix) % cycle.length]);

            final int[] rowsScanned = { 0 };
            final int[] rowsCopied = { 0 };
            assertEquals(visits * cycle.length, flattenedLength(cube, plane -> {
                if (plane[0] != null) {
                    rowsScanned[0] += plane.length;
                }
                return Math.toIntExact(Arrays.totalElementCount(plane));
            }));
            copyBackPlanes(cube, new int[visits * cycle.length], (rows, source, offset) -> {
                if (rows.length > 1 && rows[0] != null) {
                    rowsCopied[0] += rows.length;
                }
                return offset + Math.toIntExact(Arrays.totalElementCount(rows));
            });
            // After the first pass, allow one 4096-row miss per cycle. Counting rows
            // also catches repeatedly missing the largest plane while caching smaller ones.
            final int budget = (cycle.length - 1 + visits - 1) * 4096 + lastPlaneRows;
            assertTrue(rowsScanned[0] <= budget, "Rows scanned while counting: " + rowsScanned[0]);
            assertTrue(rowsCopied[0] <= budget, "Rows scanned during copy-back: " + rowsCopied[0]);

            Arrays.mutateViaFlatArray(cube, flat -> {
                assertEquals(visits * cycle.length, flat.length);
                for (int i = 0; i < flat.length; i++) {
                    assertEquals(i % cycle.length, flat[i]);
                    flat[i] = i;
                }
            });
            for (int i = 0; i < cycle.length; i++) {
                assertEquals((visits - 1) * cycle.length + i, cycle[i][0][0]);
            }
        }

        @ParameterizedTest
        @CsvSource({ "64, 8", "64, 9", "72, 16", "80, 32" })
        void recurringSmallPlanesDisplaceOneTimeSmallPlanes(final int prefix, final int cycle) {
            // Pinning the first 64 small planes would leave only eight slots for the cycle.
            assertSmallPlaneCycle(prefix, cycle, 1024 * cycle);
        }

        @ParameterizedTest
        @ValueSource(ints = { 63, 64, 65, 72 })
        void sampleDetectsCyclesUpToTheFullCacheCapacity(final int cycle) {
            // A cycle filling all 72 slots first repeats at position 73.
            assertSmallPlaneCycle(0, cycle, 100 * cycle);
        }

        @ParameterizedTest
        @CsvSource({ "1, 63", "500, 500" })
        void aUniquePlaneAtTheStartOfTheSampleDoesNotHideLaterRepeats(final int prefix, final int visits) {
            assertSmallPlaneCycle(prefix, 2, visits);
        }

        @Test
        void smallerPlanesLeaveCopyBackSpaceForALargeSparsePlane() {
            final int distinct = 64;
            final int populated = 1024;
            final int visits = 512;
            final int[][][] cube = new int[2 * (distinct + visits)][][];
            // The second pass could spend all 65,536 references before the large plane appears.
            for (int i = 0; i < distinct; i++) {
                final int[][] plane = new int[2 * populated][];
                java.util.Arrays.fill(plane, 0, populated, new int[] { i });
                cube[i] = plane;
                cube[distinct + i] = plane;
            }
            final int[][] large = new int[1 << 19][];
            large[large.length - 1] = new int[] { -1 };
            final int[][] separator = new int[1][];
            for (int i = 2 * distinct; i < cube.length; i += 2) {
                cube[i] = separator;
                cube[i + 1] = large;
            }

            final int prefix = 2 * distinct * populated;
            Arrays.mutateViaFlatArray(cube, flat -> {
                assertEquals(prefix + visits, flat.length);
                assertPlaneCompactedOnRepeat(cube, flat, large, visits);
                java.util.Arrays.setAll(flat, i -> i);
            });
            assertEquals(prefix - 1, cube[distinct - 1][0][0]);
            assertEquals(prefix + visits - 1, large[large.length - 1][0]);
        }

        @Test
        void twoVisitPlanesDoNotSpendTheCopyBackBudgetBeforeAFrequentRepeat() {
            // The two groups would each consume 32,768 references on their final visit.
            final int distinct = 32;
            final int visits = 512;
            final int[][][] cube = new int[2 * distinct + 4 + 2 * visits][][];
            for (int i = 0; i < distinct; i++) {
                final int[][] small = new int[2048][];
                java.util.Arrays.fill(small, 0, 1024, new int[] { i });
                cube[i] = small;
                cube[distinct + i] = small;
            }
            final int[][] pair = new int[65536][];
            java.util.Arrays.fill(pair, 0, 32768, new int[] { -1 });
            final int[][] separator = new int[1][];
            final int[][] large = new int[1 << 19][];
            large[large.length - 1] = new int[] { -2 };
            for (int i = 2 * distinct; i < cube.length; i += 2) {
                cube[i] = i < 2 * distinct + 4 ? pair : large;
                cube[i + 1] = separator;
            }

            final int prefix = 2 * (distinct * 1024 + 32768);
            Arrays.mutateViaFlatArray(cube, flat -> {
                assertEquals(prefix + visits, flat.length);
                assertPlaneCompactedOnRepeat(cube, flat, large, visits);
                java.util.Arrays.setAll(flat, i -> i);
            });
            assertEquals(2 * distinct * 1024 - 1, cube[distinct - 1][0][0]);
            assertEquals(prefix - 1, pair[0][0]);
            assertEquals(prefix + visits - 1, large[large.length - 1][0]);
        }

        @Test
        void consecutivePlaneCopyBackFitsInABoundedHeap() throws IOException, InterruptedException {
            // Isolate the heap limit from the test runner. The inputs and flat array fit in 110 MiB,
            // but an extra array of eight million row references would exhaust the heap during write-back.
            ArrayTestSupport.runWithHeapLimit(RepeatedPlaneCopy.class, 110);
        }

        @Test
        void repeatedSparsePlanesCanHaveBillionsOfLogicalRows() {
            final int[][] plane = new int[1 << 16][];
            final int[][][] cube = new int[1 << 16][][];
            java.util.Arrays.fill(cube, plane);
            Arrays.mutateViaFlatArray(cube, flat -> assertEquals(0, flat.length));

            plane[plane.length - 1] = new int[] { 1 };
            Arrays.mutateViaFlatArray(cube, flat -> {
                assertEquals(cube.length, flat.length);
                flat[flat.length - 1] = 42;
            });
            assertEquals(42, plane[plane.length - 1][0]);
        }

        @Test
        void repeatedLargePlanesKeepCopyOrderAcrossGapsAndTrailingPairs() {
            final int[][] first = new int[4096][];
            final int[][] second = new int[first.length][];
            final int[][] third = new int[first.length][];
            first[0] = new int[] { 1 };
            second[second.length - 1] = new int[] { 2 };
            third[1] = new int[] { 3 };
            final int[][][] cube = { first, first, null, {}, first, second, second, third, third, null, {} };

            Arrays.mutateViaFlatArray(cube, flat -> {
                assertArrayEquals(new int[] { 1, 1, 1, 2, 2, 3, 3 }, flat);
                java.util.Arrays.setAll(flat, i -> 10 + i);
            });

            assertEquals(12, first[0][0]);
            assertEquals(14, second[second.length - 1][0]);
            assertEquals(16, third[1][0]);
        }

        @Test
        void finalVisitToFirstSparsePlaneSkipsEmptyRowsAndWinsSharedWrites() {
            final int[] shared = { 1 };
            final int[][] first = new int[4096][];
            first[0] = new int[0];
            first[1] = shared;
            first[first.length - 1] = new int[] { 2 };
            final int[][] other = new int[first.length][];
            other[0] = shared;
            other[1] = new int[] { 3 };
            final int[][][] cube = { first, { { 4 } }, first, other, first };

            Arrays.mutateViaFlatArray(cube, flat -> {
                assertArrayEquals(new int[] { 1, 2, 4, 1, 2, 1, 3, 1, 2 }, flat);
                java.util.Arrays.setAll(flat, i -> 10 + i);
            });

            assertEquals(12, cube[1][0][0]);
            assertEquals(16, other[1][0]);
            assertEquals(17, shared[0]);
            assertEquals(18, first[first.length - 1][0]);
        }

        @Test
        void interleavedSparsePlanesKeepDistinctFlatRangesAndUseTheCurrentRows() {
            final int[][] left = new int[1 << 16][];
            final int[][] right = new int[left.length][];
            final int[] shared = { 10 };
            left[0] = shared;
            left[left.length - 1] = new int[] { 11 };
            right[1] = shared;
            // A prefix of distinct empty planes fills the cache. The suffix evicts both
            // repeated planes before flattening starts copying their four billion row slots.
            final int distinct = 80;
            final int visits = 1 << 16;
            final int[][][] cube = new int[distinct + visits + distinct][][];
            for (int i = 0; i < distinct; i++) {
                cube[i] = new int[4096][];
                cube[cube.length - 1 - i] = cube[i];
            }
            for (int i = 0; i < visits; i += 2) {
                cube[distinct + i] = left;
                cube[distinct + i + 1] = right;
            }

            final int end = 3 * visits / 2;
            Arrays.mutateViaFlatArray(cube, flat -> {
                assertEquals(end, flat.length);
                for (int i = 0; i < flat.length; i++) {
                    assertEquals(i % 3 == 1 ? 11 : 10, flat[i]);
                    flat[i] = i;
                }
                // The action redirects one of the two shared destinations before copy-back.
                right[1] = new int[1];
            });

            assertEquals(end - 3, shared[0]);
            assertEquals(end - 2, left[left.length - 1][0]);
            assertEquals(end - 1, right[1][0]);
        }

        @Test
        void sparsePlaneCanRepeatConsecutivelyAfterAnInterveningPlane() {
            // A plane with more than 1,024 populated rows can now share the total row budget.
            final int count = 1025;
            final int[][] large = new int[8192][];
            for (int i = 0; i < count; i++) {
                large[i * 7] = new int[] { i };
            }

            final int[][] separator = { { -1 } };
            final int[][][] cube = { separator, large, separator, large, large, large };
            Arrays.mutateViaFlatArray(cube, flat -> {
                assertEquals(2 + 4 * count, flat.length);
                assertEquals(-1, flat[0]);
                assertEquals(-1, flat[count + 1]);
                java.util.Arrays.setAll(flat, i -> i);
            });

            assertEquals(count + 1, separator[0][0]);
            for (int i = 0; i < count; i++) {
                assertEquals(2 + 3 * count + i, large[i * 7][0]);
            }
        }

        @Test
        void twoLargePlanesCopyBackToTheRowsPresentAfterTheAction() {
            final int[][] first = new int[4096][];
            final int[][] second = new int[4096][];
            first[0] = new int[] { 1 };
            second[second.length - 1] = new int[] { 2, 3 };
            final int[][][] cube = { first, second };

            Arrays.mutateViaFlatArray(cube, flat -> {
                assertArrayEquals(new int[] { 1, 2, 3 }, flat);
                cube[0] = second;
                cube[1] = first;
            });

            assertArrayEquals(new int[] { 1, 2 }, second[second.length - 1]);
            assertArrayEquals(new int[] { 3 }, first[0]);
        }

        @Test
        void writesReachBothRetainedAndEvictedPlanesOnEveryPass() {
            // Revisit more planes than the cache holds in reverse order to ensure that
            // evicting a plane cannot change the winner for a shared destination.
            final int distinct = 80;
            final Integer[][][] cube = new Integer[2 * distinct][][];
            final Integer[] shared = { -1 };
            for (int i = 0; i < distinct; i++) {
                final Integer[][] plane = new Integer[4096][];
                plane[i] = new Integer[] { i };
                plane[plane.length - 1] = shared;
                cube[i] = plane;
                cube[cube.length - 1 - i] = plane;
            }

            fff.mutateViaFlatArray(cube, flat -> {
                assertEquals(4 * distinct, flat.length);
                for (int i = 0; i < cube.length; i++) {
                    assertEquals(Math.min(i, cube.length - 1 - i), flat[2 * i]);
                    assertEquals(-1, flat[2 * i + 1]);
                }
                java.util.Arrays.setAll(flat, i -> i);
            });

            for (int i = 0; i < distinct; i++) {
                assertEquals(2 * (cube.length - 1 - i), cube[i][i][0]);
            }
            assertEquals(4 * distinct - 1, shared[0]);
        }

        @Test
        void interleavedPlanesStillCopyBackInOrderWhenTheRowCacheFills() {
            // Fill the entire sparse-row budget with aliases to one row. The next repeated
            // plane must still receive each range, including a consecutive repeat.
            final int count = 1 << 16;
            final int[] shared = { 7 };
            final int[][] large = new int[count * 2][];
            java.util.Arrays.fill(large, count, large.length, shared);
            final int[][] small = new int[4096][];
            small[0] = new int[] { 8, 9 };
            final int[][] gap = { { 10 } };
            final int[][][] cube = { gap, large, small, large, small, small, large };
            Arrays.mutateViaFlatArray(cube, flat -> {
                assertEquals(3 * count + 7, flat.length);
                assertEquals(8, flat[count + 1]);
                assertEquals(9, flat[2 * count + 6]);
                java.util.Arrays.setAll(flat, i -> i);
            });

            assertEquals(0, gap[0][0]);
            assertArrayEquals(new int[] { 2 * count + 5, 2 * count + 6 }, small[0]);
            assertEquals(3 * count + 6, shared[0]);
        }

        @Test
        void consecutiveSparsePlanesRetainTheLastCompleteCopyBeforeFailure() {
            final int[][] plane = new int[4096][];
            plane[0] = new int[1];
            plane[4095] = new int[1];
            final int[][][] cube = new int[7][][];
            java.util.Arrays.fill(cube, plane);

            assertThrows(IndexOutOfBoundsException.class, () -> Arrays.mutateViaFlatArray(cube, flat -> {
                java.util.Arrays.setAll(flat, i -> i);
                plane[4095] = new int[2];
            }));
            assertArrayEquals(new int[] { 12 }, plane[0]);
            assertArrayEquals(new int[] { 10, 11 }, plane[4095]);
        }

        @Test
        void interleavedSparsePlanesCountEveryVisitAndFollowReplacedRows() {
            final int[][] left = new int[256][];
            final int[][] right = new int[128][];
            left[17] = new int[] { 1 };
            left[18] = new int[] { 2, 3 };
            right[1] = new int[0];
            right[127] = new int[] { 4 };

            final int[][][] pattern = { null, new int[0][], left, right };
            final int[][][] cube = new int[4096][][];
            java.util.Arrays.setAll(cube, i -> pattern[i % pattern.length]);
            cube[0] = new int[128][]; // A distinct, empty first plane precedes the repeating pattern.
            assertEquals(cube.length, Arrays.totalElementCount(cube));

            final int[] detached = left[18];
            Arrays.mutateViaFlatArray(cube, flat -> {
                assertEquals(cube.length, flat.length);
                for (int i = 0; i < flat.length; i++) {
                    assertEquals(1 + i % 4, flat[i]);
                    flat[i] = i;
                }
                left[18] = new int[2];
            });

            final int end = cube.length;
            assertArrayEquals(new int[] { end - 4 }, left[17]);
            assertArrayEquals(new int[] { end - 3, end - 2 }, left[18]);
            assertArrayEquals(new int[] { end - 1 }, right[127]);
            assertArrayEquals(new int[] { 2, 3 }, detached);
        }

        @ParameterizedTest(name = "{0}: last write after three visits to sparse primitive planes")
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#primitiveTypes")
        void primitivePlanesPreserveTheLastWriteAcrossSparseAndDenseRows(final Class<?> type) throws Throwable {
            final Class<?> rowType = primitiveArray(type).getClass();
            final Class<?> planeType = java.lang.reflect.Array.newInstance(rowType, 0).getClass();
            final Class<?> cubeType = java.lang.reflect.Array.newInstance(planeType, 0).getClass();

            final Object emptyPlane = java.lang.reflect.Array.newInstance(rowType, 4096);
            java.lang.reflect.Array.set(emptyPlane, 10, primitiveArray(type));

            final Object oneRow = primitiveArray(type, 1);
            final Object oneRowPlane = java.lang.reflect.Array.newInstance(rowType, 4096);
            java.lang.reflect.Array.set(oneRowPlane, 2048, oneRow);

            final Object firstRow = primitiveArray(type, 1);
            final Object lastRow = primitiveArray(type, 0, 1);
            final Object twoRowPlane = java.lang.reflect.Array.newInstance(rowType, 4096);
            java.lang.reflect.Array.set(twoRowPlane, 100, firstRow);
            java.lang.reflect.Array.set(twoRowPlane, 200, primitiveArray(type)); // empty row inside [first, last]
            java.lang.reflect.Array.set(twoRowPlane, 3900, lastRow);

            final Object denseRow = primitiveArray(type, 1);
            final Object densePlane = java.lang.reflect.Array.newInstance(rowType, 4096);
            for (int i = 0; i <= 2048; i++) {
                java.lang.reflect.Array.set(densePlane, i, denseRow); // count == 2049 > limit (2048) hits dense fallback
            }

            // 3 visits per plane trigger compaction on visit 2 (indices 4..7 < 10) and cache reuse on visit 3 (indices 8..11).
            final Object cube = java.lang.reflect.Array.newInstance(planeType, 12);
            final Object[] pattern = { emptyPlane, oneRowPlane, twoRowPlane, densePlane };
            for (int i = 0; i < 12; i++) {
                java.lang.reflect.Array.set(cube, i, pattern[i % 4]);
            }

            final int perVisit = 1 + 3 + 2049;
            // Distinct expected values per slot verify row-order and offset copy-back, not just branch execution.
            final Object expectedOne = primitiveValue(type, type == boolean.class ? 0 : 10);
            final Object expectedFirst = primitiveValue(type, type == boolean.class ? 0 : 11);
            final Object expectedLast0 = primitiveValue(type, type == boolean.class ? 1 : 12);
            final Object expectedLast1 = primitiveValue(type, type == boolean.class ? 0 : 13);
            final Object expectedDense = primitiveValue(type, type == boolean.class ? 0 : 14);
            final java.lang.reflect.Method mutate = Arrays.class.getMethod("mutateViaFlatArray", cubeType,
                    arrayMethod("mutateViaFlatArray", type, 3, 2).getParameterTypes()[1]);
            final Object action = callback(mutate.getParameterTypes()[1], args -> {
                final Object flat = args[0];
                assertEquals(perVisit * 3, java.lang.reflect.Array.getLength(flat));
                final int lastVisitOffset = perVisit * 2;
                java.lang.reflect.Array.set(flat, lastVisitOffset, expectedOne);
                java.lang.reflect.Array.set(flat, lastVisitOffset + 1, expectedFirst);
                java.lang.reflect.Array.set(flat, lastVisitOffset + 2, expectedLast0);
                java.lang.reflect.Array.set(flat, lastVisitOffset + 3, expectedLast1);
                java.lang.reflect.Array.set(flat, perVisit * 3 - 1, expectedDense);
                return null;
            });

            invokeArrayMethod(mutate, cube, action);

            assertEquals(expectedOne, java.lang.reflect.Array.get(oneRow, 0));
            assertEquals(expectedFirst, java.lang.reflect.Array.get(firstRow, 0));
            assertEquals(expectedLast0, java.lang.reflect.Array.get(lastRow, 0));
            assertEquals(expectedLast1, java.lang.reflect.Array.get(lastRow, 1));
            assertEquals(expectedDense, java.lang.reflect.Array.get(denseRow, 0));
        }

        @Test
        void replacingCachedSmallPlanesDiscardsTheirCompactedRows() {
            // Each entry has already been compacted when it is recycled for another plane.
            final Integer[][][] cube = new Integer[80 * 3][][];
            for (int i = 0; i < cube.length; i += 3) {
                final Integer[][] plane = new Integer[64][];
                plane[63] = new Integer[] { i };
                java.util.Arrays.fill(cube, i, i + 3, plane);
            }

            fff.mutateViaFlatArray(cube, flat -> java.util.Arrays.setAll(flat, i -> i));
            for (int i = 0; i < cube.length; i += 3) {
                assertEquals(i + 2, cube[i][63][0]);
            }
        }

        @Test
        void referencePlanesWriteThroughSharedRowsAndPreserveArrayValuedElements() {
            // 3 visits per plane trigger compaction on visit 2 (indices 4..7 < 10) and cache reuse on visit 3 (indices 8..11).
            final String[][] emptyPlane = new String[4096][];
            emptyPlane[10] = new String[0];

            final String[][] oneRowPlane = new String[4096][];
            oneRowPlane[2048] = new String[] { "a", "b" };

            final String[][] twoRowPlane = new String[4096][];
            twoRowPlane[100] = new String[] { "c" };
            twoRowPlane[200] = new String[0]; // empty row inside [first, last]
            twoRowPlane[3900] = new String[] { "d", "e" };

            final String[][] densePlane = new String[4096][];
            final String[] sharedDenseRow = new String[] { "z" };
            java.util.Arrays.fill(densePlane, 0, 2049, sharedDenseRow); // count > plane.length / 2 hits dense fallback

            final String[][][] compactedCube = { emptyPlane, oneRowPlane, twoRowPlane, densePlane, emptyPlane, oneRowPlane, twoRowPlane, densePlane, emptyPlane,
                    oneRowPlane, twoRowPlane, densePlane };
            final int perVisit = 2 + 3 + 2049;
            Arrays.fff.mutateViaFlatArray(compactedCube, flat -> {
                assertEquals(perVisit * 3, flat.length);
                final int lastVisitOffset = perVisit * 2;
                flat[lastVisitOffset] = "a_final";
                flat[lastVisitOffset + 1] = "b_final";
                flat[lastVisitOffset + 2] = "c_final";
                flat[lastVisitOffset + 3] = "d_final";
                flat[lastVisitOffset + 4] = "e_final";
                flat[flat.length - 1] = "z_final";
            });
            assertArrayEquals(new String[] { "a_final", "b_final" }, oneRowPlane[2048]);
            assertArrayEquals(new String[] { "c_final" }, twoRowPlane[100]);
            assertArrayEquals(new String[] { "d_final", "e_final" }, twoRowPlane[3900]);
            assertArrayEquals(new String[] { "z_final" }, sharedDenseRow);

            // Penultimate-slot 2-visit pattern {A, B, A, B}: index 2 hits the penultimate non-compaction skip.
            final String[][][] penultimateCube = { oneRowPlane, twoRowPlane, oneRowPlane, twoRowPlane };
            Arrays.fff.mutateViaFlatArray(penultimateCube, flat -> {
                assertEquals(10, flat.length);
                for (int i = 0; i < flat.length; i++) {
                    flat[i] = "p" + i;
                }
            });
            assertArrayEquals(new String[] { "p5", "p6" }, oneRowPlane[2048]);
            assertArrayEquals(new String[] { "p7" }, twoRowPlane[100]);
            assertArrayEquals(new String[] { "p8", "p9" }, twoRowPlane[3900]);

            // Self-referential Object[][] plane (row == plane) triggers direct traversal fallback with mayAliasPlanes == true.
            final Object[][] selfPlane = new Object[4096][];
            selfPlane[100] = selfPlane;
            final Object[] sentinelRow = { "sentinel" };
            final Object[][][] aliasingCube = { selfPlane, selfPlane, selfPlane };
            Arrays.fff.mutateViaFlatArray(aliasingCube, flat -> {
                assertEquals(4096 * 3, flat.length);
                // Mutate slot 50 (before self-reference slot 100) on the final visit so visit 3 does not revisit it.
                flat[4096 * 2 + 50] = sentinelRow;
            });
            assertSame(sentinelRow, selfPlane[50]);

            // Array-valued element type: a String[][][][] cube has elementType String[], so mayAliasPlanes is true. A String[][] row
            // can never be a String[][][] plane, so this checks compaction only. For real aliasing with an array-valued element
            // type, see arrayValuedElementPlanesInvalidateCompactedRowsWhenAPlaneIsAlsoARow.
            final String[][][] arrayElementPlane = new String[4096][][];
            arrayElementPlane[100] = new String[][] { { "old1" } };
            arrayElementPlane[3900] = new String[][] { { "old2" } };
            final String[][][][] arrayElementCube = { arrayElementPlane, arrayElementPlane, arrayElementPlane };
            final String[] updatedFirst = { "new1" };
            final String[] updatedSecond = { "new2" };
            Arrays.fff.mutateViaFlatArray(arrayElementCube, flat -> {
                assertEquals(6, flat.length);
                flat[4] = updatedFirst;
                flat[5] = updatedSecond;
            });
            assertSame(updatedFirst, arrayElementPlane[100][0]);
            assertSame(updatedSecond, arrayElementPlane[3900][0]);
        }

        @ParameterizedTest
        @ValueSource(ints = { 4, 4096 })
        void selfReferentialPlaneReadsReplacementRowsDuringCopyBack(final int size) {
            final Object[][] plane = new Object[size][];
            plane[0] = plane;
            final Object[][][] cube = { plane, plane, plane };
            final Object[] replacement = { "before" };
            fff.mutateViaFlatArray(cube, flat -> {
                // Writing the second range into the plane itself changes the next destination.
                flat[size] = null;
                flat[size + 1] = replacement;
                flat[2 * size] = "second";
                flat[2 * size + 1] = "third";
            });
            assertNull(plane[0]);
            assertSame(replacement, plane[1]);
            assertEquals("third", replacement[0]);
        }

        @Test
        void interleavedObjectPlaneReadsRowsReplacedByAnEarlierCopy() {
            final Object[] original = { "initial" };
            final Object[] replacement = { "new" };
            final Object[][] plane = new Object[8192][];
            plane[0] = original;
            final Object[][] gap = { { "gap" } };
            // The fifth plane uses the whole shared plane as a row, so copying it can replace plane[0].
            final Object[][][] cube = { gap, plane, gap, plane, { plane }, plane };
            fff.mutateViaFlatArray(cube, flat -> {
                flat[3] = "second";
                flat[4] = replacement;
                flat[flat.length - 1] = "third";
            });

            assertSame(replacement, plane[0]);
            assertArrayEquals(new Object[] { "second" }, original);
            assertArrayEquals(new Object[] { "third" }, replacement);
        }

        @Test
        void writingIntoAnEmptyPlaneAsARowCanIntroduceANarrowerDestination() {
            final Object[][] empty = new Object[4096][];
            final Object[][] gap = { { "gap" } };
            final String[] inserted = { "old", "keep" };
            final Object[][][] tail = { gap, empty, gap, empty, { empty }, empty, { { "new", 42 } } };
            // Put the empty plane in a rotating slot. Invalidation must also reach entries
            // admitted after the cache first filled.
            final int prefix = 80;
            final Object[][][] cube = new Object[prefix + tail.length][][];
            for (int i = 0; i < prefix; i++) {
                cube[i] = new Object[4096][];
            }
            System.arraycopy(tail, 0, cube, prefix, tail.length);

            // The first two visits find no populated rows. Copying into the plane itself then
            // inserts a String[] just before its next visit, which must fail at the integer.
            assertThrows(ArrayStoreException.class, () -> fff.mutateViaFlatArray(cube, flat -> {
                assertEquals(empty.length + 4, flat.length);
                flat[2 + empty.length - 1] = inserted;
            }));
            assertSame(inserted, empty[empty.length - 1]);
            assertArrayEquals(new String[] { "new", "keep" }, inserted);
        }

        @Test
        void cloneableAndCovariantPrimitiveCubePlanesInvalidateAndCompactSafely() {
            // Cloneable[][][] has elementType = Cloneable.class (a supertype of Object[]), so mayAliasPlanes must be true.
            // Compact planeA on visit 2, overwrite planeA through planeB (where planeB[0] == planeA), and verify visit 3
            // observes the newly installed row instead of stale compacted rows.
            final Cloneable[][] planeA = new Cloneable[4096][];
            final Cloneable[] initialRow = { new int[] { 1 } };
            final Cloneable[] installedRow = { new int[] { 2 } };
            planeA[10] = initialRow;

            final Cloneable[][] planeB = { planeA }; // Cloneable[][] is assignable to Cloneable[]
            final Cloneable[][][] cube = { planeA, planeA, planeB, planeA };
            final int[] finalPayload = { 99 };

            Arrays.fff.mutateViaFlatArray(cube, flat -> {
                // Visit 1 (1) + Visit 2 (1) + planeB (4096) + Visit 3 (1) = 4099
                assertEquals(4099, flat.length);
                // In planeB's range [2 .. 4097], clear slot 10 and install installedRow at slot 2048 of planeA.
                flat[2 + 10] = null;
                flat[2 + 2048] = installedRow;
                // Visit 3 of planeA reads the single remaining element at flat[4098] and must write into installedRow[0].
                flat[4098] = finalPayload;
            });

            assertSame(installedRow, planeA[2048]);
            assertSame(finalPayload, installedRow[0]);

            // An int[][][] is assignable to Object[][] (each row is int[][], an Object[]).
            // Repeating it 3 times exercises SparseRows compaction and the default branch of rowsForRepeatedCopy.
            final int[][][] primitiveCubePlane = new int[4096][][];
            primitiveCubePlane[100] = new int[][] { { 1, 2 } };
            primitiveCubePlane[3900] = new int[][] { { 3, 4 } };
            final Object[][][] covariantCube = { primitiveCubePlane, primitiveCubePlane, primitiveCubePlane };
            final int[] replacementA = { 10, 20 };
            final int[] replacementB = { 30, 40 };

            Arrays.fff.mutateViaFlatArray(covariantCube, flat -> {
                assertEquals(6, flat.length);
                flat[4] = replacementA;
                flat[5] = replacementB;
            });

            assertSame(replacementA, primitiveCubePlane[100][0]);
            assertSame(replacementB, primitiveCubePlane[3900][0]);
        }

        @Test
        void arrayValuedElementPlanesInvalidateCompactedRowsWhenAPlaneIsAlsoARow() {
            // An Object[][][][][] cube has elementType Object[][], which is a subtype of Object[] but not a supertype. Only the
            // Object[].class.isAssignableFrom(elementType) half of mayAliasPlanes detects that a plane can also be a row here.
            final Object[][][][] planeA = new Object[4096][][][];
            final Object[][][] initialRow = { { { 1 } } };
            final Object[][][] installedRow = { { { 2 } } };
            planeA[10] = initialRow;

            final Object[][][][] planeB = { planeA }; // Object[][][][] is assignable to Object[][][]
            final Object[][][][][] cube = { planeA, planeA, planeB, planeA };
            final Object[][] firstPayload = { { 97 } };
            final Object[][] finalPayload = { { 99 } };

            Arrays.fff.mutateViaFlatArray(cube, flat -> {
                // Visit 1 (1) + Visit 2 (1) + planeB (4096) + Visit 3 (1) = 4099
                assertEquals(4099, flat.length);
                flat[1] = firstPayload;
                // Visit 2 compacts planeA to { initialRow }. Writing through planeB then replaces that row with installedRow.
                flat[2 + 10] = null;
                flat[2 + 2048] = installedRow;
                // Visit 3 must read planeA again. With stale compacted rows this value would land in initialRow.
                flat[4098] = finalPayload;
            });

            assertNull(planeA[10]);
            assertSame(installedRow, planeA[2048]);
            assertSame(finalPayload, installedRow[0]);
            assertSame(firstPayload, initialRow[0]);
        }
    }

    @Nested
    class AliasedPlaneLimitTests {

        @Test
        void cachedPlaneCrossingTheFlatArrayLimitFailsBeforeMutation() {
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

            final int[][] largePlane = new int[300_000][];
            java.util.Arrays.fill(largePlane, intRow);
            assertEquals(6_000_000_000L, Arrays.totalElementCount(new int[][][] { largePlane, largePlane }));
        }

        @ParameterizedTest(name = "{0}: contiguous sparse-row compaction")
        @MethodSource("com.landawn.abacus.util.ArrayTestSupport#primitiveTypes")
        void contiguousSparseRowsCopyCompactlyAcrossAllPrimitiveTypes(final Class<?> type) throws Throwable {
            final Class<?> rowType = primitiveArray(type).getClass();
            final Class<?> planeType = java.lang.reflect.Array.newInstance(rowType, 0).getClass();
            final Class<?> cubeType = java.lang.reflect.Array.newInstance(planeType, 0).getClass();

            final Object rowA = primitiveArray(type, 1);
            final Object rowB = primitiveArray(type, 0);
            final Object plane = java.lang.reflect.Array.newInstance(rowType, 4096);
            // Adjacent populated rows satisfy last - first + 1 == count in compactRows.
            java.lang.reflect.Array.set(plane, 100, rowA);
            java.lang.reflect.Array.set(plane, 101, rowB);

            final Object separator = java.lang.reflect.Array.newInstance(rowType, 1);
            // Separate visits so primitive complete-overwrite skip does not bypass compaction on visit 2.
            final Object cube = java.lang.reflect.Array.newInstance(planeType, 5);
            java.lang.reflect.Array.set(cube, 0, plane);
            java.lang.reflect.Array.set(cube, 1, separator);
            java.lang.reflect.Array.set(cube, 2, plane);
            java.lang.reflect.Array.set(cube, 3, separator);
            java.lang.reflect.Array.set(cube, 4, plane);

            final Object expectedA = primitiveValue(type, type == boolean.class ? 0 : 9);
            final Object expectedB = primitiveValue(type, type == boolean.class ? 1 : 8);
            final java.lang.reflect.Method mutate = Arrays.class.getMethod("mutateViaFlatArray", cubeType,
                    arrayMethod("mutateViaFlatArray", type, 3, 2).getParameterTypes()[1]);
            final Object action = callback(mutate.getParameterTypes()[1], args -> {
                java.lang.reflect.Array.set(args[0], 4, expectedA);
                java.lang.reflect.Array.set(args[0], 5, expectedB);
                return null;
            });

            invokeArrayMethod(mutate, cube, action);
            assertEquals(expectedA, java.lang.reflect.Array.get(rowA, 0));
            assertEquals(expectedB, java.lang.reflect.Array.get(rowB, 0));
        }

        @Test
        void distinctLargeNonEmptyPlanesBypassRangeCopyAndTwoPlaneObjectAliasSkipsSparseInvalidation() {
            // Three distinct non-empty 4096-row planes: PlaneIndex starts (ranges != null), yet anyHit, anyEviction, and anyEmpty stay false.
            final int[][][] cube = new int[3][4096][];
            cube[0][0] = new int[] { 1 };
            cube[1][0] = new int[] { 2 };
            cube[2][0] = new int[] { 3 };
            assertArrayEquals(new int[] { 1, 2, 3 }, Arrays.flatten(cube));

            // No hits or evictions, but one distinct large plane is empty (anyEmpty == true alone).
            final int[][][] cubeWithEmpty = { new int[4096][], cube[0], cube[1] };
            assertArrayEquals(new int[] { 1, 2 }, Arrays.flatten(cubeWithEmpty));

            // 73 distinct non-empty 4096-row planes: no hits or empty planes, exceeding 72 slots (anyEviction == true alone).
            final int[][][] evictedCube = new int[73][4096][];
            final int[] expectedEvicted = new int[73];
            for (int i = 0; i < evictedCube.length; i++) {
                evictedCube[i][0] = new int[] { i };
                expectedEvicted[i] = i;
            }
            assertArrayEquals(expectedEvicted, Arrays.flatten(evictedCube));

            // 64-row Object[][][] plane where a row is itself an Object[][] exercises copyBackRows with sparseRows != null vs null.
            final Object[][] nested = { { "before" } };
            final Object[][] holder = new Object[64][];
            holder[0] = nested;
            final Object[][][] twoPlane = { holder, { { "tail" } } };
            final Object[] replacement = { "after" };
            Arrays.fff.mutateViaFlatArray(twoPlane, flat -> flat[0] = replacement);
            assertSame(replacement, nested[0]);
        }
    }

    static final class RepeatedPlaneCopy {
        public static void main(final String[] args) {
            final byte[][] plane = new byte[1 << 24][];
            final byte[] shared = { 0 };
            java.util.Arrays.fill(plane, 0, plane.length / 2, shared);

            // Leave a gap before the third visit. The second write then goes through the bounded
            // row compactor even when adjacent primitive copies can skip an intermediate write.
            for (final int visits : new int[] { 2, 3 }) {
                final byte[][][] cube = visits == 2 ? new byte[][][] { plane, plane } : new byte[][][] { plane, plane, null, plane };
                Arrays.mutateViaFlatArray(cube, flat -> {
                    for (int i = 1; i <= visits; i++) {
                        flat[i * (plane.length / 2) - 1] = (byte) i;
                    }
                });
                assertEquals(visits, shared[0], "The last occurrence must win");
            }
        }
    }

    /** Flattens the array and reports each plane scanned by the sizing pass to {@code countPlane}. */
    private static int flattenedLength(final int[][][] cube, final java.util.function.ToIntFunction<int[][]> countPlane) {
        return Arrays.flattenPlanesFrom(cube, countPlane, (planes, length) -> new int[length],
                (plane, flat, offset) -> offset + Math.toIntExact(Arrays.totalElementCount(plane)), 0, 0).length;
    }

    /** Copies back every plane from the start of the cube, as production code does when its first plane is large. */
    private static <R> void copyBackPlanes(final R[][] cube, final R flat, final Arrays.PlaneCopier<R> copier) {
        Arrays.copyBackPlanes(cube, flat, copier, flat instanceof Object[] ? -1 : java.lang.reflect.Array.getLength(flat), 0, 0);
    }

    private static void assertSharedPlaneScannedOnce(final int[][][] cube, final int[][] shared, final int visits) {
        final int[] scans = { 0 };
        assertEquals(visits, flattenedLength(cube, plane -> {
            if (plane == shared) {
                scans[0]++;
            }
            return Math.toIntExact(Arrays.totalElementCount(plane));
        }));
        assertEquals(1, scans[0]);
        assertPlaneCompactedOnRepeat(cube, Arrays.flatten(cube), shared, visits);
    }

    private static void assertSmallPlaneCycle(final int prefix, final int cycle, final int visits) {
        final int[][][] cube = new int[prefix + visits][][];
        for (int i = 0; i < prefix + cycle; i++) {
            cube[i] = new int[64][];
            cube[i][63] = new int[] { i };
        }
        for (int i = prefix + cycle; i < cube.length; i++) {
            cube[i] = cube[i - cycle];
        }

        final int[] scans = { 0 };
        assertEquals(cube.length, flattenedLength(cube, plane -> {
            scans[0]++;
            return Math.toIntExact(Arrays.totalElementCount(plane));
        }));
        assertEquals(prefix + cycle, scans[0]);

        Arrays.mutateViaFlatArray(cube, flat -> {
            final int[] fullCopies = { 0 };
            copyBackPlanes(cube, flat, (rows, source, offset) -> {
                if (rows.length == 64) {
                    fullCopies[0]++;
                }
                return offset + 1;
            });
            assertEquals(prefix + cycle, fullCopies[0]);
            assertEquals(cube.length, flat.length);
            for (int i = 0; i < flat.length; i++) {
                assertEquals(i < prefix ? i : prefix + (i - prefix) % cycle, flat[i]);
                flat[i] = i;
            }
        });
        for (int i = cube.length - cycle; i < cube.length; i++) {
            assertEquals(i, cube[i][63][0]);
        }
    }

    // Observe the actual row arrays handed to the copier without relying on elapsed time.
    private static void assertPlaneCompactedOnRepeat(final int[][][] cube, final int[] flat, final int[][] plane, final int visits) {
        final int[] full = { 0 };
        final int[] compact = { 0 };
        copyBackPlanes(cube, flat, (rows, source, offset) -> {
            if (rows == plane) {
                full[0]++;
            } else if (rows.length == 1 && rows[0] == plane[plane.length - 1]) {
                compact[0]++;
            }
            return offset + Math.toIntExact(Arrays.totalElementCount(rows));
        });
        assertEquals(1, full[0]);
        assertEquals(visits - 1, compact[0]);
    }
}
