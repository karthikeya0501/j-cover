package com.jcover;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@RestController
@CrossOrigin(origins = "http://localhost:5173")
public class SavedRunsController {

    private static final int MAX_SAVED_RUNS = 50;

    private final SavedRunRepository repository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public SavedRunsController(SavedRunRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/api/saved-runs")
    public synchronized List<Map<String, Object>> getSavedRuns() throws IOException {
        return readRuns();
    }

    @PostMapping("/api/saved-runs")
    public synchronized Map<String, Object> saveRun(@RequestBody Map<String, Object> run) throws IOException {
        Map<String, Object> saved = new LinkedHashMap<>(run);
        if (saved.get("id") == null || String.valueOf(saved.get("id")).isBlank()) {
            saved.put("id", UUID.randomUUID().toString());
        }
        if (saved.get("savedAt") == null || String.valueOf(saved.get("savedAt")).isBlank()) {
            saved.put("savedAt", Instant.now().toString());
        }

        List<Map<String, Object>> runs = readRuns();
        runs.removeIf(existing -> sameRun(existing, saved));
        runs.add(0, saved);
        if (runs.size() > MAX_SAVED_RUNS) {
            runs = new ArrayList<>(runs.subList(0, MAX_SAVED_RUNS));
        }
        writeRuns(runs);
        return saved;
    }

    @DeleteMapping("/api/saved-runs/{id}")
    public synchronized Map<String, Object> deleteRun(@PathVariable("id") String id) throws IOException {
        List<Map<String, Object>> runs = readRuns();
        runs.removeIf(run -> Objects.equals(String.valueOf(run.get("id")), id));
        writeRuns(runs);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("deleted", id);
        result.put("remaining", runs.size());
        return result;
    }

    private boolean sameRun(Map<String, Object> existing, Map<String, Object> saved) {
        if (Objects.equals(String.valueOf(existing.get("id")), String.valueOf(saved.get("id")))) {
            return true;
        }
        return Objects.equals(String.valueOf(existing.get("className")), String.valueOf(saved.get("className")))
                && Objects.equals(String.valueOf(existing.get("code")), String.valueOf(saved.get("code")));
    }

    private List<Map<String, Object>> readRuns() throws IOException {
        List<Map<String, Object>> runs = new ArrayList<>();
        for (SavedRunEntity entity : repository.findAllByOrderBySavedAtDesc()) {
            runs.add(objectMapper.readValue(entity.getPayloadJson(), new TypeReference<Map<String, Object>>() {}));
        }
        return runs;
    }

    private void writeRuns(List<Map<String, Object>> runs) throws IOException {
        List<SavedRunEntity> entities = new ArrayList<>();
        for (Map<String, Object> run : runs) {
            entities.add(new SavedRunEntity(
                    String.valueOf(run.get("id")),
                    stringOrNull(run.get("className")),
                    stringOrNull(run.get("code")),
                    String.valueOf(run.get("savedAt")),
                    objectMapper.writeValueAsString(run)
            ));
        }
        repository.deleteAll();
        repository.saveAll(entities);
    }

    private String stringOrNull(Object value) {
        return value == null ? null : String.valueOf(value);
    }
}