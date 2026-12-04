package com.mycompany.efficitool;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import javax.swing.Box;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JColorChooser;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JViewport;
import javax.swing.Scrollable;

public class AddTaskPanel extends JPanel {
    
    private JButton confirm, cancel, pickColor;
    private JLabel name, desc, est_time, deadline, setColor;
    private Font font;
    private JTextField tf_n, tf_e;
    private JTextArea ta_d;
    private JScrollPane ScPan;
    private JPanel setColorPan;
    private JComboBox<Integer> cb_month;   // Month dropdown
    private JComboBox<Integer> cb_day;   // Day dropdown
    private JComboBox<Integer> cb_year;  // Year dropdown
    private User currentUser;
    private ArrayList<User> allUsers;
    private TaskCenterPanel taskCpanel; // Added reference
    
    // The color chosen with the color picker (starts as the same gray the sliders used to start with)
    private Color selectedColor = new Color(150, 150, 150);
    
    public AddTaskPanel(TaskEastPanel taskEastPanel, User currentUser, ArrayList<User> allUsers, TaskCenterPanel taskCpanel) {
        this.currentUser = currentUser;
        this.allUsers = allUsers;
        this.taskCpanel = taskCpanel;

        setPreferredSize(new Dimension(450, 0));
        Color customColor = Color.decode("#537D90");
        setBackground(customColor);
        Color customColor2 = Color.decode("#0B6477");
        setBorder(BorderFactory.createLineBorder(customColor2, 2));
        
        // =====================================================================
        // Overall structure
        //   CENTER = a scrollable form (rows of label + input)
        //   SOUTH  = a button bar with Confirm / Cancel that is ALWAYS visible
        // =====================================================================
        setLayout(new BorderLayout());
        
        font = new Font("Arial", Font.BOLD, 18);
        
        // The form itself: GridBagLayout = a grid of rows/columns (column 0 = labels, column 1 = inputs)
        ScrollableForm form = new ScrollableForm();
        form.setLayout(new GridBagLayout());
        form.setBackground(customColor);
        form.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0)); // a little space above the first row
        
        // ---- Row 0: Task Name ----
        name = new JLabel("Task Name:");
        name.setFont(font);
        tf_n = new JTextField();
        tf_n.setPreferredSize(new Dimension(100, 40));
        addRow(form, 0, name, tf_n, GridBagConstraints.WEST);
        
        // ---- Row 1: Estimate Time ----
        est_time = new JLabel("Estimate Time:");
        est_time.setFont(font);
        tf_e = new JTextField();
        tf_e.setPreferredSize(new Dimension(100, 40));
        addRow(form, 1, est_time, tf_e, GridBagConstraints.WEST);
        
        // ---- Row 2: Description ----
        desc = new JLabel("Description:");
        desc.setFont(font);
        ta_d = new JTextArea();
        ta_d.setLineWrap(true);
        ta_d.setWrapStyleWord(true);
        ScPan = new JScrollPane(ta_d, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        ScPan.setPreferredSize(new Dimension(100, 100));
        addRow(form, 2, desc, ScPan, GridBagConstraints.NORTHWEST); // label aligned with the top of the text area
        
        // ---- Row 3: Deadline (three dropdowns side by side, equal widths) ----
        deadline = new JLabel("Deadline:");
        deadline.setFont(font);
        
        Integer[] days = new Integer[31];
        for (int i = 0; i < 31; i++) {
            days[i] = i + 1;
        }
        cb_day = new JComboBox<>(days);
        
        Integer[] months = new Integer[12];
        for (int i = 0; i < 12; i++) {
            months[i] = i + 1;
        }
        cb_month = new JComboBox<>(months);
        
        Integer[] years = {2026, 2027, 2028, 2029, 2030}; // Update range as needed
        cb_year = new JComboBox<>(years);
        
        JPanel datePanel = new JPanel(new GridLayout(1, 3, 6, 0)); // 1 row, 3 columns, 6px gap
        datePanel.setOpaque(false);
        datePanel.add(cb_day);
        datePanel.add(cb_month);
        datePanel.add(cb_year);
        addRow(form, 3, deadline, datePanel, GridBagConstraints.WEST);
        
        // ---- Row 4: Task Color = preview circle + "Pick Color" button (opens the color picker) ----
        setColor = new JLabel("Task Color:");
        setColor.setFont(font);
        
        setColorPan = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                // Turn on anti-aliasing for smooth, non-pixelated edges
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(getBackground());
                g2d.fillOval(0, 0, getWidth(), getHeight());
                g2d.dispose();
            }
            @Override
            public boolean isOpaque() {
                return false; // Prevent default rectangular background painting
            }
        };
        setColorPan.setPreferredSize(new Dimension(50, 50)); // Equal width and height = perfect circle
        setColorPan.setBackground(selectedColor);
        
        pickColor = new JButton("Pick Color");
        pickColor.setPreferredSize(new Dimension(110, 40));
        pickColor.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                // Opens Swing's built-in color picker window (swatches, HSV, HSL, RGB, CMYK tabs).
                // Returns the chosen color, or null if the user pressed Cancel / closed the window.
                Color chosen = JColorChooser.showDialog(AddTaskPanel.this, "Choose Task Color", selectedColor);
                if (chosen != null) {
                    selectedColor = chosen;
                    setColorPan.setBackground(selectedColor); // updates the preview circle
                }
            }
        });
        
        // Wrapper so the circle and the button keep their own sizes instead of being stretched by the grid
        JPanel colorWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        colorWrap.setOpaque(false);
        colorWrap.add(setColorPan);
        colorWrap.add(Box.createHorizontalStrut(15)); // gap between the circle and the button
        colorWrap.add(pickColor);
        addRow(form, 4, setColor, colorWrap, GridBagConstraints.WEST);
        
        // ---- Row 5: invisible filler that soaks up any extra height, so the rows above stay at the top ----
        GridBagConstraints filler = new GridBagConstraints();
        filler.gridx = 0;
        filler.gridy = 5;
        filler.gridwidth = 2;
        filler.weighty = 1;
        filler.fill = GridBagConstraints.VERTICAL;
        JPanel fillerPanel = new JPanel();
        fillerPanel.setOpaque(false);
        form.add(fillerPanel, filler);
        
        // ---- Wrap the form in a scroll pane (vertical scrollbar only appears when needed) ----
        JScrollPane formScroll = new JScrollPane(form, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        formScroll.setBorder(null);
        formScroll.getViewport().setBackground(customColor);
        add(formScroll, BorderLayout.CENTER);
        
        // ---- Button bar at the bottom: always visible, centered ----
        JPanel buttonBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonBar.setBackground(customColor);
        add(buttonBar, BorderLayout.SOUTH);
        
        confirm = new JButton("Confirm");
        confirm.setPreferredSize(new Dimension(150, 50));
        buttonBar.add(confirm);
        confirm.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                try {
                    String taskName = tf_n.getText();
                    String taskDesc = ta_d.getText();
                    
                    // Directly casting to Integer since JComboBox is typed as Integer
                    int d = (Integer) cb_day.getSelectedItem();
                    int m = (Integer) cb_month.getSelectedItem();
                    int y = (Integer) cb_year.getSelectedItem();
                    
                    // Validate if the day is valid for the selected month and year
                    YearMonth yearMonth = YearMonth.of(y, m);
                    if (d > yearMonth.lengthOfMonth()) {
                        JOptionPane.showMessageDialog(null, "Error: The selected month does not have " + d + " days.");
                        return;
                    }
                    
                    // The task color now comes from the color picker (it used to come from the 3 sliders)
                    int r = selectedColor.getRed();
                    int g = selectedColor.getGreen();
                    int b = selectedColor.getBlue();
                    
                    // Parse estimated time using Integer.parseInt
                    int time = Integer.parseInt(tf_e.getText());
                    int dailyLimitMinutes = currentUser.getStudyTime(); // User's study limit in minutes
                    
                    LocalDate deadlineDate = LocalDate.of(y, m, d);
                    LocalDate today = LocalDate.now();
                    
                    if (deadlineDate.isBefore(today)) {
                        JOptionPane.showMessageDialog(null, "Error: Task deadline cannot be in the past.");
                        return;
                    }

                    // --- INTELLIGENT SPILLOVER / LOAD-BALANCING SCHEDULING LOGIC ---
                    // Search backwards from the deadline date to today for the first day with enough free capacity
                    LocalDate targetDate = null;
                    LocalDate currentDateCursor = deadlineDate;
                    
                    while (!currentDateCursor.isBefore(today)) {
                        int existingMinutesForDay = 0;
                        for (TaskObject existingTask : currentUser.getTaskObjects()) {
                            if (existingTask.getStart() != null && existingTask.getStart().toLocalDate().equals(currentDateCursor)) {
                                existingMinutesForDay += existingTask.getEwt();
                            }
                        }

                        if (existingMinutesForDay + time <= dailyLimitMinutes) {
                            targetDate = currentDateCursor; // Found a valid open day!
                            break;
                        }
                        currentDateCursor = currentDateCursor.minusDays(1);
                    }

                    if (targetDate == null) {
                        JOptionPane.showMessageDialog(null, 
                            "Error: Cannot add task. No available study days with enough capacity found between today and deadline (" + deadlineDate + ").", 
                            "Schedule Full", 
                            JOptionPane.ERROR_MESSAGE);
                        return; 
                    }

                    // Build LocalDateTime start/end using the dynamically found targetDate, keeping actual deadline (d, m, y)
                    LocalDateTime slotStart = LocalDateTime.of(targetDate, LocalTime.of(9, 0));
                    LocalDateTime slotEnd = slotStart.plusMinutes(time);
            
                    LocalDateTime currentDateTime = LocalDateTime.now();
                    if (slotStart.isBefore(currentDateTime) || slotStart.isAfter(slotEnd)) {
                        JOptionPane.showMessageDialog(null, "Error: Task start time cannot be in the past or after end time (Overflow).");
                        return;
                    }
                    
                    // Clean Expired Tasks from User's list
                    currentUser.getTaskObjects().removeIf(existing -> 
                        existing.getEnd() != null && (existing.getEnd().isBefore(currentDateTime) || existing.getEnd().isEqual(currentDateTime))
                    );

                    // Create new task object (passing slotStart, slotEnd for scheduling, and d, m, y for actual deadline)
                    TaskObject newTask = new TaskObject(time, taskName, taskDesc, slotStart, slotEnd, d, m, y, r, g, b);
                    currentUser.getTaskObjects().add(newTask);

                    // Sort ascending by start time to handle overlap checking
                    currentUser.getTaskObjects().sort(Comparator.comparing(TaskObject::getStart));

                    // Overlap Adjustment Logic (Chaining overlapping tasks)
                    ArrayList<TaskObject> allTasks = currentUser.getTaskObjects();
                    for (int i = allTasks.size() - 2; i >= 0; i--) {
                        TaskObject current = allTasks.get(i);
                        TaskObject next = allTasks.get(i + 1);

                        long durationMinutes = java.time.Duration.between(current.getStart(), current.getEnd()).toMinutes();
                        if (current.getEnd().isAfter(next.getStart())) {
                            current.setEnd(next.getStart());
                            current.setStart(current.getEnd().minusMinutes(durationMinutes));
                        }
                    }

                    // Final sort chronological (ascending start time)
                    allTasks.sort(Comparator.comparing(TaskObject::getStart));

                    DataManager.saveUsers(allUsers);
                    
                    // --- AUTO-UPDATE TRIGGER ---
                    if (taskCpanel != null) {
                        taskCpanel.refreshTasks();
                    }
                    
                    // Clear fields after successful save
                    tf_n.setText("");
                    tf_e.setText("");
                    ta_d.setText("");
                    cb_day.setSelectedIndex(0);
                    cb_month.setSelectedIndex(0);
                    cb_year.setSelectedIndex(0);
                    
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, "Error: Check your inputs.");
                }
                taskEastPanel.showCard("tcpanel");
            }
        });
        
        cancel = new JButton("Cancel");
        cancel.setPreferredSize(new Dimension(150, 50));
        buttonBar.add(cancel);
        cancel.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                tf_n.setText("");
                tf_e.setText("");
                ta_d.setText("");
                cb_day.setSelectedIndex(0);
                cb_month.setSelectedIndex(0);
                cb_year.setSelectedIndex(0);
                taskEastPanel.showCard("tcpanel");
            }
        });
    }
    
    // -------------------------------------------------------------------------
    // Helper: adds one row to the form -> label in column 0, input in column 1
    // -------------------------------------------------------------------------
    private void addRow(JPanel form, int row, JComponent label, JComponent field, int labelAnchor) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = row;                          // which row
        gbc.insets = new Insets(8, 15, 8, 15);    // spacing around each cell (top, left, bottom, right)
        
        gbc.gridx = 0;                            // column 0: the label, only as wide as it needs
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = labelAnchor;
        form.add(label, gbc);
        
        gbc.gridx = 1;                            // column 1: the input, takes all the remaining width
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        form.add(field, gbc);
    }
    
    // -------------------------------------------------------------------------
    // A panel that tells the scroll pane: "match my width to the viewport's width".
    // Without this, a wide form would be clipped on the right instead of shrinking to fit.
    // When the viewport is taller than the form, it also stretches the form to fill the height.
    // -------------------------------------------------------------------------
    private static class ScrollableForm extends JPanel implements Scrollable {
        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }
        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 16; // pixels per mouse-wheel step
        }
        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return visibleRect.height;
        }
        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }
        @Override
        public boolean getScrollableTracksViewportHeight() {
            return getParent() instanceof JViewport && getParent().getHeight() > getPreferredSize().height;
        }
    }
}


