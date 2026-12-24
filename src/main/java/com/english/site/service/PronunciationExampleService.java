package com.english.site.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.english.site.entity.PronunciationExampleEntity;
import com.english.site.entity.PronunciationExampleEntity.ExampleSection;
import com.english.site.entity.PronunciationLessonEntity;
import com.english.site.repository.PronunciationExampleRepository;
import com.english.site.repository.PronunciationLessonRepository;

@Service
public class PronunciationExampleService {

	// ---------- Fields (Dependencies) ----------
	private final PronunciationExampleRepository pronunciationExampleRepository;
	private final PronunciationLessonRepository pronunciationLessonRepository;

	// ---------- Constructor ----------
	public PronunciationExampleService(
			PronunciationExampleRepository pronunciationExampleRepository,
			PronunciationLessonRepository pronunciationLessonRepository) {

		this.pronunciationExampleRepository = pronunciationExampleRepository;
		this.pronunciationLessonRepository = pronunciationLessonRepository;
	}

	// ---------- Create ----------
	public PronunciationExampleEntity createPronunciationExample(
			PronunciationLessonEntity lesson, ExampleSection section, String katakana, String ipa,
			String audioFile, Boolean audioApproved, String exampleText, String translationJa,
			String note, String groupLabel, Integer displayOrder) {

		PronunciationExampleEntity example = new PronunciationExampleEntity(
				lesson, section, katakana, ipa, audioFile, audioApproved, exampleText, translationJa,
				note, groupLabel, displayOrder);

		return pronunciationExampleRepository.save(example);

	}

	// ---------- Read ----------
	public List<PronunciationExampleEntity> getExamplesByLessonAndSection(
			PronunciationLessonEntity lesson, ExampleSection section) {
		return pronunciationExampleRepository.findByLessonAndSectionOrderByDisplayOrderAscIdAsc(lesson, section);
	}

	public List<PronunciationExampleEntity> getAllExamplesByLesson(PronunciationLessonEntity lesson) {
		return pronunciationExampleRepository.findByLessonOrderByDisplayOrderAscIdAsc(lesson);

	}

	// ---------- Update ----------
	public PronunciationExampleEntity editPronunciationExample(
			Long id, PronunciationLessonEntity lesson, ExampleSection section, String katakana, String ipa,
			String audioFile, Boolean audioApproved, String exampleText, String translationJa,
			String note, String groupLabel, Integer displayOrder) {

		PronunciationExampleEntity example = pronunciationExampleRepository.findById(id).orElseThrow();
		example.setLesson(lesson);
		example.setSection(section);
		example.setKatakana(katakana);
		example.setIpa(ipa);
		example.setAudioFile(audioFile);
		example.setAudioApproved(audioApproved);
		example.setExampleText(exampleText);
		example.setTranslationJa(translationJa);
		example.setNote(note);
		example.setGroupLabel(groupLabel);
		example.setDisplayOrder(displayOrder);

		return pronunciationExampleRepository.save(example);
	}

	// ---------- Delete ----------
	public void deletePronunciationExample(Long id) {
		pronunciationExampleRepository.deleteById(id);
	}

	// ---------- Private Helper Methods (Reusable Methods) ----------
	private void validateLesson(PronunciationLessonEntity lesson) {

		if (lesson == null) {
			throw new IllegalArgumentException(
					"Please select a lesson.");
		}

		if (lesson.getId() == null || !pronunciationLessonRepository.existsById(lesson.getId())) {
			throw new IllegalArgumentException("The selected lesson does not exist.");
		}
	}

}
