/*
 * Copyright (c) 2019, Haiyang Li.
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

import java.util.Objects;

import com.landawn.abacus.annotation.MayReturnNull;

/**
 * Two- and three-dimensional coordinates paired with a value.
 *
 * <p>{@link D2} groups two-dimensional variants (coordinates {@code x}, {@code y}) and {@link D3}
 * groups three-dimensional variants (coordinates {@code x}, {@code y}, {@code z}). The first
 * type in a record name describes every coordinate. The second describes the value.</p>
 *
 * <pre>{@code
 * Points.D2.IntDoublePoint reading = Points.D2.IntDoublePoint.of(3, 4, 12.5);
 * assert reading.x() == 3 && reading.y() == 4 && reading.value() == 12.5;
 * Points.D3.DoubleObjPoint<String> marker = Points.D3.DoubleObjPoint.of(1.5, 2.5, 3.5, "station");
 * assert marker.z() == 3.5 && marker.value().equals("station");
 * }</pre>
 *
 * <p>Each {@code of} factory takes its arguments in the same order as the canonical record
 * constructor, with the value last. Both store the arguments as received, without validation
 * or normalization. The {@code double} components accept infinities, {@code NaN}, and signed zero.
 * Object payloads may be {@code null}.</p>
 *
 * <p>Choose {@code long} coordinates for large integer identifiers. Java converts arguments
 * to the declared parameter types before the call. Converting a {@code long} to a {@code double}
 * can make distinct coordinates compare equal beyond 2<sup>53</sup>.</p>
 *
 * <pre>{@code
 * long x = 1L << 53;
 * assert Points.D2.DoubleIntPoint.of(x, 0, 7).equals(Points.D2.DoubleIntPoint.of(x + 1, 0, 7));
 * assert !Points.D2.LongIntPoint.of(x, 0, 7).equals(Points.D2.LongIntPoint.of(x + 1, 0, 7));
 * }</pre>
 *
 * <p>Primitive-valued records are immutable and thread-safe. An object-valued record
 * retains the original payload reference, so thread safety also depends on that object.</p>
 *
 * <h2>Equality and hashing</h2>
 * <p>Equality for {@code double} components follows {@link Double#compare(double, double)}.
 * All {@code NaN} bit patterns compare equal, while {@code 0.0} and {@code -0.0} are distinct. A point holding
 * {@code -0.0} therefore will not match an otherwise identical point holding {@code 0.0} as a
 * {@link java.util.HashMap} key or {@link java.util.HashSet} element.</p>
 *
 * <p>Equality requires the same record class and compares every coordinate and the payload.
 * Generic type arguments do not participate. For example, an {@code IntObjPoint<Number>} and an
 * {@code IntObjPoint<Integer>} in {@link D2} are equal when they have the same coordinates and
 * both hold the integer {@code 7}. The corresponding {@link D2.IntIntPoint} is a different class.</p>
 *
 * <p>Object-valued points compare coordinates before comparing payloads. Distinct coordinates
 * therefore skip a potentially expensive payload comparison. Matching coordinates use
 * {@link Objects#equals(Object, Object)} for payloads, so arrays compare by identity.
 * If a payload uses its contents for equality, keep those contents stable while the point is
 * a map key or set member.</p>
 *
 * <p>Use the point itself as the key. Two unequal points can have the same hash code.
 * The hash mixes all coordinates and the payload to reduce collisions on regularly spaced
 * grids and between measurements at the same location. Primitive {@code long} and {@code double}
 * values are mixed before folding them into 32 bits. Hash codes are intended for in-memory
 * lookups and may change between library versions.</p>
 *
 * <pre>{@code
 * int[] samples = {1, 2};
 * Points.D2.IntObjPoint<int[]> reading = Points.D2.IntObjPoint.of(3, 4, samples);
 * assert reading.value() == samples;
 * assert reading.equals(Points.D2.IntObjPoint.of(3, 4, samples));
 * assert !reading.equals(Points.D2.IntObjPoint.of(3, 4, samples.clone()));
 * }</pre>
 *
 * @see D2
 * @see D3
 */
public final class Points {

    // With a constant payload, 31 * x + y gives (x, y) and (x + 1, y - 31) the same hash.
    // Pack small coordinates into one term without overlap. When a hash adds several terms,
    // multiply each by a different large odd prime to break up systematic collisions.
    private static final long X_PRIME = 0x9e3779b185ebca87L;
    private static final long Y_PRIME = 0xc2b2ae3d27d4eb4fL;
    private static final long Z_PRIME = 0x165667b19e3779f9L;
    private static final long V_PRIME = 0x85ebca77c2b2ae63L;

    /** Prevents instantiation of this namespace class. */
    private Points() {
        // utility class.
    }

    // Equivalent to Double.compare(a, b) == 0 (+0.0 != -0.0, all NaN bit patterns equal)
    // while keeping the common bit-equal path to a single raw-bit comparison.
    private static boolean doubleEquals(final double a, final double b) {
        return Double.doubleToRawLongBits(a) == Double.doubleToRawLongBits(b) || (Double.isNaN(a) && Double.isNaN(b));
    }

    // Adapt the MurmurHash3 finalizer to end with a 15-bit shift. A 16-bit shift would be
    // undone by HashMap's spread step, clustering packed points with varying y and value.
    private static int mix32(int h) {
        h = (h ^ (h >>> 16)) * 0x85ebca6b;
        h = (h ^ (h >>> 13)) * 0xc2b2ae35;
        return h ^ (h >>> 15);
    }

    // MurmurHash3 64-bit finalizer returning the mixed upper 32 bits.
    private static int mix64(long h) {
        h = (h ^ (h >>> 33)) * 0xff51afd7ed558ccdL;
        h = (h ^ (h >>> 33)) * 0xc4ceb9fe1a85ec53L;
        return (int) (h >>> 32);
    }

    // Shared 1-multiply 64-bit finalizer for terms already mixed with distinct primes and rotations.
    private static int finishHash64(long h) {
        h = (h ^ (h >>> 33)) * 0xff51afd7ed558ccdL;
        return (int) (h >>> 32);
    }

    private static int pointHash(final byte x, final byte y, final byte value) {
        return mix32((x & 0xFF) | ((y & 0xFF) << 8) | ((value & 0xFF) << 16));
    }

    private static int pointHash(final byte x, final byte y, final byte z, final byte value) {
        return mix32((x & 0xFF) | ((y & 0xFF) << 8) | ((z & 0xFF) << 16) | (value << 24));
    }

    private static int pointHash(final byte x, final byte y, final int valueHash) {
        return mix64((x & 0xFFL) | ((y & 0xFFL) << 8) | ((long) valueHash << 32));
    }

    private static int pointHash(final byte x, final byte y, final byte z, final int valueHash) {
        return mix64((x & 0xFFL) | ((y & 0xFFL) << 8) | ((z & 0xFFL) << 16) | ((long) valueHash << 32));
    }

    private static int pointHash(final byte x, final byte y, final long value) {
        final long coords = (x & 0xFFL) | ((y & 0xFFL) << 8);
        return finishHash64(coords * X_PRIME + Long.rotateRight(value * V_PRIME, 49));
    }

    private static int pointHash(final byte x, final byte y, final byte z, final long value) {
        final long coords = (x & 0xFFL) | ((y & 0xFFL) << 8) | ((z & 0xFFL) << 16);
        return finishHash64(coords * X_PRIME + Long.rotateRight(value * V_PRIME, 49));
    }

    private static int pointHash(final int x, final int y, final long value) {
        final long xy = (x & 0xFFFF_FFFFL) | ((long) y << 32);
        return finishHash64(xy * X_PRIME + Long.rotateRight(value * V_PRIME, 49));
    }

    private static int pointHash(final int x, final int y, final int z, final int valueHash) {
        final long xy = (x & 0xFFFF_FFFFL) | ((long) y << 32);
        final long zv = (z & 0xFFFF_FFFFL) | ((long) valueHash << 32);
        return finishHash64(xy * X_PRIME + Long.rotateRight(zv * Y_PRIME, 17));
    }

    private static int pointHash(final int x, final int y, final int z, final long value) {
        final long xy = (x & 0xFFFF_FFFFL) | ((long) y << 32);
        return finishHash64(xy * X_PRIME + Long.rotateRight(z * Z_PRIME, 17) + Long.rotateRight(value * V_PRIME, 49));
    }

    private static int pointHash(final long x, final long y, final long value) {
        return finishHash64(x * X_PRIME + Long.rotateRight(y * Y_PRIME, 17) + Long.rotateRight(value * V_PRIME, 49));
    }

    private static int pointHash(final long x, final long y, final long z, final long value) {
        return finishHash64(x * X_PRIME + Long.rotateRight(y * Y_PRIME, 17) + Long.rotateRight(z * Z_PRIME, 34) + Long.rotateRight(value * V_PRIME, 49));
    }

    private static int pointHash(final double x, final double y, final long value) {
        // Canonicalize NaNs for hashing while preserving the distinction between signed zeros.
        return pointHash(Double.doubleToLongBits(x), Double.doubleToLongBits(y), value);
    }

    private static int pointHash(final double x, final double y, final double z, final long value) {
        // Canonicalize NaNs for hashing while preserving the distinction between signed zeros.
        return pointHash(Double.doubleToLongBits(x), Double.doubleToLongBits(y), Double.doubleToLongBits(z), value);
    }

    // Match record formatting even when a non-null payload's toString() returns null.
    private static String payloadText(final Object value) {
        return Objects.requireNonNullElse(String.valueOf(value), "null");
    }

    // Appending directly avoids a temporary String per double.
    private static StringBuilder pointText(final int capacity, final String prefix, final double x, final double y) {
        return new StringBuilder(capacity).append(prefix).append(x).append(", y=").append(y).append(", value=");
    }

    private static StringBuilder pointText(final int capacity, final String prefix, final double x, final double y, final double z) {
        return new StringBuilder(capacity).append(prefix).append(x).append(", y=").append(y).append(", z=").append(z).append(", value=");
    }

    /**
     * Namespace for two-dimensional point/value records.
     *
     * <p>The nested records cover common coordinate widths ({@code byte}, {@code int}, {@code long},
     * and {@code double}) together with primitive or object payload types so callers can choose a
     * compact carrier without defining a custom type. Object-valued variants retain their payload
     * references without defensive copying.</p>
     *
     * @see D3
     */
    public static final class D2 {

        /** Prevents instantiation of this namespace class. */
        private D2() {
            // utility class.
        }

        /**
         * Represents an immutable two-dimensional point with byte coordinates and a byte value.
         * Both coordinates and the value use the byte range (-128 to 127).
         *
         * <p>All instances are immutable and thread-safe.</p>
         *
         * @param x the x-coordinate of this point
         * @param y the y-coordinate of this point
         * @param value the value associated with this point
         * @see Points.D3.ByteBytePoint
         */
        @com.landawn.abacus.annotation.Immutable
        public record ByteBytePoint(byte x, byte y, byte value) implements Immutable {

