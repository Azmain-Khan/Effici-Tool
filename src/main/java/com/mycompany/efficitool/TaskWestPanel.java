package com.mycompany.efficitool;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;

public class TaskWestPanel extends JPanel{
    
    Color customColor = Color.decode("#537D90");
    Color customColor1 = Color.decode("#086288");
    Color customColor2 = Color.decode("#0B6477");
    private BoxLayout box1;
    private JLayeredPane layerPan;
    private CardLayout cL;
    private FlowLayout fL;
    private JPanel up, Timer, foreGroundPan, bgPan;
    private JButton pomo, countD, countU, popUp;
    private DistractionNotePanel dnPan;
    private CountDownPanel cdPan;
    private PomodoroPanel pomoPan;
    private CountUpPanel cuPan;
    
    public TaskWestPanel()
    {
        setPreferredSize(new Dimension(450, 0));
        setBackground(customColor1);
        box1 = new BoxLayout(this,BoxLayout.Y_AXIS);
        CardLayout cL = new CardLayout();
        setLayout(box1);
        
        // Use BorderLayout for 'up' so dnPan fills the panel completely
        up = new JPanel(new BorderLayout());
        up.setBackground(customColor);
        up.setPreferredSize(new Dimension(0, 450));
        up.setBorder(BorderFactory.createLineBorder(customColor2, 2));
        
        dnPan = new DistractionNotePanel();
        Border lineBorder = BorderFactory.createLineBorder(Color.BLACK, 2);
        TitledBorder titledBorder = BorderFactory.createTitledBorder(lineBorder, "Quick Notes");
        titledBorder.setTitleJustification(TitledBorder.CENTER);
        titledBorder.setTitleFont(new Font("SansSerif", Font.BOLD, 16));
        titledBorder.setTitleColor(Color.DARK_GRAY);
        dnPan.setBorder(titledBorder);
        
        up.add(dnPan, BorderLayout.CENTER);
        add(up);
        
        Timer = new JPanel();
        Timer.setBackground(customColor1);
        Timer.setPreferredSize(new Dimension(450, 350));
        Timer.setMinimumSize(new Dimension(450, 350));
        Timer.setMaximumSize(new Dimension(450, 350));
        Timer.setBorder(BorderFactory.createLineBorder(customColor2, 2));
        Timer.setLayout(null); // Use null layout to allow JLayeredPane positioning
        add(Timer);
        
        layerPan = new JLayeredPane();
        layerPan.setBounds(2, 2, 446, 346); // Size to fit inside timerPanel
        
        pomo = new JButton("PM");
        pomo.setPreferredSize(new Dimension(55, 35));
        
        
        countD = new JButton("CD");
        countD.setPreferredSize(new Dimension(55, 35));
        
        countU = new JButton("CU");
        countU.setPreferredSize(new Dimension(55, 35));
        
        popUp = new JButton("PO");
        popUp.setPreferredSize(new Dimension(55, 35));
        
        foreGroundPan = new JPanel();
        FlowLayout fL = new FlowLayout(FlowLayout.CENTER);
        foreGroundPan.setLayout(fL);
        foreGroundPan.setBackground(Color.CYAN);
        foreGroundPan.setBounds(22,22,400,45);
        foreGroundPan.add(pomo);
        foreGroundPan.add(countD);
        foreGroundPan.add(countU);
        foreGroundPan.add(popUp);
        
        
        
        bgPan = new JPanel(cL);
        bgPan.setBackground(Color.WHITE);
        bgPan.setBounds(0, 0, 446, 346); // <-- CRITICAL: Gives the card panel its size
        //bgPan.setBorder(BorderFactory.createLineBorder(customColor2, 2));
        
        Border lineBorder2 = BorderFactory.createLineBorder(Color.BLACK, 2);
        TitledBorder titledBorder2 = BorderFactory.createTitledBorder(lineBorder2, "Time Utility Tools");
        titledBorder2.setTitleJustification(TitledBorder.LEFT);
        titledBorder2.setTitleFont(new Font("SansSerif", Font.BOLD, 16));
        titledBorder2.setTitleColor(Color.DARK_GRAY);
        
        pomoPan = new PomodoroPanel();
        pomoPan.setBackground(customColor);
        pomoPan.setBorder(titledBorder2);
        cdPan = new CountDownPanel();
        cdPan.setBackground(customColor);
        cdPan.setBorder(titledBorder2);
        cuPan = new CountUpPanel();
        cuPan.setBackground(customColor);
        cuPan.setBorder(titledBorder2);
        
        bgPan.add(pomoPan, "pomo");
        bgPan.add(cdPan, "cdPan");
        bgPan.add(cuPan, "cuPan");
        // Force CardLayout to display the initial card
        cL.show(bgPan, "pomo");
        
        pomo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cL.show(bgPan, "pomo");
                bgPan.revalidate();
                bgPan.repaint();
            }
        });
        countD.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cL.show(bgPan, "cdPan");
                bgPan.revalidate();
                bgPan.repaint();
            }
        });
        countU.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cL.show(bgPan, "cuPan");
                bgPan.revalidate();
                bgPan.repaint();
            }
        });
        popUp.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new TimeAssistant().setVisible(true);
            }
        });
        
        layerPan.add(bgPan, JLayeredPane.DEFAULT_LAYER);
        layerPan.add(foreGroundPan, JLayeredPane.PALETTE_LAYER);
        
        Timer.add(layerPan);
    }
}
