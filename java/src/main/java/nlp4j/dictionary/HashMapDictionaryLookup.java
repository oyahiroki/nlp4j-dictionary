/*
 * Copyright (C) 2026 Hiroki OYA
 *
 * Licensed under the Apache License, Version 2.0
 */
package nlp4j.dictionary;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Read-only in-memory index of a dictionary snapshot. Rebuild after adding
 * entries to the source dictionary. Safe to share between readers.
 */
public final class HashMapDictionaryLookup implements DictionaryLookup {
	private final List<DictionaryEntry> entries;
	private final Map<String, List<DictionaryEntry>> index = new HashMap<>();

	/**
	 * Captures the current entries and indexes each surface and alias once per
	 * entry.
	 */
	public HashMapDictionaryLookup(Dictionary dictionary) {
		entries = Objects.requireNonNull(dictionary, "dictionary").entries();
		for (DictionaryEntry entry : entries) {
			index(entry.surface(), entry);
			for (String alias : entry.aliases()) {
				if (!alias.equals(entry.surface()))
					index(alias, entry);
			}
		}
		index.replaceAll((key, values) -> List.copyOf(values));
	}

	private void index(String key, DictionaryEntry entry) {
		index.computeIfAbsent(key, ignored -> new ArrayList<>(1)).add(entry);
	}

	@Override
	public List<DictionaryEntry> lookup(String key) {
		return index.getOrDefault(Objects.requireNonNull(key, "key"), List.of());
	}

	/** Returns all entries with the given ID. IDs need not be unique. */
	public List<DictionaryEntry> findById(String id) {
		Objects.requireNonNull(id, "id");
		return entries.stream().filter(entry -> id.equals(entry.id())).toList();
	}

	/** Returns all entries carrying the exact tag. */
	public List<DictionaryEntry> findByTag(String tag) {
		Objects.requireNonNull(tag, "tag");
		return entries.stream().filter(entry -> entry.tags().contains(tag)).toList();
	}
}
