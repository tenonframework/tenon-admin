package org.tenonframework.admin.common;

import org.apache.shiro.SecurityUtils;
import org.apache.shiro.subject.Subject;

/**
 * Method-level permission checks equivalent to the original @RequiresPermissions annotations.
 */
public final class PermissionGuard {

    private PermissionGuard() {
    }

    /**
     * Requires any of the given Shiro permission strings.
     */
    public static void requireAny(String... permissions) {
        Subject subject = SecurityUtils.getSubject();
        if (subject == null || !subject.isAuthenticated()) {
            throw new BizException(401, Messages.get("common.unauthorized"));
        }
        for (String permission : permissions) {
            if (subject.isPermitted(permission)) {
                return;
            }
        }
        throw new BizException(403, Messages.get("common.forbidden"));
    }
}
