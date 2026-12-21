package com.cookiebuild.cookiedough;

import java.time.Duration;
import java.util.Date;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Sign;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

import com.cookiebuild.cookiedough.chat.ChatManager;
import com.cookiebuild.cookiedough.config.CookieDoughConfigMigrator;
import com.cookiebuild.cookiedough.admin.AdminBridge;
import com.cookiebuild.cookiedough.admin.RuntimeVersionSnapshotPublisher;
import com.cookiebuild.cookiedough.admin.moderation.ModerationService;
import com.cookiebuild.cookiedough.commands.LobbyCommand;
import com.cookiebuild.cookiedough.commands.MessageTestCommand;
import com.cookiebuild.cookiedough.commands.SessionDiagnosticCommand;
import com.cookiebuild.cookiedough.commands.QuickPlayCommand;
import com.cookiebuild.cookiedough.commands.RallyCommand;
import com.cookiebuild.cookiedough.commands.RulesCommand;
import com.cookiebuild.cookiedough.commands.SocialSafetyCommand;
import com.cookiebuild.cookiedough.commands.SupportLinkCommand;
import com.cookiebuild.cookiedough.commands.PartyCommand;
import com.cookiebuild.cookiedough.commands.PracticeCommand;
import com.cookiebuild.cookiedough.commands.EventsCommand;
import com.cookiebuild.cookiedough.commands.GoalsCommand;
import com.cookiebuild.cookiedough.commands.FeedbackCommand;
import com.cookiebuild.cookiedough.commands.AppLinkCommand;
import com.cookiebuild.cookiedough.commands.FriendCommand;
import com.cookiebuild.cookiedough.game.GameManager;
import com.cookiebuild.cookiedough.listener.BaseEventBlocker;
import com.cookiebuild.cookiedough.listener.NPCReloadListener;
import com.cookiebuild.cookiedough.listener.PlayerChatListener;
import com.cookiebuild.cookiedough.listener.PlayerWrapperListener;
import com.cookiebuild.cookiedough.listener.WorldEventListener;
import com.cookiebuild.cookiedough.lobby.GameNPC;
import com.cookiebuild.cookiedough.lobby.LobbyManager;
import com.cookiebuild.cookiedough.lobby.PlayerHubMenu;
import com.cookiebuild.cookiedough.scheduler.MessageScheduler;
import com.cookiebuild.cookiedough.retention.PartyManager;
import com.cookiebuild.cookiedough.retention.PracticeManager;
import com.cookiebuild.cookiedough.retention.RallyManager;
import com.cookiebuild.cookiedough.retention.CommunityEventManager;
import com.cookiebuild.cookiedough.retention.PlayerGoalTracker;
import com.cookiebuild.cookiedough.retention.FriendManager;
import com.cookiebuild.cookiedough.retention.RetentionRewardService;
import com.cookiebuild.cookiedough.service.MinigameProgressionService;
import com.cookiebuild.cookiedough.service.PlayerStatsService;
import com.cookiebuild.cookiedough.service.PlayerSessionRecoveryService;
import com.cookiebuild.cookiedough.service.MobileLinkService;
import com.cookiebuild.cookiedough.listener.PlayerTransitionFlightGuard;
import com.cookiebuild.cookiedough.utils.HibernateUtil;
import com.cookiebuild.cookiedough.utils.LocaleManager;
import com.cookiebuild.cookiedough.cosmetics.CosmeticActivation;
import com.cookiebuild.cookiedough.cosmetics.CosmeticEffects;
import com.cookiebuild.cookiedough.cosmetics.CosmeticService;
import com.cookiebuild.cookiedough.cosmetics.CosmeticsMenu;
import com.cookiebuild.cookiedough.cosmetics.JpaCosmeticRepository;

