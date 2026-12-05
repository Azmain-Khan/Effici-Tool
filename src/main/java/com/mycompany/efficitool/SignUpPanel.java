package com.mycompany.efficitool;

import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class SignUpPanel extends JPanel {
    
    private JLabel signUpName, signUpUserName, signUpPass, timeStudy;
    private JTextField signUp_tfName, signUp_tfUserName, timeStudy_tf;
    private JPasswordField signUp_pfPass;
    private JButton cancel, confirm;

    public SignUpPanel(Font font, JPanel verifyShowPan, CardLayout verifyShowPanLayout) {
        setPreferredSize(new Dimension(930, 0));
        Color customColor1 = Color.decode("#97D7FF");
        Color customColor2 = Color.decode("#FFEFC4");
        setBackground(customColor1);
        
        // --- LAYOUT FIX ---
        // GridBagLayout with no weights centers the whole form in the panel,
        // both horizontally and vertically, whatever the window size is.
        // Column 0 = labels, column 1 = input fields, last row = the two buttons.
        setLayout(new GridBagLayout());

        signUpName = new JLabel("Enter Your Name: ");
        signUpName.setFont(font);
        signUp_tfName = new JTextField();
        signUp_tfName.setPreferredSize(new Dimension(250, 50));
        addRow(0, signUpName, signUp_tfName);

        signUpUserName = new JLabel("Enter Your Username: ");
        signUpUserName.setFont(font);
        signUp_tfUserName = new JTextField();
        signUp_tfUserName.setPreferredSize(new Dimension(250, 50));
        addRow(1, signUpUserName, signUp_tfUserName);

        signUpPass = new JLabel("Enter Your Password: ");
        signUpPass.setFont(font);
        signUp_pfPass = new JPasswordField();
        signUp_pfPass.setFont(font);
        signUp_pfPass.setPreferredSize(new Dimension(250, 50));
        addRow(2, signUpPass, signUp_pfPass);
        
        timeStudy = new JLabel("Work time per day (minutes): ");
        timeStudy.setFont(font);
        timeStudy_tf = new JTextField();
        timeStudy_tf.setPreferredSize(new Dimension(250, 50));
        addRow(3, timeStudy, timeStudy_tf);
        
        cancel = new JButton("Cancel");
        cancel.setPreferredSize(new Dimension(100, 50));
        cancel.setBackground(customColor2);
        
        confirm = new JButton("Confirm");
        confirm.setPreferredSize(new Dimension(100, 50));
        confirm.setBackground(customColor2);
        
        // Last row: Cancel + Confirm side by side, centered under the form (spans both columns)
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 50, 0));
        buttonRow.setOpaque(false);
        buttonRow.add(cancel);
        buttonRow.add(confirm);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;                       // use both columns
        gbc.insets = new Insets(20, 10, 5, 10);  // extra space above the buttons
        gbc.anchor = GridBagConstraints.CENTER;
        add(buttonRow, gbc);
        
        confirm.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                try {
                    String name = signUp_tfName.getText();
                    String username = signUp_tfUserName.getText();
                    String password = new String(signUp_pfPass.getPassword());
                    int time = Integer.parseInt(timeStudy_tf.getText().trim());
                    
                    ArrayList<User> users = DataManager.loadUsers();
                    if(!name.trim().isEmpty() && !username.trim().isEmpty() && !password.isEmpty())
                    {
                        User newUser = new User(username, password, name, time);
                        users.add(newUser);
                        DataManager.saveUsers(users);
                        signUp_tfName.setText("");
                        signUp_tfUserName.setText("");
                        signUp_pfPass.setText("");
                        timeStudy_tf.setText("");
                        JOptionPane.showMessageDialog(null, "Account Created!");
                    
                        verifyShowPanLayout.show(verifyShowPan, "logIn");
                    }
                    else
                    {
                        JOptionPane.showMessageDialog(null, "Error: Check your inputs.");
                        signUp_tfName.setText("");
                        signUp_tfUserName.setText("");
                        signUp_pfPass.setText("");
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, "Error: Check your inputs.");
                }
            }
        });
        
        cancel.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                signUp_tfName.setText("");
                signUp_tfUserName.setText("");
                signUp_pfPass.setText("");
            }
        });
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
//import java.awt.Dimension;
//import java.awt.Font;
//import java.awt.event.ActionEvent;
//import java.awt.event.ActionListener;
//import java.util.ArrayList;
//import javax.swing.JButton;
//import javax.swing.JLabel;
//import javax.swing.JOptionPane;
//import javax.swing.JPanel;
//import javax.swing.JPasswordField;
//import javax.swing.JTextField;
//
//public class SignUpPanel extends JPanel {
//    
//    private JLabel signUpName, signUpUserName, signUpPass, timeStudy;
//    private JTextField signUp_tfName, signUp_tfUserName, timeStudy_tf;
//    private JPasswordField signUp_pfPass;
//    private JButton cancel, confirm;
//
//    public SignUpPanel(Font font, JPanel verifyShowPan, CardLayout verifyShowPanLayout) {
//        setPreferredSize(new Dimension(930, 0));
//        setLayout(null);
//        Color customColor1 = Color.decode("#97D7FF");
//        Color customColor2 = Color.decode("#FFEFC4");
//        setBackground(customColor1);
//
//        signUpName = new JLabel("Enter Your Name: ");
//        signUpName.setBounds(350, 200, 250, 50);
//        signUpName.setFont(font);
//        add(signUpName);
//
//        signUp_tfName = new JTextField();
//        signUp_tfName.setBounds(610, 200, 250, 50);
//        add(signUp_tfName);
//
//        signUpUserName = new JLabel("Enter Your Username: ");
//        signUpUserName.setBounds(350, 260, 250, 50);
//        signUpUserName.setFont(font);
//        add(signUpUserName);
//
//        signUp_tfUserName = new JTextField();
//        signUp_tfUserName.setBounds(610, 260, 250, 50);
//        add(signUp_tfUserName);
//
//        signUpPass = new JLabel("Enter Your Password: ");
//        signUpPass.setBounds(350, 320, 250, 50);
//        signUpPass.setFont(font);
//        add(signUpPass);
//
//        signUp_pfPass = new JPasswordField();
//        signUp_pfPass.setBounds(610, 320, 250, 50);
//        signUp_pfPass.setFont(font);
//        add(signUp_pfPass);
//        
//        timeStudy = new JLabel("How Much You Study: ");
//        timeStudy.setBounds(350, 380, 250, 50);
//        timeStudy.setFont(font);
//        add(timeStudy);
//        
//        timeStudy_tf = new JTextField();
//        timeStudy_tf.setBounds(610, 380, 250, 50);
//        add(timeStudy_tf);
//        
//        cancel = new JButton("Cancel");
//        cancel.setBounds(415,440,100,50);
//        cancel.setBackground(customColor2);
//        add(cancel);
//        
//        confirm = new JButton("Confirm");
//        confirm.setBounds(565,440,100,50);
//        confirm.setBackground(customColor2);
//        add(confirm);
//        
//        confirm.addActionListener(new ActionListener() {
//            public void actionPerformed(ActionEvent e) {
//                try {
//                    String name = signUp_tfName.getText();
//                    String username = signUp_tfUserName.getText();
//                    String password = new String(signUp_pfPass.getPassword());
//                    int time = Integer.parseInt(timeStudy_tf.getText().trim());
//                    
//                    ArrayList<User> users = DataManager.loadUsers();
//                    if(!name.trim().isEmpty() && !username.trim().isEmpty() && !password.isEmpty())
//                    {
//                        User newUser = new User(username, password, name, time);
//                        users.add(newUser);
//                        DataManager.saveUsers(users);
//                        signUp_tfName.setText("");
//                        signUp_tfUserName.setText("");
//                        signUp_pfPass.setText("");
//                        timeStudy_tf.setText("");
//                        JOptionPane.showMessageDialog(null, "Account Created!");
//                    
//                        verifyShowPanLayout.show(verifyShowPan, "logIn");
//                    }
//                    else
//                    {
//                        JOptionPane.showMessageDialog(null, "Error: Check your inputs.");
//                        signUp_tfName.setText("");
//                        signUp_tfUserName.setText("");
//                        signUp_pfPass.setText("");
//                    }
//                } catch (Exception ex) {
//                    JOptionPane.showMessageDialog(null, "Error: Check your inputs.");
//                }
//            }
//        });
//        
//        cancel.addActionListener(new ActionListener() {
//            public void actionPerformed(ActionEvent e) {
//                signUp_tfName.setText("");
//                signUp_tfUserName.setText("");
//                signUp_pfPass.setText("");
//            }
//        });
//    }
//}