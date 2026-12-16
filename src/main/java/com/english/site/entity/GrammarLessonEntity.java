package com.english.site.entity;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "grammar_lesson")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class GrammarLessonEntity {

	// ---------- Primary Key ----------
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// ---------- Subcategory Relationship ----------
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "subcategory_id", nullable = false)
	private GrammarSubcategoryEntity subcategory;

	// ---------- Lesson Fields ----------
	@Column(nullable = false, length = 150)
	private String title;

	@Column(name = "quick_explanation", columnDefinition = "TEXT")
	private String quickExplanation;

	@Column(name = "detailed_explanation", columnDefinition = "TEXT")
	private String detailedExplanation;

	@Column(name = "usage_notes", columnDefinition = "TEXT")
	private String usageNotes;

	@Column(name = "toeic_application", columnDefinition = "TEXT")
	private String toeicApplication;

	@Column(name = "is_published", nullable = false)
	private Boolean isPublished = false;

	@Column(name = "display_order", nullable = false)
	private Integer displayOrder = 1;

	// ---------- Child Relationships ----------
	@OneToMany(mappedBy = "lesson", cascade = CascadeType.REMOVE)
	@OrderBy("displayOrder ASC")
	private List<GrammarComparisonRowEntity> comparisonRows;

	@OneToMany(mappedBy = "lesson", cascade = CascadeType.REMOVE)
	@OrderBy("displayOrder ASC")
	private List<GrammarExampleEntity> examples;

	@OneToMany(mappedBy = "lesson", cascade = CascadeType.REMOVE)
	@OrderBy("displayOrder ASC")
	private List<GrammarMistakeEntity> mistakes;

	// ---------- Timestamp Fields ----------
	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@Column(name = "updated_at", nullable = false)
	private LocalDateTime updatedAt;

	// ---------- Constructor ----------
	public GrammarLessonEntity(
			GrammarSubcategoryEntity subcategory,
			String title,
			String quickExplanation,
			String detailedExplanation,
			String usageNotes,
			String toeicApplication,
			Boolean isPublished,
			Integer displayOrder) {

		this.subcategory = subcategory;
		this.title = title;
		this.quickExplanation = quickExplanation;
		this.detailedExplanation = detailedExplanation;
		this.usageNotes = usageNotes;
		this.toeicApplication = toeicApplication;
		this.isPublished = isPublished;
		this.displayOrder = displayOrder;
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
