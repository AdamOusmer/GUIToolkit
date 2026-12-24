package com.itsmavey.guitoolkit.config;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

final class ActionList {

    static final ActionList NONE = new ActionList(Collections.emptyList());

    private static final int CERTAIN = 100;

    private final List<Step> steps;

    private ActionList(List<Step> steps) {
        this.steps = steps;
    }

    ActionList(Settings settings, String key) {
        this(settings.entries(key).stream().map(Step::new).collect(Collectors.toList()));
    }

    void run(MenuContext context) {
        for (Step step : steps) {
            if (context.isStopped()) {
                return;
            }
            step.run(context);
        }
    }

    private static final class Step {

        private final Action action;
        private final int delayTicks;
        private final int chance;
        private final ActionList otherwise;

        private Step(Settings settings) {
            this.action = settings.create(Extensions::actions, ActionType::create);
            this.delayTicks = settings.integer("delay", 0, 0, Integer.MAX_VALUE);
            this.chance = settings.integer("chance", CERTAIN, 0, CERTAIN);
            this.otherwise = new ActionList(settings, "otherwise");
        }

        private void run(MenuContext context) {
            if (chance < CERTAIN && ThreadLocalRandom.current().nextInt(CERTAIN) >= chance) {
                otherwise.run(context);
            } else if (delayTicks > 0) {
                context.after(delayTicks, () -> action.run(context));
            } else {
                action.run(context);
            }
        }
    }
}
