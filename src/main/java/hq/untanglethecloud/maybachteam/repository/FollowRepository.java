package hq.untanglethecloud.maybachteam.repository;

import hq.untanglethecloud.maybachteam.entity.Follow;
import hq.untanglethecloud.maybachteam.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface FollowRepository extends JpaRepository<Follow, UUID> {
    Optional<Follow> findById(@NonNull UUID id);

    Optional<Follow> findByFolloweeAndFollower(@NonNull User followee, @NonNull User follower);

    List<Follow> findByFollowee(@NonNull User followee);

    List<Follow> findByFollower(@NonNull User follower);

    List<Follow> findByFollowee_UserNameIgnoreCase(@NonNull String userName);

    List<Follow> findByFollower_UserNameIgnoreCase(@NonNull String userName);
}