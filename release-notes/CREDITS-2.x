Here are people who have contributed to the development of Jackson JSON processor
jackson-jr component(s), version 2.x
(version numbers in brackets indicate release in which the problem was fixed)

Tatu Saloranta, tatu.saloranta@iki.fi: author

Contributors:

Michael Dombrowski (@MikeDombo)

* Contributed #80: Case-insensitive property, enum deserialization
  should be supported
 (2.13.0)
* Contributed #81: `JsrValue` should implement `equals()`
 (2.13.0)
* Contributed #83: Support `@JsonProperty` annotation on enum values
 (2.13.0)
* Contributed #84: Public static fields are included in serialized output
 (2.13.0)

Jonas Konrad (@yawkat)

* Suggested #88: Make `jr-stree` dependency to `jr-objects` optional
 (2.13.0)

Nikolay Chashnikov (@chashnikov)

* Requested #93: Skip serialization of `groovy.lang.MetaClass`
  values to avoid `StackOverflowError`
 (2.17.0)

Gerben Oolbekkink (@github)

* Reported #98: `module-info.java` of `jr-stree` refers to module `com.fasterxml.jackson.jr.ob.api`,
  which is not defined
 (2.13.5)

Reed Passaretti (@reed53)

* Reported #107: Cannot deserialize `byte[]` from JSON `null` value
 (2.15.3)

Julian Honnen (@jhonnen)

* Reported #112: `overrideStandardValueWriter` only applied to first `java.nio.file.Path`
  valued field of bean
 (2.17.0)

@Shounaks

* Contributed #7: Support deserialization of int[]
 (2.17.0)
* Contributed PoC of #25: Add support single-int Constructors
 (2.17.0)
* Contributed #51: Duplicate key detection does not work for (simple) Trees
 (2.17.0)
* Contributed fix for #93: Skip serialization of `groovy.lang.MetaClass` values
  to avoid `StackOverflowError`
 (2.17.0)
* Constributed implementation of #94: Support for serializing Java Records
 (2.17.0)
* Contributed impl for #100: Add support for `java.time` (Java 8 date/time) types
 (2.17.0)
* Contributed fix for #90: `USE_BIG_DECIMAL_FOR_FLOATS` feature not working
  when using `JSON.treeFrom()`
 (2.17.1)

Tomasz Gawęda (@TomaszGaweda)

* Contributed #162: Add support for deserializing Java Records
 (2.18.0)
* Contributed fix for #176: Cannot Deserialize JSON with `@JsonProperty`
  annotated Record fields
 (2.21.0)
 
Giovanni van der Schelde (@Giovds)

* Reported, suggested a fix for #167: Deserialization of record fails
  on constructor parameter ordering
 (2.18.1)

Luke Hutchison (@lukehutch)

* Reported #196: `float[]` and `double[]` are serialized to JSON as `{ 
 (2.20.0)

Stan Brone (@StanB-EKZ)

* Contributed #201: Support for OffsetDateTime and ZonedDateTime
  in jackson-jr-extension-javatime
 (2.20.0)

Juul Hobert (@juulhobert)

* Reported #176: Cannot Deserialize JSON with `@JsonProperty` annotated Record fields
 (2.21.0)

Oleg Tsvetkov (@Hekzory)

* Reported, contributed fix for #223: Reading `List<List<X>>` or `List<String[]>`
  never returns when an element isn't an array
 (2.23.0)

David (@david-d25)

* Contributed fix for #229: `JSON.beanFrom(Map.class, ...)` fails with
  `IndexOutOfBoundsException`
 (2.24.0)
* Contributed fix for #226: Reading `List<int[]>` or `int[][]` fails on `null`
  elements, misleading error for scalar elements
 (2.24.0)
* Contributed fix for #237: Read `null` as `null` for `Byte`, `Short` and
  `Character`; fail on out-of-range `byte` and `short` values
 (2.24.0)

Nathan Nguyen (@barthollomew)

* Contributed fix for #228: Reading `List<Integer>` or `List<String>` silently
  returns wrong result when an element is an array or object
 (2.24.0)

