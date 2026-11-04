import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

public class clearchat implements CommandExecutor {
    @Override
    @SuppressWarnings("deprecated")
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player) && !(sender instanceof ConsoleCommandSender)) {
            sender.sendMessage(Config.notPlayerOrConsole);
            return false;
        }
        if (!sender.hasPermission("smidge.staff")) {
            sender.sendMessage(Config.noPermission);
            return false;
        }
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (!player.hasPermission("smidge.staff") || Config.streamMode.contains(player.getUniqueId())) {
                for (int i = 0; i<200; i++){
                    Component emptyMessage = Component.text("");
                    player.sendMessage(emptyMessage);
                }
            }

        }
        Component staffBroadcast = Component.text().append(Component.text("[").color(TextColor.color(254, 63, 63))
                .append(Component.text("STAFF").color(TextColor.color(254, 254, 63)).append(Component.text("] "))
                        .append(Component.text("Chat was cleared by ").color(TextColor.color(254, 254, 63)).
                                        append(Component.text(sender.getName()).color(TextColor.color(254, 254, 63)).
                                                        append(Component.text(" but you're immune, YIPPEE")).color(TextColor.color(254,254,63)))))).build();
        Component nonStaffBroadcast = Component.text("The chat was cleared by Staff").color(TextColor.color(254,63,63));
        for (Player staff : Bukkit.getOnlinePlayers()) {
            if (staff.hasPermission("smidge.staff") && !Config.streamMode.contains(staff.getUniqueId())) {
                staff.sendMessage(staffBroadcast);
            }
            for (Player nonStaff : Bukkit.getOnlinePlayers()) {
                if (!nonStaff.hasPermission("smidge.staff") || Config.streamMode.contains(nonStaff.getUniqueId())) {
                    nonStaff.sendMessage(nonStaffBroadcast);
                }
            }
        }
        return true;
    }
}
