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

import java.nio.charset.StandardCharsets;
import java.util.IdentityHashMap;

/** Formats the array shape selected by the caller, which may be shallower than the runtime type. */
final class ArrayPrinter {
    private static final int MAX_ARRAY_SIZE = Integer.MAX_VALUE - 8;

    private static final int ANCESTOR_MAP_THRESHOLD = 16;

    // Allow for the widest value plus its share of the brackets and separators.
    private static final int BOOLEAN_WIDTH = 5 + 2;
    private static final int BYTE_WIDTH = 4 + 2;
    private static final int SHORT_WIDTH = 6 + 2;
    private static final int INT_WIDTH = 11 + 2;
    private static final int LONG_WIDTH = 20 + 2;
    private static final int FLOAT_WIDTH = 15 + 2;
    private static final int DOUBLE_WIDTH = 24 + 2;

    // Interleaved ASCII decimal digit pairs for 00..99: [2*n] = tens, [2*n + 1] = ones.
    private static final byte[] DIGIT_PAIRS = new byte[200];

    private static final int[] INT_POW10 = { 1, 10, 100, 1_000, 10_000, 100_000, 1_000_000, 10_000_000, 100_000_000, 1_000_000_000 };

    // Index 19 holds unsigned 10^19 (0x8AC7_2304_89E8_0000L) so branchless longStringSize handles Long.MIN_VALUE without a branch.
    private static final long[] LONG_POW10 = { 1L, 10L, 100L, 1_000L, 10_000L, 100_000L, 1_000_000L, 10_000_000L, 100_000_000L, 1_000_000_000L, 10_000_000_000L,
            100_000_000_000L, 1_000_000_000_000L, 10_000_000_000_000L, 100_000_000_000_000L, 1_000_000_000_000_000L, 10_000_000_000_000_000L,
            100_000_000_000_000_000L, 1_000_000_000_000_000_000L, 0x8AC7_2304_89E8_0000L };

    static {
        for (int i = 0; i < 100; i++) {
            DIGIT_PAIRS[i << 1] = (byte) ('0' + (i / 10));
            DIGIT_PAIRS[(i << 1) + 1] = (byte) ('0' + (i % 10));
        }
    }

    private ArrayPrinter() {
    }

    static String formatPrimitive(final boolean[] array) {
        if (array == null) {
            return "null";
        }

        final int len = array.length;

        return switch (len) {
            case 0 -> "[]";
            case 1 -> array[0] ? "[true]" : "[false]";
            case 2 -> "[" + array[0] + ", " + array[1] + "]";
            case 3 -> "[" + array[0] + ", " + array[1] + ", " + array[2] + "]";
            case 4 -> "[" + array[0] + ", " + array[1] + ", " + array[2] + ", " + array[3] + "]";
            case 5 -> "[" + array[0] + ", " + array[1] + ", " + array[2] + ", " + array[3] + ", " + array[4] + "]";
            default -> formatBooleansLarge(array, len);
        };
    }

    static String formatPrimitive(final char[] array) {
        if (array == null) {
            return "null";
        }

        final int len = array.length;

        return switch (len) {
            case 0 -> "[]";
            case 1 -> "[" + array[0] + "]";
            case 2 -> "[" + array[0] + ", " + array[1] + "]";
            case 3 -> "[" + array[0] + ", " + array[1] + ", " + array[2] + "]";
            case 4 -> "[" + array[0] + ", " + array[1] + ", " + array[2] + ", " + array[3] + "]";
            case 5 -> "[" + array[0] + ", " + array[1] + ", " + array[2] + ", " + array[3] + ", " + array[4] + "]";
            default -> formatCharsLarge(array, len);
        };
    }

    static String formatPrimitive(final byte[] array) {
        if (array == null) {
            return "null";
        }

        final int len = array.length;

        return switch (len) {
            case 0 -> "[]";
            case 1 -> "[" + array[0] + "]";
            case 2 -> "[" + array[0] + ", " + array[1] + "]";
            case 3 -> "[" + array[0] + ", " + array[1] + ", " + array[2] + "]";
            case 4 -> "[" + array[0] + ", " + array[1] + ", " + array[2] + ", " + array[3] + "]";
            case 5 -> "[" + array[0] + ", " + array[1] + ", " + array[2] + ", " + array[3] + ", " + array[4] + "]";
            default -> formatBytesLarge(array, len);
        };
    }

    static String formatPrimitive(final short[] array) {
        if (array == null) {
            return "null";
        }

        final int len = array.length;

        return switch (len) {
            case 0 -> "[]";
            case 1 -> "[" + array[0] + "]";
            case 2 -> "[" + array[0] + ", " + array[1] + "]";
            case 3 -> "[" + array[0] + ", " + array[1] + ", " + array[2] + "]";
            case 4 -> "[" + array[0] + ", " + array[1] + ", " + array[2] + ", " + array[3] + "]";
            case 5 -> "[" + array[0] + ", " + array[1] + ", " + array[2] + ", " + array[3] + ", " + array[4] + "]";
            default -> formatShortsLarge(array, len);
        };
    }

    static String formatPrimitive(final int[] array) {
        return array == null ? "null" : formatInts(array);
    }

    // Share the tiny-row concatenation path with ImmutableIntArray to avoid a pool round trip.
    static String formatInts(final int[] a) {
        final int len = a.length;

        return switch (len) {
            case 0 -> "[]";
            case 1 -> "[" + a[0] + "]";
            case 2 -> "[" + a[0] + ", " + a[1] + "]";
            case 3 -> "[" + a[0] + ", " + a[1] + ", " + a[2] + "]";
            case 4 -> "[" + a[0] + ", " + a[1] + ", " + a[2] + ", " + a[3] + "]";
            case 5 -> "[" + a[0] + ", " + a[1] + ", " + a[2] + ", " + a[3] + ", " + a[4] + "]";
            case 6 -> "[" + a[0] + ", " + a[1] + ", " + a[2] + ", " + a[3] + ", " + a[4] + ", " + a[5] + "]";
            case 7 -> "[" + a[0] + ", " + a[1] + ", " + a[2] + ", " + a[3] + ", " + a[4] + ", " + a[5] + ", " + a[6] + "]";
            case 8 -> "[" + a[0] + ", " + a[1] + ", " + a[2] + ", " + a[3] + ", " + a[4] + ", " + a[5] + ", " + a[6] + ", " + a[7] + "]";
            default -> formatIntsLarge(a, len);
        };
    }

    static String formatPrimitive(final long[] array) {
        if (array == null) {
            return "null";
        }

        final int len = array.length;

        return switch (len) {
            case 0 -> "[]";
            case 1 -> "[" + array[0] + "]";
            case 2 -> "[" + array[0] + ", " + array[1] + "]";
            case 3 -> "[" + array[0] + ", " + array[1] + ", " + array[2] + "]";
            case 4 -> "[" + array[0] + ", " + array[1] + ", " + array[2] + ", " + array[3] + "]";
            case 5 -> "[" + array[0] + ", " + array[1] + ", " + array[2] + ", " + array[3] + ", " + array[4] + "]";
            default -> formatLongsLarge(array, len);
        };
    }

    static String formatPrimitive(final float[] array) {
        if (array == null) {
            return "null";
        }

        final int len = array.length;

        return switch (len) {
            case 0 -> "[]";
            case 1 -> "[" + array[0] + "]";
            case 2 -> "[" + array[0] + ", " + array[1] + "]";
            case 3 -> "[" + array[0] + ", " + array[1] + ", " + array[2] + "]";
            case 4 -> "[" + array[0] + ", " + array[1] + ", " + array[2] + ", " + array[3] + "]";
            case 5 -> "[" + array[0] + ", " + array[1] + ", " + array[2] + ", " + array[3] + ", " + array[4] + "]";
            default -> formatFloatingRow(array, len, FLOAT_WIDTH);
        };
    }

    static String formatPrimitive(final double[] array) {
        if (array == null) {
            return "null";
        }

        final int len = array.length;

        return switch (len) {
            case 0 -> "[]";
            case 1 -> "[" + array[0] + "]";
            case 2 -> "[" + array[0] + ", " + array[1] + "]";
            case 3 -> "[" + array[0] + ", " + array[1] + ", " + array[2] + "]";
            case 4 -> "[" + array[0] + ", " + array[1] + ", " + array[2] + ", " + array[3] + "]";
            case 5 -> "[" + array[0] + ", " + array[1] + ", " + array[2] + ", " + array[3] + ", " + array[4] + "]";
            default -> formatFloatingRow(array, len, DOUBLE_WIDTH);
        };
    }

