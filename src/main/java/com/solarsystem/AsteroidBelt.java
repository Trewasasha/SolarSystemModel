package com.solarsystem;

import org.joml.Vector3f;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class AsteroidBelt {
    private List<Asteroid> asteroids;
    private float innerRadius;
    private float outerRadius;
    private Random random;

    public AsteroidBelt(float innerRadius, float outerRadius, int count) {
        this.innerRadius = innerRadius;
        this.outerRadius = outerRadius;
        this.random = new Random();
        this.asteroids = new ArrayList<>();
        generateAsteroids(count);
    }

    private void generateAsteroids(int count) {
        for (int i = 0; i < count; i++) {
            float distance = innerRadius + random.nextFloat() * (outerRadius - innerRadius);
            float angle = random.nextFloat() * 360.0f;
            // Увеличиваем размер астероидов для лучшей видимости
            float size = 0.08f + random.nextFloat() * 0.2f;
            float height = (random.nextFloat() - 0.5f) * 1.5f; // Увеличиваем высоту для объема

            // Более естественные цвета для астероидов
            float colorVariation = 0.4f + random.nextFloat() * 0.3f;
            Color color = new Color(
                    colorVariation + random.nextFloat() * 0.2f,
                    colorVariation + random.nextFloat() * 0.2f,
                    colorVariation + random.nextFloat() * 0.2f
            );

            asteroids.add(new Asteroid(distance, angle, height, size, color));
        }
    }

    public void update(float deltaTime, float timeScale) {
        for (Asteroid asteroid : asteroids) {
            asteroid.update(deltaTime, timeScale);
        }
    }

    public List<Asteroid> getAsteroids() { return asteroids; }

    public class Asteroid {
        private float distance;
        private float angle;
        private float height;
        private float size;
        private Color color;
        private float rotation;

        public Asteroid(float distance, float angle, float height, float size, Color color) {
            this.distance = distance;
            this.angle = angle;
            this.height = height;
            this.size = size;
            this.color = color;
            this.rotation = 0;
        }

        public void update(float deltaTime, float timeScale) {
            // Разная скорость вращения для разных астероидов
            float orbitSpeed = 0.3f + random.nextFloat() * 0.4f;
            angle += orbitSpeed * deltaTime * timeScale;
            angle %= 360;

            rotation += 1.0f + random.nextFloat() * 3.0f * deltaTime * timeScale;
            rotation %= 360;
        }

        public Vector3f getPosition() {
            float x = distance * (float)Math.cos(Math.toRadians(angle));
            float z = distance * (float)Math.sin(Math.toRadians(angle));
            return new Vector3f(x, height, z);
        }

        public float getSize() { return size; }
        public Color getColor() { return color; }
        public float getRotation() { return rotation; }
    }
}