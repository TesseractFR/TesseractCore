package onl.tesseract.core.vote;

import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import onl.tesseract.core.TesseractCorePlugin;
import onl.tesseract.core.vote.goal.VoteGoal;
import onl.tesseract.core.vote.goal.VoteGoalManager;
import onl.tesseract.lib.itembuilder.ItemBuilder;
import onl.tesseract.lib.itembuilder.ItemLoreBuilder;
import onl.tesseract.lib.menu.Menu;
import onl.tesseract.lib.menu.MenuSize;
import onl.tesseract.lib.profile.PlayerProfileService;
import onl.tesseract.lib.service.ServiceContainer;
import onl.tesseract.lib.task.TaskScheduler;
import onl.tesseract.lib.util.Util;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitTask;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Constructor;
import java.time.Duration;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;

public class VoteMenu extends Menu {

    /**
     * Menu opened by the reward button. Plugins can replace it with their own implementation, which must declare a
     * {@code (UUID, Menu)} constructor.
     * Kept as a public static field so that existing callers ({@code VoteMenu.rewardMenuClass = ...}) keep compiling.
     */
    public static volatile Class<? extends AVoteRewardMenu> rewardMenuClass = AVoteRewardMenu.class;

    /**
     * Compatibility shim for Java callers written against the former Kotlin companion object
     * ({@code VoteMenu.Companion.setRewardMenuClass(...)}).
     *
     * @deprecated use {@link VoteMenu#setRewardMenuClass(Class)}
     */
    @Deprecated
    public static final Companion Companion = new Companion();

    /**
     * @deprecated use the static methods of {@link VoteMenu}
     */
    @Deprecated
    public static final class Companion {
        private Companion() {
        }

        public Class<? extends AVoteRewardMenu> getRewardMenuClass() {
            return VoteMenu.getRewardMenuClass();
        }

        public void setRewardMenuClass(Class<? extends AVoteRewardMenu> rewardMenuClass) {
            VoteMenu.setRewardMenuClass(rewardMenuClass);
        }
    }

    public static Class<? extends AVoteRewardMenu> getRewardMenuClass() {
        return rewardMenuClass;
    }

    public static void setRewardMenuClass(Class<? extends AVoteRewardMenu> rewardMenuClass) {
        VoteMenu.rewardMenuClass = rewardMenuClass;
    }

    private final UUID playerID;
    @Nullable
    private BukkitTask buttonsTask;

    public VoteMenu(UUID playerID) {
        this(playerID, null);
    }

    public VoteMenu(UUID playerID, @Nullable Menu previous) {
        super(MenuSize.Three, "Votes", NamedTextColor.RED, previous);
        this.playerID = playerID;
    }

    public UUID getPlayerID() {
        return playerID;
    }

    @Nullable
    public BukkitTask getButtonsTask() {
        return buttonsTask;
    }

    public void setButtonsTask(@Nullable BukkitTask buttonsTask) {
        this.buttonsTask = buttonsTask;
    }

    @Override
    public void placeButtons(Player viewer) {
        fill(new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE, " ").build());
        addCloseButton();
        addBackButton();

        TaskScheduler scheduler = ServiceContainer.get(TaskScheduler.class);
        VoteService voteService = ServiceContainer.get(VoteService.class);
        scheduler.runAsyncTimer(0L, 20L, task -> {
            if (!hasViewer()) {
                task.cancel();
                return;
            }
            Map<VoteSite, Duration> remainingDurations = voteService.getRemainingTimeUntilVote(playerID);

            putAllSitesButton(remainingDurations, viewer);
        });

