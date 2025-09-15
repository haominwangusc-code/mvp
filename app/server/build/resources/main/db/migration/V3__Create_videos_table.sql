-- 创建视频表
CREATE TABLE videos (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    slug VARCHAR(255) UNIQUE NOT NULL,
    description TEXT,
    is_paid BOOLEAN NOT NULL DEFAULT false,
    author_id BIGINT,
    status VARCHAR(20) NOT NULL DEFAULT 'published',
    vod_file_id VARCHAR(255),
    duration_sec INTEGER,
    thumbnail_url VARCHAR(500),
    demo_playback_url VARCHAR(500),
    published_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 添加外键约束
ALTER TABLE videos ADD CONSTRAINT fk_videos_author 
    FOREIGN KEY (author_id) REFERENCES users(id) ON DELETE SET NULL;

-- 添加状态约束
ALTER TABLE videos ADD CONSTRAINT videos_status_check 
    CHECK (status IN ('draft', 'published'));

-- 添加时长约束
ALTER TABLE videos ADD CONSTRAINT videos_duration_check 
    CHECK (duration_sec IS NULL OR duration_sec > 0);

-- 创建索引
CREATE INDEX idx_videos_slug ON videos(slug);
CREATE INDEX idx_videos_author_id ON videos(author_id) WHERE author_id IS NOT NULL;
CREATE INDEX idx_videos_status ON videos(status);
CREATE INDEX idx_videos_is_paid ON videos(is_paid);
CREATE INDEX idx_videos_published_at ON videos(published_at) WHERE published_at IS NOT NULL;
CREATE INDEX idx_videos_created_at ON videos(created_at);
CREATE INDEX idx_videos_vod_file_id ON videos(vod_file_id) WHERE vod_file_id IS NOT NULL;

-- 创建全文搜索索引
CREATE INDEX idx_videos_title_fts ON videos USING GIN(to_tsvector('english', title));
CREATE INDEX idx_videos_description_fts ON videos USING GIN(to_tsvector('english', description)) WHERE description IS NOT NULL;

-- 为视频表创建更新时间触发器
CREATE TRIGGER update_videos_updated_at 
    BEFORE UPDATE ON videos 
    FOR EACH ROW 
    EXECUTE FUNCTION update_updated_at_column();

-- 为视频表创建发布时间触发器
CREATE TRIGGER set_videos_published_at 
    BEFORE UPDATE ON videos 
    FOR EACH ROW 
    EXECUTE FUNCTION set_published_at();