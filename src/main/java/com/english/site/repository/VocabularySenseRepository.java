package com.english.site.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.english.site.entity.VocabularySenseEntity;

public interface VocabularySenseRepository extends JpaRepository<VocabularySenseEntity, Long> {

	// Finds meanings with the specified sense order, sorted by vocabulary word.
	List<VocabularySenseEntity> findBySenseOrderOrderByWordHeadwordAsc(Integer senseOrder);

	// Finds all meanings belonging to a vocabulary word, sorted by sense order.
	List<VocabularySenseEntity> findByWordIdOrderBySenseOrderAsc(Long wordId);

}