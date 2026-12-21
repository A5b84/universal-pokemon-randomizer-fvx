package com.uprfvx.random.cli;

import com.uprfvx.random.Settings;
import com.uprfvx.random.log.GameDataDto;
import com.uprfvx.romio.romhandlers.RomHandler;
import com.uprfvx.romio.romio.RomOpener;

import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.Callable;

@SuppressWarnings("JavaPrintToLogpoint")
@Command(
        name = "UPR-FVX.jar " + GameDataCliDumper.VERB,
        description = "Saves game data from a Pokémon ROM.")
@NullMarked
public class GameDataCliDumper implements Callable<Integer> {

    public static final String VERB = "dump";

    @Option(names = "-i", required = true, description = "Path to the ROM to dump.")
    private Path inputPath;

    @Option(names = "-o", required = true, description = "Path where the game data is written.")
    private Path outputPath;

    @Option(names = "-s", description = "Path to settings file used during randomization.")
    @Nullable
    private Path settingsPath;

    @Option(
            names = {"-h", "--help"},
            usageHelp = true,
            description = "Display this help message.")
    @SuppressWarnings("unused")
    private boolean usageHelpRequested;

    @Override
    public Integer call() {
        Settings settings = createSettings();
        RomOpener.Results results = new RomOpener().openRomFile(inputPath.toFile());

        if (!results.wasOpeningSuccessful()) {
            System.err.println(
                    "Could not load ROM from " + inputPath + ": " + results.getFailType());
            return 1;
        }

        RomHandler romHandler = results.getRomHandler();
        GameDataDto gameData = GameDataDto.from(romHandler, settings);
        GameDataDto.OBJECT_MAPPER.writeValue(outputPath, gameData);
        IO.println("Succesfully saved data to " + outputPath);
        return 0;
    }

    private Settings createSettings() {
        if (settingsPath != null) {
            try (InputStream stream = Files.newInputStream(settingsPath)) {
                return Settings.readFromFileFormat(stream);
            } catch (IOException e) {
                throw new RuntimeException("Failed to read settings", e);
            }
        } else {
            System.err.println("No settings specified, using default settings.");
            return new Settings();
        }
    }
}
