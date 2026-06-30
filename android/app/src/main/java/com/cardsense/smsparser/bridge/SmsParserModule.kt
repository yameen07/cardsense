package com.cardsense.smsparser.bridge

import com.cardsense.smsparser.models.Decision
import com.cardsense.smsparser.parser.SmsParser
import com.facebook.react.bridge.Arguments
import com.facebook.react.bridge.Promise
import com.facebook.react.bridge.ReactApplicationContext
import com.facebook.react.bridge.ReactContextBaseJavaModule
import com.facebook.react.bridge.ReactMethod
import com.facebook.react.bridge.ReadableArray

class SmsParserModule(reactContext: ReactApplicationContext) :
    ReactContextBaseJavaModule(reactContext) {

    override fun getName(): String = "SmsParserModule"

    @ReactMethod
    fun parseSms(smsArray: ReadableArray, promise: Promise) {
        try {
            val smsList = mutableListOf<String>()
            for (i in 0 until smsArray.size()) {
                smsArray.getString(i)?.let { smsList.add(it) }
            }

            val results = SmsParser.parseSms(smsList)
            val resultArray = Arguments.createArray()

            for (result in results) {
                val map = Arguments.createMap()
                map.putString("rawSms", result.rawSms)
                map.putString("decision", result.decision.name)

                if (result.excludeReason != null) {
                    map.putString("excludeReason", result.excludeReason)
                } else {
                    map.putNull("excludeReason")
                }

                if (result.transaction != null) {
                    val txnMap = Arguments.createMap()
                    txnMap.putDouble("amount", result.transaction.amount)
                    txnMap.putString("currency", result.transaction.currency)
                    txnMap.putString("bank", result.transaction.bank)

                    if (result.transaction.cardLastFour != null) {
                        txnMap.putString("cardLastFour", result.transaction.cardLastFour)
                    } else {
                        txnMap.putNull("cardLastFour")
                    }

                    if (result.transaction.merchant != null) {
                        txnMap.putString("merchant", result.transaction.merchant)
                    } else {
                        txnMap.putNull("merchant")
                    }

                    txnMap.putString("type", result.transaction.type.name)

                    if (result.transaction.date != null) {
                        txnMap.putString("date", result.transaction.date)
                    } else {
                        txnMap.putNull("date")
                    }

                    map.putMap("transaction", txnMap)
                } else {
                    map.putNull("transaction")
                }

                map.putDouble("confidence", result.confidence)
                resultArray.pushMap(map)
            }

            promise.resolve(resultArray)
        } catch (e: Exception) {
            promise.reject("PARSE_ERROR", e.message, e)
        }
    }
}
