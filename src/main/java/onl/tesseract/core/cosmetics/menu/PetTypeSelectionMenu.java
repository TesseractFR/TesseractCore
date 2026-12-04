package onl.tesseract.core.cosmetics.menu;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.core.cosmetics.familier.PetCategory;
import onl.tesseract.core.cosmetics.familier.PetManager;
import onl.tesseract.lib.chat.ChatFormats;
import onl.tesseract.lib.itembuilder.ItemBuilder;
import onl.tesseract.lib.menu.Menu;
import onl.tesseract.lib.menu.MenuSize;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class PetTypeSelectionMenu extends Menu {

    private final UUID playerID;

    public PetTypeSelectionMenu(UUID playerID) {
        this(playerID, null);
    }

    public PetTypeSelectionMenu(UUID playerID, @Nullable Menu previous) {
        super(MenuSize.Two, "Les familiers", NamedTextColor.BLUE, previous);
        this.playerID = playerID;
    }

    public UUID getPlayerID() {
        return playerID;
    }

    @Override
    public void placeButtons(Player viewer) {
        fill(new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE, " ").build());
        PetCategory[] categories = PetCategory.values();
        for (int index = 0; index < categories.length; index++) {
            PetCategory petCategory = categories[index];
            addButton(index,
                    new ItemBuilder(petCategory.getHead())
                            .name("Familiers de type " + petCategory.name(), NamedTextColor.YELLOW)
                            .lore()
                            .newline()
                            .append("Cliquez pour avoir la liste des familiers du type " + petCategory,
                                    NamedTextColor.GRAY)
                            .buildLore()
                            .build(),
                    event -> new PetSelectionMenu(playerID, petCategory, this).open(viewer));
        }

        addButton(13,
                new ItemBuilder(Material.NAME_TAG)
                        .name("Désinvocation", NamedTextColor.YELLOW)
                        .lore()
                        .newline()
                        .append("Cliquez pour désinvoquer votre familier", NamedTextColor.GRAY)
                        .buildLore()
                        .build(),
                event -> {
                    if (PetManager.invokedPets.get(viewer.getUniqueId()) != null) {
                        PetManager.invokePet(viewer, null);
                        viewer.sendMessage(ChatFormats.PET.append(
                                Component.text("Votre familier a été désinvoqué", NamedTextColor.GREEN)));
                        close();
                    }
                });
        addBackButton();
        addCloseButton();
    }
}
