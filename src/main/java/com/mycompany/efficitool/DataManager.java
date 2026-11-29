
package com.mycompany.efficitool;

import java.io.*;
import java.util.ArrayList;
public class DataManager {
    private static final String FILE_NAME = "userdata.dat";   
    // SAVE: Converts the ArrayList of Users into a file    
    public static void saveUsers(ArrayList<User> users) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(users);
            System.out.println("Data saved successfully.");
        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }
    // LOAD: Reads the file and converts bytes back into an ArrayList
    @SuppressWarnings("unchecked")
    public static ArrayList<User> loadUsers() {
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            return new ArrayList<>(); // Return empty list if no save file exists yet
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            return (ArrayList<User>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error loading data: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}
