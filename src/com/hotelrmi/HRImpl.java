package com.hotelrmi;
import java.rmi.*;
import java.rmi.server.UnicastRemoteObject;
import java.util.*;

public class HRImpl extends UnicastRemoteObject implements HRInterface {

    //Διαθέσιμα δωμάτια ανα τύπο
    private final Map<String, Integer> availableRooms = new HashMap<>();
    //Τιμές ανα τύπο δωματίου
    private final Map<String, Integer> roomPrices = new HashMap<>();

    //Κρατήσεις πελατών
    private final Map<String, List<String>> guestBookings = new HashMap<>();
    //Συνολικό κόστος ανα πελάτη
    private final Map<String, Integer> guestCosts = new HashMap<>();

    //Λίστα αναμονής
    private final Map<String, List<ClientNotificationInterface>> waitingLists = new HashMap<>();


    public HRImpl() throws RemoteException{
        super();
        //Αρχικοποίηση δεδομένων
        availableRooms.put("A",60);
        roomPrices.put("A",90);
        availableRooms.put("B",50);
        roomPrices.put("B",120);
        availableRooms.put("C",40);
        roomPrices.put("C",150);
        availableRooms.put("D",30);
        roomPrices.put("D",180);
        availableRooms.put("E",20);
        roomPrices.put("E",225);


        //Αρχικοποίηση λίστα αναμονής
        for(String type : availableRooms.keySet()){
            waitingLists.put(type, new ArrayList<>());
        }
    }


    @Override
    public String list() throws RemoteException{
        return availableRooms.get("A") + " δωμάτια τύπου Α - τιμή: 90 Ευρώ τη βραδιά\n" +
                availableRooms.get("B") + " δωμάτια τύπου Β - τιμή: 120 Ευρώ τη βραδιά\n" +
                availableRooms.get("C") + " δωμάτια τύπου C - τιμή: 150 Ευρώ τη βραδιά\n" +
                availableRooms.get("D") + " δωμάτια τύπου D - τιμή: 180 Ευρώ τη βραδιά\n" +
                availableRooms.get("E") + " δωμάτια τύπου Ε - τιμή: 225 Ευρώ τη βραδιά\n";
    }

    @Override
    public synchronized BookingResponse book(String type,int number,String name) throws RemoteException{
        type = type.toUpperCase();

        if(!availableRooms.containsKey(type)){
            return new BookingResponse(false,false,0,0,"Ο τύπος δωματίου " + type + " δεν υπάρχει");
        }

        int available = availableRooms.get(type);
        int price = roomPrices.get(type);

        //Δεν υπάρχουν καθόλου δωμάτια
        if(available == 0){
            return new BookingResponse(false,false,0,0,"Αποτυχία: Δεν βρέθηκαν διαθέσιμα δωμάτια τύπου " + type);
        }

        //Υπάρχουν λιγότερα από όσα ζήτησε
        if(available < number){
            return new BookingResponse(false,true,available,available*price,"Βρέθηκαν μόνο " + available + " διαθέσιμα δωμάτια. Θέλετε να προχωρήσετε σε κράτηση; (ναι/οχι)");
        }

        //Επιτυχής κράτηση
        availableRooms.put(type,available - number);
        //Ενημέρωση στοιχείων πελάτη
        guestBookings.putIfAbsent(name, new ArrayList<>());
        guestBookings.get(name).add(number + " δωμάτια τύπου " + type);

        int totalCostForThisBooking = number * price;
        guestCosts.put(name, guestCosts.getOrDefault(name,0) + totalCostForThisBooking);

        return new BookingResponse(true,false,available - number, totalCostForThisBooking,"Επιτυχής κράτηση! Κόστος: " + totalCostForThisBooking + " Ευρώ");

    }


    @Override
    public synchronized String guests() throws RemoteException{
        if(guestBookings.isEmpty()){
            return "Δεν υπάρχουν κρατήσεις στο ξενοδοχείο";
        }
        StringBuilder sb = new StringBuilder("Λίστα πελατών ξενοδοχείου:\n");
        for(String name : guestBookings.keySet()){
            sb.append("Πελάτης: ").append(name).append("\n");
            for(String booking : guestBookings.get(name)){
                sb.append(" - ").append(booking).append("\n");
            }
            sb.append(" Συνολικό κόστος: ").append(guestCosts.get(name)).append(" Ευρώ\n");
        }

        return sb.toString();
    }


    @Override
    public synchronized String cancel(String type,int number,String name) throws RemoteException{
        type = type.toUpperCase();
        if(!guestBookings.containsKey(name)){
            return "Αποτυχία: Δεν βρέθηκε πελάτης με όνομα " + name;
        }

        //Απλοποιημένη λογική ακύρωσης
        //Αφαιρούμε number δωμάτια και επιστρέφουμε χρήματα
        availableRooms.put(type,availableRooms.get(type) + number);
        int refund = number * roomPrices.get(type);
        guestCosts.put(name, guestCosts.get(name) - refund);

        //Ειδοποίηση όσων περιμένουν
        notifyWaitingClients(type,"Ειδοποίηση Ξενοδοχείου: Ακυρώθηκε κράτηση! Υπάρχουν πλέον διαθέσιμα δωμάτια τύπου "+ type);

        return "Επιτυχής ακύρωση. Επιστροφή: " + refund + " Ευρώ";
    }


    @Override
    public synchronized void subscribeForNotifications(String type, ClientNotificationInterface clientRef) throws RemoteException{
        type = type.toUpperCase();
        if(waitingLists.containsKey(type)){
            waitingLists.get(type).add(clientRef);
            System.out.println("Νέος client εγγράφηκε για ειδοποιήσεις δωματίων τύπου: " + type);
        }
    }




    // Βοηθητική μέθοδος για το Μέρος Β της άσκησης
    private void notifyWaitingClients(String type, String message) {
        // Παίρνουμε τη λίστα με όσους περιμένουν για τον συγκεκριμένο τύπο (π.χ. "A")
        List<ClientNotificationInterface> clients = waitingLists.get(type);

        // Χρησιμοποιούμε Iterator αντί για for-loop. Αυτό μας επιτρέπει
        // να διαγράφουμε με ασφάλεια έναν client αν εντοπίσουμε ότι αποσυνδέθηκε.
        Iterator<ClientNotificationInterface> iterator = clients.iterator();

        while (iterator.hasNext()) {
            ClientNotificationInterface client = iterator.next();
            try {
                // Εδώ ο Server "καλεί" τον Client!
                client.notifyCancellation(message);
            } catch (RemoteException e) {
                // Αν η κλήση αποτύχει (π.χ. ο χρήστης έκλεισε το terminal του),
                // βγάζουμε τον client από τη λίστα για να μην τον ξανακαλέσουμε άδικα.
                System.out.println("Ένας Client αποσυνδέθηκε. Αφαίρεση από τη λίστα...");
                iterator.remove();
            }
        }
    }
}
