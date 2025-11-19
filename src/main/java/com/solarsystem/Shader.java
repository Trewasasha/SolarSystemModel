package com.solarsystem;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import static org.lwjgl.opengl.GL20.*;

public class Shader {
    private int programId;

    public Shader() {
        System.out.println("Creating 3D solar system shaders...");
        createShaders();
    }

    private void createShaders() {
        // Вершинный шейдер с освещением
        String vertexShaderSource =
                "#version 410 core\n" +
                        "layout (location = 0) in vec3 aPos;\n" +
                        "layout (location = 1) in vec3 aNormal;\n" +
                        "out vec3 FragPos;\n" +
                        "out vec3 Normal;\n" +
                        "uniform mat4 model;\n" +
                        "uniform mat4 view;\n" +
                        "uniform mat4 projection;\n" +
                        "void main() {\n" +
                        "    FragPos = vec3(model * vec4(aPos, 1.0));\n" +
                        "    Normal = mat3(transpose(inverse(model))) * aNormal;\n" +
                        "    gl_Position = projection * view * vec4(FragPos, 1.0);\n" +
                        "}";

        // Фрагментный шейдер с освещением
        String fragmentShaderSource =
                "#version 410 core\n" +
                        "in vec3 FragPos;\n" +
                        "in vec3 Normal;\n" +
                        "out vec4 FragColor;\n" +
                        "uniform vec3 lightPos;\n" +
                        "uniform vec3 lightColor;\n" +
                        "uniform vec3 objectColor;\n" +
                        "void main() {\n" +
                        "    // Ambient\n" +
                        "    float ambientStrength = 0.3;\n" +
                        "    vec3 ambient = ambientStrength * lightColor;\n" +
                        "    \n" +
                        "    // Diffuse \n" +
                        "    vec3 norm = normalize(Normal);\n" +
                        "    vec3 lightDir = normalize(lightPos - FragPos);\n" +
                        "    float diff = max(dot(norm, lightDir), 0.0);\n" +
                        "    vec3 diffuse = diff * lightColor;\n" +
                        "    \n" +
                        "    vec3 result = (ambient + diffuse) * objectColor;\n" +
                        "    FragColor = vec4(result, 1.0);\n" +
                        "}";

        // Компилируем шейдеры
        int vertexShader = compileShader(vertexShaderSource, GL_VERTEX_SHADER);
        int fragmentShader = compileShader(fragmentShaderSource, GL_FRAGMENT_SHADER);

        // Создаём шейдерную программу
        programId = glCreateProgram();
        glAttachShader(programId, vertexShader);
        glAttachShader(programId, fragmentShader);
        glLinkProgram(programId);

        // Проверяем ошибки линковки
        if (glGetProgrami(programId, GL_LINK_STATUS) == GL_FALSE) {
            String error = glGetProgramInfoLog(programId);
            throw new RuntimeException("Shader program linking failed: " + error);
        }

        // Очищаем шейдеры
        glDeleteShader(vertexShader);
        glDeleteShader(fragmentShader);

        System.out.println("3D shaders created successfully!");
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