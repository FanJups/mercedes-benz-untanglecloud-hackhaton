package hq.untanglethecloud.maybachteam.service;

import hq.untanglethecloud.maybachteam.core.ImageAWS3Dto;
import hq.untanglethecloud.maybachteam.entity.Post;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ImageAWS3Service {
    List<ImageAWS3Dto> uploadImages(List<MultipartFile> files, Post savedPost);
}