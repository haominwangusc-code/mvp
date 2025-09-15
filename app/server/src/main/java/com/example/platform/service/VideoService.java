package com.example.platform.service;

import com.example.platform.entity.Video;
import com.example.platform.entity.User;
import com.example.platform.repository.VideoRepository;
import com.example.platform.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * 视频服务
 */
@Service
@Transactional
public class VideoService {

    private static final Logger logger = LoggerFactory.getLogger(VideoService.class);

    @Autowired
    private VideoRepository videoRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * 获取已发布的视频列表（分页）
     */
    @Transactional(readOnly = true)
    public Page<Video> getPublishedVideos(int page, int size, boolean paidOnly) {
        Pageable pageable = PageRequest.of(page, size);
        
        if (paidOnly) {
            return videoRepository.findPublishedPaidVideos(pageable);
        } else {
            return videoRepository.findPublishedVideos(pageable);
        }
    }

    /**
     * 获取免费视频列表
     */
    @Transactional(readOnly = true)
    public Page<Video> getFreeVideos(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return videoRepository.findPublishedFreeVideos(pageable);
    }

    /**
     * 根据ID获取视频详情
     */
    @Transactional(readOnly = true)
    public Optional<Video> getVideoById(Long id) {
        return videoRepository.findById(id);
    }

    /**
     * 根据slug获取视频详情
     */
    @Transactional(readOnly = true)
    public Optional<Video> getVideoBySlug(String slug) {
        return videoRepository.findBySlug(slug);
    }

    /**
     * 检查用户是否可以访问视频
     */
    @Transactional(readOnly = true)
    public boolean canUserAccessVideo(Video video, User user) {
        return video.canUserAccessFullContent(user);
    }

    /**
     * 搜索视频
     */
    @Transactional(readOnly = true)
    public Page<Video> searchVideos(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        
        if (keyword == null || keyword.trim().isEmpty()) {
            return videoRepository.findPublishedVideos(pageable);
        }
        
        return videoRepository.searchByKeyword(keyword.trim(), pageable);
    }

    /**
     * 根据标签获取视频
     */
    @Transactional(readOnly = true)
    public Page<Video> getVideosByTag(String tag, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return videoRepository.findByTag(tag, pageable);
    }

    /**
     * 获取作者的视频
     */
    @Transactional(readOnly = true)
    public Page<Video> getVideosByAuthor(Long authorId, int page, int size, boolean publishedOnly) {
        Pageable pageable = PageRequest.of(page, size);
        
        if (publishedOnly) {
            return videoRepository.findPublishedByAuthor(authorId, pageable);
        } else {
            return videoRepository.findByAuthorId(authorId, pageable);
        }
    }

    /**
     * 获取最新视频
     */
    @Transactional(readOnly = true)
    public List<Video> getLatestVideos(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return videoRepository.findLatestPublished(pageable);
    }

    /**
     * 获取热门视频
     */
    @Transactional(readOnly = true)
    public List<Video> getTrendingVideos(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return videoRepository.findTrendingVideos(pageable);
    }

    /**
     * 获取推荐视频
     */
    @Transactional(readOnly = true)
    public List<Video> getRecommendedVideos(Long excludeVideoId, int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return videoRepository.findRecommendedVideos(excludeVideoId, pageable);
    }

    /**
     * 创建视频
     */
    public Video createVideo(CreateVideoRequest request, Long authorId) {
        try {
            // 获取作者
            User author = userRepository.findById(authorId)
                    .orElseThrow(() -> new VideoException("作者不存在"));

            // 检查作者权限
            if (!author.isCreator() && !author.isAdmin()) {
                throw new VideoException("没有创建视频的权限");
            }

            // 生成唯一的slug
            String slug = generateUniqueSlug(request.getTitle());

            // 创建视频
            Video video = new Video();
            video.setTitle(request.getTitle());
            video.setSlug(slug);
            video.setDescription(request.getDescription());
            video.setVodFileId(request.getVideoProviderId());
            video.setThumbnailUrl(request.getThumbnailUrl());
            video.setDurationSec(request.getDuration());
            video.setIsPaid(request.getIsPaid());
            video.setAuthor(author);
            video.setStatus(Video.Status.DRAFT);
            // Note: Tags functionality not implemented in Video entity yet
            video.setCreatedAt(Instant.now());
            video.setUpdatedAt(Instant.now());

            video = videoRepository.save(video);

            logger.info("Video created: {} by user {}", video.getId(), authorId);
            return video;

        } catch (VideoException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Error creating video", e);
            throw new RuntimeException("创建视频失败");
        }
    }

