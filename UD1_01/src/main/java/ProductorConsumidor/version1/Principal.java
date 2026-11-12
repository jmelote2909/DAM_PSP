package ProductorConsumidor.version1;

public class Principal {

    public static void main(String[] args) {

        try {
            Cola cola = new Cola(5); // cola de tamaño 5

            Productor productor = new Productor(cola);
            Consumidor consumidor = new Consumidor(cola);
            Observador observador = new Observador(cola);

            Thread threadProductor = new Thread(productor);
            Thread threadConsumidor = new Thread(consumidor);
            Thread threadObservador = new Thread(observador);

            threadProductor.start();
            threadConsumidor.start();
            threadObservador.start();

            threadProductor.join();
            threadConsumidor.join();
            threadObservador.join();

            System.out.println("Hemos terminado la simulación");

        }catch (Exception e) {
            System.err.println(e.getMessage());
        }

    }

}
