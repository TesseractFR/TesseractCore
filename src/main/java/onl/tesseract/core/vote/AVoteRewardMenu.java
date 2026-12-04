package onl.tesseract.core.vote;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.core.boutique.BoutiqueService;
import onl.tesseract.lib.chat.ChatEntryService;
import onl.tesseract.lib.chat.ChatFormats;
import onl.tesseract.lib.itembuilder.ItemBuilder;
import onl.tesseract.lib.menu.Menu;
import onl.tesseract.lib.menu.MenuSize;
import onl.tesseract.lib.service.ServiceContainer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;
import java.util.function.IntConsumer;

public abstract class AVoteRewardMenu extends Menu {

    private final UUID playerID;

    public AVoteRewardMenu(UUID playerID, MenuSize size) {
        this(playerID, size, null);
    }

    public AVoteRewardMenu(UUID playerID, MenuSize size, @Nullable Menu previous) {
        super(size, "Récompenses", NamedTextColor.BLUE, previous);
        this.playerID = playerID;
    }

    public UUID getPlayerID() {
        return playerID;
    }

    protected void addLysDorButton(Player viewer, int index) {
        BoutiqueService boutiqueService = ServiceContainer.get(BoutiqueService.class);

        addButton(index, new ItemBuilder(Material.RAW_GOLD)
                        .name("Lys d'or", NamedTextColor.GOLD)
                        .lore()
                        .newline()
                        .append("Échanger des points de vote contre des lys d'or", NamedTextColor.GRAY)
                        .newline(2)
                        .append("1 point", NamedTextColor.YELLOW)
                        .append(" = ", NamedTextColor.GRAY)
                        .append(" 1 Lys d'or", NamedTextColor.YELLOW)
                        .buildLore()
                        .build(),
                event -> askAmount(viewer, amount -> {
                    boutiqueService.addMarketCurrency(playerID, amount);
                    Player player = Bukkit.getPlayer(playerID);
                    if (player != null)
                        player.sendMessage(ChatFormats.VOTE.append(
                                Component.text("Vous avez reçu " + amount + " Lys d'or !")));
                }));
    }

    protected void askAmount(Player viewer, IntConsumer callback) {
        close();
        ServiceContainer.get(ChatEntryService.class).getChatEntry(
                viewer,
                Component.text("Combien de points de vote voulez-vous échanger ?"),
                amountStr -> {
                    try {
                        int amount = Integer.parseInt(amountStr);
                        if (amount <= 0)
                            return;
                        VoteService voteService = ServiceContainer.get(VoteService.class);
                        if (voteService.getPlayerVotePoints(playerID) >= amount) {
                            callback.accept(amount);
                            voteService.remotePlayerVotePoints(playerID, amount);
                        } else {
                            viewer.sendMessage(ChatFormats.CHAT_ERROR.append(
                                    Component.text("Vous n'avez pas suffisamment de points de vote")));
                        }
                    } catch (NumberFormatException e) {
                        viewer.sendMessage(ChatFormats.CHAT_ERROR.append(Component.text("Nombre invalide")));
                    }
                });
    }

    protected boolean hasAmount(int amount) {
        return ServiceContainer.get(VoteService.class).getPlayerVotePoints(playerID) >= amount;
    }

    protected void usePoints(Player viewer, int amount, IntConsumer callback) {
        close();
        if (!hasAmount(amount)) {
            viewer.sendMessage(ChatFormats.CHAT_ERROR.append(
                    Component.text("Vous n'avez pas suffisamment de points de vote")));
            return;
        }
        ServiceContainer.get(VoteService.class).remotePlayerVotePoints(playerID, amount);
        callback.accept(amount);
    }
}
