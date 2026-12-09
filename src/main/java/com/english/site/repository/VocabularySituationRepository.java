package com.english.site.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.english.site.entity.VocabularySituationEntity;

public interface VocabularySituationRepository extends JpaRepository<VocabularySituationEntity, Long> {

	// ---------- Read ----------

	// Retrieves all categories ordered by display order and ID.
	List<VocabularySituationEntity> findAllByOrderBySortOrderAscIdAsc();

	// Retrieves the category with the highest display order.
	VocabularySituationEntity findTopByOrderBySortOrderDesc();

	// ---------- Duplicate Checks ----------

	// Checks whether a category name already exists, ignoring capitalization.
	boolean existsByNameIgnoreCase(String name);

	// Checks whether a category code already exists, ignoring capitalization.
	boolean existsByCodeIgnoreCase(String code);

}