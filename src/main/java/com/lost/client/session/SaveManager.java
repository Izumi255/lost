package com.lost.client.session;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

public class SaveManager {

    private static final String SAVE_FILE = "lost_save.properties";
    private static Properties props = new Properties();

    static {
        loadSave();
    }

    public static void loadSave() {
        File file = new File(SAVE_FILE);
        if (file.exists()) {
            try (FileInputStream in = new FileInputStream(file)) {
                props.load(in);
            } catch (IOException e) {
                System.err.println("Could not load save file: " + e.getMessage());
            }
        }
    }

    public static void save() {
        try (FileOutputStream out = new FileOutputStream(SAVE_FILE)) {
            props.store(out, "Lost LAN Game - Save Data");
        } catch (IOException e) {
            System.err.println("Could not save to file: " + e.getMessage());
        }
    }

    public static boolean hasSeenIntro() {
        return Boolean.parseBoolean(props.getProperty("seenIntro", "false"));
    }

    public static void setSeenIntro(boolean seen) {
        props.setProperty("seenIntro", String.valueOf(seen));
        save();
    }
}
