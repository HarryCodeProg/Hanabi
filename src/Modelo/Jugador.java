package Modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Jugador {
    private final String nombre;
    private final ArrayList<Carta> mano;

    public Jugador(String nombre) {
        this.nombre = nombre;
        this.mano = new ArrayList<>();
    }

    public String getNombre() {
        return nombre;
    }

    public void recibirCarta(Carta carta) {
        mano.add(carta);
    }

    public void agregarCarta(Carta c) {
        mano.add(c);
    }

    public Carta quitarCarta(int indice) {
        return mano.remove(indice);
    }

    public void quitarCarta(Carta c) {
        mano.remove(c);
    }

    public Carta jugarCarta(int indice) {
        return mano.remove(indice);
    }

    public void jugarCarta(Carta c) {
       mano.remove(c);
    }

    public ArrayList<Carta> getMano() {
        return mano;
    }
}