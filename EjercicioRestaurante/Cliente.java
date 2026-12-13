import java.util.concurrent.ThreadLocalRandom;

public class Cliente extends Thread {
    private final int id;
    private final Restaurante restaurante;

    public Cliente(int id, Restaurante restaurante) {
        super("Cliente-" + id);
        this.id = id;
        this.restaurante = restaurante;
    }

    private void log(String msg) {
        System.out.println("[Cliente " + id + "] " + msg);
    }

    @Override
    public void run() {
        try {
            // 1. Decidir qué y cuánto
            boolean quierePizza = ThreadLocalRandom.current().nextBoolean();
            int cantidad = 1 + ThreadLocalRandom.current().nextInt(4);
            String producto = quierePizza ? "pizza(s)" : "bocadillo(s)";
            log("Decidiendo qué comer...");
            Thread.sleep(10_000);
            log("Quiere " + cantidad + " " + producto);

            Mostrador mostrador = quierePizza
                    ? restaurante.getMostradorPizzas()
                    : restaurante.getMostradorBocadillos();

            // 2. Coger productos
            int pendientes = cantidad;
            while (pendientes > 0) {
                int cogidos = mostrador.coger(pendientes);
                pendientes -= cogidos;
                log("Ha cogido " + cogidos + " " + producto + ". Le faltan " + pendientes);
                if (pendientes > 0) {
                    log("Espera 10 s a que se rellene el mostrador");
                    Thread.sleep(10_000);
                }
            }

            // 3. Pagar y despedirse
            restaurante.registrarVenta(quierePizza, cantidad);
            int total = cantidad * (quierePizza ? Restaurante.PRECIO_PIZZA : Restaurante.PRECIO_BOCADILLO);
            log("Paga " + total + "€ y se despide");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}