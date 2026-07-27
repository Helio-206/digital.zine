package com.itel.fititel.api.mapper;

import com.itel.fititel.api.dto.flipbook.FlipbookPageSummary;
import com.itel.fititel.api.dto.flipbook.FlipbookResponse;
import com.itel.fititel.domain.entity.EditionFlipbook;
import com.itel.fititel.domain.entity.FlipbookPage;

import java.util.List;

public final class FlipbookMapper {

    private FlipbookMapper() {
    }

    public static FlipbookResponse toResponse(EditionFlipbook flipbook, List<FlipbookPage> pages) {
        List<FlipbookPageSummary> pageSummaries = pages.stream()
                .map(FlipbookMapper::toPageSummary)
                .toList();
        return new FlipbookResponse(
                flipbook.getProcessingState().name(),
                flipbook.getGeneratedAt(),
                pageSummaries
        );
    }

    private static FlipbookPageSummary toPageSummary(FlipbookPage page) {
        return new FlipbookPageSummary(page.getOrder(), page.getType().name());
    }
}
