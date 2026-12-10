package com.english.site.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.english.site.entity.VocabularySituationEntity;

public interface VocabularySituationRepository extends JpaRepository<VocabularySituationEntity, Long> {

	// ---------- Read ----------

	// Retrieves all categories ordered by display order and ID.
	List<VocabularySituationEntity> findAllByOrderBySortOrderAscIdAsc();

	// Retrieves a page of categories ordered by display order and ID.
	Page<VocabularySituationEntity> findAllByOrderBySortOrderAscIdAsc(Pageable pageable);

	// Retrieves the category with the highest display order.
	VocabularySituationEntity findTopByOrderBySortOrderDesc();

	// Searches categories by name or code.
	Page<VocabularySituationEntity> findByNameContainingIgnoreCaseOrCodeContainingIgnoreCaseOrderBySortOrderAscIdAsc(
			String name, String code, Pageable pageable);

	// ---------- Duplicate Checks ----------

	// Checks whether a category name already exists, ignoring capitalization.
	boolean existsByNameIgnoreCase(String name);

	// Checks whether a category code already exists, ignoring capitalization.
	boolean existsByCodeIgnoreCase(String code);

}