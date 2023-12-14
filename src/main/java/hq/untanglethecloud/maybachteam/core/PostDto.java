package hq.untanglethecloud.maybachteam.core;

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
 * A DTO for the {@link hq.untanglethecloud.maybachteam.entity.Post} entity
 */
@Getter
@Setter
@RequiredArgsConstructor
@Builder
public class PostDto implements Serializable {
    private final UUID id;
    @NotBlank(message = "Content must not be blank")
    @NotEmpty(message = "Content must not be empty")
    @Size(message = "Content must be at least 1 character long", min = 1)
    private final String content;
    @NotNull
    private final LocalDateTime createdDate;
    @NotNull
    private final LocalDateTime lastModifiedDate;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PostDto postDto)) return false;
        return id != null && Objects.equals(id, postDto.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id = " + id + ", " +
                "content = " + content + ", " +
                "createdDate = " + createdDate + ", " +
                "lastModifiedDate = " + lastModifiedDate + ")";
    }
}