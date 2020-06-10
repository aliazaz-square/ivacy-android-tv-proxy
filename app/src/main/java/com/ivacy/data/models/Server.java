package com.ivacy.data.models;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.Expose;
import com.squareup.moshi.Json;

public class Server {

    public final static Parcelable.Creator<Server> CREATOR = new Parcelable.Creator<Server>() {

        @SuppressWarnings({
                "unchecked"
        })

        public Server createFromParcel(Parcel in) {
            Server instance = new Server();
            instance.proxyHost = ((String) in.readValue((String.class.getClassLoader())));
            instance.proxyIpAddress = ((String) in.readValue((String.class.getClassLoader())));
            instance.proxyPort = ((String) in.readValue((String.class.getClassLoader())));
            instance.proxyPortHttps = ((String) in.readValue((String.class.getClassLoader())));

            return instance;
        }

        public Server[] newArray(int size) {
            return (new Server[size]);
        }

    };

    @Json(name = "proxy_host")
    @Expose
    private String proxyHost;

    @Json(name = "proxy_ip_address")
    @Expose
    private String proxyIpAddress;

    @Json(name = "proxy_port")
    @Expose
    private String proxyPort;

    @Json(name = "proxy_port_https")
    @Expose
    private String proxyPortHttps;

    public void writeToParcel(Parcel dest, int flags) {
        dest.writeValue(proxyHost);
        dest.writeValue(proxyIpAddress);
        dest.writeValue(proxyPort);
        dest.writeValue(proxyPortHttps);
    }

    public int describeContents() {
        return 0;
    }

    public String getProxyHost() {
        return proxyHost;
    }

    public String getProxyIpAddress() {
        return proxyIpAddress;
    }

    public String getProxyPort() {
        return proxyPort;
    }

    public String getProxyPortHttps() {
        return proxyPortHttps;
    }
}
