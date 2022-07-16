package com.samcosta.arkanoid;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.view.MotionEvent;

public class GameObject {
    private Bitmap bitmap;
    private Transform transform;
    private RectCollider collider;

    public GameObject(Transform transform, Bitmap bitmap){
        this.transform = transform;
        this.bitmap = bitmap;

        collider = new RectCollider(transform, bitmap.getWidth(), bitmap.getHeight());
    }

    public void update(float dt){}

    public Transform getTransform() {
        return transform;
    }

    public RectCollider getCollider() {
        return collider;
    }

    /*public SpriteAnim getAnim(){
        return anim;
    }*/

    public void draw(Canvas canvas){
        canvas.drawBitmap(bitmap, transform.posX, transform.posY, null);
    }
}
