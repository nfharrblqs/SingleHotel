package com.example.singlehotel;

import java.util.List;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {
    @GET("api/tamu")
    Call<List<Tamu>> getTamu();

    @POST("api/tamu")
    Call<Tamu> createTamu(@Body Tamu tamu);

    @PUT("api/tamu/{id_tamu}")
    Call<Tamu> updateTamu(@Path("id_tamu") String id_tamu, @Body Tamu tamu);

    @DELETE("api/tamu/{id_tamu}")
    Call<ResponseBody> deleteTamu(@Path("id_tamu") String id_tamu);

    @GET("api/tamu/agregatsimple")
    Call<AgregatTamu> getAgregatTamu();

    @GET("api/tamu/cari")
    Call<List<Tamu>> cariTamu(@Query("keyword") String keyword);
}
