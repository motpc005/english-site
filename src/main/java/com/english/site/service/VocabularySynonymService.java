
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

	// ---------- Create ----------

	// Creates a new synonym and saves it.
	public VocabularySynonymEntity createVocabularySynonym(
			VocabularySenseEntity sense, String synonym) {

		VocabularySynonymEntity synonymEntity = new VocabularySynonymEntity(
				sense, synonym);

		return vocabularySynonymRepository.save(synonymEntity);
	}

	// ---------- Read ----------

	// Retrieves all vocabulary synonyms.
	public List<VocabularySynonymEntity> getAllSynonyms() {
		return vocabularySynonymRepository.findAll();
	}

	// Retrieves a synonym using its database ID.
	public VocabularySynonymEntity findVocabularySynonym(Long id) {
		return vocabularySynonymRepository.findById(id)
				.orElseThrow();
	}

	// ---------- Update ----------

	// Updates an existing synonym.
	public VocabularySynonymEntity editVocabularySynonym(
			Long id, VocabularySenseEntity sense, String synonym) {

		VocabularySynonymEntity synonymEntity = vocabularySynonymRepository.findById(id)
				.orElseThrow();

		synonymEntity.setSense(sense);
		synonymEntity.setSynonym(synonym);

		return vocabularySynonymRepository.save(synonymEntity);
	}

	// ---------- Delete ----------

	// Deletes a synonym using its database ID.
	public void deleteVocabularySynonym(Long id) {
		vocabularySynonymRepository.deleteById(id);
	}

}
