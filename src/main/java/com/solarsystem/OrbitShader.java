package com.solarsystem;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import static org.lwjgl.opengl.GL20.*;

public class OrbitShader {
    private int programId;

    public OrbitShader() {
        createOrbitShader();
    }

    private void createOrbitShader() {
        String vertexShaderSource =
                "#version 410 core\n" +
                        "layout (location = 0) in vec3 aPos;\n" +
                        "uniform mat4 view;\n" +
                        "uniform mat4 projection;\n" +
                        "void main() {\n" +
                        "    gl_Position = projection * view * vec4(aPos, 1.0);\n" +
                        "}";

        String fragmentShaderSource =
                "#version 410 core\n" +
                        "out vec4 FragColor;\n" +
                        "uniform vec3 orbitColor;\n" +
                        "void main() {\n" +
                        "    FragColor = vec4(orbitColor, 0.3);\n" +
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
            throw new RuntimeException("Orbit shader linking failed: " + error);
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