    // Recycling a pooled byte[] or char[] clears the entire buffer, even for a few characters.
    // Short rows are faster with a builder, which only needs its length reset on return.
    private static String formatWithBuilder(final Object array, final long capacity) {
        final StringBuilder sb = builderForMinCapacity(capacity);

        try {
            if (array instanceof Integer[] ints) {
                appendBoxedInts(sb, ints);
            } else if (array instanceof Long[] longs) {
                appendBoxedLongs(sb, longs);
            } else {
                appendPrimitiveArray(sb, array);
            }

            return sb.toString();
        } finally {
            Objectory.recycle(sb);
        }
    }

    // Rows can change between sizing and encoding. Skip sizing when the widest row fits the pool.
    // Otherwise leave room for a worst-case write at the end of the loop, check space before
    // each write, and copy only the bytes actually written. Retry with a growable builder if
    // the input outgrows the buffer. This preserves valid formatting without copying the input.
    private static String formatBooleansLarge(final boolean[] a, final int len) {
        if (len <= 32) {
            return formatWithBuilder(a, 0);
        }

        long capacity = Objectory.BUFFER_SIZE;

        if (len > Objectory.BUFFER_SIZE / BOOLEAN_WIDTH) {
            int trueCount = 0;

            for (final boolean value : a) {
                if (value) {
                    trueCount++;
                }
            }

            // One extra byte lets the final check reserve space for "false" even if "true" was measured.
            capacity = (long) BOOLEAN_WIDTH * len - trueCount + 1;
        }

        if (capacity > MAX_ARRAY_SIZE) {
            return formatWithBuilder(a, 0);
        }

        final byte[] buf = Objectory.createByteArrayBuffer((int) capacity);

        try {
            int pos = 0;
            buf[pos++] = '[';

            if (a[0]) {
                buf[pos] = 't';
                buf[pos + 1] = 'r';
                buf[pos + 2] = 'u';
                buf[pos + 3] = 'e';
                pos += 4;
            } else {
                buf[pos] = 'f';
                buf[pos + 1] = 'a';
                buf[pos + 2] = 'l';
                buf[pos + 3] = 's';
                buf[pos + 4] = 'e';
                pos += 5;
            }

            for (int i = 1; i < len; i++) {
                if (pos > buf.length - BOOLEAN_WIDTH - 1) { // Include the closing bracket.
                    return formatWithBuilder(a, capacity);
                }

                buf[pos] = ',';
                buf[pos + 1] = ' ';

                if (a[i]) {
                    buf[pos + 2] = 't';
                    buf[pos + 3] = 'r';
                    buf[pos + 4] = 'u';
                    buf[pos + 5] = 'e';
                    pos += 6;
                } else {
                    buf[pos + 2] = 'f';
                    buf[pos + 3] = 'a';
                    buf[pos + 4] = 'l';
                    buf[pos + 5] = 's';
                    buf[pos + 6] = 'e';
                    pos += 7;
                }
            }

            buf[pos] = ']';
            return new String(buf, 0, pos + 1, StandardCharsets.ISO_8859_1);
        } finally {
            Objectory.recycle(buf);
        }
    }

    private static String formatCharsLarge(final char[] a, final int len) {
        if (len <= 48 || len > MAX_ARRAY_SIZE / 3) {
            return formatWithBuilder(a, 0);
        }

        final int exactLen = len * 3;
        int highBits = 0;

        // Check before borrowing a buffer. Recycling a failed Latin-1 attempt clears the
        // entire byte buffer even when a single wide character rules it out.
        for (final char value : a) {
            highBits |= value;
        }

        if ((highBits & 0xff00) == 0) {
            final byte[] buf = Objectory.createByteArrayBuffer(exactLen);

            try {
                buf[0] = '[';
                final char first = a[0];
                buf[1] = (byte) first;
                highBits = first;
                int p = 2;

                for (int i = 1; i < len; i++) {
                    // Check the same read we encode, even if the row passed the initial Latin-1 scan.
                    final char value = a[i];
                    highBits |= value;
                    buf[p] = ',';
                    buf[p + 1] = ' ';
                    buf[p + 2] = (byte) value;
                    p += 3;
                }

                if ((highBits & 0xff00) == 0) {
                    buf[p] = ']';
                    return new String(buf, 0, exactLen, StandardCharsets.ISO_8859_1);
                }
            } finally {
                Objectory.recycle(buf);
            }
        }

        // A short wide row is cheaper to append than to clear a pooled char[] on return.
        if (len <= 64) {
            return formatWithBuilder(a, exactLen);
        }

        final char[] out = Objectory.createCharArrayBuffer(exactLen);

        try {
            out[0] = '[';
            out[1] = a[0];
            int p = 2;

            for (int i = 1; i < len; i++) {
                out[p] = ',';
                out[p + 1] = ' ';
                out[p + 2] = a[i];
                p += 3;
            }

            out[p] = ']';
            return new String(out, 0, exactLen);
        } finally {
            Objectory.recycle(out);
        }
    }

    private static String formatBytesLarge(final byte[] a, final int len) {
        if (len <= 24) {
            return formatWithBuilder(a, 0);
        }

        long capacity = Objectory.BUFFER_SIZE;

        if (len >= Objectory.BUFFER_SIZE / BYTE_WIDTH) {
            capacity = 2L * len + BYTE_WIDTH;

            for (int i = 0; i < len; i++) {
                final int v = a[i];
                final int abs = v < 0 ? -v : v;
                capacity += (v >>> 31) + (abs < 10 ? 1 : abs < 100 ? 2 : 3);
            }
        }

        if (capacity > MAX_ARRAY_SIZE) {
            return formatWithBuilder(a, 0);
        }

        final byte[] buf = Objectory.createByteArrayBuffer((int) capacity);

        try {
            int pos = buf.length - 1;
            buf[pos--] = ']';

            for (int i = len - 1; pos >= BYTE_WIDTH; i--) {
                final int v = a[i];
                final boolean negative = v < 0;
                final int q = negative ? -v : v;

                if (q >= 100) {
                    final int pair = (q - 100) << 1;
                    buf[pos] = DIGIT_PAIRS[pair + 1];
                    buf[pos - 1] = DIGIT_PAIRS[pair];
                    buf[pos - 2] = '1';
                    pos -= 3;
                } else if (q >= 10) {
                    final int pair = q << 1;
                    buf[pos] = DIGIT_PAIRS[pair + 1];
                    buf[pos - 1] = DIGIT_PAIRS[pair];
                    pos -= 2;
                } else {
                    buf[pos--] = (byte) ('0' + q);
                }

                if (negative) {
                    buf[pos--] = '-';
                }

                if (i == 0) {
                    buf[pos] = '[';
                    return new String(buf, pos, buf.length - pos, StandardCharsets.ISO_8859_1);
                }

                buf[pos] = ' ';
                buf[pos - 1] = ',';
                pos -= 2;
            }
        } finally {
            Objectory.recycle(buf);
        }

        return formatWithBuilder(a, capacity);
    }

    private static String formatShortsLarge(final short[] a, final int len) {
        if (len <= 32) {
            return formatWithBuilder(a, 0);
        }

        long capacity = Objectory.BUFFER_SIZE;

        if (len >= Objectory.BUFFER_SIZE / SHORT_WIDTH) {
            capacity = 2L * len + SHORT_WIDTH;

            for (int i = 0; i < len; i++) {
                capacity += intStringSize(a[i]);
            }
        }

        if (capacity > MAX_ARRAY_SIZE) {
            return formatWithBuilder(a, 0);
        }

        final byte[] buf = Objectory.createByteArrayBuffer((int) capacity);

        try {
            int pos = buf.length - 1;
            buf[pos--] = ']';

            for (int i = len - 1; pos >= SHORT_WIDTH; i--) {
                pos = writeIntBackward(buf, pos, a[i]);

                if (i == 0) {
                    buf[pos] = '[';
                    return new String(buf, pos, buf.length - pos, StandardCharsets.ISO_8859_1);
                }

                buf[pos] = ' ';
                buf[pos - 1] = ',';
                pos -= 2;
            }
        } finally {
            Objectory.recycle(buf);
        }

        return formatWithBuilder(a, capacity);
    }

