package com.english.site.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
@Table(name = "pronunciation_example")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PronunciationExampleEntity {

	// ---------- Primary Key ----------
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// ---------- Lesson Relationship ----------
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "lesson_id", nullable = false)
	private PronunciationLessonEntity lesson;

	// ---------- Example Fields ----------
	@Enumerated(EnumType.STRING)
	
	@Column(nullable = false, length = 30)
	private ExampleSection section;
	
	@Column(length = 500)
	private String katakana;

	@Column(length = 255)
	private String ipa;

	@Column(name = "audio_file", length = 255)
	private String audioFile;
	
	@Column(name = "audio_approved", nullable = false)
	private Boolean audioApproved = false;

	@Column(name = "example_text", nullable = false, length = 500)
	private String exampleText;

	@Column(name = "translation_ja", columnDefinition = "TEXT")
	private String translationJa;

	@Column(columnDefinition = "TEXT")
	private String note;

	@Column(name = "group_label", length = 100)
	private String groupLabel;

	@Column(name = "display_order", nullable = false)
	private Integer displayOrder = 1;

	// ---------- Timestamp Fields ----------
	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@Column(name = "updated_at", nullable = false)
	private LocalDateTime updatedAt;

	// ---------- Constructor ----------
	public PronunciationExampleEntity(
			PronunciationLessonEntity lesson,
			ExampleSection section,
			String katakana,
			String ipa,
			String audioFile,
			Boolean audioApproved,
			String exampleText,
			String translationJa,
			String note,
			String groupLabel,
			Integer displayOrder) {
		this.lesson = lesson;
		this.section = section;
		this.katakana = katakana;
		this.ipa = ipa;
		this.audioFile = audioFile;
		this.audioApproved = audioApproved;
		this.exampleText = exampleText;
		this.translationJa = translationJa;
		this.note = note;
		this.groupLabel = groupLabel;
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

	// ---------- Example Section ----------
	public enum ExampleSection {
		LISTEN_FIRST, EXAMPLE, PRACTICE, TOEIC
	}
}