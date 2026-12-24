package com.landawn.abacus.util;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import com.landawn.abacus.util.BooleanTuple.BooleanTuple0;
import com.landawn.abacus.util.BooleanTuple.BooleanTuple1;
import com.landawn.abacus.util.BooleanTuple.BooleanTuple2;
import com.landawn.abacus.util.BooleanTuple.BooleanTuple3;
import com.landawn.abacus.util.BooleanTuple.BooleanTuple4;
import com.landawn.abacus.util.BooleanTuple.BooleanTuple5;
import com.landawn.abacus.util.BooleanTuple.BooleanTuple6;
import com.landawn.abacus.util.BooleanTuple.BooleanTuple7;
import com.landawn.abacus.util.BooleanTuple.BooleanTuple8;
import com.landawn.abacus.util.BooleanTuple.BooleanTuple9;
import com.landawn.abacus.util.u.Optional;
import com.landawn.abacus.util.stream.Stream;

class BooleanTupleTest {

    @Nested
    class OfTests {

        @ParameterizedTest(name = "of {0}")
        @MethodSource("factoryInputs")
        void of_allArities_preservesFieldsAndOrder(boolean[] values) {
            BooleanTuple<?> tuple = createWithOf(values);

            assertEquals(values.length, tuple.arity());
            assertArrayEquals(values, publicFields(tuple));
            assertArrayEquals(values, tuple.toArray());
        }

        private static java.util.stream.Stream<boolean[]> factoryInputs() {
            return java.util.stream.Stream.of(new boolean[] { true }, new boolean[] { true, false }, new boolean[] { true, false, true },
                    new boolean[] { true, false, true, false }, new boolean[] { true, false, true, false, true },
                    new boolean[] { true, false, true, false, true, false }, new boolean[] { true, false, true, false, true, false, true },
                    new boolean[] { true, false, true, false, true, false, true, false },
                    new boolean[] { true, false, true, false, true, false, true, false, true });
        }
    }

    @Nested
    class FromTests {

        @ParameterizedTest(name = "from {0}")
        @NullAndEmptySource
        void from_nullOrEmpty_returnsZeroArityTuple(boolean[] values) {
            BooleanTuple0 tuple = assertInstanceOf(BooleanTuple0.class, BooleanTuple.from(values));
            assertEquals(0, tuple.arity());
        }

        @ParameterizedTest(name = "from {0}")
        @MethodSource("arrayInputs")
        void from_selectsArityAndPreservesEveryField(boolean[] values, Class<? extends BooleanTuple<?>> expectedType) {
            BooleanTuple<?> tuple = assertInstanceOf(expectedType, BooleanTuple.from(values.clone()));

            assertEquals(values.length, tuple.arity());
            assertArrayEquals(values, publicFields(tuple));
        }

        private static java.util.stream.Stream<Arguments> arrayInputs() {
            return java.util.stream.Stream.of(Arguments.of(new boolean[] { true }, BooleanTuple1.class),
                    Arguments.of(new boolean[] { true, false }, BooleanTuple2.class), Arguments.of(new boolean[] { true, false, true }, BooleanTuple3.class),
                    Arguments.of(new boolean[] { true, false, true, false }, BooleanTuple4.class),
                    Arguments.of(new boolean[] { true, false, true, false, true }, BooleanTuple5.class),
                    Arguments.of(new boolean[] { true, false, true, false, true, false }, BooleanTuple6.class),
                    Arguments.of(new boolean[] { true, false, true, false, true, false, true }, BooleanTuple7.class),
                    Arguments.of(new boolean[] { true, false, true, false, true, false, true, false }, BooleanTuple8.class),
                    Arguments.of(new boolean[] { true, false, true, false, true, false, true, false, true }, BooleanTuple9.class));
        }

        @ParameterizedTest(name = "from {0}")
        @MethodSource("oversizedInputs")
        void from_tenElements_rejectsUnsupportedArity(boolean[] values) {
            assertThrows(IllegalArgumentException.class, () -> BooleanTuple.from(values));
        }

        private static java.util.stream.Stream<boolean[]> oversizedInputs() {
            return java.util.stream.Stream.of(new boolean[10], new boolean[] { true, false, true, false, true, false, true, false, true, false });
        }

        @Test
        void from_defaultValues_selectsArityForEveryLength() {
            for (int i = 0; i <= 9; i++) {
                boolean[] array = new boolean[i];
                BooleanTuple<?> tuple = BooleanTuple.from(array);
                assertNotNull(tuple);
                assertEquals(i, tuple.arity());
            }
        }
    }

    @Nested
    class ArityTests {

        @ParameterizedTest(name = "{0}")
        @MethodSource("arityCases")
        void arity_inputCases_returnsElementCount(String scenario, BooleanTuple<?> tuple, int expected) {
            assertEquals(expected, tuple.arity(), scenario);
        }

        private static java.util.stream.Stream<Arguments> arityCases() {
            return java.util.stream.Stream.of(Arguments.of("from(new boolean[0])", BooleanTuple.from(new boolean[0]), 0),
                    Arguments.of("of(true)", BooleanTuple.of(true), 1), Arguments.of("of(true, false)", BooleanTuple.of(true, false), 2),
                    Arguments.of("of(true, false, true)", BooleanTuple.of(true, false, true), 3),
                    Arguments.of("of(true, false, true, false)", BooleanTuple.of(true, false, true, false), 4),
                    Arguments.of("of(true, false, true, false, true)", BooleanTuple.of(true, false, true, false, true), 5),
                    Arguments.of("of(true, false, true, false, true, false)", BooleanTuple.of(true, false, true, false, true, false), 6),
                    Arguments.of("of(true, false, true, false, true, false, true)", BooleanTuple.of(true, false, true, false, true, false, true), 7),
                    Arguments.of("of(true, false, true, false, true, false, true, false)", BooleanTuple.of(true, false, true, false, true, false, true, false),
                            8),
                    Arguments.of("of(true, false, true, false, true, false, true, false, true)",
                            BooleanTuple.of(true, false, true, false, true, false, true, false, true), 9));
        }
    }

    @Nested
    class ReversedTests {

        @ParameterizedTest(name = "reverse all fields at arity {0}")
        @ValueSource(ints = { 2, 3, 4, 5, 6, 7, 8, 9 })
        void reversed_preservesTypeAndReversesEveryField(int arity) {
            boolean[] values = sampleValues(arity);
            BooleanTuple<?> tuple = createWithOf(values);
            BooleanTuple<?> reversed = tuple.reversed();

            assertInstanceOf(tuple.getClass(), reversed);
            assertArrayEquals(values, publicFields(tuple));
            boolean[] fields = publicFields(reversed);
            for (int i = 0; i < arity; i++) {
                assertEquals(values[arity - 1 - i], fields[i], "field " + (i + 1));
            }
        }

        @Test
        void reversed_singleton_returnsSameInstance() {
            BooleanTuple.BooleanTuple1 tuple = BooleanTuple.of(true);
            BooleanTuple.BooleanTuple1 reversed = tuple.reversed();
            assertEquals(true, reversed._1);
            assertSame(tuple, reversed);
        }

        @Test
        void reversed_reversesElementOrder() {
            BooleanTuple.BooleanTuple3 tuple = BooleanTuple.of(true, false, false);
            BooleanTuple.BooleanTuple3 reversed = tuple.reversed();

            assertFalse(reversed._1);
            assertFalse(reversed._2);
            assertTrue(reversed._3);
        }

        @Test
        void reversed_concreteEmptyTuple_preservesEmptyValue() {
            var tuple = assertInstanceOf(BooleanTuple0.class, BooleanTuple.from(new boolean[0]));
            BooleanTuple<BooleanTuple0> reversed = tuple.reversed();
            assertNotNull(reversed);
            assertEquals(0, reversed.arity());
        }

        @Test
        void reversed_concreteEmptyTuple_preservesEmptyValue_nonNullResult() {
            var tuple = assertInstanceOf(BooleanTuple0.class, BooleanTuple.from(new boolean[0]));
            BooleanTuple0 reversed = tuple.reversed();
            assertNotNull(reversed);
            assertEquals(tuple, reversed);
        }

        @Test
        void reversed_concreteEmptyTuple_returnsSameInstance() {
            var tuple = assertInstanceOf(BooleanTuple0.class, BooleanTuple.from(new boolean[0]));
            BooleanTuple0 reversed = tuple.reversed();
            assertSame(tuple, reversed);
        }

        @Test
        void reversed_singleton_returnsSameInstance_startsWithTrue() {
            BooleanTuple1 tuple = BooleanTuple.of(true);
            BooleanTuple1 reversed = tuple.reversed();
            assertNotNull(reversed);
            assertSame(tuple, reversed);
            assertEquals(true, reversed._1);
        }

        @Test
        void reversed_pair_returnsDistinctTupleWithReversedFields() {
            BooleanTuple2 tuple = BooleanTuple.of(true, false);
            BooleanTuple2 reversed = tuple.reversed();
            assertNotNull(reversed);
            assertNotSame(tuple, reversed);
            assertEquals(false, reversed._1);
            assertEquals(true, reversed._2);
        }

        @Test
        void reversed_triple_reversesFieldOrder() {
            BooleanTuple3 tuple = BooleanTuple.of(true, false, false);
            BooleanTuple3 reversed = tuple.reversed();
            assertEquals(false, reversed._1);
            assertEquals(false, reversed._2);
            assertEquals(true, reversed._3);
        }

        @Test
        void reversed_triple_returnsSameInstance() {
            BooleanTuple3 tuple = BooleanTuple.of(true, false, true);
            BooleanTuple3 reversed = tuple.reversed();
            assertNotNull(reversed);
            assertSame(tuple, reversed);
            assertEquals(true, reversed._1);
            assertEquals(false, reversed._2);
            assertEquals(true, reversed._3);
        }

        @Test
        void reversed_fiveComponents_reversesFieldOrder() {
            BooleanTuple5 tuple = BooleanTuple.of(true, false, true, false, true);
            BooleanTuple5 reversed = tuple.reversed();
            assertNotNull(reversed);
            assertEquals(true, reversed._1);
            assertEquals(false, reversed._2);
            assertEquals(true, reversed._3);
            assertEquals(false, reversed._4);
            assertEquals(true, reversed._5);
        }

        @Test
        void reversed_highArities_preservesReverseOrder() {
            BooleanTuple.BooleanTuple4 tuple4 = BooleanTuple.of(true, false, true, false);
            BooleanTuple.BooleanTuple4 reversed4 = tuple4.reversed();

            assertEquals(false, reversed4._1);
            assertEquals(true, reversed4._2);
            assertEquals(false, reversed4._3);
            assertEquals(true, reversed4._4);

            BooleanTuple.BooleanTuple5 tuple5 = BooleanTuple.of(true, false, true, false, true);
            BooleanTuple.BooleanTuple5 reversed5 = tuple5.reversed();

            assertEquals(true, reversed5._1);
            assertEquals(false, reversed5._2);
            assertEquals(true, reversed5._3);
            assertEquals(false, reversed5._4);
            assertEquals(true, reversed5._5);
        }

        @Test
        void reversed_alternatingBooleans_startWithPreviousLastValue() {
            BooleanTuple.BooleanTuple4 t = BooleanTuple.of(true, false, true, false);
            assertTrue(t._1);
            assertFalse(t._4);
            BooleanTuple.BooleanTuple4 reversed = t.reversed();
            assertFalse(reversed._1);
            assertTrue(reversed._2);
            assertFalse(reversed._3);
            assertTrue(reversed._4);
        }
    }

    @Nested
    class ContainsTests {

