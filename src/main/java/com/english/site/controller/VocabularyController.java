package com.english.site.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.english.site.dto.VocabularySenseForm;
import com.english.site.dto.VocabularyWordForm;
import com.english.site.entity.VocabularySenseEntity;
import com.english.site.entity.VocabularyWordEntity;
import com.english.site.exception.VocabularyFormValidationException;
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
	public String adminVocabularyWords(
	        @RequestParam(defaultValue = "") String keyword,
	        @RequestParam(defaultValue = "0") int page,
	        Model model) {

	    int pageSize = 10;

	    Page<VocabularyWordEntity> wordPage =
	            vocabularyWordService.getVocabularyForAdmin(
	                    keyword, page, pageSize);

	    model.addAttribute("words", wordPage.getContent());
	    model.addAttribute("keyword", keyword);
	    model.addAttribute("currentPage", page);
	    model.addAttribute("totalPages", wordPage.getTotalPages());
	    model.addAttribute("totalCount", wordPage.getTotalElements());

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

		VocabularyWordEntity word = vocabularyWordService.getWordById(id);

		VocabularyWordForm form = new VocabularyWordForm();

		form.setHeadword(word.getHeadword());
		form.setIpa(word.getIpa());
		form.setKatakana(word.getKatakana());
		form.setIsPublished(word.getIsPublished());

		List<VocabularySenseForm> senses = new ArrayList<>();

		// : in a for-each loop means "in".
		// for (VocabularySenseEntity sense : word.getSenses())
		//
		// Equivalent traditional for loop:
		// for (int i = 0; i < word.getSenses().size(); i++) {
		//	      VocabularySenseEntity sense = word.getSenses().get(i);
		// }

		for (VocabularySenseEntity sense : word.getSenses()) {

			VocabularySenseForm senseForm = new VocabularySenseForm();

			senseForm.setId(sense.getId());
			senseForm.setSenseOrder(sense.getSenseOrder());
			senseForm.setPartOfSpeech(sense.getPartOfSpeech());
			senseForm.setToeicFrequency(sense.getToeicFrequency());
			senseForm.setMeaningJa(sense.getMeaningJa());
			senseForm.setDefinition(sense.getDefinition());
			senseForm.setExample(sense.getExample());
			senseForm.setExampleJa(sense.getExampleJa());
			senseForm.setIpaOverride(sense.getIpaOverride());
			senseForm.setKatakanaOverride(sense.getKatakanaOverride());
			senseForm.setUsageNote(sense.getUsageNote());

			senses.add(senseForm);
		}

		if (senses.isEmpty()) {
			VocabularySenseForm newSense = new VocabularySenseForm();
			newSense.setSenseOrder(1);
			senses.add(newSense);
		}

		form.setSenses(senses);

		model.addAttribute("wordForm", form);
		model.addAttribute("wordId", id);

		return "admin/vocabulary/words/edit";
	}

	@PostMapping("/admin/vocabulary/words/{id}/edit")
	public String editVocabularyWord(
			@PathVariable Long id,
			@ModelAttribute VocabularyWordForm form,
			Model model) {

		try {
			vocabularyWordService.editVocabularyWord(id, form);
			return "redirect:/admin/vocabulary/words";

		} catch (VocabularyFormValidationException e) {

			model.addAttribute("wordForm", form);
			model.addAttribute("wordId", id);
			model.addAttribute("errorMessage", e.getMessage());

			return "admin/vocabulary/words/edit";
		}
	}
	
	// ---------- Delete Sense ----------
	@PostMapping("/admin/vocabulary/words/{wordId}/senses/{senseId}/delete")
	public String deleteVocabularySense(
	        @PathVariable Long wordId,
	        @PathVariable Long senseId) {

	    vocabularySenseService.deleteVocabularySense(wordId, senseId);

	    return "redirect:/admin/vocabulary/words/" + wordId + "/edit";
	}

	// ----- Delete Word -----

	@PostMapping("/admin/vocabulary/words/{id}/delete")
	public String deleteVocabularyWord(@PathVariable Long id) {
		vocabularyWordService.deleteVocabularyWord(id);

		return "redirect:/admin/vocabulary/words";
	}
}