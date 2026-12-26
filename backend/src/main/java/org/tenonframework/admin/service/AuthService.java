package org.tenonframework.admin.service;

import com.google.inject.Inject;
import org.tenonframework.admin.common.BizException;
import org.tenonframework.admin.common.Messages;
import org.tenonframework.admin.mapper.SysResourcesMapper;
import org.tenonframework.admin.mapper.SysRoleMapper;
import org.tenonframework.admin.mapper.SysUserMapper;
import org.tenonframework.admin.model.SysResources;
import org.tenonframework.admin.model.SysRole;
import org.tenonframework.admin.model.SysUser;
import org.tenonframework.admin.model.vo.LoginForm;
import org.tenonframework.admin.model.vo.MenuVO;
import org.tenonframework.admin.model.vo.UserProfileVO;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authc.AuthenticationException;
import org.apache.shiro.authc.LockedAccountException;
import org.apache.shiro.authc.UnknownAccountException;
import org.apache.shiro.authc.UsernamePasswordToken;
import org.apache.shiro.subject.Subject;
import org.tenonframework.ioc.mark.Component;
import org.tenonframework.web.Request;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Authentication and current-user profile assembly.
 */
@Component
public class AuthService {

    @Inject private SysUserMapper userMapper;
    @Inject private SysRoleMapper roleMapper;
    @Inject private SysResourcesMapper resourcesMapper;
    @Inject private SysResourcesService resourcesService;
    @Inject private SysUserService userService;

    public UserProfileVO login(LoginForm form, Request request) {
        if (form == null || form.getUsername() == null || form.getUsername().isBlank()
                || form.getPassword() == null || form.getPassword().isBlank()) {
            throw new BizException(400, Messages.get("auth.usernamePasswordRequired"));
        }
        Subject subject = SecurityUtils.getSubject();
        try {
            subject.login(new UsernamePasswordToken(form.getUsername().trim(),
                    form.getPassword(), form.isRememberMe()));
        } catch (UnknownAccountException e) {
            throw new BizException(401, Messages.get("auth.accountNotFound"));
        } catch (LockedAccountException e) {
            throw new BizException(401, Messages.get("auth.accountLocked"));
        } catch (AuthenticationException e) {
            throw new BizException(401, Messages.get("auth.badCredentials"));
        }
        Long userId = Long.valueOf(String.valueOf(subject.getPrincipal()));
        SysUser user = userMapper.findById(userId);
        if (user != null) {
            userService.recordLogin(userId, request == null ? null : request.realIp());
        }
        return currentProfile();
    }

    public UserProfileVO currentProfile() {
        Subject subject = SecurityUtils.getSubject();
        if (subject == null || !subject.isAuthenticated()
                || subject.getPrincipal() == null) {
            throw new BizException(401, Messages.get("common.unauthorized"));
        }
        Long userId = Long.valueOf(String.valueOf(subject.getPrincipal()));
        SysUser user = userMapper.findById(userId);
        if (user == null) {
            throw new BizException(401, Messages.get("auth.userMissing"));
        }

        Set<String> roles = new HashSet<>();
        for (SysRole role : roleMapper.findByUserId(userId)) {
            if (role.getName() != null && !role.getName().isBlank()) {
                roles.add(role.getName());
            }
        }

        List<SysResources> resources = "ROOT".equalsIgnoreCase(user.getUserType())
                ? resourcesMapper.findAll()
                : resourcesMapper.findByUserId(userId);
        Set<String> permissions = new HashSet<>();
        for (SysResources resource : resources) {
            if (resource.getPermission() != null && !resource.getPermission().isBlank()) {
                permissions.addAll(Arrays.asList(resource.getPermission().trim().split(",")));
            }
        }

        UserProfileVO profile = new UserProfileVO();
        profile.setId(user.getId());
        profile.setUsername(user.getUsername());
        profile.setNickname(user.getNickname());
        profile.setEmail(user.getEmail());
        profile.setAvatar(user.getAvatar());
        profile.setUserType(user.getUserType());
        profile.setRoles(roles);
        profile.setPermissions(permissions);
        profile.setMenus(resourcesService.menuTree(resources));
        return profile;
    }

    public void logout() {
        Subject subject = SecurityUtils.getSubject();
        if (subject != null) {
            subject.logout();
        }
    }
}
