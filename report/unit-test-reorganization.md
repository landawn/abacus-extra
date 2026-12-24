# Unit test reorganization

The starting point was the clean working tree at `de78d6901e9192fe398f23a585756ad200d5bb84`. Both full runs used Maven 3.9.16, Oracle JDK 25, the configured Java 21 release and JaCoCo 0.8.16. Each ran `mvn -B clean test jacoco:report` in an independent copy of `pom.xml` and `src`. This kept local build outputs intact and prevented accumulated coverage. The final Java sources and POM matched the verified copy byte for byte.

Maven still discovers `**/*Test.java`. The IDE suite still selects Jupiter tests under `com.landawn.abacus.util`. Both exclude `slow-test`. The suite, manual maintenance programs, production sources and build configuration are unchanged. This checkout had no dated review files. The review found misplaced tests inside broad groups and operation-specific files.

## Results

| Measure | Before | After | Change |
| --- | ---: | ---: | ---: |
| Discovered test classes | 27 | 34 | +7 |
| Ordinary test methods | 5,176 | 3,112 | −2,064 |
| Parameterized templates | 153 | 527 | +374 |
| All annotated methods and templates | 5,329 | 3,639 | −1,690 |
| Executed invocations | 6,958 | 7,255 | +297 |
| Failures / errors / skipped | 0 / 0 / 0 | 0 / 0 / 0 | 0 |

JUnit counts each parameterized row separately. The 396 public callback parameters alone went from one loop to 396 reported cases. Each case checks the exact argument name in the exception and repeats the call with null arrays when applicable. The provider still checks that it found all 396 parameters.

| Area | Before | After | Change | Main reason |
| --- | ---: | ---: | ---: | --- |
| Arrays and printing | 2,223 | 2,175 | −48 | Shared fixtures and repeated input cases, with separate reporting of typed rows |
| Eight concrete tuple families | 3,689 | 3,514 | −175 | Matching cases now share parameterized rows |
| Shared tuple tests | 314 | 358 | +44 | Separate families, arities, aggregate errors, streams and formatting cases |
| Public tuple API from another package | 3 | 10 | +7 | One factory signature check per permitted family |
| Numeric helpers | 20 | 35 | +15 | Midpoints, signs and arities reported separately, tuple-only tests moved to shared contracts |
| Point records and shared point contracts | 546 | 606 | +60 | Per-record invocations and distinct formatting inputs |
| Immutable int arrays | 162 | 161 | −1 | Three additional independent checks and four repeated checks combined |
| Public callback validation | 1 | 396 | +395 | One invocation per functional parameter |

### Arrays

- `ArrayPrinterTest` owns direct formatting and buffer-limit checks. `ArraysPrintlnTest` checks public overloads, returned strings and console output. The shared UTF-8 capture helper restores the original stream in a `finally` block. Tests using standard output coordinate through JUnit resource locks.
- `ArraysRowLengthContractTest`, `ArraysEmptyResultContractTest`, `ArraysResultTypeContractTest` and `ArraysPlaneReuseContractTest` own cross-operation rules. `ArraysContractTest` retains composition, callback and size-limit checks. The 110 MiB child JVM for repeated sparse planes remains under `ArraysMutationTest`.
- Mapping combined 33 matching cases, structure combined nine and mutation reduced its count by four after separating mixed checks. Mapping preserves different functions even for empty or null inputs. The zip tests separated two scenarios from a combined method and combined three duplicates, a net change of −1 before moves between files. The ragged zip matrix still checks callback arguments, traversal order, defaults and unmodified inputs.
- Conversion added two invocations overall. Two grouped runtime-type checks now run as 31 typed rows. Twenty-five repeated inputs and two repeated null-input checks share matching rows. Each row calls the typed overload directly and checks the entire array and runtime class. Shared-empty identities, signed-zero bits and rounding thresholds have dedicated assertions.
- Shape added two invocations overall. Eight primitive overflow cases replaced one loop, three mixed checks were split, and 69 flattening methods became 61 distinct inputs. Equal values in different shapes, including null rows, empty planes and ragged tails, remain separate. Identity, aliasing, isolation, and large sparse cases remain independent.
- Direct formatting and printing together reduced the count by five before moves between files. Eleven repeated null or empty calls were combined. Separating buffer lengths and character printing added three cases. Moving repeated formatting checks into exact-output tables added two net cases. One new regression checks both empty and null leading planes before populated rows.

