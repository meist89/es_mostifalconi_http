package com.mostifalconi;

import java.io.*;
import java.net.*;

public class main {

    public static void main(String[] args) throws IOException {
        ServerSocket serverSocket = new ServerSocket(8080);
        System.out.println("Server in ascolto sulla porta 8080...");
        while (true) {
            Socket s = serverSocket.accept();
            MyThread t = new MyThread(s);
            t.start();
        }
    }
}