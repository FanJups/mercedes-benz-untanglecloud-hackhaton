package hq.untanglethecloud.maybachteam.core;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
@Builder
public class NumberOfFollowersDto implements Serializable {
    private final int numberOfFollowers;
    private final List<UserDto> followers;
}
