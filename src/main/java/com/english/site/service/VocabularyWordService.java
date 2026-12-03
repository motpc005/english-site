package com.english.site.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.english.site.entity.VocabularyWordEntity;
import com.english.site.repository.VocabularyWordRepository;

@Service
public class VocabularyWordService {
	
	// ---------- Fields (Dependencies) ----------
	private final VocabularyWordRepository vocabularyWordRepository;
	
	// ---------- Constructor ----------
	public VocabularyWordService(VocabularyWordRepository vocabularyWordRepository) {
		this.vocabularyWordRepository = vocabularyWordRepository;
	}
	
	// ---------- Methods ----------
	public List<VocabularyWordEntity> getAllVocabulary() {
		return vocabularyWordRepository.findByIsPublishedTrueOrderByHeadwordAsc();
	}
	
	public List<VocabularyWordEntity> getAllVocabularyForAdmin() {
		return vocabularyWordRepository.findAllByOrderByHeadwordAsc();
	}

	public VocabularyWordEntity createVocabularyWord(
			String headword, String ipa,
			String katakana, Boolean isPublished) {

		VocabularyWordEntity word = new VocabularyWordEntity(
				headword, ipa, katakana, isPublished);

		return vocabularyWordRepository.save(word);
	}

	public void deleteVocabularyWord(Long id) {
		vocabularyWordRepository.deleteById(id);
	}

	public VocabularyWordEntity editVocabularyWord(
			Long id, String headword, String ipa,
			String katakana, Boolean isPublished) {

		VocabularyWordEntity word = vocabularyWordRepository.findById(id)
				.orElseThrow();

		word.setHeadword(headword);
		word.setIpa(ipa);
		word.setKatakana(katakana);
		word.setIsPublished(isPublished);

		return vocabularyWordRepository.save(word);
	}

	public VocabularyWordEntity getWordById(Long id) {
		return vocabularyWordRepository.findWithSensesById(id)
				.orElseThrow();
	}

}
