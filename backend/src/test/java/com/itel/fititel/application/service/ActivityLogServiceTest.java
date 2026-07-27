package com.itel.fititel.application.service;

import com.itel.fititel.domain.entity.ActivityLog;
import com.itel.fititel.domain.entity.Role;
import com.itel.fititel.domain.entity.User;
import com.itel.fititel.domain.repository.ActivityLogRepository;
import com.itel.fititel.domain.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ActivityLogServiceTest {

    @Mock
    private ActivityLogRepository repository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ActivityLogService activityLogService;

    @Captor
    private ArgumentCaptor<ActivityLog> logCaptor;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    private void authenticateAs(String email) {
        var principal = org.springframework.security.core.userdetails.User
                .withUsername(email).password("x")
                .authorities(new SimpleGrantedAuthority("ROLE_ADMIN")).build();
        Authentication auth = mock(Authentication.class);
        when(auth.getPrincipal()).thenReturn(principal);
        SecurityContext context = mock(SecurityContext.class);
        when(context.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(context);
    }

    @Test
    void record_resolvesRealNameFromUser() {
        authenticateAs("ana@fititel.ao");
        User user = User.builder()
                .firstName("Ana").lastName("Pereira").email("ana@fititel.ao").role(Role.ADMIN).build();
        when(userRepository.findByEmailAndDeletedAtIsNull("ana@fititel.ao")).thenReturn(Optional.of(user));
        when(repository.save(any(ActivityLog.class))).thenAnswer(inv -> inv.getArgument(0));

        activityLogService.record("criou", "edicao", 10L);

        verify(repository).save(logCaptor.capture());
        ActivityLog saved = logCaptor.getValue();
        assertThat(saved.getActorEmail()).isEqualTo("ana@fititel.ao");
        assertThat(saved.getActorName()).isEqualTo("Ana Pereira");
        assertThat(saved.getAction()).isEqualTo("criou");
        assertThat(saved.getTargetType()).isEqualTo("edicao");
        assertThat(saved.getTargetId()).isEqualTo(10L);
        assertThat(saved.getCreatedAt()).isNotNull();
    }

    @Test
    void record_fallsBackToEmail_whenUserNotFound() {
        authenticateAs("ghost@fititel.ao");
        when(userRepository.findByEmailAndDeletedAtIsNull("ghost@fititel.ao")).thenReturn(Optional.empty());
        when(repository.save(any(ActivityLog.class))).thenAnswer(inv -> inv.getArgument(0));

        activityLogService.record("editou", "revista", 3L);

        verify(repository).save(logCaptor.capture());
        assertThat(logCaptor.getValue().getActorName()).isEqualTo("ghost@fititel.ao");
    }

    @Test
    void record_usesSistema_whenUnauthenticated() {
        SecurityContextHolder.clearContext();
        when(repository.save(any(ActivityLog.class))).thenAnswer(inv -> inv.getArgument(0));

        activityLogService.record("removeu", "comentario", 5L);

        verify(repository).save(logCaptor.capture());
        ActivityLog saved = logCaptor.getValue();
        assertThat(saved.getActorName()).isEqualTo("Sistema");
        assertThat(saved.getActorEmail()).isEqualTo("sistema@fititel.ao");
    }

    @Test
    void record_usesSistema_whenAnonymous() {
        Authentication auth = mock(Authentication.class);
        when(auth.getPrincipal()).thenReturn("anonymousUser");
        SecurityContext context = mock(SecurityContext.class);
        when(context.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(context);
        when(repository.save(any(ActivityLog.class))).thenAnswer(inv -> inv.getArgument(0));

        activityLogService.record("editou", "pagamento", 99L);

        verify(repository).save(logCaptor.capture());
        assertThat(logCaptor.getValue().getActorEmail()).isEqualTo("sistema@fititel.ao");
    }
}
