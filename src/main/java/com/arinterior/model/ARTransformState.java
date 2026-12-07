package com.arinterior.model;

/**
 * Model holding the live AR 3D transform state for an item (rotation and size/scale).
 */
public class ARTransformState {
    private String itemId;
    private double scale;
    private double rotationY;
    private double rotationX;
    private double offsetX;
    private double offsetY;

    public ARTransformState(String itemId) {
        this.itemId = itemId;
        this.scale = 1.0;
        this.rotationY = 25.0;
        this.rotationX = 18.0;
        this.offsetX = 0.0;
        this.offsetY = 0.0;
    }

    public ARTransformState(String itemId, double scale, double rotationY, double rotationX, double offsetX, double offsetY) {
        this.itemId = itemId;
        this.scale = clamp(scale, 0.35, 2.40);
        this.rotationY = normalizeAngle(rotationY);
        this.rotationX = clamp(rotationX, -35.0, 55.0);
        this.offsetX = clamp(offsetX, -0.45, 0.45);
        this.offsetY = clamp(offsetY, -0.45, 0.45);
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private static double normalizeAngle(double angle) {
        double mod = angle % 360.0;
        return mod < 0 ? mod + 360.0 : mod;
    }

    public String getItemId() {
        return itemId;
    }

    public void setItemId(String itemId) {
        this.itemId = itemId;
    }

    public double getScale() {
        return scale;
    }

    public void setScale(double scale) {
        this.scale = clamp(scale, 0.35, 2.40);
    }

    public double getRotationY() {
        return rotationY;
    }

    public void setRotationY(double rotationY) {
        this.rotationY = normalizeAngle(rotationY);
    }

    public double getRotationX() {
        return rotationX;
    }

    public void setRotationX(double rotationX) {
        this.rotationX = clamp(rotationX, -35.0, 55.0);
    }

    public double getOffsetX() {
        return offsetX;
    }

    public void setOffsetX(double offsetX) {
        this.offsetX = clamp(offsetX, -0.45, 0.45);
    }

    public double getOffsetY() {
        return offsetY;
    }

    public void setOffsetY(double offsetY) {
        this.offsetY = clamp(offsetY, -0.45, 0.45);
    }
}
