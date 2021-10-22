package com.purevpn.proxy.core;


import android.util.Base64;

import com.purevpn.proxy.BuildConfig;
import com.purevpn.proxy.tcpip.CommonMethods;
import com.purevpn.proxy.tunnel.Config;
import com.purevpn.proxy.tunnel.httpconnect.HttpConnectConfig;
import com.purevpn.proxy.tunnel.httpsconnect.HttpsConnectConfig;

import java.math.BigInteger;
import java.net.InetSocketAddress;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;

public class ProxyConfig {
    public static final ProxyConfig Instance = new ProxyConfig();
    public final static boolean IS_DEBUG = BuildConfig.DEBUG;
    public final static int FAKE_NETWORK_MASK = CommonMethods.ipStringToInt("255.255.0.0");
    public final static int FAKE_NETWORK_IP = CommonMethods.ipStringToInt("26.25.0.0");
    public static final String PRIVATE_IPV4_ADDRESS = "172.19.0.1";
    public final static int NUMBER_OF_AUTH = 5;
    public static String AppInstallID;
    public static String AppVersion;

    //    ArrayList<IPAddress> m_IpList;
//    ArrayList<IPAddress> m_DnsList;
    ArrayList<Config> m_ProxyList;
    HashMap<String, Boolean> m_DomainMap;

    int m_dns_ttl = 10;
    String m_welcome_info = Constant.TAG;
    String m_session_name = Constant.TAG;
    String m_user_agent = System.getProperty("http.agent");
    int m_mtu = 1500;

    public enum NETWORK {
        PUREVPN,
        DIVY,
        NO
    }

    ;
    NETWORK network;
    String ProxyAuth;
    String ProxyAuthDivy;
    int auth407 = 0;
    boolean SSL_STATUS = false;

    public ProxyConfig() {
//        m_IpList = new ArrayList<>();
//        m_DnsList = new ArrayList<>();
        m_ProxyList = new ArrayList<>();
        m_DomainMap = new HashMap<>();

//        m_IpList.add(new IPAddress("26.26.26.2", 32));
//        m_DnsList.add(new IPAddress("119.29.29.29"));
//        m_DnsList.add(new IPAddress("223.5.5.5"));
//        m_DnsList.add(new IPAddress("8.8.8.8"));

        setNetwork(NETWORK.NO);
        this.SSL_STATUS = false;
    }

    public void setSSLStatus(boolean sslStatus) {
        this.SSL_STATUS = sslStatus;
    }

    public void addProxy(String proxy) {
        Config config;
        if (this.SSL_STATUS) {
            config = HttpsConnectConfig.Companion.parse(proxy);
        } else {
            config = HttpConnectConfig.parse(proxy);
        }
        m_ProxyList = new ArrayList<Config>();
        if (!m_ProxyList.contains(config)) {
            m_ProxyList.add(config);
        }
    }

    public boolean needProxyAmazon(String domain) {
        if (domain.contains("amazon")) {
            return true;
        }
        return false;
    }

    public static boolean isFakeIP(int ip) {
        return (ip & ProxyConfig.FAKE_NETWORK_MASK) == ProxyConfig.FAKE_NETWORK_IP;
    }

    public Config getDefaultProxy() {
        if (m_ProxyList.isEmpty()) {
            return HttpConnectConfig.parse("http://127.0.0.1:8787");
        } else {
            return m_ProxyList.get(0);
        }
    }

    public Config getDefaultTunnelConfig(InetSocketAddress destAddress) {
        return getDefaultProxy();
    }

//    public IPAddress getDefaultLocalIP() {
//        return m_IpList.get(0);
//    }

//    public ArrayList<IPAddress> getDnsList() {
//        return m_DnsList;
//    }

    public int getDnsTTL() {
        return m_dns_ttl;
    }

    public String getWelcomeInfo() {
        return m_welcome_info;
    }

    public String getSessionName() {
        return m_session_name;
    }

    public String getUserAgent() {
        return m_user_agent;
    }

    public int getMTU() {
        return m_mtu;
    }

