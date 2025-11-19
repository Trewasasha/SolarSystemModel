package com.solarsystem;

import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.glfw.GLFWVidMode;
import org.lwjgl.opengl.GL;

import static org.lwjgl.glfw.Callbacks.glfwFreeCallbacks;
import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL13C.GL_MULTISAMPLE;
import static org.lwjgl.opengl.GL20.GL_SHADING_LANGUAGE_VERSION;
import static org.lwjgl.opengl.GL30C.GL_MAX_SAMPLES;
import static org.lwjgl.system.MemoryUtil.NULL;

public class Window {
    private long windowHandle;
    private int width;
    private int height;
    private String title;
    private boolean resized;

    public Window(int width, int height, String title) {
        this.width = width;
        this.height = height;
        this.title = title;
        this.resized = false;
    }

    public void init() {
        // Setup error callback
        GLFWErrorCallback.createPrint(System.err).set();

        // Initialize GLFW
        if (!glfwInit()) {
            throw new IllegalStateException("Unable to initialize GLFW");
        }

        // Configure GLFW
        glfwDefaultWindowHints();
        glfwWindowHint(GLFW_VISIBLE, GLFW_FALSE); // Hide window initially
        glfwWindowHint(GLFW_RESIZABLE, GLFW_TRUE); // Allow resizing
        glfwWindowHint(GLFW_CONTEXT_VERSION_MAJOR, 3);
        glfwWindowHint(GLFW_CONTEXT_VERSION_MINOR, 3);
        glfwWindowHint(GLFW_OPENGL_PROFILE, GLFW_OPENGL_CORE_PROFILE);
        glfwWindowHint(GLFW_OPENGL_FORWARD_COMPAT, GL_TRUE); // For MacOS

        // Create the window
        windowHandle = glfwCreateWindow(width, height, title, NULL, NULL);
        if (windowHandle == NULL) {
            throw new RuntimeException("Failed to create GLFW window");
        }

        // Setup resize callback
        glfwSetFramebufferSizeCallback(windowHandle, (window, w, h) -> {
            this.width = w;
            this.height = h;
            this.resized = true;
            System.out.println("Window resized to: " + w + "x" + h);
        });

        // Setup key callback
        glfwSetKeyCallback(windowHandle, (window, key, scancode, action, mods) -> {
            if (key == GLFW_KEY_ESCAPE && action == GLFW_RELEASE) {
                glfwSetWindowShouldClose(window, true);
            }
        });

        // Setup mouse callbacks for better interaction
        glfwSetScrollCallback(windowHandle, (window, xoffset, yoffset) -> {
            // Mouse wheel for zoom could be implemented here
        });

        // Center the window
        GLFWVidMode vidMode = glfwGetVideoMode(glfwGetPrimaryMonitor());
        if (vidMode != null) {
            glfwSetWindowPos(
                    windowHandle,
                    (vidMode.width() - width) / 2,
                    (vidMode.height() - height) / 2
            );
        }

        // Make OpenGL context current
        glfwMakeContextCurrent(windowHandle);

        // Enable v-sync
        glfwSwapInterval(1);

        // Make window visible
        glfwShowWindow(windowHandle);

        // Bind OpenGL capabilities
        GL.createCapabilities();

        // Set clear color (dark blue - space color)
        glClearColor(0.0f, 0.0f, 0.02f, 1.0f);

        // Set clear depth value
        glClearDepth(1.0f);

        // Enable depth testing with proper function
        glEnable(GL_DEPTH_TEST);
        glDepthFunc(GL_LEQUAL); // Use LEQUAL for better depth handling

        // Enable blending for transparency
        glEnable(GL_BLEND);
        glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);

        // Enable multisampling if available
        glEnable(GL_MULTISAMPLE);

        // Set line and point smoothing for better visual quality
        glEnable(GL_LINE_SMOOTH);
        glHint(GL_LINE_SMOOTH_HINT, GL_NICEST);

        glEnable(GL_POINT_SMOOTH);
        glHint(GL_POINT_SMOOTH_HINT, GL_NICEST);

        // Print OpenGL information
        printOpenGLInfo();

