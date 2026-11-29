package com.mycompany.efficitool;

import java.awt.CardLayout;
import java.awt.Color;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JPanel;

public class TaskCenterPanel extends JPanel{
    
    private CardLayout cardLayout;
    private User currentUser;
    private ShowTaskPanel stpanel;
    private ArrayList<User> allUsers;
    private TaskWork taskDetail;
    private TaskEastPanel taskEpanel;
    
    public TaskCenterPanel(User currentUser, ArrayList<User> allUsers, TaskEastPanel taskEpanel)
    {
        cardLayout = new CardLayout();
        setLayout(cardLayout);
        setBackground(Color.DARK_GRAY);
        
        this.taskEpanel = taskEpanel;
        this.currentUser = currentUser;
        this.allUsers = allUsers;
        
        stpanel = new ShowTaskPanel(currentUser, allUsers, this, taskEpanel);
        add(stpanel, "stpanel");
        /*
        taskDetail = new TaskWork(this, taskEpanel, currentUser, task, allUsers); 
        add(taskDetail, "taskDetail");
        */
    }
    public void showTaskDetail(TaskObject task) {
        taskDetail = new TaskWork(this, taskEpanel, currentUser, task, allUsers); //(currentUser, task, allUsers, this);
        add(taskDetail, "taskDetail");
        cardLayout.show(this, "taskDetail");
    }
    // Allows parent panels to trigger a refresh on the show task panel
    public void refreshTasks() {
        if (stpanel != null) {
            stpanel.refreshTasks();
        }
    }
    
    public void showCard(String cardName) {
        if ("showTaskPanel".equals(cardName) || "stpanel".equals(cardName)) {
            if (stpanel != null) {
                stpanel.refreshTasks();
            }
            cardLayout.show(this, "stpanel");
        } else {
            cardLayout.show(this, cardName);
        }
    }
    
    public void showShowTaskPanel() {
        if (stpanel != null) {
            stpanel.refreshTasks();
        }
        cardLayout.show(this, "stpanel");
    }
}
