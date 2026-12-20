package tasktracker;

import tasktracker.cli.CommandLineArguments;
import tasktracker.cli.ExceptionHandler;
import tasktracker.cli.ExitCode;
import tasktracker.cli.TaskCli;
import tasktracker.repository.JsonTaskRepository;
import tasktracker.service.TaskService;

import java.nio.file.Path;

public class Main {

    public static void main(String[] args) {
        boolean debug = false;

        ExitCode exitCode;

        try {
            CommandLineArguments arguments = CommandLineArguments.parse(args);

            debug = arguments.debug();

            TaskCli cli = new TaskCli(() ->
                    new TaskService(
                            new JsonTaskRepository(Path.of("tasks.json"))
                    )
            );

            exitCode = cli.run(arguments.commandArgs());
        } catch (RuntimeException e) {
            exitCode = ExceptionHandler.handle(e, System.err, debug);
        }

        System.exit(exitCode.getValue());
    }
}