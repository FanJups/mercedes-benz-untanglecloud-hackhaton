package hq.untanglethecloud.maybachteam.service;

import hq.untanglethecloud.maybachteam.core.FeedDto;
import hq.untanglethecloud.maybachteam.core.PostAndImagesAWS3Dto;
import hq.untanglethecloud.maybachteam.core.PostDto;
import hq.untanglethecloud.maybachteam.core.UserAndLikedPostsAndImagesAWS3Dto;
import hq.untanglethecloud.maybachteam.core.UserCreationDto;
import hq.untanglethecloud.maybachteam.core.UserDto;
import hq.untanglethecloud.maybachteam.entity.Post;
import hq.untanglethecloud.maybachteam.entity.User;
import hq.untanglethecloud.maybachteam.exception.PostNotFoundException;
import hq.untanglethecloud.maybachteam.exception.UserAlreadyLikedPostException;
import hq.untanglethecloud.maybachteam.exception.UserNameAlreadyPresentException;
import hq.untanglethecloud.maybachteam.exception.UserNotFoundException;
import hq.untanglethecloud.maybachteam.mapper.ImageAWS3Mapper;
import hq.untanglethecloud.maybachteam.mapper.PostMapper;
import hq.untanglethecloud.maybachteam.mapper.UserMapper;
import hq.untanglethecloud.maybachteam.repository.ImageAWS3Repository;
import hq.untanglethecloud.maybachteam.repository.PostRepository;
import hq.untanglethecloud.maybachteam.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PostRepository postRepository;

    @Autowired
    private ImageAWS3Repository imageAWS3Repository;

    @Autowired
    private ImageAWS3Mapper imageAWS3Mapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private FollowService followService;

    @Transactional(readOnly = true)
    @Override
    public User findByUserNameIgnoreCase(String userName) {
        return userRepository.findByUserNameIgnoreCase(userName)
                .orElseThrow(() -> new UserNotFoundException("User '" + userName + "' does not exist"));
    }

    @Transactional(readOnly = true)
    @Override
    public UserDto getUser(String userName) {
        return userMapper.toDto(findByUserNameIgnoreCase(userName));
    }

    @Transactional
    @Override
    public UserDto saveUser(UserCreationDto userCreationDto) {
        String userName = userCreationDto.getUserName();
        if (userRepository.findByUserNameIgnoreCase(userName).isPresent()) {
            throw new UserNameAlreadyPresentException("Please, choose another username because '" + userName + "' already exists.");
        }
        User user = userMapper.toEntity(UserDto.builder()
                .userName(userCreationDto.getUserName())
                .firstName(userCreationDto.getFirstName())
                .lastName(userCreationDto.getLastName())
                .favoriteCarBrand(userCreationDto.getFavoriteCarBrand())
                .createdDate(userCreationDto.getCreatedDate())
                .lastModifiedDate(userCreationDto.getLastModifiedDate())
                .build());
        return userMapper.toDto(userRepository.save(user));
    }

    @Transactional
    @Override
    public UserAndLikedPostsAndImagesAWS3Dto likePost(String userName, UUID postId) {
        Post post = findById(postId);
        User user = findByUserNameIgnoreCase(userName);
        Set<Post> likedPosts = user.getLikedPosts();
        Set<User> likes = post.getLikes();

        if (likedPosts.contains(post) && likes.contains(user)) {
            throw new UserAlreadyLikedPostException("User '" + userName + "' already liked post '" + postId + "'");
        }

        likedPosts.add(post);
        User updateUser = userRepository.save(user);
        UserDto userDto = userMapper.toDto(updateUser);

        Set<PostDto> likedPostDtos = updateUser.getLikedPosts().stream().map(postMapper::toDto).collect(Collectors.toSet());
        Set<PostAndImagesAWS3Dto> postAndImagesAWS3DtoSet = likedPostDtos.stream().map(this::getPostAndImages).collect(Collectors.toSet());

        return UserAndLikedPostsAndImagesAWS3Dto.builder()
                .user(userDto)
                .likedPostsAndImages(postAndImagesAWS3DtoSet)
                .build();
    }

    @Transactional(readOnly = true)
    @Override
    public FeedDto feed(String userName) {
        User user = findByUserNameIgnoreCase(userName);
        return FeedDto.builder()
                .user(userMapper.toDto(user))
                .postsAndImages(getPostsAndImagesPublishedBy(userName))
                .likedPostsAndImages(getPostsAndImagesLikedBy(userName))
                .followees(new LinkedHashSet<>(followService.followeesListOf(user)))
                .followers(new LinkedHashSet<>(followService.followersListOf(user)))
                .build();
    }

    @Transactional(readOnly = true)
    @Override
    public Set<PostAndImagesAWS3Dto> getPostsAndImagesPublishedBy(String userName) {
        findByUserNameIgnoreCase(userName);
        List<PostDto> posts = postRepository.findByUser_UserName(userName).stream().map(postMapper::toDto).toList();
        return posts.stream().map(this::getPostAndImages).collect(Collectors.toSet());
    }

    @Transactional(readOnly = true)
    @Override
    public Set<PostAndImagesAWS3Dto> getPostsAndImagesLikedBy(String userName) {
        User user = findByUserNameIgnoreCase(userName);
        Set<PostDto> posts = user.getLikedPosts().stream().map(postMapper::toDto).collect(Collectors.toSet());
        return posts.stream().map(this::getPostAndImages).collect(Collectors.toSet());
    }

    @Transactional(readOnly = true)
    @Override
    public PostAndImagesAWS3Dto getPostAndImages(PostDto postDto) {
        return PostAndImagesAWS3Dto.builder()
                .post(postDto)
                .images(imageAWS3Repository.findByPost_Id(postDto.getId()).stream().map(imageAWS3Mapper::toDto).toList())
                .build();
    }

    @Transactional(readOnly = true)
    @Override
    public PostAndImagesAWS3Dto getPostAndImages(UUID postId) {
        return PostAndImagesAWS3Dto.builder()
                .post(postMapper.toDto(findById(postId)))
                .images(imageAWS3Repository.findByPost_Id(postId).stream().map(imageAWS3Mapper::toDto).toList())
                .build();
    }

    //Created this method to avoid circular dependency with postService
    private Post findById(UUID id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new PostNotFoundException("Post  with '" + id + "' does not exist"));
    }
}