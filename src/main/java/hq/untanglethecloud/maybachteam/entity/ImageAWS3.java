package hq.untanglethecloud.maybachteam.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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
import java.util.Objects;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
public class ImageAWS3 {
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(length = 36, columnDefinition = "varchar(36)", updatable = false, nullable = false)
    private UUID id;
    @NotBlank(message = "Image Name must not be blank")
    @NotEmpty(message = "Image Name must not be empty")
    @Size(message = "Image Name must be between 1 and 255 characters long", min = 1, max = 255)
    @Column(nullable = false)
    private String name;
    @NotBlank(message = "Image Name inside bucket must not be blank")
    @NotEmpty(message = "Image Name inside bucket must not be empty")
    @Size(message = "Image Name inside bucket must be between 1 and 255 characters long", min = 1, max = 255)
    @Column(nullable = false)
    private String nameInsideBucket;
    @NotBlank(message = "Type Name must not be blank")
    @NotEmpty(message = "Type Name must not be empty")
    @Size(message = "Type Name must be between 1 and 255 characters long", min = 1, max = 255)
    @Column(nullable = false)
    private String type;
    @NotBlank(message = "Bucket Name must not be blank")
    @NotEmpty(message = "Bucket Name must not be empty")
    @Size(message = "Bucket Name must be between 1 and 255 characters long", min = 1, max = 255)
    @Column(nullable = false)
    private String bucketName;
    @NotBlank(message = "Image Path must not be blank")
    @NotEmpty(message = "Image Path must not be empty")
    @Size(message = "Image Path must be between 1 and 255 characters long", min = 1, max = 255)
    @Column(nullable = false)
    private String path;
    @NotNull
    @Column(name = "created_date", updatable = false, nullable = false)
    private LocalDateTime createdDate;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_post", nullable = false, updatable = false)
    private Post post;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        ImageAWS3 imageAWS3 = (ImageAWS3) o;
        return id != null && Objects.equals(id, imageAWS3.id);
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