        @ParameterizedTest(name = "arity {0}: contains checks every component")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void contains_checksEveryComponentAndRejectsMissingValue(int arity) {
            for (int position = 0; position < arity; position++) {
                boolean[] values = new boolean[arity];
                values[position] = true;
                assertTrue(BooleanTuple.from(values).contains(true), "position " + position);
            }
            assertFalse(BooleanTuple.from(new boolean[arity]).contains(true));
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("containsCases")
        void contains_inputCases_matchExpectedMembership(String scenario, BooleanTuple<?> tuple, boolean[] present, boolean[] absent) {
            for (boolean value : present) {
                assertTrue(tuple.contains(value), scenario + ": expected to contain " + value);
            }
            for (boolean value : absent) {
                assertFalse(tuple.contains(value), scenario + ": expected to exclude " + value);
            }
        }

        private static java.util.stream.Stream<Arguments> containsCases() {
            return java.util.stream.Stream.of(
                    Arguments.of("from(new boolean[0])", BooleanTuple.from(new boolean[0]), new boolean[] {}, new boolean[] { true, false }),
                    Arguments.of("of(false)", BooleanTuple.of(false), new boolean[] { false }, new boolean[] { true }),
                    Arguments.of("of(true)", BooleanTuple.of(true), new boolean[] { true }, new boolean[] { false }),
                    Arguments.of("of(true, false)", BooleanTuple.of(true, false), new boolean[] { true, false }, new boolean[] {}),
                    Arguments.of("of(true, true)", BooleanTuple.of(true, true), new boolean[] { true }, new boolean[] { false }),
                    Arguments.of("of(true, false, true)", BooleanTuple.of(true, false, true), new boolean[] { true, false }, new boolean[] {}),
                    Arguments.of("of(false, false, false, false)", BooleanTuple.of(false, false, false, false), new boolean[] {}, new boolean[] { true }),
                    Arguments.of("of(false, false, false, true)", BooleanTuple.of(false, false, false, true), new boolean[] { true }, new boolean[] {}),
                    Arguments.of("of(false, false, true, false)", BooleanTuple.of(false, false, true, false), new boolean[] { true }, new boolean[] {}),
                    Arguments.of("of(false, true, false, false)", BooleanTuple.of(false, true, false, false), new boolean[] { true }, new boolean[] {}),
                    Arguments.of("of(true, false, true, false)", BooleanTuple.of(true, false, true, false), new boolean[] { true, false }, new boolean[] {}),
                    Arguments.of("of(false, false, false, false, false)", BooleanTuple.of(false, false, false, false, false), new boolean[] {},
                            new boolean[] { true }),
                    Arguments.of("of(false, false, false, false, true)", BooleanTuple.of(false, false, false, false, true), new boolean[] { true },
                            new boolean[] {}),
                    Arguments.of("of(false, false, false, true, false)", BooleanTuple.of(false, false, false, true, false), new boolean[] { true },
                            new boolean[] {}),
                    Arguments.of("of(false, false, true, false, false)", BooleanTuple.of(false, false, true, false, false), new boolean[] { true },
                            new boolean[] {}),
                    Arguments.of("of(false, true, false, false, false)", BooleanTuple.of(false, true, false, false, false), new boolean[] { true },
                            new boolean[] {}),
                    Arguments.of("of(true, false, true, false, true)", BooleanTuple.of(true, false, true, false, true), new boolean[] { true, false },
                            new boolean[] {}),
                    Arguments.of("of(true, true, true, true, true)", BooleanTuple.of(true, true, true, true, true), new boolean[] { true },
                            new boolean[] { false }),
                    Arguments.of("of(true, false, true, false, true, false)", BooleanTuple.of(true, false, true, false, true, false),
                            new boolean[] { true, false }, new boolean[] {}),
                    Arguments.of("of(true, false, true, false, true, false, true)", BooleanTuple.of(true, false, true, false, true, false, true),
                            new boolean[] { true, false }, new boolean[] {}),
                    Arguments.of("of(true, true, true, true, true, true, true)", BooleanTuple.of(true, true, true, true, true, true, true),
                            new boolean[] { true }, new boolean[] { false }),
                    Arguments.of("of(true, false, true, false, true, false, true, false)", BooleanTuple.of(true, false, true, false, true, false, true, false),
                            new boolean[] { true, false }, new boolean[] {}),
                    Arguments.of("of(true, false, true, false, true, false, true, false, true)",
                            BooleanTuple.of(true, false, true, false, true, false, true, false, true), new boolean[] { true, false }, new boolean[] {}));
        }

        @Test
        void contains_findsFalseBetweenTrueValues() {
            BooleanTuple.BooleanTuple5 t = BooleanTuple.of(true, false, true, false, true);
            assertTrue(t._1);
            assertTrue(t._5);
            assertTrue(t.contains(false));
        }
    }

    @Nested
    class ToArrayTests {

        @Test
        void toArray_immutability() {
            BooleanTuple2 tuple = BooleanTuple.of(true, false);
            boolean[] array1 = tuple.toArray();
            boolean[] array2 = tuple.toArray();
            assertNotSame(array1, array2);
        }

        @Test
        void toArray_independence() {
            BooleanTuple3 tuple = BooleanTuple.of(true, false, true);
            boolean[] array = tuple.toArray();
            array[0] = false;
            assertEquals(true, tuple._1); // Tuple should be unaffected
        }

        @Test
        void toArray_preservesElements() {
            BooleanTuple.BooleanTuple3 tuple = BooleanTuple.of(true, false, true);
            boolean[] array = tuple.toArray();

            assertEquals(3, array.length);
            assertTrue(array[0]);
            assertFalse(array[1]);
            assertTrue(array[2]);
        }

        @Test
        void toArray_triple_mutationLeavesOriginalValueUnchanged() {
            BooleanTuple3 tuple = BooleanTuple.of(true, false, true);
            boolean[] array = tuple.toArray();
            assertArrayEquals(new boolean[] { true, false, true }, array);

            // Verify it's a copy
            array[0] = false;
            assertEquals(true, tuple._1);
        }

        @Test
        void toArrayModificationDoesNotAffectTuple() {
            BooleanTuple3 tuple = BooleanTuple.of(true, false, true);
            boolean[] array = tuple.toArray();
            array[0] = true;
            assertEquals(true, tuple._1);
        }

        @Test
        void toArray_concreteEmptyTuple_returnsEmptyArray() {
            var tuple = assertInstanceOf(BooleanTuple0.class, BooleanTuple.from(new boolean[0]));
            boolean[] array = tuple.toArray();
            assertEquals(0, array.length);
        }

        @Test
        void toArray_concreteEmptyTuple_returnsEmptyArray_nonNullResult() {
            var tuple = assertInstanceOf(BooleanTuple0.class, BooleanTuple.from(new boolean[0]));
            boolean[] array = tuple.toArray();
            assertNotNull(array);
            assertEquals(0, array.length);
        }

        @Test
        void toArray_singleton_preservesLengthAndOrder() {
            BooleanTuple1 tuple = BooleanTuple.of(true);
            boolean[] array = tuple.toArray();
            assertNotNull(array);
            assertEquals(1, array.length);
            assertEquals(true, array[0]);
        }

        @Test
        void toArray_singleton_exportsExpectedArray() {
            BooleanTuple1 tuple = BooleanTuple.of(true);
            boolean[] array = tuple.toArray();
            assertArrayEquals(new boolean[] { true }, array);
        }

        @Test
        void toArray_pair_exportsExpectedArray_startsWithTrue() {
            BooleanTuple2 tuple = BooleanTuple.of(true, false);
            boolean[] array = tuple.toArray();
            assertNotNull(array);
            assertEquals(2, array.length);
            assertArrayEquals(new boolean[] { true, false }, array);
        }

        @Test
        void toArray_pair_exportsExpectedArray() {
            BooleanTuple2 tuple = BooleanTuple.of(true, false);
            boolean[] array = tuple.toArray();
            assertArrayEquals(new boolean[] { true, false }, array);
        }

        @Test
        void toArray_triple_exportsExpectedArray_startsWithTrue() {
            BooleanTuple3 tuple = BooleanTuple.of(true, false, true);
            boolean[] array = tuple.toArray();
            assertNotNull(array);
            assertArrayEquals(new boolean[] { true, false, true }, array);
        }

        @Test
        void toArray_triple_exportsExpectedArray() {
            BooleanTuple3 tuple = BooleanTuple.of(true, false, true);
            boolean[] array = tuple.toArray();
            assertArrayEquals(new boolean[] { true, false, true }, array);
        }

        @Test
        void toArray_highArities_preservesEveryComponent() {
            // Test all tuple arities 4-9 for basic functionality
            BooleanTuple.BooleanTuple4 tuple4 = BooleanTuple.of(true, false, true, false);
            assertEquals(4, tuple4.arity());
            assertArrayEquals(new boolean[] { true, false, true, false }, tuple4.toArray());

            BooleanTuple.BooleanTuple5 tuple5 = BooleanTuple.of(true, false, true, false, true);
            assertEquals(5, tuple5.arity());
            assertArrayEquals(new boolean[] { true, false, true, false, true }, tuple5.toArray());

            BooleanTuple.BooleanTuple6 tuple6 = BooleanTuple.of(true, false, true, false, true, false);
            assertEquals(6, tuple6.arity());
            assertArrayEquals(new boolean[] { true, false, true, false, true, false }, tuple6.toArray());

            BooleanTuple.BooleanTuple7 tuple7 = BooleanTuple.of(true, false, true, false, true, false, true);
            assertEquals(7, tuple7.arity());
            assertArrayEquals(new boolean[] { true, false, true, false, true, false, true }, tuple7.toArray());

            BooleanTuple.BooleanTuple8 tuple8 = BooleanTuple.of(true, false, true, false, true, false, true, false);
            assertEquals(8, tuple8.arity());
            assertArrayEquals(new boolean[] { true, false, true, false, true, false, true, false }, tuple8.toArray());

            BooleanTuple.BooleanTuple9 tuple9 = BooleanTuple.of(true, false, true, false, true, false, true, false, true);
            assertEquals(9, tuple9.arity());
            assertArrayEquals(new boolean[] { true, false, true, false, true, false, true, false, true }, tuple9.toArray());
        }
    }

    @Nested
    class ToListTests {

        @Test
        void toList_independence() {
            BooleanTuple3 tuple = BooleanTuple.of(true, false, true);
            BooleanList list = tuple.toList();
            list.set(0, false);
            assertEquals(true, tuple._1); // Tuple should be unaffected
        }

        @Test
        void toList_concreteEmptyTuple_returnsEmptyList() {
            var tuple = assertInstanceOf(BooleanTuple0.class, BooleanTuple.from(new boolean[0]));
            BooleanList list = tuple.toList();
            assertEquals(0, list.size());
        }

        @Test
        void toList_singleton_preservesSizeAndOrder() {
            BooleanTuple1 tuple = BooleanTuple.of(true);
            BooleanList list = tuple.toList();
            assertEquals(1, list.size());
            assertEquals(true, list.get(0));
        }

        @Test
        void toList_triple_preservesSizeAndOrder() {
            BooleanTuple3 tuple = BooleanTuple.of(true, false, true);
            BooleanList list = tuple.toList();
            assertEquals(3, list.size());
            assertEquals(true, list.get(0));
            assertEquals(false, list.get(1));
            assertEquals(true, list.get(2));
        }

