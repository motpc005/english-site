package com.english.site.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.english.site.entity.GrammarLessonEntity;
import com.english.site.entity.GrammarLessonRelatedEntity;

public interface GrammarLessonRelatedRepository extends JpaRepository<GrammarLessonRelatedEntity, Long> {

	// ---------- Read ----------

	// Retrieves all related lessons for a lesson in display order.
	@EntityGraph(attributePaths = "relatedLesson")
	List<GrammarLessonRelatedEntity> findByLessonOrderByDisplayOrderAscIdAsc(
			GrammarLessonEntity lesson);

	// Counts how many related lessons are assigned to a lesson.
	long countByLesson(GrammarLessonEntity lesson);

	// Checks whether a lesson is already linked to another lesson.
	boolean existsByLessonAndRelatedLesson(
			GrammarLessonEntity lesson,
			GrammarLessonEntity relatedLesson);

	// ---------- Dependency Checks ----------

	// Checks whether a lesson is used as a recommended lesson.
	boolean existsByRelatedLesson(GrammarLessonEntity relatedLesson);

	// Deletes recommendation records created by a lesson.
	void deleteByLesson(GrammarLessonEntity lesson);

	// Deletes recommendation records pointing to a lesson.
	void deleteByRelatedLesson(GrammarLessonEntity relatedLesson);

}
