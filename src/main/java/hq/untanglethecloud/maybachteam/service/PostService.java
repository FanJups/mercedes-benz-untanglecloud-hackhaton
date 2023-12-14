package hq.untanglethecloud.maybachteam.service;

import hq.untanglethecloud.maybachteam.core.NumberOfUsersWhoLikedDto;
import hq.untanglethecloud.maybachteam.core.PostCreationDto;
import hq.untanglethecloud.maybachteam.core.UserAndPostAndImagesAWS3Dto;
import hq.untanglethecloud.maybachteam.entity.Post;
import jakarta.servlet.http.HttpServletRequest;

import java.util.UUID;

public interface PostService {
    Post savePost(PostCreationDto postCreationDto, String userName, HttpServletRequest request);

    NumberOfUsersWhoLikedDto numberOfLikes(UUID postId);

    UserAndPostAndImagesAWS3Dto getPost(UUID postId);
}
