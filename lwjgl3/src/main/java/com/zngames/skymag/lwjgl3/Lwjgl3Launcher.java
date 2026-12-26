package com.zngames.skymag.lwjgl3;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.zngames.skymag.SkyMagGame;

/** Launches the desktop (LWJGL3) application. */
public class Lwjgl3Launcher {
	public static void main(String[] args) {
		Lwjgl3ApplicationConfiguration cfg = new Lwjgl3ApplicationConfiguration();
		cfg.setTitle("skyroad-magnets");
		cfg.setWindowedMode(720, 480); // same size as the game's virtual world
		cfg.useVsync(true);
		// Limits the frame rate when vsync is unavailable (e.g. forced off by the driver).
		cfg.setForegroundFPS(Lwjgl3ApplicationConfiguration.getDisplayMode().refreshRate + 1);

		new Lwjgl3Application(new SkyMagGame(), cfg);
	}
}
