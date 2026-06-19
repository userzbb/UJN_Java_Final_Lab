package com.dsp.service;

import com.dsp.entity.Knowledge;
import com.dsp.repository.KnowledgeRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class KnowledgeService {

    private final KnowledgeRepository knowledgeRepository;

    public KnowledgeService(KnowledgeRepository knowledgeRepository) {
        this.knowledgeRepository = knowledgeRepository;
    }

    public List<Knowledge> getAll() {
        return knowledgeRepository.findAll();
    }

    public Optional<Knowledge> getById(Long id) {
        return knowledgeRepository.findById(id);
    }

    public List<Knowledge> getByCategory(String category) {
        return knowledgeRepository.findByCategory(category);
    }

    public List<Knowledge> search(String keyword) {
        return knowledgeRepository.findByTitleContaining(keyword);
    }

    public Knowledge save(Knowledge knowledge) {
        return knowledgeRepository.save(knowledge);
    }

    public void delete(Long id) {
        knowledgeRepository.deleteById(id);
    }
}
