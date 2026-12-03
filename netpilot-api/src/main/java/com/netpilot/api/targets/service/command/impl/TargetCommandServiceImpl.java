package com.netpilot.api.targets.service.command.impl;

import com.netpilot.api.common.error.BadRequestException;
import com.netpilot.api.common.error.ConflictException;
import com.netpilot.api.targets.dtos.TargetCreateRequest;
import com.netpilot.api.targets.dtos.TargetResponse;
import com.netpilot.api.targets.model.TargetType;
import com.netpilot.api.targets.model.Targets;
import com.netpilot.api.targets.repository.TargetRepository;
import com.netpilot.api.targets.service.command.TargetCommandService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;

@Slf4j
@Service
@Transactional
public class TargetCommandServiceImpl implements TargetCommandService {

    private final TargetRepository targetRepository;
    private final Clock clock;

    public TargetCommandServiceImpl(TargetRepository targetRepository, Clock clock) {
        this.targetRepository = targetRepository;
        this.clock = clock;
    }

    @Override
    public TargetResponse createTarget(TargetCreateRequest request) {
        if (request.type() == TargetType.DEVICE) {
            throw new BadRequestException("Devices are created using POST /api/v1/devices Method");
        }
        if (targetRepository.existsBySlug(request.slug())) {
            throw new ConflictException("Target slug already exists: " + request.slug());
        }

        Targets target = Targets.builder()
                .slug(request.slug())
                .name(request.name())
                .type(request.type())
                .createdAt(LocalDateTime.now(clock))
                .build();

        Targets saved = targetRepository.save(target);
        log.info("target created slug={} type={}", saved.getSlug(), saved.getType());

        return TargetResponse.from(saved);
    }
}