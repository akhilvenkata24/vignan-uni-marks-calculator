package com.example.internalcalculator.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "subjects")
public class Subject {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String name;

    // Mid 1 Marks
    private double mid1PreT1; // out of 10
    private double mid1T1;    // out of 20
    private double mid1T2;    // out of 5
    private double mid1T3;    // out of 5
    private double mid1T4;    // out of 20
    private double mid1T5A1;  // assignment 1
    private double mid1T5A2;  // assignment 2
    private double mid1T5A3;  // assignment 3
    private double mid1T5A4;  // assignment 4

    // Mid 2 Marks
    private double mid2PreT1;
    private double mid2T1;
    private double mid2T2;
    private double mid2T3;
    private double mid2T4;
    private double mid2T5A1;
    private double mid2T5A2;
    private double mid2T5A3;
    private double mid2T5A4;

    public Subject(String name) {
        this.name = name;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getMid1PreT1() { return mid1PreT1; }
    public void setMid1PreT1(double mid1PreT1) { this.mid1PreT1 = mid1PreT1; }
    public double getMid1T1() { return mid1T1; }
    public void setMid1T1(double mid1T1) { this.mid1T1 = mid1T1; }
    public double getMid1T2() { return mid1T2; }
    public void setMid1T2(double mid1T2) { this.mid1T2 = mid1T2; }
    public double getMid1T3() { return mid1T3; }
    public void setMid1T3(double mid1T3) { this.mid1T3 = mid1T3; }
    public double getMid1T4() { return mid1T4; }
    public void setMid1T4(double mid1T4) { this.mid1T4 = mid1T4; }
    public double getMid1T5A1() { return mid1T5A1; }
    public void setMid1T5A1(double mid1T5A1) { this.mid1T5A1 = mid1T5A1; }
    public double getMid1T5A2() { return mid1T5A2; }
    public void setMid1T5A2(double mid1T5A2) { this.mid1T5A2 = mid1T5A2; }
    public double getMid1T5A3() { return mid1T5A3; }
    public void setMid1T5A3(double mid1T5A3) { this.mid1T5A3 = mid1T5A3; }
    public double getMid1T5A4() { return mid1T5A4; }
    public void setMid1T5A4(double mid1T5A4) { this.mid1T5A4 = mid1T5A4; }

    public double getMid2PreT1() { return mid2PreT1; }
    public void setMid2PreT1(double mid2PreT1) { this.mid2PreT1 = mid2PreT1; }
    public double getMid2T1() { return mid2T1; }
    public void setMid2T1(double mid2T1) { this.mid2T1 = mid2T1; }
    public double getMid2T2() { return mid2T2; }
    public void setMid2T2(double mid2T2) { this.mid2T2 = mid2T2; }
    public double getMid2T3() { return mid2T3; }
    public void setMid2T3(double mid2T3) { this.mid2T3 = mid2T3; }
    public double getMid2T4() { return mid2T4; }
    public void setMid2T4(double mid2T4) { this.mid2T4 = mid2T4; }
    public double getMid2T5A1() { return mid2T5A1; }
    public void setMid2T5A1(double mid2T5A1) { this.mid2T5A1 = mid2T5A1; }
    public double getMid2T5A2() { return mid2T5A2; }
    public void setMid2T5A2(double mid2T5A2) { this.mid2T5A2 = mid2T5A2; }
    public double getMid2T5A3() { return mid2T5A3; }
    public void setMid2T5A3(double mid2T5A3) { this.mid2T5A3 = mid2T5A3; }
    public double getMid2T5A4() { return mid2T5A4; }
    public void setMid2T5A4(double mid2T5A4) { this.mid2T5A4 = mid2T5A4; }

    public double calculateMid1Total() {
        double preT1 = (mid1PreT1 / 10.0) * 6.0;
        double t1 = (mid1T1 / 20.0) * 8.0;
        double t2 = (mid1T2 / 5.0) * 3.0;
        double t3 = (mid1T3 / 5.0) * 3.0;
        double t4 = mid1T4;
        double t5 = (mid1T5A1 + mid1T5A2 + mid1T5A3 + mid1T5A4) / 4.0;
        return preT1 + t1 + t2 + t3 + t4 + t5;
    }

    public double calculateMid2Total() {
        double preT1 = (mid2PreT1 / 10.0) * 6.0;
        double t1 = (mid2T1 / 20.0) * 8.0;
        double t2 = (mid2T2 / 5.0) * 3.0;
        double t3 = (mid2T3 / 5.0) * 3.0;
        double t4 = mid2T4;
        double t5 = (mid2T5A1 + mid2T5A2 + mid2T5A3 + mid2T5A4) / 4.0;
        return preT1 + t1 + t2 + t3 + t4 + t5;
    }

    public double calculateOverallTotal() {
        return (calculateMid1Total() + calculateMid2Total()) / 2.0;
    }
}
