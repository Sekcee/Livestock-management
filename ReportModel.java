package com.example.livestock;

import java.util.ArrayList;

public class ReportModel {

    public String animal, symptoms, number, date, status;
    public ArrayList<String> photoPaths;

    public ReportModel(String animal, String symptoms, String number,
                       String date, String status, ArrayList<String> photos) {

        this.animal = animal;
        this.symptoms = symptoms;
        this.number = number;
        this.date = date;
        this.status = status;
        this.photoPaths = photos;
    }
}
