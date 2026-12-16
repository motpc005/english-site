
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
@Table(name = "grammar_lesson_related", uniqueConstraints = {
		@UniqueConstraint(name = "uk_grammar_lesson_related", columnNames = { "lesson_id", "related_lesson_id" })
})
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class GrammarLessonRelatedEntity {

	// ---------- Primary Key ----------

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// ---------- Lesson Relationships ----------

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "lesson_id", nullable = false)
	private GrammarLessonEntity lesson;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "related_lesson_id", nullable = false)
	private GrammarLessonEntity relatedLesson;

	// ---------- Display Order ----------

	@Column(name = "display_order", nullable = false)
	private Integer displayOrder = 1;

	// ---------- Timestamps ----------

	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@Column(name = "updated_at", nullable = false)
	private LocalDateTime updatedAt;

	// ---------- Constructor ----------

	public GrammarLessonRelatedEntity(
			GrammarLessonEntity lesson,
			GrammarLessonEntity relatedLesson,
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
