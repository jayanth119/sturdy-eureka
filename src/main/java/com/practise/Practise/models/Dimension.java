package com.practise.Practise.models;


import jakarta.persistence.Embeddable;

@Embeddable
public class Dimension {
    private double width;
    private double height;
    private double depth;

    public double getWidth() { return width; }
    public void setWidth(double width) { this.width = width; }

    public double getHeight() { return height; }
    public void setHeight(double height) { this.height = height; }

    public double getDepth() { return depth; }
    public void setDepth(double depth) { this.depth = depth; }
}
