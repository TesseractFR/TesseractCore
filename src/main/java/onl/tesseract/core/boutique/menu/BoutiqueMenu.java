package onl.tesseract.core.boutique.menu;

import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.lib.itembuilder.ItemBuilder;
import onl.tesseract.lib.menu.Menu;
import onl.tesseract.lib.menu.MenuSize;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.UUID;

public class BoutiqueMenu extends Menu {

    private final UUID playerID;

    public BoutiqueMenu(UUID playerID) {
        super(MenuSize.Three, "Boutique de Tesseract", NamedTextColor.BLUE);
        this.playerID = playerID;
    }

    public UUID getPlayerID() {
        return playerID;
    }

    @Override
    public void placeButtons(Player viewer) {
        addButton(13, new ItemBuilder(Material.AMETHYST_CLUSTER)
                        .name("Tous les serveurs", NamedTextColor.LIGHT_PURPLE)
                        .lore()
                        .newline()
                        .append("Cliquez pour afficher les cosmetiques disponibles sur tout les serveurs.",
                                NamedTextColor.GRAY)
                        .buildLore().build(),
                event -> new GlobalBoutiqueMenu(playerID, this).open(viewer));
    }
}