            /**
             * Creates a point at {@code (x, y)} with the specified value.
             *
             * <p><b>Usage Examples:</b></p>
             * <pre>{@code
             * var point = Points.D2.ByteBytePoint.of((byte) 10, (byte) 20, (byte) 5);
             * assert point.x() == 10 && point.y() == 20 && point.value() == 5;
             *
             * var edge = Points.D2.ByteBytePoint.of((byte) -128, (byte) -128, (byte) -128);
             * assert edge.x() == -128 && edge.value() == -128;
             * }</pre>
             *
             * @param x the x-coordinate of the point
             * @param y the y-coordinate of the point
             * @param value the byte value associated with the point
             * @return a new ByteBytePoint instance with the specified coordinates and value, never {@code null}
             */
            public static ByteBytePoint of(final byte x, final byte y, final byte value) {
                return new ByteBytePoint(x, y, value);
            }

            @Override
            public int hashCode() {
                return pointHash(x, y, value);
            }
        }

        /**
         * Represents an immutable two-dimensional point with byte coordinates and an integer value.
         * This record is useful when coordinates are constrained to byte range (-128 to 127)
         * but the associated value requires the full integer range.
         *
         * <p>All instances are immutable and thread-safe.</p>
         *
         * @param x the x-coordinate of this point
         * @param y the y-coordinate of this point
         * @param value the value associated with this point
         * @see Points.D3.ByteIntPoint
         */
        @com.landawn.abacus.annotation.Immutable
        public record ByteIntPoint(byte x, byte y, int value) implements Immutable {

            /**
             * Creates a point at {@code (x, y)} with the specified value.
             *
             * <p><b>Usage Examples:</b></p>
             * <pre>{@code
             * var point = Points.D2.ByteIntPoint.of((byte) 5, (byte) 10, 1000);
             * assert point.x() == 5 && point.y() == 10 && point.value() == 1000;
             *
             * var edge = Points.D2.ByteIntPoint.of((byte) -128, (byte) 127, Integer.MIN_VALUE);
             * assert edge.x() == -128 && edge.value() == Integer.MIN_VALUE;
             * }</pre>
             *
             * @param x the x-coordinate of the point
             * @param y the y-coordinate of the point
             * @param value the integer value associated with the point
             * @return a new ByteIntPoint instance with the specified coordinates and value, never {@code null}
             */
            public static ByteIntPoint of(final byte x, final byte y, final int value) {
                return new ByteIntPoint(x, y, value);
            }

            @Override
            public int hashCode() {
                return pointHash(x, y, value);
            }
        }

        /**
         * Represents an immutable two-dimensional point with byte coordinates and a long value.
         * This record is useful when coordinates are constrained to byte range (-128 to 127)
         * but the associated value requires the full long integer range.
         *
         * <p>All instances are immutable and thread-safe.</p>
         *
         * @param x the x-coordinate of this point
         * @param y the y-coordinate of this point
         * @param value the value associated with this point
         * @see Points.D3.ByteLongPoint
         */
        @com.landawn.abacus.annotation.Immutable
        public record ByteLongPoint(byte x, byte y, long value) implements Immutable {

            /**
             * Creates a point at {@code (x, y)} with the specified value.
             *
             * <p><b>Usage Examples:</b></p>
             * <pre>{@code
             * var point = Points.D2.ByteLongPoint.of((byte) 3, (byte) 7, 1_000_000_000L);
             * assert point.x() == 3 && point.y() == 7 && point.value() == 1_000_000_000L;
             *
             * var edge = Points.D2.ByteLongPoint.of((byte) -128, (byte) -128, Long.MIN_VALUE);
             * assert edge.x() == -128 && edge.value() == Long.MIN_VALUE;
             * }</pre>
             *
             * @param x the x-coordinate of the point
             * @param y the y-coordinate of the point
             * @param value the long value associated with the point
             * @return a new ByteLongPoint instance with the specified coordinates and value, never {@code null}
             */
            public static ByteLongPoint of(final byte x, final byte y, final long value) {
                return new ByteLongPoint(x, y, value);
            }

            @Override
            public int hashCode() {
                return pointHash(x, y, value);
            }
        }

        /**
         * Represents an immutable two-dimensional point with byte coordinates and a double-precision floating-point value.
         * This record is useful when coordinates are constrained to byte range (-128 to 127)
         * but the associated value requires floating-point precision.
         *
         * <p>All instances are immutable and thread-safe.</p>
         *
         * <p>Equality uses {@link Double#compare(double, double)} for the {@code double} value.
         * All {@code NaN} values compare equal, and the two signed zeros are distinct.</p>
         *
         * @param x the x-coordinate of this point
         * @param y the y-coordinate of this point
         * @param value the value associated with this point
         * @see Points.D3.ByteDoublePoint
         */
        @com.landawn.abacus.annotation.Immutable
        public record ByteDoublePoint(byte x, byte y, double value) implements Immutable {

            /**
             * Creates a point at {@code (x, y)} with the specified value.
             * All {@code double} components accept signed zero, infinities, and {@code NaN}.
             *
             * <p><b>Usage Examples:</b></p>
             * <pre>{@code
             * var point = Points.D2.ByteDoublePoint.of((byte) 2, (byte) 4, 3.14159);
             * assert point.x() == 2 && point.y() == 4 && point.value() == 3.14159;
             *
             * var edge = Points.D2.ByteDoublePoint.of((byte) -128, (byte) 127, Double.NaN);
             * assert edge.x() == -128 && Double.isNaN(edge.value());
             * }</pre>
             *
             * @param x the x-coordinate of the point
             * @param y the y-coordinate of the point
             * @param value the double value associated with the point
             * @return a new ByteDoublePoint instance with the specified coordinates and value, never {@code null}
             */
            public static ByteDoublePoint of(final byte x, final byte y, final double value) {
                return new ByteDoublePoint(x, y, value);
            }

            @Override
            public boolean equals(final Object obj) {
                if (this == obj) {
                    return true;
                }

                return obj instanceof ByteDoublePoint other && x == other.x && y == other.y && doubleEquals(value, other.value);
            }

            @Override
            public int hashCode() {
                return pointHash(x, y, Double.doubleToLongBits(value));
            }
        }

        /**
         * Represents a two-dimensional point with byte coordinates and an object payload.
         *
         * <p>The point retains the original payload reference. Arrays compare by identity.
         * Mutating a payload can change the point's equality and hash code. Safe concurrent
         * use depends on the payload's thread safety.</p>
         *
         * @param <T> the type of the value object associated with this point
         * @param x the x-coordinate of this point
         * @param y the y-coordinate of this point
         * @param value the value associated with this point, possibly {@code null}
         * @see Points.D3.ByteObjPoint
         */
        public record ByteObjPoint<T>(byte x, byte y, @MayReturnNull T value) {

            /**
             * Creates a point at {@code (x, y)} that retains the supplied value reference.
             * The {@code value()} accessor returns the same reference, including {@code null}.
             *
             * <p><b>Usage Examples:</b></p>
             * <pre>{@code
             * Points.D2.ByteObjPoint<String> point = Points.D2.ByteObjPoint.of((byte) 1, (byte) 2, "label");
             * assert point.x() == 1 && point.y() == 2 && point.value().equals("label");
             *
             * Points.D2.ByteObjPoint<String> edge = Points.D2.ByteObjPoint.of((byte) -128, (byte) 127, null);
             * assert edge.value() == null;
             * }</pre>
             *
             * @param <T> the type of the value associated with the point
             * @param x the x-coordinate of the point
             * @param y the y-coordinate of the point
             * @param value the object value associated with the point, may be {@code null}
             * @return a new ByteObjPoint instance with the specified coordinates and value, never {@code null}
             */
            public static <T> ByteObjPoint<T> of(final byte x, final byte y, final T value) {
                return new ByteObjPoint<>(x, y, value);
            }

            @Override
            public boolean equals(final Object obj) {
                if (this == obj) {
                    return true;
                }

                return obj instanceof ByteObjPoint<?> other && x == other.x && y == other.y && Objects.equals(value, other.value);
            }

            @Override
            public int hashCode() {
                return pointHash(x, y, Objects.hashCode(value));
            }
        }

        /**
         * Represents an immutable two-dimensional point with integer coordinates and a byte value.
         * This record is useful when coordinates require the full integer range
         * but the associated value is constrained to byte range (-128 to 127).
         *
         * <p>All instances are immutable and thread-safe.</p>
         *
         * @param x the x-coordinate of this point
         * @param y the y-coordinate of this point
         * @param value the value associated with this point
         * @see Points.D3.IntBytePoint
         */
        @com.landawn.abacus.annotation.Immutable
        public record IntBytePoint(int x, int y, byte value) implements Immutable {

            /**
             * Creates a point at {@code (x, y)} with the specified value.
             *
             * <p><b>Usage Examples:</b></p>
             * <pre>{@code
             * var point = Points.D2.IntBytePoint.of(100, 200, (byte) 10);
             * assert point.x() == 100 && point.y() == 200 && point.value() == 10;
             *
             * var edge = Points.D2.IntBytePoint.of(Integer.MIN_VALUE, Integer.MAX_VALUE, (byte) -128);
             * assert edge.x() == Integer.MIN_VALUE && edge.value() == -128;
             * }</pre>
             *
             * @param x the x-coordinate of the point
             * @param y the y-coordinate of the point
             * @param value the byte value associated with the point
             * @return a new IntBytePoint instance with the specified coordinates and value, never {@code null}
             */
            public static IntBytePoint of(final int x, final int y, final byte value) {
                return new IntBytePoint(x, y, value);
            }

            @Override
            public int hashCode() {
                return pointHash(x, y, value);
            }
        }

        /**
         * Represents an immutable two-dimensional point with integer coordinates and an integer value.
         * This record is a general-purpose integer-based point type for
         * coordinate systems and grid operations.
         *
         * <p>All instances are immutable and thread-safe.</p>
         *
         * @param x the x-coordinate of this point
         * @param y the y-coordinate of this point
         * @param value the value associated with this point
         * @see Points.D3.IntIntPoint
         */
        @com.landawn.abacus.annotation.Immutable
        public record IntIntPoint(int x, int y, int value) implements Immutable {

            /**
             * Creates a point at {@code (x, y)} with the specified value.
             *
             * <p><b>Usage Examples:</b></p>
             * <pre>{@code
             * var point = Points.D2.IntIntPoint.of(100, 200, 300);
             * assert point.x() == 100 && point.y() == 200 && point.value() == 300;
             *
             * var edge = Points.D2.IntIntPoint.of(Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE);
             * assert edge.x() == Integer.MIN_VALUE && edge.value() == Integer.MIN_VALUE;
             * }</pre>
             *
             * @param x the x-coordinate of the point
             * @param y the y-coordinate of the point
             * @param value the integer value associated with the point
             * @return a new IntIntPoint instance with the specified coordinates and value, never {@code null}
             */
            public static IntIntPoint of(final int x, final int y, final int value) {
                return new IntIntPoint(x, y, value);
            }

            @Override
            public int hashCode() {
                return pointHash(x, y, value);
            }
        }

