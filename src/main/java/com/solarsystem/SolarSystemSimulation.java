package com.solarsystem;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import java.awt.Color;

import static org.lwjgl.opengl.GL30.*;
import static org.lwjgl.opengl.GL32C.GL_PROGRAM_POINT_SIZE;

public class SolarSystemSimulation {
    private Window window;
    private boolean running;
    private Shader shader;
    private OrbitShader orbitShader;
    private SimpleShader ringShader;
    private StarShader starShader;
    private SimpleSphere sphereModel;
    private SolarSystem solarSystem;
    private float cameraDistance = 50.0f; // Увеличиваем начальную дистанцию
    private float cameraAngle = 0.0f;
    private float cameraHeight = 15.0f;
    private boolean showOrbits = true;
    private boolean showAsteroids = true;
    private boolean showKuiperBelt = true;
    private boolean showStars = true;

    private boolean oKeyPressed = false;
    private boolean bKeyPressed = false;
    private boolean kKeyPressed = false;
    private boolean nKeyPressed = false;
    private boolean spaceKeyPressed = false;

    public SolarSystemSimulation() {
        this.running = true;
    }

    public void run() {
        System.out.println("3D Solar System Simulation starting...");
        try {
            init();
            if (running) {
                loop();
            }
            cleanup();
        } catch (Exception e) {
            System.err.println("FATAL ERROR: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void init() {
        System.out.println("=== INITIALIZING ENHANCED 3D SOLAR SYSTEM ===");

        System.out.println("1. Creating window...");
        window = new Window(1200, 800, "3D Solar System Simulation");
        window.init();
        System.out.println("✓ Window created");

        System.out.println("2. Creating 3D shaders...");
        try {
            shader = new Shader();
            System.out.println("✓ 3D shaders created");
        } catch (Exception e) {
            System.err.println("✗ FAILED to create shaders: " + e.getMessage());
            running = false;
            return;
        }

        System.out.println("3. Creating orbit shader...");
        try {
            orbitShader = new OrbitShader();
            System.out.println("✓ Orbit shader created");
        } catch (Exception e) {
            System.err.println("✗ FAILED to create orbit shader: " + e.getMessage());
        }

        System.out.println("4. Creating ring shader...");
        try {
            ringShader = new SimpleShader();
            System.out.println("✓ Ring shader created");
        } catch (Exception e) {
            System.err.println("✗ FAILED to create ring shader: " + e.getMessage());
        }

        System.out.println("5. Creating star shader...");
        try {
            starShader = new StarShader();
            System.out.println("✓ Star shader created");
        } catch (Exception e) {
            System.err.println("✗ FAILED to create star shader: " + e.getMessage());
        }

        System.out.println("6. Creating sphere model...");
        try {
            sphereModel = new SimpleSphere(1.0f, 32, 32); // Увеличиваем детализацию сфер
            System.out.println("✓ Sphere model created");
        } catch (Exception e) {
            System.err.println("✗ FAILED to create sphere model: " + e.getMessage());
            running = false;
            return;
        }

        System.out.println("7. Creating solar system...");
        try {
            solarSystem = new SolarSystem();
            System.out.println("✓ Solar system created with:");
            System.out.println("  - " + (solarSystem.getCelestialBodies().size() + 1) + " celestial bodies");
            System.out.println("  - " + solarSystem.getMoons().size() + " moons");
            System.out.println("  - Saturn's rings");
            System.out.println("  - Asteroid belt with " + solarSystem.getAsteroidBelt().getAsteroids().size() + " asteroids");
            System.out.println("  - Kuiper belt with " + solarSystem.getKuiperBelt().getAsteroids().size() + " objects");
            System.out.println("  - Star field with 10000 stars");
        } catch (Exception e) {
            System.err.println("✗ FAILED to create solar system: " + e.getMessage());
            running = false;
            return;
        }

        System.out.println("=== ENHANCED SOLAR SYSTEM INITIALIZED SUCCESSFULLY ===");
    }

    private void loop() {
        System.out.println("Starting enhanced 3D solar system simulation...");
        System.out.println("=== ENHANCED CONTROLS ===");
        System.out.println("W/S - Zoom in/out");
        System.out.println("A/D - Rotate camera");
        System.out.println("Q/E - Camera height");
        System.out.println("UP/DOWN - Speed up/down time");
        System.out.println("R - Reset time speed");
        System.out.println("SPACE - Pause/Play");
        System.out.println("1 - Normal speed");
        System.out.println("2 - 10x speed");
        System.out.println("3 - 100x speed");
        System.out.println("O - Toggle orbits");
        System.out.println("B - Toggle asteroid belt");
        System.out.println("K - Toggle Kuiper belt");
        System.out.println("N - Toggle star field");
        System.out.println("ESC - Exit");
        System.out.println("========================");

        long lastTime = System.nanoTime();
        double delta = 0.0;
        double nsPerUpdate = 1000000000.0 / 60.0;
        long timer = System.currentTimeMillis();
        int frames = 0;
        int updates = 0;
        long lastInfoTime = System.currentTimeMillis();

        while (running && !window.shouldClose()) {
            long now = System.nanoTime();
            delta += (now - lastTime) / nsPerUpdate;
            lastTime = now;

            while (delta >= 1.0) {
                update();
                updates++;
                delta--;
            }

            render();
            frames++;

            if (System.currentTimeMillis() - timer > 1000) {
                timer += 1000;
                System.out.printf("FPS: %d, Updates: %d, Time Scale: %.1fx%n",
                        frames, updates, solarSystem.getTimeScale());
                frames = 0;
                updates = 0;
            }

            if (System.currentTimeMillis() - lastInfoTime > 5000) {
                displaySystemInfo();
                lastInfoTime = System.currentTimeMillis();
            }
        }
    }

    private void update() {
        if (window.isKeyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE)) {
            running = false;
        }

        // Управление скоростью времени
        if (window.isKeyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_UP)) {
            solarSystem.setTimeScale(solarSystem.getTimeScale() * 1.1f);
        }
        if (window.isKeyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_DOWN)) {
            solarSystem.setTimeScale(Math.max(0.0f, solarSystem.getTimeScale() / 1.1f));
        }
        if (window.isKeyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_R)) {
            solarSystem.setTimeScale(1.0f);
        }

        if (window.isKeyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_1)) {
            solarSystem.setTimeScale(1.0f);
        }
        if (window.isKeyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_2)) {
            solarSystem.setTimeScale(10.0f);
        }
        if (window.isKeyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_3)) {
            solarSystem.setTimeScale(100.0f);
        }

        // Управление камерой
        if (window.isKeyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_W)) {
            cameraDistance = Math.max(20.0f, cameraDistance - 1.0f);
        }
        if (window.isKeyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_S)) {
            cameraDistance = Math.min(100.0f, cameraDistance + 1.0f);
        }

        if (window.isKeyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_A)) {
            cameraAngle -= 0.03f;
        }
        if (window.isKeyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_D)) {
            cameraAngle += 0.03f;
        }

        if (window.isKeyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_Q)) {
            cameraHeight = Math.max(5.0f, cameraHeight - 0.8f);
        }
        if (window.isKeyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_E)) {
            cameraHeight = Math.min(40.0f, cameraHeight + 0.8f);
        }

        // Пауза/продолжение
        if (window.isKeyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_SPACE)) {
            if (!spaceKeyPressed) {
                if (solarSystem.getTimeScale() == 0.0f) {
                    solarSystem.setTimeScale(1.0f);
                    System.out.println("Simulation: PLAY");
                } else {
                    solarSystem.setTimeScale(0.0f);
                    System.out.println("Simulation: PAUSED");
                }
                spaceKeyPressed = true;
            }
        } else {
            spaceKeyPressed = false;
        }

        // Переключение видимости орбит
        if (window.isKeyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_O)) {
            if (!oKeyPressed) {
                showOrbits = !showOrbits;
                System.out.println("Orbits: " + (showOrbits ? "ON" : "OFF"));
                oKeyPressed = true;
            }
        } else {
            oKeyPressed = false;
        }

        // Переключение видимости пояса астероидов
        if (window.isKeyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_B)) {
            if (!bKeyPressed) {
                showAsteroids = !showAsteroids;
                System.out.println("Asteroid belt: " + (showAsteroids ? "ON" : "OFF"));
                bKeyPressed = true;
            }
        } else {
            bKeyPressed = false;
        }

        // Переключение видимости пояса Койпера
        if (window.isKeyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_K)) {
            if (!kKeyPressed) {
                showKuiperBelt = !showKuiperBelt;
                System.out.println("Kuiper belt: " + (showKuiperBelt ? "ON" : "OFF"));
                kKeyPressed = true;
            }
        } else {
            kKeyPressed = false;
        }

        // Переключение видимости звезд
        if (window.isKeyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_N)) {
            if (!nKeyPressed) {
                showStars = !showStars;
                System.out.println("Star field: " + (showStars ? "ON" : "OFF"));
                nKeyPressed = true;
            }
        } else {
            nKeyPressed = false;
        }

        // Автоматическое вращение камеры
        if (!window.isKeyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_A) &&
                !window.isKeyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_D)) {
            cameraAngle += 0.002f;
        }

        solarSystem.update(1.0f / 60.0f);
    }

    private void render() {
        window.clear();

        // 1. Сначала рендерим звезды (фон)
        if (showStars) {
            renderStarField();
        }

        // Включаем тест глубины для остальных объектов
        glEnable(GL_DEPTH_TEST);

        // 2. Рендеринг орбит
        if (showOrbits) {
            renderOrbits();
        }

        // 3. Активируем основной шейдер для планет
        shader.use();

        // Настройка проекции - УВЕЛИЧИВАЕМ дальность обзора
        Matrix4f projection = new Matrix4f().perspective(
                (float)Math.toRadians(60.0f),
                (float)window.getWidth() / window.getHeight(),
                0.1f, 200.0f // Увеличиваем дальность
        );

        Vector3f cameraPos = new Vector3f(
                (float)Math.cos(cameraAngle) * cameraDistance,
                cameraHeight,
                (float)Math.sin(cameraAngle) * cameraDistance
        );

        Matrix4f view = new Matrix4f().lookAt(
                cameraPos,
                new Vector3f(0.0f, 0.0f, 0.0f),
                new Vector3f(0.0f, 1.0f, 0.0f)
        );

        shader.setMat4("projection", projection);
        shader.setMat4("view", view);

        shader.setVec3("lightPos", new Vector3f(0.0f, 0.0f, 0.0f));
        shader.setVec3("lightColor", new Vector3f(1.0f, 1.0f, 1.0f));

        // Рендеринг всех объектов
        renderCelestialBody(solarSystem.getSun());

        for (CelestialBody planet : solarSystem.getCelestialBodies()) {
            renderCelestialBody(planet);

            if (planet.getName().equals("Saturn")) {
                renderSaturnRings(planet);
            }
        }

        for (Moon moon : solarSystem.getMoons()) {
            renderMoon(moon);
        }

        if (showAsteroids) {
            renderAsteroidBelt();
        }

        if (showKuiperBelt) {
            renderKuiperBelt();
        }

        window.update();
    }

    private void renderStarField() {
        if (starShader == null) {
            System.out.println("StarShader is null!");
            return;
        }

        // ОТКЛЮЧАЕМ тест глубины для звезд - они всегда на фоне
        glDisable(GL_DEPTH_TEST);

        // Включаем blending для прозрачности
        glEnable(GL_BLEND);
        glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);

        starShader.use();

        // Для звезд используем ту же проекцию, что и для планет
        Matrix4f projection = new Matrix4f().perspective(
                (float)Math.toRadians(60.0f),
                (float)window.getWidth() / window.getHeight(),
                0.1f, 200.0f
        );

        Vector3f cameraPos = new Vector3f(
                (float)Math.cos(cameraAngle) * cameraDistance,
                cameraHeight,
                (float)Math.sin(cameraAngle) * cameraDistance
        );

        Matrix4f view = new Matrix4f().lookAt(
                cameraPos,
                new Vector3f(0.0f, 0.0f, 0.0f),
                new Vector3f(0.0f, 1.0f, 0.0f)
        );

        starShader.setMat4("projection", projection);
        starShader.setMat4("view", view);

        // Единичная матрица модели для звезд
        Matrix4f model = new Matrix4f().identity();
        starShader.setMat4("model", model);

        try {
            solarSystem.getStarField().draw();
            System.out.println("Stars rendered successfully");
        } catch (Exception e) {
            System.err.println("Error rendering stars: " + e.getMessage());
        }

        // Включаем тест глубины обратно для других объектов
        glEnable(GL_DEPTH_TEST);
        glDisable(GL_BLEND);
    }

    private void renderOrbits() {
        if (orbitShader == null) return;

        orbitShader.use();

        Matrix4f projection = new Matrix4f().perspective(
                (float)Math.toRadians(60.0f),
                (float)window.getWidth() / window.getHeight(),
                0.1f, 200.0f
        );

        Vector3f cameraPos = new Vector3f(
                (float)Math.cos(cameraAngle) * cameraDistance,
                cameraHeight,
                (float)Math.sin(cameraAngle) * cameraDistance
        );

        Matrix4f view = new Matrix4f().lookAt(
                cameraPos,
                new Vector3f(0.0f, 0.0f, 0.0f),
                new Vector3f(0.0f, 1.0f, 0.0f)
        );

        orbitShader.setMat4("projection", projection);
        orbitShader.setMat4("view", view);

        glEnable(GL_BLEND);
        glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);

        java.util.List<OrbitRenderer> orbits = solarSystem.getOrbits();
        for (int i = 0; i < orbits.size(); i++) {
            OrbitRenderer orbit = orbits.get(i);
            float colorValue = 0.4f + (i * 0.08f);
            orbitShader.setVec3("orbitColor", new Vector3f(colorValue, colorValue, colorValue));
            orbit.draw();
        }

        glDisable(GL_BLEND);
    }

    private void renderSaturnRings(CelestialBody saturn) {
        if (ringShader == null) return;

        ringShader.use();

        Matrix4f projection = new Matrix4f().perspective(
                (float)Math.toRadians(60.0f),
                (float)window.getWidth() / window.getHeight(),
                0.1f, 200.0f
        );

        Vector3f cameraPos = new Vector3f(
                (float)Math.cos(cameraAngle) * cameraDistance,
                cameraHeight,
                (float)Math.sin(cameraAngle) * cameraDistance
        );

        Matrix4f view = new Matrix4f().lookAt(
                cameraPos,
                new Vector3f(0.0f, 0.0f, 0.0f),
                new Vector3f(0.0f, 1.0f, 0.0f)
        );

        ringShader.setMat4("projection", projection);
        ringShader.setMat4("view", view);

        Matrix4f model = new Matrix4f();
        Vector3f saturnPosition = saturn.getPosition();
        model.translate(saturnPosition.x, saturnPosition.y, saturnPosition.z);

        ringShader.setMat4("model", model);
        ringShader.setVec3("objectColor", 0.9f, 0.8f, 0.7f);

        glEnable(GL_BLEND);
        glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);

        solarSystem.getSaturnRing().draw();

        glDisable(GL_BLEND);
    }

    private void renderMoon(Moon moon) {
        Matrix4f model = new Matrix4f();

        Vector3f position = moon.getPosition();
        model.translate(position.x, position.y, position.z);

        model.rotate((float)Math.toRadians(moon.getCurrentRotationAngle()),
                new Vector3f(0, 1, 0));

        model.scale(moon.getRadius());

        shader.setMat4("model", model);

        Color color = moon.getColor();
        shader.setVec3("objectColor",
                color.getRed() / 255.0f,
                color.getGreen() / 255.0f,
                color.getBlue() / 255.0f
        );

        sphereModel.draw();
    }

    private void renderAsteroidBelt() {
        for (AsteroidBelt.Asteroid asteroid : solarSystem.getAsteroidBelt().getAsteroids()) {
            Matrix4f model = new Matrix4f();

            Vector3f position = asteroid.getPosition();
            model.translate(position.x, position.y, position.z);

            model.rotate((float)Math.toRadians(asteroid.getRotation()),
                    new Vector3f(
                            (float)Math.random(),
                            (float)Math.random(),
                            (float)Math.random()
                    ).normalize());

            model.scale(asteroid.getSize());

            shader.setMat4("model", model);

            Color color = asteroid.getColor();
            shader.setVec3("objectColor",
                    color.getRed() / 255.0f,
                    color.getGreen() / 255.0f,
                    color.getBlue() / 255.0f
            );

            sphereModel.draw();
        }
    }

    private void renderKuiperBelt() {
        for (AsteroidBelt.Asteroid asteroid : solarSystem.getKuiperBelt().getAsteroids()) {
            Matrix4f model = new Matrix4f();

            Vector3f position = asteroid.getPosition();
            model.translate(position.x, position.y, position.z);

            model.rotate((float)Math.toRadians(asteroid.getRotation()),
                    new Vector3f(
                            (float)Math.random(),
                            (float)Math.random(),
                            (float)Math.random()
                    ).normalize());

            // Астероиды в поясе Койпера немного больше
            model.scale(asteroid.getSize() * 1.5f);

            shader.setMat4("model", model);

            Color color = asteroid.getColor();
            // Более холодные цвета для пояса Койпера
            shader.setVec3("objectColor",
                    color.getRed() / 255.0f * 0.6f,
                    color.getGreen() / 255.0f * 0.6f,
                    color.getBlue() / 255.0f * 0.8f
            );

            sphereModel.draw();
        }
    }

    private void renderCelestialBody(CelestialBody body) {
        Matrix4f model = new Matrix4f();

        Vector3f position = body.getPosition();
        model.translate(position.x, position.y, position.z);

        model.rotate((float)Math.toRadians(body.getCurrentRotationAngle()),
                new Vector3f(0, 1, 0));

        model.rotate((float)Math.toRadians(body.getAxialTilt()),
                new Vector3f(0, 0, 1));

        model.scale(body.getRadius());

        shader.setMat4("model", model);

        Color color = body.getColor();
        shader.setVec3("objectColor",
                color.getRed() / 255.0f,
                color.getGreen() / 255.0f,
                color.getBlue() / 255.0f
        );

        sphereModel.draw();
    }

    private void displaySystemInfo() {
        System.out.println("=== SOLAR SYSTEM INFO ===");
        System.out.println("Sun: Center of the system");

        for (CelestialBody planet : solarSystem.getCelestialBodies()) {
            System.out.printf("%s: Orbit Progress: %.1f%%, Rotation: %.1f°%n",
                    planet.getName(),
                    (planet.getCurrentOrbitAngle() / 360.0f) * 100,
                    planet.getCurrentRotationAngle());
        }

        for (Moon moon : solarSystem.getMoons()) {
            System.out.printf("%s (Moon): Orbit Progress: %.1f%%%n",
                    moon.getName(),
                    (moon.getCurrentOrbitAngle() / 360.0f) * 100);
        }

        System.out.println("Visuals - Orbits: " + (showOrbits ? "ON" : "OFF") +
                ", Asteroids: " + (showAsteroids ? "ON" : "OFF") +
                ", Kuiper Belt: " + (showKuiperBelt ? "ON" : "OFF") +
                ", Stars: " + (showStars ? "ON" : "OFF"));
        System.out.println("Camera - Distance: " + String.format("%.1f", cameraDistance) +
                ", Height: " + String.format("%.1f", cameraHeight));
        System.out.println("=========================");
    }

    private void cleanup() {
        System.out.println("Cleaning up resources...");

        if (sphereModel != null) {
            sphereModel.cleanup();
        }
        if (shader != null) {
            shader.cleanup();
        }
        if (orbitShader != null) {
            orbitShader.cleanup();
        }
        if (ringShader != null) {
            ringShader.cleanup();
        }
        if (starShader != null) {
            starShader.cleanup();
        }
        if (window != null) {
            window.cleanup();
        }

        if (solarSystem != null && solarSystem.getOrbits() != null) {
            for (OrbitRenderer orbit : solarSystem.getOrbits()) {
                orbit.cleanup();
            }
        }

        if (solarSystem != null && solarSystem.getSaturnRing() != null) {
            solarSystem.getSaturnRing().cleanup();
        }

        if (solarSystem != null && solarSystem.getStarField() != null) {
            solarSystem.getStarField().cleanup();
        }

        System.out.println("Cleanup completed. Goodbye!");
    }
}