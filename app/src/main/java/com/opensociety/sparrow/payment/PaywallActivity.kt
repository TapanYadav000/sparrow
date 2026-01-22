package com.opensociety.sparrow.payment

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.QueryProductDetailsParams
import com.opensociety.sparrow.R
import com.opensociety.sparrow.api.ApiService
import com.opensociety.sparrow.databinding.ActivityMainBinding
import com.opensociety.sparrow.databinding.ActivityPaywallBinding
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class PaywallActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPaywallBinding
    private lateinit var billingClient: BillingClient
    private var selectedProductDetails: ProductDetails? = null
    private var selectedOfferToken: String? = null

    @Inject
    lateinit var paymentService: ApiService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize binding
        binding = ActivityPaywallBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize views and set properties
        binding.continueBtn.isEnabled = false
        binding.continueBtn.setBackgroundColor(ContextCompat.getColor(this, R.color.black))

        binding.cardPlanFirst.setOnClickListener {
            selectPlan(binding.cardPlanFirst)
        }

        binding.continueBtn.setOnClickListener {
            if (selectedProductDetails == null) {
                Log.e("PaywallActivity", "No product selected")
                Toast.makeText(this, "Please select a plan", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            Toast.makeText(
                this,
                "Proceeding with: ${selectedProductDetails?.name}",
                Toast.LENGTH_SHORT
            ).show()

            startGooglePlayPurchase(selectedProductDetails!!)
        }

        // Add subscription benefits
        displaySubscriptionBenefits()

        // Initialize BillingClient and fetch product details
        setupBillingClient()
    }

    private fun displaySubscriptionBenefits() {
        val benefitsText = """
            • Exclusive Access: Get premium features.
            • Priority Matches: Get priority matches.
            • Ad-Free Experience: Enjoy seamless app usage.
            • Personalized UI: Experience a custom UI.
        """.trimIndent()
        binding.benefitTextView.text = benefitsText
    }

    private fun setupBillingClient() {
        billingClient = BillingClient.newBuilder(this)
            .setListener { billingResult, purchases ->
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK && purchases != null) {
                    handlePurchase(purchases)
                } else {
                    Log.e("PaywallActivity", "Billing failed: ${billingResult.debugMessage}")
                }
            }
            .enablePendingPurchases()
            .build()

        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    Log.d("PaywallActivity", "Billing Client setup successful")
                    queryProductDetails()
                } else {
                    Log.e(
                        "PaywallActivity",
                        "Billing Client setup failed: ${billingResult.debugMessage}"
                    )
                }
            }

            override fun onBillingServiceDisconnected() {
                Log.e("PaywallActivity", "Billing service disconnected")
            }
        })
    }

    private fun queryProductDetails() {
        val queryProductDetailsParams = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId("sparrow_weekly_spark")
                        .setProductType(BillingClient.ProductType.SUBS)
                        .build()
                )
            )
            .build()

        billingClient.queryProductDetailsAsync(queryProductDetailsParams) { billingResult, productDetailsList ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                if (productDetailsList.isNotEmpty()) {
                    selectedProductDetails = productDetailsList[0]
                    val offerDetails = selectedProductDetails?.subscriptionOfferDetails?.firstOrNull()
                    Log.d("PaywallActivity", "Offer token: ${offerDetails?.offerToken}")

                    if (offerDetails != null) {
                        selectedOfferToken = offerDetails.offerToken
                        binding.continueBtn.isEnabled = true
                        binding.continueBtn.setBackgroundColor(
                            ContextCompat.getColor(this, R.color.colorButton)
                        )
                    } else {
                        Log.e("PaywallActivity", "No subscription offer details available")
                        Toast.makeText(
                            this,
                            "Subscription details are missing. Please try again later.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } else {
                    Log.e("PaywallActivity", "No product details found")
                }
            } else {
                Log.e(
                    "PaywallActivity",
                    "Failed to fetch product details: ${billingResult.debugMessage}"
                )
            }
        }
    }

    private fun selectPlan(card: CardView) {
        if (selectedProductDetails != null) {
            highlightSelectedPlan(card)
            enableContinueButton()
        } else {
            Log.e("PaywallActivity", "Product details not available yet")
            Toast.makeText(this, "Product details not loaded. Try again.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun startGooglePlayPurchase(productDetails: ProductDetails) {
        if (selectedOfferToken == null) {
            Toast.makeText(this, "Offer token not available. Please try again.", Toast.LENGTH_SHORT).show()
            return
        }
        val productDetailsParamsList = listOf(
            BillingFlowParams.ProductDetailsParams.newBuilder()
                .setProductDetails(productDetails)
                .setOfferToken(selectedOfferToken!!)
                .build()
        )

        val billingFlowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(productDetailsParamsList)
            .build()

        val billingResult = billingClient.launchBillingFlow(this, billingFlowParams)
        Log.d(
            "PaywallActivity",
            "Billing flow initiated: ${billingResult.responseCode}, ${billingResult.debugMessage}"
        )
    }

    private fun handlePurchase(purchases: List<Purchase>) {
        for (purchase in purchases) {
            if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                Log.d("PaywallActivity", "Purchase successful: ${purchase.orderId}")
                Toast.makeText(this, "Purchase successful", Toast.LENGTH_SHORT).show()

                if (!purchase.isAcknowledged) {
                    val acknowledgePurchaseParams = AcknowledgePurchaseParams.newBuilder()
                        .setPurchaseToken(purchase.purchaseToken)
                        .build()

                    billingClient.acknowledgePurchase(acknowledgePurchaseParams) { ackBillingResult ->
                        if (ackBillingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                            Log.d("PaywallActivity", "Purchase acknowledged")
                        }
                    }
                }
                // Update subscription status in SharedPreferences
                val sharedPreferences = getSharedPreferences("MyPrefs", Context.MODE_PRIVATE)
                sharedPreferences.edit().putBoolean("isPaid", true).apply()

                // Navigate back to HomeActivity
                Toast.makeText(this, "Subscription successful!", Toast.LENGTH_SHORT).show()
                finish() // Close PaywallActivity
            }
        }
    }

    private fun enableContinueButton() {
        binding.continueBtn.isEnabled = true
        binding.continueBtn.setBackgroundColor(ContextCompat.getColor(this, R.color.sparrowmybg))
    }

    private fun highlightSelectedPlan(selectedCard: CardView) {
        selectedCard.setCardBackgroundColor(ContextCompat.getColor(this, R.color.sparrowmybg))
    }

    override fun onDestroy() {
        super.onDestroy()
        billingClient.endConnection()
    }
}













