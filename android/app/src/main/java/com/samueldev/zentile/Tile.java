package com.samueldev.zentile;

public class Tile {
    public enum Status {
        BOARD,
        COLLECTING,
        COLLECTED,
        MATCHED
    }

    private final String id;
    private final String type;
    private final float x;
    private final float y;
    private final int z;
    private Status status;

    // Animation tracking helper variables
    private float animX;
    private float animY;
    private float startAnimX;
    private float startAnimY;
    private long animStartTime;

    public Tile(String id, String type, float x, float y, int z) {
        this.id = id;
        this.type = type;
        this.x = x;
        this.y = y;
        this.z = z;
        this.status = Status.BOARD;
        this.animX = 0;
        this.animY = 0;
    }

    public String getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public int getZ() {
        return z;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    // Animation setters/getters
    public float getAnimX() {
        return animX;
    }

    public void setAnimX(float animX) {
        this.animX = animX;
    }

    public float getAnimY() {
        return animY;
    }

    public void setAnimY(float animY) {
        this.animY = animY;
    }

    public float getStartAnimX() {
        return startAnimX;
    }

    public void setStartAnimX(float startAnimX) {
        this.startAnimX = startAnimX;
    }

    public float getStartAnimY() {
        return startAnimY;
    }

    public void setStartAnimY(float startAnimY) {
        this.startAnimY = startAnimY;
    }

    public long getAnimStartTime() {
        return animStartTime;
    }

    public void setAnimStartTime(long animStartTime) {
        this.animStartTime = animStartTime;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Tile tile = (Tile) o;
        return id.equals(tile.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
