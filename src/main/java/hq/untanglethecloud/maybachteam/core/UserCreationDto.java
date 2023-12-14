package hq.untanglethecloud.maybachteam.core;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * A Creation DTO for the {@link hq.untanglethecloud.maybachteam.entity.User} entity
 */
@Data
@Builder
public class UserCreationDto implements Serializable {
    @NotBlank(message = "User Name must not be blank")
    @NotEmpty(message = "User Name must not be empty")
    @Size(message = "User Name must be between 1 and 255 characters long", min = 1, max = 255)
    private final String userName;
    @NotBlank(message = "First Name must not be blank")
    @NotEmpty(message = "First Name must not be empty")
    @Size(message = "First Name must be between 1 and 255 characters long", min = 1, max = 255)
    private final String firstName;
    @NotBlank(message = "Last Name must not be blank")
    @NotEmpty(message = "Last Name must not be empty")
    @Size(message = "Last Name must be between 1 and 255 characters long", min = 1, max = 255)
    private final String lastName;
    @NotBlank(message = "Favorite Car Brand must not be blank")
    @NotEmpty(message = "Favorite Car Brand must not be empty")
    @Size(message = "Favorite Car Brand must be between 1 and 255 characters long", min = 1, max = 255)
    private final String favoriteCarBrand;
    @JsonIgnore
    @NotNull
    private final LocalDateTime createdDate = LocalDateTime.now();
    @JsonIgnore
    @NotNull
    private final LocalDateTime lastModifiedDate = LocalDateTime.now();
}