        /**
         * Represents an immutable two-dimensional point with integer coordinates and a long value.
         * This record is useful when coordinates fit within the integer range
         * but the associated value requires the full long integer range.
         *
         * <p>All instances are immutable and thread-safe.</p>
         *
         * @param x the x-coordinate of this point
         * @param y the y-coordinate of this point
         * @param value the value associated with this point
         * @see Points.D3.IntLongPoint
         */
        @com.landawn.abacus.annotation.Immutable
        public record IntLongPoint(int x, int y, long value) implements Immutable {

            /**
             * Creates a point at {@code (x, y)} with the specified value.
             *
             * <p><b>Usage Examples:</b></p>
             * <pre>{@code
             * var point = Points.D2.IntLongPoint.of(50, 75, 10_000_000_000L);
             * assert point.x() == 50 && point.y() == 75 && point.value() == 10_000_000_000L;
             *
             * var edge = Points.D2.IntLongPoint.of(Integer.MIN_VALUE, Integer.MAX_VALUE, Long.MIN_VALUE);
             * assert edge.x() == Integer.MIN_VALUE && edge.value() == Long.MIN_VALUE;
             * }</pre>
             *
             * @param x the x-coordinate of the point
             * @param y the y-coordinate of the point
             * @param value the long value associated with the point
             * @return a new IntLongPoint instance with the specified coordinates and value, never {@code null}
             */
            public static IntLongPoint of(final int x, final int y, final long value) {
                return new IntLongPoint(x, y, value);
            }

            @Override
            public int hashCode() {
                return pointHash(x, y, value);
            }
        }

        /**
         * Represents an immutable two-dimensional point with integer coordinates and a double-precision floating-point value.
         * This record is useful when coordinates fit within the integer range
         * but the associated value requires floating-point precision.
         *
         * <p>All instances are immutable and thread-safe.</p>
         *
         * <p>Equality uses {@link Double#compare(double, double)} for the {@code double} value.
         * All {@code NaN} values compare equal, and the two signed zeros are distinct.</p>
         *
         * @param x the x-coordinate of this point
         * @param y the y-coordinate of this point
         * @param value the value associated with this point
         * @see Points.D3.IntDoublePoint
         */
        @com.landawn.abacus.annotation.Immutable
        public record IntDoublePoint(int x, int y, double value) implements Immutable {

            /**
             * Creates a point at {@code (x, y)} with the specified value.
             * All {@code double} components accept signed zero, infinities, and {@code NaN}.
             *
             * <p><b>Usage Examples:</b></p>
             * <pre>{@code
             * var point = Points.D2.IntDoublePoint.of(10, 20, 3.14159);
             * assert point.x() == 10 && point.y() == 20 && point.value() == 3.14159;
             *
             * var edge = Points.D2.IntDoublePoint.of(Integer.MIN_VALUE, Integer.MAX_VALUE, Double.NaN);
             * assert edge.x() == Integer.MIN_VALUE && Double.isNaN(edge.value());
             * }</pre>
             *
             * @param x the x-coordinate of the point
             * @param y the y-coordinate of the point
             * @param value the double value associated with the point
             * @return a new IntDoublePoint instance with the specified coordinates and value, never {@code null}
             */
            public static IntDoublePoint of(final int x, final int y, final double value) {
                return new IntDoublePoint(x, y, value);
            }

            @Override
            public boolean equals(final Object obj) {
                if (this == obj) {
                    return true;
                }

                return obj instanceof IntDoublePoint other && x == other.x && y == other.y && doubleEquals(value, other.value);
            }

            @Override
            public int hashCode() {
                return pointHash(x, y, Double.doubleToLongBits(value));
            }
        }

        /**
         * Represents a two-dimensional point with integer coordinates and an object payload.
         *
         * <p>The point retains the original payload reference. Arrays compare by identity.
         * Mutating a payload can change the point's equality and hash code. Safe concurrent
         * use depends on the payload's thread safety.</p>
         *
         * @param <T> the type of the value object associated with this point
         * @param x the x-coordinate of this point
         * @param y the y-coordinate of this point
         * @param value the value associated with this point, possibly {@code null}
         * @see Points.D3.IntObjPoint
         */
        public record IntObjPoint<T>(int x, int y, @MayReturnNull T value) {

            /**
             * Creates a point at {@code (x, y)} that retains the supplied value reference.
             * The {@code value()} accessor returns the same reference, including {@code null}.
             *
             * <p><b>Usage Examples:</b></p>
             * <pre>{@code
             * Points.D2.IntObjPoint<String> point = Points.D2.IntObjPoint.of(10, 20, "label");
             * assert point.x() == 10 && point.y() == 20 && point.value().equals("label");
             *
             * Points.D2.IntObjPoint<String> edge = Points.D2.IntObjPoint.of(Integer.MIN_VALUE, Integer.MAX_VALUE, null);
             * assert edge.value() == null;
             * }</pre>
             *
             * @param <T> the type of the value associated with the point
             * @param x the x-coordinate of the point
             * @param y the y-coordinate of the point
             * @param value the object value associated with the point, may be {@code null}
             * @return a new IntObjPoint instance with the specified coordinates and value, never {@code null}
             */
            public static <T> IntObjPoint<T> of(final int x, final int y, final T value) {
                return new IntObjPoint<>(x, y, value);
            }

            @Override
            public boolean equals(final Object obj) {
                if (this == obj) {
                    return true;
                }

                return obj instanceof IntObjPoint<?> other && x == other.x && y == other.y && Objects.equals(value, other.value);
            }

            @Override
            public int hashCode() {
                return pointHash(x, y, Objects.hashCode(value));
            }
        }

        /**
         * Represents an immutable two-dimensional point with long coordinates and a byte value.
         * This record is useful when coordinates require the full long integer range
         * but the associated value is constrained to byte range (-128 to 127).
         *
         * <p>All instances are immutable and thread-safe.</p>
         *
         * @param x the x-coordinate of this point
         * @param y the y-coordinate of this point
         * @param value the value associated with this point
         * @see Points.D3.LongBytePoint
         */
        @com.landawn.abacus.annotation.Immutable
        public record LongBytePoint(long x, long y, byte value) implements Immutable {

            /**
             * Creates a point at {@code (x, y)} with the specified value.
             *
             * <p><b>Usage Examples:</b></p>
             * <pre>{@code
             * var point = Points.D2.LongBytePoint.of(1_000_000L, 2_000_000L, (byte) 5);
             * assert point.x() == 1_000_000L && point.y() == 2_000_000L && point.value() == 5;
             *
             * var edge = Points.D2.LongBytePoint.of(Long.MIN_VALUE, Long.MAX_VALUE, (byte) -128);
             * assert edge.x() == Long.MIN_VALUE && edge.value() == -128;
             * }</pre>
             *
             * @param x the x-coordinate of the point
             * @param y the y-coordinate of the point
             * @param value the byte value associated with the point
             * @return a new LongBytePoint instance with the specified coordinates and value, never {@code null}
             */
            public static LongBytePoint of(final long x, final long y, final byte value) {
                return new LongBytePoint(x, y, value);
            }

            @Override
            public int hashCode() {
                return pointHash(x, y, value);
            }
        }

        /**
         * Represents an immutable two-dimensional point with long coordinates and an integer value.
         * This record is useful when coordinates require the full long integer range
         * but the associated value fits within the integer range.
         *
         * <p>All instances are immutable and thread-safe.</p>
         *
         * @param x the x-coordinate of this point
         * @param y the y-coordinate of this point
         * @param value the value associated with this point
         * @see Points.D3.LongIntPoint
         */
        @com.landawn.abacus.annotation.Immutable
        public record LongIntPoint(long x, long y, int value) implements Immutable {

            /**
             * Creates a point at {@code (x, y)} with the specified value.
             *
             * <p><b>Usage Examples:</b></p>
             * <pre>{@code
             * var point = Points.D2.LongIntPoint.of(1_000_000L, 2_000_000L, 500);
             * assert point.x() == 1_000_000L && point.y() == 2_000_000L && point.value() == 500;
             *
             * var edge = Points.D2.LongIntPoint.of(Long.MIN_VALUE, Long.MAX_VALUE, Integer.MIN_VALUE);
             * assert edge.x() == Long.MIN_VALUE && edge.value() == Integer.MIN_VALUE;
             * }</pre>
             *
             * @param x the x-coordinate of the point
             * @param y the y-coordinate of the point
             * @param value the integer value associated with the point
             * @return a new LongIntPoint instance with the specified coordinates and value, never {@code null}
             */
            public static LongIntPoint of(final long x, final long y, final int value) {
                return new LongIntPoint(x, y, value);
            }

            @Override
            public int hashCode() {
                return pointHash(x, y, value);
            }
        }

        /**
         * Represents an immutable two-dimensional point with long coordinates and a long value.
         * This record provides full long integer range for both coordinates and the associated value.
         *
         * <p>All instances are immutable and thread-safe.</p>
         *
         * @param x the x-coordinate of this point
         * @param y the y-coordinate of this point
         * @param value the value associated with this point
         * @see Points.D3.LongLongPoint
         */
        @com.landawn.abacus.annotation.Immutable
        public record LongLongPoint(long x, long y, long value) implements Immutable {

            /**
             * Creates a point at {@code (x, y)} with the specified value.
             *
             * <p><b>Usage Examples:</b></p>
             * <pre>{@code
             * var point = Points.D2.LongLongPoint.of(1_000_000L, 2_000_000L, 3_000_000_000L);
             * assert point.x() == 1_000_000L && point.y() == 2_000_000L && point.value() == 3_000_000_000L;
             *
             * var edge = Points.D2.LongLongPoint.of(Long.MIN_VALUE, Long.MIN_VALUE, Long.MIN_VALUE);
             * assert edge.x() == Long.MIN_VALUE && edge.value() == Long.MIN_VALUE;
             * }</pre>
             *
             * @param x the x-coordinate of the point
             * @param y the y-coordinate of the point
             * @param value the long value associated with the point
             * @return a new LongLongPoint instance with the specified coordinates and value, never {@code null}
             */
            public static LongLongPoint of(final long x, final long y, final long value) {
                return new LongLongPoint(x, y, value);
            }

            @Override
            public int hashCode() {
                return pointHash(x, y, value);
            }
        }

        /**
         * Represents an immutable two-dimensional point with long coordinates and a double-precision floating-point value.
         * This record is useful when coordinates require the full long integer range
         * but the associated value requires floating-point precision.
         *
         * <p>All instances are immutable and thread-safe.</p>
         *
         * <p>Equality uses {@link Double#compare(double, double)} for the {@code double} value.
         * All {@code NaN} values compare equal, and the two signed zeros are distinct.</p>
         *
         * @param x the x-coordinate of this point
         * @param y the y-coordinate of this point
         * @param value the value associated with this point
         * @see Points.D3.LongDoublePoint
         */
        @com.landawn.abacus.annotation.Immutable
        public record LongDoublePoint(long x, long y, double value) implements Immutable {

