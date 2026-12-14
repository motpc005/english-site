
package com.english.site.service;

import java.util.List;

import jakarta.transaction.Transactional;

import org.springframework.stereotype.Service;

import com.english.site.entity.PartOfSpeech;
import com.english.site.entity.ToeicFrequency;
import com.english.site.entity.VocabularySenseEntity;
import com.english.site.entity.VocabularyWordEntity;
import com.english.site.repository.VocabularyCollocationRepository;
import com.english.site.repository.VocabularySenseRepository;
import com.english.site.repository.VocabularySenseSituationRepository;
import com.english.site.repository.VocabularySynonymRepository;

@Service
public class VocabularySenseService {

	// ---------- Fields (Dependencies) ----------
	private final VocabularySenseRepository vocabularySenseRepository;
	private final VocabularySenseSituationRepository vocabularySenseSituationRepository;
	private final VocabularyCollocationRepository vocabularyCollocationRepository;
	private final VocabularySynonymRepository vocabularySynonymRepository;

	// ---------- Constructor ----------
	public VocabularySenseService(
			VocabularySenseRepository vocabularySenseRepository,
			VocabularySenseSituationRepository vocabularySenseSituationRepository,
			VocabularyCollocationRepository vocabularyCollocationRepository,
			VocabularySynonymRepository vocabularySynonymRepository) {

		this.vocabularySenseRepository = vocabularySenseRepository;
		this.vocabularySenseSituationRepository = vocabularySenseSituationRepository;
		this.vocabularyCollocationRepository = vocabularyCollocationRepository;
		this.vocabularySynonymRepository = vocabularySynonymRepository;
	}

	// ---------- Create ----------

	// Creates a new vocabulary meaning and saves it.
	public VocabularySenseEntity createVocabularySense(
			VocabularyWordEntity word,
			Integer senseOrder, PartOfSpeech partOfSpeech,
			ToeicFrequency toeicFrequency, String meaningJa,
			String definition, String example, String exampleJa,
			String ipaOverride, String katakanaOverride,
			String usageNote) {

		VocabularySenseEntity sense = new VocabularySenseEntity(
				word, senseOrder, partOfSpeech, toeicFrequency, meaningJa, definition,
				example, exampleJa, ipaOverride, katakanaOverride, usageNote);

		return vocabularySenseRepository.save(sense);
	}

	// ---------- Read ----------

	// Retrieves all vocabulary meanings.
	public List<VocabularySenseEntity> getAllSenses() {
		return vocabularySenseRepository.findAll();
	}

	// Retrieves all meanings belonging to a specific word, sorted by sense order.
	public List<VocabularySenseEntity> getSensesByWordId(Long wordId) {
		return vocabularySenseRepository.findByWordIdOrderBySenseOrderAsc(wordId);
	}

	// Retrieves the first meaning of each vocabulary word.
	public List<VocabularySenseEntity> getFirstSenses() {
		return vocabularySenseRepository.findBySenseOrderOrderByWordHeadwordAsc(1);
	}

	// Retrieves a vocabulary meaning using its database ID.
	public VocabularySenseEntity getSenseById(Long id) {
		return vocabularySenseRepository.findById(id)
				.orElseThrow();
	}

	// ---------- Update ----------

	// Updates an existing vocabulary meaning.
	public VocabularySenseEntity editVocabularySense(
			Long id, VocabularyWordEntity word,
			Integer senseOrder, PartOfSpeech partOfSpeech,
			ToeicFrequency toeicFrequency, String meaningJa,
			String definition, String example, String exampleJa,
			String ipaOverride, String katakanaOverride,
			String usageNote) {

		VocabularySenseEntity sense = vocabularySenseRepository.findById(id)
				.orElseThrow();

		sense.setWord(word);
		sense.setSenseOrder(senseOrder);
		sense.setPartOfSpeech(partOfSpeech);
		sense.setToeicFrequency(toeicFrequency);
		sense.setMeaningJa(meaningJa);
		sense.setDefinition(definition);
		sense.setExample(example);
		sense.setExampleJa(exampleJa);
		sense.setIpaOverride(ipaOverride);
		sense.setKatakanaOverride(katakanaOverride);
		sense.setUsageNote(usageNote);

		return vocabularySenseRepository.save(sense);
	}

	// ---------- Delete ----------

	// Deletes a vocabulary meaning and its associated records, then reorders the remaining meanings.
	@Transactional
	public void deleteVocabularySense(Long wordId, Long senseId) {

		VocabularySenseEntity sense = vocabularySenseRepository.findById(senseId)
				.orElseThrow();

		if (!sense.getWord().getId().equals(wordId)) {
			throw new IllegalArgumentException(
					"Sense does not belong to this word.");
		}

		// Delete records associated with this sense.
		vocabularySenseSituationRepository.deleteBySenseId(senseId);
		vocabularyCollocationRepository.deleteBySenseId(senseId);
		vocabularySynonymRepository.deleteBySenseId(senseId);

		// Delete the sense itself.
		vocabularySenseRepository.delete(sense);

		// Reorder the remaining senses.
		List<VocabularySenseEntity> remainingSenses = vocabularySenseRepository
				.findByWordIdOrderBySenseOrderAsc(wordId);

		for (int i = 0; i < remainingSenses.size(); i++) {
			remainingSenses.get(i).setSenseOrder(i + 1);
		}

		vocabularySenseRepository.saveAll(remainingSenses);
	}

}
