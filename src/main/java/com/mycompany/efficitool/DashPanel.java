package com.mycompany.efficitool;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class DashPanel extends JPanel{
    
    // Palette (mostly reused from the rest of the app)
    private static final Color PAGE_BG   = Color.decode("#EAF3FA"); // soft light blue page background
    private static final Color BANNER_1  = Color.decode("#4F8FC0"); // same blue as the top menu bar
    private static final Color BANNER_2  = Color.decode("#26648E"); // darker blue for the gradient
    private static final Color TEXT_DARK = Color.decode("#1F3A4D");
    private static final Color TEXT_SOFT = Color.decode("#5B7487");
    private static final Color BAR_FILL  = Color.decode("#2391FF"); // same blue as the TaskWork clock
    private static final Color BAR_FULL  = Color.decode("#E67E22"); // orange when the daily limit is reached
    private static final Color BAR_TRACK = Color.decode("#DCE6EE");
    
    private User currentUser;
    private Runnable onAddTask; // what to do when the Add Task button is clicked (given by MainCenterPanel)
    
    private JPanel content;
    private JLabel greetingLabel, dateLabel, minutesLabel, statusLabel;
    private ProgressBar bar;
    private JButton addTaskBtn;
    
    public DashPanel(User currentUser, Runnable onAddTask)
    {
        this.currentUser = currentUser;
        this.onAddTask = onAddTask;
        
        setBackground(PAGE_BG);
        
        // GridBagLayout with a single child and no weights = that child is centered in the panel,
        // horizontally and vertically, whatever the window size is.
        setLayout(new GridBagLayout());
        
        // The centered column. Its width follows the window (window width - 80px), but is kept between 320 and 760 px,
        // so the cards look right on small laptops and don't become huge on big screens.
        content = new JPanel() {
            @Override
            public Dimension getPreferredSize() {
                Dimension d = super.getPreferredSize();
                int w = DashPanel.this.getWidth();
                int cw = (w > 0) ? Math.max(320, Math.min(760, w - 80)) : 700; // 700 only before the first layout
                return new Dimension(cw, d.height);
            }
        };
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        
        // ---------- 1. Greeting banner ----------
        Card banner = new Card(BANNER_1, BANNER_2, false);
        // BorderLayout (6px gap between the two lines): each label gets the FULL width of the banner,
        // so long names are never cut off with "..."
        banner.setLayout(new BorderLayout(0, 6));
        banner.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        
        greetingLabel = new JLabel(" ");
        greetingLabel.setFont(new Font("Arial", Font.BOLD, 28));
        greetingLabel.setForeground(Color.WHITE);
        greetingLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        dateLabel = new JLabel(" ");
        dateLabel.setFont(new Font("Arial", Font.PLAIN, 15));
        dateLabel.setForeground(Color.decode("#E3F1FB"));
        dateLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        banner.add(greetingLabel, BorderLayout.NORTH);
        banner.add(dateLabel, BorderLayout.CENTER);
        
        // ---------- 2. Today's plan card ----------
        Card plan = new Card(Color.WHITE, null, true);
        plan.setLayout(new BorderLayout());
        plan.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        
        JLabel planTitle = new JLabel("Today's Plan");
        planTitle.setFont(new Font("Arial", Font.BOLD, 18));
        planTitle.setForeground(TEXT_DARK);
        
        minutesLabel = new JLabel("0 / 0 min", SwingConstants.RIGHT);
        minutesLabel.setFont(new Font("Arial", Font.BOLD, 18));
        minutesLabel.setForeground(TEXT_DARK);
        
        // GridLayout(1, 2): two equal columns. Each label gets half of the card width, which is far more than
        // the text needs, so the text can never be cut off with "..." (title stays left, minutes stay right).
        JPanel header = new JPanel(new GridLayout(1, 2));
        header.setOpaque(false);
        header.add(planTitle);
        header.add(minutesLabel);
        
        bar = new ProgressBar();
        JPanel barWrap = new JPanel(new BorderLayout());
        barWrap.setOpaque(false);
        barWrap.setBorder(BorderFactory.createEmptyBorder(14, 0, 12, 0)); // space above and below the bar
        barWrap.add(bar, BorderLayout.CENTER);
        
        statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        statusLabel.setForeground(TEXT_SOFT);
        
        plan.add(header, BorderLayout.NORTH);
        plan.add(barWrap, BorderLayout.CENTER);
        plan.add(statusLabel, BorderLayout.SOUTH);
        
        // ---------- 3. Add Task button (always visible) ----------
        addTaskBtn = new JButton("+ Add Task");
        addTaskBtn.setFont(new Font("Arial", Font.BOLD, 16));
        addTaskBtn.setPreferredSize(new Dimension(180, 46));
        addTaskBtn.setBackground(BANNER_1);
        addTaskBtn.setForeground(Color.WHITE);
        addTaskBtn.setFocusPainted(false);
        addTaskBtn.addActionListener(e -> {
            if (this.onAddTask != null) {
                this.onAddTask.run();
            }
        });
        
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        buttonRow.setOpaque(false);
        buttonRow.add(addTaskBtn);
        
        // ---------- Stack everything with 18px gaps ----------
        content.add(banner);
        content.add(Box.createVerticalStrut(18));
        content.add(plan);
        content.add(Box.createVerticalStrut(18));
        content.add(buttonRow);
        
        add(content); // no constraints = centered
        
        refresh();
    }
    
    // Recalculates everything shown on the dashboard.
    // MainCenterPanel calls this every time the Home button brings this panel to the front.
    public void refresh()
    {
        // --- Greeting (uses the user's first name) ---
        String fullName = (currentUser != null && currentUser.getName() != null) ? currentUser.getName().trim() : "";
        String firstName = fullName.isEmpty() ? "there" : fullName.split("\\s+")[0];
        greetingLabel.setText(getGreeting() + ", " + firstName);
        dateLabel.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy", Locale.US)));
        
        // --- Today's plan: add up the estimated minutes of every task scheduled for today ---
        LocalDate today = LocalDate.now();
        int plannedMinutes = 0;
        int taskCount = 0;
        int limit = 0;
        if (currentUser != null) {
            limit = currentUser.getStudyTime(); // the daily study limit (minutes) entered at sign up
            for (TaskObject t : currentUser.getTaskObjects()) {
                if (t.getStart() != null && t.getStart().toLocalDate().equals(today)) {
                    plannedMinutes += t.getEwt();
                    taskCount++;
                }
            }
        }
        
        minutesLabel.setText(plannedMinutes + " / " + limit + " min");
        bar.setFraction(limit > 0 ? (double) plannedMinutes / limit : 0);
        
        if (taskCount == 0) {
            statusLabel.setText("Nothing planned for today yet.");
        } else {
            statusLabel.setText(taskCount + (taskCount == 1 ? " task" : " tasks") + " scheduled for today");
        }
        
        revalidate();
        repaint();
    }
    
    // "Good morning" / "Good afternoon" / "Good evening" from the current hour
    private String getGreeting()
    {
        int hour = LocalTime.now().getHour();
        if (hour < 12) {
            return "Good morning";
        } else if (hour < 18) {
            return "Good afternoon";
        } else {
            return "Good evening";
        }
    }
    
    // =========================================================================
    // Inner class: a rounded card (solid color, or a gradient if a second color is given)
    // =========================================================================
    private static class Card extends JPanel {
        private final Color color1, color2;
        private final boolean outline;
        
        Card(Color color1, Color color2, boolean outline) {
            this.color1 = color1;
            this.color2 = color2;
            this.outline = outline;
            setOpaque(false); // we paint our own rounded background
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (color2 != null) {
                g2.setPaint(new GradientPaint(0, 0, color1, getWidth(), getHeight(), color2));
            } else {
                g2.setColor(color1);
            }
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 24, 24);
            if (outline) {
                g2.setColor(new Color(0, 0, 0, 30)); // thin, soft outline so a white card stands out from the page
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 24, 24);
            }
            g2.dispose();
            super.paintComponent(g);
        }
        
        // Stretch to the full width of the column, but never grow taller than the content needs
        @Override
        public Dimension getMaximumSize() {
            return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
        }
        
        // Always centered inside the column. Without this, a card whose labels are left-aligned
        // reports "left" alignment to the column's BoxLayout and gets pushed out of line with the other cards.
        @Override
        public float getAlignmentX() {
            return Component.CENTER_ALIGNMENT;
        }
    }
    
    // =========================================================================
    // Inner class: the rounded progress bar (planned minutes / daily limit)
    // =========================================================================
    private static class ProgressBar extends JComponent {
        private double fraction = 0; // 0.0 to 1.0
        
        ProgressBar() {
            setPreferredSize(new Dimension(100, 18));
        }
        
        void setFraction(double fraction) {
            this.fraction = Math.max(0, Math.min(1, fraction));
            repaint();
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            
            // Empty track
            g2.setColor(BAR_TRACK);
            g2.fillRoundRect(0, 0, w, h, h, h);
            
            // Filled part (turns orange when the daily limit is fully used)
            int fillWidth = (int) Math.round(w * fraction);
            if (fillWidth > 0) {
                fillWidth = Math.max(fillWidth, h); // never narrower than the bar height, so the rounded ends look right
                g2.setColor(fraction >= 1 ? BAR_FULL : BAR_FILL);
                g2.fillRoundRect(0, 0, fillWidth, h, h, h);
            }
            g2.dispose();
        }
    }
}