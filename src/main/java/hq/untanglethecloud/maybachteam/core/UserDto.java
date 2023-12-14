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
 * A DTO for the {@link hq.untanglethecloud.maybachteam.entity.User} entity
 */
@Getter
@Setter
@RequiredArgsConstructor
@Builder
public class UserDto implements Serializable {
    private final UUID id;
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
    @NotNull
    private final LocalDateTime createdDate;
    @NotNull
    private final LocalDateTime lastModifiedDate;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UserDto userDto)) return false;
        return id != null && Objects.equals(id, userDto.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id = " + id + ", " +
                "userName = " + userName + ", " +
                "firstName = " + firstName + ", " +
                "lastName = " + lastName + ", " +
                "favoriteCarBrand = " + favoriteCarBrand + ", " +
                "createdDate = " + createdDate + ", " +
                "lastModifiedDate = " + lastModifiedDate + ")";
    }
}