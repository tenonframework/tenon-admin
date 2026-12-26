package org.tenonframework.admin.mapper;

import org.tenonframework.admin.model.SysResources;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * MyBatis mapper for sys_resources.
 */
public interface SysResourcesMapper {

    @Select("SELECT * FROM sys_resources WHERE id = #{id}")
    SysResources findById(@Param("id") Long id);

    @Select("SELECT * FROM sys_resources ORDER BY parent_id, sort, id")
    List<SysResources> findAll();

    @Select("SELECT * FROM sys_resources WHERE url IS NOT NULL AND url != '' " +
            "AND permission IS NOT NULL AND permission != '' ORDER BY id")
    List<SysResources> findUrlAndPermission();

    @Select("SELECT DISTINCT res.* FROM sys_resources res " +
            "INNER JOIN sys_role_resources rr ON res.id = rr.resources_id " +
            "INNER JOIN sys_user_role ur ON rr.role_id = ur.role_id " +
            "WHERE ur.user_id = #{userId} AND res.available = 1 ORDER BY res.parent_id, res.sort, res.id")
    List<SysResources> findByUserId(@Param("userId") Long userId);

    @Select("<script>" +
            "SELECT * FROM sys_resources WHERE 1=1" +
            "<if test='keyword != null and keyword != \"\"'> AND (name LIKE CONCAT('%', #{keyword}, '%') OR permission LIKE CONCAT('%', #{keyword}, '%'))</if>" +
            "<if test='type != null and type != \"\"'> AND type = #{type}</if>" +
            " ORDER BY parent_id, sort, id LIMIT #{offset}, #{pageSize}" +
            "</script>")
    List<SysResources> findPage(@Param("keyword") String keyword,
                                @Param("type") String type,
                                @Param("offset") int offset,
                                @Param("pageSize") int pageSize);

    @Select("<script>" +
            "SELECT COUNT(1) FROM sys_resources WHERE 1=1" +
            "<if test='keyword != null and keyword != \"\"'> AND (name LIKE CONCAT('%', #{keyword}, '%') OR permission LIKE CONCAT('%', #{keyword}, '%'))</if>" +
            "<if test='type != null and type != \"\"'> AND type = #{type}</if>" +
            "</script>")
    long countByCondition(@Param("keyword") String keyword, @Param("type") String type);

    @Insert("INSERT INTO sys_resources(name, type, url, permission, route, parent_id, sort, external, available, icon, create_time, update_time) " +
            "VALUES(#{name}, #{type}, #{url}, #{permission}, #{route}, #{parentId}, #{sort}, #{external}, #{available}, #{icon}, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(SysResources resource);

    @Update("<script>" +
            "UPDATE sys_resources SET update_time = CURRENT_TIMESTAMP" +
            "<if test='name != null'> , name = #{name}</if>" +
            "<if test='type != null'> , type = #{type}</if>" +
            "<if test='url != null'> , url = #{url}</if>" +
            "<if test='permission != null'> , permission = #{permission}</if>" +
            "<if test='route != null'> , route = #{route}</if>" +
            "<if test='parentId != null'> , parent_id = #{parentId}</if>" +
            "<if test='sort != null'> , sort = #{sort}</if>" +
            "<if test='external != null'> , external = #{external}</if>" +
            "<if test='available != null'> , available = #{available}</if>" +
            "<if test='icon != null'> , icon = #{icon}</if>" +
            " WHERE id = #{id}" +
            "</script>")
    int updateSelective(SysResources resource);

    @Delete("DELETE FROM sys_resources WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
}
