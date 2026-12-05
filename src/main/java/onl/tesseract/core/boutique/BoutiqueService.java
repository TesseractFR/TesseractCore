package onl.tesseract.core.boutique;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.core.cosmetics.Cosmetic;
import onl.tesseract.core.cosmetics.CosmeticManager;
import onl.tesseract.core.cosmetics.ElytraTrails;
import onl.tesseract.core.cosmetics.FlyFilter;
import onl.tesseract.core.cosmetics.TeleportationAnimation;
import onl.tesseract.lib.chat.ChatFormats;
import onl.tesseract.lib.menu.Menu;
import onl.tesseract.lib.menu.MenuService;
import onl.tesseract.lib.service.ServiceContainer;
import org.bukkit.entity.Player;

import java.util.UUID;

public class BoutiqueService {

    private final BoutiqueRepository repository;

    public BoutiqueService(BoutiqueRepository repository) {
        this.repository = repository;
    }

    public PlayerBoutiqueInfo getPlayerBoutiqueInfo(UUID playerID) {
        PlayerBoutiqueInfo info = repository.getById(playerID);
        return info != null ? info : new PlayerBoutiqueInfo(playerID);
    }

    public boolean hasCosmetic(UUID playerID, String type, Cosmetic cosmetic) {
        return CosmeticManager.hasCosmetic(playerID, cosmetic);
    }

    public void buyCosmetic(UUID playerID, Cosmetic cosmetic) {
        if (getPlayerBoutiqueInfo(playerID).getMarketCurrency() < cosmetic.getPrice())
            return;

        repository.addMarketCurrency(playerID, -cosmetic.getPrice());
        CosmeticManager.giveCosmetic(playerID, cosmetic);
    }

    public void addMarketCurrency(UUID playerID, int amount) {
        repository.addMarketCurrency(playerID, amount);
    }

    public void tryToBuy(Player player, Menu mainMenu, Cosmetic cosmetic) {
        PlayerBoutiqueInfo playerBoutiqueInfo = getPlayerBoutiqueInfo(player.getUniqueId());
        if (playerBoutiqueInfo.getMarketCurrency() >= cosmetic.getPrice()) {
            ServiceContainer.get(MenuService.class).openConfirmationMenu(
                    player,
                    Component.text("Êtes vous sur de vouloir acheter le cosmétique ").append(cosmetic.getDisplayName()),
                    mainMenu,
                    () -> buyCosmetic(player.getUniqueId(), cosmetic));
        } else {
            mainMenu.close();
            player.sendMessage(ChatFormats.COSMETICS_ERROR.append(
                    Component.text("Vous n'avez pas assez de lys d'or, cliquez ici pour en acheter")
                            .hoverEvent(HoverEvent.showText(
                                    Component.text("Cliquez ici pour accéder à la boutique.", NamedTextColor.GOLD)))
                            .clickEvent(ClickEvent.openUrl("https://tesseract.craftingstore.net/"))));
        }
    }

    public void setActiveElytraTrail(UUID playerID, ElytraTrails trail) {
        repository.setActiveTrail(playerID, trail);
    }

    public void setActiveFlyFilter(UUID playerID, FlyFilter filter) {
        repository.setActiveFilter(playerID, filter);
    }

    public void setTpAnimation(UUID playerID, TeleportationAnimation animation) {
        repository.setActiveTpAnimation(playerID, animation);
    }
}
