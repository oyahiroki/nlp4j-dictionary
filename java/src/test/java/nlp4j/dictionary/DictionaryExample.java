package nlp4j.dictionary;

import java.io.IOException;

/** Run directly in Eclipse, or pass a JSONL path and an optional lookup key. */
public final class DictionaryExample {
	public static void main(String[] args) throws IOException {
		Dictionary dictionary;
		if (args.length > 0) {
			dictionary = Dictionary.load(args[0]);
		} else {
			dictionary = new Dictionary();
			dictionary.add(DictionaryEntry.builder() //
					.surface("X-001") //
					.alias("Ｘ－００１") //
					.id("P00001") //
					.tag("製品名") //
					.build());
		}

		DictionaryLookup lookup = new HashMapDictionaryLookup(dictionary);
		String key = args.length > 1 ? args[1] : "Ｘ－００１";
		for (DictionaryEntry entry : lookup.lookup(key)) {
			System.out.printf("%s -> %s %s%n", key, entry.surface(), entry.tags());
		}
		System.out.println(lookup.contains("X-001の電源が入らない。"));
	}
}
// Ｘ－００１ -> X-001 [製品名]
// false
