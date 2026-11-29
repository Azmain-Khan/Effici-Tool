package com.mycompany.efficitool;

import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;

public class TaskEastPanel extends JPanel{
    
    private CardLayout cardLayout;
    private TaskControlPanel tcpanel;
    private AddTaskPanel atpanel;
    private User currentUser;
    private ArrayList<User> allUsers;
    private TaskCenterPanel taskCpanel;
    
    public TaskEastPanel(CardLayout cardLayout,User currentUser, ArrayList<User> allUsers, TaskCenterPanel taskCpanel)
    {
        this.cardLayout = cardLayout;
        this.currentUser = currentUser;
        this.allUsers = allUsers;
        this.taskCpanel = taskCpanel;
        
        setPreferredSize(new Dimension(450, 0));
        setBackground(Color.PINK);
        setLayout(cardLayout);
        
        Border lineBorder = BorderFactory.createLineBorder(Color.BLACK, 2);
        TitledBorder titledBorder1 = BorderFactory.createTitledBorder(lineBorder, "Task Control Panel");
        titledBorder1.setTitleJustification(TitledBorder.LEFT);
        titledBorder1.setTitleFont(new Font("SansSerif", Font.BOLD, 16));
        titledBorder1.setTitleColor(Color.DARK_GRAY);
        
        TitledBorder titledBorder2 = BorderFactory.createTitledBorder(lineBorder, "Task Insert");
        titledBorder2.setTitleJustification(TitledBorder.LEFT);
        titledBorder2.setTitleFont(new Font("SansSerif", Font.BOLD, 16));
        titledBorder2.setTitleColor(Color.DARK_GRAY);
        
        tcpanel = new TaskControlPanel(this, currentUser, taskCpanel);
        tcpanel.setBorder(titledBorder1);
        add(tcpanel, "tcpanel");
        atpanel = new AddTaskPanel(this, currentUser, allUsers, taskCpanel);
        atpanel.setBorder(titledBorder2);
        add(atpanel, "atpanel");
    }
    
    public void showCard(String cardName) 
    {
        cardLayout.show(this, cardName);
    }
}
