package com.solarsystem;

import org.lwjgl.system.MemoryUtil;

import java.nio.FloatBuffer;

import static org.lwjgl.opengl.GL30.*;

public class Ring {
    private int vaoId;
    private int vboId;
    private int vertexCount;

    public Ring(float innerRadius, float outerRadius, int segments) {
        generateRing(innerRadius, outerRadius, segments);
    }

    private void generateRing(float innerRadius, float outerRadius, int segments) {
        float[] vertices = new float[segments * 6 * 3]; // 6 vertices per segment (2 triangles)

        for (int i = 0; i < segments; i++) {
            float angle1 = (float) (2.0f * Math.PI * i / segments);
            float angle2 = (float) (2.0f * Math.PI * (i + 1) / segments);

            // Four points for the quad
            float x1i = innerRadius * (float) Math.cos(angle1);
            float z1i = innerRadius * (float) Math.sin(angle1);
            float x1o = outerRadius * (float) Math.cos(angle1);
            float z1o = outerRadius * (float) Math.sin(angle1);
            float x2i = innerRadius * (float) Math.cos(angle2);
            float z2i = innerRadius * (float) Math.sin(angle2);
            float x2o = outerRadius * (float) Math.cos(angle2);
            float z2o = outerRadius * (float) Math.sin(angle2);

            // First triangle
            int index = i * 18;
            vertices[index] = x1i; vertices[index + 1] = 0; vertices[index + 2] = z1i;
            vertices[index + 3] = x1o; vertices[index + 4] = 0; vertices[index + 5] = z1o;
            vertices[index + 6] = x2i; vertices[index + 7] = 0; vertices[index + 8] = z2i;

            // Second triangle
            vertices[index + 9] = x2i; vertices[index + 10] = 0; vertices[index + 11] = z2i;
            vertices[index + 12] = x1o; vertices[index + 13] = 0; vertices[index + 14] = z1o;
            vertices[index + 15] = x2o; vertices[index + 16] = 0; vertices[index + 17] = z2o;
        }

        vertexCount = segments * 6;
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
        glDrawArrays(GL_TRIANGLES, 0, vertexCount);
        glBindVertexArray(0);
    }

    public void cleanup() {
        glDeleteVertexArrays(vaoId);
        glDeleteBuffers(vboId);
    }
}