-- Tenon Admin schema (H2), converted from db/schema-mysql.sql.
-- Table and column comments are preserved via COMMENT ON statements.

CREATE TABLE IF NOT EXISTS sys_resources (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name varchar(100) DEFAULT NULL,
  type varchar(50) DEFAULT NULL,
  url varchar(200) DEFAULT NULL,
  permission varchar(100) DEFAULT NULL,
  route varchar(200) DEFAULT NULL,
  parent_id bigint DEFAULT 0,
  sort int DEFAULT 0,
  external tinyint DEFAULT 0,
  available tinyint DEFAULT 0,
  icon varchar(100) DEFAULT NULL,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_sys_resource_parent_id ON sys_resources (parent_id);

CREATE TABLE IF NOT EXISTS sys_role (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name varchar(100) DEFAULT NULL,
  description varchar(100) DEFAULT NULL,
  available tinyint DEFAULT 0,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS sys_role_resources (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  role_id bigint NOT NULL,
  resources_id bigint NOT NULL,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS sys_user (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  username varchar(100) DEFAULT NULL,
  password varchar(255) DEFAULT NULL,
  nickname varchar(30) DEFAULT '',
  mobile varchar(30) DEFAULT NULL,
  email varchar(100) DEFAULT NULL,
  qq varchar(20) DEFAULT NULL,
  birthday date DEFAULT NULL,
  gender tinyint DEFAULT NULL,
  avatar varchar(255) DEFAULT NULL,
  user_type varchar(20) DEFAULT 'ADMIN',
  reg_ip varchar(30) DEFAULT NULL,
  last_login_ip varchar(30) DEFAULT NULL,
  last_login_time TIMESTAMP DEFAULT NULL,
  login_count int DEFAULT 0,
  remark varchar(100) DEFAULT NULL,
  status int DEFAULT 1,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS sys_user_role (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id bigint NOT NULL,
  role_id bigint NOT NULL,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Table and column comments
COMMENT ON TABLE sys_resources IS 'System resources (menus, buttons, and permissions)';
COMMENT ON COLUMN sys_resources.id IS 'Primary key ID';
COMMENT ON COLUMN sys_resources.name IS 'Resource name (menu name or button name)';
COMMENT ON COLUMN sys_resources.type IS 'Resource type: menu, button';
COMMENT ON COLUMN sys_resources.url IS 'Backend API path used to build the dynamic Shiro filter chain';
COMMENT ON COLUMN sys_resources.permission IS 'Permission key (e.g. user:add) used for Shiro permission checks';
COMMENT ON COLUMN sys_resources.route IS 'Frontend Vue route path, used by menu resources only';
COMMENT ON COLUMN sys_resources.parent_id IS 'Parent resource ID; 0 means a top-level menu';
COMMENT ON COLUMN sys_resources.sort IS 'Sort order among siblings; smaller values appear first';
COMMENT ON COLUMN sys_resources.external IS 'Whether this is an external link: 0 no, 1 yes';
COMMENT ON COLUMN sys_resources.available IS 'Whether this resource is enabled: 0 disabled, 1 enabled';
COMMENT ON COLUMN sys_resources.icon IS 'Menu icon';
COMMENT ON COLUMN sys_resources.create_time IS 'Creation time';
COMMENT ON COLUMN sys_resources.update_time IS 'Last update time';
COMMENT ON TABLE sys_role IS 'System roles';
COMMENT ON COLUMN sys_role.id IS 'Primary key ID';
COMMENT ON COLUMN sys_role.name IS 'Role name (role identifier), e.g. role:root';
COMMENT ON COLUMN sys_role.description IS 'Role description';
COMMENT ON COLUMN sys_role.available IS 'Whether this role is enabled: 0 disabled, 1 enabled';
COMMENT ON COLUMN sys_role.create_time IS 'Creation time';
COMMENT ON COLUMN sys_role.update_time IS 'Last update time';
COMMENT ON TABLE sys_role_resources IS 'Role-resource associations (role grants)';
COMMENT ON COLUMN sys_role_resources.id IS 'Primary key ID';
COMMENT ON COLUMN sys_role_resources.role_id IS 'Role ID, references sys_role.id';
COMMENT ON COLUMN sys_role_resources.resources_id IS 'Resource ID, references sys_resources.id';
COMMENT ON COLUMN sys_role_resources.create_time IS 'Creation time';
COMMENT ON COLUMN sys_role_resources.update_time IS 'Last update time';
COMMENT ON TABLE sys_user IS 'System users';
COMMENT ON COLUMN sys_user.id IS 'Primary key ID';
COMMENT ON COLUMN sys_user.username IS 'Login username';
COMMENT ON COLUMN sys_user.password IS 'Login password (supports legacy AES ciphertext and $SHA256$salt$hash format)';
COMMENT ON COLUMN sys_user.nickname IS 'Nickname';
COMMENT ON COLUMN sys_user.mobile IS 'Mobile phone number';
COMMENT ON COLUMN sys_user.email IS 'Email address';
COMMENT ON COLUMN sys_user.qq IS 'QQ number';
COMMENT ON COLUMN sys_user.birthday IS 'Birth date';
COMMENT ON COLUMN sys_user.gender IS 'Gender';
COMMENT ON COLUMN sys_user.avatar IS 'Avatar URL';
COMMENT ON COLUMN sys_user.user_type IS 'User type: ROOT super admin, ADMIN administrator, USER regular user';
COMMENT ON COLUMN sys_user.reg_ip IS 'Registration IP address';
COMMENT ON COLUMN sys_user.last_login_ip IS 'Last login IP address';
COMMENT ON COLUMN sys_user.last_login_time IS 'Last login time';
COMMENT ON COLUMN sys_user.login_count IS 'Login count';
COMMENT ON COLUMN sys_user.remark IS 'User remarks';
COMMENT ON COLUMN sys_user.status IS 'User status: 0 disabled, 1 enabled';
COMMENT ON COLUMN sys_user.create_time IS 'Registration time';
COMMENT ON COLUMN sys_user.update_time IS 'Last update time';
COMMENT ON TABLE sys_user_role IS 'User-role associations';
COMMENT ON COLUMN sys_user_role.id IS 'Primary key ID';
COMMENT ON COLUMN sys_user_role.user_id IS 'User ID, references sys_user.id';
COMMENT ON COLUMN sys_user_role.role_id IS 'Role ID, references sys_role.id';
COMMENT ON COLUMN sys_user_role.create_time IS 'Creation time';
COMMENT ON COLUMN sys_user_role.update_time IS 'Last update time';

-- Seed data (same rows as db/schema-mysql.sql)
INSERT INTO sys_resources (id, name, type, url, permission, route, parent_id, sort, external, available, icon, create_time, update_time) VALUES (1, 'User Management', 'menu', '', '', '', 22, 1, 0, 1, 'Users', '2026-12-25 16:53:24', '2026-12-31 17:46:34');
INSERT INTO sys_resources (id, name, type, url, permission, route, parent_id, sort, external, available, icon, create_time, update_time) VALUES (2, 'User List', 'menu', '/api/system/users', 'users', '/system/users', 1, 1, 0, 1, 'UserCog', '2026-12-25 16:53:24', '2026-12-25 18:05:24');
INSERT INTO sys_resources (id, name, type, url, permission, route, parent_id, sort, external, available, icon, create_time, update_time) VALUES (3, 'Add User', 'button', NULL, 'user:add', NULL, 2, 2, 0, 1, NULL, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO sys_resources (id, name, type, url, permission, route, parent_id, sort, external, available, icon, create_time, update_time) VALUES (4, 'Batch Delete Users', 'button', NULL, 'user:batchDelete', NULL, 2, 3, 0, 1, NULL, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO sys_resources (id, name, type, url, permission, route, parent_id, sort, external, available, icon, create_time, update_time) VALUES (5, 'Edit User', 'button', NULL, 'user:edit', NULL, 2, 4, 0, 1, NULL, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO sys_resources (id, name, type, url, permission, route, parent_id, sort, external, available, icon, create_time, update_time) VALUES (6, 'Delete User', 'button', NULL, 'user:delete', NULL, 2, 5, 0, 1, NULL, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO sys_resources (id, name, type, url, permission, route, parent_id, sort, external, available, icon, create_time, update_time) VALUES (7, 'Assign User Roles', 'button', NULL, 'user:allotRole', NULL, 2, 6, 0, 1, NULL, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO sys_resources (id, name, type, url, permission, route, parent_id, sort, external, available, icon, create_time, update_time) VALUES (8, 'System Settings', 'menu', '', '', '', 22, 2, 0, 1, 'Settings', '2026-12-25 16:53:24', '2026-12-31 17:46:52');
INSERT INTO sys_resources (id, name, type, url, permission, route, parent_id, sort, external, available, icon, create_time, update_time) VALUES (9, 'Resource Management', 'menu', '/api/system/resources', 'resources', '/system/resources', 8, 1, 0, 1, 'ListTree', '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO sys_resources (id, name, type, url, permission, route, parent_id, sort, external, available, icon, create_time, update_time) VALUES (10, 'Add Resource', 'button', NULL, 'resource:add', NULL, 9, 2, 0, 1, NULL, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO sys_resources (id, name, type, url, permission, route, parent_id, sort, external, available, icon, create_time, update_time) VALUES (11, 'Batch Delete Resources', 'button', NULL, 'resource:batchDelete', NULL, 9, 3, 0, 1, NULL, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO sys_resources (id, name, type, url, permission, route, parent_id, sort, external, available, icon, create_time, update_time) VALUES (12, 'Edit Resource', 'button', NULL, 'resource:edit', NULL, 9, 4, 0, 1, NULL, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO sys_resources (id, name, type, url, permission, route, parent_id, sort, external, available, icon, create_time, update_time) VALUES (13, 'Delete Resource', 'button', NULL, 'resource:delete', NULL, 9, 5, 0, 1, NULL, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO sys_resources (id, name, type, url, permission, route, parent_id, sort, external, available, icon, create_time, update_time) VALUES (14, 'Role Management', 'menu', '/api/system/roles', 'roles', '/system/roles', 8, 2, 0, 1, 'ShieldCheck', '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO sys_resources (id, name, type, url, permission, route, parent_id, sort, external, available, icon, create_time, update_time) VALUES (15, 'Add Role', 'button', NULL, 'role:add', NULL, 14, 2, 0, 1, NULL, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO sys_resources (id, name, type, url, permission, route, parent_id, sort, external, available, icon, create_time, update_time) VALUES (16, 'Batch Delete Roles', 'button', NULL, 'role:batchDelete', NULL, 14, 3, 0, 1, NULL, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO sys_resources (id, name, type, url, permission, route, parent_id, sort, external, available, icon, create_time, update_time) VALUES (17, 'Edit Role', 'button', NULL, 'role:edit', NULL, 14, 4, 0, 1, NULL, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO sys_resources (id, name, type, url, permission, route, parent_id, sort, external, available, icon, create_time, update_time) VALUES (18, 'Delete Role', 'button', NULL, 'role:delete', NULL, 14, 5, 0, 1, NULL, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO sys_resources (id, name, type, url, permission, route, parent_id, sort, external, available, icon, create_time, update_time) VALUES (19, 'Assign Role Resources', 'button', NULL, 'role:allotResource', NULL, 14, 6, 0, 1, NULL, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO sys_resources (id, name, type, url, permission, route, parent_id, sort, external, available, icon, create_time, update_time) VALUES (20, 'System Monitor', 'menu', '', '', '', 22, 3, 0, 1, 'Activity', '2026-12-25 16:53:24', '2026-12-31 17:47:08');
INSERT INTO sys_resources (id, name, type, url, permission, route, parent_id, sort, external, available, icon, create_time, update_time) VALUES (21, 'System Info', 'menu', '/api/system/info', 'system:info', '/system/info', 20, 1, 0, 1, 'Info', '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO sys_resources (id, name, type, url, permission, route, parent_id, sort, external, available, icon, create_time, update_time) VALUES (22, 'System Management', 'menu', '', '', '', 0, 0, 0, 1, 'Settings', '2026-12-31 17:46:23', '2026-12-31 17:46:23');
INSERT INTO sys_role (id, name, description, available, create_time, update_time) VALUES (1, 'role:root', 'Super Admin', 1, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO sys_role (id, name, description, available, create_time, update_time) VALUES (2, 'role:admin', 'Admin', 1, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO sys_role_resources (id, role_id, resources_id, create_time, update_time) VALUES (1, 1, 1, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO sys_role_resources (id, role_id, resources_id, create_time, update_time) VALUES (2, 1, 8, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO sys_role_resources (id, role_id, resources_id, create_time, update_time) VALUES (3, 1, 20, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO sys_role_resources (id, role_id, resources_id, create_time, update_time) VALUES (4, 1, 2, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO sys_role_resources (id, role_id, resources_id, create_time, update_time) VALUES (5, 1, 3, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO sys_role_resources (id, role_id, resources_id, create_time, update_time) VALUES (6, 1, 4, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO sys_role_resources (id, role_id, resources_id, create_time, update_time) VALUES (7, 1, 5, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO sys_role_resources (id, role_id, resources_id, create_time, update_time) VALUES (8, 1, 6, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO sys_role_resources (id, role_id, resources_id, create_time, update_time) VALUES (9, 1, 7, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO sys_role_resources (id, role_id, resources_id, create_time, update_time) VALUES (10, 1, 9, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO sys_role_resources (id, role_id, resources_id, create_time, update_time) VALUES (11, 1, 14, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO sys_role_resources (id, role_id, resources_id, create_time, update_time) VALUES (12, 1, 10, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO sys_role_resources (id, role_id, resources_id, create_time, update_time) VALUES (13, 1, 11, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO sys_role_resources (id, role_id, resources_id, create_time, update_time) VALUES (14, 1, 12, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO sys_role_resources (id, role_id, resources_id, create_time, update_time) VALUES (15, 1, 13, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO sys_role_resources (id, role_id, resources_id, create_time, update_time) VALUES (16, 1, 15, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO sys_role_resources (id, role_id, resources_id, create_time, update_time) VALUES (17, 1, 16, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO sys_role_resources (id, role_id, resources_id, create_time, update_time) VALUES (18, 1, 17, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO sys_role_resources (id, role_id, resources_id, create_time, update_time) VALUES (19, 1, 18, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO sys_role_resources (id, role_id, resources_id, create_time, update_time) VALUES (20, 1, 19, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO sys_role_resources (id, role_id, resources_id, create_time, update_time) VALUES (21, 1, 21, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO sys_role_resources (id, role_id, resources_id, create_time, update_time) VALUES (70, 2, 1, '2026-12-26 10:16:30', '2026-12-26 10:16:30');
INSERT INTO sys_role_resources (id, role_id, resources_id, create_time, update_time) VALUES (71, 2, 2, '2026-12-26 10:16:30', '2026-12-26 10:16:30');
INSERT INTO sys_role_resources (id, role_id, resources_id, create_time, update_time) VALUES (72, 2, 9, '2026-12-26 10:16:30', '2026-12-26 10:16:30');
INSERT INTO sys_role_resources (id, role_id, resources_id, create_time, update_time) VALUES (73, 2, 21, '2026-12-26 10:16:30', '2026-12-26 10:16:30');
INSERT INTO sys_role_resources (id, role_id, resources_id, create_time, update_time) VALUES (74, 2, 8, '2026-12-26 10:16:30', '2026-12-26 10:16:30');
INSERT INTO sys_role_resources (id, role_id, resources_id, create_time, update_time) VALUES (75, 2, 10, '2026-12-26 10:16:30', '2026-12-26 10:16:30');
INSERT INTO sys_role_resources (id, role_id, resources_id, create_time, update_time) VALUES (76, 2, 14, '2026-12-26 10:16:30', '2026-12-26 10:16:30');
INSERT INTO sys_role_resources (id, role_id, resources_id, create_time, update_time) VALUES (77, 2, 15, '2026-12-26 10:16:30', '2026-12-26 10:16:30');
INSERT INTO sys_role_resources (id, role_id, resources_id, create_time, update_time) VALUES (78, 2, 20, '2026-12-26 10:16:30', '2026-12-26 10:16:30');
INSERT INTO sys_role_resources (id, role_id, resources_id, create_time, update_time) VALUES (79, 2, 5, '2026-12-26 10:16:30', '2026-12-26 10:16:30');
INSERT INTO sys_role_resources (id, role_id, resources_id, create_time, update_time) VALUES (80, 2, 7, '2026-12-26 10:16:30', '2026-12-26 10:16:30');
INSERT INTO sys_user (id, username, password, nickname, mobile, email, qq, birthday, gender, avatar, user_type, reg_ip, last_login_ip, last_login_time, login_count, remark, status, create_time, update_time) VALUES (1, 'root', '$SHA256$23dc5e3068f0426d$7a3846c4ecfce8714812e21935776c591a19bb3ebcc090b21724d7e206d3f8f4', 'Super Admin', '15151551516', 'super@a.com', '843977358', NULL, NULL, 'https://static.zhyd.me/static/img/favicon.ico', 'ROOT', NULL, '0:0:0:0:0:0:0:1', '2026-12-31 23:21:25', 390, NULL, 1, '2026-12-25 16:53:24', '2026-12-25 23:13:06');
INSERT INTO sys_user (id, username, password, nickname, mobile, email, qq, birthday, gender, avatar, user_type, reg_ip, last_login_ip, last_login_time, login_count, remark, status, create_time, update_time) VALUES (2, 'admin', '$SHA256$f7c74719a6ca4f05$7f5be2d7c081d4e47420c9a6a9e89378054ffb412b44d61658359d650d95e9e7', 'Admin', '15151551516', 'admin@a.com', '843977358', NULL, NULL, NULL, 'ADMIN', NULL, '[0:0:0:0:0:0:0:1]', '2026-12-26 10:16:06', 21, NULL, 1, '2026-12-25 16:53:24', '2026-12-25 23:12:53');
INSERT INTO sys_user_role (id, user_id, role_id, create_time, update_time) VALUES (1, 1, 1, '2026-12-25 16:53:24', '2026-12-25 16:53:24');
INSERT INTO sys_user_role (id, user_id, role_id, create_time, update_time) VALUES (2, 2, 2, '2026-12-25 16:53:24', '2026-12-25 16:53:24');

-- Keep identity sequences aligned with explicit seed ids
ALTER TABLE sys_resources ALTER COLUMN id RESTART WITH 23;
ALTER TABLE sys_role ALTER COLUMN id RESTART WITH 3;
ALTER TABLE sys_role_resources ALTER COLUMN id RESTART WITH 81;
ALTER TABLE sys_user ALTER COLUMN id RESTART WITH 4;
ALTER TABLE sys_user_role ALTER COLUMN id RESTART WITH 3;
