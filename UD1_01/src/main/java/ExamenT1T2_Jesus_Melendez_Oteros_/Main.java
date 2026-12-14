package ExamenT1T2_Jesus_Melendez_Oteros_;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.Charset;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {

        try{

            ProcessBuilder pb = new ProcessBuilder("tasklist", "/FO", "CSV", "/NH");
            Process p = pb.start();
            Charset charset = Charset.forName("Cp850");
            InputStream is = p.getInputStream();
            InputStreamReader isr = new InputStreamReader(is, charset);
            BufferedReader br = new BufferedReader(isr);

            int cont = 0;
            float pesoMax = 0;
            String lineMax = "";
            String line;
            while ((line = br.readLine()) != null) {
                String[] partes = line.split(",");
                String line2 = partes[4];
                String[] partes2 = line2.split("\"");
                String line3 = partes2[1];
                String[] partes3 = line3.split("KB");
                float pesoIndivual = 0;
                try{
                    pesoIndivual =  Float.parseFloat(partes3[0]);
                }catch (Exception exception){

                }

                if (pesoIndivual > pesoMax){
                    pesoMax = pesoIndivual;
                    lineMax = line;
                }
                cont++;
            }

            String[] partesMax = lineMax.split("\"");

            System.out.println("Total de procesos: " + cont);
            System.out.println("Proceso con mayor consumo de memoria:");
            System.out.println(partesMax[1] + "     PID: " + partesMax[3] + "     Memoria: "  + partesMax[9]);

            p.waitFor();

        } catch (IOException | InterruptedException e) {
            System.err.println("Error al ejecutar el comando: " + e.getMessage());
        }

    }
}












