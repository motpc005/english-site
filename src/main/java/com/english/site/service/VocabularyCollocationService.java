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

	// ---------- Methods ----------
	public List<VocabularyCollocationEntity> getAllCollocations() {
		return vocabularyCollocationRepository.findAll();
	}

	public VocabularyCollocationEntity createVocabularyCollocation(
			VocabularySenseEntity sense, String collocation, String katakanaPronunciation) {

		VocabularyCollocationEntity collocationEntity = new VocabularyCollocationEntity(
				sense, collocation, katakanaPronunciation);

		return vocabularyCollocationRepository.save(collocationEntity);
	}

	public void deleteVocabularyCollocation(Long id) {
		vocabularyCollocationRepository.deleteById(id);
	}

	public VocabularyCollocationEntity editVocabularyCollocation(
			Long id, VocabularySenseEntity sense, String collocation, String katakanaPronunciation) {

		VocabularyCollocationEntity collocationEntity = vocabularyCollocationRepository.findById(id)
				.orElseThrow();

		collocationEntity.setSense(sense);
		collocationEntity.setCollocation(collocation);
		collocationEntity.setKatakanaPronunciation(katakanaPronunciation);

		return vocabularyCollocationRepository.save(collocationEntity);
	}

	public VocabularyCollocationEntity getCollocationById(Long id) {
		return vocabularyCollocationRepository.findById(id)
				.orElseThrow();
	}

}
