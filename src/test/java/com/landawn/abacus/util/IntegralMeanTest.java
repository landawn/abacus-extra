package com.landawn.abacus.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.junit.jupiter.api.Test;

class IntegralMeanTest {

    @Test
    void pairMeanKeepsHalfUnitsAcrossOverflowAndRoundingBoundaries() {
        // At 2^62 consecutive doubles are 1024 apart. An extra half-unit breaks a tie
        // even when the sum no longer fits in a signed long.
        final long base = 1L << 62;
        for (final long first : new long[] { Long.MIN_VALUE, -base, -1, 0, 1, base, Long.MAX_VALUE }) {
            for (final long center : new long[] { Long.MIN_VALUE + 2, -base - 3072, -base - 1024, -base, base, base + 1024, base + 3072, Long.MAX_VALUE - 2 }) {
                for (int delta = -2; delta <= 2; delta++) {
                    final long second = center + delta;
                    final double expected = BigDecimal.valueOf(first).add(BigDecimal.valueOf(second)).divide(BigDecimal.TWO).doubleValue();
                    assertEquals(expected, IntegralMean.ofPair(first, second), () -> "mean of " + first + " and " + second);
                    assertEquals(expected, IntegralMean.ofPair(second, first));
                }
            }
        }
    }

    @Test
    @SuppressWarnings("deprecation")
    void splitTotalsCrossBothLongBoundariesAfterPrefixOverflow() {
        for (int count = 3; count <= 9; count++) {
            for (final long endpoint : new long[] { Long.MIN_VALUE, Long.MAX_VALUE }) {
                for (int delta = -1; delta <= 1; delta++) {
                    // Force the first addition out of range. Cancellation then leaves
                    // the exact total one below, at, or one above the signed boundary.
                    final long[] values = new long[count];
                    values[0] = endpoint;
                    values[1] = endpoint < 0 ? -2 : 2;
                    values[2] = delta - values[1];

                    long high = 0;
                    for (final long value : values) {
                        high += value >> 4;
                    }

                    final BigDecimal total = BigDecimal.valueOf(endpoint).add(BigDecimal.valueOf(delta));
                    final double expected = total.divide(BigDecimal.valueOf(count), 64, RoundingMode.HALF_EVEN).doubleValue();
                    final String description = total + " / " + count;
                    assertEquals(expected, IntegralMean.ofTuple(total.longValue(), high, count), description);
                    assertEquals(expected, LongTuple.from(values).average().getAsDouble(), description);
                }
            }
        }
    }

    @Test
    @SuppressWarnings("deprecation")
    void tupleMeanRecoversEveryCarryAfterRepeatedWraps() {
        // Just below 2^63, adjacent doubles are 1024 apart. A one-unit change to
        // the exact total moves the mean to one side of a rounding tie.
        final long midpoint = Long.MAX_VALUE - 4095L + 512L;
        for (final long center : new long[] { midpoint, -midpoint }) {
            for (int count = 3; count <= 9; count++) {
                for (int carry = 0; carry < count; carry++) {
                    final long[] values = new long[count];
                    // Each decremented value has a remainder of 15 modulo 16.
                    // Compensating in the last element preserves the exact mean.
                    java.util.Arrays.fill(values, center);
                    java.util.Arrays.fill(values, 0, carry, center - 1);
                    for (int delta = -1; delta <= 1; delta++) {
                        values[count - 1] = center + carry + delta;
                        final BigDecimal offset = BigDecimal.valueOf(delta).divide(BigDecimal.valueOf(count), 64, RoundingMode.HALF_EVEN);
                        final BigDecimal mean = BigDecimal.valueOf(center).add(offset);
                        assertEquals(mean.doubleValue(), LongTuple.from(values).average().getAsDouble(), () -> java.util.Arrays.toString(values));
                    }
                }
            }
        }
    }

    @Test
    void roundsBothSignsOfMidpointsToEven() {
        // At 2^30 the spacing is 2^-22. These counts exercise both a power of two
        // and a divisor that requires rounding the quotient after division.
        for (final int sign : new int[] { 1, -1 }) {
            final double base = sign * (1 << 30);
            final double step = sign * Math.ulp(base);
            for (final int factor : new int[] { 1, 3 }) {
                final int count = factor << 23;
                final long total = sign * factor * (1L << 53);
                final int halfStep = sign * factor;
                assertEquals(base, IntegralMean.of(total + halfStep, count));
                assertEquals(base + step, IntegralMean.of(total + 2 * halfStep, count));
                assertEquals(base + 2 * step, IntegralMean.of(total + 3 * halfStep, count));
            }
        }
    }

