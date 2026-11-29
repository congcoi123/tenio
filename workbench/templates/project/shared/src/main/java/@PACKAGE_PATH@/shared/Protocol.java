package @PACKAGE@.shared;

/**
 * Application wire fields and board dimensions.
 */
public final class Protocol {

    public static final String OPERATION = "op";
    public static final String ACTION = "action";
    public static final String CELL = "cell";
    public static final String CELLS = "cells";
    public static final String REVISION = "revision";
    public static final String LOGIN = "login";
    public static final String ERROR = "error";
    public static final short UPDATE = 1;
    public static final int COLUMNS = 8;
    public static final int ROWS = 6;
    public static final int CELL_COUNT = COLUMNS * ROWS;

    private Protocol() {
    }
}
