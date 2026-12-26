-- Tenon Admin schema (H2), migrated from shiro/docs/db/shiro.sql.
-- `url` keeps the original Shiro meaning (protected backend path / permission chain source).
-- `route` is added for the Vue SPA menu route.

CREATE TABLE IF NOT EXISTS sys_resources (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100),
  type VARCHAR(50),
  url VARCHAR(200),
  permission VARCHAR(100),
  route VARCHAR(200),
  parent_id BIGINT DEFAULT 0,
  sort INT DEFAULT 0,
  external TINYINT DEFAULT 0,
  available TINYINT DEFAULT 0,
  icon VARCHAR(100),
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS sys_role (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100),
  description VARCHAR(100),
  available TINYINT DEFAULT 0,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS sys_role_resources (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  role_id BIGINT NOT NULL,
  resources_id BIGINT NOT NULL,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS sys_user (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(100),
  password VARCHAR(255),
  nickname VARCHAR(30) DEFAULT '',
  mobile VARCHAR(30),
  email VARCHAR(100),
  qq VARCHAR(20),
  birthday DATE,
  gender TINYINT,
  avatar VARCHAR(255),
  user_type VARCHAR(20) DEFAULT 'ADMIN',
  reg_ip VARCHAR(30),
  last_login_ip VARCHAR(30),
  last_login_time TIMESTAMP,
  login_count INT DEFAULT 0,
  remark VARCHAR(100),
  status INT DEFAULT 1,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS sys_user_role (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  role_id BIGINT NOT NULL,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Seed data: accounts root/123456 and admin/123456 (original AES-encrypted passwords preserved).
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

INSERT INTO sys_role (id, name, description, available) VALUES
  (1, 'role:root', 'Super Admin', 1),
  (2, 'role:admin', 'Admin', 1);

INSERT INTO sys_role_resources (role_id, resources_id)
SELECT 1, id FROM sys_resources;

INSERT INTO sys_role_resources (role_id, resources_id) VALUES
  (2, 1), (2, 2), (2, 3), (2, 5), (2, 6), (2, 7),
  (2, 8), (2, 9), (2, 10), (2, 14), (2, 15),
  (2, 20), (2, 21);

INSERT INTO sys_user (id, username, password, nickname, mobile, email, qq, avatar, user_type, last_login_ip, login_count, status) VALUES
  (1, 'root', 'CGUx1FN++xS+4wNDFeN6DA==', 'Super Admin', '15151551516', '843977358@qq.com', '843977358', 'https://static.zhyd.me/static/img/favicon.ico', 'ROOT', '127.0.0.1', 228, 1),
  (2, 'admin', 'gXp2EbyZ+sB/A6QUMhiUJQ==', 'Admin', '15151551516', '843977358@qq.com', '843977358', NULL, 'ADMIN', '127.0.0.1', 13, 1);

INSERT INTO sys_user_role (id, user_id, role_id) VALUES
  (1, 1, 1),
  (2, 2, 2);

-- Keep identity sequences aligned with explicit seed ids.
ALTER TABLE sys_resources ALTER COLUMN id RESTART WITH 22;
ALTER TABLE sys_role ALTER COLUMN id RESTART WITH 3;
ALTER TABLE sys_role_resources ALTER COLUMN id RESTART WITH 58;
ALTER TABLE sys_user ALTER COLUMN id RESTART WITH 3;
ALTER TABLE sys_user_role ALTER COLUMN id RESTART WITH 3;
