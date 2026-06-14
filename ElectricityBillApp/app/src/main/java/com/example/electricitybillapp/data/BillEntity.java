package com.example.electricitybillapp.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "bills")
public class BillEntity {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String month;
    private int units;
    private double totalCharges;
    private double rebatePercent;
    private double finalCost;

    public BillEntity(String month, int units, double totalCharges, double rebatePercent, double finalCost) {
        this.month = month;
        this.units = units;
        this.totalCharges = totalCharges;
        this.rebatePercent = rebatePercent;
        this.finalCost = finalCost;
    }

    public int getId() { return id; }
    public String getMonth() { return month; }
    public int getUnits() { return units; }
    public double getTotalCharges() { return totalCharges; }
    public double getRebatePercent() { return rebatePercent; }
    public double getFinalCost() { return finalCost; }

    public void setId(int id) { this.id = id; }
    public void setMonth(String month) { this.month = month; }
    public void setUnits(int units) { this.units = units; }
    public void setTotalCharges(double totalCharges) { this.totalCharges = totalCharges; }
    public void setRebatePercent(double rebatePercent) { this.rebatePercent = rebatePercent; }
    public void setFinalCost(double finalCost) { this.finalCost = finalCost; }
}