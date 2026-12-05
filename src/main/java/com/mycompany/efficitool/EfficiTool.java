package com.mycompany.efficitool;

import java.awt.CardLayout;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Toolkit;
import java.util.ArrayList;
import javax.sound.sampled.LineUnavailableException;
import javax.swing.JFrame;

public class EfficiTool extends JFrame {
    
    private Container container;
    private CardLayout containerLayout;
    private VerifyPanel verifyPanel;
    private MainPanel mainPanel;
    
    public EfficiTool() throws LineUnavailableException {
        container = this.getContentPane();
        containerLayout = new CardLayout();
        container.setLayout(containerLayout);
        
        verifyPanel = new VerifyPanel(container, containerLayout);
        mainPanel = new MainPanel(container, containerLayout, null);
        
        container.add(verifyPanel, "verifyPan");
        //container.add(mainPanel, "mainPan");
        
        // 1. Check if any user was left logged in from a previous session
        User loggedInUser = getAlreadyLoggedInUser();

        if (loggedInUser != null) {
            // 2. If a user is found, initialize MainPanel with them and start on mainPan
            mainPanel = new MainPanel(container, containerLayout, loggedInUser);
        } else {
            // 3. Otherwise, create a placeholder mainPanel and start on verifyPan
            mainPanel = new MainPanel(container, containerLayout, null);
        }
        container.add(verifyPanel, "verifyPan");
        container.add(mainPanel, "mainPan");
        
        if (loggedInUser != null) {
            containerLayout.show(container, "mainPan");
        } else {
            containerLayout.show(container, "verifyPan");
        }
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        // --- WINDOW SIZE FIX ---
        // Screen size as Java sees it (already adjusted for Windows display scaling: 150% scaling = smaller numbers)
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        
        // Smallest size the user can shrink the window to, so the layouts never get crushed.
        // (Capped by the screen size so the minimum can never be bigger than the screen itself.)
        setMinimumSize(new Dimension(Math.min(1000, screen.width), Math.min(650, screen.height)));
        
        // Starting size: the old 1080x900, but never bigger than the screen
        //setSize(1280, 720);
        setSize(Math.min(1080, screen.width), Math.min(900, screen.height - 50)); // -50 leaves room for the taskbar
        setLocationRelativeTo(null);
        setTitle("EfficiTool");
        setResizable(true);
    }
    
    // Helper method to look for a user whose log_status is true
    private User getAlreadyLoggedInUser() {
        ArrayList<User> users = DataManager.loadUsers();
        if (users != null) {
            for (User u : users) {
                if (u.getLog_status()) { // Make sure you have a getter for log_status or use u.log_status if accessible
                    return u;
                }
            }
        }
        return null;
    }
    
    public static void main(String[] args) throws LineUnavailableException {
        EfficiTool frame = new EfficiTool();
        frame.setVisible(true);
    }
}


//package com.mycompany.efficitool;
//
//import java.awt.CardLayout;
//import java.awt.Container;
//import java.util.ArrayList;
//import javax.sound.sampled.LineUnavailableException;
//import javax.swing.JFrame;
//
//public class EfficiTool extends JFrame {
//    
//    private Container container;
//    private CardLayout containerLayout;
//    private VerifyPanel verifyPanel;
//    private MainPanel mainPanel;
//    
//    public EfficiTool() throws LineUnavailableException {
//        container = this.getContentPane();
//        containerLayout = new CardLayout();
//        container.setLayout(containerLayout);
//        
//        verifyPanel = new VerifyPanel(container, containerLayout);
//        mainPanel = new MainPanel(container, containerLayout, null);
//        
//        container.add(verifyPanel, "verifyPan");
//        //container.add(mainPanel, "mainPan");
//        
//        // 1. Check if any user was left logged in from a previous session
//        User loggedInUser = getAlreadyLoggedInUser();
//
//        if (loggedInUser != null) {
//            // 2. If a user is found, initialize MainPanel with them and start on mainPan
//            mainPanel = new MainPanel(container, containerLayout, loggedInUser);
//        } else {
//            // 3. Otherwise, create a placeholder mainPanel and start on verifyPan
//            mainPanel = new MainPanel(container, containerLayout, null);
//        }
//        container.add(verifyPanel, "verifyPan");
//        container.add(mainPanel, "mainPan");
//        
//        if (loggedInUser != null) {
//            containerLayout.show(container, "mainPan");
//        } else {
//            containerLayout.show(container, "verifyPan");
//        }
//        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
//        //setSize(1280, 720);
//        setSize(1080, 900);
//        setLocationRelativeTo(null);
//        setTitle("EfficiTool");
//        setResizable(true);
//    }
//    
//    // Helper method to look for a user whose log_status is true
//    private User getAlreadyLoggedInUser() {
//        ArrayList<User> users = DataManager.loadUsers();
//        if (users != null) {
//            for (User u : users) {
//                if (u.getLog_status()) { // Make sure you have a getter for log_status or use u.log_status if accessible
//                    return u;
//                }
//            }
//        }
//        return null;
//    }
//    
//    public static void main(String[] args) throws LineUnavailableException {
//        EfficiTool frame = new EfficiTool();
//        frame.setVisible(true);
//    }
//}