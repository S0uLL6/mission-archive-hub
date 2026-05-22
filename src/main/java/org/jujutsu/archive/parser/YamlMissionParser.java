package org.jujutsu.archive.parser;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import org.springframework.stereotype.Component;

/**
 * Парсер YAML-миссий. Использует тот же обход дерева, что и JSON
 * (JacksonMissionParser) — отличается только фабрикой YAMLFactory.
 */
@Component
public class YamlMissionParser extends JacksonMissionParser {

    private final ObjectMapper mapper = new ObjectMapper(new YAMLFactory());

    @Override
    protected ObjectMapper mapper() { return mapper; }

    @Override
    public boolean supports(String filename) {
        if (filename == null) return false;
        String n = filename.toLowerCase();
        return n.endsWith(".yaml") || n.endsWith(".yml");
    }

    @Override
    public String formatName() { return "yaml"; }
}
