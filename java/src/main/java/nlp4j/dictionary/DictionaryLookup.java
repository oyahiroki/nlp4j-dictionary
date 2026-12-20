/*
 * Copyright (C) 2026 Hiroki OYA
 *
 * Licensed under the Apache License, Version 2.0
 */
package nlp4j.dictionary;

import java.util.List;

/** Exact lookup by canonical surface or explicitly registered alias. */
@FunctionalInterface
public interface DictionaryLookup {
	/**
	 * Returns all matching entries in registration order as an immutable list.
	 * Matching is case-sensitive. An unknown key returns an empty list.
	 *
	 * @param key complete surface or alias, never null
	 * @return matching entries
	 */
	List<DictionaryEntry> lookup(String key);

	/** Tests whether at least one entry matches this exact key. */
	default boolean contains(String key) {
		return !lookup(key).isEmpty();
	}
}
