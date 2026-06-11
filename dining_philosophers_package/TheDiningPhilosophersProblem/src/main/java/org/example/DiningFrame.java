package org.example;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.BoxLayout;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;

public class DiningFrame extends JFrame {
    private final DiningSimulation simulation;
    private final SimulationPanel simulationPanel;
    private final JPanel selectorPanel;
    private final List<JCheckBox> philosopherChecks = new ArrayList<>();
    private final JButton addButton;

    public DiningFrame() {
        super("Dining Philosophers Problem");

        simulation = new DiningSimulation();
        simulationPanel = new SimulationPanel(simulation);
        simulation.setRepaintCallback(simulationPanel::requestRepaint);

        selectorPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 6));
        selectorPanel.setBackground(new Color(18, 36, 28));

        JButton stopSelectedButton = new JButton("עצור פילוסופים מסומנים");
        stopSelectedButton.addActionListener(event -> stopSelectedPhilosophers());

        addButton = new JButton("הוסף פילוסוף");
        addButton.addActionListener(event -> {
            simulation.addPhilosopher();
            refreshSelectors();
        });

        JPanel controls = new JPanel();
        controls.setLayout(new BoxLayout(controls, BoxLayout.Y_AXIS));
        controls.setBackground(new Color(18, 36, 28));
        controls.setPreferredSize(new Dimension(260, 0));

        JLabel title = new JLabel("ניהול פילוסופים", SwingConstants.CENTER);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setAlignmentX(CENTER_ALIGNMENT);

        JLabel hint = new JLabel("<html><div style='text-align:center'>סמן פילוסוף אחד או יותר<br>ולחץ על עצירה</div></html>", SwingConstants.CENTER);
        hint.setForeground(new Color(220, 252, 231));
        hint.setAlignmentX(CENTER_ALIGNMENT);

        selectorPanel.setLayout(new BoxLayout(selectorPanel, BoxLayout.Y_AXIS));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        buttons.setBackground(new Color(18, 36, 28));
        buttons.add(stopSelectedButton);
        buttons.add(addButton);
        controls.add(title);
        controls.add(hint);
        controls.add(selectorPanel);
        controls.add(buttons);

        setLayout(new BorderLayout());
        add(simulationPanel, BorderLayout.CENTER);
        add(controls, BorderLayout.EAST);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 780));
        setLocationRelativeTo(null);
        setVisible(true);

        refreshSelectors();
        simulation.start();
    }

    private void refreshSelectors() {
        selectorPanel.removeAll();
        philosopherChecks.clear();

        for (PhilosopherState philosopher : simulation.getPhilosophersSnapshot()) {
            JCheckBox checkBox = new JCheckBox("P" + (philosopher.getId() + 1));
            checkBox.setForeground(Color.WHITE);
            checkBox.setBackground(new Color(18, 36, 28));
            checkBox.setFont(new Font("Arial", Font.BOLD, 16));
            checkBox.setEnabled(simulation.getPhilosopherCount() > DiningSimulation.MIN_PHILOSOPHERS);
            philosopherChecks.add(checkBox);
            selectorPanel.add(checkBox);
        }

        addButton.setEnabled(simulation.getPhilosopherCount() < DiningSimulation.MAX_PHILOSOPHERS);
        selectorPanel.revalidate();
        selectorPanel.repaint();
    }

    private void stopSelectedPhilosophers() {
        List<Integer> selectedIds = new ArrayList<>();
        for (int i = 0; i < philosopherChecks.size(); i++) {
            if (philosopherChecks.get(i).isSelected()) {
                selectedIds.add(i);
            }
        }

        if (selectedIds.isEmpty()) {
            JOptionPane.showMessageDialog(this, "צריך לסמן לפחות פילוסוף אחד לעצירה.");
            return;
        }

        simulation.stopPhilosophers(selectedIds);
        refreshSelectors();
    }
}
