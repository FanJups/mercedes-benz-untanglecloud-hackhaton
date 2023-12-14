package hq.untanglethecloud.maybachteam.core;

import hq.untanglethecloud.maybachteam.entity.ImageAWS3;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * A DTO for the {@link ImageAWS3} entity
 */
@Getter
@Setter
@RequiredArgsConstructor
@Builder
public class ImageAWS3Dto implements Serializable {
    private final UUID id;
    @NotBlank(message = "Image Name must not be blank")
    @NotEmpty(message = "Image Name must not be empty")
    @Size(message = "Image Name must be between 1 and 255 characters long", min = 1, max = 255)
    private final String name;
    @NotBlank(message = "Image Name inside bucket must not be blank")
    @NotEmpty(message = "Image Name inside bucket must not be empty")
    @Size(message = "Image Name inside bucket must be between 1 and 255 characters long", min = 1, max = 255)
    private final String nameInsideBucket;
    @NotBlank(message = "Type Name must not be blank")
    @NotEmpty(message = "Type Name must not be empty")
    @Size(message = "Type Name must be between 1 and 255 characters long", min = 1, max = 255)
    private final String type;
    @NotBlank(message = "Bucket Name must not be blank")
    @NotEmpty(message = "Bucket Name must not be empty")
    @Size(message = "Bucket Name must be between 1 and 255 characters long", min = 1, max = 255)
    private final String bucketName;
    @NotBlank(message = "Image Path must not be blank")
    @NotEmpty(message = "Image Path must not be empty")
    @Size(message = "Image Path must be between 1 and 255 characters long", min = 1, max = 255)
    private final String path;
    @NotNull
    private final LocalDateTime createdDate;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ImageAWS3Dto imageAWS3Dto)) return false;
        return id != null && Objects.equals(id, imageAWS3Dto.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id = " + id + ", " +
                "name = " + name + ", " +
                "nameInsideBucket = " + nameInsideBucket + ", " +
                "type = " + type + ", " +
                "bucketName = " + bucketName + ", " +
                "path = " + path + ", " +
                "createdDate = " + createdDate + ")";
    }

}