package org.tenonframework.admin.model.vo;

import java.util.List;

/**
 * Generic payload for ids / roleIds / resourceIds.
 */
public class IdsForm {

    private List<Long> ids;
    private List<Long> roleIds;
    private List<Long> resourceIds;

    public List<Long> getIds() {
        return ids;
    }

    public void setIds(List<Long> ids) {
        this.ids = ids;
    }

    public List<Long> getRoleIds() {
        return roleIds;
    }

    public void setRoleIds(List<Long> roleIds) {
        this.roleIds = roleIds;
    }

    public List<Long> getResourceIds() {
        return resourceIds;
    }

    public void setResourceIds(List<Long> resourceIds) {
        this.resourceIds = resourceIds;
    }
}
