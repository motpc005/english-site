package com.english.site.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.english.site.entity.PronunciationLessonEntity;
import com.english.site.entity.PronunciationLessonRelatedEntity;
import com.english.site.repository.PronunciationLessonRelatedRepository;
import com.english.site.repository.PronunciationLessonRepository;

@Service
public class PronunciationLessonRelatedService {

	// ---------- Fields (Dependencies) ----------
	private final PronunciationLessonRelatedRepository pronunciationLessonRelatedRepository;
	private final PronunciationLessonRepository pronunciationLessonRepository;

	// ---------- Constructor ----------
	public PronunciationLessonRelatedService(
			PronunciationLessonRelatedRepository pronunciationLessonRelatedRepository,
			PronunciationLessonRepository pronunciationLessonRepository) {
		this.pronunciationLessonRelatedRepository = pronunciationLessonRelatedRepository;
		this.pronunciationLessonRepository = pronunciationLessonRepository;
	}

	// ---------- Create ----------
	public PronunciationLessonRelatedEntity createLessonRelation(
			PronunciationLessonEntity lesson, PronunciationLessonEntity relatedLesson, Integer displayOrder) {

		PronunciationLessonRelatedEntity lessonRelation = new PronunciationLessonRelatedEntity(
				lesson, relatedLesson, displayOrder);

		return pronunciationLessonRelatedRepository.save(lessonRelation);
	}

	// ---------- Read ----------
	public List<PronunciationLessonRelatedEntity> getLessonRelationsByLesson(PronunciationLessonEntity lesson) {
		return pronunciationLessonRelatedRepository.findByLessonOrderByDisplayOrderAscIdAsc(lesson);
	}

	// ---------- Update ----------
	public PronunciationLessonRelatedEntity editPronunciationLessonRelation(
			Long id, PronunciationLessonEntity lesson, PronunciationLessonEntity relatedLesson, Integer displayOrder) {

		PronunciationLessonRelatedEntity lessonRelation = pronunciationLessonRelatedRepository.findById(id)
				.orElseThrow();
		lessonRelation.setLesson(lesson);
		lessonRelation.setRelatedLesson(relatedLesson);
		lessonRelation.setDisplayOrder(displayOrder);

		return pronunciationLessonRelatedRepository.save(lessonRelation);
	}

	// ---------- Delete ----------
	public void deletePronunciationLessonRelation(Long id) {
		pronunciationLessonRelatedRepository.deleteById(id);
	}

	// ---------- Private Helper Methods (Reusable Methods) ----------

	private void validateLessons(PronunciationLessonEntity lesson, PronunciationLessonEntity relatedLesson) {

		if (lesson == null || lesson.getId() == null
				|| !pronunciationLessonRepository.existsById(lesson.getId())) {
			throw new IllegalArgumentException("Please select a valid lesson.");
		}

		if (relatedLesson == null || relatedLesson.getId() == null
				|| !pronunciationLessonRepository.existsById(relatedLesson.getId())) {
			throw new IllegalArgumentException("Please select a valid related lesson.");
		}

		if (lesson.getId().equals(relatedLesson.getId())) {
			throw new IllegalArgumentException("A lesson cannot be related to itself.");
		}
	}

	private void validateLessonRelation(
			PronunciationLessonEntity lesson, PronunciationLessonEntity relatedLesson, Long id) {

		if (id == null) {
			if (pronunciationLessonRelatedRepository.existsByLessonAndRelatedLesson(lesson, relatedLesson)) {
				throw new IllegalArgumentException("This lesson relationship already exists.");
			}
		} else if (pronunciationLessonRelatedRepository.existsByLessonAndRelatedLessonAndIdNot(
				lesson, relatedLesson, id)) {
			throw new IllegalArgumentException("This lesson relationship already exists.");
		}
	}

}
