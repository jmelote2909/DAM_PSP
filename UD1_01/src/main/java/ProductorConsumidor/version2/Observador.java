package ProductorConsumidor.version2;

import java.util.Random;

public class Observador implements Runnable{

    private final Cola cola;

    public Observador(Cola cola) {
        this.cola = cola;
    }

    @Override
    public void run() {

        Random r = new Random();

        while (true){
                System.out.println(cola.toString());
            try {
                Thread.sleep(200);
            } catch (InterruptedException e) {
                System.err.println(e.getMessage());
            }

        }

    }
}
