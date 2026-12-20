/*
 * Copyright (C) 2026 Hiroki OYA
 *
 * Licensed under the Apache License, Version 2.0
 */
package nlp4j.dictionary;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.Strictness;
import com.google.gson.ToNumberPolicy;

final class JsonLines {
	private JsonLines() {
	}

	private static final Gson JSON = new GsonBuilder().setStrictness(Strictness.STRICT)
			.setObjectToNumberStrategy(ToNumberPolicy.BIG_DECIMAL).serializeNulls().disableHtmlEscaping().create();

	private static boolean string(JsonElement value) {
		return value.isJsonPrimitive() && value.getAsJsonPrimitive().isString();
	}

	static DictionaryEntry parse(String line) {
		JsonObject object = JSON.fromJson(line, JsonObject.class);
		if (object == null || !object.has("surface"))
			throw new IllegalArgumentException("Missing surface");
		// Keep the input separate so a literal key named "additionalProperties" is
		// valid too.
		JsonObject standard = new JsonObject();
		JsonObject extra = new JsonObject();
		for (var field : object.entrySet()) {
			String key = field.getKey();
			JsonElement value = field.getValue();
			if (!DictionaryEntry.STANDARD_KEYS.contains(key)) {
				extra.add(key, value);
				continue;
			}
			standard.add(key, value);
			if (key.equals("attributes")) {
				if (!value.isJsonObject())
					throw new IllegalArgumentException("attributes must be an object");
			} else if (!key.equals("aliases") && !key.equals("tags")) {
				if (!string(value))
					throw new IllegalArgumentException(key + " must be a string");
			} else {
				if (!value.isJsonArray() || !value.getAsJsonArray().asList().stream().allMatch(JsonLines::string))
					throw new IllegalArgumentException(key + " must be a string array");
			}
		}
		standard.add("additionalProperties", extra);
		return JSON.fromJson(standard, DictionaryEntry.class);
	}

	static String format(DictionaryEntry entry) {
		JsonObject object = JSON.toJsonTree(entry).getAsJsonObject();
		JsonObject extra = object.remove("additionalProperties").getAsJsonObject();
		object.entrySet().removeIf(e -> e.getValue().isJsonNull());
		if (entry.tags().isEmpty())
			object.remove("tags");
		if (entry.aliases().isEmpty())
			object.remove("aliases");
		if (entry.attributes().isEmpty())
			object.remove("attributes");
		// Merge last to retain explicit nulls in custom fields.
		extra.entrySet().forEach(field -> object.add(field.getKey(), field.getValue()));
		return JSON.toJson(object);
	}
}
