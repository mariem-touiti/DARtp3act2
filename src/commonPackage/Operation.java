package commonPackage;

import java.io.Serializable;

// Objet échangé entre le client et le serveur
public class Operation implements Serializable {

    private static final long serialVersionUID = 1L;

    private double op1;
    private String operateur;
    private double op2;

    public Operation(double op1, String operateur, double op2) {
        this.op1 = op1;
        this.operateur = operateur;
        this.op2 = op2;
    }

    public double getOp1() {
        return op1;
    }

    public String getOperateur() {
        return operateur;
    }

    public double getOp2() {
        return op2;
    }

    @Override
    public String toString() {
        return op1 + " " + operateur + " " + op2;
    }
}