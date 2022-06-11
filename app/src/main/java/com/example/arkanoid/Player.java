package com.example.arkanoid;

import android.graphics.Bitmap;
import android.view.MotionEvent;

public class Player extends GameObject {
    public float speed = 1000;

    private float velocityX;
    private int screenXBound;
    private float halfScreenWidth;

    public Player(Transform transform, Bitmap bitmap){
        super(transform, bitmap);
        //super(transform, bitmap, new RectCollider(transform, bitmap.getWidth(), bitmap.getHeight()));

        screenXBound = GameInfo.screenWidth - bitmap.getWidth();
        halfScreenWidth = GameInfo.screenWidth / 2f;
    }

    @Override
    public void update(float dt){
        if (velocityX == 0)
            return;

        Transform _transform = getTransform();
        _transform.posX += velocityX * dt;
        _transform.posX = Math.max(0, Math.min(screenXBound, _transform.posX));
    }


    public void commandInput(MotionEvent motionEvent){
        int _state = motionEvent.getActionMasked();

        if (_state == MotionEvent.ACTION_UP) {
            velocityX = 0;
        }
        else if (_state == MotionEvent.ACTION_DOWN || _state == MotionEvent.ACTION_MOVE) {
            move(motionEvent.getX() > halfScreenWidth);
        }
    }

    private void move(boolean rightDirection){
        if (rightDirection){
            velocityX = speed;
        }
        else{
            velocityX = -speed;
        }
    }
}