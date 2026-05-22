package org.jujutsu.archive.parser;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

/** Парсер JSON-миссий. Логика обхода дерева — в JacksonMissionParser. */
@Component
public class JsonMissionParser extends JacksonMissionParser {

    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    protected ObjectMapper mapper() { return mapper; }

    @Override
    public boolean supports(String filename) {
        return filename != null && filename.toLowerCase().endsWith(".json");
    }

    @Override
    public String formatName() { return "json"; }
}
