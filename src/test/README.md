# Unit tests

Run `mvn test`. The [suite comparison](../../report/unit-test-reorganization.md) used JDK 25 with the configured Java 21 release. Maven discovers `*Test.java` classes directly, excludes `slow-test`, and fails on test failures or an empty suite. `AbacusExtraTestSuite` is an optional IDE entry point for the same utility tests.

For a focused run, use `mvn -Dtest=IntTupleTest test`. Quote the argument when selecting several classes in PowerShell: `mvn '-Dtest=IntTupleTest,ArraysShapeTest' test`.

For a fresh coverage report, use `mvn clean test jacoco:report`. Open `target/site/jacoco/index.html`; machine-readable results are in `target/site/jacoco/jacoco.xml`. A repeated run without cleaning can append to `target/jacoco.exec`, so do not use accumulated results to prove that removed tests preserve coverage. The JaCoCo agent uses its own `jacocoArgLine` property alongside the existing Surefire JVM options.

## Ownership

All utility tests live in `java/com/landawn/abacus/util` relative to this directory.

| Unit or behavior | Test class |
| --- | --- |
| Array element counts and individual row-length operations | `ArraysStructureTest` |
| Shared minimum and maximum row-length rules | `ArraysRowLengthContractTest` |
| Array mapping and primitive conversions | `ArraysMappingTest`, `ArraysConversionTest` |
| Array shape, flattening, and reshaping | `ArraysShapeTest` |
| Array mutation and callbacks | `ArraysMutationTest` |
| Array zip overloads | `ArraysZipTest` |
| Array printing and direct formatting | `ArraysPrintlnTest`, `ArrayPrinterTest` |
| Runtime component types and shared empty storage | `ArraysResultTypeContractTest`, `ArraysEmptyResultContractTest` |
| Repeated plane scans, caching and copy-back | `ArraysPlaneReuseContractTest` |
| Composition, callback validation and size limits across operations | `ArraysContractTest` |
| Immutable int arrays, including regressions | `ImmutableIntArrayTest` |
| Exact mean rounding at integer and floating-point boundaries | `IntegralMeanTest` |
| Integer and floating-point median selection and midpoints | `IntegralMedianTest`, `FloatingMedianTest` |
| Each primitive tuple implementation | `BooleanTupleTest` through `DoubleTupleTest` |
| Whole-tuple operations and sealed hierarchy | `PrimitiveTupleTest` |
| Shared factories, median signatures, unpacked callbacks, exports and value semantics | `TupleFamilyContractTest` |
| Tuple access from a separate package and array factory return types | `api/PrimitiveTupleApiTest` |
| Contracts spanning numeric or small tuple families | `NumericTupleContractTest`, `SmallTupleContractTest` |
| Aggregates and traversal through tuple base types | `TupleBaseAggregateTest` |
| Individual point records by dimension and type | `PointsTest` |
| Point factories, equality, object payloads, hashes and formatting across records | `PointsContractTest` |
| Public functional-interface null validation | `FunctionalInterfaceNullValidationTest` |

Keep regressions with the unit or contract they protect. Do not create another dated, review, or performance file for ordinary functional assertions. Cache isolation and defensive-copy checks belong in the normal unit suite. Reserve `slow-test` for tests with a concrete reason to exclude them from the default run.

`ArraysMutationTest.MutateViaFlatArrayTests.consecutivePlaneCopyBackFitsInABoundedHeap` launches a child JVM from the active JDK with `-Xmx110m`. It checks two and three visits to the same large sparse plane. The separate heap makes an oversized temporary allocation fail reproducibly without limiting the rest of the suite.

`ArrayTestSupport` contains shared array fixtures, deterministic input generation and a UTF-8 output capture helper. Hold the JUnit `SYSTEM_OUT` resource lock when capturing output. Other tests that print can use a read lock to avoid interference. Keep helpers local unless multiple test classes use them. `CodeHelper.main` and `Maven.main` are manual maintenance utilities. Running them can rewrite production sources or local packaging files.

