# Project 4: Java TripLog Map & Animation GUI

**Author:** Leonardo Van-Dúnem dos Santos  
**Course:** CS 2334 – Programming Structures and Abstractions (University of Oklahoma)

## Overview
This application is a Java Swing GUI built with **JMapViewer** that visualizes and animates GPS trip data from `triplog.csv`. Users can customize the playback duration and toggle stop detection to watch a raccoon marker travel along the recorded route while leaving a red path trail behind.

## Features
* **Interactive Map Display:** Uses `JMapViewer` (OpenStreetMap tiles) automatically centered and zoomed to fit the entire trip route.
* **Custom Duration Control (`JComboBox`):** Supports exact playback durations of **15, 30, 60, and 90 seconds** using real-time elapsed clock tracking (`System.currentTimeMillis()`).
* **Stop Detection Toggle (`JCheckBox`):** Allows users to include or exclude detected stops (`h1StopDetection`), defaulting to unchecked (moving points only).
* **Play & Reset Control (`JButton`):** Clears any previous markers and route lines before starting a fresh animation.
* **Animated Marker & Trail:** Renders a custom scaled raccoon icon (`IconMarker`) at the current position and draws a continuous red line (`MapPolygonImpl`) along the traveled path.

## Project Structure
* `src/Driver.java` – Main entry point that builds the Swing GUI, centers the map, and manages the animation timer.
* `src/TripPoint.java` – Parses `triplog.csv`, stores coordinate/time records, and performs heuristic stop detection.
* `src/IconMarker.java` – Custom `MapMarker` implementation used to render the raccoon image on the map.
* `JMapViewer.jar` – External OpenStreetMap viewer library for Java Swing.
* `triplog.csv` – Dataset containing timestamped latitude and longitude coordinates.
* `raccoon.png` – Marker image used to track the current position during playback.

## How to Run
1. Clone or download this repository and open the project in **Eclipse** (or another Java IDE).
2. Ensure `JMapViewer.jar` is included in the project's **Build Path**.
3. Verify that `triplog.csv` and `raccoon.png` are located in the project root directory.
4. Run `Driver.java`.
