package com.samcosta.arkanoid;

public class RectCollider {
    private Transform transform;
    public int width, height;

    public RectCollider(Transform transform, int width, int height){
        this.transform = transform;
        this.width = width;
        this.height = height;
    }

    /*public Transform getTransform(){
        return transform;
    }*/

    public boolean isCollided(float x, float y){
        float posX = transform.posX;
        float posY = transform.posY;

        return x >= posX && x <= posX + width && y >= posY && y <= posY + height;
    }

    public boolean isCollided(float x, float y, int w, int h){
        float posX = transform.posX;
        float posY = transform.posY;

        return x + w >= posX && x <= posX + width && y + h >= posY && y <= posY + height;
    }
}
