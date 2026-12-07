package com.english.site.dto;

import com.english.site.entity.PartOfSpeech;
import com.english.site.entity.ToeicFrequency;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VocabularySenseForm {
	
	private Long id;
	private Integer senseOrder;
	private PartOfSpeech partOfSpeech;
	private ToeicFrequency toeicFrequency;
	private String meaningJa;
	private String definition;
	private String example;
	private String exampleJa;
	private String ipaOverride;
	private String katakanaOverride;
	private String usageNote;
}