package com.zngames.skymag;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Array.ArrayIterator;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

public class WorldRenderer {

	// Height of the top of the texts displayed during the game, and position of the coin counter
	static final float hudY = SkyMagGame.getHeight() - 10;
	static final float coinCounterX = World.getRightBorderXCoordinate() + 60;

	World world;
	OrthographicCamera cam;
	Viewport viewport;
	ShapeRenderer sRenderer;
	SpriteBatch batch;
	BitmapFont font;

	public WorldRenderer(World world){
		this.world = world;

		// The viewport scales the virtual world to the screen, keeping its aspect ratio
		// (black bars are added when the screen has a different one).
		cam = new OrthographicCamera();
		viewport = new FitViewport(SkyMagGame.getWidth(), SkyMagGame.getHeight(), cam);
		viewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);

		sRenderer = new ShapeRenderer();
		batch = new SpriteBatch();
		// libGDX's built-in font, enlarged as needed: enough for now, to be replaced by the game's own font
		font = new BitmapFont();
		font.getRegion().getTexture().setFilter(TextureFilter.Linear, TextureFilter.Linear);
		font.setUseIntegerPositions(false);
	}

	/** Makes the renderer draw another world: the one of a new game. */
	public void setWorld(World world){
		this.world = world;
	}

	public void resize(int width, int height){
		viewport.update(width, height, true);
	}

	/**
	 * @param bestDistance the best distance ever reached, in meters
	 * @param newBest whether the game that just ended beat the best distance
	 */
	public void render(int bestDistance, boolean newBest){
		Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        viewport.apply();
        sRenderer.setProjectionMatrix(cam.combined);
        sRenderer.begin(ShapeType.Filled);
        sRenderer.setColor(new Color(1, 0.54f, 0, 1));
        sRenderer.rect(SkyMagGame.getWidth()*0.25f, 0, SkyMagGame.getWidth()*0.5f, SkyMagGame.getHeight());
        sRenderer.setColor(Color.BLACK);
        ArrayIterator<Hole> iterCircles = new ArrayIterator<Hole>(world.getHoles());
        while(iterCircles.hasNext()){
        	Hole circle = iterCircles.next();
        	sRenderer.circle(circle.x, circle.y, circle.radius);
        }
        sRenderer.setColor(Color.YELLOW);
        ArrayIterator<Coin> iterCoins = new ArrayIterator<Coin>(world.getCoins());
        while(iterCoins.hasNext()){
        	Coin coin = iterCoins.next();
        	sRenderer.circle(coin.getX(), coin.getY(), coin.getWidth()/2);
        }
        sRenderer.setColor(Color.GRAY);
        ArrayIterator<Key> iterKeys = new ArrayIterator<Key>(world.getKeys());
        while(iterKeys.hasNext()){
        	Key key = iterKeys.next();
        	sRenderer.circle(key.getX(), key.getY(), key.getWidth()/2);
        }
        //sRenderer.circle(SkyMagGame.getWidth()/4, SkyMagGame.getHeight()/4, 10);
        //System.out.println(SkyMagGame.getWidth());
        //System.out.println(SkyMagGame.getHeight());
        //sRenderer.circle(SkyMagGame.getWidth() / 2, SkyMagGame.getHeight()/5, 20);
        // The ship turns red and shrinks when it falls
        if(world.getState() != World.State.PLAYING || world.getShip().isFalling(world)){
        	sRenderer.setColor(Color.RED);
        } else {
        	sRenderer.setColor(Color.WHITE);
        }
        sRenderer.circle(world.getShip().getX(), world.getShip().getY(), world.getShip().getScale()*world.getShip().getWidth()/2);
        sRenderer.setColor(Color.RED);
        sRenderer.rect(world.getLeftMagnet().getX() - world.getLeftMagnet().getWidth() / 2, world.getLeftMagnet().getY() - world.getLeftMagnet().getHeight() / 2, world.getLeftMagnet().getWidth(), world.getLeftMagnet().getHeight());
        sRenderer.setColor(Color.GREEN);
        sRenderer.rect(world.getRightMagnet().getX() - world.getRightMagnet().getWidth() / 2, world.getRightMagnet().getY() - world.getRightMagnet().getHeight() / 2, world.getRightMagnet().getWidth(), world.getRightMagnet().getHeight());
        ArrayIterator<Enemy> iterEnemy = new ArrayIterator<Enemy>(world.getEnemies());
        while(iterEnemy.hasNext()){
        	Enemy enemy = iterEnemy.next();
        	if(enemy instanceof FreezerEnemy){
        		sRenderer.setColor(Color.CYAN);
        		/*
        		float[] vertices = {(float) (world.getLeftBorderXCoordinate() - enemy.getWidth() + Math.cos(5.0*Math.PI/6)), (float) (enemy.getY() + Math.sin(5.0*Math.PI/6)),
        							(float) (world.getLeftBorderXCoordinate() - enemy.getWidth() + Math.cos(7.0*Math.PI/6)), (float) (enemy.getY() + Math.sin(7.0*Math.PI/6)),
        							world.getLeftBorderXCoordinate() - enemy.getWidth() +  1, enemy.getY()};
        		sRenderer.polygon(vertices);
        		*/
        		sRenderer.triangle((float) (World.getLeftBorderXCoordinate() - enemy.getWidth() + enemy.getWidth()*Math.cos(5.0*Math.PI/6)), (float) (enemy.getY() + enemy.getWidth()*Math.sin(5.0*Math.PI/6)),
        						   (float) (World.getLeftBorderXCoordinate() - enemy.getWidth() + enemy.getWidth()*Math.cos(7.0*Math.PI/6)), (float) (enemy.getY() + enemy.getWidth()*Math.sin(7.0*Math.PI/6)),
        						    World.getLeftBorderXCoordinate(), enemy.getY());
        		sRenderer.triangle((float) (World.getRightBorderXCoordinate() + enemy.getWidth() + enemy.getWidth()*Math.cos(Math.PI/6)), (float) (enemy.getY() + enemy.getWidth()*Math.sin(Math.PI/6)),
						   			(float) (World.getRightBorderXCoordinate() + enemy.getWidth() + enemy.getWidth()*Math.cos(-1.0*Math.PI/6)), (float) (enemy.getY() + enemy.getWidth()*Math.sin(-1.0*Math.PI/6)),
						   			World.getRightBorderXCoordinate(), enemy.getY());
        		if(((FreezerEnemy) enemy).isFiring()){
        			sRenderer.rect(World.getLeftBorderXCoordinate(), enemy.getY() - enemy.getWidth()/2, World.getFieldWidth(), enemy.getHeight());
        		}
        	}else if(enemy instanceof ZigzagEnemy){
        		sRenderer.setColor(Color.MAGENTA);
        		sRenderer.circle(enemy.getX(), enemy.getY(), enemy.getWidth()/2);
        	}
        }
        if(world.getState() != World.State.GAME_OVER){
        	// The coin of the counter, in the top right corner
        	sRenderer.setColor(Color.YELLOW);
        	sRenderer.circle(coinCounterX, hudY - 8, 7);
        }
        sRenderer.end();

        sRenderer.begin(ShapeType.Line);
        // A line links each magnet that pulls to the ship
        if(world.getState() == World.State.PLAYING){
	        if(world.getLeftMagnet().isActive()){
	        	sRenderer.setColor(Color.RED);
	        	sRenderer.line(world.getLeftMagnet().getPosition(), world.getShip().getPosition());
	        }
	        if(world.getRightMagnet().isActive()){
	        	sRenderer.setColor(Color.GREEN);
	        	sRenderer.line(world.getRightMagnet().getPosition(), world.getShip().getPosition());
	        }
        }
        sRenderer.setColor(Color.WHITE);
    	iterCircles = new ArrayIterator<Hole>(world.getHoles());
        while(iterCircles.hasNext()){
        	Hole circle = iterCircles.next();
        	if(circle.isBridged()){
        		sRenderer.polygon(circle.bridge.getTransformedVertices());
        	}
        }

        /*sRenderer.setColor(Color.WHITE);
        sRenderer.line((float) SkyMagGame.getWidth()*0.25f, 0f, (float) SkyMagGame.getWidth()*0.25f, (float) SkyMagGame.getHeight());
        sRenderer.line((float) SkyMagGame.getWidth()*0.75f, 0f, (float) SkyMagGame.getWidth()*0.75f, (float) SkyMagGame.getHeight());
        //sRenderer.circle(world.testCircle.x, world.testCircle.y, world.testCircle.radius);
        ArrayIterator<Hole> iter = new ArrayIterator<Hole>(world.holes);
        while(iter.hasNext()){
        	Hole circle = iter.next();
        	sRenderer.circle(circle.x, circle.y, circle.radius);
        }*/
        sRenderer.end();

        if(world.getState() == World.State.GAME_OVER){
        	renderGameOver(bestDistance, newBest);
        } else {
        	renderHud(bestDistance);
        }
	}

	/** Displays the distance, the coins and the best distance during the game. */
	private void renderHud(int bestDistance){
		batch.setProjectionMatrix(cam.combined);
		batch.begin();
		// The distance, at the top of the road
		drawText(world.getDistanceInMeters() + " m", 2f, 0, hudY, SkyMagGame.getWidth(), Align.center);
		// The coins, on the right of the road
		drawText(String.valueOf(world.getShip().getCoinCounter()), 1.5f, coinCounterX + 14, hudY, 0, Align.left);
		// The best distance, on the left of the road
		if(bestDistance > 0){
			drawText("BEST " + bestDistance + " m", 1.2f, 0, hudY, World.getLeftBorderXCoordinate(), Align.center);
		}
		batch.end();
	}

	/** Darkens the screen and displays the result of the game. */
	private void renderGameOver(int bestDistance, boolean newBest){
		float width = SkyMagGame.getWidth();
		float height = SkyMagGame.getHeight();

		Gdx.gl.glEnable(GL20.GL_BLEND);
		Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
		sRenderer.begin(ShapeType.Filled);
		sRenderer.setColor(0, 0, 0, 0.6f);
		sRenderer.rect(0, 0, width, height);
		sRenderer.end();
		Gdx.gl.glDisable(GL20.GL_BLEND);

		batch.setProjectionMatrix(cam.combined);
		batch.begin();
		drawText("GAME OVER", 4f, 0, height*0.80f, width, Align.center);
		drawText(world.getDistanceInMeters() + " m", 3f, 0, height*0.58f, width, Align.center);
		drawText(newBest ? "NEW BEST!" : "BEST " + bestDistance + " m", 1.5f, 0, height*0.42f, width, Align.center);
		// Only displayed once a touch really starts a new game
		if(world.canRestart()){
			drawText("TOUCH TO PLAY AGAIN", 1.5f, 0, height*0.22f, width, Align.center);
		}
		batch.end();
	}

	/**
	 * Draws a white text with a black shadow, so that it can be read on the road as well as on the holes.
	 * @param scale size of the text, compared with the size of the font
	 * @param y the top of the text
	 * @param targetWidth width of the area the text is aligned in, starting at x
	 */
	private void drawText(String text, float scale, float x, float y, float targetWidth, int align){
		font.getData().setScale(scale);
		font.setColor(Color.BLACK);
		font.draw(batch, text, x + scale, y - scale, targetWidth, align, false);
		font.setColor(Color.WHITE);
		font.draw(batch, text, x, y, targetWidth, align, false);
	}

	public void dispose() {
        sRenderer.dispose();
        batch.dispose();
        font.dispose();
	}

	public OrthographicCamera getCamera(){
		return cam;
	}

	public Viewport getViewport(){
		return viewport;
	}

}
