package com.english.site.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.english.site.entity.GrammarComparisonRowEntity;
import com.english.site.entity.GrammarLessonEntity;
import com.english.site.repository.GrammarComparisonRowRepository;
import com.english.site.repository.GrammarLessonRepository;

@Service
public class GrammarComparisonRowService {

	private final GrammarComparisonRowRepository grammarComparisonRowRepository;
	private final GrammarLessonRepository grammarLessonRepository;

	public GrammarComparisonRowService(
			GrammarComparisonRowRepository grammarComparisonRowRepository,
			GrammarLessonRepository grammarLessonRepository) {
		this.grammarComparisonRowRepository = grammarComparisonRowRepository;
		this.grammarLessonRepository = grammarLessonRepository;
	}

	// ---------- Create ----------

	// Creates a comparison row under the selected lesson.
	@Transactional
	public GrammarComparisonRowEntity createComparisonRow(
			Long lessonId,
			String leftLabel,
			String leftContent,
			String rightLabel,
			String rightContent,
			Integer displayOrder) {

		GrammarLessonEntity lesson = getLessonById(lessonId);

		List<GrammarComparisonRowEntity> rows = grammarComparisonRowRepository
				.findByLessonOrderByDisplayOrderAscIdAsc(lesson);

		if (displayOrder == null) {
			displayOrder = rows.size() + 1;
		}

		validateDisplayOrder(displayOrder, rows.size() + 1);

		for (GrammarComparisonRowEntity row : rows) {
			if (row.getDisplayOrder() >= displayOrder) {
				row.setDisplayOrder(row.getDisplayOrder() + 1);
			}
		}

		GrammarComparisonRowEntity row = new GrammarComparisonRowEntity(
				lesson,
				displayOrder,
				leftLabel,
				leftContent,
				rightLabel,
				rightContent);

		return grammarComparisonRowRepository.save(row);
	}

	// ---------- Read ----------

	// Retrieves all comparison rows belonging to a lesson.
	public List<GrammarComparisonRowEntity> getComparisonRowsByLesson(Long lessonId) {
		GrammarLessonEntity lesson = getLessonById(lessonId);

		return grammarComparisonRowRepository.findByLessonOrderByDisplayOrderAscIdAsc(lesson);
	}

	// Retrieves one comparison row by ID.
	public GrammarComparisonRowEntity getComparisonRowById(Long id) {
		return grammarComparisonRowRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Comparison row not found."));
	}

	// ---------- Update ----------

	// Updates a comparison row and adjusts its display order.
	@Transactional
	public GrammarComparisonRowEntity editComparisonRow(
			Long id,
			String leftLabel,
			String leftContent,
			String rightLabel,
			String rightContent,
			Integer displayOrder) {

		GrammarComparisonRowEntity row = getComparisonRowById(id);
		GrammarLessonEntity lesson = row.getLesson();

		List<GrammarComparisonRowEntity> rows = grammarComparisonRowRepository
				.findByLessonOrderByDisplayOrderAscIdAsc(lesson);

		if (displayOrder == null) {
			displayOrder = row.getDisplayOrder();
		}

		validateDisplayOrder(displayOrder, rows.size());

		int oldDisplayOrder = row.getDisplayOrder();

		if (displayOrder < oldDisplayOrder) {
			for (GrammarComparisonRowEntity other : rows) {
				if (!other.getId().equals(id)
						&& other.getDisplayOrder() >= displayOrder
						&& other.getDisplayOrder() < oldDisplayOrder) {
					other.setDisplayOrder(other.getDisplayOrder() + 1);
				}
			}
		} else if (displayOrder > oldDisplayOrder) {
			for (GrammarComparisonRowEntity other : rows) {
				if (!other.getId().equals(id)
						&& other.getDisplayOrder() > oldDisplayOrder
						&& other.getDisplayOrder() <= displayOrder) {
					other.setDisplayOrder(other.getDisplayOrder() - 1);
				}
			}
		}

		row.setLeftLabel(leftLabel);
		row.setLeftContent(leftContent);
		row.setRightLabel(rightLabel);
		row.setRightContent(rightContent);
		row.setDisplayOrder(displayOrder);

		return grammarComparisonRowRepository.save(row);
	}

	// ---------- Delete ----------

	// Deletes a comparison row and adjusts the remaining display order.
	@Transactional
	public void deleteComparisonRow(Long id) {
		GrammarComparisonRowEntity row = getComparisonRowById(id);
		GrammarLessonEntity lesson = row.getLesson();

		int deletedDisplayOrder = row.getDisplayOrder();

		grammarComparisonRowRepository.delete(row);

		List<GrammarComparisonRowEntity> rows = grammarComparisonRowRepository
				.findByLessonOrderByDisplayOrderAscIdAsc(lesson);

		for (GrammarComparisonRowEntity other : rows) {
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
