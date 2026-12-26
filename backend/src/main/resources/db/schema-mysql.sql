-- Tenon Admin schema (MySQL 8), migrated from shiro/docs/db/shiro.sql.
-- Import into database `tenonadmin` (or change datasource URL in config-mysql.yml).

-- ----------------------------
-- Drop existing tables in dependency order (child tables before parent tables)
-- ----------------------------
DROP TABLE IF EXISTS sys_user_role;
DROP TABLE IF EXISTS sys_role_resources;
DROP TABLE IF EXISTS sys_user;
DROP TABLE IF EXISTS sys_role;
DROP TABLE IF EXISTS sys_resources;

-- ----------------------------
-- System resources: menus, buttons, and permission keys
-- ----------------------------
CREATE TABLE sys_resources (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'Primary key ID',
  name VARCHAR(100) DEFAULT NULL COMMENT 'Resource name (menu or button label)',
  type VARCHAR(50) DEFAULT NULL COMMENT 'Resource type: menu or button',
  url VARCHAR(200) DEFAULT NULL COMMENT 'Backend API path used to build Shiro dynamic permission filter chains',
  permission VARCHAR(100) DEFAULT NULL COMMENT 'Permission key (e.g. user:add) used by Shiro permission checks',
  route VARCHAR(200) DEFAULT NULL COMMENT 'Frontend Vue route path, only for menu resources',
  parent_id BIGINT DEFAULT 0 COMMENT 'Parent resource ID; 0 means a top-level menu',
  sort INT DEFAULT 0 COMMENT 'Sort order among siblings; smaller values appear first',
  external TINYINT DEFAULT 0 COMMENT 'External link flag: 0 no, 1 yes',
  available TINYINT DEFAULT 0 COMMENT 'Availability: 0 disabled, 1 enabled',
  icon VARCHAR(100) DEFAULT NULL COMMENT 'Menu icon',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT 'Creation time',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT 'Update time',
  PRIMARY KEY (id),
  KEY idx_sys_resource_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='System resources (menus, buttons, and permissions)';

-- ----------------------------
-- System roles
-- ----------------------------
CREATE TABLE sys_role (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'Primary key ID',
  name VARCHAR(100) DEFAULT NULL COMMENT 'Role name / identifier, e.g. role:root',
  description VARCHAR(100) DEFAULT NULL COMMENT 'Role description',
  available TINYINT DEFAULT 0 COMMENT 'Availability: 0 disabled, 1 enabled',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT 'Creation time',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT 'Update time',
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='System roles';

-- ----------------------------
-- Role-resource mapping (role authorization)
-- ----------------------------
CREATE TABLE sys_role_resources (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'Primary key ID',
  role_id BIGINT NOT NULL COMMENT 'Role ID, references sys_role.id',
  resources_id BIGINT NOT NULL COMMENT 'Resource ID, references sys_resources.id',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT 'Creation time',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT 'Update time',
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Role-resource mapping (role authorization)';

-- ----------------------------
-- System users
-- ----------------------------
CREATE TABLE sys_user (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'Primary key ID',
  username VARCHAR(100) DEFAULT NULL COMMENT 'Login username',
  password VARCHAR(255) DEFAULT NULL COMMENT 'Login password (compatible with legacy AES ciphertext and new $SHA256$salt$hash format)',
  nickname VARCHAR(30) DEFAULT '' COMMENT 'Nickname',
  mobile VARCHAR(30) DEFAULT NULL COMMENT 'Mobile number',
  email VARCHAR(100) DEFAULT NULL COMMENT 'Email address',
  qq VARCHAR(20) DEFAULT NULL COMMENT 'QQ number',
  birthday DATE DEFAULT NULL COMMENT 'Birthday',
  gender TINYINT DEFAULT NULL COMMENT 'Gender',
  avatar VARCHAR(255) DEFAULT NULL COMMENT 'Avatar URL',
  user_type VARCHAR(20) DEFAULT 'ADMIN' COMMENT 'User type: ROOT super admin, ADMIN administrator, USER regular user',
  reg_ip VARCHAR(30) DEFAULT NULL COMMENT 'Registration IP',
  last_login_ip VARCHAR(30) DEFAULT NULL COMMENT 'Last login IP',
  last_login_time DATETIME DEFAULT NULL COMMENT 'Last login time',
  login_count INT DEFAULT 0 COMMENT 'Login count',
  remark VARCHAR(100) DEFAULT NULL COMMENT 'User remarks',
  status INT DEFAULT 1 COMMENT 'User status: 0 disabled, 1 enabled',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT 'Registration time',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT 'Update time',
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='System users';

-- ----------------------------
-- User-role mapping
-- ----------------------------
CREATE TABLE sys_user_role (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'Primary key ID',
  user_id BIGINT NOT NULL COMMENT 'User ID, references sys_user.id',
  role_id BIGINT NOT NULL COMMENT 'Role ID, references sys_role.id',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT 'Creation time',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT 'Update time',
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='User-role mapping';

-- ----------------------------
-- Initial menus and permissions
-- ----------------------------
INSERT INTO sys_resources (id, name, type, url, permission, route, parent_id, sort, external, available, icon) VALUES
  (1, 'User Management', 'menu', NULL, NULL, NULL, 0, 1, 0, 1, 'Users'),
  (2, 'User List', 'menu', '/api/system/users', 'users', '/system/users', 1, 1, 0, 1, 'UserCog'),
  (3, 'Add User', 'button', NULL, 'user:add', NULL, 2, 2, 0, 1, NULL),
  (4, 'Batch Delete Users', 'button', NULL, 'user:batchDelete', NULL, 2, 3, 0, 1, NULL),
  (5, 'Edit User', 'button', NULL, 'user:edit', NULL, 2, 4, 0, 1, NULL),
  (6, 'Delete User', 'button', NULL, 'user:delete', NULL, 2, 5, 0, 1, NULL),
  (7, 'Assign User Roles', 'button', NULL, 'user:allotRole', NULL, 2, 6, 0, 1, NULL),
  (8, 'System Settings', 'menu', NULL, NULL, NULL, 0, 2, 0, 1, 'Settings'),
  (9, 'Resource Management', 'menu', '/api/system/resources', 'resources', '/system/resources', 8, 1, 0, 1, 'ListTree'),
  (10, 'Add Resource', 'button', NULL, 'resource:add', NULL, 9, 2, 0, 1, NULL),
  (11, 'Batch Delete Resources', 'button', NULL, 'resource:batchDelete', NULL, 9, 3, 0, 1, NULL),
  (12, 'Edit Resource', 'button', NULL, 'resource:edit', NULL, 9, 4, 0, 1, NULL),
  (13, 'Delete Resource', 'button', NULL, 'resource:delete', NULL, 9, 5, 0, 1, NULL),
  (14, 'Role Management', 'menu', '/api/system/roles', 'roles', '/system/roles', 8, 2, 0, 1, 'ShieldCheck'),
  (15, 'Add Role', 'button', NULL, 'role:add', NULL, 14, 2, 0, 1, NULL),
  (16, 'Batch Delete Roles', 'button', NULL, 'role:batchDelete', NULL, 14, 3, 0, 1, NULL),
  (17, 'Edit Role', 'button', NULL, 'role:edit', NULL, 14, 4, 0, 1, NULL),
  (18, 'Delete Role', 'button', NULL, 'role:delete', NULL, 14, 5, 0, 1, NULL),
  (19, 'Assign Role Resources', 'button', NULL, 'role:allotResource', NULL, 14, 6, 0, 1, NULL),
  (20, 'System Monitor', 'menu', NULL, NULL, NULL, 0, 3, 0, 1, 'Activity'),
  (21, 'System Info', 'menu', '/api/system/info', 'system:info', '/system/info', 20, 1, 0, 1, 'Info');

-- ----------------------------
-- Initial roles
-- ----------------------------
INSERT INTO sys_role (id, name, description, available) VALUES
  (1, 'role:root', 'Super Admin', 1),
  (2, 'role:admin', 'Admin', 1);

-- The root role has all resources
INSERT INTO sys_role_resources (role_id, resources_id)
SELECT 1, id FROM sys_resources;

-- The admin role has standard management resources (excluding sensitive permissions such as batch resource deletion and role deletion)
INSERT INTO sys_role_resources (role_id, resources_id) VALUES
  (2, 1), (2, 2), (2, 3), (2, 5), (2, 6), (2, 7),
  (2, 8), (2, 9), (2, 10), (2, 14), (2, 15),
  (2, 20), (2, 21);

-- ----------------------------
-- Initial users (passwords are the original shiro AES ciphertexts for plaintext 123456)
-- ----------------------------
INSERT INTO sys_user (id, username, password, nickname, mobile, email, qq, avatar, user_type, last_login_ip, login_count, status) VALUES
  (1, 'root', 'CGUx1FN++xS+4wNDFeN6DA==', 'Super Admin', '15151551516', '843977358@qq.com', '843977358', 'https://static.zhyd.me/static/img/favicon.ico', 'ROOT', '127.0.0.1', 228, 1),
  (2, 'admin', 'gXp2EbyZ+sB/A6QUMhiUJQ==', 'Admin', '15151551516', '843977358@qq.com', '843977358', NULL, 'ADMIN', '127.0.0.1', 13, 1);

-- ----------------------------
-- Initial user-role mappings
-- ----------------------------
INSERT INTO sys_user_role (id, user_id, role_id) VALUES
  (1, 1, 1),
  (2, 2, 2);

-- ----------------------------
-- Align auto-increment starting values to avoid conflicts with explicitly inserted IDs
-- ----------------------------
ALTER TABLE sys_resources AUTO_INCREMENT = 22;
ALTER TABLE sys_role AUTO_INCREMENT = 3;
ALTER TABLE sys_role_resources AUTO_INCREMENT = 58;
ALTER TABLE sys_user AUTO_INCREMENT = 3;
ALTER TABLE sys_user_role AUTO_INCREMENT = 3;