        @Test
        void toList_aritiesFourToNine_preservesSizeAndOrder() {
            BooleanTuple4 tuple4 = BooleanTuple.of(true, false, true, false);
            BooleanList list4 = tuple4.toList();
            assertEquals(4, list4.size());
            assertEquals(false, list4.get(3));

            BooleanTuple9 tuple9 = BooleanTuple.of(true, false, true, false, true, false, true, false, true);
            BooleanList list9 = tuple9.toList();
            assertEquals(9, list9.size());
            assertEquals(true, list9.get(8));
        }

        @Test
        void toList_concreteEmptyTuple_returnsEmptyList_nonNullResult() {
            var tuple = assertInstanceOf(BooleanTuple0.class, BooleanTuple.from(new boolean[0]));
            BooleanList list = tuple.toList();
            assertNotNull(list);
            assertEquals(0, list.size());
        }

        @Test
        void toList_concreteEmptyTuple_returnsEmptyList_isEmpty() {
            var tuple = assertInstanceOf(BooleanTuple0.class, BooleanTuple.from(new boolean[0]));
            BooleanList list = tuple.toList();
            assertNotNull(list);
            assertTrue(list.isEmpty());
        }

        @Test
        void toList_singleton_preservesSizeAndOrder_startsWithTrue() {
            BooleanTuple1 tuple = BooleanTuple.of(true);
            BooleanList list = tuple.toList();
            assertNotNull(list);
            assertEquals(1, list.size());
            assertEquals(true, list.get(0));
        }

        @Test
        void toList_pair_preservesSizeAndOrder() {
            BooleanTuple2 tuple = BooleanTuple.of(true, false);
            BooleanList list = tuple.toList();
            assertNotNull(list);
            assertEquals(2, list.size());
            assertEquals(true, list.get(0));
            assertEquals(false, list.get(1));
        }

        @Test
        void toList_pair_preservesSize() {
            BooleanTuple2 tuple = BooleanTuple.of(true, false);
            BooleanList list = tuple.toList();
            assertNotNull(list);
            assertEquals(2, list.size());
        }

        @Test
        void toList_triple_preservesSizeAndOrder_startsWithTrue() {
            BooleanTuple3 tuple = BooleanTuple.of(true, false, true);
            BooleanList list = tuple.toList();
            assertNotNull(list);
            assertEquals(3, list.size());
            assertEquals(true, list.get(0));
            assertEquals(false, list.get(1));
            assertEquals(true, list.get(2));
        }
    }

    @Nested
    class ForEachTests {

        @ParameterizedTest(name = "one callback per component at arity {0}")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void forEach_callsConsumerOncePerComponent(int arity) {
            BooleanTuple<?> tuple = createWithOf(sampleValues(arity));
            List<Integer> count = new ArrayList<>();
            tuple.forEach(v -> count.add(1));
            assertEquals(arity, count.size());
        }

        @ParameterizedTest(name = "collects {0}")
        @MethodSource("collectsInputs")
        void forEach_collectsEveryComponent(boolean[] input) {
            BooleanTuple<?> tuple = createWithOf(input);
            List<Boolean> values = new ArrayList<>();
            tuple.forEach(values::add);
            assertEquals(input.length, values.size());
        }

        private static java.util.stream.Stream<boolean[]> collectsInputs() {
            return java.util.stream.Stream.of(new boolean[] { true, false, true, false }, new boolean[] { true, false, true, false, true },
                    new boolean[] { true, false, true, false, true, false }, new boolean[] { true, false, true, false, true, false, true },
                    new boolean[] { true, false, true, false, true, false, true, false },
                    new boolean[] { true, false, true, false, true, false, true, false, true });
        }

        @Test
        void forEach_withException() {
            BooleanTuple2 tuple = BooleanTuple.of(true, false);
            assertThrows(RuntimeException.class, () -> {
                tuple.forEach(b -> {
                    if (!b) {
                        throw new RuntimeException("test exception");
                    }
                });
            });
        }

        @Test
        void forEach_concreteEmptyTuple_skipsConsumer() {
            var tuple = assertInstanceOf(BooleanTuple0.class, BooleanTuple.from(new boolean[0]));
            List<Boolean> result = new ArrayList<>();
            tuple.forEach(i -> result.add(i));
            assertEquals(0, result.size());
        }

        @Test
        void forEach_singleton_visitsComponentsInOrder() {
            BooleanTuple1 tuple = BooleanTuple.of(true);
            List<Boolean> result = new ArrayList<>();
            tuple.forEach(i -> result.add(i));
            assertEquals(1, result.size());
            assertEquals(Boolean.valueOf(true), result.get(0));
        }

        @Test
        void forEach_pair_visitsComponentsInOrder() {
            BooleanTuple2 tuple = BooleanTuple.of(true, false);
            List<Boolean> result = new ArrayList<>();
            tuple.forEach(i -> result.add(i));
            assertEquals(2, result.size());
            assertEquals(Boolean.valueOf(true), result.get(0));
            assertEquals(Boolean.valueOf(false), result.get(1));
        }

        @Test
        void forEach_triple_visitsComponentsInOrder_boxedComponents() {
            BooleanTuple3 tuple = BooleanTuple.of(true, false, true);
            List<Boolean> result = new ArrayList<>();
            tuple.forEach(i -> result.add(i));
            assertEquals(3, result.size());
            assertEquals(Boolean.valueOf(true), result.get(0));
            assertEquals(Boolean.valueOf(false), result.get(1));
            assertEquals(Boolean.valueOf(true), result.get(2));
        }

        @Test
        void forEach_triple_visitsComponentsInOrder_startsWithTrue() {
            BooleanTuple3 tuple = BooleanTuple.of(true, false, true);
            List<Boolean> result = new ArrayList<>();
            tuple.forEach(i -> result.add(i));
            assertEquals(3, result.size());
            assertEquals(Boolean.valueOf(true), result.get(2));
        }

        @Test
        void forEach_fourComponents_visitsComponentsInOrder() {
            BooleanTuple4 tuple = BooleanTuple.of(true, false, true, false);
            List<Boolean> result = new ArrayList<>();
            tuple.forEach(i -> result.add(i));
            assertEquals(4, result.size());
            assertEquals(Boolean.valueOf(false), result.get(3));
        }

        @Test
        void forEach_concreteEmptyTuple_skipsConsumer_lambdaConsumer() throws Exception {
            var tuple = assertInstanceOf(BooleanTuple0.class, BooleanTuple.from(new boolean[0]));
            List<Boolean> results = new ArrayList<>();
            tuple.forEach(b -> results.add(b));
            assertEquals(0, results.size());
        }

        @Test
        void forEach_concreteEmptyTuple_skipsConsumer_methodReference() {
            var tuple = assertInstanceOf(BooleanTuple0.class, BooleanTuple.from(new boolean[0]));
            List<Boolean> collected = new ArrayList<>();
            tuple.forEach(collected::add);
            assertTrue(collected.isEmpty());
        }

        @Test
        void forEach_singleton_visitsComponentsInOrder_startsWithTrue() throws Exception {
            BooleanTuple1 tuple = BooleanTuple.of(true);
            List<Boolean> results = new ArrayList<>();
            tuple.forEach(b -> results.add(b));
            assertEquals(1, results.size());
            assertEquals(true, results.get(0));
        }

        @Test
        void forEach_pair_collectsComponentsInOrder() {
            BooleanTuple2 tuple = BooleanTuple.of(true, false);
            List<Boolean> values = new ArrayList<>();
            tuple.forEach(values::add);
            assertEquals(2, values.size());
            assertEquals(true, values.get(0));
            assertEquals(false, values.get(1));
        }

        @Test
        void forEach_triple_visitsComponentsInOrder() throws Exception {
            BooleanTuple3 tuple = BooleanTuple.of(true, false, true);
            List<Boolean> results = new ArrayList<>();
            tuple.forEach(b -> results.add(b));
            assertEquals(3, results.size());
            assertEquals(true, results.get(0));
            assertEquals(false, results.get(1));
            assertEquals(true, results.get(2));
        }
    }

    @Nested
    class StreamTests {

        @Test
        void stream_triple_filtersComponents_inlineStream() {
            BooleanTuple3 tuple = BooleanTuple.of(true, false, true);
            long trueCount = tuple.stream().filter(b -> b).count();
            assertEquals(2, trueCount);
        }

        @Test
        void stream_visitsElements() {
            BooleanTuple.BooleanTuple3 tuple = BooleanTuple.of(true, false, true);
            long trueCount = tuple.stream().filter(b -> b).count();

            assertEquals(2, trueCount);
        }

        @Test
        void stream_triple_filtersComponents() {
            BooleanTuple3 tuple = BooleanTuple.of(true, false, true);
            long count = tuple.stream().filter(b -> b).count();
            assertEquals(2, count);
        }

        @Test
        void streamOperationsOnHighArityTuples() {
            BooleanTuple.BooleanTuple5 tuple5 = BooleanTuple.of(true, false, true, true, false);

            long trueCount = tuple5.stream().filter(b -> b).count();
            assertEquals(3, trueCount);

            long falseCount = tuple5.stream().filter(b -> !b).count();
            assertEquals(2, falseCount);
        }

        @Test
        void stream_concreteEmptyTuple_countsComponents() {
            var tuple = assertInstanceOf(BooleanTuple0.class, BooleanTuple.from(new boolean[0]));
            Stream<Boolean> stream = tuple.stream();
            assertEquals(0, stream.count());
        }

        @Test
        void stream_singleton_countsComponents() {
            BooleanTuple1 tuple = BooleanTuple.of(true);
            Stream<Boolean> stream = tuple.stream();
            assertEquals(1, stream.count());
        }

        @Test
        void stream_triple_countsComponents() {
            BooleanTuple3 tuple = BooleanTuple.of(true, false, true);
            Stream<Boolean> stream = tuple.stream();
            assertEquals(3, stream.count());
        }

        @Test
        void stream_aritiesFourToNine_countsComponents() {
            BooleanTuple4 tuple4 = BooleanTuple.of(true, false, true, false);
            assertEquals(4, tuple4.stream().count());

            BooleanTuple9 tuple9 = BooleanTuple.of(true, false, true, false, true, false, true, false, true);
            assertEquals(9, tuple9.stream().count());
        }

        @Test
        void stream_concreteEmptyTuple_countsComponents_inlineStream() {
            var tuple = assertInstanceOf(BooleanTuple0.class, BooleanTuple.from(new boolean[0]));
            long count = tuple.stream().count();
            assertEquals(0, count);
        }

        @Test
        void stream_singleton_countsComponents_inlineStream() {
            BooleanTuple1 tuple = BooleanTuple.of(true);
            long count = tuple.stream().count();
            assertEquals(1, count);
        }

        @Test
        void stream_singleton_filtersComponents() {
            BooleanTuple1 tuple = BooleanTuple.of(true);
            long trueCount = tuple.stream().filter(b -> b).count();
            assertEquals(1, trueCount);
        }

        @Test
        void stream_pair_countsComponents() {
            BooleanTuple2 tuple = BooleanTuple.of(true, false);
            long count = tuple.stream().count();
            assertEquals(2, count);
        }

        @Test
        void stream_pair_countsTrueValues() {
            BooleanTuple2 tuple = BooleanTuple.of(true, false);
            long trueCount = tuple.stream().filter(b -> b).count();
            assertEquals(1, trueCount);
        }

        @Test
        void tuple3_stream_allMatch() {
            BooleanTuple3 tuple = BooleanTuple.of(true, true, true);
            boolean allTrue = tuple.stream().allMatch(b -> b);
            assertTrue(allTrue);
        }

