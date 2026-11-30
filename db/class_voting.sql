/*
 Navicat Premium Dump SQL

 Source Server         : mysql 8.0 3307
 Source Server Type    : MySQL
 Source Server Version : 80044 (8.0.44)
 Source Host           : localhost:3307
 Source Schema         : class_voting

 Target Server Type    : MySQL
 Target Server Version : 80044 (8.0.44)
 File Encoding         : 65001

 Date: 17/03/2026 23:18:47
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for class
-- ----------------------------
DROP TABLE IF EXISTS `class`;
CREATE TABLE `class`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '班级名称',
  `grade` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '年级',
  `teacher_id` bigint NULL DEFAULT NULL COMMENT '班主任用户ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_class_teacher`(`teacher_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '班级表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of class
-- ----------------------------
INSERT INTO `class` VALUES (1, '高一(1)班', '高一', 2, '2026-03-17 03:33:18');
INSERT INTO `class` VALUES (2, '高一(2)班', '高一', 3, '2026-03-17 03:33:18');
INSERT INTO `class` VALUES (3, '高二(1)班', '高二', 4, '2026-03-17 03:33:18');
INSERT INTO `class` VALUES (4, '高二(2)班', '高二', 5, '2026-03-17 03:33:18');
INSERT INTO `class` VALUES (5, '高三(1)班', '高三', 6, '2026-03-17 03:33:18');

-- ----------------------------
-- Table structure for notice
-- ----------------------------
DROP TABLE IF EXISTS `notice`;
CREATE TABLE `notice`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '公告标题',
  `content` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '公告内容',
  `type` tinyint NOT NULL DEFAULT 1 COMMENT '类型：1系统公告/2投票消息',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '系统公告表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of notice
-- ----------------------------
INSERT INTO `notice` VALUES (1, '本周完成班干部评选', '请各班在本周五前完成班干部评选投票，并在班会课进行结果公示。', 1, '2026-03-17 03:33:18');
INSERT INTO `notice` VALUES (2, '运动会项目报名说明', '运动会项目报名投票已开启，请同学们在本周三前完成选择。', 1, '2026-03-17 03:33:18');

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '登录用户名',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '明文密码（演示用）',
  `role` tinyint NOT NULL COMMENT '角色：1学生/2班主任/3管理员',
  `class_id` bigint NULL DEFAULT NULL COMMENT '所属班级ID（学生/班主任）',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '姓名',
  `student_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '学号（学生使用）',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '头像URL',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username` ASC) USING BTREE,
  INDEX `idx_user_class`(`class_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 30 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES (1, 'admin', '123456', 3, NULL, '系统管理员', NULL, NULL, '2026-03-17 03:33:18');
INSERT INTO `user` VALUES (2, 'tea001', '123456', 2, 1, '李老师', NULL, NULL, '2026-03-17 03:33:18');
INSERT INTO `user` VALUES (3, 'tea002', '123456', 2, 2, '王老师', NULL, NULL, '2026-03-17 03:33:18');
INSERT INTO `user` VALUES (4, 'tea003', '123456', 2, 3, '张老师', NULL, NULL, '2026-03-17 03:33:18');
INSERT INTO `user` VALUES (5, 'tea004', '123456', 2, 4, '赵老师', NULL, NULL, '2026-03-17 03:33:18');
INSERT INTO `user` VALUES (6, 'tea005', '123456', 2, 5, '刘老师', NULL, NULL, '2026-03-17 03:33:18');
INSERT INTO `user` VALUES (10, 'stu001', '123456', 1, 1, '陈一', '20230101', NULL, '2026-03-17 03:33:18');
INSERT INTO `user` VALUES (11, 'stu002', '123456', 1, 1, '林二', '20230102', NULL, '2026-03-17 03:33:18');
INSERT INTO `user` VALUES (12, 'stu003', '123456', 1, 1, '周三', '20230103', NULL, '2026-03-17 03:33:18');
INSERT INTO `user` VALUES (13, 'stu004', '123456', 1, 1, '吴四', '20230104', NULL, '2026-03-17 03:33:18');
INSERT INTO `user` VALUES (14, 'stu005', '123456', 1, 2, '郑五', '20230201', NULL, '2026-03-17 03:33:18');
INSERT INTO `user` VALUES (15, 'stu006', '123456', 1, 2, '何六', '20230202', NULL, '2026-03-17 03:33:18');
INSERT INTO `user` VALUES (16, 'stu007', '123456', 1, 2, '孙七', '20230203', NULL, '2026-03-17 03:33:18');
INSERT INTO `user` VALUES (17, 'stu008', '123456', 1, 2, '谢八', '20230204', NULL, '2026-03-17 03:33:18');
INSERT INTO `user` VALUES (18, 'stu009', '123456', 1, 3, '马九', '20230301', NULL, '2026-03-17 03:33:18');
INSERT INTO `user` VALUES (19, 'stu010', '123456', 1, 3, '董十', '20230302', NULL, '2026-03-17 03:33:18');
INSERT INTO `user` VALUES (20, 'stu011', '123456', 1, 3, '胡十一', '20230303', NULL, '2026-03-17 03:33:18');
INSERT INTO `user` VALUES (21, 'stu012', '123456', 1, 3, '程十二', '20230304', NULL, '2026-03-17 03:33:18');
INSERT INTO `user` VALUES (22, 'stu013', '123456', 1, 4, '曹十三', '20230401', NULL, '2026-03-17 03:33:18');
INSERT INTO `user` VALUES (23, 'stu014', '123456', 1, 4, '蒋十四', '20230402', NULL, '2026-03-17 03:33:18');
INSERT INTO `user` VALUES (24, 'stu015', '123456', 1, 4, '范十五', '20230403', NULL, '2026-03-17 03:33:18');
INSERT INTO `user` VALUES (25, 'stu016', '123456', 1, 4, '彭十六', '20230404', NULL, '2026-03-17 03:33:18');
INSERT INTO `user` VALUES (26, 'stu017', '123456', 1, 5, '袁十七', '20230501', NULL, '2026-03-17 03:33:18');
INSERT INTO `user` VALUES (27, 'stu018', '123456', 1, 5, '鲁十八', '20230502', NULL, '2026-03-17 03:33:18');
INSERT INTO `user` VALUES (28, 'stu019', '123456', 1, 5, '薛十九', '20230503', NULL, '2026-03-17 03:33:18');
INSERT INTO `user` VALUES (29, 'stu020', '123456', 1, 5, '毛二十', '20230504', NULL, '2026-03-17 03:33:18');

-- ----------------------------
-- Table structure for vote
-- ----------------------------
DROP TABLE IF EXISTS `vote`;
CREATE TABLE `vote`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '投票标题',
  `type` tinyint NOT NULL COMMENT '投票类型：1单选/2多选',
  `start_time` datetime NOT NULL COMMENT '开始时间',
  `end_time` datetime NOT NULL COMMENT '结束时间',
  `is_anonymous` tinyint NOT NULL DEFAULT 1 COMMENT '是否匿名：0否/1是',
  `allow_repeat` tinyint NOT NULL DEFAULT 0 COMMENT '是否允许重复投票',
  `show_realtime` tinyint NOT NULL DEFAULT 1 COMMENT '是否显示实时票数',
  `need_item_audit` tinyint NOT NULL DEFAULT 0 COMMENT '是否需要评比项审核',
  `class_id` bigint NOT NULL COMMENT '所属班级ID',
  `create_by` bigint NOT NULL COMMENT '创建人（班主任）ID',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态：0未开始/1进行中/2已结束',
  `is_top` tinyint NOT NULL DEFAULT 0 COMMENT '是否置顶：0否/1是',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '投票说明',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_vote_class`(`class_id` ASC) USING BTREE,
  INDEX `idx_vote_status`(`status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 12 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '投票表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of vote
-- ----------------------------
INSERT INTO `vote` VALUES (1, '2026年春季优秀班干部评选', 1, '2026-03-01 00:00:00', '2026-03-28 00:00:00', 1, 1, 1, 0, 1, 2, 2, 0, '从班委和积极分子中评选出本学期优秀班干部', '2026-03-17 03:33:18');
INSERT INTO `vote` VALUES (2, '高一年级最佳学习小组评比', 2, '2026-03-02 08:00:00', '2026-03-06 20:00:00', 1, 0, 1, 0, 1, 2, 2, 0, '评选学习氛围好、合作意识强的学习小组', '2026-03-17 03:33:18');
INSERT INTO `vote` VALUES (3, '春季班级活动方案投票', 1, '2026-03-03 08:00:00', '2026-03-04 20:00:00', 1, 0, 1, 0, 1, 2, 2, 0, '确定本学期一次主题班会/活动方案', '2026-03-17 03:33:18');
INSERT INTO `vote` VALUES (4, '文明示范生评选', 1, '2026-03-01 08:00:00', '2026-03-05 20:00:00', 1, 0, 1, 0, 2, 3, 2, 0, '在日常行为文明、乐于助人的同学中评选文明示范生', '2026-03-17 03:33:18');
INSERT INTO `vote` VALUES (5, '劳动之星评选', 1, '2026-03-02 08:00:00', '2026-03-06 20:00:00', 1, 0, 1, 0, 2, 3, 1, 0, '表彰在值日、卫生打扫等方面表现突出的同学', '2026-03-17 03:33:18');
INSERT INTO `vote` VALUES (6, '班级口号征集投票', 1, '2026-03-03 08:00:00', '2026-03-10 20:00:00', 1, 0, 1, 0, 3, 4, 1, 0, '从同学们提交的班级口号中选出最终版本', '2026-03-17 03:33:18');
INSERT INTO `vote` VALUES (7, '黑板报设计评比', 2, '2026-03-04 08:00:00', '2026-03-08 20:00:00', 1, 0, 1, 0, 3, 4, 0, 0, '评比本次主题黑板报的设计与内容', '2026-03-17 03:33:18');
INSERT INTO `vote` VALUES (8, '运动会项目报名意向调查', 2, '2026-03-05 08:00:00', '2026-03-09 20:00:00', 1, 0, 1, 0, 4, 5, 0, 0, '统计同学们对各个运动会项目的报名意向', '2026-03-17 03:33:18');
INSERT INTO `vote` VALUES (9, '读书分享会主题票选', 1, '2026-03-06 08:00:00', '2026-03-12 20:00:00', 1, 0, 1, 0, 4, 5, 1, 0, '确定本次读书分享会的主题方向', '2026-03-17 03:33:18');
INSERT INTO `vote` VALUES (10, '毕业旅行目的地投票', 2, '2026-03-07 08:00:00', '2026-03-15 20:00:00', 1, 0, 1, 0, 5, 6, 1, 0, '在若干备选城市中选择毕业旅行目的地', '2026-03-17 03:33:18');

-- ----------------------------
-- Table structure for vote_item
-- ----------------------------
DROP TABLE IF EXISTS `vote_item`;
CREATE TABLE `vote_item`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `vote_id` bigint NOT NULL COMMENT '所属投票ID',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '评比项标题',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '评比项描述',
  `cover_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '封面图片URL',
  `order_no` int NOT NULL DEFAULT 0 COMMENT '排序号',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态：1正常/0禁用',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_vote_item_vote`(`vote_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 38 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '评比项表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of vote_item
-- ----------------------------
INSERT INTO `vote_item` VALUES (1, 1, '陈一', '班长候选人，学习成绩优异，责任心强', 'https://picsum.photos/200/200?1', 1, 1, '2026-03-17 03:33:18');
INSERT INTO `vote_item` VALUES (2, 1, '林二', '学习委员候选人，作业认真，乐于解答同学问题', 'https://picsum.photos/200/200?2', 2, 1, '2026-03-17 03:33:18');
INSERT INTO `vote_item` VALUES (3, 1, '周三', '体育委员候选人，热爱运动，积极组织班级锻炼', 'https://picsum.photos/200/200?3', 3, 1, '2026-03-17 03:33:18');
INSERT INTO `vote_item` VALUES (4, 1, '吴四', '文艺委员候选人，文艺活动积极分子', 'https://picsum.photos/200/200?4', 4, 1, '2026-03-17 03:33:18');
INSERT INTO `vote_item` VALUES (5, 2, '一组', '课堂表现积极，小组合作氛围良好', 'https://picsum.photos/200/200?5', 1, 1, '2026-03-17 03:33:18');
INSERT INTO `vote_item` VALUES (6, 2, '二组', '作业完成质量高，互相督促进步', 'https://picsum.photos/200/200?6', 2, 1, '2026-03-17 03:33:18');
INSERT INTO `vote_item` VALUES (7, 2, '三组', '同学之间互帮互助，学习气氛浓厚', 'https://picsum.photos/200/200?7', 3, 1, '2026-03-17 03:33:18');
INSERT INTO `vote_item` VALUES (8, 3, '郊游踏青', '前往郊外公园进行踏青和团建活动', 'https://picsum.photos/200/200?8', 1, 1, '2026-03-17 03:33:18');
INSERT INTO `vote_item` VALUES (9, 3, '参观博物馆', '组织参观市博物馆，拓展课外知识', 'https://picsum.photos/200/200?9', 2, 1, '2026-03-17 03:33:18');
INSERT INTO `vote_item` VALUES (10, 3, '校内联欢', '在多功能教室举行主题联欢活动', 'https://picsum.photos/200/200?10', 3, 1, '2026-03-17 03:33:18');
INSERT INTO `vote_item` VALUES (11, 4, '陈一', '文明示范生候选，礼貌待人，遵守纪律', 'https://picsum.photos/200/200?11', 1, 1, '2026-03-17 03:33:18');
INSERT INTO `vote_item` VALUES (12, 4, '林二', '文明示范生候选，乐于助人，爱护公共环境', 'https://picsum.photos/200/200?12', 2, 1, '2026-03-17 03:33:18');
INSERT INTO `vote_item` VALUES (13, 4, '周三', '文明示范生候选，品行端正，尊敬师长', 'https://picsum.photos/200/200?13', 3, 1, '2026-03-17 03:33:18');
INSERT INTO `vote_item` VALUES (14, 4, '吴四', '文明示范生候选，团结同学，有集体荣誉感', 'https://picsum.photos/200/200?14', 4, 1, '2026-03-17 03:33:18');
INSERT INTO `vote_item` VALUES (15, 5, '郑五', '劳动之星候选，值日认真，主动承担卫生区工作', 'https://picsum.photos/200/200?15', 1, 1, '2026-03-17 03:33:18');
INSERT INTO `vote_item` VALUES (16, 5, '何六', '劳动之星候选，积极参加校园劳动实践', 'https://picsum.photos/200/200?16', 2, 1, '2026-03-17 03:33:18');
INSERT INTO `vote_item` VALUES (17, 5, '孙七', '劳动之星候选，经常帮助同学整理教室', 'https://picsum.photos/200/200?17', 3, 1, '2026-03-17 03:33:18');
INSERT INTO `vote_item` VALUES (18, 5, '谢八', '劳动之星候选，保持个人与公共卫生整洁', 'https://picsum.photos/200/200?18', 4, 1, '2026-03-17 03:33:18');
INSERT INTO `vote_item` VALUES (19, 6, '团结奋进，永争第一', '突出班级团结、拼搏向上的精神', 'https://picsum.photos/200/200?19', 1, 1, '2026-03-17 03:33:18');
INSERT INTO `vote_item` VALUES (20, 6, '自信自律，自强不息', '强调自我管理与不断进步', 'https://picsum.photos/200/200?20', 2, 1, '2026-03-17 03:33:18');
INSERT INTO `vote_item` VALUES (21, 6, '博学多思，笃行致远', '鼓励勤学善思与脚踏实地', 'https://picsum.photos/200/200?21', 3, 1, '2026-03-17 03:33:18');
INSERT INTO `vote_item` VALUES (22, 7, '第一组黑板报', '主题鲜明，版面设计简洁大方', 'https://picsum.photos/200/200?22', 1, 1, '2026-03-17 03:33:18');
INSERT INTO `vote_item` VALUES (23, 7, '第二组黑板报', '内容丰富，配图生动，文字工整', 'https://picsum.photos/200/200?23', 2, 1, '2026-03-17 03:33:18');
INSERT INTO `vote_item` VALUES (24, 7, '第三组黑板报', '创意十足，色彩搭配协调', 'https://picsum.photos/200/200?24', 3, 1, '2026-03-17 03:33:18');
INSERT INTO `vote_item` VALUES (25, 8, '100米短跑', '个人速度与爆发力项目', 'https://picsum.photos/200/200?25', 1, 1, '2026-03-17 03:33:18');
INSERT INTO `vote_item` VALUES (26, 8, '跳远', '考验弹跳力与协调能力', 'https://picsum.photos/200/200?26', 2, 1, '2026-03-17 03:33:18');
INSERT INTO `vote_item` VALUES (27, 8, '4×100米接力', '团队协作与速度并重的项目', 'https://picsum.photos/200/200?27', 3, 1, '2026-03-17 03:33:18');
INSERT INTO `vote_item` VALUES (28, 9, '名著共读', '围绕经典名著开展读书分享', 'https://picsum.photos/200/200?28', 1, 1, '2026-03-17 03:33:18');
INSERT INTO `vote_item` VALUES (29, 9, '科幻世界', '以科幻作品为主题的阅读交流', 'https://picsum.photos/200/200?29', 2, 1, '2026-03-17 03:33:18');
INSERT INTO `vote_item` VALUES (30, 9, '历史长河', '从历史类图书中汲取人文知识', 'https://picsum.photos/200/200?30', 3, 1, '2026-03-17 03:33:18');
INSERT INTO `vote_item` VALUES (31, 10, '海边城市旅行', '前往沿海城市，体验海滨风光', 'https://picsum.photos/200/200?31', 1, 1, '2026-03-17 03:33:18');
INSERT INTO `vote_item` VALUES (32, 10, '历史古城探访', '参观历史古城，感受人文底蕴', 'https://picsum.photos/200/200?32', 2, 1, '2026-03-17 03:33:18');
INSERT INTO `vote_item` VALUES (33, 10, '自然风光之旅', '前往自然景区，亲近大自然', 'https://picsum.photos/200/200?33', 3, 1, '2026-03-17 03:33:18');

-- ----------------------------
-- Table structure for vote_record
-- ----------------------------
DROP TABLE IF EXISTS `vote_record`;
CREATE TABLE `vote_record`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `vote_id` bigint NOT NULL COMMENT '投票ID',
  `item_id` bigint NOT NULL COMMENT '评比项ID',
  `user_id` bigint NOT NULL COMMENT '投票人ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_vote_record_vote`(`vote_id` ASC) USING BTREE,
  INDEX `idx_vote_record_user`(`user_id` ASC) USING BTREE,
  INDEX `idx_vote_record_vote_user`(`vote_id` ASC, `user_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 95 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '投票记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of vote_record
-- ----------------------------
INSERT INTO `vote_record` VALUES (1, 1, 1, 10, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (2, 1, 1, 11, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (3, 1, 2, 12, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (4, 1, 2, 13, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (5, 1, 3, 14, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (6, 1, 3, 15, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (7, 1, 4, 16, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (8, 1, 1, 17, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (9, 1, 2, 18, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (10, 1, 3, 19, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (11, 2, 5, 10, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (12, 2, 6, 11, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (13, 2, 7, 12, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (14, 2, 5, 13, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (15, 2, 6, 14, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (16, 2, 7, 15, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (17, 2, 5, 16, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (18, 2, 6, 17, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (19, 2, 7, 18, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (20, 2, 5, 19, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (21, 3, 8, 10, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (22, 3, 9, 11, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (23, 3, 10, 12, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (24, 3, 8, 13, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (25, 3, 9, 14, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (26, 3, 10, 15, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (27, 3, 8, 16, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (28, 3, 9, 17, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (29, 3, 10, 18, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (30, 3, 8, 19, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (31, 4, 11, 14, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (32, 4, 12, 15, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (33, 4, 13, 16, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (34, 4, 14, 17, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (35, 4, 11, 18, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (36, 4, 12, 19, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (37, 4, 13, 20, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (38, 4, 14, 21, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (39, 4, 11, 22, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (40, 4, 12, 23, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (41, 5, 15, 14, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (42, 5, 16, 15, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (43, 5, 17, 16, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (44, 5, 18, 17, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (45, 5, 15, 18, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (46, 5, 16, 19, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (47, 5, 17, 20, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (48, 5, 18, 21, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (49, 5, 15, 22, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (50, 5, 16, 23, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (51, 6, 19, 18, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (52, 6, 20, 19, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (53, 6, 21, 20, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (54, 6, 19, 21, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (55, 6, 20, 22, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (56, 6, 21, 23, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (57, 6, 19, 24, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (58, 6, 20, 25, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (59, 6, 21, 26, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (60, 6, 19, 27, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (61, 7, 22, 18, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (62, 7, 23, 19, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (63, 7, 24, 20, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (64, 7, 22, 21, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (65, 7, 23, 22, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (66, 7, 24, 23, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (67, 7, 22, 24, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (68, 7, 23, 25, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (69, 7, 24, 26, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (70, 7, 22, 27, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (71, 8, 25, 18, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (72, 8, 26, 19, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (73, 8, 27, 20, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (74, 8, 25, 21, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (75, 8, 26, 22, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (76, 8, 27, 23, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (77, 8, 25, 24, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (78, 8, 26, 25, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (79, 8, 27, 26, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (80, 8, 25, 27, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (81, 9, 28, 22, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (82, 9, 29, 23, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (83, 9, 30, 24, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (84, 9, 28, 25, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (85, 9, 29, 26, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (86, 9, 30, 27, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (87, 9, 28, 28, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (88, 9, 29, 29, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (89, 9, 30, 10, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (90, 9, 28, 11, '2026-03-17 03:33:18');
INSERT INTO `vote_record` VALUES (94, 1, 1, 10, '2026-03-17 23:17:58');

-- ----------------------------
-- Table structure for vote_token
-- ----------------------------
DROP TABLE IF EXISTS `vote_token`;
CREATE TABLE `vote_token`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `vote_id` bigint NOT NULL COMMENT '投票ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `token_hash` char(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '令牌哈希(SHA-256)',
  `fingerprint_hash` char(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '行为指纹哈希(SHA-256)',
  `captcha_question` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '验证码题目',
  `captcha_answer_hash` char(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '验证码答案哈希(SHA-256)',
  `captcha_expires_at` datetime NULL DEFAULT NULL COMMENT '验证码过期时间',
  `expires_at` datetime NOT NULL COMMENT '令牌过期时间',
  `used_at` datetime NULL DEFAULT NULL COMMENT '令牌使用时间（单次有效）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_vote_token`(`vote_id`, `user_id`, `token_hash`) USING BTREE,
  INDEX `idx_vote_token_fingerprint`(`vote_id`, `fingerprint_hash`) USING BTREE,
  INDEX `idx_vote_token_expires`(`expires_at`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '投票匿名令牌表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for vote_risk_log
-- ----------------------------
DROP TABLE IF EXISTS `vote_risk_log`;
CREATE TABLE `vote_risk_log`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `vote_id` bigint NOT NULL COMMENT '投票ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `token_hash` char(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '令牌哈希(SHA-256)',
  `fingerprint_hash` char(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '行为指纹哈希(SHA-256)',
  `risk_score` int NOT NULL COMMENT '风险分',
  `reason` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '触发原因',
  `passed` tinyint NOT NULL DEFAULT 0 COMMENT '是否通过验证码/校验',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_vote_risk_vote`(`vote_id`) USING BTREE,
  INDEX `idx_vote_risk_time`(`create_time`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '投票风控日志' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for vote_ai_review
-- ----------------------------
DROP TABLE IF EXISTS `vote_ai_review`;
CREATE TABLE `vote_ai_review`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `vote_id` bigint NOT NULL COMMENT '投票ID（唯一）',
  `user_id` bigint NOT NULL COMMENT '生成者用户ID',
  `ai_text` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT 'AI点评文本',
  `model` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '模型名称',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_vote_ai_review`(`vote_id`) USING BTREE,
  INDEX `idx_vote_ai_review_user`(`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = 'AI点评缓存表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of vote_token
-- ----------------------------
INSERT INTO `vote_token` VALUES (1, 1, 10, 'aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa', 'bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb', '20 + 20 = ?', 'cccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc', '2026-03-17 03:35:18', '2026-03-17 03:39:18', '2026-03-17 03:37:18', '2026-03-17 03:33:18');
INSERT INTO `vote_token` VALUES (2, 1, 11, 'dddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddd', 'eeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeee', NULL, NULL, NULL, '2026-03-17 03:39:18', NULL, '2026-03-17 03:33:18');
INSERT INTO `vote_token` VALUES (3, 2, 14, 'ffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffff', '1111111111111111111111111111111111111111111111111111111111111111', '25 + 30 = ?', '2222222222222222222222222222222222222222222222222222222222222222', '2026-03-17 03:35:18', '2026-03-17 03:39:18', '2026-03-17 03:37:18', '2026-03-17 03:33:18');

-- ----------------------------
-- Records of vote_risk_log
-- ----------------------------
INSERT INTO `vote_risk_log` VALUES (1, 1, 10, 'aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa', 'bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb', 80, 'risk_captcha', 0, '2026-03-17 03:33:20');
INSERT INTO `vote_risk_log` VALUES (2, 1, 10, 'aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa', 'bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb', 90, 'captcha_wrong', 0, '2026-03-17 03:33:45');
INSERT INTO `vote_risk_log` VALUES (3, 1, 10, 'aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa', 'bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb', 50, 'submit_ok', 1, '2026-03-17 03:34:10');
INSERT INTO `vote_risk_log` VALUES (4, 2, 14, 'ffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffff', '1111111111111111111111111111111111111111111111111111111111111111', 75, 'risk_captcha', 0, '2026-03-17 03:33:25');

-- ----------------------------
-- Records of vote_ai_review
-- ----------------------------
INSERT INTO `vote_ai_review` VALUES (1, 1, 2, '总体评价：本次投票整体参与度较高，各评比项在不同时间段均有稳定增长。票数领先的评比项可能与其内容表达更贴近同学认同、以及阶段性集中投票有关。异常投票检测未发现极端突刺，整体分布较为合理。建议在公示时补充简短投票依据，让同学理解评选标准。', 'qwen', '2026-03-17 03:33:18', '2026-03-17 03:33:18');
INSERT INTO `vote_ai_review` VALUES (2, 2, 2, '总体评价：本次投票节奏清晰，票数增长呈现先稳后升的特点。得票领先的评比项在临近阶段获得了更多关注，可能与班会宣传或信息扩散有关。异常检测提示为轻度集中度波动，但未达到明显刷票阈值。建议公示时结合时间节点说明评选动态，增强透明度。', 'qwen', '2026-03-17 03:33:18', '2026-03-17 03:33:18');

-- ----------------------------
-- Table structure for vote_feedback
-- ----------------------------
DROP TABLE IF EXISTS `vote_feedback`;
CREATE TABLE `vote_feedback`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `vote_id` bigint NOT NULL COMMENT '关联投票ID',
  `user_id` bigint NOT NULL COMMENT '提交人用户ID',
  `content` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '反馈内容',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_vote_feedback_vote`(`vote_id` ASC) USING BTREE,
  INDEX `idx_vote_feedback_time`(`create_time` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '学生投票反馈表' ROW_FORMAT = Dynamic;

SET FOREIGN_KEY_CHECKS = 1;
