package com.ivacy;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

import androidx.annotation.Nullable;

import com.google.gson.Gson;
import com.ivacy.common.Utilities;
import com.ivacy.common.logger.Log;
import com.ivacy.ui.ConnectionProfile;
import com.ivacy.ui.Constants;

public class ConnectionDetails {

    private static ConnectionDetails connectionDetails;
    private String deviceType;
    private String countryName;
    private String countryId;
    private String channelName;
    private String channelId;
    private String launchPackageName;
    private String dialingCode;
    private String selectedServerType;
    private String serverAddress = "";
    private String serverPort = "";
    private String serverIPAddress = "";
    private int sessionDuration;
    private String username;
    private String fastestServerFindingMethod = "";
    private double timeTakenToFindFastestServer = 0;
    private double totalTimeTakenToConnect = 0;
    private String fastestServerFindingApiResponse = "";
    private int connectionAttempts = 0;
    private int dialedPort = 0;
    private boolean isCancelled = false;
    private boolean isDisconnectedManually = false;
    private int totalSessionLength;
    private String sessionId = "";

    private boolean isConnectedWithFailOver;
    private boolean isDialedWithFailOver;


    ConnectionDetails() {

    }

    public static ConnectionDetails getConnectionDetails() {

        if (connectionDetails == null) {
            connectionDetails = new ConnectionDetails();

            String compare = Utilities.getSaveData(AppController.getInstance().getApplicationContext(), Constants.CONNECTED_PROFILE);

            if (compare != null) {
                setConnectionDetails(Utilities.getObjectFromGSON(compare, ConnectionDetails.class));
                if (ConnectionProfile.getConnectingProfile().getsVPNPassword() != null) {
                    ConnectionProfile.getConnectingProfile().setsVPNPassword(ConnectionProfile.getConnectingProfile().getsVPNPassword());
                }
            }


        }
        Utilities.printJSON("con",connectionDetails);
        return connectionDetails;
    }

    public static void setConnectionDetails(ConnectionDetails connectionDetails) {
        ConnectionDetails.connectionDetails = connectionDetails;
    }

    public static void saveConnectionDetails() {
        Context context = AppController.getInstance().getApplicationContext();
        SharedPreferences.Editor prefsEditor = context.getApplicationContext().getSharedPreferences(context.getPackageName(),
                Context.MODE_PRIVATE).edit();
        Gson gson = new Gson();
        String json = gson.toJson(ConnectionProfile.getConnectingProfile());
        try {
            prefsEditor.putString(Constants.CONNECTED_PROFILE, json);
        } catch (Exception e) {
            e.printStackTrace();
        }
        prefsEditor.apply();
    }

    /**
     * @return The username with which last connection was made.
     * <p>
     * The username will be null if not set
     */
    @Nullable
    public String getUsername() {
        return username;
    }

    void setUsername(String username) {
        this.username = username;
        saveConnectionDetails();
    }

    /**
     * @return The duration of last session in minutes.
     */
    public int getSessionDuration() {
        if (sessionDuration == 0) {
            if (totalSessionLength > 0) {
                return totalSessionLength;
            }
        }
        return sessionDuration;
    }

    public void setSessionDuration(int sessionDuration) {
        this.sessionDuration = sessionDuration;
    }

    /**
     * @return The device type is used to represent the device/platform on which the last connected VPN connection was made.
     * <br><br>
     * The device type will be empty string if not set.
     */
    public String getDeviceType() {
        return deviceType;
    }

    void setDeviceType(String deviceType) {
        this.deviceType = deviceType;
        saveConnectionDetails();


    }

    /**
     * @return The host address at which the VPN connection was established.
     * <br><br>
     * The serverAddress will be null if not set.
     */
    public String getServerAddress() {
        return serverAddress;
    }

    public String getServerIPAddress() {
        return serverIPAddress;
    }

    public void setServerAddress(String serverAddress) {
        this.serverAddress = serverAddress;
        saveConnectionDetails();

    }
    public void setServerIPAddress(String serverIPAddress) {
        this.serverIPAddress = serverIPAddress;
        saveConnectionDetails();

    }


    /**
     * @return The method used to find servers for the last VPN connection.
     * <p>
     * The fastestServerFindingMethod will be empty string if not set.
     */
    public String getFastestServerFindingMethod() {
        return fastestServerFindingMethod;
    }

    public void setFastestServerFindingMethod(String fastestServerFindingMethod) {
        this.fastestServerFindingMethod = fastestServerFindingMethod;
    }

    /**
     * @return The total time taken to connect successfully in seconds.
     * <p>
     * The totalTimeTakenToConnect will be 0 if not set
     */
    public double getTotalTimeTakenToConnect() {
        return totalTimeTakenToConnect;
    }

