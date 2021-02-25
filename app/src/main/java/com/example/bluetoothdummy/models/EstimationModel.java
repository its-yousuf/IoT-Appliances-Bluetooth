package com.example.bluetoothdummy.models;

public class EstimationModel {
    private int rupees, unit;
    private double rate;

    public EstimationModel(int rupees, double rate, int unit) {
        this.rupees = rupees;
        this.rate = rate;
        this.unit = unit;
    }

    public int getRupees() {
        return rupees;
    }

    public double getRate() {
        return rate;
    }

    public int getUnit() {
        return unit;
    }
}
