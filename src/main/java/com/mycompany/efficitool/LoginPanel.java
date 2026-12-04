package com.mycompany.efficitool;

import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import javax.sound.sampled.LineUnavailableException;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class LoginPanel extends JPanel {
    
    private JLabel  logInUserName, logInPass;
    private JTextField logIn_tfUserName;
    private JPasswordField logIn_pfPass;
    private JButton cancel, enter;
    private User currentUser;

    public LoginPanel(Container container, CardLayout containerLayout,Font font) {
        setPreferredSize(new Dimension(930, 0));
        Color customColor1 = Color.decode("#97D7FF");
        Color customColor2 = Color.decode("#FFEFC4");
        setBackground(customColor1);
        
        // --- LAYOUT FIX ---
        // GridBagLayout with no weights centers the whole form in the panel,
        // both horizontally and vertically, whatever the window size is.
        // Column 0 = labels, column 1 = input fields, last row = the two buttons.
        setLayout(new GridBagLayout());
        
        logInUserName = new JLabel("Enter Your Username: ");
        logInUserName.setFont(font);
        logIn_tfUserName = new JTextField();
        logIn_tfUserName.setPreferredSize(new Dimension(250, 50));
        addRow(0, logInUserName, logIn_tfUserName);

        logInPass = new JLabel("Enter Your Password: ");
        logInPass.setFont(font);
        logIn_pfPass = new JPasswordField();
        logIn_pfPass.setPreferredSize(new Dimension(250, 50));
        addRow(1, logInPass, logIn_pfPass);
        
        cancel = new JButton("Cancel");
        cancel.setPreferredSize(new Dimension(100, 50));
        cancel.setBackground(customColor2);
        cancel.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                logIn_tfUserName.setText("");
                logIn_pfPass.setText("");
            }
        });

        enter = new JButton("Enter");
        enter.setPreferredSize(new Dimension(100, 50));
        enter.setBackground(customColor2);
        enter.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                ArrayList<User> users = DataManager.loadUsers();
                String temp_name = logIn_tfUserName.getText();
                String temp_pass = new String(logIn_pfPass.getPassword());              
                boolean found = false;
                        for (User i : users) {
                            if (temp_name.equals(i.getUsername()) && temp_pass.equals(i.getPassword())) {
                                currentUser = i;
                                found = true;
                                logIn_tfUserName.setText("");
                                logIn_pfPass.setText("");
                                i.setLog_status(true);
                                DataManager.saveUsers(users);
                                try
                                {
                                    // 1. Create a fresh MainPanel with the logged-in user
                                    MainPanel activeMainPanel = new MainPanel(container, containerLayout, currentUser);
                                    // 2. Add/Overwrite the "mainPan" card in the container
                                    container.add(activeMainPanel, "mainPan");
                                    // 3. Switch to the main panel
                                    containerLayout.show(container, "mainPan");
                                    container.revalidate(); // <-- CRITICAL: Forces layout manager to recalculate
                                    container.repaint();    // <-- CRITICAL: Forces the window to redraw
                                    break;
                                }
                                catch(LineUnavailableException ex)
                                {
                                    ex.printStackTrace();
                                    JOptionPane.showMessageDialog(null, "Audio error: Could not load sound system.");
                                }
                            }
                        }
                        if (!found) {
                            JOptionPane.showMessageDialog(null,"User Not Found","Error",JOptionPane.ERROR_MESSAGE);
                            logIn_tfUserName.setText("");
                            logIn_pfPass.setText("");
                        }
            }
        });
        
        // Last row: Cancel + Enter side by side, centered under the form (spans both columns)
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 50, 0));
        buttonRow.setOpaque(false);
        buttonRow.add(cancel);
        buttonRow.add(enter);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;                       // use both columns
        gbc.insets = new Insets(20, 10, 5, 10);  // extra space above the buttons
        gbc.anchor = GridBagConstraints.CENTER;
        add(buttonRow, gbc);
    }
    
    // Helper: adds one row -> label in column 0, input field in column 1 (field keeps its 250x50 size)
    private void addRow(int row, JComponent label, JComponent field) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = row;
        gbc.insets = new Insets(5, 10, 5, 10);   // 5px above/below = 10px gap between rows
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.NONE;
        
        gbc.gridx = 0;
        add(label, gbc);
        
        gbc.gridx = 1;
        add(field, gbc);
    }
}


