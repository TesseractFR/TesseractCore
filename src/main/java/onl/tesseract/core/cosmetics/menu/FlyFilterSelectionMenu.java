package onl.tesseract.core.cosmetics.menu;

import onl.tesseract.core.boutique.BoutiqueService;
import onl.tesseract.core.boutique.PlayerBoutiqueInfo;
import onl.tesseract.core.cosmetics.CosmeticManager;
import onl.tesseract.core.cosmetics.FlyFilter;
import onl.tesseract.lib.itembuilder.ItemBuilder;
import onl.tesseract.lib.menu.Menu;
import onl.tesseract.lib.menu.MenuSize;
import onl.tesseract.lib.service.ServiceContainer;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class FlyFilterSelectionMenu extends AbstractCosmeticMenu {

    private final UUID playerID;

    public FlyFilterSelectionMenu(UUID playerID) {
        this(playerID, null);
    }

    public FlyFilterSelectionMenu(UUID playerID, @Nullable Menu previous) {
        super(MenuSize.Three, "Filtre de vol", previous);
        this.playerID = playerID;
    }

    public UUID getPlayerID() {
        return playerID;
    }

    @Override
    public void placeButtons(Player viewer) {
        // For each existing trails
        BoutiqueService boutiqueService = ServiceContainer.get(BoutiqueService.class);
        PlayerBoutiqueInfo playerBoutiqueInfo = boutiqueService.getPlayerBoutiqueInfo(playerID);
        fill(new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE, " ").build());
        for (FlyFilter filter : FlyFilter.values()) {
            if (filter != FlyFilter.NONE) {
                boolean hasFilter = CosmeticManager.hasCosmetic(playerID, filter);
                placeCosmeticButton(filter.getIndex(), filter, hasFilter, playerID,
                        selected -> boutiqueService.setActiveFlyFilter(playerID, selected));
            } else {
                addButton(22,
                        new ItemBuilder(filter.getMaterial()).name(filter.name())
                                .enchanted(playerBoutiqueInfo.getActiveFlyFilter() == filter)
                                .build(),
                        event -> {
                            boutiqueService.setActiveFlyFilter(playerID, filter);
                            close();
                        });
            }
        }

        addBackButton();
        addCloseButton();
    }
}
