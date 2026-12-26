package org.tenonframework.admin.config;

import org.tenonframework.admin.common.Messages;
import org.tenonframework.admin.mapper.SysResourcesMapper;
import org.tenonframework.admin.mapper.SysRoleMapper;
import org.tenonframework.admin.mapper.SysUserMapper;
import org.tenonframework.admin.model.SysResources;
import org.tenonframework.admin.security.CompatibleCredentialsMatcher;
import org.tenonframework.admin.security.DatabaseRealm;
import org.apache.shiro.authc.credential.CredentialsMatcher;
import org.apache.shiro.realm.Realm;
import org.tenonframework.ioc.mark.Bean;
import org.tenonframework.ioc.mark.Config;
import org.tenonframework.web.i18n.MessageSource;
import org.tenonframework.web.shiro.ShiroConfiguration;
import org.tenonframework.web.shiro.ShiroConfigLoader;

import javax.sql.DataSource;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Wires database-backed Shiro authentication and URL permission chains into Tenon.
 */
@Config
public class SecurityBeans {

    @Bean
    public CredentialsMatcher credentialsMatcher() {
        return new CompatibleCredentialsMatcher();
    }

    @Bean
    public Realm realm(SysUserMapper userMapper,
                       SysRoleMapper roleMapper,
                       SysResourcesMapper resourcesMapper,
                       CredentialsMatcher matcher) {
        return new DatabaseRealm(userMapper, roleMapper, resourcesMapper, matcher);
    }

    /**
     * Builds the ordered filter chain: public endpoints, database-driven resource permissions,
     * then the authentication fallback.
     */
    @Bean
    public ShiroConfiguration shiroConfiguration(SysResourcesMapper resourcesMapper,
                                                 DataSource dataSource,
                                                 MessageSource messageSource) {
        Messages.initialize(messageSource);
        H2SchemaInitializer.ensureInitialized(dataSource);
        ShiroConfiguration base = ShiroConfigLoader.load();
        Map<String, String> chains = new LinkedHashMap<>();
        chains.put("/api/auth/login", "anon");
        chains.put("/api/auth/logout", "logout");
        chains.put("/api/system/info", "perms[system:info]");

        List<SysResources> resources = resourcesMapper.findUrlAndPermission();
        for (SysResources resource : resources) {
            String url = resource.getUrl();
            String permission = resource.getPermission();
            if (url != null && !url.isBlank() && permission != null && !permission.isBlank()) {
                chains.put(url.trim(), "perms[" + permission.trim() + "]");
            }
        }
        chains.put("/api/**", "authc");
        chains.put("/**", "authc");

        return new ShiroConfiguration()
                .setEnabled(base.isEnabled())
                .setSessionCookieName(base.getSessionCookieName())
                .setSessionTimeout(base.getSessionTimeout())
                .setFilterChains(chains);
    }
}