        @Test
        void tuple1_stream_returnsDetachedObjectArray() {
            for (boolean val : new boolean[] { false, true }) {
                BooleanTuple1 tuple = BooleanTuple.of(val);
                Object[] streamArray = tuple.stream().toArray();
                assertEquals(Object[].class, streamArray.getClass());
                assertArrayEquals(new Object[] { val }, streamArray);
                // Stream.toArray() must return a true Object[] so callers can store non-Boolean elements without ArrayStoreException.
                streamArray[0] = "compatible-with-Object[]";
                assertEquals("compatible-with-Object[]", streamArray[0]);

                assertEquals(List.of(val), tuple.stream().toList());
                assertArrayEquals(new boolean[] { val }, tuple.toArray());
            }
        }

        /** A target collection that keeps (and later mutates) the collection handed to {@code addAll}. */
        private final class RetainingCollection extends java.util.AbstractCollection<Boolean> {
            private final List<Boolean> inner = new ArrayList<>();
            private java.util.Collection<? extends Boolean> retained;

            @Override
            public boolean addAll(final java.util.Collection<? extends Boolean> c) {
                retained = c;
                return inner.addAll(c);
            }

            @Override
            public boolean add(final Boolean b) {
                return inner.add(b);
            }

            @Override
            public java.util.Iterator<Boolean> iterator() {
                return inner.iterator();
            }

            @Override
            public int size() {
                return inner.size();
            }
        }

        @Test
        @SuppressWarnings("unchecked")
        void stream_mutatingTheRetainedToCollectionSourceCannotLeakIntoOtherStreams() {
            // Regression: arities 1..3 used to stream shared static arrays, and toCollection passes a writable Arrays.asList
            // view of the stream's array to a non-ArrayList target's addAll. Mutating that view rewrote what every later
            // stream of an equal tuple returned, including tuples created afterwards.
            for (int arity = 1; arity <= 9; arity++) {
                for (int pattern = 0; pattern < (1 << arity); pattern++) {
                    final boolean[] values = new boolean[arity];
                    final List<Boolean> expected = new ArrayList<>(arity);
                    for (int i = 0; i < arity; i++) {
                        values[i] = ((pattern >>> i) & 1) != 0;
                        expected.add(values[i]);
                    }

                    final BooleanTuple<?> tuple = BooleanTuple.from(values);
                    final RetainingCollection target = tuple.stream().toCollection(RetainingCollection::new);
                    assertEquals(expected, new ArrayList<>(target));

                    if (target.retained instanceof List) {
                        final List<Object> view = (List<Object>) (java.util.Collection<?>) target.retained;
                        try {
                            for (int i = 0; i < view.size(); i++) {
                                view.set(i, !((Boolean) view.get(i)));
                            }
                        } catch (final UnsupportedOperationException ignored) {
                            // a read-only view is also acceptable
                        }
                    }

                    assertEquals(expected, tuple.stream().toList(), "original tuple, arity " + arity);
                    assertEquals(expected, BooleanTuple.from(values.clone()).stream().toList(), "new tuple, arity " + arity);
                }
            }
        }

        @Test
        void stream_acrossAllArities_returnsExactElements() {
            for (int arity = 0; arity <= 9; arity++) {
                boolean[] values = new boolean[arity];
                List<Boolean> expected = new ArrayList<>(arity);
                for (int i = 0; i < arity; i++) {
                    values[i] = ((i * 3 + arity) & 1) == 0;
                    expected.add(values[i]);
                }

                BooleanTuple<?> tuple = BooleanTuple.from(values);
                Object[] raw = tuple.stream().toArray();
                assertEquals(Object[].class, raw.getClass());
                assertEquals(expected, tuple.stream().toList());
                assertArrayEquals(expected.toArray(), raw);
            }
        }

        @Test
        void toArray_mutationsDoNotAffectStreamsAcrossAllArities() {
            for (int arity = 1; arity <= 9; arity++) {
                boolean[] values = new boolean[arity];
                for (int i = 0; i < arity; i++) {
                    values[i] = (i % 2 == 0);
                }
                BooleanTuple<?> tuple = BooleanTuple.from(values);
                final var stream = tuple.stream();
                boolean[] first = tuple.toArray();
                first[0] = !first[0];
                assertEquals(values[0], stream.toList().get(0));
                assertArrayEquals(values, tuple.toArray());
            }
        }
    }

    @Nested
    class AcceptTests {

        @Test
        void accept_triple_passesTupleToConsumer() {
            BooleanTuple3 tuple = BooleanTuple.of(true, false, true);
            List<Boolean> result = new ArrayList<>();
            tuple.accept(t -> {
                result.add(t._1);
                result.add(t._2);
                result.add(t._3);
            });
            assertEquals(3, result.size());
            assertTrue(result.get(0));
            assertFalse(result.get(1));
            assertTrue(result.get(2));
        }

        @Test
        void accept_pair_invokesConsumerOnce() {
            {
                BooleanTuple.BooleanTuple2 tuple = BooleanTuple.of(true, false);
                List<Integer> count = new ArrayList<>();
                tuple.accept((a, b) -> count.add(1));
                assertEquals(1, count.size());
            }
        }

        @Test
        void accept_triple_invokesConsumerOnce() {
            {
                BooleanTuple.BooleanTuple3 tuple = BooleanTuple.of(true, false, true);
                List<Integer> count = new ArrayList<>();
                tuple.accept((a, b, c) -> count.add(1));
                assertEquals(1, count.size());
            }
        }

        @Test
        void accept_pair_combinesComponentsInConsumer() {
            BooleanTuple2 tuple = BooleanTuple.of(true, false);
            List<String> results = new ArrayList<>();
            tuple.accept((a, b) -> results.add(a + "," + b));
            assertEquals(1, results.size());
            assertEquals("true,false", results.get(0));
        }

        @Test
        void accept_pair_passesComponentsInOrder() throws Exception {
            BooleanTuple2 tuple = BooleanTuple.of(true, false);
            List<Boolean> results = new ArrayList<>();
            tuple.accept((a, b) -> {
                results.add(a);
                results.add(b);
            });
            assertEquals(2, results.size());
            assertEquals(true, results.get(0));
            assertEquals(false, results.get(1));
        }

        @Test
        void accept_pair_passesComponentsInOrder_boxedComponents() {
            BooleanTuple2 tuple = BooleanTuple.of(true, false);
            List<Boolean> result = new ArrayList<>();
            tuple.accept((a, b) -> {
                result.add(a);
                result.add(b);
            });
            assertEquals(2, result.size());
            assertEquals(Boolean.valueOf(true), result.get(0));
            assertEquals(Boolean.valueOf(false), result.get(1));
        }

        @Test
        void accept_triple_combinesComponentsInConsumer() {
            BooleanTuple3 tuple = BooleanTuple.of(true, false, true);
            List<String> results = new ArrayList<>();
            tuple.accept((a, b, c) -> results.add(a + "," + b + "," + c));
            assertEquals(1, results.size());
            assertEquals("true,false,true", results.get(0));
        }

        @Test
        void accept_triple_passesComponentsInOrder() throws Exception {
            BooleanTuple3 tuple = BooleanTuple.of(true, false, true);
            List<Boolean> results = new ArrayList<>();
            tuple.accept((a, b, c) -> {
                results.add(a);
                results.add(b);
                results.add(c);
            });
            assertEquals(3, results.size());
            assertEquals(true, results.get(0));
            assertEquals(false, results.get(1));
            assertEquals(true, results.get(2));
        }

        @Test
        void accept_triple_passesComponentsInOrder_boxedComponents() {
            BooleanTuple3 tuple = BooleanTuple.of(true, false, true);
            List<Boolean> result = new ArrayList<>();
            tuple.accept((a, b, c) -> {
                result.add(a);
                result.add(b);
                result.add(c);
            });
            assertEquals(3, result.size());
            assertEquals(Boolean.valueOf(true), result.get(0));
            assertEquals(Boolean.valueOf(false), result.get(1));
            assertEquals(Boolean.valueOf(true), result.get(2));
        }
    }

    @Nested
    class MapTests {

        @Test
        void map_pair_returnsConstantFromMapper() {
            {
                BooleanTuple.BooleanTuple2 tuple = BooleanTuple.of(true, false);
                String result = tuple.map((a, b) -> "test");
                assertEquals("test", result);
            }
        }

        @Test
        void map_triple_returnsConstantFromMapper() {
            {
                BooleanTuple.BooleanTuple3 tuple = BooleanTuple.of(true, false, true);
                String result = tuple.map((a, b, c) -> "test");
                assertEquals("test", result);
            }
        }

        @Test
        void callbackNullGuards_andNullMapResult() {
            BooleanTuple.BooleanTuple2 tuple2 = BooleanTuple.of(true, false);

            assertThrows(IllegalArgumentException.class, () -> tuple2.forEach(null));
            assertThrows(IllegalArgumentException.class, () -> tuple2.accept((Throwables.BooleanBiConsumer<RuntimeException>) null));
            assertThrows(IllegalArgumentException.class, () -> tuple2.map((Throwables.BooleanBiFunction<String, RuntimeException>) null));
            assertThrows(IllegalArgumentException.class, () -> tuple2.filter((Throwables.BooleanBiPredicate<RuntimeException>) null));

            Object mapped = tuple2.map((a, b) -> null);
            assertEquals(null, mapped);
        }

        @Test
        void map_triple_computesDisjunction() {
            // boolean result = triple.map((a, b, c) -> a || b || c);
            BooleanTuple.BooleanTuple3 triple = BooleanTuple.of(true, false, true);
            boolean result = triple.map((a, b, c) -> a || b || c);
            assertTrue(result);
        }

        @Test
        void map_triple_formatsComponents() {
            BooleanTuple3 tuple = BooleanTuple.of(true, false, true);
            String result = tuple.map(t -> "" + t._1 + t._2 + t._3);
            assertEquals("truefalsetrue", result);
        }

        @Test
        void map_pair_computesConjunction() {
            BooleanTuple2 tuple = BooleanTuple.of(true, false);
            Boolean result = tuple.map((a, b) -> a && b);
            assertFalse(result);
        }

        @Test
        void tuple2_map_or() throws Exception {
            BooleanTuple2 tuple = BooleanTuple.of(true, false);
            boolean result = tuple.map((a, b) -> a || b);
            assertEquals(true, result);
        }

        @Test
        void tuple2_map_toString() {
            BooleanTuple2 tuple = BooleanTuple.of(true, false);
            String result = tuple.map((a, b) -> a + "," + b);
            assertEquals("true,false", result);
        }

        @Test
        void map_triple_computesDisjunction_startsWithTrue() {
            BooleanTuple3 tuple = BooleanTuple.of(true, false, true);
            Boolean result = tuple.map((a, b, c) -> a || b || c);
            assertTrue(result);
        }

        @Test
        void map_triple_computesConjunction() throws Exception {
            BooleanTuple3 tuple = BooleanTuple.of(true, false, true);
            boolean result = tuple.map((a, b, c) -> a && b && c);
            assertEquals(false, result);
        }

        @Test
        void tuple3_map_toString() {
            BooleanTuple3 tuple = BooleanTuple.of(true, false, true);
            String result = tuple.map((a, b, c) -> a + "," + b + "," + c);
            assertEquals("true,false,true", result);
        }

        @Test
        void map_triple_computesDisjunction_anyTruePredicate() {
            BooleanTuple3 tuple = BooleanTuple.of(true, false, true);
            boolean result = tuple.map((a, b, c) -> a || b || c);
            assertEquals(true, result);
        }
    }

    @Nested
    class FilterTests {

        @Test
        void filter_pair_keepsOnlyMatchingValues() {
            {
                BooleanTuple.BooleanTuple2 tuple = BooleanTuple.of(true, false);
                assertTrue(tuple.filter((a, b) -> true).isPresent());
                assertFalse(tuple.filter((a, b) -> false).isPresent());
            }
        }

