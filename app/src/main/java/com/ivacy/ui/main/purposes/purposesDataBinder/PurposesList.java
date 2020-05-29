package com.ivacy.ui.main.purposes.purposesDataBinder;

import android.content.Context;

import com.datalayermodule.db.callbacks.RealmResultCallback;
import com.datalayermodule.db.dbModels.purpose.PurposeRepository;
import com.datalayermodule.db.dbModels.purpose.PurposeTable;
import com.datalayermodule.models.Purpose;

import java.util.ArrayList;
import java.util.List;

import io.realm.RealmResults;

/**
 * Created by asad on 8/26/17.
 */

public class PurposesList {
    public List<Purpose> purposes;
    List<Purpose> purposesList = new ArrayList<>();
    Context context;

    public PurposesList(Context context) {
        this.context = context;
        purposes = new ArrayList<>();
        purposesList = new ArrayList<>();
        listInit();
    }

    private void listInit(){

        PurposeRepository purposeRepository = new PurposeRepository();

        purposeRepository.getAllPurposes(new RealmResultCallback<PurposeTable>() {
            @Override
            public void onSuccess(RealmResults<PurposeTable> list) {

                if(list != null){
                    for(int i=0; i<list.size(); i++){
                        Purpose purpose = new Purpose();
                        purpose.setTitle(list.get(i).getTitle());
                        purpose.setCta(list.get(i).getCta());
                        purpose.setScreen_template(Integer.valueOf(list.get(i).getScreen_template()));
                        purpose.setDescription(list.get(i).getDescription());
                        purpose.setIcon_url(list.get(i).getIcon_url());
                        purpose.setId(Integer.valueOf(list.get(i).getId()));
                        purpose.setRecommend_protocol(Integer.valueOf(list.get(i).getRecommend_protocol()));
                        purposesList.add(purpose);


                    }
                }

            }

            @Override
            public void onError(String message) {

            }
        });

        purposes = purposesList;

        //MainActivity mainActivity = (MainActivity)context;

    }
}
