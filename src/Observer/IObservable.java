package Observer;

public interface IObservable {
    void agregarObserver(IObserver observer);
    void eliminarObserver(IObserver observer);
    void notificarObservers();
}