public final class CookieDough extends JavaPlugin {
    private static CookieDough instance;
    private LobbyManager lobbyManager;
    private LocaleManager localeManager;
    private MessageScheduler messageScheduler;
    private ChatManager chatManager;
    private PlayerWrapperListener playerWrapperListener;
    private PartyManager partyManager;
    private RallyManager rallyManager;
    private PracticeManager practiceManager;
    private CommunityEventManager communityEventManager;
    private PlayerGoalTracker goalTracker;
    private FriendManager friendManager;
    private PlayerHubMenu playerHubMenu;
    private MobileLinkService mobileLinkService;
    private AppLinkCommand appLinkCommand;
    private SupportLinkCommand supportLinkCommand;
    private AdminBridge adminBridge;
    private PlayerTransitionFlightGuard playerTransitionFlightGuard;
    private CosmeticService cosmeticService;
    private CosmeticEffects cosmeticEffects;
    private CosmeticsMenu cosmeticsMenu;
    private CosmeticActivation cosmeticActivation;
    private RetentionRewardService retentionRewards;
    private com.cookiebuild.cookiedough.social.SocialMenu socialMenu;
    private final com.cookiebuild.cookiedough.theme.ThemeService themeService =
            new com.cookiebuild.cookiedough.theme.ThemeService();
    private com.cookiebuild.cookiedough.theme.ThemeController themeController;

    public static CookieDough getInstance() {
        return instance;
    }

    public void registerListeners() {
        getServer().getPluginManager().registerEvents(new BaseEventBlocker(), this);
        playerWrapperListener = new PlayerWrapperListener();
        getServer().getPluginManager().registerEvents(playerWrapperListener, this);
        getServer().getPluginManager().registerEvents(new WorldEventListener(), this);
        getServer().getPluginManager().registerEvents(new PlayerChatListener(chatManager), this);
        getServer().getPluginManager().registerEvents(lobbyManager, this);
        getServer().getPluginManager().registerEvents(playerHubMenu, this);
        getServer().getPluginManager().registerEvents(practiceManager, this);
        getServer().getPluginManager().registerEvents(cosmeticsMenu, this);
        getServer().getPluginManager().registerEvents(socialMenu, this);
        getServer().getPluginManager().registerEvents(cosmeticEffects, this);
        getServer().getPluginManager().registerEvents(cosmeticActivation, this);
        getServer().getPluginManager().registerEvents(retentionRewards, this);
        getServer().getPluginManager().registerEvents(
                new com.cookiebuild.cookiedough.retention.SoireeMotdListener(communityEventManager), this);
    }

    /** Seasonal theme state; never null, empty when no theme is active. */
    public com.cookiebuild.cookiedough.theme.ThemeService getThemeService() {
        return themeService;
    }

    public void showAdventReminder(org.bukkit.entity.Player player) {
        if (themeController != null) themeController.advent().showReminder(player);
    }

    public LobbyManager getLobbyManager() {
        return lobbyManager;
    }

    public static PlayerStatsService getPlayerStatsService() {
        return new PlayerStatsService(null);
    }

    public static MinigameProgressionService createMinigameProgressionService() {
        return new MinigameProgressionService(null);
    }

    public LocaleManager getLocaleManager() {
        if (localeManager == null) {
            localeManager = new LocaleManager();
        }
        return localeManager;
    }

    public ChatManager getChatManager() {
        return chatManager;
    }

    public PartyManager getPartyManager() {
        return partyManager;
    }

    public RallyManager getRallyManager() {
        return rallyManager;
    }

    public PracticeManager getPracticeManager() {
        return practiceManager;
    }

    public PlayerTransitionFlightGuard getPlayerTransitionFlightGuard() {
        return playerTransitionFlightGuard;
    }

    public PlayerGoalTracker getGoalTracker() {
        return goalTracker;
    }

    public FriendManager getFriendManager() {
        return friendManager;
    }

    /** "Friends & party" menu (Java inventory / Bedrock form); call {@code open(player)} on the main thread. */
    public com.cookiebuild.cookiedough.social.SocialMenu getSocialMenu() {
        return socialMenu;
    }

    public PlayerHubMenu getPlayerHubMenu() {
        return playerHubMenu;
    }

    public CosmeticService getCosmeticService() {
        return cosmeticService;
    }

