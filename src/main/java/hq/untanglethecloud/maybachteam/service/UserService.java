package hq.untanglethecloud.maybachteam.service;

import hq.untanglethecloud.maybachteam.core.FeedDto;
import hq.untanglethecloud.maybachteam.core.PostAndImagesAWS3Dto;
import hq.untanglethecloud.maybachteam.core.PostDto;
import hq.untanglethecloud.maybachteam.core.UserAndLikedPostsAndImagesAWS3Dto;
import hq.untanglethecloud.maybachteam.core.UserCreationDto;
import hq.untanglethecloud.maybachteam.core.UserDto;
import hq.untanglethecloud.maybachteam.entity.User;

import java.util.Set;
import java.util.UUID;

public interface UserService {

    UserDto getUser(String userName);

    UserDto saveUser(UserCreationDto userCreationDto);

    UserAndLikedPostsAndImagesAWS3Dto likePost(String userName, UUID postId);

    User findByUserNameIgnoreCase(String userName);

    FeedDto feed(String userName);

    Set<PostAndImagesAWS3Dto> getPostsAndImagesPublishedBy(String userName);

    Set<PostAndImagesAWS3Dto> getPostsAndImagesLikedBy(String userName);

    PostAndImagesAWS3Dto getPostAndImages(PostDto postDto);

    PostAndImagesAWS3Dto getPostAndImages(UUID postId);
}