    private static String formatIntsLarge(final int[] a, final int len) {
        if (len <= 48) {
            return formatWithBuilder(a, 0);
        }

        long capacity = Objectory.BUFFER_SIZE;

        if (len >= Objectory.BUFFER_SIZE / INT_WIDTH) {
            capacity = 2L * len + INT_WIDTH;

            for (int i = 0; i < len; i++) {
                capacity += intStringSize(a[i]);
            }
        }

        if (capacity > MAX_ARRAY_SIZE) {
            return formatWithBuilder(a, 0);
        }

        final byte[] buf = Objectory.createByteArrayBuffer((int) capacity);

        try {
            int pos = buf.length - 1;
            buf[pos--] = ']';

            for (int i = len - 1; pos >= INT_WIDTH; i--) {
                pos = writeIntBackward(buf, pos, a[i]);

                if (i == 0) {
                    buf[pos] = '[';
                    return new String(buf, pos, buf.length - pos, StandardCharsets.ISO_8859_1);
                }

                buf[pos] = ' ';
                buf[pos - 1] = ',';
                pos -= 2;
            }
        } finally {
            Objectory.recycle(buf);
        }

        return formatWithBuilder(a, capacity);
    }

    private static String formatLongsLarge(final long[] a, final int len) {
        if (len <= Objectory.BUFFER_SIZE / LONG_WIDTH) {
            return formatWithBuilder(a, 0);
        }

        long capacity = 2L * len + LONG_WIDTH;

        for (int i = 0; i < len; i++) {
            capacity += longStringSize(a[i]);
        }

        if (capacity > MAX_ARRAY_SIZE) {
            return formatWithBuilder(a, 0);
        }

        final byte[] buf = Objectory.createByteArrayBuffer((int) capacity);

        try {
            int pos = buf.length - 1;
            buf[pos--] = ']';

            for (int i = len - 1; pos >= LONG_WIDTH; i--) {
                pos = writeLongBackward(buf, pos, a[i]);

                if (i == 0) {
                    buf[pos] = '[';
                    return new String(buf, pos, buf.length - pos, StandardCharsets.ISO_8859_1);
                }

                buf[pos] = ' ';
                buf[pos - 1] = ',';
                pos -= 2;
            }
        } finally {
            Objectory.recycle(buf);
        }

        return formatWithBuilder(a, capacity);
    }

    private static String formatFloatingRow(final Object array, final int len, final int maxWidth) {
        final StringBuilder buffer = Objectory.createStringBuilder();

        try {
            // Even "0.0" or "NaN" takes five characters including its share of the delimiters.
            if (len > Objectory.BUFFER_SIZE / 5) {
                final int capacity = floatingCapacity(array, len, maxWidth, buffer);
                final StringBuilder result = new StringBuilder(capacity);
                appendFloatingValues(result, array, 0, len);
                return result.append(']').toString();
            }

            // Only write as many values as are guaranteed to fit. Shorter values can leave room
            // for another batch, even when the whole row exceeds the worst-case pool threshold.
            int from = 0;
            int batch = buffer.capacity() / maxWidth;

            while (batch > 0) {
                final int end = Math.min(len, from + batch);
                appendFloatingValues(buffer, array, from, end);

                if (end == len) {
                    return buffer.append(']').toString();
                }

                from = end;
                batch = (buffer.capacity() - buffer.length() - 1) / maxWidth;
            }

            // Keep the pooled buffer recyclable when the row really is too wide.
            final int prefixLength = buffer.length();
            final StringBuilder result = new StringBuilder(prefixLength + (len - from) * maxWidth + 1);
            // A recycled builder can retain UTF-16 storage. On JDK 25 the range overload copies
            // the ASCII characters without inflating the new builder to match the old one.
            result.append(buffer, 0, prefixLength);
            appendFloatingValues(result, array, from, len);
            return result.append(']').toString();
        } finally {
            Objectory.recycle(buffer);
        }
    }

    // A fixed estimate per element can exhaust the heap on a large row of zeros. Sample across
    // the row so short values stay compact and full-precision values need fewer buffer copies.
    private static int floatingCapacity(final Object array, final int len, final int maxWidth, final StringBuilder sample) {
        long size;

        // Periodic data can put every wide value on a sample point or hide them all. If the input,
        // builder, a resized copy and the final String could strain the heap, measure in bounded batches.
        if ((long) len * maxWidth > Math.min(MAX_ARRAY_SIZE, Runtime.getRuntime().maxMemory() / 4)) {
            final int batch = Math.max(1, sample.capacity() / maxWidth);
            size = 1; // closing bracket

            for (int from = 0; from < len;) {
                final int end = from + Math.min(batch, len - from);
                appendFloatingValues(sample, array, from, end);
                size += sample.length();
                sample.setLength(0);
                from = end;
            }
        } else {
            final int samples = 32;

            for (int i = 0; i < samples; i++) {
                final int index = (int) ((long) i * (len - 1) / (samples - 1));
                appendFloatingValues(sample, array, index, index + 1);
            }

            // Include the closing bracket and round the average width up.
            size = (long) len * (sample.length() / samples + 1);
        }

        // append(double) can reserve 24 characters even for a final 0.0, doubling a full buffer.
        return (int) Math.min(size + 24, MAX_ARRAY_SIZE);
    }

    private static void appendFloatingValues(final StringBuilder sb, final Object array, final int from, final int to) {
        if (array instanceof double[] doubles) {
            sb.append(from == 0 ? "[" : ", ").append(doubles[from]);

            for (int i = from + 1; i < to; i++) {
                sb.append(", ").append(doubles[i]);
            }
        } else if (array instanceof float[] floats) {
            sb.append(from == 0 ? "[" : ", ").append(floats[from]);

            for (int i = from + 1; i < to; i++) {
                sb.append(", ").append(floats[i]);
            }
        } else {
            final Double[] doubles = (Double[]) array;
            sb.append(from == 0 ? "[" : ", ");
            appendBoxedDouble(sb, doubles[from]);

            for (int i = from + 1; i < to; i++) {
                sb.append(", ");
                appendBoxedDouble(sb, doubles[i]);
            }
        }
    }

    private static void appendBoxedDouble(final StringBuilder sb, final Double value) {
        if (value == null) {
            sb.append("null");
        } else {
            sb.append(value.doubleValue());
        }
    }

    private static int intStringSize(final int v) {
        final int neg = v >> 31;
        final int u = ((v ^ neg) - neg) | 1;
        final int t = ((32 - Integer.numberOfLeadingZeros(u)) * 1233) >>> 12;
        return t + 1 - ((u - INT_POW10[t]) >>> 31) - neg;
    }

    private static int longStringSize(final long v) {
        final long neg = v >> 63;
        final long u = ((v ^ neg) - neg) | 1L;
        final int t = ((64 - Long.numberOfLeadingZeros(u)) * 1233) >>> 12;
        return t + 1 - (int) ((u - LONG_POW10[t]) >>> 63) - (int) neg;
    }

    private static int writeIntBackward(final byte[] buf, int pos, final int v) {
        final boolean negative = v < 0;
        int q = negative ? v : -v;

        while (q <= -100) {
            final int q2 = q / 100;
            final int r = (q2 * 100) - q;
            final int pair = r << 1;
            buf[pos] = DIGIT_PAIRS[pair + 1];
            buf[pos - 1] = DIGIT_PAIRS[pair];
            pos -= 2;
            q = q2;
        }

        if (q <= -10) {
            final int pair = (-q) << 1;
            buf[pos] = DIGIT_PAIRS[pair + 1];
            buf[pos - 1] = DIGIT_PAIRS[pair];
            pos -= 2;
        } else {
            buf[pos--] = (byte) ('0' - q);
        }

        if (negative) {
            buf[pos--] = '-';
        }

        return pos;
    }

    private static int writeLongBackward(final byte[] buf, int pos, final long v) {
        final boolean negative = v < 0;
        long q = negative ? v : -v;

        while (q <= Integer.MIN_VALUE) {
            final long q2 = q / 100L;
            final int r = (int) ((q2 * 100L) - q);
            final int pair = r << 1;
            buf[pos] = DIGIT_PAIRS[pair + 1];
            buf[pos - 1] = DIGIT_PAIRS[pair];
            pos -= 2;
            q = q2;
        }

        int iq = (int) q;

        while (iq <= -100) {
            final int iq2 = iq / 100;
            final int r = (iq2 * 100) - iq;
            final int pair = r << 1;
            buf[pos] = DIGIT_PAIRS[pair + 1];
            buf[pos - 1] = DIGIT_PAIRS[pair];
            pos -= 2;
            iq = iq2;
        }

        if (iq <= -10) {
            final int pair = (-iq) << 1;
            buf[pos] = DIGIT_PAIRS[pair + 1];
            buf[pos - 1] = DIGIT_PAIRS[pair];
            pos -= 2;
        } else {
            buf[pos--] = (byte) ('0' - iq);
        }

        if (negative) {
            buf[pos--] = '-';
        }

        return pos;
    }

