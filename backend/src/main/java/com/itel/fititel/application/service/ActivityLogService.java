package com.itel.fititel.application.service;

import com.itel.fititel.domain.entity.ActivityLog;
import com.itel.fititel.domain.repository.ActivityLogRepository;
import com.itel.fititel.domain.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Central service to record administrative actions in the {@code log} table.
 * The actor (real name + email) is resolved from the current SecurityContext;
 * unauthenticated / system calls are attributed to "Sistema".
 */
@Service
public class ActivityLogService {

    private static final Logger log = LoggerFactory.getLogger(ActivityLogService.class);
    private static final String SYSTEM_NAME = "Sistema";
    private static final String SYSTEM_EMAIL = "sistema@fititel.ao";

    private final ActivityLogRepository repository;
    private final UserRepository userRepository;

    public ActivityLogService(ActivityLogRepository repository, UserRepository userRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
    }

    @Transactional
    public ActivityLog record(String action, String targetType, Long targetId) {
        String actorEmail = SYSTEM_EMAIL;
        String actorName = SYSTEM_NAME;

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UserDetails userDetails) {
            actorEmail = userDetails.getUsername();
            actorName = userRepository.findByEmailAndDeletedAtIsNull(actorEmail)
                    .map(user -> user.getFirstName() + " " + user.getLastName())
                    .orElse(actorEmail);
        }

        ActivityLog entry = ActivityLog.builder()
                .actorName(actorName)
                .actorEmail(actorEmail)
                .action(action)
                .targetType(targetType)
                .targetId(targetId)
                .build();

        ActivityLog saved = repository.save(entry);
        log.info("audit: {} <{}> {} {} #{}", actorName, actorEmail, action, targetType, targetId);
        return saved;
    }
}
