package com.english.site.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.english.site.entity.GrammarLessonEntity;
import com.english.site.entity.GrammarSubcategoryEntity;
import com.english.site.repository.GrammarLessonRelatedRepository;
import com.english.site.repository.GrammarLessonRepository;
import com.english.site.repository.GrammarSubcategoryRepository;

@Service
public class GrammarLessonService {

	private final GrammarLessonRepository grammarLessonRepository;
	private final GrammarSubcategoryRepository grammarSubcategoryRepository;
	private final GrammarLessonRelatedRepository grammarLessonRelatedRepository;

	public GrammarLessonService(
			GrammarLessonRepository grammarLessonRepository,
			GrammarSubcategoryRepository grammarSubcategoryRepository,
			GrammarLessonRelatedRepository grammarLessonRelatedRepository) {
		this.grammarLessonRepository = grammarLessonRepository;
		this.grammarSubcategoryRepository = grammarSubcategoryRepository;
		this.grammarLessonRelatedRepository = grammarLessonRelatedRepository;
	}

	// ---------- Create ----------

	// Creates a lesson under the selected subcategory.
	@Transactional
	public GrammarLessonEntity createLesson(
			Long subcategoryId,
			String title,
			String quickExplanation,
			String detailedExplanation,
			String usageNotes,
			String toeicApplication,
			Boolean isPublished,
			Integer displayOrder) {

		GrammarSubcategoryEntity subcategory = getSubcategoryById(subcategoryId);

		List<GrammarLessonEntity> lessons = grammarLessonRepository
				.findBySubcategoryOrderByDisplayOrderAscIdAsc(subcategory);

		if (displayOrder == null) {
			displayOrder = lessons.size() + 1;
		}

		validateDisplayOrder(displayOrder, lessons.size() + 1);

		for (GrammarLessonEntity lesson : lessons) {
			if (lesson.getDisplayOrder() >= displayOrder) {
				lesson.setDisplayOrder(lesson.getDisplayOrder() + 1);
			}
		}

		if (isPublished == null) {
			isPublished = false;
		}

		GrammarLessonEntity lesson = new GrammarLessonEntity(
				subcategory,
				title.trim(),
				quickExplanation,
				detailedExplanation,
				usageNotes,
				toeicApplication,
				isPublished,
				displayOrder);

		return grammarLessonRepository.save(lesson);
	}

	// ---------- Read ----------

	// Retrieves all lessons belonging to a subcategory.
	@Transactional(readOnly = true)
	public List<GrammarLessonEntity> getLessonsBySubcategory(Long subcategoryId) {
		GrammarSubcategoryEntity subcategory = getSubcategoryById(subcategoryId);

		return grammarLessonRepository.findBySubcategoryOrderByDisplayOrderAscIdAsc(subcategory);
	}

	// Retrieves published lessons belonging to a subcategory.
	@Transactional(readOnly = true)
	public List<GrammarLessonEntity> getPublishedLessonsBySubcategory(Long subcategoryId) {
		GrammarSubcategoryEntity subcategory = getSubcategoryById(subcategoryId);

		return grammarLessonRepository.findBySubcategoryAndIsPublishedTrueOrderByDisplayOrderAscIdAsc(
				subcategory);
	}

	// Retrieves one lesson by ID.
	@Transactional(readOnly = true)
	public GrammarLessonEntity getLessonById(Long id) {
		return grammarLessonRepository.findWithSubcategoryById(id)
				.orElseThrow(() -> new IllegalArgumentException("Lesson not found."));
	}

	// Gets all grammar lessons.
	@Transactional(readOnly = true)
	public List<GrammarLessonEntity> getAllLessons() {
		return grammarLessonRepository.findAllByOrderByDisplayOrderAscIdAsc();
	}

	// ---------- Update ----------

	// Updates a lesson and adjusts its display order.
	@Transactional
	public GrammarLessonEntity editLesson(
			Long id,
			String title,
			String quickExplanation,
			String detailedExplanation,
			String usageNotes,
			String toeicApplication,
			Boolean isPublished,
			Integer displayOrder) {

		GrammarLessonEntity lesson = getLessonById(id);
		GrammarSubcategoryEntity subcategory = lesson.getSubcategory();

		List<GrammarLessonEntity> lessons = grammarLessonRepository
				.findBySubcategoryOrderByDisplayOrderAscIdAsc(subcategory);

		if (displayOrder == null) {
			displayOrder = lesson.getDisplayOrder();
		}

		if (isPublished == null) {
			isPublished = false;
		}

		validateDisplayOrder(displayOrder, lessons.size());

		int oldDisplayOrder = lesson.getDisplayOrder();

		if (displayOrder < oldDisplayOrder) {
			for (GrammarLessonEntity other : lessons) {
				if (!other.getId().equals(id)
						&& other.getDisplayOrder() >= displayOrder
						&& other.getDisplayOrder() < oldDisplayOrder) {
					other.setDisplayOrder(other.getDisplayOrder() + 1);
				}
			}
		} else if (displayOrder > oldDisplayOrder) {
			for (GrammarLessonEntity other : lessons) {
				if (!other.getId().equals(id)
						&& other.getDisplayOrder() > oldDisplayOrder
						&& other.getDisplayOrder() <= displayOrder) {
					other.setDisplayOrder(other.getDisplayOrder() - 1);
				}
			}
		}

		lesson.setTitle(title.trim());
		lesson.setQuickExplanation(quickExplanation);
		lesson.setDetailedExplanation(detailedExplanation);
		lesson.setUsageNotes(usageNotes);
		lesson.setToeicApplication(toeicApplication);
		lesson.setIsPublished(isPublished);
		lesson.setDisplayOrder(displayOrder);

		return grammarLessonRepository.save(lesson);
	}

	// ---------- Delete ----------

	// Deletes a lesson and its related records.
	@Transactional
	public void deleteLesson(Long id) {
		GrammarLessonEntity lesson = getLessonById(id);
		GrammarSubcategoryEntity subcategory = lesson.getSubcategory();
		int deletedDisplayOrder = lesson.getDisplayOrder();

		grammarLessonRelatedRepository.deleteByLesson(lesson);
		grammarLessonRelatedRepository.deleteByRelatedLesson(lesson);

		grammarLessonRepository.delete(lesson);

		List<GrammarLessonEntity> lessons = grammarLessonRepository
				.findBySubcategoryOrderByDisplayOrderAscIdAsc(subcategory);

		for (GrammarLessonEntity other : lessons) {
			if (other.getDisplayOrder() > deletedDisplayOrder) {
				other.setDisplayOrder(other.getDisplayOrder() - 1);
			}
		}
	}

	// ---------- Private Helper Methods ----------

	// Retrieves a subcategory by ID.
	private GrammarSubcategoryEntity getSubcategoryById(Long subcategoryId) {
		return grammarSubcategoryRepository.findById(subcategoryId)
				.orElseThrow(() -> new IllegalArgumentException("Subcategory not found."));
	}

	// Checks whether the display order is within the allowed range.
	private void validateDisplayOrder(Integer displayOrder, int maximum) {
		if (displayOrder < 1 || displayOrder > maximum) {
			throw new IllegalArgumentException(
					"Display order must be between 1 and " + maximum + ".");
		}
	}
}
