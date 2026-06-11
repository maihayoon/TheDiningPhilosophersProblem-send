package org.example;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.util.List;

public class SimulationPanel extends JPanel {
    private final DiningSimulation simulation;

    public SimulationPanel(DiningSimulation simulation) {
        this.simulation = simulation;
        setBackground(new Color(10, 44, 28));
    }

    public void requestRepaint() {
        SwingUtilities.invokeLater(this::repaint);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);

        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();
        int centerX = width / 2;
        int centerY = height / 2 - 10;
        int tableRadius = Math.min(width, height) / 4;
        int philosopherRadius = tableRadius + 140;
        int forkRadius = tableRadius + 56;

        drawBackground(g, width, height);
        drawTable(g, centerX, centerY, tableRadius);

        List<PhilosopherState> philosophers = simulation.getPhilosophersSnapshot();
        List<ForkState> forks = simulation.getForksSnapshot();

        Point[] philosopherPoints = calculatePoints(philosophers.size(), centerX, centerY, philosopherRadius);
        Point[] forkPoints = calculateForkPoints(forks.size(), centerX, centerY, forkRadius, philosophers);

        drawPlates(g, philosopherPoints);
        drawForks(g, forks, forkPoints, philosopherPoints);
        drawPhilosophers(g, philosophers, philosopherPoints);

        g.dispose();
    }

    private void drawBackground(Graphics2D g, int width, int height) {
        g.setColor(new Color(7, 31, 20));
        g.fillRect(0, 0, width, height);

        g.setColor(new Color(20, 90, 50, 120));
        for (int x = 0; x < width; x += 48) {
            g.drawLine(x, 0, x - 160, height);
        }

        g.setColor(new Color(245, 180, 37, 34));
        g.fillOval(-120, -90, 340, 260);
        g.setColor(new Color(45, 212, 191, 30));
        g.fillOval(width - 260, 20, 340, 260);
    }

    private void drawTable(Graphics2D g, int centerX, int centerY, int radius) {
        g.setColor(new Color(17, 94, 52));
        g.fillOval(centerX - radius, centerY - radius, radius * 2, radius * 2);
        g.setStroke(new BasicStroke(5));
        g.setColor(new Color(250, 204, 21));
        g.drawOval(centerX - radius, centerY - radius, radius * 2, radius * 2);

        g.setFont(new Font("Arial", Font.BOLD, 26));
        drawCenteredString(g, "Dining Philosophers", centerX, centerY - 8, Color.WHITE);
        g.setFont(new Font("Arial", Font.PLAIN, 16));
        drawCenteredString(g, "Deadlock-free synchronized simulation", centerX, centerY + 22, new Color(220, 252, 231));
    }

    private Point[] calculatePoints(int count, int centerX, int centerY, int radius) {
        Point[] points = new Point[count];
        for (int i = 0; i < count; i++) {
            double angle = Math.toRadians((360.0 / count) * i - 90);
            points[i] = new Point(
                    centerX + (int) (Math.cos(angle) * radius),
                    centerY + (int) (Math.sin(angle) * radius)
            );
        }
        return points;
    }

    private Point[] calculateForkPoints(int count, int centerX, int centerY, int radius, List<PhilosopherState> philosophers) {
        Point[] points = new Point[count];
        for (int i = 0; i < count; i++) {
            double angle = Math.toRadians((360.0 / count) * (i + 0.5) - 90);
            points[i] = new Point(
                    centerX + (int) (Math.cos(angle) * radius),
                    centerY + (int) (Math.sin(angle) * radius)
            );
        }
        return points;
    }

    private void drawPlates(Graphics2D g, Point[] philosopherPoints) {
        for (Point point : philosopherPoints) {
            g.setColor(new Color(245, 245, 235));
            g.fillOval(point.x - 42, point.y - 42, 84, 84);
            g.setColor(new Color(250, 204, 21));
            g.setStroke(new BasicStroke(3));
            g.drawOval(point.x - 42, point.y - 42, 84, 84);
        }
    }

    private void drawForks(Graphics2D g, List<ForkState> forks, Point[] forkPoints, Point[] philosopherPoints) {
        for (int i = 0; i < forks.size(); i++) {
            ForkState fork = forks.get(i);
            Point point = forkPoints[i];

            if (fork.isHeld()) {
                int holder = fork.getHolderId();
                if (holder >= 0 && holder < philosopherPoints.length) {
                    Point holderPoint = philosopherPoints[holder];
                    point = new Point(
                            (point.x + holderPoint.x) / 2,
                            (point.y + holderPoint.y) / 2
                    );
                }
            }

            g.setStroke(new BasicStroke(7, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(fork.isHeld() ? new Color(239, 68, 68) : new Color(203, 213, 225));
            g.drawLine(point.x - 16, point.y - 16, point.x + 16, point.y + 16);
            g.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawLine(point.x + 12, point.y + 6, point.x + 24, point.y + 18);
            g.drawLine(point.x + 6, point.y + 12, point.x + 18, point.y + 24);
        }
    }

    private void drawPhilosophers(Graphics2D g, List<PhilosopherState> philosophers, Point[] points) {
        g.setFont(new Font("Arial", Font.BOLD, 14));

        for (int i = 0; i < philosophers.size(); i++) {
            PhilosopherState philosopher = philosophers.get(i);
            Point point = points[i];
            Color fill = colorFor(philosopher.getStatus());

            g.setColor(fill);
            g.fillOval(point.x - 34, point.y - 34, 68, 68);
            g.setColor(Color.WHITE);
            g.setStroke(new BasicStroke(3));
            g.drawOval(point.x - 34, point.y - 34, 68, 68);

            drawCenteredString(g, "P" + (philosopher.getId() + 1), point.x, point.y + 5, Color.WHITE);

            int textY = point.y + 58;
            drawCenteredString(g, philosopher.getStatus().getLabel(), point.x, textY, Color.WHITE);
            drawCenteredString(g, "Ate: " + philosopher.getEatCount(), point.x, textY + 18, new Color(253, 230, 138));
        }
    }

    private Color colorFor(PhilosopherStatus status) {
        return switch (status) {
            case THINKING -> new Color(37, 99, 235);
            case WAITING_FIRST_FORK, WAITING_SECOND_FORK -> new Color(217, 119, 6);
            case EATING -> new Color(22, 163, 74);
            case STOPPED -> new Color(100, 116, 139);
        };
    }

    private void drawCenteredString(Graphics2D g, String text, int centerX, int y, Color color) {
        FontMetrics metrics = g.getFontMetrics();
        g.setColor(new Color(0, 0, 0, 90));
        g.drawString(text, centerX - metrics.stringWidth(text) / 2 + 1, y + 1);
        g.setColor(color);
        g.drawString(text, centerX - metrics.stringWidth(text) / 2, y);
    }
}
