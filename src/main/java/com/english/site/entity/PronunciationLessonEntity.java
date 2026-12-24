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
@Table(name = "pronunciation_lesson")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PronunciationLessonEntity {

	// ---------- Primary Key ----------
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// ---------- Category Relationship ----------
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "category_id", nullable = false)
	private PronunciationCategoryEntity category;

	// ---------- Lesson Fields ----------
	@Column(nullable = false, unique = true, length = 150)
	private String slug;

	@Column(nullable = false, length = 150)
	private String title;

	@Column(name = "title_en", nullable = false, length = 150)
	private String titleEn;

	@Column(name = "search_keywords", columnDefinition = "TEXT")
	private String searchKeywords;

	@Column(columnDefinition = "TEXT")
	private String introduction;

	@Column(name = "rule_summary", length = 500)
	private String ruleSummary;

	@Column(columnDefinition = "TEXT")
	private String explanation;

	@Column(name = "toeic_application", columnDefinition = "TEXT")
	private String toeicApplication;

	@Column(name = "display_order", nullable = false)
	private Integer displayOrder = 1;

	@Column(name = "is_published", nullable = false)
	private Boolean isPublished = false;

	// ---------- Timestamp Fields ----------
	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@Column(name = "updated_at", nullable = false)
	private LocalDateTime updatedAt;

	// ---------- Constructor ----------
	public PronunciationLessonEntity(
			PronunciationCategoryEntity category,
			String slug,
			String title,
			String titleEn,
			String searchKeywords,
			String introduction,
			String ruleSummary,
			String explanation,
			String toeicApplication,
			Integer displayOrder,
			Boolean isPublished) {
		this.category = category;
		this.slug = slug;
		this.title = title;
		this.titleEn = titleEn;
		this.searchKeywords = searchKeywords;
		this.introduction = introduction;
		this.ruleSummary = ruleSummary;
		this.explanation = explanation;
		this.toeicApplication = toeicApplication;
		this.displayOrder = displayOrder;
		this.isPublished = isPublished;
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