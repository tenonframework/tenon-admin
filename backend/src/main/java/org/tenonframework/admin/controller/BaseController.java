package org.tenonframework.admin.controller;

import org.tenonframework.admin.common.ApiResponse;
import org.tenonframework.admin.common.BizException;
import org.tenonframework.admin.common.Messages;
import org.tenonframework.web.Context;

/**
 * Shared exception-to-response handling for admin controllers.
 */
public abstract class BaseController {

    @FunctionalInterface
    protected interface Action<T> {
        T call();
    }

    protected <T> ApiResponse<T> execute(Context context, Action<T> action) {
        try {
            return ApiResponse.ok(action.call());
        } catch (BizException e) {
            context.response().status(e.getStatus());
            return ApiResponse.fail(e.getStatus(), e.getMessage());
        } catch (Exception e) {
            context.response().status(500);
            return ApiResponse.fail(500, e.getMessage() == null
                    ? Messages.get("common.internalError") : e.getMessage());
        }
    }
}
