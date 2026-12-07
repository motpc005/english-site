package com.english.site.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.english.site.entity.VocabularySenseSituationEntity;

public interface VocabularySenseSituationRepository extends JpaRepository<VocabularySenseSituationEntity, Long> {
	
	void deleteBySenseId(Long senseId);

}
