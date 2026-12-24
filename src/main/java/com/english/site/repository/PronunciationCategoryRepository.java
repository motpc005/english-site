package com.english.site.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.english.site.entity.PronunciationCategoryEntity;

public interface PronunciationCategoryRepository extends JpaRepository<PronunciationCategoryEntity, Long> {

	// ---------- Read ----------
	List<PronunciationCategoryEntity> findAllByOrderByDisplayOrderAscIdAsc();

	// ---------- Validation ----------
	boolean existsByNameEn(String nameEn);
	boolean existsByNameEnAndIdNot(String nameEn, Long id);

	// ---------- Display Order ----------
	PronunciationCategoryEntity findTopByOrderByDisplayOrderDesc();
}