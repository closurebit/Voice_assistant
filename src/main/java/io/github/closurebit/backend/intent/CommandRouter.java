package io.github.closurebit.backend.intent;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class CommandRouter {
    private static final Logger log = LoggerFactory.getLogger(CommandRouter.class);

    public void execute(IntentMatch match) {
        if (match == null) {
           log.info("No intent matched");
           return; 
        }

        switch (match.intent().action()) {
            case "lights_on" -> log.info("ACTION: turn lights on");
            case "lights_off" -> log.info("ACTION: turn lights off");
            case "time_now" -> log.info("ACTION: show current time");
            default -> log.info("ACTION: unknown action = {}", match.intent().action());
        }
    }
}