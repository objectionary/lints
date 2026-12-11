# Collection of Checkers for EO Programs

[![EO principles respected here](https://www.elegantobjects.org/badge.svg)](https://www.elegantobjects.org)
[![We recommend IntelliJ IDEA](https://www.elegantobjects.org/intellij-idea.svg)](https://www.jetbrains.com/idea/)

[![mvn](https://github.com/objectionary/lints/actions/workflows/mvn.yml/badge.svg)](https://github.com/objectionary/lints/actions/workflows/mvn.yml)
[![PDD status](https://www.0pdd.com/svg?name=objectionary/lints)](https://www.0pdd.com/p?name=objectionary/lints)
[![Maven Central](https://img.shields.io/maven-central/v/org.eolang/lints.svg)](https://maven-badges.herokuapp.com/maven-central/org.eolang/lints)
[![Javadoc](https://www.javadoc.io/badge/org.eolang/lints.svg)](https://www.javadoc.io/doc/org.eolang/lints)
[![Hits-of-Code](https://hitsofcode.com/github/objectionary/lints)](https://hitsofcode.com/view/github/objectionary/lints)
[![codecov](https://codecov.io/gh/objectionary/lints/graph/badge.svg?token=EdyMcrEuxc)](https://codecov.io/gh/objectionary/lints)
[![License](https://img.shields.io/badge/license-MIT-green.svg)](https://github.com/objectionary/lints/blob/master/LICENSE.txt)

This Java package is a collection of "lints" (aka "checkers") for
[XMIR] (an intermediate representation of a
[EO] object). This is primarily about best practices and readiness
of code for successful compilation and execution, not about code
formatting. A few lints also enforce naming conventions, since
consistent naming is considered a best practice here too.
The [full list of lints][lints-list], each with an explanation
and examples, is published on every release.

We use this package as a dependency in the
[EO-to-Java compiler][EO]:

```xml
<dependency>
  <groupId>org.eolang</groupId>
  <artifactId>lints</artifactId>
  <version>0.7.1</version>
</dependency>
```

You can also use it in order to validate the validity
of [XMIR] documents your software may generate:

```java
import com.jcabi.xml.StrictXML;
import org.eolang.lints.Source;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

final class Foo {
    @Test
    void testValidSource() {
        Assertions.assertTrue(
            new Source(
                new StrictXML("<object> your XMIR goes here </object>")
            ).defects().isEmpty()
        );
    }
}
```

It is possible to disable any particular linter in a program,
with the help of the `+unlint` meta.

Whole-program analysis (running lints across a set of XMIR files
instead of one at a time) lives in a separate package,
[`org.eolang:wpa`](https://github.com/objectionary/wpa).

## Running Locally on a `.eo` File

There is no standalone CLI in this repository, but you can lint
a single `.eo` file with a few lines of Java. Besides `lints`,
add [`eo-parser`](https://github.com/objectionary/eo), which turns
EO source into [XMIR]:

```xml
<dependency>
  <groupId>org.eolang</groupId>
  <artifactId>eo-parser</artifactId>
  <!-- keep this in sync with "eo.version" in this project's pom.xml -->
  <version>0.63.5</version>
</dependency>
```

```java
import com.jcabi.xml.XML;
import java.nio.file.Paths;
import org.cactoos.io.InputOf;
import org.eolang.lints.Source;
import org.eolang.parser.EoSyntax;

final class RunLints {
    public static void main(final String... args) throws Exception {
        final XML xmir = new EoSyntax(
            new InputOf(Paths.get("my-program.eo"))
        ).parsed();
        new Source(xmir).defects().forEach(System.out::println);
    }
}
```

Printed defects include a source line when one is available.
Defects about missing metas have no source line, e.g.
`[mandatory-spdx/S WARNING] The +spdx meta is mandatory, but is absent`.
Print `xmir` itself to inspect the parsed object tree, the `<errors>`
parser diagnostics, and the original `<listing>`, which helps when a
lint isn't behaving as expected.

## Design of This Library

The library is designed as a set of lints, each of which
is a separate class implementing the `Lint` interface.
Each lint is responsible for checking one particular aspect
of the [XMIR] document. The `Source` class is responsible for
running all lints and collecting defects for a single XMIR file.
All in all, there are only three classes and interfaces that
are supposed to be exposed to a user of the library:

* `Source` - checker of a single [XMIR]
* `Defect` - a single defect discovered
* `Severity` - a severity of a defect

There are also a few classes that implement `Iterable<Lint>`:
`PkMono` and `PkByXsl`.
They are supposed to be used only by the `Source`,
and are not supposed to be exposed to the user of the library.
They are responsible for providing a set of lints to be executed,
building them from the information in classpath.

## Benchmark

Here is the result of linting XMIRs:

<!-- benchmark_begin -->
```text
Input: com/sun/jna/PointerType.class (S source)
Lint time: 13s (12997 ms)

Input: com/sun/jna/Memory.class (M source)
Lint time: 9s (8645 ms)

Input: com/sun/jna/Pointer.class (L source)
Lint time: 12s (11825 ms)

Input: com/sun/jna/Structure.class (XL source)
Lint time: 18s (17796 ms)

Input: org/apache/hadoop/hdfs/server/namenode/FSNamesystem.class (XXL source)
Lint time: 1min (65871 ms)



application-without-as-attributes (XXL) (3111 ms)
too-deep-object (XXL) (1888 ms)
redundant-object (XXL) (1766 ms)
object-has-data (XXL) (1345 ms)
empty-object (XXL) (1232 ms)
reserved-name (XXL) (1092 ms)
line-is-absent (XXL) (1061 ms)
unit-test-is-not-verb (XXL) (977 ms)
direct-phi (XXL) (717 ms)
atom-without-rt (XXL) (699 ms)
incorrect-bytes-format (XXL) (689 ms)
application-without-as-attributes (XL) (685 ms)
anonymous-formation (XXL) (650 ms)
name-outside-of-abstract-object (XXL) (623 ms)
wrong-sprintf-arguments (XXL) (615 ms)
sprintf-without-formatters (XXL) (609 ms)
```

The results were calculated in [this GHA job][benchmark-gha]
on 2026-12-11 at 09:24,
on Linux with 4 CPUs.
<!-- benchmark_end -->

## How to Contribute

Fork repository, make changes, then send us
a [pull request](https://www.yegor256.com/2014/04/15/github-guidelines.html).
We will review your changes and apply them to the `master` branch shortly,
provided they don't violate our quality standards. To avoid frustration,
before sending us your pull request please run full Maven build:

```bash
mvn clean install -Pqulice
```

Also, run this and make sure your changes don't slow us down:

```bash
mvn jmh:benchmark
```

You will need [Maven 3.3+](https://maven.apache.org) and Java 11+ installed.
Also, if you have [xcop](https://github.com/yegor256/xcop) installed, make sure
it is version `0.8.0`+.
If you want the code to be checked using
[error-prone](https://errorprone.info/), use Java 21+
If you want to check [markdown files](src/main/resources/org/eolang/motives)
using [vale](https://vale.sh/docs/install),
just install it and make sure it's in your `PATH`

[XMIR]: https://news.eolang.org/2022-11-25-xmir-guide.html
[lints-list]: https://www.objectionary.com/lints/
[EO]: https://www.eolang.org
[benchmark-gha]: https://github.com/objectionary/lints/actions/runs/48752686749
