package io.github.closurebit.backend.commands;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class BrowserCommand implements Command {
    private static final Logger log = LoggerFactory.getLogger(BrowserCommand.class);

    private final String browserCommand;

    public BrowserCommand(String browserCommand) {
        this.browserCommand = browserCommand;
    }

    @Override
    public void execute() {
        try {
            ProcessBuilder pb = new ProcessBuilder("cmd.exe", "/c", "start", browserCommand);
            pb.start();
            log.info("The browser is running: {}", browserCommand);
        } catch (Exception e) {
            log.error("Couldn't start the browser: {}", browserCommand, e);
        }
    }
}