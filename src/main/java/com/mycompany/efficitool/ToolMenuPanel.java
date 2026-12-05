package com.mycompany.efficitool;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;

public class ToolMenuPanel extends JPanel{
    
    private JButton logout, HomeBtn, TaskBtn;
    private User currentUser;

    public ToolMenuPanel(Container container, CardLayout containerLayout, User currentUser, MainCenterPanel mainCenterPanel, PlayerPanel playerPanel) {
        // Height stays fixed at 80; the width is decided by the parent layout (BorderLayout NORTH)
        setPreferredSize(new Dimension(200, 80));
        //Color customColor1 = Color.decode("#FFE1A8");
        Color customColor1 = Color.decode("#4F8FC0");
        Color customColor2 = Color.decode("#FFE3B3");
        Color customColor3 = Color.decode("#0B6477");
        Color customColor4 = Color.decode("#26648E");
        setBackground(customColor1);
        setBorder(BorderFactory.createLineBorder(customColor4, 2));
        
        // --- LAYOUT FIX ---
        // BorderLayout: left group of buttons goes WEST, logout goes EAST.
        // Swing now keeps each one pinned to its edge, whatever the window width is.
        setLayout(new BorderLayout());
        
        // Left group (Home + Task). FlowLayout.LEFT, 5px between buttons, 10px from the top.
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 10));
        leftPanel.setOpaque(false); // let the blue menu bar color show through
        leftPanel.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 0)); // 5 + 5 gap = 10px from the left edge
        
        // Right group (Logout). FlowLayout.RIGHT, 10px from the right edge, 10px from the top.
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        rightPanel.setOpaque(false);
        
        add(leftPanel, BorderLayout.WEST);
        add(rightPanel, BorderLayout.EAST);
        
        logout = new JButton("↩"); // ❌ ⎋ ↩ ↪
        logout.setPreferredSize(new Dimension(50, 50)); // FlowLayout uses preferred size (setBounds no longer applies)
        logout.setBackground(customColor2);
        logout.setBorder(BorderFactory.createLineBorder(customColor3, 2));
        rightPanel.add(logout);
        logout.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                ArrayList<User> users = DataManager.loadUsers();
                for (User u : users) {
                        if (u.getUsername().equals(currentUser.getUsername())) {
                            u.setLog_status(false);
                            break;
                        }
                    }
                DataManager.saveUsers(users);
                
                // 1. Instantly stop and close the audio clip
                if (playerPanel != null) {
                    playerPanel.stopAudio();
                }
                
                // 2. Find and remove MainPanel from the root container so it destroys completely
                Component parent = ToolMenuPanel.this.getParent();
                while (parent != null && !(parent instanceof MainPanel)) {
                    parent = parent.getParent();
                }
                if (parent != null) {
                    container.remove(parent);
                }
                containerLayout.show(container, "verifyPan");
                container.revalidate();
                container.repaint();
            }
        });
        
        HomeBtn = new JButton("⌂");
        HomeBtn.setPreferredSize(new Dimension(50, 50));
        HomeBtn.setBackground(customColor2);
        HomeBtn.setBorder(BorderFactory.createLineBorder(customColor3, 2));
        leftPanel.add(HomeBtn);
        HomeBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                
                mainCenterPanel.showCard("dashPanel");
            }
        });
        
        TaskBtn = new JButton("+"); // ☑
        TaskBtn.setPreferredSize(new Dimension(50, 50));
        TaskBtn.setBackground(customColor2);
        TaskBtn.setBorder(BorderFactory.createLineBorder(customColor3, 2));
        leftPanel.add(TaskBtn);
        TaskBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                
                mainCenterPanel.showCard("taskPanel");
            }
        });
        
    }   
}



//package com.mycompany.efficitool;
//
//import java.awt.CardLayout;
//import java.awt.Color;
//import java.awt.Component;
//import java.awt.Container;
//import java.awt.Dimension;
//import java.awt.event.ActionEvent;
//import java.awt.event.ActionListener;
//import java.util.ArrayList;
//import javax.swing.BorderFactory;
//import javax.swing.JButton;
//import javax.swing.JPanel;
//
//public class ToolMenuPanel extends JPanel{
//    
//    private JButton logout, HomeBtn, TaskBtn;
//    private User currentUser;
//
//    public ToolMenuPanel(Container container, CardLayout containerLayout, User currentUser, MainCenterPanel mainCenterPanel, PlayerPanel playerPanel) {
//        setPreferredSize(new Dimension(200, 80));
//        setLayout(null);
//        //Color customColor1 = Color.decode("#FFE1A8");
//        Color customColor1 = Color.decode("#4F8FC0");
//        Color customColor2 = Color.decode("#FFE3B3");
//        Color customColor3 = Color.decode("#0B6477");
//        Color customColor4 = Color.decode("#26648E");
//        setBackground(customColor1);
//        setLayout(null);
//        setBorder(BorderFactory.createLineBorder(customColor4, 2));
//        
//        logout = new JButton("❌");
//        logout.setBounds(1225,10,50,50);
//        logout.setBackground(customColor2);
//        logout.setBorder(BorderFactory.createLineBorder(customColor3, 2));
//        add(logout);
//        logout.addActionListener(new ActionListener() {
//            public void actionPerformed(ActionEvent e) {
//                ArrayList<User> users = DataManager.loadUsers();
//                for (User u : users) {
//                        if (u.getUsername().equals(currentUser.getUsername())) {
//                            u.setLog_status(false);
//                            break;
//                        }
//                    }
//                DataManager.saveUsers(users);
//                
//                // 1. Instantly stop and close the audio clip
//                if (playerPanel != null) {
//                    playerPanel.stopAudio();
//                }
//                
//                // 2. Find and remove MainPanel from the root container so it destroys completely
//                Component parent = ToolMenuPanel.this.getParent();
//                while (parent != null && !(parent instanceof MainPanel)) {
//                    parent = parent.getParent();
//                }
//                if (parent != null) {
//                    container.remove(parent);
//                }
//                containerLayout.show(container, "verifyPan");
//                container.revalidate();
//                container.repaint();
//            }
//        });
//        
//        HomeBtn = new JButton("⌂");
//        HomeBtn.setBounds(10,10,50,50);
//        HomeBtn.setBackground(customColor2);
//        HomeBtn.setBorder(BorderFactory.createLineBorder(customColor3, 2));
//        add(HomeBtn);
//        HomeBtn.addActionListener(new ActionListener() {
//            public void actionPerformed(ActionEvent e) {
//                
//                mainCenterPanel.showCard("dashPanel");
//            }
//        });
//        
//        TaskBtn = new JButton("☑");
//        TaskBtn.setBounds(65,10,50,50);
//        TaskBtn.setBackground(customColor2);
//        TaskBtn.setBorder(BorderFactory.createLineBorder(customColor3, 2));
//        add(TaskBtn);
//        TaskBtn.addActionListener(new ActionListener() {
//            public void actionPerformed(ActionEvent e) {
//                
//                mainCenterPanel.showCard("taskPanel");
//            }
//        });
//        
//    }   
//}
