package com.example.bakery;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

@RestController
public class SurveyController {

    private final SurveyRepository repository;

    // No-arg constructor kept so existing unit tests (which build the
    // controller directly, without Spring, and never touch the repository)
    // continue to work.
    public SurveyController() {
        this.repository = null;
    }

    @Autowired
    public SurveyController(SurveyRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/api/health")
    public String sayHello() {
        return "Bakery Survey Backend is working perfectly!";
    }

    @PostMapping("/api/survey")
    public SurveyResponse submitSurvey(@RequestBody SurveyResponse response) {
        return repository.save(response);
    }

    @GetMapping("/api/submissions")
    public List<SurveyResponse> getSubmissions() {
        return repository.findAllByOrderByCreatedAtAsc();
    }

    @GetMapping("/api/analytics")
    public Map<String, Object> getAnalytics() {
        List<SurveyResponse> all = repository.findAllByOrderByCreatedAtAsc();

        Map<String, Function<SurveyResponse, String>> columns = new LinkedHashMap<>();
        columns.put("step1", SurveyResponse::getStep1);
        columns.put("step2", SurveyResponse::getStep2);
        columns.put("step3", SurveyResponse::getStep3);
        columns.put("step4", SurveyResponse::getStep4);
        columns.put("step5", SurveyResponse::getStep5);
        columns.put("step6", SurveyResponse::getStep6);

        Map<String, Map<String, Long>> quantitativeData = new LinkedHashMap<>();
        for (Map.Entry<String, Function<SurveyResponse, String>> entry : columns.entrySet()) {
            Map<String, Long> counts = new LinkedHashMap<>();
            for (SurveyResponse r : all) {
                String answer = entry.getValue().apply(r);
                if (answer != null && !answer.isBlank()) {
                    counts.merge(answer, 1L, Long::sum);
                }
            }
            quantitativeData.put(entry.getKey(), counts);
        }

        List<String> qualitativeFeedback = repository.findAllSuggestions();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalSubmissions", all.size());
        result.put("quantitativeData", quantitativeData);
        result.put("qualitativeFeedback", qualitativeFeedback);
        return result;
    }
}
