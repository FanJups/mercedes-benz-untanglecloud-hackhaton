package hq.untanglethecloud.maybachteam.mapper;

import hq.untanglethecloud.maybachteam.core.ImageAWS3Dto;
import hq.untanglethecloud.maybachteam.entity.ImageAWS3;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface ImageAWS3Mapper {
    ImageAWS3 toEntity(ImageAWS3Dto imageAWS3Dto);

    ImageAWS3Dto toDto(ImageAWS3 imageAWS3);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    ImageAWS3 partialUpdate(ImageAWS3Dto imageAWS3Dto, @MappingTarget ImageAWS3 imageAWS3);
}