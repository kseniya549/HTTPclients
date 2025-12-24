import java.io.*;

import java.net.ServerSocket;

import java.net.Socket;

import java.nio.charset.StandardCharsets;

import java.util.concurrent.ExecutorService;

import java.util.concurrent.Executors;


public class Server {

    private final int port;

    private final ExecutorService threadPool = Executors.newFixedThreadPool(64);


    public Server(int port) {

        this.port = port;

    }


    public void start() {

        try (ServerSocket serverSocket = new ServerSocket(port)) {

            while (!Thread.currentThread().isInterrupted()) {

                try {

                    Socket socket = serverSocket.accept();

                    threadPool.execute(() -> handleClient(socket));

                } catch (IOException e) {

                    e.printStackTrace();

                }

            }

        } catch (IOException e) {

            e.printStackTrace();

        } finally {

            threadPool.shutdownNow();

        }

    }
    private void handleClient(Socket socket) {
        try (socket;
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             OutputStream out = socket.getOutputStream()) {

            String requestLine = in.readLine();
            if (requestLine == null || requestLine.isEmpty()) {
                sendResponse(out, 400, "Bad Request", "Empty request");
                return;
            }

            // Парсим запрос
            Request request;
            try {
                request = new Request(requestLine);
            } catch (IllegalArgumentException e) {
                sendResponse(out, 400, "Bad Request", "Malformed request line");
                return;
            }

            // Читаем заголовки (можно игнорировать, но надо прочитать до тела)
            String header;
            while ((header = in.readLine()) != null && !header.isEmpty()) {
                // Можно позже использовать для Content-Length и т.д.
            }

            // Пример маршрутизации — только по пути
            if ("/".equals(request.getPath())) {
                String body = "<h1>Server is working!</h1>";
                sendResponse(out, 200, "OK", body);
            } else if ("/messages".equals(request.getPath())) {
                // Пример: поддержка ?last=5
                String lastParam = request.getQueryParam("last");
                int last = 10; // по умолчанию
                if (lastParam != null) {
                    try {
                        last = Integer.parseInt(lastParam);
                        if (last < 0 || last > 100) last = 10;
                    } catch (NumberFormatException ignored) {
                    }
                }
                String body = "<h1>Messages (last=" + last + ")</h1>";
                sendResponse(out, 200, "OK", body);
            } else {
                sendResponse(out, 404, "Not Found", "Page not found");
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }




    private void sendResponse(OutputStream out, int statusCode, String statusText, String body) throws IOException {

        byte[] bodyBytes = body.getBytes(StandardCharsets.UTF_8);

        String response =

                "HTTP/1.1 " + statusCode + " " + statusText + "\r\n" +

                        "Content-Type: text/html; charset=utf-8\r\n" +

                        "Content-Length: " + bodyBytes.length + "\r\n" +

                        "\r\n";

        out.write(response.getBytes(StandardCharsets.UTF_8));

        out.write(bodyBytes);

        out.flush();

    }

}



