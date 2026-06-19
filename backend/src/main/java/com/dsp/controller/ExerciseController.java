package com.dsp.controller;

import com.dsp.entity.Exercise;
import com.dsp.service.ExerciseService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/exercise")
public class ExerciseController {

    private final ExerciseService exerciseService;

    public ExerciseController(ExerciseService exerciseService) {
        this.exerciseService = exerciseService;
    }

    @GetMapping
    public List<Exercise> getAll() {
        return exerciseService.getAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Exercise> getById(@PathVariable Long id) {
        return exerciseService.getById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/difficulty/{level}")
    public List<Exercise> getByDifficulty(@PathVariable Integer level) {
        return exerciseService.getByDifficulty(level);
    }

    @GetMapping("/knowledge/{knowledgeId}")
    public List<Exercise> getByKnowledgeId(@PathVariable Long knowledgeId) {
        return exerciseService.getByKnowledgeId(knowledgeId);
    }

    @PostMapping
    public Exercise create(@RequestBody Exercise exercise) {
        return exerciseService.save(exercise);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> delete(@PathVariable Long id) {
        exerciseService.delete(id);
        return ResponseEntity.ok(Map.of("message", "deleted"));
    }
}