    static String format1D(final Object[] array) {
        if (array == null) {
            return "null";
        }

        final int len = array.length;

        if (len == 0) {
            return "[]";
        }

        // Exact final component types cannot hold nested arrays or self-references.
        final Class<?> arrayClass = array.getClass();

        if (arrayClass == String[].class) {
            return formatStrings((String[]) array, len);
        } else if (arrayClass == Integer[].class) {
            return formatBoxedInts((Integer[]) array, len);
        } else if (arrayClass == Long[].class) {
            return formatBoxedLongs((Long[]) array, len);
        } else if (arrayClass == Double[].class) {
            return formatBoxedDoubles((Double[]) array, len);
        }

        final StringBuilder sb = builderForMinCapacity(2L * len + 2L + primitiveRowMinLength(array[0]));

        try {
            appendRow(sb, array, null, null, null);
            return sb.toString();
        } finally {
            Objectory.recycle(sb);
        }
    }

    static String format2D(final Object[] array) {
        if (array == null) {
            return "null";
        }

        final int len = array.length;

        if (len == 0) {
            return "[]";
        }

        final Class<?> arrayClass = array.getClass();

        if (arrayClass == int[][].class) {
            return format2DInts((int[][]) array);
        } else if (arrayClass == double[][].class) {
            return format2DDoubles((double[][]) array);
        } else if (arrayClass == long[][].class) {
            return format2DLongs((long[][]) array);
        } else if (arrayClass == String[][].class) {
            return format2DStrings((String[][]) array);
        } else if (arrayClass == boolean[][].class) {
            return format2DBooleans((boolean[][]) array);
        } else if (arrayClass == char[][].class) {
            return format2DChars((char[][]) array);
        } else if (arrayClass == byte[][].class) {
            return format2DBytes((byte[][]) array);
        } else if (arrayClass == short[][].class) {
            return format2DShorts((short[][]) array);
        } else if (arrayClass == float[][].class) {
            return format2DFloats((float[][]) array);
        }

        final StringBuilder sb = builderForMinCapacity(5L * len + primitiveRowMinLength(array[0]));

        try {
            appendRows(sb, array, ",\n ", null, null);
            return sb.toString();
        } finally {
            Objectory.recycle(sb);
        }
    }

    static String format3D(final Object[][] array) {
        if (array == null) {
            return "null";
        }

        final int len = array.length;

        if (len == 0) {
            return "[]";
        }

        final Class<?> arrayClass = array.getClass();

        if (arrayClass == int[][][].class) {
            return format3DInts((int[][][]) array);
        } else if (arrayClass == double[][][].class) {
            return format3DDoubles((double[][][]) array);
        } else if (arrayClass == long[][][].class) {
            return format3DLongs((long[][][]) array);
        } else if (arrayClass == String[][][].class) {
            return format3DStrings((String[][][]) array);
        } else if (arrayClass == boolean[][][].class) {
            return format3DBooleans((boolean[][][]) array);
        } else if (arrayClass == char[][][].class) {
            return format3DChars((char[][][]) array);
        } else if (arrayClass == byte[][][].class) {
            return format3DBytes((byte[][][]) array);
        } else if (arrayClass == short[][][].class) {
            return format3DShorts((short[][][]) array);
        } else if (arrayClass == float[][][].class) {
            return format3DFloats((float[][][]) array);
        }

        final Object[] firstPlane = array[0];
        final Object firstRow = firstPlane == null || firstPlane.length == 0 ? null : firstPlane[0];
        final long minCapacity = 5L * len + (firstPlane == null ? 0L : 5L * firstPlane.length) + primitiveRowMinLength(firstRow);
        final StringBuilder sb = builderForMinCapacity(minCapacity);

        try {
            sb.append('[');
            Traversal traversal = null;

            for (int i = 0; i < len; i++) {
                if (i > 0) {
                    sb.append(",\n ");
                }

                final Object[] plane = array[i];

                // Catch covariant self-references (e.g., cube[0] = cube) immediately at the plane level.
                if (plane == array) {
                    sb.append("[...]");
                } else {
                    traversal = appendRows(sb, plane, ",\n  ", array, traversal);
                }
            }

            sb.append(']');
            return sb.toString();
        } finally {
            Objectory.recycle(sb);
        }
    }

    private static String formatStrings(final String[] a, final int len) {
        return switch (len) {
            case 1 -> "[" + a[0] + "]";
            case 2 -> "[" + a[0] + ", " + a[1] + "]";
            case 3 -> "[" + a[0] + ", " + a[1] + ", " + a[2] + "]";
            case 4 -> "[" + a[0] + ", " + a[1] + ", " + a[2] + ", " + a[3] + "]";
            case 5 -> "[" + a[0] + ", " + a[1] + ", " + a[2] + ", " + a[3] + ", " + a[4] + "]";
            default -> formatStringsLarge(a, len);
        };
    }

    private static String formatStringsLarge(final String[] a, final int len) {
        long totalLen = 2L * len;

        for (int i = 0; i < len; i++) {
            final String s = a[i];
            totalLen += s == null ? 4L : s.length();
        }

        final StringBuilder sb = builderForMinCapacity(totalLen);

        try {
            appendStrings(sb, a);
            return sb.toString();
        } finally {
            Objectory.recycle(sb);
        }
    }

    private static String formatBoxedInts(final Integer[] a, final int len) {
        return switch (len) {
            case 1 -> "[" + a[0] + "]";
            case 2 -> "[" + a[0] + ", " + a[1] + "]";
            case 3 -> "[" + a[0] + ", " + a[1] + ", " + a[2] + "]";
            case 4 -> "[" + a[0] + ", " + a[1] + ", " + a[2] + ", " + a[3] + "]";
            case 5 -> "[" + a[0] + ", " + a[1] + ", " + a[2] + ", " + a[3] + ", " + a[4] + "]";
            default -> formatBoxedIntsLarge(a, len);
        };
    }

    private static String formatBoxedIntsLarge(final Integer[] a, final int len) {
        if (len <= Objectory.BUFFER_SIZE / INT_WIDTH) {
            return formatWithBuilder(a, 0);
        }

        long capacity = 2L * len + INT_WIDTH;

        for (int i = 0; i < len; i++) {
            final Integer v = a[i];
            capacity += v == null ? 4 : intStringSize(v.intValue());
        }

        if (capacity > MAX_ARRAY_SIZE) {
            return formatWithBuilder(a, 0);
        }

        final byte[] buf = Objectory.createByteArrayBuffer((int) capacity);

        try {
            int pos = buf.length - 1;
            buf[pos--] = ']';

            for (int i = len - 1; pos >= INT_WIDTH; i--) {
                final Integer v = a[i];

                if (v == null) {
                    buf[pos] = 'l';
                    buf[pos - 1] = 'l';
                    buf[pos - 2] = 'u';
                    buf[pos - 3] = 'n';
                    pos -= 4;
                } else {
                    pos = writeIntBackward(buf, pos, v.intValue());
                }

                if (i == 0) {
                    buf[pos] = '[';
                    return new String(buf, pos, buf.length - pos, StandardCharsets.ISO_8859_1);
                }

                buf[pos] = ' ';
                buf[pos - 1] = ',';
                pos -= 2;
            }
        } finally {
            Objectory.recycle(buf);
        }

        return formatWithBuilder(a, capacity);
    }

    private static void appendBoxedInts(final StringBuilder sb, final Integer[] a) {
        sb.append('[');
        final Integer first = a[0];

        if (first == null) {
            sb.append("null");
        } else {
            sb.append(first.intValue());
        }

        for (int i = 1, len = a.length; i < len; i++) {
            sb.append(", ");
            final Integer v = a[i];

            if (v == null) {
                sb.append("null");
            } else {
                sb.append(v.intValue());
            }
        }

        sb.append(']');
    }

    private static String formatBoxedLongs(final Long[] a, final int len) {
        return switch (len) {
            case 1 -> "[" + a[0] + "]";
            case 2 -> "[" + a[0] + ", " + a[1] + "]";
            case 3 -> "[" + a[0] + ", " + a[1] + ", " + a[2] + "]";
            case 4 -> "[" + a[0] + ", " + a[1] + ", " + a[2] + ", " + a[3] + "]";
            case 5 -> "[" + a[0] + ", " + a[1] + ", " + a[2] + ", " + a[3] + ", " + a[4] + "]";
            default -> formatBoxedLongsLarge(a, len);
        };
    }

