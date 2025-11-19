package com.solarsystem;

public class Main {
    public static void main(String[] args) {
        System.out.println("Solar System 3D Simulation starting...");

        try {
            SolarSystemSimulation simulation = new SolarSystemSimulation();
            simulation.run();
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Failed to start simulation: " + e.getMessage());
        }
    }
}