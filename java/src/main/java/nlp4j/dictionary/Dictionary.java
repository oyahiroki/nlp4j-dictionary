/*
 * Copyright (C) 2026 Hiroki OYA
 *
 * Licensed under the Apache License, Version 2.0
 */
package nlp4j.dictionary;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Insertion-ordered JSONL dictionary. Loading creates no lookup index. Finish
 * adding entries before sharing across readers.
 */
public final class Dictionary {
	private final List<DictionaryEntry> entries = new ArrayList<>();

	public void add(String surface) {
		add(DictionaryEntry.builder().surface(surface).build());
	}

	public void add(DictionaryEntry entry) {
		entries.add(Objects.requireNonNull(entry, "entry"));
	}

	public int size() {
		return entries.size();
	}

	public List<DictionaryEntry> entries() {
		return List.copyOf(entries);
	}

	public static Dictionary load(String file) throws IOException {
		return load(Path.of(file));
	}

	public static Dictionary load(Path file) throws IOException {
		try (InputStream in = Files.newInputStream(file)) {
			return load(in);
		} catch (IOException e) {
			throw new IOException(file + ": " + e.getMessage(), e);
		}
	}

	/** Reads UTF-8 JSONL. The caller owns the stream. */
	public static Dictionary load(InputStream input) throws IOException {
		var reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8.newDecoder()));
		Dictionary result = new Dictionary();
		int number = 0;
		String line;
		while ((line = reader.readLine()) != null) {
			number++;
			if (number == 1 && line.startsWith("\uFEFF"))
				line = line.substring(1);
			if (line.isBlank())
				continue;
			try {
				result.add(JsonLines.parse(line));
			} catch (RuntimeException ex) {
				throw new IOException("Invalid dictionary at line " + number + ": " + ex.getMessage(), ex);
			}
		}
		return result;
	}

	public void save(String file) throws IOException {
		save(Path.of(file));
	}

	/** Replaces the destination only after writing all entries successfully. */
	public void save(Path file) throws IOException {
		Path target = file.toAbsolutePath();
		Path temp = Files.createTempFile(target.getParent(), ".dictionary-", ".tmp");
		try {
			try (BufferedWriter out = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
				for (DictionaryEntry entry : entries) {
					out.write(JsonLines.format(entry));
					out.write('\n');
				}
			}
			Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
		} finally {
			Files.deleteIfExists(temp);
		}
	}
}
