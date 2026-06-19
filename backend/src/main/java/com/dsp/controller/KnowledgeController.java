package com.dsp.controller;

import com.dsp.entity.Knowledge;
import com.dsp.service.KnowledgeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/knowledge")
public class KnowledgeController {

    private final KnowledgeService knowledgeService;

    public KnowledgeController(KnowledgeService knowledgeService) {
        this.knowledgeService = knowledgeService;
    }

    @GetMapping
    public List<Knowledge> getAll() {
        return knowledgeService.getAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Knowledge> getById(@PathVariable Long id) {
        return knowledgeService.getById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/category/{category}")
    public List<Knowledge> getByCategory(@PathVariable String category) {
        return knowledgeService.getByCategory(category);
    }

    @GetMapping("/search")
    public List<Knowledge> search(@RequestParam String keyword) {
        return knowledgeService.search(keyword);
    }

    @PostMapping
    public Knowledge create(@RequestBody Knowledge knowledge) {
        return knowledgeService.save(knowledge);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Knowledge> update(@PathVariable Long id, @RequestBody Knowledge knowledge) {
        return knowledgeService.getById(id)
                .map(existing -> {
                    knowledge.setId(id);
                    return ResponseEntity.ok(knowledgeService.save(knowledge));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> delete(@PathVariable Long id) {
        knowledgeService.delete(id);
        return ResponseEntity.ok(Map.of("message", "deleted"));
    }
}
