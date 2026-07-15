package com.example.bakery;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SurveyResponseTest {

    @Test
    void defaultConstructorInitializesFieldsToNull() {
        SurveyResponse response = new SurveyResponse();

        assertNull(response.getStep1());
        assertNull(response.getStep2());
        assertNull(response.getStep3());
        assertNull(response.getStep4());
        assertNull(response.getStep5());
        assertNull(response.getStep6());
        assertNull(response.getSuggestions());
    }

    @Test
    void constructorSetsAllFields() {
        SurveyResponse response = new SurveyResponse(
                "Yes, need gluten-free",
                "No allergy",
                "Lactose intolerant",
                "No, eggs are fine",
                "Not sure",
                "Yes, essential for me",
                "Love the croissants!"
        );

        assertEquals("Yes, need gluten-free", response.getStep1());
        assertEquals("No allergy", response.getStep2());
        assertEquals("Lactose intolerant", response.getStep3());
        assertEquals("No, eggs are fine", response.getStep4());
        assertEquals("Not sure", response.getStep5());
        assertEquals("Yes, essential for me", response.getStep6());
        assertEquals("Love the croissants!", response.getSuggestions());
    }

    @Test
    void settersUpdateFieldValues() {
        SurveyResponse response = new SurveyResponse();
        response.setStep1("No restrictions");
        response.setSuggestions("More sourdough please");

        assertEquals("No restrictions", response.getStep1());
        assertEquals("More sourdough please", response.getSuggestions());
    }
}
