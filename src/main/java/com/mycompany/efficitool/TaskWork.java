package com.mycompany.efficitool;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import javax.swing.*;

public class TaskWork extends JPanel {

    private JButton backButton, pauseButton;
    private JLabel nameLabel, deadlineLabel;
    private JTextArea descArea; // was a JLabel; a text area can wrap long text
    private TaskObject task;
    private User currentUser;
    private ArrayList<User> allUsers;
    private TaskCenterPanel tcPanel;
    private TaskEastPanel taskEpanel;
    
    private ClockPanel clockPanel;
    private Timer countdownTimer;
    private int remainingSeconds;
    private int totalSeconds;
    private boolean isPaused = false;

    public TaskWork(TaskCenterPanel tcPanel, TaskEastPanel taskEpanel, User currentUser, TaskObject task, ArrayList<User> allUsers) {
        this.tcPanel = tcPanel;
        this.taskEpanel = taskEpanel;
        this.currentUser = currentUser;
        this.task = task;
        this.allUsers = allUsers;

        Color borderColor = Color.decode("#26648E");

        setBackground(Color.RED);
        // LAYOUT FIX: GridLayout(2, 1) = 2 rows, 1 column -> the info panel (top) and the
        // timer panel (bottom) each always get exactly half of the available height
        setLayout(new GridLayout(2, 1));
        setBorder(BorderFactory.createLineBorder(borderColor, 2));

        // --- Center Panel (Task Info & Back Button) ---
        // LAYOUT FIX: BorderLayout instead of null layout, so things stay anchored to the edges
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(Color.LIGHT_GRAY);
        add(centerPanel); // top half

        // Top bar of the center panel: task text on the left, Back button on the right
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        centerPanel.add(topBar, BorderLayout.CENTER); // CENTER (not NORTH) so the wrapped description can use all the free height

        // Back button pinned to the top-right corner (10px from the top and right edges)
        backButton = new JButton("🔙");
        backButton.setPreferredSize(new Dimension(50, 50));
        JPanel backWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        backWrap.setOpaque(false);
        backWrap.add(backButton);
        topBar.add(backWrap, BorderLayout.EAST);

        backButton.addActionListener(e -> handleBackAction());

        // Calculate time durations
        int estimatedMinutes = (task != null) ? task.getFvt() : 30;
        this.totalSeconds = estimatedMinutes * 60;

        if (task != null && task.getRemainingSeconds() >= 0) {
            this.remainingSeconds = task.getRemainingSeconds();
        } else {
            this.remainingSeconds = this.totalSeconds;
        }

        // --- Task Metadata Labels ---
        // Name + description stacked vertically on the left (50px from the left, 40px from the top)
        // BorderLayout with a 23px vertical gap: name on top (NORTH), description fills the rest (CENTER)
        JPanel textBlock = new JPanel(new BorderLayout(0, 23));
        textBlock.setOpaque(false);
        textBlock.setBorder(BorderFactory.createEmptyBorder(40, 50, 0, 20));
        topBar.add(textBlock, BorderLayout.CENTER);

        nameLabel = new JLabel("Task: " + (task != null ? task.getName() : "N/A"));
        nameLabel.setFont(new Font("Arial", Font.BOLD, 22));
        textBlock.add(nameLabel, BorderLayout.NORTH);

        // --- Description with WORD WRAP ---
        // A JLabel can't wrap (it shows "..." when too long). A read-only JTextArea can,
        // and it is made to look exactly like the old label (transparent, no border, same font/color).
        descArea = new JTextArea("Description: " + (task != null ? task.getDescription() : "N/A"));
        descArea.setFont(new Font("Arial", Font.PLAIN, 16));
        descArea.setForeground(nameLabel.getForeground()); // same text color as the labels
        descArea.setLineWrap(true);        // wrap when the line reaches the edge
        descArea.setWrapStyleWord(true);   // break between words, not in the middle of a word
        descArea.setEditable(false);       // read-only, just for display
        descArea.setOpaque(false);         // let the gray background show through
        descArea.setBorder(null);

        // Scroll pane = safety net: if the description is very long, a scrollbar appears instead of text being cut off
        JScrollPane descScroll = new JScrollPane(descArea,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        descScroll.setBorder(null);
        descScroll.setOpaque(false);
        descScroll.getViewport().setOpaque(false);
        textBlock.add(descScroll, BorderLayout.CENTER);

        // Deadline pinned to the bottom-right corner of the center panel
        String deadlineStr = (task != null) ? task.getD_dd() + "/" + task.getD_mm() + "/" + task.getD_yy() : "N/A";
        deadlineLabel = new JLabel("Deadline: " + deadlineStr);
        deadlineLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        deadlineLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        deadlineLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 24, 40)); // 24px from the bottom, 40px from the right
        centerPanel.add(deadlineLabel, BorderLayout.SOUTH);

