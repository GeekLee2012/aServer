package xyz.rive.aserver.vendor;

import xyz.rive.aserver.common.Track;

import java.util.List;
import java.util.Map;

public interface ApiService {
    List<Track> searchSongs(String keyword);
    Track getLrc(Map<String, String> params);
}
