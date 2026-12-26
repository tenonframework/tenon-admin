package org.tenonframework.admin.service;

import com.google.inject.Inject;
import org.tenonframework.admin.common.BizException;
import org.tenonframework.admin.common.Messages;
import org.tenonframework.admin.common.PageData;
import org.tenonframework.admin.mapper.SysResourcesMapper;
import org.tenonframework.admin.mapper.SysRoleResourcesMapper;
import org.tenonframework.admin.model.SysResources;
import org.tenonframework.admin.model.vo.MenuVO;
import org.tenonframework.admin.model.vo.ResourceForm;
import org.tenonframework.admin.model.vo.SelectionVO;
import org.tenonframework.aop.mark.Transactional;
import org.tenonframework.ioc.mark.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Menu/button resource management service.
 */
@Component
public class SysResourcesService {

    @Inject private SysResourcesMapper resourcesMapper;
    @Inject private SysRoleResourcesMapper roleResourcesMapper;

    public PageData<SysResources> page(String keyword, String type, int page, int pageSize) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(pageSize, 1), 200);
        int offset = (safePage - 1) * safeSize;
        List<SysResources> rows = resourcesMapper.findPage(keyword, type, offset, safeSize);
        long total = resourcesMapper.countByCondition(keyword, type);
        return new PageData<>(rows, total, safePage, safeSize);
    }

    public List<SysResources> findAll() {
        return resourcesMapper.findAll();
    }

    public SysResources findById(Long id) {
        SysResources resource = resourcesMapper.findById(id);
        if (resource == null) {
            throw new BizException(404, Messages.get("common.notFoundResource"));
        }
        return resource;
    }

    @Transactional
    public SysResources create(ResourceForm form) {
        if (form.getName() == null || form.getName().isBlank()) {
            throw new BizException(400, Messages.get("resource.nameRequired"));
        }
        SysResources resource = new SysResources();
        applyForm(resource, form);
        resource.setName(form.getName().trim());
        resource.setType(form.getType() == null || form.getType().isBlank() ? "menu" : form.getType());
        resource.setAvailable(form.getAvailable() == null ? 1 : form.getAvailable());
        resource.setParentId(form.getParentId() == null ? 0L : form.getParentId());
        resource.setSort(form.getSort() == null ? 0 : form.getSort());
        resource.setExternal(form.getExternal() == null ? 0 : form.getExternal());
        resourcesMapper.insert(resource);
        return findById(resource.getId());
    }

    @Transactional
    public SysResources update(ResourceForm form) {
        if (form.getId() == null) {
            throw new BizException(400, Messages.get("resource.idRequired"));
        }
        findById(form.getId());
        SysResources patch = new SysResources();
        patch.setId(form.getId());
        applyForm(patch, form);
        resourcesMapper.updateSelective(patch);
        return findById(form.getId());
    }

    @Transactional
    public void delete(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BizException(400, Messages.get("common.notSelected"));
        }
        for (Long id : ids) {
            resourcesMapper.deleteById(id);
            roleResourcesMapper.deleteByResourcesId(id);
        }
    }

    public List<SelectionVO> resourcesWithSelected(Long roleId) {
        Set<Long> selected = roleId == null ? Set.of()
                : new HashSet<>(roleResourcesMapper.findResourcesIdsByRoleId(roleId));
        List<SysResources> resources = resourcesMapper.findAll().stream()
                .sorted(Comparator.comparingInt((SysResources r) -> r.getSort() == null ? 0 : r.getSort())
                        .thenComparing(SysResources::getId))
                .collect(Collectors.toList());
        Map<Long, SysResources> byId = resources.stream()
                .collect(Collectors.toMap(SysResources::getId, r -> r, (a, b) -> a));
        // Ensure ancestor menus are selected so child permissions remain reachable in the menu tree.
        Set<Long> effective = new HashSet<>(selected);
        for (Long id : selected) {
            SysResources current = byId.get(id);
            Set<Long> seen = new HashSet<>();
            while (current != null && current.getParentId() != null && current.getParentId() > 0
                    && seen.add(current.getParentId())) {
                Long parentId = current.getParentId();
                effective.add(parentId);
                current = byId.get(parentId);
            }
        }
        List<SelectionVO> result = new ArrayList<>();
        for (SysResources resource : resources) {
            result.add(new SelectionVO(resource.getId(), resource.getName(),
                    effective.contains(resource.getId()), resource.getParentId(),
                    resource.getType(), resource.getIcon(), resource.getSort()));
        }
        return result;
    }

    /**
     * Builds the menu tree visible to a user. Parent groups with no visible children are omitted.
     */
    public List<MenuVO> menuTree(List<SysResources> availableResources) {
        List<SysResources> menus = availableResources.stream()
                .filter(r -> "menu".equalsIgnoreCase(r.getType()))
                .filter(r -> r.getAvailable() == null || r.getAvailable() != 0)
                .sorted(Comparator.comparingInt(r -> r.getSort() == null ? 0 : r.getSort()))
                .collect(Collectors.toList());

        Set<Long> ids = menus.stream().map(SysResources::getId).collect(Collectors.toSet());
        Map<Long, List<MenuVO>> childrenByParent = new HashMap<>();
        List<MenuVO> roots = new ArrayList<>();
        for (SysResources resource : menus) {
            MenuVO node = toMenu(resource);
            Long parentId = resource.getParentId();
            if (parentId != null && parentId != 0L && ids.contains(parentId)) {
                childrenByParent.computeIfAbsent(parentId, k -> new ArrayList<>()).add(node);
            } else {
                roots.add(node);
            }
        }
        for (MenuVO node : roots) {
            attachChildren(node, childrenByParent);
        }
        return roots.stream().filter(this::prune).collect(Collectors.toList());
    }

    private void attachChildren(MenuVO node, Map<Long, List<MenuVO>> childrenByParent) {
        List<MenuVO> children = childrenByParent.get(node.getId());
        if (children == null) {
            return;
        }
        node.setChildren(children);
        for (MenuVO child : children) {
            attachChildren(child, childrenByParent);
        }
    }

    /**
     * Removes empty groups and nodes without a route; returns true when the node should be kept.
     */
    private boolean prune(MenuVO node) {
        List<MenuVO> kept = node.getChildren().stream()
                .filter(this::prune)
                .collect(Collectors.toList());
        node.setChildren(kept);
        return (node.getRoute() != null && !node.getRoute().isBlank()) || !kept.isEmpty();
    }

    private MenuVO toMenu(SysResources resource) {
        MenuVO node = new MenuVO();
        node.setId(resource.getId());
        node.setName(resource.getName());
        node.setRoute(resource.getRoute());
        node.setIcon(resource.getIcon());
        node.setPermission(resource.getPermission());
        node.setParentId(resource.getParentId());
        node.setSort(resource.getSort());
        return node;
    }

    private void applyForm(SysResources target, ResourceForm form) {
        target.setType(form.getType());
        target.setUrl(form.getUrl());
        target.setPermission(form.getPermission());
        target.setRoute(form.getRoute());
        target.setParentId(form.getParentId());
        target.setSort(form.getSort());
        target.setExternal(form.getExternal());
        target.setAvailable(form.getAvailable());
        target.setIcon(form.getIcon());
    }
}
