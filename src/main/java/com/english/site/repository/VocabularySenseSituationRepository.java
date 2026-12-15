
package com.english.site.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.english.site.entity.VocabularySenseSituationEntity;

public interface VocabularySenseSituationRepository
		extends JpaRepository<VocabularySenseSituationEntity, Long> {

	// Deletes assignments belonging to a vocabulary meaning.
	void deleteBySenseId(Long senseId);

	// Deletes assignments belonging to a situation category.
	void deleteBySituation_Id(Long situationId);

	// Retrieves situation assignments and their categories for a vocabulary meaning.
	@EntityGraph(attributePaths = "situation")
	List<VocabularySenseSituationEntity> findBySense_Id(Long senseId);

}
