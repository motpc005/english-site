package com.english.site.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.english.site.entity.GrammarCategoryEntity;

public interface GrammarCategoryRepository extends JpaRepository<GrammarCategoryEntity, Long> {

	// ---------- Read ----------

	// Retrieves all categories ordered by display order and ID.
	List<GrammarCategoryEntity> findAllByOrderByDisplayOrderAscIdAsc();

	// Retrieves the category with the highest display order.
	GrammarCategoryEntity findTopByOrderByDisplayOrderDesc();

}
