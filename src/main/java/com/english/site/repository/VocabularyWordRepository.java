package com.english.site.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.english.site.entity.VocabularyWordEntity;

public interface VocabularyWordRepository extends JpaRepository<VocabularyWordEntity, Long> {
	
	@EntityGraph(attributePaths = "senses")
	List<VocabularyWordEntity> findByIsPublishedTrueOrderByHeadwordAsc();
	
	List<VocabularyWordEntity> findAllByOrderByHeadwordAsc();
	
	@EntityGraph(attributePaths = "senses")
	Optional<VocabularyWordEntity> findWithSensesById(Long Id);

}
