package onl.tesseract.core.command.staff;

import net.kyori.adventure.text.Component;
import onl.tesseract.commandBuilder.CommandContext;
import onl.tesseract.commandBuilder.annotation.Argument;
import onl.tesseract.commandBuilder.annotation.Command;
import onl.tesseract.commandBuilder.annotation.Perm;
import onl.tesseract.core.boutique.BoutiqueService;
import onl.tesseract.core.boutique.PlayerBoutiqueInfo;
import onl.tesseract.lib.chat.ChatFormats;
import onl.tesseract.lib.command.argument.IntegerCommandArgument;
import onl.tesseract.lib.command.argument.OfflinePlayerArg;
import onl.tesseract.lib.service.ServiceContainer;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@Command(permission = @Perm(value = "cosmetic.admin"))
public class MarketCurrencyCommand extends CommandContext {

    @Command
    public void give(@Argument("player") OfflinePlayerArg playerArg,
                     @Argument("amount") IntegerCommandArgument amount,
                     CommandSender sender) {
        OfflinePlayer player = playerArg.get();
        BoutiqueService boutiqueService = ServiceContainer.get(BoutiqueService.class);

        boutiqueService.addMarketCurrency(playerArg.get().getUniqueId(), amount.get());
        sender.sendMessage("Le joueur " + player.getName() + " a reçu " + amount.get() + " lys d'or");
        Player online = player.getPlayer();
        if (online != null)
            online.sendMessage(ChatFormats.COSMETICS.append(Component.text("Vous avez reçu " + amount.get() + " lys d'or")));
    }

    @Command
    public void remove(@Argument("player") OfflinePlayerArg playerArg,
                       @Argument("amount") IntegerCommandArgument amount,
                       CommandSender sender) {
        OfflinePlayer player = playerArg.get();
        BoutiqueService boutiqueService = ServiceContainer.get(BoutiqueService.class);

        boutiqueService.addMarketCurrency(playerArg.get().getUniqueId(), -amount.get());
        sender.sendMessage("Le joueur " + player.getName() + " a perdu " + amount.get() + " lys d'or");
        Player online = player.getPlayer();
        if (online != null)
            online.sendMessage(ChatFormats.COSMETICS.append(
                    Component.text("Vous avez été déduit de " + amount.get() + " lys d'or")));
    }

    @Command
    public void get(@Argument("player") OfflinePlayerArg playerArg, CommandSender sender) {
        BoutiqueService boutiqueService = ServiceContainer.get(BoutiqueService.class);
        PlayerBoutiqueInfo playerBoutiqueInfo = boutiqueService.getPlayerBoutiqueInfo(playerArg.get().getUniqueId());
        sender.sendMessage("Le joueur " + playerArg.get().getName() + " possède "
                + playerBoutiqueInfo.getMarketCurrency() + " lys d'or");
    }
}
