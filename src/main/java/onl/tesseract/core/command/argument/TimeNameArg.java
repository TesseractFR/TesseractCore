package onl.tesseract.core.command.argument;

import onl.tesseract.commandBuilder.CommandArgument;
import onl.tesseract.commandBuilder.CommandArgumentBuilderSteps;
import onl.tesseract.core.command.PTimeCommand.Hours;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;

public class TimeNameArg extends CommandArgument<Hours> {

    public TimeNameArg(String name) {
        super(name);
    }

    @Override
    public void define(@NotNull CommandArgumentBuilderSteps.Parser<Hours> builder) {
        builder.parser((input, env) -> Hours.valueOf(input))
                .tabCompleter((input, env) -> Arrays.stream(Hours.values()).map(Enum::name).toList())
                .errorHandler(IllegalArgumentException.class, "Heure invalide");
    }
}
