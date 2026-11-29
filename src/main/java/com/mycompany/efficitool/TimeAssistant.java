package com.mycompany.efficitool;

import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;

public class TimeAssistant extends JFrame {
    
    Color customColor = Color.decode("#537D90");
    Color customColor1 = Color.decode("#086288");
    Color customColor2 = Color.decode("#0B6477");
    
    private PomodoroPanel pomoPan;
    private CountDownPanel cdPan;
    private CountUpPanel cuPan;
    
    public TimeAssistant() {
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(465, 388);
        setLocationRelativeTo(null);
        setTitle("TimeAssistant");
        setResizable(false);
        
        // FIX: Pass getContentPane() to BoxLayout
        getContentPane().setLayout(new BoxLayout(getContentPane(), BoxLayout.Y_AXIS));
        
        JPanel Timer = new JPanel();
        Timer.setBackground(customColor1);
        Timer.setPreferredSize(new Dimension(450, 350));
        Timer.setMinimumSize(new Dimension(450, 350));
        Timer.setMaximumSize(new Dimension(450, 350));
        Timer.setBorder(BorderFactory.createLineBorder(customColor2, 2));
        Timer.setLayout(null); // Use null layout to allow JLayeredPane positioning
        getContentPane().add(Timer); // FIX: Add to content pane explicitly
        
        JLayeredPane layerPan = new JLayeredPane();
        layerPan.setBounds(2, 2, 446, 346); // Size to fit inside timerPanel
        
        JButton pomo = new JButton("PM");
        pomo.setPreferredSize(new Dimension(55, 35));
        
        JButton countD = new JButton("CD");
        countD.setPreferredSize(new Dimension(55, 35));
        
        JButton countU = new JButton("CU");
        countU.setPreferredSize(new Dimension(55, 35));
        
        JPanel foreGroundPan = new JPanel();
        FlowLayout fL = new FlowLayout(FlowLayout.CENTER);
        foreGroundPan.setLayout(fL);
        foreGroundPan.setBackground(Color.CYAN);
        foreGroundPan.setBounds(22, 10, 400, 45);
        foreGroundPan.add(pomo);
        foreGroundPan.add(countD);
        foreGroundPan.add(countU);
        
        CardLayout cL = new CardLayout();
        JPanel bgPan = new JPanel(cL);
        bgPan.setBackground(Color.WHITE);
        bgPan.setBounds(0, 0, 446, 346);
        
        pomoPan = new PomodoroPanel();
        pomoPan.setBackground(customColor);
        cdPan = new CountDownPanel();
        cdPan.setBackground(customColor);
        cuPan = new CountUpPanel();
        cuPan.setBackground(customColor);
        
        bgPan.add(pomoPan, "pomo");
        bgPan.add(cdPan, "cdPan");
        bgPan.add(cuPan, "cuPan");
        cL.show(bgPan, "pomo");
        
        pomo.addActionListener(e -> {
            cL.show(bgPan, "pomo");
            bgPan.revalidate();
            bgPan.repaint();
        });
        countD.addActionListener(e -> {
            cL.show(bgPan, "cdPan");
            bgPan.revalidate();
            bgPan.repaint();
        });
        countU.addActionListener(e -> {
            cL.show(bgPan, "cuPan");
            bgPan.revalidate();
            bgPan.repaint();
        });
        
        layerPan.add(bgPan, JLayeredPane.DEFAULT_LAYER);
        layerPan.add(foreGroundPan, JLayeredPane.PALETTE_LAYER);
        
        Timer.add(layerPan);
    }
    
    @Override
    public void dispose() {
        // Stop all timers to prevent background JOptionPane popups after window closes
        if (pomoPan != null) pomoPan.stopTimer();
        if (cdPan != null) cdPan.stopTimer();
        if (cuPan != null) cuPan.stopTimer();
        
        super.dispose();
    }
}
