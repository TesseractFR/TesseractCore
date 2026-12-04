package onl.tesseract.core.boutique.menu;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.core.boutique.BoutiqueService;
import onl.tesseract.core.boutique.PlayerBoutiqueInfo;
import onl.tesseract.core.cosmetics.CosmeticManager;
import onl.tesseract.core.cosmetics.ElytraTrails;
import onl.tesseract.lib.itembuilder.ItemBuilder;
import onl.tesseract.lib.itembuilder.ItemLoreBuilder;
import onl.tesseract.lib.menu.Menu;
import onl.tesseract.lib.menu.MenuSize;
import onl.tesseract.lib.service.ServiceContainer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class ElytraTrailBoutiqueMenu extends Menu {

    private final UUID playerID;

    public ElytraTrailBoutiqueMenu(UUID playerID) {
        this(playerID, null);
    }

    public ElytraTrailBoutiqueMenu(UUID playerID, @Nullable Menu previous) {
        super(MenuSize.Three, Component.text("Boutique des illages d'ailes"), previous);
        this.playerID = playerID;
    }

    public UUID getPlayerID() {
        return playerID;
    }

    @Override
    public void placeButtons(Player viewer) {
        BoutiqueService boutiqueService = ServiceContainer.get(BoutiqueService.class);
        PlayerBoutiqueInfo playerInfo = boutiqueService.getPlayerBoutiqueInfo(playerID);
        fill(new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE, " ").build());
        for (ElytraTrails trail : ElytraTrails.values()) {
            if (trail == ElytraTrails.NONE)
                continue;
            if (!CosmeticManager.hasCosmetic(playerID, trail)) {
                addButton(trail.getIndex(),
                        new ItemBuilder(trail.getMaterial())
                                .name(trail.getDisplayName())
                                .lore(new ItemLoreBuilder()
                                        .append("Cliquez pour acheter ")
                                        .append(trail.getDisplayName())
                                        .newline()
                                        .append("Coût : " + trail.getPrice() + " lys d'or", NamedTextColor.GRAY)
                                        .newline()
                                        .append("Vous avez : " + playerInfo.getMarketCurrency() + " lys d'or",
                                                NamedTextColor.GRAY)
                                        .get())
                                .build(),
                        event -> {
                            Player player = Bukkit.getPlayer(playerID);
                            if (player != null)
                                boutiqueService.tryToBuy(player, this, trail);
                        });
            } else {
                addButton(trail.getIndex(), new ItemBuilder(Material.STRUCTURE_VOID)
                        .name(trail.getDisplayName())
                        .lore(new ItemLoreBuilder().append("Vous possédez déjà ce sillage", NamedTextColor.GRAY).get())
                        .build());
            }
        }
        addBackButton();
        addCloseButton();
    }
}
