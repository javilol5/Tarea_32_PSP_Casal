package javier.casal;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Scanner;

public class Comparador {

    private static final int RONDAS_MEDICION = 3;
    private static final Duration TIMEOUT = Duration.ofSeconds(5);

    private static final String RED = "\u001B[31m";
    private static final String GREEN = "\u001B[32m";
    private static final String RESET = "\u001B[0m";

    private static class ResultadoMedicion {
        String url;
        double tiempoMedioMs;
        int tamanoCaracteres;

        ResultadoMedicion(String url, double tiempoMedioMs, int tamanoCaracteres) {
            this.url = url;
            this.tiempoMedioMs = tiempoMedioMs;
            this.tamanoCaracteres = tamanoCaracteres;
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Introduce URL (ej. https://www.google.com): ");
        String url1 = scanner.nextLine().trim();

        System.out.print("Introduce otra URL (ej. https://www.bing.com): ");
        String url2 = scanner.nextLine().trim();

        HttpClient client = HttpClient.newBuilder().connectTimeout(TIMEOUT).followRedirects(HttpClient.Redirect.NORMAL).build();

        System.out.println("\nIniciando... (" + RONDAS_MEDICION + " rondas por web)...");

        ResultadoMedicion res1 = medirWeb(client, url1);
        ResultadoMedicion res2 = medirWeb(client, url2);

        System.out.println("\n--- RESULTADOS ---");

        if (res1 == null && res2 == null) {
            System.out.println("Ninguna de las dos webs responde. No se puede comparar.");
        } else if (res1 == null) {
            System.out.println("La web " + url1 + " no responde y no se contara.");
            System.out.printf("La web mas rapida ha sido: %s con una media de %.2f ms%n", res2.url, res2.tiempoMedioMs);
            System.out.printf("La web con mas contenido ha sido: %s con %d caracteres%n", res2.url, res2.tamanoCaracteres);
        } else if (res2 == null) {
            System.out.println("La web " + url2 + " no responde y no se contara.");
            System.out.printf("La web mas rapida ha sido: %s con una media de %.2f ms%n", res1.url, res1.tiempoMedioMs);
            System.out.printf("La web con mas contenido ha sido: %s con %d caracteres%n", res1.url, res1.tamanoCaracteres);
        } else {
            ResultadoMedicion masRapida = (res1.tiempoMedioMs <= res2.tiempoMedioMs) ? res1 : res2;
            ResultadoMedicion masContenido = (res1.tamanoCaracteres >= res2.tamanoCaracteres) ? res1 : res2;

            System.out.printf("La web mas rapida ha sido: %s con una media de %.2f ms%n",
                    masRapida.url, masRapida.tiempoMedioMs);
            System.out.printf("La web con mas contenido ha sido: %s con %d caracteres%n",
                    masContenido.url, masContenido.tamanoCaracteres);
        }

        scanner.close();
    }

    private static ResultadoMedicion medirWeb(HttpClient client, String url) {
        HttpRequest request;
        try {
            request = HttpRequest.newBuilder().uri(URI.create(url)).timeout(TIMEOUT).GET().build();
        } catch (IllegalArgumentException e) {
            System.out.println(RED + "Error:" + RESET + " La URL '" + url + "' no tiene un formato valido.");
            return null;
        }

        long tiempoTotalNs = 0;
        int tamanoUltimoCuerpo = 0;

        for (int i = 1; i <= RONDAS_MEDICION; i++) {
            try {
                long inicio = System.nanoTime();
                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                long fin = System.nanoTime();

                tiempoTotalNs += (fin - inicio);
                tamanoUltimoCuerpo = response.body() != null ? response.body().length() : 0;

            } catch (IOException e) {
                System.out.println("No se ha podido conectar con " + url + " (ronda " + i + ").");
                return null;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("La peticion a " + url + " fue interrumpida.");
                return null;
            } catch (Exception e) {
                System.out.println(RED + "Error" + RESET + " inesperado al consultar " + url + ".");
                return null;
            }
        }
        // Media por ronda en nanosegundos convertida a milisegundos con decimales
        double tiempoMedioMs = (tiempoTotalNs / (double) RONDAS_MEDICION) / 1_000_000.0;
        return new ResultadoMedicion(url, tiempoMedioMs, tamanoUltimoCuerpo);
    }


}