package com.ivacy.core.helper

import com.ivacy.core.helper.Constants.LIB_NAME


class StringValuesHelper {

    external fun getMixpanelKeyProduction(): String
    external fun getMixpanelKeyStaging(): String
    external fun getSignatureSalt(): String
    external fun getTokenSalt(): String
    external fun getVPNSDKSecret(): String

    external fun getPESalt(): String
    external fun getIVK(): String
    external fun getHXK(): String
    external fun getIVCSecret(): String
    external fun getIVCClient(): String
    external fun getIVCScope(): String
    external fun getIVCGrant(): String
    external fun getSalt(): String

}