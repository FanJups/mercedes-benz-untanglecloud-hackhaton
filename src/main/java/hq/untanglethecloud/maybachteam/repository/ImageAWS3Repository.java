package hq.untanglethecloud.maybachteam.repository;

import hq.untanglethecloud.maybachteam.entity.ImageAWS3;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ImageAWS3Repository extends JpaRepository<ImageAWS3, UUID> {
    List<ImageAWS3> findByPost_Id(@NonNull UUID id);
}