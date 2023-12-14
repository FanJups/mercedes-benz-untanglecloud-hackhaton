package hq.untanglethecloud.maybachteam.mapper;

import hq.untanglethecloud.maybachteam.core.FollowDto;
import hq.untanglethecloud.maybachteam.entity.Follow;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring", uses = {UserMapper.class, UserMapper.class})
public interface FollowMapper {
    Follow toEntity(FollowDto followDto);

    FollowDto toDto(Follow follow);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    Follow partialUpdate(FollowDto followDto, @MappingTarget Follow follow);
}