            /**
             * Creates a point at {@code (x, y)} with the specified value.
             * All {@code double} components accept signed zero, infinities, and {@code NaN}.
             *
             * <p><b>Usage Examples:</b></p>
             * <pre>{@code
             * var point = Points.D2.LongDoublePoint.of(1_000_000L, 2_000_000L, 3.14159);
             * assert point.x() == 1_000_000L && point.y() == 2_000_000L && point.value() == 3.14159;
             *
             * var edge = Points.D2.LongDoublePoint.of(Long.MIN_VALUE, Long.MAX_VALUE, Double.NaN);
             * assert edge.x() == Long.MIN_VALUE && Double.isNaN(edge.value());
             * }</pre>
             *
             * @param x the x-coordinate of the point
             * @param y the y-coordinate of the point
             * @param value the double value associated with the point
             * @return a new LongDoublePoint instance with the specified coordinates and value, never {@code null}
             */
            public static LongDoublePoint of(final long x, final long y, final double value) {
                return new LongDoublePoint(x, y, value);
            }

            @Override
            public boolean equals(final Object obj) {
                if (this == obj) {
                    return true;
                }

                return obj instanceof LongDoublePoint other && x == other.x && y == other.y && doubleEquals(value, other.value);
            }

            @Override
            public int hashCode() {
                return pointHash(x, y, Double.doubleToLongBits(value));
            }
        }

        /**
         * Represents a two-dimensional point with long coordinates and an object payload.
         *
         * <p>The point retains the original payload reference. Arrays compare by identity.
         * Mutating a payload can change the point's equality and hash code. Safe concurrent
         * use depends on the payload's thread safety.</p>
         *
         * @param <T> the type of the value object associated with this point
         * @param x the x-coordinate of this point
         * @param y the y-coordinate of this point
         * @param value the value associated with this point, possibly {@code null}
         * @see Points.D3.LongObjPoint
         */
        public record LongObjPoint<T>(long x, long y, @MayReturnNull T value) {

            /**
             * Creates a point at {@code (x, y)} that retains the supplied value reference.
             * The {@code value()} accessor returns the same reference, including {@code null}.
             *
             * <p><b>Usage Examples:</b></p>
             * <pre>{@code
             * Points.D2.LongObjPoint<String> point = Points.D2.LongObjPoint.of(1_000_000L, 2_000_000L, "marker");
             * assert point.x() == 1_000_000L && point.y() == 2_000_000L && point.value().equals("marker");
             *
             * Points.D2.LongObjPoint<String> edge = Points.D2.LongObjPoint.of(Long.MIN_VALUE, Long.MAX_VALUE, null);
             * assert edge.value() == null;
             * }</pre>
             *
             * @param <T> the type of the value associated with the point
             * @param x the x-coordinate of the point
             * @param y the y-coordinate of the point
             * @param value the object value associated with the point, may be {@code null}
             * @return a new LongObjPoint instance with the specified coordinates and value, never {@code null}
             */
            public static <T> LongObjPoint<T> of(final long x, final long y, final T value) {
                return new LongObjPoint<>(x, y, value);
            }

            @Override
            public boolean equals(final Object obj) {
                if (this == obj) {
                    return true;
                }

                return obj instanceof LongObjPoint<?> other && x == other.x && y == other.y && Objects.equals(value, other.value);
            }

            @Override
            public int hashCode() {
                return pointHash(x, y, Objects.hashCode(value));
            }
        }

        /**
         * Represents an immutable two-dimensional point with double-precision floating-point coordinates and a byte value.
         * This record is useful when coordinates require floating-point precision
         * but the associated value is constrained to byte range (-128 to 127).
         *
         * <p>All instances are immutable and thread-safe.</p>
         *
         * <p>Equality uses {@link Double#compare(double, double)} for {@code double} components.
         * All {@code NaN} values compare equal, and the two signed zeros are distinct.</p>
         *
         * @param x the x-coordinate of this point
         * @param y the y-coordinate of this point
         * @param value the value associated with this point
         * @see Points.D3.DoubleBytePoint
         */
        @com.landawn.abacus.annotation.Immutable
        public record DoubleBytePoint(double x, double y, byte value) implements Immutable {

            /**
             * Creates a point at {@code (x, y)} with the specified value.
             * All {@code double} components accept signed zero, infinities, and {@code NaN}.
             *
             * <p><b>Usage Examples:</b></p>
             * <pre>{@code
             * var point = Points.D2.DoubleBytePoint.of(10.5, 20.7, (byte) 3);
             * assert point.x() == 10.5 && point.y() == 20.7 && point.value() == 3;
             *
             * var edge = Points.D2.DoubleBytePoint.of(Double.NaN, Double.POSITIVE_INFINITY, (byte) -128);
             * assert Double.isNaN(edge.x()) && edge.value() == -128;
             * }</pre>
             *
             * @param x the x-coordinate of the point
             * @param y the y-coordinate of the point
             * @param value the byte value associated with the point
             * @return a new DoubleBytePoint instance with the specified coordinates and value, never {@code null}
             */
            public static DoubleBytePoint of(final double x, final double y, final byte value) {
                return new DoubleBytePoint(x, y, value);
            }

            @Override
            public boolean equals(final Object obj) {
                if (this == obj) {
                    return true;
                }

                return obj instanceof DoubleBytePoint other && value == other.value && doubleEquals(x, other.x) && doubleEquals(y, other.y);
            }

            @Override
            public int hashCode() {
                return pointHash(x, y, value);
            }

            @Override
            public String toString() {
                return pointText(83, "DoubleBytePoint[x=", x, y).append(value).append(']').toString();
            }
        }

        /**
         * Represents an immutable two-dimensional point with double-precision floating-point coordinates and an integer value.
         * This record is useful when coordinates require floating-point precision
         * but the associated value fits within the integer range.
         *
         * <p>All instances are immutable and thread-safe.</p>
         *
         * <p>Equality uses {@link Double#compare(double, double)} for {@code double} components.
         * All {@code NaN} values compare equal, and the two signed zeros are distinct.</p>
         *
         * @param x the x-coordinate of this point
         * @param y the y-coordinate of this point
         * @param value the value associated with this point
         * @see Points.D3.DoubleIntPoint
         */
        @com.landawn.abacus.annotation.Immutable
        public record DoubleIntPoint(double x, double y, int value) implements Immutable {

            /**
             * Creates a point at {@code (x, y)} with the specified value.
             * All {@code double} components accept signed zero, infinities, and {@code NaN}.
             *
             * <p><b>Usage Examples:</b></p>
             * <pre>{@code
             * var point = Points.D2.DoubleIntPoint.of(10.5, 20.7, 100);
             * assert point.x() == 10.5 && point.y() == 20.7 && point.value() == 100;
             *
             * var edge = Points.D2.DoubleIntPoint.of(Double.NEGATIVE_INFINITY, Double.NaN, Integer.MIN_VALUE);
             * assert Double.isNaN(edge.y()) && edge.value() == Integer.MIN_VALUE;
             * }</pre>
             *
             * @param x the x-coordinate of the point
             * @param y the y-coordinate of the point
             * @param value the integer value associated with the point
             * @return a new DoubleIntPoint instance with the specified coordinates and value, never {@code null}
             */
            public static DoubleIntPoint of(final double x, final double y, final int value) {
                return new DoubleIntPoint(x, y, value);
            }

            @Override
            public boolean equals(final Object obj) {
                if (this == obj) {
                    return true;
                }

                return obj instanceof DoubleIntPoint other && value == other.value && doubleEquals(x, other.x) && doubleEquals(y, other.y);
            }

            @Override
            public int hashCode() {
                return pointHash(x, y, value);
            }

            @Override
            public String toString() {
                return pointText(89, "DoubleIntPoint[x=", x, y).append(value).append(']').toString();
            }
        }

        /**
         * Represents an immutable two-dimensional point with double-precision floating-point coordinates and a long value.
         * This record is useful when coordinates require floating-point precision
         * but the associated value requires the full long integer range.
         *
         * <p>All instances are immutable and thread-safe.</p>
         *
         * <p>Equality uses {@link Double#compare(double, double)} for {@code double} components.
         * All {@code NaN} values compare equal, and the two signed zeros are distinct.</p>
         *
         * @param x the x-coordinate of this point
         * @param y the y-coordinate of this point
         * @param value the value associated with this point
         * @see Points.D3.DoubleLongPoint
         */
        @com.landawn.abacus.annotation.Immutable
        public record DoubleLongPoint(double x, double y, long value) implements Immutable {

            /**
             * Creates a point at {@code (x, y)} with the specified value.
             * All {@code double} components accept signed zero, infinities, and {@code NaN}.
             *
             * <p><b>Usage Examples:</b></p>
             * <pre>{@code
             * var point = Points.D2.DoubleLongPoint.of(10.5, 20.7, 1_000_000_000L);
             * assert point.x() == 10.5 && point.y() == 20.7 && point.value() == 1_000_000_000L;
             *
             * var edge = Points.D2.DoubleLongPoint.of(Double.NaN, Double.POSITIVE_INFINITY, Long.MIN_VALUE);
             * assert Double.isNaN(edge.x()) && edge.value() == Long.MIN_VALUE;
             * }</pre>
             *
             * @param x the x-coordinate of the point
             * @param y the y-coordinate of the point
             * @param value the long value associated with the point
             * @return a new DoubleLongPoint instance with the specified coordinates and value, never {@code null}
             */
            public static DoubleLongPoint of(final double x, final double y, final long value) {
                return new DoubleLongPoint(x, y, value);
            }

            @Override
            public boolean equals(final Object obj) {
                if (this == obj) {
                    return true;
                }

                return obj instanceof DoubleLongPoint other && value == other.value && doubleEquals(x, other.x) && doubleEquals(y, other.y);
            }

            @Override
            public int hashCode() {
                return pointHash(x, y, value);
            }

            @Override
            public String toString() {
                return pointText(99, "DoubleLongPoint[x=", x, y).append(value).append(']').toString();
            }
        }

        /**
         * Represents an immutable two-dimensional point with double-precision floating-point coordinates and a double-precision floating-point value.
         * This record provides full double-precision floating-point support for both coordinates and the associated value.
         *
         * <p>All instances are immutable and thread-safe.</p>
         *
         * <p>Equality uses {@link Double#compare(double, double)} for {@code double} components.
         * All {@code NaN} values compare equal, and the two signed zeros are distinct.</p>
         *
         * @param x the x-coordinate of this point
         * @param y the y-coordinate of this point
         * @param value the value associated with this point
         * @see Points.D3.DoubleDoublePoint
         */
        @com.landawn.abacus.annotation.Immutable
        public record DoubleDoublePoint(double x, double y, double value) implements Immutable {

            /**
             * Creates a point at {@code (x, y)} with the specified value.
             * All {@code double} components accept signed zero, infinities, and {@code NaN}.
             *
             * <p><b>Usage Examples:</b></p>
             * <pre>{@code
             * var point = Points.D2.DoubleDoublePoint.of(10.5, 20.7, 3.14159);
             * assert point.x() == 10.5 && point.y() == 20.7 && point.value() == 3.14159;
             *
             * var edge = Points.D2.DoubleDoublePoint.of(Double.NaN, Double.NaN, Double.NaN);
             * assert Double.isNaN(edge.x()) && Double.isNaN(edge.value());
             * }</pre>
             *
             * @param x the x-coordinate of the point
             * @param y the y-coordinate of the point
             * @param value the double value associated with the point
             * @return a new DoubleDoublePoint instance with the specified coordinates and value, never {@code null}
             */
            public static DoubleDoublePoint of(final double x, final double y, final double value) {
                return new DoubleDoublePoint(x, y, value);
            }

