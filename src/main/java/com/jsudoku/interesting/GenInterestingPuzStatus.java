package com.jsudoku.interesting;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class GenInterestingPuzStatus implements Runnable{

    GenInterestingPuz puz;
    GenInterestingRegister reg;
    int port;

    public GenInterestingPuzStatus(GenInterestingPuz gp, GenInterestingRegister reg){
        this.puz = gp;
        this.reg = reg;
    }
    @Override
    public void run() {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Listening on port " + port);

            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Client connected: " + clientSocket.getInetAddress());

                try (BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                     PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)) {

                    String command;
                    String reply;
                    while ((command = in.readLine()) != null) {
                        System.out.println("Received command: " + command);
                        reply = workingOnCmd(command);
                        out.println(reply);
                    }
                } catch (IOException e) {
                    System.err.println("Error reading from client: " + e.getMessage());
                } finally {
                    clientSocket.close();
                }
            }
        } catch (IOException e) {
            System.err.println("Could not listen on port: " + port);
            System.exit(-1);
        }
    }

    private String workingOnCmd(String command) {
        StringBuilder st = new StringBuilder();
        if("status".equals(command)){
            return reg.toString();
        }

        return st.toString();
    }
}
