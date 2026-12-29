package com.example.livestock;

import java.util.ArrayList;

public class Vet_Report_Model {
    public int reportId;

    public String animal, symptoms, number, date, location, status;
    public ArrayList<String> photoPaths;

    public Vet_Report_Model(int reportId, String animal, String symptoms, String number,
                       String date,String location, String status, ArrayList<String> photos) {

        this.reportId = reportId;
        this.animal = animal;
        this.symptoms = symptoms;
        this.number = number;
        this.date = date;
        this.location = location;
        this.status = status;
        this.photoPaths = photos;
    }
}