            @Override
            public boolean equals(final Object obj) {
                if (this == obj) {
                    return true;
                }

                return obj instanceof DoubleDoublePoint other && doubleEquals(x, other.x) && doubleEquals(y, other.y) && doubleEquals(value, other.value);
            }

            @Override
            public int hashCode() {
                return pointHash(x, y, Double.doubleToLongBits(value));
            }

            @Override
            public String toString() {
                return pointText(105, "DoubleDoublePoint[x=", x, y).append(value).append(']').toString();
            }
        }

        /**
         * Represents a two-dimensional point with double-precision floating-point coordinates and an object payload.
         *
         * <p>The point retains the original payload reference. Arrays compare by identity.
         * Mutating a payload can change the point's equality and hash code. Safe concurrent
         * use depends on the payload's thread safety.</p>
         *
         * <p>Equality uses {@link Double#compare(double, double)} for {@code double} components.
         * All {@code NaN} values compare equal, and the two signed zeros are distinct.</p>
         *
         * @param <T> the type of the value object associated with this point
         * @param x the x-coordinate of this point
         * @param y the y-coordinate of this point
         * @param value the value associated with this point, possibly {@code null}
         * @see Points.D3.DoubleObjPoint
         */
        public record DoubleObjPoint<T>(double x, double y, @MayReturnNull T value) {

            /**
             * Creates a point at {@code (x, y)} that retains the supplied value reference.
             * The {@code value()} accessor returns the same reference, including {@code null}.
             *
             * <p><b>Usage Examples:</b></p>
             * <pre>{@code
             * Points.D2.DoubleObjPoint<String> point = Points.D2.DoubleObjPoint.of(10.5, 20.7, "location");
             * assert point.x() == 10.5 && point.y() == 20.7 && point.value().equals("location");
             *
             * Points.D2.DoubleObjPoint<String> edge = Points.D2.DoubleObjPoint.of(Double.NaN, Double.POSITIVE_INFINITY, null);
             * assert edge.value() == null;
             * }</pre>
             *
             * @param <T> the type of the value associated with the point
             * @param x the x-coordinate of the point
             * @param y the y-coordinate of the point
             * @param value the object value associated with the point, may be {@code null}
             * @return a new DoubleObjPoint instance with the specified coordinates and value, never {@code null}
             */
            public static <T> DoubleObjPoint<T> of(final double x, final double y, final T value) {
                return new DoubleObjPoint<>(x, y, value);
            }

            @Override
            public boolean equals(final Object obj) {
                if (this == obj) {
                    return true;
                }

                return obj instanceof DoubleObjPoint<?> other && doubleEquals(x, other.x) && doubleEquals(y, other.y) && Objects.equals(value, other.value);
            }

            @Override
            public int hashCode() {
                return pointHash(x, y, Objects.hashCode(value));
            }

            @Override
            public String toString() {
                final String valueText = payloadText(value);
                return pointText(78 + valueText.length(), "DoubleObjPoint[x=", x, y).append(valueText).append(']').toString();
            }
        }
    }

    /**
     * Namespace for three-dimensional point/value records.
     *
     * <p>The nested records cover common coordinate widths ({@code byte}, {@code int}, {@code long},
     * and {@code double}) together with primitive or object payload types so callers can choose a
     * compact spatial carrier without defining a custom type. Object-valued variants retain their
     * payload references without defensive copying.</p>
     *
     * @see D2
     */
    public static final class D3 {

        /** Prevents instantiation of this namespace class. */
        private D3() {
            // utility class.
        }

        /**
         * Represents an immutable three-dimensional point with byte coordinates and a byte value.
         * All three coordinates and the value use the byte range (-128 to 127).
         *
         * <p>All instances are immutable and thread-safe.</p>
         *
         * @param x the x-coordinate of this point
         * @param y the y-coordinate of this point
         * @param z the z-coordinate of this point
         * @param value the value associated with this point
         * @see Points.D2.ByteBytePoint
         */
        @com.landawn.abacus.annotation.Immutable
        public record ByteBytePoint(byte x, byte y, byte z, byte value) implements Immutable {

            /**
             * Creates a point at {@code (x, y, z)} with the specified value.
             *
             * <p><b>Usage Examples:</b></p>
             * <pre>{@code
             * var point = Points.D3.ByteBytePoint.of((byte) 10, (byte) 20, (byte) 30, (byte) 5);
             * assert point.x() == 10 && point.y() == 20 && point.z() == 30 && point.value() == 5;
             *
             * var edge = Points.D3.ByteBytePoint.of(Byte.MIN_VALUE, Byte.MAX_VALUE, (byte) 0, Byte.MAX_VALUE);
             * assert edge.x() == Byte.MIN_VALUE && edge.value() == Byte.MAX_VALUE;
             * }</pre>
             *
             * @param x the x-coordinate of the point
             * @param y the y-coordinate of the point
             * @param z the z-coordinate of the point
             * @param value the byte value associated with the point
             * @return a new ByteBytePoint instance with the specified coordinates and value, never {@code null}
             */
            public static ByteBytePoint of(final byte x, final byte y, final byte z, final byte value) {
                return new ByteBytePoint(x, y, z, value);
            }

            @Override
            public int hashCode() {
                return pointHash(x, y, z, value);
            }
        }

        /**
         * Represents an immutable three-dimensional point with byte coordinates and an integer value.
         * This record is useful when coordinates are constrained to byte range (-128 to 127)
         * but the associated value requires the full integer range.
         *
         * <p>All instances are immutable and thread-safe.</p>
         *
         * @param x the x-coordinate of this point
         * @param y the y-coordinate of this point
         * @param z the z-coordinate of this point
         * @param value the value associated with this point
         * @see Points.D2.ByteIntPoint
         */
        @com.landawn.abacus.annotation.Immutable
        public record ByteIntPoint(byte x, byte y, byte z, int value) implements Immutable {

            /**
             * Creates a point at {@code (x, y, z)} with the specified value.
             *
             * <p><b>Usage Examples:</b></p>
             * <pre>{@code
             * var point = Points.D3.ByteIntPoint.of((byte) 5, (byte) 10, (byte) 15, 1000);
             * assert point.x() == 5 && point.y() == 10 && point.z() == 15 && point.value() == 1000;
             *
             * var edge = Points.D3.ByteIntPoint.of(Byte.MIN_VALUE, Byte.MAX_VALUE, (byte) 0, Integer.MIN_VALUE);
             * assert edge.x() == Byte.MIN_VALUE && edge.value() == Integer.MIN_VALUE;
             * }</pre>
             *
             * @param x the x-coordinate of the point
             * @param y the y-coordinate of the point
             * @param z the z-coordinate of the point
             * @param value the integer value associated with the point
             * @return a new ByteIntPoint instance with the specified coordinates and value, never {@code null}
             */
            public static ByteIntPoint of(final byte x, final byte y, final byte z, final int value) {
                return new ByteIntPoint(x, y, z, value);
            }

            @Override
            public int hashCode() {
                return pointHash(x, y, z, value);
            }
        }

        /**
         * Represents an immutable three-dimensional point with byte coordinates and a long value.
         * This record is useful when coordinates are constrained to byte range (-128 to 127)
         * but the associated value requires the full long integer range.
         *
         * <p>All instances are immutable and thread-safe.</p>
         *
         * @param x the x-coordinate of this point
         * @param y the y-coordinate of this point
         * @param z the z-coordinate of this point
         * @param value the value associated with this point
         * @see Points.D2.ByteLongPoint
         */
        @com.landawn.abacus.annotation.Immutable
        public record ByteLongPoint(byte x, byte y, byte z, long value) implements Immutable {

            /**
             * Creates a point at {@code (x, y, z)} with the specified value.
             *
             * <p><b>Usage Examples:</b></p>
             * <pre>{@code
             * var point = Points.D3.ByteLongPoint.of((byte) 3, (byte) 7, (byte) 11, 1000000000L);
             * assert point.x() == 3 && point.y() == 7 && point.z() == 11 && point.value() == 1000000000L;
             *
             * var edge = Points.D3.ByteLongPoint.of(Byte.MIN_VALUE, Byte.MAX_VALUE, (byte) 0, Long.MIN_VALUE);
             * assert edge.x() == Byte.MIN_VALUE && edge.value() == Long.MIN_VALUE;
             * }</pre>
             *
             * @param x the x-coordinate of the point
             * @param y the y-coordinate of the point
             * @param z the z-coordinate of the point
             * @param value the long value associated with the point
             * @return a new ByteLongPoint instance with the specified coordinates and value, never {@code null}
             */
            public static ByteLongPoint of(final byte x, final byte y, final byte z, final long value) {
                return new ByteLongPoint(x, y, z, value);
            }

            @Override
            public int hashCode() {
                return pointHash(x, y, z, value);
            }
        }

        /**
         * Represents an immutable three-dimensional point with byte coordinates and a double-precision floating-point value.
         * This record is useful when coordinates are constrained to byte range (-128 to 127)
         * but the associated value requires floating-point precision.
         *
         * <p>All instances are immutable and thread-safe.</p>
         *
         * <p>Equality uses {@link Double#compare(double, double)} for the {@code double} value.
         * All {@code NaN} values compare equal, and the two signed zeros are distinct.</p>
         *
         * @param x the x-coordinate of this point
         * @param y the y-coordinate of this point
         * @param z the z-coordinate of this point
         * @param value the value associated with this point
         * @see Points.D2.ByteDoublePoint
         */
        @com.landawn.abacus.annotation.Immutable
        public record ByteDoublePoint(byte x, byte y, byte z, double value) implements Immutable {

            /**
             * Creates a point at {@code (x, y, z)} with the specified value.
             * All {@code double} components accept signed zero, infinities, and {@code NaN}.
             *
             * <p><b>Usage Examples:</b></p>
             * <pre>{@code
             * var point = Points.D3.ByteDoublePoint.of((byte) 2, (byte) 4, (byte) 6, 3.14159);
             * assert point.x() == 2 && point.y() == 4 && point.z() == 6 && point.value() == 3.14159;
             *
             * var edge = Points.D3.ByteDoublePoint.of(Byte.MIN_VALUE, Byte.MAX_VALUE, (byte) 0, Double.NaN);
             * assert edge.x() == Byte.MIN_VALUE && Double.isNaN(edge.value());
             * }</pre>
             *
             * @param x the x-coordinate of the point
             * @param y the y-coordinate of the point
             * @param z the z-coordinate of the point
             * @param value the double value associated with the point
             * @return a new ByteDoublePoint instance with the specified coordinates and value, never {@code null}
             */
            public static ByteDoublePoint of(final byte x, final byte y, final byte z, final double value) {
                return new ByteDoublePoint(x, y, z, value);
            }

            @Override
            public boolean equals(final Object obj) {
                if (this == obj) {
                    return true;
                }

                return obj instanceof ByteDoublePoint other && x == other.x && y == other.y && z == other.z && doubleEquals(value, other.value);
            }

