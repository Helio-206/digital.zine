package com.itel.fititel.application.service;

import com.itel.fititel.api.dto.edition.EditionResponse;
import com.itel.fititel.api.dto.favorite.FavoriteResponse;
import com.itel.fititel.application.exception.ConflictException;
import com.itel.fititel.application.exception.ResourceNotFoundException;
import com.itel.fititel.domain.entity.Edition;
import com.itel.fititel.domain.entity.Favorite;
import com.itel.fititel.domain.entity.Role;
import com.itel.fititel.domain.entity.User;
import com.itel.fititel.domain.repository.EditionRepository;
import com.itel.fititel.domain.repository.FavoriteRepository;
import com.itel.fititel.domain.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FavoriteServiceTest {

    private static final String EMAIL = "leitor@fititel.ao";
    private static final Long USER_ID = 5L;
    private static final Long EDITION_ID = 10L;

    @Mock
    private FavoriteRepository favoriteRepository;

    @Mock
    private EditionRepository editionRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private FavoriteService favoriteService;

    private User reader;

    @BeforeEach
    void setUp() {
        reader = User.builder()
                .id(USER_ID)
                .firstName("Rita")
                .lastName("Leitora")
                .email(EMAIL)
                .role(Role.LEITOR)
                .build();
    }

    private void authenticated() {
        when(userRepository.findByEmailAndDeletedAtIsNull(EMAIL)).thenReturn(Optional.of(reader));
    }

    @Test
    void listFavorites_returnsEditionSummariesInFavouriteOrder() {
        authenticated();
        Favorite favorite = Favorite.builder().userId(USER_ID).editionId(EDITION_ID).build();
        Pageable pageable = PageRequest.of(0, 20);
        when(favoriteRepository.findByUserIdOrderByCreatedAtDesc(USER_ID, pageable))
                .thenReturn(new PageImpl<>(List.of(favorite), pageable, 1));
        Edition edition = new Edition();
        edition.setId(EDITION_ID);
        edition.setTheme("Tecnologia");
        when(editionRepository.findAllByIdInAndDeletedAtIsNull(List.of(EDITION_ID)))
                .thenReturn(List.of(edition));

        Page<EditionResponse> result = favoriteService.listFavorites(EMAIL, pageable);

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent()).singleElement()
                .satisfies(r -> {
                    assertThat(r.id()).isEqualTo(EDITION_ID);
                    assertThat(r.theme()).isEqualTo("Tecnologia");
                });
    }

    @Test
    void listFavorites_dropsSoftDeletedEditions() {
        authenticated();
        Favorite favorite = Favorite.builder().userId(USER_ID).editionId(EDITION_ID).build();
        Pageable pageable = PageRequest.of(0, 20);
        when(favoriteRepository.findByUserIdOrderByCreatedAtDesc(USER_ID, pageable))
                .thenReturn(new PageImpl<>(List.of(favorite), pageable, 1));
        when(editionRepository.findAllByIdInAndDeletedAtIsNull(List.of(EDITION_ID)))
                .thenReturn(List.of());

        Page<EditionResponse> result = favoriteService.listFavorites(EMAIL, pageable);

        assertThat(result.getContent()).isEmpty();
        assertThat(result.getTotalElements()).isEqualTo(1);
    }

    @Test
    void addFavorite_persistsAndReturnsResponse() {
        authenticated();
        Edition edition = new Edition();
        edition.setId(EDITION_ID);
        when(editionRepository.findByIdAndDeletedAtIsNull(EDITION_ID)).thenReturn(Optional.of(edition));
        when(favoriteRepository.existsByUserIdAndEditionId(USER_ID, EDITION_ID)).thenReturn(false);
        ArgumentCaptor<Favorite> captor = ArgumentCaptor.forClass(Favorite.class);
        when(favoriteRepository.save(captor.capture())).thenAnswer(inv -> inv.getArgument(0));

        FavoriteResponse response = favoriteService.addFavorite(EMAIL, EDITION_ID);

        assertThat(response.editionId()).isEqualTo(EDITION_ID);
        assertThat(captor.getValue().getUserId()).isEqualTo(USER_ID);
        assertThat(captor.getValue().getEditionId()).isEqualTo(EDITION_ID);
        assertThat(captor.getValue().getCreatedAt()).isNotNull();
    }

    @Test
    void addFavorite_throwsWhenEditionNotFound() {
        authenticated();
        when(editionRepository.findByIdAndDeletedAtIsNull(EDITION_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> favoriteService.addFavorite(EMAIL, EDITION_ID))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(favoriteRepository, never()).save(any());
    }

    @Test
    void addFavorite_throwsConflictWhenAlreadyFavourited() {
        authenticated();
        Edition edition = new Edition();
        edition.setId(EDITION_ID);
        when(editionRepository.findByIdAndDeletedAtIsNull(EDITION_ID)).thenReturn(Optional.of(edition));
        when(favoriteRepository.existsByUserIdAndEditionId(USER_ID, EDITION_ID)).thenReturn(true);

        assertThatThrownBy(() -> favoriteService.addFavorite(EMAIL, EDITION_ID))
                .isInstanceOf(ConflictException.class);
        verify(favoriteRepository, never()).save(any());
    }

    @Test
    void removeFavorite_deletesExisting() {
        authenticated();
        Favorite favorite = Favorite.builder().userId(USER_ID).editionId(EDITION_ID).build();
        when(favoriteRepository.findByUserIdAndEditionId(USER_ID, EDITION_ID)).thenReturn(Optional.of(favorite));

        favoriteService.removeFavorite(EMAIL, EDITION_ID);

        verify(favoriteRepository).delete(favorite);
    }

    @Test
    void removeFavorite_throwsWhenNotFound() {
        authenticated();
        when(favoriteRepository.findByUserIdAndEditionId(USER_ID, EDITION_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> favoriteService.removeFavorite(EMAIL, EDITION_ID))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(favoriteRepository, never()).delete(any());
    }

    @Test
    void resolveUser_throwsWhenUserMissing() {
        when(userRepository.findByEmailAndDeletedAtIsNull(EMAIL)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> favoriteService.addFavorite(EMAIL, EDITION_ID))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(editionRepository, never()).findByIdAndDeletedAtIsNull(anyLong());
    }
}
