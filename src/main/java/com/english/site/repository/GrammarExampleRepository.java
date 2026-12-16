package com.english.site.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.english.site.entity.GrammarExampleEntity;
import com.english.site.entity.GrammarLessonEntity;

public interface GrammarExampleRepository extends JpaRepository<GrammarExampleEntity, Long> {

	// ---------- Read ----------

	// Retrieves all examples belonging to a lesson in display order.
	List<GrammarExampleEntity> findByLessonOrderByDisplayOrderAscIdAsc(
			GrammarLessonEntity lesson);

}
