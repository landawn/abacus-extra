package com.landawn.abacus.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.function.DoubleFunction;
import java.util.function.Function;
import java.util.function.ToDoubleFunction;
import java.util.stream.Stream;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import com.landawn.abacus.annotation.MayReturnNull;
import com.landawn.abacus.util.Points.D2;
import com.landawn.abacus.util.Points.D3;

class PointsContractTest {

    @Nested
    class TypeMetadataTests {

        @Test
        void primitivePointRecordsImplementImmutableAndObjectPointAccessorsCarryMayReturnNull() throws NoSuchMethodException {
            int primitiveRecords = 0;
            int objectRecords = 0;

            for (final Class<?> namespace : new Class<?>[] { D2.class, D3.class }) {
                for (final Class<?> nested : namespace.getDeclaredClasses()) {
                    if (!nested.isRecord()) {
                        continue;
                    }

                    if (nested.getSimpleName().endsWith("ObjPoint")) {
                        objectRecords++;
                        assertFalse(Immutable.class.isAssignableFrom(nested), () -> nested.getName() + " should not implement Immutable");
                        assertTrue(nested.getMethod("value").isAnnotationPresent(MayReturnNull.class),
                                () -> nested.getName() + ".value() should be annotated with @MayReturnNull");
                    } else {
                        primitiveRecords++;
                        assertTrue(Immutable.class.isAssignableFrom(nested), () -> nested.getName() + " should implement Immutable");
                    }
                }
            }

            assertEquals(32, primitiveRecords);
            assertEquals(8, objectRecords);
        }
    }

    @Nested
    class RecordEqualityTests {

        private record PointEqualityCase(Record base, Record equalCopy, Record thirdEqualCopy, List<Record> singleComponentVariants) {
            @Override
            public String toString() {
                return base.getClass().getDeclaringClass().getSimpleName() + "." + base.getClass().getSimpleName();
            }
        }

