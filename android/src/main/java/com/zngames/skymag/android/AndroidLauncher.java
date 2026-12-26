package com.zngames.skymag.android;

import android.os.Bundle;

import com.badlogic.gdx.backends.android.AndroidApplication;
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration;
import com.zngames.skymag.SkyMagGame;

/** Launches the Android application. */
public class AndroidLauncher extends AndroidApplication {
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);

		AndroidApplicationConfiguration cfg = new AndroidApplicationConfiguration();
		cfg.useImmersiveMode = true; // hides the system bars
		// The game does not use the sensors: no need to keep them powered
		cfg.useAccelerometer = false;
		cfg.useCompass = false;

		initialize(new SkyMagGame(), cfg);
	}
}
