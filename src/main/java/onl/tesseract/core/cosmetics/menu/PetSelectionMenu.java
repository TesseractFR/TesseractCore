package onl.tesseract.core.cosmetics.menu;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.core.boutique.BoutiqueService;
import onl.tesseract.core.boutique.PlayerBoutiqueInfo;
import onl.tesseract.core.cosmetics.CosmeticManager;
import onl.tesseract.core.cosmetics.familier.Pet;
import onl.tesseract.core.cosmetics.familier.PetCategory;
import onl.tesseract.core.cosmetics.familier.PetManager;
import onl.tesseract.lib.chat.ChatFormats;
import onl.tesseract.lib.itembuilder.ItemBuilder;
import onl.tesseract.lib.itembuilder.ItemLoreBuilder;
import onl.tesseract.lib.menu.Menu;
import onl.tesseract.lib.menu.MenuSize;
import onl.tesseract.lib.service.ServiceContainer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

public class PetSelectionMenu extends Menu {

    private final UUID playerID;
    private final PetCategory category;

    public PetSelectionMenu(UUID playerID, PetCategory category) {
        this(playerID, category, null);
    }

    public PetSelectionMenu(UUID playerID, PetCategory category, @Nullable Menu previous) {
        super(MenuSize.Two, "Sélection d'un familier", NamedTextColor.BLUE, previous);
        this.playerID = playerID;
        this.category = category;
    }

    public UUID getPlayerID() {
        return playerID;
    }

    public PetCategory getCategory() {
        return category;
    }

    @Override
    public void placeButtons(Player viewer) {
        BoutiqueService boutiqueService = ServiceContainer.get(BoutiqueService.class);
        PlayerBoutiqueInfo playerBoutiqueInfo = boutiqueService.getPlayerBoutiqueInfo(playerID);
        fill(new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE, " ").build());
        List<Pet> pets = category.getPets();
        for (int index = 0; index < pets.size(); index++) {
            Pet pet = pets.get(index);
            boolean hasPet = CosmeticManager.hasCosmetic(playerID, pet);
            ItemLoreBuilder lore = new ItemLoreBuilder().newline();
            if (hasPet)
                lore.append("Possédé", NamedTextColor.GREEN)
                        .newline(2)
                        .append("Cliquez pour invoquer " + pet.name());
            else
                lore.append("Non possédé", NamedTextColor.RED)
                        .newline(2)
                        .append("Cliquez pour acheter " + pet.name())
                        .newline()
                        .append("Coût : " + pet.getPrice() + " lys d'or", NamedTextColor.GRAY)
                        .append("Vous avez : " + playerBoutiqueInfo.getMarketCurrency() + " lys d'or",
                                NamedTextColor.GRAY);

            addButton(index,
                    new ItemBuilder(pet.getHead()).name(pet.name(), NamedTextColor.YELLOW)
                            .lore(lore.get())
                            .build(),
                    event -> {
                        if (hasPet) {
                            PetManager.invokePet(viewer, pet);
                            close();
                        } else {
                            Player player = Bukkit.getPlayer(playerID);
                            if (player != null)
                                boutiqueService.tryToBuy(player, this, pet);
                        }
                    });
        }

        addButton(13,
                new ItemBuilder(Material.NAME_TAG).name("Désinvocation", NamedTextColor.YELLOW)
                        .lore()
                        .newline()
                        .append("Cliquez pour désinvoquer votre familier", NamedTextColor.GRAY)
                        .buildLore()
                        .build(),
                event -> {
                    if (PetManager.hasPetInvocked(viewer)) {
                        PetManager.invokePet(viewer, null);
                        viewer.sendMessage(ChatFormats.PET.append(
                                Component.text("Votre familier a été désinvoqué", NamedTextColor.GREEN)));
                        close();
                    } else {
                        viewer.sendMessage(ChatFormats.PET.append(
                                Component.text("Vous n'avez pas de familier invoqué", NamedTextColor.RED)));
                    }
                });
        addBackButton();
        addCloseButton();
    }
}
