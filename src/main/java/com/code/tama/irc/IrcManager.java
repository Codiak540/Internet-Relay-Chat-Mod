package com.code.tama.irc;

import java.io.*;
import java.net.Socket;

public class IrcManager {
    private static Socket socket;
    private static BufferedWriter writer;
    private static String nick = "MinecraftUser" + (int)(Math.random() * 1000);
    private static String currentChannel = "#"; // default, updated when joining

    public static void connect(String host, int port) {
        disconnect();
        new Thread(() -> {
            try {
                socket = new Socket(host, port);
                writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));
                BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));

                writer.write("NICK " + nick + "\r\n");
                writer.write("USER " + nick + " 8 * :Minecraft IRC\r\n");
                writer.flush();

                String line;
                while ((line = reader.readLine()) != null) {
                    IrcMod.enqueueLine(line);
                }

                IrcMod.enqueueLine("Connected!");
            } catch (Exception e) {
                IrcMod.enqueueLine("IRC connection error " + e.getMessage());
            }
        }, "IRC-Thread").start();
    }

    public static void changeNick(String newNick) {
        if (writer != null) {
            try {
                writer.write("NICK " + newNick + "\r\n");
                writer.flush();
                nick = newNick;
            } catch (IOException ignored) {}
        }
    }

    public static void joinChannel(String channel) {
        if (writer != null) {
            try {
                writer.write("JOIN " + channel + "\r\n");
                writer.flush();
                currentChannel = channel;
                IrcMod.enqueueLine("Joined channel " + channel);
            } catch (IOException ignored) {}
        }
    }

    public static void sendMessage(String message) {
        if (writer != null && currentChannel != null) {
            try {
                writer.write("PRIVMSG " + currentChannel + " :" + message + "\r\n");
                writer.flush();
                IrcMod.enqueueLine(IrcMod.ALR_FORMATTED + "§a<" + nick + "@" + currentChannel + "> §f" + message);
            } catch (IOException ignored) {}
        }
    }

    public static void disconnect() {
        if (socket != null) {
            try {
                writer.write("QUIT :Leaving Minecraft IRC\r\n");
                writer.flush();
                socket.close();
            } catch (Exception ignored) {}
            socket = null;
            writer = null;
        }
    }
}
