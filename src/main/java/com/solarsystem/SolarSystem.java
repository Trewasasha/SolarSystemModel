package com.solarsystem;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

public class SolarSystem {
    private List<CelestialBody> celestialBodies;
    private CelestialBody sun;
    private List<OrbitRenderer> orbits;
    private List<Moon> moons;
    private Ring saturnRing;
    private AsteroidBelt asteroidBelt;
    private AsteroidBelt kuiperBelt;
    private StarField starField;
    private float timeScale = 1.0f;

    public SolarSystem() {
        celestialBodies = new ArrayList<>();
        orbits = new ArrayList<>();
        moons = new ArrayList<>();
        initializeSolarSystem();
    }

    private void initializeSolarSystem() {
        // Увеличиваем размер Солнца и корректируем расстояния
        sun = new CelestialBody("Sun", 3.0f, 0, 0, 27, 0, Color.YELLOW);

        // Корректируем размеры и расстояния планет для лучшей видимости
        CelestialBody mercury = new CelestialBody("Mercury", 0.6f, 6.0f, 88, 58.6f, 0.034f, new Color(169, 169, 169));
        CelestialBody venus = new CelestialBody("Venus", 0.9f, 9.0f, 225, 243, 177.4f, new Color(255, 165, 0));
        CelestialBody earth = new CelestialBody("Earth", 1.0f, 12.0f, 365, 1, 23.4f, new Color(30, 144, 255));
        CelestialBody mars = new CelestialBody("Mars", 0.8f, 15.0f, 687, 1.03f, 25.2f, new Color(255, 69, 0));
        CelestialBody jupiter = new CelestialBody("Jupiter", 2.2f, 20.0f, 4333, 0.41f, 3.1f, new Color(210, 180, 140));
        CelestialBody saturn = new CelestialBody("Saturn", 1.9f, 26.0f, 10759, 0.45f, 26.7f, new Color(240, 220, 160));
        CelestialBody uranus = new CelestialBody("Uranus", 1.4f, 32.0f, 30687, 0.72f, 97.8f, new Color(173, 216, 230));
        CelestialBody neptune = new CelestialBody("Neptune", 1.4f, 38.0f, 60190, 0.67f, 28.3f, new Color(65, 105, 225));

        celestialBodies.add(mercury);
        celestialBodies.add(venus);
        celestialBodies.add(earth);
        celestialBodies.add(mars);
        celestialBodies.add(jupiter);
        celestialBodies.add(saturn);
        celestialBodies.add(uranus);
        celestialBodies.add(neptune);

        // Создаем орбиты для всех планет
        for (CelestialBody planet : celestialBodies) {
            orbits.add(new OrbitRenderer(planet.getDistanceFromSun(), 64));
        }

        // Добавляем Луну
        moons.add(new Moon("Moon", 0.15f, 2.0f, 27.3f, 27.3f, earth, Color.LIGHT_GRAY));

        // Кольца Сатурна
        saturnRing = new Ring(2.5f, 4.0f, 64);

        // Главный пояс астероидов (между Марсом и Юпитером)
        asteroidBelt = new AsteroidBelt(16.0f, 19.0f, 300);

        // Пояс Койпера (за Нептуном)
        kuiperBelt = new AsteroidBelt(40.0f, 50.0f, 200);

        // Звездное поле - увеличиваем количество звезд и радиус
        starField = new StarField(15000, 300.0f);
    }

    public void update(float deltaTime) {
        for (CelestialBody body : celestialBodies) {
            body.update(deltaTime, timeScale);
        }
        for (Moon moon : moons) {
            moon.update(deltaTime, timeScale);
        }
        asteroidBelt.update(deltaTime, timeScale);
        kuiperBelt.update(deltaTime, timeScale);
    }

    public List<CelestialBody> getCelestialBodies() { return celestialBodies; }
    public CelestialBody getSun() { return sun; }
    public List<OrbitRenderer> getOrbits() { return orbits; }
    public List<Moon> getMoons() { return moons; }
    public Ring getSaturnRing() { return saturnRing; }
    public AsteroidBelt getAsteroidBelt() { return asteroidBelt; }
    public AsteroidBelt getKuiperBelt() { return kuiperBelt; }
    public StarField getStarField() { return starField; }
    public void setTimeScale(float scale) { timeScale = scale; }
    public float getTimeScale() { return timeScale; }
}