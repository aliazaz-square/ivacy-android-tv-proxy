package com.ivacy.ui.protocols;

import android.content.Context;

import com.datalayermodule.db.callbacks.RealmResultCallback;
import com.datalayermodule.db.dbModels.protocol.ProtocolRepository;
import com.datalayermodule.db.dbModels.protocol.ProtocolTable;
import com.datalayermodule.models.Protocol;

import java.util.ArrayList;
import java.util.List;

import io.realm.RealmResults;

/**
 * Created by asad on 1/17/17.
 */

public class ProtocolsList {
    public List<Protocol> protocols = new ArrayList<>();
    Context context;
    public ProtocolsList(Context context) {
        this.context = context;
        protocols = new ArrayList<>();
        listInit();
    }

    private void listInit(){
        //ProtocolsActivity protocolsActivity = (ProtocolsActivity)context;

        ProtocolRepository protocolRepository = new ProtocolRepository();
        protocolRepository.getAllProtocols(new RealmResultCallback<ProtocolTable>() {
            @Override
            public void onSuccess(RealmResults<ProtocolTable> list) {

                if(list != null){
                    for(int i=0; i<list.size(); i++){
                        Protocol protocol = new Protocol();
                        protocol.setId(Integer.valueOf(list.get(i).getId()));
                        protocol.setName(list.get(i).getName());
                        protocol.setDescription(list.get(i).getDescription());
                        protocol.setNumber(Integer.valueOf(list.get(i).getProtocol_number()));
                        protocol.setIs_default(Integer.valueOf(list.get(i).getIs_default()));
                        protocols.add(protocol);
                    }
                }

            }

            @Override
            public void onError(String message) {

            }
        });

    }
}
