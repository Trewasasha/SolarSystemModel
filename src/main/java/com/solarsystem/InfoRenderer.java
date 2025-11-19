package com.solarsystem;

import static org.lwjgl.opengl.GL30.*;

public class InfoRenderer {

    public static void renderInfo(SolarSystem solarSystem, Window window) {
        // Простой текстовый вывод в консоль
        System.out.printf("\rTime Scale: %.1fx | Camera: %.1f | FPS: - Press ESC to exit",
                solarSystem.getTimeScale(), 0.0f);
    }
}