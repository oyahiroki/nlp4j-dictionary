/*
 * Copyright (C) 2026 Hiroki OYA
 *
 * Licensed under the Apache License, Version 2.0
 */
package nlp4j.dictionary;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** A term and its metadata. Only the canonical surface is required. */
public record DictionaryEntry(String surface, String id, String lang, String reading, String lemma, String upos,
		List<String> aliases, List<String> tags, String description, Map<String, Object> attributes,
		Map<String, Object> additionalProperties) {

	static final Set<String> STANDARD_KEYS = Set.of("surface", "id", "lang", "reading", "lemma", "upos", "aliases",
			"tags", "description", "attributes");

	/** Retains the original constructor for callers with only standard fields. */
	public DictionaryEntry(String surface, String id, String lang, String reading, String lemma, String upos,
			List<String> aliases, List<String> tags, String description, Map<String, Object> attributes) {
		this(surface, id, lang, reading, lemma, upos, aliases, tags, description, attributes, Map.of());
	}

	public DictionaryEntry {
		if (surface == null || surface.isBlank())
			throw new IllegalArgumentException("surface must be a nonblank string");
		aliases = distinct(aliases, "aliases");
		tags = distinct(tags, "tags");
		attributes = freezeMap(attributes == null ? Map.of() : attributes);
		additionalProperties = freezeMap(additionalProperties == null ? Map.of() : additionalProperties);
		for (String name : additionalProperties.keySet()) {
			if (STANDARD_KEYS.contains(name))
				throw new IllegalArgumentException("Reserved dictionary field: " + name);
		}
	}

	/**
	 * Looks up a custom top-level field. Use containsKey on the map to distinguish
	 * null from absent.
	 */
	public Object get(String name) {
		return additionalProperties.get(name);
	}

	/**
	 * Returns a custom string value or null for absent, null or non-string values.
	 */
	public String getString(String name) {
		return get(name) instanceof String value ? value : null;
	}

	private static List<String> distinct(List<String> values, String field) {
		if (values == null)
			return List.of();
		for (String value : values)
			if (value == null || value.isBlank())
				throw new IllegalArgumentException(field + " requires nonblank strings");
		return values.stream().distinct().toList();
	}

	private static Map<String, Object> freezeMap(Map<?, ?> input) {
		Map<String, Object> copy = new LinkedHashMap<>();
		input.forEach((k, v) -> {
			if (!(k instanceof String key))
				throw new IllegalArgumentException("Expected a string attribute key");
			copy.put(key, freeze(v));
		});
		return Collections.unmodifiableMap(copy);
	}

	private static Object freeze(Object value) {
		return switch (value) {
		case null -> null;
		case String s -> s;
		case Boolean b -> b;
		case Number n -> new BigDecimal(n.toString());
		case Map<?, ?> map -> freezeMap(map);
		case List<?> list -> list.stream().map(DictionaryEntry::freeze).toList();
		default -> throw new IllegalArgumentException("Expected JSON-compatible attributes");
		};
	}

	public static Builder builder() {
		return new Builder();
	}

	/** Fluent builder for new entries. */
	public static final class Builder {
		private String surface, id, lang, reading, lemma, upos, description;
		private final List<String> aliases = new ArrayList<>(), tags = new ArrayList<>();
		private final Map<String, Object> attributes = new LinkedHashMap<>();

		private final Map<String, Object> additionalProperties = new LinkedHashMap<>();

		private Builder() {
		}

		public Builder surface(String value) {
			surface = value;
			return this;
		}

		public Builder id(String value) {
			id = value;
			return this;
		}

		public Builder lang(String value) {
			lang = value;
			return this;
		}

		public Builder reading(String value) {
			reading = value;
			return this;
		}

		public Builder lemma(String value) {
			lemma = value;
			return this;
		}

		public Builder upos(String value) {
			upos = value;
			return this;
		}

		public Builder description(String value) {
			description = value;
			return this;
		}

		public Builder alias(String value) {
			aliases.add(value);
			return this;
		}

		public Builder tag(String value) {
			tags.add(value);
			return this;
		}

		public Builder attribute(String name, Object value) {
			attributes.put(name, value);
			return this;
		}

		/** Adds a custom field alongside surface and the other standard fields. */
		public Builder additionalProperty(String name, Object value) {
			additionalProperties.put(name, value);
			return this;
		}

		public DictionaryEntry build() {
			return new DictionaryEntry(surface, id, lang, reading, lemma, upos, aliases, tags, description, attributes,
					additionalProperties);
		}
	}
}
