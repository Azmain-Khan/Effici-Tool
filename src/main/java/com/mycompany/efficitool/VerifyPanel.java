package com.mycompany.efficitool;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JPanel;

public class VerifyPanel extends JPanel {
    
    private BorderLayout bLayout;
    private CardLayout verifyShowPanLayout;
    private JPanel verifyAcPan, verifyShowPan;
    private JButton logInBtn, signUpBtn;
    private Font font;

    public VerifyPanel(Container container, CardLayout containerLayout) {
        bLayout = new BorderLayout(0, 200);
        setLayout(bLayout);
        setSize(1280, 720);
        setBackground(Color.red);
        
        font = new Font("Arial", Font.BOLD, 22);
        Color customColor1 = Color.decode("#086288");
        Color customColor2 = Color.decode("#FFEFC4");
        // Left Action Panel (fixed 250px wide; its height follows the window)
        verifyAcPan = new JPanel();
        verifyAcPan.setPreferredSize(new Dimension(250, 0));
        verifyAcPan.setBackground(customColor1);
        
        // --- LAYOUT FIX ---
        // GridBagLayout with no weights centers the group of buttons in the panel,
        // both horizontally and vertically, whatever the window size is.
        verifyAcPan.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;                       // one column
        gbc.insets = new Insets(5, 0, 5, 0); // 5px above and below each button = 10px gap between them

        logInBtn = new JButton("Log In");
        logInBtn.setPreferredSize(new Dimension(150, 50)); // layout managers use the preferred size (setBounds no longer applies)
        logInBtn.setBackground(customColor2);
        gbc.gridy = 0;                       // first row
        verifyAcPan.add(logInBtn, gbc);

        signUpBtn = new JButton("Sign Up");
        signUpBtn.setPreferredSize(new Dimension(150, 50));
        signUpBtn.setBackground(customColor2);
        gbc.gridy = 1;                       // second row, directly under Log In
        verifyAcPan.add(signUpBtn, gbc);

        // Right Show Panel
        verifyShowPanLayout = new CardLayout();
        verifyShowPan = new JPanel(verifyShowPanLayout);
        verifyShowPan.setPreferredSize(new Dimension(930, 0));
        verifyShowPan.setBackground(Color.blue);

        LoginPanel loginPanel = new LoginPanel(container, containerLayout, font);
        SignUpPanel signUpPanel = new SignUpPanel(font, verifyShowPan, verifyShowPanLayout);

        verifyShowPan.add(loginPanel, "logIn");
        verifyShowPan.add(signUpPanel, "signUp");

        logInBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                verifyShowPanLayout.show(verifyShowPan, "logIn");
            }
        });

        signUpBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                verifyShowPanLayout.show(verifyShowPan, "signUp");
            }
        });

        add(verifyAcPan, BorderLayout.WEST);
        add(verifyShowPan, BorderLayout.CENTER);
    }
}

//package com.mycompany.efficitool;
//
//import java.awt.BorderLayout;
//import java.awt.CardLayout;
//import java.awt.Color;
//import java.awt.Container;
//import java.awt.Dimension;
//import java.awt.Font;
//import java.awt.event.ActionEvent;
//import java.awt.event.ActionListener;
//import javax.swing.JButton;
//import javax.swing.JPanel;
//
//public class VerifyPanel extends JPanel {
//    
//    private BorderLayout bLayout;
//    private CardLayout verifyShowPanLayout;
//    private JPanel verifyAcPan, verifyShowPan;
//    private JButton logInBtn, signUpBtn;
//    private Font font;
//
//    public VerifyPanel(Container container, CardLayout containerLayout) {
//        bLayout = new BorderLayout(0, 200);
//        setLayout(bLayout);
//        setSize(1280, 720);
//        setBackground(Color.red);
//        
//        font = new Font("Arial", Font.BOLD, 22);
//        Color customColor1 = Color.decode("#086288");
//        Color customColor2 = Color.decode("#FFEFC4");
//        // Left Action Panel
//        verifyAcPan = new JPanel();
//        verifyAcPan.setPreferredSize(new Dimension(250, 0));
//        verifyAcPan.setBackground(customColor1);
//        verifyAcPan.setLayout(null);
//
//        logInBtn = new JButton("Log In");
//        logInBtn.setBounds(50, 300, 150, 50);
//        logInBtn.setBackground(customColor2);
//        verifyAcPan.add(logInBtn);
//
//        signUpBtn = new JButton("Sign Up");
//        signUpBtn.setBounds(50, 360, 150, 50);
//        signUpBtn.setBackground(customColor2);
//        verifyAcPan.add(signUpBtn);
//
//        // Right Show Panel
//        verifyShowPanLayout = new CardLayout();
//        verifyShowPan = new JPanel(verifyShowPanLayout);
//        verifyShowPan.setPreferredSize(new Dimension(930, 0));
//        verifyShowPan.setBackground(Color.blue);
//
//        LoginPanel loginPanel = new LoginPanel(container, containerLayout, font);
//        SignUpPanel signUpPanel = new SignUpPanel(font, verifyShowPan, verifyShowPanLayout);
//
//        verifyShowPan.add(loginPanel, "logIn");
//        verifyShowPan.add(signUpPanel, "signUp");
//
//        logInBtn.addActionListener(new ActionListener() {
//            public void actionPerformed(ActionEvent e) {
//                verifyShowPanLayout.show(verifyShowPan, "logIn");
//            }
//        });
//
//        signUpBtn.addActionListener(new ActionListener() {
//            public void actionPerformed(ActionEvent e) {
//                verifyShowPanLayout.show(verifyShowPan, "signUp");
//            }
//        });
//
//        add(verifyAcPan, BorderLayout.WEST);
//        add(verifyShowPan, BorderLayout.CENTER);
//    }
//}