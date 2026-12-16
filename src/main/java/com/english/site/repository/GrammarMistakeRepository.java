package com.english.site.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.english.site.entity.GrammarLessonEntity;
import com.english.site.entity.GrammarMistakeEntity;

public interface GrammarMistakeRepository extends JpaRepository<GrammarMistakeEntity, Long> {

	// ---------- Read ----------

	// Retrieves all common mistakes belonging to a lesson in display order.
	List<GrammarMistakeEntity> findByLessonOrderByDisplayOrderAscIdAsc(
			GrammarLessonEntity lesson);

}
