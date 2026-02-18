package com.nutrisport.shared

object Constants {
    const val ACCESS_TOKEN_KEY = "access_token"
    const val PAYPAL_BASE_URL = "api-m.sandbox.paypal.com"

    const val PAYER_ACTION_REL = "payer-action"

    const val APP_URL = "com.surya.nutrisport://"

    const val PAYPAL_RETURN_URL = "${APP_URL}paypal?success=true"
    const val PAYPAL_CANCEL_URL = "${APP_URL}paypal?success=false"
}