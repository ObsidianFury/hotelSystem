package com.hotelrmi;
import java.rmi.*;
import java.rmi.registry.LocateRegistry;

public class HRServer {

    public static void main(String[] args){

        try{
            //Δημιουργία του RMI Registry
            LocateRegistry.createRegistry(6969);

            HRImpl hotelService = new HRImpl();

            //Δημοσίευση της υπηρεσίας με συγκεκριμένο url
            String registryURL = "rmi://127.0.0.1:6969/HotelService";
            Naming.rebind(registryURL,hotelService);

            System.out.println("Ο Server ξεκίνησε");

        }catch(Exception e){
            System.err.print("Σφάλμα στην εκκίνηση του Server");
            e.printStackTrace();
        }
    }
}
