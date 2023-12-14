package hq.untanglethecloud.maybachteam.core;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
@Builder
public class NumberOfFolloweesDto implements Serializable {

    private final int numberOfFollowees;
    private final List<UserDto> followees;
}
