package org.tenonframework.admin.model.vo;

/**
 * Role/resource selection entry with a checked flag.
 */
public class SelectionVO {

    private Long id;
    private String name;
    private boolean checked;
    private Long parentId;
    private String type;
    private String icon;
    private Integer sort;

    public SelectionVO() {
    }

    public SelectionVO(Long id, String name, boolean checked) {
        this.id = id;
        this.name = name;
        this.checked = checked;
    }

    public SelectionVO(Long id, String name, boolean checked, Long parentId, String type, String icon, Integer sort) {
        this.id = id;
        this.name = name;
        this.checked = checked;
        this.parentId = parentId;
        this.type = type;
        this.icon = icon;
        this.sort = sort;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isChecked() {
        return checked;
    }

    public void setChecked(boolean checked) {
        this.checked = checked;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public Integer getSort() {
        return sort;
    }

    public void setSort(Integer sort) {
        this.sort = sort;
    }
}