        private static Stream<PointEqualityCase> allPointTypes() {
            final String p2a = new StringBuilder("3").toString();
            final String p2b = new StringBuilder("3").toString();
            final String p2c = new StringBuilder("3").toString();
            final String p3a = new StringBuilder("4").toString();
            final String p3b = new StringBuilder("4").toString();
            final String p3c = new StringBuilder("4").toString();

            return Stream.of(
                    // D2: Byte coordinates
                    new PointEqualityCase(D2.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 3), D2.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 3),
                            D2.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 3),
                            List.of(D2.ByteBytePoint.of((byte) 11, (byte) 2, (byte) 3), D2.ByteBytePoint.of((byte) 1, (byte) 12, (byte) 3),
                                    D2.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 13))),
                    new PointEqualityCase(D2.ByteIntPoint.of((byte) 1, (byte) 2, 3), D2.ByteIntPoint.of((byte) 1, (byte) 2, 3),
                            D2.ByteIntPoint.of((byte) 1, (byte) 2, 3),
                            List.of(D2.ByteIntPoint.of((byte) 11, (byte) 2, 3), D2.ByteIntPoint.of((byte) 1, (byte) 12, 3),
                                    D2.ByteIntPoint.of((byte) 1, (byte) 2, 13))),
                    new PointEqualityCase(D2.ByteLongPoint.of((byte) 1, (byte) 2, 3L), D2.ByteLongPoint.of((byte) 1, (byte) 2, 3L),
                            D2.ByteLongPoint.of((byte) 1, (byte) 2, 3L),
                            List.of(D2.ByteLongPoint.of((byte) 11, (byte) 2, 3L), D2.ByteLongPoint.of((byte) 1, (byte) 12, 3L),
                                    D2.ByteLongPoint.of((byte) 1, (byte) 2, 13L))),
                    new PointEqualityCase(D2.ByteDoublePoint.of((byte) 1, (byte) 2, 3.0), D2.ByteDoublePoint.of((byte) 1, (byte) 2, 3.0),
                            D2.ByteDoublePoint.of((byte) 1, (byte) 2, 3.0),
                            List.of(D2.ByteDoublePoint.of((byte) 11, (byte) 2, 3.0), D2.ByteDoublePoint.of((byte) 1, (byte) 12, 3.0),
                                    D2.ByteDoublePoint.of((byte) 1, (byte) 2, 13.0))),
                    new PointEqualityCase(D2.ByteObjPoint.of((byte) 1, (byte) 2, p2a), D2.ByteObjPoint.of((byte) 1, (byte) 2, p2b),
                            D2.ByteObjPoint.of((byte) 1, (byte) 2, p2c),
                            List.of(D2.ByteObjPoint.of((byte) 11, (byte) 2, p2a), D2.ByteObjPoint.of((byte) 1, (byte) 12, p2a),
                                    D2.ByteObjPoint.of((byte) 1, (byte) 2, "13"))),

                    // D2: Int coordinates
                    new PointEqualityCase(D2.IntBytePoint.of(1, 2, (byte) 3), D2.IntBytePoint.of(1, 2, (byte) 3), D2.IntBytePoint.of(1, 2, (byte) 3),
                            List.of(D2.IntBytePoint.of(11, 2, (byte) 3), D2.IntBytePoint.of(1, 12, (byte) 3), D2.IntBytePoint.of(1, 2, (byte) 13))),
                    new PointEqualityCase(D2.IntIntPoint.of(1, 2, 3), D2.IntIntPoint.of(1, 2, 3), D2.IntIntPoint.of(1, 2, 3),
                            List.of(D2.IntIntPoint.of(11, 2, 3), D2.IntIntPoint.of(1, 12, 3), D2.IntIntPoint.of(1, 2, 13))),
                    new PointEqualityCase(D2.IntLongPoint.of(1, 2, 3L), D2.IntLongPoint.of(1, 2, 3L), D2.IntLongPoint.of(1, 2, 3L),
                            List.of(D2.IntLongPoint.of(11, 2, 3L), D2.IntLongPoint.of(1, 12, 3L), D2.IntLongPoint.of(1, 2, 13L))),
                    new PointEqualityCase(D2.IntDoublePoint.of(1, 2, 3.0), D2.IntDoublePoint.of(1, 2, 3.0), D2.IntDoublePoint.of(1, 2, 3.0),
                            List.of(D2.IntDoublePoint.of(11, 2, 3.0), D2.IntDoublePoint.of(1, 12, 3.0), D2.IntDoublePoint.of(1, 2, 13.0))),
                    new PointEqualityCase(D2.IntObjPoint.of(1, 2, p2a), D2.IntObjPoint.of(1, 2, p2b), D2.IntObjPoint.of(1, 2, p2c),
                            List.of(D2.IntObjPoint.of(11, 2, p2a), D2.IntObjPoint.of(1, 12, p2a), D2.IntObjPoint.of(1, 2, "13"))),

                    // D2: Long coordinates
                    new PointEqualityCase(D2.LongBytePoint.of(1L, 2L, (byte) 3), D2.LongBytePoint.of(1L, 2L, (byte) 3), D2.LongBytePoint.of(1L, 2L, (byte) 3),
                            List.of(D2.LongBytePoint.of(11L, 2L, (byte) 3), D2.LongBytePoint.of(1L, 12L, (byte) 3), D2.LongBytePoint.of(1L, 2L, (byte) 13))),
                    new PointEqualityCase(D2.LongIntPoint.of(1L, 2L, 3), D2.LongIntPoint.of(1L, 2L, 3), D2.LongIntPoint.of(1L, 2L, 3),
                            List.of(D2.LongIntPoint.of(11L, 2L, 3), D2.LongIntPoint.of(1L, 12L, 3), D2.LongIntPoint.of(1L, 2L, 13))),
                    new PointEqualityCase(D2.LongLongPoint.of(1L, 2L, 3L), D2.LongLongPoint.of(1L, 2L, 3L), D2.LongLongPoint.of(1L, 2L, 3L),
                            List.of(D2.LongLongPoint.of(11L, 2L, 3L), D2.LongLongPoint.of(1L, 12L, 3L), D2.LongLongPoint.of(1L, 2L, 13L))),
                    new PointEqualityCase(D2.LongDoublePoint.of(1L, 2L, 3.0), D2.LongDoublePoint.of(1L, 2L, 3.0), D2.LongDoublePoint.of(1L, 2L, 3.0),
                            List.of(D2.LongDoublePoint.of(11L, 2L, 3.0), D2.LongDoublePoint.of(1L, 12L, 3.0), D2.LongDoublePoint.of(1L, 2L, 13.0))),
                    new PointEqualityCase(D2.LongObjPoint.of(1L, 2L, p2a), D2.LongObjPoint.of(1L, 2L, p2b), D2.LongObjPoint.of(1L, 2L, p2c),
                            List.of(D2.LongObjPoint.of(11L, 2L, p2a), D2.LongObjPoint.of(1L, 12L, p2a), D2.LongObjPoint.of(1L, 2L, "13"))),

                    // D2: Double coordinates
                    new PointEqualityCase(D2.DoubleBytePoint.of(1.0, 2.0, (byte) 3), D2.DoubleBytePoint.of(1.0, 2.0, (byte) 3),
                            D2.DoubleBytePoint.of(1.0, 2.0, (byte) 3),
                            List.of(D2.DoubleBytePoint.of(11.0, 2.0, (byte) 3), D2.DoubleBytePoint.of(1.0, 12.0, (byte) 3),
                                    D2.DoubleBytePoint.of(1.0, 2.0, (byte) 13))),
                    new PointEqualityCase(D2.DoubleIntPoint.of(1.0, 2.0, 3), D2.DoubleIntPoint.of(1.0, 2.0, 3), D2.DoubleIntPoint.of(1.0, 2.0, 3),
                            List.of(D2.DoubleIntPoint.of(11.0, 2.0, 3), D2.DoubleIntPoint.of(1.0, 12.0, 3), D2.DoubleIntPoint.of(1.0, 2.0, 13))),
                    new PointEqualityCase(D2.DoubleLongPoint.of(1.0, 2.0, 3L), D2.DoubleLongPoint.of(1.0, 2.0, 3L), D2.DoubleLongPoint.of(1.0, 2.0, 3L),
                            List.of(D2.DoubleLongPoint.of(11.0, 2.0, 3L), D2.DoubleLongPoint.of(1.0, 12.0, 3L), D2.DoubleLongPoint.of(1.0, 2.0, 13L))),
                    new PointEqualityCase(D2.DoubleDoublePoint.of(1.0, 2.0, 3.0), D2.DoubleDoublePoint.of(1.0, 2.0, 3.0),
                            D2.DoubleDoublePoint.of(1.0, 2.0, 3.0),
                            List.of(D2.DoubleDoublePoint.of(11.0, 2.0, 3.0), D2.DoubleDoublePoint.of(1.0, 12.0, 3.0), D2.DoubleDoublePoint.of(1.0, 2.0, 13.0))),
                    new PointEqualityCase(D2.DoubleObjPoint.of(1.0, 2.0, p2a), D2.DoubleObjPoint.of(1.0, 2.0, p2b), D2.DoubleObjPoint.of(1.0, 2.0, p2c),
                            List.of(D2.DoubleObjPoint.of(11.0, 2.0, p2a), D2.DoubleObjPoint.of(1.0, 12.0, p2a), D2.DoubleObjPoint.of(1.0, 2.0, "13"))),

                    // D3: Byte coordinates
                    new PointEqualityCase(D3.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 3, (byte) 4),
                            D3.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 3, (byte) 4), D3.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 3, (byte) 4),
                            List.of(D3.ByteBytePoint.of((byte) 11, (byte) 2, (byte) 3, (byte) 4), D3.ByteBytePoint.of((byte) 1, (byte) 12, (byte) 3, (byte) 4),
                                    D3.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 13, (byte) 4),
                                    D3.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 3, (byte) 14))),
                    new PointEqualityCase(D3.ByteIntPoint.of((byte) 1, (byte) 2, (byte) 3, 4), D3.ByteIntPoint.of((byte) 1, (byte) 2, (byte) 3, 4),
                            D3.ByteIntPoint.of((byte) 1, (byte) 2, (byte) 3, 4),
                            List.of(D3.ByteIntPoint.of((byte) 11, (byte) 2, (byte) 3, 4), D3.ByteIntPoint.of((byte) 1, (byte) 12, (byte) 3, 4),
                                    D3.ByteIntPoint.of((byte) 1, (byte) 2, (byte) 13, 4), D3.ByteIntPoint.of((byte) 1, (byte) 2, (byte) 3, 14))),
                    new PointEqualityCase(D3.ByteLongPoint.of((byte) 1, (byte) 2, (byte) 3, 4L), D3.ByteLongPoint.of((byte) 1, (byte) 2, (byte) 3, 4L),
                            D3.ByteLongPoint.of((byte) 1, (byte) 2, (byte) 3, 4L),
                            List.of(D3.ByteLongPoint.of((byte) 11, (byte) 2, (byte) 3, 4L), D3.ByteLongPoint.of((byte) 1, (byte) 12, (byte) 3, 4L),
                                    D3.ByteLongPoint.of((byte) 1, (byte) 2, (byte) 13, 4L), D3.ByteLongPoint.of((byte) 1, (byte) 2, (byte) 3, 14L))),
                    new PointEqualityCase(D3.ByteDoublePoint.of((byte) 1, (byte) 2, (byte) 3, 4.0), D3.ByteDoublePoint.of((byte) 1, (byte) 2, (byte) 3, 4.0),
                            D3.ByteDoublePoint.of((byte) 1, (byte) 2, (byte) 3, 4.0),
                            List.of(D3.ByteDoublePoint.of((byte) 11, (byte) 2, (byte) 3, 4.0), D3.ByteDoublePoint.of((byte) 1, (byte) 12, (byte) 3, 4.0),
                                    D3.ByteDoublePoint.of((byte) 1, (byte) 2, (byte) 13, 4.0), D3.ByteDoublePoint.of((byte) 1, (byte) 2, (byte) 3, 14.0))),
                    new PointEqualityCase(D3.ByteObjPoint.of((byte) 1, (byte) 2, (byte) 3, p3a), D3.ByteObjPoint.of((byte) 1, (byte) 2, (byte) 3, p3b),
                            D3.ByteObjPoint.of((byte) 1, (byte) 2, (byte) 3, p3c),
                            List.of(D3.ByteObjPoint.of((byte) 11, (byte) 2, (byte) 3, p3a), D3.ByteObjPoint.of((byte) 1, (byte) 12, (byte) 3, p3a),
                                    D3.ByteObjPoint.of((byte) 1, (byte) 2, (byte) 13, p3a), D3.ByteObjPoint.of((byte) 1, (byte) 2, (byte) 3, "14"))),

                    // D3: Int coordinates
                    new PointEqualityCase(D3.IntBytePoint.of(1, 2, 3, (byte) 4), D3.IntBytePoint.of(1, 2, 3, (byte) 4), D3.IntBytePoint.of(1, 2, 3, (byte) 4),
                            List.of(D3.IntBytePoint.of(11, 2, 3, (byte) 4), D3.IntBytePoint.of(1, 12, 3, (byte) 4), D3.IntBytePoint.of(1, 2, 13, (byte) 4),
                                    D3.IntBytePoint.of(1, 2, 3, (byte) 14))),
                    new PointEqualityCase(D3.IntIntPoint.of(1, 2, 3, 4), D3.IntIntPoint.of(1, 2, 3, 4), D3.IntIntPoint.of(1, 2, 3, 4),
                            List.of(D3.IntIntPoint.of(11, 2, 3, 4), D3.IntIntPoint.of(1, 12, 3, 4), D3.IntIntPoint.of(1, 2, 13, 4),
                                    D3.IntIntPoint.of(1, 2, 3, 14))),
                    new PointEqualityCase(D3.IntLongPoint.of(1, 2, 3, 4L), D3.IntLongPoint.of(1, 2, 3, 4L), D3.IntLongPoint.of(1, 2, 3, 4L),
                            List.of(D3.IntLongPoint.of(11, 2, 3, 4L), D3.IntLongPoint.of(1, 12, 3, 4L), D3.IntLongPoint.of(1, 2, 13, 4L),
                                    D3.IntLongPoint.of(1, 2, 3, 14L))),
                    new PointEqualityCase(D3.IntDoublePoint.of(1, 2, 3, 4.0), D3.IntDoublePoint.of(1, 2, 3, 4.0), D3.IntDoublePoint.of(1, 2, 3, 4.0),
                            List.of(D3.IntDoublePoint.of(11, 2, 3, 4.0), D3.IntDoublePoint.of(1, 12, 3, 4.0), D3.IntDoublePoint.of(1, 2, 13, 4.0),
                                    D3.IntDoublePoint.of(1, 2, 3, 14.0))),
                    new PointEqualityCase(D3.IntObjPoint.of(1, 2, 3, p3a), D3.IntObjPoint.of(1, 2, 3, p3b), D3.IntObjPoint.of(1, 2, 3, p3c),
                            List.of(D3.IntObjPoint.of(11, 2, 3, p3a), D3.IntObjPoint.of(1, 12, 3, p3a), D3.IntObjPoint.of(1, 2, 13, p3a),
                                    D3.IntObjPoint.of(1, 2, 3, "14"))),

                    // D3: Long coordinates
                    new PointEqualityCase(D3.LongBytePoint.of(1L, 2L, 3L, (byte) 4), D3.LongBytePoint.of(1L, 2L, 3L, (byte) 4),
                            D3.LongBytePoint.of(1L, 2L, 3L, (byte) 4),
                            List.of(D3.LongBytePoint.of(11L, 2L, 3L, (byte) 4), D3.LongBytePoint.of(1L, 12L, 3L, (byte) 4),
                                    D3.LongBytePoint.of(1L, 2L, 13L, (byte) 4), D3.LongBytePoint.of(1L, 2L, 3L, (byte) 14))),
                    new PointEqualityCase(D3.LongIntPoint.of(1L, 2L, 3L, 4), D3.LongIntPoint.of(1L, 2L, 3L, 4), D3.LongIntPoint.of(1L, 2L, 3L, 4),
                            List.of(D3.LongIntPoint.of(11L, 2L, 3L, 4), D3.LongIntPoint.of(1L, 12L, 3L, 4), D3.LongIntPoint.of(1L, 2L, 13L, 4),
                                    D3.LongIntPoint.of(1L, 2L, 3L, 14))),
                    new PointEqualityCase(D3.LongLongPoint.of(1L, 2L, 3L, 4L), D3.LongLongPoint.of(1L, 2L, 3L, 4L), D3.LongLongPoint.of(1L, 2L, 3L, 4L),
                            List.of(D3.LongLongPoint.of(11L, 2L, 3L, 4L), D3.LongLongPoint.of(1L, 12L, 3L, 4L), D3.LongLongPoint.of(1L, 2L, 13L, 4L),
                                    D3.LongLongPoint.of(1L, 2L, 3L, 14L))),
                    new PointEqualityCase(D3.LongDoublePoint.of(1L, 2L, 3L, 4.0), D3.LongDoublePoint.of(1L, 2L, 3L, 4.0),
                            D3.LongDoublePoint.of(1L, 2L, 3L, 4.0),
                            List.of(D3.LongDoublePoint.of(11L, 2L, 3L, 4.0), D3.LongDoublePoint.of(1L, 12L, 3L, 4.0), D3.LongDoublePoint.of(1L, 2L, 13L, 4.0),
                                    D3.LongDoublePoint.of(1L, 2L, 3L, 14.0))),
                    new PointEqualityCase(D3.LongObjPoint.of(1L, 2L, 3L, p3a), D3.LongObjPoint.of(1L, 2L, 3L, p3b), D3.LongObjPoint.of(1L, 2L, 3L, p3c),
                            List.of(D3.LongObjPoint.of(11L, 2L, 3L, p3a), D3.LongObjPoint.of(1L, 12L, 3L, p3a), D3.LongObjPoint.of(1L, 2L, 13L, p3a),
                                    D3.LongObjPoint.of(1L, 2L, 3L, "14"))),

                    // D3: Double coordinates
                    new PointEqualityCase(D3.DoubleBytePoint.of(1.0, 2.0, 3.0, (byte) 4), D3.DoubleBytePoint.of(1.0, 2.0, 3.0, (byte) 4),
                            D3.DoubleBytePoint.of(1.0, 2.0, 3.0, (byte) 4),
                            List.of(D3.DoubleBytePoint.of(11.0, 2.0, 3.0, (byte) 4), D3.DoubleBytePoint.of(1.0, 12.0, 3.0, (byte) 4),
                                    D3.DoubleBytePoint.of(1.0, 2.0, 13.0, (byte) 4), D3.DoubleBytePoint.of(1.0, 2.0, 3.0, (byte) 14))),
                    new PointEqualityCase(D3.DoubleIntPoint.of(1.0, 2.0, 3.0, 4), D3.DoubleIntPoint.of(1.0, 2.0, 3.0, 4),
                            D3.DoubleIntPoint.of(1.0, 2.0, 3.0, 4),
                            List.of(D3.DoubleIntPoint.of(11.0, 2.0, 3.0, 4), D3.DoubleIntPoint.of(1.0, 12.0, 3.0, 4), D3.DoubleIntPoint.of(1.0, 2.0, 13.0, 4),
                                    D3.DoubleIntPoint.of(1.0, 2.0, 3.0, 14))),
                    new PointEqualityCase(D3.DoubleLongPoint.of(1.0, 2.0, 3.0, 4L), D3.DoubleLongPoint.of(1.0, 2.0, 3.0, 4L),
                            D3.DoubleLongPoint.of(1.0, 2.0, 3.0, 4L),
                            List.of(D3.DoubleLongPoint.of(11.0, 2.0, 3.0, 4L), D3.DoubleLongPoint.of(1.0, 12.0, 3.0, 4L),
                                    D3.DoubleLongPoint.of(1.0, 2.0, 13.0, 4L), D3.DoubleLongPoint.of(1.0, 2.0, 3.0, 14L))),
                    new PointEqualityCase(D3.DoubleDoublePoint.of(1.0, 2.0, 3.0, 4.0), D3.DoubleDoublePoint.of(1.0, 2.0, 3.0, 4.0),
                            D3.DoubleDoublePoint.of(1.0, 2.0, 3.0, 4.0),
                            List.of(D3.DoubleDoublePoint.of(11.0, 2.0, 3.0, 4.0), D3.DoubleDoublePoint.of(1.0, 12.0, 3.0, 4.0),
                                    D3.DoubleDoublePoint.of(1.0, 2.0, 13.0, 4.0), D3.DoubleDoublePoint.of(1.0, 2.0, 3.0, 14.0))),
                    new PointEqualityCase(D3.DoubleObjPoint.of(1.0, 2.0, 3.0, p3a), D3.DoubleObjPoint.of(1.0, 2.0, 3.0, p3b),
                            D3.DoubleObjPoint.of(1.0, 2.0, 3.0, p3c),
                            List.of(D3.DoubleObjPoint.of(11.0, 2.0, 3.0, p3a), D3.DoubleObjPoint.of(1.0, 12.0, 3.0, p3a),
                                    D3.DoubleObjPoint.of(1.0, 2.0, 13.0, p3a), D3.DoubleObjPoint.of(1.0, 2.0, 3.0, "14"))));
        }

        @ParameterizedTest
        @MethodSource("allPointTypes")
        void equalsIsReflexiveSymmetricTransitiveAndConsistentWithHashCode(final PointEqualityCase testCase) {
            final Record a = testCase.base();
            final Record b = testCase.equalCopy();
            final Record c = testCase.thirdEqualCopy();

            assertTrue(a.equals(a));
            assertTrue(a.equals(b));
            assertTrue(b.equals(a));
            assertTrue(b.equals(c));
            assertTrue(a.equals(c));
            assertEquals(a.equals(b), a.equals(b));

            assertEquals(a.hashCode(), a.hashCode());
            assertEquals(a.hashCode(), b.hashCode());
            assertEquals(b.hashCode(), c.hashCode());
        }

        @ParameterizedTest
        @MethodSource("allPointTypes")
        void equalsRejectsNullAndUnrelatedTypes(final PointEqualityCase testCase) {
            final Record point = testCase.base();

            assertFalse(point.equals(null));
            assertFalse(point.equals("not a point"));
        }

        @ParameterizedTest
        @MethodSource("allPointTypes")
        void changingAnySingleComponentBreaksEqualityAndProducesDistinctKeys(final PointEqualityCase testCase) {
            final Record base = testCase.base();
            final HashSet<Record> set = new HashSet<>();
            final Map<Record, Integer> map = new HashMap<>();

            assertTrue(set.add(base));
            assertNull(map.put(base, 0));

            final List<Record> variants = testCase.singleComponentVariants();
            for (int i = 0; i < variants.size(); i++) {
                final Record variant = variants.get(i);
                assertFalse(base.equals(variant), () -> base + " should not equal " + variant);
                assertFalse(variant.equals(base), () -> variant + " should not equal " + base);
                assertTrue(set.add(variant), () -> "Duplicate key " + variant);
                assertNull(map.put(variant, i + 1));
            }

            assertEquals(1 + variants.size(), set.size());
            assertEquals(0, map.get(testCase.equalCopy()));
            for (int i = 0; i < variants.size(); i++) {
                assertEquals(i + 1, map.get(variants.get(i)));
            }
        }

        @Test
        void allDistinctRecordTypesWithMatchingNominalValuesCompareUnequal() {
            final List<Record> points = List.of(
                    // D2 (20 types)
                    D2.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 3), D2.ByteIntPoint.of((byte) 1, (byte) 2, 3), D2.ByteLongPoint.of((byte) 1, (byte) 2, 3L),
                    D2.ByteDoublePoint.of((byte) 1, (byte) 2, 3.0), D2.ByteObjPoint.of((byte) 1, (byte) 2, 3), D2.IntBytePoint.of(1, 2, (byte) 3),
                    D2.IntIntPoint.of(1, 2, 3), D2.IntLongPoint.of(1, 2, 3L), D2.IntDoublePoint.of(1, 2, 3.0), D2.IntObjPoint.of(1, 2, 3),
                    D2.LongBytePoint.of(1L, 2L, (byte) 3), D2.LongIntPoint.of(1L, 2L, 3), D2.LongLongPoint.of(1L, 2L, 3L), D2.LongDoublePoint.of(1L, 2L, 3.0),
                    D2.LongObjPoint.of(1L, 2L, 3), D2.DoubleBytePoint.of(1.0, 2.0, (byte) 3), D2.DoubleIntPoint.of(1.0, 2.0, 3),
                    D2.DoubleLongPoint.of(1.0, 2.0, 3L), D2.DoubleDoublePoint.of(1.0, 2.0, 3.0), D2.DoubleObjPoint.of(1.0, 2.0, 3),
                    // D3 (20 types)
                    D3.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 3, (byte) 4), D3.ByteIntPoint.of((byte) 1, (byte) 2, (byte) 3, 4),
                    D3.ByteLongPoint.of((byte) 1, (byte) 2, (byte) 3, 4L), D3.ByteDoublePoint.of((byte) 1, (byte) 2, (byte) 3, 4.0),
                    D3.ByteObjPoint.of((byte) 1, (byte) 2, (byte) 3, 4), D3.IntBytePoint.of(1, 2, 3, (byte) 4), D3.IntIntPoint.of(1, 2, 3, 4),
                    D3.IntLongPoint.of(1, 2, 3, 4L), D3.IntDoublePoint.of(1, 2, 3, 4.0), D3.IntObjPoint.of(1, 2, 3, 4),
                    D3.LongBytePoint.of(1L, 2L, 3L, (byte) 4), D3.LongIntPoint.of(1L, 2L, 3L, 4), D3.LongLongPoint.of(1L, 2L, 3L, 4L),
                    D3.LongDoublePoint.of(1L, 2L, 3L, 4.0), D3.LongObjPoint.of(1L, 2L, 3L, 4), D3.DoubleBytePoint.of(1.0, 2.0, 3.0, (byte) 4),
                    D3.DoubleIntPoint.of(1.0, 2.0, 3.0, 4), D3.DoubleLongPoint.of(1.0, 2.0, 3.0, 4L), D3.DoubleDoublePoint.of(1.0, 2.0, 3.0, 4.0),
                    D3.DoubleObjPoint.of(1.0, 2.0, 3.0, 4));

            assertEquals(40, points.size());

            for (int i = 0; i < points.size(); i++) {
                final Record left = points.get(i);
                for (int j = 0; j < points.size(); j++) {
                    final Record right = points.get(j);
                    if (i == j) {
                        assertTrue(left.equals(right));
                    } else {
                        assertFalse(left.equals(right), () -> left.getClass().getName() + " should not equal " + right.getClass().getName());
                    }
                }
            }
        }

        @Test
        void longCoordinatesPreserveAdjacentIdentifiersBeyondDoublePrecision() {
            final long x = 1L << 53;

            assertEquals(D2.DoubleIntPoint.of(x, 0, 7), D2.DoubleIntPoint.of(x + 1, 0, 7));
            assertNotEquals(D2.LongIntPoint.of(x, 0, 7), D2.LongIntPoint.of(x + 1, 0, 7));
            assertEquals(D3.DoubleIntPoint.of(0, 0, -x, 7), D3.DoubleIntPoint.of(0, 0, -x - 1, 7));
            assertNotEquals(D3.LongIntPoint.of(0, 0, -x, 7), D3.LongIntPoint.of(0, 0, -x - 1, 7));
        }
    }

    @Nested
    class DoubleSemanticsTests {

        private record DoubleSlotCase(String name, DoubleFunction<Record> create, ToDoubleFunction<Record> read) {
            @Override
            public String toString() {
                return name;
            }
        }

        private static Stream<DoubleSlotCase> allDoubleSlots() {
            return Stream.of(
                    // D2 (8 double-bearing types)
                    new DoubleSlotCase("D2.ByteDoublePoint.value", v -> D2.ByteDoublePoint.of((byte) 1, (byte) 2, v), r -> ((D2.ByteDoublePoint) r).value()),
                    new DoubleSlotCase("D2.IntDoublePoint.value", v -> D2.IntDoublePoint.of(1, 2, v), r -> ((D2.IntDoublePoint) r).value()),
                    new DoubleSlotCase("D2.LongDoublePoint.value", v -> D2.LongDoublePoint.of(1L, 2L, v), r -> ((D2.LongDoublePoint) r).value()),
                    new DoubleSlotCase("D2.DoubleBytePoint.x", x -> D2.DoubleBytePoint.of(x, 2.0, (byte) 3), r -> ((D2.DoubleBytePoint) r).x()),
                    new DoubleSlotCase("D2.DoubleBytePoint.y", y -> D2.DoubleBytePoint.of(1.0, y, (byte) 3), r -> ((D2.DoubleBytePoint) r).y()),
                    new DoubleSlotCase("D2.DoubleIntPoint.x", x -> D2.DoubleIntPoint.of(x, 2.0, 3), r -> ((D2.DoubleIntPoint) r).x()),
                    new DoubleSlotCase("D2.DoubleIntPoint.y", y -> D2.DoubleIntPoint.of(1.0, y, 3), r -> ((D2.DoubleIntPoint) r).y()),
                    new DoubleSlotCase("D2.DoubleLongPoint.x", x -> D2.DoubleLongPoint.of(x, 2.0, 3L), r -> ((D2.DoubleLongPoint) r).x()),
                    new DoubleSlotCase("D2.DoubleLongPoint.y", y -> D2.DoubleLongPoint.of(1.0, y, 3L), r -> ((D2.DoubleLongPoint) r).y()),
                    new DoubleSlotCase("D2.DoubleDoublePoint.x", x -> D2.DoubleDoublePoint.of(x, 2.0, 3.0), r -> ((D2.DoubleDoublePoint) r).x()),
                    new DoubleSlotCase("D2.DoubleDoublePoint.y", y -> D2.DoubleDoublePoint.of(1.0, y, 3.0), r -> ((D2.DoubleDoublePoint) r).y()),
                    new DoubleSlotCase("D2.DoubleDoublePoint.value", v -> D2.DoubleDoublePoint.of(1.0, 2.0, v), r -> ((D2.DoubleDoublePoint) r).value()),
                    new DoubleSlotCase("D2.DoubleObjPoint.x", x -> D2.DoubleObjPoint.of(x, 2.0, "v"), r -> ((D2.DoubleObjPoint<?>) r).x()),
                    new DoubleSlotCase("D2.DoubleObjPoint.y", y -> D2.DoubleObjPoint.of(1.0, y, "v"), r -> ((D2.DoubleObjPoint<?>) r).y()),

                    // D3 (8 double-bearing types)
                    new DoubleSlotCase("D3.ByteDoublePoint.value", v -> D3.ByteDoublePoint.of((byte) 1, (byte) 2, (byte) 3, v),
                            r -> ((D3.ByteDoublePoint) r).value()),
                    new DoubleSlotCase("D3.IntDoublePoint.value", v -> D3.IntDoublePoint.of(1, 2, 3, v), r -> ((D3.IntDoublePoint) r).value()),
                    new DoubleSlotCase("D3.LongDoublePoint.value", v -> D3.LongDoublePoint.of(1L, 2L, 3L, v), r -> ((D3.LongDoublePoint) r).value()),
                    new DoubleSlotCase("D3.DoubleBytePoint.x", x -> D3.DoubleBytePoint.of(x, 2.0, 3.0, (byte) 4), r -> ((D3.DoubleBytePoint) r).x()),
                    new DoubleSlotCase("D3.DoubleBytePoint.y", y -> D3.DoubleBytePoint.of(1.0, y, 3.0, (byte) 4), r -> ((D3.DoubleBytePoint) r).y()),
                    new DoubleSlotCase("D3.DoubleBytePoint.z", z -> D3.DoubleBytePoint.of(1.0, 2.0, z, (byte) 4), r -> ((D3.DoubleBytePoint) r).z()),
                    new DoubleSlotCase("D3.DoubleIntPoint.x", x -> D3.DoubleIntPoint.of(x, 2.0, 3.0, 4), r -> ((D3.DoubleIntPoint) r).x()),
                    new DoubleSlotCase("D3.DoubleIntPoint.y", y -> D3.DoubleIntPoint.of(1.0, y, 3.0, 4), r -> ((D3.DoubleIntPoint) r).y()),
                    new DoubleSlotCase("D3.DoubleIntPoint.z", z -> D3.DoubleIntPoint.of(1.0, 2.0, z, 4), r -> ((D3.DoubleIntPoint) r).z()),
                    new DoubleSlotCase("D3.DoubleLongPoint.x", x -> D3.DoubleLongPoint.of(x, 2.0, 3.0, 4L), r -> ((D3.DoubleLongPoint) r).x()),
                    new DoubleSlotCase("D3.DoubleLongPoint.y", y -> D3.DoubleLongPoint.of(1.0, y, 3.0, 4L), r -> ((D3.DoubleLongPoint) r).y()),
                    new DoubleSlotCase("D3.DoubleLongPoint.z", z -> D3.DoubleLongPoint.of(1.0, 2.0, z, 4L), r -> ((D3.DoubleLongPoint) r).z()),
                    new DoubleSlotCase("D3.DoubleDoublePoint.x", x -> D3.DoubleDoublePoint.of(x, 2.0, 3.0, 4.0), r -> ((D3.DoubleDoublePoint) r).x()),
                    new DoubleSlotCase("D3.DoubleDoublePoint.y", y -> D3.DoubleDoublePoint.of(1.0, y, 3.0, 4.0), r -> ((D3.DoubleDoublePoint) r).y()),
                    new DoubleSlotCase("D3.DoubleDoublePoint.z", z -> D3.DoubleDoublePoint.of(1.0, 2.0, z, 4.0), r -> ((D3.DoubleDoublePoint) r).z()),
                    new DoubleSlotCase("D3.DoubleDoublePoint.value", v -> D3.DoubleDoublePoint.of(1.0, 2.0, 3.0, v), r -> ((D3.DoubleDoublePoint) r).value()),
                    new DoubleSlotCase("D3.DoubleObjPoint.x", x -> D3.DoubleObjPoint.of(x, 2.0, 3.0, "v"), r -> ((D3.DoubleObjPoint<?>) r).x()),
                    new DoubleSlotCase("D3.DoubleObjPoint.y", y -> D3.DoubleObjPoint.of(1.0, y, 3.0, "v"), r -> ((D3.DoubleObjPoint<?>) r).y()),
                    new DoubleSlotCase("D3.DoubleObjPoint.z", z -> D3.DoubleObjPoint.of(1.0, 2.0, z, "v"), r -> ((D3.DoubleObjPoint<?>) r).z()));
        }

        @ParameterizedTest
        @MethodSource("allDoubleSlots")
        void distinctNaNBitPatternsCompareEqualHashEquallyAndPreserveRawBits(final DoubleSlotCase slot) {
            final long customNanBits = 0xfff8_0000_0000_0042L;
            final double customNan = Double.longBitsToDouble(customNanBits);

            final Record canonical = slot.create().apply(Double.NaN);
            final Record custom = slot.create().apply(customNan);
            final Record finite = slot.create().apply(1.0);

            assertEquals(customNanBits, Double.doubleToRawLongBits(slot.read().applyAsDouble(custom)));
            assertEquals(canonical, custom);
            assertEquals(custom, canonical);
            assertEquals(canonical.hashCode(), custom.hashCode());
            assertNotEquals(custom, finite);
            assertNotEquals(finite, custom);

            final HashSet<Record> keys = new HashSet<>();
            assertTrue(keys.add(custom));
            assertTrue(keys.contains(canonical));
            assertFalse(keys.add(canonical));
            assertEquals(1, keys.size());
        }

        @ParameterizedTest
        @MethodSource("allDoubleSlots")
        void signedZerosCompareUnequalAndRemainDistinctKeys(final DoubleSlotCase slot) {
            final Record positiveZero = slot.create().apply(0.0);
            final Record negativeZero = slot.create().apply(-0.0);

            assertEquals(Double.doubleToRawLongBits(0.0), Double.doubleToRawLongBits(slot.read().applyAsDouble(positiveZero)));
            assertEquals(Double.doubleToRawLongBits(-0.0), Double.doubleToRawLongBits(slot.read().applyAsDouble(negativeZero)));
            assertNotEquals(positiveZero, negativeZero);
            assertNotEquals(negativeZero, positiveZero);

            final HashSet<Record> keys = new HashSet<>();
            assertTrue(keys.add(positiveZero));
            assertTrue(keys.add(negativeZero));
            assertEquals(2, keys.size());

            final Map<Record, String> map = new HashMap<>();
            map.put(positiveZero, "positive");
            assertNull(map.get(negativeZero));
            assertEquals("positive", map.get(positiveZero));
        }

        @ParameterizedTest
        @MethodSource("allDoubleSlots")
        void infinitiesCompareBySign(final DoubleSlotCase slot) {
            final Record positive1 = slot.create().apply(Double.POSITIVE_INFINITY);
            final Record positive2 = slot.create().apply(Double.POSITIVE_INFINITY);
            final Record negative = slot.create().apply(Double.NEGATIVE_INFINITY);

            assertEquals(positive1, positive2);
            assertEquals(positive1.hashCode(), positive2.hashCode());
            assertNotEquals(positive1, negative);
            assertNotEquals(negative, positive1);
        }

        @Test
        void equalNaNsAndNullPayloadsProduceEqualKeys() {
            final double nan = Double.longBitsToDouble(0xfff8_0000_0000_0012L);
            final HashSet<Record> keys = new HashSet<>();
            keys.add(D2.DoubleObjPoint.of(nan, nan, null));
            keys.add(D3.DoubleObjPoint.of(0.0, nan, nan, null));

            assertTrue(keys.contains(D2.DoubleObjPoint.of(Double.NaN, Double.NaN, null)));
            assertTrue(keys.contains(D3.DoubleObjPoint.of(0.0, Double.NaN, Double.NaN, null)));
            assertFalse(keys.contains(D3.DoubleObjPoint.of(-0.0, Double.NaN, Double.NaN, null)));
        }
    }

    @Nested
    class HashDistributionTests {

        @Test
        void packedBytesSpreadAfterHashMapMixesTheHighBitsBackIn() {
            // Hold x and z fixed and vary both high bytes independently, then correlate y with the payload.
            assertGridDistribution(32, 1, (y, value, z) -> D3.ByteBytePoint.of((byte) 0, (byte) (y + 16), (byte) 0, (byte) (value + 16)));
            assertGridDistribution(32, 1, (x, y, z) -> D3.ByteBytePoint.of((byte) x, (byte) y, (byte) 0, (byte) y));
        }

        @Test
        void signedGridsWithConstantPayloadsSpreadAcrossHashes() {
            assertGridDistribution(64, 1, (x, y, z) -> D2.ByteBytePoint.of((byte) x, (byte) y, (byte) 7));
            assertGridDistribution(64, 1, (x, y, z) -> D2.IntIntPoint.of(x, y, 7));
            assertGridDistribution(64, 1, (x, y, z) -> D2.LongLongPoint.of(x, y, 7));
            assertGridDistribution(64, 1, (x, y, z) -> D2.DoubleObjPoint.of(x, y, null));

            assertGridDistribution(40, 40, (x, y, z) -> D3.ByteDoublePoint.of((byte) x, (byte) y, (byte) z, Double.NaN));
            assertGridDistribution(40, 40, (x, y, z) -> D3.IntObjPoint.of(x, y, z, "same"));
            assertGridDistribution(40, 40, (x, y, z) -> D3.LongIntPoint.of(x, y, z, 7));
            assertGridDistribution(40, 40, (x, y, z) -> D3.DoubleDoublePoint.of(x, y, z, -0.0));
        }

        @ParameterizedTest
        @ValueSource(ints = { 16, 17, 23, 24, 26 })
        void highCoordinateBitsDistinguishGridsWithLargePowerOfTwoStrides(final int shift) {
            assertGridDistribution(64, 1, (x, y, z) -> D2.IntIntPoint.of(x << shift, y << shift, 1));
            assertGridDistribution(40, 40, (x, y, z) -> D3.IntIntPoint.of(x << shift, y << shift, z << shift, 1));
        }

        @Test
        void highLongCoordinateBitsSurviveBothMixingSteps() {
            assertGridDistribution(64, 1, (x, y, z) -> D2.LongObjPoint.of((long) x << 48, (long) y << 48, null));
            // The first mixing step cancels the lower copy of each coordinate for this stride.
            // Folding after only that step would leave just 256 distinct hashes.
            final long stride = (1L << 56) + (1L << 23);
            assertGridDistribution(64, 1, (x, y, z) -> D2.LongIntPoint.of((x + 32) * stride, (y + 32) * stride, 1));
        }

        @Test
        void matchingCoordinateHalvesDoNotCancelWhenFolded() {
            // Each coordinate repeats the same 16 bits. Folding them directly leaves
            // only the high byte populated, even after multiplying by the axis primes.
            final int stride = 0x0100_0100;
            assertGridDistribution(64, 1, (x, y, z) -> D2.IntIntPoint.of((x + 32) * stride, (y + 32) * stride, 1));
            assertGridDistribution(40, 40, (x, y, z) -> D3.IntIntPoint.of((x + 20) * stride, (y + 20) * stride, (z + 20) * stride, 1));
        }

        @Test
        void repeatedWordsInLongPayloadsDoNotCancelAtAFixedLocation() {
            // Long.hashCode alone XORs the two copies of each identifier to zero.
            assertGridDistribution(64, 1, (x, y, z) -> {
                final long id = (x + 32) * 64L + y + 32;
                return D2.IntLongPoint.of(0, 0, (id << 32) | id);
            });
        }

        @Test
        void matchingFieldsSpaced33BitsApartSpreadAcrossPayloadBuckets() {
            // After a single mixing step only the top 12 bits vary. At a fixed location
            // these 4096 keys would occupy just 256 of 8192 directly indexed buckets.
            final long stride = (1L << 52) + (1L << 19);
            assertGridDistribution(64, 1, (x, y, z) -> D2.IntLongPoint.of(0, 0, ((x + 32) * 64L + y + 32) * stride));

            // Restrict the exponent field to 0..1023 so all readings are finite.
            assertGridDistribution(32, 1, (x, y, z) -> {
                final long bits = ((x + 16) * 32L + y + 16) * stride;
                return D3.LongDoublePoint.of(0, 0, 0, Double.longBitsToDouble(bits));
            });
        }

        @Test
        void wholeNumberDoubleReadingsAtAFixedLocationSpreadAcrossBuckets() {
            // Integral readings have many trailing zero bits in the significand.
            assertGridDistribution(64, 1, (x, y, z) -> D3.LongDoublePoint.of(0, 0, 0, 64 * x + y));
        }

        @FunctionalInterface
        private interface GridPoint {
            Record at(int x, int y, int z);
        }

        private static void assertGridDistribution(final int width, final int depth, final GridPoint factory) {
            final int size = width * width * depth;
            final HashSet<Integer> hashes = HashSet.newHashSet(size);
            // Use a power-of-two table with room for at least twice the grid size.
            final int mask = (Integer.highestOneBit(size - 1) << 2) - 1;
            final BitSet lowBytes = new BitSet(256);
            final BitSet direct = new BitSet();
            final BitSet spread = new BitSet();

            for (int x = 0; x < width; x++) {
                for (int y = 0; y < width; y++) {
                    for (int z = 0; z < depth; z++) {
                        final int hash = factory.at(x - width / 2, y - width / 2, z - depth / 2).hashCode();
                        hashes.add(hash);
                        lowBytes.set(hash & 0xff);
                        direct.set(hash & mask);
                        spread.set((hash ^ (hash >>> 16)) & mask);
                    }
                }
            }

            // Allow ordinary collisions while catching systematic ones along grid diagonals.
            assertTrue(hashes.size() > size * 0.95, () -> factory.at(0, 0, 0).getClass() + " produced only " + hashes.size() + " hashes");
            // Distinct hashes can still share all their low bits. With this table size,
            // uniform hashes would occupy about 79 buckets per 100 keys. Allow some variation.
            assertTrue(lowBytes.cardinality() >= 192, () -> "Only " + lowBytes.cardinality() + " distinct low bytes");
            assertTrue(direct.cardinality() > size * 0.60, () -> "Only " + direct.cardinality() + " buckets with direct indexing");
            assertTrue(spread.cardinality() > size * 0.60, () -> "Only " + spread.cardinality() + " buckets after HashMap spreading");
        }
    }

    @Nested
    class ObjectPayloadTests {

        @Test
        void differentCoordinatesSkipPayloadComparison() {
            // A point can reject a different location without traversing an expensive payload.
            class Payload {
                @Override
                public boolean equals(final Object obj) {
                    throw new AssertionError("Unexpected payload comparison");
                }

                @Override
                public int hashCode() {
                    return 0;
                }
            }

            final Payload first = new Payload();
            final Payload second = new Payload();
            assertNotEquals(D2.ByteObjPoint.of((byte) 1, (byte) 2, first), D2.ByteObjPoint.of((byte) 1, (byte) 3, second));
            assertNotEquals(D2.IntObjPoint.of(1, 2, first), D2.IntObjPoint.of(1, 3, second));
            assertNotEquals(D2.LongObjPoint.of(1, 2, first), D2.LongObjPoint.of(1, 3, second));
            assertNotEquals(D2.DoubleObjPoint.of(1, -0.0, first), D2.DoubleObjPoint.of(1, 0.0, second));
            assertNotEquals(D3.ByteObjPoint.of((byte) 1, (byte) 2, (byte) 3, first), D3.ByteObjPoint.of((byte) 1, (byte) 2, (byte) 4, second));
            assertNotEquals(D3.IntObjPoint.of(1, 2, 3, first), D3.IntObjPoint.of(1, 2, 4, second));
            assertNotEquals(D3.LongObjPoint.of(1, 2, 3, first), D3.LongObjPoint.of(1, 2, 4, second));
            assertNotEquals(D3.DoubleObjPoint.of(1, 2, -0.0, first), D3.DoubleObjPoint.of(1, 2, 0.0, second));
        }

        private record ObjectPointFactory(String name, Function<String, Record> create) {
            @Override
            public String toString() {
                return name;
            }
        }

        private static Stream<ObjectPointFactory> allObjectPointFactories() {
            return Stream.of(new ObjectPointFactory("D2.ByteObjPoint", v -> D2.ByteObjPoint.of((byte) 1, (byte) 2, v)),
                    new ObjectPointFactory("D2.IntObjPoint", v -> D2.IntObjPoint.of(1, 2, v)),
                    new ObjectPointFactory("D2.LongObjPoint", v -> D2.LongObjPoint.of(1L, 2L, v)),
                    new ObjectPointFactory("D2.DoubleObjPoint", v -> D2.DoubleObjPoint.of(1.0, 2.0, v)),
                    new ObjectPointFactory("D3.ByteObjPoint", v -> D3.ByteObjPoint.of((byte) 1, (byte) 2, (byte) 3, v)),
                    new ObjectPointFactory("D3.IntObjPoint", v -> D3.IntObjPoint.of(1, 2, 3, v)),
                    new ObjectPointFactory("D3.LongObjPoint", v -> D3.LongObjPoint.of(1L, 2L, 3L, v)),
                    new ObjectPointFactory("D3.DoubleObjPoint", v -> D3.DoubleObjPoint.of(1.0, 2.0, 3.0, v)));
        }

        @ParameterizedTest
        @MethodSource("allObjectPointFactories")
        void nullPayloadsCompareEqualHashEquallyAndDifferFromNonNull(final ObjectPointFactory factory) {
            final Record nullPoint1 = factory.create().apply(null);
            final Record nullPoint2 = factory.create().apply(null);
            final Record nonNullPoint = factory.create().apply("payload");

            assertEquals(nullPoint1, nullPoint2);
            assertEquals(nullPoint1.hashCode(), nullPoint2.hashCode());
            assertNotEquals(nullPoint1, nonNullPoint);
            assertNotEquals(nonNullPoint, nullPoint1);

            final HashSet<Record> keys = new HashSet<>();
            assertTrue(keys.add(nullPoint1));
            assertFalse(keys.add(nullPoint2));
            assertTrue(keys.add(nonNullPoint));
            assertEquals(2, keys.size());
        }

        @Test
        void equalityUsesRecordClassAndPayloadRegardlessOfGenericArgument() {
            final D2.IntObjPoint<Number> number = D2.IntObjPoint.of(3, 4, 7);
            final D2.IntObjPoint<Integer> integer = D2.IntObjPoint.of(3, 4, 7);

            assertEquals(number, integer);
            assertEquals(number.hashCode(), integer.hashCode());
            assertNotEquals(number, D2.IntIntPoint.of(3, 4, 7));
            assertNotEquals(number, D2.IntObjPoint.<Number> of(3, 4, 7L));
        }

        @Test
        void arrayPayloadsUseReferenceEquality() {
            final int[] payload = { 1, 2 };
            final D2.IntObjPoint<int[]> point2d = D2.IntObjPoint.of(3, 4, payload);
            final D3.IntObjPoint<int[]> point3d = D3.IntObjPoint.of(3, 4, 5, payload);

            assertSame(payload, point2d.value());
            assertSame(payload, point3d.value());
            assertEquals(point2d, D2.IntObjPoint.of(3, 4, payload));
            assertEquals(point3d, D3.IntObjPoint.of(3, 4, 5, payload));
            assertNotEquals(point2d, D2.IntObjPoint.of(3, 4, payload.clone()));
            assertNotEquals(point3d, D3.IntObjPoint.of(3, 4, 5, payload.clone()));

            final int hash2d = point2d.hashCode();
            final int hash3d = point3d.hashCode();
            payload[0] = 9;
            assertEquals(9, point2d.value()[0]);
            assertEquals(9, point3d.value()[0]);
            assertEquals(hash2d, point2d.hashCode());
            assertEquals(hash3d, point3d.hashCode());
        }

        @Test
        void mutablePayloadContentsAffectEqualityAndHashCode() {
            final List<Integer> payload = new ArrayList<>(List.of(1));
            final D2.IntObjPoint<List<Integer>> point2d = D2.IntObjPoint.of(3, 4, payload);
            final D3.IntObjPoint<List<Integer>> point3d = D3.IntObjPoint.of(3, 4, 5, payload);
            final D2.IntObjPoint<List<Integer>> original2d = D2.IntObjPoint.of(3, 4, List.of(1));
            final D3.IntObjPoint<List<Integer>> original3d = D3.IntObjPoint.of(3, 4, 5, List.of(1));

            assertEquals(original2d, point2d);
            assertEquals(original3d, point3d);
            payload.set(0, 2);

            assertSame(payload, point2d.value());
            assertSame(payload, point3d.value());
            assertNotEquals(original2d, point2d);
            assertNotEquals(original3d, point3d);
            assertEquals(D2.IntObjPoint.of(3, 4, List.of(2)), point2d);
            assertEquals(D3.IntObjPoint.of(3, 4, 5, List.of(2)), point3d);
            assertEquals(D2.IntObjPoint.of(3, 4, List.of(2)).hashCode(), point2d.hashCode());
            assertEquals(D3.IntObjPoint.of(3, 4, 5, List.of(2)).hashCode(), point3d.hashCode());
        }

        @Test
        void distinctValuesWithEqualHashesRemainIndependentKeys() {
            // These two strings have the same specified String.hashCode().
            assertEquals("Aa".hashCode(), "BB".hashCode());
            final Map<D2.IntObjPoint<String>, Integer> map = new HashMap<>();
            map.put(D2.IntObjPoint.of(1, 2, "Aa"), 10);
            map.put(D2.IntObjPoint.of(1, 2, "BB"), 20);
            assertEquals(2, map.size());
            assertEquals(10, map.get(D2.IntObjPoint.of(1, 2, "Aa")));
            assertEquals(20, map.get(D2.IntObjPoint.of(1, 2, "BB")));
        }

        @Test
        void equalCustomPayloadsYieldEqualPointsAndHashes() {
            final class CustomPayload {
                final int value;

                CustomPayload(final int value) {
                    this.value = value;
                }

                @Override
                public boolean equals(final Object obj) {
                    return obj instanceof CustomPayload other && this.value == other.value;
                }

                @Override
                public int hashCode() {
                    return value;
                }
            }

            final D2.IntObjPoint<CustomPayload> point1 = D2.IntObjPoint.of(10, 20, new CustomPayload(42));
            final D2.IntObjPoint<CustomPayload> point2 = D2.IntObjPoint.of(10, 20, new CustomPayload(42));

            assertEquals(point1, point2);
            assertEquals(point1.hashCode(), point2.hashCode());
        }
    }

    @Nested
    class FormattingTests {

        @ParameterizedTest
        @MethodSource("allFormattedPoints")
        void toStringFormatsAllFortyPointTypes(final Record point, final String expected) {
            assertEquals(expected, point.toString());
        }

        private static Stream<Arguments> allFormattedPoints() {
            return Stream.of(
                    // D2 (20 types)
                    Arguments.of(D2.ByteBytePoint.of(Byte.MIN_VALUE, Byte.MAX_VALUE, (byte) 0), "ByteBytePoint[x=-128, y=127, value=0]"),
                    Arguments.of(D2.ByteIntPoint.of((byte) 10, (byte) 20, 999), "ByteIntPoint[x=10, y=20, value=999]"),
                    Arguments.of(D2.ByteLongPoint.of((byte) -1, (byte) -2, -3L), "ByteLongPoint[x=-1, y=-2, value=-3]"),
                    Arguments.of(D2.ByteDoublePoint.of((byte) 10, (byte) 20, 99.99), "ByteDoublePoint[x=10, y=20, value=99.99]"),
                    Arguments.of(D2.ByteObjPoint.of((byte) 1, (byte) 2, null), "ByteObjPoint[x=1, y=2, value=null]"),
                    Arguments.of(D2.IntBytePoint.of(100, 200, (byte) 99), "IntBytePoint[x=100, y=200, value=99]"),
                    Arguments.of(D2.IntIntPoint.of(Integer.MIN_VALUE, Integer.MAX_VALUE, 0), "IntIntPoint[x=-2147483648, y=2147483647, value=0]"),
                    Arguments.of(D2.IntLongPoint.of(100, 200, 999999L), "IntLongPoint[x=100, y=200, value=999999]"),
                    Arguments.of(D2.IntDoublePoint.of(100, 200, 3.14), "IntDoublePoint[x=100, y=200, value=3.14]"),
                    Arguments.of(D2.IntObjPoint.of(10, 20, "test"), "IntObjPoint[x=10, y=20, value=test]"),
                    Arguments.of(D2.LongBytePoint.of(1000L, 2000L, (byte) 99), "LongBytePoint[x=1000, y=2000, value=99]"),
                    Arguments.of(D2.LongIntPoint.of(1000L, 2000L, 999), "LongIntPoint[x=1000, y=2000, value=999]"),
                    Arguments.of(D2.LongLongPoint.of(Long.MIN_VALUE, Long.MAX_VALUE, 0L),
                            "LongLongPoint[x=-9223372036854775808, y=9223372036854775807, value=0]"),
                    Arguments.of(D2.LongDoublePoint.of(1000L, 2000L, 99.99), "LongDoublePoint[x=1000, y=2000, value=99.99]"),
                    Arguments.of(D2.LongObjPoint.of(1000L, 2000L, "test"), "LongObjPoint[x=1000, y=2000, value=test]"),
                    Arguments.of(D2.DoubleBytePoint.of(10.5, 20.5, (byte) 99), "DoubleBytePoint[x=10.5, y=20.5, value=99]"),
                    Arguments.of(D2.DoubleIntPoint.of(1.25, -2.5, Integer.MIN_VALUE), "DoubleIntPoint[x=1.25, y=-2.5, value=-2147483648]"),
                    Arguments.of(D2.DoubleLongPoint.of(0.0, 1.0, Long.MAX_VALUE), "DoubleLongPoint[x=0.0, y=1.0, value=9223372036854775807]"),
                    Arguments.of(D2.DoubleDoublePoint.of(10.5, 20.5, 99.99), "DoubleDoublePoint[x=10.5, y=20.5, value=99.99]"),
                    Arguments.of(D2.DoubleObjPoint.of(10.5, 20.5, "test"), "DoubleObjPoint[x=10.5, y=20.5, value=test]"),

                    // D3 (20 types)
                    Arguments.of(D3.ByteBytePoint.of((byte) 1, (byte) 2, (byte) 3, (byte) 4), "ByteBytePoint[x=1, y=2, z=3, value=4]"),
                    Arguments.of(D3.ByteIntPoint.of((byte) 1, (byte) 2, (byte) 3, 100), "ByteIntPoint[x=1, y=2, z=3, value=100]"),
                    Arguments.of(D3.ByteLongPoint.of((byte) 1, (byte) 2, (byte) 3, 1000L), "ByteLongPoint[x=1, y=2, z=3, value=1000]"),
                    Arguments.of(D3.ByteDoublePoint.of((byte) 1, (byte) 2, (byte) 3, 10.5), "ByteDoublePoint[x=1, y=2, z=3, value=10.5]"),
                    Arguments.of(D3.ByteObjPoint.of((byte) 1, (byte) 2, (byte) 3, "test"), "ByteObjPoint[x=1, y=2, z=3, value=test]"),
                    Arguments.of(D3.IntBytePoint.of(100, 200, 300, (byte) 50), "IntBytePoint[x=100, y=200, z=300, value=50]"),
                    Arguments.of(D3.IntIntPoint.of(10, 20, 30, 40), "IntIntPoint[x=10, y=20, z=30, value=40]"),
                    Arguments.of(D3.IntLongPoint.of(10, 20, 30, 5000L), "IntLongPoint[x=10, y=20, z=30, value=5000]"),
                    Arguments.of(D3.IntDoublePoint.of(10, 20, 30, 40.5), "IntDoublePoint[x=10, y=20, z=30, value=40.5]"),
                    Arguments.of(D3.IntObjPoint.of(10, 20, 30, "test"), "IntObjPoint[x=10, y=20, z=30, value=test]"),
                    Arguments.of(D3.LongBytePoint.of(1000L, 2000L, 3000L, (byte) 100), "LongBytePoint[x=1000, y=2000, z=3000, value=100]"),
                    Arguments.of(D3.LongIntPoint.of(500L, 1000L, 1500L, 250), "LongIntPoint[x=500, y=1000, z=1500, value=250]"),
                    Arguments.of(D3.LongLongPoint.of(1000L, 2000L, 3000L, 4000L), "LongLongPoint[x=1000, y=2000, z=3000, value=4000]"),
                    Arguments.of(D3.LongDoublePoint.of(100L, 200L, 300L, 400.75), "LongDoublePoint[x=100, y=200, z=300, value=400.75]"),
                    Arguments.of(D3.LongObjPoint.of(10L, 20L, 30L, 42), "LongObjPoint[x=10, y=20, z=30, value=42]"),
                    Arguments.of(D3.DoubleBytePoint.of(1.25, 2.5, -3.75, Byte.MAX_VALUE), "DoubleBytePoint[x=1.25, y=2.5, z=-3.75, value=127]"),
                    Arguments.of(D3.DoubleIntPoint.of(1.1, 2.2, 3.3, 400), "DoubleIntPoint[x=1.1, y=2.2, z=3.3, value=400]"),
                    Arguments.of(D3.DoubleLongPoint.of(0.0, 1.0, 2.0, Long.MIN_VALUE), "DoubleLongPoint[x=0.0, y=1.0, z=2.0, value=-9223372036854775808]"),
                    Arguments.of(D3.DoubleDoublePoint.of(1.1, 2.2, 3.3, 4.4), "DoubleDoublePoint[x=1.1, y=2.2, z=3.3, value=4.4]"),
                    Arguments.of(D3.DoubleObjPoint.of(1.5, 2.5, 3.5, "test"), "DoubleObjPoint[x=1.5, y=2.5, z=3.5, value=test]"));
        }

        @ParameterizedTest
        @MethodSource("specialDoubleCoordinatePoints")
        void doubleCoordinateTypesFormatSpecialDoubleValues(final Record point, final String expected) {
            assertEquals(expected, point.toString());
        }

        private static Stream<Arguments> specialDoubleCoordinatePoints() {
            return Stream.of(
                    // D2 (all 5 Double* coordinate types)
                    Arguments.of(D2.DoubleBytePoint.of(-0.0, Double.NaN, Byte.MIN_VALUE), "DoubleBytePoint[x=-0.0, y=NaN, value=-128]"),
                    Arguments.of(D2.DoubleIntPoint.of(Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY, Integer.MAX_VALUE),
                            "DoubleIntPoint[x=-Infinity, y=Infinity, value=2147483647]"),
                    Arguments.of(D2.DoubleLongPoint.of(Double.NaN, -0.0, Long.MIN_VALUE), "DoubleLongPoint[x=NaN, y=-0.0, value=-9223372036854775808]"),
                    Arguments.of(D2.DoubleDoublePoint.of(Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY, -0.0),
                            "DoubleDoublePoint[x=-Infinity, y=Infinity, value=-0.0]"),
                    Arguments.of(D2.DoubleObjPoint.of(Double.POSITIVE_INFINITY, Double.NaN, "label"), "DoubleObjPoint[x=Infinity, y=NaN, value=label]"),

                    // D3 (all 5 Double* coordinate types)
                    Arguments.of(D3.DoubleBytePoint.of(-0.0, Double.NaN, Double.POSITIVE_INFINITY, Byte.MIN_VALUE),
                            "DoubleBytePoint[x=-0.0, y=NaN, z=Infinity, value=-128]"),
                    Arguments.of(D3.DoubleIntPoint.of(0.0, -0.0, Double.NaN, Integer.MAX_VALUE), "DoubleIntPoint[x=0.0, y=-0.0, z=NaN, value=2147483647]"),
                    Arguments.of(D3.DoubleLongPoint.of(Double.NEGATIVE_INFINITY, -0.0, Double.POSITIVE_INFINITY, Long.MAX_VALUE),
                            "DoubleLongPoint[x=-Infinity, y=-0.0, z=Infinity, value=9223372036854775807]"),
                    Arguments.of(D3.DoubleDoublePoint.of(Double.NEGATIVE_INFINITY, Double.NaN, -0.0, Double.POSITIVE_INFINITY),
                            "DoubleDoublePoint[x=-Infinity, y=NaN, z=-0.0, value=Infinity]"),
                    Arguments.of(D3.DoubleObjPoint.of(Double.NaN, Double.NEGATIVE_INFINITY, -0.0, "label"),
                            "DoubleObjPoint[x=NaN, y=-Infinity, z=-0.0, value=label]"));
        }

        @Test
        void doubleCoordinatesKeepRecordFormattingWhenPayloadTextIsNull() {
            final Object payload = new Object() {
                @Override
                public String toString() {
                    return null;
                }
            };

            for (final Object value : new Object[] { null, payload }) {
                assertEquals("DoubleObjPoint[x=1.0, y=2.0, value=null]", D2.DoubleObjPoint.of(1, 2, value).toString());
                assertEquals("DoubleObjPoint[x=1.0, y=2.0, z=3.0, value=null]", D3.DoubleObjPoint.of(1, 2, 3, value).toString());
            }
        }
    }
}