            @Override
            public int hashCode() {
                return pointHash(x, y, z, Double.doubleToLongBits(value));
            }
        }

        /**
         * Represents a three-dimensional point with byte coordinates and an object payload.
         *
         * <p>The point retains the original payload reference. Arrays compare by identity.
         * Mutating a payload can change the point's equality and hash code. Safe concurrent
         * use depends on the payload's thread safety.</p>
         *
         * @param <T> the type of the value object associated with this point
         * @param x the x-coordinate of this point
         * @param y the y-coordinate of this point
         * @param z the z-coordinate of this point
         * @param value the value associated with this point, possibly {@code null}
         * @see Points.D2.ByteObjPoint
         */
        public record ByteObjPoint<T>(byte x, byte y, byte z, @MayReturnNull T value) {

            /**
             * Creates a point at {@code (x, y, z)} that retains the supplied value reference.
             * The {@code value()} accessor returns the same reference, including {@code null}.
             *
             * <p><b>Usage Examples:</b></p>
             * <pre>{@code
             * Points.D3.ByteObjPoint<String> point = Points.D3.ByteObjPoint.of((byte) 1, (byte) 2, (byte) 3, "voxel");
             * assert point.x() == 1 && point.y() == 2 && point.z() == 3 && point.value().equals("voxel");
             *
             * Points.D3.ByteObjPoint<String> edge = Points.D3.ByteObjPoint.of(Byte.MIN_VALUE, Byte.MAX_VALUE, (byte) 0, null);
             * assert edge.value() == null;
             * }</pre>
             *
             * @param <T> the type of the value associated with the point
             * @param x the x-coordinate of the point
             * @param y the y-coordinate of the point
             * @param z the z-coordinate of the point
             * @param value the object value associated with the point, may be {@code null}
             * @return a new ByteObjPoint instance with the specified coordinates and value, never {@code null}
             */
            public static <T> ByteObjPoint<T> of(final byte x, final byte y, final byte z, final T value) {
                return new ByteObjPoint<>(x, y, z, value);
            }

            @Override
            public boolean equals(final Object obj) {
                if (this == obj) {
                    return true;
                }

                return obj instanceof ByteObjPoint<?> other && x == other.x && y == other.y && z == other.z && Objects.equals(value, other.value);
            }

            @Override
            public int hashCode() {
                return pointHash(x, y, z, Objects.hashCode(value));
            }
        }

        /**
         * Represents an immutable three-dimensional point with integer coordinates and a byte value.
         * This record is useful when coordinates require the full integer range
         * but the associated value is constrained to byte range (-128 to 127).
         *
         * <p>All instances are immutable and thread-safe.</p>
         *
         * @param x the x-coordinate of this point
         * @param y the y-coordinate of this point
         * @param z the z-coordinate of this point
         * @param value the value associated with this point
         * @see Points.D2.IntBytePoint
         */
        @com.landawn.abacus.annotation.Immutable
        public record IntBytePoint(int x, int y, int z, byte value) implements Immutable {

            /**
             * Creates a point at {@code (x, y, z)} with the specified value.
             *
             * <p><b>Usage Examples:</b></p>
             * <pre>{@code
             * var point = Points.D3.IntBytePoint.of(100, 200, 300, (byte) 10);
             * assert point.x() == 100 && point.y() == 200 && point.z() == 300 && point.value() == 10;
             *
             * var edge = Points.D3.IntBytePoint.of(Integer.MIN_VALUE, Integer.MAX_VALUE, 0, Byte.MIN_VALUE);
             * assert edge.x() == Integer.MIN_VALUE && edge.value() == Byte.MIN_VALUE;
             * }</pre>
             *
             * @param x the x-coordinate of the point
             * @param y the y-coordinate of the point
             * @param z the z-coordinate of the point
             * @param value the byte value associated with the point
             * @return a new IntBytePoint instance with the specified coordinates and value, never {@code null}
             */
            public static IntBytePoint of(final int x, final int y, final int z, final byte value) {
                return new IntBytePoint(x, y, z, value);
            }

            @Override
            public int hashCode() {
                return pointHash(x, y, z, value);
            }
        }

        /**
         * Represents an immutable three-dimensional point with integer coordinates and an integer value.
         * This record is a general-purpose integer-based 3D point type for
         * coordinate systems and grid operations.
         *
         * <p>All instances are immutable and thread-safe.</p>
         *
         * @param x the x-coordinate of this point
         * @param y the y-coordinate of this point
         * @param z the z-coordinate of this point
         * @param value the value associated with this point
         * @see Points.D2.IntIntPoint
         */
        @com.landawn.abacus.annotation.Immutable
        public record IntIntPoint(int x, int y, int z, int value) implements Immutable {

            /**
             * Creates a point at {@code (x, y, z)} with the specified value.
             *
             * <p><b>Usage Examples:</b></p>
             * <pre>{@code
             * var point = Points.D3.IntIntPoint.of(100, 200, 300, 400);
             * assert point.x() == 100 && point.y() == 200 && point.z() == 300 && point.value() == 400;
             *
             * var edge = Points.D3.IntIntPoint.of(Integer.MIN_VALUE, Integer.MAX_VALUE, 0, Integer.MIN_VALUE);
             * assert edge.x() == Integer.MIN_VALUE && edge.value() == Integer.MIN_VALUE;
             * }</pre>
             *
             * @param x the x-coordinate of the point
             * @param y the y-coordinate of the point
             * @param z the z-coordinate of the point
             * @param value the integer value associated with the point
             * @return a new IntIntPoint instance with the specified coordinates and value, never {@code null}
             */
            public static IntIntPoint of(final int x, final int y, final int z, final int value) {
                return new IntIntPoint(x, y, z, value);
            }

            @Override
            public int hashCode() {
                return pointHash(x, y, z, value);
            }
        }

        /**
         * Represents an immutable three-dimensional point with integer coordinates and a long value.
         * This record is useful when coordinates fit within the integer range
         * but the associated value requires the full long integer range.
         *
         * <p>All instances are immutable and thread-safe.</p>
         *
         * @param x the x-coordinate of this point
         * @param y the y-coordinate of this point
         * @param z the z-coordinate of this point
         * @param value the value associated with this point
         * @see Points.D2.IntLongPoint
         */
        @com.landawn.abacus.annotation.Immutable
        public record IntLongPoint(int x, int y, int z, long value) implements Immutable {

            /**
             * Creates a point at {@code (x, y, z)} with the specified value.
             *
             * <p><b>Usage Examples:</b></p>
             * <pre>{@code
             * var point = Points.D3.IntLongPoint.of(50, 75, 100, 10000000000L);
             * assert point.x() == 50 && point.y() == 75 && point.z() == 100 && point.value() == 10000000000L;
             *
             * var edge = Points.D3.IntLongPoint.of(Integer.MIN_VALUE, Integer.MAX_VALUE, 0, Long.MIN_VALUE);
             * assert edge.x() == Integer.MIN_VALUE && edge.value() == Long.MIN_VALUE;
             * }</pre>
             *
             * @param x the x-coordinate of the point
             * @param y the y-coordinate of the point
             * @param z the z-coordinate of the point
             * @param value the long value associated with the point
             * @return a new IntLongPoint instance with the specified coordinates and value, never {@code null}
             */
            public static IntLongPoint of(final int x, final int y, final int z, final long value) {
                return new IntLongPoint(x, y, z, value);
            }

            @Override
            public int hashCode() {
                return pointHash(x, y, z, value);
            }
        }

        /**
         * Represents an immutable three-dimensional point with integer coordinates and a double-precision floating-point value.
         * This record is useful when coordinates fit within the integer range
         * but the associated value requires floating-point precision.
         *
         * <p>All instances are immutable and thread-safe.</p>
         *
         * <p>Equality uses {@link Double#compare(double, double)} for the {@code double} value.
         * All {@code NaN} values compare equal, and the two signed zeros are distinct.</p>
         *
         * @param x the x-coordinate of this point
         * @param y the y-coordinate of this point
         * @param z the z-coordinate of this point
         * @param value the value associated with this point
         * @see Points.D2.IntDoublePoint
         */
        @com.landawn.abacus.annotation.Immutable
        public record IntDoublePoint(int x, int y, int z, double value) implements Immutable {

            /**
             * Creates a point at {@code (x, y, z)} with the specified value.
             * All {@code double} components accept signed zero, infinities, and {@code NaN}.
             *
             * <p><b>Usage Examples:</b></p>
             * <pre>{@code
             * var point = Points.D3.IntDoublePoint.of(10, 20, 30, 3.14159);
             * assert point.x() == 10 && point.y() == 20 && point.z() == 30 && point.value() == 3.14159;
             *
             * var edge = Points.D3.IntDoublePoint.of(Integer.MIN_VALUE, Integer.MAX_VALUE, 0, Double.NaN);
             * assert edge.x() == Integer.MIN_VALUE && Double.isNaN(edge.value());
             * }</pre>
             *
             * @param x the x-coordinate of the point
             * @param y the y-coordinate of the point
             * @param z the z-coordinate of the point
             * @param value the double value associated with the point
             * @return a new IntDoublePoint instance with the specified coordinates and value, never {@code null}
             */
            public static IntDoublePoint of(final int x, final int y, final int z, final double value) {
                return new IntDoublePoint(x, y, z, value);
            }

            @Override
            public boolean equals(final Object obj) {
                if (this == obj) {
                    return true;
                }

                return obj instanceof IntDoublePoint other && x == other.x && y == other.y && z == other.z && doubleEquals(value, other.value);
            }

            @Override
            public int hashCode() {
                return pointHash(x, y, z, Double.doubleToLongBits(value));
            }
        }

        /**
         * Represents a three-dimensional point with integer coordinates and an object payload.
         *
         * <p>The point retains the original payload reference. Arrays compare by identity.
         * Mutating a payload can change the point's equality and hash code. Safe concurrent
         * use depends on the payload's thread safety.</p>
         *
         * @param <T> the type of the value object associated with this point
         * @param x the x-coordinate of this point
         * @param y the y-coordinate of this point
         * @param z the z-coordinate of this point
         * @param value the value associated with this point, possibly {@code null}
         * @see Points.D2.IntObjPoint
         */
        public record IntObjPoint<T>(int x, int y, int z, @MayReturnNull T value) {

            /**
             * Creates a point at {@code (x, y, z)} that retains the supplied value reference.
             * The {@code value()} accessor returns the same reference, including {@code null}.
             *
             * <p><b>Usage Examples:</b></p>
             * <pre>{@code
             * Points.D3.IntObjPoint<String> point = Points.D3.IntObjPoint.of(10, 20, 30, "block");
             * assert point.x() == 10 && point.y() == 20 && point.z() == 30 && point.value().equals("block");
             *
             * Points.D3.IntObjPoint<String> edge = Points.D3.IntObjPoint.of(Integer.MIN_VALUE, Integer.MAX_VALUE, 0, null);
             * assert edge.value() == null;
             * }</pre>
             *
             * @param <T> the type of the value associated with the point
             * @param x the x-coordinate of the point
             * @param y the y-coordinate of the point
             * @param z the z-coordinate of the point
             * @param value the object value associated with the point, may be {@code null}
             * @return a new IntObjPoint instance with the specified coordinates and value, never {@code null}
             */
            public static <T> IntObjPoint<T> of(final int x, final int y, final int z, final T value) {
                return new IntObjPoint<>(x, y, z, value);
            }

