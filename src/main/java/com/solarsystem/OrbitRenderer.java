package com.solarsystem;

import org.lwjgl.system.MemoryUtil;

import java.nio.FloatBuffer;

import static org.lwjgl.opengl.GL30.*;

public class OrbitRenderer {
    private int vaoId;
    private int vboId;
    private int vertexCount;

    public OrbitRenderer(float radius, int segments) {
        generateOrbit(radius, segments);
    }

    private void generateOrbit(float radius, int segments) {
        float[] vertices = new float[segments * 3];

        for (int i = 0; i < segments; i++) {
            float angle = (float) (2.0f * Math.PI * i / segments);
            vertices[i * 3] = radius * (float) Math.cos(angle);
            vertices[i * 3 + 1] = 0.0f;
            vertices[i * 3 + 2] = radius * (float) Math.sin(angle);
        }

        vertexCount = segments;
        createBuffers(vertices);
    }

    private void createBuffers(float[] vertices) {
        vaoId = glGenVertexArrays();
        glBindVertexArray(vaoId);

        FloatBuffer vertexBuffer = MemoryUtil.memAllocFloat(vertices.length);
        vertexBuffer.put(vertices).flip();

        vboId = glGenBuffers();
        glBindBuffer(GL_ARRAY_BUFFER, vboId);
        glBufferData(GL_ARRAY_BUFFER, vertexBuffer, GL_STATIC_DRAW);

        glVertexAttribPointer(0, 3, GL_FLOAT, false, 3 * Float.BYTES, 0);
        glEnableVertexAttribArray(0);

        MemoryUtil.memFree(vertexBuffer);
        glBindBuffer(GL_ARRAY_BUFFER, 0);
        glBindVertexArray(0);
    }

    public void draw() {
        glBindVertexArray(vaoId);
        glDrawArrays(GL_LINE_LOOP, 0, vertexCount);
        glBindVertexArray(0);
    }

    public void cleanup() {
        glDeleteVertexArrays(vaoId);
        glDeleteBuffers(vboId);
    }
}