
package com.english.site.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import jakarta.transaction.Transactional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.english.site.dto.VocabularySenseForm;
import com.english.site.dto.VocabularyWordForm;
import com.english.site.entity.VocabularySenseEntity;
import com.english.site.entity.VocabularyWordEntity;
import com.english.site.exception.VocabularyFormValidationException;
import com.english.site.repository.VocabularySenseRepository;
import com.english.site.repository.VocabularyWordRepository;
import com.english.site.repository.WordFamilyMemberRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class VocabularyWordService {

	private final VocabularyWordRepository vocabularyWordRepository;
	private final VocabularySenseRepository vocabularySenseRepository;
	private final WordFamilyMemberRepository wordFamilyMemberRepository;

	public List<VocabularyWordEntity> getAllVocabulary() {
		return vocabularyWordRepository.findByIsPublishedTrueOrderByHeadwordAsc();
	}

	public List<VocabularyWordEntity> getAllVocabularyForAdmin() {
		return vocabularyWordRepository.findAllByOrderByHeadwordAsc();
	}

	public Page<VocabularyWordEntity> getVocabularyForAdmin(
			String keyword, int page, int size) {

		Pageable pageable = PageRequest.of(page, size);

		if (keyword == null || keyword.isBlank()) {
			return vocabularyWordRepository.findAllByOrderByHeadwordAsc(pageable);
		}

		return vocabularyWordRepository.findByHeadwordContainingIgnoreCaseOrderByHeadwordAsc(keyword.trim(), pageable);
	}

	public VocabularyWordEntity createVocabularyWord(
			String headword, String ipa,
			String katakana, Boolean isPublished) {

		VocabularyWordEntity word = new VocabularyWordEntity(
				headword, ipa, katakana, isPublished);

		return vocabularyWordRepository.save(word);
	}
	
	@Transactional
	public void deleteVocabularyWord(Long id) {
		wordFamilyMemberRepository.clearWordReference(id);
		vocabularyWordRepository.deleteById(id);
	}

	@Transactional
	public VocabularyWordEntity editVocabularyWord(
			Long id, VocabularyWordForm form) {

		validateSenses(form);

		VocabularyWordEntity word = vocabularyWordRepository.findById(id)
				.orElseThrow();

		word.setHeadword(form.getHeadword());
		word.setIpa(form.getIpa());
		word.setKatakana(form.getKatakana());
		word.setIsPublished(form.getIsPublished());

		if (form.getSenses() != null) {

			for (VocabularySenseForm senseForm : form.getSenses()) {

				VocabularySenseEntity sense;

				if (senseForm.getId() == null) {

					// Create a new sense.
					sense = new VocabularySenseEntity(
							word,
							senseForm.getSenseOrder(),
							senseForm.getPartOfSpeech(),
							senseForm.getToeicFrequency(),
							senseForm.getMeaningJa(),
							senseForm.getDefinition(),
							senseForm.getExample(),
							senseForm.getExampleJa(),
							emptyToNull(senseForm.getIpaOverride()),
							emptyToNull(senseForm.getKatakanaOverride()),
							emptyToNull(senseForm.getUsageNote()));

				} else {

					// Retrieve and update an existing sense.
					sense = vocabularySenseRepository
							.findById(senseForm.getId())
							.orElseThrow();

					if (!sense.getWord().getId().equals(id)) {
						throw new IllegalArgumentException(
								"Sense does not belong to this word.");
					}

					sense.setSenseOrder(senseForm.getSenseOrder());
					sense.setPartOfSpeech(senseForm.getPartOfSpeech());
					sense.setToeicFrequency(senseForm.getToeicFrequency());
					sense.setMeaningJa(senseForm.getMeaningJa());
					sense.setDefinition(senseForm.getDefinition());
					sense.setExample(senseForm.getExample());
					sense.setExampleJa(senseForm.getExampleJa());
					sense.setIpaOverride(emptyToNull(senseForm.getIpaOverride()));
					sense.setKatakanaOverride(emptyToNull(senseForm.getKatakanaOverride()));
					sense.setUsageNote(emptyToNull(senseForm.getUsageNote()));
				}

				vocabularySenseRepository.save(sense);
			}
		}

		return vocabularyWordRepository.save(word);
	}

	private void validateSenses(VocabularyWordForm form) {

		if (form.getSenses() == null || form.getSenses().isEmpty()) {
			throw new VocabularyFormValidationException(
					"At least one sense is required.");
		}

		Set<Integer> senseOrders = new HashSet<>();

		for (VocabularySenseForm sense : form.getSenses()) {

			if (sense.getSenseOrder() == null || sense.getSenseOrder() <= 0) {
				throw new VocabularyFormValidationException(
						"Sense Order must be greater than zero.");
			}

			if (!senseOrders.add(sense.getSenseOrder())) {
				throw new VocabularyFormValidationException(
						"Sense Order cannot be duplicated.");
			}

			if (sense.getPartOfSpeech() == null) {
				throw new VocabularyFormValidationException(
						"Part of Speech is required.");
			}

			if (sense.getToeicFrequency() == null) {
				throw new VocabularyFormValidationException(
						"TOEIC Frequency is required.");
			}

			if (!hasText(sense.getMeaningJa())) {
				throw new VocabularyFormValidationException(
						"Japanese Meaning is required.");
			}

			if (!hasText(sense.getDefinition())) {
				throw new VocabularyFormValidationException(
						"Definition is required.");
			}

			if (!hasText(sense.getExample())) {
				throw new VocabularyFormValidationException(
						"Example is required.");
			}

			if (!hasText(sense.getExampleJa())) {
				throw new VocabularyFormValidationException(
						"Japanese Example is required.");
			}
		}
	}

	private boolean hasText(String value) {
		return value != null && !value.trim().isEmpty();
	}

	private String emptyToNull(String value) {
		if (value == null || value.isBlank()) {
			return null;
		}

		return value;
	}

	public VocabularyWordEntity getWordById(Long id) {
		return vocabularyWordRepository.findWithSensesById(id)
				.orElseThrow();
	}
}
