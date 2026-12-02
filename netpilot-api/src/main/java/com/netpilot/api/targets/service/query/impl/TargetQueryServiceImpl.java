package com.netpilot.api.targets.service.query.impl;

import com.netpilot.api.common.error.BadRequestException;
import com.netpilot.api.common.error.NotFoundException;
import com.netpilot.api.targets.dtos.TargetResponse;
import com.netpilot.api.targets.exceptions.TargetNotFoundException;
import com.netpilot.api.targets.model.Targets;
import com.netpilot.api.targets.repository.TargetRepository;
import com.netpilot.api.targets.service.query.TargetQueryService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class TargetQueryServiceImpl implements TargetQueryService {

    private TargetRepository targetRepository;

    public TargetQueryServiceImpl(TargetRepository targetRepository){
        this.targetRepository=targetRepository;
    }

    @Override
    public Page<TargetResponse> listTargets(Pageable pageable) {
        if (pageable.getPageSize() > 100) {
            throw new BadRequestException("Size must be > 100");
        }

        return targetRepository.findAll(pageable)
                .map(TargetResponse::from);
    }

    @Override
    public TargetResponse getTarget(Long id) {
        Targets target = targetRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Target " + id + " not found"));

        return TargetResponse.from(target);
    }
}
