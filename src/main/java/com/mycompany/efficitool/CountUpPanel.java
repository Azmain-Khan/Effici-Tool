package com.mycompany.efficitool;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.Timer;

public class CountUpPanel extends JPanel {
    
    private Color customColor = Color.decode("#537D90");
    private JButton startBtn, time, pause;
    private int elapsedTime = 0; 
    private Timer timer;
    
    public CountUpPanel() {
        setBackground(customColor);
        setLayout(null); // Use null layout for precise button placement

        // Initialize the Timer to count up every second
        timer = new Timer(1000, e -> {
            elapsedTime++;
            repaint(); 
        });
        
        // Create the Start Button
        startBtn = new JButton("Start Timer");
        startBtn.setFocusPainted(false);
        startBtn.addActionListener(e -> {
            startBtn.setVisible(false);
            pause.setVisible(true);
            time.setEnabled(false); // Disable reset while running
            timer.start();
        });
        add(startBtn);
        
        // Create the Reset Button ("🔄")
        time = new JButton("🔄");
        time.setFocusPainted(false);
        time.addActionListener(e -> {
            timer.stop();
            elapsedTime = 0;
            startBtn.setVisible(true);
            pause.setVisible(false);
            repaint();
        });
        add(time);
        
        // Create the Pause Button
        pause = new JButton("Pause Timer");
        pause.setFocusPainted(false);
        pause.setVisible(false); // Hidden by default until timer starts
        pause.addActionListener(e -> {
            timer.stop();
            pause.setVisible(false);
            startBtn.setVisible(true);
            startBtn.setEnabled(true);
            time.setEnabled(true); // Re-enable reset when paused
        });
        add(pause);
    }
    
    public void stopTimer() 
    {
        if (timer != null) 
        {
            timer.stop();
        }
    }
    
    @Override
    public void doLayout() {
        super.doLayout();
        if (getWidth() <= 0 || getHeight() <= 0) return;

        int margin = 30;
        int bottomReserved = 50; 
        int baseSize = Math.min(getWidth() - (margin * 2), getHeight() - bottomReserved - margin);
        int size = (int) (baseSize * 0.70); 
        int y = ((getHeight() - bottomReserved - size) / 2) + 35;

        // Position the start/pause buttons right below the display area
        int btnWidth = 110;
        int btnHeight = 30;
        int btnX = (getWidth() - btnWidth) / 2;
        int btnY = y + size + 20; 
        
        startBtn.setBounds(btnX, btnY, btnWidth, btnHeight);
        pause.setBounds(btnX, btnY, btnWidth, btnHeight);
        
        // Position the reset button in the top-right corner
        int timeWidth = 45;
        int timeHeight = 30;
        int timeX = getWidth() - timeWidth - 15;
        int timeY = 65;
        time.setBounds(timeX, timeY+10, timeWidth + 8, timeHeight);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        if (getWidth() <= 0 || getHeight() <= 0) {
            return;
        }

        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int margin = 30;
        int bottomReserved = 50; 
        
        int baseSize = Math.min(getWidth() - (margin * 2), getHeight() - bottomReserved - margin);
        int size = (int) (baseSize * 0.70); 
        
        if (size <= 0) return;

        int x = (getWidth() - size) / 2;
        int y = ((getHeight() - bottomReserved - size) / 2) + 15;

        // Format time: Hours:Minutes:Seconds if >= 1 hour, Minutes:Seconds if >= 1 minute, otherwise seconds
        String text;
        if (elapsedTime >= 3600) 
        {
            int hours = elapsedTime / 3600;
            int minutes = (elapsedTime % 3600) / 60;
            int seconds = elapsedTime % 60;
            text = String.format("%d:%02d:%02d", hours, minutes, seconds);
        } 
        else if (elapsedTime >= 60) 
        {
            int minutes = elapsedTime / 60;
            int seconds = elapsedTime % 60;
            text = String.format("%d:%02d", minutes, seconds);
        } 
        else 
        {
            text = String.valueOf(elapsedTime);
        }

        // Draw the text centered (Font size increased to 48 for a bigger look)
        g2d.setFont(new Font("Arial", Font.BOLD, 48));
        g2d.setColor(Color.DARK_GRAY);
        FontMetrics fm = g2d.getFontMetrics();
        int textX = (getWidth() - fm.stringWidth(text)) / 2;
        int textY = y + (size / 2) + (fm.getAscent() / 3);
        g2d.drawString(text, textX, textY);
    }
}
