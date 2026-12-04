package com.mycompany.efficitool;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.UIManager;

public class TaskControlPanel extends JPanel{
    private JButton addTask, delTask;
    private User currentUser;
    private TaskCenterPanel taskCpanel;
    
    public TaskControlPanel(TaskEastPanel taskEastPanel, User currentUser, TaskCenterPanel taskCpanel) 
    {
        setPreferredSize(new Dimension(450, 0));
        Color customColor = Color.decode("#537D90");
        setBackground(customColor);
        Color customColor2 = Color.decode("#0B6477");
        setBorder(BorderFactory.createLineBorder(customColor2, 2));
        Color defaultButtonColor = UIManager.getColor("Button.background");
        Color metalRed = Color.decode("#C0392B");
        
        // --- LAYOUT FIX ---
        // GridBagLayout with no "weight" centers the whole group of components in the panel,
        // both horizontally and vertically, whatever the panel's size is.
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;                      // one column
        gbc.insets = new Insets(5, 0, 5, 0); // 5px above and below each button = 10px gap between them
        
        addTask = new JButton("Add Task");
        addTask.setPreferredSize(new Dimension(150, 50)); // layout managers read the preferred size (setBounds no longer applies)
        gbc.gridy = 0;                      // first row
        add(addTask, gbc);
        addTask.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                
                currentUser.setTask_del_status(false);
                delTask.setBackground(defaultButtonColor); // Reset Delete Task button color
                // Refresh Task Center panel to remove checkboxes immediately
                if (taskCpanel != null) {
                    taskCpanel.refreshTasks();
                }
                // Switch to the add task panel
                taskEastPanel.showCard("atpanel");
            }
        });
        
        delTask = new JButton("Delete Task");
        delTask.setPreferredSize(new Dimension(150, 50));
        gbc.gridy = 1;                      // second row, directly under Add Task
        add(delTask, gbc);
        delTask.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if(currentUser.getTask_del_status()==false)
                {
                    currentUser.setTask_del_status(true);
                    delTask.setBackground(metalRed);
                    // --- AUTO-UPDATE TRIGGER ---
                        if (taskCpanel != null) 
                        {
                            taskCpanel.refreshTasks();
                        }
                }
                else
                {
                    currentUser.setTask_del_status(false);
                    delTask.setBackground(defaultButtonColor);
                    // --- AUTO-UPDATE TRIGGER ---
                        if (taskCpanel != null) 
                        {
                            taskCpanel.refreshTasks();
                        }
                }
            }
        });
    }
    
}


//package com.mycompany.efficitool;
//
//import java.awt.Color;
//import java.awt.Dimension;
//import java.awt.event.ActionEvent;
//import java.awt.event.ActionListener;
//import javax.swing.BorderFactory;
//import javax.swing.JButton;
//import javax.swing.JPanel;
//import javax.swing.UIManager;
//
//public class TaskControlPanel extends JPanel{
//    private JButton addTask, delTask;
//    private User currentUser;
//    private TaskCenterPanel taskCpanel;
//    
//    public TaskControlPanel(TaskEastPanel taskEastPanel, User currentUser, TaskCenterPanel taskCpanel) 
//    {
//        setPreferredSize(new Dimension(450, 0));
//        Color customColor = Color.decode("#537D90");
//        setBackground(customColor);
//        Color customColor2 = Color.decode("#0B6477");
//        setBorder(BorderFactory.createLineBorder(customColor2, 2));
//        Color defaultButtonColor = UIManager.getColor("Button.background");
//        Color metalRed = Color.decode("#C0392B");
//        setLayout(null);
//        
//        addTask = new JButton("Add Task");
//        addTask.setBounds(150,300,150,50);
//        add(addTask);
//        addTask.addActionListener(new ActionListener() {
//            public void actionPerformed(ActionEvent e) {
//                
//                currentUser.setTask_del_status(false);
//                delTask.setBackground(defaultButtonColor); // Reset Delete Task button color
//                // Refresh Task Center panel to remove checkboxes immediately
//                if (taskCpanel != null) {
//                    taskCpanel.refreshTasks();
//                }
//                // Switch to the add task panel
//                taskEastPanel.showCard("atpanel");
//            }
//        });
//        
//        delTask = new JButton("Delete Task");
//        delTask.setBounds(150,360,150,50);
//        add(delTask);
//        delTask.addActionListener(new ActionListener() {
//            public void actionPerformed(ActionEvent e) {
//                if(currentUser.getTask_del_status()==false)
//                {
//                    currentUser.setTask_del_status(true);
//                    delTask.setBackground(metalRed);
//                    // --- AUTO-UPDATE TRIGGER ---
//                        if (taskCpanel != null) 
//                        {
//                            taskCpanel.refreshTasks();
//                        }
//                }
//                else
//                {
//                    currentUser.setTask_del_status(false);
//                    delTask.setBackground(defaultButtonColor);
//                    // --- AUTO-UPDATE TRIGGER ---
//                        if (taskCpanel != null) 
//                        {
//                            taskCpanel.refreshTasks();
//                        }
//                }
//            }
//        });
//    }
//    
//}