            @Override
            public boolean equals(final Object obj) {
                if (this == obj) {
                    return true;
                }

                return obj instanceof IntObjPoint<?> other && x == other.x && y == other.y && z == other.z && Objects.equals(value, other.value);
            }

            @Override
            public int hashCode() {
                return pointHash(x, y, z, Objects.hashCode(value));
            }
        }

        /**
         * Represents an immutable three-dimensional point with long coordinates and a byte value.
         * This record is useful when coordinates require the full long integer range
         * but the associated value is constrained to byte range (-128 to 127).
         *
         * <p>All instances are immutable and thread-safe.</p>
         *
         * @param x the x-coordinate of this point
         * @param y the y-coordinate of this point
         * @param z the z-coordinate of this point
         * @param value the value associated with this point
         * @see Points.D2.LongBytePoint
         */
        @com.landawn.abacus.annotation.Immutable
        public record LongBytePoint(long x, long y, long z, byte value) implements Immutable {

            /**
             * Creates a point at {@code (x, y, z)} with the specified value.
             *
             * <p><b>Usage Examples:</b></p>
             * <pre>{@code
             * var point = Points.D3.LongBytePoint.of(1000000L, 2000000L, 3000000L, (byte) 5);
             * assert point.x() == 1000000L && point.y() == 2000000L && point.z() == 3000000L && point.value() == 5;
             *
             * var edge = Points.D3.LongBytePoint.of(Long.MIN_VALUE, Long.MAX_VALUE, 0L, Byte.MIN_VALUE);
             * assert edge.x() == Long.MIN_VALUE && edge.value() == Byte.MIN_VALUE;
             * }</pre>
             *
             * @param x the x-coordinate of the point
             * @param y the y-coordinate of the point
             * @param z the z-coordinate of the point
             * @param value the byte value associated with the point
             * @return a new LongBytePoint instance with the specified coordinates and value, never {@code null}
             */
            public static LongBytePoint of(final long x, final long y, final long z, final byte value) {
                return new LongBytePoint(x, y, z, value);
            }

            @Override
            public int hashCode() {
                return pointHash(x, y, z, value);
            }
        }

        /**
         * Represents an immutable three-dimensional point with long coordinates and an integer value.
         * This record is useful when coordinates require the full long integer range
         * but the associated value fits within the integer range.
         *
         * <p>All instances are immutable and thread-safe.</p>
         *
         * @param x the x-coordinate of this point
         * @param y the y-coordinate of this point
         * @param z the z-coordinate of this point
         * @param value the value associated with this point
         * @see Points.D2.LongIntPoint
         */
        @com.landawn.abacus.annotation.Immutable
        public record LongIntPoint(long x, long y, long z, int value) implements Immutable {

            /**
             * Creates a point at {@code (x, y, z)} with the specified value.
             *
             * <p><b>Usage Examples:</b></p>
             * <pre>{@code
             * var point = Points.D3.LongIntPoint.of(1000000L, 2000000L, 3000000L, 500);
             * assert point.x() == 1000000L && point.y() == 2000000L && point.z() == 3000000L && point.value() == 500;
             *
             * var edge = Points.D3.LongIntPoint.of(Long.MIN_VALUE, Long.MAX_VALUE, 0L, Integer.MIN_VALUE);
             * assert edge.x() == Long.MIN_VALUE && edge.value() == Integer.MIN_VALUE;
             * }</pre>
             *
             * @param x the x-coordinate of the point
             * @param y the y-coordinate of the point
             * @param z the z-coordinate of the point
             * @param value the integer value associated with the point
             * @return a new LongIntPoint instance with the specified coordinates and value, never {@code null}
             */
            public static LongIntPoint of(final long x, final long y, final long z, final int value) {
                return new LongIntPoint(x, y, z, value);
            }

            @Override
            public int hashCode() {
                return pointHash(x, y, z, value);
            }
        }

        /**
         * Represents an immutable three-dimensional point with long coordinates and a long value.
         * This record provides full long integer range for all three coordinates and the associated value.
         *
         * <p>All instances are immutable and thread-safe.</p>
         *
         * @param x the x-coordinate of this point
         * @param y the y-coordinate of this point
         * @param z the z-coordinate of this point
         * @param value the value associated with this point
         * @see Points.D2.LongLongPoint
         */
        @com.landawn.abacus.annotation.Immutable
        public record LongLongPoint(long x, long y, long z, long value) implements Immutable {

            /**
             * Creates a point at {@code (x, y, z)} with the specified value.
             *
             * <p><b>Usage Examples:</b></p>
             * <pre>{@code
             * var point = Points.D3.LongLongPoint.of(1000000L, 2000000L, 3000000L, 4000000000L);
             * assert point.x() == 1000000L && point.y() == 2000000L && point.z() == 3000000L && point.value() == 4000000000L;
             *
             * var edge = Points.D3.LongLongPoint.of(Long.MIN_VALUE, Long.MAX_VALUE, 0L, Long.MIN_VALUE);
             * assert edge.x() == Long.MIN_VALUE && edge.value() == Long.MIN_VALUE;
             * }</pre>
             *
             * @param x the x-coordinate of the point
             * @param y the y-coordinate of the point
             * @param z the z-coordinate of the point
             * @param value the long value associated with the point
             * @return a new LongLongPoint instance with the specified coordinates and value, never {@code null}
             */
            public static LongLongPoint of(final long x, final long y, final long z, final long value) {
                return new LongLongPoint(x, y, z, value);
            }

            @Override
            public int hashCode() {
                return pointHash(x, y, z, value);
            }
        }

        /**
         * Represents an immutable three-dimensional point with long coordinates and a double-precision floating-point value.
         * This record is useful when coordinates require the full long integer range
         * but the associated value requires floating-point precision.
         *
         * <p>All instances are immutable and thread-safe.</p>
         *
         * <p>Equality uses {@link Double#compare(double, double)} for the {@code double} value.
         * All {@code NaN} values compare equal, and the two signed zeros are distinct.</p>
         *
         * @param x the x-coordinate of this point
         * @param y the y-coordinate of this point
         * @param z the z-coordinate of this point
         * @param value the value associated with this point
         * @see Points.D2.LongDoublePoint
         */
        @com.landawn.abacus.annotation.Immutable
        public record LongDoublePoint(long x, long y, long z, double value) implements Immutable {

            /**
             * Creates a point at {@code (x, y, z)} with the specified value.
             * All {@code double} components accept signed zero, infinities, and {@code NaN}.
             *
             * <p><b>Usage Examples:</b></p>
             * <pre>{@code
             * var point = Points.D3.LongDoublePoint.of(1000000L, 2000000L, 3000000L, 3.14159);
             * assert point.x() == 1000000L && point.y() == 2000000L && point.z() == 3000000L && point.value() == 3.14159;
             *
             * var edge = Points.D3.LongDoublePoint.of(Long.MIN_VALUE, Long.MAX_VALUE, 0L, Double.NaN);
             * assert edge.x() == Long.MIN_VALUE && Double.isNaN(edge.value());
             * }</pre>
             *
             * @param x the x-coordinate of the point
             * @param y the y-coordinate of the point
             * @param z the z-coordinate of the point
             * @param value the double value associated with the point
             * @return a new LongDoublePoint instance with the specified coordinates and value, never {@code null}
             */
            public static LongDoublePoint of(final long x, final long y, final long z, final double value) {
                return new LongDoublePoint(x, y, z, value);
            }

            @Override
            public boolean equals(final Object obj) {
                if (this == obj) {
                    return true;
                }

                return obj instanceof LongDoublePoint other && x == other.x && y == other.y && z == other.z && doubleEquals(value, other.value);
            }

            @Override
            public int hashCode() {
                return pointHash(x, y, z, Double.doubleToLongBits(value));
            }
        }

        /**
         * Represents a three-dimensional point with long coordinates and an object payload.
         *
         * <p>The point retains the original payload reference. Arrays compare by identity.
         * Mutating a payload can change the point's equality and hash code. Safe concurrent
         * use depends on the payload's thread safety.</p>
         *
         * @param <T> the type of the value object associated with this point
         * @param x the x-coordinate of this point
         * @param y the y-coordinate of this point
         * @param z the z-coordinate of this point
         * @param value the value associated with this point, possibly {@code null}
         * @see Points.D2.LongObjPoint
         */
        public record LongObjPoint<T>(long x, long y, long z, @MayReturnNull T value) {

            /**
             * Creates a point at {@code (x, y, z)} that retains the supplied value reference.
             * The {@code value()} accessor returns the same reference, including {@code null}.
             *
             * <p><b>Usage Examples:</b></p>
             * <pre>{@code
             * Points.D3.LongObjPoint<String> point = Points.D3.LongObjPoint.of(1000000L, 2000000L, 3000000L, "region");
             * assert point.x() == 1000000L && point.y() == 2000000L && point.z() == 3000000L && point.value().equals("region");
             *
             * Points.D3.LongObjPoint<String> edge = Points.D3.LongObjPoint.of(Long.MIN_VALUE, Long.MAX_VALUE, 0L, null);
             * assert edge.value() == null;
             * }</pre>
             *
             * @param <T> the type of the value associated with the point
             * @param x the x-coordinate of the point
             * @param y the y-coordinate of the point
             * @param z the z-coordinate of the point
             * @param value the object value associated with the point, may be {@code null}
             * @return a new LongObjPoint instance with the specified coordinates and value, never {@code null}
             */
            public static <T> LongObjPoint<T> of(final long x, final long y, final long z, final T value) {
                return new LongObjPoint<>(x, y, z, value);
            }

            @Override
            public boolean equals(final Object obj) {
                if (this == obj) {
                    return true;
                }

                return obj instanceof LongObjPoint<?> other && x == other.x && y == other.y && z == other.z && Objects.equals(value, other.value);
            }

            @Override
            public int hashCode() {
                return pointHash(x, y, z, Objects.hashCode(value));
            }
        }

        /**
         * Represents an immutable three-dimensional point with double-precision floating-point coordinates and a byte value.
         * This record is useful when coordinates require floating-point precision
         * but the associated value is constrained to byte range (-128 to 127).
         *
         * <p>All instances are immutable and thread-safe.</p>
         *
         * <p>Equality uses {@link Double#compare(double, double)} for {@code double} components.
         * All {@code NaN} values compare equal, and the two signed zeros are distinct.</p>
         *
         * @param x the x-coordinate of this point
         * @param y the y-coordinate of this point
         * @param z the z-coordinate of this point
         * @param value the value associated with this point
         * @see Points.D2.DoubleBytePoint
         */
        @com.landawn.abacus.annotation.Immutable
        public record DoubleBytePoint(double x, double y, double z, byte value) implements Immutable {

