package com.itel.fititel.application.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.itel.fititel.api.dto.magazine.CreateMagazineRequest;
import com.itel.fititel.api.dto.magazine.MagazineResponse;
import com.itel.fititel.api.dto.magazine.UpdateMagazineRequest;
import com.itel.fititel.api.mapper.MagazineMapper;
import com.itel.fititel.application.exception.ResourceNotFoundException;
import com.itel.fititel.domain.entity.Magazine;
import com.itel.fititel.domain.repository.MagazineRepository;

@Service
public class MagazineService {

    private static final String TARGET = "revista";

    private final MagazineRepository magazineRepository;
    private final ActivityLogService activityLogService;

    public MagazineService(MagazineRepository magazineRepository, ActivityLogService activityLogService) {
        this.magazineRepository = magazineRepository;
        this.activityLogService = activityLogService;
    }

    @Transactional
    public MagazineResponse create(CreateMagazineRequest request) {
        Magazine magazine = new Magazine();
        magazine.setName(request.name());
        Magazine saved = magazineRepository.save(magazine);
        activityLogService.record("criou", TARGET, saved.getId());
        return MagazineMapper.toResponse(saved);
    }

    public List<MagazineResponse> findAll() {
        return magazineRepository.findAllByDeletedAtIsNull().stream()
                .map(MagazineMapper::toResponse)
                .toList();
    }

    public MagazineResponse findById(Long id) {
        return MagazineMapper.toResponse(getActiveOrThrow(id));
    }

    @Transactional
    public MagazineResponse update(Long id, UpdateMagazineRequest request) {
        Magazine magazine = getActiveOrThrow(id);
        magazine.setName(request.name());
        Magazine saved = magazineRepository.save(magazine);
        activityLogService.record("editou", TARGET, saved.getId());
        return MagazineMapper.toResponse(saved);
    }

    @Transactional
    public void remove(Long id) {
        Magazine magazine = getActiveOrThrow(id);
        magazine.setDeletedAt(LocalDateTime.now());
        magazineRepository.save(magazine);
        activityLogService.record("removeu", TARGET, magazine.getId());
    }

    private Magazine getActiveOrThrow(Long id) {
        return magazineRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException("Revista", id));
    }
}
