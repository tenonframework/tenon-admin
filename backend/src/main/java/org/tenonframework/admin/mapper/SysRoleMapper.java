package org.tenonframework.admin.mapper;

import org.tenonframework.admin.model.SysRole;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * MyBatis mapper for sys_role.
 */
public interface SysRoleMapper {

    @Select("SELECT * FROM sys_role WHERE id = #{id}")
    SysRole findById(@Param("id") Long id);

    @Select("SELECT * FROM sys_role ORDER BY id")
    List<SysRole> findAll();

    @Select("SELECT r.* FROM sys_role r INNER JOIN sys_user_role ur ON r.id = ur.role_id " +
            "WHERE ur.user_id = #{userId} ORDER BY r.id")
    List<SysRole> findByUserId(@Param("userId") Long userId);

    @Select("<script>" +
            "SELECT * FROM sys_role WHERE 1=1" +
            "<if test='keyword != null and keyword != \"\"'> AND (name LIKE CONCAT('%', #{keyword}, '%') OR description LIKE CONCAT('%', #{keyword}, '%'))</if>" +
            " ORDER BY id LIMIT #{offset}, #{pageSize}" +
            "</script>")
    List<SysRole> findPage(@Param("keyword") String keyword,
                           @Param("offset") int offset,
                           @Param("pageSize") int pageSize);

    @Select("<script>" +
            "SELECT COUNT(1) FROM sys_role WHERE 1=1" +
            "<if test='keyword != null and keyword != \"\"'> AND (name LIKE CONCAT('%', #{keyword}, '%') OR description LIKE CONCAT('%', #{keyword}, '%'))</if>" +
            "</script>")
    long countByCondition(@Param("keyword") String keyword);

    @Insert("INSERT INTO sys_role(name, description, available, create_time, update_time) " +
            "VALUES(#{name}, #{description}, #{available}, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(SysRole role);

    @Update("<script>" +
            "UPDATE sys_role SET update_time = CURRENT_TIMESTAMP" +
            "<if test='name != null'> , name = #{name}</if>" +
            "<if test='description != null'> , description = #{description}</if>" +
            "<if test='available != null'> , available = #{available}</if>" +
            " WHERE id = #{id}" +
            "</script>")
    int updateSelective(SysRole role);

    @Delete("DELETE FROM sys_role WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
}
