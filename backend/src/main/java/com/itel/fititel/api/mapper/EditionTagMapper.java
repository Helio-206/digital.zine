package com.itel.fititel.api.mapper;

import com.itel.fititel.api.dto.edition.TagsResponse;
import com.itel.fititel.domain.entity.EditionTag;

import java.util.List;

public final class EditionTagMapper {

    private EditionTagMapper() {
    }

    public static TagsResponse toTagsResponse(List<EditionTag> tags) {
        return new TagsResponse(tags.stream().map(EditionTag::getTag).toList());
    }
}
