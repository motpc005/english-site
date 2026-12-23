package com.english.site.repository; 

import org.springframework.data.jpa.repository.JpaRepository;

import com.english.site.entity.PronunciationCategoryEntity;

public interface PronunciationCategoryRepository extends JpaRepository<PronunciationCategoryEntity, Long> {

}
