package com.solarsystem;

import org.lwjgl.system.MemoryUtil;

import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.List;

import static org.lwjgl.opengl.GL30.*;

public class Sphere {
    private int vaoId;
    private int vboId;
    private int vertexCount;

    public Sphere(float radius, int stacks, int sectors) {
        generateSphere(radius, stacks, sectors);
    }

    private void generateSphere(float radius, int stacks, int sectors) {
        List<Float> vertices = new ArrayList<>();
        List<Float> normals = new ArrayList<>();

        float sectorStep = (float) (2 * Math.PI / sectors);
        float stackStep = (float) (Math.PI / stacks);

        for (int i = 0; i <= stacks; ++i) {
            float stackAngle = (float) (Math.PI / 2 - i * stackStep);
            float xy = radius * (float) Math.cos(stackAngle);
            float z = radius * (float) Math.sin(stackAngle);

            for (int j = 0; j <= sectors; ++j) {
                float sectorAngle = j * sectorStep;

                float x = xy * (float) Math.cos(sectorAngle);
                float y = xy * (float) Math.sin(sectorAngle);

                // Vertex position
                vertices.add(x);
                vertices.add(y);
                vertices.add(z);

                // Normal (normalized position)
                float length = (float) Math.sqrt(x * x + y * y + z * z);
                normals.add(x / length);
                normals.add(y / length);
                normals.add(z / length);
            }
        }

        // Create interleaved vertex data: position + normal
        List<Float> interleaved = new ArrayList<>();
        for (int i = 0; i < vertices.size(); i += 3) {
            interleaved.add(vertices.get(i));     // x
            interleaved.add(vertices.get(i + 1)); // y
            interleaved.add(vertices.get(i + 2)); // z
            interleaved.add(normals.get(i));      // nx
            interleaved.add(normals.get(i + 1));  // ny
            interleaved.add(normals.get(i + 2));  // nz
        }

        // Generate indices for triangles
        List<Integer> indices = new ArrayList<>();
        for (int i = 0; i < stacks; ++i) {
            int k1 = i * (sectors + 1);
            int k2 = k1 + sectors + 1;

            for (int j = 0; j < sectors; ++j) {
                if (i != 0) {
                    indices.add(k1);
                    indices.add(k2);
                    indices.add(k1 + 1);
                }

                if (i != (stacks - 1)) {
                    indices.add(k1 + 1);
                    indices.add(k2);
                    indices.add(k2 + 1);
                }

                k1++;
                k2++;
            }
        }

        vertexCount = indices.size();

        // Create VAO and VBO
        vaoId = glGenVertexArrays();
        glBindVertexArray(vaoId);

        // Vertex buffer
        FloatBuffer vertexBuffer = MemoryUtil.memAllocFloat(interleaved.size());
        for (float f : interleaved) {
            vertexBuffer.put(f);
        }
        vertexBuffer.flip();

        vboId = glGenBuffers();
        glBindBuffer(GL_ARRAY_BUFFER, vboId);
        glBufferData(GL_ARRAY_BUFFER, vertexBuffer, GL_STATIC_DRAW);

        // Position attribute
        glVertexAttribPointer(0, 3, GL_FLOAT, false, 6 * Float.BYTES, 0);
        glEnableVertexAttribArray(0);

        // Normal attribute
        glVertexAttribPointer(1, 3, GL_FLOAT, false, 6 * Float.BYTES, 3 * Float.BYTES);
        glEnableVertexAttribArray(1);

        // Clean up
        MemoryUtil.memFree(vertexBuffer);
        glBindBuffer(GL_ARRAY_BUFFER, 0);
        glBindVertexArray(0);

        System.out.println("Sphere created with " + vertexCount + " vertices");
    }

    public void draw() {
        glBindVertexArray(vaoId);
        glDrawArrays(GL_TRIANGLES, 0, vertexCount);
        glBindVertexArray(0);
    }

    public void cleanup() {
        glDisableVertexAttribArray(0);
        glDisableVertexAttribArray(1);
        glBindBuffer(GL_ARRAY_BUFFER, 0);
        glDeleteBuffers(vboId);
        glBindVertexArray(0);
        glDeleteVertexArrays(vaoId);
    }
}