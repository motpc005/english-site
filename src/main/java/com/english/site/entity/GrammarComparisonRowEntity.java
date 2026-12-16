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
@Table(name = "grammar_comparison_row")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class GrammarComparisonRowEntity {

	// ---------- Primary Key ----------
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// ---------- Lesson Relationship ----------
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "lesson_id", nullable = false)
	private GrammarLessonEntity lesson;

	// ---------- Comparison Fields ----------
	@Column(name = "display_order", nullable = false)
	private Integer displayOrder = 1;

	@Column(name = "left_label", nullable = false, length = 100)
	private String leftLabel;

	@Column(name = "left_content", columnDefinition = "TEXT", nullable = false)
	private String leftContent;

	@Column(name = "right_label", nullable = false, length = 100)
	private String rightLabel;

	@Column(name = "right_content", columnDefinition = "TEXT", nullable = false)
	private String rightContent;

	// ---------- Timestamp Fields ----------
	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@Column(name = "updated_at", nullable = false)
	private LocalDateTime updatedAt;

	// ---------- Constructor ----------
	public GrammarComparisonRowEntity(
			GrammarLessonEntity lesson,
			Integer displayOrder,
			String leftLabel,
			String leftContent,
			String rightLabel,
			String rightContent) {

		this.lesson = lesson;
		this.displayOrder = displayOrder;
		this.leftLabel = leftLabel;
		this.leftContent = leftContent;
		this.rightLabel = rightLabel;
		this.rightContent = rightContent;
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
