package app.cat.listen.data.remote

interface BilibiliRemoteDataSource {
    suspend fun getVideoDetail(bvid: String?, aid: Long?): BilibiliVideoDetailDto

    suspend fun getPlayUrl(bvid: String?, aid: Long?, cid: Long): BilibiliPlayUrlDto
}

class RetrofitBilibiliRemoteDataSource @javax.inject.Inject constructor(
    private val apiService: BilibiliApiService,
    private val cookieStore: BilibiliCookieStore,
    private val wbiSigner: BilibiliWbiSigner
) : BilibiliRemoteDataSource {

    suspend fun getNav(): BilibiliNavDto {
        return apiService.getNav().requireNavForLoginCheck()
    }

    suspend fun getFavoriteCollections(): List<BilibiliFavoriteFolderDto> {
        val nav = getNav()
        val mid = nav.mid ?: throw BilibiliLoginRequiredException("当前 Cookie 未登录，无法读取收藏夹")
        return apiService.getCreatedFavoriteFolders(upMid = mid).requireData().list
    }

    suspend fun getFavoriteItems(
        collectionId: String,
        page: Int,
        pageSize: Int
    ): List<BilibiliFavoriteResourceDto> {
        val params = wbiSigner.signParams(
            params = mapOf(
                "media_id" to collectionId,
                "pn" to page.coerceAtLeast(1).toString(),
                "ps" to pageSize.coerceIn(1, 40).toString(),
                "keyword" to "",
                "order" to "mtime",
                "type" to "0",
                "tid" to "0",
                "platform" to "web"
            )
        )
        return apiService.getFavoriteResources(params).requireData().medias
    }

    override suspend fun getVideoDetail(bvid: String?, aid: Long?): BilibiliVideoDetailDto {
        if (bvid.isNullOrBlank() && aid == null) {
            throw BilibiliApiException("缺少视频 bvid/aid，无法获取详情")
        }
        return apiService.getVideoDetail(bvid = bvid, aid = aid).requireData()
    }

    override suspend fun getPlayUrl(bvid: String?, aid: Long?, cid: Long): BilibiliPlayUrlDto {
        if (bvid.isNullOrBlank() && aid == null) {
            throw BilibiliApiException("缺少视频 bvid/aid，无法获取播放地址")
        }
        val params = mutableMapOf(
            "cid" to cid.toString(),
            "qn" to "64",
            "fnval" to "16",
            "fourk" to "0"
        )
        if (!bvid.isNullOrBlank()) {
            params["bvid"] = bvid
        } else if (aid != null) {
            params["avid"] = aid.toString()
        }
        return apiService.getPlayUrl(wbiSigner.signParams(params)).requireData()
    }

    suspend fun getPlaybackHeaders(): Map<String, String> {
        return buildMap {
            put(BilibiliNetworkConstants.HEADER_USER_AGENT, BilibiliNetworkConstants.USER_AGENT)
            put(BilibiliNetworkConstants.HEADER_REFERER, BilibiliNetworkConstants.REFERER)
            put(BilibiliNetworkConstants.HEADER_ORIGIN, BilibiliNetworkConstants.ORIGIN)
            cookieStore.getCookie().takeIf { it.isNotBlank() }?.let { put("Cookie", it) }
        }
    }

    private fun <T> BilibiliResponse<T>.requireData(): T {
        if (code == -101 || code == 61000) {
            throw BilibiliLoginRequiredException(message ?: "Bilibili 登录态已失效")
        }
        if (code != 0) {
            throw BilibiliRemoteException(code = code, message = message ?: "未知错误")
        }
        return data ?: throw BilibiliApiException("Bilibili API 返回空数据")
    }
}

fun BilibiliResponse<BilibiliNavDto>.requireNavForLoginCheck(): BilibiliNavDto {
    if (code == 0 || code == -101) {
        return data ?: BilibiliNavDto(isLogin = false)
    }
    throw BilibiliRemoteException(code = code, message = message ?: "登录态检查失败")
}
