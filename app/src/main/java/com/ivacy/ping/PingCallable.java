package com.ivacy.ping;


import com.datalayermodule.models.DataCenter;

import java.util.concurrent.Callable;

/**
 * A simple {@link Callable<DataCenter>} returns {@link DataCenter} after Ping is executed
 */

public class PingCallable implements Callable<DataCenter> {

    private final DataCenter dataCenter;

    /**
     * @param dataCenter the host
     */
    public PingCallable(DataCenter dataCenter) {
        this.dataCenter = dataCenter;
    }

    @Override
    public DataCenter call() throws Exception {
       /* try {
            if (!Thread.currentThread().isInterrupted())
                if (!TextUtils.isEmpty(dataCenter.getHost_name())
                        && (!dataCenter.getHost_name().equalsIgnoreCase("null"))) {
                    IcmpPingRequest request = IcmpPingUtil.createIcmpPingRequest();
                    request.setTimeout(5000);
                    request.setPacketSize(24);
                    request.setHost(dataCenter.getHost_name());
                    IcmpPingResponse response = IcmpPingUtil.executePingRequest(request);
                    boolean successFlag = response.getSuccessFlag();
                    if (successFlag) {
                        dataCenter.setReachable(true);
                        dataCenter.setResponse_time(response.getRtt());
                    } else {
                        dataCenter.setReachable(false);
                    }
                } else {
                    System.out.println("NULL");
                   dataCenter.setReachable(false);
                }
        } catch (Exception e) {
            dataCenter.setReachable(false);
            e.printStackTrace();
        }*/
        return dataCenter;
    }
}
