package onl.tesseract.core.cosmetics.menu;

import onl.tesseract.core.boutique.BoutiqueService;
import onl.tesseract.core.boutique.PlayerBoutiqueInfo;
import onl.tesseract.core.cosmetics.CosmeticManager;
import onl.tesseract.core.cosmetics.ElytraTrails;
import onl.tesseract.lib.itembuilder.ItemBuilder;
import onl.tesseract.lib.menu.Menu;
import onl.tesseract.lib.menu.MenuSize;
import onl.tesseract.lib.service.ServiceContainer;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class ElytraTrailSelectionMenu extends AbstractCosmeticMenu {

    private final UUID playerID;

    public ElytraTrailSelectionMenu(UUID playerID) {
        this(playerID, null);
    }

    public ElytraTrailSelectionMenu(UUID playerID, @Nullable Menu previous) {
        super(MenuSize.Three, "Sillages d'ailes", previous);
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
        for (ElytraTrails trail : ElytraTrails.values()) {
            if (trail != ElytraTrails.NONE) {
                boolean hasTrail = CosmeticManager.hasCosmetic(playerID, trail);
                placeCosmeticButton(trail.getIndex(), trail, hasTrail, playerID,
                        selected -> boutiqueService.setActiveElytraTrail(playerID, selected));
            } else {
                addButton(22,
                        new ItemBuilder(trail.getMaterial()).name(trail.name())
                                .enchanted(playerBoutiqueInfo.getActiveTrail() == trail)
                                .build(),
                        event -> {
                            boutiqueService.setActiveElytraTrail(playerID, trail);
                            close();
                        });
            }
        }

        addBackButton();
        addCloseButton();
    }
}
