package com.hotelrmi;
import java.rmi.*;

public interface ClientNotificationInterface extends Remote {

    //Καλείται από τον Server και ο Client θα τυπώσει αυτό το μήνυμα στην οθόνη του
    void notifyCancellation(String message) throws RemoteException;
}