    public void setTotalTimeTakenToConnect(double totalTimeTakenToConnect) {
        this.totalTimeTakenToConnect = totalTimeTakenToConnect;
    }

    /**
     * @return Returns true if VPN Connection was disconnected by user otherwise false.
     * <p>
     * The isDisconnectedManually will be false if not set
     */
    public boolean isDisconnectedManually() {
        return isDisconnectedManually;
    }

    public void setDisconnectedManually(boolean disconnectedManually) {
        isDisconnectedManually = disconnectedManually;
        saveConnectionDetails();
    }

    /**
     * @return The response of Fastest Server API.
     * <p>
     * The fastestServerFindingApiResponse will be empty string if not set.
     */
    public String getFastestServerFindingApiResponse() {
        if (!TextUtils.isEmpty(fastestServerFindingApiResponse)) {
            return fastestServerFindingApiResponse;
        } else {
            return "";
        }
    }

    public void setFastestServerFindingApiResponse(String fastestServerFindingApiResponse) {
        this.fastestServerFindingApiResponse = fastestServerFindingApiResponse;
    }

    /**
     * @return The connection attempt tried to establish VPN Connection.
     */
    public int getConnectionAttempts() {
        return connectionAttempts;
    }

    public void setConnectionAttempts(int connectionAttempts) {
        this.connectionAttempts = connectionAttempts;
        saveConnectionDetails();

    }

    /**
     * @return The time taken to find fastest server before starting connection to a server.
     * <p>
     * The time taken to find VPN server will be 0 if not set.
     */
    public double getTimeTakenToFindFastestServer() {
        return timeTakenToFindFastestServer;
    }

    public void setTimeTakenToFindFastestServer(double timeTakenToFindFastestServer) {
        this.timeTakenToFindFastestServer = timeTakenToFindFastestServer;
    }

    /**
     * @return The Port used to dial VPN, will be 0 if not set.
     */
    public int getDialedPort() {
        return dialedPort;
    }

    public void setDialedPort(int dialedPort) {
        this.dialedPort = dialedPort;
        saveConnectionDetails();

    }

    /**
     * @return true if VPN Connection was cancelled before Connection is made successfully otherwise false.
     */

    public boolean isCancelled() {
        return isCancelled;
    }

    public void setCancelled(boolean cancelled) {
        isCancelled = cancelled;
        saveConnectionDetails();

    }

    /**
     * @return The total time of the connected session, will be 0 if not set.
     */
    int getTotalSessionLength() {
        return totalSessionLength;
    }

    void setTotalSessionLength(int totalSessionLength) {
        this.totalSessionLength = totalSessionLength;
    }

    String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
        saveConnectionDetails();

    }

    public String getChannelName() {
        return channelName;
    }

    public void setChannelName(String channelName) {
        this.channelName = channelName;
        saveConnectionDetails();

    }

    public String getDialingCode() {
        return dialingCode;
    }

    public void setDialingCode(String dialingCode) {
        this.dialingCode = dialingCode;
        saveConnectionDetails();

    }

    public String getServerPort() {
        return serverPort;
    }

    public void setServerPort(String serverPort) {
        this.serverPort = serverPort;
        saveConnectionDetails();

    }

    public String getCountryName() {
        return countryName;
    }

    public void setCountryName(String countryName) {
        this.countryName = countryName;
        saveConnectionDetails();

    }

    public String getLaunchPackageName() {
        return launchPackageName;
    }

    public void setLaunchPackageName(String launchPackageName) {
        this.launchPackageName = launchPackageName;
        saveConnectionDetails();

    }

    public String getCountryId() {
        return countryId;
    }

//    public void setCountryId(String countryId) {
//        this.countryId = countryId;
//        saveConnectionDetails();
//
//    }

    public String getSelectedServerType() {
        Log.e("selected",selectedServerType);
        return selectedServerType;
    }

    public void setSelectedServerType(String selectedServerType) {
        this.selectedServerType = selectedServerType;
        saveConnectionDetails();

    }

//    public void setChannelId(String channelId) {
//        this.channelId = channelId;
//        saveConnectionDetails();
//
//    }

    public String getChannelId() {
        return channelId;
    }


    public boolean isConnectedWithFailOver() {
        return isConnectedWithFailOver;
    }

    public void setConnectedWithFailOver(boolean connectedWithFailOver) {
        isConnectedWithFailOver = connectedWithFailOver;
        saveConnectionDetails();

    }

    public boolean isDialedWithFailOver() {
        return isDialedWithFailOver;
    }

    public void setDialedWithFailOver(boolean dialedWithFailOver) {
        isDialedWithFailOver = dialedWithFailOver;
        saveConnectionDetails();
    }
}
