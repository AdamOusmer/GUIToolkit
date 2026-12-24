package com.itsmavey.guitoolkit.config;

/**
 * A mistake in a file. The message names the file and the path inside it.
 */
public final class MenuConfigException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String file;
    private final String path;

    MenuConfigException(String file, String path, String problem) {
        super(file + ": " + (path.isEmpty() ? "" : path + ": ") + problem);
        this.file = file;
        this.path = path;
    }

    public String file() {
        return file;
    }

    public String path() {
        return path;
    }
}
