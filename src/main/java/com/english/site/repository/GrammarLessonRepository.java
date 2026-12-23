package com.english.site.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.english.site.entity.GrammarLessonEntity;
import com.english.site.entity.GrammarSubcategoryEntity;

public interface GrammarLessonRepository extends JpaRepository<GrammarLessonEntity, Long> {

	// ---------- Read ----------

	// Retrieves all lessons ordered by display order and ID.
	List<GrammarLessonEntity> findAllByOrderByDisplayOrderAscIdAsc();

	// Retrieves published lessons belonging to a subcategory.
	List<GrammarLessonEntity> findBySubcategoryAndIsPublishedTrueOrderByDisplayOrderAscIdAsc(
			GrammarSubcategoryEntity subcategory);

	// Retrieves all lessons belonging to a subcategory.
	List<GrammarLessonEntity> findBySubcategoryOrderByDisplayOrderAscIdAsc(
			GrammarSubcategoryEntity subcategory);

	// Retrieves the lesson with the highest display order within a subcategory.
	GrammarLessonEntity findTopBySubcategoryOrderByDisplayOrderDesc(
			GrammarSubcategoryEntity subcategory);

	// Retrieves a lesson together with its subcategory.
	@EntityGraph(attributePaths = {"subcategory", "subcategory.category"})
	Optional<GrammarLessonEntity> findWithSubcategoryById(Long id);

	// ---------- Dependency Checks ----------

	// Checks whether a subcategory contains any lessons.
	boolean existsBySubcategory(GrammarSubcategoryEntity subcategory);

}
