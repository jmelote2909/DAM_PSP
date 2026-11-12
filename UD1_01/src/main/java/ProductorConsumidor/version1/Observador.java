package ProductorConsumidor.version1;

import java.util.Random;

public class Observador implements Runnable{

    private Cola cola;

    public Observador(Cola cola) {
        this.cola = cola;
    }

    @Override
    public void run() {

        Random r = new Random();

        while (true){
            synchronized (cola){
                System.out.println(cola.toString());
            }

            try {
                Thread.sleep(200);
            } catch (InterruptedException e) {
                System.err.println(e.getMessage());
            }

        }

    }
}
