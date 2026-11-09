package team.creative.cmdcam;

import java.io.File;

import net.minecraftforge.common.config.Configuration;
import team.creative.cmdcam.common.scene.CamScene;
import team.creative.cmdcam.common.util.DurationParser;

public class CMDCamConfig {

    public static final String CATEGORY = "defaults";

    public static Configuration config;

    public static String defaultDuration = "10s";
    public static String defaultMode = "default";
    public static String defaultInterpolation = "hermite";
    public static boolean defaultSmoothStart = true;
    public static String defaultSmoothStartDuration = "auto";
    public static boolean defaultHideGui = true;
    public static boolean defaultReturnToStart = false;

    public static final String SERVER_WARNING = "WARNING for servers: without smooth start the camera jumps straight to the first point. In default mode that moves your player, "
        + "which anti-cheat plugins can see as teleporting, flying or moving too fast and may kick or ban you for. Ask the server staff first, or use outside mode.";

    /** @return the default duration of the smooth start in milliseconds, {@link CamScene#SMOOTH_START_AUTO} if it is auto or cannot be read */
    public static long defaultSmoothStartDurationMillis() {
        String value = defaultSmoothStartDuration.trim();
        if (value.isEmpty() || value.equalsIgnoreCase("auto"))
            return CamScene.SMOOTH_START_AUTO;
        long duration = DurationParser.parse(value, CamScene.SMOOTH_START_AUTO);
        return Math.max(CamScene.SMOOTH_START_AUTO, Math.min(CamScene.SMOOTH_START_MAX, duration));
    }

    public static void load(File file) {
        config = new Configuration(file);
        config.load();
        sync();
    }

    public static void sync() {
        defaultDuration = config.getString("defaultDuration", CATEGORY, defaultDuration, "Duration of a new scene, for example 10s, 500ms or 1m30s");
        defaultMode = config.getString("defaultMode", CATEGORY, defaultMode, "Mode of a new scene", new String[] { "default", "outside" });
        defaultInterpolation = config.getString("defaultInterpolation", CATEGORY, defaultInterpolation, "Interpolation of a new scene", new String[] { "linear", "cubic", "hermite",
                "cosine", "circular", "invcircular" });
        defaultSmoothStart = config.getBoolean("defaultSmoothStart", CATEGORY, defaultSmoothStart, "Move smoothly from the current view to the first point. " + SERVER_WARNING);
        defaultSmoothStartDuration = config.getString("defaultSmoothStartDuration", CATEGORY, defaultSmoothStartDuration,
            "How long the smooth start takes, for example 3s or 1500ms. auto takes as long as the distance needs, 10 blocks per second, from 1 to 20 seconds. "
                + "Less than 1s has the same risk on servers as turning it off.");
        defaultHideGui = config.getBoolean("defaultHideGui", CATEGORY, defaultHideGui, "Hide the HUD while a scene is playing");
        defaultReturnToStart = config.getBoolean("defaultReturnToStart", CATEGORY, defaultReturnToStart, "Put the player back to where they were when a default mode scene ends");
        if (config.hasChanged())
            config.save();
    }

}
