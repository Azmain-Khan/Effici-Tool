package com.mycompany.efficitool;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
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
        add(SearchBar, BorderLayout.NORTH);
        add(jsp, BorderLayout.CENTER);
    }
        
    // PUBLIC METHOD TO REFRESH THE TASK LIST UI INSTANTLY
    public void refreshTasks() {
        TaskShow.removeAll();
        TaskShow.add(Box.createVerticalStrut(10));
        
        Color floatColor = Color.decode("#4EA6FF");
        Color buttonColor = Color.decode("#BFE7FF");
        
        // The current search text, lowercase, without spaces at the ends. Empty = show every task.
        String query = (searchField != null) ? searchField.getText().trim().toLowerCase(Locale.ROOT) : "";
        int shownCount = 0; // how many rows were actually drawn
        
        if (currentUser != null) {
            ArrayList<TaskObject> tasks = currentUser.getTaskObjects();
        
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
                    TaskObj.setBackground(floatColor);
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
                        rb.setBackground(floatColor);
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
                    
                    TaskObj.add(del);
                    
                    TaskObj.add(Box.createHorizontalStrut(5));
                    
                    go = new JButton("▶");
                    go.setPreferredSize(new Dimension(50, 40));
                    go.setMaximumSize(new Dimension(50, 40));
                    go.setBackground(buttonColor);
                    TaskObj.add(go);
                    
                    //🗑️
                    
                    TaskObj.add(Box.createHorizontalStrut(10));
            
                    TaskShow.add(TaskObj);
                    TaskShow.add(Box.createVerticalStrut(10));
                    shownCount++;
                    
                    // WHEN ▶️ IS CLICKED, SWITCH TO TASK DETAIL VIEW FOR THIS TASK
                    // FIX: Use lambda and ShowTaskPanel.this to correctly find TaskPanel ancestor
                    go.addActionListener(e -> {
                        taskCenterPanel.showTaskDetail(task);
                        TaskPanel parentTaskPanel = (TaskPanel) SwingUtilities.getAncestorOfClass(TaskPanel.class, ShowTaskPanel.this);
                        if (parentTaskPanel != null) {
                            parentTaskPanel.switchToWestPanel(true); // Shows TaskWestPanel, hides TaskEastPanel
                        }
                    });
                    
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
                    JLabel noResults = new JLabel("No tasks found");
                    noResults.setFont(new Font("Helvetica", Font.BOLD, 18));
                    noResults.setForeground(Color.WHITE);
                    noResults.setAlignmentX(Component.CENTER_ALIGNMENT);
                    TaskShow.add(noResults);
                }
            }
        }
        
        TaskShow.revalidate();
        TaskShow.repaint();
    }
       
}


