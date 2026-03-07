package com.example.util;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;


import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class DatabaseMigrationTool {

    private final String jdbcUrl;
    private final String username;
    private final String password;
    private final String scriptPath;
    private boolean continueOnError = false;
    private boolean showQueries = true;

    private int successCount = 0;
    private int errorCount = 0;
    private List<String> errorMessages = new ArrayList<>();

    private String line(char c, int longueur) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < longueur; i++) sb.append(c);
        return sb.toString();
    }

    public DatabaseMigrationTool(String jdbcUrl, String username, String password) {
        this(jdbcUrl, username, password, "db/migration/V2_0_migration_version_2.sql");
    }

    public DatabaseMigrationTool(String jdbcUrl, String username, String password, String scriptPath) {
        this.jdbcUrl = jdbcUrl;
        this.username = username;
        this.password = password;
        this.scriptPath = scriptPath;
    }

    public void setContinueOnError(boolean continueOnError) {
        this.continueOnError = continueOnError;
    }

    public void setShowQueries(boolean showQueries) {
        this.showQueries = showQueries;
    }

    public boolean executeMigration() {
        System.out.println("\n" + line('=', 60));
        System.out.println("  OUTIL DE MIGRATION");
        System.out.println(line('=', 60));
        System.out.println("Date: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
        System.out.println("Base de données: " + jdbcUrl);
        System.out.println("Script: " + scriptPath);
        System.out.println(line('-', 60));

        successCount = 0;
        errorCount = 0;
        errorMessages.clear();

        try (Connection connection = getConnection()) {
            System.out.println(" Connecté à H2");

            String migrationScript = loadScriptFromResources();
            if (migrationScript == null) {
                System.err.println(" Script non trouvé");
                return false;
            }

            String[] instructions = migrationScript.split(";");
            System.out.println(" " + instructions.length + " instructions");

            try (Statement statement = connection.createStatement()) {
                for (int i = 0; i < instructions.length; i++) {
                    String instruction = instructions[i].trim();
                    if (instruction.isEmpty() || instruction.startsWith("--")) continue;

                    try {
                        if (showQueries) {
                            String affichage = instruction.length() > 50 ?
                                    instruction.substring(0, 50) + "..." : instruction;
                            System.out.println("  " + (i+1) + ". " + affichage);
                        }
                        statement.execute(instruction);
                        successCount++;
                    } catch (SQLException e) {
                        System.out.println("   Erreur: " + e.getMessage());
                        errorCount++;
                        errorMessages.add("Ligne " + (i+1) + ": " + e.getMessage());
                        if (!continueOnError) break;
                    }
                }
            }

            System.out.println(line('-', 60));
            System.out.println("Réussies: " + successCount);
            System.out.println(" Erreurs: " + errorCount);

            return errorCount == 0;

        } catch (Exception e) {
            System.err.println(" Erreur: " + e.getMessage());
            return false;
        }
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(jdbcUrl, username, password);
    }

    private String loadScriptFromResources() {
        try {
            String[] chemins = {
                    scriptPath,
                    "V2_0_migration_version_2.sql",
                    "db/migration/V2_0_migration_version_2.sql"
            };

            for (String chemin : chemins) {
                InputStream inputStream = getClass().getClassLoader().getResourceAsStream(chemin);
                if (inputStream != null) {
                    System.out.println("Script trouvé: " + chemin);
                    try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
                        return reader.lines().collect(Collectors.joining("\n"));
                    }
                }
            }

            System.err.println(" Script introuvable. Chemins essayés:");
            for (String chemin : chemins) {
                System.err.println("   - " + chemin);
            }
            return null;

        } catch (Exception e) {
            System.err.println(" Erreur chargement: " + e.getMessage());
            return null;
        }
    }
}
