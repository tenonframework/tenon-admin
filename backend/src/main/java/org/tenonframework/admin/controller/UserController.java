package org.tenonframework.admin.controller;

import com.google.inject.Inject;
import org.tenonframework.admin.common.ApiResponse;
import org.tenonframework.admin.common.PageData;
import org.tenonframework.admin.common.PermissionGuard;
import org.tenonframework.admin.model.SysUser;
import org.tenonframework.admin.model.vo.IdsForm;
import org.tenonframework.admin.model.vo.SelectionVO;
import org.tenonframework.admin.model.vo.UserForm;
import org.tenonframework.admin.service.SysRoleService;
import org.tenonframework.admin.service.SysUserService;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.QueryParam;
import org.tenonframework.web.Context;
import org.tenonframework.web.mark.Controller;

import java.util.List;

/**
 * User management endpoints, migrated from RestUserController.
 */
@Controller
@Path("/api/system/users")
public class UserController extends BaseController {

    @Inject private SysUserService userService;
    @Inject private SysRoleService roleService;

    @GET
    public ApiResponse<PageData<SysUser>> list(@QueryParam("keyword") String keyword,
                                               @QueryParam("status") Integer status,
                                               @QueryParam("page") Integer page,
                                               @QueryParam("pageSize") Integer pageSize,
                                               Context context) {
        return execute(context, () -> {
            PermissionGuard.requireAny("users", "user:*");
            return userService.page(keyword, status,
                    page == null ? 1 : page, pageSize == null ? 20 : pageSize);
        });
    }

    @GET
    @Path("/role-options")
    public ApiResponse<List<SelectionVO>> rolesWithSelected(@QueryParam("userId") Long userId,
                                                           Context context) {
        return execute(context, () -> {
            PermissionGuard.requireAny("user:allotRole", "users");
            return roleService.rolesWithSelected(userId);
        });
    }

    @GET
    @Path("/{id}")
    public ApiResponse<SysUser> get(@PathParam("id") Long id, Context context) {
        return execute(context, () -> {
            PermissionGuard.requireAny("user:edit", "users");
            return userService.findById(id);
        });
    }

    @POST
    public ApiResponse<SysUser> create(UserForm form, Context context) {
        return execute(context, () -> {
            PermissionGuard.requireAny("user:add");
            return userService.create(form);
        });
    }

    @PUT
    @Path("/{id}")
    public ApiResponse<SysUser> update(@PathParam("id") Long id, UserForm form, Context context) {
        return execute(context, () -> {
            PermissionGuard.requireAny("user:edit");
            form.setId(id);
            return userService.update(form);
        });
    }

    @DELETE
    @Path("/{id}")
    public ApiResponse<Boolean> delete(@PathParam("id") Long id, Context context) {
        return execute(context, () -> {
            PermissionGuard.requireAny("user:delete", "user:batchDelete");
            userService.delete(List.of(id));
            return true;
        });
    }

    @POST
    @Path("/batch-delete")
    public ApiResponse<Boolean> batchDelete(IdsForm form, Context context) {
        return execute(context, () -> {
            PermissionGuard.requireAny("user:batchDelete", "user:delete");
            userService.delete(form == null ? null : form.getIds());
            return true;
        });
    }

    @PUT
    @Path("/{id}/roles")
    public ApiResponse<Boolean> assignRoles(@PathParam("id") Long id, IdsForm form, Context context) {
        return execute(context, () -> {
            PermissionGuard.requireAny("user:allotRole");
            userService.assignRoles(id, form == null ? null : form.getRoleIds());
            return true;
        });
    }
}
