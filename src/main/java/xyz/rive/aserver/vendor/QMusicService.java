package xyz.rive.aserver.vendor;

import com.fasterxml.jackson.databind.JsonNode;
import xyz.rive.aserver.common.Track;

import java.util.*;

import static xyz.rive.aserver.Utils.*;

public class QMusicService extends AbstractService {
    public final String SOURCE_NAME = "QQ Music";
    private final String REFERER = "https://y.qq.com/";
    private final String DOMAIN = "https://u.y.qq.com";
    private final String API_URI = "/cgi-bin/musicu.fcg";

    private String getAlbumCoverUrl(String albumMid, int size) {
        return String.format("https://y.qq.com/music/photo_new/T002R%sx%sM000%s.jpg?max_age=2592000",
                size, size, albumMid);
    }

    private String getAlbumCoverUrl(String albumMid) {
        return getAlbumCoverUrl(albumMid, 300);
    }

    @Override
    public RequestTemplate<List<Track>> getSearchSongsTemplate(String keyword) {
        return new RequestTemplate<List<Track>>() {
            @Override
            public String getUrl() {
                return DOMAIN + API_URI;
            }

            @Override
            public String getMethod() {
                return "POST";
            }

            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                headers.put("Origin", REFERER);
                headers.put("Referer", REFERER);
                return headers;
            }

            @Override
            public boolean isJsonRequestBody() {
                return true;
            }

            @Override
            public Map<String, Object> getParams() {
                Map<String, Object> params = new TreeMap<>();

                Map<String, Object> comm = new TreeMap<>();
                comm.put("ct", "6");
                comm.put("cv", "80500");

                Map<String, Object> param = new TreeMap<>();
                param.put("num_per_page", 30);
                param.put("page_num", 1);
                param.put("query", trim(keyword));
                param.put("search_type", 0);
                param.put("grp", 1);

                Map<String, Object> req1 = new TreeMap<>();
                req1.put("module", "music.search.SearchCgiService");
                req1.put("method", "DoSearchForQQMusicDesktop");
                req1.put("param", param);

                params.put("comm", comm);
                params.put("req1", req1);
                return params;
            }

            @Override
            public List<Track> handleResult(String result) {
                JsonNode listNode = json(result, "req1/data/body/song/list");
                if (listNode == null || !listNode.isArray()) {
                    return null;
                }
                List<Track> tracks = new ArrayList<>();
                for (Iterator<JsonNode> iter = listNode.elements(); iter.hasNext();) {
                    JsonNode item = iter.next();
                    Track track = new Track();
                    track.setId(item.path("id").asText());
                    track.setTitle(item.path("name").asText());
                    track.setAlbum(item.path("album").path("name").asText());
                    track.setCover(getAlbumCoverUrl(item.path("album").path("mid").asText()));
                    JsonNode singerNode = item.path("singer");
                    if (singerNode != null && singerNode.isArray()) {
                        StringBuilder builder = new StringBuilder();
                        for (Iterator<JsonNode> iter1 = singerNode.elements(); iter1.hasNext();) {
                            builder.append(iter1.next().path("name").asText()).append("、");
                        }
                        track.setArtist(builder.deleteCharAt(builder.length() - 1).toString());
                    }
                    track.setDuration(item.path("interval").asDouble() / 60D);
                    track.setSource(SOURCE_NAME);
                    track.addExtra("mid", item.path("mid").asText());
                    tracks.add(track);
                }
                return tracks;
            }
        };
    }

    @Override
    public RequestTemplate<Track> getLrcTemplate(Map<String, String> rParams) {
        return new RequestTemplate<Track>() {
            @Override
            public String getUrl() {
                return DOMAIN + API_URI;
            }

            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                headers.put("Origin", REFERER);
                headers.put("Referer", REFERER);
                return headers;
            }

            @Override
            public Map<String, Object> getParams() {
                Map<String, Object> params = new TreeMap<>();

                Map<String, Object> comm = new TreeMap<>();
                comm.put("tmeAppID", "qqmusic");
                comm.put("authst", "");
                comm.put("uid", "5019772269");
                comm.put("gray", "1");
                comm.put("OpenUDID", "2057708153c9fc13f0e801c14d39af5fccdfdc60");
                comm.put("ct", "6");
                comm.put("patch", "2");
                comm.put("sid", "202304202127285019772269");
                comm.put("wid", "2722428046011261952");
                comm.put("cv", "80605");
                comm.put("qq", "");
                comm.put("nettype", "2");

                Map<String, Object> param = new TreeMap<>();
                param.put("trans_t", 0);
                param.put("roma_t", 0);
                param.put("lrc_t", 0);
                param.put("interval", parseInt(rParams.get("duration")));
                param.put("trans", 1);
                param.put("ct", 6);
                param.put("singerName", base64(rParams.get("artist")));
                param.put("type", 0);
                param.put("qrc_t", 0);
                param.put("cv", 80605);
                param.put("roma", 1);
                param.put("songID", parseInt(rParams.get("id")));
                param.put("qrc", 0);
                param.put("albumName", base64(rParams.get("album")));
                param.put("songName", base64(rParams.get("title")));

                Map<String, Object> req1 = new TreeMap<>();
                req1.put("module", "music.musichallSong.PlayLyricInfo");
                req1.put("method", "GetPlayLyricInfo");
                req1.put("param", param);

                Map<String, Object> params1 = new TreeMap<>();
                params1.put("comm", comm);
                params1.put("req1", req1);

                params.put("data", stringify(params1));
                return params;
            }

            @Override
            public Track handleResult(String result) {
                JsonNode dataNode = json(result, "req1/data");
                if (dataNode == null) {
                    return null;
                }

                Track track = new Track();
                track.setId(rParams.get("id"));
                track.setTitle(rParams.get("title"));
                track.setArtist(rParams.get("artist"));
                track.setAlbum(rParams.get("album"));
                track.setDuration(parseInt(rParams.get("duration")) / 60D);
                track.setSource(SOURCE_NAME);
                JsonNode lrcNode = dataNode.path("lyric");
                JsonNode trcNode = dataNode.path("trans");
                if (lrcNode != null) {
                    track.setLrc(debase64(lrcNode.asText()));
                }
                if (trcNode != null) {
                    track.setTrc(debase64(trcNode.asText()));
                }
                return track;
            }

        };
    }
}
