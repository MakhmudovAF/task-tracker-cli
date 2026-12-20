package tasktracker.cli;

import java.util.Arrays;
import java.util.Objects;

public record CommandLineArguments(boolean debug, String[] commandArgs) {

    public CommandLineArguments {
        Objects.requireNonNull(commandArgs, "Аргументы не должны быть null");

        commandArgs = commandArgs.clone();
    }

    public static CommandLineArguments parse(String[] args) {
        Objects.requireNonNull(args, "Аргументы не должны быть null");

        boolean debug = args.length > 0 && "--debug".equals(args[0]);

        String[] commandArgs = debug
                ? Arrays.copyOfRange(args, 1, args.length)
                : args;

        return new CommandLineArguments(debug, commandArgs);
    }

    @Override
    public String[] commandArgs() {
        return commandArgs.clone();
    }
}