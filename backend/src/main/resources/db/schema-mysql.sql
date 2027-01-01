
CREATE DATABASE `tenonadmin` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;
USE `tenonadmin`;
CREATE TABLE `sys_resources` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'Primary key ID',
  `name` varchar(100) DEFAULT NULL COMMENT 'Resource name (menu name or button name)',
  `type` varchar(50) DEFAULT NULL COMMENT 'Resource type: menu, button',
  `url` varchar(200) DEFAULT NULL COMMENT 'Backend API path used to build the dynamic Shiro filter chain',
  `permission` varchar(100) DEFAULT NULL COMMENT 'Permission key (e.g. user:add) used for Shiro permission checks',
  `route` varchar(200) DEFAULT NULL COMMENT 'Frontend Vue route path, used by menu resources only',
  `parent_id` bigint DEFAULT '0' COMMENT 'Parent resource ID; 0 means a top-level menu',
  `sort` int DEFAULT '0' COMMENT 'Sort order among siblings; smaller values appear first',
  `external` tinyint DEFAULT '0' COMMENT 'Whether this is an external link: 0 no, 1 yes',
  `available` tinyint DEFAULT '0' COMMENT 'Whether this resource is enabled: 0 disabled, 1 enabled',
  `icon` varchar(100) DEFAULT NULL COMMENT 'Menu icon',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'Creation time',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'Last update time',
  PRIMARY KEY (`id`),
  KEY `idx_sys_resource_parent_id` (`parent_id`)
  ) ENGINE=InnoDB AUTO_INCREMENT=23 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='System resources (menus, buttons, and permissions)';
