package me.dw1e.antiproxy;

import me.dw1e.antiproxy.command.AntiProxyCommand;
import me.dw1e.antiproxy.listener.EventListener;
import me.dw1e.antiproxy.service.ProxyCheckService;
import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class AntiProxy extends JavaPlugin {

    public final static String PREFIX = "§8[§eAntiProxy§8]";

    private final Set<String> pendingProxyCheck = ConcurrentHashMap.newKeySet();
    private final Map<String, Long> lastDisallowLoginTime = new ConcurrentHashMap<>();

    private BukkitTask cooldownTask;
    private ProxyCheckService proxyCheckService;

    @Override
    public void onEnable() {
        loadConfig();

        this.proxyCheckService = new ProxyCheckService(this);

        getServer().getPluginManager().registerEvents(new EventListener(this, proxyCheckService), this);

        PluginCommand pluginCommand = getCommand("antiproxy");

        if (pluginCommand != null) {
            AntiProxyCommand antiProxyCommand = new AntiProxyCommand(this);

            pluginCommand.setExecutor(antiProxyCommand);
            pluginCommand.setTabCompleter(antiProxyCommand);
        }

        cooldownTask = getNewCooldownTask();
    }

    @Override
    public void onDisable() {
        HandlerList.unregisterAll(this);

        if (cooldownTask != null) {
            cooldownTask.cancel();
            cooldownTask = null;
        }

        lastDisallowLoginTime.clear();

        proxyCheckService = null;
    }

    public void loadConfig() {
        saveDefaultConfig();
        reloadConfig();

        if (proxyCheckService != null) proxyCheckService.loadConfig();

        if (cooldownTask != null) {
            cooldownTask.cancel();
            cooldownTask = getNewCooldownTask();
        }
    }

    private BukkitTask getNewCooldownTask() {
        return Bukkit.getScheduler().runTaskTimerAsynchronously(this, () -> {
            long now = System.currentTimeMillis();
            int cooldown_ms = getConfig().getInt("settings.cooldown_ms");

            lastDisallowLoginTime.entrySet().removeIf(entry -> now - entry.getValue() > cooldown_ms);
        }, 0L, 20L * 30L);
    }

    public ProxyCheckService getProxyCheckService() {
        return proxyCheckService;
    }

    public Set<String> getPendingProxyCheck() {
        return pendingProxyCheck;
    }

    public Map<String, Long> getLastDisallowLoginTime() {
        return lastDisallowLoginTime;
    }

    public void notifyStaff(String name) {
        String notify = getConfig().getString("settings.notify_message")
                .replace("&", "§")
                .replace("%prefix%", AntiProxy.PREFIX)
                .replace("%player%", name);

        for (Player player : Bukkit.getOnlinePlayers()) {
            if (!player.hasPermission("antiproxy.notify")) continue;

            player.sendMessage(notify);
        }

        Bukkit.getConsoleSender().sendMessage(notify);
    }
}
