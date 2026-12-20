package nlp4j.dictionary;

import java.io.IOException;

/** Run directly in Eclipse, or pass a JSONL path and an optional lookup key. */
public final class DictionaryExample2 {

	public static void main(String[] args) throws IOException {

		nlp4j.dictionary.Dictionary dictionary = new Dictionary();

		dictionary.add(DictionaryEntry.builder() //
				.surface("日本IBM") //
				.alias("日本アイ・ビー・エム") //
				.alias("日本アイビーエム") //
				.id("P00001") //
				.tag("会社名") //
				.build()//
		);

		DictionaryLookup lookup = new HashMapDictionaryLookup(dictionary);
		String key = "日本IBM";
		for (DictionaryEntry entry : lookup.lookup(key)) {
			System.out.printf("%s -> %s %s%n", key, entry.surface(), entry.tags());
		}
		System.out.println(lookup.contains("日本アイ・ビー・エム"));
	}
}
//日本IBM -> 日本IBM [会社名]
//true

