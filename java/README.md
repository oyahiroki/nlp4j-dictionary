# NLP4J Dictionary for Java

Read and write [NLP4J Dictionary JSONL files](../README.md) and look up complete terms or aliases. The library uses Java 21 and Gson. You can load, edit and save entries without building a search index.

## Run the product example

Use JDK 21 and Maven. Run the commands in this guide from the **java** directory, which contains [pom.xml](pom.xml).

```sh
mvn clean verify
mvn -q test-compile exec:java "-Dexec.args=../examples/products.jsonl X001"
```

[DictionaryExample](src/test/java/nlp4j/dictionary/DictionaryExample.java) loads the [product dictionary](../examples/products.jsonl) and prints:

```text
X001 -> X-001 [製品名, 電子機器]
false
```

The alias `X001` resolves to the canonical product code `X-001`. The second line checks the whole sentence `X-001の電源が入らない。` (“X-001 won't turn on”). No entry has that exact key, so the result is false.

To run the built-in example without a file, use `mvn -q test-compile exec:java`.

In Eclipse, import the `java` directory using **File → Import → Maven → Existing Maven Projects**. Run either example as a Java application. [DictionaryExample2](src/test/java/nlp4j/dictionary/DictionaryExample2.java) shows how to register `日本IBM` and two Japanese spellings of the company name.

## Use the library in another Maven project

Run `mvn clean install` here to install the artifact in your local Maven repository. Then add this dependency to the consuming project.

```xml
<dependency>
    <groupId>org.nlp4j</groupId>
    <artifactId>nlp4j-dictionary</artifactId>
    <version>0.1.0.0</version>
</dependency>
```

## Create, save and look up a term

Save the following as `ProductLookup.java`. It writes `products-demo.jsonl` in the working directory, replacing any file with that name. The explicit import distinguishes the project's Dictionary class from java.util.Dictionary.

```java
import java.io.IOException;
import java.nio.file.Path;

import nlp4j.dictionary.Dictionary;
import nlp4j.dictionary.DictionaryEntry;
import nlp4j.dictionary.DictionaryLookup;
import nlp4j.dictionary.HashMapDictionaryLookup;

public class ProductLookup {
    public static void main(String[] args) throws IOException {
        Dictionary dictionary = new Dictionary();
        dictionary.add(DictionaryEntry.builder()
                .surface("X-001")
                .alias("Ｘ－００１")
                .alias("X001")
                .id("P00001")
                .tag("製品名")
                .attribute("series", "X")
                .additionalProperty("manufacturer", "ABC")
                .build());

        Path file = Path.of("products-demo.jsonl");
        dictionary.save(file);
        Dictionary loaded = Dictionary.load(file);
        DictionaryLookup lookup = new HashMapDictionaryLookup(loaded);

        for (DictionaryEntry entry : lookup.lookup("Ｘ－００１")) {
            System.out.println(entry.surface());                 // X-001
            System.out.println(entry.attributes().get("series")); // X
            System.out.println(entry.getString("manufacturer")); // ABC
        }
    }
}
```

## Storage and lookup

| Type | Responsibility |
| --- | --- |
| `Dictionary` | Stores entries in insertion order. Use `add(String)`, `add(DictionaryEntry)`, `entries()` and `size()`. |
| `DictionaryEntry` | Holds an immutable record. Use `builder()` to set optional fields. |
| `DictionaryLookup` | Defines `lookup(key)` and `contains(key)` for exact matching. |
| `HashMapDictionaryLookup` | Builds a read-only, in-memory snapshot of surfaces and aliases. |

Keys are case-sensitive. Spaces and character width matter. Register spelling variants explicitly. Results are immutable and follow registration order. A missing key returns an empty list. Multiple entries may share a key.

**Rebuild the index after editing the dictionary.** Existing indexes keep the entries they captured at construction time. This example also uses the concrete implementation's ID and tag filters.

```java
Dictionary terms = new Dictionary();
HashMapDictionaryLookup before = new HashMapDictionaryLookup(terms);
terms.add(DictionaryEntry.builder().surface("Java").id("language:java").tag("language").build());
HashMapDictionaryLookup after = new HashMapDictionaryLookup(terms);

System.out.println(before.contains("Java"));                // false
System.out.println(after.contains("Java"));                 // true
System.out.println(after.findById("language:java").size()); // 1
System.out.println(after.findByTag("language").size());     // 1
```

Both filters scan the snapshot. Only surfaces and aliases use the hash index. Finish writing before sharing a dictionary with concurrent readers.

## JSONL and custom fields

- `Dictionary.load` accepts a file name, a Path or an InputStream. The caller closes the stream. The reader accepts an initial UTF-8 BOM and skips blank lines. Invalid records raise IOException with the physical line number.
- `save` accepts a file name or Path. It writes UTF-8 JSONL using LF line endings. The parent directory must exist.
- Use `.attribute("series", "X")` for a field inside `attributes`. Use `.additionalProperty("manufacturer", "ABC")` for a custom top-level field. The builder rejects standard field names in additional properties.
- Read standard fields with accessors such as `surface()`. The methods `get(name)` and `getString(name)` read custom top-level fields only. The latter returns null for non-string values. Use `additionalProperties().containsKey(name)` to distinguish a missing key from an explicit null.
- Numbers in custom data use BigDecimal. Nested maps and lists are immutable. Saving preserves custom data but may change spacing, key order or numeric spelling. Empty standard collections are omitted. Repeated tags and aliases are deduplicated.

[Back to the dictionary format](../README.md) · [Apache License 2.0](../LICENSE)
