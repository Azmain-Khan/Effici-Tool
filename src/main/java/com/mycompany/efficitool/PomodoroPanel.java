package com.mycompany.efficitool;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.Timer;

public class PomodoroPanel extends JPanel{
    
private Color customColor = Color.decode("#537D90");
    private JButton startBtn, time, pause;
    private int check = 1;
    private int totalTime = 1500;
    private int remainingTime = totalTime;
    private Timer timer;
    
    public PomodoroPanel() {
        setBackground(customColor);
        setLayout(null); // Use null layout for precise button placement
        
        // Initialize the Timer
        timer = new Timer(1000, e -> {
            if (remainingTime > 0) {
                remainingTime--;
                repaint(); 
            } else {
                timer.stop();
                //pause.setVisible(false);
                startBtn.setVisible(true);
                startBtn.setEnabled(true);
                if(check == 1)
                {
                    check++;
                    totalTime = 300;
                }
                else
                {
                    check--;
                    totalTime = 1500; //1500
                }
                //time.setEnabled(true); // Re-enable time selection button when finished
                JOptionPane.showMessageDialog(PomodoroPanel.this, "Time's up!");
                // FIX: Update remainingTime and repaint immediately so the UI reflects the new session
                remainingTime = totalTime;
                repaint();
            }
        });
        
        // Create the Start Button
        startBtn = new JButton("Start Timer");
        startBtn.setFocusPainted(false);
        startBtn.setFocusable(false); // <--- Add this line!
        startBtn.setBorder(javax.swing.BorderFactory.createLineBorder(new Color(180, 180, 180), 1)); // Clean initial border
        startBtn.addActionListener(e -> {
            if (remainingTime <= 0) {
                remainingTime = totalTime;
            }
            startBtn.setVisible(false);
            //pause.setVisible(true);
            //time.setEnabled(false);
            timer.start();
        });

        add(startBtn);
        
        /*
        time = new JButton("🔄");
        time.setFocusPainted(false);
        time.addActionListener(e -> {
            String str = JOptionPane.showInputDialog(this, "Add timer (seconds): ");
            try {
                if (str != null) {
                    this.totalTime = Integer.parseInt(str.trim());
                }
            } catch (NumberFormatException f) {
                this.totalTime = 10; // Default if input is invalid
            }
            this.remainingTime = totalTime;
            repaint();
        });
        add(time);
        
        pause = new JButton("Pause Timer");
        pause.setFocusPainted(false);
        pause.setVisible(false); // Hidden by default until timer starts
        pause.addActionListener(e -> {
            timer.stop();
            pause.setVisible(false);
            startBtn.setVisible(true);
            startBtn.setEnabled(true);
            time.setEnabled(true);
        });
        add(pause);
        */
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

        // Use the exact same sizing/positioning logic as paintComponent
        int margin = 30;
        int bottomReserved = 50; 
        int baseSize = Math.min(getWidth() - (margin * 2), getHeight() - bottomReserved - margin);
        int size = (int) (baseSize * 0.70); 
        int y = ((getHeight() - bottomReserved - size) / 2) + 35; //Change the height of button here

        // Position the button right below the circle (+ 12 pixels gap)
        int btnWidth = 110;
        int btnHeight = 30;
        int btnX = (getWidth() - btnWidth) / 2;
        int btnY = y + size + 20; 
        
        startBtn.setBounds(btnX, btnY, btnWidth, btnHeight);
        /*
        pause.setBounds(btnX, btnY, btnWidth, btnHeight);
        
        // Position the time button in the top-right corner (15px padding)
        int timeWidth = 45;
        int timeHeight = 30;
        int timeX = getWidth() - timeWidth - 15;
        int timeY = 65;
        time.setBounds(timeX, timeY, timeWidth+8, timeHeight);
        */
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
        int y = ((getHeight() - bottomReserved - size) / 2) + 35; //Change the height of clock here

        // 1. Draw the background circle
        g2d.setStroke(new BasicStroke(10));
        g2d.setColor(new Color(230, 230, 230));
        g2d.drawOval(x, y, size, size);

        // 2. Draw the colorful countdown border arc
        int angle = (int) (((double) remainingTime / totalTime) * 360);
        g2d.setColor(new Color(52, 152, 219)); 
        g2d.drawArc(x, y, size, size, 90, angle);

        // 3. Format time: show Minutes:Seconds if >= 60 seconds, otherwise show only seconds
        String text;
        if (remainingTime >= 60) {
            int minutes = remainingTime / 60;
            int seconds = remainingTime % 60;
            text = String.format("%d:%02d", minutes, seconds);
        } else {
            text = String.valueOf(remainingTime);
        }

        // 4. Draw the text centered in the circle
        g2d.setFont(new Font("Arial", Font.BOLD, 36));
        g2d.setColor(Color.DARK_GRAY);
        FontMetrics fm = g2d.getFontMetrics();
        int textX = (getWidth() - fm.stringWidth(text)) / 2;
        int textY = y + (size / 2) + (fm.getAscent() / 4);
        g2d.drawString(text, textX, textY);
    }
}
