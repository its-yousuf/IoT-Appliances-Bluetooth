package com.example.bluetoothdummy.models;

public class ValueModel {
    private String value;
    private HeadingUnitModel headingUnitModel;

    public ValueModel(String value, HeadingUnitModel headingUnitModel) {
        this.value = value;
        this.headingUnitModel = headingUnitModel;
    }

    public String getValue() {
        return value;
    }

    public HeadingUnitModel getHeadingUnitModel() {
        return headingUnitModel;
    }
}
