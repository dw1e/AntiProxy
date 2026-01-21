package me.dw1e.antiproxy.provider;

import me.dw1e.antiproxy.util.HttpUtil;
import org.bukkit.configuration.ConfigurationSection;

public final class IsProxyIPProvider implements ProxyProvider {

    private final boolean enabled;
    private final String apiKey;
    private final int timeout;

    public IsProxyIPProvider(ConfigurationSection section, int timeout) {
        this.enabled = section.getBoolean("enabled");
        this.apiKey = section.getString("api_key");
        this.timeout = timeout;
    }

    @Override
    public boolean isEnabled() {
        return enabled && apiKey != null && !apiKey.isEmpty();
    }

    @Override
    public boolean isProxy(String ip) throws Exception {
        String url = "https://api.isproxyip.com/v1/check.php?key=" + apiKey + "&ip=" + ip + "&format=json";

        String body = HttpUtil.get(url, timeout);

        return body.contains("\"proxy\":1");
    }
}
