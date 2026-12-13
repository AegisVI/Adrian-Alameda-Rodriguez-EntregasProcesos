public class Pizzero extends Thread {
    private final Restaurante restaurante;

    public Pizzero(Restaurante restaurante) {
        super("Pizzero");
        this.restaurante = restaurante;
    }

    private void paso(String descripcion, int segundos) throws InterruptedException {
        System.out.println("[Pizzero] " + descripcion + " (" + segundos + "s)");
        Thread.sleep(segundos * 1000L);
    }

    @Override
    public void run() {
        try {
            while (restaurante.estaAbierto()) {
                paso("Estirando la masa", 2);
                paso("Poniendo los ingredientes", 1);
                paso("Cocinando la pizza", 5);
                restaurante.getMostradorPizzas().anadir();
                System.out.println("[Pizzero] Pizza lista y puesta en el mostrador");
            }
        } catch (InterruptedException e) {
            // El restaurante ha cerrado: se descarta lo que estuviera en curso
        }
        System.out.println("[Pizzero] Fin de la jornada");
    }
}