package com.mycompany.efficitool;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Container;
import java.util.ArrayList;
import javax.sound.sampled.LineUnavailableException;
import javax.swing.JPanel;

public class MainPanel extends JPanel {
    
    private BorderLayout bLayout;
    private ToolMenuPanel toolMenuPanel;
    private PlayerPanel playerPanel;
    private MainCenterPanel mainCenPanel;
    private CardLayout cardLayout;
    
    public MainPanel(Container container, CardLayout containerLayout, User currentUser) throws LineUnavailableException {
        bLayout = new BorderLayout(0,0);
        setLayout(bLayout);
        setSize(1600, 900);
        setBackground(Color.ORANGE);
        
        // Load all users from DataManager for saving later (adjust this if you pass allUsers from login)
        ArrayList<User> allUsers = DataManager.loadUsers();
        if (allUsers == null) 
        {
            allUsers = new ArrayList<>(); // Prevents crashing if no data file exists yet
        }
        // 2. FIX: Find the exact user instance inside 'allUsers' that matches the logged-in user's username
        User activeUser = null;
        if (currentUser != null) {
            for (User u : allUsers) {
                if (u.getUsername().equals(currentUser.getUsername())) {
                    activeUser = u; // Points directly to the object inside the 'allUsers' array
                    break;
                }
            }
        }
        // Fallback if null
        if (activeUser == null) {
            activeUser = currentUser;
        }
        playerPanel = new PlayerPanel();      
        cardLayout = new CardLayout(); 
        mainCenPanel = new MainCenterPanel(cardLayout, activeUser, allUsers);
        
        
        toolMenuPanel = new ToolMenuPanel(container, containerLayout, activeUser, mainCenPanel, playerPanel);
        
        add(toolMenuPanel, BorderLayout.NORTH);
        add(playerPanel, BorderLayout.SOUTH);
        add(mainCenPanel, BorderLayout.CENTER);
    }
}