    /**
     * 更新视频
     */
    public Video updateVideo(Long videoId, UpdateVideoRequest request, Long userId) {
        try {
            Video video = videoRepository.findById(videoId)
                    .orElseThrow(() -> new VideoException("视频不存在"));

            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new VideoException("用户不存在"));

            // 检查权限
            if (!video.getAuthor().getId().equals(userId) && !user.isAdmin()) {
                throw new VideoException("没有编辑此视频的权限");
            }

            // 更新字段
            if (request.getTitle() != null) {
                video.setTitle(request.getTitle());
                // 如果标题改变，重新生成slug
                if (!video.getTitle().equals(request.getTitle())) {
                    String newSlug = generateUniqueSlug(request.getTitle());
                    video.setSlug(newSlug);
                }
            }
            
            if (request.getDescription() != null) {
                video.setDescription(request.getDescription());
            }
            
            if (request.getThumbnailUrl() != null) {
                video.setThumbnailUrl(request.getThumbnailUrl());
            }
            
            if (request.getVideoProviderId() != null) {
                video.setVodFileId(request.getVideoProviderId());
            }
            
            if (request.getDuration() != null) {
                video.setDurationSec(request.getDuration());
            }
            
            if (request.getIsPaid() != null) {
                video.setIsPaid(request.getIsPaid());
            }
            
            // Note: Tags functionality not implemented in Video entity yet

            video.setUpdatedAt(Instant.now());

            video = videoRepository.save(video);

            logger.info("Video updated: {} by user {}", videoId, userId);
            return video;

        } catch (VideoException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Error updating video: {}", videoId, e);
            throw new RuntimeException("更新视频失败");
        }
    }

    /**
     * 发布视频
     */
    public Video publishVideo(Long videoId, Long userId) {
        try {
            Video video = videoRepository.findById(videoId)
                    .orElseThrow(() -> new VideoException("视频不存在"));

            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new VideoException("用户不存在"));

            // 检查权限
            if (!video.getAuthor().getId().equals(userId) && !user.isAdmin()) {
                throw new VideoException("没有发布此视频的权限");
            }

            // 检查视频状态
            if (video.getStatus() == Video.Status.PUBLISHED) {
                throw new VideoException("视频已经发布");
            }

            video.setStatus(Video.Status.PUBLISHED);
            video.setPublishedAt(Instant.now());
            video.setUpdatedAt(Instant.now());

            video = videoRepository.save(video);

            logger.info("Video published: {} by user {}", videoId, userId);
            return video;

        } catch (VideoException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Error publishing video: {}", videoId, e);
            throw new RuntimeException("发布视频失败");
        }
    }

    /**
     * 取消发布视频
     */
    public Video unpublishVideo(Long videoId, Long userId) {
        try {
            Video video = videoRepository.findById(videoId)
                    .orElseThrow(() -> new VideoException("视频不存在"));

            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new VideoException("用户不存在"));

            // 检查权限
            if (!video.getAuthor().getId().equals(userId) && !user.isAdmin()) {
                throw new VideoException("没有操作此视频的权限");
            }

            video.setStatus(Video.Status.DRAFT);
            video.setPublishedAt(null);
            video.setUpdatedAt(Instant.now());

            video = videoRepository.save(video);

            logger.info("Video unpublished: {} by user {}", videoId, userId);
            return video;

        } catch (VideoException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Error unpublishing video: {}", videoId, e);
            throw new RuntimeException("取消发布视频失败");
        }
    }

    /**
     * 删除视频
     */
    public void deleteVideo(Long videoId, Long userId) {
        try {
            Video video = videoRepository.findById(videoId)
                    .orElseThrow(() -> new VideoException("视频不存在"));

            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new VideoException("用户不存在"));

            // 检查权限
            if (!video.getAuthor().getId().equals(userId) && !user.isAdmin()) {
                throw new VideoException("没有删除此视频的权限");
            }

            videoRepository.delete(video);

            logger.info("Video deleted: {} by user {}", videoId, userId);

        } catch (VideoException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Error deleting video: {}", videoId, e);
            throw new RuntimeException("删除视频失败");
        }
    }

    /**
     * 增加视频观看次数
     */
    @Transactional
    public void incrementViewCount(Long videoId) {
        try {
            videoRepository.incrementViewCount(videoId);
            logger.debug("Incremented view count for video: {}", videoId);
        } catch (Exception e) {
            logger.error("Error incrementing view count for video: {}", videoId, e);
            // 不抛异常，观看次数更新失败不应该影响用户体验
        }
    }

    // 辅助方法

    /**
     * 生成唯一的slug
     */
    private String generateUniqueSlug(String title) {
        String baseSlug = title.toLowerCase()
                .replaceAll("[^a-z0-9\u4e00-\u9fa5]+", "-")
                .replaceAll("^-+|-+$", "")
                .substring(0, Math.min(title.length(), 50));

        String slug = baseSlug;
        int counter = 1;

        while (videoRepository.existsBySlug(slug)) {
            slug = baseSlug + "-" + counter;
            counter++;
        }

        return slug;
    }

    // 请求DTO类
    public static class CreateVideoRequest {
        private String title;
        private String description;
        private String videoUrl;
        private String thumbnailUrl;
        private String videoProvider;
        private String videoProviderId;
        private Integer duration;
        private Boolean isPaid;
        private String tags;

        // Getters and Setters
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getVideoUrl() { return videoUrl; }
        public void setVideoUrl(String videoUrl) { this.videoUrl = videoUrl; }
        public String getThumbnailUrl() { return thumbnailUrl; }
        public void setThumbnailUrl(String thumbnailUrl) { this.thumbnailUrl = thumbnailUrl; }
        public String getVideoProvider() { return videoProvider; }
        public void setVideoProvider(String videoProvider) { this.videoProvider = videoProvider; }
        public String getVideoProviderId() { return videoProviderId; }
        public void setVideoProviderId(String videoProviderId) { this.videoProviderId = videoProviderId; }
        public Integer getDuration() { return duration; }
        public void setDuration(Integer duration) { this.duration = duration; }
        public Boolean getIsPaid() { return isPaid; }
        public void setIsPaid(Boolean isPaid) { this.isPaid = isPaid; }
        public String getTags() { return tags; }
        public void setTags(String tags) { this.tags = tags; }
    }

    public static class UpdateVideoRequest {
        private String title;
        private String description;
        private String videoUrl;
        private String thumbnailUrl;
        private String videoProvider;
        private String videoProviderId;
        private Integer duration;
        private Boolean isPaid;
        private String tags;

        // Getters and Setters
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getVideoUrl() { return videoUrl; }
        public void setVideoUrl(String videoUrl) { this.videoUrl = videoUrl; }
        public String getThumbnailUrl() { return thumbnailUrl; }
        public void setThumbnailUrl(String thumbnailUrl) { this.thumbnailUrl = thumbnailUrl; }
        public String getVideoProvider() { return videoProvider; }
        public void setVideoProvider(String videoProvider) { this.videoProvider = videoProvider; }
        public String getVideoProviderId() { return videoProviderId; }
        public void setVideoProviderId(String videoProviderId) { this.videoProviderId = videoProviderId; }
        public Integer getDuration() { return duration; }
        public void setDuration(Integer duration) { this.duration = duration; }
        public Boolean getIsPaid() { return isPaid; }
        public void setIsPaid(Boolean isPaid) { this.isPaid = isPaid; }
        public String getTags() { return tags; }
        public void setTags(String tags) { this.tags = tags; }
    }

    // 异常类
    public static class VideoException extends RuntimeException {
        public VideoException(String message) {
            super(message);
        }
    }
}