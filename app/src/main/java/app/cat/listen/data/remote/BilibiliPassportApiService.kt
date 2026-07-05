package app.cat.listen.data.remote

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface BilibiliPassportApiService {
    @GET("x/passport-login/web/qrcode/generate")
    suspend fun generateQrCode(): BilibiliResponse<BilibiliQrCodeGenerateDto>

    @GET("x/passport-login/web/qrcode/poll")
    suspend fun pollQrCode(
        @Query("qrcode_key") qrcodeKey: String
    ): Response<ResponseBody>
}