//package com.mycompany.efficitool;
//
//import java.awt.Color;
//import java.awt.Dimension;
//import java.awt.Font;
//import java.awt.Graphics;
//import java.awt.Graphics2D;
//import java.awt.RenderingHints;
//import java.awt.event.ActionEvent;
//import java.awt.event.ActionListener;
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//import java.time.LocalTime;
//import java.time.YearMonth;
//import java.util.ArrayList;
//import java.util.Comparator;
//import javax.swing.BorderFactory;
//import javax.swing.JButton;
//import javax.swing.JComboBox;
//import javax.swing.JLabel;
//import javax.swing.JOptionPane;
//import javax.swing.JPanel;
//import javax.swing.JScrollPane;
//import javax.swing.JSlider;
//import javax.swing.JTextArea;
//import javax.swing.JTextField;
//import javax.swing.event.ChangeEvent;
//import javax.swing.event.ChangeListener;
//
//public class AddTaskPanel extends JPanel implements ChangeListener {
//    
//    private JButton confirm, cancel;
//    private JLabel name, desc, est_time, deadline, setColor, red, green, blue;
//    private Font font;
//    private JTextField tf_n, tf_e, redTf, grnTf, bluTf;
//    private JTextArea ta_d;
//    private JScrollPane ScPan;
//    private JPanel setColorPan;
//    private JSlider rS, gS, bS;
//    private JComboBox<Integer> cb_month;   // Month dropdown
//    private JComboBox<Integer> cb_day;   // Day dropdown
//    private JComboBox<Integer> cb_year;  // Year dropdown
//    private User currentUser;
//    private ArrayList<User> allUsers;
//    private TaskCenterPanel taskCpanel; // Added reference
//    
//    public AddTaskPanel(TaskEastPanel taskEastPanel, User currentUser, ArrayList<User> allUsers, TaskCenterPanel taskCpanel) {
//        this.currentUser = currentUser;
//        this.allUsers = allUsers;
//        this.taskCpanel = taskCpanel;
//
//        setPreferredSize(new Dimension(450, 0));
//        Color customColor = Color.decode("#537D90");
//        setBackground(customColor);
//        Color customColor2 = Color.decode("#0B6477");
//        setBorder(BorderFactory.createLineBorder(customColor2, 2));
//        setLayout(null);
//        
//        font = new Font("Arial", Font.BOLD, 18);
//        
//        name = new JLabel("Task Name:");
//        name.setBounds(30, 50, 120, 50);
//        name.setFont(font);
//        add(name);
//        
//        tf_n = new JTextField();
//        tf_n.setBounds(190, 50, 200, 50);
//        add(tf_n);
//        
//        est_time = new JLabel("Estimate Time:");
//        est_time.setBounds(30, 110, 150, 50);
//        est_time.setFont(font);
//        add(est_time);
//        
//        tf_e = new JTextField();
//        tf_e.setBounds(190, 110, 200, 50);
//        add(tf_e);      
//        
//        desc = new JLabel("Description:");
//        desc.setBounds(30, 170, 150, 50);
//        desc.setFont(font);
//        add(desc);
//        
//        ta_d = new JTextArea();
//        ta_d.setLineWrap(true);
//        ta_d.setWrapStyleWord(true);
//        ScPan = new JScrollPane(ta_d, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
//        ScPan.setBounds(190, 170, 200, 70);
//        add(ScPan);
//        
//        deadline = new JLabel("Deadline:");
//        deadline.setBounds(30, 250, 150, 50);
//        deadline.setFont(font);
//        add(deadline);
//        
//        // Deadline Dropdowns (Month, Day, Year) fitted side-by-side
//        Integer[] days = new Integer[31];
//        for (int i = 0; i < 31; i++) {
//            days[i] = i + 1;
//        }
//        cb_day = new JComboBox<>(days);
//        cb_day.setBounds(190, 250, 50, 40);
//        add(cb_day);
//        
//        Integer[] months = new Integer[12];
//        for (int i = 0; i < 12; i++) {
//            months[i] = i + 1;
//        }
//        cb_month = new JComboBox<>(months);
//        cb_month.setBounds(250, 250, 70, 40);
//        add(cb_month);
//        
//        Integer[] years = {2026, 2027, 2028, 2029, 2030}; // Update range as needed
//        cb_year = new JComboBox<>(years);
//        cb_year.setBounds(330, 250, 55, 40);
//        add(cb_year);
//        
//        JLabel setColorLbl = new JLabel("Task Color:");
//        setColorLbl.setBounds(30, 310, 120, 50);
//        setColorLbl.setFont(font);
//        add(setColorLbl);
//        
//        setColorPan = new JPanel() {
//            @Override
//            protected void paintComponent(Graphics g) {
//                super.paintComponent(g);
//                Graphics2D g2d = (Graphics2D) g.create();
//                // Turn on anti-aliasing for smooth, non-pixelated edges
//                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
//                g2d.setColor(getBackground());
//                g2d.fillOval(0, 0, getWidth(), getHeight());
//                g2d.dispose();
//            }
//            @Override
//            public boolean isOpaque() {
//                return false; // Prevent default rectangular background painting
//            }
//        };
//        setColorPan.setBounds(190, 310, 50, 50); // Equal width and height = perfect circle
//        setColorPan.setBackground(new Color(150, 150, 150));
//        add(setColorPan);
//        
//        JLabel red = new JLabel("Red:");
//        red.setBounds(30, 390, 80, 50);
//        add(red);
//        
//        rS = new JSlider(0, 255, 150);
//        rS.setBounds(75, 390, 300, 50);
//        rS.setMinorTickSpacing(15);
//        rS.setMajorTickSpacing(51);
//        rS.setPaintTicks(true);
//        rS.setPaintLabels(true);
//        rS.setOpaque(false);
//        rS.addChangeListener(this);
//        add(rS);
//        
//        redTf = new JTextField();
//        redTf.setBounds(385, 390, 40, 40);
//        redTf.setHorizontalAlignment(JTextField.CENTER);
//        add(redTf);
//        
//        JLabel green = new JLabel("Green:");
//        green.setBounds(30, 450, 80, 50);
//        add(green);
//        
//        gS = new JSlider(0, 255, 150);
//        gS.setBounds(75, 450, 300, 50);
//        gS.setMinorTickSpacing(15);
//        gS.setMajorTickSpacing(51);
//        gS.setPaintTicks(true);
//        gS.setPaintLabels(true);
//        gS.setOpaque(false);
//        gS.addChangeListener(this);
//        add(gS);
//        
//        grnTf = new JTextField();
//        grnTf.setBounds(385, 450, 40, 40);
//        grnTf.setHorizontalAlignment(JTextField.CENTER);
//        add(grnTf);
//        
//        JLabel blue = new JLabel("Blue:");
//        blue.setBounds(30, 510, 80, 50);
//        add(blue);
//        
//        bS = new JSlider(0, 255, 150);
//        bS.setBounds(75, 510, 300, 50);
//        bS.setMinorTickSpacing(15);
//        bS.setMajorTickSpacing(51);
//        bS.setPaintTicks(true);
//        bS.setPaintLabels(true);
//        bS.setOpaque(false);
//        bS.addChangeListener(this);
//        add(bS);
//        
//        bluTf = new JTextField();
//        bluTf.setBounds(385, 510, 40, 40);
//        bluTf.setHorizontalAlignment(JTextField.CENTER);
//        add(bluTf);
//        
//        confirm = new JButton("Confirm");
//        confirm.setBounds(150, 100, 150, 50);
//        add(confirm);
//        confirm.addActionListener(new ActionListener() {
//            public void actionPerformed(ActionEvent e) {
//                try {
//                    String taskName = tf_n.getText();
//                    String taskDesc = ta_d.getText();
//                    
//                    // Directly casting to Integer since JComboBox is typed as Integer
//                    int d = (Integer) cb_day.getSelectedItem();
//                    int m = (Integer) cb_month.getSelectedItem();
//                    int y = (Integer) cb_year.getSelectedItem();
//                    
//                    // Validate if the day is valid for the selected month and year
//                    YearMonth yearMonth = YearMonth.of(y, m);
//                    if (d > yearMonth.lengthOfMonth()) {
//                        JOptionPane.showMessageDialog(null, "Error: The selected month does not have " + d + " days.");
//                        return;
//                    }
//                    
//                    int r = rS.getValue();
//                    int g = gS.getValue();
//                    int b = bS.getValue();
//                    
//                    // Parse estimated time using Integer.parseInt
//                    int time = Integer.parseInt(tf_e.getText());
//                    int dailyLimitMinutes = currentUser.getStudyTime(); // User's study limit in minutes
//                    
//                    LocalDate deadlineDate = LocalDate.of(y, m, d);
//                    LocalDate today = LocalDate.now();
//                    
//                    if (deadlineDate.isBefore(today)) {
//                        JOptionPane.showMessageDialog(null, "Error: Task deadline cannot be in the past.");
//                        return;
//                    }
//
//                    // --- INTELLIGENT SPILLOVER / LOAD-BALANCING SCHEDULING LOGIC ---
//                    // Search backwards from the deadline date to today for the first day with enough free capacity
//                    LocalDate targetDate = null;
//                    LocalDate currentDateCursor = deadlineDate;
//                    
//                    while (!currentDateCursor.isBefore(today)) {
//                        int existingMinutesForDay = 0;
//                        for (TaskObject existingTask : currentUser.getTaskObjects()) {
//                            if (existingTask.getStart() != null && existingTask.getStart().toLocalDate().equals(currentDateCursor)) {
//                                existingMinutesForDay += existingTask.getEwt();
//                            }
//                        }
//
//                        if (existingMinutesForDay + time <= dailyLimitMinutes) {
//                            targetDate = currentDateCursor; // Found a valid open day!
//                            break;
//                        }
//                        currentDateCursor = currentDateCursor.minusDays(1);
//                    }
//
//                    if (targetDate == null) {
//                        JOptionPane.showMessageDialog(null, 
//                            "Error: Cannot add task. No available study days with enough capacity found between today and deadline (" + deadlineDate + ").", 
//                            "Schedule Full", 
//                            JOptionPane.ERROR_MESSAGE);
//                        return; 
//                    }
//
//                    // Build LocalDateTime start/end using the dynamically found targetDate, keeping actual deadline (d, m, y)
//                    LocalDateTime slotStart = LocalDateTime.of(targetDate, LocalTime.of(9, 0));
//                    LocalDateTime slotEnd = slotStart.plusMinutes(time);
//            
//                    LocalDateTime currentDateTime = LocalDateTime.now();
//                    if (slotStart.isBefore(currentDateTime) || slotStart.isAfter(slotEnd)) {
//                        JOptionPane.showMessageDialog(null, "Error: Task start time cannot be in the past or after end time (Overflow).");
//                        return;
//                    }
//                    
//                    // Clean Expired Tasks from User's list
//                    currentUser.getTaskObjects().removeIf(existing -> 
//                        existing.getEnd() != null && (existing.getEnd().isBefore(currentDateTime) || existing.getEnd().isEqual(currentDateTime))
//                    );
//
//                    // Create new task object (passing slotStart, slotEnd for scheduling, and d, m, y for actual deadline)
//                    TaskObject newTask = new TaskObject(time, taskName, taskDesc, slotStart, slotEnd, d, m, y, r, g, b);
//                    currentUser.getTaskObjects().add(newTask);
//
//                    // Sort ascending by start time to handle overlap checking
//                    currentUser.getTaskObjects().sort(Comparator.comparing(TaskObject::getStart));
//
//                    // Overlap Adjustment Logic (Chaining overlapping tasks)
//                    ArrayList<TaskObject> allTasks = currentUser.getTaskObjects();
//                    for (int i = allTasks.size() - 2; i >= 0; i--) {
//                        TaskObject current = allTasks.get(i);
//                        TaskObject next = allTasks.get(i + 1);
//
//                        long durationMinutes = java.time.Duration.between(current.getStart(), current.getEnd()).toMinutes();
//                        if (current.getEnd().isAfter(next.getStart())) {
//                            current.setEnd(next.getStart());
//                            current.setStart(current.getEnd().minusMinutes(durationMinutes));
//                        }
//                    }
//
//                    // Final sort chronological (ascending start time)
//                    allTasks.sort(Comparator.comparing(TaskObject::getStart));
//
//                    DataManager.saveUsers(allUsers);
//                    
//                    // --- AUTO-UPDATE TRIGGER ---
//                    if (taskCpanel != null) {
//                        taskCpanel.refreshTasks();
//                    }
//                    
//                    // Clear fields after successful save
//                    tf_n.setText("");
//                    tf_e.setText("");
//                    ta_d.setText("");
//                    cb_day.setSelectedIndex(0);
//                    cb_month.setSelectedIndex(0);
//                    cb_year.setSelectedIndex(0);
//                    
//                } catch (Exception ex) {
//                    JOptionPane.showMessageDialog(null, "Error: Check your inputs.");
//                }
//                taskEastPanel.showCard("tcpanel");
//            }
//        });
//        
//        cancel = new JButton("Cancel");
//        cancel.setBounds(150, 200, 150, 50);
//        add(cancel);
//        cancel.addActionListener(new ActionListener() {
//            public void actionPerformed(ActionEvent e) {
//                tf_n.setText("");
//                tf_e.setText("");
//                ta_d.setText("");
//                cb_day.setSelectedIndex(0);
//                cb_month.setSelectedIndex(0);
//                cb_year.setSelectedIndex(0);
//                taskEastPanel.showCard("tcpanel");
//            }
//        });
//    }
//
//    @Override
//    public void stateChanged(ChangeEvent e) {
//        int redVal = rS.getValue();
//        int grnVal = gS.getValue();
//        int bluVal = bS.getValue();
//        
//        redTf.setText("" + redVal);
//        grnTf.setText("" + grnVal);
//        bluTf.setText("" + bluVal);
//        
//        Color previewColor = new Color(redVal, grnVal, bluVal);
//        setColorPan.setBackground(previewColor);
//    }
//}
//
///*
//package com.mycompany.efficitool;
//
//import java.awt.Color;
//import java.awt.Dimension;
//import java.awt.Font;
//import java.awt.Graphics;
//import java.awt.Graphics2D;
//import java.awt.RenderingHints;
//import java.awt.event.ActionEvent;
//import java.awt.event.ActionListener;
//import java.time.LocalDateTime;
//import java.util.ArrayList;
//import java.util.Comparator;
//import javax.swing.BorderFactory;
//import javax.swing.JButton;
//import javax.swing.JComboBox;
//import javax.swing.JLabel;
//import javax.swing.JOptionPane;
//import javax.swing.JPanel;
//import javax.swing.JScrollPane;
//import javax.swing.JSlider;
//import javax.swing.JTextArea;
//import javax.swing.JTextField;
//import javax.swing.event.ChangeEvent;
//import javax.swing.event.ChangeListener;
//
//public class AddTaskPanel extends JPanel implements ChangeListener{
//    
//    private JButton confirm, cancel;
//    private JLabel name, desc, est_time, deadline, setColor, red, green, blue;
//    private Font font;
//    private JTextField tf_n, tf_e, redTf, grnTf, bluTf;
//    private JTextArea ta_d;
//    private JScrollPane ScPan;
//    private JPanel setColorPan;
//    private JSlider rS, gS, bS;
//    private JComboBox<Integer> cb_month;   // Month dropdown
//    private JComboBox<Integer> cb_day;   // Day dropdown
//    private JComboBox<Integer> cb_year;  // Year dropdown
//    private User currentUser;
//    private ArrayList<User> allUsers;
//    private TaskCenterPanel taskCpanel; // Added reference
//    
//    public AddTaskPanel(TaskEastPanel taskEastPanel,User currentUser, ArrayList<User> allUsers, TaskCenterPanel taskCpanel)
//    {
//        setPreferredSize(new Dimension(450, 0));
//        Color customColor = Color.decode("#537D90");
//        setBackground(customColor);
//        Color customColor2 = Color.decode("#0B6477");
//        setBorder(BorderFactory.createLineBorder(customColor2, 2));
//        setLayout(null);
//        
//        font = new Font("Arial", Font.BOLD, 18);
//        
//        name = new JLabel ("Task Name:");
//        name.setBounds(30,50,120,50);
//        name.setFont(font);
//        add(name);
//        
//        tf_n = new JTextField();
//        tf_n.setBounds(190,50,200,50);
//        add(tf_n);
//        
//        est_time = new JLabel ("Estimate Time:");
//        est_time.setBounds(30,110,150,50);
//        est_time.setFont(font);
//        add(est_time);
//        
//        tf_e = new JTextField();
//        tf_e.setBounds(190,110,200,50);
//        add(tf_e);      
//        
//        desc = new JLabel ("Description:");
//        desc.setBounds(30,170,150,50);
//        desc.setFont(font);
//        add(desc);
//        
//        ta_d = new JTextArea();
//        ta_d.setLineWrap(true);
//        ta_d.setWrapStyleWord(true);
//        ta_d.setWrapStyleWord(true);
//        ScPan = new JScrollPane(ta_d, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
//        ScPan.setBounds(190,170,200,70);
//        add(ScPan);
//        
//        deadline = new JLabel ("Deadline:");
//        deadline.setBounds(30,250,150,50);
//        deadline.setFont(font);
//        add(deadline);
//        
//        // Deadline Dropdowns (Month, Day, Year) fitted side-by-side
//        Integer[] days = new Integer[31];
//        for (int i = 0; i < 31; i++) {
//            days[i] = i + 1;
//        }
//        cb_day = new JComboBox<>(days);
//        cb_day.setBounds(190, 250, 50, 40);
//        add(cb_day);
//        
//        Integer[] months = new Integer[12];
//        for (int i = 0; i < 12; i++) {
//            months[i] = i + 1;
//        }
//        cb_month = new JComboBox<>(months);
//        cb_month.setBounds(250, 250, 70, 40);
//        add(cb_month);
//        
//        Integer[] years = {2026, 2027, 2028, 2029, 2030}; // Update range as needed
//        cb_year = new JComboBox<>(years);
//        cb_year.setBounds(330, 250, 55, 40);
//        add(cb_year);
//        
//        
//        JLabel setColor = new JLabel("Task Color:");
//        setColor.setBounds(30,310,120,50);
//        setColor.setFont(font);
//        add(setColor);
//        
//        setColorPan = new JPanel(){
//            @Override
//            protected void paintComponent(Graphics g) {
//                super.paintComponent(g);
//                Graphics2D g2d = (Graphics2D) g.create();
//                // Turn on anti-aliasing for smooth, non-pixelated edges
//                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
//                g2d.setColor(getBackground());
//                g2d.fillOval(0, 0, getWidth(), getHeight());
//                g2d.dispose();
//            }
//            @Override
//            public boolean isOpaque() {
//                return false; // Prevent default rectangular background painting
//            }
//        };
//        setColorPan.setBounds(190, 310, 50, 50); // Equal width and height = perfect circle
//        setColorPan.setBackground(new Color(150,150,150));
//        add(setColorPan);
//        
//        JLabel red = new JLabel("Red:");
//        red.setBounds(30,390,80,50);
//        add(red);
//        
//        rS = new JSlider(0,255,150);
//        rS.setBounds(75,390,300,50);
//        rS.setMinorTickSpacing(15);
//        rS.setMajorTickSpacing(51);
//        rS.setPaintTicks(true);
//        rS.setPaintLabels(true);
//        rS.setOpaque(false);
//        rS.addChangeListener(this);
//        add(rS);
//        
//        redTf = new JTextField();
//        redTf.setBounds(385,390,40,40);
//        redTf.setHorizontalAlignment(JTextField.CENTER);
//        add(redTf);
//        
//        JLabel green = new JLabel("Green:");
//        green.setBounds(30,450,80,50);
//        add(green);
//        
//        gS = new JSlider(0,255,150);
//        gS.setBounds(75,450,300,50);
//        gS.setMinorTickSpacing(15);
//        gS.setMajorTickSpacing(51);
//        gS.setPaintTicks(true);
//        gS.setPaintLabels(true);
//        gS.setOpaque(false);
//        gS.addChangeListener(this);
//        add(gS);
//        
//        grnTf = new JTextField();
//        grnTf.setBounds(385,450,40,40);
//        grnTf.setHorizontalAlignment(JTextField.CENTER);
//        add(grnTf);
//        
//        JLabel blue = new JLabel("Blue:");
//        blue.setBounds(30,510,80,50);
//        add(blue);
//        
//        bS = new JSlider(0,255,150);
//        bS.setBounds(75,510,300,50);
//        bS.setMinorTickSpacing(15);
//        bS.setMajorTickSpacing(51);
//        bS.setPaintTicks(true);
//        bS.setPaintLabels(true);
//        bS.setOpaque(false);
//        bS.addChangeListener(this);
//        add(bS);
//        
//        bluTf = new JTextField();
//        bluTf.setBounds(385,510,40,40);
//        bluTf.setHorizontalAlignment(JTextField.CENTER);
//        add(bluTf);
//        
//        confirm = new JButton("Confirm");
//        confirm.setBounds(150,600,150,50);
//        add(confirm);
//        confirm.addActionListener(new ActionListener() {
//            public void actionPerformed(ActionEvent e) {
//                
//                try {
//                    String taskName = tf_n.getText();
//                    String taskDesc = ta_d.getText();
//                    
//                    // Directly casting to Integer since JComboBox is typed as Integer
//                    int d = (Integer) cb_day.getSelectedItem();
//                    int m = (Integer) cb_month.getSelectedItem();
//                    int y = (Integer) cb_year.getSelectedItem();
//                    
//                    // --- Fix: Validate if the day is valid for the selected month and year ---
//                    java.time.YearMonth yearMonth = java.time.YearMonth.of(y, m);
//                    if (d > yearMonth.lengthOfMonth()) {
//                        JOptionPane.showMessageDialog(null, "Error: The selected month does not have " + d + " days.");
//                        return;
//                    }
//                    
//                    int r = rS.getValue();
//                    int g = gS.getValue();
//                    int b = bS.getValue();
//                    
//                    // Parse estimated time using Integer.parseInt
//                    int time = Integer.parseInt(tf_e.getText());
//                    
//                    // Build LocalDateTime start from dropdowns, and end based on estimated work time
//                    LocalDateTime slotStart = LocalDateTime.of(y, m, d, 9, 0); // Default to 9:00 AM or parse from input
//                    LocalDateTime slotEnd = slotStart.plusMinutes(time);
//            
//                    LocalDateTime currentDateTime = LocalDateTime.now();
//                    // 1. Validation: Check if start time is in the past or invalid
//                    if (slotStart.isBefore(currentDateTime) || slotStart.isAfter(slotEnd)) {
//                        JOptionPane.showMessageDialog(null, "Error: Task start time cannot be in the past or after end time (Overflow).");
//                        return;
//                    }
//                    
//                    // --- 2. DAILY STUDY LIMIT VALIDATION ---
//                    java.time.LocalDate targetDate = slotStart.toLocalDate();
//                    int existingMinutesForDay = 0;
//
//                    for (TaskObject existingTask : currentUser.getTaskObjects()) {
//                        if (existingTask.getStart() != null && existingTask.getStart().toLocalDate().equals(targetDate)) {
//                            existingMinutesForDay += existingTask.getEwt();
//                        }
//                    }
//
//                    int dailyLimitMinutes = currentUser.getStudyTime(); // Convert user's study hours to minutes (e.g., 2 hours = 120 mins)
//                    int totalProposedMinutes = existingMinutesForDay + time;
//
//                    if (totalProposedMinutes > dailyLimitMinutes) {
//                        JOptionPane.showMessageDialog(null, 
//                            "Error: Cannot add task. Total study time for " + targetDate + " would be " + totalProposedMinutes + 
//                            " minutes, which exceeds your daily limit of " + currentUser.getStudyTime() + " hours (" + dailyLimitMinutes + " mins).", 
//                            "Study Limit Exceeded", 
//                            JOptionPane.ERROR_MESSAGE);
//                        return; // Stops the task from being added
//                    }
//
//                    // 2. Clean Expired Tasks from User's list
//                    currentUser.getTaskObjects().removeIf(existing -> 
//                        existing.getEnd() != null && (existing.getEnd().isBefore(currentDateTime) || existing.getEnd().isEqual(currentDateTime))
//                    );
//
//                    // 3. Create new task object
//                    TaskObject newTask = new TaskObject(time, taskName, taskDesc, slotStart, slotEnd, d, m, y, r, g, b);
//                    currentUser.getTaskObjects().add(newTask);
//
//                    // 4. Sort ascending by start time to handle overlap checking
//                    currentUser.getTaskObjects().sort(Comparator.comparing(TaskObject::getStart));
//
//                    // 5. Overlap Adjustment Logic (Chaining overlapping tasks)
//                    ArrayList<TaskObject> allTasks = currentUser.getTaskObjects();
//                    for (int i = allTasks.size() - 2; i >= 0; i--) {
//                        TaskObject current = allTasks.get(i);
//                        TaskObject next = allTasks.get(i + 1);
//
//                        long durationMinutes = java.time.Duration.between(current.getStart(), current.getEnd()).toMinutes();
//                        if (current.getEnd().isAfter(next.getStart())) {
//                            current.setEnd(next.getStart());
//                            current.setStart(current.getEnd().minusMinutes(durationMinutes));
//                        }
//                    }
//
//                    // 6. Final sort chronological (ascending start time)
//                    allTasks.sort(Comparator.comparing(TaskObject::getStart));
//
//                    DataManager.saveUsers(allUsers);
//                    
//                    // --- AUTO-UPDATE TRIGGER ---
//                    if (taskCpanel != null) {
//                        taskCpanel.refreshTasks();
//                    }
//                    
//                    // Clear fields after successful save
//                    tf_n.setText("");
//                    tf_e.setText("");
//                    ta_d.setText("");
//                    cb_day.setSelectedIndex(0);
//                    cb_month.setSelectedIndex(0);
//                    cb_year.setSelectedIndex(0);
//                    
//                    
//                    
//                } catch (Exception ex){
//                    JOptionPane.showMessageDialog(null, "Error: Check your inputs.");
//                }
//                taskEastPanel.showCard("tcpanel");
//            }
//        });
//        
//        cancel = new JButton("Cancel");
//        cancel.setBounds(150,660,150,50);
//        add(cancel);
//        cancel.addActionListener(new ActionListener() {
//            public void actionPerformed(ActionEvent e) {
//                tf_n.setText("");
//                tf_e.setText("");
//                ta_d.setText("");
//                cb_day.setSelectedIndex(0);
//                cb_month.setSelectedIndex(0);
//                cb_year.setSelectedIndex(0);
//                taskEastPanel.showCard("tcpanel");
//            }
//        });
//    }
//
//    @Override
//    public void stateChanged(ChangeEvent e) 
//    {
//        int redVal = rS.getValue();
//        int grnVal = gS.getValue();
//        int bluVal = bS.getValue();
//        
//        redTf.setText(""+redVal);
//        grnTf.setText(""+grnVal);
//        bluTf.setText(""+bluVal);
//        
//        Color previewColor = new Color(redVal, grnVal, bluVal);
//        setColorPan.setBackground(previewColor);
//    }
//}
//*/