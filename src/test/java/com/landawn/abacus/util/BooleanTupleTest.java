package com.landawn.abacus.util;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.AbstractCollection;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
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
import com.landawn.abacus.util.stream.Stream;
import com.landawn.abacus.util.u.Optional;

class BooleanTupleTest {

    @Nested
    class OfTests {

        @Test
        void ofZeroArgumentsReturnsSharedEmptyTuple() {
            BooleanTuple0 empty = BooleanTuple.of();
            assertEquals(0, empty.arity());
            assertSame(empty, BooleanTuple.of());
            assertArrayEquals(new boolean[0], empty.toArray());
        }

        @ParameterizedTest(name = "of {0}")
        @MethodSource("factoryInputs")
        void ofPreservesFieldsAndOrderAcrossAllArities(boolean[] values) {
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
    @SuppressWarnings("deprecation")
    class FromTests {

        @ParameterizedTest(name = "from {0}")
        @NullAndEmptySource
        void fromNullOrEmptyReturnsZeroArityTuple(boolean[] values) {
            BooleanTuple0 tuple = assertInstanceOf(BooleanTuple0.class, BooleanTuple.from(values));
            assertEquals(0, tuple.arity());
            assertSame(BooleanTuple.of(), tuple);
        }

        @ParameterizedTest(name = "from {0}")
        @MethodSource("arrayInputs")
        void fromSelectsArityAndPreservesEveryField(boolean[] values, Class<? extends BooleanTuple<?>> expectedType) {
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

        @Test
        void fromChangingSourceArrayPreservesFields() {
            boolean[] values = { true, false, true };
            BooleanTuple3 tuple = assertInstanceOf(BooleanTuple3.class, BooleanTuple.from(values));
            values[0] = false;
            assertTrue(tuple._1);
        }

        @ParameterizedTest(name = "from {0}")
        @MethodSource("oversizedInputs")
        void fromTenElementsRejectsUnsupportedArity(boolean[] values) {
            assertThrows(IllegalArgumentException.class, () -> BooleanTuple.from(values));
        }

        private static java.util.stream.Stream<boolean[]> oversizedInputs() {
            return java.util.stream.Stream.of(new boolean[10], new boolean[] { true, false, true, false, true, false, true, false, true, false });
        }

        @Test
        void fromDefaultValuesSelectsArityForEveryLength() {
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

        @ParameterizedTest(name = "arity {0}")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void arityReturnsElementCountAcrossAllArities(int arity) {
            BooleanTuple<?> tuple = createWithOf(sampleValues(arity));
            assertEquals(arity, tuple.arity());
        }
    }

    @Nested
    class ReversedTests {

        @ParameterizedTest(name = "arity {0} returns same instance")
        @ValueSource(ints = { 0, 1 })
        void reversedEmptyAndSingletonReturnSameInstance(int arity) {
            BooleanTuple<?> tuple = createWithOf(sampleValues(arity));
            BooleanTuple<?> reversed = tuple.reversed();

            assertNotNull(reversed);
            assertSame(tuple, reversed);
            assertEquals(arity, reversed.arity());
            assertEquals(tuple, reversed);
        }

        @ParameterizedTest(name = "reverse all fields at arity {0}")
        @ValueSource(ints = { 2, 3, 4, 5, 6, 7, 8, 9 })
        void reversedPreservesTypeAndReversesEveryField(int arity) {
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
        void reversedNonPalindromicPairAndTripleReturnDistinctTuples() {
            BooleanTuple2 pair = BooleanTuple.of(true, false);
            BooleanTuple2 reversedPair = pair.reversed();
            assertNotSame(pair, reversedPair);
            assertFalse(reversedPair._1);
            assertTrue(reversedPair._2);

            BooleanTuple3 triple = BooleanTuple.of(true, false, false);
            BooleanTuple3 reversedTriple = triple.reversed();
            assertNotSame(triple, reversedTriple);
            assertFalse(reversedTriple._1);
            assertFalse(reversedTriple._2);
            assertTrue(reversedTriple._3);
        }

        @Test
        void reversedPalindromicTripleReturnsSameCachedInstance() {
            BooleanTuple3 tuple = BooleanTuple.of(true, false, true);
            BooleanTuple3 reversed = tuple.reversed();
            assertNotNull(reversed);
            assertSame(tuple, reversed);
            assertTrue(reversed._1);
            assertFalse(reversed._2);
            assertTrue(reversed._3);
        }
    }

    @Nested
    class ContainsTests {

        @ParameterizedTest(name = "arity {0}: contains checks every component")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void containsChecksEveryComponentPositionAndUniformPatterns(int arity) {
            boolean[] allFalse = new boolean[arity];
            BooleanTuple<?> allFalseTuple = createWithOf(allFalse);
            assertFalse(allFalseTuple.contains(true));
            assertEquals(arity > 0, allFalseTuple.contains(false));

            boolean[] allTrue = new boolean[arity];
            java.util.Arrays.fill(allTrue, true);
            BooleanTuple<?> allTrueTuple = createWithOf(allTrue);
            assertEquals(arity > 0, allTrueTuple.contains(true));
            assertFalse(allTrueTuple.contains(false));

            for (int position = 0; position < arity; position++) {
                boolean[] singleTrue = new boolean[arity];
                singleTrue[position] = true;
                BooleanTuple<?> tuple = createWithOf(singleTrue);
                assertTrue(tuple.contains(true), "position " + position);
                assertEquals(arity > 1, tuple.contains(false), "position " + position);
            }
        }

        @Test
        void allFalseAndAllTrueMembershipAgreesWithStream() {
            BooleanTuple3 allFalse = BooleanTuple.of(false, false, false);
            assertFalse(allFalse.contains(true));
            assertTrue(allFalse.contains(false));
            assertFalse(allFalse.stream().anyMatch(b -> b));

            BooleanTuple3 allTrue = BooleanTuple.of(true, true, true);
            assertTrue(allTrue.contains(true));
            assertFalse(allTrue.contains(false));
            assertTrue(allTrue.stream().allMatch(b -> b));
        }
    }

    @Nested
    class ToArrayTests {

        @Test
        void toArrayReturnsDistinctCopiesAndMutationLeavesTupleUnchanged() {
            BooleanTuple3 tuple = BooleanTuple.of(true, false, true);
            boolean[] array1 = tuple.toArray();
            boolean[] array2 = tuple.toArray();

            assertNotSame(array1, array2);
            assertArrayEquals(new boolean[] { true, false, true }, array1);

            array1[0] = false;
            assertTrue(tuple._1);
            assertTrue(array2[0]);
        }

        @Test
        void toArrayEmptyTupleReturnsDistinctEmptyArrays() {
            BooleanTuple0 tuple = BooleanTuple.of();
            boolean[] first = tuple.toArray();
            boolean[] second = tuple.toArray();

            assertNotNull(first);
            assertEquals(0, first.length);
            assertNotSame(first, second);
        }

        @ParameterizedTest(name = "toArray at arity {0}")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void toArrayExportsEveryComponentAcrossNonEmptyArities(int arity) {
            boolean[] expected = sampleValues(arity);
            BooleanTuple<?> tuple = createWithOf(expected);
            boolean[] exported = tuple.toArray();

            assertNotNull(exported);
            assertEquals(arity, exported.length);
            assertArrayEquals(expected, exported);
        }
    }

    @Nested
    class ToListTests {

        @ParameterizedTest(name = "toList at arity {0}")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void toListPreservesSizeAndOrderAcrossAllArities(int arity) {
            boolean[] expected = sampleValues(arity);
            BooleanList list = createWithOf(expected).toList();

            assertNotNull(list);
            assertEquals(arity, list.size());
            assertEquals(arity == 0, list.isEmpty());
            for (int i = 0; i < arity; i++) {
                assertEquals(expected[i], list.get(i));
            }
        }

        @Test
        void toListMutationLeavesTupleAndSubsequentExportsUnchanged() {
            BooleanTuple0 empty = BooleanTuple.of();
            BooleanList emptyList1 = empty.toList();
            BooleanList emptyList2 = empty.toList();
            assertNotSame(emptyList1, emptyList2);
            emptyList1.add(true);
            assertTrue(empty.toList().isEmpty());

            BooleanTuple3 tuple = BooleanTuple.of(true, false, true);
            BooleanList list = tuple.toList();
            list.set(0, false);
            assertTrue(tuple._1);
            assertTrue(tuple.toList().get(0));
        }
    }

    @Nested
    class ForEachTests {

        @ParameterizedTest(name = "visits every component in order at arity {0}")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void forEachVisitsEveryComponentInOrder(int arity) {
            boolean[] expected = sampleValues(arity);
            BooleanTuple<?> tuple = createWithOf(expected);
            List<Boolean> values = new ArrayList<>();
            tuple.forEach(values::add);

            assertEquals(arity, values.size());
            for (int i = 0; i < arity; i++) {
                assertEquals(expected[i], values.get(i));
            }
        }

        @Test
        void forEachPropagatesConsumerException() {
            BooleanTuple2 tuple = BooleanTuple.of(true, false);
            assertThrows(RuntimeException.class, () -> tuple.forEach(b -> {
                if (!b) {
                    throw new RuntimeException("test exception");
                }
            }));
        }
    }

    @Nested
    class StreamTests {

        @ParameterizedTest(name = "stream at arity {0}")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void streamReturnsExactElementsAndSupportsFilteringAcrossAllArities(int arity) {
            boolean[] values = new boolean[arity];
            List<Boolean> expected = new ArrayList<>(arity);
            int expectedTrueCount = 0;
            for (int i = 0; i < arity; i++) {
                values[i] = ((i * 3 + arity) & 1) == 0;
                expected.add(values[i]);
                if (values[i]) {
                    expectedTrueCount++;
                }
            }

            BooleanTuple<?> tuple = createWithOf(values);
            Stream<Boolean> stream = tuple.stream();
            Object[] raw = stream.toArray();
            assertEquals(Object[].class, raw.getClass());
            assertEquals(arity, tuple.stream().count());
            assertEquals(expected, tuple.stream().toList());
            assertArrayEquals(expected.toArray(), raw);
            assertEquals(expectedTrueCount, tuple.stream().filter(b -> b).count());
            assertEquals(arity - expectedTrueCount, tuple.stream().filter(b -> !b).count());
        }

        @Test
        void singletonStreamReturnsDetachedObjectArray() {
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

        @Test
        @SuppressWarnings("unchecked")
        void streamMutatingRetainedToCollectionSourceCannotLeakIntoOtherStreams() {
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

                    final BooleanTuple<?> tuple = createWithOf(values);
                    final RetainingCollection target = tuple.stream().toCollection(RetainingCollection::new);
                    assertEquals(expected, new ArrayList<>(target));

                    if (target.retained instanceof List) {
                        final List<Object> view = (List<Object>) (Collection<?>) target.retained;
                        try {
                            for (int i = 0; i < view.size(); i++) {
                                view.set(i, !((Boolean) view.get(i)));
                            }
                        } catch (final UnsupportedOperationException ignored) {
                            // a read-only view is also acceptable
                        }
                    }

                    assertEquals(expected, tuple.stream().toList(), "original tuple, arity " + arity);
                    assertEquals(expected, createWithOf(values.clone()).stream().toList(), "new tuple, arity " + arity);
                }
            }
        }

        @Test
        void mutatingExportedArrayDoesNotAffectStreamsAcrossAllArities() {
            for (int arity = 1; arity <= 9; arity++) {
                boolean[] values = sampleValues(arity);
                BooleanTuple<?> tuple = createWithOf(values);
                final var stream = tuple.stream();
                boolean[] first = tuple.toArray();
                first[0] = !first[0];
                assertEquals(values[0], stream.toList().get(0));
                assertArrayEquals(values, tuple.toArray());
            }
        }

        /** A target collection that keeps (and later mutates) the collection handed to {@code addAll}. */
        private final class RetainingCollection extends AbstractCollection<Boolean> {
            private final List<Boolean> inner = new ArrayList<>();
            private Collection<? extends Boolean> retained;

            @Override
            public boolean addAll(final Collection<? extends Boolean> c) {
                retained = c;
                return inner.addAll(c);
            }

            @Override
            public boolean add(final Boolean b) {
                return inner.add(b);
            }

            @Override
            public Iterator<Boolean> iterator() {
                return inner.iterator();
            }

            @Override
            public int size() {
                return inner.size();
            }
        }
    }

    @Nested
    class AcceptTests {

        @Test
        void acceptTriplePassesWholeTupleToConsumer() {
            BooleanTuple3 tuple = BooleanTuple.of(true, false, true);
            List<Boolean> result = new ArrayList<>();
            tuple.accept(t -> {
                result.add(t._1);
                result.add(t._2);
                result.add(t._3);
            });
            assertEquals(List.of(true, false, true), result);
        }

        @Test
        void acceptPairInvokesConsumerOnceWithComponentsInOrder() {
            BooleanTuple2 tuple = BooleanTuple.of(true, false);
            List<Boolean> results = new ArrayList<>();
            List<String> combined = new ArrayList<>();

            tuple.accept((a, b) -> {
                results.add(a);
                results.add(b);
                combined.add(a + "," + b);
            });

            assertEquals(List.of(true, false), results);
            assertEquals(List.of("true,false"), combined);
        }

        @Test
        void acceptTripleInvokesConsumerOnceWithComponentsInOrder() {
            BooleanTuple3 tuple = BooleanTuple.of(true, false, true);
            List<Boolean> results = new ArrayList<>();
            List<String> combined = new ArrayList<>();

            tuple.accept((a, b, c) -> {
                results.add(a);
                results.add(b);
                results.add(c);
                combined.add(a + "," + b + "," + c);
            });

            assertEquals(List.of(true, false, true), results);
            assertEquals(List.of("true,false,true"), combined);
        }
    }

    @Nested
    class MapTests {

        @Test
        void mapAllowsNullReturnValue() {
            BooleanTuple2 tuple = BooleanTuple.of(true, false);
            assertNull(tuple.map((a, b) -> null));
        }

        @Test
        void mapPairSupportsBooleanAndStringTransformations() {
            BooleanTuple2 tuple = BooleanTuple.of(true, false);

            assertEquals("test", tuple.map((a, b) -> "test"));
            assertFalse((boolean) tuple.map((a, b) -> a && b));
            assertTrue((boolean) tuple.map((a, b) -> a || b));
            assertEquals("true,false", tuple.map((a, b) -> a + "," + b));
        }

        @Test
        void mapTripleSupportsWholeTupleAndUnpackedTransformations() {
            BooleanTuple3 tuple = BooleanTuple.of(true, false, true);

            assertEquals("truefalsetrue", tuple.map(t -> "" + t._1 + t._2 + t._3));
            assertEquals("test", tuple.map((a, b, c) -> "test"));
            assertTrue((boolean) tuple.map((a, b, c) -> a || b || c));
            assertFalse((boolean) tuple.map((a, b, c) -> a && b && c));
            assertEquals("true,false,true", tuple.map((a, b, c) -> a + "," + b + "," + c));
        }
    }

    @Nested
    class FilterTests {

        @Test
        void filterPairReturnsPresentOnMatchAndEmptyOnMismatch() {
            BooleanTuple2 mixed = BooleanTuple.of(true, false);
            assertTrue(mixed.filter((a, b) -> true).isPresent());
            assertFalse(mixed.filter((a, b) -> false).isPresent());

            Optional<BooleanTuple2> different = mixed.filter((a, b) -> a != b);
            assertTrue(different.isPresent());
            assertEquals(mixed, different.get());

            Optional<BooleanTuple2> anyTrue = mixed.filter((a, b) -> a || b);
            assertTrue(anyTrue.isPresent());
            assertEquals(mixed, anyTrue.get());

            assertFalse(mixed.filter((a, b) -> a == b).isPresent());
            assertFalse(mixed.filter((a, b) -> a && b).isPresent());

            BooleanTuple2 allFalse = BooleanTuple.of(false, false);
            assertFalse(allFalse.filter((a, b) -> a || b).isPresent());
            assertFalse(allFalse.filter((a, b) -> a && b).isPresent());
        }

        @Test
        void filterTripleSupportsWholeTupleAndUnpackedPredicates() {
            BooleanTuple3 tuple = BooleanTuple.of(true, false, true);

            Optional<BooleanTuple3> wholeMatch = tuple.filter(t -> t._1);
            assertTrue(wholeMatch.isPresent());
            assertEquals(tuple, wholeMatch.get());
            assertFalse(tuple.filter(t -> !t._1).isPresent());

            assertTrue(tuple.filter((a, b, c) -> true).isPresent());
            assertFalse(tuple.filter((a, b, c) -> false).isPresent());
            assertTrue(tuple.filter((a, b, c) -> a == c).isPresent());
            assertTrue(tuple.filter((a, b, c) -> a && c).isPresent());

            Optional<BooleanTuple3> outerDisjunction = tuple.filter((a, b, c) -> a || c);
            assertTrue(outerDisjunction.isPresent());
            assertEquals(tuple, outerDisjunction.get());

            Optional<BooleanTuple3> anyTrue = tuple.filter((a, b, c) -> a || b || c);
            assertTrue(anyTrue.isPresent());
            assertEquals(tuple, anyTrue.get());

            assertFalse(tuple.filter((a, b, c) -> a == b).isPresent());
            assertFalse(tuple.filter((a, b, c) -> a && b && c).isPresent());

            BooleanTuple3 allFalse = BooleanTuple.of(false, false, false);
            assertFalse(allFalse.filter((a, b, c) -> a || b || c).isPresent());
        }
    }

    @Nested
    class ToOptionalTests {

        @Test
        void toOptionalWrapsTuple() {
            BooleanTuple3 tuple = BooleanTuple.of(true, false, true);
            var result = tuple.toOptional();
            assertTrue(result.isPresent());
            assertEquals(tuple, result.get());
        }
    }

    @Nested
    class HashCodeTests {

        @ParameterizedTest(name = "arity {0}")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void hashCodeMatchesArraysHashCodeAndIsConsistentAcrossAllArities(int arity) {
            boolean[] alternating = sampleValues(arity);
            boolean[] allFalse = new boolean[arity];
            boolean[] allTrue = new boolean[arity];
            java.util.Arrays.fill(allTrue, true);

            for (boolean[] values : new boolean[][] { alternating, allFalse, allTrue }) {
                BooleanTuple<?> first = createWithOf(values);
                BooleanTuple<?> second = createWithOf(values);

                assertEquals(first.hashCode(), first.hashCode());
                assertEquals(first.hashCode(), second.hashCode());
                assertEquals(java.util.Arrays.hashCode(values), first.hashCode());
            }
        }

        @Test
        void hashCodeSingletonMatchesExpectedValues() {
            assertEquals(31 + 1231, BooleanTuple.of(true).hashCode());
            assertEquals(31 + 1237, BooleanTuple.of(false).hashCode());
        }

        @Test
        void hashCodeDistinguishesOrderAndComplementedValues() {
            assertNotEquals(BooleanTuple.of(true, false).hashCode(), BooleanTuple.of(false, true).hashCode());
            assertNotEquals(BooleanTuple.of(true, false, true).hashCode(), BooleanTuple.of(false, true, false).hashCode());
            assertNotEquals(BooleanTuple.of(true, true, true, true).hashCode(), BooleanTuple.of(false, false, false, false).hashCode());
        }
    }

    @Nested
    class EqualsTests {

        @ParameterizedTest(name = "arity {0}: equality value contract")
        @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        void equalsAllAritiesObeysValueContract(int arity) {
            boolean[] allFalse = new boolean[arity];
            BooleanTuple<?> tuple = createWithOf(allFalse);
            // Separately constructed all-false instances verify equality independently of the cached instances for arities 0..4.
            BooleanTuple<?> equal = newAllFalseDistinctInstance(arity);
            BooleanTuple<?> third = newAllFalseDistinctInstance(arity);

            assertNotSame(tuple, equal);
            assertNotSame(equal, third);
            assertTrue(tuple.equals(tuple));
            assertTrue(tuple.equals(equal));
            assertTrue(equal.equals(tuple));
            assertTrue(equal.equals(third));
            assertTrue(tuple.equals(third), "equality must be transitive");
            assertEquals(tuple.hashCode(), equal.hashCode());
            assertFalse(tuple.equals(null));
            assertFalse(tuple.equals("not a tuple"));
            assertFalse(tuple.equals(1));
            assertFalse(tuple.equals(new Object()));

            for (int i = 0; i < arity; i++) {
                boolean[] changed = allFalse.clone();
                changed[i] = true;
                BooleanTuple<?> different = createWithOf(changed);
                assertFalse(tuple.equals(different), "component " + i);
                assertFalse(different.equals(tuple), "component " + i);
            }

            if (arity > 0) {
                boolean[] alternating = sampleValues(arity);
                BooleanTuple<?> mixed = createWithOf(alternating);
                assertEquals(mixed, createWithOf(alternating));
                for (int i = 0; i < arity; i++) {
                    boolean[] flipped = alternating.clone();
                    flipped[i] = !flipped[i];
                    BooleanTuple<?> different = createWithOf(flipped);
                    assertFalse(mixed.equals(different), "alternating component " + i);
                    assertFalse(different.equals(mixed), "alternating component " + i);
                }
            }

            for (int otherArity = 0; otherArity <= 9; otherArity++) {
                if (otherArity != arity) {
                    BooleanTuple<?> differentArity = createWithOf(new boolean[otherArity]);
                    assertFalse(tuple.equals(differentArity), "different arity " + otherArity);
                    assertFalse(differentArity.equals(tuple), "reverse comparison with arity " + otherArity);
                }
            }
        }

        @Test
        void equalsSwappedComponentsAreDistinct() {
            BooleanTuple2 pair1 = BooleanTuple.of(true, false);
            BooleanTuple2 pair2 = BooleanTuple.of(false, true);
            assertNotEquals(pair1, pair2);
            assertTrue(pair1._1);
            assertFalse(pair2._1);

            assertNotEquals(BooleanTuple.of(true, false, true), BooleanTuple.of(false, true, false));
        }

        @SuppressWarnings("deprecation")
        private BooleanTuple<?> newAllFalseDistinctInstance(final int arity) {
            return switch (arity) {
                case 0 -> new BooleanTuple0();
                case 1 -> new BooleanTuple1();
                case 2 -> new BooleanTuple2();
                case 3 -> new BooleanTuple3();
                case 4 -> new BooleanTuple4();
                case 5 -> new BooleanTuple5();
                case 6 -> new BooleanTuple6();
                case 7 -> new BooleanTuple7();
                case 8 -> new BooleanTuple8();
                case 9 -> new BooleanTuple9();
                default -> throw new IllegalArgumentException("Unsupported tuple arity: " + arity);
            };
        }
    }

    @Nested
    class ToStringTests {

        @Test
        void toStringEmptyTupleFormatsEmptyParentheses() {
            assertEquals("()", BooleanTuple.of().toString());
        }

        @Test
        void toStringFormatsEveryBooleanCombinationThroughArityThree() {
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

        @ParameterizedTest(name = "arity {0}: all-false, all-true, and alternating")
        @ValueSource(ints = { 4, 5, 6, 7, 8, 9 })
        void toStringFormatsAllFalseAllTrueAndAlternatingAcrossAritiesFourToNine(int arity) {
            boolean[] allFalse = new boolean[arity];
            boolean[] allTrue = new boolean[arity];
            java.util.Arrays.fill(allTrue, true);
            boolean[] alternating = sampleValues(arity);
            boolean[] inverted = new boolean[arity];
            for (int i = 0; i < arity; i++) {
                inverted[i] = !alternating[i];
            }

            for (boolean[] values : new boolean[][] { allFalse, allTrue, alternating, inverted }) {
                assertEquals(formatExpected(values), createWithOf(values).toString());
            }
        }

        private static String formatExpected(boolean[] values) {
            StringBuilder sb = new StringBuilder("(");
            for (int i = 0; i < values.length; i++) {
                if (i > 0) {
                    sb.append(", ");
                }
                sb.append(values[i]);
            }
            return sb.append(')').toString();
        }
    }

    @Nested
    class ContractTests {

        @ParameterizedTest(name = "arity {0}: default exports are detached")
        @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9 })
        @SuppressWarnings("deprecation")
        void defaultConstructorsExportDefaultValuesInIndependentArrays(int arity) {
            BooleanTuple<?> tuple = switch (arity) {
                case 1 -> new BooleanTuple1();
                case 2 -> new BooleanTuple2();
                case 3 -> new BooleanTuple3();
                case 4 -> new BooleanTuple4();
                case 5 -> new BooleanTuple5();
                case 6 -> new BooleanTuple6();
                case 7 -> new BooleanTuple7();
                case 8 -> new BooleanTuple8();
                case 9 -> new BooleanTuple9();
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
        void emptyTupleObeysEmptyValueContract() {
            BooleanTuple0 empty = BooleanTuple.of();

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

            int[] invoked = { 0 };
            empty.forEach(v -> invoked[0]++);
            assertEquals(0, invoked[0]);

            assertEquals(0, empty.stream().count());
            assertEquals("()", empty.toString());
            assertEquals(1, empty.hashCode());
            assertTrue(empty.equals(empty));
            assertTrue(empty.equals(new BooleanTuple0()));
            assertFalse(empty.equals(null));
            assertFalse(empty.equals("()"));
            assertFalse(empty.equals(BooleanTuple.of(false)));
        }

        @Test
        @SuppressWarnings("deprecation")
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

    @SuppressWarnings("deprecation")
    private static BooleanTuple<?> createWithOf(boolean[] values) {
        return switch (values.length) {
            case 0 -> BooleanTuple.of();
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

    @SuppressWarnings("deprecation")
    private static boolean[] publicFields(BooleanTuple<?> tuple) {
        return switch (tuple) {
            case BooleanTuple0 ignored -> new boolean[0];
            case BooleanTuple1 t -> new boolean[] { t._1 };
            case BooleanTuple2 t -> new boolean[] { t._1, t._2 };
            case BooleanTuple3 t -> new boolean[] { t._1, t._2, t._3 };
            case BooleanTuple4 t -> new boolean[] { t._1, t._2, t._3, t._4 };
            case BooleanTuple5 t -> new boolean[] { t._1, t._2, t._3, t._4, t._5 };
            case BooleanTuple6 t -> new boolean[] { t._1, t._2, t._3, t._4, t._5, t._6 };
            case BooleanTuple7 t -> new boolean[] { t._1, t._2, t._3, t._4, t._5, t._6, t._7 };
            case BooleanTuple8 t -> new boolean[] { t._1, t._2, t._3, t._4, t._5, t._6, t._7, t._8 };
            case BooleanTuple9 t -> new boolean[] { t._1, t._2, t._3, t._4, t._5, t._6, t._7, t._8, t._9 };
        };
    }

    private static boolean[] sampleValues(int arity) {
        boolean[] values = { true, false, true, false, true, false, true, false, true };
        return java.util.Arrays.copyOf(values, arity);
    }
}
