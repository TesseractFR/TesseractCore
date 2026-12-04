package onl.tesseract.core.cosmetics.menu;

import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.core.boutique.BoutiqueService;
import onl.tesseract.core.boutique.PlayerBoutiqueInfo;
import onl.tesseract.core.cosmetics.CosmeticWithMaterial;
import onl.tesseract.lib.itembuilder.ItemBuilder;
import onl.tesseract.lib.itembuilder.ItemLoreBuilder;
import onl.tesseract.lib.menu.Menu;
import onl.tesseract.lib.menu.MenuSize;
import onl.tesseract.lib.service.ServiceContainer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;
import java.util.function.Consumer;

public abstract class AbstractCosmeticMenu extends Menu {

    public AbstractCosmeticMenu(MenuSize size, String title) {
        this(size, title, null);
    }

    public AbstractCosmeticMenu(MenuSize size, String title, @Nullable Menu previous) {
        super(size, title, NamedTextColor.BLUE, previous);
    }

    protected <T extends CosmeticWithMaterial> void placeCosmeticButton(int index,
                                                                         T cosmetic,
                                                                         boolean possessed,
                                                                         UUID playerID,
                                                                         Consumer<T> onBuy) {
        BoutiqueService boutiqueService = ServiceContainer.get(BoutiqueService.class);
        PlayerBoutiqueInfo playerBoutiqueInfo = boutiqueService.getPlayerBoutiqueInfo(playerID);
        ItemLoreBuilder lore = new ItemLoreBuilder().newline();
        if (possessed)
            lore.append("Débloqué", NamedTextColor.GREEN)
                    .newline()
                    .append("Cliquez pour utiliser le cosmétique ")
                    .append(cosmetic.getDisplayName());
        else
            lore.append("Bloqué", NamedTextColor.RED).newline()
                    .append("Cliquez pour acheter ")
                    .append(cosmetic.getDisplayName())
                    .newline()
                    .append("Coût : " + cosmetic.getPrice() + " lys d'or", NamedTextColor.GRAY)
                    .newline()
                    .append("Vous avez : " + playerBoutiqueInfo.getMarketCurrency() + " lys d'or", NamedTextColor.GRAY);

        addButton(index,
                new ItemBuilder(cosmetic.getMaterial())
                        .name(cosmetic.getDisplayName())
                        .enchanted(playerBoutiqueInfo.getActiveFlyFilter().equals(cosmetic))
                        .lore(lore.get()).build(),
                event -> {
                    if (possessed) {
                        onBuy.accept(cosmetic);
                        close();
                    } else {
                        Player player = Bukkit.getPlayer(playerID);
                        if (player != null)
                            boutiqueService.tryToBuy(player, this, cosmetic);
                    }
                });
    }
}
