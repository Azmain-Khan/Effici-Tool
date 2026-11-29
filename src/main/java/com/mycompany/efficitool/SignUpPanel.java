package com.mycompany.efficitool;

import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import javax.swing.JButton;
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
        setLayout(null);
        Color customColor1 = Color.decode("#97D7FF");
        Color customColor2 = Color.decode("#FFEFC4");
        setBackground(customColor1);

        signUpName = new JLabel("Enter Your Name: ");
        signUpName.setBounds(350, 200, 250, 50);
        signUpName.setFont(font);
        add(signUpName);

        signUp_tfName = new JTextField();
        signUp_tfName.setBounds(610, 200, 250, 50);
        add(signUp_tfName);

        signUpUserName = new JLabel("Enter Your Username: ");
        signUpUserName.setBounds(350, 260, 250, 50);
        signUpUserName.setFont(font);
        add(signUpUserName);

        signUp_tfUserName = new JTextField();
        signUp_tfUserName.setBounds(610, 260, 250, 50);
        add(signUp_tfUserName);

        signUpPass = new JLabel("Enter Your Password: ");
        signUpPass.setBounds(350, 320, 250, 50);
        signUpPass.setFont(font);
        add(signUpPass);

        signUp_pfPass = new JPasswordField();
        signUp_pfPass.setBounds(610, 320, 250, 50);
        signUp_pfPass.setFont(font);
        add(signUp_pfPass);
        
        timeStudy = new JLabel("How Much You Study: ");
        timeStudy.setBounds(350, 380, 250, 50);
        timeStudy.setFont(font);
        add(timeStudy);
        
        timeStudy_tf = new JTextField();
        timeStudy_tf.setBounds(610, 380, 250, 50);
        add(timeStudy_tf);
        
        cancel = new JButton("Cancel");
        cancel.setBounds(415,440,100,50);
        cancel.setBackground(customColor2);
        add(cancel);
        
        confirm = new JButton("Confirm");
        confirm.setBounds(565,440,100,50);
        confirm.setBackground(customColor2);
        add(confirm);
        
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
}