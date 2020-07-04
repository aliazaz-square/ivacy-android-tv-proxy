package com.purevpn.common.retrofit

/**
 * Created by ammarali on 18/09/2017.
 */

class Header {
    /**
     * @return message
     */
    /**
     * Sets the message
     * You can use getMessage() to get the value of message
     */
    lateinit var message: String
    /**
     * @return code
     */
    /**
     * Sets the code
     * You can use getCode() to get the value of code
     */
    var code: String = ""
        internal set
}
