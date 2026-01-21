package me.dw1e.antiproxy.provider;

public interface ProxyProvider {

    boolean isEnabled();

    boolean isProxy(String ip) throws Exception;
}
