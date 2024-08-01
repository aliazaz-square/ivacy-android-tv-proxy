package com.purevpn.proxy.core;

import static androidx.core.app.NotificationCompat.PRIORITY_DEFAULT;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.SharedPreferences.Editor;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.VpnService;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.ParcelFileDescriptor;
import android.util.Log;

import androidx.core.app.NotificationCompat;

import com.purevpn.proxy.ProxyManager;
import com.purevpn.proxy.R;
import com.purevpn.proxy.dns.DnsPacket;
import com.purevpn.proxy.tcpip.CommonMethods;
import com.purevpn.proxy.tcpip.IPHeader;
import com.purevpn.proxy.tcpip.TCPHeader;
import com.purevpn.proxy.tcpip.UDPHeader;

import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class LocalVpnService extends VpnService implements Runnable {

    private static final long ONE_SECOND = 1 * 1000;

    public static LocalVpnService Instance;
    public static boolean IsRunning = false;

    private final String device = Build.DEVICE;
    private final String model = Build.MODEL;
    private final String version = "" + Build.VERSION.SDK_INT + " (" + Build.VERSION.RELEASE + ")";

    private static int ID;
    private static int LOCAL_IP;
    private static ConcurrentHashMap<OnStatusChangedListener, Object> m_OnStatusChangedListeners = new ConcurrentHashMap<>();

    private Thread m_VPNThread;
    private ParcelFileDescriptor m_VPNInterface;
    private TcpProxyServer m_TcpProxyServer;
    private DnsProxy m_DnsProxy;
    private FileOutputStream m_VPNOutputStream;

    private byte[] m_Packet;
    private IPHeader m_IPHeader;
    private TCPHeader m_TCPHeader;
    private UDPHeader m_UDPHeader;
    private ByteBuffer m_DNSBuffer;
    private static Handler m_Handler;
    private long m_SentBytes;
    private long m_ReceivedBytes;
    private long m_LastSentBytes;
    private long m_LastReceivedBytes;
    private long mConnectedNotificationTime;
    private String[] m_Blacklist;
    private String hostPort, host;
    private AppProxyNotification notificationConfigs;
    private boolean isServiceStopped = true;
    private long m_LastNotifiedTime;

    public static final String TRANSFER_BYTES = "TRANSFER_BYTES";
    public static final String TRANSFER_SESSION_DOWNLOAD = "TRANSFER_SESSION_DOWNLOAD";
    public static final String TRANSFER_SESSION_UPLOAD = "TRANSFER_SESSION_UPLOAD";
    public static final String TRANSFER_SPEED_DOWNLOAD = "TRANSFER_SPEED_DOWNLOAD";
    public static final String TRANSFER_SPEED_UPLOAD = "TRANSFER_SPEED_UPLOAD";
    public static final String TRANSFER_NOTIFICATION_CONFIGS = "TRANSFER_NOTIFICATION_CONFIGS";

    public LocalVpnService() {
        ID++;
        m_Handler = new Handler();
        m_Packet = new byte[20000];
        m_IPHeader = new IPHeader(m_Packet, 0);
        m_TCPHeader = new TCPHeader(m_Packet, 20);
        m_UDPHeader = new UDPHeader(m_Packet, 20);
        m_DNSBuffer = ((ByteBuffer) ByteBuffer.wrap(m_Packet).position(28)).slice();
        Instance = this;

        Log.d("BaoLianDeng", "New VPNService" + ID);
    }

    public static void addOnStatusChangedListener(OnStatusChangedListener listener) {
        if (!m_OnStatusChangedListeners.containsKey(listener)) {
            m_OnStatusChangedListeners.put(listener, 1);
        }
    }

    public static void removeOnStatusChangedListener(OnStatusChangedListener listener) {
        if (m_OnStatusChangedListeners.containsKey(listener)) {
            m_OnStatusChangedListeners.remove(listener);
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        super.onStartCommand(intent, flags, startId);
        Log.e("LocalVpn", "onStartCommand");
        if (intent != null && ProxyManager.ACTION_STOP_SERVICE.equalsIgnoreCase(intent.getAction())) {
            stopService();
            return START_NOT_STICKY;
        }
        if (intent != null && TRANSFER_BYTES.equalsIgnoreCase(intent.getAction())) {
            if (notificationConfigs == null) {
                if (intent.hasExtra(TRANSFER_NOTIFICATION_CONFIGS)) {
                    notificationConfigs = intent.getParcelableExtra(TRANSFER_NOTIFICATION_CONFIGS);
                }
            }
            if (notificationConfigs != null) {
                Bundle b = intent.getExtras();
                startAsForegroundService(String.format(notificationConfigs.getNotificationPacketMessage(),
                        b.getString(TRANSFER_SESSION_DOWNLOAD),
                        b.getString(TRANSFER_SPEED_DOWNLOAD),
                        b.getString(TRANSFER_SESSION_UPLOAD),
                        b.getString(TRANSFER_SPEED_UPLOAD)));
            }
            return START_STICKY;
        }

        try {
            if (m_TcpProxyServer == null) {
                m_TcpProxyServer = new TcpProxyServer(0);
                m_TcpProxyServer.start();
                writeLog("LocalTcpServer started.");
            }
            if (m_DnsProxy == null) {
                m_DnsProxy = new DnsProxy();
                m_DnsProxy.start();
                writeLog("LocalDnsProxy started.");
            }
        } catch (Exception e) {
            writeLog("Failed to start TCP/DNS Proxy");
        }

        // Start a new session by creating a new thread.
        m_VPNThread = new Thread(this, "VPNServiceThread");
        m_VPNThread.start();
        IsRunning = true;

        if (intent.hasExtra("hostPort")) {
            hostPort = intent.getExtras().getString("hostPort");
            host = intent.getExtras().getString("host");
        }
        if (intent.hasExtra("notificationConfigs")) {
            notificationConfigs = intent.getExtras().getParcelable("notificationConfigs");
        }

        mConnectedNotificationTime = System.currentTimeMillis();
        onStatusChanged(getString(R.string.vpn_connected_status), false);
        startAsForegroundService(notificationConfigs.getNotificationConnectedMessage());
        isServiceStopped = false;
        return START_NOT_STICKY;
    }


    private static PendingIntent prepareIntent(Context context) {
        Intent intent = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
        intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        return PendingIntent.getActivity(context, 1000001, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private void startAsForegroundService(String contentText) {
        String channelId = "";
        if (getApplication() != null) {
            channelId = getApplication().getPackageName();
        }

        NotificationManager mNotificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        NotificationCompat.Builder nbuilder = new NotificationCompat.Builder(this, channelId);

        if (ProxyManager.INSTANCE.isConnected()) {
            nbuilder.setContentTitle("Connected");
        } else {
            nbuilder.setContentTitle(notificationConfigs.getNotificationTitle());
        }
        nbuilder.setContentText(contentText);

        nbuilder.setOnlyAlertOnce(true);
        nbuilder.setOngoing(true);
        nbuilder.setSmallIcon(notificationConfigs.getNotificationIcon());

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            nbuilder.setColor(notificationConfigs.getNotificationIcon());
        }
        nbuilder.setContentIntent(prepareIntent(getApplication()));

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            nbuilder.setCategory(Notification.CATEGORY_SERVICE);
            nbuilder.setLocalOnly(true);
        }

        // Try to set the priority available since API 16 (Jellybean)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
            try {
                nbuilder.setPriority(PRIORITY_DEFAULT);
                nbuilder.setUsesChronometer(true);

                Intent disconnectVPN = new Intent(this, getClassLoader().loadClass(notificationConfigs.getNotificationDisconnectClass()));
                disconnectVPN.setAction(ProxyManager.ACTION_STOP_SERVICE);
                PendingIntent disconnectPendingIntent = PendingIntent.getActivity(this, 0, disconnectVPN, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

                nbuilder.addAction(notificationConfigs.getNotificationDisconnectIcon(),
                        notificationConfigs.getNotificationDisconnectText(), disconnectPendingIntent);
            } catch (ClassNotFoundException e) {
                e.printStackTrace();
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel notificationChannel = new NotificationChannel(channelId,
                    "VPN Connection", NotificationManager.IMPORTANCE_LOW);

            // Configure the notification channel.
            notificationChannel
                    .setDescription("General information about VPN Connection");
            notificationChannel.enableLights(true);
            notificationChannel.setLightColor(Color.GREEN);
            notificationChannel.setShowBadge(true);
            notificationChannel.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);

            if (mNotificationManager != null) {
                mNotificationManager.createNotificationChannel(notificationChannel);
            }
            nbuilder.setChannelId(channelId);
        }

        nbuilder.setWhen(mConnectedNotificationTime);

        @SuppressWarnings("deprecation")
        Notification notification = nbuilder.getNotification();

        int notificationId = notificationConfigs.getNotificationId();
        startForeground(notificationId, notification);

        if (mNotificationManager != null) mNotificationManager.notify(notificationId, notification);
    }

    @Override
    public IBinder onBind(Intent intent) {
        String action = intent.getAction();
        if (action.equals(VpnService.SERVICE_INTERFACE)) {
            return super.onBind(intent);
        }
        return null;
    }

    public static void onStatusChanged(final String status, final boolean isRunning) {
        for (Map.Entry<OnStatusChangedListener, Object> entry : m_OnStatusChangedListeners.entrySet()) {
            entry.getKey().onStatusChanged(status, isRunning);
        }
    }

    public static void onPacketReceived(final String overallReceived, final String overallSent, final String bytesReceived, final String bytesSent) {
        m_Handler.post(new Runnable() {
            @Override
            public void run() {
                for (Map.Entry<OnStatusChangedListener, Object> entry : m_OnStatusChangedListeners.entrySet()) {
                    entry.getKey().onPacketReceived(overallReceived, overallSent, bytesReceived, bytesSent);
                }
            }
        });

    }

    public void writeLog(final String format, Object... args) {
        final String logString = String.format(format, args);
        m_Handler.post(new Runnable() {
            @Override
            public void run() {
                for (Map.Entry<OnStatusChangedListener, Object> entry : m_OnStatusChangedListeners.entrySet()) {
                    entry.getKey().onLogReceived(logString);
                }
            }
        });
    }

    public void sendUDPPacket(IPHeader ipHeader, UDPHeader udpHeader) {
        try {
            CommonMethods.ComputeUDPChecksum(ipHeader, udpHeader);
            this.m_VPNOutputStream.write(ipHeader.m_Data, ipHeader.m_Offset, ipHeader.getTotalLength());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    String getAppInstallID() {
        SharedPreferences preferences = getSharedPreferences(Constant.TAG, MODE_PRIVATE);
        String appInstallID = preferences.getString("AppInstallID", null);
        if (appInstallID == null || appInstallID.isEmpty()) {
            appInstallID = UUID.randomUUID().toString();
            Editor editor = preferences.edit();
            editor.putString("AppInstallID", appInstallID);
            editor.commit();
        }
        return appInstallID;
    }

    String getVersionName() {
        try {
            PackageManager packageManager = getPackageManager();
            PackageInfo packInfo = packageManager.getPackageInfo(getPackageName(), 0);
            String version = packInfo.versionName;
            return version;
        } catch (Exception e) {
            return "0.0";
        }
    }

    public String configDirFor(Context context, String suffix) {
        return new File(context.getFilesDir().getAbsolutePath(), ".lantern" + suffix).getAbsolutePath();
    }

    @Override
    public synchronized void run() {
        try {
            Log.d(Constant.TAG, "VPNService work thread is running... " + ID);

            ProxyConfig.AppInstallID = getAppInstallID();
            ProxyConfig.AppVersion = getVersionName();
            writeLog("Android version: %s", Build.VERSION.RELEASE);
            writeLog("App version: %s", ProxyConfig.AppVersion);

            waitUntilPrepared();

            if (hostPort != null && !hostPort.equalsIgnoreCase(""))
                ProxyConfig.Instance.addProxy(hostPort);

            new Thread(new Runnable() {
                public void run() {
                    ChinaIpMaskManager.loadFromFile(getResources().openRawResource(R.raw.ipmask));
                }
            }).start();

            runVPN();

        } catch (InterruptedException e) {
            Log.e(Constant.TAG, e.toString());
        } catch (Exception e) {
            e.printStackTrace();
            writeLog("Fatal error: %s", e.toString());
        }

        writeLog("Connection terminated.");
        dispose();
    }

    private void runVPN() throws Exception {
        this.m_VPNInterface = establishVPN();
        this.m_VPNOutputStream = new FileOutputStream(m_VPNInterface.getFileDescriptor());
        FileInputStream in = new FileInputStream(m_VPNInterface.getFileDescriptor());
        try {
            while (IsRunning) {
                boolean idle = true;
                int size = in.read(m_Packet);
                if (size > 0) {
                    if ((m_DnsProxy != null && m_DnsProxy.Stopped) || (m_TcpProxyServer != null && m_TcpProxyServer.Stopped)) {
                        in.close();
                        throw new Exception("LocalServer stopped.");
                    }
                    try {
                        onIPPacketReceived(m_IPHeader, size);
                        idle = false;
                    } catch (IOException ex) {
                        Log.e(Constant.TAG, "IOException when processing IP packet", ex);
                    }
                }
                if (idle) {
                    Thread.sleep(100);
                }
            }
        } finally {
            in.close();
        }
    }

    void onIPPacketReceived(IPHeader ipHeader, int size) throws IOException {
        switch (ipHeader.getProtocol()) {
            case IPHeader.TCP:
                TCPHeader tcpHeader = m_TCPHeader;
                tcpHeader.m_Offset = ipHeader.getHeaderLength();
                if (ipHeader.getSourceIP() == LOCAL_IP) {
                    if (tcpHeader.getSourcePort() == m_TcpProxyServer.Port) {
                        NatSession session = NatSessionManager.getSession(tcpHeader.getDestinationPort());
                        if (session != null) {
                            ipHeader.setSourceIP(ipHeader.getDestinationIP());
                            tcpHeader.setSourcePort(session.RemotePort);
                            ipHeader.setDestinationIP(LOCAL_IP);

                            CommonMethods.ComputeTCPChecksum(ipHeader, tcpHeader);
                            m_VPNOutputStream.write(ipHeader.m_Data, ipHeader.m_Offset, size);
                            m_ReceivedBytes += size;
                            m_LastReceivedBytes = size;
                        } else {
                            if (ProxyConfig.IS_DEBUG)
                                Log.d(Constant.TAG, "NoSession: " +
                                        ipHeader.toString() + " " +
                                        tcpHeader.toString());
                        }
                    } else {
                        int portKey = tcpHeader.getSourcePort();
                        NatSession session = NatSessionManager.getSession(portKey);
                        if (session == null || session.RemoteIP != ipHeader.getDestinationIP() || session.RemotePort != tcpHeader.getDestinationPort()) {
                            session = NatSessionManager.createSession(portKey, ipHeader.getDestinationIP(), tcpHeader.getDestinationPort());
                        }

                        session.LastNanoTime = System.nanoTime();
                        session.PacketSent++;

                        int tcpDataSize = ipHeader.getDataLength() - tcpHeader.getHeaderLength();
                        if (session.PacketSent == 2 && tcpDataSize == 0) {
                            return;
                        }

                        if (session.BytesSent == 0 && tcpDataSize > 10) {
                            int dataOffset = tcpHeader.m_Offset + tcpHeader.getHeaderLength();
                            String host = HttpHostHeaderParser.parseHost(tcpHeader.m_Data, dataOffset, tcpDataSize);
                            if (host != null) {
                                session.RemoteHost = host;
                            }
                        }

                        ipHeader.setSourceIP(ipHeader.getDestinationIP());
                        ipHeader.setDestinationIP(LOCAL_IP);
                        tcpHeader.setDestinationPort(m_TcpProxyServer.Port);

                        CommonMethods.ComputeTCPChecksum(ipHeader, tcpHeader);
                        m_VPNOutputStream.write(ipHeader.m_Data, ipHeader.m_Offset, size);
                        session.BytesSent += tcpDataSize;
                        m_SentBytes += size;
                        m_LastSentBytes = size;
                    }

                    long currentTime = System.currentTimeMillis();
                    if (!isServiceStopped && currentTime - m_LastNotifiedTime >= ONE_SECOND) {
                        m_LastNotifiedTime = currentTime;

//                        String receivedBytesReadable = Conversions.INSTANCE.bytesToReadable(m_ReceivedBytes),
//                                sentBytesReadable = Conversions.INSTANCE.bytesToReadable(m_SentBytes),
//                                lastSentBytesReadable = Conversions.INSTANCE.bytesToReadable(m_LastSentBytes) + " /s",
//                                lastReceivedBytesReadable = Conversions.INSTANCE.bytesToReadable(m_LastReceivedBytes) + " /s";

//                        onPacketReceived(receivedBytesReadable, sentBytesReadable, lastReceivedBytesReadable, lastSentBytesReadable);
//                        startAsForegroundService(String.format(notificationConfigs.getNotificationPacketMessage(),
//                                receivedBytesReadable,
//                                lastReceivedBytesReadable,
//                                sentBytesReadable,
//                                lastSentBytesReadable));
                    }


                }
                break;
            case IPHeader.UDP:
                UDPHeader udpHeader = m_UDPHeader;
                udpHeader.m_Offset = ipHeader.getHeaderLength();
                if (ipHeader.getSourceIP() == LOCAL_IP && udpHeader.getDestinationPort() == 53) {
                    m_DNSBuffer.clear();
                    m_DNSBuffer.limit(ipHeader.getDataLength() - 8);
                    DnsPacket dnsPacket = DnsPacket.FromBytes(m_DNSBuffer);
                    if (dnsPacket != null && dnsPacket.Header.QuestionCount > 0) {
                        m_DnsProxy.onDnsRequestReceived2(ipHeader, udpHeader, dnsPacket);
                    }
                }
                break;
        }
    }

    private void waitUntilPrepared() {
        while (prepare(this) != null) {
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                // Ignore
            }
        }
    }

    private ParcelFileDescriptor establishVPN() {

        NatSessionManager.clearAllSessions();

        Builder builder = new Builder();
        builder.setMtu(ProxyConfig.Instance.getMTU());

        ProxyConfig.IPAddress ipAddress = new ProxyConfig.IPAddress(ProxyConfig.PRIVATE_IPV4_ADDRESS);
        LOCAL_IP = CommonMethods.ipStringToInt(ipAddress.Address);

        builder.addAddress(ipAddress.Address, ipAddress.PrefixLength);
        if (ProxyConfig.IS_DEBUG)
            Log.d(Constant.TAG, String.format("addAddress: %s/%d\n", ipAddress.Address, ipAddress.PrefixLength));

        builder.addDnsServer(host);

        if (m_Blacklist == null) {
            m_Blacklist = getResources().getStringArray(R.array.black_list);
        }

        ProxyConfig.Instance.resetDomain(m_Blacklist);

        for (String routeAddress : getResources().getStringArray(R.array.bypass_private_route)) {
            String[] addr = routeAddress.split("/");
            builder.addRoute(addr[0], Integer.parseInt(addr[1]));
        }

        builder.addRoute(CommonMethods.ipIntToString(ProxyConfig.FAKE_NETWORK_IP), 16);

        String pName = getPackageName();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            PackageManager packageManager = getPackageManager();
            List<PackageInfo> list = packageManager.getInstalledPackages(0);

            HashSet<String> packageSet = new HashSet<>();

            for (int i = 0; i < list.size(); i++) {
                PackageInfo info = list.get(i);
                packageSet.add(info.packageName);
            }
        }

        Intent intent = new Intent(this, GrantPermissionsActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        builder.setConfigureIntent(pendingIntent);

        builder.setSession(ProxyConfig.Instance.getSessionName());
        ParcelFileDescriptor pfdDescriptor = builder.establish();
        onStatusChanged(getString(R.string.vpn_connected_status), true);

        startAsForegroundService(notificationConfigs.getNotificationConnectedMessage());


        return pfdDescriptor;
    }

    private synchronized void dispose() {
        onStatusChanged(getString(R.string.vpn_disconnected_status), false);
        try {
            if (m_VPNInterface != null) {
                m_VPNInterface.close();
                m_VPNInterface = null;
            }
        } catch (Exception e) {
            // ignore
            e.printStackTrace();
        }
        try {
            if (m_VPNOutputStream != null) {
                m_VPNOutputStream.close();
                m_VPNOutputStream = null;
            }
        } catch (Exception e) {
            // ignore
            e.printStackTrace();
        }

//        try {
//            Lantern.removeOverrides();
//        } catch (Exception e) {
//            // Ignore
//            e.printStackTrace();
//        }

        if (m_VPNThread != null) {
            m_VPNThread.interrupt();
            m_VPNThread = null;
        }
    }

    public void onDestroyService() {
        Log.d(Constant.TAG, "VPNService(%s) destroyed: " + ID);
        IsRunning = false;
        //        if (IsRunning) dispose();
        try {
            // Í£Ö¹TcpServer
            if (m_TcpProxyServer != null) {
                m_TcpProxyServer.stop();
                m_TcpProxyServer = null;
                // writeLog("LocalTcpServer stopped.");
            }
        } catch (Exception e) {
            // ignore
        }
        try {
            // DnsProxy
            if (m_DnsProxy != null) {
                m_DnsProxy.stop();
                m_DnsProxy = null;
                // writeLog("LocalDnsProxy stopped.");
            }
        } catch (Exception e) {
            // ignore
        }
    }

    @Override
    public void onDestroy() {
        onDestroyService();
        super.onDestroy();
    }

    public void stopService() {
        try {
            Log.e("Local Vpn Service", "stopService");
            isServiceStopped = true;
            onDestroyService();
//            removeAllOnStatusListeners();
            //            if (IsRunning) dispose();
            stopForeground(true);
            stopSelf();
//            dispose();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}