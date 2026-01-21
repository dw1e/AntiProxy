package me.dw1e.antiproxy.provider;

import me.dw1e.antiproxy.util.HttpUtil;
import org.bukkit.configuration.ConfigurationSection;

public final class IPHubProvider implements ProxyProvider {

    private final boolean enabled;
    private final String apiKey;
    private final int timeout;

    public IPHubProvider(ConfigurationSection section, int timeout) {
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
        String url = "https://v2.api.iphub.info/ip/" + ip;

        String body = HttpUtil.get(url, timeout, "X-Key", apiKey);

        return body.contains("\"block\":1") || body.contains("\"block\":2");
    }
}
