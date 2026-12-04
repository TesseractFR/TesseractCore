package onl.tesseract.tesseractlib.menu;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import onl.tesseract.core.persistence.hibernate.boutique.TPlayerInfo;
import onl.tesseract.core.persistence.hibernate.boutique.TPlayerInfoService;
import onl.tesseract.lib.gender.Gender;
import onl.tesseract.lib.itembuilder.CustomHeadItemBuilder;
import onl.tesseract.lib.itembuilder.ItemBuilder;
import onl.tesseract.lib.itembuilder.ItemLoreBuilder;
import onl.tesseract.lib.menu.Menu;
import onl.tesseract.lib.menu.MenuSize;
import onl.tesseract.lib.service.ServiceContainer;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class GenderMenu extends Menu {

    private static final CustomHeadItemBuilder TETE_HOMME = new ItemBuilder(Material.PLAYER_HEAD).customHead("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvM2EwOGQwZGFiYzQzNGEwOTNmMDk4YmFmNTA1YjE2NWMxNGNiZTk2NDU3M2VkOGU5ZTYxODUxNTg5MTc5NTcwIn19fQ==", "");
    private static final CustomHeadItemBuilder TETE_FEMME = new ItemBuilder(Material.PLAYER_HEAD).customHead("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMWEyMjA2ODJhYjdmMjBmYmNlOTEzMDY2MGVjOTgyMjliMzMyMGEyMzlhNDc4MmViMTUzMzg1ZWRhOWJmYmZkOCJ9fX0=", "");
    private static final CustomHeadItemBuilder TETE_AUTRE = new ItemBuilder(Material.PLAYER_HEAD).customHead("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYmFkYzA0OGE3Y2U3OGY3ZGFkNzJhMDdkYTI3ZDg1YzA5MTY4ODFlNTUyMmVlZWQxZTNkYWYyMTdhMzhjMWEifX19", "");

    private final Player player;

    public GenderMenu(Player player, Menu previous) {
        super(MenuSize.One,
                Component.text("Choisissez votre genre", NamedTextColor.LIGHT_PURPLE, TextDecoration.BOLD),
                previous);
        this.player = player;
    }

    @Override
    public void placeButtons(Player viewer) {
        fill(new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE).name(" ").build());

        addButton(2, createItem(TETE_HOMME, Gender.MALE), event -> setGender(Gender.MALE));
        addButton(4, createItem(TETE_FEMME, Gender.FEMALE), event -> setGender(Gender.FEMALE));
        addButton(6, createItem(TETE_AUTRE, Gender.OTHER), event -> setGender(Gender.OTHER));

        addBackButton();
        addCloseButton();
    }

    private void setGender(Gender gender) {
        player.sendMessage(Component.text("Vous avez bien changé votre genre en " + gender.getName() + " !",
                NamedTextColor.GREEN));
        TPlayerInfoService service = ServiceContainer.get(TPlayerInfoService.class);
        TPlayerInfo tPlayerInfo = service.get(player.getUniqueId());
        tPlayerInfo.setGenre(gender);
        service.save(tPlayerInfo);
    }

    private static ItemStack createItem(CustomHeadItemBuilder head, Gender gender) {
        ItemLoreBuilder ilb = new ItemLoreBuilder()
                .newline()
                .append("Cliquez ici pour définir votre genre en " + gender.getName() + ".", NamedTextColor.GRAY);
        return head
                .name(gender.getName(), NamedTextColor.GOLD, TextDecoration.BOLD)
                .lore(ilb.get())
                .build();
    }
}
