# Unit-test maintenance plan and results

## Plan

1. Capture a clean full-suite baseline and per-class JaCoCo counters at commit cb03797.
2. Consolidate repeated primitive-tuple membership and equality checks into named parameterized cases. Preserve original input expressions, expected outcomes, and special-value regressions; retain the all-component matrices.
3. Strengthen equality checks for symmetry, transitivity, hash consistency, and different arities. Make failure messages identify the input and component.
4. Move tests into the operation they exercise, align array operation groups, and replace coverage-oriented names and stale implementation-line commentary with behavior descriptions.
5. Extend the layout audit for the new ordering conventions, and document the maintenance rules and old-to-retained case mapping.
6. Run the full suite with fresh coverage and randomized execution order. Require no class-level line or branch coverage loss, passing audit-tool checks, and a clean whitespace diff.

## Results

Completed against baseline commit `cb0379739a085607bc2a544c2d9c84950311f770` on 2026-10-15. Production source and Maven configuration are unchanged.

| Measure | Before | After |
| --- | ---: | ---: |
| Test classes | 22 | 22 |
| Annotated test methods/templates | 5,661 | 5,089 |
| Executed test invocations | 6,345 | 6,515 |
| Failures / errors / skipped | 0 / 0 / 0 | 0 / 0 / 0 |
| Covered production lines | 7,599 / 7,709 (98.57%) | 7,599 / 7,709 (98.57%) |
| Covered production branches | 4,831 / 4,902 (98.55%) | 4,831 / 4,902 (98.55%) |

The consolidation accounts for 608 replaced or removed methods:

| Behavior | Previous methods | Retained templates | Retained cases |
| --- | ---: | ---: | ---: |
| Tuple membership and equality | 573 | 16 | 580 |
| Tuple arity | 22 | 8 | 82 |
| Default constructors and exported arrays | 12 | 8 | 72 |
| Repeated BooleanTuple factory field assertions | 1 | Existing factory template | Existing `3: true, false, true` case |

The 32 consolidated templates retain 734 cases. Four additional floating-point templates contribute 36 invocations, and the eight existing membership matrices now include empty tuples. More invocations with fewer methods reflect broader parameterized behavior checks and less repeated test code.

The [machine-readable mapping](unit-test-maintenance.json) names each previous method and its retained cases or new location. All 608 removals/replacements and 39 moves/renames are accounted for; every target exists. The 16 membership/equality providers were parsed again after editing to verify all 580 input rows, probes, and expected outcomes against the consolidation inventory. Retained methods whose names and owners did not change have unchanged parsed bodies.

### Stronger assertions

- Equality contracts cover every arity, every individual component difference, reflexivity, symmetry, transitivity, equal-value hash consistency, null/unrelated objects, and every other arity in both comparison directions.
- Float and double membership/equality tests exercise NaN with different payloads, positive/negative infinity, and both signed zeros at every position for arities 1 through 9.
- Default-constructor tests verify initial values, separate storage for successive array exports, and isolation after an exported array is mutated.
- High-arity BooleanTuple formatting checks now compare the complete output. Export checks compare every component instead of only array length.

### Organization and maintenance

- Arity groups contain arity checks. Equality, reversing, formatting, and export regressions moved to their corresponding groups; cross-operation checks live in contract groups.
- Three sorting tests moved from flattening to `ArraysMutationTest.MutateViaFlatArrayTests`.
- Array mapping groups now follow `Map`, `MapToObj`, and the same primitive order as conversions. Consolidated tuple groups put contracts and scenarios before local data providers.
- Coverage-oriented method names were replaced with behavior descriptions. Removed 69 stale source-line references and replaced the speculative zip explanation with its actual default-value contract.
- The layout audit now enforces array group order and behavior-oriented names. Two new audit-tool checks cover group ordering, omitted groups, nested fixtures, and unrelated classes.

### Verification

The final clean Maven run passed **6,515 invocations**, with no failures, errors, or skips. Class and method ordering were randomized with seed `20261015`, and the JVM used German locale settings (`de_DE`). The settings were verified in the Surefire XML output.

```powershell
mvn clean test jacoco:report '-Djunit.jupiter.testclass.order.default=org.junit.jupiter.api.ClassOrderer$Random' '-Djunit.jupiter.testmethod.order.default=org.junit.jupiter.api.MethodOrderer$Random' '-Djunit.jupiter.execution.order.random.seed=20261015' '-Duser.language=de' '-Duser.country=DE'
node tools/check-test-layout.js
node --test tools/java-test-tools.test.js
git diff --check
```

All seven audit-tool tests passed. The layout audit reports 22 classes, 5,089 templates, zero exact duplicate groups, and no issues. The whitespace check passed.

Fresh baseline and final JaCoCo reports have identical instruction, line, branch, and method coverage. No coverage regressed in any of the 135 production classes; every instrumented source-line counter is unchanged. Open `target/site/jacoco/index.html` for the generated report.

Coverage remains below 100% because of the previously documented unreachable paths in the sealed tuple base implementations: 110 lines and 71 branches. Their classification is retained in the [coverage analysis](unit-test-coverage.md). This cleanup preserves those measurements without coverage exclusions or artificial access to unreachable implementations.

## Tuple test consolidation on 2026-12-11

After the production review and regression additions, 59 pairs of tests had identical annotations, bodies and enclosing fixtures. Each pair was in the same test group. The retained methods exercise the same input and assertions.

