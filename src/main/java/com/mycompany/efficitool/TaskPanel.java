package com.mycompany.efficitool;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.util.ArrayList;
import javax.swing.JPanel;

public class TaskPanel extends JPanel {

    private BorderLayout bLayout;
    private TaskWestPanel taskWpanel;
    private TaskCenterPanel taskCpanel;
    private TaskEastPanel taskEpanel;
    
    // West container and CardLayout to manage switching between TaskEastPanel and TaskWestPanel
    private JPanel westContainer;
    private CardLayout westCardLayout;
    
    private User currentUser;
    private ArrayList<User> allUsers;
    
    public void inItComponent() {
        taskWpanel = new TaskWestPanel();
        taskCpanel = new TaskCenterPanel(currentUser, allUsers, taskEpanel);
        
        // Create an independent CardLayout for TaskEastPanel's internal navigation
        CardLayout eastCardLayout = new CardLayout();
        taskEpanel = new TaskEastPanel(eastCardLayout, currentUser, allUsers, taskCpanel);
        
        // 1. Set up westContainer with CardLayout to swap the west panels
        westCardLayout = new CardLayout();
        
        // --- LAYOUT FIX ---
        // The width of the left column is no longer a fixed 450. BorderLayout.WEST asks this container
        // for its preferred width every time the window is laid out, so we answer with:
        //   35% of the TaskPanel's current width, but never below 400 px and never above 520 px.
        // (The height part of the answer is ignored by BorderLayout WEST, which stretches it to full height.)
        westContainer = new JPanel(westCardLayout) {
            @Override
            public Dimension getPreferredSize() {
                Dimension d = super.getPreferredSize();
                int panelWidth = TaskPanel.this.getWidth();
                int w = (panelWidth > 0) ? (int) (panelWidth * 0.35) : 450; // 450 only before the first layout
                w = Math.max(400, Math.min(520, w));
                return new Dimension(w, d.height);
            }
        };
        westContainer.setBackground(Color.GREEN);
        
        // 2. Add both panels to the west container
        westContainer.add(taskEpanel, "eastPanel");
        westContainer.add(taskWpanel, "westPanel");
        
        // 3. Initially show TaskEastPanel at BorderLayout.West
        westCardLayout.show(westContainer, "eastPanel");
        
        // 4. Add westContainer to BorderLayout.WEST and taskCpanel to BorderLayout.CENTER
        add(westContainer, BorderLayout.WEST);
        add(taskCpanel, BorderLayout.CENTER);
    }

    public TaskPanel(User currentUser, ArrayList<User> allUsers) {
        this.currentUser = currentUser;
        this.allUsers = allUsers;
        
        bLayout = new BorderLayout();
        bLayout.setVgap(10);
        setLayout(bLayout);
        setBackground(Color.GREEN);
        
        inItComponent(); 
    }
    
    /**
     * Switches the WEST region:
     * - showWest = true -> Hides TaskEastPanel and shows TaskWestPanel (when entering TaskWork)
     * - showWest = false -> Hides TaskWestPanel and shows TaskEastPanel (when returning to ShowTaskPanel)
     */
    public void switchToWestPanel(boolean showWest) {
        if (westCardLayout != null && westContainer != null) {
            if (showWest) {
                westCardLayout.show(westContainer, "westPanel");
            } else {
                westCardLayout.show(westContainer, "eastPanel");
            }
            revalidate();
            repaint();
        }
    }
    
    // Maintained for compatibility with existing TaskWork back action calls
    public void setEastPanelVisible(boolean visible) {
        // If east panel is visible, we show east panel (hide west). If false, show west panel.
        switchToWestPanel(!visible);
    }
    
    /**
     * Opens the "Task Insert" form in the left column.
     * Used by the dashboard's Add Task button. It does the same thing as the Add Task button
     * in the Task Control Panel: shows the "atpanel" card of TaskEastPanel.
     */
    public void openAddTaskForm() {
        if (taskEpanel != null) {
            switchToWestPanel(false);        // make sure the control / add-task column is showing (not notes + timers)
            taskEpanel.showCard("atpanel");  // show the Task Insert form
        }
    }
}


