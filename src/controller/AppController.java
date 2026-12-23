package controller;

import dao.SchemaDAO;

/** BUSINESS TIER - application start-up. */
public class AppController {

    /** Prepares the database (creates missing tables and starter data). Throws if MySQL cannot be reached. */
    public static void startup() {
        SchemaDAO.ensureSchema();
    }
}
