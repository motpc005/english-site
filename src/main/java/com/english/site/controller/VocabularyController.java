package com.english.site.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.english.site.service.VocabularyCollocationService;
import com.english.site.service.VocabularySenseService;
import com.english.site.service.VocabularySituationService;
import com.english.site.service.VocabularySynonymService;
import com.english.site.service.VocabularyWordService;

@Controller
public class VocabularyController {

	// ---------- Fields (Dependencies) ----------
	private final VocabularyCollocationService vocabularyCollocationService;
	private final VocabularySenseService vocabularySenseService;
	private final VocabularySynonymService vocabularySynonymService;
	private final VocabularyWordService vocabularyWordService;
	private final VocabularySituationService vocabularySituationService;

	// ---------- Constructor ----------
	public VocabularyController(
			VocabularyCollocationService vocabularyCollocationService,
			VocabularySenseService vocabularySenseService,
			VocabularySynonymService vocabularySynonymService,
			VocabularyWordService vocabularyWordService,
			VocabularySituationService vocabularySituationService) {

		this.vocabularyCollocationService = vocabularyCollocationService;
		this.vocabularySenseService = vocabularySenseService;
		this.vocabularySynonymService = vocabularySynonymService;
		this.vocabularyWordService = vocabularyWordService;
		this.vocabularySituationService = vocabularySituationService;
	}

	// ---------- Request Handlers (Method Declarations) ----------

	// ---------- Public Vocabulary Word Pages ----------
	@GetMapping("/vocabulary/words/{id}/details")
	public String showVocabularyDetails(Model model, @PathVariable Long id) {
		model.addAttribute("details", vocabularyWordService.getWordById(id));

		return "fragments/vocabularyDetail :: vocabularyDetail";
	}

	@GetMapping("/vocabulary")
	public String showVocabularyPage(Model model) {
		model.addAttribute("situations", vocabularySituationService.getAllSituations());
		model.addAttribute("words", vocabularyWordService.getAllVocabulary());
		model.addAttribute("firstSense", vocabularySenseService.getFirstSenses());

		return "vocabulary/index";
	}

	// ---------- Admin Word Management ----------
	@PostMapping("/admin/vocabulary/words")
	public String createVocabularyWord(
			@RequestParam String headword,
			@RequestParam String ipa,
			@RequestParam String katakana,
			@RequestParam Boolean isPublished) {

		vocabularyWordService.createVocabularyWord(
				headword, ipa, katakana, isPublished);

		return "redirect:/admin/vocabulary/words";
	}

	@PostMapping("/admin/vocabulary/words/{id}/delete")
	public String deleteVocabularyWord(@PathVariable Long id) {
		vocabularyWordService.deleteVocabularyWord(id);

		return "redirect:/admin/vocabulary/words";
	}

	@PostMapping("/admin/vocabulary/words/{id}/edit")
	public String editVocabularyWord(
			@PathVariable Long id,
			@RequestParam String headword,
			@RequestParam String ipa,
			@RequestParam String katakana,
			@RequestParam Boolean isPublished) {

		vocabularyWordService.editVocabularyWord(
				id, headword, ipa, katakana, isPublished);

		return "redirect:/admin/vocabulary/words";
	}

}
