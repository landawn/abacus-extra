## 3.9.5
* Improvements and bug fixes
* Clarify Javadoc for `double`-to-`float` array conversion limits, `null` default values in `Arrays.ff`/`Arrays.fff` `zip`, and `FloatTuple.sum()` overflow.
* Document that the object-array `map`/`mapToX` methods in `Arrays.f`/`ff`/`fff` also call the mapper for `null` elements.

## 3.9.4
* Improvements and bug fixes

## 3.9.3
* Improvements and bug fixes

## 3.9.2
* Improvements and bug fixes

## 3.9.1
* Improvements and bug fixes

## 3.9.0
* Improvements and bug fixes
* `Arrays.println(Object[])` no longer throws `StackOverflowError` for an array that contains itself; cycles print as `[...]`, matching the 2D/3D overloads. Non-array elements, including collections, now print with their own `toString()`, so arrays nested inside a collection are no longer expanded.
* `DoubleTuple.sum()` and `average()` keep a single-signed infinity when the finite elements overflow toward the opposite sign: `DoubleTuple.of(Double.MAX_VALUE, Double.MAX_VALUE, Double.NEGATIVE_INFINITY).sum()` is now `-Infinity` instead of `NaN`, and `average()` likewise. This differs from `N.sum`/`N.average` and `DoubleStream.sum()`/`average()`.

## 3.8.12
* Improvements and bug fixes

## 3.8.11
* Improvements and bug fixes

## 3.8.10
* Improvements and bug fixes

## 3.8.9
* Improvements and bug fixes

## 3.8.8
* Improvements and bug fixes

## 3.8.7
* Naming convention improvements
* Improvements and bug fixes
* Rename primitive tuple `reverse()` to `reversed()`.

## 3.8.6
* Naming convention improvements
* Improvements and bug fixes

## 3.8.5
* Naming convention improvements
* Improvements and bug fixes

## 3.8.4
* Naming convention improvements
* Improvements and bug fixes

## 3.8.3
* Naming convention improvements
* Improvements and bug fixes

## 3.8.2
* Naming convention improvements
* Improvements and bug fixes

## 3.8.1
* Naming convention improvements
* Improvements and bug fixes

## 3.8.0
* Naming convention improvements
* Improvements and bug fixes

## 3.7.10
* Naming convention improvements
* Improvements and bug fixes

## 3.7.9
* Naming convention improvements
* Improvements and bug fixes

## 3.7.8
* Naming convention improvements
* Improvements and bug fixes

## 3.7.7
* Naming convention improvements
* Improvements and bug fixes

## 3.7.6
* Naming convention improvements
* Improvements and bug fixes

## 3.7.3
* Naming convention improvements
* Improvements and bug fixes

## 3.7.2
* change <groupId>com.landawn</groupId> to <groupId>com.landawn.abacus</groupId>
* Naming convention improvements
* Improvements and bug fixes

## 3.7.1
* Naming convention improvements
* Improvements and bug fixes

## 3.7.0
* Naming convention improvements
* Improvements and bug fixes

## 3.6.10
* Naming convention improvements
* Improvements and bug fixes

## 3.6.9
* Naming convention improvements
* Improvements and bug fixes

## 3.6.8
* Naming convention improvements
* Improvements and bug fixes

## 3.6.7
* Naming convention improvements
* Improvements and bug fixes

## 3.6.6
* Move matrix related classes to a new project: abacus-matrix
* Naming convention improvements
* Improvements and bug fixes

## 3.6.5
* Naming convention improvements
* Improvements and bug fixes

## 3.6.4
* Naming convention improvements
* Improvements and bug fixes

## 3.6.3
* Naming convention improvements
* Improvements and bug fixes

## 3.6.2
* Naming convention improvements
* Improvements and bug fixes

## 3.6.1
* Naming convention improvements
* Improvements and bug fixes

## 3.6.0
* Naming convention improvements
* Improvements and bug fixes

## 3.3.1
* Naming convention improvements
* Improvements and bug fixes

## 3.3.0
* Naming convention improvements
* Improvements and bug fixes

### 3.1.2
* Improvements and bug fixes

### 3.1.1
* Improvements and bug fixes

### 3.1.0

* Improvements and bug fixes

### 3.0.2

* Improve javadoc and add unit tests

### 3.0.1

* Improve javadoc and add unit tests

### 3.0.0

* Improve javadoc and add unit tests

### 2.26.8

* Improve javadoc and add unit tests
* Convert *Point classes to Records.

### 2.26.7

* Improve javadoc and add unit tests

### 2.26.6

* Improve javadoc and add unit tests

### 2.26.5

* Improve javadoc and add unit tests

### 2.26.3

* Improve javadoc and add unit tests

### 2.26.2

* Improve javadoc and add unit tests

### 2.25.12

* Improve javadoc and add unit tests

### 2.25.11

* Improve javadoc and add unit tests

### 2.25.1

* Improve javadoc and add unit tests


### 2.25.0

* Bug fixes and improvements.

### 2.3.7

* Bug fixes and improvements.

### 2.3.6

* Bug fixes and improvements.

### 2.3.5

* Bug fixes and improvements.

### 2.3.4

* Bug fixes and improvements.

### 2.3.3

* Bug fixes and improvements.

### 2.3.2

* Bug fixes and improvements.

### 2.3.1

* Bug fixes and improvements.

### 2.3.0

* Bug fixes and improvements.


### 2.2.1

* Bug fixes and improvements.

### 2.2.0

* Bug fixes and improvements.

### 2.1.0

* Bug fixes and improvements.

### 2.0.2

* Bug fixes and improvements.

### 2.0.1

* Bug fixes and improvements.

### 1.9.9

* Bug fixes and improvements.

### 1.9.8

* Bug fixes and improvements.

### 1.9.7

* Bug fixes and improvements.

### 1.9.6

* Bug fixes and improvements.

### 1.9.5

* Bug fixes and improvements.

### 1.9.4

* Bug fixes and improvements.

### 1.9.3

* Bug fixes and improvements.

### 1.9.2

* Bug fixes and improvements.

### 1.9.1

* Bug fixes and improvements.

### 1.9.0

* Bug fixes and improvements.

### 1.8.2

* Bug fixes and improvements.

### 1.8.1

* Bug fixes and improvements.

### 1.7

* Bug fixes and improvements.

### 1.5

* Bug fixes and improvements.


### 1.4

* Move `remote` package to `abacus-web`
* Bug fixes and improvements.


### 1.3

* Bug fixes and improvements.


### 1.2

* Bug fixes and improvements.


### 1.1

* Bug fixes and improvements.


### 1.0

* Bug fixes and improvements.


### 0.9.12

* Bug fixes and improvements.


### 0.9.11

* Bug fixes and improvements.


### 0.9.10

* Bug fixes and improvements.


### 0.9.9

* Bug fixes and improvements.


### 0.9.8

* Bug fixes and improvements.


### 0.9.7

* Bug fixes and improvements.


### 0.9.6

* Bug fixes and improvements.


### 0.9.5

* Bug fixes and improvements.


### 0.9.4

* Bug fixes and improvements.


### 0.9.3

* Bug fixes and improvements.


### 0.9.2

* Add `ByteTuple/IntTuple/.../DoubleTuple`.
* Bug fixes and improvements.


### 0.9.1

* Bug fixes and improvements.


## 0.9

* first release.
