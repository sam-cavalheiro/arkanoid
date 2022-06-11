package com.example.arkanoid;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.MotionEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.LinkedBlockingQueue;

public class Game1 extends GameLoop {
    private static final int[] BRICK_AMOUNT = {
      1, 2, 3, 4, 5, 5
    };

    private Player player;
    private Ball ball;
    private ArrayList<GameObject> bricks = new ArrayList<>();

    private Activity activity;

    public Game1(Activity activity) {
        super(activity);

        this.activity = activity;

        DisplayMetrics displayMetrics = new DisplayMetrics();
        activity.getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);

        int _screenWidth = displayMetrics.widthPixels;
        int _screenHeight = displayMetrics.heightPixels;
        GameInfo.screenWidth = _screenWidth;
        GameInfo.screenHeight = _screenHeight;

        float halfScreenX = _screenWidth / 2f;

        Bitmap playerBitmap = BitmapFactory.decodeResource(getResources(), R.drawable.player);
        Transform playerTransform = new Transform(halfScreenX - (playerBitmap.getWidth() / 2f), _screenHeight - playerBitmap.getHeight());
        player = new Player(playerTransform, playerBitmap);

        Bitmap purpleBrickBitmap = BitmapFactory.decodeResource(getResources(), R.drawable.purple);
        Bitmap greenBrickBitmap = BitmapFactory.decodeResource(getResources(), R.drawable.green);

        int brickWidth = purpleBrickBitmap.getWidth();
        int brickHeight = purpleBrickBitmap.getHeight();
        boolean brickGreenFlag = false;

        for (int i = 0; i < BRICK_AMOUNT.length; i++){
            int _brickAmount = BRICK_AMOUNT[i];

            float _x = halfScreenX - ((brickWidth * _brickAmount) / 2f);
            float _y = brickHeight * i;

            for (int j = 0; j < _brickAmount; j++){
                Bitmap bitmap;
                if (brickGreenFlag)
                    bitmap = greenBrickBitmap;
                else
                    bitmap = purpleBrickBitmap;

                brickGreenFlag = !brickGreenFlag;

                Transform brickTransform = new Transform(_x + (brickWidth * j), _y);
                GameObject go = new GameObject(brickTransform, bitmap);

                bricks.add(go);
            }
        }

        Bitmap ballBitmap = BitmapFactory.decodeResource(getResources(), R.drawable.ball);
        Bitmap ballVfxBitmap = BitmapFactory.decodeResource(getResources(), R.drawable.faiscas);
        ball = new Ball(new Transform(halfScreenX - (ballBitmap.getWidth() / 2f),
                playerTransform.posY - ballBitmap.getHeight()),
                ballBitmap, ballVfxBitmap, this, player, bricks);

        /*for (GameObject brick : bricks){
            for (GameObject other : bricks){
                if (brick != other && brick.getTransform().posX == other.getTransform().posX &&  brick.getTransform().posY == other.getTransform().posY)
                    Log.d("Teste", "MESMA POSIÇÃO DETECTADA");
            }
        }*/
        //tileSizeWidth = _screenWidth / GAME_TILED_WIDTH;
        //tileSizeHeight = screenHeight / GAME_TILED_HEIGHT;
    }

    @Override
    public void processInput(LinkedBlockingQueue<MotionEvent> eventQueue) {
        MotionEvent motionEvent = eventQueue.poll();
        if (motionEvent != null)
            player.commandInput(motionEvent);
    }

    @Override
    public void onUpdate(float dt) {
        player.update(dt);
        ball.update(dt);

        /*for (GameObject brick : bricks)
            brick.getTransform().posX += 50f * dt;*/
    }

    @Override
    public void onRender(Canvas canvas) {
        player.draw(canvas);

        for (GameObject brick : bricks)
            brick.draw(canvas);

        ball.draw(canvas);

        //brickDrawIndex = (brickDrawIndex + 1) % (bricks.size() - 1);
        //bricks.get(brickDrawIndex).draw(canvas);
    }

    public void gameOver(){
        quit();

        int maxScore = 0;

        for (int _brickAmount : BRICK_AMOUNT)
            maxScore += _brickAmount;

        GameInfo.playerScore.score = maxScore - bricks.size();

        Intent intent = new Intent(activity, GameOverActivity.class);
        activity.startActivity(intent);
        activity.finish();
    }
}
