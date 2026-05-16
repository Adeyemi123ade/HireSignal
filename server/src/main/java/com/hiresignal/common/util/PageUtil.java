package com.hiresignal.common.util;

import lombok.experimental.UtilityClass;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/**
 * Pagination utility for standardizing page request creation across all endpoints.
 *
 * <p>Enforces safe limits on page size to prevent unbounded queries.
 */
@UtilityClass
public class PageUtil {

    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_PAGE_SIZE     = 100;

    /**
     * Creates a safe Pageable with capped size and default sort.
     */
    public static Pageable of(int page, int size) {
        return PageRequest.of(Math.max(0, page), clampSize(size));
    }

    /**
     * Creates a safe Pageable with sorting.
     */
    public static Pageable of(int page, int size, Sort sort) {
        return PageRequest.of(Math.max(0, page), clampSize(size), sort);
    }

    /**
     * Creates a safe Pageable sorted by a single field.
     */
    public static Pageable of(int page, int size, String sortBy, Sort.Direction direction) {
        return PageRequest.of(Math.max(0, page), clampSize(size), direction, sortBy);
    }

    private static int clampSize(int size) {
        return Math.min(Math.max(1, size), MAX_PAGE_SIZE);
    }
}
