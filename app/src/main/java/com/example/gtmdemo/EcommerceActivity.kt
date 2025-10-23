package com.example.gtmdemo

import android.os.Bundle
import android.util.Log
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.common.api.ResultCallback
import com.google.android.gms.tagmanager.ContainerHolder
import com.google.android.gms.tagmanager.TagManager
import com.google.firebase.Firebase
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.analytics
import com.google.firebase.analytics.logEvent

class EcommerceActivity : AppCompatActivity() {

    private lateinit var firebaseAnalytics: FirebaseAnalytics
    private lateinit var tagManager: TagManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Ensure this layout file (activity_ecommerce.xml) exists and has the buttons
        setContentView(R.layout.activity_ecommerce)

        // --- STEP 3: Initialize Google Tag Manager ---
        tagManager = TagManager.getInstance(this)
        tagManager.setVerboseLoggingEnabled(true)

        // Load container. Using '0' as resource ID if R.raw.gtm_default_container doesn't exist.
        // If you have a binary GTM container file, place it in 'res/raw/' and use R.raw.your_filename
        val containerId = "GTM-M38B474Z"
        // Using R.raw.gtm_default_container is kept, but ensure the file is present.
        // If not, you should temporarily replace 'R.raw.gtm_default_container' with '0'
        // to prevent a ResourceNotFoundException on devices without a default container file.
        // For this fix, I'll assume the file *should* be there, but recommend checking it.
        val pending = tagManager.loadContainerPreferFresh(containerId, 0)


        pending.setResultCallback(ResultCallback<ContainerHolder> { holder ->
            if (!holder.status.isSuccess) {
                Log.e("GTM_INIT", "Failed to load GTM container ❌: ${holder.status.statusMessage}")
                // The app will still run even if GTM fails to load
                return@ResultCallback
            }

            val containerHolder = holder
            Log.d("GTM_INIT", "Container $containerId loaded successfully ✅")
        })

        // --- Initialize Firebase Analytics ---
        firebaseAnalytics = Firebase.analytics

        firebaseAnalytics.logEvent(FirebaseAnalytics.Event.APP_OPEN) {
            param(FirebaseAnalytics.Param.SOURCE, "gtm_ecom_demo")
        }

        firebaseAnalytics.setUserId("user_12345")
        firebaseAnalytics.setUserProperty("customer_tier", "gold")

        // --- Button listeners for simulated e-commerce events ---
        // Ensure the IDs R.id.viewProductButton and R.id.purchaseButton match the XML
        findViewById<Button>(R.id.viewProductButton).setOnClickListener {
            logViewItemEvent()
        }

        findViewById<Button>(R.id.purchaseButton).setOnClickListener {
            logPurchaseEvent()
        }

        Log.d("GTM_DEMO", "EcommerceActivity initialized. Ready to log events.")
    }

    private fun logViewItemEvent() {
        // ... (VIEW_ITEM logging logic remains the same)
        val itemA = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_ID, "SKU_4578")
            putString(FirebaseAnalytics.Param.ITEM_NAME, "Kotlin GTM Test Shirt")
            putString(FirebaseAnalytics.Param.ITEM_CATEGORY, "Apparel")
            putString(FirebaseAnalytics.Param.ITEM_BRAND, "DemoBrand")
            putDouble(FirebaseAnalytics.Param.PRICE, 25.99)
            putLong(FirebaseAnalytics.Param.QUANTITY, 1)
        }

        firebaseAnalytics.logEvent(FirebaseAnalytics.Event.VIEW_ITEM) {
            param(FirebaseAnalytics.Param.CURRENCY, "USD")
            param(FirebaseAnalytics.Param.VALUE, 25.99)
            param(FirebaseAnalytics.Param.ITEMS, arrayListOf(itemA).toTypedArray())
        }

        Log.d("GTM_DEMO", "Event: VIEW_ITEM logged successfully.")
    }

    private fun logPurchaseEvent() {
        // ... (PURCHASE logging logic remains the same)
        val itemA = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_ID, "SKU_4578")
            putString(FirebaseAnalytics.Param.ITEM_NAME, "Kotlin GTM Test Shirt")
            putDouble(FirebaseAnalytics.Param.PRICE, 25.99)
            putLong(FirebaseAnalytics.Param.QUANTITY, 1)
        }

        val itemB = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_ID, "SKU_9012")
            putString(FirebaseAnalytics.Param.ITEM_NAME, "Data Layer Mug")
            putDouble(FirebaseAnalytics.Param.PRICE, 12.00)
            putLong(FirebaseAnalytics.Param.QUANTITY, 2)
        }

        val totalValue = 49.99
        val tax = 3.50
        val shipping = 5.00
        val transactionId = "TID-" + System.currentTimeMillis()

        firebaseAnalytics.logEvent(FirebaseAnalytics.Event.PURCHASE) {
            param(FirebaseAnalytics.Param.TRANSACTION_ID, transactionId)
            param(FirebaseAnalytics.Param.AFFILIATION, "Mobile App Store")
            param(FirebaseAnalytics.Param.CURRENCY, "USD")
            param(FirebaseAnalytics.Param.VALUE, totalValue)
            param(FirebaseAnalytics.Param.TAX, tax)
            param(FirebaseAnalytics.Param.SHIPPING, shipping)
            param(FirebaseAnalytics.Param.ITEMS, arrayListOf(itemA, itemB).toTypedArray())
        }

        Log.d("GTM_DEMO", "Event: PURCHASE logged with ID $transactionId.")
    }
}