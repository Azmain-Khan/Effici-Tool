package com.mycompany.efficitool;


import java.awt.CardLayout;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.util.ArrayList;

public class MainCenterPanel extends JPanel {
    
    private CardLayout cardLayout;
    private TaskPanel taskPanel;
    private DashPanel dashPanel;
    private User currentUser;
    private ArrayList<User> allUsers;
    
    public MainCenterPanel(CardLayout cardLayout, User currentUser, ArrayList<User> allUsers) {
        this.cardLayout = cardLayout;
        this.currentUser = currentUser;
        this.allUsers = allUsers;
        
        setPreferredSize(new Dimension(200, 900));
        setLayout(cardLayout);
        Color customColor1 = Color.decode("#97D7FF");
        Color customColor2 = Color.decode("#FFEFC4");
        setBackground(Color.RED);
        
        // taskPanel is created first because the dashboard's Add Task button needs it
        taskPanel = new TaskPanel(currentUser, allUsers);
        
        // The dashboard gets the user (for the greeting and today's plan) and an action for its Add Task button:
        // open the usual "Task Insert" form, then switch to the task screen.
        dashPanel = new DashPanel(currentUser, () -> {
            taskPanel.openAddTaskForm();
            showCard("taskPanel");
        });
        
        // Same order as before: the dashboard is the first card, so it is the one shown after login
        add(dashPanel, "dashPanel");
        add(taskPanel,"taskPanel");
    }
    
    // Helper method to let ToolMenuPanel switch cards safely
    public void showCard(String cardName) 
    {
        // Every time the dashboard is about to be shown (Home button), recalculate its numbers
        if ("dashPanel".equals(cardName)) {
            dashPanel.refresh();
        }
        cardLayout.show(this, cardName);
    }
}


//package com.mycompany.efficitool;
//
//
//import java.awt.CardLayout;
//import javax.swing.JPanel;
//import java.awt.Color;
//import java.awt.Dimension;
//import java.util.ArrayList;
//
//public class MainCenterPanel extends JPanel {
//    
//    private CardLayout cardLayout;
//    private TaskPanel taskPanel;
//    private DashPanel dashPanel;
//    private User currentUser;
//    private ArrayList<User> allUsers;
//    
//    public MainCenterPanel(CardLayout cardLayout, User currentUser, ArrayList<User> allUsers) {
//        this.cardLayout = cardLayout;
//        this.currentUser = currentUser;
//        this.allUsers = allUsers;
//        
//        setPreferredSize(new Dimension(200, 900));
//        setLayout(cardLayout);
//        Color customColor1 = Color.decode("#97D7FF");
//        Color customColor2 = Color.decode("#FFEFC4");
//        setBackground(Color.RED);
//        
//        dashPanel = new DashPanel();
//        taskPanel = new TaskPanel(currentUser, allUsers);
//        
//        add(dashPanel, "dashPanel");
//        add(taskPanel,"taskPanel");
//    }
//    
//    // Helper method to let ToolMenuPanel switch cards safely
//    public void showCard(String cardName) 
//    {
//        cardLayout.show(this, cardName);
//    }
//}
