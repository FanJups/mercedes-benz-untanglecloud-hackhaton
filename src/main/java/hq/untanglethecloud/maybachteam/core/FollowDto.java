package hq.untanglethecloud.maybachteam.core;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/**
 * A DTO for the {@link hq.untanglethecloud.maybachteam.entity.Follow} entity
 */
@Getter
@Setter
@RequiredArgsConstructor
@Builder
public class FollowDto implements Serializable {
    private final UUID id;
    private final UserDto followee;
    private final UserDto follower;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FollowDto followDto)) return false;
        return id != null && Objects.equals(id, followDto.id) && followee.equals(followDto.followee) && follower.equals(followDto.follower);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id = " + id + ", " +
                "followee = " + followee.toString() + ", " +
                "follower = " + follower.toString() + ")";
    }
}