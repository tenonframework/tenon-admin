package org.tenonframework.admin.controller;

import com.google.inject.Inject;
import org.tenonframework.admin.common.ApiResponse;
import org.tenonframework.admin.common.BizException;
import org.tenonframework.admin.model.vo.LoginForm;
import org.tenonframework.admin.model.vo.UserProfileVO;
import org.tenonframework.admin.service.AuthService;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import org.tenonframework.web.Context;
import org.tenonframework.web.Request;
import org.tenonframework.web.mark.Controller;

/**
 * Authentication endpoints.
 */
@Controller
@Path("/api/auth")
public class AuthController {

    @Inject private AuthService authService;

    @POST
    @Path("/login")
    public ApiResponse<UserProfileVO> login(LoginForm form, Request request, Context context) {
        try {
            return ApiResponse.ok(authService.login(form, request));
        } catch (BizException e) {
            context.response().status(e.getStatus());
            return ApiResponse.fail(e.getStatus(), e.getMessage());
        }
    }

    @GET
    @Path("/me")
    public ApiResponse<UserProfileVO> me(Context context) {
        try {
            return ApiResponse.ok(authService.currentProfile());
        } catch (BizException e) {
            context.response().status(e.getStatus());
            return ApiResponse.fail(e.getStatus(), e.getMessage());
        }
    }

    @POST
    @Path("/logout")
    public ApiResponse<Boolean> logout() {
        authService.logout();
        return ApiResponse.ok(true);
    }
}
