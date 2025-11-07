package repository;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;

public class Server {
    public static void main(String[] args) {

        System.out.println("Repository SimpleServer Started...");

        try (
                ServerSocket serverSocket = new ServerSocket(1234);
                Socket clientSocket = serverSocket.accept();
                InputStream inputStream = clientSocket.getInputStream();
                OutputStream outputStream = clientSocket.getOutputStream();
                DataOutputStream dataOutputStream = new DataOutputStream(outputStream)
        ) {
            NonClosableInputStream nonClosableStream = new NonClosableInputStream(inputStream);
            String[] groupIds = XmlHandler.parsXml(nonClosableStream);

            ArrayList<String> directories = PropHandler.repoBrowser(groupIds);
            ArrayList<String> filePaths = getFilePaths(directories);

            dataOutputStream.writeInt( filePaths.size() );

            for (String path: filePaths) {

                File file = new File(path);

                long length = file.length();
                dataOutputStream.writeLong(length);

                dataOutputStream.writeUTF(path);

                try (
                    FileInputStream fis = new FileInputStream(file)
                ) {

                    int theByte;
                    while ( (theByte = fis.read()) != -1 ) {
                        outputStream.write(theByte);
                    }

                }

            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static ArrayList<String> getFilePaths(ArrayList<String> directories) {

        ArrayList<String> filePaths = new ArrayList();

        for (String directory : directories) {

            File folder = new File(directory);
            File[] listOfFiles = folder.listFiles();

            for (File listOfFile : listOfFiles) {
                if (listOfFile.isFile()) {
                    filePaths.add(directory + "/" + listOfFile.getName());
                }
            }
        }

        return filePaths;
    }
}
