package com.solarsystem;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import static org.lwjgl.opengl.GL20.*;

public class StarShader {
    private int programId;

    public StarShader() {
        createStarShader();
    }

    private void createStarShader() {
        String vertexShaderSource =
                "#version 410 core\n" +
                        "layout (location = 0) in vec3 aPos;\n" +
                        "layout (location = 1) in vec3 aColor;\n" +
                        "uniform mat4 view;\n" +
                        "uniform mat4 projection;\n" +
                        "out vec3 starColor;\n" +
                        "void main() {\n" +
                        "    gl_Position = projection * view * vec4(aPos, 1.0);\n" +
                        "    gl_PointSize = 2.0;\n" +
                        "    starColor = aColor;\n" +
                        "}";

        String fragmentShaderSource =
                "#version 410 core\n" +
                        "in vec3 starColor;\n" +
                        "out vec4 FragColor;\n" +
                        "void main() {\n" +
                        "    vec2 coord = gl_PointCoord - vec2(0.5);\n" +
                        "    float dist = length(coord);\n" +
                        "    if(dist > 0.5)\n" +
                        "        discard;\n" +
                        "    // Плавное затухание к краям\n" +
                        "    float alpha = 1.0 - smoothstep(0.3, 0.5, dist);\n" +
                        "    FragColor = vec4(starColor, alpha);\n" +
                        "}";

        int vertexShader = compileShader(vertexShaderSource, GL_VERTEX_SHADER);
        int fragmentShader = compileShader(fragmentShaderSource, GL_FRAGMENT_SHADER);

        programId = glCreateProgram();
        glAttachShader(programId, vertexShader);
        glAttachShader(programId, fragmentShader);
        glLinkProgram(programId);

        // Check for linking errors
        if (glGetProgrami(programId, GL_LINK_STATUS) == GL_FALSE) {
            String error = glGetProgramInfoLog(programId);
            throw new RuntimeException("Star shader linking failed: " + error);
        }

        glDeleteShader(vertexShader);
        glDeleteShader(fragmentShader);
    }

    private int compileShader(String source, int type) {
        int shader = glCreateShader(type);
        glShaderSource(shader, source);
        glCompileShader(shader);

        if (glGetShaderi(shader, GL_COMPILE_STATUS) == GL_FALSE) {
            String error = glGetShaderInfoLog(shader);
            String shaderType = (type == GL_VERTEX_SHADER) ? "VERTEX" : "FRAGMENT";
            throw new RuntimeException(shaderType + " shader compilation failed: " + error);
        }

        return shader;
    }

    public void use() {
        glUseProgram(programId);
    }

    public void setMat4(String name, Matrix4f matrix) {
        int location = glGetUniformLocation(programId, name);
        if (location != -1) {
            float[] matrixArray = new float[16];
            matrix.get(matrixArray);
            glUniformMatrix4fv(location, false, matrixArray);
        }
    }

    public void setVec3(String name, Vector3f vector) {
        int location = glGetUniformLocation(programId, name);
        if (location != -1) {
            glUniform3f(location, vector.x, vector.y, vector.z);
        }
    }

    public void setVec3(String name, float x, float y, float z) {
        int location = glGetUniformLocation(programId, name);
        if (location != -1) {
            glUniform3f(location, x, y, z);
        }
    }

    public void cleanup() {
        glDeleteProgram(programId);
    }
}