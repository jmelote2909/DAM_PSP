package ProductorConsumidor.version2;

import java.util.ArrayList;

public class Cola {

    private final int maximo;
    private final ArrayList<Integer> lista;

    public Cola(){
        this(1);
    }

    public Cola(int maximo) {
        this.maximo = maximo;
        lista = new ArrayList<>();
    }

    public synchronized boolean put(Integer dato){

        while (isFull()) {
            try {
                wait();
            }catch (Exception e) {}
        }
        lista.add(dato);
        notify();
        return true;

        /*
        if (!isFull()) {
            lista.add(dato);
            return true;
        }
        return false;
        */

    }

    public synchronized Integer get(){

        while (isEmpty()) {
            try {
                wait();
            } catch (Exception e) {}
        }
        Integer i = lista.removeFirst();
        notify();
        return i;

        /*
        if (!isEmpty()) {
            return lista.removeFirst();
        }
        return null;
         */
    }

    public synchronized boolean isEmpty(){
        return lista.isEmpty();
    }

    public synchronized boolean isFull(){
        return lista.size() >= maximo;
    }

    @Override
    public synchronized String toString() {
        return lista.toString() + "[" + lista.size() + "/" + maximo + "]";
    }
}
