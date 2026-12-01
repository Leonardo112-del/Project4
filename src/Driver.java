import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Image;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;

import org.openstreetmap.gui.jmapviewer.Coordinate;
import org.openstreetmap.gui.jmapviewer.JMapViewer;
import org.openstreetmap.gui.jmapviewer.MapPolygonImpl;

public class Driver {

    private static JMapViewer mapViewer;
    private static Timer animationTimer;
    private static IconMarker raccoonMarker;
    private static Image raccoonImage;

    public static void main(String[] args) throws IOException {
        // Identify the app so OpenStreetMap does not block tile requests (403 error)
        System.setProperty("http.agent", "Project4-StudentMapApp/1.0 (Java Swing)");

        // 1. Load trip data and compute stop detection
        TripPoint.readFile("triplog.csv");
        TripPoint.h1StopDetection();

        // 2. Load the raccoon icon
        Image rawRaccoon = ImageIO.read(new File("raccoon.png"));
        raccoonImage = rawRaccoon.getScaledInstance(32, 32, Image.SCALE_SMOOTH);

        // 3. Set up the JFrame with your name in the title
        JFrame frame = new JFrame("Project 4 - Leonardo V. dos Santos");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(900, 700);
        frame.setLayout(new BorderLayout());

        // 4. Create the top control panel
        JPanel controlPanel = new JPanel();

        JLabel timeLabel = new JLabel("Animation Time (s):");
        Integer[] timeOptions = {15, 30, 60, 90};
        JComboBox<Integer> timeComboBox = new JComboBox<>(timeOptions);

        JCheckBox includeStopsCheckBox = new JCheckBox("Include Stops", false);
        JButton playButton = new JButton("Play");

        controlPanel.add(timeLabel);
        controlPanel.add(timeComboBox);
        controlPanel.add(includeStopsCheckBox);
        controlPanel.add(playButton);

        frame.add(controlPanel, BorderLayout.NORTH);

        // 5. Initialize and center the JMapViewer
        mapViewer = new JMapViewer();
        centerMapOnTrip(TripPoint.getTrip());
        frame.add(mapViewer, BorderLayout.CENTER);

        // 6. Hook up the Play / Reset button action
        playButton.addActionListener(e -> {
            int durationSeconds = (Integer) timeComboBox.getSelectedItem();
            boolean includeStops = includeStopsCheckBox.isSelected();
            ArrayList<TripPoint> points = includeStops 
                    ? TripPoint.getTrip() 
                    : TripPoint.getMovingTrip();

            startAnimation(points, durationSeconds);
        });

        frame.setVisible(true);
    }

    private static void centerMapOnTrip(ArrayList<TripPoint> points) {
        if (points == null || points.isEmpty()) return;

        double sumLat = 0;
        double sumLon = 0;
        for (TripPoint p : points) {
            sumLat += p.getLat();
            sumLon += p.getLon();
        }
        Coordinate center = new Coordinate(sumLat / points.size(), sumLon / points.size());
        mapViewer.setDisplayPosition(center, 5);
    }

    private static void startAnimation(ArrayList<TripPoint> points, int durationSeconds) {
        // Stop any running animation and clear previous markers/lines
        if (animationTimer != null && animationTimer.isRunning()) {
            animationTimer.stop();
        }
        mapViewer.removeAllMapMarkers();
        mapViewer.removeAllMapPolygons();

        if (points == null || points.size() < 2) return;

        long totalDurationMs = durationSeconds * 1000L;
        long startTime = System.currentTimeMillis();
        int totalSegments = points.size() - 1;

        // Place initial raccoon marker at the starting point
        Coordinate startCoord = new Coordinate(points.get(0).getLat(), points.get(0).getLon());
        raccoonMarker = new IconMarker(startCoord, raccoonImage);
        mapViewer.addMapMarker(raccoonMarker);

        // Track the last index drawn so no line segments are skipped
        final int[] lastDrawnIndex = {0};

        // Run timer at ~30 FPS (33ms) for smooth movement
        animationTimer = new Timer(33, e -> {
            long elapsed = System.currentTimeMillis() - startTime;
            double progress = Math.min(1.0, (double) elapsed / totalDurationMs);
            int targetIndex = (int) (progress * totalSegments);

            // Draw all segments up to targetIndex
            while (lastDrawnIndex[0] < targetIndex) {
                int idx = lastDrawnIndex[0];
                Coordinate c1 = new Coordinate(points.get(idx).getLat(), points.get(idx).getLon());
                Coordinate c2 = new Coordinate(points.get(idx + 1).getLat(), points.get(idx + 1).getLon());

                MapPolygonImpl segment = new MapPolygonImpl(Arrays.asList(c1, c2, c2));
                segment.setColor(Color.RED);
                segment.setStroke(new BasicStroke(3));
                mapViewer.addMapPolygon(segment);

                lastDrawnIndex[0]++;
            }

            // Move the raccoon icon to the current position
            TripPoint currentPoint = points.get(targetIndex);
            Coordinate currentCoord = new Coordinate(currentPoint.getLat(), currentPoint.getLon());
            mapViewer.removeMapMarker(raccoonMarker);
            raccoonMarker = new IconMarker(currentCoord, raccoonImage);
            mapViewer.addMapMarker(raccoonMarker);

            // End animation once full duration is reached
            if (progress >= 1.0) {
                ((Timer) e.getSource()).stop();
            }
        });

        animationTimer.start();
    }
}
