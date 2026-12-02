package clientPackage;

import commonPackage.Operation;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.Scanner;

public class Client {

    public static void main(String[] args) {
        try {
            // "localhost" pour les tests locaux,
            // l'adresse IP du serveur pour les tests en réseau (ex : "10.175.127.246")
            InetAddress ipServeur = InetAddress.getByName("localhost");
            int port = 1234;

            Socket socket = new Socket();
            socket.connect(new InetSocketAddress(ipServeur, port));

            ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();
            ObjectInputStream in = new ObjectInputStream(socket.getInputStream());
            Scanner clavier = new Scanner(System.in);

            // Lire le numéro d'ordre envoyé par le serveur
            System.out.println(in.readObject());

            while (true) {
                System.out.print("Donner une operation (ex: 55 * 25) ou quit : ");
                String texte = clavier.nextLine().trim();

                if (texte.equalsIgnoreCase("quit")) {
                    out.writeObject("quit");
                    out.flush();
                    System.out.println(in.readObject());
                    break;
                }

                String[] parties = texte.split("\\s+");
                if (parties.length != 3) {
                    System.out.println("Operation invalide ! Exemple : 55 * 25");
                    continue;
                }

                double a, b;
                try {
                    a = Double.parseDouble(parties[0]);
                    b = Double.parseDouble(parties[2]);
                } catch (NumberFormatException e) {
                    System.out.println("Les nombres sont invalides.");
                    continue;
                }

                String operateur = parties[1];
                if (!operateur.equals("+") && !operateur.equals("-")
                        && !operateur.equals("*") && !operateur.equals("/")) {
                    System.out.println("Operateur invalide.");
                    continue;
                }

                // Envoi de l'objet Operation
                out.writeObject(new Operation(a, operateur, b));
                out.flush();

                System.out.println("Resultat recu : " + in.readObject());
            }

            socket.close();
            clavier.close();

        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
    }
}