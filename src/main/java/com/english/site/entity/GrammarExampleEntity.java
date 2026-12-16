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
@Table(name = "grammar_example")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class GrammarExampleEntity {

	// ---------- Primary Key ----------
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// ---------- Lesson Relationship ----------
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "lesson_id", nullable = false)
	private GrammarLessonEntity lesson;

	// ---------- Example Fields ----------
	@Column(name = "display_order", nullable = false)
	private Integer displayOrder = 1;

	@Column(nullable = false, columnDefinition = "TEXT")
	private String sentence;

	@Column(name = "sentence_ja", columnDefinition = "TEXT")
	private String sentenceJa;

	@Column(columnDefinition = "TEXT")
	private String explanation;

	// ---------- Timestamp Fields ----------
	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@Column(name = "updated_at", nullable = false)
	private LocalDateTime updatedAt;

	// ---------- Constructor ----------
	public GrammarExampleEntity(
			GrammarLessonEntity lesson,
			Integer displayOrder,
			String sentence,
			String sentenceJa,
			String explanation) {

		this.lesson = lesson;
		this.displayOrder = displayOrder;
		this.sentence = sentence;
		this.sentenceJa = sentenceJa;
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
