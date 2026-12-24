package com.english.site.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.english.site.entity.PronunciationLessonEntity;
import com.english.site.entity.PronunciationLessonRelatedEntity;

public interface PronunciationLessonRelatedRepository extends JpaRepository<PronunciationLessonRelatedEntity, Long> {

	// ---------- Read ----------
	List<PronunciationLessonRelatedEntity> findByLessonOrderByDisplayOrderAscIdAsc(
			PronunciationLessonEntity lesson);

	// ---------- Validation ----------
	boolean existsByLessonAndRelatedLesson(
			PronunciationLessonEntity lesson, PronunciationLessonEntity relatedLesson);

	boolean existsByLessonAndRelatedLessonAndIdNot(
			PronunciationLessonEntity lesson, PronunciationLessonEntity relatedLesson, Long id);

	// ---------- Delete ----------
	void deleteByLesson(PronunciationLessonEntity lesson);

}
