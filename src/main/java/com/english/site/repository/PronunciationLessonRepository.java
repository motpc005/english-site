package com.english.site.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.english.site.entity.PronunciationCategoryEntity;
import com.english.site.entity.PronunciationLessonEntity;

public interface PronunciationLessonRepository extends JpaRepository<PronunciationLessonEntity, Long> {

	// ---------- Read ----------
	List<PronunciationLessonEntity> findAllByOrderByCategory_DisplayOrderAscDisplayOrderAscIdAsc();

	List<PronunciationLessonEntity> findByIsPublishedTrueOrderByCategory_DisplayOrderAscDisplayOrderAscIdAsc();

	// ---------- Validation ----------
	boolean existsBySlug(String slug);

	boolean existsBySlugAndIdNot(String slug, Long id);

	boolean existsByCategory(PronunciationCategoryEntity category);

	// ---------- Display Order ----------
	PronunciationLessonEntity findTopByCategoryOrderByDisplayOrderDesc(PronunciationCategoryEntity category);
}