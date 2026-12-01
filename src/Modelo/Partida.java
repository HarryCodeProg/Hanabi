package Modelo;

import Observer.IObservable;
import Observer.IObserver;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class Partida implements IObservable {
    private final int maximoPistas = 8;
    private final int maximoPifia = 3;
    private ArrayList<Jugador> jugadores;
    private Mazo mazo;
    private ArrayList<Carta> descarte;
    private Jugador turnoActual;
    private Map<Color, Integer> mesa;
    private int cantidadJugadores;
    private int pifiaActual;
    private Evento evento;
    private int pistasActuales;
    private boolean rondaFinal= false;
    private int turnosFinalesRestantes = -1;

    private final List<IObserver> observadores;

    public Partida(List<String> nombresJugadores) {
        this.jugadores = new ArrayList<>();
        for (String nombre : nombresJugadores) {
            this.jugadores.add(new Jugador(nombre));
        }
        this.mesa = new EnumMap<>(Color.class);
        for (Color c : Color.values()) {
            this.mesa.put(c, 0);
        }
        this.mazo = new Mazo();
        observadores = new ArrayList<>();
        this.descarte = new ArrayList<>();
        this.turnoActual = jugadores.get(0);
        this.cantidadJugadores = jugadores.size();
        this.pistasActuales = maximoPistas;
        this.pifiaActual = 0;
    }

    public void repartir(){
        int cartasPorJugador = obtenerCartasPorJugador();
        for (int i = 0; i < cartasPorJugador; i++) {
            for (Jugador jugador : jugadores) {
                jugadorRobaCarta(jugador);
            }
        }
    }

    public void jugadorRobaCarta(Jugador jugador) {
        Carta cartaTope = mazo.obtenerCartaTope();
        if (cartaTope == null) {
            return;
        }
        jugador.agregarCarta(cartaTope);
        mazo.eliminarCarta(cartaTope);

        if (mazo.estaVacio() && turnosFinalesRestantes == -1) {
            rondaFinal = true;
            turnosFinalesRestantes = cantidadJugadores;
        }
    }

    public int obtenerCartasPorJugador() {
        if (this.cantidadJugadores <= 3) {
            return 5;
        }
        return 4;
    }

    public void cambiarTurno() {
        if(turnosFinalesRestantes > 0) {
            turnosFinalesRestantes--;
        }
        if (verificarFinDeJuego()) {
            notificarObservers();
            return;
        }
        int indiceActual = jugadores.indexOf(turnoActual);
        int indiceSiguiente = (indiceActual + 1) % jugadores.size();
        turnoActual = jugadores.get(indiceSiguiente);
        notificarObservers();
    }

    public boolean verificarFinDeJuego(){
        if (calcularPuntaje() == 25){
            evento = Evento.FINAL_ESPETACULAR;
            return true;
        }
        if (turnosFinalesRestantes == 0) {
            evento = Evento.FINAL_PRECOZ;
            return true;
        }
        if (pifiaActual == maximoPifia) {
            evento = Evento.FINAL_EXPLOSIVO;
            return true;
        }
        return false;
    }

    public int calcularPuntaje() {
        if (pifiaActual == maximoPifia) {
            return 0;
        }
        int total = 0;
        for (int valor : mesa.values()) {
            total += valor;
        }
        return total;
    }

    public void jugarCarta(int indiceCarta){
        Carta carta = turnoActual.jugarCarta(indiceCarta);
        if (comprobarCartaValida(carta)) {
            mesa.put(carta.getColor(), carta.getNumero());
            evento = Evento.CARTA_JUGADA;
            jugadorRobaCarta(turnoActual);
            comprobarCastillo(carta.getColor());
            cambiarTurno();
        } else {
            descarte.add(carta);
            pifiaActual++;
            evento = Evento.PIFIA;
            jugadorRobaCarta(turnoActual);
            cambiarTurno();
        }
    }

    public boolean comprobarCartaValida(Carta carta) {
        boolean cartaValida = false;
        int valorActualEnMesa = mesa.get(carta.getColor());
        if (carta.getNumero() == valorActualEnMesa + 1) {
            cartaValida = true;
            return cartaValida;
        }
        return cartaValida;

    }

    public void darPistaColor(Jugador destinatario, Color color) {
        if (pistasActuales == 0) {
            return;
        }
        if(!comprobarColorValido(destinatario,color)){
            evento = Evento.NO_TIENE_COLOR;
            notificarObservers();
            return;
        }
        for (Carta carta : destinatario.getMano()) {
            if (carta.getColor() == color) {
                carta.revelarColor();
            }
        }
        pistasActuales--;
        evento = Evento.PISTA_COLOR;
        cambiarTurno();
    }

    public boolean comprobarColorValido(Jugador destinatario,Color color){
        boolean tieneColor = false;
        for (Carta carta : destinatario.getMano()) {
            if (carta.getColor() == color) {
                tieneColor = true;
                break;
            }
        }
        return tieneColor;
    }

    public void darPistaNumero(Jugador destinatario, int numero) {
        if (pistasActuales == 0) {
            return;
        }
        if(!comprobarNumeroValido(destinatario,numero)){
            evento = Evento.NO_TIENE_NUMERO;
            notificarObservers();
            return;
        }
        for (Carta carta : destinatario.getMano()) {
            if (carta.getNumero() == numero) {
                carta.revelarNumero();
            }
        }
        pistasActuales--;
        evento = Evento.PISTA_NUMERO;
        cambiarTurno();
    }

    public boolean comprobarNumeroValido(Jugador destinatario,int numero){
        boolean tieneNumero = false;
        for (Carta carta : destinatario.getMano()) {
            if (carta.getNumero() == numero) {
                tieneNumero = true;
                break;
            }
        }
        return tieneNumero;
    }

    public void descartarCarta(int indiceCarta){
        Carta carta = turnoActual.quitarCarta(indiceCarta);
        descarte.add(carta);
        if (pistasActuales < maximoPistas) {
            pistasActuales++;
        }
        jugadorRobaCarta(turnoActual);
        evento = Evento.CARTA_DESCARTADA;
        cambiarTurno();
    }

    public void comprobarCastillo(Color color) {
        if (mesa.get(color) == 5) {
            if (pistasActuales < maximoPistas) {
                pistasActuales++;
            }
        }
    }

    public Jugador getTurnoActual() {return turnoActual;}

    public Map<Color, Integer> getMesa() {return mesa;}

    public int getPistasActuales() {return pistasActuales;}

    public int getPifiaActual() {return pifiaActual;}

    public Evento getEvento() {return evento;}

    public int getCantidadJugadores() {return cantidadJugadores;}

    public int getCartasRestantesEnMazo(){return mazo.cartasRestantes();}

    public ArrayList<Jugador> getJugadores() { return jugadores; }

    public int getMaximoPistas() {return maximoPistas; }

    public int getMaximoPifia() { return maximoPifia; }

    public ArrayList<Carta> getDescarte() { return descarte; }

    @Override
    public void agregarObserver(IObserver observer) {
        observadores.add(observer);
    }

    @Override
    public void eliminarObserver(IObserver observer) {
        observadores.remove(observer);
    }

    @Override
    public void notificarObservers() {
        for (IObserver observer : observadores) {
            observer.actualizar();
        }
    }
}
