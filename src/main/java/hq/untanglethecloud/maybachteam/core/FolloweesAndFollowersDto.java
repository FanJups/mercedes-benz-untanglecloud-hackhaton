package hq.untanglethecloud.maybachteam.core;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * A DTO useful for follow relationship
 */
@Data
@Builder
public class FolloweesAndFollowersDto implements Serializable {
    private final String userName;
    private final List<UserDto> followees;
    private final List<UserDto> followers;
}