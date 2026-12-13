import java.util.concurrent.Semaphore;

/** Mostrador compartido: el cocinero añade productos y los clientes los cogen. */
public class Mostrador {
    private final Semaphore mutex = new Semaphore(1, true);
    private int disponibles = 0;

    public void anadir() {
        mutex.acquireUninterruptibly();
        try {
            disponibles++;
        } finally {
            mutex.release();
        }
    }

    public int coger(int max) {
        mutex.acquireUninterruptibly();
        try {
            int cogidos = Math.min(disponibles, max);
            disponibles -= cogidos;
            return cogidos;
        } finally {
            mutex.release();
        }
    }
}