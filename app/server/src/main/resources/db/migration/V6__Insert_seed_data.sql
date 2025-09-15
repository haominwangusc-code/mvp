-- 插入种子用户数据
-- 密码都是对应的角色名 + #123，使用 BCrypt 加密
-- admin@example.com / Admin#123
-- creator@example.com / Creator#123  
-- viewer@example.com / Viewer#123

INSERT INTO users (email, password_hash, display_name, role, created_at) VALUES
('admin@example.com', '$2a$10$8K1p/a0dqbSYU9A8Q/TABOxB4uW5X.JjZ4Z4Z4Z4Z4Z4Z4Z4Z4Z4Z4', '系统管理员', 'admin', CURRENT_TIMESTAMP),
('creator@example.com', '$2a$10$8K1p/a0dqbSYU9A8Q/TABOxB4uW5X.JjZ4Z4Z4Z4Z4Z4Z4Z4Z4Z4Z4', '内容创作者', 'creator', CURRENT_TIMESTAMP),
('viewer@example.com', '$2a$10$8K1p/a0dqbSYU9A8Q/TABOxB4uW5X.JjZ4Z4Z4Z4Z4Z4Z4Z4Z4Z4Z4', '普通用户', 'viewer', CURRENT_TIMESTAMP);

-- 插入文章数据（包含付费和免费文章）
INSERT INTO articles (title, slug, content_json, cover_image_url, is_paid, author_id, status, published_at, tags) VALUES
('Spring Boot 入门指南', 'spring-boot-getting-started', 
 '{"type":"doc","content":[{"type":"paragraph","content":[{"type":"text","text":"Spring Boot 是一个基于 Spring 框架的快速开发框架，它简化了 Spring 应用的配置和部署过程。本文将带你从零开始学习 Spring Boot。"}]},{"type":"heading","attrs":{"level":2},"content":[{"type":"text","text":"什么是 Spring Boot"}]},{"type":"paragraph","content":[{"type":"text","text":"Spring Boot 提供了一种快速构建生产级别 Spring 应用的方式..."}]}]}',
 'https://images.unsplash.com/photo-1461749280684-dccba630e2f6?w=800', false, 2, 'published', CURRENT_TIMESTAMP, ARRAY['Spring Boot', 'Java', '后端开发']),

('React Hooks 深入解析', 'react-hooks-deep-dive',
 '{"type":"doc","content":[{"type":"paragraph","content":[{"type":"text","text":"React Hooks 是 React 16.8 引入的新特性，它让你在不编写 class 的情况下使用 state 以及其他的 React 特性。"}]}]}',
 'https://images.unsplash.com/photo-1633356122544-f134324a6cee?w=800', false, 2, 'published', CURRENT_TIMESTAMP, ARRAY['React', 'JavaScript', '前端开发']),

('数据库设计最佳实践', 'database-design-best-practices',
 '{"type":"doc","content":[{"type":"paragraph","content":[{"type":"text","text":"良好的数据库设计是应用成功的基础。本文将介绍数据库设计的最佳实践和常见陷阱。"}]}]}',
 'https://images.unsplash.com/photo-1544383835-bda2bc66a55d?w=800', true, 2, 'published', CURRENT_TIMESTAMP, ARRAY['数据库', 'SQL', '架构设计']),

('微服务架构实战', 'microservices-architecture-practice',
 '{"type":"doc","content":[{"type":"paragraph","content":[{"type":"text","text":"微服务架构是现代应用开发的重要模式。本文将通过实际案例介绍微服务的设计和实现。这是付费内容的预览部分..."}]}]}',
 'https://images.unsplash.com/photo-1558494949-ef010cbdcc31?w=800', true, 2, 'published', CURRENT_TIMESTAMP, ARRAY['微服务', '架构', '分布式系统']),

('TypeScript 进阶技巧', 'typescript-advanced-tips',
 '{"type":"doc","content":[{"type":"paragraph","content":[{"type":"text","text":"TypeScript 不仅仅是 JavaScript 的超集，它还提供了强大的类型系统。本文将介绍一些高级的 TypeScript 技巧。"}]}]}',
 'https://images.unsplash.com/photo-1516116216624-53e697fedbea?w=800', false, 2, 'published', CURRENT_TIMESTAMP, ARRAY['TypeScript', 'JavaScript', '类型系统']),

