import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;

public class Main {
    public static void main(String[] args) throws Exception {
        int port = 8080;
        HttpServer server = HttpServer.create(new InetSocketAddress("localhost", port), 0);
        server.createContext("/api/employees", new EmployeeHandler()); // REST API
        server.createContext("/", new StaticHandler());                // HTML, CSS, JS
        server.start();
        System.out.println("Employee Management System running at http://localhost:" + port);
    }
}