        @Test
        void filter_triple_keepsOnlyMatchingValues() {
            {
                BooleanTuple.BooleanTuple3 tuple = BooleanTuple.of(true, false, true);
                assertTrue(tuple.filter((a, b, c) -> true).isPresent());
                assertFalse(tuple.filter((a, b, c) -> false).isPresent());
            }
        }

        @Test
        void filter_pair_matchReturnsPresentValue() {
            // u.Optional<BooleanTuple.BooleanTuple2> filtered = pair.filter((a, b) -> a != b);
            BooleanTuple.BooleanTuple2 pair = BooleanTuple.of(true, false);
            Optional<BooleanTuple.BooleanTuple2> filtered = pair.filter((a, b) -> a != b);
            assertTrue(filtered.isPresent());
        }

        @Test
        void filter_triple_matchReturnsPresentValue() {
            BooleanTuple3 tuple = BooleanTuple.of(true, false, true);
            var result = tuple.filter(t -> t._1);
            assertTrue(result.isPresent());
            assertEquals(tuple, result.get());
        }

        @Test
        void filter_triple_nonMatchReturnsEmpty() {
            BooleanTuple3 tuple = BooleanTuple.of(true, false, true);
            var result = tuple.filter(t -> !t._1);
            assertFalse(result.isPresent());
        }

        @Test
        void tuple2_filter_fail() throws Exception {
            BooleanTuple2 tuple = BooleanTuple.of(false, false);
            Optional<BooleanTuple2> result = tuple.filter((a, b) -> a || b);
            assertFalse(result.isPresent());
        }

        @Test
        void filter_pair_matchReturnsPresentValue_differentComponents() {
            BooleanTuple2 tuple = BooleanTuple.of(true, false);
            Optional<BooleanTuple2> result = tuple.filter((a, b) -> a != b);
            assertTrue(result.isPresent());
            assertEquals(tuple, result.get());
        }

        @Test
        void filter_pair_nonMatchReturnsEmpty_startsWithFalse() {
            BooleanTuple2 tuple = BooleanTuple.of(false, false);
            Optional<BooleanTuple2> result = tuple.filter((a, b) -> a && b);
            assertFalse(result.isPresent());
        }

        @Test
        void filter_pair_nonMatchReturnsEmpty() {
            BooleanTuple2 tuple = BooleanTuple.of(true, false);
            Optional<BooleanTuple2> result = tuple.filter((a, b) -> a == b);
            assertFalse(result.isPresent());
        }

        @Test
        void tuple2_filter_pass() throws Exception {
            BooleanTuple2 tuple = BooleanTuple.of(true, false);
            Optional<BooleanTuple2> result = tuple.filter((a, b) -> a || b);
            assertTrue(result.isPresent());
            assertEquals(tuple, result.get());
        }

        @Test
        void filter_pair_nonMatchReturnsEmpty_allTruePredicate() {
            BooleanTuple2 tuple = BooleanTuple.of(true, false);
            var result = tuple.filter((a, b) -> a && b);
            assertFalse(result.isPresent());
        }

        @Test
        void filter_pair_matchReturnsPresentValue_anyTruePredicate() {
            BooleanTuple2 tuple = BooleanTuple.of(true, false);
            var result = tuple.filter((a, b) -> a || b);
            assertTrue(result.isPresent());
            assertEquals(tuple, result.get());
        }

        @Test
        void tuple3_filter_fail() throws Exception {
            BooleanTuple3 tuple = BooleanTuple.of(false, false, false);
            Optional<BooleanTuple3> result = tuple.filter((a, b, c) -> a || b || c);
            assertFalse(result.isPresent());
        }

        @Test
        void filter_triple_matchReturnsPresentValue_equalEndpoints() {
            BooleanTuple3 tuple = BooleanTuple.of(true, false, true);
            Optional<BooleanTuple3> result = tuple.filter((a, b, c) -> a == c);
            assertTrue(result.isPresent());
        }

        @Test
        void filter_triple_matchReturnsPresentValue_bothEndpointsTrue() {
            BooleanTuple3 tuple = BooleanTuple.of(true, false, true);
            Optional<BooleanTuple3> result = tuple.filter((a, b, c) -> a && c);
            assertTrue(result.isPresent());
        }

        @Test
        void filter_triple_nonMatchReturnsEmpty_equalPair() {
            BooleanTuple3 tuple = BooleanTuple.of(true, false, true);
            Optional<BooleanTuple3> result = tuple.filter((a, b, c) -> a == b);
            assertFalse(result.isPresent());
        }

        @Test
        void tuple3_filter_pass() throws Exception {
            BooleanTuple3 tuple = BooleanTuple.of(true, false, true);
            Optional<BooleanTuple3> result = tuple.filter((a, b, c) -> a || c);
            assertTrue(result.isPresent());
            assertEquals(tuple, result.get());
        }

        @Test
        void filter_triple_nonMatchReturnsEmpty_allTruePredicate() {
            BooleanTuple3 tuple = BooleanTuple.of(true, false, true);
            var result = tuple.filter((a, b, c) -> a && b && c);
            assertFalse(result.isPresent());
        }

        @Test
        void filter_triple_matchReturnsPresentValue_anyTruePredicate() {
            BooleanTuple3 tuple = BooleanTuple.of(true, false, true);
            var result = tuple.filter((a, b, c) -> a || b || c);
            assertTrue(result.isPresent());
            assertEquals(tuple, result.get());
        }
    }

    @Nested
    class ToOptionalTests {

        @Test
        void toOptional_wrapsValue() {
            BooleanTuple3 tuple = BooleanTuple.of(true, false, true);
            var result = tuple.toOptional();
            assertTrue(result.isPresent());
            assertEquals(tuple, result.get());
        }
    }

    @Nested
    class HashCodeTests {

        @ParameterizedTest(name = "same values at arity {0}")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void hashCode_equalInputs_produceEqualHashes(int arity) {
            boolean[] values = sampleValues(arity);
            BooleanTuple<?> first = createWithOf(values);
            BooleanTuple<?> second = createWithOf(values);

            assertEquals(first.hashCode(), second.hashCode());
        }

        @Test
        void hashCode_consistency() {
            BooleanTuple3 tuple = BooleanTuple.of(true, false, true);
            int hash1 = tuple.hashCode();
            int hash2 = tuple.hashCode();
            assertEquals(hash1, hash2);
        }

        @Test
        void hashCode_matchesValueContract() {
            BooleanTuple.BooleanTuple3 tuple1 = BooleanTuple.of(true, false, true);
            BooleanTuple.BooleanTuple3 tuple2 = BooleanTuple.of(true, false, true);
            BooleanTuple.BooleanTuple3 tuple3 = BooleanTuple.of(false, true, false);

            assertEquals(tuple1.hashCode(), tuple2.hashCode());
            assertNotEquals(tuple1.hashCode(), tuple3.hashCode());
        }

        @Test
        void hashCodeSeedConsistency() {
            // All arities start at seed 1, matching BooleanTuple0 (1) and java.util.Arrays.hashCode(boolean[]).
            assertEquals(java.util.Arrays.hashCode(new boolean[] { true }), BooleanTuple.of(true).hashCode());
            assertEquals(java.util.Arrays.hashCode(new boolean[] { false }), BooleanTuple.of(false).hashCode());
            assertEquals(java.util.Arrays.hashCode(new boolean[] { true, false }), BooleanTuple.of(true, false).hashCode());
            assertEquals(java.util.Arrays.hashCode(new boolean[] { false, true }), BooleanTuple.of(false, true).hashCode());
            assertEquals(java.util.Arrays.hashCode(new boolean[] { true, false, true }), BooleanTuple.of(true, false, true).hashCode());
            assertEquals(java.util.Arrays.hashCode(new boolean[] { true, false, true, false }), BooleanTuple.of(true, false, true, false).hashCode());
            assertEquals(java.util.Arrays.hashCode(new boolean[] { true, false, true, false, true }),
                    BooleanTuple.of(true, false, true, false, true).hashCode());
        }

        @Test
        void hashCode_concreteEmptyTuple_equalValuesHaveEqualHashes() {
            var tuple1 = assertInstanceOf(BooleanTuple0.class, BooleanTuple.from(new boolean[0]));
            var tuple2 = assertInstanceOf(BooleanTuple0.class, BooleanTuple.from(new boolean[0]));
            assertEquals(tuple1.hashCode(), tuple2.hashCode());
        }

        @Test
        void hashCode_singleton_equalValuesHaveEqualHashes() {
            BooleanTuple1 tuple1 = BooleanTuple.of(true);
            BooleanTuple1 tuple2 = BooleanTuple.of(true);
            BooleanTuple1 tuple3 = BooleanTuple.of(false);

            assertEquals(tuple1.hashCode(), tuple2.hashCode());
            assertEquals(31 + 1231, tuple1.hashCode());
            assertEquals(31 + 1237, tuple3.hashCode());
        }

        @Test
        void hashCode_singleton_matchesExpectedHash() {
            BooleanTuple1 tuple = BooleanTuple.of(false);
            assertEquals(31 + 1237, tuple.hashCode());
        }

        @Test
        void hashCode_singleton_equalValuesHaveEqualHashes_startsWithTrue() {
            BooleanTuple1 tuple1 = BooleanTuple.of(true);
            BooleanTuple1 tuple2 = BooleanTuple.of(true);
            assertEquals(tuple1.hashCode(), tuple2.hashCode());
            assertEquals(31 + 1231, tuple1.hashCode());
        }

        @Test
        void hashCode_pair_distinguishesDifferentInputs() {
            BooleanTuple2 tuple1 = BooleanTuple.of(true, false);
            BooleanTuple2 tuple2 = BooleanTuple.of(true, false);
            BooleanTuple2 tuple3 = BooleanTuple.of(false, true);

            assertEquals(tuple1.hashCode(), tuple2.hashCode());
            assertNotEquals(tuple1.hashCode(), tuple3.hashCode());
        }

        @Test
        void hashCode_pair_distinguishesDifferentInputs_startsWithTrue() {
            BooleanTuple2 tuple1 = BooleanTuple.of(true, false);
            BooleanTuple2 tuple2 = BooleanTuple.of(false, true);
            assertNotEquals(tuple1.hashCode(), tuple2.hashCode());
        }

        @Test
        void hashCode_foldsEveryBooleanInTupleOrder() {
            for (int arity = 0; arity <= 9; arity++) {
                boolean[] values = new boolean[arity];
                for (int mask = 0; mask < 1 << arity; mask++) {
                    for (int i = 0; i < arity; i++) {
                        values[i] = (mask & (1 << i)) != 0;
                    }
                    assertEquals(java.util.Arrays.hashCode(values), BooleanTuple.from(values).hashCode());
                }
            }
        }
    }

    @Nested
    class EqualsTests {

