package hq.untanglethecloud.maybachteam.core;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

@Data
@Builder
public class UserAndPostAndImagesAWS3Dto implements Serializable {
    private final UserDto author;
    private final PostAndImagesAWS3Dto postAndImagesAWS3Dto;
}
