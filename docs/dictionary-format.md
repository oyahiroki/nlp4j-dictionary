# NLP4J Dictionary JSONL format 0.1

One JSON object per line in UTF-8. Use LF or CRLF. The reader accepts an initial BOM and ignores blank lines. Use unique keys within each object. Use JSON escapes for newlines inside strings. Comments and trailing commas are invalid. A file can contain entries in several languages.

| Key | JSON type | Meaning |
|---|---|---|
| surface | string, required | Canonical form, nonblank |
| id | string | Identifier scoped by the publisher |
| lang | string | Language, preferably a BCP 47 tag such as ja or en |
| reading | string | Pronunciation or reading |
| lemma | string | Base form |
| upos | string | Universal part of speech, e.g. PROPN |
| aliases | string array | Alternative spellings matched as written |
| tags | string array | Application labels such as 製品名 |
| description | string | Human-readable explanation |
| attributes | object | Custom metadata, including nested arrays and objects |

Omit unused fields. Top-level null values and unknown fields are rejected. Put extensions in attributes. Language codes, IDs, tags and UPOS values are supplied by the author and are not validated against a registry. The reader does not enforce unique IDs. Tags and aliases must be nonblank, with duplicates collapsed in first-seen order. No whitespace is trimmed from strings.

## Example

```jsonl
{"surface":"X-001","id":"P00001","aliases":["X001"],"tags":["製品名"],"attributes":{"generation":1}}
{"surface":"電源が入らない","tags":["不具合現象"]}
```

