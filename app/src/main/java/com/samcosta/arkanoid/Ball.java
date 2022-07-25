package com.samcosta.arkanoid;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Rect;

import java.util.ArrayList;

public class Ball extends GameObject {
    private static final String VFX_ANIM_NAME = "contact";

    private SpriteAnim contactVfxAnim;

    public float speed = 500;

    private float moveX;
    private float moveY;
    private int vfxPosX;
    private int vfxPosY;

    public Ball(Transform transform, Bitmap bitmap, Bitmap contactVfxAnimBitmap){
        super(transform, bitmap);

        contactVfxAnim = new SpriteAnim(contactVfxAnimBitmap);
        contactVfxAnim.loop = false;
        Rect contactVfxAnimRect = new Rect(0, 0,
                contactVfxAnimBitmap.getWidth(), contactVfxAnimBitmap.getHeight());
        contactVfxAnim.addAnimation(VFX_ANIM_NAME, contactVfxAnimRect,
                6, true);

        moveX = speed;
        moveY = -speed;
    }

    @Override
    public void update(float dt){
        contactVfxAnim.update();

        Transform _transform = getTransform();
        float _x = _transform.posX;
        float _y = _transform.posY;

        _x += moveX * dt;
        _y += moveY * dt;

        _transform.posX = Math.max(0, Math.min(GameInfo.screenWidth - getCollider().width, _x));
        _transform.posY = Math.max(0, Math.min(GameInfo.screenHeight - getCollider().height, _y));
    }

    public void invertXMove(){
        moveX *= -1f;
    }

    public void invertYMove(){
        moveY *= -1f;
    }

    public void moveUp(){
        moveY = -speed;
    }

    public void moveDown(){
        moveY = speed;
    }

    public void playContactVfx(int vfxPosX, int vfxPosY){
        this.vfxPosX = vfxPosX;
        this.vfxPosY = vfxPosY;
        contactVfxAnim.setAnimation(VFX_ANIM_NAME);
    }

    @Override
    public void draw(Canvas canvas){
        super.draw(canvas);

        contactVfxAnim.draw(canvas, vfxPosX, vfxPosY);
    }
}
