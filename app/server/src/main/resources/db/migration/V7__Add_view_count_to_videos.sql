-- 添加视频观看次数字段
ALTER TABLE videos ADD COLUMN view_count BIGINT NOT NULL DEFAULT 0;