//package com.mycompany.efficitool;
//
//import java.awt.BorderLayout;
//import java.awt.CardLayout;
//import java.awt.Color;
//import java.awt.Dimension;
//import java.util.ArrayList;
//import javax.swing.JPanel;
//
//public class TaskPanel extends JPanel {
//
//    private BorderLayout bLayout;
//    private TaskWestPanel taskWpanel;
//    private TaskCenterPanel taskCpanel;
//    private TaskEastPanel taskEpanel;
//    
//    // West container and CardLayout to manage switching between TaskEastPanel and TaskWestPanel
//    private JPanel westContainer;
//    private CardLayout westCardLayout;
//    
//    private User currentUser;
//    private ArrayList<User> allUsers;
//    
//    public void inItComponent() {
//        taskWpanel = new TaskWestPanel();
//        taskCpanel = new TaskCenterPanel(currentUser, allUsers, taskEpanel);
//        
//        // Create an independent CardLayout for TaskEastPanel's internal navigation
//        CardLayout eastCardLayout = new CardLayout();
//        taskEpanel = new TaskEastPanel(eastCardLayout, currentUser, allUsers, taskCpanel);
//        
//        // 1. Set up westContainer with CardLayout to swap the west panels
//        westCardLayout = new CardLayout();
//        
//        // --- LAYOUT FIX ---
//        // The width of the left column is no longer a fixed 450. BorderLayout.WEST asks this container
//        // for its preferred width every time the window is laid out, so we answer with:
//        //   35% of the TaskPanel's current width, but never below 400 px and never above 520 px.
//        // (The height part of the answer is ignored by BorderLayout WEST, which stretches it to full height.)
//        westContainer = new JPanel(westCardLayout) {
//            @Override
//            public Dimension getPreferredSize() {
//                Dimension d = super.getPreferredSize();
//                int panelWidth = TaskPanel.this.getWidth();
//                int w = (panelWidth > 0) ? (int) (panelWidth * 0.35) : 450; // 450 only before the first layout
//                w = Math.max(400, Math.min(520, w));
//                return new Dimension(w, d.height);
//            }
//        };
//        westContainer.setBackground(Color.GREEN);
//        
//        // 2. Add both panels to the west container
//        westContainer.add(taskEpanel, "eastPanel");
//        westContainer.add(taskWpanel, "westPanel");
//        
//        // 3. Initially show TaskEastPanel at BorderLayout.West
//        westCardLayout.show(westContainer, "eastPanel");
//        
//        // 4. Add westContainer to BorderLayout.WEST and taskCpanel to BorderLayout.CENTER
//        add(westContainer, BorderLayout.WEST);
//        add(taskCpanel, BorderLayout.CENTER);
//    }
//
//    public TaskPanel(User currentUser, ArrayList<User> allUsers) {
//        this.currentUser = currentUser;
//        this.allUsers = allUsers;
//        
//        bLayout = new BorderLayout();
//        bLayout.setVgap(10);
//        setLayout(bLayout);
//        setBackground(Color.GREEN);
//        
//        inItComponent(); 
//    }
//    
//    /**
//     * Switches the WEST region:
//     * - showWest = true -> Hides TaskEastPanel and shows TaskWestPanel (when entering TaskWork)
//     * - showWest = false -> Hides TaskWestPanel and shows TaskEastPanel (when returning to ShowTaskPanel)
//     */
//    public void switchToWestPanel(boolean showWest) {
//        if (westCardLayout != null && westContainer != null) {
//            if (showWest) {
//                westCardLayout.show(westContainer, "westPanel");
//            } else {
//                westCardLayout.show(westContainer, "eastPanel");
//            }
//            revalidate();
//            repaint();
//        }
//    }
//    
//    // Maintained for compatibility with existing TaskWork back action calls
//    public void setEastPanelVisible(boolean visible) {
//        // If east panel is visible, we show east panel (hide west). If false, show west panel.
//        switchToWestPanel(!visible);
//    }
//}
//
//
