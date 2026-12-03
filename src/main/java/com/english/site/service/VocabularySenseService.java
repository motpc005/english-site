package com.english.site.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.english.site.entity.PartOfSpeech;
import com.english.site.entity.ToeicFrequency;
import com.english.site.entity.VocabularySenseEntity;
import com.english.site.entity.VocabularyWordEntity;
import com.english.site.repository.VocabularySenseRepository;

@Service
public class VocabularySenseService {

	// ---------- Fields (Dependencies) ----------
	private final VocabularySenseRepository vocabularySenseRepository;

	// ---------- Constructor ----------
	public VocabularySenseService(VocabularySenseRepository vocabularySenseRepository) {
		this.vocabularySenseRepository = vocabularySenseRepository;
	}

	// ---------- Methods ----------
	public List<VocabularySenseEntity> getAllSenses() {
		return vocabularySenseRepository.findAll();
	}
	
	public List<VocabularySenseEntity> getSensesByWordId(Long wordId) {
		return vocabularySenseRepository.findByWordIdOrderBySenseOrderAsc(wordId);
	}

	public List<VocabularySenseEntity> getFirstSenses() {
		return vocabularySenseRepository.findBySenseOrderOrderByWordHeadwordAsc(1);
	}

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

	public void deleteVocabularySense(Long id) {
		vocabularySenseRepository.deleteById(id);
	}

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

	public VocabularySenseEntity getSenseById(Long id) {
		return vocabularySenseRepository.findById(id)
				.orElseThrow();
	}

}
