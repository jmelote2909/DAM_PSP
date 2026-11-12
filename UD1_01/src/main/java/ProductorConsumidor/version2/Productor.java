package ProductorConsumidor.version2;

import java.util.Random;

public class Productor implements Runnable{

    private final Cola cola;

    public Productor(Cola cola){
        this.cola = cola;
    }

    /**
     *
     */

    @Override
    public void run() {

        Random r = new Random();
        for(int i=0; i<1000; i++){
            cola.put(i);
            try {
                Thread.sleep(r.nextInt(1000));
            }catch (Exception e){
                System.err.println(e.getMessage());
            }

        }

    }
}
