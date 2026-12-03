package com.mycompany.efficitool;

import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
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
        setPreferredSize(new Dimension(200, 80));
        setLayout(null);
        //Color customColor1 = Color.decode("#FFE1A8");
        Color customColor1 = Color.decode("#4F8FC0");
        Color customColor2 = Color.decode("#FFE3B3");
        Color customColor3 = Color.decode("#0B6477");
        Color customColor4 = Color.decode("#26648E");
        setBackground(customColor1);
        setLayout(null);
        setBorder(BorderFactory.createLineBorder(customColor4, 2));
        
        logout = new JButton("❌");
        logout.setBounds(1225,10,50,50);
        logout.setBackground(customColor2);
        logout.setBorder(BorderFactory.createLineBorder(customColor3, 2));
        add(logout);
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
        HomeBtn.setBounds(10,10,50,50);
        HomeBtn.setBackground(customColor2);
        HomeBtn.setBorder(BorderFactory.createLineBorder(customColor3, 2));
        add(HomeBtn);
        HomeBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                
                mainCenterPanel.showCard("dashPanel");
            }
        });
        
        TaskBtn = new JButton("☑");
        TaskBtn.setBounds(65,10,50,50);
        TaskBtn.setBackground(customColor2);
        TaskBtn.setBorder(BorderFactory.createLineBorder(customColor3, 2));
        add(TaskBtn);
        TaskBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                
                mainCenterPanel.showCard("taskPanel");
            }
        });
        
    }   
}
