package ProductorConsumidor.version1;

import java.util.Random;

public class Consumidor implements Runnable{

    private Cola cola;

    public Consumidor(Cola cola){
        this.cola = cola;
    }

    @Override
    public void run() {

        for(int i=0; i<1000; i++){
            Random r = new Random();
            synchronized (cola) {
                Integer d;
                while ((d=cola.get()) == null) {
                    try {
                        cola.wait();
                    } catch (InterruptedException e) {
                        System.err.println(e.getMessage());
                    }
                }

                cola.notify();

            }

            try {

                Thread.sleep(r.nextInt(8000));

            }catch (Exception e){
                System.err.println(e.getMessage());
            }

        }

    }
}
