# TypedIds

This library provides base classes and tooling to easily and safely create immutable typed Value Object IDs (VO-IDs) internally backed by a UUIDv7 or bigint.

Contributions for serialization libraries, other ORMs, alternative JPA implementations or anything else are welcome.

## Why?

[Blog: Specialized Value Objects for entity identifiers](https://filip-prochazka.com/blog/specialized-value-objects-for-entity-identifiers)

## Installation

For seamless type support in Hibernate ORM, you should pick one of the following variants:

| Hibernate Version             | Artifact                                                                                                             |
|-------------------------------|----------------------------------------------------------------------------------------------------------------------|
| 7.2, 7.3, 7.4                 | [org.framefork:typed-ids-hibernate-72](https://central.sonatype.com/artifact/org.framefork/typed-ids-hibernate-72)   |

For Hibernate ORM 8.0, the repository contains `typed-ids-hibernate-80`, built and tested against Hibernate ORM 8.0.0.CR3. It is not published, because Hibernate ORM 8.0 is not GA yet.

Find the latest version in this project's GitHub releases or on Maven Central.

If you want just the plain base classes without ORM support, you can install just the [org.framefork:typed-ids](https://central.sonatype.com/artifact/org.framefork/typed-ids).

For JSON (de)serialization, pick the artifact matching your serialization library. The core `typed-ids` artifact no longer bundles any of these, so you have to add the one you need explicitly:

| Serialization library | Artifact                                                                                                                                         |
|-----------------------|--------------------------------------------------------------------------------------------------------------------------------------------------|
| Jackson 2.x           | [org.framefork:typed-ids-jackson2](https://central.sonatype.com/artifact/org.framefork/typed-ids-jackson2)                                        |
| Jackson 3.x           | [org.framefork:typed-ids-jackson3](https://central.sonatype.com/artifact/org.framefork/typed-ids-jackson3)                                        |
| Gson                  | [org.framefork:typed-ids-gson](https://central.sonatype.com/artifact/org.framefork/typed-ids-gson)                                                |
| Kotlin Serialization  | [org.framefork:typed-ids-kotlinx-serialization](https://central.sonatype.com/artifact/org.framefork/typed-ids-kotlinx-serialization)              |

Minimum supported Java is 17.

### Supported versions

typed-ids 1.x supports Spring Boot 4.0.1 – 4.2.x, Spring Framework 7 and Hibernate ORM 7.2 – 7.4.

### Spring Boot 3, Spring Framework 6 and Hibernate ORM 6.x, 7.0, 7.1

Older Spring Boot (3.x), Spring Framework (6.x) and Hibernate ORM (6.x, 7.0, 7.1) versions are supported by the 0.12.x line, maintained on the [`release-0.x`](https://github.com/framefork/typed-ids/tree/release-0.x) branch.
That line receives bug fixes but no new features. Its README lists the artifacts for those versions, including `typed-ids-hibernate-61`, `-62`, `-63`, `-70`, `typed-ids-spring-6` and the starters `typed-ids-spring-boot-30` … `-35`.

### Migrating from 0.11 to 0.12

0.12 splits the JSON integrations and the SpringDoc/OpenAPI wiring into dedicated artifacts. The change is build-file-only — no code, package, or class name changed — but if you relied on the integrations that core used to bundle, you have to add the new artifact, otherwise the integration silently disappears:

| If in 0.11 you relied on…                                            | In 0.12 add…                                                                                                                                             |
|----------------------------------------------------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------|
| Jackson auto-registration via `ServiceLoader` (bundled in core)      | `org.framefork:typed-ids-jackson2` — **without it the Jackson module is no longer on the classpath and auto-registration stops working**                 |
| the Gson type adapters (bundled in core)                             | `org.framefork:typed-ids-gson`                                                                                                                           |
| the Kotlin Serialization support (bundled in core)                   | `org.framefork:typed-ids-kotlinx-serialization`                                                                                                          |
| `org.framefork:typed-ids-openapi-swagger-jakarta`                    | `org.framefork:typed-ids-openapi-swagger2` (renamed; same packages and classes; exists only in 0.12.x), or `org.framefork:typed-ids-openapi-swagger3` on swagger-core 3.x, which is the only one in 1.x and needs SpringDoc 3.2.1 or newer — neither brings swagger-core any more, so declare it yourself unless SpringDoc brings it |
| `org.framefork:typed-ids-openapi-springdoc`                          | `org.framefork:typed-ids-openapi-swagger2` (exists only in 0.12.x), or `org.framefork:typed-ids-openapi-swagger3` on swagger-core 3.x, the only one in 1.x (the Spring Boot auto-config is now folded into them) — the `typed-ids-openapi-springdoc` artifact is gone; it brought SpringDoc transitively, so also declare your SpringDoc starter yourself |

### Spring Boot starters

If you are on Spring Boot, you can skip picking the individual Hibernate / Jackson / OpenAPI artifacts and depend on a single per-minor starter that aggregates the right ones (the Hibernate module, `typed-ids-jackson3`, the Spring converters `typed-ids-spring-7`, and `typed-ids-openapi-swagger3`) for your Boot version:

| Spring Boot range | Starter                                                                                                                             | Hibernate module         | Hibernate floor | Jackson |
|-------------------|-------------------------------------------------------------------------------------------------------------------------------------|--------------------------|-----------------|---------|
| 4.0.1 – 4.0.x     | [org.framefork:typed-ids-spring-boot-40](https://central.sonatype.com/artifact/org.framefork/typed-ids-spring-boot-40)              | `typed-ids-hibernate-72` | 7.2.0           | 3.x     |
| 4.1.x             | [org.framefork:typed-ids-spring-boot-41](https://central.sonatype.com/artifact/org.framefork/typed-ids-spring-boot-41)              | `typed-ids-hibernate-72` | 7.4.1           | 3.x     |
| 4.2.x             | [org.framefork:typed-ids-spring-boot-42](https://central.sonatype.com/artifact/org.framefork/typed-ids-spring-boot-42)              | `typed-ids-hibernate-72` | 7.4.15          | 3.x     |

The Hibernate module column is the typed-ids module the starter pulls; the Hibernate floor is the `hibernate-core` version the starter pins. Each starter also pins Hibernate, Jackson and Spring Framework floors, so a build without the Spring Boot BOM still gets at least those: the versions the first release of its Boot minor manages, or the version the typed-ids modules it pulls declare when that one is higher.

There is deliberately no starter for the Spring Boot **4.0.0** orphan patch (its dependency management pins an older Jackson 3 / Hibernate 7 combination). typed-ids 1.x does not support Boot 4.0.0: bump to **≥ 4.0.1** and use `typed-ids-spring-boot-40`. The 0.12.x line still has `typed-ids-hibernate-70` for it.

The starters pull neither SpringDoc nor a JSON library themselves — you keep bringing your own Spring Boot starters (`spring-boot-starter-data-jpa`, `spring-boot-starter-web`, a SpringDoc starter, etc.). Spring Boot 4 discovers the Jackson 3 module automatically.

## Hibernate type mapping

The library tries to make sure your data is stored with the types best fit for the job.
In some cases, that means changing the default DDL that Hibernate uses for the `SqlTypes.UUID` jdbc type.

| Database            | Database Type for UUID                         |
|---------------------|------------------------------------------------|
| PostgreSQL          | `uuid`                                         |
| MySQL               | `binary(16)`                                   |
| MariaDB 10.7+       | `uuid`                                         |
| MariaDB before 10.7 | `binary(16)`                                   |
| other               | whatever Hibernate uses as the dialect default |

The library only sets the type if there is no JDBC type for `SqlTypes.UUID` already set,
which means that if you want to use something different you should be able to do so using a custom `org.hibernate.boot.model.TypeContributor`.

## Database-generated identifiers and ORM Entities

An `ObjectBigIntId` can be generated by the database via the `@GeneratedValue` annotation. This pattern is not supported for `ObjectUuid`.
The tests cover these strategies on PostgreSQL, MySQL and MariaDB:

* `SEQUENCE`, and `AUTO`, which Hibernate resolves to a sequence for these ids: the library replaces Hibernate's sequence generator with its own, which generates the values the same way and wraps them in your id type.
  On MySQL, which has no sequences, Hibernate emulates them with a table.
  The sequence name, initial value, increment and optimizer that you configure with `@SequenceGenerator` or `@GenericGenerator` apply.
* `IDENTITY`: Hibernate's own identity generator creates the id in an identity column, and the library only maps the type.

`GenerationType.TABLE` is not supported. The application starts, but the first `persist` of such an entity fails with `IdentifierGenerationException: Unknown integral data type for ids`.
The library passes any other custom generator to Hibernate unchanged, and there are no tests for that.

## Application-generated identifiers and ORM Entities

One of the primary goals of this library is to enable generated typed IDs _in application code_ - specifically in entity constructors.

Being able to generate identifiers in app code solves many problems around application design and architecture by getting rid of the dependency of entity on the database.
The classic approach is to let the database generate the identifiers, which is perfectly fine if you prefer that, but it breaks entity state because until you persist them they're invalid and incomplete.
But when you generate the ID at construction time, the entity is valid from the first moment.
The only way to do this reliably is to generate random identifiers so that you don't get conflicts when persisting the entities,
but using perfectly random values has its problems - see [UUID as a primary key](#uuid-as-a-primary-key) for a solution.

This pattern is supported for both `ObjectUuid` and `ObjectBigIntId`.

### Supported random identifier generation strategies

This library supports several libraries for generating the IDs in the JVM but does not pull them in, instead it expects you to pick one and add it yourself.

* UUIDs with [`com.fasterxml.uuid:java-uuid-generator`](https://central.sonatype.com/artifact/com.fasterxml.uuid/java-uuid-generator/versions) (see [project homepage](https://github.com/cowtowncoder/java-uuid-generator))
* BigInts/longs with [`io.hypersistence:hypersistence-tsid`](https://central.sonatype.com/artifact/io.hypersistence/hypersistence-tsid/versions) (see [project homepage](https://github.com/vladmihalcea/hypersistence-tsid))

If you want to use a different library, the `$Generators.setFactory()` extension point should hopefully be self-explanatory.

## UUID as a primary key

The `ObjectUuid.randomUUID()` generates [UUIDv7](https://www.toomanyafterthoughts.com/uuids-are-bad-for-database-index-performance-uuid7/#uuid-7-time-ordered) instead of Java's default UUIDv4.
The UUIDv4 is not well suited to be used in indexes and primary keys due to performance reasons.
The UUIDv7, while still larger than plain `long`, does not suffer from the performance problems that UUIDv4 has, and can be safely used for primary keys.

In case you don't like the default generator, you can opt to replace it using `ObjectUuid.Generators.setFactory(UuidGenerator.Factory)`.
It might come in handy in tests where you might want to use a deterministic generator.

Some additional resources:

* [Illustrating Primary Key models in InnoDB and their impact on disk usage - Percona Blog](https://www.percona.com/blog/illustrating-primary-key-models-in-innodb-and-their-impact-on-disk-usage/)
* [GUID/UUID Performance Breakthrough - Rick James](https://mysql.rjweb.org/doc.php/uuid)
* [MySQL InnoDB Primary Key Choice: GUID/UUID vs Integer Insert Performance - KCCoder](https://kccoder.com/mysql/uuid-vs-int-insert-performance/)
* [Unreasonable Defaults: Primary Key as Clustering Key - Use The Index, Luke](https://use-the-index-luke.com/blog/2014-01/unreasonable-defaults-primary-key-clustering-key)
* [SQL server full-text index and its stop words - Jiangong Sun](https://jiangong-sun.medium.com/sql-server-full-text-index-and-its-stop-words-492b0b589bff)
* [MySQL UUIDs – Bad For Performance - Percona Blog](https://www.percona.com/blog/uuids-are-popular-but-bad-for-performance-lets-discuss/)
* [Choose the right primary key to save a large amount of disk I/O - Too Many Afterthoughts](https://www.toomanyafterthoughts.com/primary-key-random-sequential-performance/)
* [UUID vs Bigint Battle! - Scaling Postgres 302](https://www.scalingpostgres.com/episodes/302-uuid-vs-bigint-battle/)

## Usage: ObjectUuid

This base type is designed to wrap a native UUID, and allows you to expose any utility functions you may need.
The following snippet is the standard boilerplate, but you may opt to skip some of the methods, or add a few custom ones.

```java
public record User(Id id)
{

    public static final class Id extends ObjectUuid<Id>
    {

        private Id(final UUID inner)
        {
            super(inner);
        }

        public static Id random()
        {
            return ObjectUuid.randomUUID(Id::new);
        }

        public static Id from(final String value)
        {
            return ObjectUuid.fromString(Id::new, value);
        }

        public static Id from(final UUID value)
        {
            return ObjectUuid.fromUuid(Id::new, value);
        }

    }

}

// ...

var user = new User(Id.random());
```

With Kotlin, the standard boilerplate should look like the following snippet

```kt
data class User(id: Id) {

    class Id private constructor(id: UUID) : ObjectUuid<Id>(id) {
        companion object {
            fun random() = randomUUID(::Id)
            fun from(value: String) = fromString(::Id, value)
            fun from(value: UUID) = fromUuid(::Id, value)
        }
    }

}
```

## Usage: ObjectBigIntId

This base type is designed to wrap a native `long`, and allows you to expose any utility functions you may need.
The following snippet is the standard boilerplate, but you may opt to skip some of the methods, or add a few custom ones.

```java
public record User(Id id)
{

    public static final class Id extends ObjectBigIntId<Id>
    {

        private Id(final long inner)
        {
            super(inner);
        }

        public static Id random()
        {
            return ObjectBigIntId.randomBigInt(Id::new);
        }

        public static Id from(final String value)
        {
            return ObjectBigIntId.fromString(Id::new, value);
        }

        public static Id from(final long value)
        {
            return ObjectBigIntId.fromLong(Id::new, value);
        }

    }

}

// ...

var user = new User(Id.random());
```

With Kotlin, the standard boilerplate should look like the following snippet

```kt
data class User(id: Id) {

    class Id private constructor(id: UUID) : ObjectBigIntId<Id>(id) {
        companion object {
            fun random() = randomBigInt(::Id)
            fun from(value: String) = fromString(::Id, value)
            fun from(value: Long) = fromLong(::Id, value)
        }
    }

}
```

## Typed IDs indexing at compile time

This library provides a mechanism to index your ID classes at compile time, which is useful for pleasant integrations with various frameworks.

### Setting up subtype indexing in a Java project

Set up the `org.framefork:typed-ids-index-java-classes-processor` as an annotation processor.

The processor writes the binary names of your concrete id classes to `META-INF/services/org.framefork.typedIds.uuid.ObjectUuid` and `META-INF/services/org.framefork.typedIds.bigint.ObjectBigIntId` in your build output.
The typed-ids integrations read these files at runtime through `TypedIdsRegistry`.
The files use the `META-INF/services/` location, but they are not service provider registrations: `java.util.ServiceLoader` cannot instantiate id classes, because their constructors are private.

The processor finds id classes through the `@IndexTypedIdSubclasses` annotation, which `ObjectUuid` and `ObjectBigIntId` carry and every subclass inherits, so your id classes need no annotation of their own.
It indexes top-level, nested and indirect subclasses, also ids nested in records, and skips abstract classes.
Use the processor with `org.framefork:typed-ids` of the same version. The processor fails the compilation when the typed-ids on the compile classpath is too old to have the annotation.

In Gradle, the processor is an incremental aggregating processor, so it does not force a full recompilation on every change.
When a build recompiles only some of the sources, like IntelliJ's own builder or Maven without incremental compilation, the processor merges its output with the existing index files and drops the classes that are gone, abstract, or no longer ids.
javac runs the processor only when it compiles at least one id class, so a partial compile without one leaves the index files as they are until the next compile of an id class or a full build.

With Gradle, register the processor like this:

```kotlin
dependencies {
    annotationProcessor("org.framefork:typed-ids-index-java-classes-processor")
    testAnnotationProcessor("org.framefork:typed-ids-index-java-classes-processor")
}
```

With Maven, you can register it as an optional dependency if annotation processors discovery works in your project.
On JDK 23 and newer, javac no longer runs processors that it discovers on the classpath by default, so this variant also needs `<proc>full</proc>` (`-proc:full`) in the `maven-compiler-plugin` configuration.

```xml
<dependencies>
    <dependency>
        <groupId>org.framefork</groupId>
        <artifactId>typed-ids-index-java-classes-processor</artifactId>
        <optional>true</optional>
    </dependency>
</dependencies>
```

Or if you want to be safe, you can register the processor explicitly

```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-compiler-plugin</artifactId>
    <configuration>
        <annotationProcessorPaths>
            <path>
                <groupId>org.framefork</groupId>
                <artifactId>typed-ids-index-java-classes-processor</artifactId>
            </path>
        </annotationProcessorPaths>
    </configuration>
</plugin>
```

### Setting up subtype indexing in a Kotlin project

With Kotlin, you have to register the indexer as KAPT processor:

```kotlin
dependencies {
    kapt("org.framefork:typed-ids-index-java-classes-processor") // instead of annotationProcessor(...)
}
```

## Usage: Automatic type registration with Hibernate ORM

Without the Typed IDs indexing at compile time, the field has to be annotated like this (the `@Type(...)` is the important part):

```java
@Entity
public class User
{

    @jakarta.persistence.Id
    @Column(nullable = false)
    @Type(ObjectUuidType.class)
    private Id id;

    // ...

    public static final class Id extends ObjectUuid<Id>
    {
        // ...
```

But with the index, the `ObjectUuidTypesContributor` reads it, and registers the types automatically when Hibernate ORM is initialized.

With the classes indexed, the system will know that the `User.Id` should be handled by `ObjectUuidType` and the `@Type(...)` can be dropped.
This also simplifies usage on every other place, where Hibernate might need to resolve a type for the `Id` instance, like queries.

## Usage: (de)serialization with Jackson

Provided by the [org.framefork:typed-ids-jackson3](https://central.sonatype.com/artifact/org.framefork/typed-ids-jackson3) artifact, for Jackson 3 (the `tools.jackson` line, the default under Spring Boot 4).

This library provides `ObjectBigIntIdJacksonModule` and `ObjectUuidJacksonModule` in the `…json.jackson3` packages, which can be registered automatically via the standard `java.util.ServiceLoader` mechanism, or explicitly.
Spring Boot 4 auto-registers them via `find-and-add-modules` (on by default), so no configuration is needed; outside Boot, register them explicitly with `JsonMapper.builder().addModule(new ObjectUuidJacksonModule()).build()`.

### Jackson 2

For an application on Jackson 2, for example on Spring Boot 4's deprecated Jackson 2 support, use the [org.framefork:typed-ids-jackson2](https://central.sonatype.com/artifact/org.framefork/typed-ids-jackson2) artifact instead.
It ships the same two modules in their original packages, so both flavors can coexist on one classpath.

Please note that in Spring, the instance of Jackson's `ObjectMapper` used for (de)serializing requests and responses of controllers by default ignores the modules provided via `ServiceLoader`,
so to make it work, you have to either register the modules as beans, or add the following customizer:

```java
@Bean
public Jackson2ObjectMapperBuilderCustomizer enableServiceLoaderModules()
{
    return builder -> builder.findModulesViaServiceLoader(true);
}
```

## Usage: (de)serialization with Gson

Provided by the [org.framefork:typed-ids-gson](https://central.sonatype.com/artifact/org.framefork/typed-ids-gson) artifact.

This library provides `ObjectBigIntIdTypeAdapterFactory` and `ObjectUuidTypeAdapterFactory`. Gson has no `ServiceLoader`-based discovery, so you have to register them explicitly on your `GsonBuilder`:

```java
Gson gson = new GsonBuilder()
    .registerTypeAdapterFactory(new ObjectUuidTypeAdapterFactory())
    .registerTypeAdapterFactory(new ObjectBigIntIdTypeAdapterFactory())
    .create();
```

## Usage: (de)serialization with Kotlin Serialization

Provided by the [org.framefork:typed-ids-kotlinx-serialization](https://central.sonatype.com/artifact/org.framefork/typed-ids-kotlinx-serialization) artifact.

This library supports two mechanism for the standard Kotlin Serialization.

### Kotlin Serialization: Explicit

This mechanism requires explicit setup for each ID class

```kotlin
@Serializable(with = UserId.Serializer::class)
class UserId private constructor(id: UUID) : ObjectUuid<UserId>(id) {
    // standard boilerplate ...

    object Serializer : ObjectUuidSerializer<UserId>(::UserId)
}
```

but in return every time you use it, it just works

```kotlin
@Serializable
data class UserDto(val id: UserId)
```

### Kotlin Serialization: Contextual

With contextual, the standard ID boiler can be used, but you have to register the module

```kotlin
val json = Json {
    serializersModule = ObjectUuidKotlinxSerializationModule.fromIndex
}
```

and then mark the type as `@Contextual` on every usage

```kotlin
@Serializable
data class UserDto(@Contextual val id: UserId)
```

## Usage: Spring request parameters, path variables and configuration properties

The Spring converters let Spring bind typed ids wherever it converts a value: `@RequestParam`, `@PathVariable`, `@RequestHeader`, configuration properties and the `ConversionService` itself.
They convert a `String` or a `UUID` to any `ObjectUuid` subtype, and a `String` or a whole `Number` to any `ObjectBigIntId` subtype.

| Spring Framework | Spring Boot | Artifact                                                                                                         |
|------------------|-------------|------------------------------------------------------------------------------------------------------------------|
| 7.x              | 4.x         | [org.framefork:typed-ids-spring-7](https://central.sonatype.com/artifact/org.framefork/typed-ids-spring-7)        |

The Spring Boot starters already include it. Under Spring Boot, an auto-configuration registers a `TypedIdsGenericConverter` bean,
which Boot adds to the Spring MVC and WebFlux conversion services and, through `@ConfigurationPropertiesBinding`, to configuration-properties binding.
Set `framefork.typed-ids.spring.converters.enabled=false` to turn the converters off.
To keep typed ids out of configuration-properties binding, define your own `TypedIdsGenericConverter` bean without `@ConfigurationPropertiesBinding`.

```java
@GetMapping("/users/{id}")
public UserDto user(@PathVariable UserId id) { ... }
```

Without Spring Boot, register the converter yourself, for example `conversionService.addConverter(new TypedIdsGenericConverter())`,
or one of the four `ConverterFactory` implementations (`StringToObjectUuidConverterFactory`, `UuidToObjectUuidConverterFactory`, `StringToObjectBigIntIdConverterFactory`, `NumberToObjectBigIntIdConverterFactory`).

The converters bind each kind of input as follows:

| Input                                                                                                                                          | Binds to                                     | Note                                                                                                                                               |
|------------------------------------------------------------------------------------------------------------------------------------------------|----------------------------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------|
| `null`                                                                                                                                         | `null`                                       |                                                                                                                                                    |
| Blank or whitespace-only string                                                                                                                | `null`                                       | In Spring MVC, an optional parameter gets `null`, a required parameter or a path variable answers `400 Bad Request`, and a `defaultValue` applies. |
| String with surrounding whitespace, such as `" 42"`                                                                                            | the id                                       | The converter trims the input before it parses it.                                                                                                 |
| Comma-separated list with an empty element, such as `?ids=1,,2`                                                                                | a list with a `null` element                 | A `List<Long>` gets a `null` element the same way. Spring trims each element before it converts it, so `?ids=1, 2` binds two ids.                  |
| A malformed UUID, a UUID version the id rejects, a shortened UUID such as `1-1-4001-1-1`, a number with a fraction or outside the `long` range | conversion fails, `IllegalArgumentException` | Spring MVC answers `400 Bad Request`. The converter accepts a UUID only in the 36-character form.                                                  |
| Any input, for an id class without the private single-argument constructor every typed id has                                                  | conversion fails, `IllegalStateException`    | This is a programming error, not bad input.                                                                                                        |

In Spring WebFlux, a path variable that converts to `null` answers `500 Internal Server Error` on every Spring version, and a `defaultValue` applies after the conversion returns `null`.

With the converters turned off, the table above does not apply: Spring falls back to a public static `valueOf`, `of` or `from` method on the id class that takes a `String`.
A Kotlin id that declares `from` in a `companion object` without `@JvmStatic` has no such static method, so it does not bind.
A numeric configuration value, such as `app.item-id: 42` in YAML, does not bind to an `ObjectBigIntId`, because Spring finds no factory method that takes a number.

## Usage: OpenAPI schema

This library provides support for OpenAPI schema generation, so that you don't have to annotate the types with `@Schema` manually (you still can, if you want to).

Add [org.framefork:typed-ids-openapi-swagger3](https://central.sonatype.com/artifact/org.framefork/typed-ids-openapi-swagger3). The Spring Boot starters already include it.
It covers both plain swagger-core usage and SpringDoc under Spring Boot, and it needs swagger-core 3.x (`io.swagger.core.v3:swagger-core`, built on Jackson 3):

- With SpringDoc, use 3.2.1 or newer; 3.3.0 is recommended. Kotlin applications on Spring Boot 4.0 and 4.1 need 3.3.0, because Kotlin 2.2 [cannot compile against SpringDoc 3.2.1](https://github.com/springdoc/springdoc-openapi/issues/3458).
- Without SpringDoc, declare swagger-core yourself. The artifact does not bring it, it uses the one your application has.

On swagger-core 2.x (`io.swagger.core.v3:swagger-core-jakarta`, which SpringDoc 3.0.x – 3.2.0 bring) the application starts, but typed ids are not documented as UUIDs and integers.
The library logs a warning about it, under Spring Boot at startup, otherwise when swagger-core loads its converters.
If you stay on SpringDoc 3.2.0 or older, stay on typed-ids 0.12.x, which has `typed-ids-openapi-swagger2`.

An application that has swagger-core 2.x for another reason, for example through swagger-parser, gets the same warning.
To turn it off, set the log level of `org.framefork.typedIds.swagger3.SwaggerCore2Warning` to `ERROR`, or exclude `typed-ids-openapi-swagger3` from the starter.

SpringDoc 3.2.1, built on Spring Boot 4.2, is the first SpringDoc on swagger-core 3.x; it also runs on Spring Boot 4.1. If you import the Spring Boot BOM with a plain Gradle `platform()`, SpringDoc 3.2.1 and newer raise parts of an older Spring Boot to 4.2; `enforcedPlatform()` or the Spring Boot dependency management plugin keep your version.

SpringDoc's own [compatibility matrix](https://springdoc.org/faq.html#_what_is_the_compatibility_matrix_of_springdoc_openapi_with_spring_boot) lists only 3.0.x for Spring Boot 4.0 and 3.1.x – 3.2.x for 4.1.
SpringDoc 3.2.1 and newer on Spring Boot 4.0, and 3.3.0 on 4.1, are therefore outside it. The tests of this library run SpringDoc 3.2.1 on Spring Boot 4.1 and 3.3.0 on 4.2.

The artifact provides a `TypedIdsModelConverter`, which swagger-core picks up automatically,
because it's exposed via the standard `java.util.ServiceLoader` mechanism. This works with zero Spring on the classpath.

There is a single configurable property - `idsAsRef`, which is the equivalent of `enumsAsRef` in the standard Swagger v3 implementation.
You can override it via `TypedIdsModelConverter.idsAsRef`, or using a system property `framefork.typed-ids.openapi.as-ref`.
With `as-ref=false`, a typed id is documented as nullable wherever a `Long` or `UUID` with the same annotations would be.

Under Spring Boot, the artifact additionally ships a dormant `@AutoConfiguration` that registers the converter as a Spring bean and binds
the `framefork.typed-ids.openapi.as-ref` property through the standard Spring configuration (config/ENV/etc.) - so with SpringDoc you shouldn't
configure the converter explicitly. The auto-config only activates under Spring Boot and only on swagger-core 3.x; non-Spring
consumers are unaffected.

Providing a non-jakarta variant would be straightforward, but given that javax has been deprecated for a long time, I decided to not bother with it.

You may want to check the working example in [testing/testing-typed-ids-springdoc-33-openapi](https://github.com/framefork/typed-ids/tree/master/testing/testing-typed-ids-springdoc-33-openapi),
with a recent Spring Boot version, and also with a working OpenApi spec generation, and TypeScript client generation.

## More examples

To learn more you can explore the `testing/` directory of this library,
for example the [testing/testing-typed-ids-hibernate-74-indexed](https://github.com/framefork/typed-ids/tree/master/testing/testing-typed-ids-hibernate-74-indexed/src/test/java/org/framefork/typedIds)
has several working use-cases written in the form of tests that you can study for inspiration.
