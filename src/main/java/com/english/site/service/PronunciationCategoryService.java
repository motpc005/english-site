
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

	// ---------- Methods ----------
	public List<PronunciationCategoryEntity> getAllCategories() {
		return pronunciationCategoryRepository.findAll();
	}

	public PronunciationCategoryEntity createPronunciationCategory(
			String name, String description, Integer displayOrder) {

		PronunciationCategoryEntity category = new PronunciationCategoryEntity(name, description, displayOrder);

		return pronunciationCategoryRepository.save(category);
	}

	public void deletePronunciationCategory(Long id) {
		pronunciationCategoryRepository.deleteById(id);
	}

	public PronunciationCategoryEntity editPronunciationCategory(
			Long id, String name, String description, Integer displayOrder) {

		PronunciationCategoryEntity category = pronunciationCategoryRepository.findById(id)
				.orElseThrow();

		category.setName(name);
		category.setDescription(description);
		category.setDisplayOrder(displayOrder);

		return pronunciationCategoryRepository.save(category);
	}

	public PronunciationCategoryEntity getCategoryById(Long id) {
		return pronunciationCategoryRepository.findById(id)
				.orElseThrow();
	}
}
