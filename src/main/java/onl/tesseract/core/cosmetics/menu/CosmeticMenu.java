package onl.tesseract.core.cosmetics.menu;

import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.core.cosmetics.CosmeticManager;
import onl.tesseract.core.cosmetics.ElytraTrails;
import onl.tesseract.core.cosmetics.FlyFilter;
import onl.tesseract.core.cosmetics.familier.Pet;
import onl.tesseract.lib.itembuilder.ItemBuilder;
import onl.tesseract.lib.menu.Menu;
import onl.tesseract.lib.menu.MenuSize;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class CosmeticMenu extends Menu {

    private final UUID playerID;

    public CosmeticMenu(UUID playerID) {
        this(playerID, null);
    }

    public CosmeticMenu(UUID playerID, @Nullable Menu previous) {
        super(MenuSize.Three, "Menu des cosmétiques", NamedTextColor.AQUA, previous);
        this.playerID = playerID;
    }

    public UUID getPlayerID() {
        return playerID;
    }

    @Override
    public void placeButtons(Player viewer) {
        fill(new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE, " ").build());

        int totalPlayerTrail = CosmeticManager.getTotalPossessed(playerID, ElytraTrails.getTypeName());
        addButton(10, new ItemBuilder(Material.ELYTRA)
                        .name("Sillages des ailes", NamedTextColor.LIGHT_PURPLE)
                        .lore()
                        .newline()
                        .append(totalPlayerTrail + "/" + ElytraTrails.values().length + " possédés", NamedTextColor.GRAY)
                        .newline(2)
                        .append("Customisez les particules de vos ailes", NamedTextColor.GRAY)
                        .buildLore()
                        .build(),
                event -> new ElytraTrailSelectionMenu(playerID, this).open(viewer));

        int totalPlayerFlyFilter = CosmeticManager.getTotalPossessed(playerID, FlyFilter.getTypeName());
        addButton(12, new ItemBuilder(Material.BLAZE_POWDER)
                        .name("Filtre de vol & jetpack", NamedTextColor.DARK_GREEN)
                        .lore()
                        .newline()
                        .append(totalPlayerFlyFilter + "/" + FlyFilter.values().length + " possédés", NamedTextColor.GRAY)
                        .newline(2)
                        .append("Des filtres qui apparaissent lorsque vous voler en Créatif ou lors de l'utilisation du jetpack en Semi-RP",
                                NamedTextColor.GRAY)
                        .buildLore()
                        .build(),
                event -> new FlyFilterSelectionMenu(playerID, this).open(viewer));

        int totalPlayerPet = CosmeticManager.getTotalPossessed(playerID, Pet.getTypeName());
        addButton(14, new ItemBuilder(Material.LEAD)
                        .name("Familier", NamedTextColor.BLUE)
                        .lore()
                        .newline()
                        .append(totalPlayerPet + "/" + Pet.values().length + " possédés", NamedTextColor.GRAY)
                        .newline(2)
                        .append("De petits familiers qui vous suivent partout", NamedTextColor.GRAY)
                        .buildLore()
                        .build(),
                event -> new PetTypeSelectionMenu(playerID, this).open(viewer));

        addButton(16, new ItemBuilder(Material.ENDER_PEARL)
                        .name("Téléportations", NamedTextColor.BLUE)
                        .lore()
                        .newline()
                        .append("Customisez les particules de téléportation", NamedTextColor.GRAY)
                        .buildLore()
                        .build(),
                event -> new CosmeticTPMenu(playerID, this).open(viewer));

        addBackButton();
        addCloseButton();
    }
}
