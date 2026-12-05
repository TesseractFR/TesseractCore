package onl.tesseract.core.command;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.commandBuilder.CommandContext;
import onl.tesseract.commandBuilder.annotation.Argument;
import onl.tesseract.commandBuilder.annotation.Command;
import onl.tesseract.commandBuilder.annotation.CommandBody;
import onl.tesseract.commandBuilder.annotation.Env;
import onl.tesseract.core.command.argument.TimeNameArg;
import org.bukkit.entity.Player;

@Command(
        name = "ptime",
        playerOnly = true,
        args = {@Argument(value = "time", clazz = TimeNameArg.class)})
public class PTimeCommand extends CommandContext {

    @CommandBody
    public boolean onCommand(@Env(key = "time") Hours time, Player sender) {
        if (time == Hours.RESET) {
            sender.resetPlayerTime();
            sender.sendMessage(Component.text("Votre temps a été réinitialisé.", NamedTextColor.GREEN));
            return true;
        }

        sender.setPlayerTime(time.getValue(), false);
        sender.sendMessage(Component.text("Temps fixé à " + time.getValue(), NamedTextColor.GREEN));
        return true;
    }

    public enum Hours {
        RESET(0),
        NOON(6000),
        SUNSET(12000),
        NIGHT(13000),
        MIDNIGHT(18000),
        SUNRISE(23000);

        private long value;

        Hours(long value) {
            this.value = value;
        }

        public long getValue() {
            return value;
        }

        public void setValue(long value) {
            this.value = value;
        }
    }
}