    private static String formatBoxedLongsLarge(final Long[] a, final int len) {
        if (len <= Objectory.BUFFER_SIZE / LONG_WIDTH) {
            return formatWithBuilder(a, 0);
        }

        long capacity = 2L * len + LONG_WIDTH;

        for (int i = 0; i < len; i++) {
            final Long v = a[i];
            capacity += v == null ? 4 : longStringSize(v.longValue());
        }

        if (capacity > MAX_ARRAY_SIZE) {
            return formatWithBuilder(a, 0);
        }

        final byte[] buf = Objectory.createByteArrayBuffer((int) capacity);

        try {
            int pos = buf.length - 1;
            buf[pos--] = ']';

            for (int i = len - 1; pos >= LONG_WIDTH; i--) {
                final Long v = a[i];

                if (v == null) {
                    buf[pos] = 'l';
                    buf[pos - 1] = 'l';
                    buf[pos - 2] = 'u';
                    buf[pos - 3] = 'n';
                    pos -= 4;
                } else {
                    pos = writeLongBackward(buf, pos, v.longValue());
                }

                if (i == 0) {
                    buf[pos] = '[';
                    return new String(buf, pos, buf.length - pos, StandardCharsets.ISO_8859_1);
                }

                buf[pos] = ' ';
                buf[pos - 1] = ',';
                pos -= 2;
            }
        } finally {
            Objectory.recycle(buf);
        }

        return formatWithBuilder(a, capacity);
    }

    private static void appendBoxedLongs(final StringBuilder sb, final Long[] a) {
        sb.append('[');
        final Long first = a[0];

        if (first == null) {
            sb.append("null");
        } else {
            sb.append(first.longValue());
        }

        for (int i = 1, len = a.length; i < len; i++) {
            sb.append(", ");
            final Long v = a[i];

            if (v == null) {
                sb.append("null");
            } else {
                sb.append(v.longValue());
            }
        }

        sb.append(']');
    }

    private static String formatBoxedDoubles(final Double[] a, final int len) {
        return switch (len) {
            case 1 -> "[" + a[0] + "]";
            case 2 -> "[" + a[0] + ", " + a[1] + "]";
            case 3 -> "[" + a[0] + ", " + a[1] + ", " + a[2] + "]";
            case 4 -> "[" + a[0] + ", " + a[1] + ", " + a[2] + ", " + a[3] + "]";
            case 5 -> "[" + a[0] + ", " + a[1] + ", " + a[2] + ", " + a[3] + ", " + a[4] + "]";
            default -> formatFloatingRow(a, len, DOUBLE_WIDTH);
        };
    }

    private static String format2DBooleans(final boolean[][] matrix) {
        final int rows = matrix.length;
        long minCapacity = 3L * rows - 1L;

        for (int i = 0; i < rows; i++) {
            final boolean[] row = matrix[i];
            minCapacity += row == null ? 4L : (row.length == 0 ? 2L : 6L * row.length);
        }

        final StringBuilder sb = builderForMinCapacity(minCapacity);

        try {
            appendBooleanRows(sb, matrix, ",\n ");
            return sb.toString();
        } finally {
            Objectory.recycle(sb);
        }
    }

    private static String format2DChars(final char[][] matrix) {
        final int rows = matrix.length;
        long exactCapacity = 3L * rows - 1L;

        for (int i = 0; i < rows; i++) {
            final char[] row = matrix[i];
            exactCapacity += row == null ? 4L : (row.length == 0 ? 2L : 3L * row.length);
        }

        final StringBuilder sb = builderForMinCapacity(exactCapacity);

        try {
            appendCharRows(sb, matrix, ",\n ");
            return sb.toString();
        } finally {
            Objectory.recycle(sb);
        }
    }

    private static String format2DBytes(final byte[][] matrix) {
        final int rows = matrix.length;
        long minCapacity = 3L * rows - 1L;

        for (int i = 0; i < rows; i++) {
            final byte[] row = matrix[i];
            minCapacity += row == null ? 4L : (row.length == 0 ? 2L : 3L * row.length);
        }

        final StringBuilder sb = builderForMinCapacity(minCapacity);

        try {
            appendByteRows(sb, matrix, ",\n ");
            return sb.toString();
        } finally {
            Objectory.recycle(sb);
        }
    }

    private static String format2DShorts(final short[][] matrix) {
        final int rows = matrix.length;
        long minCapacity = 3L * rows - 1L;

        for (int i = 0; i < rows; i++) {
            final short[] row = matrix[i];
            minCapacity += row == null ? 4L : (row.length == 0 ? 2L : 3L * row.length);
        }

        final StringBuilder sb = builderForMinCapacity(minCapacity);

        try {
            appendShortRows(sb, matrix, ",\n ");
            return sb.toString();
        } finally {
            Objectory.recycle(sb);
        }
    }

    private static String format2DInts(final int[][] matrix) {
        final int rows = matrix.length;
        long minCapacity = 3L * rows - 1L;

        for (int i = 0; i < rows; i++) {
            final int[] row = matrix[i];
            minCapacity += row == null ? 4L : (row.length == 0 ? 2L : 3L * row.length);
        }

        final StringBuilder sb = builderForMinCapacity(minCapacity);

        try {
            appendIntRows(sb, matrix, ",\n ");
            return sb.toString();
        } finally {
            Objectory.recycle(sb);
        }
    }

    private static String format2DLongs(final long[][] matrix) {
        final int rows = matrix.length;
        long minCapacity = 3L * rows - 1L;

        for (int i = 0; i < rows; i++) {
            final long[] row = matrix[i];
            minCapacity += row == null ? 4L : (row.length == 0 ? 2L : 3L * row.length);
        }

        final StringBuilder sb = builderForMinCapacity(minCapacity);

        try {
            appendLongRows(sb, matrix, ",\n ");
            return sb.toString();
        } finally {
            Objectory.recycle(sb);
        }
    }

    private static String format2DFloats(final float[][] matrix) {
        final int rows = matrix.length;
        long minCapacity = 3L * rows - 1L;

        for (int i = 0; i < rows; i++) {
            final float[] row = matrix[i];
            minCapacity += row == null ? 4L : (row.length == 0 ? 2L : 5L * row.length);
        }

        final StringBuilder sb = builderForMinCapacity(minCapacity);

        try {
            appendFloatRows(sb, matrix, ",\n ");
            return sb.toString();
        } finally {
            Objectory.recycle(sb);
        }
    }

    private static String format2DDoubles(final double[][] matrix) {
        final int rows = matrix.length;
        long minCapacity = 3L * rows - 1L;

        for (int i = 0; i < rows; i++) {
            final double[] row = matrix[i];
            minCapacity += row == null ? 4L : (row.length == 0 ? 2L : 5L * row.length);
        }

        final StringBuilder sb = builderForMinCapacity(minCapacity);

        try {
            appendDoubleRows(sb, matrix, ",\n ");
            return sb.toString();
        } finally {
            Objectory.recycle(sb);
        }
    }

    private static String format2DStrings(final String[][] matrix) {
        final int rows = matrix.length;
        long totalLen = 3L * rows - 1L;

        for (int i = 0; i < rows; i++) {
            final String[] row = matrix[i];

            if (row == null) {
                totalLen += 4L;
            } else if (row.length == 0) {
                totalLen += 2L;
            } else {
                totalLen += 2L * row.length;

                for (int j = 0; j < row.length; j++) {
                    final String s = row[j];
                    totalLen += s == null ? 4L : s.length();
                }
            }
        }

        final StringBuilder sb = builderForMinCapacity(totalLen);

        try {
            appendStringRows(sb, matrix, ",\n ");
            return sb.toString();
        } finally {
            Objectory.recycle(sb);
        }
    }

    private static String format3DBooleans(final boolean[][][] cube) {
        final int planes = cube.length;
        long minCapacity = 3L * planes - 1L;

        for (int i = 0; i < planes; i++) {
            final boolean[][] plane = cube[i];

            if (plane == null) {
                minCapacity += 4L;
            } else if (plane.length == 0) {
                minCapacity += 2L;
            } else {
                minCapacity += 4L * plane.length - 2L;

                for (int j = 0; j < plane.length; j++) {
                    final boolean[] row = plane[j];
                    minCapacity += row == null ? 4L : (row.length == 0 ? 2L : 6L * row.length);
                }
            }
        }

        final StringBuilder sb = builderForMinCapacity(minCapacity);

        try {
            sb.append('[');

            for (int i = 0; i < planes; i++) {
                if (i > 0) {
                    sb.append(",\n ");
                }

                final boolean[][] plane = cube[i];

                if (plane == null) {
                    sb.append("null");
                } else if (plane.length == 0) {
                    sb.append("[]");
                } else {
                    appendBooleanRows(sb, plane, ",\n  ");
                }
            }

            sb.append(']');
            return sb.toString();
        } finally {
            Objectory.recycle(sb);
        }
    }

