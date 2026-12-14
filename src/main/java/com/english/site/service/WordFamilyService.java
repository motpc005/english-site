
package com.english.site.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.english.site.entity.WordFamilyEntity;
import com.english.site.repository.WordFamilyRepository;

@Service
public class WordFamilyService {

	// ---------- Fields (Dependencies) ----------
	private final WordFamilyRepository wordFamilyRepository;

	// ---------- Constructor ----------
	public WordFamilyService(WordFamilyRepository wordFamilyRepository) {
		this.wordFamilyRepository = wordFamilyRepository;
	}

	// ---------- Create ----------

	// Creates and saves a new word family.
	public WordFamilyEntity createWordFamily(String label) {

		WordFamilyEntity family = new WordFamilyEntity(label);

		return wordFamilyRepository.save(family);
	}

	// ---------- Read ----------

	// Retrieves all word families.
	public List<WordFamilyEntity> getAllFamilies() {
		return wordFamilyRepository.findAll();
	}

	// Retrieves a word family by its ID.
	public WordFamilyEntity getWordFamilyById(Long id) {
		return wordFamilyRepository.findById(id)
				.orElseThrow();
	}

	// ---------- Update ----------

	// Updates the label of an existing word family.
	public WordFamilyEntity editWordFamily(Long id, String label) {

		WordFamilyEntity family = wordFamilyRepository.findById(id)
				.orElseThrow();

		family.setLabel(label);

		return wordFamilyRepository.save(family);
	}

	// ---------- Delete ----------

	// Deletes a word family by its ID.
	public void deleteWordFamily(Long id) {
		wordFamilyRepository.deleteById(id);
	}

}
