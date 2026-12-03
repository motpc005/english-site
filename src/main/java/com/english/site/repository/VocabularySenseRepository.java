package com.english.site.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.english.site.entity.VocabularySenseEntity;

public interface VocabularySenseRepository extends JpaRepository<VocabularySenseEntity, Long> {
	
	List<VocabularySenseEntity> findBySenseOrderOrderByWordHeadwordAsc(Integer senseOrder);
	
	List<VocabularySenseEntity> findByWordIdOrderBySenseOrderAsc(Long wordId);

}
