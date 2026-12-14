# Code style

The style for Java code in projects that inherit this parent POM. It was written down from
measurement rather than from memory: every rule below was counted in a reference
application, and the counts are given so each rule can be judged on its evidence.

Most of it is enforced. `kolich-build-config` carries a Checkstyle configuration and a PMD
ruleset that fail the build on the rules marked **checked** below. The rest is marked
**habit** and is a matter of reading this document.

## How to read this

**Where the numbers come from.** The reference application is one service of 205 main and 22
test source files. It was measured with a syntax-tree analyser built on the JDK's own parser,
and a text-layout script. The measurement was taken twice, a year apart (156 files the first
time), and a habit is called part of the style only where both agree. Counts are written as
"n of m" and refer to the later measurement of the main code unless stated otherwise.

**Names in the examples.** `Acme` stands for the application's own name, and `foobar` for
whatever the code is about.

**The two tags.** Each rule ends with one of these:

- **checked**: the build fails on it. [Enforcement](#enforcement) lists the check behind each
  rule.
- **habit**: measured and consistent, but a matter of judgement that no rule can decide.

## The style in one screen

```java
package acme.components.foobar;

import acme.components.config.aws.AwsConfig;
import com.google.common.collect.ImmutableList;
import curacao.annotations.Component;
import curacao.annotations.Injectable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Nullable;
import java.util.List;

import static com.google.common.base.Preconditions.checkNotNull;

@Component
public final class AcmeS3FoobarManager implements FoobarManager {

    private static final Logger LOG = LoggerFactory.getLogger(AcmeS3FoobarManager.class);

    private static final String FOOBAR_S3_PREFIX = "foobar/";

    private final FoobarClient foobarClient_;
    private final String bucketName_;

    @Injectable
    public AcmeS3FoobarManager(
            final AwsConfig awsConfig,
            final AcmeFoobarClient acmeFoobarClient) {
        foobarClient_ = acmeFoobarClient.getFoobarClient();
        bucketName_ = awsConfig.getAwsS3BucketName();
    }

    @Nullable
    @Override
    public Foobar getFoobarForKey(
            final String key) {
        checkNotNull(key, "Key cannot be null.");

        try {
            final FoobarRequest request = FoobarRequest.builder()
                    .bucket(bucketName_)
                    .key(FOOBAR_S3_PREFIX + key)
                    .build();

            return foobarClient_.getFoobar(request);
        } catch (final Exception e) {
            LOG.warn("Failed to get foobar for key: {}", key, e);
            return null;
        }
    }

    @Override
    public List<Foobar> listFoobars(
            final String owner,
            final Foobar.Visibility visibility) {
        checkNotNull(owner, "Owner cannot be null.");
        checkNotNull(visibility, "Visibility cannot be null.");

        final List<Foobar> foobars = foobarClient_.listFoobars(bucketName_, owner);
        if (foobars == null) {
            return ImmutableList.of();
        }

        return foobars.stream()
                .filter(f -> visibility.equals(f.getVisibility()))
                .collect(ImmutableList.toImmutableList());
    }

}
```

## Design

### Packages

- **Six layers under the root package, each with one job**: `components` (the logic),
  `controllers` (routes), `entities` (data), `exceptions`, `mappers` (request and response
  conversion) and `util`. *habit*
- **Dependencies point one way.** Counting `import` lines between layers: controllers use
  components (116), entities (75), util (38) and exceptions (37); mappers use components
  (31), entities (9) and exceptions (5); components use entities (64), util (15) and
  exceptions (6). Nothing imports `controllers` or `mappers`. `exceptions` imports no other
  layer. *checked: no other layer may import `controllers` or `mappers`, `exceptions` may
  import no other layer, and `util` may not import `components`*
- **Inside a layer, packages are named for the feature**, and the same feature name repeats
  across layers: `components.authentication.twofactor` holds the logic for the data in
  `entities.authentication.twofactor`. Fourteen package names recur in more than one layer.
  *habit*
- **An interface and its implementation share a package** (28 of 33). In the other five the
  implementation sits in a package named for its technology (`components.aws.s3`,
  `components.search.solr`) and the interface stays with the feature. *habit*
- **Package names are single lowercase words**, and the API is versioned by package
  (`controllers.api.v1`, `entities.api.request.v1`). *checked*
- **Packages are small**: 62 packages for 205 files; 41 of them hold three files or fewer.
  *habit*

### Types

- **Program to an interface.** 77 of 205 top-level types are interfaces (38%; 31% a year
  earlier).
  A component is an interface plus one implementation. *habit*
- **Every class is `final` or `abstract`.** 118 final, 8 abstract, 2 open, of 128. The two
  open classes are the exception base classes. Nested classes: 47 final, 1 abstract.
  *checked*
- **Abstract classes are named `Abstract…`** (9 of 9). *checked*
- **One constructor** (100 of 128 classes have exactly one). It takes the class's
  dependencies, is annotated `@Injectable` on components, and only assigns fields. It
  unwraps what the class needs (`s3_ = acmeS3Client.getS3Client()`) rather than keeping the
  wrapper. Where a second constructor exists it is there for tests, marked
  `@VisibleForTesting`, or it is the `(message)` half of an exception's pair. *habit*
- **Fields are set in the constructor, not where they are declared** (324 of 327 instance
  fields). An anonymous class has no constructor, so its fields are the exception. *checked*
- **Immutable by default.** 185 of 327 instance fields are `final`. Of the 142 that are not,
  125 belong to builders. *checked: a field assigned only in constructors must be `final`*
- **No records, no top-level enums.** Enums are small and nested in the type they describe
  (`Foobar.Type`, `Foobar.Visibility`). *habit*

The recurring shapes:

| Kind | Shape |
|---|---|
| Component | `FooManager` interface; `@Component public final class AcmeFooManager implements FooManager` |
| Configuration | `FooConfig` interface that declares its property names as constants (`String FOO_ENABLED_PROP = "enabled";`) and one getter per setting; `AcmeFooConfig` reads them |
| Entity | An interface of annotated getters with a nested `final class Builder`. `build()` checks required fields, then returns an anonymous implementation. 41 of the tree's 44 anonymous classes are these, and there is no hand-written `…Impl` class |
| Exception | A base class per family (`AcmeException`, `AcmeApiException`); one `final` subclass per case, with a `(message, cause)` and a `(message)` constructor |
| Controller | Named for the thing it serves, with no suffix: `File`, `Directory`, `Browse`. Shared behaviour sits in an `AbstractAcme…Controller` |
| Utility | `public final class FooUtils`, static methods, and a private constructor under the comment `// Cannot instantiate` (4 of 5) |
| Scheduled job | `FooJob` does the work; `FooJobScheduler` is the component that registers it |

### Naming

- **Types are three words on average** (mean 3.2, median 17 characters) and end in a role.
  The most common endings: `Manager` (28), `Config` (28), `Response` (20), `Mapper` (17),
  `Exception` (13), `Request` (8). *habit*
- **The application's name as a prefix marks its own implementation** of an interface or a
  wrapper around a library type: `AcmeCookieManager implements CookieManager`,
  `AcmeS3Client`. 40 of 205 types carry it. When the implementation is tied to a technology,
  that goes in the name too: `AcmeS3ApiKeyManager`, `AcmeTypesafeAwsConfig`. *habit*
- **No class is named for its interface plus `Impl`** (0 of 205). An implementation is named
  for what makes it distinct: `AcmeS3ApiKeyManager`, not `ApiKeyManagerImpl`. *checked*
- **Instance fields end in an underscore** (327 of 327), so `this.` is never written
  (0 uses) and a parameter can never hide a field. *checked*
- **Constants are `UPPER_SNAKE` and end in what they are**: `_PROP` (84), `_PATH` (17),
  `_PREFIX` (11), `_FORMAT` (8), `_NAME`, `_FIELD`, `_ATTR` (7 each). *naming checked;
  endings are a habit*
- **The logger is `private static final Logger LOG`** (35 of 35), one per class. *checked*
- **A variable is named after its type.** 42% of parameters and 41% of fields have exactly
  the type's name (`final AcmeConfig acmeConfig`); another third are strings and primitives,
  which are named for their meaning (`normalizedPath`, `bucketName`). *habit*
- **Names are spelled out.** Median local-variable name: 11 characters. Only 15 of 691 locals
  are one or two characters, mostly loop counters. Lambda parameters are the exception:
  single letters are usual (`r`, `e`, `c`). *habit*
- **Methods start with a verb**: `get` (42%), `set` (16%, nine in ten of them on builders),
  `build` (6%), `delete` (5%), then `create`, `sign`, `list`, `extract`, `update`. Boolean
  methods are split between `get…`, `is…` and `has…`; there is no single rule. *habit*

### Order inside a type

- **Static fields, instance fields, constructors, methods, nested types** (116 of 118
  classes; 68 of 70 interfaces). *checked, apart from where nested types go*
- **Public methods first, private helpers after** (23 of 25 classes that have both): no
  public, protected or package-private method follows a private one. *checked*
- **Fields are grouped by blank lines** into ones and twos that belong together (133 of 141
  groups hold one or two fields). *habit*

## Inside a method

### Declarations

- **Everything is `final`**: parameters (552 of 552 with a body), locals (669 of 691),
  catch parameters (58 of 58) and for-each variables (20 of 20). The 22 non-final locals are
  counters and accumulators that are reassigned. *checked*
- **Interface and abstract methods declare `final` parameters too** (55 of 55 a year
  earlier; 77 of 85 since, the misses all in two newer interfaces). *checked*
- **The type is always written out.** `var` is never used (0 of 691 locals). *checked*
- **A local is initialised where it is declared** (683 of 691). *habit*

### Preconditions and null

- **Arguments are checked at the top of the method with `checkNotNull`**, statically
  imported from Guava (219 precondition calls, none qualified, no `Objects.requireNonNull`).
  Every call carries a message, and 206 of 219 messages read `"<Thing> cannot be null."`.
  *static import and message checked. `Objects.requireNonNull` is not forbidden, because a
  library without Guava has nothing else*
- **The checks form their own paragraph**: consecutive checks are never separated (81 of
  82), and an empty line follows the preconditions that open a method or constructor (106 of
  109). *the empty line is checked*
- **`null` is a normal return value, and it is labelled.** 56 of 772 `return` statements
  return `null`; `@Nullable` appears 93 times. `Optional` is rare (6 uses). A method that can
  return null, directly or from a conditional, is annotated `@Nullable` (24 of 32 before this
  was checked; two of the misses were interface methods whose Javadoc said "or null"). *checked
  for the method that returns null; the interface method it implements is annotated by hand*
- **`x == null`, never `null == x`** (133 comparisons, none reversed). *checked*
- **Constants go on the left of `equals`.** Of 85 `equals` calls, 63 are
  `CONSTANT.equals(value)` and none are `value.equals(CONSTANT)`. Enums are compared this way
  too: `Foobar.Type.FILE.equals(foobar.getType())`. *checked for literals and constants*
- **`Boolean` objects go through `BooleanUtils`** (`isTrue`, `toBooleanDefaultIfNull`) and
  strings through `StringUtils.isBlank`, rather than hand-written null checks. *habit*

### Control flow

- **Guard clauses.** 158 of 253 `if` statements end by leaving the method or loop. Most `if`
  statements have no `else` (180 of 253). *habit*
- **Related guards are chained with `else if`**, even though each one throws:

  ```java
  if (file == null) {
      throw new ApiNotFoundException("Found no file resource at path: "
              + normalizedPath);
  } else if (userIsNotOwner(file, session)) {
      throw new ApiForbiddenException("Authenticated user is not the owner of file resource: "
              + normalizedPath);
  }
  ```

  47 of 158 guards continue this way. A plain `else` after a branch that exits is rare (2),
  and allowed: `if (session == null) { throw ...; } else { return ...; }` is fine. *habit*
- **No `switch`** (0 statements, 0 expressions). *habit*
- **Conditional expressions are rare**: 15 in 12,002 lines of code, never nested. *nesting
  is checked*
- **Shallow nesting.** No `if` is nested more than two deep, no `try` or `for` more than
  one. Only 171 of 924 method bodies branch at all. *checked; see [Size](#size)*
- **Short methods.** Median body: 2 lines. 90% are 23 lines or fewer, 99% are 60 or fewer.
  *checked as a ceiling; see [Size](#size)*
- **Loops are few**: 20 for-each, 7 indexed `for`, 5 `while`, against 39 streams. A stream
  usually ends in a Guava collector (27 of 39). *habit*

### Size

Ceilings sit a little above the largest case in the reference application. They are there to
stop the outlier, not to describe the usual case. *checked*

| Measure | Largest measured | Ceiling |
|---|---|---|
| Method or constructor length, lines | 94 | 100 |
| Method parameters | 8 | 8 |
| Constructor parameters | 10 | 12 |
| Cyclomatic complexity of a method | 13 | 15 |
| `if` nesting depth | 2 | 2 |
| `try` and `for` nesting depth | 1 | 1 |
| Operators in one boolean expression | 2 | 3 |
| Anonymous class length, lines | 51 | 60 |
| File length, lines | 448 | 500 |
| Steps in one paragraph | 5 | 5 |

### Errors

- **`catch (final Exception e)`.** The parameter is `e` in 57 of 58 catches (`f` once, for a
  catch nested in another). 49 of 58 catch `Exception` itself. *name checked*
- **A catch block logs and returns a safe value** (22 of 55), logs and carries on (14), or
  wraps and rethrows (12). An empty catch block always holds a comment saying so. *checked
  for the comment*
- **Failures are thrown as the application's own exceptions**, chosen for the HTTP status
  they map to (`ApiNotFoundException`, `ApiForbiddenException`, …). All 150 `throw`
  statements construct one; no JDK exception is thrown from main code. *checked in part:
  `RuntimeException`, `Exception`, `Error`, `Throwable` and `NullPointerException` may not be
  thrown directly*
- **A `throws` clause names one type**, and it is usually `Exception` (57 of 64). *checked*

### Collections, strings and logging

- **Guava immutable collections**: `ImmutableList.builder()`, `ImmutableSet.of(…)`,
  `.collect(ImmutableList.toImmutableList())`. No JDK collection is constructed anywhere
  (0 `new ArrayList`, `new HashMap`, …). A stream is always collected with Guava's immutable
  collectors, never the JDK's: not the mutable `Collectors.toList()`, `toSet()` or `toMap()`,
  and not the unmodifiable `Collectors.toUnmodifiableList()` or `Stream.toList()` either.
  *checked*
- **Messages are concatenated, with the value last**:
  `"Found no file resource at path: " + normalizedPath`. `String.format` is kept for
  messages with more than one value (24 uses against 113 concatenations). *habit*
- **Log messages are sentences that end in the value**: capitalised (93 of 95), ending in
  `{}` (83 of 95), written as `"Something happened: {}"` (83 of 90). Arguments are passed as
  parameters, never concatenated, and nothing is written to `System.out`. *capital letter,
  placeholder count, no concatenation and no `System.out` checked; the rest habit*
- **`warn` is the working level**: 49 of 97 calls, then `debug` (18), `error` (15) and
  `info` (13). *habit*
- **Named constants over inline literals** for strings that mean something (464 of 1,105
  string literals are constant definitions or annotation values). Inline numbers are almost
  always `0` or `1` (62 of 81). *habit*

### Lambdas

- **Expression bodies** (55 of 66), **no parentheses around a single parameter** (41 of 42),
  **no parameter types** (41 of 42). *parentheses checked*
- **Anonymous classes are used on purpose**, for entities (see above), not as a substitute
  for lambdas. *habit*

## Layout

### The file

1. The 25-line licence header. *checked*
2. `package`, then imports in three groups separated by one blank line: everything else;
   then `javax` followed by `java`; then static imports (199 of 202 files). Each group is
   sorted. *checked*
3. One top-level type, `public`, named for the file. *checked*

Static imports are used for things that read as part of the language: `checkNotNull`, the
HTTP methods and status codes (`GET`, `SC_NOT_FOUND`), builder entry points (`newJob`) and
the project's own utility functions (`normalizePath`). There are 222 of them and no static
star import. *habit*

A helper from the application's own `*Utils` classes is always statically imported (132 of
132 calls): `normalizePath(username, path)`, never `PathUtils.normalizePath(username, path)`.
Helpers from other libraries (`StringUtils.isBlank`) and the application's own factories
(`ResourceResponse.Builder.fromResource`) stay qualified. *checked for classes named
`…Utils` or `…Util`; a static helper on a class with any other name is a habit*

### Lines and indentation

- **Four spaces; eight for a continuation line.** No tabs, no trailing whitespace. *checked*
- **The limit is 120 columns, and it is rarely approached.** Half of all code lines are 40
  columns or shorter; 99% are 101 or shorter; 134 of 12,002 pass 100. *checked at 120*
- **Braces always, opening brace at the end of the line**, `} else {` and `} catch (` on one
  line. *checked*

### Blank lines

This is where the code is most recognisable. One line in five is blank (20.7%; 21.8% a year
earlier).

- **A type's body is padded**: a blank line after the opening brace and before the closing
  one (201 of 201 top-level types; 50 of 55 nested ones, the rest being three-line enums).
  *checked for top-level types and for nested classes and interfaces*
- **A method's body is not**: no blank line after its opening brace or before its closing
  one (918 of 918). The same holds for anonymous classes (44 of 44), lambdas and the blocks
  of control statements. A comment counts as content, so an empty line may separate the last
  statement from a trailing comment. *checked*
- **A block is followed by a blank line.** After the closing brace of an `if`, a loop or a
  `try`, the next statement starts a new paragraph (196 of 206 after `if`). Another closing
  brace, a `case` label or a chained `.call()` may follow directly. *checked*
- **Short paragraphs.** Statements between blank lines: 1.7 on average, three or fewer in
  90% of cases. A variable is declared, a blank line follows, the next thing happens. *habit*
- **A paragraph does one thing.** Its long paragraphs are all runs of one kind of statement: a
  constructor assigning its fields, a column of assertions, `doc.addField(...)` repeated. So
  paragraphs are measured in steps, where a run of statements of one kind is one step:
  consecutive declarations, consecutive assignments, consecutive unqualified calls (statically
  imported preconditions or assertions), or consecutive calls on the same receiver
  (`sb.append(...)`). Every other statement is a step of its own. No paragraph takes more than
  five steps (2,582 of 2,582), while plain statement counts run to 13. *checked as a ceiling of
  five steps*
- **A declaration and the `if` that tests it stay together** (139 of 154). *habit*
- **The return that ends a method shares its paragraph with at most one statement** (651 of
  654 methods). Either the return stands alone after an empty line, or it follows directly the
  one statement that produces what it returns:

  ```java
  final Path cachedResource = generateCachedResourcePath(resourcePath);
  return Files.exists(cachedResource);
  ```

  Once a method has some length the return usually stands alone: it is preceded by an empty
  line in 76 of 78 methods with five or more statements. Early returns from guard clauses, and
  returns at the end of nested blocks, follow directly (47 of 47 after a log call). *checked
  for the return that ends a method*
- **Never two blank lines in a row** (205 of 205 files). *checked*

### Wrapping

- **Parameters start on a new line, one per line, indented eight**, with the closing
  parenthesis and the brace on the last one. This holds even for a single parameter (637 of
  637 declarations). *checked*
- **A chain of calls breaks before each dot.** Two calls stay on one line (141 of 175).
  Three usually break (59 of 71) and four or more always do (128 of 130). *when to break is a
  habit*
- **Once a chain is broken, every later call gets its own line.** The calls on the line where
  the chain starts may share it, so a chain can open with
  `credentialFile.getCredentials().stream()`; from the first dot that starts a line, each call
  starts its own (220 of 221 broken chains). A chain that wraps only inside an argument list
  is not broken. *checked*
- **A wrapped call keeps its first argument on the opening line** (84 of 94). For a log
  statement that means the message first and the values below it. *habit*
- **Operators lead the continuation line**: `+`, `&&` and `||` (78 of 78 wrapped
  expressions). *checked*
- **A wrapped assignment breaks after the `=`** or inside the expression, never before the
  `=`. *checked*
- **A wrapped conditional expression puts `?` and `:` at the start of the line** (6 of 8).
  *checked*

### Annotations

- **One per line above a declaration** (723 of 723 methods). *checked*
- **Inline on a parameter**: `@Path("username") final String username` (142 of 142). *habit*
- **`@Nullable` and `@Nonnull` come before `@Override`** (32 of 32). *checked*

## Comments and Javadoc

- **Code is mostly left to speak for itself.** Comments are 6.1% of lines (4.0% a year
  earlier).
  *habit*
- **Javadoc is the exception, not the rule.** Documented: 17 of 310 public methods, 20 of
  296 interface methods, 0 of 160 constructors, 15 of 128 classes. The one place it is
  expected is on `protected` members of abstract classes (19 of 20). *habit*
- **When Javadoc is written it explains why**, in prose. It is always spread over several
  lines (106 of 106), ends in a full stop (105 of 106), and uses `{@link}` and `{@code}`
  rather than `@param` and `@return` (tags appear in 5 of 106). *the multi-line form, and the
  absence of `@param` and `@return`, are checked*
- **Line comments are sentences**: `// ` with a space (320 of 320), a capital letter (171 of
  180) and usually a full stop (134 of 180). A comment sits on its own line, after a blank
  line (158 of 180), directly above the code it explains (164 of 180). *the space and the
  capital letter are checked; a comment that starts with a name, such as an identifier, a call
  or a URL, keeps that name's case*
- **Trailing comments are rare and short** (14, such as `// Fire now!`). No `/* */` comments
  inside code. *habit*

## Tests

- **Test classes end in `Test`** (21 of 22; the other is a helper) and are `final` unless
  they are a shared `Abstract…Test` base. *habit*
- **Test methods are named for the behaviour and end in `Test`**:
  `browseUserRootUnauthenticatedTest` (67 of 71; the other four start with `test`).
  *checked*
- **`throws Exception` on test methods** (62 of 107), JUnit assertions statically imported,
  Mockito called by its class name (`Mockito.mock`, `ArgumentMatchers.eq`). *habit*
- **The same layout rules apply**: every local is `final` (298 of 298), bodies are padded
  the same way, parameters wrap the same way. *checked*

## The numbers

The style as a set of measurements. The last column is other Java code (427 files) that
passed every Checkstyle and PMD rule this parent enforced before the style was written
down. It shows why naming and indentation rules alone were not enough.

| Feature | A year earlier | Reference application | Other code, earlier rules |
|---|---|---|---|
| Blank lines, share of all lines | 21.8% | 20.7% | 12.9% |
| Comment lines, share of all lines | 4.0% | 6.1% | 18.5% |
| Statements per paragraph, mean | 1.8 | 1.7 | 3.6 |
| Blank line after an `if` block | 96% | 95% | 10% |
| Blank line before `return` (5+ statements) | 91% | 97% | 10% |
| Top-level type body padded | 100% | 100% | 100% |
| Interfaces, share of top-level types | 31% | 38% | 5% |
| Records, share of top-level types | 0% | 0% | 25% |
| Public methods with Javadoc | 7% | 5% | 43% |
| Classes with Javadoc | 9% | 12% | 83% |
| Interface parameters declared `final` | 100% | 91% | 15% |
| Local variable name, median length | 11 | 11 | 6 |
| Conditional expressions per 1,000 code lines | 1.1 | 1.2 | 16.3 |
| `else if` after a guard that exits | 32% | 30% | 4% |
| Constant on the left of `equals` | 82% | 74% | 46% |
| Broken call chains with one call per line | 96% | 93% | 60% |
| Code line length, 99th percentile | 101 | 101 | 113 |
| Method body length, median / 90th pct | 2 / 22 | 2 / 23 | 3 / 18 |

Two things follow. The style is stable: the first two columns agree to within a few points
on nearly every row. And it is distinctive: code could satisfy every earlier rule and still
look nothing like it.

## Enforcement

Both tools run in `prepare-package` and fail the build on any violation. Their rules are in
`kolich-build-config`:

- `kolich/checkstyle/config.xml`, with `kolich/checkstyle/import-control.xml` for the
  layering between packages.
- Ten Checkstyle checks of its own, in the package `com.kolich.checkstyle`, for what a
  regular expression or an XPath query cannot express: `UnpaddedBlock`, `EmptyLineAfterBlock`,
  `ReturnParagraph`, `ParagraphLength`, `ChainedCallWrap`, `PreconditionParagraph`,
  `NullableReturn`, `PrivateMethodsLast`, `StaticImportHelpers` and `CommentCapital`. Each has unit tests that
  run it over an input file marking the lines it must report.
- `kolich/pmd/ruleset.xml`.

### Which check enforces what

A violation names the check that raised it. Names in plain type are Checkstyle; names
marked (PMD) are PMD rules.

| Rule in this document | Checks |
|---|---|
| Layers and their dependencies | `ImportControl` |
| Classes are `final` or `abstract`; abstract classes are named `Abstract…` | `FinalOrAbstractClass`, `FinalClass`, `ClassNamingConventions` (PMD) |
| Immutable by default | `ImmutableField` (PMD) |
| Utility classes | `HideUtilityClassConstructor` |
| Class names | `NoImplClasses`, `TypeName`, `ClassNamingConventions` (PMD) |
| Field, constant and logger names | `MemberName`, `ConstantName`, `FieldNamingConventions` (PMD), `LoggerName`, `LoggerModifiers`, `MoreThanOneLogger` (PMD), `HiddenField`, `NoThisQualifier` |
| Order inside a type | `DeclarationOrder`, `ConstructorsDeclarationGrouping`, `FieldDeclarationsShouldBeAtStartOfClass` (PMD), `PrivateMethodsLast` |
| Fields assigned in the constructor | `InstanceFieldAssignedInConstructor` |
| Everything is `final`; types written out | `FinalParameters`, `FinalParametersWithoutBody`, `FinalLocalVariable`, `NoVar` |
| Preconditions | `StaticImportPreconditions`, `PreconditionMessage`, `PreconditionParagraph` |
| `null` and `equals` | `NullableReturn`, `NullOnTheRight`, `EqualsAvoidNull`, `ConstantOnTheLeftOfEquals`, `LiteralsFirstInComparisons` (PMD) |
| Conditional expressions | `NoNestedTernary`, `ConditionalWrap` |
| Size and nesting | `MethodLength`, `ParameterNumber`, `ConstructorParameterNumber`, `CyclomaticComplexity`, `NestedIfDepth`, `NestedTryDepth`, `NestedForDepth`, `BooleanExpressionComplexity`, `AnonInnerLength`, `FileLength` |
| Errors | `CatchParameterName`, `EmptyCatchBlock`, `ThrowsCount`, `IllegalThrows`, `AvoidThrowingRawExceptionTypes` (PMD), `AvoidThrowingNullPointerException` (PMD) |
| Collections | `IllegalInstantiation`, `IllegalType`, `GuavaImmutableCollectors`, `IllegalImport` (statically imported JDK collectors), `LooseCoupling` (PMD) |
| Logging | `LogMessageStartsWithCapital`, `NoLogConcatenation`, `InvalidLogMessageFormat` (PMD), `SystemPrintln` (PMD) |
| Lambdas | `UnnecessaryParentheses`, `LambdaParameterName` |
| The file and its imports | `Header`, `OuterTypeFilename`, `OneTopLevelClass`, `CustomImportOrder`, `StaticImportHelpers`, `UnusedImports`, `RedundantImport`, `IllegalImport` |
| Lines and indentation | `Indentation`, `LineLength`, `FileTabCharacter`, `NeedBraces`, `LeftCurly`, `RightCurly` |
| Blank lines | `TypeBodyStartsWithEmptyLine`, `TypeBodyEndsWithEmptyLine`, `NestedTypeBodyStartsWithEmptyLine`, `UnpaddedBlock`, `EmptyLineAfterBlock`, `EmptyLineSeparator` |
| Paragraphs | `ParagraphLength`, `ReturnParagraph` |
| Wrapping | `ParametersStartOnANewLine`, `OneParameterPerLine`, `NoLeadingCloseParenthesis`, `OperatorWrap`, `AssignmentWrap`, `SeparatorWrap`, `ChainedCallWrap` |
| Annotations | `AnnotationOnItsOwnLine`, `NullabilityAnnotationBeforeOverride` |
| Comments and Javadoc | `CommentCapital`, `NoParamOrReturnTags`, `SpaceAfterCommentSlashes`, `NoSingleLineJavadoc`, `InvalidJavadocPosition`, `JavadocContentLocation`, `JavadocMissingLeadingAsterisk`, `JavadocMissingWhitespaceAfterAsterisk` |
| Test method names | `MethodNamingConventions` (PMD) |

The configuration also carries general correctness checks that are not style, such as
`StringLiteralEquality`, `InnerAssignment`, `ParameterAssignment` and
`UnusedLocalVariable`.

### What is not enforced

- The design: interface-first components, the entity and configuration shapes, which layer
  and feature package a class belongs in, and what it is called.
- Where a paragraph should break, beyond the five-step ceiling and the rule for the final
  return.
- Guard clauses, the `else if` chains, and the avoidance of `switch` and conditional
  expressions.
- How much to comment, and that Javadoc explains why rather than restating the signature.
- Name length, and naming a variable after its type.
- When to break a call chain, and how argument lists are broken.

### Checks left out on purpose

Some standard checks contradict the style and must stay off:

- `RedundantModifier` and PMD's `FinalParameterInAbstractMethod` object to `final` on
  interface method parameters, which this style requires.
- `ReturnCount` objects to guard clauses that return early.
- `IllegalCatch`, and PMD's `AvoidCatchingGenericException` and
  `SignatureDeclareThrowsException`, object to catching and declaring `Exception`.
- `InnerTypeLast` objects to nested enums declared at the top of a type.
- The missing-Javadoc checks object to sparse Javadoc.

Others were tried and misfire on correct code: PMD's `ProperLogger` rejects a nested class
that has its own logger, `CompareObjectsWithEquals` rejects deliberate identity comparisons,
and `ShortVariable` rejects `id`.

### Limits

- **The checks written as regular expressions see text, not syntax**, so a line inside a text
  block could match one as if it were code. None does in any of the code these rules were
  measured on. `EmptyLineAfterBlock`, the one that did (on JSON in a test), is a check of its own
  since 1.4.1, works on the syntax tree, and ignores strings and text blocks; it also lets a
  chained `.call()` follow a closing brace directly.
- **The layering check assumes the layout described under [Packages](#packages)**: a
  single-word root package with the layers directly beneath it. A project laid out
  differently is simply not checked.
- **Checkstyle has no per-line escape configured.** A rule that is wrong for a project has to
  be changed here. PMD honours `// NOPMD` and `@SuppressWarnings("PMD.RuleName")`.
