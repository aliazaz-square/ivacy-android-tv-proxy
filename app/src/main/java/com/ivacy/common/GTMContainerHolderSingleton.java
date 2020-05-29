package com.ivacy.common;

import com.google.android.gms.tagmanager.ContainerHolder;

/**
 * Created by munib on 5/29/17.
 */




public class GTMContainerHolderSingleton {
    private static ContainerHolder containerHolder;

    private GTMContainerHolderSingleton() {
    }

    public static ContainerHolder getContainerHolder() {
        return containerHolder;
    }

    public static void setContainerHolder(ContainerHolder c) {
        containerHolder = c;
    }

}