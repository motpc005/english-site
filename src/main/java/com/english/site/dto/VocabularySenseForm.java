package com.english.site.dto;

import java.util.ArrayList;
import java.util.List;

import com.english.site.entity.PartOfSpeech;
import com.english.site.entity.ToeicFrequency;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VocabularySenseForm {

    private List<VocabularySynonymForm> synonyms = new ArrayList<>();
    private List<VocabularyCollocationForm> collocations = new ArrayList<>();
    private List<VocabularySenseSituationForm> situations = new ArrayList<>();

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