    public CosmeticEffects getCosmeticEffects() {
        return cosmeticEffects;
    }

    /** Shop / cosmetics menu (Java inventory or Bedrock form). Hub: {@code getCosmeticsMenu().openShop(player)}. */
    public CosmeticsMenu getCosmeticsMenu() {
        return cosmeticsMenu;
    }

    /** Welcome trail, lobby hotbar entry and post-match cosmetic offer; null before enable. */
    public CosmeticActivation getCosmeticActivation() {
        return cosmeticActivation;
    }

    /** Login calendar, returning-player welcome and website reward grants. */
    public RetentionRewardService getRetentionRewards() {
        return retentionRewards;
    }

    public CommunityEventManager getCommunityEventManager() {
        return communityEventManager;
    }

    /** Public, non-damaging effect hook for minigames after they decide a winner. */
    public void playCosmeticVictoryEffect(org.bukkit.entity.Player winner) {
        if (cosmeticEffects != null) cosmeticEffects.playVictoryEffect(winner);
    }

    public MessageScheduler getMessageScheduler() {
        return messageScheduler;
    }

    public ModerationService getModerationService() {
        return adminBridge == null ? null : adminBridge.moderation();
    }

    @Override
    public void onEnable() {
        getLogger().info("Enabling CookieDough");
        instance = this;
        saveDefaultConfig();
        YamlConfiguration persistedConfig = YamlConfiguration.loadConfiguration(
                new java.io.File(getDataFolder(), "config.yml"));
        var defaults = getConfig().getDefaults();
        if (defaults == null) {
            throw new IllegalStateException("Bundled CookieDough configuration defaults are unavailable");
        }
        CookieDoughConfigMigrator.Result configMigration = CookieDoughConfigMigrator.migrate(
                getConfig(), persistedConfig, defaults);
        if (configMigration.futureVersion()) {
            getLogger().warning("config.yml version " + configMigration.previousVersion()
                    + " is newer than supported version " + CookieDoughConfigMigrator.CURRENT_VERSION
                    + "; it was preserved without downgrade");
        }
        configMigration.unsupportedKeys().forEach(path -> getLogger().warning(
                "Unsupported config.yml key retained for operator review: " + path));
        getConfig().options().copyDefaults(true);
        saveConfig();
        GameManager.setGlobalAdmissionsOpen(true);

        // Initialize utilities
        HibernateUtil.initialize();
        int recoveredSessions = new PlayerSessionRecoveryService().recoverOpenSessions(new Date());
        if (recoveredSessions > 0) {
            getLogger().warning("Closed " + recoveredSessions
                    + " player session(s) left open by the previous server process");
        }
        getLocaleManager();
        playerTransitionFlightGuard = new PlayerTransitionFlightGuard(this);
        chatManager = new ChatManager();
        partyManager = new PartyManager(this);
        rallyManager = new RallyManager(this);
        goalTracker = new PlayerGoalTracker(this);
        friendManager = new FriendManager(this);
        socialMenu = new com.cookiebuild.cookiedough.social.SocialMenu(this, friendManager, partyManager);
        practiceManager = new PracticeManager(this);
        communityEventManager = new CommunityEventManager(this);
        cosmeticService = new CosmeticService(new JpaCosmeticRepository());
        cosmeticService.setActiveSeasons(themeService::activeSeasonIds);
        cosmeticEffects = new CosmeticEffects(this, cosmeticService);
        cosmeticsMenu = new CosmeticsMenu(this, cosmeticService, cosmeticEffects);
        cosmeticActivation = new CosmeticActivation(this, cosmeticService, cosmeticEffects, cosmeticsMenu);
        retentionRewards = new RetentionRewardService(this);
        String mobileLinkPepper = System.getenv("MOBILE_LINK_PEPPER");
        if (MobileLinkService.isValidPepper(mobileLinkPepper)) {
            mobileLinkService = new MobileLinkService(mobileLinkPepper);
        } else {
            getLogger().warning("Mobile account linking is disabled: MOBILE_LINK_PEPPER must be a non-placeholder secret of at least 32 characters");
        }

        // Initialize managers
        lobbyManager = new LobbyManager(this);
        playerHubMenu = new PlayerHubMenu(this, lobbyManager, goalTracker, friendManager);
        messageScheduler = new MessageScheduler(this, getLocaleManager());
        messageScheduler.start();
        adminBridge = AdminBridge.createIfEnabled(this).orElse(null);
        if (adminBridge != null) {
            adminBridge.start();
        }
        RuntimeVersionSnapshotPublisher.start(this);

        NPCReloadListener npcReloadListener = new NPCReloadListener();
        getServer().getPluginManager().registerEvents(npcReloadListener, this);
        GameNPC.setReloadListener(npcReloadListener);

        // Setup Lobby NPCs
        setupLobbyNPCs();

        // Register listeners
        registerListeners();
        cosmeticEffects.start();
        startSeasonalThemes();

        // Persist a durable play-time checkpoint. After an unclean restart the
        // recovery path closes sessions at this checkpoint instead of counting
        // the whole server outage as play time.
        Bukkit.getScheduler().runTaskTimer(this,
                () -> PlayerWrapperListener.checkpointActiveSessions(new Date()),
                20L * 30L, 20L * 30L);

        // Register commands
        registerCommands();

        // Start scheduled tasks
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            GameManager.tickGames();
            rallyManager.tick(GameManager.getGames());
        }, 0, 20);
        partyManager.start();
        rallyManager.start();
        retentionRewards.start();
        getLogger().info("MessageScheduler initialized and started");

        getLogger().info("CookieDough enabled!");
    }

    /**
     * Seasonal themes only show things to clients (fake blocks, player time,
     * non-persistent entities, sounds): no world or archive is ever modified.
     */
    private void startSeasonalThemes() {
        com.cookiebuild.cookiedough.theme.hunt.HuntRewards rewards =
                new com.cookiebuild.cookiedough.theme.hunt.HuntRewards() {
                    @Override
                    public boolean coins(java.util.UUID playerId, String key, int amount) {
                        boolean paid = new MinigameProgressionService(null)
                                .claimGlobalReward(playerId, "theme:" + key, amount);
                        if (paid) com.cookiebuild.cookiedough.lobby.LobbyScoreboard.invalidatePlayerCache(playerId);
                        return paid;
                    }

                    @Override
                    public boolean cosmetic(java.util.UUID playerId, String cosmeticId, String source) {
                        return cosmeticService.grantReward(playerId, cosmeticId, source)
                                == CosmeticService.GrantResult.GRANTED;
                    }
                };
        themeController = new com.cookiebuild.cookiedough.theme.ThemeController(this, themeService,
                new com.cookiebuild.cookiedough.theme.hunt.PostgresCollectibleRepository(), rewards);
        themeController.start();
    }

    private void setupLobbyNPCs() {
        java.util.Set<String> paused = com.cookiebuild.cookiedough.lobby.GamePresentation.pausedGames(
                getConfig().getConfigurationSection("lobby.game-selectors"));
        com.cookiebuild.cookiedough.lobby.GamePresentation.setPausedGames(paused);
        getLogger().info("LOBBY_PAUSED_MODES " + (paused.isEmpty() ? "none" : String.join(",", paused)));
        World lobbyWorld = getServer().getWorld("lobby");
        if (lobbyWorld == null) {
            getLogger().severe("Lobby world not found! NPCs cannot be created.");
            return;
        }

        // Initialize lobby signs (restore from main branch and add more)
        try {
            // First sign at original location (0, 8, 12) - will show first game (Pitchout)
            org.bukkit.block.BlockState firstState = lobbyWorld.getBlockAt(0, 8, 12).getState();
            Sign gameSign1 = firstState instanceof Sign sign ? sign : null;
            if (gameSign1 != null) {
                lobbyManager.addGameSign(gameSign1);
                getLogger().info("Added game sign #1 at (0, 8, 12): " + gameSign1);
            } else {
                getLogger().warning("No sign found at (0, 8, 12) in lobby world");
            }

            // Second sign above the first one (0, 9, 12) - will show second game
            // (MicroBattles)
            org.bukkit.block.BlockState secondState = lobbyWorld.getBlockAt(0, 9, 12).getState();
            Sign gameSign2 = secondState instanceof Sign sign ? sign : null;
            if (gameSign2 != null) {
                lobbyManager.addGameSign(gameSign2);
                getLogger().info("Added game sign #2 at (0, 9, 12): " + gameSign2);
            } else {
                getLogger().warning("No sign found at (0, 9, 12) in lobby world");
            }

            // Log total signs registered
            int registeredSigns = (gameSign1 != null ? 1 : 0) + (gameSign2 != null ? 1 : 0);
            getLogger().info("Total game signs registered: " + registeredSigns);

        } catch (Exception e) {
            getLogger().warning("Failed to add hardcoded signs: " + e.getMessage());
        }

        ConfigurationSection selectors = getConfig().getConfigurationSection("lobby.game-selectors");
        if (selectors == null) {
            getLogger().severe("No lobby.game-selectors are configured; game NPCs cannot be created.");
            return;
        }

        for (String selectorKey : selectors.getKeys(false)) {
            ConfigurationSection selector = selectors.getConfigurationSection(selectorKey);
            if (selector == null || !selector.getBoolean("enabled", true)) {
                continue;
            }
            String gameName = selector.getString("game");
            if (gameName == null || gameName.isBlank()) {
                // A ConfigurationSection created from an older persisted YAML does
                // not inherit newly copied nested defaults. Resolve the embedded
                // default explicitly before falling back to the selector key.
                org.bukkit.configuration.Configuration defaults = getConfig().getDefaults();
                gameName = defaults == null ? selectorKey : defaults.getString(
                        "lobby.game-selectors." + selectorKey + ".game", selectorKey);
            }
            World world = getServer().getWorld(selector.getString("world", "lobby"));
            if (world == null) {
                getLogger().warning("Skipping " + gameName + " selector: configured world is not loaded");
                continue;
            }
            Location location = new Location(world,
                    selector.getDouble("x"), selector.getDouble("y"), selector.getDouble("z"),
                    (float) selector.getDouble("yaw"), (float) selector.getDouble("pitch"));
            java.util.List<Double> offset = selector.getDoubleList("statue-offset");
            Vector statueOffset = offset.size() == 3
                    ? new Vector(offset.get(0), offset.get(1), offset.get(2))
                    : new Vector(2, 0, 0);
            lobbyManager.addGameNpc(gameName, location, statueOffset);
        }
        lobbyManager.setupSkyblockBillboard();
        lobbyManager.startSkyblockGuide();
    }

    public void registerCommands() {
        getCommand("lobby").setExecutor(new LobbyCommand(lobbyManager));
        getCommand("hub").setExecutor(new LobbyCommand(lobbyManager));
        getCommand("messagetest").setExecutor(new MessageTestCommand());
        getCommand("sessiondiag").setExecutor(new SessionDiagnosticCommand());
        getCommand("quickplay").setExecutor(new QuickPlayCommand(lobbyManager));
        SocialSafetyCommand socialSafety = new SocialSafetyCommand(chatManager, friendManager);
        getCommand("mute").setExecutor(socialSafety);
        getCommand("block").setExecutor(socialSafety);
        getCommand("report").setExecutor(socialSafety);
        getCommand("party").setExecutor(new PartyCommand(partyManager, socialMenu));
        getCommand("rally").setExecutor(new RallyCommand(rallyManager));
        getCommand("rules").setExecutor(new RulesCommand());
        getCommand("practice").setExecutor(new PracticeCommand(practiceManager));
        getCommand("events").setExecutor(new EventsCommand(communityEventManager));
        getCommand("goals").setExecutor(new GoalsCommand(goalTracker));
        FriendCommand friendCommand = new FriendCommand(friendManager, socialMenu);
        getCommand("friend").setExecutor(friendCommand);
        getCommand("friend").setTabCompleter(friendCommand);
        getCommand("menu").setExecutor((sender, command, label, args) -> {
            if (sender instanceof org.bukkit.entity.Player player) {
                playerHubMenu.open(player);
            } else {
                sender.sendMessage("This command can only be used by players.");
            }
            return true;
        });
        getCommand("feedback").setExecutor(new FeedbackCommand());
        getCommand("calendrier").setExecutor((sender, command, label, args) -> {
            if (sender instanceof org.bukkit.entity.Player player) {
                retentionRewards.showCalendar(player);
            } else {
                sender.sendMessage("This command can only be used by players.");
            }
            return true;
        });
        com.cookiebuild.cookiedough.theme.ThemeCommand themeCommand =
                new com.cookiebuild.cookiedough.theme.ThemeCommand(themeController);
        getCommand("theme").setExecutor(themeCommand);
        getCommand("theme").setTabCompleter(themeCommand);
        getCommand("musique").setExecutor(
                new com.cookiebuild.cookiedough.theme.music.MusicCommand(themeController.music()));
        getCommand("cosmetics").setExecutor((sender, command, label, args) -> {
            if (sender instanceof org.bukkit.entity.Player player) {
                cosmeticsMenu.open(player);
            } else {
                sender.sendMessage("This command can only be used by players.");
            }
            return true;
        });
        getCommand("fly").setExecutor((sender, command, label, args) -> {
            if (sender instanceof org.bukkit.entity.Player player) {
                cosmeticsMenu.toggleFlight(player);
            } else {
                sender.sendMessage("This command can only be used by players.");
            }
            return true;
        });
        if (mobileLinkService != null) {
            appLinkCommand = new AppLinkCommand(this, mobileLinkService);
            supportLinkCommand = new SupportLinkCommand(this, mobileLinkService);
            getCommand("app").setExecutor(appLinkCommand);
            getCommand("support").setExecutor(supportLinkCommand);
        } else {
            getCommand("app").setExecutor((sender, command, label, args) -> {
                sender.sendMessage(sender instanceof org.bukkit.entity.Player player
                        ? LocaleManager.getMessage("app.error.unavailable", player.locale())
                        : "The Cookie Build app link service is temporarily unavailable.");
                return true;
            });
            getCommand("support").setExecutor((sender, command, label, args) -> {
                sender.sendMessage(sender instanceof org.bukkit.entity.Player player
                        ? LocaleManager.getMessage("support.link.error", player.locale())
                        : "The Cookie Build support link service is temporarily unavailable.");
                return true;
            });
        }
    }

    @Override
    public void onDisable() {
        if (themeController != null) {
            themeController.stop();
        }
        if (cosmeticEffects != null) {
            cosmeticEffects.stop();
        }
        if (adminBridge != null) {
            adminBridge.close();
        }
        if (lobbyManager != null) {
            lobbyManager.shutdown();
        }
        if (messageScheduler != null) {
            messageScheduler.stop();
        }
        if (goalTracker != null) {
            goalTracker.shutdown();
        }
        if (retentionRewards != null) {
            retentionRewards.shutdown(Duration.ofSeconds(5));
        }
        if (appLinkCommand != null) {
            appLinkCommand.shutdown(Duration.ofSeconds(5));
        }
        if (supportLinkCommand != null) {
            supportLinkCommand.shutdown(Duration.ofSeconds(5));
        }
        if (partyManager != null) {
            partyManager.shutdown(Duration.ofSeconds(5));
        }
        if (rallyManager != null) {
            rallyManager.shutdown(Duration.ofSeconds(5));
        }
        if (friendManager != null) {
            friendManager.shutdown(Duration.ofSeconds(5));
        }

        PlayerWrapperListener.shutdownGracefully(Duration.ofSeconds(5));

        Bukkit.getOnlinePlayers().forEach(player ->
                player.kickPlayer("Server is shutting down. Please try again later."));

        HibernateUtil.shutdown();

        getLogger().info("CookieDough disabled!");
    }
}