    @Test
    void exactHalfwayValuesWithLargeDivisorsRoundOnlyOnce() {
        // Rounding these decimal quotients to 34 significant digits first would break the
        // ties in opposite directions. Both quotients are exact binary midpoints.
        for (final int sign : new int[] { 1, -1 }) {
            final long evenLower = sign * ((1L << 53) + 1);
            final long evenUpper = sign * 3 * ((1L << 53) + 3);
            assertEquals(sign * 0x1.0p23, IntegralMean.of(evenLower, 1 << 30));
            assertEquals(sign * 0x1.0000000000002p24, IntegralMean.of(evenUpper, 3 << 29));
            check(evenLower, 1 << 30);
            check(evenUpper, 3 << 29);
        }
    }

    @Test
    void fractionalRemainderBreaksAnApparentTieAboveTheExactIntegerRange() {
        // At 2^54 adjacent doubles are four units apart. Division by three leaves
        // a remainder just below or above the half-way point of the same interval.
        final long base = 1L << 54;
        for (final int sign : new int[] { 1, -1 }) {
            assertEquals(sign * (double) base, IntegralMean.of(sign * (3 * base + 5), 3));
            assertEquals(sign * (double) base, IntegralMean.of(sign * (3 * base + 6), 3));
            assertEquals(sign * (double) (base + 4), IntegralMean.of(sign * (3 * base + 7), 3));
        }
    }

    @Test
    void maximumShiftAndRemainderKeepTheLastRoundingBit() {
        // With 23 whole bits the remainder is shifted by 32. A deficit of 1 / (2^31 - 1)
        // is just over half an ulp here, so discarding it or rounding the total first loses a bit.
        final int count = Integer.MAX_VALUE;
        final long whole = (1L << 22) + 1;
        final long total = whole * count;
        for (final int sign : new int[] { 1, -1 }) {
            assertEquals(sign * Math.nextDown((double) whole), IntegralMean.of(sign * (total - 1), count));
            assertEquals(sign * (double) whole, IntegralMean.of(sign * total, count));
            assertEquals(sign * Math.nextUp((double) whole), IntegralMean.of(sign * (total + 1), count));
        }
    }

    @Test
    void coversLongExtremesAndLargeDivisorsWithoutAllocatingLargeArrays() {
        for (final int count : new int[] { 1, 2, 3, 5, 6, 7, 9, 6_000_001, 1 << 30, (1 << 30) + 1, 3 << 29, Integer.MAX_VALUE }) {
            check(Long.MIN_VALUE, count);
            check(Long.MAX_VALUE, count);
            check(0L, count);

            for (int bit = 53; bit <= 62; bit++) {
                for (int offset = -3; offset <= 3; offset++) {
                    final long total = (1L << bit) + offset;
                    check(total, count);
                    check(-total, count);
                }
            }
        }
    }

    @Test
    void ofTupleHandlesExactAndInexactOverflowTotalsAcrossAllTailRemainders() {
        // Exercises both tail == 0 (exact divisible and non-divisible) and tail != 0 branches when total overflows long.
        for (int count = 3; count <= 9; count++) {
            final int divisor = count;
            for (final long sign : new long[] { 1L, -1L }) {
                final long scaledBase = sign * ((Long.MAX_VALUE >> 4) + 17L);
                for (int tail = 0; tail < 16; tail++) {
                    final BigDecimal total = BigDecimal.valueOf(scaledBase).multiply(BigDecimal.valueOf(16)).add(BigDecimal.valueOf(tail));
                    final double expected = total.divide(BigDecimal.valueOf(divisor), 64, RoundingMode.HALF_EVEN).doubleValue();
                    assertEquals(expected, IntegralMean.ofTuple(total.longValue(), scaledBase, divisor), () -> total + " / " + divisor);
                }
            }
        }
    }

    private static void check(final long total, final int count) {
        // Any exact halfway quotient reduces to a power-of-two denominator at most 2^30.
        // Retain all its fractional digits and ample guard digits for nonterminating quotients.
        final double expected = BigDecimal.valueOf(total).divide(BigDecimal.valueOf(count), 64, RoundingMode.HALF_EVEN).doubleValue();
        assertEquals(expected, IntegralMean.of(total, count), () -> total + " / " + count);
    }
}
