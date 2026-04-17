# AccuWeatherMCP Weather App

A premium, glassmorphism-styled Android weather application built with **Jetpack Compose** and **Clean Architecture**. This app fetches real-time weather data from a local **MCP (Model Context Protocol) Node server** acting as an AccuWeather proxy.

## 🌟 Features

-   **Clean Architecture**: Separation of concerns into Domain, Data, and Presentation layers.
-   **Modern UI**: High-fidelity Glassmorphism dashboard with:
    -   Animated floating orb backgrounds.
    -   Material 3 components and Material Icons Extended.
    -   Custom Google Fonts integration.
    -   Responsive layout with localized stat pills (Humidity, Wind, Rain).
-   **Dynamic Search**: Search for weather by city name with instant UI updates.
-   **5-Day Forecast**: Detailed daily breakdown of upcoming weather conditions.
-   **Advanced Visuals**: Blur effects, linear gradients, and scale animations for weather status.
-   **Edge-to-Edge**: Fullscreen experience with customized system bar handling.

## 🏗️ Architecture

The project follows the **Clean Architecture** pattern to ensure scalability and testability:

-   **`domain`**: Contains the core business logic.
    -   `model/`: Domain-specific data classes (`WeatherData`, `WeatherDay`, etc.).
    -   `repository/`: Interface definitions for data operations.
    -   `usecase/`: Orchestrates multi-step logic (e.g., `GetWeatherUseCase` resolving Location -> Conditions -> Forecast).
-   **`data`**: Handles data retrieval and mapping.
    -   `remote/`: Retrofit service interface for the MCP server.
    -   `repository/`: Concrete implementation of domain repository interfaces.
-   **`presentation`**: The UI layer.
    -   `weather/`: `WeatherViewModel` (State management) and `WeatherScreen` (Compose UI).

## 🛠️ Tech Stack

-   **Language**: Kotlin
-   **UI Framework**: Jetpack Compose (Material 3)
-   **Networking**: Retrofit 2.11.0 & OkHttp
-   **Serialization**: GSON
-   **Image/Icons**: Material Icons Extended
-   **Typography**: Google Fonts (Inter/Roboto)
-   **Asynchronous**: Kotlin Coroutines & Flow

## 🚀 Setup & Local Server

This app is designed to communicate with a local MCP server running on `http://localhost:3000`.

1.  **Local Server**: Ensure your MCP Node server (AccuWeather proxy) is running.
2.  **Emulator Access**: The app uses `http://10.0.2.2:3000/` as the base URL to target the host machine from the Android Emulator.
3.  **Network Security**: Cleartext traffic is enabled in `AndroidManifest.xml` for local development.

## 📸 UI Showcase

-   **Dashboard**: Animated background with floating glass cards.
-   **Search**: Integrated search bar with a 20dp status bar safety margin.
-   **Conditions**: Real-time emoji mapping based on weather phrases (e.g., ☀️ for Sunny, ⛈️ for Storms).

---
*Developed as part of the AccuWeatherMcp Rebuild project.*
