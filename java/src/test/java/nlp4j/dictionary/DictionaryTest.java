package nlp4j.dictionary;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class DictionaryTest {
	@TempDir
	Path dir;

	private Dictionary read(String text) throws IOException {
		return Dictionary.load(new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8)));
	}

	@Test
	void minimal() throws IOException {
		Dictionary d = read("\uFEFF{\"surface\":\"情報\"}\r\n\n");
		Path p = dir.resolve("out.jsonl");
		d.save(p);
		assertEquals("{\"surface\":\"情報\"}\n", Files.readString(p));
		assertEquals(1, d.size());
	}

	@Test
	void exactLookupOnly() {
		Dictionary d = new Dictionary();
		d.add("X-001");
		DictionaryLookup index = new HashMapDictionaryLookup(d);
		assertTrue(index.contains("X-001"));
		assertEquals("X-001", index.lookup("X-001").getFirst().surface());
		for (String key : List.of("", "X-00", "X-0012", "X-001の電源", "x-001", " X-001", "Ｘ－００１")) {
			assertFalse(index.contains(key));
			assertTrue(index.lookup(key).isEmpty());
		}
	}

	@Test
	void aliasAndMetadata() throws IOException {
		Dictionary d = read("""
				{"surface":"X-001","id":"P1","aliases":["X-001","Ｘ－００１","Ｘ－００１"],"tags":["製品名"]}
				{"surface":"X-002","id":"P1","tags":["製品名"]}
				{"surface":"電源"}
				""");
		HashMapDictionaryLookup index = new HashMapDictionaryLookup(d);
		assertTrue(index.contains("Ｘ－００１"));
		assertEquals(List.of(d.entries().getFirst()), index.lookup("Ｘ－００１"));
		assertEquals(index.lookup("X-001"), index.lookup("Ｘ－００１"));
		assertEquals(d.entries().subList(0, 2), index.findById("P1"));
		assertEquals(index.findById("P1"), index.findByTag("製品名"));
		assertTrue(index.findByTag("製品").isEmpty());
		assertTrue(index.findById("P").isEmpty());
	}

	@Test
	void ambiguity() throws IOException {
		Dictionary d = read("""
				{"surface":"Java","id":"language:java"}
				{"surface":"ジャワ島","aliases":["Java"],"id":"island:java"}
				""");
		DictionaryLookup index = new HashMapDictionaryLookup(d);
		var hits = index.lookup("Java");
		assertEquals(List.of("language:java", "island:java"), hits.stream().map(DictionaryEntry::id).toList());
		assertThrows(UnsupportedOperationException.class, hits::clear);
		d.add("Java");
		assertEquals(2, hits.size());
		assertEquals(2, index.lookup("Java").size());
		assertEquals(3, new HashMapDictionaryLookup(d).lookup("Java").size());
	}

	@Test
	void repeatedHeadwords() {
		Dictionary d = new Dictionary();
		d.add("情報");
		d.add("情報処理");
		d.add("情報");
		DictionaryLookup index = new HashMapDictionaryLookup(d);
		assertEquals(2, index.lookup("情報").size());
		assertEquals(1, index.lookup("情報処理").size());
	}

	@Test
	void roundTrip() throws IOException {
		Dictionary d = new Dictionary();
		d.add(DictionaryEntry.builder().surface("読む").id("v1").lang("ja").lemma("読む").reading("ヨム").upos("VERB")
				.tag("動詞").alias("読み").alias("読み").description("a\nb")
				.attribute("extra", Map.of("x", List.of(true, 42))).attribute("nullable", null).build());
		Path file = dir.resolve("test.jsonl");
		d.save(file.toString());
		assertEquals(d.entries(), Dictionary.load(file).entries());
		assertEquals(d.entries(), new HashMapDictionaryLookup(Dictionary.load(file)).lookup("読み"));
	}

	@Test
	void snapshotDoesNotTrackLaterAdditions() {
		Dictionary d = new Dictionary();
		HashMapDictionaryLookup first = new HashMapDictionaryLookup(d);
		d.add(DictionaryEntry.builder().surface("X").alias("Ｘ").id("P1").tag("製品名").build());
		assertFalse(first.contains("X"));
		assertFalse(first.contains("Ｘ"));
		assertTrue(first.findById("P1").isEmpty());
		assertTrue(first.findByTag("製品名").isEmpty());
		DictionaryLookup rebuilt = new HashMapDictionaryLookup(d);
		assertTrue(rebuilt.contains("Ｘ"));
	}

	@Test
	void alternateLookupUsesDefaultContains() {
		DictionaryEntry term = DictionaryEntry.builder().surface("情報").build();
		DictionaryLookup lookup = key -> term.surface().equals(key) ? List.of(term) : List.of();
		assertTrue(lookup.contains("情報"));
		assertFalse(lookup.contains("情報処理"));
	}

	@ParameterizedTest
	@ValueSource(strings = { "{}", "null", "{", "{\"surface\":2}", "{\"surface\":\"  \"}",
			"{\"surface\":\"a\",\"tags\":[1]}", "{\"surface\":\"a\",\"attributes\":true}" })
	void invalid(String bad) {
		var e = assertThrows(IOException.class, () -> read("{\"surface\":\"ok\"}\n\n" + bad));
		assertTrue(e.getMessage().contains("line 3"));
	}
}