        System.out.println("Window initialized successfully!");
    }

    private void printOpenGLInfo() {
        System.out.println("=== OPENGL INFORMATION ===");
        System.out.println("OpenGL version: " + glGetString(GL_VERSION));
        System.out.println("GLSL version: " + glGetString(GL_SHADING_LANGUAGE_VERSION));
        System.out.println("Vendor: " + glGetString(GL_VENDOR));
        System.out.println("Renderer: " + glGetString(GL_RENDERER));

        // Check for extensions
        int[] maxSamples = new int[1];
        glGetIntegerv(GL_MAX_SAMPLES, maxSamples);
        System.out.println("Max samples: " + maxSamples[0]);

        int[] maxTextureSize = new int[1];
        glGetIntegerv(GL_MAX_TEXTURE_SIZE, maxTextureSize);
        System.out.println("Max texture size: " + maxTextureSize[0]);
        System.out.println("==========================");
    }

    public void update() {
        glfwSwapBuffers(windowHandle);
        glfwPollEvents();
    }

    public void cleanup() {
        System.out.println("Cleaning up window resources...");

        // Free callbacks and destroy window
        glfwFreeCallbacks(windowHandle);
        glfwDestroyWindow(windowHandle);

        // Terminate GLFW
        glfwTerminate();

        // Free error callback
        GLFWErrorCallback callback = glfwSetErrorCallback(null);
        if (callback != null) {
            callback.free();
        }

        System.out.println("Window cleanup completed.");
    }

    public boolean shouldClose() {
        return glfwWindowShouldClose(windowHandle);
    }

    public boolean isKeyPressed(int keyCode) {
        return glfwGetKey(windowHandle, keyCode) == GLFW_PRESS;
    }

    public void setClearColor(float r, float g, float b, float a) {
        glClearColor(r, g, b, a);
    }

    public void clear() {
        // Clear both color and depth buffers
        glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
    }

    public void clearColorOnly() {
        // Clear only color buffer (for specific cases)
        glClear(GL_COLOR_BUFFER_BIT);
    }

    public void clearDepthOnly() {
        // Clear only depth buffer (for specific cases)
        glClear(GL_DEPTH_BUFFER_BIT);
    }

    // Getters
    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public float getAspectRatio() {
        return (float) width / (float) height;
    }

    public boolean isResized() {
        return resized;
    }

    public void setResized(boolean resized) {
        this.resized = resized;
    }

    public String getTitle() {
        return title;
    }

    public long getWindowHandle() {
        return windowHandle;
    }

    // Utility methods for OpenGL state management
    public void enableDepthTest() {
        glEnable(GL_DEPTH_TEST);
    }

    public void disableDepthTest() {
        glDisable(GL_DEPTH_TEST);
    }

    public void enableBlending() {
        glEnable(GL_BLEND);
    }

    public void disableBlending() {
        glDisable(GL_BLEND);
    }

    public void setBlendFunction(int srcFactor, int dstFactor) {
        glBlendFunc(srcFactor, dstFactor);
    }

    public void setViewport(int x, int y, int width, int height) {
        glViewport(x, y, width, height);
    }

    public void setDefaultViewport() {
        glViewport(0, 0, width, height);
    }

    // Mouse state methods
    public boolean isMouseButtonPressed(int button) {
        return glfwGetMouseButton(windowHandle, button) == GLFW_PRESS;
    }

    public void getCursorPosition(double[] xpos, double[] ypos) {
        glfwGetCursorPos(windowHandle, xpos, ypos);
    }

    public void setCursorMode(int mode) {
        glfwSetInputMode(windowHandle, GLFW_CURSOR, mode);
    }

    // Window management methods
    public void setTitle(String newTitle) {
        this.title = newTitle;
        glfwSetWindowTitle(windowHandle, newTitle);
    }

    public void setSize(int newWidth, int newHeight) {
        this.width = newWidth;
        this.height = newHeight;
        glfwSetWindowSize(windowHandle, newWidth, newHeight);
    }

    public void maximize() {
        glfwMaximizeWindow(windowHandle);
    }

    public void restore() {
        glfwRestoreWindow(windowHandle);
    }

    public void hide() {
        glfwHideWindow(windowHandle);
    }

    public void show() {
        glfwShowWindow(windowHandle);
    }

    public void focus() {
        glfwFocusWindow(windowHandle);
    }

    // Monitor information
    public void printMonitorInfo() {
        long primaryMonitor = glfwGetPrimaryMonitor();
        GLFWVidMode videoMode = glfwGetVideoMode(primaryMonitor);

        if (videoMode != null) {
            System.out.println("=== MONITOR INFORMATION ===");
            System.out.println("Resolution: " + videoMode.width() + "x" + videoMode.height());
            System.out.println("Refresh rate: " + videoMode.refreshRate() + "Hz");
            System.out.println("Red bits: " + videoMode.redBits());
            System.out.println("Green bits: " + videoMode.greenBits());
            System.out.println("Blue bits: " + videoMode.blueBits());
            System.out.println("===========================");
        }
    }
}