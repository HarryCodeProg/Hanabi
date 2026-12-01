package Modelo;

public class Carta {
    private final int numero;
    private final Color color;
    private boolean colorConocido;
    private boolean numeroConocido;

    public Carta(int numero, Color color) {
        this.numero = numero;
        this.color = color;
        this.colorConocido = false;
        this.numeroConocido = false;
    }

    public int getNumero() {
        return numero;
    }

    public Color getColor() {
        return color;
    }

    public boolean esColorConocido() {
        return colorConocido;
    }

    public boolean esNumeroConocido() {
        return numeroConocido;
    }

    public void revelarNumero() {
        this.numeroConocido = true;
    }

    public void revelarColor() {
        this.colorConocido = true;
    }

    @Override
    public String toString() {
        return color + " " + numero;
    }
}