//package com.mycompany.efficitool;
//
//import java.awt.CardLayout;
//import java.awt.Color;
//import java.awt.Container;
//import java.awt.Dimension;
//import java.awt.Font;
//import java.awt.event.ActionEvent;
//import java.awt.event.ActionListener;
//import java.util.ArrayList;
//import javax.sound.sampled.LineUnavailableException;
//import javax.swing.JButton;
//import javax.swing.JLabel;
//import javax.swing.JOptionPane;
//import javax.swing.JPanel;
//import javax.swing.JPasswordField;
//import javax.swing.JTextField;
//
//public class LoginPanel extends JPanel {
//    
//    private JLabel  logInUserName, logInPass;
//    private JTextField logIn_tfUserName;
//    private JPasswordField logIn_pfPass;
//    private JButton cancel, enter;
//    private User currentUser;
//
//    public LoginPanel(Container container, CardLayout containerLayout,Font font) {
//        setPreferredSize(new Dimension(930, 0));
//        setLayout(null);
//        Color customColor1 = Color.decode("#97D7FF");
//        Color customColor2 = Color.decode("#FFEFC4");
//        setBackground(customColor1);
//        
//        logInUserName = new JLabel("Enter Your Username: ");
//        logInUserName.setBounds(350, 200, 250, 50);
//        logInUserName.setFont(font);
//        add(logInUserName);
//
//        logIn_tfUserName = new JTextField();
//        logIn_tfUserName.setBounds(610, 200, 250, 50);
//        add(logIn_tfUserName);
//
//        logInPass = new JLabel("Enter Your Password: ");
//        logInPass.setBounds(350, 260, 250, 50);
//        logInPass.setFont(font);
//        add(logInPass);
//
//        logIn_pfPass = new JPasswordField();
//        logIn_pfPass.setBounds(610, 260, 250, 50);
//        add(logIn_pfPass);
//        
//        cancel = new JButton("Cancel");
//        cancel.setBounds(415,440,100,50);
//        cancel.setBackground(customColor2);
//        cancel.addActionListener(new ActionListener() {
//            public void actionPerformed(ActionEvent e) {
//                logIn_tfUserName.setText("");
//                logIn_pfPass.setText("");
//            }
//        });
//        add(cancel);
//
//        enter = new JButton("Enter");
//        enter.setBounds(565, 440, 100, 50);
//        enter.setBackground(customColor2);
//        enter.addActionListener(new ActionListener() {
//            public void actionPerformed(ActionEvent e) {
//                ArrayList<User> users = DataManager.loadUsers();
//                String temp_name = logIn_tfUserName.getText();
//                String temp_pass = new String(logIn_pfPass.getPassword());              
//                boolean found = false;
//                        for (User i : users) {
//                            if (temp_name.equals(i.getUsername()) && temp_pass.equals(i.getPassword())) {
//                                currentUser = i;
//                                found = true;
//                                logIn_tfUserName.setText("");
//                                logIn_pfPass.setText("");
//                                i.setLog_status(true);
//                                DataManager.saveUsers(users);
//                                try
//                                {
//                                    // 1. Create a fresh MainPanel with the logged-in user
//                                    MainPanel activeMainPanel = new MainPanel(container, containerLayout, currentUser);
//                                    // 2. Add/Overwrite the "mainPan" card in the container
//                                    container.add(activeMainPanel, "mainPan");
//                                    // 3. Switch to the main panel
//                                    containerLayout.show(container, "mainPan");
//                                    container.revalidate(); // <-- CRITICAL: Forces layout manager to recalculate
//                                    container.repaint();    // <-- CRITICAL: Forces the window to redraw
//                                    break;
//                                }
//                                catch(LineUnavailableException ex)
//                                {
//                                    ex.printStackTrace();
//                                    JOptionPane.showMessageDialog(null, "Audio error: Could not load sound system.");
//                                }
//                                /*
//                                // 1. Create a fresh MainPanel with the logged-in user
//                                MainPanel activeMainPanel = new MainPanel(container, containerLayout, currentUser);
//                                // 2. Add/Overwrite the "mainPan" card in the container
//                                container.add(activeMainPanel, "mainPan");
//                                // 3. Switch to the main panel
//                                containerLayout.show(container, "mainPan");
//                                container.revalidate(); // <-- CRITICAL: Forces layout manager to recalculate
//                                container.repaint();    // <-- CRITICAL: Forces the window to redraw
//                                break;
//                                */
//                            }
//                        }
//                        if (!found) {
//                            JOptionPane.showMessageDialog(null,"User Not Found","Error",JOptionPane.ERROR_MESSAGE);
//                            logIn_tfUserName.setText("");
//                            logIn_pfPass.setText("");
//                        }
//            }
//        });
//        
//        add(enter);
//    }
//}
