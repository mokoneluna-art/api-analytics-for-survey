package com.example.bakery;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface SurveyRepository extends JpaRepository<SurveyResponse, Long> {

    List<SurveyResponse> findAllByOrderByCreatedAtAsc();

    @Query("SELECT s.suggestions FROM SurveyResponse s " +
           "WHERE s.suggestions IS NOT NULL AND TRIM(s.suggestions) <> '' " +
           "ORDER BY s.createdAt ASC")
    List<String> findAllSuggestions();
}