Cross-overload array tests use shared reflection fixtures to select the public primitive overloads. Keep expected values independent of the library under test; the zip matrix checks callback arguments and traversal order as well as output shape. Its shape oracle and case provider stay local to `ArraysZipTest`.

## Layout and names

Use package-private JUnit Jupiter test classes and methods, explicit static assertion imports, and `@Nested` groups ending in `Tests`. Name the operation, scenario, and expected behavior when that makes the failure easier to identify. Omit the redundant `test` prefix, dated tags, and names describing only a coverage goal.

Tuple groups use this shared source order, omitting groups that do not apply:

1. `Of`, `From`, `Arity`, `Elements`.
2. `Min`, `Max`, `Sum`, `Average`, `Median`, `LowerMedian`.
3. `Reversed`, `Contains`, `ToArray`, `ToList`, `ForEach`, `Stream`.
4. `Accept`, `Map`, `Filter`, `ToOptional`.
5. `HashCode`, `Equals`, `ToString`, `TypeHierarchy`, `Contract`.

Array groups follow their operation families:

- Structure: `TotalElementCount`, `MinRowLength`, `MaxRowLength`.
- Mapping: `Map`, `MapToObj`, then primitive targets in `Boolean`, `Char`, `Byte`, `Short`, `Int`, `Long`, `Float`, `Double` order. Conversions use the same primitive order.
- Shape: `Reshape`, `Flatten`. Mutation: `UpdateAll`, `ReplaceIf`, `MutateViaFlatArray`.
- Cross-operation contracts follow the operation groups. Zip and printing each have their own unit file.

Point groups follow dimension and coordinate/payload type. Keep related scenarios adjacent, with arities in ascending order where applicable. Within consolidated tuple groups, put the all-arity contract first, retained input cases next, special-value cases and specific regressions after those, and data providers last. Source order is for navigation; tests must pass independently of execution order. Use descriptive fixture groups, such as `RoundingTests`, when a regression needs its own helper scope.

Group by the operation actually asserted. For example, sorting through `mutateViaFlatArray` belongs with mutation; an equality regression belongs with equality even if it targets a large arity. Keep each input table beside its test, give every row a useful display name, and preserve explicit expected outcomes when consolidating differently named tests.

## Assertions and consolidation

- Parameterize scenarios that share the same behavior and oracle. Preserve distinct inputs, types, arities, floating-point edge cases, invalid arguments, aliasing, and callback contracts. Factory cases check all fields, arity, and exported order where applicable.
- Prefer exact expected values or arrays. A non-null result or substring alone does not establish formatting, element order, or completeness. Multidimensional printing uses `\n` and documented indentation.
- For reflexivity, use `assertTrue(value.equals(value))`; `assertEquals(value, value)` can succeed through JUnit's identity shortcut.
- Equality checks should exercise both comparison directions, transitivity, different arities, and equal-value hash consistency. For floating-point tuples, preserve NaN payload, infinity, and signed-zero cases. Export tests should mutate a returned array and verify that the tuple and other exports remain unchanged.
- Use fixed random seeds and explicit locales for expected formatted values. Clean up streams, executors, and other resources in the test that owns them.
- Keep type-specific overload coverage even when test text looks similar. Remove a scenario only after reviewing its input, fixture, operation, and assertions against a named retained test or parameterized case. Record removals when doing a broad consolidation.
- Compare a fresh full-suite coverage report before and after removals. Coverage is a guard against losing exercised paths; it does not establish assertion quality by itself.

Run `node tools/check-test-layout.js` and `node --test tools/java-test-tools.test.js` from the repository root. The layout check enforces discovery names, tuple and array group order, package-private methods, assertion style, and duplicate review. See [the audit tools](../../tools/README.md) for deeper review commands and their limitations.

The [suite comparison](../../report/unit-test-reorganization.md) records the latest count and coverage changes. The [earlier consolidation](../../report/unit-test-maintenance.md) and [coverage report](../../report/unit-test-coverage.md) describe previous versions. Use fresh production classes and execution data for each comparison. JaCoCo also counts stale classes left under `target/classes`.