//package com.mycompany.efficitool;
//
//import java.awt.BorderLayout;
//import java.awt.Color;
//import java.awt.Dimension;
//import java.awt.Font;
//import java.awt.Graphics;
//import java.awt.Graphics2D;
//import java.awt.RenderingHints;
//import java.awt.event.ActionEvent;
//import java.awt.event.ActionListener;
//import java.util.ArrayList;
//import javax.swing.BorderFactory;
//import javax.swing.Box;
//import javax.swing.BoxLayout;
//import javax.swing.JButton;
//import javax.swing.JLabel;
//import javax.swing.JOptionPane;
//import javax.swing.JPanel;
//import javax.swing.JRadioButton;
//import javax.swing.JScrollPane;
//import javax.swing.JTextField;
//import javax.swing.SwingUtilities;
//
//public class ShowTaskPanel extends JPanel{
//
//    private BorderLayout bLayout;
//    private BoxLayout boxLayout;
//    private JPanel SearchBar, TaskShow, TaskObj, TaskColor;
//    private JButton search, refresh, go, del;
//    private JTextField searchField;
//    private JScrollPane jsp;
//    private JLabel name;
//    private JRadioButton rb;
//    private User currentUser;
//    private ArrayList<User> allUsers;
//    private TaskCenterPanel taskCenterPanel;
//    private TaskEastPanel taskEpanel;
//    
//    public ShowTaskPanel(User currentUser, ArrayList<User> allUsers, TaskCenterPanel taskCenterPanel, TaskEastPanel taskEpanel) 
//    {
//        Color bgColor = Color.decode("#005CFF");
//        Color borderColor1 = Color.decode("#9EDDFF");
//        Color border = Color.decode("#26648E");
//        
//        this.currentUser = currentUser;
//        this.allUsers = allUsers;
//        this.taskCenterPanel = taskCenterPanel;
//        this.taskEpanel = taskEpanel;
//        
//        bLayout = new BorderLayout();
//        setLayout(bLayout); 
//
//        SearchBar = new JPanel();
//        SearchBar.setLayout(new BoxLayout(SearchBar, BoxLayout.X_AXIS));
//        SearchBar.setBackground(Color.BLUE);
//        SearchBar.setPreferredSize(new Dimension(0, 50));
//        SearchBar.setBorder(BorderFactory.createLineBorder(borderColor1, 2));
//        
//        searchField = new JTextField();
//        searchField.setSize(new Dimension(0, 50));
//        SearchBar.add(searchField);
//        
//        search = new JButton("🔍");
//        //search.setSize(40,40);
//        // Constrain button size so BoxLayout doesn't stretch it awkwardly
//        search.setPreferredSize(new Dimension(50,50));
//        search.setMaximumSize(new Dimension(50,50));
//        SearchBar.add(search);
//        
//        refresh = new JButton("🔄");
//        refresh.setPreferredSize(new Dimension(50,50));
//        refresh.setMaximumSize(new Dimension(50,50));
//        SearchBar.add(refresh);
//        
//        TaskShow = new JPanel();
//        TaskShow.setBackground(bgColor);
//        TaskShow.setLayout(new BoxLayout(TaskShow, BoxLayout.Y_AXIS));
//        
//        // Adds space on the top, left, bottom, and right of the entire task list container
//        // Format: BorderFactory.createEmptyBorder(top, left, bottom, right)
//        TaskShow.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
//        
//        TaskShow.add(Box.createVerticalStrut(10));
//        jsp = new JScrollPane(TaskShow, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
//        // INCREASES MOUSE SCROLLER SPEED:
//        jsp.getVerticalScrollBar().setUnitIncrement(25);
//        jsp.setBorder(BorderFactory.createLineBorder(border, 2));
//        // Populate tasks initially upon creation
//        refreshTasks();
//        add(SearchBar, BorderLayout.NORTH);
//        add(jsp, BorderLayout.CENTER);
//    }
//        
//    // PUBLIC METHOD TO REFRESH THE TASK LIST UI INSTANTLY
//    public void refreshTasks() {
//        TaskShow.removeAll();
//        TaskShow.add(Box.createVerticalStrut(10));
//        
//        Color floatColor = Color.decode("#4EA6FF");
//        Color buttonColor = Color.decode("#BFE7FF");
//        
//        if (currentUser != null) {
//            ArrayList<TaskObject> tasks = currentUser.getTaskObjects();
//        
//            if (tasks != null && !tasks.isEmpty()) {
//                for (TaskObject task : tasks) {
//                    
//                    Color borderColor2 = Color.decode("#101A2C");
//                    Font font = new Font("Helvetica", Font.BOLD, 16);
//                    
//                    TaskObj = new JPanel();
//                    TaskObj.setBackground(floatColor);
//                    TaskObj.setLayout(new BoxLayout(TaskObj, BoxLayout.X_AXIS));
//                    TaskObj.setBorder(BorderFactory.createLineBorder(borderColor2, 2));
//            
//                    TaskObj.setPreferredSize(new Dimension(0, 50));
//                    TaskObj.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
//            
//                    TaskObj.add(Box.createHorizontalStrut(10));
//                    
//                    del = new JButton("🗑");
//                    del.setPreferredSize(new Dimension(50, 40));
//                    del.setMaximumSize(new Dimension(50, 40));
//                    del.setBackground(buttonColor);
//                    del.setEnabled(false);
//                    del.setVisible(false);
//                    
//                    // Local JRadioButton declaration
//                    JRadioButton rb = null;
//                    if(currentUser.getTask_del_status() == true)
//                    {
//                        rb = new JRadioButton();
//                        rb.setPreferredSize(new Dimension(20, 15));
//                        rb.setMaximumSize(new Dimension(20, 15));
//                        rb.setBackground(floatColor);
//                        TaskObj.add(rb);
//                        TaskObj.add(Box.createHorizontalStrut(5));
//                        del.setVisible(true);
//                    }                   
//                    
//                    
//                    TaskColor = new JPanel()
//                    {
//                    @Override
//                    protected void paintComponent(Graphics g) 
//                    {
//                        super.paintComponent(g);
//                        Graphics2D g2d = (Graphics2D) g.create();
//                        // Turn on anti-aliasing for smooth, non-pixelated edges
//                        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
//                        g2d.setColor(getBackground());
//                        g2d.fillOval(0, 0, getWidth(), getHeight());
//                        g2d.dispose();
//                    }
//                    @Override
//                    public boolean isOpaque() 
//                    {
//                        return false; // Prevent default rectangular background painting
//                    }
//                    };
//                    // --- FIXED SIZING FOR BOXLAYOUT ---
//                    TaskColor.setPreferredSize(new Dimension(25, 25));
//                    TaskColor.setMinimumSize(new Dimension(25, 25));
//                    TaskColor.setMaximumSize(new Dimension(25, 25));
//                    Color TaColor = new Color(task.getR(), task.getG(), task.getB());
//                    TaskColor.setBackground(TaColor);
//                    TaskObj.add(TaskColor);
//                    
//                    TaskObj.add(Box.createHorizontalStrut(12)); // 12 pixels of spacing
//                    
//                    name = new JLabel(task.getName()); 
//                    name.setForeground(borderColor2); // Make text stand out clearly
//                    name.setFont(font);
//                    name.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
//                    TaskObj.add(name);
//                    
//                    TaskObj.add(del);
//                    
//                    TaskObj.add(Box.createHorizontalStrut(5));
//                    
//                    go = new JButton("▶");
//                    go.setPreferredSize(new Dimension(50, 40));
//                    go.setMaximumSize(new Dimension(50, 40));
//                    go.setBackground(buttonColor);
//                    TaskObj.add(go);
//                    
//                    //🗑️
//                    
//                    TaskObj.add(Box.createHorizontalStrut(10));
//            
//                    TaskShow.add(TaskObj);
//                    TaskShow.add(Box.createVerticalStrut(10));
//                    
//                    // WHEN ▶️ IS CLICKED, SWITCH TO TASK DETAIL VIEW FOR THIS TASK
//                    // FIX: Use lambda and ShowTaskPanel.this to correctly find TaskPanel ancestor
//                    go.addActionListener(e -> {
//                        taskCenterPanel.showTaskDetail(task);
//                        TaskPanel parentTaskPanel = (TaskPanel) SwingUtilities.getAncestorOfClass(TaskPanel.class, ShowTaskPanel.this);
//                        if (parentTaskPanel != null) {
//                            parentTaskPanel.switchToWestPanel(true); // Shows TaskWestPanel, hides TaskEastPanel
//                        }
//                    });
//                    
//                    if(rb!=null)
//                    {
//                       final JRadioButton targetRb = rb;
//                       final JButton targetDel = del;
//                        targetRb.addActionListener(new ActionListener() {
//                            public void actionPerformed(ActionEvent e) {
//                                if (targetRb.isSelected()) 
//                                {
//                                    targetDel.setEnabled(true);
//                                } else 
//                                {
//                                    targetDel.setEnabled(false);
//                                }
//                            }
//                        });
//                    } 
//                    
//                    final TaskObject targetTask = task; // Capture the specific task for this iteration
//                    del.addActionListener(new ActionListener(){
//                        public void actionPerformed(ActionEvent e){
//                            int confirmation = JOptionPane.showConfirmDialog(null, "Are you Sure?" , "Confirmation", JOptionPane.YES_NO_OPTION);
//                            if(confirmation == JOptionPane.YES_OPTION)
//                            {
//                                // 1. Remove from active memory by matching task name
//                                currentUser.getTaskObjects().removeIf(t -> t.getName().equals(targetTask.getName()));
//                            
//                                // 2. Save the updated list using DataManager and allUsers 
//                                // (Make sure 'allUsers' is accessible in ShowTaskPanel, or fetch it via DataManager.loadUsers())
//                                ArrayList<User> allUsers = DataManager.loadUsers();
//                                if (allUsers != null) {
//                                    for (User u : allUsers) {
//                                        if (u.getUsername().equals(currentUser.getUsername())) {
//                                            // Match by name so it works even with freshly loaded file objects
//                                            u.getTaskObjects().removeIf(t -> t.getName().equals(targetTask.getName()));
//                                            break;
//                                        }
//                                    }
//                                    DataManager.saveUsers(allUsers);
//                                }
//        
//                                // 3. Immediately refresh the UI to make the deleted task disappear
//                                refreshTasks();
//                            }
//                            else
//                            {
//                                
//                            }
//                        }
//                    });
//                }
//            }
//        }
//        
//        TaskShow.revalidate();
//        TaskShow.repaint();
//    }
//       
//}
