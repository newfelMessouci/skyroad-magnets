package com.zngames.skymag;

import com.badlogic.gdx.Screen;

public class GameScreen implements Screen {

	/** The world always advances by steps of this duration, whatever the refresh rate of the screen. */
	static final float TIME_STEP = 1/60f;
	/** Longest frame taken into account, so that a long freeze is not followed by a burst of updates. */
	static final float MAX_FRAME_TIME = 0.25f;

	SkyMagGame game;
	World world;
	WorldRenderer renderer;
	float accumulator = 0;

	public GameScreen(SkyMagGame game){
		this.game = game;
		world = new World(game);
		renderer = new WorldRenderer(world);
	}

	@Override
	public void render(float delta) {
		// On a 60 Hz screen, a frame lasts one step, give or take the timer's jitter: treating it
		// as exactly one step avoids frames with zero or two updates, which make the scrolling stutter.
		if(Math.abs(delta - TIME_STEP) < 0.002f){
			delta = TIME_STEP;
		}
		accumulator += Math.min(delta, MAX_FRAME_TIME);
		// The small tolerance makes up for the rounding errors of the float subtractions
		while(accumulator >= TIME_STEP - 0.0001f){
			world.update(TIME_STEP);
			accumulator -= TIME_STEP;
		}
		renderer.render();
	}

	@Override
	public void resize(int width, int height) {
		renderer.resize(width, height);
	}

	@Override
	public void show() {
		
	}

	@Override
	public void hide() {
		dispose();
		
	}

	@Override
	public void pause() {
		
	}

	@Override
	public void resume() {
		
	}

	@Override
	public void dispose() {
		//world.dispose();
		renderer.dispose();
	}

}
