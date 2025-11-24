package com.example.fooddiaryapp.net

import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.Call
import retrofit2.http.Path

// API docs (simplified): /cgi/search.pl?search_simple=1&action=process&json=1&fields=product_name,nutriments&search_terms=apple
interface OpenFoodFactsApi {
    @GET("cgi/search.pl")
    fun search(
        @Query("search_simple") searchSimple: Int = 1,
        @Query("action") action: String = "process",
        @Query("json") json: Int = 1,
        @Query("fields") fields: String = "product_name,nutriments",
        @Query("page_size") pageSize: Int = 20,
        @Query("search_terms") terms: String
    ): Call<OFFSearchResponse>
    @GET("api/v0/product/{barcode}.json")
    fun getProductByBarcode(
        @Path("barcode") barcode: String
    ): Call<OFFSingleProductResponse>
}

data class OFFSearchResponse(val products: List<OFFProduct>?)
data class OFFProduct(
    val product_name: String?,
    val nutriments: OFFNutriments?
)

data class OFFNutriments(
    val energy_kcal_100g: Float?, // kcal per 100g
    val fat_100g: Float?,
    val carbohydrates_100g: Float?,
    val sugars_100g: Float?,
    val proteins_100g: Float?
)

data class OFFSingleProductResponse(
    val status: Int?,           // 1 if found, 0 if not
    val product: OFFProduct?    // reuses OFFProduct you already defined
)

