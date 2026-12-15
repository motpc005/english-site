package com.english.site.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.english.site.entity.VocabularyCollocationEntity;

public interface VocabularyCollocationRepository
		extends JpaRepository<VocabularyCollocationEntity, Long> {

	// Deletes collocations belonging to a vocabulary meaning.
	void deleteBySenseId(Long senseId);

	// Retrieves collocations belonging to a vocabulary meaning.
	List<VocabularyCollocationEntity> findBySense_Id(Long senseId);

}