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

import java.util.IdentityHashMap;

/** Formats the array shape selected by the caller, which may be shallower than the runtime type. */
final class ArrayPrinter {
    private ArrayPrinter() {
    }

    static String formatPrimitive(final Object array) {
        if (array == null) {
            return "null";
        }

        // A double can use 24 characters plus its share of the brackets and separators.
        // Keep the type-specific sizing in N for rows that could outgrow the pooled buffer.
        final int length = java.lang.reflect.Array.getLength(array);
        if (length == 0) {
            return "[]";
        } else if (length > Objectory.BUFFER_SIZE / 26) {
            return N.toString(array);
        }

        final StringBuilder sb = Objectory.createStringBuilder();

        try {
            appendValue(sb, array);
            return sb.toString();
        } finally {
            Objectory.recycle(sb);
        }
    }

    static String format1D(final Object[] array) {
        return format(array, false);
    }

    static String format2D(final Object[] array) {
        return format(array, true);
    }

    static String format3D(final Object[][] array) {
        if (array == null) {
            return "null";
        } else if (array.length == 0) {
            return "[]";
        }

        final Object[] first = array[0];
        final StringBuilder sb = builderFor(first == null || first.length == 0 ? null : first[0]);

        try {
            sb.append('[');
            Traversal traversal = null;

            for (int i = 0; i < array.length; i++) {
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

    private static String format(final Object[] array, final boolean multiline) {
        if (array == null) {
            return "null";
        } else if (array.length == 0) {
            return "[]";
        }

        final StringBuilder sb = builderFor(array[0]);

        try {
            if (multiline) {
                appendRows(sb, array, ",\n ", null, null);
            } else {
                appendRow(sb, array, null, null, null);
            }

            return sb.toString();
        } finally {
            Objectory.recycle(sb);
        }
    }

    // A primitive row needs at least one character per value (four for booleans) plus separators
    // and brackets. Skip growth steps already guaranteed by that row without scanning any values.
    private static StringBuilder builderFor(final Object first) {
        int capacity = Objectory.BUFFER_SIZE;

        if (first != null && first.getClass().isArray() && !(first instanceof Object[])) {
            final long minimum = (first instanceof boolean[] ? 6L : 3L) * java.lang.reflect.Array.getLength(first);

            while (capacity < minimum && capacity < Integer.MAX_VALUE / 2) {
                capacity = capacity * 2 + 2;
            }
        }

        return Objectory.createStringBuilder(capacity);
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

                // Index the active path on the first resize so deeply nested inputs stay linear.
                if (ancestors == null) {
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
            parents[depth] = null;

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

    // Unbox known wrappers and append String directly so StringBuilder avoids redundant toString/String.valueOf dispatch.
    // Other values, including custom Number and CharSequence types, keep their own toString behavior.
    private static void appendScalar(final StringBuilder sb, final Object value) {
        switch (value) {
            case String s -> sb.append(s);
            case Integer n -> sb.append(n.intValue());
            case Long n -> sb.append(n.longValue());
            case Double n -> sb.append(n.doubleValue());
            case Float n -> sb.append(n.floatValue());
            case Character ch -> sb.append(ch.charValue());
            case Byte n -> sb.append(n.intValue());
            case Short n -> sb.append(n.intValue());
            case Boolean b -> sb.append(b.booleanValue());
            case null, default -> sb.append(value);
        }
    }

    // Append primitive arrays directly to the shared buffer without boxing elements or creating row strings.
    private static void appendValue(final StringBuilder sb, final Object value) {
        if (value == null || !value.getClass().isArray()) {
            appendScalar(sb, value);
            return;
        }

        sb.append('[');

        switch (value) {
            case boolean[] row -> {
                if (row.length > 0) {
                    sb.append(row[0]);
                    for (int i = 1; i < row.length; i++) {
                        sb.append(", ").append(row[i]);
                    }
                }
            }
            case char[] row -> {
                if (row.length > 0) {
                    sb.append(row[0]);
                    for (int i = 1; i < row.length; i++) {
                        sb.append(", ").append(row[i]);
                    }
                }
            }
            case byte[] row -> {
                if (row.length > 0) {
                    sb.append(row[0]);
                    for (int i = 1; i < row.length; i++) {
                        sb.append(", ").append(row[i]);
                    }
                }
            }
            case short[] row -> {
                if (row.length > 0) {
                    sb.append(row[0]);
                    for (int i = 1; i < row.length; i++) {
                        sb.append(", ").append(row[i]);
                    }
                }
            }
            case int[] row -> {
                if (row.length > 0) {
                    sb.append(row[0]);
                    for (int i = 1; i < row.length; i++) {
                        sb.append(", ").append(row[i]);
                    }
                }
            }
            case long[] row -> {
                if (row.length > 0) {
                    sb.append(row[0]);
                    for (int i = 1; i < row.length; i++) {
                        sb.append(", ").append(row[i]);
                    }
                }
            }
            case float[] row -> {
                if (row.length > 0) {
                    sb.append(row[0]);
                    for (int i = 1; i < row.length; i++) {
                        sb.append(", ").append(row[i]);
                    }
                }
            }
            case double[] row -> {
                if (row.length > 0) {
                    sb.append(row[0]);
                    for (int i = 1; i < row.length; i++) {
                        sb.append(", ").append(row[i]);
                    }
                }
            }
            default -> throw new AssertionError("Expected a primitive array");
        }

        sb.append(']');
    }
}