    private static String format3DChars(final char[][][] cube) {
        final int planes = cube.length;
        long exactCapacity = 3L * planes - 1L;

        for (int i = 0; i < planes; i++) {
            final char[][] plane = cube[i];

            if (plane == null) {
                exactCapacity += 4L;
            } else if (plane.length == 0) {
                exactCapacity += 2L;
            } else {
                exactCapacity += 4L * plane.length - 2L;

                for (int j = 0; j < plane.length; j++) {
                    final char[] row = plane[j];
                    exactCapacity += row == null ? 4L : (row.length == 0 ? 2L : 3L * row.length);
                }
            }
        }

        final StringBuilder sb = builderForMinCapacity(exactCapacity);

        try {
            sb.append('[');

            for (int i = 0; i < planes; i++) {
                if (i > 0) {
                    sb.append(",\n ");
                }

                final char[][] plane = cube[i];

                if (plane == null) {
                    sb.append("null");
                } else if (plane.length == 0) {
                    sb.append("[]");
                } else {
                    appendCharRows(sb, plane, ",\n  ");
                }
            }

            sb.append(']');
            return sb.toString();
        } finally {
            Objectory.recycle(sb);
        }
    }

    private static String format3DBytes(final byte[][][] cube) {
        final int planes = cube.length;
        long minCapacity = 3L * planes - 1L;

        for (int i = 0; i < planes; i++) {
            final byte[][] plane = cube[i];

            if (plane == null) {
                minCapacity += 4L;
            } else if (plane.length == 0) {
                minCapacity += 2L;
            } else {
                minCapacity += 4L * plane.length - 2L;

                for (int j = 0; j < plane.length; j++) {
                    final byte[] row = plane[j];
                    minCapacity += row == null ? 4L : (row.length == 0 ? 2L : 3L * row.length);
                }
            }
        }

        final StringBuilder sb = builderForMinCapacity(minCapacity);

        try {
            sb.append('[');

            for (int i = 0; i < planes; i++) {
                if (i > 0) {
                    sb.append(",\n ");
                }

                final byte[][] plane = cube[i];

                if (plane == null) {
                    sb.append("null");
                } else if (plane.length == 0) {
                    sb.append("[]");
                } else {
                    appendByteRows(sb, plane, ",\n  ");
                }
            }

            sb.append(']');
            return sb.toString();
        } finally {
            Objectory.recycle(sb);
        }
    }

    private static String format3DShorts(final short[][][] cube) {
        final int planes = cube.length;
        long minCapacity = 3L * planes - 1L;

        for (int i = 0; i < planes; i++) {
            final short[][] plane = cube[i];

            if (plane == null) {
                minCapacity += 4L;
            } else if (plane.length == 0) {
                minCapacity += 2L;
            } else {
                minCapacity += 4L * plane.length - 2L;

                for (int j = 0; j < plane.length; j++) {
                    final short[] row = plane[j];
                    minCapacity += row == null ? 4L : (row.length == 0 ? 2L : 3L * row.length);
                }
            }
        }

        final StringBuilder sb = builderForMinCapacity(minCapacity);

        try {
            sb.append('[');

            for (int i = 0; i < planes; i++) {
                if (i > 0) {
                    sb.append(",\n ");
                }

                final short[][] plane = cube[i];

                if (plane == null) {
                    sb.append("null");
                } else if (plane.length == 0) {
                    sb.append("[]");
                } else {
                    appendShortRows(sb, plane, ",\n  ");
                }
            }

            sb.append(']');
            return sb.toString();
        } finally {
            Objectory.recycle(sb);
        }
    }

    private static String format3DInts(final int[][][] cube) {
        final int planes = cube.length;
        long minCapacity = 3L * planes - 1L;

        for (int i = 0; i < planes; i++) {
            final int[][] plane = cube[i];

            if (plane == null) {
                minCapacity += 4L;
            } else if (plane.length == 0) {
                minCapacity += 2L;
            } else {
                minCapacity += 4L * plane.length - 2L;

                for (int j = 0; j < plane.length; j++) {
                    final int[] row = plane[j];
                    minCapacity += row == null ? 4L : (row.length == 0 ? 2L : 3L * row.length);
                }
            }
        }

        final StringBuilder sb = builderForMinCapacity(minCapacity);

        try {
            sb.append('[');

            for (int i = 0; i < planes; i++) {
                if (i > 0) {
                    sb.append(",\n ");
                }

                final int[][] plane = cube[i];

                if (plane == null) {
                    sb.append("null");
                } else if (plane.length == 0) {
                    sb.append("[]");
                } else {
                    appendIntRows(sb, plane, ",\n  ");
                }
            }

            sb.append(']');
            return sb.toString();
        } finally {
            Objectory.recycle(sb);
        }
    }

    private static String format3DLongs(final long[][][] cube) {
        final int planes = cube.length;
        long minCapacity = 3L * planes - 1L;

        for (int i = 0; i < planes; i++) {
            final long[][] plane = cube[i];

            if (plane == null) {
                minCapacity += 4L;
            } else if (plane.length == 0) {
                minCapacity += 2L;
            } else {
                minCapacity += 4L * plane.length - 2L;

                for (int j = 0; j < plane.length; j++) {
                    final long[] row = plane[j];
                    minCapacity += row == null ? 4L : (row.length == 0 ? 2L : 3L * row.length);
                }
            }
        }

        final StringBuilder sb = builderForMinCapacity(minCapacity);

        try {
            sb.append('[');

            for (int i = 0; i < planes; i++) {
                if (i > 0) {
                    sb.append(",\n ");
                }

                final long[][] plane = cube[i];

                if (plane == null) {
                    sb.append("null");
                } else if (plane.length == 0) {
                    sb.append("[]");
                } else {
                    appendLongRows(sb, plane, ",\n  ");
                }
            }

            sb.append(']');
            return sb.toString();
        } finally {
            Objectory.recycle(sb);
        }
    }

    private static String format3DFloats(final float[][][] cube) {
        final int planes = cube.length;
        long minCapacity = 3L * planes - 1L;

        for (int i = 0; i < planes; i++) {
            final float[][] plane = cube[i];

            if (plane == null) {
                minCapacity += 4L;
            } else if (plane.length == 0) {
                minCapacity += 2L;
            } else {
                minCapacity += 4L * plane.length - 2L;

                for (int j = 0; j < plane.length; j++) {
                    final float[] row = plane[j];
                    minCapacity += row == null ? 4L : (row.length == 0 ? 2L : 5L * row.length);
                }
            }
        }

        final StringBuilder sb = builderForMinCapacity(minCapacity);

        try {
            sb.append('[');

            for (int i = 0; i < planes; i++) {
                if (i > 0) {
                    sb.append(",\n ");
                }

                final float[][] plane = cube[i];

                if (plane == null) {
                    sb.append("null");
                } else if (plane.length == 0) {
                    sb.append("[]");
                } else {
                    appendFloatRows(sb, plane, ",\n  ");
                }
            }

            sb.append(']');
            return sb.toString();
        } finally {
            Objectory.recycle(sb);
        }
    }

    private static String format3DDoubles(final double[][][] cube) {
        final int planes = cube.length;
        long minCapacity = 3L * planes - 1L;

        for (int i = 0; i < planes; i++) {
            final double[][] plane = cube[i];

            if (plane == null) {
                minCapacity += 4L;
            } else if (plane.length == 0) {
                minCapacity += 2L;
            } else {
                minCapacity += 4L * plane.length - 2L;

                for (int j = 0; j < plane.length; j++) {
                    final double[] row = plane[j];
                    minCapacity += row == null ? 4L : (row.length == 0 ? 2L : 5L * row.length);
                }
            }
        }

        final StringBuilder sb = builderForMinCapacity(minCapacity);

        try {
            sb.append('[');

            for (int i = 0; i < planes; i++) {
                if (i > 0) {
                    sb.append(",\n ");
                }

                final double[][] plane = cube[i];

                if (plane == null) {
                    sb.append("null");
                } else if (plane.length == 0) {
                    sb.append("[]");
                } else {
                    appendDoubleRows(sb, plane, ",\n  ");
                }
            }

            sb.append(']');
            return sb.toString();
        } finally {
            Objectory.recycle(sb);
        }
    }

