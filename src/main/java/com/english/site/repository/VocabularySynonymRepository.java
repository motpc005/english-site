package com.english.site.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.english.site.entity.VocabularySynonymEntity;

public interface VocabularySynonymRepository extends JpaRepository<VocabularySynonymEntity, Long> {
	
	void deleteBySenseId(Long senseId);

}
