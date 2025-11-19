package com.solarsystem;

import org.lwjgl.system.MemoryUtil;

import java.nio.FloatBuffer;
import java.util.Random;

import static org.lwjgl.opengl.GL30.*;
import static org.lwjgl.opengl.GL32C.GL_PROGRAM_POINT_SIZE;

public class StarField {
    private int vaoId;
    private int vboId;
    private int colorVboId;
    private int starCount;

    public StarField(int count, float radius) {
        generateStars(count, radius);
    }

    private void generateStars(int count, float radius) {
        float[] vertices = new float[count * 3];
        float[] colors = new float[count * 3];
        Random random = new Random();

        for (int i = 0; i < count; i++) {
            // Сферическое распределение звезд на реалистичном расстоянии
            double theta = 2.0 * Math.PI * random.nextDouble();
            double phi = Math.acos(1.0 - 2.0 * random.nextDouble());

            // Уменьшаем радиус для лучшей видимости
            float starRadius = radius * (0.8f + random.nextFloat() * 0.4f);

            float x = (float) (starRadius * Math.sin(phi) * Math.cos(theta));
            float y = (float) (starRadius * Math.sin(phi) * Math.sin(theta)) * 0.5f;
            float z = (float) (starRadius * Math.cos(phi));

            vertices[i * 3] = x;
            vertices[i * 3 + 1] = y;
            vertices[i * 3 + 2] = z;

            // Реалистичные цвета звезд
            float starType = random.nextFloat();
            float r, g, b;

            if (starType < 0.7f) {
                // Желтые звезды (как Солнце)
                r = 1.0f;
                g = 0.9f + random.nextFloat() * 0.1f;
                b = 0.7f + random.nextFloat() * 0.2f;
            } else if (starType < 0.85f) {
                // Белые звезды
                r = 0.9f + random.nextFloat() * 0.1f;
                g = 0.9f + random.nextFloat() * 0.1f;
                b = 1.0f;
            } else if (starType < 0.95f) {
                // Красные звезды
                r = 1.0f;
                g = 0.6f + random.nextFloat() * 0.2f;
                b = 0.6f + random.nextFloat() * 0.2f;
            } else {
                // Синие звезды
                r = 0.6f + random.nextFloat() * 0.2f;
                g = 0.7f + random.nextFloat() * 0.2f;
                b = 1.0f;
            }

            // Яркость с большим разбросом для лучшей видимости
            float brightness = 0.5f + random.nextFloat() * 0.5f;
            colors[i * 3] = r * brightness;
            colors[i * 3 + 1] = g * brightness;
            colors[i * 3 + 2] = b * brightness;
        }

        starCount = count;
        createBuffers(vertices, colors);
        System.out.println("Star field created with " + count + " stars (radius: " + radius + ")");
    }

    private void createBuffers(float[] vertices, float[] colors) {
        vaoId = glGenVertexArrays();
        glBindVertexArray(vaoId);

        // Vertex buffer
        FloatBuffer vertexBuffer = MemoryUtil.memAllocFloat(vertices.length);
        vertexBuffer.put(vertices).flip();

        vboId = glGenBuffers();
        glBindBuffer(GL_ARRAY_BUFFER, vboId);
        glBufferData(GL_ARRAY_BUFFER, vertexBuffer, GL_STATIC_DRAW);
        glVertexAttribPointer(0, 3, GL_FLOAT, false, 3 * Float.BYTES, 0);
        glEnableVertexAttribArray(0);

        // Color buffer
        FloatBuffer colorBuffer = MemoryUtil.memAllocFloat(colors.length);
        colorBuffer.put(colors).flip();

        colorVboId = glGenBuffers();
        glBindBuffer(GL_ARRAY_BUFFER, colorVboId);
        glBufferData(GL_ARRAY_BUFFER, colorBuffer, GL_STATIC_DRAW);
        glVertexAttribPointer(1, 3, GL_FLOAT, false, 3 * Float.BYTES, 0);
        glEnableVertexAttribArray(1);

        MemoryUtil.memFree(vertexBuffer);
        MemoryUtil.memFree(colorBuffer);
        glBindBuffer(GL_ARRAY_BUFFER, 0);
        glBindVertexArray(0);
    }

    public void draw() {
        glBindVertexArray(vaoId);

        // Включаем функции для отображения точек
        glEnable(GL_PROGRAM_POINT_SIZE);
        glEnable(GL_POINT_SMOOTH);
        glEnable(GL_BLEND);
        glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);

        // Увеличиваем размер точек для лучшей видимости
        glPointSize(3.0f);

        // Рендерим звезды
        glDrawArrays(GL_POINTS, 0, starCount);

        // Отключаем функции
        glDisable(GL_BLEND);
        glDisable(GL_POINT_SMOOTH);
        glDisable(GL_PROGRAM_POINT_SIZE);

        glBindVertexArray(0);
    }

    public void cleanup() {
        glDeleteVertexArrays(vaoId);
        glDeleteBuffers(vboId);
        glDeleteBuffers(colorVboId);
    }
}