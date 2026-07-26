package com.itel.fititel.application.service;

import com.itel.fititel.api.dto.edition.TagsResponse;
import com.itel.fititel.application.exception.ConflictException;
import com.itel.fititel.application.exception.ResourceNotFoundException;
import com.itel.fititel.domain.entity.Edition;
import com.itel.fititel.domain.entity.EditionTag;
import com.itel.fititel.domain.repository.EditionRepository;
import com.itel.fititel.domain.repository.EditionTagRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EditionTagServiceTest {

    @Mock
    private EditionTagRepository tagRepository;

    @Mock
    private EditionRepository editionRepository;

    @InjectMocks
    private EditionTagService tagService;

    private Edition edition;

    @BeforeEach
    void setUp() {
        edition = new Edition();
        edition.setId(1L);
    }

    @Test
    void listTags_returnsTagsResponse() {
        EditionTag tag1 = new EditionTag();
        tag1.setEdition(edition);
        tag1.setTag("Tecnologia");
        EditionTag tag2 = new EditionTag();
        tag2.setEdition(edition);
        tag2.setTag("Inovação");

        when(editionRepository.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(edition));
        when(tagRepository.findByEditionIdOrderByTagAsc(1L)).thenReturn(List.of(tag1, tag2));

        TagsResponse response = tagService.listTags(1L);

        assertThat(response.tags()).containsExactly("Tecnologia", "Inovação");
    }

    @Test
    void listTags_shouldThrow_whenEditionNotFound() {
        when(editionRepository.findByIdAndDeletedAtIsNull(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> tagService.listTags(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void addTag_persistsAndReturnsUpdatedList() {
        when(editionRepository.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(edition));
        when(tagRepository.existsByEditionIdAndTag(1L, "NovaTag")).thenReturn(false);
        when(tagRepository.findByEditionIdOrderByTagAsc(1L)).thenReturn(List.of());

        TagsResponse response = tagService.addTag(1L, "NovaTag");

        assertThat(response.tags()).isEmpty();
        verify(tagRepository).save(org.mockito.ArgumentMatchers.any(EditionTag.class));
    }

    @Test
    void addTag_shouldThrow_whenTagDuplicate() {
        when(editionRepository.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(edition));
        when(tagRepository.existsByEditionIdAndTag(1L, "Duplicada")).thenReturn(true);

        assertThatThrownBy(() -> tagService.addTag(1L, "Duplicada"))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void addTag_shouldThrow_whenEditionNotFound() {
        when(editionRepository.findByIdAndDeletedAtIsNull(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> tagService.addTag(99L, "Tag"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void removeTag_deletesTag() {
        EditionTag tag = new EditionTag();
        tag.setEdition(edition);
        tag.setTag("Remover");

        when(editionRepository.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(edition));
        when(tagRepository.findByEditionIdAndTag(1L, "Remover")).thenReturn(Optional.of(tag));

        tagService.removeTag(1L, "Remover");

        verify(tagRepository).delete(tag);
    }

    @Test
    void removeTag_shouldThrow_whenEditionNotFound() {
        when(editionRepository.findByIdAndDeletedAtIsNull(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> tagService.removeTag(99L, "Tag"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void removeTag_shouldThrow_whenTagNotFound() {
        when(editionRepository.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(edition));
        when(tagRepository.findByEditionIdAndTag(1L, "Inexistente")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> tagService.removeTag(1L, "Inexistente"))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
