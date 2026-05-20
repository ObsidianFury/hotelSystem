package com.hotelrmi;
import java.rmi.*;


public interface HRInterface extends Remote {

    //Επιστρέφει τα διαθέσιμα δωμάτια
    String list() throws RemoteException;
    //Επιστρέφει αντικείμενο BookingResponse για την κράτηση δωματίων και περίπτωση μερικής διαθεσιμότητας
    BookingResponse book(String type, int number, String name) throws RemoteException;

    //Επιστρέφει τη λίστα με τους πελάτες και τις κρατήσεις τους
    String guests() throws RemoteException;

    //Ακυρώνει κρατήσεις και επιστρέφει τα υπόλοιπα δωμάτια ή μήνυμα αποτυχίας
    String cancel(String type, int number, String name) throws RemoteException;


    //Εγγράφει έναν πελάτη για να λάβει ειδοποίηση όταν ελευθερωθεί το δωμάτιο που θέλει
    void subscribeForNotifications(String type, ClientNotificationInterface clientRef) throws RemoteException;
}
