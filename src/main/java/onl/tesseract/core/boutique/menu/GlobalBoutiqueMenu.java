package onl.tesseract.core.boutique.menu;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.core.boutique.BoutiqueService;
import onl.tesseract.core.boutique.PlayerBoutiqueInfo;
import onl.tesseract.core.cosmetics.CosmeticManager;
import onl.tesseract.core.cosmetics.ElytraTrails;
import onl.tesseract.core.cosmetics.FlyFilter;
import onl.tesseract.core.cosmetics.TeleportationAnimation;
import onl.tesseract.core.cosmetics.familier.Pet;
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

public class GlobalBoutiqueMenu extends Menu {

    private final UUID playerID;

    public GlobalBoutiqueMenu(UUID playerID) {
        this(playerID, null);
    }

    public GlobalBoutiqueMenu(UUID playerID, @Nullable Menu previous) {
        super(MenuSize.Three, "Boutique globale", NamedTextColor.AQUA, previous);
        this.playerID = playerID;
    }

    public UUID getPlayerID() {
        return playerID;
    }

    @Override
    public void placeButtons(Player viewer) {
        Player player = Bukkit.getPlayer(playerID);
        if (player == null)
            return;
        BoutiqueService boutiqueService = ServiceContainer.get(BoutiqueService.class);
        PlayerBoutiqueInfo playerBoutiqueInfo = boutiqueService.getPlayerBoutiqueInfo(playerID);
        fill(new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE, " ").build());

        int totalPlayerTrail = CosmeticManager.getTotalPossessed(playerID, ElytraTrails.getTypeName());
        addButton(10, new ItemBuilder(Material.ELYTRA)
                        .name("Sillages des ailes")
                        .color(NamedTextColor.LIGHT_PURPLE)
                        .lore(new ItemLoreBuilder()
                                .append(totalPlayerTrail + "/" + ElytraTrails.values().length + " possédés",
                                        NamedTextColor.GRAY)
                                .newline(2)
                                .append("Customisez les particules de vos ailes", NamedTextColor.GRAY)
                                .get())
                        .build(),
                event -> new ElytraTrailBoutiqueMenu(playerID, this).open(viewer));

        int totalPlayerFlyFilter = CosmeticManager.getTotalPossessed(playerID, FlyFilter.getTypeName());
        addButton(12, new ItemBuilder(Material.BLAZE_POWDER)
                        .name("Filtre de vol & jetpack")
                        .color(NamedTextColor.DARK_GREEN)
                        .lore(new ItemLoreBuilder()
                                .append(totalPlayerFlyFilter + "/" + FlyFilter.values().length + " possédés",
                                        NamedTextColor.GRAY)
                                .newline(2)
                                .append("Des filtres qui apparaissent lorsque vous voler en Créatif ou lors de l'utilisation du jetpack en Semi-RP",
                                        NamedTextColor.GRAY)
                                .get())
                        .build(),
                event -> new FlyFilterBoutiqueMenu(playerID, this).open(viewer));

        int totalPlayerPet = CosmeticManager.getTotalPossessed(playerID, Pet.getTypeName());
        addButton(14, new ItemBuilder(Material.LEAD)
                        .name("Familier")
                        .color(NamedTextColor.BLUE)
                        .lore(new ItemLoreBuilder()
                                .append(totalPlayerPet + "/" + Pet.values().length + " possédés", NamedTextColor.GRAY)
                                .newline(2)
                                .append("De petits familiers qui vous suivent partout", NamedTextColor.GRAY)
                                .get())
                        .build(),
                event -> new PetBoutiqueMenu(player, this).open(viewer));

        int totalTPAnimationPossessed =
                CosmeticManager.getTotalPossessed(playerID, TeleportationAnimation.getTypeName());
        addButton(16, new ItemBuilder(Material.ENDER_PEARL)
                        .name("Animations de Téléportation")
                        .color(NamedTextColor.DARK_GREEN)
                        .lore(new ItemLoreBuilder()
                                .append(totalTPAnimationPossessed + "/" + TeleportationAnimation.values().length
                                        + " possédés", NamedTextColor.GRAY)
                                .newline(2)
                                .append("Customisez vos particules de téléportation", NamedTextColor.GRAY)
                                .get())
                        .build(),
                event -> new TPAnimationBoutiqueMenu(player, this).open(viewer));

        addButton(22, new ItemBuilder(Material.RAW_GOLD)
                        .name("Lys d'or", NamedTextColor.GOLD)
                        .lore(new ItemLoreBuilder()
                                .newline()
                                .append("Vous avez ", NamedTextColor.GRAY)
                                .append(String.valueOf(playerBoutiqueInfo.getMarketCurrency()), NamedTextColor.DARK_AQUA)
                                .append(" lys d'or", NamedTextColor.GRAY)
                                .newline()
                                .append("Cliquez ici pour acheter des lys d'or", NamedTextColor.GRAY)
                                .get())
                        .build(),
                event -> viewer.sendMessage(Component.text()
                        .append(Component.text("[", NamedTextColor.GOLD))
                        .append(Component.text("Cliquez ici pour acheter des lys d'or", NamedTextColor.GOLD))
                        .append(Component.text("]", NamedTextColor.GOLD))
                        .clickEvent(ClickEvent.openUrl("https://tesseract.craftingstore.net/"))));
        addBackButton();
        addCloseButton();
    }
}
