package hq.untanglethecloud.maybachteam.service;

import hq.untanglethecloud.maybachteam.core.DeepLink;
import hq.untanglethecloud.maybachteam.core.NumberOfUsersWhoLikedDto;
import hq.untanglethecloud.maybachteam.core.PostCreationDto;
import hq.untanglethecloud.maybachteam.core.UserAndPostAndImagesAWS3Dto;
import hq.untanglethecloud.maybachteam.core.UserDto;
import hq.untanglethecloud.maybachteam.entity.Post;
import hq.untanglethecloud.maybachteam.entity.User;
import hq.untanglethecloud.maybachteam.exception.PostNotFoundException;
import hq.untanglethecloud.maybachteam.exception.UserNotFoundException;
import hq.untanglethecloud.maybachteam.mapper.UserMapper;
import hq.untanglethecloud.maybachteam.repository.PostRepository;
import hq.untanglethecloud.maybachteam.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PostServiceImpl implements PostService {
    private final RestTemplate restTemplate;
    @Autowired
    private PostRepository postRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserService userService;

    @Autowired
    public PostServiceImpl(RestTemplateBuilder builder) {
        this.restTemplate = builder.build();
    }

    @Transactional
    @Override
    public Post savePost(PostCreationDto postCreationDto, String userName, HttpServletRequest request) {
        User user = findByUserNameIgnoreCase(userName);
        Post post = Post.builder()
                .content(handleHashtag(postCreationDto.getContent(), request))
                .createdDate(postCreationDto.getCreatedDate())
                .lastModifiedDate(postCreationDto.getLastModifiedDate())
                .user(user)
                .build();
        return postRepository.save(post);
    }

    @Transactional(readOnly = true)
    @Override
    public NumberOfUsersWhoLikedDto numberOfLikes(UUID postId) {
        Post post = findById(postId);
        Set<User> likes = post.getLikes();
        int number = likes.size();
        Set<UserDto> usersWhoLiked = likes.stream().map(userMapper::toDto).collect(Collectors.toSet());

        return NumberOfUsersWhoLikedDto.builder()
                .numberOfLikes(number)
                .usersWhoLiked(usersWhoLiked)
                .build();
    }

    @Transactional(readOnly = true)
    @Override
    public UserAndPostAndImagesAWS3Dto getPost(UUID postId) {
        Post post = findById(postId);
        User author = post.getUser();
        return UserAndPostAndImagesAWS3Dto.builder()
                .author(userMapper.toDto(author))
                .postAndImagesAWS3Dto(userService.getPostAndImages(postId))
                .build();
    }

    /*
     * Unfortunately, this API (https://dev.api.oneweb.mercedes-benz.com/hackathon/deeplinks/swagger-ui.html) does not work anymore
     * then a built-in API (/api/v1/instacar/deeplinks/models/) is used to replace
     * */
    private String handleHashtag(String postContent, HttpServletRequest request) {
        String baseUrl = ServletUriComponentsBuilder.fromRequestUri(request)
                .replacePath(null)
                .build()
                .toUriString();

        List<String> lines = postContent.lines().toList();
        List<String> models = new ArrayList<>();
        for (String line : lines) {
            List<String> wordsStartingWithHashtag = Arrays.stream(line.split("\\s")).filter(word -> !(word.isEmpty() || word.isBlank())).filter(word -> word.startsWith("#")).toList();
            models = wordsStartingWithHashtag.stream().map(s -> s.substring(1)).toList();
        }
        List<String> deepLinks = models.stream()
                .map(model -> {
                    HttpHeaders headers = new HttpHeaders();
                    headers.setContentType(MediaType.APPLICATION_JSON);
                    HttpEntity<Void> requestEntity = new HttpEntity<>(headers);
                    ResponseEntity<DeepLink> response = restTemplate.exchange(
                            baseUrl + "/api/v1/instacar/deeplinks/models/" + model, HttpMethod.GET, requestEntity, DeepLink.class);
                    return response.getBody().getUrl();
                })
                .toList();

        StringBuilder postContentBuilder = new StringBuilder(postContent);
        for (String deeplink : deepLinks) {
            postContentBuilder.append(System.lineSeparator()).append(deeplink).append(System.lineSeparator());
        }
        postContent = postContentBuilder.toString();
        return postContent;
    }

    private User findByUserNameIgnoreCase(String userName) {
        return userRepository.findByUserNameIgnoreCase(userName)
                .orElseThrow(() -> new UserNotFoundException("User '" + userName + "' does not exist"));
    }

    private Post findById(UUID id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new PostNotFoundException("Post  with '" + id + "' does not exist"));
    }
}