package com.hotelrmi;
import java.rmi.*;
import java.rmi.server.UnicastRemoteObject;
import java.util.Scanner;




public class HRClient {


    public static void main(String[] args){

        //Έλεγχος για παραμέτρους
        if(args.length == 0){
            printUsage();
            return;
        }

        String command = args[0].toLowerCase();

        //Το hostname θα είναι πάντα η δεύτερη παράμετρος
        if(args.length < 2){
            printUsage();
            return;
        }

        String hostname = args[1];

        //Σύνδεση με το RMI Registry
        try{
            String registryURL = "rmi://" + hostname +":6969" + "/HotelService";
            HRInterface server = (HRInterface) Naming.lookup(registryURL);
            Scanner scanner = new Scanner(System.in);

            //Διαχείριση εντολών

            switch (command){
                case "list":
                    System.out.println("Διαθέσιμα δωμάτια: ");
                    System.out.println(server.list());
                    break;

                case "book":
                    if(args.length != 5){
                        System.out.println("Λάθος αριθμός παραμέτρων");
                        return;
                    }
                    String type = args[2].toLowerCase();
                    int number = Integer.parseInt(args[3]);
                    String name = args[4];

                    //Γίνεται η κλήση
                    BookingResponse response = server.book(type,number,name);

                    //Αν βρέθηκαν λιγότερα δωμάτια
                    if(response.isPartialAvailable()){
                        System.out.println(response.getMessage());
                        String awnser = scanner.nextLine().trim().toLowerCase();

                        if(awnser.equals("ναι") || awnser.equals("yes")){
                            response = server.book(type,response.getAvailableRooms(),name);

                        }
                        else{
                            System.out.println("Η κράτηση ακυρώθηκε");
                            offerSubscription(server,scanner,type);
                            return;
                        }
                    }

                    if(response.isSuccess()){
                        System.out.println(response.getMessage());
                    }
                    else{
                        System.out.println(response.getMessage());
                        offerSubscription(server,scanner,type);
                    }
                    break;

                case "guests":
                    System.out.println("Πελάτες και κρατήσεις:");
                    System.out.println(server.guests());
                    break;


                case "cancel":
                    if(args.length != 5){
                        System.out.println("Λάθος παράμετροι για cancel. Χρήση: cancel <hostname> <type> <number> <name>");
                        return;
                    }

                    String cancelType = args[2].toUpperCase();
                    int cancelNumber = Integer.parseInt(args[3]);
                    String cancelName = args[4];

                    System.out.println(server.cancel(cancelType,cancelNumber,cancelName));
                    break;

                default:
                    System.out.println("Άγνωστη εντολή: " + command);
                    printUsage();

            }


        }catch(Exception e){
            System.err.println("Σφάλμα στον Client: " + e.getMessage());
            e.printStackTrace();
        }


    }
    //Μέθοδοι:
    private static void printUsage(){
        System.out.println(" Οδηγίες Χρήσης HRClient ");
        System.out.println("java HRClient list <hostname>");
        System.out.println("java HRClient book <hostname> <type> <number> <name>");
        System.out.println("java HRClient guests <hostname>");
        System.out.println("java HRClient cancel <hostname> <type> <number> <name>");
        System.out.println("Παράδειγμα: java HRClient book localhost A 2 Giannis\n");
    }

    private static void offerSubscription(HRInterface server,Scanner scanner,String type) throws RemoteException{

        System.out.println("Θέλετε να εγγραφείτε για να ειδοποιηθείτε όταν αδειάσει δωμάτιο τύπου " + type);
        String awnser = scanner.nextLine().trim().toLowerCase();

        if(awnser.equals("ναι") || awnser.equals("yes")){
            // Δημιουργούμε το δικό μας αντικείμενο για να δεχόμαστε κλήσεις
            ClientNotificationImpl clientNotification = new ClientNotificationImpl();
            server.subscribeForNotifications(type,clientNotification);
            System.out.println("Εγγραφήκατε επιτυχώς! Το πρόγραμμα θα παραμείνει ανοιχτό για να λάβει την ειδοποίηση.");
            System.out.println("(Πατήστε Ctrl+C για έξοδο)");
            // Το πρόγραμμα ΔΕΝ τερματίζει εδώ, γιατί το RMI κρατάει το thread ζωντανό
        }

    }

    //Λήψη Ειδοποιήσεων
    public static class ClientNotificationImpl extends UnicastRemoteObject implements ClientNotificationInterface{

        protected ClientNotificationImpl() throws RemoteException{
            super();
        }

        @Override
        public void notifyCancellation(String message) throws RemoteException{
            // Όταν ο Server καλέσει αυτή τη μέθοδο, θα τυπωθεί αυτό στην οθόνη του πελάτη
            System.out.println("ΕΙΔΟΠΟΙΗΣΗ ΑΠΟ ΞΕΝΟΔΟΧΕΙΟ: " + message);
        }

    }

}

