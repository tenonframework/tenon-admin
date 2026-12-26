package org.tenonframework.admin.controller;

import org.tenonframework.admin.common.ApiResponse;
import org.tenonframework.admin.common.PermissionGuard;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import org.tenonframework.web.Context;
import org.tenonframework.web.mark.Controller;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Runtime information endpoint replacing the original Druid monitor menu.
 */
@Controller
@Path("/api/system")
public class SystemInfoController extends BaseController {

    @GET
    @Path("/info")
    public ApiResponse<Map<String, Object>> info(Context context) {
        return execute(context, () -> {
            PermissionGuard.requireAny("system:info", "users", "roles", "resources");
            Map<String, Object> info = new LinkedHashMap<>();
            info.put("framework", "Tenon Framework");
            info.put("javaVersion", System.getProperty("java.version"));
            info.put("os", System.getProperty("os.name") + " " + System.getProperty("os.arch"));
            info.put("processors", Runtime.getRuntime().availableProcessors());
            info.put("freeMemory", Runtime.getRuntime().freeMemory());
            info.put("totalMemory", Runtime.getRuntime().totalMemory());
            return info;
        });
    }
}
