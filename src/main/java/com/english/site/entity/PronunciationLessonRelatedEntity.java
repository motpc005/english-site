package com.english.site.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "pronunciation_lesson_related", uniqueConstraints = {
		@UniqueConstraint(columnNames = { "lesson_id", "related_lesson_id" })
})
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PronunciationLessonRelatedEntity {

	// ---------- Primary Key ----------
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// ---------- Lesson Relationships ----------
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "lesson_id", nullable = false)
	private PronunciationLessonEntity lesson;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "related_lesson_id", nullable = false)
	private PronunciationLessonEntity relatedLesson;

	// ---------- Related Lesson Fields ----------
	@Column(name = "display_order", nullable = false)
	private Integer displayOrder = 1;

	// ---------- Timestamp Fields ----------
	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@Column(name = "updated_at", nullable = false)
	private LocalDateTime updatedAt;

	// ---------- Constructor ----------
	public PronunciationLessonRelatedEntity(
			PronunciationLessonEntity lesson,
			PronunciationLessonEntity relatedLesson,
			Integer displayOrder) {
		this.lesson = lesson;
		this.relatedLesson = relatedLesson;
		this.displayOrder = displayOrder;
	}

	// ---------- Automatic Timestamp Updates ----------
	@PrePersist
	private void onCreate() {
		LocalDateTime now = LocalDateTime.now();
		createdAt = now;
		updatedAt = now;
	}

	@PreUpdate
	private void onUpdate() {
		updatedAt = LocalDateTime.now();
	}
}