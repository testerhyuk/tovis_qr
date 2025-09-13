package com.tovisqr;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class LoggerUtil {
    private static final String LOG_FILE = System.getProperty("user.home") + "\\Documents\\TovisQR\\logs.txt";

    public static void log(String message) {
        try (FileWriter fw = new FileWriter(LOG_FILE, true);
             PrintWriter pw = new PrintWriter(fw)) {
            pw.println(System.currentTimeMillis() + " - " + message);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
