package org.tenonframework.admin;

import org.tenonframework.app.App;

/**
 * Entry point of the Tenon-based admin backend.
 * The package of this class is the component scanning root.
 */
public class Main {

    public static void main(String[] args) {
        App.start(Main.class, args);
    }
}
