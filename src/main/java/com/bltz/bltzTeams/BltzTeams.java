package com.bltz.bltzTeams;

import com.bltz.bltzTeams.commands.TeamAdminCommand;
import com.bltz.bltzTeams.commands.TeamCommand;
import com.bltz.bltzTeams.database.DatabaseProvider;
import com.bltz.bltzTeams.database.H2DatabaseProvider;
import com.bltz.bltzTeams.database.YamlDatabaseProvider;
import com.bltz.bltzTeams.gui.TeamGUI;
import com.bltz.bltzTeams.listeners.TeamCrystalListener;
import com.bltz.bltzTeams.listeners.TeamEchestListener;
import com.bltz.bltzTeams.listeners.TeamListener;
import com.bltz.bltzTeams.managers.AllyRequestManager;
import com.bltz.bltzTeams.managers.ChatManager;
import com.bltz.bltzTeams.managers.InviteManager;
import com.bltz.bltzTeams.managers.SoundManager;
import com.bltz.bltzTeams.managers.TeamInventoryManager;
import com.bltz.bltzTeams.managers.TeamManager;
import com.bltz.bltzTeams.placeholders.TeamPlaceholders;
import com.bltz.bltzTeams.utils.ConfigUtils;
import com.bltz.bltzTeams.utils.MessageUtils;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

public class BltzTeams extends JavaPlugin {

    private static BltzTeams instance;

    private DatabaseProvider databaseProvider;
    private TeamManager teamManager;
    private ChatManager chatManager;
    private InviteManager inviteManager;
    private AllyRequestManager allyRequestManager;
    private TeamInventoryManager teamInventoryManager;
    private SoundManager soundManager;
    private ConfigUtils configUtils;
    private MessageUtils messageUtils;
    private TeamGUI teamGUI;
    private FileConfiguration langConfig;
    private BukkitTask cleanupTask;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        loadLanguage();
        try {
            initDatabase();
        } catch (RuntimeException e) {
            getLogger().severe("Cannot enable bltzTeams: " + e.getMessage());
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        initManagers();
        registerCommands();
        registerListeners();
        registerPlaceholders();
        startCleanupTask();
        getLogger().info("[BltzTeams] Enabled successfully!");
    }

    @Override
    public void onDisable() {
        if (cleanupTask != null) {
            cleanupTask.cancel();
            cleanupTask = null;
        }
        if (teamInventoryManager != null) {
            teamInventoryManager.saveAll();
        }
        if (databaseProvider != null) {
            databaseProvider.close();
        }
        instance = null;
        getLogger().info("[BltzTeams] Disabled.");
    }

    private void loadLanguage() {
        String lang = getConfig().getString("language", "en");
        String fileName = "messages_" + lang + ".yml";
        File langFile = new File(getDataFolder() + "/messages", fileName);
        if (!langFile.exists() && getResource("messages/" + fileName) == null) {
            fileName = "messages_en.yml";
            langFile = new File(getDataFolder() + "/messages", fileName);
        }

        if (!langFile.exists()) {
            langFile.getParentFile().mkdirs();
            saveResource("messages/" + fileName, false);
        }

        langConfig = YamlConfiguration.loadConfiguration(langFile);
        InputStream is = getResource("messages/" + fileName);
        if (is != null) {
            try (is) {
                YamlConfiguration defaults = YamlConfiguration.loadConfiguration(
                        new InputStreamReader(is, StandardCharsets.UTF_8));
                langConfig.setDefaults(defaults);
            } catch (Exception e) {
                getLogger().warning("Cannot load language defaults: " + e.getMessage());
            }
        }
    }

    private void initDatabase() {
        String dbType = getConfig().getString("database.type", "h2").toLowerCase(Locale.ROOT);
        if (dbType.equals("h2")) {
            String filename = getConfig().getString("database.filename", "bltzteams_data");
            databaseProvider = new H2DatabaseProvider(this, filename);
        } else if (dbType.equals("yaml")) {
            databaseProvider = new YamlDatabaseProvider(this);
        } else {
            throw new IllegalArgumentException("Unsupported database type: " + dbType);
        }
        databaseProvider.init();
    }

    private void initManagers() {
        configUtils = new ConfigUtils(this);
        messageUtils = new MessageUtils(this);
        chatManager = new ChatManager();
        inviteManager = new InviteManager(configUtils.getInviteExpirySeconds() * 1000L);
        allyRequestManager = new AllyRequestManager(configUtils.getAllyRequestExpirySeconds() * 1000L);
        soundManager = new SoundManager(this);
        teamManager = new TeamManager(this, databaseProvider);
        teamInventoryManager = new TeamInventoryManager(this, databaseProvider);
        teamGUI = new TeamGUI(this);
    }

    private void registerCommands() {
        TeamCommand teamCmd = new TeamCommand(this);
        getCommand("team").setExecutor(teamCmd);
        getCommand("team").setTabCompleter(teamCmd);

        TeamAdminCommand adminCmd = new TeamAdminCommand(this);
        getCommand("teamad").setExecutor(adminCmd);
        getCommand("teamad").setTabCompleter(adminCmd);
    }

    private void registerListeners() {
        getServer().getPluginManager().registerEvents(new TeamListener(this), this);
        getServer().getPluginManager().registerEvents(new TeamCrystalListener(this), this);
        getServer().getPluginManager().registerEvents(new TeamEchestListener(this), this);
    }

    private void registerPlaceholders() {
        if (getServer().getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new TeamPlaceholders(this).register();
            getLogger().info("[BltzTeams] PlaceholderAPI hooked successfully.");
        } else {
            getLogger().info("[BltzTeams] PlaceholderAPI not found, placeholders disabled.");
        }
    }

    private void startCleanupTask() {
        cleanupTask = getServer().getScheduler().runTaskTimer(this, () -> {
            if (inviteManager != null) inviteManager.removeExpired();
            if (allyRequestManager != null) allyRequestManager.removeExpired();
        }, 1200L, 1200L);
    }

    public void reloadPlugin() {
        if (teamInventoryManager != null) {
            teamInventoryManager.saveAll();
        }
        if (databaseProvider != null) {
            databaseProvider.close();
        }
        reloadConfig();
        loadLanguage();
        initDatabase();
        initManagers();
    }

    public static BltzTeams getInstance() {
        return instance;
    }

    public DatabaseProvider getDatabaseProvider() {
        return databaseProvider;
    }

    public TeamManager getTeamManager() {
        return teamManager;
    }

    public ChatManager getChatManager() {
        return chatManager;
    }

    public InviteManager getInviteManager() {
        return inviteManager;
    }

    public AllyRequestManager getAllyRequestManager() {
        return allyRequestManager;
    }

    public TeamInventoryManager getTeamInventoryManager() {
        return teamInventoryManager;
    }

    public SoundManager getSoundManager() {
        return soundManager;
    }

    public ConfigUtils getConfigUtils() {
        return configUtils;
    }

    public MessageUtils getMessageUtils() {
        return messageUtils;
    }

    public TeamGUI getTeamGUI() {
        return teamGUI;
    }

    public FileConfiguration getLangConfig() {
        return langConfig;
    }
}
