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

	// ---------- Request Handlers ----------

	// ---------- Public Vocabulary Pages ----------

	@GetMapping("/vocabulary")
	public String showVocabularyPage(Model model) {
		model.addAttribute("situations", vocabularySituationService.getAllSituations());
		model.addAttribute("words", vocabularyWordService.getAllVocabulary());
		model.addAttribute("firstSense", vocabularySenseService.getFirstSenses());

		return "vocabulary/index";
	}

	@GetMapping("/vocabulary/words/{id}/details")
	public String showVocabularyDetails(Model model, @PathVariable Long id) {
		model.addAttribute("details", vocabularyWordService.getWordById(id));

		return "fragments/vocabularyDetail :: vocabularyDetail";
	}

	// ---------- Admin Vocabulary Word Management ----------

	// ----- List Words -----

	@GetMapping("/admin/vocabulary/words")
	public String showVocabularyWordPage(Model model) {
		model.addAttribute("words", vocabularyWordService.getAllVocabularyForAdmin());

		return "admin/vocabulary/words/list";
	}

	// ----- Create Word -----

	@PostMapping("/admin/vocabulary/words")
	public String createVocabularyWord(
			@RequestParam String headword,
			@RequestParam String ipa,
			@RequestParam String katakana,
			@RequestParam(defaultValue = "false") Boolean isPublished) {

		vocabularyWordService.createVocabularyWord(
				headword, ipa, katakana, isPublished);

		return "redirect:/admin/vocabulary/words";
	}

	// ----- Edit Word -----

	@GetMapping("/admin/vocabulary/words/{id}/edit")
	public String showVocabularyWordEdit(@PathVariable Long id, Model model) {
		model.addAttribute("word", vocabularyWordService.getWordById(id));
		model.addAttribute("senses", vocabularySenseService.getSensesByWordId(id));

		return "admin/vocabulary/words/edit";
	}

	@PostMapping("/admin/vocabulary/words/{id}/edit")
	public String editVocabularyWord(
			@PathVariable Long id,
			@RequestParam String headword,
			@RequestParam String ipa,
			@RequestParam String katakana,
			@RequestParam(defaultValue = "false") Boolean isPublished) {

		vocabularyWordService.editVocabularyWord(
				id, headword, ipa, katakana, isPublished);

		return "redirect:/admin/vocabulary/words";
	}

	// ----- Delete Word -----

	@PostMapping("/admin/vocabulary/words/{id}/delete")
	public String deleteVocabularyWord(@PathVariable Long id) {
		vocabularyWordService.deleteVocabularyWord(id);

		return "redirect:/admin/vocabulary/words";
	}
}