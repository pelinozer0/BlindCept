package com.agreee.game.api;

import com.agreee.game.models.Score;
import com.agreee.game.models.User;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.*;

public interface ApiService {
    @POST("api/register")
    Call<User> register(@Body User user);

    @POST("api/login")
    Call<User> login(@Body User user);

    @GET("api/scores")
    Call<List<Score>> getScores();

    @POST("api/scores")
    Call<Score> postScore(@Body Score score);

    @GET("api/scores/{userId}")
    Call<List<Score>> getUserScores(@Path("userId") int userId);
}