        @ParameterizedTest(name = "arity {0}: equality value contract")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void equals_allArities_obeysValueContract(int arity) {
            boolean[] values = new boolean[arity];
            BooleanTuple<?> tuple = BooleanTuple.from(values);
            // Separately constructed all-false instances verify equality independently of the cached instances for arities 0..4.
            BooleanTuple<?> equal = newAllFalseDistinctInstance(arity, values);
            assertNotSame(tuple, equal);
            assertTrue(tuple.equals(tuple));
            assertTrue(tuple.equals(equal));
            assertTrue(equal.equals(tuple));
            BooleanTuple<?> third = newAllFalseDistinctInstance(arity, values);
            assertNotSame(equal, third);
            assertTrue(equal.equals(third));
            assertTrue(tuple.equals(third), "equality must be transitive");
            assertEquals(tuple.hashCode(), equal.hashCode());
            assertFalse(tuple.equals(null));
            assertFalse(tuple.equals(new Object()));

            for (int i = 0; i < arity; i++) {
                boolean[] changed = values.clone();
                changed[i] = !changed[i];
                BooleanTuple<?> different = BooleanTuple.from(changed);
                assertFalse(tuple.equals(different), "component " + i);
                assertFalse(different.equals(tuple), "component " + i);
            }

            for (int otherArity = 0; otherArity <= 9; otherArity++) {
                if (otherArity != arity) {
                    BooleanTuple<?> differentArity = BooleanTuple.from(java.util.Arrays.copyOf(values, otherArity));
                    assertFalse(tuple.equals(differentArity), "different arity " + otherArity);
                    assertFalse(differentArity.equals(tuple), "reverse comparison with arity " + otherArity);
                }
            }
        }

        private BooleanTuple<?> newAllFalseDistinctInstance(final int arity, final boolean[] values) {
            return switch (arity) {
                case 0 -> new BooleanTuple.BooleanTuple0();
                case 1 -> new BooleanTuple.BooleanTuple1();
                case 2 -> new BooleanTuple.BooleanTuple2();
                case 3 -> new BooleanTuple.BooleanTuple3();
                case 4 -> new BooleanTuple.BooleanTuple4();
                default -> BooleanTuple.from(values.clone());
            };
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("equalityCases")
        void equals_inputCases_comparesValuesAndTypes(String scenario, BooleanTuple<?> tuple, Object other, boolean expected) {
            assertTrue(tuple.equals(tuple), scenario + ": reflexivity");
            assertEquals(expected, tuple.equals(other), scenario + ": forward comparison");
            if (other != null) {
                assertEquals(expected, other.equals(tuple), scenario + ": reverse comparison");
            }
            if (expected) {
                assertEquals(tuple.hashCode(), other.hashCode(), scenario + ": equal values must have equal hashes");
            }
        }

        @Test
        void equals_alternatingValues_rejectsDifferentComponentsAndTypes() {
            BooleanTuple.BooleanTuple4 alternating = BooleanTuple.of(true, false, true, false);
            BooleanTuple.BooleanTuple4 same = BooleanTuple.of(true, false, true, false);
            BooleanTuple.BooleanTuple4 differentLast = BooleanTuple.of(true, false, true, true);
            BooleanTuple.BooleanTuple4 allTrue = BooleanTuple.of(true, true, true, true);
            BooleanTuple.BooleanTuple4 allFalse = BooleanTuple.of(false, false, false, false);

            assertTrue(alternating.equals(alternating));
            assertEquals(alternating, same);
            assertNotEquals(alternating, differentLast);
            assertNotEquals(alternating, "tuple");
            assertNotEquals(allTrue.hashCode(), allFalse.hashCode());
        }

        @Test
        void equals_highArityMatchingValues_haveEqualHashes() {
            // Test BooleanTuple4
            BooleanTuple.BooleanTuple4 tuple4a = BooleanTuple.of(true, false, true, false);
            BooleanTuple.BooleanTuple4 tuple4b = BooleanTuple.of(true, false, true, false);
            BooleanTuple.BooleanTuple4 tuple4c = BooleanTuple.of(true, false, true, true);

            assertEquals(tuple4a, tuple4b);
            assertNotEquals(tuple4a, tuple4c);
            assertEquals(tuple4a.hashCode(), tuple4b.hashCode());

            // Test BooleanTuple5
            BooleanTuple.BooleanTuple5 tuple5a = BooleanTuple.of(true, false, true, false, true);
            BooleanTuple.BooleanTuple5 tuple5b = BooleanTuple.of(true, false, true, false, true);
            BooleanTuple.BooleanTuple5 tuple5c = BooleanTuple.of(true, false, true, false, false);

            assertEquals(tuple5a, tuple5b);
            assertNotEquals(tuple5a, tuple5c);
            assertEquals(tuple5a.hashCode(), tuple5b.hashCode());
        }

        private static java.util.stream.Stream<Arguments> equalityCases() {
            return java.util.stream.Stream.of(
                    Arguments.of("from(new boolean[0]) versus from(new boolean[0])", BooleanTuple.from(new boolean[0]), BooleanTuple.from(new boolean[0]),
                            true),
                    Arguments.of("of(false) versus of(false)", BooleanTuple.of(false), BooleanTuple.of(false), true),
                    Arguments.of("of(true) versus \"not a tuple\"", BooleanTuple.of(true), "not a tuple", false),
                    Arguments.of("of(true) versus \"true\"", BooleanTuple.of(true), "true", false),
                    Arguments.of("of(true) versus 1", BooleanTuple.of(true), 1, false),
                    Arguments.of("of(true) versus of(false)", BooleanTuple.of(true), BooleanTuple.of(false), false),
                    Arguments.of("of(true) versus of(true, false)", BooleanTuple.of(true), BooleanTuple.of(true, false), false),
                    Arguments.of("of(true) versus of(true)", BooleanTuple.of(true), BooleanTuple.of(true), true),
                    Arguments.of("of(true) versus null", BooleanTuple.of(true), null, false),
                    Arguments.of("of(true, false) versus \"not a tuple\"", BooleanTuple.of(true, false), "not a tuple", false),
                    Arguments.of("of(true, false) versus of(false, true)", BooleanTuple.of(true, false), BooleanTuple.of(false, true), false),
                    Arguments.of("of(true, false) versus of(true, false, true)", BooleanTuple.of(true, false), BooleanTuple.of(true, false, true), false),
                    Arguments.of("of(true, false) versus of(true, false)", BooleanTuple.of(true, false), BooleanTuple.of(true, false), true),
                    Arguments.of("of(true, false) versus of(true, true)", BooleanTuple.of(true, false), BooleanTuple.of(true, true), false),
                    Arguments.of("of(true, false) versus null", BooleanTuple.of(true, false), null, false),
                    Arguments.of("of(true, false, true) versus \"not a tuple\"", BooleanTuple.of(true, false, true), "not a tuple", false),
                    Arguments.of("of(true, false, true) versus of(false, false, true)", BooleanTuple.of(true, false, true), BooleanTuple.of(false, false, true),
                            false),
                    Arguments.of("of(true, false, true) versus of(false, true, false)", BooleanTuple.of(true, false, true), BooleanTuple.of(false, true, false),
                            false),
                    Arguments.of("of(true, false, true) versus of(true, false, false)", BooleanTuple.of(true, false, true), BooleanTuple.of(true, false, false),
                            false),
                    Arguments.of("of(true, false, true) versus of(true, false, true)", BooleanTuple.of(true, false, true), BooleanTuple.of(true, false, true),
                            true),
                    Arguments.of("of(true, false, true) versus null", BooleanTuple.of(true, false, true), null, false),
                    Arguments.of("of(true, false, true, false) versus \"not a tuple\"", BooleanTuple.of(true, false, true, false), "not a tuple", false),
                    Arguments.of("of(true, false, true, false) versus \"tuple4\"", BooleanTuple.of(true, false, true, false), "tuple4", false),
                    Arguments.of("of(true, false, true, false) versus of(true, false, true, false)", BooleanTuple.of(true, false, true, false),
                            BooleanTuple.of(true, false, true, false), true),
                    Arguments.of("of(true, false, true, false) versus of(true, false, true, true)", BooleanTuple.of(true, false, true, false),
                            BooleanTuple.of(true, false, true, true), false),
                    Arguments.of("of(true, false, true, false, true) versus \"not a tuple\"", BooleanTuple.of(true, false, true, false, true), "not a tuple",
                            false),
                    Arguments.of("of(true, false, true, false, true) versus \"tuple5\"", BooleanTuple.of(true, false, true, false, true), "tuple5", false),
                    Arguments.of("of(true, false, true, false, true) versus of(true, false, true, false, false)",
                            BooleanTuple.of(true, false, true, false, true), BooleanTuple.of(true, false, true, false, false), false),
                    Arguments.of("of(true, false, true, false, true) versus of(true, false, true, false, true)",
                            BooleanTuple.of(true, false, true, false, true), BooleanTuple.of(true, false, true, false, true), true),
                    Arguments.of("of(true, false, true, false, true, false) versus \"not a tuple\"", BooleanTuple.of(true, false, true, false, true, false),
                            "not a tuple", false),
                    Arguments.of("of(true, false, true, false, true, false) versus \"tuple6\"", BooleanTuple.of(true, false, true, false, true, false),
                            "tuple6", false),
                    Arguments.of("of(true, false, true, false, true, false) versus of(true, false, true, false, true, false)",
                            BooleanTuple.of(true, false, true, false, true, false), BooleanTuple.of(true, false, true, false, true, false), true),
                    Arguments.of("of(true, false, true, false, true, false) versus of(true, false, true, false, true, true)",
                            BooleanTuple.of(true, false, true, false, true, false), BooleanTuple.of(true, false, true, false, true, true), false),
                    Arguments.of("of(true, false, true, false, true, false, true) versus \"not a tuple\"",
                            BooleanTuple.of(true, false, true, false, true, false, true), "not a tuple", false),
                    Arguments.of("of(true, false, true, false, true, false, true) versus \"tuple7\"",
                            BooleanTuple.of(true, false, true, false, true, false, true), "tuple7", false),
                    Arguments.of("of(true, false, true, false, true, false, true) versus of(true, false, true, false, true, false, false)",
                            BooleanTuple.of(true, false, true, false, true, false, true), BooleanTuple.of(true, false, true, false, true, false, false), false),
                    Arguments.of("of(true, false, true, false, true, false, true) versus of(true, false, true, false, true, false, true)",
                            BooleanTuple.of(true, false, true, false, true, false, true), BooleanTuple.of(true, false, true, false, true, false, true), true),
                    Arguments.of("of(true, false, true, false, true, false, true, false) versus \"not a tuple\"",
                            BooleanTuple.of(true, false, true, false, true, false, true, false), "not a tuple", false),
                    Arguments.of("of(true, false, true, false, true, false, true, false) versus \"tuple8\"",
                            BooleanTuple.of(true, false, true, false, true, false, true, false), "tuple8", false),
                    Arguments.of("of(true, false, true, false, true, false, true, false) versus of(true, false, true, false, true, false, true, false)",
                            BooleanTuple.of(true, false, true, false, true, false, true, false),
                            BooleanTuple.of(true, false, true, false, true, false, true, false), true),
                    Arguments.of("of(true, false, true, false, true, false, true, false) versus of(true, false, true, false, true, false, true, true)",
                            BooleanTuple.of(true, false, true, false, true, false, true, false),
                            BooleanTuple.of(true, false, true, false, true, false, true, true), false),
                    Arguments.of("of(true, false, true, false, true, false, true, false, true) versus \"not a tuple\"",
                            BooleanTuple.of(true, false, true, false, true, false, true, false, true), "not a tuple", false),
                    Arguments.of("of(true, false, true, false, true, false, true, false, true) versus \"tuple9\"",
                            BooleanTuple.of(true, false, true, false, true, false, true, false, true), "tuple9", false),
                    Arguments.of(
                            "of(true, false, true, false, true, false, true, false, true) versus of(true, false, true, false, true, false, true, false, false)",
                            BooleanTuple.of(true, false, true, false, true, false, true, false, true),
                            BooleanTuple.of(true, false, true, false, true, false, true, false, false), false),
                    Arguments.of(
                            "of(true, false, true, false, true, false, true, false, true) versus of(true, false, true, false, true, false, true, false, true)",
                            BooleanTuple.of(true, false, true, false, true, false, true, false, true),
                            BooleanTuple.of(true, false, true, false, true, false, true, false, true), true));
        }

        @Test
        void equals_swappedComponents_areDistinct() {
            BooleanTuple2 tuple1 = BooleanTuple.of(true, false);
            BooleanTuple2 tuple2 = BooleanTuple.of(false, true);
            assertNotEquals(tuple1, tuple2);
            assertEquals(true, tuple1._1);
            assertEquals(false, tuple2._1);
        }

        @Test
        void equals_self_isReflexive() {
            // Test that all tuple types equal themselves
            BooleanTuple.BooleanTuple1 tuple1 = BooleanTuple.of(true);
            BooleanTuple.BooleanTuple2 tuple2 = BooleanTuple.of(true, false);
            BooleanTuple.BooleanTuple3 tuple3 = BooleanTuple.of(true, false, true);

            assertTrue(tuple1.equals(tuple1));
            assertTrue(tuple2.equals(tuple2));
            assertTrue(tuple3.equals(tuple3));
        }
    }

