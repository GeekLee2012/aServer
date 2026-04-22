package xyz.rive.aserver;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Region;
import javafx.stage.Stage;
import xyz.rive.aserver.handler.SearchHandler;

import java.net.URL;
import java.util.ResourceBundle;

import static xyz.rive.aserver.Utils.*;

public class MainController implements Initializable  {

    @FXML
    private AnchorPane main_view;
    @FXML
    private TextField host_name;
    @FXML
    private TextField port;
    @FXML
    private Region start_btn;
    @FXML
    private Region stop_btn;
    @FXML
    private Region mini_btn;
    @FXML
    private Region quit_btn;
    @FXML
    private Label context1;
    @FXML
    private Label context2;
    @FXML
    private Label status;
    private int hostIndex = 0;
    private final ApplicationContext context = ApplicationContext.getInstance();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        Platform.runLater(() -> {
            host_name.deselect();
            port.requestFocus();
        });
        setupTip(start_btn,"启动");
        setupTip(stop_btn, "停止");
        setupTip(mini_btn, "最小化");
        setupTip(quit_btn, "退出");
        setupTip(context1, "点击右键，复制API地址到剪切板");
        setupTip(context2, "点击右键，复制API地址到剪切板");
    }

    protected Stage getStage() {
        return (Stage) main_view.getScene().getWindow();
    }

    private void setItemVisible(boolean visible, Node... items) {
        if (items != null) {
            for (Node item : items) {
                item.setManaged(visible);
                item.setVisible(visible);
            }
        }
    }

    public void startServer(MouseEvent event) {
        event.consume();
        SearchHandler handler = new SearchHandler();
        int serverPort = parseInt(port.getText());
        boolean success = context.startServer(
                serverPort,
                handler,
                SearchHandler.CONTEXT1,
                SearchHandler.CONTEXT2
        );
        if (success) {
            setItemVisible(false, start_btn, status);
            setItemVisible(true, stop_btn, context1, context2);
            context1.setText(SearchHandler.CONTEXT1);
            context2.setText(SearchHandler.CONTEXT2);
        } else {
            String reason = "发生冲突";
            if (serverPort < 0) {
                reason = "必须为纯数字";
            } else if (serverPort < 3000) {
                reason = "必须 >= 3000";
            } else if (serverPort > 9999) {
                reason = "必须 <= 9999";
            }
            status.setText(String.format("启动失败：端口\n%s", reason));
            setItemVisible(true, status);
        }
    }

    public void stopServer(MouseEvent event) {
        event.consume();
        context.stopServer();
        setItemVisible(true, start_btn);
        setItemVisible(false, stop_btn, context1, context2, status);
        context1.setText("");
        context2.setText("");
    }

    public void minimize(MouseEvent event) {
        event.consume();
        getStage().setIconified(true);
    }

    public void quitServer(MouseEvent event) {
        event.consume();
        context.exit();
    }

    public void switchHost(MouseEvent event) {
        event.consume();
        String[] hosts = { "localhost", "127.0.0.1", getLocalIp() };
        String host;
        do {
            host = hosts[++hostIndex % hosts.length];
        } while (host == null);
        host_name.setText(host);
    }

    public void doCopyUrl(MouseEvent event, String context) {
        event.consume();
        if (event.getButton() != MouseButton.SECONDARY) {
            return ;
        }

        String hostName = trim(host_name.getText());
        String serverPort = trim(port.getText());

        ClipboardContent content = new ClipboardContent();
        content.putString(String.format("http://%s:%s%s",
                hostName, serverPort, context));
        Clipboard.getSystemClipboard()
                .setContent(content);
    }

    public void copyUrl(MouseEvent event) {
        doCopyUrl(event, SearchHandler.CONTEXT1);
    }

    public void copyUrl2(MouseEvent event) {
        doCopyUrl(event, SearchHandler.CONTEXT2);
    }

}