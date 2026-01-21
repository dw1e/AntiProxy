package me.dw1e.antiproxy.listener;

import me.dw1e.antiproxy.AntiProxy;
import me.dw1e.antiproxy.service.ProxyCheckService;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerJoinEvent;

public final class EventListener implements Listener {

    private final AntiProxy plugin;
    private final ProxyCheckService service;

    public EventListener(AntiProxy plugin, ProxyCheckService service) {
        this.plugin = plugin;
        this.service = service;
    }

    @EventHandler
    public void onPreLogin(AsyncPlayerPreLoginEvent event) {
        String name = event.getName();

        long now = System.currentTimeMillis();
        long last = plugin.getLastDisallowLoginTime().getOrDefault(name, -1L);
        long cooldown_seconds = plugin.getConfig().getLong("settings.cooldown_seconds") * 1000L;

        boolean inCooldown = last != -1L && now - last <= cooldown_seconds;

        if (inCooldown) {
            String message = plugin.getConfig().getString("settings.cooldown_kick_message");

            if (message != null) {
                event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER, message
                        .replace("&", "§")
                        .replace("%prefix%", AntiProxy.PREFIX)
                );

                return;
            }
        }

        String ip = event.getAddress().getHostAddress();
        boolean proxy = service.isProxy(ip);

        if (proxy) plugin.getPendingProxyCheck().add(event.getName());
    }

    @EventHandler
    private void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        String name = player.getName();

        if (!plugin.getPendingProxyCheck().remove(name)) return;

        if (player.hasPermission("antiproxy.bypass")) return;

        String message = plugin.getConfig().getString("settings.proxy_kick_message");

        if (message != null) {
            player.kickPlayer(message
                    .replace("&", "§")
                    .replace("%prefix%", AntiProxy.PREFIX)
            );

            plugin.getLastDisallowLoginTime().put(name, System.currentTimeMillis());
            plugin.notifyStaff(name);
        }
    }

}
