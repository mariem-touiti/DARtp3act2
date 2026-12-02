package serverPackage;

import commonPackage.Operation;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

// Thread qui traite les opérations d'un seul client
public class ClientProcess extends Thread {

    private Socket socket;
    private int numero;

    public ClientProcess(Socket socket, int numero) {
        this.socket = socket;
        this.numero = numero;
    }

    @Override
    public void run() {
        try {
            ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();
            ObjectInputStream in = new ObjectInputStream(socket.getInputStream());

            // Envoyer au client son numéro d'ordre
            out.writeObject("Bienvenue ! Vous etes le client numero " + numero);
            out.flush();

            while (true) {
                Object objet = in.readObject();

                // Fin de la communication
                if (objet instanceof String && objet.equals("quit")) {
                    out.writeObject("Au revoir client numero " + numero);
                    out.flush();
                    break;
                }

                if (objet instanceof Operation) {
                    Operation operation = (Operation) objet;
                    Object reponse = calculer(operation);

                    // Si le calcul a réussi : incrémenter le compteur global
                    if (reponse instanceof Double) {
                        int total = Server.incrementerCompteur();
                        System.out.println("Client n°" + numero + " : " + operation
                                + " = " + reponse
                                + "  |  Total des operations traitees : " + total);
                    } else {
                        System.out.println("Client n°" + numero + " : " + operation
                                + " -> " + reponse);
                    }

                    out.writeObject(reponse);
                    out.flush();
                }
            }

            socket.close();
            System.out.println("Client n°" + numero + " déconnecté.");

        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Client n°" + numero + " : connexion perdue.");
        }
    }

    // Retourne un Double (résultat) ou un String (message d'erreur)
    private Object calculer(Operation operation) {
        double a = operation.getOp1();
        double b = operation.getOp2();

        switch (operation.getOperateur()) {
            case "+": return a + b;
            case "-": return a - b;
            case "*": return a * b;
            case "/":
                if (b == 0) return "Erreur : division par zero";
                return a / b;
            default:
                return "Operateur invalide";
        }
    }
}