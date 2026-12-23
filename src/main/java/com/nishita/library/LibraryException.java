package com.nishita.library;

import java.io.Serial;

public abstract class LibraryException extends RuntimeException {
    @Serial
    private static final long serialVersionUID = 1L;

    protected LibraryException() {
        super();
    }
}