    private static String format3DStrings(final String[][][] cube) {
        final int planes = cube.length;
        long totalLen = 3L * planes - 1L;

        for (int i = 0; i < planes; i++) {
            final String[][] plane = cube[i];

            if (plane == null) {
                totalLen += 4L;
            } else if (plane.length == 0) {
                totalLen += 2L;
            } else {
                totalLen += 4L * plane.length - 2L;

                for (int j = 0; j < plane.length; j++) {
                    final String[] row = plane[j];

                    if (row == null) {
                        totalLen += 4L;
                    } else if (row.length == 0) {
                        totalLen += 2L;
                    } else {
                        totalLen += 2L * row.length;

                        for (int k = 0; k < row.length; k++) {
                            final String s = row[k];
                            totalLen += s == null ? 4L : s.length();
                        }
                    }
                }
            }
        }

        final StringBuilder sb = builderForMinCapacity(totalLen);

        try {
            sb.append('[');

            for (int i = 0; i < planes; i++) {
                if (i > 0) {
                    sb.append(",\n ");
                }

                final String[][] plane = cube[i];

                if (plane == null) {
                    sb.append("null");
                } else if (plane.length == 0) {
                    sb.append("[]");
                } else {
                    appendStringRows(sb, plane, ",\n  ");
                }
            }

            sb.append(']');
            return sb.toString();
        } finally {
            Objectory.recycle(sb);
        }
    }

    private static void appendBooleanRows(final StringBuilder sb, final boolean[][] rows, final String rowSep) {
        sb.append('[');

        for (int i = 0; i < rows.length; i++) {
            if (i > 0) {
                sb.append(rowSep);
            }

            final boolean[] row = rows[i];

            if (row == null) {
                sb.append("null");
            } else {
                appendBooleans(sb, row);
            }
        }

        sb.append(']');
    }

    private static void appendCharRows(final StringBuilder sb, final char[][] rows, final String rowSep) {
        sb.append('[');

        for (int i = 0; i < rows.length; i++) {
            if (i > 0) {
                sb.append(rowSep);
            }

            final char[] row = rows[i];

            if (row == null) {
                sb.append("null");
            } else {
                appendChars(sb, row);
            }
        }

        sb.append(']');
    }

    private static void appendByteRows(final StringBuilder sb, final byte[][] rows, final String rowSep) {
        sb.append('[');

        for (int i = 0; i < rows.length; i++) {
            if (i > 0) {
                sb.append(rowSep);
            }

            final byte[] row = rows[i];

            if (row == null) {
                sb.append("null");
            } else {
                appendBytes(sb, row);
            }
        }

        sb.append(']');
    }

    private static void appendShortRows(final StringBuilder sb, final short[][] rows, final String rowSep) {
        sb.append('[');

        for (int i = 0; i < rows.length; i++) {
            if (i > 0) {
                sb.append(rowSep);
            }

            final short[] row = rows[i];

            if (row == null) {
                sb.append("null");
            } else {
                appendShorts(sb, row);
            }
        }

        sb.append(']');
    }

    private static void appendIntRows(final StringBuilder sb, final int[][] rows, final String rowSep) {
        sb.append('[');

        for (int i = 0; i < rows.length; i++) {
            if (i > 0) {
                sb.append(rowSep);
            }

            final int[] row = rows[i];

            if (row == null) {
                sb.append("null");
            } else {
                appendInts(sb, row);
            }
        }

        sb.append(']');
    }

    private static void appendLongRows(final StringBuilder sb, final long[][] rows, final String rowSep) {
        sb.append('[');

        for (int i = 0; i < rows.length; i++) {
            if (i > 0) {
                sb.append(rowSep);
            }

            final long[] row = rows[i];

            if (row == null) {
                sb.append("null");
            } else {
                appendLongs(sb, row);
            }
        }

        sb.append(']');
    }

    private static void appendFloatRows(final StringBuilder sb, final float[][] rows, final String rowSep) {
        sb.append('[');

        for (int i = 0; i < rows.length; i++) {
            if (i > 0) {
                sb.append(rowSep);
            }

            final float[] row = rows[i];

            if (row == null) {
                sb.append("null");
            } else {
                appendFloats(sb, row);
            }
        }

        sb.append(']');
    }

    private static void appendDoubleRows(final StringBuilder sb, final double[][] rows, final String rowSep) {
        sb.append('[');

        for (int i = 0; i < rows.length; i++) {
            if (i > 0) {
                sb.append(rowSep);
            }

            final double[] row = rows[i];

            if (row == null) {
                sb.append("null");
            } else {
                appendDoubles(sb, row);
            }
        }

        sb.append(']');
    }

    private static void appendStringRows(final StringBuilder sb, final String[][] rows, final String rowSep) {
        sb.append('[');

        for (int i = 0; i < rows.length; i++) {
            if (i > 0) {
                sb.append(rowSep);
            }

            final String[] row = rows[i];

            if (row == null) {
                sb.append("null");
            } else {
                appendStrings(sb, row);
            }
        }

        sb.append(']');
    }

    private static long primitiveRowMinLength(final Object value) {
        return switch (value) {
            case boolean[] a -> 6L * a.length;
            case char[] a -> 3L * a.length;
            case byte[] a -> 3L * a.length;
            case short[] a -> 3L * a.length;
            case int[] a -> 3L * a.length;
            case long[] a -> 3L * a.length;
            case float[] a -> 5L * a.length;
            case double[] a -> 5L * a.length;
            case null, default -> 0L;
        };
    }

    private static StringBuilder builderForMinCapacity(final long minCapacity) {
        if (minCapacity <= Objectory.BUFFER_SIZE) {
            return Objectory.createStringBuilder();
        }

        return new StringBuilder((int) Math.min(minCapacity, MAX_ARRAY_SIZE));
    }

    private static Traversal appendRows(final StringBuilder sb, final Object[] rows, final String separator, final Object[][] cube, Traversal traversal) {
        if (rows == null) {
            sb.append("null");
            return traversal;
        } else if (rows.length == 0) {
            sb.append("[]");
            return traversal;
        }

        sb.append('[');

        for (int i = 0; i < rows.length; i++) {
            if (i > 0) {
                sb.append(separator);
            }

            final Object current = rows[i];

            if (current instanceof Object[] row) {
                // rows is the outer matrix for a 2D view, or the current plane for a cube.
                if (row == rows || row == cube) {
                    sb.append("[...]");
                } else {
                    traversal = appendRow(sb, row, cube, rows, traversal);
                }
            } else {
                appendValue(sb, current);
            }
        }

        sb.append(']');
        return traversal;
    }

    // A 1D array and a row inside a matrix use the same inline layout. Keeping these ancestors
    // in locals avoids allocating a traversal stack for a row containing a single level of arrays.
    private static Traversal appendRow(final StringBuilder sb, final Object[] row, final Object[][] cube, final Object[] rows, Traversal traversal) {
        sb.append('[');

        for (int i = 0; i < row.length; i++) {
            if (i > 0) {
                sb.append(", ");
            }

            final Object value = row[i];

            if (value instanceof Object[] nested) {
                if (nested.length == 0) {
                    sb.append("[]");
                } else if (nested == row || nested == rows || nested == cube) {
                    sb.append("[...]");
                } else {
                    traversal = appendObjects(sb, nested, cube, rows, row, traversal);
                }
            } else {
                appendValue(sb, value);
            }
        }

        sb.append(']');
        return traversal;
    }

    // A wide array may have thousands of children but only one suspended parent.
    // Reuse the same stack across siblings, rows and planes, growing it only for deeper nesting.
    private static final class Traversal {
        private Object[][] parents = new Object[4][];
        private int[] childIndexes;
        private IdentityHashMap<Object[], Boolean> ancestors;

        boolean contains(final Object[] child, final int depth) {
            if (ancestors != null) {
                return ancestors.containsKey(child);
            }

            // A short identity scan saves a hash table for ordinary nested arrays.
            for (int i = 0; i < depth; i++) {
                if (parents[i] == child) {
                    return true;
                }
            }

            return false;
        }

        void push(final int depth, final Object[] array, final int childIndex) {
            if (depth == parents.length) {
                parents = java.util.Arrays.copyOf(parents, depth * 2);

                if (childIndexes != null) {
                    childIndexes = java.util.Arrays.copyOf(childIndexes, parents.length);
                }

                // Index the active path once nesting exceeds the linear-scan threshold so deeply nested inputs stay linear.
                if (ancestors == null && depth >= ANCESTOR_MAP_THRESHOLD) {
                    ancestors = new IdentityHashMap<>(parents.length);

                    for (int i = 0; i < depth; i++) {
                        ancestors.put(parents[i], Boolean.TRUE);
                    }
                }
            }

            if (ancestors != null) {
                ancestors.put(array, Boolean.TRUE);
            }

            parents[depth] = array;

            // First-child chains need no index stack. When a later child first occurs,
            // the new array's zeroes already describe every suspended ancestor.
            if (childIndexes == null && childIndex != 0) {
                childIndexes = new int[parents.length];
            }

            if (childIndexes != null) {
                childIndexes[depth] = childIndex;
            }
        }

