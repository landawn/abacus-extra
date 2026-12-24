package com.landawn.abacus.util.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.WildcardType;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import com.landawn.abacus.util.BooleanTuple;
import com.landawn.abacus.util.ByteTuple;
import com.landawn.abacus.util.CharTuple;
import com.landawn.abacus.util.DoubleTuple;
import com.landawn.abacus.util.FloatTuple;
import com.landawn.abacus.util.IntTuple;
import com.landawn.abacus.util.LongTuple;
import com.landawn.abacus.util.PrimitiveTuple;
import com.landawn.abacus.util.ShortTuple;

// A separate package ensures these operations are accessible to library clients.
class PrimitiveTupleApiTest {

    @Test
    @SuppressWarnings("deprecation")
    void arrayFactoryResultCanBeNarrowedAfterCheckingItsRuntimeArity() {
        final int[] values = { 4, 8 };
        final IntTuple<?> tuple = IntTuple.from(values);
        values[0] = 0;
        final IntTuple.IntTuple2 pair = assertInstanceOf(IntTuple.IntTuple2.class, tuple);
        assertEquals(4, pair._1);
        assertEquals(8, pair._2);
        assertSame(IntTuple.of(), IntTuple.from(null));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("families")
    void arrayFactoriesCannotInferAnArbitraryArityFromTheAssignmentTarget(Class<?> family) throws ReflectiveOperationException {
        final Class<?> arrayType = family.getMethod("toArray").getReturnType();
        final var factory = family.getMethod("from", arrayType);
        assertEquals(0, factory.getTypeParameters().length, family.getName());
        final var result = (ParameterizedType) factory.getGenericReturnType();
        assertEquals(family, result.getRawType());
        assertTrue(result.getActualTypeArguments()[0] instanceof WildcardType, family.getName());
    }

    static Class<?>[] families() {
        return PrimitiveTuple.class.getPermittedSubclasses();
    }

    @Test
    void mixedFamiliesPreserveTypeIdentityAndEncounterOrderAcrossWholeTupleOperations() {
        final List<PrimitiveTuple<?>> tuples = List.of(BooleanTuple.of(), ByteTuple.of((byte) 3), CharTuple.of('a', 'b'), ShortTuple.of((short) 1, (short) 2),
                IntTuple.of(1, 2, 3), LongTuple.of(4L, 5L), FloatTuple.of(-0f, 0f), DoubleTuple.of(1d, Double.NaN));

        assertSame(tuples.getFirst(), tuples.getFirst().reversed());
        assertEquals(CharTuple.of('b', 'a'), tuples.get(2).reversed());
        final List<PrimitiveTuple<?>> visited = new ArrayList<>();
        for (final PrimitiveTuple<?> tuple : tuples) {
            tuple.accept(visited::add);
            assertSame(tuple, tuple.toOptional().get());
            final PrimitiveTuple<?> reversed = tuple.reversed();
            if (tuple.arity() <= 1) {
                assertSame(tuple, reversed);
            } else {
                assertNotSame(tuple, reversed);
            }
            assertEquals(tuple.getClass(), reversed.getClass());
            assertEquals(tuple.arity(), reversed.arity());
            assertEquals(tuple, reversed.reversed());
            assertSame(tuple, tuple.filter(t -> t.arity() == reversed.arity()).get());
            assertEquals(reversed, tuple.map(PrimitiveTuple::reversed));
        }
        assertEquals(tuples, visited);
    }
}
