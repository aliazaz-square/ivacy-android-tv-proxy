package com.purevpn.proxy.tunnel.httpsconnect;


import com.purevpn.proxy.core.LocalVpnService;
import com.purevpn.proxy.core.ProxyConfig;
import com.purevpn.proxy.tunnel.Tunnel;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.util.Locale;


public class HttpsConnectTunnel extends Tunnel {

    private boolean m_TunnelEstablished;
    private boolean m_FirstPacket;
    private HttpsConnectConfig m_Config;

    public HttpsConnectTunnel(HttpsConnectConfig config, Selector selector) throws IOException {
        super(config.ServerAddress, selector);
        m_Config = config;
    }

    @Override
    protected void onConnected(ByteBuffer buffer) throws Exception {
        String request = "";
        if (ProxyConfig.Instance.getNetwork() != ProxyConfig.NETWORK.NO) {
            String proxyAuth = ProxyConfig.Instance.getAuth();
            request = String.format(Locale.ENGLISH, "CONNECT %s:%d HTTP/1.0\r\nProxy-Connection: keep-alive\r\nUser-Agent: %s\r\nX-App-Install-ID: %s\r\nProxy-Authorization: Basic %s\r\n\r\n",
                    m_DestAddress.getHostName(),
                    m_DestAddress.getPort(),
                    ProxyConfig.Instance.getUserAgent(),
                    ProxyConfig.AppInstallID,
                    proxyAuth);
        } else {
            request = String.format(Locale.ENGLISH, "CONNECT %s:%d HTTP/1.0\r\nProxy-Connection: keep-alive\r\nUser-Agent: %s\r\nX-App-Install-ID: %s\r\n\r\n",
                    m_DestAddress.getHostName(),
                    m_DestAddress.getPort(),
                    ProxyConfig.Instance.getUserAgent(),
                    ProxyConfig.AppInstallID);
        }

        buffer.clear();
        buffer.put(request.getBytes());
        buffer.flip();
        if (this.write(buffer, true)) {
            this.beginReceive();
        }
    }

    @Override
    protected void afterReceived(ByteBuffer buffer) throws Exception {
        if (!m_TunnelEstablished) {
            String response = new String(buffer.array(), buffer.position(), 12);
            if (response.matches("^HTTP/1.[01] 200$")) {
                buffer.limit(buffer.position());
            } else if (response.matches("^HTTP/1.[01] 407$")) {
                String realmString = new String(buffer.array(), buffer.position(), buffer.array().length - buffer.position());
                String realmCheck = realmString.substring(realmString.indexOf("Proxy-Authenticate"), realmString.indexOf("\r\n", realmString.indexOf("Proxy-Authenticate")));
                if (realmCheck.matches("^Proxy-Authenticate: Basic realm=.*PureVPN Networks.*")) {
                    ProxyConfig.Instance.setNetwork(ProxyConfig.NETWORK.PUREVPN);
                } else if (realmCheck.matches("^Proxy-Authenticate: Basic realm=.*Web-Proxy.*")) {
                    ProxyConfig.Instance.setNetwork(ProxyConfig.NETWORK.DIVY);
                } else {
                    ProxyConfig.Instance.setNetwork(ProxyConfig.NETWORK.NO);
                }
                throw new Exception(String.format(Locale.ENGLISH, "Proxy server responds an error: %s", response));

            } else {
                throw new Exception(String.format(Locale.ENGLISH, "Proxy server responds an error: %s", response));
            }

            m_TunnelEstablished = true;
            m_FirstPacket = true;
            super.onTunnelEstablished();
        } else if (m_FirstPacket) {
            // Workaround for mysterious "Content-Length: 0" after handshaking.
            // Possible a bug of golang.
            // Also need to remove "\r\n" afterward.
            String response = new String(buffer.array(), buffer.position(), 17);
            if (response.matches("^Content-Length: 0$")) {
                buffer.position(buffer.position() + 17);
            }
            while (true) {
                response = new String(buffer.array(), buffer.position(), 2);
                if (response.matches("^\r\n$")) {
                    buffer.position(buffer.position() + 2);
                } else {
                    break;
                }
            }
            m_FirstPacket = false;
        }
    }

    @Override
    public void connect(InetSocketAddress destAddress) throws Exception {
        if (LocalVpnService.Instance.protect(m_InnerChannel.socket())) {
            m_DestAddress = destAddress;
            m_InnerChannel.register(m_Selector, SelectionKey.OP_CONNECT, this);
            m_InnerChannel.connect(m_ServerEP);
        } else {
            throw new Exception("VPN protect socket failed.");
        }
    }

    @Override
    protected boolean isTunnelEstablished() {
        return m_TunnelEstablished;
    }

    @Override
    protected void beforeSend(ByteBuffer buffer) throws Exception {
        // Nothing
    }

    @Override
    protected void onDispose() {
        m_Config = null;
    }


}