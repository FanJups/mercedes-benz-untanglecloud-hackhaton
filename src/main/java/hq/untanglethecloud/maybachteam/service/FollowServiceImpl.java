package hq.untanglethecloud.maybachteam.service;

import hq.untanglethecloud.maybachteam.core.FollowDto;
import hq.untanglethecloud.maybachteam.core.FollowHistoryDto;
import hq.untanglethecloud.maybachteam.core.FolloweesAndFollowersDto;
import hq.untanglethecloud.maybachteam.core.NumberOfFolloweesDto;
import hq.untanglethecloud.maybachteam.core.NumberOfFollowersDto;
import hq.untanglethecloud.maybachteam.core.UserDto;
import hq.untanglethecloud.maybachteam.entity.Follow;
import hq.untanglethecloud.maybachteam.entity.User;
import hq.untanglethecloud.maybachteam.exception.FollowAlreadyPresentException;
import hq.untanglethecloud.maybachteam.exception.FolloweeAndFollowerIdenticalException;
import hq.untanglethecloud.maybachteam.exception.UserNotFoundException;
import hq.untanglethecloud.maybachteam.mapper.FollowMapper;
import hq.untanglethecloud.maybachteam.repository.FollowRepository;
import hq.untanglethecloud.maybachteam.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class FollowServiceImpl implements FollowService {
    @Autowired
    private FollowRepository followRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FollowMapper followMapper;

    @Transactional
    @Override
    public FollowHistoryDto save(String followeeUserName, String followerUserName) {
        Map<String, FolloweesAndFollowersDto> followeesAndFollowersOfMap = new HashMap<>();

        User followee = findByUserNameIgnoreCase(followeeUserName);
        User follower = findByUserNameIgnoreCase(followerUserName);

        if (followeeUserName.equalsIgnoreCase(followerUserName)) {
            throw new FolloweeAndFollowerIdenticalException("The followee with username '" + followeeUserName + "' and follower with username '" + followerUserName + "' represents the same user");
        }

        if (followRepository.findByFolloweeAndFollower(followee, follower).isPresent()) {
            throw new FollowAlreadyPresentException("The follower '" + followerUserName + "' already follows followee '" + followeeUserName);
        }

        Follow follow = Follow.builder().followee(followee).follower(follower).build();
        followRepository.save(follow);

        List<UserDto> followeesOfFollowee = followeesListOf(followee);
        List<UserDto> followersOfFollowee = followersListOf(followee);
        List<UserDto> followeesOfFollower = followeesListOf(follower);
        List<UserDto> followersOfFollower = followersListOf(follower);

        FolloweesAndFollowersDto followeesAndFollowersOfFollowee = FolloweesAndFollowersDto.builder()
                .userName(followeeUserName)
                .followees(followeesOfFollowee)
                .followers(followersOfFollowee)
                .build();

        FolloweesAndFollowersDto followeesAndFollowersOfFollower = FolloweesAndFollowersDto.builder()
                .userName(followerUserName)
                .followees(followeesOfFollower)
                .followers(followersOfFollower)
                .build();

        followeesAndFollowersOfMap.put("followee", followeesAndFollowersOfFollowee);
        followeesAndFollowersOfMap.put("follower", followeesAndFollowersOfFollower);

        return FollowHistoryDto.builder()
                .followee(followeeUserName)
                .follower(followerUserName)
                .summary(followerUserName + " follows " + followeeUserName)
                .followeeAndFollowerDetails(followeesAndFollowersOfMap)
                .build();
    }

    @Transactional(readOnly = true)
    @Override
    public List<UserDto> followeesListOf(User user) {
        return followRepository.findByFollower(user).stream().map(followMapper::toDto).map(FollowDto::getFollowee).toList();
    }

    @Transactional(readOnly = true)
    @Override
    public List<UserDto> followersListOf(User user) {
        return followRepository.findByFollowee(user).stream().map(followMapper::toDto).map(FollowDto::getFollower).toList();
    }

    @Transactional(readOnly = true)
    @Override
    public List<UserDto> followeesListOf(String userName) {
        return followRepository.findByFollower_UserNameIgnoreCase(userName).stream().map(followMapper::toDto).map(FollowDto::getFollowee).toList();
    }

    @Transactional(readOnly = true)
    @Override
    public List<UserDto> followersListOf(String userName) {
        return followRepository.findByFollowee_UserNameIgnoreCase(userName).stream().map(followMapper::toDto).map(FollowDto::getFollower).toList();
    }

    @Transactional(readOnly = true)
    @Override
    public NumberOfFolloweesDto followeesOf(String userName) {
        List<UserDto> followees = followeesListOf(userName);
        return NumberOfFolloweesDto.builder()
                .numberOfFollowees(followees.size())
                .followees(followees)
                .build();
    }

    @Transactional(readOnly = true)
    @Override
    public NumberOfFollowersDto followersOf(String userName) {
        List<UserDto> followers = followersListOf(userName);
        return NumberOfFollowersDto.builder()
                .numberOfFollowers(followers.size())
                .followers(followers)
                .build();
    }

    //Created this method to avoid circular dependency with userService
    private User findByUserNameIgnoreCase(String userName) {
        return userRepository.findByUserNameIgnoreCase(userName)
                .orElseThrow(() -> new UserNotFoundException("User '" + userName + "' does not exist"));
    }
}