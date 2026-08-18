package com.circostudio.pacman.lwjgl3;

import java.lang.management.ManagementFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Restarts the JVM on macOS with -XstartOnFirstThread when needed.
 * On Windows this is a no-op.
 */
public final class StartupHelper {
    private static final String JVM_RESTARTED_ARG = "jvmIsRestarted";

    private StartupHelper() {
    }

    public static boolean startNewJvmIfRequired() {
        String osName = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        if (!osName.contains("mac")) {
            return false;
        }
        if (!System.getProperty("org.graalvm.nativeimage.imagecode", "").isEmpty()) {
            return false;
        }
        String pid = ManagementFactory.getRuntimeMXBean().getName().split("@")[0];
        if ("1".equals(System.getenv("JAVA_STARTED_ON_FIRST_THREAD_" + pid))) {
            return false;
        }
        if ("true".equals(System.getProperty(JVM_RESTARTED_ARG))) {
            System.err.println("A macOS JVM restart was required but did not apply -XstartOnFirstThread.");
            return false;
        }

        List<String> command = new ArrayList<>();
        command.add(System.getProperty("java.home") + "/bin/java");
        command.add("-XstartOnFirstThread");
        command.add("-D" + JVM_RESTARTED_ARG + "=true");
        command.add("-cp");
        command.add(System.getProperty("java.class.path"));
        command.add(Lwjgl3Launcher.class.getName());
        try {
            Process process = new ProcessBuilder(command).inheritIO().start();
            process.waitFor();
        } catch (Exception exception) {
            System.err.println("Could not restart JVM for macOS: " + exception);
        }
        return true;
    }
}
