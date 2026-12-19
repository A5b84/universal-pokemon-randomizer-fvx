package com.uprfvx.random.cli;

import com.uprfvx.random.Settings;
import com.uprfvx.random.log.GameDataDto;
import com.uprfvx.romio.romhandlers.RomHandler;
import com.uprfvx.romio.romio.RomOpener;

import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import tools.jackson.databind.ObjectMapper;

import java.nio.file.Path;
import java.util.concurrent.Callable;

@SuppressWarnings("JavaPrintToLogpoint")
@Command(name = "UPR-FVX.jar " + GameDataCliDumper.VERB, description = "Saves game data from a Pokémon ROM.")
public class GameDataCliDumper implements Callable<Integer> {

    public static final String VERB = "dump";

    @Option(names = "-i", required = true, description = "Path to the ROM to dump.")
    private Path inputPath;

    @Option(names = "-o", required = true, description = "Path where the game data is written.")
    private Path outputPath;

    @Option(
            names = {"-h", "--help"},
            usageHelp = true,
            description = "Display this help message.")
    @SuppressWarnings("unused")
    private boolean usageHelpRequested;

    @Override
    public Integer call() {
        RomOpener.Results results = new RomOpener().openRomFile(inputPath.toFile());

        if (!results.wasOpeningSuccessful()) {
            System.err.println(
                    "Could not load ROM from " + inputPath + ": " + results.getFailType());
            return 1;
        }

        RomHandler romHandler = results.getRomHandler();
        GameDataDto gameData = GameDataDto.from(romHandler, new Settings());
        new ObjectMapper().writeValue(outputPath, gameData);
        IO.println("Succesfully saved data to " + outputPath);
        return 0;
    }
}