    @Nested
    class ToStringTests {

        @ParameterizedTest(name = "formats {0} as {1}")
        @MethodSource("formattedValues")
        void toString_formatsComponentsInOrder(boolean[] values, String expected) {
            assertEquals(expected, createWithOf(values).toString());
        }

        private static java.util.stream.Stream<Arguments> formattedValues() {
            return java.util.stream.Stream.of(Arguments.of(new boolean[] { true }, "(true)"), Arguments.of(new boolean[] { false }, "(false)"),
                    Arguments.of(new boolean[] { true, false }, "(true, false)"), Arguments.of(new boolean[] { true, false, true }, "(true, false, true)"),
                    Arguments.of(new boolean[] { true, false, true, false }, "(true, false, true, false)"),
                    Arguments.of(new boolean[] { true, false, true, false, true }, "(true, false, true, false, true)"),
                    Arguments.of(new boolean[] { true, false, true, false, true, false }, "(true, false, true, false, true, false)"),
                    Arguments.of(new boolean[] { true, false, true, false, true, false, true }, "(true, false, true, false, true, false, true)"),
                    Arguments.of(new boolean[] { true, false, true, false, true, false, true, false }, "(true, false, true, false, true, false, true, false)"),
                    Arguments.of(new boolean[] { true, false, true, false, true, false, true, false, true },
                            "(true, false, true, false, true, false, true, false, true)"));
        }

        @Test
        void toString_formatsValue() {
            BooleanTuple.BooleanTuple2 tuple = BooleanTuple.of(true, false);
            String result = tuple.toString();
            assertTrue(result.contains("true"));
            assertTrue(result.contains("false"));
        }

        @Test
        void toString_concreteEmptyTuple_formatsParenthesizedComponents() {
            var tuple = assertInstanceOf(BooleanTuple0.class, BooleanTuple.from(new boolean[0]));
            assertEquals("()", tuple.toString());
        }

        @Test
        void toString_singleton_includesComponentText() {
            BooleanTuple1 tuple = BooleanTuple.of(true);
            String str = tuple.toString();
            assertTrue(str.contains("true"));
        }

        @Test
        void toString_triple_includesComponentText() {
            BooleanTuple3 tuple = BooleanTuple.of(true, false, true);
            String str = tuple.toString();
            assertTrue(str.contains("true"));
            assertTrue(str.contains("false"));
            assertTrue(str.contains("true"));
        }

        @Test
        void toString_highArities_preservesEveryValueAndDelimiter() {
            BooleanTuple.BooleanTuple4 tuple4 = BooleanTuple.of(true, false, true, false);
            String str4 = tuple4.toString();
            assertEquals("(true, false, true, false)", str4);

            BooleanTuple.BooleanTuple6 tuple6 = BooleanTuple.of(true, false, true, false, true, false);
            String str6 = tuple6.toString();
            assertEquals("(true, false, true, false, true, false)", str6);
        }

        @Test
        void toString_formatsEveryBooleanCombinationThroughArityThree() {
            assertEquals("()", BooleanTuple.from(new boolean[0]).toString());

            boolean[] vals = { false, true };
            for (boolean a : vals) {
                assertEquals("(" + a + ")", BooleanTuple.of(a).toString());
                for (boolean b : vals) {
                    assertEquals("(" + a + ", " + b + ")", BooleanTuple.of(a, b).toString());
                    for (boolean c : vals) {
                        assertEquals("(" + a + ", " + b + ", " + c + ")", BooleanTuple.of(a, b, c).toString());
                    }
                }
            }
        }
    }

    @Nested
    class ContractTests {

        @ParameterizedTest(name = "arity {0}: default exports are detached")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void defaultConstructors_exportDefaultValuesInIndependentArrays(int arity) {
            BooleanTuple<?> tuple = switch (arity) {
                case 1 -> new BooleanTuple.BooleanTuple1();
                case 2 -> new BooleanTuple.BooleanTuple2();
                case 3 -> new BooleanTuple.BooleanTuple3();
                case 4 -> new BooleanTuple.BooleanTuple4();
                case 5 -> new BooleanTuple.BooleanTuple5();
                case 6 -> new BooleanTuple.BooleanTuple6();
                case 7 -> new BooleanTuple.BooleanTuple7();
                case 8 -> new BooleanTuple.BooleanTuple8();
                case 9 -> new BooleanTuple.BooleanTuple9();
                default -> throw new IllegalArgumentException("Unsupported tuple arity: " + arity);
            };
            boolean[] expected = new boolean[arity];
            boolean[] first = tuple.toArray();
            boolean[] second = tuple.toArray();

            assertEquals(arity, tuple.arity());
            assertArrayEquals(expected, first);
            assertArrayEquals(expected, second);
            assertNotSame(first, second);
            first[0] = true;
            assertArrayEquals(expected, second, "each export must have independent storage");
            assertArrayEquals(expected, tuple.toArray(), "mutating an export must not affect the tuple");
        }

        @Test
        void emptyTuple_operations_obeyEmptyValueContract() {
            BooleanTuple<?> empty = BooleanTuple.from((boolean[]) null);
            assertEquals(BooleanTuple.from(new boolean[0]), empty);
            assertFalse(empty.equals("boolean"));
            assertEquals("()", empty.toString());
            assertEquals(1, empty.hashCode());
        }

        @Test
        void allFalse_membershipAgreesWithStream() {
            BooleanTuple3 tuple = BooleanTuple.of(false, false, false);
            assertFalse(tuple.contains(true));
            assertTrue(tuple.contains(false));
            assertFalse(tuple.stream().anyMatch(b -> b));
        }

        @Test
        void allTrue_membershipAgreesWithStream() {
            BooleanTuple3 tuple = BooleanTuple.of(true, true, true);
            assertTrue(tuple.contains(true));
            assertFalse(tuple.contains(false));
            assertTrue(tuple.stream().allMatch(b -> b));
        }

        @Test
        void tuple4_alternatingValues_preserveMembershipAndReverseOrder() {
            BooleanTuple4 tuple = BooleanTuple.of(true, false, true, false);
            assertEquals(4, tuple.arity());
            assertTrue(tuple.contains(true));
            assertTrue(tuple.contains(false));
            BooleanTuple4 reversed = tuple.reversed();
            assertEquals(false, reversed._1);
            assertEquals(true, reversed._2);
            assertEquals(false, reversed._3);
            assertEquals(true, reversed._4);
        }

        @Test
        void tuple4_preservesValuesAcrossOperations() {
            BooleanTuple4 tuple = BooleanTuple.of(true, false, true, false);

            // Test reverse
            BooleanTuple4 reversed = tuple.reversed();
            assertEquals(false, reversed._1);
            assertEquals(true, reversed._2);
            assertEquals(false, reversed._3);
            assertEquals(true, reversed._4);

            // Test contains
            assertTrue(tuple.contains(true));
            assertTrue(tuple.contains(false));

            // Test toArray
            assertArrayEquals(new boolean[] { true, false, true, false }, tuple.toArray());

            // Test hashCode and equals
            BooleanTuple4 tuple2 = BooleanTuple.of(true, false, true, false);
            BooleanTuple4 tuple3 = BooleanTuple.of(true, false, true, true);
            assertEquals(tuple.hashCode(), tuple2.hashCode());
            assertEquals(tuple, tuple2);
            assertNotEquals(tuple, tuple3);

            // Test toString
            String str = tuple.toString();
            assertTrue(str.contains("true"));
            assertTrue(str.contains("false"));
        }

        @Test
        void tuple5_alternatingValues_preserveMembershipAndReverseOrder() {
            BooleanTuple5 tuple = BooleanTuple.of(true, false, true, false, true);
            assertEquals(5, tuple.arity());
            assertTrue(tuple.contains(true));
            BooleanTuple5 reversed = tuple.reversed();
            assertEquals(true, reversed._1);
            assertEquals(false, reversed._2);
        }

        @Test
        void tuple5_preservesValuesAcrossOperations() {
            BooleanTuple5 tuple = BooleanTuple.of(true, false, true, false, true);

            // Test reverse
            BooleanTuple5 reversed = tuple.reversed();
            assertEquals(true, reversed._1);
            assertEquals(false, reversed._2);
            assertEquals(true, reversed._3);
            assertEquals(false, reversed._4);
            assertEquals(true, reversed._5);

            // Test contains
            assertTrue(tuple.contains(true));
            assertTrue(tuple.contains(false));

            // Test toArray
            assertArrayEquals(new boolean[] { true, false, true, false, true }, tuple.toArray());

            // Test equals
            BooleanTuple5 tuple2 = BooleanTuple.of(true, false, true, false, true);
            BooleanTuple5 tuple3 = BooleanTuple.of(true, false, true, false, false);
            assertEquals(tuple, tuple2);
            assertNotEquals(tuple, tuple3);

            // Test toString
            String str = tuple.toString();
            assertTrue(str.contains("true"));
            assertTrue(str.contains("false"));
        }

        @Test
        void tuple6_alternatingValues_preserveMembershipAndReverseOrder() {
            BooleanTuple6 tuple = BooleanTuple.of(true, false, true, false, true, false);
            assertEquals(6, tuple.arity());
            assertTrue(tuple.contains(false));
            BooleanTuple6 reversed = tuple.reversed();
            assertEquals(false, reversed._1);
        }

        @Test
        void tuple6_preservesValuesAcrossOperations() {
            BooleanTuple6 tuple = BooleanTuple.of(true, false, true, false, true, false);

            // Test reverse
            BooleanTuple6 reversed = tuple.reversed();
            assertEquals(false, reversed._1);
            assertEquals(true, reversed._2);
            assertEquals(false, reversed._3);
            assertEquals(true, reversed._4);
            assertEquals(false, reversed._5);
            assertEquals(true, reversed._6);

            // Test contains
            assertTrue(tuple.contains(true));
            assertTrue(tuple.contains(false));

            // Test toArray
            assertArrayEquals(new boolean[] { true, false, true, false, true, false }, tuple.toArray());

            // Test hashCode and equals
            BooleanTuple6 tuple2 = BooleanTuple.of(true, false, true, false, true, false);
            BooleanTuple6 tuple3 = BooleanTuple.of(true, false, true, false, true, true);
            assertEquals(tuple.hashCode(), tuple2.hashCode());
            assertEquals(tuple, tuple2);
            assertNotEquals(tuple, tuple3);
        }