INSERT INTO `sys_resources` (`id`, `name`, `type`, `url`, `permission`, `route`, `parent_id`, `sort`, `external`, `available`, `icon`, `create_time`, `update_time`) VALUES (1, 'User Management', 'menu', '', '', '', 22, 1, 0, 1, 'Users', '2026-12-25 16:53:24', '2026-12-31 17:46:34');
INSERT INTO `sys_resources` (`id`, `name`, `type`, `url`, `permission`, `route`, `parent_id`, `sort`, `external`, `available`, `icon`, `create_time`, `update_time`) VALUES (2, 'User List', 'menu', '/api/system/users', 'users', '/system/users', 1, 1, 0, 1, 'UserCog', '2026-12-25 16:53:24', '2026-12-25 18:05:24');
INSERT INTO `sys_resources` (`id`, `name`, `type`, `url`, `permission`, `route`, `parent_id`, `sort`, `external`, `available`, `icon`, `create_time`, `update_time`) VALUES (3, 'Add User', 'button', NULL, 'user:add', NULL, 2, 2, 0, 1, NULL, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO `sys_resources` (`id`, `name`, `type`, `url`, `permission`, `route`, `parent_id`, `sort`, `external`, `available`, `icon`, `create_time`, `update_time`) VALUES (4, 'Batch Delete Users', 'button', NULL, 'user:batchDelete', NULL, 2, 3, 0, 1, NULL, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO `sys_resources` (`id`, `name`, `type`, `url`, `permission`, `route`, `parent_id`, `sort`, `external`, `available`, `icon`, `create_time`, `update_time`) VALUES (5, 'Edit User', 'button', NULL, 'user:edit', NULL, 2, 4, 0, 1, NULL, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO `sys_resources` (`id`, `name`, `type`, `url`, `permission`, `route`, `parent_id`, `sort`, `external`, `available`, `icon`, `create_time`, `update_time`) VALUES (6, 'Delete User', 'button', NULL, 'user:delete', NULL, 2, 5, 0, 1, NULL, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO `sys_resources` (`id`, `name`, `type`, `url`, `permission`, `route`, `parent_id`, `sort`, `external`, `available`, `icon`, `create_time`, `update_time`) VALUES (7, 'Assign User Roles', 'button', NULL, 'user:allotRole', NULL, 2, 6, 0, 1, NULL, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO `sys_resources` (`id`, `name`, `type`, `url`, `permission`, `route`, `parent_id`, `sort`, `external`, `available`, `icon`, `create_time`, `update_time`) VALUES (8, 'System Settings', 'menu', '', '', '', 22, 2, 0, 1, 'Settings', '2026-12-25 16:53:24', '2026-12-31 17:46:52');
INSERT INTO `sys_resources` (`id`, `name`, `type`, `url`, `permission`, `route`, `parent_id`, `sort`, `external`, `available`, `icon`, `create_time`, `update_time`) VALUES (9, 'Resource Management', 'menu', '/api/system/resources', 'resources', '/system/resources', 8, 1, 0, 1, 'ListTree', '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO `sys_resources` (`id`, `name`, `type`, `url`, `permission`, `route`, `parent_id`, `sort`, `external`, `available`, `icon`, `create_time`, `update_time`) VALUES (10, 'Add Resource', 'button', NULL, 'resource:add', NULL, 9, 2, 0, 1, NULL, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO `sys_resources` (`id`, `name`, `type`, `url`, `permission`, `route`, `parent_id`, `sort`, `external`, `available`, `icon`, `create_time`, `update_time`) VALUES (11, 'Batch Delete Resources', 'button', NULL, 'resource:batchDelete', NULL, 9, 3, 0, 1, NULL, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO `sys_resources` (`id`, `name`, `type`, `url`, `permission`, `route`, `parent_id`, `sort`, `external`, `available`, `icon`, `create_time`, `update_time`) VALUES (12, 'Edit Resource', 'button', NULL, 'resource:edit', NULL, 9, 4, 0, 1, NULL, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO `sys_resources` (`id`, `name`, `type`, `url`, `permission`, `route`, `parent_id`, `sort`, `external`, `available`, `icon`, `create_time`, `update_time`) VALUES (13, 'Delete Resource', 'button', NULL, 'resource:delete', NULL, 9, 5, 0, 1, NULL, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO `sys_resources` (`id`, `name`, `type`, `url`, `permission`, `route`, `parent_id`, `sort`, `external`, `available`, `icon`, `create_time`, `update_time`) VALUES (14, 'Role Management', 'menu', '/api/system/roles', 'roles', '/system/roles', 8, 2, 0, 1, 'ShieldCheck', '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO `sys_resources` (`id`, `name`, `type`, `url`, `permission`, `route`, `parent_id`, `sort`, `external`, `available`, `icon`, `create_time`, `update_time`) VALUES (15, 'Add Role', 'button', NULL, 'role:add', NULL, 14, 2, 0, 1, NULL, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO `sys_resources` (`id`, `name`, `type`, `url`, `permission`, `route`, `parent_id`, `sort`, `external`, `available`, `icon`, `create_time`, `update_time`) VALUES (16, 'Batch Delete Roles', 'button', NULL, 'role:batchDelete', NULL, 14, 3, 0, 1, NULL, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO `sys_resources` (`id`, `name`, `type`, `url`, `permission`, `route`, `parent_id`, `sort`, `external`, `available`, `icon`, `create_time`, `update_time`) VALUES (17, 'Edit Role', 'button', NULL, 'role:edit', NULL, 14, 4, 0, 1, NULL, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO `sys_resources` (`id`, `name`, `type`, `url`, `permission`, `route`, `parent_id`, `sort`, `external`, `available`, `icon`, `create_time`, `update_time`) VALUES (18, 'Delete Role', 'button', NULL, 'role:delete', NULL, 14, 5, 0, 1, NULL, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO `sys_resources` (`id`, `name`, `type`, `url`, `permission`, `route`, `parent_id`, `sort`, `external`, `available`, `icon`, `create_time`, `update_time`) VALUES (19, 'Assign Role Resources', 'button', NULL, 'role:allotResource', NULL, 14, 6, 0, 1, NULL, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO `sys_resources` (`id`, `name`, `type`, `url`, `permission`, `route`, `parent_id`, `sort`, `external`, `available`, `icon`, `create_time`, `update_time`) VALUES (20, 'System Monitor', 'menu', '', '', '', 22, 3, 0, 1, 'Activity', '2026-12-25 16:53:24', '2026-12-31 17:47:08');
INSERT INTO `sys_resources` (`id`, `name`, `type`, `url`, `permission`, `route`, `parent_id`, `sort`, `external`, `available`, `icon`, `create_time`, `update_time`) VALUES (21, 'System Info', 'menu', '/api/system/info', 'system:info', '/system/info', 20, 1, 0, 1, 'Info', '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO `sys_resources` (`id`, `name`, `type`, `url`, `permission`, `route`, `parent_id`, `sort`, `external`, `available`, `icon`, `create_time`, `update_time`) VALUES (22, 'System Management', 'menu', '', '', '', 0, 0, 0, 1, 'Settings', '2026-12-31 17:46:23', '2026-12-31 17:46:23');
CREATE TABLE `sys_role` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'Primary key ID',
  `name` varchar(100) DEFAULT NULL COMMENT 'Role name (role identifier), e.g. role:root',
  `description` varchar(100) DEFAULT NULL COMMENT 'Role description',
  `available` tinyint DEFAULT '0' COMMENT 'Whether this role is enabled: 0 disabled, 1 enabled',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'Creation time',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'Last update time',
  PRIMARY KEY (`id`)
  ) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='System roles';
INSERT INTO `sys_role` (`id`, `name`, `description`, `available`, `create_time`, `update_time`) VALUES (1, 'role:root', 'Super Admin', 1, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO `sys_role` (`id`, `name`, `description`, `available`, `create_time`, `update_time`) VALUES (2, 'role:admin', 'Admin', 1, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
CREATE TABLE `sys_role_resources` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'Primary key ID',
  `role_id` bigint NOT NULL COMMENT 'Role ID, references sys_role.id',
  `resources_id` bigint NOT NULL COMMENT 'Resource ID, references sys_resources.id',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'Creation time',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'Last update time',
  PRIMARY KEY (`id`)
  ) ENGINE=InnoDB AUTO_INCREMENT=81 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Role-resource associations (role grants)';
INSERT INTO `sys_role_resources` (`id`, `role_id`, `resources_id`, `create_time`, `update_time`) VALUES (1, 1, 1, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO `sys_role_resources` (`id`, `role_id`, `resources_id`, `create_time`, `update_time`) VALUES (2, 1, 8, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO `sys_role_resources` (`id`, `role_id`, `resources_id`, `create_time`, `update_time`) VALUES (3, 1, 20, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO `sys_role_resources` (`id`, `role_id`, `resources_id`, `create_time`, `update_time`) VALUES (4, 1, 2, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO `sys_role_resources` (`id`, `role_id`, `resources_id`, `create_time`, `update_time`) VALUES (5, 1, 3, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO `sys_role_resources` (`id`, `role_id`, `resources_id`, `create_time`, `update_time`) VALUES (6, 1, 4, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO `sys_role_resources` (`id`, `role_id`, `resources_id`, `create_time`, `update_time`) VALUES (7, 1, 5, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO `sys_role_resources` (`id`, `role_id`, `resources_id`, `create_time`, `update_time`) VALUES (8, 1, 6, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO `sys_role_resources` (`id`, `role_id`, `resources_id`, `create_time`, `update_time`) VALUES (9, 1, 7, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO `sys_role_resources` (`id`, `role_id`, `resources_id`, `create_time`, `update_time`) VALUES (10, 1, 9, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO `sys_role_resources` (`id`, `role_id`, `resources_id`, `create_time`, `update_time`) VALUES (11, 1, 14, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO `sys_role_resources` (`id`, `role_id`, `resources_id`, `create_time`, `update_time`) VALUES (12, 1, 10, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO `sys_role_resources` (`id`, `role_id`, `resources_id`, `create_time`, `update_time`) VALUES (13, 1, 11, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO `sys_role_resources` (`id`, `role_id`, `resources_id`, `create_time`, `update_time`) VALUES (14, 1, 12, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO `sys_role_resources` (`id`, `role_id`, `resources_id`, `create_time`, `update_time`) VALUES (15, 1, 13, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO `sys_role_resources` (`id`, `role_id`, `resources_id`, `create_time`, `update_time`) VALUES (16, 1, 15, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO `sys_role_resources` (`id`, `role_id`, `resources_id`, `create_time`, `update_time`) VALUES (17, 1, 16, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO `sys_role_resources` (`id`, `role_id`, `resources_id`, `create_time`, `update_time`) VALUES (18, 1, 17, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO `sys_role_resources` (`id`, `role_id`, `resources_id`, `create_time`, `update_time`) VALUES (19, 1, 18, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO `sys_role_resources` (`id`, `role_id`, `resources_id`, `create_time`, `update_time`) VALUES (20, 1, 19, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO `sys_role_resources` (`id`, `role_id`, `resources_id`, `create_time`, `update_time`) VALUES (21, 1, 21, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO `sys_role_resources` (`id`, `role_id`, `resources_id`, `create_time`, `update_time`) VALUES (70, 2, 1, '2026-12-26 10:16:30', '2026-12-26 10:16:30');
INSERT INTO `sys_role_resources` (`id`, `role_id`, `resources_id`, `create_time`, `update_time`) VALUES (71, 2, 2, '2026-12-26 10:16:30', '2026-12-26 10:16:30');
INSERT INTO `sys_role_resources` (`id`, `role_id`, `resources_id`, `create_time`, `update_time`) VALUES (72, 2, 9, '2026-12-26 10:16:30', '2026-12-26 10:16:30');
INSERT INTO `sys_role_resources` (`id`, `role_id`, `resources_id`, `create_time`, `update_time`) VALUES (73, 2, 21, '2026-12-26 10:16:30', '2026-12-26 10:16:30');
INSERT INTO `sys_role_resources` (`id`, `role_id`, `resources_id`, `create_time`, `update_time`) VALUES (74, 2, 8, '2026-12-26 10:16:30', '2026-12-26 10:16:30');
INSERT INTO `sys_role_resources` (`id`, `role_id`, `resources_id`, `create_time`, `update_time`) VALUES (75, 2, 10, '2026-12-26 10:16:30', '2026-12-26 10:16:30');
INSERT INTO `sys_role_resources` (`id`, `role_id`, `resources_id`, `create_time`, `update_time`) VALUES (76, 2, 14, '2026-12-26 10:16:30', '2026-12-26 10:16:30');
INSERT INTO `sys_role_resources` (`id`, `role_id`, `resources_id`, `create_time`, `update_time`) VALUES (77, 2, 15, '2026-12-26 10:16:30', '2026-12-26 10:16:30');
INSERT INTO `sys_role_resources` (`id`, `role_id`, `resources_id`, `create_time`, `update_time`) VALUES (78, 2, 20, '2026-12-26 10:16:30', '2026-12-26 10:16:30');
INSERT INTO `sys_role_resources` (`id`, `role_id`, `resources_id`, `create_time`, `update_time`) VALUES (79, 2, 5, '2026-12-26 10:16:30', '2026-12-26 10:16:30');
INSERT INTO `sys_role_resources` (`id`, `role_id`, `resources_id`, `create_time`, `update_time`) VALUES (80, 2, 7, '2026-12-26 10:16:30', '2026-12-26 10:16:30');
CREATE TABLE `sys_user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'Primary key ID',
  `username` varchar(100) DEFAULT NULL COMMENT 'Login username',
  `password` varchar(255) DEFAULT NULL COMMENT 'Login password (supports legacy AES ciphertext and $SHA256$salt$hash format)',
  `nickname` varchar(30) DEFAULT '' COMMENT 'Nickname',
  `mobile` varchar(30) DEFAULT NULL COMMENT 'Mobile phone number',
  `email` varchar(100) DEFAULT NULL COMMENT 'Email address',
  `qq` varchar(20) DEFAULT NULL COMMENT 'QQ number',
  `birthday` date DEFAULT NULL COMMENT 'Birth date',
  `gender` tinyint DEFAULT NULL COMMENT 'Gender',
  `avatar` varchar(255) DEFAULT NULL COMMENT 'Avatar URL',
  `user_type` varchar(20) DEFAULT 'ADMIN' COMMENT 'User type: ROOT super admin, ADMIN administrator, USER regular user',
  `reg_ip` varchar(30) DEFAULT NULL COMMENT 'Registration IP address',
  `last_login_ip` varchar(30) DEFAULT NULL COMMENT 'Last login IP address',
  `last_login_time` datetime DEFAULT NULL COMMENT 'Last login time',
  `login_count` int DEFAULT '0' COMMENT 'Login count',
  `remark` varchar(100) DEFAULT NULL COMMENT 'User remarks',
  `status` int DEFAULT '1' COMMENT 'User status: 0 disabled, 1 enabled',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'Registration time',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'Last update time',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='System users';
INSERT INTO `sys_user` (`id`, `username`, `password`, `nickname`, `mobile`, `email`, `qq`, `birthday`, `gender`, `avatar`, `user_type`, `reg_ip`, `last_login_ip`, `last_login_time`, `login_count`, `remark`, `status`, `create_time`, `update_time`) VALUES (1, 'root', '$SHA256$23dc5e3068f0426d$7a3846c4ecfce8714812e21935776c591a19bb3ebcc090b21724d7e206d3f8f4', 'Super Admin', '15151551516', 'super@a.com', '843977358', NULL, NULL, 'https://static.zhyd.me/static/img/favicon.ico', 'ROOT', NULL, '0:0:0:0:0:0:0:1', '2026-12-31 23:21:25', 390, NULL, 1, '2026-12-25 16:53:24', '2026-12-25 23:13:06');
INSERT INTO `sys_user` (`id`, `username`, `password`, `nickname`, `mobile`, `email`, `qq`, `birthday`, `gender`, `avatar`, `user_type`, `reg_ip`, `last_login_ip`, `last_login_time`, `login_count`, `remark`, `status`, `create_time`, `update_time`) VALUES (2, 'admin', '$SHA256$f7c74719a6ca4f05$7f5be2d7c081d4e47420c9a6a9e89378054ffb412b44d61658359d650d95e9e7', 'Admin', '15151551516', 'admin@a.com', '843977358', NULL, NULL, NULL, 'ADMIN', NULL, '[0:0:0:0:0:0:0:1]', '2026-12-26 10:16:06', 21, NULL, 1, '2026-12-25 16:53:24', '2026-12-25 23:12:53');
CREATE TABLE `sys_user_role` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'Primary key ID',
  `user_id` bigint NOT NULL COMMENT 'User ID, references sys_user.id',
  `role_id` bigint NOT NULL COMMENT 'Role ID, references sys_role.id',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'Creation time',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'Last update time',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='User-role associations';
INSERT INTO `sys_user_role` (`id`, `user_id`, `role_id`, `create_time`, `update_time`) VALUES (1, 1, 1, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO `sys_user_role` (`id`, `user_id`, `role_id`, `create_time`, `update_time`) VALUES (2, 2, 2, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
