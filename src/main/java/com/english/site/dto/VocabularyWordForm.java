package com.english.site.dto;

import java.util.ArrayList;
import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VocabularyWordForm {
	private String headword;
	private String ipa;
	private String katakana;
	private Boolean isPublished;
	private List<VocabularySenseForm> senses = new ArrayList<>();

}
