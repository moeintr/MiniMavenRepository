package repository;

import java.io.*;
import java.net.Socket;
import java.nio.file.Files;

public class Client {
    public static void main(String[] args) {

        System.out.println("SimpleClient Code Started...");

        String ip = "127.0.0.1";
        int port = 1234;
        String downloadDir = "download";

        try (
            Socket socket = new Socket(ip, port);
            OutputStream socketOutputStream = socket.getOutputStream();
            InputStream socketInputStream = socket.getInputStream();
            DataInputStream dataInputStream = new DataInputStream(socketInputStream)
        ) {

            System.out.println("Sending mop.xml file to server");

            Files.copy( new File("mop.xml").toPath(), socketOutputStream );

            socketOutputStream.flush();
            socket.shutdownOutput();

            int fileCount = dataInputStream.readInt();
            File[] files = new File[fileCount];

            System.out.println("Getting the files:");

            for (File file: files) {
                long fileLength = dataInputStream.readLong();
                String fileName = dataInputStream.readUTF();

                file = new File(downloadDir + "/" + fileName);
                file.getParentFile().mkdirs();

                System.out.println("File name: " + fileName);

                try (
                    FileOutputStream fileOutputStream = new FileOutputStream(file);
                    OutputStream outputStream = fileOutputStream;
                ) {
                    for (int j = 0; j < fileLength; j++) {
                        outputStream.write( socketInputStream.read() );
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
