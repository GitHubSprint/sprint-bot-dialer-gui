/*
 * Copyright © 2021 Sprint S.A.
 * Contact: slawomir.kostrzewa@sprint.pl
 */
package pl.sprint.bot.dialer.client;

import java.io.File;
import java.util.prefs.Preferences;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Application configuration and credential persistence backed by OS-native
 * {@link Preferences} (Windows Registry / macOS Defaults / Linux userPrefs)
 * with AES-256-GCM encryption for remembered passwords.
 *
 * @author Sławomir Kostrzewa
 */
public class Config {
    private static final String DEFAULT_API = "https://192.168.254.159:8443";
    private static final String LEGACY_INI_FILE = "config.ini";

    private static final String KEY_API = "api";
    private static final String KEY_USER = "user";
    private static final String KEY_PASS = "pass";
    private static final String KEY_DIR = "dir";

    private static final Logger logger = LoggerFactory.getLogger(Config.class);
    private static final Preferences prefs = Preferences.userNodeForPackage(Config.class);

    public static String token;
    public static String api = DEFAULT_API;
    public static String lastUser = "";
    public static String lastDirecotry = System.getProperty("user.dir");
    public static String password = "";

    public static void configure() {
        try {
            migrateLegacyIniIfNeeded();

            api = prefs.get(KEY_API, DEFAULT_API);
            lastUser = prefs.get(KEY_USER, "");
            password = prefs.get(KEY_PASS, "");
            lastDirecotry = prefs.get(KEY_DIR, System.getProperty("user.dir"));
        } catch (Exception ex) {
            logger.error("Failed to load configuration from Preferences", ex);
        }
    }

    public static void saveConfigFile() {
        try {
            prefs.put(KEY_API, api != null ? api : DEFAULT_API);
            prefs.put(KEY_USER, lastUser != null ? lastUser : "");
            prefs.put(KEY_PASS, password != null ? password : "");
            prefs.put(KEY_DIR, lastDirecotry != null ? lastDirecotry : System.getProperty("user.dir"));
            prefs.flush();
        } catch (Exception ex) {
            logger.error("Failed to save configuration to Preferences", ex);
        }
    }

    /**
     * Returns the remembered username in plaintext, or empty string if none.
     */
    public static String getSavedUsername() {
        if (lastUser == null || lastUser.isEmpty() || "null".equals(lastUser)) {
            return "";
        }
        return lastUser;
    }

    /**
     * Returns the decrypted remembered password, or empty string if none.
     */
    public static String getSavedPassword() {
        return SecretStore.decrypt(password);
    }

    /**
     * Stores username and optionally encrypts and saves the password in Preferences.
     */
    public static void saveCredentials(String username, char[] rawPassword, boolean rememberPassword) {
        lastUser = username != null ? username.trim() : "";
        password = rememberPassword ? SecretStore.encrypt(rawPassword) : "";
        saveConfigFile();
    }

    private static void migrateLegacyIniIfNeeded() {
        if (prefs.get(KEY_API, null) != null) {
            return;
        }
        File legacyFile = new File(LEGACY_INI_FILE);
        if (!legacyFile.exists()) {
            return;
        }
        try {
            IniFile ini = new IniFile(LEGACY_INI_FILE);
            String legacyApi = ini.getString("APP", "API", DEFAULT_API);
            String legacyDir = ini.getString("APP", "DIR", System.getProperty("user.dir"));
            String legacyUserRaw = ini.getString("APP", "USER", "");
            String legacyPassRaw = ini.getString("APP", "PASS", "");

            String decodedUser = (legacyUserRaw != null && !legacyUserRaw.isEmpty() && !"null".equals(legacyUserRaw))
                    ? Base64Coder.strdecoder(legacyUserRaw)
                    : "";
            String decodedPass = (legacyPassRaw != null && !legacyPassRaw.isEmpty())
                    ? Tools.passwDecoder(legacyPassRaw)
                    : "";

            prefs.put(KEY_API, legacyApi);
            prefs.put(KEY_DIR, legacyDir);
            prefs.put(KEY_USER, decodedUser);
            prefs.put(KEY_PASS, SecretStore.encrypt(decodedPass));
            prefs.flush();
            logger.info("Migrated legacy config.ini settings into OS user preferences");
        } catch (Exception ex) {
            logger.warn("Legacy config.ini migration skipped: {}", ex.getMessage());
        }
    }
}
