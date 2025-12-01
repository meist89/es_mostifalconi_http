package com.mostifalconi;


import java.io.*;
import java.net.*;
import java.nio.file.*;

public class MyThread extends Thread {
    private Socket s;
    private static final String BASE_DIR = "/home/informatica/Desktop/es_mostifalconi_http/es_mostifalconi/Htdocs";     // Cartella che contiene i tuoi file

    public MyThread(Socket s) {
        this.s = s;
    }

    public void run() {
        try {
            BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
            PrintWriter out = new PrintWriter(s.getOutputStream(), true);
            DataOutputStream outBinary = new DataOutputStream(s.getOutputStream());

            // Leggo la prima riga della richiesta (metodo e percorso)
            String request = in.readLine();
            System.out.println("---------------");
            System.out.println(request);
            System.out.println("---------------");

            // Separiamo il metodo HTTP e il percorso
            String[] requestParts = request.split(" ");
            String method = requestParts[0];  // Metodo HTTP (GET, POST, etc.)
            String path = requestParts.length > 1 ? requestParts[1] : "";

            // Leggo gli header fino a riga vuota
            String header;
            do {
                header = in.readLine();
                System.out.println(header);
            } while (!header.isEmpty());

            // Controllo il metodo HTTP
            if (!method.equals("GET")) {
                // Rispondo con 406 (Not Acceptable) se il metodo non è GET
                sendResponse(out, 406, "Not Acceptable", "Only GET method is allowed.");
                return;
            }

            // Se il path finisce con una barra, aggiungiamo "index.html"
            if (path.endsWith("/")) {
                path += "index.html";
            }

            // Creo il file path completo
            Path filePath = Paths.get(BASE_DIR, path);
            System.out.println("filepath: " + filePath);

            // Se la risorsa è una directory (es. /ciccio), rispondiamo con un redirect 302
            if (Files.isDirectory(filePath)) {
                sendRedirect(out, path + "/");
                return;
            }

            // Se la risorsa è un file, rispondiamo con il file
            if (Files.exists(filePath) && !Files.isDirectory(filePath)) {
                String contentType = getContentType(filePath);
                byte[] content = Files.readAllBytes(filePath);
                sendFileResponse(out, 200, "OK", contentType, content);
            } else {
                // Se la risorsa non esiste, rispondiamo con un errore 404
                sendResponse(out, 404, "Not Found", "<h1>404 Not Found</h1>");
            }

            // Chiudo la connessione
            out.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Invia una risposta generica con un messaggio
    private void sendResponse(PrintWriter out, int statusCode, String statusMessage, String message) {
        out.println("HTTP/1.1 " + statusCode + " " + statusMessage);
        out.println("Server: Cicciserver");
        out.println("Content-Type: text/html");
        out.println("Content-Length: " + message.length());
        out.println("");  // Linea vuota che separa gli header dal corpo della risposta
        out.println(message);
    }

    // Invia una risposta con il file
    private void sendFileResponse(PrintWriter out, int statusCode, String statusMessage, String contentType, byte[] content) throws IOException {
        out.println("HTTP/1.1 " + statusCode + " " + statusMessage);
        out.println("Server: Cicciserver");
        out.println("Content-Type: " + contentType);
        out.println("Content-Length: " + content.length);
        out.println("");  // Linea vuota che separa gli header dal corpo della risposta
        out.flush();  // Assicurati che gli header vengano inviati prima del corpo
        out.write(new String(content));
    }

    // Invia una risposta di redirect (302)
    private void sendRedirect(PrintWriter out, String path) {
        out.println("HTTP/1.1 302 Found");
        out.println("Server: Cicciserver");
        out.println("Location: " + path);  // Aggiungi la / finale
        out.println("");  // Linea vuota che separa gli header dal corpo della risposta
    }

    // Ottieni il tipo di contenuto in base all'estensione del file
    private String getContentType(Path path) {
        String extension = getFileExtension(path);
        switch (extension.toLowerCase()) {
            case "html":
                return "text/html";
            case "css":
                return "text/css";
            case "js":
                return "application/javascript";
            case "jpg":
            case "jpeg":
                return "image/jpeg";
            case "png":
                return "image/png";
            case "gif":
                return "image/gif";
            default:
                return "application/octet-stream";  // Default per file binari
        }
    }

    // Ottieni l'estensione del file (senza il punto iniziale)
    private String getFileExtension(Path path) {
        String fileName = path.getFileName().toString();
        int dotIndex = fileName.lastIndexOf('.');
        return dotIndex != -1 ? fileName.substring(dotIndex + 1) : "";
    }
}
