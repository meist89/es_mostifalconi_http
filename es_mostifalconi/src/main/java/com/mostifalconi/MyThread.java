package com.mostifalconi;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class MyThread extends Thread {
    Socket s;

    public MyThread(Socket s) {
        this.s = s;
    }

    public void run() {
        try {
            BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
            PrintWriter out = new PrintWriter(s.getOutputStream());

            // leggo la prima riga della richiesta (metodo e percorso)
            String request = in.readLine();
            System.out.println("---------------");
            System.out.println(request);
            System.out.println("---------------");

            // separiamo il metodo HTTP e il percorso (es. GET /ciao HTTP/1.1)
            String[] requestParts = request.split(" ");
            String path = requestParts.length > 1 ? requestParts[1] : "";

            // leggo gli header fino a riga vuota
            String header;
            do {
                header = in.readLine();
                System.out.println(header);
            } while (!header.isEmpty());

            // Variabili per la risposta
            String response;
            int statusCode;
            String statusMessage;

            // Controlla il percorso richiesto
            if ("/ciao".equals(path)) {
                // Rispondi con la pagina "Ciao"
                response = "<strong>Ciao a tutti!</strong>";
                statusCode = 200;
                statusMessage = "OK";
            } else {
                // Rispondi con errore 404
                response = "<html><body><h1>404 Not Found</h1></body></html>";
                statusCode = 404;
                statusMessage = "Not Found";
            }

            // Mando la risposta HTTP
            out.println("HTTP/1.1 " + statusCode + " " + statusMessage);
            out.println("Server: Benveserver");
            out.println("Content-Type: text/html");
            out.println("Content-Length: " + response.length());
            out.println("");  // linea vuota separa gli header dal corpo
            out.println(response);

            // Chiudo la connessione
            out.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
