package com.mycompany.efficitool;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class TaskObject implements Serializable, Comparable<TaskObject>{
    private static final long serialVersionUID = 1L;   
    private int ewt, rpt, fvt, r, g, b;
    private double sf=1, avt, remainingTime;
    private String name;
    private String description;
    private int D_dd, D_mm, D_yy;
    private LocalDateTime start; // Added start time
    private LocalDateTime end;   // Added end time
    private int remainingSeconds = -1; // Tracks progress; -1 means not started yet
    
    // The day this task was completed (marked as done, or its countdown reached 0).
    // It is null for tasks that are not completed, and for tasks that were completed before this field existed.
    // (serialVersionUID stays 1L on purpose: old userdata.dat files still load, and this field is simply null in them.)
    private LocalDate completionDate;
    
    public TaskObject(int ewt, String name, String description, LocalDateTime start, LocalDateTime end, int D_dd, int D_mm, int D_yy, int r, int g, int b) {
        this.ewt = ewt;
        this.name = name;
        this.description = description;
        this.start = start;
        this.end = end;
        this.D_dd = D_dd;
        this.D_mm = D_mm;
        this.D_yy = D_yy;
        this.r = r;
        this.g = g;
        this.b = b;
        rpt = calcRPT(ewt);
        fvt = ewt+rpt;
        avt = fvt*sf;
        remainingTime = fvt;
        
    }
    
    // Backwards-compatible constructor (now safely initializes start & end so they are NEVER null)
    public TaskObject(int ewt, String name, String description, int D_dd, int D_mm, int D_yy, int r, int g, int b) {
        this.ewt = ewt;
        this.name = name;
        this.description = description;
        this.D_dd = D_dd;
        this.D_mm = D_mm;
        this.D_yy = D_yy;
        this.r = r;
        this.g = g;
        this.b = b;
        rpt = calcRPT(ewt);
        fvt = ewt+rpt;
        avt = fvt*sf;
        remainingTime = fvt;
        
        // Prevent null pointer by generating default start/end from deadline date
        this.start = LocalDateTime.of(D_yy, D_mm, D_dd, 9, 0);
        this.end = this.start.plusMinutes(ewt);
    }
    
    private int calcRPT(int ewt)
    {
        int r = ewt/5;
        return r;
    }
    
    @Override
    public int compareTo(TaskObject other) {
        return this.start.compareTo(other.start);
    }
    
    // Getters and Setters for start and end
    public LocalDateTime getStart() 
    { 
        return start; 
    }
    
    public void setStart(LocalDateTime start) 
    { 
        this.start = start;
        this.D_dd = start.getDayOfMonth();
        this.D_mm = start.getMonthValue();
        this.D_yy = start.getYear();
    }

    public LocalDateTime getEnd() 
    { 
        return end; 
    }
    
    public void setEnd(LocalDateTime end) 
    { 
        this.end = end; 
    }
    
    // Completion date (null = not completed, or completed before dates were recorded)
    public LocalDate getCompletionDate() {
        return completionDate;
    }

    public void setCompletionDate(LocalDate completionDate) {
        this.completionDate = completionDate;
    }
    
    public int getEwt() {
        return ewt;
    }

    public int getRpt() {
        return rpt;
    }

    public int getFvt() {
        return fvt;
    }

    public double getSf() {
        return sf;
    }

    public double getAvt() {
        return avt;
    }

    public int getD_dd() {
        return D_dd;
    }

    public int getD_mm() {
        return D_mm;
    }

    public int getD_yy() {
        return D_yy;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public double getRemainingTime() {
        return remainingTime;
    }

    public int getR() {
        return r;
    }

    public int getG() {
        return g;
    }

    public int getB() {
        return b;
    }

    public int getRemainingSeconds() {
        return remainingSeconds;
    }
    
    public void setEwt(int ewt) {
        this.ewt = ewt;
    }

    public void setRpt(int rpt) {
        this.rpt = rpt;
    }

    public void setSf(double sf) {
        this.sf = sf;
    }

    public void setAvt(double avt) {
        this.avt = avt;
    }

    public void setD_dd(int D_dd) {
        this.D_dd = D_dd;
    }

    public void setD_mm(int D_mm) {
        this.D_mm = D_mm;
    }

    public void setD_yy(int D_yy) {
        this.D_yy = D_yy;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setRemainingTime(double remainingTime) {
        this.remainingTime = remainingTime;
    }

    public void setRemainingSeconds(int remainingSeconds) {
        this.remainingSeconds = remainingSeconds;
    }
    
    public void setR(int r) {
        this.r = r;
    }

    public void setG(int g) {
        this.g = g;
    }

    public void setB(int b) {
        this.b = b;
    }
    
    
}


//package com.mycompany.efficitool;
//
//import java.io.Serializable;
//import java.time.LocalDateTime;
//
//public class TaskObject implements Serializable, Comparable<TaskObject>{
//    private static final long serialVersionUID = 1L;   
//    private int ewt, rpt, fvt, r, g, b;
//    private double sf=1, avt, remainingTime;
//    private String name;
//    private String description;
//    private int D_dd, D_mm, D_yy;
//    private LocalDateTime start; // Added start time
//    private LocalDateTime end;   // Added end time
//    private int remainingSeconds = -1; // Tracks progress; -1 means not started yet
//    
//    public TaskObject(int ewt, String name, String description, LocalDateTime start, LocalDateTime end, int D_dd, int D_mm, int D_yy, int r, int g, int b) {
//        this.ewt = ewt;
//        this.name = name;
//        this.description = description;
//        this.start = start;
//        this.end = end;
//        this.D_dd = D_dd;
//        this.D_mm = D_mm;
//        this.D_yy = D_yy;
//        this.r = r;
//        this.g = g;
//        this.b = b;
//        rpt = calcRPT(ewt);
//        fvt = ewt+rpt;
//        avt = fvt*sf;
//        remainingTime = fvt;
//        
//    }
//    
//    // Backwards-compatible constructor (now safely initializes start & end so they are NEVER null)
//    public TaskObject(int ewt, String name, String description, int D_dd, int D_mm, int D_yy, int r, int g, int b) {
//        this.ewt = ewt;
//        this.name = name;
//        this.description = description;
//        this.D_dd = D_dd;
//        this.D_mm = D_mm;
//        this.D_yy = D_yy;
//        this.r = r;
//        this.g = g;
//        this.b = b;
//        rpt = calcRPT(ewt);
//        fvt = ewt+rpt;
//        avt = fvt*sf;
//        remainingTime = fvt;
//        
//        // Prevent null pointer by generating default start/end from deadline date
//        this.start = LocalDateTime.of(D_yy, D_mm, D_dd, 9, 0);
//        this.end = this.start.plusMinutes(ewt);
//    }
//    
//    private int calcRPT(int ewt)
//    {
//        int r = ewt/5;
//        return r;
//    }
//    
//    @Override
//    public int compareTo(TaskObject other) {
//        return this.start.compareTo(other.start);
//    }
//    
//    // Getters and Setters for start and end
//    public LocalDateTime getStart() 
//    { 
//        return start; 
//    }
//    
//    public void setStart(LocalDateTime start) 
//    { 
//        this.start = start;
//        this.D_dd = start.getDayOfMonth();
//        this.D_mm = start.getMonthValue();
//        this.D_yy = start.getYear();
//    }
//
//    public LocalDateTime getEnd() 
//    { 
//        return end; 
//    }
//    
//    public void setEnd(LocalDateTime end) 
//    { 
//        this.end = end; 
//    }
//    
//    public int getEwt() {
//        return ewt;
//    }
//
//    public int getRpt() {
//        return rpt;
//    }
//
//    public int getFvt() {
//        return fvt;
//    }
//
//    public double getSf() {
//        return sf;
//    }
//
//    public double getAvt() {
//        return avt;
//    }
//
//    public int getD_dd() {
//        return D_dd;
//    }
//
//    public int getD_mm() {
//        return D_mm;
//    }
//
//    public int getD_yy() {
//        return D_yy;
//    }
//
//    public String getName() {
//        return name;
//    }
//
//    public String getDescription() {
//        return description;
//    }
//
//    public double getRemainingTime() {
//        return remainingTime;
//    }
//
//    public int getR() {
//        return r;
//    }
//
//    public int getG() {
//        return g;
//    }
//
//    public int getB() {
//        return b;
//    }
//
//    public int getRemainingSeconds() {
//        return remainingSeconds;
//    }
//    
//    public void setEwt(int ewt) {
//        this.ewt = ewt;
//    }
//
//    public void setRpt(int rpt) {
//        this.rpt = rpt;
//    }
//
//    public void setSf(double sf) {
//        this.sf = sf;
//    }
//
//    public void setAvt(double avt) {
//        this.avt = avt;
//    }
//
//    public void setD_dd(int D_dd) {
//        this.D_dd = D_dd;
//    }
//
//    public void setD_mm(int D_mm) {
//        this.D_mm = D_mm;
//    }
//
//    public void setD_yy(int D_yy) {
//        this.D_yy = D_yy;
//    }
//
//    public void setName(String name) {
//        this.name = name;
//    }
//
//    public void setDescription(String description) {
//        this.description = description;
//    }
//
//    public void setRemainingTime(double remainingTime) {
//        this.remainingTime = remainingTime;
//    }
//
//    public void setRemainingSeconds(int remainingSeconds) {
//        this.remainingSeconds = remainingSeconds;
//    }
//    
//    public void setR(int r) {
//        this.r = r;
//    }
//
//    public void setG(int g) {
//        this.g = g;
//    }
//
//    public void setB(int b) {
//        this.b = b;
//    }
//    
//    
//}
