package com.zngames.skymag;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.Screen;

public class GameScreen implements Screen {

	/** The world always advances by steps of this duration, whatever the refresh rate of the screen. */
	static final float TIME_STEP = 1/60f;
	/** Longest frame taken into account, so that a long freeze is not followed by a burst of updates. */
	static final float MAX_FRAME_TIME = 0.25f;
	/** Where the best distance is saved on the device. */
	static final String PREFERENCES_NAME = "skyroad-magnets";
	static final String BEST_DISTANCE_KEY = "bestDistance";

	SkyMagGame game;
	World world;
	WorldRenderer renderer;
	InputHandler inputHandler;
	Preferences preferences;
	/** Best distance ever reached, in meters. */
	int bestDistance;
	/** Whether the game that just ended beat the best distance. */
	boolean newBest;
	boolean gameOverHandled;
	float accumulator = 0;

	public GameScreen(SkyMagGame game){
		this.game = game;
		world = new World(game);
		renderer = new WorldRenderer(world);
		inputHandler = new InputHandler(this);
		Gdx.input.setInputProcessor(inputHandler);
		preferences = Gdx.app.getPreferences(PREFERENCES_NAME);
		bestDistance = preferences.getInteger(BEST_DISTANCE_KEY, 0);
	}

	/** Starts a new game, if the current one is over and its result has been shown long enough. */
	public void restartIfPossible(){
		if(!world.canRestart()){
			return;
		}
		world = new World(game);
		renderer.setWorld(world);
		inputHandler.releaseAll();
		newBest = false;
		gameOverHandled = false;
	}

	private void handleGameOver(){
		gameOverHandled = true;
		int distance = world.getDistanceInMeters();
		if(distance > bestDistance){
			bestDistance = distance;
			newBest = true;
			preferences.putInteger(BEST_DISTANCE_KEY, bestDistance);
			preferences.flush();
		}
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
			inputHandler.update(TIME_STEP);
			world.update(TIME_STEP);
			if(world.isGameOver() && !gameOverHandled){
				handleGameOver();
			}
			accumulator -= TIME_STEP;
		}
		renderer.render(bestDistance, newBest);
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
		// The fingers may be lifted while the application is in the background, without the game being told
		inputHandler.releaseAll();
	}

	@Override
	public void resume() {

	}

	@Override
	public void dispose() {
		//world.dispose();
		renderer.dispose();
	}

	public World getWorld(){
		return world;
	}

	public WorldRenderer getRenderer(){
		return renderer;
	}

}
