// Compile & Run (Java 8+ compatible): javac DemoServer.java && java DemoServer
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

public class DemoServer {
    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        // Serve index.html
        server.createContext("/", new HttpHandler() {
            @Override
            public void handle(HttpExchange exchange) throws IOException {
                byte[] bytes = Files.readAllBytes(Paths.get("index.html"));
                exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
                exchange.sendResponseHeaders(200, bytes.length);
                OutputStream os = exchange.getResponseBody();
                os.write(bytes);
                os.close();
            }
        });

        // Handle POST /register
        server.createContext("/register", new RegisterHandler());
        server.setExecutor(null);
        System.out.println("Java HTTP Server running at http://localhost:8080");
        server.start();
    }

    static class RegisterHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                String body = readStream(exchange.getRequestBody());
                Map<String, String> form = parseForm(body);

                String name = escapeHtml(form.containsKey("student_name") ? form.get("student_name") : "Student");
                String rawCourse = form.containsKey("course") ? form.get("course") : "Java Enterprise|14000";
                String[] courseParts = rawCourse.split("\\|");
                String courseName = escapeHtml(courseParts[0]);
                double baseFee = Double.parseDouble(courseParts[1]);
                int marks = Integer.parseInt(form.containsKey("marks") ? form.get("marks") : "0");

                // Strictly typed Java business logic
                double discount = (marks >= 80) ? (baseFee * 0.20) : 0.0;
                double finalFee = baseFee - discount;
                String status = (marks >= 80) ? "20% Merit Scholarship Applied" : "Standard Fee";

                System.out.printf("[JAVA SERVER] Processed: %s | Course: %s | Marks: %d%% | Payable: Rs. %.2f%n",
                        name, courseName, marks, finalFee);

                String html = "<!DOCTYPE html><html><head><meta charset='UTF-8'><title>Java Receipt</title></head>"
                        + "<body style='font-family:Arial,sans-serif;background:#fffbeb;padding:30px;'>"
                        + "<div style='max-width:480px;margin:auto;background:#fff;padding:24px;border-radius:10px;border-top:5px solid #d97706;box-shadow:0 4px 12px rgba(0,0,0,0.08);'>"
                        + "<span style='background:#fef3c7;color:#92400e;padding:4px 8px;border-radius:4px;font-size:12px;font-weight:bold;'>PROCESSED BY JAVA JVM SERVER</span>"
                        + "<h2 style='margin-top:12px;color:#78350f;'>Admission Fee Receipt</h2>"
                        + "<p><strong>Student Name:</strong> " + name + "</p>"
                        + "<p><strong>Course Track:</strong> " + courseName + "</p>"
                        + "<p><strong>Base Course Fee:</strong> Rs. " + String.format("%.2f", baseFee) + "</p>"
                        + "<p><strong>Exam Marks:</strong> " + marks + "% (" + status + ")</p>"
                        + "<p><strong>Discount Saved:</strong> Rs. " + String.format("%.2f", discount) + "</p>"
                        + "<hr><h3 style='color:#b45309;'>Net Payable Fee: Rs. " + String.format("%.2f", finalFee) + "</h3>"
                        + "<a href='http://localhost:8080/' style='display:inline-block;margin-top:12px;color:#b45309;font-weight:bold;'>&larr; Back to Portal</a>"
                        + "</div></body></html>";

                byte[] responseBytes = html.getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
                exchange.sendResponseHeaders(200, responseBytes.length);
                OutputStream os = exchange.getResponseBody();
                os.write(responseBytes);
                os.close();
            }
        }

        private String readStream(InputStream is) throws IOException {
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            byte[] chunk = new byte[1024];
            int n;
            while ((n = is.read(chunk)) != -1) {
                buffer.write(chunk, 0, n);
            }
            return buffer.toString("UTF-8");
        }

        private Map<String, String> parseForm(String body) throws UnsupportedEncodingException {
            Map<String, String> map = new HashMap<>();
            for (String pair : body.split("&")) {
                String[] kv = pair.split("=", 2);
                if (kv.length == 2) {
                    map.put(URLDecoder.decode(kv[0], "UTF-8"), URLDecoder.decode(kv[1], "UTF-8"));
                }
            }
            return map;
        }

        private String escapeHtml(String s) {
            return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        }
    }
}
