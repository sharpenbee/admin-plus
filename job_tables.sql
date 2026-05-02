-- ----------------------------
-- 定时任务表
-- ----------------------------
DROP TABLE IF EXISTS `sys_job`;
CREATE TABLE `sys_job` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '任务ID',
  `job_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '任务名称',
  `cron_expression` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT 'cron表达式',
  `execute_class` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '执行类全限定名',
  `method_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT 'execute' COMMENT '执行方法名',
  `method_params` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '方法参数，多个用逗号分隔',
  `status` int NOT NULL DEFAULT 2 COMMENT '状态：1-运行中，2-已停止',
  `is_concurrent` int NOT NULL DEFAULT 2 COMMENT '是否允许并发：1-允许，2-禁止',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '备注',
  `create_by` bigint DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` bigint DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_job_name` (`job_name`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '定时任务表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- 任务执行日志表
-- ----------------------------
DROP TABLE IF EXISTS `sys_job_log`;
CREATE TABLE `sys_job_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `job_id` bigint NOT NULL COMMENT '任务ID',
  `job_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '任务名称',
  `execute_class` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '执行类全限定名',
  `cron_expression` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT 'cron表达式',
  `execute_time` datetime DEFAULT NULL COMMENT '执行时间',
  `execute_status` int NOT NULL DEFAULT 1 COMMENT '执行状态：1-成功，2-失败',
  `error_msg` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin COMMENT '错误消息',
  `cost_time` bigint DEFAULT 0 COMMENT '耗时（毫秒）',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_job_id` (`job_id`) USING BTREE,
  KEY `idx_job_name` (`job_name`) USING BTREE,
  KEY `idx_execute_time` (`execute_time`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '任务执行日志表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- 菜单配置 - 定时任务管理
-- ----------------------------
-- 获取菜单表中最大的ID，用于生成新菜单ID
SET @max_menu_id = (SELECT COALESCE(MAX(id), 0) FROM sys_menu);

-- 定时任务管理目录 (在系统管理目录下)
-- 先查找 系统管理 的ID，假设系统管理的 parent_id 是 0
-- 这里我们假设系统管理的ID是 1，你可以根据实际情况修改
SET @system_parent_id = 1;

-- 定时任务管理菜单
INSERT INTO `sys_menu` VALUES (@max_menu_id + 1, @system_parent_id, 1, '定时任务管理', 'system/job/page', 'system:job:list', 10, 'fa fa-tasks', 1, NOW());

-- 任务执行日志菜单
INSERT INTO `sys_menu` VALUES (@max_menu_id + 2, @system_parent_id, 1, '任务执行日志', 'system/jobLog/page', 'system:jobLog:list', 11, 'fa fa-file-text-o', 1, NOW());

-- 定时任务管理按钮权限
INSERT INTO `sys_menu` VALUES (@max_menu_id + 3, @max_menu_id + 1, 2, '查看', NULL, 'system:job:list:view', 1, NULL, 1, NOW());
INSERT INTO `sys_menu` VALUES (@max_menu_id + 4, @max_menu_id + 1, 2, '新增', NULL, 'system:job:list:add', 2, NULL, 1, NOW());
INSERT INTO `sys_menu` VALUES (@max_menu_id + 5, @max_menu_id + 1, 2, '编辑', NULL, 'system:job:list:edit', 3, NULL, 1, NOW());
INSERT INTO `sys_menu` VALUES (@max_menu_id + 6, @max_menu_id + 1, 2, '删除', NULL, 'system:job:list:del', 4, NULL, 1, NOW());
INSERT INTO `sys_menu` VALUES (@max_menu_id + 7, @max_menu_id + 1, 2, '启动', NULL, 'system:job:list:start', 5, NULL, 1, NOW());
INSERT INTO `sys_menu` VALUES (@max_menu_id + 8, @max_menu_id + 1, 2, '停止', NULL, 'system:job:list:stop', 6, NULL, 1, NOW());
INSERT INTO `sys_menu` VALUES (@max_menu_id + 9, @max_menu_id + 1, 2, '执行', NULL, 'system:job:list:run', 7, NULL, 1, NOW());

-- 任务执行日志按钮权限
INSERT INTO `sys_menu` VALUES (@max_menu_id + 10, @max_menu_id + 2, 2, '查看', NULL, 'system:jobLog:list:view', 1, NULL, 1, NOW());
INSERT INTO `sys_menu` VALUES (@max_menu_id + 11, @max_menu_id + 2, 2, '删除', NULL, 'system:jobLog:list:del', 2, NULL, 1, NOW());
INSERT INTO `sys_menu` VALUES (@max_menu_id + 12, @max_menu_id + 2, 2, '清空', NULL, 'system:jobLog:list:clean', 3, NULL, 1, NOW());

-- 给超级管理员角色（ID=1）分配定时任务管理的权限
INSERT INTO `sys_role_menu` (menu_id, role_id, create_by, create_time) VALUES
(@max_menu_id + 1, 1, 1, NOW()),
(@max_menu_id + 2, 1, 1, NOW()),
(@max_menu_id + 3, 1, 1, NOW()),
(@max_menu_id + 4, 1, 1, NOW()),
(@max_menu_id + 5, 1, 1, NOW()),
(@max_menu_id + 6, 1, 1, NOW()),
(@max_menu_id + 7, 1, 1, NOW()),
(@max_menu_id + 8, 1, 1, NOW()),
(@max_menu_id + 9, 1, 1, NOW()),
(@max_menu_id + 10, 1, 1, NOW()),
(@max_menu_id + 11, 1, 1, NOW()),
(@max_menu_id + 12, 1, 1, NOW());
