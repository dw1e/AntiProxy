package me.dw1e.antiproxy.command;

import me.dw1e.antiproxy.AntiProxy;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;

import java.util.Collections;
import java.util.List;

public final class AntiProxyCommand implements CommandExecutor, TabExecutor {

    private final AntiProxy plugin;

    public AntiProxyCommand(AntiProxy plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("antiproxy.command")) {
            sender.sendMessage(AntiProxy.PREFIX + " §c你没有此命令的使用权限!");
            return false;
        }

        if (args.length == 0) {
            sender.sendMessage(AntiProxy.PREFIX + " §c用法: /antiproxy <子命令>");
            return false;
        }

        String subCommand = args[0].toLowerCase();

        if (subCommand.equals("reload")) {
            plugin.loadConfig();
            sender.sendMessage(AntiProxy.PREFIX + " §a配置文件重载成功!");

            return true;
        }

        sender.sendMessage(AntiProxy.PREFIX + " §c未知子命令: " + args[0]);

        return false;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String label, String[] args) {
        return Collections.singletonList("reload");
    }
}
