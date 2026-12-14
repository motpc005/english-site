package com.english.site.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.english.site.entity.VocabularySynonymEntity;

// Provides database operations for vocabulary synonyms.
public interface VocabularySynonymRepository extends JpaRepository<VocabularySynonymEntity, Long> {

	// Deletes synonyms belonging to a vocabulary meaning.
	void deleteBySenseId(Long senseId);

}