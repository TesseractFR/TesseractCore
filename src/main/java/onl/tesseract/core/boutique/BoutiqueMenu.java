package onl.tesseract.core.boutique;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import onl.tesseract.core.persistence.hibernate.boutique.TPlayerInfo;
import onl.tesseract.core.persistence.hibernate.boutique.TPlayerInfoService;
import onl.tesseract.lib.chat.ChatFormats;
import onl.tesseract.lib.itembuilder.ItemBuilder;
import onl.tesseract.lib.itembuilder.ItemLoreBuilder;
import onl.tesseract.lib.menu.Menu;
import onl.tesseract.lib.menu.MenuService;
import onl.tesseract.lib.menu.MenuSize;
import onl.tesseract.lib.service.ServiceContainer;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public abstract class BoutiqueMenu extends Menu {

    private final Player player;

    public BoutiqueMenu(Player player, MenuSize size, String title, NamedTextColor color, @Nullable Menu previous) {
        super(size, title, color, previous);
        this.player = player;
    }

    public Player getPlayer() {
        return player;
    }

    @Override
    public void placeButtons(Player viewer) {
        fill(new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE).name(" ").build());
        addBackButton();
        addCloseButton();
        addBoutiqueButton(viewer);
    }

    protected void addBoutiqueButton(Player viewer) {
        TPlayerInfo playerInfo = ServiceContainer.get(TPlayerInfoService.class).get(player.getUniqueId());
        ItemLoreBuilder lore = new ItemLoreBuilder()
                .newline()
                .append(Component.text("Vous avez ", NamedTextColor.GRAY))
                .append(Component.text(playerInfo.getShop_point(), NamedTextColor.DARK_AQUA))
                .append(Component.text(" Points boutique.", NamedTextColor.GRAY))
                .newline()
                .append(Component.text("Vous avez ", NamedTextColor.GRAY))
                .append(Component.text(playerInfo.getMarket_currency(), NamedTextColor.DARK_AQUA))
                .append(Component.text(" lys d'or.", NamedTextColor.GRAY))
                .newline()
                .append(Component.text("Cliquez ici pour acheter des lys d'or", NamedTextColor.GRAY));

        Component nameComponent = Component.text("Lys d'or et Points Boutique", NamedTextColor.GOLD);

        ItemStack itemStack = new ItemBuilder(Material.RAW_GOLD)
                .name(nameComponent)
                .lore(lore.get())
                .build();
        addButton(size.getSize() - 5, itemStack, event -> {
            viewer.sendMessage(
                    Component.text("[", NamedTextColor.GOLD)
                            .append(Component.text(" Cliquez ici pour acheter des lys d'or", NamedTextColor.YELLOW))
                            .append(Component.text("]", NamedTextColor.GOLD))
                            .clickEvent(ClickEvent.openUrl("https://tesseract.craftingstore.net/")));
            close();
        });
    }

    protected List<Component> getPriceLore(int price, boolean containsShopPoint) {
        ItemLoreBuilder itemLore = new ItemLoreBuilder().newline()
                .append("Prix : ", NamedTextColor.GRAY)
                .newline()
                .append(price + " lys d'or" + (containsShopPoint ? " / points boutique" : ""),
                        NamedTextColor.GOLD,
                        TextDecoration.BOLD)
                .newline()
                .newline()
                .append("--- Clic gauche ---", NamedTextColor.LIGHT_PURPLE)
                .newline()
                .append("Acheter en lys d'or", NamedTextColor.AQUA);

        if (containsShopPoint) {
            itemLore.newline()
                    .newline()
                    .append("--- Clic droit ---", NamedTextColor.LIGHT_PURPLE)
                    .newline()
                    .append("Acheter en points boutique", NamedTextColor.AQUA);
        }
        return itemLore.get();
    }

    protected List<Component> getPriceLore(int price) {
        return getPriceLore(price, true);
    }

    protected void askBuyItem(ItemStack itemStack, int price, boolean withShopPoint, Player viewer) {
        Component message = Component.text("Confirmer votre achat de ")
                .append(itemStack.displayName())
                .append(Component.text(" pour " + price + (withShopPoint ? " points boutiques ?" : " lys d'or ?")));
        ServiceContainer.get(MenuService.class).openConfirmationMenu(viewer, message, this,
                () -> buyItem(itemStack, price, withShopPoint, viewer));
    }

    private void buyItem(ItemStack itemStack, int price, boolean withShopPoint, Player viewer) {
        boolean hasBuyItem = withShopPoint
                ? buyItemWithShopPoint(itemStack, price)
                : buyItemWithLysDor(itemStack, price);
        if (!hasBuyItem) {
            String moneyType = withShopPoint ? "points boutique" : "lys d'or";
            viewer.sendMessage(ChatFormats.CHAT_ERROR.append(
                    Component.text("Vous n'avez pas suffisamment de " + moneyType + ". Nécessite : " + price + ".")));
            close();
            return;
        }
        viewer.sendMessage(ChatFormats.CHAT_SUCCESS.append(Component.text("Achat réussi !")));
    }

    private boolean buyItemWithLysDor(ItemStack itemStack, int price) {
        TPlayerInfoService service = ServiceContainer.get(TPlayerInfoService.class);
        TPlayerInfo playerInfo = service.get(player.getUniqueId());
        if (playerInfo.getMarket_currency() < price)
            return false;
        service.addMarketCurrency(playerInfo, -price);
        player.getInventory().addItem(itemStack);
        return true;
    }

    private boolean buyItemWithShopPoint(ItemStack itemStack, int price) {
        TPlayerInfoService service = ServiceContainer.get(TPlayerInfoService.class);
        TPlayerInfo playerInfo = service.get(player.getUniqueId());
        if (playerInfo.getShop_point() < price)
            return false;
        service.addShopPoint(playerInfo, -price);
        player.getInventory().addItem(itemStack);
        return true;
    }
}
