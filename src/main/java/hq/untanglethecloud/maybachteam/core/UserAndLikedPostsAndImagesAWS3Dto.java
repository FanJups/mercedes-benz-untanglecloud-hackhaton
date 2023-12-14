package hq.untanglethecloud.maybachteam.core;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.util.Set;

/**
 * A DTO useful for liking post
 */
@Data
@Builder
public class UserAndLikedPostsAndImagesAWS3Dto implements Serializable {
    private final UserDto user;
    private final Set<PostAndImagesAWS3Dto> likedPostsAndImages;
}
