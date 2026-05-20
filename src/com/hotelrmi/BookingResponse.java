package com.hotelrmi;
import java.io.Serializable;
//Κάνει implements Serializable για να μπορεί να ταξιδέψει μέσω δικτύου.

public class BookingResponse implements Serializable  {

    private static final long serialVersionID = 1L;

    //Μεταβλητή επιτυχίας
    private boolean success;
    //Έλεγχος μερικής διαθεσιμότητας
    private boolean partialAvailable;
    //Αριθμός διαθέσιμων δωματίων
    private int availableRooms;
    //Συνολικό κόστος κράτησης
    private int totalCost;
    //Μήνυμα προς τον client
    private String message;

    //Setter
    BookingResponse(boolean success,boolean partialAvailable,int availableRooms,int totalCost,String message){
        this.success = success;
        this.partialAvailable = partialAvailable;
        this.availableRooms = availableRooms;
        this.totalCost = totalCost;
        this.message = message;
    }

    //Getters
    public boolean isSuccess(){
        return  success;
    }

    public boolean isPartialAvailable(){
        return partialAvailable;
    }

    public int getAvailableRooms(){
        return availableRooms;
    }

    public int getTotalCost(){
        return totalCost;
    }

    public String getMessage(){
        return message;
    }

}