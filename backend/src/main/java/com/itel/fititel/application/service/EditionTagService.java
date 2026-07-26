package com.itel.fititel.application.service;

import com.itel.fititel.api.dto.edition.TagsResponse;
import com.itel.fititel.api.mapper.EditionTagMapper;
import com.itel.fititel.application.exception.ConflictException;
import com.itel.fititel.application.exception.ResourceNotFoundException;
import com.itel.fititel.domain.entity.Edition;
import com.itel.fititel.domain.entity.EditionTag;
import com.itel.fititel.domain.repository.EditionRepository;
import com.itel.fititel.domain.repository.EditionTagRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EditionTagService {

    private final EditionTagRepository tagRepository;
    private final EditionRepository editionRepository;

    public EditionTagService(EditionTagRepository tagRepository, EditionRepository editionRepository) {
        this.tagRepository = tagRepository;
        this.editionRepository = editionRepository;
    }

    @Transactional(readOnly = true)
    public TagsResponse listTags(Long editionId) {
        getActiveEditionOrThrow(editionId);
        return EditionTagMapper.toTagsResponse(tagRepository.findByEditionIdOrderByTagAsc(editionId));
    }

    @Transactional
    public TagsResponse addTag(Long editionId, String tag) {
        Edition edition = getActiveEditionOrThrow(editionId);
        if (tagRepository.existsByEditionIdAndTag(editionId, tag)) {
            throw new ConflictException("A etiqueta \"" + tag + "\" já existe nesta edição.");
        }
        EditionTag editionTag = new EditionTag();
        editionTag.setEdition(edition);
        editionTag.setTag(tag);
        tagRepository.save(editionTag);
        return EditionTagMapper.toTagsResponse(tagRepository.findByEditionIdOrderByTagAsc(editionId));
    }

    @Transactional
    public void removeTag(Long editionId, String tag) {
        getActiveEditionOrThrow(editionId);
        EditionTag editionTag = tagRepository.findByEditionIdAndTag(editionId, tag)
                .orElseThrow(() -> new ResourceNotFoundException("Etiqueta \"" + tag + "\" não encontrada nesta edição."));
        tagRepository.delete(editionTag);
    }

    private Edition getActiveEditionOrThrow(Long editionId) {
        return editionRepository.findByIdAndDeletedAtIsNull(editionId)
                .orElseThrow(() -> new ResourceNotFoundException("Edição", editionId));
    }
}