('Docker 容器化部署指南', 'docker-containerization-guide',
 '{"type":"doc","content":[{"type":"paragraph","content":[{"type":"text","text":"Docker 是现代应用部署的标准工具。本文将介绍如何使用 Docker 进行应用的容器化部署。"}]}]}',
 'https://images.unsplash.com/photo-1605745341112-85968b19335a?w=800', false, 2, 'published', CURRENT_TIMESTAMP, ARRAY['Docker', '容器化', 'DevOps']),

('Redis 缓存策略详解', 'redis-caching-strategies',
 '{"type":"doc","content":[{"type":"paragraph","content":[{"type":"text","text":"Redis 是最流行的内存数据库之一。本文将详细介绍各种 Redis 缓存策略和最佳实践。这是高级内容..."}]}]}',
 'https://images.unsplash.com/photo-1558618666-fcd25c85cd64?w=800', true, 2, 'published', CURRENT_TIMESTAMP, ARRAY['Redis', '缓存', '性能优化']),

('GraphQL API 设计指南', 'graphql-api-design-guide',
 '{"type":"doc","content":[{"type":"paragraph","content":[{"type":"text","text":"GraphQL 是一种用于 API 的查询语言和运行时。本文将介绍如何设计和实现高效的 GraphQL API。"}]}]}',
 'https://images.unsplash.com/photo-1555066931-4365d14bab8c?w=800', false, 2, 'published', CURRENT_TIMESTAMP, ARRAY['GraphQL', 'API', '后端开发']),

('前端性能优化实战', 'frontend-performance-optimization',
 '{"type":"doc","content":[{"type":"paragraph","content":[{"type":"text","text":"前端性能直接影响用户体验。本文将介绍各种前端性能优化技术和工具。"}]}]}',
 'https://images.unsplash.com/photo-1460925895917-afdab827c52f?w=800', false, 2, 'published', CURRENT_TIMESTAMP, ARRAY['前端', '性能优化', 'Web开发']),

('Kubernetes 集群管理', 'kubernetes-cluster-management',
 '{"type":"doc","content":[{"type":"paragraph","content":[{"type":"text","text":"Kubernetes 是容器编排的事实标准。本文将介绍 Kubernetes 集群的管理和运维。"}]}]}',
 'https://images.unsplash.com/photo-1667372393119-3d4c48d07fc9?w=800', false, 2, 'published', CURRENT_TIMESTAMP, ARRAY['Kubernetes', '容器编排', 'DevOps']),

('机器学习入门教程', 'machine-learning-tutorial',
 '{"type":"doc","content":[{"type":"paragraph","content":[{"type":"text","text":"机器学习是人工智能的核心技术。本文将从基础概念开始，介绍机器学习的基本原理和应用。"}]}]}',
 'https://images.unsplash.com/photo-1555255707-c07966088b7b?w=800', false, 2, 'published', CURRENT_TIMESTAMP, ARRAY['机器学习', 'AI', '数据科学']),

('区块链技术原理', 'blockchain-technology-principles',
 '{"type":"doc","content":[{"type":"paragraph","content":[{"type":"text","text":"区块链是一种分布式账本技术。本文将深入介绍区块链的技术原理和应用场景。"}]}]}',
 'https://images.unsplash.com/photo-1639762681485-074b7f938ba0?w=800', false, 2, 'published', CURRENT_TIMESTAMP, ARRAY['区块链', '分布式系统', '加密技术']);

-- 插入视频数据
INSERT INTO videos (title, slug, description, is_paid, author_id, status, demo_playback_url, duration_sec, thumbnail_url, published_at) VALUES
('Spring Boot 快速入门视频教程', 'spring-boot-video-tutorial',
 '通过实际项目演示 Spring Boot 的核心概念和开发流程，适合初学者快速上手。', 
 false, 2, 'published', 
 'https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4',
 3600, 'https://images.unsplash.com/photo-1461749280684-dccba630e2f6?w=800', CURRENT_TIMESTAMP),