            /**
             * Creates a point at {@code (x, y, z)} with the specified value.
             * All {@code double} components accept signed zero, infinities, and {@code NaN}.
             *
             * <p><b>Usage Examples:</b></p>
             * <pre>{@code
             * var point = Points.D3.DoubleBytePoint.of(10.5, 20.7, 30.9, (byte) 3);
             * assert point.x() == 10.5 && point.y() == 20.7 && point.z() == 30.9 && point.value() == 3;
             *
             * var edge = Points.D3.DoubleBytePoint.of(Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.NaN, Byte.MIN_VALUE);
             * assert Double.isNaN(edge.z()) && edge.value() == Byte.MIN_VALUE;
             * }</pre>
             *
             * @param x the x-coordinate of the point
             * @param y the y-coordinate of the point
             * @param z the z-coordinate of the point
             * @param value the byte value associated with the point
             * @return a new DoubleBytePoint instance with the specified coordinates and value, never {@code null}
             */
            public static DoubleBytePoint of(final double x, final double y, final double z, final byte value) {
                return new DoubleBytePoint(x, y, z, value);
            }

            @Override
            public boolean equals(final Object obj) {
                if (this == obj) {
                    return true;
                }

                return obj instanceof DoubleBytePoint other && value == other.value && doubleEquals(x, other.x) && doubleEquals(y, other.y)
                        && doubleEquals(z, other.z);
            }

            @Override
            public int hashCode() {
                return pointHash(x, y, z, value);
            }

            @Override
            public String toString() {
                return pointText(111, "DoubleBytePoint[x=", x, y, z).append(value).append(']').toString();
            }
        }

        /**
         * Represents an immutable three-dimensional point with double-precision floating-point coordinates and an integer value.
         * This record is useful when coordinates require floating-point precision
         * but the associated value fits within the integer range.
         *
         * <p>All instances are immutable and thread-safe.</p>
         *
         * <p>Equality uses {@link Double#compare(double, double)} for {@code double} components.
         * All {@code NaN} values compare equal, and the two signed zeros are distinct.</p>
         *
         * @param x the x-coordinate of this point
         * @param y the y-coordinate of this point
         * @param z the z-coordinate of this point
         * @param value the value associated with this point
         * @see Points.D2.DoubleIntPoint
         */
        @com.landawn.abacus.annotation.Immutable
        public record DoubleIntPoint(double x, double y, double z, int value) implements Immutable {

            /**
             * Creates a point at {@code (x, y, z)} with the specified value.
             * All {@code double} components accept signed zero, infinities, and {@code NaN}.
             *
             * <p><b>Usage Examples:</b></p>
             * <pre>{@code
             * var point = Points.D3.DoubleIntPoint.of(10.5, 20.7, 30.9, 100);
             * assert point.x() == 10.5 && point.y() == 20.7 && point.z() == 30.9 && point.value() == 100;
             *
             * var edge = Points.D3.DoubleIntPoint.of(Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, 0.0, Integer.MIN_VALUE);
             * assert edge.x() == Double.POSITIVE_INFINITY && edge.value() == Integer.MIN_VALUE;
             * }</pre>
             *
             * @param x the x-coordinate of the point
             * @param y the y-coordinate of the point
             * @param z the z-coordinate of the point
             * @param value the integer value associated with the point
             * @return a new DoubleIntPoint instance with the specified coordinates and value, never {@code null}
             */
            public static DoubleIntPoint of(final double x, final double y, final double z, final int value) {
                return new DoubleIntPoint(x, y, z, value);
            }

            @Override
            public boolean equals(final Object obj) {
                if (this == obj) {
                    return true;
                }

                return obj instanceof DoubleIntPoint other && value == other.value && doubleEquals(x, other.x) && doubleEquals(y, other.y)
                        && doubleEquals(z, other.z);
            }

            @Override
            public int hashCode() {
                return pointHash(x, y, z, value);
            }

            @Override
            public String toString() {
                return pointText(117, "DoubleIntPoint[x=", x, y, z).append(value).append(']').toString();
            }
        }

        /**
         * Represents an immutable three-dimensional point with double-precision floating-point coordinates and a long value.
         * This record is useful when coordinates require floating-point precision
         * but the associated value requires the full long integer range.
         *
         * <p>All instances are immutable and thread-safe.</p>
         *
         * <p>Equality uses {@link Double#compare(double, double)} for {@code double} components.
         * All {@code NaN} values compare equal, and the two signed zeros are distinct.</p>
         *
         * @param x the x-coordinate of this point
         * @param y the y-coordinate of this point
         * @param z the z-coordinate of this point
         * @param value the value associated with this point
         * @see Points.D2.DoubleLongPoint
         */
        @com.landawn.abacus.annotation.Immutable
        public record DoubleLongPoint(double x, double y, double z, long value) implements Immutable {

            /**
             * Creates a point at {@code (x, y, z)} with the specified value.
             * All {@code double} components accept signed zero, infinities, and {@code NaN}.
             *
             * <p><b>Usage Examples:</b></p>
             * <pre>{@code
             * var point = Points.D3.DoubleLongPoint.of(10.5, 20.7, 30.9, 1000000000L);
             * assert point.x() == 10.5 && point.y() == 20.7 && point.z() == 30.9 && point.value() == 1000000000L;
             *
             * var edge = Points.D3.DoubleLongPoint.of(Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, 0.0, Long.MIN_VALUE);
             * assert edge.x() == Double.POSITIVE_INFINITY && edge.value() == Long.MIN_VALUE;
             * }</pre>
             *
             * @param x the x-coordinate of the point
             * @param y the y-coordinate of the point
             * @param z the z-coordinate of the point
             * @param value the long value associated with the point
             * @return a new DoubleLongPoint instance with the specified coordinates and value, never {@code null}
             */
            public static DoubleLongPoint of(final double x, final double y, final double z, final long value) {
                return new DoubleLongPoint(x, y, z, value);
            }

            @Override
            public boolean equals(final Object obj) {
                if (this == obj) {
                    return true;
                }

                return obj instanceof DoubleLongPoint other && value == other.value && doubleEquals(x, other.x) && doubleEquals(y, other.y)
                        && doubleEquals(z, other.z);
            }

            @Override
            public int hashCode() {
                return pointHash(x, y, z, value);
            }

            @Override
            public String toString() {
                return pointText(127, "DoubleLongPoint[x=", x, y, z).append(value).append(']').toString();
            }
        }

        /**
         * Represents an immutable three-dimensional point with double-precision floating-point coordinates and a double-precision floating-point value.
         * This record provides full double-precision floating-point support for all three coordinates and the associated value.
         *
         * <p>All instances are immutable and thread-safe.</p>
         *
         * <p>Equality uses {@link Double#compare(double, double)} for {@code double} components.
         * All {@code NaN} values compare equal, and the two signed zeros are distinct.</p>
         *
         * @param x the x-coordinate of this point
         * @param y the y-coordinate of this point
         * @param z the z-coordinate of this point
         * @param value the value associated with this point
         * @see Points.D2.DoubleDoublePoint
         */
        @com.landawn.abacus.annotation.Immutable
        public record DoubleDoublePoint(double x, double y, double z, double value) implements Immutable {

            /**
             * Creates a point at {@code (x, y, z)} with the specified value.
             * All {@code double} components accept signed zero, infinities, and {@code NaN}.
             *
             * <p><b>Usage Examples:</b></p>
             * <pre>{@code
             * var point = Points.D3.DoubleDoublePoint.of(10.5, 20.7, 30.9, 3.14159);
             * assert point.x() == 10.5 && point.y() == 20.7 && point.z() == 30.9 && point.value() == 3.14159;
             *
             * var edge = Points.D3.DoubleDoublePoint.of(Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.NaN);
             * assert Double.isNaN(edge.x()) && Double.isNaN(edge.value());
             * }</pre>
             *
             * @param x the x-coordinate of the point
             * @param y the y-coordinate of the point
             * @param z the z-coordinate of the point
             * @param value the double value associated with the point
             * @return a new DoubleDoublePoint instance with the specified coordinates and value, never {@code null}
             */
            public static DoubleDoublePoint of(final double x, final double y, final double z, final double value) {
                return new DoubleDoublePoint(x, y, z, value);
            }

            @Override
            public boolean equals(final Object obj) {
                if (this == obj) {
                    return true;
                }

                return obj instanceof DoubleDoublePoint other && doubleEquals(x, other.x) && doubleEquals(y, other.y) && doubleEquals(z, other.z)
                        && doubleEquals(value, other.value);
            }

            @Override
            public int hashCode() {
                return pointHash(x, y, z, Double.doubleToLongBits(value));
            }

            @Override
            public String toString() {
                return pointText(133, "DoubleDoublePoint[x=", x, y, z).append(value).append(']').toString();
            }
        }

        /**
         * Represents a three-dimensional point with double-precision floating-point coordinates and an object payload.
         *
         * <p>The point retains the original payload reference. Arrays compare by identity.
         * Mutating a payload can change the point's equality and hash code. Safe concurrent
         * use depends on the payload's thread safety.</p>
         *
         * <p>Equality uses {@link Double#compare(double, double)} for {@code double} components.
         * All {@code NaN} values compare equal, and the two signed zeros are distinct.</p>
         *
         * @param <T> the type of the value object associated with this point
         * @param x the x-coordinate of this point
         * @param y the y-coordinate of this point
         * @param z the z-coordinate of this point
         * @param value the value associated with this point, possibly {@code null}
         * @see Points.D2.DoubleObjPoint
         */
        public record DoubleObjPoint<T>(double x, double y, double z, @MayReturnNull T value) {

            /**
             * Creates a point at {@code (x, y, z)} that retains the supplied value reference.
             * The {@code value()} accessor returns the same reference, including {@code null}.
             *
             * <p><b>Usage Examples:</b></p>
             * <pre>{@code
             * Points.D3.DoubleObjPoint<String> point = Points.D3.DoubleObjPoint.of(10.5, 20.7, 30.9, "marker");
             * assert point.x() == 10.5 && point.y() == 20.7 && point.z() == 30.9 && point.value().equals("marker");
             *
             * Points.D3.DoubleObjPoint<String> edge = Points.D3.DoubleObjPoint.of(Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.NaN, null);
             * assert edge.value() == null;
             * }</pre>
             *
             * @param <T> the type of the value associated with the point
             * @param x the x-coordinate of the point
             * @param y the y-coordinate of the point
             * @param z the z-coordinate of the point
             * @param value the object value associated with the point, may be {@code null}
             * @return a new DoubleObjPoint instance with the specified coordinates and value, never {@code null}
             */
            public static <T> DoubleObjPoint<T> of(final double x, final double y, final double z, final T value) {
                return new DoubleObjPoint<>(x, y, z, value);
            }

            @Override
            public boolean equals(final Object obj) {
                if (this == obj) {
                    return true;
                }

                return obj instanceof DoubleObjPoint<?> other && doubleEquals(x, other.x) && doubleEquals(y, other.y) && doubleEquals(z, other.z)
                        && Objects.equals(value, other.value);
            }

            @Override
            public int hashCode() {
                return pointHash(x, y, z, Objects.hashCode(value));
            }

            @Override
            public String toString() {
                final String valueText = payloadText(value);
                return pointText(106 + valueText.length(), "DoubleObjPoint[x=", x, y, z).append(valueText).append(']').toString();
            }
        }
    }
}
