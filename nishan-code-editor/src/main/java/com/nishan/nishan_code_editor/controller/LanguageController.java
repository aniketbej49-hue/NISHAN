package com.nishan.nishan_code_editor.controller;

import com.nishan.nishan_code_editor.model.Language;
import com.nishan.nishan_code_editor.repository.LanguageRepository;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/languages")
@CrossOrigin(origins = "*") // Allows your Angular app to call this API later
public class LanguageController {

    private final LanguageRepository languageRepository;

    public LanguageController(LanguageRepository languageRepository) {
        this.languageRepository = languageRepository;
    }

    @GetMapping
    public List<Language> getSupportedLanguages() {
        return languageRepository.findAllActive();
    }
}