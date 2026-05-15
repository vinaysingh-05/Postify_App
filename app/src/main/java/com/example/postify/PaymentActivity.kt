package com.example.postify

import android.app.Activity
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.example.postify.data.PostifyRepository
import com.razorpay.Checkout
import com.razorpay.PaymentResultListener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONObject

class PaymentActivity : ComponentActivity(), PaymentResultListener {

    private val repository = PostifyRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val userId = intent.getStringExtra("USER_ID") ?: return finish()
        val email = intent.getStringExtra("EMAIL") ?: ""
        
        startPayment(userId, email)
    }

    private fun startPayment(userId: String, email: String) {
        val checkout = Checkout()
        checkout.setKeyID("rzp_test_SpfpLCItr8kYoP")

        try {
            val options = JSONObject()
            options.put("name", "Postify")
            options.put("description", "Postify Prime Subscription")
            options.put("image", "https://s3.amazonaws.com/rzp-mobile/images/rzp.png")
            options.put("theme.color", "#3FACEB")
            options.put("currency", "INR")
            options.put("amount", "99900") // Amount in paise (999 * 100)
            options.put("prefill.email", email)
            
            val retryObj = JSONObject()
            retryObj.put("enabled", true)
            retryObj.put("max_count", 4)
            options.put("retry", retryObj)

            checkout.open(this, options)
        } catch (e: Exception) {
            Toast.makeText(this, "Error in payment: " + e.message, Toast.LENGTH_LONG).show()
            finish()
        }
    }

    override fun onPaymentSuccess(razorpayPaymentId: String?) {
        val userId = intent.getStringExtra("USER_ID") ?: return
        CoroutineScope(Dispatchers.IO).launch {
            try {
                repository.updatePremiumStatus(userId, true)
                runOnUiThread {
                    Toast.makeText(this@PaymentActivity, "Payment Successful! Prime Activated.", Toast.LENGTH_LONG).show()
                    setResult(Activity.RESULT_OK)
                    finish()
                }
            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(this@PaymentActivity, "Error activating Prime: ${e.message}", Toast.LENGTH_LONG).show()
                    finish()
                }
            }
        }
    }

    override fun onPaymentError(code: Int, response: String?) {
        Toast.makeText(this, "Payment Failed: $response", Toast.LENGTH_LONG).show()
        setResult(Activity.RESULT_CANCELED)
        finish()
    }
}
