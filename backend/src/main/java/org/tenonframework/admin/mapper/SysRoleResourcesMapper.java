package org.tenonframework.admin.mapper;

import org.tenonframework.admin.model.SysRoleResources;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * MyBatis mapper for sys_role_resources.
 */
public interface SysRoleResourcesMapper {

    @Select("SELECT * FROM sys_role_resources WHERE role_id = #{roleId}")
    List<SysRoleResources> findByRoleId(@Param("roleId") Long roleId);

    @Select("SELECT resources_id FROM sys_role_resources WHERE role_id = #{roleId}")
    List<Long> findResourcesIdsByRoleId(@Param("roleId") Long roleId);

    @Insert("INSERT INTO sys_role_resources(role_id, resources_id, create_time, update_time) " +
            "VALUES(#{roleId}, #{resourcesId}, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(SysRoleResources roleResources);

    @Delete("DELETE FROM sys_role_resources WHERE role_id = #{roleId}")
    int deleteByRoleId(@Param("roleId") Long roleId);

    @Delete("DELETE FROM sys_role_resources WHERE resources_id = #{resourcesId}")
    int deleteByResourcesId(@Param("resourcesId") Long resourcesId);
}
