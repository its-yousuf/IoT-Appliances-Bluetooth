package com.example.bluetoothdummy.models;

import java.io.Serializable;

public class ApplianceModel implements Serializable {
    private int id, applianceImage, identifier_on, identifier_off, identifier_extra, identifier_startTime, identifier_endTime, identifier_unit_peek;
    private String applianceName;

    public ApplianceModel(int id, int applianceImage, String applianceName, int identifier_on, int identifier_off, int identifier_extra, int identifier_startTime, int identifier_endTime, int identifier_unit_peek) {
        this.id = id;
        this.applianceImage = applianceImage;
        this.applianceName = applianceName;
        this.identifier_on = identifier_on;
        this.identifier_off = identifier_off;
        this.identifier_extra = identifier_extra;
        this.identifier_startTime = identifier_startTime;
        this.identifier_endTime = identifier_endTime;
        this.identifier_unit_peek = identifier_unit_peek;
    }

    public int getId() {
        return id;
    }

    public int getApplianceImage() {
        return applianceImage;
    }

    public String getApplianceName() {
        return applianceName;
    }

    public int getIdentifier_on() {
        return identifier_on;
    }

    public int getIdentifier_off() {
        return identifier_off;
    }

    public int getIdentifier_extra() {
        return identifier_extra;
    }

    public int getIdentifier_startTime() {
        return identifier_startTime;
    }

    public int getIdentifier_endTime() {
        return identifier_endTime;
    }

    public int getIdentifier_unit_peak() {
        return identifier_unit_peek;
    }
}
