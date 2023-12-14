package hq.untanglethecloud.maybachteam.core;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * A Creation DTO for the {@link hq.untanglethecloud.maybachteam.entity.Post} entity
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PostCreationDto implements Serializable {
    @JsonIgnore
    @NotNull
    private final LocalDateTime createdDate = LocalDateTime.now();
    @JsonIgnore
    @NotNull
    private final LocalDateTime lastModifiedDate = LocalDateTime.now();
    @NotBlank(message = "Content must not be blank")
    @NotEmpty(message = "Content must not be empty")
    @Size(message = "Content must be at least 1 character long", min = 1)
    private String content;
}
