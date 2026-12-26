package org.tenonframework.admin.mapper;

import org.tenonframework.admin.model.SysUser;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;

/**
 * MyBatis mapper for sys_user.
 */
public interface SysUserMapper {

    @Select("SELECT * FROM sys_user WHERE username = #{username}")
    SysUser findByUsername(@Param("username") String username);

    @Select("SELECT * FROM sys_user WHERE id = #{id}")
    SysUser findById(@Param("id") Long id);

    @Select("<script>" +
            "SELECT * FROM sys_user WHERE 1=1" +
            "<if test='keyword != null and keyword != \"\"'> AND (username LIKE CONCAT('%', #{keyword}, '%') OR nickname LIKE CONCAT('%', #{keyword}, '%') OR email LIKE CONCAT('%', #{keyword}, '%'))</if>" +
            "<if test='status != null'> AND status = #{status}</if>" +
            " ORDER BY id LIMIT #{offset}, #{pageSize}" +
            "</script>")
    List<SysUser> findPage(@Param("keyword") String keyword,
                           @Param("status") Integer status,
                           @Param("offset") int offset,
                           @Param("pageSize") int pageSize);

    @Select("<script>" +
            "SELECT COUNT(1) FROM sys_user WHERE 1=1" +
            "<if test='keyword != null and keyword != \"\"'> AND (username LIKE CONCAT('%', #{keyword}, '%') OR nickname LIKE CONCAT('%', #{keyword}, '%') OR email LIKE CONCAT('%', #{keyword}, '%'))</if>" +
            "<if test='status != null'> AND status = #{status}</if>" +
            "</script>")
    long countByCondition(@Param("keyword") String keyword, @Param("status") Integer status);

    @Insert("INSERT INTO sys_user(username, password, nickname, mobile, email, qq, avatar, user_type, reg_ip, status, create_time, update_time) " +
            "VALUES(#{username}, #{password}, #{nickname}, #{mobile}, #{email}, #{qq}, #{avatar}, #{userType}, #{regIp}, #{status}, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(SysUser user);

    @Update("<script>" +
            "UPDATE sys_user SET update_time = CURRENT_TIMESTAMP" +
            "<if test='username != null'> , username = #{username}</if>" +
            "<if test='password != null'> , password = #{password}</if>" +
            "<if test='nickname != null'> , nickname = #{nickname}</if>" +
            "<if test='mobile != null'> , mobile = #{mobile}</if>" +
            "<if test='email != null'> , email = #{email}</if>" +
            "<if test='qq != null'> , qq = #{qq}</if>" +
            "<if test='avatar != null'> , avatar = #{avatar}</if>" +
            "<if test='userType != null'> , user_type = #{userType}</if>" +
            "<if test='remark != null'> , remark = #{remark}</if>" +
            "<if test='status != null'> , status = #{status}</if>" +
            " WHERE id = #{id}" +
            "</script>")
    int updateSelective(SysUser user);

    @Update("UPDATE sys_user SET last_login_ip = #{ip}, last_login_time = #{time}, " +
            "login_count = COALESCE(login_count, 0) + 1 WHERE id = #{id}")
    int recordLogin(@Param("id") Long id, @Param("ip") String ip, @Param("time") LocalDateTime time);

    @Delete("DELETE FROM sys_user WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
}
