package xyz.rive.aserver.vendor;

import xyz.rive.aserver.common.Track;

import java.util.List;
import java.util.Map;

public abstract class AbstractService implements ApiService {

    @Override
    public List<Track> searchSongs(String keyword) {
        RequestTemplate<List<Track>> template = getSearchSongsTemplate(keyword);
        if (template == null) {
            return null;
        }
        return template.invoke();
    }

    public abstract RequestTemplate<List<Track>> getSearchSongsTemplate(String keyword);

    @Override
    public Track getLrc(Map<String, String> params) {
        RequestTemplate<Track> template = getLrcTemplate(params);
        if (template == null) {
            return null;
        }
        return template.invoke();
    }

    public abstract RequestTemplate<Track> getLrcTemplate(Map<String, String> params);
}
