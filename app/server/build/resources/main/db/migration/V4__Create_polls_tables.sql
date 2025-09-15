-- 创建投票表
CREATE TABLE polls (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    created_by BIGINT NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    closed_at TIMESTAMP WITH TIME ZONE
);

-- 创建投票选项表
CREATE TABLE poll_options (
    id BIGSERIAL PRIMARY KEY,
    poll_id BIGINT NOT NULL,
    label VARCHAR(255) NOT NULL,
    ord INTEGER NOT NULL DEFAULT 0
);

-- 创建投票记录表
CREATE TABLE votes (
    id BIGSERIAL PRIMARY KEY,
    poll_id BIGINT NOT NULL,
    option_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 添加外键约束
ALTER TABLE polls ADD CONSTRAINT fk_polls_created_by 
    FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE CASCADE;

ALTER TABLE poll_options ADD CONSTRAINT fk_poll_options_poll 
    FOREIGN KEY (poll_id) REFERENCES polls(id) ON DELETE CASCADE;

ALTER TABLE votes ADD CONSTRAINT fk_votes_poll 
    FOREIGN KEY (poll_id) REFERENCES polls(id) ON DELETE CASCADE;

ALTER TABLE votes ADD CONSTRAINT fk_votes_option 
    FOREIGN KEY (option_id) REFERENCES poll_options(id) ON DELETE CASCADE;

ALTER TABLE votes ADD CONSTRAINT fk_votes_user 
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE;

-- 添加唯一约束（防止重复投票）
ALTER TABLE votes ADD CONSTRAINT uk_votes_poll_user 
    UNIQUE (poll_id, user_id);

-- 添加投票选项顺序唯一约束
ALTER TABLE poll_options ADD CONSTRAINT uk_poll_options_poll_ord 
    UNIQUE (poll_id, ord);

-- 创建索引
-- 投票表索引
CREATE INDEX idx_polls_created_by ON polls(created_by);
CREATE INDEX idx_polls_is_active ON polls(is_active);
CREATE INDEX idx_polls_created_at ON polls(created_at);
CREATE INDEX idx_polls_closed_at ON polls(closed_at) WHERE closed_at IS NOT NULL;

-- 投票选项表索引
CREATE INDEX idx_poll_options_poll_id ON poll_options(poll_id);
CREATE INDEX idx_poll_options_ord ON poll_options(poll_id, ord);

-- 投票记录表索引
CREATE INDEX idx_votes_poll_id ON votes(poll_id);
CREATE INDEX idx_votes_option_id ON votes(option_id);
CREATE INDEX idx_votes_user_id ON votes(user_id);
CREATE INDEX idx_votes_created_at ON votes(created_at);

-- 创建全文搜索索引
CREATE INDEX idx_polls_title_fts ON polls USING GIN(to_tsvector('english', title));
CREATE INDEX idx_polls_description_fts ON polls USING GIN(to_tsvector('english', description)) WHERE description IS NOT NULL;

-- 创建投票统计视图
CREATE VIEW poll_statistics AS
SELECT 
    p.id as poll_id,
    p.title,
    p.description,
    p.is_active,
    p.created_at,
    p.closed_at,
    COUNT(DISTINCT v.user_id) as total_votes,
    CASE 
        WHEN p.is_active AND (p.closed_at IS NULL OR p.closed_at > CURRENT_TIMESTAMP) THEN true
        ELSE false
    END as can_vote
FROM polls p
LEFT JOIN votes v ON p.id = v.poll_id
GROUP BY p.id, p.title, p.description, p.is_active, p.created_at, p.closed_at;

-- 创建投票选项统计视图
CREATE VIEW poll_option_statistics AS
SELECT 
    po.id as option_id,
    po.poll_id,
    po.label,
    po.ord,
    COUNT(v.id) as vote_count,
    ROUND(
        CASE 
            WHEN COALESCE(total_votes.count, 0) > 0 THEN 
                (COUNT(v.id)::DECIMAL / total_votes.count) * 100
            ELSE 0
        END, 2
    ) as percentage
FROM poll_options po
LEFT JOIN votes v ON po.id = v.option_id
LEFT JOIN (
    SELECT po2.poll_id, COUNT(v2.id) as count
    FROM poll_options po2
    LEFT JOIN votes v2 ON po2.id = v2.option_id
    GROUP BY po2.poll_id
) total_votes ON po.poll_id = total_votes.poll_id
GROUP BY po.id, po.poll_id, po.label, po.ord, total_votes.count
ORDER BY po.poll_id, po.ord;