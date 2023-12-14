package hq.untanglethecloud.maybachteam.core;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * A DTO for entities {@link hq.untanglethecloud.maybachteam.entity.Post} and {@link hq.untanglethecloud.maybachteam.entity.ImageAWS3}
 */
@Data
@Builder
public class PostAndImagesAWS3Dto implements Serializable {
    private final PostDto post;
    private final List<ImageAWS3Dto> images;
}
