
package com.english.site.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import jakarta.transaction.Transactional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.english.site.dto.VocabularyCollocationForm;
import com.english.site.dto.VocabularySenseForm;
import com.english.site.dto.VocabularySenseSituationForm;
import com.english.site.dto.VocabularySynonymForm;
import com.english.site.dto.VocabularyWordForm;
import com.english.site.entity.ToeicFrequency;
import com.english.site.entity.VocabularyCollocationEntity;
import com.english.site.entity.VocabularySenseEntity;
import com.english.site.entity.VocabularySenseSituationEntity;
import com.english.site.entity.VocabularySituationEntity;
import com.english.site.entity.VocabularySynonymEntity;
import com.english.site.entity.VocabularyWordEntity;
import com.english.site.exception.VocabularyFormValidationException;
import com.english.site.repository.VocabularyCollocationRepository;
import com.english.site.repository.VocabularySenseRepository;
import com.english.site.repository.VocabularySenseSituationRepository;
import com.english.site.repository.VocabularySituationRepository;
import com.english.site.repository.VocabularySynonymRepository;
import com.english.site.repository.VocabularyWordRepository;
import com.english.site.repository.WordFamilyMemberRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class VocabularyWordService {

	// ---------- Fields (Dependencies) ----------
	private final VocabularyWordRepository vocabularyWordRepository;
	private final VocabularySenseRepository vocabularySenseRepository;
	private final VocabularySynonymRepository vocabularySynonymRepository;
	private final VocabularyCollocationRepository vocabularyCollocationRepository;
	private final VocabularySituationRepository vocabularySituationRepository;
	private final VocabularySenseSituationRepository vocabularySenseSituationRepository;
	private final WordFamilyMemberRepository wordFamilyMemberRepository;

	// ---------- Create ----------

	// Creates a new vocabulary word with its meanings and related records.
	@Transactional
	public VocabularyWordEntity createVocabularyWord(VocabularyWordForm form) {

		validateSenses(form);

		VocabularyWordEntity word = new VocabularyWordEntity(
				form.getHeadword(),
				form.getIpa(),
				form.getKatakana(),
				form.getIsPublished());

		word = vocabularyWordRepository.save(word);

		for (VocabularySenseForm senseForm : form.getSenses()) {

			VocabularySenseEntity sense = new VocabularySenseEntity(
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

			sense = vocabularySenseRepository.save(sense);

			saveSynonyms(sense, senseForm.getSynonyms());
			saveCollocations(sense, senseForm.getCollocations());
			saveSituationAssignments(sense, senseForm.getSituations());
		}

		return word;
	}

	// Creates a vocabulary word without meanings for compatibility with existing callers.
	public VocabularyWordEntity createVocabularyWord(
			String headword, String ipa,
			String katakana, Boolean isPublished) {

		VocabularyWordEntity word = new VocabularyWordEntity(
				headword, ipa, katakana, isPublished);

		return vocabularyWordRepository.save(word);
	}

	// ---------- Read ----------

	// Retrieves all published vocabulary words, sorted alphabetically.
	public List<VocabularyWordEntity> getAllVocabulary() {
		return vocabularyWordRepository.findByIsPublishedTrueOrderByHeadwordAsc();
	}

	// Retrieves all published vocabulary words alphabetically, with pagination.
	public Page<VocabularyWordEntity> getAllVocabulary(Pageable pageable) {

		return vocabularyWordRepository
				.findByIsPublishedTrueOrderByHeadwordAsc(pageable);
	}

	// Retrieves published vocabulary words using optional keyword, situation and frequency filters.
	public Page<VocabularyWordEntity> getFilteredVocabulary(
			String keyword, Long situationId, ToeicFrequency frequency, Pageable pageable) {

		if (keyword != null && keyword.isBlank()) {
			keyword = null;
		}

		Page<Long> wordIdsPage = vocabularyWordRepository.findPublishedVocabularyIds(
				keyword, situationId, frequency, pageable);

		List<Long> wordIds = wordIdsPage.getContent();

		if (wordIds.isEmpty()) {
			return new PageImpl<>(
					List.of(), pageable, wordIdsPage.getTotalElements());
		}

		List<VocabularyWordEntity> fetchedWords = vocabularyWordRepository.findWithSensesByIdIn(wordIds);

		List<VocabularyWordEntity> orderedWords = new ArrayList<>();

		for (Long id : wordIds) {
			for (VocabularyWordEntity word : fetchedWords) {
				if (word.getId().equals(id)) {
					orderedWords.add(word);
					break;
				}
			}
		}

		return new PageImpl<>(
				orderedWords, pageable, wordIdsPage.getTotalElements());
	}

	// Retrieves all vocabulary words for the admin page.
	public List<VocabularyWordEntity> getAllVocabularyForAdmin() {
		return vocabularyWordRepository.findAllByOrderByHeadwordAsc();
	}

	// Retrieves a page of vocabulary words for the admin page, with optional search.
	public Page<VocabularyWordEntity> getVocabularyForAdmin(
			String keyword, int page, int size) {

		Pageable pageable = PageRequest.of(page, size);
		Page<VocabularyWordEntity> wordPage;

		if (keyword == null || keyword.isBlank()) {
			wordPage = vocabularyWordRepository.findAllByOrderByHeadwordAsc(pageable);
		} else {
			wordPage = vocabularyWordRepository
					.findByHeadwordContainingIgnoreCaseOrderByHeadwordAsc(
							keyword.trim(), pageable);
		}

		if (wordPage.isEmpty()) {
			return wordPage;
		}

		List<Long> wordIds = wordPage.getContent().stream()
				.map(VocabularyWordEntity::getId)
				.toList();

		List<VocabularyWordEntity> wordsWithSenses = vocabularyWordRepository.findWithSensesByIdIn(wordIds);

		Map<Long, VocabularyWordEntity> wordsById = new HashMap<>();
		for (VocabularyWordEntity word : wordsWithSenses) {
			wordsById.put(word.getId(), word);
		}

		List<VocabularyWordEntity> orderedWords = new ArrayList<>();
		for (VocabularyWordEntity word : wordPage.getContent()) {
			orderedWords.add(wordsById.get(word.getId()));
		}

		return new PageImpl<>(orderedWords, pageable, wordPage.getTotalElements());
	}

	// Retrieves a vocabulary word with all related details using its database ID.
	public VocabularyWordEntity getWordById(Long id) {

		VocabularyWordEntity word = vocabularyWordRepository.findWithSensesById(id)
				.orElseThrow();

		for (VocabularySenseEntity sense : word.getSenses()) {

			Long senseId = sense.getId();

			sense.setSynonyms(vocabularySynonymRepository.findBySense_Id(senseId));
			sense.setCollocations(vocabularyCollocationRepository.findBySense_Id(senseId));
			sense.setSituationAssignments(
					vocabularySenseSituationRepository.findBySense_Id(senseId));
		}

		return word;
	}

	// ---------- Update ----------

	// Updates an existing vocabulary word and its meanings and related records.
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

			sense = vocabularySenseRepository.save(sense);

			// Delete child records removed from the submitted form.

			deleteRemovedSynonyms(sense, senseForm.getSynonyms());
			deleteRemovedCollocations(sense, senseForm.getCollocations());
			deleteRemovedSituationAssignments(sense, senseForm.getSituations());

			// Create new child records and update existing ones.

			saveSynonyms(sense, senseForm.getSynonyms());
			saveCollocations(sense, senseForm.getCollocations());
			saveSituationAssignments(sense, senseForm.getSituations());
		}

		return vocabularyWordRepository.save(word);
	}

	// ---------- Delete ----------

	// Deletes a vocabulary word and clears its word family references.
	@Transactional
	public void deleteVocabularyWord(Long id) {
		wordFamilyMemberRepository.clearWordReference(id);
		vocabularyWordRepository.deleteById(id);
	}

	// ---------- Private Helper Methods (Reusable Methods) ----------

	// ---------- Delete Removed Synonyms ----------

	// Deletes existing synonyms that were removed from the submitted form.
	private void deleteRemovedSynonyms(
			VocabularySenseEntity sense,
			List<VocabularySynonymForm> synonymForms) {

		Set<Long> submittedIds = new HashSet<>();

		if (synonymForms != null) {
			for (VocabularySynonymForm synonymForm : synonymForms) {

				if (synonymForm != null
						&& synonymForm.getId() != null
						&& hasText(synonymForm.getSynonym())) {

					submittedIds.add(synonymForm.getId());
				}
			}
		}

		List<VocabularySynonymEntity> existingSynonyms = sense.getSynonyms() == null
				? List.of()
				: new ArrayList<>(sense.getSynonyms());

		for (VocabularySynonymEntity existing : existingSynonyms) {

			if (!submittedIds.contains(existing.getId())) {
				vocabularySynonymRepository.delete(existing);
			}
		}
	}

	// ---------- Delete Removed Collocations ----------

	// Deletes existing collocations that were removed from the submitted form.
	private void deleteRemovedCollocations(
			VocabularySenseEntity sense,
			List<VocabularyCollocationForm> collocationForms) {

		Set<Long> submittedIds = new HashSet<>();

		if (collocationForms != null) {
			for (VocabularyCollocationForm collocationForm : collocationForms) {

				if (collocationForm != null
						&& collocationForm.getId() != null
						&& hasText(collocationForm.getCollocation())) {

					submittedIds.add(collocationForm.getId());
				}
			}
		}

		List<VocabularyCollocationEntity> existingCollocations = sense.getCollocations() == null
				? List.of()
				: new ArrayList<>(sense.getCollocations());

		for (VocabularyCollocationEntity existing : existingCollocations) {

			if (!submittedIds.contains(existing.getId())) {
				vocabularyCollocationRepository.delete(existing);
			}
		}
	}

	// ---------- Delete Removed Situation Assignments ----------

	// Deletes existing situation assignments that were removed from the submitted form.
	private void deleteRemovedSituationAssignments(
			VocabularySenseEntity sense,
			List<VocabularySenseSituationForm> situationForms) {

		Set<Long> submittedIds = new HashSet<>();

		if (situationForms != null) {
			for (VocabularySenseSituationForm situationForm : situationForms) {

				if (situationForm != null
						&& situationForm.getId() != null
						&& situationForm.getSituationId() != null) {

					submittedIds.add(situationForm.getId());
				}
			}
		}

		List<VocabularySenseSituationEntity> existingAssignments = sense.getSituationAssignments() == null
				? List.of()
				: new ArrayList<>(sense.getSituationAssignments());

		for (VocabularySenseSituationEntity existing : existingAssignments) {

			if (!submittedIds.contains(existing.getId())) {
				vocabularySenseSituationRepository.delete(existing);
			}
		}
	}

	// ---------- Save Synonyms ----------

	// Creates new synonyms or updates existing ones.
	private void saveSynonyms(
			VocabularySenseEntity sense,
			List<VocabularySynonymForm> synonymForms) {

		if (synonymForms == null) {
			return;
		}

		for (VocabularySynonymForm synonymForm : synonymForms) {

			if (synonymForm == null || !hasText(synonymForm.getSynonym())) {
				continue;
			}

			VocabularySynonymEntity synonym;

			if (synonymForm.getId() == null) {

				// Create a new synonym.

				synonym = new VocabularySynonymEntity(
						sense,
						synonymForm.getSynonym().trim());

			} else {

				// Retrieve and update an existing synonym.

				synonym = vocabularySynonymRepository
						.findById(synonymForm.getId())
						.orElseThrow();

				if (!synonym.getSense().getId().equals(sense.getId())) {
					throw new IllegalArgumentException(
							"Synonym does not belong to this sense.");
				}

				synonym.setSynonym(synonymForm.getSynonym().trim());
			}

			vocabularySynonymRepository.save(synonym);
		}
	}

	// ---------- Save Collocations ----------

	// Creates new collocations or updates existing ones.
	private void saveCollocations(
			VocabularySenseEntity sense,
			List<VocabularyCollocationForm> collocationForms) {

		if (collocationForms == null) {
			return;
		}

		for (VocabularyCollocationForm collocationForm : collocationForms) {

			if (collocationForm == null
					|| !hasText(collocationForm.getCollocation())) {
				continue;
			}

			VocabularyCollocationEntity collocation;

			if (collocationForm.getId() == null) {

				// Create a new collocation.

				collocation = new VocabularyCollocationEntity(
						sense,
						collocationForm.getCollocation().trim(),
						emptyToNull(collocationForm.getKatakanaPronunciation()));

			} else {

				// Retrieve and update an existing collocation.

				collocation = vocabularyCollocationRepository
						.findById(collocationForm.getId())
						.orElseThrow();

				if (!collocation.getSense().getId().equals(sense.getId())) {
					throw new IllegalArgumentException(
							"Collocation does not belong to this sense.");
				}

				collocation.setCollocation(
						collocationForm.getCollocation().trim());

				collocation.setKatakanaPronunciation(
						emptyToNull(collocationForm.getKatakanaPronunciation()));
			}

			vocabularyCollocationRepository.save(collocation);
		}
	}

	// ---------- Save Situation Assignments ----------

	// Creates new situation assignments or updates existing ones.
	private void saveSituationAssignments(
			VocabularySenseEntity sense,
			List<VocabularySenseSituationForm> situationForms) {

		if (situationForms == null) {
			return;
		}

		Set<Long> selectedSituationIds = new HashSet<>();
		Set<Long> submittedAssignmentIds = new HashSet<>();

		for (VocabularySenseSituationForm situationForm : situationForms) {

			if (situationForm == null || situationForm.getSituationId() == null) {
				continue;
			}

			Long situationId = situationForm.getSituationId();

			if (!selectedSituationIds.add(situationId)) {
				throw new VocabularyFormValidationException(
						"A situation cannot be assigned to the same sense more than once.");
			}

			if (situationForm.getId() != null
					&& !submittedAssignmentIds.add(situationForm.getId())) {

				throw new VocabularyFormValidationException(
						"A situation assignment cannot be submitted more than once.");
			}

			VocabularySituationEntity situation = vocabularySituationRepository
					.findById(situationId)
					.orElseThrow(() -> new VocabularyFormValidationException(
							"The selected situation does not exist."));

			VocabularySenseSituationEntity assignment;

			if (situationForm.getId() == null) {

				// Create a new situation assignment.

				assignment = new VocabularySenseSituationEntity(
						sense, situation);

			} else {

				// Retrieve and update an existing assignment.

				assignment = vocabularySenseSituationRepository
						.findById(situationForm.getId())
						.orElseThrow(() -> new IllegalArgumentException(
								"Situation assignment not found."));

				if (!assignment.getSense().getId().equals(sense.getId())) {
					throw new IllegalArgumentException(
							"Situation assignment does not belong to this sense.");
				}

				assignment.setSituation(situation);
			}

			vocabularySenseSituationRepository.save(assignment);
		}
	}

	// ---------- Validation ----------

	// Validates the meanings submitted with a vocabulary word.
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

	// ---------- General Helpers ----------

	// Checks whether a string contains non-whitespace text.
	private boolean hasText(String value) {
		return value != null && !value.trim().isEmpty();
	}

	// Converts null or blank strings to null.
	private String emptyToNull(String value) {
		if (value == null || value.isBlank()) {
			return null;
		}

		return value;
	}

}
