-- 学生反馈表（执行一次即可）
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS `vote_feedback` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `vote_id` bigint NOT NULL COMMENT '关联投票ID',
  `user_id` bigint NOT NULL COMMENT '提交人用户ID',
  `content` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '反馈内容',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_vote_feedback_vote`(`vote_id` ASC) USING BTREE,
  INDEX `idx_vote_feedback_time`(`create_time` ASC) USING BTREE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '学生投票反馈表' ROW_FORMAT = Dynamic;