    public void resetDomain(String[] items) {
        m_DomainMap.clear();
        addDomainToHashMap(items, 0, true);
    }

    private void addDomainToHashMap(String[] items, int offset, Boolean state) {
        for (int i = offset; i < items.length; i++) {
            String domainString = items[i].toLowerCase().trim();
            if (domainString.length() == 0) continue;
            if (domainString.charAt(0) == '.') {
                domainString = domainString.substring(1);
            }
            m_DomainMap.put(domainString, state);
        }
    }

    private Boolean getDomainState(String domain) {
        domain = domain.toLowerCase(Locale.ENGLISH);
        while (domain.length() > 0) {
            Boolean stateBoolean = m_DomainMap.get(domain);
            if (stateBoolean != null) {
                return stateBoolean;
            } else {
                int start = domain.indexOf('.') + 1;
                if (start > 0 && start < domain.length()) {
                    domain = domain.substring(start);
                } else {
                    return null;
                }
            }
        }
        return null;
    }

    public boolean needProxy(String host) {
        if (host != null) {
            Boolean stateBoolean = getDomainState(host);
            if (stateBoolean != null) {
                return stateBoolean.booleanValue();
            }

            try {
                if (!ChinaIpMaskManager.isIPInChina(host)) {
                    return true;
                }
            } catch (IllegalArgumentException ex) {
                // Ignore
            }
        }

        return false;
    }

    public boolean needProxy(int ip) {
        if (ip > 0) {
            if (isFakeIP(ip)) {
                return true;
            }

            if (!ChinaIpMaskManager.isIPInChina(ip)) {
                return true;
            }
        }

        return false;
    }

    public void setNetwork(NETWORK network) {
        this.network = network;
    }

    public NETWORK getNetwork() {
        return this.network;
    }

    public void setAuth(String userName, String password) {
        // Divy userName password
        try {
            MessageDigest mdEnc = MessageDigest.getInstance("MD5");
            mdEnc.update(userName.getBytes(), 0, userName.length());
            String username = new BigInteger(1, mdEnc.digest()).toString(16);
            while (username.length() < 32) {
                username = "0" + username;
            }
            ProxyAuthDivy = username + ":11111";
            ProxyAuthDivy = Base64.encodeToString(ProxyAuthDivy.getBytes(), Base64.DEFAULT);
            ProxyAuthDivy = ProxyAuthDivy.trim();
        } catch (NoSuchAlgorithmException ex) {
            //TODO: Handle it in main program
            ProxyAuthDivy = "";
        }

        // PureuserName password
        ProxyAuth = userName + ":" + password;
        ProxyAuth = Base64.encodeToString(ProxyAuth.getBytes(), Base64.DEFAULT);
        ProxyAuth = ProxyAuth.trim();

        System.out.println(ProxyAuth);
    }

    public String getAuth() {
        String auth = "";
        NETWORK np = getNetwork();
        switch (np) {
            case PUREVPN:
                auth = ProxyAuth;
                break;
            case DIVY:
                auth = ProxyAuthDivy;
                break;
        }
        return auth;
    }

    public void setAuth407() {
        auth407 = NUMBER_OF_AUTH;
    }

    public int getAuth407() {
        int count = auth407;
        if (auth407 > 0)
            auth407--;
        return count;
    }

    public static class IPAddress {
        public final String Address;
        public final int PrefixLength;

        public IPAddress(String address, int prefixLength) {
            this.Address = address;
            this.PrefixLength = prefixLength;
        }

        public IPAddress(String ipAddressString) {
            String[] arrStrings = ipAddressString.split("/");
            String address = arrStrings[0];
            int prefixLength = 32;
            if (arrStrings.length > 1) {
                prefixLength = Integer.parseInt(arrStrings[1]);
            }
            this.Address = address;
            this.PrefixLength = prefixLength;
        }

        @Override
        public String toString() {
            return String.format(Locale.ENGLISH, "%s/%d", Address, PrefixLength);
        }

        @Override
        public boolean equals(Object o) {
            if (o == null) {
                return false;
            } else {
                return this.toString().equals(o.toString());
            }
        }
    }

}