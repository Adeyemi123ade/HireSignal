package com.hiresignal.candidate.service;

import com.hiresignal.candidate.domain.SkillCategory;
import com.hiresignal.candidate.dto.CandidateResponse;
import com.hiresignal.candidate.mapper.CandidateMapper;
import com.hiresignal.candidate.repository.SkillCategoryRepository;
import com.hiresignal.candidate.repository.SkillRepository;
import com.hiresignal.common.exception.HireSignalException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Service for reading and managing skill categories and skills taxonomy.
 *
 * <p>Provides the data powering the onboarding Step 2 (skills selection) UI.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SkillService {

    private final SkillCategoryRepository categoryRepository;
    private final SkillRepository         skillRepository;

    /**
     * Returns the full skill taxonomy (categories with children and their skills).
     */
    @Transactional(readOnly = true)
    public List<CandidateResponse.SkillCategoryResponse> getAllCategories() {
        List<SkillCategory> categories = categoryRepository.findAllTopLevelWithChildren();
        return categories.stream()
                .map(CandidateMapper::toCategoryResponse)
                .toList();
    }

    /**
     * Searches skills by name (supports partial match).
     *
     * @param query  search term
     * @param limit  max results (default 20, max 50)
     */
    @Transactional(readOnly = true)
    public List<CandidateResponse.SkillSummary> searchSkills(String query, int limit) {
        int safeLimit = Math.min(limit, 50);
        String likeQuery = "%" + query.trim() + "%";
        return skillRepository.searchByName(likeQuery, PageRequest.of(0, safeLimit))
                .stream()
                .map(CandidateMapper::toSkillSummary)
                .toList();
    }

    /**
     * Returns all skills in a given category, sorted by popularity.
     */
    @Transactional(readOnly = true)
    public List<CandidateResponse.SkillSummary> getSkillsByCategory(UUID categoryId) {
        return skillRepository.findByCategoryOrderByPopularity(categoryId)
                .stream()
                .map(CandidateMapper::toSkillSummary)
                .toList();
    }
}
