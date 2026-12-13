public class Bocatero extends Thread {
    private final Restaurante restaurante;

    public Bocatero(Restaurante restaurante) {
        super("Bocatero");
        this.restaurante = restaurante;
    }

    private void paso(String descripcion, int segundos) throws InterruptedException {
        System.out.println("[Bocatero] " + descripcion + " (" + segundos + "s)");
        Thread.sleep(segundos * 1000L);
    }

    @Override
    public void run() {
        try {
            while (restaurante.estaAbierto()) {
                paso("Cortando el pan", 1);
                paso("Poniendo mayonesa en el pan", 1);
                paso("Poniendo el resto de ingredientes", 2);
                paso("Envolviendo el bocadillo", 3);
                restaurante.getMostradorBocadillos().anadir();
                System.out.println("[Bocatero] Bocadillo listo y puesto en el mostrador");
            }
        } catch (InterruptedException e) {
            // El restaurante ha cerrado
        }
        System.out.println("[Bocatero] Fin de la jornada");
    }
}