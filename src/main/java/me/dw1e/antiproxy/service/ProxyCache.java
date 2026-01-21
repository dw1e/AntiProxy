package me.dw1e.antiproxy.service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class ProxyCache {

    private final long expireMs;
    private final Map<String, Entry> map = new ConcurrentHashMap<>();

    public ProxyCache(int hours) {
        this.expireMs = hours * 3600_000L;
    }

    public Boolean get(String ip) {
        Entry e = map.get(ip);
        if (e == null) return null;

        if (System.currentTimeMillis() - e.time > expireMs) {
            map.remove(ip);
            return null;
        }

        return e.proxy;
    }

    public void put(String ip, boolean proxy) {
        map.put(ip, new Entry(proxy));
    }

    private static class Entry {
        final boolean proxy;
        final long time = System.currentTimeMillis();

        Entry(boolean proxy) {
            this.proxy = proxy;
        }
    }
}
