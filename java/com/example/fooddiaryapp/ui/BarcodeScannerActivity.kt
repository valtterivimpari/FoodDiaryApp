package com.example.fooddiaryapp.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import com.example.fooddiaryapp.R
import com.example.fooddiaryapp.net.RetrofitClient
import com.example.fooddiaryapp.net.OFFSingleProductResponse
import com.example.fooddiaryapp.net.OFFNutriments
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.barcode.common.Barcode.FORMAT_EAN_13
import com.google.mlkit.vision.barcode.common.Barcode.FORMAT_EAN_8
import com.google.mlkit.vision.barcode.common.Barcode.FORMAT_UPC_A
import com.google.mlkit.vision.barcode.common.Barcode.FORMAT_UPC_E
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class BarcodeScannerActivity : AppCompatActivity() {

    private lateinit var cameraExecutor: ExecutorService
    private var hasScanned = false

    private lateinit var previewView: PreviewView
    private lateinit var tvStatus: TextView

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) startCamera()
            else {
                Toast.makeText(this, "Camera permission is required", Toast.LENGTH_SHORT).show()
                finish()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_barcode_scanner)

        previewView = findViewById(R.id.previewView)
        tvStatus = findViewById(R.id.tvStatus)
        findViewById<TextView>(R.id.tvClose).setOnClickListener { finish() }

        cameraExecutor = Executors.newSingleThreadExecutor()

        // Check permission
        if (ContextCompat.checkSelfPermission(
                this, Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            startCamera()
        } else {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)

        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()

            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(previewView.surfaceProvider)
            }

            val barcodeScanner = BarcodeScanning.getClient(
                com.google.mlkit.vision.barcode.BarcodeScannerOptions.Builder()
                    .setBarcodeFormats(
                        FORMAT_EAN_13,
                        FORMAT_EAN_8,
                        FORMAT_UPC_A,
                        FORMAT_UPC_E
                    )
                    .build()
            )

            val analysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()

            analysis.setAnalyzer(cameraExecutor) { imageProxy ->
                if (hasScanned) {
                    imageProxy.close()
                    return@setAnalyzer
                }

                val mediaImage = imageProxy.image
                if (mediaImage != null) {
                    val image = InputImage.fromMediaImage(
                        mediaImage,
                        imageProxy.imageInfo.rotationDegrees
                    )
                    barcodeScanner.process(image)
                        .addOnSuccessListener { barcodes ->
                            val barcode = barcodes.firstOrNull()
                            if (barcode != null && barcode.rawValue != null) {
                                hasScanned = true
                                val raw = barcode.rawValue!!
                                runOnUiThread {
                                    tvStatus.text = "Found: $raw\nLooking up product…"
                                }
                                fetchProduct(raw)
                            }
                        }
                        .addOnFailureListener {
                            // ignore individual frame failures
                        }
                        .addOnCompleteListener {
                            imageProxy.close()
                        }
                } else {
                    imageProxy.close()
                }
            }

            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    this,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    analysis
                )
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this, "Error starting camera", Toast.LENGTH_SHORT).show()
                finish()
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun fetchProduct(barcode: String) {
        val call = RetrofitClient.off.getProductByBarcode(barcode)
        call.enqueue(object : Callback<OFFSingleProductResponse> {
            override fun onResponse(
                call: Call<OFFSingleProductResponse>,
                response: Response<OFFSingleProductResponse>
            ) {
                val body = response.body()
                if (body?.status == 1 && body.product != null) {
                    val product = body.product
                    val nutr = product.nutriments
                    if (nutr == null) {
                        showError("No nutrition data for this product")
                        return
                    }
                    sendResult(product.product_name, nutr)
                } else {
                    showError("Product not found in OpenFoodFacts")
                }
            }

            override fun onFailure(call: Call<OFFSingleProductResponse>, t: Throwable) {
                t.printStackTrace()
                showError("Network error while fetching product")
            }
        })
    }

    private fun sendResult(name: String?, nutr: OFFNutriments) {
        // per 100g values
        val kcal100 = nutr.energy_kcal_100g ?: 0f
        val fat100  = nutr.fat_100g ?: 0f
        val carb100 = nutr.carbohydrates_100g ?: 0f
        val sugar100= nutr.sugars_100g ?: 0f
        val prot100 = nutr.proteins_100g ?: 0f

        val i = Intent().apply {
            putExtra("name", name ?: "")
            putExtra("kcal_per_100g", kcal100)
            putExtra("fat_per_100g", fat100)
            putExtra("carb_per_100g", carb100)
            putExtra("sugar_per_100g", sugar100)
            putExtra("prot_per_100g", prot100)
        }
        setResult(RESULT_OK, i)
        finish()
    }

    private fun showError(msg: String) {
        runOnUiThread {
            tvStatus.text = msg
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }
        // allow another scan or just finish:
        // finish()
        // or:
        hasScanned = false
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
    }
}
