package com.zngames.skymag;

import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public abstract class Ship extends Entity {

	// The feel of the magnets is set by these three values (distances in world units, times in seconds)
	/** Pull of an active magnet, which acts like a spring: acceleration of the ship per unit of distance to the magnet. */
	static final float magnetStiffness = 3f;
	/** Braking while at least one magnet pulls. Higher: the ship wobbles less around the point it is pulled to, but moves slower. */
	static final float pulledFriction = 3.5f;
	/** Braking when no magnet is active. Higher: the ship stops sooner once the magnets are released. */
	static final float freeFriction = 5f;

	static final float freezingTime = 2;
	/** Time taken by the ship to disappear once it falls. */
	static final float fallDuration = 0.6f;

	Magnet leftMagnet;
	Magnet rightMagnet;
	/** In world units per second. */
	Vector2 velocity;
	Vector2 acceleration = new Vector2();
	float coinCounter = 0;
	float keyCounter = 0;
	float timeUntilUnfreezing = 0;
	float fallTime = 0;

	public Ship(float width, float height, Magnet leftMagnet, Magnet rightMagnet){
		super(new Vector2(SkyMagGame.getWidth() / 2, SkyMagGame.getHeight() / 5 ), width, height);
		this.leftMagnet = leftMagnet;
		this.rightMagnet = rightMagnet;
		velocity = new Vector2(0,0);
	}

	public void advance(float delta){
		if(timeUntilUnfreezing > 0){
			timeUntilUnfreezing -= delta;
			return;
		}

		// Each active magnet pulls the ship towards itself, the stronger the farther it is.
		// (An inactive magnet returns the position of the ship: it does not pull.)
		acceleration.set(leftMagnet.getAttraction(this)).sub(position);
		acceleration.add(rightMagnet.getAttraction(this)).sub(position);
		acceleration.scl(magnetStiffness);

		boolean pulled = leftMagnet.isActive() || rightMagnet.isActive();
		float friction = pulled ? pulledFriction : freeFriction;

		velocity.mulAdd(acceleration, delta);
		velocity.scl(1 / (1 + friction*delta));
		position.mulAdd(velocity, delta);

		// The ship cannot leave the screen from the top or the bottom
		float radius = getHeight()/2;
		if(position.y < radius){
			position.y = radius;
			velocity.y = Math.max(velocity.y, 0);
		} else if(position.y > SkyMagGame.getHeight() - radius){
			position.y = SkyMagGame.getHeight() - radius;
			velocity.y = Math.min(velocity.y, 0);
		}
	}

	/** Makes the falling ship drift and go down with the road, at the given speed, while it disappears. */
	public void fall(float delta, float roadSpeed){
		fallTime += delta;
		velocity.scl(1 / (1 + freeFriction*delta));
		position.mulAdd(velocity, delta);
		position.y -= roadSpeed*delta;
	}

	public boolean hasFallen(){
		return fallTime >= fallDuration;
	}

	/** Size of the ship compared with its normal size: 1 on the road, down to 0 at the end of a fall. */
	public float getScale(){
		return Math.max(0, 1 - fallTime/fallDuration);
	}

	public void increaseCoinCounter(int value){
		coinCounter += value;
	}

	public int getCoinCounter(){
		return (int) coinCounter;
	}

	public void increaseKeyCounter(){
		keyCounter++;
	}

	/** Sets the velocity of the ship, in world units per second. */
	public void changeVelocity(float x, float y){
		velocity = new Vector2(x, y);
	}

	public void freeze(){
		timeUntilUnfreezing = freezingTime;
	}

	public abstract boolean isFalling(World world);

	public abstract boolean overlapsRectangle(Rectangle rectangle);

	public abstract boolean overlapsCircle(Circle circle);
}
