package onl.tesseract.core.cosmetics.menu;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import onl.tesseract.core.boutique.BoutiqueService;
import onl.tesseract.core.boutique.menu.GlobalBoutiqueMenu;
import onl.tesseract.core.cosmetics.CosmeticManager;
import onl.tesseract.core.cosmetics.TeleportationAnimation;
import onl.tesseract.lib.chat.ChatFormats;
import onl.tesseract.lib.itembuilder.ItemBuilder;
import onl.tesseract.lib.menu.Menu;
import onl.tesseract.lib.menu.MenuSize;
import onl.tesseract.lib.service.ServiceContainer;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public class CosmeticTPMenu extends AbstractCosmeticMenu {

    private final UUID playerID;

    public CosmeticTPMenu(UUID playerID) {
        this(playerID, null);
    }

    public CosmeticTPMenu(UUID playerID, @Nullable Menu previous) {
        super(MenuSize.Three, "Particules de téléportation", previous);
        this.playerID = playerID;
    }

    public UUID getPlayerID() {
        return playerID;
    }

    @Override
    public void placeButtons(Player viewer) {
        BoutiqueService boutiqueService = ServiceContainer.get(BoutiqueService.class);
        fill(new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE, " ").build());

        addBackButton();
        addCloseButton();

        List<TeleportationAnimation> animations = Arrays.stream(TeleportationAnimation.values())
                .filter(animation -> animation != TeleportationAnimation.ROSETTE)
                .toList();
        for (int index = 0; index < animations.size(); index++) {
            TeleportationAnimation animation = animations.get(index);
            boolean hasAnimation = CosmeticManager.hasCosmetic(playerID, animation);
            if (animation == TeleportationAnimation.WATER && !hasAnimation) {
                hasAnimation = true;
                CosmeticManager.giveCosmetic(playerID, animation);
            }
            int buttonIndex = index < 8 ? index : index + 1;
            placeCosmeticButton(buttonIndex, animation, hasAnimation, playerID,
                    selected -> boutiqueService.setTpAnimation(playerID, selected));
        }

        // VIP
        if (CosmeticManager.hasCosmetic(playerID, TeleportationAnimation.ROSETTE)) {
            addButton(22, new ItemBuilder(Material.END_ROD)
                            .name("Rosace", NamedTextColor.LIGHT_PURPLE)
                            .lore()
                            .newline()
                            .append("Cliquez pour utiliser le filtre", TextColor.color(255, 177, 255))
                            .buildLore()
                            .build(),
                    event -> {
                        close();
                        boutiqueService.setTpAnimation(playerID, TeleportationAnimation.ROSETTE);
                        viewer.sendMessage(ChatFormats.COSMETICS_SUCCESS.append(
                                Component.text("Votre animation de téléportation a été changé.")));
                    });
        } else {
            addButton(22, new ItemBuilder(Material.END_ROD)
                            .name("Rosace", NamedTextColor.LIGHT_PURPLE)
                            .lore()
                            .newline()
                            .append("Exclusive au ", TextColor.color(255, 177, 255))
                            .append("VIP", NamedTextColor.LIGHT_PURPLE)
                            .buildLore()
                            .build(),
                    event -> new GlobalBoutiqueMenu(playerID, this).open(viewer));
        }
    }
}
