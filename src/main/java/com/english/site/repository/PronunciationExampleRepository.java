package com.english.site.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.english.site.entity.PronunciationExampleEntity;
import com.english.site.entity.PronunciationExampleEntity.ExampleSection;
import com.english.site.entity.PronunciationLessonEntity;

public interface PronunciationExampleRepository extends JpaRepository<PronunciationExampleEntity, Long> {

	// ---------- Read ----------
	List<PronunciationExampleEntity> findByLessonAndSectionOrderByDisplayOrderAscIdAsc(
			PronunciationLessonEntity lesson, ExampleSection section);

	List<PronunciationExampleEntity> findByLessonOrderByDisplayOrderAscIdAsc(
			PronunciationLessonEntity lesson);

	// ---------- Validation ----------
	boolean existsByLesson(PronunciationLessonEntity lesson);

	// ---------- Delete ----------
	void deleteByLesson(PronunciationLessonEntity lesson);
}