# NLP4J Dictionary

NLP4J Dictionary is an open JSON Lines format for sharing terms, names and their meanings across applications. This repository includes a [Java library](java/README.md) for reading, writing and looking up entries.

Suppose a product catalog uses `X-001`, a support ticket says `X001`, and a Japanese document uses fullwidth characters, `Ｘ－００１`. One dictionary entry can connect all three spellings to the same product.

```json
{"surface":"X-001","id":"P00001","aliases":["X001","Ｘ－００１"],"tags":["製品名"]}
```

The tag `製品名` means “product name.” A search application can use the aliases to expand a query. A reporting tool can group results by product ID. An AI application can retrieve a description to explain the product. Each application can reuse the same file and decide how to interpret the data.

## Start with one line

Create a UTF-8 file named `terms.jsonl`. Only **`surface`** is required. Add one JSON object per line.

```jsonl
{"surface":"情報処理"}
{"surface":"自然言語処理","aliases":["NLP","Natural Language Processing"],"tags":["技術用語"]}
{"surface":"SAKURA","tags":["社内システム"],"description":"An internal attendance tracking system."}
```

Use double quotes and unique keys. Keep each object on a single line, even when it contains nested data. Use `\n` inside strings for a line break. Omit comments, blank lines and trailing commas for compatibility with other JSON Lines readers.

## Choose the fields you need

| Field | JSON type | Purpose |
| --- | --- | --- |
| `surface` | string | Preferred spelling. Required and cannot be blank. |
| `id` | string | Identifier from a catalog or other source |
| `lang` | string | Language of the entry, such as `ja` or `en` |
| `aliases` | array of strings | Other spellings or names for this entry |
| `tags` | array of strings | Categories defined by your application |
| `description` | string | Explanation of the term in context |
| `reading` | string | Reading, such as `ジョウホウショリ` for `情報処理` |
| `lemma` | string | Base form of a word |
| `upos` | string | Universal part-of-speech tag, such as `NOUN` or `PROPN` |
| `attributes` | object | Additional data grouped under one key |

### One spelling can have several meanings

Use separate entries when the same spelling refers to different things. The sample below distinguishes the programming language from the island.

```jsonl
{"surface":"Java","id":"language:java","tags":["プログラミング言語"]}
{"surface":"Java","id":"island:java","tags":["地名"]}
```

The Java library returns both candidates in file order. The application chooses the relevant meaning based on context.

### Keep fields from an existing data source

If your product records already contain custom fields, you can keep them at the top level.

```json
{"surface":"X-001","manufacturer":"ABC","price":120000,"attributes":{"series":"X","generation":1}}
```

The Java reader and writer preserve unknown fields at their original level, including nested objects, arrays and null values. Use the standard field names exactly as shown above. A typo in an optional name will be treated as a custom property.

## Explore the repository

| Resource | What to try |
| --- | --- |
| [Simple terms](examples/simple.jsonl) | Start with three Japanese entries containing only a surface form. |
| [Products](examples/products.jsonl) | Look up product codes with different spellings. |
| [Terminology](examples/terminology.jsonl) | Compare aliases, domain tags and ambiguous terms. |
| [Java guide](java/README.md) | Build the library, run the examples and use the lookup API. |

The format is independent of any NLP framework. The Java implementation supports exact lookup of complete keys. Applications handle tasks such as finding terms in sentences, tokenization and semantic search.

## License

[Apache License 2.0](LICENSE)
