package com.habittracker.server.service;

import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class AiSuggestionService {

    // Placeholder for LLM integration (e.g. using LangChain4J or direct REST to OpenAI/Gemini)
    public List<String> generateHabitSuggestions(String goal) {
        // TODO: Call LLM API here. For now, return mock suggestions
        return List.of(
            "Start with 5 minutes of daily " + goal,
            "Track your progress in a journal everyday",
            "Pair this habit with an existing morning routine"
        );
    }
}
