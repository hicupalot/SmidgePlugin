import github.scarsz.discordsrv.DiscordSRV;
import github.scarsz.discordsrv.dependencies.jda.api.entities.TextChannel;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NonNull;

import java.io.File;
import java.nio.file.Files;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

public class EmergencyStop implements CommandExecutor {

    private final String shutdownChannelID;
    private final String alertedUser;

    public EmergencyStop() {
        this.shutdownChannelID = loadEnvValue("MINECRAFT_CHANNEL_ID");
        this.alertedUser = loadEnvValue("ALERTED_USER");
    }

    private String loadEnvValue(String key) {
        File envFile = new File(SmidgeThing.getInstance().getDataFolder(), ".env");
        if (!envFile.exists()) {
            return System.getenv(key);
        }
        try {
            for (String line : Files.readAllLines(envFile.toPath())) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#") || !line.contains("=")) {
                    continue;
                }
                String[] parts = line.split("=", 2);
                if (parts[0].trim().equals(key)) {
                    return parts[1].trim();
                }
            }
        } catch (IOException e) {
            SmidgeThing.getInstance().getLogger().warning("Failed to read env var");
        }
        return System.getenv(key);
    }

    @Override
    public boolean onCommand(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, @NonNull String[] args) {
        FileConfiguration config = SmidgeThing.getInstance().getConfig();
        LocalDate loggedTime = LocalDate.now();

        if (!(sender instanceof Player player)) {
            sender.sendMessage(Config.notPlayer);
            return true;
        }
        if (!sender.hasPermission("smidge.staff")) {
            sender.sendMessage(Config.noPermission);
            return true;
        }
        if (args.length != 0) {
            Component variables = Component.text("[SMIDGEEMERGENCY] PLEASE ONLY TYPE THE COMMAND!").color(TextColor.color(254, 63, 63));
            sender.sendMessage(variables);
            return true;
        }
        if (!Config.temporaryConfirmation.contains(player.getUniqueId())) {
            Config.temporaryConfirmation.add(player.getUniqueId());
            Component areYouSure = Component.text("[SMIDGEEMERGENCY] ARE YOU COMPLETELY SURE YOU WANT TO SHUT DOWN THIS SERVER? THIS WILL BE LOGGED").color(TextColor.color(254, 63, 63));
            Component divider = Component.text("------------------------------------------").color(TextColor.color(254, 63, 63));
            Component ifYouAreSure = Component.text("[SMIDGEEMERGENCY] IF YOU ARE SURE RUN THIS AGAIN!!").color(TextColor.color(254, 63, 63));
            sender.sendMessage(areYouSure);
            sender.sendMessage(divider);
            sender.sendMessage(ifYouAreSure);
        } else {
            String playerLog = sender.getName() + " " + loggedTime;
            List<String> permList = config.getStringList("permanentShutDownLog");
            permList.add(playerLog);
            config.set("permanentShutDownLog", permList);
            Config.temporaryConfirmation.remove(player.getUniqueId());
            SmidgeThing.getInstance().saveConfig();

            if (DiscordSRV.isReady && shutdownChannelID != null && !shutdownChannelID.isEmpty()) {
                TextChannel channel = DiscordSRV.getPlugin().getJda().getTextChannelById(shutdownChannelID);
                if (channel != null && channel.canTalk()) {
                    String ping = "";
                    if (alertedUser != null && !alertedUser.isEmpty()) {
                        ping = "<@" + alertedUser + ">";
                    }
                    try {

                        channel.sendMessage(ping + " **EMERGENCY STOP** TRIGGERED BY " + sender.getName() + " at " + loggedTime).complete();
                    } catch (Exception e) {
                        SmidgeThing.getInstance().getLogger().warning("FAILED TO SEND MESSAGE");
                    }
                } else {
                    SmidgeThing.getInstance().getLogger().warning("Failed to find channel or failed to have messages");

                }
            }
            Bukkit.savePlayers();
            Bukkit.getWorlds().forEach(World::save);
            Bukkit.getServer().shutdown();
        }
        return true;
    }
}