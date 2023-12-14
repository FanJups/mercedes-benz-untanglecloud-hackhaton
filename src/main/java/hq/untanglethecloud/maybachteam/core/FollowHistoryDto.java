package hq.untanglethecloud.maybachteam.core;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.util.Map;

/**
 * A DTO useful for follow relationship
 */
@Data
@Builder
public class FollowHistoryDto implements Serializable {
    private final String followee;
    private final String follower;
    private final String summary;
    private final Map<String, FolloweesAndFollowersDto> followeeAndFollowerDetails;
}