        // --- Down Panel (Timer & Controls) ---
        // The bottom half of the screen (GridLayout gives it exactly 50% of the height).
        // doLayout() runs every time this panel is resized, so the clock and the button
        // are re-positioned from the panel's CURRENT height instead of hardcoded pixels.
        JPanel downPanel = new JPanel(null) {
            @Override
            public void doLayout() {
                if (clockPanel == null || pauseButton == null) return;
                int h = getHeight();
                int clockSize = Math.min(300, Math.max(100, h - 40)); // fills the height (20px margin), max 300px
                int clockY = (h - clockSize) / 2;                      // vertically centered
                clockPanel.setBounds(50, clockY, clockSize, clockSize);
                pauseButton.setBounds(50 + clockSize + 30, (h - 40) / 2, 100, 40); // 30px right of the clock, centered
            }
        };
        downPanel.setBackground(Color.BLUE);
        add(downPanel); // bottom half

        clockPanel = new ClockPanel(remainingSeconds, totalSeconds);
        downPanel.add(clockPanel);

        pauseButton = new JButton("Pause");
        pauseButton.addActionListener(e -> {
            isPaused = !isPaused;
            pauseButton.setText(isPaused ? "Resume" : "Pause");
        });
        downPanel.add(pauseButton);

        // --- Countdown Timer ---
        countdownTimer = new Timer(1000, e -> {
            if (!isPaused && remainingSeconds > 0) {
                remainingSeconds--;
                clockPanel.setTime(remainingSeconds, totalSeconds);
            } else if (remainingSeconds <= 0) {
                countdownTimer.stop();
                if (task != null && currentUser != null) {
                    // 1. Remove from active task objects
                    currentUser.getTaskObjects().removeIf(t -> t.getName().equals(task.getName()));
                    
                    // 2. Set remaining seconds to 0 and add to completed tasks
                    task.setRemainingSeconds(0);
                    currentUser.getCompleteTasks().add(task);
                    
                    // 3. Save updated user data asynchronously
                    new SwingWorker<Void, Void>() {
                        @Override
                        protected Void doInBackground() {
                            DataManager.saveUsers(allUsers);
                            return null;
                        }
                    }.execute();
                    
                    // 4. Notify user and return to task list
                    JOptionPane.showMessageDialog(TaskWork.this, "Time's up! Task completed and moved to completed list.");
                    handleBackAction();
                }
            }
        });
        countdownTimer.start();
    }

    private void handleBackAction() {
        if (tcPanel != null) {
            TaskPanel parentTaskPanel = (TaskPanel) SwingUtilities.getAncestorOfClass(TaskPanel.class, this);
            if (parentTaskPanel != null) {
                parentTaskPanel.setEastPanelVisible(true);
            }
            if (countdownTimer != null) {
                countdownTimer.stop();
            }

            if (task != null) {
                task.setRemainingSeconds(remainingSeconds);
                
                // Offload file writing to a background worker thread to prevent UI freezing
                new SwingWorker<Void, Void>() {
                    @Override
                    protected Void doInBackground() {
                        DataManager.saveUsers(allUsers);
                        return null;
                    }
                }.execute();
            }

            tcPanel.showCard("showTaskPanel");
        }
    }

    // =========================================================================
    // Inner Class: Analog Countdown Circle with Digital Display Inside
    // =========================================================================
    private class ClockPanel extends JPanel {
        private int remaining;
        private int total;

        public ClockPanel(int remainingSeconds, int totalSeconds) {
            this.total = totalSeconds > 0 ? totalSeconds : 60;
            this.remaining = Math.max(0, remainingSeconds);
            setOpaque(false);
        }

        public void setTime(int remaining, int total) {
            this.remaining = Math.max(0, remaining);
            this.total = Math.max(1, total);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();
            int size = Math.min(width, height) - 10;
            int x = (width - size) / 2;
            int y = (height - size) / 2;

            // 1. Background track
            g2d.setColor(new Color(230, 230, 230));
            g2d.fillOval(x, y, size, size);

            // 2. Countdown Wedge Fill
            g2d.setColor(Color.decode("#2391FF"));
            double fraction = (double) remaining / total;
            int angle = (int) (fraction * 360);
            g2d.fillArc(x, y, size, size, 90, -angle);

            // 3. Outer Border
            g2d.setColor(Color.DARK_GRAY);
            g2d.setStroke(new BasicStroke(3));
            g2d.drawOval(x, y, size, size);

            // 4. Center Digital Display
            int centerX = width / 2;
            int centerY = height / 2;

            int hours = remaining / 3600;
            int minutes = (remaining % 3600) / 60;
            int seconds = remaining % 60;
            String digitalTime = String.format("%02d:%02d:%02d", hours, minutes, seconds);

            g2d.setFont(new Font("Arial", Font.BOLD, 14));
            FontMetrics fm = g2d.getFontMetrics();
            int textWidth = fm.stringWidth(digitalTime);
            int textHeight = fm.getHeight();

            g2d.setColor(new Color(255, 255, 255, 230));
            g2d.fillRoundRect(centerX - textWidth / 2 - 8, centerY - textHeight / 2 - 4, textWidth + 16, textHeight + 8, 10, 10);

            g2d.setColor(Color.BLACK);
            g2d.drawString(digitalTime, centerX - textWidth / 2, centerY + fm.getAscent() / 2 - 2);

            g2d.dispose();
        }
    }
}



