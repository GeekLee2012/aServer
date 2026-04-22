package xyz.rive.aserver;

import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;

public class ApplicationContext {
    private static ApplicationContext instance;
    private HttpServer server;

    public static ApplicationContext getInstance() {
        if (instance == null) {
            instance = new ApplicationContext();
        }
        return instance;
    }

    public boolean startServer(int port, HttpHandler handler, String... paths) {
        if (port < 3000 || port > 9999) {
            return false;
        }
        if (server == null) {
            try {
                server = HttpServer.create(new InetSocketAddress(port), 0);
                server.setExecutor(null); // 默认线程池
                for (String path : paths) {
                    server.createContext(path, handler);
                }
                server.start();
                return true;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return false;
    }

    public void stopServer() {
        if (server != null) {
            server.stop(0);
            server = null;
        }
    }

    public void exit() {
        stopServer();
        System.exit(0);
    }

}
