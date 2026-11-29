package com.mycompany.efficitool;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

public class PlayerPanel extends JPanel{
    
    private JButton prev, playPause, next, quit, reset, choose;
    private Clip clip;
    private String filePath;
    private File file;
    
    public PlayerPanel() throws LineUnavailableException {
        setPreferredSize(new Dimension(200, 60));
        //setLayout(null);
        Color customColor1 = Color.decode("#0B6477");
        Color customColor2 = Color.decode("#FFEFC4");
        setBackground(customColor2);
        
        filePath = "D:\\VICE CITY GAME\\Audio\\bnk3_3b.wav";
        file = new File(filePath);
        
        
        try
        {
            if (!file.exists()) {
                System.err.println("Audio file not found at: " + filePath);
            } 
            else 
            {
                // Use try-with-resources so the audio stream closes automatically
                try (AudioInputStream audioStream = AudioSystem.getAudioInputStream(file)) 
                {
                    clip = AudioSystem.getClip();
                    clip.open(audioStream);
                }
            }
        }
        catch(FileNotFoundException e){
            
        }
        catch(UnsupportedAudioFileException e){
            
        }
        catch(LineUnavailableException e){
            
        }
        catch(IOException e){
            
        }
        catch(Exception e){
            // THIS WILL NOW PRINT THE REAL ERROR TO YOUR CONSOLE IF IT FAILS AGAIN
            e.printStackTrace();
        }
        
        
        prev = new JButton("⏮️");
        prev.setPreferredSize(new Dimension(50, 40));
        prev.setMaximumSize(new Dimension(50, 40));
        prev.setBackground(customColor2);
        add(prev);
        
        /*
        play = new JButton("▶️");
        play.setPreferredSize(new Dimension(50, 40));
        play.setMaximumSize(new Dimension(50, 40));
        play.setBackground(customColor2);
        play.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                
                if (clip != null) 
                {
                    clip.start();
                } 
                else 
                {
                    JOptionPane.showMessageDialog(PlayerPanel.this, "Audio clip is not loaded!");
                }
            }
        });
        add(play);
        
        
        pause = new JButton("||"); //⏸️
        pause.setPreferredSize(new Dimension(50, 40));
        pause.setMaximumSize(new Dimension(50, 40));
        pause.setBackground(customColor2);
        pause.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                
                if (clip != null) 
                {
                    clip.stop();
                }
            }
        });
        add(pause);
        */
        
        // --- SINGLE TOGGLE BUTTON FOR PLAY / PAUSE ---
        playPause = new JButton("▶️");
        playPause.setPreferredSize(new Dimension(45, 40));
        playPause.setFocusPainted(false);
        playPause.setBackground(customColor2);
        playPause.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (clip != null) {
                    if (clip.isRunning()) {
                        // If it's playing, pause it and change icon to Play
                        clip.stop();
                        playPause.setText("▶️");
                    } else {
                        // If it's paused/stopped, play it and change icon to Pause
                        clip.start();
                        playPause.setText("||"); //⏸️
                    }
                } else {
                    JOptionPane.showMessageDialog(PlayerPanel.this, "Audio clip is not loaded!");
                }
            }
        });
        add(playPause);
        
        next = new JButton("⏭");
        next.setPreferredSize(new Dimension(50, 40));
        next.setMaximumSize(new Dimension(50, 40));
        next.setBackground(customColor2);
        add(next);
        
        quit = new JButton("⏹️");
        quit.setPreferredSize(new Dimension(50, 40));
        quit.setMaximumSize(new Dimension(50, 40));
        quit.setBackground(customColor2);
        quit.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                
                if (clip != null) 
                {
                    clip.stop();
                    clip.setMicrosecondPosition(0);
                }
            }
        });
        add(quit);
        
        reset = new JButton("🔄");
        reset.setPreferredSize(new Dimension(50, 40));
        reset.setMaximumSize(new Dimension(50, 40));
        reset.setBackground(customColor2);
        reset.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                
                if (clip != null) 
                {
                    clip.setMicrosecondPosition(0);
                }
            }
        });
        add(reset);
        choose = new JButton();
        
    }
    
    // Called automatically by Swing when the panel is removed/destroyed (e.g., Logout)
    @Override
    public void removeNotify() {
        super.removeNotify();
        stopAudio();
    }
    
    public void stopAudio() {
        if (clip != null) {
            try {
                clip.stop();
                clip.flush();
                clip.close();
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                clip = null; // Clear reference so it reloads cleanly on next login
            }
        }
    }
}
