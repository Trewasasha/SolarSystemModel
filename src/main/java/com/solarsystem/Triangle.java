package com.solarsystem;

import org.lwjgl.system.MemoryUtil;

import java.nio.FloatBuffer;

import static org.lwjgl.opengl.GL30.*;

public class Triangle {
    private int vaoId;
    private int vboId;

    public Triangle() {
        // Вершины треугольника: позиции + цвета
        float[] vertices = {
                // positions         // colors (RGB)
                -0.5f, -0.5f, 0.0f,  1.0f, 0.0f, 0.0f,  // левый нижний - красный
                0.5f, -0.5f, 0.0f,  0.0f, 1.0f, 0.0f,  // правый нижний - зелёный
                0.0f,  0.5f, 0.0f,  0.0f, 0.0f, 1.0f   // верхний - синий
        };

        createBuffers(vertices);
        System.out.println("Triangle created successfully!");
    }

    private void createBuffers(float[] vertices) {
        // Создаём VAO (Vertex Array Object)
        vaoId = glGenVertexArrays();
        glBindVertexArray(vaoId);

        // Создаём VBO (Vertex Buffer Object)
        FloatBuffer vertexBuffer = MemoryUtil.memAllocFloat(vertices.length);
        vertexBuffer.put(vertices).flip();

        vboId = glGenBuffers();
        glBindBuffer(GL_ARRAY_BUFFER, vboId);
        glBufferData(GL_ARRAY_BUFFER, vertexBuffer, GL_STATIC_DRAW);

        // Устанавливаем атрибуты вершин
        // Атрибут 0: позиции (3 float'а)
        glVertexAttribPointer(0, 3, GL_FLOAT, false, 6 * Float.BYTES, 0);
        glEnableVertexAttribArray(0);

        // Атрибут 1: цвета (3 float'а, смещение на 3 float'а)
        glVertexAttribPointer(1, 3, GL_FLOAT, false, 6 * Float.BYTES, 3 * Float.BYTES);
        glEnableVertexAttribArray(1);

        // Очищаем
        MemoryUtil.memFree(vertexBuffer);
        glBindBuffer(GL_ARRAY_BUFFER, 0);
        glBindVertexArray(0);
    }

    public void draw() {
        glBindVertexArray(vaoId);
        glDrawArrays(GL_TRIANGLES, 0, 3); // 3 вершины для треугольника
        glBindVertexArray(0);
    }

    public void cleanup() {
        glDeleteVertexArrays(vaoId);
        glDeleteBuffers(vboId);
    }
}