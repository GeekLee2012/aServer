package xyz.rive.aserver.handler;

import com.sun.net.httpserver.HttpExchange;
import xyz.rive.aserver.common.Track;
import xyz.rive.aserver.common.ReplyMsg;
import xyz.rive.aserver.vendor.ApiService;
import xyz.rive.aserver.vendor.QMusicService;
import xyz.rive.aserver.vendor.WyyMusicService;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import static xyz.rive.aserver.Utils.*;

public class SearchHandler extends AbstractHandler {
    public static final String CONTEXT_PREFIX = "/search";
    public static final String CONTEXT1 = CONTEXT_PREFIX + "/qm";
    public static final String CONTEXT2 = CONTEXT_PREFIX + "/wy";

    private QMusicService qmService;
    private WyyMusicService wyyService;

    private QMusicService getQmService() {
        if (qmService == null) {
            qmService = new QMusicService();
        }
        return qmService;
    }

    private WyyMusicService getWyyMusicService() {
        if (wyyService == null) {
            wyyService = new WyyMusicService();
        }
        return wyyService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        if (!path.startsWith(CONTEXT_PREFIX)) {
            error404(exchange);
            return ;
        }

        Map<String, String> params = getParameters(exchange);
        try {
            ReplyMsg<?> reply = null;
            if (path.endsWith("/qm/songs")) {
                reply = searchSongs(getQmService(), params);
            } else if (path.endsWith("/wy/songs")) {
                reply = searchSongs(getWyyMusicService(), params);
            } else if (path.endsWith("/qm/lrc")) {
                reply = getLrc(getQmService(), params);
            } else if (path.endsWith("/wy/lrc")) {
                reply = getLrc(getWyyMusicService(), params);
            }

            if (reply == null) {
                error404(exchange);
                return ;
            }

            responseJson(exchange, reply);
        } catch (Exception e) {
            error500(exchange, e);
        }

    }

    private ReplyMsg<List<Track>> searchSongs(ApiService service, Map<String, String> params) {
        StringBuilder builder = new StringBuilder();
        for (String key : params.keySet()) {
            builder.append(params.get(key)).append(" ");
        }
        return ReplyMsg.okMsg(service.searchSongs(trim(builder.toString())));
    }

    private ReplyMsg<Track> getLrc(ApiService service,Map<String, String> params) {
        return ReplyMsg.okMsg(service.getLrc(params));
    }


}
