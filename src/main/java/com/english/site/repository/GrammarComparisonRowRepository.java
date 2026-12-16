package com.english.site.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.english.site.entity.GrammarComparisonRowEntity;
import com.english.site.entity.GrammarLessonEntity;

public interface GrammarComparisonRowRepository extends JpaRepository<GrammarComparisonRowEntity, Long> {

	// ---------- Read ----------

	// Retrieves all comparison rows belonging to a lesson in display order.
	List<GrammarComparisonRowEntity> findByLessonOrderByDisplayOrderAscIdAsc(
			GrammarLessonEntity lesson);

}
