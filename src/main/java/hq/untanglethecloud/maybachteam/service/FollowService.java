package hq.untanglethecloud.maybachteam.service;

import hq.untanglethecloud.maybachteam.core.FollowHistoryDto;
import hq.untanglethecloud.maybachteam.core.NumberOfFolloweesDto;
import hq.untanglethecloud.maybachteam.core.NumberOfFollowersDto;
import hq.untanglethecloud.maybachteam.core.UserDto;
import hq.untanglethecloud.maybachteam.entity.User;

import java.util.List;

public interface FollowService {
    FollowHistoryDto save(String followeeUserName, String followerUserName);

    List<UserDto> followeesListOf(User user);

    List<UserDto> followersListOf(User user);

    List<UserDto> followeesListOf(String userName);

    List<UserDto> followersListOf(String userName);

    NumberOfFolloweesDto followeesOf(String userName);

    NumberOfFollowersDto followersOf(String userName);

}