| Removed method names or prefixes | Retained method | Count |
| --- | --- | ---: |
| `create_nullArray` | `fromNull` | 8 |
| `create_emptyArray`, `from_empty` | `fromEmpty` | 8 |
| `create_singleElementArray` | `from_sizeOne` | 2 |
| `arity0_min_`, `tuple0_min_` | `minTuple0ThrowsException` | 7 |
| `arity0_max_`, `tuple0_max_` | `maxTuple0ThrowsException` | 7 |
| `arity0_sum`, `tuple0_sum_values_` | `sumTuple0` | 5 |
| `arity0_average_`, `tuple0_average_` | `averageTuple0ReturnsEmpty` | 7 |
| `arity0_median_`, `tuple0_median_` | `medianTuple0ThrowsException` | 7 |
| `arity0_toString`, `tuple0_toString` and matching duplicates with a factory suffix | `toStringTuple0` | 8 |

The int, long, float and double tuple tests now keep their optimization regressions in `ContractTests`. The layout audit passed for all 26 test classes.

Fresh Maven builds of the same production sources passed 6,723 invocations before consolidation and 6,664 afterward. JaCoCo reported identical counters for every class and source line across both runs. The tests covered all 2,177 methods, 7,758 of 7,759 lines and 4,946 of 4,947 branches. The only uncovered path was the defensive assertion in `ArrayPrinter` for an unexpected primitive array type.

## Array printing and median checks on 2026-12-11

Three additional tests cover indentation selected by the `println` overload, cycles across siblings and rows when traversal storage is reused, and even-arity medians near overflow and underflow. The median tests now compare the tuple results with independently sorted inputs as well as the corresponding `N` methods.

All 6,667 invocations passed in both the standard run and a second run with randomized class and method order, seed `20261211` and locale `de_DE`. JaCoCo recorded 2,179 of 2,179 methods, 7,772 of 7,773 lines and 4,950 of 4,951 branches. The defensive assertion in `ArrayPrinter` remains the sole uncovered path.

## Working-tree verification on 2026-12-11

The review compared all 17 production source files with commit `2616f23`, including the new package-private helpers. The committed suite passed 6,664 invocations on the committed sources. The updated suite covers the public tuple API from a separate package, exact integral means, medians across all arities, array printing, range copying and array operations with shared storage.

The sparse-array regressions exercise more distinct planes than the cache retains. They check that a recycled entry cannot supply a previous plane's length or offset and that each occurrence receives its own flat range. The write-back tests also cover row replacement, an empty plane rewritten as a row and partial writes before a failed array store. The rounding tests use exact binary halfway cases of both signs, including inputs where a 34-digit decimal approximation would give the wrong expected result.

| Clean build | Class and method order seed | Locale | Passed | Failed, errored or skipped |
| --- | ---: | --- | ---: | ---: |
| Java 21.0.11 | 243971 | `tr_TR` | 6,765 | 0 |
| Java 25 | 905112 | `de_DE` | 6,765 | 0 |

Both builds passed Javadoc validation. JaCoCo measured the same coverage in each, with all 144 classes, all 2,220 methods, 7,960 of 7,961 lines and 5,049 of 5,050 branches covered. The only unexecuted path is the defensive assertion after the eight primitive array types in `ArrayPrinter`.

The layout audit passed for 26 test classes and 5,227 annotated methods or templates. The audit tools found no exact duplicates, methods without assertions or public methods without matching test calls. All seven tests of the audit tools passed.

## Shared planes and overflow on 2026-12-12

Three-dimensional counting now saves the first large plane's count when the next plane differs. The regression tests check that the full count survives a short intervening plane, that repeated visits still detect overflow, and that flat operations reject oversized inputs before running the callback. A separate test verifies that copying into the outer array as a row can redirect later writes.

All 6,768 invocations passed with no failures, errors or skips on Java 21.0.11 (`de_DE`, seed `120621`) and Java 25 (`tr_TR`, seed `20261212`). Both JDKs passed Javadoc validation. The clean Java 25 build covered all 2,221 methods, 7,965 of 7,966 lines and 5,051 of 5,052 branches. The only missed path was the defensive assertion in `ArrayPrinter`.

The layout and assertion audits passed for 5,230 methods or templates in 26 test classes. The duplicate and public method audits found no exact duplicates or unmatched public methods.

## Bounded copy-back on 2026-12-12

The regression test runs in a child JVM with `-Xmx110m`. It visits a plane of 16,777,216 rows twice and then three times, with half the slots pointing to one byte array. The two-visit case reproduced the heap failure before the fix. Both cases now complete and preserve the last write. The three-visit case exercises the allocation limit even when a compact copy could be reused.

Additional tests cover empty rows, shared destinations, self-referential planes, array-valued elements in 3D mapping and zipping, custom `CharSequence` formatting and exact mean rounding at both signed `long` boundaries.

All 6,775 invocations passed with no failures, errors or skips on Java 21.0.11 (`de_DE`, seed `211212`) and Java 25 (`tr_TR`, seed `251212`). Both runs passed Javadoc validation. Fresh JaCoCo data for `com.landawn.abacus.util` covered all 2,223 methods, 7,975 of 7,976 lines and 5,067 of 5,068 branches. Only the defensive assertion in `ArrayPrinter` remained uncovered.

All four audits passed for 5,236 test methods or templates in 26 test classes. All seven tests of the audit tools passed.
