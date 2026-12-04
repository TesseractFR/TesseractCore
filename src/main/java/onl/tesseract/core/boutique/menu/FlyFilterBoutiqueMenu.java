package onl.tesseract.core.boutique.menu;

import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.core.boutique.BoutiqueService;
import onl.tesseract.core.boutique.PlayerBoutiqueInfo;
import onl.tesseract.core.cosmetics.CosmeticManager;
import onl.tesseract.core.cosmetics.FlyFilter;
import onl.tesseract.lib.itembuilder.ItemBuilder;
import onl.tesseract.lib.menu.Menu;
import onl.tesseract.lib.menu.MenuSize;
import onl.tesseract.lib.service.ServiceContainer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class FlyFilterBoutiqueMenu extends Menu {

    private final UUID playerID;

    public FlyFilterBoutiqueMenu(UUID playerID) {
        this(playerID, null);
    }

    public FlyFilterBoutiqueMenu(UUID playerID, @Nullable Menu previous) {
        super(MenuSize.Three, "Boutique des filtres de vol", previous);
        this.playerID = playerID;
    }

    public UUID getPlayerID() {
        return playerID;
    }

    @Override
    public void placeButtons(Player viewer) {
        fill(new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE, " ").build());
        BoutiqueService boutiqueService = ServiceContainer.get(BoutiqueService.class);
        PlayerBoutiqueInfo playerBoutiqueInfo = boutiqueService.getPlayerBoutiqueInfo(playerID);

        for (FlyFilter filter : FlyFilter.values()) {
            if (filter == FlyFilter.NONE)
                continue;
            if (!CosmeticManager.hasCosmetic(playerID, filter)) {
                addButton(filter.getIndex(), new ItemBuilder(filter.getMaterial(), filter.name())
                                .lore()
                                .append("Cliquez pour acheter ")
                                .append(filter.getDisplayName())
                                .newline()
                                .append("Coût : " + filter.getPrice() + " lys d'or", NamedTextColor.GRAY)
                                .newline()
                                .append("Vous avez : " + playerBoutiqueInfo.getMarketCurrency() + " lys d'or",
                                        NamedTextColor.GRAY)
                                .buildLore()
                                .build(),
                        event -> {
                            Player player = Bukkit.getPlayer(playerID);
                            if (player != null)
                                boutiqueService.tryToBuy(player, this, filter);
                        });
            } else {
                addButton(filter.getIndex(), new ItemBuilder(Material.STRUCTURE_VOID)
                        .name(filter.getDisplayName())
                        .lore()
                        .append("Vous possédez déjà ce sillage", NamedTextColor.GRAY)
                        .buildLore()
                        .build());
            }
        }

        addCloseButton();
        addBackButton();
    }
}
