package com.mycompany.efficitool;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

public class DistractionNotePanel extends JPanel {

    Color customColor = Color.decode("#537D90");
    private BorderLayout bLayout;
    private JPanel showPan, sendPan, notePan;
    private JScrollPane jsp;
    private JButton send, Del, allDel;
    private JTextField sendtf;
    
    public DistractionNotePanel() {
        setBackground(customColor);
        setPreferredSize(new Dimension(0, 450));
        
        bLayout = new BorderLayout();
        setLayout(bLayout); // <-- CRITICAL FIX: Set the layout manager!
        
        showPan = new JPanel();
        showPan.setBackground(customColor);
        showPan.setLayout(new BoxLayout(showPan, BoxLayout.Y_AXIS));
        // --- ADDED: Left, right, top, and bottom padding for chat-like margins ---
        showPan.setBorder(BorderFactory.createEmptyBorder(10, 50, 10, 12));
        
        // --- KEY FIX FOR BOTTOM-UP STACKING ---
        // Adding glue at the top pushes everything else down to the bottom initially
        showPan.add(Box.createVerticalGlue());
        
        sendPan = new JPanel();
        sendPan.setLayout(new BoxLayout(sendPan, BoxLayout.X_AXIS));
        
        sendtf = new JTextField();
        // BoxLayout ignores setSize(), use preferred/maximum size instead
        sendtf.setPreferredSize(new Dimension(0, 35));
        sendtf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        
        
        sendPan.add(sendtf);
        
        
        jsp = new JScrollPane(showPan, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        // --- CRITICAL FIX FOR THE WHITE SPACE ---
        jsp.getViewport().setBackground(customColor);
        jsp.setBackground(customColor);
        jsp.setBorder(null); // Optional: removes the default border for a cleaner look
        
        send = new JButton("➤");
        send.setPreferredSize(new Dimension(55, 35));
        send.setMaximumSize(new Dimension(55, 35));
        send.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String text = sendtf.getText().trim();
                
                // FIX 2: Prevent adding empty notes
                if (text.isEmpty()) {
                    return;
                }
                
                // Use BorderLayout for notePan for a clean row structure (Delete on left, Text on center)
                JPanel notePan = new JPanel();
                notePan.setLayout(new BoxLayout(notePan, BoxLayout.X_AXIS));
                notePan.setBackground(customColor);
                
                
                // FIX 3: Ensure notePan stretches horizontally in a Y_AXIS box layout
                notePan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
                notePan.setPreferredSize(new Dimension(0, 40));
                notePan.setAlignmentX(Component.LEFT_ALIGNMENT);
                
                
                JLabel msg = new JLabel("  " + text); 
                msg.setForeground(Color.WHITE);
                msg.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
                
                JButton Del = new JButton("❌");
                Del.setPreferredSize(new Dimension(45, 40));
                
                // FIX 4: Add Action Listener to delete button
                Del.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        showPan.remove(notePan);
                        showPan.revalidate();
                        showPan.repaint();
                    }
                });
                
                notePan.add(Box.createHorizontalStrut(10)); // 12 pixels of spacing
                
                notePan.add(Del);
                notePan.add(Box.createHorizontalStrut(10)); // 12 pixels of spacing
                notePan.add(msg);
                
                showPan.add(notePan);
                showPan.add(Box.createVerticalStrut(5));
                // FIX 5: Clear the text field after sending
                sendtf.setText("");
                
                // FIX 6: Force the UI to refresh so the new note immediately appears
                showPan.revalidate();
                showPan.repaint();
            }
        });
        sendPan.add(send);
        
        add(sendPan, BorderLayout.SOUTH);
        add(jsp, BorderLayout.CENTER);
    }
}