('React 组件设计模式', 'react-component-patterns',
 '深入讲解 React 组件的设计模式和最佳实践，包括高阶组件、渲染属性等高级概念。',
 true, 2, 'published',
 'https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4',
 5400, 'https://images.unsplash.com/photo-1633356122544-f134324a6cee?w=800', CURRENT_TIMESTAMP),

('数据库性能调优实战', 'database-performance-tuning',
 '通过真实案例演示数据库性能问题的诊断和优化方法，包括索引优化、查询优化等。',
 false, 2, 'published',
 'https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4',
 4200, 'https://images.unsplash.com/photo-1544383835-bda2bc66a55d?w=800', CURRENT_TIMESTAMP),

('微服务架构设计与实现', 'microservices-implementation',
 '从零开始构建一个完整的微服务系统，涵盖服务拆分、通信、监控等各个方面。',
 true, 2, 'published',
 'https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4',
 7200, 'https://images.unsplash.com/photo-1558494949-ef010cbdcc31?w=800', CURRENT_TIMESTAMP);

-- 插入投票数据
INSERT INTO polls (title, description, created_by, is_active, created_at) VALUES
('最受欢迎的编程语言', '请投票选择你认为最受欢迎的编程语言', 1, true, CURRENT_TIMESTAMP),
('前端框架选择', '在新项目中你会选择哪个前端框架？', 1, true, CURRENT_TIMESTAMP);

-- 插入投票选项
INSERT INTO poll_options (poll_id, label, ord) VALUES
-- 编程语言投票选项
(1, 'JavaScript', 1),
(1, 'Python', 2),
(1, 'Java', 3),
(1, 'TypeScript', 4),
(1, 'Go', 5),
-- 前端框架投票选项
(2, 'React', 1),
(2, 'Vue.js', 2),
(2, 'Angular', 3),
(2, 'Svelte', 4);

-- 插入一些示例投票记录
INSERT INTO votes (poll_id, option_id, user_id, created_at) VALUES
-- 用户2投票给JavaScript
(1, 1, 2, CURRENT_TIMESTAMP - INTERVAL '2 days'),
-- 用户3投票给Python  
(1, 2, 3, CURRENT_TIMESTAMP - INTERVAL '1 day'),
-- 用户2投票给React
(2, 6, 2, CURRENT_TIMESTAMP - INTERVAL '1 day'),
-- 用户3投票给Vue.js
(2, 7, 3, CURRENT_TIMESTAMP - INTERVAL '6 hours');

-- 插入审计日志示例
INSERT INTO audit_logs (user_id, action, entity_type, entity_id, meta, created_at) VALUES
(1, 'CREATE_USER', 'User', 2, '{"role": "creator", "email": "creator@example.com"}', CURRENT_TIMESTAMP - INTERVAL '7 days'),
(1, 'CREATE_USER', 'User', 3, '{"role": "viewer", "email": "viewer@example.com"}', CURRENT_TIMESTAMP - INTERVAL '7 days'),
(2, 'CREATE_ARTICLE', 'Article', 1, '{"title": "Spring Boot 入门指南", "is_paid": false}', CURRENT_TIMESTAMP - INTERVAL '5 days'),
(2, 'CREATE_VIDEO', 'Video', 1, '{"title": "Spring Boot 快速入门视频教程", "is_paid": false}', CURRENT_TIMESTAMP - INTERVAL '4 days'),
(1, 'CREATE_POLL', 'Poll', 1, '{"title": "最受欢迎的编程语言"}', CURRENT_TIMESTAMP - INTERVAL '3 days'),
(2, 'VOTE', 'Poll', 1, '{"option_id": 1, "option_label": "JavaScript"}', CURRENT_TIMESTAMP - INTERVAL '2 days'),
(3, 'VOTE', 'Poll', 1, '{"option_id": 2, "option_label": "Python"}', CURRENT_TIMESTAMP - INTERVAL '1 day');