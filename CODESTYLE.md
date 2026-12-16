# Code style

The style for Java code in projects that inherit this parent POM. It was written down from
measurement rather than from memory: every rule below is a pattern that holds across a reference
application, and held in the same application a year earlier.

Most of it is enforced. `kolich-build-config` carries a Checkstyle configuration and a PMD
ruleset that fail the build on the rules marked **checked** below. The rest is marked
**habit** and is a matter of reading this document.

## How to read this

**Names in the examples.** `Acme` stands for the application's own name, and `foobar` for
whatever the code is about.

**The two tags.** Each rule ends with one of these:

- **checked**: the build fails on it. [Enforcement](#enforcement) lists the check behind each
  rule.
- **habit**: a consistent pattern in the code, but a matter of judgement that no rule can
  decide.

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
- **Dependencies point one way.** Controllers use components, entities, util and exceptions;
  mappers use components, entities and exceptions; components use entities, util and
  exceptions. Nothing imports `controllers` or `mappers`, and `exceptions` imports no other
  layer. *checked: no other layer may import `controllers` or `mappers`, `exceptions` may
  import no other layer, and `util` may not import `components`*
- **Inside a layer, packages are named for the feature**, and the same feature name repeats
  across layers: `components.authentication.twofactor` holds the logic for the data in
  `entities.authentication.twofactor`. *habit*
- **An interface and its implementation share a package.** The exception is an implementation
  tied to a technology, which sits in a package named for it (`components.aws.s3`,
  `components.search.solr`) while the interface stays with the feature. *habit*
- **Package names are single lowercase words**, and the API is versioned by package
  (`controllers.api.v1`, `entities.api.request.v1`). *checked*
- **Packages are small**: most hold three files or fewer. *habit*

### Types

- **Program to an interface.** A component is an interface plus one implementation, and
  interfaces make up a large share of the top-level types. *habit*
- **Every class is `final` or `abstract`.** The base class of an exception family is the only
  kind of class left open. Nested classes follow the same rule. *checked*
- **Abstract classes are named `Abstract…`**. *checked*
- **One constructor.** It takes the class's dependencies, is annotated `@Injectable` on
  components, and only assigns fields. It unwraps what the class needs
  (`s3_ = acmeS3Client.getS3Client()`) rather than keeping the wrapper. Where a second
  constructor exists it is there for tests, marked `@VisibleForTesting`, or it is the
  `(message)` half of an exception's pair. *habit*
- **Fields are set in the constructor, not where they are declared.** An anonymous class has no
  constructor, so its fields are the exception. *checked*
- **Immutable by default.** Instance fields are `final`; the ones that are not almost all
  belong to builders. *checked: a field assigned only in constructors must be `final`*
- **No records, no top-level enums.** Enums are small and nested in the type they describe
  (`Foobar.Type`, `Foobar.Visibility`). *habit*
- **No value-object plumbing.** Classes do not override `equals` or `hashCode`, `toString` is
  overridden only in rare cases, and `instanceof` is not used. Entities are interfaces whose
  implementations are anonymous classes made by a builder, so they are read through their
  getters and are not compared as whole objects. *habit*
- **Interfaces leave out what the language implies.** An interface method is never written
  `public`. Constants carry no modifiers: `String FOOBAR_ENABLED_PROP = "enabled";`, never
  `public static final String`. Nested types are written `final class Builder` and
  `enum Type`, never `public static final class`. The one modifier that is written is `final`
  on parameters, which is why `RedundantModifier` stays off and PMD's `UnnecessaryModifier` does
  the checking. *checked*
- **Default methods do four jobs**, and only these:
  1. A value derived from the interface's own getters: `getFullUri()` returns
     `getBaseUri() + getContextPath()`.
  2. An `…Async` twin of a method that submits it to an `ExecutorService` the caller passes in:
     `addFoobarAsync(foobar, executorService)` runs `addFoobar(foobar)`.
  3. `toBuilder()` on an entity.
  4. A default that a base interface offers its implementations to override, such as the
     content type, charset or status of a response.

  Logic beyond that lives in the implementation. *habit*

The recurring shapes:

| Kind | Shape |
|---|---|
| Component | `FooManager` interface; `@Component public final class AcmeFooManager implements FooManager` |
| Configuration | `FooConfig` interface that declares its property names as constants (`String FOO_ENABLED_PROP = "enabled";`) and one getter per setting; `AcmeFooConfig` reads them |
| Entity | An interface of annotated getters with a nested `final class Builder`. `build()` checks required fields, then returns an anonymous implementation. Nearly every anonymous class in the code is one of these, and there is no hand-written `…Impl` class. See [Builders](#builders) |
| Exception | A base class per family (`AcmeException`, `AcmeApiException`); one `final` subclass per case, with a `(message, cause)` and a `(message)` constructor |
| Controller | Named for the thing it serves, with no suffix: `File`, `Directory`, `Browse`. Shared behaviour sits in an `AbstractAcme…Controller`. Routes follow [Controllers and routes](#controllers-and-routes) |
| Utility | `public final class FooUtils`, static methods, and a private constructor under the comment `// Cannot instantiate` |
| Scheduled job | `FooJob` does the work; `FooJobScheduler` is the component that registers it |
| Thread pool | `@Component public final class AsyncFooThreadPool implements ComponentDestroyable`. A `THREAD_FACTORY` constant built with Guava's `ThreadFactoryBuilder`, with daemon threads named `acme-async-foo-pool-worker-%d`; an `@Injectable` constructor with no parameters that passes `Executors.newFixedThreadPool(…)` to a `@VisibleForTesting` constructor taking the `ExecutorService`; `getExecutorService()`; and `destroy()` shuts the pool down |

#### Builders

The entity shape in more detail. A builder is also how responses, templates and requests are
made.

```java
@JsonDeserialize(builder = Foobar.Builder.class)
public interface Foobar {

    @JsonProperty("path")
    String getPath();

    @JsonProperty("size")
    long getSize();

    @JsonIgnore
    default Builder toBuilder() {
        return new Builder()
                .setPath(getPath())
                .setSize(getSize());
    }

    final class Builder {

        private String path_;
        private long size_;

        @JsonProperty("path")
        public Builder setPath(
                final String path) {
            path_ = path;
            return this;
        }

        @JsonProperty("size")
        public Builder setSize(
                final long size) {
            size_ = size;
            return this;
        }

        public Foobar build() {
            checkNotNull(path_, "Path cannot be null.");
            checkState(size_ >= 0L, "Size must be >= 0.");

            return new Foobar() {
                @Override
                public String getPath() {
                    return path_;
                }

                @Override
                public long getSize() {
                    return size_;
                }
            };
        }

    }

}
```

- **A builder is made with `new Foobar.Builder()`.** No type offers a static `builder()` of its
  own; the `.builder()` calls in the code all belong to library types. *checked*
- **Its setters are named `set…` and return `this`**, never `with…`. *checked: an instance
  method of a `Builder` that returns a `Builder` is named `set…`*
- **A builder that starts from another object is a static factory named `from…` on the
  builder**: `FoobarResponse.Builder.fromFoobar(objectMapper, foobar)`, then any `set…` calls
  that differ, then `build()`. *checked: a static method of a `Builder` that returns one is
  named `from…`*
- **`build()` checks before it builds**: `checkNotNull` on required fields and `checkState` on
  their values, as a paragraph of its own, then it returns the anonymous implementation.
  *habit*
- **JSON names are written out.** Every getter that is serialised carries
  `@JsonProperty("name")`, even where the name matches the getter. An entity that is also read
  from JSON names its builder in `@JsonDeserialize(builder = …)` and puts the same
  `@JsonProperty` on each setter. *checked for entities annotated `@JsonDeserialize`: each
  getter and builder setter carries `@JsonProperty` or `@JsonIgnore`*
- **A member that is not part of the JSON is marked `@JsonIgnore`**, and that is expected
  rather than avoided. `toBuilder()` carries it on every entity that is written as JSON. So do
  the parts of a response that describe how it is sent rather than what it says: its status,
  content type and charset, the `ObjectMapper` it writes itself with, and `write()`.
  `@JsonIgnore` goes above `@Override`. *checked for `toBuilder()` on an interface that uses
  `@JsonProperty`; the rest is a habit*

### Controllers and routes

```java
@Route(value = "^/api/v1/foobar/(?<username>[a-zA-Z0-9]+)$",
        methods = GET)
public FoobarResponse getFoobarInHomeDirectory(
        @Path("username") final String username,
        final Session session) {
    return getFoobar(username, FoobarManager.ROOT_PATH, session);
}

@Route(value = "^/api/v1/foobar/(?<username>[a-zA-Z0-9]+)/(?<path>[a-zA-Z0-9\\-._~%!$&'()*+,;=:@/]*)$",
        methods = GET)
public FoobarResponse getFoobar(
        @Path("username") final String username,
        @Path("path") final String path,
        final Session session) {
    final String normalizedPath = normalizePath(username, path);

    final Foobar foobar = foobarManager_.getFoobarAtPath(normalizedPath);
    if (foobar == null) {
        throw new ApiNotFoundException("Found no foobar at path: " + normalizedPath);
    } else if (userIsNotOwner(foobar, session)) {
        throw new ApiForbiddenException("Authenticated user is not the owner of foobar: "
                + normalizedPath);
    }

    return FoobarResponse.Builder.fromFoobar(objectMapper_, foobar)
            .build();
}
```

- **A regular-expression route is written anchored at both ends**, `^…$`. The anchors change
  nothing, since Curacao's default matcher already matches the whole path, and a route may as
  well be a plain path or use another matcher such as `CuracaoAntPathMatcher`. *habit*
- **Parts of the URL are named groups**, bound to parameters with `@Path`: `(?<username>…)`,
  `(?<path>…)`. No route uses a numbered group. *habit*
- **API routes name their HTTP methods; page routes rarely do.** Every route under `/api/`
  gives `methods =` on a line of its own below the expression, with the method statically
  imported (`GET`, `POST`). A page route usually relies on the default `GET`. *checked: a route
  under `/api/` gives `methods`*
- **A route usually returns an object**: a `…Response` entity, a `FreeMarkerContent` page or a
  status code alone. Curacao turns it into the response, and a failure is thrown as an
  `Api…Exception` for its status. A route that has to write the response itself, such as a
  streamed download or a redirect, takes `HttpResponse` and `AsyncContext` and returns `void`;
  that is an accepted shape whenever the route needs it. *habit*
- **The session is a parameter, and `null` means anonymous.** A route that cares who is
  calling takes `final Session session` after its path and body parameters; only
  `HttpResponse` and `AsyncContext` come after it. Who may do what is decided by guard clauses
  at the top of the method, which throw. *checked: in a route, only `HttpResponse` and
  `AsyncContext` may follow a `Session` parameter*
- **A user's home directory and a path under it are two routes**, and the home route calls the
  path route with the root path. *habit*

### Naming

- **Types are about three words long and end in a role.** The common endings are `Manager`,
  `Config`, `Response`, `Mapper`, `Exception` and `Request`. *habit*
- **The application's name as a prefix marks its own implementation** of an interface or a
  wrapper around a library type: `AcmeCookieManager implements CookieManager`,
  `AcmeS3Client`. When the implementation is tied to a technology, that goes in the name too:
  `AcmeS3ApiKeyManager`, `AcmeTypesafeAwsConfig`. *habit*
- **No class is named for its interface plus `Impl`.** An implementation is named for what
  makes it distinct: `AcmeS3ApiKeyManager`, not `ApiKeyManagerImpl`. *checked*
- **Instance fields end in an underscore**, so `this.` is never written and a parameter can
  never hide a field. *checked*
- **Constants are `UPPER_SNAKE` and end in what they are**: `_PROP`, `_PATH`, `_PREFIX`,
  `_FORMAT`, `_NAME`, `_FIELD`, `_ATTR`. *naming checked; endings are a habit*
- **The logger is `private static final Logger LOG`**, one per class. *checked*
- **A static field that is not `final` is named like a constant**, in upper case. Main code
  has none; they appear only in tests, for state JUnit's class lifecycle needs: a `@TempDir
  static Path TEMP`, or a `private static Server SERVER` started in `@BeforeAll` and stopped
  in `@AfterAll`. *checked*
- **A variable is named after its type** (`final AcmeConfig acmeConfig`). Strings and
  primitives are named for their meaning (`normalizedPath`, `bucketName`). *habit*
- **Names are spelled out.** One- and two-letter locals are for loop counters. Lambda
  parameters are the exception: single letters are usual (`r`, `e`, `c`). *habit*
- **Methods start with a verb**: `get`, `set` (mostly on builders), `build`, `delete`, then
  `create`, `sign`, `list`, `extract`, `update`. Boolean methods are split between `get…`,
  `is…` and `has…`; there is no single rule. *habit*

### Order inside a type

- **Static fields, instance fields, constructors, methods, nested types.** *checked, apart from
  where nested types go*
- **Public methods first, private helpers after**: no public, protected or package-private
  method follows a private one. *checked*
- **Fields are grouped by blank lines** into ones and twos that belong together. *habit*

## Inside a method

### Declarations

- **Everything is `final`**: parameters, locals, catch parameters and for-each variables. The
  only non-final locals are counters and accumulators that are reassigned. *checked*
- **Interface and abstract methods declare `final` parameters too.** *checked*
- **The type is always written out.** `var` is never used. *checked*
- **A local is initialised where it is declared.** *habit*
- **A call chain is not passed as an argument.** Each step gets a named `final` local:
  `final HttpRequest request = context.getRequest();` then `isAllowed(request.getHeader(HOST))`,
  not `isAllowed(context.getRequest().getHeader(HOST))`. Don't be afraid of local variables.
  A single call as an argument is fine, and so are a two-call chain from a type
  (`Instant.now().plusSeconds(1L)`), builders and streams, a call on an `Optional`
  (`client.get().getId()`), an `Optional` unwrapped (`a.getB().orElse(null)`), a value turned
  into a string or a number (`a.getB().toString()`, `a.getB().doubleValue()`), and the
  arguments of assertions and `LOG` calls. *checked as an argument; chains elsewhere are a habit*

### Preconditions and null

- **Arguments are checked at the top of the method with `checkNotNull`**, statically
  imported from Guava, never qualified and never `Objects.requireNonNull`. Every call carries a
  message, and the message reads `"<Thing> cannot be null."`. A message ends in punctuation
  (`.`, `?`, `!` or a closing bracket), or in `": %s"` when it ends with the value. *static
  import, message and ending checked. `Objects.requireNonNull` is not forbidden, because a
  library without Guava has nothing else*
- **Each precondition has one job.** `checkNotNull` checks that an argument is there,
  `checkArgument` that an argument's value is allowed (`maxRetries > 0`), and `checkState` that
  an object's own fields are, most often in a builder's `build()`. *habit*
- **The checks form their own paragraph**: consecutive checks are never separated, and an
  empty line follows the preconditions that open a method or constructor. *the empty line is
  checked*
- **`null` is a normal return value, and it is labelled.** A method that can return null,
  directly or from a conditional, is annotated `@Nullable`; an interface method whose
  implementation can return null is annotated by hand. *checked for the method that returns
  null; the interface method it implements is annotated by hand*
- **`Optional` is used only where a library's interface demands it.** Code that implements such
  an interface returns `Optional`; everywhere else an absent value is `@Nullable`. *habit*
- **`x == null`, never `null == x`.** *checked*
- **Constants go on the left of `equals`**: `CONSTANT.equals(value)`, never
  `value.equals(CONSTANT)`. Enums are compared this way too:
  `Foobar.Type.FILE.equals(foobar.getType())`. `Objects.equals` is not used. *checked for
  literals and constants*
- **`Boolean` objects go through `BooleanUtils`** (`isTrue`, `toBooleanDefaultIfNull`) and
  strings through `StringUtils.isBlank`, rather than hand-written null checks. *habit*

### Control flow

- **Guard clauses.** Most `if` statements end by leaving the method or loop, and most have no
  `else`. *habit*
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

  A plain `else` after a branch that exits is rare, and allowed:
  `if (session == null) { throw ...; } else { return ...; }` is fine. *habit*
- **No `switch`**, neither statements nor expressions. *habit*
- **Conditional expressions are rare** and never nested. *nesting is checked*
- **Shallow nesting.** No `if` is nested more than two deep, no `try` or `for` more than
  one, and most method bodies do not branch at all. *checked; see [Size](#size)*
- **Short methods.** A typical method body is a few lines. *checked as a ceiling; see
  [Size](#size)*
- **Loops are few.** Streams are preferred, and a stream usually ends in a Guava collector.
  *habit*

### Size

Ceilings sit a little above the largest case in the reference application. They are there to
stop the outlier, not to describe the usual case. *checked*

| Measure | Ceiling |
|---|---|
| Method or constructor length, lines | 100 |
| Method parameters | 8 |
| Constructor parameters | 12 |
| Cyclomatic complexity of a method | 15 |
| `if` nesting depth | 2 |
| `try` and `for` nesting depth | 1 |
| Operators in one boolean expression | 3 |
| Anonymous class length, lines | 60 |
| File length, lines | 500 |
| Steps in one paragraph | 5 |

### Errors

- **`catch (final Exception e)`.** The parameter is `e`, or `f` for a catch nested in another,
  and the type caught is usually `Exception` itself. *name checked*
- **A catch block logs and returns a safe value**, logs and carries on, or wraps and
  rethrows. An empty catch block always holds a comment saying so. *checked for the comment*
- **Failures are thrown as the application's own exceptions**, chosen for the HTTP status
  they map to (`ApiNotFoundException`, `ApiForbiddenException`, …). Every `throw` constructs
  one; no JDK exception is thrown from main code. *checked in part: `RuntimeException`,
  `Exception`, `Error`, `Throwable` and `NullPointerException` may not be thrown directly*
- **An exception message takes one of two forms**: a label that ends in `": "` followed by the
  value (`"Found no foobar at path: " + normalizedPath`), or a complete sentence that ends in
  a full stop (`"Parts cannot be empty."`). Most open by saying what went wrong:
  `Found no …`, `Failed to …`, `User not …`. An exception that wraps another passes the cause
  last. *habit*
- **A failure is logged as `"Failed to <do something>: {}"`**, with the value last and the
  exception after it. *habit*
- **A `throws` clause names one type**, and it is usually `Exception`. *checked*

### Threads and resources

- **No hand-written locking.** `synchronized` is not used, and `volatile` and the atomic types
  are rare. Work that runs in the background goes to a thread-pool component (see the
  [shapes](#types)); no code starts a `Thread` of its own or calls `Executors` outside one.
  *habit*
- **A long-lived resource belongs to a component**, such as an SDK client, a thread pool or a
  search server, and is closed in that component's `destroy()`, which comes from
  `ComponentDestroyable`. `finally` is not used. *habit*
- **Times and dates are `java.time`.** `java.util.Date` appears only where a library's API takes
  one. *habit*

### Collections, strings, numbers and logging

- **Guava immutable collections**: `ImmutableList.builder()`, `ImmutableSet.of(…)`,
  `.collect(ImmutableList.toImmutableList())`. No JDK collection is constructed anywhere
  (no `new ArrayList`, `new HashMap`, …). A stream is always collected with Guava's immutable
  collectors, never the JDK's: not the mutable `Collectors.toList()`, `toSet()` or `toMap()`,
  and not the unmodifiable `Collectors.toUnmodifiableList()` or `Stream.toList()` either.
  *checked*
- **Messages are concatenated, with the value last**:
  `"Found no file resource at path: " + normalizedPath`. `String.format` is kept for
  messages with more than one value. *habit*
- **Log messages are sentences that end in the value**: capitalised, ending in `{}`, written as
  `"Something happened: {}"`. Arguments are passed as parameters, never concatenated, and
  nothing is written to `System.out`. *capital letter, placeholder count, no concatenation and
  no `System.out` checked; the rest habit*
- **`warn` is the working level**, then `debug`, `error` and `info`. *habit*
- **Named constants over inline literals** for strings that mean something. Inline numbers are
  almost always `0` or `1`. *habit*
- **Long literals end in an upper-case `L`** (`0L`, never `0l`), and a number of five or more
  digits in main code is grouped with underscores: `10_000`, `1_073_741_824L`. *the `L` is
  checked; the grouping is a habit*

### Lambdas

- **Expression bodies, no parentheses around a single parameter, no parameter types.**
  *parentheses checked*
- **Anonymous classes are used on purpose**, for entities (see above), not as a substitute
  for lambdas. *habit*

## Layout

### The file

1. The 25-line licence header. *checked*
2. `package`, then imports in three groups separated by one blank line: everything else;
   then `javax` followed by `java`; then static imports. Each group is sorted. *checked*
3. One top-level type, `public`, named for the file. *checked*

Static imports are used for things that read as part of the language: `checkNotNull`, the
HTTP methods and status codes (`GET`, `SC_NOT_FOUND`), builder entry points (`newJob`) and
the project's own utility functions (`normalizePath`). There is no static star import. *checked*

A helper from the application's own `*Utils` classes is always statically imported:
`normalizePath(username, path)`, never `PathUtils.normalizePath(username, path)`. Helpers from
other libraries (`StringUtils.isBlank`) and the application's own factories
(`ResourceResponse.Builder.fromResource`) stay qualified. *checked for classes named `…Utils`
or `…Util`; a static helper on a class with any other name is a habit*

### Lines and indentation

- **Four spaces; eight for a continuation line.** No tabs, no trailing whitespace. *checked*
- **The limit is 120 columns, and it is rarely approached.** Most lines are well under 100.
  *checked at 120*
- **Braces always, opening brace at the end of the line**, `} else {` and `} catch (` on one
  line. *checked*

### Blank lines

This is where the code is most recognisable: blank lines are frequent, and they carry meaning.

- **A type's body is padded**: a blank line after the opening brace and before the closing
  one. Nested types are padded too, apart from a short enum. *checked for top-level types and
  for nested classes and interfaces*
- **A method's body is not**: no blank line after its opening brace or before its closing
  one. The same holds for anonymous classes, lambdas and the blocks of control statements. A
  comment counts as content, so an empty line may separate the last statement from a trailing
  comment. *checked*
- **A block is followed by a blank line.** After the closing brace of an `if`, a loop or a
  `try`, the next statement starts a new paragraph. Another closing brace, a `case` label or a
  chained `.call()` may follow directly. *checked*
- **Short paragraphs.** One to three statements between blank lines is usual. A variable is
  declared, a blank line follows, the next thing happens. *habit*
- **A paragraph does one thing.** Its long paragraphs are all runs of one kind of statement: a
  constructor assigning its fields, a column of assertions, `doc.addField(...)` repeated. So
  paragraphs are measured in steps, where a run of statements of one kind is one step:
  consecutive declarations, consecutive assignments, consecutive unqualified calls (statically
  imported preconditions or assertions), or consecutive calls on the same receiver
  (`sb.append(...)`). Every other statement is a step of its own. No paragraph takes more than
  five steps. *checked as a ceiling of five steps*
- **A declaration and the `if` that tests it stay together.** *habit*
- **The return that ends a method shares its paragraph with at most one statement.** Either the
  return stands alone after an empty line, or it follows directly the one statement that
  produces what it returns:

  ```java
  final Path cachedResource = generateCachedResourcePath(resourcePath);
  return Files.exists(cachedResource);
  ```

  Once a method has some length the return usually stands alone after an empty line. Early
  returns from guard clauses, and returns at the end of nested blocks, follow directly.
  *checked for the return that ends a method*
- **Never two blank lines in a row.** *checked*

### Wrapping

- **Parameters start on a new line, one per line, indented eight**, with the closing
  parenthesis and the brace on the last one. This holds even for a single parameter.
  *checked*
- **A chain of calls breaks before each dot.** Two calls stay on one line, three usually
  break, and four or more always do. *when to break is a habit*
- **Once a chain is broken, every later call gets its own line.** The calls on the line where
  the chain starts may share it, so a chain can open with
  `credentialFile.getCredentials().stream()`; from the first dot that starts a line, each call
  starts its own. A call may follow the closing brace of a lambda or anonymous class argument
  directly, as in `}).join()`; a call after that one starts its own line again. A chain that
  wraps only inside an argument list is not broken. *checked*
- **A wrapped call keeps its first argument on the opening line.** For a log statement that
  means the message first and the values below it. *habit*
- **Operators lead the continuation line**: `+`, `&&` and `||`. *checked*
- **A wrapped assignment breaks after the `=`** or inside the expression, never before the
  `=`. *checked*
- **A wrapped conditional expression puts `?` and `:` at the start of the line.** *checked*

### Annotations

- **One per line above a declaration.** *checked*
- **Inline on a parameter**: `@Path("username") final String username`. *habit*
- **`@Nullable` and `@Nonnull` come before `@Override`.** *checked*

## Comments and Javadoc

- **Code is mostly left to speak for itself.** Comments are sparse. *habit*
- **Javadoc is the exception, not the rule.** Few public methods, interface methods or
  classes carry it, and constructors never do. The one place it is expected is on `protected`
  members of abstract classes. *habit*
- **When Javadoc is written it explains why**, in prose. It is always spread over several
  lines, ends in a full stop, and uses `{@link}` and `{@code}` rather than `@param` and
  `@return`. *the multi-line form, and the absence of `@param` and `@return`, are checked*
- **Line comments are sentences**: `// ` with a space, a capital letter and usually a full
  stop. A comment sits on its own line, after a blank line, directly above the code it
  explains. *the space and the capital letter are checked; a comment that starts with a name,
  such as an identifier, a call or a URL, keeps that name's case*
- **An aside in a comment is set off with a spaced hyphen**, ` - `, rather than an em dash.
  *habit*
- **Trailing comments are rare and short** (`// Fire now!`). No `/* */` comments inside
  code. *habit*
- **No `TODO`, `FIXME` or `XXX`.** Work left to do is not recorded in the code. *checked*

## Tests

- **Test classes end in `Test`** and are `final` unless they are a shared `Abstract…Test`
  base. *checked: a class with `@Test` methods ends in `Test`, and every class is `final` or
  `abstract`*
- **Test methods are named for the behaviour and end in `Test`**:
  `browseUserRootUnauthenticatedTest`. *checked*
- **Test methods are `public void`** and usually declare `throws Exception`, although JUnit 5
  needs neither the `public` nor the clause. *`public` checked; the `throws` clause a habit*
- **Each test builds what it needs.** Mocks are locals made with `Mockito.mock(…)` inside the
  test, set up with `Mockito.when(…)` and checked with `Mockito.verify(…)`, all called by the
  class name. There is no `@Mock`, `@InjectMocks` or Mockito extension, and `@BeforeEach` is
  rare. *checked: no Mockito annotations or extension; the rest is a habit*
- **The class under test is made with its constructor**, `new Browse(acmeConfig_,
  foobarManager, foobarFilter)`, without starting the server or the component container.
  Shared fixtures, such as a configuration or a template renderer, live in fields of an
  `Abstract…Test` base. *habit*
- **Assertions are JUnit 5's, statically imported**: `assertEquals`, `assertTrue`,
  `assertNull`, `assertThrows`. No `assertThat`, Hamcrest or AssertJ. The expected value comes
  first, and assertion messages are rare. *checked: assertions are statically imported, and
  Hamcrest and AssertJ are not imported*
- **Test data is JSON** under `src/test/resources/mock/<feature>/`, with `foobar` names, read
  into entities by a helper on the `Abstract…Test` base. *habit*
- **No nested or display-named tests**, and no parameterised ones either. *nested and
  display-named checked; parameterised tests are a habit, since other applications use them*
- **The same layout rules apply**: every local is `final`, bodies are padded the same way,
  parameters wrap the same way. *checked*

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

The rules that `config.xml` writes as XPath queries, regular expressions or configured standard
checks are tested the same way: `ConfigXmlRulesTest` takes each one out of `config.xml` by its id
and runs it over an input file. Positional steps in those queries skip comment nodes, so a
comment above a statement does not hide it from a rule.

### Which check enforces what

A violation names the check that raised it. Names in plain type are Checkstyle; names
marked (PMD) are PMD rules.

| Rule in this document | Checks |
|---|---|
| Layers and their dependencies | `ImportControl` |
| Interfaces leave out implied modifiers | `UnnecessaryModifier` (PMD) |
| Builders and JSON names | `BuilderSetterName`, `BuilderFactoryName`, `NoStaticBuilderMethod`, `JsonPropertyOnGetters`, `JsonPropertyOnSetters`, `ToBuilderJsonIgnore` |
| Routes | `ApiRouteMethods`, `SessionParameterLast` |
| Classes are `final` or `abstract`; abstract classes are named `Abstract…`; test classes end in `Test` | `FinalOrAbstractClass`, `FinalClass`, `ClassNamingConventions` (PMD) |
| Immutable by default | `ImmutableField` (PMD) |
| Utility classes | `HideUtilityClassConstructor` |
| Class names | `NoImplClasses`, `TypeName`, `ClassNamingConventions` (PMD) |
| Field, constant and logger names | `MemberName`, `ConstantName`, `FieldNamingConventions` (PMD), `LoggerName`, `LoggerModifiers`, `MoreThanOneLogger` (PMD), `HiddenField`, `NoThisQualifier` |
| Order inside a type | `DeclarationOrder`, `ConstructorsDeclarationGrouping`, `FieldDeclarationsShouldBeAtStartOfClass` (PMD), `PrivateMethodsLast` |
| Fields assigned in the constructor | `InstanceFieldAssignedInConstructor` |
| Everything is `final`; types written out | `FinalParameters`, `FinalParametersWithoutBody`, `FinalLocalVariable`, `NoVar` |
| No call chain as an argument | `ChainedCallArgument` |
| Preconditions | `StaticImportPreconditions`, `PreconditionMessage`, `PreconditionMessageEnding`, `PreconditionParagraph` |
| `null` and `equals` | `NullableReturn`, `NullOnTheRight`, `EqualsAvoidNull`, `ConstantOnTheLeftOfEquals`, `LiteralsFirstInComparisons` (PMD) |
| Conditional expressions | `NoNestedTernary`, `ConditionalWrap` |
| Size and nesting | `MethodLength`, `ParameterNumber`, `ConstructorParameterNumber`, `CyclomaticComplexity`, `NestedIfDepth`, `NestedTryDepth`, `NestedForDepth`, `BooleanExpressionComplexity`, `AnonInnerLength`, `FileLength` |
| Errors | `CatchParameterName`, `EmptyCatchBlock`, `ThrowsCount`, `IllegalThrows`, `AvoidThrowingRawExceptionTypes` (PMD), `AvoidThrowingNullPointerException` (PMD) |
| Numbers | `UpperEll` |
| Collections | `IllegalInstantiation`, `IllegalType`, `GuavaImmutableCollectors`, `IllegalImport` (statically imported JDK collectors), `LooseCoupling` (PMD) |
| Logging | `LogMessageStartsWithCapital`, `NoLogConcatenation`, `InvalidLogMessageFormat` (PMD), `SystemPrintln` (PMD) |
| Lambdas | `UnnecessaryParentheses`, `LambdaParameterName` |
| The file and its imports | `Header`, `OuterTypeFilename`, `OneTopLevelClass`, `CustomImportOrder`, `StaticImportHelpers`, `NoStaticStarImport`, `UnusedImports`, `RedundantImport`, `IllegalImport` |
| Lines and indentation | `Indentation`, `LineLength`, `FileTabCharacter`, `NeedBraces`, `LeftCurly`, `RightCurly` |
| Blank lines | `TypeBodyStartsWithEmptyLine`, `TypeBodyEndsWithEmptyLine`, `NestedTypeBodyStartsWithEmptyLine`, `UnpaddedBlock`, `EmptyLineAfterBlock`, `EmptyLineSeparator` |
| Paragraphs | `ParagraphLength`, `ReturnParagraph` |
| Wrapping | `ParametersStartOnANewLine`, `OneParameterPerLine`, `NoLeadingCloseParenthesis`, `OperatorWrap`, `AssignmentWrap`, `SeparatorWrap`, `ChainedCallWrap` |
| Annotations | `AnnotationOnItsOwnLine`, `NullabilityAnnotationBeforeOverride` |
| Comments and Javadoc | `NoTodoComment`, `CommentCapital`, `NoParamOrReturnTags`, `SpaceAfterCommentSlashes`, `NoSingleLineJavadoc`, `InvalidJavadocPosition`, `JavadocContentLocation`, `JavadocMissingLeadingAsterisk`, `JavadocMissingWhitespaceAfterAsterisk` |
| Tests | `MethodNamingConventions` (PMD), `TestMethodPublic`, `StaticImportAssertions`, `TestFrameworks` |

The configuration also carries general correctness checks that are not style, such as
`StringLiteralEquality`, `InnerAssignment`, `ParameterAssignment` and
`UnusedLocalVariable`.

### What is not enforced

- The design: interface-first components, the entity, builder, configuration and thread-pool
  shapes, which layer and feature package a class belongs in, and what it is called.
- How routes are written beyond what is checked: named groups, `methods =` on its own line,
  and returning an object.
- What default methods are for.
- Where a paragraph should break, beyond the five-step ceiling and the rule for the final
  return.
- Guard clauses, the `else if` chains, and the avoidance of `switch` and conditional
  expressions.
- Which precondition to use, how exception messages are worded, and how resources are closed.
- How much to comment, and that Javadoc explains why rather than restating the signature.
- Name length, and naming a variable after its type.
- When to break a call chain, and how argument lists are broken.
- How tests are put together beyond the imports: local mocks, constructors instead of a
  container, the expected value first, and JSON test data.
- The habits other applications in the family do not share, and so are left to this document:
  no `switch`, `finally`, `instanceof`, records, top-level enums, `Optional`, `synchronized` or
  `volatile`; no `/* */` comments in code; no JDK collection factories such as `List.of`;
  digit grouping; the wording of exception messages.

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
