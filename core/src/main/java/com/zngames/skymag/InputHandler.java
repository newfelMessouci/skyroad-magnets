package com.zngames.skymag;

import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;

/**
 * Controls the magnets.
 * <p>
 * Touch screen: a finger put down on the left half of the screen takes the left magnet, a finger
 * put down on the right half takes the right one. The magnet is active and follows the height of
 * its finger until this finger is lifted, wherever it goes and whatever the other fingers do.
 * <p>
 * Keyboard: F pulls with the left magnet, E and D move it up and down. J pulls with the right
 * magnet, I and K move it up and down.
 */
public class InputHandler implements InputProcessor {

	static final int noPointer = -1;
	/** Speed of a magnet moved with the keyboard, in world units per second. */
	static final float keyboardMagnetSpeed = 360;

	GameScreen screen;
	Vector3 touch = new Vector3();
	// The finger (touch pointer) that holds each magnet
	int leftPointer = noPointer;
	int rightPointer = noPointer;
	// The keys currently held down
	boolean leftKeyPull;
	boolean leftKeyUp;
	boolean leftKeyDown;
	boolean rightKeyPull;
	boolean rightKeyUp;
	boolean rightKeyDown;

	public InputHandler(GameScreen screen){
		this.screen = screen;
	}

	/** Moves the magnets controlled with the keyboard. */
	public void update(float delta){
		World world = screen.getWorld();
		float leftDirection = (leftKeyUp ? 1 : 0) - (leftKeyDown ? 1 : 0);
		float rightDirection = (rightKeyUp ? 1 : 0) - (rightKeyDown ? 1 : 0);
		if(leftDirection != 0){
			moveMagnet(world.getLeftMagnet(), world.getLeftMagnet().getY() + leftDirection*keyboardMagnetSpeed*delta);
		}
		if(rightDirection != 0){
			moveMagnet(world.getRightMagnet(), world.getRightMagnet().getY() + rightDirection*keyboardMagnetSpeed*delta);
		}
	}

	/**
	 * Forgets the fingers and the keys currently down: they have to be put down again to act on the
	 * magnets. Used when a new game starts, so that it starts with both magnets inactive.
	 */
	public void releaseAll(){
		leftPointer = noPointer;
		rightPointer = noPointer;
		leftKeyPull = false;
		leftKeyUp = false;
		leftKeyDown = false;
		rightKeyPull = false;
		rightKeyUp = false;
		rightKeyDown = false;
		updateMagnets();
	}

	/** A magnet is active as long as a finger holds it or its key is down. */
	private void updateMagnets(){
		World world = screen.getWorld();
		setActive(world.getLeftMagnet(), leftPointer != noPointer || leftKeyPull);
		setActive(world.getRightMagnet(), rightPointer != noPointer || rightKeyPull);
	}

	private void setActive(Magnet magnet, boolean active){
		if(active){
			magnet.activate();
		} else {
			magnet.deactivate();
		}
	}

	/** Moves a magnet to the given height, keeping it entirely on screen. */
	private void moveMagnet(Magnet magnet, float y){
		float halfHeight = magnet.getHeight()/2;
		magnet.getPosition().y = MathUtils.clamp(y, halfHeight, SkyMagGame.getHeight() - halfHeight);
	}

	private boolean setKey(int keycode, boolean down){
		switch(keycode){
			case Keys.F:
				leftKeyPull = down;
				break;
			case Keys.E:
				leftKeyUp = down;
				break;
			case Keys.D:
				leftKeyDown = down;
				break;
			case Keys.J:
				rightKeyPull = down;
				break;
			case Keys.I:
				rightKeyUp = down;
				break;
			case Keys.K:
				rightKeyDown = down;
				break;
			default:
				return false;
		}
		updateMagnets();
		return true;
	}

	@Override
	public boolean keyDown(int keycode) {
		if(screen.getWorld().isGameOver()){
			if(keycode == Keys.SPACE || keycode == Keys.ENTER){
				screen.restartIfPossible();
			}
			return true;
		}
		return setKey(keycode, true);
	}

	@Override
	public boolean keyUp(int keycode) {
		return setKey(keycode, false);
	}

	@Override
	public boolean keyTyped(char character) {
		return false;
	}

	@Override
	public boolean touchDown(int screenX, int screenY, int pointer, int button) {
		if(screen.getWorld().isGameOver()){
			screen.restartIfPossible();
			return true;
		}

		touch.set(screenX, screenY, 0);
		screen.getRenderer().getViewport().unproject(touch);
		World world = screen.getWorld();
		if(touch.x < World.getMiddleBorderXCoordinate()){
			if(leftPointer == noPointer){
				leftPointer = pointer;
				moveMagnet(world.getLeftMagnet(), touch.y);
			}
		} else {
			if(rightPointer == noPointer){
				rightPointer = pointer;
				moveMagnet(world.getRightMagnet(), touch.y);
			}
		}
		updateMagnets();
		return true;
	}

	@Override
	public boolean touchUp(int screenX, int screenY, int pointer, int button) {
		if(pointer == leftPointer){
			leftPointer = noPointer;
		} else if(pointer == rightPointer){
			rightPointer = noPointer;
		}
		updateMagnets();
		return true;
	}

	@Override
	public boolean touchCancelled(int screenX, int screenY, int pointer, int button) {
		// The system took the touch away (incoming call, system gesture...): same as lifting the finger
		return touchUp(screenX, screenY, pointer, button);
	}

	@Override
	public boolean touchDragged(int screenX, int screenY, int pointer) {
		touch.set(screenX, screenY, 0);
		screen.getRenderer().getViewport().unproject(touch);
		World world = screen.getWorld();
		if(pointer == leftPointer){
			moveMagnet(world.getLeftMagnet(), touch.y);
		} else if(pointer == rightPointer){
			moveMagnet(world.getRightMagnet(), touch.y);
		}
		return true;
	}

	@Override
	public boolean mouseMoved(int screenX, int screenY) {
		return false;
	}

	@Override
	public boolean scrolled(float amountX, float amountY) {
		return false;
	}

}
