package hq.untanglethecloud.maybachteam.service;

import com.amazonaws.AmazonServiceException;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.ObjectMetadata;
import com.amazonaws.services.s3.model.S3Object;
import com.amazonaws.services.s3.model.S3ObjectInputStream;
import com.amazonaws.util.IOUtils;
import hq.untanglethecloud.maybachteam.core.ImageAWS3Dto;
import hq.untanglethecloud.maybachteam.entity.ImageAWS3;
import hq.untanglethecloud.maybachteam.entity.Post;
import hq.untanglethecloud.maybachteam.exception.EmptyImageException;
import hq.untanglethecloud.maybachteam.exception.EmptyImagesListException;
import hq.untanglethecloud.maybachteam.exception.FileNotRepresentingImageException;
import hq.untanglethecloud.maybachteam.exception.ImageSizeOutOfBoundsException;
import hq.untanglethecloud.maybachteam.exception.ImagesListSizeOutOfBoundsException;
import hq.untanglethecloud.maybachteam.mapper.ImageAWS3Mapper;
import hq.untanglethecloud.maybachteam.repository.ImageAWS3Repository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.apache.http.entity.ContentType.IMAGE_BMP;
import static org.apache.http.entity.ContentType.IMAGE_GIF;
import static org.apache.http.entity.ContentType.IMAGE_JPEG;
import static org.apache.http.entity.ContentType.IMAGE_PNG;
import static org.apache.http.entity.ContentType.IMAGE_SVG;
import static org.apache.http.entity.ContentType.IMAGE_TIFF;
import static org.apache.http.entity.ContentType.IMAGE_WEBP;

@Service
@RequiredArgsConstructor
public class ImageAWS3ServiceImpl implements ImageAWS3Service {
    private static final String BUCKET_NAME = "maybachteam";
    private final AmazonS3 s3;
    private final ImageAWS3Repository imageAWS3Repository;
    private final ImageAWS3Mapper imageAWS3Mapper;

    @Transactional
    @Override
    public List<ImageAWS3Dto> uploadImages(List<MultipartFile> images, Post savedPost) {
        if (images.isEmpty()) {
            throw new EmptyImagesListException("Please, add at least one image");
        }
        if (images.size() > 10)
            throw new ImagesListSizeOutOfBoundsException("10 images maximum allowed");

        for (MultipartFile image : images) {
            if (image.isEmpty()) {
                throw new EmptyImageException("Cannot upload empty image");
            }
            if (!Arrays.asList(IMAGE_BMP.getMimeType(),
                    IMAGE_GIF.getMimeType(),
                    IMAGE_JPEG.getMimeType(),
                    IMAGE_PNG.getMimeType(),
                    IMAGE_SVG.getMimeType(),
                    IMAGE_TIFF.getMimeType(),
                    IMAGE_WEBP.getMimeType()).contains(image.getContentType())) {
                throw new FileNotRepresentingImageException("FIle '" + image.getOriginalFilename() + "' is not an image");
            }
            if (image.getSize() > 5 * 1024 * 1024) {
                throw new ImageSizeOutOfBoundsException("max size 5MB exceeded");
            }
        }

        List<ImageAWS3Dto> imageAWS3Dtos = new ArrayList<>();
        images.forEach(image -> {
            Map<String, String> metadata = new HashMap<>();
            metadata.put("Content-Type", image.getContentType());
            metadata.put("Content-Length", String.valueOf(image.getSize()));
            String imageName = String.format("%s", image.getOriginalFilename());
            String imageNameInsideBucket = String.format("%s-%s", UUID.randomUUID().toString(), image.getOriginalFilename());
            String path = String.format("%s/%s", BUCKET_NAME, "files");

            ImageAWS3 toUpload = ImageAWS3.builder()
                    .name(image.getOriginalFilename())
                    .nameInsideBucket(imageNameInsideBucket)
                    .type(image.getContentType())
                    .bucketName(BUCKET_NAME)
                    .path(path)
                    .createdDate(savedPost.getCreatedDate())
                    .post(savedPost).build();

            ImageAWS3 savedImage = imageAWS3Repository.save(toUpload);
            imageAWS3Dtos.add(imageAWS3Mapper.toDto(savedImage));

            try {
                upload(path, imageNameInsideBucket, Optional.of(metadata), image.getInputStream());
            } catch (IOException e) {
                throw new RuntimeException("Failed to upload due to image inputStream");
            }
        });
        return imageAWS3Dtos;
    }

    private void upload(String path,
                        String fileName,
                        Optional<Map<String, String>> optionalMetaData,
                        InputStream inputStream) {
        ObjectMetadata objectMetadata = new ObjectMetadata();
        optionalMetaData.ifPresent(map -> {
            if (!map.isEmpty()) {
                map.forEach(objectMetadata::addUserMetadata);
            }
        });
        try {
            s3.putObject(path, fileName, inputStream, objectMetadata);
        } catch (AmazonServiceException e) {
            throw new IllegalStateException("Failed to upload image due to AmazonS3", e);
        }
    }

    private byte[] download(String path, String key) {
        try {
            S3Object object = s3.getObject(path, key);
            S3ObjectInputStream objectContent = object.getObjectContent();
            return IOUtils.toByteArray(objectContent);
        } catch (AmazonServiceException | IOException e) {
            throw new IllegalStateException("Failed to download the file", e);
        }
    }
}
