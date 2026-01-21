package me.dw1e.antiproxy.service;

import me.dw1e.antiproxy.AntiProxy;
import me.dw1e.antiproxy.provider.IPHubProvider;
import me.dw1e.antiproxy.provider.IsProxyIPProvider;
import me.dw1e.antiproxy.provider.ProxyProvider;
import me.dw1e.antiproxy.provider.ProxyRadarProvider;
import org.bukkit.configuration.ConfigurationSection;

import java.net.InetAddress;
import java.util.ArrayList;
import java.util.List;

public final class ProxyCheckService {

    private final AntiProxy plugin;
    private final List<ProxyProvider> providers = new ArrayList<>();
    private final ProxyCache cache;

    public ProxyCheckService(AntiProxy plugin) {
        this.plugin = plugin;

        int cacheHours = plugin.getConfig().getInt("settings.cache_hours");
        this.cache = new ProxyCache(cacheHours);

        loadConfig();
    }

    public void loadConfig() {
        providers.clear();

        ConfigurationSection section = plugin.getConfig().getConfigurationSection("providers");

        if (section == null) return;

        int timeout = plugin.getConfig().getInt("settings.timeout_ms");

        providers.add(new ProxyRadarProvider(section.getConfigurationSection("proxyradar"), timeout));
        providers.add(new IPHubProvider(section.getConfigurationSection("iphub"), timeout));
        providers.add(new IsProxyIPProvider(section.getConfigurationSection("isproxyip"), timeout));
    }

    public boolean isProxy(String ip) {
        try {
            InetAddress address = InetAddress.getByName(ip);

            if (address.isAnyLocalAddress()
                    || address.isLoopbackAddress()
                    || address.isSiteLocalAddress()
                    || address.isLinkLocalAddress()
            ) return false;

        } catch (Exception ignored) {
            return false;
        }

        Boolean cached = cache.get(ip);
        if (cached != null) return cached;

        for (ProxyProvider provider : providers) {
            try {
                if (provider.isEnabled() && provider.isProxy(ip)) {
                    cache.put(ip, true);
                    return true;
                }
            } catch (Exception ignored) {
                // API 失败 -> 放行
            }
        }

        cache.put(ip, false);
        return false;
    }
}