//package com.mycompany.efficitool;
//
//import java.awt.*;
//import java.awt.event.ActionEvent;
//import java.awt.event.ActionListener;
//import java.util.ArrayList;
//import javax.swing.*;
//
//public class TaskWork extends JPanel {
//
//    private JButton backButton, pauseButton;
//    private JLabel nameLabel, descLabel, deadlineLabel;
//    private TaskObject task;
//    private User currentUser;
//    private ArrayList<User> allUsers;
//    private TaskCenterPanel tcPanel;
//    private TaskEastPanel taskEpanel;
//    
//    private ClockPanel clockPanel;
//    private Timer countdownTimer;
//    private int remainingSeconds;
//    private int totalSeconds;
//    private boolean isPaused = false;
//
//    public TaskWork(TaskCenterPanel tcPanel, TaskEastPanel taskEpanel, User currentUser, TaskObject task, ArrayList<User> allUsers) {
//        this.tcPanel = tcPanel;
//        this.taskEpanel = taskEpanel;
//        this.currentUser = currentUser;
//        this.task = task;
//        this.allUsers = allUsers;
//
//        Color borderColor = Color.decode("#26648E");
//
//        setBackground(Color.RED);
//        setLayout(new BorderLayout());
//        setBorder(BorderFactory.createLineBorder(borderColor, 2));
//
//        // --- Center Panel (Task Info & Back Button) ---
//        JPanel centerPanel = new JPanel(null);
//        centerPanel.setBackground(Color.LIGHT_GRAY);
//        add(centerPanel, BorderLayout.CENTER);
//
//        backButton = new JButton("🔙");
//        backButton.setBounds(773, 10, 50, 50);
//        centerPanel.add(backButton);
//
//        backButton.addActionListener(e -> handleBackAction());
//
//        // Calculate time durations
//        int estimatedMinutes = (task != null) ? task.getFvt() : 30;
//        this.totalSeconds = estimatedMinutes * 60;
//
//        if (task != null && task.getRemainingSeconds() >= 0) {
//            this.remainingSeconds = task.getRemainingSeconds();
//        } else {
//            this.remainingSeconds = this.totalSeconds;
//        }
//
//        // --- Task Metadata Labels ---
//        nameLabel = new JLabel("Task: " + (task != null ? task.getName() : "N/A"));
//        nameLabel.setFont(new Font("Arial", Font.BOLD, 22));
//        nameLabel.setBounds(50, 40, 600, 40);
//        centerPanel.add(nameLabel);
//
//        descLabel = new JLabel("Description: " + (task != null ? task.getDescription() : "N/A"));
//        descLabel.setFont(new Font("Arial", Font.PLAIN, 16));
//        descLabel.setBounds(50, 90, 600, 40);
//        centerPanel.add(descLabel);
//
//        String deadlineStr = (task != null) ? task.getD_dd() + "/" + task.getD_mm() + "/" + task.getD_yy() : "N/A";
//        deadlineLabel = new JLabel("Deadline: " + deadlineStr);
//        deadlineLabel.setFont(new Font("Arial", Font.PLAIN, 16));
//        deadlineLabel.setBounds(650, 200, 600, 40);
//        centerPanel.add(deadlineLabel);
//
//        // --- Down Panel (Timer & Controls) ---
//        JPanel downPanel = new JPanel(null);
//        downPanel.setPreferredSize(new Dimension(800, 250));
//        downPanel.setBackground(Color.BLUE);
//        add(downPanel, BorderLayout.SOUTH);
//
//        // Fixed bounds fitting comfortably inside the 250px height panel
//        clockPanel = new ClockPanel(remainingSeconds, totalSeconds);
//        clockPanel.setBounds(50, 20, 200, 200);
//        downPanel.add(clockPanel);
//
//        pauseButton = new JButton("Pause");
//        pauseButton.setBounds(280, 100, 100, 40);
//        pauseButton.addActionListener(e -> {
//            isPaused = !isPaused;
//            pauseButton.setText(isPaused ? "Resume" : "Pause");
//        });
//        downPanel.add(pauseButton);
//
//        // --- Countdown Timer ---
//        countdownTimer = new Timer(1000, e -> {
//            if (!isPaused && remainingSeconds > 0) {
//                remainingSeconds--;
//                clockPanel.setTime(remainingSeconds, totalSeconds);
//            } else if (remainingSeconds <= 0) {
//                countdownTimer.stop();
//                if (task != null && currentUser != null) {
//                    // 1. Remove from active task objects
//                    currentUser.getTaskObjects().removeIf(t -> t.getName().equals(task.getName()));
//                    
//                    // 2. Set remaining seconds to 0 and add to completed tasks
//                    task.setRemainingSeconds(0);
//                    currentUser.getCompleteTasks().add(task);
//                    
//                    // 3. Save updated user data asynchronously
//                    new SwingWorker<Void, Void>() {
//                        @Override
//                        protected Void doInBackground() {
//                            DataManager.saveUsers(allUsers);
//                            return null;
//                        }
//                    }.execute();
//                    
//                    // 4. Notify user and return to task list
//                    JOptionPane.showMessageDialog(TaskWork.this, "Time's up! Task completed and moved to completed list.");
//                    handleBackAction();
//                }
//            }
//        });
//        countdownTimer.start();
//    }
//
//    private void handleBackAction() {
//        if (tcPanel != null) {
//            TaskPanel parentTaskPanel = (TaskPanel) SwingUtilities.getAncestorOfClass(TaskPanel.class, this);
//            if (parentTaskPanel != null) {
//                parentTaskPanel.setEastPanelVisible(true);
//            }
//            if (countdownTimer != null) {
//                countdownTimer.stop();
//            }
//
//            if (task != null) {
//                task.setRemainingSeconds(remainingSeconds);
//                
//                // Offload file writing to a background worker thread to prevent UI freezing
//                new SwingWorker<Void, Void>() {
//                    @Override
//                    protected Void doInBackground() {
//                        DataManager.saveUsers(allUsers);
//                        return null;
//                    }
//                }.execute();
//            }
//
//            tcPanel.showCard("showTaskPanel");
//        }
//    }
//
//    // =========================================================================
//    // Inner Class: Analog Countdown Circle with Digital Display Inside
//    // =========================================================================
//    private class ClockPanel extends JPanel {
//        private int remaining;
//        private int total;
//
//        public ClockPanel(int remainingSeconds, int totalSeconds) {
//            this.total = totalSeconds > 0 ? totalSeconds : 60;
//            this.remaining = Math.max(0, remainingSeconds);
//            setOpaque(false);
//        }
//
//        public void setTime(int remaining, int total) {
//            this.remaining = Math.max(0, remaining);
//            this.total = Math.max(1, total);
//            repaint();
//        }
//
//        @Override
//        protected void paintComponent(Graphics g) {
//            super.paintComponent(g);
//            Graphics2D g2d = (Graphics2D) g.create();
//            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
//
//            int width = getWidth();
//            int height = getHeight();
//            int size = Math.min(width, height) - 10;
//            int x = (width - size) / 2;
//            int y = (height - size) / 2;
//
//            // 1. Background track
//            g2d.setColor(new Color(230, 230, 230));
//            g2d.fillOval(x, y, size, size);
//
//            // 2. Countdown Wedge Fill
//            g2d.setColor(Color.decode("#2391FF"));
//            double fraction = (double) remaining / total;
//            int angle = (int) (fraction * 360);
//            g2d.fillArc(x, y, size, size, 90, -angle);
//
//            // 3. Outer Border
//            g2d.setColor(Color.DARK_GRAY);
//            g2d.setStroke(new BasicStroke(3));
//            g2d.drawOval(x, y, size, size);
//
//            // 4. Center Digital Display
//            int centerX = width / 2;
//            int centerY = height / 2;
//
//            int hours = remaining / 3600;
//            int minutes = (remaining % 3600) / 60;
//            int seconds = remaining % 60;
//            String digitalTime = String.format("%02d:%02d:%02d", hours, minutes, seconds);
//
//            g2d.setFont(new Font("Arial", Font.BOLD, 14));
//            FontMetrics fm = g2d.getFontMetrics();
//            int textWidth = fm.stringWidth(digitalTime);
//            int textHeight = fm.getHeight();
//
//            g2d.setColor(new Color(255, 255, 255, 230));
//            g2d.fillRoundRect(centerX - textWidth / 2 - 8, centerY - textHeight / 2 - 4, textWidth + 16, textHeight + 8, 10, 10);
//
//            g2d.setColor(Color.BLACK);
//            g2d.drawString(digitalTime, centerX - textWidth / 2, centerY + fm.getAscent() / 2 - 2);
//
//            g2d.dispose();
//        }
//    }
//}
//
//
//
///*
//package com.mycompany.efficitool;
//
//import java.awt.BorderLayout;
//import java.awt.Color;
//import java.awt.Dimension;
//import java.awt.event.ActionEvent;
//import java.awt.event.ActionListener;
//import java.util.ArrayList;
//import javax.swing.BorderFactory;
//import javax.swing.Box;
//import javax.swing.BoxLayout;
//import javax.swing.JButton;
//import javax.swing.JPanel;
//import javax.swing.Timer;
//import java.awt.*;
//import javax.swing.*;
//
//public class TaskWork extends JPanel{
//    
//    private JButton Back, pauseButton;
//    private JLabel nameLabel, descLabel, deadlineLabel;
//    private TaskObject task;
//    private User currentUser;
//    private ArrayList<User> allUsers;
//    private TaskCenterPanel tcPanel;
//    private TaskEastPanel taskEpanel;
//    private BorderLayout bLayout;
//    private JPanel Center, Down, detailPanel;
//    
//    private ClockPanel clockPanel;
//    private Timer countdownTimer;
//    private int remainingSeconds;
//    private int totalSeconds;
//    private boolean isPaused = false;
//    
//    public TaskWork(TaskCenterPanel tcPanel, TaskEastPanel taskEpanel, User currentUser, TaskObject task, ArrayList<User> allUsers) {
//        
//        Color borderColor = Color.decode("#26648E");
//        
//        setBackground(Color.red); 
//        bLayout = new BorderLayout();
//        setLayout(bLayout);
//        setBorder(BorderFactory.createLineBorder(borderColor, 2));
//        
//        Center = new JPanel();
//        Center.setLayout(null);
//        Center.setBackground(Color.lightGray);
//        add(Center, BorderLayout.CENTER);
//        
//            Back = new JButton("🔙");
//            Back.setBounds(1060,10,50,50);
//            Back.setPreferredSize(new Dimension(50,50));
//            Back.setMaximumSize(new Dimension(50,50));
//            Center.add(Back);
//
//            Back.addActionListener(new ActionListener() {
//                public void actionPerformed(ActionEvent e) {
//                    if (tcPanel != null) {
//                        // Find parent TaskPanel and show the East panel again
//                        TaskPanel parentTaskPanel = (TaskPanel) javax.swing.SwingUtilities.getAncestorOfClass(TaskPanel.class, TaskWork.this);
//                        if (parentTaskPanel != null) {
//                            parentTaskPanel.setEastPanelVisible(true);
//                        }
//                        if (countdownTimer != null) {
//                        countdownTimer.stop();
//                    }
//                    // Save current remaining seconds to the task and update storage file
//                    if (task != null) {
//                        task.setRemainingSeconds(remainingSeconds);
//                        DataManager.saveUsers(allUsers);
//                    }
//                            tcPanel.showCard("showTaskPanel"); 
//                        }
//                    }
//            });
//            
//        // Total duration based on task's calculated time (fvt) converted to seconds
//        int estimatedMinutes = (task != null) ? task.getFvt() : 30;
//        this.totalSeconds = estimatedMinutes * 60;
//        
//        // Restore remaining time if saved previously, otherwise start at full duration
//        if (task != null && task.getRemainingSeconds() >= 0) {
//            this.remainingSeconds = task.getRemainingSeconds();
//        } else {
//            this.remainingSeconds = this.totalSeconds;
//        }
//        
//        // --- Task Name ---
//        nameLabel = new JLabel("Task: " + (task != null ? task.getName() : "N/A"));
//        nameLabel.setFont(new Font("Arial", Font.BOLD, 22));
//        nameLabel.setBounds(50, 40, 500, 40);
//        Center.add(nameLabel);
//        
//        // --- Task Description ---
//        descLabel = new JLabel("Description: " + (task != null ? task.getDescription() : "N/A"));
//        descLabel.setFont(new Font("Arial", Font.PLAIN, 16));
//        descLabel.setBounds(50, 90, 500, 40);
//        Center.add(descLabel);
//        
//        // --- Deadline ---
//        String deadlineStr = (task != null) ? task.getD_dd() + "/" + task.getD_mm() + "/" + task.getD_yy() : "N/A";
//        deadlineLabel = new JLabel("Deadline: " + deadlineStr);
//        deadlineLabel.setFont(new Font("Arial", Font.PLAIN, 16));
//        deadlineLabel.setBounds(50, 130, 500, 40);
//        Center.add(deadlineLabel);
//        
//        
//            //detailPanel = new JPanel();
//        
//        Down = new JPanel();
//        Down.setPreferredSize(new Dimension(800, 400));
//        Down.setLayout(null);
//        Down.setBackground(Color.blue);
//        add(Down, BorderLayout.SOUTH);
//        
//        // --- Analog Countdown + Digital Clock Panel ---
//        clockPanel = new ClockPanel(remainingSeconds, totalSeconds);
//        clockPanel.setBounds(150, 200, 300, 300);
//        Down.add(clockPanel);
//        
//        // --- Pause / Resume Button ---
//        pauseButton = new JButton("Pause");
//        pauseButton.setBounds(50, 550, 100, 40);
//        pauseButton.addActionListener(new ActionListener() {
//            public void actionPerformed(ActionEvent e) {
//                isPaused = !isPaused;
//                if (isPaused) {
//                    pauseButton.setText("Resume");
//                } else {
//                    pauseButton.setText("Pause");
//                }
//            }
//        });
//        Down.add(pauseButton);
//        
//        this.tcPanel = tcPanel;
//        
//        // --- Timer to update every second ---
//        countdownTimer = new Timer(1000, new ActionListener() {
//            public void actionPerformed(ActionEvent e) {
//                if (!isPaused && remainingSeconds > 0) {
//                    remainingSeconds--;
//                    clockPanel.setTime(remainingSeconds, totalSeconds);
//                } else if (remainingSeconds <= 0) {
//                    countdownTimer.stop();
//                }
//            }
//        });
//        countdownTimer.start();
//    }
//    
//    // =========================================================================
//    // Inner Class: Analog Countdown Circle with Digital Display Inside
//    // =========================================================================
//    private class ClockPanel extends JPanel {
//        private int remaining;
//        private int total;
//        
//        public ClockPanel(int remainingSeconds, int totalSeconds) {
//            this.total = totalSeconds > 0 ? totalSeconds : 60;
//            this.remaining = Math.max(0, remainingSeconds);
//            setOpaque(false);
//        }
//        
//        public void setTime(int remaining, int total) {
//            this.remaining = Math.max(0, remaining);
//            this.total = Math.max(1, total);
//            repaint();
//        }
//        
//        @Override
//        protected void paintComponent(Graphics g) {
//            super.paintComponent(g);
//            Graphics2D g2d = (Graphics2D) g.create();
//            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
//            
//            int width = getWidth();
//            int height = getHeight();
//            int size = Math.min(width, height) - 20;
//            int x = (width - size) / 2;
//            int y = (height - size) / 2;
//            
//            // 1. Background circle track (empty state)
//            g2d.setColor(new Color(230, 230, 230));
//            g2d.fillOval(x, y, size, size);
//            
//            // 2. Analog Countdown Fill (Wedge/pie slice that decreases clockwise with time)
//            g2d.setColor(Color.decode("#2391FF")); // Theme blue
//            double fraction = (double) remaining / total;
//            int angle = (int) (fraction * 360);
//            // fillArc starts at 90 degrees (top) and sweeps clockwise (-angle)
//            g2d.fillArc(x, y, size, size, 90, -angle);
//            
//            // 3. Outer Border Circle
//            g2d.setColor(Color.DARK_GRAY);
//            g2d.setStroke(new BasicStroke(3));
//            g2d.drawOval(x, y, size, size);
//            
//            // 4. Center Digital Clock Display
//            int centerX = width / 2;
//            int centerY = height / 2;
//            
//            int hours = remaining / 3600;
//            int minutes = (remaining % 3600) / 60;
//            int seconds = remaining % 60;
//            String digitalTime = String.format("%02d:%02d:%02d", hours, minutes, seconds);
//            
//            g2d.setFont(new Font("Arial", Font.BOLD, 16));
//            FontMetrics fm = g2d.getFontMetrics();
//            int textWidth = fm.stringWidth(digitalTime);
//            int textHeight = fm.getHeight();
//            
//            // Draw background pill for high contrast against the countdown fill
//            g2d.setColor(new Color(255, 255, 255, 230));
//            g2d.fillRoundRect(centerX - textWidth / 2 - 10, centerY - textHeight / 2 - 4, textWidth + 20, textHeight + 8, 10, 10);
//            
//            // Draw digital clock text
//            g2d.setColor(Color.BLACK);
//            g2d.drawString(digitalTime, centerX - textWidth / 2, centerY + fm.getAscent() / 2 - 2);
//            
//            g2d.dispose();
//        }
//    }
//    
//}
//*/