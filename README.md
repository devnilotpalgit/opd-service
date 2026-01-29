# OPD Token Allocation Engine

## Overview
This is a Spring Boot backend service for an OPD (Outpatient Department) token allocation system. It manages doctor schedules, time slots, and token generation with support for multiple priority sources (Online, Walk-in, Emergency).

## Features
-   **Elastic Capacity**: Dynamic slot management.
-   **Priority Handling**: Emergency > Online > Walk-in.
-   **Bumping Algorithm**: Automatically reallocates lower-priority tokens when high-priority requests (Emergency) arrive.
-   **Simulation**: built-in simulation of an OPD day.

## Prerequisites
-   Java 17+
-   Maven

## How to Run
1.  Clone the repository.
2.  Navigate to the project directory:
    ```bash
    cd opd-service
    ```
3.  Build the project:
    ```bash
    ./mvnw clean install
    ```
4.  Run the application:
    ```bash
    ./mvnw spring-boot:run
    ```

## Simulation
The application includes a `CommandLineRunner` (`OpdSimulationRunner`) that automatically runs a scenario on startup, demonstrating:
1.  Doctor and Slot creation.
2.  Booking tokens.
3.  Handling full slots.
4.  Emergency insertion and token bumping.

Check the console output for `[SCENARIO X]` logs.
