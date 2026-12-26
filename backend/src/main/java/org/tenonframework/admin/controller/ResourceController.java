package org.tenonframework.admin.controller;

import com.google.inject.Inject;
import org.tenonframework.admin.common.ApiResponse;
import org.tenonframework.admin.common.PageData;
import org.tenonframework.admin.common.PermissionGuard;
import org.tenonframework.admin.model.SysResources;
import org.tenonframework.admin.model.vo.IdsForm;
import org.tenonframework.admin.model.vo.MenuVO;
import org.tenonframework.admin.model.vo.ResourceForm;
import org.tenonframework.admin.service.SysResourcesService;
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
 * Resource/menu management endpoints, migrated from RestResourcesController.
 */
@Controller
@Path("/api/system/resources")
public class ResourceController extends BaseController {

    @Inject private SysResourcesService resourcesService;

    @GET
    public ApiResponse<PageData<SysResources>> list(@QueryParam("keyword") String keyword,
                                                    @QueryParam("type") String type,
                                                    @QueryParam("page") Integer page,
                                                    @QueryParam("pageSize") Integer pageSize,
                                                    Context context) {
        return execute(context, () -> {
            PermissionGuard.requireAny("resources", "resource:*");
            return resourcesService.page(keyword, type, page == null ? 1 : page,
                    pageSize == null ? 20 : pageSize);
        });
    }

    @GET
    @Path("/tree")
    public ApiResponse<List<MenuVO>> tree(Context context) {
        return execute(context, () -> {
            PermissionGuard.requireAny("resources", "resource:*");
            return resourcesService.menuTree(resourcesService.findAll());
        });
    }

    @GET
    @Path("/{id}")
    public ApiResponse<SysResources> get(@PathParam("id") Long id, Context context) {
        return execute(context, () -> {
            PermissionGuard.requireAny("resource:edit", "resources");
            return resourcesService.findById(id);
        });
    }

    @POST
    public ApiResponse<SysResources> create(ResourceForm form, Context context) {
        return execute(context, () -> {
            PermissionGuard.requireAny("resource:add");
            return resourcesService.create(form);
        });
    }

    @PUT
    @Path("/{id}")
    public ApiResponse<SysResources> update(@PathParam("id") Long id, ResourceForm form, Context context) {
        return execute(context, () -> {
            PermissionGuard.requireAny("resource:edit");
            form.setId(id);
            return resourcesService.update(form);
        });
    }

    @DELETE
    @Path("/{id}")
    public ApiResponse<Boolean> delete(@PathParam("id") Long id, Context context) {
        return execute(context, () -> {
            PermissionGuard.requireAny("resource:delete", "resource:batchDelete");
            resourcesService.delete(List.of(id));
            return true;
        });
    }

    @POST
    @Path("/batch-delete")
    public ApiResponse<Boolean> batchDelete(IdsForm form, Context context) {
        return execute(context, () -> {
            PermissionGuard.requireAny("resource:batchDelete", "resource:delete");
            resourcesService.delete(form == null ? null : form.getIds());
            return true;
        });
    }
}
