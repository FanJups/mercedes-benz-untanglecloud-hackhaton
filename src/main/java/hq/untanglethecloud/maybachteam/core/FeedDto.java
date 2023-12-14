package hq.untanglethecloud.maybachteam.core;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.util.Set;

/**
 * A DTO for user feed
 */
@Data
@Builder
public class FeedDto implements Serializable {
    private final UserDto user;
    private final Set<PostAndImagesAWS3Dto> postsAndImages;
    private final Set<PostAndImagesAWS3Dto> likedPostsAndImages;
    private final Set<UserDto> followees;
    private final Set<UserDto> followers;
}
