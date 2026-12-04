package onl.tesseract.core.command.argument;

import onl.tesseract.commandBuilder.CommandArgument;
import onl.tesseract.commandBuilder.CommandArgumentBuilderSteps;
import onl.tesseract.core.command.PWeatherCommand.Weather;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;

public class WeatherNameArg extends CommandArgument<Weather> {

    public WeatherNameArg(String name) {
        super(name);
    }

    @Override
    public void define(@NotNull CommandArgumentBuilderSteps.Parser<Weather> builder) {
        builder.parser((input, env) -> Weather.valueOf(input))
                .tabCompleter((input, env) -> Arrays.stream(Weather.values()).map(Enum::name).toList())
                .errorHandler(IllegalArgumentException.class, "Météo invalide");
    }
}
