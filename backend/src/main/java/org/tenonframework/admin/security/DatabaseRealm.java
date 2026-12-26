package org.tenonframework.admin.security;

import org.tenonframework.admin.common.Messages;
import org.tenonframework.admin.mapper.SysResourcesMapper;
import org.tenonframework.admin.mapper.SysRoleMapper;
import org.tenonframework.admin.mapper.SysUserMapper;
import org.tenonframework.admin.model.SysResources;
import org.tenonframework.admin.model.SysRole;
import org.tenonframework.admin.model.SysUser;
import org.apache.shiro.authc.AuthenticationException;
import org.apache.shiro.authc.AuthenticationInfo;
import org.apache.shiro.authc.AuthenticationToken;
import org.apache.shiro.authc.LockedAccountException;
import org.apache.shiro.authc.SimpleAuthenticationInfo;
import org.apache.shiro.authc.UnknownAccountException;
import org.apache.shiro.authc.credential.CredentialsMatcher;
import org.apache.shiro.authz.AuthorizationInfo;
import org.apache.shiro.authz.SimpleAuthorizationInfo;
import org.apache.shiro.realm.AuthorizingRealm;
import org.apache.shiro.subject.PrincipalCollection;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Database-backed Shiro realm migrated from the original com.zyd.shiro.business.shiro.realm.ShiroRealm.
 * The primary principal is the user id so authorization always reflects current database state.
 */
public class DatabaseRealm extends AuthorizingRealm {

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final SysResourcesMapper resourcesMapper;

    public DatabaseRealm(SysUserMapper userMapper,
                         SysRoleMapper roleMapper,
                         SysResourcesMapper resourcesMapper,
                         CredentialsMatcher matcher) {
        super(matcher);
        this.userMapper = userMapper;
        this.roleMapper = roleMapper;
        this.resourcesMapper = resourcesMapper;
        setName("tenonAdminDatabaseRealm");
        setAuthorizationCachingEnabled(false);
    }

    @Override
    protected AuthenticationInfo doGetAuthenticationInfo(AuthenticationToken token)
            throws AuthenticationException {
        if (token == null || token.getPrincipal() == null) {
            return null;
        }
        String username = String.valueOf(token.getPrincipal());
        SysUser user = userMapper.findByUsername(username);
        if (user == null) {
            throw new UnknownAccountException(Messages.get("auth.accountNotFound"));
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new LockedAccountException(Messages.get("auth.accountLocked"));
        }
        return new SimpleAuthenticationInfo(user.getId(), user.getPassword(), getName());
    }

    @Override
    protected AuthorizationInfo doGetAuthorizationInfo(PrincipalCollection principals) {
        SimpleAuthorizationInfo info = new SimpleAuthorizationInfo();
        if (principals == null || principals.getPrimaryPrincipal() == null) {
            return info;
        }
        Long userId = Long.valueOf(String.valueOf(principals.getPrimaryPrincipal()));
        SysUser user = userMapper.findById(userId);
        if (user == null) {
            return info;
        }

        List<SysRole> roles = roleMapper.findByUserId(userId);
        Set<String> roleNames = new HashSet<>();
        for (SysRole role : roles) {
            if (role.getName() != null && !role.getName().isBlank()) {
                roleNames.add(role.getName());
            }
        }
        info.addRoles(roleNames);

        List<SysResources> resources;
        if ("ROOT".equalsIgnoreCase(user.getUserType())) {
            resources = resourcesMapper.findAll();
        } else {
            resources = resourcesMapper.findByUserId(userId);
        }
        Set<String> permissions = new HashSet<>();
        for (SysResources resource : resources) {
            String permission = resource.getPermission();
            if (permission != null && !permission.isBlank()) {
                permissions.addAll(Arrays.asList(permission.trim().split(",")));
            }
        }
        info.setStringPermissions(permissions);
        return info;
    }
}
