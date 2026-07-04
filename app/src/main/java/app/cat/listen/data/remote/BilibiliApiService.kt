package app.cat.listen.data.remote

import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.http.QueryMap

interface BilibiliApiService {
    @GET("x/web-interface/nav")
    suspend fun getNav(): BilibiliResponse<BilibiliNavDto>

    @GET("x/v3/fav/folder/created/list-all")
    suspend fun getCreatedFavoriteFolders(
        @Query("up_mid") upMid: Long
    ): BilibiliResponse<BilibiliFavoriteFolderListDto>

    @GET("x/v3/fav/resource/list")
    suspend fun getFavoriteResources(
        @QueryMap params: Map<String, String>
    ): BilibiliResponse<BilibiliFavoriteResourcePageDto>

    @GET("x/web-interface/view")
    suspend fun getVideoDetail(
        @Query("bvid") bvid: String?,
        @Query("aid") aid: Long?
    ): BilibiliResponse<BilibiliVideoDetailDto>

    @GET("x/player/wbi/playurl")
    suspend fun getPlayUrl(
        @QueryMap params: Map<String, String>
    ): BilibiliResponse<BilibiliPlayUrlDto>
}