### Tuples, points and immutable arrays

- `PrimitiveTupleTest` follows the base API. `TupleFamilyContractTest` groups shared factories, aggregate signatures and errors, unpacked callbacks, defensive exports, equality and text. Numeric and small-tuple tests keep the typed permutation, overflow, precision and stream checks. For example, the three examples from `map_returnsMappedValue` remain in `mapComputesTheDistanceOfAnIntPoint`, `mapFormatsRgbComponentsAsHex` and `mapComputesAreaFromDoubleDimensions`. The duplicate division-by-zero check remains in `mapPropagatesDivisionByZero`.
- Across the eight concrete suites, 1,089 ordinary tests were consolidated into 124 new templates and existing cases. Net reductions were 13 for Boolean factories, 36 for array factories, 52 for reversal, 25 for hashing, 16 for formatting, five each for minimum and maximum, 15 for sums, five for averages and three for lower medians. The factory tables retain the concrete overloads, arities, fields and oversized inputs. Floating-point tolerance, signed-zero, NaN, checked-failure and stream-isolation tests remain distinct.
- `PointsTest` follows the production records by dimension and type. `PointsContractTest` owns cross-record behavior. Five grouped checks became 76 invocations, four more formatting inputs became independent, and ten repeated formatting inputs plus five other matching checks were consolidated.
- The four repeated immutable-array checks remain in `getReflectsChangesToTheFirstElement`, `findsTheMiddleValueAndRejectsMissingValuesInPopulatedAndEmptyArrays`, `sumsEveryValue` and `copiesHalfOpenRangesIncludingPrefixAndEmptyRange`. Concurrent readers, snapshots, unsafe wrapping, failed ranges and overflow remain covered.

## Production coverage

| JaCoCo counter | Before | After |
| --- | ---: | ---: |
| Classes | 145 / 145 | 145 / 145 |
| Methods | 2,324 / 2,324 | 2,324 / 2,324 |
| Lines | 8,482 / 8,483 | 8,482 / 8,483 |
| Branches | 5,410 / 5,413 | 5,411 / 5,413 |
| Instructions | 51,477 / 51,482 | 51,477 / 51,482 |
| Complexity | 5,077 / 5,080 | 5,078 / 5,080 |

The XML comparison checked all 10,958 class, method and source-line entries. Only [ArrayPrinter.format3D](../src/main/java/com/landawn/abacus/util/ArrayPrinter.java#L63), its class and line 63 changed. The new first-plane regression exercises the remaining branch there. Comparing matching production class IDs in the fresh execution data found no previously hit probe lost.

The remaining misses are [the extreme buffer growth guard](../src/main/java/com/landawn/abacus/util/ArrayPrinter.java#L121) and [the defensive default in the primitive array switch](../src/main/java/com/landawn/abacus/util/ArrayPrinter.java#L337), including its [assertion](../src/main/java/com/landawn/abacus/util/ArrayPrinter.java#L402). Exercising the guard would involve a very large allocation. The normal printing paths route object arrays separately from primitive rows.

## Independent verification

A second run through the IDE suite passed all 7,255 invocations with the same class and test identifiers as direct discovery. It used randomized class and method ordering, concurrent execution with two workers and a German locale. The following command reproduces the settings in PowerShell.

```powershell
mvn '-Dtest=AbacusExtraTestSuite' `
    '-Djunit.jupiter.testmethod.order.default=org.junit.jupiter.api.MethodOrderer$Random' `
    '-Djunit.jupiter.testclass.order.default=org.junit.jupiter.api.ClassOrderer$Random' `
    '-Djunit.jupiter.execution.order.random.seed=20261224' `
    '-Djunit.jupiter.execution.parallel.enabled=true' `
    '-Djunit.jupiter.execution.parallel.mode.default=concurrent' `
    '-Djunit.jupiter.execution.parallel.config.strategy=fixed' `
    '-Djunit.jupiter.execution.parallel.config.fixed.parallelism=2' `
    '-Duser.language=de' '-Duser.country=DE' test
```

The seven [audit-tool tests](../tools/README.md) passed. The layout, assertion and duplicate scans reported no violations. The public-method scan found a call candidate for every public method it indexed. The scans cannot establish semantic equivalence or prove that every overload has every possible failure case. See the [ownership guide](../src/test/README.md) for future changes.
