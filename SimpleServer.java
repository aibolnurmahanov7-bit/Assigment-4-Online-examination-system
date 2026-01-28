import java.io.*;
import java.net.*;
import java.util.*;
import com.google.gson.Gson;

public class SimpleServer {
    public static void main(String[] args) throws IOException {
        System.out.println("=== STARTING SERVER ===");
        ServerSocket serverSocket = new ServerSocket(9999);
        System.out.println("Server started on http://localhost:9999");
        System.out.println("Waiting for connections...");

        Gson gson = new Gson();

        while (true) {
            Socket clientSocket = serverSocket.accept();
            handleRequest(clientSocket, gson);
        }
    }

    private static void handleRequest(Socket socket, Gson gson) throws IOException {
        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

        String requestLine = in.readLine();
        if (requestLine == null) return;

        String[] requestParts = requestLine.split(" ");
        String path = requestParts[1];

        String response = "";
        String contentType = "text/plain";

        if (path.equals("/api/candidates")) {
            try {
                List<Map<String, Object>> candidates = new ArrayList<>();

                Map<String, Object> c1 = new HashMap<>();
                c1.put("id", 1);
                c1.put("name", "Anna Sidorova");
                c1.put("email", "anna@sidorova.com");
                c1.put("specialization", "Java");
                c1.put("score", 85);
                candidates.add(c1);

                Map<String, Object> c2 = new HashMap<>();
                c2.put("id", 2);
                c2.put("name", "Petr Ivanov");
                c2.put("email", "petr@test.com");
                c2.put("specialization", "Python");
                c2.put("score", 92);
                candidates.add(c2);

                response = gson.toJson(candidates);
                contentType = "application/json";
            } catch (Exception e) {
                response = "Error: " + e.getMessage();
            }
        }
        else if (path.equals("/api/exams")) {
            try {
                List<Map<String, Object>> exams = new ArrayList<>();

                Map<String, Object> e1 = new HashMap<>();
                e1.put("id", 1);
                e1.put("name", "Java Advanced Exam");
                e1.put("category", "Programming");
                e1.put("totalQuestions", 10);
                exams.add(e1);

                Map<String, Object> e2 = new HashMap<>();
                e2.put("id", 2);
                e2.put("name", "Database Fundamentals");
                e2.put("category", "Databases");
                e2.put("totalQuestions", 15);
                exams.add(e2);

                response = gson.toJson(exams);
                contentType = "application/json";
            } catch (Exception e) {
                response = "Error: " + e.getMessage();
            }
        }
        else if (path.equals("/api/questions")) {
            try {
                List<Map<String, Object>> questions = new ArrayList<>();

                Map<String, Object> q1 = new HashMap<>();
                q1.put("id", 1);
                q1.put("text", "What is Stream API in Java?");
                q1.put("options", new String[]{"API for data streams", "API for input-output", "API for multithreading", "API for networking"});
                q1.put("correctOptionIndex", 0);
                q1.put("category", "Java");
                q1.put("difficulty", 3);
                questions.add(q1);

                Map<String, Object> q2 = new HashMap<>();
                q2.put("id", 2);
                q2.put("text", "What is PostgreSQL?");
                q2.put("options", new String[]{"NoSQL database", "Relational database", "Graph database", "Key-value store"});
                q2.put("correctOptionIndex", 1);
                q2.put("category", "Database");
                q2.put("difficulty", 2);
                questions.add(q2);

                response = gson.toJson(questions);
                contentType = "application/json";
            } catch (Exception e) {
                response = "Error: " + e.getMessage();
            }
        }
        else if (path.equals("/api/hello")) {
            response = "{\"message\": \"Online Exam API is working\"}";
            contentType = "application/json";
        }
        else {
            response = "{\"error\": \"Endpoint not found\"}";
            contentType = "application/json";
        }

        out.println("HTTP/1.1 200 OK");
        out.println("Content-Type: " + contentType);
        out.println();
        out.println(response);

        socket.close();
    }
}