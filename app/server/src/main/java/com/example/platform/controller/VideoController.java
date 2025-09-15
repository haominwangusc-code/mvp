package com.example.platform.controller;

import com.example.platform.entity.Video;
import com.example.platform.entity.User;
import com.example.platform.service.VideoService;
import com.example.platform.service.AuthService;
import com.example.platform.security.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 视频控制器
 */
@RestController
@RequestMapping("/api/videos")
@CrossOrigin(origins = "*")
public class VideoController {

    private static final Logger logger = LoggerFactory.getLogger(VideoController.class);

    @Autowired
    private VideoService videoService;

    @Autowired
    private AuthService authService;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 获取视频列表
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getVideos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "false") boolean paidOnly) {
        
        try {
            Page<Video> videos = videoService.getPublishedVideos(page, size, paidOnly);
            
            Map<String, Object> response = new HashMap<>();
            response.put("videos", videos.getContent());
            response.put("currentPage", videos.getNumber());
            response.put("totalItems", videos.getTotalElements());
            response.put("totalPages", videos.getTotalPages());
            response.put("hasNext", videos.hasNext());
            response.put("hasPrevious", videos.hasPrevious());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error getting videos", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "获取视频列表失败");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * 获取免费视频列表
     */
    @GetMapping("/free")
    public ResponseEntity<Map<String, Object>> getFreeVideos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        try {
            Page<Video> videos = videoService.getFreeVideos(page, size);
            
            Map<String, Object> response = new HashMap<>();
            response.put("videos", videos.getContent());
            response.put("currentPage", videos.getNumber());
            response.put("totalItems", videos.getTotalElements());
            response.put("totalPages", videos.getTotalPages());
            response.put("hasNext", videos.hasNext());
            response.put("hasPrevious", videos.hasPrevious());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error getting free videos", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "获取免费视频列表失败");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * 根据ID获取视频详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getVideoById(
            @PathVariable Long id,
            HttpServletRequest request) {
        
        try {
            Optional<Video> videoOpt = videoService.getVideoById(id);
            
            if (videoOpt.isEmpty()) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("error", "视频不存在");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
            }
            
            Video video = videoOpt.get();
            
            // 增加观看次数
            videoService.incrementViewCount(id);
            
            // 检查用户访问权限
            String token = extractJwtFromRequest(request);
            User currentUser = null;
            if (token != null) {
                try {
                    String userId = jwtUtil.extractUsername(token);
                    if (userId != null) {
                        currentUser = authService.getCurrentUser(userId);
                    }
                } catch (Exception e) {
                    logger.debug("Invalid token for video access", e);
                }
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("video", video);
            response.put("canAccess", videoService.canUserAccessVideo(video, currentUser));
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error getting video by id: {}", id, e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "获取视频详情失败");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * 根据slug获取视频详情
     */
    @GetMapping("/slug/{slug}")
    public ResponseEntity<Map<String, Object>> getVideoBySlug(
            @PathVariable String slug,
            HttpServletRequest request) {
        
        try {
            Optional<Video> videoOpt = videoService.getVideoBySlug(slug);
            
            if (videoOpt.isEmpty()) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("error", "视频不存在");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
            }
            
            Video video = videoOpt.get();
            
            // 增加观看次数
            videoService.incrementViewCount(video.getId());
            
            // 检查用户访问权限
            String token = extractJwtFromRequest(request);
            User currentUser = null;
            if (token != null) {
                try {
                    String userId = jwtUtil.extractUsername(token);
                    if (userId != null) {
                        currentUser = authService.getCurrentUser(userId);
                    }
                } catch (Exception e) {
                    logger.debug("Invalid token for video access", e);
                }
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("video", video);
            response.put("canAccess", videoService.canUserAccessVideo(video, currentUser));
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error getting video by slug: {}", slug, e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "获取视频详情失败");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * 搜索视频
     */
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchVideos(
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        try {
            Page<Video> videos = videoService.searchVideos(q, page, size);
            
            Map<String, Object> response = new HashMap<>();
            response.put("videos", videos.getContent());
            response.put("currentPage", videos.getNumber());
            response.put("totalItems", videos.getTotalElements());
            response.put("totalPages", videos.getTotalPages());
            response.put("hasNext", videos.hasNext());
            response.put("hasPrevious", videos.hasPrevious());
            response.put("query", q);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error searching videos with query: {}", q, e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "搜索视频失败");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * 根据标签获取视频
     */
    @GetMapping("/tag/{tag}")
    public ResponseEntity<Map<String, Object>> getVideosByTag(
            @PathVariable String tag,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        try {
            Page<Video> videos = videoService.getVideosByTag(tag, page, size);
            
            Map<String, Object> response = new HashMap<>();
            response.put("videos", videos.getContent());
            response.put("currentPage", videos.getNumber());
            response.put("totalItems", videos.getTotalElements());
            response.put("totalPages", videos.getTotalPages());
            response.put("hasNext", videos.hasNext());
            response.put("hasPrevious", videos.hasPrevious());
            response.put("tag", tag);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error getting videos by tag: {}", tag, e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "获取标签视频失败");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * 获取作者的视频
     */
    @GetMapping("/author/{authorId}")
    public ResponseEntity<Map<String, Object>> getVideosByAuthor(
            @PathVariable Long authorId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "true") boolean publishedOnly) {
        
        try {
            Page<Video> videos = videoService.getVideosByAuthor(authorId, page, size, publishedOnly);
            
            Map<String, Object> response = new HashMap<>();
            response.put("videos", videos.getContent());
            response.put("currentPage", videos.getNumber());
            response.put("totalItems", videos.getTotalElements());
            response.put("totalPages", videos.getTotalPages());
            response.put("hasNext", videos.hasNext());
            response.put("hasPrevious", videos.hasPrevious());
            response.put("authorId", authorId);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error getting videos by author: {}", authorId, e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "获取作者视频失败");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * 获取最新视频
     */
    @GetMapping("/latest")
    public ResponseEntity<Map<String, Object>> getLatestVideos(
            @RequestParam(defaultValue = "5") int limit) {
        
        try {
            List<Video> videos = videoService.getLatestVideos(limit);
            
            Map<String, Object> response = new HashMap<>();
            response.put("videos", videos);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error getting latest videos", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "获取最新视频失败");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * 获取热门视频
     */
    @GetMapping("/trending")
    public ResponseEntity<Map<String, Object>> getTrendingVideos(
            @RequestParam(defaultValue = "5") int limit) {
        
        try {
            List<Video> videos = videoService.getTrendingVideos(limit);
            
            Map<String, Object> response = new HashMap<>();
            response.put("videos", videos);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error getting trending videos", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "获取热门视频失败");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * 获取推荐视频
     */
    @GetMapping("/{id}/recommended")
    public ResponseEntity<Map<String, Object>> getRecommendedVideos(
            @PathVariable Long id,
            @RequestParam(defaultValue = "5") int limit) {
        
        try {
            List<Video> videos = videoService.getRecommendedVideos(id, limit);
            
            Map<String, Object> response = new HashMap<>();
            response.put("videos", videos);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error getting recommended videos for video: {}", id, e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "获取推荐视频失败");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * 创建视频
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> createVideo(
            @RequestBody VideoService.CreateVideoRequest request,
            HttpServletRequest httpRequest) {
        
        try {
            String token = extractJwtFromRequest(httpRequest);
            if (token == null) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("error", "需要登录");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
            }
            
            String userId = jwtUtil.extractUsername(token);
            if (userId == null) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("error", "无效的令牌");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
            }
            
            Video video = videoService.createVideo(request, Long.parseLong(userId));
            
            Map<String, Object> response = new HashMap<>();
            response.put("video", video);
            response.put("message", "视频创建成功");
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
            
        } catch (VideoService.VideoException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        } catch (Exception e) {
            logger.error("Error creating video", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "创建视频失败");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * 更新视频
     */
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateVideo(
            @PathVariable Long id,
            @RequestBody VideoService.UpdateVideoRequest request,
            HttpServletRequest httpRequest) {
        
        try {
            String token = extractJwtFromRequest(httpRequest);
            if (token == null) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("error", "需要登录");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
            }
            
            String userId = jwtUtil.extractUsername(token);
            if (userId == null) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("error", "无效的令牌");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
            }
            
            Video video = videoService.updateVideo(id, request, Long.parseLong(userId));
            
            Map<String, Object> response = new HashMap<>();
            response.put("video", video);
            response.put("message", "视频更新成功");
            
            return ResponseEntity.ok(response);
            
        } catch (VideoService.VideoException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        } catch (Exception e) {
            logger.error("Error updating video: {}", id, e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "更新视频失败");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * 发布视频
     */
    @PostMapping("/{id}/publish")
    public ResponseEntity<Map<String, Object>> publishVideo(
            @PathVariable Long id,
            HttpServletRequest request) {
        
        try {
            String token = extractJwtFromRequest(request);
            if (token == null) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("error", "需要登录");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
            }
            
            String userId = jwtUtil.extractUsername(token);
            if (userId == null) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("error", "无效的令牌");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
            }
            
            Video video = videoService.publishVideo(id, Long.parseLong(userId));
            
            Map<String, Object> response = new HashMap<>();
            response.put("video", video);
            response.put("message", "视频发布成功");
            
            return ResponseEntity.ok(response);
            
        } catch (VideoService.VideoException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        } catch (Exception e) {
            logger.error("Error publishing video: {}", id, e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "发布视频失败");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * 取消发布视频
     */
    @PostMapping("/{id}/unpublish")
    public ResponseEntity<Map<String, Object>> unpublishVideo(
            @PathVariable Long id,
            HttpServletRequest request) {
        
        try {
            String token = extractJwtFromRequest(request);
            if (token == null) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("error", "需要登录");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
            }
            
            String userId = jwtUtil.extractUsername(token);
            if (userId == null) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("error", "无效的令牌");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
            }
            
            Video video = videoService.unpublishVideo(id, Long.parseLong(userId));
            
            Map<String, Object> response = new HashMap<>();
            response.put("video", video);
            response.put("message", "视频取消发布成功");
            
            return ResponseEntity.ok(response);
            
        } catch (VideoService.VideoException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        } catch (Exception e) {
            logger.error("Error unpublishing video: {}", id, e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "取消发布视频失败");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * 删除视频
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteVideo(
            @PathVariable Long id,
            HttpServletRequest request) {
        
        try {
            String token = extractJwtFromRequest(request);
            if (token == null) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("error", "需要登录");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
            }
            
            String userId = jwtUtil.extractUsername(token);
            if (userId == null) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("error", "无效的令牌");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
            }
            
            videoService.deleteVideo(id, Long.parseLong(userId));
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "视频删除成功");
            
            return ResponseEntity.ok(response);
            
        } catch (VideoService.VideoException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        } catch (Exception e) {
            logger.error("Error deleting video: {}", id, e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "删除视频失败");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    // 辅助方法

    /**
     * 从请求中提取JWT令牌
     */
    private String extractJwtFromRequest(HttpServletRequest request) {
        // 优先从Cookie中获取
        String token = extractJwtFromCookie(request);
        if (token != null) {
            return token;
        }
        
        // 从Authorization头获取
        return extractJwtFromHeader(request);
    }

    /**
     * 从Cookie中提取JWT令牌
     */
    private String extractJwtFromCookie(HttpServletRequest request) {
        if (request.getCookies() != null) {
            for (var cookie : request.getCookies()) {
                if ("accessToken".equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }
        return null;
    }

    /**
     * 从Authorization头中提取JWT令牌
     */
    private String extractJwtFromHeader(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}