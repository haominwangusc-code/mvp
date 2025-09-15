-- 创建文章表
CREATE TABLE articles (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    slug VARCHAR(255) UNIQUE NOT NULL,
    content_json JSONB,
    cover_image_url VARCHAR(500),
    is_paid BOOLEAN NOT NULL DEFAULT false,
    author_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'published',
    published_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    tags TEXT[]
);

-- 添加外键约束
ALTER TABLE articles ADD CONSTRAINT fk_articles_author 
    FOREIGN KEY (author_id) REFERENCES users(id) ON DELETE CASCADE;

-- 添加状态约束
ALTER TABLE articles ADD CONSTRAINT articles_status_check 
    CHECK (status IN ('draft', 'published'));

-- 创建索引
CREATE INDEX idx_articles_slug ON articles(slug);
CREATE INDEX idx_articles_author_id ON articles(author_id);
CREATE INDEX idx_articles_status ON articles(status);
CREATE INDEX idx_articles_is_paid ON articles(is_paid);
CREATE INDEX idx_articles_published_at ON articles(published_at) WHERE published_at IS NOT NULL;
CREATE INDEX idx_articles_created_at ON articles(created_at);
CREATE INDEX idx_articles_tags ON articles USING GIN(tags) WHERE tags IS NOT NULL;

-- 创建全文搜索索引
CREATE INDEX idx_articles_title_fts ON articles USING GIN(to_tsvector('english', title));
CREATE INDEX idx_articles_content_fts ON articles USING GIN(to_tsvector('english', content_json::text)) WHERE content_json IS NOT NULL;

-- 为文章表创建更新时间触发器
CREATE TRIGGER update_articles_updated_at 
    BEFORE UPDATE ON articles 
    FOR EACH ROW 
    EXECUTE FUNCTION update_updated_at_column();

-- 创建发布时间自动设置触发器
CREATE OR REPLACE FUNCTION set_published_at()
RETURNS TRIGGER AS $$
BEGIN
    -- 如果状态从非published变为published，且published_at为空，则设置发布时间
    IF NEW.status = 'published' AND (OLD.status != 'published' OR OLD.status IS NULL) AND NEW.published_at IS NULL THEN
        NEW.published_at = CURRENT_TIMESTAMP;
    END IF;
    
    -- 如果状态从published变为非published，则清空发布时间
    IF NEW.status != 'published' AND OLD.status = 'published' THEN
        NEW.published_at = NULL;
    END IF;
    
    RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER set_articles_published_at 
    BEFORE UPDATE ON articles 
    FOR EACH ROW 
    EXECUTE FUNCTION set_published_at();