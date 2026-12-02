package serverPackage;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {

    // Compteur global partagé : nombre total d'opérations traitées
    private static int compteurOperations = 0;

    // Accès synchronisé : un seul thread à la fois peut modifier le compteur
    public static synchronized int incrementerCompteur() {
        compteurOperations++;
        return compteurOperations;
    }

    public static void main(String[] args) {
        int numeroClient = 0;

        try {
            ServerSocket serverSocket = new ServerSocket(1234);
            System.out.println("Serveur calculatrice multi-thread démarré sur le port 1234");
            System.out.println("En attente des clients...");

            while (true) {
                Socket socket = serverSocket.accept();
                numeroClient++;

                System.out.println("Client n°" + numeroClient + " connecté depuis "
                        + socket.getRemoteSocketAddress());

                // Un thread dédié pour chaque client
                new ClientProcess(socket, numeroClient).start();
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}