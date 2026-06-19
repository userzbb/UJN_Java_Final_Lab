package com.dsp.repository;

import com.dsp.entity.Knowledge;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface KnowledgeRepository extends JpaRepository<Knowledge, Long> {
    List<Knowledge> findByCategory(String category);
    List<Knowledge> findByTitleContaining(String keyword);
}
