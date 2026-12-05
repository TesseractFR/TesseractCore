package onl.tesseract.core.boutique.menu;

import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.core.boutique.BoutiqueService;
import onl.tesseract.core.boutique.PlayerBoutiqueInfo;
import onl.tesseract.core.cosmetics.familier.Pet;
import onl.tesseract.core.cosmetics.familier.PetCategory;
import onl.tesseract.lib.itembuilder.ItemBuilder;
import onl.tesseract.lib.menu.Menu;
import onl.tesseract.lib.menu.MenuSize;
import onl.tesseract.lib.service.ServiceContainer;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

public class PetBoutiqueMenu extends Menu {

    private final Player player;

    public PetBoutiqueMenu(Player player) {
        this(player, null);
    }

    public PetBoutiqueMenu(Player player, @Nullable Menu previous) {
        super(MenuSize.Six, "Boutique des familiers", previous);
        this.player = player;
    }

    public Player getPlayer() {
        return player;
    }

    @Override
    public void placeButtons(Player viewer) {
        fill(new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE, " ").build());
        BoutiqueService boutiqueService = ServiceContainer.get(BoutiqueService.class);
        PlayerBoutiqueInfo playerBoutiqueInfo = boutiqueService.getPlayerBoutiqueInfo(player.getUniqueId());

        int i = 0;
        for (PetCategory category : PetCategory.values()) {
            for (Pet pet : category.getPets()) {
                if (boutiqueService.hasCosmetic(player.getUniqueId(), Pet.getTypeName(), pet)) {
                    addButton(i++, new ItemBuilder(Material.STRUCTURE_VOID)
                            .name(pet.getDisplayName())
                            .lore()
                            .append("Vous possédez déjà ce familier", NamedTextColor.GRAY)
                            .buildLore()
                            .build());
                } else {
                    addButton(i++, new ItemBuilder(pet.getHead())
                                    .name(pet.getname())
                                    .lore()
                                    .append("Cliquez pour acheter ")
                                    .append(pet.getname())
                                    .newline()
                                    .append("Coût : " + pet.getPrice() + " lys d'or", NamedTextColor.GRAY)
                                    .append("Vous avez : " + playerBoutiqueInfo.getMarketCurrency() + " lys d'or",
                                            NamedTextColor.GRAY)
                                    .buildLore()
                                    .build(),
                            event -> boutiqueService.tryToBuy(player, this, pet));
                }
            }
        }

        addBackButton();
        addCloseButton();
    }
}
