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

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "grammar_mistake")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class GrammarMistakeEntity {

	// ---------- Primary Key ----------
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// ---------- Lesson Relationship ----------
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "lesson_id", nullable = false)
	private GrammarLessonEntity lesson;

	// ---------- Mistake Fields ----------
	@Column(name = "display_order", nullable = false)
	private Integer displayOrder = 1;

	@Column(name = "incorrect_text", columnDefinition = "TEXT", nullable = false)
	private String incorrectText;

	@Column(name = "correct_text", columnDefinition = "TEXT", nullable = false)
	private String correctText;

	@Column(columnDefinition = "TEXT")
	private String explanation;

	// ---------- Timestamp Fields ----------
	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@Column(name = "updated_at", nullable = false)
	private LocalDateTime updatedAt;

	// ---------- Constructor ----------
	public GrammarMistakeEntity(
			GrammarLessonEntity lesson,
			Integer displayOrder,
			String incorrectText,
			String correctText,
			String explanation) {

		this.lesson = lesson;
		this.displayOrder = displayOrder;
		this.incorrectText = incorrectText;
		this.correctText = correctText;
		this.explanation = explanation;
	}

	// ---------- Timestamp Methods ----------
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
