/*
 Navicat Premium Data Transfer

 Source Server         : Mrbean
 Source Server Type    : MySQL
 Source Server Version : 80045
 Source Host           : localhost:3306
 Source Schema         : p_blog

 Target Server Type    : MySQL
 Target Server Version : 80045
 File Encoding         : 65001

 Date: 21/05/2026 19:12:08
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for b_article
-- ----------------------------
DROP TABLE IF EXISTS `b_article`;
CREATE TABLE `b_article`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `author_id` int NOT NULL COMMENT '作者ID',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '标题',
  `brief` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '简介',
  `content` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '内容（支持图文）',
  `type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'tech/life/notes',
  `like_count` int NULL DEFAULT 0 COMMENT '点赞数',
  `pubtime` datetime NULL DEFAULT NULL COMMENT '发布时间',
  `status` tinyint(1) NULL DEFAULT 0 COMMENT '0审核中 1通过 2拒绝',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_author`(`author_id`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 46 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of b_article
-- ----------------------------
INSERT INTO `b_article` VALUES (3, 1, '666', '6666', '6666<br><br><img src=\"http://localhost:8080/image/1776611113763_dd5d42d5.png\" style=\"max-width: 100%;\"><br>', 'reading', 1, '2026-04-16 14:46:06', 1);
INSERT INTO `b_article` VALUES (5, 1, '7777', '7777', '7777<br><img src=\"http://localhost:8080/image/1776322921193_44c00770.png\" alt=\"图片\" style=\"max-width: 100%; margin: 0.5rem 0px;\">', 'tech', 1, '2026-04-16 15:02:02', 1);
INSERT INTO `b_article` VALUES (6, 1, '88888', '88888', '88888<br><br><img src=\"http://localhost:8080/image/1776610376701_ea0cb7ba.png\" style=\"max-width: 100%;\"><br>', 'tech', 1, '2026-04-16 15:25:38', 1);
INSERT INTO `b_article` VALUES (22, 1, 'qwewqe', 'qweqw', 'eqweq', 'tech', 0, '2026-04-19 19:58:35', 1);
INSERT INTO `b_article` VALUES (24, 1, '123213', '213213', '123213<br><img src=\"http://localhost:8080/image/1776600779311_41d50ea8.png\" style=\"max-width: 100%;\">', 'life', 0, '2026-04-19 20:13:01', 1);
INSERT INTO `b_article` VALUES (25, 1, '66666', '666666', '6666<br><img src=\"http://localhost:8080/image/1776601176551_492344c0.png\" style=\"max-width: 100%;\">', 'notes', 0, '2026-04-19 20:19:38', 1);
INSERT INTO `b_article` VALUES (31, 1, '21421', '4214214', '124214', 'movie', 0, '2026-04-19 21:44:10', 1);
INSERT INTO `b_article` VALUES (32, 1, '12451', '4214124', '214124124', 'database', 0, '2026-04-19 22:32:55', 1);
INSERT INTO `b_article` VALUES (33, 1, '21421', '421421', '4214214124', 'reading', 0, '2026-04-19 22:33:02', 1);
INSERT INTO `b_article` VALUES (34, 1, '2142144234', '214214214234234', '21432423423234234<img src=\"http://localhost:8080/image/1778740574029_4eede434.png\" style=\"max-width: 100%; max-height: 400px; border-radius: 0.5rem; margin: 0.5rem 0px; object-fit: contain;\">', 'frontend', 0, '2026-04-19 22:33:15', 1);
INSERT INTO `b_article` VALUES (35, 2, '135324', '543654', '<img src=\"http://localhost:8080/image/1778744778968_a4731dc9.png\" style=\"max-width: 100%; max-height: 400px; border-radius: 0.5rem; margin: 0.5rem 0px; object-fit: contain;\">4124264564561', 'backend', 0, '2026-04-19 22:35:01', 1);
INSERT INTO `b_article` VALUES (36, 2, '2354214124', '645765124214', '8679879124214', 'reading', 0, '2026-04-19 22:46:10', 1);
INSERT INTO `b_article` VALUES (37, 1, '2141234', '312413413', '1234134<br><img src=\"http://localhost:8080/image/1777202118954_37fa2692.png\" style=\"max-width: 100%;\">', 'movie', 0, '2026-04-26 19:15:25', 1);
INSERT INTO `b_article` VALUES (38, 2, '123451', '3531523', '5235235', 'devops', 0, '2026-04-26 19:17:04', 1);
INSERT INTO `b_article` VALUES (39, 1, '123452', '34235', '235235', 'ai', 0, '2026-04-26 19:22:08', 1);
INSERT INTO `b_article` VALUES (40, 1, '12412421', '4124124', '12421412', 'database', 0, '2026-04-26 20:30:58', 1);
INSERT INTO `b_article` VALUES (42, 1, '《软件工程：实践者的研究方法》读书笔记', '在个人博客系统的开发过程中，我深感软件工程理论对实际项目的重要指导意义。于是，我重新翻阅了软件工程领域的经典著作——Roger S. Pressman所著的《软件工程：实践者的研究方法》。这本书被誉为“软件工程领域的百科全书”，深入浅出地讲解了从需求分析、系统设计到测试维护的全流程。本文作为一篇读书笔记，记录我对书中核心章节的理解，并结合本博客系统的开发实践，探讨理论如何落地。', '<h3 style=\"font-family: quote-cjk-patch, Inter, system-ui, -apple-system, BlinkMacSystemFont, &quot;Segoe UI&quot;, Roboto, Oxygen, Ubuntu, Cantarell, &quot;Open Sans&quot;, &quot;Helvetica Neue&quot;, sans-serif; margin-top: 32px; margin-bottom: 16px; color: rgb(15, 17, 21);\"><span style=\"font-family: quote-cjk-patch, Inter, system-ui, -apple-system, BlinkMacSystemFont, &quot;Segoe UI&quot;, Roboto, Oxygen, Ubuntu, Cantarell, &quot;Open Sans&quot;, &quot;Helvetica Neue&quot;, sans-serif; font-size: 1rem;\">书中的一个重要观点是：需求不仅仅是用户口头描述的功能列表，而是一个需要不断沟通、验证、演进的工程过程。在开发本博客系统之前，我首先列出了“用户要什么”：</span><span style=\"font-size: 1rem;\">能够发布文章，并且文章可以包含图片和格式。</span><span style=\"font-size: 1rem;\">普通用户只能看到已审核的文章，管理员可以管理所有内容。</span><span style=\"font-size: 1rem;\">评论需要先发后审，同时支持回复。</span><span style=\"font-size: 1rem;\">要有通知系统，让用户知道谁点赞、谁评论、谁关注了自己。</span></h3><p class=\"ds-markdown-paragraph\" style=\"margin-top: 16px; margin-bottom: 16px; color: rgb(15, 17, 21); font-family: quote-cjk-patch, Inter, system-ui, -apple-system, BlinkMacSystemFont, &quot;Segoe UI&quot;, Roboto, Oxygen, Ubuntu, Cantarell, &quot;Open Sans&quot;, &quot;Helvetica Neue&quot;, sans-serif;\"><img src=\"http://localhost:8080/image/1778231327646_02e10153.png\" style=\"max-width: 100%;\"><br></p>', 'reading', 1, '2026-05-08 17:08:51', 1);
INSERT INTO `b_article` VALUES (45, 1, '关于Spring Boot的来源', 'Spring Boot是Spring系列中的一种...', '<span style=\"color: rgba(0, 0, 0, 0.9); font-family: &quot;PingFang SC&quot;, Arial, Helvetica, sans-serif; font-size: 17px; text-align: justify;\">Spring框架是Java平台上的一种开源应用框架，提供具有控制反转特性的容器。尽管Spring框架自身对编程模型没有限制，但其在Java应用中的频繁使用让它备受青睐。<img src=\"http://localhost:8080/image/1779095572432_04e02b50.png\" style=\"max-width: 100%; max-height: 400px; border-radius: 0.5rem; margin: 0.5rem 0px; object-fit: contain;\"></span>', 'tech', 2, '2026-05-18 17:13:10', 1);

-- ----------------------------
-- Table structure for b_comment
-- ----------------------------
DROP TABLE IF EXISTS `b_comment`;
CREATE TABLE `b_comment`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `author_id` int NOT NULL COMMENT '评论者ID',
  `article_id` int NOT NULL COMMENT '文章ID',
  `parent_id` int NULL DEFAULT NULL COMMENT '父评论ID（回复）',
  `content` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '评论内容',
  `comtime` datetime NULL DEFAULT NULL COMMENT '评论时间',
  `status` tinyint(1) NULL DEFAULT 1 COMMENT '1正常 0删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_article`(`article_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 42 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of b_comment
-- ----------------------------
INSERT INTO `b_comment` VALUES (1, 1, 6, NULL, '777', '2026-04-16 15:31:18', 1);
INSERT INTO `b_comment` VALUES (2, 1, 6, NULL, '666', '2026-04-16 16:03:40', 1);
INSERT INTO `b_comment` VALUES (6, 2, 6, 2, '1', '2026-04-16 23:04:30', 1);
INSERT INTO `b_comment` VALUES (7, 2, 6, 2, '111', '2026-04-16 23:04:33', 1);
INSERT INTO `b_comment` VALUES (8, 1, 6, 1, '114514', '2026-04-16 23:06:55', 1);
INSERT INTO `b_comment` VALUES (9, 2, 6, 2, '1145141515', '2026-04-16 23:08:08', 1);
INSERT INTO `b_comment` VALUES (10, 2, 6, 2, '123456789', '2026-04-16 23:09:25', 1);
INSERT INTO `b_comment` VALUES (11, 2, 6, 2, '5678', '2026-04-16 23:17:27', 1);
INSERT INTO `b_comment` VALUES (12, 2, 6, 2, '1242315dfg', '2026-04-16 23:21:34', 1);
INSERT INTO `b_comment` VALUES (13, 2, 6, 2, 'iiiiii', '2026-04-16 23:21:50', 1);
INSERT INTO `b_comment` VALUES (14, 2, 6, 2, 'hgjghkghkgh', '2026-04-16 23:28:11', 1);
INSERT INTO `b_comment` VALUES (15, 2, 6, 2, '2222', '2026-04-18 23:05:03', 1);
INSERT INTO `b_comment` VALUES (16, 2, 6, NULL, 'asdasdasd', '2026-04-19 02:12:40', 1);
INSERT INTO `b_comment` VALUES (19, 1, 3, 17, '111', '2026-04-19 02:29:21', 1);
INSERT INTO `b_comment` VALUES (20, 1, 3, 17, '7777', '2026-04-19 02:30:29', 1);
INSERT INTO `b_comment` VALUES (21, 1, 6, NULL, '111', '2026-04-19 02:32:53', 1);
INSERT INTO `b_comment` VALUES (22, 1, 3, 17, '1111', '2026-04-19 02:34:47', 1);
INSERT INTO `b_comment` VALUES (23, 1, 3, 17, '111', '2026-04-19 02:37:04', 1);
INSERT INTO `b_comment` VALUES (26, 1, 3, 17, '1111', '2026-04-19 02:43:28', 1);
INSERT INTO `b_comment` VALUES (27, 1, 8, NULL, '777', '2026-04-19 02:44:39', 1);
INSERT INTO `b_comment` VALUES (28, 1, 8, 27, '666', '2026-04-19 02:44:49', 1);
INSERT INTO `b_comment` VALUES (29, 1, 3, 17, '111', '2026-04-19 02:51:59', 1);
INSERT INTO `b_comment` VALUES (30, 1, 3, 29, '777', '2026-04-19 02:55:03', 1);
INSERT INTO `b_comment` VALUES (31, 1, 8, 27, '8888', '2026-04-19 03:04:58', 1);
INSERT INTO `b_comment` VALUES (33, 1, 3, NULL, '12421412', '2026-04-19 20:13:21', 1);
INSERT INTO `b_comment` VALUES (34, 1, 37, NULL, '123214124213', '2026-04-26 19:16:25', 1);
INSERT INTO `b_comment` VALUES (35, 2, 3, 19, '666', '2026-05-05 02:11:24', 1);
INSERT INTO `b_comment` VALUES (36, 1, 42, NULL, '欢迎大家评论', '2026-05-08 17:12:02', 1);
INSERT INTO `b_comment` VALUES (37, 2, 42, NULL, '很不错的文章', '2026-05-08 17:12:26', 1);
INSERT INTO `b_comment` VALUES (38, 1, 42, 37, '感谢称赞', '2026-05-08 17:12:43', 1);
INSERT INTO `b_comment` VALUES (39, 1, 3, 35, '213213', '2026-05-14 14:51:24', 1);
INSERT INTO `b_comment` VALUES (40, 1, 45, NULL, '欢迎大家评论', '2026-05-18 17:17:03', 1);
INSERT INTO `b_comment` VALUES (41, 2, 45, NULL, '非常不错的文章', '2026-05-18 17:17:21', 1);
INSERT INTO `b_comment` VALUES (42, 1, 45, 41, '感谢称赞', '2026-05-18 17:17:39', 1);

-- ----------------------------
-- Table structure for b_follow
-- ----------------------------
DROP TABLE IF EXISTS `b_follow`;
CREATE TABLE `b_follow`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `follow_id` int NOT NULL COMMENT '关注者ID',
  `followed_id` int NOT NULL COMMENT '被关注者ID',
  `foltime` datetime NULL DEFAULT NULL COMMENT '关注时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_follow`(`follow_id`, `followed_id`) USING BTREE,
  INDEX `fk_follow_followed`(`followed_id`) USING BTREE,
  CONSTRAINT `fk_follow_follow` FOREIGN KEY (`follow_id`) REFERENCES `b_user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_follow_followed` FOREIGN KEY (`followed_id`) REFERENCES `b_user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 22 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of b_follow
-- ----------------------------
INSERT INTO `b_follow` VALUES (3, 1, 2, '2026-04-18 23:19:38');
INSERT INTO `b_follow` VALUES (15, 19, 1, '2026-04-19 21:00:17');
INSERT INTO `b_follow` VALUES (16, 1, 19, '2026-04-19 21:00:36');
INSERT INTO `b_follow` VALUES (18, 19, 2, '2026-05-05 02:25:06');
INSERT INTO `b_follow` VALUES (19, 2, 19, '2026-05-05 02:25:17');
INSERT INTO `b_follow` VALUES (20, 2, 1, '2026-05-05 23:24:57');
INSERT INTO `b_follow` VALUES (21, 6, 1, '2026-05-07 21:30:23');

-- ----------------------------
-- Table structure for b_like
-- ----------------------------
DROP TABLE IF EXISTS `b_like`;
CREATE TABLE `b_like`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `author_id` int NOT NULL COMMENT '点赞用户ID',
  `article_id` int NOT NULL COMMENT '文章ID',
  `liketime` datetime NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_article`(`author_id`, `article_id`) USING BTREE,
  CONSTRAINT `fk_like_user` FOREIGN KEY (`author_id`) REFERENCES `b_user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 14 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of b_like
-- ----------------------------
INSERT INTO `b_like` VALUES (3, 2, 1, '2026-04-16 14:30:11');
INSERT INTO `b_like` VALUES (4, 1, 1, '2026-04-16 14:30:20');
INSERT INTO `b_like` VALUES (8, 2, 5, '2026-05-07 22:10:10');
INSERT INTO `b_like` VALUES (9, 2, 42, '2026-05-08 17:12:26');
INSERT INTO `b_like` VALUES (10, 2, 6, '2026-05-14 14:34:10');
INSERT INTO `b_like` VALUES (12, 1, 3, '2026-05-14 14:51:14');
INSERT INTO `b_like` VALUES (13, 2, 45, '2026-05-18 17:17:22');
INSERT INTO `b_like` VALUES (14, 1, 45, '2026-05-18 17:17:40');

-- ----------------------------
-- Table structure for b_notify
-- ----------------------------
DROP TABLE IF EXISTS `b_notify`;
CREATE TABLE `b_notify`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `author_id` int NOT NULL COMMENT '接收通知的用户ID',
  `article_id` int NULL DEFAULT NULL,
  `type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'like/comment/follow/audit',
  `content` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '通知内容',
  `is_read` tinyint(1) NULL DEFAULT 0 COMMENT '0未读 1已读',
  `create_time` datetime NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user`(`author_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 165 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of b_notify
-- ----------------------------
INSERT INTO `b_notify` VALUES (14, 2, NULL, 'follow', 'admin 关注了您', 1, '2026-04-18 23:19:38');
INSERT INTO `b_notify` VALUES (16, 4, NULL, 'audit', '您的账号已被管理员启用', 0, '2026-04-19 00:39:50');
INSERT INTO `b_notify` VALUES (17, 3, NULL, 'audit', '您的账号已被管理员启用', 0, '2026-04-19 00:39:54');
INSERT INTO `b_notify` VALUES (18, 2, NULL, 'audit', '您的文章《4444》因内容不妥已被管理员退回审核，请修改后重新提交。', 1, '2026-04-19 00:44:03');
INSERT INTO `b_notify` VALUES (19, 2, NULL, 'audit', '您的文章《4444》已通过审核', 1, '2026-04-19 00:44:14');
INSERT INTO `b_notify` VALUES (23, 2, NULL, 'audit', '您的文章《wwww》因内容不妥已被管理员退回审核，请修改后重新提交。', 1, '2026-04-19 01:07:55');
INSERT INTO `b_notify` VALUES (25, 2, NULL, 'audit', '您的文章《wwww》已通过审核', 1, '2026-04-19 01:40:37');
INSERT INTO `b_notify` VALUES (28, 2, NULL, 'comment', '您的评论因违规已被管理员删除。', 1, '2026-04-19 02:22:34');
INSERT INTO `b_notify` VALUES (31, 2, NULL, 'comment', 'admin 回复了您的评论', 1, '2026-04-19 02:29:21');
INSERT INTO `b_notify` VALUES (32, 2, NULL, 'comment', 'admin 回复了您的评论', 1, '2026-04-19 02:30:29');
INSERT INTO `b_notify` VALUES (33, 2, NULL, 'comment', 'admin 回复了您的评论', 1, '2026-04-19 02:34:47');
INSERT INTO `b_notify` VALUES (34, 2, NULL, 'comment', 'admin 回复了您的评论', 1, '2026-04-19 02:37:04');
INSERT INTO `b_notify` VALUES (35, 2, NULL, 'comment', 'admin 回复了您的评论', 1, '2026-04-19 02:39:13');
INSERT INTO `b_notify` VALUES (36, 2, NULL, 'comment', 'admin 回复了您的评论', 1, '2026-04-19 02:39:13');
INSERT INTO `b_notify` VALUES (37, 2, NULL, 'comment', 'admin 回复了您的评论', 1, '2026-04-19 02:43:28');
INSERT INTO `b_notify` VALUES (38, 2, NULL, 'comment', 'admin 评论了您的文章《wwww》', 1, '2026-04-19 02:44:39');
INSERT INTO `b_notify` VALUES (39, 2, NULL, 'comment', 'admin 回复了您的评论', 1, '2026-04-19 02:51:59');
INSERT INTO `b_notify` VALUES (40, 2, NULL, 'audit', '您的文章《asdfgh》已通过审核', 1, '2026-04-19 03:10:37');
INSERT INTO `b_notify` VALUES (41, 2, NULL, 'audit', '您的文章《kkkkk》已通过审核', 1, '2026-04-19 03:10:39');
INSERT INTO `b_notify` VALUES (42, 2, NULL, 'audit', '您的账号已被管理员封禁，如有疑问请联系管理员', 1, '2026-04-19 04:09:35');
INSERT INTO `b_notify` VALUES (43, 2, NULL, 'audit', '您的账号已被管理员启用', 1, '2026-04-19 04:09:51');
INSERT INTO `b_notify` VALUES (44, 2, NULL, 'audit', '您的文章《asdfgh》因内容不妥已被管理员退回审核，请修改后重新提交。', 1, '2026-04-19 04:11:29');
INSERT INTO `b_notify` VALUES (45, 14, NULL, 'audit', '您的账号已被管理员封禁，如有疑问请联系管理员', 0, '2026-04-19 04:38:03');
INSERT INTO `b_notify` VALUES (46, 2, NULL, 'audit', '您的文章《asdfgh》已通过审核', 1, '2026-04-19 04:38:12');
INSERT INTO `b_notify` VALUES (50, 2, NULL, 'article', '您的文章《asdfgh》已被管理员删除。', 1, '2026-04-19 04:56:38');
INSERT INTO `b_notify` VALUES (53, 2, NULL, 'article', '您的文章《213214》已被管理员删除。', 1, '2026-04-19 04:59:03');
INSERT INTO `b_notify` VALUES (54, 2, NULL, 'article', '您的文章《214214》已被管理员删除。', 1, '2026-04-19 04:59:03');
INSERT INTO `b_notify` VALUES (58, 2, NULL, 'article', '您的文章《21421321》已被管理员删除。', 1, '2026-04-19 05:03:46');
INSERT INTO `b_notify` VALUES (59, 2, NULL, 'article', '您的文章《325》已被管理员删除。', 1, '2026-04-19 05:03:46');
INSERT INTO `b_notify` VALUES (61, 2, NULL, 'audit', '您的文章《asdasd》已通过审核', 1, '2026-04-19 17:40:05');
INSERT INTO `b_notify` VALUES (70, 16, NULL, 'audit', '您的文章《214213》已通过审核', 0, '2026-04-19 19:58:53');
INSERT INTO `b_notify` VALUES (72, 16, NULL, 'audit', '您的文章《214213》因内容不妥已被管理员退回审核，请修改后重新提交。', 0, '2026-04-19 20:14:27');
INSERT INTO `b_notify` VALUES (73, 16, NULL, 'audit', '您的文章《214213》已通过审核', 0, '2026-04-19 20:14:31');
INSERT INTO `b_notify` VALUES (75, 17, NULL, 'audit', '您的文章《qweqw》已通过审核', 0, '2026-04-19 20:20:36');
INSERT INTO `b_notify` VALUES (86, 19, NULL, 'follow', 'admin 关注了您', 0, '2026-04-19 21:00:36');
INSERT INTO `b_notify` VALUES (87, 2, NULL, 'audit', '您的文章《wqewq》已通过审核', 1, '2026-04-19 21:01:16');
INSERT INTO `b_notify` VALUES (88, 19, NULL, 'audit', '您的文章《21421》已通过审核', 0, '2026-04-19 21:01:21');
INSERT INTO `b_notify` VALUES (89, 17, NULL, 'follow', 'admin 关注了您', 0, '2026-04-19 21:01:59');
INSERT INTO `b_notify` VALUES (90, 2, NULL, 'comment', '您的评论因违规已被管理员删除。', 1, '2026-04-19 21:19:38');
INSERT INTO `b_notify` VALUES (91, 2, NULL, 'comment', '您的评论因违规已被管理员删除。', 1, '2026-04-19 21:19:44');
INSERT INTO `b_notify` VALUES (107, 2, 35, 'audit', '您的文章《135324》已通过审核', 1, '2026-04-19 22:46:31');
INSERT INTO `b_notify` VALUES (108, 2, 36, 'audit', '您的文章《2354》已通过审核', 1, '2026-04-19 22:46:33');
INSERT INTO `b_notify` VALUES (109, 1, NULL, 'audit', '用户 1 修改了文章《88888》，请重新审核。', 1, '2026-04-19 22:52:57');
INSERT INTO `b_notify` VALUES (110, 1, 6, 'audit', '您的文章《88888》已通过审核', 1, '2026-04-19 22:53:18');
INSERT INTO `b_notify` VALUES (111, 1, 36, 'audit', 'wh123456 修改了文章《2354214124》，请重新审核。', 1, '2026-04-19 22:58:55');
INSERT INTO `b_notify` VALUES (112, 1, 3, 'audit', 'admin 修改了文章《666》，请重新审核。', 1, '2026-04-19 23:05:16');
INSERT INTO `b_notify` VALUES (113, 1, 3, 'audit', '您的文章《666》已通过审核', 1, '2026-04-19 23:05:32');
INSERT INTO `b_notify` VALUES (114, 1, 37, 'audit', 'admin 发布了新文章《2141234》，请审核。', 1, '2026-04-26 19:15:25');
INSERT INTO `b_notify` VALUES (115, 1, NULL, 'audit', '用户 1 发布了新文章《2141234》，请审核。', 1, '2026-04-26 19:15:25');
INSERT INTO `b_notify` VALUES (116, 1, 37, 'audit', '您的文章《2141234》已通过审核', 1, '2026-04-26 19:16:08');
INSERT INTO `b_notify` VALUES (117, 1, 38, 'audit', 'wh123456 发布了新文章《123451》，请审核。', 1, '2026-04-26 19:17:04');
INSERT INTO `b_notify` VALUES (118, 1, NULL, 'audit', '用户 2 发布了新文章《123451》，请审核。', 1, '2026-04-26 19:17:04');
INSERT INTO `b_notify` VALUES (119, 1, 39, 'audit', 'admin 发布了新文章《123452》，请审核。', 1, '2026-04-26 19:22:08');
INSERT INTO `b_notify` VALUES (120, 1, 39, 'audit', '您的文章《123452》已通过审核', 1, '2026-04-26 19:22:25');
INSERT INTO `b_notify` VALUES (121, 1, 40, 'audit', 'admin 发布了新文章《12412421》，请审核。', 1, '2026-04-26 20:30:58');
INSERT INTO `b_notify` VALUES (122, 1, 40, 'audit', '您的文章《12412421》已通过审核', 1, '2026-04-26 20:31:10');
INSERT INTO `b_notify` VALUES (123, 2, 8, 'like', 'admin 点赞了您的文章《wwww》', 0, '2026-05-05 01:14:33');
INSERT INTO `b_notify` VALUES (124, 2, 36, 'audit', '您的文章《2354214124》已通过审核', 0, '2026-05-05 01:17:07');
INSERT INTO `b_notify` VALUES (125, 2, 38, 'audit', '您的文章《123451》已通过审核', 0, '2026-05-05 01:17:09');
INSERT INTO `b_notify` VALUES (126, 2, 35, 'like', 'admin 点赞了您的文章《135324》', 0, '2026-05-05 01:17:26');
INSERT INTO `b_notify` VALUES (127, 2, NULL, 'comment', '您的评论已被管理员删除。', 0, '2026-05-05 01:19:21');
INSERT INTO `b_notify` VALUES (128, 1, 3, 'comment', 'wh123456 回复了您的评论', 1, '2026-05-05 02:11:24');
INSERT INTO `b_notify` VALUES (129, 2, NULL, 'follow', 'wh123 关注了您', 0, '2026-05-05 02:25:06');
INSERT INTO `b_notify` VALUES (130, 19, NULL, 'follow', 'wh123456 关注了您', 0, '2026-05-05 02:25:17');
INSERT INTO `b_notify` VALUES (131, 1, NULL, 'follow', 'wh123456 关注了您', 1, '2026-05-05 23:24:57');
INSERT INTO `b_notify` VALUES (132, 1, 41, 'audit', 'wh123456 发布了新文章《sdfdsfs》，请审核。', 1, '2026-05-07 21:29:51');
INSERT INTO `b_notify` VALUES (133, 1, NULL, 'follow', '77777 关注了您', 1, '2026-05-07 21:30:23');
INSERT INTO `b_notify` VALUES (134, 1, 5, 'like', 'wh123456 点赞了您的文章《7777》', 1, '2026-05-07 22:10:10');
INSERT INTO `b_notify` VALUES (135, 1, 42, 'audit', 'admin 发布了新文章《《软件工程：实践者的研究方法》读书笔记》，请审核。', 1, '2026-05-08 17:08:51');
INSERT INTO `b_notify` VALUES (136, 1, 42, 'audit', '您的文章《《软件工程：实践者的研究方法》读书笔记》已通过审核', 1, '2026-05-08 17:09:03');
INSERT INTO `b_notify` VALUES (138, 1, 42, 'audit', '您的文章《《软件工程：实践者的研究方法》读书笔记》已通过审核', 1, '2026-05-08 17:11:00');
INSERT INTO `b_notify` VALUES (139, 1, 42, 'audit', 'admin 修改了文章《《软件工程：实践者的研究方法》读书笔记》，请重新审核。', 1, '2026-05-08 17:11:33');
INSERT INTO `b_notify` VALUES (140, 1, 42, 'audit', '您的文章《《软件工程：实践者的研究方法》读书笔记》已通过审核', 1, '2026-05-08 17:11:42');
INSERT INTO `b_notify` VALUES (141, 1, 42, 'comment', 'wh123456 评论了您的文章《《软件工程：实践者的研究方法》读书笔记》', 1, '2026-05-08 17:12:26');
INSERT INTO `b_notify` VALUES (143, 2, 42, 'comment', 'admin 回复了您的评论', 0, '2026-05-08 17:12:43');
INSERT INTO `b_notify` VALUES (144, 1, 42, 'audit', 'admin 修改了文章《《软件工程：实践者的研究方法》读书笔记》，请重新审核。', 1, '2026-05-08 17:13:05');
INSERT INTO `b_notify` VALUES (145, 1, 42, 'audit', '您的文章《《软件工程：实践者的研究方法》读书笔记》已通过审核', 1, '2026-05-08 17:13:13');
INSERT INTO `b_notify` VALUES (146, 1, 43, 'audit', 'admin 发布了新文章《135231》，请审核。', 1, '2026-05-14 14:14:56');
INSERT INTO `b_notify` VALUES (147, 1, 43, 'audit', '您的文章《135231》已通过审核', 1, '2026-05-14 14:15:06');
INSERT INTO `b_notify` VALUES (148, 19, NULL, 'audit', '您的账号已被管理员封禁，如有疑问请联系管理员', 0, '2026-05-14 14:31:46');
INSERT INTO `b_notify` VALUES (149, 19, NULL, 'audit', '您的账号已被管理员启用', 0, '2026-05-14 14:31:48');
INSERT INTO `b_notify` VALUES (150, 1, 6, 'like', 'wh123456 点赞了您的文章《88888》', 0, '2026-05-14 14:34:10');
INSERT INTO `b_notify` VALUES (151, 1, 34, 'audit', 'admin 修改了文章《2142144234》，请重新审核。', 0, '2026-05-14 14:36:15');
INSERT INTO `b_notify` VALUES (152, 1, 34, 'audit', '您的文章《2142144234》已通过审核', 0, '2026-05-14 14:36:26');
INSERT INTO `b_notify` VALUES (153, 1, 44, 'audit', 'admin 发布了新文章《124235235》，请审核。', 0, '2026-05-14 14:48:21');
INSERT INTO `b_notify` VALUES (154, 1, 44, 'audit', '您的文章《124235235》已通过审核', 0, '2026-05-14 14:48:29');
INSERT INTO `b_notify` VALUES (155, 2, 3, 'comment', 'admin 回复了您的评论', 0, '2026-05-14 14:51:24');
INSERT INTO `b_notify` VALUES (156, 1, 35, 'audit', 'wh123456 修改了文章《135324》，请重新审核。', 1, '2026-05-14 15:46:21');
INSERT INTO `b_notify` VALUES (157, 2, 35, 'audit', '您的文章《135324》已通过审核', 0, '2026-05-14 15:46:44');
INSERT INTO `b_notify` VALUES (158, 1, 42, 'audit', 'admin 修改了文章《《软件工程：实践者的研究方法》读书笔记》，请重新审核。', 0, '2026-05-14 17:40:25');
INSERT INTO `b_notify` VALUES (159, 1, 42, 'audit', '您的文章《《软件工程：实践者的研究方法》读书笔记》已通过审核', 0, '2026-05-14 17:40:43');
INSERT INTO `b_notify` VALUES (160, 1, 45, 'audit', 'admin 发布了新文章《关于Spring Boot的来源》，请审核。', 0, '2026-05-18 17:13:10');
INSERT INTO `b_notify` VALUES (161, 1, 45, 'audit', '您的文章《关于Spring Boot的来源》已通过审核', 0, '2026-05-18 17:13:31');
INSERT INTO `b_notify` VALUES (162, 1, 45, 'comment', 'wh123456 评论了您的文章《关于Spring Boot的来源》', 0, '2026-05-18 17:17:21');
INSERT INTO `b_notify` VALUES (163, 1, 45, 'like', 'wh123456 点赞了您的文章《关于Spring Boot的来源》', 0, '2026-05-18 17:17:22');
INSERT INTO `b_notify` VALUES (164, 2, 45, 'comment', 'admin 回复了您的评论', 0, '2026-05-18 17:17:39');

-- ----------------------------
-- Table structure for b_user
-- ----------------------------
DROP TABLE IF EXISTS `b_user`;
CREATE TABLE `b_user`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '登录账号',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '密码',
  `sex` tinyint(1) NULL DEFAULT NULL COMMENT '0女 1男',
  `brief` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '该用户很神秘，什么也没留下' COMMENT '用户简介',
  `authorname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'bloger' COMMENT '用户昵称',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '/image/avatar.jpg' COMMENT '头像路径',
  `regtime` datetime NULL DEFAULT NULL COMMENT '注册时间',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '邮箱',
  `article_count` int NULL DEFAULT 0 COMMENT '发布文章数量',
  `follow_count` int NOT NULL DEFAULT 0,
  `fans_count` int NOT NULL DEFAULT 0,
  `status` tinyint(1) NULL DEFAULT 1 COMMENT '1启用 0封禁',
  `permission` tinyint(1) NULL DEFAULT 0 COMMENT '0普通用户 1管理员',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_username`(`username`) USING BTREE,
  UNIQUE INDEX `uk_email`(`email`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 24 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of b_user
-- ----------------------------
INSERT INTO `b_user` VALUES (1, 'admin', '$2a$10$t70bUKLMLVgGSS1spM7Clu2jgi1mQF4z6UoYyXFYJbbfO26nAXzVG', 1, '该用户很神秘，什么也没留下', 'admin', '/avatar/1_1778740229491.jpg', '2026-04-16 13:25:31', '123@qq.com', 15, 2, 3, 1, 1);
INSERT INTO `b_user` VALUES (2, 'wh1234', '$2a$10$kE/k9OpazxeEeyrO.RUR8euAAahV9Uo5VzW8So3jFPkS9E7VqDJNO', 1, '1111', 'wh123456', '/image/default_avatar.jpg', '2026-04-16 13:25:31', 'wh1234@blog.com', 3, 0, 0, 1, 0);
INSERT INTO `b_user` VALUES (3, 'mrbean', '$2a$10$Enn6O34eCO.z7D7e/tCFRuM94zTZjjHI9fGk2Hb0tSLe6XC35JTqe', 1, '该用户很神秘，什么也没留下', 'mrbean7521', '/image/default_avatar.jpg', '2026-04-16 13:50:08', 'mrbean@blog.com', 0, 0, 0, 1, 0);
INSERT INTO `b_user` VALUES (4, '0rangeF1ower', '$2a$10$LZD4pPD4qwqjf9OxYgbDw.UorkdGjfVDIln4v7tSFFfhNueqlGJ2G', 1, '该用户很神秘，什么也没留下', '0rangeF1ower', '/avatar/4_1776531669476.png', '2026-04-16 16:23:48', '0rangeF1ower@blog.com', 0, 0, 0, 1, 0);
INSERT INTO `b_user` VALUES (6, '77777', '$2a$10$IibRJ0UVpeVn0kUr4lzFJORDltlBd9KGAPiqVmcYf.oNupOqMc2mi', 0, '该用户很神秘，什么也没留下', '77777', '/avatar/default_avatar.jpg', '2026-04-19 03:32:04', '77777@blog.com', 0, 0, 0, 1, 0);
INSERT INTO `b_user` VALUES (7, '8888888', '88888888', 0, '该用户很神秘，什么也没留下', '8888888', '/avatar/default_avatar.jpg', '2026-04-19 03:32:15', '8888888@blog.com', 0, 0, 0, 1, 0);
INSERT INTO `b_user` VALUES (11, '123213213', '111111', 0, '该用户很神秘，什么也没留下', '123213213', '/avatar/default_avatar.jpg', '2026-04-19 03:34:15', '123213213@blog.com', 0, 0, 0, 1, 0);
INSERT INTO `b_user` VALUES (12, '231123213213', '111111', 0, '该用户很神秘，什么也没留下', '231123213213', '/avatar/default_avatar.jpg', '2026-04-19 03:34:24', '231123213213@blog.com', 0, 0, 0, 1, 0);
INSERT INTO `b_user` VALUES (13, '123123213', '111111', 0, '该用户很神秘，什么也没留下', '123123213', '/avatar/default_avatar.jpg', '2026-04-19 04:10:27', '123123213@blog.com', 0, 0, 0, 1, 0);
INSERT INTO `b_user` VALUES (19, 'wh12', '$2a$10$2hiVwq2MJuNAR./5cCvaPuZtXGTKi9bfI1XOKimYj6yUN/LicZ826', 0, '该用户很神秘，什么也没留下', 'wh123', '/avatar/default_avatar.jpg', '2026-04-19 20:28:11', 'wh12@blog.com', 0, 0, 0, 1, 0);
INSERT INTO `b_user` VALUES (21, 'wh777', '$2a$10$tAdmOXpLxFaNNOrzcGO3vOS2UpLBWEvkdhydJYP8ATzSDFEesL/c.', 0, '该用户很神秘，什么也没留下', 'wh777', '/avatar/default_avatar.jpg', '2026-05-04 22:35:59', 'wh777@blog.com', 0, 0, 0, 1, 0);
INSERT INTO `b_user` VALUES (22, 'asldjhkjh', '$2a$10$VJn1J9FMktQW713j.xTJzu4KuMPUL/ggdFMIZI2E21ZMlhK7qgGze', 0, '该用户很神秘，什么也没留下', 'asldjhkjh', '/avatar/default_avatar.jpg', '2026-05-10 14:28:57', 'asldjhkjh@blog.com', 0, 0, 0, 1, 0);
INSERT INTO `b_user` VALUES (23, 'wwhh123', '$2a$10$4LP2fDP6YEZ.4o/OJQkAr.QOUXR947m6UaQgrogmM4OHBoqHAGWsG', 0, '该用户很神秘，什么也没留下', 'wwhh123', '/avatar/default_avatar.jpg', '2026-05-14 14:07:29', 'wwhh123@blog.com', 0, 0, 0, 1, 0);

SET FOREIGN_KEY_CHECKS = 1;
