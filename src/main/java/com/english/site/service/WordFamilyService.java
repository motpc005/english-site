package com.english.site.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.english.site.entity.WordFamilyEntity;
import com.english.site.repository.WordFamilyRepository;

@Service
public class WordFamilyService {
	
	// ---------- Fields (Dependencies) ----------
	private final WordFamilyRepository wordFamilyRepository;
	
	 // ---------- Constructor ----------
	public WordFamilyService(WordFamilyRepository wordFamilyRepository) {
		this.wordFamilyRepository = wordFamilyRepository;
	}
	
	// ---------- Methods ----------
	public List<WordFamilyEntity> getAllFamilies() {
		return wordFamilyRepository.findAll();
	}
	
	public WordFamilyEntity createWordFamily(String label) {
		
		WordFamilyEntity family = new WordFamilyEntity(label);
		
		return wordFamilyRepository.save(family);
	}
	
	public void deleteWordFamily(Long id) {
		wordFamilyRepository.deleteById(id);
	}
	
	public WordFamilyEntity editWordFamily(Long id, String label) {
		
		WordFamilyEntity family = wordFamilyRepository.findById(id)
				.orElseThrow();
		
		family.setLabel(label);
		
		return wordFamilyRepository.save(family);
	}
	
	public WordFamilyEntity getWordFamilyById(Long id) {
		return wordFamilyRepository.findById(id)
				.orElseThrow();
	}

}
