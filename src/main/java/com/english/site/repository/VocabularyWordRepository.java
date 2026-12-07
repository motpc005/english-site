package com.english.site.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.english.site.entity.VocabularyWordEntity;

public interface VocabularyWordRepository extends JpaRepository<VocabularyWordEntity, Long> {

	@EntityGraph(attributePaths = "senses")
	List<VocabularyWordEntity> findByIsPublishedTrueOrderByHeadwordAsc();

	@EntityGraph(attributePaths = "senses")
	List<VocabularyWordEntity> findAllByOrderByHeadwordAsc();

	@EntityGraph(attributePaths = "senses")
	Optional<VocabularyWordEntity> findWithSensesById(Long id);

	@EntityGraph(attributePaths = "senses")
	Page<VocabularyWordEntity> findAllByOrderByHeadwordAsc(Pageable pageable);

	@EntityGraph(attributePaths = "senses")
	Page<VocabularyWordEntity> findByHeadwordContainingIgnoreCaseOrderByHeadwordAsc(
			String headword, Pageable pageable);

}
