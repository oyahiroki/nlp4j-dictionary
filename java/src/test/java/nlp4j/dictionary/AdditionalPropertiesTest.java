package nlp4j.dictionary;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.google.gson.JsonParser;

class AdditionalPropertiesTest {
	@TempDir
	Path dir;

	@Test
	void preservesCustomFieldsAcrossFiles() throws IOException {
		String line = """
				{"surface":"X-001","price":12345678901234567890.123,"manufacturer":"ABC","active":false,"note":null,"attributes":{"price":99},"仕様":{"items":[null,true,{"id":"01"}],"empty":[]}}
				""";
		Path in = dir.resolve("in.jsonl");
		Path out = dir.resolve("out.jsonl");
		Files.writeString(in, line);
		Dictionary dictionary = Dictionary.load(in);
		DictionaryEntry entry = dictionary.entries().getFirst();
		assertEquals("ABC", entry.getString("manufacturer"));
		assertEquals(new BigDecimal("12345678901234567890.123"), entry.get("price"));
		assertEquals(new BigDecimal("99"), entry.attributes().get("price"));
		assertEquals(false, entry.get("active"));
		assertNull(entry.getString("price"));
		assertTrue(entry.additionalProperties().containsKey("note"));
		assertNull(entry.get("note"));
		dictionary.save(out);
		assertEquals(JsonParser.parseString(line), JsonParser.parseString(Files.readString(out)));
		assertEquals(dictionary.entries(), Dictionary.load(out).entries());
	}

	@Test
	void literalAdditionalPropertiesKey() {
		String line = "{\"surface\":\"test\",\"additionalProperties\":42,\"other\":{}}";
		DictionaryEntry entry = JsonLines.parse(line);
		assertEquals(new BigDecimal("42"), entry.get("additionalProperties"));
		assertEquals(JsonParser.parseString(line), JsonParser.parseString(JsonLines.format(entry)));
	}

	@Test
	void builderDefensivelyCopiesCustomProperties() {
		List<String> colors = new ArrayList<>(List.of("blue"));
		var entry = DictionaryEntry.builder().surface("X").additionalProperty("colors", colors)
				.additionalProperty("note", null).build();
		colors.clear();
		assertEquals(List.of("blue"), entry.get("colors"));
		assertThrows(UnsupportedOperationException.class, () -> entry.additionalProperties().clear());
		assertThrows(UnsupportedOperationException.class, () -> ((List<?>) entry.get("colors")).clear());
		assertEquals(entry, JsonLines.parse(JsonLines.format(entry)));
	}

	@Test
	void cannotOverwriteStandardFields() {
		for (String key : DictionaryEntry.STANDARD_KEYS) {
			assertThrows(IllegalArgumentException.class,
					() -> DictionaryEntry.builder().surface("X").additionalProperty(key, "other").build());
		}
	}

	@Test
	void originalConstructorRemainsAvailable() {
		var entry = new DictionaryEntry("X", null, null, null, null, null, List.of(), List.of(), null, Map.of());
		assertEquals("{\"surface\":\"X\"}", JsonLines.format(entry));
	}
}
