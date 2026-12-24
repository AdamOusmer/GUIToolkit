package com.itsmavey.guitoolkit.config;

import java.util.Optional;

/**
 * Everything menu files can use, starting with the built-in types.
 */
public final class Extensions {

    private final Registry<ActionType> actions = new Registry<>("an action");
    private final Registry<RequirementType> requirements = new Registry<>("a requirement");
    private final Registry<PlaceholderType> placeholders = new Registry<>("a placeholder");
    private final Registry<ArgumentType> arguments = new Registry<>("an argument type");
    private final Registry<ItemType> items = new Registry<>("an item type");
    private final Registry<ContentType> contents = new Registry<>("a content type");
    private Owner owner;

    public Extensions() {
        BuiltInActions.register(actions);
        BuiltInRequirements.register(requirements);
        BuiltInPlaceholders.register(placeholders);
        BuiltInArguments.register(arguments);
        contents.register("method", settings -> settings.owner().method(settings.string("value")));
    }

    /**
     * Lets menu files name members of this object. {@code field: shop} at the top of a menu keeps the loaded {@code Menu}
     * in the field {@code shop}, and {@code content: "method: fillShop"} calls a method with the parameters of
     * {@link Content#place}. Both may be private.
     */
    public Extensions owner(Object owner) {
        this.owner = new Owner(owner);
        return this;
    }

    public Registry<ActionType> actions() {
        return actions;
    }

    public Registry<RequirementType> requirements() {
        return requirements;
    }

    public Registry<PlaceholderType> placeholders() {
        return placeholders;
    }

    public Registry<ArgumentType> arguments() {
        return arguments;
    }

    public Registry<ItemType> items() {
        return items;
    }

    public Registry<ContentType> contents() {
        return contents;
    }

    Optional<Owner> owner() {
        return Optional.ofNullable(owner);
    }
}
