package ProductorConsumidor.version2;

import java.util.Random;

public class Consumidor implements Runnable{

    private Cola cola;

    public Consumidor(Cola cola){
        this.cola = cola;
    }

    @Override
    public void run() {
        Random r = new Random();
        for(int i=0; i<1000; i++){
            Integer dato = cola.get();
            try {
                Thread.sleep(r.nextInt(8000));
            }catch (Exception e){
                System.err.println(e.getMessage());
            }
        }
    }
}
