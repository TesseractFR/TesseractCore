package onl.tesseract.core.vote;

import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.lib.itembuilder.ItemBuilder;
import onl.tesseract.lib.menu.Menu;
import onl.tesseract.lib.menu.MenuSize;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class DefaultVoteRewardMenu extends AVoteRewardMenu {

    public DefaultVoteRewardMenu(UUID playerID, MenuSize size) {
        this(playerID, size, null);
    }

    public DefaultVoteRewardMenu(UUID playerID, MenuSize size, @Nullable Menu previous) {
        super(playerID, size, previous);
    }

    @Override
    public void placeButtons(Player viewer) {
        fill(new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE, " ").build());
        addBackButton();
        addCloseButton();

        addNoRewardButton(4);
    }

    public void addNoRewardButton(int index) {
        addButton(index, new ItemBuilder(Material.STRUCTURE_VOID)
                .name("Récompense", NamedTextColor.GOLD)
                .lore()
                .newline()
                .append("Il n'y a pour l'instant aucune récompense disponible pour ce serveur. Pas de panique ! Tes points de vote peuvent "
                        + "être utilisés sur les serveurs suivants :")
                .newline()
                .append("→ SemiRP")
                .buildLore()
                .build());
    }
}
