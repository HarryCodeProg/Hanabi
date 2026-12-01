package Controlador;

import Modelo.Color;
import Modelo.Jugador;
import Modelo.Partida;

public class Controlador {
    private final Partida modelo;
    private final int indiceJugador;

    public Controlador(Partida modelo, int indiceJugador) {
        this.modelo = modelo;
        this.indiceJugador = indiceJugador;
    }

    public void jugarCarta(int indiceCarta) {
        if (esSuTurno()) {
            modelo.jugarCarta(indiceCarta);
        }
    }

    public void descartarCarta(int indiceCarta) {
        if (esSuTurno()) {
            modelo.descartarCarta(indiceCarta);
        }
    }

    public void darPistaColor(int indiceDestinatario, Color color) {
        if (esSuTurno() && indiceJugador != indiceDestinatario) {
            Jugador destinatario = modelo.getJugadores().get(indiceDestinatario);
            modelo.darPistaColor(destinatario, color);
        }
    }

    public void darPistaNumero(int indiceDestinatario, int numero) {
        if (esSuTurno() && indiceJugador != indiceDestinatario) {
            Jugador destinatario = modelo.getJugadores().get(indiceDestinatario);
            modelo.darPistaNumero(destinatario, numero);
        }
    }

    private boolean esSuTurno() {
        Jugador duenio = modelo.getJugadores().get(indiceJugador);
        return modelo.getTurnoActual() == duenio;
    }
}