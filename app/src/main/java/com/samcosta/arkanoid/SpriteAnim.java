package com.samcosta.arkanoid;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Rect;

import java.util.ArrayList;
import java.util.Dictionary;
import java.util.Hashtable;
import java.util.List;

public class SpriteAnim {
    public static final String NO_ANIMATION = "no_animation";

    Bitmap bmp;
    Dictionary<String, List<Rect>> animations = new Hashtable<>();
    String currentAnimation = NO_ANIMATION;
    int current_frame = 0;
    public boolean loop;

    public SpriteAnim(Bitmap bmp){
        this.bmp = bmp;
    }


    public void addAnimation(String name, Rect rect, int n_frames, boolean divideFrameSize){
        List<Rect> _list = new ArrayList<>();
        int _frame_size = rect.right - rect.left;
        if (divideFrameSize)
            _frame_size /= n_frames;

        for (int i = 0; i < n_frames; i++){
            Rect _r = new Rect();
            _r.top = rect.top;
            _r.left = rect.left + i * _frame_size;
            _r.right = _r.left + _frame_size;
            _r.bottom = rect.bottom;

            _list.add(_r);
        }

        animations.put(name, _list);
    }

    public void setAnimation(String animation){
        if (!currentAnimation.equals(animation)) {
            currentAnimation = animation;
            current_frame = 0;
        }
    }

    public String getCurrentAnimationState(){
        return currentAnimation;
    }

    public void update(){

        if (!currentAnimation.equals(NO_ANIMATION)){

            List<Rect> _anim = animations.get(currentAnimation);

            int _animSize = _anim.size();

            if (!loop && current_frame == _animSize - 1) {
                setAnimation(NO_ANIMATION);
                return;
            }

            current_frame = (current_frame + 1) % _anim.size();
        }
    }

    public void draw(Canvas canvas, int posX, int posY){

        if (!currentAnimation.equals(NO_ANIMATION)){
            List<Rect> _anim = animations.get(currentAnimation);
            Rect _r = _anim.get(current_frame);

            Rect dest = new Rect();
            dest.left = posX;
            dest.top = posY;
            dest.right = dest.left + _r.width();
            dest.bottom = dest.top + _r.height();
            canvas.drawBitmap(bmp, _r, dest, null);
        }
    }
}