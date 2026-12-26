package org.tenonframework.admin.service;

import com.google.inject.Inject;
import org.tenonframework.admin.common.BizException;
import org.tenonframework.admin.common.Messages;
import org.tenonframework.admin.common.PageData;
import org.tenonframework.admin.common.PasswordCodec;
import org.tenonframework.admin.mapper.SysUserMapper;
import org.tenonframework.admin.mapper.SysUserRoleMapper;
import org.tenonframework.admin.model.SysUser;
import org.tenonframework.admin.model.SysUserRole;
import org.tenonframework.admin.model.vo.UserForm;
import org.tenonframework.aop.mark.Transactional;
import org.tenonframework.ioc.mark.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * User management service.
 */
@Component
public class SysUserService {

    @Inject private SysUserMapper userMapper;
    @Inject private SysUserRoleMapper userRoleMapper;

    public PageData<SysUser> page(String keyword, Integer status, int page, int pageSize) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(pageSize, 1), 200);
        int offset = (safePage - 1) * safeSize;
        List<SysUser> rows = userMapper.findPage(keyword, status, offset, safeSize);
        long total = userMapper.countByCondition(keyword, status);
        return new PageData<>(rows, total, safePage, safeSize);
    }

    public SysUser findById(Long id) {
        SysUser user = userMapper.findById(id);
        if (user == null) {
            throw new BizException(404, Messages.get("common.notFoundUser"));
        }
        return user;
    }

    public SysUser findByUsername(String username) {
        return userMapper.findByUsername(username);
    }

    @Transactional
    public SysUser create(UserForm form) {
        if (form.getUsername() == null || form.getUsername().isBlank()) {
            throw new BizException(400, Messages.get("user.usernameRequired"));
        }
        if (form.getPassword() == null || form.getPassword().isBlank()) {
            throw new BizException(400, Messages.get("user.passwordRequired"));
        }
        if (userMapper.findByUsername(form.getUsername().trim()) != null) {
            throw new BizException(400, Messages.get("user.usernameExists", form.getUsername().trim()));
        }
        SysUser user = new SysUser();
        applyForm(user, form);
        user.setUsername(form.getUsername().trim());
        user.setPassword(PasswordCodec.encode(form.getPassword()));
        user.setUserType(form.getUserType() == null || form.getUserType().isBlank()
                ? "ADMIN" : form.getUserType());
        user.setStatus(form.getStatus() == null ? 1 : form.getStatus());
        userMapper.insert(user);
        return findById(user.getId());
    }

    @Transactional
    public SysUser update(UserForm form) {
        if (form.getId() == null) {
            throw new BizException(400, Messages.get("user.idRequired"));
        }
        SysUser user = findById(form.getId());
        SysUser patch = new SysUser();
        patch.setId(user.getId());
        if (form.getUsername() != null && !form.getUsername().isBlank()
                && !form.getUsername().equals(user.getUsername())) {
            if (userMapper.findByUsername(form.getUsername().trim()) != null) {
                throw new BizException(400, Messages.get("user.usernameExistsShort", form.getUsername().trim()));
            }
            patch.setUsername(form.getUsername().trim());
        }
        if (form.getPassword() != null && !form.getPassword().isBlank()) {
            patch.setPassword(PasswordCodec.encode(form.getPassword()));
        }
        applyForm(patch, form);
        userMapper.updateSelective(patch);
        return findById(user.getId());
    }

    @Transactional
    public void delete(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BizException(400, Messages.get("common.notSelected"));
        }
        for (Long id : ids) {
            userMapper.deleteById(id);
            userRoleMapper.deleteByUserId(id);
        }
    }

    @Transactional
    public void assignRoles(Long userId, List<Long> roleIds) {
        findById(userId);
        userRoleMapper.deleteByUserId(userId);
        if (roleIds != null) {
            for (Long roleId : roleIds) {
                SysUserRole link = new SysUserRole();
                link.setUserId(userId);
                link.setRoleId(roleId);
                userRoleMapper.insert(link);
            }
        }
    }

    public List<Long> roleIdsOf(Long userId) {
        return userRoleMapper.findRoleIdsByUserId(userId);
    }

    public void recordLogin(Long userId, String ip) {
        userMapper.recordLogin(userId, ip, LocalDateTime.now());
    }

    private void applyForm(SysUser target, UserForm form) {
        target.setNickname(form.getNickname());
        target.setMobile(form.getMobile());
        target.setEmail(form.getEmail());
        target.setQq(form.getQq());
        target.setAvatar(form.getAvatar());
        target.setUserType(form.getUserType());
        target.setRemark(form.getRemark());
        target.setStatus(form.getStatus());
    }
}
