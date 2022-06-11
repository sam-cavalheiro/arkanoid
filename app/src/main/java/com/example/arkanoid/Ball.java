package com.example.arkanoid;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Rect;

import java.util.ArrayList;
import java.util.List;

public class Ball extends GameObject {
    private static final String VFX_ANIM_NAME = "contact";

    private Game1 game1;
    private RectCollider playerColl;
    private ArrayList<GameObject> bricks;
    private SpriteAnim contactVfxAnim;

    public float speed = 500;

    private float velocityX;
    private float velocityY;
    private int vfxPosX;
    private int vfxPosY;
    private int screenXBound;
    private int screenYBound;

    public Ball(Transform transform, Bitmap bitmap, Bitmap contactVfxAnimBitmap, Game1 game1, Player player, ArrayList<GameObject> bricks){
        super(transform, bitmap);

        this.game1 = game1;
        this.bricks = bricks;

        playerColl = player.getCollider();

        contactVfxAnim = new SpriteAnim(contactVfxAnimBitmap);
        contactVfxAnim.loop = false;
        Rect contactVfxAnimRect = new Rect(0, 0,
                contactVfxAnimBitmap.getWidth(), contactVfxAnimBitmap.getHeight());
        contactVfxAnim.addAnimation(VFX_ANIM_NAME, contactVfxAnimRect,
                6, true);

        velocityX = speed;
        velocityY = -speed;

        screenXBound = GameInfo.screenWidth - getCollider().width;
        screenYBound = GameInfo.screenHeight - getCollider().height;
    }

    @Override
    public void update(float dt){
        contactVfxAnim.update();

        RectCollider _coll = getCollider();
        Transform _transform = getTransform();

        float _x = _transform.posX;
        float _y = _transform.posY;
        int _w = _coll.width;
        int _h = _coll.height;

        if (_x <= 0 || _x >= screenXBound)
            velocityX *= -1f;

        if (_y <= 0)
            velocityY *= -1f;
        else if (_y >= screenYBound){
            game1.gameOver();
            return;
        }

        if (playerColl.isCollided(_x, _y, _w, _h)){
            vfxPosX = (int)_x;
            vfxPosY = (int)_y;

            contactVfxAnim.setAnimation(VFX_ANIM_NAME);

            //velocityX *= -1f;
            velocityY = -speed;
        }
        else {
            for (int i = 0; i < bricks.size(); i++) {
                if (bricks.get(i).getCollider().isCollided(_x, _y, _w, _h)) {
                    bricks.remove(i);

                    if (bricks.size() == 0){
                        game1.gameOver();
                        return;
                    }

                    //velocityX *= -1f;
                    velocityY *= -1f;
                    break;
                }
            }
        }

        _x += velocityX * dt;
        _y += velocityY * dt;

        _transform.posX = Math.max(0, Math.min(screenXBound, _x));
        _transform.posY = Math.max(0, Math.min(screenYBound, _y));
    }

    @Override
    public void draw(Canvas canvas){
        super.draw(canvas);

        contactVfxAnim.draw(canvas, vfxPosX, vfxPosY);
    }
}
