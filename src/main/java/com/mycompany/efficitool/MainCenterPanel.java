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
        
        dashPanel = new DashPanel();
        taskPanel = new TaskPanel(currentUser, allUsers);
        
        add(dashPanel, "dashPanel");
        add(taskPanel,"taskPanel");
    }
    
    // Helper method to let ToolMenuPanel switch cards safely
    public void showCard(String cardName) 
    {
        cardLayout.show(this, cardName);
    }
}
