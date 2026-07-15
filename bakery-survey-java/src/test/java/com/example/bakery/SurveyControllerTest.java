package com.example.bakery;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SurveyControllerTest {

    @Mock
    private SurveyRepository repository;

    private SurveyController controller;

    @BeforeEach
    void setUp() {
        controller = new SurveyController(repository);
    }

    @Test
    void sayHelloReturnsBackendHealthMessage() {
        String result = controller.sayHello();

        assertEquals("Bakery Survey Backend is working perfectly!", result);
    }

    @Test
    void submitSurveySavesAndReturnsTheResponse() {
        SurveyResponse incoming = new SurveyResponse(
                "Yes, need gluten-free", "No allergy", "Lactose intolerant",
                "No, eggs are fine", "Not sure", "Yes, essential for me",
                "Love the bakery!"
        );
        when(repository.save(incoming)).thenReturn(incoming);

        SurveyResponse result = controller.submitSurvey(incoming);

        assertEquals("Yes, need gluten-free", result.getStep1());
        assertEquals("Love the bakery!", result.getSuggestions());
        verify(repository, times(1)).save(incoming);
    }

    @Test
    void getSubmissionsReturnsAllSavedResponses() {
        SurveyResponse r1 = new SurveyResponse("Yes", "No", "No issues", "No", "No", "Yes", null);
        when(repository.findAllByOrderByCreatedAtAsc()).thenReturn(List.of(r1));

        List<SurveyResponse> result = controller.getSubmissions();

        assertEquals(1, result.size());
        assertEquals("Yes", result.get(0).getStep1());
    }

    @Test
    void getAnalyticsAggregatesCountsAndSuggestions() {
        SurveyResponse r1 = new SurveyResponse("Yes, need gluten-free", "No allergy", "No issues",
                "No, eggs are fine", "No", "Yes, essential for me", "More sourdough");
        SurveyResponse r2 = new SurveyResponse("No restrictions", "No allergy", "No issues",
                "No, eggs are fine", "No", "Not necessary", null);

        when(repository.findAllByOrderByCreatedAtAsc()).thenReturn(List.of(r1, r2));
        when(repository.findAllSuggestions()).thenReturn(List.of("More sourdough"));

        Map<String, Object> analytics = controller.getAnalytics();

        assertEquals(2, analytics.get("totalSubmissions"));
        assertEquals(List.of("More sourdough"), analytics.get("qualitativeFeedback"));

        @SuppressWarnings("unchecked")
        Map<String, Map<String, Long>> quantitativeData =
                (Map<String, Map<String, Long>>) analytics.get("quantitativeData");
        assertEquals(2L, quantitativeData.get("step2").get("No allergy"));
    }
}
