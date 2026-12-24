
package com.english.site.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "pronunciation_category")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PronunciationCategoryEntity {

	// ---------- Primary Key ----------
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// ---------- Category Fields ----------
	@Column(name = "name_ja", nullable = false, length = 100)
	private String nameJa;

	@Column(name = "name_en", nullable = false, unique = true, length = 100)
	private String nameEn;

	@Column(columnDefinition = "TEXT")
	private String description;

	@Column(name = "display_order", nullable = false)
	private Integer displayOrder = 1;

	// ---------- Timestamp Fields ----------
	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@Column(name = "updated_at", nullable = false)
	private LocalDateTime updatedAt;

	// ---------- Constructor ----------
	public PronunciationCategoryEntity(
			String nameJa,
			String nameEn,
			String description,
			Integer displayOrder) {
		this.nameJa = nameJa;
		this.nameEn = nameEn;
		this.description = description;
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
