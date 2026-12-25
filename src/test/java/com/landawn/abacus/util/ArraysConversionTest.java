/*
 * Copyright (C) 2024 HaiYang Li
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
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.stream.Stream;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class ArraysConversionTest {

    @Nested
    class ToBooleanTests {

        @ParameterizedTest(name = "byte[] {0} -> {1}")
        @MethodSource("byteVectors")
        void onlyPositiveBytesBecomeTrue(byte[] input, boolean[] expected) {
            assertArrayEquals(expected, Arrays.toBoolean(input));
        }

        private static Stream<Arguments> byteVectors() {
            return Stream.of(//
                    Arguments.of(null, new boolean[0]), Arguments.of(new byte[0], new boolean[0]), Arguments.of(new byte[] { 1 }, new boolean[] { true }),
                    Arguments.of(new byte[] { 1, 0, 1, 0 }, new boolean[] { true, false, true, false }),
                    Arguments.of(new byte[] { Byte.MIN_VALUE, -1, 0, 1, 5, Byte.MAX_VALUE }, new boolean[] { false, false, false, true, true, true }));
        }

        @ParameterizedTest(name = "byte[][] {0} -> {1}")
        @MethodSource("byteMatrices")
        void byteMatricesRetainRowOrderAndReplaceNullRows(byte[][] input, boolean[][] expected) {
            assertArrayEquals(expected, Arrays.toBoolean(input));
        }

        private static Stream<Arguments> byteMatrices() {
            return Stream.of(//
                    Arguments.of(null, new boolean[0][]), Arguments.of(new byte[0][], new boolean[0][]),
                    Arguments.of(new byte[][] { { 1, 0 }, { 0, 1 } }, new boolean[][] { { true, false }, { false, true } }),
                    Arguments.of(new byte[][] { { 1, -1 }, null, {}, { 0, 2 } }, new boolean[][] { { true, false }, {}, {}, { false, true } }));
        }

        @ParameterizedTest(name = "byte[][][] {0} -> {1}")
        @MethodSource("byteCubes")
        void byteCubesRetainPlaneOrderAndReplaceNullPlanes(byte[][][] input, boolean[][][] expected) {
            assertArrayEquals(expected, Arrays.toBoolean(input));
        }

        private static Stream<Arguments> byteCubes() {
            return Stream.of(//
                    Arguments.of(null, new boolean[0][][]), Arguments.of(new byte[0][][], new boolean[0][][]),
                    Arguments.of(new byte[][][] { { { 0, 1 } } }, new boolean[][][] { { { false, true } } }),
                    Arguments.of(new byte[][][] { { { 1, 0 }, { -1 } }, null, {}, { null, { 2 } } },
                            new boolean[][][] { { { true, false }, { false } }, {}, {}, { {}, { true } } }));
        }

        @ParameterizedTest(name = "int[] {0} -> {1}")
        @MethodSource("intVectors")
        void onlyPositiveIntsBecomeTrue(int[] input, boolean[] expected) {
            assertArrayEquals(expected, Arrays.toBoolean(input));
        }

        private static Stream<Arguments> intVectors() {
            return Stream.of(//
                    Arguments.of(null, new boolean[0]), Arguments.of(new int[0], new boolean[0]), Arguments.of(new int[] { 1 }, new boolean[] { true }),
                    Arguments.of(new int[] { 0, 1, 0, 1 }, new boolean[] { false, true, false, true }),
                    Arguments.of(new int[] { Integer.MIN_VALUE, -1, 0, 1, 5, Integer.MAX_VALUE }, new boolean[] { false, false, false, true, true, true }));
        }

        @ParameterizedTest(name = "int[][] {0} -> {1}")
        @MethodSource("intMatrices")
        void intMatricesRetainRowOrderAndReplaceNullRows(int[][] input, boolean[][] expected) {
            assertArrayEquals(expected, Arrays.toBoolean(input));
        }

        private static Stream<Arguments> intMatrices() {
            return Stream.of(//
                    Arguments.of(null, new boolean[0][]), Arguments.of(new int[0][], new boolean[0][]),
                    Arguments.of(new int[][] { { 0, 1 }, { 1, 0 } }, new boolean[][] { { false, true }, { true, false } }),
                    Arguments.of(new int[][] { { 1, 0 }, null, {}, { -1, 5 } }, new boolean[][] { { true, false }, {}, {}, { false, true } }));
        }

        @ParameterizedTest(name = "int[][][] {0} -> {1}")
        @MethodSource("intCubes")
        void intCubesRetainPlaneOrderAndReplaceNullPlanes(int[][][] input, boolean[][][] expected) {
            assertArrayEquals(expected, Arrays.toBoolean(input));
        }

        private static Stream<Arguments> intCubes() {
            return Stream.of(//
                    Arguments.of(null, new boolean[0][][]), Arguments.of(new int[0][][], new boolean[0][][]),
                    Arguments.of(new int[][][] { { { 1, 0 } } }, new boolean[][][] { { { true, false } } }),
                    Arguments.of(new int[][][] { { { 1, -1 }, { 0 } }, null, {}, { { 2 } } },
                            new boolean[][][] { { { true, false }, { false } }, {}, {}, { { true } } }));
        }
    }

    @Nested
    class ToCharTests {

        @ParameterizedTest(name = "int[] {0} -> {1}")
        @MethodSource("intVectors")
        void intValuesKeepTheirLowSixteenBits(int[] input, char[] expected) {
            assertArrayEquals(expected, Arrays.toChar(input));
        }

        private static Stream<Arguments> intVectors() {
            return Stream.of(//
                    Arguments.of(null, new char[0]), Arguments.of(new int[0], new char[0]), Arguments.of(new int[] { 65 }, new char[] { 'A' }),
                    Arguments.of(new int[] { 65, 66, 67 }, new char[] { 'A', 'B', 'C' }), Arguments.of(new int[] { 0, 65, 0x10041, 0xFFFF, 65536, -1 },
                            new char[] { '\0', 'A', 'A', Character.MAX_VALUE, '\0', Character.MAX_VALUE }));
        }

        @ParameterizedTest(name = "int[][] {0} -> {1}")
        @MethodSource("intMatrices")
        void intMatricesRetainRowOrderAndReplaceNullRows(int[][] input, char[][] expected) {
            assertArrayEquals(expected, Arrays.toChar(input));
        }

        private static Stream<Arguments> intMatrices() {
            return Stream.of(//
                    Arguments.of(null, new char[0][]), Arguments.of(new int[0][], new char[0][]),
                    Arguments.of(new int[][] { { 65, 66 }, { 67, 68 } }, new char[][] { { 'A', 'B' }, { 'C', 'D' } }),
                    Arguments.of(new int[][] { { 65, 66 }, null, {}, { 67 } }, new char[][] { { 'A', 'B' }, {}, {}, { 'C' } }));
        }

        @ParameterizedTest(name = "int[][][] {0} -> {1}")
        @MethodSource("intCubes")
        void intCubesRetainPlaneOrderAndReplaceNullPlanes(int[][][] input, char[][][] expected) {
            assertArrayEquals(expected, Arrays.toChar(input));
        }

        private static Stream<Arguments> intCubes() {
            return Stream.of(//
                    Arguments.of(null, new char[0][][]), Arguments.of(new int[0][][], new char[0][][]),
                    Arguments.of(new int[][][] { { { 65, 66 } } }, new char[][][] { { { 'A', 'B' } } }),
                    Arguments.of(new int[][][] { { { 65 } }, null, {} }, new char[][][] { { { 'A' } }, {}, {} }));
        }
    }

    @Nested
    class ToByteTests {

        @ParameterizedTest(name = "boolean[] {0} -> {1}")
        @MethodSource("booleanVectors")
        void booleansBecomeByteFlags(boolean[] input, byte[] expected) {
            assertArrayEquals(expected, Arrays.toByte(input));
        }

        private static Stream<Arguments> booleanVectors() {
            return Stream.of(//
                    Arguments.of(null, new byte[0]), Arguments.of(new boolean[0], new byte[0]), Arguments.of(new boolean[] { true }, new byte[] { 1 }),
                    Arguments.of(new boolean[] { true, false, true }, new byte[] { 1, 0, 1 }));
        }

        @ParameterizedTest(name = "boolean[][] {0} -> {1}")
        @MethodSource("booleanMatrices")
        void booleanMatricesRetainRowOrderAndReplaceNullRows(boolean[][] input, byte[][] expected) {
            assertArrayEquals(expected, Arrays.toByte(input));
        }

        private static Stream<Arguments> booleanMatrices() {
            return Stream.of(//
                    Arguments.of(null, new byte[0][]), Arguments.of(new boolean[0][], new byte[0][]),
                    Arguments.of(new boolean[][] { { true, false }, { false, true } }, new byte[][] { { 1, 0 }, { 0, 1 } }),
                    Arguments.of(new boolean[][] { { true, false }, null, {}, { true } }, new byte[][] { { 1, 0 }, {}, {}, { 1 } }));
        }

        @ParameterizedTest(name = "boolean[][][] {0} -> {1}")
        @MethodSource("booleanCubes")
        void booleanCubesKeepTheLengthsOfRaggedRows(boolean[][][] input, byte[][][] expected) {
            assertArrayEquals(expected, Arrays.toByte(input));
        }

        private static Stream<Arguments> booleanCubes() {
            return Stream.of(//
                    Arguments.of(null, new byte[0][][]), Arguments.of(new boolean[0][][], new byte[0][][]),
                    Arguments.of(new boolean[][][] { { { true, false } } }, new byte[][][] { { { 1, 0 } } }),
                    Arguments.of(new boolean[][][] { { { true, false }, { true } }, null, {}, { { false } } },
                            new byte[][][] { { { 1, 0 }, { 1 } }, {}, {}, { { 0 } } }));
        }
    }

    @Nested
    class ToShortTests {

        @ParameterizedTest(name = "byte[] {0} -> {1}")
        @MethodSource("byteVectors")
        void bytesWidenToSignedShorts(byte[] input, short[] expected) {
            assertArrayEquals(expected, Arrays.toShort(input));
        }

        private static Stream<Arguments> byteVectors() {
            return Stream.of(//
                    Arguments.of(null, new short[0]), Arguments.of(new byte[0], new short[0]), Arguments.of(new byte[] { 1 }, new short[] { 1 }),
                    Arguments.of(new byte[] { Byte.MIN_VALUE, -1, 0, 1, 20, Byte.MAX_VALUE }, new short[] { Byte.MIN_VALUE, -1, 0, 1, 20, Byte.MAX_VALUE }));
        }

        @ParameterizedTest(name = "byte[][] {0} -> {1}")
        @MethodSource("byteMatrices")
        void byteMatricesRetainRowOrderAndReplaceNullRows(byte[][] input, short[][] expected) {
            assertArrayEquals(expected, Arrays.toShort(input));
        }

        private static Stream<Arguments> byteMatrices() {
            return Stream.of(//
                    Arguments.of(null, new short[0][]), Arguments.of(new byte[0][], new short[0][]),
                    Arguments.of(new byte[][] { { 1, 2 }, { 3, 4 } }, new short[][] { { 1, 2 }, { 3, 4 } }),
                    Arguments.of(new byte[][] { { 1, -1 }, null, {}, { Byte.MAX_VALUE, Byte.MIN_VALUE } },
                            new short[][] { { 1, -1 }, {}, {}, { Byte.MAX_VALUE, Byte.MIN_VALUE } }));
        }

        @ParameterizedTest(name = "byte[][][] {0} -> {1}")
        @MethodSource("byteCubes")
        void byteCubesRetainPlaneOrderAndReplaceNullPlanes(byte[][][] input, short[][][] expected) {
            assertArrayEquals(expected, Arrays.toShort(input));
        }

        private static Stream<Arguments> byteCubes() {
            return Stream.of(//
                    Arguments.of(null, new short[0][][]), Arguments.of(new byte[0][][], new short[0][][]),
                    Arguments.of(new byte[][][] { { { 1, 2 } } }, new short[][][] { { { 1, 2 } } }),
                    Arguments.of(new byte[][][] { { { 1, -1 } }, null, {} }, new short[][][] { { { 1, -1 } }, {}, {} }));
        }
    }

    @Nested
    class ToIntTests {

        @ParameterizedTest(name = "boolean[] {0} -> {1}")
        @MethodSource("booleanVectors")
        void booleansBecomeIntFlags(boolean[] input, int[] expected) {
            assertArrayEquals(expected, Arrays.toInt(input));
        }

        private static Stream<Arguments> booleanVectors() {
            return Stream.of(//
                    Arguments.of(null, new int[0]), Arguments.of(new boolean[0], new int[0]), Arguments.of(new boolean[] { true }, new int[] { 1 }),
                    Arguments.of(new boolean[] { true, false, true }, new int[] { 1, 0, 1 }));
        }

        @ParameterizedTest(name = "boolean[][] {0} -> {1}")
        @MethodSource("booleanMatrices")
        void booleanMatricesRetainRowOrderAndReplaceNullRows(boolean[][] input, int[][] expected) {
            assertArrayEquals(expected, Arrays.toInt(input));
        }

        private static Stream<Arguments> booleanMatrices() {
            return Stream.of(//
                    Arguments.of(null, new int[0][]), Arguments.of(new boolean[0][], new int[0][]),
                    Arguments.of(new boolean[][] { { true, false }, { false, true } }, new int[][] { { 1, 0 }, { 0, 1 } }),
                    Arguments.of(new boolean[][] { { true, false }, null, {} }, new int[][] { { 1, 0 }, {}, {} }));
        }

        @ParameterizedTest(name = "boolean[][][] {0} -> {1}")
        @MethodSource("booleanCubes")
        void booleanCubesRetainPlaneOrderAndReplaceNullPlanes(boolean[][][] input, int[][][] expected) {
            assertArrayEquals(expected, Arrays.toInt(input));
        }

        private static Stream<Arguments> booleanCubes() {
            return Stream.of(//
                    Arguments.of(null, new int[0][][]), Arguments.of(new boolean[0][][], new int[0][][]),
                    Arguments.of(new boolean[][][] { { { true, false } } }, new int[][][] { { { 1, 0 } } }),
                    Arguments.of(new boolean[][][] { { { true } }, null, {} }, new int[][][] { { { 1 } }, {}, {} }));
        }

        @ParameterizedTest(name = "char[] {0} -> {1}")
        @MethodSource("charVectors")
        void charCodeUnitsWidenWithoutASignBit(char[] input, int[] expected) {
            assertArrayEquals(expected, Arrays.toInt(input));
        }

        private static Stream<Arguments> charVectors() {
            return Stream.of(//
                    Arguments.of(null, new int[0]), Arguments.of(new char[0], new int[0]), Arguments.of(new char[] { 'A' }, new int[] { 65 }),
                    Arguments.of(new char[] { 'A', 'B', 'C' }, new int[] { 65, 66, 67 }),
                    Arguments.of(new char[] { '\0', (char) 0x00FF, (char) 0x8000, Character.MAX_VALUE }, new int[] { 0, 255, 32768, 65535 }));
        }

        @ParameterizedTest(name = "char[][] {0} -> {1}")
        @MethodSource("charMatrices")
        void charMatricesRetainRowOrderAndReplaceNullRows(char[][] input, int[][] expected) {
            assertArrayEquals(expected, Arrays.toInt(input));
        }

        private static Stream<Arguments> charMatrices() {
            return Stream.of(//
                    Arguments.of(null, new int[0][]), Arguments.of(new char[0][], new int[0][]),
                    Arguments.of(new char[][] { { 'A', 'B' }, { 'C', 'D' } }, new int[][] { { 65, 66 }, { 67, 68 } }),
                    Arguments.of(new char[][] { { 'A', 'B' }, null, {} }, new int[][] { { 65, 66 }, {}, {} }));
        }

        @ParameterizedTest(name = "char[][][] {0} -> {1}")
        @MethodSource("charCubes")
        void charCubesRetainPlaneOrderAndReplaceNullPlanes(char[][][] input, int[][][] expected) {
            assertArrayEquals(expected, Arrays.toInt(input));
        }

        private static Stream<Arguments> charCubes() {
            return Stream.of(//
                    Arguments.of(null, new int[0][][]), Arguments.of(new char[0][][], new int[0][][]),
                    Arguments.of(new char[][][] { { { 'A', 'B' } } }, new int[][][] { { { 65, 66 } } }),
                    Arguments.of(new char[][][] { { { 'A' } }, null, {} }, new int[][][] { { { 65 } }, {}, {} }));
        }

        @ParameterizedTest(name = "byte[] {0} -> {1}")
        @MethodSource("byteVectors")
        void bytesWidenToSignedInts(byte[] input, int[] expected) {
            assertArrayEquals(expected, Arrays.toInt(input));
        }

        private static Stream<Arguments> byteVectors() {
            return Stream.of(//
                    Arguments.of(null, new int[0]), Arguments.of(new byte[0], new int[0]), Arguments.of(new byte[] { 1 }, new int[] { 1 }),
                    Arguments.of(new byte[] { Byte.MIN_VALUE, -1, 0, 1, Byte.MAX_VALUE }, new int[] { Byte.MIN_VALUE, -1, 0, 1, Byte.MAX_VALUE }));
        }

        @ParameterizedTest(name = "byte[][] {0} -> {1}")
        @MethodSource("byteMatrices")
        void byteMatricesRetainRowOrderAndReplaceNullRows(byte[][] input, int[][] expected) {
            assertArrayEquals(expected, Arrays.toInt(input));
        }

        private static Stream<Arguments> byteMatrices() {
            return Stream.of(//
                    Arguments.of(null, new int[0][]), Arguments.of(new byte[0][], new int[0][]),
                    Arguments.of(new byte[][] { { 1, 2 }, { 3, 4 } }, new int[][] { { 1, 2 }, { 3, 4 } }),
                    Arguments.of(new byte[][] { { -1, 1 }, null, {} }, new int[][] { { -1, 1 }, {}, {} }));
        }

        @ParameterizedTest(name = "byte[][][] {0} -> {1}")
        @MethodSource("byteCubes")
        void byteCubesRetainPlaneOrderAndReplaceNullPlanes(byte[][][] input, int[][][] expected) {
            assertArrayEquals(expected, Arrays.toInt(input));
        }

        private static Stream<Arguments> byteCubes() {
            return Stream.of(//
                    Arguments.of(null, new int[0][][]), Arguments.of(new byte[0][][], new int[0][][]),
                    Arguments.of(new byte[][][] { { { 1, 2 } } }, new int[][][] { { { 1, 2 } } }),
                    Arguments.of(new byte[][][] { { { -1 } }, null, {} }, new int[][][] { { { -1 } }, {}, {} }));
        }

        @ParameterizedTest(name = "short[] {0} -> {1}")
        @MethodSource("shortVectors")
        void shortsWidenToSignedInts(short[] input, int[] expected) {
            assertArrayEquals(expected, Arrays.toInt(input));
        }

        private static Stream<Arguments> shortVectors() {
            return Stream.of(//
                    Arguments.of(null, new int[0]), Arguments.of(new short[0], new int[0]), Arguments.of(new short[] { 1 }, new int[] { 1 }),
                    Arguments.of(new short[] { Short.MIN_VALUE, -1, 0, 10, Short.MAX_VALUE }, new int[] { Short.MIN_VALUE, -1, 0, 10, Short.MAX_VALUE }));
        }

        @ParameterizedTest(name = "short[][] {0} -> {1}")
        @MethodSource("shortMatrices")
        void shortMatricesRetainRowOrderAndReplaceNullRows(short[][] input, int[][] expected) {
            assertArrayEquals(expected, Arrays.toInt(input));
        }

        private static Stream<Arguments> shortMatrices() {
            return Stream.of(//
                    Arguments.of(null, new int[0][]), Arguments.of(new short[0][], new int[0][]),
                    Arguments.of(new short[][] { { 1, 2 }, { 3, 4 } }, new int[][] { { 1, 2 }, { 3, 4 } }),
                    Arguments.of(new short[][] { { -1, 1 }, null, {} }, new int[][] { { -1, 1 }, {}, {} }));
        }

        @ParameterizedTest(name = "short[][][] {0} -> {1}")
        @MethodSource("shortCubes")
        void shortCubesRetainPlaneOrderAndReplaceNullPlanes(short[][][] input, int[][][] expected) {
            assertArrayEquals(expected, Arrays.toInt(input));
        }

        private static Stream<Arguments> shortCubes() {
            return Stream.of(//
                    Arguments.of(null, new int[0][][]), Arguments.of(new short[0][][], new int[0][][]),
                    Arguments.of(new short[][][] { { { 1, 2 } } }, new int[][][] { { { 1, 2 } } }),
                    Arguments.of(new short[][][] { { { -1 } }, null, {} }, new int[][][] { { { -1 } }, {}, {} }));
        }

        @ParameterizedTest(name = "long[] {0} -> {1}")
        @MethodSource("longVectors")
        void longsNarrowToLowThirtyTwoBits(long[] input, int[] expected) {
            assertArrayEquals(expected, Arrays.toInt(input));
        }

        private static Stream<Arguments> longVectors() {
            return Stream.of(//
                    Arguments.of(null, new int[0]), Arguments.of(new long[0], new int[0]),
                    Arguments.of(
                            new long[] { Long.MIN_VALUE, Integer.MIN_VALUE - 1L, Integer.MIN_VALUE, -1L, 0L, 42L, Integer.MAX_VALUE, Integer.MAX_VALUE + 1L,
                                    Long.MAX_VALUE },
                            new int[] { 0, Integer.MAX_VALUE, Integer.MIN_VALUE, -1, 0, 42, Integer.MAX_VALUE, Integer.MIN_VALUE, -1 }));
        }

        @ParameterizedTest(name = "long[][] {0} -> {1}")
        @MethodSource("longMatrices")
        void longMatricesNarrowValuesAndReplaceNullRows(long[][] input, int[][] expected) {
            assertArrayEquals(expected, Arrays.toInt(input));
        }

        private static Stream<Arguments> longMatrices() {
            return Stream.of(//
                    Arguments.of(null, new int[0][]), Arguments.of(new long[0][], new int[0][]),
                    Arguments.of(new long[][] { { 1L, Integer.MAX_VALUE + 1L }, null, {}, { -5L } }, new int[][] { { 1, Integer.MIN_VALUE }, {}, {}, { -5 } }));
        }

        @ParameterizedTest(name = "long[][][] {0} -> {1}")
        @MethodSource("longCubes")
        void longCubesNarrowValuesAndReplaceNullPlanes(long[][][] input, int[][][] expected) {
            assertArrayEquals(expected, Arrays.toInt(input));
        }

        private static Stream<Arguments> longCubes() {
            return Stream.of(//
                    Arguments.of(null, new int[0][][]), Arguments.of(new long[0][][], new int[0][][]),
                    Arguments.of(new long[][][] { { { 10L, -20L }, null }, null, {}, { { Long.MAX_VALUE } } },
                            new int[][][] { { { 10, -20 }, {} }, {}, {}, { { -1 } } }));
        }

        @ParameterizedTest(name = "float[] {0} -> {1}")
        @MethodSource("floatVectors")
        void floatsTruncateOrSaturateToInt(float[] input, int[] expected) {
            assertArrayEquals(expected, Arrays.toInt(input));
        }

        private static Stream<Arguments> floatVectors() {
            return Stream.of(//
                    Arguments.of(null, new int[0]), Arguments.of(new float[0], new int[0]), Arguments.of(new float[] { 1f }, new int[] { 1 }),
                    Arguments.of(new float[] { 1.7f, -1.7f, 1.0f, -1.0f, 0.5f, -0.5f, 3.2f, -3.9f }, new int[] { 1, -1, 1, -1, 0, 0, 3, -3 }),
                    Arguments.of(new float[] { Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY, 1e30f, -1e30f },
                            new int[] { 0, Integer.MAX_VALUE, Integer.MIN_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE }));
        }

        @ParameterizedTest(name = "float[][] {0} -> {1}")
        @MethodSource("floatMatrices")
        void floatMatricesRetainRowOrderAndReplaceNullRows(float[][] input, int[][] expected) {
            assertArrayEquals(expected, Arrays.toInt(input));
        }

        private static Stream<Arguments> floatMatrices() {
            return Stream.of(//
                    Arguments.of(null, new int[0][]), Arguments.of(new float[0][], new int[0][]),
                    Arguments.of(new float[][] { { 1.5f, 2.5f }, { 3.5f, 4.5f } }, new int[][] { { 1, 2 }, { 3, 4 } }),
                    Arguments.of(new float[][] { { Float.NaN, 1.9f }, null, {} }, new int[][] { { 0, 1 }, {}, {} }));
        }

        @ParameterizedTest(name = "float[][][] {0} -> {1}")
        @MethodSource("floatCubes")
        void floatCubesRetainPlaneOrderAndReplaceNullPlanes(float[][][] input, int[][][] expected) {
            assertArrayEquals(expected, Arrays.toInt(input));
        }

        private static Stream<Arguments> floatCubes() {
            return Stream.of(//
                    Arguments.of(null, new int[0][][]), Arguments.of(new float[0][][], new int[0][][]),
                    Arguments.of(new float[][][] { { { 1.5f, 2.5f } } }, new int[][][] { { { 1, 2 } } }),
                    Arguments.of(new float[][][] { { { Float.POSITIVE_INFINITY } }, null, {} }, new int[][][] { { { Integer.MAX_VALUE } }, {}, {} }));
        }

        @ParameterizedTest(name = "double[] {0} -> {1}")
        @MethodSource("doubleVectors")
        void doublesTruncateOrSaturateToInt(double[] input, int[] expected) {
            assertArrayEquals(expected, Arrays.toInt(input));
        }

        private static Stream<Arguments> doubleVectors() {
            return Stream.of(//
                    Arguments.of(null, new int[0]), Arguments.of(new double[0], new int[0]), Arguments.of(new double[] { 1d }, new int[] { 1 }),
                    Arguments.of(new double[] { 1.7, -1.7, 1.0, -1.0, 0.5, -0.5, 3.9 }, new int[] { 1, -1, 1, -1, 0, 0, 3 }),
                    Arguments.of(new double[] { Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, 1e30, -1e30 },
                            new int[] { 0, Integer.MAX_VALUE, Integer.MIN_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE }));
        }

        @ParameterizedTest(name = "double[][] {0} -> {1}")
        @MethodSource("doubleMatrices")
        void doubleMatricesRetainRowOrderAndReplaceNullRows(double[][] input, int[][] expected) {
            assertArrayEquals(expected, Arrays.toInt(input));
        }

        private static Stream<Arguments> doubleMatrices() {
            return Stream.of(//
                    Arguments.of(null, new int[0][]), Arguments.of(new double[0][], new int[0][]),
                    Arguments.of(new double[][] { { 1.9, 2.9 }, { 3.9, 4.9 } }, new int[][] { { 1, 2 }, { 3, 4 } }),
                    Arguments.of(new double[][] { { Double.NaN, 1.9 }, null, {} }, new int[][] { { 0, 1 }, {}, {} }));
        }

        @ParameterizedTest(name = "double[][][] {0} -> {1}")
        @MethodSource("doubleCubes")
        void doubleCubesRetainPlaneOrderAndReplaceNullPlanes(double[][][] input, int[][][] expected) {
            assertArrayEquals(expected, Arrays.toInt(input));
        }

        private static Stream<Arguments> doubleCubes() {
            return Stream.of(//
                    Arguments.of(null, new int[0][][]), Arguments.of(new double[0][][], new int[0][][]),
                    Arguments.of(new double[][][] { { { 1.9, 2.9 } } }, new int[][][] { { { 1, 2 } } }),
                    Arguments.of(new double[][][] { { { Double.NEGATIVE_INFINITY } }, null, {} }, new int[][][] { { { Integer.MIN_VALUE } }, {}, {} }));
        }
    }

    @Nested
    class ToLongTests {

        @ParameterizedTest(name = "byte[] {0} -> {1}")
        @MethodSource("byteVectors")
        void bytesWidenToSignedLongs(byte[] input, long[] expected) {
            assertArrayEquals(expected, Arrays.toLong(input));
        }

        private static Stream<Arguments> byteVectors() {
            return Stream.of(//
                    Arguments.of(null, new long[0]), Arguments.of(new byte[0], new long[0]), Arguments.of(new byte[] { 1 }, new long[] { 1 }),
                    Arguments.of(new byte[] { Byte.MIN_VALUE, -1, 0, 1, Byte.MAX_VALUE }, new long[] { Byte.MIN_VALUE, -1, 0, 1, Byte.MAX_VALUE }));
        }

        @ParameterizedTest(name = "byte[][] {0} -> {1}")
        @MethodSource("byteMatrices")
        void byteMatricesRetainRowOrderAndReplaceNullRows(byte[][] input, long[][] expected) {
            assertArrayEquals(expected, Arrays.toLong(input));
        }

        private static Stream<Arguments> byteMatrices() {
            return Stream.of(//
                    Arguments.of(null, new long[0][]), Arguments.of(new byte[0][], new long[0][]),
                    Arguments.of(new byte[][] { { 1, 2 }, { 3, 4 } }, new long[][] { { 1, 2 }, { 3, 4 } }),
                    Arguments.of(new byte[][] { { -1, 1 }, null, {} }, new long[][] { { -1, 1 }, {}, {} }));
        }

        @ParameterizedTest(name = "byte[][][] {0} -> {1}")
        @MethodSource("byteCubes")
        void byteCubesRetainPlaneOrderAndReplaceNullPlanes(byte[][][] input, long[][][] expected) {
            assertArrayEquals(expected, Arrays.toLong(input));
        }

        private static Stream<Arguments> byteCubes() {
            return Stream.of(//
                    Arguments.of(null, new long[0][][]), Arguments.of(new byte[0][][], new long[0][][]),
                    Arguments.of(new byte[][][] { { { 1, 2 } } }, new long[][][] { { { 1, 2 } } }),
                    Arguments.of(new byte[][][] { { { -1 } }, null, {} }, new long[][][] { { { -1 } }, {}, {} }));
        }

        @ParameterizedTest(name = "short[] {0} -> {1}")
        @MethodSource("shortVectors")
        void shortsWidenToSignedLongs(short[] input, long[] expected) {
            assertArrayEquals(expected, Arrays.toLong(input));
        }

        private static Stream<Arguments> shortVectors() {
            return Stream.of(//
                    Arguments.of(null, new long[0]), Arguments.of(new short[0], new long[0]), Arguments.of(new short[] { 1 }, new long[] { 1 }),
                    Arguments.of(new short[] { Short.MIN_VALUE, -1, 0, 10, Short.MAX_VALUE }, new long[] { Short.MIN_VALUE, -1, 0, 10, Short.MAX_VALUE }));
        }

        @ParameterizedTest(name = "short[][] {0} -> {1}")
        @MethodSource("shortMatrices")
        void shortMatricesRetainRowOrderAndReplaceNullRows(short[][] input, long[][] expected) {
            assertArrayEquals(expected, Arrays.toLong(input));
        }

        private static Stream<Arguments> shortMatrices() {
            return Stream.of(//
                    Arguments.of(null, new long[0][]), Arguments.of(new short[0][], new long[0][]),
                    Arguments.of(new short[][] { { 10, 20 }, { 30, 40 } }, new long[][] { { 10, 20 }, { 30, 40 } }),
                    Arguments.of(new short[][] { { -1, 1 }, null, {} }, new long[][] { { -1, 1 }, {}, {} }));
        }

        @ParameterizedTest(name = "short[][][] {0} -> {1}")
        @MethodSource("shortCubes")
        void shortCubesRetainPlaneOrderAndReplaceNullPlanes(short[][][] input, long[][][] expected) {
            assertArrayEquals(expected, Arrays.toLong(input));
        }

        private static Stream<Arguments> shortCubes() {
            return Stream.of(//
                    Arguments.of(null, new long[0][][]), Arguments.of(new short[0][][], new long[0][][]),
                    Arguments.of(new short[][][] { { { 10, 20 } } }, new long[][][] { { { 10, 20 } } }),
                    Arguments.of(new short[][][] { { { -1 } }, null, {} }, new long[][][] { { { -1 } }, {}, {} }));
        }

        @ParameterizedTest(name = "int[] {0} -> {1}")
        @MethodSource("intVectors")
        void intsWidenToSignedLongs(int[] input, long[] expected) {
            assertArrayEquals(expected, Arrays.toLong(input));
        }

        private static Stream<Arguments> intVectors() {
            return Stream.of(//
                    Arguments.of(null, new long[0]), Arguments.of(new int[0], new long[0]), Arguments.of(new int[] { 1 }, new long[] { 1 }), Arguments.of(
                            new int[] { Integer.MIN_VALUE, -1, 0, 100, Integer.MAX_VALUE }, new long[] { Integer.MIN_VALUE, -1, 0, 100, Integer.MAX_VALUE }));
        }

        @ParameterizedTest(name = "int[][] {0} -> {1}")
        @MethodSource("intMatrices")
        void intMatricesRetainRowOrderAndReplaceNullRows(int[][] input, long[][] expected) {
            assertArrayEquals(expected, Arrays.toLong(input));
        }

        private static Stream<Arguments> intMatrices() {
            return Stream.of(//
                    Arguments.of(null, new long[0][]), Arguments.of(new int[0][], new long[0][]),
                    Arguments.of(new int[][] { { 10, 20 }, { 30, 40 } }, new long[][] { { 10, 20 }, { 30, 40 } }),
                    Arguments.of(new int[][] { { -1, Integer.MAX_VALUE }, null, {} }, new long[][] { { -1, Integer.MAX_VALUE }, {}, {} }));
        }

        @ParameterizedTest(name = "int[][][] {0} -> {1}")
        @MethodSource("intCubes")
        void intCubesRetainPlaneOrderAndReplaceNullPlanes(int[][][] input, long[][][] expected) {
            assertArrayEquals(expected, Arrays.toLong(input));
        }

        private static Stream<Arguments> intCubes() {
            return Stream.of(//
                    Arguments.of(null, new long[0][][]), Arguments.of(new int[0][][], new long[0][][]),
                    Arguments.of(new int[][][] { { { 100, 200 } } }, new long[][][] { { { 100, 200 } } }),
                    Arguments.of(new int[][][] { { { -1 } }, null, {} }, new long[][][] { { { -1 } }, {}, {} }));
        }

        @ParameterizedTest(name = "float[] {0} -> {1}")
        @MethodSource("floatVectors")
        void floatsTruncateOrSaturateToLong(float[] input, long[] expected) {
            assertArrayEquals(expected, Arrays.toLong(input));
        }

        private static Stream<Arguments> floatVectors() {
            return Stream.of(//
                    Arguments.of(null, new long[0]), Arguments.of(new float[0], new long[0]), Arguments.of(new float[] { 1f }, new long[] { 1 }),
                    Arguments.of(new float[] { 1.7f, -1.7f, 0.5f, -0.5f, 3.2f }, new long[] { 1, -1, 0, 0, 3 }), Arguments
                            .of(new float[] { Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY }, new long[] { 0, Long.MAX_VALUE, Long.MIN_VALUE }));
        }

        @ParameterizedTest(name = "float[][] {0} -> {1}")
        @MethodSource("floatMatrices")
        void floatMatricesRetainRowOrderAndReplaceNullRows(float[][] input, long[][] expected) {
            assertArrayEquals(expected, Arrays.toLong(input));
        }

        private static Stream<Arguments> floatMatrices() {
            return Stream.of(//
                    Arguments.of(null, new long[0][]), Arguments.of(new float[0][], new long[0][]),
                    Arguments.of(new float[][] { { 1.5f, 2.5f }, { 3.5f, 4.5f } }, new long[][] { { 1, 2 }, { 3, 4 } }),
                    Arguments.of(new float[][] { { Float.NaN, 2.5f }, null, {} }, new long[][] { { 0, 2 }, {}, {} }));
        }

        @ParameterizedTest(name = "float[][][] {0} -> {1}")
        @MethodSource("floatCubes")
        void floatCubesRetainPlaneOrderAndReplaceNullPlanes(float[][][] input, long[][][] expected) {
            assertArrayEquals(expected, Arrays.toLong(input));
        }

        private static Stream<Arguments> floatCubes() {
            return Stream.of(//
                    Arguments.of(null, new long[0][][]), Arguments.of(new float[0][][], new long[0][][]),
                    Arguments.of(new float[][][] { { { 1.5f, 2.5f } } }, new long[][][] { { { 1, 2 } } }),
                    Arguments.of(new float[][][] { { { Float.POSITIVE_INFINITY } }, null, {} }, new long[][][] { { { Long.MAX_VALUE } }, {}, {} }));
        }

        @ParameterizedTest(name = "double[] {0} -> {1}")
        @MethodSource("doubleVectors")
        void doublesTruncateOrSaturateToLong(double[] input, long[] expected) {
            assertArrayEquals(expected, Arrays.toLong(input));
        }

        private static Stream<Arguments> doubleVectors() {
            return Stream.of(//
                    Arguments.of(null, new long[0]), Arguments.of(new double[0], new long[0]), Arguments.of(new double[] { 1d }, new long[] { 1 }),
                    Arguments.of(new double[] { 1.7, -1.7, 0.5, -0.5, 3.9, -2.1 }, new long[] { 1, -1, 0, 0, 3, -2 }), Arguments.of(
                            new double[] { Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY }, new long[] { 0, Long.MAX_VALUE, Long.MIN_VALUE }));
        }

        @ParameterizedTest(name = "double[][] {0} -> {1}")
        @MethodSource("doubleMatrices")
        void doubleMatricesRetainRowOrderAndReplaceNullRows(double[][] input, long[][] expected) {
            assertArrayEquals(expected, Arrays.toLong(input));
        }

        private static Stream<Arguments> doubleMatrices() {
            return Stream.of(//
                    Arguments.of(null, new long[0][]), Arguments.of(new double[0][], new long[0][]),
                    Arguments.of(new double[][] { { 1.9, 2.9 }, { 3.9, 4.9 } }, new long[][] { { 1, 2 }, { 3, 4 } }),
                    Arguments.of(new double[][] { { Double.NaN, 2.5 }, null, {} }, new long[][] { { 0, 2 }, {}, {} }));
        }

        @ParameterizedTest(name = "double[][][] {0} -> {1}")
        @MethodSource("doubleCubes")
        void doubleCubesRetainPlaneOrderAndReplaceNullPlanes(double[][][] input, long[][][] expected) {
            assertArrayEquals(expected, Arrays.toLong(input));
        }

        private static Stream<Arguments> doubleCubes() {
            return Stream.of(//
                    Arguments.of(null, new long[0][][]), Arguments.of(new double[0][][], new long[0][][]),
                    Arguments.of(new double[][][] { { { 1.9, 2.9 } } }, new long[][][] { { { 1, 2 } } }),
                    Arguments.of(new double[][][] { { { Double.POSITIVE_INFINITY } }, null, {} }, new long[][][] { { { Long.MAX_VALUE } }, {}, {} }));
        }
    }

    @Nested
    class ToFloatTests {

        // IEEE-754 round-to-nearest-even halfway points for float overflow and underflow.
        private static final double OVERFLOW_TIE = 0x1.ffffffp127; // Float.MAX_VALUE + 0.5 * Math.ulp(Float.MAX_VALUE)
        private static final double UNDERFLOW_TIE = 0x1p-150; // halfway between 0 and Float.MIN_VALUE

        private static final double[] SPECIAL_AND_EXTREME_DOUBLES = { Double.NEGATIVE_INFINITY, -Double.MAX_VALUE, -1e300, -1.5, -1e-300, -0.0, 0.0,
                Double.MIN_VALUE, 1e-300, 0.1, 2.25, 1e300, Double.MAX_VALUE, Double.POSITIVE_INFINITY, Double.NaN };
        private static final float[] EXPECTED_SPECIAL_AND_EXTREME_FLOATS = { Float.NEGATIVE_INFINITY, Float.NEGATIVE_INFINITY, Float.NEGATIVE_INFINITY, -1.5f,
                -0.0f, -0.0f, 0.0f, 0.0f, 0.0f, 0.1f, 2.25f, Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY, Float.NaN };

        private static final double[] ROUNDING_BOUNDARY_DOUBLES = { Math.nextUp((double) Float.MAX_VALUE), Math.nextDown(OVERFLOW_TIE), OVERFLOW_TIE, 1e-40,
                Math.nextUp(UNDERFLOW_TIE), UNDERFLOW_TIE, -Math.nextUp((double) Float.MAX_VALUE), -Math.nextDown(OVERFLOW_TIE), -OVERFLOW_TIE, -1e-40,
                -Math.nextUp(UNDERFLOW_TIE), -UNDERFLOW_TIE };
        private static final float[] EXPECTED_ROUNDING_BOUNDARY_FLOATS = { Float.MAX_VALUE, Float.MAX_VALUE, Float.POSITIVE_INFINITY, 1e-40f, Float.MIN_VALUE,
                0.0f, -Float.MAX_VALUE, -Float.MAX_VALUE, Float.NEGATIVE_INFINITY, -1e-40f, -Float.MIN_VALUE, -0.0f };

        @ParameterizedTest(name = "byte[] {0} -> {1}")
        @MethodSource("byteVectors")
        void floatsRepresentByteValuesExactly(byte[] input, float[] expected) {
            assertArrayEquals(expected, Arrays.toFloat(input));
        }

        private static Stream<Arguments> byteVectors() {
            return Stream.of(//
                    Arguments.of(null, new float[0]), Arguments.of(new byte[0], new float[0]), Arguments.of(new byte[] { 1 }, new float[] { 1 }),
                    Arguments.of(new byte[] { Byte.MIN_VALUE, -1, 0, 1, Byte.MAX_VALUE }, new float[] { Byte.MIN_VALUE, -1, 0, 1, Byte.MAX_VALUE }));
        }

        @ParameterizedTest(name = "byte[][] {0} -> {1}")
        @MethodSource("byteMatrices")
        void byteMatricesRetainRowOrderAndReplaceNullRows(byte[][] input, float[][] expected) {
            assertArrayEquals(expected, Arrays.toFloat(input));
        }

        private static Stream<Arguments> byteMatrices() {
            return Stream.of(//
                    Arguments.of(null, new float[0][]), Arguments.of(new byte[0][], new float[0][]),
                    Arguments.of(new byte[][] { { 1, 2 }, { 3, 4 } }, new float[][] { { 1, 2 }, { 3, 4 } }),
                    Arguments.of(new byte[][] { { 1, -1 }, null, {} }, new float[][] { { 1, -1 }, {}, {} }));
        }

        @ParameterizedTest(name = "byte[][][] {0} -> {1}")
        @MethodSource("byteCubes")
        void byteCubesRetainPlaneOrderAndReplaceNullPlanes(byte[][][] input, float[][][] expected) {
            assertArrayEquals(expected, Arrays.toFloat(input));
        }

        private static Stream<Arguments> byteCubes() {
            return Stream.of(//
                    Arguments.of(null, new float[0][][]), Arguments.of(new byte[0][][], new float[0][][]),
                    Arguments.of(new byte[][][] { { { 1, 2 } } }, new float[][][] { { { 1, 2 } } }),
                    Arguments.of(new byte[][][] { { { -1 } }, null, {} }, new float[][][] { { { -1 } }, {}, {} }));
        }

        @ParameterizedTest(name = "short[] {0} -> {1}")
        @MethodSource("shortVectors")
        void floatsRepresentShortValuesExactly(short[] input, float[] expected) {
            assertArrayEquals(expected, Arrays.toFloat(input));
        }

        private static Stream<Arguments> shortVectors() {
            return Stream.of(//
                    Arguments.of(null, new float[0]), Arguments.of(new short[0], new float[0]), Arguments.of(new short[] { 1 }, new float[] { 1 }),
                    Arguments.of(new short[] { Short.MIN_VALUE, -1, 10, Short.MAX_VALUE }, new float[] { Short.MIN_VALUE, -1, 10, Short.MAX_VALUE }));
        }

        @ParameterizedTest(name = "short[][] {0} -> {1}")
        @MethodSource("shortMatrices")
        void shortMatricesRetainRowOrderAndReplaceNullRows(short[][] input, float[][] expected) {
            assertArrayEquals(expected, Arrays.toFloat(input));
        }

        private static Stream<Arguments> shortMatrices() {
            return Stream.of(//
                    Arguments.of(null, new float[0][]), Arguments.of(new short[0][], new float[0][]),
                    Arguments.of(new short[][] { { 10, 20 }, { 30, 40 } }, new float[][] { { 10, 20 }, { 30, 40 } }),
                    Arguments.of(new short[][] { { -1, 1 }, null, {} }, new float[][] { { -1, 1 }, {}, {} }));
        }

        @ParameterizedTest(name = "short[][][] {0} -> {1}")
        @MethodSource("shortCubes")
        void shortCubesRetainPlaneOrderAndReplaceNullPlanes(short[][][] input, float[][][] expected) {
            assertArrayEquals(expected, Arrays.toFloat(input));
        }

        private static Stream<Arguments> shortCubes() {
            return Stream.of(//
                    Arguments.of(null, new float[0][][]), Arguments.of(new short[0][][], new float[0][][]),
                    Arguments.of(new short[][][] { { { 10, 20 } } }, new float[][][] { { { 10, 20 } } }),
                    Arguments.of(new short[][][] { { { -1 } }, null, {} }, new float[][][] { { { -1 } }, {}, {} }));
        }

        @ParameterizedTest(name = "int[] {0} -> {1}")
        @MethodSource("intVectors")
        void intsRoundToTheNearestRepresentableFloat(int[] input, float[] expected) {
            assertArrayEquals(expected, Arrays.toFloat(input));
        }

        private static Stream<Arguments> intVectors() {
            return Stream.of(//
                    Arguments.of(null, new float[0]), Arguments.of(new int[0], new float[0]), Arguments.of(new int[] { 1 }, new float[] { 1 }),
                    Arguments.of(new int[] { Integer.MIN_VALUE, -1, 0, 100, Integer.MAX_VALUE }, new float[] { Integer.MIN_VALUE, -1, 0, 100, 0x1.0p31f }),
                    Arguments.of(new int[] { 16_777_216, 16_777_217, 16_777_218 }, new float[] { 16_777_216, 16_777_216, 16_777_218 }));
        }

        @ParameterizedTest(name = "int[][] {0} -> {1}")
        @MethodSource("intMatrices")
        void intMatricesRetainRowOrderAndReplaceNullRows(int[][] input, float[][] expected) {
            assertArrayEquals(expected, Arrays.toFloat(input));
        }

        private static Stream<Arguments> intMatrices() {
            return Stream.of(//
                    Arguments.of(null, new float[0][]), Arguments.of(new int[0][], new float[0][]),
                    Arguments.of(new int[][] { { 1, 2 }, { 3, 4 } }, new float[][] { { 1, 2 }, { 3, 4 } }),
                    Arguments.of(new int[][] { { -1, 1 }, null, {} }, new float[][] { { -1, 1 }, {}, {} }));
        }

        @ParameterizedTest(name = "int[][][] {0} -> {1}")
        @MethodSource("intCubes")
        void intCubesRetainPlaneOrderAndReplaceNullPlanes(int[][][] input, float[][][] expected) {
            assertArrayEquals(expected, Arrays.toFloat(input));
        }

        private static Stream<Arguments> intCubes() {
            return Stream.of(//
                    Arguments.of(null, new float[0][][]), Arguments.of(new int[0][][], new float[0][][]),
                    Arguments.of(new int[][][] { { { 100, 200 } } }, new float[][][] { { { 100, 200 } } }),
                    Arguments.of(new int[][][] { { { -1 } }, null, {} }, new float[][][] { { { -1 } }, {}, {} }));
        }

        @ParameterizedTest(name = "long[] {0} -> {1}")
        @MethodSource("longVectors")
        void longsRoundToTheNearestRepresentableFloat(long[] input, float[] expected) {
            assertArrayEquals(expected, Arrays.toFloat(input));
        }

        private static Stream<Arguments> longVectors() {
            return Stream.of(//
                    Arguments.of(null, new float[0]), Arguments.of(new long[0], new float[0]), Arguments.of(new long[] { 1L }, new float[] { 1 }),
                    // Both Long.MIN_VALUE and Long.MAX_VALUE widen to finite floats per JLS.
                    Arguments.of(new long[] { Long.MIN_VALUE, -1L, 0L, 1000L, Long.MAX_VALUE }, new float[] { -0x1.0p63f, -1, 0, 1000, 0x1.0p63f }),
                    Arguments.of(new long[] { 16_777_216L, 16_777_217L }, new float[] { 16_777_216, 16_777_216 }));
        }

        @ParameterizedTest(name = "long[][] {0} -> {1}")
        @MethodSource("longMatrices")
        void longMatricesRetainRowOrderAndReplaceNullRows(long[][] input, float[][] expected) {
            assertArrayEquals(expected, Arrays.toFloat(input));
        }

        private static Stream<Arguments> longMatrices() {
            return Stream.of(//
                    Arguments.of(null, new float[0][]), Arguments.of(new long[0][], new float[0][]),
                    Arguments.of(new long[][] { { 1000L, 2000L }, { 3000L, 4000L } }, new float[][] { { 1000, 2000 }, { 3000, 4000 } }),
                    Arguments.of(new long[][] { { -1L, 1L }, null, {} }, new float[][] { { -1, 1 }, {}, {} }));
        }

        @ParameterizedTest(name = "long[][][] {0} -> {1}")
        @MethodSource("longCubes")
        void longCubesRetainPlaneOrderAndReplaceNullPlanes(long[][][] input, float[][][] expected) {
            assertArrayEquals(expected, Arrays.toFloat(input));
        }

        private static Stream<Arguments> longCubes() {
            return Stream.of(//
                    Arguments.of(null, new float[0][][]), Arguments.of(new long[0][][], new float[0][][]),
                    Arguments.of(new long[][][] { { { 1000L, 2000L } } }, new float[][][] { { { 1000, 2000 } } }),
                    Arguments.of(new long[][][] { { { -1L } }, null, {} }, new float[][][] { { { -1 } }, {}, {} }));
        }

        @ParameterizedTest(name = "double[] {0} -> {1}")
        @MethodSource("doubleVectors")
        void doublesNarrowWithRoundingSignedZerosAndSpecialValues(double[] input, float[] expected) {
            // Without a delta, assertArrayEquals compares float bits so 0.0f and -0.0f remain distinct.
            assertArrayEquals(expected, Arrays.toFloat(input));
        }

        private static Stream<Arguments> doubleVectors() {
            return Stream.of(//
                    Arguments.of(null, new float[0]), Arguments.of(new double[0], new float[0]),
                    Arguments.of(SPECIAL_AND_EXTREME_DOUBLES, EXPECTED_SPECIAL_AND_EXTREME_FLOATS),
                    Arguments.of(ROUNDING_BOUNDARY_DOUBLES, EXPECTED_ROUNDING_BOUNDARY_FLOATS));
        }

        @ParameterizedTest(name = "double[][] {0} -> {1}")
        @MethodSource("doubleMatrices")
        void doubleMatricesNarrowValuesAndReplaceNullRows(double[][] input, float[][] expected) {
            assertArrayEquals(expected, Arrays.toFloat(input));
        }

        private static Stream<Arguments> doubleMatrices() {
            return Stream.of(//
                    Arguments.of(null, new float[0][]), Arguments.of(new double[0][], new float[0][]),
                    Arguments.of(new double[][] { { 1.5, -2.5 }, null, {}, { Double.POSITIVE_INFINITY } },
                            new float[][] { { 1.5f, -2.5f }, {}, {}, { Float.POSITIVE_INFINITY } }),
                    Arguments.of(new double[][] { SPECIAL_AND_EXTREME_DOUBLES, null }, new float[][] { EXPECTED_SPECIAL_AND_EXTREME_FLOATS, {} }),
                    Arguments.of(new double[][] { ROUNDING_BOUNDARY_DOUBLES }, new float[][] { EXPECTED_ROUNDING_BOUNDARY_FLOATS }));
        }

        @ParameterizedTest(name = "double[][][] {0} -> {1}")
        @MethodSource("doubleCubes")
        void doubleCubesNarrowValuesAndReplaceNullPlanes(double[][][] input, float[][][] expected) {
            assertArrayEquals(expected, Arrays.toFloat(input));
        }

        private static Stream<Arguments> doubleCubes() {
            return Stream.of(//
                    Arguments.of(null, new float[0][][]), Arguments.of(new double[0][][], new float[0][][]),
                    Arguments.of(new double[][][] { { { 1.25, -0.0 }, null }, null, {}, { { Double.MAX_VALUE } } },
                            new float[][][] { { { 1.25f, -0.0f }, {} }, {}, {}, { { Float.POSITIVE_INFINITY } } }),
                    Arguments.of(new double[][][] { { SPECIAL_AND_EXTREME_DOUBLES, null }, null },
                            new float[][][] { { EXPECTED_SPECIAL_AND_EXTREME_FLOATS, {} }, {} }),
                    Arguments.of(new double[][][] { { ROUNDING_BOUNDARY_DOUBLES } }, new float[][][] { { EXPECTED_ROUNDING_BOUNDARY_FLOATS } }));
        }
    }

    @Nested
    class ToDoubleTests {

        @ParameterizedTest(name = "byte[] {0} -> {1}")
        @MethodSource("byteVectors")
        void doublesRepresentByteValuesExactly(byte[] input, double[] expected) {
            assertArrayEquals(expected, Arrays.toDouble(input));
        }

        private static Stream<Arguments> byteVectors() {
            return Stream.of(//
                    Arguments.of(null, new double[0]), Arguments.of(new byte[0], new double[0]), Arguments.of(new byte[] { 1 }, new double[] { 1 }),
                    Arguments.of(new byte[] { Byte.MIN_VALUE, -1, 0, 1, Byte.MAX_VALUE }, new double[] { Byte.MIN_VALUE, -1, 0, 1, Byte.MAX_VALUE }));
        }

        @ParameterizedTest(name = "byte[][] {0} -> {1}")
        @MethodSource("byteMatrices")
        void byteMatricesRetainRowOrderAndReplaceNullRows(byte[][] input, double[][] expected) {
            assertArrayEquals(expected, Arrays.toDouble(input));
        }

        private static Stream<Arguments> byteMatrices() {
            return Stream.of(//
                    Arguments.of(null, new double[0][]), Arguments.of(new byte[0][], new double[0][]),
                    Arguments.of(new byte[][] { { 1, 2 }, { 3, 4 } }, new double[][] { { 1, 2 }, { 3, 4 } }),
                    Arguments.of(new byte[][] { { -1, 1 }, null, {} }, new double[][] { { -1, 1 }, {}, {} }));
        }

        @ParameterizedTest(name = "byte[][][] {0} -> {1}")
        @MethodSource("byteCubes")
        void byteCubesRetainPlaneOrderAndReplaceNullPlanes(byte[][][] input, double[][][] expected) {
            assertArrayEquals(expected, Arrays.toDouble(input));
        }

        private static Stream<Arguments> byteCubes() {
            return Stream.of(//
                    Arguments.of(null, new double[0][][]), Arguments.of(new byte[0][][], new double[0][][]),
                    Arguments.of(new byte[][][] { { { 1, 2 } } }, new double[][][] { { { 1, 2 } } }),
                    Arguments.of(new byte[][][] { { { -1 } }, null, {} }, new double[][][] { { { -1 } }, {}, {} }));
        }

        @ParameterizedTest(name = "short[] {0} -> {1}")
        @MethodSource("shortVectors")
        void doublesRepresentShortValuesExactly(short[] input, double[] expected) {
            assertArrayEquals(expected, Arrays.toDouble(input));
        }

        private static Stream<Arguments> shortVectors() {
            return Stream.of(//
                    Arguments.of(null, new double[0]), Arguments.of(new short[0], new double[0]), Arguments.of(new short[] { 1 }, new double[] { 1 }),
                    Arguments.of(new short[] { Short.MIN_VALUE, -1, 10, Short.MAX_VALUE }, new double[] { Short.MIN_VALUE, -1, 10, Short.MAX_VALUE }));
        }

        @ParameterizedTest(name = "short[][] {0} -> {1}")
        @MethodSource("shortMatrices")
        void shortMatricesRetainRowOrderAndReplaceNullRows(short[][] input, double[][] expected) {
            assertArrayEquals(expected, Arrays.toDouble(input));
        }

        private static Stream<Arguments> shortMatrices() {
            return Stream.of(//
                    Arguments.of(null, new double[0][]), Arguments.of(new short[0][], new double[0][]),
                    Arguments.of(new short[][] { { 10, 20 }, { 30, 40 } }, new double[][] { { 10, 20 }, { 30, 40 } }),
                    Arguments.of(new short[][] { { -1, 1 }, null, {} }, new double[][] { { -1, 1 }, {}, {} }));
        }

        @ParameterizedTest(name = "short[][][] {0} -> {1}")
        @MethodSource("shortCubes")
        void shortCubesRetainPlaneOrderAndReplaceNullPlanes(short[][][] input, double[][][] expected) {
            assertArrayEquals(expected, Arrays.toDouble(input));
        }

        private static Stream<Arguments> shortCubes() {
            return Stream.of(//
                    Arguments.of(null, new double[0][][]), Arguments.of(new short[0][][], new double[0][][]),
                    Arguments.of(new short[][][] { { { 10, 20 } } }, new double[][][] { { { 10, 20 } } }),
                    Arguments.of(new short[][][] { { { -1 } }, null, {} }, new double[][][] { { { -1 } }, {}, {} }));
        }

        @ParameterizedTest(name = "int[] {0} -> {1}")
        @MethodSource("intVectors")
        void doublesRepresentIntValuesExactly(int[] input, double[] expected) {
            assertArrayEquals(expected, Arrays.toDouble(input));
        }

        private static Stream<Arguments> intVectors() {
            return Stream.of(//
                    Arguments.of(null, new double[0]), Arguments.of(new int[0], new double[0]), Arguments.of(new int[] { 1 }, new double[] { 1 }),
                    Arguments.of(new int[] { Integer.MIN_VALUE, -1, 0, 1, 100, Integer.MAX_VALUE },
                            new double[] { Integer.MIN_VALUE, -1, 0, 1, 100, Integer.MAX_VALUE }));
        }

        @ParameterizedTest(name = "int[][] {0} -> {1}")
        @MethodSource("intMatrices")
        void intMatricesRetainRowOrderAndReplaceNullRows(int[][] input, double[][] expected) {
            assertArrayEquals(expected, Arrays.toDouble(input));
        }

        private static Stream<Arguments> intMatrices() {
            return Stream.of(//
                    Arguments.of(null, new double[0][]), Arguments.of(new int[0][], new double[0][]),
                    Arguments.of(new int[][] { { 1, 2 }, { 3, 4 } }, new double[][] { { 1, 2 }, { 3, 4 } }),
                    Arguments.of(new int[][] { { -1, 1 }, null, {} }, new double[][] { { -1, 1 }, {}, {} }));
        }

        @ParameterizedTest(name = "int[][][] {0} -> {1}")
        @MethodSource("intCubes")
        void intCubesRetainPlaneOrderAndReplaceNullPlanes(int[][][] input, double[][][] expected) {
            assertArrayEquals(expected, Arrays.toDouble(input));
        }

        private static Stream<Arguments> intCubes() {
            return Stream.of(//
                    Arguments.of(null, new double[0][][]), Arguments.of(new int[0][][], new double[0][][]),
                    Arguments.of(new int[][][] { { { 100, 200 } } }, new double[][][] { { { 100, 200 } } }),
                    Arguments.of(new int[][][] { { { -1 } }, null, {} }, new double[][][] { { { -1 } }, {}, {} }));
        }

        @ParameterizedTest(name = "long[] {0} -> {1}")
        @MethodSource("longVectors")
        void longsRoundToTheNearestRepresentableDouble(long[] input, double[] expected) {
            assertArrayEquals(expected, Arrays.toDouble(input));
        }

        private static Stream<Arguments> longVectors() {
            // 2^53 is exact, 2^53 + 1 rounds to 2^53 (round-to-even), and 2^53 + 2 is exact.
            final long pow53 = 1L << 53;
            return Stream.of(//
                    Arguments.of(null, new double[0]), Arguments.of(new long[0], new double[0]), Arguments.of(new long[] { 1L }, new double[] { 1 }),
                    Arguments.of(new long[] { 1000L, 2000L, 3000L }, new double[] { 1000, 2000, 3000 }),
                    Arguments.of(new long[] { Long.MIN_VALUE, Long.MAX_VALUE }, new double[] { Long.MIN_VALUE, 0x1.0p63 }),
                    Arguments.of(new long[] { pow53, pow53 + 1L, pow53 + 2L }, new double[] { pow53, pow53, pow53 + 2L }));
        }

        @ParameterizedTest(name = "long[][] {0} -> {1}")
        @MethodSource("longMatrices")
        void longMatricesRetainRowOrderAndReplaceNullRows(long[][] input, double[][] expected) {
            assertArrayEquals(expected, Arrays.toDouble(input));
        }

        private static Stream<Arguments> longMatrices() {
            return Stream.of(//
                    Arguments.of(null, new double[0][]), Arguments.of(new long[0][], new double[0][]),
                    Arguments.of(new long[][] { { 1000L, 2000L }, { 3000L, 4000L } }, new double[][] { { 1000, 2000 }, { 3000, 4000 } }),
                    Arguments.of(new long[][] { { -1L, 1L }, null, {} }, new double[][] { { -1, 1 }, {}, {} }));
        }

        @ParameterizedTest(name = "long[][][] {0} -> {1}")
        @MethodSource("longCubes")
        void longCubesRetainPlaneOrderAndReplaceNullPlanes(long[][][] input, double[][][] expected) {
            assertArrayEquals(expected, Arrays.toDouble(input));
        }

        private static Stream<Arguments> longCubes() {
            return Stream.of(//
                    Arguments.of(null, new double[0][][]), Arguments.of(new long[0][][], new double[0][][]),
                    Arguments.of(new long[][][] { { { 1000L, 2000L } } }, new double[][][] { { { 1000, 2000 } } }),
                    Arguments.of(new long[][][] { { { -1L } }, null, {} }, new double[][][] { { { -1 } }, {}, {} }));
        }

        @ParameterizedTest(name = "float[] {0} -> {1}")
        @MethodSource("floatVectors")
        void floatsWidenToDoubleWithoutRounding(float[] input, double[] expected) {
            assertArrayEquals(expected, Arrays.toDouble(input));
        }

        private static Stream<Arguments> floatVectors() {
            return Stream.of(//
                    Arguments.of(null, new double[0]), Arguments.of(new float[0], new double[0]), Arguments.of(new float[] { 1f }, new double[] { 1 }),
                    Arguments.of(new float[] { 1.5f, 2.5f, 3.5f }, new double[] { 1.5, 2.5, 3.5 }),
                    Arguments.of(new float[] { 1.0f, -1.0f, -0.0f, 0.0f, Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY },
                            new double[] { 1.0, -1.0, -0.0, 0.0, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY }));
        }

        @ParameterizedTest(name = "float[][] {0} -> {1}")
        @MethodSource("floatMatrices")
        void floatMatricesRetainRowOrderAndReplaceNullRows(float[][] input, double[][] expected) {
            assertArrayEquals(expected, Arrays.toDouble(input));
        }

        private static Stream<Arguments> floatMatrices() {
            return Stream.of(//
                    Arguments.of(null, new double[0][]), Arguments.of(new float[0][], new double[0][]),
                    Arguments.of(new float[][] { { 1.5f, 2.5f }, { 3.5f, 4.5f } }, new double[][] { { 1.5, 2.5 }, { 3.5, 4.5 } }),
                    Arguments.of(new float[][] { { 1.5f, -1.5f }, null, {} }, new double[][] { { 1.5, -1.5 }, {}, {} }));
        }

        @ParameterizedTest(name = "float[][][] {0} -> {1}")
        @MethodSource("floatCubes")
        void floatCubesRetainPlaneOrderAndReplaceNullPlanes(float[][][] input, double[][][] expected) {
            assertArrayEquals(expected, Arrays.toDouble(input));
        }

        private static Stream<Arguments> floatCubes() {
            return Stream.of(//
                    Arguments.of(null, new double[0][][]), Arguments.of(new float[0][][], new double[0][][]),
                    Arguments.of(new float[][][] { { { 1.5f, 2.5f } } }, new double[][][] { { { 1.5, 2.5 } } }),
                    Arguments.of(new float[][][] { { { 1.5f } }, null, {} }, new double[][][] { { { 1.5 } }, {}, {} }));
        }
    }

    @Nested
    class ConversionContractTests {

        @Test
        void charConversionPreservesPairedAndUnpairedSurrogates() {
            final char[] units = { 'A', (char) 0xD83D, (char) 0xDE00, (char) 0xD800, Character.MAX_VALUE };
            final int[] widened = Arrays.toInt(units);

            assertArrayEquals(new int[] { 65, 55357, 56832, 55296, 65535 }, widened);
            assertArrayEquals(units, Arrays.toChar(widened));
        }

        @Test
        void nullAndEmptyInputsShareCanonicalEmptyArraysAcrossDepths() {
            assertSame(Arrays.toInt((long[]) null), Arrays.toInt(new long[0]));
            assertSame(Arrays.toInt((long[][]) null), Arrays.toInt(new long[0][]));
            assertSame(Arrays.toInt((long[][][]) null), Arrays.toInt(new long[0][][]));

            assertSame(Arrays.toFloat((double[]) null), Arrays.toFloat(new double[0]));
            assertSame(Arrays.toFloat((double[][]) null), Arrays.toFloat(new double[0][]));
            assertSame(Arrays.toFloat((double[][][]) null), Arrays.toFloat(new double[0][][]));
        }
    }
}
