package com.itsmavey.guitoolkit.config;

/**
 * Reads one kind of requirement, written in the same ways as an action.
 */
@FunctionalInterface
public interface RequirementType {

    Requirement create(Settings settings);
}
