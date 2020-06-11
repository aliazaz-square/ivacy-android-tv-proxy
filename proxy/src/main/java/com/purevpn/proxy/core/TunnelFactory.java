package com.purevpn.proxy.core;


import com.purevpn.proxy.tunnel.Config;
import com.purevpn.proxy.tunnel.RawTunnel;
import com.purevpn.proxy.tunnel.Tunnel;
import com.purevpn.proxy.tunnel.httpconnect.HttpConnectConfig;
import com.purevpn.proxy.tunnel.httpconnect.HttpConnectTunnel;

import java.net.InetSocketAddress;
import java.nio.channels.Selector;
import java.nio.channels.SocketChannel;

public class TunnelFactory {

    public static Tunnel wrap(SocketChannel channel, Selector selector) {
        return new RawTunnel(channel, selector);
    }

    public static Tunnel createTunnelByConfig(InetSocketAddress destAddress, Selector selector) throws Exception {
        if (destAddress.isUnresolved()) {
            Config config = ProxyConfig.Instance.getDefaultTunnelConfig(destAddress);
            if (config instanceof HttpConnectConfig) {
                return new HttpConnectTunnel((HttpConnectConfig) config, selector);
            }
            throw new Exception("The config is unknown.");
        } else {
            return new RawTunnel(destAddress, selector);
        }
    }

}
