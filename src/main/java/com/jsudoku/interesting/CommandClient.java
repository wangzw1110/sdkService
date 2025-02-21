package com.jsudoku.interesting;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class CommandClient {
    private String serverAddress;
    private int port;

    public CommandClient(String serverAddress, int port) {
        this.serverAddress = serverAddress;
        this.port = port;
    }

    public void sendCommand(String command) {
        try (Socket socket = new Socket(serverAddress, port);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            // 发送命令
            out.println(command);
            System.out.println("Sent command: " + command);

            // 接收响应
            String response = in.readLine();
            System.out.println("Received response: " + response);
        } catch (IOException e) {
            System.err.println("Error connecting to server: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        String serverAddress = "localhost"; // 服务器地址
        int port = 12345; // 服务器端口号
        CommandClient client = new CommandClient(serverAddress, port);

        Scanner scanner = new Scanner(System.in);
        System.out.println("Enter commands to send to the server (type 'exit' to quit):");

        while (true) {
            String command = scanner.nextLine();
            if ("exit".equalsIgnoreCase(command)) {
                break; // 退出循环
            }
            client.sendCommand(command);
        }

        scanner.close();
    }
}