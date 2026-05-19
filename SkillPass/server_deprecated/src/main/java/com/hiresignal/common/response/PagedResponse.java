package com.hiresignal.common.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Standardized paginated response envelope for list endpoints.
 *
 * <p>Wraps a {@link Page} result into a consistent JSON structure consumed by the frontend.
 *
 * @param <T> element type
 */
@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Paginated list response")
public class PagedResponse<T> {

    @Schema(description = "Page items")
    private final List<T> content;

    @Schema(description = "Current page number (0-indexed)", example = "0")
    private final int page;

    @Schema(description = "Items per page", example = "20")
    private final int size;

    @Schema(description = "Total number of elements across all pages", example = "150")
    private final long totalElements;

    @Schema(description = "Total number of pages", example = "8")
    private final int totalPages;

    @Schema(description = "Whether this is the first page", example = "true")
    private final boolean first;

    @Schema(description = "Whether this is the last page", example = "false")
    private final boolean last;

    @Schema(description = "Whether the result set is empty", example = "false")
    private final boolean empty;

    /**
     * Builds a {@link PagedResponse} from a Spring Data {@link Page}.
     */
    public static <T> PagedResponse<T> from(Page<T> page) {
        return PagedResponse.<T>builder()
                .content(page.getContent())
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .empty(page.isEmpty())
                .build();
    }

    /**
     * Wraps a {@link PagedResponse} in an {@link ApiResponse} envelope.
     */
    public static <T> ApiResponse<PagedResponse<T>> wrapIn(Page<T> page, String message) {
        return ApiResponse.ok(message, from(page));
    }
}