        int nextIndex(final int depth) {
            return childIndexes == null ? 1 : childIndexes[depth] + 1;
        }

        Object[] pop(final int depth) {
            final Object[] array = parents[depth];

            if (ancestors != null) {
                ancestors.remove(array);
            }

            return array;
        }
    }

    // Return the lazily allocated stack so flat inputs need no traversal state.
    private static Traversal appendObjects(final StringBuilder sb, Object[] array, final Object[][] cube, final Object[] rows, final Object[] row,
            Traversal traversal) {
        int depth = 0;
        int index = 0;
        sb.append('[');

        while (true) {
            if (index == array.length) {
                sb.append(']');

                if (depth == 0) {
                    return traversal;
                }

                // Only ancestors are active. A shared child must print in full on each visit.
                array = traversal.pop(--depth);
                index = traversal.nextIndex(depth);
                continue;
            }

            if (index > 0) {
                sb.append(", ");
            }

            final Object value = array[index++];

            if (!(value instanceof Object[] child)) {
                appendValue(sb, value);
            } else if (child.length == 0) {
                sb.append("[]");
            } else if (child == array || child == row || child == rows || child == cube || (depth > 0 && traversal.contains(child, depth))) {
                sb.append("[...]");
            } else {
                if (traversal == null) {
                    traversal = new Traversal();
                }

                traversal.push(depth++, array, index - 1);
                array = child;
                index = 0;
                sb.append('[');
            }
        }
    }

    // Keep fast path tiny (< 35 bytes) so it always inlines into appendRow/appendRows/appendObjects.
    private static void appendValue(final StringBuilder sb, final Object value) {
        if (value == null || !value.getClass().isArray()) {
            appendScalar(sb, value);
        } else {
            appendPrimitiveArray(sb, value);
        }
    }

    // Unbox known wrappers and append String directly so StringBuilder avoids redundant toString/String.valueOf dispatch.
    // Other values, including custom Number and CharSequence types, keep their own toString behavior.
    private static void appendScalar(final StringBuilder sb, final Object value) {
        if (value == null) {
            sb.append("null");
        } else if (value instanceof String s) {
            sb.append(s);
        } else if (value instanceof Number) {
            if (value instanceof Integer n) {
                sb.append(n.intValue());
            } else if (value instanceof Long n) {
                sb.append(n.longValue());
            } else if (value instanceof Double n) {
                sb.append(n.doubleValue());
            } else if (value instanceof Float n) {
                sb.append(n.floatValue());
            } else if (value instanceof Byte n) {
                sb.append(n.intValue());
            } else if (value instanceof Short n) {
                sb.append(n.intValue());
            } else {
                sb.append(value);
            }
        } else if (value instanceof Boolean b) {
            sb.append(b.booleanValue());
        } else if (value instanceof Character ch) {
            sb.append(ch.charValue());
        } else {
            sb.append(value);
        }
    }

    // Append primitive arrays directly to the shared buffer without boxing elements or creating row strings.
    private static void appendPrimitiveArray(final StringBuilder sb, final Object value) {
        switch (value) {
            case int[] row -> appendInts(sb, row);
            case double[] row -> appendDoubles(sb, row);
            case long[] row -> appendLongs(sb, row);
            case boolean[] row -> appendBooleans(sb, row);
            case char[] row -> appendChars(sb, row);
            case byte[] row -> appendBytes(sb, row);
            case short[] row -> appendShorts(sb, row);
            case float[] row -> appendFloats(sb, row);
            default -> throw new AssertionError("Expected a primitive array");
        }
    }

    private static void appendBooleans(final StringBuilder sb, final boolean[] row) {
        final int len = row.length;

        if (len == 0) {
            sb.append("[]");
            return;
        }

        if (len > 16) {
            final long minNeeded = sb.length() + len * 6L;

            if (minNeeded <= MAX_ARRAY_SIZE) {
                sb.ensureCapacity((int) minNeeded);
            }
        }

        sb.append(row[0] ? "[true" : "[false");

        for (int i = 1; i < len; i++) {
            sb.append(row[i] ? ", true" : ", false");
        }

        sb.append(']');
    }

    private static void appendChars(final StringBuilder sb, final char[] row) {
        final int len = row.length;

        if (len == 0) {
            sb.append("[]");
            return;
        }

        if (len > 16) {
            final long needed = sb.length() + len * 3L;

            if (needed <= MAX_ARRAY_SIZE) {
                sb.ensureCapacity((int) needed);
            }
        }

        sb.append('[').append(row[0]);

        for (int i = 1; i < len; i++) {
            sb.append(", ").append(row[i]);
        }

        sb.append(']');
    }

    private static void appendBytes(final StringBuilder sb, final byte[] row) {
        final int len = row.length;

        if (len == 0) {
            sb.append("[]");
            return;
        }

        if (len > 16) {
            final long minNeeded = sb.length() + len * 3L;

            if (minNeeded <= MAX_ARRAY_SIZE) {
                sb.ensureCapacity((int) minNeeded);
            }
        }

        sb.append('[').append(row[0]);

        for (int i = 1; i < len; i++) {
            sb.append(", ").append(row[i]);
        }

        sb.append(']');
    }

    private static void appendShorts(final StringBuilder sb, final short[] row) {
        final int len = row.length;

        if (len == 0) {
            sb.append("[]");
            return;
        }

        if (len > 16) {
            final long minNeeded = sb.length() + len * 3L;

            if (minNeeded <= MAX_ARRAY_SIZE) {
                sb.ensureCapacity((int) minNeeded);
            }
        }

        sb.append('[').append(row[0]);

        for (int i = 1; i < len; i++) {
            sb.append(", ").append(row[i]);
        }

        sb.append(']');
    }

    private static void appendInts(final StringBuilder sb, final int[] row) {
        final int len = row.length;

        if (len == 0) {
            sb.append("[]");
            return;
        }

        if (len > 16) {
            final long minNeeded = sb.length() + len * 3L;

            if (minNeeded <= MAX_ARRAY_SIZE) {
                sb.ensureCapacity((int) minNeeded);
            }
        }

        sb.append('[').append(row[0]);

        for (int i = 1; i < len; i++) {
            sb.append(", ").append(row[i]);
        }

        sb.append(']');
    }

    private static void appendLongs(final StringBuilder sb, final long[] row) {
        final int len = row.length;

        if (len == 0) {
            sb.append("[]");
            return;
        }

        if (len > 16) {
            final long minNeeded = sb.length() + len * 3L;

            if (minNeeded <= MAX_ARRAY_SIZE) {
                sb.ensureCapacity((int) minNeeded);
            }
        }

        sb.append('[').append(row[0]);

        for (int i = 1; i < len; i++) {
            sb.append(", ").append(row[i]);
        }

        sb.append(']');
    }

    private static void appendFloats(final StringBuilder sb, final float[] row) {
        final int len = row.length;

        if (len == 0) {
            sb.append("[]");
            return;
        }

        if (len > 16) {
            final long minNeeded = sb.length() + len * 5L;

            if (minNeeded <= MAX_ARRAY_SIZE) {
                sb.ensureCapacity((int) minNeeded);
            }
        }

        sb.append('[').append(row[0]);

        for (int i = 1; i < len; i++) {
            sb.append(", ").append(row[i]);
        }

        sb.append(']');
    }

    private static void appendDoubles(final StringBuilder sb, final double[] row) {
        final int len = row.length;

        if (len == 0) {
            sb.append("[]");
            return;
        }

        if (len > 16) {
            final long minNeeded = sb.length() + len * 5L;

            if (minNeeded <= MAX_ARRAY_SIZE) {
                sb.ensureCapacity((int) minNeeded);
            }
        }

        sb.append('[').append(row[0]);

        for (int i = 1; i < len; i++) {
            sb.append(", ").append(row[i]);
        }

        sb.append(']');
    }

    private static void appendStrings(final StringBuilder sb, final String[] row) {
        final int len = row.length;

        if (len == 0) {
            sb.append("[]");
            return;
        }

        sb.append('[').append(row[0]);

        for (int i = 1; i < len; i++) {
            sb.append(", ").append(row[i]);
        }

        sb.append(']');
    }
}
