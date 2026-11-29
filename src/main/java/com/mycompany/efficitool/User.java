package com.mycompany.efficitool;

import java.io.Serializable;
import java.util.ArrayList;
public class User implements Serializable{   
    private static final long serialVersionUID = 1L;   
    private final String username;
    private final String password;
    private final String name;
    private int studyTime = 120;
    private boolean log_status = false;
    private boolean task_del_status = false;
    private ArrayList<TaskObject> taskObjects;
    private ArrayList<TaskObject> completeTasks;
    private ArrayList<TaskObject> incompleteTasks;
     
    public String getName()
    {
        return name;
    }  
    
    public String getUsername()
    {
        return username;
    }
    public String getPassword()
    {
        return password;
    }
    
    public boolean getLog_status()
    {
        return log_status;
    }

    public boolean getTask_del_status() {
        return task_del_status;
    }
    
    public ArrayList<TaskObject> getTaskObjects() {
        if (taskObjects == null) 
        {
        taskObjects = new ArrayList<>(); // Prevents NullPointerException if loading an old user save file
        }
        return taskObjects;
    }

    public ArrayList<TaskObject> getCompleteTasks() {
        if (completeTasks == null) {
            completeTasks = new ArrayList<>();       // <--- Null-safety for old save files
        }
        return completeTasks;
    }

    public ArrayList<TaskObject> getIncompleteTasks() {
        return incompleteTasks;
    }

    public int getStudyTime() {
        return studyTime;
    }
    
    public User(String username, String password, String name, int studyTime)
    {
        this.username = username;
        this.password = password;
        this.name = name;
        this.studyTime = studyTime;
        
        this.taskObjects = new ArrayList<>();
        this.completeTasks = new ArrayList<>();
        this.incompleteTasks = new ArrayList<>();
    }
    
    public void setLog_status(boolean log_status) {
        this.log_status = log_status;
    }

    public void setTask_del_status(boolean task_del_status) {
        this.task_del_status = task_del_status;
    }

    public void setTaskObjects(ArrayList<TaskObject> taskObjects) {
        this.taskObjects = taskObjects;
    }

    public void setCompleteTasks(ArrayList<TaskObject> completeTasks) {
        this.completeTasks = completeTasks;
    }

    public void setIncompleteTasks(ArrayList<TaskObject> incompleteTasks) {
        this.incompleteTasks = incompleteTasks;
    }

    public void setStudyTime(int studyTime) {
        this.studyTime = studyTime;
    }
    
}
