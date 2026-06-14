package com.antidev.be.properties;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@ConfigurationProperties(prefix = "community.media")
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CommunityMediaProperties {
    String storagePath = "uploads/community/posts";
    int maxFilesPerPost = 10;
    long imageMaxSizeMb = 10;
    long videoMaxSizeMb = 100;
    List<String> allowedImageTypes = new ArrayList<>(List.of("image/jpeg", "image/png", "image/webp"));
    List<String> allowedVideoTypes = new ArrayList<>(List.of("video/mp4", "video/webm", "video/quicktime"));
}
