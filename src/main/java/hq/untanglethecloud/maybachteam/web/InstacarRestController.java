package hq.untanglethecloud.maybachteam.web;

import hq.untanglethecloud.maybachteam.core.FeedDto;
import hq.untanglethecloud.maybachteam.core.FollowHistoryDto;
import hq.untanglethecloud.maybachteam.core.ImageAWS3Dto;
import hq.untanglethecloud.maybachteam.core.ModelUrl;
import hq.untanglethecloud.maybachteam.core.NumberOfFolloweesDto;
import hq.untanglethecloud.maybachteam.core.NumberOfFollowersDto;
import hq.untanglethecloud.maybachteam.core.NumberOfUsersWhoLikedDto;
import hq.untanglethecloud.maybachteam.core.PostAndImagesAWS3Dto;
import hq.untanglethecloud.maybachteam.core.PostCreationDto;
import hq.untanglethecloud.maybachteam.core.PostDto;
import hq.untanglethecloud.maybachteam.core.UserAndLikedPostsAndImagesAWS3Dto;
import hq.untanglethecloud.maybachteam.core.UserAndPostAndImagesAWS3Dto;
import hq.untanglethecloud.maybachteam.core.UserCreationDto;
import hq.untanglethecloud.maybachteam.core.UserDto;
import hq.untanglethecloud.maybachteam.entity.Post;
import hq.untanglethecloud.maybachteam.exception.ModelNotFoundException;
import hq.untanglethecloud.maybachteam.mapper.PostMapper;
import hq.untanglethecloud.maybachteam.service.FollowService;
import hq.untanglethecloud.maybachteam.service.ImageAWS3Service;
import hq.untanglethecloud.maybachteam.service.PostService;
import hq.untanglethecloud.maybachteam.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static hq.untanglethecloud.maybachteam.web.InstacarRestController.REQUEST_MAPPING;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;
import static org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE;


@RestController
@RequestMapping(REQUEST_MAPPING)
@Tag(name = "Instacar", description = "The Instagram for car lovers")
public class InstacarRestController {
    public static final String REQUEST_MAPPING = "/api/v1/instacar";
    private static final String A_CLASS = "a-class";
    private static final String B_CLASS = "b-class";
    private static final String C_CLASS = "c-class";
    @Autowired
    private UserService userService;
    @Autowired
    private ImageAWS3Service imageAWS3Service;
    @Autowired
    private PostService postService;
    @Autowired
    private FollowService followService;
    @Autowired
    private PostMapper postMapper;

    /*
     * TODO:
     *  list of users
     *  delete user
     *  update user
     *  delete , update, list posts
     *  Javadoc
     *  Test
     *  Security
     * */

