package com.fittrack.android.network;

import com.fittrack.android.network.models.ForgotPasswordRequest;
import com.fittrack.android.network.models.LoginResponse;
import com.fittrack.android.network.models.MemberResponse;
import com.fittrack.android.network.models.MembershipPlanResponse;
import com.fittrack.android.network.models.MessageResponse;
import com.fittrack.android.network.models.PaymentResponse;
import com.fittrack.android.network.models.RegisterRequest;
import com.fittrack.android.network.models.ResetPasswordRequest;
import com.fittrack.android.network.models.SubscriptionResponse;
import com.fittrack.android.network.models.UserResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface ApiService {

    @FormUrlEncoded
    @POST("auth/login")
    Call<LoginResponse> login(
            @Field("username") String email,
            @Field("password") String password
    );

    @POST("auth/register")
    Call<UserResponse> register(
            @Body RegisterRequest request
    );

    @POST("auth/forgot-password")
    Call<MessageResponse> forgotPassword(
            @Body ForgotPasswordRequest request
    );

    @POST("auth/reset-password")
    Call<MessageResponse> resetPassword(
            @Body ResetPasswordRequest request
    );

    @GET("auth/me")
    Call<UserResponse> getMe(
            @Header("Authorization") String token
    );

    @GET("members/{id}")
    Call<MemberResponse> getMember(
            @Header("Authorization") String token,
            @Path("id") int memberId
    );

    @GET("members/")
    Call<List<MemberResponse>> getMembers(
            @Header("Authorization") String token
    );

    @GET("membership-plans/")
    Call<List<MembershipPlanResponse>> getMembershipPlans();

    @GET("subscriptions/")
    Call<List<SubscriptionResponse>> getSubscriptions(
            @Header("Authorization") String token
    );

    @GET("payments/")
    Call<List<PaymentResponse>> getPayments(
            @Header("Authorization") String token
    );
}
