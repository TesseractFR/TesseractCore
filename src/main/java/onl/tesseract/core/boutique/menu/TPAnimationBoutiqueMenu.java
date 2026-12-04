package onl.tesseract.core.boutique.menu;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.core.boutique.BoutiqueService;
import onl.tesseract.core.boutique.PlayerBoutiqueInfo;
import onl.tesseract.core.cosmetics.CosmeticPreview;
import onl.tesseract.core.cosmetics.TeleportationAnimation;
import onl.tesseract.lib.itembuilder.ItemBuilder;
import onl.tesseract.lib.menu.Menu;
import onl.tesseract.lib.menu.MenuSize;
import onl.tesseract.lib.service.ServiceContainer;
import onl.tesseract.lib.task.TaskScheduler;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

public class TPAnimationBoutiqueMenu extends Menu {

    private final Player player;

    public TPAnimationBoutiqueMenu(Player player) {
        this(player, null);
    }

    public TPAnimationBoutiqueMenu(Player player, @Nullable Menu previous) {
        super(MenuSize.Three, "Boutique des animations de téléportations", previous);
        this.player = player;
    }

    public Player getPlayer() {
        return player;
    }

    @Override
    public void placeButtons(Player viewer) {
        fill(new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE, " ").build());

        int buttonIndex = 1;
        for (TeleportationAnimation animation : TeleportationAnimation.values()) {
            if (animation == TeleportationAnimation.WATER || animation == TeleportationAnimation.ROSETTE)
                continue;
            placeAnimationButton(animation, buttonIndex, viewer);
            if (++buttonIndex == 8)
                buttonIndex = 10;
            if (buttonIndex == 13)
                buttonIndex++;
        }
        addCloseButton();
        addBackButton();
    }

    private void placeAnimationButton(TeleportationAnimation animation, int index, Player viewer) {
        BoutiqueService boutiqueService = ServiceContainer.get(BoutiqueService.class);
        PlayerBoutiqueInfo playerBoutiqueInfo = boutiqueService.getPlayerBoutiqueInfo(player.getUniqueId());
        if (boutiqueService.hasCosmetic(player.getUniqueId(), TeleportationAnimation.getTypeName(), animation)) {
            alreadyPossessedButton(index, animation);
            return;
        }

        Component previewString = CosmeticPreview.hasPreviewed(viewer.getUniqueId(), animation)
                ? Component.text("Déjà prévisualisé", NamedTextColor.RED)
                : Component.text("prévisualiser", NamedTextColor.GRAY);

        addButton(index, new ItemBuilder(animation.getIcon())
                        .name(animation.getDisplayName())
                        .lore()
                        .newline()
                        .append("Clic gauche : ", NamedTextColor.GRAY)
                        .append("Acheter", NamedTextColor.YELLOW)
                        .newline()
                        .append("Clic droit : ", NamedTextColor.GRAY)
                        .append(previewString)
                        .newline(2)
                        .append("Coût : ", NamedTextColor.GRAY)
                        .append(animation.getPrice() + " lys d'or", NamedTextColor.YELLOW)
                        .newline()
                        .append("Vous avez : ", NamedTextColor.GRAY)
                        .append(playerBoutiqueInfo.getMarketCurrency() + " lys d'or", NamedTextColor.YELLOW)
                        .buildLore()
                        .build(),
                event -> {
                    if (event.isRightClick() && !CosmeticPreview.hasPreviewed(viewer.getUniqueId(), animation)) {
                        close();
                        animation.animate(
                                ServiceContainer.get(TaskScheduler.class).getPlugin(),
                                viewer.getLocation(),
                                3.0 * 20);
                        CosmeticPreview.setPreview(viewer.getUniqueId(), animation);
                    } else if (event.isLeftClick()) {
                        boutiqueService.tryToBuy(player, this, animation);
                    }
                });
    }

    private void alreadyPossessedButton(int index, TeleportationAnimation animation) {
        addButton(index, new ItemBuilder(Material.STRUCTURE_VOID)
                .name(animation.getDisplayName())
                .lore()
                .append("Vous possédez déjà ce effet de téléportation", NamedTextColor.GRAY)
                .buildLore()
                .build());
    }
}
