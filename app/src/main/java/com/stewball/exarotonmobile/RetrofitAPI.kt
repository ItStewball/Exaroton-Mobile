package com.stewball.exarotonmobile

import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path

interface RetrofitAPI {

    @GET("servers/{serverId}")
    fun getServerData(
        @Header("Authorization") authHeader: String?,
        @Path("serverId") serverId: String = BuildConfig.SERVER_ID
    ): Call<Server>

    @GET("servers/{serverId}/start")
    fun startServer(
        @Header("Authorization") authHeader: String?,
        @Path("serverId") serverId: String = BuildConfig.SERVER_ID
    ): Call<Server>

    @GET("servers/{serverId}/stop")
    fun stopServer(
        @Header("Authorization") authHeader: String?,
        @Path("serverId") serverId: String = BuildConfig.SERVER_ID
    ): Call<Server>
}