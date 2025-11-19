package com.solarsystem;

import org.joml.Vector3f;
import java.awt.Color;

public class CelestialBody {
    private String name;
    private float radius;
    private float distanceFromSun;
    private float orbitalPeriod; // в земных днях
    private float rotationPeriod; // в земных днях
    private float axialTilt; // в градусах
    private Color color;
    private float currentOrbitAngle;
    private float currentRotationAngle;

    public CelestialBody(String name, float radius, float distanceFromSun,
                         float orbitalPeriod, float rotationPeriod,
                         float axialTilt, Color color) {
        this.name = name;
        this.radius = radius;
        this.distanceFromSun = distanceFromSun;
        this.orbitalPeriod = orbitalPeriod;
        this.rotationPeriod = rotationPeriod;
        this.axialTilt = axialTilt;
        this.color = color;
        this.currentOrbitAngle = 0;
        this.currentRotationAngle = 0;
    }

    public void update(float deltaTime, float timeScale) {
        // Обновление орбитального угла
        if (orbitalPeriod > 0) {
            currentOrbitAngle += (360.0f / orbitalPeriod) * deltaTime * timeScale;
            currentOrbitAngle %= 360;
        }

        // Обновление угла вращения
        if (rotationPeriod > 0) {
            currentRotationAngle += (360.0f / rotationPeriod) * deltaTime * timeScale;
            currentRotationAngle %= 360;
        }
    }

    public Vector3f getPosition() {
        float x = distanceFromSun * (float)Math.cos(Math.toRadians(currentOrbitAngle));
        float z = distanceFromSun * (float)Math.sin(Math.toRadians(currentOrbitAngle));
        return new Vector3f(x, 0, z);
    }

    // Геттеры
    public String getName() { return name; }
    public float getRadius() { return radius; }
    public float getDistanceFromSun() { return distanceFromSun; }
    public float getCurrentOrbitAngle() { return currentOrbitAngle; }
    public float getCurrentRotationAngle() { return currentRotationAngle; }
    public float getAxialTilt() { return axialTilt; }
    public Color getColor() { return color; }
}