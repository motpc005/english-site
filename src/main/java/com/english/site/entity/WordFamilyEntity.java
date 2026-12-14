package com.english.site.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "word_families")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WordFamilyEntity {

	// ---------- Primary Key ----------
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// ---------- Word Family Fields ----------
	@Column(nullable = false, length = 100)
	private String label;

	// ---------- Constructor ----------
	public WordFamilyEntity(String label) {
		this.label = label;
	}

}