        scheduler.runAsyncTimer(0L, 0L, task -> {
            Map<VoteSite, Duration> remainingDurations = voteService.getRemainingTimeUntilVote(playerID);
            int index = 10;
            for (VoteSite site : voteService.getVoteSites()) {
                putSiteButton(site, remainingDurations.getOrDefault(site, Duration.ZERO), viewer, index++);
            }
            for (int i = index; i < 18; i++) {
                addButton(i, new ItemBuilder(Material.BARRIER, " ").build());
            }

            putVoteGoalButton();
            putPlayerButton();
            putTopButton();
            putRewardButton();
        });
    }

    @Override
    public void onClose(InventoryCloseEvent event) {
        if (buttonsTask != null)
            buttonsTask.cancel();
    }

    public void putRewardButton() {
        int keys = ServiceContainer.get(VoteService.class).getPlayerVotePoints(playerID);
        addButton(22, new ItemBuilder(Material.RAW_GOLD)
                        .name("Récompenses", NamedTextColor.GOLD)
                        .lore()
                        .newline()
                        .append("Mes points de vote", NamedTextColor.YELLOW)
                        .append(" : ", NamedTextColor.GRAY)
                        .append("" + keys, NamedTextColor.GOLD)
                        .newline(2)
                        .append("Cliquez pour voir les différentes récompenses", NamedTextColor.AQUA, TextDecoration.ITALIC)
                        .buildLore()
                        .build(),
                event -> {
                    try {
                        Constructor<? extends AVoteRewardMenu> constructor =
                                rewardMenuClass.getDeclaredConstructor(UUID.class, Menu.class);
                        Menu menu = constructor.newInstance(playerID, this);
                        Player currentViewer = this.viewer;
                        if (currentViewer == null)
                            return;
                        menu.open(currentViewer);
                    } catch (Exception e) {
                        TesseractCorePlugin.getInstance().getLogger()
                                .log(Level.SEVERE, "Failed to instantiate reward menu", e);
                    }
                });
    }

    public void putVoteGoalButton() {
        ItemLoreBuilder lore = new ItemLoreBuilder(45).newline()
                .append("Vote pendant les ", NamedTextColor.YELLOW)
                .append("Vote Goals", NamedTextColor.GOLD)
                .append(" pour obtenir encore plus de récompenses !", NamedTextColor.YELLOW)
                .newline()
                .append("Si tu as voté pendant un vote goal, tu recevras à la fin de celui-ci une récompense différente à chaque goal.",
                        NamedTextColor.GRAY)
                .newline(2);

        VoteGoalService voteGoalService = ServiceContainer.get(VoteGoalService.class);
        Collection<VoteGoal> goals = VoteGoalManager.getGoals();
        if (goals.isEmpty()) {
            lore = lore.append("Il n'y a pas de Vote Goal en cours pour le moment...", NamedTextColor.GRAY);
        } else {
            for (VoteGoal goal : goals) {
                int voteCount = voteGoalService.getVoteCount(goal);
                lore = lore.append("→ ", NamedTextColor.RED)
                        .append("" + voteCount, NamedTextColor.YELLOW)
                        .append("/", NamedTextColor.GRAY)
                        .append("" + goal.requiredQuantity(), NamedTextColor.YELLOW)
                        .append(" | ", NamedTextColor.WHITE, TextDecoration.OBFUSCATED)
                        .append("Temps restant : ", NamedTextColor.GRAY)
                        .append(goal.getPrintableRemainingDuration(), NamedTextColor.YELLOW)
                        .append(" | ", NamedTextColor.WHITE, TextDecoration.OBFUSCATED)
                        .append(" Récompense : ", NamedTextColor.GRAY)
                        .append(String.valueOf(goal.reward()), NamedTextColor.YELLOW)
                        .newline();
            }
        }

        addButton(2, new ItemBuilder(Material.CLOCK)
                .name("Vote Goals", NamedTextColor.GOLD)
                .lore(lore.get())
                .build());
    }

    public void putTopButton() {
        ItemLoreBuilder lore = new ItemLoreBuilder();
        VoteService voteService = ServiceContainer.get(VoteService.class);
        List<TopVoter> top = voteService.getTop();
        int index = 1;
        for (TopVoter voter : top) {
            OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(voter.playerID());
            lore.newline()
                    .append(index++ + ". ", NamedTextColor.RED)
                    .append(offlinePlayer.getName(), NamedTextColor.YELLOW)
                    .append(" : ", NamedTextColor.GRAY)
                    .append(String.valueOf(voter.voteCount()), NamedTextColor.GOLD);
        }

        lore.newline(2)
                .append("Récompenses pour les top voteurs :", NamedTextColor.YELLOW, TextDecoration.BOLD)
                .newline().append("1er : ", NamedTextColor.YELLOW).append("250 Lys d'or", NamedTextColor.GOLD)
                .newline().append("2e : ", NamedTextColor.YELLOW).append("150 Lys d'or", NamedTextColor.GOLD)
                .newline().append("3e : ", NamedTextColor.YELLOW).append("50 Lys d'or", NamedTextColor.GOLD);

        addButton(6, new ItemBuilder(Material.DIAMOND)
                .name("Top Voteurs", NamedTextColor.GOLD)
                .lore(lore.get())
                .build());
    }

    public void putPlayerButton() {
        VoteService voteService = ServiceContainer.get(VoteService.class);
        ItemLoreBuilder lore = new ItemLoreBuilder()
                .newline()
                .append("Aujourd'hui : ", NamedTextColor.YELLOW)
                .append(String.valueOf(voteService.countVotesDuringPeriod(VoteService.VotePeriod.DAILY, playerID, null)),
                        NamedTextColor.GOLD)
                .newline()
                .append("Semaine : ", NamedTextColor.YELLOW)
                .append(String.valueOf(voteService.countVotesDuringPeriod(VoteService.VotePeriod.WEEKLY, playerID, null)),
                        NamedTextColor.GOLD)
                .newline()
                .append("Mois : ", NamedTextColor.YELLOW)
                .append(String.valueOf(voteService.countVotesDuringPeriod(VoteService.VotePeriod.MONTHLY, playerID, null)),
                        NamedTextColor.GOLD)
                .newline()
                .append("Total : ", NamedTextColor.YELLOW)
                .append(String.valueOf(voteService.countVotesDuringPeriod(VoteService.VotePeriod.TOTAL, playerID, null)),
                        NamedTextColor.GOLD);

        String name = Bukkit.getOfflinePlayer(playerID).getName();
        String pseudo = name != null ? name : "??";
        addButton(4, TesseractCorePlugin.getInstance(), () -> {
            ItemStack playerHead = ServiceContainer.get(PlayerProfileService.class).getPlayerHead(playerID);
            return new ItemBuilder(playerHead)
                    .name(pseudo, NamedTextColor.GOLD)
                    .lore(lore.get())
                    .build();
        });
    }

    public void putSiteButton(VoteSite voteSite, Duration remainingDuration, Audience viewer, int index) {
        VoteService voteService = ServiceContainer.get(VoteService.class);
        ItemLoreBuilder lore = new ItemLoreBuilder().newline();
        if (remainingDuration.isZero() || remainingDuration.isNegative())
            lore.append("Va voter !", NamedTextColor.GREEN);
        else
            lore.append("Temps restant : ", NamedTextColor.GRAY)
                    .append(Util.getPrintableDuration(remainingDuration), NamedTextColor.RED);

        lore.newline(2)
                .append("Mes votes ce mois-ci : ", NamedTextColor.GRAY)
                .append(String.valueOf(voteService.countVotesDuringPeriod(VoteService.VotePeriod.MONTHLY, playerID, voteSite)),
                        NamedTextColor.GOLD)
                .newline()
                .append("Mes votes (total) : ", NamedTextColor.GRAY)
                .append(String.valueOf(voteService.countVotesDuringPeriod(VoteService.VotePeriod.TOTAL, playerID, voteSite)),
                        NamedTextColor.GOLD)
                .newline()
                .horizontalLine(40, NamedTextColor.YELLOW)
                .newline()
                .append("Tous les votes ce mois-ci : ", NamedTextColor.GRAY)
                .append(String.valueOf(voteService.countVotesDuringPeriod(VoteService.VotePeriod.MONTHLY, null, voteSite)),
                        NamedTextColor.GOLD)
                .newline()
                .append("Tous les votes (total) : ", NamedTextColor.GRAY)
                .append(String.valueOf(voteService.countVotesDuringPeriod(VoteService.VotePeriod.TOTAL, null, null)),
                        NamedTextColor.GOLD)
                .newline(2)
                .append("Clique pour obtenir le lien", NamedTextColor.AQUA);

        boolean canVote = remainingDuration.isNegative() || remainingDuration.isZero();
        addButton(index, new ItemBuilder(canVote ? Material.EMERALD_BLOCK : Material.STRUCTURE_VOID)
                        .name(voteSite.getServiceName(), NamedTextColor.YELLOW)
                        .lore(lore.get())
                        .build(),
                event -> {
                    close();
                    sendVoteLink(viewer, voteSite);
                });
    }

    public void putAllSitesButton(Map<VoteSite, Duration> remainingDurations, Audience viewer) {
        ItemLoreBuilder lore = new ItemLoreBuilder();
        remainingDurations.forEach((voteSite, duration) -> {
            lore.newline()
                    .append(voteSite.getServiceName(), NamedTextColor.YELLOW)
                    .append(" : ", NamedTextColor.GRAY);
            if (duration.isZero() || duration.isNegative())
                lore.append("Va voter !", NamedTextColor.GREEN);
            else
                lore.append(Util.getPrintableDuration(duration), NamedTextColor.RED);
        });
        lore.newline(2)
                .append("Clique pour obtenir les liens", NamedTextColor.AQUA);

        addButton(9, new ItemBuilder(Material.COMMAND_BLOCK)
                        .name("Tous les sites", NamedTextColor.GOLD)
                        .lore(lore.get())
                        .build(),
                event -> {
                    close();
                    sendVoteLinks(viewer);
                });
    }

    public void sendVoteLinks(Audience viewer) {
        ServiceContainer.get(VoteService.class).getVoteSites().forEach(site -> sendVoteLink(viewer, site));
    }

    public void sendVoteLink(Audience viewer, VoteSite site) {
        viewer.sendMessage(Component.text(site.getServiceName(), NamedTextColor.YELLOW)
                .append(Component.text(" : ", NamedTextColor.GRAY))
                .append(Component.text(site.getAddress(), NamedTextColor.GOLD)
                        .clickEvent(ClickEvent.clickEvent(ClickEvent.Action.OPEN_URL,
                                ClickEvent.Payload.string(site.getAddress())))));
    }
}
