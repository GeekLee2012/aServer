package xyz.rive.aserver.vendor;

import com.fasterxml.jackson.databind.JsonNode;
import xyz.rive.aserver.common.Track;

import java.util.*;

import static xyz.rive.aserver.Utils.*;
import static xyz.rive.aserver.Utils.aesEncryptBase64;

public class WyyMusicService extends AbstractService {
    public final String SOURCE_NAME = "Wyy Music";
    private final String REFERER = "https://music.163.com";
    private final String DOMAIN = "https://music.163.com";
    private final String SEARCH_API_URI = "/eapi/cloudsearch/pc";
    private final String LYRIC_API_URI = "/weapi/song/lyric";
    private final String EAPI_KEY = "e82ckenh8dichen8";
    private final String EAPI_PADDING_KEY = "36cd479b6b5";
    private final String MODULUS = "00e0b509f6259df8642dbc35662901477df22677ec152b5ff68ace615bb7b72"
            + "5152b3ab17a876aea8a5aa76d2e417629ec4ee341f56135fccf695280104e0312ecbd"
            + "a92557c93870114af6c9d05c4f7f0c3685b7a46bee255932575cce10b424d813cfe48"
            + "75d3e82047b97ddef52741d546b8e289dc6935b3ece0462db0a22b8e7";
    private final String NONCE = "0CoJUm6Qyw8W8jud";
    private final String PUBLIC_KEY = "010001";
    private final String IV = "0102030405060708";
    private final String CHOICE = "0123456789abcdef";


    public Map<String, Object> eapi(String url, String text) {
        String digest = md5(String.format("nobody%suse%smd5forencrypt", url, text));
        String[] data = { url, EAPI_PADDING_KEY, text, EAPI_PADDING_KEY, digest };
        StringJoiner joiner = new StringJoiner("-");
        for(String item : data) {
            joiner.add(item);
        }
        String src = joiner.toString();
        String encParams = trim(aesEncrypt(src, EAPI_KEY)).toUpperCase();

        Map<String, Object> params = new TreeMap<>();
        params.put("params", encParams);
        return params;
    }

    public Map<String, Object> weapi(String text) {
        String secretKey = randomText(CHOICE, 16);
        String base64Text = aesEncryptBase64(text, NONCE, IV);
        String encParams = aesEncryptBase64(base64Text, secretKey, IV);
        String encSecretKey = trim(rsaEncrypt(reverse(secretKey), PUBLIC_KEY, MODULUS));

        Map<String, Object> params = new TreeMap<>();
        params.put("params", encParams);
        params.put("encSecKey", encSecretKey);
        return params;
    }

    @Override
    public RequestTemplate<List<Track>> getSearchSongsTemplate(String keyword) {
        return new RequestTemplate<List<Track>>() {
            @Override
            public String getUrl() {
                return DOMAIN + SEARCH_API_URI;
            }

            @Override
            public String getMethod() {
                return "POST";
            }

            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                headers.put("Origin", "https://music.163.com/search/");
                headers.put("Referer", "https://music.163.com/search/");
                return headers;
            }

            @Override
            public Map<String, Object> getParams() {
                Map<String, Object> params = new LinkedHashMap<>();
                params.put("s", trim(keyword));
                params.put("type", 1);
                params.put("offset", 0);
                params.put("limit", 30);
                params.put("total", true);
                return eapi("/api/cloudsearch/pc", stringify(params));
            }

            @Override
            public List<Track> handleResult(String result) {
                JsonNode listNode = json(result, "result/songs");
                if (listNode == null || !listNode.isArray()) {
                    return null;
                }
                List<Track> tracks = new ArrayList<>();
                for (Iterator<JsonNode> iter = listNode.elements(); iter.hasNext();) {
                    JsonNode item = iter.next();
                    Track track = new Track();
                    track.setId(item.path("id").asText());
                    track.setTitle(item.path("name").asText());
                    track.setAlbum(item.path("al").path("name").asText());
                    track.setCover(item.path("al").path("picUrl").asText());
                    JsonNode singerNode = item.path("ar");
                    if (singerNode != null && singerNode.isArray()) {
                        StringBuilder builder = new StringBuilder();
                        for (Iterator<JsonNode> iter1 = singerNode.elements(); iter1.hasNext();) {
                            builder.append(iter1.next().path("name").asText()).append("、");
                        }
                        track.setArtist(builder.deleteCharAt(builder.length() - 1).toString());
                    }
                    track.setDuration(item.path("dt").asDouble() / 1000D / 60D);
                    track.setSource(SOURCE_NAME);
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
                return DOMAIN + LYRIC_API_URI;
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
            public Map<String, Object> getParams() {
                Map<String, Object> params = new LinkedHashMap<>();
                params.put("id", rParams.get("id"));
                params.put("lv", -1);
                params.put("tv", -1);
                params.put("csrf_token", "");
                return weapi(stringify(params));
            }

            @Override
            public Track handleResult(String result) {
                JsonNode dataNode = json(result);
                if (dataNode == null) {
                    return null;
                }

                Track track = new Track();
                track.setId(rParams.get("id"));
                track.setTitle(rParams.get("title"));
                track.setArtist(rParams.get("artist"));
                track.setAlbum(rParams.get("album"));
                track.setDuration(parseInt(rParams.get("duration")));
                track.setSource(SOURCE_NAME);
                JsonNode lrcNode = dataNode.path("lrc");
                JsonNode trcNode = dataNode.path("tlyric");
                if (lrcNode != null) {
                    track.setLrc(lrcNode.path("lyric").asText());
                }
                if (trcNode != null) {
                    track.setTrc(trcNode.path("lyric").asText());
                }
                return track;
            }

        };
    }
}
