package com.english.site.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.english.site.entity.VocabularyCollocationEntity;

public interface VocabularyCollocationRepository extends JpaRepository<VocabularyCollocationEntity, Long> {
	
	void deleteBySenseId(Long senseId);

}
