package com.mycompany.efficitool;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.ArrayList;
import javax.swing.*;

public class TaskWork extends JPanel {

    private JButton backButton, pauseButton, doneButton;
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
        // doLayout() runs every time this panel is resized, so the clock and the buttons
        // are re-positioned from the panel's CURRENT size instead of hardcoded pixels.
        JPanel downPanel = new JPanel(null) {
            @Override
            public void doLayout() {
                if (clockPanel == null || pauseButton == null || doneButton == null) return;
                int w = getWidth();
                int h = getHeight();
                int clockSize = Math.min(300, Math.max(100, h - 40)); // fills the height (20px margin), max 300px
                int clockY = (h - clockSize) / 2;                      // vertically centered
                clockPanel.setBounds(50, clockY, clockSize, clockSize);
                pauseButton.setBounds(50 + clockSize + 30, (h - 40) / 2, 100, 40); // 30px right of the clock, centered
                
                // Done button: bottom-right corner (25px from the right edge, 20px from the bottom),
                // but never closer than 20px to the Pause button
                int doneX = Math.max(w - 110 - 25, pauseButton.getX() + 100 + 20);
                doneButton.setBounds(doneX, h - 40 - 20, 110, 40);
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
        
        // --- Mark as done button (check mark + "Done"), bottom-right of the blue area ---
        doneButton = new JButton("Done", new CheckIcon());
        doneButton.setToolTipText("Mark this task as done");
        doneButton.addActionListener(e -> markAsDone());
        downPanel.add(doneButton);

        // --- Countdown Timer ---
        countdownTimer = new Timer(1000, e -> {
            if (!isPaused && remainingSeconds > 0) {
                remainingSeconds--;
                clockPanel.setTime(remainingSeconds, totalSeconds);
            } else if (remainingSeconds <= 0) {
                countdownTimer.stop();
                if (task != null && currentUser != null) {
                    // 1. Move the task to the completed list (with today's date) and save
                    completeTask();
                    
                    // 2. Notify user and return to task list
                    JOptionPane.showMessageDialog(TaskWork.this, "Time's up! Task completed and moved to completed list.");
                    handleBackAction();
                }
            }
        });
        countdownTimer.start();
    }
    
    // Called when the Done button is pressed: asks first, so nobody completes a task by accident
    private void markAsDone() {
        if (task == null || currentUser == null) return;
        
        // Freeze the countdown while the question is open
        boolean wasPaused = isPaused;
        isPaused = true;
        
        int answer = JOptionPane.showConfirmDialog(this, "Task completed?", "Mark as done", JOptionPane.YES_NO_OPTION);
        
        if (answer == JOptionPane.YES_OPTION) {
            completeTask();
            handleBackAction(); // leaves this screen and shows the task list again
        } else {
            isPaused = wasPaused; // No (or the popup was closed): nothing happens, the countdown continues as before
        }
    }
    
    // Moves the task from the active list to the completed list, stamps today's date, and saves.
    // Used by both the Done button and the "countdown reached 0" path.
    // Returns false if there was nothing to do (e.g. the task was already completed).
    private boolean completeTask() {
        if (task == null || currentUser == null) return false;
        
        if (countdownTimer != null) {
            countdownTimer.stop();
        }
        
        // Remove THIS exact task object (not "every task with the same name")
        boolean removed = currentUser.getTaskObjects().remove(task);
        if (!removed && currentUser.getCompleteTasks().contains(task)) {
            return false; // already completed earlier: don't add it a second time
        }
        
        remainingSeconds = 0;
        task.setRemainingSeconds(0);
        task.setCompletionDate(LocalDate.now()); // the completion date = the day the task was completed
        currentUser.getCompleteTasks().add(task);
        
        DataManager.saveUsers(allUsers);
        return true;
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
    // Inner Class: a green check mark drawn with code (no font needed, so it never shows as an empty box)
    // =========================================================================
    private static class CheckIcon implements Icon {
        @Override
        public int getIconWidth() {
            return 18;
        }
        @Override
        public int getIconHeight() {
            return 18;
        }
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(Color.decode("#1E8E3E"));
            // Three points: the short stroke goes down, the long stroke goes up = a check mark
            g2.drawPolyline(new int[]{x + 2, x + 7, x + 16}, new int[]{y + 9, y + 14, y + 4}, 3);
            g2.dispose();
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
//    private JLabel nameLabel, deadlineLabel;
//    private JTextArea descArea; // was a JLabel; a text area can wrap long text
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
//        // LAYOUT FIX: GridLayout(2, 1) = 2 rows, 1 column -> the info panel (top) and the
//        // timer panel (bottom) each always get exactly half of the available height
//        setLayout(new GridLayout(2, 1));
//        setBorder(BorderFactory.createLineBorder(borderColor, 2));
//
//        // --- Center Panel (Task Info & Back Button) ---
//        // LAYOUT FIX: BorderLayout instead of null layout, so things stay anchored to the edges
//        JPanel centerPanel = new JPanel(new BorderLayout());
//        centerPanel.setBackground(Color.LIGHT_GRAY);
//        add(centerPanel); // top half
//
//        // Top bar of the center panel: task text on the left, Back button on the right
//        JPanel topBar = new JPanel(new BorderLayout());
//        topBar.setOpaque(false);
//        centerPanel.add(topBar, BorderLayout.CENTER); // CENTER (not NORTH) so the wrapped description can use all the free height
//
//        // Back button pinned to the top-right corner (10px from the top and right edges)
//        backButton = new JButton("🔙");
//        backButton.setPreferredSize(new Dimension(50, 50));
//        JPanel backWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
//        backWrap.setOpaque(false);
//        backWrap.add(backButton);
//        topBar.add(backWrap, BorderLayout.EAST);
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
//        // Name + description stacked vertically on the left (50px from the left, 40px from the top)
//        // BorderLayout with a 23px vertical gap: name on top (NORTH), description fills the rest (CENTER)
//        JPanel textBlock = new JPanel(new BorderLayout(0, 23));
//        textBlock.setOpaque(false);
//        textBlock.setBorder(BorderFactory.createEmptyBorder(40, 50, 0, 20));
//        topBar.add(textBlock, BorderLayout.CENTER);
//
//        nameLabel = new JLabel("Task: " + (task != null ? task.getName() : "N/A"));
//        nameLabel.setFont(new Font("Arial", Font.BOLD, 22));
//        textBlock.add(nameLabel, BorderLayout.NORTH);
//
//        // --- Description with WORD WRAP ---
//        // A JLabel can't wrap (it shows "..." when too long). A read-only JTextArea can,
//        // and it is made to look exactly like the old label (transparent, no border, same font/color).
//        descArea = new JTextArea("Description: " + (task != null ? task.getDescription() : "N/A"));
//        descArea.setFont(new Font("Arial", Font.PLAIN, 16));
//        descArea.setForeground(nameLabel.getForeground()); // same text color as the labels
//        descArea.setLineWrap(true);        // wrap when the line reaches the edge
//        descArea.setWrapStyleWord(true);   // break between words, not in the middle of a word
//        descArea.setEditable(false);       // read-only, just for display
//        descArea.setOpaque(false);         // let the gray background show through
//        descArea.setBorder(null);
//
//        // Scroll pane = safety net: if the description is very long, a scrollbar appears instead of text being cut off
//        JScrollPane descScroll = new JScrollPane(descArea,
//                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
//        descScroll.setBorder(null);
//        descScroll.setOpaque(false);
//        descScroll.getViewport().setOpaque(false);
//        textBlock.add(descScroll, BorderLayout.CENTER);
//
//        // Deadline pinned to the bottom-right corner of the center panel
//        String deadlineStr = (task != null) ? task.getD_dd() + "/" + task.getD_mm() + "/" + task.getD_yy() : "N/A";
//        deadlineLabel = new JLabel("Deadline: " + deadlineStr);
//        deadlineLabel.setFont(new Font("Arial", Font.PLAIN, 16));
//        deadlineLabel.setHorizontalAlignment(SwingConstants.RIGHT);
//        deadlineLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 24, 40)); // 24px from the bottom, 40px from the right
//        centerPanel.add(deadlineLabel, BorderLayout.SOUTH);
//
//        // --- Down Panel (Timer & Controls) ---
//        // The bottom half of the screen (GridLayout gives it exactly 50% of the height).
//        // doLayout() runs every time this panel is resized, so the clock and the button
//        // are re-positioned from the panel's CURRENT height instead of hardcoded pixels.
//        JPanel downPanel = new JPanel(null) {
//            @Override
//            public void doLayout() {
//                if (clockPanel == null || pauseButton == null) return;
//                int h = getHeight();
//                int clockSize = Math.min(300, Math.max(100, h - 40)); // fills the height (20px margin), max 300px
//                int clockY = (h - clockSize) / 2;                      // vertically centered
//                clockPanel.setBounds(50, clockY, clockSize, clockSize);
//                pauseButton.setBounds(50 + clockSize + 30, (h - 40) / 2, 100, 40); // 30px right of the clock, centered
//            }
//        };
//        downPanel.setBackground(Color.BLUE);
//        add(downPanel); // bottom half
//
//        clockPanel = new ClockPanel(remainingSeconds, totalSeconds);
//        downPanel.add(clockPanel);
//
//        pauseButton = new JButton("Pause");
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