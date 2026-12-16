package com.english.site.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.english.site.entity.GrammarLessonEntity;
import com.english.site.entity.GrammarMistakeEntity;
import com.english.site.repository.GrammarLessonRepository;
import com.english.site.repository.GrammarMistakeRepository;

@Service
public class GrammarMistakeService {

	private final GrammarMistakeRepository grammarMistakeRepository;
	private final GrammarLessonRepository grammarLessonRepository;

	public GrammarMistakeService(
			GrammarMistakeRepository grammarMistakeRepository,
			GrammarLessonRepository grammarLessonRepository) {
		this.grammarMistakeRepository = grammarMistakeRepository;
		this.grammarLessonRepository = grammarLessonRepository;
	}

	// ---------- Create ----------

	// Creates a mistake under the selected lesson.
	@Transactional
	public GrammarMistakeEntity createMistake(
			Long lessonId,
			String incorrectText,
			String correctText,
			String explanation,
			Integer displayOrder) {

		GrammarLessonEntity lesson = getLessonById(lessonId);

		List<GrammarMistakeEntity> mistakes = grammarMistakeRepository.findByLessonOrderByDisplayOrderAscIdAsc(lesson);

		if (displayOrder == null) {
			displayOrder = mistakes.size() + 1;
		}

		validateDisplayOrder(displayOrder, mistakes.size() + 1);

		for (GrammarMistakeEntity mistake : mistakes) {
			if (mistake.getDisplayOrder() >= displayOrder) {
				mistake.setDisplayOrder(mistake.getDisplayOrder() + 1);
			}
		}

		GrammarMistakeEntity mistake = new GrammarMistakeEntity(
				lesson,
				displayOrder,
				incorrectText,
				correctText,
				explanation);

		return grammarMistakeRepository.save(mistake);
	}

	// ---------- Read ----------

	// Retrieves all mistakes belonging to a lesson.
	public List<GrammarMistakeEntity> getMistakesByLesson(Long lessonId) {
		GrammarLessonEntity lesson = getLessonById(lessonId);

		return grammarMistakeRepository.findByLessonOrderByDisplayOrderAscIdAsc(lesson);
	}

	// Retrieves one mistake by ID.
	public GrammarMistakeEntity getMistakeById(Long id) {
		return grammarMistakeRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Mistake not found."));
	}

	// ---------- Update ----------

	// Updates a mistake and adjusts its display order.
	@Transactional
	public GrammarMistakeEntity editMistake(
			Long id,
			String incorrectText,
			String correctText,
			String explanation,
			Integer displayOrder) {

		GrammarMistakeEntity mistake = getMistakeById(id);
		GrammarLessonEntity lesson = mistake.getLesson();

		List<GrammarMistakeEntity> mistakes = grammarMistakeRepository.findByLessonOrderByDisplayOrderAscIdAsc(lesson);

		if (displayOrder == null) {
			displayOrder = mistake.getDisplayOrder();
		}

		validateDisplayOrder(displayOrder, mistakes.size());

		int oldDisplayOrder = mistake.getDisplayOrder();

		if (displayOrder < oldDisplayOrder) {
			for (GrammarMistakeEntity other : mistakes) {
				if (!other.getId().equals(id)
						&& other.getDisplayOrder() >= displayOrder
						&& other.getDisplayOrder() < oldDisplayOrder) {
					other.setDisplayOrder(other.getDisplayOrder() + 1);
				}
			}
		} else if (displayOrder > oldDisplayOrder) {
			for (GrammarMistakeEntity other : mistakes) {
				if (!other.getId().equals(id)
						&& other.getDisplayOrder() > oldDisplayOrder
						&& other.getDisplayOrder() <= displayOrder) {
					other.setDisplayOrder(other.getDisplayOrder() - 1);
				}
			}
		}

		mistake.setIncorrectText(incorrectText);
		mistake.setCorrectText(correctText);
		mistake.setExplanation(explanation);
		mistake.setDisplayOrder(displayOrder);

		return grammarMistakeRepository.save(mistake);
	}

	// ---------- Delete ----------

	// Deletes a mistake and adjusts the remaining display order.
	@Transactional
	public void deleteMistake(Long id) {
		GrammarMistakeEntity mistake = getMistakeById(id);
		GrammarLessonEntity lesson = mistake.getLesson();

		int deletedDisplayOrder = mistake.getDisplayOrder();

		grammarMistakeRepository.delete(mistake);

		List<GrammarMistakeEntity> mistakes = grammarMistakeRepository.findByLessonOrderByDisplayOrderAscIdAsc(lesson);

		for (GrammarMistakeEntity other : mistakes) {
			if (other.getDisplayOrder() > deletedDisplayOrder) {
				other.setDisplayOrder(other.getDisplayOrder() - 1);
			}
		}
	}

	// ---------- Private Helper Methods ----------

	// Retrieves a lesson by ID.
	private GrammarLessonEntity getLessonById(Long lessonId) {
		return grammarLessonRepository.findById(lessonId)
				.orElseThrow(() -> new IllegalArgumentException("Lesson not found."));
	}

	// Checks whether the display order is within the allowed range.
	private void validateDisplayOrder(Integer displayOrder, int maximum) {
		if (displayOrder < 1 || displayOrder > maximum) {
			throw new IllegalArgumentException(
					"Display order must be between 1 and " + maximum + ".");
		}
	}
}
