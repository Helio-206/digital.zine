package com.itel.fititel.domain.repository;

import com.itel.fititel.domain.entity.ActivityLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> {

    List<ActivityLog> findByActorEmailOrderByCreatedAtDesc(String actorEmail);

    List<ActivityLog> findByActionOrderByCreatedAtDesc(String action);

    List<ActivityLog> findByTargetTypeAndTargetIdOrderByCreatedAtDesc(String targetType, Long targetId);

    List<ActivityLog> findByTargetTypeOrderByCreatedAtDesc(String targetType);
}
