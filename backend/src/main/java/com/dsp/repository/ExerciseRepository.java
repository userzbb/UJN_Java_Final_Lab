package com.dsp.repository;

import com.dsp.entity.Exercise;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ExerciseRepository extends JpaRepository<Exercise, Long> {
    List<Exercise> findByKnowledgeId(Long knowledgeId);
    List<Exercise> findByDifficulty(Integer difficulty);
}
