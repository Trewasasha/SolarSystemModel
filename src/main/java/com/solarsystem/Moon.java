package com.solarsystem;

import org.joml.Vector3f;
import java.awt.Color;

public class Moon {
    private String name;
    private float radius;
    private float distanceFromPlanet;
    private float orbitalPeriod;
    private float rotationPeriod;
    private CelestialBody parentPlanet;
    private Color color;
    private float currentOrbitAngle;
    private float currentRotationAngle;

    public Moon(String name, float radius, float distanceFromPlanet,
                float orbitalPeriod, float rotationPeriod,
                CelestialBody parentPlanet, Color color) {
        this.name = name;
        this.radius = radius;
        this.distanceFromPlanet = distanceFromPlanet;
        this.orbitalPeriod = orbitalPeriod;
        this.rotationPeriod = rotationPeriod;
        this.parentPlanet = parentPlanet;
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
        Vector3f parentPosition = parentPlanet.getPosition();
        float x = distanceFromPlanet * (float)Math.cos(Math.toRadians(currentOrbitAngle));
        float z = distanceFromPlanet * (float)Math.sin(Math.toRadians(currentOrbitAngle));
        return new Vector3f(parentPosition.x + x, parentPosition.y, parentPosition.z + z);
    }

    // Геттеры
    public String getName() { return name; }
    public float getRadius() { return radius; }
    public float getCurrentOrbitAngle() { return currentOrbitAngle; }
    public float getCurrentRotationAngle() { return currentRotationAngle; }
    public Color getColor() { return color; }
}