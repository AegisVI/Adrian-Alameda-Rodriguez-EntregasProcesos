import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.Semaphore;

public class Restaurante {
    public static final int PRECIO_PIZZA = 12;
    public static final int PRECIO_BOCADILLO = 6;

    private final Mostrador mostradorPizzas = new Mostrador();
    private final Mostrador mostradorBocadillos = new Mostrador();

    // Estadísticas (las modifican varios clientes) -> protegidas por semáforo
    private final Semaphore mutexCaja = new Semaphore(1, true);
    private int pizzasVendidas = 0;
    private int bocadillosVendidos = 0;
    private int recaudado = 0;

    private volatile boolean abierto = true;

    public Mostrador getMostradorPizzas() { return mostradorPizzas; }
    public Mostrador getMostradorBocadillos() { return mostradorBocadillos; }
    public boolean estaAbierto() { return abierto; }

    public void registrarVenta(boolean pizza, int cantidad) {
        mutexCaja.acquireUninterruptibly();
        try {
            if (pizza) {
                pizzasVendidas += cantidad;
                recaudado += cantidad * PRECIO_PIZZA;
            } else {
                bocadillosVendidos += cantidad;
                recaudado += cantidad * PRECIO_BOCADILLO;
            }
        } finally {
            mutexCaja.release();
        }
    }

    public void abrir(int numClientes) throws InterruptedException {
        Pizzero pizzero = new Pizzero(this);
        Bocatero bocatero = new Bocatero(this);
        pizzero.start();
        bocatero.start();

        List<Cliente> clientes = new ArrayList<>();
        for (int i = 1; i <= numClientes; i++) {
            Cliente c = new Cliente(i, this);
            clientes.add(c);
            c.start();
        }

        // Cierra cuando todos los clientes han sido servidos
        for (Cliente c : clientes) c.join();

        abierto = false;
        pizzero.interrupt();
        bocatero.interrupt();
        pizzero.join();
        bocatero.join();

        System.out.println("\n===== RESTAURANTE CERRADO =====");
        System.out.println("Pizzas vendidas:     " + pizzasVendidas);
        System.out.println("Bocadillos vendidos: " + bocadillosVendidos);
        System.out.println("Total recaudado:     " + recaudado + "€");
    }

    public static void main(String[] args) throws InterruptedException {
        int n;
        if (args.length > 0) {
            n = Integer.parseInt(args[0]);
        } else {
            System.out.print("¿Cuántos clientes entran en el restaurante? ");
            n = new Scanner(System.in).nextInt();
        }
        new Restaurante().abrir(n);
    }
}