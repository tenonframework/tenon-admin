package org.tenonframework.admin.security;

import org.tenonframework.admin.common.PasswordCodec;
import org.apache.shiro.authc.AuthenticationInfo;
import org.apache.shiro.authc.AuthenticationToken;
import org.apache.shiro.authc.credential.CredentialsMatcher;

/**
 * Credentials matcher supporting both SHA-256 salted passwords and legacy shiro AES passwords.
 */
public class CompatibleCredentialsMatcher implements CredentialsMatcher {

    @Override
    public boolean doCredentialsMatch(AuthenticationToken token, AuthenticationInfo info) {
        if (token == null || info == null || token.getCredentials() == null
                || info.getCredentials() == null) {
            return false;
        }
        Object credential = token.getCredentials();
        String raw = credential instanceof char[] chars
                ? new String(chars)
                : String.valueOf(credential);
        String stored = String.valueOf(info.getCredentials());
        String username = token.getPrincipal() == null ? "" : String.valueOf(token.getPrincipal());
        return PasswordCodec.matches(raw, stored, username);
    }
}
