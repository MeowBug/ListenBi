package app.cat.listen.ui.home

import app.cat.listen.data.fake.FakeLibraryRepository
import app.cat.listen.data.model.PlaybackProgress
import app.cat.listen.data.repository.PlaybackProgressRepository
import app.cat.listen.player.FakePlayerController
import app.cat.listen.player.ListeningSessionCoordinator
import app.cat.listen.player.PlaybackSourceResolver
import app.cat.listen.player.RecentListeningStore
import app.cat.listen.player.ResolvedPlaybackSource
import app.cat.listen.data.model.ListenItem
import app.cat.listen.data.remote.BilibiliPageDto
import app.cat.listen.data.remote.BilibiliPlayUrlDto
import app.cat.listen.data.remote.BilibiliRemoteDataSource
import app.cat.listen.data.remote.BilibiliVideoDetailDto
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HomeViewModelTest {

    @Test
    fun collapseExpandedItem_clearsExpandedItem() = runTest {
        val viewModel = createViewModel()
        val itemId = viewModel.state.value.shelfItems.first().listenItem.id

        viewModel.toggleExpandedItem(itemId)
        assertEquals(itemId, viewModel.state.value.expandedItemId)

        viewModel.collapseExpandedItem()

        assertNull(viewModel.state.value.expandedItemId)
    }

    private fun createViewModel(): HomeViewModel {
        val playerController = FakePlayerController()
        val progressRepository = FakePlaybackProgressRepository()
        val recentListeningStore = RecentListeningStore()
        return HomeViewModel(
            libraryRepository = FakeLibraryRepository(),
            playbackProgressRepository = progressRepository,
            playerController = playerController,
            recentListeningStore = recentListeningStore,
            listeningSessionCoordinator = ListeningSessionCoordinator(
                playerController = playerController,
                playbackSourceResolver = FakePlaybackSourceResolver(),
                playbackProgressRepository = progressRepository,
                recentListeningStore = recentListeningStore
            ),
            remoteDataSource = FakeBilibiliRemoteDataSource()
        )
    }

    private class FakePlaybackProgressRepository : PlaybackProgressRepository {
        private val progressByItemId = mutableMapOf<String, PlaybackProgress>()

        override fun getPlaybackProgress(listenItemId: String): PlaybackProgress? {
            return progressByItemId[listenItemId]
        }

        override fun savePlaybackProgress(progress: PlaybackProgress) {
            progressByItemId[progress.listenItemId] = progress
        }
    }

    private class FakePlaybackSourceResolver : PlaybackSourceResolver {
        override suspend fun resolve(item: ListenItem, segmentIndex: Int): ResolvedPlaybackSource {
            return ResolvedPlaybackSource(
                url = "https://example.com/audio.m4s",
                durationMs = item.totalDurationMs,
                segmentIndex = segmentIndex,
                segmentTitle = item.title,
                headers = emptyMap()
            )
        }
    }

    private class FakeBilibiliRemoteDataSource : BilibiliRemoteDataSource {
        override suspend fun getVideoDetail(bvid: String?, aid: Long?): BilibiliVideoDetailDto {
            return BilibiliVideoDetailDto(
                aid = aid,
                bvid = bvid,
                title = "测试视频",
                pages = listOf(BilibiliPageDto(cid = 1L, durationSeconds = 60L))
            )
        }

        override suspend fun getPlayUrl(bvid: String?, aid: Long?, cid: Long): BilibiliPlayUrlDto {
            return BilibiliPlayUrlDto()
        }
    }
}
