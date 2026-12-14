
package com.english.site.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.english.site.entity.VocabularyCollocationEntity;
import com.english.site.entity.VocabularySenseEntity;
import com.english.site.repository.VocabularyCollocationRepository;

@Service
public class VocabularyCollocationService {

	// ---------- Fields (Dependencies) ----------
	private final VocabularyCollocationRepository vocabularyCollocationRepository;

	// ---------- Constructor ----------
	public VocabularyCollocationService(VocabularyCollocationRepository vocabularyCollocationRepository) {
		this.vocabularyCollocationRepository = vocabularyCollocationRepository;
	}

	// ---------- Create ----------

	// Creates a new collocation and saves it.
	public VocabularyCollocationEntity createVocabularyCollocation(
			VocabularySenseEntity sense, String collocation, String katakanaPronunciation) {

		VocabularyCollocationEntity collocationEntity = new VocabularyCollocationEntity(
				sense, collocation, katakanaPronunciation);

		return vocabularyCollocationRepository.save(collocationEntity);
	}

	// ---------- Read ----------

	// Retrieves all vocabulary collocations.
	public List<VocabularyCollocationEntity> getAllCollocations() {
		return vocabularyCollocationRepository.findAll();
	}

	// Retrieves a collocation using its database ID.
	public VocabularyCollocationEntity getCollocationById(Long id) {
		return vocabularyCollocationRepository.findById(id)
				.orElseThrow();
	}

	// ---------- Update ----------

	// Updates an existing collocation.
	public VocabularyCollocationEntity editVocabularyCollocation(
			Long id, VocabularySenseEntity sense, String collocation, String katakanaPronunciation) {

		VocabularyCollocationEntity collocationEntity = vocabularyCollocationRepository.findById(id)
				.orElseThrow();

		collocationEntity.setSense(sense);
		collocationEntity.setCollocation(collocation);
		collocationEntity.setKatakanaPronunciation(katakanaPronunciation);

		return vocabularyCollocationRepository.save(collocationEntity);
	}

	// ---------- Delete ----------

	// Deletes a collocation using its database ID.
	public void deleteVocabularyCollocation(Long id) {
		vocabularyCollocationRepository.deleteById(id);
	}

}