    @Operation(summary = "List available models", description = "List available models using a map with key 'models'  and the models list as value")
    @GetMapping(path = "/deeplinks/models", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, List<String>>> getModels() {
        Map<String, List<String>> map = new HashMap<>();
        map.put("models", models());
        return new ResponseEntity<>(map, HttpStatus.OK);
    }


    @Operation(summary = "Get the link corresponding to a model", description = "Get the link by requesting the model")
    @GetMapping(path = "/deeplinks/models/{model}", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<ModelUrl> deeplink(@PathVariable String model) {
        String modelLowerCase = model.toLowerCase();
        if (!modelsWithLinks().containsKey(modelLowerCase)) {
            throw new ModelNotFoundException("Mercedes-Benz model " + model + " not found");
        }
        return new ResponseEntity<>(ModelUrl.builder().url(modelsWithLinks().get(modelLowerCase)).build(), HttpStatus.OK);
    }

    @Operation(summary = "Get user", description = "Get user by requesting user name")
    @GetMapping(path = "/user/{userName}", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<UserDto> getUser(@PathVariable String userName) {
        return new ResponseEntity<>(userService.getUser(userName), HttpStatus.OK);
    }


    @Operation(summary = "Create user", description = "Create user by requesting user name, first name, last name and favorite car brand")
    @PostMapping(path = "/user", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<UserDto> saveUser(@RequestBody @Valid UserCreationDto userCreationDto) {
        return new ResponseEntity<>(userService.saveUser(userCreationDto), HttpStatus.CREATED);
    }

    @Operation(summary = "Create post with images", description = "Create post by requesting user name, content and uploading images")
    @PostMapping(path = "/user/{userName}/post", consumes = {APPLICATION_JSON_VALUE, MULTIPART_FORM_DATA_VALUE}, produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<PostAndImagesAWS3Dto> savePost(@RequestPart("images") List<MultipartFile> images, @RequestPart PostCreationDto postCreationDto, @PathVariable String userName, HttpServletRequest request) {
        Post savedPost = postService.savePost(postCreationDto, userName, request);
        PostDto postDto = postMapper.toDto(savedPost);
        List<ImageAWS3Dto> imageAWS3Dtos = imageAWS3Service.uploadImages(images, savedPost);

        return new ResponseEntity<>(PostAndImagesAWS3Dto.builder()
                .post(postDto)
                .images(imageAWS3Dtos)
                .build(), HttpStatus.CREATED);
    }

    @Operation(summary = "Get post", description = "Get post by requesting post id")
    @GetMapping(path = "/user/post/{postId}", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<UserAndPostAndImagesAWS3Dto> getPost(@PathVariable UUID postId) {
        return new ResponseEntity<>(postService.getPost(postId), HttpStatus.OK);
    }


    @Operation(summary = "Like post", description = "Like post by requesting user name and post id")
    @PutMapping(path = "/user/{userName}/like/post/{postId}", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<UserAndLikedPostsAndImagesAWS3Dto> likePost(@PathVariable String userName, @PathVariable UUID postId) {
        return new ResponseEntity<>(userService.likePost(userName, postId), HttpStatus.OK);
    }

    @Operation(summary = "Number of likes of a post", description = "Number of likes of a post by requesting post id")
    @GetMapping(path = "/user/like/post/{postId}", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<NumberOfUsersWhoLikedDto> numberOfLikesOfPost(@PathVariable UUID postId) {
        return new ResponseEntity<>(postService.numberOfLikes(postId), HttpStatus.OK);
    }


    @Operation(summary = "Get user feed", description = "Get user feed by requesting user name ")
    @GetMapping(path = "/user/{userName}/feed", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<FeedDto> feed(@PathVariable String userName) {
        return new ResponseEntity<>(userService.feed(userName), HttpStatus.OK);
    }

    @Operation(summary = "Create follow relationship", description = "Create follow relationship by requesting followee and follower user names")
    @PostMapping(path = "/followee/{followeeUserName}/follower/{followerUserName}", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<FollowHistoryDto> saveFollow(@PathVariable String followeeUserName, @PathVariable String followerUserName) {
        return new ResponseEntity<>(followService.save(followeeUserName, followerUserName), HttpStatus.OK);
    }

    @Operation(summary = "Get followees of a user", description = "Get followees of a user by requesting user name")
    @GetMapping(path = "/followees/{userName}", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<NumberOfFolloweesDto> getFollowees(@PathVariable String userName) {
        return new ResponseEntity<>(followService.followeesOf(userName), HttpStatus.OK);
    }

    @Operation(summary = "Get followers of a user", description = "Get followers of a user by requesting user name")
    @GetMapping(path = "/followers/{userName}", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<NumberOfFollowersDto> getFollowers(@PathVariable String userName) {
        return new ResponseEntity<>(followService.followersOf(userName), HttpStatus.OK);
    }

    private List<String> models() {
        return Arrays.asList(A_CLASS, B_CLASS, C_CLASS);
    }

    private Map<String, String> modelsWithLinks() {
        Map<String, String> map = new HashMap<>();
        for (String model : models()) {
            if (A_CLASS.equals(model))
                map.put(model, "https://www.mercedes-benz.co.uk/passengercars/models/hatchback/a-class/overview.html");

            if (B_CLASS.equals(model))
                map.put(model, "https://www.mercedes-benz.co.uk/passengercars/models/hatchback/b-class/overview.html");

            if (C_CLASS.equals(model))
                map.put(model, "https://www.mercedes-benz.co.uk/passengercars/models/estate/c-class/overview.html");
        }
        return map;
    }
}