        @Test
        void tuple7_alternatingValues_preserveLengthAndReverseOrder() {
            BooleanTuple7 tuple = BooleanTuple.of(true, false, true, false, true, false, true);
            assertEquals(7, tuple.arity());
            assertEquals(7, tuple.toArray().length);
            BooleanTuple7 reversed = tuple.reversed();
            assertEquals(true, reversed._1);
        }

        @Test
        void tuple7_preservesValuesAcrossOperations() {
            BooleanTuple7 tuple = BooleanTuple.of(true, false, true, false, true, false, true);

            // Test reverse
            BooleanTuple7 reversed = tuple.reversed();
            assertEquals(true, reversed._1);
            assertEquals(false, reversed._2);
            assertEquals(true, reversed._3);
            assertEquals(false, reversed._4);
            assertEquals(true, reversed._5);
            assertEquals(false, reversed._6);
            assertEquals(true, reversed._7);

            // Test contains
            assertTrue(tuple.contains(true));
            assertTrue(tuple.contains(false));

            // Test toArray
            assertArrayEquals(new boolean[] { true, false, true, false, true, false, true }, tuple.toArray());

            // Test hashCode and equals
            BooleanTuple7 tuple2 = BooleanTuple.of(true, false, true, false, true, false, true);
            BooleanTuple7 tuple3 = BooleanTuple.of(true, false, true, false, true, false, false);
            assertEquals(tuple.hashCode(), tuple2.hashCode());
            assertEquals(tuple, tuple2);
            assertNotEquals(tuple, tuple3);
        }

        @Test
        void tuple8_alternatingValues_preserveLengthAndReverseOrder() {
            BooleanTuple8 tuple = BooleanTuple.of(true, false, true, false, true, false, true, false);
            assertEquals(8, tuple.arity());
            assertEquals(8, tuple.toArray().length);
            BooleanTuple8 reversed = tuple.reversed();
            assertEquals(false, reversed._1);
        }

        @Test
        void tuple8_preservesValuesAcrossOperations() {
            BooleanTuple8 tuple = BooleanTuple.of(true, false, true, false, true, false, true, false);

            // Test reverse
            BooleanTuple8 reversed = tuple.reversed();
            assertEquals(false, reversed._1);
            assertEquals(true, reversed._2);
            assertEquals(false, reversed._3);
            assertEquals(true, reversed._4);
            assertEquals(false, reversed._5);
            assertEquals(true, reversed._6);
            assertEquals(false, reversed._7);
            assertEquals(true, reversed._8);

            // Test contains
            assertTrue(tuple.contains(true));
            assertTrue(tuple.contains(false));

            // Test toArray
            assertArrayEquals(new boolean[] { true, false, true, false, true, false, true, false }, tuple.toArray());

            // Test hashCode and equals
            BooleanTuple8 tuple2 = BooleanTuple.of(true, false, true, false, true, false, true, false);
            BooleanTuple8 tuple3 = BooleanTuple.of(true, false, true, false, true, false, true, true);
            assertEquals(tuple.hashCode(), tuple2.hashCode());
            assertEquals(tuple, tuple2);
            assertNotEquals(tuple, tuple3);
        }

        @Test
        void tuple9_alternatingValues_preserveLengthAndReverseOrder() {
            BooleanTuple9 tuple = BooleanTuple.of(true, false, true, false, true, false, true, false, true);
            assertEquals(9, tuple.arity());
            assertEquals(9, tuple.toArray().length);
            BooleanTuple9 reversed = tuple.reversed();
            assertEquals(true, reversed._1);
            assertEquals(true, reversed._9);
        }

        @Test
        void tuple9_preservesValuesAcrossOperations() {
            BooleanTuple9 tuple = BooleanTuple.of(true, false, true, false, true, false, true, false, true);

            // Test reverse
            BooleanTuple9 reversed = tuple.reversed();
            assertEquals(true, reversed._1);
            assertEquals(false, reversed._2);
            assertEquals(true, reversed._3);
            assertEquals(false, reversed._4);
            assertEquals(true, reversed._5);
            assertEquals(false, reversed._6);
            assertEquals(true, reversed._7);
            assertEquals(false, reversed._8);
            assertEquals(true, reversed._9);

            // Test contains
            assertTrue(tuple.contains(true));
            assertTrue(tuple.contains(false));

            // Test toArray
            assertArrayEquals(new boolean[] { true, false, true, false, true, false, true, false, true }, tuple.toArray());

            // Test hashCode and equals
            BooleanTuple9 tuple2 = BooleanTuple.of(true, false, true, false, true, false, true, false, true);
            BooleanTuple9 tuple3 = BooleanTuple.of(true, false, true, false, true, false, true, false, false);
            assertEquals(tuple.hashCode(), tuple2.hashCode());
            assertEquals(tuple, tuple2);
            assertNotEquals(tuple, tuple3);
        }

        @Test
        void highArity_membershipAndDefaultHashes_preserveValues() {
            BooleanTuple.BooleanTuple4 tuple4 = BooleanTuple.of(false, false, false, true);
            assertTrue(tuple4.contains(true));
            assertEquals(BooleanTuple.of(false, false, false, false).hashCode(), new BooleanTuple.BooleanTuple4().hashCode());

            BooleanTuple.BooleanTuple5 tuple5 = BooleanTuple.of(false, false, false, false, true);
            assertTrue(tuple5.contains(true));
            assertEquals(BooleanTuple.of(false, false, false, false, false).hashCode(), new BooleanTuple.BooleanTuple5().hashCode());

            BooleanTuple.BooleanTuple6 tuple6 = BooleanTuple.of(false, false, false, false, false, true);
            assertTrue(tuple6.contains(true));
            assertEquals(BooleanTuple.of(false, false, false, false, false, false).hashCode(), new BooleanTuple.BooleanTuple6().hashCode());

            BooleanTuple.BooleanTuple7 tuple7 = BooleanTuple.of(false, false, false, false, false, false, true);
            assertTrue(tuple7.contains(true));
            assertEquals(BooleanTuple.of(false, false, false, false, false, false, false).hashCode(), new BooleanTuple.BooleanTuple7().hashCode());

            BooleanTuple.BooleanTuple8 tuple8 = BooleanTuple.of(false, false, false, false, false, false, false, true);
            assertTrue(tuple8.contains(true));
            assertEquals(BooleanTuple.of(false, false, false, false, false, false, false, false).hashCode(), new BooleanTuple.BooleanTuple8().hashCode());

            BooleanTuple.BooleanTuple9 tuple9 = BooleanTuple.of(false, false, false, false, false, false, false, false, true);
            assertTrue(tuple9.contains(true));
            assertEquals(BooleanTuple.of(false, false, false, false, false, false, false, false, false).hashCode(),
                    new BooleanTuple.BooleanTuple9().hashCode());
        }

        @Test
        void tuple0_fastPathOverrides_preserveContract() {
            var empty = assertInstanceOf(BooleanTuple0.class, BooleanTuple.from(new boolean[0]));

            boolean[] a1 = empty.toArray();
            boolean[] a2 = empty.toArray();
            assertEquals(0, a1.length);
            assertNotSame(a1, a2);

            BooleanList l1 = empty.toList();
            BooleanList l2 = empty.toList();
            assertTrue(l1.isEmpty());
            assertNotSame(l1, l2);
            l1.add(true);
            assertEquals(1, l1.size());
            assertTrue(empty.toList().isEmpty());

            assertThrows(IllegalArgumentException.class, () -> empty.forEach(null));
            int[] invoked = { 0 };
            empty.forEach(v -> invoked[0]++);
            assertEquals(0, invoked[0]);

            assertEquals(0, empty.stream().count());
            assertEquals(1, empty.hashCode());
            assertTrue(empty.equals(empty));
            assertTrue(empty.equals(new BooleanTuple0()));
            assertFalse(empty.equals(null));
            assertFalse(empty.equals("()"));
            assertFalse(empty.equals(BooleanTuple.of(false)));
        }

        @Test
        void smallAritiesReturnFlyweightSingletonsAndTuple4CachesToString() {
            for (final boolean a : new boolean[] { false, true }) {
                assertSame(BooleanTuple.of(a), BooleanTuple.of(a));
                assertSame(BooleanTuple.of(a), BooleanTuple.of(a).reversed());
                for (final boolean b : new boolean[] { false, true }) {
                    assertSame(BooleanTuple.of(a, b), BooleanTuple.of(a, b));
                    assertSame(BooleanTuple.of(b, a), BooleanTuple.of(a, b).reversed());
                    for (final boolean c : new boolean[] { false, true }) {
                        assertSame(BooleanTuple.of(a, b, c), BooleanTuple.of(a, b, c));
                        assertSame(BooleanTuple.of(c, b, a), BooleanTuple.of(a, b, c).reversed());
                        for (final boolean d : new boolean[] { false, true }) {
                            final BooleanTuple4 t4 = BooleanTuple.of(a, b, c, d);
                            assertSame(t4, BooleanTuple.of(a, b, c, d));
                            assertSame(t4, BooleanTuple.from(new boolean[] { a, b, c, d }));
                            assertSame(BooleanTuple.of(d, c, b, a), t4.reversed());
                            final String expected = "(" + a + ", " + b + ", " + c + ", " + d + ")";
                            assertEquals(expected, t4.toString());
                            assertSame(t4.toString(), BooleanTuple.of(a, b, c, d).toString());
                        }
                    }
                }
            }
        }
    }

    private static BooleanTuple<?> createWithOf(boolean[] values) {
        return switch (values.length) {
            case 1 -> BooleanTuple.of(values[0]);
            case 2 -> BooleanTuple.of(values[0], values[1]);
            case 3 -> BooleanTuple.of(values[0], values[1], values[2]);
            case 4 -> BooleanTuple.of(values[0], values[1], values[2], values[3]);
            case 5 -> BooleanTuple.of(values[0], values[1], values[2], values[3], values[4]);
            case 6 -> BooleanTuple.of(values[0], values[1], values[2], values[3], values[4], values[5]);
            case 7 -> BooleanTuple.of(values[0], values[1], values[2], values[3], values[4], values[5], values[6]);
            case 8 -> BooleanTuple.of(values[0], values[1], values[2], values[3], values[4], values[5], values[6], values[7]);
            case 9 -> BooleanTuple.of(values[0], values[1], values[2], values[3], values[4], values[5], values[6], values[7], values[8]);
            default -> throw new IllegalArgumentException("Unsupported tuple arity: " + values.length);
        };
    }

    private static boolean[] publicFields(BooleanTuple<?> tuple) {
        return switch (tuple) {
            case BooleanTuple1 t -> new boolean[] { t._1 };
            case BooleanTuple2 t -> new boolean[] { t._1, t._2 };
            case BooleanTuple3 t -> new boolean[] { t._1, t._2, t._3 };
            case BooleanTuple4 t -> new boolean[] { t._1, t._2, t._3, t._4 };
            case BooleanTuple5 t -> new boolean[] { t._1, t._2, t._3, t._4, t._5 };
            case BooleanTuple6 t -> new boolean[] { t._1, t._2, t._3, t._4, t._5, t._6 };
            case BooleanTuple7 t -> new boolean[] { t._1, t._2, t._3, t._4, t._5, t._6, t._7 };
            case BooleanTuple8 t -> new boolean[] { t._1, t._2, t._3, t._4, t._5, t._6, t._7, t._8 };
            case BooleanTuple9 t -> new boolean[] { t._1, t._2, t._3, t._4, t._5, t._6, t._7, t._8, t._9 };
            default -> throw new IllegalArgumentException("Expected a nonempty tuple");
        };
    }

    private static boolean[] sampleValues(int arity) {
        boolean[] values = { true, false, true, false, true, false, true, false, true };
        return java.util.Arrays.copyOf(values, arity);
    }
}
