package com.english.site.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.english.site.entity.PronunciationCategoryEntity;
import com.english.site.repository.PronunciationCategoryRepository;

@Service
public class PronunciationCategoryService {

	// ---------- Fields (Dependencies) ----------
	private final PronunciationCategoryRepository pronunciationCategoryRepository;

	// ---------- Constructor ----------
	public PronunciationCategoryService(PronunciationCategoryRepository pronunciationCategoryRepository) {
		this.pronunciationCategoryRepository = pronunciationCategoryRepository;
	}

	// ---------- Create ----------
	public PronunciationCategoryEntity createPronunciationCategory(
			String nameJa, String nameEn, String description, Integer displayOrder) {
		PronunciationCategoryEntity category = new PronunciationCategoryEntity(
				nameJa, nameEn, description, displayOrder);
		return pronunciationCategoryRepository.save(category);
	}

	// ---------- Read ----------
	public List<PronunciationCategoryEntity> getAllCategories() {
		return pronunciationCategoryRepository.findAllByOrderByDisplayOrderAscIdAsc();
	}

	public PronunciationCategoryEntity getCategoryById(Long id) {
		return pronunciationCategoryRepository.findById(id).orElseThrow();
	}

	public Integer getNextDisplayOrder() {
		PronunciationCategoryEntity lastCategory = pronunciationCategoryRepository
				.findTopByOrderByDisplayOrderDesc();
		return lastCategory == null ? 1 : lastCategory.getDisplayOrder() + 1;
	}

	// ---------- Update ----------
	public PronunciationCategoryEntity editPronunciationCategory(
			Long id, String nameJa, String nameEn, String description, Integer displayOrder) {

		PronunciationCategoryEntity category = pronunciationCategoryRepository.findById(id).orElseThrow();
		category.setNameJa(nameJa);
		category.setNameEn(nameEn);
		category.setDescription(description);
		category.setDisplayOrder(displayOrder);

		return pronunciationCategoryRepository.save(category);
	}

	// ---------- Delete ----------
	public void deletePronunciationCategory(Long id) {
		pronunciationCategoryRepository.deleteById(id);
	}

	// ---------- Private Helper Methods (Reusable Methods) ----------
	private void validareNameJa(String nameJa) {
		if (nameJa == null || nameJa.isBlank()) {
			throw new IllegalArgumentException("Please enter a Japanese name.");
		}
	}

	private void validateNameEn(String nameEn, Long id) {

		if (nameEn == null || nameEn.isBlank()) {
			throw new IllegalArgumentException("Please enter an English name.");
		}

		if (id == null) {
			if (pronunciationCategoryRepository.existsByNameEn(nameEn)) {
				throw new IllegalArgumentException("This name already exists.");
			}
		} else if (pronunciationCategoryRepository.existsByNameEnAndIdNot(nameEn, id)) {
			throw new IllegalArgumentException("This name already exists.");
		}
	}
}