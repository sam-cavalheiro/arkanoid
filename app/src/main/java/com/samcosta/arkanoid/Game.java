package com.samcosta.arkanoid;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.MotionEvent;

import java.util.ArrayList;
import java.util.concurrent.LinkedBlockingQueue;

public class Game extends GameLoop {
    private static final int[] BRICK_AMOUNTS = {
      1, 2, 3, 4, 5, 5
    };
    private static final float DESTROY_BRICK_SCORE = 1f;

    private Player player;
    private Ball ball;
    private ArrayList<GameObject> bricks = new ArrayList<>();

    private float score;
    private long brickDestroyedStartMillis;

    private Activity activity;

    public Game(Activity activity) {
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
        Transform playerTransform = new Transform(halfScreenX - (playerBitmap.getWidth() / 2f),
                _screenHeight - playerBitmap.getHeight());
        player = new Player(playerTransform, playerBitmap);

        Bitmap purpleBrickBitmap = BitmapFactory.decodeResource(getResources(), R.drawable.purple);
        Bitmap greenBrickBitmap = BitmapFactory.decodeResource(getResources(), R.drawable.green);

        int brickWidth = purpleBrickBitmap.getWidth();
        int brickHeight = purpleBrickBitmap.getHeight();
        boolean brickGreenFlag = false;

        for (int i = 0; i < BRICK_AMOUNTS.length; i++){
            int _brickAmount = BRICK_AMOUNTS[i];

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
                ballBitmap, ballVfxBitmap);

        brickDestroyedStartMillis = SystemClock.elapsedRealtime();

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
            player.command_Input(motionEvent);
    }

    @Override
    public void onUpdate(float dt) {
        player.update(dt);
        ball.update(dt);
        ballCollisionUpdate();
    }

    @Override
    public void onRender(Canvas canvas) {
        player.draw(canvas);

        for (GameObject brick : bricks)
            brick.draw(canvas);

        ball.draw(canvas);
    }

    private void ballCollisionUpdate(){
        RectCollider ballColl = ball.getCollider();
        Transform ballTransform = ball.getTransform();

        float ballX = ballTransform.posX;
        float ballY = ballTransform.posY;
        int ballW = ballColl.width;
        int ballH = ballColl.height;

        // Bola colidiu nas bordas da tela (X)
        if (ballX <= 0 || ballX >= GameInfo.screenWidth - ballW)
            ball.invertXMove();

        if (ballY <= 0) // Bola colidiu na borda de cima
            ball.moveDown();
        else if (ballY >= GameInfo.screenHeight - ballH){ // Colidiu na borda de baixo
            gameOver();
            return;
        }

        // Bola colidiu com jogador
        if (player.getCollider().isCollided(ballX, ballY, ballW, ballH)){
            ball.playContactVfx((int)ballX, (int)ballY);
            ball.moveUp();
        }
        else {
            for (int i = 0; i < bricks.size(); i++) {
                // Bola colidiu com tijolo
                if (bricks.get(i).getCollider().isCollided(ballX, ballY, ballW, ballH)) {
                    destroyBrick(i);
                    ball.invertYMove();
                    break;
                }
            }
        }
    }

    private void destroyBrick(int brickIndex){
        bricks.remove(brickIndex);

        long _timeMillis = SystemClock.elapsedRealtime();
        float deltaT = (_timeMillis - brickDestroyedStartMillis) / 1000f;

        score += Math.max(0.1f, (5f - deltaT) / 5f) * DESTROY_BRICK_SCORE;

        Log.d("Teste", String.valueOf(deltaT));

        brickDestroyedStartMillis = _timeMillis;

        if (bricks.size() == 0)
            gameOver();
    }

    private void gameOver(){
        quit();

        int maxScore = 0;

        for (int _brickAmount : BRICK_AMOUNTS)
            maxScore += _brickAmount;

        //GameInfo.playerScore.score = maxScore - bricks.size();
        int _score = maxScore - bricks.size();

        Intent intent = new Intent(activity, AuthActivity.class);
        intent.putExtra("score", _score);
        activity.startActivity(intent);
        activity.finish();
    }
}
