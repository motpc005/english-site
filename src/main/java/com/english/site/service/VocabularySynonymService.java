package com.english.site.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.english.site.entity.VocabularySenseEntity;
import com.english.site.entity.VocabularySynonymEntity;
import com.english.site.repository.VocabularySynonymRepository;

@Service
public class VocabularySynonymService {

	// ---------- Fields (Dependencies) ----------
	private final VocabularySynonymRepository vocabularySynonymRepository;

	// ---------- Constructor ----------
	public VocabularySynonymService(VocabularySynonymRepository vocabularySynonymRepository) {
		this.vocabularySynonymRepository = vocabularySynonymRepository;
	}

	// ---------- Methods ----------
	public List<VocabularySynonymEntity> getAllSynonyms() {
		return vocabularySynonymRepository.findAll();
	}

	public VocabularySynonymEntity createVocabularySynonym(
			VocabularySenseEntity sense, String synonym) {

		VocabularySynonymEntity synonymEntity = new VocabularySynonymEntity(
				sense, synonym);

		return vocabularySynonymRepository.save(synonymEntity);
	}

	public void deleteVocabularySynonym(Long id) {
		vocabularySynonymRepository.deleteById(id);
	}

	public VocabularySynonymEntity editVocabularySynonym(
			Long id, VocabularySenseEntity sense, String synonym) {

		VocabularySynonymEntity synonymEntity = vocabularySynonymRepository.findById(id)
				.orElseThrow();

		synonymEntity.setSense(sense);
		synonymEntity.setSynonym(synonym);

		return vocabularySynonymRepository.save(synonymEntity);
	}

	public VocabularySynonymEntity findVocabularySynonym(Long id) {
		return vocabularySynonymRepository.findById(id)
				.orElseThrow();
	}

}
