package org.tenonframework.admin.controller;

import com.google.inject.Inject;
import org.tenonframework.admin.common.ApiResponse;
import org.tenonframework.admin.common.PageData;
import org.tenonframework.admin.common.PermissionGuard;
import org.tenonframework.admin.model.SysRole;
import org.tenonframework.admin.model.vo.IdsForm;
import org.tenonframework.admin.model.vo.RoleForm;
import org.tenonframework.admin.model.vo.SelectionVO;
import org.tenonframework.admin.service.SysResourcesService;
import org.tenonframework.admin.service.SysRoleService;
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
 * Role management endpoints, migrated from RestRoleController.
 */
@Controller
@Path("/api/system/roles")
public class RoleController extends BaseController {

    @Inject private SysRoleService roleService;
    @Inject private SysResourcesService resourcesService;

    @GET
    public ApiResponse<PageData<SysRole>> list(@QueryParam("keyword") String keyword,
                                               @QueryParam("page") Integer page,
                                               @QueryParam("pageSize") Integer pageSize,
                                               Context context) {
        return execute(context, () -> {
            PermissionGuard.requireAny("roles", "role:*");
            return roleService.page(keyword, page == null ? 1 : page,
                    pageSize == null ? 20 : pageSize);
        });
    }

    @GET
    @Path("/options")
    public ApiResponse<List<SysRole>> options(Context context) {
        return execute(context, () -> {
            PermissionGuard.requireAny("roles", "user:allotRole");
            return roleService.findAll();
        });
    }

    @GET
    @Path("/resource-options")
    public ApiResponse<List<SelectionVO>> resourcesWithSelected(@QueryParam("roleId") Long roleId,
                                                                Context context) {
        return execute(context, () -> {
            PermissionGuard.requireAny("role:allotResource", "roles");
            return resourcesService.resourcesWithSelected(roleId);
        });
    }

    @GET
    @Path("/{id}")
    public ApiResponse<SysRole> get(@PathParam("id") Long id, Context context) {
        return execute(context, () -> {
            PermissionGuard.requireAny("role:edit", "roles");
            return roleService.findById(id);
        });
    }

    @POST
    public ApiResponse<SysRole> create(RoleForm form, Context context) {
        return execute(context, () -> {
            PermissionGuard.requireAny("role:add");
            return roleService.create(form);
        });
    }

    @PUT
    @Path("/{id}")
    public ApiResponse<SysRole> update(@PathParam("id") Long id, RoleForm form, Context context) {
        return execute(context, () -> {
            PermissionGuard.requireAny("role:edit");
            form.setId(id);
            return roleService.update(form);
        });
    }

    @DELETE
    @Path("/{id}")
    public ApiResponse<Boolean> delete(@PathParam("id") Long id, Context context) {
        return execute(context, () -> {
            PermissionGuard.requireAny("role:delete", "role:batchDelete");
            roleService.delete(List.of(id));
            return true;
        });
    }

    @POST
    @Path("/batch-delete")
    public ApiResponse<Boolean> batchDelete(IdsForm form, Context context) {
        return execute(context, () -> {
            PermissionGuard.requireAny("role:batchDelete", "role:delete");
            roleService.delete(form == null ? null : form.getIds());
            return true;
        });
    }

    @PUT
    @Path("/{id}/resources")
    public ApiResponse<Boolean> assignResources(@PathParam("id") Long id, IdsForm form, Context context) {
        return execute(context, () -> {
            PermissionGuard.requireAny("role:allotResource");
            roleService.assignResources(id, form == null ? null : form.getResourceIds());
            return true;
        });
    }
}
