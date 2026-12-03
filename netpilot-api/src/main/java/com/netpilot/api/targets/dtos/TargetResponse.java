package com.netpilot.api.targets.dtos;

import com.netpilot.api.targets.model.TargetType;
import com.netpilot.api.targets.model.Targets;

import java.time.LocalDateTime;


public record TargetResponse(
        Long id,
        String slug,
        String name,
        TargetType type,
        LocalDateTime createdAt

) {
    public static TargetResponse from(Targets target){
        return new TargetResponse(
                target.getId(),
                target.getSlug(),
                target.getName(),
                target.getType(),
                target.getCreatedAt()
        );}

}

