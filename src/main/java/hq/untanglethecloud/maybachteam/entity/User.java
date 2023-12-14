package hq.untanglethecloud.maybachteam.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.Hibernate;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
public class User {
    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.AUTO, generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(length = 36, columnDefinition = "varchar(36)", nullable = false)
    private UUID id;
    @NotBlank(message = "User Name must not be blank")
    @NotEmpty(message = "User Name must not be empty")
    @Size(message = "User Name must be between 1 and 255 characters long", min = 1, max = 255)
    @Column(name = "user_name", unique = true, nullable = false)
    private String userName;
    //@JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    //@Size(max =255)
    //private String pwd;
    @NotBlank(message = "First Name must not be blank")
    @NotEmpty(message = "First Name must not be empty")
    @Size(message = "First Name must be between 1 and 255 characters long", min = 1, max = 255)
    @Column(name = "first_name", nullable = false)
    private String firstName;
    @NotBlank(message = "Last Name must not be blank")
    @NotEmpty(message = "Last Name must not be empty")
    @Size(message = "Last Name must be between 1 and 255 characters long", min = 1, max = 255)
    @Column(name = "last_name", nullable = false)
    private String lastName;
    @NotBlank(message = "Favorite Car Brand must not be blank")
    @NotEmpty(message = "Favorite Car Brand must not be empty")
    @Size(message = "Favorite Car Brand must be between 1 and 255 characters long", min = 1, max = 255)
    @Column(name = "favorite_car_brand", nullable = false)
    private String favoriteCarBrand;
    @NotNull
    @Column(name = "created_date", nullable = false, updatable = false)
    private LocalDateTime createdDate;
    @NotNull
    @Column(name = "last_modified_date", nullable = false)
    private LocalDateTime lastModifiedDate;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "post_like",
            joinColumns = @JoinColumn(name = "fk_user"),
            inverseJoinColumns = @JoinColumn(name = "fk_post"))
    private Set<Post> likedPosts = new LinkedHashSet<>();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        User user = (User) o;
        return id != null && Objects.equals(id, user.id);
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