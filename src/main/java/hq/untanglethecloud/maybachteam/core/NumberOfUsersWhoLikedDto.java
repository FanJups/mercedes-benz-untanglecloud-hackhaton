package hq.untanglethecloud.maybachteam.core;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.util.Set;

@Data
@Builder
public class NumberOfUsersWhoLikedDto implements Serializable {
    private final int numberOfLikes;
    private final Set<UserDto> usersWhoLiked;
}
