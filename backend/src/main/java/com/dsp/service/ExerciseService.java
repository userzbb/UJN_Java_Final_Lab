package com.dsp.service;

import com.dsp.entity.Exercise;
import com.dsp.repository.ExerciseRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class ExerciseService {

    private final ExerciseRepository exerciseRepository;

    public ExerciseService(ExerciseRepository exerciseRepository) {
        this.exerciseRepository = exerciseRepository;
    }

    public List<Exercise> getAll() {
        return exerciseRepository.findAll();
    }

    public Optional<Exercise> getById(Long id) {
        return exerciseRepository.findById(id);
    }

    public List<Exercise> getByDifficulty(Integer difficulty) {
        return exerciseRepository.findByDifficulty(difficulty);
    }

    public List<Exercise> getByKnowledgeId(Long knowledgeId) {
        return exerciseRepository.findByKnowledgeId(knowledgeId);
    }

    public Exercise save(Exercise exercise) {
        return exerciseRepository.save(exercise);
    }

    public void delete(Long id) {
        exerciseRepository.deleteById(id);
    }
}
