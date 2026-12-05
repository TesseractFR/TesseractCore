package onl.tesseract.core;

import onl.tesseract.core.achievement.AchievementService;
import onl.tesseract.core.afk.AfkManager;
import onl.tesseract.core.autochatmessage.AutoChatMessage;
import onl.tesseract.core.autochatmessage.AutoChatMessages;
import onl.tesseract.core.boutique.BoutiqueService;
import onl.tesseract.core.command.BoutiqueCommand;
import onl.tesseract.core.command.CosmeticCommand;
import onl.tesseract.core.command.FamilierCommand;
import onl.tesseract.core.command.MsgCommand;
import onl.tesseract.core.command.PTimeCommand;
import onl.tesseract.core.command.PWeatherCommand;
import onl.tesseract.core.command.ReplyToMsg;
import onl.tesseract.core.command.VoteCommand;
import onl.tesseract.core.command.staff.CosmeticCompleter;
import onl.tesseract.core.command.staff.MarketCurrencyCommand;
import onl.tesseract.core.command.staff.SocialSpy;
import onl.tesseract.core.command.staff.VoteGoalCommand;
import onl.tesseract.core.command.staff.VoteTopRewardCommand;
import onl.tesseract.core.cosmetics.TrailsAndFilterEventHandlers;
import onl.tesseract.core.cosmetics.familier.PetManager;
import onl.tesseract.core.dailyConnection.DailyConnectionService;
import onl.tesseract.core.event.ColoredChat;
import onl.tesseract.core.event.EntityBossBar;
import onl.tesseract.core.event.PlayerSit;
import onl.tesseract.core.persistence.hibernate.BDDManager;
import onl.tesseract.core.persistence.hibernate.achievement.AchievementHibernateRepository;
import onl.tesseract.core.persistence.hibernate.boutique.BoutiqueHibernateRepository;
import onl.tesseract.core.persistence.hibernate.boutique.TPlayerInfoService;
import onl.tesseract.core.persistence.hibernate.dailyConnection.DailyConnectionHibernateRepository;
import onl.tesseract.core.persistence.hibernate.title.TitleHibernateRepository;
import onl.tesseract.core.persistence.hibernate.vote.PlayerVoteHibernateRepository;
import onl.tesseract.core.persistence.hibernate.vote.PlayerVotePointsHibernateRepository;
import onl.tesseract.core.persistence.hibernate.vote.VoteSiteHibernateRepository;
import onl.tesseract.core.persistence.hibernate.vote.goal.VoteGoalHibernateRepository;
import onl.tesseract.core.placeholder.TesseractPlaceHolder;
import onl.tesseract.core.title.StaffTitle;
import onl.tesseract.core.title.TitleService;
import onl.tesseract.core.vote.VoteGoalService;
import onl.tesseract.core.vote.VoteService;
import onl.tesseract.core.vote.goal.VoteGoalManager;
import onl.tesseract.lib.TesseractLib;
import onl.tesseract.lib.service.ServiceContainer;
import onl.tesseract.lib.task.TaskScheduler;
import onl.tesseract.lib.translation.LanguageManager;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Locale;
import java.util.Objects;

public class TesseractCorePlugin extends JavaPlugin {

    /**
     * Instance of the plugin, set during {@link #onEnable()}.
     * Kept as a public static field for compatibility with existing callers.
     */
    public static TesseractCorePlugin instance;

    private BDDManager bddManager;

    public static TesseractCorePlugin getInstance() {
        return instance;
    }

    public BDDManager getBddManager() {
        return Objects.requireNonNull(bddManager, "bddManager has not been initialized");
    }

    @Override
    public void onEnable() {
        // Plugin startup logic
        instance = this;
        Config config = Config.getInstance();
        bddManager = new BDDManager(config.getDbHost(), config.getDbPort(), config.getDbUsername(),
                config.getDbPassword(), config.getDbDatabase());

        TesseractLib.INSTANCE.registerOnEnable(this);
        ServiceContainer container = ServiceContainer.getInstance();
        container.registerService(TaskScheduler.class, new TaskScheduler(this));
        container.registerService(AchievementService.class,
                new AchievementService(AchievementHibernateRepository.INSTANCE));
        TitleService titleService = container.registerService(TitleService.class,
                new TitleService(TitleHibernateRepository.INSTANCE));
        for (StaffTitle staffTitle : StaffTitle.values())
            titleService.save(staffTitle.getTitle());
        container.registerService(BoutiqueService.class,
                new BoutiqueService(BoutiqueHibernateRepository.INSTANCE));
        DailyConnectionService dailyConnectionService =
                new DailyConnectionService(config.getServerName(), DailyConnectionHibernateRepository.INSTANCE);
        container.registerService(DailyConnectionService.class, dailyConnectionService);
        VoteService voteService = container.registerService(VoteService.class, new VoteService(
                VoteSiteHibernateRepository.INSTANCE,
                PlayerVoteHibernateRepository.INSTANCE,
                PlayerVotePointsHibernateRepository.INSTANCE));
        container.registerService(VoteGoalService.class,
                new VoteGoalService(voteService, VoteGoalHibernateRepository.INSTANCE));
        container.registerService(TPlayerInfoService.class, new TPlayerInfoService());
        AfkManager afkManager = container.registerService(AfkManager.class, new AfkManager());
        afkManager.startTask();
        LanguageManager.init(
                Locale.FRANCE,
                config.getLanguageRepoBaseUrl(),
                config.getLanguageModule(),
                ServiceContainer.get(TPlayerInfoService.class));
        var pluginManager = getServer().getPluginManager();
        pluginManager.registerEvents(afkManager, this);
        pluginManager.registerEvents(new TrailsAndFilterEventHandlers(), this);
        pluginManager.registerEvents(new PetManager(), this);
        pluginManager.registerEvents(new EntityBossBar(), this);
        pluginManager.registerEvents(new PlayerSit(), this);
        pluginManager.registerEvents(new ColoredChat(), this);
        pluginManager.registerEvents(dailyConnectionService, this);

        new TesseractPlaceHolder().register();
        registerCommands();

        VoteGoalManager.startLoops();
        AutoChatMessage autoChatMessage = new AutoChatMessage();
        autoChatMessage.start();
        autoChatMessage.addMessage(AutoChatMessages.voteMessage());
        autoChatMessage.addMessage(AutoChatMessages.discordMessage());
        autoChatMessage.addMessage(AutoChatMessages.recrutementMessage());
    }

    public void registerCommands() {
        command("boutique").setExecutor(new BoutiqueCommand());
        command("familier").setExecutor(new FamilierCommand());
        command("ptime").setExecutor(new PTimeCommand());
        command("pweather").setExecutor(new PWeatherCommand());
        command("cosmetic").setExecutor(new CosmeticCommand());
        command("vote").setExecutor(new VoteCommand());
        new MarketCurrencyCommand().register(this, "marketCurrency");
        command("votetopreward").setExecutor(new VoteTopRewardCommand());
        command("cosmetic").setTabCompleter(new CosmeticCompleter());
        command("votegoal").setExecutor(new VoteGoalCommand());
        command("votegoal").setTabCompleter(new VoteGoalCommand());
        command("socialspy").setExecutor(new SocialSpy());
        command("msg").setExecutor(new MsgCommand());
        command("reply").setExecutor(new ReplyToMsg());
    }

    private PluginCommand command(String name) {
        return Objects.requireNonNull(instance.getCommand(name));
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
        if (bddManager != null)
            bddManager.close();
    }
}
