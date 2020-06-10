package com.datalayermodule.db.dataLayer;

import android.content.Context;
import android.text.TextUtils;
import android.util.Log;

import androidx.annotation.VisibleForTesting;

import java.io.File;
import java.io.FileWriter;

/**
 * Created by asad on 7/26/17.
 */

public class LocalDataSource implements DataLayerParsingInterface {

    private final Context context;

    public LocalDataSource(Context context) {
        this.context = context;
    }

    @Override
    public void saveJson(String fileName, String content) {
        try {
            Log.e("content1",content);

            saveContentToLocalAppFile(context, content , fileName);
        } catch (Exception e) {
            Log.e("Exception", e.toString());
        }
    }


    @VisibleForTesting(otherwise = VisibleForTesting.PACKAGE_PRIVATE)
    void saveContentToLocalAppFile(Context mContext, String content, String fileName) {
        Log.e("content2",content);
        if (!TextUtils.isEmpty(content)) {
            try {
                FileWriter out = new FileWriter(new File(mContext.getFilesDir(), fileName));
                out.write(content);
                out.close();
            } catch (Exception e) {
                Log.e("Exception", e.toString());
            }
        }

    }


}
