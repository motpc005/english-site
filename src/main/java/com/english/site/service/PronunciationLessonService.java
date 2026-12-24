package com.english.site.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.english.site.entity.PronunciationCategoryEntity;
import com.english.site.entity.PronunciationLessonEntity;
import com.english.site.repository.PronunciationLessonRepository;

@Service
public class PronunciationLessonService {

	// ---------- Fields (Dependencies) ----------
	private final PronunciationLessonRepository pronunciationLessonRepository;

	// ---------- Constructor ----------
	public PronunciationLessonService(PronunciationLessonRepository pronunciationLessonRepository) {
		this.pronunciationLessonRepository = pronunciationLessonRepository;
	}

	// ---------- Create ----------
	public PronunciationLessonEntity createPronunciationLesson(
			PronunciationCategoryEntity category, String slug, String title, String titleEn, String searchKeywords,
			String introduction, String ruleSummary, String explanation, String toeicApplication,
			Integer displayOrder, Boolean isPublished) {

		PronunciationLessonEntity lesson = new PronunciationLessonEntity(
				category, slug, title, titleEn, searchKeywords, introduction,
				ruleSummary, explanation, toeicApplication, displayOrder, isPublished);

		return pronunciationLessonRepository.save(lesson);
	}

	// ---------- Read ----------
	public List<PronunciationLessonEntity> getAllLessons() {
		return pronunciationLessonRepository.findAllByOrderByCategory_DisplayOrderAscDisplayOrderAscIdAsc();
	}

	public List<PronunciationLessonEntity> getPublishedLessons() {
		return pronunciationLessonRepository.findByIsPublishedTrueOrderByCategory_DisplayOrderAscDisplayOrderAscIdAsc();
	}

	// ---------- Update ----------
	public PronunciationLessonEntity editPronunciationLesson(
			Long id, PronunciationCategoryEntity category, String slug, String title, String titleEn,
			String searchKeywords, String introduction, String ruleSummary, String explanation,
			String toeicApplication, Integer displayOrder, Boolean isPublished) {

		PronunciationLessonEntity lesson = pronunciationLessonRepository.findById(id).orElseThrow();
		lesson.setCategory(category);
		lesson.setSlug(slug);
		lesson.setTitle(title);
		lesson.setTitleEn(titleEn);
		lesson.setSearchKeywords(searchKeywords);
		lesson.setIntroduction(introduction);
		lesson.setRuleSummary(ruleSummary);
		lesson.setExplanation(explanation);
		lesson.setToeicApplication(toeicApplication);
		lesson.setDisplayOrder(displayOrder);
		lesson.setIsPublished(isPublished);

		return pronunciationLessonRepository.save(lesson);
	}

	// ---------- Delete ----------
	public void deletePronunciationLesson(Long id) {
		pronunciationLessonRepository.deleteById(id);
	}

	// ---------- Private Helper Methods (Reusable Methods) ----------
	private void validateSlug(String slug, Long id) {

		if (slug == null || slug.isBlank()) {
			throw new IllegalArgumentException("Please enter a URL name.");
		}

		if (id == null) {
			if (pronunciationLessonRepository.existsBySlug(slug)) {
				throw new IllegalArgumentException("This URL name already exists.");
			}
		} else if (pronunciationLessonRepository.existsBySlugAndIdNot(slug, id)) {
			throw new IllegalArgumentException("This URL name already exists.");
		}
	}

}
