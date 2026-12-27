package com.agripulse.farmasset.mapper;

import com.agripulse.farmasset.dto.FarmRequest;
import com.agripulse.farmasset.dto.FarmResponse;
import com.agripulse.farmasset.entity.Farm;
import org.springframework.stereotype.Component;

@Component
public class FarmMapper {

    public Farm toEntity(FarmRequest request) {
        if (request == null) {
            return null;
        }
        return new Farm(
                request.getName(),
                request.getLocation(),
                request.getSize(),
                request.getSizeUnit(),
                request.getDescription()
        );
    }

    public void updateEntity(FarmRequest request, Farm farm) {
        if (request == null || farm == null) {
            return;
        }
        farm.setName(request.getName());
        farm.setLocation(request.getLocation());
        farm.setSize(request.getSize());
        farm.setSizeUnit(request.getSizeUnit());
        farm.setDescription(request.getDescription());
    }

    public FarmResponse toResponse(Farm farm) {
        if (farm == null) {
            return null;
        }
        return new FarmResponse(
                farm.getId(),
                farm.getName(),
                farm.getLocation(),
                farm.getSize(),
                farm.getSizeUnit(),
                farm.getDescription(),
                farm.getCreatedAt(),
                farm.getUpdatedAt()
        );
    }
}
