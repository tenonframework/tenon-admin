package org.tenonframework.admin.service;

import com.google.inject.Inject;
import org.tenonframework.admin.common.BizException;
import org.tenonframework.admin.common.Messages;
import org.tenonframework.admin.common.PageData;
import org.tenonframework.admin.mapper.SysRoleMapper;
import org.tenonframework.admin.mapper.SysRoleResourcesMapper;
import org.tenonframework.admin.mapper.SysUserRoleMapper;
import org.tenonframework.admin.model.SysRole;
import org.tenonframework.admin.model.SysRoleResources;
import org.tenonframework.admin.model.vo.RoleForm;
import org.tenonframework.admin.model.vo.SelectionVO;
import org.tenonframework.aop.mark.Transactional;
import org.tenonframework.ioc.mark.Component;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Role management service.
 */
@Component
public class SysRoleService {

    @Inject private SysRoleMapper roleMapper;
    @Inject private SysRoleResourcesMapper roleResourcesMapper;
    @Inject private SysUserRoleMapper userRoleMapper;

    public PageData<SysRole> page(String keyword, int page, int pageSize) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(pageSize, 1), 200);
        int offset = (safePage - 1) * safeSize;
        List<SysRole> rows = roleMapper.findPage(keyword, offset, safeSize);
        long total = roleMapper.countByCondition(keyword);
        return new PageData<>(rows, total, safePage, safeSize);
    }

    public List<SysRole> findAll() {
        return roleMapper.findAll();
    }

    public SysRole findById(Long id) {
        SysRole role = roleMapper.findById(id);
        if (role == null) {
            throw new BizException(404, Messages.get("common.notFoundRole"));
        }
        return role;
    }

    @Transactional
    public SysRole create(RoleForm form) {
        if (form.getName() == null || form.getName().isBlank()) {
            throw new BizException(400, Messages.get("role.nameRequired"));
        }
        SysRole role = new SysRole();
        role.setName(form.getName().trim());
        role.setDescription(form.getDescription());
        role.setAvailable(form.getAvailable() == null ? 1 : form.getAvailable());
        roleMapper.insert(role);
        return findById(role.getId());
    }

    @Transactional
    public SysRole update(RoleForm form) {
        if (form.getId() == null) {
            throw new BizException(400, Messages.get("role.idRequired"));
        }
        findById(form.getId());
        SysRole patch = new SysRole();
        patch.setId(form.getId());
        patch.setName(form.getName());
        patch.setDescription(form.getDescription());
        patch.setAvailable(form.getAvailable());
        roleMapper.updateSelective(patch);
        return findById(form.getId());
    }

    @Transactional
    public void delete(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BizException(400, Messages.get("common.notSelected"));
        }
        for (Long id : ids) {
            roleMapper.deleteById(id);
            roleResourcesMapper.deleteByRoleId(id);
        }
    }

    @Transactional
    public void assignResources(Long roleId, List<Long> resourceIds) {
        findById(roleId);
        roleResourcesMapper.deleteByRoleId(roleId);
        if (resourceIds != null) {
            for (Long resourceId : resourceIds) {
                SysRoleResources link = new SysRoleResources();
                link.setRoleId(roleId);
                link.setResourcesId(resourceId);
                roleResourcesMapper.insert(link);
            }
        }
    }

    public List<Long> resourceIdsOf(Long roleId) {
        return roleResourcesMapper.findResourcesIdsByRoleId(roleId);
    }

    public List<SelectionVO> rolesWithSelected(Long userId) {
        Set<Long> selected = userId == null ? Set.of()
                : new HashSet<>(userRoleMapper.findRoleIdsByUserId(userId));
        List<SelectionVO> result = new ArrayList<>();
        for (SysRole role : roleMapper.findAll()) {
            result.add(new SelectionVO(role.getId(), role.getName(),
                    selected.contains(role.getId())));
        }
        return result;
    }
}
