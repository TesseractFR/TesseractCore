package onl.tesseract.core.command;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.commandBuilder.CommandContext;
import onl.tesseract.commandBuilder.annotation.Argument;
import onl.tesseract.commandBuilder.annotation.Command;
import onl.tesseract.commandBuilder.annotation.CommandBody;
import onl.tesseract.commandBuilder.annotation.Env;
import onl.tesseract.core.command.argument.WeatherNameArg;
import org.bukkit.WeatherType;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

@Command(
        name = "ptime",
        playerOnly = true,
        args = {@Argument(value = "weather", clazz = WeatherNameArg.class)})
public class PWeatherCommand extends CommandContext {

    @CommandBody
    public boolean onCommand(@Env(key = "weather") Weather weather, Player sender) {
        if (weather == Weather.RESET) {
            sender.resetPlayerWeather();
            sender.sendMessage(Component.text("Votre météo a été réinitialisé.", NamedTextColor.GREEN));
            return true;
        }

        if (weather.getWeatherType() != null)
            sender.setPlayerWeather(weather.getWeatherType());
        sender.sendMessage(Component.text("Météo fixé à " + weather.getWeatherType(), NamedTextColor.GREEN));
        return true;
    }

    public enum Weather {
        RESET(null),
        CLEAR(WeatherType.CLEAR),
        RAIN(WeatherType.DOWNFALL);

        @Nullable
        private final WeatherType weatherType;

        Weather(@Nullable WeatherType weatherType) {
            this.weatherType = weatherType;
        }

        @Nullable
        public WeatherType getWeatherType() {
            return weatherType;
        }
    }
}
