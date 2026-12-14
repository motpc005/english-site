package com.english.site.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.english.site.entity.VocabularyWordEntity;

// Provides database operations for vocabulary words.
public interface VocabularyWordRepository extends JpaRepository<VocabularyWordEntity, Long> {

	// Finds published words with their senses, sorted alphabetically.
	@EntityGraph(attributePaths = "senses")
	List<VocabularyWordEntity> findByIsPublishedTrueOrderByHeadwordAsc();

	// Finds all words with their senses, sorted alphabetically.
	@EntityGraph(attributePaths = "senses")
	List<VocabularyWordEntity> findAllByOrderByHeadwordAsc();

	// Finds a word by ID with its senses.
	@EntityGraph(attributePaths = "senses")
	Optional<VocabularyWordEntity> findWithSensesById(Long id);

	// Finds all words with their senses, sorted alphabetically, using pagination.
	@EntityGraph(attributePaths = "senses")
	Page<VocabularyWordEntity> findAllByOrderByHeadwordAsc(Pageable pageable);

	// Searches words by headword, ignoring case, with pagination.
	@EntityGraph(attributePaths = "senses")
	Page<VocabularyWordEntity> findByHeadwordContainingIgnoreCaseOrderByHeadwordAsc(
			String headword, Pageable pageable);

}