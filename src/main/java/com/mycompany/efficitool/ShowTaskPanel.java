package com.mycompany.efficitool;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class ShowTaskPanel extends JPanel{

    private BorderLayout bLayout;
    private BoxLayout boxLayout;
    private JPanel SearchBar, TaskShow, TaskObj, TaskColor;
    private JButton search, refresh, go, del;
    private JTextField searchField;
    private JScrollPane jsp;
    private JLabel name;
    private JRadioButton rb;
    private User currentUser;
    private ArrayList<User> allUsers;
    private TaskCenterPanel taskCenterPanel;
    private TaskEastPanel taskEpanel;
    
    // --- ACTIVE / COMPLETED TABS ---
    private JButton activeTab, completedTab;
    private boolean showCompleted = false; // false = the Active list is shown, true = the Completed list is shown
    
    public ShowTaskPanel(User currentUser, ArrayList<User> allUsers, TaskCenterPanel taskCenterPanel, TaskEastPanel taskEpanel) 
    {
        Color bgColor = Color.decode("#005CFF");
        Color borderColor1 = Color.decode("#9EDDFF");
        Color border = Color.decode("#26648E");
        
        this.currentUser = currentUser;
        this.allUsers = allUsers;
        this.taskCenterPanel = taskCenterPanel;
        this.taskEpanel = taskEpanel;
        
        bLayout = new BorderLayout();
        setLayout(bLayout); 

        SearchBar = new JPanel();
        SearchBar.setLayout(new BoxLayout(SearchBar, BoxLayout.X_AXIS));
        SearchBar.setBackground(Color.BLUE);
        SearchBar.setPreferredSize(new Dimension(0, 50));
        SearchBar.setBorder(BorderFactory.createLineBorder(borderColor1, 2));
        
        searchField = new JTextField();
        searchField.setSize(new Dimension(0, 50));
        SearchBar.add(searchField);
        
        // --- LIVE SEARCH ---
        // A DocumentListener is called by Swing EVERY time the text in the box changes
        // (typing, deleting, pasting, cutting, clearing...). On each change we just redraw the list,
        // and refreshTasks() skips the tasks whose name doesn't contain the search text.
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                refreshTasks();
            }
            @Override
            public void removeUpdate(DocumentEvent e) {
                refreshTasks();
            }
            @Override
            public void changedUpdate(DocumentEvent e) {
                refreshTasks();
            }
        });
        
        search = new JButton("🔍");
        //search.setSize(40,40);
        // Constrain button size so BoxLayout doesn't stretch it awkwardly
        search.setPreferredSize(new Dimension(50,50));
        search.setMaximumSize(new Dimension(50,50));
        // The search is already live, so this button just applies the current text again
        // and puts the cursor back in the search box.
        search.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                refreshTasks();
                searchField.requestFocusInWindow();
            }
        });
        SearchBar.add(search);
        
        refresh = new JButton("🔄");
        refresh.setPreferredSize(new Dimension(50,50));
        refresh.setMaximumSize(new Dimension(50,50));
        // The refresh button clears the search box. Clearing the text triggers the DocumentListener above,
        // which redraws the full list. If the box is already empty no text change happens, so redraw directly.
        refresh.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (searchField.getText().isEmpty()) {
                    refreshTasks();
                } else {
                    searchField.setText("");
                }
                searchField.requestFocusInWindow();
            }
        });
        SearchBar.add(refresh);
        
        // --- ACTIVE / COMPLETED TAB BAR (directly under the search bar) ---
        // GridLayout(1, 2): two equal-width buttons that always share the full width
        activeTab = new JButton("Active");
        completedTab = new JButton("Completed");
        activeTab.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                setShowCompleted(false);
            }
        });
        completedTab.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                setShowCompleted(true);
            }
        });
        
        JPanel tabBar = new JPanel(new GridLayout(1, 2, 0, 0));
        tabBar.setBackground(Color.BLUE);
        tabBar.setPreferredSize(new Dimension(0, 38));
        tabBar.add(activeTab);
        tabBar.add(completedTab);
        updateTabStyles();
        
        // The NORTH area now holds two rows: the search bar on top, the tab bar under it
        JPanel topArea = new JPanel(new BorderLayout());
        topArea.add(SearchBar, BorderLayout.NORTH);
        topArea.add(tabBar, BorderLayout.SOUTH);
        
        TaskShow = new JPanel();
        TaskShow.setBackground(bgColor);
        TaskShow.setLayout(new BoxLayout(TaskShow, BoxLayout.Y_AXIS));
        
        // Adds space on the top, left, bottom, and right of the entire task list container
        // Format: BorderFactory.createEmptyBorder(top, left, bottom, right)
        TaskShow.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        
        TaskShow.add(Box.createVerticalStrut(10));
        jsp = new JScrollPane(TaskShow, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        // INCREASES MOUSE SCROLLER SPEED:
        jsp.getVerticalScrollBar().setUnitIncrement(25);
        jsp.setBorder(BorderFactory.createLineBorder(border, 2));
        // Populate tasks initially upon creation
        refreshTasks();
        add(topArea, BorderLayout.NORTH);
        add(jsp, BorderLayout.CENTER);
    }
    
    // Switches between the Active list and the Completed list, then redraws.
    // (The search text is kept, so you can search inside either list.)
    private void setShowCompleted(boolean completed) {
        showCompleted = completed;
        updateTabStyles();
        refreshTasks();
    }
    
    // Highlights the tab of the list that is currently shown
    private void updateTabStyles() {
        styleTab(activeTab, !showCompleted);
        styleTab(completedTab, showCompleted);
    }
    
    private void styleTab(JButton tab, boolean selected) {
        tab.setBackground(selected ? Color.decode("#BFE7FF") : Color.decode("#4EA6FF")); // selected = light, other = darker
        tab.setForeground(Color.decode("#101A2C"));
        tab.setFont(new Font("Helvetica", selected ? Font.BOLD : Font.PLAIN, 15));
        tab.setFocusPainted(false);
    }
    
    // "Dec 5" for this year, "Dec 5, 2025" for other years, "" if there is no date (tasks completed before dates existed)
    private String formatCompletionDate(LocalDate date) {
        if (date == null) {
            return "";
        }
        String pattern = (date.getYear() == LocalDate.now().getYear()) ? "MMM d" : "MMM d, yyyy";
        return date.format(DateTimeFormatter.ofPattern(pattern, Locale.US));
    }
    
    // A centered white message line inside the list area
    private void addCenteredMessage(String text) {
        JLabel message = new JLabel(text);
        message.setFont(new Font("Helvetica", Font.BOLD, 18));
        message.setForeground(Color.WHITE);
        message.setAlignmentX(Component.CENTER_ALIGNMENT);
        TaskShow.add(message);
    }
    
    // --- AUTOMATIC COMPLETION WHEN THE DEADLINE HAS PASSED ---
    // A task counts as overdue once its deadline DAY is over (deadline date is before today).
    // Every overdue task is moved from the Active list to the Completed list, and its completion date
    // becomes its deadline date. Overdue tasks look exactly like tasks the user finished.
    // Returns true if anything was moved (the data is saved in that case).
    private boolean completeOverdueTasks() {
        if (currentUser == null) {
            return false;
        }
        
        LocalDate today = LocalDate.now();
        ArrayList<TaskObject> activeTasks = currentUser.getTaskObjects();
        
        // First collect the overdue tasks (we must not remove from the list while looping over it)
        ArrayList<TaskObject> overdue = new ArrayList<>();
        for (TaskObject t : activeTasks) {
            LocalDate deadline = t.getDeadlineDate(); // null if the stored deadline numbers are not a valid date
            if (deadline != null && deadline.isBefore(today)) {
                overdue.add(t);
            }
        }
        
        if (overdue.isEmpty()) {
            return false;
        }
        
        // Then move them
        for (TaskObject t : overdue) {
            activeTasks.remove(t);                       // removes this exact task object
            t.setRemainingSeconds(0);
            t.setCompletionDate(t.getDeadlineDate());    // completion date = the deadline date
            currentUser.getCompleteTasks().add(t);
        }
        
        DataManager.saveUsers(allUsers);
        return true;
    }
        
    // PUBLIC METHOD TO REFRESH THE TASK LIST UI INSTANTLY
    public void refreshTasks() {
        // Before drawing anything, move every task whose deadline has passed to the Completed list.
        // This runs when the app opens (this panel is built at login), whenever the list is shown again,
        // and on every redraw. When there is nothing to move it does nothing.
        completeOverdueTasks();
        
        TaskShow.removeAll();
        TaskShow.add(Box.createVerticalStrut(10));
        
        Color floatColor = Color.decode("#4EA6FF");
        Color completedRowColor = Color.decode("#78AEDB"); // slightly muted blue for completed rows
        Color buttonColor = Color.decode("#BFE7FF");
        
        // The current search text, lowercase, without spaces at the ends. Empty = show every task.
        String query = (searchField != null) ? searchField.getText().trim().toLowerCase(Locale.ROOT) : "";
        int shownCount = 0; // how many rows were actually drawn
        
        // Which list are we drawing right now? (fixed for this whole redraw)
        final boolean completedView = showCompleted;
        
        if (currentUser != null) {
            ArrayList<TaskObject> tasks;
            if (completedView) {
                // A COPY of the completed list, newest completion date first (tasks without a date go last).
                // Reversing first means that, among tasks with the same date, the one completed most recently is on top.
                // (Deleting still works on the real list, because the rows hold the real task objects.)
                tasks = new ArrayList<>(currentUser.getCompleteTasks());
                Collections.reverse(tasks);
                tasks.sort(Comparator.comparing(TaskObject::getCompletionDate, Comparator.nullsLast(Comparator.<LocalDate>reverseOrder())));
            } else {
                tasks = currentUser.getTaskObjects();
            }
        
            if (tasks != null && !tasks.isEmpty()) {
                for (TaskObject task : tasks) {
                    
                    // --- SEARCH FILTER ---
                    // Skip this task (draw no row for it) if the search text is not found anywhere in its name.
                    // This only affects what is DRAWN. The task itself stays in the user's list untouched.
                    if (!query.isEmpty()) {
                        String taskName = (task.getName() != null) ? task.getName().toLowerCase(Locale.ROOT) : "";
                        if (!taskName.contains(query)) {
                            continue;
                        }
                    }
                    
                    Color borderColor2 = Color.decode("#101A2C");
                    Font font = new Font("Helvetica", Font.BOLD, 16);
                    
                    TaskObj = new JPanel();
                    TaskObj.setBackground(completedView ? completedRowColor : floatColor);
                    TaskObj.setLayout(new BoxLayout(TaskObj, BoxLayout.X_AXIS));
                    TaskObj.setBorder(BorderFactory.createLineBorder(borderColor2, 2));
            
                    TaskObj.setPreferredSize(new Dimension(0, 50));
                    TaskObj.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
            
                    TaskObj.add(Box.createHorizontalStrut(10));
                    
                    del = new JButton("🗑");
                    del.setPreferredSize(new Dimension(50, 40));
                    del.setMaximumSize(new Dimension(50, 40));
                    del.setBackground(buttonColor);
                    del.setEnabled(false);
                    del.setVisible(false);
                    
                    // Local JRadioButton declaration
                    JRadioButton rb = null;
                    if(currentUser.getTask_del_status() == true)
                    {
                        rb = new JRadioButton();
                        rb.setPreferredSize(new Dimension(20, 15));
                        rb.setMaximumSize(new Dimension(20, 15));
                        rb.setBackground(completedView ? completedRowColor : floatColor);
                        TaskObj.add(rb);
                        TaskObj.add(Box.createHorizontalStrut(5));
                        del.setVisible(true);
                    }                   
                    
                    
                    TaskColor = new JPanel()
                    {
                    @Override
                    protected void paintComponent(Graphics g) 
                    {
                        super.paintComponent(g);
                        Graphics2D g2d = (Graphics2D) g.create();
                        // Turn on anti-aliasing for smooth, non-pixelated edges
                        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2d.setColor(getBackground());
                        g2d.fillOval(0, 0, getWidth(), getHeight());
                        g2d.dispose();
                    }
                    @Override
                    public boolean isOpaque() 
                    {
                        return false; // Prevent default rectangular background painting
                    }
                    };
                    // --- FIXED SIZING FOR BOXLAYOUT ---
                    TaskColor.setPreferredSize(new Dimension(25, 25));
                    TaskColor.setMinimumSize(new Dimension(25, 25));
                    TaskColor.setMaximumSize(new Dimension(25, 25));
                    Color TaColor = new Color(task.getR(), task.getG(), task.getB());
                    TaskColor.setBackground(TaColor);
                    TaskObj.add(TaskColor);
                    
                    TaskObj.add(Box.createHorizontalStrut(12)); // 12 pixels of spacing
                    
                    name = new JLabel(task.getName()); 
                    name.setForeground(borderColor2); // Make text stand out clearly
                    name.setFont(font);
                    name.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
                    TaskObj.add(name);
                    
                    if (completedView) {
                        // COMPLETED ROW: read-only. No play button; a small completion date instead.
                        // The label has a fixed width (120px, text aligned to the right) so the date is never cut off.
                        JLabel dateLabel = new JLabel(formatCompletionDate(task.getCompletionDate()), SwingConstants.RIGHT);
                        dateLabel.setFont(new Font("Helvetica", Font.PLAIN, 13));
                        dateLabel.setForeground(borderColor2);
                        Dimension dateSize = new Dimension(120, 30);
                        dateLabel.setPreferredSize(dateSize);
                        dateLabel.setMinimumSize(dateSize);
                        dateLabel.setMaximumSize(dateSize);
                        TaskObj.add(dateLabel);
                        
                        TaskObj.add(Box.createHorizontalStrut(10));
                        TaskObj.add(del); // only visible in delete mode, same as in the Active list
                        TaskObj.add(Box.createHorizontalStrut(10));
                    } else {
                        // ACTIVE ROW (unchanged): delete button (delete mode only) + play button
                        TaskObj.add(del);
                        
                        TaskObj.add(Box.createHorizontalStrut(5));
                        
                        go = new JButton("▶");
                        go.setPreferredSize(new Dimension(50, 40));
                        go.setMaximumSize(new Dimension(50, 40));
                        go.setBackground(buttonColor);
                        TaskObj.add(go);
                        
                        //🗑️
                        
                        TaskObj.add(Box.createHorizontalStrut(10));
                    }
            
                    TaskShow.add(TaskObj);
                    TaskShow.add(Box.createVerticalStrut(10));
                    shownCount++;
                    
                    // WHEN ▶️ IS CLICKED, SWITCH TO TASK DETAIL VIEW FOR THIS TASK
                    // FIX: Use lambda and ShowTaskPanel.this to correctly find TaskPanel ancestor
                    // (Only for Active rows. Completed rows have no play button.)
                    if (!completedView) {
                        go.addActionListener(e -> {
                            taskCenterPanel.showTaskDetail(task);
                            TaskPanel parentTaskPanel = (TaskPanel) SwingUtilities.getAncestorOfClass(TaskPanel.class, ShowTaskPanel.this);
                            if (parentTaskPanel != null) {
                                parentTaskPanel.switchToWestPanel(true); // Shows TaskWestPanel, hides TaskEastPanel
                            }
                        });
                    }
                    
                    if(rb!=null)
                    {
                       final JRadioButton targetRb = rb;
                       final JButton targetDel = del;
                        targetRb.addActionListener(new ActionListener() {
                            public void actionPerformed(ActionEvent e) {
                                if (targetRb.isSelected()) 
                                {
                                    targetDel.setEnabled(true);
                                } else 
                                {
                                    targetDel.setEnabled(false);
                                }
                            }
                        });
                    } 
                    
                    final TaskObject targetTask = task; // Capture the specific task for this iteration
                    del.addActionListener(new ActionListener(){
                        public void actionPerformed(ActionEvent e){
                            int confirmation = JOptionPane.showConfirmDialog(null, "Are you Sure?" , "Confirmation", JOptionPane.YES_NO_OPTION);
                            if(confirmation == JOptionPane.YES_OPTION)
                            {
                                if (completedView) {
                                    // DELETING A COMPLETED TASK: remove exactly this task object from the completed list and save
                                    currentUser.getCompleteTasks().remove(targetTask);
                                    DataManager.saveUsers(ShowTaskPanel.this.allUsers);
                                } else {
                                    // DELETING AN ACTIVE TASK (unchanged)
                                    // 1. Remove from active memory by matching task name
                                    currentUser.getTaskObjects().removeIf(t -> t.getName().equals(targetTask.getName()));
                                
                                    // 2. Save the updated list using DataManager and allUsers 
                                    // (Make sure 'allUsers' is accessible in ShowTaskPanel, or fetch it via DataManager.loadUsers())
                                    ArrayList<User> allUsers = DataManager.loadUsers();
                                    if (allUsers != null) {
                                        for (User u : allUsers) {
                                            if (u.getUsername().equals(currentUser.getUsername())) {
                                                // Match by name so it works even with freshly loaded file objects
                                                u.getTaskObjects().removeIf(t -> t.getName().equals(targetTask.getName()));
                                                break;
                                            }
                                        }
                                        DataManager.saveUsers(allUsers);
                                    }
                                }
        
                                // 3. Immediately refresh the UI to make the deleted task disappear
                                refreshTasks();
                            }
                            else
                            {
                                
                            }
                        }
                    });
                }
                
                // If the user is searching and nothing matched, say so instead of leaving an empty blue area
                if (shownCount == 0 && !query.isEmpty()) {
                    addCenteredMessage("No tasks found");
                }
            }
            else if (completedView) {
                // The Completed list is empty: friendly message instead of a blank area
                addCenteredMessage("No completed tasks yet");
            }
        }
        
        TaskShow.revalidate();
        TaskShow.repaint();
    }
       
}