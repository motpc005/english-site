package com.english.site.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.english.site.entity.GrammarLessonEntity;
import com.english.site.entity.GrammarLessonRelatedEntity;
import com.english.site.repository.GrammarLessonRelatedRepository;
import com.english.site.repository.GrammarLessonRepository;

@Service
public class GrammarLessonRelatedService {

	private final GrammarLessonRelatedRepository grammarLessonRelatedRepository;
	private final GrammarLessonRepository grammarLessonRepository;

	public GrammarLessonRelatedService(
			GrammarLessonRelatedRepository grammarLessonRelatedRepository,
			GrammarLessonRepository grammarLessonRepository) {
		this.grammarLessonRelatedRepository = grammarLessonRelatedRepository;
		this.grammarLessonRepository = grammarLessonRepository;
	}

	// ---------- Create ----------

	// Adds a related lesson.
	@Transactional
	public void createRelatedLesson(Long lessonId, Long relatedLessonId, Integer displayOrder) {

		GrammarLessonEntity lesson = getLessonById(lessonId);
		GrammarLessonEntity relatedLesson = getLessonById(relatedLessonId);

		if (lessonId.equals(relatedLessonId)) {
			throw new IllegalArgumentException("A lesson cannot be related to itself.");
		}

		if (grammarLessonRelatedRepository.existsByLessonAndRelatedLesson(lesson, relatedLesson)) {
			throw new IllegalArgumentException("This related lesson has already been added.");
		}

		long relatedLessonCount = grammarLessonRelatedRepository.countByLesson(lesson);

		if (relatedLessonCount >= 3) {
			throw new IllegalArgumentException("A maximum of three related lessons is allowed.");
		}

		if (displayOrder == null) {
			displayOrder = (int) relatedLessonCount + 1;
		}

		validateDisplayOrder(displayOrder, (int) relatedLessonCount + 1);

		GrammarLessonRelatedEntity related = new GrammarLessonRelatedEntity(
				lesson, relatedLesson, displayOrder);

		grammarLessonRelatedRepository.save(related);
	}

	// ---------- Read ----------

	// Gets related lessons for a lesson.
	public List<GrammarLessonRelatedEntity> getRelatedLessons(Long lessonId) {

		GrammarLessonEntity lesson = getLessonById(lessonId);

		return grammarLessonRelatedRepository.findByLessonOrderByDisplayOrderAscIdAsc(lesson);
	}

	// Gets a related lesson record by ID.
	public GrammarLessonRelatedEntity getRelatedLessonById(Long id) {

		return grammarLessonRelatedRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Related lesson not found."));
	}

	// ---------- Update ----------

	// Updates a related lesson.
	@Transactional
	public void editRelatedLesson(Long id, Long relatedLessonId, Integer displayOrder) {

		GrammarLessonRelatedEntity related = getRelatedLessonById(id);

		GrammarLessonEntity lesson = related.getLesson();
		GrammarLessonEntity newRelatedLesson = getLessonById(relatedLessonId);

		if (lesson.getId().equals(relatedLessonId)) {
			throw new IllegalArgumentException("A lesson cannot be related to itself.");
		}

		if (!related.getRelatedLesson().getId().equals(relatedLessonId)
				&& grammarLessonRelatedRepository.existsByLessonAndRelatedLesson(lesson, newRelatedLesson)) {
			throw new IllegalArgumentException("This related lesson has already been added.");
		}

		if (displayOrder == null) {
			displayOrder = related.getDisplayOrder();
		}

		validateDisplayOrder(displayOrder, 3);

		related.setRelatedLesson(newRelatedLesson);
		related.setDisplayOrder(displayOrder);

		grammarLessonRelatedRepository.save(related);
	}

	// ---------- Delete ----------

	// Deletes a related lesson and adjusts the remaining display order.
	@Transactional
	public void deleteRelatedLesson(Long id) {

		GrammarLessonRelatedEntity related = getRelatedLessonById(id);
		GrammarLessonEntity lesson = related.getLesson();
		Integer deletedOrder = related.getDisplayOrder();

		grammarLessonRelatedRepository.delete(related);

		List<GrammarLessonRelatedEntity> relatedLessons = grammarLessonRelatedRepository
				.findByLessonOrderByDisplayOrderAscIdAsc(lesson);

		for (GrammarLessonRelatedEntity remaining : relatedLessons) {
			if (remaining.getDisplayOrder() > deletedOrder) {
				remaining.setDisplayOrder(remaining.getDisplayOrder() - 1);
			}
		}
	}

	// ---------- Private Helper Methods ----------

	// Gets a lesson by ID.
	private GrammarLessonEntity getLessonById(Long id) {

		return grammarLessonRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Grammar lesson not found."));
	}

	// Checks whether the display order is valid.
	private void validateDisplayOrder(Integer displayOrder, Integer maxOrder) {

		if (displayOrder < 1 || displayOrder > maxOrder) {
			throw new IllegalArgumentException("Display order is out of range.");
		}
	}
}
